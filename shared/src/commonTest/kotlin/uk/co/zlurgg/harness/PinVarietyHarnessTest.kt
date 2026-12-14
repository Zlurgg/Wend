package uk.co.zlurgg.harness

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.builtins.ListSerializer

/** S188 — pin variety's harness half (`docs/plans/pin-variety.md`): the centre draw and main's centre-ordered menu. */
class PinVarietyHarnessTest {

    private val anchor = Anchor("Testville", 50.0, 0.0, 0.0, resolvedTitle = "Testville")

    // ── the centre draw (decision 3) ─────────────────────────────────────────────────────────────

    @Test
    fun `k rows each centred on a distinct geotagged listing`() {
        val rows = pinCentresFor(anchor, ARTICLE, 3, Random(7))
        assertEquals(3, rows.size)
        assertEquals(listOf(1, 2, 3), rows.map { it.centre!!.k })
        assertEquals(3, rows.map { it.centre!!.listing }.toSet().size, "distinct")
        assertTrue(rows.all { it.centre!!.listing in GEOTAGGED }, rows.map { it.centre!!.listing }.toString())
        assertTrue(rows.all { it.lat == 50.0 && it.lng == 0.0 && it.label == "Testville" }, "the answer never moves")
        assertTrue(rows.none { it.centre!!.fallback })
        val museum = rows.firstOrNull { it.centre!!.listing == "Town Museum" }?.centre
        if (museum != null) assertEquals(1.1, museum.kmFromAnswer, "0.01° of latitude ≈ 1.1 km, cut to a tenth")
    }

    @Test
    fun `the draw is the seed's never a pick`() {
        assertEquals(pinCentresFor(anchor, ARTICLE, 3, Random(7)), pinCentresFor(anchor, ARTICLE, 3, Random(7)))
        val draws = (1..20).map { s -> pinCentresFor(anchor, ARTICLE, 3, Random(s)).map { it.centre!!.listing } }.toSet()
        assertTrue(draws.size > 1, "different seeds draw different centres")
    }

    @Test
    fun `too few geotagged listings plays the fixed pin counted`() {
        val rows = pinCentresFor(anchor, ARTICLE, 5, Random(7))
        assertEquals(5, rows.size)
        assertTrue(rows.all { it.centre!!.fallback && it.centre!!.searchFrom == null })
        assertEquals("fallback: 4 geotagged", rows.first().centre!!.listing)
        assertEquals(5, rows.map { it.rowKey }.toSet().size, "the rows still key and seed apart")
    }

    @Test
    fun `the row key is the label with no centre and label k with one and survives the list`() {
        assertEquals("Testville", anchor.rowKey)
        val rows = pinCentresFor(anchor, ARTICLE, 3, Random(7))
        assertEquals(listOf("Testville#1", "Testville#2", "Testville#3"), rows.map { it.rowKey })
        val round = BatchJson.decodeFromString(ListSerializer(Anchor.serializer()), BatchJson.encodeToString(ListSerializer(Anchor.serializer()), rows))
        assertEquals(rows, round)
        assertNull(BatchJson.decodeFromString(ListSerializer(Anchor.serializer()), BatchJson.encodeToString(ListSerializer(Anchor.serializer()), listOf(anchor))).single().centre)
    }

    @Test
    fun `two listings at one point are one centre`() {
        val twin = ARTICLE + "\n* {{see|name=Bridge Gift Shop|lat=50.0|long=0.02|content=on the bridge}}"
        val rows = pinCentresFor(anchor, twin, 5, Random(7))
        assertTrue(rows.all { it.centre!!.fallback }, "still 4 distinct points, so 5 centres fall back")
        assertEquals(4, pinCentresFor(anchor, twin, 4, Random(7)).map { it.centre!!.lat to it.centre!!.lng }.toSet().size)
    }

    @Test
    fun `the geotagged share counts deduped names`() = assertEquals(4 to 6, geotaggedShare(ARTICLE))

    // ── main's lever: the menu ordered from the centre (decision 1) ───────────────────────────────

    @Test
    fun `no centre is byte identical to the seeded shuffle`() {
        val a = balanceListings(LISTINGS, Random(42))
        val b = balanceListings(LISTINGS, Random(42), centre = null)
        assertEquals(a, b)
    }

    @Test
    fun `a centre orders each kind nearest first and keeps the kind mix`() {
        val plain = balanceListings(LISTINGS, Random(42))
        val near = balanceListings(LISTINGS, Random(42), centre = 50.0 to 0.10)
        assertEquals(plain.groupingBy { it.type }.eachCount(), near.groupingBy { it.type }.eachCount(), "round-robin unchanged")
        val sees = near.filter { it.type == WikiSection.SEE }.map { it.name }
        assertEquals(listOf("East See", "Mid See", "West See", "No-coord See"), sees, "nearest first, no coordinates last")
        val fromWest = balanceListings(LISTINGS, Random(42), centre = 50.0 to -0.10).filter { it.type == WikiSection.SEE }.map { it.name }
        assertEquals(listOf("West See", "Mid See", "East See", "No-coord See"), fromWest)
    }

    @Test
    fun `under the ceiling a moved centre changes which listings make the menu`() {
        val many = (1..10).map { Listing("Do$it", WikiSection.DO, "", lat = 50.0, lng = it * 0.01) }
        val east = balanceListings(many, Random(1), maxCandidates = 3, centre = 50.0 to 0.10).map { it.name }
        val west = balanceListings(many, Random(1), maxCandidates = 3, centre = 50.0 to 0.0).map { it.name }
        assertEquals(listOf("Do10", "Do9", "Do8"), east)
        assertEquals(listOf("Do1", "Do2", "Do3"), west)
    }

    @Test
    fun `a fallback centre is no centre`() {
        assertFalse(PinCentre(1, 50.0, 0.0, "x", 0.0, fallback = false).searchFrom == null)
        assertNull(PinCentre(1, 50.0, 0.0, "fallback: 0 geotagged", 0.0, fallback = true).searchFrom)
    }

    private companion object {
        val GEOTAGGED = setOf("Town Museum", "Old Bridge", "River Walk", "Market Cafe")

        // 4 geotagged (one repeated by a marker, deduped), 2 without coordinates.
        val ARTICLE = """
            ==See==
            * {{see|name=Town Museum|lat=50.01|long=0.0|content=local history}}
            * {{see|name=Old Bridge|lat=50.0|long=0.02|content=a stone bridge}}
            * {{see|name=Old Bridge|lat=50.0|long=0.02|content=the same bridge again}}
            * {{see|name=Hidden Chapel|content=no coordinates}}
            ==Do==
            * {{do|name=River Walk|lat=49.99|long=0.01|content=a towpath}}
            ==Eat==
            * {{eat|name=Market Cafe|lat=50.002|long=-0.01|content=breakfasts}}
            * {{eat|name=Corner Bakery|content=no coordinates}}
        """.trimIndent()

        val LISTINGS = listOf(
            Listing("West See", WikiSection.SEE, "", lat = 50.0, lng = -0.09),
            Listing("Mid See", WikiSection.SEE, "", lat = 50.0, lng = 0.0),
            Listing("East See", WikiSection.SEE, "", lat = 50.0, lng = 0.09),
            Listing("No-coord See", WikiSection.SEE, ""),
            Listing("A Do", WikiSection.DO, "", lat = 50.0, lng = 0.05),
            Listing("B Do", WikiSection.DO, ""),
            Listing("An Eat", WikiSection.EAT, "", lat = 50.0, lng = 0.01),
        )
    }
}
