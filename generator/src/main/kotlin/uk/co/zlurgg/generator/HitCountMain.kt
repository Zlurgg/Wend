package uk.co.zlurgg.generator

import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import uk.co.zlurgg.game.AgenticRecord
import uk.co.zlurgg.game.HitCount
import uk.co.zlurgg.game.planHits

/**
 * S183 — **the hit counter over records already written** (`agentic-day-probe` §1h step 2): `plan-spike` lines, re-counted
 * with the game's own [planHits] (the record's stored `hits` is ignored, so a pre-S183 record counts the same as a new one).
 * Research sessions are counted from their stored `hits` when present. Splits by whether `where()` had a town (S182's rows).
 *
 * `wend-gen hit-count <plans.jsonl>... [--calls]` — `--calls` prints every lookup's class beside its output's first line,
 * for the read on known answers.
 */
private val Lenient = Json { ignoreUnknownKeys = true }

internal fun hitCountMain(args: List<String>): Int {
    val showCalls = "--calls" in args
    val files = args.filter { it != "--calls" }.map(::File)
    if (files.isEmpty() || files.any { !it.exists() }) {
        System.err.println("usage: wend-gen hit-count <plans.jsonl>... [--calls]"); return 2
    }
    val byTown = mutableMapOf<String, HitCount>()
    var research = HitCount()
    var plans = 0
    for (f in files) for (line in f.readLines().filter { it.isNotBlank() }) {
        val o = Lenient.parseToJsonElement(line).jsonObject
        val record = Lenient.decodeFromJsonElement(AgenticRecord.serializer(), o["record"]!!)
        val hits = planHits(record.calls, record.plan, record.request.whereText)
        val town = if (o["locality"]?.jsonPrimitive?.contentOrNull.isNullOrBlank()) "no town" else "town given"
        byTown[town] = (byTown[town] ?: HitCount()) + hits
        record.research.forEach { s -> s.hits?.let { research += it } }
        plans++
        val label = "${o["label"]?.jsonPrimitive?.content} ${o["prompt"]?.jsonPrimitive?.content}/${o["seed"]?.jsonPrimitive?.content}"
        println("$label: ${row(hits)} · plan ${record.plan?.joinToString(" · ") { it.name } ?: "NONE"}")
        if (showCalls) record.calls.forEachIndexed { k, c ->
            val cls = hits.perCall[k] ?: return@forEachIndexed
            println("    [$k] ${cls.name.padEnd(6)} ${c.name} ${c.arguments.take(70)} -> ${c.output.lineSequence().firstOrNull { it.isNotBlank() }?.take(80)}")
        }
    }
    println("\nplans: $plans")
    byTown.toSortedMap().forEach { (k, v) -> println("$k: ${row(v)}") }
    println("all: ${row(byTown.values.fold(HitCount()) { a, b -> a + b })}")
    if (research.sent + research.capped > 0) println("research: ${row(research)}")
    return 0
}

private fun pct(r: Double?) = r?.let { "${(it * 100).toInt()}%" } ?: "—"

private fun row(h: HitCount) = "paid ${h.paidSearchesFed}/${h.paidSearches} fed (${pct(h.paidHitRate)}) · sent ${h.sent}: " +
    "fed ${h.fed} unused ${h.unused} empty ${h.empty} failed ${h.failed} (${pct(h.hitRate)}) · capped ${h.capped}"
