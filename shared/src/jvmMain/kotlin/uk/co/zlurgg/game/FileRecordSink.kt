package uk.co.zlurgg.game

import java.io.File
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.platform.Log

/**
 * S137 — the JVM implementation of [RecordSink], the host generator's. The iOS one is the
 * `FileRecordSink` in `iosMain`, the Android one `SessionRecorder`. Same filename shape
 * (`<sessionId>.json`) and the same `BatchJson` encoder, so `tools/read_ladder.py` reads all three.
 */
class FileRecordSink(private val dir: File) : RecordSink {

    override fun write(record: GameSessionRecord): String? =
        writeBlob("${record.sessionId}.json", BatchJson.encodeToString(GameSessionRecord.serializer(), record))
            .let { if (it) File(dir, "${record.sessionId}.json").path else null }

    override fun writeBlob(name: String, text: String): Boolean = try {
        dir.mkdirs()
        File(dir, name).writeText(text)
        Log.i(TAG, "Wrote ${File(dir, name).path}")
        true
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to write $name", t)
        false
    }

    override fun readBlob(name: String): String? =
        File(dir, name).takeIf { it.isFile }?.readText()

    private companion object {
        const val TAG = "FileRecordSink"
    }
}
