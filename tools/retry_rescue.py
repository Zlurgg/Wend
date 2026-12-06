#!/usr/bin/env python3
"""S121 — **did the retry rail actually rescue anything?**

    python3 tools/retry_rescue.py docs/test-results/session-121/default/arm-*
    python3 tools/retry_rescue.py --validate

The opener has three retry rails — the leak gate, the viability gate, and best-of-N — and **none of
them has ever had a rescue rate**. S112 measured "0 of 3 rescued" and the arc has quoted it since,
but 3 is a denominator nobody checked, and *check a control is EXERCISED before reading it* (S106).

**The mechanism the number is really about.** Under greedy, attempt N+1 is the same forward pass as
attempt N: the seed moves (836670 → 836672) and the decode does not, so the retry returns
**byte-identical text**. The gate fires, the retry runs, the cost is paid, and nothing can change.
Sampling is what makes every one of these rails live for the first time on the shipping path
(S111/S120), so this counter exists to say whether that is true in the data rather than in the
argument.

## The rows

* **`retries fired`** — the DENOMINATOR. Every rate below is against this, not against the batch.
* **`inert`** — a retry whose attempts are all byte-identical. **This is greedy's signature** and it
  is pure cost: seconds spent to re-derive the same answer.
* **`leak rescued` / `leak persisted`** — of the games whose FIRST attempt leaked, did the picked
  attempt come back clean?
* **`rescued but broke it`** — the row that stops this being read as free. S120's Bangkok game
  rescued a `Thai` leak and picked an **820-word runaway** to do it. A rescue that trades a leak for
  a runaway is not a win, and a rate that cannot see the trade will report one.

**A rescue rate without `inert` beside it is unreadable** — that is the whole S112 defect.
"""
import glob
import json
import os
import sys


def key(a):
    """`pick_key` is stored as a JSON STRING in some records and a dict in others — accept both."""
    k = a.get("pick_key") or {}
    if isinstance(k, str):
        try:
            k = json.loads(k)
        except Exception:
            return {}
    return k if isinstance(k, dict) else {}


def games(d):
    for f in sorted(glob.glob(os.path.join(d, "game-*.json"))):
        rec = json.load(open(f))
        oc = rec.get("opener_cell") or {}
        a, i = oc.get("attempts") or [], oc.get("picked_attempt_index")
        if i is None or not isinstance(i, int) or i >= len(a):
            continue
        yield rec.get("anchor_label", os.path.basename(f)), a, i


def report(d):
    rows = list(games(d))
    fired = [(k_, a, i) for k_, a, i in rows if len(a) > 1]
    inert = [t for t in fired if len({(x.get("text") or "") for x in t[1]}) == 1]

    leaked_first = [(k_, a, i) for k_, a, i in fired if key(a[0]).get("leaked")]
    rescued = [t for t in leaked_first if not key(t[1][t[2]]).get("leaked")]
    persisted = [t for t in leaked_first if key(t[1][t[2]]).get("leaked")]
    # A rescue that lands on an unfinished or runaway attempt traded one defect for another.
    broke = [t for t in rescued
             if not key(t[1][t[2]]).get("ends_clean")
             or (key(t[1][t[2]]).get("words") or 0) > 2 * (key(t[1][0]).get("words") or 1)]

    n, nf = len(rows), len(fired)
    print(f"\n{'=' * 74}\n{os.path.basename(d.rstrip('/'))}  ·  {n} games\n{'=' * 74}")
    print(f"{'retries fired (THE DENOMINATOR)':44}{nf:>6}/{n}")
    if not nf:
        print("  → no retry fired. Every rate below is undefined, NOT zero.")
        return
    print(f"{'  of those, INERT (byte-identical)':44}{len(inert):>6}/{nf}"
          f"   {len(inert) / nf * 100:.0f}%"
          + ("  ← greedy's signature, pure cost" if inert else ""))
    print(f"{'  of those, first attempt LEAKED':44}{len(leaked_first):>6}/{nf}")
    if leaked_first:
        print(f"{'    → leak RESCUED':44}{len(rescued):>6}/{len(leaked_first)}")
        print(f"{'    → leak PERSISTED':44}{len(persisted):>6}/{len(leaked_first)}")
        if rescued:
            print(f"{'    → rescued BUT broke it (cut/runaway)':44}{len(broke):>6}/{len(rescued)}")
        else:
            # **Not 0/1.** With no rescue there is no denominator, and a printed rate would read as
            # "the rescues were all clean" when the truth is that none happened (S106).
            print(f"{'    → rescued BUT broke it (cut/runaway)':44}{'n/a — no rescue to judge':>30}")
    for k_, a, i in fired:
        w = [str(key(x).get("words")) for x in a]
        lk = [",".join(key(x).get("leaked") or []) or "·" for x in a]
        tag = "INERT" if len({(x.get("text") or "") for x in a}) == 1 else "varied"
        print(f"   {k_[:34]:34} {tag:7} picked {i}  words {'/'.join(w):14} leaked {' → '.join(lk)}")


def validate():
    """**Both directions on known answers, before any number is published** (S102/S103).

    POSITIVE — S120 Bangkok/Pratunam: attempt 0 leaked `Thai`, the pick moved to attempt 1 which did
    not leak but ran to 820 words. Must read RESCUED *and* `rescued but broke it`.
    NEGATIVE — S113's greedy batch: attempts byte-identical across a moving seed. Must read INERT,
    and must NOT report a rescue.
    """
    ok = True
    p = "docs/test-results/session-120/prose/arm-seeded-rotate-ban-plain/game-20260906-122650-bangkok-pratunam.json"
    rec = json.load(open(p))
    a, i = rec["opener_cell"]["attempts"], rec["opener_cell"]["picked_attempt_index"]
    pos = bool(key(a[0]).get("leaked")) and not key(a[i]).get("leaked")
    brk = not key(a[i]).get("ends_clean")
    print(f"POSITIVE  Bangkok/Pratunam: leak on attempt 0 → clean pick  : {pos}")
    print(f"          …and the pick is a runaway (ends_clean false)     : {brk}")
    ok &= pos and brk

    p2 = "docs/test-results/session-113"
    found = inert_seen = 0
    for f in glob.glob(p2 + "/**/game-*.json", recursive=True):
        r = json.load(open(f))
        at = (r.get("opener_cell") or {}).get("attempts") or []
        if len(at) > 1 and not (r.get("arm_rails") or {}).get("sampled"):
            found += 1
            if len({(x.get("text") or "") for x in at}) == 1:
                inert_seen += 1
    print(f"NEGATIVE  S113 greedy retries: {inert_seen}/{found} byte-identical (expect ALL)")
    ok &= found > 0 and inert_seen == found
    print("\nVALIDATED — both directions" if ok else "\nFAILED — do not publish a number from this")
    return 0 if ok else 1


if __name__ == "__main__":
    args = sys.argv[1:]
    if not args or args[0] == "--validate":
        sys.exit(validate())
    for d in args:
        report(d)
