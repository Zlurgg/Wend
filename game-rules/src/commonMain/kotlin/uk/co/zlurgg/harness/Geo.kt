package uk.co.zlurgg.harness

/**
 * S95 — the bounding box Nominatim returns for the unit it matched, south/north/west/east.
 *
 * **This was already on the wire and being thrown away.** The reverse-geocode fires on every guess and
 * only `address` was ever parsed; `boundingbox` came back on the same response for free, which is most
 * of why the map constraint is cheap.
 *
 * Deliberately a plain harness type rather than the map library's `BoundingBox`: this is fetched and
 * unit-tested well below the UI, and [ReverseGeocoder] should not depend on MapLibre to say where a
 * country is. The conversion happens once, at the composable that frames the camera.
 *
 * **It drives the CAMERA, never the RULE.** Approximate is fine for a view; the rule is decided by the
 * geocode's own country/region match, which is exact and is already the source the rung is scored on.
 * A bbox is a rectangle and countries are not — Nominatim's box for the USA contains most of Canada —
 * so refusing a pin on the box would refuse legitimate guesses and accept illegitimate ones.
 */
data class GeoBounds(
    val south: Double,
    val north: Double,
    val west: Double,
    val east: Double,
) {
    /** True when the box is degenerate or nonsensical — nothing worth pointing a camera at. */
    val isUsable: Boolean get() = north > south && east != west &&
        south >= -90.0 && north <= 90.0 && west >= -180.0 && east <= 180.0
}

/**
 * S96 — a point on the globe, in the harness's own vocabulary.
 *
 * The camera stopped being driven by a bounding box at S96 and is driven by a **centre plus a span**
 * instead. The reason is that Nominatim's country box is unusable as a frame for exactly the
 * countries the corpus draws most: the USA's and France's boxes run −180…+180 because Alaska and
 * French Polynesia wrap the antimeridian, so fitting them frames the whole globe — visually
 * identical to the camera not firing. Australia's spans 9,015 km E–W (Heard Island), Chile's 3,860
 * (Easter Island) against a real mainland width of ~350. A *point* has none of those failure modes,
 * and Nominatim returns one for the matched unit on the same response.
 */
data class GeoPoint(val lat: Double, val lng: Double) {
    val isUsable: Boolean get() = lat in -90.0..90.0 && lng in -180.0..180.0
}

/**
 * S63 — a reverse-geocode result: a human place [label] and the ISO 3166-1 alpha-2 [countryCode].
 * S64 — [region] is the admin-1 unit (state / province, Nominatim's zoom-5 `state`); for giant countries
 * the WIN requires the same region, not just the country (a dart anywhere on the USA/China landmass
 * shouldn't win — see GameSession.commitGuess / GIANT_COUNTRIES).
 */
data class GeoLookup(
    val label: String?,
    val countryCode: String?,
    val region: String? = null,
    /**
     * S123 — **the settlement the point is in**, when the lookup was fine enough to name one.
     *
     * Display only, and deliberately not part of [label]: the ladder scores on [countryCode] and
     * [region], and a name below those is not a rung. It exists because the played guess bubble
     * read "📍 Luxembourg" for a pin in Luxembourg City — the player had pointed at a town and
     * been echoed a country.
     */
    val locality: String? = null,
    /**
     * S95 — the matched unit's box. Kept as the **span** source for admin-1 units, where it is
     * honest; discarded at country level, where territories and the antimeridian ruin it
     * (see [GeoPoint]).
     */
    val bounds: GeoBounds? = null,
    /** S96 — the matched unit's own centroid, and the camera's centre. */
    val centre: GeoPoint? = null,
) {
    /** True when Nominatim actually placed the point — it named a country, a region, or both. */
    val isResolved: Boolean get() = label != null || countryCode != null

    companion object {
        /**
         * S99 — **Nominatim answered, and there is nothing at that point.** Distinct from a `null`
         * return, which now means the lookup itself failed (timeout, 429, no network).
         *
         * The two had been collapsed, so 32% of S98's guess bubbles read "📍 Here?" with no way to
         * tell "open water" from "we never got an answer". Every field is null on purpose, **including
         * the geometry**: `boundingbox` and `lat`/`lon` may still be present on an address-less
         * response, and letting them through would hand the camera a frame it has never had. This
         * changes nullness and nothing else.
         *
         * **What it does NOT license is the copy "that's open sea".** S96 measured central *Baku*
         * returning `address: null` at zoom 3 and zoom 5, deterministically — a city of two million.
         * So an unresolved point is "we can't place this at this zoom", never "there is water here";
         * the guess path uses zoom 5 and does not re-ask (that is [FALLBACK_ZOOM], answer-side only,
         * kept off the guess critical path deliberately). Silence is not evidence — the same rule
         * [uk.co.zlurgg.game.firstKnownOutside] runs on.
         */
        val UNRESOLVED = GeoLookup(label = null, countryCode = null, region = null, bounds = null, centre = null)
    }
}
