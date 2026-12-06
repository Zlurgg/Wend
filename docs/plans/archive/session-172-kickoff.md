# S172 kickoff: the user chooses the next step (branch `planned-day`)

> Last session: [`session-171`](../dev-logs/sessions/session-171-a-recognisable-place-beats-a-realistic-route.md). Nothing touches the main
> docs or `APPLE_DEFAULT` until the user's read merges the trial ([`planned-day-trial`](planned-day-trial.md)). Bonsai's route is untouched.

## What S171 settled (do not re-derive)

- **Feed-order is tried and not merged.** At n=30 it made the day nearer by demoting the pins that made it interesting. Two vetoes tripped
  (fame 12 → 8, interesting day worse 11 vs better 5), and the user's blind read couldn't pick a side.
- **A recognisable place beats a realistic route** (user). Don't buy distance with fame. The only distance failure that vetoes is a beat in
  the wrong town (S165). That's why the plan arm stays unbuilt.
- **The reach arm stays the trial's best** (`seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach`, S164 → S167). It was never merged.
- **The opener's job, in the user's words:** an interesting day out in a mystery place, with a *foothold* to start guessing. Generic stops
  are seasoning. No hardcoded exceptions, and the rubric doesn't try to cover every case.

## Do first: ask the user which, and don't pick for them

1. **Close the planned-day trial.** The user reads the trial's best (reach) against `main`'s `APPLE_DEFAULT` and decides whether it merges.
   The trial's carried items (food-stop drift, back-and-forth loops, the recited °C, the national-museum leak) are in
   [`planned-day-trial`](planned-day-trial.md). The `looping` counter misses real loops (S167, S171), so read loops by eye.
2. **Plan the agentic probe** ([`agentic-day-probe`](agentic-day-probe.md)): drop a pin, let the model fetch what it wants. This is a
   **planning session only**. Decide which branch it runs on with the user, since it isn't part of the planned-day trial.

## Chosen (S172, user): both, in order

1. **The carried items.** Food stops are counted, as days built from generics (a named local place with a local dish is good), in the
   S171 reach corpus before any arm. Recited °C gets an arm. Loops and leaks are accepted and closed. The per-item calls are in
   [`planned-day-trial`](planned-day-trial.md) §8.
2. **Close the trial.** Bring the decisions kept, the instruments and the lessons into `main`.
3. **The agentic probe:** plan it, then build it, on a new branch from the merged `main`.
4. **`main`'s road resumes at the clue pass**, unless the probe changes what the opener is fed.

## Read first

- Whichever doc the user's choice points at. Both are short.
- [`tuning-rules.md`](../notes/tuning-rules.md) only if a prompt, rail, fetch or tool is to change.
