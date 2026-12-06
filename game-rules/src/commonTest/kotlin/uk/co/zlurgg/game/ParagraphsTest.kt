package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * S155 — the paragraphing, now in `game-rules`, so it runs on js (the page) as well as JVM and Native.
 * The lookbehind in the boundary must clear every engine (S111), which is why these live where all
 * four targets run them. The tier tests stay in `shared`'s `ChatItemsTest`, where they were written.
 */
class ParagraphsTest {

    @Test
    fun `an abbreviation does not end a sentence`() {
        // S154 game 006, verbatim: the old boundary cut this after "St.".
        val t = "I finished my drink, the cold air biting, and walked back to St. Thomas Church, where the rain had softened into a mist."
        assertEquals(listOf(t), splitSentences(t))
        assertEquals(1, splitSentences("I saw the forms required to enter the U.S. Navy Museum.").size)
        assertEquals(1, splitSentences("It is part of U. S. history.").size)
        assertEquals(1, splitSentences("I walked to the Mall in Washington, D.C. Then home.").size, "safe direction: joined")
        assertEquals(1, splitSentences("The plaque said (St. Mary) on it.").size)
        // Found by S155's review: the token after a newline, a curly quote, a dash or a no-break space.
        assertEquals(1, splitSentences("Then I walked to\nSt. Thomas Church.").size)
        assertEquals(1, splitSentences("I had a view of ‘St. Kilda’ from the boat.").size)
        assertEquals(1, splitSentences("I went down the coast—St. Ives was busy.").size)
        assertEquals(1, splitSentences("I walked to St.\u00A0Thomas Church.").size)
    }

    @Test
    fun `an ordinary sentence still ends`() {
        assertEquals(3, splitSentences("I went up the hill. The view was wide. \"Look,\" I said to nobody.").size)
        assertEquals(2, splitSentences("I reached the Tower. Then I ate.").size, "a long capitalised word is not an abbreviation")
        assertEquals(2, splitSentences("I saw Site No. 34. Then it rained.").size, "a digit after the dot is not a boundary at all")
    }

    @Test
    fun `a no-break space breaks a sentence the same on every engine`() {
        // On js `\s` matches U+00A0 and on the JVM it does not; the boundary spells its spaces out.
        assertEquals(2, splitSentences("I reached the end.\u00A0Then we ate.").size)
    }

    private fun s(n: Int) = (1..n).joinToString(" ") { "Sentence number $it happened." }
    private fun shape(text: String) = messageParagraphs(text).map { splitSentences(it).size }

    /**
     * S162 — **pinned to values computed OUTSIDE Kotlin** (a Python port of the hash and the LCG), so
     * every target that runs this — JVM, Native, js — must reproduce the same break, and a drift in one
     * backend's integer arithmetic fails here rather than on a player's screen.
     */
    @Test
    fun `the split is the same on every target and pinned to an outside computation`() {
        assertEquals(0xAA83B33F.toInt(), textSeed(s(14)))
        assertEquals(listOf(4, 2, 1, 2, 2, 3), shape(s(14)))
        assertEquals(listOf(3, 2), shape("I went to the harbour. I bought bread. I sat by the water. The boats came in. I walked home."))
    }

    @Test
    fun `the split is a pure function of the text`() {
        // `toChatItems` re-runs on every state change; a re-break would move the photo mid-game.
        for (n in 4..30) assertEquals(messageParagraphs(s(n)), messageParagraphs(s(n)), "n=$n")
    }

    @Test
    fun `every chunk is one to four sentences and they add up`() {
        for (seed in 0 until 2000) for (n in 4..40) {
            val sizes = chunkSizes(n, seed * 7919)
            assertEquals(n, sizes.sum(), "seed=$seed n=$n")
            assertTrue(sizes.all { it in 1..4 }, "seed=$seed n=$n: $sizes")
        }
    }

    @Test
    fun `chunks are weighted to two and three sentences`() {
        val counts = IntArray(5)
        for (seed in 0 until 5000) chunkSizes(200, seed * 104729).dropLast(1).forEach { counts[it]++ }
        val total = counts.sum().toDouble()
        val share = { k: Int -> counts[k] / total }
        // Weights 1:3:3:1 ⇒ 12.5% · 37.5% · 37.5% · 12.5%.
        assertTrue(share(2) + share(3) in 0.72..0.78, "2–3 share ${share(2) + share(3)}")
        assertTrue(share(1) in 0.10..0.15 && share(4) in 0.10..0.15, "1: ${share(1)} 4: ${share(4)}")
    }

    @Test
    fun `openers of one length no longer share one shape`() {
        // S161: every opener broke into the same three blocks. Twenty different 8-sentence texts must not.
        val shapes = (1..20).map { k -> shape((1..8).joinToString(" ") { "Day $k stop $it went well." }) }.toSet()
        assertTrue(shapes.size >= 5, "only ${shapes.size} distinct shapes: $shapes")
    }

    @Test
    fun `three sentences or fewer stay one bubble`() {
        for (n in 1..3) assertEquals(1, messageParagraphs(s(n)).size, "n=$n")
    }

    @Test
    fun `no word is lost or moved`() {
        val t = (1..14).joinToString(" ") { "I walked to St. Place $it and back." }
        assertEquals(t, messageParagraphs(t).joinToString(" "))
        assertTrue(messageParagraphs(t).none { it.endsWith("St.") })
    }

    private fun long(k: Int, words: Int) =
        "Stop $k " + (1..words - 3).joinToString(" ") { "word" } + " ended."

    @Test
    fun `no bubble of several sentences passes sixty words`() {
        // S162, user: the wall bubble. 25-word sentences drawn four together were 100 words.
        for (n in 4..20) for (w in listOf(18, 25, 32, 40)) {
            val text = (1..n).joinToString(" ") { long(it, w) }
            val bubbles = messageParagraphs(text)
            assertEquals(text, bubbles.joinToString(" "), "n=$n w=$w")
            bubbles.forEach { b ->
                assertTrue(wordCount(b) <= 60 || splitSentences(b).size == 1, "n=$n w=$w: ${wordCount(b)} words")
            }
        }
    }

    @Test
    fun `one sentence past sixty words is never cut`() {
        val text = listOf(long(1, 10), long(2, 75), long(3, 10), long(4, 10)).joinToString(" ")
        assertTrue(messageParagraphs(text).any { it == long(2, 75) })
    }

    @Test
    fun `a chunk under the cap breaks exactly as drawn`() {
        val text = (1..14).joinToString(" ") { long(it, 10) }
        assertEquals(chunkSizes(14, textSeed(text)), shape(text))
    }
}
