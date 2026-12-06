package uk.co.zlurgg.game

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import uk.co.zlurgg.narrator.NarratorResult
import uk.co.zlurgg.narrator.PlaceNarrator

/**
 * S137 — F4 of `web-generator-kmp`: **does the headless generation path run on the JVM?**
 *
 * The REAL wiring ([buildGameSession]: live Wikivoyage/Wikidata/Nominatim over ktor-OkHttp) with a
 * FAKE writer, driven through [GameSession.generateCapturedLadders] over whatever `ab-anchors.json`
 * sits in the output directory. The writer is the only thing faked, because it is the only thing the
 * generator will swap (S111).
 *
 * Gated, like the corpus reads: `-DwendHeadless=<dir>`. Without it this prints "skipped" — run it
 * with the flag or it has measured nothing. With no `ab-anchors.json` in the directory it CAPTURES
 * one fresh anchor on the JVM first.
 *
 * S139 — the fake-writer check only. A real game is a `wend-gen` run (`generator/`).
 */
class HeadlessGameRead {

    @Test
    fun `one captured game through the real wiring`() {
        val dir = System.getProperty("wendHeadless")?.let(::File)
            ?: return println("HeadlessGameRead skipped — pass -DwendHeadless=<dir holding ab-anchors.json>")
        val sink = FileRecordSink(dir)
        val before = dir.listFiles { f -> f.name.startsWith("game-") }.orEmpty().toSet()
        val rails = armRailsFor(ModelRoute.APPLE, null)!!
        val narrator = FakeWriter()
        println("HeadlessGameRead writer: ${narrator.modelName} — ${narrator.backend}")

        runBlocking {
            if (sink.readBlob("ab-anchors.json") == null) {
                val capture = buildGameSession(narrator = narrator, appScope = defaultAppScope(), recorder = sink, armRails = rails)
                capture.captureAnchors(1)
                withTimeout(5 * 60_000L) { while (capture.state.value.phase != Phase.BATCH_DONE) delay(500) }
                println("HeadlessGameRead capture: ${capture.state.value.loadingDetail}")
            }
        }
        val anchors = sink.readBlob("ab-anchors.json")!!.let { Regex("\"label\"").findAll(it).count() }

        runBlocking {
            // The app's arm, not the factory's default: `buildGameSession` defaults to BASELINE, and the
            // arm you measure may not be the arm the app plays (S119/S121). S133's records are DEFAULT.
            val session = buildGameSession(narrator = narrator, appScope = defaultAppScope(), recorder = sink, armRails = rails)
            session.generateCapturedLadders()
            // Keyed on what is WRITTEN, not on what has started (S128): the phase must reach
            // BATCH_DONE and then the records are counted, never an idle window.
            withTimeout(15 * 60_000L) {
                while (session.state.value.phase != Phase.BATCH_DONE && session.state.value.phase != Phase.ERROR) delay(500)
            }
            println("HeadlessGameRead final: ${session.state.value.phase} — ${session.state.value.loadingDetail}")
        }
        val written = dir.listFiles { f -> f.name.startsWith("game-") }.orEmpty().toSet() - before
        written.forEach { println("HeadlessGameRead wrote ${it.path}") }
        assertEquals(anchors, written.size, "one record per captured anchor")
    }

    /** Fixed text per call kind, so a record shows which stage wrote what. Seed echoed. */
    private class FakeWriter : PlaceNarrator {
        override val backend = "FAKE (S137 F4)"
        override val modelName = "fake-writer"
        private fun r(text: String) = NarratorResult(text = text, durationMs = 1, tokensPerSec = 0.0)
        override suspend fun opener(system: String, user: String, seed: Int) =
            r("I took the early bus out and spent the morning walking the old streets, then sat by the water with a coffee until the light went. (fake opener, seed $seed)")
        override suspend fun verdict(system: String, user: String, seed: Int) = r("Not quite — keep looking. (fake verdict)")
        override suspend fun clue(system: String, user: String, seed: Int) = r("There was a market near where I stopped. (fake clue, seed $seed)")
        override fun cancel() {}
    }
}
