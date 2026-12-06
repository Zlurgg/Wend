package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * S113 — **the pick key's ordering, pinned.**
 *
 * The whole S113 harness finding is a statement about this comparator, and `compareValuesBy` is the
 * shape where a reordered term still compiles and quietly changes every batch after it (S111's
 * mechanical-port lesson). The cases below are the recorded ones, not invented.
 */
class OpenerPickKeyTest {

    private fun key(
        named: Int, words: Int, looping: Boolean = false, loopAware: Boolean = false,
        clean: Boolean = true, endsClean: Boolean = true,
    ) = GameSession.OpenerPickKey(
        clean = clean, endsClean = endsClean, named = named, words = words,
        nextDay = false, looping = looping, loopAware = loopAware,
    )

    @Test
    fun `the OLD key prefers the higher named attempt even when it loops`() {
        // Cape Town, run 4, verbatim: a clean 144w/n2 opener lost to a 426w/n13 one repeating x12.
        val loopingList = key(named = 13, words = 426, looping = true, loopAware = false)
        val cleanShort = key(named = 2, words = 144, looping = false, loopAware = false)
        assertTrue(loopingList > cleanShort, "this is the defect S113 measured, not a wish")
    }

    @Test
    fun `the LOOP-AWARE key reverses exactly that case`() {
        val loopingList = key(named = 13, words = 426, looping = true, loopAware = true)
        val cleanShort = key(named = 2, words = 144, looping = false, loopAware = true)
        assertTrue(cleanShort > loopingList)
    }

    @Test
    fun `loop-awareness does NOT outrank clean or endsClean`() {
        // It corrects `named`; it does not re-rank the key. A leaking non-looper must still lose to a
        // clean looper, or the arm is a bracket rather than one variable.
        val cleanLooper = key(named = 3, words = 300, looping = true, loopAware = true)
        val dirtyShort = key(named = 3, words = 100, looping = false, loopAware = true, clean = false)
        assertTrue(cleanLooper > dirtyShort)
        val cutNonLooper = key(named = 3, words = 100, looping = false, loopAware = true,
                               clean = false, endsClean = false)
        val endedLooper = key(named = 3, words = 300, looping = true, loopAware = true, clean = false)
        assertTrue(endedLooper > cutNonLooper)
    }

    @Test
    fun `with looping equal the key still prefers more named then fewer words`() {
        assertTrue(key(named = 5, words = 200, loopAware = true) > key(named = 4, words = 200, loopAware = true))
        assertTrue(key(named = 5, words = 150, loopAware = true) > key(named = 5, words = 300, loopAware = true))
    }

    @Test
    fun `two loopers under the loop-aware key fall back to named`() {
        // Hiroshima, run 3: 1632w/n9 x14 vs 1434w/n11 x28 — both loop, so the term ties and the key
        // must still make a choice rather than becoming arbitrary.
        assertTrue(key(named = 11, words = 1434, looping = true, loopAware = true) >
            key(named = 9, words = 1632, looping = true, loopAware = true))
    }
}
