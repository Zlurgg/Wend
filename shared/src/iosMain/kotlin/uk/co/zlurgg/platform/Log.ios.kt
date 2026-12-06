package uk.co.zlurgg.platform

import platform.Foundation.NSLog

/**
 * `NSLog` rather than `println`: it carries a timestamp and reaches Console.app / the Xcode console,
 * which is the only place an iOS run's engine trace can be read. The level is a prefix because
 * `NSLog` has none — a filter on "W/" still works, same as logcat's.
 */
actual object Log {
    actual fun i(tag: String, msg: String) { NSLog("I/%s: %s", tag, msg) }
    actual fun w(tag: String, msg: String) { NSLog("W/%s: %s", tag, msg) }
    actual fun w(tag: String, msg: String, t: Throwable?) { NSLog("W/%s: %s%s", tag, msg, t.suffix()) }
    actual fun e(tag: String, msg: String) { NSLog("E/%s: %s", tag, msg) }
    actual fun e(tag: String, msg: String, t: Throwable?) { NSLog("E/%s: %s%s", tag, msg, t.suffix()) }
}

private fun Throwable?.suffix(): String = this?.let { " — $it" } ?: ""
