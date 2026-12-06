# S164 kickoff — the planned-day trial, step 1: far pins to the clues

> **On branch `planned-day`** (`git switch planned-day`; said out loud in [`session-roadmap`](session-roadmap.md) at S163). The trial
> and its sequence: [`planned-day-trial`](planned-day-trial.md). Last session:
> [`session-163`](../dev-logs/sessions/session-163-the-route-probe-and-the-distance-arm.md). **Nothing here touches the main docs or
> `APPLE_DEFAULT`.**

## The one step

The user (S163): *"we can use the famous landmarks for clues · treat clues and other things to see that don't have to fall into the
openers day … rather than part of the opener we serve."* So: **the opener's pin feed keeps only the pins a day there could reach; the far
pins go to the clue reserve**, where the clue rungs can use them as they always have.

- **The mechanism exists:** `splitOpenerPins` (`OpenerPins.kt`) divides the ranked pins between the opener and `reservedForClues`
  (surplus above `OPENER_MIN_PINS`, best-first by sitelinks, capped at `CLUE_RESERVED_PINS = 3`). The arm splits on **distance**
  instead: pins beyond the distance arm's *further out* edge (`STOP_FURTHER_KM`, 6 km) go to the clues. Read `OpenerPins.kt`'s KDoc for
  why the reserve is pins-only and what the cap protects before changing it.
- **S117's tuning rule says the same thing from the other side:** *near-pins are right as CLUES and wrong as lunch stops ⇒ fix the
  FRAMING, never the supply.* This moves supply between surfaces; it fetches nothing new and drops nothing.
- **Build it OFF** as an arm on top of `…-onefigure-distanceplan` (the trial's current best), derived from it so it cannot drift.

## Open questions to settle before building (write the answers in the pre-registration)

1. **The cap.** A far pin moved to the clues competes with the reserve's existing 3. Raise the cap, or let distance take precedence?
2. **A game with no near pin:** the opener then gets no pin at all; S88 measured pins as where the recognisable landmark comes from.
   Is that the mush veto's case, and how often is it (count on S163's records first — *a deterministic transform needs no batch*)?
3. **The clue side:** does a far famous pin make a good TOWN clue, or is it a leak at that rung (*a leak is relative to the rung the
   player has resolved*, S121)? Read where the reserved pins land in S163's clue records.

## Pre-register, then run

- **Control:** `…-onefigure-distanceplan`. **Arm:** it + the distance split. Paired n=30, fresh draw.
- **Rows:** `far` (should fall further toward 0), pins named in the opener (falls by construction: read it, don't veto on it),
  **clue rows** (do the far pins appear in clues, and do those clues leak or read as recitation?), the S163 vetoes (leaks, thin,
  `named`, `ends_clean`, words, tense), and the trial's four-part read.
- `tools/route_rows.py` for the opener; `post_batch_check.py` and the clue read for the ladder.

## Carried

- The S163 leak-veto question (national museums surfacing once the opener is local), the food-stop drift, back-and-forth loops,
  recited temperatures: watch them in this batch's read.
- From the S163 kickoff, still open on `main`: the clue-half arm, the app's paragraphing on a phone, `post_batch_check.py`'s *Siam* false
  fail, the stale `ArmRails.kt:1014` comment. **More interaction** (S162's preamble / clue intro) is unstarted, on `main`'s line.
