#!/usr/bin/env python3
"""S139 — how often does a word of the answer's own name survive the mask? Read-only.

    tools/count_mask_misses.py docs/test-results/session-133/g1/arm-apple [more dirs]

For each record on the mask arm, scans what the player would see: `masked_opener_text` and every clue
row's `masked_text`, SERVED OR NOT, because the web game serves the rows the app did not (S132).
Uses `read_mask.py`'s `town_terms`/`leaks_in`, so a hit is a distinctive word of `anchor_label` or the
TOWN rung's name, diacritics folded.

Prints one line per (surface, word) for capitalised hits, with the sentence's neighbourhood. A `PHRASE`
line is a whole label part found by substring (`read_mask.leaks_in`), so `bath` matches `bathed`: read it.
A `VARIANT` line (S154) is a capitalised word that is a town word with an apostrophe the label lacks
(`St. Mary's` on St. Marys) or one letter off a town word of six or more (`Iguazú` on Iguaçu): the two
shapes neither the substring nor the word match can see. Written apart from the Kotlin word mask on
purpose, so it can read that mask rather than agree with it.

WHAT THIS CANNOT SEE: whether a hit gives the answer away. `Park` in `Central Park` and `Dorrigo` in
`Dorrigo Rainforest Centre` are the same kind of row here; lowercase words are almost always ordinary
English (`old`, `city`), so they are counted apart, and the capitalised list is for a human read.
Town name only: region, country and demonym are not scanned.
"""
import glob
import json
import os
import re
import sys

from read_mask import WORD, fold, leaks_in, town_terms


def surfaces(rec):
    """(where, text the player would see) for the opener and every clue row that has text."""
    shown = (rec.get("opener_cell") or {}).get("masked_opener_text")
    if shown:
        yield "opener", shown
    for clue in rec.get("clue_reveals") or []:
        if clue.get("masked_text"):
            yield f"{clue.get('rung')}{'' if clue.get('served') else ' (unserved)'}", clue["masked_text"]


def one_edit(a, b):
    if abs(len(a) - len(b)) > 1:
        return False
    if len(a) == len(b):
        return sum(x != y for x, y in zip(a, b)) <= 1
    if len(a) > len(b):
        a, b = b, a
    i = 0
    while i < len(a) and a[i] == b[i]:
        i += 1
    return a[i:] == b[i + 1:]


VARIANT_WORD = re.compile(r"[^\W\d_]+(?:['’][^\W\d_]+)+|[^\W\d_]+", re.UNICODE)


def variants_in(text, words):
    """Capitalised words that are a town word in another spelling: an apostrophe, or one letter."""
    out = set()
    for m in VARIANT_WORD.finditer(text):
        w = m.group()
        if not w[0].isupper():
            continue
        bare = fold(w).replace("'", "").replace("’", "")
        if bare in words:
            if bare != fold(w):
                out.add(w)
            continue
        if any(len(t) >= 6 and one_edit(bare, t) for t in words):
            out.add(w)
    return sorted(out)


def around(text, word, reach=55):
    at = text.find(word)
    return text[max(0, at - reach):at + len(word) + reach].replace("\n", " ")


def main():
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    paths = []
    for arg in sys.argv[1:]:
        paths += sorted(glob.glob(os.path.join(arg, "game-*.json"))) if os.path.isdir(arg) else [arg]

    games = rows = other_writer = 0
    proper, lower = [], []
    for path in paths:
        with open(path, encoding="utf-8") as fh:
            rec = json.load(fh)
        if not (rec.get("arm_rails") or {}).get("mask_answer_terms"):
            continue
        if "Apple" not in (rec.get("model") or {}).get("name", ""):
            other_writer += 1
            continue
        games += 1
        terms = town_terms(rec)
        game = os.path.basename(path)
        for where, text in surfaces(rec):
            rows += 1
            phrases, words = leaks_in(text, terms)
            for word in words:
                hit = (game, rec.get("anchor_label"), where, word, around(text, word))
                (proper if word[0].isupper() else lower).append(hit)
            for phrase in phrases:
                proper.append((game, rec.get("anchor_label"), where, f"PHRASE {phrase}", ""))
            for word in variants_in(text, terms[1]):
                proper.append((game, rec.get("anchor_label"), where, f"VARIANT {word}", around(text, word)))

    print(f"{games} Apple games on the mask arm · {rows} surfaces scanned · {other_writer} other-writer records skipped")
    print(f"lowercase word hits: {len(lower)} ({sorted({fold(h[3]) for h in lower})})")
    print(f"capitalised hits: {len(proper)}, in {len({h[0] for h in proper})} games")
    for _, label, where, word, context in proper:
        print(f"  {label} [{where}] {word}\n      …{context}…")


if __name__ == "__main__":
    main()
