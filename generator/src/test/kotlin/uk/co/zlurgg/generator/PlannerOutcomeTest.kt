package uk.co.zlurgg.generator

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import uk.co.zlurgg.game.HARNESS_FAULT
import uk.co.zlurgg.game.PlannedStop
import uk.co.zlurgg.game.PlannerToolCall
import kotlin.test.assertFalse
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonArray

/** S179 — an `fm-writer` planner response read back: the plan, the named error, and every call verbatim either way. */
class PlannerOutcomeTest {

    private fun parse(line: String) = plannerOutcome(Json.parseToJsonElement(line).jsonObject)

    private val calls = """"calls":[{"name":"where","arguments":"{}","output":"Kingston, Ontario, Canada","i":0,"ms":1},""" +
        """{"name":"web_search","arguments":"{\"query\":\"Kingston\"}","output":"- t\n  https://x\n  s","i":1,"ms":900,"credits":1}]"""

    @Test
    fun `a plan comes back with its calls and counts`() {
        val o = parse(
            """{"id":"a","text":"{\"stops\":[{\"name\":\"Fort Henry\",\"what\":\"see it\"}]}","structured":true,""" +
                """"planner":{$calls,"transcript_tokens":2100,"context_size":8192,"replay_misses":0,"search_credits":1},"duration_ms":9000}""",
        )
        assertEquals(listOf(PlannedStop("Fort Henry", "see it")), o.stops)
        assertNull(o.error)
        assertEquals(PlannerToolCall("web_search", "{\"query\":\"Kingston\"}", "- t\n  https://x\n  s", i = 1, ms = 900, credits = 1), o.calls[1])
        assertEquals(1, o.searchCredits)
        assertEquals(2100, o.transcriptTokens)
        assertEquals(8192, o.contextSize)
        assertEquals(9000, o.durationMs)
    }

    @Test
    fun `a failure keeps its name and its calls`() {
        val o = parse("""{"id":"a","error":"HARNESS FAULT — TAVILY_API_KEY not set","planner":{$calls,"context_size":8192,"replay_misses":0,"search_credits":0},"duration_ms":40}""")
        assertNull(o.stops)
        assertEquals("HARNESS FAULT — TAVILY_API_KEY not set", o.error)
        assertEquals(2, o.calls.size, "the query that tripped it is kept (S125)")
    }

    @Test
    fun `a plan that does not parse is a named error never an empty plan`() {
        val o = parse("""{"id":"a","text":"not json","planner":{"calls":[],"context_size":8192,"replay_misses":0,"search_credits":0},"duration_ms":1}""")
        assertNull(o.stops)
        assertTrue(o.error!!.startsWith("PLAN DID NOT PARSE"))
    }

    private fun withEcho(echo: String?) = Json.parseToJsonElement(
        """{"id":"a","text":"{\"stops\":[{\"name\":\"Fort Henry\",\"what\":\"see it\"}]}","structured":true,""" +
            """"planner":{"calls":[],"context_size":8192,"replay_misses":0,"search_credits":0""" +
            (echo?.let { ""","stops":"$it"""" } ?: "") + """},"duration_ms":1}""",
    ).jsonObject

    private fun checked(sent: String, echo: String?) = withEcho(echo).let { checkStopsEcho(sent, plannerOutcome(it), it) }

    @Test
    fun `a plan whose binary ran the schema asked for stands`() {
        assertEquals(listOf(PlannedStop("Fort Henry", "see it")), checked("open", "open").stops)
        assertNull(checked("three", "three").error)
    }

    // ── S182 ──

    private fun research(text: String?, task: String?, error: String? = null) = researchOutcome(
        Json.parseToJsonElement(
            "{\"id\":\"r\"," + (text?.let { "\"text\":" + Json.encodeToString(kotlinx.serialization.json.JsonPrimitive(it)) + "," } ?: "") +
                (error?.let { "\"error\":\"$it\"," } ?: "") +
                """"planner":{$calls,"context_size":8192,"replay_misses":0,"search_credits":1""" +
                (task?.let { ""","task":"$it"""" } ?: "") + """},"duration_ms":5}""",
        ).jsonObject,
    )

    @Test
    fun `a research response gives its notes calls and credits`() {
        val o = research("""{"notes": "Fort Henry has drills."}""", "research")
        assertEquals("Fort Henry has drills.", o.notes)
        assertNull(o.error)
        assertEquals(2, o.calls.size)
        assertEquals(1, o.searchCredits)
    }

    @Test
    fun `a research response from a binary that planned a day or did not echo is a harness fault`() {
        for (o in listOf(research("""{"stops": []}""", "plan"), research("""{"notes": "x"}""", null))) {
            assertNull(o.notes)
            assertTrue(o.error!!.startsWith(HARNESS_FAULT), o.error)
            assertEquals(2, o.calls.size, "the calls are kept")
        }
    }

    @Test
    fun `a refused research session keeps its name and calls`() {
        val o = research(null, "research", error = "REFUSED — guardrail violation")
        assertNull(o.notes)
        assertEquals("REFUSED — guardrail violation", o.error)
        assertEquals(2, o.calls.size)
    }

    @Test
    fun `a plan from a binary that ran research or no task is a harness fault`() {
        val resp = withEcho("three")
        assertTrue(checkTaskEcho("plan", plannerOutcome(resp), resp).error!!.startsWith(HARNESS_FAULT), "no task echo: older than S182")
        val ok = Json.parseToJsonElement(resp.toString().replace(""""stops":"three"""", """"stops":"three","task":"plan"""")).jsonObject
        assertNull(checkTaskEcho("plan", plannerOutcome(ok), ok).error)
    }

    @Test
    fun `a replay transcript is fm-writer's ToolCall shape and live is null`() {
        assertEquals(JsonNull, replayJson(null))
        val one = replayJson(listOf(PlannerToolCall("web_search", "{\"query\":\"q\"}", "out", i = 1, capped = true, credits = 1))).jsonArray.single().jsonObject
        assertEquals(setOf("name", "arguments", "output", "i", "capped", "credits"), one.keys, "Swift's ToolCall field names; nulls left out")
    }

    @Test
    fun `the credit ceiling faults before the call once it is spent and not before`() {
        val m = CreditMeter(10)
        assertNull(m.fault())
        m.add(9); assertNull(m.fault())
        m.add(1); assertTrue(m.fault()!!.startsWith(HARNESS_FAULT))
        val none = CreditMeter(null); none.add(10_000); assertNull(none.fault())
        assertFalse(m.spent != 10)
    }

    @Test
    fun `a binary that ran another schema or none is a harness fault with no plan`() {
        for (o in listOf(checked("open", "three"), checked("open", null))) {
            assertNull(o.stops)
            assertTrue(o.error!!.startsWith(HARNESS_FAULT), o.error)
        }
    }

    // ── S186: harness calls ──────────────────────────────────────────────────────────────────────

    @Test
    fun `a harness response is the call verbatim and its fault`() {
        val ok = harnessOutcome(
            Json.parseToJsonElement(
                """{"id":null,"harness":{"name":"mapkit_search","arguments":"{\"query\":\"restaurant\"}","output":"{\"items\":[]}","ms":300},"duration_ms":300}""",
            ).jsonObject,
        )
        assertEquals(PlannerToolCall("mapkit_search", """{"query":"restaurant"}""", """{"items":[]}""", ms = 300), ok.call)
        assertNull(ok.fault)
        val throttled = harnessOutcome(
            Json.parseToJsonElement(
                """{"harness":{"name":"mapkit_search","arguments":"{}","output":""},"error":"HARNESS FAULT — MapKit throttled (search): x","duration_ms":1}""",
            ).jsonObject,
        )
        assertEquals("HARNESS FAULT — MapKit throttled (search): x", throttled.fault)
    }

    @Test
    fun `a binary older than S186 answers no harness call and that is a harness fault`() {
        val old = harnessOutcome(Json.parseToJsonElement("""{"id":null,"error":"BAD REQUEST — not a request object","duration_ms":0}""").jsonObject)
        assertTrue(old.fault!!.startsWith(HARNESS_FAULT), old.fault)
        assertTrue(old.fault!!.contains("BAD REQUEST"))
    }
}
