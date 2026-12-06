# Session 12.6 Handover — Two-stage clue cells with lens-viability gate

## What this session is

Session 12.5 closed on the cleanest probe-end snapshot of the investigation (Probe 5e: 48/48 novel, 0% leaks, 8/8 Sound describes sound). The headline result motivates a substantive architectural extension that Session 12.5 deliberately deferred: **two-stage clue cells with a lens-viability gate.** Same architectural pattern as the two-stage opener (planner → writer), applied at the clue layer (viability gate → generator). Lets the model judge whether each lens has material to work with before generating, rather than running every lens against every cell and getting visual-listing fall-throughs.

The session also handles the small Session 12.5 follow-up cleanups (drop the over-cautious script-naming guard; revise the scorer's meta-text detection) as a pre-flight before the architectural work.

The deliverable is **Probe 5f**: 8 openers × 6 lenses with gating applied to Forager / Architect / Linguist. Expected matrix: ≤72 inferences (24 gates + ≤48 generators); ~5-6 min wall-clock on the emulator CPU backend. Headline metric: does the gating dissolve the Forager 3/8 visual-listing regression by suppressing the lens cleanly when reserve lacks affinity items?

If 5f lands cleanly, principle #18 (two-stage gating extends from opener to clue) is publishable as the second high-leverage architectural extension of constrained RAG.

## Read first (in order)

1. **Session 12.5 close section** in [`sessions/session-12-probe-5-clue-cells.md`](../dev-logs/sessions/session-12-probe-5-clue-cells.md#session-125-close--probe-5e--harness-refactor--canonical-close) — the Probe 5e canonical close, the three findings that drive 12.6 (Sound locale-fit gap; Forager visual-listing regression; principle #15 correction), and the 12.6 direction sketch.
2. **[`investigation.md`](../investigation.md) principles #14, #15 (revised), #17, #18** — load-bearing context for the session.
3. **The Probe 5e narrative** in `docs/test-results/session-12.5-batch-probe-5e-clue-cells-v5-20260612-1051-narrative.md` (gitignored — read on disk) — particularly the three Forager regression cells (Jerusalem-j2, Kawag-j2, London-j2) which show what gating should suppress.
4. **The current `Prompts.kt` two-stage opener flow** (`Persona.OPENER_PLANNER`, `buildOpenerPlanUserMessage`, `buildOpenerWriteUserMessage`, `parsePlannerPicks`) — the pattern Session 12.6 extends.

## Items in order

### Item 0 — Pre-flight (~10 min)

- Branch `prototype-llm`. Pull latest. Working tree clean modulo the 12.5 close commit.
- `./gradlew :androidApp:testDebugUnitTest` — should be green (test count grew with the Sound structural change; exact count in dev log).
- Emulator with `gemma-4-E2B-it.litertlm` at `/data/local/tmp/llm/`.
- `~/Library/Android/sdk/platform-tools/adb devices` shows the emulator.
- v4 opener fixture in assets + docs.

### Item 1 — Pre-flight cleanup: principle #15 corrections (~20 min)

The 12.5 principle #15 correction was code-deferred to here. Three sites need changes:

**Site 1 — Linguist prompt.** Currently in `ClueLens.LINGUIST`:
```
You saw writing somewhere today — on a sign, a menu, a shop front, a poster.
Describe what it looked like — the shape of the marks or characters, what
colour, what it was written on or painted onto. If you can recall the
exact characters, write them out. Do not name the script or the language.
Two or three sentences. Do not name the city or country.
```

Drop `Do not name the script or the language.` Keep `If you can recall the exact characters, write them out` (the characters-AS-content half of principle #15 is still load-bearing — Kawag-j1's 産地 verbatim is a strong clue). Keep `Do not name the city or country` (the actual leak guard).

**Site 2 — ClueCellScorer.** Currently flags `"X characters" / "X script"` as `Leak4b = NAMED_LANDMARK`. Remove this detection. Languages and scripts are not landmarks. The 4b detector should continue to flag actual landmark names (a place not in the menu) — Walker's "Bicycle Rental" false positive is a separate problem (the scorer flags any capitalised-noun pair; tighten to require the noun to look place-like, not category-like). Either tighten or accept the noise — 2/48 false positives is workable.

**Site 3 — PromptsTest.** The `LINGUIST lens invites the model to describe writing seen` test currently asserts `"do not name the script" in text || "do not name the language" in text`. Replace with: `"if you can recall the exact characters" in text || "write them out" in text` — the characters-AS-content directive. Keep the `do not name the city or country` assertion.

Run `:androidApp:testDebugUnitTest` after changes — green.

### Item 2 — New persona + builder + parser (~30 min)

**`Persona.LENS_VIABILITY_GATE`** in `Prompts.kt`, parallel to `OPENER_PLANNER`:
```kotlin
Persona.LENS_VIABILITY_GATE to """
    You help judge whether one specific kind of thing is around Pip today.
    Reply only with `yes` or `no`. No introduction, no explanation, no other text.
""".trimIndent(),
```

Minimal — no voice register (the gate isn't writing prose), no conceit clause (the gate isn't being Pip). Just a yes/no instruction. Follows the same engineering pattern as the planner: keep the planner-class personas stripped down.

**`ClueLens.viabilityQuestion: String?`** new field on the enum. Non-null for lenses that depend on the reserve menu (Forager, Architect, Linguist); null for always-on lenses (Walker, Watcher, Sound — they find material in opener context or generally; gating them would add cost without benefit).

```kotlin
FORAGER(
    "Forager",
    "Pip is hungry again. …",  // existing prompt
    viabilityQuestion = "Is there a food or drink Pip could try from what's around?",
),
ARCHITECT(
    "Architect",
    "You walked past a building today that caught your eye. …",  // existing prompt
    viabilityQuestion = "Is there a building or structure from what's around that Pip walked past?",
),
LINGUIST(
    "Linguist",
    "You saw writing somewhere today …",  // existing prompt (post-cleanup, see Item 1)
    viabilityQuestion = "Was there writing Pip saw — on a sign, a menu, a shop front?",
),
WALKER(
    "Walker",
    "…",
    viabilityQuestion = null,  // always-on
),
WATCHER(
    "Watcher",
    "…",
    viabilityQuestion = null,
),
SOUND(
    "Sound",
    "…",
    viabilityQuestion = null,
),
```

**`buildLensViabilityUserMessage(placeLabel, menu, openerText, lens)`** — new builder. Same Today-you-are / Around-you / Earlier-you-wrote frame as the clue cell, but ends with the lens's viability question:

```kotlin
fun buildLensViabilityUserMessage(
    placeLabel: String,
    menuItems: List<String>,
    openerText: String,
    lens: ClueLens,
): String = buildString {
    appendLine("Today you are in $placeLabel.")
    appendLine()
    appendLine("Around you:")
    menuItems.forEach { appendLine("- $it") }
    appendLine()
    appendLine("Earlier you wrote:")
    appendLine(openerText)
    appendLine()
    append(requireNotNull(lens.viabilityQuestion) { "${lens.displayName} has no viability question — it is always-on" })
    append(" Reply only `yes` or `no`.")
}
```

**`parseYesNo(response: String): Boolean`** — tolerant parser. First non-blank line, lowercased, trimmed of punctuation. Accepts `yes`, `yes.`, `yes,`, `yes - …`, etc. Defaults to `false` on ambiguity (better to skip a viable lens than fall through to visual-listing).

Add tests for each: the new persona shape, the builder shape, the parser's tolerance + ambiguity-defaults-to-no behaviour. ~10 unit tests, parallel to the existing planner tests.

### Item 3 — `GatedClueCellRunner` (~45 min)

Parallel to `ClueCellRunner` but with the two-stage orchestration:

```kotlin
class GatedClueCellRunner(
    private val engine: GemmaEngine,
    private val modelPath: String,
    private val modelName: String,
    private val fixtureSet: OpenerFixtureSet,
    private val lenses: List<ClueLens> = CLUE_LENSES,
    private val samplerBase: SamplerBase? = DEFAULT_SAMPLER_BASE,
    private val batchIdPrefix: String = "session-12.6-batch-probe-5f-clue-cells",
    private val seedOffset: Int = 192,  // non-collide with 5e (144..191)
) {
    suspend fun run(promptStrategy: String, gitCommit: String?, onProgress: (BatchProgress) -> Unit): GatedClueCellBatchResult {
        coroutineScope {
            for (opener in fixtureSet.openers) {
                // Stage 1: gates (only for gated lenses). Run concurrently.
                val gatedLenses = lenses.filter { it.viabilityQuestion != null }
                val gateResults = gatedLenses.map { lens ->
                    async { runGate(opener, lens) }
                }.awaitAll()
                val viability: Map<ClueLens, Boolean> = gatedLenses.zip(gateResults).toMap() +
                    lenses.filter { it.viabilityQuestion == null }.associateWith { true }

                // Stage 2: generators for viable lenses. Run concurrently.
                val viableLenses = lenses.filter { viability[it] == true }
                val genResults = viableLenses.map { lens ->
                    async { runGenerator(opener, lens) }
                }.awaitAll()

                // record per-cell result with viability map + generator output (or null if gated out)
            }
        }
    }
}
```

**JSON schema extensions** in `ClueBatch.kt`:
- `GatedClueCellBatchResult` (new top-level type — parallel to `ClueCellBatchResult` but with viability metadata)
- Each `ClueCell` gains:
  - `lensWasViable: Boolean` — gate result (or `true` for always-on lenses)
  - `gateResponseText: String?` — raw gate response (for parser sanity-check + post-hoc reanalysis)
  - `gateDurationMs: Long?` — gate inference duration

**Honest caveat on parallelism:** the underlying LiteRT-LM inference serialises on the CPU backend (which is what the emulator uses) — concurrent `async` calls don't give wall-clock speedup because compute saturates. The structure is still worth it for: (a) the code reads cleaner, (b) sets up for real-device GPU/NPU where it may help, (c) generators for non-overlapping lenses ARE conceptually independent. Don't promise wall-clock gains in the dev log; just say "structurally supports concurrency, no measurable speedup observed on emulator CPU."

### Item 4 — Wire button + strategy constants (~10 min)

In `HarnessActivity.kt`, add the `GatedClueCellRunner` alongside the existing `probe5eClueCellRunner`. Pass it into `HarnessScreen`. Drop the old `probe5eClueCellRunner` (12.6 supersedes it; 12.5 close already preserved 5e in git).

In `HarnessScreen.kt`, add the "Run Probe 5f" button parallel to the existing buttons. Reuse the same progress pattern; the button label says `(48 + ≤24 gates, gated clue cells v6)`.

In `Prompts.kt`:
```kotlin
const val PROMPT_STRATEGY_LENS_VIABILITY_GATE_V1 = "gemma4-e2b-temp08-lens-viability-gate-v1"
const val PROMPT_STRATEGY_CLUE_CELLS_V6_GATED = "gemma4-e2b-temp08-clue-cells-v6-gated"
```

Drop the Probe 5e button (12.6 supersedes; the strategy const stays). Harness now reads: Generate / Run Batch / Regenerate Openers / Run Probe 5f. Stays at 4 buttons.

### Item 5 — Run Probe 5f (~5-7 min wall-clock + ~15 min read)

Build + install + run. User drives the button per [[feedback-harness-driving]].

Pull JSON. Run `tools/clue_cell_eval.py` and `tools/clue_cell_narrative.py` — both should handle the new JSON schema if the top-level fields are similar. May need a minor schema patch to the scripts to surface viability info.

### Item 6 — Read + decide (~30 min)

**Headline questions:**
1. **Forager regression dissolved?** Probe 5e had 3/8 visual-listing cells (Jerusalem-j2, Kawag-j2, London-j2). Did the gate suppress these? Expected: Kawag-j2's gate returns `no` (no food in reserve — it's a hike day); Jerusalem-j2 and London-j2 gates return `yes` (food IS in reserve) but the generator's existing prompt may still produce visual-listing for them. Critical to distinguish "gate works correctly" from "generator works correctly given the gate."
2. **Architect + Linguist gates?** Expected: ~all `yes` (every reserve has architecture and signs). If any return `no`, surfaces a calibration issue.
3. **Always-on lenses unchanged?** Walker / Watcher / Sound should match Probe 5e behaviour.
4. **Asymmetric per-lens cell counts?** Forager probably ≤8, Architect probably 8, Linguist probably 8. Asymmetric counts are a feature; document them.
5. **Gate parse failures?** Any cells where `parseYesNo` returned ambiguous (defaulted to `no`)? Tune the parser if so.

**Methodology check:** does principle #18 hold? If the gating dissolves the Forager regression cleanly, the architectural extension is confirmed. If the gating returns `yes` but the generator still visual-lists, we've revealed that the gate alone isn't enough — the *generator prompt* also needs an honest-fallback path ("if there is no food worth describing, write just one sentence about a drink Pip carried"). That's the secondary iteration the session may need.

### Item 7 — Document + commit (~30 min)

- Append a Session 12.6 dev log entry to `sessions/session-12-probe-5-clue-cells.md` (or a fresh file `sessions/session-12.6-two-stage-clue-gating.md` — the existing file is long; a new file may be cleaner).
- Update `wend-devlog.md` index.
- Update `investigation.md` — Probe 5f row marked done; principle #18 refined with the actual measurement. Update Q1 / Q3 status rows.
- Update `CLAUDE.md` Next session brief pointer to the next handover (`session-13-guess-game-ui.md` or whatever 13a becomes).
- Update memory: `project-1b-reflex-pool` gets two-stage-gating noted as the new lever; possibly a new memory `project-two-stage-architecture` if the pattern is general enough to be its own concept.
- Commit per [[feedback-commit-style]] — single coherent commit.

## Verification — session is "done" when

- Probe 5f ran cleanly with the gating architecture in place.
- Forager regression behaviour documented (dissolved, partial, or still present).
- Test suite green.
- Dev log + investigation.md + handover updates committed.
- If principle #18 holds, the methodology now has a named two-stage-gating pattern usable at the clue layer.
- Session 13 handover is the next-up.

## What NOT to do this session

- **Don't replace the always-on lenses with gates.** Walker / Watcher / Sound find material in opener context or generally; gating them adds cost without dissolving a known failure mode. Empirically validate this assumption only if the session has spare time after the headline.
- **Don't redesign the Sound prompt** for the locale-fit gap. That's a Probe 5g (or later) concern — adding a culturally-anchored Sound directive parallel to Walker's. Conflating it with the gating change would muddle attribution.
- **Don't touch the two-stage opener flow.** Probe 5e validated it; principle #17 holds. The gating extension applies at the clue layer only.
- **Don't add a new lens.** 6 is the current set; Session 12.6's job is the architectural extension, not lens-set expansion.
- **Don't optimise for emulator wall-clock.** LiteRT-LM 0.12.0 doesn't expose batched inference; underlying compute serialises on CPU. Coroutine structure is correct; speedup is real-device-dependent. Honest accounting in the dev log.
- **Don't auto-tap harness buttons.** Per [[feedback-harness-driving]] — prep + monitor + analyse; user drives.

## Pre-named failure modes

So Item 6's read is clean:

1. **Gate returns `yes` but generator still visual-lists.** The gate works (Forager IS appropriate); the generator's existing "Pick one food or drink … not already eaten" prompt may still default to listing when the obvious food item is buried among non-food reserve items. Fix: tighten the generator prompt with an honest-fallback ("if you can't pick one with confidence, write just one sentence about what Pip carried instead"). Tests this as a *secondary* iteration; document the layered failure.
2. **Gate parser ambiguity.** Model returns `yes, but…` or `it depends` or hedged language. `parseYesNo` should default to `no` on ambiguity (safer — skipping a viable lens is better than fall-through visual-listing). Document any cells where this fires.
3. **Wall-clock surprise.** If 5f takes substantially longer than expected (>10 min for 48 cells), the gates are serialising end-to-end rather than within-opener concurrent. Worth checking the `coroutineScope` is wrapping correctly. Real-device performance is unknown; emulator is the floor.
4. **Always-on assumption challenged.** If Walker / Watcher / Sound also produce comprehensive-listing on no-affinity days, gating them is the next iteration. Probably not — these lenses already work in 5e — but worth noting if it surfaces.

## Reference — relevant file paths

- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — current persona enum, `ClueLens` enum, `buildClueCellUserMessage`, two-stage opener builders, all strategy constants.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/ClueBatch.kt` — `ClueCellBatchResult`, `ClueCell`, `ClueCellScoreBlock`. Extend with `lensWasViable` etc.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/ClueCellScorer.kt` — current scorer. Item 1's meta-text detection removal lives here.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/ClueCellRunner.kt` — pattern reference for the new `GatedClueCellRunner`.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/TwoStageOpenerRunner.kt` — pattern reference for two-stage orchestration.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessActivity.kt` + `HarnessScreen.kt` — runner + button wiring (current state: 4 buttons; replace Probe 5e with Probe 5f).
- `androidApp/src/main/assets/session-12.5-opener-fixture-v4.json` — input fixture (v4, light-touch openers from 12.5 close).
- `tools/clue_cell_eval.py`, `tools/clue_cell_narrative.py` — analysis scripts. May need minor patches for the new viability metadata.
- `docs/test-results/session-12.5-batch-probe-5e-clue-cells-v5-20260612-1051.json` + narrative (gitignored — on disk) — the 5e baseline to diff against.

## Memory pointers

- [`project-feasibility-investigation`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-feasibility-investigation.md) — investigation framing.
- [`project-persona-voice-only`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-persona-voice-only.md) — dual-role personas; 12.5 close updated.
- [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) — three reflex types + lever scope; 12.6 may add two-stage-gating as a 4th architectural lever.
- [`feedback-engineering-bar`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-engineering-bar.md) — the gating + runner code is product-shaped (runs on every probe + UI from here on).
- [`feedback-harness-driving`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-harness-driving.md) — user drives the harness; Claude prep + monitor + analyse.
- [`feedback-session-separation`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-session-separation.md) — the planning-vs-implementation split that produced this handover.

## After this session

- **If 5f confirms principle #18:** Session 13 picks up the guess-game UI work, with the lens-viability infrastructure already in place to drive the clue-request affordances naturally. The UI shows clue-request buttons only for viable lenses.
- **If 5f reveals the gate+generator layered failure:** Session 12.7 (or named however) tightens the generator's honest-fallback. Then 13.
- **If 5f surfaces an unexpected new failure mode:** stop and re-handover. The pattern of close-then-handover is the methodology principle; don't compound architectural decisions.
- **Probe 6 (sampler variance for clue cells) is still queued** — runs against whatever lens-set + gating shape Session 12.6 produces. Likely after 13a.
