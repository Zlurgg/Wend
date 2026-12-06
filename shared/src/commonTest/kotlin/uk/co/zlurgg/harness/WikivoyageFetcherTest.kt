package uk.co.zlurgg.harness

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Session 28 — unit coverage for the pure structured-listing functions that decide what the
 * distiller sees (the activity-menu rework; docs/plans/activity-menu-distiller-rework.md). The
 * fetcher itself (engine + network coupled) is verified by playtest; these cover the structural
 * logic: article-type detection (lever 0), `{{listing}}` parsing (A), type-balance + cap (C),
 * wikitext cleaning, and the distiller-output line parse.
 */
class WikivoyageFetcherTest {

    // A trimmed-down Wikivoyage wikitext: lead, Understand, See/Do/Eat/Drink listings (typed
    // shorthand + generic {{listing|type=}} + a {{marker}} duplicate), a dropped Sleep listing,
    // and a city status template at the bottom.
    private val sampleWikitext = """
        Llanberis is a village at the foot of Snowdon.

        == Understand ==
        Llanberis grew up around the [[slate]] quarries. {{climate|jan=4}}

        == See ==
        {{see|name=Dolbadarn Castle|content=a 13th-century [[fortress]] above the lake}}
        {{see|name=National Slate Museum|content=in the old quarry workshops}}
        {{marker|type=see|name=Dolbadarn Castle}}

        == Do ==
        {{do|name=Snowdon Mountain Railway|content=a narrow-gauge rack railway to the summit}}
        {{listing|type=do|name=Llanberis Lake Railway|content=steam trains along Llyn Padarn}}

        == Eat ==
        {{eat|name=Pete's Eats|content=a climbers' café}}
        {{eat|name=Caban|content=local kitchen}}

        == Drink ==
        {{drink|name=The Heights|content=climbers' bar}}

        == Sleep ==
        {{sleep|name=YHA Llanberis|content=hostel above the lake}}

        {{guidecity}}
        {{IsPartOf|Snowdonia}}
    """.trimIndent()

    // ---- articleSpecificity (lever 0) ----

    @Test
    fun `articleSpecificity reads a city status template as SPECIFIC`() {
        assertEquals(ArticleSpecificity.SPECIFIC, articleSpecificity(sampleWikitext))
        assertEquals(ArticleSpecificity.SPECIFIC, articleSpecificity("text {{outlinepark}} more"))
        assertEquals(ArticleSpecificity.SPECIFIC, articleSpecificity("{{usabletown}}"))
    }

    @Test
    fun `articleSpecificity reads a region or country status template as AGGREGATE`() {
        assertEquals(ArticleSpecificity.AGGREGATE, articleSpecificity("blah {{outlineregion}}"))
        assertEquals(ArticleSpecificity.AGGREGATE, articleSpecificity("{{guidecountry}}"))
    }

    @Test
    fun `articleSpecificity is UNKNOWN with no status template and ignores prose mentions`() {
        // "region" in prose (not as a {{…}} template) must not flip the result.
        assertEquals(ArticleSpecificity.UNKNOWN, articleSpecificity("A town in the wider region of nowhere."))
    }

    // ---- parseListings (lever A) ----

    @Test
    fun `parseListings pulls typed shorthand and generic listings with names and descriptions`() {
        val listings = parseListings(sampleWikitext)
        // parseListings does not dedupe (balanceListings does) — the {{marker}} duplicate means two.
        val castle = listings.first { it.name == "Dolbadarn Castle" && it.type == WikiSection.SEE && it.description.isNotBlank() }
        assertTrue("13th-century fortress" in castle.description, "wikilinks in content render to display text")
        assertTrue(listings.any { it.name == "Snowdon Mountain Railway" && it.type == WikiSection.DO })
        assertTrue(
            listings.any { it.name == "Llanberis Lake Railway" && it.type == WikiSection.DO },
            "generic {{listing|type=do}} must resolve its type from the type= param",
        )
    }

    @Test
    fun `parseListings drops sleep and other non-kept listing types`() {
        val listings = parseListings(sampleWikitext)
        assertTrue(listings.none { it.name == "YHA Llanberis" }, "Sleep listings must be dropped")
    }

    @Test
    fun `parseListings keeps a wikilink-piped name and does not split on its pipe`() {
        val one = parseListings("{{see|name=[[Tate St Ives|the Tate]]|content=a gallery}}")
        assertEquals(1, one.size)
        assertEquals("the Tate", one.first().name)
    }

    // ---- balanceListings (lever C) ----

    @Test
    fun `balanceListings caps Eat plus Drink combined`() {
        val listings = listOf(
            Listing("M1", WikiSection.EAT, ""), Listing("M2", WikiSection.EAT, ""),
            Listing("M3", WikiSection.EAT, ""), Listing("D1", WikiSection.DRINK, ""),
            Listing("S1", WikiSection.SEE, ""), Listing("S2", WikiSection.SEE, ""),
        )
        val out = balanceListings(listings, Random(1), eatDrinkCap = 2, maxCandidates = 99)
        val foodDrink = out.count { it.type == WikiSection.EAT || it.type == WikiSection.DRINK }
        assertEquals(2, foodDrink, "combined Eat+Drink must be capped at 2")
        assertEquals(2, out.count { it.type == WikiSection.SEE }, "non-capped kinds pass through")
    }

    @Test
    fun `balanceListings round-robins across kinds so one kind cannot dominate the head`() {
        // 6 Do (the Snowdonia railway-pull), 2 See: round-robin must interleave See early, not
        // emit all the Do first.
        val listings = (1..6).map { Listing("Do$it", WikiSection.DO, "") } +
            listOf(Listing("See1", WikiSection.SEE, ""), Listing("See2", WikiSection.SEE, ""))
        val out = balanceListings(listings, Random(1), maxCandidates = 4)
        assertTrue(out.any { it.type == WikiSection.SEE }, "a See item must appear within the first 4 despite 6 Do")
        assertTrue(out.count { it.type == WikiSection.DO } <= 3, "Do must not monopolise the capped head")
    }

    @Test
    fun `balanceListings dedupes by name`() {
        val listings = listOf(
            Listing("Castle", WikiSection.SEE, "a"),
            Listing("castle", WikiSection.SEE, "b"),   // same name, different case → one survives
        )
        assertEquals(1, balanceListings(listings, Random(1)).size)
    }

    // ---- cleanWikitext ----

    @Test
    fun `cleanWikitext strips markup links templates and collapses whitespace`() {
        assertEquals("the Tate gallery", cleanWikitext("the [[Tate St Ives|Tate]] gallery"))
        assertEquals("a fortress", cleanWikitext("a [[fortress]]"))
        assertEquals("bold and italic", cleanWikitext("'''bold''' and ''italic''"))
        assertEquals("kept", cleanWikitext("kept {{climate|jan=4}}  <ref>cite</ref>"))
    }

    // ---- extractSection ----

    @Test
    fun `extractSection returns the cleaned body under a level-2 heading`() {
        val understand = extractSection(sampleWikitext, "Understand")
        assertTrue("slate quarries" in understand, "Understand body should be captured + cleaned")
        assertFalse("Dolbadarn" in understand, "must stop at the next level-2 heading (See)")
    }

    // ── S81: the typed fields are PARSED, not binned ──────────────────────────────────────────────

    @Test
    fun `parseListings keeps the typed fields the census measured us throwing away`() {
        // S79 field census over 1,168 listings: address 78%, lat/long 67%, directions 43%, hours 41%,
        // price 35%, alt 17%, wikidata 9% — all parsed into a map and then dropped on the floor, while
        // S77 watched the model fabricate replacements for exactly this material.
        val wikitext = """
            {{see|name=Adler Planetarium|alt=Adler|address=1300 S DuSable Lake Shore Dr|lat=41.8663
            |long=-87.6069|directions=bus 146 from the Loop|hours=09:30-16:00|price=\$25
            |wikidata=Q632854|content=A domed planetarium with a scale model of the solar system.}}
        """.trimIndent()
        val l = parseListings(wikitext).single()
        assertEquals("Adler Planetarium", l.name)
        assertEquals("Adler", l.alt)
        assertEquals("1300 S DuSable Lake Shore Dr", l.address)
        assertEquals(41.8663, l.lat)
        assertEquals(-87.6069, l.lng)
        assertEquals("bus 146 from the Loop", l.directions)
        assertEquals("09:30-16:00", l.hours)
        assertEquals("Q632854", l.wikidata)
        assertTrue(l.description.contains("solar system"), "the description still parses as before")
    }

    @Test
    fun `a listing with no typed fields parses them as null never as zero coordinates`() {
        // 0.0 would silently place the listing in the Gulf of Guinea rather than nowhere.
        val l = parseListings("{{do|name=the old water tower|content=Climb it.}}").single()
        assertNull(l.address)
        assertNull(l.lat)
        assertNull(l.lng)
        assertNull(l.hours)
        assertNull(l.alt)
    }

    @Test
    fun `alt is not duplicated into the name slot when it was already promoted`() {
        // When `name` is absent the parser promotes `alt` to be the name; carrying it in both slots
        // would make a native-script listing look like it has a translation of itself.
        val l = parseListings("{{eat|alt=\u0e2b\u0e2d\u0e44\u0e17\u0e22|content=A food hall.}}").single()
        assertEquals("\u0e2b\u0e2d\u0e44\u0e17\u0e22", l.name, "alt is promoted to the name when there is no name")
        assertNull(l.alt, "already promoted to the name — not repeated as an alternate")
    }

    // ── S82 — the ported stop-description cap (`fetch_context.cap_desc`) ──────────────────────
    //
    // The app cut every description at a flat 160 chars; the harness the scaffolds were tuned
    // against cut STOPS at a sentence boundary under a 500-char / 3-sentence budget, and kept 160
    // for eateries only. Measured on the S79 arm-B feed: 78% of the stop descriptions actually fed
    // were longer than 160 chars (median 267), so the app was feeding ~60% of the tuned material,
    // cut mid-word.

    @Test
    fun `capStopDescription passes a description through whole when it fits the budget`() {
        // The 3-sentence rule only engages past the char budget: under it, nothing is dropped.
        val d = "A small harbour museum. It has four rooms. The lamp room is upstairs. The keeper's log is on show."
        assertEquals(d, capStopDescription(d), "under 500 chars, four sentences survive intact")
    }

    // A REAL Wikivoyage description from the spike's own cache (564 chars), with the expected
    // output taken from running `fetch_context.cap_desc` on it — so this pins the port, not my
    // reading of it.
    private val franciscanMonastery =
        "The Franciscan Monastery is home to a magnificent Italianate church and flower gardens, " +
            "ringed by a Rosary Portico of 15 chapels with the Angelic Greeting written in 200 " +
            "languages. The lower gardens are more kitschy— the monastery's founders, in the late " +
            "nineteenth century, set out to create a Holy Land in America, and commissioned the " +
            "construction of replicas of overseas holy sites, including the Roman Catacombs, The " +
            "Grotto of Massabielle in Lourdes, the Grotto of the Nativity, and other assorted " +
            "reproductions. A fine place to stroll, read, and contemplate."

    @Test
    fun `capStopDescription cuts at a sentence boundary where the flat cut severed a word`() {
        val capped = capStopDescription(franciscanMonastery)
        assertEquals(
            "The Franciscan Monastery is home to a magnificent Italianate church and flower gardens, " +
                "ringed by a Rosary Portico of 15 chapels with the Angelic Greeting written in 200 languages.",
            capped,
            "adding the second sentence would breach 500 chars, so the cut lands after the first",
        )
        assertTrue(capped.endsWith("."), "a cut description still ends on a finished sentence")
        assertTrue(
            franciscanMonastery.take(160).endsWith("writt"),
            "whereas the flat 160-char cut this replaces landed mid-word",
        )
    }

    @Test
    fun `capStopDescription keeps the first sentence even when it alone exceeds the budget`() {
        // A truncated identity fact is worse than a long one — so the floor is one whole sentence.
        val d = "The museum " + "and its collection of maps ".repeat(30) + "fills the old customs house."
        assertTrue(d.length > 500)
        assertEquals(d, capStopDescription(d), "one sentence, kept whole")
    }

    @Test
    fun `capStopDescription bounds a long run of short sentences to three even below 160 chars`() {
        // The budget is sentences OR chars, whichever bites first, so the cap is not monotonic in
        // the flat one: a rambling list of short sentences yields LESS than a 160-char cut would.
        // Faithful to `cap_desc`, and worth pinning so nobody "fixes" it into a max().
        val d = "A covered market hall. " + "Stalls run the full length. ".repeat(20)
        assertTrue(d.length > 500)
        val capped = capStopDescription(d)
        assertEquals("A covered market hall. Stalls run the full length. Stalls run the full length.", capped)
        assertTrue(capped.length < 160)
    }

    // ── S157 — the cap splits with `rungSentences`, so a dotted abbreviation is not a sentence end ──
    //
    // Both are REAL near-pin descriptions from the record (S113 Virgin Gorda, S105 Madison), and both
    // `before` values are what `StopCapCorpusRead` measured the cap feeding BEFORE the change — so these
    // pin the change, not my reading of it. Over 13,580 recorded descriptions the cut moved on 262 and
    // fragments ending on an abbreviation went 134 → 0.

    private val stUrsula =
        "St. Ursula's Church is a Catholic church in The Valley on the island of in the British Islands. " +
            "The Church is dedicated to St. Ursula. It follows the Roman or Latin rite and is within diocese of " +
            "Saint John's-Basseterre. It stands out as having a prime location because it is built on a hill on " +
            "the road to the tourist attraction of The Baths near the marina. The congregation completed " +
            "construction of the church in 1989. The parish supports various local activities such as " +
            "religious education, youth ministry, music ministry and Catholic Community Center."

    @Test
    fun `capStopDescription no longer ends a feed on an abbreviation's dot`() {
        val before = "St. Ursula's Church is a Catholic church in The Valley on the island of in the British " +
            "Islands. The Church is dedicated to St."
        val capped = capStopDescription(stUrsula)
        assertTrue(capped != before, "the S156 cut fed 'dedicated to St.' as the third sentence")
        assertEquals(
            "St. Ursula's Church is a Catholic church in The Valley on the island of in the British Islands. " +
                "The Church is dedicated to St. Ursula. It follows the Roman or Latin rite and is within diocese " +
                "of Saint John's-Basseterre.",
            capped,
        )
    }

    private val burrowsPark =
        "Burrows Park Effigy Mound and Campsite is an archaeological site in Burrows Park in , Wisconsin. " +
            "The site includes a bird-shaped effigy mound with an 128-foot (39 m) wingspan; it once included a " +
            "fox-shaped mound as well, though it has been destroyed. The mound was built by Mound Builders " +
            "during the Late Woodland period, likely between 700 and 1200 A.D. The Mound Builders used effigy " +
            "mounds as burial sites, and bird-shaped mounds represented sky spirits in their religion; effigies " +
            "of other animals were used to represent different elements. A 1934 restoration project repaired " +
            "vandalism to the mound and cleaned up its surroundings."

    @Test
    fun `an abbreviation that ends a real sentence merges it with the next and it drops out whole`() {
        // S107's accepted false negative, measured on the stop cap: `A.D.` no longer terminates, the
        // merged sentence overruns 500 chars, and the cap feeds two whole sentences instead of a
        // third that ended on `1200 A.` — less, never a fragment.
        val capped = capStopDescription(burrowsPark)
        assertTrue(capped.endsWith("though it has been destroyed."), capped)
        assertTrue(!capped.contains("1200 A."), "the S156 cut fed 'between 700 and 1200 A.'")
    }

    // S121 Barentsburg's near pin, cut to its first four sentences (still over budget). Before S157 the
    // cap fed `It covers an areas of 16.` — a decimal point read as a sentence end, 103 of 2,777 capped
    // descriptions; after, 0.
    private val festningen =
        "Festningen Geotope Protected Area (Norwegian: Festningen geotopvernområde) is located at the " +
            "outermost edge of Grønfjorden's mouth to Isfjorden on Nordenskiöld Land, Spitsbergen in Svalbard, " +
            "Norway. The profile is a cliff which runs along the coast from Kapp Starostin to Festningsodden. " +
            "It covers an areas of 16.6 square kilometres (6.4 sq mi), of which 14 square kilometres (5.4 sq mi) " +
            "is on land and 3 square kilometres (1.2 sq mi) in the sea. is the closest settlement, located 6 " +
            "kilometres (4 mi) away, across Grønfjorden."

    @Test
    fun `capStopDescription does not end a feed on a decimal point`() {
        val capped = capStopDescription(festningen)
        assertTrue(festningen.length > 500)
        assertTrue(!capped.endsWith("areas of 16."), "the S156 cut fed 'It covers an areas of 16.'")
        assertTrue(capped.endsWith("3 square kilometres (1.2 sq mi) in the sea."), capped)
    }

    @Test
    fun `a stop and an eatery render under the two different budgets the harness fed`() {
        val stop = renderListingLine(Listing("Franciscan Monastery", WikiSection.SEE, franciscanMonastery))
        val eatery = renderEateryLine(Listing("Franciscan Monastery", WikiSection.EAT, franciscanMonastery))
        assertTrue(stop.endsWith("in 200 languages."), "the stop keeps a whole sentence")
        assertTrue(eatery.endsWith("Greeting writt"), "the eatery keeps the harness's flat 160-char cut")
        assertEquals("Franciscan Monastery", renderListingLine(Listing("Franciscan Monastery", WikiSection.SEE, "")))
    }

    // ── S106: a File link becomes its caption, TERMINATED ────────────────────────────────────────

    /**
     * The S106 playtest's country clue. `[[File:…|thumb|The Appalachian Mountains in Georgia]]` was
     * flattened by the generic piped-wikilink rule into the bare, unterminated string
     * `thumb|The Appalachian Mountains in Georgia`, which fused to the next paragraph — and the model
     * made the caption the SUBJECT of the country's climate sentence, telling a player looking for
     * San Francisco about Georgia.
     */
    @Test
    fun `a caption does not weld to the sentence after it`() {
        // VERBATIM from the live `United States` article's ===Climate=== section — the bytes that
        // produced the S106 clue, not a paraphrase of them. The caption holds two nested wikilinks,
        // which is why the generic piped rule could not span it: `[^\]]*` stops at the first `]`.
        // 53 of that article's 65 File links carry an unterminated caption.
        val out = cleanWikitext(
            "===Climate===\n" +
                "[[File:Craggy Gardens-27527.jpg|thumb|The [[Appalachian Mountains]] in [[Georgia (state)|Georgia]]]]\n\n" +
                "In short, much of the contiguous U.S. has climates ranging between '''subtropical''' in the south.",
        )
        assertFalse(out.contains("Georgia In short"), "caption welded to the next sentence: $out")
        assertTrue(out.contains("The Appalachian Mountains in Georgia. In short"), out)
        assertFalse(out.contains("thumb"), out)
        assertFalse(out.contains("]"), out)
    }

    /**
     * The caption is the LAST unnamed parameter, not the first — `thumb|right|410px|Map of the
     * Borobudur area` has three format keywords ahead of it. Measured on the corpus: 108 recorded
     * openers were fed the literal token `thumb|`, so this is the shipping surface, not a corner.
     */
    @Test
    fun `format keywords never reach the text`() {
        val out = cleanWikitext("[[File:Borobudur.jpg|thumb|right|410px|Map of the Borobudur area]] The only practical means of getting around is on foot.")
        assertFalse(out.contains("thumb"), out)
        assertFalse(out.contains("410px"), out)
        assertTrue(out.startsWith("Map of the Borobudur area."), out)
    }

    /** A named parameter is not a caption either — `upright=1.5` sat in front of a real one. */
    @Test
    fun `a named parameter is not mistaken for the caption`() {
        val out = cleanWikitext("[[File:Park.jpg|thumb|upright=1.5|The national park and some surrounding areas.]]")
        assertEquals("The national park and some surrounding areas.", out)
    }

    /** An already-terminated caption keeps its own terminator rather than collecting a second. */
    @Test
    fun `a terminated caption is not terminated twice`() {
        assertEquals(
            "A typical orange grove near Sebring.",
            cleanWikitext("[[File:Grove.jpg|thumb|A typical orange grove near Sebring.]]"),
        )
    }

    /**
     * A caption routinely contains its own wikilinks, and the old `[^\]]*` capture could not span
     * them — the second way the flattening failed, and the one that leaves half a File link in the
     * prose rather than merely welding it.
     */
    @Test
    fun `a caption containing a wikilink is still extracted whole`() {
        val out = cleanWikitext("[[File:Metro.jpg|thumb|Map of the [[Madrid Metro|metro]] network]] Madrid proudly sports one of the best.")
        assertTrue(out.startsWith("Map of the metro network."), out)
        assertFalse(out.contains("["), out)
    }

    /** An image with no caption leaves nothing behind — not a stray full stop, not a pipe. */
    @Test
    fun `an image with no caption contributes nothing`() {
        assertEquals(
            "Walking is the easiest method here.",
            cleanWikitext("[[File:Chairs.jpg|thumb|300px]] Walking is the easiest method here."),
        )
    }



    /**
     * S106 — the batch's own finding, pinned. `Cepelinai or "Zeppelins"` is a caption whose meaning
     * is in the photograph; fed as prose the model wrote *"the local airship, known as a Cepelinai,
     * is commonly used for transport"*. It is a potato dumpling. Two of four caption-fed clues in the
     * batch confabulated this way, so at the upper rungs the caption goes.
     */
    @Test
    fun `an upper rung drops the caption instead of feeding it as prose`() {
        // VERBATIM from the live `Lithuania` article's == Eat == section, spaces around the pipes and
        // all — the bytes that produced the airship.
        val wikitext = "== Eat ==\n" +
            "[[File:Cepelinai Sauce.JPG | thumb | 300px | Cepelinai or \"Zeppelins\" ]]\n" +
            "Lithuanians like their meat, and eagerly consume all parts of the pig."
        val dropped = extractSection(wikitext, "Eat", dropCaptions = true)
        assertFalse(dropped.contains("Cepelinai"), dropped)
        assertFalse(dropped.contains("Zeppelins"), dropped)
        assertTrue(dropped.startsWith("Lithuanians like their meat"), dropped)
    }

    /** And the default is unchanged, because nothing has measured captions on the other surfaces. */
    @Test
    fun `by default the caption is still kept terminated`() {
        val kept = cleanWikitext("[[File:Grove.jpg|thumb|A typical orange grove near Sebring]] Florida is warm.")
        assertTrue(kept.startsWith("A typical orange grove near Sebring."), kept)
    }


    // ── S106: a template that renders a VALUE is not one that renders nothing ────────────────────

    /**
     * VERBATIM from the live `United States` article. Deleting `{{f|…}}` like metadata left the
     * sentence with its frame and no number, and the S106 batch's clue filled the holes it was handed
     * with `"exceeding 90°F"`, `"105°F or higher"`, `"120°F"` — none of which is in the article.
     */
    @Test
    fun `a deleted value template no longer leaves a hole for the model to fill`() {
        val out = cleanWikitext(
            "Temperatures over {{f|100}} sometimes invade the Midwest and Great Plains, " +
                "with all time records as high as {{f|115}}.",
        )
        assertEquals(
            "Temperatures over 100 °F sometimes invade the Midwest and Great Plains, " +
                "with all time records as high as 115 °F.",
            out,
        )
    }

    /**
     * **One unit, never the conversion.** The real templates render both — `{{c|20}}` is
     * `20 °C (68 °F)` — and the S106 batch already produced *"fell between 20°C and 68°F"* from prose
     * of that shape: one temperature read as a range. Handing over the second number would trade a
     * hole for a fake range.
     */
    @Test
    fun `only the primary unit is rendered`() {
        assertEquals("A warm 20 °C in July.", cleanWikitext("A warm {{c|20}} in July."))
        assertFalse(cleanWikitext("A warm {{c|20}} in July.").contains("68"))
        assertFalse(cleanWikitext("Over {{f|100}}.").contains("38"))
    }

    /** Distance and area, and a negative value, which the temperature templates really do carry. */
    @Test
    fun `distance area and negative values render`() {
        assertEquals("It is 5 km away.", cleanWikitext("It is {{km|5}} away."))
        assertEquals("Some 10 km² of it.", cleanWikitext("Some {{km2|10}} of it."))
        assertEquals("Down to -20 °F.", cleanWikitext("Down to {{f|-20}}."))
        assertEquals("About 100 ft up.", cleanWikitext("About {{convert|100|ft|m}} up."))
    }

    /** Metadata templates are still deleted — a hole is the right outcome for them. */
    @Test
    fun `metadata templates are still deleted`() {
        assertEquals("A book.", cleanWikitext("A book.{{isbn|9780306406157}}"))
        assertEquals("A place.", cleanWikitext("{{see also|Elsewhere}}A place."))
        // Currency is deliberately NOT rendered — S102 measured a clue spending half its words on a
        // price list, and a currency symbol is a typed forbidden term at some rungs.
        assertFalse(cleanWikitext("Costs {{sek|100}} here.").contains("100"))
    }

    /** `{{snd}}` renders a spaced dash; deleting it welded the words either side together. */
    @Test
    fun `a spaced-dash template does not weld its neighbours`() {
        assertEquals("Berlin – Munich", cleanWikitext("Berlin{{snd}}Munich"))
    }

    // ── S123, HTML entities ──────────────────────────────────────────────────────────────────────

    @Test
    fun `an HTML entity is decoded before it can reach a fed slice`() {
        // The Fox Glacier playtest served this clue verbatim, entity and all. The source is the
        // wikitext, so the model was fed it and copied it — the same failure mode as an excision's
        // hole. Decoding at the fetch fixes the feed and the output together.
        assertEquals(
            "I drove down Cook Flat Rd for 10 km west of the township.",
            cleanWikitext("I drove down Cook Flat Rd for 10&nbsp;km west of the township."),
        )
    }

    @Test
    fun `entity decoding is closed and ordered and never guesses`() {
        // Numeric and hex references are general and safe.
        assertEquals("café — 20°C", cleanWikitext("caf&#233; &mdash; 20&#xB0;C"))
        // An entity we do not know is LEFT ALONE. A wrong expansion is a silent content change, and
        // a bare & is legitimate prose.
        assertEquals("Fish &frobnicate; Chips & Peas", cleanWikitext("Fish &frobnicate; Chips & Peas"))
        // `amp` decodes last, so text that literally says `&nbsp;` still says it.
        assertEquals("write &nbsp; for a hard space", cleanWikitext("write &amp;nbsp; for a hard space"))
        // Out of range is not a code point, so it stays as written.
        assertEquals("&#1114112;", cleanWikitext("&#1114112;"))
    }
}
