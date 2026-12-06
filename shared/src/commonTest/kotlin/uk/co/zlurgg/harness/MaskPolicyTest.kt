package uk.co.zlurgg.harness

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S122 — **cover the term, do not delete it**, and the reveal staircase that un-covers it.
 *
 * The sentences below are **verbatim from the record**, not invented: the Canberra/Hall game played
 * on 2026-09-07 fed the model prose the strip had holed and the model copied a hole into a clue the
 * player read. Each one is asserted to survive the mask intact.
 */
class MaskPolicyTest {

    private val australia = PlaceContext("Australia", "English", listOf("Australian", "Australians"), null)

    // ── THE DEFECT, ON THE REAL SENTENCES ───────────────────────────────────────────────────────

    @Test
    fun `the sentence survives the mask where the strip destroyed it`() {
        val phrases = listOf("Canberra")
        val fed = "Lake Burley Griffin is an artificial lake in the centre of Canberra, the capital of Australia."
        assertEquals(
            "Lake Burley Griffin is an artificial lake in the centre of $MASK_BLOCK, the capital of Australia.",
            maskForbidden(fed, phrases),
        )
        // What the strip did to the same sentence, and what reached a player through it.
        assertEquals(
            "Lake Burley Griffin is an artificial lake in the centre of, the capital of Australia.",
            redactForbidden(fed, phrases),
            "the strip leaves a sentence that is not English — this is the defect being fixed",
        )
    }

    @Test
    fun `the country slice keeps its verbs`() {
        // "Aboriginal people have been living in for at least 65,000 years." — fed to the model.
        val fed = "Aboriginal people have been living in Australia for at least 65,000 years."
        assertEquals(
            "Aboriginal people have been living in $MASK_BLOCK for at least 65,000 years.",
            maskForbidden(fed, listOf("Australia")),
        )
    }

    // ── THE BLOCK ───────────────────────────────────────────────────────────────────────────────

    @Test
    fun `the block is FIXED WIDTH because length is information`() {
        val hall = maskForbidden("I walked through Hall today.", listOf("Hall"))
        val canberra = maskForbidden("I walked through Canberra today.", listOf("Canberra"))
        assertEquals(hall, canberra.replace("Canberra", "Hall"), "same render for a 4- and an 8-letter name")
        assertTrue(hall.contains(MASK_BLOCK))
    }

    @Test
    fun `a possessive rides along without being stranded`() {
        // `redactForbidden` needs ORPHAN_POSSESSIVE for this (S103); a mask needs nothing.
        assertEquals("$MASK_BLOCK's economy is strong.", maskForbidden("Canberra's economy is strong.", listOf("Canberra")))
    }

    @Test
    fun `a dotted abbreviation is covered`() {
        // `\b` cannot fire after a trailing dot, which is why [leakRegex] uses letter lookarounds.
        assertEquals("I went to $MASK_BLOCK for the day.", maskForbidden("I went to D.C. for the day.", listOf("D.C.")))
    }

    @Test
    fun `the longest phrase is covered first so no fragment is left readable`() {
        // The S101 shipping-path defect: the strip removed `Wales` and left "New South".
        val out = maskForbidden("I spent the week in New South Wales.", listOf("Wales", "New South Wales"))
        assertEquals("I spent the week in $MASK_BLOCK.", out)
        assertFalse(out.contains("New South"), "no readable fragment of the answer survives")
    }

    @Test
    fun `no phrase can match inside a block already placed`() {
        // [MASK_BLOCK] holds no letters, so a later shorter phrase cannot find one inside it.
        val out = maskForbidden("Hall is near Canberra.", listOf("Canberra", "Hall"))
        assertEquals("$MASK_BLOCK is near $MASK_BLOCK.", out)
    }

    @Test
    fun `whatever the scan FLAGS the mask COVERS`() {
        // The one-matching-rule invariant (S81/S101/S102), stated as a round trip: after masking with
        // exactly the phrases `detectLeak` reports, a second scan finds nothing left.
        val text = "I walked from Canberra to Hall, and an Australian told me about Australia."
        val phrases = forbiddenPhrases("Canberra/Hall", australia)
        val flagged = detectLeak(text, phrases, handedNames = emptyList())
        assertTrue(flagged.isNotEmpty(), "the fixture must actually leak, or this asserts nothing")
        val masked = maskForbidden(text, flagged)
        assertEquals(emptyList(), detectLeak(masked, phrases, handedNames = emptyList()))
    }

    @Test
    fun `text with nothing to hide is returned unchanged`() {
        val clean = "I ate a pastry by the water and watched the boats."
        assertEquals(clean, maskForbidden(clean, forbiddenPhrases("Canberra/Hall", australia)))
    }

    // ── THE REVEAL STAIRCASE ────────────────────────────────────────────────────────────────────

    @Test
    fun `nothing resolved hides every tier`() {
        val hidden = phrasesHiddenAt("Canberra/Hall", australia, resolved = null)
        assertEquals(forbiddenPhrases("Canberra/Hall", australia).toSet(), hidden.toSet())
    }

    @Test
    fun `resolving the COUNTRY reveals the country and its demonym and keeps the town hidden`() {
        // The user's rule (S121): naming the unit the player has already won gives away nothing.
        val hidden = phrasesHiddenAt("Canberra/Hall", australia, resolved = LeakSeverity.COUNTRY)
        assertTrue(hidden.contains("Canberra") && hidden.contains("Hall"), "the town stays covered")
        assertFalse(hidden.contains("Australia"), "the country is theirs now")
        assertFalse(hidden.contains("Australian"), "and so is its demonym")
        assertFalse(hidden.contains("English"), "and the language")
    }

    @Test
    fun `resolving the REGION leaves only the town hidden`() {
        val label = "Cheshire (Massachusetts)"
        val usa = PlaceContext("United States", "English", listOf("American"), null)
        val hidden = phrasesHiddenAt(label, usa, resolved = LeakSeverity.REGION)
        assertEquals(listOf("Cheshire"), hidden)
    }

    // ── S126: THE MASK USES THE CLUE'S RULE ABOUT A LANGUAGE ────────────────────────────────────
    //
    // Verbatim from the record. Ottawa, S126 ladder batch, the FIRST covered clue ever served:
    //     RAW    'The English and French languages are the only official languages in the country.'
    //     SHOWN  'The ███ and French languages are the only official languages in the country.'
    //     leaked []
    // The clue's own scan cleared *English* (shared by far more than MIN_SHARING_STATES states) and
    // the mask covered it anyway, because the mask was built on the OPENER's rail.

    /** Canada as the fetcher builds it: English wins P37 on share count, French is dropped as shared. */
    private val canada = PlaceContext(
        country = "Canada",
        language = "English",
        demonyms = listOf("Canadian", "Canadians"),
        nativeLabel = null,
        languageStates = 60,
    )

    @Test
    fun `a shared language is not covered on the clue surface`() {
        val hidden = phrasesHiddenAt("Ottawa", canada, resolved = null)
        assertFalse("English" in hidden, "a shared language narrows the country, it does not resolve it")
        assertTrue("Canada" in hidden, "the country itself is still the secret")
        assertTrue("Canadian" in hidden, "and a demonym still resolves it")
        assertTrue("Ottawa" in hidden, "and so does the answer's own name")
    }

    @Test
    fun `the Ottawa clue reaches the player whole`() {
        val served = "The English and French languages are the only official languages in the country."
        assertEquals(
            served,
            maskForbidden(served, phrasesHiddenAt("Ottawa", canada, resolved = null)),
            "the block bought nothing and cost a hole — and it covered the WEAKER of the two terms",
        )
    }

    @Test
    fun `a one-country language is still covered`() {
        // The other half of the rule, and the half that makes it safe: Hungarian IS Hungary.
        val hungary = PlaceContext(
            country = "Hungary",
            language = "Hungarian",
            demonyms = listOf("Hungarian"),
            nativeLabel = null,
            languageStates = 1,
        )
        assertTrue("Hungarian" in phrasesHiddenAt("Eger", hungary, resolved = null))
    }

    @Test
    fun `an unread share count keeps the language covered`() {
        // Every rail here degrades toward still-forbidding (S99). `languageStates` deserialises to
        // null when the count was never read, and a count we failed to take is not evidence of safety.
        val unread = PlaceContext("France", "French", listOf("French"), null)
        assertTrue("French" in phrasesHiddenAt("Lyon", unread, resolved = null))
    }

    @Test
    fun `a town sharing its name with the language stays covered`() {
        // The severity guard. Without it this rule could free the ANSWER, silently and totally.
        val ctx = PlaceContext(
            country = "United Kingdom",
            language = "English",
            demonyms = listOf("British"),
            nativeLabel = null,
            languageStates = 60,
        )
        assertTrue(
            "English" in phrasesHiddenAt("English", ctx, resolved = null),
            "the answer's own name outranks the language rule",
        )
    }

    @Test
    fun `resolving the TOWN hides nothing at all`() {
        assertEquals(emptyList(), phrasesHiddenAt("Canberra/Hall", australia, resolved = LeakSeverity.TOWN))
    }

    // ── S122: THE DIACRITIC FOLD, and the live case that forced it ──────────────────────────────

    @Test
    fun `the accented form of the answer is covered`() {
        // The S122 ladder batch served this at the TOWN rung with `leaked = []`: the rail could not
        // see `Montréal` for an anchor called `Montreal/Old Montreal`, so the mask covered nothing
        // and the answer printed on the player's screen.
        val text = "I saw a building with a sign that said \"Centre d'histoire de Montréal.\""
        assertEquals(
            "I saw a building with a sign that said \"Centre d'histoire de $MASK_BLOCK.\"",
            maskForbidden(text, listOf("Montreal")),
        )
        assertEquals(listOf("Montreal"), detectLeak(text, listOf("Montreal"), emptyList()), "and the scan agrees")
    }

    @Test
    fun `the fold works in BOTH directions`() {
        // S117's case, and its mirror: an unaccented phrase must find an accented name AND an
        // accented phrase must find an unaccented one. Only one direction was ever the bug, which is
        // exactly why the other one gets asserted (S102/S103 — validate both directions).
        assertEquals("I walked through $MASK_BLOCK.", maskForbidden("I walked through Rīga.", listOf("Riga")))
        assertEquals("I walked through $MASK_BLOCK.", maskForbidden("I walked through Riga.", listOf("Rīga")))
        assertEquals("I went to $MASK_BLOCK today.", maskForbidden("I went to Sao Paulo today.", listOf("São Paulo")))
    }

    @Test
    fun `folding for the match never moves an index`() {
        // The invariant the rewrite rests on: a match found in folded text addresses the same offsets
        // in the unfolded string. The two platforms implement `foldDiacritics` differently, so this
        // is asserted rather than trusted — on Kotlin/Native as well as the JVM.
        for (t in listOf(
            "Montréal", "Rīga", "São Paulo", "döner kebab", "Ølgod", "Æbeltoft", "Kraków",
            "plain ascii text", "กรุงเทพ", "北京市", "Visegrád and Ærøskøbing",
        )) {
            assertEquals(t.length, foldForMatch(t).length, "the fold moved an index in '$t'")
        }
    }

    @Test
    fun `a diacritic the mask is not hunting survives untouched`() {
        // The fold is for MATCHING only. Everything not covered comes back with its own characters —
        // `UpperRungTest` caught this when a first draft returned the folded string and ate `döner`.
        assertEquals(
            "I ate a döner in $MASK_BLOCK near the Kärntner Straße.",
            maskForbidden("I ate a döner in Salzburg near the Kärntner Straße.", listOf("Salzburg")),
        )
    }
    // ── S154 — A WORD OF THE ANSWER, WHERE THE PHRASE MASK CANNOT SEE IT ─────────────────────────
    //
    // Sentences verbatim from the masked records (S150–S153), i.e. what a player was shown with the
    // phrase mask alone. Each one carried a word of the answer in the clear.

    private fun words(label: String, text: String) =
        maskForbidden(text, listOf(label), answerWordsHiddenAt(label, anchorOwnNames(label)))

    @Test
    fun `a label with an apostrophe still has words to hide`() {
        // The S153 St. Mary's class from the other side: the LABEL has the apostrophe, the text does not.
        assertEquals("I walked the $MASK_BLOCK walls at dusk.", words("Xi'an", "I walked the Xian walls at dusk."))
        assertEquals("$MASK_BLOCK's rose gardens were in bloom.", words("Ta'if", "Taif's rose gardens were in bloom."))
    }

    @Test
    fun `a dotted capital in the label folds the way the text does`() {
        assertEquals("I ate at an $MASK_BLOCK café.", words("İzmir", "I ate at an Izmirli café."))
    }

    @Test
    fun `a word of the answer inside another name is covered`() {
        assertEquals(
            "I stopped at El $MASK_BLOCK Visitor Center, where the rangers handed me a map.",
            words("El Malpais National Monument", "I stopped at El Malpais Visitor Center, where the rangers handed me a map."),
        )
    }

    @Test
    fun `a compound on the answer is covered whole and not left as a stem`() {
        assertEquals(
            "From there, I moved toward the $MASK_BLOCK Lake Tourist Complex.",
            words("Pyeongtaek", "From there, I moved toward the Pyeongtaekho Lake Tourist Complex."),
        )
    }

    @Test
    fun `a spelling variant one letter off is covered`() {
        assertEquals(
            "The path led me back toward $MASK_BLOCK National Park through the jungle.",
            words("Iguaçu Falls", "The path led me back toward Iguazú National Park through the jungle."),
        )
    }

    @Test
    fun `an apostrophe the label lacks does not hide the answer`() {
        assertEquals(
            "the former St. $MASK_BLOCK Golf Club open to the public",
            words("St. Marys (Pennsylvania)", "the former St. Mary's Golf Club open to the public"),
        )
    }

    @Test
    fun `a possessive on an answer word rides along`() {
        assertEquals(
            "I walked to the $MASK_BLOCK's edge.",
            words("Altai Tavan Bogd National Park", "I walked to the Altai's edge."),
        )
    }

    @Test
    fun `the noun is not the name - lowercase and short-stem sentence starts survive`() {
        // Every one of these was a corpus hit before the capital and stem-length rules.
        val sf = "San Francisco/Twin Peaks-Lake Merced"
        assertEquals("I bought a sandwich at Miraloma Market.", words(sf, "I bought a sandwich at Miraloma Market."))
        assertEquals("Sand stuck to my boots.", words(sf, "Sand stuck to my boots."))
        assertEquals(
            "the current lifting me past the falls",
            words("Iguaçu Falls", "the current lifting me past the falls"),
        )
        assertEquals("Ended where I stood.", words("Washington, D.C./West End", "Ended where I stood."))
    }

    @Test
    fun `nothing is hidden once the name is not`() {
        assertTrue(answerWordsHiddenAt("Daintree Rainforest", emptyList()).isEmpty(), "a won game hides nothing")
        assertEquals(setOf("daintree", "rainforest"), answerWordsHiddenAt("Daintree Rainforest", listOf("Daintree Rainforest", "Australia")))
    }

    @Test
    fun `the match rule in both directions`() {
        assertTrue(answerWordMatches("danyanggang", "danyang"))
        assertTrue(answerWordMatches("baths", "bath"))
        assertTrue(answerWordMatches("neunkircher", "neunkirchen"))
        assertFalse(answerWordMatches("bathing", "bath"), "a four-letter stem takes only a bare s")
        assertFalse(answerWordMatches("bogs", "bogd"), "one-letter-off is for stems of six or more")
        assertFalse(answerWordMatches("marseille", "milan"))
    }
}
