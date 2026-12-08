package uk.co.zlurgg.game

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.AnchorPicker
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.harness.GeoLookup
import uk.co.zlurgg.harness.ItineraryContext
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.LiveFacts
import uk.co.zlurgg.harness.MenuFetch
import uk.co.zlurgg.harness.MenuFetchSource
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.PlaceContext
import uk.co.zlurgg.harness.PlannedFeedStop
import uk.co.zlurgg.harness.SAW_AND_DID
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.harness.buildItineraryUserMessage
import uk.co.zlurgg.narrator.NarratorResult
import uk.co.zlurgg.narrator.PlaceNarrator

/**
 * S179 — **the agentic arm, built OFF** (`agentic-day-probe` §4; kickoff step 2). What these pin: provenance (an
 * unprovenanced stop is counted, never hidden), listing debris dropped whole (user, S179), pass 2's parity with the
 * control (only the feed blocks differ), the record's fields, and a harness fault ending the batch.
 */
class AgenticDayTest {

    // ── the request ──────────────────────────────────────────────────────────────────────────────

    @Test
    fun `the planner prompt is the plan's sentence with the place's own date`() {
        assertEquals(
            "Plan me a day out at 43.26, -2.93 for today, Wednesday 2 December 2026: " +
                "three places to go there, one of them somewhere to eat or drink.",
            plannerUserPrompt(43.26, -2.93, "2026-12-02"),
        )
        assertEquals(
            "Plan me a day out at 1.5, 2.5 for today: three places to go there, one of them somewhere to eat or drink.",
            plannerUserPrompt(1.5, 2.5, null),
        )
    }

    @Test
    fun `a request asks for three stops unless it says open and the record keeps which`() {
        val r = PlannerRequest(lat = 1.0, lng = 2.0, localDate = null, whereText = null, weatherText = null, user = "u", seed = 1)
        assertEquals(PLANNER_STOPS_THREE, r.stops)
        val open = r.copy(stops = PLANNER_STOPS_OPEN)
        assertEquals(open, Json.decodeFromString(PlannerRequest.serializer(), Json.encodeToString(PlannerRequest.serializer(), open)))
        // A record written before S181 has no `stops` key and reads as the three-stop schema it ran.
        val old = Json.encodeToString(PlannerRequest.serializer(), r).replace(",\"stops\":\"three\"", "")
        assertFalse(old.contains("stops"))
        assertEquals(r, Json.decodeFromString(PlannerRequest.serializer(), old))
    }

    @Test
    fun `the open-count prompt is the same sentence with no number`() {
        assertEquals(
            "Plan me a day out at 43.26, -2.93 for today, Wednesday 2 December 2026, with somewhere to eat or drink.",
            plannerOpenUserPrompt(43.26, -2.93, "2026-12-02"),
        )
        assertEquals(
            "Plan me a day out at 1.5, 2.5 for today, with somewhere to eat or drink.",
            plannerOpenUserPrompt(1.5, 2.5, null),
        )
    }

    @Test
    fun `where is the town then the scored label with no repeat`() {
        assertEquals("Kingston, Ontario, Canada", plannerWhereText("Kingston", "Ontario, Canada"))
        assertEquals("Singapore", plannerWhereText("Singapore", "Singapore"))
        assertEquals("Ontario, Canada", plannerWhereText(null, "Ontario, Canada"))
        assertNull(plannerWhereText(null, null))
    }

    @Test
    fun `the weather is in words and carries no figure`() {
        val text = plannerWeatherText(LIVE)!!
        assertEquals("- Light rain\n- Overcast over the day", text)
        assertFalse(text.any { it.isDigit() }, "S173: no figure fed")
        assertNull(plannerWeatherText(null))
    }

    // ── provenance and debris ────────────────────────────────────────────────────────────────────

    private val search = PlannerToolCall(
        "web_search", """{"query":"Kingston Ontario"}""",
        "- Things to do in Kingston\n  https://example.com/kingston\n  Fort Henry is a restored fort. Bella's Bistro serves pierogi.\n" +
            "- Another page\n  https://example.com/two\n  Nothing about it here.",
    )
    private val fetch = PlannerToolCall(
        "fetch", """{"url":"https://example.com/kingston"}""",
        "## Fort Henry\nFort Henry was built in 1832-1836 to guard the harbour. Call ☏ +1 613 542 7388 for tours. Open 10:00–17:00.\n" +
            "The Wolfe Island ferry crosses to the island every hour from the downtown dock.",
    )
    private val unused = PlannerToolCall("fetch", """{"url":"https://example.com/unused"}""", "A page about something else entirely, long enough.")
    private val failed = PlannerToolCall("fetch", """{"url":"https://example.com/404"}""", "The page could not be fetched (HTTP 404).")
    private val where = PlannerToolCall("where", "{}", "Kingston, Ontario, Canada")

    @Test
    fun `a stop named in a fetched page is provenanced and fed that page's text`() {
        val p = provenanceOf(PlannedStop("Fort Henry", "see the fort"), listOf(search, fetch))
        assertTrue(p.provenanced)
        assertEquals(1, p.sourceCall, "the fetched page wins over the snippet: it is what pass 1 read")
        assertEquals("Fort Henry was built in 1832-1836 to guard the harbour.", p.fedText)
    }

    @Test
    fun `listing debris is dropped as whole sentences and kept on the record`() {
        val p = provenanceOf(PlannedStop("Fort Henry", "see the fort"), listOf(fetch))
        assertEquals(listOf("Call ☏ +1 613 542 7388 for tours.", "Open 10:00–17:00."), p.droppedSentences)
        assertTrue(p.rawPassage!!.contains("☏"), "the raw passage is recorded beside what was fed (S115 → S123)")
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
        val page = PlannerToolCall(
            "fetch", "{\"url\":\"https://example.com/k\"}",
            "Kingston is a city on Lake Ontario. It was founded long ago. It grew as a port. " +
                "The Rideau Canal runs north from the harbour to Ottawa. Boats still use it.",
        )
        val p = provenanceOf(PlannedStop("Rideau Canal", "walk it"), listOf(page))
        assertEquals("The Rideau Canal runs north from the harbour to Ottawa. Boats still use it.", p.fedText)
        assertEquals(page.output, p.rawPassage, "the whole passage stays on the record")
    }

    @Test
    fun `an unterminated passage is fed whole not as its last word`() {
        // S179 review: `rungSentences` keeps only the last token of an unterminated tail.
        val snippet = PlannerToolCall(
            "web_search", "{}",
            "- Guide\n  https://x\n  Fort Henry is a restored fort. Visitors watch the drills while the museum…",
        )
        assertEquals(
            "Fort Henry is a restored fort. Visitors watch the drills while the museum…",
            provenanceOf(PlannedStop("Fort Henry", "x"), listOf(snippet)).fedText,
        )
        val item = PlannerToolCall("fetch", "{}", "Rideau Canal – a UNESCO World Heritage Site running to Ottawa")
        assertEquals(
            "Rideau Canal – a UNESCO World Heritage Site running to Ottawa",
            provenanceOf(PlannedStop("Rideau Canal", "x"), listOf(item)).fedText,
        )
    }

    @Test
    fun `a curly apostrophe or a dash variant does not make a real stop unprovenanced`() {
        assertTrue(namesIn("We queued at St Peter\u2019s Basilica early.", "St Peter's Basilica"))
        assertTrue(namesIn("the Buda\u2013Pest ferry", "Buda-Pest"))
    }

    @Test
    fun `a search snippet provenances a stop matched on the result title too`() {
        val p = provenanceOf(PlannedStop("Things to do in Kingston", "wander"), listOf(search))
        assertTrue(p.provenanced)
        assertEquals("Fort Henry is a restored fort. Bella's Bistro serves pierogi.", p.fedText)
    }

    @Test
    fun `an unprovenanced stop is counted and still fed its plan line`() {
        val outcome = PlannerOutcome(
            stops = listOf(
                PlannedStop("Fort Henry", "see the fort"),
                PlannedStop("Café du Monde", "have a beignet"),
                PlannedStop("Ontario", "walk the province"),
            ),
            error = null,
            calls = listOf(where, search, fetch),
        )
        val rec = agenticRecord(request(), outcome)
        assertEquals(2, rec.unprovenanced, "invented, and named only by where() which is the harness's own text")
        assertEquals(listOf(true, false, false), rec.stops.map { it.provenanced })
        val fed = rec.fedStops()
        assertEquals(3, fed.size, "never hidden: an unprovenanced stop is still in the day")
        assertEquals("", fed[1].listing.description)
        assertEquals("have a beignet", fed[1].what)
    }

    @Test
    fun `a name inside a longer word does not provenance`() {
        assertFalse(namesIn("The Kingstonian Hotel", "Kingston"))
        assertTrue(namesIn("in Kingston, Ontario", "kingston"))
        assertTrue(namesIn("Rauma's old town", "Rauma"))
        assertTrue(namesIn("Café Zürich", "Cafe Zurich"), "folded both sides")
    }

    @Test
    fun `the clue reserve is the pages fetched and not planned from`() {
        val rec = agenticRecord(
            request(),
            PlannerOutcome(listOf(PlannedStop("Fort Henry", "x")), null, listOf(search, fetch, unused, failed)),
        )
        assertEquals(listOf(ReservePage(2, "https://example.com/unused")), rec.clueReserve)
    }

    @Test
    fun `a harness fault is named as one and an ordinary refusal is not`() {
        assertTrue(agenticRecord(request(), PlannerOutcome(null, "HARNESS FAULT — TAVILY_API_KEY not set", emptyList())).harnessFault)
        assertFalse(agenticRecord(request(), PlannerOutcome(null, "REFUSED — guardrail", emptyList())).harnessFault)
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

    // ── the arm ──────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `the agentic arm is the bench control plus one switch and is OFF everywhere else`() {
        val control = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!
        val arm = armRailsNamed("agentic-day")!!
        assertEquals(control, arm.copy(agenticDay = false))
        assertTrue(arm.agenticDay)
        assertTrue(arm.deterministicSeed, "paired on the draw with its control (S113)")
        assertTrue(arm.label.endsWith(" agentic") && !control.label.contains("agentic"))
        listOf(ArmRails.APPLE_DEFAULT, ArmRails.DEFAULT, ArmRails.BASELINE, control).forEach { assertFalse(it.agenticDay) }
        assertFalse(armRailsFor(ModelRoute.APPLE, null)!!.agenticDay)
    }

    // ── end to end ───────────────────────────────────────────────────────────────────────────────

    @Test
    fun `pass 2 matches the control on system seed angle and task and differs only in the feed`() = runTest {
        val control = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!
        val c = play(this, control, planner = null)
        val a = play(this, control.copy(agenticDay = true), planner = FakePlanner())
        val cc = c.records.single().openerCell!!
        val ac = a.records.single().openerCell!!
        assertEquals(cc.systemInstruction, ac.systemInstruction)
        assertEquals(cc.attempts.map { it.seed }, ac.attempts.map { it.seed })
        assertEquals(cc.openerAngle, ac.openerAngle, "the angle comes from what the GAME fetched")
        assertEquals(cc.userMessage!!.substringBefore(SAW_AND_DID), ac.userMessage!!.substringBefore(SAW_AND_DID))
        val task = cc.userMessage!!.substringAfterLast("\n\n")
        assertTrue(ac.userMessage!!.endsWith("\n\n$task"), "the task line is the control's")
        assertTrue(ac.userMessage!!.contains("- Fort Henry — "), "and the feed is the plan")
        assertFalse(ac.userMessage!!.contains("Market Square") || ac.userMessage!!.contains("Pump House"))
        assertEquals(menuListings, ac.menu, "the menu field stays what the game fetched")
        assertEquals(listOf("Fort Henry", "Bella's Bistro", "Market Hall"), ac.pickedItems.map { it.name })
        assertTrue(ac.nearPins.isEmpty(), "no pin was fed")
        assertNull(cc.agentic)
    }

    @Test
    fun `the record carries the request every call the plan credits provenance and reserve`() = runTest {
        val planner = FakePlanner()
        val a = play(this, armRailsNamed("agentic-day")!!, planner)
        val rec = a.records.single().openerCell!!.agentic!!
        val req = planner.requests.single()
        assertEquals(req, rec.request)
        assertEquals(JitteredCoord(44.23, -76.48), JitteredCoord(req.lat, req.lng), "the pin is the game's jittered coordinate")
        assertEquals("Kingston, Ontario, Canada", req.whereText, "the game's own geocode, town then scored label")
        assertEquals("- Light rain\n- Overcast over the day", req.weatherText)
        assertEquals("2026-12-02", req.localDate)
        assertEquals(PLANNER_TOOLS, req.tools)
        assertEquals(PLANNER_CAP, req.cap)
        assertEquals(stableSeedFor("Kingston"), req.seed, "seeded with the writer's own seed")
        assertEquals(FakePlanner.CALLS, rec.calls)
        assertEquals(FakePlanner.STOPS, rec.plan)
        assertEquals(3, rec.searchCredits)
        assertEquals(1, rec.unprovenanced, "Market Hall is in no tool output")
        assertEquals(listOf(ReservePage(2, "https://example.com/reserve")), rec.clueReserve)
        assertTrue(a.json.single().contains("\"agentic\""), "serialised, not only computed (S125)")
    }

    @Test
    fun `a harness fault ends the batch and keeps the calls that hit it`() = runTest {
        val planner = FakePlanner(error = "HARNESS FAULT — TAVILY_API_KEY not set")
        val a = play(this, armRailsNamed("agentic-day")!!, planner, games = 2)
        assertEquals(Phase.ERROR, a.session.state.value.phase)
        assertTrue(a.session.state.value.loadingDetail!!.startsWith("HARNESS FAULT"))
        assertEquals(1, planner.requests.size, "the second game never ran")
        assertTrue(a.records.isEmpty())
        val failure = a.failures.single()
        assertEquals(FakePlanner.CALLS, failure.agentic!!.calls)
    }

    @Test
    fun `a planner refusal loses that game only and is recorded with its queries`() = runTest {
        val planner = FakePlanner(error = "REFUSED — guardrail")
        val a = play(this, armRailsNamed("agentic-day")!!, planner, games = 2)
        assertEquals(Phase.BATCH_DONE, a.session.state.value.phase)
        assertEquals(2, planner.requests.size)
        assertEquals(2, a.failures.size)
        assertEquals("REFUSED — guardrail", a.failures.first().error)
        assertEquals(FakePlanner.CALLS, a.failures.first().agentic!!.calls)
    }

    @Test
    fun `a game lost in pass 2 still records its plan and its message`() = runTest {
        val a = play(this, armRailsNamed("agentic-day")!!, FakePlanner(), blankOpener = true)
        val failure = a.failures.single()
        assertEquals(FakePlanner.CALLS, failure.agentic!!.calls, "the plan that fed the lost game (S179 review)")
        assertTrue(failure.userMessage!!.contains("- Fort Henry — "))
    }

    @Test
    fun `the arm without a planner wired is a harness fault not a silent control`() = runTest {
        val a = play(this, armRailsNamed("agentic-day")!!, planner = null)
        assertEquals(Phase.ERROR, a.session.state.value.phase)
        assertTrue(a.failures.single().error.contains("no day planner wired"))
    }

    // ── S182: the research pass ──────────────────────────────────────────────────────────────────

    @Test
    fun `the research prompt is the plan's sentence with the stop and the town`() {
        assertEquals(
            "You're going to Fort Henry in Kingston today. Find out what there is to do, see, eat or buy there.",
            researchUserPrompt("Fort Henry", "Kingston"),
        )
        val r = ResearchRequest(stop = "Fort Henry", town = "Kingston", seed = 5)
        assertEquals(RESEARCH_SYSTEM, r.system)
        assertEquals(researchUserPrompt("Fort Henry", "Kingston"), r.user)
        assertEquals(PLANNER_CAP, r.cap, "pass 1's cap travels: the same window and the same job (S112)")
    }

    @Test
    fun `research is told the town and a pin with none the region`() {
        assertEquals("Kingston", researchTown("Kingston", "Ontario, Canada"))
        assertEquals("Ta'izz Governorate, Yemen", researchTown(null, "Ta'izz Governorate, Yemen"))
        assertEquals("Ta'izz Governorate, Yemen", researchTown(" ", "Ta'izz Governorate, Yemen"))
        assertNull(researchTown(null, null))
    }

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

    // ── S183: one research loop for the game and plan-spike ──────────────────────────────────────
    private fun plannedRecord(seed: Int, vararg stops: String) = AgenticRecord(
        request = PlannerRequest(1.0, 2.0, null, null, null, user = "", seed = seed),
        calls = emptyList(),
        plan = stops.map { PlannedStop(it, "go") },
    )

    @Test
    fun `the research loop asks every stop in order with the town and seeds off pass 1`() = runTest {
        val asked = mutableListOf<ResearchRequest>()
        val r = researchPlannedStops(plannedRecord(100, "Fort Henry", "Market Square"), "Kingston", { req ->
            asked += req; rOut("${req.stop} has a gift shop.", "${req.stop} gift shop page.").copy(searchCredits = 1)
        })
        assertEquals(listOf("Fort Henry", "Market Square"), asked.map { it.stop })
        assertEquals(listOf(101, 102), asked.map { it.seed })
        assertTrue(asked.all { it.town == "Kingston" })
        assertEquals(2, r.research.size)
        assertEquals(2, r.researchCredits)
        assertNull(r.error)
    }

    @Test
    fun `no town researches the area and a harness fault stops the loop keeping what ran`() = runTest {
        val asked = mutableListOf<ResearchRequest>()
        val r = researchPlannedStops(plannedRecord(1, "A Place", "B Place", "C Place"), null, { req ->
            asked += req
            if (asked.size == 2) rOut(null, error = "$HARNESS_FAULT — the batch's credit ceiling (5) is spent (5)") else rOut("Fine notes here.", "x")
        })
        assertEquals("the area", asked.first().town)
        assertEquals(2, asked.size, "the third stop is never asked")
        assertEquals(2, r.research.size)
        assertTrue(r.research.last().harnessFault)
        assertTrue(r.error!!.startsWith(HARNESS_FAULT))
    }

    @Test
    fun `a refused session leaves its stop unnoted and the loop goes on`() = runTest {
        val r = researchPlannedStops(plannedRecord(1, "A Place", "B Place"), "Town", { req ->
            if (req.stop == "A Place") rOut(null, error = "REFUSED — guardrail violation") else rOut("Fine notes here.", "x")
        })
        assertEquals(2, r.research.size)
        assertEquals(1, r.unnoted)
        assertNull(r.error)
    }

    // ── S183: the hit counter (§1h step 2) ───────────────────────────────────────────────────────
    private fun ws(out: String, credits: Int? = 1) = PlannerToolCall("web_search", """{"query":"q"}""", out, credits = credits)
    private fun fx(out: String) = PlannerToolCall("fetch", """{"url":"https://example.com"}""", out)

    @Test
    fun `every lookup lands in one class and where and weather are not lookups`() {
        val calls = listOf(
            where,
            ws("- Fort Henry\n  https://x\n  Fort Henry is a fort."),         // fed
            ws("- Kingston Penitentiary\n  https://y\n  A prison tour."),    // unused
            ws("Nothing found."),                                               // empty (Tavily still charged)
            fx("The page could not be fetched (HTTP 404)."),                   // failed
            fx("\r\n \r\n"),                                                    // empty: whitespace only
            fx(PLANNER_CAP_TEXT),                                               // capped
            ws(PLANNER_CAP_TEXT, credits = null),                               // capped, never paid
        )
        val h = planHits(calls, listOf(PlannedStop("Fort Henry", "see it")), "Kingston, Ontario, Canada")
        assertEquals(
            listOf(null, LookupHit.FED, LookupHit.UNUSED, LookupHit.EMPTY, LookupHit.FAILED, LookupHit.EMPTY, LookupHit.CAPPED, LookupHit.CAPPED),
            h.perCall,
        )
        assertEquals(5, h.sent)
        assertEquals(0.2, h.hitRate)
        assertEquals(3, h.paidSearches, "a capped search spent nothing, so it is not paid")
        assertEquals(1, h.paidSearchesFed)
    }

    @Test
    fun `a harness fault and a replay miss are failures and an empty section is empty`() {
        val calls = listOf(
            ws("$HARNESS_FAULT — search HTTP 429", credits = null),
            fx("No answer for that lookup."),
            PlannerToolCall("read", "{}", "That section is empty."),
        )
        assertEquals(
            listOf<LookupHit?>(LookupHit.FAILED, LookupHit.FAILED, LookupHit.EMPTY),
            planHits(calls, listOf(PlannedStop("Fort Henry", "go")), null).perCall,
        )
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
    fun `a record written before the counter decodes with no hits and no research has no research hits`() {
        val rec = agenticRecord(
            PlannerRequest(1.0, 2.0, null, null, null, user = "", seed = 1),
            PlannerOutcome(listOf(PlannedStop("Fort Henry", "go")), null, emptyList()),
        )
        val old = Json.parseToJsonElement(BatchJson.encodeToString(AgenticRecord.serializer(), rec)).jsonObject
            .let { kotlinx.serialization.json.JsonObject(it - "hits" - "research_hits") }
        val back = BatchJson.decodeFromJsonElement(AgenticRecord.serializer(), old)
        assertNull(back.hits)
        assertNull(rec.researchHits)
        assertNull(rec.withResearch(emptyList()).researchHits)
    }

    @Test
    fun `a stop where already named feeds nothing and a found one does`() {
        val calls = listOf(ws("- Liepāja\n  https://x\n  Liepāja is a city with a beach."))
        val plan = listOf(PlannedStop("Liepāja", "walk"), PlannedStop("Karosta Prison", "tour"))
        assertEquals(LookupHit.UNUSED, planHits(calls, plan, "Liepaja, Latvia").perCall.single(), "diacritics fold: Liepaja names Liepāja")
        assertEquals(LookupHit.FED, planHits(calls, plan, "Latvia").perCall.single(), "found, not handed, when where named only the country")
        assertEquals(LookupHit.FED, planHits(calls, plan, null).perCall.single())
    }

    @Test
    fun `a lost plan used nothing and an empty record has no rate`() {
        val h = planHits(listOf(ws("- Fort Henry\n  https://x\n  A fort.")), null, null)
        assertEquals(listOf<LookupHit?>(LookupHit.UNUSED), h.perCall)
        assertEquals(0.0, h.hitRate)
        val none = planHits(listOf(where), listOf(PlannedStop("Fort Henry", "go")), null)
        assertNull(none.hitRate, "nothing sent is no rate, never zero")
        assertNull(none.paidHitRate)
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
    fun `the counters are serialised on the record and summed over research`() = runTest {
        val rec = agenticRecord(
            PlannerRequest(1.0, 2.0, null, "Kingston, Ontario, Canada", null, user = "", seed = 1),
            PlannerOutcome(listOf(PlannedStop("Fort Henry", "go")), null, listOf(ws("- Fort Henry\n  https://x\n  A fort."))),
        )
        assertEquals(1, rec.hits!!.fed)
        val researched = researchPlannedStops(rec, "Kingston", { req ->
            rOut("${req.stop} has drills.", "${req.stop} drills page.").copy(calls = listOf(ws("- ${req.stop}\n  https://x\n  drills")))
        })
        assertEquals(1, researched.researchHits!!.fed)
        val json = Json.parseToJsonElement(BatchJson.encodeToString(AgenticRecord.serializer(), researched)).jsonObject
        val hits = json["hits"]!!.jsonObject
        assertEquals("1.0", hits["hit_rate"]!!.jsonPrimitive.content)
        assertEquals("[\"fed\"]", hits["per_call"].toString())
        assertEquals("1", json["research_hits"]!!.jsonObject["fed"]!!.jsonPrimitive.content)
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

    @Test
    fun `found-out notes ride under the plan line and none is the S179 feed byte for byte`() {
        val withNotes = planned.mapIndexed { k, p -> if (k == 0) p.copy(foundOut = "The fort has evening drills.") else p }
        val arm = buildItineraryUserMessage(withNotes.map { it.listing }, ctx, LIVE, task = "TASK", plannedStops = withNotes)
        assertTrue(
            arm.contains(
                "- Fort Henry — Fort Henry was built in 1832.\n    · ${PLANNED_WHAT_PREFIX}see the fort\n" +
                    "    · ${FOUND_OUT_PREFIX}The fort has evening drills.\n- Café du Monde\n    · ${PLANNED_WHAT_PREFIX}have a beignet\n",
            ),
        )
        assertEquals(
            buildItineraryUserMessage(planned.map { it.listing }, ctx, LIVE, task = "TASK", plannedStops = planned),
            buildItineraryUserMessage(planned.map { it.listing }, ctx, LIVE, task = "TASK", plannedStops = planned.map { it.copy(foundOut = null) }),
        )
    }

    @Test
    fun `the research arm is the agentic arm plus one switch and is OFF everywhere else`() {
        val agentic = armRailsNamed("agentic-day")!!
        val arm = armRailsNamed("agentic-day-research")!!
        assertEquals(agentic, arm.copy(agenticResearch = false))
        assertTrue(arm.label.endsWith(" agentic research"))
        listOf(ArmRails.APPLE_DEFAULT, ArmRails.DEFAULT, ArmRails.BASELINE, agentic).forEach { assertFalse(it.agenticResearch) }
        assertFalse(armRailsFor(ModelRoute.APPLE, null)!!.agenticResearch)
    }

    @Test
    fun `research runs once per stop in order with the town and derived seeds and its notes reach the feed`() = runTest {
        val researcher = FakeResearcher(refuse = "Market Hall")
        val a = play(this, armRailsNamed("agentic-day-research")!!, FakePlanner(), researcher = researcher)
        val reqs = researcher.requests
        assertEquals(FakePlanner.STOPS.map { it.name }, reqs.map { it.stop }, "sequential, in the plan's order")
        assertTrue(reqs.all { it.town == "Kingston" }, "the zoom-10 locality")
        val seed = stableSeedFor("Kingston")
        assertEquals(listOf(seed + 1, seed + 2, seed + 3), reqs.map { it.seed })
        val cell = a.records.single().openerCell!!
        val rec = cell.agentic!!
        assertEquals(3, rec.research.size)
        assertEquals(1, rec.unnoted, "the refused stop is counted")
        assertEquals(2, rec.researchCredits)
        assertEquals(3, rec.searchCredits, "pass 1's credits stay pass 1's")
        assertEquals(0, rec.uncleared, "Market Hall is uncleared by pass 1 but cleared by its own research outputs")
        assertEquals(1, rec.inventedInNotes, "Bella's notes name a café no output has")
        assertTrue(cell.userMessage!!.contains("    · ${FOUND_OUT_PREFIX}Fort Henry has evening drills."))
        assertFalse(cell.userMessage!!.contains("Market Hall has stalls"), "a refused session feeds nothing")
        assertTrue(a.json.single().contains("\"research\""), "serialised, not only computed (S125)")
    }

    @Test
    fun `the agentic arm without the switch never researches and leaves uncleared uncomputed`() = runTest {
        val researcher = FakeResearcher()
        val a = play(this, armRailsNamed("agentic-day")!!, FakePlanner(), researcher = researcher)
        assertTrue(researcher.requests.isEmpty())
        val rec = a.records.single().openerCell!!.agentic!!
        assertTrue(rec.research.isEmpty())
        assertNull(rec.uncleared, "not computed, never 'all cleared' (S182 review)")
        assertEquals(1, rec.unprovenanced)
    }

    @Test
    fun `a research harness fault keeps every session run before it`() = runTest {
        val researcher = FakeResearcher(faultAt = "Bella's Bistro")
        val a = play(this, armRailsNamed("agentic-day-research")!!, FakePlanner(), researcher = researcher)
        assertEquals(Phase.ERROR, a.session.state.value.phase)
        val rec = a.failures.single().agentic!!
        assertEquals(listOf("Fort Henry", "Bella's Bistro"), rec.research.map { it.request.stop })
        assertEquals(1, rec.researchCredits, "stop 1's credit is still counted")
    }

    @Test
    fun `a research harness fault ends the batch`() = runTest {
        val researcher = FakeResearcher(fault = "HARNESS FAULT — search HTTP 429")
        val a = play(this, armRailsNamed("agentic-day-research")!!, FakePlanner(), games = 2, researcher = researcher)
        assertEquals(Phase.ERROR, a.session.state.value.phase)
        assertEquals(1, researcher.requests.size, "nothing after the fault ran")
        assertEquals("HARNESS FAULT — search HTTP 429", a.failures.single().agentic!!.error)
    }

    @Test
    fun `the research arm without a researcher wired is a harness fault`() = runTest {
        val a = play(this, armRailsNamed("agentic-day-research")!!, FakePlanner())
        assertEquals(Phase.ERROR, a.session.state.value.phase)
        assertTrue(a.failures.single().error.contains("no stop researcher wired"))
    }

    // ── S182: replay of pass 1 ───────────────────────────────────────────────────────────────────

    private fun recorded(plan: List<PlannedStop> = FakePlanner.STOPS): AgenticRecord {
        val request = PlannerRequest(44.0, -76.0, "2026-12-01", "Kingston, Ontario, Canada", "- Sunny", user = "recorded line", seed = 42)
        // Built the way the paired batch built it, so its stops are the ones a faithful replay recomputes.
        return agenticRecord(request, PlannerOutcome(plan, null, FakePlanner.CALLS))
    }

    @Test
    fun `a replayed pass 1 sends the recorded request with its calls`() = runTest {
        val planner = FakePlanner()
        val rec = recorded()
        val a = play(this, armRailsNamed("agentic-day-research")!!, planner, researcher = FakeResearcher(), planReplay = { rec.takeIf { _ -> it == "Kingston" } })
        val sent = planner.requests.single()
        assertEquals(rec.request, sent.copy(replay = null), "the recorded request, not one rebuilt (seed, where, weather, line)")
        assertEquals(FakePlanner.CALLS, sent.replay)
        val out = a.records.single().openerCell!!.agentic!!
        assertTrue(out.replayedPlan)
        assertEquals(42 + 1, out.research.first().request.seed, "research seeds derive from the replayed pass 1")
    }

    @Test
    fun `the replay transcript is not serialised into the request`() {
        val r = request().copy(replay = FakePlanner.CALLS)
        val json = Json.encodeToString(PlannerRequest.serializer(), r)
        assertFalse(json.contains("replay"))
        assertEquals(request(), Json.decodeFromString(PlannerRequest.serializer(), json))
    }

    @Test
    fun `a replay that does not reproduce the plan loses the game and the batch goes on`() = runTest {
        val rec = recorded(plan = listOf(PlannedStop("Somewhere Else", "x")))
        val a = play(this, armRailsNamed("agentic-day-research")!!, FakePlanner(), games = 2, researcher = FakeResearcher(), planReplay = { rec })
        assertEquals(Phase.BATCH_DONE, a.session.state.value.phase)
        assertEquals(2, a.failures.size)
        assertTrue(a.failures.first().error.startsWith(REPLAY_MISMATCH), a.failures.first().error)
    }

    @Test
    fun `a replay with a missed lookup or different fed text is a mismatch even when the names agree`() = runTest {
        val misses = play(this, armRailsNamed("agentic-day-research")!!, FakePlanner(replayMisses = 1), researcher = FakeResearcher(), planReplay = { recorded() })
        assertTrue(misses.failures.single().error.startsWith("$REPLAY_MISMATCH — 1 lookup"), misses.failures.single().error)
        // The recorded stops were fed from a page that said something else; the replay's names match and its text does not.
        val rec = recorded().let { it.copy(stops = agenticRecord(it.request, PlannerOutcome(FakePlanner.STOPS, null, FakePlanner.CALLS)).stops.map { s -> s.copy(fedText = "other") }) }
        val text = play(this, armRailsNamed("agentic-day-research")!!, FakePlanner(), researcher = FakeResearcher(), planReplay = { rec })
        assertTrue(text.failures.single().error.contains("fed different text"), text.failures.single().error)
    }

    @Test
    fun `an anchor with no recorded plan is a lost game named as such`() = runTest {
        val a = play(this, armRailsNamed("agentic-day-research")!!, FakePlanner(), researcher = FakeResearcher(), planReplay = { null })
        assertEquals(Phase.BATCH_DONE, a.session.state.value.phase)
        assertTrue(a.failures.single().error.startsWith(NO_RECORDED_PLAN))
    }

    @Test
    fun `a town lookup that fails once is asked again and the day is planned with the town`() = runTest {
        val planner = FakePlanner()
        val a = play(this, armRailsNamed("agentic-day")!!, planner, whereFails = 1)
        assertTrue(a.failures.isEmpty(), a.failures.toString())
        assertEquals("Kingston, Ontario, Canada", planner.requests.single().whereText)
    }

    @Test
    fun `a town lookup that fails twice loses the game named and never plans from the region`() = runTest {
        val planner = FakePlanner()
        val a = play(this, armRailsNamed("agentic-day")!!, planner, whereFails = 2)
        assertEquals(Phase.BATCH_DONE, a.session.state.value.phase)
        assertTrue(a.failures.single().error.startsWith(WHERE_LOOKUP_FAILED), a.failures.toString())
        assertTrue(planner.requests.isEmpty(), "no plan from a failed lookup")
    }

    private class FakeResearcher(
        private val refuse: String? = null,
        private val fault: String? = null,
        private val faultAt: String? = null,
    ) : StopResearcher {
        val requests = mutableListOf<ResearchRequest>()
        override suspend fun research(request: ResearchRequest): ResearchOutcome {
            requests += request
            if (fault != null) return ResearchOutcome(null, fault, emptyList())
            if (request.stop == faultAt) return ResearchOutcome(null, "HARNESS FAULT — search HTTP 429", emptyList())
            if (request.stop == refuse) {
                return ResearchOutcome(null, "REFUSED — guardrail violation", listOf(PlannerToolCall("web_search", "{}", "- ${request.stop}\n  https://x\n  ${request.stop} has stalls.", i = 0, credits = 1)), searchCredits = 1)
            }
            val notes = when (request.stop) {
                "Fort Henry" -> "Fort Henry has evening drills."
                else -> "${request.stop} serves pierogi. Next door is Café Nowhere."
            }
            return ResearchOutcome(
                notes, null,
                listOf(PlannerToolCall("web_search", "{}", "- ${request.stop}\n  https://x\n  ${request.stop} serves pierogi.", i = 0, credits = if (request.stop == "Fort Henry") 1 else 0)),
                searchCredits = if (request.stop == "Fort Henry") 1 else 0,
            )
        }
    }

    // ── fakes ────────────────────────────────────────────────────────────────────────────────────

    private class FakePlanner(private val error: String? = null, private val replayMisses: Int = 0) : DayPlanner {
        val requests = mutableListOf<PlannerRequest>()
        override suspend fun plan(request: PlannerRequest): PlannerOutcome {
            requests += request
            return if (error != null) PlannerOutcome(null, error, CALLS)
            else PlannerOutcome(STOPS, null, CALLS, searchCredits = 3, rawText = "{}", replayMisses = replayMisses)
        }

        companion object {
            val STOPS = listOf(
                PlannedStop("Fort Henry", "see the fort"),
                PlannedStop("Bella's Bistro", "eat pierogi"),
                PlannedStop("Market Hall", "browse"),
            )
            val CALLS = listOf(
                PlannerToolCall("where", "{}", "Kingston, Ontario, Canada", i = 0),
                PlannerToolCall(
                    "web_search", """{"query":"Kingston, Ontario, Canada"}""",
                    "- Kingston guide\n  https://example.com/k\n  Bella's Bistro serves pierogi by the water.", i = 1, credits = 1,
                ),
                PlannerToolCall("fetch", """{"url":"https://example.com/reserve"}""", "Unrelated text about another town entirely.", i = 2),
                PlannerToolCall("fetch", """{"url":"https://example.com/fort"}""", "Fort Henry guards the harbour above the town.", i = 3),
            )
        }
    }

    /** Names every fed item it can see, so the viability gate passes on either arm. */
    private class EchoNarrator(private val blank: Boolean = false) : PlaceNarrator {
        override val modelName = "fake"
        override val backend = "test"
        override suspend fun opener(system: String, user: String, seed: Int): NarratorResult {
            if (blank) return NarratorResult("", 1, 1.0)
            val names = user.lineSequence().filter { it.startsWith("- ") }
                .map { it.removePrefix("- ").substringBefore(" — ") }.toList()
            return NarratorResult("I went to ${names.joinToString(" and then to ")}. It was a good day.", 1, 1.0)
        }
        override suspend fun verdict(system: String, user: String, seed: Int) = NarratorResult("Not quite.", 1, 1.0)
        override suspend fun clue(system: String, user: String, seed: Int) = NarratorResult("I saw a thing.", 1, 1.0)
        override fun cancel() = Unit
    }

    private val menuListings = listOf(
        Listing("Market Square", WikiSection.SEE, "The square."),
        Listing("Pump House Steam Museum", WikiSection.SEE, "Engines."),
        Listing("Chez Piggy", WikiSection.EAT, "Food."),
    )

    private class Played(
        val session: GameSession,
        val json: List<String>,
        val blobs: Map<String, String>,
    ) {
        val records get() = json.map { BatchJson.decodeFromString(GameSessionRecord.serializer(), it) }
        val failures: List<BatchFailure>
            get() = blobs["batch-failures.json"]?.let { BatchJson.decodeFromString(ListSerializer(BatchFailure.serializer()), it) }.orEmpty()
    }

    private fun play(
        scope: kotlinx.coroutines.test.TestScope,
        rails: ArmRails,
        planner: DayPlanner?,
        games: Int = 1,
        blankOpener: Boolean = false,
        researcher: StopResearcher? = null,
        planReplay: ((String) -> AgenticRecord?)? = null,
        whereFails: Int = 0,
    ): Played {
        var whereFailed = 0
        val json = mutableListOf<String>()
        val blobs = mutableMapOf<String, String>()
        val sink = object : RecordSink {
            override fun write(record: GameSessionRecord): String? {
                json += BatchJson.encodeToString(GameSessionRecord.serializer(), record); return record.sessionId
            }
            override fun writeBlob(name: String, text: String): Boolean { blobs[name] = text; return true }
            override fun readBlob(name: String): String? = blobs[name]
        }
        val coord = JitteredCoord(44.23, -76.48)
        val session = GameSession(
            narrator = EchoNarrator(blankOpener),
            menuFetchSource = object : MenuFetchSource {
                override suspend fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch =
                    MenuFetch.Success(attempt = 1, coord = coord, query = "", rawExcerpt = "", elementCount = 3, menu = menuListings)
            },
            appScope = scope,
            recorder = sink,
            itineraryContext = { _, _ ->
                ItineraryContext(
                    PlaceContext(country = "Canada", language = "English"), null, LIVE,
                    nearPins = listOf(NearPin("Q9", "museum", "Pump House", "Pump House", 50, 1.0, "a museum")),
                )
            },
            anchorPicker = object : AnchorPicker {
                override suspend fun pick(avoidLabel: String?) = Anchor("Kingston", 44.23, -76.48, 1.0)
            },
            reverseGeocode = { _, _, zoom ->
                // S183 — the first [whereFails] lookups at the planner's zoom time out, as Nominatim's did in the look.
                if (zoom == PLANNER_WHERE_ZOOM && whereFailed < whereFails) { whereFailed++; error("Request timeout has expired") }
                // S181 — the town only at the planner's zoom: zoom 8 matches the county and names no town.
                if (zoom == PLANNER_WHERE_ZOOM) GeoLookup("Ontario, Canada", "ca", "Ontario", locality = "Kingston")
                else GeoLookup("Ontario, Canada", "ca", "Ontario")
            },
            armRails = rails,
            dayPlanner = planner,
            stopResearcher = researcher,
            planReplay = planReplay,
        )
        session.runLadderBatch(count = games)
        scope.advanceUntilIdle()
        return Played(session, json, blobs)
    }

    private fun request() = PlannerRequest(0.0, 0.0, null, null, null, user = "u", seed = 1)

    private companion object {
        val LIVE = LiveFacts("2026-12-02", "Light rain", "Overcast", 4.0, 1.0, 6.0, 2.0, 10.0)
    }
}
