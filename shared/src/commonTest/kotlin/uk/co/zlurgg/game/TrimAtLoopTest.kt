package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * S125 — [trimAtLoop], the display cut for an opener that starts repeating itself.
 *
 * The FIRST test is the control row and it is the one that matters: the trim must be **inert** on
 * every opener that does not loop, which is ~90% of them. A display transform that quietly reshaped
 * the other nine in ten would be a worse defect than the one it fixes, and it would be invisible —
 * nothing downstream compares the served string against the raw.
 */
class TrimAtLoopTest {

    // A normal opener: repeats nothing, three paragraphs, ordinary prose.
    private val normal = """
        I walked up to the old harbour wall and watched the boats come in. The fishermen were
        unloading crates of something silver and cold. I bought a coffee and sat on the wall.

        Later I found the market on the square. There were stalls of apricots and hard cheese, and a
        man selling knives he had made himself. I ate lunch standing up.
    """.trimIndent()

    @Test
    fun `an opener that does not loop comes back byte-identical`() {
        assertEquals(normal, trimAtLoop(normal))
    }

    @Test
    fun `a sentence said twice is prose and is not a loop`() {
        // OPENER_LOOP_REPEATS is 3. Two occurrences is a refrain, and the pick key has always said so.
        val twice = "I went to the harbour today. The light was good. I went to the harbour today."
        assertEquals(twice, trimAtLoop(twice))
    }

    @Test
    fun `the tail is cut where the repetition starts and the first mention is kept`() {
        val looped = "I saw the tower. It was tall and grey. I felt like I had learned a lot. " +
            "I felt like I had learned a lot. I felt like I had learned a lot."
        val out = trimAtLoop(looped)
        // The first mention stays — one is prose, the REPEAT is the defect.
        assertEquals("I saw the tower. It was tall and grey. I felt like I had learned a lot.", out)
    }

    @Test
    fun `everything before the loop survives intact`() {
        val head = "I drove out at dawn and parked by the gypsum outcrops. They were strange things, " +
            "pale and low against the red ground. I took photographs until the light changed."
        val loop = " I felt like I had seen a lot of things."
        val out = trimAtLoop(head + loop.repeat(6))
        assertTrue(out.startsWith("I drove out at dawn"), "the head must survive: $out")
        assertTrue(out.length <= head.length + loop.length, "only ONE mention may survive: $out")
    }

    @Test
    fun `the sentence notion is the detector's — a short fragment is not a sentence`() {
        // `worstSentenceRepeat` skips anything <= 8 characters, so a repeated "Yes." is not a loop.
        // A trim keyed differently from the detector that triggers it is the S117 class.
        val shortFrags = "I walked to the top of the hill. Yes. Yes. Yes. The view ran to the sea."
        assertEquals(shortFrags, trimAtLoop(shortFrags))
        assertTrue(worstSentenceRepeat(shortFrags) < OPENER_LOOP_REPEATS, "the detector must agree")
    }

    @Test
    fun `trimming a trimmed opener changes nothing`() {
        // Idempotence, because the display path may run it after other transforms.
        val looped = "I saw the tower. I felt like I had learned a lot. " +
            "I felt like I had learned a lot. I felt like I had learned a lot."
        val once = trimAtLoop(looped)
        assertEquals(once, trimAtLoop(once))
    }

    @Test
    fun `a trimmed opener no longer trips the detector that selected it`() {
        val looped = "I saw the tower. It was tall. I felt like I had learned a lot. " +
            "I felt like I had learned a lot. I felt like I had learned a lot. " +
            "I felt like I had learned a lot."
        assertTrue(worstSentenceRepeat(looped) >= OPENER_LOOP_REPEATS, "the fixture must loop")
        assertTrue(
            worstSentenceRepeat(trimAtLoop(looped)) < OPENER_LOOP_REPEATS,
            "the trim must remove the loop it fired on",
        )
    }

    @Test
    fun `an opener that is nothing but one repeated sentence keeps its first mention`() {
        // The degenerate case. It must not return empty — an opener cannot be silent (S99) — and it
        // must not return the loop either.
        val allLoop = "I felt like I had learned a lot. ".repeat(8).trim()
        val out = trimAtLoop(allLoop)
        assertTrue(out.isNotBlank(), "must not go silent")
        assertTrue(
            worstSentenceRepeat(out) < OPENER_LOOP_REPEATS,
            "must not still be a loop: ${out.take(120)}",
        )
    }
}
