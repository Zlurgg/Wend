package uk.co.zlurgg.game

import uk.co.zlurgg.harness.NearPin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * S111 — the hold-back moved out of `GameSession` so BOTH narrator arms feed the same opener, and a
 * shared measurement path gets a test rather than a promise.
 *
 * The arithmetic is S98's and is not being re-argued here; what is checked is that the extraction
 * preserves it exactly, including the two properties the original comment leans on: the reserve
 * comes off the HEAD of the ranking (best-first, so the reserve buys certainty that the best pin
 * reaches a clue), and the opener's floor is never breached.
 */
class OpenerPinsTest {

    private fun pins(n: Int): List<NearPin> = (1..n).map {
        NearPin(
            qid = "Q$it", category = "landmark", label = "Pin $it",
            title = "Pin $it", sitelinks = 100 - it, km = it.toDouble(),
            description = "Description $it.",
        )
    }

    @Test
    fun `the opener keeps everything until there is surplus above the floor`() {
        for (n in 0..OPENER_MIN_PINS) {
            val split = splitOpenerPins(pins(n))
            assertEquals(n, split.opener.size, "opener should keep all $n")
            assertEquals(0, split.reservedForClues.size, "nothing reserved at $n")
        }
    }

    @Test
    fun `only the surplus is reserved and the reserve is capped`() {
        // n -> (opener, reserved)
        val expected = mapOf(
            4 to (3 to 1),
            5 to (3 to 2),
            6 to (3 to 3),
            7 to (4 to 3),   // the cap binds from here
            10 to (7 to 3),
        )
        for ((n, want) in expected) {
            val split = splitOpenerPins(pins(n))
            assertEquals(want.first, split.opener.size, "opener size at n=$n")
            assertEquals(want.second, split.reservedForClues.size, "reserve size at n=$n")
        }
    }

    @Test
    fun `the reserve is taken from the HEAD of the ranking which is the whole point`() {
        // NearPinFetcher returns best-first by sitelinks. Reserving the TAIL would still satisfy
        // every count above while giving the clues the least recognisable pins.
        val split = splitOpenerPins(pins(8))
        assertEquals(listOf("Pin 1", "Pin 2", "Pin 3"), split.reservedForClues.map { it.label })
        assertEquals(listOf("Pin 4", "Pin 5", "Pin 6", "Pin 7", "Pin 8"), split.opener.map { it.label })
    }

    @Test
    fun `nothing is lost or duplicated by the split`() {
        for (n in 0..12) {
            val split = splitOpenerPins(pins(n))
            assertEquals(n, split.opener.size + split.reservedForClues.size, "total at n=$n")
            assertEquals(
                pins(n).map { it.label },
                (split.reservedForClues + split.opener).map { it.label },
                "reserve-then-opener must reconstruct the original order at n=$n",
            )
        }
    }

    // ── S164 — the planned-day split. Fixtures are S163's recorded pins (distanceplan arm), taken before the change.

    private fun pin(label: String, km: Double, sitelinks: Int) = NearPin(
        qid = "Q$label", category = "landmark", label = label, title = label,
        sitelinks = sitelinks, km = km, description = "$label.",
    )

    /** Sarajevo, S163: 7 pins best-first by sitelinks, three of them beyond the 6 km edge. */
    private val sarajevo = listOf(
        pin("Bosna", 10.2, 56), pin("Gazi Husrev-beg Mosque", 3.4, 32), pin("Latin Bridge", 3.3, 31),
        pin("Igman", 13.5, 30), pin("National Museum of Bosnia and Herzegovina", 1.2, 28),
        pin("Vrelo Bosne", 10.2, 24), pin("Tašlihan", 3.2, 8),
    )

    /** Carrollton (Virginia), S163: 7 pins, every one beyond the edge. Today the opener was fed 4 of them. */
    private val carrollton = listOf(
        pin("James River", 10.4, 37), pin("Tidewater", 10.9, 6), pin("The Mariners' Museum", 13.6, 5),
        pin("Nansemond National Wildlife Refuge", 14.5, 4), pin("Virginia Living Museum", 13.6, 4),
        pin("Newport News Victory Arch", 11.9, 3), pin("Fort Boykin", 11.1, 2),
    )

    @Test
    fun `the opener keeps only pins within reach and the near pins still get S98's split`() {
        val split = splitOpenerPinsWithinReach(sarajevo, reachKm = 6.0)
        // Four near pins: one surplus above the floor, so the most famous near pin is reserved exactly as today.
        assertEquals(
            listOf("Latin Bridge", "National Museum of Bosnia and Herzegovina", "Tašlihan"),
            split.opener.map { it.label },
        )
        assertEquals(
            listOf("Gazi Husrev-beg Mosque", "Bosna", "Igman", "Vrelo Bosne"),
            split.reservedForClues.map { it.label },
        )
        assertTrue(split.opener.all { it.km <= 6.0 }, "nothing the opener is fed is a long way out")
    }

    @Test
    fun `a game with no near pin feeds the opener none and the reserve is not capped`() {
        val split = splitOpenerPinsWithinReach(carrollton, reachKm = 6.0)
        assertEquals(emptyList(), split.opener)
        // Uncapped: capping at CLUE_RESERVED_PINS would drop four pins from BOTH surfaces.
        assertEquals(carrollton.map { it.label }, split.reservedForClues.map { it.label })
        assertTrue(split.reservedForClues.size > CLUE_RESERVED_PINS)
    }

    @Test
    fun `the reach split loses and duplicates nothing`() {
        for (pins in listOf(sarajevo, carrollton, pins(0), pins(5), pins(12))) {
            val split = splitOpenerPinsWithinReach(pins, reachKm = 6.0)
            assertEquals(pins.map { it.label }.sorted(), (split.opener + split.reservedForClues).map { it.label }.sorted())
        }
    }

    @Test
    fun `when every pin is within reach the split is S98's exactly`() {
        for (n in 0..12) {
            assertEquals(splitOpenerPins(pins(n)), splitOpenerPinsWithinReach(pins(n), reachKm = 100.0), "n=$n")
        }
    }

    @Test
    fun `a pin exactly at the edge stays with the opener as stopDistanceWords calls it further out`() {
        val split = splitOpenerPinsWithinReach(listOf(pin("Edge", 6.0, 1)), reachKm = 6.0)
        assertEquals(listOf("Edge"), split.opener.map { it.label })
    }
}
