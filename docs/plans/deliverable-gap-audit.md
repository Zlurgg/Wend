# Deliverable gap-audit — are we ready to write, or is the pilot the missing experiment?

> **Session 19, 2026-06-23.** Option A from [`session-19-audit-vs-pilot`](../handovers/session-19-audit-vs-pilot.md):
> map what the Path-2 deliverable needs vs what the docs already contain, produce a
> **writing outline + gap list + build-vs-write decision per gap**, and explicitly
> weigh the **controllability pilot** ([`custom-model-controllability-pilot`](custom-model-controllability-pilot.md))
> as the top build-vs-write candidate. No code, no probes — done by reading.
>
> **Verdict up front: WRITE the deliverable now.** Exactly one gap is worth a small
> build (Q5 GPU latency — cheap, device in hand, fills the one empty section), and
> it doesn't block writing. The controllability pilot is the genuinely
> conclusion-changing experiment, but it belongs **as the deliverable's own
> pre-registered open branch**, run *after* the draft — not as a precondition. The
> "deferring the writeup while extending instruments" drift is resolved by writing,
> not by running another instrument first.

## Method

Read the candidate source docs against a decomposition of the Path-2 deliverable,
classified each component as **have / partial / missing**, and for each missing or
partial component asked the strict question the handover sets: *does closing this
gap change the deliverable's **conclusion**, or only its **confidence/scope**?* Only
conclusion-changing gaps are real build candidates; confidence/scope gaps are
written as honestly-qualified claims.

## What the Path-2 deliverable needs

The stated deliverable ([`investigation.md`](../investigation.md)) is **planning docs
that seed a future product**, landing on Path 1 (methodology) / Path 2 (methodology +
breakpoint map) / Path 3 (negative finding). The handover targets **Path 2**. Decomposed:

| # | Component | What it is |
|---|---|---|
| **C1** | **The methodology** | The reusable process — "here's the toolkit for small-on-device narrative AI." |
| **C2** | **The breakpoint map** | When each model tier earns its cost: A1 self-bundled → A2 manufacturer-on-device → B2 verified-private cloud → B1 hosted, plus **C** data-enrichment (orthogonal). |
| **C3** | **The evidence** | What was actually measured behind each claim, honestly qualified. |
| **C4** | **The future-product planning doc** | What a product should build (the docs' current call: **A2 + C**), inheriting the principles not the code. |

## Gap list — have / partial / missing

### C1 — Methodology: **HAVE (needs synthesis pass, not new evidence)**
- `methodology-principles.md` — 24 principles, mature, append-only-stable. This is the backbone, essentially complete as raw material.
- `investigation.md` process nucleus — the 8-step process, written.
- The dev log — 18 sessions of narrative source material.
- **Gap is shape, not substance:** these are *reference-shaped* (a principle index + a process list), not a *written deliverable*. Closing it is a writing pass, not a measurement.

### C2 — Breakpoint map: **PARTIAL (one tier solid, three tiers under-evidenced)**
- **A1 floor (self-bundled Gemma E2B)** — **HAVE.** Thoroughly characterised across S1–S16. Q1/Q2/Q3 substantially answered. The binding limit is named: data-thinness (now solved, see C) and the **stock-beat armature / day-to-day variety floor** (S14a/b: mostly prompt-prescribed → on-device-fixable, with **one genuine E2B floor** — the watched-stranger reflex + variety collapse on landmark-monodominant anchors, S16).
- **C — data enrichment** — **HAVE.** Validated S16 (Wikivoyage-primary). The data premise holds; the S13a detail gap is closed at the data layer. Solid evidence.
- **A1 → A2 breakpoint** — **MISSING (inference only).** "A2 likely outperforms A1" is tier-class inference (Probe 10, open), explicitly flagged in `data-enrichment-direction.md`. Never measured. Device-gated (needs A17 Pro+ / Pixel 8+).
- **A1 → B1 breakpoint (Q4)** — **PARTIAL (single-anchor).** Probe 5i (Jerusalem only) gave the first real hosted answer; provisional #20/#21 pending cross-anchor corroboration. Direction established; confidence low.
- **B2 verified-private cloud** — **MISSING (un-probed).** `manufacturer-hosted-tiers.md` names the tier and its posture but there is zero measurement (Probe 1f open). A tier that emerged *mid-investigation* (WWDC/IO 2026), never in original scope.

### C3 — Evidence: **HAVE for A1+C; qualified for the rest**
- Per-session test results, the guesser-eval instrument (S17/S18), the recorder JSONs. The A1+C story is evidence-backed; A2/B1/B2 carry the qualifications above.
- Q5 hardware floor — **PARTIAL.** "2026 floor ≥ SD 8 Gen 2" answered; GPU runs on-device (S14b `f5a3913`) but **latency is unmeasured** (thread A). The `on-device-ai-notes.md` "Performance numbers" section is empty.

### C4 — Future-product planning doc: **PARTIAL (rests on the A2 inference)**
- `data-enrichment-direction.md` makes the call (v1 = A2 + C) and `manufacturer-hosted-tiers.md` does the iOS-pivot analysis. The reasoning is laid out — but the central recommendation (A2) is unmeasured inference.

## Build-vs-write decision per gap

| Gap | Conclusion-changing? | Decision | Why |
|---|---|---|---|
| **C1 methodology write-up** | — (it *is* the deliverable) | **WRITE** | Material mature; the gap is synthesis, the main work of the writeup. |
| **Stock-beat variety floor → controllability pilot** | **YES** | **WRITE now; pre-register pilot as the open branch** (top build candidate if appetite) | Changes the headline on A1's binding limit (fundamental floor vs crossable-by-distillation). But the design doc *is* the pre-registration — the deliverable can state it as a named open experiment without running it. See dedicated section below. |
| **A1 → A2 (Probe 10)** | No (would confirm, unlikely to overturn) | **WRITE as inference** | Device-gated; tier-class inference (bigger/better model) is defensible. State it plainly as inference, not measurement. |
| **Q4 cross-anchor hosted (Probe 5i ext.)** | No (direction established) | **WRITE as provisional** | #20/#21 are directionally clear (hosted earns its cost for locale-rich-clue features). Needs billing (none currently). Cross-anchor promotes provisional→confirmed; not worth blocking the writeup. |
| **B2 verified-private cloud (Probe 1f)** | No (new tier, out of original scope) | **WRITE as named-but-un-probed** | The map honestly says "B2 exists, here's its posture, we did not probe it; here's the probe that would." Building it is a platform pivot (iOS arm), out of scope for closing this investigation. |
| **Q5 GPU latency (thread A)** | No (Q5 already answered at floor level) | **BUILD (cheap)** | The *one* clear build: a single run on the in-hand CPH2581, fills the empty "Performance numbers" section with real tokens/sec + per-opener wall-clock, closes the last RQ deliverable. Self-contained; doesn't block writing. |

**Pattern:** five of six gaps are confidence/scope gaps → written as honestly-qualified
claims (this is normal and *correct* for a breakpoint map — the map's value is naming
the tiers and qualifying the evidence, not measuring every cell). Only the pilot is a
genuine conclusion-changing gap, and only Q5 is a cheap-enough build to do in-line.

## The controllability pilot, weighed (the handover's required analysis)

The handover demands the audit explicitly weigh the pilot as the top build-vs-write
candidate and decide: write-now, or pilot-first because it sharpens the Path-2/3 answer?

**The case for pilot-first (it's strong, and real):** the pilot attacks the *one*
genuine A1 floor the framework provably cannot cross — the stock-beat armature /
day-to-day variety floor (V3 recursed, V5 only partly grips, S16 monodominant-anchor
collapse). It is literally Path 3, pre-registered. A positive result reframes the
deliverable's headline from *"on-device hits a variety floor here"* to *"don't tune a
general 1–2B prompt forever — distill a controllable specialised one, here's the
recipe"* (Path-3-positive / top branch of the Path-2 map). A negative result is a
sharper, evidence-backed Path-3 caution than we can write today. Either way it changes
a **conclusion**, not just a confidence. It also turns the "drift" instruments (S13b
recorder, S18 guesser-eval) into its fitness function — the instrument-building pays off.

**The case against pilot-first (it wins):**
1. **It is not a write-blocker.** The pilot *design doc* is itself the pre-registration
   of the open branch. The Path-2 deliverable can be written now with the controllability
   question stated as a named, designed, not-yet-run experiment — which is an honest and
   publishable Path-2/3 artifact on its own.
2. **The drift test is strict and the pilot half-fails it.** The handover's honest read is
   that we've been *deferring the writeup while extending instruments*. The pilot is
   another experiment. Choosing it over writing is more of the same drift **unless** it is
   a precondition for the deliverable — and it isn't (point 1). It changes the *conclusion
   if run*, but the deliverable doesn't *depend* on it to be coherent.
3. **Cost / readiness friction.** Corpus generation is the budget line; no billing/API key
   on the current machine. Free routes exist (hand-written gold set, free local teacher,
   MLX LoRA) but the weak-teacher path "muddies the very thesis," and even a positive pilot
   needs production-model + on-device-conversion verification (gates 2–3) before it's a
   product recommendation. That's a multi-week thread, not a session.
4. **Sequence preserves all the value with none of the block.** Write first → the pilot
   becomes a clearly-scoped follow-on that *upgrades* one branch from "designed" to
   "tested," rather than yet another reason the writeup hasn't happened.

**Decision: WRITE the deliverable now; the pilot is the top-ranked follow-on experiment,
slotted into the deliverable as its own pre-registered open branch (the Path-2/3 hinge).**
This resolves the drift (we stop deferring and write) while honouring the pilot's genuine
conclusion-changing value (it's named, designed, and first in the queue — not deferred
indefinitely). Note this also **supersedes thread B's premise** (V5 form-rotation patches
variety *around* the stock model; the pilot fixes the *model*) — so if the variety floor
is to be attacked at all, the pilot is the better-aimed thread, which is another reason to
name it in the deliverable rather than spend a session on B.

## Proposed writing outline (the deliverable structure)

A synthesis layer over the mature source docs, not a rewrite. Suggested shape — **three
linked artifacts** (or one document with three parts):

### Part 1 — Methodology (Path 1 core)
*Source: `methodology-principles.md` (24 principles) + `investigation.md` process nucleus + dev-log narrative.*
1. The problem class: narrative-product subtasks on small on-device LLMs.
2. The process nucleus (the 8 steps), each illustrated with the principle(s) that earned it.
3. The four levers, ranked by leverage: framework > prompt at small scale (#3); variance+selection (#1); constrained-RAG (#2); direct suppression (#10).
4. The evaluation-hygiene backbone (#14 + #23 + #24): why automatic tallies are hypothesis-generating, why you need a knowledge-stratified guesser spread (#25 candidate).
5. The architectural patterns: two-stage opener (#17), lens-viability gate (#18), purpose-framing (#19), scorer-measures-prompt-enforces (#22).

### Part 2 — The breakpoint map (Path 2 core)
*Source: `data-enrichment-direction.md` tier table + `manufacturer-hosted-tiers.md` + Q1–Q5 status.*
1. The tiers and the one load-bearing constraint (user-data-locality, not everything-locality) — A1 / A2 / B2 / B1, with **C** (data enrichment) as the orthogonal axis.
2. **A1 floor — measured.** What a self-bundled E2B model reliably does (Q1–Q3), and where it stops: the data-thinness limit (solved by C) and the variety/armature floor (the Path-2/3 hinge → Part 3's open experiment).
3. **C — measured.** Data enrichment as the highest-leverage non-model lever; Wikivoyage as the headline find.
4. **A1 → A2 — inferred.** Why A2 likely lifts the floor (and the unmeasured-ness, Probe 10).
5. **A1 → B1 — single-anchor.** The Q4 first answer (#20/#21 provisional); what cross-anchor work would confirm.
6. **B2 — named, un-probed.** The verified-private-cloud tier that emerged mid-investigation; its posture and the probe (1f) that would measure it.
7. **Q5 hardware floor** — SD 8 Gen 2+, with the GPU latency numbers (← the one build).

### Part 3 — Future-product planning doc (C4)
*Source: `data-enrichment-direction.md` investigation-vs-product split + `manufacturer-hosted-tiers.md` iOS analysis.*
1. The recommended config: **A2 + C**, and the explicit "investigation says A1-floor; product should ship A2+C" handoff.
2. **The open Path-3 branch — pre-registered:** the controllability pilot. State the thesis, the design, and the decision gates. This is the deliverable's honest "the one experiment that would change the model-tier story, designed and queued."
3. What transfers from A1 to A2/B2 (the principles + structural patterns) and what doesn't.
4. Platform question (iOS-primary post-WWDC-2026) — flagged, not decided.

## Recommended next actions (in order)

1. **Q5 GPU latency run** (thread A) — cheap, device in hand, fills the empty section. Optional to do first since it's self-contained; can also slot in during the writeup. *(Build.)*
2. **Write Part 1 (methodology)** — most mature material, lowest risk, immediate deliverable progress. *(Write.)*
3. **Write Part 2 (breakpoint map)** — the Path-2 core; this is where the honest qualifications live. *(Write.)*
4. **Write Part 3 (planning doc)** — including the pre-registered pilot branch. *(Write.)*
5. **Then, if appetite/resources:** run the controllability pilot to upgrade the Path-3 branch from designed → tested. *(Build — the top follow-on.)*

Per [[feedback-session-separation]], the writeup is itself a multi-session effort — each part is a fresh session; this audit leaves the outline ready, it does not start the writing.

## What this audit deliberately does NOT recommend
- **Not** running the controllability pilot before writing (it's not a write-blocker; doing so would extend the drift).
- **Not** building Probe 10 (A2), Probe 5i-cross-anchor (Q4), or Probe 1f (B2) before writing — all three are confidence/scope gaps, written as qualified claims.
- **Not** spending a session on thread B (V5 form-rotation) — its premise is superseded by the pilot; if the variety floor is attacked, the pilot is the better-aimed thread.
