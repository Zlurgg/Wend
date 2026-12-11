package uk.co.zlurgg.harness

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import uk.co.zlurgg.game.haversineKm

/*
 * S187 — **the OSM side of the `agentic-open` arm** (`docs/plans/agentic-open.md`): which settlement answers a free pin
 * (decisions 1 and 4), and which named food places sit inside the arm's 5 km (decision 3). Pure functions over Overpass
 * elements, so the tests pin them; the queries are one per pin, serial (decision 5).
 */

/** Decision 1 — how far from a drawn pin a settlement may be and still answer it. Set at the build (S187), recorded. */
const val SETTLE_REACH_KM = 20.0

/** Decision 4 — the OSM `place=` values that make a settlement, and the band each is. */
val SETTLEMENT_PLACES = listOf("city", "town", "village", "hamlet")

/** Decision 2 — the arm's radius, for the sights list and the food boundary alike. */
const val OPEN_RADIUS_KM = 5.0

/** Decision 3 — what counts as a food place: these `amenity=` values, and `shop=bakery`. */
val FOOD_AMENITIES = listOf("restaurant", "cafe", "pub", "bar", "fast_food", "food_court", "ice_cream", "biergarten")

/**
 * The settlement a coverage pin is answered with, carried on its [Anchor] (decisions 1 and 4). The anchor's own label
 * and coordinates ARE the settlement's; this keeps where the pin fell and what OSM said about the place.
 */
@Serializable
data class OpenPin(
    @SerialName("pin_lat") val pinLat: Double,
    @SerialName("pin_lng") val pinLng: Double,
    /** `draw_land_pins.py`'s own label for the pin, verbatim. */
    @SerialName("pin_label") val pinLabel: String? = null,
    /** The settlement's OSM `place=`: the population band (decision 4). */
    val place: String,
    @SerialName("osm_id") val osmId: Long,
    /** The settlement's `wikidata=` tag: main's resolver reads the country, language and demonyms off it (decision 6). */
    val wikidata: String? = null,
    /** The country the pin falls in (OSM `admin_level=2`), for a settlement with no `wikidata=` tag. */
    val country: String? = null,
    @SerialName("km_from_pin") val kmFromPin: Double,
)

/** One settlement query per pin: the named places within [SETTLE_REACH_KM], and the country the pin is in. */
fun settlementQuery(lat: Double, lng: Double): String {
    val r = (SETTLE_REACH_KM * 1000).toInt()
    return """
        [out:json][timeout:90];
        node(around:$r,$lat,$lng)["place"~"^(${SETTLEMENT_PLACES.joinToString("|")})$"]["name"];
        out body;
        is_in($lat,$lng)->.a;
        area.a["boundary"="administrative"]["admin_level"="2"];
        out tags;
    """.trimIndent()
}

/**
 * S187 smoke — a name in Latin script when OSM stores one: `name:en`, `int_name`, then OSM's own romanisation
 * (`name:zh-Latn-pinyin`, `name:ja-Latn`…), then the local `name`. The smoke's Anhui pin settled on *溪沸*: the research
 * line and the label would have been in Chinese, and Apple refuses a prompt it reads as another locale (S127). Never a
 * transliteration of our own: OSM's or none.
 */
internal fun latinName(tags: Map<String, String>): String? {
    if (tags["name:en"] != null || tags["int_name"] != null) return displayName(tags)
    val latn = latinVariants(tags).firstOrNull() ?: return displayName(tags)
    return displayName(mapOf("name" to latn))
}

/** OSM's romanised names, by key order so a re-run picks the same one. */
internal fun latinVariants(tags: Map<String, String>): List<String> =
    tags.keys.filter { it.startsWith("name:") && "-Latn" in it }.sorted().mapNotNull { tags[it]?.trim()?.takeIf(String::isNotEmpty) }

/** A settlement as [nearestSettlement] chose it. */
data class Settlement(val name: String, val place: String, val lat: Double, val lng: Double, val osmId: Long, val wikidata: String?, val km: Double)

/**
 * Decision 1 — **the nearest named settlement node within [SETTLE_REACH_KM]**, or null (the pin is rejected and counted).
 * Nearest, not largest: a hamlet 1 km off answers the pin before a city 8 km off, because the pin is where Pip went.
 * Ties go to the lower OSM id, so a re-run answers the same way.
 */
fun nearestSettlement(elements: List<OsmElement>, pinLat: Double, pinLng: Double): Settlement? =
    elements.asSequence()
        .filter { it.type == "node" && it.lat != null && it.lon != null && it.tags["place"] in SETTLEMENT_PLACES }
        .mapNotNull { e ->
            val name = latinName(e.tags) ?: return@mapNotNull null
            Settlement(name, e.tags.getValue("place"), e.lat!!, e.lon!!, e.id, e.tags["wikidata"], haversineKm(pinLat, pinLng, e.lat, e.lon))
        }
        .filter { it.km <= SETTLE_REACH_KM }
        .sortedWith(compareBy<Settlement> { it.km }.thenBy { it.osmId })
        .firstOrNull()

/** The country from the settlement query's `admin_level=2` area, English name first. */
fun countryOf(elements: List<OsmElement>): String? =
    elements.firstOrNull { it.type == "area" && it.tags["admin_level"] == "2" }?.let { displayName(it.tags) }

/** The coverage pin's anchor: the settlement is the answer, its name the label (decision 1). No Wikivoyage title, ever. */
fun openAnchor(s: Settlement, pinLat: Double, pinLng: Double, pinLabel: String?, country: String?): Anchor = Anchor(
    label = s.name, lat = s.lat, lng = s.lng, jitterRadiusKm = 0.0,
    open = OpenPin(pinLat, pinLng, pinLabel, s.place, s.osmId, s.wikidata, country, s.km),
)

/** One named food place inside the arm's radius (decision 3). [names] is every name OSM gives it, for the join. */
@Serializable
data class FoodPlace(
    val name: String,
    val kind: String,
    val lat: Double,
    val lng: Double,
    val km: Double,
    @SerialName("osm_id") val osmId: Long,
    val names: List<String> = listOf(name),
)

/** The one food query per pin (decision 5): every named food place within [OPEN_RADIUS_KM], with a centre for ways. */
fun foodQuery(lat: Double, lng: Double): String {
    val r = (OPEN_RADIUS_KM * 1000).toInt()
    return """
        [out:json][timeout:90];
        (
          nwr(around:$r,$lat,$lng)["amenity"~"^(${FOOD_AMENITIES.joinToString("|")})$"]["name"];
          nwr(around:$r,$lat,$lng)["shop"="bakery"]["name"];
        );
        out center tags;
    """.trimIndent()
}

/**
 * The food places, nearest first, **cut at [OPEN_RADIUS_KM] from the centre** (decision 2; Overpass's `around` is the
 * same disc, and the cut is kept here so a wider query can never feed past it). Ties by OSM id, for a stable re-run.
 */
fun foodPlaces(elements: List<OsmElement>, lat: Double, lng: Double): List<FoodPlace> =
    elements.mapNotNull { e ->
        val la = e.lat ?: e.center?.lat ?: return@mapNotNull null
        val lo = e.lon ?: e.center?.lon ?: return@mapNotNull null
        val kind = e.tags["amenity"]?.takeIf { it in FOOD_AMENITIES } ?: if (e.tags["shop"] == "bakery") "bakery" else return@mapNotNull null
        val name = latinName(e.tags) ?: return@mapNotNull null
        val names = (listOfNotNull(name, e.tags["name"], e.tags["name:en"], e.tags["int_name"]) + latinVariants(e.tags))
            .map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        FoodPlace(name, kind, la, lo, haversineKm(lat, lng, la, lo), e.id, names)
    }
        .filter { it.km <= OPEN_RADIUS_KM }
        .distinctBy { it.osmId to it.name }
        .sortedWith(compareBy<FoodPlace> { it.km }.thenBy { it.osmId })

/**
 * The arm's Overpass client: the food and settlement queries can take a minute in a big city, past the default 30 s; and
 * the public server answers *"at capacity"* (502) asking for exponential backoff (S187: the draw's first pin, three times
 * in 9 s), so eight attempts 5 → 640 s apart (S187's batch outlasted six on one pin). A 429 that outlasts them is still the HARNESS FAULT that stops the batch.
 */
fun openDataOverpassClient(): OverpassClient = OverpassClient(
    HttpClient {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true; isLenient = true }) }
        install(HttpTimeout) {
            requestTimeoutMillis = 120_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 120_000
        }
    },
    attempts = 8,
    backoffMs = { k -> 5_000L shl (k - 1) },
)
