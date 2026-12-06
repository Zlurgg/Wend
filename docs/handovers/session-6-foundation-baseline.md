# Session 6 Handover — Foundation baseline batch (Phase 1 close)

## Why this exists

Session 5 finished the foundation **code** (items 1–6: scorer mura fix, post-processor, Kotlin picker, retry-on-thin-menu, length bump, picker-log infrastructure). Item 7 — running the baseline batch — needs the Pixel and an LLM; couldn't be done from the dev environment Session 5 was in. This is that session.

This session closes Phase 1. After it, every Phase 2 probe compares back to the JSON this batch produces.

## Read first (in order)

1. [`docs/dev-logs/sessions/session-5-foundation.md`](../dev-logs/sessions/session-5-foundation.md) — what got built and how.
2. [`docs/handovers/session-5-foundation-then-probes.md`](session-5-foundation-then-probes.md) — the foundation framing this session completes.
3. [`docs/investigation.md`](../investigation.md) — the branch-purpose framing; prevents drift back to ship-thinking.
4. [`docs/test-results/session-4-batch-20260605-1031-results.md`](../test-results/session-4-batch-20260605-1031-results.md) — the prior baseline. This session's batch should be directly comparable in shape.

## Pre-flight (~15 min)

- **Branch:** `prototype-llm`. Pull latest.
- **Build:** `./gradlew :androidApp:testDebugUnitTest` should report 72 tests passing across 5 suites (ScorerTest, PostProcessorTest, PickerTest, MenuRetryTest, PickerLogTest). If anything's red, fix before booting the harness — a broken scorer means the batch JSON lies.
- **Device:** Pixel (or whatever SD8 Gen 3+ device you've been using). Earlier sessions confirmed SD8 Gen 3 is comfortable for 1B int4. ARM64-native AVD on Apple Silicon (Pixel_8 image) is the viable emulator alternative — slower wall-clock (~2× vs hardware) but produces identical batch shape. Check `adb devices`.
- **Model file:** `Gemma3-1B-IT-int4.litertlm` in the path the harness expects (`/data/local/tmp/llm/gemma3-1b-it-int4.litertlm` per `HarnessActivity.kt:8`). `adb push` if on emulator.
- **Strategy:** The harness defaults to `PROMPT_STRATEGY_BASE_PIP = "base-pip-temp08-150-300"` (bumped in Session 5 from `"base-pip-temp08"`). The string change is intentional — it marks the length bump in the JSON.

## Capture the fixture as a side-effect (~30–45 min, before the batch run)

**Why:** Phase 2 probes (model swap, hosted breakpoint, etc.) should hold the menu + jittered coord constant across batches so the only variable is what we're actually probing. Live Overpass means each probe sees different menus at the same anchors — that's measurement noise on top of the signal we want.

**The work:**

- **`MenuFetchSource` indirection** above `fetchMenuWithRetry`:
  ```kotlin
  typealias MenuFetchSource = suspend (Anchor, Int) -> MenuFetch
  ```
  Three implementations:
  - `LiveOverpassFetcher(overpass)` — current behaviour, calls `fetchMenuWithRetry` with the live OverpassClient.
  - `RecordingFetcher(inner, sink)` — wraps another source; on `MenuFetch.Success`, also writes a `FixtureCell` to the sink.
  - `FixtureReplayFetcher(fixture)` — looks up by `(anchor_label, jitter_index)`, returns the recorded `MenuFetch.Success` directly. Deferred to Session 7; see prep below.
- `BatchRunner` takes a `MenuFetchSource` constructor arg, default `LiveOverpassFetcher(...)` wrapped in `RecordingFetcher`. Capture is always-on for live batches; costs nothing if you discard the fixture.
- **`MenuFixture` schema** — `@Serializable` next to `Batch.kt`:
  ```kotlin
  @Serializable
  data class MenuFixture(
      val capturedAt: String,
      val sourceBatchId: String,
      val matrix: MatrixSpec,
      val cells: List<FixtureCell>,
  )

  @Serializable
  data class FixtureCell(
      val anchorLabel: String,
      val jitterIndex: Int,
      val jitteredCoord: JitteredCoord,
      val overpassQuery: String,
      val overpassRawBody: String,   // full JSON, not the 2KB excerpt
      val elements: List<OsmElement>,
      val attemptsAtCapture: Int,    // 1 for first-attempt; >1 for retry-on-thin-menu cases
  )
  ```
  Fixture file lives alongside the batch JSON: `session-5-batch-foundation-<timestamp>.fixture.json`. Same `batch_id` prefix.
- **Unit tests** — `RecordingFetcher` forwards every call to the inner source unchanged AND captures one `FixtureCell` per `Success`; `Failure` / `AnchorExhausted` are NOT written to the fixture (replay would be ambiguous).

**Scope ceiling.** Don't implement `FixtureReplayFetcher` in this session — it has no consumer until Session 7. Building it now is dead code.

## The batch (~60–90 min on-device)

## The batch (~60–90 min on-device)

Same matrix as Session 4: **4 anchors × 4 jitters × 1 persona × 3 samples = 48 samples over 16 distinct OSM locations**. The anchors are `SESSION4_ANCHORS` in `BatchRunner.kt`: Central London, Mt Fuji (Kawaguchiko), Old City of Jerusalem, Venice (San Marco).

Why the same matrix: every Phase 2 probe will use this same shape and these same anchors, varying exactly one variable against it. Direct comparability matters more than coverage breadth here.

Launch the harness app, pick `BASE` persona / `base-pip-temp08-150-300` strategy / 48 samples / save batch JSON. **Watch the first 4–6 samples by eye** so any new failure mode surfaces early — if the scorer is mis-flagging or the post-processor is misbehaving, you want to know at sample 5, not sample 47.

**Expected wall-clock:** prior Session 4 batch took ~58 minutes (Overpass cooldown dominates). Length bump (150–300 vs 80–150) roughly doubles per-gen time; budget 90 min worst-case.

**Batch ID:** save as `session-5-batch-foundation-<timestamp>.json` per the Session 5 handover. The `session-5` prefix matches when the foundation work landed, not when the batch ran — that's deliberate.

## Analysis (~30 min)

```sh
tools/pattern_n_eval.py docs/test-results/session-5-batch-foundation-<timestamp>.json
```

Compare to Session 4's headline table. The numbers worth pulling out:

| Criterion | Sess 4 raw 48 | Sess 4 Pat 3 | Sess 5 raw 48 | Sess 5 Pat 3 |
|---|---|---|---|---|
| Loops (scored) | 0/48 | 0/16 | ? | ? |
| Loops (true, incl. sub-token) | 1/48 | 0/16 | **expect 0/48** post mura fix | ? |
| Out of band (now 130–320) | n/a (different band) | n/a | ? | ? |
| Intro-leak (raw) | 2/48 | 0/16 | ? | ? |
| Intro-leak (post-processed) | n/a | n/a | **expect 0/48** | n/a |
| Menu grounding | 48/48 | 16/16 | ? | ? |
| Retry-on-thin-menu fires | n/a | n/a | ? (new signal) | n/a |

**Key questions to answer:**

1. **Does the patched scorer catch any sub-token loops in this batch?** If yes, the fix is doing real work; capture the sample. If no, the mura case was rare and the fix is a guard against recurrence rather than current failure.
2. **Does Venice still bloat?** Length-bump to 150–300 was meant to make the Venice over-write tolerable; if it still escapes 320 consistently, **cap the prompt at 250** per the Session 5 handover backstop. Edit `Prompts.kt`, re-run a small probe (8 samples — one anchor × all 4 jitters × 2 samples), decide whether to commit.
3. **Does retry-on-thin-menu fire?** Check `overpass_attempts > 1` count in the JSON. Old City of Jerusalem at 0.5km radius was tight in Session 4; this is the most likely candidate.
4. **Does the harness handle `AnchorExhausted`?** If it fires, you'll see the new `error.stage = "anchor_exhausted"` sample. Verify the JSON shape is sensible and the BatchRunner didn't crash.

## Results doc (~30 min)

`docs/test-results/session-5-batch-foundation-<timestamp>-results.md`. Same shape as `session-4-batch-20260605-1031-results.md`:

- Headline table comparing to Session 4.
- Per-anchor breakdown (loops, length-band, menu grounding).
- New: retry-on-thin-menu rate per anchor.
- New: scorer false-negative check — eyeball 4–6 random samples for sub-token weirdness the scorer might still miss (the mura fix was for the specific case we saw; other shapes might exist).
- 2–3 verbatim sample postcards for the dev-log writeup.
- Soft observations on prose quality at 150–300 words (does it bloat into moodboard? does the action-first prompt still anchor?).

## Dev log + Session 7 handover (~30 min)

- `docs/dev-logs/sessions/session-6-foundation-baseline.md`. Same voice as Session 5 — headline + sections per finding + honest assessment.
- One-line index entry in `docs/dev-logs/wend-devlog.md`.
- The post-Session-6 plan was split into two sessions (decided during Session 6 close):
  - [`docs/handovers/session-7-probe-infrastructure.md`](session-7-probe-infrastructure.md) — Phase 2 setup: retrofit a menu fixture from this batch's JSON, implement `MenuFetchSource` + `FixtureReplayFetcher` indirection, add `tools/reflex_pool_check.py`, fix the `BatchRunner.kt:235` hardcoded batch_id prefix, verify end-to-end with a 4-sample replay batch on Gemma 3 1B. No new measurement runs.
  - [`docs/handovers/session-8-probe-1-gemma-4-e2b.md`](session-8-probe-1-gemma-4-e2b.md) — Probe 1 (the actual measurement): swap to **Gemma 4 E2B** (`litert-community/gemma-4-E2B-it-litert-lm`) — pivoted from the originally-planned Gemma 3 4B after verifying Gemma 4 has shipped. Same matrix, replay source, deterministic menus from Session 6 fixture, compare cell-by-cell. Decision tree for Session 9 based on findings.

## Verification — session is "done" when

- `MenuFetchSource` indirection + `RecordingFetcher` landed, unit-tested, `BatchRunner` wired.
- `docs/test-results/session-5-batch-foundation-<timestamp>.json` exists.
- `docs/test-results/session-5-batch-foundation-<timestamp>.fixture.json` exists alongside it — captured during the same batch run.
- `tools/pattern_n_eval.py` has been run against the batch JSON; output captured.
- `docs/test-results/session-5-batch-foundation-<timestamp>-results.md` exists with comparable shape to Session 4.
- Dev log entry written for Session 6.
- Session 7 handover names: implement `FixtureReplayFetcher` first, then Probe 1 (Gemma 3 4B model swap) running on the replay source.
- **Phase 1 is locked.** The foundation instrument is calibrated against a known reference batch *and* the menu fixture exists for byte-identical probe comparisons.

## If something blocks

- **Scorer flagging clean prose as loops.** The char-substring threshold is 50 over 4-char alnum slices. If a clean 250-word postcard contains a real recurring 4-char ("this" × 10? a name × 15?), recalibrate the threshold and re-run the tests. The boundary test at 49/51 makes drift easy to spot.
- **PostProcessor mangling output.** The intro-strip regex was tested against curly-apostrophe forms. If a new intro shape surfaces (e.g. `"Sure! Here's..."`), add it to the regex + test.
- **AnchorExhausted on every anchor.** Means the foundation invalidation logic is wrong, or the menu threshold (`DEFAULT_MIN_MENU_SIZE = 5`) is too strict for some real-world cells. Check the Session 4 batch — most cells had 8–10 menu items; if Session 5 is dropping below 5 routinely, something regressed.
- **Venice still over-writes past 320 even with the bump.** Apply the 250 cap to the prompt (`"150-250 word postcard"`), keep the scorer band at 130-320 to allow some overshoot, re-run a single-anchor probe to verify, then re-run the full baseline. Document the cap as a known prompt setting.

## What NOT to do this session

- **Don't start Probe 1 (model swap) in the same session.** Mixing foundation measurement with probe measurement pollutes both. Probe 1 needs its own clean session with the baseline data already in hand for comparison.
- **Don't wire the Kotlin Picker into BatchRunner mid-batch.** The Python evaluator handles picking offline. Bringing on-device picking is a separate concern — useful for v1 product code, not for closing Phase 1.
- **Don't refine the post-processor or picker against this batch.** This is a *measurement* against the foundation as it stands at the end of Session 5. If the batch surfaces a problem, capture it, but defer the fix to a foundation-refinement session. Otherwise the baseline data isn't a baseline.

## After Session 6

Phase 1 closes. Phase 2 starts in Session 7 with Probe 1 (Gemma 3 4B model swap). The probe menu in [`docs/investigation.md`](../investigation.md) sketches the rest — but pick one at a time and let each session's results inform what comes next.
