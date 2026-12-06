#!/usr/bin/env python3
"""S122 — **the leak gate is binary and the leaks are not.**

    python3 tools/leak_severity.py --validate
    python3 tools/leak_severity.py --corpus
    python3 tools/leak_severity.py docs/test-results/session-121/default/arm-*

`detectLeak` returns a LIST of terms and every consumer treats it as a boolean. The opener's leak
gate accepts a retry only when it leaks NOTHING, so a strictly better retry is discarded and the
leaking original ships. This counts how often that happens, and — the point of the session — how
often ranking on the list's LENGTH instead of on the severity ORDER would ship the worse opener.

    town name > region > country > demonym / language

**The tiers are read off the DATA, never guessed from the string.** `anchor_label` gives the town
and (from its parenthetical) the region; the frozen `itinerary-context.json` gives the country, the
demonyms, the languages and the native label. A game whose pass has no frozen context is EXCLUDED
and counted as excluded — a term that cannot be classified must not be silently binned as a demonym,
which is the tier a residual would land in and the least severe one there is.

**This is a second copy of a matching rule** (the first is `LeakPolicy.kt`), which is the shape
S81/S101/S102 warn about. `--validate` is what keeps the two honest: both are read against the same
external table of hand-checked pairs, and the Kotlin `LeakSeverityTest` asserts the same six cases.

## The comparison this makes, and its one limitation

The record does not say WHICH gate produced a second attempt — the viability retry and the leak
retry both just append. So the scan compares the **first** attempt against the **last**, over games
where the first attempt leaked. Where three attempts exist both gates fired and the last one is the
leak retry; where two exist it may be either. Stated rather than hidden: it is the same definition
the S121 close counted under, so the numbers are comparable to the ones in the kickoff.
"""
import glob
import json
import os
import sys
import unicodedata

TIERS = ["town", "region", "country", "demonym"]


def fold(s):
    """Diacritics and case, on both sides — `Rīga` must not pass a filter built for `Riga` (S117)."""
    return "".join(c for c in unicodedata.normalize("NFD", s or "") if not unicodedata.combining(c)).lower().strip()


def key(a):
    """`pick_key` is a JSON STRING in some records and a dict in others — accept both."""
    k = a.get("pick_key") or {}
    if isinstance(k, str):
        try:
            k = json.loads(k)
        except Exception:
            return {}
    return k if isinstance(k, dict) else {}


def anchor_own_names(label):
    """The port of `anchorOwnNames`: split on the Wikivoyage title separators, keep parts >= 3."""
    out, seen = [], set()
    for part in label.replace("/", "\x00").replace(",", "\x00").replace("(", "\x00").replace(")", "\x00").split("\x00"):
        p = part.strip()
        if len(p) >= 3 and p.lower() not in seen:
            seen.add(p.lower())
            out.append(p)
    return out


def anchor_region_names(label):
    """The parenthetical disambiguator — *Kingston (**Ontario**)*. A subset of `anchor_own_names`."""
    own = {p.lower() for p in anchor_own_names(label)}
    out, seen, depth, buf = [], set(), 0, ""
    for ch in label:
        if ch == "(":
            depth, buf = depth + 1, ""
        elif ch == ")" and depth:
            depth -= 1
            for seg in buf.replace(",", "/").split("/"):
                s = seg.strip()
                if len(s) >= 3 and s.lower() in own and s.lower() not in seen:
                    seen.add(s.lower())
                    out.append(s)
        elif depth:
            buf += ch
    return out


def anchor_town_names(label):
    region = {p.lower() for p in anchor_region_names(label)}
    return [p for p in anchor_own_names(label) if p.lower() not in region]


def severity_of(term, label, pc):
    """Which tier, MOST SEVERE match winning. `None` when nothing in the data claims the term."""
    t = fold(term)
    town = [fold(x) for x in anchor_town_names(label)]
    if pc.get("nativeLabel"):
        town.append(fold(pc["nativeLabel"]))
    if t in town:
        return "town"
    if t in [fold(x) for x in anchor_region_names(label)]:
        return "region"
    if pc.get("country") and t == fold(pc["country"]):
        return "country"
    rest = [fold(x) for x in (pc.get("demonyms") or []) + (pc.get("otherLanguages") or [])]
    if pc.get("language"):
        rest.append(fold(pc["language"]))
    if t in rest:
        return "demonym"
    return None


def profile(terms, label, pc):
    """One count per tier, most severe first. `None` if any term could not be classified."""
    counts = [0, 0, 0, 0]
    for term in terms:
        s = severity_of(term, label, pc)
        if s is None:
            return None
        counts[TIERS.index(s)] += 1
    return counts


def strictly_better(cand, incumbent, label, pc):
    a, b = profile(cand, label, pc), profile(incumbent, label, pc)
    if a is None or b is None:
        return None
    for x, y in zip(a, b):
        if x != y:
            return x < y
    return False


def worst(terms, label, pc):
    p = profile(terms, label, pc)
    if p is None:
        return None
    for i, n in enumerate(p):
        if n:
            return TIERS[i]
    return "none"


def contexts_for(path):
    """The frozen context governing a game file: `itinerary-context.json` at or above its directory."""
    d = os.path.dirname(os.path.abspath(path))
    for _ in range(4):
        f = os.path.join(d, "itinerary-context.json")
        if os.path.exists(f):
            return json.load(open(f))
        d = os.path.dirname(d)
    return None


def rows(dirs):
    """Every game with a first-attempt leak and a later attempt, with its tiers resolved."""
    out, no_ctx, unclassified = [], 0, []
    for d in dirs:
        ctx = contexts_for(os.path.join(d, "x"))
        for f in sorted(glob.glob(os.path.join(d, "game-*.json"))):
            rec = json.load(open(f))
            oc = rec.get("opener_cell") or {}
            a, i = oc.get("attempts") or [], oc.get("picked_attempt_index")
            if i is None or not isinstance(i, int) or i >= len(a) or len(a) < 2:
                continue
            first, last = key(a[0]).get("leaked") or [], key(a[-1]).get("leaked") or []
            if not first:
                continue
            label = rec.get("anchor_label") or ""
            pc = ((ctx or {}).get(label) or {}).get("placeContext")
            if pc is None:
                no_ctx += 1
                continue
            if profile(first, label, pc) is None or profile(last, label, pc) is None:
                unclassified.append((label, first, last))
                continue
            out.append(dict(
                file=os.path.basename(f), label=label, pc=pc, first=first, last=last,
                session=next((x for x in f.split(os.sep) if x.startswith("session-")), "?"),
                arm=os.path.basename(os.path.dirname(f)),
                shipped=key(a[i]).get("leaked") or [], picked=i, n=len(a),
                sampled=bool((rec.get("arm_rails") or {}).get("sampled")),
                inert=len({(x.get("text") or "") for x in a}) == 1,
                words=[key(x).get("words") for x in a], ends=[key(x).get("ends_clean") for x in a],
            ))
    return out, no_ctx, unclassified


def report(dirs, title, sampled_only=False):
    rs, no_ctx, unc = rows(dirs)
    if sampled_only:
        rs = [r for r in rs if r["sampled"]]
        title += "   (SAMPLED ARMS ONLY)"
    print(f"\n{'=' * 78}\n{title}\n{'=' * 78}")
    print(f"{'games where attempt 0 LEAKED and a retry ran':52}{len(rs):>6}")
    print(f"{'  excluded — no frozen context for the pass':52}{no_ctx:>6}"
          + ("   ← not zero, so this is a SUBSET" if no_ctx else ""))
    if unc:
        print(f"{'  excluded — a term no data claims':52}{len(unc):>6}   ← classifier gap, read these")
        for u in unc[:5]:
            print(f"      {u[0][:30]:30} {u[1]} / {u[2]}")
    if not rs:
        print("  → nothing to read. Every rate below would be undefined, NOT zero.")
        return
    sampled = [r for r in rs if r["sampled"]]
    inert = [r for r in rs if r["inert"]]
    print(f"{'  of those, sampled arms':52}{len(sampled):>6}/{len(rs)}")
    print(f"{'  of those, INERT (retry byte-identical)':52}{len(inert):>6}/{len(rs)}"
          + ("   ← greedy: no better attempt EXISTS to discard" if inert else ""))

    both = [r for r in rs if r["last"]]
    print(f"\n--- THE LENGTH VIEW, which is how the defect was first counted ---")
    print(f"{'attempt 0 leaked AND the retry leaked too':52}{len(both):>6}")
    shorter = [r for r in both if len(r["last"]) < len(r["first"])]
    same = [r for r in both if len(r["last"]) == len(r["first"])]
    more = [r for r in both if len(r["last"]) > len(r["first"])]
    kept0 = [r for r in shorter if r["picked"] == 0]
    print(f"{'  retry leaked FEWER terms':52}{len(shorter):>6}")
    print(f"{'    …of those, SHIPPED ATTEMPT 0 ANYWAY':52}{len(kept0):>6}/{len(shorter)}")
    print(f"{'  retry leaked the same count':52}{len(same):>6}")
    print(f"{'  retry leaked more':52}{len(more):>6}")

    print(f"\n--- THE SEVERITY VIEW, which is what the gate should rank on ---")
    better = [r for r in rs if strictly_better(r["last"], r["first"], r["label"], r["pc"])]
    switch = [r for r in better if r["picked"] == 0]
    print(f"{'retry is STRICTLY BETTER on the order':52}{len(better):>6}/{len(rs)}")
    print(f"{'  …of those, the gate shipped attempt 0':52}{len(switch):>6}/{len(better)}"
          "   ← what the arm changes")
    trap = [r for r in shorter if not strictly_better(r["last"], r["first"], r["label"], r["pc"])]
    print(f"{'THE TRAP — shorter list, NOT better severity':52}{len(trap):>6}"
          "   ← ranking on size ships the WORSE opener here")
    for r in trap:
        print(f"      {r['label'][:32]:32} shipped {r['first']}  discarded {r['last']}")

    # Both rows are keyed on WHAT ACTUALLY SHIPPED, so they are comparable. The proposed arm takes
    # the retry when it beats the shipped attempt — which is the real incumbent, not attempt 0: the
    # viability gate may already have moved the pick before the leak gate ever ran.
    def proposed(r):
        return r["last"] if strictly_better(r["last"], r["shipped"], r["label"], r["pc"]) else r["shipped"]

    print(f"\n--- THE PRIMARY ROW: severity of the SHIPPED leak ---")
    for lens, name in ((lambda r: r["shipped"], "as the gate ships it today"),
                       (proposed, "under the severity gate")):
        tally = {t: 0 for t in TIERS + ["none"]}
        for r in rs:
            w = worst(lens(r), r["label"], r["pc"])
            if w in tally:
                tally[w] += 1
        print(f"  {name:44}" + "  ".join(f"{t}={tally[t]}" for t in TIERS + ["none"]))
    moved = [r for r in rs if proposed(r) is not r["shipped"]]
    detowned = [r for r in moved if worst(r["shipped"], r["label"], r["pc"]) == "town"
                and worst(proposed(r), r["label"], r["pc"]) != "town"]
    print(f"{'  games the arm SWITCHES':52}{len(moved):>6}/{len(rs)}")
    print(f"{'  TOWN leaks it removes':52}{len(detowned):>6}")
    # **A corpus-wide count can describe a dead architecture** (S106) — the arms differ, so break it
    # down. The row that matters for a live decision is the newest one on the CURRENT default.
    by = {}
    for r in rs:
        b = by.setdefault(r["session"], [0, 0, 0])
        b[0] += 1
        if proposed(r) is not r["shipped"]:
            b[1] += 1
            if (r["words"][-1] or 0) > 600 or r["ends"][-1] is False:
                b[2] += 1
    print("  by session   (games / switched / switched-to-a-runaway)")
    for k in sorted(by):
        print(f"      {k:22}{by[k][0]:>5}{by[k][1]:>10}{by[k][2]:>10}")

    print(f"\n--- THE COST ROW: does the arm ship a WORSE opener to avoid a leak? ---")
    # S121's floor arm passed its primary row and TRIPLED runaways. Pre-register the row the fix
    # could buy its win with, not only the row it should move.
    w0 = lambda r: r["words"][r["picked"]] or 1
    runaway = [r for r in moved if (r["words"][-1] or 0) > 600]
    cut = [r for r in moved if r["ends"][-1] is False]
    longer = [r for r in moved if (r["words"][-1] or 0) > 2 * w0(r)]
    print(f"{'  switched to an attempt over 600 words':52}{len(runaway):>6}/{len(moved)}")
    print(f"{'  switched to an attempt that does NOT end clean':52}{len(cut):>6}/{len(moved)}")
    print(f"{'  switched to an attempt 2x+ the shipped length':52}{len(longer):>6}/{len(moved)}")
    print("  every switch, worst first:")
    for r in sorted(moved, key=lambda r: -(r["words"][-1] or 0)):
        flag = "  ← RUNAWAY" if (r["words"][-1] or 0) > 600 or r["ends"][-1] is False else ""
        print(f"      {r['label'][:30]:30} {str(r['shipped'])[:34]:34} -> {str(r['last'])[:24]:24} "
              f"words {w0(r)}->{r['words'][-1]}  ends {r['ends'][-1]}{flag}")




def ab(ctrl_dir, arm_dir):
    """S122 — **the paired read.** Both arms are seeded, so they generate the SAME attempts in the
    same order and the only thing that can differ is WHICH ONE IS PICKED. That is what makes row 3
    a real control rather than a hope: everything the gate does not touch must come back identical.
    """
    def load(d):
        out = {}
        for f in sorted(glob.glob(os.path.join(d, "game-*.json"))):
            r = json.load(open(f))
            oc = r.get("opener_cell") or {}
            a, i = oc.get("attempts") or [], oc.get("picked_attempt_index")
            if i is None or not isinstance(i, int) or i >= len(a):
                continue
            # **WHICH retry is which, from the SEED.** `generate(n)` uses `seedBase + n`, so
            # offset 1 is the VIABILITY retry and offset 2 is the LEAK retry. Keying the control
            # row on attempt 0 was wrong and reported a false FAIL on draw 2: the viability gate
            # can move the pick BEFORE the leak gate runs, so a game with a clean attempt 0 can
            # still reach the leak gate with a leaking incumbent (Paris/2nd arrondissement).
            base = a[0].get("seed")
            offsets = [((x.get("seed") or 0) - (base or 0)) for x in a]
            out[r.get("anchor_label")] = dict(
                a=a, i=i, text=(a[i].get("text") or ""), gate_ran=(2 in offsets),
                leaked=key(a[i]).get("leaked") or [], first=key(a[0]).get("leaked") or [],
                words=key(a[i]).get("words"), ends=key(a[i]).get("ends_clean"),
                named=key(a[i]).get("named"), rails=r.get("arm_rails") or {},
            )
        return out

    C, A = load(ctrl_dir), load(arm_dir)
    ctx = contexts_for(os.path.join(arm_dir, "x")) or {}
    both = [k for k in C if k in A]
    print(f"\n{'=' * 78}\nA/B  ·  control={os.path.basename(ctrl_dir)}  arm={os.path.basename(arm_dir)}"
          f"\n{'=' * 78}")
    print(f"{'anchors in BOTH arms':52}{len(both):>6}   "
          f"(control {len(C)}, arm {len(A)})")
    if len(C) != len(A) or len(both) != len(C):
        print("  !! the arms are NOT the same set — read the missing ones before anything else")
        for k in sorted(set(C) ^ set(A)):
            print(f"      only in {'control' if k in C else 'arm':7} {k}")
    if not both:
        return

    # Verify the arms differ by the ONE flag, and by nothing else (S111: the wiring is part of it).
    rc = {k: v for k, v in (C[both[0]]["rails"]).items()}
    ra = {k: v for k, v in (A[both[0]]["rails"]).items()}
    diff = {k for k in set(rc) | set(ra) if rc.get(k) != ra.get(k)}
    print(f"{'  arm_rails differing between the arms':52}{str(sorted(diff)):>6}"
          + ("   ← MUST be exactly leak_severity_gate" if diff else ""))

    same = [k for k in both if C[k]["text"] == A[k]["text"]]
    moved = [k for k in both if C[k]["text"] != A[k]["text"]]

    print("\n--- ROW 3 · THE CONTROL: what the gate does not touch must be identical ---")
    # The control set is the games the LEAK GATE NEVER RAN ON — identified by the absence of a
    # seed-offset-2 attempt, not by attempt 0 being clean.
    off = [k for k in both if not C[k]["gate_ran"]]
    off_same = [k for k in off if k in same]
    print(f"{'games the leak gate NEVER RAN on':52}{len(off):>6}")
    print(f"{'  …byte-identical across the arms':52}{len(off_same):>6}/{len(off)}"
          + ("   ← PASS" if len(off_same) == len(off) else "   ← FAIL, the change is reaching further"))
    on = [k for k in both if C[k]["gate_ran"]]
    on_same = [k for k in on if k in same]
    print(f"{'games the leak gate RAN on':52}{len(on):>6}")
    print(f"{'  …byte-identical anyway (gate agreed)':52}{len(on_same):>6}/{len(on)}")
    print(f"{'  …the arm SWITCHED':52}{len(moved):>6}")
    for k in moved:
        if not C[k]["gate_ran"]:
            print(f"      !! {k}: switched with no leak retry present — investigate")
    # Every switch must land on the leak retry itself, never on some other attempt.
    bad = [k for k in moved if A[k]["i"] != len(A[k]["a"]) - 1]
    print(f"{'  switches landing on the LEAK RETRY':52}"
          f"{len(moved) - len(bad):>6}/{len(moved)}"
          + ("" if not bad else f"   ← {bad} did NOT"))

    print("\n--- ROW 1 · PRIMARY: severity of the SHIPPED leak ---")
    unk = []
    for name, D in (("control", C), ("arm    ", A)):
        tally = {t: 0 for t in TIERS + ["none"]}
        for k in both:
            pc = ((ctx.get(k) or {}).get("placeContext")) or {}
            w = worst(D[k]["leaked"], k, pc)
            if w is None:
                unk.append((name, k, D[k]["leaked"]))
            else:
                tally[w] += 1
        print(f"  {name:10}" + "  ".join(f"{t}={tally[t]}" for t in TIERS + ["none"]))
    print(f"{'  leaked at all — control':52}"
          f"{len([k for k in both if C[k]['leaked']]):>6}/{len(both)}")
    print(f"{'  leaked at all — arm':52}"
          f"{len([k for k in both if A[k]['leaked']]):>6}/{len(both)}")
    for u in unk:
        print(f"      unclassified in {u[0]}: {u[1]} {u[2]}")

    print("\n--- ROW 2 · COST: does the arm ship a WORSE opener to avoid a leak? ---")
    for name, D in (("control", C), ("arm    ", A)):
        run = [k for k in both if (D[k]["words"] or 0) > 600]
        cut = [k for k in both if D[k]["ends"] is False]
        ws = sorted((D[k]["words"] or 0) for k in both)
        med = ws[len(ws) // 2]
        print(f"  {name}  runaways(>600w) {len(run):>3}/{len(both)}   "
              f"not ends_clean {len(cut):>3}/{len(both)}   median words {med:>5}   "
              f"longest {ws[-1]:>5}")
    print("  every switch:")
    for k in moved:
        pc = ((ctx.get(k) or {}).get("placeContext")) or {}
        print(f"      {k[:30]:30} {str(C[k]['leaked'])[:30]:30}({worst(C[k]['leaked'], k, pc)})"
              f" -> {str(A[k]['leaked'])[:24]:24}({worst(A[k]['leaked'], k, pc)})  "
              f"words {C[k]['words']}->{A[k]['words']}  ends {A[k]['ends']}  named {A[k]['named']}")



def validate():
    """**Both directions on hand-checked answers, before any number is published** (S102/S103).

    The table is the S121 close's, counted independently of this file. POSITIVE — five pairs whose
    retry is a strict improvement and must be ACCEPTED. NEGATIVE — the Kingston pair, where the
    retry is the SHORTER list and names the TOWN, and must be REFUSED. A classifier that only ever
    said "take the retry" would pass the positives alone, which is the whole point of the negative.
    """
    usa = dict(country="United States", language="English", demonyms=["American", "Americans"])
    pos = [
        ("Ulaanbaatar", ["Ulaanbaatar", "Mongolia"], ["Mongolian"],
         dict(country="Mongolia", language="Mongolian", demonyms=["Mongolian"])),
        ("Chipping Norton", ["Chipping Norton", "English", "United Kingdom"], ["United Kingdom"],
         dict(country="United Kingdom", language="English", demonyms=["British"])),
        ("Chicago", ["American", "Americans", "Chicago"], ["Americans"], usa),
        ("Bandung", ["Bandung", "Indonesia"], ["Indonesia"],
         dict(country="Indonesia", language="Indonesian", demonyms=["Indonesian"])),
        ("Cheshire (Massachusetts)", ["Cheshire", "Massachusetts"], ["Massachusetts"], usa),
    ]
    ok = True
    print("POSITIVE — a strict improvement must be ACCEPTED")
    for label, shipped, retry, pc in pos:
        got = strictly_better(retry, shipped, label, pc)
        ok &= got is True
        print(f"  {label[:28]:28} {str(shipped)[:38]:38} → {str(retry):22} accept={got}")

    print("NEGATIVE — the shorter list that names the TOWN must be REFUSED")
    ca = dict(country="Canada", language="English", demonyms=["Canadian"])
    got = strictly_better(["Kingston"], ["Canada", "Ontario"], "Kingston (Ontario)", ca)
    rev = strictly_better(["Canada", "Ontario"], ["Kingston"], "Kingston (Ontario)", ca)
    ok &= got is False and rev is True
    print(f"  {'Kingston (Ontario)':28} {str(['Canada','Ontario']):38} → {str(['Kingston']):22} accept={got}")
    print(f"  {'  …and the reverse':28} {str(['Kingston']):38} → {str(['Canada','Ontario']):22} accept={rev}")

    print("NEGATIVE — a clean retry must still win (the OFF rule is a subset)")
    sub = all(strictly_better([], inc, "Kingston (Ontario)", ca) is True
              for inc in (["Kingston"], ["Ontario"], ["Canada"], ["Canadian"]))
    ok &= sub
    print(f"  empty profile beats every non-empty one                              : {sub}")

    print("NEGATIVE — an unclassifiable term must return None, never a demonym")
    unk = severity_of("Ruritania", "Kingston (Ontario)", ca) is None
    ok &= unk
    print(f"  a term no data claims is excluded, not binned                        : {unk}")

    print("PARTITION — town and region cover anchorOwnNames exactly, without overlap")
    part = True
    for lab in ["Kingston (Ontario)", "Wilmington (North Carolina)", "Bangkok/Yaowarat",
                "Norfolk Island", "Canberra/Tuggeranong and Country ACT", "Visegrád"]:
        own = {p.lower() for p in anchor_own_names(lab)}
        t = {p.lower() for p in anchor_town_names(lab)}
        r = {p.lower() for p in anchor_region_names(lab)}
        part &= (t | r) == own and not (t & r)
    ok &= part
    print(f"  six label shapes partition cleanly                                   : {part}")

    print("\nVALIDATED — both directions" if ok else "\nFAILED — do not publish a number from this")
    return 0 if ok else 1


if __name__ == "__main__":
    args = sys.argv[1:]
    if not args or args[0] == "--validate":
        sys.exit(validate())
    if args and args[0] == "--ab":
        ab(args[1], args[2])
        sys.exit(0)
    sampled_only = "--sampled" in args
    args = [a for a in args if a != "--sampled"]
    if args and args[0] == "--corpus":
        dirs = sorted({os.path.dirname(f) for f in glob.glob("docs/test-results/**/game-*.json", recursive=True)})
        report(dirs, "THE WHOLE RECORDED CORPUS", sampled_only)
    else:
        report(args, "  ·  ".join(os.path.basename(d.rstrip("/")) for d in args), sampled_only)
