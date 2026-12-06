#!/usr/bin/env python3
"""S141 — the polygon test's fixtures, built from what the exporter ACTUALLY ships (plan §3c, site plan §6.3).

    <venv with shapely>/bin/python tools/make_polygon_fixtures.py [--cache DIR]

Each boundary is fetched the way `export_web_game.py::polygon_for` fetches it (the same reverse call, the
same zoom) and run through the exporter's own `simplify_geojson` at its `POLYGON_TOLERANCE_DEG`, so the Kotlin test reads the polygon the
page will be handed, coarsened coast and collapsed islands included, not an idealised one.

**The expected answers come from `shapely`, not from the Kotlin being tested** (S103: a fix and its
instrument written in one sitting means nothing independent read the instrument). The pins are chosen
here, before any answer is computed, and the script prints every answer so a surprise is read rather
than baked in. Raw Nominatim responses are cached, so a re-run makes no requests.

shapely is planar, so the script refuses a ring that jumps the antimeridian: it would compute the wrong
answer for it, silently. Nominatim splits such units at ±180 into separate parts, which is checked here.
"""
import argparse
import json
import os
import sys
import urllib.parse

from shapely.geometry import Point, shape

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import export_web_game as ex  # noqa: E402

OUT = "game-rules/src/commonTest/kotlin/uk/co/zlurgg/game/PolygonFixtures.kt"

# name, kind, the reverse point, then the pins as (label, lat, lng). Chosen before any answer was computed.
BOUNDARIES = [
    ("PALAU", "COUNTRY", (7.50, 134.58), [
        ("Koror", 7.34, 134.48),
        ("Babeldaob, interior", 7.50, 134.58),
        ("Angaur", 6.91, 134.14),
        ("Sonsorol", 5.33, 132.22),
        ("Babeldaob, ~5 km off the east coast", 7.50, 134.70),
        ("open sea west of Palau", 7.00, 133.00),
        ("Manila", 14.60, 121.00),
    ]),
    ("FIJI", "COUNTRY", (-17.80, 178.00), [
        ("Suva", -18.14, 178.44),
        ("Vanua Levu, west of 180", -16.55, 179.20),
        ("Lakeba, east of 180", -18.20, -178.80),
        ("Vanua Balavu, east of 180", -17.23, -178.95),
        ("open sea south of Kadavu", -19.50, 179.90),
        ("the seam, just west of 180", -16.80, 179.9999),
        ("the seam, just east of 180", -16.80, -179.9999),
        ("Nuku'alofa, Tonga", -21.14, -175.20),
        ("Port Vila, Vanuatu", -17.73, 168.32),
    ]),
    ("ALASKA", "REGION", (61.22, -149.90), [
        ("Anchorage", 61.22, -149.90),
        ("Juneau", 58.30, -134.42),
        ("Attu, west of 180", 52.90, 172.90),
        ("Adak, east of 180", 51.88, -176.65),
        ("Cook Inlet, off Anchorage", 61.10, -150.30),
        ("Petropavlovsk-Kamchatsky", 53.00, 158.65),
        ("Whitehorse, Yukon", 60.72, -135.06),
        ("Seattle", 47.60, -122.30),
    ]),
    ("SOUTH_AFRICA", "COUNTRY", (-26.20, 28.04), [
        ("Johannesburg", -26.20, 28.04),
        ("Cape Town", -33.92, 18.42),
        ("Maseru, Lesotho (a hole)", -29.31, 27.48),
        ("Lesotho highlands (a hole)", -29.50, 28.50),
        ("Gaborone, Botswana", -24.65, 25.91),
    ]),
]


def fetch(kind, lat, lng, cache):
    path = os.path.join(cache, f"{kind}_{lat}_{lng}.json")
    if os.path.exists(path):
        with open(path) as f:
            return json.load(f)
    q = urllib.parse.urlencode({
        "lat": lat, "lon": lng, "zoom": ex.ZOOM[kind], "format": "jsonv2",
        "polygon_geojson": 1, "addressdetails": 1, "accept-language": "en",
    })
    hit = ex.get(f"{ex.NOMINATIM}?{q}")
    os.makedirs(cache, exist_ok=True)
    with open(path, "w") as f:
        json.dump(hit, f)
    return hit


def edge_pins(geo, offset=0.001):
    """A pin either side of the shipped outer ring's longest edge, ~100 m off it: the precision fixture.

    The coast is the maritime boundary in OSM, so "just off the coast" is inside (S141); this is the
    pin just off the boundary the page actually tests, wherever it lies.
    """
    ring = max((p[0] for p in geo["coordinates"]), key=len)
    # Not the ±180 seam: across it the far side is the unit's other part, which planar shapely calls
    # outside (Fiji's longest edge is the seam, and −180.001 is 179.999, inside).
    edges = [(a, b) for a, b in zip(ring, ring[1:]) if not (abs(a[0]) == 180 and abs(b[0]) == 180)]
    a, b = max(edges, key=lambda e: (e[1][0] - e[0][0]) ** 2 + (e[1][1] - e[0][1]) ** 2)
    dx, dy = b[0] - a[0], b[1] - a[1]
    norm = (dx * dx + dy * dy) ** 0.5
    nx, ny = -dy / norm * offset, dx / norm * offset
    mx, my = (a[0] + b[0]) / 2, (a[1] + b[1]) / 2
    return [
        ("~100 m one side of the longest edge", round(my + ny, 6), round(mx + nx, 6)),
        ("~100 m the other side of it", round(my - ny, 6), round(mx - nx, 6)),
    ]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--cache", default=os.path.expanduser("~/.cache/wend-polygon-fixtures"))
    args = ap.parse_args()

    blocks, cases = [], []
    for name, kind, (lat, lng), pins in BOUNDARIES:
        hit = fetch(kind, lat, lng, args.cache)
        geo = hit.get("geojson")
        if not geo or geo.get("type") not in ("Polygon", "MultiPolygon"):
            sys.exit(f"{name}: no polygon ({hit.get('display_name')})")
        shipped = ex.simplify_geojson(geo, ex.POLYGON_TOLERANCE_DEG)
        if ex.jumps_antimeridian(shipped):
            sys.exit(f"{name}: a ring jumps the antimeridian, so shapely's answers would be wrong")
        text = json.dumps(shipped, separators=(",", ":"))
        parts = len(shipped["coordinates"])
        holes = sum(len(p) - 1 for p in shipped["coordinates"])
        print(f"\n{name} ({kind}, {hit.get('display_name')}): {len(text):,} bytes, {parts} parts, {holes} holes")
        area = shape(shipped)
        blocks.append(f'internal val {name} = """{text}"""')
        for label, plat, plng in pins + edge_pins(shipped):
            inside = area.covers(Point(plng, plat))
            print(f"  {'IN ' if inside else 'out'}  {label} ({plat}, {plng})")
            cases.append(f'    PolygonCase({name}, "{label}", {plat}, {plng}, inside = {"true" if inside else "false"}),')

    with open(OUT, "w") as f:
        f.write("package uk.co.zlurgg.game\n\n")
        f.write("// GENERATED by tools/make_polygon_fixtures.py — do not edit. The polygons are what the exporter\n")
        f.write("// ships (Nominatim at the bench's zoom, then `simplify_geojson` at the exporter's tolerance); `inside` is shapely's answer.\n\n")
        f.write("internal class PolygonCase(val geoJson: String, val label: String, val lat: Double, val lng: Double, val inside: Boolean)\n\n")
        f.write("\n\n".join(blocks) + "\n\n")
        f.write("internal val POLYGON_CASES = listOf(\n" + "\n".join(cases) + "\n)\n")
    print(f"\nwrote {OUT}")


if __name__ == "__main__":
    main()
