### Session 5 — Foundation code (sanity-check framework)

**Headline:** Built the foundation layer that every Phase 2 probe will measure against — six discrete code changes across `Scorer.kt`, `PostProcessor.kt` (new), `Picker.kt` (new), `MenuRetry.kt` (new), `Prompts.kt`, and the `Batch.kt` JSON schema. 72 unit tests across 5 suites; all green. The seventh foundation item — actually running the baseline batch on the Pixel — deferred to Session 6 because it requires on-device execution that this session's Mac environment can't do. **Phase 1 is code-complete; Phase 1 is "locked" once Session 6 records the baseline.**

**Why this session was code-only.** The Session 5 handover laid out seven foundation items: scorer patch, post-processor, picker, retry-on-thin-menu, length budget, picker-log infrastructure, and the foundation baseline batch. Items 1–6 are all Kotlin code that's testable with `./gradlew :androidApp:testDebugUnitTest`. Item 7 needs a Pixel, a model file, and 60+ minutes of generation time. Splitting these into two sessions matches the engineering-bar memory (foundation code is product-shape, test coverage matters) cleanly: this session pours concrete on the instrument, Session 6 takes the first measurement with it.

---

#### Item 1 — Scorer patch (`Scorer.kt`)

The Kawaguchiko "mura" loop from Session 4 (1,243 reps of `-mura-` in a single whitespace-free run, scored `loop_detected=false`) was the gate. Two complementary fixes:

1. **Added `-` to the 5-gram normalisation trim set.** Catches the cleaner case where each hyphen-glued token is still its own whitespace token.
2. **New `maxCharSubstringRepeat()` detector.** Slides a 4-char alphanumeric window across the raw lowercased text and counts repetitions. Threshold `> 50`. Whitespace-independent — catches the mura blob decisively (1,243 hits of `"mura"`).

`Score` extended with `charSubstringMaxRepeat`, `charSubstringMaxRepeatToken`, `charSubstringLoopDetected`, and a combined `loopDetected` verdict the rest of the pipeline reads.

**Anti-overindex tests.** First pass had 5 tests, three of them mura-related. The detector is mechanically generic but the test suite was narrow. Added three more:

- Synthetic `-dera-dera × 60` — proves the detector isn't tuned to the literal string "mura".
- Verbatim clean CJK + proper-noun sample (idx 21 from session-4 batch) with `"this"` × 5 and CJK `"湖上の女神"` — false-positive guard. Threshold 50 doesn't trip on real multilingual prose.
- Threshold boundary: `"abcd" × 49` passes, `"abcd" × 51` fires. Locks the bound; off-by-one drift gets caught.

Threshold calibration: a 130-word clean postcard's most-repeated 4-char alnum slice was 5 hits. 50 is ~10× above that noise floor and ~25× below the mura case (1,243). Comfortable margin.

#### Item 2 — Post-processor (`PostProcessor.kt`, new)

Single entry point `postProcess(text, maxWords = 320)`, three deterministic transforms applied in order:

1. **Intro strip** — two regexes covering `"Okay! Here's my postcard:"`, `"Here is my postcard:"`, bare `"Okay!"`. Matches both straight `'` and curly `'` apostrophes (real outputs use curly).
2. **Length trim** — walks the text counting words, recording sentence-boundary positions (`.`/`!`/`?` *followed by whitespace or EOS*, so `e.g.` mid-word doesn't count). Truncates at the last recorded boundary above cap. Fallback to first-N-words if no boundary exists in the cap window.
3. **Tail sanity** — if final char isn't `.`/`!`/`?`/`…`, append `…`.

21 tests covering each transform individually + composition + edge cases (empty, whitespace-only, double-ellipsis guard, mid-sentence `"Okay"` not stripped).

#### Item 3 — Picker (`Picker.kt`, new)

Port of `tools/pattern_n_eval.py`'s `pick_best` into Kotlin with two upgrades.

**Banned-phrase split in `Scorer.kt`.** The original scorer mixed two failure modes in one `BANNED_PHRASES` list:
- **Hard-banned**: `"imagined"`, `"dreamed"`, `"in my head"`, `"as an ai"`, `"i think i might be"` — conceit/identity leaks that PostProcessor can't fix.
- **Soft-banned**: `"okay! here's"`, `"here's my postcard"`, etc. — intro leaks that PostProcessor *does* strip.

`Score` now carries `hardBannedCount` and `softBannedCount` separately. The Picker treats them very differently.

**Sort order (7 dimensions, lower is better):**
1. `loopDetected`
2. `withinLengthBand` (inverted)
3. `hardBannedCount`
4. `mentionsMenuItem` (inverted)
5. **Cross-day staleness** — new — first 3 words of candidate in `recentFirstThreeWords` set
6. `softBannedCount` — *below* staleness, because PostProcessor auto-fixes intro leaks
7. `abs(wordCount - 225)` — final length-centre tiebreak

The crucial behaviour: a candidate that ONLY failed the intro check (soft-banned) wins over one with a real fault (hard-banned, no-menu). PostProcessor will strip the intro from the winner. Tested explicitly.

**Cross-day staleness key** uses `firstThreeWords()`, which itself calls `postProcess()` first so an intro leak (`"okay here's my"`) doesn't dominate the signature.

17 Picker tests covering each sort dimension in isolation, soft-banned softness behaviour (3 tests), cross-day signal (3 tests), input-order stability.

#### Item 4 — Retry-on-thin-menu (`MenuRetry.kt`, new)

Wrapper above `OverpassClient` for the "<5 menu items, re-jitter" case from the v1 spec.

**`sealed interface MenuFetch`** with three states:
- `Success(attempt, coord, query, rawExcerpt, elementCount, menu)` — got a usable menu, named which attempt.
- `AnchorExhausted(anchor, attempts, lastMenu, lastQuery)` — all attempts returned thin menus. Caller marks anchor invalid.
- `Failure(message, query, attempts)` — transport error. `OverpassClient` already retries transient HTTP internally; surfacing here means a real fault. **Caller does NOT mark the anchor invalid** — the anchor may still be good.

**`fetchMenuWithRetry`** is a pure function that takes the fetch as a callback, so it's unit-testable without a live `OverpassClient`. 11 tests including: success on attempt 1/2/3, exhaustion preserves `lastMenu`/`lastQuery`, transport-throw at attempt N returns `Failure(N)`, custom `minMenuSize` / `maxAttempts` honoured, jitter callback called fresh per attempt.

**`Anchor.valid: Boolean = true`** added to the data class — product-shape per the v1 spec. The harness uses a parallel `mutableSetOf<String>()` of invalidated labels (in-batch state), because the test bench and the product invalidate at different lifetimes. Documented in `BatchRunner`.

**`BatchRunner` wiring** — replaces inline Overpass call with `fetchMenuWithRetry`; `delayBetween` honours the 30s Overpass cooldown between in-cell retries; `attemptsOf()` increments the outer counter by the actual attempt count; cells of invalidated anchors skip Overpass entirely.

**`BatchSample.overpassAttempts: Int?`** added so the baseline batch JSON shows retry-rate data.

#### Item 5 — Length budget bump

The prompt asked for 80–150 words; Session 4 data showed Venice routinely overshooting (median 162, n=5/12 over the 170 band). Bumped to:

- **Prompt**: `"write a 150–300 word postcard about today"` (was `"80–150"`).
- **Scorer band**: `130..320` (was `70..170`). Slight overhang each side of the prompted range.
- **Picker `LENGTH_BAND_CENTRE`**: 225 (was 120).
- **`PROMPT_STRATEGY_BASE_PIP`** value bumped to `"base-pip-temp08-150-300"` so batch JSON carries the length info.

`PostProcessor`'s default `maxWords = 320` already matches; no change needed.

**Note for Session 6 / item 7:** the handover's "test with a 16-sample probe — if Venice bloats further, cap the prompt at 250" is a real on-device check that runs in the baseline batch. Unit tests can't show whether Venice now exceeds 320.

#### Item 6 — Picker-log infrastructure ("armed", not firing)

Three additions to `Picker.kt`:

- **`enum class PickerReason`** — `LOOP`, `OUT_OF_BAND`, `HARD_BANNED`, `NO_MENU`, `STALE`, `SOFT_BANNED`, plus a `CLEAN` sentinel. Each with a `serialName` for JSON.
- **`pickBestWithReasons(candidates, recent)`** returning a `PickerVerdict(winner: CandidateOutcome, losers: List<CandidateOutcome>)` where each `CandidateOutcome` carries `(candidate, originalIndex, reasons: List<PickerReason>)`.
- **`PickerLogEntry`** (`@Serializable`) matching the handover's JSON shape exactly: `timestamp, batch_id, anchor, sample_index, rejection_reasons, winner_index, winner_reasons`. `typealias PickerLogger = (PickerLogEntry) -> Unit` and `emitLogEntries(verdict, context, logger)` writes one entry per loser, each naming the winner.

**Single source of truth.** The seven sort dimensions inside `pickBest` are now extracted as helper functions (`isLoop`, `isOutOfBand`, `hardBannedCount`, `isNoMenu`, `isStale`, `softBannedCount`, `lengthDistance`) — both the comparator and `reasonsFor` consume them. The picker can't tag a winner with a reason and then pick it anyway, because the same boolean drives both the choice and the tag.

15 tests covering per-dimension reason tagging, multi-reason combination, STALE only fires with non-empty recent set, verdict winner/loser split, `emitLogEntries` fires one entry per loser with correct serialisation, JSON key names verbatim against the handover example.

**Why "armed" not "firing":** `BatchRunner` doesn't yet pick. Picking still happens offline in `pattern_n_eval.py` (which runs against the saved batch JSON). The Kotlin Picker is ready for v1 product wiring or for the Session 6 baseline batch to invoke; for Session 6's purposes the Python evaluator continues to do the picking, and the log file would be its output. Whether the log moves into BatchRunner is a Session 6+ decision.

---

#### Test surface — 72 unit tests across 5 suites

| Suite | Tests | What it locks |
|---|---|---|
| `ScorerTest` | 8 | mura loop catch, 5-gram regression guards, CJK / threshold false-positive guards |
| `PostProcessorTest` | 21 | intro strip / length trim / tail sanity / composition / edges |
| `PickerTest` | 17 | base case + each sort dimension + soft-banned softness + stale + tiebreaks |
| `MenuRetryTest` | 11 | success/exhaust/fail paths + custom params + delay sequencing + arg validation |
| `PickerLogTest` | 15 | reasons-per-dimension + verdict split + log entry serialisation |

`./gradlew :androidApp:testDebugUnitTest` — BUILD SUCCESSFUL.

JUnit deps added: `kotlin-test-junit` + `junit` to `androidApp/build.gradle.kts`. Previously there were none — this is the first session with unit tests in the harness module. They run in <2 seconds against the JVM (no Robolectric, no Android instrumentation needed for any of this).

---

#### Design calls worth remembering

These came up explicitly during the session and are likely to recur in probes:

- **Loop detection needs whitespace-independent and whitespace-dependent checks.** The mura case taught the lesson; the patched scorer codifies it. Any new failure mode that bypasses both should be the next test case, not a one-off fix.
- **Intro-leak penalty must be soft, not exclusionary.** A clean-but-introed candidate is post-processable. A real-conceit-violating candidate isn't. The sort order encodes this: soft-banned sits below cross-day staleness because staleness has no auto-fix.
- **Single source of truth for the seven sort dimensions.** Putting `isLoop` / `isOutOfBand` / etc. as private helpers in `Picker.kt`, consumed by both the comparator and `reasonsFor`, makes the picker structurally incapable of disagreeing with its own log output.
- **Foundation code gets unit tests; the batch runner stays throwaway-shaped.** Per [`feedback-engineering-bar`](../../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-engineering-bar.md), the engineering bar is asymmetric. `Scorer.kt` / `PostProcessor.kt` / `Picker.kt` / `MenuRetry.kt` get rigorous tests because every probe runs on them. `BatchRunner.kt` is wired by hand and run by eye on the Pixel.

#### What's deferred to Session 6

- **Foundation baseline batch (item 7).** Re-run the Session 4 matrix (4 anchors × 4 jitters × 1 persona × 3 samples = 48) with the full foundation stack engaged. Save as `session-5-batch-foundation-<timestamp>.json`. Run `tools/pattern_n_eval.py`. **This is the reference every Phase 2 probe compares against.**
- **Picker wiring into BatchRunner.** Currently picking happens offline in `pattern_n_eval.py`. Whether to bring it on-device for the baseline batch (writing `picker_log.jsonl` alongside the JSON) is a Session 6 decision — the infrastructure is armed either way.
- **The handover's prompt-cap-at-250 backstop.** "If Venice bloats further, cap the prompt at 250" — that's a real on-device check that runs in the baseline batch.

#### What the foundation work doesn't answer (and was never meant to)

- Whether 4B is meaningfully better than 1B at this task — Probe 1.
- Where the hardware floor sits — Probe 2.
- What hosted-model quality looks like as a ceiling — Probe 3.
- All the prompt / data / framework refinements that come after the comparative work nails down the macro answers.

The foundation is the **instrument**. The probes are the **measurements**. Both are valuable, neither is sufficient alone.

---

#### Source pointers

- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Scorer.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/PostProcessor.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Picker.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/MenuRetry.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/BatchRunner.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Batch.kt`
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/OverpassClient.kt`
- `androidApp/src/test/kotlin/uk/co/zlurgg/harness/` — five test files, fixture in `src/test/resources/mura_sample.txt`
