# S173 kickoff: the °C arm (branch `planned-day`)

> Last session: [`session-172`](../dev-logs/sessions/session-172-the-carried-items-closed-but-one.md). The arc (user, S172): the carried items,
> then close the trial into `main`, then the agentic probe on its own branch, then the clue pass ([`planned-day-trial`](planned-day-trial.md) §8).
> Nothing touches the main docs or `APPLE_DEFAULT` until the close. Bonsai's route is untouched.

## What S172 settled (do not re-derive)

- **Food stops: closed, no arm.** 0 of 30 reach days are built from generics. The defect is a day made of global-chain stops, and a named
  local place with a local dish is good.
- **Loops and route logic: accepted.** **Leaks: accepted** (masked; the fame left is clue material).
- **°C is the last carried item**, and the only one with an arm.

## The steps

1. **Read [`tuning-rules.md`](../notes/tuning-rules.md) whole.** This arm changes the prompt.
2. **Find where the figure enters.** Check the code before the data. The opener's user message carries the weather as `- 9°C now` beside
   *"Let the weather be something you felt at one stop, not recited."* So the instruction is already there, and the number is fed.
3. **Widen the counter** (`story_rows.TICS["°C"]`, `\d+\s?°C` today). It must catch spelled-out temperatures (Rétság's *"one degree"*),
   validated both ways on known answers: the 3 reach cases by eye (Hot Springs, Dehradun, Rétság) fire, and openers with no figure don't.
   Re-read reach's baseline on the S171 corpus with it (3 by eye, no batch).
4. **Build the arm OFF on top of reach** (`seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach`). The likely lever is the
   fed figure, not more instruction. *Removal establishes cause* (memory): dropping the number from the weather line is the cleanest test.
   Choose the arm only after step 2.
5. **Pre-register before any batch:** the row it should move (°C) and the row it could buy its win with (weather vanishing from the day,
   thinner beats, `named`, length). The vetoes are S171's (fame, foothold, interesting day, wrong town, leak, health).
6. **A paired n=12 steer on a fresh draw**, then n≈30 if it steers. Read openers by eye as well as by counter.

## After it

**The trial closes** (S174 or later): the decisions kept (reach plus °C if it earns it), the instruments (`route_rows.py`, the widened
counter) and the lessons go into `main`, with the user's read deciding the default. Then the agentic probe: plan it, then build it.
