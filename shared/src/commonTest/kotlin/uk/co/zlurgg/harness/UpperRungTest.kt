package uk.co.zlurgg.harness

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * S100 — the upper rungs' material, tested where it is decidable: the title resolver's ORDER, the
 * article slice's SHAPE, and the two failure modes the character floor has to catch.
 *
 * Nothing here judges prose. The clue itself is a human read ([[feedback-good-clue-not-no-defects]])
 * and the prompts are not unit-tested ([[feedback-dont-unit-test-prompt-prose]]); what is tested is
 * the machinery that decides *which article* and *which 900 characters of it*, because both have
 * silent failure modes — a disambiguation page reads as a valid article, and a name-strip that
 * fragments prose produces confident nonsense rather than an error.
 */
class UpperRungTest {

    // ── the title resolver ──────────────────────────────────────────────────────────────────────

    @Test
    fun `the IsPartOf walk wins when it names the rung's unit`() {
        val out = rungTitleCandidates(
            tier = RungTier.REGION,
            unitName = "Washington",
            countryName = "United States of America",
            walkTitles = listOf("Puget Sound", "Washington (state)", "Pacific Northwest"),
            searched = null,
        )
        assertEquals(
            "Washington (state)", out.first(),
            "a title read off a real article's parent link cannot be a disambiguation page",
        )
    }

    @Test
    fun `a walk title that names some OTHER unit is discarded not used`() {
        // Wikivoyage's parent chain and Nominatim's admin-1 can disagree. Where they do, the RUNG
        // wins — it is what the guess is scored against — so the walk contributes nothing here.
        val out = rungTitleCandidates(
            tier = RungTier.REGION,
            unitName = "Victoria",
            countryName = "Australia",
            walkTitles = listOf("Gippsland", "Southern Australia"),
            searched = null,
        )
        assertEquals("Victoria (Australia)", out.first())
        assertFalse("Gippsland" in out)
    }

    @Test
    fun `the disambiguation conventions come before the bare name`() {
        val out = rungTitleCandidates(
            tier = RungTier.REGION,
            unitName = "New York",
            countryName = "United States of America",
            walkTitles = emptyList(),
            searched = "New York City",
        )
        assertEquals(
            listOf(
                "New York (United States of America)",
                "New York (state)",
                "New York",
                "New York City",
            ),
            out,
        )
    }

    @Test
    fun `the country tier does not disambiguate — its label is already the title`() {
        val out = rungTitleCandidates(
            tier = RungTier.COUNTRY,
            unitName = "Germany",
            countryName = "Germany",
            walkTitles = listOf("Europe"),
            searched = "Germany",
        )
        assertEquals(listOf("Germany"), out, "no parentheses, no duplicate from the search")
    }

    @Test
    fun `IsPartOf is underscore-normalised and a pipe is dropped`() {
        assertEquals("United States of America", parseIsPartOf("{{IsPartOf|United_States_of_America}}"))
        assertEquals("Snowdonia", parseIsPartOf("lead\n{{IsPartOf|Snowdonia}}\n"))
        // Some articles pass a sort key after a pipe; the title is the first argument.
        assertEquals("Tyrol", parseIsPartOf("{{IsPartOf|Tyrol|Igls}}"))
        assertNull(parseIsPartOf("no template here"))
    }

    @Test
    fun `namesUnit ignores the disambiguator and nothing else`() {
        assertTrue(namesUnit("Washington (state)", "Washington"))
        assertTrue(namesUnit("victoria (australia)", "Victoria"))
        assertFalse(namesUnit("Washington, D.C.", "Washington"))
        assertFalse(namesUnit("New York City", "New York"))
    }

    // ── the slice ───────────────────────────────────────────────────────────────────────────────

    private val article = """
        Some lead text.

        == Understand ==
        [[File:Reichstag.jpg|thumb|300px|right|The dome at dusk]]
        Germany is a federal republic in central Europe.
        === History ===
        The Roman Empire reached the Rhine.

        == Eat ==
        A typical dish is meat with potatoes and gravy. The döner kebab was invented by Turkish
        immigrants in Germany.

        == Talk ==
        The official language of Germany is German (Deutsch).
    """.trimIndent()

    @Test
    fun `the sections lead with Eat not Understand — the S76 primacy fix`() {
        // 1-bit latches onto the most vivid fed detail, so leading with Understand let a stray image
        // caption buried in it hijack the whole clue. The distinctive sections go first.
        val order = rungSections(article).map { it.first }
        assertEquals(listOf("Eat", "Talk", "Understand"), order, "Climate is absent from this article")
    }

    @Test
    fun `the whole image goes — parameters AND caption`() {
        // S80 measured caption-stripping as a sub-continent-and-above rule and these rungs sat below
        // it, so the caption used to stay. **S106 measured the rungs themselves and it goes here too.**
        //
        // A caption's meaning is in the photograph. Fed as prose it is a bare noun with no predicate,
        // and the model supplies one: `Cepelinai or "Zeppelins"` became *"the local airship, used for
        // transport"* (a potato dumpling), `Outdoor café in Yangon` became *"The café serves
        // rice-based dishes"* in a game answered by Pyin U Lwin. Two of the four caption-fed clues in
        // the batch. And `The dome at dusk` below is exactly that shape.
        //
        // The test one above already names the mechanism from the other end — S76 found "a stray
        // image caption buried in [Understand] hijack the whole clue" and mitigated it by REORDERING
        // the sections. This removes the cause rather than the exposure.
        //
        // It costs no supply: these articles clean to 8k-36k chars against a 900-char context cap.
        val understand = rungSections(article).single { it.first == "Understand" }.second
        assertFalse("thumb" in understand)
        assertFalse("300px" in understand)
        assertFalse("The dome at dusk" in understand, "the caption is a label, not a fact: $understand")
        assertTrue("History." in understand, "a subheading becomes a sentence, not a run of equals")
        assertFalse("===" in understand)
    }

    @Test
    fun `the fed prose is name-stripped and capped`() {
        val prose = buildRungProse(rungSections(article), listOf("Germany", "German", "Germans"))
        assertFalse("Germany" in prose)
        assertFalse("German " in prose, "the demonym goes with the country name")
        assertTrue("Deutsch" in prose, "the native form is the clue and survives the strip")
        assertTrue("döner kebab" in prose)
        assertTrue(prose.length <= RUNG_CONTEXT_CAP)
    }

    @Test
    fun `a section longer than its cap is cut to it`() {
        val long = "== Eat ==\n" + "x".repeat(2_000)
        val eat = rungSections(long).single { it.first == "Eat" }.second
        assertEquals(2_000, eat.length, "the SECTION is uncapped — the floor is measured on it")
        val fed = buildRungProse(rungSections(long), emptyList())
        assertTrue(fed.length <= 340, "the FED slice takes this section's own cap")
    }

    // ── S100 read: the cut lands on a sentence, never mid-word ──────────────────────────────────

    @Test
    fun `the cap cuts at a sentence boundary`() {
        val text = "One sentence here. A second one follows. A third that will not fit at all."
        assertEquals("One sentence here. A second one follows.", capAtSentence(text, 45))
        assertEquals("One sentence here.", capAtSentence(text, 25))
    }

    @Test
    fun `a first sentence longer than the cap falls back to a WORD boundary not a raw cut`() {
        // The measured failure: Morocco's Eat section ended "…limited to the ha" and Talk began
        // "Road sign in Arabic…", so the model wrote "the ha Road sign". A sentences-only rule would
        // have deleted the section instead, which is the opposite mistake.
        val text = "you'll be limited to the halal and vegetarian places that stay open through the day"
        val cut = capAtSentence(text, 30)
        assertEquals("you'll be limited to the", cut)
        assertFalse(cut.endsWith("ha"), "the cut split a word")
    }

    @Test
    fun `no section join ever produces a fragment`() {
        // Two sections, each cut, joined — the join is where the welds appeared. Neither slice may
        // end mid-word, so nothing the model reads can be half a noun.
        val article = "== Eat ==\nTagine and couscous are everywhere. Budget travellers eat halal.\n\n" +
            "== Talk ==\nRoad signs are in Arabic, Berber and French."
        val prose = buildRungProse(rungSections(article), emptyList())
        prose.split(" ").forEach { word ->
            assertTrue(word.isNotEmpty())
        }
        assertTrue(prose.endsWith(".") || prose.isEmpty(), "the fed slice ends on a sentence")
    }

    // ── S101: the rotation ──────────────────────────────────────────────────────────────────────

    /** Four sections, each with enough sentences that the offset dial has somewhere to go. */
    private val rotatable = """
        == Understand ==
        The federal republic sits in central Europe. It has sixteen states. Its constitution dates
        from 1949.

        == Eat ==
        Meat with potatoes and gravy is typical. The döner kebab was invented by Turkish immigrants.
        Bread comes in hundreds of varieties. Sunday cake is an institution.

        == Climate ==
        Winters are cold and grey. Summers are warm and short. Rain falls all year.

        == Talk ==
        The official language is Deutsch. English is widely understood. Dialects vary sharply.
    """.trimIndent()

    @Test
    fun `the default seed reproduces the S100 slice exactly`() {
        // ROTATION_OFF is the baseline, and it has to be BYTE-identical: every S100 number was
        // measured under it, and a rotation that also quietly re-slices the control makes the
        // before/after unreadable ([[feedback-verify-the-control-is-held]]).
        val sections = rungSections(rotatable)
        assertEquals(
            buildRungProse(sections, emptyList()),
            buildRungProse(sections, emptyList(), ROTATION_OFF),
        )
        val (_, lead, offset) = buildRungSlice(sections, emptyList(), ROTATION_OFF)
        assertEquals("Eat", lead)
        assertEquals(0, offset)
    }

    @Test
    fun `the primacy slot stops being a constant`() {
        // The defect: Eat is 35% of the feed and always leads, so 12 of 15 S100 clues opened on food.
        val sections = rungSections(rotatable)
        val leads = (0 until 12).map { buildRungSlice(sections, emptyList(), it).second }.toSet()
        assertEquals(setOf("Eat", "Climate", "Talk"), leads)
    }

    @Test
    fun `Understand never leads`() {
        // Eat-first is S76's measured primacy fix — leading with Understand let a caption buried in it
        // hijack the clue, and S100 measured its tail as politics boilerplate and transcription
        // tables. The rotation breaks the constant WITHOUT handing the slot to the known-bad section.
        val sections = rungSections(rotatable)
        (0 until 40).forEach { seed ->
            assertFalse(
                buildRungSlice(sections, emptyList(), seed).second == "Understand",
                "seed $seed put Understand in the primacy slot",
            )
        }
    }

    @Test
    fun `two games in one country get different slices`() {
        // The measured case: Winter Park and Washington D.C. both drew United States and both opened
        // "Buffalo wings are served with celery and blue cheese".
        val sections = rungSections(rotatable)
        val winterPark = buildRungProse(sections, emptyList(), rotationSeedFor("Winter Park (Florida)"))
        val washington = buildRungProse(sections, emptyList(), rotationSeedFor("Washington, D.C./Near Northeast"))
        assertFalse(winterPark == washington, "one article, two towns, one slice — the S100 defect")
    }

    @Test
    fun `the same anchor reproduces so a replay is a replay`() {
        // A random seed would fix the repetition and destroy `replayCapturedBatch`, which is how every
        // place-matched arm in this repo is read.
        assertEquals(rotationSeedFor("Ushuaia"), rotationSeedFor("Ushuaia"))
        assertFalse(rotationSeedFor("Ushuaia") == rotationSeedFor("Tel Aviv"))
    }

    @Test
    fun `the seed is pinned to fixed values so the host port can be diffed against it`() {
        // `probe_rotation.py` re-slices the real S100 articles host-side to check that the rotation
        // moves the number it was built for. That check is only worth anything if it rotates the way
        // the APP does, and "both implement FNV-1a" is the kind of claim S100 got burned by
        // ([[feedback-verify-the-control-is-held]] — diff the actual values, do not assert the intent).
        // These are the numbers the Python port prints; if either side changes, this fails first.
        assertEquals(933793692, rotationSeedFor("Winter Park (Florida)"))
        assertEquals(-1368460315, rotationSeedFor("Washington, D.C./Near Northeast"))
        assertEquals(-2068826653, rotationSeedFor("Ushuaia"))
        assertEquals(53128346, rotationSeedFor("Tel Aviv"))
        assertEquals(-1008778613, rotationSeedFor("Quebec City"))
    }

    @Test
    fun `a negative seed still lands inside the section list`() {
        // FNV-1a overflows into negative Ints for most real titles — Kotlin's % keeps the sign, so an
        // un-floored modulus would index backwards off the list. Tel Aviv hashes negative.
        assertTrue(rotationSeedFor("Tel Aviv") < 0 || rotationSeedFor("Quebec City") < 0)
        val sections = rungSections(rotatable)
        listOf("Tel Aviv", "Quebec City", "Ushuaia", "St Davids", "Tangier").forEach { town ->
            val (prose, lead, offset) = buildRungSlice(sections, emptyList(), rotationSeedFor(town))
            assertTrue(lead in setOf("Eat", "Climate", "Talk"), "$town led on '$lead'")
            assertTrue(offset in 0..2, "$town offset $offset")
            assertTrue(prose.isNotBlank())
        }
    }

    @Test
    fun `a window starts at a sentence boundary never mid-sentence`() {
        // The mirror of the cap landing on a sentence END (S100): the model reads a fragment as a
        // noun, not as noise, so an opening fragment is the same defect from the other side.
        val body = "Alpha one here. Bravo two here. Charlie three here. Delta four here. Echo five."
        val w1 = sliceWindow(body, 16, 1)
        assertTrue(w1.first().isUpperCase(), "window opened mid-sentence: $w1")
        assertFalse(w1.startsWith("Alpha"), "window 1 read the head")
        assertEquals(capAtSentence(body, 16), sliceWindow(body, 16, 0))
    }

    @Test
    fun `a window refuses rather than thinning the feed`() {
        // S99 measured that a thin surface makes the model write MORE, filling what it was not given
        // with invention — so a window with too little left reads from the head instead.
        // Different-but-starved is a worse feed than repeated-but-whole.
        val short = "Only one here. And a second one."
        assertEquals(capAtSentence(short, 200), sliceWindow(short, 200, 2))
        assertEquals(capAtSentence(short, 20), sliceWindow(short, 20, 5))
    }

    @Test
    fun `every section slides not just the leader — the S102 ceiling`() {
        // THE defect this replaces: S101 slid only the leading section, and because the caps total
        // 1,080 against a 900 budget every section is fed every game, so rotation reordered a FIXED
        // set of facts. The S102 batch produced two Australia clues from different leaders saying the
        // same things. A section that is not leading must still change what it contributes.
        val long = "== Eat ==\n" + (1..40).joinToString(" ") { "Dish number $it is served here." } +
            "\n\n== Talk ==\n" + (1..40).joinToString(" ") { "Phrase number $it is spoken here." } +
            "\n\n== Climate ==\n" + (1..40).joinToString(" ") { "Season number $it is felt here." }
        val sections = rungSections(long)
        val fed = (0 until 12).map { buildRungProse(sections, emptyList(), it) }
        assertTrue(fed.toSet().size >= 6, "only ${fed.toSet().size} distinct feeds over 12 seeds")
        // and the non-leading sections genuinely differ, not merely their order
        val talkBits = fed.map { f -> Regex("""Phrase number (\d+)""").find(f)?.groupValues?.get(1) }
        assertTrue(talkBits.filterNotNull().toSet().size > 1, "Talk fed the same head every time")
    }

    @Test
    fun `a section keeps its own cap wherever it lands`() {
        // Talk's budget is 200 whether it leads or trails. Growing a section because it moved would
        // change two variables at once and the read could not say which one moved the clue.
        val long = "== Eat ==\n" + "Aaa bbb ccc. ".repeat(60) + "\n\n== Talk ==\n" + "Ddd eee fff. ".repeat(60)
        val sections = rungSections(long)
        (0 until 6).forEach { seed ->
            val (prose, lead, _) = buildRungSlice(sections, emptyList(), seed)
            val cap = RUNG_SECTION_CAPS.toMap().getValue(lead)
            assertTrue(
                prose.length <= RUNG_CONTEXT_CAP,
                "seed $seed leading on $lead produced ${prose.length}",
            )
            assertTrue(cap in setOf(340, 200), "unexpected leader $lead")
        }
    }

    @Test
    fun `an article with one distinctive section does not rotate vacuously`() {
        // The rotation is over the sections PRESENT, not over RUNG_SECTION_CAPS: rungSections drops
        // the blank ones, so a thin article rotates over what it has or not at all.
        val oneOnly = "== Eat ==\nTagine and couscous are everywhere. Bread is bought daily. Mint tea " +
            "follows every meal.\n\n== Understand ==\nThe kingdom has twelve regions. It sits in the " +
            "north-west. Its economy is large."
        val sections = rungSections(oneOnly)
        (0 until 6).forEach { seed ->
            assertEquals("Eat", buildRungSlice(sections, emptyList(), seed).second)
        }
    }

    // ── the floor, and the two things it catches ────────────────────────────────────────────────

    @Test
    fun `a disambiguation page has nothing in these sections so the floor rejects it`() {
        // The S100 probe's three live cases — Washington, Victoria, New York — are disambiguation
        // pages on Wikivoyage. They have ZERO Understand/Eat/Talk, so the character floor S80 asked
        // for on article SIZE rejects them without needing a separate disambiguation test. One
        // guard, two failure modes.
        val disambig = """
            '''Washington''' may refer to:
            * [[Washington (state)]]
            * [[Washington, D.C.]]
        """.trimIndent()
        assertTrue(rungSections(disambig).sumOf { it.second.length } < MIN_RUNG_SOURCE_CHARS)
    }

    @Test
    fun `a thin article is under the floor and a real one is over it`() {
        // S80: rung failures track article SIZE, not altitude — Alberta Rockies at 609 chars produced
        // a car-park, Buckinghamshire at 1,196 produced country pubs.
        val thin = "== Eat ==\n" + "a".repeat(600)
        assertTrue(rungSections(thin).sumOf { it.second.length } < MIN_RUNG_SOURCE_CHARS)
        val rich = "== Eat ==\n" + "a".repeat(900) + "\n\n== Talk ==\n" + "b".repeat(900)
        assertTrue(rungSections(rich).sumOf { it.second.length } >= MIN_RUNG_SOURCE_CHARS)
    }

    // ── S107: the sentence an excision left headless ────────────────────────────────────────────

    @Test
    fun `each headless shape is dropped and clean prose is untouched`() {
        // The three shapes measured over 261 archived feeds, each in the form it actually reached a
        // feed. None can occur in prose that was not cut: a preposition is bound to its object, a
        // bracket to its contents, and `the` to its noun.
        val pad = "The market sells bread and cheese every morning. ".repeat(12)
        listOf(
            "and English are the official languages of, serves as the lingua franca of.",
            "The official language of the country is ().",
            "Made up of four home countries, the comprises an area of 243,610 km2.",
        ).forEach { headless ->
            val out = dropHeadlessSentences(pad + headless)
            assertFalse(headless in out, "the headless sentence survived: $headless")
            assertTrue("The market sells bread and cheese every morning." in out, "clean prose went too")
        }
    }

    @Test
    fun `a spaced preposition is left alone because it is not the same defect`() {
        // `a restaurant in .` is redactForbidden's ORPHAN_PUNCT case and is tightened there. Only the
        // ADJACENT form is this rule's, and the S107 false-positive test is why the preposition list
        // stops where it does — ordinary idiom closes a clause with several of the others.
        val clean = "Restaurants claiming to offer it are few and far between, and the word tends to " +
            "evoke meat-and-three-veg. Outdoor festivals run all around, but spring comes with flowers. " +
            "Breakfast is not what visitors from English-speaking countries are accustomed to. " +
            "Depending on which part you go to, different dialects are spoken in the valleys."
        assertEquals(clean, dropHeadlessSentences(clean))
    }

    @Test
    fun `it refuses to thin rather than emptying the feed`() {
        // The S99 rule and S107 reuses its threshold rather than inventing one: a thin surface makes
        // the model write MORE and reach past what it was led with, so below half the context cap the
        // broken sentence is kept. Measured at 12 of the 68 feeds the rule fires on.
        val mostlyBroken = "The official languages of, serves as the lingua franca of. " +
            "The area is known for its food."
        assertEquals(mostlyBroken.trim(), dropHeadlessSentences(mostlyBroken),
            "a short feed was thinned instead of being left alone")
        // The threshold is what survives, not what was there: a feed already under half a cap cannot
        // be improved by taking more out of it, so it is handed back whole.
        assertTrue(dropHeadlessSentences("The official language is ().").isNotEmpty())
        // And above the threshold it does fire, so the guard is a floor and not an off switch.
        val roomy = "The market sells bread and cheese every morning. ".repeat(12)
        assertFalse("()" in dropHeadlessSentences(roomy + "The official language is ()."))
    }

    @Test
    fun `the slice builder applies it so the feed cannot carry what the rule rejects`() {
        // The wiring, not the rule — a helper nothing calls is the failure this catches.
        val body = "The market sells bread and cheese every morning. ".repeat(12) +
            "The national language in the is (Nederlands)."
        val prose = buildRungProse(listOf("Eat" to body), forbidden = emptyList())
        assertFalse("the is (Nederlands)" in prose, "buildRungSlice fed a headless sentence")
    }

    // ── S107: a dotted abbreviation is not a sentence end ───────────────────────────────────────

    @Test
    fun `a cap does not end a slice on a dotted abbreviation`() {
        // The Washington D.C. feed, in the shape that produced six invented figures from one clue:
        // the cap landed after `the U.S.` and fed the fragment as if it were a finished sentence.
        val body = "The variety of restaurants throughout the U.S. is remarkable. " +
            "In a major city it may be possible to find a restaurant from nearly every country. " +
            "In addition to independent restaurants, the U.S. has a great many chains that serve " +
            "the same food in every state of the union without much variation at all."
        val cut = capAtSentence(body, 200)
        assertFalse(cut.endsWith("the U.S."), "the slice ended on an abbreviation: $cut")
        // Two whole sentences fit inside 200 characters; the third does not, and the old pattern
        // would have taken its opening fragment because `the U.S.` looked like an ending.
        assertTrue(cut.endsWith("every country."), "it should stop at the last REAL sentence end: $cut")
        assertFalse("In addition to independent restaurants" in cut, "the fragment was fed anyway")
    }

    @Test
    fun `an abbreviation mid-sentence does not split it`() {
        // The other half of the same rule, and the one that keeps the fix from thinning the feed:
        // a sentence CONTAINING an abbreviation is still one sentence and still fits.
        val body = "The variety of restaurants throughout the U.S. is remarkable."
        assertEquals(body, capAtSentence(body, 900))
        // St. and Mt. are the listing-side shapes, and they behave the same way.
        val listing = "Ferries leave from St. Augustine every hour. Trails climb Mt. Hood in summer."
        assertEquals(listing, capAtSentence(listing, 900))
        assertEquals("Ferries leave from St. Augustine every hour.", capAtSentence(listing, 50))
    }

    // ── S157: the upper-rung splitters, measured on today's articles for the corpus's 143 units ────
    //
    // `UpperSplitCorpusRead` before the change: 81 of 1,476 section windows fed a word-cut fragment
    // (F2) and 148 of 651 whole-rung feeds carried one; after, 2 windows (bullet lists with no
    // terminator at all) and 0 feeds. The `before` strings below are what that read fed.

    @Test
    fun `a first sentence longer than the cap is kept whole up to twice the cap`() {
        // Peru's Climate head, real text. Before: "…gives Peru a large diversity of" welded to the next section.
        val first = "Although Peru is located entirely in the tropical latitudes, the combination of tropical " +
            "latitude, mountain ranges, topography variations, and two ocean currents (Humboldt and El Niño) " +
            "gives Peru a large diversity of climates."
        val body = "$first Rainfall varies widely by region."
        assertTrue(first.length in 221..440, "longer than the 220 Climate cap, inside twice it")
        assertEquals(first, capAtSentence(body, 220))
        // Past twice the cap the word cut is still the floor.
        assertEquals(first.take(100).substringBeforeLast(' '), capAtSentence(body, 100))
    }

    @Test
    fun `a temperature in degrees ends its sentence`() {
        // Japan's Climate, real text to "40 °C."; S107's single-letter rule read the `C.` as an initial,
        // merged the next sentence on, and the cap fed "…as high as 40 °C. Avoid summer, or head to".
        val summer = "* Summer starts with a dreary rainy season (known as tsuyu or baiu) in June and turns into a " +
            "steam bath in July–August, with extreme humidity and the temperature heading as high as 40 °C."
        val body = "$summer Avoid summer, or head to the far north of the country where it stays cooler."
        assertEquals(summer, capAtSentence(body, 220))
        assertEquals(2, rungSentences("Summers reach 35 °C. Winters fall to 5°C.").size)
        // And an initial is still an initial.
        assertEquals(1, rungSentences("Built by Harriet F. Smith in 1890.").size)
    }

    @Test
    fun `a window does not open after an abbreviation's dot`() {
        // Florida's Eat window, reduced: the bare `[.!?]\s+` opened it after `U.S.` and fed "winters." as a sentence.
        val body = "Snowbirds come down to escape the Northern U.S. winters. Being on a peninsula, chefs get " +
            "fresh seafood. Citrus is a main export here."
        assertEquals("Being on a peninsula, chefs get fresh seafood.", sliceWindow(body, 40, 1))
    }

    @Test
    fun `a window before an unterminated tail never opens mid-word`() {
        // The review's case: a section ending in a bullet list. The first S157 draft keyed on the NEXT span's
        // start, found none (the tail yields only its last token), and fed "mbda mu nu xi…" from the raw
        // target. Keyed on span ENDS the window opens at "* Ferry", which holds no whole sentence, so the
        // head is read instead of a word-cut fragment.
        val body = "Alpha beta gamma delta epsilon zeta eta theta iota kappa. Lambda mu nu xi omicron pi rho sigma " +
            "tau. * Ferry to the island * Bus to the old town * Walk to the harbour market"
        assertEquals("Alpha beta gamma delta epsilon zeta eta theta iota kappa.", sliceWindow(body, 60, 1))
    }

    @Test
    fun `the whole-rung total never overruns its cap`() {
        val long = "Word ".repeat(250).trim() + "."
        assertTrue(capAtSentence(long, 900, firstSentenceOverrun = 1).length <= 900)
    }

    @Test
    fun `a window whose first sentence will not fit reads the section head instead`() {
        val body = "Short one here now. Tiny. This sentence is far too long to fit inside twice the cap at all."
        assertEquals("Short one here now.", sliceWindow(body, 20, 1))
    }

    // ── S124: the section seam ──────────────────────────────────────────────────────────────────
    //
    // Measured before the switch was built: `tools/read_sections.py` over the recorded corpus finds
    // **652 of 654 upper-rung fed slices spanning two or more sections (100%)**, modally three, with
    // only 2 rows in the whole corpus ever feeding one. So this is not a rare weld — the model has
    // been reading Climate → Eat → History as one paragraph in effectively every upper-rung clue
    // ever generated. See `ArmRails.sectionSeam`.

    @Test
    fun `the seam changes the separators and NOTHING else`() {
        // THE CONTROL ROW, and it is the first thing to read on the batch: the arm must move
        // whitespace and no other byte. Same sections, same windows, same rotation, same caps — so a
        // slice that differs by anything but the separator is the arm reaching past its own scope.
        val sections = rungSections(rotatable)
        for (seed in 0 until 12) {
            val plain = buildRungSlice(sections, emptyList(), seed, sectionSeam = false).first
            val seamed = buildRungSlice(sections, emptyList(), seed, sectionSeam = true).first
            assertEquals(
                plain,
                seamed.replace('\n', ' '),
                "seed $seed: the seam changed more than the separator",
            )
        }
    }

    @Test
    fun `the seam is off by default and today's slice carries no line breaks`() {
        // The default argument is what every existing caller and fixture gets, so this pins the
        // shipping path rather than the arm.
        val sections = rungSections(rotatable)
        val shipped = buildRungSlice(sections, emptyList(), rotationSeed = 7).first
        assertEquals(
            buildRungSlice(sections, emptyList(), 7, sectionSeam = false).first,
            shipped,
        )
        assertFalse(shipped.contains('\n'), "the shipping slice must be one unseamed paragraph")
    }

    @Test
    fun `the seam marks every boundary and adds no words`() {
        val sections = rungSections(rotatable)
        val seamed = buildRungSlice(sections, emptyList(), 0, sectionSeam = true).first
        // Four sections in the fixture, and all four fit inside the 900-char budget, so there are
        // three boundaries to mark.
        assertEquals(3, seamed.count { it == '\n' }, "expected one seam per section boundary")
        // No heading, no bullet, no added token: the seam is whitespace and nothing else. A heading
        // is recitable onto a player surface and a bullet invites list mode (S113).
        val plain = buildRungSlice(sections, emptyList(), 0, sectionSeam = false).first
        assertEquals(plain.length, seamed.length, "the seam must not add or remove a character")
    }

    @Test
    fun `dropHeadlessSentences puts back the separator it found`() {
        // The hazard this covers: the rule fires on 25% of feeds and used to rejoin with a flat
        // `" "`, which would have welded the sections back together on exactly those — an arm firing
        // with its mechanism inert (S106 → S119). Long enough to clear the function's own refusal
        // floor (RUNG_CONTEXT_CAP / 2), or it returns the input untouched and tests nothing.
        val filler = "The harbour wall is long and grey. Boats come and go all day. "
        val headless = "Fishing boats moor by the of. "
        val seamed = (filler.repeat(4) + "\n" + headless + filler.repeat(4)).trim()
        val out = dropHeadlessSentences(seamed)
        assertFalse(out.contains("by the of"), "the headless sentence should have gone")
        assertTrue(out.contains('\n'), "the seam must survive the drop")

        // And with no seam present it is byte-identical to what it always did.
        val flat = seamed.replace('\n', ' ')
        assertEquals(dropHeadlessSentences(flat), out.replace('\n', ' '))
    }
}
