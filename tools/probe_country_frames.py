#!/usr/bin/env python3
"""S96b — does ONE absolute clamp radius R separate legitimate country extent from bbox artefacts?

Replicates the app's own call: reverse-geocode a point in each country at COUNTRY_ZOOM (3), which
matches the country relation and returns its centroid + boundingbox. Same endpoint, same zoom, same
User-Agent, so the boxes are the ones the camera actually sees.

Prints, per country, how far each box edge sits from the centroid in km. A clamp at R keeps every
edge under R and pulls the rest in. The question the output answers: is there an R above every
legitimate edge and below every artefact edge?
"""
import json, math, sys, time, urllib.parse, urllib.request

UA = "Wend/0.1 (on-device AI research bench; zlurgg.marq@gmail.com) ktor/3.5.0"
NOMINATIM = "https://nominatim.openstreetmap.org/reverse"
SPARQL = "https://query.wikidata.org/sparql"
COUNTRY_ZOOM = 3
KM_PER_DEGREE = 111.0

# A point inside each country — it only selects which country relation Nominatim matches, so any
# inland point does. The four from today's games use their own recorded centroids.
POINTS = {
    "Norway": (61.15, 8.79), "Germany": (51.16, 10.45), "Australia": (-24.78, 134.76),
    "United States": (39.78, -100.45), "Ethiopia": (10.21, 38.65), "Chile": (-33.45, -70.67),
    "Palau": (7.34, 134.48), "Japan": (35.68, 139.69), "France": (48.86, 2.35),
    "China": (39.90, 116.40), "New Zealand": (-41.29, 174.78), "United Kingdom": (51.51, -0.13),
    "Canada": (45.42, -75.70), "Russia": (55.75, 37.62), "Indonesia": (-6.21, 106.85),
    "Denmark": (55.68, 12.57), "Netherlands": (52.37, 4.90), "Portugal": (38.72, -9.14),
    "Spain": (40.42, -3.70), "Ecuador": (-0.18, -78.47), "India": (28.61, 77.21),
    "Brazil": (-15.79, -47.88), "Italy": (41.90, 12.50), "South Africa": (-25.75, 28.19),
    "Luxembourg": (49.61, 6.13), "Hungary": (47.50, 19.04),
}


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": UA, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)


def geocode(lat, lng):
    q = urllib.parse.urlencode(
        {"lat": lat, "lon": lng, "zoom": COUNTRY_ZOOM, "format": "jsonv2", "addressdetails": 1}
    )
    return get(f"{NOMINATIM}?{q}")


def areas_km2(isos):
    """P2046 via the NORMALISED value, so the unit is always square metre regardless of how the
    statement was entered."""
    values = " ".join(f'"{i}"' for i in sorted(isos))
    query = f"""
    SELECT ?iso (MIN(?a) AS ?area) WHERE {{
      VALUES ?iso {{ {values} }}
      ?c wdt:P297 ?iso ; p:P2046/psn:P2046/wikibase:quantityAmount ?a .
    }} GROUP BY ?iso
    """
    url = f"{SPARQL}?{urllib.parse.urlencode({'query': query, 'format': 'json'})}"
    out = {}
    for b in get(url)["results"]["bindings"]:
        out[b["iso"]["value"]] = float(b["area"]["value"]) / 1e6
    return out


def edge_km(centre_lat, centre_lng, s, n, w, e):
    """How far each box edge sits from the centroid, in km. Longitude uses the centroid's own
    latitude, which is what the camera's degree->km conversion does."""
    cos_lat = max(math.cos(math.radians(centre_lat)), 0.01)
    return {
        "N": (n - centre_lat) * KM_PER_DEGREE,
        "S": (centre_lat - s) * KM_PER_DEGREE,
        "E": (e - centre_lng) * KM_PER_DEGREE * cos_lat,
        "W": (centre_lng - w) * KM_PER_DEGREE * cos_lat,
    }


def main():
    rows = []
    for name, (lat, lng) in POINTS.items():
        try:
            d = geocode(lat, lng)
        except Exception as exc:            # noqa: BLE001 — a probe; report and carry on
            print(f"  !! {name}: {exc}", file=sys.stderr)
            time.sleep(1.1)
            continue
        bb = d.get("boundingbox")
        iso = (d.get("address") or {}).get("country_code", "").upper()
        if not bb or len(bb) != 4:
            print(f"  !! {name}: no boundingbox", file=sys.stderr)
        else:
            s, n, w, e = (float(x) for x in bb)
            c_lat, c_lng = float(d["lat"]), float(d["lon"])
            rows.append({
                "name": name, "iso": iso, "matched": d.get("name") or d.get("display_name", "")[:30],
                "s": s, "n": n, "w": w, "e": e, "lat": c_lat, "lng": c_lng,
                "edges": edge_km(c_lat, c_lng, s, n, w, e),
            })
        time.sleep(1.1)                      # Nominatim's 1 req/sec policy

    area = areas_km2({r["iso"] for r in rows if r["iso"]})
    for r in rows:
        r["area"] = area.get(r["iso"])

    print(f"\n{len(rows)} countries, reverse-geocoded at zoom {COUNTRY_ZOOM}\n")
    print(f"{'country':16s} {'iso':4s} {'area km²':>11s} {'lon°':>7s} "
          f"{'N km':>7s} {'S km':>8s} {'E km':>8s} {'W km':>8s} {'max':>8s} {'wraps?':>7s}")
    print("─" * 96)
    for r in sorted(rows, key=lambda x: -max(x["edges"].values())):
        ed, mx = r["edges"], max(r["edges"].values())
        wraps = "WRAP" if (r["e"] - r["w"]) >= 300.0 else ""
        a = f"{r['area']:,.0f}" if r["area"] else "?"
        print(f"{r['name']:16s} {r['iso']:4s} {a:>11s} {r['e']-r['w']:7.1f} "
              f"{ed['N']:7,.0f} {ed['S']:8,.0f} {ed['E']:8,.0f} {ed['W']:8,.0f} {mx:8,.0f} {wraps:>7s}")

    print("\n\nWHAT A CLAMP AT R WOULD DO — edges over R get pulled in.\n")
    for R in (1500, 2000, 2500, 3000, 4000, 5000):
        clipped = [(r["name"], max(r["edges"].values())) for r in rows
                   if max(r["edges"].values()) > R]
        print(f"  R = {R:5,} km   clips {len(clipped):2d}: "
              + ", ".join(f"{n} ({m:,.0f})" for n, m in sorted(clipped, key=lambda x: -x[1])))

    print("\n\nUNTOUCHED BY ANY CLAMP (max edge under 1,500 km) — the well-behaved majority:")
    small = sorted((r["name"], max(r["edges"].values())) for r in rows
                   if max(r["edges"].values()) <= 1500)
    for n, m in small:
        print(f"  {n:20s} {m:7,.0f} km")

    with open("probe_frames.json", "w") as fh:
        json.dump(rows, fh, indent=2)
    print(f"\nwrote probe_frames.json ({len(rows)} rows)")


if __name__ == "__main__":
    main()
