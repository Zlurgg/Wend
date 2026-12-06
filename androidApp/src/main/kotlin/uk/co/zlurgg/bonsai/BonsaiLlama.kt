package uk.co.zlurgg.bonsai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * S73 on-device Bonsai viability spike — THROWAWAY.
 *
 * Thin Kotlin surface over the [wend_llama.cpp] JNI wrapper (mainline llama.cpp, CPU-only,
 * arm64-v8a). This is NOT the Track-B `PlaceNarrator` seam — the spike only needs a callable
 * path to answer the gate: does Bonsai-4B-Q1_0 (572 MB) load + run the v4 opener acceptably on
 * a real device? Defaults mirror the host-side harness (tune_opener.py FIXED_SAMPLER + temp 0.5).
 */
data class BonsaiResult(
    val text: String,
    val promptTokens: Int,
    val promptMs: Double,
    val genTokens: Int,
    val genMs: Double,
) {
    /** Decode speed — the number S74 sets the go/no-go bar against. */
    val tokensPerSec: Double get() = if (genMs > 0) genTokens * 1000.0 / genMs else 0.0
    val promptTokensPerSec: Double get() = if (promptMs > 0) promptTokens * 1000.0 / promptMs else 0.0
}

class BonsaiLlama {

    private external fun nativeInit(backendDir: String)
    private external fun nativeLoadModel(path: String, nGpuLayers: Int): Int
    private external fun nativeFreeModel()
    private external fun nativeBackendInfo(): String
    private external fun nativeGenerate(
        system: String, user: String,
        temp: Float, topP: Float, topK: Int, minP: Float,
        maxTokens: Int, nThreads: Int, seed: Int,
    ): String
    private external fun nativeLastStats(): String
    private external fun nativeSystemInfo(): String

    /** Registers the runtime-selected CPU + (if present) OpenCL backends. [backendDir] = app nativeLibraryDir. */
    suspend fun init(backendDir: String) = withContext(Dispatchers.Default) { nativeInit(backendDir) }

    /**
     * mmap-loads the GGUF from app-owned storage. [nGpuLayers] = 0 for CPU-only, 99 to offload every
     * layer to the OpenCL (Adreno) GPU tier. Returns false on OOM / load failure.
     */
    suspend fun load(modelPath: String, nGpuLayers: Int): Boolean =
        withContext(Dispatchers.Default) { nativeLoadModel(modelPath, nGpuLayers) == 0 }

    /** Frees the model so a different tier (GPU↔CPU) can be reloaded in the same process. */
    suspend fun free() = withContext(Dispatchers.Default) { nativeFreeModel() }

    /** Registered ggml devices, e.g. "GPUOpenCL Adreno (TM) 750 (GPU);CPU (CPU)". */
    fun backendInfo(): String = nativeBackendInfo()

    /** True when an OpenCL/GPU ggml device registered (so the GPU tier is worth trying). */
    fun hasGpu(): Boolean = nativeBackendInfo().contains("(GPU)")

    fun systemInfo(): String = nativeSystemInfo()

    suspend fun generate(
        system: String,
        user: String,
        temp: Float = 0.5f,
        topP: Float = 0.9f,
        topK: Int = 20,
        minP: Float = 0f,
        maxTokens: Int = 400,
        nThreads: Int = defaultThreads(),
        seed: Int = -1,
    ): BonsaiResult = withContext(Dispatchers.Default) {
        val text = nativeGenerate(system, user, temp, topP, topK, minP, maxTokens, nThreads, seed)
        // S89 — the native side's `__ERROR__` convention had no Kotlin end: a failed context init, and
        // now an over-long prompt, would have been handed back as if it were Pip's writing and gone
        // into the opener. Raising it makes the caller's existing per-attempt catch do its job — one
        // failed game, logged, and the batch carries on.
        if (text.startsWith(NATIVE_ERROR)) error("Bonsai: ${text.removePrefix(NATIVE_ERROR).trim()}")
        val p = nativeLastStats().split(",")
        BonsaiResult(
            text = text,
            promptTokens = p[0].toInt(),
            promptMs = p[1].toDouble(),
            genTokens = p[2].toInt(),
            genMs = p[3].toDouble(),
        )
    }

    companion object {
        init { System.loadLibrary("wendllama") }

        /** The prefix `wend_llama.cpp` returns instead of text when it cannot generate. */
        private const val NATIVE_ERROR = "__ERROR__"

        /** S73 opt pass — use up to 6 of the 8 cores (SD8 Gen 3 = 1 prime + 5 perf big cores). */
        fun defaultThreads(): Int =
            (Runtime.getRuntime().availableProcessors() - 2).coerceIn(2, 6)
    }
}
