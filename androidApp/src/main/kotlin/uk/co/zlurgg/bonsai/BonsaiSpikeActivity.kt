package uk.co.zlurgg.bonsai

import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

/**
 * S73 on-device Bonsai viability spike runner — THROWAWAY, own `:bonsai` process (no E2B eager load).
 *
 * Launch:  adb shell am start -n uk.co.zlurgg/.bonsai.BonsaiSpikeActivity
 * Prereq:  adb push ~/StudioProjects/models/Bonsai-4B-Q1_0.gguf /data/local/tmp/llm/Bonsai-4B-Q1_0.gguf
 *
 * Stages the GGUF, loads it via [BonsaiLlama] (CPU, arm64), runs the byte-identical v4 opener
 * scaffold over the 10 S71 anchors (assets/bonsai-opener-prompts.json), and captures load-without-OOM
 * + per-opener tok/s + the opener text for a quality-holds read vs host-side. Writes a markdown report
 * to externalFilesDir/bonsai-spike/ (adb-pullable) and mirrors it on screen + logcat (tag WendLlama).
 */
class BonsaiSpikeActivity : ComponentActivity() {

    @Serializable
    private data class OpenerPrompt(
        val anchor: String,
        val system: String,
        val user: String,
        val e2b: String = "",
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var log by mutableStateOf("Bonsai-4B-Q1_0 spike — starting…\n")
        fun line(s: String) { Log.i("BonsaiSpike", s); log += s + "\n" }

        setContent {
            val scroll = rememberScrollState()
            Column(Modifier.fillMaxSize().padding(12.dp).verticalScroll(scroll)) {
                BasicText(log, style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp))
            }
        }

        lifecycleScope.launch {
            try {
                line("device: ${Build.MANUFACTURER} ${Build.MODEL} (SDK ${Build.VERSION.SDK_INT})")
                val engine = BonsaiLlama()
                line("init backend (${applicationInfo.nativeLibraryDir}) …")
                engine.init(applicationInfo.nativeLibraryDir)
                line(engine.systemInfo().trim())

                line("backends: ${engine.backendInfo()}")

                line("staging GGUF …")
                val path = BonsaiStaging.ensureStaged(this@BonsaiSpikeActivity)
                val sizeMb = File(path).length() / (1024 * 1024)
                line("model: $path ($sizeMb MB)")

                val prompts = Json { ignoreUnknownKeys = true }
                    .decodeFromString<List<OpenerPrompt>>(
                        assets.open("bonsai-opener-prompts.json").bufferedReader().use { it.readText() },
                    )

                val report = StringBuilder()
                report.append("# S74 on-device Bonsai-4B-Q1_0 — v4 opener (GPU vs CPU)\n\n")
                report.append("device: ${Build.MANUFACTURER} ${Build.MODEL}, SDK ${Build.VERSION.SDK_INT}\n")
                report.append("backends: ${engine.backendInfo()}\n")
                report.append("model: $sizeMb MB, threads ${BonsaiLlama.defaultThreads()}, single-shot (host = best-of-5)\n\n")

                // One pass over the 10 v4 openers on a given tier. Loads (nGpuLayers), generates,
                // frees. Returns the mean gen tok/s, or null if the load failed.
                suspend fun runPass(tier: String, nGpuLayers: Int): Double? {
                    val loadStart = System.currentTimeMillis()
                    line("\n─── $tier pass — loading model (n_gpu_layers=$nGpuLayers) …")
                    if (!engine.load(path, nGpuLayers)) {
                        line("❌ $tier LOAD FAILED (OOM / no backend / bad file) — see logcat")
                        return null
                    }
                    line("✅ loaded in ${System.currentTimeMillis() - loadStart} ms")
                    report.append("## $tier tier (n_gpu_layers=$nGpuLayers)\n\n")

                    val speeds = mutableListOf<Double>()
                    for ((i, p) in prompts.withIndex()) {
                        line("[$tier ${i + 1}/${prompts.size}] ${p.anchor} …")
                        val r = engine.generate(system = p.system, user = p.user)
                        speeds += r.tokensPerSec
                        val stat = "%.2f tok/s (gen %d tok / %.1fs · prompt %d tok / %.1fs)".format(
                            r.tokensPerSec, r.genTokens, r.genMs / 1000.0, r.promptTokens, r.promptMs / 1000.0,
                        )
                        line("    $stat")
                        line("    " + r.text.replace("\n", "\n    "))
                        line("")
                        report.append("### ${p.anchor}\n\n_${stat}_\n\n${r.text.trim()}\n\n")
                    }
                    engine.free()

                    val mean = if (speeds.isNotEmpty()) speeds.average() else 0.0
                    val summary = "$tier MEAN: %.2f tok/s over ${speeds.size} openers (min %.2f, max %.2f)".format(
                        mean, speeds.minOrNull() ?: 0.0, speeds.maxOrNull() ?: 0.0,
                    )
                    line("═══ $summary ═══")
                    report.append("_${summary}_\n\n---\n\n")
                    return mean
                }

                // GPU-first / CPU-fallback (the user's design). Run GPU (if an OpenCL device
                // registered), then CPU — same session, so the SD8 governor/thermal state is
                // shared and the two means are directly comparable.
                val gpuMean = if (engine.hasGpu()) runPass("GPU", 99)
                              else { line("⚠️ no GPU backend registered — CPU only"); null }
                val cpuMean = runPass("CPU", 0)

                val verdict = buildString {
                    append("## Verdict\n\n")
                    append("- GPU (Adreno OpenCL): ${gpuMean?.let { "%.2f tok/s".format(it) } ?: "n/a"}\n")
                    append("- CPU (arm64):        ${cpuMean?.let { "%.2f tok/s".format(it) } ?: "n/a"}\n")
                    if (gpuMean != null && cpuMean != null && cpuMean > 0) {
                        append("- GPU/CPU speedup:     %.2fx\n".format(gpuMean / cpuMean))
                    }
                }
                line("\n$verdict")
                report.append(verdict)

                val outDir = File(getExternalFilesDir(null), "bonsai-spike").apply { mkdirs() }
                val outFile = File(outDir, "run-${System.currentTimeMillis()}.md")
                outFile.writeText(report.toString())
                line("report → ${outFile.absolutePath}")
            } catch (t: Throwable) {
                Log.e("BonsaiSpike", "spike failed", t)
                line("❌ ${t.message}")
            }
        }
    }
}
