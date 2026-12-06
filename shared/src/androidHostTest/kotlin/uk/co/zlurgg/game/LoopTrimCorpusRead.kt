package uk.co.zlurgg.game

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.JsonPrimitive
import java.io.File
import kotlin.test.Test

/**
 * S125 — **the loop trim's read, taken offline over the whole recorded corpus.**
 *
 * A deterministic display transform does not need a batch to measure: spending a 30-minute run to
 * learn the firing rate of a pure function is strictly worse than computing it on every Apple opener
 * already on disk. This runs the REAL [trimAtLoop] — a second hand-written copy in the reader would be
 * a second chance to get the policy wrong (S114).
 *
 * Not an assertion. Run it with `-DwendLoopTrimRead=1` and read the output.
 */
class LoopTrimCorpusRead {

    private fun JsonPrimitive.contentOrNull(): String? = if (this.toString() == "null") null else content

    @Test
    fun `report what the trim would do to every recorded opener`() {
        if (System.getProperty("wendLoopTrimRead") != "1") {
            println("LoopTrimCorpusRead skipped — pass -DwendLoopTrimRead=1 to run it.")
            return
        }
        val root = File("../docs/test-results")
        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val texts = mutableListOf<Pair<String, String>>()   // anchor, opener
        root.walkTopDown().filter { it.name.startsWith("game-") && it.extension == "json" }.forEach { f ->
            // PARSED, not pattern-matched. The first cut of this reader pulled the opener out with a
            // regex and died with a StackOverflowError on a 2,700-word runaway — a shared regex has to
            // clear the ENGINE at production length, not just syntax and semantics (S111), and the
            // production-sized input here is the very defect being measured.
            val root0 = runCatching { json.parseToJsonElement(f.readText()).jsonObject }.getOrNull() ?: return@forEach
            val backend = root0["model"]?.jsonObject?.get("backend")?.jsonPrimitive?.contentOrNull()
            if (backend?.contains("Apple") != true) return@forEach
            val anchor = root0["anchor_label"]?.jsonPrimitive?.contentOrNull() ?: "?"
            val cell = root0["opener_cell"]?.jsonObject ?: return@forEach
            cell["attempts"]?.jsonArray?.forEach { a ->
                val t = a.jsonObject["text"]?.jsonPrimitive?.contentOrNull() ?: return@forEach
                if (t.split(Regex("\\s+")).size >= 20) texts += anchor to t
            }
        }

        var fired = 0
        var inert = 0
        // S126 — **the trim's two halves tokenise differently, and only the first half is the
        // detector.** [trimAtLoop] decides WHETHER to cut by counting `split(Regex("[.!?]+"))`
        // segments, character for character [worstSentenceRepeat]'s notion — so that half provably
        // agrees. It then decides WHERE to cut by walking `Regex("[^.!?]+[.!?]*")` and keying each
        // match through a DIFFERENT normalisation (`trimEnd('.','!','?')` after a `trim()`). If the
        // walk never re-finds the sentence the count found, the `for` runs off its end and the
        // function returns the text UNCHANGED — a looping opener served whole by the very arm built
        // to trim it, and the firing-rate report above cannot tell that apart from a healthy opener.
        //
        // That is the S117 class (two rails normalising two ways) and S125 measured the rate without
        // ever measuring the agreement. Both directions, because they are different failures: an
        // INERT firing ships the runaway, and a trim that fires where the pick key says `looping:
        // false` is the arm reaching past its scope — which is exactly S126's pre-registered control
        // row 3, and it can be answered here, statically, for free.
        val loopingButInert = mutableListOf<Pair<String, Int>>()
        val firedButNotLooping = mutableListOf<Pair<String, Int>>()
        val shrink = mutableListOf<Triple<String, Int, Int>>()
        for ((anchor, t) in texts) {
            val out = trimAtLoop(t)
            val worst = worstSentenceRepeat(t)
            val looping = worst >= OPENER_LOOP_REPEATS
            if (out == t) {
                inert++
                if (looping) loopingButInert += anchor to worst
                continue
            }
            fired++
            if (!looping) firedButNotLooping += anchor to worst
            val before = t.split(Regex("\\s+")).count { it.isNotBlank() }
            val after = out.split(Regex("\\s+")).count { it.isNotBlank() }
            shrink += Triple(anchor, before, after)
        }
        println("── LOOP TRIM, offline over the recorded corpus ──")
        println("openers scanned            : ${texts.size}")
        // S126 — **the same TEXT can appear twice and the rate is per-text.** This walks `attempts`,
        // and a greedy-era record's second attempt is the same bytes as its first (S112: the retry
        // varies the seed and nothing else, and a seedless backend returns the same output). So a
        // gate that fired on a greedy record contributes its text twice, to numerator and denominator
        // both. The distinct count is the honest denominator; print both rather than silently pick
        // one, because they answer different questions — per-generation cost, and per-opener rate.
        println("distinct opener texts      : ${texts.map { it.second }.toSet().size}")
        println("trim INERT (unchanged)     : $inert  (${100 * inert / maxOf(texts.size, 1)}%)")
        println("trim FIRED                 : $fired  (${100 * fired / maxOf(texts.size, 1)}%)")
        // S126 — the agreement between the detector and the cut. Both counts must be ZERO.
        println()
        println("DETECTOR vs CUT — both must be 0:")
        println("  looping but trim INERT   : ${loopingButInert.size}   <- ships the runaway anyway")
        loopingButInert.sortedByDescending { it.second }.take(12)
            .forEach { println("      worst repeat x${it.second}   ${it.first.take(46)}") }
        println("  trim fired, NOT looping  : ${firedButNotLooping.size}   <- reaches past its scope")
        firedButNotLooping.take(12)
            .forEach { println("      worst repeat x${it.second}   ${it.first.take(46)}") }
        if (shrink.isNotEmpty()) {
            val afters = shrink.map { it.third }.sorted()
            println("after-trim words: min ${afters.first()}  median ${afters[afters.size / 2]}  max ${afters.last()}")
            println("\nunder 60 words after the trim (the only way this makes things WORSE):")
            shrink.filter { it.third < 60 }.sortedBy { it.third }
                .forEach { println("   ${it.second} -> ${it.third}w   ${it.first.take(46)}") }
            println("\nthe biggest cuts:")
            shrink.sortedByDescending { it.second - it.third }.take(10)
                .forEach { println("   ${it.second} -> ${it.third}w   ${it.first.take(46)}") }
        }
    }
}
