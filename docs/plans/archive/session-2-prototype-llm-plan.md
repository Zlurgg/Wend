# Session 2 Plan — On-device LLM Prototype (Gemma 3 1B on Android)

**Status:** Approved 2026-06-03 after five review rounds with the user. Subsequently revised in planning context for three design pivots (MediaPipe → LiteRT-LM after deprecation discovery; menu-driven OSM architecture replacing destination-driven Foursquare + fact-sheet split; collapse from three modes to one mode + Mystery toggle, with persona reframed as voice-only and the prototype shifted to real OpenStreetMap Overpass queries — all captured in `docs/dev-logs/wend-devlog.md`). Also incorporates Session 2 implementation findings (real LiteRT-LM 0.12.0 API surface, OnePlus 6T device specs, build-gate confirmation). Ready for resumed execution in the same implementation session.

**For the implementation agent:** read `docs/handovers/session-2-prototype-llm.md` first (the brief — why we're doing this), then this plan (how). Stay inside the boundaries here; resist the urge to make the harness pretty.

## Context

Foundational experiment: **can the full anchor → real-Overpass → Gemma 3 1B → narration pipeline, on-device on a mid-tier Android phone, produce postcards that (a) are coherent, (b) pick from real menu items without inventing off-menu places, and (c) vary recognisably in voice across personas?** Every other v1 design decision (install size, download UX, performance, persona content, OSM preprocessing fidelity, anchor curation) hinges on this answer. Test device: OnePlus 6T, Android 11, arm64-v8a, ~9.4 GB RAM.

This is a PoC. Deliverables are data + a decision: 20+ sample postcards captured verbatim in the dev log, tokens/sec and dud-rate numbers, go/no-go on Gemma 3 1B. The harness itself is throwaway. Inline beats modular. Skip tests that aren't the deliverable. Make it delete-friendly.

Project state confirmed: KMP wizard scaffold only. Kotlin 2.4.0, AGP 9.2.1, minSdk 24, Compose Multiplatform 1.11.1. `androidApp/MainActivity` hosts `App()` from `shared/commonMain`. The shared module still holds the wizard "Click me" template — leave it alone.

## Approach

### 1. Placement and entry point

- All harness code lives in `androidApp/src/main/kotlin/uk/co/zlurgg/harness/`.
- `MainActivity` is **not touched** — risk of accidentally landing the swap in main.
- Add a second activity, `HarnessActivity`, with its own `LAUNCHER` intent-filter. Two app icons on the device during dev; zero revert risk.
- Harness UI is straightforward Android Compose. **No** portability constraint — this code is getting deleted after Session 2's go/no-go. Designing it for lift-to-shared contradicts the throwaway framing. iOS gets a fresh harness next session if needed.

### 2. LiteRT-LM integration

> **Framework pivot (post-review):** the plan originally targeted `com.google.mediapipe:tasks-genai:0.10.27`. That API was officially deprecated mid-2026 in favour of **LiteRT-LM** (`com.google.ai.edge.litertlm:litertlm-android`), Google's current on-device LLM framework. We switched in planning context before any code was written. See `docs/dev-logs/wend-devlog.md` for the reasoning. Below is rewritten against the LiteRT-LM API; items marked **VERIFY** are first-step Session 2 work because the official LiteRT-LM Android quickstart docs are still thin and a couple of accessor specifics need confirming against the live SDK.

- Dependency: `com.google.ai.edge.litertlm:litertlm-android:0.12.0` (**verified against Google Maven during Session 2 implementation start, June 2026**). Added to `libs.versions.toml`, consumed only in `androidApp/build.gradle.kts`. Build gate green against AGP 9.2.1 + Kotlin 2.4.0 + new KMP plugin. State held in a `remember` block, no ViewModel.
- Model file delivery: `adb push <local-path> /data/local/tmp/llm/gemma3-1b-it-int4.litertlm` (584 MB, verified on-device on the test rig — OnePlus 6T). File extension `.litertlm`. Source: HuggingFace `litert-community/Gemma3-1B-IT`. The `/data/local/tmp/llm/` path is debuggable-app-readable, no external-storage permission needed.
- LiteRT-LM has a **two-stage API**: an `Engine` (one per app, holds the model) and `Conversation`s (created from the Engine for sending messages). **Conversation is stateful by default** — for the PoC, every sample creates a fresh Conversation to preserve sample independence.
- `GemmaEngine` API surface, **corrected against the real LiteRT-LM 0.12.0 AAR (verified via `javap` during Session 2 start; earlier draft had a wrong nesting level on `Message.contents`):**

  ```kotlin
  class GemmaEngine : AutoCloseable {
      private var engine: Engine? = null

      suspend fun load(modelPath: String, useGpu: Boolean = true) {
          withContext(Dispatchers.Default) {
              val backend = if (useGpu) Backend.GPU() else Backend.CPU(/*numOfThreads*/null)
              val config = EngineConfig(modelPath = modelPath, backend = backend)
              engine = Engine(config).apply { initialize() }
          }
      }

      // Fresh Conversation per call so samples are independent.
      // systemInstruction is wrapped in Contents.of(...) — ConversationConfig takes Contents,
      // not String. Earlier draft passed a raw String here; that wouldn't compile.
      suspend fun generate(systemInstruction: String, userMessage: String): InferenceResult =
          withContext(Dispatchers.Default) {
              val convo = requireNotNull(engine).createConversation(
                  ConversationConfig(systemInstruction = Contents.of(systemInstruction))
              )
              convo.use {
                  val started = System.nanoTime()
                  val message: Message = it.sendMessage(userMessage)  // sync overload confirmed
                  val durMs = (System.nanoTime() - started) / 1_000_000
                  // Message.contents is a Contents wrapper (singular). The List<Content> lives
                  // one level deeper at .contents.contents. Content is a sealed class with
                  // subclasses Text / AudioBytes / AudioFile / ImageBytes / ImageFile /
                  // ToolResponse — only Text exposes a .text property, so filter for it.
                  val text = message.contents.contents
                      .filterIsInstance<Content.Text>()
                      .joinToString("") { it.text }
                  // Real tokens/sec from the SDK. Read after warm-up; behaviour pre-warm-up
                  // (0.0? NaN?) is unverified and worth capturing as a notes-file finding.
                  val tps = it.benchmarkInfo.lastDecodeTokensPerSecond
                  InferenceResult(text, durMs, tokensPerSec = tps)
              }
          }

      override fun close() { engine?.close(); engine = null }
  }
  ```

  Notes from the live SDK (Session 2 verification — supersede earlier "VERIFY" markers):
  - `Engine.initialize()` is slow (~seconds, up to ~10s cold); must run off main thread. `Dispatchers.Default` covers it.
  - `Conversation` is stateful by default. Fresh per generation = independent samples.
  - **Pattern 4 (persona as system prompt) maps directly to `ConversationConfig.systemInstruction`** — but `systemInstruction` is typed `Contents`, not `String`. Wrap with `Contents.of(string)`.
  - **`Message.contents` is a `Contents` wrapper, not a list.** The list lives one level deeper: `message.contents.contents: List<Content>`. `Content` is a sealed class; only `Content.Text` has `.text`. `filterIsInstance<Content.Text>()` before joining. The earlier plan draft had `message.contents.joinToString { c -> c.text.orEmpty() }`, which doesn't compile against 0.12.0.
  - `Backend.CPU(numOfThreads?)` takes an optional thread count. `Backend.GPU()` is no-arg.
  - `Conversation.sendMessage(String)` is the sync overload. Async variants exist (`Flow<Message>`); not used in the PoC.
  - **`Conversation.cancelProcess()` exists** — cancellation IS technically possible. The PoC still skips a Cancel button (UX clutter for marginal benefit during a 20-sample run), but the earlier plan's claim that "native inference can't be cancelled from Kotlin" was wrong.
  - **`BenchmarkInfo.lastDecodeTokensPerSecond` is a non-nullable property on Conversation.** Behaviour before any decode (pre-warm-up) is unverified — Session 2 should report what it returns before the first real generation as a notes-file finding (0.0, NaN, sensible default — all plausible).
  - `Engine` and `Conversation` both implement `AutoCloseable`; engine forwards `close()`, conversation uses `.use {}`.
  - **GPU backend fallback:** still wise to catch init failure and retry with `Backend.CPU()`, surface backend label in status line. Both outcomes are valid test data.

### 3. Cold-start warm-up

After `load()` (engine `initialize()`) succeeds, the harness creates **one throwaway Conversation** and runs one fixed short prompt ("Say hello.") via `sendMessage`. Discards both output and timing. Eliminates KV-cache setup + any first-call graph compilation from the 20-sample median. The eventual blog post quotes the steady-state number, not the cold one.

### 4. Prompt scaffolding (the patterns under test)

Collapsed into a single file `Prompts.kt`. No separate per-concept files. Data classes inline.

```kotlin
enum class Persona(val systemFragment: String) {
    WANDERER("..."), DIARIST("..."), FLANEUR("..."), EAVESDROPPER("...")
}
// Persona = voice and style only. Does NOT shape Pip's activities, places, or menu
// selections. The LLM picks freely from the menu; the persona colours the narration
// after. Asking a 1B model to vary voice is reliable; asking it to make persona-
// consistent preference judgments is flaky. (See memory: project-persona-voice-only.)
//
// The "Regular" archetype was dropped — it assumed Local-mode repetition ("knows the
// neighbourhood") which no longer exists in the one-mode design. Replaced with
// "The Diarist" (careful, small-detail-observant, short sentences) which travels
// without needing locality.

// Mode has been removed entirely from the prototype's vocabulary. Every postcard is
// "Pip went somewhere today." Mystery is purely a UI/reveal toggle on the same
// generation — not a separate prompt path. There is one prompt path.

data class OsmMenu(
    val placeLabel: String,          // e.g. "central Bristol", "near Helvellyn, Lake District"
    val items: List<String>          // ~8 natural-language lines from the Overpass query +
                                     // preprocessing pipeline. Real OSM data, not hand-authored.
)

data class PreferenceProfile(
    val likes: List<String>,
    val dislikes: List<String>,
    val remembers: List<String>
)

object UkAnchors {
    // Hand-curated UK seed list for the prototype. Real v1 list expands to ~50–100
    // entries across cities + national parks + places of interest.
    // Each anchor: (label, lat, lng, jitterRadiusKm).
    val seed = listOf(
        Anchor("central Bristol",          51.4545,  -2.5879,  3.0),
        Anchor("Edinburgh Old Town",       55.9486,  -3.1908,  1.5),
        Anchor("Soho, London",             51.5142,  -0.1359,  1.0),
        Anchor("Helvellyn, Lake District", 54.5275,  -3.0167,  4.0),
        Anchor("Tenby, Pembrokeshire",     51.6741,  -4.7080,  2.0),
        Anchor("Cairngorms NP",            57.0833,  -3.6667,  8.0),
        Anchor("Whitstable",               51.3590,   1.0260,  2.0),
        Anchor("Hay-on-Wye",               52.0775,  -3.1244,  2.0)
    )
    val profiles: List<PreferenceProfile> = listOf(/* 2 hardcoded */)
}

data class Anchor(val label: String, val lat: Double, val lng: Double, val jitterRadiusKm: Double)

data class PromptParts(val systemInstruction: String, val userMessage: String)

fun buildPrompt(
    persona: Persona,
    menu: OsmMenu,
    profile: PreferenceProfile
): PromptParts = PromptParts(
    systemInstruction = persona.systemFragment,
    userMessage = buildString {
        appendLine("Today you are in ${menu.placeLabel}.")
        appendLine()
        appendLine("Around you:")
        menu.items.forEach { appendLine("- $it") }
        appendLine()
        appendLine(profileBlock(profile))
        append("Pick what fits you and write an 80–150 word first-person postcard about today. ")
        append("You really went. Do not say 'imagined' or 'dreamed' or 'in my head'.")
    }
)
```

The split (system vs user) is a LiteRT-LM-friendly shape: persona → `ConversationConfig.systemInstruction`; user message → `sendMessage`. Pattern 4 literally.

**Major prototype shift (locked in this planning round):** the harness now uses **real OpenStreetMap Overpass queries**, not hand-authored menu fixtures. Reasoning: hand-authored fixtures were a guess about what real OSM preprocessed output would look like; using real OSM removes the guesswork. The prototype now validates the *whole pipeline* (anchor → jitter → Overpass → tag preprocessing → LLM picks + narrates) in one go. The cost is ~30% more Session 2 work (minimal Overpass client + tag preprocessing + UK anchor seed list); the benefit is Session 2 outputs that genuinely reflect production behaviour.

**The PoC test condition is now: can the full anchor → OSM → Gemma 3 1B → narration pipeline produce a postcard that (a) is coherent, (b) picks from real menu items without inventing off-menu places, (c) varies recognisably in voice across personas?**

Concrete Overpass usage for the prototype:
- One probe per Generate click. No probe-retry loop in the PoC (manual repeat if a menu is too thin — easier to observe failures).
- Bbox query around the jittered coordinate, ~500m–2km radius depending on anchor kind. Hardcode the radius per anchor for now.
- Tag set seed (to be iterated as samples come in): `amenity~"cafe|library|bakery|pub|restaurant|theatre|cinema|fountain"`, `tourism~"viewpoint|museum|attraction|artwork"`, `leisure~"park|garden"`, `historic=*`, `natural~"peak|water|tree_row"`, `route=ferry`, `highway~"footway|path"` (the last for hiking-relevant anchors).
- Preprocessing: each returned element → one natural-language line via a small `tagToPhrase()` template function. Keep lines 5–15 words. Drop unnamed or stub elements unless they're significant (a viewpoint or peak without a name still counts).
- Cap menu to ~8 items. If preprocessing returns more, prefer the items with richer tag data (name + secondary detail) over single-tag stubs.
- Attribution: include `User-Agent: Wend-Prototype/0.1 (contact@example.com)` on every Overpass request. Display "Map data © OpenStreetMap contributors" somewhere in the harness UI (footer line is fine).
- Cache: nothing for the PoC — every Generate re-queries. Cache design is post-prototype work.

Token budget remains comfortable: ~150 tokens menu + ~100 persona + ~50 framing + ~30 profile = ~330 input, well within Gemma 3 1B's effective window.

### 5. Scoring (Pattern 3, minimal)

`Scorer.kt` — top-level functions, no class.

```kotlin
data class Score(val lengthOk: Boolean, val mentionsMenuItem: Boolean,
                 val bannedHits: List<String>, val repetitionRatio: Double)

// expectTokens = keywords drawn from the menu items Pip was given.
// mentionsMenuItem = true if the output references at least one of them.
// Catches the make-or-break failure mode for the menu-driven architecture: Pip
// "picking" a place that wasn't on the menu (hallucination from training data).
// Real tokens/sec is read from LiteRT-LM's BenchmarkInfo, not computed here.
fun score(text: String, expectTokens: List<String>): Score

private val banned = listOf("imagined", "dreamed", "in my head", "as an AI", "I cannot")
// Case-insensitive, word-boundary. "imagine" hits; "imagination" does not.
private fun bannedHits(text: String): List<String> =
    banned.filter { Regex("\\b${Regex.escape(it)}\\b", RegexOption.IGNORE_CASE).containsMatchIn(text) }
```

Score is computed for every generation and logged. Not auto-rejected, not rendered prominently in the UI — the dev log needs to see duds, not hide them. No `PostcardScorerTest` — the deliverable is samples and a decision, not a verified scorer.

### 6. Harness UI (Compose, in `androidApp`, kept minimal)

Single screen, `HarnessScreen.kt`. One file. Top to bottom:

- Model status line: "Not loaded" / "Initializing…" / "Loaded (initialize N ms, warm-up M ms, backend: GPU|CPU)". Hardcoded path constant — no editable field. Backend label surfaces the GPU/CPU fallback decision so the dev knows which they're measuring.
- One "Load" button.
- One "Generate" button — picks `(persona, anchor, profile)` at random uniformly, fetches the menu via real Overpass query around the jittered coordinate, then runs the LLM. Disabled while in flight. **No Cancel button** in the PoC (cancellation IS technically possible via `Conversation.cancelProcess()` per LiteRT-LM 0.12.0 — earlier plan claim that it wasn't was wrong — but the UX clutter isn't worth it for a 20-sample run).
- One "Regenerate (same config)" button — re-runs with the last anchor/persona/profile combo. Re-queries Overpass (in the PoC, no caching; jitter re-rolls, so menu may differ — that's useful variance to observe).
- Output card: persona/anchor-label/jittered-coord header (e.g. *"Wanderer · Helvellyn, Lake District · 54.531, -3.021"*), the menu shown to Pip (collapsible — top item by default), generated text, duration ms, **real** tokens/sec from `BenchmarkInfo.lastDecodeTokensPerSecond`, `mentionsMenuItem` flag, banned-phrase hits as a one-line tag.

Showing the menu in the UI is a small departure from "minimal" but it's crucial for the menu-hallucination diagnosis — when `mentionsMenuItem = false`, the dev needs to see what Pip *was* given vs what Pip wrote. Keep it collapsible to maintain visual cleanliness.

No dropdowns for persona/anchor, no prompt expander beyond the menu view, no score panel, no copy button. Every generation appended to `context.getExternalFilesDir(null)/harness-samples.jsonl` as **one JSON object per line** (`{persona, anchorLabel, lat, lng, menuItems, profile, durationMs, tokensPerSec, mentionsMenuItem, bannedHits, text}`). JSONL chosen over TSV because postcards contain paragraph breaks. `org.json.JSONObject` is on the Android stdlib. The path is `adb pull`-able without root.

State held in a small `remember` block plus a coroutine — not a ViewModel. No lifecycle-survival need for a PoC. Process death means re-loading the model (~10 s), which is fine for a session.

### 7. Sample capture for the dev log

The `harness-samples.jsonl` file (see step 8 for the pull) is the safety net. Within the session, glance at the screen after each Generate, copy the text from the output card via long-press-select-share, paste into `docs/dev-logs/wend-devlog.md` Session 2 with a one-line qualitative observation. The file is the catch-all for samples you didn't annotate in the moment.

## Concrete steps (execution order)

Steps 1–3 are already complete from the Session 2 implementation start (LiteRT-LM 0.12.0 wired, build green, model on device). Steps 4+ are the resumed work.

1. ~~Resolve LiteRT-LM version~~ **Done — 0.12.0 in `libs.versions.toml` + `androidApp/build.gradle.kts`.**
2. ~~`./gradlew :androidApp:assembleDebug` build gate~~ **Done — green against AGP 9.2.1 / Kotlin 2.4.0 / KMP plugin.**
3. ~~Sideload Gemma 3 1B `.litertlm`~~ **Done — 584 MB at `/data/local/tmp/llm/gemma3-1b-it-int4.litertlm` on OnePlus 6T, verified.**
4. Create `harness/GemmaEngine.kt` using the corrected LiteRT-LM 0.12.0 API surface in Section 2 above (Message.contents iteration, BenchmarkInfo for tokens/sec, GPU→CPU fallback). Hand-test via a one-shot debug call in `HarnessActivity.onCreate` before wiring the UI.
5. Create `harness/OverpassClient.kt`: a minimal HTTP client (Ktor or stdlib) that posts an Overpass QL query for the tag-set in Section 4 around a given bbox, parses the JSON response, and returns a list of raw OSM elements. Plus `tagToPhrase()`: per-element function that maps tags to a single natural-language line (5–15 words). Plus `UkAnchors.seed`: the ~8 hand-curated UK anchor list. **Test against the public Overpass instance before wiring into the harness** — issue one query for a known anchor, eyeball the preprocessed menu. Tune the tag set and `tagToPhrase` template based on what the actual data looks like; this is iterative work and the iterations are content for the dev log.
6. Create `harness/Prompts.kt` and `harness/Scorer.kt`. **The four `Persona.systemFragment` strings are first-class work in this step.** Voice-only — four distinct narrative voices, locale-agnostic (Pip can be in Bristol or Tenby in either persona; voice colours the narration, not the choice). Hobbit-adjacent warmth as background influence, never explicit. Iterate the persona text and capture iterations in the dev log.
7. Create `harness/HarnessScreen.kt` and `harness/HarnessActivity.kt`. Add manifest entry for `HarnessActivity` with its own `LAUNCHER` intent-filter and `android:label="Wend Harness"`. UI per Section 6.
8. Launch HarnessActivity, click Load, wait for warm-up, click Generate 20+ times. Each click: random persona × random anchor → jitter → Overpass query → LLM generate.
9. `adb pull /storage/emulated/0/Android/data/uk.co.zlurgg/files/harness-samples.jsonl`. Paste samples into `docs/dev-logs/wend-devlog.md` Session 2 entry; one-line observation per sample, plus a note when the menu's content was particularly good/bad (since OSM preprocessing quality is now under test alongside the LLM).
10. Compute dud rate, menu-hallucination rate (`mentionsMenuItem = false`), and median tokens/sec from the file. Fill placeholder sections in `docs/notes/on-device-ai-notes.md`.
11. Document go/no-go decision with reasoning in the dev log. The decision is now two-pronged: (a) is Gemma 3 1B good enough on the LLM side, and (b) is the OSM preprocessing producing menus rich enough for Pip to work with? Both must be yes to proceed.
12. Write Session 3 handover under `docs/handovers/` reflecting the decision.

## File map

New files (all under `androidApp/src/main/kotlin/uk/co/zlurgg/harness/`):

- `GemmaEngine.kt` — `GemmaEngine` + `InferenceResult` data class.
- `OverpassClient.kt` — minimal Overpass HTTP client + `tagToPhrase()` template + `UkAnchors.seed` list + `OsmMenu` data class + `Anchor` data class.
- `Prompts.kt` — `Persona` (4 voices), `PreferenceProfile`, `PromptParts`, `buildPrompt`. Note: no `Mode` enum (collapsed to one mode); no `Fixtures` (replaced by `OverpassClient`).
- `Scorer.kt` — `Score` data class + `score()` + banned-phrase helpers.
- `HarnessScreen.kt` — single Compose screen.
- `HarnessActivity.kt` — entry point, hosts `HarnessScreen()`.

Six files. No tests.

Modified:

- `gradle/libs.versions.toml` — LiteRT-LM 0.12.0 entry (done) + **Ktor client entry (to be added in Session 2 — see "Engineering bar" below for the Ktor-vs-stdlib calibration)**.
- `androidApp/build.gradle.kts` — LiteRT-LM dependency (done) + Ktor client dependency.
- `androidApp/src/main/AndroidManifest.xml` — add `<activity android:name=".harness.HarnessActivity" android:exported="true">` with `LAUNCHER` intent-filter. **Also add `<uses-permission android:name="android.permission.INTERNET" />`** — required for the Overpass HTTP call. Earlier plan claimed "Zero network, no INTERNET" which was true under hand-authored fixtures and is now wrong.

Untouched:

- `androidApp/src/main/kotlin/uk/co/zlurgg/MainActivity.kt` — kept clean to avoid accidental main landings.
- `shared/**`.
- `iosApp/**`.
- All `docs/specs/*`.

## Risks, assumptions, edge cases

### Assumptions

- **LiteRT-LM `<verified-version>` + AGP 9.2.1 + Kotlin 2.4.0 + `com.android.kotlin.multiplatform.library` 9.2.1 coexist cleanly.** LiteRT-LM is more recent than MediaPipe was — likely tested against current AGP — but the new KMP library plugin is also recent, and the combination is unverified. Build immediately after dep addition to surface conflicts before writing code.
- **minSdk 24 is supported.** Not explicitly documented for LiteRT-LM in the docs page reviewed; surfacing the actual requirement is a Session 2 finding to capture.
- **Target device has ≥3 GB RAM and runs Android 9+.** Pixel 6a-class satisfies. Lower-end devices may OOM and that's an acceptable test outcome.
- **`Backend.GPU()` works on the target device.** Falls back to CPU on init failure; both outcomes are valid test data. Performance comparison between backends is bonus content for the writeup.
- **`/data/local/tmp/llm/` is readable from the debuggable app.** Standard Android. If a vendor ROM blocks it, fall back to pushing into `getExternalFilesDir(null)` instead.
- **Real tokens-per-sec available from `Conversation.benchmarkInfo.lastDecodeTokensPerSecond`** — no proxy needed. Read after warm-up; pre-warm-up behaviour (0.0? NaN?) is a Session 2 finding to capture.
- **LiteRT-LM `Conversation` statefulness is the documented default.** Plan creates a fresh Conversation per generation to keep samples independent. If the live SDK surprises us (e.g. `sendMessage` exposes a stateless path), capture that finding and simplify.

### Edge cases addressed

- Model file missing → `Engine.initialize()` throws; UI shows the failed path verbatim.
- GPU backend init fails → catch, retry with CPU backend, surface "GPU init failed, using CPU" in the status line; both outcomes produce valid test data.
- `getExternalFilesDir(null)` returns `null` if external storage is unavailable. Vanishingly unlikely on a dev device, but check on load: if `null`, surface "external-files dir unavailable, samples will not be captured" in the status line so the dev sees it before generating 20 samples into the void.
- **JVM** OOM during load/generate → caught and surfaced. **Native** OOM (likely path for the 600MB model + inference state) crashes the process via SIGABRT and cannot be caught from Kotlin. If it happens, restart the app and try a lower `maxTokens` or a smaller device test.
- Empty output → displayed as `(empty)`; score reflects fail; not crashed.
- Multiple rapid taps → button disabled while in flight.
- Process death → state lost; re-load is one click. Acceptable.
- Banned phrases → logged in score; not auto-rejected. Case-insensitive, word-boundary regex; "imagine" hits, "imagination" does not.

### Edge cases unhandled (deliberate)

- Cancellation of in-flight inference. `Conversation.cancelProcess()` exists in 0.12.0 (the earlier "can't be cancelled from Kotlin" claim was wrong); skipping a Cancel button is now a deliberate UX call for the PoC, not a technical constraint.
- Concurrent generations (single screen, button disabled).
- Background generation (out of scope).
- Persistence across reinstall (the samples file + dev log are persistence).
- Locale / RTL / accessibility (dev-only).
- Sample matrix coverage: 4 personas × 8 anchors × 2 profiles = 64 cells, plan generates 20+. With each generation also rolling fresh jitter (and so a fresh Overpass query), no two cells are truly identical. The dev log entry should note this is sampling, not exhaustive coverage.
- **One prompt path** (the mode collapse means there is no Local/Away/Mystery branching in the prompt). Mystery toggle is purely a UI/reveal decision applied after generation, out of scope for the prototype.
- **Overpass data quality varies per anchor.** A central Bristol query will return a long rich list; a Cairngorms anchor may return sparse mountain features. Both outcomes are valid test data — the question is whether Pip can write a good postcard from either. The prototype is also testing OSM preprocessing fidelity, not just LLM quality.

### Performance

- Model load expected 5–15 s cold. Warm-up generation discarded.
- Inference dispatched off main thread via `withContext(Dispatchers.Default)`.
- Memory: ~600 MB model + ~200–400 MB inference state. Engineer for graceful catch + report on JVM OOM; native OOM crashes the process.
- No "Generate ×2 + score" button — the user's pushback on harness polish makes this overkill. If the eyeball check on raw output suggests duds are common, we can add it later.

### Security

- **Network access** is required by the Overpass query. `INTERNET` permission added to the manifest. Egress is to `overpass-api.de` (or chosen mirror) over HTTPS. Each request carries `User-Agent: Wend-Prototype/0.1 (contact@example.com)` per OSM's policy.
- No external-storage permission needed. Model in `/data/local/tmp/`; samples written to `getExternalFilesDir(null)` — app-scoped on Android 11+, `adb pull`-able without root.
- No user free-text reaches the prompt. Coordinates come from the hand-curated anchor list + jitter; menu items come from Overpass JSON. Neither is attacker-controlled.
- Model is publicly distributed; no exposure concern.

### Engineering bar — calibrated per file

The "throwaway harness, inline beats modular" guidance is honest for the LLM-side files. It is **not** honest for the OSM-side files, because those lift into v1 production:

- **Throwaway shape** (delete-friendly, inline data, no tests, single obvious job): `GemmaEngine.kt`, `Prompts.kt`, `Scorer.kt`, `HarnessActivity.kt`, `HarnessScreen.kt`. These are scaffolding the LLM measurement; Session 3+ will reference them but won't lift them as-is.
- **Production shape** (named functions, typed exhaustive `when` on tag families, ready to lift to `shared/commonMain` for iOS later): `OverpassClient.kt`, `tagToPhrase()`, `UkAnchors.seed`. These are early versions of code v1 actually ships. The anchor list grows to ~50–100 entries; tag preprocessing iterates throughout v1; the HTTP client lifts to shared module when iOS arrives.
- **Ktor now, not HttpURLConnection.** Ktor is already on the spec's tech stack and lifts cleanly to `shared/commonMain` later. Writing the client twice (stdlib for PoC, Ktor for production) costs more than paying the Ktor dependency setup once. Add `ktor-client-core` + `ktor-client-android` (or `ktor-client-okhttp`) + `ktor-client-content-negotiation` + `ktor-serialization-kotlinx-json` to libs.versions.toml.

### Tag preprocessing scope cap

OSM tags are effectively unbounded. To avoid spending Session 2 iterating template combinations, **cap `tagToPhrase` at these 7 tag families on day 1**:

1. `amenity` (café, library, pub, restaurant, bakery)
2. `tourism` (viewpoint, museum, attraction)
3. `leisure` (park, garden)
4. `historic` (any)
5. `natural` (peak, water)
6. `route=ferry`
7. `highway~"path|footway"` — needed for hiking-relevant anchors (Lake District, Cairngorms); without it those menus collapse to peak + tarn

Anything outside the cap returns `null` and drops from the menu. Add a template only when a generated postcard reveals a clearly-important missing line type. Capture the iteration in the dev log — *"Cairngorms gave us only a peak and a stream until I added natural=wood, here's the before/after"* — that's exactly the kind of build-in-public material we want.

Resist the urge to be exhaustive on day 1. The OSM tag ontology is a tarpit; the seven-family cap is the calibrated bar.

## Verification

Session is complete when **all** of:

- `./gradlew :androidApp:assembleDebug` succeeds.
- HarnessActivity installs and launches on a mid-tier Android device.
- Model loads from `/data/local/tmp/llm/gemma3-1b-it-int4.litertlm`; warm-up generation runs without error.
- ≥20 samples captured verbatim in `docs/dev-logs/wend-devlog.md` Session 2 entry, each annotated with persona, anchor label, jittered coordinate, duration, `mentionsMenuItem` flag, and a one-line quality observation. Notes on menu quality (was the OSM-derived menu rich / sparse / weird) where relevant.
- Dud rate, **menu-hallucination rate** (`mentionsMenuItem = false`), and real tokens/sec (from `BenchmarkInfo.lastDecodeTokensPerSecond`, not a proxy) reported. The hallucination rate is the make-or-break number for the menu-driven architecture; tokens/sec is now a real measurement, not a word-count estimate.
- A representative ~3–5 raw Overpass JSON responses + the preprocessed menus they produced, captured in the dev log or notes for the OSM-preprocessing record. This is content for the eventual technical writeup.
- Placeholder sections of `docs/notes/on-device-ai-notes.md` populated with real numbers and observations.
- Dev log Session 2 contains explicit decision: **"Continue with Gemma 3 1B"** OR **"Fall back to Phi-3.5 mini"** with reasoning.
- Session 3 handover exists under `docs/handovers/` reflecting the decision.
- `CLAUDE.md` updated if any session-2 lesson is worth promoting.

## Out of scope (restated)

- iOS anything (Android-only harness; iOS gets a fresh one next session if needed).
- Nominatim reverse-geocode (`placeLabel` is set from the anchor label directly for the prototype, not from a reverse-geocode call — saves the Nominatim integration for Session 3).
- Real preference profile updates.
- Real postcard UI / styling.
- Mystery share / image generation.
- Persistence beyond the samples file + dev log.
- Onboarding, settings, scrapbook.
- Crash reporting, analytics.
- Unit tests for prompt template or scorer.

The harness is throwaway. If it starts looking polished, you're doing the wrong work.
