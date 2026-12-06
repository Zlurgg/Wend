package uk.co.zlurgg.game

import uk.co.zlurgg.harness.JitteredCoord
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * S115 — **the reveal and error copy, pinned on both platforms.**
 *
 * These moved to `commonMain` when the iOS front-end needed them, for the reason [ChatItemsTest]
 * exists: a second hand-written copy is a second chance to pick the wrong field. The tests that
 * matter here are the two places where a wrong field is easy to pick and produces a sentence that
 * still reads perfectly — a headline that denies a win the player earned, and a distance line that
 * quotes the LAST guess instead of the closest. S62 shipped the second of those on Android once.
 */
class RevealCopyTest {

    private fun opener(label: String = "Port Fairy, Australia") = OpenerInfo(
        text = "Today was a rainy Saturday.",
        anchorLabel = label,
        pickedItems = emptyList(),
        reserveMenu = emptyList(),
        openerCellId = "cell-1",
        jitteredCoord = JitteredCoord(lat = -38.38, lng = 142.24),
    )

    private fun revealed(
        correctGuess: Boolean = false,
        winReached: Boolean = false,
        best: GuessResult? = null,
        outcome: GameOutcome? = null,
        last: GuessResult? = null,
    ) = GameState(
        phase = Phase.REVEALED,
        opener = opener(),
        correctGuess = correctGuess,
        winReached = winReached,
        bestGuessResult = best,
        outcome = outcome,
        guessResult = last,
    )

    // ── the headline ──────────────────────────────────────────────────────────────────────────

    @Test
    fun `a bullseye is a win`() {
        assertEquals("You got it!", revealed(correctGuess = true).revealCopy()!!.headline)
    }

    @Test
    fun `stopping while ahead is credited without claiming the win`() {
        // S63 — the player who established the country and then asked to be shown the rest still won
        // something, and [winReached] is the only field that says so. S116 keeps that credit and
        // stops it claiming a win the player did not get: this used to read "You got it!".
        assertEquals(
            "You were closing in!",
            revealed(winReached = true, outcome = GameOutcome.GAVE_UP).revealCopy()!!.headline,
        )
    }

    @Test
    fun `running out of guesses is never congratulated`() {
        // S116, the defect a human saw: `winReached` is a LADDER POSITION, not a win. A player who
        // took the country and then ran out at the town was told "You got it!" and shown the answer.
        // Evidence: game-20260904-173228-ko-lipe.json — OUT_OF_GUESSES, matched:false on all four
        // guesses, win_reached:true on all four.
        assertEquals(
            "Out of guesses!",
            revealed(winReached = true, outcome = GameOutcome.OUT_OF_GUESSES).revealCopy()!!.headline,
        )
    }

    @Test
    fun `a bullseye still wins however the game is recorded as ending`() {
        assertEquals(
            "You got it!",
            revealed(correctGuess = true, winReached = true, outcome = GameOutcome.GUESSED_CORRECTLY)
                .revealCopy()!!.headline,
        )
    }

    @Test
    fun `no win reads as the answer being told`() {
        assertEquals("Pip went to…", revealed().revealCopy()!!.headline)
        assertEquals(
            "Pip went to…",
            revealed(outcome = GameOutcome.GAVE_UP).revealCopy()!!.headline,
        )
    }

    // ── the landmark win ──────────────────────────────────────────────────────────────────────

    @Test
    fun `a landmark win says what the player actually found`() {
        // S116 — the guess pin and the answer pin can be 30 km apart on a win, so without this line
        // the reveal reads as broken.
        val won = GuessResult(
            distanceKm = 30.0,
            band = DistanceBand.BULLSEYE,
            landmark = Landmark("Mangshi Cultural and Art Center", 24.45, 98.59),
            landmarkKm = 1.28,
        )
        val copy = revealed(correctGuess = true, outcome = GameOutcome.GUESSED_CORRECTLY, last = won)
            .revealCopy()!!
        assertEquals("You got it!", copy.headline)
        assertTrue(copy.foundVia!!.contains("Mangshi Cultural and Art Center"), copy.foundVia!!)
    }

    @Test
    fun `an ordinary bullseye has no landmark line`() {
        val won = GuessResult(distanceKm = 3.0, band = DistanceBand.BULLSEYE)
        assertNull(
            revealed(correctGuess = true, outcome = GameOutcome.GUESSED_CORRECTLY, last = won)
                .revealCopy()!!.foundVia,
        )
    }

    @Test
    fun `a losing game never shows a landmark line`() {
        // The last guess carries a landmark only when it won; belt and braces on `correctGuess`.
        val stray = GuessResult(
            distanceKm = 30.0,
            band = DistanceBand.BULLSEYE,
            landmark = Landmark("somewhere", 1.0, 1.0),
            landmarkKm = 1.0,
        )
        assertNull(
            revealed(outcome = GameOutcome.OUT_OF_GUESSES, last = stray).revealCopy()!!.foundVia,
        )
    }

    // ── the closest-guess line ────────────────────────────────────────────────────────────────

    @Test
    fun `the distance line quotes the CLOSEST guess`() {
        val best = GuessResult(distanceKm = 12.0, band = DistanceBand.WARM)
        val line = revealed(best = best).revealCopy(usesMiles = false)!!.closest
        assertTrue(line!!.contains("12"), "expected the best distance in: $line")
    }

    @Test
    fun `a game with no committed guess has no distance line`() {
        // Not "~0 km away" — a player who gave up on the first rung never guessed, and a zero here
        // would be a claim rather than an omission.
        assertNull(revealed().revealCopy()!!.closest)
    }

    @Test
    fun `the unit follows the device rather than the game`() {
        // S104 — one rule, one unit, both surfaces.
        val best = GuessResult(distanceKm = 160.0, band = DistanceBand.COLD)
        val metric = revealed(best = best).revealCopy(usesMiles = false)!!.closest!!
        val imperial = revealed(best = best).revealCopy(usesMiles = true)!!.closest!!
        assertTrue(metric != imperial, "the two units produced the same line: $metric")
    }

    // ── the guard ─────────────────────────────────────────────────────────────────────────────

    @Test
    fun `there is nothing to reveal before there is an opener`() {
        assertNull(GameState(phase = Phase.LOADING_OPENER).revealCopy())
    }

    @Test
    fun `the answer is the anchor label`() {
        assertEquals("Port Fairy, Australia", revealed().revealCopy()!!.anchorLabel)
    }

    // ── the error copy ────────────────────────────────────────────────────────────────────────

    @Test
    fun `every named kind gets its own headline`() {
        val headlines = ErrorKind.entries.map { errorCopy(it, null).headline }
        assertEquals(headlines.size, headlines.toSet().size, "two kinds share a headline: $headlines")
    }

    @Test
    fun `only UNKNOWN falls back to the raw engine string`() {
        // iOS showed `errorDetail` for every kind before this existed. A named kind has something
        // better to say, and a stack-shaped string under a plain sentence helps nobody.
        assertEquals("boom", errorCopy(ErrorKind.UNKNOWN, "boom").detail)
        assertEquals("boom", errorCopy(null, "boom").detail)
        for (kind in ErrorKind.entries - ErrorKind.UNKNOWN) {
            assertTrue(
                errorCopy(kind, "boom").detail?.contains("boom") != true,
                "$kind leaked the raw detail",
            )
        }
    }
}
