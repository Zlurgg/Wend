package uk.co.zlurgg.platform

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * S111 — reads the instrument against the one it replaced, because this one writes into the CORPUS.
 *
 * `formatFixed(pin.lat, 4)` builds the recorded guess text `pin(lat,lng) BAND Nkm`, which
 * `tools/read_ladder.py` parses and every clue-side row in this project is derived from. It replaced
 * `"%.4f".format(...)`, which is JVM-only. A formatter that were merely *close* would shift the
 * corpus underneath the only instrument that reads it — silently, and in a way no failing test would
 * announce.
 *
 * So it is checked digit-for-digit against the JVM formatter, over the coordinate range the game
 * actually uses plus the boundaries a hand-rolled rounder gets wrong. This can only live in
 * `androidHostTest`: the oracle is exactly what `commonMain` may no longer reach.
 */
class FormatFixedCrossCheck {

    private fun oracle(v: Double, d: Int) = "%.${d}f".format(v)

    @Test
    fun `matches the JVM formatter across the whole coordinate range`() {
        val rng = Random(20260903)   // fixed seed: a failing case must be reproducible
        var checked = 0
        repeat(20_000) {
            val lat = rng.nextDouble(-90.0, 90.0)
            val lng = rng.nextDouble(-180.0, 180.0)
            assertEquals(oracle(lat, 4), formatFixed(lat, 4), "lat $lat")
            assertEquals(oracle(lng, 4), formatFixed(lng, 4), "lng $lng")
            assertEquals(oracle(lat, 2), formatFixed(lat, 2), "lat2 $lat")
            checked += 3
        }
        assertEquals(60_000, checked)
    }

    @Test
    fun `matches on the values a hand-rolled rounder gets wrong`() {
        val awkward = listOf(
            0.0, -0.0, 1.0, -1.0,
            0.00005, -0.00005, 0.000049999, 0.5, 1.5, 2.5, -0.5, -1.5,
            51.45, -2.598, 53.959, -1.0815, 34.061, -4.9787,   // real anchors from the S111 runs
            9.99995, 99.99995, 0.99995, -0.99995,
            180.0, -180.0, 90.0, -90.0,
            1e-9, -1e-9, 123456.789012,
        )
        for (v in awkward) for (d in listOf(0, 2, 4)) {
            assertEquals(oracle(v, d), formatFixed(v, d), "value=$v decimals=$d")
        }
    }

    @Test
    fun `the real recorded-guess string is byte-identical to what the JVM produced`() {
        // The exact expression from `GameSession.recordGuess`, which read_ladder.py parses.
        val lat = 51.4500; val lng = -2.5980
        assertEquals(
            "pin(${"%.4f".format(lat)},${"%.4f".format(lng)}) WARM 42km",
            "pin(${formatFixed(lat, 4)},${formatFixed(lng, 4)}) WARM 42km",
        )
    }
}
