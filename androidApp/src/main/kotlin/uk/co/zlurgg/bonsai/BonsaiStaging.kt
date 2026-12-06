package uk.co.zlurgg.bonsai

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * S73 spike — stage the Bonsai-4B-Q1_0 GGUF into app-owned no-backup storage so llama.cpp can
 * mmap it (untrusted_app can't reliably read /data/local/tmp under SELinux — the
 * [[project-emulator-litertlm-constraints]] staging lesson, minus the GPU-cache angle: llama.cpp
 * CPU only needs read access). adb-push source stands in for the eventual install-time asset pack.
 *
 *   adb push ~/StudioProjects/models/Bonsai-4B-Q1_0.gguf /data/local/tmp/llm/Bonsai-4B-Q1_0.gguf
 */
object BonsaiStaging {
    private const val TAG = "BonsaiStaging"
    const val MODEL_FILE = "Bonsai-4B-Q1_0.gguf"
    const val SIDELOAD_PATH = "/data/local/tmp/llm/Bonsai-4B-Q1_0.gguf"

    fun stagedPath(context: Context): String =
        File(File(context.noBackupFilesDir, "bonsai"), MODEL_FILE).absolutePath

    /** Copy the sideloaded GGUF into app storage if not already present (idempotent, same-size skip). */
    suspend fun ensureStaged(context: Context): String = withContext(Dispatchers.IO) {
        val destDir = File(context.noBackupFilesDir, "bonsai").apply { mkdirs() }
        val dest = File(destDir, MODEL_FILE)
        val source = File(SIDELOAD_PATH)
        if (dest.exists() && (!source.exists() || dest.length() == source.length())) {
            Log.i(TAG, "already staged: ${dest.absolutePath} (${dest.length()} bytes)")
            return@withContext dest.absolutePath
        }
        if (!source.exists()) {
            error("GGUF not staged and sideload source missing at $SIDELOAD_PATH — adb push it first.")
        }
        Log.i(TAG, "staging ${source.length()} bytes -> ${dest.absolutePath}")
        val t0 = System.nanoTime()
        val tmp = File(destDir, "$MODEL_FILE.tmp")
        source.copyTo(tmp, overwrite = true)
        if (!tmp.renameTo(dest)) { tmp.delete(); error("failed to move staged GGUF into place") }
        Log.i(TAG, "staged in ${(System.nanoTime() - t0) / 1_000_000} ms")
        dest.absolutePath
    }
}
