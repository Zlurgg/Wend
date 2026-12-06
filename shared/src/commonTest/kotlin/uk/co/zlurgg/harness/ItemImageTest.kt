package uk.co.zlurgg.harness

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * S109 — the town channel's pure half: **which file, and what URL comes out of it.**
 *
 * The keying itself (named, else fed-when-it-named-nothing) is asserted in `LadderBatchTest`, where a
 * real clue is generated and a real pool is dealt — the two halves are deliberately tested at
 * different altitudes because they fail differently: this one gets a file wrong, that one gets the
 * WRONG ITEM'S file, and only the second is a mismatch a player would see.
 */
class ItemImageTest {

    private fun pin(name: String, qid: String?) =
        ClueItem(name, "$name — a place", qid, ClueItemSource.PIN)

    // ── the URLs, which are the channel ─────────────────────────────────────────────────────────

    /**
     * **The width parameter is load-bearing, not cosmetic** (S108, proven on a device when the
     * Australia flag rendered). `Special:FilePath` serves the ORIGINAL bytes without it; Coil has no
     * SVG decoder, so the bubble comes back empty while every text counter reports a clean pass —
     * the failure mode this channel is most exposed to, because none of the counters can see it.
     */
    @Test
    fun `both URLs carry a width and they are not the same width`() {
        val image = itemImageOf("Q42", "The Lake", ClueItemSource.PIN, named = true) {
            listOf(MediaStatement("Lake at dawn.jpg", "normal", emptySet()))
        }!!
        assertTrue(image.url.endsWith("?width=$ITEM_IMAGE_WIDTH"), image.url)
        assertTrue(image.blurUrl.endsWith("?width=$ITEM_IMAGE_BLUR_WIDTH"), image.blurUrl)
        assertTrue(ITEM_IMAGE_BLUR_WIDTH < ITEM_IMAGE_WIDTH)
    }

    /**
     * The blur is **asked of Commons**, so the two URLs must differ only in the width — same file, one
     * request each. If they ever named different files the reveal would swap the picture rather than
     * sharpen it, which is a mismatch we manufactured ourselves.
     */
    @Test
    fun `the blurred and the sharp URL are the same file`() {
        val image = itemImageOf("Q42", "The Lake", ClueItemSource.PIN, named = true) {
            listOf(MediaStatement("Lake at dawn.jpg", "normal", emptySet()))
        }!!
        assertEquals(image.url.substringBefore("?width="), image.blurUrl.substringBefore("?width="))
        assertTrue(image.url.contains("Lake%20at%20dawn.jpg"), image.url)
    }

    // ── the pick ────────────────────────────────────────────────────────────────────────────────

    /**
     * P18 and nothing else. Enumerating every image-valued property on the 226 QIDs a town clue is
     * fed moves supply from **2.45 to 2.46** and does not move the zero at all, because every other
     * property sits on an item that already has P18 (S108 §3d) — so a degrade chain here would be
     * code for a case that does not exist.
     */
    @Test
    fun `only P18 is read — there is no degrade chain and that is measured`() {
        assertEquals("P18", ITEM_IMAGE_PROPERTY)
        val asked = mutableListOf<String>()
        itemImageOf("Q42", "The Lake", ClueItemSource.PIN, named = true) { p ->
            asked += p
            emptyList()
        }
        assertEquals(listOf("P18"), asked)
    }

    /**
     * The pick is [pickUnitMedia], shared with the unit channel rather than rewritten — *a former
     * image is a former value*, the same fact P582 already encodes for a former flag and a former
     * official language. A second matching rule here would be a rail with two answers to one policy
     * question (S81/S101/S102).
     */
    @Test
    fun `a statement that has ENDED is not the item's picture any more`() {
        val image = itemImageOf("Q42", "The Hall", ClueItemSource.PIN, named = true) {
            listOf(
                MediaStatement("The hall before the fire.jpg", "normal", setOf("P582")),
                MediaStatement("The hall today.jpg", "normal", emptySet()),
            )
        }!!
        assertEquals("The hall today.jpg", image.file)
        assertEquals(1, image.candidates, "one survived the filter, so the pick resolved")
    }

    @Test
    fun `two surviving values are both counted so the record can say the pick chose`() {
        val image = itemImageOf("Q42", "The Hall", ClueItemSource.PIN, named = true) {
            listOf(
                MediaStatement("The hall.jpg", "normal", emptySet()),
                MediaStatement("The hall from the river.jpg", "normal", emptySet()),
            )
        }!!
        assertEquals(2, image.candidates)
    }

    /**
     * **The 20% with nothing.** The rung serves its text clue exactly as it does today — there is no
     * fallback to the town's lead photograph, which is already in the opener and is not a clue the
     * second time.
     */
    @Test
    fun `an item with no P18 yields nothing and nothing is the designed behaviour`() {
        assertNull(itemImageOf("Q42", "The Lake", ClueItemSource.PIN, named = true) { emptyList() })
    }

    // ── the provenance the read needs ───────────────────────────────────────────────────────────

    /**
     * `named = false` is **case B**, not a defect: the clue described the item without printing its
     * name (S99's *"Guten Morgen"* at the country rung, one altitude down), and there is no other
     * item it wrote about instead — so no mismatch is possible. The read has to be able to separate
     * that 8% from the 50% where the picture is provably the sentence's own subject.
     */
    @Test
    fun `the record can tell case A from case B and which source answered`() {
        val a = itemImageOf("Q42", "The Lake", ClueItemSource.PIN, named = true) {
            listOf(MediaStatement("Lake.jpg", "normal", emptySet()))
        }!!
        val b = itemImageOf("Q7", "Café Zero", ClueItemSource.LISTING, named = false) {
            listOf(MediaStatement("Cafe.jpg", "normal", emptySet()))
        }!!
        assertEquals("pin" to true, a.source to a.named)
        assertEquals("listing" to false, b.source to b.named)
        assertEquals("The Lake", a.item)
        assertEquals("Café Zero", b.item)
    }

    // ── the id guard ────────────────────────────────────────────────────────────────────────────

    /**
     * `Listing.wikidata` is a **wikitext template parameter**, so it is whatever an editor typed —
     * and it is 24% of the supply, so it cannot simply be dropped. The guard is at the request, not
     * at the parse: the parse's job is to record what the article said.
     */
    @Test
    fun `a listing's id is guarded because it came out of wikitext not out of SPARQL`() {
        assertEquals("Q42", clueItemQid(" Q42 "))
        assertNull(clueItemQid("42"))
        assertNull(clueItemQid("Q 42"))
        assertNull(clueItemQid(""))
        assertNull(clueItemQid(null))
    }

    /** An upper-rung [ClueItem] is a source ARTICLE and carries neither field. */
    @Test
    fun `a clue item without a qid is simply not a candidate`() {
        assertNull(pin("Delta", null).qid)
        assertNull(ClueItem("Fixtureland", "prose").source)
    }
}
