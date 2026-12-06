# S172 — the carried items, closed but one: no generic-built days, loops and leaks accepted, °C gets an arm (2026-11-30, branch `planned-day`)

> Kickoff: [`session-172-kickoff`](../../plans/archive/session-172-kickoff.md). Plan: [`planned-day-trial`](../../plans/planned-day-trial.md) §8.
>
> **Done:**
> - **The user set the order of the next arc:** the trial's carried items, then the close (bring the kept decisions and the lessons into
>   `main`), then the agentic probe planned and built on its own branch from the merged `main`, then `main`'s clue pass. The clue pass waits
>   unless the probe changes what the opener is fed.
> - **The user's call on each carried item.** Food stops are re-defined. Loops and leaks are accepted and closed. °C is the one fix.
> - **The generic-stop count on the S171 reach corpus (n=30, by eye, no batch): 0 of 30 days are built from generics.** Closed, no arm.
> - **Found that the °C counter misses spelled-out temperatures** (Rétság's *"one degree"*): 3 by eye against the counter's 2.
>
> **Commits:** `2ae0362` (the calls, the kickoff's order, the count), and this close.
> **Tests: none ran this session (no code).** Per `tools/test_totals.py`, the latest are S170's (`2026-11-26 19:45–19:46`): **952**
> (29 `androidApp` + 923 Android-host), **908 Native, 906 JVM, 15 `generator`**, **js 129** (`2026-11-25 11:54`, S165).
>
> Next: [`session-173-kickoff`](../../plans/session-173-kickoff.md): the °C arm.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"give me a summary of our next sessions · our current goal + the plan we have to reach it"* | the demo road (§0.1 of `web-game-and-site`), the trial so far, S172's choice |
| 2 | *"lets do the items you mention that are still open in the trial · at that point we decide and close (merging back in what we want to take) · then plan and imp the agentic probe (separate branch from newly merged main same as this trial) · then main road starts at the clue pass (unless the agentic probe radically alters our findings)"* | the arc's order, written into the kickoff and the plan |
| 3 | *"a good food stop is a named place with a local dish, a generic is going to a global chain … we can't build a whole day around going to generics — the items need to fit the narrative"* | the food-stop row re-defined, counted (§2) |
| 4 | *"its not important that it makes logical sense … the model didn't prove able to do this all it did was limit our stops"* | confirmed against S169/S171; loops and route logic closed (§1) |
| 5 | *"temp recited clear fix agree"* | the °C arm, S173 |
| 6 | *"leaks are masked — I think thats fine, these are usually good clues we just don't want to give the place name for free"* | leaks closed (§1) |
| 7 | *"I meant by that we take what we've decided to keep from this branch and the lessons learned"* | the close carries decisions, instruments and lessons, not only a default flip |

## 1 · The calls

- **Food stops.** The S163 "drift" was a rise in food stops. The user's defect is narrower: a day built out of generics (a global chain
  serving global food) that carries no place. A named local place with a local dish is good material, both story and clue.
- **Loops and route logic: accepted.** The user's read was right. The plan arm was never built, and S169 showed the model plans by taking
  the feed's top slots. Feed-order bought nearness by demoting the distinctive pins (S171). So routing only ever limited the stops. The only
  distance veto left is a beat in the wrong town, and that's now reach's only job.
- **Leaks: accepted.** They're masked on the page. The fame that remains is good clue material (*derive, don't hand*).
- **°C: the one fix**, an arm on top of reach.

## 2 · The count

The served opener (`loop_trimmed_opener_text` or the picked attempt) of every reach game in `session-171/confirm/control/`, read whole,
with no list of chains ([`food-stops-read`](../../test-results/session-172/food-stops-read.md)):

| tier | n |
|---|---|
| day built from generics | **0** |
| one chain or generic-outlet stop (Rétság's Coop, Bonn's Basic, Tagbilaran's mall) | 3, each beside ≥ 3 place-specific stops |
| generic product at a named local place | ~11 |
| a local dish, product or craft that is itself a clue | ~10 |

**Closed, no arm** (the rule set before the count: an arm only if frequent). One reader, unblinded, one draw, and reach only.

## 3 · The °C counter gap

`story_rows.TICS["°C"]` is `\d+\s?°C`. Rétság's *"The air was cold, one degree"* passes it. The figure enters through the fed weather line
(`- 9°C now`), next to an existing *"not recited"* instruction. Both facts go to S173, which widens the counter first.
