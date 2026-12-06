package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Covers the seed-list trace table from decision 8 of session-13a-guess-game-ui.md.
 * The intent of these tests is to lock in the specific anti-leak behaviour for the
 * 8 v1 anchors — a regression in guessTokens that re-introduces the "Town"/"Lake"
 * matches on Edinburgh/Lake-District should fail here before reaching the UI.
 */
class GuessMatchingTest {

    @Test
    fun `bristol harbourside — Bristol wins harbourside alone does not`() {
        assertEquals(listOf("Bristol harbourside", "Bristol"), guessTokens("Bristol harbourside"))
        assertTrue(matchesGuess("Bristol", "Bristol harbourside"))
        assertTrue(matchesGuess("bristol", "Bristol harbourside"))
        assertTrue(matchesGuess("Bristol harbourside", "Bristol harbourside"))
        assertFalse(matchesGuess("harbourside", "Bristol harbourside"))
    }

    @Test
    fun `edinburgh old town — Edinburgh wins Town alone does not`() {
        assertEquals(listOf("Edinburgh Old Town", "Edinburgh"), guessTokens("Edinburgh Old Town"))
        assertTrue(matchesGuess("Edinburgh", "Edinburgh Old Town"))
        assertTrue(matchesGuess("edinburgh", "Edinburgh Old Town"))
        assertTrue(matchesGuess("Edinburgh Old Town", "Edinburgh Old Town"))
        assertFalse(matchesGuess("Town", "Edinburgh Old Town"))
        assertFalse(matchesGuess("town", "Edinburgh Old Town"))
    }

    @Test
    fun `snowdonia llanberis — both halves win`() {
        assertEquals(listOf("Snowdonia", "Llanberis"), guessTokens("Snowdonia / Llanberis"))
        assertTrue(matchesGuess("Snowdonia", "Snowdonia / Llanberis"))
        assertTrue(matchesGuess("Llanberis", "Snowdonia / Llanberis"))
        assertTrue(matchesGuess("snowdonia", "Snowdonia / Llanberis"))
    }

    @Test
    fun `lake district keswick — natural multi-word guess wins Lake alone does not`() {
        assertEquals(listOf("Lake District", "Keswick"), guessTokens("Lake District / Keswick"))
        assertTrue(matchesGuess("Lake District", "Lake District / Keswick"))
        assertTrue(matchesGuess("lake district", "Lake District / Keswick"))
        assertTrue(matchesGuess("Keswick", "Lake District / Keswick"))
        assertFalse(matchesGuess("Lake", "Lake District / Keswick"))
        assertFalse(matchesGuess("lake", "Lake District / Keswick"))
        assertFalse(matchesGuess("District", "Lake District / Keswick"))
    }

    @Test
    fun `whitstable — single-word anchor matches`() {
        assertEquals(listOf("Whitstable"), guessTokens("Whitstable"))
        assertTrue(matchesGuess("Whitstable", "Whitstable"))
    }

    @Test
    fun `york — short anchor matches via full-label rule despite length less than 5`() {
        assertEquals(listOf("York"), guessTokens("York"))
        assertTrue(matchesGuess("York", "York"))
        assertTrue(matchesGuess("york", "York"))
    }

    @Test
    fun `cornwall st ives — St Ives half wins Ives alone does not`() {
        assertEquals(listOf("Cornwall", "St Ives"), guessTokens("Cornwall / St Ives"))
        assertTrue(matchesGuess("Cornwall", "Cornwall / St Ives"))
        assertTrue(matchesGuess("St Ives", "Cornwall / St Ives"))
        assertFalse(matchesGuess("Ives", "Cornwall / St Ives"))
    }

    @Test
    fun `cambridge — single-word anchor matches`() {
        assertEquals(listOf("Cambridge"), guessTokens("Cambridge"))
        assertTrue(matchesGuess("Cambridge", "Cambridge"))
        assertTrue(matchesGuess("cambridge", "Cambridge"))
    }

    @Test
    fun `unidirectional — short generic guess never matches a longer label`() {
        // The most important regression guard: scorer's bidirectional `it in cl` would
        // make "city" match every anchor with "City" in the label. Our match is one-way.
        assertFalse(matchesGuess("city", "Edinburgh Old Town"))
        assertFalse(matchesGuess("old", "Edinburgh Old Town"))
        assertFalse(matchesGuess("of", "Lake District / Keswick"))
    }

    @Test
    fun `whitespace and case are normalised`() {
        assertTrue(matchesGuess("  cambridge  ", "Cambridge"))
        assertTrue(matchesGuess("CAMBRIDGE", "Cambridge"))
    }

    @Test
    fun `empty guess never matches`() {
        assertFalse(matchesGuess("", "Cambridge"))
        assertFalse(matchesGuess("   ", "Cambridge"))
    }
}
