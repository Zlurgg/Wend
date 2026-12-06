package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GuessScoringTest {

    // Reference coords
    private val london = 51.5074 to -0.1278
    private val paris = 48.8566 to 2.3522
    private val cambridge = 52.2053 to 0.1218
    private val newYork = 40.7128 to -74.0060

    private fun km(a: Pair<Double, Double>, b: Pair<Double, Double>) =
        haversineKm(a.first, a.second, b.first, b.second)

    @Test
    fun `haversine matches known great-circle distances within 1 percent`() {
        assertClose(343.0, km(london, paris), tolFrac = 0.01)     // ~344 km
        assertClose(79.0, km(london, cambridge), tolFrac = 0.02)  // ~79 km
        assertClose(5570.0, km(london, newYork), tolFrac = 0.01)  // ~5570 km
    }

    @Test
    fun `same point is zero distance and a bullseye`() {
        assertEquals(0.0, km(london, london), 0.0001)
        assertTrue(scoreGuess(london.first, london.second, london.first, london.second).isCorrect)
    }

    @Test
    fun `bands map distances to the right rung`() {
        assertEquals(DistanceBand.BULLSEYE, DistanceBand.forDistance(0.0))
        assertEquals(DistanceBand.BULLSEYE, DistanceBand.forDistance(25.0))    // inclusive upper bound
        assertEquals(DistanceBand.HOT, DistanceBand.forDistance(79.0))         // London-Cambridge
        assertEquals(DistanceBand.WARM, DistanceBand.forDistance(343.0))       // London-Paris
        assertEquals(DistanceBand.LUKEWARM, DistanceBand.forDistance(1_200.0))
        assertEquals(DistanceBand.COLD, DistanceBand.forDistance(3_000.0))
        assertEquals(DistanceBand.FROZEN, DistanceBand.forDistance(5_570.0))   // London-NYC
    }

    @Test
    fun `scoreGuess reports distance and band together`() {
        val r = scoreGuess(london.first, london.second, paris.first, paris.second)
        assertEquals(DistanceBand.WARM, r.band)
        assertClose(343.0, r.distanceKm, tolFrac = 0.01)
        assertTrue(!r.isCorrect)  // Paris is not a bullseye on London
    }

    @Test
    fun `haversine is symmetric`() {
        assertEquals(km(london, newYork), km(newYork, london), 0.0001)
    }

    @Test
    fun `bearing points the cardinal way 0=N 90=E 180=S 270=W`() {
        // From the equator/prime-meridian origin toward each nearby cardinal neighbour.
        assertClose(0.0, bearingDegrees(0.0, 0.0, 1.0, 0.0), tolFrac = 0.001)       // due north
        assertClose(90.0, bearingDegrees(0.0, 0.0, 0.0, 1.0), tolFrac = 0.001)      // due east
        assertClose(180.0, bearingDegrees(0.0, 0.0, -1.0, 0.0), tolFrac = 0.001)    // due south
        assertClose(270.0, bearingDegrees(0.0, 0.0, 0.0, -1.0), tolFrac = 0.001)    // due west
    }

    @Test
    fun `bearing is always in 0 until 360`() {
        val b = bearingDegrees(london.first, london.second, newYork.first, newYork.second)
        assertTrue(b in 0.0..360.0, "bearing $b out of range")
    }

    private fun assertClose(expected: Double, actual: Double, tolFrac: Double) {
        val tol = expected * tolFrac
        assertTrue(
            kotlin.math.abs(expected - actual) <= tol,
            "expected ~$expected (±${tol}), got $actual",
        )
    }

    // ── S116 — the union-of-discs win region ────────────────────────────────────────────────────
    //
    // Coordinates are the REAL ones from `game-20260905-093148-mangshi.json`, the playtest game that
    // forced the rule. Answer 24.27/98.36; the opener named three venues, the nearest 30.7 km away;
    // the player's last pin was 30.0 km from the answer and 1.28 km from one of them.

    private val mangshi = 24.27 to 98.36
    private val mangshiFinalPin = 24.4386 to 98.5916
    private val mangshiNamed = listOf(
        Landmark("Mangshi Cultural and Art Center", 24.45, 98.59),   // 30.7 km from the answer
        Landmark("Dai Tea House", 24.4539, 98.5891),                 // 30.9 km
        Landmark("Tree Encased Pagoda", 24.26, 98.35),               //  1.5 km
        Landmark("Mangshi Night Bar", 24.00041, 98.8607),            // 59.0 km
    )

    @Test
    fun `the mangshi pin loses on the answer disc alone and wins on a named place`() {
        val without = scoreGuess(
            mangshiFinalPin.first, mangshiFinalPin.second, mangshi.first, mangshi.second,
        )
        assertTrue(!without.isCorrect, "30 km from the answer is outside the 25 km bullseye")
        assertEquals(null, without.landmark)

        val with = scoreGuess(
            mangshiFinalPin.first, mangshiFinalPin.second, mangshi.first, mangshi.second,
            landmarks = mangshiNamed,
        )
        assertTrue(with.isCorrect, "1.28 km from a place Pip named is a win")
        assertEquals("Mangshi Cultural and Art Center", with.landmark?.name)
    }

    @Test
    fun `a landmark win keeps the true distance to the answer and picks the NEAREST landmark`() {
        val r = scoreGuess(
            mangshiFinalPin.first, mangshiFinalPin.second, mangshi.first, mangshi.second,
            landmarks = mangshiNamed,
        )
        // distanceKm and band disagree BY DESIGN — the record has to keep saying 30 km.
        assertClose(30.0, r.distanceKm, tolFrac = 0.02)
        assertEquals(DistanceBand.BULLSEYE, r.band)
        // Two landmarks are in range (1.28 km and 1.72 km); the closer one is reported.
        assertClose(1.28, r.landmarkKm ?: -1.0, tolFrac = 0.05)
    }

    @Test
    fun `no landmarks reproduces the pre-S116 reading exactly`() {
        for (d in listOf(0.0, 10.0, 24.0, 26.0, 200.0, 3000.0)) {
            val p = destinationPoint(mangshi.first, mangshi.second, 37.0, d)
            val before = DistanceBand.forDistance(d, null, DistanceBand.BULLSEYE.maxKm)
            val after = scoreGuess(p.lat, p.lng, mangshi.first, mangshi.second)
            assertEquals(before, after.band, "band moved at $d km with no landmarks")
            assertEquals(null, after.landmark)
        }
    }

    @Test
    fun `the rule is inert when the named places are already inside the bullseye`() {
        // The ~96% case: everything Pip named sits on top of the answer, so nothing widens.
        val close = listOf(Landmark("Tree Encased Pagoda", 24.26, 98.35))
        val miss = destinationPoint(mangshi.first, mangshi.second, 90.0, 40.0)
        val r = scoreGuess(miss.lat, miss.lng, mangshi.first, mangshi.second, landmarks = close)
        assertTrue(!r.isCorrect, "40 km out is still a miss when the named place is 1.5 km away")
        assertEquals(null, r.landmark)
    }

    @Test
    fun `an ordinary bullseye reports no landmark even when one is in range`() {
        val r = scoreGuess(24.26, 98.35, mangshi.first, mangshi.second, landmarks = mangshiNamed)
        assertTrue(r.isCorrect)
        assertEquals(null, r.landmark, "the answer's own disc won it; the landmark field is the OTHER case")
    }

    @Test
    fun `the landmark radius is an inclusive boundary`() {
        val lm = Landmark("far venue", 24.45, 98.59)
        for ((offset, shouldWin) in listOf(9.9 to true, 10.0 to true, 10.5 to false)) {
            val p = destinationPoint(lm.lat, lm.lng, 12.0, offset)
            val r = scoreGuess(
                p.lat, p.lng, mangshi.first, mangshi.second,
                landmarks = listOf(lm), landmarkRadiusKm = 10.0,
            )
            assertEquals(shouldWin, r.isCorrect, "$offset km from the landmark")
        }
    }

    // ── the gate ────────────────────────────────────────────────────────────────────────────────
    //
    // The real defect from `game-20260901-114730-cozumel.json`: a dropped minus in the longitude
    // puts a Cozumel dive shop in the Bay of Bengal, 15,418 km away. Ungated it would make a pin off
    // Odisha a win for a game whose answer is Mexico.

    private val cozumel = 20.4167 to -86.9167
    private val saltyEndeavorsBrokenSign = Landmark("Salty Endeavors Scuba Center", 20.4918, 86.94948)

    @Test
    fun `a landmark with a broken coordinate creates no win area`() {
        val r = scoreGuess(
            saltyEndeavorsBrokenSign.lat, saltyEndeavorsBrokenSign.lng,
            cozumel.first, cozumel.second,
            landmarks = listOf(saltyEndeavorsBrokenSign),
        )
        assertTrue(!r.isCorrect, "a pin ON the broken coordinate must not win")
        assertEquals(null, r.landmark)
    }

    @Test
    fun `the gate keeps the sound coordinates and drops only the broken one`() {
        val sound = Landmark("San Gervasio", 20.504829, -86.825637)   // 13.6 km from the answer
        val (kept, dropped) = landmarksInPlay(
            cozumel.first, cozumel.second, listOf(sound, saltyEndeavorsBrokenSign),
        )
        assertEquals(listOf("San Gervasio"), kept.map { it.name })
        assertEquals(listOf("Salty Endeavors Scuba Center"), dropped.map { it.name })
    }

    @Test
    fun `the gate discards a sign flip rather than repairing it`() {
        // Flipping the longitude would put it 9 km from the answer — inside the bullseye. Inventing
        // that correction would be fitting the data to the expected answer, so it is NOT done.
        val (kept, _) = landmarksInPlay(
            cozumel.first, cozumel.second, listOf(saltyEndeavorsBrokenSign),
        )
        assertTrue(kept.isEmpty())
    }

    @Test
    fun `the gate bound clears the farthest legitimate fed item on record`() {
        // 162.7 km, the corpus maximum across 2,678 fed items once the four broken ones are removed.
        val far = destinationPoint(mangshi.first, mangshi.second, 200.0, 162.7)
        val (kept, _) = landmarksInPlay(
            mangshi.first, mangshi.second, listOf(Landmark("a real, distant listing", far.lat, far.lng)),
        )
        assertEquals(1, kept.size, "a legitimate 162.7 km listing must survive the 200 km gate")
    }

    @Test
    fun `the landmark disc scales with the country like the bullseye`() {
        // S123 — **THIS REVERSES S116**, which set the disc to a flat 25 km after the user removed
        // a cap at the bullseye. What that missed is a country smaller than the disc: in Luxembourg
        // (2,593 km², ~51 km across) the bullseye is 5 km and the disc was 25, so the S123 playtest
        // pinned Luxembourg City — 14 km from the answer, 10.6 km from a named park — and was told
        // "that's exactly where I went". Palau is the same shape and is the fixture here.
        //
        // What S116 was protecting still holds: a pin ON a named place wins where the ANSWER's own
        // disc refuses it (below), and the warmth ladder is untouched at any radius (next test).
        val koror = 7.3436 to 134.4886
        val named = Landmark("a Koror listing", 7.35, 134.50)
        val inside = destinationPoint(named.lat, named.lng, 45.0, 4.0)
        val won = scoreGuess(
            inside.lat, inside.lng, koror.first, koror.second,
            bullseyeKm = 5.0, landmarks = listOf(named),
        )
        assertTrue(won.isCorrect, "a pin on a named place wins though the ANSWER is further than 5 km")
        assertEquals("a Koror listing", won.landmark?.name)

        val outside = destinationPoint(named.lat, named.lng, 45.0, 8.0)
        val lost = scoreGuess(
            outside.lat, outside.lng, koror.first, koror.second,
            bullseyeKm = 5.0, landmarks = listOf(named),
        )
        assertFalse(lost.isCorrect, "8 km from a named place must not win where the bullseye is 5 km")
        assertNull(lost.landmark)

        // One decision, stated once: the two radii are the same number.
        assertEquals(bullseyeRadiusKm(2_593.05), landmarkRadiusKmFor(2_593.05))
        assertEquals(DistanceBand.BULLSEYE.maxKm, landmarkRadiusKmFor(9_830_000.0))
    }

    @Test
    fun `a landmark win takes nothing from the warmth ladder`() {
        // The whole reason this route was chosen over widening the bullseye: a pin that is NOT on a
        // named place keeps the exact band its true distance earns, at any landmark radius.
        val far = Landmark("somewhere Pip named", 24.45, 98.59)
        for (d in listOf(30.0, 120.0, 400.0, 1_500.0)) {
            // Aim away from the landmark so only the answer distance is in play.
            val p = destinationPoint(mangshi.first, mangshi.second, 240.0, d)
            val bare = scoreGuess(p.lat, p.lng, mangshi.first, mangshi.second)
            val withLm = scoreGuess(
                p.lat, p.lng, mangshi.first, mangshi.second,
                landmarks = listOf(far), landmarkRadiusKm = 25.0,
            )
            assertEquals(bare.band, withLm.band, "band moved at $d km because a landmark existed")
        }
    }

    @Test
    fun `the default landmark radius matches the bullseye ceiling`() {
        assertEquals(DistanceBand.BULLSEYE.maxKm, LANDMARK_RADIUS_KM)
    }

    @Test
    fun `the second band read cannot take a landmark win away`() {
        // The shipped bug: `provisional.copy(band = forDistance(distanceKm, ...))` recomputes from
        // the distance alone, so a BULLSEYE won at 30 km came back HOT and the game never ended.
        val won = scoreGuess(
            mangshiFinalPin.first, mangshiFinalPin.second, mangshi.first, mangshi.second,
            landmarks = mangshiNamed,
        )
        assertTrue(won.isCorrect)
        val reread = won.rebandedAt(spanKm = 900.0, bullseyeKm = 25.0)
        assertTrue(reread.isCorrect, "the re-read discarded a landmark win")
        assertEquals(won.landmark, reread.landmark)
        assertEquals(won.distanceKm, reread.distanceKm)
    }

    @Test
    fun `the second band read still rescales an ordinary miss`() {
        val p = destinationPoint(mangshi.first, mangshi.second, 240.0, 400.0)
        val miss = scoreGuess(p.lat, p.lng, mangshi.first, mangshi.second)
        assertTrue(!miss.isCorrect)
        // 400 km against a 900 km span is a different band from 400 km against the global table.
        val global = miss.rebandedAt(spanKm = null, bullseyeKm = 25.0)
        val withinRung = miss.rebandedAt(spanKm = 900.0, bullseyeKm = 25.0)
        assertEquals(DistanceBand.forDistance(400.0, null, 25.0), global.band)
        assertEquals(DistanceBand.forDistance(400.0, 900.0, 25.0), withinRung.band)
        assertTrue(global.band != withinRung.band, "the rescale must still happen for a miss")
    }
}
