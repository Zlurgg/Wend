# S171 kickoff — finish the feed-order batch, then read it (branch `planned-day`)

> **On branch `planned-day`.** Last session: [`session-170`](../../dev-logs/sessions/session-170-the-sort-built-the-batch-paused.md).
> **The pre-registration, the exact run commands and the handover are in [`session-170-feed-order`](../session-170-feed-order.md). Read it
> whole first.** Nothing touches the main docs or `APPLE_DEFAULT`. Bonsai's route is untouched.

## What S170 settled (do not re-derive)

- **The user chose feed-order only.** The plan arm stays unbuilt.
- **The arm is built, tested and OFF:** `seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-feedorder`. It goes through
  `GameSession`.
- **`route_rows.py`'s `top3` now reads slots from the fed `user_message`,** validated both ways.
- **The rows and thresholds are fixed and committed** (`75f8579`). Don't move them after seeing the batch.

## Do, in order

1. **Count the records** in `docs/test-results/session-170/feedorder/{control,feedorder}/`. At the close, control was at 11 of 12 and
   feed-order hadn't started. **If either arm is short of 12, delete the folder and re-run both** (handover step 3). Never top up a draw.
2. **The wiring check, then the counters, then the full side-by-side read** of all 12 pairs. Read
   [`reading-results.md`](../../notes/reading-results.md) before concluding.
3. **Watch hardest: the fame veto and the co-op opener.** Pins in the top 3 of the feed fell 20 → 5 before any model ran.
4. **If it steers well:** a paired n≈30 on a fresh draw, read blind by the user (S167's pages method). **If a veto trips:** record it, and the
   user decides between the plan arm and closing the trial.

## Read first

- [`session-170-feed-order`](../session-170-feed-order.md), whole.
- [`tuning-rules.md`](../../notes/tuning-rules.md), only if a prompt, rail or feed is to change. Reading a batch doesn't need it.
