@file:OptIn(ExperimentalJsExport::class)

package uk.co.zlurgg.game

/**
 * S137 — F2/F3: **the only door from the page into the rules.** Everything the bundle keeps is what
 * these reach; dead-code elimination drops the rest, and `tools/check_web_bundle.py` checks that it did.
 *
 * S140 — it flattens to primitives and arrays: `Rung` and `GuessResult` are not exportable, so these
 * build them inside Kotlin and the page never sees one. A chain arrives as parallel `kinds` and `names`.
 *
 * S141 — the calls that ask where a pin is take a third parallel array, `polygons`: each ladder step's
 * `polygon` exactly as the game JSON holds it (GeoJSON, or null for a step with none), and the pin as
 * `lat`/`lng`. [BoundaryLadder] turns them into the chain and the lookup the rules expect, so the page
 * never builds a `GeoLookup` either. A rung comes back as its index into the ladder, never as a `Rung`.
 */
private fun chain(kinds: Array<String>, names: Array<String>): List<Rung> =
    kinds.indices.map { Rung(RungKind.valueOf(kinds[it]), names[it], matchKey = null) }

private fun kindOf(kind: String?): RungKind? = kind?.let(RungKind::valueOf)

/** [polygons] is the steps' GeoJSON as parsed by the page; `== null` also catches `undefined`. */
private fun ladder(kinds: Array<String>, names: Array<String>, polygons: Array<dynamic>): BoundaryLadder =
    BoundaryLadder(
        kinds.map(RungKind::valueOf),
        names.asList(),
        kinds.indices.map { i ->
            val p = polygons.getOrNull(i)
            if (p == null) null else Boundary.of(p.type as String, p.coordinates)
        },
    )

private fun LatLng.flat(): Array<Double> = arrayOf(lat, lng)

/** Returns `[band, distanceKm, landmarkName, landmarkKm]`, the numbers as strings, the last two null on no landmark win. Ask [wendIsCorrect] whether it won. */
@JsExport
fun wendScoreGuess(
    guessLat: Double,
    guessLng: Double,
    answerLat: Double,
    answerLng: Double,
    spanKm: Double?,
    bullseyeKm: Double,
    landmarkNames: Array<String>,
    landmarkLats: Array<Double>,
    landmarkLngs: Array<Double>,
    landmarkRadiusKm: Double,
): Array<String?> {
    val landmarks = landmarkNames.indices.map { Landmark(landmarkNames[it], landmarkLats[it], landmarkLngs[it]) }
    val r = scoreGuess(
        guessLat, guessLng, answerLat, answerLng,
        spanKm = spanKm,
        bullseyeKm = bullseyeKm,
        landmarks = landmarks,
        landmarkRadiusKm = landmarkRadiusKm,
    )
    return arrayOf(r.band.name, r.distanceKm.toString(), r.landmark?.name, r.landmarkKm?.toString())
}

/** The band after [rebandedAt]; [wonOnLandmark] carries what `GuessResult.landmark` carries, which is the point of the call. */
@JsExport
fun wendRebandedAt(band: String, distanceKm: Double, wonOnLandmark: Boolean, spanKm: Double?, bullseyeKm: Double): String =
    GuessResult(distanceKm, DistanceBand.valueOf(band), landmark = if (wonOnLandmark) Landmark("", 0.0, 0.0) else null)
        .rebandedAt(spanKm, bullseyeKm).band.name

/** A real boolean, and `GuessResult`'s own definition: the string `"false"` is truthy to the page. */
@JsExport
fun wendIsCorrect(band: String): Boolean = GuessResult(0.0, DistanceBand.valueOf(band)).isCorrect

@JsExport
fun wendBandEmote(band: String): String = DistanceBand.valueOf(band).emote

@JsExport
fun wendBullseyeRadiusKm(countryAreaKm2: Double?): Double = bullseyeRadiusKm(countryAreaKm2)

@JsExport
fun wendLandmarkRadiusKm(countryAreaKm2: Double?): Double = landmarkRadiusKmFor(countryAreaKm2)

@JsExport
fun wendRungSpanKm(kind: String?, countryAreaKm2: Double?): Double? =
    rungSpanKm(kindOf(kind)?.let { Rung(it, "", matchKey = null) }, countryAreaKm2)

@JsExport
fun wendHuntingQuestion(kind: String): String = RungKind.valueOf(kind).huntingQuestion

@JsExport
fun wendGuessesPerRung(): Int = GUESSES_PER_RUNG

/** S144 — the demo's score out of 100; [closestKm] is null when no pin was dropped. Guesses, not clues (S145). */
@JsExport
fun wendGameScore(won: Boolean, closestKm: Double?, guesses: Int, rungs: Int): Int =
    gameScore(won, closestKm, guesses, rungs)

@JsExport
fun wendFallbackVerdictLine(band: String, kind: String?): String =
    fallbackVerdictLine(DistanceBand.valueOf(band), kindOf(kind))

@JsExport
fun wendFormatDistance(km: Double): String = formatDistance(km)

/** S146 — the map's scale bar asks the rule [wendFormatDistance] uses, so the two cannot disagree on units. */
@JsExport
fun wendUsesMiles(): Boolean = deviceUsesMiles()

/** S143 — the verdict's "this way" arrow: degrees clockwise from north, as the app rotates its `↑`. */
@JsExport
fun wendBearingDegrees(fromLat: Double, fromLng: Double, toLat: Double, toLng: Double): Double =
    bearingDegrees(fromLat, fromLng, toLat, toLng)

/** [lastAsk] is the page's line for reaching the last rung (plan §3e); the bench's asks for the exact spot. */
@JsExport
fun wendAdvanceMessage(kinds: Array<String>, names: Array<String>, from: Int, to: Int, lastAsk: String): String =
    buildAdvanceMessage(chain(kinds, names), from, to, lastAsk)

@JsExport
fun wendRungRevealMessage(kind: String, name: String): String =
    buildRungRevealMessage(Rung(RungKind.valueOf(kind), name, matchKey = null))

@JsExport
fun wendEndsTheGame(kinds: Array<String>, names: Array<String>, fromRung: Int, spentAfter: Int): Boolean =
    endsTheGame(chain(kinds, names), fromRung, spentAfter)

@JsExport
fun wendLastGuessLine(): String = LAST_GUESS_LINE

/** Returns `[south, north, west, east]`; `east` exceeds 180 when the box crosses the antimeridian. */
@JsExport
fun wendRevealBounds(guessLat: Double, guessLng: Double, answerLat: Double, answerLng: Double): Array<Double>? =
    revealBounds(LatLng(guessLat, guessLng), LatLng(answerLat, answerLng))
        ?.let { arrayOf(it.south, it.north, it.west, it.east) }

/** Returns segments of `[lat, lng]` points. */
@JsExport
fun wendGuessPathSegments(guessLat: Double, guessLng: Double, answerLat: Double, answerLng: Double): Array<Array<Array<Double>>> =
    guessPathSegments(LatLng(guessLat, guessLng), LatLng(answerLat, answerLng), enabled = true)
        .map { segment -> segment.map { it.flat() }.toTypedArray() }
        .toTypedArray()

/** A real boolean: is the pin inside this one GeoJSON `Polygon` / `MultiPolygon`? Throws on a null polygon. */
@JsExport
fun wendIsInside(lat: Double, lng: Double, polygon: dynamic): Boolean =
    Boundary.of(polygon.type as String, polygon.coordinates).contains(lat, lng)

@JsExport
fun wendFailureAltitude(kinds: Array<String>, names: Array<String>, polygons: Array<dynamic>, lat: Double, lng: Double): Int =
    ladder(kinds, names, polygons).let { failureAltitude(it.chain, it.lookup(lat, lng)) }

/** The index of the coarsest rung the pin is known to be outside, or null. */
@JsExport
fun wendFirstKnownOutside(kinds: Array<String>, names: Array<String>, polygons: Array<dynamic>, lat: Double, lng: Double): Int? =
    ladder(kinds, names, polygons).let { firstKnownOutside(it.chain, it.lookup(lat, lng)) }

@JsExport
fun wendDescribedAltitude(
    kinds: Array<String>,
    names: Array<String>,
    polygons: Array<dynamic>,
    lat: Double,
    lng: Double,
    fromRung: Int,
    altitude: Int,
    advanced: Boolean,
): Int = ladder(kinds, names, polygons).let { describedAltitude(it.chain, it.lookup(lat, lng), fromRung, altitude, advanced) }

/** The index of the established rung the pin is outside, or null. The app's rule; the page asks [wendRefusedPin]. */
@JsExport
fun wendOutsideEstablishedUnit(kinds: Array<String>, names: Array<String>, polygons: Array<dynamic>, rungIndex: Int, lat: Double, lng: Double): Int? =
    ladder(kinds, names, polygons).let { l -> outsideEstablishedUnit(l.chain, rungIndex, l.lookup(lat, lng))?.let { r -> l.chain.indexOfFirst { it === r } } }

/**
 * **The page's refusal: the index of the rung the pin is refused on, or null to score it** (plan §3c).
 * [band] is this pin's [wendScoreGuess] band, which is `BULLSEYE` for a landmark win too, so a pin inside
 * the bullseye or a landmark disc is never refused. A refusal is free and shows no distance.
 */
@JsExport
fun wendRefusedPin(
    kinds: Array<String>,
    names: Array<String>,
    polygons: Array<dynamic>,
    rungIndex: Int,
    lat: Double,
    lng: Double,
    band: String,
): Int? {
    val l = ladder(kinds, names, polygons)
    // `refusedPin` reads only the win, and `isCorrect` is the band; the distance is never consulted.
    val result = GuessResult(0.0, DistanceBand.valueOf(band))
    return refusedPin(l.chain, rungIndex, l.lookup(lat, lng), result)?.let { r -> l.chain.indexOfFirst { it === r } }
}

/** The page has no place label for the pin, so the line names only the unit it did not leave. */
@JsExport
fun wendPinRefusalMessage(kind: String, name: String): String =
    buildPinRefusalMessage(Rung(RungKind.valueOf(kind), name, matchKey = null), where = null)

/** S155 — **where Pip's message breaks into bubbles**, the app's rule ([messageParagraphs]); off for the opener, on for a clue. */
@JsExport
fun wendMessageParagraphs(text: String, splitSingleNewlines: Boolean): Array<String> =
    messageParagraphs(text, splitSingleNewlines).toTypedArray()
