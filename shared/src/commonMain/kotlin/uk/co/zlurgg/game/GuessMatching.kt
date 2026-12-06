package uk.co.zlurgg.game

/**
 * Session 13a — guess-validation token extraction. Sibling to
 * [uk.co.zlurgg.harness.anchorTokens]; designed for the user-facing
 * guess-matching path, not leak detection.
 *
 * Two differences from `anchorTokens()`:
 *  1. Generic geographic words (`town`, `lake`, `district`, ...) are dropped so
 *     a guess of "Town" can't win against `Edinburgh Old Town` and "Lake" can't
 *     win against `Lake District / Keswick`.
 *  2. Single-word tokens shorter than 5 chars are dropped (the full label and
 *     `/`-split halves are always kept regardless of length, so "York" still
 *     matches).
 *
 * Match semantics ([matchesGuess]) are **unidirectional**: the guess must
 * contain a token, not the other way around. The scorer's bidirectional match
 * is over-permissive for guess validation — it would let "town" win against
 * "Edinburgh Old Town" because the longer string contains the shorter.
 *
 * See decision 8 in `docs/handovers/session-13a-guess-game-ui.md` for the
 * seed-list trace table and the rejected alternatives.
 */
internal fun guessTokens(anchorLabel: String): List<String> {
    val tokens = mutableListOf<String>()
    val halves = anchorLabel.split('/').map { it.trim() }.filter { it.isNotEmpty() }
    halves.forEach { tokens.add(it) }
    halves.forEach { half ->
        half.split(Regex("\\s+"))
            .filter { it.length >= MIN_SINGLE_WORD_TOKEN_LEN && it.lowercase() !in GUESS_STOP_WORDS }
            .forEach { tokens.add(it) }
    }
    return tokens.distinct()
}

internal fun matchesGuess(guess: String, anchorLabel: String): Boolean {
    val normalisedGuess = guess.trim().lowercase()
    if (normalisedGuess.isEmpty()) return false
    return guessTokens(anchorLabel).any { token -> normalisedGuess.contains(token.lowercase()) }
}

private const val MIN_SINGLE_WORD_TOKEN_LEN = 5

private val GUESS_STOP_WORDS = setOf(
    "town", "lake", "district", "park", "square",
    "harbour", "harbourside",
    "old", "new", "city",
    "the", "and", "of",
)
