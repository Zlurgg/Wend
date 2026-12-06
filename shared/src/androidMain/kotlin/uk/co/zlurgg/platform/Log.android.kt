package uk.co.zlurgg.platform

import android.util.Log as AndroidLog

/**
 * Delegates to logcat, so a device run reads EXACTLY as it did before the move — `tools/pull_records.sh`
 * and every logcat filter written across S73–S110 keep working, because the tag and message are
 * passed through untouched.
 */
actual object Log {
    actual fun i(tag: String, msg: String) { AndroidLog.i(tag, msg) }
    actual fun w(tag: String, msg: String) { AndroidLog.w(tag, msg) }
    actual fun w(tag: String, msg: String, t: Throwable?) { AndroidLog.w(tag, msg, t) }
    actual fun e(tag: String, msg: String) { AndroidLog.e(tag, msg) }
    actual fun e(tag: String, msg: String, t: Throwable?) { AndroidLog.e(tag, msg, t) }
}
