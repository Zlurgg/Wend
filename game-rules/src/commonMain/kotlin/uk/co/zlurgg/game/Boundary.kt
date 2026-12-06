package uk.co.zlurgg.game

import uk.co.zlurgg.harness.GeoLookup

/**
 * S141 — **a unit's boundary, as the game JSON holds it**, and the page's only answer to *is this pin
 * inside the answer's country / region* (plan `web-generator-kmp` §3c, site plan §6.3).
 *
 * The page has no geocoder. It does not need one: every question the rules ask of a guess's
 * [GeoLookup] is a comparison against the ANSWER's own unit, and the exporter ships that unit's polygon
 * on the ladder step. Built from GeoJSON `Polygon` or `MultiPolygon` coordinates: `[lng, lat]` pairs,
 * each polygon's first ring the outside and the rest its holes (Lesotho is one, in South Africa's).
 *
 * **The antimeridian is handled twice, because it arrives two ways.** Nominatim splits a unit that
 * crosses it into parts meeting at ±180 (Fiji, Alaska), and a pin is normalised to −180..180 so either
 * side of the seam finds its part. A ring that instead jumps across it is unwrapped into a continuous
 * one, and the pin is then also tried a world either way. Neither costs anything when absent.
 *
 * **What it answers is OSM's boundary, and on a coast that is the MARITIME one** (S141, read off the
 * fixtures): Palau ships as one hull round the whole archipelago, so a pin 5 km off Babeldaob is inside
 * Palau. A pin "just off the coast" reads inside the unit; open sea far from it reads outside.
 */
class Boundary private constructor(private val polygons: List<List<DoubleArray>>) {

    /** True when ([lat], [lng]) is inside some part and not inside one of that part's holes. */
    fun contains(lat: Double, lng: Double): Boolean {
        val x = normalisedLng(lng)
        return polygons.any { rings ->
            WORLD_OFFSETS.any { offset ->
                rings[0].encloses(x + offset, lat) && rings.drop(1).none { it.encloses(x + offset, lat) }
            }
        }
    }

    companion object {
        private val WORLD_OFFSETS = doubleArrayOf(0.0, 360.0, -360.0)

        /**
         * [type] is GeoJSON's, `Polygon` or `MultiPolygon`; [coordinates] its tree, as nested `List`s
         * or `Array`s of numbers, so the page's parsed JSON and a test's both arrive as they are.
         */
        fun of(type: String, coordinates: Any?): Boundary {
            val polygons = when (type) {
                "Polygon" -> listOf(items(coordinates))
                "MultiPolygon" -> items(coordinates).map(::items)
                else -> throw IllegalArgumentException("not a polygon type: $type")
            }
            return Boundary(
                polygons.filter { it.isNotEmpty() }.map { rings ->
                    val outer = ring(rings[0], reference = null)
                    // A hole is unwrapped against its outer ring, so both sit in the same world: a hole
                    // unwrapped on its own could land 360° away and never be tested where the outer matched.
                    listOf(outer) + rings.drop(1).map { ring(it, reference = outer[0]) }
                },
            )
        }

        private fun items(node: Any?): List<Any?> = when (node) {
            is List<*> -> node
            is Array<*> -> node.asList()
            else -> throw IllegalArgumentException("expected an array, got $node")
        }

        /**
         * Interleaved `[lng0, lat0, lng1, lat1, …]`, each longitude within 180° of the one before, and the
         * first within 180° of [reference] when there is one.
         */
        private fun ring(node: Any?, reference: Double?): DoubleArray {
            val points = items(node)
            val out = DoubleArray(points.size * 2)
            points.forEachIndexed { i, point ->
                val (lng, lat) = items(point).map { (it as Number).toDouble() }
                val previous = if (i == 0) reference ?: lng else out[2 * i - 2]
                out[2 * i] = lng + 360.0 * kotlin.math.round((previous - lng) / 360.0)
                out[2 * i + 1] = lat
            }
            return out
        }

        private fun normalisedLng(lng: Double): Double {
            val x = (lng + 180.0) % 360.0
            return (if (x < 0) x + 360.0 else x) - 180.0
        }

        /** Even-odd ray cast, the ray running east from the point. */
        private fun DoubleArray.encloses(x: Double, y: Double): Boolean {
            var inside = false
            var j = size - 2
            var i = 0
            while (i < size) {
                val xi = this[i]
                val yi = this[i + 1]
                val xj = this[j]
                val yj = this[j + 1]
                if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) inside = !inside
                j = i
                i += 2
            }
            return inside
        }
    }
}

/**
 * S141 — **the page's chain and its geocoder, both from the polygons** (plan §3c).
 *
 * `failureAltitude` and `firstKnownOutside` compare a guess's `countryCode` / `region` with each rung's
 * `matchKey`, and the exporter ships no `matchKey`. So the keys here are fixed and internal: a rung with
 * a boundary matches [INSIDE_KEY], and [lookup] reports [INSIDE_KEY] for each unit the pin is in and
 * [OUTSIDE_KEY] for each it is not. **Both are lowercase**, because only the guess side is lowercased
 * and a mixed-case key would never match, silently.
 *
 * A rung with no boundary gets no key and its lookup field stays null, which every rule already reads
 * as silence: no credit for it, and no refusal on it. The exporter gives COUNTRY and REGION one.
 *
 * **Unlike Nominatim, a polygon answers everywhere**, so open sea outside the unit is a positive
 * *outside*, where the app's geocoder was silent. That is the rules difference §3c decided on.
 */
class BoundaryLadder(kinds: List<RungKind>, names: List<String>, private val boundaries: List<Boundary?>) {

    init {
        require(kinds.size == names.size && kinds.size == boundaries.size) {
            "kinds, names and boundaries are parallel: ${kinds.size}, ${names.size}, ${boundaries.size}"
        }
    }

    val chain: List<Rung> = kinds.indices.map { i ->
        Rung(kinds[i], names[i], matchKey = if (boundaries[i] != null && kinds[i] != RungKind.TOWN) INSIDE_KEY else null)
    }

    fun lookup(lat: Double, lng: Double): GeoLookup {
        fun keyFor(kind: RungKind): String? =
            chain.indices.firstOrNull { chain[it].kind == kind }
                ?.let { boundaries[it] }
                ?.let { if (it.contains(lat, lng)) INSIDE_KEY else OUTSIDE_KEY }
        return GeoLookup(label = null, countryCode = keyFor(RungKind.COUNTRY), region = keyFor(RungKind.REGION))
    }

    companion object {
        const val INSIDE_KEY = "inside"
        const val OUTSIDE_KEY = "outside"
    }
}

/**
 * S141 — **the page's pin refusal: the win discs first, then the app's refusal** (user, S138; plan §3c).
 *
 * The app refuses before it scores, on positive evidence only, so open water passes. On the page the
 * polygon answers everywhere and a coarsened boundary can cut through a win disc, so a pin inside the
 * bullseye or a landmark disc would be refused for being "outside" a country it won in. So the win is
 * asked first, from the guess's own [result], and only a miss can be refused. Taking the result rather
 * than recomputing it is what makes *never refused inside a win disc* structural rather than remembered.
 */
fun refusedPin(chain: List<Rung>, rungIndex: Int, guess: GeoLookup?, result: GuessResult): Rung? =
    if (result.isCorrect) null else outsideEstablishedUnit(chain, rungIndex, guess)
