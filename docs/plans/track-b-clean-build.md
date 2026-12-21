# Track-B clean-build plan — the product Wend, seeded by the bench

> **⚠️ RE-BASE — this doc is E2B-framed; the model is now Bonsai (S74 GO; re-base decisions locked S75).**
> The product model is **Bonsai-4B-Q1_0 on mainline llama.cpp, GPU-first / CPU-fallback (Adreno OpenCL)**,
> bundled as a 572 MB install-time asset pack — NOT E2B on LiteRT fetched-at-first-run. So below, read
> **`:narrator-e2b` → `:narrator-bonsai`**, and the model-adaptation layer as **Bonsai's tuned scaffolds**
> (opener v4 validated; clue + verdict still to tune), not the E2B compensation stack (which Bonsai sheds —
> [[feedback-subtract-dont-port-for-new-model]]).
>
> **S75 DECISION — the cross-platform fork COLLAPSES: one `:narrator-bonsai` serves BOTH platforms.**
> Bonsai on llama.cpp runs on Android (JNI) and iOS (Swift bindings), so the `:narrator-e2b`(Android) +
> `:narrator-pcc`(iOS) **two-narrator split is dropped** for a **single `:narrator-bonsai`** with an
> `expect/actual` load-path (JNI/Swift); weights + tuned scaffolds + leak policy live in `commonMain`.
> **PCC (and its pending entitlement) is OFF the critical path** — a possible later premium tier behind
> the same seam, not the iOS story. So the `:narrator-pcc` module + the "non-blocked on the entitlement"
> framing below are **superseded**: the build is non-blocked because it ships the *same* narrator on both
> platforms, not because it defers iOS to PCC.
>
> Device range is scoped to modern-GPU flagships (min spec ≈ SD 8 Gen 1). Re-base plan + resolved
> questions: [`bonsai-pipeline-rebase`](bonsai-pipeline-rebase.md) (S75). The data-layer /
> map-pin-Haversine / eval-instrument / methodology spine below is model-agnostic and stands as written.

> **Written S50 (2026-07-10). A planning doc, no code ([[feedback-session-separation]]).** The E2B
> bench work has reached its natural close: the itinerary content pivot is validated (S47) and the
> opener is finalised (S48–49, ROTATE-v2 sense-lens wired as default). This plan specifies the **clean,
> separate product build** the bench seeds — the deliverable shape acknowledged at S13.3 (*"the future
> product inherits the methodology and the lessons, not the code"*). It is the architecture-and-
> sequencing spine; it is **not** a build session and **not** a refactor of this repo.
>
> Read alongside: [`wend-product-vision.md`](wend-product-vision.md) (the game-shape half — map pin,
> images-as-clue, two-track split), [`itinerary-opener-spike.md`](itinerary-opener-spike.md) (the
> validated opener), [`random-wikivoyage-location.md`](random-wikivoyage-location.md) (the substrate),
> and the [deliverable Parts 1–3](../deliverable/) (the methodology this build is the applied form of).
> Handover that scoped this session: [`session-50-track-b-clean-build`](../handovers/session-50-track-b-clean-build.md).
>
> **Parked concept (S58):** the PCC tier's "drive its own retrieval" option has a design of its own —
> **model-driven / agentic retrieval** (the model selects categories, never names the hidden target;
> the portable core services them behind the `PlaceNarrator` seam). It is a narrator-adapter concern,
> not a core change. Full write-up + the E2B-breakpoint probe:
> [`agentic-retrieval-pcc.md`](agentic-retrieval-pcc.md).

## The two tracks (the non-negotiable frame)

- **This repo = the bench.** An E2B research artefact — every prompt tuned to one small on-device
  model's failure modes. **Keep it; don't gut it.** It stays the place we measure model behaviour.
- **The product = a clean, separate build**, in its own codebase, with product conventions,
  architecture, and a Compose Multiplatform UI. It **inherits the validated design + the methodology,
  re-implemented — not the spike code copied over.** Nothing in this plan asks for a bench refactor.

The portfolio narrative that makes the split strong (from product-vision): **the mechanic is derived
from the on-device limitation, not bolted on.** The investigation measured that the small model cannot
referee a guess ([[e2b-voice-not-referee]]) → the product makes the verdict deterministic geometry (a
map pin + distance) and lets the model do only what it's measured to be good at: voice. The design *is*
the research, applied.

## The load-bearing architectural principle — separate the portable core from the model-adaptation layer

This session's sense-lens work made the principle concrete and urgent. In the bench, a large fraction
of the "opener code" is **E2B-compensation scaffolding** — machinery that exists only because one small
model has a single-register, low-reasoning default. S33's AFM gate showed the product-target model
(PCC/AFM) needs **none of it** (0 gesture tic, both E2B floors fixed). Yet in the bench that scaffolding
is **entangled with the general pipeline**: `game/GameSession.kt` reaches directly into the `harness/`
package for the data layer *and* the prompt stack, undifferentiated (it imports `Persona`, `SenseLens`,
`senseLensInstruction`, `buildItineraryUserMessage`, `Appetite`, the clue runner, and the Wikivoyage
fetcher all from the same namespace).

**The clean build must keep them apart, so swapping the model is deleting a layer, not untangling one.**
Concretely, two strata:

### Portable core (model-agnostic — transfers to any tier, PCC/AFM/E2B/hosted)

- **The data layer.** Random Wikivoyage place selection; article resolution; the structured-listing
  distill (`parseListings`/`balanceListings` — retrieval + structural parse, no model semantics);
  `PlaceContext` (Wikidata P17→P37 country/language); the Commons postcard image + attribution; the
  eateries / get-around reserve. *(Note: the distill's **prompt** is a model call and is technically an
  adapter concern, but the fetch+parse scaffolding around it is portable — see the boundary below.)*
- **The pipeline shape.** `fetch place → resolve context → stops/reserve → generate → leak-check →
  present`. One orchestration, written once.
- **The game loop + guess mechanic.** opener → drop a pin → clue/hint → reveal; **map-pin + Haversine
  distance** (distance IS closeness; the model never referees; `GuessMatching.kt` is deleted; the graded
  ladder becomes a distance-derived scoring overlay). See product-vision "The keystone."
- **The leak *policy*.** *What counts as a leak* (bare-location statement; printing the country name;
  fame-relative named-features-are-clues) is a model-agnostic product rule ([[feedback-answer-leak-definition]]).
  *(The **enforcement mechanism** — generate-N-and-pick-clean — is an adapter concern; see below.)*
- **The evaluation instruments.** The session recorder, the batch runner, the guesser-eval
  (`tools/guesser_eval`), and the "what gave it away" opener-quality instrument (product-vision).
- **The methodology findings** — these *are* the deliverable, and they are portable:
  - constrained-RAG, name-first (#2);
  - *judgement is data; the model is the voice* — compute verdicts, don't ask for them (S42–S44);
  - **the model is the voice, but you can pick and weight *which of its voices*** by naming channels
    not words (the S49 sense-lens finding, register edition — constrained-RAG extended from facts to
    register). This one is *realised as* E2B scaffolding but *stated as* a portable principle.

### E2B model-adaptation layer (swappable — sheds on a bigger model)

All of this compensates for E2B's single-register, low-reasoning default, and is re-implemented behind
the adapter interface (below), **not copied verbatim**:

- the ROTATE-v2 sense-lens register knob;
- the touch/gesture reflex (which the layer *could* suppress — we chose not to on E2B; S49);
- appetite × form; the form shapes;
- the two-stage planner/writer gating (already superseded on the game path by the single-generation
  itinerary — S46 — but the *pattern* is E2B-shaped);
- the multi-candidate generation + leak-pick machinery (`ITINERARY_ATTEMPTS = 2`, the N-attempt loop);
- the various `#16`-driven prompt conditions (condition-not-example phrasing, march suppression, etc.);
- the clue-lens gates + `MultiCandidateClueCellRunner`.

S33's gate is the evidence that this whole stratum is E2B-shaped: the product model produces the same
result with a plain prompt and one call.

## The concrete module boundary — the `Narrator` seam

The handover proposed *"a `RegisterAdapter` / prompt-scaffolding interface the generate step calls."*
**Refinement (worth surfacing): put the seam at the *narrative product*, not at the *register string*.**
The register knob is only one of the things that sheds — the multi-candidate loop, the leak-pick
enforcement, the sense-lens, the gates, and the two-stage gating *all* shed together, and they're
interdependent (the leak-pick exists because E2B leaks; a PCC narrator may do N=1 with no pick). If the
seam is a `RegisterAdapter` that only returns a register string, the pipeline still owns the
multi-candidate loop and the gates — i.e. the scaffolding stays in the "portable" core and you're back
to untangling. Seam it one level up.

**The interface (product-core, model-agnostic):**

```
// core (commonMain) — the pipeline depends only on this.
interface PlaceNarrator {
    /** Produce the opener text for a place. The impl owns whatever prompting,
     *  sampling, multi-candidate, leak-picking, and register control that takes. */
    suspend fun opener(place: PlaceData, leakPolicy: LeakPolicy): NarratedText

    /** Produce one clue for a lens, or null if this place can't support it
     *  (the viability gate lives inside the impl — [[project-clue-gate-principle]]). */
    suspend fun clue(place: PlaceData, lens: ClueLens, leakPolicy: LeakPolicy): NarratedText?

    /** Voice a handed verdict — "what gave it away" (the good side of the judgement
     *  axis: the model phrases a computed answer, never computes it). */
    suspend fun explainGiveaway(place: PlaceData, guess: GuessResult): NarratedText
}
```

- **`PlaceData`** is the portable-core value the data layer produces: stops, eateries, get-around,
  `PlaceContext` (country/language), image, coordinate. Model-agnostic.
- **`LeakPolicy`** is the portable-core rule (what's a leak). The narrator *uses* it; both a leaky small
  model and a clean big model must respect the product rule, so the policy is shared — but *how much
  enforcement effort* (retry N, or trust) is the narrator's business.
- **`E2BNarrator`** (the first impl) is where the entire adaptation layer lives: the `GUESS_ITINERARY`
  persona, the ROTATE-v2 sense-lens, `ITINERARY_ATTEMPTS = 2` + leak-pick, the clue-lens gates + prompts.
  It is a straight re-implementation of the validated bench behaviour, *contained*.
- **`PccNarrator` / `AfmNarrator`** (later) is near-empty: build a plain itinerary prompt from
  `PlaceData`, one call, no sense-lens, likely no multi-candidate. The "one-line model swap" S33
  promised, made real at the code boundary — **select the narrator impl; the pipeline is untouched.**

Platform note: the narrator impls are platform + model specific (LiteRT-LM = Android; PCC = iOS), so
this seam is also the natural `expect/actual` line the on-device notes already contemplate. The `core`
module is `commonMain`; each narrator is its own module/target.

**Proposed module split — SUPERSEDED, see the S75/S78 table below.** *(original, E2B-framed:
`:core` commonMain · `:narrator-e2b` androidMain · `:narrator-pcc` iosMain · `:app` Compose MP.)*

**Current module split (S75 single-narrator + S78 native front-ends):**

| module | contents | depends on |
|---|---|---|
| `:core` (commonMain) | pipeline orchestration, the **category-addressed data layer** (`get(category, anchor)` — S78), `PlaceNarrator` interface, `LeakPolicy`, map-pin + Haversine guess mechanic, the clue ladder, recorder, eval hooks | — |
| `:narrator-bonsai` (commonMain + `expect/actual`) | the Bonsai scaffolds (opener v9 / clue / verdict v6) + the llama.cpp GPU-first/CPU-fallback load path — **JNI on Android, Swift bindings on iOS**; weights, scaffolds and leak policy shared | `:core` |
| Android app (Compose) | native front-end | `:core` + `:narrator-bonsai` |
| iOS app (SwiftUI) | native front-end | `:core` + `:narrator-bonsai` |

The pipeline in `:core` is written once against `PlaceNarrator`; each front-end is a thin UI over it.

> **S78 decision (user) — NATIVE front-ends, not Compose Multiplatform.** The bench is CMP; the *product*
> is a shared KMP engine with **SwiftUI on iOS and Compose on Android**. Rationale: platform-idiomatic
> feel, no CMP-on-iOS maturity risk, and the map layer diverges per platform anyway (the bench uses
> MapLibre Compose). Cost is building the UI twice — cheap here, since the app is a map pane and a chat
> thread. It sits cleanly above the S75 seam.
>
> **S78 data-layer shape.** Build it **category-addressed** so the served (B) and model-driven (A)
> retrieval paths are the *same* layer called differently — B calls it in a fixed order, A lets the model
> call it, and adopting A later is a **narrator** change rather than a data-layer rebuild. Two rules the
> layer owns because the model cannot: **enforce the category enum**, and **never answer an unserviceable
> request with silence** — return an explicit "not available" (the model cannot tell a gap from a fact and
> will fill silence with a confident fabrication). See
> [`session-78`](../dev-logs/sessions/session-78-agentic-capability-probe.md).

## Carry vs re-implement vs drop — the bench inventory

The portable core is **carried** (ported to product conventions); the adaptation layer is
**re-implemented behind the `E2BNarrator`** (not copied verbatim); some bench-only machinery is
**dropped**. This is an inventory, not a file-move list — the product is a fresh codebase.

| bench artefact | disposition | into |
|---|---|---|
| `WikivoyagePrimaryFetcher` / `WikivoyageClient` / `WikivoyageCache` (fetch, resolve, `parseListings`/`balanceListings`, `PlaceContext`, image, eateries, get-around) | **carry** | `:core` data layer |
| `WikidataClient` (P17→P37 country/language) | **carry** | `:core` data layer |
| `AnchorPicker` / `RandomWikivoyageAnchorPicker` / `classifyForRandom` (random worldwide substrate, S46) | **carry** | `:core` (place source) |
| the pipeline shape in `GameSession` (fetch → context → generate → present → record) | **carry (re-expressed)** | `:core` orchestration |
| `SessionRecorder` + record types; `runBatch` batch runner | **carry** | `:core` eval instruments |
| `tools/guesser_eval`; the "what gave it away" instrument (new) | **carry / build** | eval (Python + core hook) |
| leak *policy*: `detectBareLocationLeak`, country-name check (the *rules*) | **carry** | `:core` `LeakPolicy` |
| `GUESS_ITINERARY` persona + `buildItineraryUserMessage` | **re-implement** | `E2BNarrator` |
| ROTATE-v2 sense-lens (`SenseLens`, `senseLensInstruction`) | **re-implement** | `E2BNarrator` (opener register) |
| `ITINERARY_ATTEMPTS`=2 + the leak-pick loop (enforcement) | **re-implement** | `E2BNarrator` |
| clue lenses + `MultiCandidateClueCellRunner` + `ClueGate` + gate/gen prompts | **re-implement** | `E2BNarrator` (clue path) |
| `GemmaEngine` + `ModelStaging` (LiteRT-LM load/stage/cache) | **carry (as narrator plumbing)** | `:narrator-e2b` |
| appetite × form (`Appetite`, `OPENER_FORM_SHAPES`, `TwoStageOpenerRunner`) | **drop from the game path** (superseded by the itinerary opener, S46); keep in the **bench** only | — (bench-only) |
| `GuessMatching.kt` (binary name-match, synonym lists) | **drop** | — (replaced by Haversine) |
| the whole `harness/` research surface (Batch, Scorer, Picker, FormRotationRunner, QaSpikeRunner, HarnessScreen, OverpassClient, `twentyq/`) | **drop** (stays in the bench repo; not in the product) | — |

**Why re-implement, not copy, the adaptation layer:** the bench prompts carry E2B-specific artefacts
(the `#16` crystallisation guards, the march suppression, the leak-pick) that a re-read against the
product model may prune. Re-implementing behind the interface forces the boundary to be clean and lets
the E2B behaviour be a *validated reference*, not a frozen dependency.

## Core-v1 the map-pin guess mechanic (from product-vision)

The keystone, ported directly (product-vision "The keystone" — read it for the full reasoning):

- The guess **is** a coordinate (map pin); the answer **is** a coordinate (anchors carry `lat/lng`;
  random Wikivoyage articles expose coords via the same fetch). The verdict is **Haversine on two
  points** — pure geometry, zero model.
- **`GuessMatching.kt` and its complexity are deleted** — no synonym lists, no two-sided guess
  resolution, no binary town-matching.
- **The graded country→region→town ladder (S45 step 2b) is downgraded** to a *distance-derived scoring
  overlay* — band the distance into "right country / right region / bullseye" for friendly feedback,
  derived from distance, not separate ground-truth. (The `PlaceContext` country/region is available if
  a band wants to name the country, but the *score* is distance.)
- **The model-as-referee probe is off the critical path** (optional flourish, not a dependency). This
  is the applied form of the judgement axis: *compute the verdict, let the model phrase it.*
- **Scoring:** Haversine distance + a clue budget (clues spend score — clues as currency). Progression
  (streaks / collection / persona unlocks) is additive and deferred.

## The opener component (built first — it proves the split)

The opener is the proven, finalised piece, so it is built first and **establishes the portable-core /
`E2BNarrator` boundary**:

- **Pipeline (`:core`):** random Wikivoyage place → resolve `PlaceContext` + image + channel data →
  hand `PlaceData` to `narrator.opener(...)` → run the leak policy → present with progressive
  paragraph-by-paragraph reveal (S40) + the postcard image + per-image attribution.
- **`E2BNarrator.opener`:** the validated S47 itinerary pipeline + **ROTATE-v2** as the opener register
  (the E2B adapter's opener knob) + `ITINERARY_ATTEMPTS`=2 leak-pick, with country/language steering
  and the four data-fired channels (see/do, eat, transit, language) as the model's palette.
- **What the bigger-model narrator drops:** ROTATE-v2, the multi-candidate loop, the `#16` conditions —
  a plain prompt + one call (S33). Same pipeline, thinner narrator.

## The clue component — bench-tuned first, then ported (S50 re-sequence)

> **Re-sequenced S50 (user call): a bench clue-tuning arc runs BEFORE this clean build**, mirroring the
> opener (S37→S49 was iterative, not one clean pass). Clues are reconciled + tuned on the finalised
> itinerary pipeline + random-worldwide places on the **bench** first, then the *validated* set is what
> `E2BNarrator.clue` re-implements here. Plan: [`clue-bench-tuning`](clue-bench-tuning.md). The reasoning
> below still holds for *where clues sit in the clean build* — they're the next component on the same
> `PlaceNarrator` base — it's the *validation* that moves earlier (bench, not clean-build-only).

**Where the clue work sits: after the opener, on the finalised opener base — inheriting a bench-validated
set, not re-discovering it.** Recorded here so it isn't re-decided:

1. **The transferable lessons already apply to clues.** The S37 clue set is *reserve-grounded,
   name-first* (constrained-RAG #2) — the same discipline the opener's agency finding restated. The
   clue prompts don't need re-discovering; they need **reconciling** with (a) the itinerary pipeline
   (S46–49 changed the opener and added `PlaceContext`/eateries/get-around — the clue lenses consume the
   *same* reserve) and (b) the **map-pin role**: with distance-as-closeness, clues become *hints that
   narrow location* and the model-as-referee is off the critical path, so clue design is downstream of
   the map-pin mechanic, not the old binary-match one.
2. **Clues share the opener's data layer + adaptation layer**, so they are the **next component on the
   same clean architecture**, reusing the boundary — not a bolt-on. `narrator.clue(place, lens)` lives
   behind the same seam; the viability gate is *inside* the impl ([[project-clue-gate-principle]]:
   narrate-from-retrieval, not judge-from-recall — the S46 LINGUIST data-fire is the pattern). The
   sense-lens register knob is opener-specific (multi-stop narrative register-sameness); a single-
   observation clue doesn't have that problem, so the clue adapter is **lighter** but lives in the same
   layer.
3. **Sequence:** Track-B architecture → clean-build the **opener** on it (proves the split) → **clues**
   as the next component on the same base, reconciled to the itinerary pipeline + map-pin role. Clue
   *tuning* is its own read pass via the guesser-eval (explicit-only — [[feedback-guesser-eval-explicit]]),
   but it **inherits the pattern** rather than re-litigating it.

## The random-worldwide substrate (S46, carried)

The place source is the validated random Wikivoyage selection (`random-wikivoyage-location.md`): pool =
Guide/Star **place-type** categories (cities/districts/parks/rural areas), `classifyForRandom` listings
floor, bounded re-roll → curated fallback. Carried into `:core` as the place source. The curated corpus
is bench-only (A/B needs fixed places) and does **not** travel to the product except as a fallback /
onboarding set (open question 2). The map pin is what makes the random substrate *playable* — the S46
finding (random obscure places are hard to *name*) is dissolved by distance scoring, not by more opener
tuning.

## Images — a graded clue tier + postcard (from product-vision)

Ported as designed (product-vision "Images"): the Commons lead image is a **fame-relative clue**, not a
giveaway ([[feedback-answer-leak-definition]]), and the map pin makes it *safe* (an expert who
recognises it and pins well *earned* the score; a casual gets partial). Images belong in the
narrative/clue flow (the postcard), not reveal-only. The player does the seeing — **no vision model on a
panorama** (that's GeoGuessr + the B-tier cost; the line that keeps Wend clear of both). Levers: crop as
a giveaway dial; images as budgeted clues / progressive reveal. Cost: a per-image attribution UI.
**Open (deferred):** which images are clue-safe vs giveaway is a *semantic* judgment → the model's call
to rank ([[feedback-ai-driven-choices]]), not a hardcoded filter — flagged, not decided (open question 1).

## The model target + platform question (the adapter makes this non-blocking)

- **The product target is a bigger, private model** — Apple PCC / AFM (tier B2/A2, the deliverable's own
  recommendation; [[project-afm-gate-criterion]], [[project-ios-cloud-tier]]). PCC access is
  **entitlement-gated** (paid Apple Developer Program → Small Business Program → PCC entitlement → Xcode
  27); the entitlement was applied for and is **awaiting Apple's grant** — the long pole, out of our
  hands.
- **The adapter boundary makes the build model-agnostic, so it is NOT blocked on the grant.** Build the
  product against the **`E2BNarrator`** now (LiteRT-LM on Android — the model we have, fully validated),
  with the whole `:core` pipeline + map-pin + UI real and playable. When the entitlement lands, add
  `:narrator-pcc` and flip the wiring — the pipeline doesn't change. This is the concrete payoff of the
  seam: the clean build ships an A1 showcase now and graduates to B2 later by *adding a module*.
- Platform — **SUPERSEDED (S75 + S78).** *(original: KMP + Compose Multiplatform, Android-first with an
  iOS/PCC graduation path.)* The product is a **shared KMP engine with native front-ends** (SwiftUI iOS /
  Compose Android), and **one `:narrator-bonsai` serves both platforms**, so there is no Android-first
  graduation path any more — both ship the same narrator. PCC is off the critical path (a possible later
  premium tier behind the same seam).

## Sequencing (each phase its own session — [[feedback-session-separation]])

0. **Bench clue-tuning arc** ([`clue-bench-tuning`](clue-bench-tuning.md)) — reconcile + tune the 4-lens
   set on the finalised itinerary pipeline + random-worldwide places, on the **bench**, iteratively (the
   opener's arc, applied to clues). Produces the validated clue set the clean build's clue component
   inherits. **Runs before the clean build starts.**
1. **This plan** — the architecture + carry/drop inventory + the `Narrator` seam. *(done here.)*
2. **Scaffold the clean build** — new codebase/modules (`:core`, `:narrator-e2b`, `:app`), the
   `PlaceNarrator` interface, `PlaceData`/`LeakPolicy` types, the data layer ported. No UI yet.
3. **The opener component** — the pipeline end-to-end against `E2BNarrator.opener` (itinerary +
   ROTATE-v2), progressive reveal, postcard image. Proves the split.
4. **The map-pin guess mechanic** — map/pin UI + Haversine scoring + distance-band overlay; delete
   `GuessMatching`. Now it's a playable loop.
5. **The clue component** — `narrator.clue` + the reconciled lens set + viability gates, on the same base.
6. **The "what gave it away" / guesser-eval instrument** — opener-quality measurement (its own spike).
7. **Later / deferred** — the `:narrator-pcc` module (on entitlement) + production hygiene (below).

Each phase: I prep + analyse, the user drives the device/harness where a run is needed
([[feedback-harness-driving]]); build + tests green at each close.

## Out of scope (explicitly)

- **Not building anything this session** — planning only.
- **Not re-tuning E2B** — the opener is finalised; further E2B squeezing is bench-polishing the product
  model erases (S49 close).
- **Not the deliverable write-up** — Parts 1–3 exist; a later fold-in session adds the S48–49 register
  finding (the judgement axis is already in, S44).
- **Production hygiene → its own later phase** (`wend-v1.md`): Wikimedia Enterprise + CC BY-SA
  attribution/share-alike; per-image Commons attribution; onboarding + tutorial; model-download UX;
  crash reporting; privacy policy; store assets. Not this plan.

## Open design questions (carried from product-vision, for the build phases)

1. **Image clue-safety selection** — model-ranked vs crop-based vs difficulty-tiered.
2. **Curated vs random anchor mix** — curated for onboarding/daily, random for open play; where's the
   line, and does difficulty pick between them?
3. **Difficulty model** — clue budget, crop tightness, famous-vs-obscure selection, and a text-redaction
   "blur" dial (S47 — safe *only because* of the map pin) all compose here.
4. **Progression / gamification** — streaks, country-collection; user-facing collectible personas are a
   separate additive layer (the internal appetite crew stays hidden authoring — [[project-persona-voice-only]]).
5. **Production data posture** — Wikivoyage public API is fine for a PoC; commercial ship needs
   Wikimedia Enterprise + CC BY-SA + per-image Commons attribution.

## Read-first (for the build sessions)

- [`wend-product-vision.md`](wend-product-vision.md) — the game shape (map pin, images, "what gave it
  away", two tracks).
- [`itinerary-opener-spike.md`](itinerary-opener-spike.md) — the validated opener (what `E2BNarrator.opener`
  re-implements).
- [`random-wikivoyage-location.md`](random-wikivoyage-location.md) — the substrate.
- [deliverable Part 1](../deliverable/part-1-methodology.md) (the portable methodology), [Part 2](../deliverable/archive/part-2-breakpoint-map.md)
  (the tier map — why the adapter graduates A1→B2), [Part 3](../deliverable/archive/part-3-planning.md).
- Bench code that the carry-list ports: `game/GameSession.kt` (the pipeline to re-express),
  `harness/WikivoyagePrimaryFetcher.kt` / `WikivoyageClient.kt` / `WikidataClient` / `AnchorPicker.kt`
  (the data layer to carry), `harness/Prompts.kt` (`GUESS_ITINERARY`, `SenseLens`/ROTATE,
  `buildItineraryUserMessage`, the clue lenses — the adaptation layer to re-implement behind
  `E2BNarrator`), `game/GuessMatching.kt` (to delete), `WendApplication.kt` (the DI shape to mirror).
- Principles: #2 (constrained RAG), #16 (conditions-not-examples — an E2B artefact that may prune on the
  product model), [[feedback-ai-driven-choices]], [[feedback-judge-content-not-shape]],
  [[e2b-voice-not-referee]], [[project-clue-gate-principle]], [[feedback-guesser-eval-explicit]],
  [[feedback-session-separation]].
