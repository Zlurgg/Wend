#!/usr/bin/env python3
"""Dump per-opener narrative view of a Probe 5 / 5b / 5c clue-cell batch.

For each opener, prints the opener text + the picked items (if v2 fixture) + the
reserve menu + the 5 lens cells with score signals. Designed for the qualitative
read pass (methodology principle #14: scorer-novel ≠ user-extractable).

Usage:
    tools/clue_cell_narrative.py <clue-cell-batch.json> <opener-fixture.json> [> narrative.md]
"""
from __future__ import annotations

import json
import pathlib
import sys
from collections import defaultdict


def main() -> int:
    if len(sys.argv) != 3:
        print(__doc__, file=sys.stderr)
        return 2

    batch = json.loads(pathlib.Path(sys.argv[1]).read_text())
    fixture = json.loads(pathlib.Path(sys.argv[2]).read_text())
    fixture_by_id = {o["opener_cell_id"]: o for o in fixture["openers"]}

    cells_by_opener = defaultdict(list)
    for c in batch["clue_cells"]:
        cells_by_opener[c["opener_cell_id"]].append(c)

    print(f"# {batch['batch_id']} narrative\n")
    print(f"- prompt strategy: `{batch.get('prompt_strategy', '?')}`")
    print(f"- opener fixture: `{batch['opener_fixture']['source_batch_id']}` "
          f"({batch['opener_fixture']['source_prompt_strategy']})")
    print(f"- {len(batch['clue_cells'])} cells across {len(cells_by_opener)} openers\n")

    for opener_id in sorted(cells_by_opener.keys()):
        fixt = fixture_by_id.get(opener_id, {})
        print(f"\n## {opener_id} — {fixt.get('anchor_label', '?')}\n")
        picked = fixt.get("picked_items", [])
        menu = fixt.get("menu", [])
        reserve = [m for m in menu if m not in picked]

        if picked:
            print("**Picked (in opener):**")
            for x in picked:
                print(f"- {x}")
            print()
        print("**Reserve (held for clues):**")
        for x in reserve:
            print(f"- {x}")
        print()
        print("**Opener:**")
        print(f"> {fixt.get('opener_text', '?')}\n")

        for c in sorted(cells_by_opener[opener_id], key=lambda x: x["lens"]):
            score = c.get("score") or {}
            novelty = score.get("novelty", "?")
            wc = score.get("word_count", "?")
            band = "✓" if score.get("within_length_band") else "✗"
            leak4a = score.get("leak_4a", "?")
            leak4b = score.get("leak_4b", "?")
            menu_mentioned = score.get("menu_items_mentioned", [])
            longest = score.get("longest_opener_overlap_words", 0)
            print(f"### {c['lens']}  ·  {novelty}  ·  wc={wc} {band}  ·  4a={leak4a}  4b={leak4b}  ·  overlap_w={longest}")
            resp = c.get("response_text") or ""
            print(f"> {resp}")
            if menu_mentioned:
                in_reserve = [m for m in menu_mentioned if m in reserve]
                in_picked = [m for m in menu_mentioned if m in picked]
                marks = []
                if in_reserve:
                    marks.append(f"reserve: {', '.join(in_reserve)}")
                if in_picked:
                    marks.append(f"opener: {', '.join(in_picked)}")
                if marks:
                    print(f"  _menu mentions →_ {' | '.join(marks)}")
            print()

    return 0


if __name__ == "__main__":
    sys.exit(main())
