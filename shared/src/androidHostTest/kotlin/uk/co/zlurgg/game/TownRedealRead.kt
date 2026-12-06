package uk.co.zlurgg.game

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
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
import uk.co.zlurgg.harness.ItineraryContext
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.NearPin
import java.io.File
import kotlin.test.Test

/**
 * S133 — **the town clues re-dealt against the opener a record now carries**, by the REAL dealer.
 *
 * The strong arm replays Apple's prompts, and its town clue slices were cut around APPLE's opener —
 * the dealer leaves out what the opener named ([dealTownCluePools]' `alreadyNamed`), so a different
 * opener can find its own subject dealt back into a clue. This re-runs the deal exactly as
 * `cluePoolsFor` does on the pre-generation path (`alreadyNamed = opener.text`, nothing spent yet)
 * over the record's own pins, menu, ladder and the frozen place context, and renders each pool with
 * [clueUserMessageFor] — the user message the model is given.
 *
 * **Validated on known answers first:** over an APPLE arm the re-deal must reproduce every
 * pre-generated TOWN row's recorded `fed_slice` byte for byte. Not an assertion — run with
 * `-DwendRedeal=<records dir>` and `-DwendRedealContext=<itinerary-context.json>` and read.
 *
 * Writes `town-redeal.json`: `{file: [{fed_items, fed_slice}, ...]}` in deal order.
 */
class TownRedealRead {

    private fun JsonPrimitive.contentOrNull(): String? = if (this is JsonNull) null else content

    @Test
    fun `re-deal every record's town clues against its own opener`() {
        val dirArg = System.getProperty("wendRedeal")
        val ctxArg = System.getProperty("wendRedealContext")
        if (dirArg.isNullOrBlank() || ctxArg.isNullOrBlank()) {
            println("TownRedealRead skipped — pass -DwendRedeal=<dir> -DwendRedealContext=<file> to run it.")
            return
        }
        fun resolve(p: String) = File(p).let { if (it.isAbsolute) it else File("..", p) }
        val dir = resolve(dirArg)
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val contexts = json.decodeFromString(
            MapSerializer(String.serializer(), ItineraryContext.serializer()), resolve(ctxArg).readText(),
        )
        var recorded = 0
        var reproduced = 0
        val out = buildJsonObject {
            dir.listFiles { f -> f.name.startsWith("game-") && f.extension == "json" }!!.sorted().forEach { f ->
                val rec = json.parseToJsonElement(f.readText()).jsonObject
                val cell = rec["opener_cell"]!!.jsonObject
                val label = rec["anchor_label"]!!.jsonPrimitive.content
                val ctx = contexts[label] ?: error("no frozen context for $label")
                val pick = cell["picked_attempt_index"]?.jsonPrimitive?.contentOrNull()?.toInt() ?: 0
                val opener = cell["attempts"]!!.jsonArray[pick].jsonObject["text"]!!.jsonPrimitive.content
                val chain = rec["ladder"]!!.jsonArray.map { r ->
                    val o = r.jsonObject
                    Rung(
                        kind = RungKind.valueOf(o["kind"]!!.jsonPrimitive.content),
                        name = o["name"]!!.jsonPrimitive.content,
                        matchKey = o["match_key"]?.jsonPrimitive?.contentOrNull(),
                    )
                }
                val town = chain.indexOfFirst { it.kind == RungKind.TOWN }.coerceAtLeast(0)
                val pins = ListSerializer(NearPin.serializer())
                val pools = dealTownCluePools(
                    reservedPins = json.decodeFromJsonElement(pins, cell["reserved_pins"] ?: JsonArray(emptyList())),
                    fedPins = json.decodeFromJsonElement(pins, cell["near_pins"] ?: JsonArray(emptyList())),
                    menu = json.decodeFromJsonElement(ListSerializer(Listing.serializer()), cell["picked_items"]!!),
                    alreadyNamed = opener,
                    answerNames = forbiddenAtOrBelow(chain, town, ctx.placeContext),
                )
                val dealt = pools.filter { it.isNotEmpty() }
                val messages = dealt.map { clueUserMessageFor(RungKind.TOWN, it) }
                val was = rec["clue_reveals"]!!.jsonArray.map { it.jsonObject }
                    .filter { it["rung"]?.jsonPrimitive?.content == "TOWN" && it["pregenerated"]?.jsonPrimitive?.contentOrNull() == "true" }
                    .mapNotNull { it["fed_slice"]?.jsonPrimitive?.contentOrNull() }
                recorded += was.size
                val hit = was.count { it in messages }
                reproduced += hit
                if (hit != was.size || messages.size != was.size) {
                    println("  ${f.name}: ${messages.size} dealt, ${was.size} recorded, $hit reproduced")
                }
                put(f.name, buildJsonArray {
                    dealt.zip(messages).forEach { (pool, msg) ->
                        add(buildJsonObject {
                            put("fed_items", buildJsonArray { pool.forEach { add(JsonPrimitive(it.name)) } })
                            put("fed_slice", msg)
                        })
                    }
                })
            }
        }
        File(dir, "town-redeal.json").writeText(Json { prettyPrint = true }.encodeToString(JsonObject.serializer(), out))
        println("TownRedealRead: ${out.size} records → ${File(dir, "town-redeal.json")}; " +
            "$reproduced of $recorded recorded pre-generated TOWN slices reproduced byte for byte")
    }
}
