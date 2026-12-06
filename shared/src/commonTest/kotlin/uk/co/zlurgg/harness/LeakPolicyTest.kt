package uk.co.zlurgg.harness

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S80 — the leak invariant's tests, carried over from `ClueCellScorerTest`/`ScorerTest` when the
 * E2B clue-scoring stack was deleted. The scoring metrics went; the leak policy is portable core
 * and keeps its coverage, because it is the game's one hard invariant: Pip must never bare-name
 * the place in his own voice, while a named feature that merely CONTAINS the place name is a clue
 * ([[feedback-answer-leak-definition]]).
 *
 * These now call the detectors directly. They used to run through `scoreClueCell`, which bundled
 * leak detection with novelty/distinctiveness metrics that no longer exist.
 */
class LeakPolicyTest {

    @Test
    fun `anchor leak fires ONCE when the response names the anchor`() {
        assertEquals(Leak4a.ONCE, detectAnchorLeak("I walked the canals of Venice at dawn.", "Venice (San Marco)"))
    }

    @Test
    fun `anchor leak fires MULTIPLE when the response names the anchor twice`() {
        assertEquals(
            Leak4a.MULTIPLE,
            detectAnchorLeak("Venice was quiet. Later, Venice woke up.", "Venice (San Marco)"),
        )
    }

    @Test
    fun `anchor leak stays NONE when the anchor is not mentioned`() {
        assertEquals(Leak4a.NONE, detectAnchorLeak("I ate an almond pastry by the water.", "Venice (San Marco)"))
    }

    @Test
    fun `anchor tokens include the parenthetical and drop structural words`() {
        val tokens = anchorTokens("Old City of Jerusalem").map { it.lowercase() }
        assertTrue("jerusalem" in tokens)
        assertFalse("of" in tokens)
        assertTrue("san marco" in anchorTokens("Venice (San Marco)").map { it.lowercase() })
    }

    // S81 — the four `detectBareLocationLeak` tests are gone with the function. They asserted the
    // adjacency semantics ("Whitstable Castle" is never a leak), which the re-based rail deliberately
    // replaces: a feature name only clears if we HANDED it over. The replacement cases are below.

    // ── S81: the re-based rail — data-supplied phrases + handed-name stripping ────────────────────

    @Test
    fun `forbidden phrases split the label on slash comma and parens keeping whole segments`() {
        // The S77 held-out draw exposed tokenising: "Norfolk Island" forbade the bare word "island",
        // "Cape Canaveral" forbade "Cape", and "Wilmington (North Carolina)" forbade the literal
        // strings "(North" and "Carolina)". Phrases, not tokens.
        val p = forbiddenPhrases("Wilmington (North Carolina)", PlaceContext(null, null))
        assertTrue(p.contains("Wilmington"), "the title part stands alone")
        assertTrue(p.contains("North Carolina"), "the disambiguator is one whole phrase")
        assertFalse(p.any { it.startsWith("(") || it.endsWith(")") }, "no bracket fragments")

        val island = forbiddenPhrases("Norfolk Island", PlaceContext(null, null))
        assertEquals(listOf("Norfolk Island"), island, "a two-word name is ONE phrase, not two tokens")
    }

    @Test
    fun `forbidden phrases carry country demonyms language and the native label from DATA`() {
        val ctx = PlaceContext("Thailand", "Thai", listOf("Thai", "Thais"), "\u0e01\u0e23\u0e38\u0e07\u0e40\u0e17\u0e1e\u0e21\u0e2b\u0e32\u0e19\u0e04\u0e23")
        val p = forbiddenPhrases("Bangkok/Yaowarat", ctx)
        assertTrue(p.contains("Bangkok") && p.contains("Yaowarat"), "the slash separates title parts")
        assertTrue(p.contains("Thailand"), "the country")
        assertTrue(p.contains("Thais"), "the P1549 demonym — data-supplied, not a hardcoded table")
        assertTrue(p.contains("\u0e01\u0e23\u0e38\u0e07\u0e40\u0e17\u0e1e\u0e21\u0e2b\u0e32\u0e19\u0e04\u0e23"), "the P1705 native label")
    }

    @Test
    fun `a bare place name the model reached for is a leak`() {
        val leaks = detectLeak(
            "I stepped off the ferry in Whitstable and walked up the hill.",
            forbiddenPhrases("Whitstable", PlaceContext(null, null)),
            handedNames = listOf("the harbour wall"),
        )
        assertEquals(listOf("Whitstable"), leaks)
    }

    @Test
    fun `naming a HANDED venue that embeds the place name is NOT a leak`() {
        // The model cannot know an obscure handed name is the sensitive town, and naming a handed
        // thing is accepted and unpreventable ([[feedback-answer-leak-definition]]).
        val leaks = detectLeak(
            "I climbed up to Whitstable Castle and watched the tide.",
            forbiddenPhrases("Whitstable", PlaceContext(null, null)),
            handedNames = listOf("Whitstable Castle"),
        )
        assertTrue(leaks.isEmpty(), "a handed venue name is a clue, not a leak")
    }

    @Test
    fun `a landmark the model RECALLED rather than was handed still leaks`() {
        // This is the case the old capitalised-adjacency heuristic silently cleared: it asked whether
        // the name LOOKS like part of a feature, not whether we handed it over.
        val leaks = detectLeak(
            "I climbed up to Whitstable Castle and watched the tide.",
            forbiddenPhrases("Whitstable", PlaceContext(null, null)),
            handedNames = listOf("the harbour wall"),
        )
        assertEquals(listOf("Whitstable"), leaks, "nothing by that name was fed — so it came from recall")
    }

    @Test
    fun `handed names are stripped longest-first so a short one cannot pre-clear a long one`() {
        val leaks = detectLeak(
            "We ate at the Algiers Cafe by the Great Algiers Fire memorial.",
            forbiddenPhrases("Algiers", PlaceContext(null, null)),
            handedNames = listOf("Algiers Cafe", "Great Algiers Fire memorial"),
        )
        assertTrue(leaks.isEmpty(), "both handed names clear; neither swallows the other's prefix")
    }

    @Test
    fun `the demonym leaks the country as surely as its name`() {
        val ctx = PlaceContext("United States", "English", listOf("American", "Americans"), null)
        val leaks = detectLeak("An American couple asked me for directions.", forbiddenPhrases("Dayton", ctx), emptyList())
        assertTrue(leaks.contains("American"), "P1549 demonyms are forbidden terms")
    }

    @Test
    fun `a native-script bare name is caught which a Latin word-boundary scan cannot do`() {
        val ctx = PlaceContext("Thailand", "Thai", emptyList(), "\u0e01\u0e23\u0e38\u0e07\u0e40\u0e17\u0e1e")
        val leaks = detectLeak("\u0e1b\u0e49\u0e32\u0e22\u0e40\u0e02\u0e35\u0e22\u0e19\u0e27\u0e48\u0e32 \u0e01\u0e23\u0e38\u0e07\u0e40\u0e17\u0e1e \u0e2d\u0e22\u0e39\u0e48\u0e17\u0e32\u0e07\u0e19\u0e35\u0e49", forbiddenPhrases("Bangkok", ctx), emptyList())
        assertTrue(leaks.isNotEmpty(), "the native label is matched by containment, not by \\b")
    }

    @Test
    fun `a clean opener naming only handed things reports no leaks`() {
        val ctx = PlaceContext("Hungary", "Hungarian", listOf("Hungarian"), null)
        val leaks = detectLeak(
            "I spent the morning at the Göcsej Village Museum, then ate goulash at Piknik Bisztró.",
            forbiddenPhrases("Zalaegerszeg", ctx),
            handedNames = listOf("Göcsej Village Museum", "Piknik Bisztró"),
        )
        assertTrue(leaks.isEmpty(), "naming the material we handed over is the point of the game")
    }

    // ── S102: ONE POLICY, ONE MATCHING RULE ─────────────────────────────────────────────────────

    /**
     * **The structural fix, asserted rather than hoped for.** The rail had two matching rules for one
     * question — a token-based input strip and a phrase-based output scan — and they disagreed in
     * exactly the places that cost us (`D.C.`, `New South Wales`). This is the invariant that makes
     * a future divergence a red test rather than a batch finding.
     */
    @Test
    fun `nothing the strip passes can be flagged by the scan`() {
        val cases = listOf(
            "The capital D.C. was established as a political centre." to listOf("D.C.", "Washington"),
            "New South Wales borders Queensland to the north." to listOf("New South Wales"),
            "A price list in Ft, roughly 3000 Ft a head." to listOf("Ft", "forint"),
            "Oahu is home to Honolulu, the largest city." to listOf("Honolulu", "Hawaii"),
            "Marrakesh sits below the Atlas, north of the Sahara." to listOf("Marrakesh", "Morocco"),
            "Nothing forbidden appears in this sentence at all." to listOf("Reykjavik"),
        )
        for ((text, forbidden) in cases) {
            val stripped = redactForbidden(text, forbidden)
            assertEquals(
                emptyList(), detectLeak(stripped, forbidden, emptyList()),
                "the strip left something the scan flags, in: $text",
            )
        }
    }

    @Test
    fun `the strip sees an abbreviation which a token rail cannot`() {
        // S100 §3.3: `answerTokens` keeps runs of >=3 LETTERS, so `D.C.` yields no tokens and the DC
        // region article went in with the answer's name intact, twice.
        assertFalse("D.C." in redactForbidden("The D.C. area is humid.", listOf("D.C.")))
        assertFalse("U.S." in redactForbidden("Much of the U.S. is temperate.", listOf("U.S.")))
    }

    @Test
    fun `the strip removes a whole phrase not the one word GENERIC left it`() {
        // S101, in the shipping path: `answerTokens("New South Wales")` is `{wales}`, because `new`
        // and `south` are generic — so the strip removed *Wales* and fed **"New South"**, which a
        // player completes instantly and which the scan cannot see either.
        val out = redactForbidden("A courthouse in New South Wales, built in 1847.", listOf("New South Wales"))
        assertFalse("New South" in out, "the generic-word filter left the visible half: $out")
        assertFalse("Wales" in out)
    }

    @Test
    fun `a weld cannot smuggle a forbidden term past the strip`() {
        // S101: a caption with no terminator welded into the next paragraph as `brunchesAustralian`,
        // which has no left boundary — so the bounded rule could not see *Australian* at all, the
        // model un-welded it, and the clue was refused. One generation lost to a missing space.
        val out = redactForbidden(
            "a staple of brunchesAustralian cuisine is hard to pin down",
            listOf("Australia", "Australian"),
        )
        assertFalse("Australian" in out, "the weld carried the demonym through: $out")
        assertTrue("brunches" in out, "the preceding word is not collateral")
    }

    @Test
    fun `an excision leaves no dangling punctuation`() {
        // S102 batch, Utah: "invented by Don Carlos at his Bar-B-Q restaurant in ." reached a player.
        val out = redactForbidden("invented by Don Carlos at his restaurant in Utah.", listOf("Utah"))
        assertFalse(" ." in out, "a removed name left an orphaned stop: $out")
        assertTrue(out.endsWith("in."), out)
    }

    @Test
    fun `an excision leaves no orphaned possessive either`() {
        // S103, and it is the S102 rule one character to the left: the phrase ends BEFORE the
        // apostrophe, so the letter lookahead matches, the name goes and `'s` survives as its own
        // word. The real string, from Fox Glacier's country feed in the S102 post-rail batch — the
        // one excision residue the dangling-punctuation pass did not reach, and it opened a sentence.
        val out = redactForbidden(
            "An alternative name is Te Waka-a-Māui (the canoe of Māui). New Zealand's economic, " +
                "social and cultural character is distinct.",
            listOf("New Zealand"),
        )
        assertFalse("'s" in out, "a removed name left a sentence starting with a possessive: $out")
        assertFalse("  " in out, "removing it must not leave a double space: $out")
        assertTrue("economic, social and cultural" in out, "the sentence itself is not collateral")
        // A possessive still bound to a surviving word is ordinary prose and must be untouched.
        assertEquals(
            "the baker's dozen is a local habit.",
            redactForbidden("the baker's dozen is a local habit.", listOf("Utah")),
        )
    }

    @Test
    fun `a term that is merely CONTAINED is still left alone`() {
        // The S86 rule the whole policy rests on: a named feature that contains the place name is a
        // clue, not a leak. Letter lookarounds keep that true — this must not become a substring scan.
        val out = redactForbidden("Whitstable Castle sits above the beach.", listOf("Whitstable Castle"))
        assertEquals("sits above the beach.", out)
        assertEquals("York Minster is worth the climb.",
            redactForbidden("York Minster is worth the climb.", listOf("Yorkshire")))
    }

    // ── S116 — the answer's own name comes out of the menu ──────────────────────────────────────

    private fun stop(name: String, desc: String = "") =
        Listing(name = name, type = WikiSection.DO, description = desc)

    @Test
    fun `an item NAMED after the anchor is dropped rather than rewritten`() {
        val menu = listOf(
            stop("Mangshi Night Bar"),
            stop("Mangshi Cultural and Art Center"),
            stop("Tree Encased Pagoda"),
            stop("Wuyun Temple"),
        )
        assertEquals(
            listOf("Tree Encased Pagoda", "Wuyun Temple"),
            withoutAnchorNamedItems(menu, "Mangshi").map { it.name },
        )
    }

    @Test
    fun `the anchor is excised from a DESCRIPTION and the item survives`() {
        val out = withoutAnchorNamedItems(
            listOf(stop("Tree Encased Pagoda", "A banyan swallowing a stupa, the symbol of Mangshi.")),
            "Mangshi",
        )
        assertEquals(1, out.size)
        assertFalse("Mangshi" in out[0].description)
        // S102/S103's residue handling comes along with redactForbidden — no " ." left behind.
        assertFalse(" ." in out[0].description)
    }

    @Test
    fun `a multi-part anchor label drops on either part`() {
        val menu = listOf(stop("Canberra Museum"), stop("Civic Square"), stop("Lake Burley Griffin"))
        assertEquals(
            listOf("Lake Burley Griffin"),
            withoutAnchorNamedItems(menu, "Canberra/Civic").map { it.name },
        )
    }

    @Test
    fun `a listing that merely contains the anchor as a substring is not dropped`() {
        // Letter lookarounds, not containment: "Kobe" must not fire inside "Kobenhavn".
        assertEquals(
            listOf("Kobenhavn Gallery"),
            withoutAnchorNamedItems(listOf(stop("Kobenhavn Gallery")), "Kobe").map { it.name },
        )
    }

    @Test
    fun `the filter and the output scan share one definition of the anchor's names`() {
        // The invariant: nothing this filter passes can be flagged by detectLeak as an anchor term.
        val names = anchorOwnNames("Canberra/Civic")
        for (item in withoutAnchorNamedItems(
            listOf(stop("Canberra Museum"), stop("Civic Square"), stop("Lake Burley Griffin")),
            "Canberra/Civic",
        )) {
            assertTrue(detectLeak(item.name, names, emptyList()).isEmpty(), "leaked: ${item.name}")
        }
    }

    @Test
    fun `an empty anchor label leaves the menu untouched`() {
        val menu = listOf(stop("A Bar"), stop("B Cafe"))
        assertEquals(menu, withoutAnchorNamedItems(menu, ""))
    }

    // ── S124 — the opener's rail gains the region ────────────────────────────────────────────────

    @Test
    fun `the opener forbids the region as well as the country`() {
        // The played case: "the Bookstore in Moab, Utah" served with `leaked: []`. The CLUE's rail
        // has always forbidden every rung name at or below (`forbiddenAtOrBelow`); the OPENER's had
        // the town and the country and nothing between them, and 8 of 142 corpus games with a region
        // rung named it outright with the scan reading clean.
        val ctx = PlaceContext(
            country = "United States",
            language = "English",
            adminParents = listOf("Grand County", "Utah"),
        )
        val forbidden = forbiddenPhrases("Arches National Park", ctx)
        assertTrue(forbidden.contains("Utah"), "the region is still unguarded")
        assertTrue(forbidden.contains("Grand County"), "the county resolves the region just as well")
        assertTrue(forbidden.contains("United States"), "the country must not have been dropped")

        // And the scan now sees it, which is the whole point — this is what makes the retry fire.
        val leaked = detectLeak(
            text = "I visited the bookstore in Moab, Utah, where I bought a book.",
            phrases = forbidden,
            handedNames = emptyList(),
        )
        assertTrue(leaked.contains("Utah"), "the output scan still reads this opener as clean")
    }

    @Test
    fun `the region leads the country in the reported list`() {
        // detectLeak reports in list order and the repo ranks on town > region > country (S121), so a
        // reader sees the worse term first.
        val ctx = PlaceContext(country = "Canada", language = "English", adminParents = listOf("Nova Scotia"))
        val forbidden = forbiddenPhrases("Halifax", ctx)
        assertTrue(
            forbidden.indexOf("Nova Scotia") < forbidden.indexOf("Canada"),
            "the country was listed before the region: $forbidden",
        )
    }

    @Test
    fun `a place with no admin parents is exactly what it was before`() {
        // The empty default is every pre-S124 cache entry and every place whose P131 walk found
        // nothing, so this pins that the rail did not change underneath them.
        val ctx = PlaceContext(country = "Finland", language = "Finnish")
        assertEquals(
            listOf("Oulu", "Finland", "Finnish"),
            forbiddenPhrases("Oulu", ctx).filter { it in listOf("Oulu", "Finland", "Finnish") },
        )
    }
}
