package uk.co.zlurgg.harness

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * A captured set of Overpass-derived menus, keyed by (anchor label, jitter index).
 * Consumed by [FixtureReplayFetcher] so Phase 2 probes (model swap, hosted breakpoint,
 * etc.) hold the menu + jittered coord constant across batches — the only variable is
 * what the probe is actually measuring.
 *
 * Produced by `tools/build_fixture_from_batch.py` from an existing batch JSON, or
 * (in future sessions) by a `RecordingFetcher` capturing during a live run.
 */
@Serializable
data class MenuFixture(
    @SerialName("captured_at") val capturedAt: String,
    @SerialName("source_batch_id") val sourceBatchId: String,
    val retrofit: Boolean = false,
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

private val FixtureJson: Json = Json { ignoreUnknownKeys = true }

fun parseMenuFixture(json: String): MenuFixture = FixtureJson.decodeFromString(json)

/**
 * Where the runners get a menu for each (anchor, jitterIdx) cell. The indirection
 * lets the same harness run against either live Overpass or a recorded fixture, without
 * the cell-loop knowing which.
 *
 * Implementations: [LiveOverpassFetcher] (production), [FixtureReplayFetcher] (probes).
 */
interface MenuFetchSource {
    suspend operator fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch
}

/**
 * Current production behaviour: jitter the anchor, query Overpass, retry on thin menus
 * up to [DEFAULT_MAX_MENU_ATTEMPTS] times. [delayBetween] is invoked before attempts
 * 2..N (typically the 30s Overpass cooldown).
 */
class LiveOverpassFetcher(
    private val overpass: OverpassClient,
    private val delayBetween: suspend (attempt: Int) -> Unit = { },
) : MenuFetchSource {
    override suspend fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch =
        fetchMenuWithRetry(
            anchor = anchor,
            delayBetween = delayBetween,
            fetch = { lat, lng -> overpass.nearbyFeaturesDetailed(lat, lng) },
        )
}

/**
 * Returns the [MenuFetch.Success] captured for a given cell. Throws if the fixture has
 * no entry for `(anchor.label, jitterIdx)` — a silent fallthrough here would mask a
 * configuration drift (probe matrix not matching the fixture), and a hard failure
 * surfaces it at the first cell, not at the picker.
 */
class FixtureReplayFetcher(private val fixture: MenuFixture) : MenuFetchSource {
    private val byKey: Map<Pair<String, Int>, FixtureCell> = fixture.byCell()

    override suspend fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch {
        val cell = byKey[anchor.label to jitterIdx]
            ?: error("no fixture entry for '${anchor.label}' j$jitterIdx (have ${byKey.size} cells: ${byKey.keys})")
        return MenuFetch.Success(
            attempt = cell.attemptsAtCapture,
            coord = cell.jitteredCoord,
            query = cell.overpassQuery,
            rawExcerpt = cell.overpassRawExcerpt,
            elementCount = cell.overpassElementCount,
            // S81 — a captured fixture holds pre-rendered lines, so replay can only offer name-only
            // listings. Same dead-path shim as `fetchMenuWithRetry`: the fixtures were the Overpass
            // harness's, and nothing on the game path replays them.
            menu = cell.menuLines.map { Listing(it, WikiSection.SEE, "") },
        )
    }
}
