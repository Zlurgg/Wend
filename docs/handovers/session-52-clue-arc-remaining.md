# Session 52 handover — the clue arc, remaining work

> **Cold-pickup for a fresh session** ([[feedback-session-separation]]). S51 did the baseline read + the
> FORAGER/ARCHITECT prompt levers of the bench clue-tuning arc ([`clue-bench-tuning`](../plans/clue-bench-tuning.md)).
> The prompt-side steering work is **done and committed**; what's left is one data/pipeline lever, two
> small prompt tightens, and the plan's closing steps. Two-track unchanged: bench game path + clue
> runners only; harness untouched; E2B.

## What S51 finished (done + committed)

- **Baseline read** — 10 random worldwide places via the `runBatch` (×10) dev button; per-lens
  good/weak/bad with the guesser question. TRANSIT + LINGUIST already strong (data-fired); FORAGER +
  ARCHITECT were the weak lenses.
- **FORAGER country steering** (commit `9df9ed7`) — hand `PlaceContext.country` to FORAGER/ARCHITECT as
  steering (never printed, mirroring the itinerary opener's discipline). Non-English → the local dish
  (stamppot/udon/babi guling over the Italian/Chinese options). Fixed the wrong-country red-herring class.
- **FORAGER region steering for English places** (`9df9ed7`) — English-speaking countries are too diffuse
  a unit; steer by *this place/region* instead. Trigger = `language English-or-null`. A **bounded win**:
  London → fish & chips (clean), but multicultural suburbs (Parramatta → cendol) still point abroad —
  inherent, and the map-pin scoring blunts a single off food clue. Kept.
- **Nationality-leak tighten** (`9df9ed7`) — the no-name rule now also forbids the demonym ("Dutch"/"Italian").
- **Hawaiian data-layer bug** (`9df9ed7`) — a stale 7-day cache served "United States / Hawaiian" for
  Winter Haven FL → an "Aloha" LINGUIST clue for Florida. The *resolution* logic was already correct
  (live US P37 → null); versioned the `PlaceContext` cache key (`wikidata-v2::`) to invalidate stale
  entries. **Shared data layer → fixes the opener too.** Validated: US now resolves null, region-steers,
  no Hawaiian; Chatham Islands correctly → Māori.
- **ARCHITECT rework** (commit `554c7b4`) — (a) prefer a distinctive landmark over an everyday structure
  (shop/supermarket/car park/convention centre); (b) lead with what KIND it is + one VISIBLE feature
  (tower/dome/spire/roofline/facade), not the material; a first pass over-corrected into hedgy
  purpose-speculation + a type-confab (brewery→"church"), so the committed version says only what's
  visible and forbids guessing purpose/type. Validated over two batches: hedge + confab gone, landmark
  selection working, form-led descriptions.

**Reads (local, gitignored):** `docs/test-results/session-51-clue-baseline/` — `BASELINE-READ.md`,
`LEVER2-READ.md`, `LEVER2B-READ.md`, `LEVER2C-VALIDATION.md`, `ARCHITECT-V2-READ.md`, `ARCHITECT-V3-READ.md`.

## What remains (this session's work, in priority order)

### 1. Reserve enrichment — the highest-value lever (DATA/pipeline, not a prompt)
**The single biggest remaining limiter, and it hits BOTH ARCHITECT and FORAGER.** The clue reserve is the
opener's *leftovers* (menu − opener stops / the S38 enrichment distill), so the **opener uses the best
buildings + food as its stops**, leaving clues the weaker material. Symptom: ARCHITECT **skipped 3/10 at
architecturally RICH places** (Tokyo/Asakusa = Sensō-ji, Guanajuato = UNESCO colonial city, Tromsø =
Arctic Cathedral) because their iconic buildings were opener stops, not in the clue reserve; FORAGER hits
the same on thin-eatery places. The S38 **#3 "separate richer clue distill"** (`enrichForClues`, relaxed
caps, minus the opener menu) was meant to address exactly this — check whether it's actually surfacing
distinctive *buildings* (it currently leans food) and whether it should pull the opener's own iconic stops
back in as clue material (they're not "used up" for a guesser who never saw them). Scope: a data change in
`GameSession.enrichForClues` / `WikivoyagePrimaryFetcher.fetchClueEnrichment` — measure with the same
batch-read loop. [[feedback-ai-driven-choices]] (structure only; model makes the semantic calls).

### 2. LINGUIST — two small prompt slips (cheap)
Pre-existing, surfaced across the S51 reads (LINGUIST otherwise strong):
- **Names the source language** — Brocken: *"means weather in German"* (the prompt says don't name the
  language). Düsseldorf *"means X in English"* is the gloss meta-language → fine; the *source* naming isn't.
- **Transcribes a town-name sign** — Klaksvík: *"Þetta er Klaksvík"* ("This is Klaksvík") spells the town.
  The prompt already says "do not transcribe a sign that just spells the name of the place" — tighten so it
  holds. Instruct-don't-explain ([[feedback-prompts-instruct-not-explain]]).

### 3. ARCHITECT gate — events-only reserve (minor)
Copenhagen's ARCHITECT reserve was all *events* (Kulturnatten, Workers Day…) yet it fired and
confabulated "Nyhavn, a harbor building". The viability gate should skip when the reserve has no actual
building. One-line-ish gate/material check.

### 4. Plan closing steps (from `clue-bench-tuning.md`)
- **Step 3 — reconcile to the map-pin role:** judge clues as *location-narrowing hints* (how much they
  narrow region), not defect-free. Under distance scoring the bar shifts; a single off food clue is fine.
- **Step 4 — reconsider the lens set:** is 4 the right set now `PlaceContext` exists? A country-fired lens?
  Decide on evidence, don't pre-commit. (TRANSIT decision recorded: left un-steered — data-fired, strong,
  no wrong-country failure, so no country-leak surface added. Revisit only if a read shows a need.)
- **Arbiter:** default = human good-clue read ([[feedback-good-clue-not-no-defects]]); formal = guesser-eval,
  **explicit-only** ([[feedback-guesser-eval-explicit]]).

### 5. Parked beyond the arc
- **Whole-prompt cleanup pass** (opener + clue) applying instruct-don't-explain + A/B that it doesn't
  regress ([[feedback-prompts-instruct-not-explain]], #23).
- **`leaksLocation` reuse for clues** — the opener's deterministic country-leak guard could back the clue
  picker (`pickBestCandidate`) instead of prompt-only (catches the "Dutch/Italian" adjective slips). See
  the plan's reuse checkpoint.

## Output → Track-B
The validated/tuned set (country+region-steered FORAGER, reworked ARCHITECT, data-fired TRANSIT/LINGUIST)
is the reference `E2BNarrator.clue` re-implements in the clean build. This arc de-risks that component.

## How to run (the read loop)
1. `./gradlew :androidApp:installDebug`, launch Wend, tap **Run baseline batch (×10) (dev)** (`GameScreen.kt`;
   `BATCH_COUNT`). Serial on one engine (~few min). User drives the device ([[feedback-harness-driving]]).
2. Pull + clear device: `adb pull …/files/game-sessions/` then `adb shell rm …/game-sessions/*.json`
   (move-not-copy convention). Land in `docs/test-results/session-51-clue-baseline/<subdir>/` (gitignored).
3. Read FORAGER/ARCHITECT (+ steering context + reserve options) — the S51 python extractors in the reads
   are the template (steer-mode / options / material+hedge scan). Judge with the guesser question.

## Read-first
- [`clue-bench-tuning`](../plans/clue-bench-tuning.md) — the arc plan (+ the reuse-from-openers checkpoint).
- `harness/Prompts.kt` — `ClueLens` (FORAGER/ARCHITECT `steerByCountry`, ARCHITECT rework), `ClueGrounding`,
  `buildClueCellUserMessage` (country/region steering line).
- `game/GameSession.kt` — `generateClue` (threads country/language/steerByRegion), `enrichForClues`
  (the reserve — lever 1), `runBatch`.
- `harness/WikivoyageFetcher.kt` — `fetchPlaceContext` + `PLACE_CONTEXT_CACHE_VERSION`, `firstClaimEntityId`
  (P37 filter), `fetchClueEnrichment` (lever 1).
- See [[project-clue-gate-principle]], #2 constrained-RAG, #16, #23.
