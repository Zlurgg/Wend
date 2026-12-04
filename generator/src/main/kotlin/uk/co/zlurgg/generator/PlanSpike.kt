package uk.co.zlurgg.generator

import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import uk.co.zlurgg.game.AgenticRecord
import uk.co.zlurgg.game.ModelRoute
import uk.co.zlurgg.game.PLANNER_STOPS_OPEN
import uk.co.zlurgg.game.PLANNER_STOPS_THREE
import uk.co.zlurgg.game.PLANNER_WHERE_ZOOM
import uk.co.zlurgg.game.PlannerRequest
import uk.co.zlurgg.game.agenticRecord
import uk.co.zlurgg.game.armRailsFor
import uk.co.zlurgg.game.plannerOpenUserPrompt
import uk.co.zlurgg.game.plannerUserPrompt
import uk.co.zlurgg.game.plannerWeatherText
import uk.co.zlurgg.game.plannerWhereText
import uk.co.zlurgg.game.HARNESS_FAULT
import uk.co.zlurgg.harness.OpenMeteoClient
import uk.co.zlurgg.harness.ReverseGeocoder

/**
 * S181 — **spike A, pass 1 only** (`agentic-day-probe` §1f, `session-181-kickoff`): the agentic arm's planner on a list of
 * points, with no writer. A throwaway instrument on a throwaway branch, kept beside `wend-gen` so the request is built by the
 * game's own code: `where()` from the game's two geocodes ([planTheDay]'s answer lookup at zoom 5 with the zoom-8 re-ask,
 * then the locality at [PLANNER_WHERE_ZOOM]), `weather()` from [OpenMeteoClient] in words, the date from the forecast's local time, and the
 * decoder from the `agentic-day` arm. The only thing it varies is the user line: three stops, or the open count.
 *
 * `wend-gen plan-spike --fm-writer <bin> --points <points.json> --out <plans.jsonl>`
 */

/** One point to plan at: a drawn anchor (its article's coordinate, as the game uses it) or a drawn land pin. */
internal data class SpikePoint(val label: String, val lat: Double, val lng: Double, val kind: String, val band: String?)

internal fun readPoints(text: String): List<SpikePoint> = Json.parseToJsonElement(text).jsonArray.map {
    val o = it.jsonObject
    SpikePoint(
        label = o["label"]!!.jsonPrimitive.content,
        lat = o["lat"]!!.jsonPrimitive.double,
        lng = o["lng"]!!.jsonPrimitive.double,
        kind = o["kind"]!!.jsonPrimitive.content,
        band = o["band"]?.jsonPrimitive?.contentOrNull,
    )
}

/** The two seeds S178's smoke test planned on, so this spike's plans sit beside its eight. */
internal val SPIKE_SEEDS = listOf(778422, 143342)

private const val COURTESY_MS = 1_100L

private val SpikeJson = Json { encodeDefaults = true }

internal fun planSpikeMain(args: List<String>): Int {
    val flags = args.chunked(2).associate { it[0] to it.getOrNull(1) }
    val bin = flags["--fm-writer"]?.let(::File)
    val points = flags["--points"]?.let(::File)
    val out = flags["--out"]?.let(::File)
    if (bin == null || points == null || out == null) {
        System.err.println("usage: wend-gen plan-spike --fm-writer <bin> --points <points.json> --out <plans.jsonl>")
        return 2
    }
    if (out.exists()) { System.err.println("plan-spike: refused — $out exists"); return 2 }
    if (System.getenv("TAVILY_API_KEY").isNullOrBlank()) {
        System.err.println("plan-spike: refused — TAVILY_API_KEY is not set (source ~/.zshrc)"); return 2
    }
    val list = readPoints(points.readText())
    val rails = armRailsFor(ModelRoute.APPLE, "agentic-day")!!
    val narrator = FmWriterNarrator(bin, rails)
    val geocoder = ReverseGeocoder()
    val meteo = OpenMeteoClient()
    var credits = 0
    return runBlocking<Int> {
        for (p in list) {
            // The game's answer lookup: zoom 5, re-asked at zoom 8 when it resolves nothing (lookupAnswerPoint, S96/S99).
            val coarse = geocoder.lookup(p.lat, p.lng, ReverseGeocoder.REGION_ZOOM)?.takeIf { it.isResolved }
                ?: run { delay(COURTESY_MS); geocoder.lookup(p.lat, p.lng, ReverseGeocoder.FALLBACK_ZOOM)?.takeIf { it.isResolved } }
            delay(COURTESY_MS)
            val locality = geocoder.lookup(p.lat, p.lng, PLANNER_WHERE_ZOOM)?.locality
            delay(COURTESY_MS)
            val live = meteo.fetch(p.lat, p.lng)
            val whereText = plannerWhereText(locality, coarse?.label)
            println("${p.label} [${p.kind}${p.band?.let { ", $it" }.orEmpty()}]: where -> $whereText · date ${live?.localDate}")
            for (seed in SPIKE_SEEDS) for (prompt in listOf("three", "open")) {
                val user = if (prompt == "three") plannerUserPrompt(p.lat, p.lng, live?.localDate)
                else plannerOpenUserPrompt(p.lat, p.lng, live?.localDate)
                val request = PlannerRequest(
                    lat = p.lat, lng = p.lng, localDate = live?.localDate, whereText = whereText,
                    weatherText = plannerWeatherText(live), user = user, seed = seed,
                    stops = if (prompt == "three") PLANNER_STOPS_THREE else PLANNER_STOPS_OPEN,
                )
                val record = agenticRecord(request, narrator.plan(request))
                credits += record.searchCredits
                val line = buildJsonObject {
                    put("label", p.label); put("kind", p.kind); put("band", p.band); put("lat", p.lat); put("lng", p.lng)
                    put("prompt", prompt); put("seed", seed)
                    put("geo_label", coarse?.label); put("geo_country_code", coarse?.countryCode); put("locality", locality)
                    put("record", SpikeJson.encodeToJsonElement(AgenticRecord.serializer(), record))
                }
                out.appendText(line.toString() + "\n")
                println(
                    "  $prompt/$seed: ${record.calls.size} call(s), ${record.searchCredits} cr, " +
                        (record.plan?.joinToString(" · ") { it.name } ?: "NO PLAN — ${record.error}"),
                )
                // A key or quota failure is a HARNESS FAULT: it ends the run, never reads as the model failing (§1b).
                if (record.error?.startsWith(HARNESS_FAULT) == true) {
                    System.err.println("plan-spike: stopped — ${record.error}"); return@runBlocking 1
                }
            }
        }
        println("credits: $credits")
        narrator.close()
        0
    }
}
