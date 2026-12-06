#!/usr/bin/env python3
"""S105 — does a Wikidata SITELINK COUNT separate a leak-by-fame term from a good clue term?

Kickoff §2 step (2). The link route died at S104, leaving three options; this probe decides one of
them. The test is separability and nothing else:

    score the KNOWN LEAKS against terms already settled as GOOD.
    If *Hershey* and *Gruenkohl* sit in the same range there is no threshold, and the option dies.

A separability failure kills the option regardless of how you would enumerate candidates, which is
what makes this worth ten minutes: cheap, and decisive in the negative.

## The instrument defect this probe was born with, kept here because it is the finding's twin

The first cut resolved each term with `wbsearchentities` and scored the TOP HIT. It was wrong on half
the rows — `poutine` scored a 2015 RAP SONG (0 sitelinks) instead of the dish (43), `Hershey` a
SURNAME (2) instead of the town (41), `crawfish` the spiny-lobster family instead of crayfish — and
it still printed NOT SEPARABLE. **The right verdict for the wrong reason is a broken instrument**, and
it was caught only because the probe printed its runners-up. Every number below is pinned instead.

**Pinning is not curation here — it is the instrument matching the rail.** A sitelink threshold of
this shape is TYPED, the same shape as `statesSharing`, so it runs on QIDs we already hold and never
does a string search at all. Scoring a top-search-hit would measure a resolver we would not build.
Each pin is the sense that does the work: for a leak, the sense that RESOLVES THE PLACE; for a good
term, the sense the clue is actually about. Labels and descriptions are fetched live and printed, so
every pin is checkable against the wire rather than trusted.

Usage:  python3 tools/probe_sitelink_fame.py
"""
import json
import sys
import time
import urllib.parse
import urllib.request

UA = "WendProbe/1.0 (zlurgg.marq@gmail.com) sitelink-fame separability probe"
WD = "https://www.wikidata.org/w/api.php"

LEAKS = [
    ("New York (city)",     "Q60",       "the sense that resolves the place in the Eat clue"),
    ("New York (state)",    "Q1384",     "the sense fed from United States/Climate"),
    ("Kaaba",               "Q29466",    "the shrine itself - resolves Mecca, so Saudi Arabia"),
    ("Hershey, PA",         "Q868666",   "the community - the term that resolves Pennsylvania"),
    ("The Hershey Company", "Q1056637",  "the bolded Hershey's Chocolate a link rail would leave"),
]

GOOD = [
    ("crawfish (crayfish)", "Q1211742",  "the freshwater crustacean a Louisiana clue means"),
    ("Louisiana crawfish",  "Q1133124",  "Procambarus clarkii - the species, if a rail resolved that far"),
    ("poutine",             "Q396184",   "the dish"),
    ("ceebu jen",           "Q1810575",  "Thieboudienne"),
    ("Gruenkohl (dish)",    "Q685680",   "Gruenkohlessen - the meal, not the vegetable"),
    ("Gruenkohl (kale)",    "Q45989",    "the vegetable - the looser sense a rail might hit"),
    ("som tam",             "Q1343820",  "the dish"),
    ("bush tucker",         "Q1017481",  "bushfood"),
    ("miang kham",          "Q6665878",  "the snack"),
]


def api(params):
    params = dict(params, format="json", formatversion="2")
    req = urllib.request.Request(f"{WD}?{urllib.parse.urlencode(params)}", headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)


def fetch(qids):
    """Sitelink count, label and description per QID, batched."""
    counts, labs = {}, {}
    for i in range(0, len(qids), 40):
        chunk = qids[i:i + 40]
        d = api({"action": "wbgetentities", "ids": "|".join(chunk),
                 "props": "sitelinks|labels|descriptions", "languages": "en"})
        for q, ent in d.get("entities", {}).items():
            counts[q] = len(ent.get("sitelinks", {}))
            labs[q] = (ent.get("labels", {}).get("en", {}).get("value", "?"),
                       ent.get("descriptions", {}).get("en", {}).get("value", ""))
        time.sleep(0.2)
    return counts, labs


def main():
    allq = [q for _, q, _ in LEAKS + GOOD]
    counts, labs = fetch(allq)

    print("SITELINK FAME - pinned QIDs, live labels. The pin is the sense a TYPED rail would hold.\n")
    w = max(len(n) for n, _, _ in LEAKS + GOOD) + 1
    for name, items in (("LEAK", LEAKS), ("GOOD", GOOD)):
        print(f"-- {name} " + "-" * 66)
        for label, qid, why in sorted(items, key=lambda r: -counts.get(r[1], 0)):
            live, desc = labs.get(qid, ("?", ""))
            print(f"  {label:<{w}} {counts.get(qid, 0):>4} sitelinks  {qid:<10} {live} - {desc[:42]}")
            print(f"  {'':<{w}} {'':>4}             pinned as: {why}")
        print()

    lo_leak = min(counts.get(q, 0) for _, q, _ in LEAKS)
    hi_good = max(counts.get(q, 0) for _, q, _ in GOOD)
    lo_name = min(LEAKS, key=lambda r: counts.get(r[1], 0))[0]
    hi_name = max(GOOD, key=lambda r: counts.get(r[1], 0))[0]
    print("=" * 78)
    print(f"lowest LEAK   {lo_leak:>4}  ({lo_name})")
    print(f"highest GOOD  {hi_good:>4}  ({hi_name})")
    if lo_leak > hi_good:
        print(f"\nSEPARABLE on this sample - a threshold in ({hi_good}, {lo_leak}] splits it.")
        print("  S96b applies: a threshold that separates a corpus by each item's WORST case does")
        print("  not separate every case. Five leak entities is not a corpus.")
    else:
        over = [(n, counts.get(q, 0)) for n, q, _ in GOOD if counts.get(q, 0) >= lo_leak]
        print(f"\nNOT SEPARABLE - the ranges OVERLAP across [{lo_leak}, {hi_good}].")
        print(f"  GOOD terms at or above the quietest leak ({lo_leak}):")
        for n, c in sorted(over, key=lambda r: -r[1]):
            print(f"      {c:>4}  {n}")
        print("  A threshold that catches the quietest leak also strips these. The kickoff's own")
        print("  death condition, met: the sitelink-threshold option DIES here.")


if __name__ == "__main__":
    sys.exit(main())
