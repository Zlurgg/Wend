package uk.co.zlurgg.harness

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S163 — the distance arm's feed (`docs/plans/session-163-distance-arm.md`). Structure and negative
 * invariants only ([[feedback-dont-unit-test-prompt-prose]]): which lines get a tag, where it sits, that
 * no figure is fed, and that a null origin changes nothing.
 */
class StopDistanceTest {

    // Chicago/Uptown's anchor, and three of S162's real fed items at their recorded positions.
    private val origin = 41.9663 to -87.6597
    private val near = Listing("Aragon Ballroom", WikiSection.SEE, "A ballroom.", lat = 41.9695, lng = -87.6581) // ~0.4 km
    private val further = Listing("Graceland Cemetery", WikiSection.SEE, "A cemetery.", lat = 41.9330, lng = -87.6640) // ~3.7 km
    private val noCoords = Listing("Uptown Bikes", WikiSection.BUY, "A bike shop.")
    private val cafe = Listing("Kopi", WikiSection.DRINK, "A cafe.", lat = 41.978601, lng = -87.668144) // ~1.5 km
    private val pin = NearPin(qid = "Q1", category = "monument", label = "Buckingham Fountain", title = "Buckingham Fountain", sitelinks = 19, km = 10.6, description = "A fountain.")

    private fun message(origin: Pair<Double, Double>?) = buildItineraryUserMessage(
        menu = listOf(near, further, noCoords, cafe),
        placeContext = PlaceContext("United States", null),
        live = null,
        task = "Write it now.",
        nearPins = listOf(pin),
        stopDistanceOrigin = origin,
    )

    @Test
    fun `the bands are words at walking scale`() {
        assertEquals("close by", stopDistanceWords(0.0))
        assertEquals("close by", stopDistanceWords(STOP_NEAR_KM))
        assertEquals("further out", stopDistanceWords(STOP_NEAR_KM + 0.01))
        assertEquals("further out", stopDistanceWords(STOP_FURTHER_KM))
        assertEquals("a long way out", stopDistanceWords(STOP_FURTHER_KM + 0.01))
        for (km in listOf(0.3, 3.0, 40.0)) assertFalse(stopDistanceWords(km).any { it.isDigit() }, "a figure gets recited (S123)")
    }

    @Test
    fun `every line with a distance is tagged on its name`() {
        val msg = message(origin)
        assertTrue(msg.contains("- Buckingham Fountain (a long way out) — A fountain."), msg)
        assertTrue(msg.contains("- Aragon Ballroom (close by) — A ballroom."), msg)
        assertTrue(msg.contains("- Graceland Cemetery (further out) — A cemetery."), msg)
        assertTrue(msg.contains("- Kopi (close by) — A cafe."), "food carries it too: the day starts there\n$msg")
    }

    @Test
    fun `framed pins carry the tag under their own heading too`() {
        val msg = buildItineraryUserMessage(
            menu = listOf(near), placeContext = PlaceContext("United States", null), live = null, task = "Write it now.",
            nearPins = listOf(pin), pinFraming = PinFraming.PASSED, stopDistanceOrigin = origin,
        )
        assertTrue(msg.contains("- Buckingham Fountain (a long way out) — A fountain."), msg)
        assertTrue(msg.indexOf("Buckingham Fountain") < msg.indexOf(SAW_AND_DID), "framed pins sit above the stops: $msg")
    }

    @Test
    fun `an item with no coordinates is fed exactly as every other arm feeds it`() {
        assertTrue(message(origin).contains("- Uptown Bikes — A bike shop.\n"))
    }

    @Test
    fun `no origin is byte-identical to the message before the arm`() {
        val off = message(null)
        assertFalse(off.contains("close by") || off.contains("further out") || off.contains("long way out"))
        // The arm's whole diff is the tags: strip them and the two messages agree.
        val stripped = message(origin).replace(Regex(""" \((close by|further out|a long way out)\)"""), "")
        assertEquals(off, stripped)
    }

    // ── S170 — the feed-order arm (§8): order within blocks, nothing added or removed.

    private val nearPin = NearPin(qid = "Q2", category = "museum", label = "Riviera Theatre", title = "Riviera Theatre", sitelinks = 3, km = 0.3, description = "A theatre.")
    private val famousNearPin = nearPin.copy(qid = "Q3", label = "Green Mill", title = "Green Mill", sitelinks = 9, km = 1.9, description = "A bar.")
    private val furtherPin = nearPin.copy(qid = "Q4", label = "Wrigley Field", title = "Wrigley Field", sitelinks = 40, km = 3.0, description = "A ballpark.")
    private val farCafe = Listing("Far Cafe", WikiSection.EAT, "A diner.", lat = 41.93, lng = -87.66) // ~4 km

    private fun ordered(feedOrder: Boolean, origin: Pair<Double, Double>? = this.origin, framing: PinFraming = PinFraming.STOPS) =
        buildItineraryUserMessage(
            menu = listOf(noCoords, further, near, farCafe, cafe),
            placeContext = PlaceContext("United States", null),
            live = null,
            task = "Write it now.",
            nearPins = listOf(furtherPin, nearPin, famousNearPin),
            pinFraming = framing,
            stopDistanceOrigin = origin,
            feedOrder = feedOrder,
        )

    private fun String.namesInOrder(vararg names: String) = names.map { indexOf("- $it") }

    @Test
    fun `the band rank agrees with the band words`() {
        for (km in listOf(0.0, STOP_NEAR_KM, STOP_NEAR_KM + 0.01, STOP_FURTHER_KM, STOP_FURTHER_KM + 0.01, 50.0)) {
            assertEquals(listOf("close by", "further out", "a long way out")[stopDistanceBand(km)], stopDistanceWords(km))
        }
        assertEquals(STOP_BAND_UNKNOWN, stopDistanceBand(null))
    }

    @Test
    fun `stops go band by band - pins by fame first - and no coordinates last`() {
        val msg = ordered(feedOrder = true)
        val idx = msg.namesInOrder("Green Mill", "Riviera Theatre", "Aragon Ballroom", "Wrigley Field", "Graceland Cemetery", "Uptown Bikes")
        assertTrue(idx.all { it >= 0 } && idx == idx.sorted(), "close pins by sitelinks, close stops, further pin, further stops, no coords\n$msg")
    }

    @Test
    fun `food is banded within its own block and keeps its heading`() {
        val msg = ordered(feedOrder = true)
        val heading = msg.indexOf("Places you could eat and drink:")
        val idx = msg.namesInOrder("Kopi", "Far Cafe")
        assertTrue(heading in 0 until idx[0] && idx[0] < idx[1], msg)
        assertTrue(msg.indexOf("- Uptown Bikes") < heading, "no item crosses a block: $msg")
    }

    @Test
    fun `the sort removes nothing - the same lines in another order`() {
        fun lines(s: String) = s.lines().sorted()
        assertEquals(lines(ordered(feedOrder = false)), lines(ordered(feedOrder = true)))
        assertTrue(ordered(feedOrder = false) != ordered(feedOrder = true), "the fixture must actually move something")
    }

    @Test
    fun `off - or with no origin - the message is byte-identical to the arm before it`() {
        val before = buildItineraryUserMessage(
            menu = listOf(noCoords, further, near, farCafe, cafe), placeContext = PlaceContext("United States", null),
            live = null, task = "Write it now.", nearPins = listOf(furtherPin, nearPin, famousNearPin), stopDistanceOrigin = origin,
        )
        assertEquals(before, ordered(feedOrder = false))
        assertEquals(ordered(feedOrder = false, origin = null), ordered(feedOrder = true, origin = null))
    }

    @Test
    fun `framed pins are banded under their own heading and do not reappear in the stops`() {
        val msg = ordered(feedOrder = true, framing = PinFraming.PASSED)
        val idx = msg.namesInOrder("Green Mill", "Riviera Theatre", "Wrigley Field")
        assertTrue(idx == idx.sorted() && idx.last() < msg.indexOf(SAW_AND_DID), msg)
        assertEquals(1, Regex("- Green Mill").findAll(msg).count(), msg)
    }

    @Test
    fun `a line that does not start with its name is left untagged`() {
        assertEquals("other — x", withStopDistance("other — x", "Kopi", 1.0))
        assertEquals("Kopi (close by)", withStopDistance("Kopi", "Kopi", 1.0))
        assertEquals("Kopi — x", withStopDistance("Kopi — x", "Kopi", null))
    }
}
