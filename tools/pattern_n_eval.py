#!/usr/bin/env python3
"""Offline Pattern N (generate-N-pick-best) evaluator for a Wend batch JSON.

Reads a batch produced by the harness, groups samples by (anchor_label, jitter_index),
then for each group computes:

  - Raw stats: as scored on-device.
  - Pattern 2: for each pair within the group, simulate "pick the better of two" and
    aggregate. With 3 samples per group, that's 3 pairs per cell.
  - Pattern 3: for each group, simulate "pick the best of all three".

Reports loop rate, length-band hit rate, banned-phrase rate, and menu-grounding rate
in each mode, so we can see how much of Session 3's catastrophic-loop rate the safety
net would have removed.

The "picker" mirrors what a v1 product wrapper would do: prefer no-loop, then within-band,
then no-banned-phrase, then mentions-menu, with a tiebreak on word count toward the middle
of the length band (120 words).

Usage:
    tools/pattern_n_eval.py docs/test-results/session-4-batch-<timestamp>.json
"""

from __future__ import annotations

import argparse
import json
import sys
from dataclasses import dataclass
from itertools import combinations
from pathlib import Path
from typing import Iterable


# Midpoint of the foundation-era 130..320 length band (Session 5 onwards). Used when
# a sample carries no `message_type` field — i.e. legacy batches (Sessions 4–8) and
# Session 9+ batches that don't rotate shapes.
DEFAULT_LENGTH_BAND_CENTRE = 225

# Session 9 / Probe 2 — per-shape length band centres, mirroring the Kotlin MessageType
# enum (androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt). The picker's length
# tiebreak pulls toward each shape's own target rather than always toward the postcard
# centre. Keep this in sync if the Kotlin bands change.
MESSAGE_TYPE_CENTRES = {
    "postcard":    (130 + 320) // 2,
    "quick-note":  (40 + 130) // 2,
    "letter":      (220 + 450) // 2,
    "list":        (30 + 180) // 2,
    "moment":      (70 + 220) // 2,
    "notebook":    (40 + 230) // 2,
    "caption":     (10 + 80) // 2,
    "story":       (350 + 800) // 2,
}


@dataclass
class SampleStats:
    index: int
    word_count: int
    within_band: bool
    mentions_menu: bool
    banned_count: int
    hard_banned_count: int
    soft_banned_count: int
    loop_detected: bool
    five_gram_max: int
    message_type: str | None
    length_centre: int

    @classmethod
    def from_sample(cls, s: dict) -> "SampleStats | None":
        scorer = s.get("scorer")
        if scorer is None:
            return None  # error sample — exclude from picker
        # Foundation batches (Session 5+) write a combined `loop_detected` that ORs the
        # 5-gram check with the char-substring check (catches the Session 4 mura sub-
        # token loop that whitespace tokenisation misses). Older batches only carry
        # `five_gram_loop_detected`; fall back to it.
        loop_detected = scorer.get("loop_detected", scorer["five_gram_loop_detected"])
        # Foundation batches also split banned phrases into hard (conceit leaks) vs
        # soft (intro leaks the post-processor strips). Older batches collapse them
        # under banned_phrase_count — fall back by treating all banned as hard.
        total_banned = scorer["banned_phrase_count"]
        hard_banned = scorer.get("hard_banned_count", total_banned)
        soft_banned = scorer.get("soft_banned_count", 0)
        # Session 9 / Probe 2 onwards: message_type tells us which shape was asked.
        # Legacy batches (no field) fall back to the postcard centre.
        message_type = s.get("message_type")
        length_centre = MESSAGE_TYPE_CENTRES.get(message_type or "", DEFAULT_LENGTH_BAND_CENTRE)
        return cls(
            index=s["index"],
            word_count=scorer["word_count"],
            within_band=scorer["within_length_band"],
            mentions_menu=scorer["mentions_menu_item"],
            banned_count=total_banned,
            hard_banned_count=hard_banned,
            soft_banned_count=soft_banned,
            loop_detected=loop_detected,
            five_gram_max=scorer["five_gram_max_repeat"],
            message_type=message_type,
            length_centre=length_centre,
        )

    def pick_key(self) -> tuple:
        # Mirrors `Picker.kt`'s sort order. Lower is better in every component;
        # first-occurrence-wins on ties (Python's `min` is stable).
        # Stale (cross-day uniqueness) is omitted — there's no cross-day state
        # available in single-batch offline eval.
        return (
            1 if self.loop_detected else 0,        # prefer no loop
            0 if self.within_band else 1,          # prefer within band
            self.hard_banned_count,                # prefer no hard-banned (conceit leak)
            0 if self.mentions_menu else 1,        # prefer mentions menu
            self.soft_banned_count,                # soft-banned softer — PostProcessor auto-fixes
            abs(self.word_count - self.length_centre),  # tiebreak toward shape's centre
            self.index,                            # stable tiebreak
        )


def pick_best(samples: Iterable[SampleStats]) -> SampleStats:
    return min(samples, key=SampleStats.pick_key)


@dataclass
class Aggregate:
    name: str
    total: int = 0
    loops: int = 0
    out_of_band: int = 0
    banned: int = 0
    no_menu: int = 0

    def add(self, s: SampleStats) -> None:
        self.total += 1
        if s.loop_detected:
            self.loops += 1
        if not s.within_band:
            self.out_of_band += 1
        if s.banned_count > 0:
            self.banned += 1
        if not s.mentions_menu:
            self.no_menu += 1

    def report_line(self) -> str:
        def pct(n: int) -> str:
            return f"{n}/{self.total} ({n / self.total * 100:.1f}%)" if self.total else "0/0"
        return (
            f"  {self.name:18s}  "
            f"loops {pct(self.loops):16s}  "
            f"out-of-band {pct(self.out_of_band):16s}  "
            f"banned {pct(self.banned):14s}  "
            f"no-menu {pct(self.no_menu):14s}"
        )


def group_samples(samples: list[dict]) -> dict[tuple[str, int], list[SampleStats]]:
    groups: dict[tuple[str, int], list[SampleStats]] = {}
    for s in samples:
        stats = SampleStats.from_sample(s)
        if stats is None:
            continue
        key = (s["anchor_label"], s.get("jitter_index", 0))
        groups.setdefault(key, []).append(stats)
    return groups


def menus_for_anchor(samples: list[dict], anchor: str) -> dict[int, list[str]]:
    """Return jitter_index → menu_lines for one anchor. Useful for jitter-variance reporting."""
    out: dict[int, list[str]] = {}
    for s in samples:
        if s["anchor_label"] != anchor:
            continue
        idx = s.get("jitter_index", 0)
        if idx not in out and s.get("menu_lines"):
            out[idx] = s["menu_lines"]
    return out


def jaccard(a: Iterable[str], b: Iterable[str]) -> float:
    sa, sb = set(a), set(b)
    if not sa and not sb:
        return 1.0
    return len(sa & sb) / max(1, len(sa | sb))


def main() -> int:
    parser = argparse.ArgumentParser(description="Pattern N evaluator for a Wend batch JSON.")
    parser.add_argument("batch_json", type=Path)
    args = parser.parse_args()

    data = json.loads(args.batch_json.read_text())
    samples = data["samples"]
    matrix = data["matrix"]
    jitters_per_anchor = matrix.get("jitters_per_anchor", 1)
    samples_per_cell = matrix["samples_per_cell"]

    print(f"Batch: {data['batch_id']}")
    print(f"Strategy: {data['prompt_strategy']}")
    print(f"Matrix: {len(matrix['anchors'])} anchors × {jitters_per_anchor} jitters × "
          f"{len(matrix['personas'])} personas × {samples_per_cell} samples = {len(samples)}")
    print()

    groups = group_samples(samples)
    expected_per_group = samples_per_cell * len(matrix["personas"])

    raw = Aggregate("raw single-shot")
    pat2 = Aggregate("Pattern 2 (best-of-2)")
    pat3 = Aggregate(f"Pattern {samples_per_cell} (best-of-{samples_per_cell})")

    # Raw: every sample counts.
    for group in groups.values():
        for s in group:
            raw.add(s)

    # Pattern 2: for each pair, pick best.
    for group in groups.values():
        if len(group) < 2:
            continue
        for a, b in combinations(group, 2):
            pat2.add(pick_best([a, b]))

    # Pattern N: pick best of the full group.
    for group in groups.values():
        if not group:
            continue
        pat3.add(pick_best(group))

    print("=== Quality by selection mode ===")
    print(raw.report_line())
    print(pat2.report_line())
    print(pat3.report_line())
    print()

    # Jitter variance: how different are the two menus per anchor?
    if jitters_per_anchor >= 2:
        print("=== Jitter menu-overlap (Jaccard, lower = more variance) ===")
        for anchor_meta in matrix["anchors"]:
            anchor = anchor_meta["label"]
            menus = menus_for_anchor(samples, anchor)
            if len(menus) >= 2:
                idx_pairs = list(combinations(sorted(menus.keys()), 2))
                for i, j in idx_pairs:
                    j_score = jaccard(menus[i], menus[j])
                    a_size = len(menus[i])
                    b_size = len(menus[j])
                    print(f"  {anchor:32s}  j{i+1}({a_size}) vs j{j+1}({b_size})  jaccard={j_score:.2f}")
            else:
                print(f"  {anchor:32s}  only {len(menus)} jitter(s) recorded")
        print()

    # Per-anchor loop rate (raw vs Pattern N) — surfaces whether Pattern N rescues
    # the loop-attractor anchors.
    print("=== Per-anchor loop rate (raw → Pattern {n}) ===".format(n=samples_per_cell))
    by_anchor_raw: dict[str, Aggregate] = {}
    by_anchor_pat: dict[str, Aggregate] = {}
    for (anchor, _jitter), group in groups.items():
        by_anchor_raw.setdefault(anchor, Aggregate(anchor))
        by_anchor_pat.setdefault(anchor, Aggregate(anchor))
        for s in group:
            by_anchor_raw[anchor].add(s)
        if group:
            by_anchor_pat[anchor].add(pick_best(group))
    for anchor in by_anchor_raw:
        r = by_anchor_raw[anchor]
        p = by_anchor_pat[anchor]
        raw_str = f"{r.loops}/{r.total}"
        pat_str = f"{p.loops}/{p.total}"
        print(f"  {anchor:32s}  raw {raw_str:10s}  pat-{samples_per_cell} {pat_str}")
    print()

    return 0


if __name__ == "__main__":
    sys.exit(main())
