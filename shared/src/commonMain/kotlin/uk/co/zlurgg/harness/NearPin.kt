package uk.co.zlurgg.harness

import uk.co.zlurgg.platform.Log
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.decodeURLPart
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.roundToInt

/**
 * THE NEAR-PIN FETCH — resolvable landmarks near the anchor that are NOT in the Wikivoyage menu.
 *
 * S85 measured the problem: only **22% of the listings we feed resolve to a Wikidata item**, yet
 * **20 of 20** anchors have a resolvable entity within 15 km. The thing a player could actually
 * recognise exists near every anchor; we had simply never fetched it. So the pin is a **FETCH, not a
 * re-ranking of the menu** — nothing in the menu can be promoted into being famous.
 *
 * **S88 answered the question the two sessions before it had not asked: the model USES a fed pin.**
 * Place- and menu-matched, a fed landmark is named in 5/7 openers under the S87 pipeline and 6/8
 * under per-category, against a **19% baseline** for an ordinary fed listing — ~3× lift, far outside
 * the ~20pp naming noise floor. It repeatedly *opens* the piece ("I walked across the Golden Gate
 * Bridge at dawn…"). That is what makes this file load-bearing rather than an experiment.
 *
 * **S89 replaces S87's global pool with PER-CATEGORY queries** (the user's design, measured in S88
 * §8). One narrow query per ontology root, run **concurrently**, first acceptable row each:
 *
 *   THE CATEGORY IS THE FILTER. It subsumes both halves of the old filter stage — a county cannot
 *   win the "museum" slot, so the variant-D allow-list and the admin exclusion both come out, along
 *   with the union pool and the whole pageview ranker. On five *fresh* anchors the old unfiltered
 *   pool returned an airline, two historical states, a standards body and — at two of five —
 *   nothing but administrative units; per-category returned visitable places on all five.
 *
 *   CONCURRENCY IS LOAD-BEARING, not a micro-optimisation. Summed, the eight queries cost 2–5× a
 *   single global query; run in parallel the cost is the slowest one. Measured: median fetch
 *   **12.2 s vs 14.4 s**, worst case **20.4 s vs 82 s then failed**.
 *
 *   A SLOW CATEGORY IS DROPPED, NOT WAITED ON ([CAT_TIMEOUT_MS]). That is where the worst case comes
 *   from — Dalton's landform query alone ran 40.8 s.
 *
 * Naming cannot separate per-category from S87's pipeline (both inside the noise floor at n=8);
 * everything else can, and it all points the same way — **0 vs 1** anchors with no pin, Semarang's
 * Great Mosque against its airport. Its one measured weakness is coverage: one anchor in eight got
 * no pins at all.
 *
 * **Do not re-propose the architectures S88 killed** — the folded type filter (504s on Paris/Munich),
 * the `geosearch` pivot (8/20; `gsradius` caps at 10 km and the 500-cap has no fame ordering), the
 * density-adaptive radius (lost San Francisco the Golden Gate Bridge). See
 * `docs/test-results/session-88/README.md` §1/§5/§7. The reference implementation is `cat_pins` in
 * `pin_ab.py` (`~/StudioProjects/quant-spike/`, off-repo).
 */
@Serializable
data class NearPin(
    val qid: String,
    /** Which category slot this pin won — carried for the read, never fed to the model. */
    val category: String,
    val label: String,
    /**
     * The **enwiki sitelink title**. Not nullable: `?article` is a required pattern, because no
     * English Wikipedia article means we can neither describe the place nor expect anyone to
     * recognise it. Requiring it does the fame filtering and the description sourcing at once.
     */
    val title: String,
    val sitelinks: Int,
    val km: Double,
    /**
     * The article's intro, whitespace-normalised and **uncapped** — [renderNearPinLine] caps it at
     * the feed boundary exactly as [renderListingLine] caps a listing's.
     *
     * Empty only after [redactKnownPlace] has removed everything (a pin whose intro is nothing but
     * the town name); a pin with no intro at all never gets this far. See [NearPinFetcher.fetch].
     */
    val description: String = "",
    /**
     * S187 — the item's own coordinates (`?loc`, already bound by the query; selecting it moves no row), for the
     * `agentic-open` planner's direction word. Null on a pin recorded before S187.
     */
    val lat: Double? = null,
    val lng: Double? = null,
)

// ── The categories ────────────────────────────────────────────────────────────

/**
 * The variant-D roots **split out rather than unioned** — same ontology as S87, no new curation, but
 * each candidate competes only against its own kind.
 *
 * `architectural structure` (Q811979) and `park` (Q22698) are gone from S87's list: the first is so
 * broad that as its own slot it returns whatever the disc's most-linked building happens to be, and
 * the second is subsumed by `protected area` (Q473972), which is what the S88 run used.
 *
 * **Do NOT extend this list** ([[feedback-watch-creeping-curation]]). S87 tuned the root set three
 * times and reverted twice, and a targeted root search over-fit so badly it selected *"any human-made
 * thing"*. The remaining misses go to the model-ranker, not to a longer list.
 */
val PIN_CATEGORIES: List<Pair<String, String>> = listOf(
    "museum" to "Q33506",
    "religious building" to "Q1370598",
    "landform" to "Q271669",
    "body of water" to "Q15324",
    "park / protected area" to "Q473972",
    "archaeological site" to "Q839954",
    "monument" to "Q4989906",
    "tourist attraction" to "Q570116",
)

// ── The name-leak exclusion ───────────────────────────────────────────────────

/**
 * Type-nouns stripped from the anchor's label before [namesTheAnswer] compares it to a candidate.
 * The strip is **required**, not a refinement: without it "Fox Glacier" rejects "Franz Josef
 * Glacier" for sharing the word *Glacier*.
 *
 * Ported verbatim from `near_pin.py`. It is a list of grammatical/geographic type words, not a
 * curation of places — the distinction that keeps this on the right side of
 * [[feedback-watch-creeping-curation]].
 */
private val GENERIC = setOf(
    "national", "park", "mount", "mountain", "lake", "county", "city", "island", "valley",
    "glacier", "river", "bay", "state", "forest", "region", "district", "beach", "north",
    "south", "east", "west", "central", "upper", "lower", "new", "saint", "sankt", "old",
    "reserve", "nature", "arrondissement", "shire", "borough", "township", "the", "and",
)

private val PARENTHETICAL = Regex("""\([^)]*\)""")
private val LETTERS = Regex("""\p{L}+""")

/** An item with no `en`/`mul` label — `wikibase:label` hands back the bare QID. See the filter. */
internal val QID_LABEL = Regex("""Q\d+""")

/**
 * The distinctive words of the anchor's own name — what a pin must not repeat.
 *
 * Parentheticals go first, so "Clarence (New York)" contributes *clarence* and not *york*; then
 * every run of ≥3 Unicode letters that is not a [GENERIC] type-noun.
 */
internal fun answerTokens(anchorLabel: String): Set<String> =
    LETTERS.findAll(PARENTHETICAL.replace(anchorLabel, " "))
        .map { it.value.lowercase() }
        .filter { it.length >= 3 && it !in GENERIC }
        .toSet()

/**
 * True when a candidate's label contains one of the anchor's distinctive tokens as a whole word.
 *
 * **Why we drop these.** Measured across 29 anchors, **8 top pins name their own anchor**, ~6 of
 * them genuinely — *Tunis–Carthage International Airport*, *Newcastle International Sports Centre*,
 * *Yeongdong Station*, *Notre-Dame de Paris*, *Monte Erice*, *Rinjani*. That is the admin-chain rule
 * arriving by a second route, and it is the "derive, don't hand" line applied literally (user, S85:
 * *"we want the user to be able to get the answer, we just don't want to hand it to them"*). It is
 * SELECTION AMONG RETRIEVED CANDIDATES, not the text-redaction pass S58 reverted.
 *
 * It also absorbs most of the airport problem — 3 of 10 fresh top pins were airports, and an airport
 * is usually named for the city it serves.
 *
 * The boundary assertions spell out Unicode letter/digit rather than using `\b` or `\w`: Java's `\w`
 * is ASCII-only by default, so a `\b`-based port would match *erice* inside a label like "Ericé" and
 * quietly diverge from the reference on exactly the accented labels this pipeline is full of.
 */
internal fun namesTheAnswer(label: String, tokens: Set<String>): Boolean {
    val low = label.lowercase()
    return tokens.any { Regex("""(?<![\p{L}\p{N}_])${Regex.escape(it)}(?![\p{L}\p{N}_])""").containsMatchIn(low) }
}

// ── The town-name strip (S89) ─────────────────────────────────────────────────

private val COLLAPSE_SPACE = Regex("""\s+""")
private val ANY_LETTER = Regex("""\p{L}""")

/**
 * Removes the known answer's own name from a fetched description, **on the data side**.
 *
 * **The cost this pays for.** S88 measured that feeding pin descriptions imports town-name leaks:
 * **5 of 15 arm-runs wrote the town name into the opener**, and in 4 of them the fed pin's own
 * description carried it — Gonzaga University's intro says *"in Spokane, Washington"* and the opener
 * said Spokane. v11 already carries a rule for this (*"If its description names the town, write the
 * place and leave that part out"*) and it was ignored about a third of the time. **A rail the data
 * defeats is not a fix** ([[feedback-answer-leak-definition]]); redacting a *known answer* from *our
 * own input* is, and it is precisely what [deLeakAttribution] already does for the postcard credit.
 *
 * **Excision, not sentence-dropping — and the difference was measured before it was written.** Run
 * over the 27 pins of the S88 A/B, dropping every sentence that names the answer removes the
 * IDENTITY sentence of 25 of them ("X is a Catholic cathedral in …"), leaves 6 with nothing at all,
 * and mangles the rest wherever an abbreviation defeats the sentence splitter ("Innsbruck Cathedral,
 * also known as the Cathedral of St."). That is [[project-name-stripping-degrades-by-centrality]]
 * exactly: the town is most central to the one sentence worth feeding. Excising the token keeps all
 * 27 identity sentences and loses none of them entirely.
 *
 * **THIS IS THE MINIMUM, and the version before it was cut back to reach it.** The first S89 build
 * also excised the COUNTRY and then ran eight regexes to repair the grammar the excision broke —
 * neither measured, both added on the way past. Batch 1 measured what they were worth:
 *
 *   • **Nine scarred descriptions were fed across 30 attempts and NOT ONE opener reproduced the
 *     damage.** "the National Assembly of was converted into a museum" went in; nothing broken came
 *     out. The repairs were fixing something only a human reading the log can see.
 *   • **Six of those nine scars were caused by the COUNTRY term**, not the town — and the town is the
 *     term the leak measurement actually asked for (4 of S88's 5 leaks). "South Korea" loses only
 *     "Korea" (because [answerTokens] drops "south" as a type-noun, correctly, for the different job
 *     it was written for) and strands the orphan.
 *   • The country is not withheld from the model anyway: the user message opens "You are in
 *     $country." The rule was only ever that Pip must not STATE it.
 *
 * So the country term and every repair rule came out, on the standing discipline — remove a
 * restriction, measure whether it was needed, re-add only what the read proves load-bearing
 * ([[feedback-subtract-dont-port-for-new-model]], [[feedback-prompt-tuning-beat-baseline]]). What is
 * left is one excision and two mechanical tidies. If the leak rate holds at 0, everything removed was
 * inert and the file stays this size; if the country starts appearing in openers, `leaksLocation`
 * already flags it and the term comes back — alone, without the repairs.
 *
 * **What it does NOT remove is the region** — Washington survives for Spokane, California for San
 * Francisco. We only know the town, and a state is a clue rather than the answer ("derive, don't
 * hand"). If a region-level leak turns out to matter, the fix is another known term passed in here,
 * not a different mechanism.
 */
internal fun redactKnownPlace(text: String, knownPlaces: List<String>): String {
    val tokens = knownPlaces.flatMap { answerTokens(it) }.toSet()
    if (tokens.isEmpty() || text.isBlank()) return text
    // Longest first so a multi-word place cannot be half-removed by a shorter token inside it.
    var out = text
    var hit = false
    for (token in tokens.sortedByDescending { it.length }) {
        val re = Regex("""(?i)(?<![\p{L}\p{N}_])${Regex.escape(token)}(?![\p{L}\p{N}_])""")
        if (re.containsMatchIn(out)) {
            hit = true
            out = re.replace(out, "")
        }
    }
    if (!hit) return text
    // Mechanical, not grammatical: a removed word leaves a double space. Nothing here decides what
    // the sentence should have said.
    out = COLLAPSE_SPACE.replace(out, " ").trim(' ', ',', ';', ':')
    // A description that was nothing but the answer leaves punctuation behind, and "Latah Creek — ."
    // is worse than no description at all. [renderNearPinLine] falls back to the bare name, which is
    // exactly what S87/S88 fed and what 5 of 7 openers still named.
    return if (ANY_LETTER.containsMatchIn(out)) out else ""
}

/** Applies [redactKnownPlace] to a pin's description. The pin's own label is never touched. */
fun NearPin.redactedFor(knownPlaces: List<String>): NearPin =
    copy(description = redactKnownPlace(description, knownPlaces))

/**
 * The pin as its menu line — **`name — description`, the same shape as a listing's.**
 *
 * **S89 reverses S88's bare-name feed, and the reversal is what was measured.** The 3× naming lift
 * S88 read was produced by the arm that fed pins as `name — description`; the description is not a
 * refinement on top of a proven bare name, it is part of the configuration that produced the number
 * ([[feedback-verify-the-control-is-held]]). It is also load-bearing upstream: `cat_pins` DROPS a
 * pin whose article has no intro, so the description is a filter stage and cannot be deferred to a
 * later change without running an arm nobody has read.
 *
 * S88's argument against it — that a description can carry the town — was correct and is now
 * answered on the data side by [redactKnownPlace] rather than by feeding less.
 *
 * Still absent: distance, sitelinks, category. Those are our ranking internals, and a number is
 * exactly the vivid detail 1-bit recites rather than narrates ([[project-1bit-vivid-detail-hijack]]).
 */
fun renderNearPinLine(pin: NearPin): String =
    if (pin.description.isBlank()) pin.label else "${pin.label} — ${capStopDescription(pin.description)}"

/**
 * S91 — **drop a pin the menu already carries.** Measured over the 110 recorded pin-bearing games
 * (S90 + S91): a pin's own name is already a listing name in **57 of them, 52%**, and the duplicate
 * line goes into the slot S90's gate proved is the most valuable in the message — position 1–3 is
 * named 60% of the time against 11% at 7+. Spending it on a line the model already has is the one
 * cost that buys nothing at all.
 *
 * **Exact match only, and that is a measured choice, not caution.** A containment rule ("one name
 * contains the other") would drop 35 further pins, and the pairs show what they are: *Golden Gate,
 * **Vladimir*** and *Dormition Cathedral, **Vladimir*** both vanish because some listing is called
 * *Vladimir*. That is the filter drifting into a curated database ([[feedback-watch-creeping-curation]])
 * — it would delete the two best pins in that game. Only a name that IS the listing's name goes.
 *
 * Matched on [NearPin.label] (the name actually fed) OR [NearPin.title] (the sitelink, which carries
 * the disambiguator — *San Gervasio* vs *San Gervasio (Maya site)*), after normalising case,
 * punctuation, a leading article and any parenthetical. Label alone catches 57; the title adds the
 * disambiguated forms.
 */
fun List<NearPin>.withoutMenuDuplicates(menu: List<Listing>): List<NearPin> {
    val names = menu.mapNotNull { placeKey(it.name).takeIf(String::isNotEmpty) }.toSet()
    // S105b — **and by QID, which a name match cannot see across languages.** Paris/1st was offered
    // the Louvre twice: `Louvre Museum` as a pin and `Musée du Louvre` as a listing. Neither
    // `placeKey` normalisation nor the title fallback can equate those — they share no token — so the
    // duplicate reached the feed and spent one of the three clue slots on a repeat.
    //
    // This is not the containment rule the doc above rejects. A QID **is** identity: matching on it
    // cannot delete *Golden Gate, Vladimir* because some listing is called *Vladimir*, because those
    // are different items. It is a stricter test than the name match, not a looser one, which is why
    // it can be added without reopening [[feedback-watch-creeping-curation]].
    val qids = menu.mapNotNull { it.wikidata?.trim()?.takeIf(String::isNotEmpty) }.toSet()
    if (names.isEmpty() && qids.isEmpty()) return this
    return filterNot { pin ->
        val label = placeKey(pin.label)
        val title = placeKey(pin.title)
        pin.qid in qids ||
            (label.isNotEmpty() && label in names) || (title.isNotEmpty() && title in names)
    }
}

/** Case, punctuation, a leading article and any parenthetical removed — nothing else. */
private fun placeKey(name: String?): String =
    (name ?: "")
        .lowercase()
        .replace(Regex("""^(the|le|la|el)\s+"""), "")
        .replace(Regex("""\([^)]*\)"""), " ")
        .replace(Regex("""[^a-z0-9 ]"""), " ")
        .trim()
        .replace(Regex("""\s+"""), " ")

// ── The fetch ─────────────────────────────────────────────────────────────────

/** The disc S85 measured resolvable entities in, and every S87/S88 threshold was cut at. */
private const val NEAR_PIN_RADIUS_KM = 15

/**
 * Per-category budget. **A category that exceeds it is dropped, not waited on** — that is where
 * per-category's 20 s worst case comes from against the global pool's 82-s-then-failed, and it is
 * only affordable because the other seven queries are in flight at the same time.
 *
 * This SUPERSEDES S88's 65 s client timeout and its rationale ("a shorter client timeout just kills
 * queries WDQS answers at 58 s"). That was right for one query the anchor depends on entirely; it is
 * wrong for one of eight slots, where waiting a further 40 s buys a single extra pin.
 */
private const val CAT_TIMEOUT_MS = 20_000L

/** Retry budget for the intro fetch — the one call whose failure costs the anchor every pin. */
private const val INTRO_TRIES = 3
private const val INTRO_BACKOFF_MS = 4_000L

/**
 * A remote step of the near-pin fetch failed after its retries. Distinct from "this anchor has no
 * eligible pin", which is an empty list — see [WikipediaIntroClient.intros] for what conflating the
 * two cost.
 */
class NearPinFetchException(message: String, cause: Throwable?) : RuntimeException(message, cause)

/**
 * Assembles the pipeline. Returns pins **best-first by sitelinks**; the opener feeds them all, and
 * the ranking is what a clue-reserve split would cut against.
 *
 * **Ranking is by SITELINKS here, not pageviews, and that is not a regression from S87.** Sitelinks
 * is backwards as a *global* score — bot-made commune stubs outrank a Roman arch — but once communes
 * and admin units cannot enter a category at all, it ranks same-kind candidates acceptably, and it
 * is free where pageviews is a separate service with a cold-cache continuation trap that scored two
 * thirds of a pool at zero without a single error (S88 §2). The whole [PageviewClient] is gone.
 */
class NearPinFetcher(
    private val wdqs: WikidataQueryClient = WikidataQueryClient(),
    private val intros: WikipediaIntroClient = WikipediaIntroClient(),
    private val radiusKm: Int = NEAR_PIN_RADIUS_KM,
) : AutoCloseable {

    suspend fun fetch(
        anchorLabel: String,
        lat: Double,
        lng: Double,
        /** S187 — told each DROPPED category's name after the fetch (the open arm counts them); main passes nothing. */
        onDropped: (List<String>) -> Unit = {},
    ): List<NearPin> = coroutineScope {
        val tokens = answerTokens(anchorLabel)
        val dropped = BooleanArray(PIN_CATEGORIES.size)

        // ① EVERY CATEGORY AT ONCE. The wall clock is the slowest query, not the sum.
        val results = PIN_CATEGORIES.mapIndexed { k, (name, root) ->
            async {
                // A dead category is DROPPED — one empty slot out of eight, not a dead anchor. It is
                // still logged distinctly from a genuine empty result, because S88 lost Yangon its
                // Shwedagon Pagoda to a failure that read as a negative and nothing said so.
                val rows = try {
                    withTimeoutOrNull(CAT_TIMEOUT_MS) { wdqs.byCategory(root, lat, lng, radiusKm) }
                } catch (c: CancellationException) {
                    // Structured concurrency: the batch cancels its opener job on Play, and a
                    // catch-all that swallowed this would leave eight queries running against a game
                    // nobody is waiting for. `withTimeoutOrNull` handles its OWN timeout above.
                    throw c
                } catch (t: Throwable) {
                    Log.w(TAG, "Category '$name' failed for '$anchorLabel'", t); null
                }
                if (rows == null) {
                    Log.w(TAG, "Category '$name' dropped for '$anchorLabel' (timeout or error)")
                    dropped[k] = true
                    return@async null
                }
                // The first acceptable row. `LIMIT 2` exists so a rejected top row has a spare, not
                // so we feed two of a kind.
                rows.firstOrNull { row ->
                    // `wikibase:label` falls back to the bare QID when an item has no en/mul label,
                    // and that string would be fed to the model as a place Pip went — a fresh draw
                    // produced `Q125335943` as Mangshi's top pin.
                    !QID_LABEL.matches(row.label) && !namesTheAnswer(row.label, tokens)
                }?.let { NearPin(it.qid, name, it.label, it.title, it.sitelinks, it.km, lat = it.lat, lng = it.lng) }
            }
        }.awaitAll()
        onDropped(PIN_CATEGORIES.filterIndexed { k, _ -> dropped[k] }.map { it.first })

        // ② RANK, and dedupe. A place can legitimately win two slots — Semarang's Port of Tanjung
        // Emas won both "body of water" and "tourist attraction" in the S88 run and was fed twice,
        // which the reference does not guard against and which spends a menu line on a repeat.
        // The label tiebreak is for reproducibility, not quality: the reference collects in
        // completion order, so its own ties resolve differently run to run, and a fetch that
        // re-rolls between runs is not menu-matched ([[feedback-verify-the-control-is-held]]).
        val ranked = results.filterNotNull()
            .distinctBy { it.qid }
            .sortedWith(compareByDescending<NearPin> { it.sitelinks }.thenBy { it.label })
        if (ranked.isEmpty()) {
            Log.w(TAG, "No near-pin for '$anchorLabel' — all ${PIN_CATEGORIES.size} categories empty")
            return@coroutineScope emptyList()
        }

        // ③ ONE batched intro fetch for the lot, and NO INTRO MEANS DROPPED. The article is the
        // description's only source, so a pin without one would be fed as a bare name we cannot say
        // anything about.
        val text = intros.intros(ranked.map { it.title })
        val pins = ranked.mapNotNull { pin ->
            text[pin.title]?.takeIf { it.isNotBlank() }?.let { pin.copy(description = it) }
        }

        Log.i(
            TAG,
            "Near-pin '$anchorLabel': ${ranked.size}/${PIN_CATEGORIES.size} categories filled → " +
                "${pins.size} with an intro → " +
                (pins.firstOrNull()?.let { "TOP ${it.label} (${it.category}, ${it.sitelinks} sl, ${it.km} km)" }
                    ?: "no pin"),
        )
        pins
    }

    override fun close() {
        wdqs.close()
        intros.close()
    }

    private companion object {
        const val TAG = "NearPin"
    }
}

/** One row of a category query. */
internal data class PinRow(
    val qid: String,
    val label: String,
    val sitelinks: Int,
    val km: Double,
    val title: String,
    val lat: Double? = null,
    val lng: Double? = null,
)

// ── Wikidata Query Service (SPARQL, keyless) ──────────────────────────────────

/**
 * WDQS access — a different host from the `wbgetentities` [WikidataClient] this module already has,
 * because a geo search around a coordinate is only expressible in SPARQL.
 *
 * `?article` is a required pattern and it is doing two jobs. It pulls the **enwiki sitelink**, which
 * is the only correct input to a title-keyed lookup — a first S87 probe scored `Warner Bros.
 * Studios, Leavesden`, the Wikidata *label*, with a comma, and got some other article's traffic
 * back with no error at all. And by requiring an English article to exist it filters for the kind of
 * fame the pin exists to supply.
 */
class WikidataQueryClient(
    private val client: HttpClient = HttpClient {
        install(HttpTimeout) {
            requestTimeoutMillis = CAT_TIMEOUT_MS
            connectTimeoutMillis = 8_000
            socketTimeoutMillis = CAT_TIMEOUT_MS
        }
    },
) : AutoCloseable {

    private val endpoint = "https://query.wikidata.org/sparql"
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /**
     * The candidates of one category within [radiusKm], most-linked first.
     *
     * **`?item` is a stability tiebreak, and it is load-bearing.** `DESC(?sl)` truncates mid-tie and
     * SPARQL does not define an order within a tie, so without a second key the result silently
     * varies between runs. Measured on Newcastle (NSW) during the S88 port: two runs minutes apart
     * put the same candidate inside the pool once and outside it once, and outside it the anchor
     * lost its best pin. The tiebreak does not make a boundary candidate *survive*; it makes the
     * fetch **reproducible**, which is the property S86 had to rebuild the menu seed to get.
     *
     * `LIMIT 2` is a spare, not a second pin: the top row can be a bare QID or can name the anchor,
     * and one replacement is enough at the rate those occur.
     */
    internal suspend fun byCategory(root: String, lat: Double, lng: Double, radiusKm: Int): List<PinRow> {
        val query = """
            SELECT ?item ?itemLabel ?sl ?dist ?article ?loc WHERE {
              ?item wdt:P31/wdt:P279* wd:$root .
              SERVICE wikibase:around {
                ?item wdt:P625 ?loc .
                bd:serviceParam wikibase:center "Point($lng $lat)"^^geo:wktLiteral .
                bd:serviceParam wikibase:radius "$radiusKm" .
                bd:serviceParam wikibase:distance ?dist .
              }
              ?item wikibase:sitelinks ?sl .
              ?article schema:about ?item ; schema:isPartOf <https://en.wikipedia.org/> .
              SERVICE wikibase:label { bd:serviceParam wikibase:language "en,mul" . }
            }
            ORDER BY DESC(?sl) ?item
            LIMIT 2
        """.trimIndent()
        return select(query).mapNotNull { row ->
            PinRow(
                qid = row.str("item")?.substringAfterLast('/') ?: return@mapNotNull null,
                label = row.str("itemLabel") ?: return@mapNotNull null,
                sitelinks = row.str("sl")?.toIntOrNull() ?: 0,
                km = ((row.str("dist")?.toDoubleOrNull() ?: 0.0) * 10).roundToInt() / 10.0,
                title = row.str("article")?.let(::titleFromArticleUrl) ?: return@mapNotNull null,
                lat = row.str("loc")?.let(::wktPoint)?.second,
                lng = row.str("loc")?.let(::wktPoint)?.first,
            )
        }
    }

    /**
     * **One attempt, and it throws.** WDQS is genuinely flaky under public load — measured across
     * ~60 timed queries during the S88 port, the same query on the same anchor ran in 0.3 s and 16 s
     * minutes apart — and S88's lesson was that swallowing that as an empty list makes a dead query
     * indistinguishable from a genuine negative.
     *
     * The retry that lesson bought is deliberately NOT here. It belonged to a pipeline where one
     * query was the whole anchor; here a failure costs one category of eight, and a 4-s-backoff
     * retry inside a 20 s budget would spend the latency win that is per-category's entire measured
     * advantage. The caller keeps the other half of the lesson: [NearPinFetcher.fetch] logs a dropped
     * category distinctly from an empty one.
     */
    private suspend fun select(query: String): List<JsonObject> {
        val body = client.get(endpoint) {
            url {
                parameters.append("query", query)
                parameters.append("format", "json")
            }
            headers {
                append(HttpHeaders.UserAgent, WEND_USER_AGENT)
                append(HttpHeaders.Accept, "application/sparql-results+json")
            }
        }.bodyAsText()
        return json.parseToJsonElement(body).jsonObject["results"]?.jsonObject
            ?.get("bindings")?.jsonArray?.mapNotNull { it as? JsonObject }
            .orEmpty()
    }

    override fun close() = client.close()
}

/** `Point(2.29 48.85)` → (lng, lat); null on anything else (a globe-qualified or malformed literal). */
internal fun wktPoint(wkt: String): Pair<Double, Double>? {
    val m = Regex("""Point\(\s*(-?[\d.]+)\s+(-?[\d.]+)\s*\)""").find(wkt) ?: return null
    return (m.groupValues[1].toDoubleOrNull() ?: return null) to (m.groupValues[2].toDoubleOrNull() ?: return null)
}

private fun JsonObject.str(name: String): String? =
    this[name]?.jsonObject?.get("value")?.jsonPrimitive?.contentOrNull

/**
 * `https://en.wikipedia.org/wiki/Arch_of_Germanicus` → `Arch of Germanicus`. Percent-decoded before
 * the underscores are swapped, because a title can legitimately contain both.
 */
internal fun titleFromArticleUrl(url: String): String =
    // S111 — was `java.net.URLDecoder.decode(.., "UTF-8")`, fully qualified with no import, so the
    // coupling audit could not see it. `decodeURLPart` is ktor's PATH decoder and is the more correct
    // one here: URLDecoder is form/query decoding, and it turns a literal `+` into a space. MediaWiki
    // percent-encodes `+` in titles (`C%2B%2B`), so the two agree on every URL this is handed; they
    // would disagree only on a raw `+` in a path, which MediaWiki does not emit.
    url.substringAfterLast('/').decodeURLPart().replace('_', ' ')

// ── Wikipedia intros (MediaWiki Action API, keyless, batched) ──────────────────

/** `exlimit=20` is the extracts extension's own cap, and the reason this is a loop at all. */
private const val INTRO_BATCH = 20

/**
 * The lead section of each article, in one call per 20 titles.
 *
 * `exintro` + `explaintext` gives the intro as plain text: the identity sentence, which is the
 * sentence that says what the place IS and the one the model can actually narrate from. Nothing
 * here caps it — [renderNearPinLine] applies [capStopDescription] at the feed boundary, so one cap
 * policy governs every line in the message.
 */
class WikipediaIntroClient(
    private val client: HttpClient = HttpClient {
        install(HttpTimeout) {
            requestTimeoutMillis = 40_000
            connectTimeoutMillis = 8_000
            socketTimeoutMillis = 40_000
        }
    },
) : AutoCloseable {

    private val api = "https://en.wikipedia.org/w/api.php"
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /**
     * **Retried, and then it throws.** The reference swallows a failed batch (`except: continue`),
     * which here would drop every pin the anchor has and read downstream as "this place has no
     * landmarks" — the S88 conflation, on the one call that can cause it. One call per anchor, so
     * the retry costs nothing when it is not needed.
     */
    suspend fun intros(titles: List<String>): Map<String, String> {
        val out = HashMap<String, String>()
        for (batch in titles.distinct().chunked(INTRO_BATCH)) {
            val body = fetchWithRetry(batch)
            val query = runCatching { json.parseToJsonElement(body).jsonObject["query"]?.jsonObject }
                .getOrNull() ?: continue
            // MediaWiki answers under the title it resolved to, not the one we asked for: it
            // normalises (underscores, leading case) and, with `redirects=1`, follows redirects.
            // Both mappings have to be inverted or the extract is filed under a key no pin holds and
            // the pin is dropped as "no intro".
            val asked = HashMap<String, String>()
            for (key in listOf("normalized", "redirects")) {
                query[key]?.jsonArray?.forEach { n ->
                    val o = n as? JsonObject ?: return@forEach
                    val from = o["from"]?.jsonPrimitive?.contentOrNull
                    val to = o["to"]?.jsonPrimitive?.contentOrNull
                    if (from != null && to != null) asked[to] = asked[from] ?: from
                }
            }
            query["pages"]?.jsonArray?.forEach { p ->
                val page = p as? JsonObject ?: return@forEach
                val title = page["title"]?.jsonPrimitive?.contentOrNull ?: return@forEach
                val extract = page["extract"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                if (extract.isNotEmpty()) out[asked[title] ?: title] = COLLAPSE_SPACE.replace(extract, " ")
            }
        }
        return out
    }

    private suspend fun fetchWithRetry(batch: List<String>): String {
        var last: Throwable? = null
        repeat(INTRO_TRIES) { attempt ->
            try {
                return client.get(api) {
                    url {
                        parameters.append("action", "query")
                        parameters.append("format", "json")
                        parameters.append("formatversion", "2")
                        parameters.append("prop", "extracts")
                        parameters.append("exintro", "1")
                        parameters.append("explaintext", "1")
                        parameters.append("exlimit", INTRO_BATCH.toString())
                        parameters.append("redirects", "1")
                        parameters.append("titles", batch.joinToString("|"))
                    }
                    headers { append(HttpHeaders.UserAgent, WEND_USER_AGENT) }
                }.bodyAsText()
            } catch (t: Throwable) {
                last = t
                Log.w("NearPin", "Intro batch failed (${batch.size} titles, attempt ${attempt + 1})", t)
                if (attempt < INTRO_TRIES - 1) delay(INTRO_BACKOFF_MS * (attempt + 1))
            }
        }
        throw NearPinFetchException("Intro batch failed after $INTRO_TRIES attempts", last)
    }

    override fun close() = client.close()
}

/**
 * Integer median, truncating the midpoint of an even-sized sample — `statistics.median` + `int()`.
 * Kept from the S88 pageview ranker it was written for: the port-check reports median fetch times
 * against the reference's, which is the number per-category was adopted on.
 */
internal fun median(values: List<Int>): Int {
    if (values.isEmpty()) return 0
    val s = values.sorted()
    val mid = s.size / 2
    return if (s.size % 2 == 1) s[mid] else (s[mid - 1] + s[mid]) / 2
}
