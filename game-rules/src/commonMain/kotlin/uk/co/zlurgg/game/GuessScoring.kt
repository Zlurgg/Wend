package uk.co.zlurgg.game

import kotlinx.serialization.Serializable
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// (bearing helper below the distance functions)

/**
 * Session 59 — the deterministic guess mechanic: a map-pin guess is scored by the great-circle
 * distance to the hidden answer coord ([OpenerInfo.jitteredCoord], the anchor's real {{geo}} point).
 *
 * The model NEVER referees the guess — geometry does ([[e2b-voice-not-referee]]: E2B confabulates
 * geography and confirms any guess). This is pure Kotlin: [haversineKm] measures, [DistanceBand]
 * grades, and the verdict text is a flat lookup. The E2B voice can *dress* the verdict later, but the
 * closeness call is code.
 */

/** A lat/long point — a dropped guess pin or the hidden answer coord. */
data class LatLng(val lat: Double, val lng: Double)

private const val EARTH_RADIUS_KM = 6371.0

/** Great-circle distance in km between two lat/long points (Haversine). */
fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val dLat = toRadians(lat2 - lat1)
    val dLng = toRadians(lng2 - lng1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(toRadians(lat1)) * cos(toRadians(lat2)) *
        sin(dLng / 2) * sin(dLng / 2)
    return EARTH_RADIUS_KM * 2 * atan2(sqrt(a), sqrt(1 - a))
}

/**
 * The distance ladder for a worldwide guessing game — a "warmer/colder" overlay, not a binary hit.
 * Thresholds are the UPPER bound (inclusive) in km; the first band whose bound the distance clears
 * wins. Tunable in playtest — these are first-pass defaults for a global anchor pool.
 */
// S62b/S63 — the band still comes from geometry ([[e2b-voice-not-referee]]); Pip VOICES the verdict live
// (a per-guess model call, see GameSession.voiceMiss), so these strings are the timeout/failure FALLBACK
// only. S63: the live thread NO LONGER shows exact km (it let players triangulate the country off the
// number instead of reading the clues) — the band's warmth is the whole pre-country signal, so the
// thresholds are tuned for the "which country / which region" scale and the strings speak in scale terms
// (continent / corner of the world / region), never a distance or a direction.
// S94 — [maxKm] is now the GLOBAL table only: the bounds used while the player is still hunting the
// country. Below that rung the bounds are re-derived from the rung's own span ([withinRungFraction]).
enum class DistanceBand(val maxKm: Double, val emote: String, val verdict: String) {
    BULLSEYE(25.0, "🎯", "That's exactly where I went — you found me!"),
    HOT(150.0, "🔥", "So warm! You're almost right on me."),
    WARM(600.0, "☀️", "Getting warm — you've the right corner of the world."),
    LUKEWARM(2_000.0, "🌤️", "The right region, roughly — but keep looking."),
    COLD(5_000.0, "🥶", "The right part of the world, but a fair way off."),
    FROZEN(Double.POSITIVE_INFINITY, "🧊", "Brr — the wrong side of the world entirely.");

    /**
     * S94 — this band's upper bound as a fraction of the current rung's span, for the within-rung
     * scale (decision #7 / §12a). [BULLSEYE] has none: its radius is derived separately, from the
     * country rather than from the routed rung ([bullseyeRadiusKm]). Everything above it is a fact
     * about how much of the space you have left.
     */
    val withinRungFraction: Double?
        get() = when (this) {
            BULLSEYE -> null
            HOT -> 0.05
            WARM -> 0.15
            LUKEWARM -> 0.35
            COLD -> 0.70
            FROZEN -> Double.POSITIVE_INFINITY
        }

    /**
     * S94 — the same line, phrased for a search space that is a country rather than the planet.
     *
     * [verdict] is the failure path for a generation that threw or leaked, and it was written when
     * every miss was a wrong-country miss. Now that a miss can happen *inside* the right country,
     * "the wrong side of the world entirely" is nonsense for a pin 600 km away in France — the
     * fallback would be actively misleading at exactly the altitude where the player is closest.
     */
    val withinRungVerdict: String
        get() = when (this) {
            BULLSEYE -> "That's exactly where I went — you found me!"
            HOT -> "So warm! You're almost right on me."
            WARM -> "Getting warm — that's about the right sort of distance."
            LUKEWARM -> "The right general direction, but still a fair way off."
            COLD -> "A long way from me, though you're in the right area."
            FROZEN -> "About as far from me as you could get and still be close by."
        }

    companion object {
        /**
         * The band for [km], measured inside a search space [spanKm] wide, with the win decided at
         * [bullseyeKm].
         *
         * `spanKm == null` means "the whole world" — the country rung, and every rung when the
         * country's area could not be read — and uses the tuned global table unchanged.
         *
         * [BULLSEYE] is tested first and excluded from both ladders below, because its radius no
         * longer coincides with its `maxKm` (S96). Leaving it in the global scan would let a pin
         * between [bullseyeKm] and 25 km win a country where the rule says it should not.
         */
        fun forDistance(
            km: Double,
            spanKm: Double? = null,
            bullseyeKm: Double = BULLSEYE.maxKm,
        ): DistanceBand {
            if (km <= bullseyeKm) return BULLSEYE
            if (spanKm == null || spanKm <= 0.0) {
                return entries.first { it != BULLSEYE && km <= it.maxKm }
            }
            return entries.first { b ->
                val f = b.withinRungFraction ?: return@first false
                km <= f * spanKm
            }
        }
    }
}

/**
 * S96 — the smallest country the 25 km bullseye leaves any room in. Below `HOT.withinRungFraction⁻¹`
 * × 25 km ≈ 28,000 km² the bullseye is wider than the HOT band and starts eating the ladder from the
 * bottom; below ~5,100 km² it eats LUKEWARM too.
 */
private const val BULLSEYE_FLOOR_KM = 5.0

/**
 * S96 — **the bullseye radius, scaled by the country the answer sits in.** This is S68's owed
 * "scale the bullseye by country size", and the S95 batch quantified why it was owed.
 *
 * At a flat 25 km the bullseye is wider than the bands beneath it in any country under ~28,000 km²,
 * so those bands can never fire and the ladder collapses from six outcomes to a coin flip.
 * **Palau is the reductio and it was played for real:** 465 km², a town-rung span of 21.6 km — the
 * *search space* is smaller than the bullseye — so two guesses 279 km and 282 km out both read
 * FROZEN and a 6 km pin read BULLSEYE, with nothing in between.
 *
 * The rule is one line: never wider than the HOT band, never under [BULLSEYE_FLOOR_KM], never over
 * the tuned 25 km. Countries over ~28,000 km² are unaffected — the USA and France still win at 25 km.
 *
 * **Two things fix its input, and both matter.**
 *
 * It is derived from the **country's area**, not from the rung the guess was routed to. The
 * band-defining span moves per guess (`rungSpanKm` returns null at the country rung and
 * `sqrt(area)` below it), and S95's scoring path deliberately reads the band twice — provisionally
 * at the player's rung, then again at the described altitude once the reverse-geocode lands. The
 * whole of that is safe *only* because the win is decided by something both readings agree on. A
 * bullseye derived from the routed span would not be: a 20 km pin in Luxembourg would be a win
 * against the country rung's global table and a miss against the town rung's 51 km span, and which
 * one the player got would depend on a race.
 *
 * And the floor is a floor on **precision demanded of the player**, not on measurement error. The
 * kickoff carried it as "tied to the answer-coord jitter, so it cannot shrink freely" — that premise
 * is stale: `AnchorPicker` sets `jitterRadiusKm = 0.0` and the live fetcher reports the article's raw
 * `{{geo}}` point, so there is no jitter to clear. What 5 km buys is that the player is asked for the
 * right *town* and never for a street. The named cost: the real Palau game's winning 6 km pin becomes
 * a near miss, because 6 km from Koror is Airai — genuinely the next town over.
 */
fun bullseyeRadiusKm(countryAreaKm2: Double?): Double {
    if (countryAreaKm2 == null || countryAreaKm2 <= 0.0) return DistanceBand.BULLSEYE.maxKm
    val hotFraction = DistanceBand.HOT.withinRungFraction ?: return DistanceBand.BULLSEYE.maxKm
    val scaled = hotFraction * sqrt(countryAreaKm2)
    return scaled.coerceIn(BULLSEYE_FLOOR_KM, DistanceBand.BULLSEYE.maxKm)
}

/**
 * S116 — **a place the player was actually TOLD about, and where it is.**
 *
 * Not every fed item: only the ones a served text NAMED. The player can only triangulate on what
 * they were shown, so what they were shown is what the win region is built from.
 */
@Serializable
data class Landmark(val name: String, val lat: Double, val lng: Double)

/**
 * S116 — **the disc drawn around each named place.**
 *
 * The rule this exists for: *cap the precision demanded at the precision supplied.* The bullseye
 * ([bullseyeRadiusKm]) is derived from the COUNTRY's area — a fact about how big the search space
 * is, i.e. about the QUESTION. It says nothing about how precisely we pointed, and in a minority of
 * games those two disagree badly enough to make a correct reading of the clues lose.
 *
 * **The game that forced it** (S116 playtest, `game-20260905-093148-mangshi.json`): the opener sent
 * Pip to three places 59.0, 30.9 and 30.7 km from the answer coordinate, and the bullseye was 25 km.
 * The player found one of them and pinned it — **1.3 km from a named item, 30.0 km from the answer**
 * — and was told no, twice, and gave up. A player who decoded that opener perfectly could not win.
 *
 * **The corpus says this is a minority case and the fix is cheap.** Over 210 recorded ladder games
 * (2,678 fed items, 1,244 pins) the median fed item is **1.6 km** from the answer; in **80%** of
 * games every named item already sits inside the bullseye and a further **9%** name nothing
 * placeable, so the rule is inert by construction in both. It bites in the **4%** where the NEAREST
 * named item is outside the bullseye — a set with a signature:
 * Altai Tavan Bogd National Park (60.8 km), Sturt National Park (41.0), San Pedro de Atacama (32.4),
 * Grand Canyon (28.2), Danakil Depression (24.5). Large natural features whose article `{{geo}}`
 * point is a centroid and whose listings scatter across the whole unit — S106's *aiming at a
 * centroid is not a proof of staying inside a non-convex unit*, arriving as a win condition.
 *
 * **25 km is a choice, not a measurement, and the corpus cannot make it.** Capped, every radius
 * from 10 to 40 km returns the identical 2 flipped pins, because the scripted auto-player never
 * pins a named place and so a wider disc has nothing to catch. What the corpus does give is the
 * ceiling on cost: at 25 km uncapped, **33 pins of 1,244 and 12 games of 210** — and those are
 * scripted pins landing near a named place by geometric accident, not players reading a clue.
 *
 * The number itself is the symmetry: 25 km is what [bullseyeRadiusKm] already allows around the
 * ANSWER in any country over ~28,000 km², so a place Pip named is treated exactly as generously as
 * the answer is. Move it on a playtest.
 *
 * **What the corpus CANNOT say** — and the reason this is a named constant rather than a tuned one:
 * all 210 games are the scripted auto-player, which places pins by geometry around the answer and
 * never by identifying somewhere Pip described. So those figures are a sound COST and a floor on the
 * benefit, never an estimate of it: the one human pin in the whole corpus is the Mangshi 1.3 km, and
 * it is the only pin ever placed the way this rule scores. **Move it on a playtest, not on this.**
 */
const val LANDMARK_RADIUS_KM = 25.0

/**
 * S123 — the disc's radius for a game in a country of [countryAreaKm2].
 *
 * The same number as the answer's own bullseye, which is what [LANDMARK_RADIUS_KM] was chosen to
 * equal in the first place — see the reversal note in [scoreGuess]. Kept as a named function rather
 * than an inline call so the two radii are visibly one decision.
 */
fun landmarkRadiusKmFor(countryAreaKm2: Double?): Double = bullseyeRadiusKm(countryAreaKm2)

/**
 * S116 — **the gate, and it is not theoretical.**
 *
 * This rule turns a fed coordinate into WIN AREA, so a wrong coordinate stops being a bad map pin
 * and becomes a win in the wrong place. The corpus has them: `Salty Endeavors Scuba Center` in
 * `game-20260901-114730-cozumel.json` carries `lng: 86.94948` where Wikivoyage means `-86.94948`, a
 * dropped minus that puts a Mexican dive shop in the Bay of Bengal **15,418 km** away. Ungated, a
 * pin off the coast of Odisha would win a game whose answer is Cozumel. `Yarrangobilly Caves thermal
 * pool` is the same defect in the latitude — 7,943 km out, 3 km once the sign is flipped.
 *
 * Corpus-wide that is **4 items of 2,678 (0.15%)**, 3 of them sign flips. The bound is set from the
 * same data: excluding those four, the farthest fed item any game has ever carried is **162.7 km**
 * (p99 = 51.1), so 200 km discards every broken coordinate and no legitimate one.
 *
 * It is deliberately NOT a repair. Flipping a sign because it lands nearer the answer would be
 * inventing data to fit the expectation; the item is dropped from the win region and left alone.
 */
const val LANDMARK_MAX_KM = 200.0

/**
 * S116 — the named places **near enough to the answer to be believable**, and the ones discarded.
 *
 * Exposed beside [scoreGuess] rather than only inside it because *a fix nobody can compute is not a
 * fix* (S98/S101): the discards are the live count of the coordinate defect above, and a rule whose
 * firing cannot be read from a record is a rule the next batch cannot check. [scoreGuess] applies
 * the same gate itself — a gate a caller has to remember is a gate a port drops (S115).
 */
fun landmarksInPlay(
    answerLat: Double,
    answerLng: Double,
    landmarks: List<Landmark>,
    maxKm: Double = LANDMARK_MAX_KM,
): Pair<List<Landmark>, List<Landmark>> =
    landmarks.partition { haversineKm(answerLat, answerLng, it.lat, it.lng) <= maxKm }

/** A scored guess: how far the dropped pin was from Pip, and the band that distance falls in. */
data class GuessResult(
    val distanceKm: Double,
    val band: DistanceBand,
    /**
     * S116 — **the named place this pin landed on**, when that is what won it rather than the
     * distance to the answer. Null on every other result, including an ordinary bullseye.
     *
     * Carried so the win is READABLE: [distanceKm] and [band] disagree on a landmark win by design
     * (30.0 km and BULLSEYE, in the game that forced the rule), and a record that showed only those
     * two would look like the scoring had broken. It is also the rule's own counter — how often it
     * fires is the question the next playtest asks of it.
     */
    val landmark: Landmark? = null,
    /** S116 — how far the pin was from [landmark]. Null whenever [landmark] is. */
    val landmarkKm: Double? = null,
) {
    /** A win is a bullseye — the pin landed on Pip's town/place (≤ [DistanceBand.BULLSEYE] bound). */
    val isCorrect: Boolean get() = band == DistanceBand.BULLSEYE
}

/**
 * Score a dropped guess pin against the hidden answer coord.
 *
 * S94 — [spanKm] is the current rung's search space (see [Rung] / [rungSpanKm]). Null, the default,
 * is the global table, which is both the country rung and the pre-ladder behaviour.
 *
 * S116 — the win is now a UNION: the answer's disc at [bullseyeKm], **or** a disc of
 * [landmarkRadiusKm] — never wider than [bullseyeKm] — around any place the player was actually told
 * about ([Landmark]). Empty [landmarks] reproduces every earlier reading exactly, which is also what
 * the 80% of games whose named items already sit inside the bullseye get anyway.
 *
 * **The S96 invariant this must not break** is that the win is decided by something both of
 * `resolveGuess`'s band readings agree on — the provisional one at the player's rung and the re-read
 * at the described altitude. It holds: [landmarks] is a property of the GAME (what has been said so
 * far), fixed at the moment the pin is committed, and it is not derived from the routed rung. A
 * landmark set that moved with the routing would reintroduce exactly the race that doc warns about.
 */
fun scoreGuess(
    guessLat: Double,
    guessLng: Double,
    answerLat: Double,
    answerLng: Double,
    spanKm: Double? = null,
    bullseyeKm: Double = DistanceBand.BULLSEYE.maxKm,
    landmarks: List<Landmark> = emptyList(),
    // S123 — **the disc scales with the country, exactly as the bullseye does.** Defaulted to
    // [bullseyeKm] rather than to [LANDMARK_RADIUS_KM] so no caller can forget it: a subtraction only
    // one caller performs is one the next caller forgets, and this one is invisible when wrong.
    landmarkRadiusKm: Double = bullseyeKm,
    landmarkMaxKm: Double = LANDMARK_MAX_KM,
): GuessResult {
    val km = haversineKm(guessLat, guessLng, answerLat, answerLng)
    val band = DistanceBand.forDistance(km, spanKm, bullseyeKm)
    // The answer's own disc is the FLOOR and is checked first, so the 80% of games whose named items
    // all sit inside the bullseye and the 9% that named nothing placeable score exactly as they did
    // before this rule existed. Empty [landmarks] is the pre-S116 behaviour, byte for byte.
    if (band == DistanceBand.BULLSEYE) return GuessResult(distanceKm = km, band = band)
    // ── S123 — THIS REVERSES AN EXPLICIT S116 DECISION, and the reversal is the finding ──────────
    //
    // S116 built a cap at [bullseyeKm], then removed it on the user's call: *it is unrealistic and
    // unfun to expect a user to zoom in on exact activities, and we aren't giving them enough info
    // to do that fairly*. The argument was that a landmark disc is centred somewhere OTHER than the
    // answer, so it cannot swallow the warmth bands the way S96's answer-centred disc does — a pin
    // still reads its band from its true distance, and only the WIN moves. That part is still true.
    //
    // **What it did not consider is a country smaller than the disc.** The S123 playtest played
    // Luxembourg (2,593 km²): [bullseyeRadiusKm] is 2.5 km there, floored to 5, and the flat 25 km
    // disc is FIVE TIMES more generous than the answer's own. A pin 14 km from the answer and 10.6
    // km from Parc Merveilleux — in Luxembourg City, a different town — was called *"exactly where
    // I went"*. The country is 51 km across, so a 25 km disc around any named place covers most of
    // it, and the S116 argument inverts: the disc is no longer a fair allowance for imprecise
    // pointing, it is most of the search space.
    //
    // Note the constant's OWN justification already assumed this away — 25 km was chosen as *"the
    // symmetry: 25 km is what [bullseyeRadiusKm] already allows around the ANSWER in any country
    // over ~28,000 km²"*. Below that area the stated symmetry was simply not what the code did
    // (S109: a justification's scope is part of the rule). Scaling restores the symmetry the
    // constant was picked for, and leaves every country over ~28,000 km² — where S116's Mangshi
    // case lives, at 9.83M km² — byte-identical.
    val radius = landmarkRadiusKm
    // The gate lives HERE, not at the call site: it needs the answer coord, which this function has,
    // and a caller that has to remember it is a caller a port forgets (S115's dropped guard).
    val nearest = landmarks
        .asSequence()
        .filter { haversineKm(answerLat, answerLng, it.lat, it.lng) <= landmarkMaxKm }
        .map { it to haversineKm(guessLat, guessLng, it.lat, it.lng) }
        .filter { (_, d) -> d <= radius }
        .minByOrNull { (_, d) -> d }
        ?: return GuessResult(distanceKm = km, band = band)
    return GuessResult(
        distanceKm = km,
        band = DistanceBand.BULLSEYE,
        landmark = nearest.first,
        landmarkKm = nearest.second,
    )
}

/**
 * S116 — **re-read the band at the described rung's scale, without re-deciding the win.**
 *
 * `resolveGuess` reads the band twice: provisionally at the player's own rung, then again once the
 * reverse-geocode lands and the described altitude is known (S95). The second read exists to fix the
 * band's SCALE — a wrong-country pin must be described at world scale — and it re-derives from
 * [GuessResult.distanceKm] alone.
 *
 * **That silently discards a landmark win**, and it is not hypothetical: it shipped. A landmark win
 * carries `band = BULLSEYE` at a distance well outside the bullseye — 30 km, in the game the rule was
 * built for — so re-deriving from the distance returns HOT, `isCorrect` goes false, and the game does
 * not end while the record already says `matched: true`. Precisely the race [bullseyeRadiusKm]'s doc
 * warns about, where the two readings disagree about a win; until S116 nothing could make them
 * disagree, and the landmark field is the first thing that can.
 *
 * So the rule is stated once, here: **the win is decided by the first read and the second may only
 * change how a MISS is described.**
 */
fun GuessResult.rebandedAt(spanKm: Double?, bullseyeKm: Double): GuessResult =
    if (landmark != null) this
    else copy(band = DistanceBand.forDistance(distanceKm, spanKm, bullseyeKm))

/**
 * S63 — the initial great-circle bearing FROM a guess pin TO the hidden answer, in degrees clockwise from
 * north (0 = north/up, 90 = east/right). This is pure geometry (code owns direction, [[e2b-voice-not-referee]]).
 * The map and the chat are both north-up 2D, so an arrow rotated by this bearing points the same way in
 * either — used to draw the "this way to the exact spot" arrow in Pip's chat reply once the country's won.
 */
/**
 * S94 — the inverse of [bearingDegrees]: the point [distanceKm] away from a start point along
 * [bearingDeg]. Standard great-circle destination formula, longitude normalised to −180..180.
 *
 * Exists for the scripted auto-player ([GameSession.runLadderBatch]), which has to place guesses at
 * *known distances from a random answer* — a fixed table of coordinates cannot do that, and a table
 * of "far away" reference points would be the hardcoded reference geography [GIANT_COUNTRIES] was
 * just deleted for.
 */
fun destinationPoint(lat: Double, lng: Double, bearingDeg: Double, distanceKm: Double): LatLng {
    val angular = distanceKm / EARTH_RADIUS_KM
    val theta = toRadians(bearingDeg)
    val phi1 = toRadians(lat)
    val lambda1 = toRadians(lng)
    val phi2 = kotlin.math.asin(
        sin(phi1) * kotlin.math.cos(angular) + cos(phi1) * kotlin.math.sin(angular) * cos(theta),
    )
    val lambda2 = lambda1 + atan2(
        sin(theta) * kotlin.math.sin(angular) * cos(phi1),
        kotlin.math.cos(angular) - sin(phi1) * sin(phi2),
    )
    val lngDeg = ((toDegrees(lambda2) + 540.0) % 360.0) - 180.0
    return LatLng(toDegrees(phi2).coerceIn(-90.0, 90.0), lngDeg)
}

fun bearingDegrees(fromLat: Double, fromLng: Double, toLat: Double, toLng: Double): Double {
    val φ1 = toRadians(fromLat)
    val φ2 = toRadians(toLat)
    val Δλ = toRadians(toLng - fromLng)
    val y = sin(Δλ) * cos(φ2)
    val x = cos(φ1) * sin(φ2) - sin(φ1) * cos(φ2) * cos(Δλ)
    return (toDegrees(atan2(y, x)) + 360.0) % 360.0
}

/**
 * S124 — **the great-circle path from a guess pin to the answer, ready to draw.**
 *
 * ## Why this exists: the arrow is right and reads wrong
 *
 * [bearingDegrees] is the *initial* great-circle bearing and it is **correct**. From a near-antipodal
 * guess it points north, because the shortest way there runs over the pole: Myanmar → New Orleans is
 * **4.7° (N)** great-circle against **86.7° (E)** rhumb. At the COUNTRY rung that arrow is the only
 * spatial feedback the player has, so a player who reads it as "go east" is not misreading a bad
 * number — they are reading a good one on a projection that hides what it means. **A reading defect,
 * not a maths one**, and the fix is therefore to draw the path rather than to change the bearing.
 *
 * On Web Mercator the sampled arc bends toward the pole, which **explains itself**: the line leaves
 * the pin heading north and still arrives at the answer.
 *
 * ## Sampling, and why the start bearing alone is enough
 *
 * A great circle is fixed by a start point and an initial bearing, so walking [destinationPoint] out
 * along [bearingDegrees] traces exactly the path the arrow promises — the two functions are already
 * each other's inverse (S94). No second formula is introduced, which matters: this must not be able
 * to disagree with the arrow, and the only way to guarantee that is to derive it from the same number.
 *
 * ## The antimeridian, which is the whole reason this returns a LIST
 *
 * A renderer joins consecutive vertices in longitude order, so a path stepping from `179°` to `−179°`
 * is drawn as a line racing all the way back across the map. **Split at ±180 instead**, and the split
 * carries a vertex at the boundary with an interpolated latitude, so each half runs to the map edge
 * rather than stopping short of it. Callers draw every returned segment as its own polyline.
 *
 * Returns an empty list when there is nothing to draw — the two points coincide, or either is absent.
 *
 * **North-up is an assumption this inherits.** Gestures are `RotationLocked` on both front-ends
 * because the arrow assumes it (S63); the path assumes it for the same reason and neither may unlock
 * rotation alone.
 */
fun greatCirclePath(
    from: LatLng,
    to: LatLng,
    samples: Int = GREAT_CIRCLE_SAMPLES,
): List<List<LatLng>> {
    val distanceKm = haversineKm(from.lat, from.lng, to.lat, to.lng)
    // Below this the arc and its chord differ by well under a pixel at any zoom the map allows, and
    // the bearing itself goes numerically unstable — a degenerate "path" of one repeated point is
    // worse than no path at all.
    if (distanceKm < MIN_PATH_KM) return emptyList()
    val steps = samples.coerceAtLeast(1)
    val bearing = bearingDegrees(from.lat, from.lng, to.lat, to.lng)
    val points = ArrayList<LatLng>(steps + 1)
    points.add(from)
    for (i in 1 until steps) {
        points.add(destinationPoint(from.lat, from.lng, bearing, distanceKm * i / steps))
    }
    // The last vertex is the ANSWER ITSELF, not the sampled approximation of it. Accumulated
    // floating-point drift over the walk is tiny but it is visible where it matters most — the line
    // must land ON the pin it is pointing at, not beside it.
    points.add(to)
    return splitAtAntimeridian(points)
}

/**
 * S124 — **the path the guess map should draw, or nothing.** The one place the policy is stated, so
 * neither front-end has to hold it ([[feedback-port-every-surface]]; S114 — *a second hand-written
 * copy is a second chance to pick the wrong field*).
 *
 * Three conditions, and the middle one is the leak rail:
 *
 *  - the arm is ON ([uk.co.zlurgg.game.ArmRails.guessPathLine]); OFF is the shipping path;
 *  - **both pins are already on the board.** A path drawn to the answer while the answer is still
 *    hidden would hand over the exact spot — the arrow gives a direction, a line gives the
 *    destination. `answerPin` is non-null only on the reveal, on both front-ends, so requiring it
 *    here means the line can only ever connect two things the player is already looking at. This
 *    function is where that is guaranteed rather than in two view files;
 *  - there is far enough between them to be worth drawing ([greatCirclePath]).
 *
 * **So the path explains the arrow retrospectively, at the reveal**, which is the moment a player
 * finds out that north really was the way. Showing it during play is not a smaller version of this
 * feature; it is a different one, and it leaks.
 */
fun guessPathSegments(
    guessPin: LatLng?,
    answerPin: LatLng?,
    enabled: Boolean,
): List<List<LatLng>> {
    if (!enabled) return emptyList()
    if (guessPin == null || answerPin == null) return emptyList()
    return greatCirclePath(guessPin, answerPin)
}

/**
 * Cut [points] wherever consecutive longitudes jump more than 180°, inserting the ±180 crossing.
 *
 * The jump test is what identifies a crossing at all: real motion between two samples is a fraction
 * of a degree, so a 358° step is never travel — it is the wrap. Which edge the path leaves by is
 * **derived** from the unwrapped longitude rather than assumed from the sign of either endpoint,
 * because a path can cross in either direction and a guessed sign would be right half the time.
 */
private fun splitAtAntimeridian(points: List<LatLng>): List<List<LatLng>> {
    val segments = mutableListOf<List<LatLng>>()
    var current = mutableListOf(points.first())
    for (i in 1 until points.size) {
        val a = points[i - 1]
        val b = points[i]
        val delta = b.lng - a.lng
        if (delta > 180.0 || delta < -180.0) {
            // Longitude of `b` made continuous with `a`, so the crossing can be interpolated on a
            // line that does not itself wrap.
            val unwrapped = if (delta > 0) b.lng - 360.0 else b.lng + 360.0
            val edge = if (unwrapped > a.lng) 180.0 else -180.0
            val t = (edge - a.lng) / (unwrapped - a.lng)
            val lat = a.lat + t * (b.lat - a.lat)
            current.add(LatLng(lat, edge))
            segments.add(current)
            current = mutableListOf(LatLng(lat, -edge), b)
        } else {
            current.add(b)
        }
    }
    segments.add(current)
    // A crossing exactly on the final vertex can leave a one-point tail with nothing to draw.
    return segments.filter { it.size >= 2 }
}

/**
 * How many chords approximate the arc. 128 keeps the longest possible path — half the globe, just
 * over 20,000 km — under ~160 km per segment, which is sub-pixel at every zoom the guess map offers,
 * and it is a cheap loop run once per reveal rather than per frame.
 */
const val GREAT_CIRCLE_SAMPLES = 128

/** Below this the chord IS the arc at screen resolution, and the bearing stops being meaningful. */
private const val MIN_PATH_KM = 1.0

/**
 * S111 — `java.lang.Math.toRadians`/`toDegrees` are JVM-only and carry NO IMPORT, so the coupling
 * audit could not see them: 12 uses in this file and 2 in [Ladder], inside the Haversine distance,
 * the bearing, and the frame-span geometry.
 *
 * These are the JDK's own definitions, arithmetically identical — `Math.toRadians` IS
 * `angdeg / 180.0 * PI`. Replaced as a TOKEN, never as a captured argument: the first attempt used
 * a greedy regex on the argument and silently rewrote `cos(toRadians(lat1)) * cos(toRadians(lat2))`
 * into nonsense that still compiled. A geometry change that compiles is the failure mode this bench
 * exists to catch.
 */
internal fun toRadians(angdeg: Double): Double = angdeg / 180.0 * PI

internal fun toDegrees(angrad: Double): Double = angrad * 180.0 / PI

/**
 * S125 — **the box the reveal should frame**, with an east edge that may run past 180.
 *
 * [east] is deliberately allowed to exceed 180 and that is the whole point of the type. A box
 * crossing the antimeridian cannot be expressed with both edges inside −180..180 — the pair
 * `west = −170, east = 170` describes the 340° going the wrong way round, not the 20° hop across the
 * Pacific — so the crossing is carried as an UNWRAPPED east edge instead, which is how MapLibre's
 * own camera fitting expects it. [uk.co.zlurgg.harness.GeoBounds] cannot be reused for this: its
 * `isUsable` invariant requires `east <= 180`, and relaxing that would loosen the check for every
 * caller that legitimately depends on it.
 */
data class RevealBounds(
    val south: Double,
    val north: Double,
    /** Always within −180..180. */
    val west: Double,
    /** [west] + the span, so this exceeds 180 exactly when the box crosses the antimeridian. */
    val east: Double,
) {
    val crossesAntimeridian: Boolean get() = east > 180.0
}

/**
 * S125 — **what the reveal's camera should show: both pins, framed the SHORT way round.**
 *
 * Stated once in shared Kotlin for the same reason [guessPathSegments] is: a second hand-written
 * copy is a second chance to pick the wrong field (S114), and a camera that disagrees with the path
 * it is framing would make the path unreadable on one platform only.
 *
 * ## The defect this replaces
 *
 * The iOS reveal took raw `min`/`max` of the two longitudes and padded them. For a guess at −170°
 * against an answer at +170° — a ~2,200 km miss — that produced `west = −272, east = 272`: a **544°
 * span**, both edges outside the legal range, framing the long way round and then some. The player
 * is shown the whole globe and reads their near-miss as being wrong by a planet, which is the exact
 * failure the pad floor below was written to prevent at the other end of the scale.
 *
 * ## What it does
 *
 * The east–west span is the SHORT arc between the two longitudes, never more than 180°. Whichever
 * pin sits at the western end of that arc becomes [RevealBounds.west]; the other is unwrapped past
 * 180 if it has to be. **Every non-crossing pair comes back byte-identical to the old arithmetic**,
 * so the crossing case is the only thing that moves — which is what makes this readable as a fix
 * rather than as a new framing policy.
 *
 * The 30% pad with a 1° floor is kept exactly as it was: the floor is what keeps two pins 3 km apart
 * from fitting to a street corner, which would say nothing about how close the guess was.
 *
 * Returns null when there is no pair to frame — the caller still owns what to do with one pin or
 * none, because "centre on the answer" is a camera decision and this is a geometry one.
 */
fun revealBounds(guessPin: LatLng?, answerPin: LatLng?): RevealBounds? {
    if (guessPin == null || answerPin == null) return null

    val padLat = maxOf(abs(answerPin.lat - guessPin.lat) * REVEAL_PAD_FRACTION, REVEAL_PAD_FLOOR_DEG)
    val south = (minOf(guessPin.lat, answerPin.lat) - padLat).coerceAtLeast(-REVEAL_LAT_LIMIT)
    val north = (maxOf(guessPin.lat, answerPin.lat) + padLat).coerceAtMost(REVEAL_LAT_LIMIT)

    // The signed short-way step from guess to answer, in (−180, 180]. This is the same wrap the
    // path's own split derives rather than assumes: a crossing can go either way and a guessed sign
    // would be right half the time.
    val step = ((answerPin.lng - guessPin.lng + 540.0) % 360.0) - 180.0
    val span = abs(step)
    // Whichever pin the short arc runs EAST from owns the west edge.
    val westPin = if (step >= 0.0) guessPin.lng else answerPin.lng

    val padLng = maxOf(span * REVEAL_PAD_FRACTION, REVEAL_PAD_FLOOR_DEG)
    var west = westPin - padLng
    // Padding a span that is already near-global can ask for more than one turn of the planet.
    val padded = (span + padLng * 2.0).coerceAtMost(360.0)
    // Bring the west edge back into range; the east edge is then allowed to run past 180, which is
    // precisely the signal that the box crosses.
    if (west < -180.0) west += 360.0
    if (west > 180.0) west -= 360.0

    return RevealBounds(south = south, north = north, west = west, east = west + padded)
}

/** The reveal's box is grown by this fraction of the pin separation on each side. */
private const val REVEAL_PAD_FRACTION = 0.3

/** …and by at least this much, so a near-miss does not fit to a street corner. */
private const val REVEAL_PAD_FLOOR_DEG = 1.0

/** Web mercator cannot render the poles; the same limit [uk.co.zlurgg.game.frameBox] clamps to. */
private const val REVEAL_LAT_LIMIT = 85.0
