#!/usr/bin/env python3
"""S123 — did the six playtest fixes hold on real model output?

    tools/read_verdict_health.py docs/test-results/session-123/ladder-fixes

Every row here is a **pre-registered** check written before the batch ran, and each prints its own
DENOMINATOR — a null on a cell nobody exercised is not a null (S118/S120). The bars:

  1. a verdict AFFIRMING a wrong guess ................ 0.  A rail refuses these, so a hit is a hole
                                                        in the rail, not a bad sample.
  2. an opener OPENING on the date ................... 0.  Was 3 of 5 before the fix.
  3. a MULTI-DAY opener (two or more dates) .......... 0.  Was 1 of 3; the bullet list caused it.
  4. an HTML ENTITY on a player surface .............. 0.  `10&nbsp;km` was served to a player.
  5. a win over 5 km claiming "exactly" .............. 0.  Four wins at 14-18 km said it.
  6. the WEATHER used in the opener .................. over half, and the fed-rate beside it, so a
                                                        miss can be told from a fetch that failed.

Reported WITHOUT a bar, because they are judgements a counter cannot make:
  * a verdict talking about the player in the THIRD PERSON ("they have a good sense of direction")
  * the (verdict_rung x band) coverage table — which cells this batch actually visited
"""
import argparse
import glob
import json
import os
import re

AFFIRMATIONS = [
    "you're right", "you are right", "that's right", "that is right", "quite right",
    "exactly right", "you've got it", "you have got it", "you got it", "spot on",
    "you found me", "nailed it", "bang on", "that's correct", "that is correct",
]
NEGATIONS = ["not ", "n't ", "nowhere ", "hardly ", "far from "]
NEGATION_WINDOW = 16

WEEKDAYS = "monday|tuesday|wednesday|thursday|friday|saturday|sunday"
MONTHS = "january|february|march|april|may|june|july|august|september|october|november|december"
DATE_RE = re.compile(rf"\b(?:{WEEKDAYS})\b[ ,]*\d{{0,2}}|\b\d{{1,2}}\s+(?:{MONTHS})\b|\b(?:{MONTHS})\s+\d{{1,2}}\b", re.I)
DAY_RE = re.compile(r"\d{1,2}")
# A day number or a four-digit year sitting with the date — the signature of a formal stamp.
DATE_FIGURE_RE = re.compile(r"\b\d{1,2}(?:st|nd|rd|th)?\b|\b(?:19|20)\d{2}\b")
ENTITY_RE = re.compile(r"&(?:[a-zA-Z]{2,8}|#\d{1,7}|#[xX][0-9a-fA-F]{1,6});")
# One of the fed weather bullets, which survive a heading rewrite.
WEATHER_BULLET_RE = re.compile(r"^- (?:high |wind |\d+°C now)", re.M)
WEATHER_RE = re.compile(
    r"\b(rain|rained|raining|sun|sunny|sunshine|cloud|cloudy|overcast|clear sky|drizzle|shower|"
    r"storm|stormy|thunder|wind|windy|breeze|breezy|mist|misty|fog|foggy|snow|snowy|sleet|"
    r"drizzly|rainy|humid|humidity|"
    r"warm|cool|cold|chilly|mild|°c|degrees|weather|sky)\b", re.I)


def affirms(text):
    t = (text or "").lower()
    for phrase in AFFIRMATIONS:
        at = t.find(phrase)
        while at >= 0:
            run_up = t[max(0, at - NEGATION_WINDOW):at]
            if not any(n in run_up for n in NEGATIONS):
                return phrase
            at = t.find(phrase, at + 1)
    return None


def opener_text(rec):
    cell = rec.get("opener_cell") or {}
    shown = cell.get("masked_opener_text")
    if shown:
        return shown
    idx = cell.get("picked_attempt_index")
    attempts = cell.get("attempts") or []
    if idx is not None and idx < len(attempts):
        return attempts[idx].get("text") or ""
    return ""


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("dirs", nargs="+")
    args = ap.parse_args()
    files = []
    for d in args.dirs:
        files += glob.glob(os.path.join(d, "game-*.json")) if os.path.isdir(d) else [d]
    files.sort()
    if not files:
        raise SystemExit("no records")

    games = len(files)
    wrong_guesses = affirmed = third_person = 0
    date_led = dateline = multi_day = weather_used = weather_fed = 0
    entities, bad_wins, affirm_lines, tp_lines = [], [], [], []
    cells = {}

    for path in files:
        rec = json.load(open(path, encoding="utf-8"))
        name = os.path.basename(path)
        if not (rec.get("arm_rails") or {}).get("mask_answer_terms"):
            print(f"  !! {name} is NOT on the mask arm — excluded")
            games -= 1
            continue

        op = opener_text(rec)
        first_line = op.strip().split("\n")[0][:80]
        first_sentence = re.split(r"(?<=[.!?])\s", op.strip())[0]
        if DATE_RE.search(first_line):
            date_led += 1
            print(f"  date in line 1  {name}: {first_line!r}")
        # S123 — **the DATELINE is the defect; a woven weekday is the goal.** The first version of
        # this row flagged any date in the opening line, which was right while the fed date was
        # `Tuesday 8 September 2026` and every mention WAS a stamp. Against the lean feed it stopped
        # matching the complaint: "It was a drizzly Tuesday in September." is the date and the
        # weather in concert, which is what was asked for, and it scored as a failure.
        #
        # A stamp is identified by its FIGURES — a day number or a year. We no longer feed either,
        # so any is the model formalising a date it was never given. Both rows are printed: the
        # loose one is an observation, the strict one is the bar.
        if DATE_RE.search(first_sentence) and DATE_FIGURE_RE.search(first_sentence):
            dateline += 1
            print(f"  DATELINE  {name}: {first_sentence!r}")
        # Deduped by the DAY NUMBER, not by the matched string. "On Tuesday, September 8, 2026"
        # matches twice — once on the weekday, once on the month — and counting raw strings called
        # that a two-day trip. The failure this row exists for is Mataró's 8th/9th/10th.
        days = {int(d) for d in (DAY_RE.search(m.group(0)) for m in DATE_RE.finditer(op)) if d
                for d in [d.group(0)]}
        if len(days) >= 2:
            multi_day += 1
            print(f"  MULTI-DAY {name}: days {sorted(days)}")
        if WEATHER_RE.search(op):
            weather_used += 1
        # Keyed on a BULLET, not on the heading. The heading is exactly what S123 moved twice, and
        # a fed-rate that reads 0 because the label was reworded would blame the fetch for an edit.
        if WEATHER_BULLET_RE.search((rec.get("opener_cell") or {}).get("user_message") or ""):
            weather_fed += 1

        for text, where in [(op, "opener")] + [
            (c.get("text") or "", f"clue/{c.get('rung')}")
            for c in rec.get("clue_reveals") or [] if c.get("served")
        ]:
            for m in ENTITY_RE.finditer(text):
                entities.append((name, where, m.group(0), text[max(0, m.start() - 40):m.end() + 40]))

        for g in rec.get("guesses") or []:
            verdict = g.get("verdict") or ""
            band = (g.get("text") or "").split()
            band = band[1] if len(band) > 1 else "?"
            key = (g.get("verdict_rung") or "-", band)
            # An EARNED ADVANCE is not a wrong guess. `matched` is false for it — it is not a
            # bullseye — but the player did clear a rung, and `buildAdvanceMessage` says so in our
            # own deterministic copy: "You've got it — Switzerland!" is true, and scoring it as an
            # affirmation would have this reader report 4 failures on a batch with 2.
            if g.get("advanced_to_rung") is not None:
                continue
            if not g.get("matched"):
                wrong_guesses += 1
                cells[key] = cells.get(key, 0) + 1
                hit = affirms(verdict)
                if hit:
                    affirmed += 1
                    affirm_lines.append((name, key, hit, verdict))
            else:
                km = float(re.search(r"(\d+)km", g.get("text") or "0km").group(1))
                if "exactly" in verdict and km > 5:
                    bad_wins.append((name, km, verdict))
            if re.search(r"\bthey\b|\btheir\b|\bthem\b", verdict, re.I):
                third_person += 1
                tp_lines.append((name, verdict))

    print(f"\n{'=' * 78}\n{games} games on the mask arm · {wrong_guesses} wrong guesses voiced\n")
    def row(label, n, denom, bar):
        ok = "PASS" if (n == 0 if bar == 0 else n * 2 > denom) else "FAIL"
        print(f"  [{ok}] {label:<44} {n} / {denom}")
    row("verdict affirmed a wrong guess", affirmed, wrong_guesses, 0)
    row("opener opened on a DATELINE (day number or year)", dateline, games, 0)
    print(f"         (a date mentioned anywhere in line 1: {date_led} / {games} — an observation,",
          "not a bar: a woven weekday is the goal)")
    row("opener ran to more than one day", multi_day, games, 0)
    row("HTML entity on a player surface", len(entities), games, 0)
    row("win over 5 km claimed 'exactly'", len(bad_wins), games, 0)
    row("weather used in the opener", weather_used, games, 1)
    print(f"         (the weather block was FED in {weather_fed} / {games} — a miss above is only a "
          f"miss where it was fed)")

    for label, rows in [("AFFIRMED", affirm_lines), ("BAD WIN", bad_wins), ("ENTITY", entities)]:
        for r in rows:
            print(f"\n  {label}: {r}")

    print(f"\n  (no bar) verdicts using the third person: {third_person} / "
          f"{sum(cells.values()) + len(bad_wins)}")
    for n, v in tp_lines[:6]:
        print(f"      {n}: {v[:120]}")

    print("\n  (no bar) COVERAGE — wrong guesses by (verdict rung, band). A zero cell is a cell this")
    print("  batch never visited, so a clean row above says nothing about it:")
    for key in sorted(cells):
        print(f"      {key[0]:<8} {key[1]:<10} {cells[key]}")


if __name__ == "__main__":
    main()
