#!/usr/bin/env python3
"""S108 — image supply at the TOWN RUNG, which is a different denominator from S103's.

    python3 tools/probe_town_image_supply.py [--out docs/test-results/session-108/town-image]

S103 measured the pin channel's supply and got **mean 0.98 images a game, 44% of games with none**,
and `image-channel.md` turned that into its headline design decision: *"the cap is not the design
problem, the fallback is."*

That number is keyed on **what the OPENER NAMED**, because at S93 the image was going to sit in the
opener. The user's S108 decision moves it: the opener keeps its one town photograph (it breaks up the
wall of text) and the new imagery goes on the **TOWN RUNG'S CLUES**. The moment it moves, the key
moves with it — from `namedInOpener` to *the items the clue was actually fed* — and that set is
**strictly larger**, for two reasons the old figure subtracted away:

  1. **It is not just pins.** A town clue is dealt from reserved pins, un-named fed pins **and menu
     listings**, and a `Listing` carries a `wikidata` id too. Measured below: 24% of fed items are
     listings with a QID, a whole quarter of the supply S103 could not see.
  2. **It is what the opener did NOT name.** `dealTownCluePools` partitions *away* from what the
     opener spent, so the clue pool is the complement of the set S103 counted, not a subset of it.

So this is not a refinement of 0.98. It is the same measurement on the denominator the channel will
actually run on ([[feedback-verify-the-control-is-held]]), and it comes out at **mean 2.45, 20%
zero** — which flips the design decision back: the cap is live and the fallback is an edge case.

Two passes, both over the recorded corpus, no device:
  A. join every TOWN clue's `fed_items` back to the pins and menu listings of its own game, and count
     how many carry a Wikidata id at all;
  B. ask Wikidata which of those ids carry a P18 image.

Pass A is the honest half — an item with no QID can never have an image, whatever Wikidata says.
"""
from __future__ import annotations

import argparse
import collections
import json
import pathlib
import sys
import time
import urllib.parse
import urllib.request

UA = "WendResearch/1.0 (https://github.com/Zlurgg; zlurgg.marq@gmail.com)"
REPO = pathlib.Path(__file__).resolve().parent.parent
RESULTS = REPO / "docs" / "test-results"

# Every place a fed item's identity can come from. `reserved_pins` and `clue_pins` are the same field
# under two names across the arc; both are read so an older record stays readable rather than being
# silently counted as having no pins at all.
PIN_KEYS = ("near_pins", "reserved_pins", "clue_pins")
MENU_KEYS = ("picked_items", "menu", "reserve_menu")


def games():
    for p in sorted(RESULTS.rglob("game-*.json")):
        try:
            d = json.loads(p.read_text())
        except Exception:  # noqa: BLE001
            continue
        oc = d.get("opener_cell") or {}
        town = [c for c in (d.get("clue_reveals") or [])
                if c.get("rung") == "TOWN" and c.get("fed_items")]
        if oc and town:
            yield d, oc, town


def identity_maps(oc):
    """name → QID, for everything the town pool can deal. Names are matched exactly as fed."""
    pins, menu = {}, {}
    for key in PIN_KEYS:
        for pin in (oc.get(key) or []):
            for field in ("label", "title"):
                if pin.get(field):
                    pins[pin[field].strip().lower()] = pin.get("qid")
    for key in MENU_KEYS:
        for m in (oc.get(key) or []):
            if m.get("name"):
                menu[m["name"].strip().lower()] = m.get("wikidata")
    return pins, menu


def p18(qids, cache: pathlib.Path):
    if cache.exists():
        return set(json.loads(cache.read_text()))
    has = set()
    for i in range(0, len(qids), 180):
        chunk = qids[i:i + 180]
        q = ("SELECT ?item WHERE { VALUES ?item { "
             + " ".join("wd:" + x for x in chunk) + " } ?item wdt:P18 ?img }")
        url = "https://query.wikidata.org/sparql?format=json&query=" + urllib.parse.quote(q)
        req = urllib.request.Request(url, headers={"User-Agent": UA})
        r = json.loads(urllib.request.urlopen(req, timeout=60).read())
        has |= {b["item"]["value"].rsplit("/", 1)[-1] for b in r["results"]["bindings"]}
        time.sleep(1)
    cache.parent.mkdir(parents=True, exist_ok=True)
    cache.write_text(json.dumps(sorted(has)))
    return has


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default=str(RESULTS / "session-108" / "town-image"))
    args = ap.parse_args()
    out = pathlib.Path(args.out)
    out.mkdir(parents=True, exist_ok=True)

    kinds = collections.Counter()
    per_game, all_qids = [], set()
    for d, oc, town in games():
        pins, menu = identity_maps(oc)
        qs = []
        for c in town:
            for item in c["fed_items"]:
                k = item.strip().lower()
                if pins.get(k):
                    kinds["pin (has QID)"] += 1
                    qs.append(pins[k])
                elif menu.get(k):
                    kinds["listing WITH wikidata"] += 1
                    qs.append(menu[k])
                elif k in menu:
                    kinds["listing, NO wikidata"] += 1
                else:
                    kinds["unmatched"] += 1
        all_qids |= {q for q in qs if q.startswith("Q")}
        per_game.append(qs)

    if not per_game:
        raise SystemExit("No record carries both an opener_cell and a TOWN clue — nothing to measure.")

    has = p18(sorted(all_qids), out / "cache-p18.json")
    counts = [sum(1 for q in qs if q in has) for qs in per_game]
    n = len(counts)
    dist = collections.Counter(counts)
    zero = dist[0]
    total_items = sum(kinds.values())

    w = []
    w.append("# S108 — image supply at the TOWN RUNG\n")
    w.append("`tools/probe_town_image_supply.py`. **S103's 0.98 / 44%-zero is keyed on what the "
             "OPENER NAMED.** The user's S108 decision puts the imagery on the town rung's CLUES "
             "instead, and the key moves with it.\n")

    w.append("\n## A. What a town clue is actually fed\n")
    w.append(f"{n} games, {total_items} fed items.\n")
    w.append("| kind | items | share |")
    w.append("|---|---|---|")
    for k, v in kinds.most_common():
        w.append(f"| {k} | {v} | {100 * v // total_items}% |")
    w.append("\n**A quarter of the supply is menu listings carrying a `wikidata` id** — a source the "
             "pin-only measurement could not see at all. Just under half the fed items have no "
             "identity of any kind, and those can never carry an image whatever Wikidata says.\n")

    w.append("\n## B. How many of those carry a P18 image\n")
    w.append(f"{len(has)}/{len(all_qids)} = {100 * len(has) // max(len(all_qids), 1)}% of the "
             "distinct QIDs fed to a town clue have a P18 image — matching S103's 92% on the pin "
             "set, so the hit rate is a property of Wikidata, not of the keying.\n")
    w.append("| servable images in the game | games | share |")
    w.append("|---|---|---|")
    for k in sorted(dist):
        w.append(f"| {k} | {dist[k]} | {100 * dist[k] // n}% |")

    w.append("\n## The comparison, which is the point\n")
    w.append("| keyed on | mean | median | zero |")
    w.append("|---|---|---|---|")
    w.append("| what the OPENER NAMED (S103) | 0.98 | 1 | **44%** |")
    w.append(f"| **what the TOWN CLUE was fed (S108)** | **{sum(counts) / n:.2f}** | "
             f"**{sorted(counts)[n // 2]}** | **{100 * zero // n}%** |")
    w.append("\n⇒ **`image-channel.md`'s decision 1 flips back.** At mean 2.45 across 79% of games "
             "the 2–3 cap is a live budget again, and the no-image path is an edge case rather than "
             "the main road. The reason is structural rather than a better draw: the town clue is "
             "dealt from the complement of what the opener named, and from listings as well as pins, "
             "so S103's figure subtracted twice.\n")

    (out / "read.md").write_text("\n".join(w) + "\n")
    print("\n".join(w))
    print(f"\nwrote {out / 'read.md'}", file=sys.stderr)


if __name__ == "__main__":
    main()
