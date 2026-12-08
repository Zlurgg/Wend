# S183 kickoff: the hit counters, `plan-spike` research, spike B (branch `agentic-day`, ~50 credits)

> Last session: S182 built the research pass OFF at 0 credits (`c84c637`): `fm-writer`'s `research` task (echoed), the arm
> `agentic-day-research`, `--replay-plans` (misses, plan and fed text all checked; the frozen context paired), `--credit-ceiling`, Tavily 429 ⇒
> HARNESS FAULT. Then the user asked for search hit rate and an activity heatmap: S181's baseline is **~73% of paid searches fed a stop (84%
> with the town, 67% without)**. Record: [`session-182`](../dev-logs/sessions/session-182-the-research-pass-built-off.md). Plan:
> [`agentic-day-probe`](agentic-day-probe.md) **§1d Q2–Q3 (notes, provenance, laundering), §1h (hit rate)**. **The user decides any merge.**

## Build (0 credits)

1. **`plan-spike` gains research:** after each plan, the research sessions the arm runs (same prompts, town, seeds, debris filter and cap),
   records written beside the plans. Reuse the arm's functions, never a copy (*the wiring is part of the experiment*).
2. **§1h step 2, the hit counter per call, serialised:** empty / failed / fed a stop, per search and fetch, and a hit rate per plan and per
   research session. **Run it over S181's records first and validate it on known answers both ways** before any number is quoted.
3. ~~**§1h step 1, the activity score per pin.**~~ **Dropped (user, S183):** its only reader was the coverage heatmap on free land pins,
   and the probe answers one IF: same anchor, the agentic opener from the place name alone vs main's Apple opener. Clues and free pins wait
   on that answer.

## Spike B (plan + notes, no writer; §1d Q6.2)

- **Fresh anchors** (`draw_anchors.py`), three-stop pass 1, 2 seeds, research on every stop. `--credit-ceiling` set with headroom.
- **Pre-register before the draw, and commit it.** The gate: research turns generic / invented food into named, right-town places, **without
  laundering** (≥ 2 laundered vetoes the provenance claim). **Guard both directions** (S181 had no fewer-stops row): more notes ⇒ more
  invented-in-notes; fewer ⇒ unnoted / thin. **Rows:** *"Unable to find…"* notes fed as findings (seen once in S182's smoke test);
  research refusals (guardrail exposure triples); hit rate per session.

## Carry, do not act

- The cap is text, not a stop (1 of 64 S181 plans ran 63 calls past it). Research triples the exposure.
- Yemen refuses the three-stop line 4 of 4. The band rule reads admin keys (2 of 4 wrong by eye).
- §1h steps 3–4 (the heatmap, the draw filter) belong to S185's coverage probe.
- **The repo is public now** (2026-12-06; pre-snapshot hashes resolve only in `Wend-archive`). Spike B's records hold Tavily
  results and research notes: they stay in the ignored `docs/test-results/`, and the pre-registration commits the rows, never fetched text.
  Author `zlurgg.marq`, no personal address or `/Users/` path in anything committed.

## Not this session

The paired n=12 (S184). The answer rule / coverage probe (S185). Clues. The guesser-eval (explicit request only).
