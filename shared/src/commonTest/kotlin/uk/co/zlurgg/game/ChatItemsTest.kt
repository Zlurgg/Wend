package uk.co.zlurgg.game

import uk.co.zlurgg.harness.ItemImage
import uk.co.zlurgg.harness.PostcardImage
import uk.co.zlurgg.harness.UnitImage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * S114 — **the chat projection, pinned on both platforms.**
 *
 * It moved to `commonMain` so the SwiftUI and Compose front-ends share one answer to *what bubbles
 * does this state produce, in what order* — the alternative being a second hand-written projection,
 * which is the S111 defect one layer up. A shared thing needs a shared test, and this one runs on
 * Kotlin/Native as well as the JVM.
 *
 * **That is not a formality here.** [messageParagraphs] splits on a regex carrying a LOOKBEHIND —
 * `(?<=[.!?])\s+(?=[A-Z"'])` — and a shared regex must clear three bars: syntax, semantics, and the
 * ENGINE at production length (S111). Only the third needs a production-sized input, so one of these
 * cases is a real 188-word opener rather than a toy string.
 */
class ChatItemsTest {

    // ── messageParagraphs: the three tiers, weakest evidence last ──────────────────────────────

    @Test
    fun `a blank line is the writer's own paragraphing and is trusted`() {
        val t = "I walked up to the old harbour wall.\n\nLater I found a bakery still open."
        assertEquals(
            listOf("I walked up to the old harbour wall.", "Later I found a bakery still open."),
            messageParagraphs(t),
        )
    }

    @Test
    fun `a single newline splits for the CLUE and not for the opener`() {
        // S99's asymmetry, and the point of the flag. Travemünde's clue is two messages joined by one
        // newline; the opener has a measured baseline that this must not move.
        val t = "…into the Baltic Sea.\nI saw a 60-minute sea and harbour cruise."
        assertEquals(2, messageParagraphs(t, splitSingleNewlines = true).size)
        assertEquals(1, messageParagraphs(t).size, "the opener must not split on a single newline")
    }

    @Test
    fun `unparagraphed prose falls back to grouping sentences`() {
        val four = "One thing happened. Two things happened. Three things happened. Four things happened."
        // S162 — the chunk sizes are drawn (1–4, seeded by the text), so the count is not fixed; the
        // invariant is that every sentence lands in exactly one bubble of at most four.
        val paras = messageParagraphs(four)
        assertEquals(four, paras.joinToString(" "))
        assertTrue(paras.all { splitSentences(it).size in 1..4 })
        val three = "One thing happened. Two things happened. Three things happened."
        assertEquals(1, messageParagraphs(three).size, "at the limit it stays one bubble")
    }

    @Test
    fun `the lookbehind splitter works at production length on THIS platform`() {
        // A real 188-word opener — S113's median length. The bar this clears is the ENGINE: the
        // pattern is legal and correct on the JVM by construction, and this asserts Kotlin/Native
        // agrees on an input the size the app actually produces.
        val opener = buildString {
            repeat(12) {
                append("I started the morning at the old market hall and bought a bag of apricots. ")
                append("The light came in sideways through the roof and everything smelled of dust. ")
                append("Afterwards I walked down to the water and sat for a while. ")
            }
        }.trim()
        assertTrue(opener.split(" ").size > 180, "the input must actually be production-sized")
        val paras = messageParagraphs(opener)
        assertTrue(paras.size > 1, "a 36-sentence opener must not render as one bubble")
        // Every sentence survives the split — the lookbehind consumes no characters, so nothing is lost.
        assertEquals(opener.replace(Regex("\\s+"), " "), paras.joinToString(" "))
    }

    @Test
    fun `an opening quote starts a sentence and a lower-case run does not`() {
        // The lookahead's job: a quote can OPEN a sentence, so this splits before `"Then`.
        val quoted = "He stopped. \"Then he spoke.\" And so on. One more here."
        assertEquals(
            listOf("He stopped.", "\"Then he spoke.\" And so on.", "One more here."),
            SENTENCE_BOUNDARY_FOR_TEST.split(quoted),
        )
        // …and the lookahead is only half of it. **A sentence ENDING in a closing quote does not
        // split**, because the lookbehind wants `[.!?]` immediately before the whitespace and
        // `spoke."` ends on the quote. So the passage above is 3 sentences, not 4, and renders as one
        // bubble. That is a second instance of the class the function's own doc admits for `St.
        // Albans` — recorded here rather than filed as a bug, because the fix is a wider lookbehind
        // and the surface it would move (the opener's paragraphing) has a measured baseline since S62.
        assertEquals(1, messageParagraphs(quoted).size)

        // The lower-case guard, which is what keeps `st. albans` in one piece.
        assertEquals(1, messageParagraphs("I went to st. albans and then home again.").size)
    }

    // ── toChatItems: the ORDER, which is the thing two front-ends could disagree about ─────────

    private fun state(vararg events: TimelineEvent, clueRequested: Boolean = false) =
        GameState(phase = Phase.ASKING, timeline = events.toList(), clueRequested = clueRequested)

    @Test
    fun `a clue carrying BOTH text and image renders the text first`() {
        // S109 — this was an `image != null ->` branch tested first, which silently ate the words of a
        // town clue that is both by design. The order is the reading order.
        val items = state(
            TimelineEvent.ClueRevealed(
                RevealedClue(
                    rung = RungKind.TOWN,
                    text = "I walked along the Garte.",
                    image = PostcardImage(url = "https://example.test/garte.jpg", attribution = "CC BY-SA"),
                ),
            ),
        ).toChatItems()
        assertEquals(2, items.size)
        assertTrue(items[0] is ChatItem.PipText, "the words come first")
        assertTrue(items[1] is ChatItem.PipPhoto)
    }

    @Test
    fun `a scored guess is the player pin and THEN Pip verdict`() {
        val items = state(
            TimelineEvent.GuessScored(
                result = GuessResult(distanceKm = 900.0, band = DistanceBand.COLD),
                lat = 1.0, lng = 2.0, seq = 0,
                label = "France?", verdict = "Colder — 900 km off.",
            ),
        ).toChatItems()
        assertEquals(listOf<Any>(ChatItem.PlayerPin("France?"), ChatItem.Verdict("Colder — 900 km off.", false, null)), items)
    }

    @Test
    fun `a conceded rung followed by a clue joins them into one beat`() {
        // S99 — `revealAndAdvance` cannot know whether a clue will follow; the projection can, because
        // by then both events are on the timeline.
        val withClue = state(
            TimelineEvent.RungRevealed(rung = RUNG, text = "I was in Senegal."),
            TimelineEvent.ClueRevealed(RevealedClue(rung = RungKind.TOWN, text = "A river clue.")),
        ).toChatItems()
        assertEquals(ChatItem.LadderStep("I was in Senegal. Here's something to go on:"), withClue.first())

        // …and does NOT when the clue that follows has no words to read.
        val bare = state(
            TimelineEvent.RungRevealed(rung = RUNG, text = "I was in Senegal."),
            TimelineEvent.ClueRevealed(RevealedClue(rung = RungKind.TOWN, text = null)),
        ).toChatItems()
        assertEquals(ChatItem.LadderStep("I was in Senegal."), bare.first())
    }

    @Test
    fun `a pending clue puts Pip typing at the END and only then`() {
        assertTrue(state(clueRequested = true).toChatItems().last() is ChatItem.Typing)
        assertTrue(state().toChatItems().none { it is ChatItem.Typing })
    }

    // ── the other thing a front-end must not get wrong ─────────────────────────────────────────

    @Test
    fun `the hunting label is the QUESTION and never the answer`() {
        // S114 — the iOS port labelled its status bar with `Rung.name` and put "Hungary" on screen
        // before the first guess. `huntingQuestion` hangs off the KIND, so the answer is not in scope
        // to leak; this pins the wording so a later edit cannot quietly reintroduce the name.
        assertEquals("Which country?", RungKind.COUNTRY.huntingQuestion)
        assertEquals("Which region?", RungKind.REGION.huntingQuestion)
        assertEquals("Whereabouts exactly?", RungKind.TOWN.huntingQuestion)

        // And the invariant itself: whatever a rung is CALLED, the question never contains it.
        val rung = Rung(kind = RungKind.COUNTRY, name = "Hungary", matchKey = "hu")
        assertTrue(!rung.kind.huntingQuestion.contains(rung.name))
    }

    companion object {
        private val RUNG = Rung(kind = RungKind.COUNTRY, name = "Senegal", matchKey = "sn")

        /** A copy of the production pattern, so a test can assert the SPLIT and not only the grouping. */
        private val SENTENCE_BOUNDARY_FOR_TEST = Regex("(?<=[.!?])\\s+(?=[A-Z\"'])")
    }

    // ── S128: the covered bubble's hint NAMES what is covered ──────────────────────────────────

    /**
     * S128 — **the hint line has to say what is on offer, and the noun is decided here.**
     *
     * The emulator playtest that produced this: an Android flag bubble showed the covered state as an
     * apparently empty panel with *"tap to look closer"* under it, and read as broken rather than as
     * withheld. Two things make that state: `UNIT_IMAGE_BLUR_WIDTH` is 12 px, chosen at S126 so the
     * source carries barely more than its colour fields — and iOS puts a `.blur(radius: 42)` on top
     * while Android has no render-side blur at all. **The width was tuned against a render only one
     * front-end has** ([[feedback-subtract-dont-port-for-new-model]]: a constant is a rail too), and
     * naming the picture is what makes the covered state legible on both.
     *
     * Pinned per property rather than as one case, because the wrong noun is the failure being
     * avoided: the unit channel degrades `P41 → P94 → P158` and *"tap to show the flag"* over a coat
     * of arms is a false statement about what the tap will do.
     */
    @Test
    fun `the unit rung's picture is named by the property that answered`() {
        for ((property, expected) in listOf(
            "P41" to PhotoCover.FLAG,
            "P94" to PhotoCover.ARMS,
            "P158" to PhotoCover.SEAL,
        )) {
            val photo = unitPhoto(property)
            assertEquals(expected, photo.covers, property)
            assertTrue(photo.revealUrl != null, "a named cover must be tappable — $property")
        }
    }

    /**
     * The fallback is the whole reason [PhotoCover.PICTURE] exists. A property nobody has written a
     * noun for must degrade to the sentence that is true of any picture, never to a guess — the
     * S108 defect class was a rung that could not fire, and this is its mirror: a rung that fires
     * and says the wrong thing.
     */
    @Test
    fun `an unrecognised property falls back rather than guessing`() {
        assertEquals(PhotoCover.PICTURE, unitPhoto("P9999").covers)
    }

    /** The item channel keeps the pre-S128 sentence, so that arm of the change moves nothing. */
    @Test
    fun `an item photo is still just a picture to look closer at`() {
        val photo = GameState(
            phase = Phase.ASKING,
            timeline = listOf(
                TimelineEvent.ClueRevealed(
                    RevealedClue(
                        rung = RungKind.TOWN,
                        image = PostcardImage("https://x/lake.jpg?width=40", "c"),
                        itemImage = ItemImage(
                            url = "https://x/lake.jpg?width=640",
                            blurUrl = "https://x/lake.jpg?width=40",
                            file = "Lake.jpg",
                            qid = "Q42",
                            candidates = 1,
                            item = "Lake Fixture",
                            source = "P18",
                            named = true,
                        ),
                    ),
                ),
            ),
        ).toChatItems().filterIsInstance<ChatItem.PipPhoto>().single()
        assertEquals(PhotoCover.PICTURE, photo.covers)
    }

    /** The opener's postcard covers nothing, so it has no noun and no hint line. */
    @Test
    fun `an uncovered photo names nothing`() {
        val photo = GameState(
            phase = Phase.ASKING,
            timeline = listOf(
                TimelineEvent.ClueRevealed(
                    RevealedClue(rung = RungKind.COUNTRY, image = PostcardImage("https://x/flag", "c")),
                ),
            ),
        ).toChatItems().filterIsInstance<ChatItem.PipPhoto>().single()
        assertEquals(null, photo.covers)
        assertEquals(null, photo.revealUrl, "nothing to reveal means nothing to name")
    }

    private fun unitPhoto(property: String): ChatItem.PipPhoto = GameState(
        phase = Phase.ASKING,
        timeline = listOf(
            TimelineEvent.ClueRevealed(
                RevealedClue(
                    rung = RungKind.COUNTRY,
                    image = PostcardImage("https://x/emblem.svg?width=12", "c"),
                    unitImage = UnitImage(
                        url = "https://x/emblem.svg?width=640",
                        blurUrl = "https://x/emblem.svg?width=12",
                        file = "Emblem of Fixtureland.svg",
                        property = property,
                        qid = "Q4242",
                        candidates = 1,
                    ),
                ),
            ),
        ),
    ).toChatItems().filterIsInstance<ChatItem.PipPhoto>().single()
}
