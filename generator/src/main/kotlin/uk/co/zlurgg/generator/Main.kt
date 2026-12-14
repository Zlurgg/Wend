package uk.co.zlurgg.generator

import java.io.File
import kotlin.system.exitProcess
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import uk.co.zlurgg.game.AgenticRecord
import uk.co.zlurgg.game.FileRecordSink
import uk.co.zlurgg.game.GameSession
import uk.co.zlurgg.game.Phase
import uk.co.zlurgg.game.ModelRoute
import uk.co.zlurgg.game.armRailsFor
import uk.co.zlurgg.game.buildGameSession
import uk.co.zlurgg.game.defaultAppScope
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.BatchJson

private const val USAGE =
    "usage: wend-gen --writer apple --fm-writer <binary> --n <count> --out <dir> [--anchors <ab-anchors.json>] [--arm <name>]" +
        " [--credit-ceiling <credits>] [--replay-plans <records dir>] [--pair-with <batch dir>]"
private const val ANCHORS_FILE = "ab-anchors.json"
/** `GameSession`'s place-matched replay file (`FROZEN_CONTEXT_FILE` there); S182's replay copies the paired batch's. */
internal const val FROZEN_CONTEXT_FILE = "itinerary-context.json"
private const val MINUTES_PER_GAME = 5L

private const val EXIT_OK = 0
private const val EXIT_INCOMPLETE = 1
private const val EXIT_REFUSED = 2

internal data class Options(
    val fmWriter: File,
    val n: Int?,
    val out: File,
    val anchors: File?,
    val arm: String? = null,
    /** S182 — the batch's search-credit ceiling; required on an agentic arm, refused on any other. */
    val creditCeiling: Int? = null,
    /** S182 — a paired agentic batch's records, whose pass 1 this batch replays per anchor. */
    val replayPlans: File? = null,
    /** S187 — a batch whose frozen fetch this arm is fed (`itinerary-context.json`, and `open-day.json` when it has one). */
    val pairWith: File? = null,
)

/** The options, or the reason they are unusable. `--n` may only be left out when `--anchors` replaces the draw. */
internal fun parseOptions(args: Array<String>): Result<Options> = runCatching {
    require(args.size % 2 == 0) { "every flag takes a value" }
    val flags = args.toList().chunked(2).associate { (flag, value) -> flag to value }
    val unknown = flags.keys - setOf("--writer", "--fm-writer", "--n", "--out", "--anchors", "--arm", "--credit-ceiling", "--replay-plans", "--pair-with")
    require(unknown.isEmpty()) { "unknown flag: ${unknown.joinToString()}" }
    require(flags["--writer"] == "apple") { "--writer accepts only apple, got ${flags["--writer"]}" }
    val n = flags["--n"]?.let { requireNotNull(it.toIntOrNull()?.takeIf { v -> v > 0 }) { "--n must be a positive count, got $it" } }
    val anchors = flags["--anchors"]?.let(::File)
    require(n != null || anchors != null) { "--n is required on a fresh draw" }
    // S149 — an arm goes through the resolver, so an unknown name is fatal here rather than a silent default.
    val arm = flags["--arm"]?.also { requireNotNull(armRailsFor(ModelRoute.APPLE, it)) { "--arm: unknown arm $it" } }
    // S182 — an agentic batch spends search credits from a 1,000-a-month account, so it states its ceiling (§1d Q2): a
    // number chosen per batch, never a default nobody chose at the call site (S121 → S128).
    val agentic = armRailsFor(ModelRoute.APPLE, arm)!!.agenticDay
    val ceiling = flags["--credit-ceiling"]?.let {
        requireNotNull(it.toIntOrNull()?.takeIf { v -> v > 0 }) { "--credit-ceiling must be a positive count, got $it" }
    }
    require(!agentic || ceiling != null) { "--credit-ceiling is required on an agentic arm" }
    require(agentic || ceiling == null) { "--credit-ceiling is only for an agentic arm" }
    val replay = flags["--replay-plans"]?.let(::File)
    require(replay == null || agentic) { "--replay-plans is only for an agentic arm" }
    // S186 — the MapKit arm plans with no tools, so there is no pass-1 transcript to replay.
    require(replay == null || !armRailsFor(ModelRoute.APPLE, arm)!!.agenticList) { "--replay-plans is not for the MapKit arm" }
    // S187 — the open arm pairs its variants through open-day.json, never through a pass-1 replay.
    require(replay == null || !armRailsFor(ModelRoute.APPLE, arm)!!.agenticOpen) { "--replay-plans is not for the agentic-open arm" }
    val pairWith = flags["--pair-with"]?.let(::File)
    require(pairWith == null || anchors != null) { "--pair-with needs --anchors (the paired batch's list)" }
    require(pairWith == null || replay == null) { "--pair-with and --replay-plans both copy the frozen context: use one" }
    // Paired means the same anchors: a replay on a fresh draw would find no record for any of them.
    require(replay == null || anchors != null) { "--replay-plans needs --anchors (the paired batch's list)" }
    Options(
        fmWriter = File(requireNotNull(flags["--fm-writer"]) { "--fm-writer is required" }),
        n = n,
        out = File(requireNotNull(flags["--out"]) { "--out is required" }),
        anchors = anchors,
        arm = arm,
        creditCeiling = ceiling,
        replayPlans = replay,
        pairWith = pairWith,
    )
}

/** S187 — the blobs `--pair-with` copies: the frozen context always, the open arm's shared data when the batch has it. */
internal const val OPEN_DAY_BLOB = "open-day.json"

/**
 * S187 — **pair this arm on [dir]'s frozen fetch** (S186 did it by hand with `cp`, and the review found the open arm's
 * second variant would have re-fetched and re-researched everything). The batch's anchor list must be [anchors] byte for
 * byte; then `itinerary-context.json`, and `open-day.json` when present, are copied into [out]. Null on success.
 */
internal fun pairWithBatch(dir: File, anchors: File, out: File): String? {
    val list = File(dir, ANCHORS_FILE)
    if (!list.isFile || list.readText() != anchors.readText()) return "--pair-with $dir: its $ANCHORS_FILE is not --anchors"
    pairFrozenContext(dir, out)?.let { return it }
    val open = File(dir, OPEN_DAY_BLOB)
    if (!open.isFile) return null
    val held = File(out, OPEN_DAY_BLOB)
    if (held.exists()) return if (held.readText() == open.readText()) null else "$out already holds a different $OPEN_DAY_BLOB"
    open.copyTo(held)
    return null
}

/**
 * S182 review — copy the paired batch's [FROZEN_CONTEXT_FILE] into [out], or the reason it cannot be. Null on success, and
 * on an [out] that already holds the same file (a re-run).
 */
internal fun pairFrozenContext(replayDir: File, out: File): String? {
    val frozen = File(replayDir, FROZEN_CONTEXT_FILE)
    if (!frozen.isFile) return "--replay-plans $replayDir has no $FROZEN_CONTEXT_FILE to pair on"
    val held = File(out, FROZEN_CONTEXT_FILE)
    if (held.exists()) return if (held.readText() == frozen.readText()) null else "$out already holds a different $FROZEN_CONTEXT_FILE"
    out.mkdirs()
    frozen.copyTo(held)
    return null
}

private val RecordJson = Json { ignoreUnknownKeys = true }

/**
 * S182 — **the paired batch's pass 1, per anchor** (`agentic-day-probe` §1d Q4): `opener_cell.agentic` from each game record
 * in [dir]. A record with no agentic cell is refused (it is not an agentic batch), and so is an anchor recorded twice
 * (which plan would replay is then a guess). An anchor the paired batch lost has no record, and replays as NO RECORDED PLAN.
 */
internal fun recordedPlans(recordTexts: List<String>): Map<String, AgenticRecord> {
    val out = mutableMapOf<String, AgenticRecord>()
    for (text in recordTexts) {
        val o = Json.parseToJsonElement(text).jsonObject
        val label = o["anchor_label"]!!.jsonPrimitive.content
        val cell = o["opener_cell"] as? JsonObject
        val agentic = cell?.get("agentic") as? JsonObject
            ?: error("the record for $label has no opener_cell.agentic — not an agentic batch")
        require(label !in out) { "$label is recorded twice" }
        out[label] = RecordJson.decodeFromJsonElement(AgenticRecord.serializer(), agentic)
    }
    return out
}

/**
 * Why this `--out` cannot take this run, or null if it can.
 *
 * A fresh draw must not find an [ANCHORS_FILE]: capture reaches `BATCH_DONE` even on a failed write,
 * so a stale list would replay as a "fresh draw". Existing records are refused either way, because
 * "the records in this directory" is what completion counts and what the review reads.
 */
internal fun refusal(options: Options): String? {
    val held = options.out.listFiles().orEmpty()
    if (held.any(::isRecord)) return "${options.out} already holds game records — use a new --out"
    val present = File(options.out, ANCHORS_FILE)
    if (options.anchors == null) {
        return if (present.exists()) "${options.out} already holds $ANCHORS_FILE and this is a fresh draw" else null
    }
    if (!options.anchors.isFile) return "--anchors: no such file ${options.anchors}"
    if (present.exists() && present.readText() != options.anchors.readText()) {
        return "${options.out} already holds a different $ANCHORS_FILE"
    }
    return null
}

internal data class Completion(val missing: List<String>, val clueless: List<String>)

/**
 * What was WRITTEN against what was captured (S128) — `runLadders` reaches `BATCH_DONE` through
 * per-game failures. And a written record is not a whole game: a clue that throws is caught per
 * attempt and the game still finalizes, so a writer lost after the last opener leaves [clueless].
 */
internal fun completion(anchorLabels: List<String>, recordTexts: List<String>): Completion {
    val records = recordTexts.map { Json.parseToJsonElement(it).jsonObject }
    fun label(record: JsonObject) = record["anchor_label"]!!.jsonPrimitive.content
    val unclaimed = records.map(::label).toMutableList()
    return Completion(
        missing = anchorLabels.filterNot(unclaimed::remove),
        clueless = records.filter { record ->
            record["clue_reveals"]!!.jsonArray.none { !it.jsonObject["text"]?.jsonPrimitive?.contentOrNull.isNullOrBlank() }
        }.map(::label),
    )
}

/** Anchors the random picker did not draw: it falls back to the curated list on a failed fetch and sets no `resolvedTitle`. */
internal fun notDrawn(anchors: List<Anchor>): List<String> = anchors.filter { it.resolvedTitle == null }.map { it.label }

private fun isRecord(file: File) = file.name.startsWith("game-") && file.name.endsWith(".json")

private fun readAnchors(text: String): List<Anchor> =
    BatchJson.decodeFromString(ListSerializer(Anchor.serializer()), text)

private fun gitCommit(): String? {
    val git = ProcessBuilder("git", "rev-parse", "--short", "HEAD").redirectErrorStream(true).start()
    val output = git.inputStream.bufferedReader().readText().trim()
    return output.takeIf { git.waitFor() == 0 }
}

/** The phase the session settled in, or null if it did not settle within [minutes]. */
private fun awaitSettled(session: GameSession, minutes: Long): Phase? = runBlocking {
    withTimeoutOrNull(minutes * 60_000L) {
        while (session.state.value.phase != Phase.BATCH_DONE && session.state.value.phase != Phase.ERROR) delay(500)
        session.state.value.phase
    }
}

private fun generate(options: Options): Int {
    refusal(options)?.let { System.err.println("wend-gen: refused — $it"); return EXIT_REFUSED }
    val commit = gitCommit()
        ?: run { System.err.println("wend-gen: refused — not in a git checkout, so the records could not name their commit"); return EXIT_REFUSED }

    // The app's arm unless `--arm` names another, explicitly: `buildGameSession` still defaults to BASELINE (S119/S121/S137).
    // S162 — the writer is Apple (`--writer apple` is the only one), so the route is Apple.
    val rails = armRailsFor(ModelRoute.APPLE, options.arm)!!
    // S179 — the agentic arm's search key, checked before anything is spent: without it every game would end as a
    // harness fault. Set or not set only; the key is never printed.
    if (rails.agenticDay && System.getenv("TAVILY_API_KEY").isNullOrBlank()) {
        System.err.println("wend-gen: refused — the agentic arm needs TAVILY_API_KEY in the environment (source ~/.zshrc)")
        return EXIT_REFUSED
    }
    val plans = options.replayPlans?.let { dir ->
        runCatching { recordedPlans(dir.listFiles().orEmpty().filter(::isRecord).sortedBy { it.name }.map { it.readText() }) }
            .getOrElse { System.err.println("wend-gen: refused — --replay-plans $dir: ${it.message}"); return EXIT_REFUSED }
            .also { if (it.isEmpty()) { System.err.println("wend-gen: refused — --replay-plans $dir holds no game records"); return EXIT_REFUSED } }
    }
    // S182 review — the paired batch's FROZEN CONTEXT comes with its plans: the place-matched replay reads it from this
    // run's own --out, so without it the research arm would fetch its weather, pins and date live while pass 1 replays the
    // recorded ones, and the pair would measure drift (matched on one axis is not matched, S112).
    options.replayPlans?.let { dir ->
        pairFrozenContext(dir, options.out)?.let { System.err.println("wend-gen: refused — $it"); return EXIT_REFUSED }
    }
    options.pairWith?.let { dir ->
        pairWithBatch(dir, options.anchors!!, options.out)?.let { System.err.println("wend-gen: refused — $it"); return EXIT_REFUSED }
        println("paired with $dir: frozen context${if (File(dir, OPEN_DAY_BLOB).isFile) " + open-day data" else ""} copied")
    }
    val narrator = runCatching { FmWriterNarrator(options.fmWriter, rails, options.creditCeiling) }.getOrElse {
        System.err.println("wend-gen: refused — fm-writer at ${options.fmWriter}: ${it.message}")
        return EXIT_REFUSED
    }
    println("writer: ${narrator.modelName} — ${narrator.backend}")
    println("arm: ${options.arm ?: "default"}")
    if (rails.agenticDay && rails.agenticOpen) {
        println("planner: agentic-open, picker ${rails.openPicker?.name?.lowercase()}; sights near-pins at 5 km; food research bounded by OSM; credit ceiling ${options.creditCeiling}")
    } else if (rails.agenticDay && rails.agenticList) {
        println("planner: MapKit list (10 sights + 6 eats), tools none; detail Wikipedia then web; credit ceiling ${options.creditCeiling}")
    } else if (rails.agenticDay) println("planner: tools web, cap 8 (pass 1 through fm-writer); credit ceiling ${options.creditCeiling}")
    if (rails.agenticResearch) println("research: one session per stop, web_search + fetch, cap 8")
    if (plans != null) println("pass 1: REPLAYED from ${options.replayPlans} (${plans.size} recorded plans)")
    println("git_commit: $commit")

    val sink = FileRecordSink(options.out)
    fun session() = buildGameSession(
        narrator = narrator, appScope = defaultAppScope(), recorder = sink, gitCommit = commit, armRails = rails,
        dayPlanner = narrator.takeIf { rails.agenticDay },
        // S187 — the open arm's food research runs through the same research session.
        stopResearcher = narrator.takeIf { rails.agenticDay && (rails.agenticResearch || rails.agenticOpen) },
        planReplay = plans?.let { p -> { label: String -> p[label] } },
        placeHarness = narrator.takeIf { rails.agenticDay && rails.agenticList },
    )

    if (options.anchors != null) {
        runCatching { readAnchors(options.anchors.readText()) }.onFailure {
            System.err.println("wend-gen: refused — ${options.anchors} is not an anchor list: ${it.message}")
            return EXIT_REFUSED
        }
        if (!sink.writeBlob(ANCHORS_FILE, options.anchors.readText())) {
            System.err.println("wend-gen: could not write $ANCHORS_FILE to ${options.out}")
            return EXIT_INCOMPLETE
        }
        if (options.n != null) println("replaying ${options.anchors}; --n ignored")
    } else {
        val n = options.n!!
        val capture = session()
        capture.captureAnchors(n)
        val phase = awaitSettled(capture, n * MINUTES_PER_GAME)
        println("capture: ${phase ?: "TIMED OUT"} — ${capture.state.value.loadingDetail}")
        if (phase != Phase.BATCH_DONE || sink.readBlob(ANCHORS_FILE) == null) {
            System.err.println("wend-gen: capture did not write $ANCHORS_FILE")
            return EXIT_INCOMPLETE
        }
        val curated = notDrawn(readAnchors(sink.readBlob(ANCHORS_FILE)!!))
        if (curated.isNotEmpty()) {
            curated.forEach { println("NOT DRAWN: $it") }
            System.err.println("wend-gen: the draw fell back to the curated list — run again on a new --out")
            return EXIT_INCOMPLETE
        }
    }

    val labels = readAnchors(sink.readBlob(ANCHORS_FILE)!!).map { it.label }
    println("anchors: ${labels.size}${options.n?.let { " of $it requested" }.orEmpty()}")

    val session = session()
    session.generateCapturedLadders()
    val phase = awaitSettled(session, maxOf(options.n ?: 0, labels.size) * MINUTES_PER_GAME)
    println("generate: ${phase ?: "TIMED OUT"} — ${session.state.value.loadingDetail}")

    val records = options.out.listFiles().orEmpty().filter(::isRecord).sortedBy { it.name }
    val done = completion(labels, records.map { it.readText() })
    records.forEach { println("wrote ${it.path}") }
    println("records: ${records.size} of ${labels.size} anchors")
    done.missing.forEach { println("MISSING: $it") }
    done.clueless.forEach { println("NO CLUES: $it") }

    // Only on a settled batch: after a timeout a game may still be holding the writer.
    if (rails.agenticDay) println("search credits spent: ${narrator.creditsSpent} (ceiling ${options.creditCeiling})")
    if (phase == Phase.BATCH_DONE) narrator.close()
    return if (phase == Phase.BATCH_DONE && done.missing.isEmpty() && done.clueless.isEmpty()) EXIT_OK else EXIT_INCOMPLETE
}

fun main(args: Array<String>) {
    // S181 — spike A's pass-1-only runner (PlanSpike.kt), a subcommand so it shares the install.
    if (args.firstOrNull() == "plan-spike") exitProcess(planSpikeMain(args.drop(1)))
    // S183 — the §1h hit counter over records already written.
    if (args.firstOrNull() == "hit-count") exitProcess(hitCountMain(args.drop(1)))
    // S183 — the planned stops' distances (a row, never a gate).
    if (args.firstOrNull() == "stop-distance") exitProcess(stopDistanceMain(args.drop(1)))
    // S187 — the coverage half's answers: land pins to their nearest settlements (`agentic-open` decision 1).
    if (args.firstOrNull() == "settle-pins") exitProcess(settlePinsMain(args.drop(1)))
    // S188 — pin variety: the centred anchor list, and step 0's no-model probe of what each arm would be fed.
    if (args.firstOrNull() == "vary-pins") exitProcess(varyPinsMain(args.drop(1)))
    if (args.firstOrNull() == "pin-probe") exitProcess(pinProbeMain(args.drop(1)))
    val options = parseOptions(args).getOrElse {
        System.err.println("wend-gen: ${it.message}\n$USAGE")
        exitProcess(EXIT_REFUSED)
    }
    // Always through exitProcess: the app scope and OkHttp's threads would keep the JVM alive.
    exitProcess(
        runCatching { generate(options) }.getOrElse {
            System.err.println("wend-gen: failed — $it")
            EXIT_INCOMPLETE
        },
    )
}
