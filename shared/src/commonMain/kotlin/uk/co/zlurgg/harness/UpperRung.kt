package uk.co.zlurgg.harness

import uk.co.zlurgg.platform.Log

/**
 * S100 — **THE UPPER RUNGS' MATERIAL: the country's and the region's own Wikivoyage article, sliced
 * the way S76's Test 1 sliced it.**
 *
 * ## What this is a port of, and the correction it carries
 *
 * S76 Test 1 asked *does each ladder tier have real clues on Bonsai* and answered **yes at country
 * (5/5, zero leaks) and yes at region (the hinge)**. Both the CLAUDE.md summary and the S100 kickoff
 * describe that country tier as *"language + dish"* — and reading the harness that produced it
 * (`read_clues.py`, `COUNTRY_READS`) shows that is a description of **what the model wrote**, not of
 * **what it was fed**. What it was fed is this: the country's own Wikivoyage article, its Eat /
 * Climate / Talk / Understand sections in that order under per-section caps, name-stripped, capped
 * at 900 characters, under one prose heading. The döner kebab and the *Deutsch* came **out of** the
 * prose; nobody handed Bonsai a dish.
 *
 * That correction is why there is no Wikidata typed-fact assembly here. Feeding the prose is the
 * measured recipe ([[feedback-port-every-surface]]), it subsumes the typed channels the kickoff's
 * probe sorted (the Talk section *is* the language, the Eat section *is* the dish, Respect is the
 * etiquette line), and it leaves the semantic choice with the model rather than with a table on our
 * side ([[feedback-ai-driven-choices]]). Shipping the measured recipe also means a bad first read is
 * the **recipe's**, not an untested edit's ([[feedback-validate-channel-before-refining]]) — which is
 * the same argument already written into `BonsaiPrompts.CLUE_SYSTEM_V1`.
 *
 * **What the kickoff's share-count probe is still for.** It sorted *typed attributes* and its result
 * stands where one is fed: `WikidataClient.statesSharing` is what frees a shared language in the leak
 * rail, and it is now general rather than language-only. It is a rail input, not a feed.
 *
 * ## The three measured hazards this is built around
 *
 *  - **failure tracks ARTICLE SIZE, not altitude** (S80: Alberta Rockies at 609 chars produced a
 *    car-park; Buckinghamshire at 1,196 produced country pubs) ⇒ [MIN_RUNG_SOURCE_CHARS], and below
 *    it the rung degrades to **arrow-only**, recorded, rather than retrying;
 *  - **name-stripping degrades by centrality** ([[project-name-stripping-degrades-by-centrality]]) —
 *    a region article is *about* the region, so its name is everywhere and excising it can weld
 *    fragments together (S76's California produced a fake *"Wetsuits cuisine"*). Excision is kept
 *    anyway, because S89 measured the alternative — dropping every sentence that names the answer —
 *    removing the identity sentence of 25 pins out of 27. The read has to check for invented
 *    compounds by hand; no counter catches one;
 *  - **image captions stay** at country and region altitude (S80 measured stripping them as a
 *    sub-continent-and-above rule). [cleanRungProse] removes the image *parameters* — `thumb|300px|`
 *    — and leaves the caption text, which is what `fetch_context.clean_understand` did.
 *
 * ## Resolving the article, which is the region tier's own problem
 *
 * The **unit** always comes from the rung (Nominatim's country code and admin-1), because that is
 * what the win is scored on and a clue narrowing toward some other unit is worse than no clue. The
 * **title** is a separate question, and the S100 probe found 3 of 27 admin-1 names resolving to a
 * **disambiguation page** — *Washington*, *Victoria* and *New York* are each a more famous place on
 * Wikivoyage than the state Nominatim meant. Two ways out, both used, in this order:
 *
 *  1. the town article's `{{IsPartOf|…}}` chain, which yields a real Wikivoyage title **by
 *     construction** and so cannot land on a disambiguation page at all — accepted only when it names
 *     the rung's own unit;
 *  2. Wikivoyage's own disambiguation convention — *Washington (state)*, *Victoria (Australia)* —
 *     then the bare name, then a search.
 *
 * And every candidate is **verified by what came back** rather than trusted: a disambiguation page
 * has zero Understand / Eat / Talk, so [MIN_RUNG_SOURCE_CHARS] rejects it without needing a separate
 * disambiguation test. One guard, two failure modes.
 */
enum class RungTier {
    COUNTRY,
    REGION,
}

/**
 * S100 — what one upper rung was fed, and where it came from.
 *
 * [title] and [sourceChars] are on the record beside the clue for the same reason `fed_items` is:
 * without them a thin clue on disk cannot be told apart from a thin *article* on disk, and those have
 * opposite fixes.
 */
data class UpperRungMaterial(
    val title: String,
    val prose: String,
    val sourceChars: Int,
    /**
     * S101 — which section won the primacy slot, and how many sentences into it the slice starts.
     *
     * On the material, and **from there onto the record** ([uk.co.zlurgg.game.ClueGeneration]) because
     * the rotation's whole job is to stop the slot being a constant, and **a fix nobody can compute is
     * not a fix**: without these two, a batch read can see that the clues differ but not that the
     * ROTATION is why. They are also the cheapest possible answer to *did it actually fire* —
     * [ROTATION_OFF] leaves them at `"Eat" to 0` forever.
     *
     * **They were written and then not carried, for one commit.** The first cut of this KDoc claimed
     * the record already had them while [buildRungSlice]'s output stopped at a log line, so the batch
     * they exist for would have been read without them. Same class as S100 §3.6 and S97's missing
     * `text`, caught before the batch rather than after.
     */
    val leadSection: String = "",
    /**
     * S102 — **which WINDOW of the leading section the slice starts at**, not a sentence count.
     * Renamed from `sentenceOffset` because it no longer holds one: see [buildRungSlice].
     */
    val sliceWindow: Int = 0,
    /**
     * S102 — the rung's own typed leak terms ([UpperRungFetcher.typedRead]), so the GENERATION
     * forbids what the FETCH excised. Handing back only the prose would leave the output rail
     * ignorant of the capital and the currency the input rail had just removed — the same
     * two-rules-one-question split, one layer up.
     */
    val typedForbidden: List<String> = emptyList(),
    /**
     * S108 — the unit's own Wikidata id, from its Wikivoyage **sitelink**.
     *
     * **Never from a label.** The S103 probe resolved units by name and said so in its own hedge:
     * *Tierra del Fuego* label-matches an archipelago and a territory, neither of them the province,
     * the same disambiguation class S100 hit with *Washington*, *Victoria* and *New York*. The app
     * has the article, and `pageWikidataId` on an article is exact — so the channel is built on the
     * key the probe could only approximate.
     *
     * Null when [UpperRungFetcher] was given no [WikidataClient] (every fixture path).
     */
    val qid: String? = null,
    /**
     * S108 — **the unit image, off the SAME entity read the typed leak terms already make.**
     *
     * Zero extra requests on this path, which is the whole reason it rides on the material rather
     * than being fetched beside it. The degrade path — no article, so no material at all — has no
     * entity read to ride on and pays for its own ([UpperRungFetcher.unitImage]).
     */
    val image: UnitImage? = null,
)

/**
 * S100 — what one upper rung needs looked up. A request object rather than five parameters so the
 * game can hold the fetch as a one-argument function and stay decoupled from [UpperRungFetcher], the
 * same seam `itineraryContext` uses.
 *
 * @param unitName the rung's own name — what the clue must narrow toward, and what it must not write.
 *   From Nominatim (admin-1) or Wikidata (P17 label), **never** from the article: the win is scored
 *   on the rung, so a clue narrowing toward some other unit is worse than no clue.
 * @param countryName the enclosing country, used only to disambiguate a region title.
 * @param townTitle the resolved town article, whose `{{IsPartOf}}` chain is the first and best source
 *   of a real region title. Already cached by the opener's own fetch, so following it is free.
 * @param forbidden the rung-scoped leak terms ([uk.co.zlurgg.game.forbiddenAtOrBelow]) — excised from
 *   the fed prose so the model is not handed the answer to parrot.
 */
data class UpperRungRequest(
    val tier: RungTier,
    val unitName: String,
    val countryName: String?,
    val townTitle: String?,
    val forbidden: List<String>,
    /**
     * S101 — which slice of the article this game gets. See [buildRungProse].
     *
     * Defaulted to [ROTATION_OFF] so every existing caller and fixture keeps the S100 slice exactly,
     * and the rotation is something a test turns ON rather than something it has to hold still.
     */
    val rotationSeed: Int = ROTATION_OFF,
    /**
     * S124 — whether the assembled slice MARKS its section boundaries. See
     * [uk.co.zlurgg.game.ArmRails.sectionSeam] for the measurement and the pre-registered read.
     *
     * Defaulted off for the same reason [rotationSeed] defaults to [ROTATION_OFF]: every existing
     * caller and fixture keeps the slice it already had, byte for byte, and the seam is something a
     * test turns ON rather than something it has to hold still.
     */
    val sectionSeam: Boolean = false,
)

/**
 * S80/S100 — the floor a rung's SOURCE sections must clear before it is allowed to speak.
 *
 * Measured twice, from opposite directions, and they agree. S80: rung failures track article size —
 * the mush and confabulation cases sit under ~1,500 characters of source sections. S100's region
 * probe over the 27 admin-1 rungs the corpus has actually built: **22 of 27 (81%)** clear 1,500
 * characters of Understand + Eat + Talk, and the five that do not are exactly the five that should
 * not speak — three disambiguation pages (0 chars in every section), one missing article, and
 * Novgorod Oblast with **1 character of Eat**.
 *
 * Applied to the RAW sections rather than to the assembled slice, because the slice is capped at
 * [RUNG_CONTEXT_CAP] and a floor measured after a cap can only ever say "the cap fired".
 */
const val MIN_RUNG_SOURCE_CHARS = 1_500

/**
 * The per-section caps and their ORDER, byte-exact with `read_clues.SECTION_CAPS`.
 *
 * **Eat first is the S76 primacy fix, not a preference.** 1-bit latches onto the most vivid fed
 * detail ([[project-1bit-vivid-detail-hijack]]), so leading with Understand let a stray image caption
 * buried in it ("Emerald Bay, Lake Tahoe") hijack the whole clue. Leading with the distinctive
 * sections — what people eat, what the weather does, how they speak — puts the material that
 * *narrows* in the position the model actually reads.
 *
 * Climate is a level-3 subsection under Understand on Wikivoyage, so it is extracted differently
 * ([extractSubsection]); everything else is a level-2 section.
 */
internal val RUNG_SECTION_CAPS: List<Pair<String, Int>> = listOf(
    "Eat" to 340,
    "Climate" to 220,
    "Talk" to 200,
    "Understand" to 320,
)

/** Total fed clue-context cap, byte-exact with `read_clues.CONTEXT_CAP`. Fits `-c 4096` comfortably. */
internal const val RUNG_CONTEXT_CAP = 900

/** How far up the `{{IsPartOf}}` chain the region title resolver will walk before giving up. */
private const val IS_PART_OF_MAX_HOPS = 4

private const val TAG = "UpperRung"

/**
 * S108 — what ONE entity read yields, so the unit image is free wherever the typed leak terms are.
 *
 * S102 read the rung's Wikidata item for its capital and its currency and threw the entity away. The
 * unit image wants the same item, and fetching it twice would be a second round trip for a fact
 * already in hand — so the read returns all three of its products and the caller takes what it needs.
 *
 * [qid] is populated even when the entity read itself fails, because *which item* is a fact worth
 * recording separately from *what the item said*.
 */
internal data class TypedRead(
    val qid: String? = null,
    val terms: List<String> = emptyList(),
    val image: UnitImage? = null,
)

/**
 * S100 — fetches an upper rung's material. One class rather than more methods on
 * [WikivoyagePrimaryFetcher] because nothing here touches listings, the menu, pins or the opener: it
 * resolves one article title and slices one article.
 *
 * The cache is the same article cache the town path uses, so an upper-rung article is fetched once
 * and then **shared across games** — every game in the USA wants the same *United States of America*
 * article, and 43 of the 80 recorded games are `COUNTRY→TOWN`. Wikimedia 429s a burst hard, and this
 * is the one fetch in the codebase whose hit rate rises with how much the bench is used.
 */
class UpperRungFetcher(
    private val client: WikivoyageClient,
    private val cache: WikitextCache? = null,
    // S102 — the rung's OWN typed leak terms. Null keeps every existing fixture on the chain-only
    // forbidden set, so a test opts in to the network rather than having to stub it out.
    private val wikidata: WikidataClient? = null,
) {

    /**
     * S102 — **the leak terms the chain cannot supply**, read off the rung's own Wikidata item.
     *
     * [uk.co.zlurgg.game.forbiddenAtOrBelow] is built from the CHAIN — the rung names plus the
     * country's demonyms — so it is structurally blind to anything that resolves the unit without
     * being one of its parents. The S102 batch produced two of those and neither was flagged:
     *
     *  - **Honolulu.** The Hawaii region clue wrote *"Oahu, the largest island and home to
     *    Honolulu"*. The forbidden set was `[Hawaii, Hilo]`. A capital resolves its unit by
     *    definition, so **P36 is always forbidden** — no share count, because there is nothing to
     *    share.
     *  - **`Ft`.** The Hungary clue spent over half its 81 words on a price list in forint. A
     *    currency abbreviation is in no chain either. **P38 takes the S99 share treatment**: the euro
     *    and the US dollar are shared by many states and narrow rather than resolve, so a currency is
     *    forbidden only when few states use it — the same measurement, not a judgement, that decides
     *    a language ([[feedback-answer-leak-definition]]).
     *
     * **P47 (shares border with) is deliberately NOT here.** It leaked in the S101 Wikipedia arm
     * (*"bordered by Maryland to the north, Virginia to the south"*) and that source was rejected;
     * on the shipping feed it has never fired. Building a rail for a failure that only exists in a
     * source we are not using is the thing S100 did once already.
     */
    private suspend fun typedRead(title: String): TypedRead {
        val wd = wikidata ?: return TypedRead()
        val q = runCatching { client.pageWikidataId(title) }.getOrNull() ?: return TypedRead()
        val entity = runCatching { wd.read(q) }.getOrNull() ?: return TypedRead(qid = q)
        // S108 — the image comes off this entity, so the unit channel is free wherever the article
        // cleared the floor. `unitImageOf` walks P41 → P94 → P237 under the same rank + historical
        // filter the language rail uses; see [uk.co.zlurgg.harness.UnitImage].
        val image = unitImageOf(q, entity::mediaStatements)
        val out = mutableListOf<String>()
        // The capital, and the capital's own name only — not "capital of X", which the label never is.
        val capitals = runCatching { wd.labelsOf(entity.allItems("P36")) }.getOrNull().orEmpty()
        out += capitals.values
        for (currencyQ in entity.allItems("P38")) {
            val shared = runCatching { wd.statesSharing("P38", currencyQ) }.getOrNull() ?: 0
            if (shared >= PlaceContext.MIN_SHARING_STATES) continue
            runCatching { wd.labelsOf(listOf(currencyQ)) }.getOrNull()?.values?.let { out += it }
            // P5061 unit symbol (`Ft`, `DH`) and P498 ISO 4217 (`HUF`) — the forms a price list uses,
            // and neither is the label, so reading the label alone would have missed the S102 leak.
            val money = runCatching { wd.read(currencyQ) }.getOrNull()
            out += money?.texts("P5061").orEmpty()
            out += money?.texts("P498").orEmpty()
        }
        return TypedRead(
            qid = q,
            terms = out.map { it.trim() }.filter { it.length >= 2 }.distinct(),
            image = image,
        )
    }

    /**
     * S108 — **the unit image when there is NO article**, which is the case the channel was proposed
     * for: a rung under [MIN_RUNG_SOURCE_CHARS] degrades to arrow-only and says nothing at all today.
     *
     * It pays for its own resolve because there is no [tryTitle] to ride on — the same candidate
     * list, taking the first title that resolves to a Wikidata item rather than the first that
     * clears the floor. A disambiguation page resolves to a disambiguation ITEM, which has no P41,
     * so that path degrades to null on its own without a second guard.
     *
     * **Called only when [fetch] returned null**, so the happy path never pays for it.
     */
    suspend fun unitImage(req: UpperRungRequest): UnitImage? {
        val wd = wikidata ?: return null
        if (req.unitName.isBlank()) return null
        val candidates = rungTitleCandidates(
            tier = req.tier,
            unitName = req.unitName,
            countryName = req.countryName,
            walkTitles = if (req.tier == RungTier.REGION) isPartOfChain(req.townTitle) else emptyList(),
            searched = null,
        )
        for (title in candidates) {
            val q = runCatching { client.pageWikidataId(title) }.getOrNull() ?: continue
            val entity = runCatching { wd.read(q) }.getOrNull() ?: continue
            val image = unitImageOf(q, entity::mediaStatements) ?: continue
            Log.i(TAG, "${req.tier} '${req.unitName}' has no article but has ${image.property} ${image.file}")
            return image
        }
        Log.i(TAG, "${req.tier} '${req.unitName}': no article and no unit image — genuinely arrow-only")
        return null
    }

    /**
     * The material for one rung, or **null** when no candidate article cleared the floor — which the
     * caller records as an honest arrow-only degrade rather than retrying
     * ([[feedback-robust-primitive-first]]).
     */
    suspend fun fetch(req: UpperRungRequest): UpperRungMaterial? {
        val (tier, unitName, countryName, townTitle, forbidden) = req
        if (unitName.isBlank()) return null
        val named = rungTitleCandidates(
            tier = tier,
            unitName = unitName,
            countryName = countryName,
            // The walk is I/O and the ordering is not, so only the walk happens out here.
            walkTitles = if (tier == RungTier.REGION) isPartOfChain(townTitle) else emptyList(),
            searched = null,
        )
        val tried = mutableListOf<String>()
        for (title in named) {
            tried += title
            tryTitle(tier, unitName, title, forbidden, req.rotationSeed, req.sectionSeam)
                ?.let { return it }
        }
        // **The search is the last resort and costs a request**, so it is asked for only when every
        // named candidate has failed. For a country that is essentially never — Wikidata's P17 label
        // is already Wikivoyage's own title — which is why it is not part of the list above.
        val searched = runCatching { client.searchArticleTitle(unitName) }.getOrNull()
        if (searched != null && searched !in tried) {
            tried += searched
            tryTitle(tier, unitName, searched, forbidden, req.rotationSeed, req.sectionSeam)
                ?.let { return it }
        }
        Log.i(TAG, "$tier '$unitName': no article cleared the floor (tried ${tried.joinToString(", ")}) — arrow-only")
        return null
    }

    /** One candidate title: fetch it, measure it against the floor, slice it. Null if it fails. */
    private suspend fun tryTitle(
        tier: RungTier,
        unitName: String,
        title: String,
        forbidden: List<String>,
        rotationSeed: Int,
        sectionSeam: Boolean,
    ): UpperRungMaterial? {
        val wikitext = fetchWikitext(title)?.takeIf { it.isNotBlank() } ?: return null
        val sections = rungSections(wikitext)
        val sourceChars = sections.sumOf { it.second.length }
        if (sourceChars < MIN_RUNG_SOURCE_CHARS) {
            Log.i(
                TAG,
                "$tier '$unitName' → '$title' is too thin ($sourceChars < $MIN_RUNG_SOURCE_CHARS " +
                    "chars of ${RUNG_SECTION_CAPS.joinToString("/") { it.first }}) — trying the next title",
            )
            return null
        }
        // S102 — the typed terms are read only AFTER a title has cleared the floor, so a rejected
        // candidate costs no Wikidata calls. They join the chain's forbidden set for BOTH halves of
        // the rail: excised from the prose here, and returned so the generation forbids them too.
        val read = typedRead(title)
        val typed = read.terms
        val allForbidden = (forbidden + typed).distinct()
        val (prose, leadSection, sliceWindow) =
            buildRungSlice(sections, allForbidden, rotationSeed, sectionSeam)
        if (prose.isBlank()) return null
        Log.i(
            TAG,
            "$tier '$unitName' → '$title': $sourceChars source chars → ${prose.length} fed, " +
                "leading on $leadSection+$sliceWindow " +
                "(forbidden: ${allForbidden.take(6).joinToString(", ").ifEmpty { "—" }}" +
                (if (typed.isEmpty()) "" else "; typed: ${typed.joinToString(", ")}") + ")",
        )
        return UpperRungMaterial(
            title = title,
            prose = prose,
            sourceChars = sourceChars,
            leadSection = leadSection,
            sliceWindow = sliceWindow,
            typedForbidden = typed,
            qid = read.qid,
            image = read.image,
        )
    }

    /**
     * The `{{IsPartOf|…}}` chain above [townTitle], nearest parent first.
     *
     * Bounded at [IS_PART_OF_MAX_HOPS] and guarded against a cycle.
     *
     * **The honest cost, because the kickoff's version of this claim was for a single hop.** The
     * town's own article is already cached, so the *first* hop is free; the rest are real requests
     * the first time a region is played (a US chain is typically town → sub-region → region). They
     * cache, and upper-rung articles are shared across games, so the cost falls to zero with use —
     * but a fresh cache pays up to [IS_PART_OF_MAX_HOPS] fetches for the region rung, and the walk
     * runs FIRST, before the cheaper naming conventions. That ordering is deliberate: the walk is the
     * only candidate that cannot be a disambiguation page, and the three corpus cases where it
     * matters (*Washington*, *Victoria*, *New York*) are exactly the ones where trusting a name fails.
     */
    private suspend fun isPartOfChain(townTitle: String?): List<String> {
        var title = townTitle?.takeIf { it.isNotBlank() } ?: return emptyList()
        val chain = mutableListOf<String>()
        val seen = mutableSetOf(title.lowercase())
        repeat(IS_PART_OF_MAX_HOPS) {
            val wikitext = fetchWikitext(title) ?: return chain
            val parent = parseIsPartOf(wikitext) ?: return chain
            if (!seen.add(parent.lowercase())) return chain
            chain += parent
            title = parent
        }
        return chain
    }

    private suspend fun fetchWikitext(title: String): String? =
        cache?.getOrFetch(title) { client.parseWikitext(title) } ?: client.parseWikitext(title)
}

/**
 * S100 — **the titles to try for one rung, best first.** Pure, so the ordering that carries the
 * region tier's whole risk can be tested without a network.
 *
 * The COUNTRY tier barely needs this — Wikidata's P17 label is already Wikivoyage's own title in
 * nearly every case — and the REGION tier is why it exists. Order, and the reason for each place:
 *
 *  1. **the `{{IsPartOf}}` walk**, filtered to a title that names this rung's unit. It is the only
 *     candidate that **cannot** be a disambiguation page, because it was read off a real Wikivoyage
 *     article's own parent link. Where Wikivoyage's parent chain disagrees with Nominatim's admin-1
 *     the **rung wins** — the rung is what the guess is scored against — so a non-matching walk title
 *     is discarded rather than used;
 *  2. **`Unit (Country)`**, Wikivoyage's own convention — *Victoria (Australia)*;
 *  3. **`Unit (state)`** — *Washington (state)*, *New York (state)*;
 *  4. the **bare name**, which is right for the other 24 of 27 and a disambiguation page for those
 *     three — caught downstream by the character floor rather than by a special case here;
 *  5. whatever **search** returns, as the last resort.
 */
internal fun rungTitleCandidates(
    tier: RungTier,
    unitName: String,
    countryName: String?,
    walkTitles: List<String>,
    searched: String?,
): List<String> {
    val out = mutableListOf<String>()
    if (tier == RungTier.REGION) {
        walkTitles.firstOrNull { namesUnit(it, unitName) }?.let { out += it }
        countryName?.takeIf { it.isNotBlank() }?.let { out += "$unitName ($it)" }
        out += "$unitName (state)"
    }
    out += unitName
    if (searched != null) out += searched
    return out.distinct()
}

/**
 * S100 — the `{{IsPartOf|Snowdonia}}` template's argument, underscore-normalised, or null.
 *
 * Wikivoyage writes the parent with underscores for a multi-word title (`United_States_of_America`)
 * and the API's own titles use spaces, so the normalisation is not cosmetic — an un-normalised title
 * 404s.
 */
internal fun parseIsPartOf(wikitext: String): String? =
    RE_IS_PART_OF.find(wikitext)
        ?.groupValues?.get(1)
        ?.substringBefore('|')
        ?.replace('_', ' ')
        ?.trim()
        ?.takeIf { it.isNotEmpty() }

private val RE_IS_PART_OF = Regex("""\{\{\s*IsPartOf\s*\|\s*([^}]+)\}\}""", RegexOption.IGNORE_CASE)

/**
 * Does [title] name [unitName] — ignoring Wikivoyage's parenthetical disambiguator?
 *
 * *Washington (state)* names *Washington*; *Washington, D.C.* does not.
 */
internal fun namesUnit(title: String, unitName: String): Boolean =
    title.substringBefore('(').trim().equals(unitName.trim(), ignoreCase = true)

/**
 * S100 — the raw sections this tier reads, in [RUNG_SECTION_CAPS] order, cleaned but **not** capped
 * and **not** name-stripped. Separate from [buildRungProse] because the floor is measured on what the
 * article has and the feed is what survives the caps; measuring the floor after the cap could only
 * ever report that the cap fired.
 */
internal fun rungSections(wikitext: String): List<Pair<String, String>> =
    RUNG_SECTION_CAPS.map { (heading, _) ->
        // Climate is a level-3 subsection under Understand on Wikivoyage; the rest are level-2.
        // S106 — **captions go at these rungs**, and it took two batches to earn that.
        //
        // Batch 1 (captions kept, terminated): four served upper-rung clues were fed a caption and
        // **two confabulated** on it — see [renderFileLinks]. That is n=4, and a change made on one
        // finding has too many possible outcomes to be worth making (user), so the switch was built,
        // tested and left off.
        //
        // Batch 2 flipped it and measured the COST, which is the half n=4 could not answer.
        // **83 captions available across 8 fed articles, 0 reached a feed** — so the check is
        // exercised, not vacuously green — and no rung went quiet: 39 clues served against 36,
        // 4 dropped against 5, REGION 3 -> 5, COUNTRY 9 -> 10, grounding identical at 21/24.
        //
        // Recitation (56% -> 41%) and welds (3 fed/1 reaching -> 1/0) also improved, and those are
        // **not claimable** — batch 2 is a fresh random draw, so its anchors and articles differ.
        // The decision rests on the cost being measured at zero against a large denominator, not on
        // those two rows.
        val raw = if (heading == "Climate") {
            extractSubsection(wikitext, heading, dropCaptions = true)
        } else {
            extractSection(wikitext, heading, dropCaptions = true)
        }
        heading to cleanRungProse(raw)
    }.filter { it.second.isNotBlank() }

/**
 * S100 — the fed slice: each section cut to its cap, joined, name-stripped, cut to
 * [RUNG_CONTEXT_CAP]. Byte-exact in order and numbers with `read_clues.build_prose_context`.
 *
 * The strip is last, so the caps operate on the article's own text and the excision does not shift
 * what each section contributes — and the total cap is last of all, so a heavily-stripped article
 * still fills its budget rather than being charged for the words that were removed.
 *
 * ## S101 — the rotation, and the defect it exists for
 *
 * The S100 batch found two things that turned out to be one. **12 of 15 clues opened on food**,
 * because Eat is 35% of everything fed and is fed first. And **both USA games opened with the
 * identical sentence** — *"Buffalo wings are served with celery and blue cheese…"*, which is also the
 * sentence S76's own USA cell produced. One article, one fixed head, only the sampler's seed varying.
 *
 * ⇒ **Feeding a fixed head of a fixed article makes the primacy slot a CONSTANT** — constant in
 * *topic* across places, and constant in *wording* within a place. One defect, two faces, and each
 * face needs a different dial:
 *
 *  - **which section leads** breaks the topic monoculture;
 *  - **which WINDOW of each section is read** breaks the wording repetition.
 *
 * **S102 corrected the second dial, and the first batch is what corrected it.** S101 slid only the
 * LEADING section, by up to two sentences. The S102 batch then produced two Australia clues from
 * different leaders (`Talk+2`, `Climate+1`) saying the same things — *25 million · sixth largest ·
 * 3,000 hours of sunshine · smashed avo* — because the per-section caps total 1,080 against a 900
 * budget, so **every section is fed every game** and rotation was reordering a fixed set of facts.
 * Sliding every section by a whole cap is what changes WHICH facts arrive.
 *
 * [rotationSeed] picks the leader; each section's window comes from that seed mixed with the
 * section's own heading, so the sections slide independently rather than in lockstep.
 *
 * ## Understand is never allowed to lead, and that is not a leftover
 *
 * Eat-first is S76's measured primacy fix: leading with Understand let a vivid image caption buried
 * in it hijack the clue ([[project-1bit-vivid-detail-hijack]]). The S100 read then measured what
 * Understand's own tail actually contains — politics boilerplate, `{{climate chart}}` residue and
 * *"Name transcriptions"* tables. Rotating over **{Eat, Climate, Talk}** breaks the constant while
 * keeping the thing eat-first was protecting against; handing Understand the primacy slot would swap
 * a known-good leader for a known-bad one, which is not what the finding asked for.
 *
 * The rotation is over the sections **actually present**, not over [RUNG_SECTION_CAPS], because
 * [rungSections] drops the blank ones — a country with no Climate section rotates over two, and one
 * with neither Climate nor Talk does not rotate at all rather than rotating vacuously.
 *
 * **Each section keeps its own cap wherever it lands.** The caps are a budget per *kind* of material
 * (Eat 340, Talk 200), not a decoration on position, so moving Talk to the front must not grow it —
 * otherwise the rotation would be changing two variables at once and the read could not say which one
 * moved the clue.
 */
internal fun buildRungProse(
    sections: List<Pair<String, String>>,
    forbidden: List<String>,
    rotationSeed: Int = ROTATION_OFF,
): String = buildRungSlice(sections, forbidden, rotationSeed).first

/**
 * [buildRungProse] plus the two facts about *which* slice it chose — the leading section's heading
 * and the sentence offset — which ride onto [UpperRungMaterial] and from there onto the record.
 */
internal fun buildRungSlice(
    sections: List<Pair<String, String>>,
    forbidden: List<String>,
    rotationSeed: Int = ROTATION_OFF,
    sectionSeam: Boolean = false,
): Triple<String, String, Int> {
    val caps = RUNG_SECTION_CAPS.toMap()
    val (eligible, tail) = sections.partition { it.first != UNROTATED_SECTION }
    val shift = if (eligible.isEmpty()) 0 else floorMod(rotationSeed, eligible.size)
    val ordered = eligible.drop(shift) + eligible.take(shift) + tail

    // S102 — EVERY section gets its own window, from a seed mixed with its own heading. Sliding only
    // the leader (S101) left the other three at their heads, and since the caps total 1,080 against a
    // 900 budget all four sections are fed every game — so the FACTS were invariant and only their
    // order moved. Mixing per heading rather than decomposing one seed keeps the sections
    // uncorrelated: a mixed-radix split would slide them in lockstep whenever the radix divided.
    //
    // S124 — **and the JOIN is where they weld.** A bare `" "` presents Climate → Eat → History as
    // one paragraph, and the model does not read a boundary it was not given: `read_sections.py`
    // over the corpus finds **652 of 654 upper-rung slices spanning two or more sections (100%)**,
    // modally three. [sectionSeam] marks the seam with a line break and adds no words — a heading is
    // a token that can be recited onto a player surface and a bullet invites list mode, which is
    // what a runaway IS (S113). See [uk.co.zlurgg.game.ArmRails.sectionSeam].
    val separator = if (sectionSeam) "\n" else " "
    val joined = ordered.joinToString(separator) { (heading, body) ->
        val cap = caps[heading] ?: RUNG_CONTEXT_CAP
        sliceWindow(body, cap, windowFor(rotationSeed, heading, body, cap))
    }

    val redacted = dropHeadlessSentences(redactForbidden(joined, forbidden))
    // The TOTAL is a hard budget: no first-sentence overrun here, only inside a section.
    val prose = capAtSentence(redacted, RUNG_CONTEXT_CAP, firstSentenceOverrun = 1).trim()
    val lead = ordered.firstOrNull()
    val leadWindow = lead?.let {
        windowFor(rotationSeed, it.first, it.second, caps[it.first] ?: RUNG_CONTEXT_CAP)
    } ?: 0
    return Triple(prose, lead?.first ?: "", leadWindow)
}

/**
 * S102 — which window of [body] this game reads, in `[0, MAX_SECTION_WINDOWS)`.
 *
 * Bounded rather than "anywhere in the section", and the bound is the point. A Wikivoyage Eat section
 * runs to a few thousand characters and stops naming dishes well before the end — the tail is tipping,
 * opening hours and dietary advice. Three windows at a 340-character cap keeps the country rung inside
 * the first ~1,000 characters, which is the part that narrows.
 */
private fun windowFor(seed: Int, heading: String, body: String, cap: Int): Int {
    val available = ((body.length + cap - 1) / cap).coerceAtLeast(1)
    return floorMod(mix(seed, heading), minOf(available, MAX_SECTION_WINDOWS))
}

/** FNV-1a over [heading], seeded with [seed], so each section slides independently. */
private fun mix(seed: Int, heading: String): Int {
    var h = seed
    for (c in heading) {
        h = h xor c.code
        h *= 16777619
    }
    return h
}

/**
 * S102 — [capAtSentence] starting at window [window], snapped forward to a sentence boundary.
 *
 * **It refuses rather than thins**, the same rule the S101 sentence offset had and for the same
 * measured reason (S99: a thin surface makes the model write MORE, filling what it was not given with
 * invention). If fewer than half a cap's worth of text remains past the window, the section is read
 * from its head instead — different-but-starved is a worse feed than repeated-but-whole.
 */
internal fun sliceWindow(raw: String, cap: Int, window: Int): String {
    val text = raw.trim()
    if (window <= 0 || text.length <= cap) return capAtSentence(text, cap)
    val target = window * cap
    if (text.length - target < cap / 2) return capAtSentence(text, cap)
    var start = target
    // Forward to the next sentence start, so a window never opens mid-sentence — the same reason the
    // cap lands on a sentence END (S100: the model reads a fragment as a noun, not as noise).
    //
    // S157 — **the sentence ends are [rungSentences]', not a bare `[.!?]\s+`.** That regex never got
    // S107's abbreviation rule, so a window could open after `Northern U.S.` or `e.g.` on the rest of a
    // sentence (3 of 926 window starts over today's 143 served articles). Same boundary otherwise: a
    // terminator at or past the target, then whitespace, and the window opens after the whitespace.
    // Keyed on a span's END, not the next span's start: an unterminated tail (a bullet list) yields only
    // its last token as a span, so a start-keyed search found nothing there and opened mid-word.
    val boundary = rungSentences(text).firstOrNull { s ->
        val p = s.range.last
        p >= target && text[p] in ".!?" && p + 1 < text.length && text[p + 1].isWhitespace()
    }
    if (boundary != null) {
        start = boundary.range.last + 1
        while (start < text.length && text[start].isWhitespace()) start++
    }
    if (start >= text.length || text.length - start < cap / 2) return capAtSentence(text, cap)
    // S157 — F2: a window whose first sentence will not fit (even at the overrun [wholeSentencesWithin]
    // allows) reads the section's HEAD instead of feeding a word-cut fragment the join then welds to
    // the next section — the same refuse-rather-than-thin rule as the half-cap check above.
    return wholeSentencesWithin(text.substring(start), cap) ?: capAtSentence(text, cap)
}

/**
 * How far into a section a window may start. **Three**, measured against the defect rather than
 * chosen: S102 found the two Australia clues identical despite different leaders, because a 900-char
 * budget over 1,080 chars of caps feeds every section every game. One window is what S101 had.
 */
private const val MAX_SECTION_WINDOWS = 3

private const val UNROTATED_SECTION = "Understand"


/** The seed that means "no rotation": the S100 slice, byte-for-byte. Leader index 0, offset 0. */
const val ROTATION_OFF = 0

/**
 * S101 — a game's rotation seed, derived from the **town article's title**.
 *
 * Two properties, and the fix needs both:
 *
 *  - **it differs between two games in the same country**, because two games are two different towns
 *    — which is exactly the case S100 caught (Winter Park and Washington D.C. both drew *United
 *    States* and both opened on Buffalo wings);
 *  - **it is stable for one anchor**, so `replayCapturedBatch` reproduces a game rather than quietly
 *    re-rolling its feed. A random seed would fix the repetition and destroy replay, and replay is how
 *    every place-matched arm in this repo is read ([[feedback-verify-the-control-is-held]]).
 *
 * FNV-1a rather than [String.hashCode] because the seam is intended to serve both platforms (S75) and
 * `hashCode` is only specified on the JVM — a rotation that differs by platform would make an iOS
 * record unreadable against an Android one for no benefit.
 */
fun rotationSeedFor(townTitle: String): Int {
    var h = -2128831035 // 2166136261 as a signed Int — the FNV-1a 32-bit offset basis
    for (c in townTitle) {
        h = h xor c.code
        h *= 16777619
    }
    return h
}

private fun floorMod(value: Int, modulus: Int): Int =
    if (modulus <= 0) 0 else ((value % modulus) + modulus) % modulus

/**
 * S100 read — **cut at a sentence, then at a word, never mid-word.**
 *
 * `read_clues.py` cut its per-section slices with a bare `s[:cap]`, and the S100 batch is what that
 * costs once the output is read rather than the input: **4 of 15 clues carried a weld.** Morocco's
 * Eat section ended `"…you'll be limited to the ha"` and Talk began `"Road sign in Arabic, Berber and
 * French"`, so the model wrote *"the **ha Road sign** is used in Arabic, Berber, and French"*.
 * Malaysia got *"Langkawi and Pe"* out of *Penang*; Washington D.C. got *"Dupont C."*, recited
 * verbatim, truncation and all.
 *
 * **This is the same failure as S76's *"Wetsuits cuisine"*, arriving through the CAP rather than
 * through the name-strip** — and it is the more common of the two, because a cap fires on every
 * section of every article while the strip only fires where the name appears. The model does not
 * treat a fragment as noise: it treats it as a noun and builds a sentence around it
 * ([[project-1bit-vivid-detail-hijack]] — it latches onto what it was given, faithfully).
 *
 * The rule, in order:
 *  1. whole sentences while they fit;
 *  2. S157 — if not even the first sentence fits, that sentence whole when it is within
 *     [FIRST_SENTENCE_OVERRUN] × the cap (F2: the word cut below fed a fragment the join welded on);
 *  3. otherwise the last **word** boundary inside the cap — a long opening sentence must not silently
 *     delete the section, which is what a sentences-only rule would do. [sliceWindow] tries its head
 *     window before accepting this for a later window;
 *  4. the raw cut only if there is no word boundary at all, which no real prose reaches.
 *
 * Applied to the total budget as well as to each section, because the join is where two separately
 * capped sections meet and the total cut lands wherever it lands.
 */
internal fun capAtSentence(raw: String, cap: Int, firstSentenceOverrun: Int = FIRST_SENTENCE_OVERRUN): String {
    val text = raw.trim()
    wholeSentencesWithin(text, cap, firstSentenceOverrun)?.let { return it }
    val head = text.take(cap)
    val lastSpace = head.lastIndexOf(' ')
    return if (lastSpace > 0) head.take(lastSpace).trim() else head.trim()
}

/**
 * S157 — how far the FIRST sentence may overrun the cap and still be fed whole: twice it.
 *
 * **F2, measured before the change:** over today's articles for the 143 units the corpus served, 81 of
 * 1,476 section windows opened on a sentence longer than the section's cap, so [capAtSentence] fell to
 * its word boundary and fed a fragment (*"…in areas with large Spanish-speaking"*), and the `" "` join
 * welded it to the next section — **150 of 651 whole-rung feeds (23%)**, clumped on 34 units. The stop
 * cap already keeps a long first sentence whole, because a truncated fact is worse than a long one
 * (S71-L1); this bounds the same rule so a run-on cannot take the whole budget. The [RUNG_CONTEXT_CAP]
 * total is cut with an overrun of 1, so the joined slice never exceeds it.
 */
private const val FIRST_SENTENCE_OVERRUN = 2

/**
 * Whole sentences from the start while they fit [cap]; the first sentence alone if it is longer but
 * within [FIRST_SENTENCE_OVERRUN] × [cap]; otherwise null — only a word cut is left.
 */
private fun wholeSentencesWithin(raw: String, cap: Int, firstSentenceOverrun: Int = FIRST_SENTENCE_OVERRUN): String? {
    val text = raw.trim()
    if (text.length <= cap) return text
    // **Contiguous from the start, not "any match that fits".** The sentence pattern only matches a
    // span that ENDS in terminal punctuation, so on a section with none it matches nothing until the
    // trailing-token alternative — and an unanchored scan would then return that last word as the
    // whole slice. Requiring each match to begin where the previous one ended makes an unterminated
    // section fall through to the word-boundary rule instead, which is where it belongs.
    val sentences = rungSentences(text)
    var end = 0
    for (sentence in sentences) {
        if (sentence.range.first != end) break
        if (sentence.range.last + 1 > cap) break
        end = sentence.range.last + 1
    }
    if (end > 0) return text.take(end).trim()
    val first = sentences.firstOrNull()?.takeIf { it.range.first == 0 } ?: return null
    return if (first.range.last + 1 <= cap * firstSentenceOverrun) text.take(first.range.last + 1).trim() else null
}


/**
 * Sentence-ish spans. The trailing alternative catches a tail with no terminal punctuation.
 *
 * **S107 — a dotted abbreviation is not a sentence end.** The pattern used to be `[^.!?]*[.!?]+`, so
 * `the U.S.` terminated a span and [capAtSentence] cut the section there, feeding *"In addition to
 * independent restaurants, the U.S."* The model does not read a fragment as noise, it reads it as a
 * noun (S100), and what it built from that one was *"The city has over 150 restaurants that serve
 * food from at least 100 different countries"* — six invented figures in a single clue, at the
 * COUNTRY rung, in a game answered by Washington D.C.
 *
 * **The repo already knows this class from the other end.** `leakRegex` uses letter lookarounds
 * rather than `\b` precisely because *"a word-boundary rail is blind to every dotted abbreviation"*
 * — that was S102 fixing `D.C.` in the leak rail. The sentence splitter never got the same
 * treatment, and it is the same character doing the same damage one layer down.
 *
 * Measured before the change: **17 of 301 archived feeds (6%)** carried a span ending on an
 * abbreviation, 9 of 162 on the upper rungs. So the cut moves on ~6% of feeds and nowhere else — the
 * alternation only changes what happens when a dot follows a single letter or a known abbreviation.
 *
 * **Accepted false negative, named rather than tuned away:** a single-letter word genuinely ending a
 * sentence (*"…and vitamin C."*) will no longer terminate, and that span merges with the next. The
 * result is a longer sentence, which [capAtSentence] either fits or excludes whole — the failure
 * mode is feeding slightly less, not feeding a fragment, and that is the safe direction.
 */
// S111 — WAS A REGEX, AND IT CRASHED THE APP ON iOS.
//
//   (?:\b[A-Za-z]\.|\b(?:St|Mt|…)\.|[^.!?])*[.!?]+|\S+$
//
// Kotlin/Native's regex engine backtracks RECURSIVELY through a quantified group, one stack frame
// per character, so a 900-char rung slice overflowed the thread stack: `EXC_BAD_ACCESS — thread
// stack size exceeded due to excessive recursion`, in `GroupQuantifierSet`/`WordBoundarySet`. The
// JVM runs the identical pattern without complaint.
//
// **No unit test could have caught it.** The behaviour is correct on both platforms; only the INPUT
// LENGTH differs, and test fixtures are short. It took a real batch on a real article.
//
// The neighbouring `SENTENCE_RE` is safe and the difference says what the rule is: `[^.!?]*` is a
// quantified CHARACTER CLASS, which Native compiles to a loop. It is the quantified GROUP that
// recurses. Third instance of the regex-portability hazard on this repo, after the ICU class-init
// crash and `DOT_MATCHES_ALL` — and the first that is neither syntax nor semantics but STACK DEPTH.
//
// [rungSentences] is a hand-written scanner with the identical behaviour, differentially tested
// against this pattern on the JVM where the pattern still runs.
private val ABBREVIATIONS = setOf(
    "St", "Mt", "Ft", "Dr", "Ave", "Rd", "Blvd", "Jr", "Sr", "No", "approx", "etc", "vs",
)

/**
 * Split [text] into sentences, treating a dot that ends a single letter (`U.S.`) or one of
 * [ABBREVIATIONS] as part of the word rather than as a terminator (S107), and a decimal point
 * (`1.5`) likewise (S157).
 *
 * Reproduces the old pattern exactly, including its one quirk: a trailing run with no terminator
 * yields only the FINAL whitespace-delimited token, because `\S+$` had to match to end-of-input.
 */
internal fun rungSentences(text: String): List<RungSentence> {
    val out = mutableListOf<RungSentence>()
    var start = 0
    var i = 0
    while (i < text.length) {
        val c = text[i]
        // S157 — a decimal point is not a sentence end either: `about 1.5 km` fed `about 1.` (111 of
        // 2,777 capped stop descriptions). Digit-dot-digit only, so `in 1989. The` still terminates.
        if (c == '.' && i > 0 && text[i - 1] in '0'..'9' && i + 1 < text.length && text[i + 1] in '0'..'9') {
            i++
            continue
        }
        // S183 — a list number is not a sentence end: research notes came back as *"including: 1. Crown Fountain… 2. Taking
        // selfies…"*, the bare `2.` was a sentence, and the cap fed *"…October. 2."* and lost the rest. One or two digits
        // standing alone (after the start, a space or a colon) with a space and a letter after the dot; `in 1989. The` still ends.
        if (c == '.' && isListNumberDot(text, i)) {
            i++
            continue
        }
        if (c == '.' || c == '!' || c == '?') {
            var j = i
            while (j < text.length && (text[j] == '.' || text[j] == '!' || text[j] == '?')) j++
            out += RungSentence(text.substring(start, j), start until j)
            start = j
            i = j
            continue
        }
        // An abbreviation the dot belongs to — consumed whole, so its dot cannot terminate.
        val abbrev = abbreviationAt(text, i)
        i += if (abbrev > 0) abbrev else 1
    }
    if (start < text.length) {
        // THE BACKTRACK. Reaching the end with no terminator is not the end of the story: the
        // pattern's `*` is greedy, so it gives back its last group iteration until `[.!?]+` can
        // match. In practice that means an abbreviation's dot at the END of the run STOPS being an
        // abbreviation and becomes the terminator — `"…e.g. vs."` is one whole span, not a trailing
        // token. The differential test caught this; a forward-only scan gets it wrong.
        val tail = text.substring(start)
        val lastTerminator = tail.indexOfLast { it == '.' || it == '!' || it == '?' }
        if (lastTerminator >= 0) {
            out += RungSentence(tail.substring(0, lastTerminator + 1), start until start + lastTerminator + 1)
            start += lastTerminator + 1
        }
    }
    if (start < text.length) {
        // `\S+$`: only the trailing non-whitespace run, and only if it reaches the end. Whatever is
        // left here contains no terminator at all, because the backtrack above took the last one.
        val rest = text.substring(start)
        val lastSpace = rest.indexOfLast { it.isWhitespace() }
        val token = if (lastSpace >= 0) rest.substring(lastSpace + 1) else rest
        if (token.isNotEmpty()) out += RungSentence(token, text.length - token.length until text.length)
    }
    return out
}

/** S183 — whether the dot at [i] closes a list number: `1.`/`12.` alone, then whitespace and a letter or quote. */
private fun isListNumberDot(text: String, i: Int): Boolean {
    var d = i - 1
    while (d >= 0 && text[d] in '0'..'9') d--
    val digits = i - 1 - d
    if (digits !in 1..2) return false
    if (d >= 0 && !(text[d].isWhitespace() || text[d] == ':')) return false
    var a = i + 1
    if (a >= text.length || !text[a].isWhitespace()) return false
    while (a < text.length && text[a].isWhitespace()) a++
    return a < text.length && (text[a].isLetter() || text[a] in "'\"\u2018\u201C")
}

/**
 * One sentence-ish span: its text and where it sits, because [capAtSentence] requires each match to
 * begin exactly where the previous ended and cannot do that from the value alone.
 */
internal data class RungSentence(val value: String, val range: IntRange)

/**
 * Length of the abbreviation-plus-dot starting at [i], or 0 if there is not one. Requires a word
 * boundary before it, exactly as the `\b` in the pattern did.
 */
private fun abbreviationAt(text: String, i: Int): Int {
    if (i > 0 && (text[i - 1].isLetterOrDigit() || text[i - 1] == '_')) return 0
    if (!text[i].isLetter()) return 0
    var end = i
    while (end < text.length && text[end].isLetter()) end++
    if (end >= text.length || text[end] != '.') return 0
    val word = text.substring(i, end)
    // `\b[A-Za-z]\.` — any SINGLE letter — or one of the listed abbreviations.
    // S157 — `35 °C.` ends a sentence: a single letter after a degree sign is a unit, not an initial. S107's
    // rule merged every Climate sentence ending on a temperature into the next one. (Listed abbreviations
    // are unaffected, matching the oracle's `(?<!°)` on the single-letter alternative only.)
    val single = word.length == 1 && (word[0] in 'a'..'z' || word[0] in 'A'..'Z') && (i == 0 || text[i - 1] != '°')
    return if (single || word in ABBREVIATIONS) end - i + 1 else 0
}

/**
 * S107 — **drop a sentence the excision left headless**, rather than tidying it into one that reads
 * as finished.
 *
 * ## What the S102 punctuation fix actually did
 *
 * `ORPHAN_PUNCT` turns `"a restaurant in ."` into `"a restaurant in."`, which removed the visible
 * artefact and is why the STRIP RESIDUE row fell to near zero at S102. **The sentence is still
 * broken; it just stopped looking broken** — and a fed clause ending in a preposition reads to the
 * model as a finished sentence, so it recites or repairs it instead of skipping it. S107 found the
 * row had been printing a false clean for four sessions and the real feed-side rate is 30-45%.
 *
 * ## The three shapes, all measured on 261 archived feeds
 *
 *  - **a stranded preposition** (57 of 80) — `"and English are the official languages of, serves as
 *    the lingua franca of."` reached a player verbatim at S107;
 *  - **empty brackets** (13) — `"The official language of the country is ()."` reached a player at
 *    S107 batch 2, the first time in seven batches;
 *  - **`the` with no noun** (12) — `"Made up of four home countries, the comprises an area of
 *    243,610 km²."`
 *
 * None is repairable without inventing the removed noun, which is the one thing the redaction exists
 * to prevent. So the sentence goes.
 *
 * ## It REFUSES rather than thins, and the threshold is not a new one
 *
 * `sliceWindow` already declines to slide a window when fewer than half a cap's worth of text would
 * remain, for the S99 reason that a thin surface makes the model write MORE and reach past what it
 * was led with. **This reuses that rule and that threshold**: if dropping would take the slice below
 * half [RUNG_CONTEXT_CAP], the broken sentence is kept, because a feed of two sentences is a worse
 * failure than a feed with one bad one.
 *
 * Measured over 261 archived feeds, and re-measured after the lists were narrowed to the ones the
 * S107 reader validated: the rule fires on **66 feeds (25%)**, the guard refuses on **15 of those**,
 * and what actually goes is **56 sentences of 1,681 (3.3%)** across **51 feeds**. Character loss
 * where it fires is a **14% median and a 38% maximum**, and **no feed is emptied**.
 *
 * The first draft used a wider preposition list (`to`, `by`) and it took `"döner kebab"` out of this
 * file's own fixture — an existing test caught it. That list is now the reader's validated
 * `of/in/from`, and `the`+verb takes the verbs that are never also plural nouns. The loss is only partly refilled — the section caps total 1,080 against a 900 budget,
 * but the cap is binding on just 19 feeds in 122, so for most feeds this is a real reduction and is
 * counted as one.
 */
internal fun dropHeadlessSentences(prose: String): String {
    val text = prose.trim()
    if (text.isEmpty() || !RUNG_HEADLESS.containsMatchIn(text)) return text
    val sentences = rungSentences(text)
    if (sentences.isEmpty()) return text
    // S124 — **the rejoin must put back the separator it found, not always a space.** This runs on
    // 25% of feeds, and a flat `joinToString(" ")` would silently weld the sections back together on
    // exactly those — an arm firing with its mechanism inert, which is the failure S119 spent a
    // session tracing. A [RungSentence] span begins where the previous one ended, so its own leading
    // whitespace IS the separator that preceded it.
    //
    // **A DROPPED SENTENCE HANDS ITS SEAM ON**, which is the whole reason this walks every sentence
    // rather than filtering first. The boundary is between SECTIONS; it does not stop existing
    // because the sentence that happened to sit after it was headless — and the first draft, which
    // attached each separator to its own sentence, lost exactly those. A test caught it, which is
    // the only reason it is not in a batch.
    //
    // **Byte-identical when the seam is off**, and provably so rather than by inspection:
    // [cleanRungProse] collapses every section body's whitespace to single spaces before the join,
    // so a newline can reach this function only from [buildRungSlice]'s seam. Appending the
    // separator only once something is already there reproduces `joinToString`'s handling of an
    // element that trims to nothing.
    val out = buildString {
        var pendingSeam = false
        for (sentence in sentences) {
            val seamed = sentence.value.takeWhile { it.isWhitespace() }.contains('\n')
            if (RUNG_HEADLESS.containsMatchIn(sentence.value)) {
                pendingSeam = pendingSeam || seamed
                continue
            }
            if (isNotEmpty()) append(if (seamed || pendingSeam) "\n" else " ")
            pendingSeam = false
            append(sentence.value.trim())
        }
    }.trim()
    // The S99 refusal: better one broken sentence in a whole feed than a feed with nothing in it.
    if (out.length < RUNG_CONTEXT_CAP / 2) return text
    return out
}

/**
 * The three headless shapes. Each is what a removed noun leaves behind and none can occur in prose
 * that was not cut — a preposition is bound to its object, a bracket to its contents, and `the` to
 * its noun. **Only `of/in/from/to/by` and only ADJACENT to the punctuation**: with a space between
 * them the excision is [redactForbidden]'s `ORPHAN_PUNCT` case, and admitting more prepositions
 * matched ordinary idiom in the S107 false-positive test (*"few and far between,"*, *"are accustomed
 * to."*).
 */
private val RUNG_HEADLESS = Regex(
    // The closing `]` is ESCAPED on purpose: Android's ICU engine rejects a bare literal `]` where
    // the JVM accepts it, and the failure is a class-init crash on device that no JVM test can see
    // ([[project-android-icu-regex]]).
    """\(\s*\)|\[\s*\]""" +
        """|\b[Tt]he\s+(?:is|are|was|were|has|have|had|comprises|consists|contains|includes)\b""" +
        """|\b(?:of|in|from)[,.;]"""
)

/**
 * S100 — port of `fetch_context.clean_understand`: drop the STRUCTURAL parse residue an extracted
 * section carries, and nothing else.
 *
 * `[[File:…|thumb|300px|caption]]` collapses to `thumb|300px|caption` under [cleanWikitext] (File
 * links are treated as ordinary wikilinks — a latent gap, noted there), and `===History===`
 * subheadings survive as literal `=` runs. Both are structure, so both go; **the caption text stays**,
 * because S80 measured caption-stripping as a sub-continent-and-above rule and these two rungs sit
 * below it. Leak density — the unit named many times — is also left in, and is what
 * [redactKnownPlace] deals with afterwards.
 */
internal fun cleanRungProse(raw: String): String =
    RE_SUBHEADING.replace(raw) { "${it.groupValues[1]}. " }
        .let { RE_IMG_RESIDUE.replace(it, "") }
        .replace(RE_STRAY_PIPE, " ")
        .replace(RE_WHITESPACE, " ")
        .trim()

private val RE_SUBHEADING = Regex("""=+\s*([^=]+?)\s*=+""")
private val RE_IMG_RESIDUE = Regex(
    """\b(?:thumb|thumbnail|upright|frameless|border|right|left|center|centre|\d+px)\b\s*\|?""",
    RegexOption.IGNORE_CASE,
)
private val RE_STRAY_PIPE = Regex("""\s*\|\s*""")
private val RE_WHITESPACE = Regex("""\s+""")
