# S170 kickoff — choose the arm, then build it OFF (branch `planned-day`)

> **On branch `planned-day`.** Plan: [`structured-day-plan`](structured-day-plan.md) (§7, §8). Last session:
> [`session-169`](../dev-logs/sessions/session-169-the-order-plans-the-day.md), whose read is
> [`session-169-position-probe`](session-169-position-probe.md). Nothing touches the main docs or `APPLE_DEFAULT`. Bonsai's route is untouched.

## What S169 found (do not re-derive)

- **Apple's plan call takes the top of the list:** item overlap across a shuffle 0.75 of 3 (chance 0.58), and 7 of 12 shuffled plans were
  exactly `S1, S2, S3`. The pre-registered verdict is MIXED, and the habit is the top slot.
- **Structured calls are deterministic on content**, once compared on sorted-key JSON (`fm-writer`'s `text`).
- **The fact row measures copying**, and **pins have no coordinates in the record**.

## The decision, the user's, at the start

1. **Feed-order only (recommended).** If the top of the list is the plan, sort the list. Build §8's sort (bands by `stopDistanceWords`, near-pins
   by sitelinks first within a band, coordinate-less items after; within each block, headings kept) as an `ArmRails` flag, OFF, on top of
   `…-distanceplan-reach`. Then run a **paired n=12 steer on a fresh draw: reach vs feed-order**, rows from §7 (`far`, the went beats,
   length, recitation, pinless mush, fame of named stops, the leak veto), with the numbers pre-registered before the batch.
2. **The plan arm as designed**, which first needs pin lat/lng serialised in `near_pins`, a fact row with a length or *consequence* term,
   `AppleNarrator`'s schema path and the host↔sim byte-check (plan §9 steps 2 and 4). That's a session of build before any batch.

## Read first

- [`session-169-position-probe`](session-169-position-probe.md), whole.
- [`tuning-rules.md`](../notes/tuning-rules.md), whole (it fires on `OpenerSlice.kt`, `Prompts.kt` and `ArmRails.kt`).
- `structured-day-plan` §7 and §8.

## Carried

The list in [`session-169`](../dev-logs/sessions/session-169-the-order-plans-the-day.md) §Carried.
