package uk.co.zlurgg.harness

import android.util.Log
import java.io.File

/**
 * Session 16 — thin disk-backed TTL cache for raw Wikivoyage extracts (handover Decision
 * #1). This is NOT a fixed database: the per-day variety lives in the model pass (distiller
 * + planner + writer), and the article is ~static between plays, so caching the raw extract
 * costs zero variety while buying fewer API calls and offline-resilience. On a fetch
 * failure it serves the last-good copy (any age), so a network blip doesn't break a game.
 *
 * Kept deliberately minimal ([[feedback-engineering-bar]]) — one file per article title.
 *
 * S111 — now the Android implementation of [WikitextCache]. It stayed in `androidApp` because it is
 * the one piece of this path that genuinely touches the filesystem; the three fetchers that use it
 * moved to `commonMain` behind the interface.
 */
class WikivoyageCache(
    private val dir: File,
    private val ttlMs: Long = 7L * 24 * 60 * 60 * 1000,   // 7 days
) : WikitextCache {
    /**
     * Return a fresh-enough cached extract, else [fetch] it and cache the result. If [fetch]
     * fails or returns blank, fall back to a stale cached copy (any age) when one exists.
     */
    override suspend fun getOrFetch(title: String, fetch: suspend () -> String?): String? {
        val file = fileFor(title)
        val fresh = file.exists() && (System.currentTimeMillis() - file.lastModified()) < ttlMs
        if (fresh) {
            runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() }?.let { return it }
        }
        val fetched = try {
            fetch()
        } catch (t: Throwable) {
            Log.w(TAG, "fetch failed for '$title'; falling back to stale cache", t)
            return staleOrNull(file)
        }
        if (fetched.isNullOrBlank()) return staleOrNull(file)
        runCatching {
            dir.mkdirs()
            file.writeText(fetched)
        }.onFailure { Log.w(TAG, "cache write failed for '$title'", it) }
        return fetched
    }

    private fun staleOrNull(file: File): String? =
        if (file.exists()) runCatching { file.readText() }.getOrNull()?.takeIf { it.isNotBlank() } else null

    // Sanitise the (possibly non-Latin) title to a safe filename; append the hashCode to
    // disambiguate titles that sanitise to the same prefix.
    private fun fileFor(title: String): File {
        val safe = title.take(48).replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifEmpty { "article" }
        return File(dir, "${safe}_${title.hashCode()}.txt")
    }

    private companion object {
        const val TAG = "WikivoyageCache"
    }
}
