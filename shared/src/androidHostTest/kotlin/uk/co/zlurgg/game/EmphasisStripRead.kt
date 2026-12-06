package uk.co.zlurgg.game

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.File
import kotlin.test.Test

/**
 * S133 — **the strong arm's texts as the app would display them**, from the REAL [stripMarkdownEmphasis].
 *
 * Every on-device text goes through it before the player sees it, so a replayed text that keeps its
 * `**Monday**` is not just untidy — it marks which arm wrote it, in a read that is meant to be blind.
 * Formatting, not a rail: it removes no words.
 *
 * Writes `display-texts.json`: `{file: {opener: text, clues: {rowIndex: text}}}` for every text the
 * strip CHANGES, and nothing for the rest. Run with `-DwendStripRead=<records dir>`.
 */
class EmphasisStripRead {

    private fun JsonPrimitive.contentOrNull(): String? = if (this is JsonNull) null else content

    @Test
    fun `strip markdown emphasis from every text in a records directory`() {
        val dirArg = System.getProperty("wendStripRead")
        if (dirArg.isNullOrBlank()) {
            println("EmphasisStripRead skipped — pass -DwendStripRead=<records dir> to run it.")
            return
        }
        val dir = File(dirArg).let { if (it.isAbsolute) it else File("..", dirArg) }
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        var changed = 0
        val out = buildJsonObject {
            dir.listFiles { f -> f.name.startsWith("game-") && f.extension == "json" }!!.sorted().forEach { f ->
                val rec = json.parseToJsonElement(f.readText()).jsonObject
                val cell = rec["opener_cell"]!!.jsonObject
                val pick = cell["picked_attempt_index"]?.jsonPrimitive?.contentOrNull()?.toInt() ?: 0
                val opener = cell["attempts"]!!.jsonArray[pick].jsonObject["text"]!!.jsonPrimitive.content
                val entry = buildJsonObject {
                    stripMarkdownEmphasis(opener).takeIf { it != opener }?.let { put("opener", it); changed++ }
                    put("clues", buildJsonObject {
                        rec["clue_reveals"]!!.jsonArray.forEachIndexed { i, row ->
                            val t = row.jsonObject["text"]?.jsonPrimitive?.contentOrNull() ?: return@forEachIndexed
                            stripMarkdownEmphasis(t).takeIf { it != t }?.let { put(i.toString(), it); changed++ }
                        }
                    })
                }
                put(f.name, entry)
            }
        }
        File(dir, "display-texts.json").writeText(Json { prettyPrint = true }.encodeToString(JsonObject.serializer(), out))
        println("EmphasisStripRead: $changed text(s) changed → ${File(dir, "display-texts.json")}")
    }
}
