#!/usr/bin/env python3
"""S181 — draw random pins on land (`agentic-day-probe` §1e/§1f, `session-181-kickoff` step 1). Drawn, never picked.

    python3 -I tools/draw_land_pins.py --n 4 --land <ne_50m_land.geojson> --out <points.json> [--seed N]

**The pipeline, and every rejection is counted, never hidden:**
1. A point uniform on the sphere (lat = asin(2u-1), lng uniform), from a seed that is printed and stored.
2. **Offline land mask first** (Natural Earth 1:50m land, ray-cast in pure Python, no request): water is rejected and counted.
   ~71% of draws are water, so geocoding every draw would roughly triple the Nominatim calls (plan §1f). The mask is coarse at
   coasts (a coastal pin can fall either side) and counts inland lakes and Antarctica as land; step 3 catches what has no place.
3. **The game's own answer geocode** (`GameSession.lookupAnswerPoint` mirrored: Nominatim reverse zoom 5, re-asked at zoom 8 when it
   resolves nothing; resolved = a label or a country code, as `GeoLookup.isResolved`). Unresolved is rejected and counted.
4. **The population band, by a rule fixed BEFORE the draw (S181):** one more reverse at **zoom 18**, and the address's settlement key:
   `city` ⇒ **city** · `town` ⇒ **town** · `village` / `hamlet` / `isolated_dwelling` / `farm` ⇒ **rural** · none of those (or no
   address at zoom 18) ⇒ **remote**. Known weakness, recorded rather than fixed: Nominatim's `city` can be a municipality far larger
   than its built-up area. The raw zoom-18 address is stored so the band can be re-read.

Every Nominatim call waits 1.1 s first (its 1 request a second policy, S115) with the identifying User-Agent.
"""
import argparse
import json
import math
import os
import random
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

UA = "Wend/0.1 (on-device AI research bench; zlurgg.marq@gmail.com) python"
COURTESY_S = 1.1
RURAL_KEYS = ("village", "hamlet", "isolated_dwelling", "farm")


def load_land(path):
    """Each polygon as (bbox, [rings]); a ring is a list of (lng, lat). Holes are rings too: even-odd counts them out."""
    polys = []
    for f in json.load(open(path))["features"]:
        g = f["geometry"]
        for poly in ([g["coordinates"]] if g["type"] == "Polygon" else g["coordinates"]):
            xs = [p[0] for p in poly[0]]
            ys = [p[1] for p in poly[0]]
            polys.append(((min(xs), min(ys), max(xs), max(ys)), poly))
    return polys


def in_ring(x, y, ring):
    inside = False
    j = len(ring) - 1
    for i in range(len(ring)):
        xi, yi = ring[i][0], ring[i][1]
        xj, yj = ring[j][0], ring[j][1]
        if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi:
            inside = not inside
        j = i
    return inside


def on_land(lat, lng, polys):
    for (x0, y0, x1, y1), rings in polys:
        if x0 <= lng <= x1 and y0 <= lat <= y1:
            if sum(in_ring(lng, lat, r) for r in rings) % 2 == 1:
                return True
    return False


def reverse(lat, lng, zoom):
    q = urllib.parse.urlencode({"format": "jsonv2", "lat": lat, "lon": lng, "zoom": zoom, "accept-language": "en"})
    req = urllib.request.Request(f"https://nominatim.openstreetmap.org/reverse?{q}", headers={"User-Agent": UA})
    # S187 — a read TIMEOUT is retried (twice, 10 s apart): two draws in a row died on one and lost the partial. An HTTP error
    # (a 429 above all) still raises: it is the harness's footprint, never something to retry through (S115).
    for attempt in range(3):
        time.sleep(COURTESY_S if attempt == 0 else 10)
        try:
            return json.load(urllib.request.urlopen(req, timeout=15))
        except (TimeoutError, OSError) as e:
            if isinstance(e, urllib.error.HTTPError) or attempt == 2:
                raise
            print(f"  timeout at {lat}, {lng} zoom {zoom}; retrying", file=sys.stderr)


def resolved(resp):
    """`ReverseGeocoder.lookup` + `isResolved`: a region/country label or a country code."""
    a = resp.get("address")
    if not a:
        return None
    country = (a.get("country") or "").strip() or None
    region = (a.get("state") or a.get("region") or a.get("county") or "").strip() or None
    label = f"{region}, {country}" if country and region and region.lower() != country.lower() else country
    cc = (a.get("country_code") or "").strip().lower() or None
    return {"label": label, "country_code": cc} if (label or cc) else None


def band(addr):
    if not addr:
        return "remote"
    if addr.get("city"):
        return "city"
    if addr.get("town"):
        return "town"
    if any(addr.get(k) for k in RURAL_KEYS):
        return "rural"
    return "remote"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--n", type=int, required=True)
    ap.add_argument("--land", required=True)
    ap.add_argument("--out", required=True)
    ap.add_argument("--seed", type=int, default=None)
    args = ap.parse_args()
    if os.path.exists(args.out):
        sys.exit(f"refused: {args.out} exists")
    seed = args.seed if args.seed is not None else int.from_bytes(os.urandom(4), "big")
    rng = random.Random(seed)
    polys = load_land(args.land)
    counts = {"drawn": 0, "water": 0, "unresolved": 0, "kept": 0}
    pins, rejected = [], []
    while len(pins) < args.n:
        lat = math.degrees(math.asin(2 * rng.random() - 1))
        lng = rng.random() * 360 - 180
        lat, lng = round(lat, 5), round(lng, 5)
        counts["drawn"] += 1
        if not on_land(lat, lng, polys):
            counts["water"] += 1
            continue
        geo = resolved(reverse(lat, lng, 5)) or resolved(reverse(lat, lng, 8))
        if not geo:
            counts["unresolved"] += 1
            rejected.append({"lat": lat, "lng": lng, "why": "unresolved"})
            print(f"  unresolved: {lat}, {lng}", file=sys.stderr)
            continue
        fine = reverse(lat, lng, 18)
        addr = fine.get("address")
        b = band(addr)
        counts["kept"] += 1
        pins.append({"label": f"pin{len(pins) + 1} ({geo['label']})", "lat": lat, "lng": lng, "kind": "land", "band": b,
                     "geo": geo, "address_z18": addr, "display_z18": fine.get("display_name")})
        print(f"  kept: {lat}, {lng} — {geo['label']} — {b}", file=sys.stderr)
    json.dump(pins, open(args.out, "w"), indent=1, ensure_ascii=False)
    side = os.path.splitext(args.out)[0] + ".draw.json"
    json.dump({"seed": seed, "counts": counts, "rejected": rejected, "rule": "S181 band rule (docstring)"},
              open(side, "w"), indent=1)
    print(f"seed {seed} · {counts}")


if __name__ == "__main__":
    main()
