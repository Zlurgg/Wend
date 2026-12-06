#!/usr/bin/env python3
"""Offline evaluator for Session 12 / Probe 5 clue-cell batches.

Reads a batch JSON produced by ClueCellRunner and reports:

  - Per-lens novelty rate (NEW_MENU_ITEM / NEW_DETAIL / REPEAT / SILENT).
  - Per-opener completeness — how many of the 3 lenses produced novel clues.
  - Leak4a (anchor-name echo) and Leak4b (out-of-menu landmark) counts, split per-anchor.
  - CoherenceFlag distribution.
  - Opener-regurgitation count and longest-overlap distribution.
  - Word-count distribution per lens.
  - Verbatim "best clue per anchor" sampling for the results doc.

Usage:
    tools/clue_cell_eval.py docs/test-results/session-12-batch-probe-5-clue-cells-<ts>.json
"""

from __future__ import annotations

import argparse
import json
import sys
from collections import Counter, defaultdict
from pathlib import Path


def load(path: Path) -> dict:
    with path.open() as f:
        return json.load(f)


def fmt_pct(n: int, total: int) -> str:
    if total == 0:
        return "n/a"
    return f"{n}/{total} ({100.0 * n / total:.0f}%)"


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("batch", type=Path)
    ap.add_argument("--verbose", action="store_true", help="dump per-cell rows")
    ap.add_argument(
        "--baseline",
        type=Path,
        help="optional Probe 5 baseline JSON to diff against. Emits a side-by-side "
        "table of every (opener, lens) cell shared between the two batches so the "
        "12.5 prompt-tightening uplift can be read directly.",
    )
    args = ap.parse_args()

    batch = load(args.batch)
    cells = batch["clue_cells"]
    n = len(cells)
    # Session 12.6 — Probe 5f writes `prompt_strategy_gen` + `prompt_strategy_gate`
    # instead of a single `prompt_strategy`. Tolerate either schema.
    strategy = batch.get("prompt_strategy") or batch.get("prompt_strategy_gen", "?")
    gate_strategy = batch.get("prompt_strategy_gate")
    print(f"# Probe 5 — {batch['batch_id']}")
    print(f"strategy={strategy}  cells={n}  model={batch['model']['name']}")
    if gate_strategy:
        print(f"gate_strategy={gate_strategy}")
    print(f"opener_fixture={batch['opener_fixture']['source_batch_id']} ({batch['opener_fixture']['opener_count']} openers)")
    print()

    # ---------------- Lens viability summary (Probe 5f gate) ----------------
    has_viability = any("lens_was_viable" in c for c in cells)
    if has_viability:
        print("## Lens viability gate")
        print()
        gate_by_lens: dict[str, dict[str, int]] = defaultdict(lambda: {"yes": 0, "no": 0, "ungated": 0})
        for cell in cells:
            lens = cell["lens"]
            if cell.get("gate_response_text") is None:
                gate_by_lens[lens]["ungated"] += 1
            elif cell.get("lens_was_viable", True):
                gate_by_lens[lens]["yes"] += 1
            else:
                gate_by_lens[lens]["no"] += 1
        print("| Lens | yes | no (skipped) | ungated (always-on) |")
        print("|---|---|---|---|")
        for lens in sorted(gate_by_lens):
            g = gate_by_lens[lens]
            print(f"| {lens} | {g['yes']} | {g['no']} | {g['ungated']} |")
        print()

    # ---------------- Per-lens novelty rate ----------------
    by_lens: dict[str, list[dict]] = defaultdict(list)
    for cell in cells:
        by_lens[cell["lens"]].append(cell)

    print("## Per-lens novelty rate")
    print()
    print("| Lens | Novel (NEW_MENU_ITEM + NEW_DETAIL) | Repeat | Silent | New-menu | New-detail |")
    print("|---|---|---|---|---|---|")
    for lens, lens_cells in sorted(by_lens.items()):
        nov = [c for c in lens_cells if c.get("score")]
        nm = sum(1 for c in nov if c["score"]["novelty"] == "NEW_MENU_ITEM")
        nd = sum(1 for c in nov if c["score"]["novelty"] == "NEW_DETAIL")
        rp = sum(1 for c in nov if c["score"]["novelty"] == "REPEAT")
        sl = sum(1 for c in nov if c["score"]["novelty"] == "SILENT")
        novel = nm + nd
        total = len(nov)
        print(
            f"| {lens} | {fmt_pct(novel, total)} | {fmt_pct(rp, total)} | {fmt_pct(sl, total)} | "
            f"{nm} | {nd} |"
        )
    print()

    # ---------------- Per-opener completeness ----------------
    by_opener: dict[str, list[dict]] = defaultdict(list)
    for cell in cells:
        by_opener[cell["opener_cell_id"]].append(cell)
    # Discover lenses dynamically — Probe 5b grew to 5 lenses, Probe 5d/5e/5f to 6.
    lens_order = sorted(by_lens.keys())
    print(f"## Per-opener completeness (how many of {len(lens_order)} lenses were novel)")
    print()
    short_map = {"NEW_MENU_ITEM": "NMI", "NEW_DETAIL": "ND", "REPEAT": "RPT", "SILENT": "SIL"}
    print("| Opener | " + " | ".join(lens_order) + " | Novel lenses |")
    print("|" + "---|" * (len(lens_order) + 2))
    completeness_counts = Counter()
    for opener_id in sorted(by_opener.keys()):
        opener_cells_by_lens = {c["lens"]: c for c in by_opener[opener_id]}
        cols = []
        novel_n = 0
        for lens in lens_order:
            cell = opener_cells_by_lens.get(lens)
            if cell is None:
                cols.append("—")
                continue
            score = cell.get("score")
            if not score:
                # Probe 5f — distinguish "gate skipped" from "engine errored."
                if cell.get("lens_was_viable") is False:
                    cols.append("(skip)")
                else:
                    cols.append("(err)")
                continue
            nov = score["novelty"]
            cols.append(short_map.get(nov, nov))
            if nov in ("NEW_MENU_ITEM", "NEW_DETAIL"):
                novel_n += 1
        completeness_counts[novel_n] += 1
        print(f"| {opener_id} | " + " | ".join(cols) + f" | {novel_n}/{len(lens_order)} |")
    print()
    total_lenses = len(lens_order)
    print("Completeness distribution:",
          ", ".join(f"{k}/{total_lenses}: {v}" for k, v in sorted(completeness_counts.items(), reverse=True)))
    print()

    # ---------------- Leak split ----------------
    print("## Leak rate (4a header-echo vs 4b out-of-menu landmark)")
    print()
    print("| Anchor | 4a (ONCE+MULT) | 4b (NAMED_LANDMARK) | Landmarks |")
    print("|---|---|---|---|")
    by_anchor: dict[str, list[dict]] = defaultdict(list)
    for cell in cells:
        by_anchor[cell["anchor_label"]].append(cell)
    total_4a = 0
    total_4b = 0
    for anchor in sorted(by_anchor.keys()):
        a_cells = [c for c in by_anchor[anchor] if c.get("score")]
        a4 = sum(1 for c in a_cells if c["score"]["leak_4a"] != "NONE")
        b4 = sum(1 for c in a_cells if c["score"]["leak_4b"] != "NONE")
        landmarks = [c["score"].get("named_landmark") for c in a_cells if c["score"].get("named_landmark")]
        total_4a += a4
        total_4b += b4
        print(f"| {anchor} | {fmt_pct(a4, len(a_cells))} | {fmt_pct(b4, len(a_cells))} | {', '.join(landmarks) or '—'} |")
    print(f"| **Total** | **{fmt_pct(total_4a, n)}** | **{fmt_pct(total_4b, n)}** | |")
    print()

    # ---------------- Coherence ----------------
    coh_counter = Counter(c["score"]["coherence_flag"] for c in cells if c.get("score"))
    print("## Coherence flags")
    for flag, count in coh_counter.most_common():
        print(f"  {flag}: {count}/{n}")
    print()

    # ---------------- Opener regurgitation ----------------
    regurgitated_cells = [c for c in cells if c.get("score") and c["score"]["opener_regurgitated"]]
    overlap_max = sorted(
        (c["score"]["longest_opener_overlap_words"], c["opener_cell_id"], c["lens"])
        for c in cells if c.get("score")
    )
    print("## Opener regurgitation (CLUE_VOICE under-suppression marker)")
    print(f"  flagged: {fmt_pct(len(regurgitated_cells), n)}")
    print("  Top 5 longest opener overlaps:")
    for run_words, opener_id, lens in overlap_max[-5:][::-1]:
        print(f"    {run_words:3} words  {opener_id:14} {lens}")
    print()

    # ---------------- Length distribution ----------------
    print("## Word-count distribution per lens")
    print()
    print("| Lens | min | median | max | within band (10..80) |")
    print("|---|---|---|---|---|")
    for lens, lens_cells in sorted(by_lens.items()):
        wcs = sorted(c["score"]["word_count"] for c in lens_cells if c.get("score"))
        if not wcs:
            continue
        median = wcs[len(wcs) // 2]
        within = sum(1 for c in lens_cells if c.get("score") and c["score"]["within_length_band"])
        print(f"| {lens} | {wcs[0]} | {median} | {wcs[-1]} | {fmt_pct(within, len(lens_cells))} |")
    print()

    # ---------------- Best clue per anchor (verbatim) ----------------
    print("## Best clue per anchor (verbatim — for results doc)")
    print()
    for anchor in sorted(by_anchor.keys()):
        a_cells = [c for c in by_anchor[anchor] if c.get("score") and c["score"]["novelty"] in ("NEW_MENU_ITEM", "NEW_DETAIL")]
        if not a_cells:
            print(f"### {anchor}\n(no novel clues)\n")
            continue
        # Prefer NEW_MENU_ITEM over NEW_DETAIL; tiebreak on word count toward 30.
        a_cells.sort(key=lambda c: (
            0 if c["score"]["novelty"] == "NEW_MENU_ITEM" else 1,
            abs(c["score"]["word_count"] - 30),
        ))
        best = a_cells[0]
        print(f"### {anchor} — {best['opener_cell_id']} / {best['lens']} ({best['score']['novelty']}, {best['score']['word_count']}w)")
        print()
        print(f"> {best['response_text']}")
        print()

    # ---------------- Baseline diff (Probe 5 vs Probe 5b) ----------------
    if args.baseline:
        baseline = load(args.baseline)
        baseline_by_key = {
            (c["opener_cell_id"], c["lens"]): c for c in baseline["clue_cells"]
        }
        current_by_key = {
            (c["opener_cell_id"], c["lens"]): c for c in cells
        }
        shared = sorted(set(baseline_by_key.keys()) & set(current_by_key.keys()))
        print()
        print(f"## Baseline diff — {len(shared)} shared (opener, lens) cells")
        print(f"baseline batch: {baseline['batch_id']}")
        print(f"current  batch: {batch['batch_id']}")
        print()
        for opener_id, lens in shared:
            b = baseline_by_key[(opener_id, lens)]
            c = current_by_key[(opener_id, lens)]
            print(f"### {opener_id} / {lens}")
            b_nov = b.get("score", {}).get("novelty", "?")
            c_nov = c.get("score", {}).get("novelty", "?")
            b_wc = b.get("score", {}).get("word_count", "?")
            c_wc = c.get("score", {}).get("word_count", "?")
            print(f"- v1 ({b_nov}, {b_wc}w): {b.get('response_text', '(err)')}")
            print(f"- v2 ({c_nov}, {c_wc}w): {c.get('response_text', '(err)')}")
            print()

        # New-lens cells (Architect + Linguist) — verbatim dump per opener.
        new_lenses = set(current_by_key.keys()) - set(baseline_by_key.keys())
        if new_lenses:
            print()
            print(f"## New-lens cells (no baseline) — {len(new_lenses)} cells")
            print()
            for opener_id, lens in sorted(new_lenses):
                c = current_by_key[(opener_id, lens)]
                nov = c.get("score", {}).get("novelty", "?")
                wc = c.get("score", {}).get("word_count", "?")
                leak4a = c.get("score", {}).get("leak_4a", "?")
                leak4b = c.get("score", {}).get("leak_4b", "?")
                print(f"### {opener_id} / {lens} ({nov}, {wc}w, 4a={leak4a}, 4b={leak4b})")
                print(f"> {c.get('response_text', '(err)')}")
                print()

    # ---------------- Verbose mode: per-cell dump ----------------
    if args.verbose:
        print()
        print("## Per-cell dump")
        for cell in cells:
            score = cell.get("score") or {}
            print()
            print(f"### {cell['opener_cell_id']} / {cell['lens']} "
                  f"(idx={cell['index']}, {score.get('word_count', '?')}w, "
                  f"{score.get('novelty', '?')}, leak4a={score.get('leak_4a', '?')}, "
                  f"leak4b={score.get('leak_4b', '?')})")
            print(f"> {cell.get('response_text', '(error)')}")

    return 0


if __name__ == "__main__":
    sys.exit(main())
