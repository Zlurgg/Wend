package uk.co.zlurgg.harness

import kotlin.random.Random
import uk.co.zlurgg.game.haversineKm

/**
 * S188 — **an anchor's search centres** (`docs/plans/pin-variety.md` decision 3): [k] rows of [anchor], each centred on a
 * distinct geotagged listing of the anchor's own article, drawn by [rng] (never picked). The answer stays the anchor's.
 *
 * Fewer than [k] geotagged listings ⇒ [k] **fallback** rows at the answer, so the rows still key and seed apart and the
 * shortfall is counted, never hidden. A listing is geotagged when it carries both `lat` and `long`; names are deduped as
 * the menu dedupes them, and points too. **No distance cap** (a cap is a rail, and none is earned yet): the centre's km from
 * the answer is recorded and read against wrong town.
 */
fun pinCentresFor(anchor: Anchor, wikitext: String, k: Int, rng: Random): List<Anchor> {
    require(k > 0) { "k must be positive" }
    val seen = HashSet<String>()
    // S188 review — distinct by point as well as by name: two listings at one coordinate would be two rows with no variety.
    val points = HashSet<Pair<Double, Double>>()
    val geo = parseListings(wikitext).filter { it.lat != null && it.lng != null && seen.add(it.name.lowercase()) && points.add(it.lat to it.lng) }
    if (geo.size < k) {
        return (1..k).map { i ->
            anchor.copy(centre = PinCentre(i, anchor.lat, anchor.lng, "fallback: ${geo.size} geotagged", 0.0, fallback = true))
        }
    }
    return geo.shuffled(rng).take(k).mapIndexed { i, l ->
        val km = haversineKm(anchor.lat, anchor.lng, l.lat!!, l.lng!!)
        anchor.copy(centre = PinCentre(i + 1, l.lat, l.lng, l.name, (km * 10).toLong() / 10.0))
    }
}

/** S188 — the article's geotagged share, for the probe's coverage row: (geotagged, all) listings, names deduped. */
fun geotaggedShare(wikitext: String): Pair<Int, Int> {
    val seen = HashSet<String>()
    val all = parseListings(wikitext).filter { seen.add(it.name.lowercase()) }
    return all.count { it.lat != null && it.lng != null } to all.size
}
