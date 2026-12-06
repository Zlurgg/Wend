# S111 — the engine moves, and the rails do not travel with it

> **The session (user, S110):** build the iOS Swift side, sharing as much as possible. It ended with
> the whole game engine in `commonMain`, both arms wired by one factory, and the first
> Apple-vs-Bonsai ladder comparison.

**544 tests** (526 carried + 18 new), **515 of them now run on Kotlin/Native.**

---

## 0. Step zero corrected the plan twice, and the instrument was the problem both times

The kickoff's coupling audit was a grep for `^import (android|androidx|java\.…)`. It reproduced
exactly — `GameSession.kt` 4,143 lines / android=2 — and it was **blind to three whole classes of
coupling it therefore reported as clean**:

| class | instances |
|---|---|
| a **JVM-only ktor engine** | `OverpassClient`, `ReverseGeocoder` — 546 lines counted as zero-abstraction |
| a **fully-qualified INLINE use**, no import line at all | `android.util.Log.w`, `java.net.URLDecoder.decode`, `java.text.Normalizer` |
| an **API needing no import**, because it hangs off a JVM type already in scope | `Math.toRadians` ×14, `Math.floorMod`, `Map.getOrDefault`, `@Volatile`, `RegexOption.DOT_MATCHES_ALL`, `t::class.java`, `String.toByteArray(charset)`, `String.format`, `System.nanoTime` |

Every one compiles on Android and fails only on Native. **The compiler found all of them in five
seconds and no grep could have** — which is the general shape: *when the question is "does this
belong to the platform", the type checker is the instrument and a text search is a guess.*

⇒ **[lessons.md](../../notes/lessons.md#s111--a-coupling-audit-keyed-on-imports-cannot-see-three-whole-classes-of-coupling)**

## 1. The four abstractions were two, and the two that stayed were not the two predicted

| # | the kickoff said | what it took |
|---|---|---|
| 1 | `Log` — an `expect object` | **as predicted.** Named and shaped like `android.util.Log` so all 109 call sites are an import swap and no call is rewritten — a rewrite is where a tag drifts and a logcat filter written across S73–S110 stops matching. Surface counted, not guessed: `i` 56, `w` 43, `e` 10, no `d`/`v`. |
| 2 | `File` — okio or `expect` | **neither.** `WikitextCache`, one interface over the single method the three fetchers actually call. They never touch a file; only `WikivoyageCache` does, and it stayed. |
| 3 | dates — `kotlinx-datetime` | **no library.** `kotlin.time.Clock` is in the 2.4 stdlib and `Instant.toString()` is ISO-8601 in UTC by definition; both formats the recorder wants are substrings of it. `formatLongDate`'s pattern and locale were FIXED, so the JDK was only supplying an English name table and a day-of-week — both written out. |
| 4 | device + locale | **as predicted**, and the only genuinely per-platform pair: `currentDeviceInfo()`, `deviceUsesMiles()`. |
| — | HTTP (not predicted at all) | **no abstraction.** Not one of the five `HttpClient(OkHttp)` sites used an `engine { }` block, so ktor 3's default-engine resolution covers it and the argument simply goes away. |

## 2. Two near-misses that compiled, and what caught each

**The Haversine.** A greedy `sed` on `Math.toRadians(…)` matched across two calls on one line and
produced `cos(((lat1)) * cos(Math.toRadians(lat2)) * PI / 180.0)`. It compiled. Caught by reading the
diff, not by a test. Redone as a token-only substitution that cannot capture an argument.

**The recorded guess text.** `"%.4f".format(pin.lat)` builds `pin(lat,lng) BAND Nkm`, which
`tools/read_ladder.py` parses and every clue-side row derives from. The obvious replacement is
**wrong**: `0.00005 * 10000` is `0.49999999999999994`, so scaling-then-rounding prints `0.0000` where
the JVM prints `0.0001`. It compiled and all 526 tests passed. Caught by a cross-check against the
JVM formatter, which found that and one more (`-0.0`, where `value < 0.0` is false because IEEE says
`-0.0 == 0.0`). `formatFixed` now rounds the double's shortest round-trip representation as a digit
string; verified byte-identical over 60,000 coordinates.

⇒ **a mechanical port's failure mode is a value that changes and still compiles**, so the check is a
differential against the thing being replaced, not a test of the replacement.

## 3. THE CRASH — a quantified regex GROUP recurses on Kotlin/Native

The iOS ladder batch died twice, seconds after the first guess:

```
EXC_BAD_ACCESS (SIGBUS) — "Thread stack size exceeded due to excessive recursion"
kotlin.text.regex GroupQuantifierSet / NonCapturingJointSet / WordBoundarySet, under Regex.findAll
```

`RUNG_SENTENCE_RE` is S107's dotted-abbreviation fix:
`(?:\b[A-Za-z]\.|\b(?:St|Mt|…)\.|[^.!?])*[.!?]+|\S+$`. Native backtracks recursively through a
quantified **group** — roughly a stack frame per character — so a 900-char rung slice runs out of
stack. **The JVM runs the identical pattern without complaint.**

**No unit test could have caught it.** The behaviour is correct on both platforms; only the INPUT
LENGTH differs, and fixtures are short. It took a real batch on a real article. The neighbouring
`SENTENCE_RE` is fine, and the contrast gives the rule: `[^.!?]*` is a quantified **character class**,
which Native compiles to a loop. **Third instance of the regex-portability hazard here — after the
ICU class-init crash and `DOT_MATCHES_ALL` — and the first that is neither syntax nor semantics but
STACK DEPTH.**

**And the fix nearly changed the feed.** The old pattern **backtracks**: when the greedy `*` reaches
the end with no terminator it gives back its last group iteration until `[.!?]+` can match, so an
abbreviation's dot at the END of a run stops being an abbreviation and becomes the terminator —
`"…e.g. vs."` is one whole span, not a trailing token. The first scanner got that wrong and nothing
in the existing suite noticed. The differential test caught it on its second case.

⇒ **[lessons.md](../../notes/lessons.md#s111--a-quantified-regex-group-recurses-on-kotlinnative)**

## 4. One wiring, because a front-end that assembles its own inputs drifts

`OpenerSlice` fed **every** deduped near-pin; `GameSession` applies S98's hold-back. So the iOS arm's
opener was handed the three pins the Android arm deliberately withholds — the **head** of the
sitelink ranking, the most recognisable ones, in the primacy slots that S88/S90 measured as the
strongest naming lever the message has (a fed pin named in 5–6 of 8 openers against 19% for an
ordinary listing).

Measured on the runs before the fix — opener pins fed, iOS vs what Android would feed:
**Whitstable 8 vs 5 · Bristol 6 vs 3 · Sydney 5 vs 3 · Fez 0 vs 0.**

A difference in what the arms are FED would have been read as a difference in the MODEL, and it
pushed **toward the expected answer**: more famous landmarks means more naming and more leak, which
is the first thing anyone would attribute to a chattier model. **The S105 class again.**

The fix is not the one line. `buildGameSession` in `commonMain` is now the ONE wiring for both
platforms — **the narrator is the only thing an arm is allowed to vary**, enforced by construction.

⇒ **[lessons.md](../../notes/lessons.md#s111--a-front-end-that-assembles-its-own-inputs-is-a-second-arm-nobody-declared)**

## 5. The seam paid off, and the kickoff's central claim needed running

`PlaceNarrator`'s three generation methods are `suspend`. **Kotlin's interop docs cover CALLING a
suspend function from Swift and say nothing about IMPLEMENTING one.** The kickoff asserted a Swift
type could conform. It can, both at compile time and at runtime: Swift `async throws` satisfies the
generated completion-handler requirement, and Kotlin awaiting a Swift implementation returns.

**`AppleNarrator` is a Swift class conforming to the exported protocol.** No `expect/actual`, no
cinterop, no Kotlin binding to FoundationModels.

**And it shipped a bug of its own.** It cached the `LanguageModelSession`, which accumulates a
TRANSCRIPT — so run 2's opener was generated with run 1's place still in context (silent
contamination no counter here would catch), the transcript passed the 4,096-token window on run 3,
and `instructions` were fixed at the FIRST call so a later `clue()` would have run under the
opener's system prompt. Found by the user on the third tap. **The crash was the lucky part.**

⇒ **[lessons.md](../../notes/lessons.md#s111--a-session-based-api-breaks-a-stateless-contract-while-conforming-to-it)**

## 6. THE COMPARISON — S110's Bonsai batch against ten Apple ladder games

Full read: [`apple-vs-bonsai`](../../test-results/session-111/apple-vs-bonsai.md).

**Two of ten games could not run.** `CONTEXT WINDOW EXCEEDED` on Bilbao and Washington D.C./Shaw —
dense districts that filled the menu to its 18-line ceiling with long descriptions. Not the line
count: **Yurihonjo also fed 18 and played fine**. Apple's window is 4,096 tokens and the tuned feed
does not fit at the top of the distribution. **A breakpoint-map entry, not a bug.**

**The rails do not transfer.** Opener leaks shipped **0/10 → 3/8**, all of them the answer's own unit
stated outright (Perth *"Australia"*, Miryang *"South Korea"*, Falmouth *"Massachusetts"*). S98's
**pre-rail** Bonsai baseline was 4/10 — so Apple sits where Bonsai sat *before* the rails existed.
37.5pp clears the ~20pp noise floor; **nothing else in the comparison does.**

**And nothing was rescued, structurally.** Every Apple retry produced **byte-identical text** — 3
anchors, 7 attempts, 3 distinct outputs — where both Bonsai retries differed. `GenerationOptions`
has no seed and `sampling: .greedy` is deterministic, so attempt *N+1* **is** attempt *N*. **The leak
retry, the viability retry and best-of-N are all inert on this arm.** The same measurement answers
the pre-registered **greedy reproduction** row in the affirmative.

**Recitation is worse, not better.** Fewer clues recite (9/31 vs 12/34) but the ones that do recite
three times as much: **longest lift 40w against Bonsai's 13w**, median 13w against 7w. Three separate
40-word lifts, effectively copy-paste. First supporting evidence for the arm plan's pre-registered
hypothesis that **a stronger, safety-tuned model may be WORSE at this task**.

**The opener is half as long** — 213 words median to 103 — and names 1 fed item to Bonsai's 2.
Termination is Apple's one clean win: `ends_clean` 8/8 to 9/10.

**Cost is recorded and NOT compared**: 134 s/game on the phone, 48 s/game on a simulator running on
an M3. Different hardware, and it is not established the simulator reaches the Neural Engine.

⇒ **[lessons.md](../../notes/lessons.md#s111--a-retry-rail-assumes-the-seed-varies-the-sample)**

---

## What the module split looks like now

| | lines |
|---|---|
| `androidApp/src/main` — Compose UI, both narrator impls, JNI, recorder, disk cache | **2,827** |
| `shared/src/commonMain` — the whole engine | **14,475** |

`androidApp` keeps: `WendApplication`, `WendActivity`, `GameScreen`, `ChatThread`, `MapGuessSurface`,
`GameColors`, the three `bonsai/` files, `BonsaiNarrator`, `NanoNarrator`, `NanoProbe`,
`SessionRecorder`, `WikivoyageCache`.

Seven of the eight `internal` symbols widened during the move went back to `internal` once
`GameSession` was in the same module — including `FRAME_SPAN_MULTIPLE`, because `LadderTest`, which
straddled the boundary and forced the widening, moved to `commonTest` with the engine. `BatchJson`
stays public: `WendApplication` decodes a probe result with it from the far side.

**`androidApp/src/test` is down to two files** — `ChatProjectionTest` and `UnitsTest`, 21 tests. Every
other test moved with the code it tests, which is what kept `internal` intact.

**~93 test names lost commas, parens and colons**: Kotlin/Native rejects them in a backtick
declaration name and the JVM never minded.

## Carried out of this session

- **The 2 unrunnable games are the arm's most concrete limit.** Trimming the feed to fit would make
  the arms non-comparable, so it has to be its own arm with its own pre-registered read.
- **No cost figure for the Apple arm.** The simulator runs on the Mac and may not reach the ANE.
- **The comparison is n=8 vs n=10 on different anchors** — correct for a ladder batch, but place
  variance sits in every row and only the leak row clears the floor.
- **The iOS UI is one screen with two buttons.** No map, no chat thread, no guess surface.
