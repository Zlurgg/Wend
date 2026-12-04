# S181 kickoff: the land-pin drawer and spike A, pass 1 only (branch `agentic-day`)

> Last session: S180 planned the research pass and the user widened the probe to **more places** (any pin on land) and **more stops** (an open
> count). **Read [`agentic-day-probe`](agentic-day-probe.md) §1d–§1f first** (§1f is the order and supersedes §1e's). Record:
> [`session-180`](../dev-logs/sessions/session-180-pass-one-and-the-open-map.md). **The user decides any merge.**

## Why this comes before the research build (§1f)

Two pass-1 questions decide what research costs and what its prompt says, and both run on the **existing** web planner:
the **stop count** (three vs open) and **how a pin no article covers behaves** (what town it plans in, whether it finds anything).

## Build (small)

1. **Land-pin drawer:** random point ⇒ **offline land mask first** (oceans rejected locally, counted) ⇒ the game's own geocoder at its courtesy
   delay (Nominatim 1/s, S115) ⇒ empty results rejected and counted. Drawn, never picked. Record the population band (city / town / rural /
   remote) by a rule fixed **before** the draw.
2. **The open-count request:** *"Plan me a day out at {lat}, {lng} for today, {weekday} {date}, with somewhere to eat or drink."* It sits
   beside the three-stop prompt as built. Nothing else changes (system line, tools, cap 8, `where()`, weather).

## Spike A (~45 credits)

4 fresh drawn anchors (`draw_anchors.py`) + 4 land pins × 2 seeds × {3-stop, open} = **32 plans, pass 1 only, no writer.** Read per stop, by
eye, against the anchor: **real & right town / real elsewhere / invented / generic**; fame; food stop named; **stop count** on the open prompt.
Plus the **`where()` count** (the locality at the jittered pin ≠ the anchor's town, how often) on the records, deterministically.
Credits, calls and tokens per plan reported. **Pre-register before the run:** what an open count would have to show to be chosen over
three (e.g. invented/generic stops not up, story-able stop count), and the row it could buy its win with (more stops ⇒ more invented ones).

## Not this session

The research pass (S182). The writer. The paired n=12. Clues. Tools on the writer. The guesser-eval (explicit request only).
