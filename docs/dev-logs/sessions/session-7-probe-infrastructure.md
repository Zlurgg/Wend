### Session 7 — Probe infrastructure (Phase 2 setup)

**Headline:** Six small items, no measurement. Built the indirection that lets every Phase 2 probe see the **same** menus and coords as the Session 6 baseline — `FixtureReplayFetcher` plus the retrofit script, plus a standalone reflex-pool tool, plus the long-overdue `batchIdPrefix` fix. End-to-end verified with a 4-sample replay batch on Gemma 3 1B: every menu/coord/query byte-identical to Session 6 London/j0, zero Overpass calls, picker still picks past raw failures. **Phase 2 infrastructure is locked**; Session 8 is now a clean one-variable model swap.

**Why this session existed at all.** The Session 6 close split the post-Phase-1 plan in two. The original "Probe 1: Gemma 3 1B → 4B" plan would have run a fresh batch with fresh Overpass calls, which means each probe sees subtly different menus from the baseline (random jitter; the live OSM database also drifts). That conflates "is the bigger model better?" with "did the menu happen to be easier this time?" and "did Overpass return a different shape today?" Splitting probe-infra (S7) from probe-measurement (S8) traded one half-session for measurement we can actually attribute.

---

#### Item 1 — Retrofit a menu fixture from the Session 6 batch

The Session 6 handover had a pre-batch item (~30–45 min code work) to wire `RecordingFetcher` so the baseline doubled as a captured fixture. That code didn't get written — the baseline ran as-is. Session 7 retro-fits a fixture from the existing JSON instead, which works because everything `FixtureReplayFetcher` actually needs at replay time (menu_lines, jittered_coord, overpass_query, overpass_raw_excerpt, overpass_element_count, overpass_attempts) is already on `BatchSample`. The raw OSM elements and full body that `RecordingFetcher` would have captured *aren't* used downstream — they only matter if you want to rebuild the menu differently than the original run.

`tools/build_fixture_from_batch.py`: takes a batch JSON, picks the first sample per (anchor, jitter) cell that has menu_lines, emits a `MenuFixture` JSON. Output marked `retrofit: true` so any downstream reader knows the provenance.

Verified on the Session 6 batch: 16 unique cells, retry-on-thin-menu cells preserve their attempts count (Kawaguchiko/j0 = 3, Venice/j1 = 2, Venice/j2 = 2 — matches the Session 6 results doc once jitter labels are 0-indexed vs 1-indexed).

#### Item 2 — `MenuFetchSource` indirection + `FixtureReplayFetcher`

New file `MenuFixture.kt` holds:
- `MenuFixture` + `FixtureCell` — `@Serializable` schema with explicit `@SerialName` snake_case mapping (matches the Python-emitted JSON).
- `parseMenuFixture()` — `Json { ignoreUnknownKeys = true }` so future schema extensions don't break old code.
- `interface MenuFetchSource` — `suspend operator fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch`. Regular interface, not `fun interface` — call sites construct named classes, not anonymous lambdas, so the suspend-SAM gymnastics aren't worth the risk.
- `LiveOverpassFetcher(overpass, delayBetween)` — implements MenuFetchSource by calling `fetchMenuWithRetry`. Constructor delay-between-attempts callback so the harness can wire cooldown without `LiveOverpassFetcher` knowing about progress reporting.
- `FixtureReplayFetcher(fixture)` — implements MenuFetchSource by lookup on `byKey`. **Throws `IllegalStateException` on missing key** — silent fallthrough would mask probe-matrix-vs-fixture drift, which is exactly the bug class this whole layer exists to prevent.

`BatchRunner` got one new constructor arg (`menuFetchSource: MenuFetchSource = LiveOverpassFetcher(overpass) { delay(OVERPASS_COOLDOWN_MS) }`) and the inline `fetchMenuWithRetry` call in the cell loop replaced with `menuFetchSource(anchor, jitterIdx)`. Default keeps `HarnessActivity` working unchanged.

One trade-off worth flagging: per-retry progress messages are gone (the `delayBetween` closure no longer has access to `onProgress`). Per-cell progress is preserved. Acceptable — the user-visible loss is one progress string during the rare retry-cooldown window.

Tests: 6 new across 2 suites. `MenuFixtureTest` parses the retrofitted fixture (16 cells, all keys distinct, Kawaguchiko/j0 attempts=3 preserved). `FixtureReplayFetcherTest` covers (a) happy-path field-equality across menu/coord/query/excerpt/elementCount/attempt, (b) retry-attempt count preservation, (c) missing anchor throws with the key named in the message, (d) missing jitter index for a known anchor throws. **78 unit tests total** (was 72).

#### Item 3 — `tools/reflex_pool_check.py` + run against Session 6

Standalone tool. Reuses `pattern_n_eval.SampleStats` and `pick_best` so the picker contract stays single-source (same pattern `postcards_from_batch.py` uses). Categories are a top-of-file dict — extend by adding tokens to a category, not by rewriting the tool. Word-boundary case-insensitive regex per token; multi-word tokens (`really good`) match with flexible whitespace.

Captured output landed at `docs/test-results/session-5-batch-foundation-20260607-1614-reflex.txt`. Reconciliation against the [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) memory's ad-hoc Session 6 counts:

| Category | Memory (ad-hoc) | Tool | Verdict |
|---|---|---|---|
| sensory/scent | 11 mentions, 9/16 | 11 mentions, 9/16 | exact match |
| surprisingly | 14 mentions, 11/16 | 14 mentions, 11/16 | exact match |
| old/weathered | 57 mentions, 12/16 | 53 mentions, 12/16 | cells match; -4 (variants like `older`) |
| quiet/calm | 23 mentions, 9/16 | 18 mentions, 9/16 | cells match; -5 (`calmly`, `calmness`) |
| air/atmosphere | 12 mentions, 9/16 | 9 mentions, 9/16 | cells match; -3 (`atmospheric`) |
| metal/stone | 16 mentions, 10/16 | 13 mentions, 8/16 | 2 cells lower; cells lost contain only `stones` (plural) |

The pattern is consistent: the tool excludes morphological variants that naïve substring matching would include. Word-boundary is the more rigorous contract — won't false-positive on `gold`/`told`/`bold`. Per the handover's reconciliation rule, these numbers become the authoritative reference for cross-batch comparison going forward.

The Session 6 *narrative* — old/weathered is the dominant reflex (12/16), `surprisingly` is the dominant chippy tic (11/16), the constant prompt + sampler-only variance produces a constant lexical pool — survives the tokenisation switch intact.

#### Item 4 — Parameterise `BatchRunner.kt:235` batch_id prefix

Constructor arg `batchIdPrefix: String = "session-4-batch"`. Default preserves prior call-site behaviour; probes override. The Session 7 verification batch immediately used `"session-7-verify"`; Session 8 will use something like `"session-8-batch-probe-1-gemma-4-e2b"`. Output JSON now self-labels by session rather than carrying a stale hardcode.

#### Item 5 — Verification batch (the actual end-to-end proof)

Wired a parallel verify path through `HarnessActivity`:

- `androidApp/src/main/assets/session-5-fixture.json` bundles the retrofitted fixture in the APK (62 KB).
- `HarnessActivity.onCreate` loads it via `assets.open` and constructs a second `BatchRunner` configured for: 1 anchor (Central London), 1 jitter, 4 samples, `FixtureReplayFetcher` source, `batchIdPrefix = "session-7-verify"`.
- `HarnessScreen` got a third button — `Verify Replay (4, fixture)` — below the existing Generate / Batch row. Reuses the same `batchRunning`/`batchProgress` UI state so only one batch runs at a time.

Ran on the Pixel_8 emulator (CPU+XNNPACK, same backend as Session 6). 4 samples completed cleanly. Result file: `docs/test-results/session-7-verify-20260608-1321.json`.

**Byte-identical replay verified across every field that matters** — for all 4 samples:

| Field | Match vs Session 6 London/j0 |
|---|---|
| `menu_lines` (10 items) | ✓ |
| `jittered_coord` (51.50411…, -0.14560…) | ✓ |
| `overpass_query` | ✓ |
| `overpass_raw_excerpt` | ✓ |
| `overpass_element_count` (60) | ✓ |
| `overpass_attempts` (1) | ✓ |
| Zero Overpass log entries | ✓ |

The proof point: **4 samples with identical jittered coords across the run is impossible from live Overpass** — the jitter is randomly sampled inside the anchor's radius each call. Identical coords across 4 samples *and* matching Session 6's exactly = zero live network calls, regardless of what logcat says.

**Free second confirmation of the Session 6 length-loop finding.** Even at the small 4-sample run, raw stats show **1/4 catastrophic loop (25%)** — consistent with the Session 6 "length bump is a loop attractor at 150–300 words" finding. Pattern N still picks past it (0/1 winners loop). The foundation is doing the same work on replay as it did on live.

#### Item 6 — Dev log + Session 8 handover review

This file. One-line index update in `wend-devlog.md`. Quick adjustment to the Session 8 handover Item 2: the fixture is already bundled in assets and the asset-loading + `FixtureReplayFetcher` construction code is already in `HarnessActivity.kt`, so Session 8's wiring task collapses to "construct a *third* `BatchRunner` modelled on the verify one but with the full Session 6 matrix (4 × 4 × 1 × 3)".

---

#### What's locked vs what's still open

**Phase 2 infrastructure is locked.** Every probe from Session 8 onwards will:
1. Replay the Session 6 fixture's 16 cells (byte-identical menu + coord).
2. Use the same scorer / post-processor / picker (foundation code unchanged).
3. Tag its batch JSON with a session-prefixed batch_id.
4. Get reflex-pool measured by the same word-boundary tool.

Probe-vs-baseline differences come from the variable being changed (the model in Probe 1, the prompt in Probe 4, etc.), not from input noise.

**The one infrastructure caveat to flag for the writeup:** the scorer was *built against Gemma 3 1B's failure modes*. The char-substring detector is Gemma-1B-specific. If Gemma 4 E2B has different failure shapes (comma-spam, stuttering at sentence boundaries, ramping-length at bigger budgets), the scorer may report `0 loops` while real ones leak through. Same Session 4 lesson reapplied: eyeball the first 4–6 E2B samples by hand before trusting the scorer's headline.

**Not built this session:** `RecordingFetcher`. The Session 6 handover called for it; this session and Session 8 both run on retrofitted fixtures, so no consumer exists yet. Build it the next time the foundation re-baselines on live Overpass.

#### Process notes

- The reflex-pool reconciliation was a small but real moment. The handover predicted "if counts differ, likely tokenisation difference; reconcile by inspecting one sample by hand; the tool's counts are authoritative once they're explainable." That's exactly what happened — confirmation that the handover anticipated the right failure mode and prescribed the right fix.
- The Session 6 "naming bug" (hardcoded `session-4-batch-` prefix) was small but quietly load-bearing. Without Item 4 fixing it, Session 8's batch JSON would have read `session-4-batch-…` despite being a Phase 2 probe, and the captured reflex-output reference file would have carried the wrong session name. Trivial to fix; would have been a confusing annoyance forever if left.
- The "build infrastructure, then verify it" framing kept this session genuinely contained. ~3 hours of work; clear sign-off criteria; no overrun. Worth replicating for future infrastructure sessions — Session 5 (foundation code) → Session 6 (foundation baseline) → Session 7 (probe infra) → Session 8 (Probe 1) is the same rhythm.

#### Source pointers

- Retrofit script: `tools/build_fixture_from_batch.py`
- Fixture: `docs/test-results/session-5-batch-foundation-20260607-1614.fixture.json` (16 cells)
- Reflex-pool tool: `tools/reflex_pool_check.py`
- Reflex-pool reference output: `docs/test-results/session-5-batch-foundation-20260607-1614-reflex.txt`
- New code: `androidApp/src/main/kotlin/uk/co/zlurgg/harness/MenuFixture.kt`
- Modified code: `BatchRunner.kt` (`menuFetchSource` + `batchIdPrefix` args), `HarnessActivity.kt` (verify-batch wiring), `HarnessScreen.kt` (verify button)
- Bundled asset: `androidApp/src/main/assets/session-5-fixture.json`
- Verification batch: `docs/test-results/session-7-verify-20260608-1321.json`
- New tests: `MenuFixtureTest.kt`, `FixtureReplayFetcherTest.kt` (6 tests; total 78 across 7 suites)
