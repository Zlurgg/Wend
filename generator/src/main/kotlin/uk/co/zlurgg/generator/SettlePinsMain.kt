package uk.co.zlurgg.generator

import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.harness.OsmElement
import uk.co.zlurgg.harness.SETTLE_REACH_KM
import uk.co.zlurgg.harness.countryOf
import uk.co.zlurgg.harness.nearestSettlement
import uk.co.zlurgg.harness.openAnchor
import uk.co.zlurgg.harness.openDataOverpassClient
import uk.co.zlurgg.harness.settlementQuery

/**
 * S187 — **the coverage half's answers, fixed before any arm runs** (`agentic-open` decision 1). Each land pin
 * `draw_land_pins.py` drew becomes the nearest named OSM settlement within [SETTLE_REACH_KM], or a counted rejection.
 * One Overpass query per pin, serial, a courtesy pause between (decision 5). Taken in the draw's order, to `--take`:
 * drawn, never picked.
 *
 * `wend-gen settle-pins --pins <points.json> --out <ab-anchors.json> [--take <n>]` writes the anchors, and
 * `<out>.settle.json` beside them with every pin's outcome and the reach.
 */
internal data class SettleOutcome(
    val pin: String?,
    val lat: Double,
    val lng: Double,
    val settlement: String? = null,
    val place: String? = null,
    val km: Double? = null,
    val country: String? = null,
    val wikidata: String? = null,
    val rejected: String? = null,
)

/** One pin's outcome from its query's elements (pure, so the tests pin it). */
internal fun settle(pinLabel: String?, lat: Double, lng: Double, elements: List<OsmElement>): Pair<Anchor?, SettleOutcome> {
    val country = countryOf(elements)
    val s = nearestSettlement(elements, lat, lng)
        ?: return null to SettleOutcome(pinLabel, lat, lng, country = country, rejected = "no named settlement within ${SETTLE_REACH_KM.toInt()} km")
    return openAnchor(s, lat, lng, pinLabel, country) to
        SettleOutcome(pinLabel, lat, lng, s.name, s.place, (s.km * 10).toLong() / 10.0, country, s.wikidata)
}

private const val SETTLE_COURTESY_MS = 2_000L

internal fun settlePinsMain(args: List<String>): Int {
    val flags = args.chunked(2).associate { it[0] to it.getOrNull(1) }
    val pins = flags["--pins"]?.let(::File)
    val out = flags["--out"]?.let(::File)
    val take = flags["--take"]?.toIntOrNull()
    if (pins == null || out == null || !pins.isFile || args.size % 2 != 0) {
        System.err.println("usage: wend-gen settle-pins --pins <points.json> --out <ab-anchors.json> [--take <n>]")
        return 2
    }
    if (out.exists()) { System.err.println("settle-pins: refused — $out exists"); return 2 }
    val points = Json.parseToJsonElement(pins.readText()).jsonArray.map { it.jsonObject }
    val overpass = openDataOverpassClient()
    val anchors = mutableListOf<Anchor>()
    val outcomes = mutableListOf<SettleOutcome>()
    var fault = false
    runBlocking {
        for ((k, p) in points.withIndex()) {
            if (take != null && anchors.size >= take) break
            val label = p["label"]?.jsonPrimitive?.contentOrNull
            val lat = p["lat"]!!.jsonPrimitive.doubleOrNull!!
            val lng = p["lng"]!!.jsonPrimitive.doubleOrNull!!
            if (k > 0) delay(SETTLE_COURTESY_MS)
            val elements = runCatching { overpass.query(settlementQuery(lat, lng)).elements }.getOrElse {
                System.err.println("settle-pins: HARNESS FAULT at $label — ${it.message}; nothing written")
                fault = true
                return@runBlocking
            }
            val (anchor, settled) = settle(label, lat, lng, elements)
            // S187 review — the batch keys its frozen data by label: a second pin on a settlement already taken is rejected, counted.
            val outcome = if (anchor != null && anchors.any { it.label == anchor.label }) settled.copy(rejected = "duplicate settlement ${anchor.label}") else settled
            outcomes += outcome
            if (outcome.rejected == null) anchor?.let { anchors += it }
            println("${label ?: "$lat,$lng"} → ${outcome.settlement?.let { "$it (${outcome.place}, ${outcome.km} km, ${outcome.country})" } ?: "REJECTED: ${outcome.rejected}"}")
        }
    }
    overpass.close()
    if (fault) return 1
    out.writeText(BatchJson.encodeToString(ListSerializer(Anchor.serializer()), anchors))
    File(out.path.removeSuffix(".json") + ".settle.json").writeText(
        Json { prettyPrint = true }.encodeToString(
            JsonObject.serializer(),
            buildJsonObject {
                put("reach_km", SETTLE_REACH_KM); put("pins", pins.path); take?.let { put("take", it) }
                put("outcomes", buildJsonArray {
                    outcomes.forEach { o ->
                        add(buildJsonObject {
                            put("pin", o.pin); put("lat", o.lat); put("lng", o.lng); put("settlement", o.settlement); put("place", o.place)
                            put("km", o.km); put("country", o.country); put("wikidata", o.wikidata); put("rejected", o.rejected)
                        })
                    }
                })
            },
        ),
    )
    println("settled ${anchors.size} of ${outcomes.size} pins read (${outcomes.count { it.rejected != null }} rejected); reach ${SETTLE_REACH_KM} km")
    return 0
}
