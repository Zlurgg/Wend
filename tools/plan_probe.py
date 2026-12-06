#!/usr/bin/env python3
"""S169 — the plan call's PROBE (structured-day-plan §6.2, §9 steps 1 and 5). Not the arm.

Builds call 1 of the plan arm from a recorded opener feed and runs it through `fm-writer`'s schema path:
the candidate lines are the `user_message`'s own bullets ("Things you saw and did today" and "Places you could
eat and drink"), byte for byte, each prefixed with a slot id (`S1`…`Sn`, numbered by the slot SHOWN, so an id
can never carry an item across a shuffle). Weather and the writer's task are not fed: call 1 plans, it does not write.

Usage:
    tools/plan_probe.py determinism --fm-writer BIN --out FILE RECORD [RECORD ...]   # each request x3
    tools/plan_probe.py position    --fm-writer BIN --out FILE DIR                   # order / order seed+1 / shuffled
    tools/plan_probe.py candidates  RECORD                                           # print the parsed list

`position` plans each record three times: `order` (feed order, the record's seed), `order2` (feed order, seed+1:
the between-draw band, since a changed prompt re-rolls the draw even on one seed, S152) and `shuffle` (the record's
seed, candidates permuted WITHIN each block by a seeded derangement, so every item in a block of two or more moves
slot; the permutation is recorded). The headings stay, so the eat/see split is not a second variable (§8).

Each output line is one call: the anchor, the arm, the seed, the candidates in SHOWN order (with their ids, block,
coordinates, anchor distance, fed line), the permutation, the request, and `fm-writer`'s response. `plan_rows.py`
reads it and nothing else.

The prompt is the probe's, not a tuned one: stated here so the read can quote it.
"""
import argparse
import glob
import json
import math
import os
import random
import re
import subprocess
import sys

SYSTEM = (
    'You are Pip. You really go out into the world for a day — never "imagined" or "dreamed". You were there.\n\n'
    "Plan the day from the places you were given: three stops close enough to get between, in the order you went, "
    "and the one fact from a stop's line that changed how the day went."
)
TASK = "Plan the day: three stops you could really get between, in the order you went, and the fact from one stop's line that changed the day."
GUIDES = {
    "stops_guide": "The three stops you went to, in the order you went.",
    "turn_stop_guide": "The stop where the day changed.",
    "fact_guide": "The fact from that stop's line that changed the day.",
}
BLOCKS = ("Things you saw and did today:", "Places you could eat and drink:")
TOP_K, TEMPERATURE = 20, 0.5  # SAMPLING_TOP_K and the Apple arm's temperature (ArmRails.kt); the record's arm_rails is checked


def hav(a, b, c, d):
    p1, p2 = math.radians(a), math.radians(c)
    h = math.sin((p2 - p1) / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(math.radians(d - b) / 2) ** 2
    return 2 * 6371.0 * math.asin(math.sqrt(h))


def headroom_cap(chars):
    """NarratorBudgets.headroomCap — the opener's cap, as FmWriterNarrator passes it."""
    room = 4096 - int(chars / 3.0) - 128
    return 400 if room < 400 else room


def candidates(record):
    """The fed candidate lines, in fed order, each matched back to its menu item or near-pin by name.

    A bullet is matched to the LONGEST known name it starts with (pins by `label`, menu by `name`), so a short name
    that prefixes a longer one cannot steal it. An unmatched bullet is kept with no coordinates and flagged.
    """
    c = record["opener_cell"]
    alat, alng = c["jittered_coord"]["lat"], c["jittered_coord"]["lng"]
    known = [("pin", p["label"], None, None, p.get("km")) for p in (c.get("near_pins") or [])]
    for m in c["menu"]:
        lat, lng = m.get("lat"), m.get("lng")
        km = hav(alat, alng, lat, lng) if lat is not None and lng is not None else None
        known.append((m["type"].lower(), m["name"], lat, lng, km))
    out, block = [], None
    for line in c["user_message"].split("\n"):
        if line in BLOCKS:
            block = "see" if line == BLOCKS[0] else "eat"
            continue
        if not line.startswith("- "):
            if line.strip():
                block = None  # any other heading (the weather) ends the candidate blocks
            continue
        if block is None:
            continue
        body = line[2:]
        hits = [k for k in known if body == k[1] or body.startswith(k[1] + " ")]
        hit = max(hits, key=lambda k: len(k[1])) if hits else None
        out.append({
            "block": block, "line": body,
            "name": hit[1] if hit else None, "kind": hit[0] if hit else "unmatched",
            "lat": hit[2] if hit else None, "lng": hit[3] if hit else None, "km": hit[4] if hit else None,
        })
    return out


def country_line(record):
    first = record["opener_cell"]["user_message"].split("\n", 1)[0]
    return first if first.startswith("You are in") else None


def render(record, shown):
    parts = []
    cl = country_line(record)
    if cl:
        parts.append(cl)
    for heading, key in zip(BLOCKS, ("see", "eat")):
        lines = [f"- {c['id']}: {c['line']}" for c in shown if c["block"] == key]
        if lines:
            parts.append(heading + "\n" + "\n".join(lines))
    parts.append(TASK)
    return "\n\n".join(parts)


def with_ids(cands):
    return [dict(c, id=f"S{i + 1}") for i, c in enumerate(cands)]


def derangement(n, rng):
    if n < 2:
        return list(range(n))
    while True:
        p = list(range(n))
        rng.shuffle(p)
        if all(p[i] != i for i in range(n)):
            return p


def shuffled(cands, seed):
    """Permute within each block by a seeded derangement; `perm[i]` is the FEED index now shown at slot i."""
    rng = random.Random(seed)
    order = []
    for key in ("see", "eat"):
        idx = [i for i, c in enumerate(cands) if c["block"] == key]
        p = derangement(len(idx), rng)
        order += [idx[j] for j in p]
    return order


def request(record, arm, seed, perm):
    cands = candidates(record)
    shown = with_ids([dict(cands[i], feed_index=i) for i in perm])
    user = render(record, shown)
    schema = dict(GUIDES, ids=[c["id"] for c in shown])
    cap = headroom_cap(len(SYSTEM) + len(user) + len(json.dumps(schema)))
    req = {"id": f"{record['anchor_label']}|{arm}", "system": SYSTEM, "user": user, "seed": seed, "max_tokens": cap,
           "sampling": "top_k", "top_k": TOP_K, "temperature": TEMPERATURE, "schema": schema}
    return {"anchor": record["anchor_label"], "arm": arm, "seed": seed, "perm": perm, "candidates": shown,
            "source": record["session_id"], "request": req}


def check_arm(record):
    a = record.get("arm_rails") or {}
    if not (a.get("sampled") and a.get("sampling_mode") == "TOP_K" and a.get("temperature") == TEMPERATURE):
        sys.exit(f"{record['session_id']}: arm_rails is not seeded top-k at {TEMPERATURE} — the probe's decoder would not match")


def run(rows, binary, out_path):
    info = subprocess.run([binary, "--info"], capture_output=True, text=True).stdout.strip()
    print(f"fm-writer --info: {info}")
    p = subprocess.Popen([binary], stdin=subprocess.PIPE, stdout=subprocess.PIPE, text=True)
    with open(out_path, "w") as out:
        out.write(json.dumps({"header": True, "fm_writer_info": info, "host": "fm-writer on the host Mac, NOT a phone",
                              "system": SYSTEM, "task": TASK, "guides": GUIDES}) + "\n")
        for r in rows:
            p.stdin.write(json.dumps(r["request"]) + "\n")
            p.stdin.flush()
            r["response"] = json.loads(p.stdout.readline())
            out.write(json.dumps(r) + "\n")
            out.flush()
            resp = r["response"]
            print(f"{r['anchor'][:28]:<28} {r['arm']:<8} {resp['duration_ms']:>6} ms  {resp.get('text') or resp.get('error')}")
    p.stdin.close()
    p.wait()


def load(path):
    return json.load(open(path))


def main():
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest="cmd", required=True)
    d = sub.add_parser("determinism"); d.add_argument("--fm-writer", required=True); d.add_argument("--out", required=True); d.add_argument("records", nargs="+")
    q = sub.add_parser("position"); q.add_argument("--fm-writer", required=True); q.add_argument("--out", required=True); q.add_argument("dir")
    c = sub.add_parser("candidates"); c.add_argument("record")
    a = ap.parse_args()

    if a.cmd == "candidates":
        rec = load(a.record)
        for x in with_ids(candidates(rec)):
            km = "—" if x["km"] is None else f"{x['km']:.1f}"
            print(f"{x['id']:>4} {x['block']} {x['kind']:<9} {km:>6} km  {x['line'][:90]}")
        return
    rows = []
    if a.cmd == "determinism":
        for f in a.records:
            rec = load(f); check_arm(rec)
            n = len(candidates(rec)); seed = rec["opener_cell"]["attempts"][0]["seed"]
            rows += [request(rec, f"replay{k}", seed, list(range(n))) for k in (1, 2, 3)]
    else:
        for f in sorted(glob.glob(os.path.join(a.dir, "game-*.json"))):
            rec = load(f); check_arm(rec)
            cands = candidates(rec); n = len(cands); seed = rec["opener_cell"]["attempts"][0]["seed"]
            if any(x["kind"] == "unmatched" for x in cands):
                print(f"WARNING {rec['anchor_label']}: unmatched bullet(s) — fed, but no coordinates", file=sys.stderr)
            rows += [request(rec, "order", seed, list(range(n))),
                     request(rec, "order2", seed + 1, list(range(n))),
                     request(rec, "shuffle", seed, shuffled(cands, seed))]
    run(rows, a.fm_writer, a.out)


if __name__ == "__main__":
    main()
