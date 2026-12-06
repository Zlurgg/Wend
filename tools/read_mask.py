#!/usr/bin/env python3
"""S123 — read what the MASK actually put on screen, from `masked_text` / `masked_opener_text`.

    tools/read_mask.py docs/test-results/session-123/playtest
    tools/read_mask.py --sim            # straight off the booted simulator's container
    tools/read_mask.py --sim --new      # only records written since the session snapshot

Three questions, in the order they decide whether a played game is evidence at all:

  1. **WHICH ARM?**  `arm_rails.mask_answer_terms`. Tapping the app icon launches
     `armRailsNamed(null)`, which does NOT mask — S122 lost a playtest game to exactly that and
     read a runaway as a mask problem. A game on the wrong arm is evidence about something else,
     so it is reported first and the rest of its row is suppressed.
  2. **DID A TOWN NAME PRINT IN THE CLEAR?**  The strip was fail-safe and the mask is fail-open,
     so a rail miss now reaches the player. This is the highest-value observation the session can
     produce; every hit prints the exact word and the surface it was on.
  3. **WHAT DID THE BLOCK COST?**  How many rows carried a block at all, and — the empty-clue row
     (S122 §4) — how many served nothing worth covering in the first place.

WHAT THIS CANNOT SEE, and it matters (S117/S121: a failed instrument's number is not published):

  * It scans for **the town's own name only** — the parts of `anchor_label` and the ladder's TOWN
    rung. The Kotlin rail also forbids the region, the country, demonyms, the language and a
    native-script label; none of those are checked here, so **a clean row is not a clean screen**.
  * It cannot see an abbreviation (`the U.S.`) or a weld, for the same reason `redactKnownPlace`
    cannot (S100/S101).
  * `masked_text` is the snapshot at SERVE time. The thread un-covers as rungs fall, so a term
    blocked here is *by design* in the clear later — this reads the strictest state, not the last.
"""
import argparse
import glob
import json
import os
import re
import subprocess
import sys
import unicodedata

BLOCK = "███"
SIM = os.environ.get("WEND_SIM", "7B4CC044-44CA-4C64-86B8-DC8E12127519")  # S132: the iOS 27.1 sim; see run_ios_arm.sh
BUNDLE = "uk.co.zlurgg.Wend"
WORD = re.compile(r"[^\W\d_]+", re.UNICODE)


def fold(s):
    """Match the way the Kotlin rail matches — diacritics folded, case dropped (S117/S122)."""
    return "".join(
        c for c in unicodedata.normalize("NFD", s.lower()) if unicodedata.category(c) != "Mn"
    )


# Function words that occur INSIDE place names ("Land of the Red Rocks", "Vall de Boi"). Scanning
# for them finds ordinary English, not the answer — the first run of this reader reported
# `['The', 'the']` as a leak. A closed list of articles and prepositions only: no generic nouns, or
# this becomes a curated stop-list and starts hiding real hits (`[[feedback-watch-creeping-curation]]`).
NAME_FUNCTION_WORDS = {
    "the", "of", "and", "de", "del", "della", "di", "da", "do", "dos", "du", "des", "la", "le",
    "les", "el", "los", "las", "van", "von", "der", "den", "am", "an", "auf", "sur", "sous", "y",
    "in", "on", "at", "bei", "ob", "upon", "sur",
}


def town_terms(rec):
    """The town's name — as whole PHRASES, and as the distinctive words inside them.

    `anchor_label` is `Town/District`; both halves are the answer. The two are reported differently
    and the distinction is the point: `maskForbidden` covers PHRASES, so a whole phrase surviving is
    a rail MISS, while a single word surviving inside some other name (`Pak Kret` against the answer
    `Ko Kret`) is a PARTIAL — no rail was supposed to catch it, and it may still hand the game over.
    """
    labels = [rec.get("anchor_label") or ""]
    for rung in rec.get("ladder") or []:
        if rung.get("kind") == "TOWN":
            labels.append(rung.get("name") or "")
    phrases, words = set(), set()
    for label in labels:
        for part in re.split(r"[/,]", label):
            part = part.strip()
            if len(part) > 2:
                phrases.add(fold(part))
            # S154 — a parenthetical is the REGION qualifier (`Newport (Rhode Island)`), so its words are
            # not the town's: `Island` alone flagged 13 S153 openers. The whole part stays a phrase above.
            for w in WORD.findall(re.sub(r"\([^)]*\)", " ", part)):
                if len(w) > 2 and fold(w) not in NAME_FUNCTION_WORDS:
                    words.add(fold(w))
    return phrases, words


def leaks_in(text, terms):
    """(whole phrases that survived, single distinctive words that survived) in a rendered string."""
    if not text:
        return [], []
    phrases, words = terms
    folded = fold(text)
    hit_phrases = sorted(p for p in phrases if p in folded)
    covered = set()
    for p in hit_phrases:
        covered |= set(p.split())
    hit_words = sorted({w for w in WORD.findall(text) if fold(w) in words and fold(w) not in covered})
    return hit_phrases, hit_words


def read(path):
    with open(path, encoding="utf-8") as fh:
        return json.load(fh)


def report(paths):
    games = clean_arm = wrong_arm = 0
    misses = []
    blocked_rows = served_rows = empty_rows = 0

    for path in sorted(paths):
        rec = read(path)
        games += 1
        name = os.path.basename(path)
        arm = (rec.get("arm_rails") or {})
        masked_on = bool(arm.get("mask_answer_terms"))
        label = arm.get("label") or ("mask" if masked_on else "?")
        outcome = rec.get("outcome")
        anchor = rec.get("anchor_label")

        if not masked_on:
            wrong_arm += 1
            print(f"\n  {name}\n    {anchor} — arm_rails.mask_answer_terms=false — NOT A MASK GAME "
                  f"(icon launch?). Nothing below is evidence about the mask.")
            continue
        clean_arm += 1
        terms = town_terms(rec)
        print(f"\n  {name}\n    {anchor}  ·  outcome={outcome}  ·  arm={label}")

        cell = rec.get("opener_cell") or {}
        shown = cell.get("masked_opener_text")
        if shown is None:
            print("    OPENER  no masked_opener_text — record predates the S123 field")
        else:
            miss, part = leaks_in(shown, terms)
            n = shown.count(BLOCK)
            print(f"    OPENER  {n} block(s)"
                  + (f"  ***RAIL MISS: {miss}***" if miss else "")
                  + (f"  (partial: {part})" if part else ""))
            if miss or part:
                misses.append((name, "opener", miss, part, shown))

        for c in rec.get("clue_reveals") or []:
            if not c.get("served"):
                continue
            served_rows += 1
            raw, shown = c.get("text"), c.get("masked_text")
            if not (raw or "").strip():
                empty_rows += 1
                continue
            words = len(WORD.findall(raw))
            if words <= 8:
                empty_rows += 1
            if shown is None:
                print(f"    {c.get('rung'):<8} no masked_text — record predates the S123 field")
                continue
            n = shown.count(BLOCK)
            if n:
                blocked_rows += 1
            miss, part = leaks_in(shown, terms)
            flag = (f"  ***RAIL MISS: {miss}***" if miss else "") + (f"  (partial: {part})" if part else "")
            note = f"{n} block(s)" if n else "no cover needed"
            print(f"    {c.get('rung'):<8} {words:>3}w  {note}{flag}")
            if n:
                print(f"             {shown.strip()[:160]}")
            if miss or part:
                misses.append((name, c.get("rung"), miss, part, shown))

    print(f"\n{'=' * 78}\n{games} record(s): {clean_arm} on the mask arm, {wrong_arm} not.")
    if clean_arm:
        print(f"served clue rows {served_rows} · carried a block {blocked_rows} "
              f"· served ≤8 words or nothing {empty_rows}")
    rail = [m for m in misses if m[2]]
    if misses:
        print(f"\n{len(rail)} RAIL MISS(ES) and {len(misses) - len(rail)} partial(s) — "
              f"a MISS is a whole town name the mask should have covered; a PARTIAL is one of its "
              f"words surviving inside some other name, which no rail was ever going to catch:")
        for name, where, miss, part, text in misses:
            kind = f"MISS {miss}" if miss else f"partial {part}"
            print(f"  {name} [{where}] {kind}\n    …{text.strip()[:220]}")
    elif clean_arm:
        print("\nNo town name survived a render — on the town's OWN NAME only. "
              "Region, country, demonym, language and native-script terms are NOT checked here.")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("paths", nargs="*", help="record files or directories")
    ap.add_argument("--sim", action="store_true", help="read the booted simulator's container")
    ap.add_argument("--new", metavar="SNAPSHOT", nargs="?", const="", default=None,
                    help="only records absent from this `ls -1` snapshot file")
    args = ap.parse_args()

    files = []
    if args.sim:
        data = subprocess.check_output(
            ["xcrun", "simctl", "get_app_container", SIM, BUNDLE, "data"], text=True
        ).strip()
        files += glob.glob(os.path.join(data, "Documents/game-sessions/game-*.json"))
    for p in args.paths:
        files += glob.glob(os.path.join(p, "game-*.json")) if os.path.isdir(p) else [p]

    if args.new:
        with open(args.new, encoding="utf-8") as fh:
            seen = {line.strip() for line in fh if line.strip()}
        files = [f for f in files if os.path.basename(f) not in seen]

    if not files:
        sys.exit("no records to read")
    report(files)


if __name__ == "__main__":
    main()
