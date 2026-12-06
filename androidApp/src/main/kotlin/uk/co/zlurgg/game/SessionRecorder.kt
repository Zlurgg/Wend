package uk.co.zlurgg.game

import android.util.Log
import uk.co.zlurgg.harness.BatchJson
import java.io.File

/**
 * The Android implementation of [RecordSink]. Session 13b — one JSON per finished game into
 * externalFilesDir/game-sessions/, pullable with `tools/pull_records.sh`.
 *
 * S111 — the RECORD TYPES moved to `commonMain` with `GameSession`; this stayed, because it is the
 * part that needs a filesystem. It is the same seam shape as `PlaceNarrator` and `WikitextCache`:
 * the engine talks to an interface, the platform supplies the half that touches the platform.
 */
class SessionRecorder(val outputDir: File) : RecordSink {

    // S133 — **a record only the app can read is a record nobody can pull.** A file in
    // `Android/data/<pkg>` normally inherits the directory's `ext_data_rw` group, which adb's shell
    // is in — but only through the directory's setgid bit. A `game-sessions/` made by `adb shell mkdir`
    // and then `chmod 777`ed has no setgid, so every file took the app's PRIVATE group (`660`) and
    // `pull_records.sh` was denied all 15 of a 3½-hour batch, with no root on a Play image to recover
    // them. So every file is made readable by others as it is written, and the ones already there are
    // swept at start-up — that sweep is what released that batch.
    init {
        outputDir.listFiles()?.forEach { it.setReadable(true, false) }
    }

    override fun write(record: GameSessionRecord): String? = try {
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            Log.w(TAG, "Failed to create output dir ${outputDir.absolutePath}")
        }
        val file = File(outputDir, "${record.sessionId}.json")
        file.writeText(BatchJson.encodeToString(GameSessionRecord.serializer(), record))
        file.setReadable(true, false)
        Log.i(TAG, "Wrote ${file.absolutePath}")
        file.absolutePath
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to write session record ${record.sessionId}", t)
        null
    }

    override fun writeBlob(name: String, text: String): Boolean = try {
        if (!outputDir.exists()) outputDir.mkdirs()
        File(outputDir, name).apply { writeText(text) }.setReadable(true, false)
        true
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to write blob $name", t)
        false
    }

    // S133 — a blob that EXISTS and cannot be read is logged, not folded into "absent": a pushed
    // `ab-anchors.json` in a directory the app could not enter surfaced as a bare "Something went
    // wrong" with nothing in logcat to say why.
    override fun readBlob(name: String): String? =
        File(outputDir, name).takeIf { it.exists() }?.let { f ->
            runCatching { f.readText() }
                .onFailure { Log.w(TAG, "Blob $name exists but could not be read", it) }
                .getOrNull()
        }

    companion object {
        private const val TAG = "SessionRecorder"
    }
}
