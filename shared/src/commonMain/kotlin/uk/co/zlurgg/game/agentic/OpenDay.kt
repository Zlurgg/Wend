package uk.co.zlurgg.game.agentic

import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import uk.co.zlurgg.game.ArmRails
import uk.co.zlurgg.game.RecordSink
import uk.co.zlurgg.game.bearingDegrees
import uk.co.zlurgg.game.haversineKm
import uk.co.zlurgg.game.stableSeedFor
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.harness.FoodPlace
import uk.co.zlurgg.harness.ItineraryContext
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.MenuFetch
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.OPEN_RADIUS_KM
import uk.co.zlurgg.harness.OsmElement
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.harness.foodPlaces
import uk.co.zlurgg.platform.Log
import uk.co.zlurgg.platform.foldDiacritics

/*
 * S187 — **the `agentic-open` arm** (`docs/plans/agentic-open.md`): S186's lessons on open data, off the wiki. Built OFF
 * behind [ArmRails.agenticOpen], on top of [ArmRails.agenticDay].
 *
 * 1. **The sights list**: main's own near-pins (Wikidata per category, sitelinks-ranked, an enwiki article required), at
 *    [OPEN_RADIUS_KM] from the centre: the anchor's coordinate, which on a coverage pin IS the settlement (decision 1).
 * 2. **Food, by research bounded by OSM** (decision 3): one research session; its pick must be a named OSM food place
 *    inside the radius, joined on a name word, else rejected and the nearest named place fed by name.
 * 3. **Pick**: by list position ([OpenPicker.POSITION]); S187's second picker, the tool-free planner, was dropped at S190.
 * 4. **Detail by the harness**: a sight's own Wikipedia intro (it came with the near-pin), the food stop's research notes.
 * 5. **Pass 2 is main's writer, unchanged**, fed the stops as the agentic arm feeds them, with **no plan line**.
 *
 * Steps 1 and 2 are [OpenDayData]: fetched once per pin by the first arm and replayed by the next from [OPEN_DAY_FILE], so
 * paired arms are fed the same list and the same food (matched on one axis is not matched, S112).
 */

/** The batch blob the shared open data is frozen in, beside `itinerary-context.json`. */
const val OPEN_DAY_FILE = "open-day.json"

/** Which picker an `agentic-open` arm runs. Recorded on every open record; POSITION is the one left (S190). */
@Serializable
enum class OpenPicker {
    /** Code: the list read as fed, top down: `see1, see2, eat1` (`see1..3` when there is no food stop). */
    @SerialName("position") POSITION,
}

/** The research session's `stop` for the food search: it names no place, so nothing is handed to the notes. */
const val OPEN_FOOD_STOP = "somewhere to eat"

/** Decision 3's line, verbatim (the S172 bar: a named local place and a local dish). */
fun openFoodUserPrompt(town: String): String =
    "You're eating in $town today. Find a well-loved local place and what to order there."

/** The coverage menu's food lines: the nearest named places, after the sights (decision 6). */
const val OPEN_MENU_FOOD = 6

/** What the food join decided (decision 3), as the record and the rows read it. */
@Serializable
enum class FoodStatus {
    /** The research named an OSM food place inside the radius: fed its notes from the sentence naming it. */
    @SerialName("matched") MATCHED,

    /** The research named none: rejected and counted, the nearest named place fed by name. */
    @SerialName("rejected") REJECTED,

    /** The research returned no notes (refused, failed, all debris): the nearest named place fed by name. */
    @SerialName("no_notes") NO_NOTES,

    /** No named OSM food place inside the radius: the day has no food stop. */
    @SerialName("none") NONE,
}

@Serializable
data class OpenFood(
    val status: FoodStatus,
    val research: StopResearch? = null,
    /** The food stop the day is fed; null only on [FoodStatus.NONE]. */
    val place: FoodPlace? = null,
    /** The phrase that joined the notes to [place]: its whole name, or a name the notes use (`phrase:` prefixed). */
    @SerialName("matched_by") val matchedBy: String? = null,
    @SerialName("fed_text") val fedText: String? = null,
    @SerialName("dropped_sentences") val droppedSentences: List<String> = emptyList(),
    /** Named OSM food places inside the radius (the list-size guard). */
    @SerialName("osm_count") val osmCount: Int = 0,
)

/** The shared half of an `agentic-open` day: fetched once per pin, frozen, replayed by the other variant. */
@Serializable
data class OpenDayData(
    @SerialName("centre_lat") val centreLat: Double,
    @SerialName("centre_lng") val centreLng: Double,
    /** The town research and the planner are told. */
    val town: String,
    val country: String? = null,
    /** The near-pins within [OPEN_RADIUS_KM], sitelinks-ranked, as fetched (the list-size guard). */
    val sights: List<NearPin>,
    /** The nearest named food places, for a coverage pin's menu (decision 6). */
    @SerialName("food_nearest") val foodNearest: List<FoodPlace> = emptyList(),
    val food: OpenFood,
    /** S187 review — sights categories the query service dropped (timeout or error): the list is thinner by these, counted. */
    @SerialName("sights_dropped") val sightsDropped: List<String> = emptyList(),
)

/** What the sights fetch returned: the pins, and the categories dropped out of how many were asked. */
data class SightsFetch(val pins: List<NearPin>, val dropped: List<String> = emptyList(), val categories: Int = 8)

/** Everything the `agentic-open` arm did, on the agentic record. */
@Serializable
data class OpenRecord(
    val picker: OpenPicker,
    val data: OpenDayData,
    /** True when [data] was replayed from [OPEN_DAY_FILE] (the second variant on a pin). */
    val replayed: Boolean = false,
    val stops: List<StopDetail> = emptyList(),
    /** Sights the list offered, after the 5 km cut. */
    @SerialName("list_size") val listSize: Int = 0,
    @SerialName("off_list") val offList: Int = 0,
    /** Stops fed by name alone (no intro, no notes). */
    val undetailed: Int = 0,
    @SerialName("food_in_day") val foodInDay: Boolean = false,
)

/** The open data's two fetches, wherever they run. The game's is `GameEngine`'s; tests use a fake. */
interface OpenDataFetch {
    /** Main's near-pins at [OPEN_RADIUS_KM]: an empty list is a real answer; a failure throws. */
    suspend fun sights(anchorLabel: String, lat: Double, lng: Double): SightsFetch

    /** The food query's elements (`foodQuery`): a failure throws, and the arm reads it as a HARNESS FAULT. */
    suspend fun food(lat: Double, lng: Double): List<OsmElement>
}

/** The town as research and the planner are told it: a disambiguating parenthetical as a comma (`Sandwich, Massachusetts`). */
fun openTown(anchor: Anchor): String {
    val m = Regex("""^(.*?)\s*\(([^)]*)\)\s*$""").find(anchor.label) ?: return anchor.label.trim()
    return "${m.groupValues[1].trim()}, ${m.groupValues[2].trim()}"
}

/** The sights within the radius (decision 2): the query's disc, cut again here so a wider fetch can never feed past it. */
fun withinOpenRadius(pins: List<NearPin>, lat: Double, lng: Double): List<NearPin> = pins.filter { p ->
    val km = if (p.lat != null && p.lng != null) haversineKm(lat, lng, p.lat, p.lng) else p.km
    km <= OPEN_RADIUS_KM
}

/** Food words that name a kind of place, not this place: never a join word on their own (decision 3). */
private val FOOD_KIND_WORDS = setOf(
    "restaurant", "restaurante", "ristorante", "cafe", "café", "coffee", "bakery", "food", "fast", "court", "cream", "house",
    "kitchen", "grill", "bistro", "pizza", "pizzeria", "tavern", "taverna", "diner", "burger", "burgers", "snack", "snacks",
    "pub", "bar", "inn", "the", "and",
)

/**
 * S187 review — a name made only of kind words (*Pub*, *The Bar*, *Pizza*) names no place: it never joins, whole or not.
 * S187 batch — nor does one under four letters: an OSM café named *a* joined Mexico City's notes on the article "a".
 */
private fun onlyKindWords(name: String): Boolean = name.count { it.isLetter() } < 4 ||
    name.split(Regex("""[\s,()&/'’\-]+""")).filter { it.isNotBlank() }.all { it.lowercase().trim('.') in FOOD_KIND_WORDS }

/** Where [phrase] first appears in [text] as a whole phrase, folding as [namesIn] does; -1 when it does not. */
internal fun phraseAt(text: String, phrase: String): Int {
    val n = punctuationFold(foldDiacritics(phrase).lowercase()).trim()
    if (n.isEmpty()) return -1
    val t = punctuationFold(foldDiacritics(text).lowercase())
    var from = 0
    while (true) {
        val at = t.indexOf(n, from)
        if (at < 0) return -1
        val before = t.getOrNull(at - 1)
        val after = t.getOrNull(at + n.length)
        if ((before == null || !before.isLetterOrDigit()) && (after == null || !after.isLetterOrDigit())) return at
        from = at + 1
    }
}

/** A food join: the place, the phrase that joined it, and where the notes first said it. [byWord]: by a name the notes use. */
data class FoodMatch(val place: FoodPlace, val phrase: String, val byWord: Boolean, val at: Int)

/** [short] inside [long] as a whole phrase, carrying at least half its words (S186's list-match rule). */
private fun insideName(short: String, long: String): Boolean {
    fun words(x: String) = x.trim().split(Regex("""\s+""")).size
    return namesIn(long, short) && words(short) * 2 >= words(long)
}

/**
 * Decision 3's join — **the OSM food place the notes name first.** Its whole name (any of OSM's names for it, never one
 * made only of kind words) in the notes; else a name the notes use ([properNames]) inside the OSM name or the OSM name
 * inside it, carrying at least half the longer one's words, and not a town or country word. A single shared word never
 * joins (S187 smoke: *The Book Shop* joined *Balance Vegetarian Shop and Tea Room* on "Shop"). Ties: the nearer place,
 * then the lower OSM id. Null ⇒ the research's pick is rejected.
 */
fun matchFood(notes: String, places: List<FoodPlace>, townWords: List<String>): FoodMatch? {
    fun best(ms: List<FoodMatch>) = ms.minWithOrNull(compareBy<FoodMatch> { it.at }.thenBy { it.place.km }.thenBy { it.place.osmId })
    val whole = places.mapNotNull { p ->
        p.names.filterNot(::onlyKindWords).mapNotNull { n -> phraseAt(notes, n).takeIf { it >= 0 }?.let { FoodMatch(p, n, false, it) } }.minByOrNull { it.at }
    }
    best(whole)?.let { return it }
    val used = properNames(notes).distinct()
        .filterNot { n -> onlyKindWords(n) || townWords.any { t -> namesIn(t, n) } }
    val phrases = places.mapNotNull { p ->
        used.filter { n -> p.names.any { o -> !onlyKindWords(o) && (insideName(n, o) || insideName(o, n)) } }
            .mapNotNull { n -> phraseAt(notes, n).takeIf { it >= 0 }?.let { FoodMatch(p, n, true, it) } }
            .minByOrNull { it.at }
    }
    return best(phrases)
}

/** Decision 3 whole, from the research and the OSM elements (pure, so the tests pin every status). */
fun openFood(research: StopResearch?, elements: List<OsmElement>, lat: Double, lng: Double, townWords: List<String>): Pair<OpenFood, List<FoodPlace>> {
    val places = foodPlaces(elements, lat, lng)
    if (places.isEmpty()) return OpenFood(FoodStatus.NONE, research, osmCount = 0) to places
    // S187 review — joined on the notes AFTER the debris goes, so a name only in a dropped address sentence cannot join.
    val notes = research?.notesRaw?.takeIf { research.fedNotes != null }?.let { dropListingDebris(it).first }?.takeIf { it.isNotBlank() }
    if (notes == null) return OpenFood(FoodStatus.NO_NOTES, research, places.first(), osmCount = places.size) to places
    val match = matchFood(notes, places, townWords)
        ?: return OpenFood(FoodStatus.REJECTED, research, places.first(), osmCount = places.size) to places
    val (fed, dropped) = fedDetail(notes, match.phrase)
    return OpenFood(
        FoodStatus.MATCHED, research, match.place,
        matchedBy = if (match.byWord) "phrase:${match.phrase}" else match.phrase,
        fedText = fed, droppedSentences = dropped, osmCount = places.size,
    ) to places
}

/**
 * The shared half, fetched: the sights, the food research, then the food query; serial (decision 5). A failed sights
 * fetch, a failed food query, or a research HARNESS FAULT throws [PlannerFailure] carrying the fault, which stops the batch.
 */
suspend fun fetchOpenDay(
    anchor: Anchor,
    country: String?,
    fetch: OpenDataFetch,
    researcher: StopResearcher,
    seed: Int,
    fault: (String) -> PlannerFailure,
): OpenDayData {
    val lat = anchor.lat
    val lng = anchor.lng
    val town = openTown(anchor)
    val fetched = runCatching { fetch.sights(anchor.label, lat, lng) }
        .getOrElse { throw fault("$HARNESS_FAULT — sights fetch failed: ${it.message}") }
    // S187 review — a category the query service dropped is not an empty category: counted, and all of them dropped is an
    // outage, never a town with nothing to see (decision 5).
    if (fetched.dropped.size >= fetched.categories) throw fault("$HARNESS_FAULT — every sights category dropped: ${fetched.dropped}")
    val sights = withinOpenRadius(fetched.pins, lat, lng)
    // S187 review — research is told the country too: a bare *Springfield* searches the world.
    val researchTown = listOfNotNull(town, country?.takeUnless { namesIn(town, it) }).joinToString(", ")
    val request = ResearchRequest(stop = OPEN_FOOD_STOP, town = researchTown, user = openFoodUserPrompt(researchTown), seed = seed)
    val research = stopResearch(request, researcher.research(request))
    if (research.harnessFault) throw fault(research.error ?: HARNESS_FAULT)
    val elements = runCatching { fetch.food(lat, lng) }
        .getOrElse { throw fault("$HARNESS_FAULT — food query failed: ${it.message}") }
    val (food, places) = openFood(research, elements, lat, lng, listOfNotNull(town, country))
    return OpenDayData(lat, lng, town, country, sights, places.take(OPEN_MENU_FOOD), food, sightsDropped = fetched.dropped)
}

/** A coverage pin's menu (decision 6): the sights as listings, their intro the description, then the nearest food by name. */
fun openMenu(data: OpenDayData, maxLines: Int): List<Listing> =
    (data.sights.map { Listing(it.label, WikiSection.SEE, it.description, lat = it.lat, lng = it.lng, wikidata = it.qid) } +
        data.foodNearest.map { Listing(it.name, WikiSection.EAT, "", lat = it.lat, lng = it.lng) })
        .take(maxLines)

/** A sight as the planner's list line: name, category, km and direction from the centre (Kotlin owns every number). */
internal fun sightItem(p: NearPin, lat: Double, lng: Double): ListItem = if (p.lat != null && p.lng != null) {
    ListItem(p.label, p.category, p.lat, p.lng, null, haversineKm(lat, lng, p.lat, p.lng), compassWord(bearingDegrees(lat, lng, p.lat, p.lng)))
} else {
    ListItem(p.label, p.category, lat, lng, null, p.km, "")
}

internal fun foodItem(f: FoodPlace, lat: Double, lng: Double): ListItem =
    ListItem(f.name, categoryWords(f.kind.replace('_', ' ')), f.lat, f.lng, null, f.km, compassWord(bearingDegrees(lat, lng, f.lat, f.lng)))

/** Where the planner is told it is: the town and the country. */
internal fun openWhere(data: OpenDayData): String = listOfNotNull(data.town, data.country?.takeUnless { namesIn(data.town, it) }).joinToString(", ")

/**
 * S187 — **the `agentic-open` day, whole**: the shared [data] in, the picker's stops out, each with its detail. Throws
 * [PlannerFailure] on an empty list (a lost game, counted).
 */
suspend fun planOpenDay(
    data: OpenDayData,
    picker: OpenPicker,
    localDate: String?,
    seed: Int,
    replayed: Boolean,
): AgenticRecord {
    val lat = data.centreLat
    val lng = data.centreLng
    val sights = data.sights.map { sightItem(it, lat, lng) }
    val eats = listOfNotNull(data.food.place?.let { foodItem(it, lat, lng) })
    val where = openWhere(data)
    val request = PlannerRequest(
        lat = lat, lng = lng, localDate = localDate, whereText = where, weatherText = null,
        system = "",
        user = "",
        seed = seed, tools = LIST_TOOLS, cap = 0,
    )
    var record = OpenRecord(picker, data, replayed, listSize = sights.size)
    fun lost(error: String, base: AgenticRecord? = null) =
        PlannerFailure((base ?: AgenticRecord(request, emptyList())).copy(error = error, open = record))
    if (sights.isEmpty() && eats.isEmpty()) throw lost("NO LIST — no sight with an article and no named food place within ${OPEN_RADIUS_KM.toInt()} km")

    // ① The pick: the list read top down (the only picker since S190).
    val slots = when (picker) {
        OpenPicker.POSITION -> sights.take(if (eats.isEmpty()) 3 else 2).mapIndexed { k, it -> ListSlot(SLOT_SIGHTS, k + 1) to it } +
            eats.map { ListSlot(SLOT_EATS, 1) to it }
    }
    val base = AgenticRecord(request = request, calls = emptyList(), plan = slots.map { PlannedStop(it.second.name, "") })
    val picked: List<Pair<PlannedStop, Pair<ListSlot, ListItem>?>> = slots.map { PlannedStop(it.second.name, "") to it }

    // ② Each stop's detail: a sight's own intro, the food stop's notes; a stop with neither is fed by name.
    val details = picked.map { (stop, match) ->
        val (slot, item) = match ?: (null to null)
        var d = StopDetail(stop.name, stop.what, fedWhat = null, whatDropped = emptyList(), slot = slot, item = item)
        if (slot?.block == SLOT_SIGHTS) {
            val pin = data.sights[slot.position - 1]
            val (fed, dropped) = if (pin.description.isBlank()) null to emptyList() else fedDetail(pin.description, pin.label)
            if (fed != null) d = d.copy(source = "wikipedia", sourceTitle = pin.title, rawText = pin.description, fedText = fed, droppedSentences = dropped)
        } else if (slot?.block == SLOT_EATS && data.food.fedText != null) {
            d = d.copy(source = "research", sourceTitle = data.food.matchedBy, rawText = data.food.research?.notesRaw, fedText = data.food.fedText, droppedSentences = data.food.droppedSentences)
        }
        d
    }
    record = record.copy(
        stops = details,
        offList = details.count { it.slot == null },
        undetailed = details.count { it.source == null },
        foodInDay = details.any { it.slot?.block == SLOT_EATS },
    )
    // No plan line on either variant: `what` is recorded on the plan, and fed as nothing.
    val stops = details.map {
        StopProvenance(
            name = it.item?.name ?: it.name, what = "", provenanced = it.slot != null,
            sourceTool = it.source, rawPassage = it.rawText, fedText = it.fedText, droppedSentences = it.droppedSentences,
        )
    }
    return base.copy(stops = stops, unprovenanced = details.count { it.slot == null }, open = record)
}

/**
 * S190 — **the `agentic-open` arm behind the seam** ([DayFeed]). What `GameSession` did for it until S190, moved whole: the
 * shared open data (this run's own fetch, else the frozen one from [OPEN_DAY_FILE], else fetched now and frozen for the next
 * arm), the row's centred sights under pin variety, the coverage pin's menu, and the picker. Centred on the anchor's own
 * coordinate, never the jitter: on a coverage pin that IS the settlement (decision 1), and in the paired half it is the
 * article's, as main's answer is.
 */
class OpenDayFeed(
    private val fetch: OpenDataFetch?,
    private val researcher: StopResearcher?,
    private val picker: OpenPicker?,
    private val pinCentre: Boolean,
    private val deterministicSeed: Boolean,
) : DayFeed {

    /** This run's own open data, by anchor: the coverage menu and the arm read one fetch, never two. */
    private val thisRun = mutableMapOf<String, OpenDayData>()

    /** The shared data frozen beside the frozen context; null outside a replay over a fixed list. */
    private var frozen: MutableMap<String, OpenDayData>? = null
    private var store: RecordSink? = null

    override val ownsCentredPins: Boolean get() = true

    override fun beginRun(frozen: Boolean, store: RecordSink?) {
        thisRun.clear()
        this.store = store
        // S187 — the open data freezes with the context: same switch, same lifetime.
        this.frozen = if (!frozen) null else store?.readBlob(OPEN_DAY_FILE)?.let { blob ->
            runCatching { BatchJson.decodeFromString(MapSerializer(String.serializer(), OpenDayData.serializer()), blob) }.getOrNull()
        }?.toMutableMap() ?: mutableMapOf()
    }

    override suspend fun plan(anchor: Anchor, coord: JitteredCoord, ctx: ItineraryContext, progress: (String) -> Unit): AgenticRecord {
        progress("Pip is planning the day…")
        val seed = if (deterministicSeed) stableSeedFor(anchor.rowKey) else Random.nextInt(0, 900_000)
        val picker = picker ?: throw fault(anchor, "$HARNESS_FAULT — the agentic-open arm has no picker")
        val (shared, replayed) = openDayFor(anchor, ctx.placeContext.country, progress)
        val data = centred(anchor, shared)
        val record = planOpenDay(data, picker, ctx.live?.localDate, seed, replayed)
        val o = record.open
        Log.i(
            TAG,
            "Open day for ${anchor.label} [${picker.name.lowercase()}${if (replayed) ", replayed" else ""}]: " +
                "${data.sights.size} sights, food ${data.food.status.name.lowercase()} (${data.food.osmCount} OSM) → " +
                (o?.stops?.joinToString(" · ") { "${it.item?.name ?: it.name} [${it.slot?.let { s -> "${s.block}${s.position}" } ?: "OFF-LIST"}, ${it.source ?: "by name"}]" }),
        )
        return record
    }

    /** S187 — the coverage pin's menu (decision 6): the arm's open data as listings. */
    override suspend fun coverageMenu(anchor: Anchor, maxLines: Int, progress: (String) -> Unit): MenuFetch {
        val (data, _) = openDayFor(anchor, anchor.open?.country, progress)
        val menu = openMenu(data, maxLines)
        if (menu.isEmpty()) return MenuFetch.Failure("No open data within 5 km of '${anchor.label}'", query = "open:${anchor.label}", attempts = 1)
        return MenuFetch.Success(1, JitteredCoord(anchor.lat, anchor.lng), "open:${anchor.label}", "", menu.size, menu)
    }

    /**
     * S187 — the shared open data for [anchor]: this run's own fetch, else the frozen one ([OPEN_DAY_FILE], replayed = true),
     * else fetched now (sights, the food research, the food query; serial) and frozen for the next arm.
     */
    private suspend fun openDayFor(anchor: Anchor, country: String?, progress: (String) -> Unit): Pair<OpenDayData, Boolean> {
        thisRun[anchor.label]?.let { return it to false }
        frozen?.get(anchor.label)?.let { return it to true }
        val fetch = fetch ?: throw fault(anchor, "$HARNESS_FAULT — no open data fetch wired")
        val researcher = researcher ?: throw fault(anchor, "$HARNESS_FAULT — no stop researcher wired")
        progress("Pip is finding somewhere to eat…")
        val data = fetchOpenDay(anchor, anchor.open?.country ?: country, fetch, researcher, stableSeedFor(anchor.label) + 1) {
            fault(anchor, it)
        }
        thisRun[anchor.label] = data
        frozen?.let { frozen ->
            frozen[anchor.label] = data
            store?.writeBlob(OPEN_DAY_FILE, BatchJson.encodeToString(MapSerializer(String.serializer(), OpenDayData.serializer()), frozen))
        }
        return data to false
    }

    /**
     * S188 — **pin variety on the `agentic-open` arm** (`pin-variety` decision 2): the 5 km sights fetched at the row's
     * centre and measured from it; the food (research and OSM) stays the shared day's, keyed on the label, so the moved arm
     * pairs with its control on everything but the sights. Off, or on a row with no centre or a fallback, [shared] as is.
     */
    private suspend fun centred(anchor: Anchor, shared: OpenDayData): OpenDayData {
        val c = anchor.centre?.searchFrom ?: return shared
        if (!pinCentre) return shared
        val fetch = fetch ?: throw fault(anchor, "$HARNESS_FAULT — no open data fetch wired")
        val got = runCatching { fetch.sights(anchor.label, c.lat, c.lng) }
            .getOrElse { if (it is CancellationException) throw it; throw fault(anchor, "$HARNESS_FAULT — sights fetch failed: ${it.message}") }
        if (got.dropped.size >= got.categories) throw fault(anchor, "$HARNESS_FAULT — every sights category dropped: ${got.dropped}")
        val sights = withinOpenRadius(got.pins, c.lat, c.lng)
        Log.i(TAG, "Pin centre for ${anchor.rowKey}: ${c.listing} (${c.kmFromAnswer} km) — ${sights.size} sight(s) within 5 km")
        // S188 review — the shared food stays the answer's place, but its km is re-measured from the centre, so the list line
        // gives distance and bearing from one point (the food can then sit past 5 km of the centre: a row, not a filter).
        fun fromCentre(f: FoodPlace) = f.copy(km = haversineKm(c.lat, c.lng, f.lat, f.lng))
        return shared.copy(
            centreLat = c.lat, centreLng = c.lng, sights = sights, sightsDropped = got.dropped,
            foodNearest = shared.foodNearest.map(::fromCentre),
            food = shared.food.copy(place = shared.food.place?.let(::fromCentre)),
        )
    }

    private fun fault(anchor: Anchor, error: String) = PlannerFailure(
        AgenticRecord(PlannerRequest(anchor.lat, anchor.lng, null, null, null, user = "", seed = 0, tools = LIST_TOOLS, cap = 0), emptyList(), error = error),
    )
}

/** The log tag the arms' lines have always carried (they ran inside `GameSession` until S190), so a batch log reads the same. */
internal const val TAG = "GameSession"
