package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.AnchorPicker
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.harness.Center
import uk.co.zlurgg.harness.FoodPlace
import uk.co.zlurgg.harness.GeoLookup
import uk.co.zlurgg.harness.ItineraryContext
import uk.co.zlurgg.harness.LiveFacts
import uk.co.zlurgg.harness.MenuFetch
import uk.co.zlurgg.harness.MenuFetchSource
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.OpenPin
import uk.co.zlurgg.harness.OsmElement
import uk.co.zlurgg.harness.PlaceContext
import uk.co.zlurgg.harness.Settlement
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.harness.WikivoyageClient
import uk.co.zlurgg.harness.WikivoyagePrimaryFetcher
import uk.co.zlurgg.harness.countryOf
import uk.co.zlurgg.harness.foodPlaces
import uk.co.zlurgg.harness.latinName
import uk.co.zlurgg.harness.nearestSettlement
import uk.co.zlurgg.harness.openAnchor
import uk.co.zlurgg.harness.wktPoint
import uk.co.zlurgg.narrator.NarratorResult
import uk.co.zlurgg.narrator.PlaceNarrator

/**
 * S187 — **the `agentic-open` arm, built OFF** (`docs/plans/agentic-open.md`). The kickoff's list: the 5 km cut, the OSM
 * name join, the food fallback, the settlement answer and its rejection. Then the pickers from one function, no plan line
 * on either, a coverage pin's game off the wiki end to end, and the shared data frozen for the second variant.
 */
class OpenDayTest {

    // ── the settlement (decisions 1 and 4) ───────────────────────────────────────────────────────

    @Test
    fun `the answer is the nearest named settlement within reach not the largest`() {
        val els = listOf(
            place(1, "city", "Big City", 44.30, -76.48),                 // ~7.8 km
            place(2, "hamlet", "Little Hamlet", 44.235, -76.48),          // ~0.6 km
            place(3, "village", null, 44.231, -76.48),                    // unnamed: never an answer
            OsmElement("node", 4, 44.2301, -76.48, tags = mapOf("place" to "locality", "name" to "A Field")), // not a settlement
            OsmElement("area", 5, tags = mapOf("admin_level" to "2", "boundary" to "administrative", "name" to "Kanada", "name:en" to "Canada")),
        )
        val s = nearestSettlement(els, 44.23, -76.48)!!
        assertEquals("Little Hamlet", s.name)
        assertEquals("hamlet", s.place, "the band is OSM's own place= (decision 4)")
        assertEquals("Canada", countryOf(els), "English name first")
    }

    @Test
    fun `no settlement within reach rejects the pin`() {
        assertNull(nearestSettlement(listOf(place(1, "town", "Far Town", 44.50, -76.48)), 44.23, -76.48), "~30 km is past the reach")
        assertNull(nearestSettlement(emptyList(), 0.0, 0.0))
    }

    @Test
    fun `a coverage anchor is the settlement carrying where the pin fell`() {
        val a = openAnchor(Settlement("Little Hamlet", "hamlet", 44.235, -76.48, 2, "Q42", 0.6), 44.23, -76.48, "pin1 (Ontario, Canada)", "Canada")
        assertEquals("Little Hamlet", a.label)
        assertEquals(44.235, a.lat)
        assertNull(a.resolvedTitle, "no Wikivoyage title, ever")
        assertEquals(OpenPin(44.23, -76.48, "pin1 (Ontario, Canada)", "hamlet", 2, "Q42", "Canada", 0.6), a.open)
        val round = BatchJson.decodeFromString(ListSerializer(Anchor.serializer()), BatchJson.encodeToString(ListSerializer(Anchor.serializer()), listOf(a)))
        assertEquals(a, round.single(), "it survives ab-anchors.json")
    }

    @Test
    fun `a settlement is named in Latin script when OSM stores one and never transliterated by us`() {
        assertEquals("Xifei", latinName(mapOf("name" to "溪沸", "name:zh-Latn-pinyin" to "Xifei")))
        assertEquals("Brook", latinName(mapOf("name" to "溪沸", "name:en" to "Brook", "name:zh-Latn-pinyin" to "Xifei")))
        assertEquals("溪沸", latinName(mapOf("name" to "溪沸")), "OSM's or none")
        val els = listOf(OsmElement("node", 1, 30.77, 116.26, tags = mapOf("place" to "village", "name" to "溪沸", "name:zh-Latn-pinyin" to "Xifei")))
        assertEquals("Xifei", nearestSettlement(els, 30.76, 116.26)!!.name)
    }

    // ── the 5 km cut (decision 2) ────────────────────────────────────────────────────────────────

    @Test
    fun `sights and food past 5 km are cut`() {
        val kept = withinOpenRadius(SIGHTS + FAR_SIGHT, 44.23, -76.48)
        assertEquals(SIGHTS.map { it.label }, kept.map { it.label })
        val noCoord = FAR_SIGHT.copy(lat = null, lng = null)
        assertTrue(withinOpenRadius(listOf(noCoord), 44.23, -76.48).isEmpty(), "with no coordinates the query's own km decides")
        val food = foodPlaces(FOOD + FAR_FOOD, 44.23, -76.48)
        assertFalse(food.any { it.name == "Far Diner" })
        assertEquals(listOf("Tim Hortons", "Chez Piggy", "Pan Chancho"), food.map { it.name }, "nearest first")
        assertEquals("bakery", food.last().kind, "shop=bakery is a food place")
    }

    @Test
    fun `a way is placed at its centre and an unnamed or non-food element is not a food place`() {
        val els = listOf(
            OsmElement("way", 10, center = Center(44.231, -76.48), tags = mapOf("amenity" to "pub", "name" to "The Toucan")),
            OsmElement("node", 11, 44.231, -76.48, tags = mapOf("amenity" to "restaurant")),
            OsmElement("node", 12, 44.231, -76.48, tags = mapOf("amenity" to "bank", "name" to "A Bank")),
        )
        assertEquals(listOf("The Toucan"), foodPlaces(els, 44.23, -76.48).map { it.name })
    }

    @Test
    fun `a WKT point reads as longitude then latitude`() {
        assertEquals(2.29 to 48.85, wktPoint("Point(2.29 48.85)"))
        assertNull(wktPoint("nonsense"))
    }

    // ── the OSM name join and the food fallback (decision 3) ─────────────────────────────────────

    @Test
    fun `the research pick joins the OSM place the notes name first`() {
        val places = foodPlaces(FOOD, 44.23, -76.48)
        val m = matchFood("Try Pan Chancho for bread, but locals love Chez Piggy.", places, listOf("Kingston"))!!
        assertEquals("Pan Chancho", m.place.name, "the first named, not the nearest")
        assertFalse(m.byWord)
        val w = matchFood("The duck is best at Piggy in the old stable.", places, listOf("Kingston"))!!
        assertEquals("Chez Piggy", w.place.name)
        assertEquals("Piggy", w.phrase)
        assertTrue(w.byWord)
    }

    @Test
    fun `one shared word never joins`() {
        val places = listOf(FoodPlace("Balance Vegetarian Shop and Tea Room", "cafe", 49.49, -119.59, 0.3, 1))
        val notes = "I found The Book Shop, a well-loved local spot in Penticton, Canada. The restaurant at Poplar Grove Winery is recommended."
        assertNull(matchFood(notes, places, listOf("Penticton", "Canada")), "the S187 smoke's false join")
    }

    @Test
    fun `a town word or a food-kind word never joins on its own`() {
        val places = listOf(
            FoodPlace("Kingston Brewing Company", "pub", 44.231, -76.48, 0.1, 1),
            FoodPlace("Golden Cafe", "cafe", 44.231, -76.48, 0.1, 2),
        )
        assertNull(matchFood("Kingston has a famous cafe scene.", places, listOf("Kingston")))
        assertEquals("Golden Cafe", matchFood("The Golden is a classic.", places, listOf("Kingston"))!!.place.name)
    }

    @Test
    fun `a name made only of kind words never joins and a name only in a debris sentence does not join`() {
        val places = listOf(FoodPlace("Pub", "pub", 44.231, -76.48, 0.1, 1), FoodPlace("Chez Piggy", "restaurant", 44.231, -76.48, 0.2, 2))
        assertNull(matchFood("We went to the pub after.", places, emptyList()))
        assertNull(matchFood("It is a good place to eat.", listOf(FoodPlace("a", "cafe", 19.43, -99.13, 0.1, 9)), emptyList()), "the S187 batch's Mexico City join")
        val (food, _) = openFood(research("Dinner is easy here. Call Chez Piggy on +1 613 549 7673 to book."), FOOD, 44.23, -76.48, listOf("Kingston"))
        assertEquals(FoodStatus.REJECTED, food.status, "the only naming sentence was debris")
    }

    @Test
    fun `research is told the country and every sights category dropped is a harness fault`() = runTest {
        val researcher = FoodResearcher()
        val d = fetchOpenDay(COVERAGE, "Canada", OpenFake(), researcher, 1) { PlannerFailure(AgenticRecord(PlannerRequest(0.0, 0.0, null, null, null, user = "", seed = 0), emptyList(), error = it)) }
        assertEquals("You're eating in Kingston, Canada today. Find a well-loved local place and what to order there.", researcher.requests.single().user)
        assertEquals(listOf("landform"), d.sightsDropped, "a dropped category is counted")
        val e = runCatching {
            fetchOpenDay(COVERAGE, "Canada", OpenFake(allDropped = true), FoodResearcher(), 1) { PlannerFailure(AgenticRecord(PlannerRequest(0.0, 0.0, null, null, null, user = "", seed = 0), emptyList(), error = it)) }
        }.exceptionOrNull() as PlannerFailure
        assertTrue(e.record.harnessFault, e.record.error)
    }

    @Test
    fun `a matched pick feeds its notes from the naming sentence debris dropped`() {
        val (food, _) = openFood(research(NOTES), FOOD, 44.23, -76.48, listOf("Kingston"))
        assertEquals(FoodStatus.MATCHED, food.status)
        assertEquals("Chez Piggy", food.place!!.name)
        assertEquals("Chez Piggy", food.matchedBy)
        assertTrue(food.fedText!!.startsWith("Chez Piggy is a restaurant"), food.fedText)
        assertFalse(food.fedText!!.contains("11:30"), "a clock time is debris (S179)")
        assertEquals(3, food.osmCount)
    }

    @Test
    fun `an unmatched pick is rejected and the nearest named place is fed by name`() {
        val (food, _) = openFood(research("Locals love Falafel Hakosem in Bnei Brak."), FOOD, 44.23, -76.48, listOf("Kingston"))
        assertEquals(FoodStatus.REJECTED, food.status)
        assertEquals("Tim Hortons", food.place!!.name, "the nearest")
        assertNull(food.fedText, "fed by name")
    }

    @Test
    fun `no notes falls back to the nearest and no OSM food leaves the day without one`() {
        val failed = stopResearch(ResearchRequest(OPEN_FOOD_STOP, "Kingston", seed = 1), ResearchOutcome(null, "refused", emptyList()))
        assertEquals(FoodStatus.NO_NOTES, openFood(failed, FOOD, 44.23, -76.48, emptyList()).first.status)
        assertEquals("Tim Hortons", openFood(failed, FOOD, 44.23, -76.48, emptyList()).first.place!!.name)
        val none = openFood(research(NOTES), FAR_FOOD, 44.23, -76.48, emptyList()).first
        assertEquals(FoodStatus.NONE, none.status)
        assertNull(none.place)
    }

    @Test
    fun `the food line is decision 3's and a parenthetical town reads as a comma`() {
        assertEquals(
            "You're eating in Sandwich, Massachusetts today. Find a well-loved local place and what to order there.",
            openFoodUserPrompt(openTown(Anchor("Sandwich (Massachusetts)", 41.75, -70.5, 0.0))),
        )
        assertEquals("Kingston", openTown(Anchor("Kingston", 0.0, 0.0, 0.0)))
    }

    // ── the pickers, from one function ───────────────────────────────────────────────────────────

    @Test
    fun `position reads the list top down and calls no model`() = runTest {
        val rec = planOpenDay(data(), OpenPicker.POSITION, "2026-12-11", 7, planner = null, replayed = false)
        val o = rec.open!!
        assertEquals(listOf("see1", "see2", "eat1"), o.stops.map { "${it.slot!!.block}${it.slot!!.position}" })
        assertEquals(listOf("wikipedia", "wikipedia", "research"), o.stops.map { it.source })
        assertEquals(listOf("Fort Henry", "Bellevue House", "Chez Piggy"), rec.stops.map { it.name })
        assertTrue(rec.stops.all { it.what.isEmpty() }, "no plan line")
        assertTrue(o.foodInDay)
        assertEquals(3, o.listSize)
    }

    @Test
    fun `position with no food stop takes the top three sights`() = runTest {
        val d = data().let { it.copy(food = OpenFood(FoodStatus.NONE)) }
        val rec = planOpenDay(d, OpenPicker.POSITION, null, 7, null, false)
        assertEquals(listOf("Fort Henry", "Bellevue House", "Murney Tower"), rec.stops.map { it.name })
        assertFalse(rec.open!!.foodInDay)
    }

    @Test
    fun `the planner gets the sights and the one food pick with no tools and feeds no plan line`() = runTest {
        val planner = OpenPlanner()
        val rec = planOpenDay(data(), OpenPicker.PLANNER, "2026-12-11", 7, planner, false)
        val req = planner.requests.single()
        assertEquals(LIST_TOOLS, req.tools)
        assertEquals(LIST_PLANNER_SYSTEM, req.system)
        assertTrue(req.user.contains("(Kingston, Canada)"), req.user)
        assertTrue(req.user.contains("- Fort Henry (tourist attraction), 1.6 km east"), req.user)
        assertTrue(req.user.contains("$LIST_EATS_HEADING\n- Chez Piggy (restaurant), "), req.user)
        assertFalse(req.user.contains("Tim Hortons"), "the food pick is the only place to eat")
        val o = rec.open!!
        assertEquals(listOf("see3", "eat1", "see1"), o.stops.map { "${it.slot!!.block}${it.slot!!.position}" })
        assertEquals("Watch the guard.", rec.plan!!.last().what, "the plan keeps the planner's what")
        assertTrue(rec.stops.all { it.what.isEmpty() }, "and nothing of it is fed")
    }

    @Test
    fun `an empty list never reaches the model and no plan loses the game`() = runTest {
        val empty = data().copy(sights = emptyList(), food = OpenFood(FoodStatus.NONE))
        val e = runCatching { planOpenDay(empty, OpenPicker.PLANNER, null, 7, OpenPlanner(), false) }.exceptionOrNull() as PlannerFailure
        assertTrue(e.record.error!!.startsWith("NO LIST"))
        val lost = runCatching { planOpenDay(data(), OpenPicker.PLANNER, null, 7, OpenPlanner(error = "refused"), false) }.exceptionOrNull() as PlannerFailure
        assertEquals("refused", lost.record.error)
        assertNotNull(lost.record.open)
    }

    @Test
    fun `the two variants are one arm differing by the picker alone OFF everywhere else`() {
        val p = armRailsNamed("agentic-open-planner")!!
        val q = armRailsNamed("agentic-open-position")!!
        assertEquals(p, q.copy(openPicker = OpenPicker.PLANNER))
        assertEquals(armRailsNamed("agentic-day"), p.copy(agenticOpen = false, openPicker = null))
        assertTrue(p.label.endsWith(" agentic open-planner"), p.label)
        listOf(ArmRails.APPLE_DEFAULT, ArmRails.DEFAULT, ArmRails.BASELINE, armRailsNamed("agentic-mapkit")!!).forEach { assertFalse(it.agenticOpen) }
    }

    @Test
    fun `a coverage menu is the sights then the nearest food under the ceiling`() {
        val d = data().copy(foodNearest = foodPlaces(FOOD, 44.23, -76.48))
        val menu = openMenu(d, 18)
        assertEquals(listOf("Fort Henry", "Bellevue House", "Murney Tower", "Tim Hortons", "Chez Piggy", "Pan Chancho"), menu.map { it.name })
        assertEquals(WikiSection.EAT, menu.last().type)
        assertEquals(4, openMenu(d, 4).size)
    }

    // ── the game ─────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `Wikivoyage never resolves a coverage pin`() = runTest {
        val f = WikivoyagePrimaryFetcher(WikivoyageClient(), liveFacts = null, nearPin = null)
        val menu = f(COVERAGE, 0)
        assertTrue(menu is MenuFetch.Failure && menu.message.contains("coverage pin"))
        val ctx = f.fetchItineraryContext(COVERAGE.copy(open = COVERAGE.open!!.copy(wikidata = null)))
        assertEquals("Canada", ctx.placeContext.country)
        assertNull(ctx.articleTitle)
    }

    @Test
    fun `a coverage game takes its menu from the open data and feeds the picked day`() = runTest {
        val a = play(this, armRailsNamed("agentic-open-position")!!, OpenFake(), anchors = listOf(COVERAGE))
        val cell = a.records.single().openerCell!!
        val rec = cell.agentic!!
        assertEquals(listOf("Fort Henry", "Bellevue House", "Chez Piggy"), rec.stops.map { it.name })
        assertFalse(rec.open!!.replayed)
        val msg = cell.userMessage!!
        assertTrue(msg.contains("- Chez Piggy — Chez Piggy is a restaurant"), msg)
        assertFalse(msg.contains(PLANNED_WHAT_PREFIX), "no plan line")
        assertTrue(a.blobs.containsKey(OPEN_DAY_FILE), "the shared data is frozen for the other variant")
    }

    @Test
    fun `the second variant replays the first's list food and research`() = runTest {
        val fetch = OpenFake()
        val researcher = FoodResearcher()
        val first = play(this, armRailsNamed("agentic-open-planner")!!, fetch, researcher, anchors = listOf(COVERAGE))
        val second = play(this, armRailsNamed("agentic-open-position")!!, fetch, researcher, anchors = listOf(COVERAGE), blobs = first.blobs)
        assertEquals(1, researcher.calls, "food research runs once per pin")
        assertEquals(1, fetch.foodCalls)
        val a = first.records.single().openerCell!!.agentic!!.open!!
        val b = second.records.single().openerCell!!.agentic!!.open!!
        assertTrue(b.replayed)
        assertEquals(a.data, b.data)
    }

    @Test
    fun `a failed food query is a harness fault and the batch stops`() = runTest {
        val a = play(this, armRailsNamed("agentic-open-position")!!, OpenFake(foodFails = true), anchors = listOf(COVERAGE, COVERAGE))
        assertEquals(Phase.ERROR, a.session.state.value.phase)
        assertTrue(a.failures.single().error.contains("food query failed"))
    }

    @Test
    fun `a coverage pin on an arm with no open data is a lost game never another place's menu`() = runTest {
        val a = play(this, armRailsNamed("agentic-day")!!, OpenFake(), anchors = listOf(COVERAGE))
        assertTrue(a.records.isEmpty())
        assertTrue(a.failures.single().error.contains("coverage pin"))
    }

    // ── fakes ────────────────────────────────────────────────────────────────────────────────────

    private class OpenFake(private val foodFails: Boolean = false, private val allDropped: Boolean = false) : OpenDataFetch {
        var foodCalls = 0
        override suspend fun sights(anchorLabel: String, lat: Double, lng: Double) =
            if (allDropped) SightsFetch(emptyList(), List(8) { "c$it" }) else SightsFetch(SIGHTS + FAR_SIGHT, listOf("landform"))
        override suspend fun food(lat: Double, lng: Double): List<OsmElement> {
            foodCalls++
            if (foodFails) error("HTTP 429")
            return FOOD + FAR_FOOD
        }
    }

    private class FoodResearcher : StopResearcher {
        var calls = 0
        val requests = mutableListOf<ResearchRequest>()
        override suspend fun research(request: ResearchRequest): ResearchOutcome {
            calls++
            requests += request
            return ResearchOutcome(NOTES, null, listOf(PlannerToolCall("web_search", "{}", NOTES)))
        }
    }

    private class OpenPlanner(private val error: String? = null) : DayPlanner {
        val requests = mutableListOf<PlannerRequest>()
        override suspend fun plan(request: PlannerRequest): PlannerOutcome {
            requests += request
            if (error != null) return PlannerOutcome(null, error, emptyList())
            return PlannerOutcome(
                listOf(PlannedStop("Murney Tower", "Climb it."), PlannedStop("Chez Piggy", "Lunch. It is 0.2 km away."), PlannedStop("Fort Henry", "Watch the guard.")),
                null, emptyList(), rawText = "{}",
            )
        }
    }

    private class EchoNarrator : PlaceNarrator {
        override val modelName = "fake"
        override val backend = "test"
        override suspend fun opener(system: String, user: String, seed: Int): NarratorResult {
            val names = user.lineSequence().filter { it.startsWith("- ") }.map { it.removePrefix("- ").substringBefore(" — ") }.toList()
            return NarratorResult("I went to ${names.joinToString(" and then to ")}. It was a good day.", 1, 1.0)
        }
        override suspend fun verdict(system: String, user: String, seed: Int) = NarratorResult("Not quite.", 1, 1.0)
        override suspend fun clue(system: String, user: String, seed: Int) = NarratorResult("I saw a thing.", 1, 1.0)
        override fun cancel() = Unit
    }

    private class Played(val session: GameSession, val json: List<String>, val blobs: MutableMap<String, String>) {
        val records get() = json.map { BatchJson.decodeFromString(GameSessionRecord.serializer(), it) }
        val failures: List<BatchFailure>
            get() = blobs["batch-failures.json"]?.let { BatchJson.decodeFromString(ListSerializer(BatchFailure.serializer()), it) }.orEmpty()
    }

    /** A batch over [anchors] as `wend-gen` runs one: the list as `ab-anchors.json`, so the freeze is on. */
    private fun play(
        scope: TestScope,
        rails: ArmRails,
        fetch: OpenDataFetch,
        researcher: StopResearcher = FoodResearcher(),
        anchors: List<Anchor>,
        blobs: MutableMap<String, String> = mutableMapOf(),
    ): Played {
        val json = mutableListOf<String>()
        val own = blobs.toMutableMap().apply {
            this["ab-anchors.json"] = BatchJson.encodeToString(ListSerializer(Anchor.serializer()), anchors)
            remove("batch-failures.json")
        }
        val sink = object : RecordSink {
            override fun write(record: GameSessionRecord): String? {
                json += BatchJson.encodeToString(GameSessionRecord.serializer(), record); return record.sessionId
            }
            override fun writeBlob(name: String, text: String): Boolean { own[name] = text; return true }
            override fun readBlob(name: String): String? = own[name]
        }
        val session = GameSession(
            narrator = EchoNarrator(),
            menuFetchSource = object : MenuFetchSource {
                override suspend fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch = error("a coverage pin must never ask Wikivoyage")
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
                override suspend fun pick(avoidLabel: String?) = error("the list is fixed")
            },
            reverseGeocode = { _, _, _ -> GeoLookup("Ontario, Canada", "ca", "Ontario", locality = "Kingston") },
            armRails = rails,
            dayPlanner = OpenPlanner(),
            stopResearcher = researcher,
            openData = fetch,
        )
        session.generateCapturedLadders()
        scope.advanceUntilIdle()
        return Played(session, json, own)
    }

    private companion object {
        val LIVE = LiveFacts("2026-12-02", "Light rain", "Overcast", 4.0, 1.0, 6.0, 2.0, 10.0)

        val COVERAGE = Anchor(
            "Kingston", 44.23, -76.48, 0.0,
            open = OpenPin(44.24, -76.49, "pin1 (Ontario, Canada)", "city", 99, null, "Canada", 1.3),
        )

        fun place(id: Long, place: String, name: String?, lat: Double, lng: Double) =
            OsmElement("node", id, lat, lng, tags = buildMap { put("place", place); name?.let { put("name", it) } })

        val SIGHTS = listOf(
            NearPin("Q1", "tourist attraction", "Fort Henry", "Fort Henry, Ontario", 30, 1.6, "Fort Henry is a fort. It was built in 1832.", 44.2310, -76.4600),
            NearPin("Q2", "museum", "Bellevue House", "Bellevue House", 20, 1.6, "Bellevue House is a museum.", 44.2210, -76.5000),
            NearPin("Q3", "monument", "Murney Tower", "Murney Tower", 10, 1.0, "Murney Tower is a tower.", 44.2250, -76.4880),
        )
        val FAR_SIGHT = NearPin("Q4", "landform", "Far Hill", "Far Hill", 90, 7.8, "Far Hill is a hill.", 44.30, -76.48)

        val FOOD = listOf(
            OsmElement("node", 21, 44.2315, -76.4805, tags = mapOf("amenity" to "restaurant", "name" to "Chez Piggy")),
            OsmElement("node", 22, 44.2301, -76.4801, tags = mapOf("amenity" to "fast_food", "name" to "Tim Hortons")),
            OsmElement("node", 23, 44.2320, -76.4810, tags = mapOf("shop" to "bakery", "name" to "Pan Chancho")),
        )
        val FAR_FOOD = listOf(OsmElement("node", 24, 44.30, -76.48, tags = mapOf("amenity" to "restaurant", "name" to "Far Diner")))

        const val NOTES = "Kingston is full of places to eat. Chez Piggy is a restaurant in an old stable; order the duck. It opens at 11:30 daily."

        fun research(notes: String) = stopResearch(
            ResearchRequest(OPEN_FOOD_STOP, "Kingston", seed = 1),
            ResearchOutcome(notes, null, listOf(PlannerToolCall("web_search", "{}", notes))),
        )

        fun data(): OpenDayData {
            val (food, places) = openFood(research(NOTES), FOOD, 44.23, -76.48, listOf("Kingston"))
            return OpenDayData(44.23, -76.48, "Kingston", "Canada", SIGHTS, places, food)
        }
    }
}
