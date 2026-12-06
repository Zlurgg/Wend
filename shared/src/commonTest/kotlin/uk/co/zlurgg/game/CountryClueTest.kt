package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import uk.co.zlurgg.harness.ClueItem
import uk.co.zlurgg.harness.PlaceContext
import uk.co.zlurgg.harness.UpperRungMaterial
import uk.co.zlurgg.narrator.BonsaiPrompts

/**
 * S99 — the country rung's clue, and the leak-rail decision underneath it.
 *
 * **The decision was measured, not argued.** The kickoff proposed freeing the language at the country
 * rung outright, on the reasoning that a language *narrows* (*French* is 27 states) where a demonym
 * *resolves*. Counted over the 79 recorded games with a country rung, the language this pipeline
 * feeds is unique to its country in **25 of them (32%)** — *Hungarian*, *Estonian*, *Thai*,
 * *Armenian*, *Amharic*, *Luxembourgish*, *Bokmål*, *Standard Chinese*. So the blanket rule would
 * have leaked in a third of games, and the rule adopted is the qualified one.
 *
 * The numbers below are those real cases: French (27 states) and Hungarian (1).
 */
class CountryClueTest {

    private fun ctx(language: String?, states: Int?) = PlaceContext(
        country = "Senegal",
        language = language,
        demonyms = listOf("Senegalese"),
        nativeLabel = null,
        countryAreaKm2 = 196_722.0,
        languageStates = states,
    )

    // S100 — a country rung's fetched material: its own Wikivoyage article, sliced and name-stripped.
    private val material = UpperRungMaterial(
        title = "Senegal",
        prose = "ceebu jen, the rice-and-fish dish, is eaten from a shared platter. Wolof is the " +
            "lingua franca and greetings are long.",
        sourceChars = 4_200,
    )

    private val countryRung = Rung(kind = RungKind.COUNTRY, name = "Senegal", matchKey = "sn")
    private val townRung = Rung(kind = RungKind.TOWN, name = "Saint-Louis", matchKey = null)
    private val chain = listOf(countryRung, townRung)

    // ── the leak rail: the language and the demonym come apart ──────────────────────────────────

    @Test
    fun `a SHARED language is free at the country rung the demonym never is`() {
        val forbidden = forbiddenAtOrBelow(chain, rungIndex = 0, ctx = ctx("French", 27))
        assertFalse("French" in forbidden, "a language spoken in 27 states cannot resolve the country")
        assertTrue("Senegalese" in forbidden, "a demonym resolves the country and stays forbidden")
        assertTrue("Senegal" in forbidden, "the country's own name is the answer at this rung")
    }

    @Test
    fun `a language unique to its country is still forbidden — the 32 percent the count found`() {
        val hungary = PlaceContext(
            country = "Hungary", language = "Hungarian", demonyms = listOf("Hungarian"),
            languageStates = 1,
        )
        val forbidden = forbiddenAtOrBelow(
            listOf(Rung(RungKind.COUNTRY, "Hungary", "hu"), townRung), 0, hungary,
        )
        assertTrue("Hungarian" in forbidden, "naming a one-country language hands the country over")
    }

    @Test
    fun `an unread count is treated as NOT shared`() {
        // Every rail in this codebase degrades toward still-forbidding. A count we failed to read is
        // not evidence that a term is safe to print.
        assertTrue("French" in forbiddenAtOrBelow(chain, 0, ctx("French", null)))
        assertFalse(ctx("French", null).languageIsShared)
    }

    @Test
    fun `once the country rung is established the language is free either way`() {
        // At the TOWN rung the player was told the country several bubbles ago, so none of its terms
        // are secret — that is S97's scoping rule and S99 does not touch it.
        val forbidden = forbiddenAtOrBelow(chain, rungIndex = 1, ctx = ctx("Hungarian", 1))
        assertFalse("Hungarian" in forbidden)
        assertFalse("Senegal" in forbidden)
        assertTrue("Saint-Louis" in forbidden, "the town is still the answer")
    }

    @Test
    fun `a degraded chain forbids the country but not a shared language — two different reasons`() {
        // S96's Baku: the answer's reverse-geocode failed at every zoom, so there is no country rung
        // and the player standing on the town rung has been told nothing.
        //
        // **The two terms are forbidden for different reasons, and only one of those reasons is about
        // the chain.** The country's NAME is withheld because the player was never told it — S97's
        // rule that a scoping key on the STRUCTURE is not a key on what the PLAYER HAS BEEN TOLD, and
        // they diverge exactly here. A one-country language (*Hungarian*) is withheld because it
        // RESOLVES the answer, which is a property of the term and true in every chain. A shared
        // language is neither: 27 states speak French, so it narrows, and narrowing is what a clue is
        // ([[feedback-answer-leak-definition]]).
        //
        // That asymmetry is the real content of the split — not "language vs demonym", but
        // "withheld because unearned" vs "withheld because it gives the answer away".
        val degraded = listOf(townRung)
        val shared = forbiddenAtOrBelow(degraded, rungIndex = 0, ctx = ctx("French", 27))
        assertTrue("Senegal" in shared, "the country was never established — its name is unearned")
        assertTrue("Senegalese" in shared, "the demonym resolves the country in any chain")
        assertFalse("French" in shared, "a 27-state language narrows; it cannot resolve the answer")

        val unique = forbiddenAtOrBelow(degraded, 0, ctx("Hungarian", 1))
        assertTrue("Hungarian" in unique, "a one-country language resolves, degraded chain or not")
    }

    // ── the pool ────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `an upper rung's pool is ONE slice holding the article's prose`() {
        // One fetched context earns one clue. A second slice would be a second generation from the
        // same context — a near-identical clue at ~40 s on a narrator that serialises on one mutex —
        // and the third could never be served anyway, because the third miss at a rung
        // reveals-and-advances before the clue fires.
        val pools = buildUpperRungCluePool(material)
        assertEquals(1, pools.size)
        assertEquals(
            "Senegal", pools.single().single().name,
            "fed_items must say WHICH ARTICLE this clue came out of — a thin clue and a thin " +
                "article look identical on disk otherwise, and they have opposite fixes",
        )
        assertEquals(material.prose, pools.single().single().line)
    }

    @Test
    fun `a rung whose article never cleared the floor gets no pool and stays arrow-only`() {
        assertTrue(buildUpperRungCluePool(null).all { it.isEmpty() })
        assertTrue(buildUpperRungCluePool(material.copy(prose = "  ")).all { it.isEmpty() })
        // Still one slice, so the caller's loop records a drop rather than silently skipping the
        // rung — the denominator does not move (S98).
        assertEquals(1, buildUpperRungCluePool(null).size)
    }

    @Test
    fun `the rung's context is spent once — it does not regenerate on the next miss`() {
        // Without this the inline degrade re-makes a clue from the same article on every later miss
        // at the rung: there is nothing to subtract, so the town's dedup-by-what-was-named has no
        // analogue here. Keyed on the rung having served, not on the text, because a clue can spend
        // material by describing it (the S97 finding behind S98's partition).
        assertTrue(buildUpperRungCluePool(material, alreadyServed = true).all { it.isEmpty() })
        assertTrue(buildUpperRungCluePool(material, alreadyServed = false).any { it.isNotEmpty() })
    }

    @Test
    fun `the upper rungs feed PROSE under a heading the town feeds bullets`() {
        // The two message shapes are byte-exact with `read_clues.py`, which is the only reason S76's
        // read is a baseline for this one. A 900-character article slice rendered as a single bullet
        // would be an unmeasured delta on the one surface that has a baseline to diverge from.
        val country = clueUserMessageFor(RungKind.COUNTRY, listOf(ClueItem("Senegal", "ceebu jen is the dish.")))
        assertTrue(country.startsWith("A little about the country you were in:\nceebu jen is the dish."))
        assertFalse("- " in country, "the upper rungs feed prose, not a list")
        val region = clueUserMessageFor(RungKind.REGION, listOf(ClueItem("Casamance", "they speak Jola here.")))
        assertTrue(region.startsWith("A little about this corner of the country:\n"))
        val town = clueUserMessageFor(RungKind.TOWN, listOf(ClueItem("Fort", "Fort — a fort.")))
        assertTrue("- Fort — a fort." in town, "the town rung still feeds its bulleted listings")
    }

    @Test
    fun `two states is not enough — Korean and Japanese would resolve their countries`() {
        // The corpus's only two-state cases, and both are why the threshold is 3: Korean is
        // {North Korea, South Korea} and Japanese is {Japan, Palau}, where Palau lists it as official
        // for one village. A language official in exactly two states nearly always has one dominant
        // state, so two is not evidence of non-resolution.
        assertFalse(ctx("Korean", 2).languageIsShared)
        assertFalse(ctx("Japanese", 2).languageIsShared)
        assertTrue(ctx("Malay", 3).languageIsShared, "three states is where a term stops pointing")
        assertTrue("Korean" in forbiddenAtOrBelow(chain, 0, ctx("Korean", 2)))
    }

    // ── the task ────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `each rung gets its own task and the country's bans the country not the town`() {
        val country = clueTaskFor(RungKind.COUNTRY)
        val town = clueTaskFor(RungKind.TOWN)
        assertTrue(country !== town, "the country rung is a separate flow, not the town task reused")
        assertEquals(BonsaiPrompts.CLUE_TASK_COUNTRY_V3, country)
        assertTrue(country.contains("name of the country"))
        assertTrue(town.contains("name of the town"))
        // S107 — the scope clause, and it is scoped to the rungs whose slice is an article ABOUT a
        // unit containing other named places. The town rung feeds a bulleted list of listings, where
        // every line already IS its own place, so it has no unit to promote a detail to and does not
        // get the clause. Asserted in both directions so the arm cannot drift onto the town rung
        // unnoticed.
        val region = clueTaskFor(RungKind.REGION)
        assertEquals(BonsaiPrompts.CLUE_TASK_REGION_V2, region)
        assertTrue("Never state of the country what belongs to one place inside it." in country)
        assertTrue("Never state of the region what belongs to one place inside it." in region)
        assertFalse("belongs to one place inside it" in town, "the scope clause reached the town rung")
        // The grounding rail and the termination clause are S76's, measured at all three altitudes,
        // and are deliberately byte-identical across the two tasks.
        listOf("real specifics, no invented details, no generic scene-setting", "Then stop.")
            .forEach { shared ->
                assertTrue(shared in country && shared in town, "'$shared' drifted between rungs")
            }
    }

    // ── the queue is rung-aware ─────────────────────────────────────────────────────────────────

    @Test
    fun `a queued TOWN clue is not served to a player still hunting the country`() {
        // The leak the flat FIFO would have opened. A town clue's forbidden set is computed at the
        // town rung, where the country name is already free — served at the country rung it can hand
        // over the thing the player is hunting.
        val s = GameState(
            phase = Phase.ASKING,
            chain = chain,
            rungIndex = 0,
            guessesAtRung = 1,
            queuedClues = listOf(
                RevealedClue(rung = RungKind.TOWN, text = "the town clue"),
                RevealedClue(rung = RungKind.COUNTRY, text = "the country clue"),
            ),
        )
        assertEquals("the country clue", s.queuedClueHere?.text)
        assertTrue(s.clueAvailable)
        // And at the town rung the town's clue is the one that comes out, however it was ordered.
        assertEquals("the town clue", s.copy(rungIndex = 1).queuedClueHere?.text)
    }

    @Test
    fun `a rung with nothing queued for it offers nothing even when the queue is full`() {
        val s = GameState(
            phase = Phase.ASKING,
            chain = chain,
            rungIndex = 0,
            guessesAtRung = 1,
            queuedClues = listOf(RevealedClue(rung = RungKind.TOWN, text = "the town clue")),
        )
        assertFalse(s.clueAvailable, "a town clue was offered at the country rung")
    }
}
