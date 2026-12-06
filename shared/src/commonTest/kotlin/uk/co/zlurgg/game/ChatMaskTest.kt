package uk.co.zlurgg.game

import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.MASK_BLOCK
import uk.co.zlurgg.harness.PlaceContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S122 — **the reveal staircase, at the surface the player actually reads.**
 *
 * The mask lives in [toChatItems] rather than in the stored string, and that is the whole design:
 * the projection is a pure function of [GameState] and re-runs on every change, so a rung advance
 * un-covers everything that rung earned **across the entire thread at once**, with no stored text to
 * migrate and no second copy to keep in step (S114).
 *
 * Runs on Kotlin/Native as well as the JVM, because both front-ends call this one function.
 */
class ChatMaskTest {

    private val ctx = PlaceContext("Australia", "English", listOf("Australian", "Australians"), null)

    private fun state(
        rungIndex: Int = 0,
        outcome: GameOutcome? = null,
        mask: Boolean = true,
        text: String = "I walked through Hall, near Canberra, and an Australian showed me around Australia.",
    ) = GameState(
        phase = Phase.ASKING,
        opener = OpenerInfo(
            text = text,
            anchorLabel = "Canberra/Hall",
            pickedItems = emptyList(),
            reserveMenu = emptyList(),
            openerCellId = "t",
            jitteredCoord = JitteredCoord(0.0, 0.0),
            placeContext = ctx,
        ),
        chain = listOf(
            Rung(kind = RungKind.COUNTRY, name = "Australia", matchKey = "au"),
            Rung(kind = RungKind.TOWN, name = "Canberra/Hall", matchKey = null),
        ),
        rungIndex = rungIndex,
        outcome = outcome,
        maskHiddenTerms = mask,
    )

    private fun pipText(s: GameState) =
        s.toChatItems().filterIsInstance<ChatItem.PipText>().joinToString(" ") { it.text }

    @Test
    fun `standing at the top of the ladder covers every term`() {
        val out = pipText(state(rungIndex = 0))
        for (term in listOf("Hall", "Canberra", "Australian", "Australia")) {
            assertFalse(out.contains(term), "'$term' must be covered before anything is resolved")
        }
        assertTrue(out.contains(MASK_BLOCK))
        assertTrue(out.contains("showed me around"), "and the sentence around it survives")
    }

    @Test
    fun `getting inside the country reveals the country and keeps the town covered`() {
        // rungIndex 1 means the COUNTRY rung is established — the user's rule: saying Australia after
        // the player has got Australia is not a problem.
        val out = pipText(state(rungIndex = 1))
        assertTrue(out.contains("Australia"), "the country is theirs now")
        assertTrue(out.contains("Australian"), "and its demonym with it")
        assertFalse(out.contains("Canberra"), "the town is still the answer")
        assertFalse(out.contains("Hall"), "both halves of the town's label stay covered")
    }

    @Test
    fun `the game ending uncovers everything`() {
        val out = pipText(state(rungIndex = 0, outcome = GameOutcome.GAVE_UP))
        assertFalse(out.contains(MASK_BLOCK), "the reveal screen has already told them")
        assertTrue(out.contains("Canberra") && out.contains("Hall"))
    }

    @Test
    fun `the arm OFF is byte-identical to no mask at all`() {
        val raw = "I walked through Hall, near Canberra, and an Australian showed me around Australia."
        assertEquals(raw, pipText(state(rungIndex = 0, mask = false)), "OFF must change nothing")
    }

    @Test
    fun `only PIP's prose is covered and never our own copy`() {
        // A ladder line naming the unit the player just won is deterministic app copy written to
        // respect the rung (S63). Covering it would print "You're in ███!" at the moment of the win.
        val items = state(rungIndex = 0).toChatItems()
        val ours = items.filterIsInstance<ChatItem.LadderStep>() + items.filterIsInstance<ChatItem.Verdict>()
        assertTrue(ours.none { it.toString().contains(MASK_BLOCK) }, "our own copy is never masked")
    }
}
