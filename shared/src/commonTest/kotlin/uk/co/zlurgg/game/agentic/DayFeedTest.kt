package uk.co.zlurgg.game.agentic

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import uk.co.zlurgg.game.ArmRails
import uk.co.zlurgg.game.ModelRoute
import uk.co.zlurgg.game.armRailsFor
import uk.co.zlurgg.game.armRailsNamed

/** S190 — **the seam's one factory** (`agentic-seam` decision 2): main gets no feed, and every agentic arm gets its own. */
class DayFeedTest {

    private fun feed(rails: ArmRails) = dayFeedFor(rails, planner = null, researcher = null, places = null, openData = null)

    @Test
    fun `main and every default build no feed`() {
        listOf(ArmRails.APPLE_DEFAULT, ArmRails.DEFAULT, ArmRails.BASELINE, armRailsFor(ModelRoute.APPLE, null)!!, armRailsNamed("pin-centre")!!)
            .forEach { assertNull(feed(it), it.label) }
    }

    @Test
    fun `each agentic arm builds its own feed and only the open one moves its own pins`() {
        val list = feed(armRailsNamed("agentic-mapkit")!!)
        assertIs<ListDayFeed>(list)
        assertFalse(list.ownsCentredPins)
        listOf("agentic-open-position", "agentic-open-position-pin-centre").forEach {
            val open = feed(armRailsNamed(it)!!)
            assertIs<OpenDayFeed>(open, it)
            assertTrue(open.ownsCentredPins)
        }
    }

    @Test
    fun `the agentic switch with no feed named is refused at build and never runs as main`() {
        assertFailsWith<IllegalStateException> { feed(ArmRails.APPLE_DEFAULT.copy(agenticDay = true)) }
    }
}
