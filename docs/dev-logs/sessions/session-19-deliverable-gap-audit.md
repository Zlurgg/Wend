### Session 19 — Deliverable gap-audit: write now, pilot is the pre-registered open branch

**Planning session, no code, no measurement.** Executed Option A from the
[`session-19-audit-vs-pilot`](../../handovers/session-19-audit-vs-pilot.md) fork (the
direction the user picked at S18 close): audit what the Path-2 deliverable needs vs what
the docs already contain, and decide whether the honest answer is *write-it-now* or
*run the controllability pilot first* because it would change the answer. Output:
[`docs/plans/deliverable-gap-audit.md`](../../plans/deliverable-gap-audit.md).

#### What the audit found

Decomposed the Path-2 deliverable into four components — methodology (C1), breakpoint
map (C2), evidence (C3), future-product planning doc (C4) — and classified each against
the source docs (`methodology-principles.md`, `data-enrichment-direction.md`,
`manufacturer-hosted-tiers.md`, `on-device-ai-notes.md`, `investigation.md`).

- **C1 methodology — HAVE** (24 principles + process nucleus mature; gap is *synthesis
  shape*, not evidence).
- **C2 breakpoint map — PARTIAL**: the **A1 floor** and the **C data-enrichment lever**
  are measured and solid; **A1→A2** is inference-only (Probe 10, device-gated),
  **A1→B1 (Q4)** is single-anchor (Probe 5i; #20/#21 provisional), **B2 verified-private
  cloud** is named-but-un-probed (emerged mid-investigation, never in scope).
- **C3 evidence — HAVE for A1+C**, qualified for the rest; Q5 GPU **latency unmeasured**
  (the one empty section).
- **C4 planning doc — PARTIAL**: the v1=A2+C call rests on the unmeasured A2 inference.

#### The decision (the load-bearing output)

**Write the deliverable now.** Applied the handover's strict test to each gap — *does
closing it change the **conclusion**, or only **confidence/scope**?* Five of six gaps are
confidence/scope gaps → written as honestly-qualified claims (which is exactly what a
breakpoint map is *for* — name the tiers, qualify the evidence, don't measure every
cell). Only two gaps are worth any build:

1. **Q5 GPU latency** — the one cheap build: a single run on the in-hand CPH2581, fills
   the empty "Performance numbers" section, closes the last RQ deliverable. Doesn't block
   writing.
2. **The controllability pilot** — the *only* conclusion-changing gap (it resolves whether
   the stock-beat variety floor is a fundamental E2B limit or crossable by distillation —
   the Path-2/3 hinge). **But it is not a write-blocker:** the pilot design doc *is* the
   pre-registration of that open branch, so the deliverable can state it as a named,
   designed, not-yet-run experiment. Running it before writing would *extend* the very
   drift the handover named (deferring the writeup while extending instruments). So: write
   first; the pilot is the **top-ranked follow-on**, slotted into the deliverable's Part 3
   as its own pre-registered Path-3 branch — first in the queue, not deferred indefinitely.

Corollary: this **supersedes thread B's premise** (V5 form-rotation patches variety
*around* the stock model; the pilot fixes the model) — so no session should be spent on B;
if the variety floor is attacked, the pilot is the better-aimed thread.

#### Deliverable outline produced

Three linked artifacts (or one doc, three parts): **Part 1 methodology** (process nucleus
+ the 24 principles organised by lever and by the evaluation-hygiene backbone #14/#23/#24/#25),
**Part 2 breakpoint map** (A1/A2/B2/B1 + C, each with its honest evidence qualifier),
**Part 3 future-product planning doc** (A2+C recommendation + the pre-registered pilot
branch + what transfers A1→A2 + the iOS-platform flag). Recommended next-action order:
Q5 run (optional, self-contained) → write Part 1 → Part 2 → Part 3 → then the pilot if
appetite. Per [[feedback-session-separation]] each part is its own fresh session; this
audit leaves the outline ready and does not start the writing.

#### Methodology

- Applied **#23** in spirit (don't over-weight one thread): the pilot's conclusion-changing
  value is real but doesn't license skipping the write — the design doc already carries the
  pre-registration.
- The audit itself is the answer to the handover's question; the verdict (write-now) is the
  exit from the "instrument-building drift."

#### Verification

No code, no build, no tests (planning + reading). Verification is the audit doc's internal
consistency with the four source docs it classifies + the handover's stated decision
criterion. Inputs read in full this session: the S19 handover, the controllability-pilot
plan, all 24 methodology principles, and `manufacturer-hosted-tiers.md`.

#### Part 1 drafted this session (user elected to continue)

The audit's recommendation was *leave the outline ready, write in a fresh session* —
but the user chose to start **Part 1 (methodology)** immediately, and the audit context
(all 24 principles fresh) directly served it. Drafted
[`docs/deliverable/part-1-methodology.md`](../../deliverable/part-1-methodology.md) — a
standalone Path-1 methodology synthesis: the problem class, the 8-step process nucleus
(each step tied to the principle that earned it), the four-lever leverage hierarchy
(framework > sampler-variance > constrained-RAG > direct-suppression) with the reflex-pool
finding underneath, the evaluation-hygiene backbone (#14/#23/#24/#25), the architectural
patterns (two-stage opener #17, lens gate #18, purpose-framing #19, separate-task system
instructions #13, persona-orthogonality #4/#12, scorer-measures #22), and an honest "the
one floor the framework cannot cross" section that hands off to the Part-2/3 controllability
hinge. Every `#N` citation + figure cross-checked against `methodology-principles.md`. New
`docs/deliverable/` directory holds the three parts as the investigation's actual output,
distinct from working notes.

#### Q5 GPU-vs-CPU latency run done this session (the audit's one cheap build) — thread A closed

The device came to hand, so the one build the audit flagged got done. Measured on the
**CPH2581 (SD8 Gen 3)**, GPU (Adreno/OpenCL) vs CPU+XNNPACK, same 24-cell two-stage
opener workload on one install (Reload-on-CPU harness button + `forceCpu` added this
session; load-time logging added to `tryLoad`):

| Stage | GPU median | CPU median | GPU speedup |
|---|---|---|---|
| Planner (prefill-heavy) | 1.27 s | 10.53 s | **8.3×** |
| Writer (decode-heavy, ~214 w) | 12.83 s | 28.19 s | **2.2×** |
| **Per-opener** | **14.3 s** | **38.0 s** | **2.66×** |

The **GPU win concentrates in prefill (8.3×) over decode (2.2×)** — textbook on-device
shape (prefill = parallel matmul over the long constrained-RAG menu; decode =
sequential, bandwidth-bound). Writer decode ≈22 tok/s GPU vs ≈10 tok/s CPU (words/sec
proxy ×1.3 — `BenchmarkInfo` unavailable in 0.12.0). Warm GPU load ≈3.85 s (CPU load
not captured — secondary, buried by batch log spam, not worth re-chasing per the user).
Closes the last open RQ deliverable (Q5) and roadmap thread A. Data:
[`session-19-q5-gpu-cpu-latency`](../../test-results/session-19-q5-gpu-cpu-latency.md);
folded into `on-device-ai-notes.md` Performance section + the Q5 row in `investigation.md`.
Harness measurement affordances (reload-on-CPU button, `forceCpu`, load-time log) kept —
small, tagged, useful for re-running the A/B on other devices.

#### Next session

**Part 2 (breakpoint map)** — the Path-2 core (A1/A2/B2/B1 + C, each with its honest
evidence qualifier; the Q5 numbers now feed its hardware-floor section). Read
[`deliverable-gap-audit`](../../plans/deliverable-gap-audit.md) (outline + per-gap
decisions) + Part 1 first. The controllability pilot remains designed-and-queued, not run.
