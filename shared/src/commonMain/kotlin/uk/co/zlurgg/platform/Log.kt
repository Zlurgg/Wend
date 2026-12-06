package uk.co.zlurgg.platform

/**
 * S111 — abstraction #1 of the four, and the one that pays. `android.util.Log` was the ONLY platform
 * import in `WikivoyageFetcher`, `UpperRung`, `NearPin`, `AnchorPicker` and `ItemImage`, and one of
 * two in `GameSession`; the S110 coupling audit measured it as ~8,000 lines held back by one symbol.
 *
 * The surface is what the engine ACTUALLY calls, counted rather than guessed: `i` 56, `w` 43, `e` 10,
 * and no `d`/`v` anywhere. The optional [Throwable] is the third argument on 11 of those.
 *
 * The name and the argument order match `android.util.Log` deliberately, so migrating a call site is
 * a one-line import swap and no call is rewritten — a rewrite is where a log's tag or message drifts
 * and the next session reads a different string than the one the record was written against.
 */
expect object Log {
    fun i(tag: String, msg: String)
    fun w(tag: String, msg: String)
    fun w(tag: String, msg: String, t: Throwable?)
    fun e(tag: String, msg: String)
    fun e(tag: String, msg: String, t: Throwable?)
}
