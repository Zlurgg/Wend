#!/usr/bin/env python3
"""Session 37 — build a current-pipeline clue fixture from an E2B appetite×form opener batch.

The clue runner (MultiCandidateClueCellRunner) consumes an OpenerFixtureSet — opener text +
menu + picked_items per cell — and surfaces clues from the reserve (menu − picked). This
converter produces a CURRENT-pipeline fixture: S16/S28 Wikivoyage menus + S29 appetite×form
openers, on the ship model (E2B), ONE opener per anchor (keeps the matrix at S13.2-Probe-6
scale).

S37 enrichment: also fetch the article's "Get around" and "Talk" sections (which the menu
pipeline drops) as GROUNDING for the transit + linguist lenses — the same constrained-RAG move
that makes the named-feature lenses work. The model names the distinctive transport / language
FROM real text instead of confabulating.

Usage:
    python3 tools/build_clue_fixture.py \
        docs/test-results/session-31-opener-appetiteform-20260628-0807.json \
        androidApp/src/main/assets/session-37-clue-fixture.json
"""
from __future__ import annotations

import json
import re
import sys
import time
import urllib.parse
import urllib.request

API = "https://en.wikivoyage.org/w/api.php?"
UA = {"User-Agent": "Wend/0.1 (on-device-ai research)"}
GET_AROUND_CAP = 800   # distinctive mode is in the intro / first subsection


def _api(params):
    u = API + urllib.parse.urlencode({**params, "format": "json", "formatversion": "2"})
    for attempt in range(5):
        try:
            time.sleep(1.5)  # be polite — Wikivoyage rate-limits bursts (429)
            return json.load(urllib.request.urlopen(urllib.request.Request(u, headers=UA), timeout=25))
        except urllib.error.HTTPError as e:
            if e.code == 429 and attempt < 4:
                time.sleep(10 * (attempt + 1))
                continue
            raise


def resolve_title(label: str) -> str | None:
    # Compound anchors ("Cornwall / St Ives") → search the most-specific segment last.
    terms = [label] + [s.strip() for s in reversed(label.split("/"))]
    for term in terms:
        hits = _api({"action": "query", "list": "search", "srsearch": term, "srlimit": 1})
        results = hits.get("query", {}).get("search", [])
        if results:
            return results[0]["title"]
    return None


def clean(s: str) -> str:
    s = re.sub(r"\{\{[^}]*\}\}", " ", s)
    s = re.sub(r"\[\[([^\]|]*\|)?([^\]]*)\]\]", r"\2", s)
    s = re.sub(r"\[https?://\S+\s+([^\]]*)\]", r"\1", s)
    s = re.sub(r"<[^>]+>", "", s)
    s = re.sub(r"'''?", "", s)
    return re.sub(r"\s+", " ", s).strip()


def section(wt: str, name: str, cap: int) -> str | None:
    m = re.search(rf"(?m)^==\s*{re.escape(name)}\s*==\s*$", wt)
    if not m:
        return None
    rest = wt[m.end():]
    nxt = re.search(r"(?m)^==[^=]", rest)  # next LEVEL-2 section (keeps === subsections)
    txt = clean(rest[:nxt.start() if nxt else len(rest)])
    return txt[:cap] or None


# Session 46 (itinerary spike) — data-fire LINGUIST in harness fixtures too, matching the game path
# (WikivoyagePrimaryFetcher.fetchPlaceContext). LINGUIST changed from a recall gate to a grounding
# lens, so a fixture without `language` now SKIPS LINGUIST — re-run this builder to restore it.
def _wd(params):
    u = "https://www.wikidata.org/w/api.php?" + urllib.parse.urlencode({**params, "format": "json"})
    for attempt in range(5):
        try:
            time.sleep(1.0)
            return json.load(urllib.request.urlopen(urllib.request.Request(u, headers=UA), timeout=25))
        except urllib.error.HTTPError as e:
            if e.code == 429 and attempt < 4:
                time.sleep(10 * (attempt + 1))
                continue
            raise


def _wd_first_claim(qid: str, prop: str) -> str | None:
    d = _wd({"action": "wbgetentities", "ids": qid, "props": "claims"})
    claims = d.get("entities", {}).get(qid, {}).get("claims", {}).get(prop, [])

    def ok(s):  # skip sub-national (P1001/P518, e.g. Hawaiian on USA) + historical (P582) statements
        q = s.get("qualifiers", {})
        return s.get("rank") != "deprecated" and not ({"P1001", "P518", "P582"} & set(q))

    ranked = sorted(
        [s for s in claims if ok(s)],
        key=lambda s: 0 if s.get("rank") == "preferred" else 1,
    )
    for s in ranked:
        v = s.get("mainsnak", {}).get("datavalue", {}).get("value", {})
        if isinstance(v, dict) and v.get("id"):
            return v["id"]
    return None


def _wd_label(qid: str) -> str | None:
    d = _wd({"action": "wbgetentities", "ids": qid, "props": "labels", "languages": "en"})
    return d.get("entities", {}).get(qid, {}).get("labels", {}).get("en", {}).get("value")


def wikidata_language(title: str) -> str | None:
    """Article → wikibase_item → P17 (country) → P37 (official language) → English label.
    Returns None for English / unknown, matching the game path's non-English data-fire for LINGUIST."""
    pp = _api({"action": "query", "prop": "pageprops", "ppprop": "wikibase_item",
               "redirects": 1, "titles": title})
    pages = pp.get("query", {}).get("pages", [])
    qid = pages[0].get("pageprops", {}).get("wikibase_item") if pages else None
    if not qid:
        return None
    country_q = _wd_first_claim(qid, "P17")
    lang_q = _wd_first_claim(country_q, "P37") if country_q else None
    label = _wd_label(lang_q) if lang_q else None
    return label if label and label.lower() != "english" else None


def main(src_path: str, out_path: str) -> None:
    batch = json.load(open(src_path))
    model = batch["model"]["name"]
    assert "E2B" in model, f"refusing non-E2B source ({model}) — clue baseline must run the ship model"

    openers = []
    seen = set()
    for c in batch["cells"]:
        if c.get("error"):
            continue
        anchor = c["anchor_label"]
        if anchor in seen:
            continue
        wa = c["writer_attempts"][c["picked_attempt_index"]]
        if wa.get("error") or not wa.get("response_text"):
            continue
        seen.add(anchor)
        title = resolve_title(anchor)
        get_around = None
        language = None
        if title:
            wt = _api({"action": "parse", "page": title, "prop": "wikitext"})["parse"]["wikitext"]
            get_around = section(wt, "Get around", GET_AROUND_CAP)
            language = wikidata_language(title)
        picked = c.get("picked_items", [])
        menu = c["menu"]
        openers.append({
            "opener_cell_id": f"{''.join(w.capitalize() for w in re.findall(r'[A-Za-z]+', anchor)[:2])}-j{c['jitter_index'] + 1}",
            "anchor_label": anchor,
            "jitter_index": c["jitter_index"],
            "jittered_coord": c["jittered_coord"],
            "menu": menu,
            "opener_text": wa["response_text"].strip(),
            "identified_clues": [],
            "picked_items": picked,
            "get_around": get_around,
            "language": language,
        })
        ga = "✓" if get_around else "—"
        lg = language or "—"
        print(f"  {anchor:22s} → {title!r:28s} reserve={len(menu) - len(picked):2d}  get_around={ga}  language={lg}")

    fixture = {
        "captured_at": batch["timestamp_iso"],
        "source_batch_id": batch["batch_id"],
        "source_prompt_strategy": batch.get("prompt_strategy_writer", "appetite-form"),
        "openers": openers,
    }
    json.dump(fixture, open(out_path, "w"), indent=2, ensure_ascii=False)
    print(f"\nWrote {len(openers)} openers ({model}) -> {out_path}")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
