package uk.co.zlurgg.generator

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** S183 — `plan-spike`'s flags: `--research` is the one without a value; anything unknown or dangling is refused. */
class PlanSpikeTest {

    @Test
    fun `research takes no value and sits anywhere among the valued flags`() {
        val f = parseSpikeFlags(listOf("--fm-writer", "b", "--research", "--points", "p.json", "--out", "o", "--credit-ceiling", "40"))!!
        assertEquals("b", f["--fm-writer"])
        assertEquals("p.json", f["--points"])
        assertEquals("40", f["--credit-ceiling"])
        assertEquals(true, "--research" in f)
        assertEquals(false, "--research" in parseSpikeFlags(listOf("--out", "o"))!!)
    }

    @Test
    fun `an unknown flag or a valued flag with no value is refused`() {
        assertNull(parseSpikeFlags(listOf("--out")))
        assertNull(parseSpikeFlags(listOf("--seeds", "3")))
        assertNull(parseSpikeFlags(listOf("--research", "on")))
    }
}
