package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import uk.co.zlurgg.harness.ItemImage
import uk.co.zlurgg.harness.PostcardImage

/**
 * S99 — the chat projection, which had no tests at all.
 *
 * Two changes under test, both **render-time only**: the clue is paragraphed like the opener (it had
 * been one bubble however long it ran), and a conceded rung that is about to be followed by a clue
 * says so instead of leaving two unrelated beats.
 *
 * The paragraph cases are the real S98 shapes, not invented ones — Travemünde's clue is the reason
 * single-newline splitting exists, and the old `\n\s*\n` test could not see it.
 */
class ChatProjectionTest {

    private fun rung(name: String) = Rung(kind = RungKind.COUNTRY, name = name, matchKey = "sn")

    private fun clueEvent(text: String?) =
        TimelineEvent.ClueRevealed(RevealedClue(rung = RungKind.TOWN, text = text))

    // ── messageParagraphs ───────────────────────────────────────────────────────────────────────

    @Test
    fun `a blank line is the writer's own paragraph break`() {
        assertEquals(
            listOf("First stop.", "Second stop."),
            messageParagraphs("First stop.\n\nSecond stop."),
        )
    }

    @Test
    fun `a SINGLE newline splits too — the S98 Travemunde clue is two messages`() {
        // The clue the read caught: two messages joined by one `\n`, drawn as one bubble because
        // PARAGRAPH_BREAK is `\n\s*\n` and could not match it.
        val clue = "The Trave river flows from its source near Gießelrade before joining the " +
            "Elbe–Lübeck Canal in Lübeck, where it flows into the Baltic Sea.\n" +
            "I saw a 60-minute sea and harbour cruise along the Trave."
        val paras = messageParagraphs(clue, splitSingleNewlines = true)
        assertEquals(2, paras.size, "a single newline is still the writer's break")
        assertTrue(paras[0].endsWith("Baltic Sea."))
        assertTrue(paras[1].startsWith("I saw a 60-minute"))
    }

    @Test
    fun `the opener does NOT split on a single newline — it has a measured baseline`() {
        // The tier is on for the clue and off for the opener. Turning it on for both would move the
        // POSTCARD, which `toChatItems` slots after paragraph 0: a stray newline making paragraph 0 a
        // one-line fragment climbs the photo up the thread, on a surface fixed since S62 and measured
        // at S98. Three sentences, one newline ⇒ still one bubble.
        val opener = "I walked out early.\nThe harbour was quiet. I had coffee."
        assertEquals(1, messageParagraphs(opener).size)
        assertEquals(2, messageParagraphs(opener, splitSingleNewlines = true).size)
    }

    @Test
    fun `a blank line wins over a single newline when both are present`() {
        val paras = messageParagraphs("One.\nStill one.\n\nTwo.")
        assertEquals(listOf("One.\nStill one.", "Two."), paras)
    }

    @Test
    fun `an unparagraphed run is grouped by sentence, and a short one is left alone`() {
        // Three sentences or fewer stay a single bubble — the median clue is ~67 words and should not
        // be diced.
        assertEquals(1, messageParagraphs("One. Two. Three.").size)
        // S162 — four or more are chunked 1–4 by a draw seeded on the text, so only the words are fixed.
        assertEquals("One. Two. Three. Four.", messageParagraphs("One. Two. Three. Four.").joinToString(" "))
    }

    @Test
    fun `blank paragraphs are dropped rather than rendered as empty bubbles`() {
        assertEquals(listOf("A.", "B."), messageParagraphs("  A.\n\n   \n\nB.  "))
    }

    // ── the reveal + clue join ──────────────────────────────────────────────────────────────────

    @Test
    fun `a conceded rung followed by a clue leads into it`() {
        val state = GameState(
            phase = Phase.ASKING,
            timeline = listOf(
                TimelineEvent.RungRevealed(rung("Senegal"), "I was in Senegal."),
                clueEvent("The river runs a long way."),
            ),
        )
        val step = state.toChatItems().filterIsInstance<ChatItem.LadderStep>().single()
        assertTrue(
            step.text.endsWith("Here's something to go on:"),
            "the concession and the clue are one beat, not two — got: ${step.text}",
        )
    }

    @Test
    fun `a conceded rung with NO clue behind it is left exactly as written`() {
        // The upper rungs degrade to arrow-only, and a lead-in promising a clue that never arrives is
        // worse than no lead-in at all.
        val state = GameState(
            phase = Phase.ASKING,
            timeline = listOf(TimelineEvent.RungRevealed(rung("Senegal"), "I was in Senegal.")),
        )
        val step = state.toChatItems().filterIsInstance<ChatItem.LadderStep>().single()
        assertEquals("I was in Senegal.", step.text)
    }

    @Test
    fun `an empty clue draw does not earn a lead-in`() {
        // S97 — a clue whose attempts all leaked is refused outright and serves nothing. The event can
        // still be on the timeline with no text.
        val state = GameState(
            phase = Phase.ASKING,
            timeline = listOf(
                TimelineEvent.RungRevealed(rung("Senegal"), "I was in Senegal."),
                clueEvent(null),
            ),
        )
        val step = state.toChatItems().filterIsInstance<ChatItem.LadderStep>().single()
        assertEquals("I was in Senegal.", step.text)
    }

    @Test
    fun `a refused pin never gets the lead-in`() {
        // PinRefused shares the LadderStep bubble but is a statement about the board, not a concession.
        val state = GameState(
            phase = Phase.ASKING,
            timeline = listOf(
                TimelineEvent.PinRefused(rung("Senegal"), "That's Mali — I didn't leave Senegal."),
                clueEvent("The river runs a long way."),
            ),
        )
        val step = state.toChatItems().filterIsInstance<ChatItem.LadderStep>().single()
        assertEquals("That's Mali — I didn't leave Senegal.", step.text)
    }

    /**
     * S106 — the re-fit key the map reads. Derived from the timeline rather than held separately, so
     * this asserts the derivation and not a copy of it: it must count refusals and ONLY refusals,
     * because the camera is put back on every change and a key that also moved on a scored guess
     * would yank the board mid-game.
     */
    @Test
    fun `pinRefusals counts refusals and nothing else`() {
        val state = GameState(
            phase = Phase.ASKING,
            timeline = listOf(
                TimelineEvent.PinRefused(rung("Iowa"), "That's Tennessee — I didn't leave Iowa."),
                clueEvent("A loose meat burger, of all things."),
                TimelineEvent.PinRefused(rung("Iowa"), "That's Michigan — I didn't leave Iowa."),
            ),
        )
        assertEquals(2, state.pinRefusals)
        assertEquals(0, GameState(phase = Phase.ASKING, timeline = listOf(clueEvent("x"))).pinRefusals)
    }

    @Test
    fun `a multi-paragraph clue becomes multiple bubbles`() {
        val state = GameState(phase = Phase.ASKING, timeline = listOf(clueEvent("One thing.\nAnother thing.")))
        assertEquals(2, state.toChatItems().filterIsInstance<ChatItem.PipText>().size)
    }

    // ── S109 — the town image rides WITH the text ───────────────────────────────────────────────

    private val LAKE = ItemImage(
        url = "https://commons.wikimedia.org/wiki/Special:FilePath/Lake.jpg?width=640",
        blurUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Lake.jpg?width=40",
        file = "Lake.jpg",
        qid = "Q42",
        candidates = 1,
        item = "The Lake",
        source = "pin",
        named = true,
    )

    private fun townImageClue(text: String?) = TimelineEvent.ClueRevealed(
        RevealedClue(
            rung = RungKind.TOWN,
            text = text,
            image = PostcardImage(LAKE.blurUrl, "via Wikimedia Commons"),
            itemImage = LAKE,
        ),
    )

    /**
     * **The guard on the one change that fails silently.** `toChatItems` branched on `image != null`
     * FIRST, which is right for a clue that is text XOR photo and **eats the words** of one that is
     * both — and nothing anywhere would have reported it: the clue is on the record with its text,
     * every counter reads the record, and only a player looking at the screen would ever know.
     */
    @Test
    fun `a clue with BOTH text and an image renders both, words first`() {
        val state = GameState(phase = Phase.ASKING, timeline = listOf(townImageClue("I sat by the water.")))
        val items = state.toChatItems()
        assertEquals(
            listOf(ChatItem.PipText("I sat by the water."), ChatItem.PipPhoto(
                PostcardImage(LAKE.blurUrl, "via Wikimedia Commons"), LAKE.url, LAKE.qid,
                // S128 — the item channel's noun. It is the pre-S128 sentence, so this arm of the
                // change is a no-op on screen and the assertion says which arm moved.
                PhotoCover.PICTURE,
            )),
            items,
            "the words are the clue; the picture is the thing the words are about",
        )
    }

    /**
     * The bubble shows the **blurred** url and holds the sharp one for the tap. Both have to reach
     * the projection or blur-to-reveal is a one-way trip — and the blur is asked of Commons, because
     * `Modifier.blur` is API 31+ against `minSdk = 24` and below that it silently renders the sharp
     * photograph.
     */
    @Test
    fun `the photo bubble is handed the blurred image and the sharp url beside it`() {
        val photo = GameState(phase = Phase.ASKING, timeline = listOf(townImageClue("I sat by the water.")))
            .toChatItems().filterIsInstance<ChatItem.PipPhoto>().single()
        assertTrue(photo.image.url.endsWith("width=40"), photo.image.url)
        assertEquals(LAKE.url, photo.revealUrl)
        assertEquals("Q42", photo.revealKey, "the record joins the tap to the clue by the item's QID")
    }

    /**
     * S108's unit image and the opener's postcard are still one-URL photos with no tap. A reveal url
     * on either would offer a swap there is nothing to swap to.
     */
    @Test
    fun `a photo with no item behind it has nothing to reveal`() {
        val state = GameState(
            phase = Phase.ASKING,
            timeline = listOf(
                TimelineEvent.ClueRevealed(
                    RevealedClue(rung = RungKind.COUNTRY, image = PostcardImage("https://x/flag", "c")),
                ),
            ),
        )
        val photo = state.toChatItems().filterIsInstance<ChatItem.PipPhoto>().single()
        assertNull(photo.revealUrl)
        assertNull(photo.revealKey)
    }

    /**
     * The lead-in test used to read `image == null` as *"this is a text clue"*, which was the same
     * statement until this session. A town clue with a picture has the MOST to go on, and it is
     * exactly the one the old form would have left the concession hanging in front of.
     */
    @Test
    fun `a conceded rung leads into a clue that carries a picture too`() {
        val state = GameState(
            phase = Phase.ASKING,
            timeline = listOf(
                TimelineEvent.RungRevealed(rung("Senegal"), "I was in Senegal."),
                townImageClue("The river runs a long way."),
            ),
        )
        val step = state.toChatItems().filterIsInstance<ChatItem.LadderStep>().single()
        assertTrue(step.text.endsWith("Here's something to go on:"), "got: ${step.text}")
    }
}
