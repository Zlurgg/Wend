#!/usr/bin/env python3
"""S133 — the STRONG arm of G1: Claude replays every Apple record's own prompts, one isolated call each.

    tools/generate_strong_arm.py <apple-arm-dir> <out-dir> [--model claude-opus-5-5] [--jobs 4]

**Matched on the input by construction** (plan §2): the opener is the record's own
`system_instruction` + `user_message`, and each clue is `CLUE_SYSTEM_V1` + the row's `fed_slice`, which
IS the user message (S132). `CLUE_SYSTEM_V1` is read out of the Kotlin source rather than retyped, so a
change there cannot drift silently from a copy here.

**Each prompt is its own `claude -p` call** with the given system prompt, no tools, no MCP, no settings
and no session — run from a scratch directory so no CLAUDE.md is in reach. That is the pipeline's own
shape: Apple's clue generation never sees the opener, and neither does this one.

**No rails** (plan §3): one generation per prompt, no retry, no leak gate, no trim, no mask. The record
says so with `mask_answer_terms: false`, and every text is stored raw.

**What this does NOT do, and the read must say:**
- the town clues were DEALT against APPLE's opener — their material excludes what Apple named, not what
  this opener named. `tools/strong_overlap.py` counts where that bites.
- `named_landmarks` is left null on every text. The win discs are Kotlin's (`landmarksNamedIn`) and are
  filled by the host harness, never computed here.

The Apple record is copied and its texts replaced; everything that described APPLE's play (guesses,
outcome, verdicts, attempts, device, model) is cleared or rewritten so the record claims nothing it did
not do. Every call's prompt, response and usage is also kept in `calls.jsonl`.
"""
import argparse
import copy
import glob
import json
import os
import re
import subprocess
import sys
import tempfile
import time
from concurrent.futures import ThreadPoolExecutor

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PROMPTS_KT = os.path.join(REPO, "shared/src/commonMain/kotlin/uk/co/zlurgg/narrator/BonsaiPrompts.kt")


def kotlin_const(name):
    """A `const val NAME: String = "…" + "…"` read out of the source, escapes decoded."""
    src = open(PROMPTS_KT, encoding="utf-8").read()
    m = re.search(r"const val " + name + r": String =\s*((?:\"(?:[^\"\\]|\\.)*\"\s*\+?\s*)+)", src)
    if not m:
        sys.exit(f"{name} not found in {PROMPTS_KT}")
    return "".join(json.loads(f'"{lit}"') for lit in re.findall(r"\"((?:[^\"\\]|\\.)*)\"", m.group(1)))


def call(system, user, model, workdir):
    """One isolated generation. Returns (text, usage-ish dict). Retries only a FAILED call, never a text."""
    cmd = ["claude", "-p", "--model", model, "--system-prompt", system, "--tools", "",
           "--strict-mcp-config", "--setting-sources", "", "--no-session-persistence",
           "--output-format", "json", user]
    for attempt in range(3):
        p = subprocess.run(cmd, cwd=workdir, capture_output=True, text=True, timeout=600)
        try:
            d = json.loads(p.stdout)
        except json.JSONDecodeError:
            d = {"is_error": True, "result": (p.stdout + p.stderr)[-500:]}
        if not d.get("is_error") and d.get("result"):
            return d["result"].strip(), {
                "model_usage": d.get("modelUsage"),
                "duration_ms": d.get("duration_ms"),
                "call_attempts": attempt + 1,
            }
        time.sleep(5 * (attempt + 1))
    raise RuntimeError(f"claude -p failed 3 times: {d.get('result')}")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("apple_dir")
    ap.add_argument("out_dir")
    ap.add_argument("--model", default="claude-opus-5-5")
    ap.add_argument("--jobs", type=int, default=4)
    a = ap.parse_args()

    clue_system = kotlin_const("CLUE_SYSTEM_V1")
    records = sorted(glob.glob(os.path.join(a.apple_dir, "game-*.json")))
    if not records:
        sys.exit(f"no game records in {a.apple_dir}")
    os.makedirs(a.out_dir, exist_ok=True)
    workdir = tempfile.mkdtemp(prefix="strong-arm-")

    # Every job is (record path, "opener" | clue row index, system, user).
    recs = {f: json.load(open(f)) for f in records}
    jobs = []
    for f, r in recs.items():
        cell = r["opener_cell"]
        jobs.append((f, "opener", cell["system_instruction"], cell["user_message"]))
        for i, row in enumerate(r["clue_reveals"]):
            if row.get("fed_slice"):
                jobs.append((f, i, clue_system, row["fed_slice"]))
    print(f"{len(recs)} records → {len(jobs)} generations on {a.model}, {a.jobs} at a time")

    results = {}
    log = open(os.path.join(a.out_dir, "calls.jsonl"), "w", encoding="utf-8")

    def run(job):
        f, slot, system, user = job
        text, meta = call(system, user, a.model, workdir)
        return job, text, meta

    with ThreadPoolExecutor(a.jobs) as ex:
        for n, (job, text, meta) in enumerate(ex.map(run, jobs), 1):
            f, slot, system, user = job
            results[(f, slot)] = text
            log.write(json.dumps({"record": os.path.basename(f), "slot": slot, "system": system,
                                  "user": user, "text": text, **meta}, ensure_ascii=False) + "\n")
            log.flush()
            print(f"  {n}/{len(jobs)} {recs[f]['anchor_label']} · {slot} · {len(text.split())}w")

    now = time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime())
    for f, r in recs.items():
        s = copy.deepcopy(r)
        s["session_id"] = r["session_id"] + "-strong"
        s["session_label"] = "s133-g1-strong-arm"
        s["started_iso"] = s["ended_iso"] = now
        s["outcome"] = None
        s["guesses"] = []          # Apple's auto-play, not this arm's — a record claims only what it did
        s["pin_refusals"] = []
        s["device"] = {"model": "host", "build": "claude -p (isolated, no tools)", "abi": None,
                       "android_version": None}
        s["model"] = {"name": a.model, "file_path": "", "backend": "Anthropic API via Claude Code, host replay of Apple's prompts"}
        s["arm_rails"] = dict(r["arm_rails"], mask_answer_terms=False, retries=False)
        s["strong_replay_of"] = r["session_id"]

        cell = s["opener_cell"]
        text = results[(f, "opener")]
        cell["attempts"] = [{"seed": None, "text": text}]
        cell["picked_attempt_index"] = 0
        cell["masked_opener_text"] = None
        cell["loop_trimmed_opener_text"] = None
        cell["named_landmarks"] = None   # Kotlin's — filled by the host harness
        cell["error"] = None

        for i, row in enumerate(s["clue_reveals"]):
            if not row.get("fed_slice"):
                continue  # an image-only row: no prompt, nothing to write, carried as it was
            row["text"] = results[(f, i)]
            row["masked_text"] = None
            row["named_landmarks"] = None
            row["attempts"] = 1
            row["attempt_outcomes"] = [{"outcome": "SERVED", "detail": None, "terms": []}]
            row["leaked"] = None    # Apple's gate's verdict on Apple's text — not this one's
            row["named"] = None
            row["anchor_leak"] = None
            row["note"] = "strong replay: one generation, no gate"
        out = os.path.join(a.out_dir, os.path.basename(f).replace(".json", "-strong.json"))
        json.dump(s, open(out, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
    print(f"wrote {len(recs)} records to {a.out_dir}")


if __name__ == "__main__":
    main()
