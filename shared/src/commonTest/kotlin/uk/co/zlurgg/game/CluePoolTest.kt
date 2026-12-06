package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.PlaceContext
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.harness.buildClueUserMessage
import uk.co.zlurgg.narrator.BonsaiPrompts

/**
 * S97 — the two pure decisions behind the town clue: **what it is fed**, and **what it may not say**.
 *
 * Both are worth testing off-device because both are silent when wrong. A pool that forgot to
 * subtract the opener produces a clue that repeats the day back at the player, which reads as a
 * fine clue; a forbidden set scoped to the whole answer refuses clues for naming a country the game
 * announced three bubbles earlier, and the symptom is a rung that quietly serves nothing.
 */
class CluePoolTest {

    private fun see(name: String, desc: String = "a place worth an afternoon") =
        Listing(name, WikiSection.SEE, desc)

    private fun eat(name: String, desc: String = "a place to eat") =
        Listing(name, WikiSection.EAT, desc)

    private fun pin(
        label: String,
        desc: String = "a landmark with an article",
        km: Double = 2.0,
        sitelinks: Int = 10,
    ) = NearPin(
        qid = "Q1", category = "museum", label = label, title = label,
        sitelinks = sitelinks, km = km, description = desc,
    )

    // ── the deal ─────────────────────────────────────────────────────────────────────────────────

    /** The whole town rung's worth of pools, with the production defaults. */
    private fun deal(
        menu: List<Listing> = emptyList(),
        reserved: List<NearPin> = emptyList(),
        fed: List<NearPin> = emptyList(),
        alreadyNamed: String = "",
        alreadySpent: Set<String> = emptySet(),
        answerNames: List<String> = emptyList(),
    ) = dealTownCluePools(reserved, fed, menu, alreadyNamed, alreadySpent, answerNames)

    // ── S106: an item whose own NAME hands the answer over is the LAST resort ────────────────────

    /**
     * The S106 playtest's second finding. `San Francisco Opera` was fed at the town rung of
     * `San Francisco/Civic Center-Tenderloin`, the model wrote it, and the player — who now had the
     * town's name in front of them — gave up four seconds later. The leak scan cleared it, correctly:
     * handed names are stripped before scanning, which is what lets *Whitstable Castle* through.
     *
     * The pin here is deliberately the NEARER of the two, so S105b's distance band would put it in
     * the lead. The demotion has to beat that ordering, not ride on it.
     */
    @Test
    fun `a pin whose name contains the town does not lead`() {
        val pools = deal(
            fed = listOf(
                pin("San Francisco Opera", km = 0.4, sitelinks = 40),
                pin("Alcatraz Island", km = 7.4, sitelinks = 65),
            ),
            answerNames = listOf("San Francisco", "Civic Center-Tenderloin"),
        )
        assertEquals("Alcatraz Island", pools[0].first().name)
    }

    /**
     * **Demoted, never dropped.** Measured over the corpus, dropping this class outright would leave
     * 4.1% of clue pools empty, and a silent rung is the worse failure — an anchor whose own name is
     * unavoidable is a structurally clueless class we accept rather than mute (D.C./National Mall).
     */
    @Test
    fun `it is still dealt when it is the only material`() {
        val pools = deal(
            fed = listOf(pin("Sedona Heritage Museum")),
            answerNames = listOf("Sedona"),
        )
        assertEquals(listOf("Sedona Heritage Museum"), pools[0].map { it.name })
    }

    /**
     * The COUNTRY's name is a different question, and 16.5% of fed items carry one. At the town rung
     * the player was told the country several bubbles up, so [forbiddenAtOrBelow] has already dropped
     * it from the set — which means passing that function's output is what keeps this correct, and
     * the test pins the consequence rather than the plumbing.
     */
    @Test
    fun `an item naming the established country is not demoted`() {
        val pools = deal(
            fed = listOf(
                pin("National Museum of Pakistan", km = 0.4),
                pin("Mazar-e-Quaid", km = 3.5),
            ),
            answerNames = listOf("Karachi"),
        )
        assertEquals("National Museum of Pakistan", pools[0].first().name)
    }

    // ── S105b: the lead is the NEAREST pin, not the most famous ──────────────────────────────────

    /**
     * Measured over 29 recorded games: the sitelink order put the lead on a pin that was not the
     * nearest available in **17 of the 19 games with a choice** — Alcatraz Island (7.4 km) leading a
     * CASTRO clue while Pink Triangle Park (0.2 km) sat unused in the same pool; Aachen leading
     * Heerlen from another country. Fame rises with distance, so "most famous inside the radius"
     * trends toward "somewhere else".
     */
    @Test
    fun `the nearest pin leads even when a far pin is far more famous`() {
        val dealt = deal(
            reserved = listOf(pin("Alcatraz Island", km = 7.4, sitelinks = 65)),
            fed = listOf(pin("Pink Triangle Park", km = 0.2, sitelinks = 3)),
        )
        assertEquals(
            "Pink Triangle Park", dealt.first().first().name,
            "the famous-but-distant pin still leads: $dealt",
        )
    }

    /**
     * The band, not raw km — and this is the case that forced it. Replayed offline, a pure distance
     * sort moved Amsterdam's lead from the Rijksmuseum (1.2 km, 70 sitelinks) to Natura Artis
     * Magistra (1.1 km, 30): a hundred metres discarding the most identifying building in the city.
     * Inside one band, fame is the better question.
     */
    @Test
    fun `inside one distance band the more famous pin leads`() {
        val dealt = deal(
            fed = listOf(
                pin("Natura Artis Magistra", km = 1.1, sitelinks = 30),
                pin("Rijksmuseum", km = 1.2, sitelinks = 70),
            ),
        )
        assertEquals("Rijksmuseum", dealt.first().first().name)
    }

    /** Across bands, proximity wins however obscure the near pin is — the Mykonos/Delos case. */
    @Test
    fun `across bands the nearer pin leads however obscure`() {
        val dealt = deal(
            fed = listOf(
                pin("Delos", km = 7.9, sitelinks = 80),
                pin("Paraportiani", km = 0.4, sitelinks = 8),
            ),
        )
        assertEquals("Paraportiani", dealt.first().first().name)
    }

    /**
     * Distance orders the pins; it must not promote a pin ABOVE a nearer one in a later slice or
     * demote the pin channel below the menu. The leads still take one slice each, best-first.
     */
    @Test
    fun `every slice is still led by a pin in distance order`() {
        val dealt = deal(
            menu = listOf(see("Some Listing"), see("Another Listing"), see("Third Listing")),
            fed = listOf(
                pin("Far", km = 9.0, sitelinks = 99),
                pin("Near", km = 0.4, sitelinks = 1),
                pin("Middle", km = 3.0, sitelinks = 50),
            ),
            // Three separate bands, so this asserts the ordering and not the tiebreak.
        )
        assertEquals(listOf("Near", "Middle", "Far"), dealt.map { it.first().name })
    }

    @Test
    fun `what the opener named is subtracted`() {
        val menu = listOf(see("Castle Hill"), see("Old Mill"), see("Harbour Steps"))
        val dealt = deal(menu, alreadyNamed = "I climbed Castle Hill in the morning.")
        assertFalse(
            dealt.any { slice -> slice.any { it.name == "Castle Hill" } },
            "the opener's own stop was dealt back to a clue: $dealt",
        )
    }

    @Test
    fun `a clue already revealed is subtracted too when the degrade re-deals`() {
        // S93's tier-to-tier subtraction survives as the INLINE degrade's input
        // ([GameSession.generateInlineClue] joins the opener and every revealed clue into one
        // haystack). The pre-generated deal passes the opener alone, because nothing has been served.
        val menu = listOf(see("Castle Hill"), see("Old Mill"), see("Harbour Steps"))
        val alreadyNamed = "I climbed Castle Hill in the morning.\nI stopped at the Old Mill."
        assertEquals(
            listOf("Harbour Steps"),
            deal(menu, alreadyNamed = alreadyNamed).flatten().map { it.name },
        )
    }

    @Test
    fun `an item is dealt to exactly ONE slice — the S98 headline`() {
        // The S97 read's third finding, made structurally impossible: 9 of 13 consecutive clues in
        // one game were fed the same lead item, because a clue can spend an item by DESCRIBING it
        // and a name-keyed subtraction cannot see that. Partition does not care what the clue said.
        val menu = (1..12).map { see("Stop $it") }
        val dealt = deal(menu, reserved = listOf(pin("Great Abbey"), pin("Old Fort")))
        val all = dealt.flatten().map { it.name }
        assertEquals(all.distinct(), all, "an item was dealt twice: $all")
        assertEquals(listOf("Great Abbey", "Old Fort"), dealt.mapNotNull { it.firstOrNull()?.name }.take(2))
    }

    @Test
    fun `a reserved pin leads its slice and a menu item fills it`() {
        // The point of the hold-back: every clue is led by something a player might recognise (S85 —
        // only 22% of fed listings resolve to a Wikidata item at all; a pin has an enwiki article by
        // construction), with a listing behind it.
        val menu = listOf(see("Old Mill"), see("Harbour Steps"), see("Castle Hill"))
        val dealt = deal(menu, reserved = listOf(pin("Great Abbey"), pin("Old Fort"), pin("Long Pier")))
        assertEquals(listOf("Great Abbey", "Old Mill"), dealt[0].map { it.name })
        assertEquals(listOf("Old Fort", "Harbour Steps"), dealt[1].map { it.name })
        assertEquals(listOf("Long Pier", "Castle Hill"), dealt[2].map { it.name })
    }

    @Test
    fun `too few pins and the slices top up from the menu instead`() {
        // Two of ten games on the S97 batch had ZERO pins, and those are the thin anchors already
        // worst served — the deal must degrade to menu-only rather than to nothing.
        val menu = (1..6).map { see("Stop $it") }
        val dealt = deal(menu)
        assertEquals(listOf(2, 2, 2), dealt.map { it.size })
        assertEquals((1..6).map { "Stop $it" }.toSet(), dealt.flatten().map { it.name }.toSet())
    }

    @Test
    fun `the fill is dealt round-robin so the last clue is not left the scraps`() {
        // A greedy front-to-back deal gives clue 1 the two best items and leaves clue 3 the
        // fourth-best — the ladder's LAST clue at its HARDEST rung. Three items, one each.
        val dealt = deal(listOf(see("Old Mill"), see("Harbour Steps"), see("Castle Hill")))
        assertEquals(listOf(1, 1, 1), dealt.map { it.size })
        assertEquals(
            listOf("Old Mill", "Harbour Steps", "Castle Hill"),
            dealt.map { it.single().name },
        )
    }

    @Test
    fun `pins the opener was FED and did not name are material too behind the reserve`() {
        val dealt = deal(reserved = listOf(pin("Great Abbey")), fed = listOf(pin("Old Fort")))
        assertEquals(listOf("Great Abbey"), dealt[0].map { it.name })
        assertEquals(listOf("Old Fort"), dealt[1].map { it.name })
    }

    @Test
    fun `SEE and DO fill before everything else`() {
        // S76's own town-tier rule: a place-anchored stop locates a town better than a meal does.
        // The "eat-first" half of the S76 recipe is for prose sections at country/region altitude.
        val dealt = deal(listOf(eat("The Anchor"), see("Old Mill")))
        assertEquals("Old Mill", dealt[0].single().name)
        assertEquals("The Anchor", dealt[1].single().name)
    }

    @Test
    fun `an item with no description is dropped rather than fed as a bare name`() {
        // "Pick one thing and write about what you saw", handed a name and no facts, is an
        // instruction to invent them ([[project-clue-gate-principle]]).
        val dealt = deal(listOf(see("Nameless Ruin", desc = "  "), see("Old Mill")))
        assertEquals(listOf("Old Mill"), dealt.flatten().map { it.name })
    }

    @Test
    fun `a pin the menu also carries is dealt once`() {
        val dealt = deal(listOf(see("Great Abbey")), reserved = listOf(pin("great abbey")))
        assertEquals(1, dealt.flatten().size, "the same place was dealt twice: ${dealt.flatten()}")
    }

    @Test
    fun `a slice is capped so a clue picks from a short list`() {
        // S98 cuts it 3 → 2: the S97 read measured "pick one thing" not being obeyed (median 57
        // words, three clues covering all three fed items), and less to enumerate is the structural
        // half of that.
        val dealt = deal((1..20).map { see("Stop $it") })
        assertEquals(listOf(2, 2, 2), dealt.map { it.size })
    }

    @Test
    fun `a fed line carries the description in the shape the opener's menu uses`() {
        val dealt = deal(listOf(see("Old Mill", "A working watermill on the river.")))
        assertEquals("Old Mill — A working watermill on the river.", dealt[0].single().line)
    }

    @Test
    fun `an exhausted anchor deals empty slices rather than inventing material`() {
        val dealt = deal(listOf(see("Old Mill")), alreadyNamed = "I stopped at the Old Mill.")
        assertEquals(listOf(0, 0, 0), dealt.map { it.size })
    }

    // ── the forbidden set ────────────────────────────────────────────────────────────────────────

    /** [PlaceContext.nativeLabel] is the TOWN's P1705 name and is deliberately NOT its label here. */
    private val ctx = PlaceContext(
        country = "France",
        language = "French",
        demonyms = listOf("French", "Frenchman"),
        nativeLabel = "Aiacciu",
    )

    private val chain = listOf(
        Rung(RungKind.COUNTRY, "France", "fr"),
        Rung(RungKind.REGION, "Corsica", "corsica"),
        Rung(RungKind.TOWN, "Ajaccio", null, servesClues = true),
    )

    @Test
    fun `at the town rung only the town is forbidden — the country was already announced`() {
        val forbidden = forbiddenAtOrBelow(chain, rungIndex = 2, ctx = ctx)
        assertEquals(listOf("Ajaccio", "Aiacciu"), forbidden)
        assertFalse("France" in forbidden, "the country is a secret the game has already given away")
        assertFalse("Corsica" in forbidden, "the region is too")
    }

    @Test
    fun `at the country rung the demonym and the language are forbidden as well as the names`() {
        // The set S99's upper rungs will use. A demonym gives the country away as surely as its name.
        val forbidden = forbiddenAtOrBelow(chain, rungIndex = 0, ctx = ctx)
        assertTrue(
            listOf("France", "Corsica", "Ajaccio", "Aiacciu", "French", "Frenchman").all { it in forbidden },
            "$forbidden",
        )
    }

    @Test
    fun `a DEGRADED chain still forbids the country — the player was never told it`() {
        // S96's Baku: the answer resolved at no zoom, so the chain is a bare town rung and the
        // player stands on it from the first guess having been told nothing. Reading the ban off
        // chain MEMBERSHIP rather than off what has been ESTABLISHED would free the country name in
        // exactly the game where it is still the whole secret.
        val degraded = listOf(Rung(RungKind.TOWN, "Ajaccio", null, servesClues = true))
        val forbidden = forbiddenAtOrBelow(degraded, rungIndex = 0, ctx = ctx)
        assertTrue("France" in forbidden, "a degraded chain gave the country away: $forbidden")
        assertTrue("French" in forbidden, "…and its demonym with it")
        assertTrue("Ajaccio" in forbidden)
    }

    @Test
    fun `the town's native-script name is never free at any rung`() {
        // The one term a Latin-token scan cannot catch, and it is the answer in another alphabet.
        assertTrue("Aiacciu" in forbiddenAtOrBelow(chain, rungIndex = 2, ctx = ctx))
    }

    @Test
    fun `a multi-part town name stays one phrase so its type-noun is not banned on its own`() {
        // The [forbiddenPhrases] structural split, applied per rung: Wikivoyage separates title parts
        // with / and , and holds the disambiguator in parens. Tokenising instead would ban "island"
        // for Norfolk Island, and Pip writing "the island" about an island would score as a leak.
        val norfolk = listOf(Rung(RungKind.TOWN, "Norfolk Island", null, servesClues = true))
        val forbidden = forbiddenAtOrBelow(norfolk, rungIndex = 0, ctx = PlaceContext(null, null))
        assertEquals(listOf("Norfolk Island"), forbidden)
    }

    @Test
    fun `a Wikivoyage title's parts each become their own phrase`() {
        val chain = listOf(Rung(RungKind.TOWN, "New Orleans/Algiers", null, servesClues = true))
        val forbidden = forbiddenAtOrBelow(chain, rungIndex = 0, ctx = PlaceContext(null, null))
        assertEquals(listOf("New Orleans", "Algiers"), forbidden)
    }

    // ── the message ──────────────────────────────────────────────────────────────────────────────

    @Test
    fun `the clue message is the heading the fed lines and the task — nothing else`() {
        // Byte-exact in shape with `read_clues.py`'s town prompt. No country steering line, no
        // weather block, no typed-field sub-bullets: S76 fed exactly this, and this surface has no
        // baseline to read an unmeasured addition against.
        val pool = deal(listOf(see("Old Mill", "A working watermill.")))[0]
        val msg = buildClueUserMessage(pool, BonsaiPrompts.CLUE_TASK_TOWN_V1)
        assertEquals(
            "Things you saw and did today:\n" +
                "- Old Mill — A working watermill.\n" +
                "\n" +
                BonsaiPrompts.CLUE_TASK_TOWN_V1,
            msg,
        )
    }

    // ── S100: the inline degrade's sticky head ──────────────────────────────────────────────────

    @Test
    fun `an item already FED to a served clue is not dealt again however the clue described it`() {
        // The carried S97 finding, in the one path S98 did not replace. The partition governs the
        // pre-generated deal, where nothing has been served yet; the inline degrade re-deals against
        // what the served clues NAMED — and *a newness rule keyed on OUTPUT only works if the output
        // always NAMES what it spent*. A clue that described `Highest place on the Arlberg pass`
        // without writing its name left it looking unspent, and the re-deal served it twice.
        val menu = listOf(see("Old Mill"), see("Castle Hill"), see("Harbour Steps"))
        val described = "I climbed to the highest point above the pass and looked down at the water."
        val dealt = deal(menu, alreadyNamed = described, alreadySpent = setOf("old mill"))
        assertFalse(
            dealt.any { slice -> slice.any { it.name == "Old Mill" } },
            "an item spent by a clue that never named it was dealt again",
        )
        assertTrue(dealt.any { slice -> slice.any { it.name == "Castle Hill" } })
    }

    @Test
    fun `the spent set is matched case-insensitively like every other key in the deal`() {
        val dealt = deal(listOf(see("Old Mill")), alreadySpent = setOf("old mill"))
        assertTrue(dealt.all { it.isEmpty() })
    }

    @Test
    fun `the task tells the model to pick ONE thing and not to name the town`() {
        // Not prose-testing the wording ([[feedback-dont-unit-test-prompt-prose]]) — these two
        // clauses are the town altitude's whole recipe: without "pick one" S76 measured a tour-dump
        // that leaks the town embedded in a listing name.
        assertTrue("pick one thing" in BonsaiPrompts.CLUE_TASK_TOWN_V1)
        assertTrue("Never write the name of the town" in BonsaiPrompts.CLUE_TASK_TOWN_V1)
    }
}
