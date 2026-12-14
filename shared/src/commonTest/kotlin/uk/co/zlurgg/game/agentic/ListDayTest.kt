package uk.co.zlurgg.game.agentic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import uk.co.zlurgg.game.ArmRails
import uk.co.zlurgg.game.BatchFailure
import uk.co.zlurgg.game.GameSession
import uk.co.zlurgg.game.GameSessionRecord
import uk.co.zlurgg.game.ModelRoute
import uk.co.zlurgg.game.Phase
import uk.co.zlurgg.game.RecordSink
import uk.co.zlurgg.game.armRailsFor
import uk.co.zlurgg.game.armRailsNamed
import uk.co.zlurgg.game.stableSeedFor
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
 * S186 — **the MapKit arm, built OFF** (`session-186-kickoff`). What these pin: the list (widened when sparse, km and
 * direction computed here), pass 1 with no tools, the stop's slot (the position row), the detail (Wikipedia near the stop,
 * then the web), no figure reaching pass 2, a harness fault ending the batch, and the arm being the control plus switches.
 */
class ListDayTest {

    // ── the pure parts ───────────────────────────────────────────────────────────────────────────

    @Test
    fun `a category reads as words and a bearing as a compass word`() {
        assertEquals("national park", categoryWords("NationalPark"))
        assertEquals("museum", categoryWords("Museum"))
        assertNull(categoryWords(""))
        assertEquals("north", compassWord(0.0))
        assertEquals("north", compassWord(359.0))
        assertEquals("east", compassWord(90.0))
        assertEquals("southwest", compassWord(225.0))
        assertEquals("northwest", compassWord(-45.0))
        assertEquals("0.3", oneDecimal(0.26))
        assertEquals("11.7", oneDecimal(11.66))
        assertEquals("4.0", oneDecimal(3.98))
    }

    @Test
    fun `a search output becomes list items with distance and direction from the pin`() {
        val items = listItems(search(PARIS_SIGHTS), 48.853, 2.3499)
        assertEquals(listOf("Notre-Dame Cathedral", "Institut du Monde arabe", "Square de la Tour Saint-Jacques"), items.map { it.name })
        assertEquals("landmark", items[0].category)
        assertEquals("0.0 km", "${oneDecimal(items[0].km)} km")
        assertEquals("southeast", items[1].direction)
        assertEquals("- Institut du Monde arabe (landmark), 0.7 km southeast", listLine(items[1]))
        assertEquals("- Square de la Tour Saint-Jacques, 0.5 km north", listLine(items[2]), "no category, no brackets")
        assertTrue(listItems("""{"items":[],"error":"MKErrorDomain 4"}""", 0.0, 0.0).isEmpty())
        assertTrue(listItems("not json", 0.0, 0.0).isEmpty())
    }

    @Test
    fun `the user line is the spike's shape with the place named`() {
        val sights = listItems(search(PARIS_SIGHTS), 48.853, 2.3499)
        val eats = listItems(search(PARIS_EATS), 48.853, 2.3499)
        assertEquals(
            "Plan me a day out at 48.853, 2.3499 (Paris, France) for today, Wednesday 2 December 2026: three places to go there, " +
                "one of them somewhere to eat or drink.\n\n" +
                "Places near there, with how far away they are:\n" +
                "- Notre-Dame Cathedral (landmark), 0.0 km east\n" +
                "- Institut du Monde arabe (landmark), 0.7 km southeast\n" +
                "- Square de la Tour Saint-Jacques, 0.5 km north\n\n" +
                "Somewhere to eat:\n" +
                "- Au Vieux Paris d'Arcole (restaurant), 0.2 km north",
            listUserPrompt(48.853, 2.3499, "2026-12-02", "Paris, France", sights, eats),
        )
        assertTrue(listUserPrompt(1.0, 2.0, null, null, emptyList(), emptyList()).startsWith("Plan me a day out at 1.0, 2.0 for today: "))
    }

    @Test
    fun `the place is the reverse geocode's city else its own name`() {
        assertEquals("Paris, France", whereFromReverse("""{"city":"Paris, France","name":"Notre-Dame Cathedral"}"""))
        assertEquals("Bromo Tengger Semeru National Park", whereFromReverse("""{"city":"","name":"Bromo Tengger Semeru National Park"}"""))
        assertNull(whereFromReverse("{}"))
        assertNull(whereFromReverse(null))
    }

    @Test
    fun `a stop matches its list line exactly first then by phrase and off the list is null`() {
        val sights = listItems(search(PARIS_SIGHTS), 48.853, 2.3499)
        val eats = listItems(search(PARIS_EATS), 48.853, 2.3499)
        assertEquals(ListSlot(SLOT_SIGHTS, 1), matchToList("notre-dame cathedral", sights, eats)!!.first)
        assertEquals(ListSlot(SLOT_SIGHTS, 1), matchToList("Notre-Dame", sights, eats)!!.first, "one name inside the other")
        assertEquals(ListSlot(SLOT_EATS, 1), matchToList("Au Vieux Paris d’Arcole", sights, eats)!!.first, "curly apostrophe folds")
        assertEquals(ListSlot(SLOT_SIGHTS, 2), matchToList("Institut du Monde Arabe", sights, eats)!!.first)
        assertNull(matchToList("Eiffel Tower", sights, eats))
        assertEquals(
            "Au Vieux Paris d'Arcole Share Au Vieux Paris d'Arcole, a restaurant.",
            stripWebMarkup("# Au Vieux Paris d'Arcole Share ## Au Vieux Paris d'Arcole, a restaurant."),
        )
        assertEquals("Exploring Bromo Hillside, a view point.", stripWebMarkup("#Malang #EastJava Exploring Bromo Hillside, a view point."))
        assertEquals("Café #2 is open.", stripWebMarkup("Café #2 is open."), "a numbered thing is not a hashtag")
        val parc = listOf(ListItem("Parc", "park", 0.0, 0.0, null, 1.0, "north"))
        assertNull(matchToList("Parc de la Villette Cafe", parc, emptyList()), "a short list name inside a long stop is not a match")
    }

    @Test
    fun `a what sentence carrying a figure is dropped whole and nothing left feeds nothing`() {
        val (kept, dropped) = figureFreeWhat("Enjoy Armenian cuisine at this restaurant. It is located 0.2 km northwest of the area.")
        assertEquals("Enjoy Armenian cuisine at this restaurant.", kept)
        assertEquals(listOf("It is located 0.2 km northwest of the area."), dropped)
        assertEquals(null to listOf("Walk 2 km along the river."), figureFreeWhat("Walk 2 km along the river."))
        assertEquals("landmark" to emptyList<String>(), figureFreeWhat("landmark"))
    }

    @Test
    fun `the article is the first result near the stop that is not the town`() {
        val notreDame = ListItem("Notre-Dame Cathedral", "landmark", 48.85297, 2.35, null, 0.0, "north")
        val hits = wikiHits(WIKI_NOTRE_DAME)
        val (hit, km) = pickWikiHit(hits, notreDame, listOf("Paris", "France"))!!
        assertEquals("Notre-Dame de Paris", hit.title, "index 1, within a kilometre, though MapKit's name is not its title")
        assertTrue(km < 0.1)
        val arcole = ListItem("Au Vieux Paris d'Arcole", "restaurant", 48.8545, 2.3497, null, 0.1, "north")
        assertNull(pickWikiHit(wikiHits(WIKI_ARCOLE), arcole, listOf("Paris", "France")), "Tivoli is 2.9 km off and Paris is the town")
        val julesVerne = ListItem("Le Jules Verne", "restaurant", 48.8583, 2.2945, null, 5.0, "west")
        val tower = """{"pages":[{"index":1,"title":"Eiffel Tower","lat":48.8582,"lng":2.2945,"extract":"A tower."}]}"""
        assertNull(pickWikiHit(wikiHits(tower), julesVerne, listOf("Paris")), "a landmark beside a restaurant is not its article")
        val bistro = ListItem("Restaurant Takatsu", "restaurant", 0.0, 0.0, null, 1.0, "north")
        val generic = """{"pages":[{"index":1,"title":"Restaurant","lat":0.0,"lng":0.0,"extract":"A restaurant is a place."}]}"""
        assertNull(pickWikiHit(wikiHits(generic), bistro, emptyList()), "the category word does not count")
        val hotel = """{"pages":[{"index":1,"title":"Hôtel de Ville, Paris","lat":48.8564,"lng":2.3524,"extract":"The city hall."}]}"""
        assertNull(pickWikiHit(wikiHits(hotel), arcole.copy(name = "Au Vieux Paris"), listOf("Paris", "France")), "the town's word does not count")
        val noCoords = """{"pages":[{"index":1,"title":"Parisian café","extract":"A café."}]}"""
        assertNull(pickWikiHit(wikiHits(noCoords), arcole, emptyList()))
    }

    @Test
    fun `a web result counts only when it names the stop`() {
        val out = "- Best restaurants in Paris\n  https://a.example\n  Lots of places to eat.\n" +
            "- Au Vieux Paris d'Arcole - Tripadvisor\n  https://b.example\n  A restaurant in an old house by Notre-Dame."
        val hit = pickWebHit(webHits(out), "Au Vieux Paris d'Arcole")!!
        assertEquals("https://b.example", hit.url)
        assertEquals("A restaurant in an old house by Notre-Dame.", hit.snippet)
        assertNull(pickWebHit(webHits(out), "Chez Nobody"))
        assertTrue(webHits("Nothing found.").none { it.snippet.isNotBlank() })
    }

    @Test
    fun `a blank plan feeds no plan line and a filled one is the agentic feed`() {
        val ctx = PlaceContext(country = "France", language = "French")
        val stops = listOf(
            PlannedFeedStop(Listing("Notre-Dame Cathedral", WikiSection.SEE, "A cathedral."), "see the rose windows"),
            PlannedFeedStop(Listing("Au Vieux Paris d'Arcole", WikiSection.SEE, ""), ""),
        )
        val msg = buildItineraryUserMessage(stops.map { it.listing }, ctx, LIVE, task = "TASK", plannedStops = stops)
        assertTrue(msg.contains("- Notre-Dame Cathedral — A cathedral.\n    · ${PLANNED_WHAT_PREFIX}see the rose windows\n- Au Vieux Paris d'Arcole\n"), msg)
        assertFalse(msg.contains("${PLANNED_WHAT_PREFIX}\n"))
    }

    // ── planFromList ─────────────────────────────────────────────────────────────────────────────

    @Test
    fun `the list is fetched widened when sparse and pass 1 gets it with no tools`() = runTest {
        val harness = FakeHarness(sparseSights = true)
        val planner = ListPlanner()
        val rec = planFromList(48.853, 2.3499, "2026-12-02", 7, MapKitPlaceSource(harness), planner)
        assertEquals(
            listOf(
                "mapkit_reverse", "mapkit_search 5000 things to do", "mapkit_search 15000 things to do",
                "mapkit_search 5000 restaurant", "mapkit_search 15000 restaurant",
            ),
            harness.requests.take(5).map { listOfNotNull(it.call, it.radiusM?.toInt()?.toString(), it.query).joinToString(" ") },
        )
        val l = rec.list!!
        assertEquals(listOf(LIST_SIGHTS_QUERY, LIST_EATS_QUERY), l.widened, "each search fewer than it feeds (1 < 6 eats too)")
        assertEquals(
            listOf("Notre-Dame Cathedral", "Institut du Monde arabe", "Square de la Tour Saint-Jacques"), l.sights.map { it.name },
            "the near place first, the wider search filling after it, no repeat",
        )
        assertEquals(5, l.calls.size, "every list call kept, the sparse ones too")
        val sent = planner.requests.single()
        assertEquals(LIST_TOOLS, sent.tools)
        assertEquals(LIST_PLANNER_SYSTEM, sent.system)
        assertEquals(7, sent.seed)
        assertEquals("Paris, France", sent.whereText)
        assertNull(sent.weatherText)
        assertTrue(sent.user.contains("- Notre-Dame Cathedral (landmark), 0.0 km east"), sent.user)
    }

    @Test
    fun `each stop gets its slot and its detail from Wikipedia then the web and no figure is fed`() = runTest {
        val rec = planFromList(48.853, 2.3499, "2026-12-02", 7, MapKitPlaceSource(FakeHarness()), ListPlanner())
        val l = rec.list!!
        assertEquals(listOf(ListSlot(SLOT_SIGHTS, 1), ListSlot(SLOT_EATS, 1), null), l.stops.map { it.slot })
        assertEquals(listOf("wikipedia", "web", "web"), l.stops.map { it.source })
        assertEquals("Notre-Dame de Paris", l.stops[0].sourceTitle)
        assertEquals(1, l.offList)
        assertEquals(1, rec.unprovenanced, "off the list = unprovenanced on the shared row")
        assertEquals(0, l.undetailed)
        assertEquals(1, l.whatFiguresDropped)
        assertEquals(2, l.detailCredits)
        val fed = rec.fedStops()
        assertEquals(listOf("Notre-Dame Cathedral", "Au Vieux Paris d'Arcole", "Eiffel Tower"), fed.map { it.listing.name }, "the list's own names")
        assertTrue(fed[0].listing.description.startsWith("Notre-Dame de Paris"))
        assertEquals("Eat by the river.", fed[1].what, "the figure sentence went")
        assertTrue(fed.none { DIGIT_KM.containsMatchIn(it.what) || DIGIT_KM.containsMatchIn(it.listing.description) })
        val wikiCall = l.stops[0].calls.single()
        assertEquals("wiki_search", wikiCall.name)
        assertEquals(listOf("wiki_search", "web_search"), l.stops[1].calls.map { it.name }, "Wikipedia first, the web on a miss")
        assertEquals(listOf("web_search"), l.stops[2].calls.map { it.name }, "an off-list stop has no coordinates to check, so the web only")
        assertTrue(BatchJson.encodeToString(AgenticRecord.serializer(), rec).contains(Regex(""""off_list":\s*1""")), "serialised (S125)")
    }

    @Test
    fun `a throttle is a harness fault carrying the list so far`() = runTest {
        val e = runCatching { planFromList(1.0, 2.0, null, 1, MapKitPlaceSource(FakeHarness(throttleAt = "mapkit_search")), ListPlanner()) }.exceptionOrNull()
        val rec = (e as PlannerFailure).record
        assertTrue(rec.harnessFault)
        assertTrue(rec.error!!.contains("MapKit throttled"))
        assertEquals(listOf("mapkit_reverse", "mapkit_search"), rec.list!!.calls.map { it.name })
    }

    @Test
    fun `a detail fault keeps the plan and the stops so far`() = runTest {
        val e = runCatching { planFromList(48.853, 2.3499, null, 1, MapKitPlaceSource(FakeHarness(throttleAt = "web_search")), ListPlanner()) }.exceptionOrNull()
        val rec = (e as PlannerFailure).record
        assertTrue(rec.harnessFault)
        assertEquals(3, rec.plan!!.size)
        assertEquals(listOf("Notre-Dame Cathedral", "Au Vieux Paris"), rec.list!!.stops.map { it.name }, "the planner's names, verbatim")
    }

    @Test
    fun `no plan loses the game named and no list never reaches the model`() = runTest {
        val noPlan = runCatching { planFromList(48.853, 2.3499, null, 1, MapKitPlaceSource(FakeHarness()), ListPlanner(error = "REFUSED — guardrail violation")) }
        assertEquals("REFUSED — guardrail violation", (noPlan.exceptionOrNull() as PlannerFailure).record.error)
        val planner = ListPlanner()
        val empty = runCatching { planFromList(0.0, 0.0, null, 1, MapKitPlaceSource(FakeHarness(empty = true)), planner) }
        assertTrue((empty.exceptionOrNull() as PlannerFailure).record.error!!.startsWith("NO LIST"))
        assertTrue(planner.requests.isEmpty())
    }

    // ── the arm and the session ──────────────────────────────────────────────────────────────────

    @Test
    fun `the MapKit arm is the bench control plus its switches and is OFF everywhere else`() {
        val control = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!
        val arm = armRailsNamed("agentic-mapkit")!!
        assertEquals(control, arm.copy(agenticDay = false, agenticList = false))
        assertTrue(arm.deterministicSeed, "paired on the draw with its control (S113)")
        assertTrue(arm.label.endsWith(" agentic mapkit"), arm.label)
        listOf(ArmRails.APPLE_DEFAULT, ArmRails.DEFAULT, ArmRails.BASELINE, control).forEach { assertFalse(it.agenticList || it.agenticDay) }
        assertFalse(armRailsFor(ModelRoute.APPLE, null)!!.agenticList)
    }

    @Test
    fun `a game on the MapKit arm feeds the plan and records the list`() = runTest {
        val planner = ListPlanner()
        val a = play(this, armRailsNamed("agentic-mapkit")!!, planner, FakeHarness())
        val cell = a.records.single().openerCell!!
        val rec = cell.agentic!!
        assertEquals(stableSeedFor("Kingston"), planner.requests.single().seed, "seeded as the agentic arm is")
        assertEquals(3, rec.list!!.stops.size)
        val msg = cell.userMessage!!
        assertTrue(msg.contains("- Notre-Dame Cathedral — Notre-Dame de Paris"), msg)
        assertFalse(msg.contains("km"), "no distance reaches pass 2 (S173)")
        assertFalse(msg.contains("Market Square"), "the menu is replaced")
        assertFalse(msg.contains("Pump House"), "and the pins")
    }

    // S190 — ported from the dropped web planner's tests: what holds for any feed, held on this one.
    @Test
    fun `pass 2 matches the control on system seed angle and task and differs only in the feed`() = runTest {
        val control = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!
        val cc = play(this, control, ListPlanner(), null).records.single().openerCell!!
        val ac = play(this, armRailsNamed("agentic-mapkit")!!, ListPlanner(), FakeHarness()).records.single().openerCell!!
        assertEquals(cc.systemInstruction, ac.systemInstruction)
        assertEquals(cc.attempts.map { it.seed }, ac.attempts.map { it.seed })
        assertEquals(cc.openerAngle, ac.openerAngle, "the angle comes from what the GAME fetched")
        assertEquals(cc.userMessage!!.substringBefore(SAW_AND_DID), ac.userMessage!!.substringBefore(SAW_AND_DID))
        val task = cc.userMessage!!.substringAfterLast("\n\n")
        assertTrue(ac.userMessage!!.endsWith("\n\n$task"), "the task line is the control's")
        assertEquals(listOf("Market Square", "Chez Piggy"), ac.menu.map { it.name }, "the menu field stays what the game fetched")
        assertTrue(ac.nearPins.isEmpty(), "no pin was fed")
        assertNull(cc.agentic)
    }

    @Test
    fun `a game lost in pass 2 still records its plan and its message`() = runTest {
        val a = play(this, armRailsNamed("agentic-mapkit")!!, ListPlanner(), FakeHarness(), blankOpener = true)
        val failure = a.failures.single()
        assertEquals(3, failure.agentic!!.list!!.stops.size, "the plan that fed the lost game (S179 review)")
        assertTrue(failure.userMessage!!.contains("- Notre-Dame Cathedral — "), failure.userMessage)
    }

    @Test
    fun `the MapKit arm without a place source wired is a harness fault and the batch stops`() = runTest {
        val a = play(this, armRailsNamed("agentic-mapkit")!!, ListPlanner(), null, games = 2)
        assertEquals(Phase.ERROR, a.session.state.value.phase)
        assertEquals(1, a.failures.size)
        assertTrue(a.failures.single().error.contains("no place source wired"))
    }

    // ── fakes ────────────────────────────────────────────────────────────────────────────────────

    private class FakeHarness(
        private val sparseSights: Boolean = false,
        private val throttleAt: String? = null,
        private val empty: Boolean = false,
    ) : PlaceHarness {
        val requests = mutableListOf<HarnessRequest>()
        override suspend fun call(request: HarnessRequest): HarnessOutcome {
            requests += request
            val args = Json.encodeToString(HarnessRequest.serializer(), request)
            fun out(o: String, credits: Int? = null) = HarnessOutcome(PlannerToolCall(request.call, args, o, credits = credits))
            if (request.call == throttleAt) {
                return HarnessOutcome(PlannerToolCall(request.call, args, ""), "$HARNESS_FAULT — MapKit throttled (search)")
            }
            return when (request.call) {
                "mapkit_reverse" -> out("""{"city":"Paris, France","name":"Notre-Dame Cathedral"}""")
                "mapkit_search" -> when {
                    empty -> out("""{"items":[]}""")
                    request.query == LIST_EATS_QUERY -> out(search(PARIS_EATS))
                    sparseSights && request.radiusM == LIST_RADIUS_M -> out(search(PARIS_SIGHTS.take(1)))
                    else -> out(search(PARIS_SIGHTS))
                }
                "wiki_search" -> out(if (request.query == "Notre-Dame Cathedral") WIKI_NOTRE_DAME else WIKI_ARCOLE)
                "web_search" -> out(
                    if (request.query!!.startsWith("Au Vieux")) {
                        "- Au Vieux Paris d'Arcole\n  https://b.example\n  Au Vieux Paris d'Arcole is a restaurant in a 16th-century house."
                    } else {
                        "- Eiffel Tower\n  https://e.example\n  The Eiffel Tower is a wrought-iron lattice tower. Tickets cost €29.40."
                    },
                    credits = 1,
                )
                else -> error("unexpected ${request.call}")
            }
        }
    }

    private class ListPlanner(private val error: String? = null) : DayPlanner {
        val requests = mutableListOf<PlannerRequest>()
        override suspend fun plan(request: PlannerRequest): PlannerOutcome {
            requests += request
            if (error != null) return PlannerOutcome(null, error, emptyList())
            return PlannerOutcome(
                listOf(
                    PlannedStop("Notre-Dame Cathedral", "See the rose windows."),
                    PlannedStop("Au Vieux Paris", "Eat by the river. It is 0.1 km north."),
                    PlannedStop("Eiffel Tower", "Go up the tower."),
                ),
                null, emptyList(), rawText = "{}",
            )
        }
    }

    private class EchoNarrator(private val blank: Boolean = false) : PlaceNarrator {
        override val modelName = "fake"
        override val backend = "test"
        override suspend fun opener(system: String, user: String, seed: Int): NarratorResult {
            if (blank) return NarratorResult("", 1, 1.0)
            val names = user.lineSequence().filter { it.startsWith("- ") }.map { it.removePrefix("- ").substringBefore(" — ") }.toList()
            return NarratorResult("I went to ${names.joinToString(" and then to ")}. It was a good day.", 1, 1.0)
        }
        override suspend fun verdict(system: String, user: String, seed: Int) = NarratorResult("Not quite.", 1, 1.0)
        override suspend fun clue(system: String, user: String, seed: Int) = NarratorResult("I saw a thing.", 1, 1.0)
        override fun cancel() = Unit
    }

    private class Played(val session: GameSession, val json: List<String>, val blobs: Map<String, String>) {
        val records get() = json.map { BatchJson.decodeFromString(GameSessionRecord.serializer(), it) }
        val failures: List<BatchFailure>
            get() = blobs["batch-failures.json"]?.let { BatchJson.decodeFromString(ListSerializer(BatchFailure.serializer()), it) }.orEmpty()
    }

    private fun play(scope: kotlinx.coroutines.test.TestScope, rails: ArmRails, planner: DayPlanner, harness: PlaceHarness?, games: Int = 1, blankOpener: Boolean = false): Played {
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
                override suspend fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch = MenuFetch.Success(
                    attempt = 1, coord = coord, query = "", rawExcerpt = "", elementCount = 2,
                    menu = listOf(Listing("Market Square", WikiSection.SEE, "The square."), Listing("Chez Piggy", WikiSection.EAT, "Food.")),
                )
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
            reverseGeocode = { _, _, _ -> GeoLookup("Ontario, Canada", "ca", "Ontario", locality = "Kingston") },
            armRails = rails,
            dayFeed = dayFeedFor(rails, planner = planner, researcher = null, places = harness?.let(::MapKitPlaceSource), openData = null),
        )
        session.runLadderBatch(count = games)
        scope.advanceUntilIdle()
        return Played(session, json, blobs)
    }

    private companion object {
        val LIVE = LiveFacts("2026-12-02", "Light rain", "Overcast", 4.0, 1.0, 6.0, 2.0, 10.0)
        val DIGIT_KM = Regex("""\d\s*km""")

        data class Item(val name: String, val category: String, val lat: Double, val lng: Double)

        val PARIS_SIGHTS = listOf(
            Item("Notre-Dame Cathedral", "Landmark", 48.8529724, 2.350004),
            Item("Institut du Monde arabe", "Landmark", 48.8489443, 2.3570121),
            Item("Square de la Tour Saint-Jacques", "", 48.8579, 2.3489),
        )
        val PARIS_EATS = listOf(Item("Au Vieux Paris d'Arcole", "Restaurant", 48.8545, 2.3497))

        fun search(items: List<Item>): String = buildJsonObject {
            putJsonArray("items") {
                items.forEach {
                    add(buildJsonObject { put("name", it.name); put("category", it.category); put("lat", it.lat); put("lng", it.lng); put("city", "Paris, France") })
                }
            }
        }.toString()

        val WIKI_NOTRE_DAME = buildJsonObject {
            put("pages", buildJsonArray {
                add(buildJsonObject {
                    put("index", 1); put("title", "Notre-Dame de Paris"); put("lat", 48.85305556); put("lng", 2.35)
                    put("extract", "Notre-Dame de Paris is a medieval Catholic cathedral on the Île de la Cité. Its rose windows are famous.")
                })
                add(buildJsonObject { put("index", 2); put("title", "Notre-Dame fire"); put("lat", 48.853); put("lng", 2.35); put("extract", "A fire.") })
            })
        }.toString()

        val WIKI_ARCOLE = buildJsonObject {
            put("pages", buildJsonArray {
                add(buildJsonObject { put("index", 1); put("title", "Paris"); put("lat", 48.8566); put("lng", 2.3522); put("extract", "Paris is the capital of France.") })
                add(buildJsonObject { put("index", 2); put("title", "Jardin de Tivoli, Paris"); put("lat", 48.87631); put("lng", 2.3287); put("extract", "A garden.") })
            })
        }.toString()
    }
}
