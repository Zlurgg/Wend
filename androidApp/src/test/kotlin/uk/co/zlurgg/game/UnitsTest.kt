package uk.co.zlurgg.game

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S104 — pins the unit rule the player's distances and the map's scale bar BOTH have to obey.
 *
 * These run on the JVM, where `unitTests.isReturnDefaultValues = true` makes `Build.VERSION.SDK_INT`
 * read 0. That is not a limitation here, it is the interesting half: it exercises the **region-list
 * fallback**, which is the branch that runs for real on API 24–27 devices (minSdk is 24) and the one
 * that can silently drift from the library's own lists. The ICU branch above it is Android-only and is
 * a device check, not a unit-test one.
 */
class UnitsTest {

    @Test
    fun `metric regions read km`() {
        for (tag in listOf("FR", "DE", "JP", "AU", "NZ", "CA", "SA", "TH", "SN", "HU")) {
            val locale = Locale.Builder().setLanguage("en").setRegion(tag).build()
            assertFalse(usesMiles(locale), "$tag should read km")
            assertEquals("100 km", formatDistance(100.0, locale), "$tag")
        }
    }

    @Test
    fun `US and its territories read miles`() {
        for (tag in listOf("US", "PR", "GU", "AS", "MP", "VI", "FM", "MH", "PW", "LR")) {
            val locale = Locale.Builder().setLanguage("en").setRegion(tag).build()
            assertTrue(usesMiles(locale), "$tag should read miles")
        }
    }

    /**
     * The case most likely to be got wrong by intuition: the UK is **miles**, not km. The library maps
     * `MeasurementSystem.UK` to `YardsAndMiles`, so a GB device shows miles on the scale bar — and the
     * chat has to agree with it or the two surfaces contradict each other on one screen.
     */
    @Test
    fun `UK and its territories read miles, not km`() {
        for (tag in listOf("GB", "IM", "JE", "GG", "GI", "BM", "KY", "FK", "MM", "BZ")) {
            val locale = Locale.Builder().setLanguage("en").setRegion(tag).build()
            assertTrue(usesMiles(locale), "$tag should read miles")
        }
    }

    @Test
    fun `miles conversion rounds to a whole unit`() {
        val gb = Locale.Builder().setLanguage("en").setRegion("GB").build()
        assertEquals("62 mi", formatDistance(100.0, gb))
        // The FROZEN-band distance a global first guess produces — the number a player actually sees.
        assertEquals("7456 mi", formatDistance(12000.0, gb))
    }

    @Test
    fun `a region with no country still resolves`() {
        // `Locale("en")` has an empty country. It must not throw, and metric is the right default:
        // it is what the library's own `fallbackDefaultPrimaryMeasure` returns for an unlisted region.
        val noRegion = Locale.Builder().setLanguage("en").build()
        assertFalse(usesMiles(noRegion))
        assertEquals("5 km", formatDistance(5.0, noRegion))
    }
}
