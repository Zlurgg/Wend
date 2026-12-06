package uk.co.zlurgg.harness

import uk.co.zlurgg.platform.Log
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.concurrent.Volatile

/**
 * Session 46 (roadmap C, step 1) — how [uk.co.zlurgg.game.GameSession] obtains the place for a game.
 * The bench/harness never uses this (it iterates the curated corpus directly); this is the game path.
 */
interface AnchorPicker {
    /** Pick an anchor, avoiding [exclude] (the last-played label) when the pool allows. */
    suspend fun pick(exclude: String?): Anchor
}

/** The pre-S46 behaviour: uniform-random from a fixed corpus, excluding the last one played. */
class CuratedAnchorPicker(private val pool: List<Anchor>) : AnchorPicker {
    override suspend fun pick(exclude: String?): Anchor =
        pool.filter { it.label != exclude }.ifEmpty { pool }.random()
}

/**
 * A truly random worldwide place for the game, so "which country?" becomes a real question and the
 * graded ladder (step 3) has a substrate — the ladder barely bites on the curated 14-anchor corpus
 * (S18: country rung saturated). The bench keeps the curated corpus; this is game-only.
 *
 * Pool = a random member of Wikivoyage's Guide/Star PLACE-type status categories ([PLACE_CATEGORIES]
 * — cities / districts / parks / rural areas, ~1,100 of the richest articles). Type is enforced at
 * the CATEGORY level (step 0, S46): itineraries (prose routes, no listings) and dive guides (offshore,
 * no land sections) are excluded by simply not pulling their categories, so nothing wrong-type enters.
 * Curate a FILTER, not a list ([[feedback-dont-curate-anchors]], [[feedback-ai-driven-choices]]).
 *
 * [pick]: build+cache the pool once → random title → fetch wikitext (via the SAME [articleCache] the
 * opener later reads → a cache hit) → [classifyForRandom] quality floor → accept or re-roll (≤
 * [MAX_REROLL]). On pool-build failure or exhaustion, delegate to [fallback] (the curated corpus,
 * in-memory, can't fail). The accepted [Anchor] carries `resolvedTitle` so the fetcher skips the
 * fuzzy label-search and uses this exact validated article.
 */
class RandomWikivoyageAnchorPicker(
    private val client: WikivoyageClient,
    private val poolCache: WikitextCache,
    private val articleCache: WikitextCache,
    private val fallback: AnchorPicker,
    private val minListings: Int = MIN_LISTINGS,
) : AnchorPicker {

    private val poolMutex = Mutex()
    @Volatile private var pool: List<String>? = null

    /** Pre-build the pool (e.g. at app start / behind the menu) so the first game skips the fetch. */
    suspend fun warmPool() { runCatching { ensurePool() } }

    override suspend fun pick(exclude: String?): Anchor {
        val titles = ensurePool()
        if (titles.isEmpty()) {
            Log.w(TAG, "Empty random pool; falling back to curated anchor")
            return fallback.pick(exclude)
        }

        repeat(MAX_REROLL) { attempt ->
            val title = titles.random()
            if (title == exclude) return@repeat
            val wikitext = try {
                articleCache.getOrFetch(title) { client.parseWikitext(title) }
            } catch (t: Throwable) {
                Log.w(TAG, "Wikitext fetch failed for '$title' (attempt ${attempt + 1})", t); null
            }
            if (wikitext.isNullOrBlank()) return@repeat
            val reject = classifyForRandom(wikitext, minListings)
            if (reject != null) {
                Log.i(TAG, "Random pull rejected '$title': $reject (attempt ${attempt + 1})")
                return@repeat
            }
            val coord = parseGeo(wikitext)
            if (coord == null) {
                // No parseable {{geo}} → the map-pin answer coord would be null. Coverage is ~100%
                // (S59 audit: 157/158, the one gap a regex miss now fixed), so this is near-never —
                // repick rather than accept a (0,0) anchor, which would drop Pip's true location in
                // the Atlantic and score every Haversine guess as thousands of km.
                Log.i(TAG, "Random pull rejected '$title': no parseable geo coord (attempt ${attempt + 1})")
                return@repeat
            }
            Log.i(TAG, "Random pull accepted '$title' @ (${coord.first}, ${coord.second}) (attempt ${attempt + 1}/$MAX_REROLL)")
            return Anchor(label = title, lat = coord.first, lng = coord.second, jitterRadiusKm = 0.0, resolvedTitle = title)
        }
        Log.w(TAG, "Random pull exhausted $MAX_REROLL attempts; falling back to curated anchor")
        return fallback.pick(exclude)
    }

    /** Build the pool once (mutex-guarded double-check), cached to disk with the pool cache's TTL. */
    private suspend fun ensurePool(): List<String> {
        pool?.let { return it }
        return poolMutex.withLock {
            pool?.let { return it }
            val blob = poolCache.getOrFetch(POOL_CACHE_KEY) { fetchPool() }
            (blob?.split("\n")?.filter { it.isNotBlank() }?.distinct().orEmpty()).also { pool = it }
        }
    }

    private suspend fun fetchPool(): String {
        val titles = LinkedHashSet<String>()
        for (cat in PLACE_CATEGORIES) titles += client.categoryMembers(cat)
        Log.i(TAG, "Built random-place pool: ${titles.size} titles over ${PLACE_CATEGORIES.size} categories")
        return titles.joinToString("\n")
    }

    private companion object {
        const val TAG = "RandomAnchorPicker"
        const val POOL_CACHE_KEY = "__place_pool__"
        const val MAX_REROLL = 5
    }
}

// The Guide/Star PLACE-type status categories (step 0, S46). Land, single-country, listing-rich.
// Itineraries + dive guides deliberately absent (prose routes / offshore — no material / no country).
internal val PLACE_CATEGORIES: List<String> = listOf(
    "Guide cities", "Guide districts", "Guide parks", "Guide rural areas",
    "Star cities", "Star districts", "Star parks", "Star rural areas",
)

internal const val MIN_LISTINGS = 4

/**
 * The within-pool quality floor for a random pull (null = accept, else the reject reason). The pool
 * is already type-clean (category-level), so this is a QUALITY gate + the step-3 clue-playability
 * guarantee: reject the rare aggregate that slips through, and reject articles with too few structured
 * listings to build a day (or clues) from. NOT a type filter — a dive parent has many see-listings but
 * no land sections, which is exactly why type is done by category selection, not by a listings count.
 */
internal fun classifyForRandom(wikitext: String, minListings: Int = MIN_LISTINGS): String? {
    if (articleSpecificity(wikitext) == ArticleSpecificity.AGGREGATE) return "aggregate-region"
    val count = parseListings(wikitext).size
    if (count < minListings) return "too-few-listings ($count < $minListings)"
    return null
}

// {{geo|…}} — Wikivoyage's coordinate template; the source of the map-pin ANSWER coord. The lat/long
// are the first two *bare* numeric params, but named params (zoom=, layer=, id=…) can appear FIRST —
// e.g. {{geo|zoom=13|-38.44|146.55}} on some park articles — so we can't assume position. We capture
// the template body and skip any param containing '=' rather than reading fixed groups (the S59 geo-
// coverage audit found this variant defeated the old position-locked regex → a silent (0,0) fallback).
// Case-insensitive; the body is captured as a non-brace run and split in code — no literal }/] in the
// pattern (Android ICU regex rejects those unescaped, see [[project-android-icu-regex]]).
private val GEO_RE = Regex("""\{\{geo\|([^\}]*)""", RegexOption.IGNORE_CASE)

/** Best-effort (lat, lng) from the article's {{geo}} template — the map-pin answer coord. */
internal fun parseGeo(wikitext: String): Pair<Double, Double>? {
    val body = GEO_RE.find(wikitext)?.groupValues?.get(1) ?: return null
    val nums = body.split('|')
        .map { it.trim() }
        .filter { '=' !in it }          // drop named params (zoom=13, layer=M) — not coordinates
        .mapNotNull { it.toDoubleOrNull() }
    if (nums.size < 2) return null
    return nums[0] to nums[1]
}
