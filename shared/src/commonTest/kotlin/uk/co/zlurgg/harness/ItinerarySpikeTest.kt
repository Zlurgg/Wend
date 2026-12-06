package uk.co.zlurgg.harness

import uk.co.zlurgg.narrator.BonsaiPrompts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Session 46 (itinerary spike, docs/plans/itinerary-opener-spike.md) — unit coverage for the new
 * data-layer + prompt pieces: the itinerary user message, the PlaceContext cache round-trip, the
 * Commons image attribution, and the data-fired LINGUIST grounding.
 */
class ItinerarySpikeTest {

    // ── buildItineraryUserMessage — the menu + country/language steering + live facts ─────────────

    private fun see(name: String, desc: String = "") = Listing(name, WikiSection.SEE, desc)
    private fun eat(name: String, desc: String = "") = Listing(name, WikiSection.EAT, desc)

    @Test
    fun `itinerary message lists the menu and carries country steering never a signs invitation`() {
        val msg = buildItineraryUserMessage(
            menu = listOf(
                see("Göcsej Village Museum", "an open-air museum of relocated farmhouses"),
                see("the old water tower"),
                eat("Piknik Bisztró", "goulash"),
            ),
            placeContext = PlaceContext(country = "Hungary", language = "Hungarian"),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V11,
        )
        assertTrue(msg.contains("Göcsej Village Museum"), "stops must appear")
        assertTrue(msg.contains("relocated farmhouses"), "the description rides along with the name")
        assertTrue(msg.contains("Piknik Bisztró"), "food appears when present")
        assertTrue(msg.contains("Hungary"), "country is handed as steering (S46 — withholding it costs distinctiveness)")

        // S86 — NEGATIVE invariants, and the reason this test changed shape. It used to assert the
        // language was handed as steering and that the message said "never write"; both are now
        // false by design and neither was testing anything but wording
        // ([[feedback-dont-unit-test-prompt-prose]]). What is worth locking is the opposite:
        //
        //  - the LANGUAGE must not be fed here. Its only carrier was "Signs here are in $language.
        //    You may show the real words on signs" — an invitation to invent, since no sign text is
        //    fed at all. Measured cost on 60 recorded candidates: 21 sign sentences, 4 of 5 quoted
        //    sign texts fabricated, including invented street names that read as FALSE PINS.
        //  - the leak ban must not be restated here. It lives in the system prompt's "Rules, obey
        //    exactly" block, where v11 scopes it to Pip's own statement; an unscoped duplicate in
        //    this message would undo that scoping on the listings it exists for.
        assertTrue(!msg.contains("Hungarian"), "the language must NOT be fed — it only ever arrived as a signs invitation")
        assertTrue(!msg.contains("sign", ignoreCase = true), "must never invite sign text we do not feed")
        assertTrue(!msg.contains("never write", ignoreCase = true), "the leak ban belongs to the system prompt, stated once")
    }

    @Test
    fun `S81 — the FULL menu is fed uncapped arm B`() {
        // The regression this guards is specific: S79 measured the full-menu arm, adopted it, and the
        // code kept feeding 4 of 13. Nothing may silently re-cap the feed.
        val many = (1..16).map { see("stop number $it") }
        val msg = buildItineraryUserMessage(
            menu = many,
            placeContext = PlaceContext(country = null, language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V9,
        )
        (1..16).forEach { assertTrue(msg.contains("stop number $it"), "stop $it must be fed — the menu is uncapped") }
    }

    @Test
    fun `S81 — eat and drink are split out of the one balanced menu at render`() {
        val msg = buildItineraryUserMessage(
            menu = listOf(
                see("the harbour wall"),
                eat("Kaffi Krús"),
                Listing("Bryggjan", WikiSection.DRINK, "harbourside brewery"),
            ),
            placeContext = PlaceContext(country = null, language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V9,
        )
        val sights = msg.substringAfter("Things you saw and did today:").substringBefore("Places you could eat")
        val food = msg.substringAfter("Places you could eat and drink:")
        assertTrue(sights.contains("the harbour wall"), "a SEE listing goes under the stops heading")
        assertFalse(sights.contains("Kaffi Krús"), "an EAT listing does NOT go under the stops heading")
        assertTrue(food.contains("Kaffi Krús"), "EAT goes under the food heading")
        assertTrue(food.contains("Bryggjan"), "DRINK goes under the food heading too")
    }

    @Test
    fun `itinerary message omits empty channels`() {
        val msg = buildItineraryUserMessage(
            menu = listOf(see("a hilltop chapel")),
            placeContext = PlaceContext(country = null, language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V9,
        )
        assertTrue(msg.contains("a hilltop chapel"))
        assertFalse(msg.contains("Places you could eat"), "no food section when the menu has none")
        assertFalse(msg.contains("The weather where you are"), "no weather block when live facts are absent")
    }

    @Test
    fun `S81 — Get-around and climate prose are GONE from the message`() {
        // Both were deleted rather than gated: Get-around had no live consumer and the S80 Madrid
        // opener narrated it back ("Zone A"), and climate is replaced by live weather, never joined
        // with it. There is no parameter left to pass them through, so this asserts the headings can
        // never reappear from the remaining inputs.
        val msg = buildItineraryUserMessage(
            menu = listOf(see("the harbour wall")),
            placeContext = PlaceContext(country = "Iceland", language = "Icelandic"),
            live = LiveFacts("2026-08-09T14:00", "overcast", null, 11.0, 9.0, 13.0, 8.0, 22.0),
            task = BonsaiPrompts.OPENER_TASK_V9,
        )
        assertFalse(msg.contains("How people get around"), "the Get-around channel is deleted")
        assertFalse(msg.contains("What the weather is like here"), "the climate-prose channel is deleted")
    }

    @Test
    fun `S81 — live weather and the real date are fed when present`() {
        val msg = buildItineraryUserMessage(
            menu = listOf(see("the harbour wall")),
            placeContext = PlaceContext(country = null, language = null),
            live = LiveFacts("2026-08-09T14:00", "slight rain", "overcast", 11.4, 9.2, 13.0, 8.0, 22.0),
            task = BonsaiPrompts.OPENER_TASK_V9,
        )
        // S123 — still fed, no longer a headline: it is a bullet among the weather facts, so the
        // opener cannot lift it as its opening sentence (3 of 5 played games did exactly that).
        assertTrue(msg.contains("The weather on a Sunday in August:"), "the real local weekday is fed")
        assertFalse(msg.contains("9 August"), "and the exact day is NOT — that is what got recited")
        assertFalse(msg.contains("Today is Sunday"), "and never as a standalone declarative")
        assertTrue(msg.contains("slight rain"), "the condition word is fed")
        assertTrue(msg.contains("11°C now"), "the temperature is fed, rounded")
    }

    // ── S83 — the typed-fields A/B (FeedArm) ──────────────────────────────────────────────────────

    private val kaaba = Listing(
        name = "Old Mill",
        type = WikiSection.SEE,
        description = "A restored watermill on the river.",
        address = "12 Mill Lane",
        hours = "Apr–Oct, 10:00–17:00; closed in winter",
        price = "£4",
        directions = "ten minutes' walk from the bridge",
        alt = "Vieux Moulin",
    )

    @Test
    fun `S83 — arm A feeds no typed fields even when the listing carries them`() {
        // THE load-bearing assertion of the A/B. Arm A must be exactly the shape v9 was tuned
        // against, or the two replays differ by more than one variable and the read means nothing.
        val msg = buildItineraryUserMessage(
            menu = listOf(kaaba),
            placeContext = PlaceContext(country = null, language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V9,
        )
        assertTrue(msg.contains("Old Mill — A restored watermill on the river."), "the tuned line shape")
        assertFalse(msg.contains("12 Mill Lane"), "address is held, not fed, under arm A")
        assertFalse(msg.contains("Apr–Oct"), "hours are held, not fed, under arm A")
    }

    @Test
    fun `S83 — arm B feeds address and hours as discrete sub-facts under the line`() {
        val msg = buildItineraryUserMessage(
            menu = listOf(kaaba),
            placeContext = PlaceContext(country = null, language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V9,
            arm = FeedArm.B_TYPED_FIELDS,
        )
        assertTrue(msg.contains("Old Mill — A restored watermill on the river."), "the line itself is unchanged")
        assertTrue(msg.contains("· address: 12 Mill Lane"), "address rides as a labelled fact")
        assertTrue(msg.contains("· open: Apr–Oct, 10:00–17:00; closed in winter"), "hours ride as a labelled fact")
        // The facts sit BELOW the line, not folded into it — the arm tests structure, not volume.
        assertTrue(
            msg.indexOf("A restored watermill") < msg.indexOf("address: 12 Mill Lane"),
            "the description comes first and the facts hang under it",
        )
    }

    @Test
    fun `S83 — arm B feeds ONLY address and hours never price directions or alt`() {
        // Guards the single variable. Widening the arm to other typed fields would make a rejection
        // unattributable, and `alt` (native script) has its own unmeasured 1-bit rendering gate.
        val msg = buildItineraryUserMessage(
            menu = listOf(kaaba),
            placeContext = PlaceContext(country = null, language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V9,
            arm = FeedArm.B_TYPED_FIELDS,
        )
        assertFalse(msg.contains("£4"), "price is not part of this arm")
        assertFalse(msg.contains("ten minutes' walk"), "directions are not part of this arm")
        assertFalse(msg.contains("Vieux Moulin"), "alt= is a separate variable with its own gate")
    }

    private fun messageFor(menu: List<Listing>, arm: FeedArm) = buildItineraryUserMessage(
        menu = menu,
        placeContext = PlaceContext(country = null, language = null),
        live = null,
        task = BonsaiPrompts.OPENER_TASK_V9,
        arm = arm,
    )

    @Test
    fun `S83 — a listing with no typed fields renders identically in EVERY arm`() {
        val bare = see("the harbour wall", "a long grey sea wall")
        val a = messageFor(listOf(bare), FeedArm.A_DESCRIPTION)
        assertEquals(
            a,
            messageFor(listOf(bare), FeedArm.B_TYPED_FIELDS),
            "arm B is additive — a thin listing costs it nothing, so the arms differ only where data exists",
        )
        assertEquals(a, messageFor(listOf(bare), FeedArm.C_HOURS_ONLY), "and the same holds for arm C")
    }

    @Test
    fun `S83 — a typed field is bounded so structure cannot smuggle in volume`() {
        val wordy = Listing(
            name = "Grand Bazaar",
            type = WikiSection.SEE,
            description = "A covered market.",
            hours = "Open " + "every day of the week including public holidays, ".repeat(6),
        )
        val msg = buildItineraryUserMessage(
            menu = listOf(wordy),
            placeContext = PlaceContext(country = null, language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V9,
            arm = FeedArm.B_TYPED_FIELDS,
        )
        val fact = msg.lines().first { it.contains("open:") }.substringAfter("open: ")
        assertEquals(120, fact.length, "a free-text hours paragraph is cut to the typed-field budget")
    }

    @Test
    fun `S83 — arm B applies to eateries too where opening hours are the point`() {
        val cafe = Listing(
            name = "Kaffi Krús",
            type = WikiSection.EAT,
            description = "soup and bread",
            hours = "Mon–Sat 09:00–18:00",
        )
        val msg = buildItineraryUserMessage(
            menu = listOf(cafe),
            placeContext = PlaceContext(country = null, language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V9,
            arm = FeedArm.B_TYPED_FIELDS,
        )
        assertTrue(msg.contains("· open: Mon–Sat 09:00–18:00"), "the arm is uniform across both channels")
    }

    // ── S84 — arm C: hours only, separating typed STRUCTURE from `address` ────────────────────────

    @Test
    fun `S84 — arm C feeds hours and NOT address`() {
        // The whole point of the arm. B confounded "typed structure" with "address", and address
        // carried nearly all the cost: +23% prompt tokens, +45% latency, and all four street-name
        // routes to the town name. C is B minus that one field, so this is the single variable.
        val msg = messageFor(listOf(kaaba), FeedArm.C_HOURS_ONLY)
        assertTrue(msg.contains("Old Mill — A restored watermill on the river."), "the line itself is unchanged")
        assertTrue(msg.contains("· open: Apr–Oct, 10:00–17:00; closed in winter"), "hours ride as a labelled fact")
        assertFalse(msg.contains("12 Mill Lane"), "address is what arm C drops — the arm IS its absence")
    }

    @Test
    fun `S84 — arm C feeds ONLY hours never price directions or alt`() {
        val msg = messageFor(listOf(kaaba), FeedArm.C_HOURS_ONLY)
        assertFalse(msg.contains("£4"), "price is not part of this arm")
        assertFalse(msg.contains("ten minutes' walk"), "directions are not part of this arm")
        assertFalse(msg.contains("Vieux Moulin"), "alt= is a separate variable with its own gate")
    }

    @Test
    fun `S84 — a listing with an address but no hours is arm A under arm C`() {
        // Why arm C is expected to be cheap, asserted rather than assumed: `hours` had 25% coverage
        // on the S83 draw against address's 62%, so on most listings arm C IS the baseline and the
        // token delta should be small. If this ever fails, arm C has started feeding address again
        // and the cost comparison against arm A is no longer measuring what it claims to.
        val addressOnly = Listing(
            name = "Harbour Steps",
            type = WikiSection.SEE,
            description = "Worn stone steps down to the water.",
            address = "Quay Road",
        )
        assertEquals(
            messageFor(listOf(addressOnly), FeedArm.A_DESCRIPTION),
            messageFor(listOf(addressOnly), FeedArm.C_HOURS_ONLY),
            "with no hours to feed, arm C costs exactly nothing over the baseline",
        )
    }

    @Test
    fun `S84 — arm C bounds its typed field too`() {
        // The budget lives in `renderListingFacts`, so it applies per-arm by construction — but arm
        // C is the arm whose whole case is "cheap", and an unbounded hours paragraph would quietly
        // undo that.
        val wordy = Listing(
            name = "Grand Bazaar",
            type = WikiSection.SEE,
            description = "A covered market.",
            hours = "Open " + "every day of the week including public holidays, ".repeat(6),
        )
        val fact = messageFor(listOf(wordy), FeedArm.C_HOURS_ONLY)
            .lines().first { it.contains("open:") }.substringAfter("open: ")
        assertEquals(120, fact.length, "a free-text hours paragraph is cut to the typed-field budget")
    }

    // ── The live-facts block (S81, ported from the host harness's lean block) ─────────────────────

    @Test
    fun `live block is LEAN — condition first rounded no clock times or decimals`() {
        val block = renderLiveBlock(
            LiveFacts("2026-08-09T14:00", "partly cloudy", "slight rain", 11.4, 9.2, 13.6, 7.8, 22.3),
        )!!
        // Condition leads (primacy — the distinctive fact first, [[project-1bit-vivid-detail-hijack]]).
        val body = block.substringAfter("The weather on a Sunday in August:")
        assertTrue(body.trimStart().startsWith("- partly cloudy"), "the condition word leads the bullets")
        // S123 — the date is on the heading, so it is present without being a sentence the opener
        // can lift and without being a list item the model can enumerate into a multi-day trip.
        assertFalse(body.contains("- the date"), "the date is not a bullet")
        assertTrue(block.contains("- 11°C now, feels like 9°C"), "temps are rounded, not decimal")
        assertTrue(block.contains("- high 14°C, low 8°C"))
        // S91 arm 1 — the wind bullet is DROPPED, so the leanness this test guards is now one bullet
        // leaner. The shape assertions above are the ones that matter here; whether wind is fed at all
        // belongs to `LiveFactsEdgeTest`, which owns the arm.
        assertFalse(block.contains("wind"), "S91 arm 1 — the wind bullet is not fed")
        assertFalse(block.contains("14:00"), "no clock times — they got recited")
        assertFalse(Regex("""\d\.\d""").containsMatchIn(block), "no decimal figures — a recitation magnet")
    }

    @Test
    fun `live block omits the day condition when it matches now and gates out when empty`() {
        val same = renderLiveBlock(LiveFacts("2026-08-09T14:00", "overcast", "overcast", null, null, null, null, null))!!
        assertEquals(1, Regex("overcast").findAll(same).count(), "the day condition is dropped when identical")
        assertNull(
            renderLiveBlock(LiveFacts(null, null, null, null, null, null, null, null)),
            "nothing worth feeding → no block at all",
        )
    }

    @Test
    fun `the fed date is the LOCAL date at the place formatted long`() {
        assertEquals("Sunday 9 August 2026", formatLongDate("2026-08-09T14:00"))
        assertEquals("Thursday 1 January 2026", formatLongDate("2026-01-01"))
        assertNull(formatLongDate(null))
        assertNull(formatLongDate("garbage"))
    }

    // ── PlaceContext cache round-trip ─────────────────────────────────────────────────────────────

    @Test
    fun `place context survives the cache string round-trip`() {
        val ctx = PlaceContext(
            country = "France",
            language = "French",
            demonyms = listOf("French", "Frenchman"),
            nativeLabel = "Paris",
        )
        assertEquals(ctx, deserializePlaceContext(serializePlaceContext(ctx)))
    }

    @Test
    fun `place context round-trips a partial and empty value as null not blank`() {
        val partial = PlaceContext(country = "Japan", language = null)
        assertEquals(partial, deserializePlaceContext(serializePlaceContext(partial)))

        val empty = PlaceContext(country = null, language = null)
        val back = deserializePlaceContext(serializePlaceContext(empty))
        assertNull(back.country)
        assertNull(back.language)
        assertTrue(back.demonyms.isEmpty())
        assertNull(back.nativeLabel)
    }

    @Test
    fun `S81 — a native-script native label survives the round trip`() {
        val ctx = PlaceContext("Thailand", "Thai", listOf("Thai"), "กรุงเทพมหานคร")
        assertEquals(ctx, deserializePlaceContext(serializePlaceContext(ctx)))
    }

    @Test
    fun `S99 — the official-language state count survives and drives the leak rail`() {
        val senegal = PlaceContext(
            country = "Senegal", language = "French", demonyms = listOf("Senegalese"),
            countryAreaKm2 = 196_722.0, languageStates = 27,
        )
        val back = deserializePlaceContext(serializePlaceContext(senegal))
        assertEquals(senegal, back)
        assertEquals(27, back.languageStates)
        assertTrue(back.languageIsShared, "27 states share French — the country clue may name it")
    }

    @Test
    fun `S99 — a pre-S99 cache entry degrades to NOT shared never to shared`() {
        // The failure shape this guards is the one every cache-version bump in this file exists for:
        // a stale entry deserialises FINE and silently changes behaviour. Here the behaviour is a
        // LEAK RAIL, so the degrade has to fall on the safe side — an unread count must forbid the
        // language, not free it. (The version bump to 5 means this should never be reached in
        // practice; it is the belt under the braces.)
        val preS99 = listOf("Hungary", "Hungarian", "Hungarian", "", "93030.0").joinToString("\n")
        val back = deserializePlaceContext(preS99)
        assertEquals("Hungarian", back.language)
        assertNull(back.languageStates, "a pre-S99 blob carries no count")
        assertFalse(back.languageIsShared, "an unread count must not free the language")
    }

    // ── Commons image attribution ─────────────────────────────────────────────────────────────────

    @Test
    fun `attribution strips HTML from the artist and appends the license`() {
        val meta = mapOf(
            "Artist" to ExtMetaValue("""<a href="//commons.wikimedia.org/wiki/User:Foo">Foo Bar</a>"""),
            "LicenseShortName" to ExtMetaValue("CC BY-SA 4.0"),
        )
        val line = buildImageAttribution(meta)
        assertEquals("Foo Bar · CC BY-SA 4.0 · via Wikimedia Commons", line)
    }

    @Test
    fun `attribution falls back to Unknown author when metadata is absent`() {
        assertEquals("Unknown author · via Wikimedia Commons", buildImageAttribution(null))
    }

    @Test
    fun `stripHtml removes tags and decodes common entities`() {
        assertEquals("Jean-Luc & Co", stripHtml("<span>Jean-Luc</span> &amp; Co"))
    }

    // ── S63: postcard credit must not leak the answer ─────────────────────────────────────────────

    @Test
    fun `deLeak redacts an artist segment that names the country`() {
        val attr = "Photo by Ahmad, Malaysia · CC BY-SA 4.0 · via Wikimedia Commons"
        val out = deLeakAttribution(attr, listOf("Malaysia", "Genting Highlands", "Genting Highlands"))
        assertEquals("Unknown author · CC BY-SA 4.0 · via Wikimedia Commons", out)
    }

    @Test
    fun `deLeak redacts a username embedding the town or title`() {
        val attr = "Kyotofan99 · CC BY 2.0 · via Wikimedia Commons"
        val out = deLeakAttribution(attr, listOf("Japan", "Kyoto", "Kyoto"))
        assertEquals("Unknown author · CC BY 2.0 · via Wikimedia Commons", out)
    }

    @Test
    fun `deLeak leaves a clean credit untouched and never touches license or source`() {
        val attr = "Jane Photographer · CC BY-SA 4.0 · via Wikimedia Commons"
        val out = deLeakAttribution(attr, listOf("Malaysia", "Genting Highlands"))
        assertEquals(attr, out)
    }

    @Test
    fun `deLeak does not over-redact on generic geographic stopwords`() {
        // "Park" is a stopword-token of "Snowdonia National Park"; a photographer surnamed Park survives.
        val attr = "Nick Park · CC BY-SA 4.0 · via Wikimedia Commons"
        val out = deLeakAttribution(attr, listOf("United Kingdom", "Snowdonia National Park"))
        assertEquals(attr, out)
    }
}
