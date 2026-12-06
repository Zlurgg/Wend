package uk.co.zlurgg.game

import uk.co.zlurgg.harness.MASK_BLOCK
import uk.co.zlurgg.harness.maskForbidden
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * S128 — **which characters the pill is drawn over**, pinned away from the drawing.
 *
 * The port of iOS's frosted block is a Compose draw override, and a draw override is the one kind of
 * change this project has learned not to trust a green build about: S126 shipped two UI changes that
 * compiled, passed 791 tests and altered nothing on screen. The pixels still need a look. What can be
 * pinned here is the half with actual logic — *where does a block start and stop* — and that is also
 * the half that decides whether two covered phrases read as one block or two.
 *
 * Fed through the real [maskForbidden] rather than hand-typed blocks, so the fixture cannot drift
 * from what the policy actually writes ([[feedback-verify-the-control-is-held]]).
 */
class MaskedRunsTest {

    @Test
    fun `a bubble with nothing covered has no blocks`() {
        assertEquals(emptyList(), maskGlyphRuns("I walked up to the old harbour wall."))
    }

    @Test
    fun `one covered phrase is one block whatever its length`() {
        // The block is a fixed three characters however long the phrase was — that is what stops it
        // leaking the length of the answer, and the run has to be exactly those three.
        val short = maskForbidden("I sat in Rome.", listOf("Rome"))
        val long = maskForbidden("I sat in Rio de Janeiro.", listOf("Rio de Janeiro"))
        assertEquals(1, maskGlyphRuns(short).size)
        assertEquals(1, maskGlyphRuns(long).size)
        assertEquals(MASK_BLOCK.length, maskGlyphRuns(short).single().count())
        assertEquals(
            maskGlyphRuns(short).single().count(),
            maskGlyphRuns(long).single().count(),
            "a longer answer must not make a longer block",
        )
    }

    @Test
    fun `two covered phrases with words between them are two blocks`() {
        val t = maskForbidden("From Rome I went on to Turin.", listOf("Rome", "Turin"))
        assertEquals(2, maskGlyphRuns(t).size, t)
    }

    /**
     * S128 — **the merge branch is DEFENSIVE, and this says so rather than pretending it fires.**
     *
     * `ChatThreadView.swift` gives two reasons for matching on the glyph instead of on [MASK_BLOCK].
     * The second holds: a change to the block's length cannot silently stop the match finding
     * anything. **The first does not.** It says *"an adjacent pair of covered phrases still reads as
     * one run"* — and `maskForbidden` cannot produce an adjacent pair: `leakRegex` is word-boundary
     * anchored, so `"RomeTurin"` masked with `Rome` and `Turin` comes back **untouched**, 0 blocks,
     * not 2. Every reachable pair has at least a separator between it.
     *
     * So the function still merges, because a run-finder that could not is fragile for no gain — but
     * the property is asserted on a hand-built string, where it is honest, rather than on a fixture
     * implying the policy makes them.
     */
    @Test
    fun `a doubled block is one run — defensive, since the policy cannot make one`() {
        assertEquals(0, maskGlyphRuns(maskForbidden("I was in RomeTurin.", listOf("Rome", "Turin"))).size,
            "word boundaries mean neither phrase matches inside the concatenation")
        val doubled = MASK_BLOCK + MASK_BLOCK
        assertEquals(1, maskGlyphRuns("I was in $doubled.").size)
        assertEquals(doubled.length, maskGlyphRuns("I was in $doubled.").single().count())
    }

    @Test
    fun `the runs index the characters the block actually covers`() {
        val t = maskForbidden("From Rome I went on.", listOf("Rome"))
        val run = maskGlyphRuns(t).single()
        assertEquals(MASK_BLOCK, t.substring(run.first, run.last + 1))
        assertTrue(t.getOrNull(run.first - 1) != MASK_BLOCK.first(), "the run must start at the block")
        assertTrue(t.getOrNull(run.last + 1) != MASK_BLOCK.first(), "and end at it")
    }
}
