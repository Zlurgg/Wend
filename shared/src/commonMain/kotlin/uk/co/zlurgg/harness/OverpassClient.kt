package uk.co.zlurgg.harness

import uk.co.zlurgg.platform.Log
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

// S66 — @Serializable so a captured batch of random anchors can be persisted (ab-anchors.json) and
// replayed EXACTLY against both prompt versions for the place-matched prompt-review A/B.
@Serializable
data class Anchor(
    val label: String,
    val lat: Double,
    val lng: Double,
    val jitterRadiusKm: Double,
    val valid: Boolean = true,
    // Session 46 — a pre-resolved Wikivoyage article title. The curated corpora leave this null and
    // resolve by label-search (WikivoyagePrimaryFetcher.resolveArticle); a RandomWikivoyageAnchorPicker
    // pull already knows + validated its exact title, so it sets this and resolution skips the fuzzy
    // `list=search` (which would waste a call AND risk resolving a different article than validated).
    val resolvedTitle: String? = null,
    /**
     * S187 — a coverage pin's settlement (`agentic-open` decisions 1 and 6): set, the anchor IS that settlement, and the game
     * is off the wiki end to end — its menu is the arm's open data and Wikivoyage is never resolved. Null on every other anchor.
     */
    val open: OpenPin? = null,
    /**
     * S188 — **this row's search centre** (`pin-variety`): one of the article's own geotagged listings, drawn before any arm
     * runs (`wend-gen vary-pins`). The answer stays [lat]/[lng]; only an arm with `pinCentre` reads the centre. Null on
     * every other anchor.
     */
    val centre: PinCentre? = null,
) {
    /**
     * S188 — the row's own key: `label#k` on a centred row, else the label. Seeds key on it, so an anchor's rows differ by
     * the sampler on every arm; the frozen weather and the open arm's food stay on the label, so the arms pair on them.
     */
    val rowKey: String get() = centre?.let { "$label#${it.k}" } ?: label
}

/** S188 — a row's search centre (`pin-variety` decision 3). [fallback]: too few geotagged listings, so the row plays the fixed pin. */
@Serializable
data class PinCentre(
    val k: Int,
    val lat: Double,
    val lng: Double,
    /** The listing drawn as the centre; on a fallback, why there is none. */
    val listing: String,
    @kotlinx.serialization.SerialName("km_from_answer") val kmFromAnswer: Double,
    val fallback: Boolean = false,
) {
    /** The centre an arm searches from: null on a fallback, so the row plays exactly what the fixed pin plays. */
    val searchFrom: PinCentre? get() = takeUnless { fallback }
}

object UkAnchors {
    // Seed list: mix of cities, national parks, places of interest.
    // Expand to 50–100 entries post-prototype; eight is enough to see variance.
    val seed: List<Anchor> = listOf(
        Anchor("Bristol harbourside", 51.4500, -2.5980, 1.5),
        Anchor("Edinburgh Old Town", 55.9486, -3.1903, 1.2),
        Anchor("Snowdonia / Llanberis", 53.1162, -4.1281, 3.0),
        Anchor("Lake District / Keswick", 54.6013, -3.1372, 2.5),
        Anchor("Whitstable", 51.3614, 1.0294, 1.5),
        Anchor("York", 53.9590, -1.0815, 1.2),
        Anchor("Cornwall / St Ives", 50.2084, -5.4910, 1.5),
        Anchor("Cambridge", 52.2053, 0.1218, 1.5),
    )
}

/**
 * Session 18 (thread E, Step A) — multi-country corpus for the country-scope guesser-eval.
 *
 * Keeps every UK anchor (each answers "United Kingdom"; gives the within-country spread + the
 * region/town ladder rungs) and adds one distinctive place per new country (each answers its
 * own country; gives the cross-country spread the COUNTRY rung needs — the UK-only S16 batch
 * reads a flat 100% at country level, which is exactly why Step A exists). Pip's narrative
 * stays town-level rich; only the guess target widens to country.
 *
 * Labels are the PRIMARY Wikivoyage resolver — each was verified live to resolve to its city
 * article with full See/Do/Eat sections (coords are the geo fallback only). Country ground-truth
 * is tracked in the Step B analysis / Step C grading config, not on [Anchor] (kept unchanged per
 * the engineering bar — no field needed until the runner grades the ladder).
 *
 *   Kyoto → Japan · Lyon → France · Fez → Morocco · Salvador → Brazil ·
 *   New Orleans → USA · Sydney → Australia
 */
object MultiCountryAnchors {
    val corpus: List<Anchor> = UkAnchors.seed + listOf(
        Anchor("Kyoto", 35.0116, 135.7681, 1.5),
        Anchor("Lyon", 45.7640, 4.8357, 1.5),
        Anchor("Fez", 34.0610, -4.9787, 1.5),
        Anchor("Salvador", -12.9777, -38.5016, 1.5),
        // Session 30 — more continents for the place-as-variety + UK-stone-gradient probe. Just
        // dropped in; Pip writes whatever the article supports. Both resolve to articles with
        // plenty to do (the only bar that matters).
        Anchor("New Orleans", 29.9511, -90.0715, 1.5),
        Anchor("Sydney", -33.8688, 151.2093, 1.5),
    )
}

fun Anchor.jitter(random: Random = Random.Default): Pair<Double, Double> {
    // Uniform random point inside a circle of jitterRadiusKm around (lat, lng).
    val rDeg = jitterRadiusKm / 111.0
    val w = rDeg * sqrt(random.nextDouble())
    val t = 2 * PI * random.nextDouble()
    val dLat = w * cos(t)
    val dLng = w * sin(t) / cos(lat * PI / 180)
    return (lat + dLat) to (lng + dLng)
}

@Serializable
private data class OverpassResponse(val elements: List<OsmElement> = emptyList())

@Serializable
data class OsmElement(
    val type: String,
    val id: Long,
    val lat: Double? = null,
    val lon: Double? = null,
    val center: Center? = null,
    val tags: Map<String, String> = emptyMap(),
)

@Serializable
data class Center(val lat: Double, val lon: Double)

private const val USER_AGENT = WEND_USER_AGENT

// Public Overpass main instance. Other mirrors tested (overpass.osm.ch, overpass.kumi.systems,
// overpass.private.coffee) either have sparse UK data or were unresponsive — overpass-api.de
// is the only reliable source for our nwr-union query against UK coordinates.
private const val OVERPASS_ENDPOINT = "https://overpass-api.de/api/interpreter"

private val json = Json { ignoreUnknownKeys = true; isLenient = true }

// DEV-ONLY / HARNESS-ONLY. Overpass is NOT on the game path — the playable loop moved to
// random-Wikivoyage in S14a (article resolve + listing-section slice; see WendApplication's game
// wiring). This client (and LiveOverpassFetcher) survive solely to power the harness's live-Overpass
// batch button. The map-pin answer coord comes from Wikivoyage {{geo}} (AnchorPicker.parseGeo), not
// here. Track-B (clean product build) should NOT port Overpass. NB: the `Anchor` data class above is
// the exception — it's used everywhere and just happens to be declared in this file.
class OverpassClient(
    private val client: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 10_000
            socketTimeoutMillis = 30_000
        }
    },
    /** S187 — attempts per query, and the wait before attempt k (k ≥ 1). The default is every prior caller's 3 at 3 s / 6 s. */
    private val attempts: Int = 3,
    private val backoffMs: (Int) -> Long = { k -> 3_000L * k },
) : AutoCloseable {

    data class Result(val query: String, val rawBody: String, val elements: List<OsmElement>)

    suspend fun nearbyFeatures(lat: Double, lng: Double, radiusM: Int = 600): List<OsmElement> =
        nearbyFeaturesDetailed(lat, lng, radiusM).elements

    suspend fun nearbyFeaturesDetailed(lat: Double, lng: Double, radiusM: Int = 600): Result {
        val query = """
            [out:json][timeout:25];
            (
              nwr(around:$radiusM,$lat,$lng)[amenity];
              nwr(around:$radiusM,$lat,$lng)[tourism];
              nwr(around:$radiusM,$lat,$lng)[leisure];
              nwr(around:$radiusM,$lat,$lng)[historic];
              nwr(around:$radiusM,$lat,$lng)[natural];
              nwr(around:$radiusM,$lat,$lng)[route=ferry];
              way(around:$radiusM,$lat,$lng)[highway~"path|footway"];
            );
            out center tags 60;
        """.trimIndent()
        return query(query)
    }

    /**
     * S187 — any Overpass QL, with the same retries: the `agentic-open` arm's settlement and food queries (`OpenData.kt`).
     * The arm's courtesy rule is one query per pin, serial (decision 5); retries here are the transport's, never a second query.
     */
    suspend fun query(query: String): Result {
        var lastError: Throwable? = null
        // 3 attempts with backoff (0s, 3s, 6s). Overpass-api.de occasionally returns 504
        // when busy; transient retries clear it most of the time.
        repeat(attempts) { attempt ->
            try {
                val (body, elements) = queryEndpoint(OVERPASS_ENDPOINT, query)
                return Result(query, body, elements)
            } catch (t: Throwable) {
                Log.w("Overpass", "attempt ${attempt + 1} failed: ${t.message?.take(80)}")
                lastError = t
                if (attempt < attempts - 1) delay(backoffMs(attempt + 1))
            }
        }
        throw IllegalStateException(
            "Overpass exhausted retries: ${lastError?.message}",
            lastError,
        )
    }

    private suspend fun queryEndpoint(endpoint: String, query: String): Pair<String, List<OsmElement>> {
        val response = client.post(endpoint) {
            headers {
                append(HttpHeaders.UserAgent, USER_AGENT)
                append(HttpHeaders.Accept, "application/json")
            }
            setBody(query)
        }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            error("HTTP ${response.status.value}: ${body.take(200).replace('\n', ' ')}")
        }
        val trimmed = body.trimStart()
        if (!trimmed.startsWith("{")) {
            error("non-JSON body (likely rate limit or query timeout): ${trimmed.take(200).replace('\n', ' ')}")
        }
        val elements = json.decodeFromString<OverpassResponse>(body).elements
        return body to elements
    }

    override fun close() {
        client.close()
    }
}

// OSM `name` is whatever the local mappers wrote — often local script, sometimes shouty
// caps, sometimes a duplicated category prefix ("CAFE Bar Arsenale"). Pip's postcards
// should read English-first where possible, with caps tamed; we never invent
// transliteration where OSM doesn't store one. Probe 3 introduces this — see
// docs/handovers/session-10-personas-as-domains.md.
//
// Preference order: name:en → int_name → name. Returns null only when no name tag exists.
internal fun displayName(tags: Map<String, String>): String? {
    val raw = (tags["name:en"] ?: tags["int_name"] ?: tags["name"])
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: return null
    return raw
        .let(::stripLeadingCategoryPrefix)
        .let(::tameShoutyRuns)
        .trim()
        .takeIf { it.isNotEmpty() }
}

// Leading ALL-CAPS word that names the category we're already prepending in
// toMenuPhrase ("RESTAURANT" / "CAFE" / "PUB" / etc.) — strip it so we don't get
// "a restaurant, RESTAURANTいこい". Only fires when the prefix is *all-uppercase
// ASCII* (the OSM mapper's shouty mistake we're correcting). Mixed-case "Cafe Olé"
// is left untouched — that's an intentional name. "CAFE" alone with no follower
// also passes through (then gets case-tamed downstream into "Cafe").
private val LEADING_CATEGORY_WORDS = setOf(
    "RESTAURANT", "RESTAURANTE",
    "CAFE", "CAFÉ", "CAFETERIA",
    "BAR", "PUB",
    "BAKERY",
    "MUSEUM",
    "LIBRARY",
    "HOTEL", "INN",
    "SHOP", "STORE",
)

private val LEADING_PREFIX_REGEX = Regex("^([A-Z]{2,})[\\s\\-]*(.+)$")

private fun stripLeadingCategoryPrefix(s: String): String {
    val match = LEADING_PREFIX_REGEX.find(s) ?: return s
    val (prefix, rest) = match.destructured
    return if (prefix in LEADING_CATEGORY_WORDS && rest.isNotBlank()) rest.trim() else s
}

// Runs of 4+ uppercase ASCII letters → title-case. Preserves short acronyms (≤3 chars
// like "BBC", "V&A") and any non-ASCII script. "TONY'S DINER" → "Tony's Diner";
// "BBC Studios" → "BBC Studios" (untouched). The trailing `(?:'[A-Z]+)?` swallows a
// possessive cluster like "'S" so it title-cases with the rest of the word.
private val SHOUTY_RUN_REGEX = Regex("[A-Z]{4,}(?:'[A-Z]+)?")

private fun tameShoutyRuns(s: String): String =
    SHOUTY_RUN_REGEX.replace(s) { match ->
        match.value[0] + match.value.substring(1).lowercase()
    }

// Convert one OSM element into a single natural-language menu line, or null if we don't
// have a good phrasing for its tags. Kept inline + sprawling on purpose — this is the
// part of the pipeline that will need iteration once we see real Overpass output.
fun OsmElement.toMenuPhrase(): String? {
    val name = displayName(tags)
    val withName: (String) -> String = { kind -> name?.let { "$kind, $it" } ?: "a $kind" }
    return when {
        tags["amenity"] == "cafe" -> withName("café")
        tags["amenity"] == "pub" -> withName("pub")
        tags["amenity"] == "restaurant" -> withName("restaurant")
        tags["amenity"] == "bakery" -> withName("bakery")
        tags["amenity"] == "library" -> withName("library")
        tags["amenity"] == "bench" -> "a bench by the way"
        tags["amenity"] == "post_box" -> "a post box on the corner"
        tags["amenity"] == "drinking_water" -> "a tap of drinking water"
        tags["amenity"] == "ice_cream" -> withName("ice-cream shop")
        tags["amenity"] == "place_of_worship" -> withName("chapel")
        tags["amenity"] == "fountain" -> "a small fountain"
        tags["amenity"] == "bicycle_rental" -> "bicycles for hire here"
        tags["tourism"] == "viewpoint" -> "a viewpoint just up the way"
        tags["tourism"] == "museum" -> withName("museum")
        tags["tourism"] == "gallery" -> withName("small gallery")
        tags["tourism"] == "information" -> "an information board"
        tags["tourism"] == "attraction" -> name?.let { "$it, an attraction worth a stop" }
            ?: "a local attraction"
        tags["tourism"] == "artwork" -> name?.let { "an artwork called $it" } ?: "a piece of public art"
        tags["leisure"] == "park" -> withName("park")
        tags["leisure"] == "garden" -> withName("garden")
        tags["leisure"] == "playground" -> "a playground with empty swings"
        tags["leisure"] == "nature_reserve" -> withName("nature reserve")
        tags["leisure"] == "pitch" -> "a sports pitch where someone is playing"
        tags["historic"] == "memorial" -> name?.let { "a memorial to $it" } ?: "a memorial"
        tags["historic"] == "monument" -> withName("monument")
        tags["historic"] == "ruins" -> name?.let { "the ruins of $it" } ?: "old ruins"
        tags["historic"] == "castle" -> name?.let { "the castle at $it" } ?: "an old castle"
        tags["historic"] == "archaeological_site" -> "an old archaeological site"
        tags["natural"] == "peak" -> name?.let { "the peak of $it" } ?: "a high point with a name"
        tags["natural"] == "tree" -> name?.let { "a notable tree called $it" } ?: "a notable tree"
        tags["natural"] == "spring" -> "a spring of fresh water"
        tags["natural"] == "water" -> name?.let { "$it — water" } ?: "open water"
        tags["natural"] == "beach" -> withName("beach")
        tags["natural"] == "cave_entrance" -> "the mouth of a cave"
        tags["route"] == "ferry" -> tags["to"]?.let { "a ferry to $it" }
            ?: name?.let { "the $it ferry" }
            ?: "a small ferry leaving from the harbour"
        tags["highway"] == "path" || tags["highway"] == "footway" ->
            name?.let { "a path called $it" } ?: "a quiet footpath"
        else -> null
    }
}

// Preprocess the raw Overpass response into a short menu — capped, de-duplicated.
fun buildMenu(elements: List<OsmElement>, max: Int = 10): List<String> {
    return elements.asSequence()
        .mapNotNull { it.toMenuPhrase() }
        .distinct()
        .take(max)
        .toList()
}
