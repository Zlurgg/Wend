#!/usr/bin/env python3
"""S169 — the plan call's rows (structured-day-plan §6.1). Reads call 1 and nothing else.

Usage:
    tools/plan_rows.py FILE [--show]            # per plan, then the totals
    tools/plan_rows.py FILE --position          # also the order/shuffle read (§6.2), from plan_probe.py position

FILE is `plan_probe.py` output: one JSON line per plan call, carrying the candidates in SHOWN order (id, block, fed
line, lat/lng, anchor km) and fm-writer's response. Per plan:

- `valid`         every id in the plan is in the shown list. `anyOf` has a reported framework bug (§1.3), so this is live.
- `dup`           the same id twice in `stops`.
- `turn_off_plan` the turn's stop is not one of the three.
- `legs`          stop 1→2 and 2→3, km. EXACT when both ends have lat/lng (menu listings). A near-pin records only its
                  distance from the ANCHOR (no lat/lng: NearPin is serialised without them), so a leg touching a pin is
                  BOUNDED by the triangle inequality, |a−b| ≤ leg ≤ a+b. An end with neither is `unknown`.
- `reachable`     every leg ≤ --leg-km (exact, or upper bound ≤). `far_leg`: any leg > --leg-km (exact, or lower
                  bound >). Neither: `unknown` — never counted as reachable. The raw max leg is printed beside it.
- `fact`          against the TURN stop's fed line: `verbatim` (normalised, word-bounded substring), `overlap` (≥ 60% of the fact's
                  content words in that line), else `elsewhere` (verbatim/overlap on another fed line), else `unfed`.
- `slots`         each chosen id's shown slot (1-based) and the list length.

WHAT IT MISSES (read before quoting a row):
- A pin-touching leg is a BOUND, not a distance: a 4 km pin and a 3 km listing read `unknown` whether they are
  neighbours or 7 km apart. Most rural and pin-led plans will sit in `unknown`; print the coverage, never drop it.
- `overlap` is a bag of words: a fact reusing the line's words with its sense inverted still reads `overlap`, and a
  paraphrase in new words (*"Boomi had no fuel"* for *"no petrol station in Boomi"*) reads `unfed`/`elsewhere`.
- `fact` is graded against the fed LINE, which is the call-1 input; it says nothing about the opener.
- `valid` is checked on the parsed JSON; a response that does not parse is `parse_error`, counted apart.
"""
import argparse
import collections
import json
import math
import re
import statistics

STOP = set("""a an the and or of to in on at by for from with is was were be been it its this that these those there
here as are has had have not no but so if then than into onto out up down over very can could you your i my we our
they their he she his her them which who what when where while also just only more most some any all one two three
day changed change that's s""".split())


def hav(a, b, c, d):
    p1, p2 = math.radians(a), math.radians(c)
    h = math.sin((p2 - p1) / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(math.radians(d - b) / 2) ** 2
    return 2 * 6371.0 * math.asin(math.sqrt(h))


def norm(s):
    s = s.lower().replace("’", "'")
    return re.sub(r"\s+", " ", re.sub(r"[^\w\s']", " ", s)).strip()


def words(s):
    return [w for w in norm(s).split() if len(w) >= 3 and w not in STOP]


def leg(a, b):
    """(lo, hi) km. Exact when both have lat/lng; a triangle bound on anchor km otherwise; None if either has neither."""
    if a["lat"] is not None and b["lat"] is not None:
        d = hav(a["lat"], a["lng"], b["lat"], b["lng"])
        return d, d
    if a["km"] is not None and b["km"] is not None:
        return abs(a["km"] - b["km"]), a["km"] + b["km"]
    return None


def grounding(fact, turn_line, other_lines):
    nf = norm(fact)
    def hit(line):
        # Word-bounded (S169 validation: an unbounded substring read the one-letter fact "x" as verbatim).
        if nf and f" {nf} " in f" {norm(line)} ":
            return "verbatim"
        fw = words(fact)
        if fw:
            lw = set(words(line))
            if sum(w in lw for w in fw) / len(fw) >= 0.6:
                return "overlap"
        return None
    if turn_line is not None:
        g = hit(turn_line)
        if g:
            return g
    return "elsewhere" if any(hit(l) for l in other_lines) else "unfed"


def read_plan(row, leg_km):
    shown = row["candidates"]
    by_id = {c["id"]: (i + 1, c) for i, c in enumerate(shown)}
    resp = row["response"]
    out = {"anchor": row["anchor"], "arm": row["arm"], "n": len(shown), "error": resp.get("error")}
    if resp.get("error"):
        return out
    try:
        plan = json.loads(resp["text"])
        stops, turn = plan["stops"], plan["turn"]
        tstop, fact = turn["stop"], turn["fact"]
    except Exception as e:
        out["error"] = f"parse_error: {e}"
        return out
    out["stops"], out["turn_stop"], out["fact"] = stops, tstop, fact
    out["valid"] = all(s in by_id for s in stops) and tstop in by_id
    out["outside"] = [s for s in stops + [tstop] if s not in by_id]
    out["dup"] = len(set(stops)) < len(stops)
    out["turn_off_plan"] = tstop not in stops
    out["slots"] = [by_id[s][0] for s in stops if s in by_id]
    out["names"] = [by_id[s][1]["name"] for s in stops if s in by_id]
    legs = []
    for a, b in zip(stops, stops[1:]):
        legs.append(leg(by_id[a][1], by_id[b][1]) if a in by_id and b in by_id else None)
    out["legs"] = legs
    if any(l is not None and l[0] > leg_km for l in legs):
        out["reach"] = "far_leg"
    elif legs and all(l is not None and l[1] <= leg_km for l in legs):
        out["reach"] = "reachable"
    else:
        out["reach"] = "unknown"
    known = [l for l in legs if l is not None]
    out["max_leg"] = (max(l[0] for l in known), max(l[1] for l in known)) if known else None
    turn_line = by_id[tstop][1]["line"] if tstop in by_id else None
    others = [c["line"] for c in shown if c["id"] != tstop]
    out["grounding"] = grounding(fact, turn_line, others)
    return out


def fmt_leg(l):
    if l is None:
        return "unknown"
    lo, hi = l
    return f"{lo:.1f}" if abs(hi - lo) < 1e-9 else f"{lo:.1f}–{hi:.1f}"


def summary(plans, label):
    ok = [p for p in plans if not p.get("error")]
    c = collections.Counter
    reach, ground = c(p["reach"] for p in ok), c(p["grounding"] for p in ok)
    print(f"\n== {label}: n={len(plans)}  errors {len(plans) - len(ok)}")
    if not ok:
        return
    print(f"   valid {sum(p['valid'] for p in ok)}/{len(ok)}  outside-list ids {sum(len(p['outside']) for p in ok)}  "
          f"dup {sum(p['dup'] for p in ok)}  turn_off_plan {sum(p['turn_off_plan'] for p in ok)}")
    print(f"   reach: reachable {reach['reachable']}  far_leg {reach['far_leg']}  unknown {reach['unknown']}")
    print(f"   fact:  verbatim {ground['verbatim']}  overlap {ground['overlap']}  elsewhere {ground['elsewhere']}  unfed {ground['unfed']}")
    exact = sum(1 for p in ok for l in p["legs"] if l is not None and abs(l[1] - l[0]) < 1e-9)
    bound = sum(1 for p in ok for l in p["legs"] if l is not None and abs(l[1] - l[0]) >= 1e-9)
    unk = sum(1 for p in ok for l in p["legs"] if l is None)
    print(f"   leg coverage: exact {exact}  bounded (touches a pin) {bound}  unknown {unk}")
    for p in plans:
        if p.get("error"):
            print(f"   {p['anchor'][:30]:<30} {p['arm']:<8} ERROR {p['error']}")


def show(p):
    if p.get("error"):
        print(f"{p['anchor'][:30]:<30} {p['arm']:<8} ERROR {p['error']}")
        return
    legs = " / ".join(fmt_leg(l) for l in p["legs"])
    print(f"{p['anchor'][:30]:<30} {p['arm']:<8} slots {p['slots']} of {p['n']}  {p['reach']:<9} legs {legs:<16} "
          f"{p['grounding']:<9} turn {p['turn_stop']}{' OFF' if p['turn_off_plan'] else ''}{' DUP' if p['dup'] else ''}"
          f"{' OUTSIDE ' + str(p['outside']) if p['outside'] else ''}")
    print(f"{'':<39} {' · '.join(str(n) for n in p['names'])}")
    print(f"{'':<39} fact: {p['fact']}")


def position(rows, plans):
    """§6.2 — does the pick follow the ITEM or the SLOT across the shuffle? `order2` is the same-order band."""
    by = collections.defaultdict(dict)
    for r, p in zip(rows, plans):
        if p.get("error") or not p.get("valid"):
            continue
        items = [next(c for c in r["candidates"] if c["id"] == s)["feed_index"] for s in p["stops"]]
        by[r["anchor"]][r["arm"]] = {"items": items, "slots": p["slots"], "n": p["n"]}
    print("\n== position probe (items = feed index, slots = shown position; both 1 = top)")
    print(f"   {'anchor':<30} {'n':>3}  {'order slots':<13} {'order2':<13} {'shuffle':<13} "
          f"item o/o2  item o/sh  slot o/sh  chance")
    tot = collections.Counter()
    follow = collections.Counter()
    for a, arms in by.items():
        if not {"order", "order2", "shuffle"} <= arms.keys():
            print(f"   {a[:30]:<30} incomplete: {sorted(arms)}")
            continue
        o, o2, sh = arms["order"], arms["order2"], arms["shuffle"]
        n = o["n"]
        io2 = len(set(o["items"]) & set(o2["items"]))
        ish = len(set(o["items"]) & set(sh["items"]))
        ssh = len(set(o["slots"]) & set(sh["slots"]))
        chance = 3 * 3 / n
        tot["io2"] += io2; tot["ish"] += ish; tot["ssh"] += ssh; tot["chance"] += chance; tot["k"] += 1
        for it, sl in zip(sh["items"], sh["slots"]):
            fi, fs = it in o["items"], sl in o["slots"]
            follow["both" if fi and fs else "item" if fi else "slot" if fs else "neither"] += 1
        print(f"   {a[:30]:<30} {n:>3}  {str(o['slots']):<13} {str(o2['slots']):<13} {str(sh['slots']):<13} "
              f"{io2:>5}/3    {ish:>5}/3    {ssh:>5}/3    {chance:.2f}")
    k = tot["k"] or 1
    print(f"   mean overlap of 3: item order/order2 {tot['io2'] / k:.2f}   item order/shuffle {tot['ish'] / k:.2f}   "
          f"slot order/shuffle {tot['ssh'] / k:.2f}   chance {tot['chance'] / k:.2f}   (anchors {tot['k']})")
    print(f"   each shuffled pick: follows item only {follow['item']}  slot only {follow['slot']}  "
          f"both {follow['both']}  neither {follow['neither']}")
    for arm in ("order", "order2", "shuffle"):
        sl = [(s - 1) / (v[arm]["n"] - 1) for v in by.values() if arm in v for s in v[arm]["slots"] if v[arm]["n"] > 1]
        first = sum(1 for v in by.values() if arm in v for s in v[arm]["slots"] if s == 1)
        last = sum(1 for v in by.values() if arm in v for s in v[arm]["slots"] if s == v[arm]["n"])
        dec = collections.Counter(min(int(x * 5), 4) for x in sl)
        print(f"   {arm:<8} mean slot (0 top … 1 bottom) {statistics.mean(sl) if sl else float('nan'):.2f}   "
              f"first {first}  last {last}   by fifth of list {[dec[i] for i in range(5)]}")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("file")
    ap.add_argument("--show", action="store_true")
    ap.add_argument("--position", action="store_true")
    ap.add_argument("--leg-km", type=float, default=6.0)  # STOP_FURTHER_KM: the reach edge (§2)
    a = ap.parse_args()
    lines = [json.loads(l) for l in open(a.file) if l.strip()]
    header = next((l for l in lines if l.get("header")), None)
    rows = [l for l in lines if not l.get("header")]
    if header:
        print(f"fm-writer --info: {header.get('fm_writer_info')}  ({header.get('host')})")
    plans = [read_plan(r, a.leg_km) for r in rows]
    if a.show:
        for p in plans:
            show(p)
    for arm in sorted({r["arm"] for r in rows}):
        summary([p for p in plans if p["arm"] == arm], arm)
    if a.position:
        position(rows, plans)


if __name__ == "__main__":
    main()
