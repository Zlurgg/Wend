# S190 kickoff: build `agentic-seam` (branch `agentic-day`)

> S189 ran pin variety's model batch (stays OFF: overlap 0.38 → 0.25, the story read to the fixed pin 7–5 and 9–3), wrote the branch
> up ([`agentic-day-findings`](../notes/agentic-day-findings.md)) and, with the user, planned its merge.

## The work

**Read [`agentic-seam`](agentic-seam.md) whole first** — the user's four decisions, what the code holds today, and the order:

0. The baseline and **the differential on S189's frozen inputs**, before any code changes (check the before-run against S189's own
   records first).
1. Drop `agentic-day`, `agentic-day-research`, `agentic-open-planner` and their code, `plan-spike`, `hit-count`.
2. One `DayFeed` seam; `GameSession` takes one `dayFeed`; the place source shaped for a second platform.
3. Verify after each step (suites, the differential, the MapKit smoke); adversarial review.
4. Docs. **The fast-forward to `main` and any push are the user's call.**

Plan mode for the refactor (multi-file, `GameSession`).

## Not this session

Building an Android place source or an in-app MapKit source. Any default change. Pin variety. The guesser-eval (explicit request only).
