package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S121 — **the display cap**, and the two shapes that came out of the S121 default pass rather than
 * out of anyone's head.
 *
 * The cap exists because [trimToLastSentence] repairs a mid-sentence cut but cannot bound LENGTH —
 * S99's *"a clean cut and a day with no ending"*. It runs at RENDER because `ends_clean` is only
 * *"does it end on a full stop"*, so trimming before the pick would set it true on every runaway and
 * blind the gate that rejects them (S113).
 */
class DisplayCapTest {

    private fun words(s: String) = s.split(Regex("\\s+")).count { it.isNotBlank() }
    private fun endsClean(s: String) = s.trimEnd().lastOrNull() in setOf('.', '!', '?', '"', '”')

    @Test
    fun `text under the cap is returned byte-identical`() {
        val t = "I went to the market. I bought bread.\n\nThen I walked home."
        assertEquals(t, capForDisplay(t, 600))
    }

    @Test
    fun `a cap of zero or less is a no-op rather than an empty opener`() {
        val t = "I went to the market. I bought bread."
        assertEquals(t, capForDisplay(t, 0))
        assertEquals(t, capForDisplay(t, -1))
    }

    @Test
    fun `it cuts at a PARAGRAPH boundary and stays under the cap`() {
        val para = (1..20).joinToString(" ") { "Word$it here now." }   // 60 words
        val text = (1..12).joinToString("\n\n") { para }               // 720 words, 12 paragraphs
        val out = capForDisplay(text, 300)
        assertTrue(words(out) <= 300, "cap busted: ${words(out)}")
        // A paragraph cut means the output is a whole number of paragraphs.
        assertEquals(0, words(out) % 60, "cut landed inside a paragraph, not at a boundary")
        assertTrue(endsClean(out))
    }

    /**
     * **The Bangkok/Ratchadaphisek shape**, from the pass: six ordinary paragraphs, then one holding
     * *"I saw a stingray."* sixty times. The cut lands BEFORE the loop and leaves a short opener, and
     * that is the right answer — what precedes the loop is a coherent day and the loop is not.
     * **No floor**, because a floor would pull the stingrays back in.
     */
    @Test
    fun `a short coherent head is preferred to reaching the cap through a loop`() {
        val head = (1..6).joinToString("\n\n") { "I went to place $it. It was open." }  // ~48 words
        val loop = (1..200).joinToString(" ") { "I saw a stingray." }                   // 800 words
        val out = capForDisplay("$head\n\n$loop", 600)
        assertFalse(out.contains("stingray"), "the loop paragraph must not be pulled in to fill the cap")
        assertTrue(words(out) < 100, "expected the short coherent head, got ${words(out)} words")
        assertTrue(endsClean(out))
    }

    /**
     * **The Vientiane shape**: the whole runaway is ONE paragraph, so there is no boundary to cut at
     * and the within-paragraph sentence fallback has to fire.
     */
    @Test
    fun `one oversized paragraph falls back to whole sentences`() {
        val text = (1..400).joinToString(" ") { "I also visited the place at number $it." }  // ~3200 words
        val out = capForDisplay(text, 600)
        assertTrue(words(out) <= 600, "cap busted: ${words(out)}")
        assertTrue(words(out) > 400, "the fallback should fill toward the cap, got ${words(out)}")
        assertTrue(endsClean(out))
        assertFalse(out.trimEnd().endsWith("number"), "cut mid-sentence")
    }

    /**
     * A single sentence longer than the cap is returned WHOLE. Overshooting slightly beats emitting a
     * fragment — the model does not treat a fragment as noise, it treats it as a NOUN (S100), and the
     * same is true of a reader.
     */
    @Test
    fun `a single sentence longer than the cap is not chopped into a fragment`() {
        val one = "I walked " + (1..200).joinToString(" ") { "and on" } + "."
        val out = capForDisplay(one, 50)
        assertEquals(one, out)
        assertTrue(endsClean(out))
    }

    @Test
    fun `the capped output always ends on terminal punctuation`() {
        val text = (1..40).joinToString("\n\n") { "Paragraph $it ran on and on and on and on." }
        for (cap in listOf(10, 25, 60, 150, 400)) {
            assertTrue(endsClean(capForDisplay(text, cap)), "cap=$cap left an unfinished ending")
        }
    }

    // ── the arm ───────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `the trim arm sets the cap and the default does NOT`() {
        assertEquals(DISPLAY_WORD_CAP, armRailsNamed("sampled-rotate-floor-trim")!!.displayWordCap)
        // Every shipping and bench arm must leave the record untouched, so the cap is opt-in only.
        for (name in listOf("apple-default", "bonsai-default", "baseline", "sampled", "sampled-rotate-floor", "default")) {
            assertEquals(null, armRailsNamed(name)!!.displayWordCap, "arm '$name' must not cap")
        }
    }

    @Test
    fun `the trim arm differs from the floor arm by exactly the cap`() {
        val trim = armRailsNamed("sampled-rotate-floor-trim")!!
        assertEquals(armRailsNamed("sampled-rotate-floor"), trim.copy(displayWordCap = null))
    }

    @Test
    fun `the cap value is the harness's own RUNAWAY threshold`() {
        // 600 is `compare_arms.py`'s RUNAWAY bar. Pinned so a future edit has to restate the job.
        assertEquals(600, DISPLAY_WORD_CAP)
    }
}
