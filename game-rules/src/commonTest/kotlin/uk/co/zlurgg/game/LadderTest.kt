package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import uk.co.zlurgg.harness.GeoBounds
import uk.co.zlurgg.harness.GeoLookup
import uk.co.zlurgg.harness.GeoPoint

/**
 * S94 Phase 3 — the ladder's pure half: what a chain is made of, how a guess routes against it, and
 * how far "warm" reaches at each altitude.
 *
 * The routing is the part worth testing hard. It replaces five interacting booleans
 * (`sameCountry` × `isGiant` × `sameRegion` × `alreadyWon` × `reachedWin`) with one walk down the
 * chain, and the failure mode of getting it wrong is silent: a correct guess routed as a miss reads
 * to the player as the game being broken, not as a bug.
 */
class LadderTest {

    private val usa = 9_833_520.0     // km², P2046 — comfortably over the region-rung threshold
    private val france = 551_695.0    // under it
    private val luxembourg = 2_586.0

    private fun geo(cc: String?, region: String? = null, label: String? = null) =
        GeoLookup(label = label ?: cc, countryCode = cc, region = region)

    // ── the chain ────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `a big country gets a region rung between country and town`() {
        val chain = buildChain(geo("us", "Texas"), "United States", usa, "Marfa")
        assertEquals(listOf(RungKind.COUNTRY, RungKind.REGION, RungKind.TOWN), chain.map { it.kind })
        assertEquals(listOf("United States", "Texas", "Marfa"), chain.map { it.name })
    }

    @Test
    fun `a normal country does not — the region step is what the giant list used to gate`() {
        val chain = buildChain(geo("fr", "Occitanie"), "France", france, "Sète")
        assertEquals(listOf(RungKind.COUNTRY, RungKind.TOWN), chain.map { it.kind })
    }

    @Test
    fun `a tiny country does not either — three more guesses is the tap-fest returning`() {
        val chain = buildChain(geo("lu", "Diekirch"), "Luxembourg", luxembourg, "Vianden")
        assertEquals(listOf(RungKind.COUNTRY, RungKind.TOWN), chain.map { it.kind })
    }

    @Test
    fun `an unreadable area degrades to no region rung which is the majority behaviour`() {
        val chain = buildChain(geo("us", "Texas"), "United States", null, "Marfa")
        assertEquals(listOf(RungKind.COUNTRY, RungKind.TOWN), chain.map { it.kind })
    }

    @Test
    fun `a big country with no admin-1 from Nominatim degrades too`() {
        val chain = buildChain(geo("au", region = null), "Australia", 7_692_024.0, "Hyden")
        assertEquals(listOf(RungKind.COUNTRY, RungKind.TOWN), chain.map { it.kind })
    }

    @Test
    fun `no geocode at all still yields a playable one-rung chain`() {
        val chain = buildChain(null, "France", france, "Sète")
        assertEquals(listOf(RungKind.TOWN), chain.map { it.kind })
        assertEquals("Sète", chain.single().name)
    }

    @Test
    fun `the reveal name comes from Wikidata the match key from Nominatim`() {
        // The two sources disagree on this one, which is exactly why they are separate fields: matching
        // "cz" against "cz" is safe, matching "Czechia" against "Czech Republic" is not.
        val chain = buildChain(geo("cz", label = "Czech Republic"), "Czechia", 78_871.0, "Telč")
        assertEquals("Czechia", chain[0].name)
        assertEquals("cz", chain[0].matchKey)
    }

    @Test
    fun `S99 — an UNRESOLVED answer geocode builds the same chain as no geocode at all`() {
        // The blast radius of splitting the geocode's null contract. `lookup` now returns
        // [GeoLookup.UNRESOLVED] where it used to return null (Nominatim answered, no address), so
        // every consumer that tested NULLNESS could have changed branch. They do not, because they all
        // route through `answerGeo?.countryCode` — but that is the kind of thing that is true until
        // someone adds a `!= null`, so it is pinned here rather than left to inspection.
        val fromNull = buildChain(null, "United States", usa, "Marfa")
        val fromUnresolved = buildChain(uk.co.zlurgg.harness.GeoLookup.UNRESOLVED, "United States", usa, "Marfa")
        assertEquals(fromNull, fromUnresolved)
        // And both degrade the same way: town only, which is what `chain_degraded` is derived from.
        assertEquals(listOf(RungKind.TOWN), fromUnresolved.map { it.kind })
    }

    @Test
    fun `every rung serves clues once the upper-rung fetch exists`() {
        // S99 gave the COUNTRY rung its voice (the S98 read: 42 of 67 guesses spent above the town
        // rung, not one earning a clue) and left REGION silent for want of material. S100 built the
        // fetch, so the whole chain is allowed to speak.
        //
        // **Allowed is not able**, and the two are deliberately different questions: `servesClues` is
        // a property of the chain, while whether a clue can be MADE belongs to the material.
        // `UpperRungFetcher` returns null for an article that is missing, is a disambiguation page,
        // or is under the character floor — 5 of the corpus's 27 admin-1 rungs — and those rungs
        // degrade to arrow-only exactly as they did before.
        val chain = buildChain(geo("us", "Texas"), "United States", usa, "Marfa")
        assertEquals(listOf(RungKind.COUNTRY, RungKind.REGION, RungKind.TOWN), chain.map { it.kind })
        assertTrue(chain.all { it.servesClues })
    }

    // ── failure altitude ─────────────────────────────────────────────────────────────────────────

    private val usChain = buildChain(geo("us", "Texas"), "United States", usa, "Marfa")
    private val frChain = buildChain(geo("fr", "Occitanie"), "France", france, "Sète")

    @Test
    fun `a wrong country fails at the top rung`() {
        assertEquals(0, failureAltitude(usChain, geo("ca", "Alberta")))
        assertEquals(0, failureAltitude(frChain, geo("es", "Catalonia")))
    }

    @Test
    fun `right country wrong region fails at the region rung`() {
        assertEquals(1, failureAltitude(usChain, geo("us", "Vermont")))
    }

    @Test
    fun `clearing every routable rung lands on the town rung — that is the win`() {
        assertEquals(2, failureAltitude(usChain, geo("us", "Texas")))
        assertEquals(1, failureAltitude(frChain, geo("fr", "Brittany")))
        // France has no region rung, so the region is not compared at all: the country is the whole
        // routable chain, and getting it right reaches the town.
        assertEquals(frChain.lastIndex, failureAltitude(frChain, geo("fr", "Brittany")))
    }

    @Test
    fun `region matching is case-insensitive but not fuzzy`() {
        assertEquals(2, failureAltitude(usChain, geo("us", "texas")))
        assertEquals(1, failureAltitude(usChain, geo("us", "State of Texas")))
    }

    @Test
    fun `a failed geocode gets no credit — it fails at the top`() {
        assertEquals(0, failureAltitude(usChain, null))
        assertEquals(0, failureAltitude(usChain, geo(null)))
        // Right country, but Nominatim returned no admin-1 for the guess: we cannot tell it was the
        // right region, so it does not clear that rung.
        assertEquals(1, failureAltitude(usChain, geo("us", region = null)))
    }

    @Test
    fun `a town-only chain always routes to the town rung`() {
        val townOnly = buildChain(null, null, null, "Sète")
        assertEquals(0, failureAltitude(townOnly, geo("fr", "Occitanie")))
        assertEquals(0, failureAltitude(townOnly, null))
    }

    // ── within-rung bands ────────────────────────────────────────────────────────────────────────

    @Test
    fun `the country rung keeps the tuned global table`() {
        assertNull(rungSpanKm(usChain[0], usa))
        assertEquals(DistanceBand.WARM, DistanceBand.forDistance(343.0, null))
        assertEquals(DistanceBand.FROZEN, DistanceBand.forDistance(5_570.0, null))
    }

    @Test
    fun `below the country the span is the country's own width`() {
        val span = rungSpanKm(usChain[1], usa)!!
        assertTrue(span in 3_100.0..3_170.0, "sqrt(9.83M km²) ≈ 3,135 km, got $span")
        // Guesses that all read FROZEN on the global table now spread across the country's scale.
        assertEquals(DistanceBand.HOT, DistanceBand.forDistance(120.0, span))
        assertEquals(DistanceBand.WARM, DistanceBand.forDistance(400.0, span))
        assertEquals(DistanceBand.LUKEWARM, DistanceBand.forDistance(1_000.0, span))
        assertEquals(DistanceBand.COLD, DistanceBand.forDistance(2_000.0, span))
        assertEquals(DistanceBand.FROZEN, DistanceBand.forDistance(3_000.0, span))
    }

    @Test
    fun `the same distance reads differently depending on the rung — the point of decision 7`() {
        // 500 km: a third of the way across Texas, most of the way across France, and — hunting the
        // country with no idea which continent — barely a nudge.
        val usSpan = rungSpanKm(usChain[1], usa)!!
        val frSpan = rungSpanKm(frChain[1], france)!!
        assertEquals(DistanceBand.LUKEWARM, DistanceBand.forDistance(500.0, usSpan))
        assertEquals(DistanceBand.COLD, DistanceBand.forDistance(500.0, frSpan))
        assertEquals(DistanceBand.WARM, DistanceBand.forDistance(500.0, null))
    }

    @Test
    fun `the bullseye is the same at every altitude of one game — the S95 two-reading invariant`() {
        // S95 reads the band TWICE per guess: provisionally at the player's rung, then again at the
        // described altitude once the reverse-geocode lands. That is safe only because the WIN is
        // decided by something both readings agree on, so the bullseye may not vary with the span.
        val bullseye = bullseyeRadiusKm(usa)
        for (span in listOf(null, sqrtOf(usa), sqrtOf(france))) {
            assertEquals(DistanceBand.BULLSEYE, DistanceBand.forDistance(24.0, span, bullseye), "span=$span")
        }
    }

    @Test
    fun `the bullseye scales down with the country so the small-country bands can fire`() {
        // S68's owed "scale the bullseye by country size", quantified by the S95 batch: at a flat
        // 25 km the bullseye is wider than the bands beneath it in any country under ~28,000 km²,
        // so those bands can never fire.
        assertEquals(25.0, bullseyeRadiusKm(usa), 1e-9)
        assertEquals(25.0, bullseyeRadiusKm(france), 1e-9)
        assertEquals(25.0, bullseyeRadiusKm(null), 1e-9, "no area at all keeps the tuned default")
        assertEquals(15.25, bullseyeRadiusKm(93_030.0), 0.2, "Hungary")
        assertEquals(5.0, bullseyeRadiusKm(luxembourg), 1e-9, "floored")
        assertEquals(5.0, bullseyeRadiusKm(465.0), 1e-9, "Palau, floored")
    }

    @Test
    fun `Palau — the reductio and it was played for real`() {
        // 465 km², so the town-rung span is 21.6 km: the SEARCH SPACE is smaller than the old 25 km
        // bullseye, and the real game showed exactly two outcomes. Guesses 279 km and 282 km out both
        // read FROZEN, a 6 km pin read BULLSEYE, and nothing existed in between.
        val palau = 465.0
        val span = sqrtOf(palau)
        val old = { km: Double -> DistanceBand.forDistance(km, span, 25.0) }
        assertEquals(DistanceBand.BULLSEYE, old(6.0))
        assertEquals(DistanceBand.BULLSEYE, old(20.0))
        assertEquals(setOf(DistanceBand.BULLSEYE, DistanceBand.FROZEN), setOf(old(6.0), old(279.0)))

        // Now: four outcomes, ordered, and 6 km is the next town over rather than a win.
        val now = { km: Double -> DistanceBand.forDistance(km, span, bullseyeRadiusKm(palau)) }
        assertEquals(DistanceBand.BULLSEYE, now(4.0))
        assertEquals(DistanceBand.LUKEWARM, now(6.0))
        assertEquals(DistanceBand.COLD, now(14.0))
        assertEquals(DistanceBand.FROZEN, now(279.0))
    }

    @Test
    fun `a scaled bullseye does not leak into the global table`() {
        // The global scan runs over the same enum, and BULLSEYE's own maxKm is still 25. A pin between
        // the scaled radius and 25 km must NOT win by falling into that entry.
        // This is a live case, not a hypothetical: at the COUNTRY rung the span is null but the
        // bullseye is still the scaled one, so a 20 km pin in Luxembourg reads HOT at world scale
        // rather than winning.
        assertEquals(DistanceBand.HOT, DistanceBand.forDistance(20.0, null, bullseyeKm = 5.0))
        assertEquals(DistanceBand.BULLSEYE, DistanceBand.forDistance(4.0, null, bullseyeKm = 5.0))
        // And unchanged when nobody passes one.
        assertEquals(DistanceBand.BULLSEYE, DistanceBand.forDistance(20.0, null))
    }

    @Test
    fun `an unreadable area falls back to the global table at every rung`() {
        assertNull(rungSpanKm(usChain[2], null))
        assertNull(rungSpanKm(null, usa))
        assertEquals(DistanceBand.WARM, DistanceBand.forDistance(343.0, rungSpanKm(usChain[2], null)))
    }

    @Test
    fun `scoreGuess carries the span through to the band`() {
        // Two points ~343 km apart (London–Paris), read at two altitudes.
        val global = scoreGuess(51.5074, -0.1278, 48.8566, 2.3522)
        val inFrance = scoreGuess(51.5074, -0.1278, 48.8566, 2.3522, spanKm = sqrtOf(france))
        assertEquals(DistanceBand.WARM, global.band)
        assertEquals(DistanceBand.COLD, inFrance.band)
        assertEquals(global.distanceKm, inFrance.distanceKm, 0.0001)
    }

    // ── the messages ─────────────────────────────────────────────────────────────────────────────

    @Test
    fun `an earned advance names what was cleared and asks for what is left`() {
        val msg = buildAdvanceMessage(usChain, from = 0, to = 1)
        assertTrue("United States" in msg, msg)
        assertTrue("Which part of it" in msg, msg)
    }

    @Test
    fun `reaching the town rung is the win and clearing two rungs at once names both`() {
        val one = buildAdvanceMessage(usChain, from = 1, to = 2)
        assertTrue("Texas" in one && "You've got it" in one, one)
        val two = buildAdvanceMessage(usChain, from = 0, to = 2)
        assertTrue("United States, Texas" in two, two)
    }

    @Test
    fun `the last rung's ask is the bench's by default and the caller's when given`() {
        assertEquals(
            "🎉  You've got it — Texas! That's where I went.\nNow — can you pin down exactly where I was?",
            buildAdvanceMessage(usChain, from = 1, to = 2),
        )
        assertEquals(
            "🎉  You've got it — Texas! That's where I went.\nWhich place?",
            buildAdvanceMessage(usChain, from = 1, to = 2, lastAsk = "Which place?"),
        )
        // Only the last rung's line moves: a mid-ladder advance ignores it.
        assertEquals(buildAdvanceMessage(usChain, 0, 1), buildAdvanceMessage(usChain, 0, 1, lastAsk = "Which place?"))
    }

    @Test
    fun `reveal-and-advance names the rung it is giving away`() {
        assertTrue("United States" in buildRungRevealMessage(usChain[0]))
        assertTrue("Texas" in buildRungRevealMessage(usChain[1]))
    }

    @Test
    fun `the deterministic fallback is rung-aware too — it is the leak and throw path`() {
        assertEquals(DistanceBand.FROZEN.verdict, fallbackVerdictLine(DistanceBand.FROZEN, RungKind.COUNTRY))
        assertEquals(DistanceBand.FROZEN.verdict, fallbackVerdictLine(DistanceBand.FROZEN, null))
        assertEquals(
            DistanceBand.FROZEN.withinRungVerdict,
            fallbackVerdictLine(DistanceBand.FROZEN, RungKind.TOWN),
        )
        assertFalse("world" in DistanceBand.FROZEN.withinRungVerdict)
    }

    // ── S95: the counter follows the player, the description follows the guess ───────────────────

    @Test
    fun `a wrong-country pin fails at the country rung however deep the player has got`() {
        // The S94 batch's own case: the player has earned Hungary and stands on the town rung, then
        // pins Poland. The failure altitude does NOT inherit the player's position.
        assertEquals(0, failureAltitude(usChain, geo("pl", "Lesser Poland")))
        assertEquals(0, failureAltitude(frChain, geo("pl", "Lesser Poland")))
    }

    @Test
    fun `the wrong country is described at world scale not against the answer country's span`() {
        // 300 km from the answer, but in a different country. S94 measured this against the answer
        // country's own span, so a Poland pin was graded on how big Hungary is.
        val wrongCountry = failureAltitude(usChain, geo("ca", "Alberta"))
        assertNull(
            rungSpanKm(usChain[wrongCountry], usa),
            "a country-rung failure must fall back to the tuned global table",
        )
        assertEquals(DistanceBand.WARM, DistanceBand.forDistance(300.0, rungSpanKm(usChain[wrongCountry], usa)))
        // Where the same 300 km landed under S94, with the player standing on the town rung of a
        // France-sized country: two bands colder, and measured against a country the pin is not in.
        assertEquals(DistanceBand.COLD, DistanceBand.forDistance(300.0, rungSpanKm(frChain[1], france)))
    }

    @Test
    fun `the bullseye does not depend on which rung the band is measured at`() {
        // Load-bearing for the S95 ordering: the band is re-derived after the reverse-geocode, so the
        // win must be decided by something the provisional and final readings always agree on.
        //
        // S96 made this cost something. The bullseye now scales, so it is derived from the COUNTRY's
        // area — fixed for the whole game — rather than from the per-guess span. Were it derived from
        // the span, a 20 km pin in Luxembourg would be a win against the country rung's global table
        // and a miss against the town rung's 51 km span, decided by which reading landed first.
        for (area in listOf(usa, france, luxembourg, 465.0)) {
            val bullseye = bullseyeRadiusKm(area)
            for (span in listOf(null, sqrtOf(area))) {
                assertEquals(
                    DistanceBand.BULLSEYE,
                    DistanceBand.forDistance(bullseye - 0.5, span, bullseye),
                    "area=$area span=$span",
                )
                assertTrue(
                    DistanceBand.forDistance(bullseye + 0.5, span, bullseye) != DistanceBand.BULLSEYE,
                    "area=$area span=$span",
                )
            }
        }
    }

    // ── S95 Build 1: the map constraint, and the evidence rule both halves share ─────────────────

    @Test
    fun `nothing is refused while the whole world is still in play`() {
        // rungIndex 0 — the player has established nothing, so every pin on Earth is a legal guess.
        assertNull(outsideEstablishedUnit(usChain, 0, geo("ca", "Alberta")))
        assertNull(outsideEstablishedUnit(frChain, 0, geo("pl", "Lesser Poland")))
    }

    @Test
    fun `once the country is established a pin outside it is refused`() {
        val refused = outsideEstablishedUnit(usChain, 1, geo("ca", "Alberta"))
        assertEquals(RungKind.COUNTRY, refused?.kind)
        assertEquals("United States", refused?.name)
        assertNull(outsideEstablishedUnit(usChain, 1, geo("us", "Vermont")), "in-country must be allowed")
    }

    @Test
    fun `once the region is established a pin in the right country but wrong region is refused too`() {
        assertEquals(RungKind.REGION, outsideEstablishedUnit(usChain, 2, geo("us", "Vermont"))?.kind)
        assertNull(outsideEstablishedUnit(usChain, 2, geo("us", "Texas")))
    }

    @Test
    fun `a pin the geocode cannot place is never refused — silence is not evidence`() {
        // 42% of the S95 batch's pins resolved to nothing (ocean). Refusing those would make open
        // water unpinnable while telling the player nothing about why.
        assertNull(outsideEstablishedUnit(usChain, 2, null))
        assertNull(outsideEstablishedUnit(usChain, 2, geo(null)))
        // Country known, region absent: enough to clear the country rung, not enough to refuse on the
        // region one.
        assertNull(outsideEstablishedUnit(usChain, 2, geo("us", region = null)))
        // But the country IS known here, and it is wrong — that is evidence, so it is refused.
        assertEquals(RungKind.COUNTRY, outsideEstablishedUnit(usChain, 2, geo("ca", region = null))?.kind)
    }

    @Test
    fun `the described altitude drops only on evidence and never below what we can show`() {
        // The S94 case: standing on the town rung, pin demonstrably in another country.
        assertEquals(0, describedAltitude(usChain, geo("ca", "Alberta"), fromRung = 2, altitude = 0, advanced = false))
        // The same standing position, but the geocode said nothing — speak from where the player is.
        assertEquals(2, describedAltitude(usChain, null, fromRung = 2, altitude = 0, advanced = false))
        // Country verified, region unknown: `failureAltitude` says 1 (no credit), but there is no
        // evidence the pin is outside Texas, so the description stays at the player's rung.
        assertEquals(2, describedAltitude(usChain, geo("us", region = null), fromRung = 2, altitude = 1, advanced = false))
        // An earned advance is evidence-backed the other way — it matched its way down.
        assertEquals(2, describedAltitude(usChain, geo("us", "Texas"), fromRung = 0, altitude = 2, advanced = true))
    }

    // ── S96: the camera is a centre plus a span, not a bounding box ──────────────────────────────

    // The CONTIGUOUS USA — honest in every direction from the centroid, so it is framed untouched.
    // Nominatim's real box for the country reaches the Aleutians and is clamped; that case is its own
    // test below, kept separate so this fixture means "a well-behaved unit".
    private val usBox = GeoBounds(south = 24.5, north = 49.4, west = -125.0, east = -66.9)
    private val texasBox = GeoBounds(south = 25.8, north = 36.5, west = -106.6, east = -93.5)

    private val framed = listOf(
        Rung(
            RungKind.COUNTRY, "United States", "us",
            centre = GeoPoint(39.78, -100.45), bounds = usBox, spanKm = 3_135.0,
        ),
        Rung(
            RungKind.REGION, "Texas", "texas",
            centre = GeoPoint(31.5, -99.3), bounds = texasBox, spanKm = 1_100.0,
        ),
        Rung(RungKind.TOWN, "Marfa", null, servesClues = true),
    )

    @Test
    fun `the camera frames the finest established unit and nothing before one exists`() {
        assertNull(establishedFrame(framed, 0), "the board is the world until a rung is landed")
        assertEquals(39.78, establishedFrame(framed, 1)!!.lat, 1e-9)
        assertEquals(31.5, establishedFrame(framed, 2)!!.lat, 1e-9)
    }

    @Test
    fun `the frame shows the WHOLE unit — its own extent not a square around its middle`() {
        // The camera re-frames the board to the level of the guess the player just got right, so it
        // has to CONTAIN the unit. A square sized to sqrt(area) shows the bulk and clips the rest,
        // which cuts off legitimate places to pin.
        val country = establishedFrame(framed, 1)!!
        assertTrue(country.wholeUnit)
        assertEquals(usBox, country.box)
        val region = establishedFrame(framed, 2)!!
        assertTrue(region.wholeUnit, "the region rung is framed the same way as the country rung")
        assertEquals(texasBox, region.box)
    }

    @Test
    fun `a box reaching past the clamp is pulled in and says it shows the bulk only`() {
        // The USA's real box runs −180…+180 because Alaska crosses the dateline. Fitting that frames
        // the globe, which from a world start is indistinguishable from the camera never firing.
        val wrapped = framed[0].copy(bounds = GeoBounds(south = -14.8, north = 71.6, west = -180.0, east = 180.0))
        val frame = rungFrame(wrapped)!!
        assertFalse(frame.wholeUnit, "an over-reaching box must not be reported as showing the whole unit")
        val box = frame.box!!
        assertTrue(box.west > -180.0 && box.east < 180.0, "the frame must not span the globe: $box")
        assertTrue(39.78 in box.south..box.north && -100.45 in box.west..box.east, "$box")
    }

    @Test
    fun `THE S96b BUG — a box honest in longitude and absurd in latitude is still clamped`() {
        // Norway framed POLE TO POLE on a real game and reported itself as showing the whole unit.
        // Its box is 44° wide, so S96's ≥300°-wide wrap test could never see it — the reach is on the
        // OTHER axis, 12,855 km south to Bouvet Island, 187× the country's own area. This test fails
        // on the S96 code, which is the only reason it is worth having.
        val norway = Rung(
            RungKind.COUNTRY, "Norway", "no",
            centre = GeoPoint(61.1529386, 8.7876653),
            bounds = GeoBounds(south = -54.654, north = 81.0280176, west = -9.6846279, east = 34.6889114),
            spanKm = sqrtOf(385_207.0),
        )
        val frame = rungFrame(norway)!!
        assertFalse(frame.wholeUnit, "Bouvet Island is not part of the board the player is pinning on")
        val box = frame.box!!
        assertTrue(box.south > 0.0, "the Southern Ocean must be off the frame: $box")
        // What is kept: Svalbard to the north, and the mainland's full width. The frame stays loose —
        // Svalbard is genuinely Norway — but loose is a wasted guess, where pole-to-pole was no zoom.
        assertEquals(81.028, box.north, 1e-3, "Svalbard is real Norway and stays on screen")
        assertEquals(-9.685, box.west, 1e-3)
        assertEquals(34.689, box.east, 1e-3)
        assertTrue(63.43 in box.south..box.north, "Trondheim, the game this was found on")
    }

    @Test
    fun `the Netherlands reaches the Caribbean and that box is clamped too`() {
        // 77° wide — again invisible to a wrap test — and 5,159 km west to Bonaire, for a country
        // roughly 300 km across. No game had drawn it; the probe found it.
        val nl = Rung(
            RungKind.COUNTRY, "Netherlands", "nl",
            centre = GeoPoint(52.2434979, 5.6343227),
            bounds = GeoBounds(south = 11.777, north = 53.748815, west = -70.2695876, east = 7.2274985),
            spanKm = sqrtOf(41_850.0),
        )
        val box = rungFrame(nl)!!.box!!
        assertFalse(rungFrame(nl)!!.wholeUnit)
        assertFalse(12.15 in box.south..box.north && -68.28 in box.west..box.east, "Bonaire is off: $box")
        assertTrue(51.9 in box.south..box.north && 4.9 in box.west..box.east, "Amsterdam")
        // And the residual, asserted so it cannot quietly change: the clamp BOUNDS this frame, it does
        // not fit it. 3,400 km is 50° of longitude at 52°N, so the Netherlands still gets ~3,500 km of
        // Atlantic. A bound is all the clamp promises — the country is named in the chat beside it.
        assertEquals(-44.39, box.west, 0.01)
    }

    @Test
    fun `a country that is honestly enormous keeps its whole box`() {
        // China's westernmost edge is 3,239 km from its centroid and every metre of that is China.
        // It is the tightest honest case in the corpus, and the clamp sits above it deliberately —
        // the artefacts all start at 3,620 km (Chile's Easter Island).
        val china = Rung(
            RungKind.COUNTRY, "China", "cn",
            centre = GeoPoint(34.5412252, 108.9237067),
            bounds = GeoBounds(south = 8.6650385, north = 53.5608154, west = 73.4997347, east = 134.7754563),
            spanKm = sqrtOf(9_596_961.0),
        )
        val frame = rungFrame(china)!!
        assertTrue(frame.wholeUnit, "China is not an artefact, it is just big")
        assertEquals(73.4997347, frame.box!!.west, 1e-9)
    }

    @Test
    fun `a rung with a centre but no usable box or span degrades to centre-only not to the globe`() {
        // "Pan to the unit, leave the zoom alone" is a real state, not a missing value.
        val bare = framed.toMutableList().also { it[1] = it[1].copy(bounds = null, spanKm = null) }
        val frame = establishedFrame(bare, 2)!!
        assertEquals(31.5, frame.lat, 1e-9)
        assertNull(frame.box)
        assertFalse(frame.wholeUnit)
    }

    @Test
    fun `a missing box falls back to the span rather than to centre-only`() {
        val noBox = framed.toMutableList().also { it[1] = it[1].copy(bounds = null) }
        val frame = establishedFrame(noBox, 2)!!
        assertFalse(frame.wholeUnit)
        val box = frame.box!!
        assertEquals(1_100.0 * FRAME_SPAN_MULTIPLE, (box.north - box.south) * 111.0, 5.0)
    }

    @Test
    fun `a rung with no centre falls OUT to the next unit rather than back to the globe`() {
        val noRegionCentre = framed.toMutableList().also { it[1] = it[1].copy(centre = null) }
        assertEquals(39.78, establishedFrame(noRegionCentre, 2)!!.lat, 1e-9)
        // A box with nowhere to point is not a frame.
        val boxOnly = framed.map { it.copy(centre = null) }
        assertNull(establishedFrame(boxOnly, 2))
    }

    @Test
    fun `the whole-unit frame is what fixes the cases sqrt area clipped`() {
        // Each of these is a real answer or a real country from the S95 corpus whose sqrt(area) square
        // would have excluded the answer — the reason the frame is the unit's extent and not a square.
        fun framesAnswer(box: GeoBounds, lat: Double, lng: Double) =
            lat in box.south..box.north && lng in box.west..box.east

        // Palau: 465 km², so a sqrt-sized frame is 21.6 km — and its centroid is open sea 250 km from
        // Koror, so the square contained no land at all, let alone the answer.
        val palauBox = GeoBounds(south = 2.596, north = 8.406, west = 130.919, east = 134.930)
        val palau = Rung(RungKind.COUNTRY, "Palau", "pw", centre = GeoPoint(5.378, 132.910),
            bounds = palauBox, spanKm = sqrtOf(465.0))
        assertTrue(rungFrame(palau)!!.wholeUnit)
        assertTrue(framesAnswer(rungFrame(palau)!!.box!!, 7.360556, 134.479167), "Koror")
        assertFalse(framesAnswer(rungFrame(palau.copy(bounds = null))!!.box!!, 7.360556, 134.479167))

        // Chile is a ribbon: a square around its centroid stops ~1,700 km short of Atacama.
        val chileBox = GeoBounds(south = -56.725, north = -17.498, west = -109.680, east = -66.075)
        val chile = Rung(RungKind.COUNTRY, "Chile", "cl", centre = GeoPoint(-31.761, -71.319),
            bounds = chileBox, spanKm = sqrtOf(756_102.0))
        assertTrue(framesAnswer(rungFrame(chile)!!.box!!, -23.0303, -67.7574), "San Pedro de Atacama")
        assertFalse(framesAnswer(rungFrame(chile.copy(bounds = null))!!.box!!, -23.0303, -67.7574))
    }

    @Test
    fun `the box is built from the centre so it can never wrap the antimeridian`() {
        // THE S96 BUG, pinned. Nominatim's country box for the USA runs −180…+180 (Alaska crosses the
        // dateline) and France's −178…+172 (French Polynesia), so fitting the box framed the whole
        // globe — from a world start, indistinguishable from the camera never firing. 7 of the S95
        // batch's 10 games would have framed a globe or a hemisphere.
        val box = frameBox(lat = 39.78, lng = -100.45, spanKm = 3_135.0 * FRAME_SPAN_MULTIPLE)
        assertTrue(box.isUsable, "$box")
        assertTrue(box.west > -180.0 && box.east < 180.0, "the frame must not span the globe: $box")
        assertTrue(box.north > box.south)
        // It contains its own centre, which is the one property the whole feature rests on.
        assertTrue(39.78 in box.south..box.north && -100.45 in box.west..box.east, "$box")
    }

    @Test
    fun `the box is the requested width in km north-south at any latitude`() {
        for (lat in listOf(0.0, 39.78, -33.87, 64.1)) {
            val box = frameBox(lat, 10.0, spanKm = 500.0)
            val nsKm = (box.north - box.south) * 111.0
            assertEquals(500.0, nsKm, 1.0, "lat=$lat gave $box")
        }
    }

    @Test
    fun `a box near the pole is clamped rather than overflowing`() {
        val box = frameBox(lat = 84.0, lng = 0.0, spanKm = 4_000.0)
        assertTrue(box.isUsable, "$box")
        assertTrue(box.north <= 85.0 && box.south >= -85.0, "$box")
        assertTrue(box.west >= -180.0 && box.east <= 180.0, "$box")
    }

    @Test
    fun `an admin-1 box gives a span and an absurd one is refused so the rung degrades`() {
        // Texas: ~1,170 km E–W. The box is honest at admin-1, which is why the REGION rung may use one.
        val texas = boundsSpanKm(GeoBounds(south = 25.8, north = 36.5, west = -106.6, east = -93.5))!!
        assertTrue(texas in 1_100.0..1_300.0, "got $texas")
        // But the same failure exists at admin-1, just rarely: Alaska's box wraps for the Aleutians.
        // Refusing it drops that rung to centre-only instead of framing a hemisphere.
        assertNull(boundsSpanKm(GeoBounds(south = 51.2, north = 71.4, west = -180.0, east = 180.0)))
        assertNull(boundsSpanKm(null))
        assertNull(boundsSpanKm(GeoBounds(south = 10.0, north = 10.0, west = 0.0, east = 5.0)))
    }

    @Test
    fun `a degenerate bounding box is not framed`() {
        assertFalse(GeoBounds(south = 10.0, north = 10.0, west = 0.0, east = 5.0).isUsable)
        assertFalse(GeoBounds(south = 10.0, north = 5.0, west = 0.0, east = 5.0).isUsable)
        assertFalse(GeoBounds(south = -95.0, north = 5.0, west = 0.0, east = 5.0).isUsable)
        assertTrue(GeoBounds(south = 24.0, north = 49.0, west = -125.0, east = -66.0).isUsable)
    }

    @Test
    fun `an off-globe centre is not framed`() {
        assertFalse(GeoPoint(lat = 91.0, lng = 0.0).isUsable)
        assertFalse(GeoPoint(lat = 0.0, lng = 181.0).isUsable)
        assertTrue(GeoPoint(lat = 39.78, lng = -100.45).isUsable)
    }

    // ── S96: the scripted auto-player scales to the unit it must land inside ─────────────────────

    @Test
    fun `the established unit is the rung above the player and nothing at the top`() {
        assertNull(establishedRung(framed, 0))
        assertEquals(RungKind.COUNTRY, establishedRung(framed, 1)?.kind)
        assertEquals(RungKind.REGION, establishedRung(framed, 2)?.kind)
    }

    private fun sqrtOf(areaKm2: Double) = kotlin.math.sqrt(areaKm2)

    @Test
    fun `endsTheGame is true only at the last rung with the budget spent`() {
        // ONE definition, asked by the verdict before it speaks and by the ladder after — the two are
        // 90 lines apart and a second copy is a second answer to one policy question (S81/S101/S102).
        val chain = listOf(
            Rung(kind = RungKind.COUNTRY, name = "Canada", matchKey = "ca", servesClues = true),
            Rung(kind = RungKind.TOWN, name = "Gaspé", matchKey = null, servesClues = true),
        )
        assertTrue(endsTheGame(chain, fromRung = 1, spentAfter = GUESSES_PER_RUNG))
        // Budget spent, but there is still a rung to drop to — that is reveal-and-advance, not an end.
        assertFalse(endsTheGame(chain, fromRung = 0, spentAfter = GUESSES_PER_RUNG))
        // Last rung, budget left.
        assertFalse(endsTheGame(chain, fromRung = 1, spentAfter = GUESSES_PER_RUNG - 1))
    }
}
