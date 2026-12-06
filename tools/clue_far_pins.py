#!/usr/bin/env python3
"""S164 — where the far near-pins go: the opener, the clues, or nowhere.

Usage:
    tools/clue_far_pins.py DIR [DIR ...] [--far-km 6] [--show]

Each DIR holds `game-*.json` records (one arm). A game's pins are `opener_cell.reserved_pins` + `near_pins`
(the reserve, then what the opener was fed); a pin is FAR when its recorded `km` > --far-km (the reach arm's
edge, `STOP_FURTHER_KM`). Per arm:

- `far pins`        far pins in the game's pin set, and how many were fed to the opener.
- `pinless openers` games whose opener was fed no pin at all (the mush veto's case).
- `fed to clues`    far pins appearing in any clue's `fed_items`, distinct per game, by rung.
- `served`          far-pin-fed clues that were served, and how many of those leaked.

--show lists every served clue fed a far pin, for the read (wrong place, recitation).

WHAT IT MISSES:
- A far pin is matched in `fed_items` by its exact label (case-insensitive). The deal feeds pins under their
  label, so this holds today; a renamed or truncated label would read as not fed.
- `fed` is not `used`: a clue fed a far pin often writes about a listing instead (S163: Vancouver's Nitobe
  Memorial Garden fed, Christ Church Cathedral written). Read --show for whether the pin is in the text.
- A missing WDQS distance is recorded at 0.0 km and reads as near (9 of 2,450 pins, S163).
"""
import argparse
import collections
import glob
import json
import os


def label_of(x):
    return x if isinstance(x, str) else (x.get("name") or x.get("label") or "")


def read_arm(d, far_km):
    st = collections.Counter()
    shown = []
    for f in sorted(glob.glob(os.path.join(d, "game-*.json"))):
        g = json.load(open(f))
        c = g.get("opener_cell") or {}
        fed_opener = c.get("near_pins") or []
        pins = {p["label"].lower(): p for p in (c.get("reserved_pins") or []) + fed_opener}
        far = {k for k, p in pins.items() if p.get("km", 0.0) > far_km}
        st["games"] += 1
        st["far_pins"] += len(far)
        st["far_fed_opener"] += sum(1 for p in fed_opener if p["label"].lower() in far)
        st["pinless"] += 0 if fed_opener else 1
        dealt = collections.defaultdict(set)
        for cr in g.get("clue_reveals") or []:
            hits = [k for k in (label_of(x).lower() for x in (cr.get("fed_items") or [])) if k in far]
            for k in hits:
                dealt[cr["rung"]].add(k)
            if hits and cr.get("served"):
                st["served"] += 1
                st["served_leaked"] += 1 if cr.get("leaked") else 0
                for k in hits:
                    shown.append((g["anchor_label"], cr["rung"], pins[k]["label"], pins[k]["km"],
                                  bool(cr.get("leaked")), (cr.get("masked_text") or cr.get("text") or "").strip()))
        for rung, ks in dealt.items():
            st[f"fed_{rung}"] += len(ks)
        st["fed_any"] += len(set().union(*dealt.values())) if dealt else 0
    return st, shown


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("dirs", nargs="+")
    ap.add_argument("--far-km", type=float, default=6.0)
    ap.add_argument("--show", action="store_true")
    a = ap.parse_args()
    for d in a.dirs:
        st, shown = read_arm(d, a.far_km)
        name = os.path.basename(os.path.normpath(d))
        rungs = " ".join(f"{k[4:]} {v}" for k, v in sorted(st.items()) if k.startswith("fed_") and k != "fed_any")
        print(f"{name:<14} n={st['games']:<3} far pins {st['far_pins']} (opener fed {st['far_fed_opener']})  "
              f"pinless openers {st['pinless']}  fed to clues {st['fed_any']} [{rungs}]  "
              f"served {st['served']} (leaked {st['served_leaked']})")
        if a.show:
            for anchor, rung, label, km, leaked, text in shown:
                print(f"  {anchor} · {rung} · {label} {km:.1f} km{' · LEAKED' if leaked else ''}\n    {text[:300]}")


if __name__ == "__main__":
    main()
