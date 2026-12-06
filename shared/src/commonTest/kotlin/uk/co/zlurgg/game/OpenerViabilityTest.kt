package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.WikiSection

/**
 * S94 — the viability gate's one measurement, re-based off paragraph shape onto **named fed items**.
 *
 * S92 built the gate on non-blank line count believing it was counting stops; S93 verified it on
 * device and found it was counting paragraphs — it fired on Buenos Aires, a complete day written in
 * one paragraph, and burned a ~76 s generation on an opener that had already worked, while passing
 * three-paragraph openers that named nothing they were given.
 *
 * The cases below are the real recorded ones from that corpus, not invented, because the whole point
 * of the unit change is which records it separates. `MIN_OPENER_NAMED` is private, so the boundary
 * cases assert against the literal 2 — if the threshold moves, these should be re-read against the
 * corpus rather than nudged.
 */
class OpenerViabilityTest {

    private fun listing(name: String) = Listing(name = name, type = WikiSection.SEE, description = "")
    private fun pin(label: String) = NearPin(
        qid = "Q1", category = "landform", label = label, title = label, sitelinks = 10, km = 1.0,
    )

    @Test
    fun `both fed channels count — a named pin is a named fed item`() {
        // Buenos Aires attempt 0 (S93): one fed menu item, one fed near-pin, 84 words, ONE paragraph.
        // The line count scored it 1 and fired; it is a complete day and must not fire.
        val text = "I had coffee at Confiteria Ideal, walked out to Torre Monumental, and watched the " +
            "river go brown in the afternoon light."
        val menu = listOf(listing("Confiteria Ideal"), listing("Feria de Anticuarios"))
        val pins = listOf(pin("Torre Monumental"), pin("Puerto Madero"))
        assertEquals(2, namedFedItems(text, menu, pins))
        assertTrue(namedFedItems(text, menu, pins) >= 2, "a complete day must not fire the gate")
    }

    @Test
    fun `a menu-only opener still counts with no pins fetched`() {
        val text = "I climbed to the Atuh Beach steps, then sat a while at Diamond Beach."
        val menu = listOf(listing("Atuh Beach"), listing("Diamond Beach"), listing("Crystal Bay"))
        assertEquals(2, namedFedItems(text, menu, emptyList()))
    }

    @Test
    fun `the failure the line count could not see — three paragraphs naming nothing fed`() {
        // Cancún (S92): 191 words over three paragraphs, naming NOTHING of 18 listings and 3 pins.
        // Non-blank lines scored it 3 and it sailed through; it is unplayable.
        val text = "I wandered the beach in the morning.\n\nI ate something fried by the roadside.\n\n" +
            "In the evening the wind came off the water and I turned for home."
        val menu = listOf(listing("Museo Maya"), listing("El Rey Ruins"), listing("Mercado 28"))
        val pins = listOf(pin("Isla Mujeres"))
        assertEquals(0, namedFedItems(text, menu, pins))
        assertTrue(namedFedItems(text, menu, pins) < 2, "the gate must fire on this")
    }

    @Test
    fun `one named item is a thin day and fires`() {
        // Washington D.C./East End (S92, 75 words) and San Diego/Downtown (44 and 58) are all this
        // shape: one fed thing named off an 18-item menu.
        val text = "I walked past Eastern Market and bought a coffee, then headed home in the drizzle."
        val menu = listOf(listing("Eastern Market"), listing("Folger Shakespeare Library"))
        assertEquals(1, namedFedItems(text, menu, emptyList()))
        assertTrue(namedFedItems(text, menu, emptyList()) < 2, "the gate must fire on this")
    }

    @Test
    fun `the shortening rule holds — all distinctive tokens never one shared common word`() {
        val text = "I stopped at the Ideal for a coffee, then on to Central Station."
        // "Confiteria Ideal" shortened to "the Ideal" is NOT matched: the conservative token-subset
        // requires every distinctive token, which is what stops "Central Cafe" matching on "Central".
        assertFalse(namedInOpener("Confiteria Ideal", text))
        assertFalse(namedInOpener("Central Cafe", text))
        assertTrue(namedInOpener("Central Station", text))
    }

    @Test
    fun `accents and ampersands normalise rather than blocking a match`() {
        val text = "Lunch was at Cafe Tortoni, then the Ruiz and Sons yard."
        assertTrue(namedInOpener("Café Tortoni", text))
        assertTrue(namedInOpener("Ruiz & Sons", text))
    }

    @Test
    fun `a rendered menu line still matches on its name half`() {
        // The old caller handed this function a "name — description" line; it still strips one.
        val text = "I spent an hour in the Feria de Anticuarios."
        assertTrue(namedInOpener("Feria de Anticuarios — nearly 70 stands of antiques", text))
    }

    @Test
    fun `an empty or blank opener counts zero rather than throwing`() {
        val menu = listOf(listing("Eastern Market"))
        assertEquals(0, namedFedItems("", menu, emptyList()))
        assertEquals(0, namedFedItems("   \n\n  \n", menu, emptyList()))
    }

    @Test
    fun `nothing fed means nothing to name — degrades to zero not a crash`() {
        assertEquals(0, namedFedItems("A perfectly nice day out.", emptyList(), emptyList()))
    }

    // ── S94: the truncation trim ─────────────────────────────────────────────────────────────────

    @Test
    fun `a truncated opener is cut back to its last complete sentence`() {
        // El Hierro's shape: runs to the 400-token cap and stops mid-phrase.
        val cut = "I walked the ridge path. The wind came hard off the sea. By late afternoon I was"
        assertEquals("I walked the ridge path. The wind came hard off the sea.", trimToLastSentence(cut))
    }

    @Test
    fun `an opener that already ends cleanly is returned untouched`() {
        val clean = "I walked the ridge path. The wind came hard off the sea."
        assertEquals(clean, trimToLastSentence(clean))
        // The host's `ends_clean` counts a closing quote as terminal, so these are clean too.
        val quoted = "The sign read \u201cno entry.\u201d"
        assertEquals(quoted, trimToLastSentence(quoted))
        assertEquals("She said \"go on.\"", trimToLastSentence("She said \"go on.\""))
    }

    @Test
    fun `a closing quote belonging to the last sentence is carried not stripped`() {
        val cut = "He shouted \"mind the step!\" and then I"
        assertEquals("He shouted \"mind the step!\"", trimToLastSentence(cut))
    }

    @Test
    fun `paragraph structure survives the trim`() {
        val cut = "I ate at the market.\n\nI walked to the cave.\n\nOn the way back I"
        assertEquals("I ate at the market.\n\nI walked to the cave.", trimToLastSentence(cut))
    }

    @Test
    fun `never returns empty — a fragment with no sentence at all is left alone`() {
        assertEquals("I walked and walked and", trimToLastSentence("I walked and walked and"))
        assertEquals("", trimToLastSentence(""))
        assertEquals("   ", trimToLastSentence("   "))
    }

    @Test
    fun `the trim runs after the markdown strip so a trailing break line cannot fool it`() {
        val raw = "I ate at the market. Then I\n\n***\n"
        assertEquals("I ate at the market.", trimToLastSentence(stripMarkdownEmphasis(raw)))
    }
}
