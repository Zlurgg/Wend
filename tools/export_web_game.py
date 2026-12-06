#!/usr/bin/env python3
"""S132 — the one-way door from the bench to the public web game: one game record → `games/NNN.json`.

    tools/export_web_game.py <record.json> --id N --out <public-repo-root> [--legacy-ok]

**An ALLOWLIST, not a filter.** Every field below is taken in by name and nothing else is copied, so a
field this script forgets goes MISSING from the page — which you notice — rather than leaking into it,
which you don't (plan §1). Prompts, menus, seeds, attempts, guesses, verdicts, device and model never
cross; the only things read from them are the coordinates and titles listed here.

**The record is the authority for everything Kotlin decides.** The mask (`masked_text`,
`masked_opener_text`) and the win discs (`named_landmarks`) are copied, never recomputed: the policy is
Kotlin and this reader is not (S123). A record from before S132 has neither on its unserved clues, and
is refused unless `--legacy-ok`, which is for the development fixture only and says what it dropped.

**What it fetches, at export and never at play:** the answer's own country/region boundary from
Nominatim (reverse at the answer, the bench's zooms, simplified to a fixed error bound), and each image from
Commons with its author and licence from `extmetadata`. Images are COPIED under hash names: a
`Special:FilePath/Matsue_Castle.jpg` URL names the answer to anyone who long-presses it (plan §6.4).

**Known differences from the app, said once here:** the opener is shown at its strictest mask
throughout (the app uncovers rung by rung; that only ever covers what the player was already told), and
a clue's win discs are matched on its own text rather than on the concatenated timeline, which differs
only for a name spanning two bubbles.
"""
import argparse
import hashlib
import json
import math
import os
import re
import sys
import time
import urllib.parse
import urllib.request

UA = "WendResearch/1.0 (https://github.com/Zlurgg/where-pip-went; zlurgg.marq@gmail.com)"
NOMINATIM = "https://nominatim.openstreetmap.org/reverse"
COMMONS_API = "https://commons.wikimedia.org/w/api.php"
# Mirrors of the Kotlin constants these are read against — GuessScoring.kt / ReverseGeocoder.kt.
EARTH_RADIUS_KM = 6371.0
LANDMARK_MAX_KM = 200.0
ZOOM = {"COUNTRY": 3, "REGION": 5}
# An ERROR bound, not a byte budget (S142): every raw vertex lies within this of the shipped edge, ~1.1 km
# north–south. Measured: pins 1 km inside a land border all read right; the old 20 KB budget coarsened the
# USA and France to 0.084° and misread pins 5–10 km in. Costs ≤ 69 KB (USA; 25 KB gzipped).
POLYGON_TOLERANCE_DEG = 0.01
IMAGE_WIDTH = 640
SCHEMA = 1


def haversine_km(a_lat, a_lng, b_lat, b_lng):
    p1, p2 = math.radians(a_lat), math.radians(b_lat)
    dp, dl = p2 - p1, math.radians(b_lng - a_lng)
    h = math.sin(dp / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(dl / 2) ** 2
    return EARTH_RADIUS_KM * 2 * math.atan2(math.sqrt(h), math.sqrt(1 - h))


_last_call = [0.0]


def get(url, binary=False):
    # One request a second across every host: Nominatim's policy, and courteous everywhere else.
    wait = 1.1 - (time.time() - _last_call[0])
    if wait > 0:
        time.sleep(wait)
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=60) as r:
        body = r.read()
    _last_call[0] = time.time()
    return body if binary else json.loads(body)


def die(msg):
    sys.exit(f"export: {msg}")


# ── the parts of a record the page needs ─────────────────────────────────────────────────────────

def landmarks_of(rows, answer):
    """Coordinates only, never names; inside the 200 km the bench scores with (`LANDMARK_MAX_KM`)."""
    out = []
    for lm in rows or []:
        if haversine_km(answer["lat"], answer["lng"], lm["lat"], lm["lng"]) <= LANDMARK_MAX_KM:
            out.append({"lat": round(lm["lat"], 5), "lng": round(lm["lng"], 5)})
    return out


def clues_for(rung_kind, rows, answer, mask_arm, legacy_ok, images, notes):
    """Served in served order, then the queue's leftovers in queue order — the app's per-rung FIFO."""
    mine = [r for r in rows if r["rung"] == rung_kind]
    served = sorted((r for r in mine if r["served"]), key=lambda r: r.get("clue_index") or 0)
    ordered = served + [r for r in mine if not r["served"]]
    clues = []
    for r in ordered:
        text = (r.get("text") or "").strip()
        image = r.get("image_file")
        if not text and not image:
            continue  # a drop: the pipeline wrote nothing, and a hosted game serves nothing
        clue = {}
        if text:
            shown = r.get("masked_text") if mask_arm else text
            if shown is None:
                if not legacy_ok:
                    die(f"{rung_kind} clue has text and no masked_text (served={r['served']}) — "
                        "a pre-S132 record; re-generate, or --legacy-ok for a fixture")
                notes.append(f"{rung_kind} clue shown UNMASKED (legacy record)")
                shown = text
            clue["text"] = shown
            lms = r.get("named_landmarks")
            if lms is None and not legacy_ok:
                die(f"{rung_kind} clue has no named_landmarks — a pre-S132 record")
            if lms:
                clue["landmarks"] = landmarks_of(lms, answer)
        if image:
            clue["image"] = images.add(image)
            clue["covered"] = bool(r.get("image_blur_url"))
            # S162 (user): the page introduces a flag before it is uncovered, so the player knows it may give the
            # rung away. The Wikidata property is the record's own statement of what the picture IS; copied, not inferred.
            kind = {"P41": "flag", "P94": "emblem"}.get(r.get("image_property"))
            if kind:
                clue["kind"] = kind
        clues.append(clue)
    return clues


def polygon_for(kind, answer, rung, notes):
    """The answer's own unit, matched against the rung the bench scored with, and proven to hold the answer:
    a dropped islet or a coarsened edge must not put the answer outside its own country (plan §3c)."""
    q = urllib.parse.urlencode({
        "lat": answer["lat"], "lon": answer["lng"], "zoom": ZOOM[kind], "format": "jsonv2",
        "polygon_geojson": 1, "addressdetails": 1, "accept-language": "en",
    })
    hit = get(f"{NOMINATIM}?{q}")
    addr = hit.get("address", {})
    if kind == "COUNTRY" and rung.get("match_key") and addr.get("country_code") != rung["match_key"]:
        die(f"COUNTRY polygon is {addr.get('country_code')}, the rung matched {rung['match_key']}")
    geo = hit.get("geojson")
    if not geo or geo.get("type") not in ("Polygon", "MultiPolygon"):
        die(f"{kind} lookup returned no polygon ({hit.get('display_name')})")
    shipped = simplify_geojson(geo, POLYGON_TOLERANCE_DEG)
    if jumps_antimeridian(shipped):
        die(f"a {kind} ring jumps the antimeridian ({hit.get('display_name')}); `contains` would misread it")
    if not contains(shipped, answer["lng"], answer["lat"]):
        die(f"the answer is outside its own simplified {kind} polygon ({hit.get('display_name')}) — held")
    raw_parts = len(geo["coordinates"]) if geo["type"] == "MultiPolygon" else 1
    size = len(json.dumps(shipped, separators=(",", ":")))
    notes.append(f"{kind} polygon: {hit.get('display_name')} · tolerance {POLYGON_TOLERANCE_DEG}° "
                 f"(≤{POLYGON_TOLERANCE_DEG * 111.2:.1f} km) · {len(shipped['coordinates'])}/{raw_parts} parts kept "
                 f"· {size / 1024:.1f} KB")
    return shipped


def contains(geo, lng, lat):
    """`Boundary.kt`'s rule: inside some part's outer ring and none of that part's holes, each ring read
    even–odd. Per part, not over every ring at once, so an invalid shape (overlapping parts, a hole poking
    out of its outer) gets the page's answer. `polygon_for` refuses a seam-jumping ring, so planar is enough."""
    def in_ring(ring):
        inside = False
        for (x1, y1), (x2, y2) in zip(ring, ring[1:] + ring[:1]):
            if (y1 > lat) != (y2 > lat) and lng < (x2 - x1) * (lat - y1) / (y2 - y1) + x1:
                inside = not inside
        return inside

    return any(in_ring(p[0]) and not any(in_ring(h) for h in p[1:]) for p in geo["coordinates"])


def jumps_antimeridian(geo):
    return any(abs(b[0] - a[0]) > 180 for poly in geo["coordinates"] for ring in poly for a, b in zip(ring, ring[1:]))


def simplify_geojson(geo, tol):
    def ring(pts):
        s = dp(pts, tol)
        return [[round(x, 4), round(y, 4)] for x, y in s] if len(s) >= 4 else None

    polys = geo["coordinates"] if geo["type"] == "MultiPolygon" else [geo["coordinates"]]
    kept = []
    for poly in polys:
        outer = ring(poly[0])
        if outer is None:
            continue
        kept.append([outer] + [h for h in (ring(r) for r in poly[1:]) if h])
    if not kept:
        # Every ring collapsed: keep the largest, unsimplified, rather than ship no unit at all.
        biggest = max(polys, key=lambda p: len(p[0]))
        kept = [[[[round(x, 4), round(y, 4)] for x, y in biggest[0]]]]
    return {"type": "MultiPolygon", "coordinates": kept}


def dp(pts, tol):
    if len(pts) < 3:
        return pts
    keep = [False] * len(pts)
    keep[0] = keep[-1] = True
    stack = [(0, len(pts) - 1)]
    while stack:
        a, b = stack.pop()
        ax, ay = pts[a]
        bx, by = pts[b]
        dx, dy = bx - ax, by - ay
        norm = math.hypot(dx, dy)
        best, idx = 0.0, None
        for i in range(a + 1, b):
            px, py = pts[i]
            d = abs(dy * px - dx * py + bx * ay - by * ax) / norm if norm else math.hypot(px - ax, py - ay)
            if d > best:
                best, idx = d, i
        if idx is not None and best > tol:
            keep[idx] = True
            stack += [(a, idx), (idx, b)]
    return [p for p, k in zip(pts, keep) if k]


class Images:
    """Copied in under a hash of the Commons file name; credits from extmetadata, never by hand."""

    def __init__(self, out_dir):
        self.dir = os.path.join(out_dir, "games", "img")
        self.meta = {}

    def add(self, commons_file):
        stem = hashlib.sha1(commons_file.encode()).hexdigest()[:16]
        # Commons renders an SVG flag to PNG at a width; a photo comes back in its own format.
        ext = ".png" if commons_file.lower().endswith((".svg", ".png")) else ".jpg"
        name = stem + ext
        if name in self.meta:
            return name
        os.makedirs(self.dir, exist_ok=True)
        path = os.path.join(self.dir, name)
        if not os.path.exists(path):
            url = ("https://commons.wikimedia.org/wiki/Special:FilePath/"
                   f"{urllib.parse.quote(commons_file)}?width={IMAGE_WIDTH}")
            with open(path, "wb") as f:
                f.write(get(url, binary=True))
        q = urllib.parse.urlencode({
            "action": "query", "format": "json", "prop": "imageinfo",
            "iiprop": "extmetadata|url", "titles": f"File:{commons_file}",
        })
        page = next(iter(get(f"{COMMONS_API}?{q}")["query"]["pages"].values()))
        info = (page.get("imageinfo") or [{}])[0]
        em = info.get("extmetadata", {})
        self.meta[name] = {
            "author": strip_html(em.get("Artist", {}).get("value", "")) or "unknown",
            "license": em.get("LicenseShortName", {}).get("value", "") or "unknown",
            "page": info.get("descriptionurl", ""),
        }
        return name


def display_name(wikivoyage_title, upper_names=()):
    """The answer is the place, not the district (user, S138; plan §3e). Display copy only: the record's
    `anchor_label` feeds the leak policy and `sources` keeps the raw title.

    `parent/child` (no spaces round the `/`) → `parent` (`London/Covent Garden` → `London`), unless the
    parent IS an upper rung's name, when the district is all there is to name: `child, parent`
    (`Singapore/East Coast` → `East Coast, Singapore`). Equality, not substring: `Mexico City` under
    `Mexico` is a city. Anything else as before: `Rome / Old Rome` → `Old Rome, Rome`, a trailing
    `(Ontario)` dropped."""
    def bare(t):
        return re.sub(r"\s*\([^)]*\)\s*$", "", t).strip()

    m = re.fullmatch(r"([^/\s][^/]*[^/\s]|[^/\s])/([^/\s][^/]*)", wikivoyage_title)
    if m:
        parent, child = bare(m.group(1)), bare(m.group(2))
        if parent not in {n for n in upper_names if n}:
            return parent
        return f"{child}, {parent}"
    parts = [bare(p) for p in wikivoyage_title.split("/")]
    return ", ".join(reversed([p for p in parts if p]))


def strip_html(s):
    return re.sub(r"\s+", " ", re.sub(r"<[^>]+>", "", s)).strip()


def sources_of(rec):
    """Every article something Pip wrote was fed from, CC BY-SA 4.0 (plan §6.4)."""
    def link(site, title):
        host = "en.wikivoyage.org" if site == "Wikivoyage" else "en.wikipedia.org"
        return {"title": title, "site": site, "license": "CC BY-SA 4.0",
                "url": f"https://{host}/wiki/{urllib.parse.quote(title.replace(' ', '_'))}"}

    out = [link("Wikivoyage", rec["anchor_label"])]
    for r in rec["clue_reveals"]:
        if r["rung"] in ("COUNTRY", "REGION") and (r.get("text") or "").strip():
            out += [link("Wikivoyage", t) for t in r.get("fed_items") or []]
    cell = rec["opener_cell"]
    fed = set()
    for r in rec["clue_reveals"]:
        fed.update(r.get("fed_items") or [])
    for p in cell.get("near_pins") or []:
        out.append(link("Wikipedia", p["title"]))  # every near-pin is in the opener's feed
    for p in cell.get("reserved_pins") or []:
        if p["label"] in fed or p["title"] in fed:
            out.append(link("Wikipedia", p["title"]))
    seen, uniq = set(), []
    for s in out:
        if s["url"] not in seen:
            seen.add(s["url"])
            uniq.append(s)
    return uniq


def export(rec, game_id, out_dir, legacy_ok):
    notes = []
    cell = rec.get("opener_cell") or die("no opener_cell — not a played game")
    mask_arm = bool(rec["arm_rails"].get("mask_answer_terms"))
    if cell.get("loop_trimmed_opener_text"):
        die("the loop trim fired; which copy the app shows over it is unconfirmed — decide before exporting")
    opener = cell.get("masked_opener_text") if mask_arm else None
    if opener is None:
        picked = cell["attempts"][cell["picked_attempt_index"]]
        opener = picked["text"]
        if mask_arm:
            die("mask arm with no masked_opener_text")
    if cell.get("named_landmarks") is None and not legacy_ok:
        die("no named_landmarks on the opener — a pre-S132 record")
    if cell.get("named_landmarks") is None:
        notes.append("opener landmarks MISSING (legacy record) — the win area is the answer disc only")

    rungs = {r["kind"]: r for r in rec["ladder"]}
    upper = [r["name"] for r in rec["ladder"] if r["kind"] != "TOWN"]
    answer = {
        "name": display_name(rungs["TOWN"]["name"], upper),
        "region": rungs.get("REGION", {}).get("name"),
        "country": rungs.get("COUNTRY", {}).get("name"),
        "lat": rec["jittered_coord"]["lat"],
        "lng": rec["jittered_coord"]["lng"],
        "country_area_km2": rec.get("country_area_km2"),
    }
    images = Images(out_dir)
    ladder = []
    for r in rec["ladder"]:
        kind = r["kind"]
        # The TOWN rung's raw title would print the district the answer no longer names (§3e).
        step = {"kind": kind, "name": answer["name"] if kind == "TOWN" else r["name"]}
        if r.get("span_km") is not None:
            step["span_km"] = round(r["span_km"], 1)
        if r.get("frame"):
            step["frame"] = {k: r["frame"][k] for k in ("south", "north", "west", "east")}
        if kind in ZOOM:
            step["polygon"] = polygon_for(kind, answer, r, notes)
        step["clues"] = clues_for(kind, rec["clue_reveals"], answer, mask_arm, legacy_ok, images, notes)
        ladder.append(step)

    game = {
        "id": game_id,
        "schema": SCHEMA,
        "opener": opener,
        "landmarks": landmarks_of(cell.get("named_landmarks"), answer),
        "ladder": ladder,
        "answer": answer,
        "images": images.meta,
        "sources": sources_of(rec),
    }
    path = os.path.join(out_dir, "games", f"{game_id:03d}.json")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(game, f, ensure_ascii=False, separators=(",", ":"))
    return path, notes


def main():
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("record")
    ap.add_argument("--id", type=int, required=True)
    ap.add_argument("--out", required=True, help="the public repo root")
    ap.add_argument("--legacy-ok", action="store_true", help="development fixture only")
    a = ap.parse_args()
    with open(a.record) as f:
        rec = json.load(f)
    path, notes = export(rec, a.id, a.out, a.legacy_ok)
    size = os.path.getsize(path)
    print(f"{rec['anchor_label']} → {path} ({size / 1024:.1f} KB)")
    for n in notes:
        print(f"  note: {n}")


if __name__ == "__main__":
    main()
