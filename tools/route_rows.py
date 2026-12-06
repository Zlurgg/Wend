#!/usr/bin/env python3
"""S163 — the planned-day arm's rows: where the opener's stops sit, and what the plan cost.

Usage:
    tools/route_rows.py DIR [DIR ...] [--show] [--far-km 5]

Each DIR holds `game-*.json` records (one arm). The first DIR is the control; games pair across arms
by `anchor_label`. Per arm, over the openers:

- `far`      openers naming at least one fed item more than --far-km from the anchor (the primary row).
             Listings by haversine on their recorded lat/lng; near-pins by their recorded `km`.
- `maxkm`    median of each opener's furthest named item.
- `pins`     fed near-pins named / fed (the fame the pins bring; a fall is the mush veto's signal).
- `rsv named` reserved (clue) pins the opener named anyway, from the article or recall. Never fed, so out of
             `top3` and `named`, but IN `far` (S164: the reach arm moves the far pins to the reserve).
- `top3`     named items that sat in feed slots 1-3 / all named (reading top-down).
- `named`    median fed items named per opener.
- `tense`    openers with future/intent tense ("I planned", "I wanted to", "I was going to", "I would" ...).
- `timetable` openers with a sentence opening on First / Next / Finally / Afterwards / After that.
             "Then" is NOT counted: the control already uses it in most openers.
- `recite`   openers repeating a fed distance word ("close by", "further out", "a long way out").

WHAT IT MISSES (read these before quoting a row):
- Naming is a literal, case-insensitive, word-bounded match of the fed NAME in the opener (markdown
  stripped), so it is a FLOOR: "the monument on Breed's Hill" for `Bunker Hill Monument` counts nothing
  (S162's probe found 3 such misses in 51 by hand). A name matched only inside a longer named item's
  span is dropped, so nesting does not over-count.
- A near-pin whose WDQS distance was missing is recorded as `km` 0.0 (NearPin.kt) and reads as close:
  9 of 2,450 recorded pins S150+ carry 0.0, some genuinely on the anchor.
- Distance is from the ANCHOR, not between stops: two "far" items in opposite directions read the same
  as two together. `far` asks "did the day leave the neighbourhood", not "was the route walkable".
- An item with no coordinates (13% of S162's feed) has no distance and can never count as far.
- `tense` cannot tell narration of a past intention ("I had wanted to see it for years") from a plan
  leaking onto the page; read every hit with --show.
- "close by" is ordinary English, so `recite` can fire on a sentence the feed did not cause; read hits.
"""
import argparse
import glob
import json
import math
import os
import re
import statistics

TENSE = re.compile(
    r"\b(?:I|we)(?:['’]ll\b|\s+(?:had\s+)?(?:planned|plan|intended|meant to|wanted to|was going to|were going to|will|would)\b)",
    re.I,
)
TIMETABLE = re.compile(r"(?:^|[.!?]\s+)(?:First|Firstly|Next|Finally|Afterwards|After that)\b,?")
RECITE = re.compile(r"\b(?:close by|further out|a long way out)\b", re.I)


def hav(a, b, c, d):
    p1, p2 = math.radians(a), math.radians(c)
    h = math.sin((p2 - p1) / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(math.radians(d - b) / 2) ** 2
    return 2 * 6371.0 * math.asin(math.sqrt(h))


def norm(s):
    return re.sub(r"\s+", " ", re.sub(r"[*_]", "", s)).lower()


def opener_text(c):
    i = c.get("picked_attempt_index")
    if i is None or not c.get("attempts"):
        return None
    return c["attempts"][i].get("text")


def fed_order(user_message, feed):
    """S170 — `feed` re-ordered by where each item's bullet sits in the recorded user message.

    A bullet is the item's when it IS the name, or the name followed by ` (` (a distance tag) or ` —` (a
    description), so `Garfield Park` cannot claim `Garfield Park Conservatory — …`. Each bullet is claimed once.
    Items with no bullet keep their relative order, after the found ones. No message: `feed` unchanged."""
    if not user_message:
        return feed
    bullets = [l[2:] for l in user_message.splitlines() if l.startswith("- ")]
    claimed = set()

    def pos(name):
        for j, b in enumerate(bullets):
            if j not in claimed and (b == name or b.startswith(name + " (") or b.startswith(name + " —")):
                claimed.add(j)
                return j
        return len(bullets)

    keyed = [(pos(item[1]), k, item) for k, item in enumerate(feed)]
    return [item for _, _, item in sorted(keyed)]


def read_game(g):
    c = g.get("opener_cell") or {}
    raw = opener_text(c)
    if not raw:
        return None
    text = norm(raw)
    alat, alng = c["jittered_coord"]["lat"], c["jittered_coord"]["lng"]
    menu = c.get("menu") or []
    pins = c.get("near_pins") or []
    sights = [m for m in menu if m["type"] not in ("EAT", "DRINK")]
    food = [m for m in menu if m["type"] in ("EAT", "DRINK")]
    # Feed order is PinPlacement.FIRST: pins, then sights, then food (S88). Recorded arms all ran FIRST.
    feed = [("pin", p["label"], p.get("km")) for p in pins]
    for m in sights + food:
        km = hav(alat, alng, m["lat"], m["lng"]) if m.get("lat") is not None and m.get("lng") is not None else None
        feed.append((m["type"].lower(), m["name"], km))
    # S170 — the feed-order arm sorts lines within each block, so the lists above no longer give the fed order.
    # The recorded user message is what was fed: order by it, and keep the S88 order for anything not found.
    feed = fed_order(c.get("user_message"), feed)
    # S164 — the clue reserve is NOT fed, but an opener can still name a reserved pin from the article or
    # recall. Matched (appended after the feed, so no fed slot moves) so `far` sees it on EVERY arm: the reach
    # arm moves the far pins here, and matching the feed alone would hide them on that arm only (S105).
    feed += [("rsv", p["label"], p.get("km")) for p in (c.get("reserved_pins") or [])]
    # Word-bounded, and a match inside a LONGER named item's span is dropped: naming `Garfield Park
    # Conservatory` must not also credit `Garfield Park` (16 such nested pairs in S162's 45 records).
    spans = []
    for i, (kind, name, km) in enumerate(feed):
        n = norm(name)
        if not n:
            continue
        for m in re.finditer(r"(?<!\w)" + re.escape(n) + r"(?!\w)", text):
            spans.append((m.start(), m.end(), i))
    kept = {i for (a, b, i) in spans
            if not any(a2 <= a and b <= b2 and (b2 - a2) > (b - a) for (a2, b2, _) in spans)}
    named = [(i + 1, kind, name, km) for i, (kind, name, km) in enumerate(feed) if i in kept]
    plain = re.sub(r"[*_]", "", raw)
    return dict(
        anchor=g["anchor_label"],
        raw=raw,
        named=named,
        pins_fed=len(pins),
        pins_named=sum(1 for n in named if n[1] == "pin"),
        rsv_named=sum(1 for n in named if n[1] == "rsv"),
        words=len(raw.split()),
        tense=[m.group(0) for m in TENSE.finditer(raw)],
        timetable=[m.group(0).strip(" .!?") for m in TIMETABLE.finditer(plain)],
        recite=[m.group(0) for m in RECITE.finditer(raw)],
    )


def read_dir(d):
    out = {}
    for f in sorted(glob.glob(os.path.join(d, "game-*.json"))):
        r = read_game(json.load(open(f)))
        if r:
            out[r["anchor"]] = r
    return out


def far_of(r, far_km):
    return any(km is not None and km > far_km for _, _, _, km in r["named"])


def summary(name, games, far_km):
    n = len(games)
    rs = list(games.values())
    # `top3` and `named` are about the FEED, so a named reserved pin (never fed) is left out of both.
    allnamed = [x for r in rs for x in r["named"] if x[1] != "rsv"]
    # An opener naming nothing with a distance has no furthest stop: skipped, not scored 0 (a 0 would pull
    # the median toward the arm that names less, the mush direction).
    maxkms = [max(ks) for r in rs if (ks := [km for *_, km in r["named"] if km is not None])]
    pf = sum(r["pins_fed"] for r in rs)
    return (
        f"{name:<14} n={n:<3} far {sum(far_of(r, far_km) for r in rs):>2}  "
        f"maxkm med {statistics.median(maxkms) if maxkms else 0:>4.1f}  "
        f"pins {sum(r['pins_named'] for r in rs)}/{pf}  "
        f"top3 {sum(1 for x in allnamed if x[0] <= 3)}/{len(allnamed)}  "
        f"named med {statistics.median([sum(1 for x in r['named'] if x[1] != 'rsv') for r in rs]) if rs else 0:.1f}  "
        f"rsv named {sum(r['rsv_named'] for r in rs)}  "
        f"tense {sum(1 for r in rs if r['tense'])}  timetable {sum(1 for r in rs if r['timetable'])}  "
        f"recite {sum(1 for r in rs if r['recite'])}  words med {statistics.median([r['words'] for r in rs]) if rs else 0:.0f}"
    )


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("dirs", nargs="+")
    ap.add_argument("--show", action="store_true")
    ap.add_argument("--far-km", type=float, default=5.0)
    a = ap.parse_args()
    arms = [(os.path.basename(os.path.normpath(d)) or d, read_dir(d)) for d in a.dirs]
    for name, games in arms:
        print(summary(name, games, a.far_km))
    if len(arms) > 1:
        cname, ctl = arms[0]
        for name, games in arms[1:]:
            both = sorted(set(ctl) & set(games))
            if not both:
                print(f"  {name} vs {cname}: NO PAIRED ANCHORS — different draws, flips not comparable")
                continue
            co = sum(1 for k in both if far_of(ctl[k], a.far_km) and not far_of(games[k], a.far_km))
            ao = sum(1 for k in both if far_of(games[k], a.far_km) and not far_of(ctl[k], a.far_km))
            print(f"  {name} vs {cname}: paired {len(both)}, far flips ctl-only {co}, arm-only {ao}")
    if a.show:
        for name, games in arms:
            print(f"\n=== {name}")
            for k, r in games.items():
                far = [f"{n} {km:.1f}km" for _, kind, n, km in r["named"] if km is not None and km > a.far_km]
                hits = r["tense"] + r["timetable"] + r["recite"]
                if far or hits:
                    print(f"- {k}: far={far} tense={r['tense']} timetable={r['timetable']} recite={r['recite']}")
                    for h in set(hits):
                        for s in re.split(r"(?<=[.!?])\s+", r["raw"]):
                            if h in s:
                                print(f"    > {s.strip()}")


if __name__ == "__main__":
    main()
