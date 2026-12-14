package uk.co.zlurgg.game.agentic

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * S190 — **a recorded MapKit game, replayed through today's list arm** (`agentic-seam` step 3). A live smoke cannot be
 * byte-identical: MapKit moves between runs (S190's `restaurant` search swapped *Bar Nacional* for *Taberna Espanola* on the same
 * request). This answers each harness call, in order, with the record's own output (the call name and query checked against the
 * request), and pass 1 with the record's own plan, so everything the arm computes from them must come back byte for byte: the
 * list, each stop's detail, what pass 2 is fed, and the pass-1 request. The check a second [PlaceSource] can be run against too.
 *
 * Gated: `-DwendListReplay=<game-*.json from an agentic-mapkit batch>`. Without it this prints "skipped".
 */
class ListDayReplay {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `a recorded MapKit game replays byte for byte`() = runBlocking {
        val file = System.getProperty("wendListReplay")?.let(::File)
            ?: return@runBlocking println("ListDayReplay skipped — pass -DwendListReplay=<game-*.json>")
        val cell = Json.parseToJsonElement(file.readText()).jsonObject["opener_cell"]!!.jsonObject
        val recorded = json.decodeFromJsonElement(AgenticRecord.serializer(), cell["agentic"] as JsonObject)
        val list = recorded.list!!
        val calls = ArrayDeque(list.calls + list.stops.flatMap { it.calls })
        val harness = PlaceHarness { request ->
            val call = calls.removeFirst()
            assertEquals(call.name, request.call, "call order")
            val q = Json.parseToJsonElement(call.arguments).jsonObject["query"]?.jsonPrimitive?.content
            assertEquals(q, request.query, "the query of ${call.name}")
            HarnessOutcome(call)
        }
        val planner = DayPlanner {
            PlannerOutcome(
                recorded.plan, recorded.error, recorded.calls, transcriptTokens = recorded.transcriptTokens,
                contextSize = recorded.contextSize, durationMs = recorded.durationMs, rawText = recorded.planRaw,
            )
        }
        val r = recorded.request
        val replayed = planFromList(r.lat, r.lng, r.localDate, r.seed, MapKitPlaceSource(harness), planner)
        assertEquals(0, calls.size, "every recorded call was asked for")
        assertEquals(recorded.request, replayed.request, "pass 1's request")
        assertEquals(recorded.list, replayed.list, "the list and each stop's detail")
        assertEquals(recorded.stops, replayed.stops, "what pass 2 is fed")
        assertEquals(recorded.fedStops(), replayed.fedStops())
        assertEquals(recorded, replayed, "the whole record")
        println("ListDayReplay: ${file.name} — ${list.calls.size} list call(s), ${list.stops.size} stop(s), byte-identical")
    }
}
