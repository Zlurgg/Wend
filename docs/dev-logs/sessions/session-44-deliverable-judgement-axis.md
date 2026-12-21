### Session 44 — deliverable fold-in: the judgement axis (S41–S43) into Parts 1 & 2

**No code, no device run — a writing/synthesis session (roadmap step A).** The S41–S43 breakpoint
findings (constrained live Q&A, Q&A-dropped/voice-not-referee, 20Q referee) landed after the
deliverable's Parts 1–3 were drafted (S19–S20), so three sessions of fresh evidence weren't in the
map. This session folds them in. Target: [`part-2-breakpoint-map`](../../deliverable/archive/part-2-breakpoint-map.md)
+ [`part-1-methodology`](../../deliverable/part-1-methodology.md).

#### The framing call — a new *capability axis*, not another A1 weakness

The existing map characterises A1 as a **narrator** (reliability, variety, facts). S41–S43 are about
the model as a **referee** — a different operation with a sharper, differently-shaped breakpoint. So
it goes in as its own axis, **orthogonal to the tier ladder** (like the C data axis), not as a fourth
A1 "where it stops" bullet. The unifying through-line that makes three probes one finding: **judgement
is data; the model is the voice** — the constrained-RAG discipline (#2) extended from *facts* to
*verdicts*.

#### Part 2 — new section "The judgement axis — generation is not refereeing (measured at A1)"

Placed after the C section, before A1→A2. Walks the three measured findings with evidence grades:
- **A1 voices a constrained answer (S41):** free-form Q&A grounded on retrieved material is honest
  single-call at E2B (deterministic location pre-filter + one grounded call + a shrug nudge; the
  planned gate was the wrong mechanism). A voice task, and A1 does voice.
- **Refereeing breaks — three located limits (S42–S43):** (1) geography/guess-closeness — *cannot
  judge* (confabulates, plays along, argues when corrected) → verdict must be deterministic code; (2)
  withholding a location in its own context — *cannot* (salience leak) → deterministic where-router;
  (3) bounded yes/no (S43 20Q) — **works with a specific break**: DIRECT+INFERENTIAL hold ~95% with
  RAG even on unfamiliar entities (fetch load-bearing), COMPARATIVE collapses to coin-flip (RAG
  doesn't help), honest abstention degrades and **RAG makes it worse** (over-reads the article); 7%
  lie rate on obscure entities.
- **Tier implication — a B1/B2 breakpoint, and #20 again:** the axis splits on whether the judgement
  reduces to a computation (guess-match / haversine / category lookup → *stay in code at A1, model as
  voice*) vs is irreducibly open-ended reasoning (arbitrary comparison, open abstention, un-metricable
  closeness → *A1 ceiling → B1/B2, or design it out*). "You move up a tier for reasoning, not
  reliability — and refereeing is reasoning."
- **Evidence grade: measured** (three on-device E2B probes); untested above A1 — and an early signal
  (S33 AFM naming the place outright, #21) suggests *withholding* may get harder with fluency, a
  hypothesis for the same B2 probe (Probe 1f) Part 3 pre-registers.

Also updated: the "honestly uneven" intro (judgement axis added to the measured list; dropped the
stale "18 sessions"), the "map in one read" table (a new **A1 refereeing** row), and the closing
thesis (folds refereeing into "move up for reasoning" + states the judgement-is-data rule).

#### Part 1 — the methodology addition

A new architectural-patterns bullet after the lens-viability gate (#18), which the S43 finding
*refines*: **judgement is data; the model is the voice — compute open-ended verdicts, don't ask for
them.** The gate works because it is a *bounded* judgement (yes/no over the menu in hand) and the
model is a reliable *voice* for a handed verdict; it is not a reliable *source* of an open-ended one.
Also refined the "one floor" section — the levers supply *bounded* judgement (viability gates;
verdicts the model only voices), **not** open-ended judgement (compute it or move up a tier), kept
distinct from the range floor (the Path-2/3 hinge).

#### Verdict + next

The deliverable now carries the judgement axis end-to-end (methodology principle → breakpoint-map
section → summary table → thesis). Per the agreed roadmap, next is **plan C** (the graded
country→region→town guess ladder + deterministic closeness — which this axis directly motivates:
S42/S43 settle that the closeness verdict must be code, the model only voices it), then build C, then
plan+build D (iOS/PCC). See [[e2b-voice-not-referee]], [[project-clue-gate-principle]], #2, #20, #21.
