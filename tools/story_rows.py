#!/usr/bin/env python3
"""S149 — the opener's STORY rows, per arm: the structural defects S146 complained about.

    python3 tools/story_rows.py docs/test-results/session-149/confirm/arm-*
    python3 tools/story_rows.py --show docs/test-results/session-148/pass2/arm-seeded-default

**Promoted from S148's scratchpad, where the first version lived and was lost.** It was REWRITTEN, not
recovered, so its numbers are this file's, not S148's — the validation against S148's recorded rows is
in the S149 session file, discrepancies read one by one.

Four rows, all read off the PICKED attempt's raw `text` (the mask only blanks words, never a line
break or a dash, so structure is the same on both — and the raw keeps the name behind a masked heading,
which is the blind spot S148's counter had: `███ Raceway —`):

  * **heading line** — a line alone above its paragraph's prose, short and with no sentence end:
    `Coop  ` or `**Dél-Zalai Áruház**`. Markdown emphasis is stripped first. It does NOT have to be a fed
    name — `Sárvíz` was fed as `Sárvíz (Zala)` and is a heading all the same.
  * **inline** — a paragraph that opens `Name — `: a short capitalised head, then an em or en dash.
  * **name-led paragraph** — the paragraph's prose opens on a FED name (folded, case-blind, the head
    before any `(…)` qualifier, a possessive allowed). A heading or inline paragraph is name-led by
    construction. *"First sentence has the fed item as its subject"* was the plan's wording (§5); opening
    on the name is the countable version and it misses a name after an article (`The Treasury held…`).
  * **at-led** — reported BESIDE name-led, never inside it: prose opening `At <fed name>,` (or In /
    Inside / From). The subject is Pip, so it is not the plan's name-led row — but it is the same
    paragraph-per-place stack wearing a preposition, and an arm could move its stack into it (S149).
  * **paragraphs** — blank-line separated, and the denominator of the row above.

Fed names come from the user message's `- Name — description` bullets, which carry the near-pins as
well as the menu; `picked_items` does not, and S148's pass-2 Vienna led all three paragraphs on pins.

**What it cannot see** (S117: a counter that measures defects cannot see a broken game): whether the
opener is a STORY. These rows say only that the stack shape is absent.
"""
import glob
import json
import os
import re
import statistics
import sys
import unicodedata

DASH = re.compile(r"^(?P<head>[^\s—–][^—–\n]{0,80}?)\s+[—–]\s+\S")
SENTENCE_END = re.compile(r"[.!?…:;,]['\"’”)]*$")
EMPHASIS = re.compile(r"^[*_#\s]+|[*_\s]+$")
FRONTED = re.compile(r"(At|In|Inside|From) (the )?\**")
# S149 — the close and the prose tics, counted on every arm because they were found in a read, not a counter.
END_FRAME = re.compile(
    r"\b(the day|day) (was |had )?(ended|done|finished|folded|folding|closed|came to)|\bfinished the day\b"
    r"|\bthe (walk|day) ended\b|\bthat was the end\b|\bend of the day\b", re.I)
TICS = {
    "end frame": None,  # END_FRAME over the last two sentences
    "home close": None,  # \bhome\b over the last two sentences
    "did not eat": re.compile(r"\b(did ?n[o’']t|did not) eat\b", re.I),
    "'listed'": re.compile(r"\blisted\b|\bon the list\b", re.I),  # Pip naming the prompt's list
    # S173 — widened: `\d+\s?°C` missed a spelled-out figure (Rétság's *"one degree"*, 9 of 155 recited figures
    # S150–S171). A NUMBER then `degree(s)` after a space, or digits then `°C`/`°F`. Hyphen-joined `360-degree view`
    # and a street's `Humberto 1°` stay out. Known miss: *"The weather felt like zero"* (1 opener, fed 0°C).
    "°C": re.compile(r"\d+\s?°\s?[CF]\b|\b(?:(?:minus|negative)\s+)?(?:\d+|zero|one|two|three|four|five|six|seven"
                     r"|eight|nine|ten|eleven|twelve|thirteen|fourteen|fifteen|sixteen|seventeen|eighteen|nineteen"
                     r"|twenty|thirty|forty)(?:[- ](?:one|two|three|four|five|six|seven|eight|nine))?\s+degrees?\b",
                     re.I),
    # S153 — invented compass bearings (no route is fed). S152 counted these by a regex it never saved; this one
    # reproduces 7 of its 10 published counts, and every miss ran low in S152 (`-noroute` confirm is 5 → 3, not 5 → 1).
    "bearing": re.compile(r"\b(walked|walking|moved|moving|turned|turning|headed|heading|went|going|drove|cycled|rode"
                          r"|wandered|strolled|followed[^.]{0,25}?|took the \w+)\s+(further\s+|back\s+)?"
                          r"(north|south|east|west)(wards?)?\b"),
}
PRONOUNS = {"I", "We", "My", "It", "The day", "Then", "After"}


def fold(s):
    s = unicodedata.normalize("NFKD", s)
    s = "".join(c for c in s if not unicodedata.combining(c))
    return s.lower().replace("’", "'")


def fed_names(user_message):
    """The bullet heads the model was handed — menu stops and near-pins alike."""
    names = []
    for line in (user_message or "").splitlines():
        if not line.startswith("- "):
            continue
        head = re.split(r"\s+[—–]\s+", line[2:], maxsplit=1)[0].strip()
        head = re.sub(r"\s*\(.*?\)\s*$", "", head).strip()
        if head:
            names.append(head)
    return names


def is_heading(line, next_line):
    """A short label alone on its line, with prose below it in the same paragraph."""
    bare = EMPHASIS.sub("", line).strip()
    if not bare or next_line is None or not next_line.strip():
        return False
    if len(bare.split()) > 8 or SENTENCE_END.search(bare):
        return False
    return bare[0].isupper() or bare[0] == "█"


def is_inline(first_line):
    m = DASH.match(EMPHASIS.sub("", first_line).strip())
    if not m:
        return False
    head = m.group("head").strip()
    # A sentence that reaches a dash is not a heading: `I bought something at **Bóvedas** — …` (S148 pass 3).
    if head.split()[0] in PRONOUNS:
        return False
    return len(head.split()) <= 8 and (head[0].isupper() or head[0] == "█")


def opens_on(prose, names):
    p = fold(prose.lstrip("*_ "))
    for n in names:
        f = fold(n)
        if p.startswith(f) and (len(p) == len(f) or not p[len(f)].isalnum() or p[len(f):].startswith("'s")):
            return n
    return None


def rows(text, names):
    paras = [p for p in re.split(r"\n\s*\n", (text or "").strip()) if p.strip()]
    headings = inline = led = at_led = 0
    led_by = []
    for p in paras:
        lines = [l for l in p.split("\n")]
        first = lines[0]
        nxt = lines[1] if len(lines) > 1 else None
        if is_heading(first, nxt):
            headings += 1
            led += 1
            led_by.append(("heading", EMPHASIS.sub("", first).strip()))
            continue
        if is_inline(first):
            inline += 1
            led += 1
            led_by.append(("inline", DASH.match(EMPHASIS.sub("", first).strip()).group("head")))
            continue
        n = opens_on(first, names)
        if n:
            led += 1
            led_by.append(("name", n))
            continue
        m = FRONTED.match(first.lstrip("*_ "))
        n = m and opens_on(first.lstrip("*_ ")[m.end():], names)
        if n:
            at_led += 1
            led_by.append(("at", n))
    return {"paras": len(paras), "headings": headings, "inline": inline, "led": led, "at_led": at_led,
            "led_by": led_by}


def tics(text):
    tail = " ".join(re.split(r"(?<=[.!?])\s+", text.strip())[-2:])
    hit = {k: bool(p.search(text)) for k, p in TICS.items() if p}
    hit["end frame"] = bool(END_FRAME.search(tail))
    hit["home close"] = bool(re.search(r"\bhome\b", tail, re.I))
    return hit


def load(d):
    out = {}
    for f in sorted(glob.glob(os.path.join(d, "game-*.json"))):
        rec = json.load(open(f))
        oc = rec.get("opener_cell") or {}
        attempts = oc.get("attempts") or []
        idx = oc.get("picked_attempt_index")
        if idx is None or idx >= len(attempts):
            continue
        a = attempts[idx]
        r = rows(a.get("text") or "", fed_names(oc.get("user_message")))
        r["named"] = (a.get("pick_key") or {}).get("named")
        r["tics"] = tics(a.get("text") or "")
        r["text"] = a.get("text") or ""
        out[rec["anchor_label"]] = r
    return out


def summary(games):
    n = len(games)
    h = sum(g["headings"] for g in games.values())
    i = sum(g["inline"] for g in games.values())
    hi_anchors = sum(1 for g in games.values() if g["headings"] or g["inline"])
    led = sum(g["led"] for g in games.values())
    paras = sum(g["paras"] for g in games.values())
    led_anchors = sum(1 for g in games.values() if g["led"])
    at = sum(g["at_led"] for g in games.values())
    at_anchors = sum(1 for g in games.values() if g["at_led"])
    named = [g["named"] for g in games.values() if g["named"] is not None]
    return (
        f"n={n:<3} heading {h} + inline {i} over {hi_anchors} anchors · "
        f"name-led {led}/{paras} over {led_anchors} (+ at-led {at} over {at_anchors}) · "
        f"paras/opener {paras / n:.1f} · named median {statistics.median(named) if named else '-'}\n"
        + " " * 35 + " · ".join(f"{k} {sum(g['tics'][k] for g in games.values())}/{n}" for k in TICS)
    )


def main(argv):
    show = "--show" in argv
    dirs = [a for a in argv if a != "--show"]
    for d in dirs:
        games = load(d)
        print(f"{os.path.basename(os.path.normpath(d)):<34} {summary(games) if games else 'no games'}")
        if show:
            for label, g in games.items():
                marks = ", ".join(f"{k}:{v}" for k, v in g["led_by"])
                print(f"    {label:<40} {g['headings']}+{g['inline']}  {g['led']}/{g['paras']}  {marks}")


if __name__ == "__main__":
    main(sys.argv[1:])
