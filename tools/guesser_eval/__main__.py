"""CLI: python -m guesser_eval BATCH.json [opts]

Runs the ceiling + global-median guessers over a batch's openers, grades each on
the country->region->town ladder, and writes a results JSON plus a printed
spread summary. The metric is the ceiling-vs-median spread per rung + the
G1/G2/G3 distribution — not raw correctness.

Real runs need ANTHROPIC_API_KEY and the `anthropic` package; `--mock` runs the
whole pipeline offline (no key, no SDK) to exercise plumbing + scoring.
"""

import argparse
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))

import corpus  # noqa: E402
import llm  # noqa: E402
import prompts  # noqa: E402
import runner  # noqa: E402
import scoring  # noqa: E402

DEFAULT_OUT_DIR = Path(__file__).resolve().parents[2] / "docs" / "test-results"


def _print_summary(summary, batch_id):
    n = summary["n_cells"]
    print(f"\n=== guesser-eval spread  (batch {batch_id}, {n} cells) ===")
    if not n:
        return
    print("\n  ladder rung   ceiling    median    spread(both / knowledge-clue / mush)")
    for rung in scoring.RUNGS:
        sp = summary[f"spread_{rung}"]
        print(
            f"  {rung:<11} {summary['ceiling_'+rung+'_solved']:>4}/{n:<4} "
            f"{summary['median_'+rung+'_solved']:>4}/{n:<5} "
            f"{sp['both']:>3}  /  {sp['knowledge_clue']:>3}  /  {sp['mush']:>3}"
        )
    g = summary["g_buckets"]
    print(
        f"\n  median G-buckets:  G1 fame {g['G1']}   G2 copy {g['G2']}   G3 headroom {g['G3']}"
        f"   (of {summary['median_country_solved']} country-solved)"
    )
    print(f"  reaches country if names stripped: {summary['if_stripped_reaches_country']}/{n}")


def main(argv=None):
    ap = argparse.ArgumentParser(prog="guesser_eval", description=__doc__)
    ap.add_argument("batch", help="path to a TwoStageOpener batch JSON")
    ap.add_argument("--out-dir", default=str(DEFAULT_OUT_DIR), help="results dir")
    ap.add_argument("--model", default="claude-opus-4-8", help="guesser model id")
    ap.add_argument("--judge-model", default=None, help="judge model id (default: --model; claude-sonnet-4-6 is a cheaper option)")
    ap.add_argument("--max-tokens", type=int, default=2000)
    ap.add_argument("--concurrency", type=int, default=6, help="parallel cells")
    ap.add_argument("--limit", type=int, default=None, help="cap number of cells")
    ap.add_argument("--mock", action="store_true", help="offline run (no SDK/key)")
    ap.add_argument("--export", action="store_true",
                    help="BATCH is a web-game export games/ dir; truth from each game's answer (S135)")
    ap.add_argument("--cli", action="store_true",
                    help="isolated `claude -p` calls instead of the SDK — no API key, no spend (S135)")
    ap.add_argument("--out", default=None, help="results file (overrides --out-dir naming)")
    args = ap.parse_args(argv)

    judge_model = args.judge_model or args.model
    load = corpus.load_export_cells if args.export else corpus.load_cells
    cells, skipped, batch_id = load(args.batch, limit=args.limit)
    if skipped:
        print(f"skipped {len(skipped)} cell(s): {skipped}")
    if not cells:
        print("no usable cells; nothing to do")
        return 1

    client = llm.build_client(args.mock, args.model, judge_model, args.max_tokens, cli=args.cli)
    print(
        f"running {len(cells)} cells x 2 tiers "
        f"({'MOCK' if args.mock else args.model + ' / judge ' + judge_model}) ..."
    )

    def progress(done, total):
        print(f"\r  {done}/{total} cells", end="", flush=True)

    rows, summary = runner.run(client, cells, concurrency=args.concurrency, on_done=progress)
    print()

    _print_summary(summary, batch_id)

    out = {
        "tool": "guesser_eval",
        "prompts_version": prompts.PROMPTS_VERSION,
        "source_batch": str(args.batch),
        "source_batch_id": batch_id,
        "guesser_model": client.guesser_model,
        "judge_model": client.judge_model,
        "mock": bool(args.mock),
        "skipped": skipped,
        "summary": summary,
        "cells": [runner.cell_record(r) for r in rows],
    }
    if args.out:
        out_path = Path(args.out)
    else:
        out_dir = Path(args.out_dir)
        out_dir.mkdir(parents=True, exist_ok=True)
        stem = (batch_id or Path(args.batch).stem) + "-guessereval"
        if args.mock:
            stem += "-mock"
        out_path = out_dir / (stem + ".json")
    out_path.write_text(json.dumps(out, indent=1, ensure_ascii=False), encoding="utf-8")
    print(f"\nwrote {out_path}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
