# S112 — the pre-registered read, written before any rail arm was looked at

Written after `arm-baseline-bonsai-cap-400` and a partial `arm-baseline`, and **before a single
non-baseline arm had produced a record.** The point of writing it down is that a subtraction which
moves nothing must be reported as moving nothing ([[feedback-removal-establishes-cause]] applies
symmetrically: a removal the read does not earn goes back).

## The method, and why it is not the usual one

Every Bonsai arm has to clear a **~20pp noise floor at n=10** ([[feedback-verify-the-control-is-held]])
because two draws of ten anchors differ by that much on their own. **This arm does not have that
problem.** Apple's backend is seedless and `sampling: .greedy`, so the same prompt returns the same
bytes — verified in S111 across 3 anchors and 7 attempts, and again here across separate process
launches (Awashima 286 chars, Boston/East Boston 668, Walt Disney World 522, identical each time).

So these are **20 place-matched pairs**, not two samples. There is no between-draw variance to clear
and a single anchor flipping is attributable. What replaces the noise floor is a different question:
*is the difference mechanistically explicable*, not *is it bigger than 20pp*.

**The one thing not matched** is the live weather block, fetched per run and moving with the real date
and temperature. A few tokens at the end of the message. Named here rather than discovered later.

## The control that has to pass first

**`no-retries` must be 20/20 byte-identical to `baseline`.** The retries vary only the seed
(`seedBase + n`), and a seedless greedy backend cannot use it. If even one anchor differs, the
determinism claim is false and every other row on the page is unreadable — read this row first.

## Baseline, on these 20 anchors

Measured under Bonsai's 400-token cap. The rows the cap touches are marked, because the definitive
run uses `headroomCap`.

| row | baseline (n=20) |
|---|---|
| games that RUN | **20/20** |
| openers leaking | **7/20 = 35%** |
| `ends_clean` | 17/20 — *cap-affected* |
| words, median | 166.5 — *cap-affected* |
| fed items named, median | 2.0 |

The leak rate is the one to hold on to: **35%**, against S111's 3/8 = 37.5% and S98's **pre-rail**
Bonsai baseline of **4/10 = 40%**. Three independent measurements agreeing that the leak rails do
nothing on this model.

## What each arm is allowed to move

| arm | the one change | pre-registered expectation |
|---|---|---|
| **`no-retries`** | viability + leak + clue retries off | **nothing moves**, 20/20 identical text. Cost falls: ~30 generations → 20. |
| **`ban-plain`** | the ban loses its list of nouns | S92 measured this inert on Bonsai (31% → 25% invented artefacts, n=20 vs a 100-record corpus). Expect **inert here too**; the interesting outcome is if invention *falls*, which would mean the list is a vocabulary handout on this model. **Not** expected to move the leak row. |
| **`no-short-note`** | the *"a few short lines… never long and embroidered"* paragraph | **The one arm with a real prediction, and it points the WRONG way for the subtract thesis.** Legian already wrote **8,515 chars** under `headroomCap` with the paragraph present. Removing the only anti-length rail should produce **more and longer runaways**, and if it does, the S70 framing is load-bearing on this model too and goes straight back. |
| **`no-scoping`** | the first "Rules, obey exactly" bullet | Built for a bind in the DATA (18% of fed descriptions carry a town phrase, S85), which exists on this arm too. **Expect the leak row to rise, or nothing.** Most expensive to justify, so it goes last. |
| **`minimal`** | every rail at once | **A bracket, not an arm.** It cannot attribute anything. If the maximal subtraction moves nothing, the one-at-a-time arms are measuring inside noise and the answer is *"the rails are inert in both directions on this model"*. If it moves a lot, it says how much there is to find. |

## Rows that CANNOT be read off these batches

An opener-only replay generates no clues, so **every recitation row in the kickoff's table is
unmeasurable here** — *recitation longest 40w*, *clues lifting ≥6w 9/31*. They need a ladder batch.
Saying so in advance, because a table with those rows silently blank is how a denominator moves
without anyone noticing (S98).

## The finding that would kill the session's premise

If **`minimal` leaks at the same 35%**, then the rails are inert in both directions: adding them did
nothing for Apple and removing them does nothing either. The leak would then be a property of the
**model** under this feed, and the fix is neither porting nor subtracting — it is the feed or the
game. That is a legitimate and useful answer, and it is the one to state plainly if the numbers say
it.
