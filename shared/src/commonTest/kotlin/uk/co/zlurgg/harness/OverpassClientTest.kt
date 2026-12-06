package uk.co.zlurgg.harness

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OverpassClientTest {

    @Test
    fun `name_en wins over local script name`() {
        val tags = mapOf("name" to "שער האשפות", "name:en" to "Dung Gate")
        assertEquals("Dung Gate", displayName(tags))
    }

    @Test
    fun `name_en wins over Hebrew name for Burnt House Museum`() {
        val tags = mapOf("name" to "מוזיאון הבית השרוף", "name:en" to "Burnt House Museum")
        assertEquals("Burnt House Museum", displayName(tags))
    }

    @Test
    fun `name_en wins over Japanese name for Fuji Omuro Sengen Shrine`() {
        val tags = mapOf("name" to "富士御室浅間神社", "name:en" to "Fuji Omuro Sengen Shrine")
        assertEquals("Fuji Omuro Sengen Shrine", displayName(tags))
    }

    @Test
    fun `shouty RESTAURANT prefix glued to Japanese name gets stripped`() {
        val tags = mapOf("name" to "RESTAURANTいこい")
        assertEquals("いこい", displayName(tags))
    }

    @Test
    fun `shouty CAFE prefix with space gets stripped`() {
        val tags = mapOf("name" to "CAFE Bar Arsenale")
        assertEquals("Bar Arsenale", displayName(tags))
    }

    @Test
    fun `mixed-case name with no shouty prefix passes through unchanged`() {
        val tags = mapOf("name" to "The Kings Arms")
        assertEquals("The Kings Arms", displayName(tags))
    }

    @Test
    fun `short acronym BBC is preserved`() {
        val tags = mapOf("name" to "BBC Studios")
        assertEquals("BBC Studios", displayName(tags))
    }

    @Test
    fun `runs of 4-plus uppercase letters get title-cased`() {
        val tags = mapOf("name" to "TONY'S DINER")
        assertEquals("Tony's Diner", displayName(tags))
    }

    @Test
    fun `non-Latin name without name_en falls through untouched`() {
        // Known limitation — OSM doesn't store transliteration reliably and we don't
        // bolt one on. Flagged in session-10 handover as a Session 11+ refinement.
        val tags = mapOf("name" to "کافه ایران")
        assertEquals("کافه ایران", displayName(tags))
    }

    @Test
    fun `int_name is preferred when name_en absent`() {
        val tags = mapOf("name" to "富士御室浅間神社", "int_name" to "Fuji Omuro Shrine")
        assertEquals("Fuji Omuro Shrine", displayName(tags))
    }

    @Test
    fun `null returned when no name tag at all`() {
        assertNull(displayName(emptyMap()))
    }

    @Test
    fun `blank name treated as missing`() {
        assertNull(displayName(mapOf("name" to "   ")))
    }

    @Test
    fun `toMenuPhrase uses displayName for restaurant amenity`() {
        // End-to-end: a restaurant tagged with the shouty Japanese name reads cleanly.
        val el = OsmElement(
            type = "node",
            id = 1L,
            tags = mapOf("amenity" to "restaurant", "name" to "RESTAURANTいこい"),
        )
        assertEquals("restaurant, いこい", el.toMenuPhrase())
    }

    @Test
    fun `toMenuPhrase uses displayName for cafe amenity with shouty prefix`() {
        val el = OsmElement(
            type = "node",
            id = 2L,
            tags = mapOf("amenity" to "cafe", "name" to "CAFE Bar Arsenale"),
        )
        assertEquals("café, Bar Arsenale", el.toMenuPhrase())
    }
}
