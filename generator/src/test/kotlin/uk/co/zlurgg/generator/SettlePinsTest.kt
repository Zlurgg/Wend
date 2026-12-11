package uk.co.zlurgg.generator

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import uk.co.zlurgg.harness.OsmElement

/** S187 — the coverage half's answers (`agentic-open` decision 1): the nearest named settlement, or a counted rejection. */
class SettlePinsTest {

    @Test
    fun `a pin settles on its nearest named settlement and keeps where it fell`() {
        val els = listOf(
            OsmElement("node", 7, 44.235, -76.48, tags = mapOf("place" to "village", "name" to "Near Village", "wikidata" to "Q1")),
            OsmElement("node", 8, 44.30, -76.48, tags = mapOf("place" to "city", "name" to "Big City")),
            OsmElement("area", 9, tags = mapOf("admin_level" to "2", "boundary" to "administrative", "name" to "Canada")),
        )
        val (anchor, outcome) = settle("pin1", 44.23, -76.48, els)
        assertEquals("Near Village", anchor!!.label)
        assertEquals("village", anchor.open!!.place)
        assertEquals("Q1", anchor.open!!.wikidata)
        assertEquals(44.23, anchor.open!!.pinLat)
        assertEquals("Canada", outcome.country)
        assertNull(outcome.rejected)
    }

    @Test
    fun `a pin with no settlement within reach is rejected with its reason`() {
        val (anchor, outcome) = settle("pin2", 0.0, 0.0, listOf(OsmElement("node", 1, 1.0, 1.0, tags = mapOf("place" to "town", "name" to "Far"))))
        assertNull(anchor)
        assertEquals("no named settlement within 20 km", outcome.rejected)
    }

    @Test
    fun `pair-with copies the frozen context and the open data and refuses another list`() {
        val root = kotlin.io.path.createTempDirectory("pair").toFile()
        val batch = File(root, "first").apply { mkdirs() }
        File(batch, "ab-anchors.json").writeText("[A]")
        File(batch, "itinerary-context.json").writeText("{ctx}")
        File(batch, "open-day.json").writeText("{open}")
        val anchors = File(root, "a.json").apply { writeText("[A]") }
        val out = File(root, "second")
        assertNull(pairWithBatch(batch, anchors, out))
        assertEquals("{ctx}", File(out, "itinerary-context.json").readText())
        assertEquals("{open}", File(out, "open-day.json").readText())
        val other = File(root, "b.json").apply { writeText("[B]") }
        assertEquals(true, pairWithBatch(batch, other, File(root, "third"))?.contains("is not --anchors"))
        val parsed = parseOptions(arrayOf("--writer", "apple", "--fm-writer", "x", "--out", "o", "--anchors", "a.json", "--arm", "agentic-open-position", "--credit-ceiling", "9", "--pair-with", "d")).getOrThrow()
        assertEquals(File("d"), parsed.pairWith)
        assertEquals(true, parseOptions(arrayOf("--writer", "apple", "--fm-writer", "x", "--out", "o", "--n", "2", "--pair-with", "d")).isFailure, "needs --anchors")
    }
}
