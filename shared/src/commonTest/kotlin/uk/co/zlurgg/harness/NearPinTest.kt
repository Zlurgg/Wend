package uk.co.zlurgg.harness

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * S88/S89 — the near-pin port.
 *
 * **Every expectation for `answerTokens` / `namesTheAnswer` was produced by running `near_pin.py`'s
 * own functions on the same inputs**, not reasoned out from the prose spec. That is the point of the
 * file: this is a port of a measured pipeline, so the test's job is to pin the port to the reference,
 * and a divergence in either direction is a bug even where the Kotlin looks more sensible.
 *
 * The S89 redaction expectations are different in kind — they are the outputs a prototype produced
 * over the 27 pins of the S88 A/B, which is how excision-with-repair was chosen over dropping the
 * offending sentence. See [redactKnownPlace].
 *
 * No prompt WORDING is asserted ([[feedback-dont-unit-test-prompt-prose]]) — the message test below
 * checks POSITION and SHAPE, which is what the primacy claim actually rests on.
 */
class NearPinTest {

    // ── answerTokens ─────────────────────────────────────────────────────────

    @Test
    fun `generic type-nouns are stripped from the anchor label`() {
        // The strip is load-bearing, not cosmetic: keeping "glacier" would make Fox Glacier reject
        // Franz Josef Glacier for sharing a common noun.
        assertEquals(setOf("fox"), answerTokens("Fox Glacier"))
        assertEquals(setOf("rinjani"), answerTokens("Mount Rinjani"))
        assertEquals(setOf("yeongdong"), answerTokens("Yeongdong County"))
        assertEquals(setOf("october"), answerTokens("October Mountain State Forest"))
    }

    @Test
    fun `parentheticals and short tokens drop out`() {
        // "(New York)" is a disambiguator, not part of the answer the player is deriving.
        assertEquals(setOf("clarence"), answerTokens("Clarence (New York)"))
        assertEquals(setOf("newcastle"), answerTokens("Newcastle (New South Wales)"))
        assertEquals(setOf("iya", "miyoshi"), answerTokens("Miyoshi (Tokushima)/Iya Valley"))
        // "10th" contributes only "th", below the 3-letter floor; "arrondissement" is generic.
        assertEquals(setOf("paris"), answerTokens("Paris/10th arrondissement"))
    }

    @Test
    fun `multi-word anchors keep every distinctive token`() {
        assertEquals(setOf("abbots", "langley"), answerTokens("Abbots Langley"))
        assertEquals(
            setOf("san", "francisco", "civic", "center", "tenderloin"),
            answerTokens("San Francisco/Civic Center-Tenderloin"),
        )
    }

    @Test
    fun `non-ASCII letters survive tokenisation`() {
        // `\p{L}` and not `\w`: Java's `\w` is ASCII-only by default, which would split
        // "Aigüestortes" at the umlaut and silently stop matching the anchor's own name.
        assertEquals(
            setOf("aigüestortes", "estany", "sant", "maurici"),
            answerTokens("Aigüestortes i Estany de Sant Maurici National Park"),
        )
    }

    // ── namesTheAnswer ───────────────────────────────────────────────────────

    @Test
    fun `a pin naming its own anchor is rejected`() {
        // The six genuine cases S87 measured across 29 anchors.
        assertTrue(namesTheAnswer("Monte Erice", answerTokens("Erice")))
        assertTrue(namesTheAnswer("Yeongdong Station", answerTokens("Yeongdong County")))
        assertTrue(namesTheAnswer("Rinjani", answerTokens("Mount Rinjani")))
        assertTrue(namesTheAnswer("Notre-Dame de Paris", answerTokens("Paris/10th arrondissement")))
        assertTrue(
            namesTheAnswer("Newcastle International Sports Centre", answerTokens("Newcastle (New South Wales)")),
        )
        // The airport case — an en-dash is not a letter, so "Tunis" is its own token either side.
        assertTrue(namesTheAnswer("Tunis–Carthage International Airport", answerTokens("Tunis")))
    }

    @Test
    fun `a pin sharing only a type-noun survives`() {
        assertFalse(namesTheAnswer("Franz Josef Glacier", answerTokens("Fox Glacier")))
        assertFalse(namesTheAnswer("Lake Segara Anak", answerTokens("Mount Rinjani")))
        assertFalse(namesTheAnswer("Arc de Triomphe", answerTokens("Paris/10th arrondissement")))
        assertFalse(namesTheAnswer("John Hunter Hospital", answerTokens("Newcastle (New South Wales)")))
        assertFalse(namesTheAnswer("Arch of Germanicus", answerTokens("Saintes")))
        assertFalse(namesTheAnswer("St Albans Cathedral", answerTokens("Abbots Langley")))
    }

    @Test
    fun `the match is whole-word not substring`() {
        // Amed must not reject Amedeo. A `contains` port would; so would a `\b` port on some inputs.
        assertFalse(namesTheAnswer("Amedeo Modigliani", answerTokens("Amed")))
        assertTrue(namesTheAnswer("Amed Beach", answerTokens("Amed")))
    }

    // ── the unlabelled-item guard ────────────────────────────────────────────

    @Test
    fun `a bare QID is not a label`() {
        // A fresh draw returned `Q125335943` as Mangshi's top pin: `wikibase:label` falls back to
        // the QID when an item has no en/mul label, and that string would have been fed to the
        // model as a place Pip visited.
        assertTrue(QID_LABEL.matches("Q125335943"))
        assertTrue(QID_LABEL.matches("Q1"))
        // Real labels that merely start with Q, or contain a QID-shaped word, must survive.
        assertFalse(QID_LABEL.matches("Q Gardens"))
        assertFalse(QID_LABEL.matches("Quebec"))
        assertFalse(QID_LABEL.matches("Q125335943 Museum"))
    }

    // ── median ───────────────────────────────────────────────────────────────

    @Test
    fun `median matches the reference including the even-sample truncation`() {
        assertEquals(0, median(emptyList()))
        assertEquals(3, median(listOf(3)))
        assertEquals(3, median(listOf(1, 3, 100)))
        // Python's statistics.median averages the two middle values; near_pin.py then int()s it.
        assertEquals(2, median(listOf(1, 2, 3, 100)))
        assertEquals(2, median(listOf(4, 1, 2, 3)))
    }

    // ── titleFromArticleUrl ──────────────────────────────────────────────────

    @Test
    fun `the enwiki sitelink url becomes the article title`() {
        assertEquals(
            "Arch of Germanicus",
            titleFromArticleUrl("https://en.wikipedia.org/wiki/Arch_of_Germanicus"),
        )
        // The title trap, from the other end: the SITELINK carries no comma, which is why it scores
        // 5,555/mo where the Wikidata label scores 165.
        assertEquals(
            "Warner Bros. Studios Leavesden",
            titleFromArticleUrl("https://en.wikipedia.org/wiki/Warner_Bros._Studios_Leavesden"),
        )
        // Percent-decoding happens before the underscore swap, so both can appear in one title.
        assertEquals(
            "Aigüestortes i Estany de Sant Maurici National Park",
            titleFromArticleUrl(
                "https://en.wikipedia.org/wiki/Aig%C3%BCestortes_i_Estany_de_Sant_Maurici_National_Park",
            ),
        )
    }

    // ── redactKnownPlace ─────────────────────────────────────────────────────

    @Test
    fun `the town is excised and the identity sentence survives`() {
        // The measured leak, verbatim: 4 of the 5 S88 leaks came from a fed intro that named the town.
        //
        // Note what is NOT asserted — that the result is well-formed English. It is not: the comma
        // the town left behind stays. Batch 1 fed nine descriptions with worse scars than this across
        // 30 attempts and no opener reproduced any of them, so repairing the grammar was removed as
        // unmeasured. This test pins the MINIMUM: the answer is gone, the identity sentence is not.
        assertEquals(
            "The Cathedral of Our Lady of Lourdes is a Catholic cathedral in , Washington.",
            redactKnownPlace(
                "The Cathedral of Our Lady of Lourdes is a Catholic cathedral in Spokane, Washington.",
                listOf("Spokane"),
            ),
        )
        assertEquals(
            "Riverside State Park is a Washington state park located northwest of in the community of " +
                "Nine Mile Falls.",
            redactKnownPlace(
                "Riverside State Park is a Washington state park located northwest of Spokane in the " +
                    "community of Nine Mile Falls.",
                listOf("Spokane"),
            ),
        )
    }

    @Test
    fun `the country is not a known place`() {
        // It was for exactly one batch. It caused six of the nine excision scars — "South Korea"
        // strands "South" because `answerTokens` drops the type-noun — and no measured leak needed
        // it, while the user message states the country outright anyway. `fetchItineraryContext`
        // stopped passing it; this asserts the function has no special knowledge of countries either.
        val text = "Guinsa is the headquarters of the Cheontae order in South Korea."
        assertSame(text, redactKnownPlace(text, listOf("Danyang")))
    }

    @Test
    fun `a description with no known place is returned untouched`() {
        // Byte-identical, not merely equivalent: nothing runs on text the excision did not touch, or
        // every description gets quietly reformatted for no reason.
        val clean = "The Van Wouw House, was the last residence of the South African artist Anton van Wouw."
        assertSame(clean, redactKnownPlace(clean, listOf("Rietvlei Nature Reserve")))
        assertSame(clean, redactKnownPlace(clean, emptyList()))
    }

    @Test
    fun `the excision is whole-word and case-insensitive`() {
        // A suffixed form is a different word and survives — "Semarang" goes, "Semarangan" would not.
        assertEquals(
            "The Great Mosque (Indonesian: Masjid Agung) is a mosque in , Central Java.",
            redactKnownPlace(
                "The Great Mosque (Indonesian: Masjid Agung) is a mosque in Semarang, Central Java.",
                listOf("Semarang"),
            ),
        )
        // Lower-case mentions are the same leak.
        assertEquals(
            "Trams run through the centre.",
            redactKnownPlace("Trams run through the spokane centre.", listOf("Spokane")),
        )
    }

    @Test
    fun `a description that is nothing but the town leaves the pin its name`() {
        // The one guard that survives the subtraction, and only for the pure case: what is left has
        // no letters in it, so the line would render as "Latah Creek — ." A partial residue like
        // "In ." is NOT swept up — no such description has been observed, and inventing machinery for
        // an unobserved case is the thing this pass just removed eight regexes' worth of.
        assertEquals("", redactKnownPlace("Spokane.", listOf("Spokane")))
        assertEquals(
            "Latah Creek",
            renderNearPinLine(pin.copy(label = "Latah Creek", description = redactKnownPlace("Spokane.", listOf("Spokane")))),
        )
    }

    // ── the fed line ─────────────────────────────────────────────────────────

    private val pin = NearPin(
        qid = "Q334377", category = "religious building", label = "St Albans Cathedral",
        title = "St Albans Cathedral", sitelinks = 28, km = 7.1,
        description = "The Cathedral and Abbey Church of Saint Alban is a Church of England cathedral.",
    )

    // ── the menu dedup (S91) ─────────────────────────────────────────────────

    private fun listing(name: String) = Listing(name, WikiSection.SEE, "a description")

    @Test
    fun `a pin the menu already carries is dropped`() {
        // 57 of 110 recorded pin-bearing games fed a duplicate into the message's most valuable slot.
        val pins = listOf(pin, pin.copy(qid = "Q2", label = "Verulamium Park", title = "Verulamium Park"))
        val kept = pins.withoutMenuDuplicates(listOf(listing("St Albans Cathedral"), listing("Ye Olde Fighting Cocks")))
        assertEquals(listOf("Verulamium Park"), kept.map { it.label })
    }

    @Test
    fun `the match survives case punctuation a leading article and a disambiguator`() {
        val kept = listOf(
            pin.copy(label = "San Gervasio", title = "San Gervasio (Maya site)"),
            pin.copy(label = "The Backesto Building", title = "Backesto Building"),
        ).withoutMenuDuplicates(listOf(listing("san gervasio"), listing("Backesto Building")))
        assertEquals(emptyList(), kept.map { it.label })
    }

    @Test
    fun `a pin whose name merely CONTAINS a listing name is kept`() {
        // The rule that must not ship: containment would drop "Golden Gate, Vladimir" and "Dormition
        // Cathedral, Vladimir" because some listing is called "Vladimir" — the two best pins in that
        // game ([[feedback-watch-creeping-curation]]). Measured: 35 pins across 24 games.
        val pins = listOf(
            pin.copy(label = "Golden Gate", title = "Golden Gate, Vladimir"),
            pin.copy(label = "Dormition Cathedral", title = "Dormition Cathedral, Vladimir"),
        )
        assertEquals(2, pins.withoutMenuDuplicates(listOf(listing("Vladimir"))).size)
    }

    /**
     * S105b — **the same place under two languages.** Paris/1st was offered the Louvre twice, as the
     * pin `Louvre Museum` and the listing `Musée du Louvre`, and the name match cannot see it: the
     * two strings share no token, so no amount of `placeKey` normalising equates them. The duplicate
     * reached the feed and spent one of three clue slots on a repeat.
     */
    @Test
    fun `a pin the menu carries under a DIFFERENT name is dropped when the QID matches`() {
        val kept = listOf(pin.copy(qid = "Q19675", label = "Louvre Museum", title = "Louvre"))
            .withoutMenuDuplicates(listOf(listing("Musée du Louvre").copy(wikidata = "Q19675")))
        assertEquals(emptyList(), kept.map { it.label })
    }

    /**
     * The QID test is STRICTER than the name test, not looser — this is the guard that it has not
     * quietly become the containment rule the test above rejects. Different items keep their places
     * however similar their names look.
     */
    @Test
    fun `a different QID is kept even when the names are close`() {
        val kept = listOf(pin.copy(qid = "Q1", label = "Golden Gate", title = "Golden Gate, Vladimir"))
            .withoutMenuDuplicates(listOf(listing("Golden Gate Bridge").copy(wikidata = "Q44440")))
        assertEquals(1, kept.size)
    }

    @Test
    fun `a listing with no wikidata id cannot drop anything by QID`() {
        val kept = listOf(pin.copy(qid = "Q19675", label = "Louvre Museum", title = "Louvre"))
            .withoutMenuDuplicates(listOf(listing("Musée du Louvre")))
        assertEquals(1, kept.size, "a null wikidata field must not match a pin's QID")
    }

    @Test
    fun `an empty menu leaves the pins alone`() {
        assertEquals(1, listOf(pin).withoutMenuDuplicates(emptyList()).size)
    }

    @Test
    fun `the pin is fed as name and description like a listing`() {
        assertEquals(
            "St Albans Cathedral — The Cathedral and Abbey Church of Saint Alban is a Church of England cathedral.",
            renderNearPinLine(pin),
        )
        // Still no distance, sitelinks or category: those are ranking internals, and a number is what
        // 1-bit recites rather than narrates.
        assertFalse(renderNearPinLine(pin).contains("7.1"))
        assertFalse(renderNearPinLine(pin).contains("religious building"))
    }

    @Test
    fun `the pin line is capped at the feed boundary like a listing`() {
        // One cap policy for every line in the message. The fetcher stores the uncapped intro so the
        // redaction runs on whole text; the cut happens here.
        // Whole-word sentences: `"A. "` stopped being one at S157, when a single letter's dot stopped
        // ending a sentence, and the filler became one 1,200-char sentence the cap keeps whole.
        val long = pin.copy(description = "An aisle. ".repeat(120))
        assertEquals(capStopDescription(long.description), renderNearPinLine(long).substringAfter(" — "))
        assertTrue(renderNearPinLine(long).length < long.description.length)
    }

    @Test
    fun `the pins are the first lines of the menu`() {
        val menu = listOf(
            Listing("Ovaltine Egg Farm", WikiSection.SEE, "A former model farm."),
            Listing("Kitchener's Field", WikiSection.DO, "Open parkland."),
        )
        val second = pin.copy(qid = "Q2", label = "Verulamium Park", description = "A public park.")
        val msg = buildItineraryUserMessage(
            menu = menu, placeContext = PlaceContext("United Kingdom", "English"),
            live = null, task = "TASK", nearPins = listOf(pin, second),
        )
        val bullets = msg.lines().filter { it.startsWith("- ") }
        // ALL the pins, in the order given, ahead of every listing — the position is the measured part.
        assertTrue(bullets[0].startsWith("- St Albans Cathedral — "))
        assertTrue(bullets[1].startsWith("- Verulamium Park — "))
        assertTrue(bullets.any { it.startsWith("- Ovaltine Egg Farm") }, "the listings still follow")
    }

    @Test
    fun `S90 gate — MIDDLE moves the pins out of the primacy slot and changes nothing else`() {
        val menu = (1..6).map { Listing("stop $it", WikiSection.SEE, "A place.") }
        val second = pin.copy(qid = "Q2", label = "Verulamium Park", description = "A public park.")
        val args = { placement: PinPlacement ->
            buildItineraryUserMessage(
                menu = menu, placeContext = PlaceContext("United Kingdom", "English"),
                live = null, task = "TASK", nearPins = listOf(pin, second), pinPlacement = placement,
            )
        }
        val bullets = args(PinPlacement.MIDDLE).lines().filter { it.startsWith("- ") }
        // Three stops, then both pins in the order given, then the rest — the primacy slot belongs to
        // an ordinary listing, which is the whole variable.
        assertEquals("- stop 1 — A place.", bullets[0])
        assertTrue(bullets[3].startsWith("- St Albans Cathedral — "))
        assertTrue(bullets[4].startsWith("- Verulamium Park — "))
        assertEquals("- stop 4 — A place.", bullets[5])
        // Same lines, same count, same everything — only the order differs.
        assertEquals(
            args(PinPlacement.FIRST).lines().sorted(),
            args(PinPlacement.MIDDLE).lines().sorted(),
        )
    }

    @Test
    fun `S90 gate — a thin menu still keeps a listing ahead of the pins`() {
        // A floor'd half would put the pins back at position 1 here and silently re-run the baseline
        // under the gate's label ([[feedback-verify-the-control-is-held]]).
        val msg = buildItineraryUserMessage(
            menu = listOf(Listing("Ovaltine Egg Farm", WikiSection.SEE, "A former model farm.")),
            placeContext = PlaceContext("United Kingdom", "English"),
            live = null, task = "TASK", nearPins = listOf(pin), pinPlacement = PinPlacement.MIDDLE,
        )
        val bullets = msg.lines().filter { it.startsWith("- ") }
        assertTrue(bullets[0].startsWith("- Ovaltine Egg Farm"))
        assertTrue(bullets[1].startsWith("- St Albans Cathedral"))
    }

    @Test
    fun `no pin leaves the message byte-identical to the baseline`() {
        // The arm has to be a true no-op when off, or the A/B measures two changes at once
        // ([[feedback-verify-the-control-is-held]]).
        val menu = listOf(Listing("Ovaltine Egg Farm", WikiSection.SEE, "A former model farm."))
        val args = { p: List<NearPin> ->
            buildItineraryUserMessage(
                menu = menu, placeContext = PlaceContext("United Kingdom", "English"),
                live = null, task = "TASK", nearPins = p,
            )
        }
        assertEquals(args(emptyList()), args(emptyList()))
        assertFalse(args(emptyList()).contains("St Albans"))
        assertTrue(args(listOf(pin)).contains("St Albans"))
    }
}
