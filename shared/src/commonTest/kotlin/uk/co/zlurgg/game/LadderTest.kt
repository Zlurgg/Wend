package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import uk.co.zlurgg.narrator.BonsaiPrompts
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

    // ── failure altitude ─────────────────────────────────────────────────────────────────────────

    private val usChain = buildChain(geo("us", "Texas"), "United States", usa, "Marfa")

    @Test
    fun `the verdict prompt never tells the model the country is wrong when it is not`() {
        val frozen = GuessResult(9_000.0, DistanceBand.FROZEN)
        // S123 — the ladder state is stated categorically and the wording moved with it. What is
        // pinned is the CLAIM: has the country been found, or not.
        assertTrue("have not found the country" in buildVerdictUserMessage(frozen, RungKind.COUNTRY))
        assertTrue("have the country" in buildVerdictUserMessage(frozen, RungKind.REGION))
        assertTrue("have the country" in buildVerdictUserMessage(frozen, RungKind.TOWN))
        assertFalse("have the country" in buildVerdictUserMessage(frozen, RungKind.COUNTRY))
        // The world-scale term goes with it — "the other side of the world" is nonsense for a pin
        // the player has already placed inside the right country.
        assertTrue("other side of the world" in buildVerdictUserMessage(frozen, RungKind.COUNTRY))
        assertFalse("other side of the world" in buildVerdictUserMessage(frozen, RungKind.TOWN))
    }

    @Test
    fun `the verdict prompt calls a wrong-country pin wrong-country whatever rung was reached`() {
        // The exact S94 line under test: "You're a long way off, but still in the right place" was
        // produced by handing the model TOWN for a pin in another country.
        val result = GuessResult(300.0, DistanceBand.WARM)
        val altitude = failureAltitude(usChain, geo("ca", "Alberta"))
        val msg = buildVerdictUserMessage(result, usChain[altitude].kind)
        assertTrue("have not found the country" in msg, msg)
        assertFalse("have the country" in msg, msg)
        // S123 — and the word that produced "Oh, you're right" is not in the message at all.
        assertFalse("right" in msg, msg)
    }

    @Test
    fun `the script reproduces its old absolute distances at a USA-sized span`() {
        // The fractions were calibrated to leave US games — 5 of the S95 batch's 10 — playing exactly
        // the script they played before, so the two batches stay comparable on everything else.
        val far = scriptedMidRangeKm(0.19, unitSpanKm = 3_135.0, bullseyeKm = 25.0)
        val near = scriptedMidRangeKm(0.064, unitSpanKm = 3_135.0, bullseyeKm = 25.0)
        assertEquals(600.0, far, 15.0)
        assertEquals(200.0, near, 15.0)
    }

    @Test
    fun `the script shrinks to a small country instead of thrashing against the refusal cap`() {
        // Vianden: Luxembourg is 2,586 km², so the unit is 51 km wide and a 600 km guess can never
        // land inside it. 2 of 10 S95 games ended GAVE_UP at the 14-refusal cap for exactly this.
        val span = sqrtOf(luxembourg)
        val far = scriptedMidRangeKm(0.19, unitSpanKm = span, bullseyeKm = bullseyeRadiusKm(luxembourg))
        assertTrue(far < span, "a scripted guess must be able to land inside the unit: $far vs $span")
    }

    @Test
    fun `a scripted guess is never inside the bullseye or the batch manufactures its own win`() {
        // S95's contaminated batch is the worked example: a carried-over shrink turned Singapore's
        // town guess into 12 km, it bullseyed instantly, and the run reported 7 wins and a median of 5.
        for (area in listOf(luxembourg, 465.0, 719.0, france, usa)) {
            val bullseye = bullseyeRadiusKm(area)
            for (fraction in listOf(0.19, 0.064)) {
                val km = scriptedMidRangeKm(fraction, unitSpanKm = sqrtOf(area), bullseyeKm = bullseye)
                assertTrue(km > bullseye, "area=$area fraction=$fraction gave $km vs bullseye $bullseye")
            }
        }
    }

    @Test
    fun `with nothing established the script keeps its absolute distances`() {
        assertEquals(600.0, scriptedMidRangeKm(0.19, unitSpanKm = null, bullseyeKm = 25.0), 15.0)
        assertEquals(600.0, scriptedMidRangeKm(0.19, unitSpanKm = 0.0, bullseyeKm = 25.0), 15.0)
    }

    // ── S106: the scripted miss is AIMED at the established unit ────────────────────────────────

    /** Iowa, roughly: centre near Ames, and an answer out at Davenport on the eastern border. */
    private val iowaCentre = GeoPoint(41.9216734, -93.3122705)
    private val davLat = 41.5236
    private val davLng = -90.5776
    private fun iowa(centre: GeoPoint? = iowaCentre) =
        Rung(kind = RungKind.REGION, name = "Iowa", matchKey = "iowa", centre = centre, spanKm = 536.7)

    /**
     * The user's ask, and the geometry behind the S106 refusals. Davenport sits on Iowa's EASTERN
     * border, so the old fan — a bearing that knows nothing about where the unit is — sent roughly
     * half its misses into Illinois. Aiming at the centre sends them west, into Iowa.
     */
    @Test
    fun `a scripted miss is aimed at the unit not at an arbitrary bearing`() {
        val toCentre = bearingDegrees(davLat, davLng, iowaCentre.lat, iowaCentre.lng)
        for (spin in 0..8) {
            val pin = scriptedMissInside(davLat, davLng, iowa(), desiredKm = 120.0, bullseyeKm = 25.0, spin = spin, rotation = 0)
            val actual = bearingDegrees(davLat, davLng, pin.lat, pin.lng)
            val off = kotlin.math.abs(((actual - toCentre + 540.0) % 360.0) - 180.0)
            assertTrue(off <= 40.0, "spin=$spin aimed $off° off the unit's centre")
        }
    }

    /** And it fans, or every miss at a rung would be collinear and the bands would never spread. */
    @Test
    fun `successive misses are not collinear`() {
        val bearings = (0..4).map { spin ->
            val pin = scriptedMissInside(davLat, davLng, iowa(), 120.0, bullseyeKm = 25.0, spin = spin, rotation = 0)
            bearingDegrees(davLat, davLng, pin.lat, pin.lng)
        }
        assertEquals(5, bearings.toSet().size, "the spread collapsed: $bearings")
    }

    /**
     * Aiming shortens the distance, and **that is where a manufactured win would come from** — the
     * same hazard [scriptedMidRangeKm] is floored against, arriving by a new route. S95's
     * contaminated batch reported 7 wins on a shrink nobody had noticed.
     */
    @Test
    fun `aiming at the centre never manufactures a bullseye`() {
        // An answer sitting almost ON the centre is the degenerate case: there is no room to travel
        // toward it, so the floor rather than the aim has to decide.
        val onCentre = GeoPoint(iowaCentre.lat + 0.01, iowaCentre.lng + 0.01)
        for (spin in 0..5) {
            for (desired in listOf(5.0, 60.0, 400.0)) {
                val pin = scriptedMissInside(onCentre.lat, onCentre.lng, iowa(), desired, bullseyeKm = 25.0, spin = spin, rotation = 0)
                val km = haversineKm(onCentre.lat, onCentre.lng, pin.lat, pin.lng)
                assertTrue(km > 25.0, "desired=$desired spin=$spin landed $km km out, inside the bullseye")
            }
        }
    }

    /** It never overshoots the centre when it does not have to — that is what keeps it inside. */
    @Test
    fun `it does not travel further than the centre when the centre is far enough out`() {
        val centreKm = haversineKm(davLat, davLng, iowaCentre.lat, iowaCentre.lng)
        val pin = scriptedMissInside(davLat, davLng, iowa(), desiredKm = 5_000.0, bullseyeKm = 25.0, spin = 0, rotation = 0)
        val km = haversineKm(davLat, davLng, pin.lat, pin.lng)
        assertTrue(km <= centreKm + 1.0, "travelled $km km against a centre $centreKm km away")
    }

    /** A rung with no usable centre — S106's `unframed` Iwakuni — falls back to the old fan exactly. */
    @Test
    fun `with no centre it is the old behaviour`() {
        val pin = scriptedMissInside(davLat, davLng, iowa(centre = null), desiredKm = 120.0, bullseyeKm = 25.0, spin = 3, rotation = 0)
        val expected = destinationPoint(davLat, davLng, (67.0 * 3) % 360.0, 120.0)
        assertEquals(expected.lat, pin.lat, 1e-9)
        assertEquals(expected.lng, pin.lng, 1e-9)
        assertEquals(pin.lat, scriptedMissInside(davLat, davLng, null, 120.0, 25.0, 3, 0).lat, 1e-9)
    }

    private fun sqrtOf(areaKm2: Double) = kotlin.math.sqrt(areaKm2)

    // ── S123, the two surfaces the playtest called wrong ─────────────────────────────────────────

    @Test
    fun `the verdict prompt never hands the model a temperature word`() {
        // The played verdicts riffed on the metaphor as literal weather — "Cold is cold. You're way
        // off.", "that's quite the contrast to the warmth I've been experiencing", "it's a bit too
        // warm for the spot I'm in" — because the message ended "React to that warmth." and named
        // the band. The magnitude stays (S77 measured that stripping it collapses every band to
        // "far off"); only the vocabulary goes.
        // S123, second pass — "right" joins the list. A pin in France against Switzerland banded
        // WARM, so the message said both "wrong country" and "the right corner of the world", and
        // the model picked the compliment: "Oh, you're right." Nothing approving may be in here.
        val banned = listOf(
            "WARM", "COLD", "FROZEN", "HOT", "LUKEWARM", "BULLSEYE", "warmth", "warm",
            "right", "correct", "well done", "good guess",
        )
        for (band in DistanceBand.entries) {
            for (rung in listOf(null, RungKind.COUNTRY, RungKind.REGION, RungKind.TOWN)) {
                val msg = buildVerdictUserMessage(GuessResult(distanceKm = 1.0, band = band), rung)
                for (word in banned) {
                    assertFalse(msg.contains(word), "'$word' fed for $band at $rung: $msg")
                }
            }
        }
    }

    @Test
    fun `the verdict prompt still separates near from far`() {
        // The negative above is only safe while the message still CARRIES magnitude — otherwise it
        // reproduces the S77 collapse it exists to avoid. Every band must read differently.
        val lines = DistanceBand.entries.map {
            buildVerdictUserMessage(GuessResult(distanceKm = 1.0, band = it), RungKind.COUNTRY)
        }
        assertEquals(lines.size, lines.toSet().size, "two bands fed the model the same sentence")
    }

    @Test
    fun `the win line does not claim a precision the win did not have`() {
        // Four played wins at 14-18 km were all told "that's exactly where I went".
        val exact = buildWinMessage(GuessResult(distanceKm = 2.0, band = DistanceBand.BULLSEYE))
        assertTrue(exact.contains("exactly where I went"), "on the nose is still on the nose")

        val loose = buildWinMessage(GuessResult(distanceKm = 18.0, band = DistanceBand.BULLSEYE))
        assertFalse(loose.contains("exactly"), "18 km is a win, not an exact one")
        assertTrue(loose.contains("within"), "say how close it actually was")

        // A landmark win says what was found. The game is over, so naming it gives nothing away —
        // and it is the only line that tells the player what they actually got right.
        val lm = buildWinMessage(
            GuessResult(
                distanceKm = 14.0, band = DistanceBand.BULLSEYE,
                landmark = Landmark("Parc Merveilleux", 49.5, 6.1), landmarkKm = 10.6,
            ),
        )
        assertTrue(lm.contains("Parc Merveilleux"), "name what they found: $lm")
        assertFalse(lm.contains("exactly"), "they found the landmark, not the spot")
    }

    @Test
    fun `a verdict the model wrapped in quotes is unwrapped for display`() {
        // Played, and inside the bubble's own quotation styling: the model read the task as "report
        // a line of dialogue" rather than "speak".
        assertEquals("Oh, that's interesting.", unquote("\"Oh, that's interesting.\""))
        assertEquals("Not too far off.", unquote("\u201CNot too far off.\u201D"))
        // Untouched: no wrap, and a quotation INSIDE a line we did not write.
        assertEquals("Cold is cold.", unquote("Cold is cold."))
        val dialogue = "\"Over there,\" he said, \"past the bridge.\""
        assertEquals(dialogue, unquote(dialogue))
    }

    @Test
    fun `the opener photo slot varies across games and never within one`() {
        // It was pinned after paragraph 1, so every opener in a session broke in the same place.
        // Stable per anchor is the requirement, not randomness: the projection re-runs on every
        // state change, and a random slot would move the photo mid-game.
        repeat(3) { assertEquals(photoSlotFor("Fox Glacier", 3), photoSlotFor("Fox Glacier", 3)) }
        val slots = listOf("Fox Glacier", "Ko Kret", "Rome/Old Rome", "Thimphu", "Land of the Red Rocks")
            .map { photoSlotFor(it, 3) }
        assertTrue(slots.toSet().size > 1, "every anchor landed on the same slot: $slots")
        for (s in slots) assertTrue(s in 0..2, "slot $s is outside the paragraph list")
        // A one-paragraph opener has exactly one place to put it.
        assertEquals(0, photoSlotFor("Fox Glacier", 1))
        assertEquals(0, photoSlotFor("Fox Glacier", 0))
    }

    @Test
    fun `a verdict that calls a wrong guess right is refused`() {
        // Played twice in one session, both at the country rung with a wrong country:
        // "Oh, you're right. I'm glad you guessed the right corner of the world." (France vs
        // Switzerland, 416 km) and "Oh, you're right. You're just a little bit off." (Finland vs
        // Norway, 1,336 km). Telling a player they have it when they have not is a false statement
        // about the state of the game, not a matter of taste — so it is refused like a leak.
        assertTrue(affirmsWrongGuess("Oh, you're right. I'm glad you guessed the right corner."))
        assertTrue(affirmsWrongGuess("Ah, yes, that's quite right."))
        assertTrue(affirmsWrongGuess("Spot on!"))
        assertTrue(affirmsWrongGuess("You've got it."))

        // Negation-aware: the same words, the opposite claim.
        assertFalse(affirmsWrongGuess("That's not quite right, but you're getting closer."))
        assertFalse(affirmsWrongGuess("You aren't right about that one."))
        assertFalse(affirmsWrongGuess("Nowhere near right, I'm afraid."))

        // And it does not fire on an ordinary miss, which is what keeps it a rail rather than a
        // taste filter quietly replacing good verdicts with the fallback.
        assertFalse(affirmsWrongGuess("A long way off — try further north."))
        assertFalse(affirmsWrongGuess("You're a continent away from me."))
    }

    @Test
    fun `a guardrail refusal is not served as Pip`() {
        // 4 of 59 verdicts in the S123 confirming batch, including one that left the persona
        // altogether: "Oh, I'm sorry, but I'm afraid I can't help you with that. I'm just a bot..."
        assertTrue(refusedByGuardrail("I'm sorry, but I'm afraid I can't help you with that."))
        assertTrue(refusedByGuardrail("I'm sorry, but I'm unable to help you with that."))
        assertTrue(refusedByGuardrail("Oh, I'm sorry. I'm just a bot, and I don't have opinions."))
        assertTrue(refusedByGuardrail("As an AI, I cannot speculate about that."))
        // The one that survived the first version of this rail, on the confirming batch: the frame
        // was right and the OBJECT was enumerated, so a different object walked straight through.
        assertTrue(refusedByGuardrail("I'm sorry, but I cannot help you with this request."))
        assertTrue(refusedByGuardrail("Sorry, I'm not able to answer that."))

        // Keyed on the refusal FRAME, not on an apology — Pip is allowed to be sorry about a bad
        // guess, and refusing that would throw good verdicts away for nothing.
        assertFalse(refusedByGuardrail("I'm sorry to say you are a very long way off."))
        assertFalse(refusedByGuardrail("Sorry — not even the right continent."))
    }

    @Test
    fun `the verdict system prompt no longer promises a band it is not sent`() {
        val sys = BonsaiPrompts.VERDICT_SYSTEM_V7
        // The user message stopped naming a band; a system prompt still saying one arrives is a
        // false claim about the model's own input, and the batch produced "Getting warm" from it.
        for (word in listOf("freezing", "lukewarm", "warm", "hot", "cold")) {
            assertFalse(sys.lowercase().contains(word), "'$word' is still promised: $sys")
        }
        // It must not assert the COUNTRY is wrong — that is false for a player hunting the town,
        // which is the S94 bug sitting in the system prompt the whole time.
        assertFalse(sys.contains("which country you went to"), sys)
        // And the clauses the batch showed are still needed, kept even though under-powered alone.
        assertTrue(sys.contains("Never agree that the guess is right"))
        assertTrue(sys.contains("never a number, never a direction"))
        assertTrue(sys.contains("You know exactly where you are"), "Pip does not doubt where he went")
    }

    // ── S124 — the last guess has to say so ─────────────────────────────────────────────────────

    @Test
    fun `the last guess is told the game is over`() {
        // Played, twice in four games: Gaspé ended on "So warm! You're almost right on me." and Amed
        // on "It's a bit further north than you thought" — directions for a guess that can never
        // happen. The model was never told it was the final one, because `spentAfter` was computed
        // AFTER this message had been generated and shown.
        // `isCorrect` is derived from the band, so HOT is already a miss.
        val result = GuessResult(distanceKm = 118.0, band = DistanceBand.HOT)
        val ongoing = buildVerdictUserMessage(result, RungKind.TOWN, lastGuess = false)
        val ending = buildVerdictUserMessage(result, RungKind.TOWN, lastGuess = true)

        assertTrue(ending.contains("last guess"), "the model was not told this was the last guess")
        assertTrue(ending.contains("The game is over."), "the model was not told the game had ended")
        assertFalse(ongoing.contains("last guess"), "an ordinary miss was told the game was over")

        // The S123 shape is preserved: the ladder fact leads and the ending is one more flat
        // declarative beside it, not a hedge bolted onto the task line.
        assertTrue(ending.startsWith("They have the country."), "the ladder must still lead")
        assertTrue(ending.endsWith("Tell them, in your own voice, in one or two sentences."))
    }

    @Test
    fun `an ordinary miss is byte-identical to what it always was`() {
        // The default argument is the shipping path for every guess but the last, so this pins that
        // 154 of every 155 verdicts are untouched by the fix.
        for (band in DistanceBand.entries) {
            val r = GuessResult(distanceKm = 500.0, band = band)
            for (rung in listOf(null, RungKind.COUNTRY, RungKind.REGION, RungKind.TOWN)) {
                assertEquals(
                    buildVerdictUserMessage(r, rung),
                    buildVerdictUserMessage(r, rung, lastGuess = false),
                )
            }
        }
    }
}
