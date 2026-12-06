package uk.co.zlurgg.generator

import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put
import uk.co.zlurgg.game.ArmRails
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
class FmWriterNarrator(binary: File, private val rails: ArmRails) : PlaceNarrator {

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

    private suspend fun generate(system: String, user: String, seed: Int, maxTokens: Int): NarratorResult =
        lock.withLock {
            withContext(Dispatchers.IO) {
                val req = buildJsonObject {
                    put("system", system); put("user", user); put("seed", seed.toLong()); put("max_tokens", maxTokens)
                    put("temperature", rails.temperature)
                    when {
                        !rails.sampled -> put("sampling", "greedy")
                        rails.samplingMode == SamplingMode.NUCLEUS -> { put("sampling", "nucleus"); put("top_p", SAMPLING_NUCLEUS_P) }
                        else -> { put("sampling", "top_k"); put("top_k", SAMPLING_TOP_K) }
                    }
                }
                toWriter.write(req.toString()); toWriter.newLine(); toWriter.flush()
                val line = fromWriter.readLine() ?: error("fm-writer exited (code ${runCatching { process.exitValue() }.getOrNull()})")
                val resp = Json.parseToJsonElement(line).jsonObject
                val ms = resp["duration_ms"]!!.jsonPrimitive.long
                // Named, never folded into a blank text: a refusal and a context overflow are
                // different findings (AppleNarrator.describe).
                resp["error"]?.jsonPrimitive?.content?.let { throw IllegalStateException("fm-writer: $it") }
                NarratorResult(text = resp["text"]!!.jsonPrimitive.content, durationMs = ms, tokensPerSec = -1.0)
            }
        }

    override fun cancel() {}

    fun close() { toWriter.close(); process.waitFor() }
}
