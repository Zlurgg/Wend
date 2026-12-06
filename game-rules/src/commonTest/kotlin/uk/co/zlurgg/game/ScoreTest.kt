package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ScoreTest {

    @Test
    fun `a win on the first pin is the maximum`() {
        assertEquals(SCORE_MAX, gameScore(won = true, closestKm = 3.0, guesses = 1, rungs = 3))
    }

    @Test
    fun `a win takes the whole distance half whatever its distance`() {
        assertEquals(
            gameScore(won = true, closestKm = 0.0, guesses = 2, rungs = 3),
            gameScore(won = true, closestKm = 40.0, guesses = 2, rungs = 3),
        )
    }

    @Test
    fun `each pin after the first costs an even share of the guess half`() {
        // 50 for the win, and 50 · (1 − 3/9) = 33.3 for guesses.
        assertEquals(83, gameScore(won = true, closestKm = 0.0, guesses = 4, rungs = 3))
    }

    @Test
    fun `a win on the last pin the ladder allows keeps a share of the guess half`() {
        // 50 · (1 − 8/9) = 5.6.
        assertEquals(56, gameScore(won = true, closestKm = 0.0, guesses = 9, rungs = 3))
    }

    @Test
    fun `a miss earns none of the guess half`() {
        // 50 / e = 18.39, and nothing for guesses however few.
        assertEquals(18, gameScore(won = false, closestKm = SCORE_DISTANCE_SCALE_KM, guesses = 1, rungs = 3))
    }

    @Test
    fun `no pin scores zero`() {
        assertEquals(0, gameScore(won = false, closestKm = null, guesses = 0, rungs = 3))
    }

    @Test
    fun `any win outscores any miss`() {
        val slowestWin = gameScore(won = true, closestKm = 0.0, guesses = 9, rungs = 3)
        val bestMiss = gameScore(won = false, closestKm = 0.0, guesses = 1, rungs = 3)
        assertTrue(slowestWin > bestMiss, "win $slowestWin, miss $bestMiss")
    }

    @Test
    fun `a miss scores less the further away it is`() {
        val near = gameScore(won = false, closestKm = 10.0, guesses = 9, rungs = 3)
        val far = gameScore(won = false, closestKm = 5000.0, guesses = 9, rungs = 3)
        assertTrue(near > far, "near $near, far $far")
    }

    @Test
    fun `more pins than the ladder allows cannot go below the distance half`() {
        assertEquals(50, gameScore(won = true, closestKm = 0.0, guesses = 20, rungs = 3))
    }
}
