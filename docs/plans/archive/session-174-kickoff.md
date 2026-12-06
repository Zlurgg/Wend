# S174 kickoff: the trial closes into `main` (branch `planned-day` → `main`)

> Last session: [`session-173`](../dev-logs/sessions/session-173-say-the-weather-not-the-number.md). The arc (user, S172): the carried items (**done**),
> then close the trial into `main`, then the agentic probe on its own branch from that `main`, then the clue pass ([`planned-day-trial`](planned-day-trial.md) §8).
> *"We take what we've decided to keep from this branch and the lessons learned"* (user, S172).

## What the trial kept (do not re-derive)

- **Reach** (S164): the opener is fed only the pins a day there could reach, and the far ones go to the clues. Its arm also carries distance +
  plan (S163). **Caveat:** at S167 the user played reach and said *no merge*, *"it's meant to fit any random place"*. S171 kept it as the trial's arm.
- **No figure** (S173): the weather line feeds no temperature. **Kept by the user:** *"you'd just say the weather."*
- **Closed with no arm:** food stops, loops and route logic, masked leaks, how it went and reactions (three nulls), feed-order (fame veto).
- **Carried to watch:** the stock end frame (8 → 15 of 30 under no-figure); `looping` misses real loops (S171).

## The steps

1. **The user decides what reaches `APPLE_DEFAULT`**: reach + no-figure, no-figure alone, or neither (the arms stay OFF and on record).
   Ask; don't assume S167's *no merge* still stands, or that it fell.
2. **Merge `planned-day` into `main`** (`git merge`, no squash: the records cite commits). The arms are already OFF on both.
3. **Apply the default change** if one was chosen. Route it through `armRailsFor` / `APPLE_DEFAULT` only, never Bonsai's (S162). Tests, then
   `tools/test_totals.py`.
4. **Bring in the lessons:** S163–S173's into [`lessons.md`](../notes/lessons.md), and their one-line triggers into
   [`tuning-rules.md`](../notes/tuning-rules.md) (tuning-only) or CLAUDE.md (if they fire outside tuning). Each session file's lessons
   section is the source. Then `settled.md` for the closed questions (route logic, food stops, leaks, recited weather).
5. **The instruments go to [`tools.md`](../notes/tools.md):** `route_rows.py`, `plan_rows.py`, the widened `story_rows` °C counter, `day_beats.py`,
   with what each one is wrong about.
6. **CLAUDE.md:** drop the `planned-day` branching paragraph to one line of history; the live plan returns to
   [`web-game-and-site`](web-game-and-site.md) §0.1.

## After it

The agentic probe: plan it in its own session ([`agentic-day-probe`](agentic-day-probe.md)), on a branch cut from the merged `main`.
