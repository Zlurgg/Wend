package uk.co.zlurgg.narrator

import uk.co.zlurgg.game.OpenerRail
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S112 — **the differential that makes the decomposition safe to trust.**
 *
 * [BonsaiPrompts.OPENER_SYSTEM_V11] is the reference every opener number since S86 was measured
 * under, and S112 takes it apart so an arm can subtract one piece. A mechanical decomposition's
 * failure mode is a value that changes and still compiles (S111), and here that value is a prompt —
 * a stray space would silently re-baseline the whole corpus while every test still passed.
 *
 * So the parts are asserted to reassemble into v11 **byte for byte**, and each arm is asserted to
 * differ from v11 in exactly the one place it claims to. That second half is the part that matters:
 * a variant that removed two things would still reassemble correctly and would still be reported as
 * a one-rail subtraction ([[feedback-removal-establishes-cause]] needs the removal to be singular).
 */
class OpenerRailPartsTest {

    @Test
    fun `the parts reassemble into v11 byte for byte`() {
        assertEquals(BonsaiPrompts.OPENER_SYSTEM_V11, BonsaiPrompts.OPENER_SYSTEM_V11_REASSEMBLED)
    }

    @Test
    fun `the baseline rail IS v11`() {
        assertEquals(BonsaiPrompts.OPENER_SYSTEM_V11, OpenerRail.V11.system)
    }

    /**
     * The ban arm swaps one clause. Checked as a *round trip* rather than by asserting the result's
     * text: put the enumerated ban back and v11 must return, which no other edit could survive.
     */
    @Test
    fun `the ban arm differs from v11 only in the ban clause`() {
        val arm = OpenerRail.V11_BAN_PLAIN.system
        val restored = arm.replace(
            "Do not invent anything else. ",
            "Do not invent anything else: no made-up dishes, signs, notices, dates, addresses, prices, or history. ",
        )
        assertEquals(BonsaiPrompts.OPENER_SYSTEM_V11, restored)
    }

    @Test
    fun `the short-note arm differs from v11 only by that paragraph`() {
        val arm = OpenerRail.V11_NO_SHORT_NOTE.system
        assertFalse(arm.contains("never long and embroidered"))
        assertEquals(
            BonsaiPrompts.OPENER_SYSTEM_V11,
            arm.replace(BonsaiPrompts.PART_CONCEIT, BonsaiPrompts.PART_CONCEIT + BonsaiPrompts.PART_SHORT_NOTE),
        )
    }

    /**
     * S121 — the floor arm is a PARAGRAPH SWAP, so it gets the same round-trip as the ban arm: put
     * [BonsaiPrompts.PART_SHORT_NOTE] back and v11 must return. Then the two halves are asserted
     * separately, because the whole point of the rail is that the paragraph was doing two jobs and
     * only one of them should survive ([[project-directives-do-double-duty]]).
     */
    @Test
    fun `the floor arm differs from v11 only by that paragraph`() {
        val arm = OpenerRail.V11_PICTURE_FLOOR.system
        assertEquals(
            BonsaiPrompts.OPENER_SYSTEM_V11,
            arm.replace(BonsaiPrompts.PART_PICTURE_FLOOR, BonsaiPrompts.PART_SHORT_NOTE),
        )
    }

    @Test
    fun `the floor arm keeps the SUFFICIENCY clause and drops every length CAP`() {
        val arm = OpenerRail.V11_PICTURE_FLOOR.system
        // The floor — the one clause that says a stop must carry enough to place it. Without this the
        // rotation's EATEN/DID cells produced 18-, 27- and 36-word openers (S121).
        assertTrue(
            arm.contains("enough that someone reading it could picture where you'd been"),
            "the floor is the entire reason this rail exists",
        )
        // The caps — all three, and `just enough` too, which reads as a cap rather than a floor.
        for (cap in listOf("a few short lines", "briefly told", "never long and embroidered", "just enough")) {
            assertFalse(arm.contains(cap), "`$cap` is a length CAP and this rail drops the cap")
        }
        // And the NEW paragraph adds no length instruction of its own — that would be a rail masking
        // a symptom. Scoped to the paragraph, not the whole prompt: v11 already says "in your own
        // plain words" and "two or three sentences each", and checking the assembled string for those
        // reports red on a healthy build (S99, twice). The round-trip test above is what proves
        // nothing else moved.
        // `words` and `sentences` are NOT on this list: the paragraph keeps v11's "in your own plain
        // words", which is voice. Only phrases that can only be length instructions belong here.
        for (added in listOf("at least", "no fewer", "or more", "longer", "how many", "word count")) {
            assertFalse(
                BonsaiPrompts.PART_PICTURE_FLOOR.contains(added),
                "`$added` in the new paragraph would make this a length rail, which the fix must not be",
            )
        }
    }

    @Test
    fun `the scoping arm differs from v11 only by that rule`() {
        val arm = OpenerRail.V11_NO_SCOPING.system
        assertFalse(arm.contains("a place's own name is never off limits"))
        assertEquals(
            BonsaiPrompts.OPENER_SYSTEM_V11,
            arm.replace(BonsaiPrompts.PART_LEAK_RULE, BonsaiPrompts.PART_SCOPING + BonsaiPrompts.PART_LEAK_RULE),
        )
    }

    /**
     * The two things that survive the maximal subtraction, because an arm that dropped either would
     * be measuring a different game rather than a subtracted rail.
     */
    @Test
    fun `every rail keeps the conceit and the leak rule byte-exact`() {
        for (rail in OpenerRail.entries) {
            assertTrue(rail.system.contains(BonsaiPrompts.PART_CONCEIT), "${rail.name} dropped the conceit")
            assertTrue(rail.system.contains(BonsaiPrompts.PART_LEAK_RULE), "${rail.name} dropped the leak rule")
        }
    }

    /** The bracket is the shortest, and every one-rail arm sits between it and v11. */
    @Test
    fun `MINIMAL is shorter than every single-rail subtraction`() {
        val minimal = OpenerRail.MINIMAL.system.length
        val v11 = OpenerRail.V11.system.length
        for (rail in OpenerRail.entries - OpenerRail.MINIMAL) {
            assertTrue(rail.system.length > minimal, "${rail.name} is not longer than MINIMAL")
            assertTrue(rail.system.length <= v11, "${rail.name} is longer than v11 — that is an ADDITION")
        }
    }
}
