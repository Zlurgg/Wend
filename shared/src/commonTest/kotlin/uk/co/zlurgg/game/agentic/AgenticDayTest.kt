package uk.co.zlurgg.game.agentic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.LiveFacts
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.PlaceContext
import uk.co.zlurgg.harness.PlannedFeedStop
import uk.co.zlurgg.harness.SAW_AND_DID
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.harness.buildItineraryUserMessage
import uk.co.zlurgg.harness.capStopDescription
import uk.co.zlurgg.harness.rungSentences

/**
 * S179 — **the agentic day's shared pieces** (`agentic-day-probe` §4). What these pin: listing debris dropped whole (user,
 * S179), naming and the fed text's start, pass 2's feed (only the stops block differs from the control), and the research
 * record and hit counter the `agentic-open` arm's food research writes. S190: the web planner, its research pass and its
 * replay were dropped (`agentic-seam`); their tests went with them, and the helpers they reached are tested directly here.
 */
class AgenticDayTest {

    // ── debris and naming ────────────────────────────────────────────────────────────────────────

    /** The passage S179's test fed: one line of a fetched page (a passage never crosses a line). */
    private val fortPage = "Fort Henry was built in 1832-1836 to guard the harbour. Call ☏ +1 613 542 7388 for tours. Open 10:00–17:00."

    @Test
    fun `listing debris is dropped as whole sentences and kept on the record`() {
        val (kept, dropped) = dropListingDebris(fortPage)
        assertEquals(listOf("Call ☏ +1 613 542 7388 for tours.", "Open 10:00–17:00."), dropped)
        assertEquals("Fort Henry was built in 1832-1836 to guard the harbour.", kept)
    }

    @Test
    fun `debris is a phone a clock a coordinate or a price and a year is prose`() {
        listOf(
            "Call 613-542-7388.", "Phone (310) 555 1234.", "Open 9am daily.", "Doors at 7.30 pm.", "Open 10:00 to 6.",
            "It sits at 44.2312, -76.4860.", "At 44°N.", "Entry is $12.", "Tickets 15 EUR.", "Book on ☎ the desk.",
            "Open 10.00–17.00.", "Entry 10 €.", "A plate costs 120 baht.",
        ).forEach { assertTrue(isListingDebris(it), "debris: $it") }
        listOf(
            "Built in 1832.", "It ran from 1832-1836.", "The 1,000 Islands lie east.", "A 2.5 km walk.", "Around 10 amazing stalls.",
            "It drew 12.345 visitors.",
        ).forEach { assertFalse(isListingDebris(it), "prose: $it") }
    }

    @Test
    fun `the fed text starts at the sentence naming the stop`() {
        // S178's Kingston plan: the page opened on the city; the stop came sentences later, past the cap.
        val page = "Kingston is a city on Lake Ontario. It was founded long ago. It grew as a port. " +
            "The Rideau Canal runs north from the harbour to Ottawa. Boats still use it."
        assertEquals("The Rideau Canal runs north from the harbour to Ottawa. Boats still use it.", fromNamingSentence(page, "Rideau Canal"))
        assertEquals(page, fromNamingSentence(page, "Fort Henry"), "no sentence names it: whole")
    }

    @Test
    fun `an unterminated passage is kept whole not as its last word`() {
        // S179 review: `rungSentences` keeps only the last token of an unterminated tail.
        val snippet = "Fort Henry is a restored fort. Visitors watch the drills while the museum…"
        assertEquals(listOf("Fort Henry is a restored fort.", " Visitors watch the drills while the museum…"), sentencesOf(snippet))
        assertEquals(snippet, dropListingDebris(snippet).first)
        val item = "Rideau Canal – a UNESCO World Heritage Site running to Ottawa"
        assertEquals(item, fromNamingSentence(dropListingDebris(item).first, "Rideau Canal"))
    }

    @Test
    fun `a curly apostrophe or a dash variant does not make a real stop unprovenanced`() {
        assertTrue(namesIn("We queued at St Peter\u2019s Basilica early.", "St Peter's Basilica"))
        assertTrue(namesIn("the Buda\u2013Pest ferry", "Buda-Pest"))
    }

    @Test
    fun `a name inside a longer word does not provenance`() {
        assertFalse(namesIn("The Kingstonian Hotel", "Kingston"))
        assertTrue(namesIn("in Kingston, Ontario", "kingston"))
        assertTrue(namesIn("Rauma's old town", "Rauma"))
        assertTrue(namesIn("Café Zürich", "Cafe Zurich"), "folded both sides")
    }

    @Test
    fun `a harness fault is named as one and an ordinary refusal is not`() {
        fun rec(error: String) = AgenticRecord(PlannerRequest(0.0, 0.0, null, null, null, user = "u", seed = 1), emptyList(), error = error)
        assertTrue(rec("HARNESS FAULT — TAVILY_API_KEY not set").harnessFault)
        assertFalse(rec("REFUSED — guardrail").harnessFault)
    }

    // ── pass 2's feed ────────────────────────────────────────────────────────────────────────────

    private val ctx = PlaceContext(country = "Canada", language = "English")
    private val menu = listOf(Listing("Market Square", WikiSection.SEE, "The square."), Listing("Chez Piggy", WikiSection.EAT, "Food."))
    private val pins = listOf(NearPin("Q1", "museum", "Pump House", "Pump House", 10, 1.0, "a museum"))
    private val planned = listOf(
        PlannedFeedStop(Listing("Fort Henry", WikiSection.SEE, "Fort Henry was built in 1832."), "see the fort"),
        PlannedFeedStop(Listing("Café du Monde", WikiSection.SEE, ""), "have a beignet"),
    )

    @Test
    fun `the arm's message is the control's with only the stops block changed`() {
        val control = buildItineraryUserMessage(menu, ctx, LIVE, task = "TASK", nearPins = pins, weatherNoFigure = true)
        val arm = buildItineraryUserMessage(
            planned.map { it.listing }, ctx, LIVE, task = "TASK", nearPins = emptyList(), weatherNoFigure = true,
            plannedStops = planned,
        )
        val head = control.substringBefore(SAW_AND_DID)
        assertEquals(head, arm.substringBefore(SAW_AND_DID), "the country lines are the control's")
        val tail = control.substring(control.indexOf("Places you could eat")).substringAfter("\n\n")
        assertTrue(arm.endsWith(tail), "the weather block and the task are the control's, byte for byte")
        assertEquals(
            "$SAW_AND_DID\n- Fort Henry — Fort Henry was built in 1832.\n    · ${PLANNED_WHAT_PREFIX}see the fort\n" +
                "- Café du Monde\n    · ${PLANNED_WHAT_PREFIX}have a beignet\n\n",
            arm.substring(head.length, arm.length - tail.length),
        )
    }

    @Test
    fun `no planned stops is byte-identical to the control`() {
        assertEquals(
            buildItineraryUserMessage(menu, ctx, LIVE, task = "TASK", nearPins = pins),
            buildItineraryUserMessage(menu, ctx, LIVE, task = "TASK", nearPins = pins, plannedStops = null),
        )
    }

    // ── the research record (the `agentic-open` arm's food research) ────────────────────────────

    private val rReq = ResearchRequest(stop = "Restaurants in Pest", town = "Budapest", seed = 1)
    private fun rOut(notes: String?, vararg outputs: String, error: String? = null) = ResearchOutcome(
        notes, error, outputs.mapIndexed { k, o -> PlannerToolCall(if (k == 0) "web_search" else "fetch", "{}", o, i = k) },
    )

    @Test
    fun `notes are fed with their debris dropped whole and capped like a passage`() {
        val r = stopResearch(rReq, rOut("Menza serves goulash in a retro room. Open 11:00 to 23:00 daily. The terrace looks over Liszt Ferenc Square.", "Menza on Liszt Ferenc Square serves goulash."))
        assertEquals("Menza serves goulash in a retro room. The terrace looks over Liszt Ferenc Square.", r.fedNotes)
        assertEquals(listOf("Open 11:00 to 23:00 daily."), r.droppedSentences)
        assertFalse(r.unnoted)
        val long = stopResearch(rReq, rOut((1..30).joinToString(" ") { "Sentence number $it is here." }))
        assertEquals(3, Regex("Sentence").findAll(long.fedNotes!!).count(), "capStopDescription applies")
    }

    @Test
    fun `a refused or empty or all-debris session is unnoted and counted`() {
        assertTrue(stopResearch(rReq, rOut(null, error = "REFUSED — guardrail violation")).unnoted)
        assertTrue(stopResearch(rReq, rOut("   ")).unnoted)
        assertTrue(stopResearch(rReq, rOut("Call +36 1 234 5678. Open 9:00.")).unnoted)
    }

    @Test
    fun `a name in the notes is cleared by its own session's outputs and an invented one is counted`() {
        val r = stopResearch(
            rReq,
            rOut("I would eat at Menza and then at Café Imaginário. Budapest is lovely.", "Menza is a retro diner.", "Gerbeaud is a café."),
        )
        assertEquals(listOf("Menza", "Café Imaginário"), r.notedNames, "the handed town is not a noted name")
        assertEquals(listOf("Café Imaginário"), r.inventedInNotes)
    }

    @Test
    fun `the cap's text clears nothing and the stop is cleared only by its own outputs`() {
        val cleared = stopResearch(
            ResearchRequest(stop = "Fort Henry", town = "Kingston", seed = 1),
            rOut("Fort Henry has drills.", "Fort Henry guards the harbour."),
        )
        assertTrue(cleared.stopClearedByResearch)
        val capped = stopResearch(
            ResearchRequest(stop = "No more lookups", town = "Kingston", seed = 1),
            rOut("Notes.", PLANNER_CAP_TEXT),
        )
        assertFalse(capped.stopClearedByResearch)
    }

    // ── S183: the hit counter (§1h step 2) ───────────────────────────────────────────────────────
    private fun ws(out: String, credits: Int? = 1) = PlannerToolCall("web_search", """{"query":"q"}""", out, credits = credits)
    private fun fx(out: String) = PlannerToolCall("fetch", """{"url":"https://example.com"}""", out)

    @Test
    fun `every lookup lands in one class and where and weather are not lookups`() {
        val calls = listOf(
            PlannerToolCall("where", "{}", "Kingston, Ontario, Canada"),
            ws("- Fort Henry\n  https://x\n  Fort Henry is a fort."),         // fed
            ws("- Kingston Penitentiary\n  https://y\n  A prison tour."),    // unused
            ws("Nothing found."),                                               // empty (Tavily still charged)
            fx("The page could not be fetched (HTTP 404)."),                   // failed
            fx("\r\n \r\n"),                                                    // empty: whitespace only
            fx(PLANNER_CAP_TEXT),                                               // capped
            ws(PLANNER_CAP_TEXT, credits = null),                               // capped, never paid
        )
        val h = hitCount(calls) { namesIn(it, "Fort Henry") }
        assertEquals(
            listOf(null, LookupHit.FED, LookupHit.UNUSED, LookupHit.EMPTY, LookupHit.FAILED, LookupHit.EMPTY, LookupHit.CAPPED, LookupHit.CAPPED),
            h.perCall,
        )
        assertEquals(5, h.sent)
        assertEquals(0.2, h.hitRate)
        assertEquals(3, h.paidSearches, "a capped search spent nothing, so it is not paid")
        assertEquals(1, h.paidSearchesFed)
        val none = hitCount(calls.take(1)) { true }
        kotlin.test.assertNull(none.hitRate, "nothing sent is no rate, never zero")
    }

    @Test
    fun `a harness fault and a replay miss are failures and an empty section is empty`() {
        val calls = listOf(
            ws("$HARNESS_FAULT — search HTTP 429", credits = null),
            fx("No answer for that lookup."),
            PlannerToolCall("read", "{}", "That section is empty."),
        )
        assertEquals(listOf<LookupHit?>(LookupHit.FAILED, LookupHit.FAILED, LookupHit.EMPTY), hitCount(calls) { true }.perCall)
    }

    @Test
    fun `a name only in a dropped debris sentence feeds nothing`() {
        val r = stopResearch(
            ResearchRequest(stop = "Menza", town = "Budapest", seed = 1),
            ResearchOutcome(
                "Menza serves goulash in a retro room. Call Gerbeaud on +36 1 234 5678.",
                null,
                listOf(ws("- Gerbeaud\n  https://y\n  Gerbeaud is a café."), ws("- Menza\n  https://x\n  Menza serves goulash.")),
            ),
        )
        assertEquals(listOf("Call Gerbeaud on +36 1 234 5678."), r.droppedSentences)
        assertEquals(listOf<LookupHit?>(LookupHit.UNUSED, LookupHit.FED), r.hits!!.perCall)
    }

    @Test
    fun `research is fed by the stop or a noted name and an unnoted session used nothing`() {
        val calls = listOf(
            ws("- Menza\n  https://x\n  Menza serves goulash."),
            ws("- Gerbeaud\n  https://y\n  Gerbeaud is a café."),
            ws("- Budapest\n  https://z\n  Budapest is a city."),
        )
        val noted = researchHits(calls, "Menza", "Budapest", listOf("Gerbeaud"), "Menza serves goulash; Gerbeaud is near.")
        assertEquals(listOf<LookupHit?>(LookupHit.FED, LookupHit.FED, LookupHit.UNUSED), noted.perCall)
        val unnoted = researchHits(calls, "Menza", "Budapest", listOf("Gerbeaud"), null)
        assertEquals(List<LookupHit?>(3) { LookupHit.UNUSED }, unnoted.perCall)
        val townStop = researchHits(calls.takeLast(1), "Budapest", "Budapest", emptyList(), "Budapest has baths.")
        assertEquals(listOf<LookupHit?>(LookupHit.UNUSED), townStop.perCall, "a stop the town already names is handed")
    }

    @Test
    fun `a calendar word is not a name and a numbered note is fed past its second item`() {
        assertEquals(listOf("Boston Public Market"), properNames("A tour at Boston Public Market runs Fridays. Open Monday-Sunday in May."))
        val notes = "Millennium Park offers a variety of activities including: 1. Crown Fountain for splashing around from May to " +
            "October. 2. Taking selfies with 'The Bean' (Cloud Gate). 3. Relaxing in Lurie Garden. 4. Walking, jogging, or cycling on " +
            "designated paths. 5. Visiting the Jay Pritzker Pavilion for concerts. 6. Enjoying the park's wide green spaces."
        val fed = stopResearch(ResearchRequest(stop = "Millennium Park", town = "Chicago", seed = 1), rOut(notes, "x")).fedNotes!!
        assertFalse(fed.endsWith("2."), fed)
        assertTrue(fed.contains("Cloud Gate"), fed)
    }

    @Test
    fun `proper names join across connectors drop a leading article and skip a lone sentence opener`() {
        assertEquals(
            listOf("Museum of Fine Arts", "Rideau Canal", "Casa de la Música"),
            properNames("Visitors like the Museum of Fine Arts. The Rideau Canal is near. Then Casa de la Música, at night."),
        )
        assertEquals(listOf("Menza", "Gerbeaud"), properNames("We ate at Menza, Gerbeaud and more."), "a comma ends a name")
        assertEquals(listOf("Old Town", "Menza Diner"), properNames("Walk the Old Town\nMenza Diner is close."), "a line break ends a name")
        assertEquals(listOf("Louvre", "Museum of the Revolution"), properNames("Visit the Louvre. Museum of the Revolution is next."))
    }

    private companion object {
        val LIVE = LiveFacts("2026-12-02", "Light rain", "Overcast", 4.0, 1.0, 6.0, 2.0, 10.0)
    }
}
