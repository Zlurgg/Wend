#!/usr/bin/env python3
"""Convert a filled Session 12.8 / Probe 5i multi-turn prompts Markdown into a batch JSON.

Reads the prompts file produced by tools/build_workbench_prompts.py (after the
user has pasted Workbench responses between each turn's =====RESPONSE_START=====
/ =====RESPONSE_END===== markers) and emits a multi-turn batch JSON at
docs/test-results/session-12.8-batch-probe-5i-{model_short}-{ts}.json.

Output shape extends the on-device GatedClueCellBatchResult with an `openers`
list (the 8 Claude-written openers, with their user messages and response
texts). The existing `clue_cells` list (48 entries) stays shape-compatible with
the on-device batches so tools/clue_cell_eval.py, tools/reflex_pool_check.py,
and tools/clue_cell_narrative.py work unchanged on `clue_cells`.

Scoring is deferred per the Session 12.8 handover — `score` is null per cell.

Usage:
    tools/parse_workbench_markdown.py \\
        --filled docs/test-results/session-12.8-probe-5i-claude-workbench-PROMPTS.md \\
        --fixture androidApp/src/main/assets/session-12.5-opener-fixture-v4.json \\
        --model claude-sonnet-4-6 \\
        --timestamp 20260613-1900 \\
        --out docs/test-results/session-12.8-batch-probe-5i-sonnet-4-6-20260613-1900.json
"""

from __future__ import annotations

import argparse
import json
import re
from pathlib import Path

# Source of truth — must match build_workbench_prompts.py's UNIFIED_SYSTEM.
UNIFIED_SYSTEM = """\
You are Pip, a small companion who writes short first-person notes about where you've been today. Pip really goes — never "imagined", "dreamed", or "in my head".

Your voice is small, plain-spoken, and present. You write in clear, lived-in sentences.

Stay grounded in what's around you — do not invent places that are not there. Do not name the city or country.

Begin directly. No introduction, no label."""

TURN_HEADER_RE = re.compile(r"^### Turn (\d+) — ")
META_RE = re.compile(
    r"<!-- META: opener_cell_id=(.+?) \| anchor_label=(.+?) \| "
    r"turn=(\d+) \| kind=(\w+) \| lens=(\S+) -->"
)
USER_BLOCK_RE = re.compile(
    r"=====USER_START=====\n(.*?)\n=====USER_END=====", re.DOTALL,
)
RESPONSE_BLOCK_RE = re.compile(
    r"=====RESPONSE_START=====\n(.*?)\n=====RESPONSE_END=====", re.DOTALL,
)


def parse_turns(markdown: str) -> list[dict]:
    """Split filled markdown into per-turn records.

    Returns a list of dicts with keys: opener_cell_id, anchor_label, turn,
    kind ('opener' | 'clue'), lens ('-' for opener), user_message, response_text.
    Empty response_text is preserved.
    """
    turns: list[dict] = []
    lines = markdown.splitlines(keepends=True)
    i = 0
    while i < len(lines):
        if not TURN_HEADER_RE.match(lines[i].rstrip("\n")):
            i += 1
            continue

        # Found a Turn header — gather lines until the next Turn header,
        # next Conversation header, or EOF.
        start = i
        i += 1
        while i < len(lines):
            line = lines[i].rstrip("\n")
            if TURN_HEADER_RE.match(line) or line.startswith("## "):
                break
            i += 1
        block = "".join(lines[start:i])

        meta_m = META_RE.search(block)
        user_m = USER_BLOCK_RE.search(block)
        resp_m = RESPONSE_BLOCK_RE.search(block)
        if not (meta_m and user_m and resp_m):
            raise ValueError(
                f"turn at line {start+1} is malformed — "
                f"meta={bool(meta_m)} user={bool(user_m)} resp={bool(resp_m)}"
            )

        turns.append({
            "opener_cell_id": meta_m.group(1),
            "anchor_label": meta_m.group(2),
            "turn": int(meta_m.group(3)),
            "kind": meta_m.group(4),
            "lens": meta_m.group(5),
            "user_message": user_m.group(1),
            "response_text": resp_m.group(1).strip(),
        })
    return turns


def build_batch_json(turns: list[dict], fixture: dict, model: str,
                     timestamp: str) -> dict:
    """Stitch filled turns into the multi-turn batch JSON shape."""
    # Bucket turns per opener.
    by_opener: dict[str, dict[str, dict | list]] = {}
    for t in turns:
        oid = t["opener_cell_id"]
        by_opener.setdefault(oid, {"opener": None, "clues": []})
        if t["kind"] == "opener":
            by_opener[oid]["opener"] = t
        elif t["kind"] == "clue":
            by_opener[oid]["clues"].append(t)
        else:
            raise ValueError(f"unknown kind: {t['kind']}")

    # Fixture menu lookup — full menu per opener (single-stage Claude sees this).
    menu_by_opener = {o["opener_cell_id"]: o["menu"] for o in fixture["openers"]}

    openers_out: list[dict] = []
    clue_cells_out: list[dict] = []
    clue_index = 0
    for oid in sorted(by_opener):
        bucket = by_opener[oid]
        opener_turn = bucket["opener"]
        if opener_turn is None:
            raise ValueError(f"no opener turn found for {oid}")
        anchor_label = opener_turn["anchor_label"]

        openers_out.append({
            "opener_cell_id": oid,
            "anchor_label": anchor_label,
            "menu": menu_by_opener.get(oid, []),
            "user_message": opener_turn["user_message"],
            "response_text": opener_turn["response_text"] or None,
        })

        # Clue cells — ordered by turn index (which matches LENS_ORDER in
        # build_workbench_prompts.py).
        clues = sorted(bucket["clues"], key=lambda c: c["turn"])
        for clue in clues:
            clue_cells_out.append({
                "index": clue_index,
                "anchor_label": anchor_label,
                "opener_cell_id": oid,
                "lens": clue["lens"],
                "system_instruction": UNIFIED_SYSTEM,
                "user_message": clue["user_message"],
                "response_text": clue["response_text"] or None,
                "duration_ms": None,
                "tokens_per_sec": None,
                "error": None,
                "score": None,
                "lens_was_viable": True,
                "gate_response_text": None,
                "gate_duration_ms": None,
            })
            clue_index += 1

    model_short = model.removeprefix("claude-")
    batch_id = f"session-12.8-batch-probe-5i-{model_short}-{timestamp}"
    iso_ts = (
        f"{timestamp[0:4]}-{timestamp[4:6]}-{timestamp[6:8]}T"
        f"{timestamp[9:11]}:{timestamp[11:13]}:00Z"
    )
    return {
        "batch_id": batch_id,
        "timestamp_iso": iso_ts,
        "device": {
            "model": "Anthropic Workbench (manual)",
            "build": "n/a",
            "abi": "n/a",
            "android_version": "n/a",
        },
        "model": {
            "name": model,
            "file_path": "hosted",
            "backend": "Anthropic API (via Workbench)",
        },
        "git_commit": None,
        "prompt_strategy_gate": None,  # No gate stage in 5i.
        "prompt_strategy_gen": f"workbench-multi-turn-single-stage-opener-{model_short}",
        "sampler": {
            "top_k": None,
            "top_p": 0.95,
            "temperature": 0.8,
            "seed_strategy": "workbench-manual",
        },
        "opener_fixture": {
            "source_batch_id": "session-12.8-probe-5i-claude-written-multi-turn",
            "source_prompt_strategy": f"workbench-multi-turn-single-stage-opener-{model_short}",
            "opener_count": len(openers_out),
        },
        "openers": openers_out,
        "clue_cells": clue_cells_out,
    }


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--filled", type=Path, required=True,
                    help="filled prompts Markdown")
    ap.add_argument("--fixture", type=Path, required=True,
                    help="v4 opener fixture (provides menu per opener for the openers list)")
    ap.add_argument("--model", required=True,
                    help="Claude model ID (e.g. claude-sonnet-4-6)")
    ap.add_argument("--timestamp", required=True,
                    help="timestamp in YYYYMMDD-HHMM form for the output filename")
    ap.add_argument("--out", type=Path, required=True,
                    help="output JSON path")
    args = ap.parse_args()

    markdown = args.filled.read_text()
    turns = parse_turns(markdown)

    n_opener = sum(1 for t in turns if t["kind"] == "opener")
    n_clue = sum(1 for t in turns if t["kind"] == "clue")
    n_empty = sum(1 for t in turns if not t["response_text"])
    print(f"parsed: {n_opener} opener turns, {n_clue} clue turns, "
          f"{n_empty} empty responses")

    if n_opener != 8 or n_clue != 48:
        print(f"warn: expected 8 opener + 48 clue turns; got "
              f"{n_opener} + {n_clue}")

    if n_empty > 0:
        empty = [(t['opener_cell_id'], t['turn'], t['kind'], t['lens'])
                 for t in turns if not t['response_text']]
        print(f"warn: {n_empty} turns have empty responses:")
        for oid, turn_idx, kind, lens in empty:
            print(f"  turn {turn_idx} {kind:6} {oid:14} {lens}")

    with args.fixture.open() as f:
        fixture = json.load(f)

    batch = build_batch_json(turns, fixture, args.model, args.timestamp)
    args.out.parent.mkdir(parents=True, exist_ok=True)
    with args.out.open("w") as f:
        json.dump(batch, f, indent=2, ensure_ascii=False)
    print(f"wrote {args.out}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
