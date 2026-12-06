package uk.co.zlurgg.game

import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * The demo's score, out of [SCORE_MAX]: half for distance, half for guesses (user, S145). The most a game
 * can score is a win on the first pin.
 *
 * - **Distance, [SCORE_HALF] → 0:** a win is the full half, whatever the distance, because hitting the mark
 *   is the win (user, S144). Otherwise the closest committed pin scores
 *   `SCORE_HALF · e^(−km / SCORE_DISTANCE_SCALE_KM)`. No pin scores nothing.
 * - **Guesses, [SCORE_HALF] → 0, a win only:** the full half less an even share for each pin after the first,
 *   out of the most pins the ladder allows ([GUESSES_PER_RUNG] per rung). A miss earns none of it, so a win
 *   always outscores a miss and giving up early never beats finishing.
 *
 * Clues are not counted (user, S145): one served after a miss is the same information as one asked for, and
 * clues do not carry the same amount of information as each other, so an even per-clue cost measured nothing.
 */
fun gameScore(won: Boolean, closestKm: Double?, guesses: Int, rungs: Int): Int {
    val distance = when {
        won -> SCORE_HALF
        closestKm == null -> 0.0
        else -> SCORE_HALF * exp(-closestKm.coerceAtLeast(0.0) / SCORE_DISTANCE_SCALE_KM)
    }
    val most = (GUESSES_PER_RUNG * rungs).coerceAtLeast(1)
    val spent = if (won) SCORE_HALF * (1.0 - (guesses - 1).coerceIn(0, most).toDouble() / most) else 0.0
    return (distance + spent).roundToInt()
}

const val SCORE_MAX = 100
private const val SCORE_HALF = SCORE_MAX / 2.0

/**
 * The distance at which a miss keeps 1/e (37%) of the distance half: 18 points at 1,500 km, 7 at 3,000 km, and
 * 47 at 100 km. A demo constant picked at S144, not measured. The first batch's pins are what would move it.
 */
const val SCORE_DISTANCE_SCALE_KM = 1500.0
