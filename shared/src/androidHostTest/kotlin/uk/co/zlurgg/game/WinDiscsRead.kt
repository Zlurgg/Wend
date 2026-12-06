package uk.co.zlurgg.game

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import uk.co.zlurgg.harness.Listing
import java.io.File
import kotlin.test.Test

/**
 * S133 — **the win discs of a text the app did not write**, from the REAL [landmarksNamedIn].
 *
 * The strong arm's texts come from a host replay, so nothing on the device ever ran the function that
 * turns a text into `named_landmarks`. The export copies that field and never recomputes it (the
 * policy is Kotlin and the reader is not, S123), so a Python port would be a second copy of the one
 * matching rule — this runs the original over the record's own pool (`picked_items`, which is both
 * `pickedItems` and `reserveMenu` on the shipping path).
 *
 * Writes `win-discs.json` beside the records: `{file: {opener: [...], clue_overlap: {rowIndex: [...]},
 * clues: {rowIndex: [...]}}}`.
 * The merge into the records is a separate step, so this never reformats a record.
 *
 * **Validated on known answers first:** run it over an APPLE arm and every recomputed list is
 * compared with the one the app recorded. Not an assertion — run with `-DwendWinDiscs=<dir>` and read.
 */
class WinDiscsRead {

    private fun JsonPrimitive.contentOrNull(): String? = if (this is JsonNull) null else content

    private fun encode(lms: List<Landmark>) = buildJsonArray {
        lms.forEach { add(buildJsonObject { put("name", it.name); put("lat", it.lat); put("lng", it.lng) }) }
    }

    @Test
    fun `compute the win discs of every text in a records directory`() {
        val dirArg = System.getProperty("wendWinDiscs")
        if (dirArg.isNullOrBlank()) {
            println("WinDiscsRead skipped — pass -DwendWinDiscs=<records dir> to run it.")
            return
        }
        val dir = File(dirArg).let { if (it.isAbsolute) it else File("..", dirArg) }
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        var compared = 0
        var differs = 0
        val out = buildJsonObject {
            dir.listFiles { f -> f.name.startsWith("game-") && f.extension == "json" }!!.sorted().forEach { f ->
                val rec = json.parseToJsonElement(f.readText()).jsonObject
                val cell = rec["opener_cell"]!!.jsonObject
                val pool = json.decodeFromJsonElement(ListSerializer(Listing.serializer()), cell["picked_items"]!!)
                val pick = cell["picked_attempt_index"]?.jsonPrimitive?.contentOrNull()?.toInt() ?: 0
                val opener = cell["attempts"]!!.jsonArray[pick].jsonObject["text"]!!.jsonPrimitive.content
                fun check(label: String, got: List<Landmark>, recorded: Any?) {
                    if (recorded !is JsonArray) return
                    compared++
                    val want = recorded.map { it.jsonObject["name"]!!.jsonPrimitive.content }
                    if (want != got.map { it.name }) {
                        differs++
                        println("  DIFFERS ${f.name} $label: recorded $want, recomputed ${got.map { it.name }}")
                    }
                }
                val openerLms = landmarksNamedIn(opener, pool + pool).distinct()
                check("opener", openerLms, cell["named_landmarks"])
                put(f.name, buildJsonObject {
                    put("opener", encode(openerLms))
                    // Each clue's FED items that this opener names — the dealer's own exclusion
                    // ([namedInOpener] in [dealTownCluePools]), asked of the opener the record now
                    // carries. Zero by construction on the arm that was dealt against its own opener;
                    // on a replayed arm it is where the deal no longer holds.
                    put("clue_overlap", buildJsonObject {
                        rec["clue_reveals"]!!.jsonArray.forEachIndexed { i, row ->
                            val fed = row.jsonObject["fed_items"] as? JsonArray ?: return@forEachIndexed
                            val hit = fed.map { it.jsonPrimitive.content }.filter { namedInOpener(it, opener) }
                            if (hit.isNotEmpty()) put(i.toString(), buildJsonArray { hit.forEach { add(JsonPrimitive(it)) } })
                        }
                    })
                    put("clues", buildJsonObject {
                        rec["clue_reveals"]!!.jsonArray.forEachIndexed { i, row ->
                            val text = row.jsonObject["text"]?.jsonPrimitive?.contentOrNull()
                            if (text.isNullOrBlank()) return@forEachIndexed
                            val lms = landmarksNamedIn(text, pool + pool).distinct()
                            check("clue $i", lms, row.jsonObject["named_landmarks"])
                            put(i.toString(), encode(lms))
                        }
                    })
                })
            }
        }
        File(dir, "win-discs.json").writeText(Json { prettyPrint = true }.encodeToString(JsonObject.serializer(), out))
        println("WinDiscsRead: ${out.size} records → ${File(dir, "win-discs.json")}; " +
            "$compared recorded lists compared, $differs differ")
    }
}
