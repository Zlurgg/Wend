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

    @Test
    fun `a binary that ran another schema or none is a harness fault with no plan`() {
        for (o in listOf(checked("open", "three"), checked("open", null))) {
            assertNull(o.stops)
            assertTrue(o.error!!.startsWith(HARNESS_FAULT), o.error)
        }
    }
}
