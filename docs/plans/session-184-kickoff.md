# S184 kickoff: the paired n=12 — agentic openers vs main's (branch `agentic-day`, ~70 credits)

> Last session: S183 built the hit counter, `plan-spike` research and `wend-gen stop-distance`, then ran **a look** in place of spike B:
> 4 fresh anchors, agentic vs control. **Agentic openers can be built** (~5 credits a game); a timed-out town lookup and the town planned as
> a stop were fixed (`9600c4d`), and run 2 had every plan in the right city. Record: [`session-183`](../dev-logs/sessions/session-183-the-look.md).
> Plan: [`agentic-day-probe`](agentic-day-probe.md) **§1j** (the look, the distance row, where it goes if it works). **The user decides any merge.**

## The question (user, S183)

**One IF:** on the same anchors, can the agentic arm (pass 1 plans from the place name alone with its own web search, research per stop,
then main's writer) make openers as good as main's Apple design? Clues, free land pins and the coverage probe wait on the answer.

## The run

1. **Fresh draw, n=12**: `wend-gen --arm agentic-day --n 12 --credit-ceiling 40 --out …/agentic` (it writes `ab-anchors.json`).
2. **Research on the same plans**: `--arm agentic-day-research --anchors <1's list> --replay-plans <1's dir> --credit-ceiling 80`.
3. **The control**: first copy 1's `itinerary-context.json` into the control's `--out`, then `--arm
   seeded-default-joined-past-trim-onway-onefigure-nofigure --anchors <1's list>` (0 credits). **Without the copy it fetches live**, so weather
   and pins drift from the agentic arms: S183's look did exactly that (its control's context differs). Only `--replay-plans` copies it itself.
4. `wend-gen hit-count` and `wend-gen stop-distance` over 1 and 2. Build `fm-writer` from the same commit (the stop guide changed at S183).

## The read

- **The user's blind read decides**: opener pairs (main vs agentic, and agentic vs agentic + research), shuffled, labels hidden.
- **Rows beside it (counted, not gates):** games lost (and why: `WHERE LOOKUP FAILED`, refusals, replay mismatches); a beat in the wrong
  town or country (Victoria, S183) — the one veto the user has named; **defined (user, S184): a separately named destination far
  enough away that pinning it misses the anchor (Provins from Paris); a neighbour inside the area is flavour (Zihuatanejo from Ixtapa)**; plans with no food stop; towns as stops (should be 0); laundering
  by eye (an invented stop written as real); *"Unable to find…"* notes fed as findings; a street address recited in an opener (the user's
  trigger for a debris rule); hit rate (`hit_rate`: a replayed pass 1 carries no credits); stop distances (unresolved ≠ invented).

## Carry, do not act

- The cap is text, not a stop. Yemen refuses the three-stop line. The band rule reads admin keys.
- `plan-spike` calls the geocoder without the S183 lookup retry.
- **The repo is public**: records hold Tavily results and stay in the ignored `docs/test-results/`; commit counts and rows, never fetched text.

## Not this session

Clues. Free land pins / the coverage probe. MapKit. The planner app (`planner-feasibility`). The guesser-eval (explicit request only).
