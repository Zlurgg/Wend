package uk.co.zlurgg.narrator

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * S112 — the headroom cap, checked against the prompts that produced it.
 *
 * Its whole job is to be the last thing between a runaway generation and a lost game, so the tests
 * are the two directions that matter: it must never leave enough room to reach the context wall, and
 * it must be far more generous than the Bonsai constant it replaced — a cap that quietly collapsed
 * back to 400 would re-impose the limit this exists to remove, and every row would still look fine.
 */
class NarratorBudgetsTest {

    /** The real prompts: S110's captured opener, S112's 20-anchor batch, and the two runaways. */
    private val realPromptChars = listOf(3461, 4659, 5390, 6485, 7150, 7384, 8416)

    @Test
    fun `a real prompt plus its cap cannot reach the context wall`() {
        for (chars in realPromptChars) {
            // The MEASURED ratio, not the conservative one the cap is computed with: the check is
            // whether the real token cost plus the cap stays inside the window.
            val realPromptTokens = (chars / 4.18).toInt()
            val total = realPromptTokens + NarratorBudgets.headroomCap(chars)
            assertTrue(
                total <= NarratorBudgets.CONTEXT_WINDOW_TOKENS,
                "prompt of $chars chars: $realPromptTokens + cap ${NarratorBudgets.headroomCap(chars)} = " +
                    "$total exceeds the ${NarratorBudgets.CONTEXT_WINDOW_TOKENS}-token window",
            )
        }
    }

    /**
     * The multiple is **2×**, not a rounder number, and the reason is worth writing down: the cap
     * shrinks as the prompt grows, so the biggest real prompt (8,416 chars) gets the smallest cap —
     * 1,163 tokens, 2.9× Bonsai's. A `3×` bar would have failed on it and said nothing true; what
     * the cap has to clear is the point where openers were actually being cut, and that is the test
     * below. This one only guards against the cap silently collapsing back toward 400.
     */
    @Test
    fun `every real prompt gets far more room than Bonsai's opener cap`() {
        for (chars in realPromptChars) {
            val cap = NarratorBudgets.headroomCap(chars)
            assertTrue(
                cap >= NarratorBudgets.OPENER_MAX_TOKENS * 2,
                "prompt of $chars chars got $cap tokens — barely more than Bonsai's " +
                    "${NarratorBudgets.OPENER_MAX_TOKENS}, so the limit was not actually lifted",
            )
        }
    }

    /**
     * The three openers the Bonsai cap cut (319w, 320w, 315w) would have finished: ~1.35 tokens per
     * word puts them near 430, and the smallest cap any real prompt gets is well past that.
     */
    @Test
    fun `the openers Bonsai's cap truncated fit inside the headroom cap`() {
        val truncatedWords = listOf(319, 320, 315)
        val worstCap = realPromptChars.maxOf { it }.let { NarratorBudgets.headroomCap(it) }
        for (words in truncatedWords) {
            assertTrue((words * 1.35).toInt() < worstCap, "$words words does not fit in $worstCap tokens")
        }
    }

    @Test
    fun `a pathological prompt floors at the opener budget rather than at nothing`() {
        assertEquals(NarratorBudgets.OPENER_MAX_TOKENS, NarratorBudgets.headroomCap(100_000))
    }

    /** The estimate must never UNDER-count the prompt, or the cap is too generous and the wall returns. */
    @Test
    fun `the conservative ratio sits below every measured one`() {
        assertTrue(NarratorBudgets.CONSERVATIVE_CHARS_PER_TOKEN < 4.18)
    }
}
