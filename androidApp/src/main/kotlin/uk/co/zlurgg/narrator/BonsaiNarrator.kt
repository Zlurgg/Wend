package uk.co.zlurgg.narrator

import android.content.Context
import android.util.Log
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import uk.co.zlurgg.bonsai.BonsaiLlama
import uk.co.zlurgg.bonsai.BonsaiStaging

/**
 * S80 Phase 0 — [PlaceNarrator] over the S73/S74 llama.cpp JNI (Bonsai-4B-Q1_0, 572 MB).
 *
 * GPU-first with CPU fallback — the [uk.co.zlurgg.harness.GemmaEngine] shape, and the design the
 * S74 measurement settled: on a SD8 Gen 3 the Adreno OpenCL tier ran 15.14 tok/s against 5.27 on
 * the same session's CPU (2.87x), with prefill ~18x faster. CPU is a correctness safety net, not a
 * usable tier — an opener is ~25 s on GPU and ~85 s on CPU.
 *
 * **The failure to watch for is silent.** If the OpenCL device does not register, this loads on CPU
 * and everything still works, three times slower. [backend] is logged at load and recorded in every
 * session record so the tier is one glance rather than a logcat hunt — the same lesson as
 * GemmaEngine's S14b backend log.
 *
 * The sampler is LOCKED at temp 0.5 / top_p 0.9 / top_k 20 / min_p 0. Every Bonsai scaffold from
 * S70 (v4) through S79 (v9) was tuned at exactly these values host-side; changing them invalidates
 * the tuning, and the app's old 0.8 default was an E2B sweep result that does not transfer.
 */
class BonsaiNarrator(
    private val llama: BonsaiLlama = BonsaiLlama(),
) : PlaceNarrator {

    // llama.cpp holds one context; two concurrent nativeGenerate calls on it are not safe. The
    // game can issue an opener attempt and a verdict close together (Play-again over a still-
    // draining prefetch), so serialise here rather than relying on the caller — the same reason
    // GemmaEngine carries a generateMutex.
    private val generateMutex = Mutex()
    private val loadMutex = Mutex()

    @Volatile
    private var loaded = false

    @Volatile
    override var backend: String = "none"
        private set

    override val modelName: String = uk.co.zlurgg.MODEL_NAME

    // Known only once staged, and the record is written after that. Empty before load is honest.
    @Volatile
    override var modelPath: String = ""
        private set

    val isLoaded: Boolean get() = loaded

    /**
     * Stages the GGUF into app-owned storage, registers the ggml backends, and loads the model on
     * the fastest tier that takes it. Idempotent — [uk.co.zlurgg.WendApplication] loads once at
     * process start and every caller shares it.
     */
    suspend fun load(context: Context) = loadMutex.withLock {
        if (loaded) return@withLock
        val modelPath = BonsaiStaging.ensureStaged(context)
        this.modelPath = modelPath
        llama.init(context.applicationInfo.nativeLibraryDir)

        // Registered ggml devices — read BEFORE the load attempt so a missing OpenCL device is
        // reported as such rather than inferred from a slow generation later.
        val devices = llama.backendInfo()
        Log.i(TAG, "ggml devices: $devices")

        val t0 = System.nanoTime()
        val onGpu = llama.hasGpu() && llama.load(modelPath, nGpuLayers = GPU_ALL_LAYERS)
        if (!onGpu) {
            Log.w(
                TAG,
                "GPU tier unavailable (devices=$devices) — falling back to CPU. Expect ~3x slower " +
                    "generation (S74: 5.27 vs 15.14 tok/s), i.e. ~85 s per opener, not ~25 s.",
            )
            check(llama.load(modelPath, nGpuLayers = 0)) { "Bonsai failed to load on CPU: $modelPath" }
        }
        backend = if (onGpu) "GPU/OpenCL ${gpuName(devices)}" else "CPU"
        loaded = true
        Log.i(TAG, "Bonsai loaded on $backend in ${(System.nanoTime() - t0) / 1_000_000} ms ($modelPath)")
    }

    override suspend fun opener(system: String, user: String, seed: Int): NarratorResult =
        generate(system, user, seed, OPENER_MAX_TOKENS)

    override suspend fun verdict(system: String, user: String, seed: Int): NarratorResult =
        generate(system, user, seed, VERDICT_MAX_TOKENS)

    override suspend fun clue(system: String, user: String, seed: Int): NarratorResult =
        generate(system, user, seed, CLUE_MAX_TOKENS)

    private suspend fun generate(system: String, user: String, seed: Int, maxTokens: Int): NarratorResult =
        generateMutex.withLock {
            check(loaded) { "load() must succeed before generating" }
            val started = System.nanoTime()
            val r = llama.generate(
                system = system,
                user = user,
                temp = TEMP,
                topP = TOP_P,
                topK = TOP_K,
                minP = MIN_P,
                maxTokens = maxTokens,
                seed = seed,
            )
            NarratorResult(
                text = r.text.trim(),
                durationMs = (System.nanoTime() - started) / 1_000_000,
                tokensPerSec = r.tokensPerSec,
                promptTokens = r.promptTokens,
                promptMs = r.promptMs,
                genTokens = r.genTokens,
            )
        }

    /**
     * No-op beyond documentation: the JNI decode loop is one uninterruptible native call, so an
     * in-flight generation cannot be stopped (see [PlaceNarrator.cancel]). The mutex means the next
     * caller waits for it rather than racing it, which is what game-end actually needs.
     */
    override fun cancel() = Unit

    suspend fun close() {
        if (loaded) {
            llama.free()
            loaded = false
            backend = "none"
        }
    }

    private fun gpuName(devices: String): String =
        devices.split(";").firstOrNull { it.contains("(GPU)") }?.removeSuffix(" (GPU)")?.trim()
            ?: "unknown"

    companion object {
        private const val TAG = "BonsaiNarrator"

        /** Offload every layer; llama.cpp clamps to the model's layer count (36 for Bonsai-4B). */
        private const val GPU_ALL_LAYERS = 99

        // The locked sampler — host-side tune_opener_v5.py FIXED_SAMPLER + TEMP.
        const val TEMP = 0.5f
        const val TOP_P = 0.9f
        const val TOP_K = 20
        const val MIN_P = 0f

        // S112 — the per-surface budgets MOVED to `NarratorBudgets` in commonMain. They were never
        // Bonsai's: an opener is ~400 tokens and a clue a sentence or two on any model, and holding
        // them here made them invisible to the iOS arm, which ran uncapped and lost two games to a
        // runaway generation. These aliases stay so `OPENER_MAX_TOKENS` keeps resolving for the
        // android module and the ~30 doc references that name it.
        const val OPENER_MAX_TOKENS = NarratorBudgets.OPENER_MAX_TOKENS
        const val VERDICT_MAX_TOKENS = NarratorBudgets.VERDICT_MAX_TOKENS
        const val CLUE_MAX_TOKENS = NarratorBudgets.CLUE_MAX_TOKENS
    }
}
