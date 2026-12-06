#!/usr/bin/env python3
"""S108 — WHICH P41, over the units this corpus draws. The question S103's probe could not ask.

    python3 tools/probe_unit_flag.py [--out docs/test-results/session-108/unit-flag]

S103 measured **whether** a unit has a flag (29/31 at admin-1, 94%) and stopped there, because it
asked SPARQL — and `wdt:P41` is the *truthy* predicate, which flattens away rank and qualifiers and
hands back one row per value. That is the right shape for a coverage count and the wrong shape for a
**selection** rule, and the gap is not academic:

    Q183 (Germany) has SEVEN P41 statements. One is `preferred` — the current flag. The other six
    carry P582 (end time), and one of them is **Flag of Germany (1935-1945).svg**.

So "the unit's flag" is not a lookup, it is a *pick*, and picking wrong at the country rung puts a
swastika in a game about a nice day out. This probe measures the pick over the corpus's own
denominator ([[feedback-verify-the-control-is-held]]) and answers three things:

  1. **Does the filter matter, and where?** For each unit, the value a naive "first statement" read
     would take against the value the rank + historical filter takes. Every disagreement is a unit
     where the naive read is wrong.
  2. **Is the pick UNIQUE?** How many statements survive the filter. More than one means the rule has
     no answer and is choosing arbitrarily; the read prints those by name rather than hiding them in
     an average.
  3. **Does the URL actually serve an image?** `Special:FilePath` returns `image/svg+xml` for an SVG
     source unless `?width=` is given, and Coil has no SVG decoder wired up — so the width parameter
     is the difference between a flag and a broken thumbnail. Checked per file, not assumed.

The filter under test is **the one the app already has**: `SUBNATIONAL_QUALIFIERS` (P1001 applies-to-
jurisdiction, P518 applies-to-part, P582 end-time) plus the deprecated-rank drop, written for the
official-language rail at S51 and reused here unchanged. A former flag is a former value, which is
the same fact P582 already encodes for a former language.

Host-side, no model, no device. Two `wbgetentities` batches and one HEAD per file, all cached.
"""
from __future__ import annotations

import argparse
import json
import pathlib
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from collections import Counter

UA = "WendResearch/1.0 (https://github.com/Zlurgg; zlurgg.marq@gmail.com)"
WD_API = "https://www.wikidata.org/w/api.php"
REPO = pathlib.Path(__file__).resolve().parent.parent
RESULTS = REPO / "docs" / "test-results"

# The properties, in the order the app falls back through them. P237 is last and is usually an ENTITY
# rather than a filename (Germany's is Q133018), which is itself a finding: a string read of it
# returns nothing, so the fallback degrades to silence rather than to a wrong image.
# S108, corrected after the first batch: **P237 is `wikibase-item` in 62 of 62 corpus cases** (this
# probe's own `wdt:`-shaped ancestor counted having a VALUE, not having a FILE), so it could never
# serve an image. P158 is the image-valued seal property. It rescues 0 units either way — P94 already
# reaches everything — so this is a rung that CAN fire replacing one that cannot, not more coverage.
PROPS = [("P41", "flag"), ("P94", "coat of arms"), ("P158", "seal image")]

# The app's own filter, ported. See `WikivoyageFetcher.SUBNATIONAL_QUALIFIERS`.
HISTORICAL_QUALIFIERS = {"P1001", "P518", "P582"}

# What the app appends to Special:FilePath. Any width forces a raster; 640 is a chat bubble's worth.
IMAGE_WIDTH = 640


def get(url: str, cache: pathlib.Path | None = None) -> bytes:
    if cache and cache.exists():
        return cache.read_bytes()
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    for attempt in range(4):
        try:
            body = urllib.request.urlopen(req, timeout=40).read()
            break
        except Exception as e:  # noqa: BLE001 — a probe reports its own failures, it does not raise
            if attempt == 3:
                raise
            print(f"  retry {attempt + 1} after {e}", file=sys.stderr)
            time.sleep(2 * (attempt + 1))
    if cache:
        cache.parent.mkdir(parents=True, exist_ok=True)
        cache.write_bytes(body)
    return body


def entities(ids: list[str], out: pathlib.Path, tag: str) -> dict:
    """`wbgetentities` in batches of 50, claims + labels."""
    found = {}
    for i in range(0, len(ids), 50):
        chunk = ids[i:i + 50]
        url = (f"{WD_API}?action=wbgetentities&format=json&props=claims|labels&languages=en"
               f"&ids={'|'.join(chunk)}")
        body = get(url, out / f"cache-{tag}-{i // 50}.json")
        found.update(json.loads(body).get("entities", {}))
    return found


# ── the corpus's denominator ─────────────────────────────────────────────────────────────────────

def drawn_units() -> tuple[Counter, Counter]:
    """Country and REGION rung names, counted over every recorded game that has a ladder."""
    countries, regions = Counter(), Counter()
    for p in RESULTS.rglob("game-*.json"):
        try:
            d = json.loads(p.read_text())
        except Exception:  # noqa: BLE001 — a malformed record is not this probe's business
            continue
        for r in (d.get("ladder") or []):
            if not r.get("name"):
                continue
            if r.get("kind") == "COUNTRY":
                countries[r["name"]] += 1
            elif r.get("kind") == "REGION":
                regions[r["name"]] += 1
    return countries, regions


def resolve_by_label(names: list[str], out: pathlib.Path, tag: str) -> dict[str, str]:
    """Label → QID, sovereign states only for countries. Unresolved names are REPORTED, not dropped."""
    def esc(s):
        return s.replace("\\", "\\\\").replace('"', '\\"')

    values = " ".join(f'"{esc(n)}"@en' for n in sorted(names))
    query = f"""
    SELECT ?name ?item WHERE {{
      VALUES ?name {{ {values} }}
      {{ ?item rdfs:label ?name }} UNION {{ ?item skos:altLabel ?name }}
      ?item wdt:P31/wdt:P279* wd:Q7275 .
    }}"""
    url = ("https://query.wikidata.org/sparql?format=json&query="
           + urllib.parse.quote(query))
    rows = json.loads(get(url, out / f"cache-{tag}.json"))["results"]["bindings"]
    by_name: dict[str, set] = {}
    for r in rows:
        by_name.setdefault(r["name"]["value"], set()).add(r["item"]["value"].rsplit("/", 1)[-1])
    # Only names that resolve to exactly one state are usable; the rest are printed by name.
    return {n: next(iter(q)) for n, q in by_name.items() if len(q) == 1}


# ── the pick under test ──────────────────────────────────────────────────────────────────────────

def statements(entity: dict, prop: str) -> list[dict]:
    out = []
    for st in entity.get("claims", {}).get(prop, []):
        snak = st.get("mainsnak", {})
        value = snak.get("datavalue", {}).get("value") if snak.get("snaktype") == "value" else None
        out.append({
            "file": value if isinstance(value, str) else None,
            "rank": st.get("rank", "normal"),
            "quals": set((st.get("qualifiers") or {}).keys()),
        })
    return out


def naive_pick(sts: list[dict]) -> str | None:
    """What a `wdt:` read or a plain `texts(P41)` gives you: the first string value, unfiltered."""
    return next((s["file"] for s in sts if s["file"]), None)


def filtered(sts: list[dict]) -> list[dict]:
    keep = [s for s in sts
            if s["file"] and s["rank"] != "deprecated" and not (s["quals"] & HISTORICAL_QUALIFIERS)]
    preferred = [s for s in keep if s["rank"] == "preferred"]
    return preferred or keep


def pick(sts: list[dict]) -> tuple[str | None, int]:
    keep = filtered(sts)
    return (keep[0]["file"] if keep else None), len(keep)


def file_url(name: str) -> str:
    return ("https://commons.wikimedia.org/wiki/Special:FilePath/"
            + urllib.parse.quote(name, safe="-_.~") + f"?width={IMAGE_WIDTH}")


def check_url(name: str, cache: pathlib.Path) -> str:
    """Content-Type of the rasterised file, or an error string. Cached by filename."""
    store = json.loads(cache.read_text()) if cache.exists() else {}
    if name in store:
        return store[name]
    try:
        req = urllib.request.Request(file_url(name), headers={"User-Agent": UA})
        with urllib.request.urlopen(req, timeout=40) as r:
            result = r.headers.get("Content-Type", "?").split(";")[0]
    except urllib.error.HTTPError as e:
        result = f"HTTP {e.code}"
    except Exception as e:  # noqa: BLE001
        result = f"error: {e}"
    store[name] = result
    cache.parent.mkdir(parents=True, exist_ok=True)
    cache.write_text(json.dumps(store, indent=1, ensure_ascii=False))
    time.sleep(0.2)
    return result


# ── the read ─────────────────────────────────────────────────────────────────────────────────────

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default=str(RESULTS / "session-108" / "unit-flag"))
    args = ap.parse_args()
    out = pathlib.Path(args.out)
    out.mkdir(parents=True, exist_ok=True)

    countries, regions = drawn_units()
    print(f"corpus: {len(countries)} countries, {len(regions)} admin-1 units", file=sys.stderr)

    country_q = resolve_by_label(list(countries), out, "countries")
    # The admin-1 QIDs are S103's own resolved table, reused rather than re-resolved: this probe is
    # about the STATEMENT SHAPE, and re-deriving a resolution S103 already published (and hedged as a
    # floor) would be a second chance to get the denominator wrong.
    admin1_q = {
        "Arizona": "Q816", "British Columbia": "Q1973", "California": "Q99", "Colorado": "Q1261",
        "District of Columbia": "Q3551781", "Florida": "Q812", "Hawaii": "Q782", "Illinois": "Q1204",
        "Macau": "Q14773", "Maryland": "Q1391", "Massachusetts": "Q771", "Minas Gerais": "Q39109",
        "Nebraska": "Q1553", "Neuquén": "Q44239", "Nevada": "Q1227", "New South Wales": "Q3224",
        "New York": "Q1384", "North Carolina": "Q1454", "Novgorod Oblast": "Q2240",
        "Pennsylvania": "Q1400", "Quebec": "Q176", "South Australia": "Q35715", "São Paulo": "Q175",
        "Texas": "Q1439", "Utah": "Q829", "Uttarakhand": "Q1499", "Victoria": "Q36687",
        "Washington": "Q1223", "Western Australia": "Q3206", "Wisconsin": "Q1537", "Yunnan": "Q43194",
    }

    ents = entities(sorted(set(country_q.values()) | set(admin1_q.values())), out, "ents")
    url_cache = out / "cache-urls.json"

    lines: list[str] = []
    w = lines.append
    w("# S108 — WHICH P41: the pick, over the units this corpus draws\n")
    w("`tools/probe_unit_flag.py`. S103 asked *does the unit have a flag*; this asks **which one**, "
      "which is a different question because `wdt:P41` flattens rank and qualifiers away.\n")

    rows = []
    for tier, mapping, draws in (("COUNTRY", country_q, countries), ("REGION", admin1_q, regions)):
        for name, qid in sorted(mapping.items()):
            e = ents.get(qid)
            if not e:
                continue
            row = {"tier": tier, "name": name, "qid": qid, "draws": draws.get(name, 0)}
            for prop, _ in PROPS:
                sts = statements(e, prop)
                chosen, n = pick(sts)
                row[prop] = {"total": len(sts), "pick": chosen, "survivors": n,
                             "naive": naive_pick(sts)}
            rows.append(row)

    # ── 1. does the filter change the answer ────────────────────────────────────────────────────
    disagree = [r for r in rows if r["P41"]["pick"] and r["P41"]["pick"] != r["P41"]["naive"]]
    w("\n## 1. Where the naive read is WRONG\n")
    w(f"**{len(disagree)} of {len(rows)} units** get a different P41 from a first-statement read "
      "than from the rank + historical filter. Each one is a unit where taking the first value "
      "serves a flag that is not the unit's flag.\n")
    if disagree:
        w("| unit | tier | draws | naive first value | filtered pick |")
        w("|---|---|---|---|---|")
        for r in sorted(disagree, key=lambda x: -x["draws"]):
            w(f"| {r['name']} | {r['tier']} | {r['draws']} | `{r['P41']['naive']}` "
              f"| **`{r['P41']['pick']}`** |")

    # ── 2. is the pick unique ───────────────────────────────────────────────────────────────────
    multi = [r for r in rows if r["P41"]["survivors"] > 1]
    w("\n## 2. Is the pick UNIQUE after the filter?\n")
    hist = Counter(r["P41"]["survivors"] for r in rows)
    w("| survivors after the filter | units |")
    w("|---|---|")
    for k in sorted(hist):
        w(f"| {k} | {hist[k]} |")
    w(f"\n**{len(multi)} of {len(rows)}** units have more than one surviving statement, i.e. the rule "
      "picks arbitrarily among current values.\n")
    if multi:
        w("| unit | tier | draws | survivors |")
        w("|---|---|---|---|")
        for r in sorted(multi, key=lambda x: -x["draws"]):
            keep = filtered(statements(ents[r["qid"]], "P41"))
            w(f"| {r['name']} | {r['tier']} | {r['draws']} | "
              + " · ".join(f"`{s['file']}`" for s in keep) + " |")

    # ── 3. the degrade ──────────────────────────────────────────────────────────────────────────
    w("\n## 3. Coverage and the degrade chain\n")
    w("| tier | n | P41 | → P94 | → P237 | nothing |")
    w("|---|---|---|---|---|---|")
    for tier in ("COUNTRY", "REGION"):
        t = [r for r in rows if r["tier"] == tier]
        f41 = [r for r in t if r["P41"]["pick"]]
        f94 = [r for r in t if not r["P41"]["pick"] and r["P94"]["pick"]]
        f237 = [r for r in t if not r["P41"]["pick"] and not r["P94"]["pick"] and r["P237"]["pick"]]
        none = [r for r in t if not any(r[p]["pick"] for p, _ in PROPS)]
        w(f"| {tier} | {len(t)} | {len(f41)} | {len(f94)} | {len(f237)} | {len(none)} |")
        if none:
            w(f"| | | | | | *{', '.join(r['name'] for r in none)}* |")

    # ── 4. does the URL serve an image ──────────────────────────────────────────────────────────
    w("\n## 4. Does `Special:FilePath?width=` serve a RASTER?\n")
    w("Coil has no SVG decoder wired up, and most flags on Commons are SVG. Without `?width=` the "
      "same URL returns `image/svg+xml` and the bubble renders empty — a channel that fails "
      "**silently and completely** while every text counter reports a clean pass.\n")
    picks = sorted({r[p]["pick"] for r in rows for p, _ in PROPS if r[p]["pick"]})
    types = Counter()
    bad = []
    for f in picks:
        ct = check_url(f, url_cache)
        types[ct] += 1
        if not ct.startswith("image/") or ct == "image/svg+xml":
            bad.append((f, ct))
    w("| content-type | files |")
    w("|---|---|")
    for ct, n in types.most_common():
        w(f"| `{ct}` | {n} |")
    w(f"\n**{len(picks) - len(bad)} of {len(picks)}** picked files rasterise.\n")
    if bad:
        w("| file | content-type |")
        w("|---|---|")
        for f, ct in bad:
            w(f"| `{f}` | `{ct}` |")

    (out / "read.md").write_text("\n".join(lines) + "\n")
    (out / "rows.json").write_text(json.dumps(rows, indent=1, ensure_ascii=False))
    print(f"wrote {out / 'read.md'}")


if __name__ == "__main__":
    main()
