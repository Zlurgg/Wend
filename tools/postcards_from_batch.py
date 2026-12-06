#!/usr/bin/env python3
"""Emit a verbatim-postcards markdown doc from a batch JSON.

For each of the matrix's cells (anchor × jitter), runs the same Pattern N picker
as `pattern_n_eval.py` and prints the winner's full text, the menu the prompt
saw, and a one-line note about each loser (what it was beaten on).

This is the canonical "what would the user actually see?" artifact for a batch —
16 postcards out of 48 raw samples (with 3-per-cell × 16 cells), in anchor /
jitter order. Replaces the ad-hoc "pick 4 representative samples" approach used
through Session 6.

Usage:
    tools/postcards_from_batch.py docs/test-results/<batch>.json
        > docs/test-results/<batch>-postcards.md
"""

from __future__ import annotations

import argparse
import json
import sys
from collections import defaultdict
from pathlib import Path

# Reuse the picker from pattern_n_eval — single source of truth
sys.path.insert(0, str(Path(__file__).parent))
from pattern_n_eval import SampleStats, pick_best  # noqa: E402


REASONS_HUMAN = {
    "loop": "loop detected",
    "out_of_band": "out of length band",
    "hard_banned": "hard-banned phrase",
    "no_menu": "no menu mention",
    "soft_banned": "soft-banned (intro leak)",
}


def reasons_for(stats: SampleStats) -> list[str]:
    """Map a SampleStats to the list of reasons it would carry in the Picker log."""
    out = []
    if stats.loop_detected:
        out.append("loop")
    if not stats.within_band:
        out.append("out_of_band")
    if stats.hard_banned_count > 0:
        out.append("hard_banned")
    if not stats.mentions_menu:
        out.append("no_menu")
    if stats.soft_banned_count > 0:
        out.append("soft_banned")
    return out


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Emit verbatim Pattern-N-picked postcards from a batch JSON."
    )
    parser.add_argument("batch_json", type=Path)
    args = parser.parse_args()

    data = json.loads(args.batch_json.read_text())
    samples = data["samples"]

    # Preserve matrix ordering for the output
    anchor_order = [a["label"] for a in data["matrix"]["anchors"]]
    jitter_count = data["matrix"].get("jitters_per_anchor", 1)
    persona_order: list[str] = data["matrix"]["personas"]
    multi_persona = len(persona_order) > 1

    # Group by (persona, anchor, jitter); pick best per (persona, cell). For single-
    # persona batches (Sessions 4-9) this collapses to one pick per cell, preserving
    # legacy output. For Probe 3+ each cell carries N picks — one per persona — shown
    # side-by-side under the jitter heading so the persona comparison is readable.
    by_cell: dict[tuple[str, str, int], list[dict]] = defaultdict(list)
    by_cell_stats: dict[tuple[str, str, int], list[SampleStats]] = defaultdict(list)
    for s in samples:
        key = (s.get("persona", ""), s["anchor_label"], s.get("jitter_index", 0))
        stats = SampleStats.from_sample(s)
        if stats is None:
            # error sample with no scorer — still surface in the doc as an error cell
            by_cell[key].append(s)
            continue
        by_cell[key].append(s)
        by_cell_stats[key].append(stats)

    print(f"# Postcards — {data['batch_id']}")
    print()
    picks_per_cell = len(persona_order)
    total_picks = len(anchor_order) * jitter_count * picks_per_cell
    pick_note = (
        f"one per (persona, cell)" if multi_persona
        else "one per cell"
    )
    print(
        f"**Source batch:** `{args.batch_json.name}`  \n"
        f"**Strategy:** `{data['prompt_strategy']}`  \n"
        f"**Matrix:** {len(anchor_order)} anchors × {jitter_count} jitters × "
        f"{picks_per_cell} personas × {data['matrix']['samples_per_cell']} samples "
        f"= {len(samples)} raw → **{total_picks} Pattern-N picks** "
        f"({pick_note})."
    )
    print()
    print(
        "Each cell below shows the Pattern-N picker winner verbatim, the menu the "
        "prompt saw, and the rejected losers with what they were beaten on. Picker "
        "logic mirrors `Picker.kt` (loop / band / hard-banned / menu / soft-banned / "
        "length-centre tiebreak)."
    )
    print()
    print("---")
    print()

    def cell_metadata(ref: dict) -> None:
        """Emit coord + menu lines for one (anchor, jitter) cell — shared across personas."""
        coord = ref.get("jittered_coord") or {}
        menu = ref.get("menu_lines") or []
        attempts = ref.get("overpass_attempts") or 1
        attempts_note = f" (retry path: {attempts} attempts)" if attempts > 1 else ""
        if coord:
            print(
                f"\n**Coord:** `{coord.get('lat'):.4f}, {coord.get('lng'):.4f}`"
                f"{attempts_note}"
            )
        if menu:
            print("\n**Menu the prompt saw** ({n} items):".format(n=len(menu)))
            for m in menu:
                print(f"- {m}")
        else:
            print("\n*(no menu — cell errored on Overpass)*")
            err = ref.get("error")
            if err:
                print(
                    f"\n**Cell error** — stage={err['stage']!r}: "
                    f"`{err['message']}`"
                )

    def emit_pick(
        cell_samples: list[dict],
        cell_stats: list[SampleStats],
        heading_prefix: str,
    ) -> None:
        """Emit the Pattern-N winner for one (persona, anchor, jitter) cell + losers note."""
        if not cell_stats:
            return
        winner_stats = pick_best(cell_stats)
        winner_sample = next(s for s in cell_samples if s.get("index") == winner_stats.index)
        winner_text = (winner_sample.get("response_text") or "").strip()
        shape = winner_sample.get("message_type")
        shape_note = f" — *{shape}*" if shape else ""
        print(
            f"\n**{heading_prefix} — sample idx {winner_stats.index}, "
            f"{winner_stats.word_count} words**{shape_note}"
            + (f" ({', '.join(reasons_for(winner_stats))})" if reasons_for(winner_stats) else " — clean")
        )
        print()
        print("> " + winner_text.replace("\n", "\n> "))
        losers = [s for s in cell_stats if s.index != winner_stats.index]
        if losers:
            print(f"\n**Rejected losers in this (persona, cell):**" if multi_persona
                  else f"\n**Rejected losers in this cell:**")
            for loser in losers:
                rs = reasons_for(loser) or ["clean"]
                if "loop" in rs or "out_of_band" in rs:
                    tail_note = f", word_count={loser.word_count}"
                else:
                    tail_note = ""
                print(f"- idx {loser.index}: {', '.join(rs)}{tail_note}")

    for anchor in anchor_order:
        print(f"## {anchor}")
        print()
        for jitter in range(jitter_count):
            # Collect samples for this (anchor, jitter) across personas.
            cells_by_persona: list[tuple[str, list[dict], list[SampleStats]]] = []
            for persona in persona_order:
                key = (persona, anchor, jitter)
                cells_by_persona.append((persona, by_cell.get(key, []), by_cell_stats.get(key, [])))
            any_samples = any(cell_samples for _p, cell_samples, _s in cells_by_persona)

            print(f"### {anchor} — jitter {jitter + 1} of {jitter_count}")

            if not any_samples:
                print()
                print("*(no samples recorded for this cell)*")
                print()
                continue

            # Cell metadata is shared across personas — pull from whichever persona has
            # samples first.
            ref = next(s for _p, cell, _stats in cells_by_persona if cell for s in cell)
            cell_metadata(ref)

            if multi_persona:
                for persona, cell_samples, cell_stats in cells_by_persona:
                    if not cell_samples:
                        continue
                    print(f"\n#### {persona}")
                    emit_pick(cell_samples, cell_stats, heading_prefix="Picker winner")
            else:
                # Legacy single-persona format — no persona subheading, preserves the
                # pre-Probe-3 output byte-for-byte for older batches.
                persona, cell_samples, cell_stats = cells_by_persona[0]
                emit_pick(cell_samples, cell_stats, heading_prefix="Picker winner")
            print()

        print("---")
        print()

    return 0


if __name__ == "__main__":
    sys.exit(main())
