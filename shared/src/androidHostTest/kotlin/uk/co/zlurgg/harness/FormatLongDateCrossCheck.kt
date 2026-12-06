package uk.co.zlurgg.harness

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * S111 — reads the instrument, in both directions, on known answers.
 *
 * [formatLongDate] was `SimpleDateFormat("EEEE d MMMM yyyy", Locale.UK)` pinned to UTC; moving the
 * engine to `commonMain` made that JVM-only, so it is now hand-rolled English names plus Sakamoto's
 * day-of-week. **A rewrite of a formatter that feeds the opener prompt is a change to a measured
 * surface**, and "it compiled" says nothing about it — this bench has been caught by a
 * compile-verified port before (S104).
 *
 * So the replacement is checked against the thing it replaced, over every date in a 12-year span
 * that brackets the corpus, including all three leap-year rules. This test can only live in
 * `androidHostTest`: the JVM oracle is exactly what `commonMain` may no longer reach.
 */
class FormatLongDateCrossCheck {

    private fun oracle(iso: String): String {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val out = SimpleDateFormat("EEEE d MMMM yyyy", Locale.UK).apply { timeZone = TimeZone.getTimeZone("UTC") }
        return out.format(parser.parse(iso)!!)
    }

    @Test
    fun `formatLongDate matches the JVM SimpleDateFormat it replaced across a 12-year span`() {
        var checked = 0
        for (y in 2019..2030) {
            for (m in 1..12) {
                val dim = when (m) {
                    1, 3, 5, 7, 8, 10, 12 -> 31
                    4, 6, 9, 11 -> 30
                    else -> if ((y % 4 == 0 && y % 100 != 0) || y % 400 == 0) 29 else 28
                }
                for (d in 1..dim) {
                    val iso = "%04d-%02d-%02d".format(y, m, d)
                    assertEquals(oracle(iso), formatLongDate(iso), "disagreed on $iso")
                    checked++
                }
            }
        }
        assertEquals(4383, checked, "the span itself moved — check the loop before the formatter")
    }

    @Test
    fun `the century leap rules agree, which is where a hand-rolled calendar goes wrong`() {
        // 2000 is a leap year (÷400), 1900 and 2100 are not (÷100 but not ÷400).
        for (iso in listOf("2000-02-29", "2000-03-01", "1900-02-28", "1900-03-01", "2100-02-28", "2100-03-01")) {
            assertEquals(oracle(iso), formatLongDate(iso), "disagreed on $iso")
        }
    }

    @Test
    fun `a full ISO timestamp is truncated to its date, as the caller feeds it`() {
        assertEquals("Sunday 9 August 2026", formatLongDate("2026-08-09T13:45:00Z"))
    }

    @Test
    fun `the OTHER direction — malformed input yields null rather than a wrong date`() {
        // The JVM original returned null by catching a parse failure. These are the inputs that
        // would slip past a hand-rolled substring parse if it only checked length.
        for (bad in listOf(null, "", "2026-08", "2026/08/09", "20260809xx", "2026-13-01", "2026-00-10",
                           "2026-02-30", "2026-08-32", "abcd-ef-gh", "2026-08-0x")) {
            assertNull(formatLongDate(bad), "expected null for ${bad ?: "null"}")
        }
    }
}
