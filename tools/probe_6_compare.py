#!/usr/bin/env python3
"""Probe 6 diagnostic comparison — side-by-side read for the 8 baseline-strong cells.

For the 8 cells where v8 seed-288 produced a named locale anchor (Session 13.1's
canonical evidence — kaba, エビスや, scone, Aubaine, Trafalgar Square,
St Stephen's Tavern, Japanese script, Kawag-j2 characters), lay out the v8
baseline pick, the only roll-rotated evidence on disk (v9 seed-5288), the
Probe 6 N=3 picked candidate, and all 3 Probe 6 candidates with their
distinctiveness scores.

Usage:
    python3 tools/probe_6_compare.py path/to/probe-6-batch.json

Reference batches are pinned to specific filenames in docs/test-results/ — same
v4 opener fixture, same model, same gate seeds across runs.

The v9 seed-5288 column is the only "different sampler roll" data we have on
disk; the v9 prompts were reverted in Session 13.1 but the seed-rotation
evidence still tells us the reachable distribution under sampler variance —
the design rationale for Probe 6 (principle #1 + #23).
"""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path
from typing import Any

REPO = Path(__file__).resolve().parent.parent
TEST_RESULTS = REPO / "docs" / "test-results"

V8_BASELINE_SEED_288 = (
    TEST_RESULTS / "session-12.7-batch-probe-5h-clue-cells-v8-20260615-0951.json"
)
V9_DISTINCTIVENESS_SEED_5288 = (
    TEST_RESULTS / "session-12.7-batch-probe-5h-clue-cells-v8-20260615-1253.json"
)

# The 8 baseline-strong cells from Session 13.1 — each one a (opener, lens) where
# v8 seed-288 produced a named locale anchor that v9 then suppressed (in 5/8
# cases) or that seed-rotation recovered (3/8 cases).
#
# `match_tokens` is the list of case-insensitive substrings that count as a hit
# for the auto-tally. Multiple tokens to handle aspect-level anchors (e.g.
# Kawag-j2 / LINGUIST passes if the response names characters OR Japanese script
# at all — the baseline-strong signal there was "writes out anything specific
# about the writing", not one exact word).
BASELINE_STRONG_CELLS: list[tuple[str, str, str, list[str]]] = [
    ("Jerusalem-j1", "WATCHER",  "*kaba*",                     ["kaba"]),
    ("Kawag-j1",     "WALKER",   "エビスや + red telephone box", ["エビスや", "telephone box"]),
    ("London-j4",    "WALKER",   "Trafalgar Square",           ["trafalgar"]),
    ("Kawag-j1",     "LINGUIST", "Japanese characters",        ["japanese", "kanji", "hiragana", "katakana", "エビスや", "産地"]),
    ("Kawag-j2",     "LINGUIST", "characters (any locale-named)", ["japanese", "kanji", "hiragana", "characters near"]),
    ("London-j4",    "LINGUIST", "Aubaine",                    ["aubaine"]),
    ("London-j2",    "FORAGER",  "scone",                      ["scone"]),
    ("London-j2",    "WATCHER",  "St Stephen's Tavern",        ["stephen", "tavern"]),
]


def load_batch(path: Path) -> dict[str, Any]:
    if not path.exists():
        sys.exit(f"missing batch JSON: {path}")
    with path.open() as f:
        return json.load(f)


def find_cell(batch: dict[str, Any], opener_id: str, lens: str) -> dict[str, Any] | None:
    for cell in batch["clue_cells"]:
        if cell["opener_cell_id"] == opener_id and cell["lens"] == lens:
            return cell
    return None


def fmt_response(cell: dict[str, Any] | None, max_len: int = 240) -> str:
    if cell is None:
        return "<cell missing from batch>"
    if not cell.get("lens_was_viable", True):
        return f"<gate said no: {cell.get('gate_response_text', '?')!r}>"
    text = cell.get("response_text")
    if text is None:
        err = cell.get("error") or {}
        return f"<no response_text — error: {err.get('stage')}:{err.get('message')}>"
    flat = " ".join(text.split())
    return flat if len(flat) <= max_len else flat[: max_len - 1] + "…"


def fmt_score_block(block: dict[str, Any] | None) -> str:
    if block is None:
        return "score=<missing>"
    return (
        f"menu={block['menu_mentions']:>1}  "
        f"non_latin={'Y' if block['non_latin_chars'] else '.'}  "
        f"italic={'Y' if block['italic_emphasis'] else '.'}  "
        f"proper={block['proper_nouns']:>1}  "
        f"composite={block['composite']:.2f}"
    )


def render_probe6_cell(cell: dict[str, Any] | None) -> str:
    if cell is None:
        return "  <cell missing>\n"
    if not cell.get("lens_was_viable", True):
        return f"  <gate said no: {cell.get('gate_response_text','?')!r}>\n"
    picked_idx = cell.get("picked_candidate_index")
    lines = []
    for cand in cell.get("candidates", []):
        marker = " ★" if cand["candidate_index"] == picked_idx else "  "
        text = cand.get("response_text") or "<error>"
        flat = " ".join(text.split())
        snip = flat if len(flat) <= 220 else flat[:219] + "…"
        lines.append(f"   {marker} #{cand['candidate_index']} (seed={cand['seed']})  {fmt_score_block(cand.get('score'))}")
        lines.append(f"        {snip}")
    return "\n".join(lines) + "\n"


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("probe6", type=Path, help="Path to Probe 6 multi-candidate batch JSON")
    p.add_argument(
        "--baseline",
        type=Path,
        default=V8_BASELINE_SEED_288,
        help=f"v8 seed-288 baseline batch (default: {V8_BASELINE_SEED_288.name})",
    )
    p.add_argument(
        "--rotated",
        type=Path,
        default=V9_DISTINCTIVENESS_SEED_5288,
        help=f"v9 seed-5288 roll-rotation batch (default: {V9_DISTINCTIVENESS_SEED_5288.name})",
    )
    args = p.parse_args()

    baseline = load_batch(args.baseline)
    rotated = load_batch(args.rotated)
    probe6 = load_batch(args.probe6)

    print(f"# Probe 6 baseline-strong-cell comparison\n")
    print(f"v8 baseline (seed-288): {args.baseline.name}")
    print(f"v9 rotated (seed-5288): {args.rotated.name}  [prompts reverted in 13.1; sampler-only evidence]")
    print(f"Probe 6 batch:          {args.probe6.name}")
    print(f"                        N={probe6.get('candidates_per_cell', '?')} candidates per cell")
    print()

    strong, weak, missed = 0, 0, 0
    for opener_id, lens, anchor_label, match_tokens in BASELINE_STRONG_CELLS:
        b_cell = find_cell(baseline, opener_id, lens)
        r_cell = find_cell(rotated, opener_id, lens)
        p_cell = find_cell(probe6, opener_id, lens)

        print(f"## {opener_id} / {lens}    [baseline-strong: {anchor_label}]")
        print()
        print(f"  v8 s288   : {fmt_response(b_cell)}")
        print(f"  v9 s5288  : {fmt_response(r_cell)}")
        print(f"  Probe 6 ★ : {fmt_response(p_cell)}")
        print()
        print(f"  Probe 6 candidates:")
        print(render_probe6_cell(p_cell))

        # Recovery heuristic — any of the [match_tokens] case-insensitive substring
        # in any Probe 6 candidate's response_text. STRONG if the picked one hits,
        # WEAK if some non-picked candidate hits, MISSED otherwise. Not load-bearing
        # — the qualitative read above is the actual signal.
        picked_text = ((p_cell or {}).get("response_text") or "").lower()
        per_cand_text = [
            (c.get("response_text") or "").lower()
            for c in (p_cell or {}).get("candidates", [])
        ]
        any_token_in = lambda text: any(t.lower() in text for t in match_tokens)
        if any_token_in(picked_text):
            verdict = "STRONG  (picked candidate hits a baseline-anchor token)"
            strong += 1
        elif any(any_token_in(t) for t in per_cand_text):
            verdict = "WEAK    (some candidate hits an anchor token, picker chose differently)"
            weak += 1
        else:
            verdict = "MISSED  (no candidate hits any anchor token)"
            missed += 1
        print(f"  verdict   : {verdict}  [match: {match_tokens}]")
        print()
        print("-" * 80)
        print()

    print()
    print("# Tally (heuristic — substring of the named anchor token across Probe 6 candidates)")
    print(f"  STRONG : {strong}/8  (picker selected the anchor)")
    print(f"  WEAK   : {weak}/8    (anchor reached by some candidate, picker chose differently)")
    print(f"  MISSED : {missed}/8  (no candidate reached the anchor)")
    print()
    print("Against handover success thresholds:")
    print("  Strong success : ≥6 STRONG  → Probe 6 framework locks in canonical for clue cells")
    print("  Weak success   : 3-5 STRONG → maps model-floor cells; weak/missed need a different lever")
    print("  Failure        : ≤2 STRONG  → framework lever has a ceiling; Q4 hosted conversation moves")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
