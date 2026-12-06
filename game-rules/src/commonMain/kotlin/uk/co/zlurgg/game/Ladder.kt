package uk.co.zlurgg.game

import uk.co.zlurgg.harness.GeoBounds
import uk.co.zlurgg.harness.GeoLookup
import uk.co.zlurgg.harness.GeoPoint
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * S94 Phase 3 — THE NARROWING LADDER, structure only.
 *
 * The game stops being one flat "guess the country, then the town" and becomes a chain of rungs the
 * player descends: each wrong guess is answered at **the altitude of the failure**, three guesses per
 * rung, reveal-and-advance when they run out. This file is the pure part — what a chain is, how a
 * guess is routed against it, and how far "warm" reaches at each altitude. No I/O, no state.
 *
 * **The chain is built from the answer's own reverse-geocode, not from a fetch** (user, S93 kickoff).
 * `IsPartOf`-walk rungs are S97 work and do not exist yet; the skeleton needs rungs to route against
 * now, and the reverse-geocode is already resolved once per game ([GameSession.resolveAnswer]) for
 * the win check. It costs nothing, and — the part that matters — it is **the same source the guess is
 * compared against**, so the comparison is Nominatim-to-Nominatim on both sides
 * ([[feedback-verify-the-control-is-held]]). At S97 the `IsPartOf` walk *enriches* these rungs with
 * material rather than being what creates them.
 *
 * **There is no continent rung, and that is a consequence of the source, not a scope cut.** Nominatim
 * at zoom 5 returns country / admin-1 / county and no continent, so a continent rung would need
 * either a hardcoded ISO→continent table (the thing decision #8 deletes) or the `IsPartOf` walk, which
 * genuinely reaches continents (`France` → `Europe`). It joins at S97 with the rest of the upper
 * rungs. Phase 3's "serve at the altitudes we can test" is satisfied by country / admin-1 / town.
 */
enum class RungKind {
    /** Which country. Hunted against the whole world. */
    COUNTRY,

    /** Which admin-1 unit — state, province, région. Only present when the country is big enough. */
    REGION,

    /** Which town. The last rung: how close can you get, then the game ends. */
    TOWN,
    ;

    /**
     * S114 — **what the player is being asked, which is NEVER the rung's name.**
     *
     * [Rung.name] is the ANSWER at this rung — `Hungary` while the country is what you are hunting.
     * The iOS port reached for it to label the status bar and put the answer on screen before the
     * first guess; it is the kind of mistake a front-end makes once per platform unless the safe
     * string is the easy one to reach.
     *
     * So it lives here rather than in either UI: **a second hand-written copy of this mapping is a
     * second chance to pick the wrong field.** The Compose surface has rendered these exact words
     * since the ladder shipped and switches to this constant unchanged.
     */
    val huntingQuestion: String
        get() = when (this) {
            COUNTRY -> "Which country?"
            REGION -> "Which region?"
            TOWN -> "Whereabouts exactly?"
        }
}

/**
 * One rung of the chain, coarse-first.
 *
 * [name] and [matchKey] come from **different sources on purpose**. [name] is what the player is told
 * on a reveal, so it should be the best label we have — Wikidata's country name reads better than
 * Nominatim's and is already in hand. [matchKey] is what a guess is compared against, so it must be
 * Nominatim's own value for this rung, because the guess's side of that comparison is also Nominatim.
 * Mixing the two sources would compare "Czechia" to "Czech Republic" and route a correct guess as a
 * miss. [matchKey] is never displayed.
 *
 * [servesClues] is true for TOWN (S97), COUNTRY (S99) and REGION (S100, when the upper-rung fetch
 * landed) — i.e. every rung. It
 * says a rung is ALLOWED to speak, not that it has anything to say — that is the pool's question, and
 * `GameSession.rungHasMaterial` is what stops an empty rung raising the typing bubble.
 * It was false for every rung but [RungKind.TOWN] from S93 to S98 (skeleton first, town rung only,
 * because *structure problems invalidate content work done underneath them*), and it is a field
 * rather than `kind == TOWN` precisely so the set could grow without the type deciding it.
 */
data class Rung(
    val kind: RungKind,
    val name: String,
    val matchKey: String?,
    val servesClues: Boolean = false,
    /**
     * S95/S96 — how the map frames this unit once the rung is established: a centre to pan to, and a
     * span to zoom to. **Camera only** — [matchKey] remains the only thing a guess is judged against
     * ([outsideEstablishedUnit]).
     *
     * S95 carried a bounding box here and S96 replaced it, because the box is unusable as a frame for
     * exactly the countries the corpus draws most (see [uk.co.zlurgg.harness.GeoPoint]). [spanKm] is
     * nullable on purpose: a centre with no trustworthy span still frames something useful — pan to
     * the unit and leave the zoom alone — and that degrade is the whole reason the two are separate
     * fields rather than one box.
     */
    val centre: GeoPoint? = null,
    /**
     * S96 — this unit's real extent, and **the camera's first choice**, because it is the only thing
     * that contains the *whole* unit. Framing all of it is the point: the player has just been told
     * this country or region, so showing its full extent is the information they already hold
     * (user) — there is nothing to protect, and a frame that clipped it would hide legitimate
     * places to pin. Norfolk Island is Australia; Atacama is Chile; Sonsorol is Palau.
     */
    val bounds: GeoBounds? = null,
    /**
     * How wide this unit is, in km — `sqrt(area)` at the country, the box's real extent at admin-1.
     * **The unit's own size, with no camera margin baked in.**
     *
     * Two consumers, wanting different numbers: the scripted auto-player scales its guess distances
     * to it, and the camera falls back to it (widened by [FRAME_SPAN_MULTIPLE]) when [bounds] is an
     * antimeridian artefact rather than a description.
     */
    val spanKm: Double? = null,
)

/** Three guesses at every rung, then reveal-and-advance. The anti-tap-fest (design, 2026-08-04). */
const val GUESSES_PER_RUNG = 3

/**
 * How big a country has to be before the ladder puts a REGION rung between country and town — the
 * data-driven replacement for the nine hardcoded `GIANT_COUNTRIES` ISO codes (decision #8, §12b).
 *
 * 2.5M km² is chosen to reproduce the set S64 arrived at by hand (ru/ca/us/cn/br/au/in/ar/kz — the
 * smallest of them, Kazakhstan, is 2.72M; the largest excluded, Algeria, is 2.38M), so the swap is a
 * change of *source*, not of behaviour. §12b names the honest caveat itself: a threshold is still a
 * number we choose. What it buys is that it generalises to every country instead of nine and cannot
 * go stale.
 *
 * The reason the rung is gated at all: a region rung is three more guesses. For a country the size of
 * Luxembourg that is the tap-fest coming back in through the ladder.
 */
const val REGION_RUNG_AREA_KM2 = 2_500_000.0

/**
 * Build the chain for one game, coarse → fine.
 *
 * Degrades all the way down: no geocode at all → a single TOWN rung, and the game is a three-guess
 * bullseye hunt with an arrow. That is the same failure mode the pre-ladder game had when Nominatim
 * timed out, so nothing new can break here.
 *
 * @param answerGeo the answer's reverse-geocode — the source of both match keys.
 * @param countryName Wikidata's name for the country (P17 label), for the reveal line. Falls back to
 *   Nominatim's own label when absent.
 * @param countryAreaKm2 Wikidata P2046 on the country, or null when it could not be read. Null means
 *   no region rung: the common case is a normal-sized country, so the safe degrade is the majority
 *   behaviour rather than an extra rung nobody asked for.
 * @param townName the anchor's label — the answer, only ever shown at the reveal.
 */
fun buildChain(
    answerGeo: GeoLookup?,
    countryName: String?,
    countryAreaKm2: Double?,
    townName: String,
    countryCentre: GeoPoint? = null,
    countryBounds: GeoBounds? = null,
): List<Rung> {
    val rungs = mutableListOf<Rung>()
    val cc = answerGeo?.countryCode?.lowercase()
    if (cc != null) {
        rungs += Rung(
            kind = RungKind.COUNTRY,
            name = countryName?.takeIf { it.isNotBlank() } ?: answerGeo.label ?: cc.uppercase(),
            matchKey = cc,
            // S95/S96 — from a SEPARATE lookup at [ReverseGeocoder.COUNTRY_ZOOM]. The answer's own
            // geocode is at zoom 5, so it describes the admin-1, and framing the map on that the
            // moment the player lands the country would hand them the region for free.
            centre = countryCentre?.takeIf { it.isUsable },
            // The country's own box, from the same coarse lookup as the centre — NEVER the answer's
            // zoom-5 box, which describes the admin-1 and would hand the player the region.
            bounds = countryBounds,
            // sqrt(area) is the camera's fallback and the script's scale. Artefact-free, and already
            // the number the bands trust.
            spanKm = countryAreaKm2?.takeIf { it > 0.0 }?.let { sqrt(it) },
            // S99 — **the country rung serves clues now.** The S98 read: 42 of 67 guesses are spent
            // above the town rung and not one earned a clue, so the game's opening minutes were its
            // emptiest stretch. Whether a clue can actually be MADE here is the pool's question, not
            // the chain's — `buildCountryCluePool` returns empty for the ~32% of countries whose
            // language is unique to them, and that rung then degrades to arrow-only as before.
            servesClues = true,
        )
        val region = answerGeo.region?.takeIf { it.isNotBlank() }
        if (region != null && countryAreaKm2 != null && countryAreaKm2 >= REGION_RUNG_AREA_KM2) {
            rungs += Rung(
                kind = RungKind.REGION,
                name = region,
                matchKey = region.lowercase(),
                // The zoom-5 lookup IS the admin-1's, so all three are already in hand — the region
                // rung is framed exactly like the country rung (user), on its own full extent.
                centre = answerGeo.centre?.takeIf { it.isUsable },
                bounds = answerGeo.bounds,
                // No region area until the upper-rung fetch lands, so the span comes from the box.
                spanKm = boundsSpanKm(answerGeo.bounds),
                // S100 — **the region rung serves clues now.** It exists in 36 of 80 recorded games
                // (45%), so it is not a corner case, and S76's Test 1 called it THE HINGE and
                // answered yes on it — 4 stripped parent-region articles, real clues, zero leaks.
                // Whether a clue can actually be MADE here is the material's question, not the
                // chain's: `UpperRungFetcher` returns null for an article that is missing, is a
                // disambiguation page, or sits under the character floor (5 of 27 admin-1 rungs in
                // the corpus), and the rung then degrades to arrow-only exactly as before.
                servesClues = true,
            )
        }
    }
    // The town rung always exists — it is the answer, and the game has to end somewhere.
    rungs += Rung(kind = RungKind.TOWN, name = townName, matchKey = null, servesClues = true)
    return rungs
}

/**
 * The **failure altitude**: the index of the coarsest rung this guess got wrong.
 *
 * Walks the chain from the top and stops at the first rung whose match key the guess misses. A guess
 * that clears every routable rung lands on the town rung, which is matched by geometry (the bullseye)
 * rather than by a string — reaching it *is* the win.
 *
 * A null geocode fails at the first rung, which is the honest reading: we cannot tell that the guess
 * was in the right country, so it does not get credit for it.
 *
 * **S95 — this is the DESCRIPTION's variable, and the player's rung index is the COUNTER's.** They are
 * not the same number and the difference is the whole of the S94 wrong-country bug. The index is
 * monotonic, because a player who earned the country must not lose it by then pinning Poland; the
 * altitude is not, because that pin genuinely is a wrong-country guess and has to be told so. So
 * `chain[altitude]` decides the verdict's wording and the band's span ([rungSpanKm]) while
 * `GameState.rungIndex` decides where the player stands and which guess counter is spent. S94 used the
 * index for both, and **10 of 25 below-country verdicts on its clean batch described a pin in another
 * country as a near miss** — measured, at that, against the answer country's span.
 */
fun failureAltitude(chain: List<Rung>, guess: GeoLookup?): Int {
    chain.forEachIndexed { i, rung ->
        val guessKey = when (rung.kind) {
            RungKind.COUNTRY -> guess?.countryCode?.lowercase()
            RungKind.REGION -> guess?.region?.lowercase()
            RungKind.TOWN -> return i
        }
        if (guessKey == null || guessKey != rung.matchKey) return i
    }
    return chain.lastIndex.coerceAtLeast(0)
}

/**
 * S94 — **the warmth band's scale is the rung you are on** (decision #7, §12a), which is what
 * supersedes the carried-forward "split the FROZEN band" item: re-scoping bands to within-rung removes
 * the 5,000–20,000 km range entirely, so nothing has to live there.
 *
 * At the COUNTRY rung the search space genuinely is the world, so the tuned global table stands
 * unchanged — those thresholds were set for exactly that job (`DistanceBand`'s own comment: "tuned for
 * the which-country / which-region scale"). Below it the space is the country, and a guess 900 km away
 * inside the USA should not read the same as a guess 900 km away when you have no idea which continent
 * you are on.
 *
 * The span is `sqrt(area)` — the side of the equal-area square, a characteristic width rather than a
 * bounding box we would have to fetch. USA → 3,135 km, France → 742 km, Luxembourg → 51 km.
 *
 * Returns null for "use the global table": the country rung, and any rung at all when the area could
 * not be read.
 */
/**
 * S95 Build 1 — **the rung whose unit this guess is demonstrably outside**, or null to let it through.
 *
 * The map constraint: once a unit is established — earned or conceded — a pin outside it is refused
 * rather than scored, so the bad state is *impossible* rather than merely described correctly. It is
 * also the best available answer to *does the ladder read as progress*: the board visibly shrinking IS
 * the progress, in a way no line of text is.
 *
 * **Established** means every rung above [rungIndex], because the player reached [rungIndex] only by
 * clearing them. It costs the player nothing to be refused (no guess spent, no distance, no band, no
 * arrow) and it is not exploitable: they already know the unit, so probing its edge returns nothing
 * they were not told.
 *
 * **It refuses only on POSITIVE evidence, which is what separates it from [failureAltitude].** That
 * function denies *credit* when the geocode is silent, and is right to — an unverifiable guess has not
 * earned a rung. This one takes a guess *away*, so silence has to mean "allow": 42% of the S95 batch's
 * pins resolved to no country at all (ocean), and a constraint that refused those would make open water
 * unpinnable while telling the player nothing about why. Same asymmetry as the verdict routing: denying
 * credit and denying the attempt are different acts and need different burdens of proof.
 */
fun outsideEstablishedUnit(chain: List<Rung>, rungIndex: Int, guess: GeoLookup?): Rung? =
    firstKnownOutside(chain, guess)?.takeIf { it < rungIndex }?.let { chain[it] }

/**
 * S95 — the coarsest rung this guess is **known** to be outside, or null if we cannot show it is
 * outside any of them.
 *
 * The evidence rule, in one place, because two different decisions rest on it and they were drifting
 * apart: whether to REFUSE a pin ([outsideEstablishedUnit]) and how to DESCRIBE one
 * ([describedAltitude]). Both may only act on a positive mismatch — a rung whose key the geocode
 * actually contradicts. A rung the geocode is silent about (ocean, a country with no admin-1 returned,
 * a timeout) yields nothing and is skipped.
 *
 * Contrast [failureAltitude], which stops at the first rung it cannot *confirm*. That is the right rule
 * for the guess COUNTER — an unverifiable guess has not earned a rung — and the wrong rule for both
 * decisions here, which take something away from the player rather than withhold a reward.
 */
fun firstKnownOutside(chain: List<Rung>, guess: GeoLookup?): Int? {
    if (guess == null) return null
    chain.forEachIndexed { i, rung ->
        val key = rung.matchKey ?: return@forEachIndexed
        val guessKey = when (rung.kind) {
            RungKind.COUNTRY -> guess.countryCode?.lowercase()
            RungKind.REGION -> guess.region?.lowercase()
            RungKind.TOWN -> null
        } ?: return@forEachIndexed   // silence is not evidence
        if (guessKey != key) return i
    }
    return null
}

/**
 * S95 — **the rung whose wording and band scale this guess should be described against.**
 *
 * Three cases, and the middle one is the S94 bug:
 *  - an **earned advance** — the guess matched its way down, so [altitude] is evidence-backed and the
 *    guess is described against the rung it just reached;
 *  - a guess **known to be outside a coarser rung** — described there, at that rung's scale, however
 *    deep the player has got. A pin in Poland is a wrong-country pin whether or not the player has
 *    earned Hungary;
 *  - **anything else, including every unverifiable guess** — described at the player's own rung, which
 *    is the only thing we actually know. 42% of the S95 batch's pins resolved to no country at all, and
 *    telling those players "the guess is the wrong country" would be inventing evidence.
 */
fun describedAltitude(
    chain: List<Rung>,
    guess: GeoLookup?,
    fromRung: Int,
    altitude: Int,
    advanced: Boolean,
): Int = when {
    advanced -> altitude
    else -> firstKnownOutside(chain, guess)?.coerceAtMost(fromRung) ?: fromRung
}

/**
 * S96 — what the map should frame: a centre to pan to, and optionally a span to zoom to.
 *
 * [spanKm] null is a real state, not a missing value — "centre on the unit, leave the zoom where the
 * player put it". It is what the REGION rung falls back to when Nominatim omitted its box, and what
 * any rung falls back to when the country's area could not be read.
 */
data class MapFrame(
    val lat: Double,
    val lng: Double,
    /**
     * The box to fit, or null for "pan to the centre and leave the zoom alone".
     *
     * The unit's real extent — the normal case, and what makes the *whole* unit visible — with any
     * edge that reaches further than [MAX_FRAME_EDGE_KM] from the centre pulled back in. When there is
     * no box at all, a square of [FRAME_SPAN_MULTIPLE] × `sqrt(area)` around the centre instead.
     */
    val box: GeoBounds?,
    /**
     * True when [box] is the unit's extent untouched, so the player sees all of it. False means either
     * an edge was clamped off — the bulk of the unit plus whichever territories fall inside the clamp
     * — or that there was no box and this is the fallback square. Recorded, so a batch can say which
     * games got the frame the feature promises.
     */
    val wholeUnit: Boolean,
)

/**
 * S96 — a bounding box's characteristic width in km, or null if the box is missing, degenerate, or
 * too big to be describing one coherent unit.
 *
 * The absurdity guard is not decoration. An admin-1 box is normally honest, which is why the REGION
 * rung is allowed to use one at all — but Alaska's wraps the antimeridian for the Aleutians and
 * Hawaii's spans an ocean, so the same failure that makes country boxes useless exists at admin-1,
 * just rarely. Rejecting the box here degrades that rung to centre-only rather than framing a
 * hemisphere.
 */
fun boundsSpanKm(bounds: GeoBounds?): Double? {
    val b = bounds?.takeIf { it.isUsable } ?: return null
    val ns = (b.north - b.south) * KM_PER_DEGREE
    val midLat = toRadians((b.north + b.south) / 2.0)
    val ew = abs(b.east - b.west) * KM_PER_DEGREE * cos(midLat)
    val span = max(ns, ew)
    return span.takeIf { it > 0.0 && it <= MAX_FRAMEABLE_SPAN_KM }
}

/** Degrees of latitude to km. Longitude is scaled by cos(latitude) at the point of use. */
private const val KM_PER_DEGREE = 111.0

/**
 * S96 — beyond this a "unit" is not one place any more, it is a country plus its territories, and
 * framing it shows an ocean. Sized off the measured corpus: every compact unit came in far below it
 * (Hungary 602 km, Estonia 477, Palau 782, Slovenia 296) while the artefact cases blew straight
 * through (Australia 10,373 km E–W, the USA 35,146, France 38,925).
 */
private const val MAX_FRAMEABLE_SPAN_KM = 6_000.0

/**
 * S96 — how much wider than `sqrt(area)` a country is framed.
 *
 * `sqrt(area)` is the side of the equal-area square, so framing exactly that cuts the edges off any
 * country that is not square: Hungary is 528 km wide against a 305 km sqrt-span. 1.8 fits the
 * measured cases (Hungary → 549 km, the contiguous USA → 5,643, metropolitan France → 1,337,
 * Luxembourg → 92) and errs toward showing slightly too much, which costs nothing on a camera the
 * player can pan.
 */
const val FRAME_SPAN_MULTIPLE = 1.8

/**
 * S96 — the unit the player is currently constrained to: the rung immediately above where they
 * stand, or null while the board is still the whole world.
 *
 * Separate from [establishedFrame] because they want different things from the same rung. The camera
 * needs a *centre* and skips a rung that has none; the scripted auto-player needs the unit's *size*
 * and does not care whether Nominatim gave us a centroid to point at.
 */
fun establishedRung(chain: List<Rung>, rungIndex: Int): Rung? =
    chain.getOrNull((rungIndex - 1).coerceAtMost(chain.lastIndex))

/**
 * S96 — the box a [MapFrame] with a span means: [spanKm] wide, centred on the point.
 *
 * Lives here rather than in the composable so it can be tested without a map or a Compose runtime —
 * the S94/S95 rule is that a regression test which passes on the buggy code is decoration, and the
 * failure this guards is silent (a box that is inverted, degenerate or wrapped renders as "the camera
 * did nothing", which is exactly the symptom S96 opened with).
 *
 * Latitude is clamped to the web-mercator limit, and longitude to a whole-world box rather than being
 * allowed to wrap past the antimeridian — the wrap is the artefact this whole change exists to avoid,
 * and a frame that spans the globe is honest about a country we cannot usefully narrow to.
 */
fun frameBox(lat: Double, lng: Double, spanKm: Double): GeoBounds {
    val halfLatDeg = (spanKm / 2.0) / KM_PER_DEGREE
    // cos(latitude) shrinks a degree of longitude toward the poles, so a square in km is a wider box
    // in degrees the further from the equator it sits. Floored so the division cannot blow up.
    val cosLat = cos(toRadians(lat)).coerceAtLeast(MIN_COS_LAT)
    val halfLngDeg = (spanKm / 2.0) / (KM_PER_DEGREE * cosLat)
    return GeoBounds(
        south = (lat - halfLatDeg).coerceAtLeast(-MERCATOR_LAT_LIMIT),
        north = (lat + halfLatDeg).coerceAtMost(MERCATOR_LAT_LIMIT),
        west = (lng - halfLngDeg).coerceAtLeast(-180.0),
        east = (lng + halfLngDeg).coerceAtMost(180.0),
    )
}

/** Web mercator cannot render the poles; MapLibre's own limit. */
private const val MERCATOR_LAT_LIMIT = 85.0

/** ~89.4° — beyond this a degree of longitude is small enough to overflow the box to the whole world. */
private const val MIN_COS_LAT = 0.01

/**
 * S96 — the frame for the FINEST unit the player has established, or null while they are still
 * hunting the country and the board is the whole world.
 *
 * Walks up from the finest established rung rather than taking `chain[rungIndex - 1]` directly,
 * because a rung's centre can be missing (Nominatim omitted it, or the country lookup failed) and the
 * next one out is still a better frame than the globe.
 *
 * A rung with no centre is skipped even when it has a span — there is nowhere to put the zoom.
 */
fun establishedFrame(chain: List<Rung>, rungIndex: Int): MapFrame? {
    for (i in (rungIndex - 1).coerceAtMost(chain.lastIndex) downTo 0) {
        val rung = chain[i]
        rungFrame(chain[i])?.let { return it }
    }
    return null
}

/**
 * S96 — how the camera would frame ONE rung, or null if it has no centre to point at.
 *
 * Split out from [establishedFrame] so the recorder can write a frame per rung, which is what makes
 * "did the board actually narrow?" a question a batch answers instead of one a human has to watch
 * the screen for.
 */
fun rungFrame(rung: Rung): MapFrame? {
    val centre = rung.centre?.takeIf { it.isUsable } ?: return null
    val real = rung.bounds?.takeIf { it.isUsable }
    val framed = real?.clampedAround(centre)?.takeIf { it.isUsable }
    return MapFrame(
        lat = centre.lat,
        lng = centre.lng,
        box = framed ?: fallbackBox(rung, centre),
        wholeUnit = framed != null && framed == real,
    )
}

/**
 * S96 — the box that shows the WHOLE of [rung], or null to pan without zooming.
 *
 * **The unit's own bounding box first.** The camera's job is to re-frame the board to the level of
 * the guess the player just got right (user), so it has to *contain* the unit — a frame sized to
 * `sqrt(area)` shows the bulk of a country and clips the rest, which cuts off legitimate places to
 * pin: Atacama sits outside a sqrt-sized Chile, Hokkaido outside a sqrt-sized Japan, and every one of
 * Palau's islands outside a sqrt-sized Palau, whose 21.6 km square lands in open sea.
 *
 * **This is now only reached when there is no box at all** — Nominatim omitted it, or what came back
 * was degenerate. S96 also routed antimeridian wraps here; S96b does not, because [clampedAround]
 * handles an over-reaching box without discarding its shape, and the square is exactly the wrong
 * substitute for the long thin countries the wrap cases tend to be.
 */
private fun fallbackBox(rung: Rung, centre: GeoPoint): GeoBounds? {
    val span = rung.spanKm?.takeIf { it > 0.0 } ?: return null
    return frameBox(centre.lat, centre.lng, span * FRAME_SPAN_MULTIPLE)
}

/**
 * S96b — the unit's box with every edge pulled in to at most [MAX_FRAME_EDGE_KM] from its centre.
 *
 * **Why a clamp and not a rejection.** S96 tested for an antimeridian *wrap* — a box ≥300° wide — and
 * swapped the whole box for a square when it found one. That test was both too narrow and too blunt.
 * Too narrow, because a country does not have to wrap to have a useless box: Norway's is 44° wide and
 * perfectly honest in longitude while reaching **12,855 km south** to Bouvet Island, and the
 * Netherlands' 77° box reaches 5,159 km to Bonaire. Neither was visible to a width test, and Norway
 * framed pole-to-pole on a real game — the symptom that opened S96b. Too blunt, because throwing the
 * box away loses the *shape*, and shape is the thing a square gets wrong: Chile clamped keeps its
 * whole 4,300 km ribbon and loses only Easter Island, where a square around its centroid stops 1,700
 * km short of Atacama.
 *
 * **Why one absolute distance rather than a multiple of `sqrt(area)`.** Because no multiple exists.
 * To contain itself Germany needs ~0.8 × `sqrt(area)` and Palau ~14 × — Palau is 466 km² of land
 * scattered over a 590 km archipelago, so anything derived from its area lands in open sea. In
 * absolute km the two do not compete at all: Palau's worst edge is 336 km, far under any clamp.
 */
private fun GeoBounds.clampedAround(centre: GeoPoint): GeoBounds {
    val limit = frameBox(centre.lat, centre.lng, MAX_FRAME_EDGE_KM * 2.0)
    return GeoBounds(
        south = max(south, limit.south),
        north = min(north, limit.north),
        west = max(west, limit.west),
        east = min(east, limit.east),
    )
}

/**
 * How far a box edge may sit from its unit's centre before it is a territory rather than the unit.
 *
 * **Measured, S96b** — 26 countries reverse-geocoded at the same coarse zoom the camera's own lookup
 * uses, each edge's distance from the returned centroid. The corpus separates cleanly, if narrowly:
 *
 * | | worst edge | what is out there |
 * |---|---|---|
 * | New Zealand | 29,254 km | the Chathams, east of the dateline |
 * | United States | 23,922 | the Aleutians |
 * | France | 13,748 | French Polynesia |
 * | Russia | 13,182 | Chukotka |
 * | Norway | 12,855 | Bouvet Island, 54°S |
 * | Australia | 6,300 | Heard Island |
 * | Netherlands | 5,159 | Bonaire |
 * | Chile | 3,620 | Easter Island |
 * | **China** | **3,239** | **nothing — China is that wide** |
 * | Canada | 2,989 | — |
 * | Brazil | 2,683 | — |
 *
 * Every artefact is ≥3,620 km and every honest extent ≤3,239, so this sits mid-gap. It clips the worst
 * edge of 8 countries out of 8 and no honest edge anywhere.
 *
 * **That is per COUNTRY, not per EDGE, and the difference showed up on the first batch.** Australia
 * has three artefact edges: Heard Island west at 6,300 km is clamped, but Macquarie south at 3,391 and
 * Norfolk east at 3,373 sit 9 km and 27 km *under* the threshold and survive. Lowering the number does
 * not help — the clamp pulls an edge back *to* it, so 3,391 → 3,300 moves the frame 91 km. Cutting
 * Macquarie needs ~2,100 km, mainland Australia's own southern reach, which would take 1,100 km off
 * China. Australia is where Norway is: bounded, not fitted.
 *
 * **What it knowingly does not fix**, because the corpus says no threshold can. The Azores (2,001 km),
 * the Prince Edward Islands (2,038) and the Galápagos (1,425) all sit *below* China's honest 3,239,
 * so removing them would clip China. Those frames stay loose — an ocean around Portugal, not a globe.
 * And **Norway stays loose whatever this number is**: Svalbard is genuinely Norway and genuinely
 * playable at 2,206 km north, so any clamp that keeps it leaves as much empty sea to the south, and
 * the frame lands ~5,700 km tall against a 1,460 km mainland. Accepted (user, S96b): the frame is a
 * hint and the country is named in the chat beside it, so the worst a loose one costs is a wasted
 * guess and a clue round to re-point the player.
 */
private const val MAX_FRAME_EDGE_KM = 3_400.0

fun rungSpanKm(rung: Rung?, countryAreaKm2: Double?): Double? = when {
    rung == null -> null
    rung.kind == RungKind.COUNTRY -> null
    countryAreaKm2 == null || countryAreaKm2 <= 0.0 -> null
    // S94 caveat, worth naming: at the TOWN rung under a giant the enclosing unit is really the
    // REGION, not the country, and we do not have the region's area — the upper-rung Wikidata fetch is
    // S97. So a town hunt inside Texas is scaled to the whole USA and reads colder than it should.
    // Degrades in the safe direction (too coarse, never falsely hot) and is fixed by the fetch that
    // was already planned.
    else -> sqrt(countryAreaKm2)
}
