package uk.co.zlurgg.game

import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.harness.ItineraryContext
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.LiveFacts
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.MenuFetch
import uk.co.zlurgg.harness.MenuFetchSource
import uk.co.zlurgg.harness.PlaceContext
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.narrator.NarratorResult
import uk.co.zlurgg.narrator.PlaceNarrator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * S112 — **the replay must feed the same weather twice**, which is the premise the whole Apple arm
 * comparison rests on.
 *
 * Greedy decoding makes a replay of one anchor byte-exact, so two arms should differ by the prompt
 * alone. They did not: `renderLiveBlock` is fetched per run and moves with wall-clock time, and two
 * arms an hour apart got different prompts on **17 of 20 anchors** — enough to change the generated
 * text and to flip the leak row by ±2/20 under identical rails. A paired comparison whose input
 * drifts is not paired.
 *
 * The live batch has its own control for this (an arm that changes nothing must come back byte
 * identical), but that check only runs when someone runs a batch. This is the one that runs on every
 * build, and it asserts the mechanism rather than its symptom.
 */
class FrozenContextTest {

    private val anchors = listOf(
        Anchor("Alpha", 1.0, 2.0, 0.0, resolvedTitle = "Alpha"),
        Anchor("Beta", 3.0, 4.0, 0.0, resolvedTitle = "Beta"),
    )

    /** Counts its calls, so every fetch returns a DIFFERENT temperature — the drift, made explicit. */
    private class DriftingWeather {
        var calls = 0
        fun next(): LiveFacts {
            calls++
            return LiveFacts(
                localDate = "2026-09-04",
                conditionNow = "clear sky",
                conditionDay = "clear",
                tempC = 10.0 + calls,   // 11, 12, 13 … one degree per fetch
                feelsC = 10.0 + calls,
                highC = 20.0,
                lowC = 5.0,
                windKmh = 9.0,
            )
        }
    }

    private class FakeMenu : MenuFetchSource {
        override suspend fun invoke(anchor: Anchor, jitterIdx: Int) = MenuFetch.Success(
            menu = listOf("A place", "Another place").map { Listing(it, WikiSection.SEE, "a thing to see") },
            coord = JitteredCoord(anchor.lat, anchor.lng),
            attempt = 1,
            query = "",
            rawExcerpt = "",
            elementCount = 2,
        )
    }

    private class FakeNarrator : PlaceNarrator {
        override val backend = "fake"
        override val modelName = "fake"
        override suspend fun opener(system: String, user: String, seed: Int) =
            NarratorResult("I went to A place and Another place. It was a day.", durationMs = 1, tokensPerSec = 1.0)
        override suspend fun verdict(system: String, user: String, seed: Int) = opener(system, user, seed)
        override suspend fun clue(system: String, user: String, seed: Int) = opener(system, user, seed)
        override fun cancel() = Unit
    }

    private class Sink : RecordSink {
        val records = mutableListOf<GameSessionRecord>()
        val blobs = mutableMapOf<String, String>()
        override fun write(record: GameSessionRecord): String? { records += record; return record.sessionId }
        override fun writeBlob(name: String, text: String): Boolean { blobs[name] = text; return true }
        override fun readBlob(name: String): String? = blobs[name]
    }

    private fun sessionOver(sink: Sink, weather: DriftingWeather, scope: kotlinx.coroutines.CoroutineScope) =
        GameSession(
            narrator = FakeNarrator(),
            menuFetchSource = FakeMenu(),
            appScope = scope,
            recorder = sink,
            itineraryContext = { _, _ -> ItineraryContext(PlaceContext(null, null), null, weather.next()) },
        )

    /** The fed weather line for each recorded game, keyed by anchor. */
    private fun fedWeather(sink: Sink): Map<String, String> =
        sink.records.associate { rec ->
            rec.anchorLabel!! to (rec.openerCell?.userMessage ?: "")
                .lineSequence().first { it.contains("°C now") }.trim()
        }

    @Test
    fun `a replay feeds the FIRST arm's weather rather than the weather at replay time`() = runTest {
        val sink = Sink()
        sink.blobs["ab-anchors.json"] =
            BatchJson.encodeToString(ListSerializer(Anchor.serializer()), anchors)
        val weather = DriftingWeather()

        // Arm 1 — records what it fetched.
        sessionOver(sink, weather, this).replayCapturedBatch()
        advanceUntilIdle()
        val armOne = fedWeather(sink)
        assertEquals(2, armOne.size, "arm 1 did not record both games")
        sink.records.clear()

        // Arm 2 — the weather source has moved on by two more degrees, and must not be consulted.
        val before = weather.calls
        sessionOver(sink, weather, this).replayCapturedBatch()
        advanceUntilIdle()
        val armTwo = fedWeather(sink)

        assertTrue(weather.calls > before, "the fetch should still happen — the freeze is a substitution")
        assertEquals(armOne, armTwo, "arm 2 was fed different weather than arm 1")
    }

    /**
     * The complement, and the one that stops the freeze leaking into a real game: a batch that draws
     * its own anchors is NOT a replay, and a played game must show the player today's real weather —
     * the conceit depends on it ([[the conceit is load-bearing]]: Pip really went, today).
     */
    @Test
    fun `a fresh-draw batch is not frozen`() = runTest {
        val sink = Sink()
        val weather = DriftingWeather()
        val session = GameSession(
            narrator = FakeNarrator(),
            menuFetchSource = FakeMenu(),
            appScope = this,
            recorder = sink,
            itineraryContext = { _, _ -> ItineraryContext(PlaceContext(null, null), null, weather.next()) },
            anchorPicker = uk.co.zlurgg.harness.CuratedAnchorPicker(anchors),
        )
        session.runBatch(count = 2)
        advanceUntilIdle()

        val fed = sink.records.mapNotNull { rec ->
            (rec.openerCell?.userMessage ?: "").lineSequence().firstOrNull { it.contains("°C now") }?.trim()
        }
        assertEquals(2, fed.size, "both games should have recorded a weather line")
        assertEquals(fed.size, fed.toSet().size, "a fresh-draw batch should NOT reuse a frozen block")
        assertTrue(sink.blobs["itinerary-context.json"] == null, "a fresh-draw batch must not write the freeze file")
    }
}
