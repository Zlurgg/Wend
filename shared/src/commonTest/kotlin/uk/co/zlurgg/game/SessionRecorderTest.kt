package uk.co.zlurgg.game

import kotlin.test.Test
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.harness.DeviceInfo
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.harness.ModelInfo
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionRecorderTest {

    // ---- newSessionId ----
    //
    // S111 — these used to call `TimeZone.setDefault(UTC)` first, because the id came from a
    // `SimpleDateFormat` that honoured the DEVICE's zone. The common implementation formats from an
    // `Instant`, which is UTC by construction, so the id can no longer drift with a device setting
    // and the tests no longer have to reach into global state to be deterministic.

    @Test
    fun `newSessionId slugifies anchor label with separator`() {
        val id = newSessionId(nowMillis = 0L, anchorLabel = "Lake District / Keswick")
        assertEquals("game-19700101-000000-lake-district-keswick", id)
    }

    @Test
    fun `newSessionId collapses non-alphanumeric runs to single dash`() {
        val id = newSessionId(nowMillis = 0L, anchorLabel = "Bristol harbourside!")
        assertEquals("game-19700101-000000-bristol-harbourside", id)
    }

    @Test
    fun `newSessionId without anchor omits trailing slug`() {
        val id = newSessionId(nowMillis = 0L)
        assertEquals("game-19700101-000000", id)
    }

    @Test
    fun `newSessionId with blank anchor produces no slug`() {
        val id = newSessionId(nowMillis = 0L, anchorLabel = "   ")
        assertEquals("game-19700101-000000", id)
    }

    // ---- serialization round-trip ----

    @Test
    fun `full record round-trips through BatchJson`() {
        val record = fullRecord()
        val json = BatchJson.encodeToString(GameSessionRecord.serializer(), record)
        val parsed = BatchJson.decodeFromString(GameSessionRecord.serializer(), json)
        assertEquals(record, parsed)
    }

    @Test
    fun `abandoned pre-opener record serialises with null opener and empty clue cells`() {
        val record = fullRecord().copy(
            outcome = GameOutcome.ABANDONED_PRE_OPENER,
            openerCell = null,
            jitteredCoord = null,
            guesses = emptyList(),
            clueReveals = emptyList(),
        )
        val json = BatchJson.encodeToString(GameSessionRecord.serializer(), record)
        val parsed = BatchJson.decodeFromString(GameSessionRecord.serializer(), json)
        assertNull(parsed.openerCell)
        assertNull(parsed.jitteredCoord)
        assertEquals("ABANDONED_PRE_OPENER", parsed.outcome.name)
    }

    @Test
    fun `top-level anchor_label is present in JSON even when opener_cell is null`() {
        val record = fullRecord().copy(openerCell = null, jitteredCoord = null)
        val json = BatchJson.encodeToString(GameSessionRecord.serializer(), record)
        assertTrue(json.contains("\"anchor_label\": \"Whitstable\""))
    }

    @Test
    fun `guess timestamps and matched flag round-trip`() {
        val record = fullRecord().copy(
            guesses = listOf(
                GuessRecord(text = "Margate", submittedIso = "2026-06-17T10:00:00Z", matched = false),
                GuessRecord(text = "Whitstable", submittedIso = "2026-06-17T10:05:00Z", matched = true),
            ),
        )
        val parsed = BatchJson.decodeFromString(
            GameSessionRecord.serializer(),
            BatchJson.encodeToString(GameSessionRecord.serializer(), record),
        )
        assertEquals(2, parsed.guesses.size)
        assertEquals("Margate", parsed.guesses[0].text)
        assertEquals(false, parsed.guesses[0].matched)
        assertEquals("Whitstable", parsed.guesses[1].text)
        assertEquals(true, parsed.guesses[1].matched)
    }

    @Test
    fun `map-pin guess record round-trips the S94 ladder fields`() {
        val record = fullRecord().copy(
            guesses = listOf(
                GuessRecord(
                    text = "pin(48.8566,2.3522) WARM 55km",
                    submittedIso = "2026-07-27T10:00:00Z",
                    matched = false,
                    rung = "COUNTRY",
                    rungIndex = 0,
                    guessesAtRung = 0,
                    advancedToRung = 1,
                    winReached = true,
                    guessLabel = "📍 France?",
                    guessCountryCode = "fr",
                    guessRegion = "Île-de-France",
                    verdict = "🎉  You've got it — that's France! Now pin exactly where I was.",
                ),
            ),
        )
        val parsed = BatchJson.decodeFromString(
            GameSessionRecord.serializer(),
            BatchJson.encodeToString(GameSessionRecord.serializer(), record),
        )
        val g = parsed.guesses.single()
        assertEquals("COUNTRY", g.rung)
        assertEquals(0, g.rungIndex)
        assertEquals(1, g.advancedToRung)
        assertEquals(true, g.winReached)
        assertEquals("fr", g.guessCountryCode)
        assertEquals("Île-de-France", g.guessRegion)
        assertEquals(record.guesses.single(), g)
    }

    @Test
    fun `legacy text guess record leaves the ladder fields null`() {
        val record = fullRecord().copy(
            guesses = listOf(GuessRecord(text = "Margate", submittedIso = "2026-06-17T10:00:00Z", matched = false)),
        )
        val parsed = BatchJson.decodeFromString(
            GameSessionRecord.serializer(),
            BatchJson.encodeToString(GameSessionRecord.serializer(), record),
        )
        val g = parsed.guesses.single()
        assertNull(g.rung)
        assertNull(g.rungIndex)
        assertNull(g.advancedToRung)
        assertNull(g.winReached)
        assertNull(g.guessCountryCode)
        assertNull(g.guessRegion)
        assertNull(g.verdict)
    }

    // ---- fixtures ----

    private fun fullRecord(): GameSessionRecord = GameSessionRecord(
        sessionId = "game-20260617-100000-whitstable",
        sessionLabel = "session-13b-game-run",
        startedIso = "2026-06-17T10:00:00Z",
        endedIso = "2026-06-17T10:20:00Z",
        outcome = GameOutcome.GAVE_UP,
        device = DeviceInfo(model = "Test Device", build = "test", abi = "arm64-v8a", androidVersion = "16"),
        model = ModelInfo(name = "Bonsai 4B Q1_0", filePath = "/tmp/m.gguf", backend = "GPU/OpenCL Adreno"),
        gitCommit = null,
        anchorLabel = "Whitstable",
        jitteredCoord = JitteredCoord(lat = 51.36, lng = 1.03),
        openerCell = fakeOpenerCell(),
        guesses = listOf(GuessRecord(text = "Margate", submittedIso = "2026-06-17T10:01:00Z", matched = false)),
        clueReveals = listOf(ClueRevealRecord(rung = "TOWN", revealedIso = "2026-06-17T10:02:00Z", anchorLeak = false)),
    )

    private fun fakeOpenerCell(): OpenerCell = OpenerCell(
        anchorLabel = "Whitstable",
        jitteredCoord = JitteredCoord(lat = 51.36, lng = 1.03),
        menu = listOf(
            Listing("a 24-hour bakery", WikiSection.EAT, "open all night", address = "12 Harbour St"),
            Listing("a small viewpoint", WikiSection.SEE, ""),
        ),
        pickedItems = listOf(
            Listing("a 24-hour bakery", WikiSection.EAT, "open all night", address = "12 Harbour St"),
            Listing("a small viewpoint", WikiSection.SEE, ""),
        ),
        systemInstruction = "you are Pip",
        userMessage = "narrate today",
        attempts = listOf(
            OpenerAttempt(seed = 1, text = "Pip went for a walk.", durationMs = 5000L, tokensPerSec = 9.0),
        ),
        pickedAttemptIndex = 0,
    )
}
