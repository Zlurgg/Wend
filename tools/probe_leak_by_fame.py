#!/usr/bin/env python3
"""S104 — is a leak-by-fame term WIKILINKED in the fed section, or bare prose?

The kickoff (`docs/plans/session-104-kickoff.md` §2) puts this question first, ahead of any argument
about thresholds, because **it decides which of the four options are even available**:

  * if the leaking terms are `[[links]]`, a rail can resolve each to a Wikidata entity and score it —
    no NER, no model as referee, and it runs on the INPUT where every other rail already lives;
  * if they are bare text, that route is dead and only the model-side check or acceptance remain.

The three known leaks and where S102 fed them from (recovered from the records, not assumed):

    New York   United States / Eat       (Plymouth, Massachusetts — COUNTRY rung)
    New York   United States / Climate   (Chicago/Loop            — COUNTRY rung)
    Hershey    Pennsylvania  / Eat       (Pittsburgh/Oakland      — REGION  rung)
    Kaaba      Saudi Arabia  / Talk      (Ta'if                   — COUNTRY rung)

**What this does NOT do.** It reads the RAW WIKITEXT of the section the clue was fed from. That is the
input as it exists before our extractor runs, so a term reported "bare" here is bare at the source and
no amount of extractor work will make it linkable. A term reported "linked" is *available* to a
link-based rail — whether our extractor still has the link by the time it builds `fed_slice` is a
second question, and the answer is visibly no (fed_slice is plain prose), which is the point: the link
survives in the source and would have to be carried through rather than recovered.

Usage:  python3 tools/probe_leak_by_fame.py
"""
import json
import re
import sys
import urllib.parse
import urllib.request

UA = "WendProbe/1.0 (zlurgg.marq@gmail.com) leak-by-fame section-link probe"
API = "https://en.wikivoyage.org/w/api.php"

# (article, section, term) — every known leak, keyed to where the record says it was fed from.
CASES = [
    ("United States", "Eat", "New York"),
    ("United States", "Climate", "New York"),
    ("Pennsylvania", "Eat", "Hershey"),
    ("Saudi Arabia", "Talk", "Kaaba"),
]


def fetch_wikitext(title):
    q = urllib.parse.urlencode(
        {"action": "parse", "page": title, "prop": "wikitext", "formatversion": "2", "format": "json"}
    )
    req = urllib.request.Request(f"{API}?{q}", headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=30) as r:
        d = json.load(r)
    if "error" in d:
        raise SystemExit(f"wikivoyage error for {title!r}: {d['error']}")
    return d["parse"]["wikitext"]


def section_text(wikitext, section):
    """The wikitext under `== section ==`, up to the next heading of the same or higher level."""
    m = re.search(rf"^(=+)\s*{re.escape(section)}\s*=+\s*$", wikitext, re.M)
    if not m:
        return None
    level = len(m.group(1))
    start = m.end()
    nxt = re.search(rf"^={{1,{level}}}[^=].*?=+\s*$", wikitext[start:], re.M)
    return wikitext[start : start + nxt.start()] if nxt else wikitext[start:]


# `[[File:…]]` / `[[Image:…]]` / `[[Category:…]]` are EMBEDS, not entity links. The first read of this
# probe scored `[[File:Carnegie_Deli_Strawberry_Cheesecake.jpg|thumb|New York–style cheesecake…]]` as a
# LINKED occurrence of "New York" — but that bracket resolves to a photograph, not to the city, so a
# link-based rail gets nothing from it. Counting it as linked overstated the one number the probe
# exists to produce, and in the direction that would have kept a dead option alive.
EMBED_NS = re.compile(r"^\[\[\s*(File|Image|Category)\s*:", re.I)


def classify(section_wikitext, term):
    """Every occurrence of `term`, tagged LINKED / EMBED / BARE.

    LINKED means the term sits inside `[[Target]]` or `[[Target|shown text]]` that resolves to an
    ENTITY — the only case a link-based rail can act on. EMBED means it sits inside a File/Image/
    Category bracket, which resolves to a media file and is useless to such a rail; it is reported
    separately rather than folded into either bucket, because it is the case that looks like a link
    and is not. Everything else is BARE.
    """
    spans = [(m.start(), m.end(), m.group(0)) for m in re.finditer(r"\[\[[^\]\[]*\]\]", section_wikitext)]
    out = []
    for m in re.finditer(re.escape(term), section_wikitext):
        inside = next((s for s in spans if s[0] <= m.start() and m.end() <= s[1]), None)
        ctx = section_wikitext[max(0, m.start() - 70) : m.end() + 70].replace("\n", " ")
        if inside is None:
            kind = "BARE"
        elif EMBED_NS.match(inside[2]):
            kind = "EMBED"
        else:
            kind = "LINKED"
        out.append((kind, inside[2] if inside else None, ctx))
    return out


def find_sections_containing(wikitext, term):
    """Which sections mention `term` today — so 'absent from the fed section' can be told apart from
    'absent from the article'. The S102 feed is eight days old and Wikivoyage prose moves."""
    heads = [(m.start(), m.group(2).strip()) for m in re.finditer(r"^(=+)\s*(.+?)\s*=+\s*$", wikitext, re.M)]
    hits = []
    for m in re.finditer(re.escape(term), wikitext):
        sec = "(lead)"
        for pos, name in heads:
            if pos < m.start():
                sec = name
            else:
                break
        if sec not in hits:
            hits.append(sec)
    return hits


def main():
    print("S104 — LEAK BY FAME: is the term linked in the fed section?\n")
    linked = embed = bare = 0
    for title, section, term in CASES:
        wt = fetch_wikitext(title)
        sec = section_text(wt, section)
        header = f"{title} / {section}  —  {term!r}"
        print("=" * len(header))
        print(header)
        print("=" * len(header))
        if sec is None:
            print("   ⚠ section not found in the current article — the source has moved since S102\n")
            continue
        hits = classify(sec, term)
        if not hits:
            elsewhere = find_sections_containing(wt, term)
            print("   NOT IN THIS SECTION TODAY. The article has changed since S102, so this case")
            print("   cannot be scored — it is missing evidence, not evidence of absence.")
            print(f"   The term appears today in: {elsewhere or '(nowhere in the article)'}\n")
            continue
        for kind, link, ctx in hits:
            if kind == "LINKED":
                linked += 1
                print(f"   LINKED  {link}")
            elif kind == "EMBED":
                embed += 1
                print(f"   EMBED   {link[:80]}…   ← a media file, NOT an entity link")
            else:
                bare += 1
                print("   BARE")
            print(f"           …{ctx}…")
        print()

    total = linked + embed + bare
    print("-" * 68)
    print(f"TOTAL   {linked} entity-linked · {embed} media-embed · {bare} bare   ({total} occurrences)")
    print()
    if total == 0:
        print("No occurrences found — re-derive the cases from the records before reading anything")
        print("into this. A probe that measured nothing is not a negative result.")
    elif linked == 0:
        print("NO occurrence is an entity link ⇒ THE LINK ROUTE IS DEAD. Only the model-side check or")
        print("accepting it under 'derive, don't hand' remain. Do not design a link-based rail.")
    elif bare == 0 and embed == 0:
        print("EVERY occurrence is an entity link ⇒ the LINK ROUTE IS AVAILABLE: a rail can resolve")
        print("each target to a Wikidata entity and score it on the INPUT, with no model as referee.")
    else:
        print("MIXED — and read WHERE the split falls, not just the ratio. A link-based rail sees only")
        print("the entity-linked column; the bare column is invisible to it. If a bare occurrence and")
        print("a linked one sit in the SAME SENTENCE, the rail cannot even be said to cover that case:")
        print("it would strip the half that is cited and leave the half that leads the line.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
