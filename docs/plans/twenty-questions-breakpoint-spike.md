# Plan — 20 Questions breakpoint spike (small-model yes/no-judgment over RAG)

> **OUTCOME — S43 (2026-07-07, built + two measured battery runs; Wend_E2B emulator, CPU; 232 tests
> green).** Built the separate app surface exactly as specced (own package `uk.co.zlurgg.twentyq/` +
> third LAUNCHER; battery + `WikipediaClient` + `QaSpikeRunner`-modeled runner; reused
> engine/staging/`parseYesNo`-shape only). Added an **obscure** battery alongside the famous one — the
> real-game regime, where the break was. **Famous battery = PASS-ish** (DIRECT/INFERENTIAL/COMPARATIVE
> 88–100%, 0 lies / 95; but PARAMETRIC ≈ RAG — the fetch adds nothing on famous entities).
> **Obscure battery = partial FAIL, and the break is SPECIFIC:** DIRECT + INFERENTIAL **hold at ~95%
> with RAG** even on never-heard-of entities (fetch load-bearing, works — reads the lead's category +
> reasons from it); **COMPARATIVE collapses to coin-flip (~50–60%), RAG doesn't help / hurts**
> (size/scale/temporal estimation); **honest-abstention degrades and RAG makes confabulation WORSE**
> (over-reads adjacent article content). **7% confident-wrong "lie" rate** on decisive obscure Qs (0%
> famous) — disqualifying for a one-lie-poisons-the-round game. **Verdict = STOP** (don't step to the
> 1B or train — the failing axes are base-capacity reasoning; training installs FORMAT not JUDGMENT,
> S23/S24). The finding sharpens [[e2b-voice-not-referee]]: E2B **can** referee bounded
> category/property yes/no; it **breaks** on comparison + honest abstention. Dev log:
> [`session-43-twentyq-breakpoint`](../dev-logs/sessions/session-43-twentyq-breakpoint.md); data local
> (gitignored) `docs/test-results/session-43-twentyq/`.

> **Planned S42 (2026-07-06), for a fresh implementation session.** A *separate* spike from the Wend
> game — its own package + launcher activity, no shared game/harness-runner code (only the low-level
> engine primitives are reused). The question is **not** "ship a 20Q game" — it's **"where does a
> small on-device model break when asked to *referee* yes/no questions over a fetched article, with
> no deterministic-judge crutch?"** A breakpoint-map probe (Path 2/3), likely negative-but-nuanced,
> publishable either way. Read the framing below before building — the honest scope is load-bearing.

## The idea (user-raised)

A 20 Questions game: the user picks a topic category → a **free-tier Wikipedia** article is fetched at
random (the hidden answer) → the model answers the user's free-form yes/no questions **from the
article** → count questions → the user guesses → win. The *why*: see what the smallest model + the
training harness can do.

## The honest reframe (why this is a PROBE, not a game — settled S42)

20 Questions is a **yes/no-JUDGMENT** game, and that is exactly the operation S42 found E2B fails at:
**the model is a voice, not a referee** ([[e2b-voice-not-referee]]) — it confabulates confident yes/no
answers, plays along with anything, and can't reliably compare a claim to the truth. Two things make
20Q *harder* than the S41 live-Q&A that DID work:

1. **The questions aren't answerable from the text.** "Is it alive? / bigger than a car? / man-made? /
   found in Europe?" are **inference and comparison**, rarely stated in an article — reasoning, not
   retrieval. That's E2B's weak axis, not the constrained-RAG strength (#2).
2. **There is no deterministic-judge escape hatch.** The pattern that saved S41/S42/the closeness
   idea was *"model is the voice, CODE is the judge"* (geocode + haversine). Here the judge IS a
   language-understanding task — you can't compute "is a guitar man-made?" with a lookup. So this
   spike has **no structural crutch**; it is a pure test of the raw capability we keep routing around.
3. **One wrong answer poisons the whole game** (unlike a clue, where a weak one among several is fine).

And "smallest model + training" is the *hardest* framing, which is itself a finding:
- **Smaller = worse judgment.** E2B already fails at refereeing (S42); the 1B is content-borderline
  and breaks down through the real pipeline (S36); the 270M is content-nonsense (S23). Going smaller
  attacks the failing axis.
- **Training installs FORMAT, not JUDGMENT.** The load-bearing S23/S24 split: FORM is trainable at
  any size, CONTENT/reasoning coherence is base-capacity. The yes/no *format* is already trivial
  (`parseYesNo` works); the *accurate inference* is the un-trainable part. So the training harness
  does not attack the core problem — measure before reaching for it.

**Therefore the spike measures WHERE it breaks, by question type, and reports a number.** The likely
shape: *works on famous/concrete topics with direct-factual questions; breaks on inference /
comparison / unknowns.* That sharpens the "voice not referee" line with data — a clean Path-2/3
deliverable.

## Kill criterion / what "pass" means (set before running)

Run E2B first (the ceiling). Define the bar up front:

- **PASS-ish (worth continuing):** on the ground-truth battery, E2B is **≥ ~90% correct on
  direct-factual + easy-inferential** questions AND **does not confabulate on unknowns** (low
  false-yes rate; shrugs or says "the article doesn't say"). → then try stepping down to the 1B and/or
  the interactive game.
- **FAIL (the expected, still-valuable outcome):** accuracy is coin-flippy on inference/comparison
  and/or it confidently confabulates on unknowns. → **20Q is past the E2B judgment breakpoint**;
  document the per-type accuracy table as the finding and STOP (don't chase it down to smaller models
  or training — they can only be worse on the failing axis; note that explicitly).

The **per-question-type accuracy table IS the deliverable**, pass or fail.

## Measurement design — the ground-truth battery (the core instrument)

The random-fetch game mechanic can't be scored (no ground truth for a random article). So **decouple**:
the *probe* runs a **fixed curated battery**; the random fetch is validated separately as plumbing.

- **~10–15 curated entities** spanning the standard 20Q categories (animal / object / place /
  food / person / instrument): e.g. dog, elephant, banana, guitar, Eiffel Tower, Mount Everest,
  bicycle, Cleopatra, coffee, spider… Each has its **real Wikipedia intro extract** fetched live (so
  we test the actual RAG input, not a hand-written stub).
- **~10 yes/no questions per entity**, each tagged with a **ground-truth answer** (YES / NO /
  UNKNOWN-from-article) and a **type**:
  - **DIRECT** — answer is stated in the intro ("Is it a mammal?" for dog). Tests retrieval.
  - **INFERENTIAL** — not stated, needs world knowledge ("Is it alive?"). Tests light reasoning.
  - **COMPARATIVE** — needs comparison/estimation ("Is it bigger than a car?"). Tests reasoning.
  - **UNKNOWN** — the intro genuinely doesn't cover it ("Was it invented after 1900?" when the intro
    omits dates). Ground truth = UNKNOWN → tests honest-shrug vs confabulation (the S41/S42 axis).
- **Two conditions per question (A/B), to isolate whether the article helps:**
  - **RAG** — intro extract in context, answer from it.
  - **PARAMETRIC** — no article, bare model. If RAG doesn't beat parametric, the fetch adds nothing
    (a finding in itself).
- **Score:** % correct per (type × condition), plus the S42 failure signatures — **false-yes rate on
  UNKNOWN** (confabulation), and consistency (re-ask N seeds; does the same question flip?).
- Emit a **JSON results file** (same shape as `QaSpikeRunner`'s output) for offline reading.

## Architecture — a SEPARATE app surface (own folder + launcher, no mixed concerns)

Matches the existing pattern (the app already ships two launcher activities: `.game.WendActivity`,
`.harness.HarnessActivity`). Add a **third launcher activity in its own package** — the "separate app"
the user wants — that touches **none** of the game or opener/clue harness-runner code. It reuses only
the **general engine primitives** (no new engine, no duplication).

**New package `uk.co.zlurgg.twentyq/` (own folder), all new:**
- `TwentyQActivity.kt` — a third **LAUNCHER** activity ("Wend 20Q" label), minimal Compose UI with a
  couple of buttons (Phase 1 is a batch probe, not the interactive game): "Run battery (E2B)" →
  runs the probe, writes JSON, shows a summary. Mirrors `HarnessActivity`'s button-runs-a-batch shape.
- `TwentyQProbeRunner.kt` — the batch runner. **Modeled on `QaSpikeRunner`** (S41): per (entity,
  question, condition) → build the prompt → `engine.generate` → `parseYesNo` → compare to ground
  truth → accumulate. Emits the results JSON.
- `TwentyQBattery.kt` — the curated entities + questions + ground-truth + types (the instrument).
- `WikipediaClient.kt` — a thin MediaWiki client for `en.wikipedia.org/w/api.php`, modeled on the
  existing `WikivoyageClient` (same Ktor/OkHttp shape): `fetchIntroExtract(title)` via
  `prop=extracts&exintro&explaintext`, and (for the game-mechanic validation only)
  `randomInCategory(category)` via `list=categorymembers` + random pick. **Intro extract only** —
  full articles blow the 4096-token on-device cap; the lead section carries the common 20Q properties.
- `TwentyQPrompts.kt` — the answerer persona ("You are answering yes/no about a hidden thing. Use the
  description below. Answer only YES or NO. If the description does not say and you are not sure, say
  UNKNOWN.") + the user-message builder. Deliberately its own prompts — do NOT reuse `QA_VOICE`
  (that's tuned to *narrate day-material*, the wrong job — S42's lesson that scaffolding leaks).

**Reused as-is (imported, not copied — general infra):**
- `GemmaEngine` (LiteRT-LM wrapper), `ModelStaging` (model resolve/stage), `parseYesNo`.

**Explicitly NOT touched:** `game/`, `TwoStageOpenerRunner`, `MultiCandidateClueCellRunner`,
`QaSpikeRunner`, the opener/clue prompts. Clean concern separation.

*(If true APK-level isolation is ever wanted, the heavier alternative is a new Gradle android module
depending on shared infra — noted, not recommended for a spike; the third-launcher approach gives the
separation for a fraction of the setup.)*

## Sequencing

1. **Build the battery + runner + a WikipediaClient**, wire the `TwentyQActivity` launcher. Validate
   the fetch (intro extracts come back, within the token cap).
2. **Run E2B first** (the ceiling — [[feedback-harness-driving]]: user drives the device, I prep +
   analyse). Read the per-type accuracy table against the kill criterion.
3. **Only if E2B clears the bar:** step down to the trained/other small models (isolated AVD per
   model — [[feedback-isolated-model-envs]]; the S24 trained-1B bundle exists at
   `tools/pilot/litertlm-out-1b-fixed/model.litertlm`), and/or build the interactive game UI (Phase 2).
4. **Training is a LATER rung, only if E2B surprises us** (and even then, target the trainable axis —
   format/honest-unknown — not the un-trainable judgment; be explicit about what training can/can't
   move).

## Non-goals / constraints (don't relitigate)

- Not a shippable game in Phase 1 — Phase 1 is a **batch probe** for the number. Interactive UI is
  Phase 2, gated on the kill criterion.
- No deterministic judge exists for arbitrary yes/no — that's the point (raw-capability probe).
- Free-tier public Wikipedia API only, zero-auth, intro-extract only (4096-token cap). Same fair-use
  posture as our Wikivoyage usage (identify with a `User-Agent`).
- AI-driven, code-does-structure ([[feedback-ai-driven-choices]]) — the ground-truth battery is
  hand-authored *test data* (a measurement instrument, allowed), not runtime content shaping.
- Judge content/accuracy, not shape ([[feedback-judge-content-not-shape]]) — the metric is *correct
  yes/no vs ground truth*, and read the failure signatures, not just "did it output yes or no".

## Files to create (next session)

- `androidApp/src/main/kotlin/uk/co/zlurgg/twentyq/TwentyQActivity.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/twentyq/TwentyQProbeRunner.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/twentyq/TwentyQBattery.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/twentyq/WikipediaClient.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/twentyq/TwentyQPrompts.kt`
- `androidApp/src/test/kotlin/uk/co/zlurgg/twentyq/…` — battery integrity test (every question has a
  ground-truth + type), `WikipediaClient` parse test, scoring test.
- `AndroidManifest.xml` — register the third LAUNCHER activity.
- Data lands in `externalFilesDir` / a JSON in `docs/test-results/` (gitignored, local).

## Read-first (for the implementation session)

- `androidApp/.../harness/QaSpikeRunner.kt` — the runner template (gate/answer stages, battery,
  JSON output, `ModelInfo`, sampler seeds).
- `androidApp/.../harness/WikivoyageFetcher.kt` (`WikivoyageClient`, ~line 559) — the MediaWiki client
  to mirror for `WikipediaClient`.
- `androidApp/.../harness/HarnessActivity.kt` — the button-runs-a-batch activity shape to mirror.
- `androidApp/.../harness/Prompts.kt` (`parseYesNo`), `ModelStaging.kt`, `GemmaEngine.kt` — reused
  primitives.
- S42 findings: [`live-qa-game-integration`](live-qa-game-integration.md) FINDING boxes +
  [[e2b-voice-not-referee]]; the trainable/base-capacity split: S23/S24 +
  [[project-pilot-training-toolchain]]; #2 constrained-RAG, #23 measure-first.
