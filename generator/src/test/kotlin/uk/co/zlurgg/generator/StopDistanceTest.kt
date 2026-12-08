package uk.co.zlurgg.generator

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** S183 — the planned day's distances: km from the pin, legs between resolved stops, and unresolved counted. */
class StopDistanceTest {

    @Test
    fun `legs join resolved stops and skip an unresolved one`() {
        // Cologne's pin; the cathedral beside it, a stop Nominatim missed, then Bonn (~25 km south).
        val d = dayDistances(
            "Cologne", 50.95, 6.9667, "Cologne, Germany",
            listOf("Kölner Dom" to "q1", "Missing" to "q2", "Bonn" to "q3"),
            listOf(Point("Kölner Dom", 50.9413, 6.9583), null, Point("Bonn", 50.7374, 7.0982)),
        )
        assertEquals(1, d.unresolved)
        assertNull(d.stops[0].legKm, "the first stop has no leg")
        assertNull(d.stops[1].kmFromPin)
        val leg = d.stops[2].legKm!!
        assertTrue(leg in 22.0..27.0, "cathedral to Bonn, measured from the last resolved stop: $leg")
        assertEquals(leg, d.totalLegKm)
        assertTrue(d.maxKmFromPin!! in 23.0..28.0)
    }

    @Test
    fun `a differently-named hit is kept for the reader and never measured`() {
        val d = dayDistances(
            "Port Angeles", 48.11, -123.44, null,
            listOf("Port Angeles Cafe" to "q", "Kokopelli Grill" to "q", "Harvard Museum of Natural History" to "q"),
            listOf(
                Point("Angeles Taproom, 116, North Lincoln Street", 48.115, -123.43),
                Point("Kokopelli Grill, 203, East Front Street", 48.12, -123.43),
                Point("Harvard Museum of Natural History, Kirkland Street", 48.2, -123.4),
            ),
        )
        assertEquals(1, d.mismatched); assertEquals(0, d.unresolved)
        assertEquals("Angeles Taproom, 116, North Lincoln Street", d.stops[0].resolvedName)
        assertNull(d.stops[0].kmFromPin, "a mismatch is not measured")
        assertNull(d.stops[1].legKm, "the leg starts at the first MATCHED stop")
        assertTrue(namesMatch("Boston Tea Party Ships and Museum", "Boston Tea Party - Ships and Museum"), "punctuation folds")
        assertTrue(namesMatch("Café Central", "Cafe Central"))
        assertTrue(!namesMatch("Cologne Brewery", "Gaffel Brewery"))
    }

    @Test
    fun `nothing resolved has no distances and the query carries the where text`() {
        val d = dayDistances("X", 0.0, 0.0, null, listOf("A" to "A"), listOf(null))
        assertNull(d.maxKmFromPin); assertNull(d.totalLegKm); assertEquals(1, d.unresolved)
        assertEquals("Cologne Cathedral, Cologne, Germany", stopQuery("Cologne Cathedral", "Cologne, Germany"))
        assertEquals("Fort Henry", stopQuery("Fort Henry", null))
    }
}
