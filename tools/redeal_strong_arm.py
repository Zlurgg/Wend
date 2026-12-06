#!/usr/bin/env python3
"""S133 — apply the town re-deal to the strong arm: its clues dealt against ITS opener, not Apple's.

    tools/redeal_strong_arm.py <strong-arm-dir> [--model claude-opus-5-5] [--jobs 4]

Reads `town-redeal.json` (written by `TownRedealRead`, the REAL `dealTownCluePools` — validated 45 of 45
byte-exact against Apple's own recorded slices) and, per record:
- the PRE-GENERATED town rows take the re-dealt slices in deal order; a slice that did not change keeps
  its text, a slice that did is regenerated (one isolated call, as `generate_strong_arm.py`);
- the INLINE town rows are dropped. They exist only because Apple's gate dropped a pre-generated clue
  during Apple's auto-play, and an arm with no gate never reaches that path.

Every new call is appended to `calls.jsonl`. `named_landmarks` is nulled on every rewritten row — the
win discs are filled afterwards by `WinDiscsRead`.
"""
import argparse
import json
import os
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from generate_strong_arm import call, kotlin_const  # noqa: E402


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("strong_dir")
    ap.add_argument("--model", default="claude-opus-5-5")
    ap.add_argument("--jobs", type=int, default=4)
    a = ap.parse_args()

    clue_system = kotlin_const("CLUE_SYSTEM_V1")
    deal = json.load(open(os.path.join(a.strong_dir, "town-redeal.json")))
    workdir = tempfile.mkdtemp(prefix="strong-redeal-")

    recs, jobs = {}, []
    for name, slices in deal.items():
        path = os.path.join(a.strong_dir, name)
        r = json.load(open(path))
        rows = r["clue_reveals"]
        pre = [i for i, c in enumerate(rows) if c["rung"] == "TOWN" and c.get("pregenerated")]
        if len(pre) != len(slices):
            sys.exit(f"{name}: {len(pre)} pre-generated town rows, {len(slices)} dealt — not a 1:1 swap")
        for i, s in zip(pre, slices):
            if rows[i]["fed_slice"] != s["fed_slice"]:
                rows[i]["fed_slice"] = s["fed_slice"]
                rows[i]["fed_items"] = s["fed_items"]
                rows[i]["note"] = "strong replay: one generation, no gate; town slice re-dealt against this opener"
                jobs.append((path, i, s["fed_slice"]))
        dropped = [i for i, c in enumerate(rows) if c["rung"] == "TOWN" and not c.get("pregenerated")]
        r["clue_reveals"] = [c for i, c in enumerate(rows) if i not in dropped]
        # Row indices move once a row is dropped — re-key the pending jobs to the surviving positions.
        remap = {old: new for new, old in enumerate(i for i in range(len(rows)) if i not in dropped)}
        jobs = [(p, remap[i] if p == path else i, u) for p, i, u in jobs]
        r["strong_redeal"] = {"town_slices_changed": sum(1 for p, _, _ in jobs if p == path),
                              "inline_town_rows_dropped": len(dropped)}
        recs[path] = r
    print(f"{len(recs)} records → {len(jobs)} re-dealt slices to regenerate")

    log = open(os.path.join(a.strong_dir, "calls.jsonl"), "a", encoding="utf-8")

    def run(job):
        path, i, user = job
        return job, *call(clue_system, user, a.model, workdir)

    with ThreadPoolExecutor(a.jobs) as ex:
        for n, ((path, i, user), text, meta) in enumerate(ex.map(run, jobs), 1):
            row = recs[path]["clue_reveals"][i]
            row["text"] = text
            row["masked_text"] = None
            row["named_landmarks"] = None
            log.write(json.dumps({"record": os.path.basename(path), "slot": i, "redeal": True,
                                  "system": clue_system, "user": user, "text": text, **meta},
                                 ensure_ascii=False) + "\n")
            log.flush()
            print(f"  {n}/{len(jobs)} {recs[path]['anchor_label']} · {i} · {len(text.split())}w")

    for path, r in recs.items():
        json.dump(r, open(path, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
    print(f"rewrote {len(recs)} records")


if __name__ == "__main__":
    main()
