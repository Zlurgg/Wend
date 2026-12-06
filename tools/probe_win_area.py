#!/usr/bin/env python3
"""S142 — plan §3f: count, before building anything. READ-ONLY; prints a table and decides nothing.

    tools/probe_win_area.py [records-root ...]     (default docs/test-results)

The win is the answer's disc, `bullseyeRadiusKm(country_area_km2)` round the article's `{{geo}}` point
(plus landmark discs, ignored here). Two ways that disc can miss a player who read the place right:

- **`City/District`:** §3e names the CITY, so a player pins the city's centre. How far is the parent
  article's point from the district's, against the bullseye? (`over` = the city centre is outside the disc.)
- **Big places:** Wikidata area (P2046, via the Wikivoyage sitelink) against the disc's area, for every
  anchor without a `/`. A park the size of Kakadu against a ~2,000 km² disc is the case §3f names; a
  sprawling city shows up here too, and its P31 is printed so the reader can tell which is which.

**What it is wrong about:** a place's area says nothing about where its article's point sits inside it, so
`area/disc` is an upper bound on the problem, not a count of misses. Wikivoyage coordinates are what the
bench used (`jitterRadiusKm = 0`), read through GeoData's `prop=coordinates`; a title with none is listed.
Polite (S115): batched 50 titles a call, 1.1 s between calls, the project User-Agent.
"""
import glob
import json
import math
import os
import sys
import urllib.parse

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import export_web_game as ex  # noqa: E402  (get, haversine_km, UA: one politeness policy)

WIKIVOYAGE_API = "https://en.wikivoyage.org/w/api.php"
WIKIDATA_API = "https://www.wikidata.org/w/api.php"
HOT_FRACTION, BULLSEYE_FLOOR_KM, BULLSEYE_MAX_KM = 0.05, 5.0, 25.0  # mirrors GuessScoring.kt
# P2046's units, to km².
UNIT_KM2 = {"Q712226": 1.0, "Q25343": 1e-6, "Q35852": 0.01, "Q81292": 0.00404686, "Q232291": 2.58999}


def bullseye_km(area_km2):
    if not area_km2 or area_km2 <= 0:
        return BULLSEYE_MAX_KM
    return min(max(HOT_FRACTION * math.sqrt(area_km2), BULLSEYE_FLOOR_KM), BULLSEYE_MAX_KM)


def anchors(roots):
    """label → (country_area_km2, coordinate, upper rung names): the TOWN rung's name, or `anchor_label` on a
    record from before the ladder. A missing area is filled from another record with the same COUNTRY rung;
    one still missing (no record names its country) gets the widest disc and is flagged `*`, which
    understates its ratio — so `*` rows are counted apart from the headline."""
    out, by_country = {}, {}
    for root in roots:
        for f in glob.glob(os.path.join(root, "**", "game-*.json"), recursive=True):
            try:
                with open(f) as fh:
                    r = json.load(fh)
            except (OSError, ValueError):
                continue
            ladder = r.get("ladder") or []
            town = next((l["name"] for l in ladder if l.get("kind") == "TOWN"), r.get("anchor_label"))
            country = next((l["name"] for l in ladder if l.get("kind") == "COUNTRY"), None)
            area, coord = r.get("country_area_km2"), r.get("jittered_coord")
            if country and area:
                by_country[country] = area
            if not town or not coord:
                continue
            upper = tuple(l["name"] for l in ladder if l.get("kind") != "TOWN")
            prev = out.get(town)
            if prev is None or (prev[0] is None and area) or (not prev[2] and upper):
                out[town] = (area or (prev and prev[0]), (coord["lat"], coord["lng"]), upper or (prev and prev[2]) or ())
    # A label seen only on pre-ladder records has no COUNTRY rung; take the area from a sibling label that has.
    parent_area = {}
    for t, (area, _, upper) in out.items():
        if area and "/" in t:
            parent_area[t.split("/")[0]] = area
    return {t: (area or (upper and by_country.get(upper[0])) or parent_area.get(t.split("/")[0]), c, upper)
            for t, (area, c, upper) in out.items()}


def chunks(xs, n=50):
    for i in range(0, len(xs), n):
        yield xs[i:i + n]


def wikivoyage_coords(titles):
    """title → (lat, lng) of the article's primary coordinate, following redirects."""
    out = {}
    for batch in chunks(sorted(titles)):
        q = urllib.parse.urlencode({"action": "query", "format": "json", "formatversion": 2, "redirects": 1,
                                    "prop": "coordinates", "colimit": "max", "titles": "|".join(batch)})
        res = ex.get(f"{WIKIVOYAGE_API}?{q}")["query"]
        back = {}
        for m in res.get("normalized", []) + res.get("redirects", []):
            back[m["to"]] = back.get(m["from"], m["from"])
        for p in res.get("pages", []):
            c = next((c for c in p.get("coordinates", []) if c.get("primary")), None)
            if c:
                out[back.get(p["title"], p["title"])] = (c["lat"], c["lon"])
    return out


def wikidata_areas(titles):
    """Wikivoyage title → (area km², [P31 QIDs]) through the item's enwikivoyage sitelink."""
    out = {}
    for batch in chunks(sorted(titles)):
        q = urllib.parse.urlencode({"action": "wbgetentities", "format": "json", "sites": "enwikivoyage",
                                    "titles": "|".join(batch), "props": "claims|sitelinks"})
        for ent in ex.get(f"{WIKIDATA_API}?{q}").get("entities", {}).values():
            title = ent.get("sitelinks", {}).get("enwikivoyage", {}).get("title")
            if not title:
                continue
            claims = ent.get("claims", {})
            area = None
            for c in claims.get("P2046", []):
                v = c.get("mainsnak", {}).get("datavalue", {}).get("value")
                unit = (v or {}).get("unit", "").rsplit("/", 1)[-1]
                if v and unit in UNIT_KM2:
                    area = max(area or 0.0, float(v["amount"]) * UNIT_KM2[unit])
            p31 = [c["mainsnak"]["datavalue"]["value"]["id"] for c in claims.get("P31", [])
                   if c.get("mainsnak", {}).get("datavalue")]
            out[title] = (area, p31)
    return out


def labels(qids):
    out = {}
    for batch in chunks(sorted(qids)):
        q = urllib.parse.urlencode({"action": "wbgetentities", "format": "json", "ids": "|".join(batch),
                                    "props": "labels", "languages": "en"})
        for qid, ent in ex.get(f"{WIKIDATA_API}?{q}").get("entities", {}).items():
            out[qid] = ent.get("labels", {}).get("en", {}).get("value", qid)
    return out


def main():
    roots = sys.argv[1:] or ["docs/test-results"]
    found = anchors(roots)
    # §3e's set: the labels whose display name IS the parent city. One that keeps its district
    # (`East Coast, Singapore`) tells the player the district, so the city centre is not what they pin.
    districts = {t: v for t, v in found.items() if "/" in t and ex.display_name(t, v[2]) == ex.display_name(t.split("/")[0])}
    plain = {t: v for t, v in found.items() if "/" not in t}
    print(f"anchors: {len(found)} · City/District: {len(districts)} · no '/': {len(plain)}"
          f" · no country area even after filling (25 km disc assumed, *): {sum(1 for a, _, _ in found.values() if a is None)}")

    # ── City/District ──────────────────────────────────────────────────────────────────────────────
    parents = {t.split("/")[0] for t in districts}
    coords = wikivoyage_coords(parents | set(districts))
    rows, missing = [], []
    for t, (area, rec, _) in sorted(districts.items()):
        parent = t.split("/")[0]
        pc, dc = coords.get(parent), coords.get(t) or rec
        if not pc:
            missing.append(parent)
            continue
        km = ex.haversine_km(pc[0], pc[1], dc[0], dc[1])
        rows.append((km / bullseye_km(area), km, bullseye_km(area), t + ("" if area else " *")))
    rows.sort(reverse=True)
    over = [r for r in rows if r[0] > 1 and not r[3].endswith("*")]
    starred = [r for r in rows if r[0] > 1 and r[3].endswith("*")]
    print(f"\n== City/District (display name = the city): the city's point against the district's, {len(rows)} measured")
    print(f"   city centre OUTSIDE the bullseye: {len(over)} of {len(rows)} (+{len(starred)} with an assumed disc)"
          f" · inside: {len(rows) - len(over)} · no parent coordinate: {sorted(set(missing))}")
    print(f"   {'label':45s} {'km':>7s} {'disc km':>8s} {'×disc':>6s}")
    for ratio, km, disc, t in rows[:40]:
        print(f"   {t:45s} {km:7.1f} {disc:8.1f} {ratio:6.2f}")
    if len(rows) > 40:
        print(f"   … {len(rows) - 40} more, all ≤ {rows[40][0]:.2f}× the disc")

    # ── Big places ─────────────────────────────────────────────────────────────────────────────────
    areas = wikidata_areas(list(plain))
    names = labels({q for _, p31 in areas.values() for q in p31[:2]})
    big, no_area = [], 0
    for t, (carea, _, _) in plain.items():
        a, p31 = areas.get(t, (None, []))
        if a is None:
            no_area += 1
            continue
        disc_km2 = math.pi * bullseye_km(carea) ** 2
        big.append((a / disc_km2, a, disc_km2, t + ("" if carea else " *"),
                    ", ".join(names.get(q, q) for q in p31[:2])))
    big.sort(reverse=True)
    n_over = sum(1 for b in big if b[0] > 1)
    print(f"\n== Big places: Wikidata area against the disc, {len(big)} with an area ({no_area} without:"
          " no P2046, or the record's title is now a redirect, which the sitelink lookup does not follow)")
    print(f"   area > disc: {n_over} · > 3× disc: {sum(1 for b in big if b[0] > 3)}"
          f" · > 10× disc: {sum(1 for b in big if b[0] > 10)}")
    print(f"   {'label':38s} {'area km²':>10s} {'disc km²':>9s} {'×disc':>7s}  P31")
    for ratio, a, disc, t, kind in big:
        if ratio <= 1:
            break
        print(f"   {t:38s} {a:10.0f} {disc:9.0f} {ratio:7.1f}  {kind}")


if __name__ == "__main__":
    main()
