package uk.co.zlurgg.narrator

import android.util.Log
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.prompt.Candidate
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * S110 — [PlaceNarrator] over the PLATFORM model: Gemini Nano through AICore, via ML Kit's GenAI
 * Prompt API. The second implementation of the seam S75 built so the generator could swap.
 *
 * **This is an ARM, not a replacement.** [BonsaiNarrator] stays in the build because it is the
 * baseline this is measured against; a session that deleted it could not answer the question the
 * arm exists to ask.
 *
 * **The scaffolds are NOT ported.** Thirty sessions of compensation rails exist because Bonsai does
 * things a stronger model may not do at all, and carrying them across hides exactly what this is
 * being run to measure ([[feedback-subtract-dont-port-for-new-model]]). Rails come off one at a
 * time, and the read is what changes when each one goes ([[feedback-removal-establishes-cause]]).
 *
 * ### What does not map, and it is a confound in every comparison
 *
 * Read off the 1.0.0-beta2 ARTIFACT, not the documentation — the published docs describe a newer
 * version and two things they show do not exist here (S110, and it is the S104 lesson again: verify
 * against the thing you are compiling, not against a page about it).
 *
 * 1. **The sampler cannot be matched.** Bonsai's is LOCKED at `temp 0.5 / top_p 0.9 / top_k 20 /
 *    min_p 0`, and every scaffold S70–S79 was tuned at exactly those values. The builder offers
 *    `temperature`, `topK`, `seed`, `candidateCount`, `maxOutputTokens` — **no `top_p`, no `min_p`.**
 * 2. **THERE IS NO SYSTEM-INSTRUCTION CHANNEL.** `SystemInstruction` is documented but absent from
 *    beta2; the builder takes a single `TextPart`. So the system prompt is CONCATENATED into the one
 *    prompt here, where Bonsai gets a real system role through llama.cpp's chat template. That is a
 *    structural difference between the arms, not a formatting detail, and it is the first thing to
 *    suspect if this arm reads worse. `PromptPrefix` is the candidate fix and is measurable
 *    separately — it would also cache the prefix, which is where Bonsai spends 82–88% of wall clock.
 *
 * The arms therefore differ by sampler AND by prompt structure as well as by model. No amount of
 * care here removes that; it belongs in the write-up.
 *
 * ### The version is the point
 *
 * AICore updates Nano on Google's schedule, so **an unpinnable model is an unpinnable baseline**
 * (S109 §C). [modelVersion] is read from the model itself on first use and recorded, because a
 * generator that changed silently is the failure this whole arm is about.
 */
class NanoNarrator(
    private val model: GenerativeModel = Generation.getClient(),
) : PlaceNarrator {

    // One in-flight generation at a time — the same reason BonsaiNarrator serialises: the game can
    // issue an opener attempt and a verdict close together, and neither narrator is the right place
    // to discover whether the backend is re-entrant.
    private val generateMutex = Mutex()
    private val readyMutex = Mutex()

    @Volatile
    override var backend: String = "none"
        private set

    override val modelName: String = "Gemini Nano (ML Kit Prompt $ML_KIT_ARTIFACT)"

    /** The generator's own version string, from [GenerativeModel.getBaseModelName]. Null until ready. */
    @Volatile
    override var modelVersion: String? = null
        private set

    /** The model's real context limit, read rather than assumed from documentation. -1 until ready. */
    @Volatile
    var tokenLimit: Int = -1
        private set

    /**
     * Whether implicit caching is on. Null until ready.
     *
     * Recorded because it decides whether the seed check MEANS anything: with caching live, a second
     * identical prompt can be answered without generating, and the reproduction check must drop the
     * caches first or it measures the cache.
     */
    @Volatile
    var cachingAvailable: Boolean? = null
        private set

    /** The last generation's `finishReason` — [Candidate.FinishReason] STOP / MAX_TOKENS / OTHER. */
    @Volatile
    var lastFinishReason: Int? = null
        private set

    @Volatile
    private var ready = false

    val isReady: Boolean get() = ready

    /**
     * Resolve the model's availability and, if it is merely downloadable, wait for the download.
     *
     * **`UNAVAILABLE` is a RESULT, not a bug to route around** — it means this device cannot host the
     * arm despite advertising AICore, and that is a finding worth recording rather than retrying.
     */
    suspend fun ensureReady(): Readiness = readyMutex.withLock {
        if (ready) return@withLock Readiness.Ready(backend)

        // checkStatus THROWS on a device where the feature is not provisioned — it does not return
        // UNAVAILABLE. S110 read `606-FEATURE_NOT_FOUND: Feature 636 is not available` on a handset
        // whose AICore package is installed, enabled, and declaring AICORE_QC_SM8650. The documented
        // four-state enum does not cover "present but not provisioned", so the exception IS the
        // fifth state and has to be caught here or the finding arrives as a stack trace.
        val status = try {
            model.checkStatus()
        } catch (e: GenAiException) {
            Log.w(TAG, "checkStatus failed: code=${e.errorCode} ${e.message}")
            return@withLock Readiness.Unsupported(e.errorCode, e.message ?: "GenAiException ${e.errorCode}")
        }
        when (status) {
            FeatureStatus.AVAILABLE -> Unit

            FeatureStatus.DOWNLOADABLE, FeatureStatus.DOWNLOADING -> {
                Log.i(TAG, "Gemini Nano not resident (status=$status) — downloading")
                val t0 = System.nanoTime()
                model.download().collect()
                Log.i(TAG, "download finished in ${(System.nanoTime() - t0) / 1_000_000} ms")
            }

            else -> {
                Log.w(TAG, "Gemini Nano UNAVAILABLE on this device (status=$status)")
                return@withLock Readiness.Unavailable(status)
            }
        }

        // Read the identity BEFORE any generation, so the first recorded output already carries the
        // version that produced it. A stamp applied afterwards is a stamp that can be wrong.
        modelVersion = runCatching { model.getBaseModelName() }.getOrNull()
        tokenLimit = runCatching { model.getTokenLimit() }.getOrDefault(-1)
        cachingAvailable = runCatching { model.isCachingFeatureAvailable() }.getOrNull()
        backend = "AICore/GeminiNano ${modelVersion ?: "unknown"}"
        ready = true
        Log.i(TAG, "ready on $backend (token limit $tokenLimit)")
        Readiness.Ready(backend)
    }

    /**
     * Prime the model so the FIRST measured generation is not also paying the load.
     *
     * Bonsai's equivalent cost is explicit and measured (14.9 s of model load on device GPU, S110).
     * Here it is hidden inside the first call, which would otherwise land entirely on whichever
     * surface happened to run first.
     */
    suspend fun warmup() = runCatching { model.warmup() }.onFailure {
        Log.w(TAG, "warmup failed (continuing)", it)
    }

    /**
     * Drop implicit caches.
     *
     * **The seed-reproducibility check is vacuous without this.** Two identical prompts returning
     * identical text proves determinism only if the second one was actually generated; served from
     * an implicit cache it proves caching, and the two are indistinguishable in the output. Call it
     * between the paired runs (S110 pre-registered row 2).
     */
    suspend fun clearCaches() = runCatching { model.clearImplicitCaches() }.onFailure {
        Log.w(TAG, "clearImplicitCaches failed", it)
    }

    override suspend fun opener(system: String, user: String, seed: Int): NarratorResult =
        generate(system, user, seed, BonsaiNarrator.OPENER_MAX_TOKENS)

    override suspend fun verdict(system: String, user: String, seed: Int): NarratorResult =
        generate(system, user, seed, BonsaiNarrator.VERDICT_MAX_TOKENS)

    override suspend fun clue(system: String, user: String, seed: Int): NarratorResult =
        generate(system, user, seed, BonsaiNarrator.CLUE_MAX_TOKENS)

    private suspend fun generate(system: String, user: String, seed: Int, maxTokens: Int): NarratorResult =
        generateMutex.withLock {
            check(ready) { "ensureReady() must succeed before generating" }

            // beta2 has no system-instruction channel, so the two halves are concatenated. The blank
            // line is the only separator available; nothing here marks the boundary as a ROLE the way
            // Bonsai's chat template does.
            val request = generateContentRequest(TextPart("$system\n\n$user")) {
                this.seed = seed
                this.temperature = BonsaiNarrator.TEMP
                this.topK = BonsaiNarrator.TOP_K
                this.maxOutputTokens = maxTokens
                // Best-of-N is a ranker and we only gate failure (S89/S94) — one candidate.
                this.candidateCount = 1
            }

            // The prompt half of the cost, and the only half this API will hand over. It is a
            // SEPARATE call, so it is a real cost of measuring — not free instrumentation.
            val promptTokens = runCatching { model.countTokens(request).totalTokens }.getOrDefault(0)

            val started = System.nanoTime()
            val response = try {
                model.generateContent(request)
            } catch (e: GenAiException) {
                // The typed failure. `errorCode` is recorded RAW rather than mapped to a name here:
                // this is an unread instrument (S102/S103), and two of the codes it can return —
                // BACKGROUND_USE_BLOCKED and PER_APP_BATTERY_USE_QUOTA_EXCEEDED — are constraints on
                // the run-store design, not transport noise. Losing which one fired loses the finding.
                Log.w(TAG, "GenAiException code=${e.errorCode} after ${(System.nanoTime() - started) / 1_000_000} ms", e)
                throw NanoGenerationException("$REFUSAL_PREFIX GenAiException code=${e.errorCode}: ${e.message}", e)
            } catch (t: Throwable) {
                Log.w(TAG, "generation failed after ${(System.nanoTime() - started) / 1_000_000} ms", t)
                throw NanoGenerationException("$REFUSAL_PREFIX ${t::class.simpleName}: ${t.message}", t)
            }
            val durationMs = (System.nanoTime() - started) / 1_000_000

            val candidate = response.candidates.firstOrNull()
            val finishReason = candidate?.finishReason
            lastFinishReason = finishReason
            // STOP / MAX_TOKENS / OTHER are the only three values, and NONE of them names a safety
            // stop — so a guardrail refusal is not directly observable and shows up as OTHER, as an
            // exception, or as empty text. Logged every time so the refusal row has a denominator
            // rather than only the cases that failed loudly (S106: check a control is EXERCISED).
            Log.i(TAG, "finish_reason=$finishReason len=${candidate?.text?.length ?: 0} in $durationMs ms")

            val text = candidate?.text.orEmpty()
            // An empty candidate is the OTHER shape a refusal takes — no exception, no words. It must
            // not reach the game as a successful generation of nothing.
            if (text.isBlank()) {
                throw NanoGenerationException(
                    "$REFUSAL_PREFIX empty candidate (finish_reason=$finishReason, ${response.candidates.size} returned)",
                )
            }

            NarratorResult(
                text = text.trim(),
                durationMs = durationMs,
                // The API reports no decode rate and no generated-token count, so these stay unknown
                // rather than being computed from a character-count guess. -1 is the seam's own
                // "unknown" (PlaceNarrator), and 0 genTokens is what a backend that cannot say looks
                // like — do NOT let a derived figure sit in a field the corpus reads as measured.
                tokensPerSec = -1.0,
                promptTokens = promptTokens,
                promptMs = 0.0,
                genTokens = 0,
            )
        }

    /**
     * Not honourable mid-generation, same as [BonsaiNarrator]: the suspend call runs to completion
     * inside the ML Kit client. Coroutine cancellation abandons the result; the work is still spent.
     */
    override fun cancel() = Unit

    fun close() {
        runCatching { model.close() }
        ready = false
        backend = "none"
    }

    sealed interface Readiness {
        data class Ready(val backend: String) : Readiness

        /** `checkStatus` answered, and the answer was no. */
        data class Unavailable(val status: Int) : Readiness

        /**
         * `checkStatus` could not answer at all — the feature is not provisioned on this device.
         *
         * Distinct from [Unavailable] on purpose: that one means the API worked and said no, this one
         * means the API is not there to ask. A device can be in this state while advertising AICore.
         */
        data class Unsupported(val errorCode: Int, val detail: String) : Readiness
    }

    companion object {
        private const val TAG = "NanoNarrator"

        /**
         * Pinned in the NAME because the artifact and the model move independently: this string is
         * what the API surface came from, [modelVersion] is what generated the text. S110 found the
         * published docs describing a newer artifact than this one, so the version that was compiled
         * against is part of the finding.
         */
        const val ML_KIT_ARTIFACT = "1.0.0-beta2"

        /** Marks a generation that produced no usable text — a guardrail refusal or an empty candidate. */
        const val REFUSAL_PREFIX = "NANO_NO_OUTPUT:"
    }
}

/** A generation that produced no usable text. Carries [NanoNarrator.REFUSAL_PREFIX] in its message. */
class NanoGenerationException(message: String, cause: Throwable? = null) : Exception(message, cause)
