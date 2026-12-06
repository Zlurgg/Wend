# Wend on the web — KMP gains a host generator and a web target (S136)

> **The decision (user, S136):** the web game's content is a **batch run every so often**, not a sim
> session — *"we harness it and keep it simple"*. The app and the web game are **two separate things**
> on **one shared backend**: no separate repo, **KMP extends to the host and the web** alongside Android
> and iOS — *"it keeps us in the same shape with a shared backend."* Supersedes
> [`web-game-and-site`](web-game-and-site.md) §2.2's harness note (sim) and §6.1/§6.3's hand-ported JS
> scoring. Everything else in that plan stands: the review gate, daily unlock, the record, the
> public repo holding **output only**.

## 0 · The shape

```
game-rules/  NEW (S138) · KMP: android, ios, jvm, js(IR) — no ktor, no prompts, no pipeline
   └─ scoring, rungs, units, the rung copy, the polygon test — ONE copy

shared/  commonMain — the pipeline; api(game-rules)
   ├─ androidMain   bench app (Bonsai via JNI)                 — unchanged
   ├─ iosMain       bench app (Apple via Swift AppleNarrator)  — unchanged
   └─ jvmMain       the host generator's platform shims        — S137
       (wasmJs + webMain come OUT at step 3a: the pipeline can no longer reach a web build)

generator/  NEW · JVM CLI on shared:  wend-gen --writer apple --n 15 --out <dir>
   └─ writer seam: (system, user, seed) → text        — the ONLY thing that varies (S111)
        └─ apple  → tools/fm-writer: Swift CLI over FoundationModels (stdin/stdout JSON)

web/  NEW · js(IR) entry point on game-rules + the page (HTML + MapLibre)
   → built in Wend; the BUNDLE + game JSON are copied to site/ (output only; was Zlurgg/where-pip-went until 2026-12-06)
```

**S138 replaced this section's first shape** (the rules as a `jsMain|wasmJsMain` source set of `shared`)
on F3's result. The layout is the current official one: an entry-point module per app, over a
logic-only shared module where the UI is native. **js(IR) over wasm (user, S138)** — JetBrains
recommends Kotlin/JS for shared logic under a web-native UI, Wasm for shared UI; and F3 measured 18 KB
against 99 KB + a 196 KB loader, with every js(IR) failure in pipeline regex this module does not hold.

**Why not a separate repo:** the generator IS the shared pipeline; a second repo would carry a second
copy of it, and *a control rebuilt beside its subject drifts* (S111 → S125). **Why not a macOS-native
Kotlin target (S136 kickoff's option b):** the JVM already runs `shared` in `androidHostTest`; `jvm()`
is the smaller step, and the Apple writer is a separate process either way.

**Why a web target instead of §6.3's JS port:** the scoring would otherwise be a hand-written second
copy pinned by fixtures — *a second hand-written copy is a second chance to pick the wrong field*
(S114). Compiling the real `GuessScoring`/rung logic removes the port.

**The front-end is native per platform** (S114: *share the MEANING of a state, never its presentation*):
the web page is plain HTML + MapLibre over shared's rules, not Compose-for-web. Android stays Compose,
iOS stays SwiftUI.

## 1 · Step 1 — THE FEASIBILITY CHECK (nothing below starts until this passes)

**Where:** a worktree, said out loud as the throwaway exception — S136b is running a Bonsai batch on
`main` in parallel, and touching `shared/build.gradle.kts` under it risks its build. Merge only what
passes, after S136b closes. **S136b closed (`cb4db4d`) — `main` is clean, the reason is gone;** and its
result makes **Apple the writer** (Bonsai v11 9 broken of 15), so F6 is a fallback/blog row. F6's load
question is already answered: mainline `llama-cli` runs Q1_0 on Metal, 10.6 s per opener (S136b §6).

Each check has a pass condition written now. **Read the output, not the exit code.**

| # | check | pass | if it fails |
|---|---|---|---|
| F1 | `shared` gains `jvm()`; the platform actuals (`Log`, `foldDiacritics`, `currentDeviceInfo`, `deviceUsesMiles`, `getPlatform`) get JVM versions; ktor gets a JVM engine | `shared` compiles for JVM **and the existing 794 shared tests still pass on Android-host and Native** | find which commonMain dep is Android-only; if it is structural, stop and report |
| F2 | `shared` gains a web target (try `wasmJs`, fall back to `js(IR)`) for the **game-rules subset** | the scoring/rung code compiles for the web; a 3-line browser smoke test calls `scoreGuess` on a Kotlin-test fixture and returns the Kotlin value | if the whole module will not compile for web, split a `game-rules` module out of `shared` (the pipeline needs ktor; the page does not) |
| F3 | **the bundle leaks no method** — grep the built web bundle for prompt strings, persona text, rail names | **zero hits** (DCE should drop unreferenced code; check, do not assume) | the web entry point references too much → the `game-rules` split from F2 |
| F4 | a JVM `main` drives the existing headless path (`capture` → `GameSession.generateCapturedLadders`) with a **fake** writer | one whole game record written, schema identical to an S133 record (diff the keys) | the generate path has app-side dependencies → list them; that list is the step-2 scope |
| F5 | `tools/fm-writer`: Swift CLI, prompt in → text out, seeded | re-run S133 Chapel Hill **with its recorded seed 307527**; same first sentences as the record (step zero matched two sentences unseeded) | if seed is not honoured on macOS, record that the Mac and sim arms are not seed-paired and say so in the record |
| F6 | `llama-server` (sibling `~/StudioProjects/llama.cpp`, mainline, has `GGML_TYPE_Q1_0`) loads `Bonsai-4B-Q1_0.gguf` on Metal | it loads, **reports its backend**, and writes a coherent opener from the same Chapel Hill prompt | if Metal has no Q1_0 kernel, CPU is acceptable for a batch generator — record speed; if it will not load at all, Bonsai's writer is blocked, Apple's is not |
| F7 | one real end-to-end game: F4's driver + F5's writer | a whole game, masked, with clues, readable — **a human read, not a counter** | — |

### Results (S137)

**F1 — PASS** (on `main`, no worktree: the change is additive and kept). `jvm()` (JVM 11 bytecode,
matching `androidLibrary`) + five `jvmMain` actuals + `ktor-client-okhttp` on `jvmMain` — **OkHttp, not
CIO**, so the generator fetches through the same HTTP stack as the Android app (S112). The web-check
(ktor 3.6) found no official engine recommendation; CIO would be a second stack for no gain here.
`:shared:compileKotlinJvm` — `BUILD SUCCESSFUL` on the first attempt, **no commonMain dependency was
Android-only**. Then all four suites, from the XML reports, not the exit code:

```
testAndroidHostTest    tests 795 fail 0 err 0 skipped 0
iosSimulatorArm64Test  tests 783 fail 0 err 0 skipped 0
jvmTest                tests 779 fail 0 err 0 skipped 0   ← NEW: commonTest on the real JVM target
androidApp testDebugUnitTest  29 fail 0 err 0 skipped 0
```

**Added up** (as a set diff of test cases, not as arithmetic): commonTest **779** runs on all three
targets identically (0 JVM cases missing from either other target); Android-host = 779 + **16**
`androidHostTest`-only (the corpus reads, cross-checks, `NearPinPortCheck`); Native = 779 + **4**
`iosTest`-only. **The kickoff's "782 on Native" was stale** — S136b's added test is common, so it
landed on Native too: **783**. Total **824 + 779 JVM**.

Host identity in a JVM record: `model = "host JVM"`, `build` = JDK vendor version, `androidVersion`
(serialised key kept, S119's reason) = `os.name os.version`. Log goes to **stderr** so a generator's
stdout stays clean.

**F4 — PASS.** `shared/src/jvmTest/.../HeadlessGameRead.kt`, gated `-DwendHeadless=<dir>` like the corpus
reads — **the REAL `buildGameSession` wiring** (live Wikivoyage/Wikidata/Nominatim over ktor-OkHttp)
with only the writer faked, driven through `generateCapturedLadders` over S133's Chapel Hill anchor;
completion keyed on `BATCH_DONE` + the written file, never an idle window (S128). New: a JVM
`FileRecordSink` in `jvmMain` (same `<sessionId>.json` + `BatchJson` as iOS/Android). 23 s, one record:

```
HeadlessGameRead final: BATCH_DONE — Ladder batch complete — 1/1 games played to game-sessions/.
ONLY IN JVM:  []
ONLY IN S133: [.clue_reveals[].named_landmarks[].{lat,lng,name}, .opener_cell.named_landmarks[].{lat,lng,name}]
arm_rails equal: True        system_instruction equal: True
user_message chars 5393 vs 5367 — 9 differing lines, ALL the live weather block
```

- **The six missing paths are content, not schema:** the arrays exist and are `[]` — the fake text names
  no landmark, so they have no elements to walk.
- **The first run used the WRONG ARM** — `buildGameSession` defaults to `BASELINE`; S133 (and the app)
  play `DEFAULT`. The first diff showed 6 `arm_rails` fields apart. Re-run on `armRailsNamed(null)` —
  *the arm you measure may not be the arm the app plays* (S119/S121), and **the generator must pass it
  explicitly** (step 2).
- **The feed is identical to the iOS sim's:** byte-identical system prompt; the user message differs only
  in the weather, the one input already documented as unmatched across replays. Same three TOWN
  slices (Old Well · Bennett Place · Eno River). Clue rows **7 vs 9**: S133's two extra are REGION rows
  where Apple *"every attempt leaked: North Carolina"* — the writer's content, not the pipeline.
- **No app-side dependency surfaced** — step 2's scope is the CLI + the writer seam, nothing in `shared`.

**F5 — PASS, byte-exact.** `tools/fm-writer/fm-writer.swift` — JSONL in/out, one process per batch,
mirroring `AppleNarrator.generate` call-for-call (fresh session per call, `.random(top:seed:)` with
`UInt64(bitPattern: Int64(seed))`, caller's temperature and cap; the caller owns every number).
`--info` → `AVAILABLE — macOS Version 27.2 (Build 26B123)`. S133 Chapel Hill's recorded prompt,
`top_k` 20, T 0.5, cap 1,872 (`headroomCap(6,290)`), three times on the recorded seed and once on seed+1:

```
run0-seed307527  7998 ms  656 chars  IDENTICAL TO S133   common prefix 656 of 656
run1-seed307527  5854 ms  656 chars  IDENTICAL TO S133   common prefix 656 of 656
run2-seed307527  5858 ms  656 chars  IDENTICAL TO S133   common prefix 656 of 656
run3-seed307528  4416 ms  495 chars                      common prefix   9 of 656   ← the control
```

- **The seed is honoured on macOS, and the host and the iOS 27.1 sim run THE SAME MODEL** — a sampled
  draw reproduced to the byte is far past S136's two unseeded sentences. **Host and sim records are
  seed-paired**; a sim-era Apple number can be re-run on the Mac.
- **The control was exercised** (S118): seed+1 diverges at char 9, so the match is the seed, not a
  prompt so constrained that any draw would land there.
- ~6 s an opener warm (8 s cold), against ~8 s recorded on the sim.
- **Carried to step 2:** macOS 27 SDK deprecates `GenerationOptions.init(sampling:…)` (→
  `init(samplingMode:…)`) and `LanguageModelSession.GenerationError`. Kept, because the iOS app calls the
  same two and the CLI's job is to be the same call; move both together, by differential. **And** the
  app's cap is computed from Swift `String.count` (graphemes), a JVM caller's from UTF-16 `length` — equal
  on this prompt, can differ by a token on emoji-heavy text; it is a runaway cap, never reached here.

**F7 — the pipeline PASSES; the human read is OK (user, S138: *"game seems fine"*).** `HeadlessGameRead` with
`-DwendFmWriter=<binary>` swaps in `FmWriterNarrator` (jvmTest; the JVM twin of `AppleNarrator` — decoder
from the arm as `OpenerView.swift` builds it, caps from `NarratorBudgets`), and with no `ab-anchors.json`
**captures a fresh anchor on the JVM first** — so capture → generate both ran on the host (F4 had used
S133's captured file). **1 m 5 s for a whole game**, drawn **London/Covent Garden**, `DEFAULT` arm:

```
writer: Apple SystemLanguageModel.default — HOST process tools/fm-writer, macOS Version 27.2 (Build 26B123)
Itinerary attempt 0: clean=true ends_clean=true named=3/18 words=113 leaked=none
Clue gate FIRED at TOWN (leaked Covent Garden) — retrying once → attempt 1 leaked=none
HeadlessGameRead final: BATCH_DONE — 1/1 games played
```

Masked opener names Monmouth Coffee · St Martin-in-the-Fields · Aldwych station; 1 COUNTRY + 3 TOWN text
clues + the flag; 5 verdicts. The record names the host (`host JVM`, `Mac OS X 27.2`), never a phone.
**The ungated jvmTest suite is 780** (779 + `HeadlessGameRead`, which prints "skipped" without its flag).

**F2 — PASS on wasmJs, with no split.** `wasmJs { browser(); binaries.executable() }` + five actuals in
`webMain` (browser NFD for `foldDiacritics`, `navigator.language` region for units) + `ktor-client-js`.
**The WHOLE module compiles for the web on the first attempt** — ktor and the pipeline included — so
the `game-rules` split is not needed *to compile*. Two commonTest files used `runBlocking` (not on the
web) → `runTest`; their delays are recording lambdas, so nothing they measure moved. Then:

```
wasmJsBrowserTest  779 fail 0 skipped 0   ← headless Chrome; the SAME 779 cases as jvmTest (set diff: 0)
smoke page (ES module + import map), scoreGuess on GuessScoringTest's fixtures, vs the JVM:
  WEB  WARM|343.5560603410417|false      JVM  WARM|343.5560603410417|false
  WEB  BULLSEYE|1.2626634587135206|true  JVM  BULLSEYE|1.2626634587135206|true
  WEB  bullseye 5 24.678431878869453     JVM  bullseye 5.0 24.678431878869453
```

**Bit-exact.** Costs: ktor's JS client pulls `kotlinx-datetime` → **`@js-joda/core` is imported
unconditionally** by the loader (a bare npm specifier — the page needs the bundler or an import map);
and the bundle is 99 KB wasm + a 196 KB webpack loader.

**F3 — FAIL on wasmJs, PASS on js(IR).** 353 probes: every ≥24-char literal segment of `BonsaiPrompts.kt`
+ `Prompts.kt` and every sentence of S133's real Apple system prompt; plus rail/persona names; plus
controls that MUST be found (band names, the exports) — the instrument read both ways (S102).

```
                  size   prompt probes  top-level consts  rail/persona  controls
wasmJs .wasm      99KB   31/353         44/44             [Pip]         all 5
js(IR) shared.js  18KB    0/353          0/44             []            all 5
```

- **The wasm mechanism, measured not guessed:** Kotlin/Wasm keeps **every top-level `const val String`
  — 44 of 44 in commonMain — and 0 of 10 nested in objects**; DCE drops everything else. What shipped:
  old E2B strategy labels, the clue headings (*"A little about the country you were in:"*), the two
  QA canned lines, `OPENER_DOING_LED_DIRECTIVE`. **None of S133's real system-prompt sentences** —
  the live prompt does not leak; the method's *furniture* does.
- **js(IR) was tried as the plan's fallback and is not free either:** **135/779 commonTest FAIL**,
  every one pipeline code — Kotlin/JS `Regex` is JS RegExp, which rejects Java's inline `(?m)`/`(?i)`,
  so file-level regexes throw at init and cascade. Scoring and rungs pass. And **scoring is 1 ulp off**
  (`…3606` vs `…3607`: V8's `Math`; Kotlin/Wasm's own math matched the JVM) — ~6×10⁻¹⁴ km, matters only
  on a band edge, but it is not bit-identical. js(IR) was **taken back out** so no suite in the build
  is red; the actuals are in `webMain` so it is one block to restore.
- **What this hands S138:** both targets point at the **`game-rules` split** for different reasons —
  wasm because the page module would then hold no prompt `const`s at all (structure, not grep); js
  because the page would then hold no pipeline regex. Without the split, the cheapest wasm fix is to
  move the 44 consts into objects — a rule every future `const` would have to remember, which is the
  failure shape S115 names. **F3's grep runs on every export either way.**

**F6 — PASS.** Homebrew `llama-server` b10150 (mainline) + `Bonsai-4B-Q1_0.gguf`, `-ngl 99 -c 4096 -v`.
**The backend, READ from the log, not inferred (S75):**

```
llama_prepare_model_devices: using device MTL0 (Apple M3) - 12123 MiB free
load_tensors: offloaded 37/37 layers to GPU
load_tensors:   CPU_Mapped model buffer size =  52.07 MiB      ← the token-embedding table
load_tensors:  MTL0_Mapped model buffer size = 540.09 MiB
print_info: file type = Q1_0          (253 q1_0 tensors)
```

S133's **Bonsai** Chapel Hill prompt replayed verbatim through `/v1/chat/completions` (the server's jinja
template = the JNI's `common_chat_templates_apply`, `use_jinja`), Bonsai's locked sampler (T 0.5, top-k
20, top-p 0.9, min-p 0, cap 400):

```
seed 74906 (S133's)  7.4 s | prefill 1,397 tok @ 351 t/s | gen 232 tok @ 69.0 t/s | finish stop
seed 74906 again     7.5 s | identical to the run above: True
seed 307527          9.5 s | gen 356 tok @ 64.8 t/s
vs S133 (emulator CPU), same seed + same prompt: common prefix 175 chars, then diverges
```

- **Coherent, in register, and recognisably the S133 opener** for its first two sentences (Sutton's,
  the pharmacy, the 1890s photos). **Quality is not F6's question** — S136b's 9-broken read is.
- **Seed-reproducible on Metal, NOT seed-paired with S133's Bonsai records:** the input is byte-identical
  (the recorded prompt), so the divergence is the backend's numerics and/or the llama.cpp build — the
  record said `CPU` (emulator). The contrast with F5 is the finding: **Apple's host and sim are one
  model and one decoder; Bonsai's Mac and phone are one model on different kernels.**
- ~7 s an opener at 69 tok/s on the M3 — against S110's 120 s device-GPU and 273 s emulator-CPU.

**Exit:** a short note in this file — each row PASS/FAIL with the output quoted. **F1, F4, F5 passing
is enough to build the Apple generator**; F2/F3 decide the web target; F6 decides Bonsai's.

## 2 · Step 2 — the generator (S139)

**Lift `HeadlessGameRead` + `FmWriterNarrator` out of `jvmTest` into a `generator/` JVM application on
`projects.shared`.** F4 found no app-side dependency, so **`shared` does not change in this step** —
except the two record fields below.

```
wend-gen --writer apple --fm-writer <binary> --n 15 --out <dir> [--anchors <ab-anchors.json>]
```

`FmWriterNarrator` moves to `generator/`. `shared`'s `jvmTest` cannot see that module, so
`HeadlessGameRead` loses its `wendFmWriter` branch and stays the **fake-writer** check; a real game is
now a `wend-gen` run.

| what | how | why |
|---|---|---|
| **The arm is explicit** | `armRails = armRailsNamed(null)!!` at every `buildGameSession` call; no CLI flag for it | The factory defaults to `BASELINE`; F4's first run used it (S119/S121). `armRailsNamed(null)` is what `HeadlessGameRead` proved. |
| **Fresh draw per run** | `captureAnchors(n)` unless `--anchors` names a saved file; capture writes `ab-anchors.json`. **A fresh draw refuses an `--out` that already holds one** | [[feedback-fresh-anchors-each-pass]]. Capture reaches `BATCH_DONE` even on a failed write, so a stale file would replay as a "fresh draw". `--anchors` exists for a re-run after a failure, not for iteration. |
| **`--n 15`** | 15 requested for 10 slots; capture is capped at 4n attempts and can return fewer, so the run prints the captured count | The reviewer rejects and never edits; the next anchor in draw order takes the slot (`web-game-and-site` §3). If fewer than 10 pass, run again on a fresh draw. |
| **Timeouts scale with n** | capture and generate each get `n × 5 min` | `HeadlessGameRead`'s flat 5 and 15 min were sized for one anchor; F7's 65 s a game is ~16 min at 15. |
| **Completion** | `BATCH_DONE` *and* one written record per captured anchor. **Fewer records than anchors: print which are missing, keep what was written, exit non-zero.** `Phase.ERROR` exits non-zero | S128: key on what is written. `runLadders` catches per-game failures and still reaches `BATCH_DONE`, so the phase alone cannot see 14 of 15; S121: a stall must not destroy the batch. |
| **One writer only** | `--writer` accepts `apple`; anything else is an error | Apple is the writer (S136b). The seam is the constructor argument, so a Bonsai writer is a later class, not a redesign. **It is not built until asked** ([[feedback-rails-must-be-earned]]). |

**The record names what generated it** (S110/S119). F7's record already carries the writer, the macOS
build and `host JVM`. Two gaps, both fixed here:
- `git_commit` is `null`: pass `git rev-parse --short HEAD` to `buildGameSession(gitCommit = …)`, which
  already takes it.
- `session_label` reads `session-42-game-run` (`SESSION_LABEL`, `GameSession.kt:4601`). Leave the
  constant, and add **`generator`** as a record field only if a read ever needs to tell the two apart:
  the `device.model = "host JVM"` row already does.

**A host OS update is a model change** (S132): F7's `model.backend` already holds
`macOS Version 27.2 (Build 26B123)`, from `fm-writer --info`. **The check is that a batch's records all
hold the same string**, and the run prints it at the start. No separate `sw_vers` call.

**Done when:** `wend-gen --writer apple --n 2` writes two records on a fresh draw, and a key-diff
against F7's record is empty **wherever the array is non-empty on both sides** (F4: an empty array has no
element paths to compare), read from the output.

**Sized before the first real batch, not fixed:** the mask's misses (*Dorrigo Rainforest Centre*, the
accented *Santo Niño de Cebú*) — a read-only count over the S133/S136 Apple records (*probe the data
before picking the fix*). Until a count says otherwise the **review gate rejects them**. The
off-anchor stop is sized only if the user asks.

**The count (S139, `tools/count_mask_misses.py`, opener and every clue row, served or not):** over S133's 19
Apple games (`arm-apple` + replacements), **2 games, 3 of 90 surfaces**: *Dorrigo Rainforest Centre* under
`Dorrigo National Park`, and *Santo Niño de Cebú* + *Cebu–Cordova* under `Cebu City`. **The accent is not the
mechanism:** the unaccented `Cebu` survives too. `anchorOwnNames` splits a label only on `/ , ( )`, so a
multi-word label is one phrase and its head word alone is never covered. The S126–S128 batches show the same
shape (`Yeongdong County`, `Altai Tavan Bogd National Park`). **No fix chosen:** the review gate stands.

## 3 · Step 3 — `game-rules`, js(IR) and the page (S140–S144)

### 3.0 · The boundary, from the page's call list (`web-game-and-site` §6.2)

| state | what it calls |
|---|---|
| 1 Today, 3 Clue | nothing — game JSON only |
| 2 Hunting | `RungKind.huntingQuestion` |
| 4 Guess | `outsideEstablishedUnit` (first — see 3c), `scoreGuess`, `bullseyeRadiusKm`, `landmarkRadiusKmFor`, `rungSpanKm`, `rebandedAt`, `describedAltitude`, `firstKnownOutside`, `fallbackVerdictLine`, `formatDistance`, `DistanceBand.emote` |
| 5 Advance | `failureAltitude`, `GUESSES_PER_RUNG`, `buildAdvanceMessage`, `buildRungRevealMessage` |
| 6 Reveal | `revealBounds`, `guessPathSegments` |
| 7 End | `endsTheGame`, `LAST_GUESS_LINE` |

### 3a · The split (a MOVE, no behaviour change)

| moves to `game-rules` | notes |
|---|---|
| `game/GuessScoring.kt`, `game/Ladder.kt`, `game/Units.kt` | **Whole files, same filenames, same packages**, so no import changes and Swift's `GuessScoringKt` keeps its name. None uses `Regex`. |
| `GeoBounds`, `GeoPoint`, `GeoLookup` | Out of the ktor-using `harness/ReverseGeocoder.kt` into a new `Geo.kt`, package unchanged. |
| `buildAdvanceMessage`, `buildRungRevealMessage`, `LAST_GUESS_LINE`, `fallbackVerdictLine`, `endsTheGame` | Out of `GameSession.kt:4746–4816` into a new `RungCopy.kt`. **`internal` → public**, as is `FRAME_SPAN_MULTIPLE` (`Ladder.kt:401`): `shared` and its tests now reach them from another module. |
| `deviceUsesMiles` actuals | The Android, iOS and JVM actuals move; the web one becomes `jsMain`. |
| Tests that only exercise the moved code | Moved, not rewritten. `RevealBoundsTest` whole. **`LadderTest` and `GuessScoringTest` split** (S140: this row had `GuessScoringTest` whole, and 4 of its 26 cases use `landmarksNamedIn`): a case reaching any symbol that stays in `shared` stays with it, the rest move (54 of 75, 22 of 26), and **both halves keep the class name** so the set-diff below still lines up. |

**Stays in `shared`:** `ChatItems.kt` (it pulls the leak policy; the page gets masked text from the
JSON), the other four `expect`s, `GameRecord`, `GameSession`.

**Wiring:**
- `game-rules` needs the `kotlinSerialization` plugin and an `api` serialization runtime (`Landmark` is
  `@Serializable`, and `GameRecord` serialises it), and `androidLibrary { namespace = "uk.co.zlurgg.gamerules";
  withHostTest { } }`, or the moved tests have no Android-host suite.
- `shared` declares `api(projects.gameRules)`, so `androidApp` needs no change.
- **iOS needs `export(projects.gameRules)` on the framework.** `GameModel.swift`, `ChatThreadView.swift`
  and `GuessMapView.swift` use these types; without it Swift sees them under a module prefix or not at all.
- **`wasmJs` and `webMain` come out of `shared` in this same step**, with `ktor-client-js` and
  `kotlin-js-store/wasm`. A module cannot keep a target its dependency does not have, and removing it is
  the structural guarantee: the pipeline can no longer reach a web build. *A new `expect` then owes three
  actuals, not four* — update CLAUDE.md's line.

**Pass (from the XML reports, not the exit code):**
1. **Set-diff the test case names before and after, per target.** Android-host, Native and JVM: union of
   `shared` + `game-rules` = the old `shared` set, nothing missing, nothing new. Add it up as a set
   (S126). **The wasmJs suite (779) ends here, on purpose.**
2. `androidApp` 29 green; `assembleDebug` passes; **the iOS app builds for the simulator** (the `export`
   is invisible to Gradle's tests).
3. **The differential:** `git diff -M` shows only moved lines and the `internal` keywords; and F4's
   fake-writer game re-run before and after has the same keys, `arm_rails` and system prompt, with only
   the weather and timestamps moving (F4's known-unmatched inputs).

### 3b · js(IR) — re-run F2 and F3 on the module

`game-rules` gains `js { browser() }`. `web/` is a js-only module on `game-rules` with
`binaries.executable()` (dead-code elimination runs on an executable, so the check reads what a browser
downloads) and holds **the only `@JsExport`s**: `WebRules.kt`, moved out of `shared/webMain` and widened
to cover §3.0's list. **It flattens to primitives and arrays**, as it does now: `Rung`, `GeoLookup` and
`GuessResult` are not exportable, so the facade builds them inside Kotlin and the page never sees one.
**S141:** the four §3.0 calls that take a `GeoLookup` (`failureAltitude`, `firstKnownOutside`,
`describedAltitude`, `outsideEstablishedUnit`) are exported, fed by 3c's polygons (results below 3c). The page
reaches the exports at `web.uk.co.zlurgg.game` from a classic `<script>`. **Webpack's source map is off:** it
embedded the Kotlin sources, comments included, and the public repo gets none of that.

**New: `tools/check_web_bundle.py <dist>`.** S137's F3 probes were never committed. It regenerates the
probes from source (every ≥24-char literal of `BonsaiPrompts.kt` and `Prompts.kt`, the rail and persona
names), and exits non-zero on any hit, on **any `@js-joda` or `io.ktor` string**, or if a **control that
must be found** (the band names, the exports) is missing — so a broken instrument cannot read as a pass (S102).

**Pass:**
- `game-rules` commonTest on js: green, **except** an exact-`Double` assert that is off by the known 1 ulp,
  which gets a tolerance on the js run only. **Any other failure stops this step.**
- `check_web_bundle.py`: zero probes, zero js-joda, zero ktor, all controls found. Read the printed
  counts. **This is the proof for decision 3:** no source in the module imports ktor or
  `kotlinx.datetime`, and `kotlinx-datetime` reached the wasm classpath only under ktor.
- The F2 smoke: `scoreGuess` on `GuessScoringTest`'s fixtures in a browser against the JVM, within 1e-9 km.
- The page loads the output with no bundler and no import map.

### 3c · The rules the page needs that do not exist yet

- **The polygon test** — new, in `game-rules` commonMain: a ray-cast over GeoJSON rings, multipolygons
  included, so it runs under `commonTest` on every target. Fixtures from `web-game-and-site` §6.3: Palau,
  the antimeridian pair, a pin just off a coastline.
- **`GeoLookup` from the polygons.** The page has no geocoder: `failureAltitude` and `firstKnownOutside`
  compare `countryCode`/`region` with a rung's `matchKey`, and the exporter ships no `matchKey`. The facade
  builds its chain with fixed internal keys (**lowercase**: only the guess side is lowercased) and a lookup
  holding the matching key when the pin is inside the polygon, a different one when it is outside.
- **The pin refusal — a rules difference from the app, decided (user, S138).**
  The app refuses a pin outside a country or region already established, free, before any distance
  shows (`GameSession.kt:1444`, S95's triangulation guard). It refuses only on positive evidence, so open
  water (42% of S95's pins resolved to nothing) is allowed. **On the page the polygon answers everywhere**, so
  a sea pin and a pin just off a simplified coast both read *known outside*. **So:**
  1. the win discs are checked first, so a pin inside the bullseye or a landmark disc is never refused;
  2. then the refusal is ported, still free and still showing no distance, with copy that needs no place
     name (*"I didn't leave {unit}. Have another go, this one's free."*: the page has no `guess.label`).

  The cost is that open water is refused once a unit is established, which the app allows; the refusal
  says why and costs nothing.
- **The exporter must prove the answer is inside its own polygon.** *(S142: built; the byte budget became a 0.01°
  error bound, see Results (S142).)* `simplify_to_fit` raised tolerance to
  ~2° and dropped collapsed rings, so an island answer can fall outside its own country. `polygon_for`
  asserts it and `die`s; a game that fails is held rather than shipped.

#### Results (S141)

**Built:** `game-rules/…/Boundary.kt`: `Boundary` (even-odd ray cast over GeoJSON `Polygon`/`MultiPolygon`,
holes, both antimeridian forms), `BoundaryLadder` (the chain with fixed lowercase keys `inside`, and a lookup
answering `inside`/`outside` per unit), and `refusedPin` (the win from the pin's own `GuessResult` first, then
`outsideEstablishedUnit`). The refusal line moved to `RungCopy.buildPinRefusalMessage`; the app's string is
byte-identical and pinned by a test. `WebRules.kt` gains `wendIsInside`, the four deferred calls, `wendRefusedPin`
and `wendPinRefusalMessage`; the page passes each step's `polygon` as parsed, in a third parallel array.

**Read off the output:**
- **The exit row:** `BoundaryTest` 20/20 on Native, js, JVM and Android host, against shapely's answers on the
  exporter's own output (`tools/make_polygon_fixtures.py`): Palau, Fiji and Alaska across the antimeridian,
  South Africa with Lesotho as a hole, and a pin ~100 m either side of a real shipped edge on each. **The
  refusal never fires inside a win disc:** on all four edge pairs a pin outside the polygon but inside the
  bullseye, or a landmark disc, is not refused, and the control is exercised: without the win check it is.
- **The instrument read both ways:** deleting the hole test, the ring unwrap or the win-first guard each turns
  the intended tests red. Each export called in node against the built bundle, on Fiji's fixture: right
  answers, real booleans, real `null`s, and `undefined` and `null` polygon entries both read as no boundary.
- `check_web_bundle.py`: 0/233 probes, 0/31 rail and persona, 0 banned, no map, **46/46 controls** (the seven
  new exports and the refusal line among them), 53 KB.
- Totals (`test_totals.py`): 844 = 29 + 815 Android-host; Native 803, JVM 800, js 106: each S140's plus 20.

**Found: OSM's coastal boundary is the MARITIME one, so §3c's cost estimate was wrong in direction.** Palau
ships as a single 453-byte hull round the whole archipelago (2.6–8.4°N), Fiji's is buffered, and South Africa's
includes the Prince Edward Islands at 47°S. So **a pin just off a coast reads inside**: 5 km off Babeldaob is
Palau, and open sea south of Kadavu is Fiji. What reads *outside* is sea beyond the territorial waters. The
refusal's cost (open water refused once a unit is established) is therefore smaller than §3c said, and **on a
coast the buffer absorbs the simplification**; the edge fixtures test the boundary that actually ships.

**Not measured, and S142's (the review's finding): a LAND border has no buffer.** `simplify_to_fit` raises its
tolerance towards ~2° until a polygon fits 20 KB, and drops rings that collapse. Where it cuts a land border, a
pin a few km inside France reads *outside* (refused once France is established) and a pin in Germany inside
France's simplified edge reads *inside* (credited the country by `failureAltitude`); a dropped islet reads
outside its country. No fixture here can show it: the edge pins sit ~100 m from the SHIPPED edge, not the real
one. **S142 should print the tolerance each export settled at and measure the error against the raw polygon**
before deciding whether 20 KB is the right target. The answer-inside-its-polygon assert stays, for the same reason.

**S142 — the polygon pipeline against best practice (user, S141).** The rules take standard GeoJSON and are not
tied to the source; the source lives in `polygon_for` and in one assumption (the page's polygon is the unit the
bench's geocoder named, which holds by construction while both are OSM). Three exporter practices to settle,
**measure first, in this order:**
1. **Simplify to an ERROR bound, not a byte budget.** Print each export's settled tolerance and its error against
   the raw polygon (the land-border measurement above); then decide the bound and accept the size it costs.
2. **Simplify topology-aware, not ring by ring.** Per-ring Douglas–Peucker lets neighbours' shared borders
   diverge, which is the land-border gap. Candidates: a topology-preserving simplifier (mapshaper, TopoJSON), or a
   dataset pre-generalised at a known scale (Natural Earth 1:10m, ~1 km).
3. **A versioned static dataset instead of a live call per game** — reproducible, and the right shape at scale.
   Fine at 10 games under Nominatim's policy, so this one is the user's call, not a blocker.

**If the source changes, these move with it:** country keys by ISO code (Natural Earth quirk: France/Norway `-99`
in some versions); admin-1 matched by name to Nominatim's `state`, fuzzy, but only the 9 giant countries have a
REGION rung; **re-run `make_polygon_fixtures.py` and re-read the refusal's cost**: a land-only source (Natural
Earth) puts a pin just off a coast OUTSIDE, which undoes S141's maritime finding and enlarges what the refusal
takes away. The Kotlin rules need no change for any GeoJSON source.

**Nominatim splits antimeridian units at ±180** (Fiji, Alaska: parts meeting at the seam), and no shipped
ring jumps it; the unwrap is covered only by hand-written rings, one with a hole east of the seam (the review
found a hole could be unwrapped into a different world from its outer ring; holes now unwrap against it).

#### Results (S142) — the polygon pipeline, measured, then decided

**Measured** (scratch probe over 13 units: the five record exports, their land neighbours, S141's four fixtures;
raw Nominatim responses cached). **The 20 KB budget did not bind where it was feared and bound where nobody
looked:** 8 of 13 settled at the 0.005° floor (~0.55 km), Germany/Canada/South Africa at 0.008°, Alaska 0.0205°,
and **the USA and France at 0.084° (~9 km)** — France because its relation carries 91 parts, the overseas
territories, so the budget was spent on islets. Every raw vertex sits within the tolerance of the shipped edge
(Douglas–Peucker's guarantee, checked on Canada and the USA). A projected Hausdorff of ~100 km on Canada/USA was
the PROBE: an aeqd chord across a 2,000 km straight lon/lat edge (the 49th parallel), which the page's planar ray
cast reads as straight too; the lon/lat error is ≤ tolerance.

**Land borders, pins d km inside each side of the RAW border, read even–odd on the SHIPPED rings (misread/total):**

| pair | at today's budget | 0.005° | **0.01°** | 0.02° |
|---|---|---|---|---|
| France / Germany | 0.5 km 171/391 · 2 km 77 · **5 km 28** · 10 km 0 | 0 at every d | 0.5 km 30/391 · **1 km 0** | 1 km 26 · 2 km 0 |
| France / Switzerland | 0.5 km 153/392 · 2 km 68 · 5 km 0 | 0 | 0.5 km 25 · 1 km 0 | 1 km 29 · 2 km 0 |
| Italy / Switzerland | 0 | 0 | 0.5 km 32 · 1 km 0 | 1 km 29 · 2 km 0 |
| USA / Canada (lower 48) | 0.5 km 80/369 · 5 km 9 · **10 km 3** | 3–4 at every d ≤ 10 km | 0.5 km 11 · 1–10 km 3–4 | 1 km 17 · 2–10 km 3–4 |
| California / Nevada | 0 | 0 | 0.5 km 15/400 · 1 km 0 | 1 km 84 · 2 km 0 |

The USA/Canada residue is constant across tolerances, so it is not simplification: all of it is in the Gulf of
Maine (44.3–44.6°N, 67.1°W), where OSM's raw US and Canadian polygons OVERLAP (the disputed grey zone); both raw
polygons contain those pins too.

**Size at a fixed tolerance (JSON / gzipped):** 0.005° worst USA 106/37 KB, France 85/29; **0.01° worst USA 69/25 KB,
France 57/20**, everything else ≤ 27 KB; 0.02° USA 43/16. A game ships at most a COUNTRY and a REGION polygon.

**Decided on that output:**
1. **An error bound, not a byte budget: `POLYGON_TOLERANCE_DEG = 0.01`** (≤ 1.1 km north–south). Every land pin 1 km
   inside a border reads right on every pair; the cost is ≤ 69 KB raw / 25 KB gzipped on the largest unit, against
   the photos the page loads anyway (one is 455 KB). 0.005° buys the 0.5 km row for +50% bytes, which no map pin at country
   zoom resolves. The size is printed per export, not capped.
2. **Topology-aware simplification is not needed, by structure:** a game ships ONE polygon per rung, and no rule
   compares two neighbours' polygons, so a shared border that diverges between them is never read. The error that
   matters is one polygon against the truth, which (1) bounds. mapshaper/TopoJSON would buy nothing here.
3. **Static dataset: no — stay on Nominatim (user, S142).** The exported game JSON is the versioned artefact; a
   static land-only source would undo S141's maritime coast and buys only re-export reproducibility.

**Built:** `simplify_to_fit` is gone; `polygon_for` simplifies at the bound, refuses a ring that jumps the seam,
**asserts with `contains`** (`Boundary.kt`'s rule: inside some part's outer and none of its holes; per part, so an
invalid shape gets the page's answer — the review found an all-rings even–odd passed a hole poking out of its outer) that the answer is inside its own simplified polygon and `die`s (*held*) otherwise, and
prints the tolerance, parts kept and size. Read both ways: `contains` agrees with shapely on 39,000/39,000 random
pins over the 13 units; on Fiji's real polygon Suva ships and Port Vila is held. `make_polygon_fixtures.py` now
calls the same function at the same bound; regenerated, **every expected answer unchanged**, `BoundaryTest` green
on all four targets.

**Known, not acted on:** at 0.01° one of the USA's 55 shipped parts self-intersects (`is_valid` false; even–odd
reads a sub-km sliver of it as outside), and Germany's parts touch, so shapely calls the MultiPolygon invalid
though each part is valid. The page's ray cast is indifferent to the second and only sub-km affected by the first.

**§3e, run over every anchor label in the records (869 distinct):** 678 have no `/` and are unchanged; **179
resolve to the city**; **9 keep the district** because the city is a rung above (Singapore 4, São Paulo 3, Hong Kong
1, Macau 1); 3 spaced labels as before (`Lake District / Keswick` → `Keswick, Lake District`). S138's 172/15 counted
by name; the real function reads the LADDER, and six of S138's fifteen (`Hong Kong/Kowloon`, `Singapore/Little
India`, …) occur only in records with no ladder, where no upper rung exists to equal. On a current record they
follow the rule. `Washington, D.C./*` → `Washington, D.C.`; `Miyoshi (Tokushima)/Iya Valley` → `Miyoshi`, the
review gate's. **`Rome/Vatican` → `Rome`, inside the country `Vatican City`** — a city outside its own country,
and the page would refuse a Rome pin outside the 5 km disc with *"I didn't leave Vatican City"*. The rule as
written; one anchor; **the review gate's**, not a rule change.

**§3f, `tools/probe_win_area.py` (817 labels with a coordinate):**
- **City/District, the labels whose display name IS the city (169 measured): 2 city centres fall outside the
  bullseye, +1 on an assumed disc.** `Copenhagen/Northern suburbs` 11.3 km against Denmark's 10.4 km disc (1.09×):
  **one real miss for a player who reads *Copenhagen* and pins the centre.** `Singapore/Balestier` (1.09×) occurs
  only in pre-ladder records; on a current ladder it keeps the district. `Miyoshi/Iya Valley` (26.6 km vs an assumed
  25) is the review gate's. **§3e costs at most one win in the records**, a landmark entry's worth if the user wants it.
  *(The review caught the first run's count: it gave every pre-S96 record the widest disc, which hid Copenhagen;
  areas are now filled from the record's country.)*
- **Big places: 60 of 538 with a Wikidata area exceed their disc, 25 by 3×, 7 by 10×.** The list mixes two things:
  administrative areas a player does not picture (Chinese prefecture-level cities, Ankara's metropolitan
  municipality, La Tuque) and **the case §3f names, national parks**: Simpson Desert 18×, Mungo 14×, Kakadu 10×,
  Innes 4.8×, Yellowstone 4.6×, Altai Tavan Bogd 3.3×, Grand Canyon 2.5×, Glacier 2.1×, Sturt 1.8×, Yosemite 1.6×.
  Area is an upper bound on the problem, not a count of misses. **The user's call** whether the landmarks-array
  fix is wanted; the page does not wait.

**The F7 export, written** (`London/Covent Garden` → `London`, 12.1 KB, UK polygon 9.2 KB at 0.01°, 5/5 parts). The
page's polygon read with the real `wendIsInside` from the built bundle in node on 15 pins, against shapely on the
shipped AND the raw polygon: **15/15 agree three ways**, Strabane (UK) and Lifford (Ireland) ~2 km apart across the
Foyle included; Isle of Man and Jersey outside, Rockall inside (OSM's UK). *Covent Garden* survives only in
`sources`, as §3e intends — **so the page must not show `sources` before the reveal** (S143).
**Found for S143:** Commons served the photos at **960 px**, not the 640 asked (455 KB for one): `?width=` snaps to
Commons' thumbnail steps.

### 3d · The page

`web-game-and-site` §6.1, §6.2, §6.4 and §7 stand; **§6.3's hand-ported JS scoring and its JS fixtures are
replaced by 3a–3c**. **§6.1's *"no build step"* and hand-written `play/game.js` are replaced too:** the page
is built in `web/` over the compiled rules, and only what is served needs no build (3b: no bundler, no import
map). MapLibre, OpenFreeMap, no framework and the JSON fetched by day number stand. The page's source lives in
`web/`. The public repo receives the built bundle + game JSON + images; **no Kotlin, no prompts, no notes**.
`check_web_bundle.py` runs before every copy.

**Settle each of these before building on it: MapLibre and the clue cap open S143, the Form opens S144.** `web-game-and-site` left them to S132 and the pre-S140 audit
found no result recorded, so §6.1's *"checked current at S132"* is a claim, not a check:

| what | how | if it fails |
|---|---|---|
| **The Google Form POST** (§7) | The user creates the Form; POST one test row from a page with `fetch(…/formResponse, {mode: "no-cors"})` and read it back **from the Sheet**. `no-cors` hides the response, so the fetch resolving proves nothing | §7's fallback, a free-tier store (Supabase or Firebase, still £0): the user's call |
| **The MapLibre GL JS version** (§6.1) | Web-check the current release, pin the exact version, write it in this file ([[feedback-verify-current-standards]]) | — **S143: `maplibre-gl@6.16.0`**, see Results (S143) |
| **The clue cap** (§6.2) | Read `GameSession` for a cap separate from what the game JSON holds; port it if there is one, and write the answer here either way | — **S143: there is one, `GUESSES_PER_RUNG` = 3 per rung; ported**, see Results (S143) |

#### Results (S143) — the page

**MapLibre GL JS: `6.16.0`, pinned.** npm on 2026-11-10: `latest` is 6.17.0, published 2026-11-07; 6.16.0
(2026-10-25) is the newest release over two weeks old, and that is the pin. **v6 ships ESM only** (`dist/maplibre-gl.mjs`,
no UMD), so the page imports it from jsDelivr by full URL in a `<script type="module">`: no bundler and no import map,
as 3b requires. An `import` cannot carry an SRI hash, so a `<link rel="modulepreload" integrity=…>` carries it (sha384
in `web/src/jsMain/resources/index.html`, the CSS likewise). The worker is cross-origin, and MapLibre handles that
itself, read in its source: `$c()` sees the other origin and wraps the CDN URL in a blob `import`. That worker module
carries no hash. **Vendoring the two files is the alternative** if a CDN dependency is unwanted on the public site.

**The clue cap: there is one, and it is not the JSON's length.** `GameState.clueAvailable` = a clue queued for this
rung **and** `cluesAtRung < clueCeilingAtRung`, where the ceiling on the default arm (`clueOnDemand = true`, merged
S125) is `GUESSES_PER_RUNG` = **3**. `serveRungClueIfDue` stops at the same 3. `cluesAtRung` resets on every advance,
earned or given. **How a clue arrives, ported as is:** every guess that leaves the game open serves the next clue *at
the rung the player now stands on* (so an advance is answered by the new rung's first clue), and *Ask Pip for a clue*
serves one without spending a guess. Both stop at `min(3, clues the JSON holds)`. The pool is dealt in
`GUESSES_PER_RUNG` slices, so today the JSON never holds more than 3 and the cap cannot bind. It is ported anyway, so a
longer export cannot turn the button into a dispenser.

**Built:** `web/src/jsMain/resources/` (`index.html`, `game.js`, `style.css`), copied beside `web.js` by
`jsBrowserDistribution`. `game.js` holds the states, the map and the page's copy; **every rule is a `wend*` call**, in
`GameSession.resolveGuess`'s order: score → refusal (the win discs first) → `failureAltitude` → advance →
`describedAltitude` → `rebandedAt` → message → reveal-and-advance or end → serve a clue. Win discs are `landmarks` plus
every served clue's `landmarks`, as `namedLandmarks` reads the timeline. Two facade changes: `wendAdvanceMessage` takes
the page's last-rung line (`buildAdvanceMessage(…, lastAsk)`, defaulting to `LAST_RUNG_ASK`, so the app's string is
byte-identical, pinned by a new `LadderTest` case), and `wendBearingDegrees` drives the verdict's arrow. The map is
north-up and rotation-locked, as the app's is, because the arrow shows a geographic bearing on screen.
- **The page's copy:** the last rung asks *"Which place?"*, and an advance onto it ends *"Now — which place was I in?"*;
  the win says *"🎯  You found me!"* and the reveal says *"Your closest guess was ~N from where I was"*; the refusal is
  `wendPinRefusalMessage` with no place label. Verdicts are the bench's fallback lines (`wendFallbackVerdictLine`) in
  the app's shape, `emote  line  ·  ~N away`. **The 2–3 variants per band (site plan §2.3) are not written yet.**
- **`sources` appears only in the reveal** (S142). Photos are sized by CSS (100% width, max 360 px wide, max 40 dvh tall),
  because Commons serves 960 px. A covered photo is `blur(28px)` at 1.25× scale, and uncovering it spends nothing.
- **`check_web_bundle.py` is scoped to the new dist:** a bare `Pip` probe now applies to `web.js` only, because the
  page's own copy names the character. The persona display names are still probed in every file. Read both ways: `Pip`
  planted in `web.js` → exit 1; a dist with no `web.js` → BROKEN INSTRUMENT. Result: 0/233 probes, 0/31 rail/persona,
  0 banned, no map, **47/47 controls**, 66 KB of script.

**The exit row, looked at, not inferred:** headless Chrome over CDP at 390×844 (DPR 2, `mobile: true`), playing the
re-made F7 export (`London`, 12.1 KB) with real mouse events on the map and the buttons. Every state was read off a
screenshot:
- *Today:* the day number and the opener, with *Which country?* from the KIND.
- *Ask:* the climate clue. *Paris:* ☀️ the global band at ~214 mi, the arrow pointing NW, and the covered flag clue
  served automatically (illegible blur).
- *Manchester:* the earned advance with the page's line, the camera framed on the UK, and the first TOWN clue.
- *Dublin:* refused, free, no distance.
- *Edinburgh:* the within-rung band, arrow SSE. *Covent Garden:* *You found me!* and the reveal.
- A second play: three country misses gave the UK away with the bench's line; three town misses ended on
  `LAST_GUESS_LINE`; the reveal framed the closest guess (Cardiff, ~132 mi) and London with the dashed path.
- A third: give-up straight away, *"You didn't drop a pin this time."*
- **Found only by looking (S114/S115):** a 12rem gap in every clue bubble (a flex-basis acting vertically); the reveal
  squeezing the thread so the win line fell out of view (the reveal now joins the end of the thread, scrolled so the
  ending line sits above it); and on give-up, the answer marker centred under the sheet (`flyTo` lacked the sheet
  padding). All three were fixed and re-shot. A fourth was the driver's own: it clicked *Guess* before placing the pin,
  so every guess landed a step late. It was caught on screen, not in the page.

**The adversarial review (fresh context, given the code and `GameSession`, not this account) found four things, all fixed
and re-shot:**
1. The reveal's path waited on `load` after an `isStyleLoaded()` that is false while tiles load. `load` fires once, so
   a game ending mid-pan drew no line.
2. A refused pin could be committed again and again. The app's `canCommit` needs `guessPin != committedPin`; the page now
   holds the button, which reads *"Move the pin"*.
3. **The bench's fallback lines break S123 when they ARE the verdict.** A wrong-country pin could read *"So warm! You're
   almost right on me."* In the app the model is told the ladder first (`buildVerdictUserMessage`), and the fallback line
   is the rare degrade. On the page it is every line. So a miss now leads with the page's categorical ladder line
   (*Not this country.* / *Right country, not this region.* / *Right country, not the place yet.*), as site plan §2.3
   requires. Calais for London now reads *"Not this country. Getting warm — you've the right corner of the world. ·
   ~94 mi away"*.
4. The reveal said *"I went to"* for every ending. It now ports `RevealCopy`'s meaning: *You got it!* / *Out of guesses!* /
   *You were closing in!* (the last rung reached by guessing, then given up) / *Pip went to…*. A landmark win adds *"You
   pinned one of Pip's stops that day."*, because the page has no landmark names. **That line is unexercised:** every F7
   landmark is within 1 km of the answer, inside the 24.6 km bullseye, so F7 cannot produce a landmark win.

The reveal frames the CLOSEST pin, where the app frames the last-dropped one. Kept deliberately: it pairs with the
*closest guess* line.

**Not done, and not S143's:** the day-number unlock (§5): the page reads `?day=N` and defaults to 1. The share line and
*anything to add?* box (§7, S144). The per-band copy variants (§2.3). A real phone: this was Chrome's mobile emulation,
not a device, and Safari is unread.

### 3e · The answer is the place, not the district (user, S138)

**`game.answer.name` becomes the city; the scoring does not change.** The win is already city-scale: 24.6 km
for the UK, 25 km over 250,000 km² (the comment in `scoreGuess` saying ~28,000 is stale). So what points at the
district is the words, and the fix is the words.

In `tools/export_web_game.py::display_name`, with the upper rungs' names passed in:

```
parent/child (no spaces round the /):
    parent ≠ every upper rung's name  →  parent                 London · Walt Disney World
    parent = an upper rung's name     →  child, parent          East Coast, Singapore
anything else → as today                                        Yellowstone National Park · Keswick, Lake District
```

- **Equality, not substring:** `Mexico City` under `Mexico` is a city.
- Measured on the 869 anchors in our records: **172** resolve to the city, **15** keep the district (Singapore 6,
  São Paulo 4, Hong Kong 4, Macau 1 — Singapore's 5 km radius really is district-sized), **3** old spaced
  labels unchanged, **1** (`Miyoshi (Tokushima)/Iya Valley`) left to the review gate. **The 50 park-type
  anchors have no `/` and do not change.**
- **The ladder's TOWN `name` is exported raw** (`step = {"kind": kind, "name": r["name"]}`). Set it to
  `answer.name`, or the raw title still prints.
- **Display-only.** The record's `anchor_label` is untouched, because the leak policy derives forbidden
  terms from it; `sources` keeps the raw title for attribution.
- **The clue gate does not change** — that is a pipeline rail ([[feedback-no-change-on-one-finding]]).
- **Check:** run the real function over every anchor label in the records and read the table (*a deterministic
  transform needs no batch*).

**The win line** is the page's copy (`web-game-and-site` §2.3 already bars *"exactly where I went"*). **So is
the TOWN rung's question:** `huntingQuestion` (*"Whereabouts exactly?"*) and `buildAdvanceMessage` (*"can you
pin down exactly where I was?"*) are the bench's strings and stay as they are there; the page overrides both
with wording that asks for the place, which also reads right for a park.

### 3f · Count, before building anything (option B)

`tools/probe_win_area.py`, read-only, polite to the APIs (S115), prints a table and decides nothing:
- **`City/District`:** the parent article's `{{geo}}` against the district's, and against the bullseye. *How
  many players who correctly read "Melbourne" and pin the centre would miss?*
- **Parks:** Wikidata area (P2046) against the disc's area. Only 1 of 50 parks has placed stops in the records.

If the user decides it is needed, the fix is one more entry in the existing `landmarks` array at export; no
scoring change. **The page does not wait for this.**

### 3g · Order, and what is carried

| session | work | exit |
|---|---|---|
| **S139** | §2 the generator; the mask-miss count | 2 records, key-diff empty |
| **S140** | 3a split, 3b js(IR) | both pass lists read |
| **S141** | 3c's rules: the polygon test, `GeoLookup` from the polygons and the facade's use of it, the pin refusal | the polygon fixtures pass under `commonTest` on every target, js included; the refusal never fires inside a win disc |
| **S142** | the exporter: 3e's `display_name` and TOWN `name`, 3c's answer-inside-its-polygon assert; 3f the count; **the polygon pipeline (3c, S141 results): error bound, topology, static dataset** | the real function run over every anchor label and the table read; a real F7 export written; 3f's table printed; **each export's tolerance and boundary error printed, and the three practices decided on it** |
| **S143** | the page: 3d, §6.2's states, 3e's page copy | MapLibre's version and the clue cap answered in this file; the page plays a real F7 export to the reveal on a phone-sized viewport, looked at, not inferred (S115) |
| **S144** | recording: §7's Form, the consent line, the opt-out | the Form POST answered in this file; a finished game's row read back from the Sheet; opted out, nothing is sent and no id is created |
| **S145** | first real batch of 15, G3 review, export | 10 passed games and `review.json` |

**Carried, undecided:** macOS 27's deprecations (`GenerationOptions.init(sampling:)`, `GenerationError`) — app and
`fm-writer` move together, by differential. The grapheme-vs-UTF-16 cap — a runaway cap, note only. G3's anchor
sizing and the off-anchor stop — only if the user asks.

## 4 · Open, decided later

- Scheduling (cron/launchd) — only once a manual batch has been run and read.
- **Pack updates as a GitHub Action (user asked, S142; option for S146+, after S145's batch is read).** Split by
  where each step can run:
  - **Generate and review stay manual, on the Mac.** `wend-gen` needs Apple's on-device model, and GitHub's macOS
    runners are VMs without it (S132: the model comes from the host). G3 is a human read by design.
  - **Export stays manual too.** It reads private records and lives in private `Wend`; an Action would need a
    deploy token into the public repo to save a minute a batch.
  - **2026-12-06: Wend went public and `where-pip-went` folded into `site/`** — the deploy is `.github/workflows/pages.yml`
    (upload only); the export no longer crosses a repo, so the deploy-token argument above is moot.
  - **Worth building: check-and-deploy on `site/`.** On push: schema-check each `games/NNN.json`,
    re-prove each answer inside its own polygon, require image credits, then deploy Pages. It must use only
    what the public repo holds: **`check_web_bundle.py` reads Wend's prompts, so it stays the local step before
    the copy** and is not ported.
  - **No release cron needed:** the page picks the game by day number from files already published.
- Whether the bench app's iOS sim path is retired — no; it stays the bench. It just stops being how
  web content is made.
