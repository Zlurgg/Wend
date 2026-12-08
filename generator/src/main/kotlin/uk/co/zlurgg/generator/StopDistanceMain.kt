package uk.co.zlurgg.generator

import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import uk.co.zlurgg.game.AgenticRecord
import uk.co.zlurgg.game.haversineKm
import uk.co.zlurgg.harness.ReverseGeocoder

/**
 * S183 — **is the planned day physically plausible?** (user, S183: *"do we have any way of checking if the day it proposes is
 * viable in reality"*). A row, never a gate: the game's call is *recognisable beats a realistic route* (S171), and only a
 * wrong-town beat vetoes. Each planned stop is looked up with Nominatim's search (*"{stop}, {where}"*, one result, at the
 * game's courtesy delay; on a miss, the stop's name alone inside ±0.5° of the pin, so a stop over a town line, *Harvard Museum
 * of Natural History* in Cambridge for a Boston pin, still resolves, and nothing far can come back from that second try), then
 * measured. **A hit counts only when its own name matches the stop's** (one folded name inside the other, whole words):
 * Nominatim matches loosely, and the look's invented *Port Angeles Cafe* came back as *Angeles Taproom*, the generic *Cologne
 * Brewery* as a brewery 8 km out. A mismatch is kept for the reader, out of the distances, and counted. Then measured: **km from the pin** pass 1 was given, and **each leg** between consecutive stops.
 *
 * `wend-gen stop-distance <batch dir>...` writes `stop-distances.json` beside each batch's records and prints a table.
 *
 * **Wrong about:** a stop Nominatim cannot find is *unresolved*, not invented (OSM misses many businesses). A same-name hit
 * elsewhere is possible; the where-text in the query is what keeps it local. It checks the PLAN, not the opener: a beat the
 * writer adds (the look's ferry to Victoria) is not a stop. Opening hours and transit are not here (`planner-feasibility` §3).
 */
internal data class StopPlace(
    val stop: String,
    val query: String,
    val resolvedName: String? = null,
    /** False when Nominatim answered with a differently-named place: kept, never measured. */
    val matched: Boolean = false,
    val lat: Double? = null,
    val lng: Double? = null,
    val kmFromPin: Double? = null,
    /** From the previous RESOLVED stop; null for the first, or when this one is unresolved. */
    val legKm: Double? = null,
)

internal data class DayDistances(
    val anchor: String,
    val pinLat: Double,
    val pinLng: Double,
    val whereText: String?,
    val stops: List<StopPlace>,
    val unresolved: Int,
    val mismatched: Int,
    val maxKmFromPin: Double?,
    val totalLegKm: Double?,
)

/** A resolved point for one stop, or null. */
internal data class Point(val name: String, val lat: Double, val lng: Double)

/** S183 — the pure half: the distances from the pin's and the stops' points (tested without the network). */
internal fun dayDistances(
    anchor: String, pinLat: Double, pinLng: Double, whereText: String?,
    stops: List<Pair<String, String>>, points: List<Point?>,
): DayDistances {
    var previous: Point? = null
    val places = stops.mapIndexed { k, (stop, query) ->
        val hit = points[k]
        val matched = hit != null && namesMatch(stop, hit.name.substringBefore(","))
        val p = hit?.takeIf { matched }
        val leg = if (p != null && previous != null) haversineKm(previous!!.lat, previous!!.lng, p.lat, p.lng) else null
        if (p != null) previous = p
        StopPlace(stop, query, hit?.name, matched, p?.lat, p?.lng, p?.let { haversineKm(pinLat, pinLng, it.lat, it.lng) }, leg)
    }
    val legs = places.mapNotNull { it.legKm }
    return DayDistances(
        anchor, pinLat, pinLng, whereText, places,
        unresolved = places.count { it.resolvedName == null },
        mismatched = places.count { it.resolvedName != null && !it.matched },
        maxKmFromPin = places.mapNotNull { it.kmFromPin }.maxOrNull(),
        totalLegKm = if (legs.isEmpty()) null else legs.sum(),
    )
}

private fun fold(s: String) = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
    .replace(Regex("\\p{M}"), "").lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()

/** S183 — one name inside the other as whole words, folding case, diacritics and punctuation. */
internal fun namesMatch(stop: String, hitName: String): Boolean {
    val a = " ${fold(stop)} "; val b = " ${fold(hitName)} "
    return a.isNotBlank() && b.isNotBlank() && (a.contains(b) || b.contains(a))
}

/** The search query: the stop, then the where-text pass 1 was told (*"Cologne Cathedral, Cologne, North Rhine-Westphalia, Germany"*). */
internal fun stopQuery(stop: String, whereText: String?): String = listOfNotNull(stop, whereText?.takeIf { it.isNotBlank() }).joinToString(", ")

private const val COURTESY_MS = 1_100L
private val Lenient = Json { ignoreUnknownKeys = true }
private val Pretty = Json { prettyPrint = true }

/** The sidecar file's shape, snake_case as every record field is. */
internal fun distancesJson(days: List<DayDistances>): JsonArray = buildJsonArray {
    days.forEach { d ->
        add(buildJsonObject {
            put("anchor", d.anchor); put("pin_lat", d.pinLat); put("pin_lng", d.pinLng); put("where_text", d.whereText)
            put("unresolved", d.unresolved); put("mismatched", d.mismatched); put("max_km_from_pin", d.maxKmFromPin); put("total_leg_km", d.totalLegKm)
            put("stops", buildJsonArray {
                d.stops.forEach { st ->
                    add(buildJsonObject {
                        put("stop", st.stop); put("query", st.query); put("resolved_name", st.resolvedName); put("matched", st.matched)
                        put("lat", st.lat); put("lng", st.lng); put("km_from_pin", st.kmFromPin); put("leg_km", st.legKm)
                    })
                }
            })
        })
    }
}

internal fun stopDistanceMain(args: List<String>): Int {
    val dirs = args.map(::File)
    if (dirs.isEmpty() || dirs.any { !it.isDirectory }) { System.err.println("usage: wend-gen stop-distance <batch dir>..."); return 2 }
    val client = ReverseGeocoder()
    return runBlocking {
        for (dir in dirs) {
            val days = mutableListOf<DayDistances>()
            for (f in dir.listFiles { it -> it.name.startsWith("game-") && it.extension == "json" }.orEmpty().sortedBy { it.name }) {
                val rec = Lenient.parseToJsonElement(f.readText()).jsonObject
                val cell = rec["opener_cell"] as? JsonObject ?: continue
                val agentic = cell["agentic"] as? JsonObject ?: continue
                val a = Lenient.decodeFromJsonElement(AgenticRecord.serializer(), agentic)
                val plan = a.plan ?: continue
                val stops = plan.map { it.name to stopQuery(it.name, a.request.whereText) }
                val points = stops.map { (name, q) ->
                    delay(COURTESY_MS)
                    search(client, q) ?: run { delay(COURTESY_MS); search(client, name, a.request.lat to a.request.lng) }
                }
                val day = dayDistances(rec["anchor_label"]!!.jsonPrimitive.content, a.request.lat, a.request.lng, a.request.whereText, stops, points)
                days += day
                println("${day.anchor} (pin ${a.request.lat}, ${a.request.lng}):")
                day.stops.forEach { s ->
                    println("  ${s.stop}: " + (s.kmFromPin?.let { "%.1f km from pin".format(it) } ?: if (s.resolvedName != null) "MISMATCH" else "UNRESOLVED") +
                        (s.legKm?.let { " · leg %.1f km".format(it) } ?: "") + (s.resolvedName?.let { " — ${it.take(70)}" } ?: ""))
                }
            }
            File(dir, "stop-distances.json").writeText(Pretty.encodeToString(JsonArray.serializer(), distancesJson(days)))
            println("wrote ${File(dir, "stop-distances.json")}")
        }
        client.close()
        0
    }
}

/** Nominatim's search via the game's client. A failed request is retried once after the courtesy delay, then null and said so. */
private suspend fun search(client: ReverseGeocoder, q: String, near: Pair<Double, Double>? = null): Point? {
    repeat(2) { attempt ->
        try {
            return client.search(q, near)?.let { Point(it.name, it.lat, it.lng) }
        } catch (e: Exception) {
            System.err.println("  search failed ($q): ${e.message}")
            if (attempt == 0) delay(COURTESY_MS)
        }
    }
    return null
}
