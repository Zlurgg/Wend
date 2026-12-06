# S112 kickoff — SUBTRACT the Bonsai rails from the Apple arm, and re-measure. Paste this to start.

> **S111** put the whole engine in `commonMain` (544 tests, **515 on Kotlin/Native**), built the iOS
> arm behind the S75 seam, and ran the first comparison. Read:
> [`session-111`](../../dev-logs/sessions/session-111-the-engine-moves.md) ·
> [`apple-vs-bonsai`](../../test-results/session-111/apple-vs-bonsai.md).

**S111 measured Apple's model running BONSAI's rails.** The branch's own rule says that is the one
thing not to do: *"Thirty sessions of compensation rails exist because Bonsai does things a stronger
model may not do at all. Carrying them into a new arm hides the very thing the arm is being run to
measure"* ([`session-roadmap`](../session-roadmap.md)). **This session subtracts them and re-measures.**

---

## 0. STEP ZERO — reproduce the baseline before changing anything

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest \
          :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

**Expect 544 tests, 0 failures — 21 in `androidApp`, 523 on the JVM in `:shared`, 515 on Native.**
A mismatch means something moved; find out what before building on it.

Then re-read one Apple batch you did not produce:
`python3 tools/read_ladder.py docs/test-results/session-111/apple-simulator`.

## 1. What S111 settled, so it is not re-argued

| | |
|---|---|
| a Swift class conforms to the exported `PlaceNarrator` | at compile time AND at runtime; no `expect/actual`, no cinterop |
| the engine is shared | `GameSession` and all of it in `commonMain`; `androidApp` is 2,827 lines of UI + platform |
| **one wiring** | `buildGameSession` — **the narrator is the only thing an arm may vary** |
| Apple's model is available in the SIMULATOR | the arm needs no iPhone to measure QUALITY |
| **greedy is deterministic** | same prompt → byte-identical output, 3 anchors / 7 attempts |
| `read_ladder.py` reads an iOS record unchanged | same keys, same encoder |
| **no cost figure exists for this arm** | 48 s/game is an M3, not a phone |

## 2. THE THREE FINDINGS THIS SESSION ACTS ON

1. **2 of 10 games could not run.** `CONTEXT WINDOW EXCEEDED` — Apple's window is 4,096 tokens and
   the tuned feed does not fit at the top tail. Not the line count (Yurihonjo fed 18 and played).
   **The feed must shrink for this arm, so the subtraction is forced rather than optional.**
2. **Every retry rail is inert.** No seed + greedy ⇒ attempt *N+1* IS attempt *N*. The leak retry,
   the viability retry and best-of-N do nothing here. **They are cost with no effect** — the first
   things to subtract, and subtracting them is free by definition.
3. **The leak rails do not transfer.** 0/10 → 3/8, against S98's **pre-rail** Bonsai baseline of
   4/10. The rails are not paying for their prompt tokens on this model.

## 3. The session — subtract, then read

**Order matters: remove what is provably inert first, because it costs nothing to justify.**

1. **Delete the retry mechanisms on the Apple arm** (or make attempts=1 there). Measured inert.
2. **Cut the feed to fit the window.** The cheapest lever is `MAX_LISTING_CANDIDATES = 18`. **Do not
   tune it to taste** — pick the value that makes the top tail fit, state it, and record how many
   games run.
3. **Then subtract PROMPT rails one at a time**, cheapest-to-justify first: the enumerated ban, the
   E2B-era residue, the ban's scoping. **One arm per change** ([[feedback-removal-establishes-cause]]
   — only removing an element proves it caused a tic).

**Place-matched, and now nearly free.** `captureAnchors` + `replayCapturedBatch` exist, and **greedy
determinism means one draw per prompt is exact** — no repeated sampling to average. That is a real
economy this arm has and Bonsai does not: capture ~20 anchors once, replay every prompt variant over
the same list, and differences are attributable to the prompt alone.

## 4. PRE-REGISTER THE READ, before the first batch

| row | Apple + Bonsai rails (S111, n=8) | what a subtraction has to beat |
|---|---|---|
| **games that RUN** | 8/10 | this is the first row; a rail you cannot run is not a rail |
| opener leaks shipped | **3/8** | needs to clear ~20pp, so ≤1/10 to claim anything |
| recitation longest | **40w** | Bonsai's is 13w |
| recitation, clues lifting ≥6w | 9/31 | |
| opener words, median | **103** (Bonsai 213) | |
| fed items named, median | **1** (Bonsai 2) | |
| ends_clean | 8/8 | Apple's one clean win — do not lose it |

**The noise floor is ~20pp at n≈10** ([[feedback-verify-the-control-is-held]]). Only the leak row
cleared it in S111. Say in advance which rows a change is allowed to move.

## 5. What NOT to do

- **Do not tune the feed to taste.** Cut it to fit the window, say what you cut, and read it.
- **Do not change the Bonsai arm.** It is the baseline. A change to both arms measures nothing.
- **Do not claim a cost number.** The simulator runs on the Mac and may not reach the ANE.
- **Do not fix the leak by adding a rail.** That is porting, in the other direction.
- **Do not port the map, the chat thread or the guess surface to iOS.** Still not on the path.
- **Do not let this become Track-B.**

## 6. Carried — do NOT start here

1. **No iPhone cost figure**, and none is obtainable from the simulator.
2. **The case-B image restriction is UNREAD** (S109) — pre-registered coverage 45–55%, mismatches 0.
3. **`Rome/Vatican` is unplayable** — 14 pin refusals, 0.49 km² country.
4. **The Android platform arm is blocked on hardware** (S110), and `BACKGROUND_USE_BLOCKED` makes the
   run store's overnight argument Bonsai-only.
5. **53 rungs, 0 arrow-only** · **P18 can be a satellite image** · **P948 banner unbuilt**.
6. **The main line is RESERVED** — the run store + backfill ([`session-roadmap`](../session-roadmap.md)).
