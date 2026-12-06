# On-device AI Feasibility Investigation

This repository uses Wend (a pocket-companion app — see [test bench design](specs/wend-v1.md)) as the medium for investigating **how reliable a fully-offline on-device AI can be for narrative-product use cases**. Wend is the test bench. The investigation is the work; the answers are the deliverable.

The work isn't trying to ship Wend. Wend is a proof-of-concept *vehicle* — the powerful thing is what gets learned about on-device AI on the way.

**Direction acknowledged Session 13.3 close.** The deliverable form is **planning docs that seed a future product** (with on-device AI as a component), not this codebase itself. Wend-this-codebase — including spike work from Session 13a onward — is a research artefact: methodology + lessons + evidence, not a product foundation. The future product inherits the principles, not the code. `prototype-llm` was merged into `main` after Session 13.3 to consolidate the investigation state; subsequent spike branches build on that consolidated baseline.

## What comes out of this

The investigation will land on **one of three outcome paths**. All three are valuable; all three are publishable as portfolio material:

### Path 1 — Distilled process

A reusable methodology for introducing on-device AI to apps — Wend or any other app, greenfield or existing. Captured as a process write-up + the dev log narrative. *"On-device AI works for this class of feature; here's the toolkit, here's how you wire it in."* The toolkit is the deliverable.

### Path 2 — Bounded process + breakpoint map

The methodology works for some classes of feature, breaks for others. The deliverable includes a decision map:

> *"Use a small on-device general-purpose LLM for X. Pivot to a manufacturer-shipped foundational model (Gemini Nano via AICore on Android; Apple Foundation Models on iOS 18+) when you hit constraint Y. Pivot to a hosted endpoint (Cloudflare Workers AI, similar) when you hit constraint Z."*

The breakpoints are the deliverable — the map of when each tier earns its cost.

### Path 3 — Negative finding (still publishable)

General-purpose small on-device LLMs aren't capable of doing narrative-product work reliably enough for production use. The viable alternatives are:

- **Scripted / game-engine approaches** — Markov chains, templated grammars, state machines, procedural content generation. Deterministic, predictable, no model required.
- **Training a specialised model** — narrow-task, smaller, more reliable than a general-purpose one of the same size. Substantial up-front cost; not a casual choice.

The deliverable is *"don't reach for an off-the-shelf 1-2B LLM for this class of work yet; here's what's actually viable."*

The investigation's job is to land on whichever path is honest, with enough data to back it.

### Product framing note — post-Probe 3 reframe (Session 10.5)

Through Probes 1-3 the test-bench was framed as a calm-postcard-reader app. Reading the Probe 3 outputs surfaced a better fit for the model's actual strengths: **verbal Geoguessr** — the user reads Pip's writeup, guesses where Pip went, asks for clues if stuck. Research questions don't change; probes after Session 10 focus on the new framing. See [`session-10.5-product-reframe`](dev-logs/sessions/session-10.5-product-reframe.md).

## The research questions

1. **Can a fully-offline on-device AI produce reliable narrative results?** (Yes / no / yes-but-bounded)
2. **How much refining does it take?** Along which axis — model / data / prompt / sanity-check framework — and at what marginal cost?
3. **How reliable does it get?** In numbers — catastrophic failure rate, intro-leak rate, length-band rate, confabulation rate, banned-conceit rate.
4. **Where's the breakpoint** where on-device stops being viable and a hosted model becomes necessary?
5. **What's the user-device hardware floor** below which the answer becomes "no"?

## The four refinement axes

1. **Model choice** — Gemma 3 1B / 4B / Llama 3.2 3B / manufacturer-foundational / hosted (as comparison)
2. **Data / location API** — Overpass coverage, menu construction quality, anchor curation, retry behaviour
3. **Prompt** — system instruction, few-shot exemplars, anchor `kind` hints, anti-loop scaffolding
4. **Sanity-check framework** — scorer, picker, post-processor, cross-day signals, failure logging

## Methodology principles — index

24 stable-numbered principles distilled across sessions 1–13.2 (#23–#24 provisional). **Numbering is append-only; references by `#N` always resolve.** Full text in [`docs/notes/methodology-principles.md`](notes/methodology-principles.md) — that file is the canonical reusable artefact and the eventual writeup material.

1. **Variance + selection beats prompt-fitting at small scale** — three complementary axes: Pattern N (sampler), input rotation, direct suppression.
2. **Constrained RAG > free generation** — the model is a narrator, not a knowledge source.
3. **The sanity-check framework matters more than the prompt at small scale** — build the instrument before tuning the input.
4. **Persona-differentiation doesn't work at ~1B; persona-as-domain bites at E2B if orthogonal to model default.**
5. **Single failure modes will defeat single quality metrics** — write the failure mode that breaks each metric.
6. **Failure modes are anchor-correlated** — stratify per anchor.
7. **Sampler config is load-bearing and silently defaulted** — LiteRT-LM 0.12.0 runs greedy without `SamplerConfig`.
8. **2026 off-the-shelf hardware floor is Snapdragon 8 Gen 2+.**
9. **Design prompts for what the USER needs to extract, not just what shape of output you want.**
10. **Direct prompt suppression of a named attractor dissolves it at E2B scale; the cost is redirect, not eliminate.**
11. **Prompt-echo vs world-knowledge invention look the same on the surface** — split into 4a/4b; gate hard on 4b only.
12. **Persona-as-domain bites IFF orthogonal to the model's *active output mode in that turn*** — lens-prompt framing establishes orthogonality.
13. **Separate-task system instructions outperform shared ones at small-model scale even when voice should stay consistent.**
14. **Scorer-novel ≠ user-extractable** — qualitative read of downstream extraction stays load-bearing.
15. **Characters AS content are clues; city/country naming is the only leak** — language/script naming is fine.
16. **Concrete example lists crystallise as fixed vocabulary at small-model scale; constraint-shaped directives don't** — use conditions, not examples.
17. **Rule-additions earned against one failure class can become over-fitting once an architectural change dissolves it** — audit existing constraints against the new structural floor.
18. **Two-stage gating extends from opener planning to clue generation** — model judges viability before generating; affinity-bound lenses gate, ubiquity-bound skip.
19. **Lens-prompt purpose-framing is a separate lever from content directives** (provisional, Probe 5g).
20. **Hosted-vs-on-device differential is along five mechanism axes; the on-device framework substitutes structure for reasoning** (provisional, Probe 5i, single anchor).
21. **Technical-vocabulary city-name leak class at hosted scale** — `Jerusalem limestone` etc.; extend the leak directive to compound forms (provisional, Probe 5i, single cell).
22. **Scorer measures; the prompt enforces** — once the architecture (#10 + #17 + #18 + #19) is in place, framework-side content-string gates can be demoted to observational fields. Triad with #14 + #17 — small-model framework-design backbone.
23. **Single-seed prompt comparisons cannot reliably attribute output differences to prompt direction at small-model scale** — N=1 reads are hypothesis-generating, not decisive; never commit a prompt change on N=1 evidence (provisional, Probe 5/v9 reverted, Session 13.1). Triad with #1 + #3.
24. **Strict substring-anchor tallies under-count framework-lever success at small-model scale** — the framework's win condition is "distinctive locale-coherent clue" (#9), not "same word baseline produced"; the qualitative re-read of N≥3 candidates is the load-bearing signal (provisional, Probe 6, Session 13.2). Triad with #14 + #23 — small-model evaluation-hygiene backbone.

## Probe menu

One session of work each, same matrix shape (4 anchors × 4 jitters × 1 persona × 3 samples = 48 samples over 16 OSM locations). Full session-level detail in [`dev-logs/wend-devlog.md`](dev-logs/wend-devlog.md).

| # | Probe | RQs | Axis | Status |
|---|---|---|---|---|
| 1 | Gemma 3 1B → Gemma 4 E2B model swap | Q1, Q2, Q4 | Model | **Done (S8)** — Session 6 hard floors break; reflex pool shifts, doesn't break |
| 1b | Daily-rotation observation hint | Q2 | Prompt | **Superseded** by 1c |
| 1c | 8-shape message-type rotation | Q2, Q3 | Prompt | **Done (S9)** — input-shape variation moves attractor space but does not dissolve it |
| 1d | Personas-as-domains stacked on 1c | Q2, Q3 | Prompt | **Done (S10)** — asymmetric bite (Watcher 23/23, Walker 7/23 — too close to default) |
| 1e | Manufacturer-foundational (Gemini Nano via AICore on Pixel 8 Pro) | Q1, Q3, Q4 | Model | **Deferred (S10.5 reframe)** — revisit if clue-generation hits a model-family limit |
| 4 | Opener refinement for guess-mode framing | Q1, Q2 | Prompt | **Done (S11)** — 14/16 pass; `air/atmosphere` 70%→6% under direct suppression |
| 5 | Persona-driven clue-round generation (single-shot per lens) | Q1, Q2, Q3 | Prompt+Framework | **Done (S12)** — 22/24 novel, 0/24 leaks; Walker 8/8 (inversion of P3) |
| 5b | 5-lens diagnostic (+Architect, +Linguist) | Q1, Q2, Q3 | Prompt | **Done (S12.5)** — 39/40 novel; dramatic locale uplift; surfaced #14 + #15 |
| 5c | Two-stage opener (planner+writer; clue cells see reserve = menu − picked) | Q1, Q2, Q3 | Prompt+Framework | **Done (S12.5 cont)** — 38/40 novel; Forager 6/8 echoes opener meals |
| 5d | 6-lens (+Sound) + Forager rewrite + Architect example-list dropped | Q1, Q2, Q3 | Prompt | **Done (S12.5 cont)** — 46/48 novel; Architect 0/8 stucco; surfaced #16 + #17 |
| 5e | Sound combined fix + light-touch writer | Q1, Q2, Q3 | Prompt+Framework | **Done (S12.5 close)** — 48/48 novel; carries Sound locale-fit + Forager visual-list regression into 12.6 |
| 5f | Two-stage clue cells with lens-viability gate | Q1, Q2, Q3 | Framework+Prompt | **Done (S12.6)** — gate dissolves Kawag-j2 Forager regression; Linguist promoted always-on |
| 5g | Clue-framing reframe of all 6 lens prompts | Q1, Q3 | Prompt | **Done (S12.6 iter)** — London-j2 Forager visual-list dissolved at prompt level; surfaced #19 |
| 5h | Linguist locale-character recovery (constraint-shaped directive) | Q1, Q3 | Prompt | **Done (S12.7)** — 48/48 novel + 0/48 genuine 4b + Kawag-j1 verbatim エビスや recovered; #16 refinement |
| 5i | Claude hosted comparison (single anchor) | Q3, Q4 | Model+Framework | **Done (S12.8)** — first real Q4 answer; surfaced provisional #20 + #21 |
| 6 | Sampler variance for clue cells (multi-candidate runner + 4-axis distinctiveness selection) | Q1, Q3 | Framework | **Done (S13.2)** — strict 4/8 STRONG; with N=5 floor probe quality re-read ~6/8 STRONG; 1 genuine model-floor cell (London-j2 / WATCHER); surfaced provisional #24 |
| 2 | Hardware floor probe (progressive device weakening) | Q5 | Cross-cutting | Open |
| 3 | Hosted-model breakpoint (Cloudflare Workers AI Llama 3.1 70B) | Q3, Q4 | Model + Cross-cutting | Open |
| 4 | Few-shot exemplars in system prompt | Q2 | Prompt | Open |
| 5 | Real weather injection (Open-Meteo) | Q2 | Data + Prompt | Open |
| 6 | Per-anchor `kind` hint in user message | Q2 | Prompt | Open |
| 7 | N=3 → N=9 candidates per cell | Q2 | Framework | Open |
| 8 | Llama 3.2 3B (cross-vendor + iOS path) | Q1, Q4 | Model | Open |
| 9 | Path C city-scope data enrichment — Wikivoyage + bundled country facts feeding the existing two-stage opener + clue cells against the same UK anchor list | Q1, Q2, Q3 | Data + Prompt | **Active — Session 14 direction picked post-S13a close.** See [`data-enrichment-direction`](notes/data-enrichment-direction.md) and [`location-data-api-options`](notes/location-data-api-options.md). |
| 9-alt | Country-scope guessing — drop city precision, widen target to country, signal pressure reduced | Q1, Q2, Q3 | Data + Prompt | **Deferred.** Returns only if probe 9 (Path C city-scope enrichment) concludes that signal-widening alone isn't enough. Stub at [`session-14-country-scope`](handovers/session-14-country-scope.md). |
| 10 | Manufacturer foundation models on Probe 5h fixture (Apple Foundation Models base, AICore / Gemini Nano) | Q1, Q3, Q4 | Model | Open — would substantiate the v1-product tier claim ("A2 likely outperforms A1") in [`data-enrichment-direction`](notes/data-enrichment-direction.md) with measurement rather than tier-class inference. Requires A17 Pro+ device (AFM) and Pixel 8+ device (AICore). |

## Research-question status

One-line verdicts; per-question detail in the linked sessions and in [`methodology-principles.md`](notes/methodology-principles.md).

| Question | Verdict | Confidence | Source |
|---|---|---|---|
| **Q1** — Reliable narrative results possible? | **Yes at E2B**; Probe 5h (S12.7) is the cleanest snapshot — 48/48 novel + 0/48 4a/4b + 0/48 regurgitation + Kawag-j1 verbatim エビスや. | High at E2B; medium at 1B | Sessions 4, 8–12.7 |
| **Q2** — Refining cost? | **Substantial but tractable** — four independent levers demonstrated (Pattern N, input variation, direct suppression, task-separated system instructions); per-iteration cost now low single-digit hours. | Medium-high | Sessions 1–12 |
| **Q3** — Reliability ceiling? | **Strong at E2B** with the full lever stack; remaining limits are Sound locale-fit gap (~6/8 generic) + scorer false-positive hygiene on locale-coherent names. | High | Sessions 8–12.7 |
| **Q4** — Hosted-model breakpoint? | **First real answer (Probe 5i, single anchor)** — on-device structural patches dissolve at Sonnet 4.6 scale; provisional principles #20 + #21 pending cross-anchor corroboration. | Medium (single anchor) | Session 12.8 |
| **Q5** — Hardware floor? | **Gated on a modern GPU, not on CPU breadth — floor ≈ 2022+ Snapdragon 8-series** (formal S74 DECIDE = GO, device-range *scoped*). **Bonsai-4B-Q1_0 / llama.cpp (S74, SD8 Gen 3 / Adreno 750 OpenCL):** 15.14 tok/s GPU vs 5.27 CPU in the same session (**2.87×**), prefill ~18× faster, opener wall-clock ~21–35 s. **SD 845 / Adreno 630 (S74):** GPU never engaged (old driver — the GPU-first→CPU-fallback logic degraded correctly), RAM held the model, but CPU = **1.21 tok/s + 309 s prefill ≈ 8 min/opener = unusable** ⇒ the "wide CPU compat / any arm64 Android 8+" hope is **dead**; CPU-fallback is a correctness net, not a viable tier. *E2B datapoint retained (S19, SD8 Gen 3): 14.3 s GPU vs 38.0 s CPU per opener.* | Medium-high (two devices measured on Bonsai; iOS unmeasured) | Sessions 2, 8, 9, 10, 19, **73, 74** |

## Reusable methodology — process nucleus (under construction)

```
1. Identify the narrative subtask the LLM is doing — and the world-knowledge it needs.
2. Replace "ask the model for facts" with "retrieve real facts, hand them to the model
   as a constrained menu" (constrained RAG). The model becomes a narrator, not a
   knowledge source.
3. Generate N candidates per request with explicit varied sampling
   (SamplerConfig, varied seed per call — never accept the framework's default).
4. Score every candidate against a deterministic rubric:
   length, menu-grounding, banned phrases, loop detection — including
   character-level sub-token checks, not just whitespace-tokenized n-grams.
5. Pick the best by multi-criterion tiebreak. Post-process the winner with
   deterministic transforms (regex strips, sentence-boundary trims, sanity-cap).
6. Log every rejection with structured reasons so the rubric tunes over time.
7. Stratify failure rates per anchor / per input context — failure modes correlate
   with input characteristics, not just with model parameters.
8. Treat the framework around the model as a higher leverage point than the
   prompt itself. The instrument matters more than the input tuning at this scale.
```

## Companion documents

- **[Wend test bench design](specs/wend-v1.md)** — what Wend is and how it works. The medium for the investigation, not a roadmap to ship.
- **[Dev log](dev-logs/wend-devlog.md)** — narrative session-by-session record. Source material for the writeup.
- **[Methodology principles](notes/methodology-principles.md)** — full text of principles #1–#21. Canonical reusable artefact.
- **[On-device AI reference notes](notes/on-device-ai-notes.md)** — technical reference / tutorial material. Standalone-publishable.
- **[Manufacturer hosted tiers (June 2026 landscape)](notes/manufacturer-hosted-tiers.md)** — three-tier privacy framework, Apple PCC vs Google PAIC, and the **post-investigation iOS-branch pivot analysis**.
- **Current session handover** — lives in `CLAUDE.md` ("Current state" + "Next session brief"), which is
  the live handoff; per-session detail in `dev-logs/sessions/session-N-*.md`. *(This used to point at
  `handovers/session-12.8-…`; the handover moved into CLAUDE.md long before S78 and the pointer was stale.)*
- **Test results:** `docs/test-results/` — batch JSON + per-batch results docs.

## Memory pointers

- [`project-feasibility-investigation`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-feasibility-investigation.md) — the framing that prevents drift back to ship-thinking.
- [`project-persona-voice-only`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-persona-voice-only.md) — paused at one persona in Session 4 but the principle holds for any re-introduction.
- [`feedback-engineering-bar`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-engineering-bar.md) — applies asymmetrically: the foundation code path (scorer / picker / post-processor) is product-shaped because every probe runs on it; the batch runner stays throwaway.
- [`feedback-postcard-action-first`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-postcard-action-first.md) — captures a prompt-design principle the investigation surfaced (action verbs in the prompt anchor the output away from moodboard prose).
