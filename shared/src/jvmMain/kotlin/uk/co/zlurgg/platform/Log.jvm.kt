package uk.co.zlurgg.platform

/**
 * S137 — the host generator's log. stderr, not stdout: the generator's stdout is its output, and a
 * log line mixed into it is a corrupted record. The level prefix matches iOS's, so a "W/" filter
 * reads all three platforms the same way.
 */
actual object Log {
    actual fun i(tag: String, msg: String) { System.err.println("I/$tag: $msg") }
    actual fun w(tag: String, msg: String) { System.err.println("W/$tag: $msg") }
    actual fun w(tag: String, msg: String, t: Throwable?) { System.err.println("W/$tag: $msg${t.suffix()}") }
    actual fun e(tag: String, msg: String) { System.err.println("E/$tag: $msg") }
    actual fun e(tag: String, msg: String, t: Throwable?) { System.err.println("E/$tag: $msg${t.suffix()}") }
}

private fun Throwable?.suffix(): String = this?.let { " — $it" } ?: ""
