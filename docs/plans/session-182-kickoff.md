# S182 kickoff: build the research pass (branch `agentic-day`, no batch, 0 credits)

> Last session: S181 ran spike A on pass 1 alone, found and fixed two harness defects (schema `.count(3)` under the open line; `where()` at zoom 8
> naming the county), and read: **with the town given, wrong-town stops ~10 of 24 → 0; the food stop is still the defect (0 of 8 named); the open
> count plans one stop, the meal; a free pin with no town plans the region's centre, 150–250 km off.** Record:
> [`session-181`](../dev-logs/sessions/session-181-land-pins-and-spike-a.md). Plan: [`agentic-day-probe`](agentic-day-probe.md) **§1d (the
> research pass), §1f (the order), §1g (S181's read)**. **The user decides any merge.**

## Build (plan §1d Q2–Q4, §1f S182)

1. **Research sessions in `fm-writer`:** one fresh session per planned stop, tools `web_search` + `fetch` only, cap 8, a `@Generable` notes string.
   User line: *"You're going to {stop} in {town} today. Find out what there is to do, see, eat or buy there."* System: *"You are a helpful
   assistant that researches places. Use the tools before you answer."* **{town} = the locality `where()` named** (zoom 10, S181); a pin with
   none gets the region. Every call recorded; describes, never re-plans.
2. **The generator's research switch, OFF:** notes through `capStopDescription` and the debris filter, fed under the stop as *"You found out: …"*;
   names in the notes cleared against the research session's own outputs (invented-in-notes counted); unfound/refused stops counted as a row.
3. **Replay of pass 1 from a record**, so the research arm runs on the no-research arm's exact plans (`fm-writer` already replays; the generator
   sends `replay: null`).
4. **A batch credit ceiling** as a HARNESS FAULT, and check that **a Tavily 429 maps to a HARNESS FAULT** (§1f), never text to the model.
5. **Pass 1 stays three-stop** (S181). Tests pin the §4 wiring for notes; the schema echo pattern (S181) for any new request field.

## Carry, do not act

- **S181's pre-registration had no fewer-stops row**: S183's must guard both directions (more notes ⇒ more invented; fewer ⇒ thin).
- The cap is text, not a stop (1 of 64 plans ran 64 calls past it). Research sessions triple the exposure; record it, don't fix it on one.
- Yemen refuses the three-stop line 4 of 4. The band rule reads admin keys (2 of 4 wrong by eye).

## Not this session

Spike B (S183). The paired n=12. The answer rule / coverage probe (S185). Clues. The guesser-eval (explicit request only).
