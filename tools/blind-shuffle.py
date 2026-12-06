#!/usr/bin/env python3
"""Blind-shuffle a Wend Session 3 batch JSON for the dev to score persona identification.

Reads the batch file written by the harness, strips persona / anchor labels from each
sample, prints the samples numbered in randomised order, and writes a reveal key file
alongside the input so the dev can score the blind read.

Usage:
    tools/blind-shuffle.py docs/test-results/session-3-batch-20260605-1430.json

The shuffled output goes to stdout (read it without scrolling back to the input file).
The reveal key is written to <input>.reveal.json next to the input.

The seed is derived from the batch_id so re-running produces the same order, but it
can be overridden with `--seed <int>` if a specific order is wanted.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import random
import sys
from pathlib import Path


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("batch_file", type=Path, help="Batch JSON file written by the harness")
    parser.add_argument("--seed", type=int, default=None, help="Optional shuffle seed")
    args = parser.parse_args(argv)

    if not args.batch_file.exists():
        print(f"no such file: {args.batch_file}", file=sys.stderr)
        return 1

    with args.batch_file.open() as f:
        batch = json.load(f)

    samples = batch.get("samples", [])
    if not samples:
        print("batch has no samples", file=sys.stderr)
        return 1

    # Pull only the samples that actually have output text. Error rows are skipped from
    # the blind read but still listed in the reveal key so the dev can see what was dropped.
    candidates = []
    skipped = []
    for s in samples:
        text = s.get("response_text")
        if text:
            candidates.append(s)
        else:
            skipped.append(s)

    seed = args.seed if args.seed is not None else _seed_from_batch_id(batch.get("batch_id", ""))
    rng = random.Random(seed)
    order = list(range(len(candidates)))
    rng.shuffle(order)

    reveal: list[dict] = []
    print(f"# Blind read — batch {batch.get('batch_id', '?')}")
    print(f"# Strategy: {batch.get('prompt_strategy', '?')}    Seed: {seed}")
    print(f"# {len(candidates)} samples (skipped {len(skipped)} error rows).")
    print("# Guess persona for each before opening the reveal file.")
    print()

    for display_idx, src_idx in enumerate(order, start=1):
        s = candidates[src_idx]
        print(f"## Sample {display_idx}")
        print()
        text = s["response_text"].strip()
        words = text.split()
        if len(words) > 400:
            text = " ".join(words[:400]) + f"\n\n[truncated — sample is {len(words)} words; tail elided]"
        print(text)
        print()
        print("-" * 72)
        print()
        reveal.append({
            "display_index": display_idx,
            "original_index": s.get("index"),
            "persona": s.get("persona"),
            "anchor": s.get("anchor_label"),
            "scorer": s.get("scorer"),
        })

    reveal_path = args.batch_file.with_suffix(".reveal.json")
    with reveal_path.open("w") as f:
        json.dump(
            {
                "batch_id": batch.get("batch_id"),
                "prompt_strategy": batch.get("prompt_strategy"),
                "seed": seed,
                "reveal": reveal,
                "skipped_error_rows": [
                    {
                        "original_index": s.get("index"),
                        "persona": s.get("persona"),
                        "anchor": s.get("anchor_label"),
                        "error": s.get("error"),
                    }
                    for s in skipped
                ],
            },
            f,
            indent=2,
        )
    print(f"# Reveal written to {reveal_path}", file=sys.stderr)
    return 0


def _seed_from_batch_id(batch_id: str) -> int:
    if not batch_id:
        return 0
    digest = hashlib.sha256(batch_id.encode("utf-8")).digest()
    return int.from_bytes(digest[:4], "big")


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
