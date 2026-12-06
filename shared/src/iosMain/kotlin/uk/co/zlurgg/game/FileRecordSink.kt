package uk.co.zlurgg.game

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.writeToFile
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.platform.Log

/**
 * S111 — the iOS implementation of [RecordSink]. The Android one is `SessionRecorder`.
 *
 * Records go to the app's Documents directory, which is what `UIFileSharingEnabled` exposes, so a
 * batch can be pulled off a simulator or a device without a debugger attached — the iOS equivalent
 * of `tools/pull_records.sh`. Same filename shape (`<sessionId>.json`) and the same `BatchJson`
 * encoder as Android, so `tools/read_ladder.py` reads either without knowing which produced it.
 */
@OptIn(ExperimentalForeignApi::class)
class FileRecordSink(
    private val dir: String = defaultRecordsDir(),
) : RecordSink {

    override fun write(record: GameSessionRecord): String? =
        writeBlob("${record.sessionId}.json", BatchJson.encodeToString(GameSessionRecord.serializer(), record))
            .let { if (it) "$dir/${record.sessionId}.json" else null }

    override fun writeBlob(name: String, text: String): Boolean {
        ensureDir()
        val path = "$dir/$name"
        val ok = (text as NSString).writeToFile(path, atomically = true, encoding = NSUTF8StringEncoding, error = null)
        if (ok) Log.i(TAG, "Wrote $path") else Log.e(TAG, "Failed to write $path")
        return ok
    }

    override fun readBlob(name: String): String? =
        NSString.stringWithContentsOfFile("$dir/$name", encoding = NSUTF8StringEncoding, error = null)

    private fun ensureDir() {
        val fm = NSFileManager.defaultManager
        if (!fm.fileExistsAtPath(dir)) {
            fm.createDirectoryAtURL(NSURL.fileURLWithPath(dir), true, null, null)
        }
    }

    private companion object {
        const val TAG = "FileRecordSink"
    }
}

/** `<app>/Documents/game-sessions` — the same subdirectory name the Android recorder uses. */
fun defaultRecordsDir(): String {
    val docs = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true)
        .firstOrNull() as? String ?: "."
    return "$docs/game-sessions"
}
