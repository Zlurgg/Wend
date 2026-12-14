package uk.co.zlurgg.generator

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** S188 — step 0's overlap arithmetic (`docs/plans/pin-variety.md`), pinned on hand-computed answers. */
class PinVarietyMainTest {

    @Test
    fun `jaccard is intersection over union case folded`() {
        assertEquals(1.0, jaccard(listOf("A", "b"), listOf("a", "B")))
        assertEquals(0.0, jaccard(listOf("a"), listOf("b")))
        assertEquals(1.0 / 3, jaccard(listOf("a", "b"), listOf("b", "c")))
        assertEquals(1.0, jaccard(emptyList(), emptyList()), "two empty lists are the same list")
        assertEquals(0.0, jaccard(listOf("a"), emptyList()))
    }

    @Test
    fun `mean pairwise averages every pair once`() {
        // (ab,ab)=1, (ab,bc)=1/3, (ab,bc)=1/3 → 5/9
        assertEquals(5.0 / 9, meanPairwise(listOf(listOf("a", "b"), listOf("a", "b"), listOf("b", "c")))!!, 1e-12)
        assertNull(meanPairwise(listOf(listOf("a"))))
    }
}
