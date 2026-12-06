#!/usr/bin/env python3
"""Reflex-pool measurement for a Wend batch JSON.

Counts category vocabulary across the 16 Pattern-N-picked winners — surfaces the
'1B reflex pool' finding (project-1b-reflex-pool memory): at small-model scale, a
constant prompt + sampler-only variance produces a constant lexical reflex pool
across days/anchors.

Tokens are matched as case-insensitive word-boundary regexes, so 'old' matches
'old' but not 'told'/'hold'/'sold'. Multi-word tokens ('really good') match with
flexible whitespace between words.

Categories are kept at the top of the file so future probes can extend them
without changing the tool's contract. Numbers from this tool are the reference
reading for cross-batch comparison (Session 6 → Probe 1 → Probe N).

Usage:
    tools/reflex_pool_check.py docs/test-results/<batch>.json
    tools/reflex_pool_check.py --persona Watcher docs/test-results/<batch>.json

The --persona flag filters samples to one persona before grouping by cell, so
Probe 3-style multi-persona batches can be sliced into per-persona reflex pools
for comparing where each domain-of-attention persona pulls vocabulary.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from collections import defaultdict
from pathlib import Path

# Reuse the picker from pattern_n_eval — single source of truth across tools.
sys.path.insert(0, str(Path(__file__).parent))
from pattern_n_eval import SampleStats, pick_best  # noqa: E402


# Reflex-pool vocabulary. Keep in semantic groups so cross-batch reporting compares
# like-for-like; extend with new tokens, not new categories, when probes surface
# more recurring words inside an existing group.
POOL: dict[str, list[str]] = {
    "sensory/scent": ["smells", "scent", "smelled", "aroma"],
    "old/weathered": ["old", "ancient", "weathered", "aged"],
    "quiet/calm": ["quiet", "quietly", "peaceful", "serene", "calm", "stillness"],
    "grey/muted": ["grey", "gray", "muted", "dim", "pale", "faded"],
    "cold/chill": ["cold", "chill", "chilly", "crisp", "cool"],
    "air/atmosphere": ["air", "atmosphere", "breath"],
    "heavy/hung": ["heavy", "hung", "hangs", "thick"],
    "metal/stone": ["stone", "metal", "metallic", "iron"],
    "surprisingly (chippy)": ["surprisingly"],
    "amazing/incredibly (chippy)": ["amazing", "really good", "incredibly"],
    "interesting (chippy)": ["interesting"],
}


def compile_patterns(tokens: list[str]) -> list[re.Pattern[str]]:
    """One word-boundary, case-insensitive regex per token.

    Multi-word tokens are split on whitespace and re-joined with `\\s+` so
    'really good' matches across line breaks and double spaces too.
    """
    out: list[re.Pattern[str]] = []
    for tok in tokens:
        parts = [re.escape(p) for p in tok.split()]
        body = r"\s+".join(parts)
        out.append(re.compile(rf"\b{body}\b", re.IGNORECASE))
    return out


def count_mentions(text: str, patterns: list[re.Pattern[str]]) -> int:
    return sum(len(p.findall(text)) for p in patterns)


def pattern_n_winners(samples: list[dict], persona: str | None = None) -> list[dict]:
    """Group samples by (persona, anchor_label, jitter_index); return one winner per cell.

    With `persona` set, samples for other personas are dropped before grouping.
    Including persona in the group key means a multi-persona batch (Probe 3) yields
    one winner per (persona, cell), so the default no-filter path still counts each
    persona's pick separately rather than collapsing all 3 picks per cell into one.
    """
    by_cell: dict[tuple[str, str, int], list[dict]] = defaultdict(list)
    by_cell_stats: dict[tuple[str, str, int], list[SampleStats]] = defaultdict(list)
    for s in samples:
        if persona is not None and s.get("persona") != persona:
            continue
        key = (s.get("persona", ""), s["anchor_label"], s.get("jitter_index", 0))
        stats = SampleStats.from_sample(s)
        if stats is None:
            continue  # error samples excluded — same convention as pattern_n_eval
        by_cell[key].append(s)
        by_cell_stats[key].append(stats)

    winners: list[dict] = []
    for key, cell_stats in by_cell_stats.items():
        if not cell_stats:
            continue
        winner_stats = pick_best(cell_stats)
        winner = next(s for s in by_cell[key] if s.get("index") == winner_stats.index)
        winners.append(winner)
    return winners


def main() -> int:
    parser = argparse.ArgumentParser(description="Reflex-pool counter for a Wend batch JSON.")
    parser.add_argument("batch_json", type=Path)
    parser.add_argument(
        "--persona",
        type=str,
        default=None,
        help="Optional persona name to filter samples (e.g. Watcher / Forager / Walker). "
        "Default counts all samples; per-persona slices compare attention domains.",
    )
    args = parser.parse_args()

    data = json.loads(args.batch_json.read_text())
    winners = pattern_n_winners(data["samples"], persona=args.persona)
    n_picks = len(winners)

    texts = [(w.get("response_text") or "").strip() for w in winners]
    total_words = sum(len(t.split()) for t in texts)

    slice_label = f" — persona={args.persona}" if args.persona else ""
    print(f"=== Reflex pool — {data['batch_id']}{slice_label} ===")
    print(f"(total words across {n_picks} picks: {total_words})")
    print()

    label_width = max(len(label) for label in POOL)
    for label, tokens in POOL.items():
        patterns = compile_patterns(tokens)
        total = 0
        carrying = 0
        for text in texts:
            n = count_mentions(text, patterns)
            total += n
            if n > 0:
                carrying += 1
        print(
            f"  {label:<{label_width}}  :  "
            f"{total:3d} mentions across {carrying:2d}/{n_picks} postcards"
        )

    return 0


if __name__ == "__main__":
    sys.exit(main())
