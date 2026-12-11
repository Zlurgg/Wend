package uk.co.zlurgg.game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import uk.co.zlurgg.harness.LiveFacts
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.PlannedFeedStop
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.harness.capStopDescription
import uk.co.zlurgg.harness.formatLongDate
import uk.co.zlurgg.harness.rungSentences
import uk.co.zlurgg.platform.foldDiacritics

/*
 * S179 — **the agentic day probe's arm, in the generator** (`docs/plans/agentic-day-probe.md` §1, §1b, §4; branch
 * `agentic-day`, built OFF behind [ArmRails.agenticDay]).
 *
 * Pass 1 (the planner) runs in `tools/fm-writer`: the model gets the pin, the date and four web tools and returns three
 * stops. This file is the Kotlin half: the request it is sent, what comes back, and the provenance check that decides
 * what pass 2 (Pip, `APPLE_DEFAULT`'s writer) is fed. **Nothing reaches pass 2's feed that pass 1 did not fetch**: each
 * stop's text is a passage from a tool output, and the planner's own `what` is fed as Pip's plan, never as a fact (§4).
 */

/** Pass 1's one-line system prompt (plan §1, the S177/S178 instrument, verbatim). */
const val PLANNER_SYSTEM =
    "You are a helpful assistant that plans days out. Use the tools to find out about the location before you plan."

/** The web tool set (plan §1b): `web_search`, `fetch`, `where`, `weather`. */
const val PLANNER_TOOLS = "web"

/** Tool calls before the cap's text answers instead (plan §3, L0: 23 calls uncapped in §2c). */
const val PLANNER_CAP = 8

/** `fetch`: a page's readable text is cut to this many characters (S178's spikes). */
const val PLANNER_READ_CHARS = 2_500

/** `DayOut` with `.count(3)`, the S177 spec's shape (the default). */
const val PLANNER_STOPS_THREE = "three"

/** S181 — `DayOutOpen`, the same guide with no count (§1e). Pairs with [plannerOpenUserPrompt]; the schema and the user line move together. */
const val PLANNER_STOPS_OPEN = "open"

/**
 * S181 — **the zoom `where()`'s town is looked up at.** Nominatim at zoom 8 (the reveal's [ReverseGeocoder.FALLBACK_ZOOM]) matches the
 * COUNTY, with no `city`/`town` key, so on spike A **3 of 4 anchors told the planner only the country or state** (*"Hungary"*, *"Cyprus"*)
 * and it planned the region's famous city (Zsámbék ⇒ Budapest, Sturbridge ⇒ Boston). Zoom 10 names the town on all three; it is S178's
 * smoke-test value, which the S179 arm silently moved off. Its job is the planner's input only; the reveal keeps zoom 8.
 */
const val PLANNER_WHERE_ZOOM = 10

/** `web_search`: each result's snippet is cut to this many characters (S178's smoke test). */
const val PLANNER_SNIPPET_CHARS = 300

/** Pass 1's generation cap: the S177/S178 spikes' value, so the arm runs the instrument they measured. */
const val PLANNER_MAX_TOKENS = 1_872

/** The sub-line a planned stop's `what` is fed under: the planner's words, framed as Pip's plan (§4). */
const val PLANNED_WHAT_PREFIX = "You planned: "

/** What every lookup tool returns once the cap is reached (`fm-writer`'s `CAP_TEXT`, mirrored for the passage scan). */
internal const val PLANNER_CAP_TEXT = "No more lookups today. Plan the day from what you have found."

/** The tools whose output is research. `where` and `weather` hand back the harness's own text, so they prove nothing. */
private val RESEARCH_TOOLS = setOf("web_search", "fetch", "search", "read", "nearby")

/**
 * Pass 1's user message: *"Plan me a day out at {lat}, {lng} for today, {weekday} {date}: …"* (plan §1).
 *
 * S183 (user): *"the place itself shouldn't be a stop: Pip is visiting a location and telling you about their day there."* The
 * look's plans put the town in as stop 1 at 3 of 4 anchors (*Cologne*, *Port Angeles*, *Chicago*); research then turned it into the
 * guidebook list. *"three stops"* became *"three places to go there"*, beside `fm-writer`'s `Stop.name` guide.
 */
fun plannerUserPrompt(lat: Double, lng: Double, localDate: String?): String {
    val day = formatLongDate(localDate)?.let { " for today, $it" } ?: " for today"
    return "Plan me a day out at $lat, $lng$day: three places to go there, one of them somewhere to eat or drink."
}

/**
 * S181 — pass 1's **open-count** user message (`agentic-day-probe` §1e): the same sentence with the number left out, so the
 * model picks how many stops. Built BESIDE [plannerUserPrompt] for spike A (plan §1f) and wired to no arm: the spike
 * decides which one the paired run uses.
 */
fun plannerOpenUserPrompt(lat: Double, lng: Double, localDate: String?): String {
    val day = formatLongDate(localDate)?.let { " for today, $it" } ?: " for today"
    return "Plan me a day out at $lat, $lng$day, with somewhere to eat or drink."
}

/**
 * The weather `weather()` hands the planner: the condition words only, no figure (S173), in the shape S178's smoke test
 * fed. Null when the forecast had no condition, and the tool then says so.
 */
fun plannerWeatherText(live: LiveFacts?): String? {
    val f = live ?: return null
    val lines = buildList {
        f.conditionNow?.let { add("- $it") }
        if (f.conditionDay != null && f.conditionDay != f.conditionNow) add("- ${f.conditionDay} over the day")
    }
    return lines.joinToString("\n").ifEmpty { null }
}

/**
 * What `where()` hands the planner: the town, then the game's own scored label (*"Region, Country"*). Both come from the
 * game's reverse geocoder, never a second lookup (kickoff step 2), so the planner is told the place the game scores.
 */
fun plannerWhereText(locality: String?, label: String?): String? {
    val parts = mutableListOf<String>()
    for (p in listOfNotNull(locality, label).flatMap { it.split(", ") }) {
        val t = p.trim()
        if (t.isNotEmpty() && parts.none { it.equals(t, ignoreCase = true) }) parts += t
    }
    return parts.joinToString(", ").ifEmpty { null }
}

/** Pass 1's request, as `fm-writer` takes it and as the record keeps it. The caller owns every number. */
@Serializable
data class PlannerRequest(
    val lat: Double,
    val lng: Double,
    @SerialName("local_date") val localDate: String?,
    @SerialName("where_text") val whereText: String?,
    @SerialName("weather_text") val weatherText: String?,
    val system: String = PLANNER_SYSTEM,
    val user: String,
    val seed: Int,
    @SerialName("max_tokens") val maxTokens: Int = PLANNER_MAX_TOKENS,
    val tools: String = PLANNER_TOOLS,
    val cap: Int = PLANNER_CAP,
    @SerialName("read_chars") val readChars: Int = PLANNER_READ_CHARS,
    @SerialName("snippet_chars") val snippetChars: Int = PLANNER_SNIPPET_CHARS,
    val stops: String = PLANNER_STOPS_THREE,
    /**
     * S182 — **pass 1 replayed from a record** (plan §1d Q4): the recorded calls, whole, so `fm-writer` answers each lookup
     * from them instead of the web. Not serialised: the record's request stays the request the plan was first made from,
     * and each replayed call carries `replayed: true` on its own.
     */
    @Transient val replay: List<PlannerToolCall>? = null,
)

/** S182 — `fm-writer`'s `task` for a research session (plan §1d Q2); pass 1 sends none and runs `"plan"`. */
const val TASK_RESEARCH = "research"

/** S182 — the research session's system line (plan §1d Q2, verbatim). */
const val RESEARCH_SYSTEM = "You are a helpful assistant that researches places. Use the tools before you answer."

/** S182 — research runs in pass 1's window doing pass 1's job, so pass 1's numbers travel (S112): cap, cut, cap on tokens. */
const val RESEARCH_CAP = PLANNER_CAP

/** The sub-line a stop's research notes are fed under (plan §1d Q2), beneath [PLANNED_WHAT_PREFIX]. */
const val FOUND_OUT_PREFIX = "You found out: "

/** S182 — the research session's user line: *"You're going to {stop} in {town} today. …"* (plan §1d Q2, verbatim). */
fun researchUserPrompt(stop: String, town: String): String =
    "You're going to $stop in $town today. Find out what there is to do, see, eat or buy there."

/**
 * S182 — the {town} research is told: the locality `where()` named at [PLANNER_WHERE_ZOOM] (S181), else the game's scored
 * label (*"Region, Country"*) for a pin with no town (kickoff step 1). Without a town, *Café du Monde* researches New Orleans.
 */
fun researchTown(locality: String?, label: String?): String? = locality?.takeIf { it.isNotBlank() } ?: label?.takeIf { it.isNotBlank() }

/** S182 — one research session's request, as `fm-writer` takes it and as the record keeps it. */
@Serializable
data class ResearchRequest(
    val stop: String,
    val town: String,
    val system: String = RESEARCH_SYSTEM,
    val user: String = researchUserPrompt(stop, town),
    val seed: Int,
    @SerialName("max_tokens") val maxTokens: Int = PLANNER_MAX_TOKENS,
    val cap: Int = RESEARCH_CAP,
    @SerialName("read_chars") val readChars: Int = PLANNER_READ_CHARS,
    @SerialName("snippet_chars") val snippetChars: Int = PLANNER_SNIPPET_CHARS,
    /** As [PlannerRequest.replay]: the record's calls, answered from instead of fetched; not serialised. */
    @Transient val replay: List<PlannerToolCall>? = null,
)

/** S182 — what a research session returned: the notes or a NAMED error, and every call either way. */
data class ResearchOutcome(
    val notes: String?,
    val error: String?,
    val calls: List<PlannerToolCall>,
    val searchCredits: Int = 0,
    val transcriptTokens: Int? = null,
    val contextSize: Int? = null,
    val replayMisses: Int = 0,
    val durationMs: Long = 0,
    val rawText: String? = null,
)

/** S182 — the research pass, wherever it runs. The generator's is `FmWriterNarrator`; tests use a fake. */
fun interface StopResearcher {
    suspend fun research(request: ResearchRequest): ResearchOutcome
}

/**
 * S182 — **one stop's research, whole** (plan §1d Q2/Q3). It describes, never re-plans: the stop stays pass 1's.
 *
 * - [fedNotes] is what pass 2 is fed under [FOUND_OUT_PREFIX]: the notes with listing debris dropped whole, then
 *   [capStopDescription] (the same two steps a fetched passage takes). Null ⇒ [unnoted].
 * - [stopClearedByResearch]: the stop's name appears in THIS session's research outputs (Q3's second clearing route).
 * - [notedNames] are the proper names the notes use, minus the ones research was handed (the stop and the town);
 *   [inventedInNotes] are those that appear in no research output of this session. An INSTRUMENT, not a verdict: a
 *   recalled-real place is not a defect (S165/S171), and the reader decides by eye.
 */
@Serializable
data class StopResearch(
    val request: ResearchRequest,
    val calls: List<PlannerToolCall>,
    @SerialName("notes_raw") val notesRaw: String? = null,
    val error: String? = null,
    @SerialName("search_credits") val searchCredits: Int = 0,
    @SerialName("transcript_tokens") val transcriptTokens: Int? = null,
    @SerialName("context_size") val contextSize: Int? = null,
    @SerialName("replay_misses") val replayMisses: Int = 0,
    @SerialName("duration_ms") val durationMs: Long = 0,
    @SerialName("fed_notes") val fedNotes: String? = null,
    @SerialName("dropped_sentences") val droppedSentences: List<String> = emptyList(),
    @SerialName("stop_cleared_by_research") val stopClearedByResearch: Boolean = false,
    @SerialName("noted_names") val notedNames: List<String> = emptyList(),
    @SerialName("invented_in_notes") val inventedInNotes: List<String> = emptyList(),
    /** S183 — the hit counter (§1h step 2); null on a record written before S183. */
    val hits: HitCount? = null,
) {
    /** Refused, failed, or nothing left once the debris went: fed as before, with no notes, and COUNTED (Q2). */
    val unnoted: Boolean get() = fedNotes.isNullOrBlank()
    val harnessFault: Boolean get() = error?.startsWith(HARNESS_FAULT) == true
}

/**
 * S183 — **what one lookup bought** (`agentic-day-probe` §1h step 2). Only lookups are classed (`web_search`, `fetch` and
 * the older tool names in [RESEARCH_TOOLS]); `where` and `weather` are not, and get null.
 * - [CAPPED]: answered with the cap text, never sent (no credit, a context's worth of tokens).
 * - [FAILED]: the tool failed (HTTP error, not a web address, not text, the search or lookup failed, a replay miss, a fault).
 * - [EMPTY]: it ran and returned nothing (*"Nothing found."*, no readable text, a whitespace-only page, no such title/section).
 * - [FED]: it returned content and that content fed what the record went on to use (a plan stop or research notes).
 * - [UNUSED]: it returned content and nothing it fed was used.
 */
@Serializable
enum class LookupHit {
    @SerialName("fed") FED,
    @SerialName("unused") UNUSED,
    @SerialName("empty") EMPTY,
    @SerialName("failed") FAILED,
    @SerialName("capped") CAPPED,
}

/** `fm-writer`'s lookup texts that returned nothing (the tool ran). */
private val LOOKUP_EMPTY = listOf(
    "Nothing found.", "The page had no readable text.", "No page by that title.", "No section called that.", "That section is empty.",
)

/** `fm-writer`'s lookup texts that failed (the tool did not run to a result). [FETCH_FAILURES]'s fetch texts are failures too. */
private val LOOKUP_FAILED = listOf(
    "The search failed.", "The lookup failed.", "No answer for that lookup.", HARNESS_FAULT, "TOOL CALL ERROR",
    "That is not a web address.", "The page could not be fetched", "That page is not text.",
)

/** S183 — one call's class, or null when it is not a lookup. [fed] says whether a content-bearing output was used. */
fun lookupHit(call: PlannerToolCall, fed: (String) -> Boolean): LookupHit? {
    if (call.name !in RESEARCH_TOOLS) return null
    val out = call.output
    return when {
        call.capped == true || out == PLANNER_CAP_TEXT -> LookupHit.CAPPED
        LOOKUP_FAILED.any { out.startsWith(it) } -> LookupHit.FAILED
        out.isBlank() || LOOKUP_EMPTY.any { out.startsWith(it) } -> LookupHit.EMPTY
        fed(out) -> LookupHit.FED
        else -> LookupHit.UNUSED
    }
}

/**
 * S183 — **the hit counter for one record** (a pass 1, or one research session), serialised (§1h step 2). [perCall] is
 * aligned with the record's `calls` (null = not a lookup). [hitRate] is fed over the lookups that were SENT (capped ones
 * never were); [paidHitRate] is fed over the searches that spent a credit, the S182 baseline's denominator. Null rates =
 * nothing to divide by, never zero.
 */
@Serializable
data class HitCount(
    val fed: Int = 0,
    val unused: Int = 0,
    val empty: Int = 0,
    val failed: Int = 0,
    val capped: Int = 0,
    @SerialName("paid_searches") val paidSearches: Int = 0,
    @SerialName("paid_searches_fed") val paidSearchesFed: Int = 0,
    @SerialName("per_call") val perCall: List<LookupHit?> = emptyList(),
) {
    val sent: Int get() = fed + unused + empty + failed
    @SerialName("hit_rate") val hitRate: Double? = if (sent == 0) null else fed.toDouble() / sent
    @SerialName("paid_hit_rate") val paidHitRate: Double? = if (paidSearches == 0) null else paidSearchesFed.toDouble() / paidSearches

    /** Summed over records (the research pass of one plan); [perCall] does not carry across records. */
    operator fun plus(o: HitCount) = HitCount(
        fed + o.fed, unused + o.unused, empty + o.empty, failed + o.failed, capped + o.capped,
        paidSearches + o.paidSearches, paidSearchesFed + o.paidSearchesFed,
    )
}

/** S183 — [HitCount] over [calls]; [fed] is the record's own test of a content-bearing output. */
fun hitCount(calls: List<PlannerToolCall>, fed: (String) -> Boolean): HitCount {
    val per = calls.map { lookupHit(it, fed) }
    val paid = calls.indices.filter { calls[it].name == "web_search" && (calls[it].credits ?: 0) > 0 }
    return HitCount(
        fed = per.count { it == LookupHit.FED },
        unused = per.count { it == LookupHit.UNUSED },
        empty = per.count { it == LookupHit.EMPTY },
        failed = per.count { it == LookupHit.FAILED },
        capped = per.count { it == LookupHit.CAPPED },
        paidSearches = paid.size,
        paidSearchesFed = paid.count { per[it] == LookupHit.FED },
        perCall = per,
    )
}

/**
 * S183 — pass 1's test: the output names a planned stop (the provenance rule, §4, and the S182 baseline's proxy), not
 * counting a stop [whereText] already names. `where()` handed that name, and every page about the area carries it: on
 * S181's records 9 of 97 fed lookups were fed only by such a stop (*Anhui* planned at an Anhui pin, *Liepāja* at
 * Liepāja). A lost plan used nothing, so every content-bearing lookup it made is [LookupHit.UNUSED].
 *
 * **Blind spot, measured on S181:** a long descriptive stop (*Levantine meze at Syrian Arab Friendship Club*) never
 * appears whole, so the page that fed it reads UNUSED (5 lookups had every word of a stop and not the phrase). Kept:
 * it is the provenance rule, so the two counters agree.
 */
fun planHits(calls: List<PlannerToolCall>, plan: List<PlannedStop>?, whereText: String?): HitCount {
    val found = plan.orEmpty().filterNot { whereText != null && namesIn(whereText, it.name) }
    return hitCount(calls) { out -> found.any { namesIn(out, it.name) } }
}

/**
 * S183 — a research session's test: the notes were fed (not unnoted) and the output names the stop or a name the FED
 * notes use ([fedNotedNames], leaving out the stop and the town: a name only in a dropped debris sentence fed nothing).
 * The stop does not count when [town] already names it (a stop called *Liepāja* researched in Liepāja), as in
 * [planHits]. Unnoted ⇒ nothing was fed, so every content-bearing
 * lookup is [LookupHit.UNUSED].
 */
fun researchHits(calls: List<PlannerToolCall>, stop: String, town: String, fedNotedNames: List<String>, fedNotes: String?): HitCount {
    val stopCounts = !namesIn(town, stop)
    return hitCount(calls) { out ->
        !fedNotes.isNullOrBlank() && ((stopCounts && namesIn(out, stop)) || fedNotedNames.any { namesIn(out, it) })
    }
}

/** S182 — the record for one research session, from the outcome alone (pure, so the tests pin it). */
fun stopResearch(request: ResearchRequest, outcome: ResearchOutcome): StopResearch {
    val notes = outcome.notes?.trim()?.takeIf { it.isNotEmpty() }
    val (kept, dropped) = notes?.let(::dropListingDebris) ?: ("" to emptyList())
    val outputs = outcome.calls.filter { it.name in RESEARCH_TOOLS && it.output != PLANNER_CAP_TEXT }.map { it.output }
    val handed = "${request.stop} ${request.town}"
    val named = notes?.let(::properNames).orEmpty().filterNot { namesIn(handed, it) }.distinct()
    val fedNotes = kept.takeIf { it.isNotBlank() }?.let(::capStopDescription)
    return StopResearch(
        request = request,
        calls = outcome.calls,
        notesRaw = outcome.notes,
        error = outcome.error,
        searchCredits = outcome.searchCredits,
        transcriptTokens = outcome.transcriptTokens,
        contextSize = outcome.contextSize,
        replayMisses = outcome.replayMisses,
        durationMs = outcome.durationMs,
        fedNotes = fedNotes,
        droppedSentences = dropped,
        stopClearedByResearch = outputs.any { namesIn(it, request.stop) },
        notedNames = named,
        inventedInNotes = named.filterNot { n -> outputs.any { namesIn(it, n) } },
        hits = researchHits(
            outcome.calls, request.stop, request.town,
            fedNotes?.let(::properNames).orEmpty().filterNot { namesIn(handed, it) }.distinct(), fedNotes,
        ),
    )
}

/**
 * S182/S183 — **the research pass over a plan** (`agentic-day-probe` §1d Q2): one fresh session per planned stop, in
 * sequence (never fanned out, §1f), each told the stop and the town. A refused or failed session leaves its stop unnoted
 * and the pass goes on; a HARNESS FAULT (key, quota, 429, the credit ceiling) ends the pass there, and the returned record
 * carries every session run so far with the fault as its error. One function for the game and `plan-spike` (S183: the
 * wiring is part of the experiment, S111), so the spike researches exactly as the arm does.
 *
 * [town] null ⇒ the stop is researched on its name alone (*"the area"*), and the record's user line says so.
 * [onStop] runs before each session (the game's loading line); [onSession] after each (the logs).
 */
suspend fun researchPlannedStops(
    record: AgenticRecord,
    town: String?,
    researcher: StopResearcher,
    onStop: (index: Int, total: Int) -> Unit = { _, _ -> },
    onSession: (index: Int, session: StopResearch) -> Unit = { _, _ -> },
): AgenticRecord {
    val plan = record.plan.orEmpty()
    val sessions = mutableListOf<StopResearch>()
    plan.forEachIndexed { k, stop ->
        onStop(k, plan.size)
        val request = ResearchRequest(
            stop = stop.name,
            town = town ?: "the area",
            // Derived from pass 1's seed, so a seeded arm researches the same way on a re-run (S113 → S157).
            seed = record.request.seed + 1 + k,
        )
        val session = stopResearch(request, researcher.research(request))
        onSession(k, session)
        sessions += session
        // Every session run so far rides on the failure, so its calls and credits are kept (S182 review).
        if (session.harnessFault) return record.copy(error = session.error).withResearch(sessions)
    }
    return record.withResearch(sessions)
}

/** Lower-case words a name can carry between its capitalised ones: *Museum of Fine Arts*, *Casa de la Música*. */
private val NAME_CONNECTORS = setOf("of", "the", "de", "del", "della", "la", "le", "les", "du", "des", "di", "da", "do", "dos", "van", "von", "der", "den", "y", "e", "and", "&", "al", "el", "on", "upon")

/** Capitalised words that open a sentence and start no name. */
private val NAME_OPENERS = setOf(
    "The", "A", "An", "I", "It", "This", "There", "Then", "Next", "After", "Here", "You", "Your", "We", "Our", "They", "My",
    "In", "At", "On", "For", "From", "If",
)

/**
 * S182 — the proper names in [text], for [StopResearch.inventedInNotes]: runs of capitalised words, joined across
 * [NAME_CONNECTORS], with a leading article dropped. A single capitalised word that opens a sentence is skipped (it is
 * as likely *Visitors* as a name). A deliberately crude instrument on the record — it over-collects, never filters.
 */
internal fun properNames(text: String): List<String> {
    data class Tok(val word: String, val sentenceStart: Boolean, val joinedToPrevious: Boolean)
    val toks = mutableListOf<Tok>()
    var i = 0
    var sentenceStart = true
    var gapIsSpace = false
    while (i < text.length) {
        val c = text[i]
        if (c.isLetter()) {
            val start = i
            while (i < text.length && (text[i].isLetterOrDigit() || text[i] in "'\u2019-")) i++
            toks += Tok(text.substring(start, i).trimEnd('\'', '\u2019', '-'), sentenceStart, gapIsSpace)
            sentenceStart = false
            gapIsSpace = true
        } else if (c == '&') {
            toks += Tok("&", false, gapIsSpace); gapIsSpace = true; i++
        } else {
            if (c in ".!?:;\n") sentenceStart = true
            // A line break ends a name as a comma does: a heading's last word is not the next line's first (S182 review).
            if (!c.isWhitespace() || c == '\n') gapIsSpace = false
            i++
        }
    }
    // S183 — a calendar word is not a name: the look's invented-in-notes read *Monday-Sunday* and *Fridays*. It does not
    // start or extend a run, so *Open Monday-Sunday* leaves a lone sentence opener, which is skipped below.
    fun cap(t: Tok) = t.word.first().isUpperCase() && !t.word.split('-').all { it.lowercase().removeSuffix("s") in CALENDAR_WORDS }
    val out = mutableListOf<String>()
    var k = 0
    while (k < toks.size) {
        if (!cap(toks[k])) { k++; continue }
        var end = k
        var j = k + 1
        while (j < toks.size && toks[j].joinedToPrevious) {
            if (cap(toks[j])) { end = j; j++ }
            // *Visit the Louvre*: an imperative opening a sentence is not joined to a name across "the".
            else if (j == k + 1 && toks[k].sentenceStart && toks[j].word.lowercase() == "the") break
            else if (toks[j].word.lowercase() in NAME_CONNECTORS) j++
            else break
        }
        var from = k
        while (from <= end && toks[from].word in NAME_OPENERS) from++
        if (from <= end) {
            val single = from == end
            if (!(single && toks[from].sentenceStart)) out += toks.subList(from, end + 1).joinToString(" ") { it.word }
        }
        k = end + 1
    }
    return out
}

/** S183 — weekdays and months, singular: [properNames] drops a name made only of these (plurals by a trailing *s*). */
private val CALENDAR_WORDS = setOf(
    "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday",
    "january", "february", "march", "april", "may", "june", "july", "august", "september", "october", "november", "december",
)

/** One tool call, verbatim as `fm-writer` recorded it. `arguments` is canonical (sorted-key) JSON text. */
@Serializable
data class PlannerToolCall(
    val name: String,
    val arguments: String,
    val output: String,
    val i: Int? = null,
    val ms: Long? = null,
    val capped: Boolean? = null,
    val replayed: Boolean? = null,
    val credits: Int? = null,
)

/** One planned stop, as the planner wrote it. */
@Serializable
data class PlannedStop(val name: String, val what: String)

/** What pass 1 returned: the plan or a NAMED error, and every tool call either way (S125: the query that tripped it). */
data class PlannerOutcome(
    val stops: List<PlannedStop>?,
    val error: String?,
    val calls: List<PlannerToolCall>,
    val searchCredits: Int = 0,
    val transcriptTokens: Int? = null,
    val contextSize: Int? = null,
    val replayMisses: Int = 0,
    val durationMs: Long = 0,
    /** The planner's structured output as sorted-key JSON, verbatim. */
    val rawText: String? = null,
)

/** Pass 1, wherever it runs. The generator's is `FmWriterNarrator`; tests use a fake. */
fun interface DayPlanner {
    suspend fun plan(request: PlannerRequest): PlannerOutcome
}

/**
 * A stop's provenance (§4) and what was fed for it. [provenanced] is the row: the stop's name appears in a research
 * tool's output. An unprovenanced stop is **counted and still fed** (its plan line alone), never hidden.
 */
@Serializable
data class StopProvenance(
    val name: String,
    val what: String,
    val provenanced: Boolean,
    /** Position in [AgenticRecord.calls] of the output the passage came from, or null. */
    @SerialName("source_call") val sourceCall: Int? = null,
    @SerialName("source_tool") val sourceTool: String? = null,
    /** The passage as the tool returned it, before anything was dropped. */
    @SerialName("raw_passage") val rawPassage: String? = null,
    /** The description fed to pass 2 (capped as a listing's is), or null when only the plan line was fed. */
    @SerialName("fed_text") val fedText: String? = null,
    /** Sentences dropped from the passage as listing debris (user, S179: no figures in the data). */
    @SerialName("dropped_sentences") val droppedSentences: List<String> = emptyList(),
)

/** A page pass 1 fetched and did not plan from: the clue reserve, recorded and not fed (plan §1.3). */
@Serializable
data class ReservePage(val call: Int, val url: String)

/** Everything pass 1 did, on the opener cell (or on the batch failure when the game was lost). */
@Serializable
data class AgenticRecord(
    val request: PlannerRequest,
    val calls: List<PlannerToolCall>,
    val plan: List<PlannedStop>? = null,
    @SerialName("plan_raw") val planRaw: String? = null,
    val error: String? = null,
    @SerialName("search_credits") val searchCredits: Int = 0,
    @SerialName("transcript_tokens") val transcriptTokens: Int? = null,
    @SerialName("context_size") val contextSize: Int? = null,
    @SerialName("replay_misses") val replayMisses: Int = 0,
    @SerialName("duration_ms") val durationMs: Long = 0,
    val stops: List<StopProvenance> = emptyList(),
    val unprovenanced: Int = 0,
    @SerialName("clue_reserve") val clueReserve: List<ReservePage> = emptyList(),
    /** S182 — one research session per planned stop, in the plan's order; empty when the research switch is off. */
    val research: List<StopResearch> = emptyList(),
    /** S182 — stops research fed nothing for (refused, failed, or all debris): Q2's row. */
    val unnoted: Int = 0,
    /** S182 — names in the notes found in no output of their own session, summed over the stops (Q3's instrument). */
    @SerialName("invented_in_notes") val inventedInNotes: Int = 0,
    /**
     * S182 — stops named in neither pass 1's outputs nor their own research's (Q3's cleared, inverted). NULL on an arm
     * without research: *not computed*, never *all cleared*; its counterpart there is [unprovenanced] (S182 review).
     */
    val uncleared: Int? = null,
    /** S182 — credits the research sessions spent; [searchCredits] stays pass 1's. */
    @SerialName("research_credits") val researchCredits: Int = 0,
    /** S182 — pass 1 was replayed from this arm's paired record; false on a live pass 1. */
    @SerialName("replayed_plan") val replayedPlan: Boolean = false,
    /** S183 — pass 1's hit counter (§1h step 2); null on a record written before S183. */
    val hits: HitCount? = null,
    /** S183 — the research sessions' hit counters summed; null without research. */
    @SerialName("research_hits") val researchHits: HitCount? = null,
    /** S186 — the MapKit arm's list, its calls and each stop's detail ([ArmRails.agenticList]); null on every other arm. */
    val list: ListRecord? = null,
    /** S187 — the `agentic-open` arm's shared data, its pick and each stop's detail ([ArmRails.agenticOpen]); null elsewhere. */
    val open: OpenRecord? = null,
) {
    /** A search key or quota failure: the batch stops, and the game is never read as the model failing (§1b). */
    val harnessFault: Boolean get() = error?.startsWith(HARNESS_FAULT) == true

    /** What pass 2 is fed, in the plan's order; a stop's research notes ride under it when it has them. */
    fun fedStops(): List<PlannedFeedStop> = stops.mapIndexed { k, it ->
        PlannedFeedStop(Listing(it.name, WikiSection.SEE, it.fedText.orEmpty()), it.what, research.getOrNull(k)?.fedNotes)
    }

    /** S182 — this record with its research attached and the Q2/Q3 rows counted. */
    fun withResearch(sessions: List<StopResearch>): AgenticRecord = copy(
        research = sessions,
        unnoted = sessions.count { it.unnoted },
        inventedInNotes = sessions.sumOf { it.inventedInNotes.size },
        uncleared = stops.withIndex().count { (k, s) -> !s.provenanced && sessions.getOrNull(k)?.stopClearedByResearch != true },
        researchCredits = sessions.sumOf { it.searchCredits },
        researchHits = sessions.mapNotNull { it.hits }.takeIf { it.isNotEmpty() }?.reduce { a, b -> a + b },
    )
}

/** The prefix `fm-writer` puts on a harness failure. */
const val HARNESS_FAULT = "HARNESS FAULT"

/** S182 — a replayed pass 1 with no record for its anchor: a lost game, counted (the paired batch lost it too). */
const val NO_RECORDED_PLAN = "NO RECORDED PLAN"

/**
 * S183 — the town lookup `where()` and research are told failed twice (a Nominatim timeout): a lost game, counted. The look's
 * Boston and Chicago games fell back to the state name silently and planned 200–300 km away; a plan from a failed lookup is a
 * broken input, never a model result.
 */
const val WHERE_LOOKUP_FAILED = "WHERE LOOKUP FAILED"

/** S182 — a replayed pass 1 that did not reproduce the recorded plan: a lost game, never a different plan read as paired. */
const val REPLAY_MISMATCH = "REPLAY MISMATCH"

/** A game lost to pass 1, carrying everything it did so the batch failure can record it. */
class PlannerFailure(val record: AgenticRecord) : RuntimeException(record.error ?: "planner returned no plan")

/** The record for one pass 1: provenance, the fed text and the reserve, from the outcome alone. */
fun agenticRecord(request: PlannerRequest, outcome: PlannerOutcome): AgenticRecord {
    val stops = outcome.stops?.map { provenanceOf(it, outcome.calls) }.orEmpty()
    return AgenticRecord(
        request = request,
        calls = outcome.calls,
        plan = outcome.stops,
        planRaw = outcome.rawText,
        error = outcome.error,
        searchCredits = outcome.searchCredits,
        transcriptTokens = outcome.transcriptTokens,
        contextSize = outcome.contextSize,
        replayMisses = outcome.replayMisses,
        durationMs = outcome.durationMs,
        stops = stops,
        unprovenanced = stops.count { !it.provenanced },
        clueReserve = clueReserve(outcome.calls, stops),
        hits = planHits(outcome.calls, outcome.stops, request.whereText),
    )
}

/** A stretch of one tool output that can stand as a stop's description, and the text its name is looked for in. */
internal data class Passage(val call: Int, val tool: String, val matchOn: String, val text: String)

/**
 * The passages in [calls], fetched pages first (they are what pass 1 actually read), then search snippets, each in call
 * order. A search result's passage is its snippet, matched on its title too; a page's is a line, and a heading's is the
 * line under it. `where`, `weather` and capped calls are not research and give none.
 */
internal fun passages(calls: List<PlannerToolCall>): List<Passage> {
    val pages = mutableListOf<Passage>()
    val snippets = mutableListOf<Passage>()
    calls.forEachIndexed { k, c ->
        if (c.name !in RESEARCH_TOOLS || c.output == PLANNER_CAP_TEXT) return@forEachIndexed
        if (c.name == "web_search") {
            // `- title` / `  url` / `  snippet`, per result (fm-writer's WebSearchTool).
            val results = mutableListOf<MutableList<String>>()
            for (line in c.output.lines()) {
                if (line.startsWith("- ")) results += mutableListOf(line.removePrefix("- ").trim())
                else if (line.isNotBlank()) results.lastOrNull()?.add(line.trim())
            }
            for (r in results) {
                val snippet = r.drop(1).filterNot { it.startsWith("http://") || it.startsWith("https://") }.joinToString(" ")
                if (snippet.isNotBlank()) snippets += Passage(k, c.name, r.first() + " " + snippet, snippet)
            }
        } else {
            val lines = c.output.lines().map { it.trim() }.filter { it.isNotEmpty() }
            lines.forEachIndexed { j, line ->
                if (line.startsWith("## ")) {
                    val body = lines.drop(j + 1).firstOrNull { !it.startsWith("## ") } ?: return@forEachIndexed
                    pages += Passage(k, c.name, line.removePrefix("## ") + " " + body, body)
                } else {
                    pages += Passage(k, c.name, line, line)
                }
            }
        }
    }
    return pages + snippets
}

/** Curly quotes and dash variants as their plain forms: `St Peter’s` on a page is `St Peter's` in a plan (S179 review). */
internal fun punctuationFold(s: String): String = s
    .replace('\u2019', '\'').replace('\u2018', '\'').replace('\u02BC', '\'')
    .replace('\u2013', '-').replace('\u2014', '-').replace('\u2011', '-')

/** Whether [name] appears in [text] as a whole phrase, folding case and diacritics. */
internal fun namesIn(text: String, name: String): Boolean {
    val n = punctuationFold(foldDiacritics(name).lowercase()).trim()
    if (n.isEmpty()) return false
    val t = punctuationFold(foldDiacritics(text).lowercase())
    var from = 0
    while (true) {
        val at = t.indexOf(n, from)
        if (at < 0) return false
        val before = t.getOrNull(at - 1)
        val after = t.getOrNull(at + n.length)
        if ((before == null || !before.isLetterOrDigit()) && (after == null || !after.isLetterOrDigit())) return true
        from = at + 1
    }
}

/**
 * The first passage naming [stop] that still says something once its listing debris is dropped. Provenance is the NAME
 * appearing in a research output (§4); a passage that is all debris proves it and feeds nothing, so the next is tried.
 *
 * The fed text STARTS at the sentence that names the stop, then takes the listing cap: run over S178's recorded plans,
 * a start-anchored cut fed Fort Henry and the Rideau Canal Britannica's opening lines about Kingston, the mention past
 * the cap. A passage that names it only in a title or heading starts at its beginning.
 */
internal fun provenanceOf(stop: PlannedStop, calls: List<PlannerToolCall>): StopProvenance {
    val naming = passages(calls).filter { namesIn(it.matchOn, stop.name) }
    if (naming.isEmpty()) return StopProvenance(stop.name, stop.what, provenanced = false)
    for (p in naming) {
        val (kept, dropped) = dropListingDebris(p.text)
        if (kept.isNotBlank()) {
            return StopProvenance(
                stop.name, stop.what, provenanced = true,
                sourceCall = p.call, sourceTool = p.tool, rawPassage = p.text,
                fedText = capStopDescription(fromNamingSentence(kept, stop.name)), droppedSentences = dropped,
            )
        }
    }
    val first = naming.first()
    return StopProvenance(
        stop.name, stop.what, provenanced = true,
        sourceCall = first.call, sourceTool = first.tool, rawPassage = first.text,
        fedText = null, droppedSentences = dropListingDebris(first.text).second,
    )
}

/** [text] from the first sentence naming [name], or whole when no sentence does. */
internal fun fromNamingSentence(text: String, name: String): String {
    val sentences = sentencesOf(text)
    val at = sentences.indexOfFirst { namesIn(it, name) }
    return if (at <= 0) text else sentences.drop(at).joinToString("").trim()
}

/** The text in sentences: [rungSentences]' terminated spans, plus an unterminated tail kept WHOLE (a cut snippet). */
internal fun sentencesOf(text: String): List<String> {
    // [rungSentences] returns only the LAST WORD of an unterminated tail (its `\S+$` quirk), so the terminated spans are
    // taken from it and the tail is cut from the text here. S179 review: a snippet cut with "…" fed `fort.museum…`, and
    // an unpunctuated list item fed only its last word, another town's name.
    val terminated = rungSentences(text).takeWhile { it.value.trimEnd().lastOrNull() in TERMINATORS }
    val end = terminated.lastOrNull()?.range?.last?.plus(1) ?: 0
    return terminated.map { it.value } + listOfNotNull(text.substring(end).takeIf { it.isNotBlank() })
}

private val TERMINATORS = setOf('.', '!', '?')

private val PHONE_RUN = Regex("""[+(]?\d[\d\s().\-/]{5,}\d""")
private val YEAR_RANGE = Regex("""^\d{4}\s*[-/]\s*\d{2,4}$""")
private val CLOCK = Regex("""\b\d{1,2}:\d{2}\b|\b\d{1,2}(\.\d{2})?\s*(am|pm|a\.m\.|p\.m\.)(?![a-z])""", RegexOption.IGNORE_CASE)
private val COORDINATE = Regex("""\d+\.\d{4,}|\d\s*°""")
private val HOURS_RANGE = Regex("""\b\d{1,2}([.:]\d{2})?\s*[–-]\s*\d{1,2}[.:]\d{2}\b""")
private val MONEY = Regex("""[$€£¥₹₩]\s?\d|\d\s?([€£$¥₹₩]|(USD|EUR|GBP|AUD|CAD|baht|dollars|euros|pounds|yen)\b)""", RegexOption.IGNORE_CASE)
private val PHONE_MARK = Regex("""[☏☎✆📞]""")

/**
 * Listing debris (user, S179): a phone number, a clock time, a coordinate or a price. The control's feed never carried it,
 * and a precise figure in a fed block gets recited (S173). A year, and a range of years, are prose and stay.
 */
internal fun isListingDebris(sentence: String): Boolean {
    if (PHONE_MARK.containsMatchIn(sentence) || CLOCK.containsMatchIn(sentence) || HOURS_RANGE.containsMatchIn(sentence) ||
        COORDINATE.containsMatchIn(sentence) || MONEY.containsMatchIn(sentence)
    ) return true
    return PHONE_RUN.findAll(sentence).any { m ->
        m.value.count { it.isDigit() } >= 7 && !YEAR_RANGE.matches(m.value.trim())
    }
}

/**
 * [text] with every debris sentence dropped WHOLE, and the dropped ones. Whole sentences, never figures cut out of them:
 * excision leaves mush and the model copies it as the register (S125).
 */
internal fun dropListingDebris(text: String): Pair<String, List<String>> {
    val (dropped, kept) = sentencesOf(text).partition(::isListingDebris)
    return kept.joinToString("") { it }.trim().replace(Regex("""\s{2,}"""), " ") to dropped.map { it.trim() }
}

/** Fetched pages no stop's passage came from: the clue reserve. A failed fetch fetched nothing, so it is not one. */
internal fun clueReserve(calls: List<PlannerToolCall>, stops: List<StopProvenance>): List<ReservePage> {
    val used = stops.mapNotNull { it.sourceCall }.toSet()
    return calls.mapIndexedNotNull { k, c ->
        if (c.name != "fetch" || k in used || c.output == PLANNER_CAP_TEXT) return@mapIndexedNotNull null
        if (FETCH_FAILURES.any { c.output.startsWith(it) }) return@mapIndexedNotNull null
        val url = runCatching { Json.parseToJsonElement(c.arguments).jsonObject["url"]?.jsonPrimitive?.content }.getOrNull()
        ReservePage(k, url ?: c.arguments)
    }
}

/** `fm-writer`'s `FetchTool` failure texts. */
private val FETCH_FAILURES = listOf(
    "That is not a web address.", "The page could not be fetched", "That page is not text.",
    "The page had no readable text.", "No answer for that lookup.",
)
