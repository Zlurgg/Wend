package uk.co.zlurgg.harness

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * S81 — the live block's two halves (the date line, the weather bullets) gate independently, so a
 * partial Open-Meteo response can never print a heading with nothing under it. An empty slot at 1-bit
 * gets filled ([[project-directives-do-double-duty]]).
 */
class LiveFactsEdgeTest {

    @Test
    fun `a date with no weather never reads as the opening line`() {
        // S123 — `Today is <date>.` at the head of the block was copied into the opener verbatim.
        // With no weather to label there is nothing but a sentence left, so it is phrased as a
        // property of the trip rather than as a line an opener would start with.
        val block = renderLiveBlock(LiveFacts("2026-08-09T14:00", null, null, null, null, null, null, null))!!
        assertTrue(block.contains("You are writing about a Sunday in August."))
        assertFalse(block.contains("Today is "), "the headline sentence is what the opener copied")
        assertFalse(block.contains("The weather"), "no weather heading with nothing under it")
        // S123, third pass — no day number and no year anywhere in the fed block. The precision
        // is what was being copied, not the position: three openers in ten still opened on
        // "Tuesday, 8 September 2026." with the date already demoted to a heading.
        assertFalse(block.contains("9"), "a day number is a dateline waiting to happen: $block")
        assertFalse(block.contains("2026"), "and so is a year: $block")
    }

    @Test
    fun `S91 arm 1 — the wind bullet is dropped and every other bullet is untouched`() {
        // The arm's whole variable. Both "feel the weather" INSTRUCTIONS were already removed in turn
        // and wind stayed 10/10 either way, so the bullet is the last thing that could be feeding it.
        // What makes it the candidate: per bullet on the same records, the wind figure is used 10/10,
        // the condition word 6-7/10, a temperature figure 0-1/10 — wind is privileged, plausibly as
        // the only weather fact that can ACT in a sentence.
        //
        // The negative invariant is the point ([[feedback-dont-unit-test-prompt-prose]]): one bullet
        // leaves, the rest of the block's shape stays exactly as the paired baseline fed it.
        val block = renderLiveBlock(
            LiveFacts("2026-08-09T14:00", "clear sky", "overcast", 9.0, 8.0, 16.0, 5.0, 4.0),
        )!!
        assertFalse(block.contains("wind"), "the wind bullet is the arm — it must not be fed")
        assertTrue(block.contains("- clear sky"))
        assertTrue(block.contains("- overcast over the day"))
        assertTrue(block.contains("- 9°C now, feels like 8°C"))
        assertTrue(block.contains("- high 16°C, low 5°C"))
        // S123 — the date rides on the heading LINE, so the bullet list is weather and only
        // weather. A date bullet turned Mataró into a three-day diary with invented dates.
        assertTrue(block.contains("The weather on a Sunday in August:"))
        assertFalse(block.contains("- the date"), "the date is not a list item — a list gets enumerated")
        assertFalse(block.contains("2026"), "no year is fed — an exact figure gets recited")
        assertTrue(block.trimEnd().endsWith("Let the weather be something you felt at one stop, not recited."))
    }

    @Test
    fun `weather with no usable date prints the weather alone`() {
        val block = renderLiveBlock(LiveFacts(null, "overcast", null, 11.0, null, null, null, null))!!
        assertFalse(block.contains("Today is"))
        assertTrue(block.contains("The weather where you are, today:"), "the heading still says WEATHER")
        assertTrue(block.contains("- overcast"))
    }

    @Test
    fun `the lean date keeps the weekday and month and drops every figure`() {
        // Known answers in both directions, on the same dates `formatLongDate` is pinned against —
        // a new formatter is an unread one until something checks it (S102/S103).
        assertEquals("a Sunday in August", formatLeanDate("2026-08-09T14:00"))
        assertEquals("a Tuesday in September", formatLeanDate("2026-09-08T09:00"))
        assertEquals("a Thursday in February", formatLeanDate("2024-02-29"), "a leap day still resolves")
        assertEquals("a Friday in January", formatLeanDate("1999-01-01"))

        // The long form is untouched — it is the RECORD's date and is cross-checked over 12 years.
        assertEquals("Sunday 9 August 2026", formatLongDate("2026-08-09T14:00"))

        // Same rejections as the long form: a lean date must never be invented from a bad input.
        assertNull(formatLeanDate(null))
        assertNull(formatLeanDate("2026-13-01"))
        assertNull(formatLeanDate("2026-02-30"))
        assertNull(formatLeanDate("not-a-date"))
    }

    /** S162: the one-figure arm drops feels-like and high/low, and nothing else moves. */
    @Test
    fun `one figure feeds the temperature now and nothing else`() {
        val f = LiveFacts("2026-11-20", "light snow", "overcast", 0.4, -3.2, 2.0, -4.0, 14.0)
        val full = renderLiveBlock(f)!!
        val one = renderLiveBlock(f, oneFigure = true)!!
        assertTrue(full.contains("- 0°C now, feels like -3°C") && full.contains("- high 2°C, low -4°C"))
        assertEquals(full.replace(", feels like -3°C", "").replace("- high 2°C, low -4°C\n", ""), one)
        assertEquals(full, renderLiveBlock(f, oneFigure = false))
    }

    /** S173: the no-figure arm drops the temperature bullet, and the condition words, date and felt line stay. */
    @Test
    fun `no figure feeds no temperature and nothing else moves`() {
        val f = LiveFacts("2026-11-20", "light snow", "overcast", 0.4, -3.2, 2.0, -4.0, 14.0)
        val one = renderLiveBlock(f, oneFigure = true)!!
        val none = renderLiveBlock(f, oneFigure = true, noFigure = true)!!
        assertEquals(one.replace("- 0°C now\n", ""), none)
        assertFalse(none.contains("°"))
        assertTrue(none.contains("- light snow") && none.contains("not recited"))
        assertEquals(none, renderLiveBlock(f, noFigure = true), "no figure needs no one-figure to drop high/low")
        // Temperature the only weather fact: the block falls back to the date line, never an empty heading.
        val tempOnly = LiveFacts("2026-11-20", null, null, 5.0, null, null, null, null)
        assertEquals(renderLiveBlock(LiveFacts("2026-11-20", null, null, null, null, null, null, null)), renderLiveBlock(tempOnly, noFigure = true))
    }
}
