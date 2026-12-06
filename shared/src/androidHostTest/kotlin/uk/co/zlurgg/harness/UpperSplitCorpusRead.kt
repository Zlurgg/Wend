package uk.co.zlurgg.harness

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.File
import kotlin.test.Test

/**
 * S157 — **the upper-rung splitters over every unit the corpus served**, for the two feed defects the
 * record cannot show (the slice joins its sections with a space, so neither is visible after the fact):
 *
 *  - **window start** — `sliceWindow` opens a window at the first `[.!?]\s+` past `window × cap`
 *    (`RUNG_SENTENCE_BOUNDARY`), which never got S107's abbreviation rule. A window that opens after
 *    `St.` starts mid-sentence on *"Louis is…"*;
 *  - **F2, the weld** — when a window's first sentence overruns its section cap, [capAtSentence] falls
 *    back to the last word boundary and feeds a fragment the `" "` join then welds to the next section.
 *
 * The record keeps rung NAMES, not the article title, so titles come from [rungTitleCandidates]
 * without the IsPartOf walk or the search fallback, taking the first that clears the floor as
 * [UpperRungFetcher] does — a unit only reachable by the walk is reported missed, not guessed at.
 * **Articles are fetched TODAY**, so this measures today's text against the splitter, not the text a
 * recorded game saw. Each wikitext is cached under the output's directory, ~1 request a second, so a
 * second run (before/after a splitter change) reads disk and touches no network.
 *
 * Writes every (unit, section, window) slice and every whole-rung slice for each recorded town's seed,
 * for a diff across runs, and prints the two counts. Not an assertion: `-DwendUpperSplit=<out.json>`.
 */
class UpperSplitCorpusRead {

    private fun JsonPrimitive.contentOrNull(): String? = if (this.toString() == "null") null else content

    @Test
    fun `measure the upper-rung window start and weld over every served unit`() {
        val out = System.getProperty("wendUpperSplit")
        if (out.isNullOrBlank()) {
            println("UpperSplitCorpusRead skipped — pass -DwendUpperSplit=<out.json> to run it.")
            return
        }
        val cacheDir = File(File(out).parentFile, "upper-wikitext").apply { mkdirs() }
        val json = Json { ignoreUnknownKeys = true; isLenient = true }

        data class Unit(val tier: RungTier, val name: String, val country: String?)
        val units = linkedMapOf<Unit, MutableSet<String>>()
        File("../docs/test-results").walkTopDown()
            .filter { it.name.startsWith("game-") && it.extension == "json" }
            .forEach { f ->
                val rec = runCatching { json.parseToJsonElement(f.readText()) as? JsonObject }.getOrNull() ?: return@forEach
                val ladder = (rec["ladder"] as? JsonArray)?.mapNotNull { it as? JsonObject } ?: return@forEach
                val anchor = rec["anchor_label"]?.jsonPrimitive?.contentOrNull() ?: return@forEach
                val country = ladder.firstOrNull { it["kind"]?.jsonPrimitive?.contentOrNull() == "COUNTRY" }
                    ?.get("name")?.jsonPrimitive?.contentOrNull()
                for (rung in ladder) {
                    val tier = when (rung["kind"]?.jsonPrimitive?.contentOrNull()) {
                        "COUNTRY" -> RungTier.COUNTRY
                        "REGION" -> RungTier.REGION
                        else -> continue
                    }
                    if (rung["serves_clues"]?.jsonPrimitive?.booleanOrNull != true) continue
                    val name = rung["name"]?.jsonPrimitive?.contentOrNull() ?: continue
                    units.getOrPut(Unit(tier, name, country)) { mutableSetOf() } += anchor
                }
            }

        val client = WikivoyageClient()
        var fetched = 0
        suspend fun wikitext(title: String): String? {
            val file = File(cacheDir, title.replace(Regex("""[^\p{L}\p{N} ._-]"""), "_") + ".wiki")
            if (file.exists()) return file.readText().ifEmpty { null }
            delay(1_000)
            fetched++
            val text = runCatching { client.parseWikitext(title) }.getOrNull()
            file.writeText(text.orEmpty())
            return text
        }

        val caps = RUNG_SECTION_CAPS.toMap()
        var resolved = 0
        var windowsOpened = 0
        val badStarts = mutableListOf<String>()
        var windowSlices = 0
        val welds = mutableListOf<String>()
        val doc = buildJsonArray {
            runBlocking {
                for ((unit, anchors) in units) {
                    val candidates = rungTitleCandidates(unit.tier, unit.name, unit.country, emptyList(), null)
                    var hit: Pair<String, List<Pair<String, String>>>? = null
                    for (title in candidates) {
                        val sections = wikitext(title)?.let(::rungSections) ?: continue
                        if (sections.sumOf { it.second.length } >= MIN_RUNG_SOURCE_CHARS) { hit = title to sections; break }
                    }
                    if (hit == null) {
                        println("  missed ${unit.tier} '${unit.name}' (tried ${candidates.joinToString(", ")})")
                        continue
                    }
                    resolved++
                    val (title, sections) = hit
                    for ((heading, body) in sections) {
                        val cap = caps[heading] ?: RUNG_CONTEXT_CAP
                        val text = body.trim()
                        val available = minOf(((text.length + cap - 1) / cap).coerceAtLeast(1), 3)
                        // The sentence ends the S107 splitter recognises; a window start anywhere else is mid-sentence.
                        val ends = rungSentences(text).map { it.range.last }.toSet()
                        for (w in 0 until available) {
                            val slice = sliceWindow(text, cap, w)
                            windowSlices++
                            // F2: the cap fell back to a word boundary, i.e. the slice ends on no terminator.
                            if (slice.isNotEmpty() && slice.last() !in ".!?\"”')") {
                                welds += "${unit.name} · $heading+$w · …${slice.takeLast(70)}"
                            }
                            add(buildJsonObject {
                                put("unit", unit.name); put("title", title); put("section", heading); put("window", w)
                                put("slice", slice)
                            })
                            if (w == 0) continue
                            val target = w * cap
                            if (text.length - target < cap / 2) continue
                            val m = Regex("""[.!?]\s+""").find(text, target) ?: continue
                            windowsOpened++
                            if (m.range.first !in ends) {
                                badStarts += "${unit.name} · $heading+$w · …${text.substring(maxOf(0, m.range.first - 40), minOf(text.length, m.range.last + 40))}…"
                            }
                        }
                    }
                    val forbidden = listOfNotNull(unit.name, unit.country)
                    for (anchor in anchors.sorted()) {
                        val (prose, lead, window) = buildRungSlice(sections, forbidden, rotationSeedFor(anchor))
                        add(buildJsonObject {
                            put("unit", unit.name); put("title", title); put("anchor", anchor)
                            put("lead", "$lead+$window"); put("slice", prose)
                        })
                    }
                }
            }
        }
        client.close()
        File(out).writeText(doc.toString())
        println("UPPER SPLIT — ${units.size} units · $resolved resolved · $fetched fetched now · → $out")
        // Since S157 `sliceWindow` opens on [rungSentences]' ends, so this counts where the OLD bare regex
        // would have opened elsewhere — the cases the change moved, not a defect in the current code.
        println("  window starts past 0: $windowsOpened opened · ${badStarts.size} where the bare `[.!?]\\s+` disagrees with rungSentences")
        badStarts.forEach { println("    $it") }
        println("  section windows: $windowSlices · ${welds.size} end on no terminator (F2's word-boundary fallback)")
        welds.forEach { println("    $it") }
    }
}
