package uk.co.zlurgg.game

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import uk.co.zlurgg.harness.GeoLookup
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * S141 — the polygon test against [POLYGON_CASES]: the exporter's own simplified polygons, with shapely's
 * answers (`tools/make_polygon_fixtures.py`). Palau, Fiji and Alaska across the antimeridian, South
 * Africa with Lesotho as a hole, and a pin ~100 m either side of a real shipped edge on each.
 */
class BoundaryTest {

    private fun JsonElement.tree(): Any = if (this is JsonArray) map { it.tree() } else jsonPrimitive.double

    private fun boundary(geoJson: String): Boundary {
        val o = Json.parseToJsonElement(geoJson).jsonObject
        return Boundary.of(o.getValue("type").jsonPrimitive.content, o.getValue("coordinates").tree())
    }

    private val parsed = mutableMapOf<String, Boundary>()
    private fun cached(geoJson: String) = parsed.getOrPut(geoJson) { boundary(geoJson) }

    @Test
    fun `every fixture pin agrees with shapely`() {
        val wrong = POLYGON_CASES.filter { cached(it.geoJson).contains(it.lat, it.lng) != it.inside }
        assertTrue(wrong.isEmpty(), "disagree with shapely: ${wrong.map { "${it.label} (want ${it.inside})" }}")
        // Both directions exercised, or a contains() that always answered one way could pass.
        assertTrue(POLYGON_CASES.count { it.inside } >= 10 && POLYGON_CASES.count { !it.inside } >= 10)
    }

    @Test
    fun `a pin a world either way gets the same answer`() {
        // MapLibre can hand back a longitude past ±180 once the map is panned across the seam.
        for (case in POLYGON_CASES) {
            val b = cached(case.geoJson)
            assertEquals(case.inside, b.contains(case.lat, case.lng + 360.0), "${case.label} +360")
            assertEquals(case.inside, b.contains(case.lat, case.lng - 360.0), "${case.label} −360")
        }
    }

    @Test
    fun `the antimeridian pair — both sides of 180 are in Fiji`() {
        val fiji = cached(FIJI)
        assertTrue(fiji.contains(-16.8, 179.9999), "just west of the seam")
        assertTrue(fiji.contains(-16.8, -179.9999), "just east of the seam")
        assertTrue(fiji.contains(-18.2, -178.8), "Lakeba, east of 180")
        assertTrue(fiji.contains(-16.55, 179.2), "Vanua Levu, west of 180")
    }

    @Test
    fun `a ring that jumps the antimeridian is unwrapped rather than read as spanning the world`() {
        val box = Boundary.of(
            "Polygon",
            listOf(listOf(listOf(179.0, -1.0), listOf(-179.0, -1.0), listOf(-179.0, 1.0), listOf(179.0, 1.0), listOf(179.0, -1.0))),
        )
        assertTrue(box.contains(0.0, 179.5))
        assertTrue(box.contains(0.0, -179.5))
        assertTrue(!box.contains(0.0, 0.0), "the naive reading of this ring covers the planet the other way")
        assertTrue(!box.contains(0.0, 178.0))
        assertTrue(!box.contains(0.0, -178.0))
    }

    @Test
    fun `a hole east of 180 in a ring that jumps the seam is still a hole`() {
        // The outer unwraps from 179 to 181; the hole, unwrapped on its own, would stay at −179.8 and be
        // tested in a different world from the outer it belongs to.
        val box = Boundary.of(
            "Polygon",
            listOf(
                listOf(listOf(179.0, -1.0), listOf(-179.0, -1.0), listOf(-179.0, 1.0), listOf(179.0, 1.0), listOf(179.0, -1.0)),
                listOf(listOf(-179.8, -0.5), listOf(-179.5, -0.5), listOf(-179.5, 0.5), listOf(-179.8, 0.5), listOf(-179.8, -0.5)),
            ),
        )
        assertTrue(!box.contains(0.0, -179.6), "inside the hole")
        assertTrue(box.contains(0.0, -179.2), "inside the outer, beside the hole")
        assertTrue(box.contains(0.0, 179.5), "inside the outer, west of the seam")
    }

    @Test
    fun `a Polygon and the same rings as a MultiPolygon agree`() {
        val o = Json.parseToJsonElement(PALAU).jsonObject
        val part = (o.getValue("coordinates").tree() as List<*>).single()
        val single = Boundary.of("Polygon", part)
        for (case in POLYGON_CASES.filter { it.geoJson == PALAU }) {
            assertEquals(case.inside, single.contains(case.lat, case.lng), case.label)
        }
    }

    @Test
    fun `arrays arrive as the page hands them — not only as lists`() {
        val square = arrayOf(arrayOf(arrayOf(0.0, 0.0), arrayOf(1.0, 0.0), arrayOf(1.0, 1.0), arrayOf(0.0, 1.0), arrayOf(0.0, 0.0)))
        val b = Boundary.of("Polygon", square)
        assertTrue(b.contains(0.5, 0.5))
        assertTrue(!b.contains(1.5, 0.5))
    }

    @Test
    fun `not a polygon type is refused rather than read as nothing`() {
        assertFailsWith<IllegalArgumentException> { Boundary.of("Point", listOf(0.0, 0.0)) }
    }

    // ── the ladder: a chain and a geocoder from the polygons ────────────────────────────────────────

    /** A crude USA-shaped box crossing the antimeridian (170°E → 60°W), so the REGION rung has a parent. */
    private val usaBox = Boundary.of(
        "Polygon",
        listOf(listOf(listOf(170.0, 15.0), listOf(-60.0, 15.0), listOf(-60.0, 72.0), listOf(170.0, 72.0), listOf(170.0, 15.0))),
    )

    private val alaska = BoundaryLadder(
        listOf(RungKind.COUNTRY, RungKind.REGION, RungKind.TOWN),
        listOf("United States", "Alaska", "Anchorage"),
        listOf(usaBox, cached(ALASKA), null),
    )

    private val fiji = BoundaryLadder(listOf(RungKind.COUNTRY, RungKind.TOWN), listOf("Fiji", "Suva"), listOf(cached(FIJI), null))

    @Test
    fun `the keys are lowercase — because only the guess side is lowercased`() {
        for (rung in alaska.chain) assertEquals(rung.matchKey?.lowercase(), rung.matchKey)
        assertEquals(BoundaryLadder.INSIDE_KEY.lowercase(), BoundaryLadder.INSIDE_KEY)
        assertEquals(BoundaryLadder.OUTSIDE_KEY.lowercase(), BoundaryLadder.OUTSIDE_KEY)
        assertEquals(listOf("inside", "inside", null), alaska.chain.map { it.matchKey })
    }

    @Test
    fun `failureAltitude reads the polygons`() {
        assertEquals(2, failureAltitude(alaska.chain, alaska.lookup(61.22, -149.90)), "Anchorage clears both")
        assertEquals(2, failureAltitude(alaska.chain, alaska.lookup(52.90, 172.90)), "Attu, west of 180")
        assertEquals(1, failureAltitude(alaska.chain, alaska.lookup(47.60, -122.30)), "Seattle: right country")
        assertEquals(0, failureAltitude(alaska.chain, alaska.lookup(53.00, 158.65)), "Kamchatka")
        assertEquals(1, failureAltitude(fiji.chain, fiji.lookup(-18.20, -178.80)), "Lakeba")
        assertEquals(0, failureAltitude(fiji.chain, fiji.lookup(-21.14, -175.20)), "Tonga")
    }

    @Test
    fun `firstKnownOutside and describedAltitude read the polygons`() {
        assertNull(firstKnownOutside(alaska.chain, alaska.lookup(61.22, -149.90)))
        assertEquals(1, firstKnownOutside(alaska.chain, alaska.lookup(47.60, -122.30)))
        assertEquals(0, firstKnownOutside(alaska.chain, alaska.lookup(53.00, 158.65)))
        // A pin in Seattle by a player on the town rung is described at the REGION's scale.
        val seattle = alaska.lookup(47.60, -122.30)
        assertEquals(1, describedAltitude(alaska.chain, seattle, fromRung = 2, altitude = 1, advanced = false))
    }

    @Test
    fun `open sea outside the unit is a positive outside — where the app's geocoder was silent`() {
        assertEquals("outside", fiji.lookup(-25.0, 170.0).countryCode)
        assertEquals(0, firstKnownOutside(fiji.chain, fiji.lookup(-25.0, 170.0)))
    }

    @Test
    fun `a rung with no boundary is silence — no credit and no refusal`() {
        val bare = BoundaryLadder(listOf(RungKind.COUNTRY, RungKind.TOWN), listOf("Fiji", "Suva"), listOf(null, null))
        val tonga = bare.lookup(-21.14, -175.20)
        assertNull(tonga.countryCode)
        assertNull(firstKnownOutside(bare.chain, tonga))
        assertEquals(0, failureAltitude(bare.chain, tonga))
    }

    @Test
    fun `outsideEstablishedUnit refuses only on a rung already established`() {
        val seattle = alaska.lookup(47.60, -122.30)
        assertEquals("Alaska", outsideEstablishedUnit(alaska.chain, 2, seattle)?.name)
        assertNull(outsideEstablishedUnit(alaska.chain, 1, seattle), "the region is not established yet")
    }

    @Test
    fun `parallel inputs of different lengths are refused`() {
        assertFailsWith<IllegalArgumentException> {
            BoundaryLadder(listOf(RungKind.COUNTRY, RungKind.TOWN), listOf("Fiji"), listOf(null, null))
        }
    }

    // ── the refusal: the win discs first ────────────────────────────────────────────────────────────

    /** The two edge pins of each fixture: ~200 m apart, either side of a real shipped boundary. */
    private val edgePairs = POLYGON_CASES.filter { "edge" in it.label || "other side" in it.label }
        .groupBy { it.geoJson }.values.map { pair -> pair.single { it.inside } to pair.single { !it.inside } }

    @Test
    fun `the refusal never fires inside the bullseye — even a pin outside the polygon`() {
        assertEquals(4, edgePairs.size)
        for ((inPin, outPin) in edgePairs) {
            val ladder = BoundaryLadder(listOf(RungKind.COUNTRY, RungKind.TOWN), listOf("Here", "Answer"), listOf(cached(inPin.geoJson), null))
            val guess = ladder.lookup(outPin.lat, outPin.lng)
            // The control, exercised: without the win check this pin IS refused.
            assertNotNull(outsideEstablishedUnit(ladder.chain, 1, guess), outPin.label)
            val result = scoreGuess(outPin.lat, outPin.lng, inPin.lat, inPin.lng, bullseyeKm = 5.0)
            assertTrue(result.isCorrect)
            assertNull(refusedPin(ladder.chain, 1, guess, result), "refused inside the bullseye: ${outPin.label}")
        }
    }

    @Test
    fun `the refusal never fires inside a landmark disc`() {
        for ((inPin, outPin) in edgePairs) {
            val ladder = BoundaryLadder(listOf(RungKind.COUNTRY, RungKind.TOWN), listOf("Here", "Answer"), listOf(cached(inPin.geoJson), null))
            val guess = ladder.lookup(outPin.lat, outPin.lng)
            // The answer 1° of latitude (~111 km) away, so only the landmark beside the pin can win it.
            val result = scoreGuess(
                outPin.lat, outPin.lng, inPin.lat + 1.0, inPin.lng,
                bullseyeKm = 5.0,
                landmarks = listOf(Landmark("beside the pin", inPin.lat, inPin.lng)),
            )
            assertNotNull(result.landmark, outPin.label)
            assertNull(refusedPin(ladder.chain, 1, guess, result), "refused inside a landmark disc: ${outPin.label}")
        }
    }

    @Test
    fun `a miss outside an established unit is refused — and one inside it is not`() {
        val tonga = fiji.lookup(-21.14, -175.20)
        val miss = scoreGuess(-21.14, -175.20, -18.14, 178.44, bullseyeKm = 5.0)
        assertEquals("Fiji", refusedPin(fiji.chain, 1, tonga, miss)?.name)
        assertNull(refusedPin(fiji.chain, 0, tonga, miss), "nothing established on the first rung")
        val lakeba = fiji.lookup(-18.20, -178.80)
        val inside = scoreGuess(-18.20, -178.80, -18.14, 178.44, bullseyeKm = 5.0)
        assertNull(refusedPin(fiji.chain, 1, lakeba, inside))
    }

    @Test
    fun `the refusal line — the app's string unchanged — the page's without a place`() {
        val fijiRung = Rung(RungKind.COUNTRY, "Fiji", "fj")
        assertEquals(
            "🚫  That's Tonga — I didn't leave Fiji. Have another go, this one's free.",
            buildPinRefusalMessage(fijiRung, "Tonga"),
        )
        assertEquals("🚫  I didn't leave Fiji. Have another go, this one's free.", buildPinRefusalMessage(fijiRung, null))
    }

    @Test
    fun `an unresolved lookup refuses nothing`() {
        assertNull(refusedPin(fiji.chain, 1, GeoLookup.UNRESOLVED, GuessResult(500.0, DistanceBand.COLD)))
    }
}
