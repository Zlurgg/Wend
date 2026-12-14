package uk.co.zlurgg.game

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import uk.co.zlurgg.harness.PinFraming
import uk.co.zlurgg.harness.AnchorPicker
import uk.co.zlurgg.harness.CuratedAnchorPicker
import uk.co.zlurgg.harness.ItemImageFetcher
import uk.co.zlurgg.harness.MultiCountryAnchors
import uk.co.zlurgg.harness.RandomWikivoyageAnchorPicker
import uk.co.zlurgg.harness.ReverseGeocoder
import uk.co.zlurgg.harness.UpperRungFetcher
import uk.co.zlurgg.harness.WikidataClient
import uk.co.zlurgg.harness.WikitextCache
import uk.co.zlurgg.harness.WikivoyageClient
import uk.co.zlurgg.harness.WikivoyagePrimaryFetcher
import uk.co.zlurgg.harness.PIN_CATEGORIES
import uk.co.zlurgg.harness.NearPinFetcher
import uk.co.zlurgg.harness.OPEN_RADIUS_KM
import uk.co.zlurgg.harness.OsmElement
import uk.co.zlurgg.harness.OverpassClient
import uk.co.zlurgg.harness.foodQuery
import uk.co.zlurgg.harness.openDataOverpassClient
import uk.co.zlurgg.narrator.PlaceNarrator

/**
 * S111 — **one wiring, both platforms.** The reason this exists rather than each front-end
 * assembling its own `GameSession`.
 *
 * The whole point of the iOS arm is to run Apple's model against Bonsai on the same game. That only
 * means anything if the two are handed the same collaborators: the same fetchers, the same upper-rung
 * material, the same image channels, the same reverse geocoder. S111 has already been caught once by
 * a front-end assembling its own inputs — `OpenerSlice` fed every near-pin where `GameSession`
 * applies a hold-back, and the resulting difference would have been read as a difference in the
 * MODEL. Two hand-written wirings is that same defect with ten times the surface.
 *
 * **The narrator is the only thing an arm is allowed to vary IMPLICITLY.** Everything else is
 * constructed here. S112 adds exactly one explicit exception, [armRails] — a declared object that
 * defaults to what every prior number was measured under and is stamped into every record, so a
 * subtraction is legible on disk instead of being an edit to a constant that would move both arms.
 */
fun buildGameSession(
    narrator: PlaceNarrator,
    appScope: CoroutineScope,
    recorder: RecordSink? = null,
    /** Article wikitext, shared by the town path and the upper rungs. In-memory if not supplied. */
    articleCache: WikitextCache = InMemoryWikitextCache(),
    /** The random-anchor pool (a 30-day TTL on Android). In-memory if not supplied. */
    poolCache: WikitextCache = InMemoryWikitextCache(),
    gitCommit: String? = null,
    /** Dev-tools hooks. Android supplies these; a batch harness has no use for them. */
    armBonsai: (() -> String)? = null,
    armNano: (() -> String)? = null,
    nanoProbe: (suspend () -> String)? = null,
    /**
     * S112 — **the second thing an arm may vary, and the last.**
     *
     * The rule above says the narrator is the only one, and it was written against IMPLICIT variation
     * — a collaborator that differs because nobody noticed. This is the opposite: one declared object
     * ([ArmRails]), defaulting byte-exact to what every prior number was measured under, stamped into
     * every record. It exists because subtracting a compensation rail is the whole point of the Apple
     * arm ([[feedback-subtract-dont-port-for-new-model]]) and editing the constants would move the
     * BONSAI arm with it — a change to both arms measures nothing.
     */
    // S162 — no default: every caller passes one, and a defaulted arm is the decision nobody made at
    // the call site (S121 → S128; CLAUDE.md *buildGameSession still defaults to it*).
    armRails: ArmRails,
    /** S179 — the agentic arm's pass 1 ([ArmRails.agenticDay]); null everywhere else. */
    dayPlanner: DayPlanner? = null,
    /** S182 — the research pass ([ArmRails.agenticResearch]); null everywhere else. */
    stopResearcher: StopResearcher? = null,
    /** S182 — pass 1 replayed from a paired batch's records, by anchor label; null plans live. */
    planReplay: ((String) -> AgenticRecord?)? = null,
    /** S186 — the MapKit arm's fetches ([ArmRails.agenticList]); null everywhere else. */
    placeHarness: PlaceHarness? = null,
    /** S187 — the `agentic-open` arm's fetches; null builds main's own (near-pins at 5 km, one Overpass food query) when the arm is on. */
    openData: OpenDataFetch? = null,
): GameSession {
    val wikivoyage = WikivoyageClient()
    // S112 — the menu ceiling is an arm's knob, defaulting to `DEFAULT_MAX_MENU_LINES`. It is passed
    // HERE rather than per batch because the fetcher owns it, and the fetcher is constructed once —
    // which is also why the rails travel as one object rather than as loose parameters.
    val fetcher = WikivoyagePrimaryFetcher(
        wikivoyage,
        articleCache,
        maxMenuLines = armRails.maxMenuLines,
        menuFilter = armRails.menuFilter,
        // S122 — the mask arm feeds CLEAN and covers at the projection instead.
        stripKnownNames = !armRails.maskAnswerTerms,
        orderFromCentre = menuOrdersFromCentre(armRails),
    )
    // S102 — the wikidata client is the rung's own typed leak terms. Without it the rail is
    // chain-only and blind to everything that resolves the unit without being one of its parents.
    val upperRung = UpperRungFetcher(wikivoyage, articleCache, WikidataClient())
    val itemImages = ItemImageFetcher(WikidataClient())
    val geocoder = ReverseGeocoder()
    val picker: AnchorPicker = RandomWikivoyageAnchorPicker(
        client = wikivoyage,
        poolCache = poolCache,
        articleCache = articleCache,
        fallback = CuratedAnchorPicker(MultiCountryAnchors.corpus),
    )
    return GameSession(
        narrator, fetcher, appScope,
        recorder = recorder,
        gitCommit = gitCommit,
        armBonsai = armBonsai,
        armNano = armNano,
        nanoProbe = nanoProbe,
        itineraryContext = fetcher::fetchItineraryContext,
        upperRungMaterial = upperRung::fetch,
        unitImageFor = upperRung::unitImage,
        itemImageFor = itemImages::image,
        anchorPicker = picker,
        reverseGeocode = geocoder::lookup,
        armRails = armRails,
        dayPlanner = dayPlanner,
        stopResearcher = stopResearcher,
        planReplay = planReplay,
        placeHarness = placeHarness,
        openData = openData ?: if (armRails.agenticDay && armRails.agenticOpen) LiveOpenDataFetch() else null,
    )
}

/** S188 — main's lever only: the open arm's menu stays main's fixed one, so its pair isolates the sights (`pin-variety` 2). */
internal fun menuOrdersFromCentre(rails: ArmRails): Boolean = rails.pinCentre && !(rails.agenticDay && rails.agenticOpen)

/**
 * S187 — the `agentic-open` arm's fetches, live: **main's own near-pin fetcher** at 5 km (the same categories, ranking and
 * intro fetch, so fame and detail come together), and one Overpass food query per pin. Wikidata as main runs it; Overpass serial.
 */
class LiveOpenDataFetch(
    private val pins: NearPinFetcher = NearPinFetcher(radiusKm = OPEN_RADIUS_KM.toInt()),
    private val overpass: OverpassClient = openDataOverpassClient(),
) : OpenDataFetch {
    override suspend fun sights(anchorLabel: String, lat: Double, lng: Double): SightsFetch {
        var dropped = emptyList<String>()
        val got = pins.fetch(anchorLabel, lat, lng) { dropped = it }
        return SightsFetch(got, dropped, PIN_CATEGORIES.size)
    }
    override suspend fun food(lat: Double, lng: Double): List<OsmElement> = overpass.query(foodQuery(lat, lng)).elements
}

/**
 * A [WikitextCache] that lives for the process. Not a substitute for the disk cache — it buys
 * nothing across launches — but within one batch the upper rungs re-request the same unit articles
 * repeatedly, so it keeps a 20-game run from re-fetching them 20 times.
 *
 * The degrade is the one the interface documents: on a fetch failure it serves a stale copy if it
 * has one, so a network blip does not break a game mid-batch.
 */
class InMemoryWikitextCache : WikitextCache {

    private val entries = mutableMapOf<String, String>()
    private val lock = Mutex()

    override suspend fun getOrFetch(title: String, fetch: suspend () -> String?): String? {
        lock.withLock { entries[title] }?.let { return it }
        val fetched = try {
            fetch()
        } catch (t: Throwable) {
            return lock.withLock { entries[title] }
        }
        if (fetched.isNullOrBlank()) return lock.withLock { entries[title] }
        lock.withLock { entries[title] = fetched }
        return fetched
    }
}


/**
 * The scope a `GameSession` launches its work into. `SupervisorJob` so one failed game does not
 * cancel the batch, `Dispatchers.Default` because the work is network + model, never UI.
 *
 * Here rather than in each front-end for the same reason as [buildGameSession]: a difference in the
 * dispatcher is a difference in how a batch behaves under failure.
 */
fun defaultAppScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

/**
 * Bridge [GameSession.state] to a callback, so a Swift front-end can follow a batch.
 *
 * Kotlin/Native exports a `StateFlow` but not a way to collect one from Swift — `collect` is a
 * suspending function on an interface, which is the one shape the Objective-C export cannot carry.
 * Returns the [Job] so the caller can stop observing.
 */
fun GameSession.observeState(scope: CoroutineScope, onChange: (GameState) -> Unit): Job =
    scope.launch { state.collect { onChange(it) } }


/**
 * Swift-facing convenience over [buildGameSession]. **Kotlin default arguments do not survive the
 * Objective-C export**, so without this a Swift caller would have to construct every collaborator by
 * hand — which is precisely the hand-wiring this factory exists to prevent.
 *
 * The narrator and where records go are the only two things an arm varies.
 */
fun standardGameSession(
    narrator: PlaceNarrator,
    recorder: RecordSink?,
    appScope: CoroutineScope,
    /** S112 — the arm's rails. Swift passes [ArmRails.BASELINE] for the S111-comparable run. */
    armRails: ArmRails,
): GameSession = buildGameSession(
    narrator = narrator,
    appScope = appScope,
    recorder = recorder,
    armRails = armRails,
)

/**
 * S112 — Swift-facing `replayCapturedBatch`, for the same reason [standardGameSession] exists:
 * Kotlin default arguments do not survive the Objective-C export.
 *
 * **This is the arm's real economy.** Apple's backend is seedless and greedy, so one draw per prompt
 * is exact — a place-matched replay over the same captured anchors makes two arms differ by the
 * prompt alone, with no repeated sampling to average. Bonsai cannot do that; every one of its arms
 * has to clear a ~20pp noise floor at n=10 ([[feedback-verify-the-control-is-held]]).
 *
 * The one thing that is NOT matched across replays is the live weather block, which is fetched per
 * run and moves with the real date and temperature. It is a few tokens at the end of the message and
 * it is named here rather than left to be discovered.
 */
fun GameSession.replayCapturedOpeners() = replayCapturedBatch(withNearPin = true)

/**
 * S113 — **a fresh random draw of openers**, Swift-facing (Kotlin default arguments do not survive
 * the Objective-C export).
 *
 * The counterpart to [replayCapturedOpeners], and the mode the tuning session runs in. **No two runs
 * share a place**, so nothing can be fitted to a sample ([[feedback-fresh-anchors-each-pass]];
 * user, S112-close: *"make sure we are using random selection of locations / data each time — don't
 * repeat runs on the same ones"*).
 *
 * **What it costs, stated rather than discovered:** a fresh draw reintroduces the ~20pp noise floor
 * at n≈10–20 that a place-matched replay does not have. That is affordable for S113 because its
 * headline row is a 25% failure aimed at ~0 — a change that large clears the floor — and unaffordable
 * for a subtle one, which is why a small effect needs a bigger draw rather than a repeated one.
 */
fun GameSession.runFreshOpeners(count: Int) = runBatch(count = count, withNearPin = true)

/**
 * S112 — resolve an arm name to its rails, for a front-end that takes one on the command line.
 *
 * Here rather than in Swift so **both platforms name an arm the same way**, and so an unknown name
 * is a loud failure rather than a silent fall back to the baseline — a batch mislabelled as the
 * baseline is the one error that would quietly corrupt the comparison
 * ([[feedback-verify-the-control-is-held]]).
 */
/**
 * S121 — the display cap's value. **600 is the threshold `compare_arms.py` already calls a RUNAWAY**,
 * so the constant's job is *do not show the player what the harness already counts as one* rather
 * than a length preference (a constant is a rail too — user, S112).
 */
const val DISPLAY_WORD_CAP = 600

/** The bench process arm since S153 (`seeded-default-joined-past-trim-onway`), and the S157 clue screen's control. */
private fun processArm(): ArmRails =
    ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY)

/** S175 — `APPLE_DEFAULT`, bench-seeded: the control every Apple opener arm since S175 pairs with. */
private fun appleBenchControl(): ArmRails =
    ArmRails.APPLE_DEFAULT.copy(
        deterministicSeed = true,
        openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE,
    )

/** S187 — the `agentic-open` arm, one value so its two pickers derive from it. */
private fun openArm(picker: OpenPicker): ArmRails = appleBenchControl().copy(agenticDay = true, agenticOpen = true, openPicker = picker)

/** S164 — the planned-day trial's current best (S163), one value so its subjects derive from it. */
private fun distancePlanArm(): ArmRails =
    processArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN)

/** S165 — the trial's current best (S164's reach arm), one value so its subjects derive from it. */
private fun reachArm(): ArmRails = distancePlanArm().copy(pinsWithinReach = true)

/**
 * S162 — **what a launch plays: the named arm, or the route's default when none is named.** The one
 * entry point every front-end calls (iOS, Android, `wend-gen`), so a launch must say which MODEL it runs
 * and the default can never be the other model's. An unknown name is still null — fatal at the caller.
 */
fun armRailsFor(route: ModelRoute, name: String?): ArmRails? =
    if (name == null) ArmRails.defaultFor(route) else armRailsNamed(name)

fun armRailsNamed(name: String?): ArmRails? = when (name?.lowercase()) {
    // S121 — an unnamed launch played [ArmRails.DEFAULT]. S162 — **it has no answer here any more**:
    // the default depends on the model, so an unnamed launch goes through [armRailsFor] with its route,
    // and a caller that still asks this for `null` fails loudly instead of playing the wrong model's arm.
    // `baseline` stays reachable BY NAME so every prior number remains reproducible.
    null -> null
    "apple-default" -> ArmRails.APPLE_DEFAULT
    "bonsai-default" -> ArmRails.DEFAULT
    "baseline", "v11" -> ArmRails.BASELINE
    "no-retries" -> ArmRails.BASELINE.copy(retries = false)
    // S113 — the decoder arm. Retries come back ON because sampling is what makes them work at all:
    // with a varying seed, attempt N+1 is a genuinely different generation for the first time on this
    // arm. Measuring a sampled decoder with the retries still disabled would leave the rails inert for
    // a reason that no longer holds.
    "sampled" -> ArmRails.BASELINE.copy(sampled = true)
    "ban-plain" -> ArmRails.BASELINE.copy(retries = false, openerRail = OpenerRail.V11_BAN_PLAIN)
    "no-short-note" -> ArmRails.BASELINE.copy(retries = false, openerRail = OpenerRail.V11_NO_SHORT_NOTE)
    "no-scoping" -> ArmRails.BASELINE.copy(retries = false, openerRail = OpenerRail.V11_NO_SCOPING)
    "minimal" -> ArmRails.BASELINE.copy(retries = false, openerRail = OpenerRail.MINIMAL)
    // S113's `sampled-*` prompt arms were REMOVED at S125 — see `docs/notes/arm-archive.md`. They
    // were never named in a result and could not have produced one: an unseeded arm cannot answer a
    // prompt question at all, which is why S119 registered the seeded twins instead (S113 run 5).
    // S113 run 2 — **the temperature arm, and it is a SUBTRACTION.** 0.5 is Bonsai's constant and
    // temperature below 1.0 sharpens the distribution, which is the wrong direction for an attractor
    // the sampler could not escape at 0.5 (run 1: loops flat at 3/12). 1.0 is the model's own
    // distribution with the borrowed sharpening removed. See `ArmRails.temperature`.
    "sampled-t10" -> ArmRails.BASELINE.copy(sampled = true, temperature = 1.0)
    // S113 run 3 — the template arm. Read against `sampled`, not against greedy.
    "sampled-rotate" -> ArmRails.BASELINE.copy(sampled = true, anglePolicy = AnglePolicy.ROTATE)
    // S113 run 4 — the termination arm. Read against `sampled`.
    "sampled-home" -> ArmRails.BASELINE.copy(sampled = true, anglePolicy = AnglePolicy.HOME)
    // S113 — the HARNESS arm. Everything above varies the model's inputs; this varies which of the
    // model's outputs we keep. See `ArmRails.loopAwarePick`.
    "sampled-notloop" -> ArmRails.BASELINE.copy(sampled = true, loopAwarePick = true)
    // S113 — the SEED-MATCHED arms. Everything above pairs on place and prompt only; these pair on
    // the draw as well, which is what a sampled A/B needs to be an A/B. See `ArmRails.deterministicSeed`.
    "seeded" -> ArmRails.BASELINE.copy(sampled = true, deterministicSeed = true)
    "seeded-notloop" -> ArmRails.BASELINE.copy(sampled = true, deterministicSeed = true, loopAwarePick = true)
    // S117 — **the sampling-MODE arms.** `top: 20` is Bonsai's `TOP_K` and has been the Apple arm's
    // hardcoded truncation since S113; `probabilityThreshold: 0.9` is Bonsai's `TOP_P`, the half of
    // its policy that was dropped when this arm was wired, and it has never run on this model.
    // Both are SEEDED, because a sampled replay is only paired if the seed is too (S113 run 5).
    "seeded-nucleus" -> ArmRails.BASELINE.copy(
        sampled = true, deterministicSeed = true, samplingMode = SamplingMode.NUCLEUS,
    )
    // S117 — **the REVERT's read.** `baseline` is the shipping path with S116's menu filter gone;
    // this is the same arm with it back on, which is the state every S116 number was measured in
    // (verified: 0 of 278 fed items in `ladder-baseline-10`/`-10-b` carry the anchor name). Greedy on
    // both sides — the generation policy is matched and only the rail is subtracted (S112).
    "menu-filter" -> ArmRails.BASELINE.copy(menuFilter = true)
    // S118 — **the FRAMING arm, and the only one on this list aimed at the feed rather than the
    // model.** `seeded` is the control and this is `seeded` plus one changed heading: the near-pins
    // move from "Things you saw and did today:" to "Landmarks you passed today:", keeping their
    // primacy slot and their rendered text. See `PinFraming` for the evidence and
    // `docs/plans/session-118-prereg-pinframing.md` for the pre-registered read.
    //
    // SEEDED on both sides because a sampled replay is only paired if the seed is too (S113 run 5),
    // and matched on generation policy so only the rail is subtracted (S112).
    "seeded-passedpins" -> ArmRails.BASELINE.copy(
        sampled = true, deterministicSeed = true, pinFraming = PinFraming.PASSED,
    )
    // S119 — **the PLACEBO arms, the one control S118's result needs.** Same block, same position,
    // same order, same rendered text; only the heading's words differ. `PLACEBO_TIGHT` matches
    // `PASSED`'s length exactly and varies only the relational clause; `PLACEBO_WIDE` shares nothing
    // with it. Both run paired against `seeded` AND `seeded-passedpins` on one draw — see
    // `PinFraming` for why one placebo cannot carry the read on its own.
    "seeded-placebo-tight" -> ArmRails.BASELINE.copy(
        sampled = true, deterministicSeed = true, pinFraming = PinFraming.PLACEBO_TIGHT,
    )
    "seeded-placebo-wide" -> ArmRails.BASELINE.copy(
        sampled = true, deterministicSeed = true, pinFraming = PinFraming.PLACEBO_WIDE,
    )
    // ── S119 — **the SEEDED tier.** The prompt arms of it (`seeded-ban-plain`, `-no-short-note`,
    // `-no-scoping`, `-minimal`) were registered to make the tier measurable and then never run;
    // S125 removed them to `docs/notes/arm-archive.md`, which holds the line to paste back. The
    // reason they had to be seeded at all still stands and is why no unseeded twin remains: a
    // sampled replay is only paired if the seed is too (S113 run 5).
    //
    // `seeded-rotate` is the one the S119 playtest argues for. **540 of 552 Apple games ran the
    // single cell `WEATHER_V11`**, and the corpus is stamped from that one die — "i felt a sense of"
    // in 11 of 30 games, 27 five-grams shared by three or more. [AnglePolicy.ROTATE] cycles the five
    // cells that are each gated on a typed channel, which is the project's own answer to monotony
    // ([[project-rotate-gated-cells]]) and has been switched off the entire time.
    "seeded-rotate" -> ArmRails.BASELINE.copy(
        sampled = true, deterministicSeed = true, anglePolicy = AnglePolicy.ROTATE,
    )
    // ── S120 — **the PROSE arms, composed on the rotation** ───────────────────────────────────────
    //
    // S119 established that the rotation fixes the PLACE and not the PROSE: `named a pin >5 km`
    // 12/27 → 5/27 at p = 0.0156, but the human read moved broken only 4 → 3, monotony merely shifted
    // from sentiment to structure, and the EATEN/BOUGHT cells introduced a new failure — a 42-word
    // errand, and outright mush at Listvyanka.
    //
    // So the base for a PROSE comparison is `seeded-rotate`, not `seeded`: rotate is the better arm
    // on grounding and the open question is what improves the writing ON TOP of it. Each arm below
    // differs from `seeded-rotate` by its ONE opener rail — match on generation policy, subtract only
    // the rail (S112).
    //
    // Every one is a SUBTRACTION, which is the only design that can establish cause: **only removing
    // a prompt element proves it caused a tic** ([[feedback-removal-establishes-cause]]), and a
    // removal the read does not earn goes back. Watch what else each was holding up
    // ([[project-directives-do-double-duty]]).
    //
    // **S120 reported two of these four**, `seeded-rotate` and the one below; `-ban-plain`,
    // `-no-scoping` and `-minimal` were never run and went to `docs/notes/arm-archive.md` at S125.
    // The one aimed squarely at S119's thinness: the short-note framing is Bonsai's anti-florid rail,
    // written for a model whose failure is won't-stop, and this model's failure is now a 42-word
    // errand. A compensation rail hindering the arm it was ported into is exactly what
    // [[feedback-subtract-dont-port-for-new-model]] describes.
    "seeded-rotate-no-short-note" -> ArmRails.BASELINE.copy(
        sampled = true, deterministicSeed = true,
        anglePolicy = AnglePolicy.ROTATE, openerRail = OpenerRail.V11_NO_SHORT_NOTE,
    )
    // ── S125 — **the bench control, split off from the prose arm above** ─────────────────────────
    //
    // These were one name until the S125 merge, and the merge proved they are two things. The name
    // above is S120's PROSE arm: `seeded-rotate` plus one subtracted rail, a closed comparison whose
    // definition must not move or its reported numbers stop meaning what they said. This one is the
    // LIVE bench control: whatever [ArmRails.DEFAULT] currently is, plus the measurement seed.
    //
    // They were identical while the default happened to equal that composite, and the merge broke the
    // coincidence silently — the default gained two rails and its own control did not. A control
    // maintained in parallel with the thing it controls is a control that will drift; *when two arms
    // exist to be compared, the wiring is part of the experiment* (S111). This one tracks by
    // construction, so it cannot drift again.
    "seeded-default" -> ArmRails.DEFAULT.copy(deterministicSeed = true)
    // ── S148 — **the story arms**, cycle 1 of `docs/plans/session-148-story-arms.md` ─────────────
    //
    // Each is `seeded-default` with ONE rail swapped, derived from the same expression so the control
    // cannot drift from its subjects (S125). The rail carries both prompt halves (`OpenerRail.story`).
    // Built, tested, left OFF, pre-registered ([[feedback-no-change-on-one-finding]]) — §5 of the plan.
    "seeded-default-noslots" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_NO_SLOTS)
    "seeded-default-carried" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_CARRIED)
    // Cycle 2 — the composites (plan §8). They differ from each other only in the bound.
    "seeded-default-arc-three" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_ARC_THREE)
    "seeded-default-arc-few" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_ARC_FEW)
    // Cycle 3 — arc-three minus the scripted endpoint (plan §8).
    "seeded-default-joined" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED)
    // S149 — joined minus the day's end state, the template close's suspected source.
    "seeded-default-joined-past" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST)
    // S151 — joined-past minus "Keep it tight": the G3 read's lists were its short draws.
    "seeded-default-joined-past-loose" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_LOOSE)
    // S152 — the anatomy's removal arms: joined-past minus ONE clause each (`docs/notes/prompt-anatomy.md` §4).
    "seeded-default-joined-past-noroute" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_ROUTE)
    "seeded-default-joined-past-nolist" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_LIST)
    "seeded-default-joined-past-noeat" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_EAT)
    "seeded-default-joined-past-noshorttrue" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_SHORT_TRUE)
    "seeded-default-joined-past-noenough" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_ENOUGH)
    // S152 — the three arms that read inert at n=12, composed for one n≈30 confirm.
    "seeded-default-joined-past-trim" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM)
    // S153 — the confirm's bracket: the ten n=12 inerts composed.
    "seeded-default-joined-past-trim2" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM2)
    // S153 — the anatomy, part 2: trim with one inherited clause gone (`onway` is the carry fix, not a removal).
    "seeded-default-joined-past-trim-noday" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_DAY)
    "seeded-default-joined-past-trim-nofinish" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_FINISH)
    "seeded-default-joined-past-trim-norules" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_RULES_HEAD)
    "seeded-default-joined-past-trim-noground" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_GROUND)
    "seeded-default-joined-past-trim-banplain" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_BAN_PLAIN)
    "seeded-default-joined-past-trim-noscoping" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SCOPING)
    "seeded-default-joined-past-trim-nocountry" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_COUNTRY)
    "seeded-default-joined-past-trim-nofelt" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_WEATHER_FELT)
    "seeded-default-joined-past-trim-nopast" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_PAST)
    "seeded-default-joined-past-trim-nospecifics" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SPECIFICS)
    "seeded-default-joined-past-trim-noname" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_NAME)
    "seeded-default-joined-past-trim-notarget" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_CLOSE_TARGET)
    "seeded-default-joined-past-trim-onway" -> processArm()
    // S154 — the process arm with the word mask on (S152 §2). Display only: same generations, wider cover.
    "seeded-default-joined-past-trim-onway-words" ->
        ArmRails.DEFAULT.copy(
            deterministicSeed = true,
            openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY,
            maskAnswerWords = true,
        )
    // S162 — the no-count opener arm: the process arm with "three stops" gone from both halves. Derived
    // from `processArm()` so it cannot drift from its control (S111 → S125). Built, tested, OFF.
    "seeded-default-joined-past-trim-onway-nocount" ->
        processArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_NO_COUNT)
    // S162 — the play's three fixes, each the process arm with one thing changed, derived so none can drift
    // from the control (S111 → S125). Built, tested, OFF (`docs/plans/session-162-play-fixes.md`).
    "seeded-default-joined-past-trim-onway-onefigure" ->
        processArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE)
    "seeded-default-joined-past-trim-onway-nothenstop" ->
        processArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_NO_THEN_STOP)
    "seeded-default-joined-past-trim-onway-noroute" ->
        processArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_ROUTE)
    // S163 — the planned day: the Apple default's bench twin (`…-onefigure`) with distances, the plan sentence,
    // or both. Derived from `processArm()` so none can drift from the control (S111 → S125). Built, tested, OFF
    // (`docs/plans/session-163-distance-arm.md`).
    "seeded-default-joined-past-trim-onway-onefigure-distance" ->
        processArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE)
    "seeded-default-joined-past-trim-onway-onefigure-plan" ->
        processArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_PLAN)
    "seeded-default-joined-past-trim-onway-onefigure-distanceplan" -> distancePlanArm()
    // S164 — the planned-day trial, step 1: distance + plan with the far pins moved to the clues. Derived from
    // its control so it cannot drift (S111 → S125). Built, tested, OFF (`docs/plans/session-164-reach-arm.md`).
    "seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach" ->
        reachArm()
    // S165 — the planned-day trial, step 2: the reach arm with the how-it-went sentence, and the same without the
    // system's grounding lines. Derived from the reach arm so neither can drift (S111 → S125). Built, tested, OFF.
    "seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-went" ->
        reachArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT)
    "seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-went-speculate" ->
        reachArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT_NO_GROUND)
    // S166 — step 2b: the reach arm with the carry pointed at the fed hooks. Derived from the reach arm so it cannot
    // drift (S111 → S125). Built, tested, OFF (`docs/plans/session-166-hook-arm.md`).
    "seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-hook" ->
        reachArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_HOOK)
    // S170 — §8's feed-order arm: the reach arm with the feed sorted by distance band. Derived from the reach arm
    // so it cannot drift (S111 → S125). Built, tested, OFF (`docs/plans/session-170-feed-order.md`).
    "seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-feedorder" ->
        reachArm().copy(feedOrder = true)
    // S173 — the °C arm: the reach arm with no temperature fed. Derived from the reach arm so it cannot drift
    // (S111 → S125). Built, tested, OFF (`docs/plans/session-173-celsius-arm.md`).
    "seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-nofigure" ->
        reachArm().copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_NO_FIGURE)
    // S175 — the no-figure steer on the Apple default: `APPLE_DEFAULT` with the bench seed (so it pairs with its
    // control, `…-onefigure`) and no temperature fed. Derived from the default itself so it cannot drift from what
    // the app plays (S111 → S125). Since the S175 flip it IS the default, bench-seeded (`docs/plans/session-175-default-nofigure.md`).
    "seeded-default-joined-past-trim-onway-onefigure-nofigure" -> appleBenchControl()
    // S179 — the agentic day probe: the control above with pass 1 planning the day (`agentic-day-probe` §4). Derived
    // from it so pass 2 cannot drift from the control (S111 → S125). Built, tested, OFF; branch `agentic-day`.
    "agentic-day" -> appleBenchControl().copy(agenticDay = true)
    // S182 — the research pass on the agentic arm, derived from it so the two differ by the switch alone (S111 → S125).
    // Built, tested, OFF. Paired with `agentic-day` by replaying that batch's pass 1 (`wend-gen --replay-plans`).
    "agentic-day-research" -> appleBenchControl().copy(agenticDay = true, agenticResearch = true)
    // S186 — the MapKit arm: the control with pass 1 planning from a MapKit list, no tools, and the harness fetching the
    // stops' detail. Derived from the control so pass 2 cannot drift (S111 → S125). Built, tested, OFF.
    "agentic-mapkit" -> appleBenchControl().copy(agenticDay = true, agenticList = true)
    // S187 — the `agentic-open` variants: the control with the sights from main's near-pins at 5 km, food by research bounded
    // by OSM, and one picker each. Both from one value, so they differ by the picker alone (S111 → S125). Built, tested, OFF.
    "agentic-open-planner" -> openArm(OpenPicker.PLANNER)
    "agentic-open-position" -> openArm(OpenPicker.POSITION)
    // S188 — pin variety (`docs/plans/pin-variety.md`): each control above with the row's search centre on, and nothing
    // else, so each pair differs by the switch alone (S111 → S125). Built, tested, OFF.
    "pin-centre" -> appleBenchControl().copy(pinCentre = true)
    "agentic-open-position-pin-centre" -> openArm(OpenPicker.POSITION).copy(pinCentre = true)
    // S176 — the stock-close arms: `APPLE_DEFAULT`, bench-seeded (so they pair with the control above), with only the
    // close changed. Derived from the default so they cannot drift from what the app plays (S111 → S125).
    // Built, tested, OFF (`docs/plans/session-176-stock-close.md`).
    "seeded-default-joined-past-trim-onway-onefigure-nofigure-nolast" ->
        ArmRails.APPLE_DEFAULT.copy(
            deterministicSeed = true,
            openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_NO_LAST,
        )
    "seeded-default-joined-past-trim-onway-onefigure-nofigure-placedetail" ->
        ArmRails.APPLE_DEFAULT.copy(
            deterministicSeed = true,
            openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_PLACE_DETAIL,
        )
    // ── S157 — **the clue screen**: the process arm above, with only the clue system prompt changed.
    // Derived from one value so the control cannot drift from its subjects (S111 → S125). The control
    // is `seeded-default-joined-past-trim-onway` itself; seeded, so the opener is identical across arms.
    "seeded-default-joined-past-trim-onway-clue-noground" -> processArm().copy(clueRail = ClueRail.NO_GROUND)
    "seeded-default-joined-past-trim-onway-clue-ownwords" -> processArm().copy(clueRail = ClueRail.OWN_WORDS)
    "seeded-default-joined-past-trim-onway-clue-placebo" -> processArm().copy(clueRail = ClueRail.PLACEBO)
    // S158 — the own-words confirm's second placebo.
    "seeded-default-joined-past-trim-onway-clue-placebo2" -> processArm().copy(clueRail = ClueRail.PLACEBO_2)
    // S159 — the invention confirm's placebo with nothing to act out.
    "seeded-default-joined-past-trim-onway-clue-placebo3" -> processArm().copy(clueRail = ClueRail.PLACEBO_3)
    "seeded-default-joined-past-nolean" ->
        ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_LEAN)
    // ── S121 — **the SHIPPING CANDIDATE**, and the first arm built for the product rather than the
    // bench (user, S120). Everything the arc measured, composed, on a VARYING seed.
    //
    // **`deterministicSeed` is deliberately OFF and that is the whole point.** It is a MEASUREMENT
    // setting — `stableSeedFor` hashes the anchor's name, so the same place reproduces byte-for-byte,
    // which is what makes a paired A/B legible at n=12. In a shipped game it means a player who draws
    // the same anchor twice gets the same day. The bench keeps it; the product must not
    // ([[feedback-rails-must-be-earned]] — a setting kept past its reason becomes furniture).
    //
    // The three parts, each earned separately:
    //  - `sampled` — escapes the greedy loop (S117: worst repeat 52 → 2, longest 1,504w → 218w) AND
    //    makes every retry rail live for the first time on the shipping path, since a greedy retry is
    //    byte-identical (S111, S120's Kathmandu leak shipped through a gate that had fired).
    //  - `ROTATE` — S119's grounding win, `named a pin >5 km` 12/27 → 5/27 at **p = 0.0156**, the only
    //    statistically significant row the arc has produced.
    //  - `V11_NO_SHORT_NOTE` — S120's only prose win of four subtractions: median 94 → 122.5 words
    //    with `ends_clean` holding 12/12, because the short-note framing is Bonsai's anti-florid rail
    //    on a model whose failure is now a 42-word errand.
    //
    // **Composed, never separately validated.** Each part was measured alone; this is the first time
    // they run together, and an interaction is exactly what a composite can hide. Built, tested, left
    // OFF, pre-registered ([[feedback-no-change-on-one-finding]]).
    "sampled-rotate-no-short-note", "default" -> ArmRails.DEFAULT
    // S121 — **the THIN-CELL fix, and it is a subtraction of a subtraction.** `DEFAULT` drops v11's
    // short-note paragraph whole; that paragraph carried a length CAP and a sufficiency FLOOR, and
    // the rotation's `EATEN`/`DID` cells then produced 18-, 27- and 36-word openers. This arm is
    // `DEFAULT` with the floor restored and the cap still gone — no length instruction of any kind.
    // Built, tested, left OFF, pre-registered ([[feedback-no-change-on-one-finding]]).
    "sampled-rotate-floor" -> ArmRails.DEFAULT.copy(openerRail = OpenerRail.V11_PICTURE_FLOOR)
    // S136b — **Bonsai on its OWN opener rail.** S121 dropped v11's short-note paragraph on APPLE's
    // evidence and S133 ran Bonsai on that default; nobody read Bonsai with the paragraph back. This
    // is `DEFAULT` with ONE rail restored — not `baseline`, which also moves the mask, the angle, the
    // retries and the decoder and would answer five questions at once
    // (`docs/plans/session-136b-bonsai-rerun-kickoff.md`).
    "default-v11" -> ArmRails.DEFAULT.copy(openerRail = OpenerRail.V11)
    // S121 — **the DISPLAY CAP, on top of the floor arm.** `trimToLastSentence` has repaired
    // mid-sentence cut-aways since S62; what nothing bounds is LENGTH, and S99 named the result —
    // *"a clean cut and a day with no ending"*. This bounds the shown opener at a paragraph boundary
    // and changes NO recorded value, so `ends_clean` keeps working as the runaway detector (S113).
    // Built, tested, left OFF, pre-registered ([[feedback-no-change-on-one-finding]]).
    "sampled-rotate-floor-trim" -> ArmRails.DEFAULT.copy(
        openerRail = OpenerRail.V11_PICTURE_FLOOR,
        displayWordCap = DISPLAY_WORD_CAP,
    )
    // ── S122 — **the LEAK-SEVERITY arm.** See `ArmRails.leakSeverityGate`.
    //
    // **SEEDED, and against a SEEDED control, because this arm's primary reading is a CONTROL ROW.**
    // The gate only runs when the picked attempt leaked, and its ON rule accepts everything the OFF
    // rule accepts, so every game that did not leak — and every game whose retry came back clean —
    // must be BYTE-IDENTICAL between the arms. That row is only computable if the two arms draw the
    // same samples, and `DEFAULT` does not: `seedBase` is `Random.nextInt` per run, so an unseeded
    // pair is two independent draws and 0 of 30 games would match for reasons having nothing to do
    // with the gate (S113 run 5, S112/S120: **matched on one axis is not matched**).
    //
    // So the control is `seeded-rotate-no-short-note`, which is `ArmRails.DEFAULT` plus
    // `deterministicSeed`. Both arms then generate the SAME attempts in the same order and the only
    // thing that can differ is WHICH attempt is picked — which is exactly the change.
    //
    // Built, tested, left OFF, pre-registered ([[feedback-no-change-on-one-finding]]) —
    // `docs/test-results/session-122/leak-prereg.md`.
    "seeded-rotate-leakrank" -> ArmRails.BASELINE.copy(
        sampled = true, deterministicSeed = true,
        anglePolicy = AnglePolicy.ROTATE, openerRail = OpenerRail.V11_NO_SHORT_NOTE,
        leakSeverityGate = true,
    )
    // ── S122's mask arms, MERGED INTO [ArmRails.DEFAULT] at S125 (user) ──────────────────────
    //
    // *Cover the answer, do not delete it.* Both names are retired for the reason `path` and `askpip`
    // were: an arm name that resolves to the default says nothing, and `docs/notes/arm-archive.md`
    // holds the line that turns it back off. `seeded-rotate-mask` went with it — it was
    // `seeded-default` plus the rail, and the rail is now in the default, so the two were the same
    // arm under two names.
    //
    // **The clue side ships UNREAD.** A covered clue had never been served when this merged (0 of 48
    // rows), so the first covered clue a player sees is the read — it does not need a batch to
    // produce one any more, only someone looking.
    // ── S124's three arms, and where they went ───────────────────────────────────────────────
    //
    // `path` and `askpip` **MERGED INTO [ArmRails.DEFAULT] at S125** after their first real playtest
    // — see that field for the reads. Their names are retired rather than kept as aliases: an arm
    // name that resolves to the default is a name that says nothing, and `docs/notes/arm-archive.md`
    // holds the line that turns them back off.
    //
    // `seam` is still OFF and still has **zero reads of any kind**. It moves the FED SLICE, so unlike
    // the other two it cannot be read by a place-matched replay: `pass` freezes
    // `itinerary-context.json` upstream of the rung slice and would report it as a flawless null
    // (S122). Use `ladder` or `fresh`, and say out loud that it is unpaired.
    "seam" -> ArmRails.DEFAULT.copy(sectionSeam = true)
    // S125 — **the loop trim.** A DISPLAY transform, so it is the one arm on this list that a batch
    // does not have to generate twice to read: it is deterministic, and its effect is computable
    // offline over every opener already in the corpus. That is why it ships with an offline read
    // rather than a paired batch — spending a run to learn the firing rate of a pure function is
    // strictly worse than computing it on the ~1,100 Apple openers we already hold.
    "looptrim" -> ArmRails.DEFAULT.copy(loopTrim = true)
    else -> null
}
