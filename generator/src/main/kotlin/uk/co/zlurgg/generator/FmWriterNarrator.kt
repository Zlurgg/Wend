package uk.co.zlurgg.generator

import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put
import uk.co.zlurgg.game.ArmRails
import uk.co.zlurgg.game.DayPlanner
import uk.co.zlurgg.game.HARNESS_FAULT
import uk.co.zlurgg.game.HarnessOutcome
import uk.co.zlurgg.game.HarnessRequest
import uk.co.zlurgg.game.PlaceHarness
import uk.co.zlurgg.game.PlannedStop
import uk.co.zlurgg.game.PlannerOutcome
import uk.co.zlurgg.game.PlannerRequest
import uk.co.zlurgg.game.PlannerToolCall
import uk.co.zlurgg.game.ResearchOutcome
import uk.co.zlurgg.game.ResearchRequest
import uk.co.zlurgg.game.StopResearcher
import uk.co.zlurgg.game.TASK_RESEARCH
import uk.co.zlurgg.game.SAMPLING_NUCLEUS_P
import uk.co.zlurgg.game.SAMPLING_TOP_K
import uk.co.zlurgg.game.SamplingMode
import uk.co.zlurgg.narrator.NarratorBudgets
import uk.co.zlurgg.narrator.NarratorResult
import uk.co.zlurgg.narrator.PlaceNarrator

/**
 * S137 — F7's writer: `tools/fm-writer` as a [PlaceNarrator]. **The JVM twin of `AppleNarrator`** —
 * the decoder comes from the arm exactly as `OpenerView.swift` builds it (sampled, temperature,
 * nucleus-or-top-k), the caps from [NarratorBudgets] exactly as `AppleNarrator` passes them.
 * Promoted from `jvmTest` at S139: this is the generator's one writer (`--writer apple`).
 */
class FmWriterNarrator(
    binary: File,
    private val rails: ArmRails,
    /**
     * S182 — **the batch's search-credit ceiling** (`agentic-day-probe` §1d Q2, §1f): once the planner and research calls
     * this process has made have spent this many credits, every further one comes back a HARNESS FAULT without being
     * sent, so the batch stops. Null = no ceiling (the writer path never spends). The check is BEFORE each call, so the
     * session that crosses it runs to its end: the overrun is that session's searches, and the cap is text, not a stop
     * (1 of 64 S181 plans ran 64 calls past it), so the overrun is not bounded by the cap. Set the ceiling with headroom.
     */
    creditCeiling: Int? = null,
) : PlaceNarrator, DayPlanner, StopResearcher, PlaceHarness {

    private val meter = CreditMeter(creditCeiling)

    /** S182 — credits spent through this process so far (pass 1 and research). */
    val creditsSpent: Int get() = meter.spent

    private val os: String = ProcessBuilder(binary.path, "--info").start().inputStream.bufferedReader().readText().trim()
    init {
        // `--info` is the one place an unavailable model says so; the writer process would only exit 2.
        check(os.startsWith("AVAILABLE")) { "fm-writer --info: $os" }
    }
    private val process = ProcessBuilder(binary.path).redirectError(ProcessBuilder.Redirect.INHERIT).start()
    private val toWriter = process.outputStream.bufferedWriter()
    private val fromWriter = process.inputStream.bufferedReader()
    private val lock = Mutex()

    override val backend = "Apple on-device (FoundationModels) — HOST process tools/fm-writer, $os"
    override val modelName = "Apple SystemLanguageModel.default"
    override val modelVersion = "UNVERIFIED — no version exposed by SystemLanguageModel; the host macOS asset"

    override suspend fun opener(system: String, user: String, seed: Int) =
        generate(system, user, seed, NarratorBudgets.headroomCap(system.length + user.length))
    override suspend fun verdict(system: String, user: String, seed: Int) =
        generate(system, user, seed, NarratorBudgets.VERDICT_MAX_TOKENS)
    override suspend fun clue(system: String, user: String, seed: Int) =
        generate(system, user, seed, NarratorBudgets.CLUE_MAX_TOKENS)

    /** The writer's request: the caller's prompt and cap, the decoder from the arm (`AppleNarrator`'s twin). */
    private fun request(system: String, user: String, seed: Int, maxTokens: Int, extra: JsonObject? = null) = buildJsonObject {
        put("system", system); put("user", user); put("seed", seed.toLong()); put("max_tokens", maxTokens)
        put("temperature", rails.temperature)
        when {
            !rails.sampled -> put("sampling", "greedy")
            rails.samplingMode == SamplingMode.NUCLEUS -> { put("sampling", "nucleus"); put("top_p", SAMPLING_NUCLEUS_P) }
            else -> { put("sampling", "top_k"); put("top_k", SAMPLING_TOP_K) }
        }
        extra?.let { put("planner", it) }
    }

    /** One request, one response line. */
    private suspend fun call(req: JsonObject): JsonObject = lock.withLock {
        withContext(Dispatchers.IO) {
            toWriter.write(req.toString()); toWriter.newLine(); toWriter.flush()
            val line = fromWriter.readLine() ?: error("fm-writer exited (code ${runCatching { process.exitValue() }.getOrNull()})")
            Json.parseToJsonElement(line).jsonObject
        }
    }

    /**
     * S179 — **the agentic arm's pass 1** (`agentic-day-probe` §1b): a `planner` request to `fm-writer`, whose tools and
     * `DayOut` schema are defined there. The decoder is the arm's, as the S177/S178 spikes ran it. A named error comes
     * back as [PlannerOutcome.error] with every call still recorded; it is never thrown, so the game can keep them.
     */
    override suspend fun plan(request: PlannerRequest): PlannerOutcome {
        val planner = buildJsonObject {
            put("lat", request.lat); put("lng", request.lng); put("cap", request.cap)
            put("read_chars", request.readChars); put("snippet_chars", request.snippetChars)
            put("weather_text", request.weatherText); put("where_text", request.whereText)
            put("tools", request.tools); put("stops", request.stops); put("replay", replayJson(request.replay))
        }
        meter.fault()?.let { return PlannerOutcome(stops = null, error = it, calls = emptyList()) }
        val resp = call(request(request.system, request.user, request.seed, request.maxTokens, planner))
        val outcome = checkTaskEcho("plan", checkStopsEcho(request.stops, plannerOutcome(resp), resp), resp)
        meter.add(outcome.searchCredits)
        return outcome
    }

    /**
     * S182 — **one research session** (`agentic-day-probe` §1d Q2): a `planner` request with `task: research`, so the
     * session gets `web_search` + `fetch` and returns `ResearchNotes`. The caller owns both prompt lines.
     */
    override suspend fun research(request: ResearchRequest): ResearchOutcome {
        val planner = buildJsonObject {
            put("task", TASK_RESEARCH); put("lat", 0.0); put("lng", 0.0); put("cap", request.cap)
            put("read_chars", request.readChars); put("snippet_chars", request.snippetChars)
            put("weather_text", JsonNull); put("where_text", JsonNull); put("replay", replayJson(request.replay))
        }
        meter.fault()?.let { return ResearchOutcome(notes = null, error = it, calls = emptyList()) }
        val resp = call(request(request.system, request.user, request.seed, request.maxTokens, planner))
        val outcome = researchOutcome(resp)
        meter.add(outcome.searchCredits)
        return outcome
    }

    /**
     * S186 — **one harness call** (the MapKit arm, `ListDay.kt`): a fetch with no generation. A `web_search` checks the batch's
     * credit ceiling first, as pass 1 and research do; MapKit and Wikipedia spend none.
     */
    override suspend fun call(request: HarnessRequest): HarnessOutcome {
        if (request.call == "web_search") {
            meter.fault()?.let { return HarnessOutcome(PlannerToolCall(request.call, "{}", ""), it) }
        }
        val req = buildJsonObject { put("harness", PlannerJson.encodeToJsonElement(HarnessRequest.serializer(), request)) }
        return harnessOutcome(call(req)).also { o -> meter.add(o.call.credits ?: 0) }
    }

    private suspend fun generate(system: String, user: String, seed: Int, maxTokens: Int): NarratorResult =
        call(request(system, user, seed, maxTokens)).let { resp ->
            val ms = resp["duration_ms"]!!.jsonPrimitive.long
            // Named, never folded into a blank text: a refusal and a context overflow are
            // different findings (AppleNarrator.describe).
            resp["error"]?.jsonPrimitive?.content?.let { throw IllegalStateException("fm-writer: $it") }
            NarratorResult(text = resp["text"]!!.jsonPrimitive.content, durationMs = ms, tokensPerSec = -1.0)
        }

    override fun cancel() {}

    fun close() { toWriter.close(); process.waitFor() }
}

private val PlannerJson = Json { ignoreUnknownKeys = true; explicitNulls = false }

/**
 * S186 — an `fm-writer` harness response as a [HarnessOutcome]: the call verbatim, and its HARNESS FAULT (`error`) if any. A
 * response with no `harness` object came from a binary older than S186, which read the line as a bad writer request: a
 * HARNESS FAULT, so the batch stops rather than planning from an empty list.
 */
internal fun harnessOutcome(resp: JsonObject): HarnessOutcome {
    val error = (resp["error"] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull
    val h = resp["harness"] as? JsonObject
        ?: return HarnessOutcome(PlannerToolCall("?", "{}", ""), "$HARNESS_FAULT — fm-writer answered no harness call (${error ?: "a binary older than S186"})")
    return HarnessOutcome(PlannerJson.decodeFromJsonElement(PlannerToolCall.serializer(), h), error)
}

/**
 * S182 — the batch's search-credit ceiling as a meter: [fault] is checked BEFORE each planner or research call, so once
 * [spent] reaches the ceiling every further call is a HARNESS FAULT and is never sent. Null ceiling = never faults.
 */
internal class CreditMeter(private val ceiling: Int?) {
    var spent: Int = 0
        private set
    fun add(credits: Int) { spent += credits }
    fun fault(): String? = ceiling?.takeIf { spent >= it }?.let { "$HARNESS_FAULT — the batch's credit ceiling ($it) is spent ($spent)" }
}

/** S182 — a replay transcript as `fm-writer` takes it (its `ToolCall`), or JSON null for a live session. */
internal fun replayJson(calls: List<PlannerToolCall>?) =
    calls?.let { PlannerJson.encodeToJsonElement(ListSerializer(PlannerToolCall.serializer()), it) } ?: JsonNull

/**
 * S182 — the binary must say which TASK it ran (S181's echo rule): a binary older than S182 drops `task` and plans a day,
 * whose `DayOut` would read as notes that did not parse, or worse, as a plan. A missing or different echo is a HARNESS FAULT.
 */
internal fun checkTaskEcho(sent: String, outcome: PlannerOutcome, resp: JsonObject): PlannerOutcome {
    val rec = resp["planner"] as? JsonObject ?: return outcome
    val echo = rec["task"]?.jsonPrimitive?.contentOrNull
    if (echo == sent) return outcome
    return outcome.copy(stops = null, error = "$HARNESS_FAULT — fm-writer ran task=${echo ?: "(no echo: a binary older than S182)"}, asked $sent")
}

/**
 * S182 — an `fm-writer` research response as a [ResearchOutcome]: the notes from the sorted-key `text`, or the named
 * error, every call either way. The task echo is checked here: anything but `research` is a HARNESS FAULT.
 */
internal fun researchOutcome(resp: JsonObject): ResearchOutcome {
    val p = plannerOutcome(resp)   // calls, credits, tokens and the error, read the same way as pass 1's
    val echo = (resp["planner"] as? JsonObject)?.get("task")?.jsonPrimitive?.contentOrNull
    val text = p.rawText
    var error = (resp["error"] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull
    if (resp["planner"] is JsonObject && echo != TASK_RESEARCH) {
        error = "$HARNESS_FAULT — fm-writer ran task=${echo ?: "(no echo: a binary older than S182)"}, asked $TASK_RESEARCH"
    }
    val notes = if (error != null) null else text?.let {
        runCatching { PlannerJson.parseToJsonElement(it).jsonObject["notes"]!!.jsonPrimitive.content }
            .getOrElse { e -> error = "NOTES DID NOT PARSE — ${e.message}"; null }
    }
    return ResearchOutcome(
        notes = notes, error = error, calls = p.calls, searchCredits = p.searchCredits,
        transcriptTokens = p.transcriptTokens, contextSize = p.contextSize, replayMisses = p.replayMisses,
        durationMs = p.durationMs, rawText = text,
    )
}

/**
 * S179 — an `fm-writer` planner response as a [PlannerOutcome]: the plan from the sorted-key `text`, or the named
 * `error`, and `planner.calls` verbatim either way. A plan that does not parse is an error named as such, never a
 * silent empty plan.
 */
/**
 * S181 — the binary must say which schema it ran. A stale `fm-writer` ignores `stops` (Swift's Decodable drops unknown keys) and
 * decodes `.count(3)`, which is how spike A's first open half came back 16 of 16 three-stop. A missing or different echo is a
 * HARNESS FAULT, so it ends the batch rather than reading as the model's choice. A request that never reached the planner
 * (no `planner` object) keeps its own error.
 */
internal fun checkStopsEcho(sent: String, outcome: PlannerOutcome, resp: JsonObject): PlannerOutcome {
    val rec = resp["planner"] as? JsonObject ?: return outcome
    val echo = rec["stops"]?.jsonPrimitive?.contentOrNull
    if (echo == sent) return outcome
    return outcome.copy(stops = null, error = "$HARNESS_FAULT — fm-writer ran stops=${echo ?: "(no echo: a binary older than S181)"}, asked $sent")
}

internal fun plannerOutcome(resp: JsonObject): PlannerOutcome {
    val rec = resp["planner"] as? JsonObject
    val calls = rec?.get("calls")?.let { PlannerJson.decodeFromJsonElement(ListSerializer(PlannerToolCall.serializer()), it) }.orEmpty()
    val text = (resp["text"] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull
    var error = (resp["error"] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull
    val stops = text?.let {
        runCatching {
            PlannerJson.parseToJsonElement(it).jsonObject["stops"]!!.jsonArray.map { s ->
                PlannerJson.decodeFromJsonElement(PlannedStop.serializer(), s)
            }
        }.getOrElse { e -> error = error ?: "PLAN DID NOT PARSE — ${e.message}"; null }
    }
    return PlannerOutcome(
        stops = stops,
        error = error,
        calls = calls,
        searchCredits = rec?.get("search_credits")?.jsonPrimitive?.intOrNull ?: 0,
        transcriptTokens = rec?.get("transcript_tokens")?.jsonPrimitive?.intOrNull,
        contextSize = rec?.get("context_size")?.jsonPrimitive?.intOrNull,
        replayMisses = rec?.get("replay_misses")?.jsonPrimitive?.intOrNull ?: 0,
        durationMs = resp["duration_ms"]?.jsonPrimitive?.long ?: 0,
        rawText = text,
    )
}
