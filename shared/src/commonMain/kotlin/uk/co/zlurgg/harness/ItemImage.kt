package uk.co.zlurgg.harness

import uk.co.zlurgg.platform.Log

/**
 * S109 — **the town channel: a picture of the thing the clue just described.**
 *
 * The other half of [`image-channel`](../../../../../../../docs/plans/image-channel.md), and the
 * opposite shape to [UnitImage]: the unit channel *speaks where a rung is silent*, this one
 * **enriches a rung that already spoke**. It rides WITH the clue's text rather than instead of it,
 * so it costs no clue slot and cannot make the town rung quieter (§4, shape (a)).
 *
 * ## It is not a channel with a selection problem — it is a PROPERTY of a fed item (user, S108)
 *
 * *"If a clue / activity comes with an image we should use it — isn't that the kind of natural
 * connection between image + activity that we were looking for the model ideally to make, given for
 * free?"* Every earlier cut of the plan treated the image as its own channel and then had to answer
 * *which* items get one, what the cap is, what the fallback is. There is no selection here: the clue
 * is written about fed items, so the picture is of the thing the sentence is about, or there is no
 * picture. *"Does the image relate to the content"* — the Test-2 item this was upgraded from — is
 * **satisfied by construction rather than by a rule**, with no model call and nothing to rank.
 *
 * ## The key is NAMED, else fed-when-it-named-nothing, and the 15-point gap is why
 *
 * A town clue is dealt `CLUE_POOL_SIZE` items and usually writes about one, so *"the item the clue
 * came with"* has two readings. Measured over 266 recorded town clues
 * (`tools/probe_town_image_supply.py`):
 *
 *  - **A — 135 (50%)** named an item that has an image. Perfect: the picture is the sentence's own
 *    subject.
 *  - **B — 23 (8%)** named nothing the string test could see but were fed an image. **No mismatch is
 *    possible** — there is no other item it wrote about instead. This is [namedInOpener] being a
 *    string test, the same thing S99 saw at the country rung, where St. Christoph's clue *used*
 *    German — *"Guten Morgen"* — without ever writing the word and scored `named = 0`.
 *  - **C — 15 (5%)** named the **other** fed item. The only true mismatch, and the only one worth
 *    designing against.
 *
 * ⇒ keying on FED covers 65% with 15 mismatches; on NAMED, 50% with none; **NAMED else
 * fed-when-it-named-nothing covers 59% with none.** Six points cheaper than *fed* and it can never
 * show a photograph of the item the clue passed over. Three town clues in five arrive with a picture
 * of what they are describing, for free.
 *
 * ## Blur-to-reveal is asked of COMMONS, never of the client
 *
 * `Modifier.blur` is **API 31+ against `minSdk = 24`**, where it is a **silent no-op that renders the
 * sharp photograph** — the worst available failure for this feature and one no counter would catch.
 * `Special:FilePath?width=40` returns an **837-byte** JPEG (verified S108 on
 * `Bouzigues, Hérault 08.jpg`, against 157 KB sharp); upscaled into a bubble it reads as the heavy
 * blur the plan asks for, and the sharp bytes are genuinely not on the device until the player taps.
 *
 * And **the width parameter is the channel**, not a size preference — see [UnitImage]. Without it
 * Commons serves the original bytes, an SVG renders nothing through Coil, and **every text counter
 * reports a clean pass** because none of them has anything to scan.
 */
data class ItemImage(
    /** The sharp Commons URL, fetched only when the player asks for it. */
    val url: String,
    /** The 40px thumbnail — what the bubble shows first, and the only bytes on the device until a tap. */
    val blurUrl: String,
    /**
     * The Commons filename. **Record-only, and it can name the answer** — a town clue's item is a
     * venue in the answer's own town. It never reaches the model (there is no generation) and never
     * reaches a bubble (only the two URLs do), and it is on disk because a read that cannot say
     * *which picture* cannot check the key.
     */
    val file: String,
    /** The item's Wikidata id — [NearPin.qid] for a pin, [Listing.wikidata] for a menu listing. */
    val qid: String,
    /**
     * How many P18 statements survived the filter. **1 is the answer**; more than one means the rule
     * picked arbitrarily among current values, and the read should see that rather than infer it.
     * Same field, same reason, as [UnitImage.candidates].
     */
    val candidates: Int,
    /** The fed item this is a picture of. Record-only — it is a name inside the answer's town. */
    val item: String,
    /** Which of the two QID sources answered: `pin` or `listing`. 28% / 24% predicted. */
    val source: String,
    /**
     * True when the clue **named** [item]; false when it named nothing and this is the fed item
     * (case B above). The two are different facts about the same rule and the read needs both: B is
     * the one where *"did the image match what the clue said"* cannot be answered by a string.
     */
    val named: Boolean,
)

/** Which channel a [ClueItem]'s QID came from. Null above the town rung, whose item is an article. */
enum class ClueItemSource { PIN, LISTING }

/**
 * **P18 image, and there is no second rung to this chain.**
 *
 * S108's unit channel degrades P41 → P94 → P158 because a flag, a coat of arms and a seal are three
 * different pictures of one unit. An ITEM has one: enumerating every image-valued property on the
 * 226 QIDs fed to town clues — interior, aerial, panorama, banner, nighttime, locator — moves supply
 * from **2.45 to 2.46** and does not move the zero at all, because every other property sits on an
 * item that already has P18. **Do not go looking again** (S108, §3d).
 */
internal const val ITEM_IMAGE_PROPERTY = "P18"

/** Wide enough for a chat bubble. Any value forces the raster; see [UnitImage]. */
internal const val ITEM_IMAGE_WIDTH = 640

/**
 * The blurred state, and it is a **fetch parameter rather than a render effect** — see the class doc.
 * 837 bytes measured; small enough that the sharp image is a genuinely separate request.
 */
internal const val ITEM_IMAGE_BLUR_WIDTH = 40

/**
 * The P18 picture for one fed item, or null.
 *
 * [statementsOf] is a lookup rather than the entity so this stays pure and testable — the one caller
 * passes `entity::mediaStatements`.
 *
 * **The pick is [pickUnitMedia], unchanged**, and sharing it is the point: a former image is a former
 * value, which is what P582 already encodes for a former flag and a former official language. A
 * second matching rule here would be a rail with two answers to one policy question (S81/S101/S102).
 */
internal fun itemImageOf(
    qid: String,
    item: String,
    source: ClueItemSource,
    named: Boolean,
    statementsOf: (String) -> List<MediaStatement>,
): ItemImage? {
    val files = pickUnitMedia(statementsOf(ITEM_IMAGE_PROPERTY))
    val file = files.firstOrNull() ?: return null
    return ItemImage(
        url = commonsFileUrl(file, ITEM_IMAGE_WIDTH),
        blurUrl = commonsFileUrl(file, ITEM_IMAGE_BLUR_WIDTH),
        file = file,
        qid = qid,
        candidates = files.size,
        item = item,
        source = if (source == ClueItemSource.PIN) "pin" else "listing",
        named = named,
    )
}

/**
 * S109 — a Wikidata id we are willing to ask about, or null.
 *
 * [NearPin.qid] comes out of SPARQL and is always well-formed; [Listing.wikidata] is a **wikitext
 * template parameter**, so it is whatever an editor typed — a bare number, a `Q` with a space, an
 * empty `wikidata=`. The guard is here rather than at the parse because the parse's job is to record
 * what the article said, and this is the one place that turns it into a request.
 */
internal fun clueItemQid(raw: String?): String? =
    raw?.trim()?.takeIf { ITEM_QID.matches(it) }

private val ITEM_QID = Regex("^Q[0-9]+$")

/**
 * S109 — one `wbgetentities` read per candidate item, off the guess path.
 *
 * Its own tiny class rather than a method on [UpperRungFetcher] because nothing here resolves a
 * title, walks `{{IsPartOf}}` or slices an article: the QID is already in hand — on [NearPin.qid]
 * since S89 and on [Listing.wikidata] since S81, where it has been **fetched, recorded and never
 * read by anything**. It is 24% of the supply.
 */
class ItemImageFetcher(private val wikidata: WikidataClient) {

    /**
     * The picture for [item], or null — because it carries no id, because the read failed, or because
     * the item genuinely has no P18. All three are the same thing to the caller: **the rung serves
     * its text clue exactly as it does today**. There is no fallback to the town's lead photograph;
     * that image is already in the opener and showing it twice is not a clue.
     *
     * [named] is *"the clue wrote this item's name"*, passed rather than derived because the string
     * test lives at the generation ([uk.co.zlurgg.game.GameSession]) and its result is a fact about
     * the pick that the record has to carry.
     */
    suspend fun image(item: ClueItem, named: Boolean): ItemImage? {
        val qid = clueItemQid(item.qid) ?: return null
        val source = item.source ?: return null
        val entity = runCatching { wikidata.read(qid) }.getOrNull() ?: return null
        val image = itemImageOf(qid, item.name, source, named, entity::mediaStatements)
        if (image == null) {
            Log.i(TAG, "${item.name} ($qid) has no $ITEM_IMAGE_PROPERTY — the clue serves text alone")
        }
        return image
    }

    private companion object {
        const val TAG = "ItemImage"
    }
}
