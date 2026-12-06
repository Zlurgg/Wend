package uk.co.zlurgg.game

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * S125 — [revealBounds], the reveal camera's box.
 *
 * The fix is scoped to one case, so the FIRST test here is the control row: every pair that does not
 * cross the antimeridian must come back byte-identical to the arithmetic this replaced. Without that
 * this is a new framing policy rather than a repair, and a playtest could not tell which of the two
 * it was reading ([[feedback-verify-the-control-is-held]]; S111 — exonerate by differential, not by
 * argument).
 */
class RevealBoundsTest {

    /**
     * The iOS `frameTheReveal` arithmetic as it stood before S125, transcribed rather than
     * paraphrased. A differential is only worth as much as the fidelity of the thing on the other
     * side of it, so this is the formula from `GuessMapView.swift`, not a tidied version.
     */
    private fun legacyBox(guess: LatLng, answer: LatLng): DoubleArray {
        val padLat = max(abs(guess.lat - answer.lat) * 0.3, 1.0)
        val padLng = max(abs(guess.lng - answer.lng) * 0.3, 1.0)
        return doubleArrayOf(
            min(guess.lat, answer.lat) - padLat,
            max(guess.lat, answer.lat) + padLat,
            min(guess.lng, answer.lng) - padLng,
            max(guess.lng, answer.lng) + padLng,
        )
    }

    private fun assertClose(expected: Double, actual: Double, what: String) {
        assertTrue(abs(expected - actual) < 1e-9, "$what: expected $expected, got $actual")
    }

    // ── The control row ──────────────────────────────────────────────────────────────────────────

    @Test
    fun `every non-crossing pair is byte-identical to the arithmetic it replaces`() {
        // A spread over both hemispheres, deliberately including pairs that are far apart in
        // longitude but still short the ordinary way round — 170° apart is the boundary case that
        // must NOT be treated as a crossing.
        val pairs = listOf(
            LatLng(51.5, -0.12) to LatLng(48.85, 2.35),      // London / Paris — a near miss
            LatLng(40.7, -74.0) to LatLng(34.05, -118.24),   // New York / Los Angeles
            LatLng(-33.87, 151.2) to LatLng(-37.81, 144.96), // Sydney / Melbourne
            LatLng(55.75, 37.62) to LatLng(-34.6, -58.38),   // Moscow / Buenos Aires
            LatLng(0.0, -85.0) to LatLng(0.0, 85.0),         // exactly 170° apart, no crossing
        )
        for ((guess, answer) in pairs) {
            val legacy = legacyBox(guess, answer)
            val bounds = revealBounds(guess, answer)!!
            val label = "${guess.lng} → ${answer.lng}"
            assertClose(legacy[0], bounds.south, "south $label")
            assertClose(legacy[1], bounds.north, "north $label")
            assertClose(legacy[2], bounds.west, "west $label")
            assertClose(legacy[3], bounds.east, "east $label")
            assertTrue(!bounds.crossesAntimeridian, "should not cross: $label")
        }
    }

    // ── The case it exists for ───────────────────────────────────────────────────────────────────

    @Test
    fun `the S123 near-antipodal pair turns out to CROSS — and the old arithmetic mis-framed it`() {
        // Mangshi 98.36°E against New Orleans 90.07°W is 188.43° apart the ordinary way round, so
        // the short way is 171.57° **across the Pacific**. This is the pair the whole `path` arm was
        // built to explain (S124: the arrow reads 9° N because the way runs over the pole) — and the
        // reveal that had to carry that explanation was being framed the long way round by 17°.
        val bounds = revealBounds(LatLng(24.27, 98.36), LatLng(29.95, -90.07))!!
        assertTrue(bounds.crossesAntimeridian, "the S123 pair crosses and must be marked as such")
        assertClose(171.57, ((bounds.east - bounds.west) - 2.0 * 171.57 * 0.3), "the short span")
    }

    @Test
    fun `a pacific pair is framed the SHORT way and not the long one`() {
        // −170 against +170 is 20° apart across the antimeridian, and the old arithmetic called it
        // 340° apart and then padded that to a 544° span.
        val bounds = revealBounds(LatLng(0.0, -170.0), LatLng(0.0, 170.0))!!
        assertTrue(bounds.crossesAntimeridian, "the box must be marked as crossing")
        // 20° of separation, padded by 30% (6°) on each side.
        assertClose(164.0, bounds.west, "west")
        assertClose(196.0, bounds.east, "east")
        assertClose(32.0, bounds.east - bounds.west, "span")
    }

    @Test
    fun `the crossing box actually contains both pins`() {
        // The property that matters, stated independently of the numbers above: each pin's longitude,
        // unwrapped into the box's frame, falls inside it. A box that is "short" but excludes a pin
        // would be worse than the long way round.
        val guess = LatLng(10.0, -175.0)
        val answer = LatLng(-5.0, 178.0)
        val bounds = revealBounds(guess, answer)!!
        for (lng in listOf(guess.lng, answer.lng)) {
            val unwrapped = if (lng < bounds.west) lng + 360.0 else lng
            assertTrue(
                unwrapped >= bounds.west - 1e-9 && unwrapped <= bounds.east + 1e-9,
                "pin at $lng is outside [${bounds.west}, ${bounds.east}]",
            )
        }
        assertTrue(bounds.south <= -5.0 && bounds.north >= 10.0, "the pins must be inside vertically")
    }

    @Test
    fun `the west edge is always a legal longitude`() {
        // The east edge is allowed past 180 by design; the west edge never is, because a renderer
        // needs one end of the box to be an ordinary coordinate to anchor on.
        val cases = listOf(
            LatLng(0.0, -179.9) to LatLng(0.0, 179.9),
            LatLng(0.0, 179.9) to LatLng(0.0, -179.9),
            LatLng(0.0, 180.0) to LatLng(0.0, -180.0),
            LatLng(0.0, -0.001) to LatLng(0.0, 0.001),
        )
        for ((guess, answer) in cases) {
            val bounds = revealBounds(guess, answer)!!
            assertTrue(
                bounds.west >= -180.0 && bounds.west <= 180.0,
                "west ${bounds.west} out of range for ${guess.lng} → ${answer.lng}",
            )
        }
    }

    // ── The rails that were already there and must survive ───────────────────────────────────────

    @Test
    fun `the pad floor still keeps a near miss off a street corner`() {
        // Two pins ~3 km apart. Without the floor this fits to a block and says nothing about how
        // close the guess was — the reason the floor exists at all.
        val bounds = revealBounds(LatLng(51.5000, -0.1200), LatLng(51.5200, -0.1000))!!
        assertTrue(bounds.north - bounds.south >= 2.0, "latitude span ${bounds.north - bounds.south}")
        assertTrue(bounds.east - bounds.west >= 2.0, "longitude span ${bounds.east - bounds.west}")
    }

    @Test
    fun `the span never exceeds one turn of the planet`() {
        // A near-antipodal pair pads to more than 360° if nothing stops it, and a camera asked to
        // show 1.5 worlds is undefined rather than merely wide.
        val bounds = revealBounds(LatLng(0.0, 0.0), LatLng(0.0, 179.99))!!
        assertTrue(bounds.east - bounds.west <= 360.0 + 1e-9, "span ${bounds.east - bounds.west}")
    }

    @Test
    fun `latitude is clamped to what web mercator can draw`() {
        val bounds = revealBounds(LatLng(89.0, 0.0), LatLng(-89.0, 10.0))!!
        assertTrue(bounds.north <= 85.0, "north ${bounds.north}")
        assertTrue(bounds.south >= -85.0, "south ${bounds.south}")
    }

    @Test
    fun `one pin or none is the caller's decision rather than this one's`() {
        assertNull(revealBounds(null, LatLng(0.0, 0.0)))
        assertNull(revealBounds(LatLng(0.0, 0.0), null))
        assertNull(revealBounds(null, null))
    }

    @Test
    fun `the frame does not depend on which pin is the guess`() {
        // The reveal shows two pins; which one the player dropped is not a geometric property, so
        // swapping them must not move the camera.
        val a = LatLng(24.27, 98.36)
        val b = LatLng(29.95, -90.07)
        val forward = revealBounds(a, b)!!
        val reversed = revealBounds(b, a)!!
        // Compared with a tolerance rather than by `assertEquals` on the data class: the two orders
        // reach the same box by different subtractions, so they agree to ~1e-14 and not to the bit.
        assertClose(forward.south, reversed.south, "south")
        assertClose(forward.north, reversed.north, "north")
        assertClose(forward.west, reversed.west, "west")
        assertClose(forward.east, reversed.east, "east")
    }
}
