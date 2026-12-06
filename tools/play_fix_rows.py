#!/usr/bin/env python3
"""S162 — the rows of `docs/plans/session-162-play-fixes.md`: the three defects the user read in the process arm's play
(recited weather, the stock close, invented bearings), plus the guards, paired by anchor against one control.

    python3 tools/play_fix_rows.py <control dir> <arm dir> [<arm dir> ...] [--show]

Reads each record's PICKED attempt's raw text (`attempts[picked_attempt_index].text`), never the masked one: the mask
covers names, and a counter keyed on words should not see `███`. `--show` prints every hit sentence, which is how the
counters were validated (read the hits, both directions) and how a reader checks them on a new batch.

Wrong about:
  * **temperature** counts any `N°`, `N degrees`, so a fed height in degrees of slope would count. None seen in S150–S162.
  * **stock close** keys on FRAMES in the LAST sentence (the day ended/done/over, end of the day, I finished, turned back,
    lowercase `home`). An ending that is flat but phrased otherwise (*"I left only the sound of the animals behind"*) is
    missed; read `--show` beside it. `home` is lowercase-only so `Aldea Home + Baby` does not count.
  * **bearing** counts a lowercase compass word after a movement verb or in `from the <bearing>`. Capitalised names
    (`East Harbor`, `North Beach Festival`) are excluded by case; a fed lowercase phrase (*"north of the square"*) copied
    from the menu is counted as invented here, so check `--show` against the `user_message` when the row moves.
"""
import glob
import json
import re
import statistics
import sys

SENT = re.compile(r"(?<=[.!?])\s+(?=[A-Z\"'*])")
TEMP = re.compile(r"-?\d+\s*°|\b-?\d+\s*degrees?\b", re.I)
FEELS = re.compile(r"feel(s|ing)? like\s*-?\d", re.I)
HIGHLOW = re.compile(r"\bhigh\s*-?\d+\s*°.{0,12}\blow\s*-?\d+", re.I)
CLOSE = [
    re.compile(r"\bthe day (had )?(ended|was done|was over|closed|folded|finished|came to an end)", re.I),
    re.compile(r"\bday(['’]s)? (end|done|over)\b", re.I),
    re.compile(r"\bend of the day\b", re.I),
    re.compile(r"^(then |finally,? )?I finished\b", re.I),
    re.compile(r"\bfinished the day\b", re.I),
    re.compile(r"\b(turned|headed|walked|made my way|went) (back|home)\b", re.I),
    re.compile(r"\bhome\b"),
]
BEAR = r"(north|south|east|west)(-?(east|west))?(wards?)?"
MOVE = re.compile(
    r"\b(walked|moved|headed|turned|went|drove|followed|crossed|wandered|continued|cycled|strolled|pushed|made my way|"
    r"stepped|rode|drifted|walk|move|head)\b[^.,;—–]{0,25}?\b" + BEAR + r"\b"
)
FROM = re.compile(r"\bfrom the " + BEAR + r"\b")


def load(d):
    out = {}
    for p in sorted(glob.glob(f"{d}/game-*.json")):
        j = json.load(open(p))
        oc = j["opener_cell"]
        if not oc.get("attempts"):
            continue
        a = oc["attempts"][oc["picked_attempt_index"]]
        out[j["anchor_label"]] = (a["text"].strip(), a["pick_key"], oc.get("user_message") or "")
    return out


def rows(text):
    sents = SENT.split(text)
    last = sents[-1] if sents else ""
    bear = [s for s in sents if MOVE.search(s) or FROM.search(s)]
    return {
        "temp": [s for s in sents if TEMP.search(s)],
        "copied": [s for s in sents if FEELS.search(s) or HIGHLOW.search(s)],
        "close": [last] if any(c.search(last) for c in CLOSE) else [],
        "bearing": bear,
    }


def summary(name, recs, show):
    n = len(recs)
    r = {k: rows(t) for k, (t, _, _) in recs.items()}
    pk = [p for (_, p, _) in recs.values()]
    words = [p["words"] for p in pk]
    named = [p["named"] for p in pk]
    count = lambda key: sum(1 for v in r.values() if v[key])
    print(
        f"{name:10} n={n:2}  temp {count('temp'):2}  copied {count('copied'):2}  close {count('close'):2}  "
        f"bearing {count('bearing'):2}  |  named med {statistics.median(named):.1f} ≥6 {sum(x >= 6 for x in named):2}  "
        f"leaks {sum(bool(p['leaked']) for p in pk):2}  words med {statistics.median(words):.0f} max {max(words)}  "
        f">600 {sum(w > 600 for w in words)}  looping {sum(p['looping'] for p in pk)}  ends_clean {sum(p['ends_clean'] for p in pk)}"
    )
    if show:
        for k, v in r.items():
            for key in ("temp", "close", "bearing"):
                for s in v[key]:
                    print(f"    {key:7} {k[:28]:28} {s[:150]}")
    return r


def main(argv):
    show = "--show" in argv
    dirs = [a for a in argv if a != "--show"]
    if len(dirs) < 1:
        print(__doc__)
        return 2
    ctl = load(dirs[0])
    rc = summary("control", ctl, show)
    for d in dirs[1:]:
        arm = load(d)
        both = sorted(set(ctl) & set(arm))
        if len(both) != len(ctl) or len(both) != len(arm):
            print(f"  ! {d}: {len(both)} paired, control {len(ctl)}, arm {len(arm)}")
        ra = summary(d.rstrip("/").split("/")[-1], {k: arm[k] for k in both}, show)
        for key in ("temp", "close", "bearing"):
            c_only = sum(1 for k in both if rc[k][key] and not ra[k][key])
            a_only = sum(1 for k in both if ra[k][key] and not rc[k][key])
            print(f"    {key:7} flips ctl-only {c_only}, arm-only {a_only}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
