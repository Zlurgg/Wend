package uk.co.zlurgg.game

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * S124 — [greatCirclePath], the line that makes the S63 arrow legible.
 *
 * The arrow has always been right; from a near-antipodal guess it reads wrong, because the shortest
 * way runs over the pole and Mercator hides that. These tests pin the two properties a drawn path
 * needs and nothing about how it looks: **it is the same geodesic the arrow points along**, and **it
 * never asks the renderer to draw a line across the whole map**.
 */
class GreatCirclePathTest {

    // The real answer coord of `game-20260905-093148-mangshi.json`, the same anchor
    // `GuessScoringTest` uses, against New Orleans — the near-antipodal pair from the S123 playtest.
    private val mangshi = LatLng(24.27, 98.36)
    private val newOrleans = LatLng(29.9511, -90.0715)
    private val london = LatLng(51.5074, -0.1278)
    private val newYork = LatLng(40.7128, -74.0060)

    private fun km(a: LatLng, b: LatLng) = haversineKm(a.lat, a.lng, b.lat, b.lng)

    @Test
    fun `the path starts on the pin and ends on the answer`() {
        val segments = greatCirclePath(london, newYork)
        val first = segments.first().first()
        val last = segments.last().last()
        assertEquals(london, first, "the line must leave the pin it is drawn from")
        // Exactly, not approximately: the walk accumulates drift and the line has to land ON the
        // answer pin rather than beside it.
        assertEquals(newYork, last, "the line must land on the answer")
    }

    @Test
    fun `every vertex lies on the geodesic between the two points`() {
        // A point is ON the great circle between A and B exactly when the two legs sum to the whole.
        // This is the invariant that makes the line and the arrow the same claim: any other curve —
        // a rhumb line, a straight Mercator chord — is longer.
        val total = km(london, newYork)
        for (p in greatCirclePath(london, newYork).flatten()) {
            val viaP = km(london, p) + km(p, newYork)
            assertTrue(
                abs(viaP - total) < 1.0,
                "vertex $p is off the geodesic: $viaP km via it against $total km direct",
            )
        }
    }

    @Test
    fun `the near-antipodal path leaves heading north — exactly as the arrow says`() {
        // THE case this was built for. Mangshi → New Orleans: the great-circle bearing is ~9°, the
        // rhumb bearing ~88°. A player reading the arrow as "go east" is reading a correct number on
        // a projection that hides what it means, so the line has to show the northward departure.
        val bearing = bearingDegrees(mangshi.lat, mangshi.lng, newOrleans.lat, newOrleans.lng)
        assertTrue(bearing < 20.0 || bearing > 340.0, "expected a near-north bearing, got $bearing")

        val start = greatCirclePath(mangshi, newOrleans).first()
        assertTrue(
            start[1].lat > start[0].lat,
            "the path must climb away from the pin, matching the arrow; got ${start[0]} → ${start[1]}",
        )
    }

    @Test
    fun `a path crossing the antimeridian is split and the halves meet at the edge`() {
        val segments = greatCirclePath(mangshi, newOrleans)
        assertEquals(2, segments.size, "a Pacific crossing must be cut, not drawn back across the map")

        val exit = segments[0].last()
        val entry = segments[1].first()
        assertEquals(180.0, abs(exit.lng), 1e-9, "the first half must run to the map edge")
        assertEquals(180.0, abs(entry.lng), 1e-9, "the second half must resume at the other edge")
        assertTrue(exit.lng == -entry.lng, "the halves must meet on opposite edges")
        // Same latitude on both sides, or the line visibly steps at the seam.
        assertEquals(exit.lat, entry.lat, 1e-9, "the crossing latitude must match across the seam")
    }

    @Test
    fun `no segment ever jumps more than 180 degrees of longitude`() {
        // The renderer invariant, stated directly: this is what a streak across the map looks like in
        // the data. Checked on a crossing pair AND a non-crossing one, so it cannot pass by accident.
        for (pair in listOf(mangshi to newOrleans, london to newYork, newOrleans to mangshi)) {
            for (segment in greatCirclePath(pair.first, pair.second)) {
                for (i in 1 until segment.size) {
                    val delta = abs(segment[i].lng - segment[i - 1].lng)
                    assertTrue(delta <= 180.0, "segment jumps $delta° of longitude at vertex $i")
                }
            }
        }
    }

    @Test
    fun `a path that does not cross the antimeridian is a single segment`() {
        assertEquals(1, greatCirclePath(london, newYork).size)
    }

    @Test
    fun `coincident and near-coincident points draw nothing`() {
        assertTrue(greatCirclePath(london, london).isEmpty(), "a zero-length path has nothing to draw")
        // Under a kilometre the chord IS the arc at screen resolution, and the bearing between two
        // all-but-identical points is numerically meaningless.
        val next = destinationPoint(london.lat, london.lng, 90.0, 0.2)
        assertTrue(greatCirclePath(london, next).isEmpty(), "a 200 m path is not worth a line")
    }

    @Test
    fun `the sample count is honoured and the path is dense enough to look curved`() {
        val coarse = greatCirclePath(london, newYork, samples = 4)
        assertEquals(5, coarse.flatten().size, "4 steps is 5 vertices when nothing is split")
        assertEquals(GREAT_CIRCLE_SAMPLES + 1, greatCirclePath(london, newYork).flatten().size)
    }
}
