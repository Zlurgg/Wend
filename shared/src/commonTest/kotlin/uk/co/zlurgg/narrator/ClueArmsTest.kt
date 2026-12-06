package uk.co.zlurgg.narrator

import uk.co.zlurgg.game.ArmRails
import uk.co.zlurgg.game.ClueRail
import uk.co.zlurgg.game.ModelRoute
import uk.co.zlurgg.game.armRailsFor
import uk.co.zlurgg.game.armRailsNamed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S157 — the clue screen's arms: structure and negative invariants only, never the prose
 * ([[feedback-dont-unit-test-prompt-prose]]). The prose is judged by the human read.
 */
class ClueArmsTest {

    private val control = "seeded-default-joined-past-trim-onway"
    private val subjects = mapOf(
        "$control-clue-noground" to ClueRail.NO_GROUND,
        "$control-clue-ownwords" to ClueRail.OWN_WORDS,
        "$control-clue-placebo" to ClueRail.PLACEBO,
        "$control-clue-placebo2" to ClueRail.PLACEBO_2,
        "$control-clue-placebo3" to ClueRail.PLACEBO_3,
    )

    @Test
    fun `the control and the shipping path feed V1 byte-exact`() {
        assertEquals(BonsaiPrompts.CLUE_SYSTEM_V1, ClueRail.V1.system)
        assertEquals(ClueRail.V1, armRailsNamed(control)!!.clueRail)
        assertEquals(ClueRail.V1, armRailsFor(ModelRoute.BONSAI, null)!!.clueRail)
        assertEquals(ClueRail.V1, ArmRails.BASELINE.clueRail)
    }

    @Test
    fun `each arm differs from the control in the clue rail and nothing else`() {
        val base = armRailsNamed(control)!!
        for ((name, rail) in subjects) {
            val arm = armRailsNamed(name)!!
            assertEquals(base.copy(clueRail = rail), arm, name)
            assertTrue(arm.label != base.label, "the label must separate $name from the control")
        }
    }

    @Test
    fun `the two added clauses take the same slot at the same length`() {
        assertEquals(BonsaiPrompts.CLUE_OWN_WORDS_CLAUSE.length, BonsaiPrompts.CLUE_PLACEBO_CLAUSE.length)
        assertEquals("${BonsaiPrompts.CLUE_SYSTEM_V1} ${BonsaiPrompts.CLUE_OWN_WORDS_CLAUSE}", ClueRail.OWN_WORDS.system)
        assertEquals("${BonsaiPrompts.CLUE_SYSTEM_V1} ${BonsaiPrompts.CLUE_PLACEBO_CLAUSE}", ClueRail.PLACEBO.system)
        assertEquals(BonsaiPrompts.CLUE_OWN_WORDS_CLAUSE.length, BonsaiPrompts.CLUE_PLACEBO_2_CLAUSE.length)
        assertEquals("${BonsaiPrompts.CLUE_SYSTEM_V1} ${BonsaiPrompts.CLUE_PLACEBO_2_CLAUSE}", ClueRail.PLACEBO_2.system)
        assertEquals(BonsaiPrompts.CLUE_OWN_WORDS_CLAUSE.length, BonsaiPrompts.CLUE_PLACEBO_3_CLAUSE.length)
        assertEquals("${BonsaiPrompts.CLUE_SYSTEM_V1} ${BonsaiPrompts.CLUE_PLACEBO_3_CLAUSE}", ClueRail.PLACEBO_3.system)
    }

    @Test
    fun `no placebo says anything about the writing`() {
        val placebos = listOf(BonsaiPrompts.CLUE_PLACEBO_CLAUSE, BonsaiPrompts.CLUE_PLACEBO_2_CLAUSE, BonsaiPrompts.CLUE_PLACEBO_3_CLAUSE)
        for (clause in placebos.map { it.lowercase() })
            for (word in listOf("write", "tell", "words", "name", "invent", "given", "recall", "remember")) assertFalse(word in clause, "$word in $clause")
    }

    @Test
    fun `own words is an action that keeps names and never names the failure`() {
        val clause = BonsaiPrompts.CLUE_OWN_WORDS_CLAUSE.lowercase()
        assertTrue("names" in clause)
        for (banned in listOf("verbatim", "repeat", "copy", "recite")) assertFalse(banned in clause, banned)
    }

    @Test
    fun `the no-ground arm removes exactly CS2 and CS4 and keeps the conceit and the naming clause and the judge ban`() {
        val s = ClueRail.NO_GROUND.system
        assertFalse("Stay to what you were given below." in s)
        assertFalse("never invent" in s)
        assertTrue(s.startsWith("You are Pip. You really go out into the world"))
        assertTrue("Name real things" in s)
        assertTrue("Never judge a thing" in s)
        assertTrue(BonsaiPrompts.CLUE_SYSTEM_V1.startsWith(s.substringBefore("\n\n")))
    }
}
