package uk.co.zlurgg.harness

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/**
 * S160 — **how often a country's COUNTRY-rung feed repeats across games**, input side only.
 *
 * Every section is fed every game (the caps total more than the budget), so a short section with one
 * window — Hungary's two-sentence Climate — reaches every feed whatever leads. This replays the REAL
 * [rungSections] + [buildRungSlice] over cached country wikitext for seeds 0 until [SEEDS], and two
 * candidate compositions beside it:
 *
 *  - **A** — [buildRungSlice] as shipped.
 *  - **B** — the leader plus ONE other rotated section, plus Understand; **B1** the leader plus Understand.
 *  - **C** — B over a wider pool: Eat/Climate/Talk plus Respect/Drink/Buy/Do.
 *
 * B and C are composed here by [compose], which must reproduce A byte-for-byte when handed every
 * section — asserted per seed, so the alternatives differ from A only in WHICH sections go in.
 *
 * Gated: `WEND_FEED_PROBE_DIR=<dir>` holding `countries.json` and `wikitext/<name>.wikitext`; writes
 * `feeds.json` there. Without it this prints "skipped". Says nothing about what the model picks.
 */
class CountryFeedRepeatRead {

    @Test
    fun `country feed repetition across seeds`() {
        val dir = System.getenv("WEND_FEED_PROBE_DIR")?.let(::File)
        if (dir == null) { println("CountryFeedRepeatRead: skipped (WEND_FEED_PROBE_DIR unset)"); return }
        val countries = Json.parseToJsonElement(File(dir, "countries.json").readText()).jsonObject
        val out = buildJsonObject {
            for ((name, terms) in countries) {
                val wt = File(dir, "wikitext/$name.wikitext").takeIf { it.exists() }?.readText() ?: continue
                val forbidden = listOf(name) + terms.jsonArray.map { it.jsonPrimitive.content }
                val base = rungSections(wt)
                val extra = EXTRA.map { h -> h to cleanRungProse(extractSection(wt, h, dropCaptions = true)) }
                    .filter { it.second.isNotBlank() }
                val variants = mapOf<String, (Int) -> String>(
                    "A" to { s -> buildRungSlice(base, forbidden, s).first },
                    "B" to { s -> compose(pick(base, s, 2), forbidden, s) },
                    "B1" to { s -> compose(pick(base, s, 1), forbidden, s) },
                    "C" to { s -> compose(pick(base + extra, s, 2), forbidden, s) },
                )
                for (s in 0 until SEEDS) {
                    assertEquals(buildRungSlice(base, forbidden, s).first, compose(rotated(base, s), forbidden, s), "$name seed $s")
                }
                put(name, buildJsonObject {
                    put("sections", JsonArray(base.map { JsonPrimitive(it.first) }))
                    put("extra", JsonArray(extra.map { JsonPrimitive(it.first) }))
                    for ((v, f) in variants) put(v, JsonArray((0 until SEEDS).map { JsonPrimitive(f(it)) }))
                })
            }
        }
        File(dir, "feeds.json").writeText(out.toString())
        println("CountryFeedRepeatRead: ${out.size} countries → ${File(dir, "feeds.json")}")
    }

    /** The shipped order: eligible sections rotated by the seed, Understand last. */
    private fun rotated(sections: List<Pair<String, String>>, seed: Int): List<Pair<String, String>> {
        val (eligible, tail) = sections.partition { it.first != "Understand" }
        val shift = if (eligible.isEmpty()) 0 else Math.floorMod(seed, eligible.size)
        return eligible.drop(shift) + eligible.take(shift) + tail
    }

    /** The leader and the next `keep - 1` rotated sections, then Understand. */
    private fun pick(sections: List<Pair<String, String>>, seed: Int, keep: Int): List<Pair<String, String>> {
        val r = rotated(sections, seed)
        val (eligible, tail) = r.partition { it.first != "Understand" }
        return eligible.take(keep) + tail
    }

    /** [buildRungSlice]'s join, without its rotation — the caller has already ordered the sections. */
    private fun compose(ordered: List<Pair<String, String>>, forbidden: List<String>, seed: Int): String {
        val joined = ordered.joinToString(" ") { (heading, body) ->
            val cap = CAPS[heading] ?: RUNG_CONTEXT_CAP
            sliceWindow(body, cap, windowFor(seed, heading, body, cap))
        }
        val redacted = dropHeadlessSentences(redactForbidden(joined, forbidden))
        return capAtSentence(redacted, RUNG_CONTEXT_CAP, firstSentenceOverrun = 1).trim()
    }

    private fun windowFor(seed: Int, heading: String, body: String, cap: Int): Int {
        val available = ((body.length + cap - 1) / cap).coerceAtLeast(1)
        var h = seed
        for (c in heading) { h = h xor c.code; h *= 16777619 }
        return Math.floorMod(h, minOf(available, 3))
    }

    private companion object {
        const val SEEDS = 200
        val EXTRA = listOf("Respect", "Drink", "Buy", "Do")
        /** The shipped caps; the extra sections borrow Talk's 200 so C adds kinds, not budget. */
        val CAPS = RUNG_SECTION_CAPS.toMap() + EXTRA.associateWith { 200 }
    }
}
