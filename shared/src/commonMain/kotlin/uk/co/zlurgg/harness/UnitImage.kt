package uk.co.zlurgg.harness

/**
 * S108 — **the unit channel: an image that is distinctive of the country or the region, served as an
 * upper-rung clue.**
 *
 * The second of the two channels in
 * [`image-channel`](../../../../../../../docs/plans/image-channel.md), and deliberately not merged
 * with the first: the pin channel *enriches* a text surface with a photograph of a place Pip went,
 * this one **speaks where the text rung is weakest or silent**.
 *
 * ## Why an image at all, on rungs that already have prose
 *
 * **It costs no model call, so it has none of the failure modes S100–S107 spent seven sessions on.**
 * Every defect those batches found is a *generation* defect — confabulation, welds, recitation, the
 * dropped negation, the invented figure, the scrambled statistic. A fetched image has no generation
 * step, so it cannot exhibit any of them, and the one gate that matters
 * ([[project-clue-gate-principle]]) is satisfied by construction: it cannot be false.
 *
 * **And a flag is legitimate by our own leak rule.** A leak is fame that resolves the place *without
 * knowledge* ([[feedback-answer-leak-definition]]); recognising a flag **is** knowledge, the same
 * class as Louisiana crawfish or poutine. It is *derive, don't hand* (user, S85) applied to a very
 * high-resolution clue — which is an argument about **where** it fires, not whether.
 *
 * ## The pick is not a lookup, and S108 measured what that costs
 *
 * S103 asked *does the unit have a flag* and answered 94% at admin-1. It asked SPARQL, and `wdt:P41`
 * is the **truthy** predicate — it flattens rank and qualifiers away and returns one row per value.
 * That is the right shape for a coverage count and the wrong shape for a selection rule:
 *
 *     Q183 (Germany) carries SEVEN P41 statements. One is `preferred` — the current flag. Six carry
 *     P582 (end time), and one of those is **Flag of Germany (1935-1945).svg**.
 *
 * `tools/probe_unit_flag.py` measured the pick over the 86 units this corpus draws that resolve.
 * **Three of them get a different flag from a first-statement read than from the filter below** — and
 * one is the **United States, the most-drawn unit in the corpus at 98 games**, whose first statement
 * is the 49-star *Flag of the United States (1959–1960).svg*. So the filter is not tidiness; without
 * it roughly a third of games would fly a wrong flag and one country would fly a swastika.
 *
 * **The filter is the one the app already has.** [SUBNATIONAL_QUALIFIERS] — P1001 applies-to-
 * jurisdiction, P518 applies-to-part, P582 end-time — was written for the official-language rail at
 * S51 and is reused here unchanged, because *a former flag is a former value* is the same fact P582
 * already encodes for a former language. After it, the pick is unique for **83 of 86** units.
 *
 * ## The width parameter is load-bearing, not cosmetic
 *
 * Most flags on Commons are SVG and Coil has no SVG decoder wired up. `Special:FilePath` serves the
 * **original** bytes — `image/svg+xml` — unless `?width=` is given, in which case it serves a
 * rasterised PNG thumbnail. Without the width this channel fails **silently and completely**: an
 * empty bubble, a Coil error in the log, and every text counter reporting a clean pass, because none
 * of them has anything to scan ([[feedback-validate-channel-before-refining]]). The probe checked all
 * **161 picked files: 161 rasterise.**
 */
data class UnitImage(
    /** The rasterised Commons URL — the SHARP one, reached only when the player asks to look. */
    val url: String,
    /**
     * S126 — **the covered state, so a flag is the player's CHOICE rather than an announcement**
     * (user, playtest).
     *
     * The unit rung's picture is often a flag, and a flag is the highest-resolution clue this game
     * has: it resolves the country outright for anyone who knows it. That is legitimate under our own
     * leak rule — recognising a flag IS knowledge ([[feedback-answer-leak-definition]]) — but *derive,
     * don't hand* is an argument about WHERE it fires, and serving it sharp and unbidden hands it. The
     * item channel already had the answer: arrive covered, sharpen on a tap. This channel just never
     * had the field.
     */
    val blurUrl: String,
    /**
     * The Commons filename. **Record-only, and it names the answer** — *Flag of Iowa.svg* is the
     * region rung's own secret. It never reaches the model (there is no generation) and never
     * reaches a bubble (only [url] does), and it is on disk because a read that cannot say *which
     * flag* cannot check the pick.
     */
    val file: String,
    /** `P41` / `P94` / `P158` — which rung of the degrade chain answered. */
    val property: String,
    /** The unit's Wikidata id, taken from its Wikivoyage sitelink. Never from a label — see below. */
    val qid: String,
    /**
     * How many statements survived the filter. **1 is the answer; more than 1 means the rule picked
     * arbitrarily among current values** and the read should be able to see that rather than infer
     * it. Measured at 1 for 83 of 86 corpus units; the exception is Novgorod Oblast, which carries
     * its own flag twice.
     */
    val candidates: Int,
)

/**
 * The degrade chain, in order — and **the chain is really two rungs long**, which is worth stating
 * because the first cut of it shipped a third that could not fire.
 *
 * S108 wrote this as `P41 → P94 → P237` on the S103 probe's table, which counted P237 with SPARQL's
 * `wdt:` and therefore counted *having a value*. Enumerating the corpus's own entities by datatype
 * shows what that value is: **P237 is `wikibase-item` in 62 of 62 cases** — Germany's is Q133018, an
 * item describing the seal, not a file. A string read of it is always null, so as a fallback it was
 * **structurally incapable of firing**, not merely rarely needed. The image-valued property is
 * **P158 seal image**, which is on 58% of the corpus's admin-1 units, so that is what sits here now.
 *
 * **It buys no coverage, and saying so is the point.** Measured over the 86 corpus units: COUNTRY is
 * 55/55 on P41 alone; REGION is 29/31 on P41 and 30/31 with P94 — and the third rung rescues **0**
 * either way, because P94 already reaches everything P158 would. *Yunnan* has none of the three and
 * stays silent under both. The swap is a correctness fix — a rung that *can* fire in place of one
 * that cannot — not a supply improvement, and the S108 batch could not have told the two apart: all
 * 42 units answered on P41, so the fallback was never exercised at all ([[feedback-verify-the-control-is-held]]).
 */
internal val UNIT_IMAGE_PROPERTIES = listOf("P41", "P94", "P158")

/** Wide enough for a chat bubble, small enough to be a thumbnail. Any value forces the raster. */
internal const val UNIT_IMAGE_WIDTH = 640

/**
 * S126 — **the flag's covered state, and the width is NOT the item channel's.**
 *
 * A CONSTANT IS A RAIL TOO (user, S112): ask what a borrowed number's JOB is before travelling it.
 * [ITEM_IMAGE_BLUR_WIDTH] is 40 because a 40 px *photograph* is mush — its subject, depth and detail
 * are all gone. A 40 px **flag is not mush**: a flag's whole content is a few colour fields, and
 * colour survives any downscale. So the raster width cannot be what covers this channel, and copying
 * 40 here would have looked like a fix while showing Japan's flag perfectly.
 *
 * What covers it is the **render-side blur** the front-end applies while a picture is un-revealed;
 * this width only keeps the covered fetch cheap and keeps the sharp bytes a genuinely separate
 * request, exactly as the item channel does.
 *
 * **S126, second pass: 64 was still obvious** (user, playtest). A flag at 64 px is a perfectly legible
 * flag — which is the same mistake as borrowing 40, made one size smaller. 24 px is chosen so the
 * source carries barely more than its colour fields, and the front-end's blur then takes the shape
 * away; neither alone was enough, and the width is the half that can be decided here.
 */
internal const val UNIT_IMAGE_BLUR_WIDTH = 12

/**
 * One Wikidata media claim, reduced to the three things the pick depends on. A separate type rather
 * than a raw `JsonObject` so [pickUnitMedia] is a pure function that a test can hand the Germany
 * shape to without a fixture file or a network call.
 */
internal data class MediaStatement(
    /** Null for a `novalue` / `somevalue` snak, and for a claim whose value is an entity. */
    val file: String?,
    val rank: String,
    val qualifiers: Set<String>,
)

/**
 * The surviving media files for one property, best first. Empty when the property says nothing
 * **current** — which is the honest answer for a unit whose only flag statement has ended.
 *
 * Three steps, and each one is doing work the corpus exercises:
 *  1. **drop deprecated and valueless** — a `novalue` snak is a statement that the unit has no flag;
 *  2. **drop the historical and the scoped** ([SUBNATIONAL_QUALIFIERS]) — this is what removes six of
 *     Germany's seven, including the 1935–1945 flag, and the United States' 49-star 1959–1960 one;
 *  3. **prefer `preferred`** — where Wikidata has already been asked this question, take its answer.
 *     Switzerland and Greece are decided here rather than at step 2.
 */
internal fun pickUnitMedia(statements: List<MediaStatement>): List<String> {
    val kept = statements.filter {
        it.file != null && it.rank != "deprecated" && (it.qualifiers intersect SUBNATIONAL_QUALIFIERS).isEmpty()
    }
    val preferred = kept.filter { it.rank == "preferred" }
    return (preferred.ifEmpty { kept }).mapNotNull { it.file }.distinct()
}

/**
 * The rasterised Commons URL for [file].
 *
 * Percent-encoded as a path segment rather than with `URLEncoder`, which encodes a space as `+` —
 * wrong in a path, and every flag filename has spaces in it.
 */
internal fun commonsFileUrl(file: String, width: Int = UNIT_IMAGE_WIDTH): String =
    "https://commons.wikimedia.org/wiki/Special:FilePath/${encodeCommonsPath(file)}?width=$width"

private fun encodeCommonsPath(raw: String): String = buildString {
    for (byte in raw.encodeToByteArray()) {
        val c = byte.toInt().toChar()
        val unreserved = c in 'A'..'Z' || c in 'a'..'z' || c in '0'..'9' || c in "-_.~"
        if (unreserved) append(c) else append('%').append(HEX[(byte.toInt() shr 4) and 0xF]).append(HEX[byte.toInt() and 0xF])
    }
}

private const val HEX = "0123456789ABCDEF"

/**
 * The first property in [UNIT_IMAGE_PROPERTIES] that yields a current file for [qid], or null.
 *
 * [statementsOf] is a lookup rather than the entity itself so this stays pure and testable — the one
 * caller passes `entity::mediaStatements`.
 */
internal fun unitImageOf(qid: String, statementsOf: (String) -> List<MediaStatement>): UnitImage? {
    for (property in UNIT_IMAGE_PROPERTIES) {
        val files = pickUnitMedia(statementsOf(property))
        val file = files.firstOrNull() ?: continue
        return UnitImage(
            url = commonsFileUrl(file),
            blurUrl = commonsFileUrl(file, UNIT_IMAGE_BLUR_WIDTH),
            file = file,
            property = property,
            qid = qid,
            candidates = files.size,
        )
    }
    return null
}
