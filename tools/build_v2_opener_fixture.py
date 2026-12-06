#!/usr/bin/env python3
"""Build session-12.5-opener-fixture-v2.json from a TwoStageOpenerBatchResult JSON.

Reads the two-stage opener batch (output of TwoStageOpenerRunner) and the v1 opener
fixture (session-11-opener-fixture.json). For each of the 8 v1 cells (London-j2,
London-j4, Kawag-j1, Kawag-j2, Jerusalem-j1, Jerusalem-j2, Venice-j1, Venice-j3),
extracts the picked writer attempt's response and the planner's picked items.

Carries over identified_clues from the v1 fixture verbatim — they're per-cell
curated and tied to the menu (which is unchanged because both batches replayed
Probe 4's menus).

Usage:
    tools/build_v2_opener_fixture.py <two-stage-batch.json> <v1-fixture.json> > v2-fixture.json
"""
from __future__ import annotations

import json
import pathlib
import sys
from datetime import datetime, timezone


V1_CELLS = [
    ("Central London", 1, "London-j2"),
    ("Central London", 3, "London-j4"),
    ("Mt Fuji (Kawaguchiko)", 0, "Kawag-j1"),
    ("Mt Fuji (Kawaguchiko)", 1, "Kawag-j2"),
    ("Old City of Jerusalem", 0, "Jerusalem-j1"),
    ("Old City of Jerusalem", 1, "Jerusalem-j2"),
    ("Venice (San Marco)", 0, "Venice-j1"),
    ("Venice (San Marco)", 2, "Venice-j3"),
]


def main() -> int:
    if len(sys.argv) != 3:
        print(__doc__, file=sys.stderr)
        return 2

    two_stage_path = pathlib.Path(sys.argv[1])
    v1_path = pathlib.Path(sys.argv[2])

    two_stage = json.loads(two_stage_path.read_text())
    v1 = json.loads(v1_path.read_text())

    v1_by_cell = {(o["anchor_label"], o["jitter_index"]): o for o in v1["openers"]}
    cells_by_key = {(c["anchor_label"], c["jitter_index"]): c for c in two_stage["cells"]}

    openers = []
    for anchor, jitter, cell_id in V1_CELLS:
        cell = cells_by_key.get((anchor, jitter))
        if cell is None:
            print(f"WARNING: no two-stage cell for ({anchor}, j{jitter})", file=sys.stderr)
            continue
        if cell.get("error"):
            print(f"WARNING: {cell_id} has error: {cell['error']}", file=sys.stderr)
            continue
        picked_idx = cell.get("picked_attempt_index")
        if picked_idx is None:
            print(f"WARNING: {cell_id} has no picked_attempt_index", file=sys.stderr)
            continue
        attempts = cell["writer_attempts"]
        picked_attempt = attempts[picked_idx]
        opener_text = picked_attempt.get("response_text")
        if not opener_text:
            print(f"WARNING: {cell_id} picked attempt has no response_text", file=sys.stderr)
            continue
        v1_opener = v1_by_cell.get((anchor, jitter))
        if v1_opener is None:
            print(f"WARNING: no v1 cell for ({anchor}, j{jitter})", file=sys.stderr)
            continue
        openers.append({
            "opener_cell_id": cell_id,
            "anchor_label": anchor,
            "jitter_index": jitter,
            "jittered_coord": cell["jittered_coord"],
            "menu": cell["menu"],
            "opener_text": opener_text,
            "identified_clues": v1_opener["identified_clues"],
            "picked_items": cell["picked_items"],
        })

    out = {
        "captured_at": datetime.now(timezone.utc).strftime("%Y-%m-%d"),
        "source_batch_id": two_stage["batch_id"],
        "source_prompt_strategy": two_stage.get("prompt_strategy_writer", "two-stage"),
        "openers": openers,
    }
    json.dump(out, sys.stdout, indent=2, ensure_ascii=False)
    print()
    return 0


if __name__ == "__main__":
    sys.exit(main())
