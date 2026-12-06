# S137 — THE FEASIBILITY CHECKS: WEND GOES WEB AS KMP, AND THE BUNDLE IS THE QUESTION LEFT

> **Checks only — no generator, no page.** Tests: **824** (29 `androidApp` + 795 shared Android-host),
> **783 on Native**, plus the new targets **780 JVM** and **779 wasmJs** (headless Chrome), all green.
> Every row's result, with its output quoted, is in [`web-generator-kmp`](../../plans/web-generator-kmp.md)
> §1 *Results (S137)* — **that is the record; this file is the index.** Next:
> [`session-138-kickoff`](../../plans/session-138-kickoff.md) — plan the web part.

---

## 1 · The rows

| # | result | the one line |
|---|---|---|
| F1 | **PASS** | `jvm()` + five `jvmMain` actuals + ktor **OkHttp** (the app's stack, not CIO). No commonMain dep was Android-only. 795 / 783 / 779 JVM / 29. |
| F4 | **PASS** | The REAL `buildGameSession` wiring on the JVM, writer faked, one record: schema = S133's (only empty `named_landmarks` arrays differ), system prompt byte-identical, user message differs only in live weather. |
| F5 | **PASS, byte-exact** | `tools/fm-writer` (Swift JSONL CLI) reproduced S133 Chapel Hill on seed 307527 — **656 of 656 chars, 3 of 3**; seed+1 diverged at char 9 (control exercised). **Host and iOS 27.1 sim are one model, seed-paired.** |
| F7 | **pipeline PASS · human read OWED** | capture → generate both on the host, Apple writing: **London/Covent Garden, 65 s**, leak gate fired once and the retry came back clean. **The user's read is the row.** |
| F2 | **PASS on wasmJs** | the WHOLE module compiles for the web, no split needed; 779/779 in headless Chrome; `scoreGuess` bit-exact with the JVM. |
| F3 | **FAIL on wasmJs · PASS on js(IR)** | wasm keeps **every top-level `const val String` (44/44)** — 31/353 prompt probes, none from the live S133 system prompt. js(IR): 0/353, 18 KB — but **135/779 tests fail** (JS RegExp rejects `(?m)`/`(?i)`) and scoring is 1 ulp off. js(IR) taken back out. |
| F6 | **PASS** | `llama-server` b10150 + Bonsai Q1_0: **MTL0 Apple M3, 37/37 layers** (read from the log), 7.4 s an opener at 69 tok/s. Seed-reproducible on Metal, **not** seed-paired with S133's emulator-CPU records (diverges at char 175). |

**Exit:** F1 + F4 + F5 ⇒ **the Apple generator is buildable**, and nothing in `shared` has to change for
it. F2 ⇒ the web target compiles; **F3 ⇒ the page must not be built on `shared` as it stands** — both
targets point at the `game-rules` module split, wasm so the page holds no prompt `const`s by structure,
js so it holds no pipeline regex. F6 ⇒ Bonsai's writer runs on the Mac if it is ever wanted.

## 2 · What was built and kept

- `shared/build.gradle.kts`: `jvm()`, `wasmJs { browser(); binaries.executable() }`, the `webMain` set
  (shared by js and wasm), `ktor-client-okhttp` (JVM) and `ktor-client-js` (web).
- `jvmMain`: the five actuals + a JVM `FileRecordSink`. `webMain`: the five actuals + `WebRules.kt`
  (`@JsExport` `wendScoreGuess`, `wendBullseyeRadiusKm` — the smoke-test surface, not a page API).
- `jvmTest`: `HeadlessGameRead` (gated `-DwendHeadless`, optional `-DwendFmWriter`) and
  `FmWriterNarrator`, the JVM twin of `AppleNarrator`. **Both are F4/F7 drivers, not the generator.**
- `tools/fm-writer/` (source + README; the binary is not committed). `kotlin-js-store/wasm/yarn.lock`.
- Two commonTest files `runBlocking` → `runTest` (wasm has no `runBlocking`); delays are recording
  lambdas, nothing measured moved. AGP 9.5.0 → 9.5.1 arrived from outside; user: keep it.

## 3 · What went wrong, mine

- **F4's first run was on `BASELINE`** — `buildGameSession` defaults to it; the app plays `DEFAULT`. Six
  `arm_rails` fields apart on the first diff. *The arm you measure may not be the arm the app plays*
  (S119/S121) — the generator must pass the arm explicitly.
- **The kickoff's "782 on Native" was stale** — S136b's test is common, so Native is 783. Found by set
  diff of test cases, not arithmetic.
- **F3's planned positive control was invalid** — the "unoptimised" wasm has already been through
  Kotlin's DCE. Validity came from the controls being found and the top-level-const census instead.

## 4 · The user, this session

- *"keep 9.5.1"* — the AGP bump stays.
- Asked how the web game is seen — confirmed **the game flow is kept** (opener → guess → clues → reveal),
  not a dump of the record: *"just checking we are keeping the game flow"*.

## 5 · Carried

- **The F7 read** (broken / OK / good) — the user's, owed. My unscored notes in the S138 kickoff.
- **S138's decisions:** the `game-rules` split; wasm vs js(IR); the js-joda import (ktor-js →
  `kotlinx-datetime`); the generator passes `DEFAULT` explicitly; macOS 27 deprecations moved together
  with iOS, by differential; the grapheme-vs-UTF-16 cap note.
- **From S136b, writer-independent:** the two mask misses, the off-anchor stops.
- **G3** and **sizing the off-anchor stop** — still owed, only on request.

Artefacts (gitignored): `docs/test-results/session-137/` — `f4/`, `f5/`, `f7/`, `f2-wasm/`, `f2-js/`, `f6/`.
