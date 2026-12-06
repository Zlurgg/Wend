"""S100 probe — which country- and REGION-level channels IDENTIFY without NAMING?

Run before designing the upper-rung feed. Two halves:

  1. the Wikivoyage EAT section, per country — does the article exist, does it have the section, and
     does a naive bold/italic parse return dishes or junk;
  2. (see the S100 kickoff for the SPARQL half) typed Wikidata channels and their SHARE COUNTS,
     at country level and at admin-1 level.

The REGION half, run over the 27 admin-1 rungs the corpus has actually built: 26 of 27 articles
exist and 22 clear a 1,500-char Understand+Eat+Talk floor. The five failures are 3 DISAMBIGUATION
pages (Washington, Victoria, New York -- each a more famous place than the admin-1 Nominatim meant),
1 missing and 1 too thin. A disambiguation page has ZERO Understand/Eat/Talk, so the character floor
rejects it without a separate test -- one guard, two failure modes. Region typed channels are
THINNER than the country's: capital and highest point resolve their region almost always, and only
timezone and ocean-scale water bodies are structurally safe, so the region rung leans on prose --
which is exactly where name-stripping fragments it (S76's California "Wetsuits cuisine").

The finding this exists to preserve: the article is never the problem, the PARSE is. And the
selection rule for any channel is S99's, generalised -- a value shared by >=3 existing states
narrows, a value unique to one country resolves and is a leak. An attribute with about one value per
country (currency, highest point) is structurally a leak; one with a handful of values across 200
countries (driving side, plug type) never is.

S76's Test 1 fed the national language AND the national dish and got real country-narrowing clues
with zero leaks, and the dish was supplied BY HAND, host-side. The half below asks whether the
country's own Wikivoyage Eat section can supply it instead — the difference between porting a
measured result and shipping a near-copy of it. Answer: the section is always there and the naive
parse is not good enough on its own.
"""
import json, re, sys, time, urllib.parse, urllib.request

UA = "WendResearch/1.0 (zlurgg.marq@gmail.com)"
API = "https://en.wikivoyage.org/w/api.php"

COUNTRIES = ["United States of America", "Australia", "Hungary", "Mexico", "South Korea", "Germany",
             "Netherlands", "Spain", "France", "China", "Finland", "Japan", "Saudi Arabia", "Canada",
             "Argentina", "Palau", "Malaysia", "Estonia", "Slovenia", "Singapore", "Armenia", "Chile",
             "Indonesia", "Luxembourg", "Italy", "Senegal", "Norway", "Ethiopia", "Russia", "Brazil",
             "Thailand", "Taiwan", "Denmark", "Austria", "Vietnam", "Laos", "United Kingdom"]

def wikitext(title):
    url = API + "?" + urllib.parse.urlencode(
        {"action": "parse", "page": title, "prop": "wikitext", "format": "json", "redirects": "1"})
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    try:
        with urllib.request.urlopen(req, timeout=40) as r:
            d = json.load(r)
        return d.get("parse", {}).get("wikitext", {}).get("*")
    except Exception:
        return None

def section(wt, name):
    """The == Eat == section body, to the next same-or-higher heading."""
    m = re.search(r"^==\s*" + name + r"\s*==\s*$", wt, re.M | re.I)
    if not m:
        return None
    rest = wt[m.end():]
    nxt = re.search(r"^==[^=]", rest, re.M)
    return rest[:nxt.start()] if nxt else rest

# Wikivoyage names a dish by bolding or italicising it, and lists specialities as bullets.
BOLD = re.compile(r"'''([^']{3,40})'''")
ITAL = re.compile(r"''([^']{3,40})''")
BULLET = re.compile(r"^\*\s*(.+)$", re.M)

print("%-26s %7s %6s %6s %6s  %s" % ("country", "article", "Eat", "chars", "dishes", "first few named"))
print("-" * 118)
have = usable = 0
for c in COUNTRIES:
    wt = wikitext(c)
    time.sleep(0.2)
    if not wt:
        print("%-26s %7s" % (c[:26], "MISSING")); continue
    have += 1
    eat = section(wt, "Eat")
    if not eat:
        print("%-26s %7s %6s" % (c[:26], "ok", "none")); continue
    body = re.sub(r"<ref.*?</ref>|\{\{[^}]*\}\}", " ", eat, flags=re.S)
    names = []
    for pat in (BOLD, ITAL):
        for m in pat.finditer(body):
            t = m.group(1).strip(" '\"[]")
            if t and t.lower() not in [n.lower() for n in names] and not t.startswith("http"):
                names.append(t)
    bullets = [b.strip() for b in BULLET.findall(body)]
    ok = len(names) >= 3
    usable += ok
    print("%-26s %7s %6s %6d %6d  %s" % (
        c[:26], "ok", "yes", len(body), len(names),
        (", ".join(names[:4])[:52] + ("…" if len(names) > 4 else "")) if names
        else ("(%d bullets, no bold/italic)" % len(bullets))))
print("-" * 118)
print("articles found: %d/%d · Eat section with >=3 named dishes: %d" % (have, len(COUNTRIES), usable))
