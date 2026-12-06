package uk.co.zlurgg.narrator

import android.util.Log
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

/**
 * S110 — the platform arm's PRE-REGISTERED readiness read, run before any batch.
 *
 * It answers the two rows the S109 kickoff put above everything else *(read.md §F)*, in cost order:
 *
 *  1. **Is the arm even hostable here** — `checkStatus`, the model's own version, its real token
 *     limit. All three are things this bench has so far only inferred from documentation.
 *  2. **Does the seed reproduce** — the cheapest check in the session and the one with the widest
 *     blast radius. If a prompt and seed do not reproduce, **every place-matched A/B in the roadmap
 *     is off the table** and the bench cannot replay.
 *
 * **The caches are dropped between the paired runs, and without that the check is VACUOUS.** Two
 * identical outputs prove determinism only if the second was actually generated; served from an
 * implicit cache they prove caching, and nothing in the text distinguishes the two. This is the
 * S102/S103 lesson about an unread instrument, arriving before the instrument is read rather than
 * after.
 *
 * The refusal row is deliberately NOT here: it needs real anchors and real prompts, which means the
 * ladder batch on the Nano arm — the same instrument the Bonsai baseline ran through, which is the
 * whole point of measuring them the same way.
 */
object NanoProbe {

    @Serializable
    data class Result(
        @SerialName("ran_iso") val ranIso: String,
        val status: String,
        @SerialName("model_name") val modelName: String,
        @SerialName("model_version") val modelVersion: String?,
        @SerialName("token_limit") val tokenLimit: Int,
        @SerialName("mlkit_artifact") val mlkitArtifact: String,
        @SerialName("caching_available") val cachingAvailable: Boolean?,
        @SerialName("warmup_ms") val warmupMs: Long,
        @SerialName("seed_reproduces") val seedReproduces: Boolean?,
        @SerialName("seed_run_a") val seedRunA: String?,
        @SerialName("seed_run_b") val seedRunB: String?,
        @SerialName("run_a_ms") val runAMs: Long,
        @SerialName("run_b_ms") val runBMs: Long,
        @SerialName("run_a_prompt_tokens") val runAPromptTokens: Int,
        @SerialName("finish_reason_a") val finishReasonA: Int?,
        @SerialName("finish_reason_b") val finishReasonB: Int?,
        val error: String? = null,
    )

    /**
     * A prompt with real SHAPE — a system half and a task half, of the order of length the game
     * actually sends. It is NOT a captured game prompt: the seed question is about the generator,
     * not about any one place, and building a real opener needs a resolved article and live weather.
     * Recorded verbatim in the result so what was asked is never in doubt.
     */
    private const val PROBE_USER =
        "Write three sentences about a morning walk through a coastal market town: " +
            "what you ate, what the harbour smelled like, and one thing a stranger said."

    suspend fun run(nano: NanoNarrator, outDir: File, nowIso: String, json: Json): Result {
        val readiness = nano.ensureReady()
        if (readiness is NanoNarrator.Readiness.Unsupported) {
            // NOT an error to retry — the device does not carry the feature. Written to disk like any
            // other result, because "this handset cannot host the arm" is the finding, not a crash.
            return Result(
                ranIso = nowIso, status = "UNSUPPORTED(${readiness.errorCode}) ${readiness.detail}",
                modelName = nano.modelName, modelVersion = null, tokenLimit = -1,
                mlkitArtifact = NanoNarrator.ML_KIT_ARTIFACT, cachingAvailable = null,
                warmupMs = 0, seedReproduces = null, seedRunA = null, seedRunB = null,
                runAMs = 0, runBMs = 0, runAPromptTokens = 0,
                finishReasonA = null, finishReasonB = null,
            ).also { write(it, outDir, json) }
        }
        if (readiness is NanoNarrator.Readiness.Unavailable) {
            // UNAVAILABLE is a RESULT, not a failure to retry around — it says this device cannot
            // host the arm despite advertising AICore, and that is the finding.
            return Result(
                ranIso = nowIso, status = "UNAVAILABLE(${readiness.status})",
                modelName = nano.modelName, modelVersion = null, tokenLimit = -1,
                mlkitArtifact = NanoNarrator.ML_KIT_ARTIFACT, cachingAvailable = null,
                warmupMs = 0, seedReproduces = null, seedRunA = null, seedRunB = null,
                runAMs = 0, runBMs = 0, runAPromptTokens = 0,
                finishReasonA = null, finishReasonB = null,
            ).also { write(it, outDir, json) }
        }

        val w0 = System.nanoTime()
        nano.warmup()
        val warmupMs = (System.nanoTime() - w0) / 1_000_000

        val sys = BonsaiPrompts.CLUE_SYSTEM_V1
        val seed = 20260903

        var a: NarratorResult? = null
        var b: NarratorResult? = null
        var reasonA: Int? = null
        var reasonB: Int? = null
        var err: String? = null
        try {
            a = nano.clue(sys, PROBE_USER, seed)
            reasonA = nano.lastFinishReason
            // THE LOAD-BEARING LINE. Without it, run B may never reach the model.
            nano.clearCaches()
            b = nano.clue(sys, PROBE_USER, seed)
            reasonB = nano.lastFinishReason
        } catch (t: Throwable) {
            Log.w(TAG, "probe generation failed", t)
            err = "${t::class.simpleName}: ${t.message}"
        }

        val result = Result(
            ranIso = nowIso,
            status = "AVAILABLE",
            modelName = nano.modelName,
            modelVersion = nano.modelVersion,
            tokenLimit = nano.tokenLimit,
            mlkitArtifact = NanoNarrator.ML_KIT_ARTIFACT,
            cachingAvailable = nano.cachingAvailable,
            warmupMs = warmupMs,
            seedReproduces = if (a != null && b != null) a.text == b.text else null,
            seedRunA = a?.text,
            seedRunB = b?.text,
            runAMs = a?.durationMs ?: 0,
            runBMs = b?.durationMs ?: 0,
            runAPromptTokens = a?.promptTokens ?: 0,
            finishReasonA = reasonA,
            finishReasonB = reasonB,
            error = err,
        )
        write(result, outDir, json)
        return result
    }

    /** One-line summary for the on-screen status, so the phone says something without a logcat hunt. */
    fun summarise(r: Result): String = when {
        r.status.startsWith("UNSUPPORTED") -> "Nano NOT PROVISIONED on this device — ${r.status}"
        r.status.startsWith("UNAVAILABLE") -> "Nano UNAVAILABLE on this device (${r.status})"
        r.error != null -> "Nano probe error — ${r.error}"
        else -> "Nano ${r.modelVersion ?: "?"} · limit ${r.tokenLimit} tok · " +
            "seed reproduces: ${r.seedReproduces} · ${r.runAMs}/${r.runBMs} ms · " +
            "finish ${r.finishReasonA}/${r.finishReasonB}"
    }

    private fun write(r: Result, outDir: File, json: Json) {
        runCatching {
            outDir.mkdirs()
            val f = File(outDir, "nano-probe-${r.ranIso.replace(":", "").replace("-", "")}.json")
            f.writeText(json.encodeToString(Result.serializer(), r))
            Log.i(TAG, "probe written: ${f.absolutePath}")
        }.onFailure { Log.e(TAG, "failed to write probe result", it) }
    }

    private const val TAG = "NanoProbe"
}
