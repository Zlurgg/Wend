package uk.co.zlurgg.harness

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MenuRetryTest {

    private val testAnchor = Anchor(
        label = "Test Anchor",
        lat = 51.5,
        lng = -0.1,
        jitterRadiusKm = 1.0,
    )

    // --- success paths ---

    @Test
    fun `success on first attempt — no retry`() = runTest {
        val fetchCalls = mutableListOf<Pair<Double, Double>>()
        val jitterCalls = mutableListOf<Anchor>()
        val delays = mutableListOf<Int>()

        val result = fetchMenuWithRetry(
            anchor = testAnchor,
            jitter = { jitterCalls.add(it); 50.0 to 0.0 },
            delayBetween = { delays.add(it) },
            fetch = { lat, lng ->
                fetchCalls.add(lat to lng)
                fakeResult(elementCount = 10) // full menu, well above min
            },
        )

        val success = assertIs<MenuFetch.Success>(result)
        assertEquals(1, success.attempt)
        assertEquals(1, fetchCalls.size)
        assertEquals(1, jitterCalls.size)
        assertTrue(delays.isEmpty(), "no delays before attempt 1")
        assertTrue(success.menu.size >= DEFAULT_MIN_MENU_SIZE)
    }

    @Test
    fun `success on second attempt after thin first menu`() = runTest {
        val perAttemptElements = listOf(2, 8) // attempt 1 thin, attempt 2 full
        var attemptIdx = 0
        val delays = mutableListOf<Int>()

        val result = fetchMenuWithRetry(
            anchor = testAnchor,
            jitter = { 50.0 to 0.0 },
            delayBetween = { delays.add(it) },
            fetch = { _, _ ->
                fakeResult(elementCount = perAttemptElements[attemptIdx++])
            },
        )

        val success = assertIs<MenuFetch.Success>(result)
        assertEquals(2, success.attempt)
        assertEquals(8, success.elementCount)
        assertEquals(listOf(2), delays, "delayBetween called once, with attempt index 2")
    }

    @Test
    fun `success on third attempt after two thin menus`() = runTest {
        val perAttemptElements = listOf(1, 2, 9)
        var attemptIdx = 0
        val delays = mutableListOf<Int>()

        val result = fetchMenuWithRetry(
            anchor = testAnchor,
            jitter = { 50.0 to 0.0 },
            delayBetween = { delays.add(it) },
            fetch = { _, _ -> fakeResult(elementCount = perAttemptElements[attemptIdx++]) },
        )

        val success = assertIs<MenuFetch.Success>(result)
        assertEquals(3, success.attempt)
        assertEquals(listOf(2, 3), delays)
    }

    // --- exhaustion path ---

    @Test
    fun `AnchorExhausted after 3 thin attempts`() = runTest {
        val perAttemptElements = listOf(2, 3, 4) // always < 5 menu lines
        var attemptIdx = 0

        val result = fetchMenuWithRetry(
            anchor = testAnchor,
            jitter = { 50.0 to 0.0 },
            fetch = { _, _ -> fakeResult(elementCount = perAttemptElements[attemptIdx++]) },
        )

        val exhausted = assertIs<MenuFetch.AnchorExhausted>(result)
        assertEquals(testAnchor, exhausted.anchor)
        assertEquals(3, exhausted.attempts)
        assertEquals(4, exhausted.lastMenu.size, "lastMenu reflects the final attempt's thin menu")
        assertNotNull(exhausted.lastQuery)
    }

    // --- transport failure short-circuits ---

    @Test
    fun `transport throw on attempt 1 returns Failure immediately`() = runTest {
        val result = fetchMenuWithRetry(
            anchor = testAnchor,
            jitter = { 50.0 to 0.0 },
            fetch = { _, _ -> throw RuntimeException("connection refused") },
        )

        val failure = assertIs<MenuFetch.Failure>(result)
        assertEquals(1, failure.attempts)
        assertEquals("connection refused", failure.message)
    }

    @Test
    fun `transport throw on attempt 2 returns Failure with attempts=2`() = runTest {
        // attempt 1 returns a thin menu (forces a retry), attempt 2 throws
        var attemptIdx = 0
        val result = fetchMenuWithRetry(
            anchor = testAnchor,
            jitter = { 50.0 to 0.0 },
            fetch = { _, _ ->
                attemptIdx++
                if (attemptIdx == 1) fakeResult(elementCount = 2)
                else throw RuntimeException("504 Gateway Timeout")
            },
        )

        val failure = assertIs<MenuFetch.Failure>(result)
        assertEquals(2, failure.attempts)
        assertEquals("504 Gateway Timeout", failure.message)
    }

    // --- custom parameters ---

    @Test
    fun `custom minMenuSize threshold respected`() = runTest {
        // 7 elements → menu of 7 distinct lines. With minMenuSize = 10, that's still thin.
        val result = fetchMenuWithRetry(
            anchor = testAnchor,
            minMenuSize = 10,
            jitter = { 50.0 to 0.0 },
            fetch = { _, _ -> fakeResult(elementCount = 7) },
        )
        assertIs<MenuFetch.AnchorExhausted>(result)
    }

    @Test
    fun `custom maxAttempts respected`() = runTest {
        var fetchCount = 0
        val result = fetchMenuWithRetry(
            anchor = testAnchor,
            maxAttempts = 1, // single attempt, no retry
            jitter = { 50.0 to 0.0 },
            fetch = { _, _ ->
                fetchCount++
                fakeResult(elementCount = 2) // thin
            },
        )
        val exhausted = assertIs<MenuFetch.AnchorExhausted>(result)
        assertEquals(1, exhausted.attempts)
        assertEquals(1, fetchCount, "with maxAttempts=1 the fetch runs exactly once")
    }

    // --- jitter is called fresh each attempt ---

    @Test
    fun `jitter is invoked on every attempt with the same anchor`() = runTest {
        val jitterAnchorsSeen = mutableListOf<Anchor>()
        var attemptIdx = 0
        val coords = listOf(51.0 to -0.1, 51.1 to -0.2, 51.2 to -0.3)

        fetchMenuWithRetry(
            anchor = testAnchor,
            jitter = {
                jitterAnchorsSeen.add(it)
                coords[attemptIdx]
            },
            fetch = { _, _ ->
                attemptIdx++
                fakeResult(elementCount = 2) // thin every attempt → 3 retries
            },
        )

        assertEquals(3, jitterAnchorsSeen.size)
        assertTrue(jitterAnchorsSeen.all { it == testAnchor })
    }

    // --- arg validation ---

    @Test
    fun `maxAttempts must be at least 1`() = runTest {
        assertFailsWith<IllegalArgumentException> {
            fetchMenuWithRetry(
                anchor = testAnchor,
                maxAttempts = 0,
                fetch = { _, _ -> fakeResult(elementCount = 10) },
            )
        }
    }

    @Test
    fun `minMenuSize must be at least 1`() = runTest {
        assertFailsWith<IllegalArgumentException> {
            fetchMenuWithRetry(
                anchor = testAnchor,
                minMenuSize = 0,
                fetch = { _, _ -> fakeResult(elementCount = 10) },
            )
        }
    }

    // --- helpers ---

    private fun fakeResult(elementCount: Int): OverpassClient.Result = OverpassClient.Result(
        query = "fake-query-$elementCount",
        rawBody = """{"elements":[]}""",
        elements = (1..elementCount).map { i ->
            OsmElement(
                type = "node",
                id = i.toLong(),
                lat = 51.5,
                lon = -0.1,
                tags = mapOf("amenity" to "cafe", "name" to "Cafe $i"),
            )
        },
    )
}
