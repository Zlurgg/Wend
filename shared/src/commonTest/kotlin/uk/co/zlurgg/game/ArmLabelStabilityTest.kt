package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * S125 — **[ArmRails.label] must not move**, ever.
 *
 * Every batch status line and every offline read keys on it, so a refactor that changed one byte
 * would silently re-label part of the corpus. These fixtures were captured by PRINTING the labels
 * before [ArmRails.switches] was split out of [ArmRails.label] — measured values, not values written
 * down from reading the code, which is the only kind that can catch the refactor they exist for.
 */
class ArmLabelStabilityTest {

    /**
     * Arms NOT derived from [ArmRails.DEFAULT]. These labels have not moved and must not: the S125
     * merge changed what the default IS, and nothing about how a label is spelled.
     */
    private val unmoved = mapOf(
        "baseline" to "v11 greedy",
        "seeded" to "v11 sampled seeded",
        "seeded-placebo-tight" to "v11 sampled seeded placebotightpins",
        "seeded-rotate-no-short-note" to "v11_no_short_note sampled rotate seeded",
        "seeded-rotate-leakrank" to "v11_no_short_note sampled rotate seeded leakrank",
    )

    /**
     * Arms derived from [ArmRails.DEFAULT], which **deliberately moved at S125** when `path` and
     * `askpip` merged into it. Recorded rather than deleted: this test is what proved the move was
     * intended, by failing when it happened. A label change nobody had to acknowledge is the failure
     * mode here, not the change itself.
     */
    private val movedByTheS125Merge = mapOf(
        "default" to "v11_no_short_note sampled rotate mask path askpip",
        "seam" to "v11_no_short_note sampled rotate mask path askpip seam",
        "looptrim" to "v11_no_short_note sampled rotate mask path askpip looptrim",
        "sampled-rotate-floor-trim" to "v11_picture_floor sampled rotate cap=600 mask path askpip",
        // Split off the prose arm at S125 and derived from the default, so it moves WITH the default
        // by design — that is the whole point of it.
        "seeded-default" to "v11_no_short_note sampled rotate seeded mask path askpip",
    )

    private val golden = unmoved + movedByTheS125Merge

    @Test
    fun `every arm label is byte-identical to what it was before the switches split`() {
        for ((name, expected) in golden) {
            assertEquals(expected, armRailsNamed(name)!!.label, "arm '$name' changed its label")
        }
    }

    @Test
    fun `the badge separates the two arms a playtest confuses`() {
        // The whole reason `switches` exists: these two rendered identically as "v11_…" in a toolbar,
        // and a playtest was read against the wrong one twice (S123, S125).
        assertEquals("default", armRailsNamed("default")!!.switches)
        assertEquals("baseline", armRailsNamed("baseline")!!.switches)
        assertEquals("rotate mask path askpip seam", armRailsNamed("seam")!!.switches)
        assertEquals("rotate mask path askpip looptrim", armRailsNamed("looptrim")!!.switches)
    }

    @Test
    fun `the badge never comes back blank`() {
        // A blank badge is worse than a wrong one: it reads as "no arm information available" when
        // the truth is "the shipping arm".
        for (n in listOf("baseline", "v11", "default", "seeded", "seam", "looptrim")) {
            assertEquals(true, armRailsNamed(n)!!.switches.isNotBlank(), n)
        }
    }

    @Test
    fun `the label is its rail plus its decoder plus its switches and nothing else`() {
        // The structural invariant behind the split, so a future token added to one and not the other
        // fails here rather than in a batch six sessions later. DEFAULT and BASELINE are excluded
        // because they deliberately name themselves rather than list their switches.
        for (n in listOf("seam", "seeded-rotate-leakrank", "looptrim")) {
            val a = armRailsNamed(n)!!
            val head = a.label.substringBefore(if (a.sampled) " sampled" else " greedy")
            val tail = a.label.removePrefix(head).removePrefix(if (a.sampled) " sampled" else " greedy").trim()
            assertEquals(if (tail.isEmpty()) "default" else tail, a.switches, "arm '$n'")
        }
    }
}
