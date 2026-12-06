# Session 13 Handover — Harness refactor

## What this session is

Session 12 landed [Probe 5](../test-results/session-12-batch-probe-5-clue-cells-results.md) cleanly: 22/24 cells novel, 0/24 anchor leaks, 0/24 opener regurgitation, 24/24 within band, **Walker emerging as the strongest lens at 8/8** (a complete inversion of Probe 3's opener-level Walker failure). The clue-cell substrate is product-ready; the bottleneck on what comes next has shifted from "is the AI good enough?" (it is) to "does the test bench help or hurt the next thing we build on it?" (the latter, increasingly).

**Session 13 is harness consolidation.** The probe-runner zoo is at 5 (`batchRunner` + `verifyBatchRunner` + `probe1..4BatchRunner` + `probe5ClueCellRunner`). Each new probe currently means a new runner class or new `BatchRunner(...)` instantiation + new prompt-strategy constant + new harness button + Activity wiring + parallel writer if the JSON shape differs. The cost of running Probe 6 (whatever it is) is currently O(infrastructure) rather than O(prompt-design). One session of refactoring inverts that.

Session 13 is the **13c track** from Session 12's "what comes next" options. The other tracks (13a — guess game UI, 13b — opener architectural fix, 13d — AICore probe) are sketched at the bottom of this handover but **not the scope of Session 13**. After 13c lands, 13a is the next natural step.

**This session is NOT measurement.** No new probe data. No new findings on the investigation's research questions. The deliverable is code health.

## Read first (in order)

1. [Session 12 dev log](../dev-logs/sessions/session-12-probe-5-clue-cells.md) — the immediate predecessor; carries the "13c first" recommendation and the rationale.
2. [Session 12 results doc](../test-results/session-12-batch-probe-5-clue-cells-results.md) — the data that closes Probe 5 cleanly enough that "next session does no measurement" is a reasonable call.
3. **The harness source files themselves** — Session 13 is reading code, not reading prose:
   - `androidApp/src/main/kotlin/uk/co/zlurgg/harness/BatchRunner.kt` — 369 lines, drives Probes 1–4.
   - `androidApp/src/main/kotlin/uk/co/zlurgg/harness/ClueCellRunner.kt` — 124 lines, drives Probe 5.
   - `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessActivity.kt` — 5 BatchRunner instantiations + 1 ClueCellRunner instantiation, 64-line setup block.
   - `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessScreen.kt` — 6 BoxButton blocks for the 6 probes, each ~30 lines of copy-pasted lifecycle.
   - `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — `PROMPT_STRATEGY_*` constants + persona enum + 4 user-message builders + dispatch.
4. [`feedback-engineering-bar`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-engineering-bar.md) — confirms which side of the test-bench/product line this work falls on. The foundation code (scorer, picker, post-processor) stays product-tier; the runner is currently throwaway-tier but the **count** of throwaway items has crossed the threshold where the cumulative cost beats refactoring.

## The refactor — design

### Target shape

One runner per matrix shape, parameterised by a config object. Two runners total: one for Pattern-N batches (Probes 1–4 shape), one for single-shot clue cells (Probe 5 shape). The current 5 BatchRunners collapse to 4 config records consumed by one PatternNBatchRunner; ClueCellRunner stays as it is.

```kotlin
// PROPOSED (sketch — refine in implementation)
data class ProbeConfig(
    val name: String,                          // e.g. "probe-1-gemma-4-e2b"
    val batchIdPrefix: String,
    val promptStrategy: String,                // PROMPT_STRATEGY_* constant
    val matrix: MatrixSpec,                    // anchors, jitters, samplesPerCell, personas
    val menuFetchSource: MenuFetchSource,      // live vs fixture
    val messageTypeFor: ((Int, Int) -> MessageType)? = null,
    val userMessageBuilder: (String, List<String>, MessageType) -> String = ::buildUserMessage,
    val sampler: SamplerBase? = DEFAULT_SAMPLER_BASE,
)

val ALL_PROBES: List<ProbeConfig> = listOf(
    PROBE_1_GEMMA_4_E2B,
    PROBE_2_MESSAGE_TYPES,
    PROBE_3_PERSONAS_AS_DOMAINS,
    PROBE_4_GUESS_OPENER,
)

// HarnessScreen iterates over ALL_PROBES and emits one button per config — no
// hand-written button per probe.
```

Two distinct shape-classes survive (Pattern-N batches vs single-shot clue cells) because they emit different JSON envelopes (`BatchResult` vs `ClueCellBatchResult`) and have different cell-loop semantics. A future probe that needs a third shape gets its own runner; for now the symmetry is two.

### Bookmark: Prompts.kt growth

Prompts.kt has grown organically across sessions; the 5 user-message builders (`buildUserMessage` / `buildBareBaselineUserMessage` / `buildGuessOpenerUserMessage` / `buildClueCellUserMessage` / the implicit `buildPrompt` dispatcher) all share the `Today you are in $placeLabel. \n Around you: \n - $menu \n - $menu \n ...` header. Extract that once.

```kotlin
// PROPOSED
fun userMessageHeader(placeLabel: String, menuItems: List<String>): String = ...
fun buildUserMessage(...)        = userMessageHeader(...) + messageType.askLine
fun buildGuessOpenerUserMessage(...) = userMessageHeader(...) + opener-ask-line
fun buildClueCellUserMessage(...)    = userMessageHeader(...) + "Earlier you wrote:\n${opener}\n\n" + lens.promptText
```

Trivial change. The tests in PromptsTest catch any drift.

### Bookmark: PROMPT_STRATEGY_* constants

7 constants at the bottom of Prompts.kt now, one per probe. Each is consumed once (the matching `xxxBatchRunner.run(promptStrategy = …)` call). Move them onto each `ProbeConfig` record instead — no need for a parallel constant + a string-passing dance through HarnessScreen.

### Bookmark: HarnessActivity model swap commentary

`HarnessActivity.kt:11-14` carries a deprecated `MODEL_PATH_GEMMA_3_1B` constant + commentary. Pre-Probe-1 hardware-floor breadcrumbs. Either:

- **Keep** as a writeup-narrative breadcrumb (the user is building toward a publishable post; breadcrumbs of "we tried this, it failed, here's the path forward" carry the story).
- **Move** the breadcrumb to a comment in the dev log + delete the dead constant. Equivalent storytelling, cleaner code.

User's call. Default in this handover: **Move it** — the dev log carries the narrative; the code shouldn't.

### What NOT to refactor

- **`Scorer.kt` / `Picker.kt` / `PostProcessor.kt`** — product-tier. Don't touch.
- **`ClueCellScorer.kt` / `ClueCellRunner.kt`** — fresh from Session 12; product-tier; not in scope.
- **`OpenerFixture.kt` / `MenuFixture.kt`** — data class + parser; already minimal; not in scope.
- **The Python analysis scripts in `tools/`** — they have grown to N per probe but each is throwaway and stays so. Out of scope.
- **The opener prompts themselves** (`GUESS_OPENER`, `CLUE_VOICE`, `BASE`, etc.) — investigative artefacts; don't refactor their text or structure (PromptsTest pins them as regression markers).

### How to verify the refactor

**The single most important check:** the 7-button harness still produces the same byte-stable batch JSONs for the existing probes. Specifically: run Probe 1 (fixture-driven, deterministic) through both the old and new code paths and `diff` the resulting JSONs. With deterministic Pattern N + per-cell-index seeds + fixture replay, every byte of the output should match. If anything diverges, the refactor changed observed behaviour — back out and reconsider.

The verification test for the refactor is already half-built: `HarnessScreen` has a "Verify Replay" button + `verifyBatchRunner` that runs Probe 1's first London cell. Extend that pattern: a `Verify Refactor` button that reproduces a Probe 1 cell + a Probe 4 cell + a Probe 5 cell and compares them byte-for-byte against pinned reference JSONs.

Alternative (faster, slightly less rigorous): run all 4 Pattern-N probes via the new code paths and compare each JSON against the most recent batch on disk. Diff should be empty modulo the timestamp.

## Items in order

### Item 0 — Memory / instrumentation updates (~10 min)

No new memory needed. Optional: add a `feedback-harness-zoo` memory only if you discover during the refactor that some specific design pattern (e.g. "all runners must implement `totalCells` getter for the progress label") is non-obviously load-bearing. Don't add memory speculatively.

### Item 1 — Extract `ProbeConfig` data class + `ALL_PROBES` list (~45 min)

Sketch above. The constructor params of the current 4 Pattern-N runners (Probes 1–4) become fields of `ProbeConfig`. Keep `BatchRunner` as-is for now — it takes a `ProbeConfig` parameter (or you can keep the individual params and just change the call sites).

Tests:
- `ALL_PROBES` has 4 entries (Probes 1, 2, 3, 4).
- Each config's `batchIdPrefix` matches the existing constant.
- Each config's `promptStrategy` is one of the `PROMPT_STRATEGY_*` constants.

### Item 2 — Make `HarnessScreen` iterate `ALL_PROBES` (~45 min)

The 5 hard-coded BoxButton blocks for Probes 1, 2, 3, 4, 5 + Verify Replay become a single `forEach` over `ALL_PROBES`. Probe 5 stays a separate button (different runner type + JSON envelope); leave Verify Replay as a sibling button.

The button label format ("Run Probe N (M, fixture/live, hint)") becomes templated from `ProbeConfig` fields.

Tests:
- Compile + UI smoke test (rebuild + install + visually inspect the harness screen).

### Item 3 — Extract `userMessageHeader()` (~20 min)

Sketch above. Trivial. PromptsTest's byte-identical pinning catches drift.

Tests:
- Run existing PromptsTest. Should pass without modification.

### Item 4 — Move PROMPT_STRATEGY_* onto ProbeConfig (~30 min)

Each `ProbeConfig` carries its strategy string directly. Remove the standalone constants (or keep them as `companion object` literals on the config records if you prefer named references).

Tests:
- All existing tests pass.
- The strategy strings written into batch JSONs match the existing names byte-for-byte.

### Item 5 — Delete deprecated breadcrumb constants (~10 min)

`MODEL_PATH_GEMMA_3_1B` and any other dead constants. Move the narrative content (why was this tried, why did it fail) to `docs/dev-logs/wend-devlog.md` if not already there.

### Item 6 — Build, install, and run the byte-identical verification (~30 min)

Run all 4 Pattern-N probes (each on its fixture) through the new code paths. Diff each JSON against the most-recent on-disk batch with the same probe.

`tools/diff_batches.py` doesn't exist; one-liner: `python3 -c "import json; a=json.load(open(...)); b=json.load(open(...)); del a['batch_id']; del a['timestamp_iso']; del b['batch_id']; del b['timestamp_iso']; assert a == b"`.

If a diff appears: the refactor changed observed behaviour — back out and identify why. The most likely cause is sampler seed drift (different `samplerBase?.withSeed(sampleIndex)` call order through the new config).

### Item 7 — Dev log + Session 14 handover (~30 min)

Standard structure. No results doc needed (no measurement).

Session 14 direction is **13a (guess game UI)** unless something shifts during the refactor. Sketch in this handover; finalise in Session 13's dev log.

## Verification — session is "done" when

- One `ProbeConfig` data class consumed by `HarnessScreen` to emit per-probe buttons.
- 4 Pattern-N probes (1, 2, 3, 4) drive through the same `BatchRunner` instance (or trivially-thin wrappers).
- Probe 5 still drives through `ClueCellRunner` (out of scope to merge).
- Byte-identical (modulo timestamps) JSON output for each Pattern-N probe vs. its most-recent on-disk batch.
- `userMessageHeader()` extracted; PromptsTest still green.
- `PROMPT_STRATEGY_*` constants moved onto config records or kept as named references on `ProbeConfig`.
- Test suite green (currently 145 tests / 11 suites).
- Dev log + Session 14 handover written.

## What NOT to do this session

- **Don't add a new probe.** No new model swap, no AICore probe, no opener architectural rewrite. Session 13 doesn't run measurement.
- **Don't refactor `Scorer.kt` / `Picker.kt` / `PostProcessor.kt`** — product-tier.
- **Don't touch `ClueCellScorer.kt` / `ClueCellRunner.kt`** — fresh from Session 12, untested-in-the-wild beyond Probe 5's 24 cells. Let it settle before consolidating.
- **Don't change prompt content.** PromptsTest pins the GUESS_OPENER / CLUE_VOICE / BASE / BARE_BASELINE text byte-for-byte against Probe-X measurements. Rewording invalidates cross-probe comparability.
- **Don't merge `BatchRunner` and `ClueCellRunner`** into one super-runner. They emit different JSON envelopes; the refactor benefit is small and the regression risk is high.
- **Don't add docstrings / JavaDoc to anything you didn't change.** Keep the diff focused.

## Pre-named failure modes

So the read at the end of the session is clean:

1. **Byte-stable verification fails after the refactor.** Almost always sampler seed drift (Pattern N depends on per-sample seed = sampleIndex; if the loop order changes through the config record, the seeds change). Fix: pin the seed at `cellIdx * samplesPerCell + sampleN` regardless of loop topology, not at `sampleIndex` counter.
2. **`HarnessScreen` iteration introduces Compose recomposition issues.** The current code uses one `BoxButton` per probe with a per-button `scope.launch` that captures the runner directly. Iterating `ALL_PROBES.forEach { config -> BoxButton(...) { scope.launch { ... runner(config).run(...) ... } } }` may capture incorrectly across iterations. Fix: pass the config + runner via `key()` or via captured local val inside the forEach body.
3. **The `verifyBatchRunner` Probe Replay button still uses 1 anchor + 4 samples + `batchIdPrefix = "session-7-verify"`.** Easy to lose track of in the refactor; explicitly preserve.
4. **Activity wiring for Probe 5 (ClueCellRunner + fixture loading) gets mixed into the Pattern-N refactor.** Don't. Probe 5 is the second-shape outlier; keep its instantiation visibly separate in `HarnessActivity`.

## If something blocks

- **Refactor verification keeps failing on a specific anchor.** Stop the refactor, diff the input parameters to that cell through both code paths. Almost certainly an off-by-one in cell-loop ordering. Don't be tempted to "just match the new output" — the old output IS the byte-stable reference.
- **Compose recompositions destroy battery / UI.** Roll back to per-button hard-coded blocks and accept the verbosity. The harness is a dev tool; UI sprawl is acceptable. The Prompts.kt consolidation and the `userMessageHeader()` extraction are still wins.

## After Session 13 — what comes next

- **Session 14 (13a track) — Guess game UI.** The clue-cell substrate is ready; Session 13's harness consolidation lowers the friction. Read-only opener display, real clue button wired to `ClueCellRunner`, guess text input, reveal button, scrapbook scaffolding. ~3 hr.
- **Session 15 (13b track) — Opener architectural fix.** If the guess game UI surfaces opener-density as the user-visible bottleneck (the Probe 5 Venice SILENTs hint at it), this becomes urgent. Three lever options from the Session 11.5 dev log: menu pre-trim, two-stage prompt, few-shot exemplars.
- **AICore probe (13d track) — still deferred.** Revisit when a Gemma-family limit bites.

The harness refactor explicitly makes Sessions 14 and 15 cheaper to run, which is the entire ROI argument for spending this session on infrastructure rather than measurement.

## Bookmark for memory

If during the refactor you discover that the `BatchRunner`'s 8 constructor params split cleanly into "matrix-shape config" (anchors, jitters, samplesPerCell, personas) vs "per-cell behaviour" (userMessageBuilder, messageTypeFor) vs "infrastructure" (engine, modelPath, modelName, menuFetchSource), capture that split as `feedback-harness-config-shape` memory. It's the architectural insight Session 14+ probes will consume.

Don't write the memory speculatively; only if the refactor surfaces a cleaner factoring than the sketch above.
