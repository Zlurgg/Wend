package uk.co.zlurgg.harness

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Session 46 (roadmap C, step 1) — pure-function coverage for the random Wikivoyage location switch:
 * the quality floor [classifyForRandom], the cosmetic [parseGeo], the curated fallback picker, and a
 * guard on the locked place-category set. The network path (pool build, live pick) is verified
 * on-device, not here.
 */
class AnchorPickerTest {

    // A rich, specific city article — the kind a random pull should ACCEPT.
    private val richCity = """
        Anytown is a coastal town.
        == See ==
        {{see|name=Old Harbour|content=the working quay}}
        {{see|name=Castle|content=a ruin above the bay}}
        == Do ==
        {{do|name=Cliff Path|content=a coastal walk}}
        {{do|name=Boat Trip|content=around the headland}}
        == Eat ==
        {{eat|name=The Smokehouse|content=fresh fish}}
        {{geo|50.12345|-5.05000|zoom=13}}
        {{guidecity}}
    """.trimIndent()

    // ---- classifyForRandom (the within-pool quality floor) ----

    @Test
    fun `classifyForRandom accepts a rich specific article`() {
        assertNull(classifyForRandom(richCity), "5 listings + city template → accept")
    }

    @Test
    fun `classifyForRandom rejects an aggregate region even if it has listings`() {
        val region = richCity.replace("{{guidecity}}", "{{guideregion}}")
        assertEquals("aggregate-region", classifyForRandom(region))
    }

    @Test
    fun `classifyForRandom rejects an article below the listings floor`() {
        val thin = """
            A quiet place.
            == See ==
            {{see|name=The Green|content=a small common}}
            {{guidecity}}
        """.trimIndent()
        val reject = classifyForRandom(thin, minListings = 4)
        assertNotNull(reject)
        assertTrue(reject.startsWith("too-few-listings"), "got: $reject")
    }

    // ---- parseGeo (the map-pin answer coord) ----

    @Test
    fun `parseGeo reads lat and long from the geo template incl negatives and extra params`() {
        assertEquals(35.08444 to -106.65111, parseGeo("x {{geo|35.08444|-106.65111}} y"))
        assertEquals(-13.02061 to 132.52808, parseGeo("{{geo|-13.02061|132.52808|zoom=9|layer=M}}"))
    }

    @Test
    fun `parseGeo handles a leading named param before the coords Tarra-Bulga zoom-first variant`() {
        // S59 audit: the one "miss" in the coverage sample was {{geo|zoom=13|lat|long}} — a named param
        // FIRST, which defeated the old position-locked regex and fell through to (0,0).
        assertEquals(-38.4409 to 146.5505, parseGeo("{{geo|zoom=13|-38.4409|146.5505}}"))
        assertEquals(50.12345 to -5.05000, parseGeo("{{geo|id=Q42|zoom=13|50.12345|-5.05000}}"))
    }

    @Test
    fun `parseGeo returns null when there is no geo template`() {
        assertNull(parseGeo("An article with no coordinates template at all."))
    }

    // ---- CuratedAnchorPicker (default + random-picker fallback) ----

    @Test
    fun `CuratedAnchorPicker never returns the excluded anchor when others exist`() = runTest {
        val picker = CuratedAnchorPicker(UkAnchors.seed)
        repeat(30) {
            assertFalse(picker.pick(exclude = "York").label == "York")
        }
    }

    @Test
    fun `CuratedAnchorPicker returns the only anchor even when it is the excluded one`() = runTest {
        val only = Anchor("Solo", 0.0, 0.0, 0.0)
        assertEquals("Solo", CuratedAnchorPicker(listOf(only)).pick(exclude = "Solo").label)
    }

    // ---- the locked place-category set (step 0, S46) ----

    @Test
    fun `PLACE_CATEGORIES is the four place types over Guide and Star no itineraries or dive guides`() {
        assertEquals(8, PLACE_CATEGORIES.size)
        for (status in listOf("Guide", "Star")) {
            for (type in listOf("cities", "districts", "parks", "rural areas")) {
                assertTrue("$status $type" in PLACE_CATEGORIES)
            }
        }
        assertTrue(PLACE_CATEGORIES.none { "itinerar" in it || "dive" in it })
    }
}
