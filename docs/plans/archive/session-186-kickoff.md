# S186 kickoff: build the MapKit arm OFF: the model plans from the list, the harness fetches the detail (branch `agentic-day`)

> Last session: S185 measured MapKit and ran a spike ([`mapkit-step0`](mapkit-step0.md), [`session-185`](../dev-logs/sessions/session-185-mapkit-step-0.md)).
> Probes in `tools/mapkit-probe/`; raw in the ignored `docs/test-results/session-185/`. **The user decides any merge.**

## Where S185 left it

- **MapKit works from a bare CLI, free, ~50 calls a minute per executable.** Use `MKLocalSearch` ("things to do", "restaurant") with
  `regionPriority = .required`, **not** `MKLocalPointsOfInterestRequest`. 5 km for a town; widen (15 km) when the first search is sparse
  (Bromo: 3 → 25). `MKReverseGeocodingRequest` names a park pin as the park.
- **The spike (S184's planner + the list in the user line):** wrong town 3/12 → **0 of 7**, but **5 of 12 lost to the window**: the
  model looks up every listed place and the text cap doesn't stop it.
- **Licensing is parked** (user): see if it works first.

## The build (the user's shape, S185)

1. **MapKit pre-fetch in `fm-writer`** (Swift, same process as pass 1): reverse geocode + two searches + the wider retry, as a recorded
   call so replay and the record keep it. A throttle is a HARNESS FAULT, never text to the model.
2. **Pass 1 plans from the list with no lookup tools** (`DayOut`, three stops, one to eat or drink). The list in the user line,
   name + category + km + direction. The caller (Kotlin) owns the prompt lines and every number.
3. **The harness fetches each chosen stop's detail** (Wikipedia first, as main does; a web lookup only if that misses) and feeds it as
   the stop's text. **No distance or figure reaches pass 2** (S173); the planner's `what` is checked for figures before it is fed.
4. **Pass 2:** main's writer, unchanged. Read [`tuning-rules`](../notes/tuning-rules.md) whole before writing the prompt line.

## Pre-register before the batch (kickoff S185's rows, plus the spike's)

- **Primary:** wrong-town vetoes ≤ 1/12, paired with main on a fresh n=12, same frozen context.
- **Guards:** recognisable stops named; food stop present; **games lost** (the spike's failure); cost per game; **a figure in the opener**.
- **Position row:** which list slots the plan came from (MapKit's order is relevance; S163/S169 say the model takes the top).
- **Readers:** the user's, plus fresh blind subagents per read (vary the model); split the read by the variable (S184).

## Not this session

Clues. The research pass. Free land pins. Opening hours / a time-sized day. The guesser-eval (explicit request only). Licensing.
