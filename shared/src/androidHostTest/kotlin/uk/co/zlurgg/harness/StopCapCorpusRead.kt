package uk.co.zlurgg.harness

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.File
import kotlin.test.Test

/**
 * S157 — **what [capStopDescription] feeds, over every raw description on disk.**
 *
 * A deterministic transform needs no batch (S125). Every record keeps the RAW description of each menu
 * item and pin it was offered (`opener_cell.menu`, `picked_items`, `near_pins`, `reserved_pins`), so the
 * REAL function can be run over all of them. Run it before a change to the cap and again after, then diff
 * the two files: that is the fixture measured before the change (S125), not one read off the code.
 *
 * Writes one row per distinct raw description — its capped form, its menu type (an EAT/DRINK line uses the
 * flat 160-char cut and never reaches the cap) and every (session dir, anchor) it was fed in.
 *
 * Not an assertion. Run it with `-DwendStopCap=<out.json>`.
 */
class StopCapCorpusRead {

    private fun JsonPrimitive.contentOrNull(): String? = if (this.toString() == "null") null else content

    @Test
    fun `write what the stop cap feeds for every recorded description`() {
        val out = System.getProperty("wendStopCap")
        if (out.isNullOrBlank()) {
            println("StopCapCorpusRead skipped — pass -DwendStopCap=<out.json> to run it.")
            return
        }
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        data class Row(val type: String, val seen: MutableSet<String>)
        val rows = linkedMapOf<String, Row>()
        var records = 0
        val root = File("../docs/test-results")
        root.walkTopDown()
            .filter { it.name.startsWith("game-") && it.extension == "json" }
            .forEach { f ->
                val rec = runCatching { json.parseToJsonElement(f.readText()) as? JsonObject }.getOrNull() ?: return@forEach
                val cell = rec["opener_cell"] as? JsonObject ?: return@forEach
                records++
                val anchor = rec["anchor_label"]?.jsonPrimitive?.contentOrNull() ?: "?"
                val where = "${f.parentFile.relativeTo(root).path}|$anchor"
                for (list in listOf("menu", "picked_items", "near_pins", "reserved_pins")) {
                    (cell[list] as? JsonArray)?.forEach { item ->
                        // Older records kept some of these lists as bare names.
                        val o = item as? JsonObject ?: return@forEach
                        val d = (o["description"] as? JsonPrimitive)?.contentOrNull() ?: return@forEach
                        if (d.isBlank()) return@forEach
                        val type = o["type"]?.jsonPrimitive?.contentOrNull() ?: "PIN"
                        rows.getOrPut(d) { Row(type, mutableSetOf()) }.seen += where
                    }
                }
            }
        // S183 — the agentic arm's texts go through the same cap: each stop's raw passage and each research session's notes.
        root.walkTopDown()
            .filter { it.name.startsWith("game-") && it.extension == "json" }
            .forEach { f ->
                val rec = runCatching { json.parseToJsonElement(f.readText()) as? JsonObject }.getOrNull() ?: return@forEach
                val agentic = (rec["opener_cell"] as? JsonObject)?.get("agentic") as? JsonObject ?: return@forEach
                val where = "${f.parentFile.relativeTo(root).path}|${rec["anchor_label"]?.jsonPrimitive?.contentOrNull() ?: "?"}"
                (agentic["stops"] as? JsonArray)?.forEach { s ->
                    ((s as? JsonObject)?.get("raw_passage") as? JsonPrimitive)?.contentOrNull()?.takeIf { it.isNotBlank() }
                        ?.let { rows.getOrPut(it) { Row("AGENTIC_PASSAGE", mutableSetOf()) }.seen += where }
                }
                (agentic["research"] as? JsonArray)?.forEach { r ->
                    ((r as? JsonObject)?.get("notes_raw") as? JsonPrimitive)?.contentOrNull()?.takeIf { it.isNotBlank() }
                        ?.let { rows.getOrPut(it) { Row("RESEARCH_NOTES", mutableSetOf()) }.seen += where }
                }
            }
        val doc = buildJsonArray {
            for ((raw, row) in rows) add(buildJsonObject {
                put("raw", raw)
                put("capped", capStopDescription(raw))
                put("type", row.type)
                put("seen", buildJsonArray { row.seen.sorted().forEach { add(JsonPrimitive(it)) } })
            })
        }
        File(out).writeText(doc.toString())
        println("STOP CAP — $records records · ${rows.size} distinct descriptions · " +
            "${rows.keys.count { it.trim().length > 500 }} over the 500-char budget → $out")
    }
}
