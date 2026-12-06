# S140 — THE SPLIT: THE RULES GET THEIR OWN MODULE, AND A SOURCE MAP WAS CARRYING THE NOTES

> **Built and committed** (`8b2d8c6`). The plan is [`web-generator-kmp`](../../plans/web-generator-kmp.md)
> §3a–§3b, built as written apart from §3 below. Before the build, an audit of what S141 onward stood on
> (`e759c94`) and the page session split into four (`ac9a692`, user). Next:
> [`session-141-kickoff`](../../plans/archive/session-141-kickoff.md) — the polygon rules.

---

## 1 · What was built

- **`game-rules/`**, KMP on android, iOS, JVM and js(IR): `GuessScoring.kt`, `Ladder.kt`, `Units.kt` and their
  actuals by `git mv`; `Geo.kt` and `RungCopy.kt` cut verbatim out of `ReverseGeocoder.kt` and `GameSession.kt`.
- **`web/`**, js-only on `game-rules`: an executable holding `WebRules.kt`, the only `@JsExport`s.
- **`wasmJs` and `webMain` are out of `shared`.** The pipeline can no longer reach a web build, and the wasmJs
  suite ended here, on purpose.
- **`tools/check_web_bundle.py`** (new) and **`tools/test_totals.py`** (now a set union over the two modules).

## 2 · The exit, read from the output

```
androidApp:testDebugUnitTest           29 run    0 failed  2026-11-09 17:49
game-rules:iosSimulatorArm64Test       86 run    0 failed  2026-11-09 17:49
game-rules:jsBrowserTest               86 run    0 failed  2026-11-09 17:50
game-rules:jvmTest                     86 run    0 failed  2026-11-09 18:00
game-rules:testAndroidHostTest         86 run    0 failed  2026-11-09 17:49
generator:test                         14 run    0 failed  2026-11-09 17:49
shared:iosSimulatorArm64Test          697 run    0 failed  2026-11-09 17:50
shared:jvmTest                        694 run    0 failed  2026-11-09 17:55
shared:testAndroidHostTest            709 run    0 failed  2026-11-09 17:50

androidApp 29 + (shared ∪ game-rules) Android-host 795 = 824 (the headline count)
Native 783 · JVM 780 · generator 14 · js 86 (each separate, never added in)
```

Every suite ran this session. All but `game-rules:jvmTest` predate the review's fixes, which touched only
`web/`, `tools/` and the plan. The bundle and the browser smoke below were re-run after them.

**§3a's three:**

```
1. set-diff of test-case names, before vs shared ∪ game-rules
   testAndroidHostTest    before 795  after 795  missing 0  new 0  dups 0
   iosSimulatorArm64Test  before 783  after 783  missing 0  new 0  dups 0
   jvmTest                before 780  after 780  missing 0  new 0  dups 0
2. androidApp 29 green · assembleDebug passes · iOS app for the simulator: ** BUILD SUCCEEDED **
3. git diff -M: Ladder.kt differs by FRAME_SPAN_MULTIPLE's `internal` alone; the other main files 100% renames;
   the 152 lines cut into RungCopy.kt and Geo.kt match the deleted lines apart from `internal`.
```

**F4's differential, Singapore/East Coast before and after:** 156 common key paths, 0 on either side alone;
`arm_rails`, system prompt and user message identical. **21 values moved:** timestamps, durations, the session id,
and the opener's **seed** with the fake text that echoes it (`364110` → `162291`; the texts are equal once the seed
is removed). The plan named only weather and timestamps; the seed is drawn per run, and the weather did not move
because the runs were minutes apart.

`wend-gen` still writes: São Paulo/West Side, Apple on macOS 27.2 (26B123), `records: 1 of 1 anchors`, exit 0.

**§3b's four:**

```
game-rules on js        86/86, no tolerance needed
check_web_bundle.py     prompt probes 0/233 · rail/persona 0/31 · banned 0/2 · source maps 0 · controls 38/38 · PASS
browser vs JVM          WARM 343.55606034104164 vs 343.5560603410417 (the known 1 ulp, ~6e-14 km)
                        BULLSEYE 1.504674816164952 on both · bullseye 5.0 on both
no bundler, no import map: a classic <script> from file:// in headless Chrome; 45 KB
```

**The instrument, read both ways:** a planted prompt, a `\u`-escaped prompt, a persona name, `@js-joda` and a `.map`
each exit 1; so does a dist with no controls, and a must-be-there string re-encoded as `\x`. The first *prompt
planted* row was void: a shell quoting error planted nothing, and it reported PASS. It was re-run from Python.

BEFORE and AFTER are in `docs/test-results/session-140/`.

## 3 · Where the plan was wrong or did not reach

| what | outcome |
|---|---|
| **`GuessScoringTest` was listed as moving whole.** 4 of its 26 cases use `landmarksNamedIn`, and `LadderTest` reached more of `shared` than the two symbols listed (`buildWinMessage`, `unquote`, `scriptedMissInside`, `photoSlotFor`…) | **Both split**, driven by the compiler's unresolved names rather than by reading: `LadderTest` 54 moved, 21 stayed; `GuessScoringTest` 22 and 4. Class names kept. The plan is corrected |
| **Webpack's source map embedded the Kotlin sources, comments included.** `web.js` had no `Pip`; `web.js.map` had nine, and the public repo gets *no Kotlin, no notes* | `sourceMaps = false`, and **any `.map` fails the check**, so catching it does not depend on a word happening to appear |
| **The four §3.0 calls taking a `GeoLookup`** | **Wait for §3c (S141):** nothing can feed them before the polygon test, so a signature now would be designed blind |
| **`DistanceBand.emote` was not on §3.0** | **Added** to the list and the facade; the page would otherwise carry a second hand-written copy |
| A new `expect` *owes three actuals* | True in `shared` only. `deviceUsesMiles` lives in `game-rules`, which owes js too. CLAUDE.md says so |

## 4 · The review (fresh agent, diff against plan)

**No blocking defects.** An independent lexer reproduced the same 233 segments; all 427 `shared` commonMain
segments miss the bundle, not only the two prompt files.

| finding | outcome |
|---|---|
| `isCorrect` returned as the string `"false"`, which is truthy, so `if (r[2])` on the page makes every miss a win | **Fixed:** out of the array; `wendIsCorrect(band)` returns a real boolean from `GuessResult`'s own definition |
| The check had no control on the probe path, so a bundler that re-encoded strings could lose every probe and still PASS | **Fixed:** the 15 literal segments of `GuessScoring.kt` and `RungCopy.kt` are now controls, found by the same path |
| The probe floor quoted S137's 353, which included Apple-prompt sentences this tool does not generate | **Fixed:** floor 220, against 233 |
| The app prefixes `band.emote`; not exported | **Fixed** (§3 above) |

## 5 · Before the build: the audit and the split

Asked whether the plans to the first batch were verified, the answer was **partly**, and three things S132 was
assigned had no recorded result: the Google Form POST, the MapLibre version, the clue cap. Those, §6.1's stale
*no build step* and an S141 exit that could pass with recording missing went into the plan (`e759c94`).

**The user then set the frame:** *"many tight well structured sessions that are focused and targeted is a good way
to a goal - rather than one session that meanders."* I had reported S141 running to two sessions as a risk. It became
four: S141 polygon rules, S142 exporter, S143 page, S144 recording, then S145 the first batch (`ac9a692`).
