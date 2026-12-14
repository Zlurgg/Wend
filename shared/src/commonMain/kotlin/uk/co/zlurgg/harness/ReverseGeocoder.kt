package uk.co.zlurgg.harness

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * S62 — reverse-geocodes a dropped guess pin to a human place label ("France", or "Bavaria, Germany")
 * so the player's guess bubble reads "📍 France?" instead of a bare "📍 Here?".
 *
 * Best-effort and ASYNC by design: the warmer/colder verdict fires from geometry the instant the user
 * taps (that stays responsive); this only fills in the label a beat later. A null result (ocean, a
 * timeout, a Nominatim rate-limit 429) simply leaves the fallback bubble — it never blocks the guess.
 * Nominatim (OSM), zoom 5 ≈ region granularity. Labels the PLAYER's tap, not the hidden answer, so it
 * gives nothing away.
 */
class ReverseGeocoder(
    private val client: HttpClient = HttpClient {
        install(HttpTimeout) {
            requestTimeoutMillis = 8_000
            connectTimeoutMillis = 5_000
            socketTimeoutMillis = 8_000
        }
    },
) : AutoCloseable {
    private val api = "https://nominatim.openstreetmap.org/reverse"

    /**
     * S63 — one reverse-geocode returning BOTH the human [label] (for the "📍 France?" bubble) and the ISO
     * [countryCode] (for the country-match WIN check). Comparing the guess's code to the answer's code —
     * both from Nominatim — is how the win is decided by *actual country*, not a fixed-radius circle
     * (Vatican and Russia both work). Null country → ocean / no-country → no match. Best-effort + async as
     * before; a null return leaves the fallback bubble and no country win that guess.
     */
    /**
     * S95 — [zoom] is now a parameter, because the ladder wants two different units from the same
     * endpoint. Zoom 5 is the admin-1 (the default, and what every caller before S95 wanted);
     * [COUNTRY_ZOOM] matches the country relation instead, which is what the map constraint has to
     * frame once the player has landed the country. It is one extra lookup **per game**, not per
     * guess — the country never changes mid-game.
     */
    /**
     * S183 — Nominatim's FORWARD search, one result: the planned-stop distance row (`wend-gen stop-distance`, dropped at S190). Null when
     * nothing matched; a failed request throws, so the caller can tell *not found* from *not asked*. [near] bounds the search to a
     * box of ±[boxDeg] degrees around a point (Nominatim's `viewbox` + `bounded=1`).
     */
    suspend fun search(q: String, near: Pair<Double, Double>? = null, boxDeg: Double = 0.5): PlaceHit? {
        val body = client.get("https://nominatim.openstreetmap.org/search") {
            url {
                parameters.append("format", "jsonv2")
                parameters.append("q", q)
                parameters.append("limit", "1")
                parameters.append("accept-language", "en")
                near?.let { (la, ln) ->
                    parameters.append("viewbox", "${ln - boxDeg},${la + boxDeg},${ln + boxDeg},${la - boxDeg}")
                    parameters.append("bounded", "1")
                }
            }
            headers { append(HttpHeaders.UserAgent, UA) }
        }.bodyAsText()
        val hit = JSON.decodeFromString<List<NominatimSearchResp>>(body).firstOrNull() ?: return null
        return PlaceHit(hit.displayName ?: q, hit.lat.toDouble(), hit.lon.toDouble())
    }

    suspend fun lookup(lat: Double, lng: Double, zoom: Int = REGION_ZOOM): GeoLookup? {
        val body = client.get(api) {
            url {
                parameters.append("format", "jsonv2")
                parameters.append("lat", lat.toString())
                parameters.append("lon", lng.toString())
                parameters.append("zoom", zoom.toString())
                parameters.append("accept-language", "en")
            }
            headers { append(HttpHeaders.UserAgent, UA) }
        }.bodyAsText()
        val resp = JSON.decodeFromString<ReverseResp>(body)
        val addr = resp.address ?: return GeoLookup.UNRESOLVED
        val country = addr.country?.trim()?.takeIf { it.isNotEmpty() }
        val region = (addr.state ?: addr.region ?: addr.county)?.trim()?.takeIf { it.isNotEmpty() }
        val label = when {
            country != null && region != null && !region.equals(country, ignoreCase = true) -> "$region, $country"
            country != null -> country
            else -> null
        }
        val cc = addr.countryCode?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
        if (label == null && cc == null) return GeoLookup.UNRESOLVED
        // S123 — coarsest first, so a suburb never displaces the town containing it.
        val locality = listOf(addr.city, addr.town, addr.village, addr.municipality, addr.hamlet, addr.suburb)
            .firstNotNullOfOrNull { it?.trim()?.takeIf { v -> v.isNotEmpty() } }
            ?.takeIf { !it.equals(region, ignoreCase = true) && !it.equals(country, ignoreCase = true) }
        return GeoLookup(
            label = label,
            countryCode = cc,
            region = region,
            locality = locality,
            bounds = resp.bounds(),
            centre = resp.centre(),
        )
    }

    /** Back-compat: just the label. */
    suspend fun placeLabel(lat: Double, lng: Double): String? = lookup(lat, lng)?.label

    override fun close() = client.close()

    companion object {
        /** Nominatim's admin-1 granularity — the state/province the ladder's REGION rung is scored on. */
        const val REGION_ZOOM = 5

        /** Nominatim's country granularity. Matches the country relation, so the centroid is the country's. */
        const val COUNTRY_ZOOM = 3

        /**
         * S96 — the zoom to re-ask at when a coarse lookup returns **no address at all**.
         *
         * Not a retry. The S95 batch lost a whole game's ladder to Baku (`chain: TOWN(Baku)` — no
         * country rung, so no constraint, no reveal-and-advance), and the natural reading was a
         * flaky network. It is not: central Baku returns `address: null` at zoom 3 **and** zoom 5,
         * deterministically, and resolves at zoom 8 (`country_code: az`). Re-asking at the same zoom
         * would have failed identically every time.
         *
         * Zoom 8 is a strict superset of what we read at zoom 5 — Denver still returns
         * `state: Colorado` and Lijiang `state: Yunnan`, plus a `city` we ignore — so nothing about
         * the ladder degrades by going finer. **What it must not be used for is geometry:** at this
         * zoom the matched unit is the answer's own town, so its centroid and box describe the
         * answer, not the country. [uk.co.zlurgg.game.GameSession] strips both before use.
         */
        const val FALLBACK_ZOOM = 8

        // Nominatim's usage policy requires an identifying User-Agent.
        private const val UA = WEND_USER_AGENT
        private val JSON = Json { ignoreUnknownKeys = true }
    }
}

/** S183 — one forward-search result. */
data class PlaceHit(val name: String, val lat: Double, val lng: Double)

@Serializable
private data class NominatimSearchResp(
    val lat: String,
    val lon: String,
    @kotlinx.serialization.SerialName("display_name") val displayName: String? = null,
)

@Serializable
private data class ReverseResp(
    val address: ReverseAddress? = null,
    // Nominatim sends this as four STRINGS, in south/north/west/east order — not the GeoJSON
    // west/south/east/north the map library uses. Both facts are easy to get wrong silently, so the
    // conversion is done once, here, rather than at each call site.
    val boundingbox: List<String>? = null,
    // S96 — the matched unit's centroid, also sent as strings. Same story as the box at S95: it was
    // on the wire the whole time and nobody parsed it.
    val lat: String? = null,
    val lon: String? = null,
) {
    fun bounds(): GeoBounds? {
        val v = boundingbox?.mapNotNull { it.toDoubleOrNull() }?.takeIf { it.size == 4 } ?: return null
        return GeoBounds(south = v[0], north = v[1], west = v[2], east = v[3]).takeIf { it.isUsable }
    }

    fun centre(): GeoPoint? {
        val la = lat?.toDoubleOrNull() ?: return null
        val lo = lon?.toDoubleOrNull() ?: return null
        return GeoPoint(la, lo).takeIf { it.isUsable }
    }
}

@Serializable
private data class ReverseAddress(
    val country: String? = null,
    @kotlinx.serialization.SerialName("country_code") val countryCode: String? = null,
    val state: String? = null,
    val region: String? = null,
    val county: String? = null,
    // S123 — the settlement, coarsest first. Nominatim names it differently by place type and
    // returns only the one that applies, so this is one field with six spellings rather than six
    // facts. Present at [FALLBACK_ZOOM] and absent at [REGION_ZOOM], which is why the finer name
    // costs a second lookup rather than being free.
    val city: String? = null,
    val town: String? = null,
    val village: String? = null,
    val municipality: String? = null,
    val hamlet: String? = null,
    val suburb: String? = null,
)
