# Session 13a — End-to-end product-loop spike (and what it surfaced)

The first user-facing screen of Wend and the first time the OSM → on-device-LLM → UI pipeline ran outside the harness. Two artefacts came out: working game code (`uk.co.zlurgg.game.*`) and a set of investigation observations that turn out to be more consequential than the code.

## What got built

- **`WendApplication`** at the root package — owns `GemmaEngine`, `OverpassClient`, `LiveOverpassFetcher`, and `GameSession` so the new game activity and the existing harness activity share one model load. Eagerly loads the model on `onCreate`; exposes `engineLoadState: StateFlow<EngineLoadState>` for both activities to observe.
- **`GemmaEngine` refactored**: `load()` is now idempotent (handover failure-mode 6 mitigation), and a new `cancel()` calls `Conversation.cancelProcess()` on the in-flight call so background prefetch tears down cleanly on game-end without waiting ~3-4 min for the current cell.
- **`GameSession`** orchestrates the live opener (single-anchor invocation of `TwoStageOpenerRunner`), the background-prefetched clue cells (per-lens invocations of `MultiCandidateClueCellRunner`, serial because LiteRT-LM 0.12.0 enforces one Conversation at a time), guess submission, anchor-leak detection on revealed clues, and end-game state. Not an Android `ViewModel` — the engine + in-flight conversation must survive activity recreation, which `ViewModelScope` doesn't guarantee cleanly with native long-running calls.
- **`GameScreen`** single Compose surface with 5 phase states (IDLE / LOADING_OPENER / ASKING / REVEALED / ERROR). Observes the session's StateFlow. Includes the system-bars padding fix surfaced during playtest, defensive paragraphing for openers the model occasionally returns as a single block, and a 13a-only "Play again" dev affordance flagged for removal when 13b/13c persistence lands.
- **`guessTokens()`** + unidirectional `matchesGuess()` (decision 8 of the handover) — a sibling to the scorer's `anchorTokens()` designed for guess validation rather than leak detection. Drops generic geographic stop-words (`town`, `lake`, `district`, etc.), splits anchor labels on `/` so "Lake District" still wins on `Lake District / Keswick`, uses unidirectional `guess.contains(token)` so "Town" can't win against `Edinburgh Old Town`. 11 unit tests cover the seed-list trace table.
- **Error-kind branching** added mid-playtest after the first observed Overpass 504 surfaced. `ErrorKind` enum (OVERPASS_DOWN / AREA_TOO_QUIET / MODEL_FAILED / UNKNOWN) maps `TwoStageOpenerRunner`'s `SampleError.stage` to the user-facing copy. "Pip couldn't find anywhere to go today" reads as "no features around" but the actual failure was the server being unreachable — distinguishing the two is the difference between "try the same anchor" and "wait a minute."
- **Overpass retry backoff** — 5s before attempt 2, 10s before attempt 3, wired via the existing `LiveOverpassFetcher.delayBetween` callback that was no-op before. Gives the public instance a chance to recover instead of hammering it.

`HarnessActivity` was adapted to read the engine + overpass client from `WendApplication` rather than owning them itself. Both activities ship as launcher entries so probe work stays one-tap from the drawer.

The end-to-end loop works: live anchor pick → live Overpass fetch → two-stage planner+writer opener → opener renders → background prefetch starts → user types guesses + asks for clues → reveal. 1095 lines added across 10 files (commit `880fff7`).

## What the playtest measured

Playtest ran on the Pixel 8 emulator first, then moved to a real device (OnePlus CPH2581, Android 16). Quick observations from across several games:

- **Wall-clock per opener**: ~45-90s on the emulator from "Pip is heading out" to opener rendering. Comparable on the OnePlus. Mostly inference time; Overpass adds ~5-15s when it succeeds.
- **Wall-clock per clue cell**: confirmed ~3-4 min per cell as the handover's failure-mode 3 estimated. Background prefetch matters — if the user reads the opener for 30-60s before tapping ask, the first clue is usually already queued.
- **Overpass 504 frequency**: hit within the first dozen game starts on the public `overpass-api.de`. Three consecutive attempts to the same coord all 504'd before the retry exhausted. Server-side issue, not thin-menu, not a code bug.
- **Paragraphing variance**: one opener came back as a single dense block of prose rather than the 4-paragraph format the v4 fixture shows. Confirmed via the fixture that the model emits `\n\n` ~80% of the time in past generations — the unparagraphed roll is plausibly seed-dependent. Defensive paragraphing fix added (every 3 sentences if model didn't paragraph).

None of these surprised the handover's failure-mode pre-naming. What surprised was the qualitative read of the actual openers and clues.

## The headline observation

> **There isn't enough real detail for a user to guess the place accurately.**

The model understands the game shape (narrate without naming the place, leave clues for a guesser). The framework's at its current ceiling after Probes 5-6. The mechanics work end-to-end. But the produced prose — opener + clue cells — doesn't carry enough place-distinctive signal for a guesser to land on the specific UK anchor. A clue like "I had a flat white at a small café" applies to thousands of places. A walker clue like "I walked down a damp pavement past a grey stone building" doesn't differentiate Bristol from Edinburgh from York.

Two things are jointly thin:

1. **The data we feed in (Overpass menu)** is OSM tags translated to English. Useful for narration ("you stopped at a 24-hour bakery") but doesn't carry cultural / sensory / regional signal.
2. **The data the model already knows** is shallow for specific UK villages. Small models have limited parametric knowledge of places below national-capital level.

The S13.2 framework (two-stage opener, lens viability gate, multi-candidate selection with distinctiveness scoring) is at its ceiling because both inputs are individually insufficient. No prompt change to the current architecture closes this gap meaningfully.

This isn't a 13a bug. It's a finding. And it's the kind of finding that the planning docs need — it bounds what's possible on Path A1 with current data, and points at where the breakpoint sits.

## What the observation triggered

Once the not-enough-detail finding was named, the rest of the session converted into investigation work. Four threads landed as doc artefacts alongside the code:

### 1. Session 14 stub — country-scope as one direction (commit `eb1dc63`)

If the signal we have is enough for a wider target, widen the target. Pip dropped in a country, user guesses country. Same conceit, less precision pressure on the model. Stub at `docs/handovers/session-14-country-scope.md` captures the hypothesis and open design questions.

### 2. Path C and the constraint reframe (commit `f6e14e0`)

The user pushed back on the framing across `CLAUDE.md` / `investigation.md` / `wend-v1.md` that conflates three constraints under "fully-offline on-device AI." Three are separable; only one is load-bearing:

| Constraint | Why | Required? |
|---|---|---|
| User data stays on device | Privacy, product reason for being | **Yes** |
| Model weights live on device | Cost, runs offline, no model-call privacy | Optional |
| Place/world data lives on device | (No justification on record — inherited) | **No** |

Naming the third constraint as not-load-bearing opens **Path C: on-device model + fetched public-API data about places**. Architecturally adjacent to Path A (existing scorer, runners, framework all transfer); just changes the data-fetch layer.

This is one direction. Country-scope is the other. Both address the same observation from opposite directions — widen the target (S14 country) vs widen the signal (Path C data).

### 3. Manufacturer tier landscape (commit `f6e14e0`)

User pushed back again on the implicit choice that the on-device model has to be self-bundled. Manufacturer foundation models — Apple Foundation Models (AFM) on iOS A17 Pro+, AICore / Gemini Nano on Pixel 8+ — preserve the user-data-locality constraint AND drop the 2.4 GB download friction AND are likely better quality than Gemma 4 E2B. The note now distinguishes:

- **A1**: self-bundled on-device (current Wend)
- **A2**: manufacturer on-device (AFM, AICore)
- **B2**: manufacturer verified-private cloud (Apple PCC, Google PAIC)
- **B1**: third-party hosted (Claude, GPT-4)
- **C**: cross-cutting data enrichment

User-data-locality is satisfied by A1 + A2 + B2. B1 is the only tier that fails it.

For the investigation: A1 stays correct because A1 is what we're researching. For the v1 product: A2 + C is almost certainly the right pick, modulo measurement.

### 4. Location-data API research (commit `f6e14e0`)

Triggered by both the 504 observation and the data-thinness finding. Subagent-driven research on free + worldwide + license-friendly APIs against the full Wend product data needs (place menu, locale richness, reverse-geocode, country facts, similarity primitives).

**Single biggest find**: Wikimedia Enterprise Wikivoyage API — 50k req/mo free tier, CC-BY-SA, worldwide coverage, structured "Understand" + "Respect" sections that are exactly the cultural-distinctiveness material the S13a observation says is missing. Wasn't in my prior knowledge.

Other key findings: Foursquare quietly slashed its free tier 20× in June 2026 (10k → 500/mo); MapTiler free tier is non-commercial only; public Nominatim ToS now effectively prohibits apps whose primary function depends on geocoding; Photon (Komoot, Apache 2.0) is the recommended Nominatim replacement; the country-facts + similarity needs are best satisfied by **bundling at build time** from Wikidata + GeoNames + Glottolog + Köppen V3 + Hofstede (~500 KB asset, zero runtime API calls for hot/cold scoring).

Full option matrix at `docs/notes/location-data-api-options.md`.

## Probe menu updates

- **Probe 9** (existing row for country-scope) expanded to name both directions: (a) country-scope widening, (b) on-device + public-API data enrichment.
- **Probe 10 new**: manufacturer foundation models on the Probe 5h fixture — measure AFM and AICore so the v1-product tier claim has empirical evidence, not tier-class inference. Device-gated (needs iPhone 15 Pro+ AND Pixel 8+); load-bearing for the planning-doc claim that v1 should ship A2 + C.

## Provisional methodology principle territory (not yet numbered)

The data-thinness observation is one session of qualitative evidence from a live playtest on one device — thin compared to #23 (multi-seed diagnostic on N=8 cells) and #24 (Probe 6 + 5-floor probe on 8 cells). Not strong enough to commit a numbered principle. But the shape of what would land:

> **At small-model + city-scope precision, the data-feed thinness and the model-knowledge thinness are jointly binding; no prompt change closes the gap because both inputs are individually insufficient.**

That's directly the kind of finding the planning docs need. Whichever probe corroborates it (country-scope showing that widening the target alone is enough, OR Path C showing that widening the signal alone is enough, OR both being needed jointly) becomes the actual evidence basis for the planning-doc breakpoint claim.

## Methodology principle interactions

- **#2 Constrained RAG > free generation** — Path C is RAG at a larger scale. The principle was earned at city/feature precision; under Path C the menu carries cultural/regional richness too. Strengthens the principle, doesn't break it.
- **#9 Design prompts for what the USER needs to extract** — the S13a observation lands directly on this. The user needs locale-distinctive specifics to guess; the current menu doesn't carry them. Re-applies to whichever S14 direction goes next.
- **#15 Characters AS content are clues; city/country naming is the leak** — Wikipedia-derived facts will name the place. Leak detection + scorer hygiene will need to handle this gracefully under Path C.
- **#16 Concrete example lists crystallise** — interacts with Wikivoyage prose as a data source. Wikivoyage "Understand" sections are summary text, not example lists; less crystallisation risk than the earlier Architect-stucco class.
- **#17 Rule-additions earned against one failure class can become over-fitting** — applies to current scorer-side leak rules under Path C, which may need re-audit if data layer changes.
- **#20 (provisional) Hosted-vs-on-device differential is along five axes; on-device framework substitutes structure for reasoning** — Path C tests this directly. If structure + richer data closes the Probe 5i gap measured at hosted scale, the on-device path validates beyond what A1 alone could show.

## What 13a closes

- **The end-to-end loop works.** Pip → Overpass → opener → prefetch → guess → reveal hangs together at on-device scale. The handover's success criterion is met.
- **The data-thinness finding is named.** It's an investigation finding, not a 13a bug, and the planning docs inherit it.
- **The architectural direction options are catalogued.** Country-scope vs Path C, A1 vs A2 vs B2, with measurement gaps (Probe 10) explicitly noted.
- **A practical fixes-and-improvements bundle landed.** 504 backoff, paragraphing, error-kind branching, insets fix — all surfaced live and committed.

## What 13a doesn't close

- **Probe 10** (AFM/AICore measurement). Device-gated; the OnePlus playtest device isn't Pixel 8+. The planning-doc claim about A2 + C remains tier-class inference, not measurement, until this runs.
- **Per-session game recorder.** Discussed and deferred during playtest. Would capture each game as a structured artefact for prompt iteration on real wild-run data. Estimated ~30 min to add; would benefit any S14 direction.
- **Self-hosted Overpass.** The 504 backoff is a UX patch; the proper fix is owning the data path. Especially load-bearing for investigation continuation where every probe currently carries some 504 chance.
- **Anchor list curation.** 8 entries was "enough for variance" per the seed comment in `UkAnchors`; a product needs 50-100 anchors with playtested density-per-anchor knowledge.
- **The Session 14 direction choice.** Country-scope vs Path C is on the table for the next planning step.

## Headline

13a was the spike that proved the loop works and surfaced the architectural-decision space that matters for the planning docs. The code is the small artefact; the doc work and the named finding are the big one.

The biggest single thing learned across the session: **the privacy-of-user-data constraint is the only one that's load-bearing**. Everything else — model on-device, place data on-device, fully-offline — was inherited assumption that constrains the design space more than the actual product requirement does. Once that's named, the landscape of possible architectures expands dramatically. The planning docs will draw on this directly.
