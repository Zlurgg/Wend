package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.AnchorPicker
import uk.co.zlurgg.harness.GeoBounds
import uk.co.zlurgg.harness.GeoLookup
import uk.co.zlurgg.harness.ReverseGeocoder
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.MASK_BLOCK
import kotlin.test.assertNotNull
import uk.co.zlurgg.harness.ItineraryContext
import uk.co.zlurgg.harness.MenuFetch
import uk.co.zlurgg.harness.MenuFetchSource
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.PlaceContext
import uk.co.zlurgg.harness.MediaStatement
import uk.co.zlurgg.harness.UnitImage
import uk.co.zlurgg.harness.itemImageOf
import uk.co.zlurgg.harness.UpperRungMaterial
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.narrator.NarratorResult
import uk.co.zlurgg.narrator.PlaceNarrator
import kotlinx.coroutines.delay
import kotlinx.serialization.builtins.ListSerializer

/**
 * S97 — the opener names Alpha/Beta/Gamma and nothing else, so [FIXTURE_UNNAMED] is exactly the clue
 * pool. Both halves are load-bearing: the named three clear the opener's viability gate
 * (`namedFedItems >= 2`), and the unnamed three are what S57's dedup-by-output leaves behind.
 */
private const val FIXTURE_OPENER_TEXT = "I ate at Alpha. I walked to Beta. I sat at Gamma."

/**
 * S123 — the same opener, naming the ANCHOR as well.
 *
 * The opener leak gate retries once and then ships the leak regardless (*an opener cannot be
 * silent*), so this is the fail-open path reaching a player surface — the one the mask exists to
 * cover, and the one §3 of the S123 kickoff asks a playtest to judge.
 */
private const val FIXTURE_OPENER_LEAKING = "I ate at Alpha. I walked to Beta. I sat at Gamma in Paris."

/** What the opener names, in order — subtracted from the clue pool by `buildTownCluePool`. */
private val FIXTURE_NAMED_IN_OPENER = listOf("Alpha", "Beta", "Gamma")

/** What it does not, in order — the pool the town rung's three clues draw down, one each. */
private val FIXTURE_UNNAMED = listOf("Delta", "Epsilon", "Zeta")

/**
 * S98 — four near-pins, best-first, so the RESERVE is live in the batch.
 *
 * Four rather than three on purpose. The opener is fed first up to `OPENER_MIN_PINS = 3` and only
 * the **surplus** is reserved, so four is the smallest fixture that reserves anything at all: one to
 * the clues, three to the opener. A fixture of three would reserve nothing and the split would be
 * indistinguishable from the split being broken.
 */
private val FIXTURE_PINS = listOf("Pin One", "Pin Two", "Pin Three", "Pin Four")

/** The names in a clue's user message, in the order fed. Mirrors `buildClueUserMessage`. */
private fun fedNames(user: String): List<String> =
    user.lineSequence()
        .filter { it.startsWith("- ") }
        .map { it.removePrefix("- ").substringBefore(" — ").trim() }
        .toList()

/**
 * S94 — the scripted auto-player, driven end to end with fakes.
 *
 * **This test exists because its first real run found a bug that no opener-only batch could have.**
 * [GameSession.runLadderBatch] entered each game with `_state.update { it.copy(phase = ASKING, …) }`,
 * which carried the previous game's `rungIndex`, `guessesAtRung` and `chain` across; `ensureChain`
 * short-circuited on the stale non-empty chain, so **nine of ten games were routed against the first
 * game's rung chain** — Erlangen scored against `United States → California → Point Reyes`, starting
 * at rung 2 with two guesses already spent, and ending after a single guess. The cached answer
 * geocode carried over too.
 *
 * The fix is [GameSession.beginGame], one entry point that assigns a fresh [GameState]. The point of
 * the test is that the *next* entry point cannot reintroduce it silently.
 *
 * It also gives S95–S97 somewhere to test clue generation, rung routing and reveal-and-advance
 * without a device — the ladder's behaviour is currently only observable by playing a real game on
 * real hardware, which is a ~2.5-minute feedback loop.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LadderBatchTest {

    /**
     * How far a country reaches from its own centre in the fake geocode below.
     *
     * Sized against [COUNTRY_OFFSET_KM] so the answer sits well inside its country while the script's
     * scaled mid-range guesses straddle the border — some bearings out, most in. Both halves matter:
     * a border no guess can cross makes the refusal path unreachable, and one every guess crosses
     * makes the game unplayable.
     */
    private val COUNTRY_RADIUS_KM = 320.0

    /**
     * S96 — how far the fake country's CENTRE sits from its answer, due north.
     *
     * The fake used to centre each country on its own answer, and that is the one shape which cannot
     * produce the thing the map constraint exists for: with the answer at the centre, every pin at a
     * given radius is equidistant from the border, so a guess is either always inside or always
     * outside and bearing never matters. Real answers sit wherever they sit — often near a border,
     * which is *why* a mid-range pin crosses out at some bearings and not others.
     *
     * It stopped being a cosmetic inaccuracy at S96. Once the script scales its guesses to the
     * established unit (finding 2), a centred circle makes every scaled guess land inside by
     * construction, the refusal path becomes unreachable, and the test that proves the constraint is
     * wired at all goes quietly vacuous. Offsetting the centre restores it deterministically: the
     * answer is still comfortably inside its own country, and a 141 km pin is outside to the south
     * and inside to the north — which also exercises the script's rotate-before-shrink correction.
     */
    private val COUNTRY_OFFSET_KM = 300.0

    /** Past this from any answer the fake geocode resolves to nothing at all — open water. */
    private val OCEAN_BEYOND_KM = 5_000.0

    /** The deepest chain here is COUNTRY→TOWN, so no game can legitimately spend more than this. */
    private val MAX_REAL_GUESSES = 2 * GUESSES_PER_RUNG

    /** France's P2046 area — under [REGION_RUNG_AREA_KM2], so both chains stay COUNTRY→TOWN. */
    private val FRANCE_KM2 = 551_695.0

    // ── fakes ────────────────────────────────────────────────────────────────────────────────────

    /**
     * Answers instantly; the text is fed enough named items to clear the viability gate.
     *
     * **The verdict ECHOES its user message**, which is what makes the S95 routing observable end to
     * end. What the model is *told* about a guess ("the wrong country" / "roughly the right area") is
     * the half of the fix that a record cannot otherwise show: a recorded `verdict_rung` proves only
     * what we wrote down, not what was actually handed to the narrator, so a test asserting on it
     * would pass on the buggy code — which is the S94 lesson about decorative regression tests.
     * Echoing puts the real prompt in the record.
     */
    private class FakeNarrator(
        /**
         * S123 — the opener the fake writes. Overridable so a test can ship one that NAMES THE
         * ANCHOR: the opener gate retries a leak and then ships it anyway (*an opener cannot be
         * silent*), which is the fail-open path the mask now covers and the one a playtest is asked
         * to judge.
         */
        private val openerText: String = FIXTURE_OPENER_TEXT,
        /**
         * S109 — **case B**: the clue writes about the item without printing its name, which is 8% of
         * recorded town clues and is `namedInOpener` being a string test rather than a defect. Off,
         * the clue names nothing, fails the grounding gate, and is kept as the fallback — which is
         * also the second of the two paths that attach a picture.
         */
        private val namesInClues: Boolean = true,
    ) : PlaceNarrator {
        override val modelName: String = "fake"
        override val backend = "test"
        var openerCalls = 0
        var verdictCalls = 0
        var clueCalls = 0
        override suspend fun opener(system: String, user: String, seed: Int): NarratorResult {
            openerCalls++
            return NarratorResult(openerText, 1, 1.0)
        }
        override suspend fun verdict(system: String, user: String, seed: Int): NarratorResult {
            verdictCalls++
            return NarratorResult(user, 1, 1.0)
        }

        /**
         * S97 — names the FIRST item it was fed, read out of its own user message.
         *
         * The same trick the verdict uses one method up, for the same reason: a clue that returned a
         * fixed string would pass the grounding gate only by luck of which listings were left in the
         * pool, and every assertion about newness would then be about the fixture rather than about
         * `buildTownCluePool`. Reading the fed line back makes the test follow the real pool wherever
         * the subtraction moves it — and it fails loudly if the message ever stops being
         * `- name — description` lines under a heading.
         */
        override suspend fun clue(system: String, user: String, seed: Int): NarratorResult {
            clueCalls++
            // S100 — two message shapes now, and the fake has to know both or the upper rungs get a
            // clue that grounds in nothing and every assertion about them is about the fake. The town
            // feeds `- name — description` bullets; the country and region feed a prose slice under a
            // heading, so there the fake echoes the slice's own opening words.
            fedNames(user).firstOrNull()?.let {
                return if (namesInClues) {
                    NarratorResult("I stopped at $it, and that was that.", 1, 1.0)
                } else {
                    NarratorResult("I stopped somewhere quiet, and that was that.", 1, 1.0)
                }
            }
            val prose = user.lineSequence().drop(1).firstOrNull { it.isNotBlank() }.orEmpty()
            return NarratorResult("It was a day of ${prose.take(60)}", 1, 1.0)
        }
        override fun cancel() = Unit
    }

    private class FakeMenu(
        private val coords: Map<String, JitteredCoord>,
        // S109 — overridable so a test can deal a ONE-item town pool. With only the listings the
        // opener names, `fresh` filters every one of them and the pool is leads-only.
        private val names: List<String> = FIXTURE_NAMED_IN_OPENER + FIXTURE_UNNAMED,
        // S132 — listings WITH coordinates, so a named one becomes a win disc. Off by default: every
        // earlier assertion here was written against a menu that adds no landmark.
        private val located: Boolean = false,
    ) : MenuFetchSource {
        override suspend fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch = MenuFetch.Success(
            // S97 — six listings, not three. Under three the opener named ALL of them, the clue pool
            // was empty in every game, and the clue test passed while asserting nothing about a clue
            // — a clean result on data that could not produce one.
            // S109 — each listing carries a `wikidata` id. It is 24% of the town image channel's
            // supply, has been parsed and recorded since S81, and was read by nothing until this
            // session — so a fixture without it can only ever exercise the pin half.
            menu = names.mapIndexed { i, it ->
                val c = coords.getValue(anchor.label)
                Listing(
                    it, WikiSection.SEE, "a place", wikidata = "Q${it.first().code}",
                    lat = if (located) c.lat + 0.01 * (i + 1) else null,
                    lng = if (located) c.lng else null,
                )
            },
            coord = coords.getValue(anchor.label),
            attempt = 1,
            query = "",
            rawExcerpt = "",
            elementCount = 6,
        )
    }

    private class FixedPicker(private val anchors: List<Anchor>) : AnchorPicker {
        private var i = 0
        override suspend fun pick(avoidLabel: String?): Anchor = anchors[i++ % anchors.size]
    }

    // Two games in two different countries, so a chain leaking from game 1 into game 2 is visible.
    private val paris = Anchor("Paris", 48.8566, 2.3522, 1.0)
    private val tokyo = Anchor("Tokyo", 35.6762, 139.6503, 1.0)
    private val coords = mapOf(
        "Paris" to JitteredCoord(48.8566, 2.3522),
        "Tokyo" to JitteredCoord(35.6762, 139.6503),
    )

    /** Each country's centre — [COUNTRY_OFFSET_KM] due north of its answer, never on top of it. */
    private val countryCentres = coords.mapValues { (_, c) ->
        JitteredCoord(c.lat + COUNTRY_OFFSET_KM / 111.0, c.lng)
    }

    /**
     * A country is everything within [COUNTRY_RADIUS_KM] of its CENTRE; past that you are somewhere
     * else.
     *
     * S95 replaced two hand-drawn lat/lng boxes with a radius, and it is a fidelity improvement
     * rather than a convenience: under the boxes the script's mid-range guesses stayed inside the
     * answer's country by luck of geometry, so the batch never played the case the S94 clean run
     * found on real Nominatim — **a pin in another country while the player stands on a rung below
     * the country**. S96 moved the circle off the answer as well; see [COUNTRY_OFFSET_KM] for why
     * that is the difference between a live refusal path and a vacuous one.
     */
    private suspend fun geocode(lat: Double, lng: Double, zoom: Int): GeoLookup? {
        fun to(c: JitteredCoord) = haversineKm(lat, lng, c.lat, c.lng)
        val nearest = minOf(to(coords.getValue("Paris")), to(coords.getValue("Tokyo")))
        // S95 — the country lookup ([ReverseGeocoder.COUNTRY_ZOOM]) returns a box; the admin-1 one
        // returns a smaller box. Same asymmetry as the real thing, so the camera test can tell which
        // lookup the chain actually used. S96 — and a CENTRE, which is what the camera now uses.
        fun box(c: JitteredCoord, halfDeg: Double) = GeoBounds(
            south = c.lat - halfDeg, north = c.lat + halfDeg,
            west = c.lng - halfDeg, east = c.lng + halfDeg,
        )
        val country = zoom <= ReverseGeocoder.COUNTRY_ZOOM
        val half = if (country) 4.0 else 1.0
        // The country lookup describes the COUNTRY — centred on its own centre, big enough to hold
        // it; the admin-1 lookup describes the admin-1, which here sits on the answer. That asymmetry
        // is the whole reason the chain makes a second, coarser call: framing the admin-1 the moment
        // the player lands the country would hand them the region.
        fun unit(name: String) = (if (country) countryCentres else coords).getValue(name)
        fun centre(name: String) = unit(name).let { uk.co.zlurgg.harness.GeoPoint(it.lat, it.lng) }
        return when {
            to(countryCentres.getValue("Paris")) <= COUNTRY_RADIUS_KM ->
                GeoLookup(
                    label = "France", countryCode = "fr", region = "Île-de-France",
                    bounds = box(unit("Paris"), half), centre = centre("Paris"),
                )
            to(countryCentres.getValue("Tokyo")) <= COUNTRY_RADIUS_KM ->
                GeoLookup(
                    label = "Japan", countryCode = "jp", region = "Tokyo",
                    bounds = box(unit("Tokyo"), half), centre = centre("Tokyo"),
                )
            // Beyond this, open water: Nominatim returns NOTHING, and it is not a rare path — 32 of
            // the S94 clean batch's 65 guesses came back with no country, because the script's opening
            // misses are 12,000 and 8,000 km from a random anchor. A fake that always resolves would
            // hide the whole unlocatable-pin branch.
            // S99 — open water is [GeoLookup.UNRESOLVED], not null. Nominatim ANSWERS for a point in
            // the ocean; it just has no address to give. `null` now means the call itself failed, and
            // a fake that models one as the other is the S96 vacuous-fake lesson repeating: the
            // difference is what drives `lookupAnswerPoint`'s zoom-8 re-ask.
            nearest > OCEAN_BEYOND_KM -> uk.co.zlurgg.harness.GeoLookup.UNRESOLVED
            else -> GeoLookup("Elsewhere", "zz", "Nowhere")
        }
    }

    /**
     * The COUNTRY rung's fetched article, or null for the honest arrow-only degrade.
     *
     * **Every field is deliberately non-default**, including the three that only the RECORD reads
     * ([UpperRungMaterial.leadSection], [UpperRungMaterial.sliceWindow],
     * [UpperRungMaterial.typedForbidden]). Left at their defaults — `""`, `0`, `emptyList()` — a
     * projection that dropped them on the floor would produce a record indistinguishable from a
     * correct one, which is precisely how S102's `typed_forbidden` shipped unverifiable. The forbidden
     * terms are nonsense words absent from [prose] so they exercise the carry without tripping the
     * leak rail on the fake's echo.
     */
    private val FIXTURE_MATERIAL = UpperRungMaterial(
        title = "Fixtureland",
        prose = "the flat bread is eaten with everything and the trains run on the left.",
        sourceChars = 3_000,
        leadSection = "Eat",
        sliceWindow = 2,
        typedForbidden = listOf("Fixtureville", "flooble"),
    )

    /**
     * S108 — a fixture flag, in the shape [uk.co.zlurgg.harness.unitImageOf] produces: `P41`, one
     * surviving candidate, a Commons URL carrying a width.
     */
    private val FIXTURE_FLAG = UnitImage(
        url = "https://commons.wikimedia.org/wiki/Special:FilePath/Flag%20of%20Fixtureland.svg?width=640",
        // S126 — the covered state the bubble actually shows; the sharp `url` is reached on a tap.
        blurUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Flag%20of%20Fixtureland.svg?width=64",
        file = "Flag of Fixtureland.svg",
        property = "P41",
        qid = "Q4242",
        candidates = 1,
    )

    /**
     * S111 — an in-memory [RecordSink] where this was `SessionRecorder(tempDir)`. `SessionRecorder`
     * is the ANDROID implementation and stayed in `androidApp` when the engine moved; the engine
     * only ever needed the interface. It still serialises, so the JSON round-trip this test relied
     * on is exercised exactly as before — just without touching a filesystem.
     */
    private val sink = object : RecordSink {
        val written = mutableListOf<String>()
        private val blobs = mutableMapOf<String, String>()
        override fun write(record: GameSessionRecord): String? {
            written += BatchJson.encodeToString(GameSessionRecord.serializer(), record)
            return record.sessionId
        }
        override fun writeBlob(name: String, text: String): Boolean { blobs[name] = text; return true }
        override fun readBlob(name: String): String? = blobs[name]
    }

    private fun session(
        scope: kotlinx.coroutines.CoroutineScope,
        narrator: PlaceNarrator = FakeNarrator(),
        geocoder: suspend (Double, Double, Int) -> GeoLookup? = ::geocode,
        // S99 — how many sovereign states share the country's official language. 27 (French) is the
        // shared case and gives the COUNTRY rung a pool; 1 is the ~32% of the corpus whose language
        // resolves the country, where the rail forbids it and the rung has nothing to say.
        languageStates: Int = 27,
        // S100 — the COUNTRY rung's fetched article, or null for the honest arrow-only degrade (no
        // article, a disambiguation page, or one under the character floor). Without it every
        // country-rung assertion below is vacuous — the rung is allowed to speak and has nothing to
        // say, which is the S98 blind-instrument failure wearing a fixture's clothes.
        // S100 — what WIKIDATA says this place's country is, against what the geocode says. Null
        // leaves them un-comparable, which is the pre-S100 behaviour and the default here.
        wikidataCountry: String? = null,
        wikidataCountryCode: String? = null,
        upperRungMaterial: UpperRungMaterial? = FIXTURE_MATERIAL,
        // S108 — the unit image for a rung whose ARTICLE did not clear the floor. It is only ever
        // consulted when [upperRungMaterial] is null, exactly as production wires it, so a test that
        // passes both is asserting the precedence rather than the fallback.
        unitImageFor: UnitImage? = null,
        // S109 — the TOWN channel, as a lookup by QID. Null (the default) is the channel OFF, which
        // is what every pre-S109 assertion in this file is written against: no fetch, no image, the
        // town rung serving text exactly as it did.
        itemImages: Map<String, String> = emptyMap(),
        // S109 — a THIN anchor: three pins and no un-named listings, so `dealTownCluePools` deals
        // one item per slice. It is the shape 25% of recorded town clues are dealt, and the only one
        // in which the unnamed case is served at all.
        thinPool: Boolean = false,
        // S123 — the arm under test. BASELINE by default, which is what every assertion in this file
        // predates the arm machinery and is written against.
        armRails: ArmRails = ArmRails.BASELINE,
        // S123 — an explicit menu, and explicit pins, so a test can deal a HANDED NAME THAT EMBEDS
        // THE ANCHOR. That is the one shape in which a *served* clue carries a term the mask covers:
        // `detectLeak` scrubs handed names before scanning (S81), so the clue is never refused, and
        // the block lands on the output anyway. It has to be a PIN rather than a listing, because
        // the town pool deals pins first and the fake names the first item it is fed.
        menuNames: List<String>? = null,
        pinNames: List<String>? = null,
        locatedMenu: Boolean = false,
    ) = GameSession(
        narrator = narrator,
        menuFetchSource = FakeMenu(
            coords,
            menuNames ?: if (thinPool) FIXTURE_NAMED_IN_OPENER else FIXTURE_NAMED_IN_OPENER + FIXTURE_UNNAMED,
            located = locatedMenu,
        ),
        appScope = scope,
        // S95 — a country AREA, so the within-rung band scale is live in the batch. Without it every
        // rung falls back to the global table ([rungSpanKm] returns null on a null area) and the half
        // of the fix that re-scales the band would be untestable here. 551,695 km² is France's, and
        // being under [REGION_RUNG_AREA_KM2] it keeps both chains COUNTRY→TOWN.
        itineraryContext = { _, _ ->
            ItineraryContext(
                // S99 — a SHARED official language, so the COUNTRY rung has a pool and the batch
                // actually plays the new path. French is the honest choice: 27 sovereign states have
                // it as an official language, so `languageIsShared` is true and the leak rail frees
                // it at this rung — which is the whole decision the session turned on. A fixture with
                // `language = null` (what this was) leaves the country rung empty and every
                // country-clue assertion below vacuous.
                PlaceContext(
                    country = wikidataCountry,
                    language = "French",
                    countryAreaKm2 = FRANCE_KM2,
                    languageStates = languageStates,
                    countryCode = wikidataCountryCode,
                ),
                null, null,
                // S98 — best-first, as [NearPinFetcher] returns them. The session's one change to the
                // opener's feed is the split of this list, so a fixture without it could not see it.
                nearPins = (pinNames ?: if (thinPool) FIXTURE_PINS.dropLast(1) else FIXTURE_PINS).mapIndexed { i, label ->
                    NearPin(
                        qid = "Q$i", category = "museum", label = label, title = label,
                        sitelinks = 100 - i, km = 1.0 + i, description = "a landmark with an article",
                    )
                },
            )
        },
        // S94 — a REAL recorder over a temp dir, not a stub. The batch's whole output is the record,
        // so asserting on anything else would test a proxy; this also keeps the serialisation the
        // S95/S96 read depends on covered.
        upperRungMaterial = { upperRungMaterial },
        unitImageFor = { unitImageFor },
        itemImageFor = { item, named ->
            itemImages[item.qid]?.let { file ->
                itemImageOf(item.qid!!, item.name, item.source!!, named) {
                    listOf(MediaStatement(file, "normal", emptySet()))
                }
            }
        },
        recorder = sink,
        anchorPicker = FixedPicker(listOf(paris, tokyo)),
        reverseGeocode = geocoder,
        armRails = armRails,
    )

    // ── S108, the unit image channel ─────────────────────────────────────────────────────────────

    /**
     * The placement rule, asserted where it lives: the per-rung queue is a FIFO, so pushing the image
     * after the text clues **is** "text first, image last".
     *
     * It matters because the flag is the highest-resolution clue in the game — it can resolve the
     * unit outright for a player who knows flags — and the plan's own argument is that such a clue
     * belongs late, at the third guess rather than the first.
     */
    @Test
    fun `the unit image is served AFTER the rung's text clue never in front of it`() = runTest {
        val s = session(this, upperRungMaterial = FIXTURE_MATERIAL.copy(image = FIXTURE_FLAG))
        s.runLadderBatch(count = 1)
        advanceUntilIdle()

        val atCountry = records().single().clueReveals.filter { it.rung == "COUNTRY" && it.served }
        val text = atCountry.indexOfFirst { it.text != null }
        val image = atCountry.indexOfFirst { it.imageUrl != null }
        assertTrue(text >= 0, "the fixture material gives the country rung a text clue: $atCountry")
        assertTrue(image > text, "the image must follow the text clue, not precede it: $atCountry")
    }

    /**
     * **The case the channel was proposed for.** A rung under `MIN_RUNG_SOURCE_CHARS` has no material
     * at all and says nothing today — S100's probe found 5 of 27 admin-1 units in that state, and all
     * four of the identifiable ones have a flag. The image must survive the *absence* of an article,
     * which is why it is a separate map rather than a field on the material.
     */
    @Test
    fun `a rung with NO article still speaks if the unit has a flag`() = runTest {
        val s = session(this, upperRungMaterial = null, unitImageFor = FIXTURE_FLAG)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()

        val served = records().single().clueReveals.filter { it.rung == "COUNTRY" && it.served }
        assertEquals(1, served.size, "the arrow-only rung serves the image and nothing else: $served")
        assertEquals(FIXTURE_FLAG.url, served.single().imageUrl, "the record keeps the SHARP url")
        assertEquals(
            FIXTURE_FLAG.blurUrl, served.single().imageBlurUrl,
            "S126 — and the covered one beside it, because that is what the bubble showed",
        )
        assertNull(served.single().text, "there is no article, so there is nothing to write")
    }

    /**
     * The image spends no article, so it must not close the text channel behind it. The guard is
     * `alreadyServed`'s `text != null` in [GameSession.cluePoolsFor] — without it a rung that reached
     * the image first would go silent for the rest of the game.
     */
    @Test
    fun `the fallback is only consulted when the article failed and the material's own image wins`() =
        runTest {
            val other = FIXTURE_FLAG.copy(file = "Wrong flag.svg", url = "https://example.invalid/wrong")
            val s = session(
                this,
                upperRungMaterial = FIXTURE_MATERIAL.copy(image = FIXTURE_FLAG),
                unitImageFor = other,
            )
            s.runLadderBatch(count = 1)
            advanceUntilIdle()

            val urls = records().single().clueReveals.mapNotNull { it.imageUrl }.distinct()
            assertEquals(
                listOf(FIXTURE_FLAG.url), urls,
                "the material's image rides in free on an entity read that already happened; the " +
                    "fallback costs a resolve and is for the rung that has no article at all",
            )
        }

    /**
     * The record's own row. Every one of these is a read the batch cannot do without: the property is
     * the degrade firing, the candidate count is the pick choosing rather than resolving, the file is
     * *which* flag, and the index is the placement.
     */
    @Test
    fun `the record carries which flag which property how unique the pick was and where it fired`() =
        runTest {
            val s = session(this, upperRungMaterial = FIXTURE_MATERIAL.copy(image = FIXTURE_FLAG))
            s.runLadderBatch(count = 1)
            advanceUntilIdle()

            val row = records().single().clueReveals.single { it.imageUrl != null && it.served }
            assertEquals("Flag of Fixtureland.svg", row.imageFile)
            assertEquals("P41", row.imageProperty)
            assertEquals("Q4242", row.imageQid)
            assertEquals(1, row.imageCandidates)
            assertEquals(1, row.clueIndex, "it is the SECOND clue at the rung, after the text one")
            // The generation fields stay null: a fetched image has no attempts, no duration, no fed
            // slice and nothing for the leak scan to read. A zero in any of them would corrupt the
            // text channel's own averages.
            assertNull(row.durationMs)
            assertNull(row.attempts)
            assertNull(row.fedSlice)
            assertTrue(row.leaked.isEmpty())
        }

    /**
     * A unit with no P41, no P94 and no P237 — *Yunnan* is the corpus's one — must leave the rung
     * exactly as it was rather than queueing an empty bubble.
     */
    @Test
    fun `a unit with no image at all changes nothing`() = runTest {
        val s = session(this, upperRungMaterial = null, unitImageFor = null)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()

        val rows = records().single().clueReveals.filter { it.rung == "COUNTRY" }
        assertTrue(rows.none { it.imageUrl != null }, "nothing to serve, so nothing is queued: $rows")
        assertTrue(rows.none { it.served }, "and the rung stays arrow-only, as it does today: $rows")
    }

    // ── S109, the town image channel ─────────────────────────────────────────────────────────────
    //
    // The fixture pool is `[Pin One, Delta]` at the town rung's first slice, and [FakeNarrator.clue]
    // names the FIRST item it is fed — so "the item the clue named" is `Pin One` (Q0) and "the other
    // fed item" is `Delta`, whose id comes off the listing template. That is the whole of the 5%
    // mismatch case, reproduced deterministically.

    /** The town rung's served rows that carry a picture. */
    private fun townImages() = records().single().clueReveals
        .filter { it.rung == RungKind.TOWN.name && it.served && it.imageUrl != null }

    /**
     * **Case A, and the shape the whole session is for**: the clue is served WITH the picture of the
     * item it named. Shape (a) in the plan — the image rides on the clue rather than instead of it,
     * so it costs no slot and cannot make the rung quieter.
     */
    @Test
    fun `a town clue that named an item is served WITH that item's picture and keeps its words`() =
        runTest {
            val s = session(this, itemImages = mapOf("Q0" to "Pin One from the water.jpg"))
            s.runLadderBatch(count = 1)
            advanceUntilIdle()

            val row = townImages().first()
            assertEquals("Pin One from the water.jpg", row.imageFile)
            assertEquals("Pin One", row.imageItem)
            assertEquals("pin", row.imageSource)
            assertEquals(true, row.imageNamed)
            assertTrue(
                !row.text.isNullOrBlank() && row.text!!.contains("Pin One"),
                "the picture ENRICHES the clue — a row with an image and no text is the words being " +
                    "eaten, which is the one failure this channel can have without any counter seeing " +
                    "it. Got: ${row.text}",
            )
        }

    /**
     * **Case C — the only true mismatch, and the reason the key is NAMED rather than FED.**
     *
     * Keying on the fed item covers 65% of clues and shows the wrong photograph in 15 of 266; keying
     * on the named one covers 50% with none. Here the clue names `Pin One`, which has no picture,
     * while the other item it was dealt does. Serving `Delta`'s photograph beside a sentence about
     * `Pin One` would be a mismatch **we** manufactured, on our own side of the line, that no rail of
     * ours would flag — strictly worse than a confabulation.
     */
    @Test
    fun `a picture of the item the clue passed over is never served`() = runTest {
        val delta = "Q${'D'.code}"
        val s = session(this, itemImages = mapOf(delta to "Delta at dusk.jpg"))
        s.runLadderBatch(count = 1)
        advanceUntilIdle()

        assertTrue(
            townImages().none { it.imageFile == "Delta at dusk.jpg" },
            "the clue named Pin One; only what it named is eligible: ${townImages()}",
        )
    }

    /**
     * **Case B, and the S109 batch's finding.** The rule shipped serving the unnamed case at any pool
     * size, on the plan's argument that *"there is no other item it wrote about instead, so no
     * mismatch is possible"* — **which is true only when there is no other item.**
     *
     * The first batch found it twice in three rows. Figueres was fed a basilica and a typewriter
     * museum, wrote about *"the museum"*, and was served **the basilica**; Oakland was fed San
     * Francisco Bay and a redwood park, wrote about *"the trail … redwood trees"*, and was served
     * **the bay**. The clue names its subject with a common noun, `namedInOpener` scores 0, and the
     * rule reads that as *"about nothing in particular"* — case C arriving through case B's door, on
     * the one rule chosen to close it.
     *
     * This is the fixture's normal pool: two items, one of them the model's subject.
     */
    @Test
    fun `a clue that named nothing and was dealt SEVERAL items gets no picture at all`() = runTest {
        val delta = "Q${'D'.code}"
        val s = session(
            this,
            narrator = FakeNarrator(namesInClues = false),
            itemImages = mapOf("Q0" to "Pin One.jpg", delta to "Delta at dusk.jpg"),
        )
        s.runLadderBatch(count = 1)
        advanceUntilIdle()

        val town = records().single().clueReveals.filter { it.rung == RungKind.TOWN.name && it.served }
        assertTrue(town.isNotEmpty(), "the fixture serves town clues, or this asserts nothing")
        assertTrue(
            town.none { it.imageUrl != null },
            "both fed items have a picture and we cannot say which the clue meant, so neither is " +
                "served: $town",
        )
        assertTrue(town.all { !it.text.isNullOrBlank() }, "and the rung keeps its words: $town")
    }

    /**
     * **…and the one shape where the plan's argument is literally true.** One item dealt, so there is
     * genuinely nothing else the clue could have been about — S99's *"Guten Morgen"* class, where the
     * clue *used* the material without printing its name. Measured over 268 served town clues: 64
     * named nothing and **33 of those (52%) were fed exactly one item**, so this is half the branch,
     * not an edge case.
     *
     * It also exercises the second of [GameSession.withItemImage]'s two call sites, because a clue
     * that names nothing fails the grounding gate and is kept as the fallback.
     */
    @Test
    fun `a clue that named nothing and was dealt ONE item gets that item's picture`() = runTest {
        val s = session(
            this,
            narrator = FakeNarrator(namesInClues = false),
            itemImages = mapOf("Q0" to "Pin One.jpg"),
            thinPool = true,
        )
        s.runLadderBatch(count = 1)
        advanceUntilIdle()

        val row = townImages().firstOrNull()
        assertEquals("Pin One.jpg", row?.imageFile, "one item dealt ⇒ no mismatch is POSSIBLE")
        assertEquals(false, row?.imageNamed, "case B, recorded as case B rather than as case A")
        assertEquals(0, row?.named, "the grounding gate's own count agrees: it named nothing")
    }

    /**
     * **The 20% with nothing**, which is the common case the plan refuses to design a fallback for:
     * the rung serves its text clue exactly as it does today. No fallback to the town's lead
     * photograph — that image is already in the opener, and showing it twice is not a clue.
     */
    @Test
    fun `an item with no picture leaves the town rung exactly as it is`() = runTest {
        val s = session(this, itemImages = emptyMap())
        s.runLadderBatch(count = 1)
        advanceUntilIdle()

        val town = records().single().clueReveals.filter { it.rung == RungKind.TOWN.name && it.served }
        assertTrue(town.isNotEmpty(), "the fixture serves town clues, or this asserts nothing")
        assertTrue(town.none { it.imageUrl != null }, "nothing to serve, so nothing is attached: $town")
        assertTrue(town.all { !it.text.isNullOrBlank() }, "and the words are untouched: $town")
    }

    /**
     * The record's own row, and the two URLs on it. **Both**, because *"does the blurred state read
     * as a clue"* is a pre-registered read row and a record holding only the sharp bytes cannot say
     * what the player was actually shown.
     */
    @Test
    fun `the record carries the blurred url the bubble showed and the sharp one behind it`() =
        runTest {
            val s = session(this, itemImages = mapOf("Q0" to "Pin One from the water.jpg"))
            s.runLadderBatch(count = 1)
            advanceUntilIdle()

            val row = townImages().first()
            assertTrue(row.imageBlurUrl!!.endsWith("width=40"), row.imageBlurUrl!!)
            assertTrue(row.imageUrl!!.endsWith("width=640"), row.imageUrl!!)
            assertEquals("P18", row.imageProperty, "the channel discriminator: P41/P94/P158 is the unit's")
            assertEquals("Q0", row.imageQid)
            assertEquals(1, row.imageCandidates)
        }

    /**
     * Nobody tapped, because a batch has no player. Stated as an assertion rather than left implicit
     * — the S98 rule that a pre-registered check nobody can compute is not a check applies to the two
     * rows of this channel's read that need a human, and a batch reporting an empty list here is the
     * honest answer rather than a null result.
     */
    @Test
    fun `a batch records no reveals because there is nobody to tap`() = runTest {
        val s = session(this, itemImages = mapOf("Q0" to "Pin One from the water.jpg"))
        s.runLadderBatch(count = 1)
        advanceUntilIdle()

        assertTrue(records().single().imageReveals.isEmpty())
    }

    /** The written records, oldest first. */
    private fun records(): List<GameSessionRecord> =
        sink.written
            .map { BatchJson.decodeFromString(GameSessionRecord.serializer(), it) }
            .sortedBy { it.sessionId }

    // ── the regression ───────────────────────────────────────────────────────────────────────────

    @Test
    fun `every game in a ladder batch is played in full not truncated by the last one's counter`() =
        runTest {
            val s = session(this)
            s.runLadderBatch(count = 2)
            advanceUntilIdle()

            assertEquals(Phase.BATCH_DONE, s.state.value.phase)
            val recs = records()
            assertEquals(2, recs.size, "expected a record per game")
            // THE assertion. Under the bug, game 2 inherited `guessesAtRung = 2` from game 1 and
            // ended after a SINGLE guess; a real game spends at least the three that exhaust rung 0.
            recs.forEach { r ->
                assertTrue(
                    r.guesses.size >= 3,
                    "${r.anchorLabel} played only ${r.guesses.size} guess(es) — the ladder did not reset",
                )
            }
        }

    @Test
    fun `every game starts at the top rung`() = runTest {
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            assertEquals(
                0, r.guesses.first().rungIndex,
                "${r.anchorLabel} began at rung ${r.guesses.first().rungIndex}, not the top",
            )
        }
    }

    @Test
    fun `each game routes against its OWN chain not the previous game's`() = runTest {
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        val recs = records()
        // The town rung IS the answer, so a chain belonging to another game is unmistakable: under
        // the bug Tokyo was scored against `United States -> California -> Point Reyes`.
        recs.forEach { r ->
            assertTrue(r.ladder.isNotEmpty(), "${r.anchorLabel} resolved no chain")
            assertEquals(
                r.anchorLabel, r.ladder.last().name,
                "${r.anchorLabel} was routed against ${r.ladder.joinToString("->") { it.name }}",
            )
        }
        assertEquals(listOf("France", "Japan"), recs.map { it.ladder.first().name })
    }

    @Test
    fun `the answer geocode is re-resolved per game not cached across them`() = runTest {
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        // Same failure as the chain, one layer down: `answerLookup`/`answerResolved` are session
        // fields, so without the reset game 2's answer was still game 1's.
        val countries = records().map { r -> r.ladder.first().name }
        assertEquals(countries.toSet().size, countries.size, "both games resolved the same country")
    }

    // ── the paths the device run could not reach ─────────────────────────────────────────────────

    @Test
    fun `the scripted ladder covers BOTH ways down — conceded and earned`() = runTest {
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        val recs = records()
        // Three guesses spent at one rung with nothing earned IS reveal-and-advance; it is
        // recorded as `guesses_at_rung == 3` with no `advanced_to_rung`.
        val conceded = recs.filter { r ->
            r.guesses.any { it.guessesAtRung == GUESSES_PER_RUNG && it.advancedToRung == null }
        }
        val earned = recs.filter { r -> r.guesses.any { it.advancedToRung != null } }
        // S95 — this used to demand reveal-and-advance in EVERY game, which is what a script that
        // only ever guessed far produces: the S94 batch conceded 12 rungs and earned 2, so the path
        // a real player takes was the one it least exercised. Both paths now appear in one batch.
        assertTrue(
            conceded.isNotEmpty(),
            "no game exhausted a rung: " + recs.joinToString { r ->
                "${r.anchorLabel}[${r.guesses.joinToString("|") { "${it.rung}@${it.guessesAtRung}" }}]"
            },
        )
        assertTrue(
            earned.isNotEmpty(),
            "no game EARNED a rung — the batch only tests the conceded path: " + recs.joinToString { r ->
                "${r.anchorLabel}[${r.guesses.joinToString("|") { "${it.rung}→${it.advancedToRung}" }}]"
            },
        )
    }

    @Test
    fun `an earned advance does not accidentally win by landing on the answer`() = runTest {
        // [EARNED_MISS_KM] has to clear the 25 km bullseye or the earning game ends on the guess that
        // was meant to start it, and the batch quietly loses the depth it exists to reach.
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            val earnedWin = r.guesses.firstOrNull { it.advancedToRung != null && it.matched }
            assertEquals(null, earnedWin, "${r.anchorLabel}: the earning guess was a bullseye")
        }
    }

    @Test
    fun `every game reaches a real ending never GAVE_UP from running out of script`() = runTest {
        val s = session(this)
        s.runLadderBatch(count = 4)
        advanceUntilIdle()
        val outcomes = records().map { it.outcome }
        assertTrue(
            outcomes.none { it == GameOutcome.GAVE_UP },
            "a GAVE_UP means the script ended before the game did: $outcomes",
        )
        // Odd games bullseye, even games run out — one batch covers both endings.
        assertTrue(GameOutcome.GUESSED_CORRECTLY in outcomes, "no game ended on a win: $outcomes")
        assertTrue(GameOutcome.OUT_OF_GUESSES in outcomes, "no game ran out of guesses: $outcomes")
    }

    // ── S95: the counter follows the player, the description follows the guess ───────────────────

    /** Every guess whose pin landed outside the answer's country, across the batch. */
    private fun List<GameSessionRecord>.wrongCountryGuesses() = flatMap { r ->
        val answerCc = r.ladder.firstOrNull { it.kind == RungKind.COUNTRY.name }?.matchKey
        r.guesses.filter { g ->
            answerCc != null && g.guessCountryCode != null && g.guessCountryCode != answerCc
        }.map { r.anchorLabel to it }
    }

    /**
     * S106 — **the script no longer aims outside the established unit** (user), so the assertion
     * inverts a second time.
     *
     * S95 inverted it once: the S94 shape — the player has the country and pins somewhere else — became
     * unreachable as a SCORED guess, so it had to appear in the refusals instead. That made the batch
     * the only thing exercising the refusal path, and it exercised it **by accident**: the scripted
     * bearing was a fan around the answer that knew nothing about where the unit was, so an answer
     * near a border sent roughly half its misses out of the unit and paid a reverse-geocode for each.
     *
     * [scriptedMissInside] aims at the unit instead, and the refusals go to zero — which is the point
     * of the change, so this test now guards THAT. The wiring it used to cover incidentally is covered
     * deliberately by the test below, and the constraint's own logic has ten direct assertions in
     * `LadderTest`. **Nothing was dropped; it moved from accident to intent.**
     */
    @Test
    fun `the script does not aim outside the established unit`() =
        runTest {
            val s = session(this)
            s.runLadderBatch(count = 2)
            advanceUntilIdle()
            val recs = records()

            val refusals = recs.flatMap { r -> r.pinRefusals.map { r.anchorLabel to it } }
            assertTrue(
                refusals.isEmpty(),
                "the script still aimed outside a unit it had established: " +
                    "${refusals.map { "${it.first}→${it.second.guessLabel}" }}",
            )

            // And the constraint is still the authority: nothing wrong-country is SCORED below rung 0.
            recs.forEach { r ->
                val answerCc = r.ladder.firstOrNull { it.kind == RungKind.COUNTRY.name }?.matchKey
                r.guesses.filter { it.guessCountryCode != null && it.guessCountryCode != answerCc }
                    .forEach { g ->
                        assertEquals(
                            0, g.rungIndex,
                            "${r.anchorLabel}: a pin in ${g.guessCountryCode} was SCORED from rung " +
                                "${g.rungIndex} — the constraint should have bounced it",
                        )
                    }
            }

            // The opening far misses are deliberately KEPT (they are pre-establishment, so they cannot
            // be refused) — they are what exhausts rung 0 and what exercises FROZEN and the
            // wrong-country routing. A batch with none of them would be testing a different game.
            assertTrue(
                recs.wrongCountryGuesses().isNotEmpty(),
                "no far guess survived — FROZEN and the wrong-country routing are now unexercised",
            )
        }

    /**
     * S106 — **the refusal path, driven on purpose.** Establish the country, then pin the other one.
     *
     * This is the coverage the batch test above used to provide as a side effect of the script
     * misfiring. Driving it through the same public seam a player uses (`placePin` → `commitGuess`)
     * is strictly better: it does not depend on the script's geometry, so fixing the script cannot
     * quietly make it vacuous — which is exactly what just happened to its predecessor.
     */
    @Test
    fun `a pin outside the established country is refused not scored`() = runTest {
        val s = session(this)
        s.startNewGame()
        advanceUntilIdle()

        // Land the country first, so there is an established unit to be outside of.
        val answer = s.state.value.opener?.anchorLabel ?: error("no opener")
        val elsewhere = if (answer == "Paris") "Tokyo" else "Paris"
        countryCentres.getValue(answer).let { s.placePin(it.lat, it.lng) }
        s.commitGuess()
        advanceUntilIdle()
        assertTrue(s.state.value.rungIndex > 0, "the country was never established, so nothing is outside it")

        val refusalsBefore = s.state.value.pinRefusals
        countryCentres.getValue(elsewhere).let { s.placePin(it.lat, it.lng) }
        val guessesBefore = s.state.value.timeline.filterIsInstance<TimelineEvent.GuessScored>().size
        s.commitGuess()
        advanceUntilIdle()

        assertEquals(refusalsBefore + 1, s.state.value.pinRefusals, "the pin was not refused")
        assertEquals(
            guessesBefore,
            s.state.value.timeline.filterIsInstance<TimelineEvent.GuessScored>().size,
            "a refused pin was also scored — it must cost nothing and report no geometry",
        )
    }

    @Test
    fun `a refused pin costs nothing — no guess spent no distance no band`() = runTest {
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            if (r.pinRefusals.isEmpty()) return@forEach
            // A refusal must leave no GuessRecord behind it. If it did, the player would have an
            // unlimited supply of free distances from outside the country — a worse triangulation
            // exploit than the state the constraint was built to prevent.
            assertEquals(
                r.guesses.size, r.guesses.distinctBy { it.submittedIso to it.text }.size,
                "${r.anchorLabel}: duplicate guess records suggest a refusal was also scored",
            )
            val spent = r.guesses.count()
            assertTrue(
                spent <= MAX_REAL_GUESSES,
                "${r.anchorLabel} spent $spent guesses — refusals are being counted as guesses",
            )
        }
    }

    @Test
    fun `a wrong-country pin is TOLD it is the wrong country however deep the player has got`() =
        runTest {
            val s = session(this)
            s.runLadderBatch(count = 2)
            advanceUntilIdle()
            val wrong = records().wrongCountryGuesses()
            assertTrue(wrong.isNotEmpty(), "the batch played no wrong-country pin at all")
            wrong.forEach { (anchor, g) ->
                assertEquals(
                    RungKind.COUNTRY.name, g.verdictRung,
                    "$anchor: a pin in ${g.guessCountryCode} was voiced at ${g.verdictRung}",
                )
                // The narrator echoes its user message, so this is the prompt the model actually got.
                val verdict = g.verdict.orEmpty()
                assertTrue(
                    "have not found the country" in verdict,
                    "$anchor: a pin in ${g.guessCountryCode} was told \"$verdict\"",
                )
                // S94's exact failure: "You're a long way off, but still in the right place."
                // S123 — and the whole word, because the S123 playtest's failure was the model
                // picking the one approving phrase out of a message that also said "wrong".
                assertFalse(
                    "right" in verdict || "have the country" in verdict,
                    "$anchor: a pin in ${g.guessCountryCode} was described as a near miss — \"$verdict\"",
                )
            }
        }

    @Test
    fun `a wrong-country pin is MEASURED at world scale not against the answer country's span`() =
        runTest {
            val s = session(this)
            s.runLadderBatch(count = 2)
            advanceUntilIdle()
            val wrong = records().wrongCountryGuesses()
            assertTrue(wrong.isNotEmpty(), "the batch played no wrong-country pin at all")
            wrong.forEach { (anchor, g) ->
                // `text` is "pin(lat,lng) BAND NNNkm" — the band the player was shown.
                val parts = g.text.split(" ")
                val band = DistanceBand.valueOf(parts[1])
                val km = parts[2].removeSuffix("km").toDouble()
                assertEquals(
                    DistanceBand.forDistance(km, null), band,
                    "$anchor: ${km.toInt()} km in ${g.guessCountryCode} was graded $band — that is the " +
                        "answer country's scale (span ${kotlin.math.sqrt(FRANCE_KM2).toInt()} km), not the world's",
                )
            }
        }

    @Test
    fun `a guess whose geocode failed is not accused of being in the wrong country`() = runTest {
        // Half the S94 clean batch (32 of 65 guesses) resolved to no country — a pin 12,000 km from a
        // random anchor is usually in water. Routing those on the failure altitude would tell the
        // player "the guess is the wrong country" on no evidence at all.
        val s = session(this, narrator = FakeNarrator())
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        val unknown = records().flatMap { r -> r.guesses.map { r.anchorLabel to it } }
            .filter { (_, g) -> g.guessCountryCode == null && g.verdictRung != null }
        assertTrue(unknown.isNotEmpty(), "the batch never played a guess with a failed geocode")
        unknown.forEach { (anchor, g) ->
            assertEquals(
                g.rung, g.verdictRung,
                "$anchor: an unlocatable pin was voiced at ${g.verdictRung} while the player stood at ${g.rung}",
            )
        }
    }

    @Test
    fun `the guess counter never goes backwards even when the description does`() = runTest {
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        // The other half of the split: a wrong-country guess must not cost a player the country they
        // already earned. Monotonic rung index, whatever any single guess's altitude says.
        records().forEach { r ->
            val rungs = r.guesses.mapNotNull { it.rungIndex }
            assertEquals(
                rungs.sorted(), rungs,
                "${r.anchorLabel} demoted the player: ${rungs.joinToString("→")}",
            )
        }
    }

    // ── S97: the town rung serves CONTENT ────────────────────────────────────────────────────────

    @Test
    fun `the country and town rungs each serve real clues and the region stays silent`() = runTest {
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            val served = r.clueReveals.filter { it.served }
            assertTrue(served.isNotEmpty(), "${r.anchorLabel} served no clue at all")
            // S99 — the country rung serves now, so "an upper rung spoke" is no longer the failure.
            // The failure that replaces it is the REGION rung speaking with no material, and the cap
            // becoming per-rung rather than per-game.
            assertTrue(
                r.clueReveals.none { it.rung == RungKind.REGION.name },
                "the region rung served a clue with no pool: ${r.clueReveals.map { it.rung }}",
            )
            r.clueReveals.groupBy { it.rung }.forEach { (rung, atRung) ->
                assertTrue(
                    atRung.size <= GUESSES_PER_RUNG,
                    "${r.anchorLabel} served ${atRung.size} clues at $rung",
                )
            }
            // S97 — the record carries the clue's TEXT. Until this session it carried a rung, a
            // timestamp and a leak flag, so a batch could prove a clue fired and not what it said —
            // which is the whole read.
            served.forEach { c ->
                assertTrue(
                    !c.text.isNullOrBlank(),
                    "${r.anchorLabel}: a served clue has no text on disk — the read is impossible",
                )
                assertTrue(c.fedItems.isNotEmpty(), "${r.anchorLabel}: a clue recorded no fed pool")
                assertTrue(c.leaked.isEmpty(), "${r.anchorLabel}: a leaking clue was served: ${c.leaked}")
            }
        }
    }

    /**
     * S103 — **everything the rung material knows must reach the record**, not just the prose.
     *
     * Written against the whole projection rather than against one field, because this is the third
     * time the same hole has been dug in one arc: `fed_slice` (S101), `lead_section` (written and not
     * carried for one commit, S101), and now `typed_forbidden` — S102's rail widening fetched the
     * rung's capital and its unshared currency, excised them from the input, added them to the output
     * scan, and left **no trace on disk**, so *did the widening fire* was unanswerable offline and the
     * session's headline fix shipped unverifiable. A record that carries a rung's prose but not the
     * rung's rail is not a record of that generation.
     *
     * The TOWN half is the other assertion, and it is not decoration: these fields must be **null**
     * where the question does not apply, never zero-valued. A reader that cannot tell "no rotation
     * here" from "the rotation did not fire" divides by the wrong denominator, which is the failure
     * S100's `named` count was scoped to avoid.
     */
    @Test
    fun `everything the rung material knows reaches the record not just the prose`() = runTest {
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            val country = r.clueReveals.single { it.rung == RungKind.COUNTRY.name && it.served }
            assertEquals(FIXTURE_MATERIAL.leadSection, country.leadSection, "${r.anchorLabel}: lead")
            assertEquals(FIXTURE_MATERIAL.sliceWindow, country.sliceWindow, "${r.anchorLabel}: window")
            assertEquals(
                FIXTURE_MATERIAL.typedForbidden, country.typedForbidden,
                "${r.anchorLabel}: the rung's typed leak terms never reached the record, so nothing " +
                    "offline can say whether the S102 rail widening fired",
            )
            assertTrue(
                country.fedSlice?.contains(FIXTURE_MATERIAL.prose) == true,
                "${r.anchorLabel}: the fed slice on disk is not the message that was sent",
            )
            r.clueReveals.filter { it.rung == RungKind.TOWN.name && it.served }.forEach { c ->
                assertNull(c.leadSection, "${r.anchorLabel}: the town rung does not rotate")
                assertNull(
                    c.typedForbidden,
                    "${r.anchorLabel}: the town rung has no rung material, so an empty list here " +
                        "would read as 'the widening found nothing' rather than 'not asked'",
                )
                assertTrue(c.fedSlice != null, "${r.anchorLabel}: a town clue recorded no feed")
            }
        }
    }

    @Test
    fun `a country whose article never cleared the floor stays arrow-only town untouched`() = runTest {
        // S100 — the upper rungs' honest degrade: no article, a disambiguation page, or one under
        // [MIN_RUNG_SOURCE_CHARS]. The rung is allowed to speak — the chain says `servesClues` — but
        // it has nothing to say, so it must say nothing AND, the part that is a regression rather
        // than a silence, it must not raise the typing bubble first: `awaitQueuedClue` would then
        // wait for a country clue that is never coming, and its other exit is the whole TOWN prefetch
        // finishing (~45 s on device) before serving nothing.
        val s = session(this, upperRungMaterial = null)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            val country = r.clueReveals.filter { it.rung == RungKind.COUNTRY.name }
            assertTrue(
                country.none { it.served },
                "${r.anchorLabel}: a country clue was served with the language forbidden",
            )
            // The town rung must be entirely unaffected — its material never came from the context.
            val town = r.clueReveals.filter { it.rung == RungKind.TOWN.name && it.served }
            assertTrue(town.isNotEmpty(), "${r.anchorLabel}: the town rung stopped serving")
            town.forEach { c ->
                assertTrue(c.leaked.isEmpty(), "${r.anchorLabel}: a leaking town clue was served")
            }
        }
    }

    @Test
    fun `a clue is grounded in what it was fed on the first attempt`() = runTest {
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            r.clueReveals.filter { it.served }.forEach { c ->
                // The grounding gate ([MIN_CLUE_NAMED]) — a clue that names nothing it was handed is
                // mush or a paraphrase, and a paraphrased place is a FALSE pin (S84).
                // S100 — it is a TOWN-rung gate. Above the town the fed "item" is a source article
                // whose name is the answer, so `named` is not computed at all and a null here is the
                // correct value rather than a miss. Asserting on it across every rung would fail a
                // healthy build — a check scoped to the wrong set, reporting red.
                if (c.rung == RungKind.TOWN.name) {
                    assertTrue(
                        (c.named ?: 0) >= 1,
                        "${r.anchorLabel}: a clue named none of ${c.fedItems} — \"${c.text}\"",
                    )
                } else {
                    assertEquals(
                        null, c.named,
                        "${r.anchorLabel}: an upper rung recorded a naming count it cannot mean",
                    )
                }
                // One generation. This is a failure gate, never best-of-N: a clue that clears the bar
                // first time must not cost a second call.
                assertEquals(
                    1, c.attempts,
                    "${r.anchorLabel}: a passing clue cost ${c.attempts} generations",
                )
            }
        }
    }

    @Test
    fun `the clue pool subtracts the opener AND every clue already served`() = runTest {
        // S57's dedup-by-output, extended tier-to-tier (S93). The opener names Alpha/Beta/Gamma and
        // each clue names the first thing it is fed, so a pool that did not subtract would hand the
        // same item to all three clues and the game would repeat itself.
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            val served = r.clueReveals.filter { it.served }
            served.forEach { c ->
                FIXTURE_NAMED_IN_OPENER.forEach { named ->
                    assertFalse(
                        named in c.fedItems,
                        "${r.anchorLabel}: '$named' was named in the opener and fed to a clue anyway",
                    )
                }
            }
            // Each clue names its pool's head, so successive clues must name different things.
            // S99 — scoped to the TOWN rung, which is the set the deal partitions. The country rung
            // has one fed item and repeats it across its slices on purpose: there is nothing to
            // partition, and a repeat there is a repeat of the only fact we hold rather than the
            // sticky-head failure S98 fixed.
            val spoken = served.filter { it.rung == RungKind.TOWN.name }
                .mapNotNull { c -> c.fedItems.firstOrNull() }
            assertEquals(
                spoken.distinct(), spoken,
                "${r.anchorLabel}: two clues led with the same item — ${spoken.joinToString()}",
            )
        }
    }

    @Test
    fun `a clue that names nothing is retried once and then kept never discarded`() = runTest {
        // The grounding gate's other half. It is a FAILURE gate, so a second failure keeps the first
        // attempt rather than choosing between them — the moment it discarded both it would be
        // ranking candidates, which is the thing `ITINERARY_ATTEMPTS = 1` settled for every surface.
        val ungrounded = object : PlaceNarrator by FakeNarrator() {
            override suspend fun clue(system: String, user: String, seed: Int) =
                NarratorResult("It was the sort of afternoon you get out there.", 1, 1.0)
        }
        val s = session(this, narrator = ungrounded)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        // S100 — the TOWN rung's, because that is where the gate now lives. Above it the fed item is
        // a source article whose name is the answer, so there is nothing a naming count could mean
        // and the retry it drives does not fire.
        val served = records().single().clueReveals.filter { it.served && it.rung == RungKind.TOWN.name }
        assertTrue(served.isNotEmpty(), "a mush clue was dropped rather than kept")
        served.forEach { c ->
            assertEquals(0, c.named, "the gate should have recorded that it named nothing")
            assertEquals(2, c.attempts, "the gate did not spend its one retry")
        }
    }

    @Test
    fun `a clue that leaks the town is refused twice over and the refusal is on disk`() = runTest {
        // The game's one hard invariant ([[feedback-answer-leak-definition]]). At the town rung the
        // player has been told the country and is hunting the town, so a clue that bare-names it ends
        // the game with no play — and unlike the verdict there is no deterministic line to fall back
        // to, so nothing is served at all.
        // It names a fed item as well as the town, so the LEAK rail is the only thing that can stop
        // it — a clue that merely named nothing would be caught by the grounding gate instead, and
        // the test would pass with the leak check deleted.
        val leaky = object : PlaceNarrator by FakeNarrator() {
            override suspend fun clue(system: String, user: String, seed: Int) = NarratorResult(
                "I stopped at ${fedNames(user).firstOrNull() ?: "the place"}, " +
                    "the best thing in Paris, or in Tokyo.",
                1, 1.0,
            )
        }
        val s = session(this, narrator = leaky)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            assertTrue(
                r.clueReveals.none { it.served },
                "${r.anchorLabel}: a clue naming the town outright was served — " +
                    r.clueReveals.mapNotNull { it.text },
            )
            val failed = r.clueReveals.filter { !it.served }
            assertTrue(failed.isNotEmpty(), "${r.anchorLabel}: the drop left no trace on disk")
            assertTrue(
                failed.all { !it.note.isNullOrBlank() },
                "${r.anchorLabel}: a dropped clue recorded no reason",
            )
            // S97 read — and the reason has to name the TERM. Washington, D.C./National Mall dropped
            // its only clue of the first batch and the record could not say whether the refusal was
            // structural (the town IS Washington) or incidental.
            // S99 — scoped to drops that had something to leak. A pool-empty drop legitimately
            // records no term and no pool, and with the country rung serving there are now real ones
            // (a country whose language is unique to it has no material at all).
            failed.filter { it.fedItems.isNotEmpty() }.forEach { c ->
                assertTrue(
                    c.leaked.isNotEmpty(),
                    "${r.anchorLabel}: the drop did not record which term leaked",
                )
            }
        }
    }

    @Test
    fun `a pool with nothing left in it serves nothing and says so`() = runTest {
        // The honest degrade, and the reason it is written down: a rung that silently serves nothing
        // looks exactly like a rung that was never asked (the S96b reader lesson). The opener names
        // every listing here, so `buildTownCluePool` comes back empty.
        val exhaustive = object : PlaceNarrator by FakeNarrator() {
            override suspend fun opener(system: String, user: String, seed: Int) = NarratorResult(
                // S98 — the pins too, reserved ones included. The deal subtracts anything the opener
                // named from BOTH channels, so an opener that exhausted only the menu would leave the
                // reserve standing and the pool would not be empty at all.
                (FIXTURE_NAMED_IN_OPENER + FIXTURE_UNNAMED + FIXTURE_PINS)
                    .joinToString(". ") { "I saw $it" } + ".",
                1, 1.0,
            )
        }
        val s = session(this, narrator = exhaustive)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val r = records().single()
        // S99 — the TOWN rung's rows. The opener here names every listing and pin, so the town's deal
        // comes back empty; the country rung's pool is a typed field the opener cannot exhaust, so it
        // still serves and is not what this degrade is about.
        val town = r.clueReveals.filter { it.rung == RungKind.TOWN.name }
        assertTrue(town.isNotEmpty(), "the empty pool left no trace at all")
        assertTrue(town.none { it.served }, "a clue was served from an empty pool")
        assertTrue(
            town.all { it.note?.contains("pool empty") == true },
            "the drop did not say the pool was empty: ${town.map { it.note }}",
        )
    }

    // ── S127: WHY A CLUE PRODUCED NOTHING USABLE ─────────────────────────────────────────────────
    //
    // Every test below asserts the SPLIT, not just that something was written down. The defect they
    // replace wrote a reason on every drop row — it was simply the same reason for three different
    // failures, so `read_ladder.py` grouped 36 Apple TOWN drops into one bucket with no cause in it
    // (S126). A test that only checked `note != null` passed throughout.

    @Test
    fun `a clue attempt that THREW is recorded as a throw with its type and message`() = runTest {
        // The live hypothesis this instrument exists for: S123 caught this model's guardrail shipping
        // as the persona (*"I'm just a bot"*, 4 of 48), so a refusal arriving as a throwable is the
        // first thing a drop row has to be able to say. The type and the message are what separate it
        // from a context-window error, and both were destroyed at the `catch`.
        val refusing = object : PlaceNarrator by FakeNarrator() {
            override suspend fun clue(system: String, user: String, seed: Int): NarratorResult =
                throw IllegalStateException("guardrail: I can't help with that request")
        }
        val s = session(this, narrator = refusing)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        // `fedItems` non-empty excludes the pool-empty degrade, which never reaches the loop and
        // legitimately has no attempt to describe.
        val dropped = records().single().clueReveals.filter { !it.served && it.fedItems.isNotEmpty() }
        assertTrue(dropped.isNotEmpty(), "a clue that threw on every attempt left no drop row")
        dropped.forEach { c ->
            val outcomes = assertNotNull(c.attemptOutcomes, "${c.rung}: the drop recorded no attempts")
            assertTrue(outcomes.isNotEmpty(), "${c.rung}: an empty attempt log is not a reason")
            assertTrue(
                outcomes.all { it.outcome == ClueAttemptOutcome.THREW },
                "${c.rung}: a throw was recorded as something else: ${outcomes.map { it.outcome }}",
            )
            assertTrue(
                outcomes.all { it.detail?.contains("IllegalStateException") == true },
                "${c.rung}: the throwable's TYPE is gone: ${outcomes.map { it.detail }}",
            )
            assertTrue(
                outcomes.all { it.detail?.contains("can't help with that request") == true },
                "${c.rung}: the throwable's MESSAGE is gone — which is the half that says " +
                    "whether this was the guardrail: ${outcomes.map { it.detail }}",
            )
            val note = assertNotNull(c.note, "${c.rung}: no note")
            assertTrue(note.contains("threw"), "${c.rung}: the note does not say it threw: $note")
            assertFalse(
                note.contains("blank"),
                "${c.rung}: a throw is reported as a blank again — this IS the S126 collapse: $note",
            )
        }
    }

    @Test
    fun `an EMPTY completion and one our own normaliser erased are different rows`() = runTest {
        // The other half of the split, and the reason it is two states rather than one *blank*: an
        // empty completion is the model declining to write, while text that survives generation and
        // dies in `stripMarkdownEmphasis` + `trimToLastSentence` is a decoder or cap problem that we
        // then erase ourselves. Different owners, different fixes, and both were `null` at one `?:`.
        val empty = object : PlaceNarrator by FakeNarrator() {
            override suspend fun clue(system: String, user: String, seed: Int) =
                NarratorResult("", 1, 1.0)
        }
        val s = session(this, narrator = empty)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val emptyDrops = records().single().clueReveals.filter { !it.served && it.fedItems.isNotEmpty() }
        assertTrue(emptyDrops.isNotEmpty(), "an empty completion left no drop row")
        emptyDrops.forEach { c ->
            val outcomes = assertNotNull(c.attemptOutcomes, "${c.rung}: the drop recorded no attempts")
            assertTrue(
                outcomes.all { it.outcome == ClueAttemptOutcome.RETURNED_EMPTY },
                "${c.rung}: an empty completion was recorded as ${outcomes.map { it.outcome }}",
            )
            assertTrue(
                c.note?.contains("returned empty") == true,
                "${c.rung}: the note cannot say the model returned nothing: ${c.note}",
            )
        }

        // `---` is a thematic break: non-blank out of the model, nothing at all after the strip.
        val erased = object : PlaceNarrator by FakeNarrator() {
            override suspend fun clue(system: String, user: String, seed: Int) =
                NarratorResult("---", 1, 1.0)
        }
        val s2 = session(this, narrator = erased)
        s2.runLadderBatch(count = 1)
        advanceUntilIdle()
        val erasedDrops = records().last().clueReveals.filter { !it.served && it.fedItems.isNotEmpty() }
        assertTrue(erasedDrops.isNotEmpty(), "a normalised-away completion left no drop row")
        erasedDrops.forEach { c ->
            val outcomes = assertNotNull(c.attemptOutcomes, "${c.rung}: the drop recorded no attempts")
            assertTrue(
                outcomes.all { it.outcome == ClueAttemptOutcome.BLANK_AFTER_TRIM },
                "${c.rung}: our own erasure was recorded as ${outcomes.map { it.outcome }}",
            )
            // The size the model DID produce, which is what says the completion existed at all.
            assertTrue(
                outcomes.all { it.detail == "3 chars in" },
                "${c.rung}: the raw length is gone: ${outcomes.map { it.detail }}",
            )
            assertTrue(
                c.note?.contains("blank after normalisation") == true,
                "${c.rung}: the note does not distinguish it from an empty completion: ${c.note}",
            )
        }
    }

    @Test
    fun `a leak followed by a blank is NOT reported as every attempt leaking`() = runTest {
        // **The collapse ran in both directions**, and this is the second one. `lastLeaked` was
        // assigned only on a non-blank attempt, so a first attempt that leaked and a second that came
        // back empty was written down as *"every attempt leaked: <terms>"* — attributing the drop to
        // a term the last attempt never produced, and erasing the blank completely. A summary
        // variable cannot describe a mixed pair; the per-attempt log can.
        var call = 0
        val mixed = object : PlaceNarrator by FakeNarrator() {
            override suspend fun clue(system: String, user: String, seed: Int): NarratorResult {
                // Attempt 0 leaks, attempt 1 returns nothing — the same pair at every rung.
                val leak = call++ % 2 == 0
                return if (leak) {
                    NarratorResult(
                        "I stopped at ${fedNames(user).firstOrNull() ?: "the place"}, " +
                            "the best thing in Paris, or in Tokyo.",
                        1, 1.0,
                    )
                } else {
                    NarratorResult("", 1, 1.0)
                }
            }
        }
        val s = session(this, narrator = mixed)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val dropped = records().single().clueReveals.filter { !it.served && it.fedItems.isNotEmpty() }
        assertTrue(dropped.isNotEmpty(), "the mixed pair left no drop row")
        dropped.forEach { c ->
            val outcomes = assertNotNull(c.attemptOutcomes, "${c.rung}: the drop recorded no attempts")
            assertEquals(
                listOf(ClueAttemptOutcome.LEAKED, ClueAttemptOutcome.RETURNED_EMPTY),
                outcomes.map { it.outcome },
                "${c.rung}: the two attempts are not both on disk, in order",
            )
            val note = assertNotNull(c.note, "${c.rung}: no note")
            assertFalse(
                note.startsWith("every attempt"),
                "${c.rung}: a mixed pair is reported as though both attempts did the same thing: $note",
            )
            assertTrue(
                note.contains("leaked") && note.contains("returned_empty"),
                "${c.rung}: the note names neither half of the pair: $note",
            )
            // S97's rule survives the rewrite: the terms are still on the row, and now they are the
            // union across attempts rather than whatever the last non-blank one happened to hold.
            assertTrue(
                c.leaked.isNotEmpty(),
                "${c.rung}: the leaked terms were dropped along with the last-writer variable",
            )
        }
    }

    @Test
    fun `a SERVED clue records what its retry did and not only how many there were`() = runTest {
        // The other side of §2's one read. `attempts` is a count and has never said what the
        // DISCARDED attempt failed on, so S126 had to join that offline to find a retried clue is 3×
        // as likely to be thin. Here the model names nothing it was fed, so the grounding gate fires,
        // the retry fires, and the first non-leaking attempt is served anyway — the gate serving its
        // own reject, which is now legible from the row itself.
        val ungrounded = object : PlaceNarrator by FakeNarrator() {
            override suspend fun clue(system: String, user: String, seed: Int) =
                NarratorResult("It was the sort of afternoon you get out there.", 1, 1.0)
        }
        val s = session(this, narrator = ungrounded)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val town = records().single().clueReveals
            .filter { it.served && it.rung == RungKind.TOWN.name && it.text != null }
        assertTrue(town.isNotEmpty(), "the fallback served nothing to read")
        town.forEach { c ->
            val outcomes = assertNotNull(c.attemptOutcomes, "a served clue recorded no attempt log")
            assertTrue(
                outcomes.all { it.outcome == ClueAttemptOutcome.NAMED_NOTHING },
                "the fallback's own failure is not on disk: ${outcomes.map { it.outcome }}",
            )
            assertEquals(
                outcomes.size, c.attempts,
                "the log and the count disagree about how many attempts ran",
            )
            assertTrue(
                outcomes.all { it.detail == "0/${c.fedItems.size}" },
                "the naming score is gone: ${outcomes.map { it.detail }}",
            )
        }
    }

    @Test
    fun `a clue that passes first time records exactly one SERVED attempt`() = runTest {
        // The control for the row above: with the ordinary fake, nothing fails, so the log has to be
        // one entry and it has to be SERVED. Without this the assertions above would pass on an
        // instrument that appended an outcome to every row regardless of what happened.
        val s = session(this)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val town = records().single().clueReveals
            .filter { it.served && it.rung == RungKind.TOWN.name && it.text != null }
        assertTrue(town.isNotEmpty(), "no town clue was served at all")
        town.forEach { c ->
            assertEquals(
                listOf(ClueAttemptOutcome.SERVED),
                c.attemptOutcomes?.map { it.outcome },
                "a clean first attempt did not record itself as one SERVED attempt",
            )
            assertNull(
                c.attemptOutcomes?.single()?.detail,
                "SERVED says everything there is to say; a detail here is noise",
            )
        }
    }

    @Test
    fun `a pool-empty drop records no attempt log because it ran none`() = runTest {
        // The null-vs-empty distinction this record draws three times already (`typed_forbidden`,
        // `named`, `lead_section`). A `pool empty` drop never reaches the generation loop, so *"it
        // ran and did nothing"* would be a false statement about it.
        val exhaustive = object : PlaceNarrator by FakeNarrator() {
            override suspend fun opener(system: String, user: String, seed: Int) = NarratorResult(
                (FIXTURE_NAMED_IN_OPENER + FIXTURE_UNNAMED + FIXTURE_PINS)
                    .joinToString(". ") { "I saw $it" } + ".",
                1, 1.0,
            )
        }
        val s = session(this, narrator = exhaustive)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val poolEmpty = records().single().clueReveals
            .filter { !it.served && it.note?.contains("pool empty") == true }
        assertTrue(poolEmpty.isNotEmpty(), "the empty pool left no trace at all")
        poolEmpty.forEach { c ->
            assertNull(
                c.attemptOutcomes,
                "a drop that never generated claims an attempt log: ${c.attemptOutcomes}",
            )
        }
    }

    @Test
    fun `a leaked term containing a comma survives onto the drop row whole`() = runTest {
        // The first draft of [ClueAttempt] packed the flagged terms into `detail` with
        // `joinToString()` and split them back out on `", "` — the separator, and also a substring of
        // **`Washington, D.C.`**, which is the exact anchor whose drop row made S97 put the terms on
        // the record at all. The round-trip is gone and the terms are a list; this is what stops it
        // coming back.
        val outcomes = listOf(
            ClueAttempt(ClueAttemptOutcome.LEAKED, terms = listOf("Washington, D.C.", "National Mall")),
            ClueAttempt(ClueAttemptOutcome.LEAKED, terms = listOf("Washington, D.C.")),
        )
        assertEquals(
            listOf("Washington, D.C.", "National Mall"),
            clueLeakedTerms(outcomes),
            "a term containing the separator was split in half, or duplicated across attempts",
        )
        // And the note still names the term, which is the S97 requirement it has to keep meeting.
        assertEquals(
            "every attempt leaked: Washington, D.C., National Mall",
            clueDropReason(outcomes),
            "the drop's reason no longer names the term that refused it",
        )
    }

    @Test
    fun `a drop with no leak at all reports no terms rather than an empty-string term`() = runTest {
        // The other direction on the same helper, which is the half a one-directional check misses
        // (S102/S103): a throw carries no terms, and the union of nothing must be nothing rather
        // than a list holding one blank.
        val outcomes = listOf(
            ClueAttempt(ClueAttemptOutcome.THREW, "GenerationError: guardrailViolation"),
            ClueAttempt(ClueAttemptOutcome.RETURNED_EMPTY),
        )
        assertEquals(emptyList(), clueLeakedTerms(outcomes), "a term appeared from nowhere")
        assertEquals(
            "no attempt was usable: threw, returned_empty",
            clueDropReason(outcomes),
            "a mixed pair is not described by naming both kinds",
        )
    }

    // ── S98: pre-generate, reserve, lock ─────────────────────────────────────────────────────────

    @Test
    fun `only the SURPLUS above the opener's floor is reserved best-first`() = runTest {
        // The session's one change to the opener's FEED, on a surface S92 declared finished, and the
        // opener is fed FIRST (user, mid-session): the first draft took the best three
        // unconditionally, which leaves the opener no pin at all in 7 of 10 games on the channel S88
        // and S90 measured as its strongest naming lever. Four pins, floor of three ⇒ exactly one is
        // held back, and it is the best one.
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            val cell = r.openerCell!!
            assertEquals(
                FIXTURE_PINS.take(1), cell.reservedPins.map { it.label },
                "${r.anchorLabel}: the reserve is not the surplus above the opener's floor",
            )
            assertEquals(
                FIXTURE_PINS.drop(1), cell.nearPins.map { it.label },
                "${r.anchorLabel}: the opener was not fed the rest",
            )
            cell.reservedPins.forEach { held ->
                assertFalse(
                    held.label in (cell.userMessage ?: ""),
                    "${r.anchorLabel}: reserved pin '${held.label}' reached the opener's message anyway",
                )
            }
            // And the whole point of holding them back: a player might recognise a pin. S99 — the
            // TOWN rung's clues, which are the ones dealt from the pins at all; the country rung is
            // fed a typed field and never sees the reserve.
            val leads = r.clueReveals
                .filter { it.served && it.rung == RungKind.TOWN.name }
                .mapNotNull { it.fedItems.firstOrNull() }
            assertTrue(
                leads.isNotEmpty() && leads.all { it in FIXTURE_PINS },
                "${r.anchorLabel}: the clues were not led by the reserved pins — $leads",
            )
        }
    }

    @Test
    fun `no item is fed to two clues in the same game — the partition not a subtraction`() = runTest {
        // The S97 read's third finding, and the reason this session is architecture rather than
        // prompt: 9 of 13 consecutive clues in one game were fed the same lead item, because a clue
        // can spend an item by DESCRIBING it and the newness rule was keyed on NAMING it. The deal
        // does not care what the clue said.
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            // S99 — the TOWN rung's clues, which are the set dealt together. `dealTownCluePools` makes
            // them disjoint by construction; the country rung's slices are deliberately the same one
            // item, so mixing the rungs would assert a property the deal never claimed.
            val fed = r.clueReveals.filter { it.rung == RungKind.TOWN.name }.flatMap { it.fedItems }
            assertEquals(
                fed.distinct(), fed,
                "${r.anchorLabel}: an item was fed to two clues — $fed",
            )
        }
    }

    @Test
    fun `a served clue was pre-generated so the player waited for nothing`() = runTest {
        // Build A's whole claim. Measured cost of the S97 pass-through it replaces: a median 33 s per
        // clue, in game, with the Commit button held. Virtual time here, so `wait_ms` cannot measure
        // seconds — what it can prove is that the clue came off the queue rather than being generated
        // under the hold, which is the structural half.
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            r.clueReveals.filter { it.served }.forEach { c ->
                assertEquals(
                    true, c.pregenerated,
                    "${r.anchorLabel}: a clue was generated inline under a held Commit button",
                )
                assertTrue(c.waitMs != null, "${r.anchorLabel}: the wait was not recorded at all")
            }
        }
    }

    @Test
    fun `a pre-generated clue the player never reached is still written down`() = runTest {
        // The architecture's own cost, and it has to be visible or the record is silently biased:
        // S97 wrote one row per clue ATTEMPTED; pre-generation would otherwise write one per clue
        // DELIVERED, so a batch would read as cheaper than it is while the generation count rose.
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        val unused = records().flatMap { r ->
            r.clueReveals.filter { !it.served && it.note?.contains("never reached") == true }
        }
        // The odd game ends on a bullseye at the town rung, so at least one game leaves clues behind.
        assertTrue(unused.isNotEmpty(), "no game left an unused pre-generated clue — check the batch shape")
        unused.forEach {
            assertTrue(!it.text.isNullOrBlank(), "an unused clue was recorded without its text")
        }
    }

    @Test
    fun `Ask Pip does not hand out a clue the ladder has not earned`() {
        // Pre-generation makes "queued but unrevealed" the NORMAL state, so the old enable rule —
        // is anything queued — would have handed the player all three town clues before their first
        // guess, deleting the mechanism the ladder is built on (a clue is earned by a failed guess).
        // S99 — the state needs a CHAIN now. `clueAvailable` asks whether a clue is queued *for the
        // rung the player is standing on* ([GameState.queuedClueHere]), and with no chain there is no
        // current rung to match against, so nothing is offered. That degrade is deliberate: without a
        // chain we cannot show the queued clue belongs here, and a town clue served at the country
        // rung leaks the country.
        val queued = GameState(
            phase = Phase.ASKING,
            chain = listOf(Rung(kind = RungKind.TOWN, name = "Paris", matchKey = null, servesClues = true)),
            queuedClues = listOf(RevealedClue(rung = RungKind.TOWN, text = "a clue")),
        )
        assertFalse(queued.clueAvailable, "a clue was offered before a guess had been spent")
        assertTrue(
            queued.copy(guessesAtRung = 1).clueAvailable,
            "a guess was spent and no clue answered it, yet none was offered",
        )
        assertFalse(
            queued.copy(guessesAtRung = 1, cluesAtRung = 1).clueAvailable,
            "the miss was already answered — this is a second clue for one guess",
        )
        assertFalse(
            queued.copy(queuedClues = emptyList(), guessesAtRung = 1).clueAvailable,
            "nothing is queued",
        )
    }

    @Test
    fun `Ask Pip is dark by construction on the shipping path`() {
        // S124 — the rule above is also a PROOF that the button has never once been live.
        // `serveRungClueIfDue` answers every miss immediately, so `cluesAtRung == guessesAtRung` at
        // every moment a player could tap and the label reads "No clue waiting" for the whole game.
        // This test states that as a property rather than leaving it in two doc comments.
        val base = GameState(
            phase = Phase.ASKING,
            chain = listOf(Rung(kind = RungKind.TOWN, name = "Paris", matchKey = null, servesClues = true)),
            queuedClues = listOf(
                RevealedClue(rung = RungKind.TOWN, text = "one"),
                RevealedClue(rung = RungKind.TOWN, text = "two"),
                RevealedClue(rung = RungKind.TOWN, text = "three"),
            ),
        )
        for (spent in 0..GUESSES_PER_RUNG) {
            assertFalse(
                base.copy(guessesAtRung = spent, cluesAtRung = spent).clueAvailable,
                "the counters are level at $spent and the button was live",
            )
        }
    }

    @Test
    fun `clueOnDemand lights the button and spends the rung's clue budget not a guess`() {
        // S124 — the arm (user's choice of the three costings). The gate drops the `guessesAtRung`
        // term and KEEPS the GUESSES_PER_RUNG ceiling, so a rung still deals at most the slices it
        // always dealt: this can never become a dispenser.
        val onDemand = GameState(
            phase = Phase.ASKING,
            clueOnDemand = true,
            chain = listOf(Rung(kind = RungKind.TOWN, name = "Paris", matchKey = null, servesClues = true)),
            queuedClues = listOf(
                RevealedClue(rung = RungKind.TOWN, text = "one"),
                RevealedClue(rung = RungKind.TOWN, text = "two"),
                RevealedClue(rung = RungKind.TOWN, text = "three"),
            ),
        )
        assertTrue(onDemand.clueAvailable, "the button is dark before a guess has been spent")
        // Asking spends the CLUE budget only — `guessesAtRung` stays where it was, which is the
        // whole difference between this and the failure it imitates.
        assertTrue(onDemand.copy(cluesAtRung = GUESSES_PER_RUNG - 1).clueAvailable)
        assertFalse(
            onDemand.copy(cluesAtRung = GUESSES_PER_RUNG).clueAvailable,
            "the rung's clue budget is spent and the button stayed live",
        )
        // The `queuedClueHere` half is untouched: an empty pool still darkens it honestly.
        assertFalse(
            onDemand.copy(queuedClues = emptyList()).clueAvailable,
            "nothing is queued and the button stayed live",
        )
    }

    @Test
    fun `the clue holds the Commit button while it generates`() {
        // S97 — a real clue takes ~15 s on device. Without the hold a player could commit a second
        // guess inside that window and two `resolveGuess` coroutines would race on the rung counters,
        // which is exactly what `verdictPending` has always protected the verdict's own window from.
        val generating = GameState(
            phase = Phase.ASKING,
            guessPin = LatLng(1.0, 2.0),
            clueRequested = true,
        )
        assertFalse(generating.canCommit, "a commit was allowed while a clue was still generating")
        assertTrue(generating.copy(clueRequested = false).canCommit, "the hold never lifts")
    }

    // ── S96: the camera's input is on disk, and the chain no longer fails silently ───────────────

    @Test
    fun `the record proves the camera had something to point at`() = runTest {
        // S96's opening problem, made unrepeatable. S95 shipped fit-on-advance and then could not
        // read whether it worked: `pin_refusals` proved the RULE fired 39 times over 10 games, and
        // nothing on disk proved the map had ever moved — the rule and the camera take their inputs
        // from different places, so one firing says nothing about the other. Now a batch answers it.
        val s = session(this)
        s.runLadderBatch(count = 2)
        advanceUntilIdle()
        records().forEach { r ->
            val country = r.ladder.firstOrNull { it.kind == RungKind.COUNTRY.name }
            assertTrue(country != null, "${r.anchorLabel}: no country rung to frame")
            assertTrue(
                country.centreLat != null && country.centreLng != null,
                "${r.anchorLabel}: the country rung has no centre, so the board could never narrow",
            )
            assertTrue(country.spanKm != null && country.spanKm!! > 0.0, "${r.anchorLabel}: no span")
            // And what it framed was the WHOLE country, not a square around its middle.
            val frame = country.frame
            assertTrue(frame != null, "${r.anchorLabel}: nothing was framed")
            assertTrue(frame.wholeUnit, "${r.anchorLabel}: framed the bulk only")
            val answer = r.jitteredCoord!!
            assertTrue(
                answer.lat in frame.south..frame.north && answer.lng in frame.west..frame.east,
                "${r.anchorLabel}: the country frame does not contain a place inside that country",
            )
        }
    }

    @Test
    fun `the country rung is framed on the country never on the answer`() = runTest {
        // The reason the chain makes a second, coarser lookup at all. The answer's own geocode matches
        // the admin-1, and framing THAT the moment the player lands the country would hand them the
        // region — and in a small country, the town.
        val s = session(this)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val r = records().single()
        val country = r.ladder.first { it.kind == RungKind.COUNTRY.name }
        val answer = r.jitteredCoord!!
        val offBy = haversineKm(country.centreLat!!, country.centreLng!!, answer.lat, answer.lng)
        assertTrue(offBy > 1.0, "${r.anchorLabel}: the country frame is centred on the answer itself")
    }

    @Test
    fun `an answer that resolves at no zoom is recorded as degraded rather than looking normal`() =
        runTest {
            // Baku: 1 game in 10 on the S95 batch had `chain: TOWN(Baku)` and nothing else — no
            // country rung, so no constraint, no reveal-and-advance and no camera. It degraded
            // SAFELY, which is exactly why nobody noticed until the reader printed chain shapes.
            val s = session(this, geocoder = { _, _, _ -> null })
            s.runLadderBatch(count = 1)
            advanceUntilIdle()
            val r = records().single()
            assertTrue(r.chainDegraded, "a chain with no country rung must say so")
            assertEquals(listOf(RungKind.TOWN.name), r.ladder.map { it.kind })
        }

    @Test
    fun `a coarse-zoom hole is rescued at zoom 8 and contributes no geometry`() = runTest {
        // The real Baku, reproduced: Nominatim returns `address: null` at zoom 3 AND zoom 5,
        // deterministically, and resolves at zoom 8. A retry at the same zoom — the obvious fix —
        // would have failed identically every time.
        //
        // The second assertion is the safety rule. At zoom 8 the matched unit is the answer's own
        // town, so its centroid IS the answer; taking it as a "country centre" would frame a few
        // hundred km squarely around the place the player is hunting. The fallback restores the
        // ladder and leaves the board on the globe.
        val answer = coords.getValue("Paris")
        val s = session(this, geocoder = { lat, lng, zoom ->
            if (zoom < ReverseGeocoder.FALLBACK_ZOOM) {
                null
            } else {
                GeoLookup(
                    label = "Paris, France",
                    countryCode = "fr",
                    region = null,
                    bounds = GeoBounds(answer.lat - 0.1, answer.lat + 0.1, answer.lng - 0.1, answer.lng + 0.1),
                    centre = uk.co.zlurgg.harness.GeoPoint(lat, lng),
                )
            }
        })
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val r = records().single()
        assertFalse(r.chainDegraded, "the zoom-8 fallback should have supplied the country rung")
        val country = r.ladder.first { it.kind == RungKind.COUNTRY.name }
        assertEquals("fr", country.matchKey)
        assertEquals(null, country.centreLat, "the fallback's centroid is the ANSWER — it must not be framed")
        assertEquals(null, country.centreLng)
    }

    // ── S100: the clue-only batch, and the country cross-check ──────────────────────────────────

    @Test
    fun `the clue-only batch generates the upper rungs and nothing else`() = runTest {
        // The session's cheap gate. A whole game is ~340 s on the CPU emulator (a 112 s opener plus
        // up to four 41 s clues); this generates at COUNTRY and REGION only, which is what makes
        // iterating on new upper-rung material affordable. It is only possible because the upper
        // rungs do not depend on the opener — the TOWN pool subtracts what the opener NAMED and
        // cannot be built without one, so this mode must not be generalised down.
        val narrator = FakeNarrator()
        val s = session(this, narrator = narrator)
        s.runClueOnlyBatch(count = 2)
        advanceUntilIdle()
        assertEquals(0, narrator.openerCalls, "the clue-only batch wrote an opener")
        val written = records()
        assertEquals(2, written.size)
        written.forEach { r ->
            assertEquals(GameOutcome.CLUE_ONLY_SAMPLE, r.outcome)
            assertEquals(null, r.openerCell, "a clue-only record must not carry an opener cell")
            assertTrue(r.guesses.isEmpty(), "the clue-only batch played a guess")
            // The chain is resolved exactly as a game resolves it, or the forbidden set differs and
            // the read is not comparable ([[feedback-verify-the-control-is-held]]).
            assertTrue(r.ladder.any { it.kind == RungKind.COUNTRY.name }, "no chain was resolved")
            val country = r.clueReveals.filter { it.rung == RungKind.COUNTRY.name }
            assertTrue(country.any { it.served }, "${r.anchorLabel}: the country rung served nothing")
            country.filter { it.served }.forEach { c ->
                assertTrue(!c.text.isNullOrBlank(), "a served clue has no text — the read is impossible")
                assertEquals(listOf("Fixtureland"), c.fedItems, "fed_items must name the source article")
                assertTrue(c.leaked.isEmpty(), "a leaking clue was served: ${c.leaked}")
            }
            // No town clues: the mode's whole cost saving, and the reason it is 4x faster.
            assertTrue(
                r.clueReveals.none { it.rung == RungKind.TOWN.name },
                "${r.anchorLabel}: the clue-only batch generated town clues",
            )
        }
    }

    @Test
    fun `a country the geocode disagrees with loses its name AND its area`() = runTest {
        // Virgin Gorda: P17 on a dependent territory names the SOVEREIGN STATE, so the rung was
        // called *United Kingdom*, matched on `vg`, and scaled by Britain's 242,495 km² for a 21 km²
        // island — the bullseye swallowed the first pin and the game played 0 guesses. Where the two
        // sources disagree the RUNG wins, because the rung is what the guess is scored against.
        val s = session(this, wikidataCountry = "United Kingdom", wikidataCountryCode = "gb")
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val r = records().single()
        val country = r.ladder.single { it.kind == RungKind.COUNTRY.name }
        assertEquals("France", country.name, "the chain kept a country name the geocode contradicts")
        assertEquals("fr", country.matchKey)
        assertEquals(
            null, r.countryAreaKm2,
            "a contradicted country's area still scaled the bands and the bullseye",
        )
    }

    // ── S123, the masked render on disk ──────────────────────────────────────────────────────────
    //
    // The mask is a DISPLAY transform and nothing recorded it (S115 → S122), so `text` held
    // `Canberra` where the screen held a block, and a pulled record could not say what was shown.
    // These pin BOTH directions, because a new instrument is an unread one (S102/S103): the arm ON
    // records the render, the arm OFF records null.
    //
    // The opener and the clue are tested SEPARATELY on purpose. A leaking opener takes the handed
    // pin out of the town pool with it — `namedInOpener` is a string test, so an opener saying
    // "Paris" reads "Paris Museum" as already named (S109) — and one fixture doing both would
    // measure that interaction instead of the render.

    /** The arm the playtest launches with: the shipping default, plus the mask. */
    private val MASK_ARM = ArmRails.DEFAULT.copy(maskAnswerTerms = true)

    /**
     * A handed venue whose name embeds the anchor — `detectLeak` scrubs it, the mask covers it.
     *
     * The ONLY pin, and paired with `thinPool`, because S106 sinks an item whose own name carries a
     * forbidden term to last resort: with anything cleaner in the pool it is never dealt. That rule
     * is also why this shape is rare in the field and worth pinning — it is the 4.1% of pools where
     * today's behaviour is the only behaviour available.
     */
    private val HANDED_ANCHOR_PINS = listOf("Paris Museum")

    @Test
    fun `the mask arm records the opener as the player first read it`() = runTest {
        val s = session(this, narrator = FakeNarrator(openerText = FIXTURE_OPENER_LEAKING), armRails = MASK_ARM)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val cell = assertNotNull(records().single().openerCell)

        val shown = assertNotNull(cell.maskedOpenerText, "the mask arm must record its render")
        assertTrue(MASK_BLOCK in shown, "the anchor was named and the render does not cover it: $shown")
        assertFalse("Paris" in shown, "the answer printed in the clear: $shown")
        // The raw generation is untouched — every offline counter and the leak scan read THAT.
        val raw = assertNotNull(cell.attempts[assertNotNull(cell.pickedAttemptIndex)].text)
        assertTrue("Paris" in raw, "the record must keep what the model actually wrote")
    }

    @Test
    fun `the mask arm records a covered clue and covers only the town`() = runTest {
        val s = session(this, armRails = MASK_ARM, pinNames = HANDED_ANCHOR_PINS, thinPool = true)
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val r = records().single()

        val handed = r.clueReveals.filter { it.served && it.text?.contains("Paris Museum") == true }
        assertTrue(
            handed.isNotEmpty(),
            "fixture dead: no served clue named the handed venue — " +
                r.clueReveals.joinToString(" | ") { "${it.rung}/${it.served}: ${it.text}" },
        )
        handed.forEach { c ->
            assertEquals(emptyList(), c.leaked, "a handed name is a clue, not a leak (S81)")
            // The town is covered INSIDE the handed name and the rest of the sentence stands —
            // which is the whole difference between a mask and the strip that made `Køge Market`
            // into `Market` (S122).
            assertEquals(
                c.text!!.replace("Paris", MASK_BLOCK), c.maskedText,
                "the block must cover the town and nothing else at this rung",
            )
        }
        // A clue with nothing to cover still records a render rather than a null — the two must not
        // collapse, or "the mask was not running" and "nothing needed covering" read the same.
        r.clueReveals.filter { it.served && it.text != null }.forEach { c ->
            assertNotNull(c.maskedText, "a served clue on the mask arm always has a display copy")
        }
    }

    @Test
    fun `off the mask arm nothing claims to be a render`() = runTest {
        // The control, and the same fixture: only the arm moves. A null is the honest answer here —
        // this game covered nothing, so `text` IS what the player read.
        val s = session(
            this,
            narrator = FakeNarrator(openerText = FIXTURE_OPENER_LEAKING),
            armRails = ArmRails.BASELINE,
        )
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val r = records().single()
        assertNull(r.openerCell?.maskedOpenerText, "the strip arm renders nothing to record")
        r.clueReveals.forEach { assertNull(it.maskedText, "no mask ran, so no row may claim one") }
    }

    @Test
    fun `an agreeing country code changes nothing`() = runTest {
        // Silence is not disagreement, and agreement is not a reason to discard. The control for the
        // test above: the same fixture with the code the geocode returns keeps both fields.
        val s = session(this, wikidataCountry = "France", wikidataCountryCode = "fr")
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val r = records().single()
        assertEquals("France", r.ladder.single { it.kind == RungKind.COUNTRY.name }.name)
        assertEquals(FRANCE_KM2, r.countryAreaKm2)
    }

    // ── S132, the web game's generation mode ─────────────────────────────────────────────────────

    /** Clues that take a while, so a game can end while the prefetch is still writing them. */
    private class SlowClues(private val inner: PlaceNarrator) : PlaceNarrator by inner {
        override suspend fun clue(system: String, user: String, seed: Int): NarratorResult {
            delay(30_000)
            return inner.clue(system, user, seed)
        }
    }

    private fun capture(vararg anchors: Anchor) {
        sink.writeBlob("ab-anchors.json", BatchJson.encodeToString(ListSerializer(Anchor.serializer()), anchors.toList()))
    }

    private fun GameSessionRecord.townClueTexts() =
        clueReveals.filter { it.rung == RungKind.TOWN.name && !it.text.isNullOrBlank() }

    /**
     * The defect, pinned on the PLAIN ladder before the mode exists to fix it: game 1 ends on a
     * bullseye, `endGame` cancels the prefetch, and the slices still generating never reach the
     * record. S128's Miryang is this shape. If this stops failing to write every slice, the test
     * below is no longer evidence of anything.
     */
    @Test
    fun `the plain ladder loses town clues when a bullseye ends the game mid-prefetch`() = runTest {
        val s = session(this, narrator = SlowClues(FakeNarrator()))
        s.runLadderBatch(count = 1)
        advanceUntilIdle()
        val plain = records().single().townClueTexts().size

        sink.written.clear()
        capture(paris)
        val g = session(this, narrator = SlowClues(FakeNarrator()))
        g.generateCapturedLadders()
        advanceUntilIdle()
        val full = records().single().townClueTexts().size

        assertTrue(plain < full, "plain ladder wrote $plain town clues and the generation mode $full")
    }

    @Test
    fun `the generation mode records every town slice even on a bullseye game`() = runTest {
        capture(paris, tokyo)
        val s = session(this, narrator = SlowClues(FakeNarrator()))
        s.generateCapturedLadders()
        advanceUntilIdle()
        val recs = records()
        assertEquals(2, recs.size)
        recs.forEach { r ->
            assertEquals(
                GUESSES_PER_RUNG, r.townClueTexts().size,
                "${r.anchorLabel} (${r.outcome}) recorded ${r.townClueTexts().size} town clues",
            )
        }
    }

    @Test
    fun `the generation mode plays the captured anchors in their captured order not the picker's`() =
        runTest {
            // The picker hands out Paris then Tokyo; the capture says Tokyo first.
            capture(tokyo, paris)
            val s = session(this)
            s.generateCapturedLadders()
            advanceUntilIdle()
            assertEquals(Phase.BATCH_DONE, s.state.value.phase)
            assertEquals(
                listOf("Tokyo", "Paris"),
                sink.written.map { BatchJson.decodeFromString(GameSessionRecord.serializer(), it).anchorLabel },
            )
        }

    @Test
    fun `the generation mode freezes the fetch it played so the next arm meets the same context`() =
        runTest {
            capture(paris)
            val s = session(this)
            s.generateCapturedLadders()
            advanceUntilIdle()
            val frozen = assertNotNull(sink.readBlob("itinerary-context.json"), "no frozen context written")
            assertTrue("Paris" in frozen, "the frozen context does not hold the anchor it played")
        }

    @Test
    fun `the generation mode with nothing captured says so and plays nothing`() = runTest {
        val s = session(this)
        s.generateCapturedLadders()
        advanceUntilIdle()
        assertEquals(Phase.ERROR, s.state.value.phase)
        assertTrue(sink.written.isEmpty())
    }

    /**
     * S132 — a clue nobody reached is written with the copy a player WOULD have seen. The web game
     * serves these rows, and before this they had `text` and a null `masked_text`.
     */
    @Test
    fun `an unserved clue on the mask arm is recorded with its display copy`() = runTest {
        capture(paris)
        val s = session(this, narrator = SlowClues(FakeNarrator()), armRails = MASK_ARM)
        s.generateCapturedLadders()
        advanceUntilIdle()
        val unserved = records().single().clueReveals.filter { !it.served && !it.text.isNullOrBlank() }
        assertTrue(unserved.isNotEmpty(), "fixture dead: every clue was served, so nothing is tested")
        unserved.forEach { assertNotNull(it.maskedText, "unserved ${it.rung} clue has no display copy: ${it.text}") }
    }

    @Test
    fun `an unserved clue naming the town is covered exactly as a served one is`() = runTest {
        capture(paris)
        val s = session(
            this, narrator = SlowClues(FakeNarrator()), armRails = MASK_ARM,
            // One handed venue per town slice, so the slice the bullseye leaves unread has one too.
            pinNames = listOf("Paris Museum", "Paris Gallery", "Paris Theatre"), thinPool = true,
        )
        s.generateCapturedLadders()
        advanceUntilIdle()
        val r = records().single()
        val named = r.clueReveals.filter { !it.served && it.text?.contains("Paris") == true }
        assertTrue(
            named.isNotEmpty(),
            "fixture dead: no unserved clue named the town — " +
                r.clueReveals.joinToString(" | ") { "${it.rung}/${it.served}: ${it.text}" },
        )
        named.forEach { assertEquals(it.text!!.replace("Paris", MASK_BLOCK), it.maskedText) }
    }

    /**
     * S132 — the record carries the win discs each text adds, so the web game can score without
     * porting `namedInOpener`. No pins, so every town clue is dealt a located listing.
     */
    @Test
    fun `the opener and every clue record the located places they named`() = runTest {
        capture(paris)
        val s = session(this, narrator = SlowClues(FakeNarrator()), pinNames = emptyList(), locatedMenu = true)
        s.generateCapturedLadders()
        advanceUntilIdle()
        val r = records().single()
        assertEquals(
            FIXTURE_NAMED_IN_OPENER,
            assertNotNull(r.openerCell?.namedLandmarks, "the opener records no landmarks").map { it.name },
        )
        val town = r.clueReveals.filter { it.rung == RungKind.TOWN.name && !it.text.isNullOrBlank() }
        assertTrue(town.any { !it.served }, "fixture dead: no unserved town clue to check")
        town.forEach { c ->
            val named = assertNotNull(c.namedLandmarks, "${c.rung}/${c.served} records no landmarks").map { it.name }
            assertEquals(FIXTURE_UNNAMED.filter { it in c.text!! }, named, "clue: ${c.text}")
            assertTrue(named.isNotEmpty(), "the fake names a listing in every town clue: ${c.text}")
        }
    }

    @Test
    fun `a menu with no coordinates adds no landmark anywhere`() = runTest {
        capture(paris)
        val s = session(this, pinNames = emptyList())
        s.generateCapturedLadders()
        advanceUntilIdle()
        val r = records().single()
        assertEquals(emptyList(), r.openerCell?.namedLandmarks)
        r.clueReveals.filter { !it.text.isNullOrBlank() }.forEach { assertEquals(emptyList(), it.namedLandmarks) }
    }
}
