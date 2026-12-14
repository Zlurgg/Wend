package uk.co.zlurgg.game.agentic

import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import uk.co.zlurgg.game.ArmRails
import uk.co.zlurgg.game.bearingDegrees
import uk.co.zlurgg.game.haversineKm
import uk.co.zlurgg.game.stableSeedFor
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.ItineraryContext
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.capStopDescription
import uk.co.zlurgg.harness.formatLongDate
import uk.co.zlurgg.platform.Log

/*
 * S186 — **the MapKit arm** (`session-186-kickoff`; the shape is the user's, S185, `mapkit-step0`). Built OFF behind
 * [ArmRails.agenticList], on top of [ArmRails.agenticDay].
 *
 * 1. **The harness pre-fetches the list**: MapKit's reverse geocode and two region-bounded searches (*things to do*,
 *    *restaurant*), each widened once when it comes back with fewer places than the list feeds (S185: Bromo, 3 → 25).
 * 2. **Pass 1 plans from the list with no tools** (`tools: "none"`): name, category, km and direction in the user line, the
 *    spike's shape. Its window holds the prompt and the list, nothing else (a cap that answers in text is not a cap, S185).
 * 3. **The harness fetches each chosen stop's detail**: Wikipedia first (main's source, the lead section), the first search
 *    result within [DETAIL_MAX_KM] of the stop's own MapKit coordinates; the web only when that misses. Never a distance.
 * 4. **Pass 2 is main's writer, unchanged**, fed the three stops as the agentic arm feeds them. No distance or figure reaches
 *    it (S173): the list's km stay in pass 1, and a `what` sentence carrying a figure is dropped whole before it is fed.
 *
 * Kotlin decides every call and owns every number; `fm-writer`'s `harness` request only fetches, and every call is kept
 * verbatim in [ListRecord].
 */

/** Pass 1's system line: [PLANNER_SYSTEM]'s first sentence. Its second (*"Use the tools …"*) has no tools to name here. */
const val LIST_PLANNER_SYSTEM = "You are a helpful assistant that plans days out."

/** `fm-writer`'s empty tool set (S186). */
const val LIST_TOOLS = "none"

/** The search radius: S185 step 0's, right for a town. */
const val LIST_RADIUS_M = 5_000.0

/** The radius a sparse search is widened to (S185: Bromo 3 at 5 km, 25 at 15 km). */
const val LIST_WIDE_RADIUS_M = 15_000.0

/** The two searches and how many of each the list feeds (the spike's 10 + 6). A search with fewer is widened once. */
const val LIST_SIGHTS_QUERY = "things to do"
const val LIST_EATS_QUERY = "restaurant"
const val LIST_SIGHTS = 10
const val LIST_EATS = 6

/** The list's two headings, the spike's words. */
const val LIST_SIGHTS_HEADING = "Places near there, with how far away they are:"
const val LIST_EATS_HEADING = "Somewhere to eat:"

/** Wikipedia search results looked at per stop. */
const val DETAIL_WIKI_RESULTS = 5

/**
 * An article counts as the stop's only if its coordinates are within this of the stop's MapKit coordinates. Measured on
 * the S184 Paris list (S186): Notre-Dame, Tour Saint-Jacques and the Institut du monde arabe are 0–0.5 km from their
 * articles; *Au Vieux Paris* searched to *Jardin de Tivoli, Paris*, 2.9 km away. 1 km keeps the first and drops the second.
 */
const val DETAIL_MAX_KM = 1.0

/** One harness call, as `fm-writer` takes it. The caller owns every number. */
@Serializable
data class HarnessRequest(
    val call: String,
    val lat: Double? = null,
    val lng: Double? = null,
    @SerialName("radius_m") val radiusM: Double? = null,
    val query: String? = null,
    val limit: Int? = null,
    @SerialName("snippet_chars") val snippetChars: Int? = null,
)

/** What a harness call returned: the call, verbatim, and a HARNESS FAULT when there was one (throttle, key, quota). */
data class HarnessOutcome(val call: PlannerToolCall, val fault: String? = null)

/**
 * The transport [MapKitPlaceSource] fetches through: one recorded call per request. The generator's is `FmWriterNarrator`
 * (`fm-writer`'s host MapKit, Wikipedia and Tavily); tests use a fake. An in-app iOS source would be another transport.
 */
fun interface PlaceHarness {
    suspend fun call(request: HarnessRequest): HarnessOutcome
}

/**
 * S190 — **a platform's place source for the list arm** (`agentic-seam` decision 3: the travel-style arm on both platforms).
 * What the arm needs from a platform, and nothing of how: [list], the places around a pin, and [detail], what to feed for
 * the one the plan picked. [MapKitPlaceSource] is iOS's (MapKit's list, Wikipedia within [DETAIL_MAX_KM] then the web);
 * an Android source is a second implementation of this, never a fork of the arm. A HARNESS FAULT is thrown as
 * [PlaceFault] carrying the calls made so far, so the record keeps the call that tripped it.
 */
interface PlaceSource {
    /** ① The list around the pin: where it is, up to [LIST_SIGHTS] sights and [LIST_EATS] eats, every call in order. */
    suspend fun list(lat: Double, lng: Double): PlaceList

    /** ③ A planned stop's detail: [name] the list's name when it matched [item] (else the plan's), [whereText] the list's. */
    suspend fun detail(name: String, item: ListItem?, whereText: String?): PlaceDetail
}

/** What [PlaceSource.list] found. [widened] are the queries that came back sparse and were re-run wider. */
data class PlaceList(
    val whereText: String?,
    val sights: List<ListItem>,
    val eats: List<ListItem>,
    val widened: List<String>,
    val calls: List<PlannerToolCall>,
)

/** What [PlaceSource.detail] found: a [source] and its text, or no source (the stop is fed by name), and every call. */
data class PlaceDetail(
    val source: String? = null,
    val sourceTitle: String? = null,
    val sourceUrl: String? = null,
    val sourceKm: Double? = null,
    val rawText: String? = null,
    val fedText: String? = null,
    val droppedSentences: List<String> = emptyList(),
    val calls: List<PlannerToolCall> = emptyList(),
)

/** A HARNESS FAULT inside a [PlaceSource] call: [error] starts with [HARNESS_FAULT]; [calls] are the stage's calls so far. */
class PlaceFault(val error: String, val calls: List<PlannerToolCall>, val whereText: String? = null) : RuntimeException(error)

/**
 * S186 — **the MapKit place source**, over `fm-writer`'s harness ([PlaceHarness]): the reverse geocode and two region-bounded
 * searches (*things to do*, *restaurant*), each widened once when it comes back with fewer places than the list feeds; then
 * each stop's detail, Wikipedia first (the first search result within [DETAIL_MAX_KM] of the stop's own MapKit coordinates),
 * the web only when that misses. Kotlin decides every call and owns every number.
 */
class MapKitPlaceSource(private val harness: PlaceHarness) : PlaceSource {

    private suspend fun fetch(r: HarnessRequest, into: MutableList<PlannerToolCall>, whereText: String?): PlannerToolCall {
        val out = harness.call(r)
        into += out.call
        out.fault?.let { throw PlaceFault(it.takeIf { f -> f.startsWith(HARNESS_FAULT) } ?: "$HARNESS_FAULT — $it", into.toList(), whereText) }
        return out.call
    }

    override suspend fun list(lat: Double, lng: Double): PlaceList {
        val calls = mutableListOf<PlannerToolCall>()
        val where = whereFromReverse(fetch(HarnessRequest("mapkit_reverse", lat, lng), calls, null).output)
        val widened = mutableListOf<String>()
        suspend fun search(query: String, want: Int): List<ListItem> {
            val near = listItems(fetch(HarnessRequest("mapkit_search", lat, lng, LIST_RADIUS_M, query), calls, where).output, lat, lng)
            if (near.size >= want) return near.take(want)
            widened += query
            val wide = listItems(fetch(HarnessRequest("mapkit_search", lat, lng, LIST_WIDE_RADIUS_M, query), calls, where).output, lat, lng)
            // S186 review — the near places stay on top; the wider search only fills the list after them.
            val seen = near.map { it.name.lowercase() }.toMutableSet()
            return (near + wide.filter { seen.add(it.name.lowercase()) }).take(want)
        }
        val sights = search(LIST_SIGHTS_QUERY, LIST_SIGHTS)
        val eats = search(LIST_EATS_QUERY, LIST_EATS)
        return PlaceList(where, sights, eats, widened.toList(), calls.toList())
    }

    override suspend fun detail(name: String, item: ListItem?, whereText: String?): PlaceDetail {
        val calls = mutableListOf<PlannerToolCall>()
        val townWords = whereText?.split(", ").orEmpty().map { it.trim() }.filter { it.isNotEmpty() }
        if (item != null) {
            val hit = pickWikiHit(wikiHits(fetch(HarnessRequest("wiki_search", query = name, limit = DETAIL_WIKI_RESULTS), calls, whereText).output), item, townWords)
            if (hit != null) {
                val (fed, dropped) = fedDetail(hit.first.extract, name)
                if (fed != null) {
                    return PlaceDetail(
                        source = "wikipedia", sourceTitle = hit.first.title, sourceKm = hit.second,
                        rawText = hit.first.extract, fedText = fed, droppedSentences = dropped, calls = calls.toList(),
                    )
                }
            }
        }
        val town = item?.city ?: whereText
        val q = listOfNotNull(name, town).joinToString(", ")
        val web = pickWebHit(webHits(fetch(HarnessRequest("web_search", query = q, snippetChars = PLANNER_SNIPPET_CHARS), calls, whereText).output), name)
        if (web != null) {
            val (fed, dropped) = fedDetail(stripWebMarkup(web.snippet), name)
            if (fed != null) {
                return PlaceDetail(
                    source = "web", sourceTitle = web.title, sourceUrl = web.url, rawText = web.snippet, fedText = fed,
                    droppedSentences = dropped, calls = calls.toList(),
                )
            }
        }
        return PlaceDetail(calls = calls.toList())
    }
}

/** One MapKit place, with its distance and direction from the pin computed here (never by the model, never by Swift). */
@Serializable
data class ListItem(
    val name: String,
    val category: String? = null,
    val lat: Double,
    val lng: Double,
    val city: String? = null,
    val km: Double,
    val direction: String,
)

/** Where a planned stop sat in the list: the block and its 1-based position (the position row, S163/S169). */
@Serializable
data class ListSlot(val block: String, val position: Int)

const val SLOT_SIGHTS = "see"
const val SLOT_EATS = "eat"

/** One planned stop under the MapKit arm: where it came from, what was fetched for it, and what pass 2 was fed. */
@Serializable
data class StopDetail(
    val name: String,
    /** The planner's `what`, verbatim. */
    val what: String,
    /** [what] with every sentence carrying a figure dropped whole; null when nothing was left (no plan line is fed). */
    @SerialName("fed_what") val fedWhat: String? = null,
    @SerialName("what_dropped") val whatDropped: List<String> = emptyList(),
    /** Null = the stop is not on the list (off-list, counted). */
    val slot: ListSlot? = null,
    /** The list item the stop matched, when it matched one. */
    val item: ListItem? = null,
    /** `wikipedia`, `web`, or null when neither found anything (the stop is fed by name and plan line alone, counted). */
    val source: String? = null,
    @SerialName("source_title") val sourceTitle: String? = null,
    @SerialName("source_url") val sourceUrl: String? = null,
    /** The article's distance from the stop's MapKit coordinates (Wikipedia only). */
    @SerialName("source_km") val sourceKm: Double? = null,
    @SerialName("raw_text") val rawText: String? = null,
    @SerialName("fed_text") val fedText: String? = null,
    @SerialName("dropped_sentences") val droppedSentences: List<String> = emptyList(),
    val calls: List<PlannerToolCall> = emptyList(),
)

/** Everything the MapKit arm's harness did, on the agentic record. */
@Serializable
data class ListRecord(
    @SerialName("where_text") val whereText: String? = null,
    /** The reverse geocode and every search, in order, verbatim (widened ones included). */
    val calls: List<PlannerToolCall> = emptyList(),
    val sights: List<ListItem> = emptyList(),
    val eats: List<ListItem> = emptyList(),
    /** The queries that came back sparse at [LIST_RADIUS_M] and were re-run at [LIST_WIDE_RADIUS_M]. */
    val widened: List<String> = emptyList(),
    val stops: List<StopDetail> = emptyList(),
    /** Planned stops on no list line. */
    @SerialName("off_list") val offList: Int = 0,
    /** Stops neither Wikipedia nor the web described. */
    val undetailed: Int = 0,
    /** Stops whose `what` lost a sentence to a figure. */
    @SerialName("what_figures_dropped") val whatFiguresDropped: Int = 0,
    @SerialName("detail_credits") val detailCredits: Int = 0,
)

private val ListJson = Json { ignoreUnknownKeys = true }

/** `NationalPark` → `national park`; blank → null. */
internal fun categoryWords(raw: String?): String? {
    val r = raw?.trim().orEmpty()
    if (r.isEmpty()) return null
    return r.replace(Regex("""(?<=[a-z])(?=[A-Z])"""), " ").lowercase()
}

private val COMPASS = listOf("north", "northeast", "east", "southeast", "south", "southwest", "west", "northwest")

/** A bearing in degrees as one of eight compass words. */
internal fun compassWord(degrees: Double): String = COMPASS[(((degrees % 360 + 360) % 360 + 22.5) / 45).toInt() % 8]

/** One decimal, the spike's format: `0.3`, `11.7`. */
internal fun oneDecimal(km: Double): String {
    val t = (km * 10).roundToInt()
    return "${t / 10}.${t % 10}"
}

/** A `mapkit_search` output as list items, in MapKit's order (relevance), with km and direction from the pin. */
internal fun listItems(output: String, pinLat: Double, pinLng: Double): List<ListItem> {
    val items = runCatching { ListJson.parseToJsonElement(output).jsonObject["items"]?.jsonArray }.getOrNull() ?: return emptyList()
    return items.mapNotNull { e ->
        val o = e as? JsonObject ?: return@mapNotNull null
        val name = o["name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val lat = o["lat"]?.jsonPrimitive?.doubleOrNull
        val lng = o["lng"]?.jsonPrimitive?.doubleOrNull
        if (name.isEmpty() || lat == null || lng == null) return@mapNotNull null
        ListItem(
            name = name,
            category = categoryWords(o["category"]?.jsonPrimitive?.contentOrNull),
            lat = lat, lng = lng,
            city = o["city"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() },
            km = haversineKm(pinLat, pinLng, lat, lng),
            direction = compassWord(bearingDegrees(pinLat, pinLng, lat, lng)),
        )
    }
}

/** `- Name (category), 1.2 km east`, the spike's line; no category, no brackets; no direction (S187: no coordinates), none. */
internal fun listLine(item: ListItem): String =
    "- ${item.name}${item.category?.let { " ($it)" }.orEmpty()}, ${oneDecimal(item.km)} km${if (item.direction.isEmpty()) "" else " ${item.direction}"}"

/**
 * What the place is called, from the reverse geocode: MapKit's city-with-context (*"Paris, France"*), else the place's own
 * name (a park pin has no city: *"Bromo Tengger Semeru National Park"*). Null when the lookup said neither.
 */
internal fun whereFromReverse(output: String?): String? {
    val o = output?.let { runCatching { ListJson.parseToJsonElement(it).jsonObject }.getOrNull() } ?: return null
    fun f(k: String) = o[k]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
    return f("city") ?: f("name")
}

/**
 * Pass 1's user line: [plannerUserPrompt]'s sentence with the place named, then the list (the S185 spike's shape, which
 * read 0 wrong towns of 7). The where() tool told the S184/S185 planner the place; with no tools, the line does.
 */
fun listUserPrompt(lat: Double, lng: Double, localDate: String?, where: String?, sights: List<ListItem>, eats: List<ListItem>): String =
    buildString {
        val day = formatLongDate(localDate)?.let { " for today, $it" } ?: " for today"
        append("Plan me a day out at $lat, $lng${where?.let { " ($it)" }.orEmpty()}$day: ")
        append("three places to go there, one of them somewhere to eat or drink.")
        if (sights.isNotEmpty()) {
            append("\n\n").append(LIST_SIGHTS_HEADING)
            sights.forEach { append('\n').append(listLine(it)) }
        }
        if (eats.isNotEmpty()) {
            append("\n\n").append(LIST_EATS_HEADING)
            eats.forEach { append('\n').append(listLine(it)) }
        }
    }

/**
 * The list line a planned stop came from: an exact name (folding case and diacritics) first, then one name inside the
 * other as a whole phrase; sights before eats, each in list order. Null = off the list.
 */
internal fun matchToList(stop: String, sights: List<ListItem>, eats: List<ListItem>): Pair<ListSlot, ListItem>? {
    val all = sights.mapIndexed { k, it -> ListSlot(SLOT_SIGHTS, k + 1) to it } + eats.mapIndexed { k, it -> ListSlot(SLOT_EATS, k + 1) to it }
    fun same(a: String, b: String) = namesIn(a, b) && namesIn(b, a)
    fun words(s: String) = s.trim().split(Regex("""\s+""")).size
    // S186 review — the contained name must carry at least half the longer one's words: *Notre-Dame* in *Notre-Dame Cathedral*
    // and *Au Vieux Paris* in *Au Vieux Paris d'Arcole* match; a bare *Parc* inside *Parc de la Villette Cafe* does not.
    fun inside(short: String, long: String) = namesIn(long, short) && words(short) * 2 >= words(long)
    return all.firstOrNull { same(it.second.name, stop) }
        ?: all.firstOrNull { inside(it.second.name, stop) || inside(stop, it.second.name) }
}

private val DIGIT = Regex("""\d""")

/**
 * The planner's `what` with every sentence carrying a figure dropped WHOLE (S173; the spike's plans copied *"located 0.2 km
 * southeast"*), and the dropped ones. Whole sentences, never figures cut out (S125). Null when nothing is left.
 */
internal fun figureFreeWhat(what: String): Pair<String?, List<String>> {
    val (dropped, kept) = sentencesOf(what.trim()).partition { DIGIT.containsMatchIn(it) }
    val text = kept.joinToString("").trim().replace(Regex("""\s{2,}"""), " ")
    return text.ifEmpty { null } to dropped.map { it.trim() }
}

/** One Wikipedia search result from `wiki_search`. */
internal data class WikiHit(val index: Int, val title: String, val lat: Double?, val lng: Double?, val extract: String)

internal fun wikiHits(output: String): List<WikiHit> {
    val pages = runCatching { ListJson.parseToJsonElement(output).jsonObject["pages"]?.jsonArray }.getOrNull() ?: return emptyList()
    return pages.mapNotNull { e ->
        val o = e as? JsonObject ?: return@mapNotNull null
        WikiHit(
            index = o["index"]?.jsonPrimitive?.intOrNull ?: 0,
            title = o["title"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            lat = o["lat"]?.jsonPrimitive?.doubleOrNull,
            lng = o["lng"]?.jsonPrimitive?.doubleOrNull,
            extract = o["extract"]?.jsonPrimitive?.contentOrNull.orEmpty(),
        )
    }.sortedBy { it.index }
}

/**
 * The stop's article: the first search result with coordinates within [DETAIL_MAX_KM] of [item], an intro, and a title
 * that is not the town itself (a central restaurant's search can return the city's own article, which sits inside a
 * kilometre of it; the town is never a stop, S183). Null = Wikipedia missed.
 */
internal fun pickWikiHit(hits: List<WikiHit>, item: ListItem, townWords: List<String>): Pair<WikiHit, Double>? =
    hits.firstNotNullOfOrNull { h ->
        if (h.lat == null || h.lng == null || h.extract.isBlank()) return@firstNotNullOfOrNull null
        if (townWords.any { namesIn(it, h.title) && namesIn(h.title, it) }) return@firstNotNullOfOrNull null
        if (!sharesNameWord(item, h.title, townWords)) return@firstNotNullOfOrNull null
        val km = haversineKm(item.lat, item.lng, h.lat, h.lng)
        if (km <= DETAIL_MAX_KM) h to km else null
    }

/**
 * S186 review — the article's title carries a word of the stop's own name (four letters or more, not one of its category's
 * words): *Notre-Dame Cathedral* → *Notre-Dame de Paris*; a café next to the Eiffel Tower does not get the tower's article.
 */
internal fun sharesNameWord(item: ListItem, title: String, townWords: List<String> = emptyList()): Boolean {
    val category = item.category?.split(' ').orEmpty().toSet()
    // Nor the town's: *Au Vieux Paris* shares *Paris* with every *"…, Paris"* article within a kilometre (S186 smoke).
    val town = townWords.flatMap { it.split(' ') }.map { it.lowercase() }.toSet()
    val words = item.name.split(Regex("""[\s,()]+""")).map { it.trim('\'', '\u2019', '.') }
        .filter { it.length >= 4 && it.lowercase() !in category && it.lowercase() !in town }
    return words.any { namesIn(title, it) }
}

/** One web result from `fm-writer`'s Tavily text: title, address, snippet. */
internal data class WebHit(val title: String, val url: String?, val snippet: String)

internal fun webHits(output: String): List<WebHit> {
    val results = mutableListOf<MutableList<String>>()
    for (line in output.lines()) {
        if (line.startsWith("- ")) results += mutableListOf(line.removePrefix("- ").trim())
        else if (line.isNotBlank()) results.lastOrNull()?.add(line.trim())
    }
    return results.map { r ->
        val url = r.drop(1).firstOrNull { it.startsWith("http://") || it.startsWith("https://") }
        WebHit(r.first(), url, r.drop(1).filterNot { it == url }.joinToString(" "))
    }
}

private val MARKDOWN_MARK = Regex("""(?<!\S)#+(?=\s|$)""")
private val HASHTAG = Regex("""(?<!\S)#\p{L}[\p{L}\p{N}_]*""")

/**
 * S186 smoke — a web snippet's markup as text: Tavily hands back Markdown heading marks (`# Au Vieux Paris d'Arcole Share ## …`)
 * and social hashtags (`#Malang #IndonesiaTravel`). Markup is decoded at the fetch, as an HTML entity is (S123); words stay.
 */
internal fun stripWebMarkup(s: String): String =
    HASHTAG.replace(MARKDOWN_MARK.replace(s, " "), " ").replace(Regex("""\s{2,}"""), " ").trim()

/** The first web result that names the stop in its title or snippet (the agentic arm's provenance rule, §4). */
internal fun pickWebHit(hits: List<WebHit>, stop: String): WebHit? =
    hits.firstOrNull { it.snippet.isNotBlank() && (namesIn(it.title, stop) || namesIn(it.snippet, stop)) }

/** A fetched text as pass 2 is fed it: debris dropped whole, from the sentence naming the stop, at the listing cap. */
internal fun fedDetail(raw: String, name: String): Pair<String?, List<String>> {
    val (kept, dropped) = dropListingDebris(raw)
    return kept.takeIf { it.isNotBlank() }?.let { capStopDescription(fromNamingSentence(it, name)) } to dropped
}

/**
 * S186 — **the list arm's pass 1 and detail, whole**, over any [PlaceSource] (S190). Throws [PlannerFailure] (carrying
 * everything done so far) on a HARNESS FAULT, which stops the batch, and on a plan that did not come back, which loses the
 * game, counted.
 */
suspend fun planFromList(
    lat: Double,
    lng: Double,
    localDate: String?,
    seed: Int,
    source: PlaceSource,
    planner: DayPlanner,
): AgenticRecord {
    var list = ListRecord()
    fun failed(error: String, request: PlannerRequest? = null) = PlannerFailure(
        AgenticRecord(
            request = request ?: PlannerRequest(lat, lng, localDate, list.whereText, null, LIST_PLANNER_SYSTEM, user = "", seed = seed, tools = LIST_TOOLS, cap = 0),
            calls = emptyList(), error = error, list = list,
        ),
    )

    // ① The list.
    val got = try {
        source.list(lat, lng)
    } catch (f: PlaceFault) {
        list = list.copy(whereText = f.whereText, calls = f.calls)
        throw failed(f.error)
    }
    val sights = got.sights
    val eats = got.eats
    list = list.copy(whereText = got.whereText, calls = got.calls, sights = sights, eats = eats, widened = got.widened)

    // ② Pass 1, no tools.
    val request = PlannerRequest(
        lat = lat, lng = lng, localDate = localDate, whereText = list.whereText, weatherText = null,
        system = LIST_PLANNER_SYSTEM,
        user = listUserPrompt(lat, lng, localDate, list.whereText, sights, eats),
        seed = seed, tools = LIST_TOOLS, cap = 0,
    )
    if (sights.isEmpty() && eats.isEmpty()) throw failed("NO LIST — MapKit returned no places at ${LIST_WIDE_RADIUS_M.toInt()} m", request)
    val outcome = planner.plan(request)
    val base = AgenticRecord(
        request = request, calls = outcome.calls, plan = outcome.stops, planRaw = outcome.rawText, error = outcome.error,
        transcriptTokens = outcome.transcriptTokens, contextSize = outcome.contextSize, durationMs = outcome.durationMs, list = list,
    )
    if (outcome.stops.isNullOrEmpty()) throw PlannerFailure(base.copy(error = outcome.error ?: "planner returned no plan"))

    // ③ Each stop's detail, from the source.
    val details = mutableListOf<StopDetail>()
    for (stop in outcome.stops) {
        val (fedWhat, whatDropped) = figureFreeWhat(stop.what)
        val match = matchToList(stop.name, sights, eats)
        val item = match?.second
        val d = StopDetail(stop.name, stop.what, fedWhat, whatDropped, match?.first, item)
        val found = try {
            source.detail(item?.name ?: stop.name, item, list.whereText)
        } catch (f: PlaceFault) {
            // A fault mid-detail keeps every stop so far and the plan: the batch stops, and the record says where.
            details += d.copy(calls = f.calls)
            throw PlannerFailure(base.copy(error = f.error, list = list.withStops(details), stops = provenances(details)))
        }
        details += d.copy(
            source = found.source, sourceTitle = found.sourceTitle, sourceUrl = found.sourceUrl, sourceKm = found.sourceKm,
            rawText = found.rawText, fedText = found.fedText, droppedSentences = found.droppedSentences, calls = found.calls,
        )
    }
    return base.copy(list = list.withStops(details), stops = provenances(details), unprovenanced = details.count { it.slot == null })
}

/**
 * S190 — **the list arm behind the seam** ([DayFeed]): the [PlaceSource]'s list from the jittered pin, pass 1 with no tools,
 * then each stop's detail. Seeded from the row, so a re-run of the anchor plans the same way.
 */
class ListDayFeed(
    private val source: PlaceSource?,
    private val planner: DayPlanner?,
    private val deterministicSeed: Boolean,
) : DayFeed {
    override suspend fun plan(anchor: Anchor, coord: JitteredCoord, ctx: ItineraryContext, progress: (String) -> Unit): AgenticRecord {
        progress("Pip is planning the day…")
        val seed = if (deterministicSeed) stableSeedFor(anchor.rowKey) else Random.nextInt(0, 900_000)
        val localDate = ctx.live?.localDate
        fun lost(error: String) = PlannerFailure(
            AgenticRecord(PlannerRequest(coord.lat, coord.lng, localDate, null, null, user = "", seed = seed), emptyList(), error = error),
        )
        val source = source ?: throw lost("$HARNESS_FAULT — no place source wired")
        val planner = planner ?: throw lost("$HARNESS_FAULT — no day planner wired")
        val record = planFromList(coord.lat, coord.lng, localDate, seed, source, planner)
        val l = record.list
        Log.i(
            TAG,
            "List plan for ${anchor.label}: ${l?.sights?.size} sights + ${l?.eats?.size} eats" +
                (if (l?.widened.isNullOrEmpty()) "" else " (widened ${l?.widened})") + " → " +
                (l?.stops?.joinToString(" · ") { "${it.name} [${it.slot?.let { s -> "${s.block}${s.position}" } ?: "OFF-LIST"}, ${it.source ?: "no detail"}]" }),
        )
        return record
    }
}

private fun ListRecord.withStops(details: List<StopDetail>) = copy(
    stops = details.toList(),
    offList = details.count { it.slot == null },
    undetailed = details.count { it.source == null },
    whatFiguresDropped = details.count { it.whatDropped.isNotEmpty() },
    detailCredits = details.sumOf { d -> d.calls.sumOf { it.credits ?: 0 } },
)

/** The stops as the agentic record feeds them ([AgenticRecord.fedStops]): the fetched text, and the figure-free plan. */
private fun provenances(details: List<StopDetail>) = details.map {
    StopProvenance(
        name = it.item?.name ?: it.name, what = it.fedWhat.orEmpty(), provenanced = it.slot != null,
        sourceTool = it.source, rawPassage = it.rawText, fedText = it.fedText, droppedSentences = it.droppedSentences,
    )
}
