#!/usr/bin/env python3
"""S106 — how often does a FED CLUE ITEM's own NAME contain the answer's own name?

The question the S106 playtest raised. `San Francisco Opera` was fed at the TOWN rung of
`San Francisco/Civic Center-Tenderloin`, the model wrote it, and the leak scan cleared it —
`detectLeak` strips handed names before scanning, longest-first, so the handed name swallowed
the forbidden phrase inside it (LeakPolicy.kt:116).

That clearance is DELIBERATE and documented: it is what lets `Whitstable Castle` clear when
Whitstable Castle was on the menu. So this probe does not ask "is it a bug" — it asks
**how much material a drop rule would cost**, because the answer decides whether the fix is
`drop`, `drop-if-an-alternative-exists`, or `leave it alone`.

Reads the recorded corpus only. No network.

    python3 tools/probe_name_hand.py docs/test-results
"""
import json, re, sys, glob, os
from collections import Counter

def forbidden_phrases(anchor_label, country):
    """The subset of LeakPolicy.forbiddenPhrases computable from a record.

    Anchor label split on / , ( ) — slashes and commas separate Wikivoyage title parts and
    parentheses hold its disambiguator — plus the country. NOT the demonyms, language or
    native label: they are not on the record. So every count here is a FLOOR.
    """
    out = [p.strip() for p in re.split(r'[/,()]', anchor_label)]
    if country:
        out.append(country)
    return [p for p in out if len(p) >= 3]

def leak_regex(phrase):
    """LeakPolicy.leakRegex — letter lookarounds, not \\b, so it can see `D.C.`."""
    if any(c.isalpha() and ord(c) > 0x24F for c in phrase):
        return re.compile(re.escape(phrase), re.IGNORECASE)
    return re.compile(r'(?<![^\W\d_])' + re.escape(phrase) + r'(?![^\W\d_])', re.IGNORECASE)

def main(root):
    files = sorted(glob.glob(os.path.join(root, '**', 'game-*.json'), recursive=True))
    tot_items = tot_hands = 0
    clues = hand_clues = wiped = 0
    served_hands = 0
    examples, by_anchor = [], Counter()
    games = 0
    for f in files:
        try:
            d = json.load(open(f))
        except Exception:
            continue
        anchor = d.get('anchor_label')
        if not anchor:
            continue
        games += 1
        country = next((r['name'] for r in d.get('ladder') or [] if r.get('kind') == 'COUNTRY'), None)
        pats = [(p, leak_regex(p)) for p in forbidden_phrases(anchor, country)]
        for c in d.get('clue_reveals') or []:
            fed = c.get('fed_items') or []
            if not fed:
                continue
            clues += 1
            tot_items += len(fed)
            hands = [(n, p) for n in fed for p, rx in pats if rx.search(n)]
            if hands:
                hand_clues += 1
                tot_hands += len(set(n for n, _ in hands))
                by_anchor[anchor] += 1
                if len(set(n for n, _ in hands)) == len(fed):
                    wiped += 1
                if c.get('served'):
                    served_hands += 1
                    txt = c.get('text') or ''
                    for n, p in hands:
                        # did the model actually WRITE the handing name to the player?
                        if leak_regex(n).search(txt):
                            examples.append((anchor, c.get('rung'), n, p, txt[:120]))
    print(f"{games} games · {clues} clues with fed items · {tot_items} fed items\n")
    print(f"fed items whose NAME contains a forbidden phrase : {tot_hands}/{tot_items} "
          f"({100*tot_hands/max(tot_items,1):.1f}%)")
    print(f"clues fed at least one                           : {hand_clues}/{clues} "
          f"({100*hand_clues/max(clues,1):.1f}%)")
    print(f"  ...of those, SERVED to a player                : {served_hands}")
    print(f"clues where EVERY fed item is one (a drop empties the pool): {wiped}/{clues} "
          f"({100*wiped/max(clues,1):.1f}%)   <-- the cost of a blanket drop\n")
    print(f"--- the {len(examples)} cases where the model WROTE the handing name to a player ---")
    for a, rung, n, p, t in examples:
        print(f"  [{rung:7}] {a}\n      item {n!r} contains {p!r}\n      → {t}")
    print(f"\n--- anchors by count of clues fed one ---")
    for a, n in by_anchor.most_common(15):
        print(f"  {n:3}  {a}")

if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else 'docs/test-results')
