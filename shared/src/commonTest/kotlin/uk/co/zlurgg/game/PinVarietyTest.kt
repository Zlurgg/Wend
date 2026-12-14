package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import uk.co.zlurgg.game.agentic.OpenDataFetch
import uk.co.zlurgg.game.agentic.ResearchOutcome
import uk.co.zlurgg.game.agentic.ResearchRequest
import uk.co.zlurgg.game.agentic.SightsFetch
import uk.co.zlurgg.game.agentic.StopResearcher
import uk.co.zlurgg.game.agentic.dayFeedFor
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
import uk.co.zlurgg.harness.OsmElement
import uk.co.zlurgg.harness.PinCentre
import uk.co.zlurgg.harness.PlaceContext
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.narrator.NarratorResult
import uk.co.zlurgg.narrator.PlaceNarrator

/**
 * S188 — **pin variety in the game** (`docs/plans/pin-variety.md`), built OFF: each arm is its control plus `pinCentre`;
 * off, a centred row plays the fixed pin; on, main's near-pins and the open arm's sights come from the centre while the
 * weather, place and food stay the answer's; seeds key on the row on every arm.
 */
class PinVarietyTest {

    // ── the arms ─────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `each pin arm is its control plus the switch alone and OFF everywhere else`() {
        val control = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!
        assertEquals(control.copy(pinCentre = true), armRailsNamed("pin-centre"))
        assertEquals(armRailsNamed("agentic-open-position")!!.copy(pinCentre = true), armRailsNamed("agentic-open-position-pin-centre"))
        assertTrue(armRailsNamed("pin-centre")!!.label.endsWith(" pincentre"))
        listOf(ArmRails.APPLE_DEFAULT, ArmRails.DEFAULT, ArmRails.BASELINE, control).forEach { assertFalse(it.pinCentre) }
        ModelRoute.entries.forEach { assertFalse(armRailsFor(it, null)!!.pinCentre, "no route's default") }
    }

    @Test
    fun `only main's arm orders the menu from the centre`() {
        assertTrue(menuOrdersFromCentre(armRailsNamed("pin-centre")!!))
        assertFalse(menuOrdersFromCentre(armRailsNamed("agentic-open-position-pin-centre")!!), "the open arm's menu stays main's (decision 2)")
        assertFalse(menuOrdersFromCentre(armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!))
    }

    // ── main ─────────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `off a centred row plays the answer's near-pins and seeds by row`() = runTest {
        val p = play(this, armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!, ROWS)
        assertEquals(3, p.records.size)
        p.records.forEach { r ->
            assertEquals(listOf("Pin@answer"), r.openerCell!!.allPins(), "the control never moves")
        }
        assertEquals(listOf(1, 2, 3), p.records.map { it.openerCell!!.pinCentre!!.k }, "the row's centre is recorded on every arm")
        assertEquals(3, p.narrator.openerSeeds.toSet().size, "rows differ by the sampler")
    }

    @Test
    fun `on main's near-pins come from the centre and the weather stays the answer's`() = runTest {
        val control = play(this, armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!, ROWS)
        val moved = play(this, armRailsNamed("pin-centre")!!, ROWS, blobs = control.blobs)
        assertEquals(listOf("Pin@centre1", "Pin@centre2", "Pin@answer"), moved.records.map { it.openerCell!!.allPins().single() },
            "row 3 is a fallback: the fixed pin")
        assertEquals(control.narrator.openerSeeds, moved.narrator.openerSeeds, "paired by seed, row by row")
        assertTrue(moved.contextAt.contains(LIVE_ELSEWHERE), "the centred pins were fetched at the centre")
        moved.records.forEach { assertFalse(it.openerCell!!.userMessage!!.contains("sun", ignoreCase = true), "the centre's weather never reaches the feed") }
        assertEquals(control.records.map { it.openerCell!!.menu }, moved.records.map { it.openerCell!!.menu }, "the menu source is the fetcher's: unchanged here")
    }

    // ── the open arm ─────────────────────────────────────────────────────────────────────────────

    @Test
    fun `on the open arm's sights come from the centre and the food is researched once`() = runTest {
        val fetch = SightsByPlace()
        val researcher = CountingResearcher()
        val control = play(this, armRailsNamed("agentic-open-position")!!, ROWS, fetch = fetch, researcher = researcher)
        val moved = play(this, armRailsNamed("agentic-open-position-pin-centre")!!, ROWS, fetch = fetch, researcher = researcher, blobs = control.blobs)
        assertEquals(1, researcher.calls, "food research once per anchor, shared by rows and arms")
        assertEquals(1, fetch.foodCalls)
        val c = control.records.map { it.openerCell!!.agentic!!.stops.first().name }
        val m = moved.records.map { it.openerCell!!.agentic!!.stops.first().name }
        assertEquals(listOf("Sight@answer", "Sight@answer", "Sight@answer"), c)
        assertEquals(listOf("Sight@centre1", "Sight@centre2", "Sight@answer"), m, "row 3 is a fallback")
        val data = moved.records.first().openerCell!!.agentic!!.open!!.data
        assertEquals(CENTRE1.lat, data.centreLat, "distances are measured from the centre")
        val food = data.food.place!!
        assertEquals(haversineKm(CENTRE1.lat, CENTRE1.lng, food.lat, food.lng), food.km, "the shared food is re-measured from the centre")
        assertEquals(control.records.first().openerCell!!.agentic!!.open!!.data.food.place!!.name, food.name, "the same food place")
        assertEquals(control.records.map { it.openerCell!!.allPins() }, moved.records.map { it.openerCell!!.allPins() }, "the open arm's near-pins do not move")
        assertTrue(moved.contextAt.all { it == LIVE_ANSWER }, "no context is fetched at a centre on the open arm")
    }

    // ── fakes ────────────────────────────────────────────────────────────────────────────────────

    private fun at(lat: Double) = when (lat) {
        CENTRE1.lat -> "centre1"
        CENTRE2.lat -> "centre2"
        else -> "answer"
    }

    private inner class SightsByPlace : OpenDataFetch {
        var foodCalls = 0
        override suspend fun sights(anchorLabel: String, lat: Double, lng: Double) =
            SightsFetch(listOf(NearPin("Q${at(lat)}", "museum", "Sight@${at(lat)}", "Sight", 10, 0.1, "A museum.", lat, lng)))
        override suspend fun food(lat: Double, lng: Double): List<OsmElement> {
            foodCalls++
            return listOf(OsmElement("node", 1, lat, lng, tags = mapOf("amenity" to "restaurant", "name" to "Testville Diner")))
        }
    }

    private class CountingResearcher : StopResearcher {
        var calls = 0
        override suspend fun research(request: ResearchRequest): ResearchOutcome {
            calls++
            return ResearchOutcome("Nothing to report.", null, emptyList())
        }
    }

    private class SeedNarrator : PlaceNarrator {
        val openerSeeds = mutableListOf<Int>()
        override val modelName = "fake"
        override val backend = "test"
        override suspend fun opener(system: String, user: String, seed: Int): NarratorResult {
            openerSeeds += seed
            val names = user.lineSequence().filter { it.startsWith("- ") }.map { it.removePrefix("- ").substringBefore(" — ") }.toList()
            return NarratorResult("I went to ${names.joinToString(" and then to ")}. It was a good day.", 1, 1.0)
        }
        override suspend fun verdict(system: String, user: String, seed: Int) = NarratorResult("Not quite.", 1, 1.0)
        override suspend fun clue(system: String, user: String, seed: Int) = NarratorResult("I saw a thing.", 1, 1.0)
        override fun cancel() = Unit
    }

    private class Played(val narrator: SeedNarrator, val json: List<String>, val blobs: MutableMap<String, String>, val contextAt: List<LiveFacts?>) {
        val records get() = json.map { BatchJson.decodeFromString(GameSessionRecord.serializer(), it) }
    }

    private fun OpenerCell.allPins() = (nearPins + reservedPins).map { it.label }

    private fun play(
        scope: TestScope,
        rails: ArmRails,
        anchors: List<Anchor>,
        fetch: OpenDataFetch = SightsByPlace(),
        researcher: StopResearcher = CountingResearcher(),
        blobs: MutableMap<String, String> = mutableMapOf(),
    ): Played {
        val json = mutableListOf<String>()
        val contextAt = mutableListOf<LiveFacts?>()
        val narrator = SeedNarrator()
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
            narrator = narrator,
            menuFetchSource = object : MenuFetchSource {
                override suspend fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch =
                    MenuFetch.Success(1, JitteredCoord(anchor.lat, anchor.lng), "wikivoyage:Testville", "", MENU.size, MENU)
            },
            appScope = scope,
            recorder = sink,
            itineraryContext = { a, _ ->
                // The weather differs by where it is fetched, so a moved fetch that leaked into the feed would show.
                val live = if (a.lat == ANSWER_LAT) LIVE_ANSWER else LIVE_ELSEWHERE
                contextAt += live
                ItineraryContext(
                    PlaceContext(country = "Testland", language = "English"), null, live,
                    nearPins = listOf(NearPin("P${at(a.lat)}", "museum", "Pin@${at(a.lat)}", "Pin", 50, 1.0, "a museum")),
                )
            },
            anchorPicker = object : AnchorPicker {
                override suspend fun pick(exclude: String?) = error("the list is fixed")
            },
            reverseGeocode = { _, _, _ -> GeoLookup("Testshire, Testland", "tl", "Testshire", locality = "Testville") },
            armRails = rails,
            dayFeed = dayFeedFor(rails, planner = null, researcher = researcher, places = null, openData = fetch),
        )
        session.generateCapturedLadders()
        scope.advanceUntilIdle()
        return Played(narrator, json, own, contextAt)
    }

    private companion object {
        const val ANSWER_LAT = 50.0
        val CENTRE1 = PinCentre(1, 50.01, 0.0, "Town Museum", 1.1)
        val CENTRE2 = PinCentre(2, 50.02, 0.0, "Old Bridge", 2.2)
        val FALLBACK = PinCentre(3, ANSWER_LAT, 0.0, "fallback: 2 geotagged", 0.0, fallback = true)
        val BASE = Anchor("Testville", ANSWER_LAT, 0.0, 0.0, resolvedTitle = "Testville")
        val ROWS = listOf(BASE.copy(centre = CENTRE1), BASE.copy(centre = CENTRE2), BASE.copy(centre = FALLBACK))
        val LIVE_ANSWER = LiveFacts("2026-12-14", "Light rain", "Overcast", 4.0, 1.0, 6.0, 2.0, 10.0)
        val LIVE_ELSEWHERE = LiveFacts("2026-12-14", "Blazing sun", "Clear", 30.0, 1.0, 32.0, 25.0, 10.0)
        val MENU = listOf(
            Listing("Town Museum", WikiSection.SEE, "Local history.", lat = 50.01, lng = 0.0),
            Listing("Old Bridge", WikiSection.SEE, "A stone bridge.", lat = 50.02, lng = 0.0),
            Listing("Market Cafe", WikiSection.EAT, "Breakfasts.", lat = 50.0, lng = 0.0),
        )
    }
}
