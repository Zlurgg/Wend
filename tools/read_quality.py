#!/usr/bin/env python3
"""S118 — the QUALITY instrument. Two counters for the two things the harness cannot see.

    python3 tools/read_quality.py docs/test-results/session-117/decoder/arm-*

**Why this exists.** Every counter `compare_arms.py` owns measures a DEFECT — a leak, a runaway, a
truncation — and S117 scored four broken games green on all of them. `reading-results.md` §3 names
the two blind spots that survived a full human read; this file is one counter for each, and nothing
more. It does not replace the human read (`reading-results.md` §1's four axes), it makes the two
mechanical failures countable so an arm comparison can see them.

**These are MEASUREMENT counters and they are deliberately not in `pick_key`.** A quality proxy built
for the old failure selects the new one (S113: `named` is the pick key's deciding term, and a runaway
names a median 8 fed items against 2). Selection is a separate decision with a separate burden of
proof; this file only ever reads.

---

## Counter 1 — FRAME (`reading-results.md` §3, "a repeated FRAME")

`worst sentence repeat` splits on `[.!?]` and counts identical sentences, so Parramatta's *"It's nice
to have a nice, cool day, and to go to a nice, cool X"* ×3 scores **2** — the sentences differ by one
word. Counting the worst repeated WORD n-gram instead scores it **5**, because the frame is a phrase,
not a sentence.

`n` is a rail, so its job is stated rather than borrowed (user, S112): it must be long enough that
ordinary English collocation does not trip it and short enough to catch a frame whose slot moves.
`--frame-sensitivity` prints the whole n=3..8 curve against the batch so the choice stays visible
instead of asserted.

## Counter 2 — OFF-ANCHOR STOPS (`reading-results.md` §3, "a wrong-place day")

S117 attempted a different-town rate and it FAILED validation — it counted `Marin County`, `Nada-ku`,
and the bare word `District`, and its numbers must not be quoted. The failure was in the ambition:
extracting a settlement name from free text needs a gazetteer this project is not allowed to build
([[feedback-ai-driven-choices]]), and any regex that tries drifts into a hand-curated database
([[feedback-watch-creeping-curation]]).

So this counter never names a town. It asks a question the record can answer exactly:

    of the stops the opener claims, how far away were they?

Each near-pin was fed with its own `label` and its own `km`. Matching that label back in the opener is
exact string work on text we handed over — no inference — and the `km` beside it is the distance we
already measured. `menu` items are the anchor's own venues, so the split between the two says whether
Pip spent the day at the anchor or somewhere else.

**This is not a distance threshold on the FEED.** Do not read a high `farthest named` as an argument
for shrinking the radius — the near-pin channel is the clue ladder's supply and *fame rises with
distance* (S105, and S117 §2 is explicit). It measures what the OPENER did with what it was given.

Matching folds diacritics, because a grounding check and a leak rail must normalise the same way
(S117: `Rīga City Day` survived a filter for `Riga` while `namedInOpener` folded).

---

## Validation — both directions, against a human-labelled set (S102/S103)

**A NEW instrument is an unread instrument.** Validated against S118's independent human read of the
twelve `arm-seeded` openers (3 good / 3 flawed / 6 broken), scored BEFORE either counter was written.
Note S117 read the same twelve as 3/5/4 — two reads disagreeing on 2 of 12 is the noise on the label
set itself, and neither counter is asked to resolve finer than that.

    counter 1, FRAME >= 3         flags  Parramatta 5, Monument Valley 4, Evora 3, Eastleigh 3
      catches   both BROKEN-prose games, and Evora whose flaw IS its frame
      silent on all 3 GOOD (every one scores 1) -- no false positives
      misses    Visegrad (2) -- caught by counter 2 instead

    counter 2, farthest named > 5 km   flags  SF 12.7, Visegrad 12.3, Chicago 12.0,
                                              Parramatta 11.3, Eastleigh 7.8
      catches   all 4 BROKEN-place games
      silent on all 3 GOOD, and on Indianapolis (0.7 km, place-true) -- no false positives

The union flags 7 of 12 and is silent on all three GOOD games. `off-anchor %` is the weaker of
counter 2's two rows: it misses Visegrad, whose first three stops are 6.8/12.3/11.7 km pins in two
other towns but whose share is diluted by seven menu items named afterwards. **Read `farthest`, not
the share.**

**`n` = 5 is chosen, not borrowed.** The n=3..8 curve is printed by `--sensitivity`, and the choice
turns on the rail's stated job -- long enough that ordinary collocation does not trip it. At n=4 the
flags include `"i went to the"` and `"i drove to the"`, which is what a three-stop itinerary says in
the ordinary course; at n=5 every flag carries the defect itself (`"at the beauty of it"`,
`"i felt happy and satisfied"`, `"nice to have a nice"`). n=4 would additionally flag Port Campbell
(`"i drove to the"` x4) -- see the blind spot below, which it does not truly close.

## What these two counters STILL cannot see -- said out loud

- **RECITATION.** `reading-results.md` §3 names it and **neither counter closes it.** Port Campbell
  scores frame 1, farthest -, off-anchor 0% and is near-verbatim guidebook prose with `"I drove to"`
  in front (*"until 1990 formed a complete double-span natural bridge"*). It is clean on this file
  exactly as it is clean on `compare_arms.py`. **No instrument in this harness measures it.**
- **STOCK SENTIMENT within one game.** Indianapolis and Washington both close on *"a sense of peace
  and tranquility"* once each; only the corpus-monotony row sees it, and only across games.
- **Matching is substring, not word-bounded, and that is deliberate.** A word-boundary check breaks on
  fed labels ending in punctuation (`Majestic Monument Valley Touring Co.`), which was the only
  disagreement between the two over this batch. The risk substring carries -- a short label matching
  inside a longer word -- did not fire here but is not ruled out for labels like `Coop` or `CBA`.

## Reading the ARM comparison -- three things earned on first use

Run over S117's three decoder arms (n=12 each, paired anchors):

    row                          baseline   seeded   nucleus
    frame 3x+                       5/12     4/12     4/12
    WORST frame in the batch         210        5       174
    named a pin >5 km               4/12     5/12     4/12
    corpus monotony (shared 5g)       10        5        3

1. **Read `WORST frame` beside `frame 3x+`, and prefer it.** The thresholded count is flat and reads
   as "no difference"; the worst frame is **210 against 5** -- the greedy runaway Parramatta opener
   against the seeded one. A threshold separating a corpus by each item's worst case does not
   separate every case (S96b), and here it hides the largest effect this counter can see. **This is
   the row that ranks arms**, and it ranks them baseline < nucleus < seeded, the same order as the
   human read and as S117's own runaway rows.

2. **`named a pin >5 km` is FLAT across all three decoder arms.** That is the counter working, not
   failing: the wrong-place day is a property of the FEED, and no decoder setting touches it. It is
   independent confirmation of the S118 finding that every wrong-place stop was fed verbatim at
   primacy, with zero recall.

3. **DO NOT rank arms on corpus monotony.** It orders nucleus best, and nucleus is the arm S117
   measured as worse than greedy and recorded as dead. More sampling entropy means more lexical
   variety means fewer shared n-grams, whatever the prose is worth -- so the row tracks temperature,
   not quality, and a counter sitting inside the range of the arm it was built to separate is S101
   all over again. It is a WITHIN-arm diagnostic: it names the die the corpus is stamped from
   (`"i felt a sense of"`, 5 of 12 baseline games), which is actionable for prompt work.
"""
import json
import glob
import os
import re
import sys
import unicodedata
from collections import Counter

FRAME_N = 5


def fold(s):
    """Case- and diacritic-folded, for matching a fed label back in the opener (S117)."""
    s = unicodedata.normalize("NFD", s or "")
    return "".join(c for c in s if unicodedata.category(c) != "Mn").lower()


def words(text):
    return re.findall(r"[a-z]+", fold(text))


def worst_frame(text, n=FRAME_N):
    """Occurrences of the most-repeated word n-gram. 1 means no phrase repeats."""
    w = words(text)
    if len(w) < n:
        return 0
    return Counter(" ".join(w[i:i + n]) for i in range(len(w) - n + 1)).most_common(1)[0][1]


def named(text, labels):
    """Which of `labels` the opener names, matched on the folded string we fed."""
    ft = fold(text)
    return [l for l in labels if l and fold(l) in ft]


def load(d):
    games = {}
    for f in sorted(glob.glob(os.path.join(d, "game-*.json"))):
        rec = json.load(open(f))
        oc = rec.get("opener_cell") or {}
        attempts = oc.get("attempts") or []
        idx = oc.get("picked_attempt_index")
        if idx is None or idx >= len(attempts):
            continue
        text = attempts[idx].get("text") or ""
        pins = oc.get("near_pins") or []
        menu = [m.get("name") for m in (oc.get("picked_items") or [])]
        hit_pins = [p for p in pins if fold(p.get("label") or "") and fold(p["label"]) in fold(text)]
        games[rec["anchor_label"]] = {
            "text": text,
            "frame": worst_frame(text),
            "pins_fed": len(pins),
            "pins_named": len(hit_pins),
            # The farthest stop the opener CLAIMS. `None` when it named no pin at all.
            "farthest": max((p.get("km") or 0) for p in hit_pins) if hit_pins else None,
            "menu_named": len(named(text, menu)),
            "hits": [(p.get("label"), p.get("km")) for p in hit_pins],
        }
    return games


def off_anchor(r):
    """Share of named stops that were near-pins rather than the anchor's own venues."""
    tot = r["pins_named"] + r["menu_named"]
    return (r["pins_named"] / tot) if tot else 0.0


def monotony(games, n=FRAME_N, floor=2):
    """n-grams shared across DIFFERENT games — the corpus stamped from one die.

    Invisible to every per-game counter by construction, and `reading-results.md` §2 says monotony
    and shared frames exist only ACROSS items. Three of S117's twelve openers say *"a sense of peace
    and tranquility"*.

    **S120 — the FLOOR is 2, and the headline is the TOP PHRASES rather than a count above a
    threshold.** The old row counted n-grams in `>= 3` games and printed only how many there were.
    That is a fixed threshold on a quantity whose denominator is the batch size, so it collapses on a
    small batch: the SAME arm scored **24 at n=30 and 0 at n=12** (S119 vs S120). A reader who runs a
    10-game batch would get 0 on every arm and conclude the sameness was fixed.

    So the count is now reported *with its floor stated* and the ranked phrases are printed
    regardless — at n=10, *"today i went to the"* in 4 of 10 games IS the finding, and the integer
    that hid it was the instrument's own denominator problem
    (*a baseline computed on a different denominator is not a baseline*, S107).
    """
    seen = {}
    for k, r in games.items():
        w = words(r["text"])
        for g in {" ".join(w[i:i + n]) for i in range(len(w) - n + 1)}:
            seen.setdefault(g, set()).add(k)
    return sorted(((len(v), g) for g, v in seen.items() if len(v) >= floor), reverse=True)


def report(name, games):
    print(f"\n{'=' * 78}\n{name}  ·  {len(games)} games\n{'=' * 78}")
    print(f"{'anchor':44}{'frame':>6}{'pins':>7}{'menu':>6}{'farthest':>10}{'off-anchor':>12}")
    print("─" * 85)
    for k, r in sorted(games.items(), key=lambda x: -x[1]["frame"]):
        far = f"{r['farthest']:.1f} km" if r["farthest"] is not None else "—"
        print(f"{k[:44]:44}{r['frame']:>6}"
              f"{str(r['pins_named']) + '/' + str(r['pins_fed']):>7}"
              f"{r['menu_named']:>6}{far:>10}{off_anchor(r) * 100:>11.0f}%")
    print("─" * 85)
    n = len(games) or 1
    print(f"{'openers with a frame 3x+':44}{sum(1 for r in games.values() if r['frame'] >= 3):>6}/{n}")
    print(f"{'openers naming a pin >5 km away':44}"
          f"{sum(1 for r in games.values() if (r['farthest'] or 0) > 5):>6}/{n}")
    print(f"{'openers >50% off-anchor':44}{sum(1 for r in games.values() if off_anchor(r) > 0.5):>6}/{n}")
    mono = monotony(games)
    # Both counts, because the 3+ figure is the one every prior session quoted and the 2+ figure is
    # the one that survives a small batch. Neither is comparable across DIFFERENT n — say so here
    # rather than trusting a reader to remember it.
    three = sum(1 for c, _ in mono if c >= 3)
    print(f"\n{FRAME_N}-grams shared by 2+ games: {len(mono)}   ·   by 3+ games: {three}"
          f"   (n={n} — NOT comparable across batch sizes)")
    for c, g in mono[:10]:
        print(f'   {c}/{n} games: "{g}"')
    if not mono:
        print("   (none — at this n that is as likely to be the DENOMINATOR as the arm)")


def sensitivity(games):
    """The n curve, printed rather than asserted — a constant is a rail too (user, S112)."""
    print("\nframe-length sensitivity (openers scoring 3x+ / max frame seen)")
    print(f"{'n':>4}{'flagged':>10}{'max':>7}   worst offender")
    for n in range(3, 9):
        scores = {k: worst_frame(r["text"], n) for k, r in games.items()}
        top = max(scores.items(), key=lambda x: x[1])
        print(f"{n:>4}{sum(1 for v in scores.values() if v >= 3):>10}{top[1]:>7}   {top[0][:40]}")


def paired(arms):
    """The anchor x arm grid — **which places flip**, not how many.

    Apple is byte-deterministic per (place x prompt), so on a paired pass any place that moves is a
    real difference and n sizes the generalisation rather than the signal (S116/S117). A rate and a
    set are different findings (S112), and the rate is the less useful one here.
    """
    names = [n for n, _ in arms]
    anchors = sorted(set().union(*(set(g) for _, g in arms)))
    print(f"\n{'=' * 78}\nPAIRED — frame / farthest-pin-named / pins-named:menu-named\n{'=' * 78}")
    print(f"{'anchor':34}" + "".join(f"{n[:20]:>22}" for n in names))
    print("-" * (34 + 22 * len(names)))
    for a in anchors:
        cells = []
        for _, g in arms:
            r = g.get(a)
            if r is None:
                cells.append("—")
                continue
            far = f"{r['farthest']:.0f}km" if r["farthest"] is not None else "·"
            cells.append(f"f{r['frame']} {far} {r['pins_named']}:{r['menu_named']}")
        moved = "  <<" if len({c for c in cells}) > 1 else ""
        print(f"{a[:34]:34}" + "".join(f"{c:>22}" for c in cells) + moved)
    print("-" * (34 + 22 * len(names)))
    # The pre-registered primary row and the pre-registered cost row, side by side.
    for label, fn in (
        ("named a pin >5 km", lambda g: sum(1 for r in g.values() if (r["farthest"] or 0) > 5)),
        ("frame 3x+", lambda g: sum(1 for r in g.values() if r["frame"] >= 3)),
        ("COST · openers naming ANY pin", lambda g: sum(1 for r in g.values() if r["pins_named"])),
        ("COST · pins named, total", lambda g: sum(r["pins_named"] for r in g.values())),
        ("COST · menu items named, total", lambda g: sum(r["menu_named"] for r in g.values())),
    ):
        print(f"{label:34}" + "".join(f"{str(fn(g)) + '/' + str(len(g)):>22}" for _, g in arms))
    # **Read the WORST beside the count.** `frame 3x+` was flat 5/12 vs 4/12 between S117's baseline
    # and seeded arms and reads as "no difference"; the worst frame in each is **210** against **5**.
    # A threshold separating a corpus by each item's worst case does not separate every case (S96b),
    # and here it hides the largest effect the counter can see.
    print(f"{'worst frame in the batch':34}"
          + "".join(f"{max((r['frame'] for r in g.values()), default=0):>22}" for _, g in arms))


def main(dirs):
    arms = []
    for d in dirs:
        games = load(d)
        if not games:
            print(f"(no games in {d})")
            continue
        arms.append((os.path.basename(d).replace("arm-", ""), games))
        report(os.path.basename(d).replace("arm-", ""), games)
        if "--sensitivity" in sys.argv:
            sensitivity(games)
    if len(arms) > 1:
        paired(arms)


if __name__ == "__main__":
    main([a for a in sys.argv[1:] if not a.startswith("--")])
