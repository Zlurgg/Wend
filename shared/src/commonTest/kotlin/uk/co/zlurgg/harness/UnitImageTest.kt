package uk.co.zlurgg.harness

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * S108 — the unit image's two decidable halves: **which file** and **which URL**.
 *
 * Neither is a judgement call, which is why both are here rather than in the human read. The pick is
 * a filter over Wikidata's own ranks and qualifiers and has one right answer per unit; the URL either
 * serves a raster or it does not. What is *not* tested is whether a flag is a good clue — that is a
 * player question and it needs a played game ([[feedback-good-clue-not-no-defects]]).
 *
 * The shapes below are **real**, taken from `wbgetentities` at S108 and recorded in
 * `tools/probe_unit_flag.py`'s read. A test built from an invented shape would pass while the live
 * one failed, which is the whole hazard this file exists for.
 */
class UnitImageTest {

    // ── the pick ────────────────────────────────────────────────────────────────────────────────

    /**
     * THE test. Q183 carries seven P41 statements and six of them are former flags — including the
     * one nobody wants in a game about a nice day out.
     */
    @Test
    fun `a former flag is not the unit's flag and Germany is why this filter exists`() {
        val germany = listOf(
            MediaStatement("Flag of Germany.svg", "preferred", setOf("P580")),
            MediaStatement("Merchant flag of Germany (1946-1949).svg", "normal", setOf("P518", "P580", "P582")),
            MediaStatement(null, "normal", setOf("P580", "P582")),
            MediaStatement("Flag of Germany (1935-1945).svg", "normal", setOf("P580", "P582")),
            MediaStatement("Flag of Germany (1867-1918).svg", "normal", setOf("P580", "P582")),
            MediaStatement("Flag of Germany (3-2).svg", "normal", setOf("P580", "P582")),
        )
        assertEquals(
            listOf("Flag of Germany.svg"), pickUnitMedia(germany),
            "every statement with an end time is a FORMER flag; one of Germany's is the 1935-1945 one",
        )
    }

    /**
     * The corpus's most-drawn unit, at 98 of its games. A first-statement read flies a 49-star flag
     * for roughly a third of everything the bench plays — the failure is silent and it is the norm,
     * not the edge.
     */
    @Test
    fun `the United States is the reason a naive first-value read is not good enough`() {
        val us = listOf(
            MediaStatement("Flag of the United States (1959-1960).svg", "normal", setOf("P580", "P582")),
            MediaStatement("Flag of the United States (DDD-F-416E specifications).svg", "preferred", setOf("P580")),
        )
        assertEquals("Flag of the United States (DDD-F-416E specifications).svg", pickUnitMedia(us).single())
    }

    @Test
    fun `preferred wins over a current alternative that has no end time`() {
        // Switzerland: the Pantone variant carries no P582, so only the RANK separates them.
        val swiss = listOf(
            MediaStatement("Flag of Switzerland (Pantone).svg", "normal", emptySet()),
            MediaStatement("Flag of Switzerland.svg", "preferred", emptySet()),
        )
        assertEquals("Flag of Switzerland.svg", pickUnitMedia(swiss).single())
    }

    @Test
    fun `a deprecated statement is dropped even when nothing else survives`() {
        val only = listOf(MediaStatement("Flag of Nowhere.svg", "deprecated", emptySet()))
        assertTrue(pickUnitMedia(only).isEmpty(), "a deprecated flag is a wrong flag, not a fallback")
    }

    @Test
    fun `a novalue snak is a statement that the unit HAS no flag`() {
        assertTrue(pickUnitMedia(listOf(MediaStatement(null, "normal", emptySet()))).isEmpty())
    }

    /**
     * Novgorod Oblast, the one corpus unit where the filter leaves two. The rule still answers — it
     * takes the first — and the COUNT is what the record carries, so a read can see that it chose
     * rather than resolved.
     */
    @Test
    fun `two surviving current values are both returned so the record can say the pick was not unique`() {
        val novgorod = listOf(
            MediaStatement("Flag of Novgorod Oblast.svg", "normal", emptySet()),
            MediaStatement("Flag of Novgorod Oblast (Latest version).svg", "normal", emptySet()),
        )
        assertEquals(2, pickUnitMedia(novgorod).size)
    }

    // ── the degrade chain ───────────────────────────────────────────────────────────────────────

    @Test
    fun `no flag falls through to the coat of arms and Uttarakhand is the corpus case`() {
        val image = unitImageOf("Q1499") { property ->
            when (property) {
                "P94" -> listOf(MediaStatement("Emblem of Uttarakhand.svg", "normal", emptySet()))
                else -> emptyList()
            }
        }
        assertEquals("P94", image?.property)
        assertEquals("Emblem of Uttarakhand.svg", image?.file)
    }

    @Test
    fun `a unit with none of the three degrades to silence which is what Yunnan does today`() {
        assertNull(unitImageOf("Q43194") { emptyList() })
    }

    /**
     * The reason P237 is not in [UNIT_IMAGE_PROPERTIES] any more: it is `wikibase-item` in **62 of
     * 62** corpus cases, so a string read of it is always null and it could never have served an
     * image. The parse must return null rather than the QID — handing `Q133018` to Commons would be
     * a 404 rendered as a broken bubble.
     */
    @Test
    fun `an entity-valued claim reads as nothing rather than as a filename`() {
        val entity = entityOf(
            """{"claims":{"P237":[{"rank":"normal","mainsnak":{"snaktype":"value","datavalue":
               {"value":{"entity-type":"item","id":"Q133018"},"type":"wikibase-entityid"}}}]}}""",
        )
        assertTrue(pickUnitMedia(entity.mediaStatements("P237")).isEmpty())
    }

    /** …and the chain walks P158, the property that actually carries a seal's FILE. */
    @Test
    fun `the third rung of the degrade chain is one that can fire`() {
        assertEquals(listOf("P41", "P94", "P158"), UNIT_IMAGE_PROPERTIES)
        val image = unitImageOf("Q1") { p ->
            if (p == "P158") listOf(MediaStatement("Seal of Somewhere.svg", "normal", emptySet()))
            else emptyList()
        }
        assertEquals("P158", image?.property)
    }

    // ── the parse ───────────────────────────────────────────────────────────────────────────────

    @Test
    fun `mediaStatements keeps the rank and the qualifiers that texts throws away`() {
        val entity = entityOf(
            """{"claims":{"P41":[
               {"rank":"preferred","mainsnak":{"snaktype":"value","datavalue":
                 {"value":"Flag of Germany.svg","type":"string"}},"qualifiers":{"P580":[]}},
               {"rank":"normal","mainsnak":{"snaktype":"value","datavalue":
                 {"value":"Flag of Germany (1935-1945).svg","type":"string"}},
                 "qualifiers":{"P580":[],"P582":[]}},
               {"rank":"normal","mainsnak":{"snaktype":"novalue"}}
             ]}}""",
        )
        val statements = entity.mediaStatements("P41")
        assertEquals(3, statements.size)
        assertEquals("preferred", statements[0].rank)
        assertEquals(setOf("P580", "P582"), statements[1].qualifiers)
        assertNull(statements[2].file, "a novalue snak has no datavalue at all")
        // And the point of the whole exercise: `texts` cannot tell these apart.
        assertEquals(2, entity.texts("P41").size)
        assertEquals(listOf("Flag of Germany.svg"), pickUnitMedia(statements))
    }

    // ── the URL ─────────────────────────────────────────────────────────────────────────────────

    /**
     * The silent-failure guard. Coil has no SVG decoder wired up and most flags are SVG; without the
     * width parameter `Special:FilePath` serves `image/svg+xml` and the bubble renders empty while
     * every text counter reports a clean pass.
     */
    @Test
    fun `the URL carries a width because that is what forces a raster out of an SVG`() {
        val url = commonsFileUrl("Flag of Iowa.svg")
        assertTrue(url.endsWith("?width=$UNIT_IMAGE_WIDTH"), "got $url")
    }

    @Test
    fun `a space is percent-encoded never plus-encoded`() {
        // `URLEncoder.encode` would give `Flag+of+Iowa.svg`, which is a different (missing) file.
        assertEquals(
            "https://commons.wikimedia.org/wiki/Special:FilePath/Flag%20of%20Iowa.svg?width=640",
            commonsFileUrl("Flag of Iowa.svg"),
        )
    }

    @Test
    fun `a non-ASCII filename is UTF-8 percent-encoded`() {
        // Argentina's provinces and Brazil's states both draw filenames with accents.
        assertTrue(
            commonsFileUrl("Bandera de Neuquén.svg").contains("Neuqu%C3%A9n"),
            "expected UTF-8 bytes, got ${commonsFileUrl("Bandera de Neuquén.svg")}",
        )
    }

    @Test
    fun `the reserved characters a Commons title can hold are escaped`() {
        val url = commonsFileUrl("Flag & Seal (1867) #2.svg")
        assertTrue("&" !in url.substringBefore("?width"), "an unescaped & would truncate the path: $url")
        assertTrue("#" !in url, "an unescaped # would make the rest of the name a fragment: $url")
    }

    // ── the negative invariant ──────────────────────────────────────────────────────────────────

    /**
     * S108 — **the filename names the answer, and it must not travel with the URL.**
     *
     * `Flag of Iowa.svg` is the region rung's own secret. Nothing renders
     * [PostcardImage.attribution] during play today (S102 removed it), but a field that *would* leak
     * if something rendered it is a rail waiting to fail on the shipping path — so the filename lives
     * only on [UnitImage.file], which only the record reads. This asserts the shape of the URL rather
     * than the caller, because the caller is where the mistake would be made.
     */
    @Test
    fun `the filename is reachable only as a field never smuggled into a rendered string`() {
        val image = unitImageOf("Q1546") { property ->
            if (property == "P41") listOf(MediaStatement("Flag of Iowa.svg", "normal", emptySet()))
            else emptyList()
        }!!
        assertEquals("Flag of Iowa.svg", image.file)
        assertEquals(1, image.candidates)
        assertEquals("Q1546", image.qid)
        // The URL necessarily contains the name — it is a Commons path — which is exactly why the
        // attribution line beside it is a constant rather than a description of the file.
        assertTrue(image.url.contains("Flag%20of%20Iowa.svg"))
    }

    private fun entityOf(json: String): WikidataEntity =
        WikidataEntity(Json.parseToJsonElement(json.trimIndent()) as JsonObject)
}
