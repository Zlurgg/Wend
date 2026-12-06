package uk.co.zlurgg.harness

/**
 * Outcome of attempting to build a menu from an anchor via Overpass.
 *
 * - [Success]: a jitter landed with at least [DEFAULT_MIN_MENU_SIZE] usable
 *   features. The caller proceeds to generation.
 * - [AnchorExhausted]: all retry jitters from this anchor returned thin menus.
 *   Caller marks the anchor invalid and selects another (in v1 product) or
 *   records the cell as exhausted (in the harness).
 * - [Failure]: a transport-level error during fetch. The inner [OverpassClient]
 *   already retries transient HTTP errors; surfacing here means a real fault.
 *   Caller does NOT mark the anchor invalid — the anchor may still be good.
 */
sealed interface MenuFetch {
    data class Success(
        val attempt: Int,
        val coord: JitteredCoord,
        val query: String,
        val rawExcerpt: String,
        val elementCount: Int,
        // S81 Phase 1 — typed listings, not pre-rendered strings. Rendering a record to a menu line
        // is now the narrator's concern, so the typed fields survive all the way to the prompt
        // builder instead of being flattened at the fetch boundary.
        val menu: List<Listing>,
    ) : MenuFetch

    data class AnchorExhausted(
        val anchor: Anchor,
        val attempts: Int,
        val lastMenu: List<Listing>,
        val lastQuery: String?,
    ) : MenuFetch

    data class Failure(
        val message: String,
        val query: String?,
        val attempts: Int,
    ) : MenuFetch
}

const val DEFAULT_MIN_MENU_SIZE = 5
const val DEFAULT_MAX_MENU_ATTEMPTS = 3
private const val DEFAULT_RAW_EXCERPT_BYTES = 2048

/**
 * Try to fetch a menu of at least [minMenuSize] features from this anchor, re-jittering
 * up to [maxAttempts] times if the menu comes back thin.
 *
 * @param jitter how to produce a coordinate from the anchor. Override in tests to
 *   make the jitter sequence deterministic.
 * @param delayBetween invoked before attempts 2..N (NOT before attempt 1). Default
 *   no-op — the caller is responsible for inserting Overpass cooldown.
 * @param fetch how to query Overpass. Passed in as a callback so this function
 *   stays free of HTTP coupling and is unit-testable.
 */
suspend fun fetchMenuWithRetry(
    anchor: Anchor,
    minMenuSize: Int = DEFAULT_MIN_MENU_SIZE,
    maxAttempts: Int = DEFAULT_MAX_MENU_ATTEMPTS,
    rawExcerptBytes: Int = DEFAULT_RAW_EXCERPT_BYTES,
    jitter: (Anchor) -> Pair<Double, Double> = { it.jitter() },
    delayBetween: suspend (attempt: Int) -> Unit = { },
    fetch: suspend (lat: Double, lng: Double) -> OverpassClient.Result,
): MenuFetch {
    require(maxAttempts >= 1) { "maxAttempts must be >= 1, got $maxAttempts" }
    require(minMenuSize >= 1) { "minMenuSize must be >= 1, got $minMenuSize" }

    var lastMenu: List<Listing> = emptyList()
    var lastQuery: String? = null

    for (attempt in 1..maxAttempts) {
        if (attempt > 1) delayBetween(attempt)

        val (lat, lng) = jitter(anchor)
        val result = try {
            fetch(lat, lng)
        } catch (t: Throwable) {
            return MenuFetch.Failure(
                // S111 — was `t::class.java.simpleName`. Identical for every named class; the `?: ""`
                // preserves the JVM's answer for an ANONYMOUS one, where it returned "" and
                // `KClass.simpleName` returns null.
                message = t.message ?: t::class.simpleName ?: "",
                query = null,
                attempts = attempt,
            )
        }
        // S81 — the OSM path yields bare feature names with no type and no description, so each one
        // becomes a name-only [Listing]. This path is DEAD on the game path (Overpass was replaced by
        // random-Wikivoyage in S14a and the harness batch button it served was deleted in S80); the
        // shim exists to keep it compiling, not because SEE is a meaningful type for an OSM feature.
        // A cleanup candidate, out of scope for the conversion.
        val menu = buildMenu(result.elements).map { Listing(it, WikiSection.SEE, "") }
        lastMenu = menu
        lastQuery = result.query

        if (menu.size >= minMenuSize) {
            return MenuFetch.Success(
                attempt = attempt,
                coord = JitteredCoord(lat, lng),
                query = result.query,
                rawExcerpt = result.rawBody.take(rawExcerptBytes),
                elementCount = result.elements.size,
                menu = menu,
            )
        }
    }

    return MenuFetch.AnchorExhausted(
        anchor = anchor,
        attempts = maxAttempts,
        lastMenu = lastMenu,
        lastQuery = lastQuery,
    )
}
