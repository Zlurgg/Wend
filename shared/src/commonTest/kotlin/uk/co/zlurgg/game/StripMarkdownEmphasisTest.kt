package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Session 38 — display-only markdown-emphasis strip. E2B italicises foreign dish words in FORAGER
 * clues (observed live: `*beignet*`, `*moqueca*`); the UI renders raw, so the asterisks showed.
 * The strip removes the emphasis markers while preserving the word.
 */
class StripMarkdownEmphasisTest {

    @Test fun `strips single-asterisk italics the beignet case`() {
        assertEquals(
            "I haven't had a beignet; they are fried dough.",
            stripMarkdownEmphasis("I haven't had a *beignet*; they are fried dough."),
        )
    }

    @Test fun `strips the moqueca case`() {
        assertEquals("I saw the moqueca.", stripMarkdownEmphasis("I saw the *moqueca*."))
    }

    @Test fun `strips double-asterisk bold`() {
        assertEquals("the moqueca was rich", stripMarkdownEmphasis("the **moqueca** was rich"))
    }

    @Test fun `strips multiple markers in one string`() {
        assertEquals(
            "a beignet and a praline",
            stripMarkdownEmphasis("a *beignet* and a *praline*"),
        )
    }

    @Test fun `leaves clean text unchanged`() {
        val clean = "I rode a streetcar near Jackson Square."
        assertEquals(clean, stripMarkdownEmphasis(clean))
    }

    @Test fun `leaves an unpaired asterisk alone`() {
        // Not the artifact (needs a closing marker); don't corrupt legitimate stray punctuation.
        assertEquals("2 * 3 stalls", stripMarkdownEmphasis("2 * 3 stalls"))
    }

    // S47 — strip literal thematic-break lines the itinerary model inserts between stops.

    @Test fun `strips a triple-asterisk break and collapses the blank lines`() {
        assertEquals(
            "First stop.\n\nSecond stop.",
            stripMarkdownEmphasis("First stop.\n\n***\n\nSecond stop."),
        )
    }

    @Test fun `strips dash and underscore thematic breaks`() {
        assertEquals("A.\n\nB.", stripMarkdownEmphasis("A.\n\n---\n\nB."))
        assertEquals("A.\n\nB.", stripMarkdownEmphasis("A.\n\n___\n\nB."))
    }

    @Test fun `leaves a mid-line run of asterisks alone`() {
        // Only a whole line of break chars is a thematic break.
        assertEquals("a *** b", stripMarkdownEmphasis("a *** b"))
    }
}
