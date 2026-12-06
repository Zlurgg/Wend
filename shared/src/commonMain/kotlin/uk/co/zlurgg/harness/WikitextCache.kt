package uk.co.zlurgg.harness

/**
 * S111 — the seam that let the three fetchers move while the CACHE stayed on Android.
 *
 * `WikivoyageCache` (S16) is disk-backed and so carries `java.io.File`, abstraction #2 of the four
 * the S110 audit named. But `AnchorPicker`, `WikivoyageFetcher` and `UpperRung` — 2,918 lines between
 * them — never touch a file: they call [getOrFetch] and nothing else. So the File abstraction was not
 * needed to move them, only an interface over the one method they use.
 *
 * The same shape as `PlaceNarrator` (S75), and for the same reason: the platform-specific half stays
 * where the platform is, and the engine talks to the seam. iOS supplies its own implementation when
 * something on iOS needs to cache; until then a null cache fetches every time, which is what
 * `WikivoyageFetcher(cache = null)` already does on the bench.
 */
interface WikitextCache {

    /**
     * Return a fresh-enough cached extract, else [fetch] it and cache the result. On a [fetch]
     * failure or a blank result, fall back to a stale copy of any age when one exists — a network
     * blip must not break a game.
     */
    suspend fun getOrFetch(title: String, fetch: suspend () -> String?): String?
}
