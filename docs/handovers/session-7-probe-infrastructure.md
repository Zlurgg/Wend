# Session 7 Handover — Probe Infrastructure (Phase 2 setup)

## What this session is

Stand up everything Phase 2 probes need; verify it works end-to-end against the Session 6 batch. **No new measurement runs in this session** — the actual first probe (Gemma 4 E2B) is Session 8.

The work splits cleanly: this is infrastructure (Kotlin/Python coding, test-driven, fast feedback loop), Session 8 is measurement (long-running batch + analysis). Mixing them in one session would risk burning 4–5 hours of E2B inference on infrastructure bugs we didn't catch.

By end of session: `tools/reflex_pool_check.py` has been run against the Session 6 batch and produced a verified reference reading (replacing the ad-hoc python that surfaced the original finding); `FixtureReplayFetcher` has been verified end-to-end with a small 1B re-run against the retrofitted Session 6 fixture; `BatchRunner` writes correctly-prefixed batch IDs.

## Read first (in order)

1. [`docs/test-results/session-5-batch-foundation-20260607-1614-results.md`](../test-results/session-5-batch-foundation-20260607-1614-results.md) — the baseline whose data feeds the verification step.
2. [`docs/dev-logs/sessions/session-6-foundation-baseline.md`](../dev-logs/sessions/session-6-foundation-baseline.md) — the findings the infrastructure exists to test against.
3. [`docs/handovers/session-6-foundation-baseline.md`](session-6-foundation-baseline.md) — the deferred items from Session 6 that land first this session.
4. [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) — the framing `reflex_pool_check.py` measures against.
5. [`project-feasibility-investigation`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-feasibility-investigation.md) — why Phase 2 needs this infrastructure.

## Pre-flight (~10 min)

- **Branch:** `prototype-llm`. Pull latest.
- **Build:** `./gradlew :androidApp:testDebugUnitTest` should report all foundation tests passing (Scorer, PostProcessor, Picker, MenuRetry, PickerLog — currently 72). If anything's red, fix before touching the indirection layer.
- **Device:** emulator is fine for this session — the verification batch (Step 5) is small (4 samples) and runs on Gemma 3 1B which we already have pushed.

## Six items in order

### Item 1 — Retrofit a menu fixture from the Session 6 baseline (~20 min Python)

Session 6 didn't implement `RecordingFetcher` before the run, so no fixture file was captured during the baseline batch. For Session 8's Probe 1 to use byte-identical menus, we retrofit one from the existing `session-5-batch-foundation-20260607-1614.json`.

The Session 6 baseline JSON contains everything `FixtureReplayFetcher` needs: `menu_lines`, `jittered_coord`, `overpass_query`, `overpass_attempts` — for every cell. What it does NOT contain (since `BatchSample` doesn't store them): full raw OSM elements, full `overpass_raw_body`. Neither is needed for replay — `FixtureReplayFetcher` returns a `MenuFetch.Success` whose downstream consumer (`BatchRunner.generateOne`) only reads `menu`, `coord`, `query`, `rawExcerpt`, `elementCount`, `attempt`.

Create `tools/build_fixture_from_batch.py`:

```python
#!/usr/bin/env python3
"""Retrofit a MenuFixture from a batch JSON (when RecordingFetcher wasn't wired)."""
import json, sys, pathlib
from datetime import datetime, timezone

batch = json.loads(pathlib.Path(sys.argv[1]).read_text())
cells = {}
for s in batch['samples']:
    key = (s['anchor_label'], s['jitter_index'])
    if key in cells: continue
    if not s.get('menu_lines'): continue
    cells[key] = {
        'anchor_label': s['anchor_label'],
        'jitter_index': s['jitter_index'],
        'jittered_coord': s['jittered_coord'],
        'overpass_query': s['overpass_query'],
        'overpass_raw_excerpt': s.get('overpass_raw_excerpt') or '',
        'overpass_element_count': s.get('overpass_element_count') or len(s['menu_lines']),
        'menu_lines': s['menu_lines'],
        'attempts_at_capture': s.get('overpass_attempts') or 1,
    }
print(json.dumps({
    'captured_at': datetime.now(timezone.utc).isoformat(),
    'source_batch_id': batch['batch_id'],
    'retrofit': True,
    'matrix': batch['matrix'],
    'cells': list(cells.values()),
}, indent=2))
```

Run: `tools/build_fixture_from_batch.py docs/test-results/session-5-batch-foundation-20260607-1614.json > docs/test-results/session-5-batch-foundation-20260607-1614.fixture.json`

Verify: `jq '.cells | length' <fixture>` should print `16` (4 anchors × 4 jitters).

### Item 2 — `MenuFetchSource` indirection + `FixtureReplayFetcher` (~45 min Kotlin + tests)

New file `androidApp/src/main/kotlin/uk/co/zlurgg/harness/MenuFixture.kt`:

```kotlin
@Serializable
data class MenuFixture(
    @SerialName("captured_at") val capturedAt: String,
    @SerialName("source_batch_id") val sourceBatchId: String,
    val retrofit: Boolean = false,
    val matrix: MatrixSpec,
    val cells: List<FixtureCell>,
) {
    fun byCell(): Map<Pair<String, Int>, FixtureCell> =
        cells.associateBy { it.anchorLabel to it.jitterIndex }
}

@Serializable
data class FixtureCell(
    @SerialName("anchor_label") val anchorLabel: String,
    @SerialName("jitter_index") val jitterIndex: Int,
    @SerialName("jittered_coord") val jitteredCoord: JitteredCoord,
    @SerialName("overpass_query") val overpassQuery: String,
    @SerialName("overpass_raw_excerpt") val overpassRawExcerpt: String,
    @SerialName("overpass_element_count") val overpassElementCount: Int,
    @SerialName("menu_lines") val menuLines: List<String>,
    @SerialName("attempts_at_capture") val attemptsAtCapture: Int,
)
```

New top-level in `MenuRetry.kt` (or a new `MenuFetchSource.kt`):

```kotlin
typealias MenuFetchSource = suspend (Anchor, Int) -> MenuFetch

class LiveOverpassFetcher(
    private val overpass: OverpassClient,
    private val delayBetween: suspend (Int) -> Unit = { },
) : MenuFetchSource {
    override suspend fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch =
        fetchMenuWithRetry(
            anchor = anchor,
            delayBetween = delayBetween,
            fetch = { lat, lng -> overpass.nearbyFeaturesDetailed(lat, lng) },
        )
}

class FixtureReplayFetcher(private val fixture: MenuFixture) : MenuFetchSource {
    private val byKey = fixture.byCell()
    override suspend fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch {
        val cell = byKey[anchor.label to jitterIdx]
            ?: error("no fixture entry for ${anchor.label} j$jitterIdx (have keys: ${byKey.keys})")
        return MenuFetch.Success(
            attempt = cell.attemptsAtCapture,
            coord = cell.jitteredCoord,
            query = cell.overpassQuery,
            rawExcerpt = cell.overpassRawExcerpt,
            elementCount = cell.overpassElementCount,
            menu = cell.menuLines,
        )
    }
}
```

Wire `BatchRunner` to take a `menuFetchSource: MenuFetchSource` constructor arg. Default = `LiveOverpassFetcher(overpass) { delay(OVERPASS_COOLDOWN_MS) }` to preserve current behaviour. Replace the inline `fetchMenuWithRetry` call inside the cell loop with `menuFetchSource(anchor, jitterIdx)`. Cooldown-before-cell logic stays in `BatchRunner` (it's about pacing across cells, not within retries).

**Unit tests** in `androidApp/src/test/kotlin/uk/co/zlurgg/harness/`:

1. `MenuFixtureTest` — load the Session 6 retrofitted fixture (copy under `src/test/resources/`), verify it parses, contains 16 cells, `byCell()` returns 16 unique keys.
2. `FixtureReplayFetcherTest` — happy path: replay returns `MenuFetch.Success` with matching `menu`/`coord`/`query`/`attempt` for a known cell.
3. `FixtureReplayFetcherTest` — missing key throws `IllegalStateException` (no silent fallthrough — would mask configuration drift).

**Do NOT implement `RecordingFetcher` this session.** No consumer until the next live-Overpass batch (probably Session 9+); building it now is dead code.

### Item 3 — `tools/reflex_pool_check.py` + run against Session 6 (~20 min Python)

Standalone tool that measures the reflex-pool finding consistently across batches. Reads a batch JSON, pulls the 16 Pattern-N-picked postcards (same picker as `pattern_n_eval.py`), emits per-category vocabulary coverage:

```
=== Reflex pool — session-X-batch-Y ===
(total words across 16 picks: NNNN)

  old/weathered         :  57 mentions across 12/16 postcards
  stone/metal           :  16 mentions across 10/16 postcards
  quiet/calm            :  23 mentions across  9/16 postcards
  ...
```

Keep the category dict at top of file so future probes can extend it. Initial categories (from Session 6 finding):

```python
POOL = {
    'sensory/scent': ['smells', 'scent', 'smelled', 'aroma'],
    'old/weathered': ['old', 'ancient', 'weathered', 'aged'],
    'quiet/calm': ['quiet', 'quietly', 'peaceful', 'serene', 'calm', 'stillness'],
    'grey/muted': ['grey', 'gray', 'muted', 'dim', 'pale', 'faded'],
    'cold/chill': ['cold', 'chill', 'chilly', 'crisp', 'cool'],
    'air/atmosphere': ['air', 'atmosphere', 'breath'],
    'heavy/hung': ['heavy', 'hung', 'hangs', 'thick'],
    'metal/stone': ['stone', 'metal', 'metallic', 'iron'],
    'surprisingly (chippy)': ['surprisingly'],
    'amazing/incredibly (chippy)': ['amazing', 'really good', 'incredibly'],
    'interesting (chippy)': ['interesting'],
}
```

Import the picker from `pattern_n_eval` (same source-of-truth pattern used by `postcards_from_batch.py`).

**Run it against Session 6 batch and capture the output.** The numbers should match what we counted ad-hoc earlier (12/16 old/weathered, 10/16 stone/metal, etc.). If they don't, the tool's tokenisation differs from the ad-hoc count and we need to reconcile before trusting it on E2B's batch in Session 8.

### Item 4 — Fix `BatchRunner.kt:235` hardcoded batch_id prefix (~10 min)

Currently hardcodes `"session-4-batch-${batchIdFmt.format(now)}"`. Parameterise via a constructor arg with a sensible default:

```kotlin
class BatchRunner(
    // ...existing args...
    private val batchIdPrefix: String = "session-4-batch",
) {
```

Pass `"session-7-verify"` from the Step-5 verification batch call site, and document that Session 8 will use `"session-8-batch-probe-1-gemma-4-e2b"` (or similar). Default kept compatible with prior call sites to avoid breakage.

### Item 5 — Verification batch (~30 min: ~10 min code + ~20 min for 4-sample run)

The whole point of Items 1-4 is byte-identical menu reproduction *that doesn't drift from what produced the Session 6 baseline*. This step verifies that end-to-end.

**Construct a tiny BatchRunner call:**
- Anchors: 1 (Central London — keeps it short)
- Jitters per anchor: 1 (just j0)
- Samples per cell: 4 (more than the original 3, to force re-using the fixture across more samples)
- Sampler: identical to Session 6 (`topK=64 topP=0.95 temp=0.8 seed=sampleIndex`)
- Model: Gemma 3 1B (already on device)
- `menuFetchSource = FixtureReplayFetcher(loadFixture("session-5-batch-foundation-20260607-1614.fixture.json"))`
- `batchIdPrefix = "session-7-verify"`

Run. Expected outcomes:

1. **Same menu items appear** as the Session 6 London-j0 cell. Verify by `jq` against both batch JSONs.
2. **Same jittered coord** appears as Session 6 London-j0.
3. **No Overpass calls** made (verify via logcat — no "Overpass" tag entries during the run).
4. **Picker winner per cell shape** matches Session 6's pick at London-j0 — clean prose mentioning the menu. With 4 samples vs 3 the specific picked sample index may differ, but the picker should never see a different menu.

If any of these fail: STOP. Fixture path is wrong, or the BatchRunner indirection has a bug, or the fixture format doesn't round-trip cleanly. Diagnose before declaring Session 7 done.

**Wall-clock** for the verification batch is trivial — 4 samples × ~30s emulator gen + ~30s cooldown = ~2.5 min.

### Item 6 — Dev log + Session 8 handover review (~30 min)

- `docs/dev-logs/sessions/session-7-probe-infrastructure.md`. Same voice as Sessions 5 + 6. Sections: what landed, the verification result (numbers that show the replay is byte-identical), the `reflex_pool_check` reference output, what's deferred to Session 8.
- One-line index entry in `docs/dev-logs/wend-devlog.md`.
- [`docs/handovers/session-8-probe-1-gemma-4-e2b.md`](session-8-probe-1-gemma-4-e2b.md) — already drafted alongside this handover. Review and adjust based on anything Step 5 surfaced.

## Verification — session is "done" when

- `tools/build_fixture_from_batch.py` exists and produced `docs/test-results/session-5-batch-foundation-20260607-1614.fixture.json` with 16 cells.
- `MenuFixture.kt` + `MenuFetchSource` + `LiveOverpassFetcher` + `FixtureReplayFetcher` landed; `BatchRunner` constructor takes `menuFetchSource` arg.
- All foundation tests still pass + 3 new replay tests pass.
- `BatchRunner` batch_id prefix is parameterised.
- `tools/reflex_pool_check.py` exists; run against Session 6 batch matches the ad-hoc counts (12/16 old/weathered etc.).
- Verification batch ran cleanly: same menu/coord as Session 6 London-j0, no Overpass calls during run.
- Session 7 dev log written.
- Session 8 handover reviewed/adjusted.

## What NOT to do this session

- **Don't push Gemma 4 E2B.** That's Session 8's job. Pushing it now creates pressure to run the probe in this session — defeats the split.
- **Don't implement `RecordingFetcher`.** No consumer until next live-Overpass batch.
- **Don't change the scorer, post-processor, picker, prompts, length band, sampler.** Foundation is locked. Any change here ripples into Session 8's measurement.
- **Don't run a full 48-sample 1B batch as "extra verification."** The 4-sample one is sufficient. We have the Session 6 baseline as the reference; we don't need a second one.

## If something blocks

- **`build_fixture_from_batch.py` can't produce a usable fixture** (e.g. the Session 6 JSON is missing fields). Means the assumption "BatchSample has what replay needs" is wrong; either extend the schema and re-run a small baseline, or accept that we need `RecordingFetcher` after all. Decision is a single 10-minute thread to chase, not a session-blocker.
- **`FixtureReplayFetcher` tests pass but verification batch shows different menus.** Means `BatchRunner` is calling Overpass somewhere we didn't notice (e.g. for the cooldown counter logic). Grep for residual `overpass.nearbyFeaturesDetailed` calls outside the `menuFetchSource` indirection.
- **`reflex_pool_check.py` counts differ from the ad-hoc Python.** Likely tokenisation difference — text-search vs word-boundary regex. Reconcile by inspecting one sample text by hand; the tool's counts are authoritative once they're explainable.

## After Session 7

Phase 2 infrastructure is ready. Session 8 runs Probe 1 (Gemma 4 E2B) against the verified pipeline; comparison is byte-identical-menu-deterministic.
