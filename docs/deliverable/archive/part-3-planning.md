# Future-product planning — what to build, and the one experiment that would change the story

> **Archived at S196, superseded.** Written S20 and not updated after: both paths it weighs have since run (S21–S26, S111–S119), and the
> platform question is settled (S120). The current answer is the verdict page, [**How far can a small on-device model carry a
> narrative game?**](../README.md), and the finish line is [`project-goals`](../../plans/project-goals.md). Nothing below
> has been updated.

> **Deliverable, Part 3 of 3.** The bridge from *what the investigation measured* to
> *what a product should build*. Builds on [Part 1 — the methodology](../part-1-methodology.md)
> (the framework) and [Part 2 — the breakpoint map](part-2-breakpoint-map.md) (the tiers
> and their evidence grades). Source notes:
> [`data-enrichment-direction.md`](../../notes/data-enrichment-direction.md) (the
> investigation-vs-product split), [`manufacturer-hosted-tiers.md`](../../notes/manufacturer-hosted-tiers.md)
> (the iOS / verified-private-cloud landscape), and the controllability-pilot design
> ([`custom-model-controllability-pilot.md`](../../plans/custom-model-controllability-pilot.md)).
>
> Voice: straight technical reference, at planning altitude. This part *recommends* and
> *pre-registers*; it does not commit a product to a release platform. Audience: whoever
> picks up the future product the investigation seeds — including the investigator, later.

## What this part decides, and what it deliberately leaves open

The investigation was scoped to answer *what is possible at the self-bundled on-device
floor (A1)*. A product is a different question: *given the floor, what should you actually
ship?* The honest handoff is a single sentence: **the investigation says A1 + C clears the
bar for reliability and facts; the product should ship A2 + C, because a manufacturer model
lifts the quality floor and drops the install friction while preserving the load-bearing
privacy constraint** (Part 2). Everything below elaborates that, and pre-registers the one
experiment whose result would change it.

This part **decides** the recommended tier config. It **pre-registers** the controllability
pilot as the deliverable's own open Path-3 branch. It **flags but does not decide** the
iOS-primary platform question — that is a release-commitment call that doesn't need making
now, and the planning doc's job is to lay out the fork honestly, not force it.

## The recommended config — A2 + C

From Part 2's tier map, the product configuration that maximises quality-per-constraint:

- **A2 — a manufacturer on-device model** (Apple AFM 3 Core / Core Advanced; Android AICore
  + Gemma 4 / Gemini Nano). It satisfies user-data-locality exactly as A1 does, ships with
  the OS (no ~2.4 GB download — the friction that most directly tanks free-app conversion),
  and lifts the quality floor well above E2B. Its cost is device reach (recent flagships
  only) — acceptable for a portfolio/indie product targeting capable hardware, fatal only if
  broad reach were the priority (it isn't).
- **C — data enrichment** (Part 2's orthogonal axis). The single highest-leverage
  *non-model* lever, validated at S16: Wikivoyage-primary place data closes the locale-clue
  detail gap that no prompt or model swap at A1 could. It composes *better* with A2 than with
  A1, because A2's larger context window can digest more of the article slice than A1's 4096
  tokens (Part 2's `.litertlm` cap caveat).

**The handoff stated precisely:** the investigation's principles + framework + structural
patterns were *earned* at A1 (constrained-RAG #2, two-stage opener #17, lens-viability gate
#18, purpose-framing #19, multi-candidate selection #1). They are about handling small-model
limitations, so they **transfer up-tier** — a more capable model needs *fewer* of them, not
different ones (see "What transfers," below). A2 + C is therefore not a rewrite; it's the A1
+ C system with a better narrator dropped in behind the same framework.

The one thing A2 + C does *not* automatically resolve is the variety floor — which is where
the two forward paths come in.

## The variety floor, and the two paths through it

Part 2 named the one limit the framework provably cannot cross: the **stock-beat variety
floor**. At E2B the model has one dominant writing mode it collapses into and resists
external steering — day-to-day sameness, worst on landmark-monodominant anchors (S14a/b/S16:
V3 self-generation recursed to a single moodboard angle; V5 form-rotation only partly grips
because the stock model slides off the instruction). This is the binding A1 limit and the
Path-2/3 hinge.

There are exactly two ways through that wall, and they are partial **substitutes** — this is
the load-bearing strategic observation of this whole part:

1. **Throw a bigger model at it (Path 1 — the platform move).** A 20B-sparse on-device model
   or a verified-private-cloud model has the range to vary day-to-day without being trained
   to. The floor likely dissolves *for free* — but the move is an iOS-primary platform pivot
   with real setup cost.
2. **Make the small model obey (Path 2 — the controllability pilot).** Train the existing
   open-weight small model for *controllability* so the pipeline's variety levers grip. Keeps
   the open-weight / cross-platform story and answers a sharper research question — but it's
   higher-risk and the corpus is the cost.

They are not competing for the same slot: **Path 1 is the product recommendation; Path 2 is
the pre-registered research experiment.** Both are written up below because both are valuable
to understand, and the relationship between them (the strategic tension) is itself a finding.

## Path 1 — the platform move (A2 / B2 on iOS)

**What Apple offers a sub-2M-download indie dev**, behind one Swift call site with hybrid
selectors (`PREFER_ON_DEVICE` / `PREFER_CLOUD` / `ONLY_ON_DEVICE` / `ONLY_CLOUD`):

| Tier | Model | Offline? | User data local? | Cost | Quality |
|---|---|---|---|---|---|
| **A2** | AFM 3 Core (3B dense) / Core Advanced (20B sparse, 1–4B active, multimodal) | ✅ | ✅ | free | ≫ E2B |
| **B2** | AFM 3 Cloud via Private Cloud Compute (sealed enclave, no retention, verifiable) | ❌ (network) | ✅ *(architecturally)* | **free under 2M first-time App Store downloads** | frontier-class |

**Why it's compelling.** A *much* better model for free, almost certainly enough to dissolve
the variety floor with no training at all. The on-device A2 tier keeps the calm-tech "offline"
framing cleanly; the B2 cloud tier is the free fallback for harder generations and keeps the
load-bearing privacy constraint even though it isn't offline (data goes into a sealed enclave
that discards it — Part 2's B2 row). One API spans on-device + PCC + pluggable third-party
clouds, so A/B-ing against Claude or Gemini later costs no re-architecture. This is the
configuration `manufacturer-hosted-tiers.md` lands on as the strongest indie-scale story.

**What it costs — and the honest operational reality.** Two costs, one strategic and one
practical:

- *Strategic:* it's the **iOS-primary pivot**. The investigation's premise was a *general*
  cross-platform methodology; single-platform findings are less defensible as a reusable
  toolkit, and the move sidelines the mature ~12-session Android bench (`manufacturer-hosted-tiers.md`
  positions: stay Android-primary / add iOS as a comparative arm / pivot iOS-primary /
  iOS-only — it recommends the *comparative-arm* framing, not a full pivot, as most defensible).
- *Practical (the lead time before any measurement):* this isn't a probe you can run from the
  current branch. It's a **return to `main`, merge the spike branch, cut a new branch there,
  and stand up the iOS toolchain** — an A17 Pro+ device, an Apple developer account, the
  Foundation Models framework path, and the `expect/actual` iOS arm the investigation
  deliberately deferred until Android validated the model. The setup is the gating cost, not
  the inference. Budget it as a phase, not an afternoon. (This is the un-probed **Probe 1f**
  in Part 2's map — named, never run, iOS-gated.)

**Status: the product recommendation, un-validated.** A2's quality lift over A1 is tier-class
inference (Part 2's Probe 10 caveat — never measured), and B2 is entirely un-probed. The
recommendation is sound on the landscape, but the first real thing a productisation phase
should *do* is the iOS spike that turns the inference into a measurement.

## Path 2 — the pre-registered Path-3 branch (controllability pilot)

This is the deliverable's honest "the one experiment that would change the model-tier story."
Full design: [`custom-model-controllability-pilot.md`](../../plans/custom-model-controllability-pilot.md).
Stated here as **designed-and-queued, not run.**

**The thesis (the one thing it tests).** *Training a small open-weight model for
**controllability** — reliable obedience to an external "today's form = X" conditioning token
— makes the pipeline's existing variety levers (V5 form-rotation) grip where they slide off
the stock model.* The win is a **division of labour**, not better prose: the pipeline already
holds the variety-state (the S13b recorder + rotation index); the missing piece is a model
that *obeys* it. It attacks the floor at the substrate (#20 — where the framework substitutes
*structure* for reasoning, a trained model changes the *substrate* instead) rather than
patching around it. Explicitly **NOT** "train it to write better postcards" — that's style
transfer and could make it collapse *harder*.

**The design, in brief.** Pilot base = whatever has the most mature LoRA tooling (Gemma 3 1B
/ Llama 3.2 1B / Qwen2.5 1.5B), evaluated **host-side in Python** — zero on-device conversion
for the thesis test. LoRA/QLoRA, light (low rank, few epochs). Corpus = `(menu + FORM →
postcard)` pairs, ~30–60 menus × ~8 structural forms (conditions, not named clichés — #16).
Success criterion is binary and read with **instruments we already built**: same menu,
rotate the FORM token across all forms → the *tuned* model produces N structurally distinct
openers (S16 variety metric) where the *stock* model collapses; and guessability must not
regress (the `tools/guesser_eval` runner). A/B tuned-vs-stock on the same fixtures, one
variable.

**The corpus — the cost reluctance, named, and why it's the natural extension.** The honest
budget line is *not* compute (free: Apple-Silicon MLX LoRA locally, or free Colab/Kaggle T4
QLoRA) — it's **generating the OUTPUT postcards** (the "teacher"). The reluctance is real:
the cleanest teacher (a hosted Claude/GPT model) is pay-per-token and needs billing this
project doesn't currently have. But a pilot is **free if you accept a weaker teacher**, and
the free route is *the most natural extension of the work already done*:

- **Reuse the `(menu → postcard)` pairs already on disk** — the S16/S18 Wikivoyage batches
  and the S13b recorder JSONs are real, grounded, ours, free. They're not yet form-labelled
  or form-diverse (which is the whole point of the conditioning axis), so they're a **base to
  augment**, not the finished corpus — but they mean the corpus starts from our own measured
  output, not a blank page.
- **A hand-written gold set** — a handful of human-written exemplars per form. Tiny,
  high-quality, free (time); for a pilot this alone might carry the form-diversity the
  reused pairs lack.
- **A free local teacher** to bulk it out, accepting noisier, less cleanly-distinct forms.

What does **not** work as a free shortcut: scraping short-story formats off the internet. It
gives the output half without our grounded-menu input half — training *free invention*, the
exact hallucination constrained-RAG (#2) exists to prevent — unlabelled by form, with a
licensing problem. Its one legitimate free role is as a *reference for designing the form
taxonomy*, design input for us, not training pairs for the model.

**Decision gates (do not skip in order).** (1) Thesis test — easy model + small
form-conditioned corpus + LoRA + the A/B variety read; cheap, in-house-possible → go/no-go.
(2) Only if (1) passes: redo on the production base (Gemma E2B) + verify on-device conversion
(LiteRT-LM loading a fine-tune) + a larger corpus. (3) Only if (2) passes: integrate the
adapter into the shipped pipeline + measure end-to-end. The pilot is gate 1 only — a
mechanism test, not a shippable artefact.

**What a result means either way.** Positive → the deliverable's headline on A1's binding
limit shifts toward Path 3: *"don't tune a general 1–2B model's prompt forever for day-to-day
variety; distill a controllable specialised one — here's the recipe,"* and that becomes the
top branch of the Part 2 map. Negative → an equally publishable, sharper Path-3 caution than
we can write today: *"even a trained small model can't be made reliably steerable at this
scale."* This is why it's the genuinely conclusion-changing experiment — both outcomes are
deliverable.

## How the two paths relate — the strategic tension

The substitute relationship resolves into a clean ordering once you separate *product* from
*investigation*:

- **If Path 1 is the product config and it dissolves the variety floor for free** (the likely
  case — a 20B-sparse or cloud model has the range), **then Path 2 stops being a product
  necessity and becomes a research/portfolio finding.** The pilot's own design concedes this:
  if A2 lifts the floor, the pilot is less *urgent* for the product, but the question it
  answers — *can a small open-weight model be made reliably steerable at this scale?* — stays
  scientifically interesting and is a sharp, publishable contribution independent of the
  product.
- **They therefore don't compete for the same slot.** Path 1 is what the *product* should do;
  Path 2 is what the *investigation* should do next if it wants the deeper finding. A
  productisation phase would run Path 1 (the iOS spike). A research continuation would run
  Path 2 (the pilot). Both are valuable to understand precisely because they reveal that the
  variety floor has a cheap product answer (bigger model) *and* a deeper research answer
  (controllable small model) — and that those are different questions.

If forced to sequence on a single track: **Path 1's iOS spike is the higher-value next build
for a product**, because it validates the recommended config (turning Probe 10 / Probe 1f
inference into measurement) and likely dissolves the floor as a side effect. **Path 2 is the
higher-value next build for the research deliverable**, because it's the one experiment that
changes a *conclusion* rather than a *confidence*. The deliverable names both as live; which
one runs depends on whether the next phase is product-shaped or research-shaped.

## What transfers A1 → A2 / B2 (and what doesn't)

The recommendation rests on the principles lifting cleanly. They do, with a predictable shape:

**Transfers (needs *fewer* of these, not different ones):**
- **Constrained-RAG (#2) and the C data axis** — *more* valuable up-tier, not less: a better
  model with richer grounding is the whole point, and the larger context window digests more
  of the article slice.
- **The structural patterns** — two-stage opener (#17), lens-viability gate (#18),
  purpose-framing (#19), separate-task system instructions (#13). These encode *what the user
  needs to extract* and *staged generation*; they're tier-independent.
- **The evaluation-hygiene backbone (#14/#23/#24/#25)** — the guesser-eval instrument, the
  knowledge-stratified spread, the "tallies are hypothesis-generating" discipline. These are
  about *measuring narrative-for-a-downstream-task* and apply to any model tier.

**Loosens or falls away at A2/B2:**
- **The direct-suppression reflex work (#10)** and much of the **reflex-pool management** —
  these patch E2B-scale lexical attractors (`air/atmosphere`); a more capable model has a
  shallower, less binding reflex pool, so the suppression clauses become less load-bearing
  (audit them per #17 rather than carrying them blindly).
- **The two-stage opener's anti-fabrication role** weakens — a model that doesn't hallucinate
  places needs the planner/writer split less as a *guard* (though it may still earn its place
  as a *variety* lever).
- **The 4096-token context cap** is an A1/`.litertlm` constraint that eases at A2/B — richer
  data composes more freely.

**New at B1/B2 (Part 2's #21):** the compound place-name leak class (`Jerusalem limestone`,
`Venetian Gothic`) — a failure A1 was too limited to produce. Moving up a tier dissolves
failure modes *and introduces ones the lower tier couldn't reach*; the leak directives need
to anticipate compound forms at the upper tiers.

## The platform question — flagged, not decided

Whether iOS becomes the *primary* platform for the productisation phase is a real fork
(`manufacturer-hosted-tiers.md`'s four positions: Android-primary / iOS-comparative-arm /
iOS-primary-pivot / iOS-only). The inputs: WWDC-2026 made iOS uniquely attractive for this
product (free A2 + free B2 behind one API), but the Android bench is mature and the
cross-platform "general methodology" claim is part of the portfolio value. The note's framing
— *add iOS as a comparative arm rather than abandon Android mid-stream* — is the most
defensible for the *deliverable's* shape. This is a v1.1+ release-commitment question; the
planning doc's job is to name the fork and its inputs, not to resolve it here.

## Closing — the deliverable, complete

Three parts land the investigation on **Path 2** of its own outcome map (a bounded
methodology + a breakpoint map), with a pre-registered **Path 3** branch (the controllability
pilot) that one experiment could promote to the headline:

- **Part 1** — the framework-first methodology for narrative subtasks on small on-device LLMs.
- **Part 2** — the tier map, honestly graded: A1 + C measured, the upper tiers progressively
  less-evidenced.
- **Part 3** — ship **A2 + C**; pre-register the **controllability pilot** as the open Path-3
  branch; flag iOS-primary as an undecided platform fork.

The honest one-line verdict the whole deliverable earns: **a small on-device model can carry
a reliable narrative-for-a-downstream-task feature today — if you build the framework, enrich
the data, and accept a day-to-day variety floor that you cross either by moving up a model
tier (the product answer) or by training the small model to obey (the open research
question).** Which of those two you run next is the first decision of whatever comes after
this investigation.
