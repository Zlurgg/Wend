#!/usr/bin/env python3
"""S124 — how many ARTICLE SECTIONS does one upper-rung fed slice run together?

`buildRungSlice` joins each section's window with a bare `" "` (UpperRung.kt:598), so the
model receives Climate → Eat → History as one unseamed paragraph. This reader measures how
often that happens, from the `fed_slice` already recorded on every clue row.

**It is a LOWER BOUND, by construction.** The record stores the assembled prose, not the
section lengths, so the count is derived from the per-section caps: a section contributes at
MOST its cap, therefore a prose of length L must have drawn on at least as many sections as
it takes to cover L. Ties are resolved in the direction that needs FEWEST sections — after
the lead, the remaining caps are taken largest-first — so a slice reported as spanning 2 may
have spanned 3, and one reported as spanning 1 spanned exactly 1. The bound holds whichever
sections the article actually had, which matters because `rungSections` returns only those
present (UpperRung.kt:491).

Usage:  read_sections.py <dir-or-file> [...]        one row per session, then the corpus
"""
from __future__ import annotations
import json, sys, re
from collections import defaultdict
from pathlib import Path

# UpperRung.kt:186 — RUNG_SECTION_CAPS, byte-exact.
CAPS = {"Eat": 340, "Climate": 220, "Talk": 200, "Understand": 320}
BUDGET = 900  # RUNG_CONTEXT_CAP

HEADINGS = ("A little about the country you were in:", "A little about this corner of the country:")
TAIL = "Using only the details below"


def prose_of(fed_slice: str) -> str | None:
    """The article prose between the rung heading and the task line, or None if unrecognised."""
    for h in HEADINGS:
        if fed_slice.startswith(h):
            body = fed_slice[len(h):].lstrip("\n")
            cut = body.find(TAIL)
            return body[:cut].strip() if cut != -1 else body.strip()
    return None


def min_sections(lead: str, length: int) -> int:
    """Fewest sections that could yield `length` chars, given `lead` went first."""
    if length <= 0:
        return 0
    budget = CAPS.get(lead, max(CAPS.values()))
    if length <= budget:
        return 1
    rest = sorted((v for k, v in CAPS.items() if k != lead), reverse=True)
    for i, cap in enumerate(rest, start=2):
        budget += cap
        if length <= budget:
            return i
    return 1 + len(rest)


def rows(paths):
    for p in paths:
        files = sorted(Path(p).rglob("*.json")) if Path(p).is_dir() else [Path(p)]
        for f in files:
            try:
                rec = json.loads(f.read_text())
            except Exception:
                continue
            if not isinstance(rec, dict):
                continue
            for c in rec.get("clue_reveals") or []:
                fs, lead = c.get("fed_slice"), c.get("lead_section")
                if not fs or not lead:
                    continue  # town rung, or a record predating the field
                body = prose_of(fs)
                if body is None:
                    continue
                yield f, rec, c, lead, body


def main(argv):
    if not argv:
        print(__doc__)
        return 1
    per_session = defaultdict(lambda: defaultdict(int))
    lengths = defaultdict(list)
    unparsed = 0
    total = 0
    for f, rec, c, lead, body in rows(argv):
        # the session dir is the grouping the standing rule asks for: a corpus-wide count can
        # describe a dead architecture (S106).
        sess = f.parent.parent.name if f.parent.parent.name.startswith("session-") else f.parent.name
        k = min_sections(lead, len(body))
        per_session[sess][k] += 1
        per_session[sess]["n"] += 1
        lengths[sess].append(len(body))
        total += 1
    if not total:
        print("no upper-rung clue rows with a fed_slice and a lead_section")
        return 1

    print(f"{'session':<26} {'rows':>5}  {'1 sec':>7} {'2':>7} {'3':>7} {'4':>7}   {'>=2 (crossed)':>14}  med len")
    print("-" * 100)
    corpus = defaultdict(int)
    for sess in sorted(per_session):
        d = per_session[sess]
        n = d["n"]
        crossed = sum(d[k] for k in (2, 3, 4))
        med = sorted(lengths[sess])[len(lengths[sess]) // 2]
        cells = "".join(f"{d[k]:>8}" for k in (1, 2, 3, 4))
        print(f"{sess:<26} {n:>5} {cells}   {crossed:>6}/{n:<3} {crossed/n:>5.0%}  {med:>5}")
        for k in (1, 2, 3, 4):
            corpus[k] += d[k]
        corpus["n"] += n
    print("-" * 100)
    n = corpus["n"]
    crossed = sum(corpus[k] for k in (2, 3, 4))
    cells = "".join(f"{corpus[k]:>8}" for k in (1, 2, 3, 4))
    print(f"{'CORPUS':<26} {n:>5} {cells}   {crossed:>6}/{n:<3} {crossed/n:>5.0%}")
    print()
    print(f"LOWER BOUND. A row counted at 1 section spanned exactly 1; a row at k may have spanned more.")
    print(f"Caps {CAPS}, total {sum(CAPS.values())} against a {BUDGET}-char budget.")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
