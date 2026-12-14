package uk.co.zlurgg.generator

import java.io.File
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import uk.co.zlurgg.game.InMemoryWikitextCache
import uk.co.zlurgg.game.agentic.withinOpenRadius
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.harness.CuratedAnchorPicker
import uk.co.zlurgg.harness.MenuFetch
import uk.co.zlurgg.harness.MultiCountryAnchors
import uk.co.zlurgg.harness.NearPinFetcher
import uk.co.zlurgg.harness.OPEN_RADIUS_KM
import uk.co.zlurgg.harness.RandomWikivoyageAnchorPicker
import uk.co.zlurgg.harness.WikivoyageClient
import uk.co.zlurgg.harness.WikivoyagePrimaryFetcher
import uk.co.zlurgg.harness.geotaggedShare
import uk.co.zlurgg.harness.pinCentresFor

/**
 * S188 — **pin variety's two harness steps** (`docs/plans/pin-variety.md`).
 *
 * `wend-gen vary-pins --n <anchors> --k <centres> --seed <int> --out <ab-anchors.json>` draws fresh anchors from main's
 * random pool (the game's own picker) and writes [k] rows per anchor, each with a search centre drawn from the article's
 * geotagged listings ([pinCentresFor]); the list every arm then replays, so the arms pair by centre.
 *
 * `wend-gen pin-probe --anchors <varied.json> --out <probe.json>` is **step 0, no model**: what each arm would be FED on
 * each row, fetched (main's menu fixed and centre-ordered, near-pins at the answer and at the centre, the open arm's 5 km
 * sights at both), and the overlap across an anchor's centres. Serial, with a courtesy pause between fetches.
 */
private val PrettyJson = Json { prettyPrint = true }
private const val PROBE_COURTESY_MS = 1_000L

/** |a ∩ b| / |a ∪ b| over names, case-folded; two empty sets are identical (1.0). */
internal fun jaccard(a: Collection<String>, b: Collection<String>): Double {
    val x = a.map { it.lowercase() }.toSet()
    val y = b.map { it.lowercase() }.toSet()
    val union = (x + y).size
    return if (union == 0) 1.0 else (x intersect y).size.toDouble() / union
}

/** The mean pairwise [jaccard] across one anchor's rows; null under two rows. */
internal fun meanPairwise(rows: List<List<String>>): Double? {
    if (rows.size < 2) return null
    val pairs = rows.indices.flatMap { i -> (i + 1 until rows.size).map { j -> jaccard(rows[i], rows[j]) } }
    return pairs.average()
}

internal fun varyPinsMain(args: List<String>): Int {
    val flags = args.chunked(2).associate { it[0] to it.getOrNull(1) }
    val n = flags["--n"]?.toIntOrNull()
    val k = flags["--k"]?.toIntOrNull()
    val seed = flags["--seed"]?.toIntOrNull()
    val out = flags["--out"]?.let(::File)
    if (n == null || k == null || seed == null || out == null || n <= 0 || k <= 0 || args.size % 2 != 0) {
        System.err.println("usage: wend-gen vary-pins --n <anchors> --k <centres> --seed <int> --out <ab-anchors.json>")
        return 2
    }
    if (out.exists()) { System.err.println("vary-pins: refused — $out exists"); return 2 }
    val client = WikivoyageClient()
    val articles = InMemoryWikitextCache()
    val picker = RandomWikivoyageAnchorPicker(client, InMemoryWikitextCache(), articles, CuratedAnchorPicker(MultiCountryAnchors.corpus))
    val rows = mutableListOf<Anchor>()
    var fault: String? = null
    runBlocking {
        val drawn = mutableListOf<Anchor>()
        var attempts = 0
        while (drawn.size < n && attempts < n * 4) {
            attempts++
            val a = picker.pick(drawn.lastOrNull()?.label)
            // The game's capture rule: a curated fallback is not a draw (`notDrawn`), and one anchor once.
            if (a.resolvedTitle == null) { fault = "the draw fell back to the curated list"; return@runBlocking }
            if (drawn.any { it.label == a.label }) continue
            drawn += a
        }
        if (drawn.size < n) { fault = "drew ${drawn.size} of $n in $attempts attempts"; return@runBlocking }
        for (a in drawn) {
            val text = articles.getOrFetch(a.resolvedTitle!!) { client.parseWikitext(a.resolvedTitle!!) }
                ?: run { fault = "no wikitext for ${a.label}"; return@runBlocking }
            // Per anchor, from the batch seed: a re-run of the same draw draws the same centres.
            val centred = pinCentresFor(a, text, k, Random(seed xor a.label.hashCode()))
            rows += centred
            val (geo, all) = geotaggedShare(text)
            println(
                "${a.label} — $geo of $all listings geotagged: " +
                    centred.joinToString(" · ") { r -> r.centre!!.let { "#${it.k} ${it.listing}${if (it.fallback) "" else " (${it.kmFromAnswer} km)"}" } },
            )
        }
    }
    fault?.let { System.err.println("vary-pins: HARNESS FAULT — $it; nothing written"); return 1 }
    out.parentFile?.mkdirs()
    out.writeText(BatchJson.encodeToString(ListSerializer(Anchor.serializer()), rows))
    val fallbacks = rows.filter { it.centre!!.fallback }.map { it.label }.distinct()
    println("wrote ${rows.size} rows ($n anchors × $k centres, seed $seed) to $out; fallback (fixed pin) on ${fallbacks.size}: $fallbacks")
    return 0
}

internal fun pinProbeMain(args: List<String>): Int {
    val flags = args.chunked(2).associate { it[0] to it.getOrNull(1) }
    val list = flags["--anchors"]?.let(::File)
    val out = flags["--out"]?.let(::File)
    if (list == null || out == null || !list.isFile || args.size % 2 != 0) {
        System.err.println("usage: wend-gen pin-probe --anchors <varied ab-anchors.json> --out <probe.json>")
        return 2
    }
    if (out.exists()) { System.err.println("pin-probe: refused — $out exists"); return 2 }
    val rows = BatchJson.decodeFromString(ListSerializer(Anchor.serializer()), list.readText())
    require(rows.all { it.centre != null }) { "pin-probe reads a vary-pins list: every row has a centre" }
    val client = WikivoyageClient()
    val articles = InMemoryWikitextCache()
    // Menus only: no weather, no near-pins inside the menu fetch (the probe fetches those itself).
    fun fetcher(fromCentre: Boolean) = WikivoyagePrimaryFetcher(client, articles, liveFacts = null, nearPin = null, orderFromCentre = fromCentre)
    val fixedMenu = fetcher(false)
    val centredMenu = fetcher(true)
    val mainPins = NearPinFetcher()
    val openPins = NearPinFetcher(radiusKm = OPEN_RADIUS_KM.toInt())

    val faults = mutableListOf<String>()
    val report = buildJsonArray {
        runBlocking {
            for ((label, group) in rows.groupBy { it.label }) {
                val answer = group.first()
                suspend fun menu(f: WikivoyagePrimaryFetcher, a: Anchor) =
                    (f.invoke(a, 0) as? MenuFetch.Success)?.menu?.map { it.name } ?: emptyList()
                // S188 review — a dropped category is not an empty one: counted per fetch, and a failed fetch is recorded, not fatal.
                suspend fun pins(f: NearPinFetcher, lat: Double, lng: Double, within: Boolean): List<String> {
                    delay(PROBE_COURTESY_MS)
                    var dropped = emptyList<String>()
                    val got = runCatching { f.fetch(label, lat, lng) { dropped = it } }.getOrElse {
                        faults += "$label @ $lat,$lng: ${it.message}"; return emptyList()
                    }
                    if (dropped.isNotEmpty()) faults += "$label @ $lat,$lng: dropped ${dropped.size} categories $dropped"
                    return (if (within) withinOpenRadius(got, lat, lng) else got).map { it.label }
                }
                val menuFixed = menu(fixedMenu, answer)
                val pinsAnswer = pins(mainPins, answer.lat, answer.lng, within = false)
                val sightsAnswer = pins(openPins, answer.lat, answer.lng, within = true)
                val perRow = group.map { r ->
                    val c = r.centre!!
                    val from = c.searchFrom
                    Triple(
                        menu(centredMenu, r),
                        if (from == null) pinsAnswer else pins(mainPins, from.lat, from.lng, within = false),
                        if (from == null) sightsAnswer else pins(openPins, from.lat, from.lng, within = true),
                    )
                }
                val menus = perRow.map { it.first }
                val row = buildJsonObject {
                    put("anchor", label)
                    put("fallback", group.first().centre!!.fallback)
                    put("menu_fixed_size", menuFixed.size)
                    meanPairwise(menus)?.let { put("menu_overlap_moved", it) }
                    meanPairwise(menus.map { it.take(3) })?.let { put("menu_top3_overlap_moved", it) }
                    put("menu_vs_fixed", menus.map { jaccard(it, menuFixed) }.average())
                    put("menu_top3_vs_fixed", menus.map { jaccard(it.take(3), menuFixed.take(3)) }.average())
                    meanPairwise(perRow.map { it.second })?.let { put("near_pins_overlap_moved", it) }
                    put("near_pins_vs_answer", perRow.map { jaccard(it.second, pinsAnswer) }.average())
                    // `-position` takes two sights with a food place and three without (OpenDay.kt): both reported.
                    meanPairwise(perRow.map { it.third.take(2) })?.let { put("open_top2_overlap_moved", it) }
                    meanPairwise(perRow.map { it.third.take(3) })?.let { put("open_top3_overlap_moved", it) }
                    put("open_sights_at_answer", sightsAnswer.size)
                    put("rows", buildJsonArray {
                        group.zip(perRow).forEach { (r, got) ->
                            add(buildJsonObject {
                                put("k", r.centre!!.k); put("centre", r.centre!!.listing); put("km_from_answer", r.centre!!.kmFromAnswer)
                                put("menu", buildJsonArray { got.first.forEach { add(it) } })
                                put("near_pins", buildJsonArray { got.second.forEach { add(it) } })
                                put("open_sights", buildJsonArray { got.third.forEach { add(it) } })
                            })
                        }
                    })
                    put("menu_fixed", buildJsonArray { menuFixed.forEach { add(it) } })
                    put("near_pins_at_answer", buildJsonArray { pinsAnswer.forEach { add(it) } })
                    put("open_sights_answer", buildJsonArray { sightsAnswer.forEach { add(it) } })
                }
                add(row)
                println(
                    "$label: menu overlap moved ${fmt(row, "menu_overlap_moved")} (top3 ${fmt(row, "menu_top3_overlap_moved")}), " +
                        "near-pins ${fmt(row, "near_pins_overlap_moved")}, open top2 ${fmt(row, "open_top2_overlap_moved")}; " +
                        "open sights ${sightsAnswer.size} at answer, ${perRow.map { it.third.size }} at centres",
                )
            }
        }
    }
    mainPins.close(); openPins.close()
    out.parentFile?.mkdirs()
    out.writeText(
        PrettyJson.encodeToString(
            JsonObject.serializer(),
            buildJsonObject {
                put("anchors", list.path)
                // What the probe is NOT: near-pins are the raw ranked list (the game also dedupes them against the menu and
                // holds the head back for the clues), so their overlap is an upper bound on what the opener is fed.
                put("near_pins_are_raw", true)
                put("faults", buildJsonArray { faults.forEach { add(it) } })
                put("probe", report)
            },
        ),
    )
    faults.forEach { println("FAULT: $it") }
    println("wrote $out (${report.size} anchors, ${faults.size} fault(s)). Fixed arms feed one list per anchor: overlap 1.0 by construction.")
    return 0
}

private fun fmt(o: JsonObject, key: String): String =
    o[key]?.toString()?.toDoubleOrNull()?.let { "%.2f".format(it) } ?: "—"
