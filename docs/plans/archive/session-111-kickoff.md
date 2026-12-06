# S111 kickoff — the iOS side, with as much shared as possible. Paste this to start.

> **S110** built the Android platform arm and the device refused it (`606-FEATURE_NOT_FOUND`),
> measured **120 s/run** on device GPU, and found at close that **Apple's on-device model runs on this
> Mac**. Read: [`session-110`](../../dev-logs/sessions/session-110-the-capability-check.md) ·
> the arm: [`ios-foundation-models-arm`](../ios-foundation-models-arm.md).

**The session (user, S110): build the iOS Swift side — the Android equivalent — sharing as much as we
can.** This supersedes S110's proposal of a macOS CLI replay harness; that idea is kept in the arm plan
as the cheap path to the batch rows, and §4 below says where it still earns its place.

---

## 0. STEP ZERO — re-run the audit before building on it, and check the baseline is green

**The table below is the whole reason this plan is credible, and it is my measurement, not yours.**
S110's own step zero produced a confident wrong answer from three commands and a docs page; the fix
each time has been to re-run the thing rather than quote it. This costs a minute.

```sh
# 1. the coupling audit — the §0.1 table should reproduce
for f in $(find androidApp/src/main -name '*.kt' | sort); do
  l=$(wc -l < "$f")
  a=$(grep -cE '^import (android|androidx|java\.io|java\.text|java\.util\.(Date|Locale|TimeZone))' "$f")
  c=$(grep -cE '^import (androidx\.compose|org\.jetbrains\.compose)' "$f")
  printf "%5s  android=%-3s compose=%-3s  %s\n" "$l" "$a" "$c" "$(basename $f)"
done | sort -rn | head -32

# 2. the green baseline that makes step 1 safe
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest -PwendOpencl
```

**Expect** `GameSession.kt` at **4,143 lines / android=2**, and **526 tests, 0 failures** (verified at
S110 close). **A mismatch means something moved since — stop and find out what**, because step 1's
entire safety net is *the move changed no behaviour, and the tests prove it*.

## 0.1 MEASURED, so it is not re-argued: the engine is ALREADY ~90% platform-agnostic

A file-by-file coupling audit (S110 close). **This corrects the claim in
[`ios-foundation-models-arm`](../ios-foundation-models-arm.md) §0 that porting is Track-B and takes
months** — that was inferred from `shared/` being 65 lines, not from reading `androidApp`.

| file | lines | platform imports |
|---|---|---|
| `GameSession.kt` | **4,143** | **2** — `android.util.Log`, `java.io.File` |
| `WikivoyageFetcher.kt` | 1,890 | 1 — `Log` |
| `Prompts.kt` · `BonsaiPrompts.kt` | 1,473 · 1,057 | **0 · 0** |
| `Ladder` · `GameState` · `LeakPolicy` · `GuessScoring` · `OverpassClient` · `ReverseGeocoder` · `UnitImage` · `OpenerRecord` · `MenuRetry` · `MenuFixture` · `PlaceNarrator` | ~2,400 | **all 0** |
| `UpperRung` · `NearPin` · `AnchorPicker` · `ItemImage` | ~1,870 | 1 each — `Log` |
| `LiveFacts` | 257 | `Log` + `SimpleDateFormat`/`Locale`/`TimeZone` |
| `Units.kt` | 77 | `android.icu`, `android.os.Build` — **genuinely platform** |
| `SessionRecorder.kt` | 402 | `Build`, `File`, dates — **genuinely platform** |
| `GameScreen` · `ChatThread` · `MapGuessSurface` · `BonsaiSpikeActivity` | ~1,620 | Compose — **SwiftUI replaces these** |
| `BonsaiNarrator` · `NanoNarrator` · `BonsaiLlama` | ~545 | JNI / ML Kit — **stay in `androidMain`, by design** |

⇒ **~5,300 lines move with no abstraction at all**, and **one logging abstraction unlocks ~8,000 more.**

## 1. The four abstractions, and that is the whole list

1. **`Log`** — an `expect object` or a tiny `Logger`. Unlocks ~8,000 lines across 7 files. Mechanical.
2. **`File`** — `okio.FileSystem` (multiplatform) or `expect`. Two files: `GameSession`, `SessionRecorder`.
3. **Dates** — `kotlinx-datetime` replaces `SimpleDateFormat`/`TimeZone`. Two files.
4. **Device + locale** — `expect fun deviceInfo()` and the measurement-system read in `Units.kt`.
   The only two that are *genuinely* per-platform rather than per-stdlib.

## 2. THE NARRATOR NEEDS NO `expect/actual`, AND THIS IS THE SEAM PAYING OFF

`PlaceNarrator` is **already an interface** (S75, built for exactly this). Kotlin/Native exports it to
Swift, and **a Swift class can conform to it and be injected**.

⇒ **`AppleNarrator` is a Swift type**, holding `LanguageModelSession`, passed into the shared engine.
**No cinterop, no `expect/actual`, no Kotlin binding to FoundationModels.** The Android side keeps
`BonsaiNarrator`/`NanoNarrator` in `androidMain` unchanged.

`GenerationOptions(sampling: .greedy, temperature: 0.5)` and `session.respond(to:options:)` are
verified working — [`tools/fm-probe`](../../../tools/fm-probe).

## 3. The goal for the session — ONE vertical slice, not the whole app

**An iOS app that writes one Pip opener for a real anchor, through shared prompts and shared engine
code, on Apple's on-device model.**

That is the smallest thing that proves all four claims at once: the sharing works, the seam works
across languages, Apple's model drives *our* prompts, and iOS produces real output. Extend afterwards;
do not start wide.

**Suggested order — stop and re-plan if step 2 fights back:**

1. **Move the zero-coupling files to `commonMain`.** No abstractions, no behaviour change. Android must
   still build and **526 tests must still pass** — that is the whole safety net for this step.
2. **The `Log` abstraction**, then `GameSession` and the fetchers follow.
3. **`AppleNarrator` in Swift**, conforming to the exported interface.
4. **A minimal SwiftUI screen** — one button, one text view. Not the game, not the map, not the ladder.

## 4. Where the CLI replay harness still earns its place

**The app answers *does it work*. It does not cheaply answer *is it any good*.** The batch rows —
refusal rate, greedy reproduction, mush, leak — want **n≈20 over captured prompts, unattended**, and a
CLI does that better than tapping a phone. Both build on the same shared code, so it is not a fork:
the harness is a second thin front-end over `commonMain`.

**Build it when the vertical slice lands**, not before, and read
[`ios-foundation-models-arm`](../ios-foundation-models-arm.md) §4 for the pre-registered rows —
**including the hypothesis that a stronger, safety-tuned model may be WORSE at this task**, which
S110's single sample suggested and nothing has yet tested.

## 5. What NOT to do

- **Do not port the Compose UI.** SwiftUI replaces it; a Compose-Multiplatform iOS screen is the
  *bench's* architecture, and Track-B's stated shape is **native front-ends** (user, S78-close).
- **Do not port MapLibre, the map surface, or the guess geometry UI yet.** Not on the slice's path.
- **Do not port `BonsaiNarrator` to iOS.** llama.cpp on iOS is real work and the iOS narrator we
  actually want to measure is Apple's.
- **Do not move `SessionRecorder` before something needs to record.** It carries three of the four
  abstractions on its own.
- **Do not let this become Track-B.** This is a branch session producing an arm; the run store and the
  main line stay reserved ([`session-roadmap`](../session-roadmap.md)).

## 6. Carried — do NOT start here

1. **The case-B restriction is UNREAD** (S109) — pre-registered coverage 45–55%, mismatches 0.
2. **`Rome/Vatican` is unplayable** — 14 pin refusals, `GAVE_UP`, 0.49 km² country.
3. **The Android platform arm** is blocked on hardware; `BACKGROUND_USE_BLOCKED` + the battery quota
   make the run store's overnight argument **Bonsai-only** (S110).
4. **53 rungs, 0 arrow-only** · **P18 can be a satellite image** · **P948 banner unbuilt**.
5. **The clue surface** — S107's §2 list, still uncountered.

## 7. What S110 settled, so it is not re-opened

| | |
|---|---|
| **a run costs 120 s on device GPU** | ×10 ladder batch, Adreno 750, 2.92× the emulator |
| **the comparator is the previous SESSION's batch** | not the corpus median (S106) |
| **the Android platform model is unavailable on this handset** | `606`, three probes; enrolment moves AICore, not the device list |
| **a package-presence check is not a capability check** | only a runtime call answers, and it may THROW |
| **print what has been verified, or say nothing is** | a label that names a model is a claim about it |
| **Apple's model is AVAILABLE on this Mac and replays a real prompt** | 6.4 s, no refusal, n=1 |
| **the engine is ~90% platform-agnostic** | measured file-by-file, S110 close — **not** a months-long port |
