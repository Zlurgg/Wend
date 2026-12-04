package uk.co.zlurgg.game

import kotlinx.serialization.json.Json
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
                "three stops, one of them somewhere to eat or drink.",
            plannerUserPrompt(43.26, -2.93, "2026-12-02"),
        )
        assertEquals(
            "Plan me a day out at 1.5, 2.5 for today: three stops, one of them somewhere to eat or drink.",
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

    // ── fakes ────────────────────────────────────────────────────────────────────────────────────

    private class FakePlanner(private val error: String? = null) : DayPlanner {
        val requests = mutableListOf<PlannerRequest>()
        override suspend fun plan(request: PlannerRequest): PlannerOutcome {
            requests += request
            return if (error != null) PlannerOutcome(null, error, CALLS)
            else PlannerOutcome(STOPS, null, CALLS, searchCredits = 3, rawText = "{}")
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
    ): Played {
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
                // S181 — the town only at the planner's zoom: zoom 8 matches the county and names no town.
                if (zoom == PLANNER_WHERE_ZOOM) GeoLookup("Ontario, Canada", "ca", "Ontario", locality = "Kingston")
                else GeoLookup("Ontario, Canada", "ca", "Ontario")
            },
            armRails = rails,
            dayPlanner = planner,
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
