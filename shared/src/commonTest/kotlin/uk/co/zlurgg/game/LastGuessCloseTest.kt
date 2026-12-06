package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * S125 — **the message that ends the game is deterministic.**
 *
 * S124 told the model it was the last guess; a playtest still ended on *"Well, you were close, but
 * not quite there"* at **857 km**, after *"I've been trying to keep my distance from you… I'm sure
 * you'll find me eventually"*. Telling the model is not the same as not asking it.
 *
 * These pin the properties the line has to have. They are deliberately about the CONSTANT rather
 * than about a generated string, because the whole point of the change is that no generation happens
 * on this path any more.
 */
class LastGuessCloseTest {

    @Test
    fun `the close does not invite another guess`() {
        // The defect, in the words that carried it: every one of these appeared in a real terminal
        // verdict on a game that was already over.
        val invitations = listOf(
            "next time", "keep looking", "you'll find", "keep your eyes",
            "try again", "have another", "eventually", "not too far",
        )
        for (phrase in invitations) {
            assertTrue(
                !LAST_GUESS_LINE.lowercase().contains(phrase),
                "the last-guess line invites another go with \"$phrase\": $LAST_GUESS_LINE",
            )
        }
    }

    @Test
    fun `the close makes no claim about how close the guess was`() {
        // 857 km was called "close". The line must not carry a distance judgement at all — the emote
        // and the "~N mi away" the caller appends are the only things entitled to (S76: short and
        // geometric; S123: a win line must not claim more precision than the win had).
        for (phrase in listOf("close", "nearly", "almost", "far", "miles off", "warm", "cold")) {
            assertTrue(
                !LAST_GUESS_LINE.lowercase().contains(phrase),
                "the last-guess line judges the distance with \"$phrase\": $LAST_GUESS_LINE",
            )
        }
    }

    @Test
    fun `the close says the game is over and ends cleanly`() {
        assertTrue(LAST_GUESS_LINE.lowercase().contains("last guess"), LAST_GUESS_LINE)
        assertTrue(
            LAST_GUESS_LINE.trimEnd().lastOrNull() in setOf('.', '!', '?'),
            "an unterminated close reads as a cut-off: $LAST_GUESS_LINE",
        )
    }

    @Test
    fun `the close is Pip speaking and does not break the conceit`() {
        // Pip REALLY GOES (CLAUDE.md, load-bearing). The playtest's generated close had Pip
        // "trying to keep my distance from you", which makes Pip a hider rather than a friend
        // writing home — a different game from the one being built.
        assertTrue(LAST_GUESS_LINE.contains("I "), "Pip speaks in the first person: $LAST_GUESS_LINE")
        for (phrase in listOf("hiding", "keep my distance", "hard to spot", "bot", "assistant")) {
            assertTrue(!LAST_GUESS_LINE.lowercase().contains(phrase), LAST_GUESS_LINE)
        }
    }
}
