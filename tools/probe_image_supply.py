#!/usr/bin/env python3
"""S103 — the two SUPPLY questions the image channel forks on, measured before anything is designed.

    python3 tools/probe_image_supply.py [--out docs/test-results/session-103/image-supply]

[`image-channel`](../docs/plans/image-channel.md) has two channels in it, and each one's design
depends on a number nobody has counted:

  A. **The pin channel** (town-level imagery keyed to what the opener NAMED). Its whole cap design —
     *"show 2-3 of the 6-7 you have"* — rests on a measurement that counted **every fed pin**: 93%
     coverage, median 3 images a game. The S93 amendment then keyed images on the **named** set,
     which is strictly smaller, and the doc says so in its own first line: *"that is not a refinement
     of a number, it is the decision the measurement was taken to make."* If named supply is ~1 there
     is no cap to design and the zero-image fallback is the common case, not the edge.

  B. **The unit channel** (a flag, or something the unit alone looks like, served INSTEAD of the text
     clue at COUNTRY and REGION). Country coverage is near-total and uninteresting; **admin-1 is
     where it will strain**, and admin-1 is also where the arrow-only hole is -- 5 of 27 units in the
     S100 probe have no usable article and say nothing today.

**Both halves take the corpus as the denominator, not Wikidata** ([[feedback-verify-the-control-is-held]]).
A coverage figure over every admin-1 unit on earth answers a question nobody is asking; the units this
anchor pool actually draws are the ones a player will meet. That cuts the other way too and the read
says so: the draw is ~70% United States, whose states all have flags, so the headline number is
flattered by the corpus and the non-US split is printed beside it.

Host-side, no model, no device. One SPARQL query per half plus a `pageimages` call, all cached.
"""
import argparse
import json
import pathlib
import re
import sys
import time
import unicodedata
import urllib.parse
import urllib.request
from collections import Counter, defaultdict

UA = "WendResearch/1.0 (https://github.com/Zlurgg; zlurgg.marq@gmail.com)"
SPARQL = "https://query.wikidata.org/sparql"
REPO = pathlib.Path(__file__).resolve().parent.parent
RESULTS = REPO / "docs" / "test-results"

# The Wikidata class every first-level subdivision reaches through P31/P279*. Named rather than
# enumerated per country: a hardcoded per-country class list is the shape decision #8 deleted.
ADMIN1_CLASS = "Q10864048"


# ── the app's own naming rule, ported ────────────────────────────────────────────────────────────
#
# A port, not an approximation, and it is CHECKED against the recorded `pick_key.named` below rather
# than asserted -- the same discipline `probe_rotation.py` uses for `buildRungSlice`. If the two ever
# disagree the read says so and stops, because a supply figure computed with a looser rule than the
# app's would be measuring a channel we do not have.
STOP = {"the", "and", "of", "de", "la", "le", "el", "cafe", "bar", "restaurant", "hotel",
        "pub", "grill", "museum", "church", "iglesia", "casa", "house"}


def norm(s: str) -> str:
    """`GameSession.norm` — NFD, strip combining marks, everything but letters/digits to a space."""
    s = unicodedata.normalize("NFD", s.lower().replace("&", " and "))
    s = "".join(c for c in s if not unicodedata.combining(c))
    return re.sub(r"[\W_]+", " ", s, flags=re.UNICODE).strip()


def named_in_opener(name_line: str, opener: str) -> bool:
    name = norm(name_line.split(" — ")[0])
    if len(name) < 3:
        return False
    hay = f" {norm(opener)} "
    if f" {name} " in hay:
        return True
    tokens = [t for t in name.split(" ") if len(t) >= 3 and t not in STOP]
    return len(tokens) >= 2 and all(f" {t} " in hay for t in tokens)


# ── plumbing ─────────────────────────────────────────────────────────────────────────────────────

def sparql(query: str, cache: pathlib.Path):
    """Ask Wikidata, cached on disk so a re-read of the write-up costs no request."""
    if cache.exists():
        return json.loads(cache.read_text())["results"]["bindings"]
    url = SPARQL + "?" + urllib.parse.urlencode({"format": "json", "query": query})
    req = urllib.request.Request(url, headers={"User-Agent": UA, "Accept": "application/json"})
    for attempt in range(3):
        try:
            with urllib.request.urlopen(req, timeout=180) as r:
                body = json.loads(r.read().decode())
            cache.parent.mkdir(parents=True, exist_ok=True)
            cache.write_text(json.dumps(body))
            return body["results"]["bindings"]
        except Exception as e:  # noqa: BLE001 - a probe reports its own failure rather than dying
            print(f"  !! SPARQL attempt {attempt + 1} failed: {e}", file=sys.stderr)
            time.sleep(5 * (attempt + 1))
    raise SystemExit("SPARQL unreachable after three attempts — nothing measured, nothing written.")


def records():
    """Every ladder/opener record on disk, newest sessions included."""
    for f in sorted(RESULTS.rglob("game-*.json")):
        try:
            d = json.loads(f.read_text())
        except Exception:  # noqa: BLE001
            continue
        if isinstance(d, dict) and "guesses" in d:
            yield f, d


# ── HALF A — how many images can the PIN channel actually serve in one game? ─────────────────────

def half_a(out: pathlib.Path):
    games, checked, agreed = [], 0, 0
    for f, d in records():
        oc = d.get("opener_cell") or {}
        pins, menu = oc.get("near_pins") or [], oc.get("picked_items") or []
        attempts = oc.get("attempts") or []
        idx = oc.get("picked_attempt_index")
        if idx is None or idx >= len(attempts):
            continue
        text = attempts[idx].get("text") or ""
        if not text:
            continue
        # The self-check: `OpenerPickScore.named` is MENU-ONLY (the KDoc is explicit that it is not
        # `namedFedItems`), so the port has to reproduce that number over `picked_items` alone.
        pk = (attempts[idx].get("pick_key") or {}).get("named")
        if pk is not None:
            checked += 1
            agreed += (sum(named_in_opener(m["name"], text) for m in menu) == pk)
        named = [p for p in pins if named_in_opener(p.get("label", ""), text)]
        games.append({
            "file": f.name, "anchor": d.get("anchor_label"),
            "session": f.relative_to(RESULTS).parts[0],
            "fed": len(pins), "reserved": len(oc.get("reserved_pins") or []),
            "named": [p["qid"] for p in named if p.get("qid")],
            "named_labels": [p.get("label") for p in named],
        })
    if not games:
        raise SystemExit("No opener records with pins on disk — nothing to measure.")

    qids = sorted({q for g in games for q in g["named"]})
    values = " ".join(f"wd:{q}" for q in qids)
    rows = sparql(f"""
        SELECT ?item ?image WHERE {{
          VALUES ?item {{ {values} }}
          OPTIONAL {{ ?item wdt:P18 ?image }}
        }}""", out / "cache-p18.json")
    has_image = {r["item"]["value"].rsplit("/", 1)[-1] for r in rows if "image" in r}

    for g in games:
        g["with_image"] = [q for q in g["named"] if q in has_image]
    return games, has_image, qids, (checked, agreed)


# ── HALF B — can the UNIT channel serve at admin-1, over the units this corpus draws? ────────────

def half_b(out: pathlib.Path):
    units, draws = {}, Counter()
    for _, d in records():
        lad = d.get("ladder") or []
        country = next((r["name"] for r in lad if r.get("kind") == "COUNTRY"), None)
        for r in lad:
            if r.get("kind") == "REGION" and r.get("name"):
                units[r["name"]] = country
                draws[r["name"]] += 1
    if not units:
        raise SystemExit("No REGION rung on any record — nothing to measure.")

    def esc(s):
        return s.replace("\\", "\\\\").replace('"', '\\"')

    names = " ".join(f'"{esc(n)}"@en' for n in sorted(units))

    # **The country is NOT joined in SPARQL**, deliberately. The ladder's country name comes from our
    # own pipeline (*"United States"*) and Wikidata's English label is *"United States of America"*,
    # so a literal join would have failed on all 23 US units and reported them as having no flag --
    # a wrong finding with a right shape, which is the failure mode this whole probe exists to avoid.
    # The label comes back as data and the match is made in Python, loosely and visibly.
    #
    # Two label passes: `rdfs:label` first, then `skos:altLabel` for whatever is left, because a
    # unit's common name is not always its Wikidata label (Tierra del Fuego's is *"Tierra del Fuego,
    # Antártida e Islas del Atlántico Sur"*). Anything still unresolved is REPORTED BY NAME and
    # counted in neither column.
    def query(label_pred):
        return f"""
        SELECT ?name ?item ?itemLabel ?countryLabel ?admin1 ?flag ?arms ?seal WHERE {{
          VALUES ?name {{ {names} }}
          ?item {label_pred} ?name ;
                wdt:P17 ?country .
          BIND(EXISTS {{ ?item wdt:P31/wdt:P279* wd:{ADMIN1_CLASS} }} AS ?admin1)
          OPTIONAL {{ ?item wdt:P41 ?flag }}
          OPTIONAL {{ ?item wdt:P94 ?arms }}
          OPTIONAL {{ ?item wdt:P237 ?seal }}
          SERVICE wikibase:label {{ bd:serviceParam wikibase:language "en". }}
        }}"""

    def country_matches(a, b):
        a, b = norm(a or ""), norm(b or "")
        return bool(a and b) and (a in b or b in a)

    found, ambiguous = {}, {}
    for pred, cache in (("rdfs:label", "cache-admin1.json"),
                        ("skos:altLabel", "cache-admin1-alt.json")):
        rows = sparql(query(pred), out / cache)
        # ── FOLD BY QID FIRST, and it is not a tidy-up ───────────────────────────────────────────
        #
        # A SPARQL row is one combination of the OPTIONALs, so an item with two P41 values, or two
        # P17 statements, comes back several times. The first cut of this counted ROWS and reported
        # *"Minas Gerais (Q39109, Q39109)"* as ambiguous between an item and itself — two units
        # dropped out of the denominator because one item answered twice. Same class as everything
        # else this session fixed: an instrument reporting its own shape as a finding.
        by_name = defaultdict(dict)
        for r in rows:
            qid = r["item"]["value"].rsplit("/", 1)[-1]
            item = by_name[r["name"]["value"]].setdefault(qid, {
                "qid": qid,
                "label": r.get("itemLabel", {}).get("value"),
                "countries": set(),
                "admin1": r.get("admin1", {}).get("value") == "true",
                "flag": "", "arms": "", "seal": "",
            })
            item["countries"].add(r.get("countryLabel", {}).get("value"))
            for p in ("flag", "arms", "seal"):
                if p in r:
                    item[p] = p
        for n, cands in by_name.items():
            if n in found:
                continue
            keep = [i for i in cands.values()
                    if any(country_matches(units[n], c) for c in i["countries"])]
            # An admin-1 by class wins over anything else sharing the name in the same country --
            # this is what separates the STATE of New York from every other New York in the US.
            pick = [i for i in keep if i["admin1"]] or keep
            if len(pick) != 1:
                if pick:
                    ambiguous[n] = [i["qid"] for i in pick]
                continue
            item = dict(pick[0])
            item["country"] = ", ".join(sorted(c for c in item.pop("countries") if c))
            found[n] = item
    return units, draws, found, ambiguous


# ── the write-up ─────────────────────────────────────────────────────────────────────────────────

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default=str(RESULTS / "session-103" / "image-supply"))
    args = ap.parse_args()
    out = pathlib.Path(args.out)
    out.mkdir(parents=True, exist_ok=True)

    games, has_image, qids, (checked, agreed) = half_a(out)
    units, draws, found, ambiguous = half_b(out)

    L = []
    w = L.append
    w("# S103 — image supply, both channels\n")
    w("> Written by `tools/probe_image_supply.py`. Re-run it to re-argue a number rather than "
      "arguing about it.\n")

    # ── the port check comes first: every number below it is computed with this rule ──────────────
    w("\n## 0. The naming rule is the APP's, checked\n")
    w(f"`named_in_opener` reproduces the recorded `pick_key.named` on **{agreed}/{checked}** openers "
      f"carrying one. ")
    w("A supply figure computed with a looser rule than the app's would be measuring a channel we do "
      "not have, so this is printed before the numbers it underwrites, not after.\n"
      if agreed == checked else
      "**THEY DISAGREE — every Half A number below is suspect and the port must be fixed first.**\n")

    # ── half A ───────────────────────────────────────────────────────────────────────────────────
    named_n = [len(g["named"]) for g in games]
    img_n = [len(g["with_image"]) for g in games]
    fed_n = [g["fed"] for g in games]
    sessions = sorted({g["session"] for g in games})
    w("\n## A. The pin channel — supply keyed on what the opener NAMED\n")
    w(f"\n{len(games)} recorded openers with a pin fetch, over {len(sessions)} sessions "
      f"({sessions[0]}–{sessions[-1]}).\n")
    w("\n| | fed pins | pins NAMED | named pins WITH a P18 image |")
    w("|---|---|---|---|")

    def stats(xs):
        s = sorted(xs)
        return (f"{s[len(s)//2]}", f"{sum(s)/len(s):.2f}", f"{s[0]}–{s[-1]}")
    rows = list(zip(stats(fed_n), stats(named_n), stats(img_n)))
    for name, r in zip(("median", "mean", "range"), rows):
        w(f"| {name} | {r[0]} | {r[1]} | {r[2]} |")
    w(f"\n**Distribution of images the channel could serve, per game:** "
      f"{dict(sorted(Counter(img_n).items()))}\n")
    zero = sum(1 for n in img_n if n == 0)
    cap = sum(1 for n in img_n if n >= 2)
    w(f"\n- **{zero}/{len(games)} games ({100*zero/len(games):.0f}%) could serve NO image at all** "
      f"under the S93 keying.")
    w(f"- **{cap}/{len(games)} ({100*cap/len(games):.0f}%) could serve two or more**, which is the "
      f"only population a 2–3 cap is about.")
    w(f"- Named pins resolving to a Wikidata image: **{len(has_image)}/{len(qids)}** distinct QIDs.\n")

    # ── half B ───────────────────────────────────────────────────────────────────────────────────
    unresolved = sorted(n for n in units if n not in found)
    resolved = {n: v for n, v in found.items() if n in units}
    us = {n for n, c in units.items() if c == "United States"}
    w(f"\n## B. The unit channel — flag / arms / seal at ADMIN-1\n")
    w(f"\n**{len(units)} distinct admin-1 units**, drawn {sum(draws.values())} times across the "
      f"recorded corpus. {len(us)} of them ({100*len(us)/len(units):.0f}%) are US states — the "
      f"anchor pick's known US weighting, and it flatters every number in this section, so the "
      f"non-US split is given beside each one.\n")
    if unresolved:
        w(f"\n**{len(unresolved)} of them did not resolve to an admin-1 item and are counted in "
          f"NEITHER column** — not as absent coverage, which would be the wrong finding with the "
          f"right shape: {', '.join(unresolved)}.\n")
        w("\nThat is a limit of **this probe's** resolution, not of the channel's supply, and the "
          "difference matters: the probe matches a unit by NAME, while the app already holds the "
          "unit's article and can take its QID from the sitelink (`pageWikidataId`, the same call "
          "the S102 rail widening uses for P36/P38). A name that fails here can still resolve in "
          "the app — *Tierra del Fuego* label-matches an archipelago and a territory, neither of "
          "them the Argentine province, which is the same disambiguation class S100 hit with "
          "*Washington*, *Victoria* and *New York*. **So these coverage figures are a FLOOR.**\n")
    if ambiguous:
        shown = "; ".join("%s (%s)" % (k, ", ".join(v)) for k, v in sorted(ambiguous.items()))
        w(f"\nAmbiguous — more than one item in the right country carries the name, so none was "
          f"picked: {shown}\n")

    def cov(names, prop):
        n = [x for x in names if x in resolved]
        return sum(1 for x in n if resolved[x][prop]), len(n)

    w("\n| property | all resolved units | non-US only |")
    w("|---|---|---|")
    non_us = [n for n in resolved if n not in us]
    for prop, label in (("flag", "P41 flag"), ("arms", "P94 coat of arms"), ("seal", "P237 seal")):
        a, an = cov(list(resolved), prop)
        b, bn = cov(non_us, prop)
        w(f"| {label} | {a}/{an} ({100*a/max(an,1):.0f}%) | {b}/{bn} ({100*b/max(bn,1):.0f}%) |")
    any_a = sum(1 for x in resolved.values() if x["flag"] or x["arms"] or x["seal"])
    w(f"| **any of the three** | {any_a}/{len(resolved)} "
      f"({100*any_a/max(len(resolved),1):.0f}%) | "
      f"{sum(1 for x in non_us if resolved[x]['flag'] or resolved[x]['arms'] or resolved[x]['seal'])}"
      f"/{len(non_us)} |")

    w("\n### Per unit\n")
    w("| unit | country | drawn | QID | P41 | P94 | P237 |")
    w("|---|---|---|---|---|---|---|")
    for n in sorted(units):
        r = resolved.get(n)
        if not r:
            w(f"| {n} | {units[n]} | {draws[n]} | **unresolved** | ? | ? | ? |")
            continue
        tick = lambda k: "✓" if r[k] else "·"  # noqa: E731
        w(f"| {n} | {units[n]} | {draws[n]} | {r['qid']} | {tick('flag')} | {tick('arms')} "
          f"| {tick('seal')} |")

    # ── the cross-tab the channel was actually proposed on ───────────────────────────────────────
    #
    # The unit channel's best argument is that it fills a hole rather than displacing something that
    # works: a rung under MIN_RUNG_SOURCE_CHARS degrades to arrow-only and says nothing at all. So
    # the number that matters is not coverage over all units, it is coverage over THOSE units.
    w("\n### Does it fill the arrow-only hole?\n")
    hole = ["Washington", "Victoria", "New York", "Novgorod Oblast"]
    have = [n for n in hole if n in resolved and resolved[n]["flag"]]
    w(f"\nS100's probe found **5 of 27** admin-1 units with no usable article — three "
      f"disambiguation pages (*Washington*, *Victoria*, *New York*), one missing article, and "
      f"Novgorod Oblast with 1 character of Eat. Four of the five are identifiable by name, and "
      f"**{len(have)} of those {len(hole)} have a P41 flag**"
      f"{' (' + ', '.join(have) + ')' if have else ''} — the channel can speak exactly where the "
      f"text rung cannot.\n")
    # **Restricted to S100 and later, and the restriction is the whole point.** The REGION rung got
    # its voice at S100; before that a silent region rung meant "this build has no region clue", not
    # "this unit had nothing to say". Pooling the two gave 16 spoke / 40 silent on the first cut of
    # this row -- a 71% silence rate that is an artefact of build history, and precisely the
    # denominator-moved-silently failure S98 named.
    since = defaultdict(lambda: [0, 0])
    for f, d in records():
        sess = re.match(r"session-(\d+)", f.relative_to(RESULTS).parts[0])
        if not sess or int(sess.group(1)) < 100:
            continue
        reg = next((r for r in (d.get("ladder") or []) if r.get("kind") == "REGION"), None)
        if not reg:
            continue
        spoke = any(c.get("rung") == "REGION" and c.get("served")
                    for c in d.get("clue_reveals") or [])
        since[reg["name"]][0 if spoke else 1] += 1
    ok, mute = sum(v[0] for v in since.values()), sum(v[1] for v in since.values())
    w(f"\n**But the hole is PROJECTED, not observed.** Over the games recorded since the region rung "
      f"gained a voice at S100 — the only ones where a silent region rung means the UNIT had nothing "
      f"to say rather than the BUILD did — **{ok} spoke and {mute} stayed silent**, across "
      f"{len(since)} units. The five thin units have simply not been drawn since. So 5/27 remains "
      f"the S100 probe's figure and not this corpus's rate, and the hole this channel fills is "
      f"argued from that probe rather than seen in a batch.\n")

    w("\n### What this does NOT say\n")
    w("- **Present is not distinctive.** A seal that is a circle of text around a generic device "
      "resolves nothing a player can use, and coverage cannot see that. It is a human read on the "
      "files themselves.")
    w("- **Nor recognisable.** A flag is a very high-resolution clue *for a player who knows flags*; "
      "this counts existence, not legibility, and placement-on-the-rung stays the S104 question.")
    w("- **Nor licensed.** Flags and arms are usually PD/CC0 but that is a per-file fact, and the "
      "S102 close made attribution an owed obligation rather than an assumed one.\n")

    (out / "read.md").write_text("\n".join(L))
    (out / "half-a-games.json").write_text(json.dumps(games, indent=1, ensure_ascii=False))
    print("\n".join(L))
    print(f"\nwritten: {out / 'read.md'}")


if __name__ == "__main__":
    main()
