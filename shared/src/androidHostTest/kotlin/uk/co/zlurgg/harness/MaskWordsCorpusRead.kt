package uk.co.zlurgg.harness

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import java.io.File
import kotlin.test.Test

/**
 * S154 — **what the word mask would cover, over every Apple mask-arm record on disk.**
 *
 * A display transform needs no batch (S125). This runs the REAL [maskForbidden] with the answer's
 * words on each surface the player was shown — `masked_opener_text` and every clue row's
 * `masked_text`, served or not — so the phrase pass has already run and only the word pass is new.
 * Each covered word is printed with its neighbourhood, grouped by (anchor, word), for a human to
 * judge in BOTH directions: an answer word now covered, or an ordinary word wrongly covered (S102/S103).
 * The rule is word-local, so asking it about one word at a time is asking it about the sentence.
 *
 * Not an assertion. Run it with `-DwendMaskWords=1` and read the output.
 */
class MaskWordsCorpusRead {

    private fun JsonPrimitive.contentOrNull(): String? = if (this.toString() == "null") null else content

    @Test
    fun `report what the word mask would cover on every recorded surface`() {
        if (System.getProperty("wendMaskWords") != "1") {
            println("MaskWordsCorpusRead skipped — pass -DwendMaskWords=1 to run it.")
            return
        }
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val seen = mutableSetOf<Pair<String, List<String>>>()
        val word = Regex("""\p{L}+(?:['’]\p{L}+)*""")
        data class Hit(val anchor: String, val word: String, val where: String, val context: String)
        val hits = mutableListOf<Hit>()
        val gamesHit = mutableSetOf<Pair<String, List<String>>>()
        var surfaces = 0
        File("../docs/test-results").walkTopDown()
            .filter { it.name.startsWith("game-") && it.extension == "json" }
            .forEach { f ->
                val rec = runCatching { json.parseToJsonElement(f.readText()) as? JsonObject }.getOrNull() ?: return@forEach
                val mask = (rec["arm_rails"] as? JsonObject)?.get("mask_answer_terms")?.jsonPrimitive?.booleanOrNull
                if (mask != true) return@forEach
                val model = (rec["model"] as? JsonObject)?.get("name")?.jsonPrimitive?.contentOrNull()
                if (model?.contains("Apple") != true) return@forEach
                val anchor = rec["anchor_label"]?.jsonPrimitive?.contentOrNull() ?: return@forEach
                val shown = buildList {
                    (rec["opener_cell"] as? JsonObject)?.get("masked_opener_text")?.jsonPrimitive?.contentOrNull()
                        ?.let { add("opener" to it) }
                    (rec["clue_reveals"] as? kotlinx.serialization.json.JsonArray)?.forEach { c ->
                        val o = c.jsonObject
                        val t = o["masked_text"]?.jsonPrimitive?.contentOrNull() ?: return@forEach
                        val served = o["served"]?.jsonPrimitive?.booleanOrNull != false
                        add("${o["rung"]?.jsonPrimitive?.contentOrNull()}${if (served) "" else " (unserved)"}" to t)
                    }
                }
                // The same game is copied into review and export folders; count it once.
                val key = anchor to shown.map { it.second }
                if (!seen.add(key)) return@forEach
                // Through the shipping entry point, as if every own name were still hidden (no surface here is a won game).
                val tokens = answerWordsHiddenAt(anchor, anchorOwnNames(anchor))
                for ((where, text) in shown) {
                    surfaces++
                    for (m in word.findAll(text)) {
                        if (maskForbidden(m.value, emptyList(), tokens) == m.value) continue
                        val ctx = text.substring(maxOf(0, m.range.first - 45), minOf(text.length, m.range.last + 46))
                        hits += Hit(anchor, m.value, where, ctx.replace('\n', ' '))
                        gamesHit += key
                    }
                }
            }
        println("MASK WORDS — ${seen.size} distinct Apple mask-arm games · $surfaces surfaces")
        println("  covered words: ${hits.size} in ${gamesHit.size} games " +
            "(opener ${hits.count { it.where == "opener" }} · clue ${hits.count { it.where != "opener" }})")
        hits.groupBy { it.anchor to it.word }.entries.sortedByDescending { it.value.size }.forEach { (k, v) ->
            println("  %3d  %-40s %-18s [%s] …%s…".format(v.size, k.first, k.second, v.first().where, v.first().context))
        }
    }
}
