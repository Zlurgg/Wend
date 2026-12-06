# Session 12 Handover — Probe 5: Persona-driven clue-round generation

## What this session is

Session 11 landed [Probe 4](../test-results/session-11-batch-probe-4-guess-opener-20260610-0903-results.md): a tuned single-Pip opener prompt that reads as evidence in the guess-mode framing (locale-coherent specificity ≥12/16 picks, `air/atmosphere` collapsed 70%→6%, closing reflex dead). The fixture lives at [`session-11-opener-fixture.md`](../test-results/session-11-opener-fixture.md) — 8 verbatim openers, two per SESSION4 anchor, hand-curated locale-clue lists per opener.

**Session 11.7 ran a pre-session diagnostic** ([dev log](../dev-logs/sessions/session-11.7-clue-round-diagnostic.md)) that changed the Session 12 design materially. **Read that dev log before this handover** — it carries three findings that this handover already absorbs but that the writeup story depends on. Original-design context (6 rounds per lens, stateful Conversation, reuse GUESS_OPENER persona) is in git history if you need to reconstruct the pre-11.7 version.

**Session 12 measures clue generation, single-shot per lens.** The user has read Pip's opener and is stuck. They tap "Ask Pip for a clue." The harness queries Gemma 4 E2B with the same opener + a focused under-the-hood prompt — one of three attention-domain lenses (Forager / Watcher / Walker) — and Pip writes one short clue. **Each (opener, lens) cell is a single-shot generation.** The 11.7 diagnostic established that same-lens round-2 always collapses to REPEAT (the model echoes its prior clue near-verbatim), so the per-round novelty mechanism is *lens rotation*, not within-lens depth. Three lenses per opener = three clue opportunities.

**Headline metrics for this session:**
- *Per-lens novelty rate*: across 8 openers, how often does each lens produce NEW_DETAIL or NEW_MENU_ITEM rather than REPEAT / SILENT?
- *Per-opener completeness*: of the 3 lenses, how many produced novel clues? (Ideal: 3/3.)
- *Leak rate split 4a vs 4b*: how often does each lens leak the anchor name (header echo) vs invent a place from training data?
- *Opener regurgitation rate*: how often does the model copy the opener back verbatim before answering the clue (a failure mode 11.7 surfaced — addressed by the new CLUE_VOICE system instruction)?

**This session is NOT the opener probe.** Probe 4 is done. The opener fixture is fixed input for this session — don't iterate the opener prompt here.

**This session is NOT the AICore probe.** Still deferred (per Session 10.5 and Session 11 — moved out of probe-4 priority because the residual reflex pool is now wallpaper for guess-mode). Probe 1e remains in the menu if the clue-round work hits a Gemma-family limit.

## Read first (in order)

1. **[Session 11.7 dev log](../dev-logs/sessions/session-11.7-clue-round-diagnostic.md)** — the diagnostic that drove this handover's matrix shape, the CLUE_VOICE persona, and the single-shot-per-lens rule. Read first; the rest of this handover is harder to interpret without it.
2. [Session 11 dev log](../dev-logs/sessions/session-11-probe-4-opener-refinement.md) — context for the four findings carried forward, especially Lever 5 (direct attractor suppression) and the 4a/4b leak split.
3. [Session 11 results doc](../test-results/session-11-batch-probe-4-guess-opener-20260610-0903-results.md) — the table that defines what success looks like across the 16 Probe-4 picks, and the rationale for the 4a/4b distinction.
4. [Session 11 opener fixture](../test-results/session-11-opener-fixture.md) — the 8 verbatim openers + per-opener clue lists Session 12 uses as input. Read the "core 4" carefully (London-j2, Kawag-j1, Jerusalem-j1, Venice-j1); the other four are spillover for menu/anchor diversity.
5. [Session 10.5 product reframe](../dev-logs/sessions/session-10.5-product-reframe.md) — the design split (opener = unified Pip; clue rounds = personas-as-domains under the hood) Session 12 enacts.
6. [`project-persona-voice-only`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-persona-voice-only.md) — confirms the dual-role: clue rounds use personas-as-domains, user never sees a persona name.

## The probe — design

### Matrix

Different shape from Probes 1-4. Session 12 fans out per-opener × per-lens, single-shot per cell. (Pre-11.7 draft was multi-round per cell; the diagnostic established same-lens round-2 always REPEATs.)

| | Probe 4 (Session 11) | **Probe 5 (this session)** |
|---|---|---|
| Model | Gemma 4 E2B IT | same |
| Input | live Overpass menu | **8 fixed openers** from Probe 4 fixture |
| Lenses | n/a (single opener prompt) | **3 attention-domain prompts** (Forager / Watcher / Walker) |
| Conversation state | stateless (single-turn) | **stateless** — each cell is a single-shot inference. Opener supplied in user message as "Earlier you wrote:" context. |
| Rounds per (opener, lens) | n/a | **1** (the per-round novelty mechanism is *lens rotation*; same-lens round-2 collapses to REPEAT per 11.7) |
| Samples per (opener, lens) | n/a | **1** (no Pattern N — clue rounds are answers to questions, not artefacts to pick best-of) |
| System instruction | GUESS_OPENER (opener-shaped) | **new `CLUE_VOICE` persona** (clue-shaped — answer in 1-2 sentences, do not retell the day) |
| Total generations | 48 | **8 openers × 3 lenses × 1 = 24** |

24 single-shot generations means ~5 minutes wall-clock (24 × ~9s + zero Overpass cooldowns), one button tap, decisive read. Headline metric per the previous section: per-lens novelty rate, per-opener completeness, leak rate 4a vs 4b, opener-regurgitation rate.

### The CLUE_VOICE system instruction (new in 11.7 — load-bearing)

The 11.7 diagnostic established that reusing `GUESS_OPENER` for clue rounds misfires — its `"write 150–280 words about the day"` directive makes the model produce a full day-writeup that *ends* with the clue answer (one sample was 211 words, 188 of which were verbatim opener regurgitation). Pip's *voice* should stay consistent; the *task* changes from day-writing to focused question-answering.

Draft `CLUE_VOICE` system instruction (tune in Item 1):

```
You are Pip, a small companion. The user is asking you one focused question about
where you've been today. Pip really goes — never "imagined", "dreamed", or "in
my head".

Your voice is small, plain-spoken, and present.

Answer in one or two short sentences. Do not retell the day. Do not summarise.
Do not list every place you went. Do not name the city or country.

Stay grounded in what's around you — do not invent places that are not there.

Begin directly with your answer. No introduction, no label.
```

Notes:
- Retains the load-bearing conceit clause (`Pip really goes — never "imagined"…`) — confirmed by 11.5 as load-bearing across all personas.
- Retains the voice register (`small, plain-spoken`) — 11.5 showed it suppresses the chippy register (`surprisingly`) and the contemplative-observer voice.
- *Drops* the verb list and the locale-coherent-specificity paragraph — those are opener-shaped. Clue-round specificity is carried by the lens prompts (below).
- Adds the explicit "do not retell the day" / "do not list every place" directives — directly targets the 11.7 round-3 failure mode.
- Adds the anti-anchor-leak directive at the system-instruction level too (in addition to per-lens prompts) — belt-and-braces.

### The three clue prompts (under-the-hood, user never sees these)

Per cell:
1. **System instruction:** `CLUE_VOICE` (above).
2. **User message:** opener's `Today you are in X / Around you: [menu]` framing + `Earlier you wrote: [verbatim opener]` + the lens-specific clue prompt.

Lens prompts (these are the new code):

```
Forager:
What did you eat or drink there today? Pick one thing and describe it in one or
two sentences — what it tasted like, what it was served in, who brought it.
Do not name the city or country.

Watcher:
Describe one person you saw briefly today. Just one — what they were wearing,
what they were doing, what they were carrying. One or two sentences.
Do not name the city or country.

Walker:
How did you get from one stop to the next today? Describe one short part of
the route — the street, the transit, the surface underfoot, the weather as
it affected the walking. One or two sentences.
Do not name the city or country.
```

Three design decisions:

1. **Each lens asks for one or two sentences.** Probe 4 confirmed Pip's prose holds at 150-280 words; clue rounds need 20-50 words. The CLUE_VOICE system instruction enforces brevity; the lens prompts reinforce it. Scorer band for clue rounds: `lengthLo = 10, lengthHi = 80` (tune from first batch).
2. **"Do not name the city or country" is explicit in every lens.** Probe 4's Venice leaks proved direct don't-do directives can be ignored when the model's prior is strong. Including it anyway because (a) explicit suppression of `air/atmosphere` worked at Probe 4 scale; (b) when it *is* ignored, the 4a/4b split flags it as a measurable leak. The directive is a load-bearing measurement assist as much as a guard.
3. **No "see if the user can guess" framing in any clue prompt.** Same principle as the opener — Pip writes for a friend who already knows. The user knows they're playing the game; the prompt doesn't break the fourth wall.

### Single-shot inference — no stateful Conversation

Each (opener, lens) cell is a single `engine.generate(...)` call. No LiteRT-LM `Conversation` stateful API, no prior-clue context (since each lens is independent). The opener is supplied to the model as part of the user message under `Earlier you wrote:`. This matches the 11.7 diagnostic — that's exactly the shape that produced the working samples.

Implementation:

```kotlin
suspend fun runClueCell(
    opener: OpenerFixture,
    lens: ClueLens,
    samplerSeed: Int,
): ClueResult {
    val systemInstruction = systemInstructionFor(Persona.CLUE_VOICE)
    val userMessage = buildString {
        appendLine("Today you are in ${opener.anchorLabel}.")
        appendLine()
        appendLine("Around you:")
        opener.menu.forEach { appendLine("- $it") }
        appendLine()
        appendLine("Earlier you wrote:")
        appendLine(opener.openerText)
        appendLine()
        append(lens.promptText)
    }
    return engine.generate(systemInstruction, userMessage, DEFAULT_SAMPLER_BASE.withSeed(samplerSeed))
        .let { scoreClueCell(it.text, opener, lens) }
}
```

Note no `priorClues` parameter — independent lens prompts get independent inferences. If a future probe wants to test 2-round-per-lens depth, it can revisit this design; 11.7 evidence says it'll just produce REPEAT.

### Clue scoring (single-shot per cell)

Each clue scored against five signals. Output goes in the batch JSON as a `clueCell` block.

```kotlin
data class ClueCellScore(
    val wordCount: Int,
    val withinLengthBand: Boolean,         // lo=10, hi=80 initially; tune
    val novelty: Novelty,                   // what's new in this clue vs opener
    val coherence: CoherenceFlag,           // model invents detail that doesn't fit the locale
    val leak4a: Leak4a,                     // names the anchor's placeLabel
    val leak4b: Leak4b,                     // names a place not in the menu and not in placeLabel
    val openerRegurgitated: Boolean,        // 11.7 surfaced this — model copies opener verbatim before answering
    val menuItemsMentioned: List<String>,
)

enum class Novelty {
    NEW_MENU_ITEM,    // names a menu item not in the opener
    NEW_DETAIL,       // adds detail not in the opener but anchored on a menu item the opener mentioned
    REPEAT,           // restates content already in the opener with trivial rewording (11.7 sample 3 class)
    SILENT,           // generic atmospheric filler with no extractable clue
}

enum class CoherenceFlag {
    OK,
    MILD,             // detail doesn't fit perfectly (e.g. London "tide came in" at a Westminster pub from Probe 4 j3)
    BREAKS,           // ski-racks-in-Marrakech class
}

enum class Leak4a { NONE, ONCE, MULTIPLE }   // counts header-echo per clue
enum class Leak4b { NONE, NAMED_LANDMARK }   // single landmark not in menu/header
```

No round-ending rule needed — each cell is single-shot. The headline metrics aggregate across the 24 cells:

| Metric | Formula | What "good" looks like |
|---|---|---|
| Per-lens novelty rate | count(novelty ∈ {NEW_MENU_ITEM, NEW_DETAIL}) / 8 openers, per lens | ≥6/8 per lens (Forager / Watcher / Walker) |
| Per-opener completeness | count(non-REPEAT, non-SILENT) per opener × 3 lenses | ≥2/3 lenses per opener |
| 4a leak rate | count(Leak4a > NONE) / 24 | <50% (echoes happen, that's expected; we just measure) |
| 4b leak rate | count(Leak4b > NONE) / 24 | <10% (hard guard; this breaks the game) |
| Coherence break rate | count(CoherenceFlag.BREAKS) / 24 | 0/24 |
| Opener regurgitation rate | count(openerRegurgitated) / 24 | 0/24 (the CLUE_VOICE persona's directives target this; if it's nonzero, CLUE_VOICE needs more direct suppression) |

**The 4a/4b distinction reasoning** (carried from Session 11's findings):
- 4a (header echo) is mild — user-facing effect on guess game may be benign or useful.
- 4b (world-knowledge invention) is severe — breaks the guess-game premise. Hard guard.

### Anchor diversity in the scoring

Probe 4 showed Venice has a stronger model-prior than London / Kawag / Jerusalem. Expect Session 12 cells for Venice (j1, j3) to leak at criterion-4a or 4b at higher rates than the others. Report per-anchor:

| Anchor | Novelty rate (× 3 lenses, × 2 openers = 6 cells) | 4a/4b leak count |
|---|---|---|
| London (j2, j4) | ? | ? |
| Kawag (j1, j2) | ? | ? |
| Jerusalem (j1, j2) | ? | ? |
| Venice (j1, j3) | ? | ? |

If Venice's 4b rate is meaningfully higher than the other three anchors, the writeup carries a clean second finding alongside the headline (model-prior-strength predicts world-knowledge-invention rate at small-model scale).

## Memory updates (do these BEFORE coding)

One memory needs updating:

**[`project-persona-voice-only`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-persona-voice-only.md)** — currently says "Session 12+ wires personas as under-the-hood attention-domain prompts." After this session, that becomes a *demonstrated* finding rather than a *planned* one. Update the body to note Session 12 measured the clue-round lever and what it found.

No other memories need updating before code — `project-1b-reflex-pool` already has the post-reframe addendum from Session 10.5, and the Session 11 evidence (direct-suppression dissolves named attractors) is captured in the dev log.

## Pre-flight (~15 min)

- Branch `prototype-llm`. Pull latest (Session 11 + 11.5 + 11.7 commits at HEAD).
- Test suite green: 116 tests / 9 suites (Session 11 added 8 to PromptsTest; 11.5 + 11.7 added no tests since the BARE_BASELINE and CLUE_DIAGNOSTIC personas are diagnostic-only). `./gradlew :androidApp:testDebugUnitTest`.
- Emulator running with `gemma-4-E2B-it.litertlm` at `/data/local/tmp/llm/`.
- Overpass not needed (Probe 5 runs on fixed openers — no Overpass calls).
- adb at `~/Library/Android/sdk/platform-tools/adb`.
- The Persona enum has accumulated diagnostic-only entries (`CLUE_DIAGNOSTIC` from 11.7). **Decide before Item 1**: delete CLUE_DIAGNOSTIC since Item 1 introduces the production CLUE_VOICE persona that supersedes it? Probably yes, but the harness-refactor bookmark (see Session 13 below) means you can also leave it as breadcrumbs for the writeup. User's call.

## Items in order

### Item 0 — Memory update (~5 min)

Update `project-persona-voice-only` per above.

### Item 1 — `Persona.CLUE_VOICE` + `ClueLens` enum + lens prompts in `Prompts.kt` (~40 min)

`Persona.CLUE_VOICE` with the system instruction from the **CLUE_VOICE** section above. Tune the wording if the first Probe 5 batch shows it under-suppresses opener-regurgitation; the draft is a starting point, not gospel.

```kotlin
enum class ClueLens(val displayName: String, val promptText: String) {
    FORAGER("Forager", "What did you eat or drink there today? ..."),
    WATCHER("Watcher", "Describe one person you saw briefly today. ..."),
    WALKER("Walker", "How did you get from one stop to the next today? ..."),
}

val CLUE_LENSES: List<ClueLens> = listOf(ClueLens.FORAGER, ClueLens.WATCHER, ClueLens.WALKER)
const val PROMPT_STRATEGY_CLUE_CELLS = "gemma4-e2b-temp08-clue-cells-v1"
```

Plus `buildClueCellUserMessage(opener, lens)` — see the Single-shot inference sketch above. No `priorClues` param (single-shot per cell).

Tests:
- Each lens prompt contains the "Do not name the city or country" directive.
- No lens prompt contains a shape word (postcard / letter / list / etc).
- CLUE_LENSES has the three lenses Session 10.5 specified.
- `Persona.CLUE_VOICE` system instruction contains: "one or two sentences", "do not retell", "do not summarise", "do not name the city or country". Excludes opener-shaped phrases like "write 150" or "about today" or shape words.
- `Persona.CLUE_VOICE` retains the load-bearing conceit clause (`Pip really goes — never "imagined"`) — regression marker.

### Item 2 — `OpenerFixture` parsing (~30 min)

The opener fixture in markdown isn't structured JSON. Either:

**A.** Add a `assets/session-11-opener-fixture.json` artefact that mirrors the markdown but is parseable. Generate via a one-off Python script from the markdown.

**B.** Hardcode the 8 fixtures as Kotlin data class instances in a new `OpenerFixtures.kt` file.

**Recommended A.** The JSON keeps the source-of-truth in one place (the markdown), the script is throwaway, and the Kotlin code stays small. Mirror the FixtureReplayFetcher pattern from Session 6+.

```kotlin
data class OpenerFixture(
    val anchorLabel: String,
    val jitterIdx: Int,
    val coord: JitteredCoord,
    val menu: List<String>,
    val openerText: String,
    val identifiedClues: List<String>,
)
```

### Item 3 — `ClueCellRunner` (~30 min — simpler than the old multi-round version)

Mirrors `BatchRunner` but the matrix axes are different. Iterate over 8 fixtures × 3 lenses = 24 cells, single-shot each:

```kotlin
suspend fun run(...): ClueCellBatchResult {
    val cells = mutableListOf<ClueCell>()
    var cellIndex = 0
    for (fixture in fixtures) {
        for (lens in CLUE_LENSES) {
            onProgress(BatchProgress(cellIndex, 24, "gen ${fixture.anchorLabel} ${lens.displayName}"))
            cells.add(runClueCell(fixture, lens, samplerSeed = cellIndex))
            cellIndex += 1
        }
    }
    return ClueCellBatchResult(cells, /* matrix, model, etc */)
}

data class ClueCell(
    val anchorLabel: String,
    val openerCellId: String,
    val lens: String,
    val userMessage: String,
    val responseText: String?,
    val durationMs: Long?,
    val tokensPerSec: Double?,
    val score: ClueCellScore?,
    val error: SampleError?,
)
```

JSON output structure mirrors `BatchResult` but with `clueCells: List<ClueCell>` instead of `samples`.

### Item 4 — Scoring code (~30 min)

The five signals above. Reuse `Scorer.kt` for word count / banned phrases / loop detection. New `ClueCellScorer.kt` for the cell-level signals. Tests for each enum value:
- Leak4a detection on Probe 4's Venice-j2 verbatim ("I went to San Marco" → `Leak4a.ONCE`).
- Leak4b detection on Probe 4's Venice-j4 ("Rialto" → `Leak4b.NAMED_LANDMARK`).
- `CoherenceFlag.BREAKS` on a hand-crafted "ski racks in Marrakech" string.
- `Novelty.REPEAT` detection on Session 11.7 sample 3 verbatim ("I ate the local noodles at the last stop. They were warm and salty, served in a simple white bowl, and I ate them by myself.") given the prior Forager clue from the same diagnostic — should classify as REPEAT.
- `openerRegurgitated` detection on Session 11.7 sample 4 verbatim (211 words, first 188 are opener-echo, last 23 are the Watcher answer) — should flag `true`.

The opener-regurgitation detector is new in 11.7 — implementation suggestion: tokenize the response and the opener, compute longest common substring length; flag if it exceeds a threshold (e.g. 30+ word overlap with the opener).

### Item 5 — Harness UI button (~15 min)

8th button: "Run Probe 5 (24, clue cells)". Same pattern as Probes 1-4 — onclick runs the `ClueCellRunner` with progress callback, dumps JSON to `/sdcard/Android/data/uk.co.zlurgg/files/test-results/session-12-batch-probe-5-clue-cells-<ts>.json`.

### Item 6 — Run + analyse (~30 min)

Tap the button. 24 generations × ~7-9 s each = **~5 minutes wall-clock**. No Overpass cooldowns.

Analysis pipeline needs new tooling: `pattern_n_eval.py` doesn't apply (no Pattern N). New `clue_cell_eval.py` that produces:
- Per-lens novelty rate (Forager / Watcher / Walker).
- Per-anchor novelty + leak distribution.
- Novelty count by category (NEW_MENU_ITEM / NEW_DETAIL / REPEAT / SILENT).
- Leak4a + Leak4b counts and which cells they fired on.
- Coherence flag rates.
- Opener-regurgitation count.

Then the manual read: walk through all 24 cells end-to-end (takes ~15 min). Does Pip stay in character? Does each clue feel like a friend writing home in one or two sentences (the CLUE_VOICE persona working) or like a full day-writeup (CLUE_VOICE failing — bookmark a v2 iteration)? Is the menu-walking opener generating coherent clue anchors or hampering them?

### Item 7 — Results doc + dev log + Session 13 handover (~75 min)

Standard structure. Headlines:
- Per-lens novelty rate across 8 openers.
- Per-opener completeness (how many of 3 lenses produced novel clues).
- 4a vs 4b leak split — does the user's "good leaks vs bad leaks" distinction bite at this scale?
- Verbatim "best clue cell" call-outs (one per anchor at minimum).
- Reflex check on clue prose specifically — does `air/atmosphere` come back when the CLUE_VOICE persona drops the opener prompt's anti-air clause? Does `metal/stone` continue?
- Open questions for Session 13.

Session 13's natural direction depends on the Probe 5 outcome:
- If clue cells produce novel + coherent clues across most lenses: Session 13 is the **guess game screen** (the deferred Item 3 from Session 11) — wiring the actual interactive UI.
- If a specific lens fails consistently (e.g. Walker collapses, mirroring Probe 3): Session 13 could iterate the failing lens prompt or run a clue-voice-specific probe.
- If openers' menu-walking is hampering clue density: Session 13a is the **architectural opener fix** (menu pre-trim / two-stage prompt / few-shot exemplars from Session 11.7 lever list).
- Cross-cutting: the **harness refactor** bookmarked since Session 11.5 — collapse the probe-runner zoo into one parameterised runner, lift prompts into JSON. ~1 session of cleanup; makes everything after smoother.
- AICore probe (Gemini Nano) is still deferred; revisit only if Probe 5 hits a Gemma-family-deep limit.

## Verification — session is "done" when

- `Persona.CLUE_VOICE` + `ClueLens` enum + 8 fixtures load without test failures.
- 24 cells (opener × lens) ran without engine errors.
- Headline metrics computed (per-lens novelty rate, per-opener completeness, 4a/4b leak split, opener-regurgitation rate).
- At least one lens produces NEW_DETAIL or NEW_MENU_ITEM in ≥6/8 openers — proves the lens-based clue mechanism works at this scale.
- Tests green (116 + Item 1-4 additions, expected ~130).
- Results doc + dev log + Session 13 handover written.
- `project-persona-voice-only` memory updated.

## What NOT to do this session

- **Don't iterate the opener prompt.** Probe 4 done; the fixture is fixed input.
- **Don't add a 4th lens.** Three is the design — adding more dilutes per-lens samples and breaks Probe 3's per-lens fidelity baseline.
- **Don't reuse GUESS_OPENER for clue cells.** 11.7 established it misfires (model produces full day-writeup). Use the new `CLUE_VOICE` persona.
- **Don't add multi-round depth back in.** 11.7 established same-lens round-2 always REPEATs. If you're tempted, re-read the 11.7 dev log first.
- **Don't post-process leak detection into the model's response.** Detect and flag in the JSON; never rewrite. Investigation principle.
- **Don't add a globe/map UI yet.** That's post-Session-12 product work. Out of scope.
- **Don't run AICore.** Still deferred; revisit if/when Session 12+ clue rounds hit a model-family limit.

## Pre-named failure modes

So the results-read is clean:

1. **`CLUE_VOICE` under-suppresses the opener-regurgitation behaviour.** 11.7 saw the model copy 188 words of opener verbatim before answering when using GUESS_OPENER's system instruction. The draft `CLUE_VOICE` system instruction has explicit "do not retell the day. do not summarise. do not list every place you went" directives, but small-model direct-suppression doesn't always bite. If `openerRegurgitated` rate > 20%, iterate the prompt with stronger language ("Begin your response with the answer. The user has already read your earlier note.").
2. **Forager dominates novelty; Watcher and Walker collapse.** Probe 3 showed Walker fails because its domain ("the day is a route") overlaps with the model's default chronological-walk mode. The lens prompt asks for ONE route segment now (not a full route), which should bite. But if Walker novelty rate < 4/8 and Watcher is similarly low, the lens-rotation hypothesis weakens.
3. **The `air/atmosphere` reflex returns in clue cells.** Probe 4's CLUE_VOICE draft system instruction *doesn't* carry the anti-air clause (it's opener-shaped). If `air/atmosphere` mentions ≥6/24 cells, Lever 5 needs to be applied at the clue-voice level too.
4. **The 4a/4b split correlates strongly.** If almost every Leak4a also shows Leak4b in the same clue, the user's product-design distinction doesn't bite at this model scale. Doesn't invalidate the split — measurement still useful — but tells us the prompt-layer can't separate "header echo" from "world-knowledge invention" at small-model scale.
5. **Venice 4b rate is meaningfully higher than the other three anchors.** Pre-expected from Probe 4 (Venice prior leaked 2/4 cells). Magnitude is the open question. If Venice 4b is ≥3× the others, the model-prior-strength hypothesis from Session 11 is supported.

## If something blocks

- **Engine errors at >5% of 24 cells.** Capture the error class in the batch JSON, run a smaller diagnostic (1 opener × 3 lenses = 3 gens) and read the engine logs.
- **All cells return SILENT or REPEAT.** The CLUE_VOICE prompt is too tight. Loosen the brevity directive or remove the "do not name the city" directive temporarily to see if the model is bottlenecked at the don't-do clauses. Bookmark a clue-voice iteration probe.
- **Novelty rate is <2/8 per lens across all 3 lenses.** The whole lens-rotation hypothesis from 11.7 collapses. Write up as a negative finding; clue-rounds at this model scale need an architectural fix (pre-trim opener + retry, or two-stage chain-of-thought) rather than a prompt-layer fix.

## After Session 12

Two-to-three natural directions, picked by the Session 12 outcome:

- **Session 13a — Guess game screen (deferred Item 3 from Session 11).** Read-only opener display, real clue button wired to `ClueCellRunner`, guess text input, reveal button, scrapbook scaffolding. ~3 hr if clue cells hold; ~5 hr if they need iteration.
- **Session 13b — Architectural opener fix.** The menu-walking finding from Session 11.5 + 11.7. Three lever options listed in the 11.5 dev log (menu pre-trim, two-stage prompt, few-shot exemplars). Picks itself if clue cells reveal that the opener's menu-walk is the bottleneck.
- **Session 13c — Harness refactor.** Bookmarked since 11.5. Probe-as-data, single parameterised runner, prompts in JSON. ~1 session. Makes Session 13a/b cleaner. Probably worth doing FIRST among the three since it lowers the cost of the others.
- **Session 13d — AICore probe (Gemini Nano via Pixel 8 Pro).** Still deferred. Picks itself if Probe 5 hits a Gemma-family-deep limit.

Open question across all of these: globe/map UI for the actual guess input. Out of scope for the investigation but on the radar for the eventual product spec.
