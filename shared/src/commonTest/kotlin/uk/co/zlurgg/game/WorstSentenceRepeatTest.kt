package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * S113 — the loop detector the pick key scores on.
 *
 * **A new instrument is an unread instrument** (S102/S103): both directions on known answers. The
 * known answers here are real — every string below is taken verbatim from a recorded runaway or from
 * an opener the read passed as fine.
 */
class WorstSentenceRepeatTest {

    @Test
    fun `distinct prose reads 1`() {
        val ok = "Today was a good day. I started at Longwu Monastery, a place established in 1301. " +
            "I walked past the monks, who were busy with their prayers."
        assertEquals(1, worstSentenceRepeat(ok))
    }

    @Test
    fun `the Tongren collapse reads its repeat count`() {
        // Verbatim shape from the 1,797-word runaway: the frame refilling its own slot.
        val loop = (1..5).joinToString(" ") {
            "After the hotel, I went to the hotel. I saw the hotel, and I thought that it was good."
        }
        // "after the hotel, i went to the hotel" ×5 and "i saw the hotel, and i thought…" ×5
        assertEquals(5, worstSentenceRepeat(loop))
        assertTrue(worstSentenceRepeat(loop) >= OPENER_LOOP_REPEATS)
    }

    @Test
    fun `short fragments are not sentences`() {
        // The 8-character floor. Without it "Yes" and "It was" would read as a loop in ordinary prose.
        assertEquals(1, worstSentenceRepeat("Yes. Yes. Yes. It was. It was. The harbour smelled of diesel."))
    }

    @Test
    fun `case and surrounding space do not split a repeat`() {
        assertEquals(3, worstSentenceRepeat("I saw the shells.  i saw the shells!\nI SAW THE SHELLS?"))
    }

    @Test
    fun `empty and blank text read 0`() {
        assertEquals(0, worstSentenceRepeat(""))
        assertEquals(0, worstSentenceRepeat("   "))
    }

    @Test
    fun `a two-time refrain is below the bar`() {
        // The bar is 3. A line coming back once is a refrain, not a loop — run 1 measured 2x repeats
        // in perfectly readable 104-word openers.
        val twice = "I walked to the harbour wall. The light was going. I walked to the harbour wall."
        assertEquals(2, worstSentenceRepeat(twice))
        assertTrue(worstSentenceRepeat(twice) < OPENER_LOOP_REPEATS)
    }
}
