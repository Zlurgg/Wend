package uk.co.zlurgg.harness

import uk.co.zlurgg.platform.Log
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.roundToInt
import kotlin.random.Random
import uk.co.zlurgg.game.haversineKm

/**
 * Session 28 — the activity-menu rework (docs/plans/activity-menu-distiller-rework.md). The
 * menu the opener is built from is the real gate on opener quality + variety (S27), so this
 * round was rebuilt **inside the load-bearing constraints** (same single model; organic +
 * uncached per play; general framework, no place one-offs). The opener is three model rounds
 * on one engine; S80 removed the model from this stage entirely (see below).
 *
 * The flow per play (levers, in the plan's letters):
 *   0. Resolve to the most SPECIFIC destination article. The top search hit is sometimes a
 *      region/aggregate article, and those carry a category-aggregation bias (one-of-each-kind
 *      across many sub-places → one kind dominates, the Snowdonia "6 railways, no mountain"
 *      collapse). [resolveArticle] reads Wikivoyage's own article-type/status template
 *      ([articleSpecificity]) to down-rank aggregate hits in favour of a city/park/town article.
 *   A. Fetch STRUCTURED typed listings, not the prose extract — [parseListings] pulls the
 *      `{{see}}`/`{{do}}`/`{{eat}}`/`{{listing|type=…}}` templates (name + type + description).
 *      Explicit types enable structural balance; far less junk than mining names from prose.
 *   C. Type-balance + Eat/Drink count-cap on the typed list ([balanceListings]) — round-robin
 *      across kinds so no single kind dominates the menu. Per-play seeded shuffle gives input
 *      variance for rich articles.
 *   D. [maxMenuLines] is a CEILING, not a target. Rich place → fuller menu; thin place → its
 *      honest few.
 *
 * S80 — THE DISTILLER IS GONE, and with it the last model call in the data layer. It used to sit
 * between C and D: a Gemma-4-E2B pass that re-wrote the balanced listings into menu lines. Three
 * reasons it went. It **rewrites**, so its output has no identity and the typed fields we now keep
 * (`address`, `lat`/`lng`, `hours`) could never be joined back to a line (S79 §8b). It was the only
 * thing still requiring LiteRT once the narrator moved to Bonsai, which meant two multi-GB models in
 * one process. And it made the app's menu diverge from the host harness the v9 scaffold was tuned
 * against, which feeds `name — description` lines directly. Now so do we.
 *
 * AI-driven (see [[feedback-ai-driven-choices]]) still holds, and holds harder: our code *retrieves*
 * the article, *parses* its template structure, and *allocates* type-balance — all source-metadata-
 * driven. What was the distiller's judgement (which listings are worth writing about) is now the
 * NARRATOR's, made over the full menu rather than a pre-trimmed one (S79's feed-width A/B: the model
 * choosing beats a shuffle choosing, at no measured cost).
 *
 * Place-name policy (see [[feedback-answer-leak-definition]]): the menu KEEPS names — a name inside
 * a feature/dish ("the Snowdon Mountain Railway", "York Minster") is a clue, not a leak. The only
 * leak is Pip *stating his location*, which is the narrator's concern, not this stage's.
 */
class WikivoyagePrimaryFetcher(
    private val client: WikivoyageClient,
    private val cache: WikitextCache? = null,
    private val maxMenuLines: Int = DEFAULT_MAX_MENU_LINES,
    // S117 — the S116 menu filter, behind its arm. `false` is the shipping path: the filter was
    // reverted (`b567200`) and survives only so the revert can be measured against the places the
    // S116 baselines were taken on. See `ArmRails.menuFilter` and [withoutAnchorNamedItems].
    private val menuFilter: Boolean = false,
    // S122 — **whether the KNOWN ANSWER is stripped out of our own input.** `true` is every prior
    // number and the shipping path. `false` is the mask arm: the feed goes in clean and the terms
    // are covered on the player surface instead ([maskForbidden]), because an excision leaves a
    // sentence that is not English and the model copies the damage verbatim — 127 of 1,105 recorded
    // fed-slices carry a hole. See `ArmRails.maskAnswerTerms`.
    private val stripKnownNames: Boolean = true,
    // Session 46 — Wikidata for the country/language steering (P17 → P37). Its own endpoint/client;
    // default-constructed so tests + fixture paths don't need to wire it.
    private val wikidata: WikidataClient = WikidataClient(),
    // S81 — live weather. Nullable so a test can switch the network call off entirely rather than
    // having to stub an HTTP client; null simply means no weather block.
    private val liveFacts: OpenMeteoClient? = OpenMeteoClient(),
    // S88 — the near-pin fetch. Same nullable-for-tests shape as the two above.
    private val nearPin: NearPinFetcher? = NearPinFetcher(),
    // S188 — pin variety (`ArmRails.pinCentre`, main's lever): order each kind nearest-first from the anchor's search centre.
    // `false` is every prior number; on a row with no centre it changes nothing.
    private val orderFromCentre: Boolean = false,
) : MenuFetchSource {

    // jitterIdx is unused — there is no jitter in the place-unit model. The anchor's base
    // coordinate is reported as the cell coord (clue cells + the recorder still want one).
    override suspend fun invoke(anchor: Anchor, jitterIdx: Int): MenuFetch {
        // S187 — a coverage pin is off the wiki end to end (`agentic-open` decision 6): its menu is the arm's open data,
        // and a label search here would answer with another place's article. The game never asks; this refuses if it does.
        if (anchor.open != null) return MenuFetch.Failure("'${anchor.label}' is a coverage pin: no Wikivoyage menu", query = null, attempts = 1)
        val resolved = try {
            resolveArticle(anchor)
        } catch (t: Throwable) {
            Log.e(TAG, "Article resolution failed for '${anchor.label}'", t)
            null
        } ?: return MenuFetch.Failure("No Wikivoyage article for '${anchor.label}'", query = null, attempts = 1)

        val (title, wikitext) = resolved

        // S86 — the seed is DERIVED FROM THE ARTICLE, not drawn fresh. Was `Random.nextInt()`.
        //
        // Why it changed. The random seed's stated job was per-play variance: it drove "which
        // distinctive candidates the distiller SEES when the article is rich" plus the distiller's
        // own sampler, so variety lived "in the model pass over a (~static) article". **S80 deleted
        // the distiller** — "the menu IS the balanced listings. No model round." The seed's consumer
        // went with it, and what was left just re-rolled the menu itself on every fetch.
        //
        // What that cost, measured S86: a replay of the SAME anchor fed a DIFFERENT menu every time
        // — 0 of 9 anchors matched across the S86 v9/v11 arms, and 0 of 10 across S83/S84's arm A vs
        // arm C. Every "place-matched A/B" this arc has run was place-matched but not menu-matched,
        // while naming — the axis those A/Bs were read on — is the one thing known to track the
        // listings drawn rather than the prompt. Quirindi's two arms shared an anchor and almost no
        // stops: `Royal Theatre` / `Burning Mountain Nature Reserve` against `Quirindi RSL Golf Club`
        // / `Quirindi Swimming Centre`.
        //
        // Deriving from the resolved title makes a fetch reproducible, so a re-run isolates the one
        // variable it changed. Play variance is unaffected in practice: the game draws a random
        // anchor per game, and within a game the three opener attempts each carry their own sampler
        // seed. What is lost is only "the same town twice looks different", which is not a property
        // anything depends on — and arguably a town SHOULD have the same notable places.
        val seed = title.hashCode()
        val listings = parseListings(wikitext)
        val from = anchor.centre?.searchFrom?.takeIf { orderFromCentre }
        val candidates = balanceListings(listings, Random(seed), centre = from?.let { it.lat to it.lng })
        if (candidates.isEmpty()) {
            return MenuFetch.Failure("No usable listings in '$title'", query = "wikivoyage:$title", attempts = 1)
        }
        val understand = extractSection(wikitext, "Understand").take(MAX_UNDERSTAND_CHARS)

        // S80 — the menu IS the balanced listings. No model round. Ordering follows
        // `balanceListings`, so the round-robin across kinds survives; the ceiling is applied here
        // rather than asked for.
        // S81 — and they stay TYPED to the boundary. `renderListingLine` still produces the
        // "name — description" line the host harness feeds and S71-L1 says 1-bit narrates
        // faithfully, but it is now called by the prompt builder, so the typed fields are still in
        // hand when the message is assembled.
        // S117 — the filter is an ARM and is off by default, so the ordinary path is `candidates`
        // untouched. When it is on it runs BEFORE the ceiling, so a deep pool simply refills and the
        // drop costs nothing.
        val servable = if (menuFilter) withoutAnchorNamedItems(candidates, anchor.label) else candidates
        // Only reachable on the filtered arm — an anchor whose every listing is named after it has no
        // servable menu, which is the same condition as no listings at all and takes the same exit.
        // Returning an empty menu would hand the model a prompt with nothing in it and then blame the
        // model for the result.
        if (servable.isEmpty()) {
            return MenuFetch.Failure(
                "Every listing in '$title' is named after the anchor",
                query = "wikivoyage:$title",
                attempts = 1,
            )
        }
        val menu = servable.take(maxMenuLines)
        Log.i(
            TAG,
            "Resolved '${anchor.label}' → '$title' (${wikitext.length} chars, ${listings.size} listings → " +
                "${candidates.size} balanced candidates" +
                (if (menuFilter) " → ${servable.size} after the anchor-name drop" else "") +
                "); ${menu.size} menu lines " +
                "(typed: ${menu.count { it.address != null }} address, ${menu.count { it.lat != null }} coord, " +
                "${menu.count { it.hours != null }} hours, ${menu.count { it.alt != null }} alt):\n" +
                menu.joinToString("\n") { "  • ${renderListingLine(it)}" },
        )
        return MenuFetch.Success(
            attempt = 1,
            coord = JitteredCoord(anchor.lat, anchor.lng),
            query = "wikivoyage:$title",
            rawExcerpt = understand.take(2048),
            elementCount = menu.size,
            menu = menu,
        )
    }

    /**
     * Lever 0 — resolve the anchor to the most specific destination article. Label-search is
     * PRIMARY (the curated label corrects the natural-feature geo-drift the S16 coverage audit
     * found); geo-search is the fallback when the label resolves nothing. We then walk the top
     * few search hits and prefer the first one whose status template marks it a city/town/park/
     * district over a region/country aggregate. If none is specific (e.g. a national-park anchor
     * whose article genuinely IS a region), we accept the top hit — the richness floor, handled
     * downstream by type-balance + form rotation.
     */
    private suspend fun resolveArticle(anchor: Anchor): Pair<String, String>? {
        // Session 46 — a random pull already knows + validated its exact title. Fetch that title's
        // wikitext directly (cached from validation → a hit) and skip the fuzzy label-search, which
        // would waste a call and could resolve a DIFFERENT article than the one validated.
        anchor.resolvedTitle?.let { title ->
            val wikitext = fetchWikitext(title)?.takeIf { it.isNotBlank() } ?: return null
            return title to wikitext
        }
        val titles = client.searchArticleTitles(anchor.label, RESOLVE_SEARCH_LIMIT).ifEmpty {
            listOfNotNull(client.nearestArticleTitle(anchor.lat, anchor.lng))
        }
        var fallback: Pair<String, String>? = null
        for ((i, title) in titles.withIndex()) {
            if (i >= MAX_RESOLVE_CANDIDATES) break
            val wikitext = fetchWikitext(title)?.takeIf { it.isNotBlank() } ?: continue
            if (fallback == null) fallback = title to wikitext
            if (articleSpecificity(wikitext) == ArticleSpecificity.SPECIFIC) {
                if (i > 0) Log.i(TAG, "'${anchor.label}': down-ranked ${i} aggregate hit(s) → specific '$title'")
                return title to wikitext
            }
        }
        return fallback
    }

    private suspend fun fetchWikitext(title: String): String? =
        cache?.getOrFetch(title) { client.parseWikitext(title) } ?: client.parseWikitext(title)

    /**
     * Session 46 — the itinerary opener's context, in ONE article resolve (a cache hit on the game
     * path — the anchor already carries `resolvedTitle`): country/language steering (Wikidata), the
     * postcard image, and today's live weather. NO model call at all (S80 — the data layer makes
     * none). Every field degrades to null on failure — the itinerary just leans on fewer channels.
     */
    // S88 — [withNearPin] gates the near-pin fetch, which is why it is a parameter rather than a
    // constructor flag: it was the A/B's one variable, and it is not free (eight concurrent WDQS geo
    // queries are seconds, not milliseconds). Same discipline as [FeedArm].
    //
    // S89 — the read is in and the channel works, so the PLAYED GAME now passes true; what the flag
    // still buys is the batch's no-pin baseline, which is the arm every naming number is measured
    // against. Default stays false so a test or fixture path never makes a network call it did not
    // ask for.
    suspend fun fetchItineraryContext(anchor: Anchor, withNearPin: Boolean = false): ItineraryContext {
        // Both of these need only coordinates, which the anchor already carries — so they are fetched
        // even when the article resolve fails, and never cost a `prop=coordinates` call.
        val live = liveFacts?.fetch(anchor.lat, anchor.lng)
        val pins = if (withNearPin && nearPin != null) {
            try {
                nearPin.fetch(anchor.label, anchor.lat, anchor.lng)
            } catch (t: Throwable) {
                Log.w(TAG, "Near-pin fetch failed for '${anchor.label}'", t); emptyList()
            }
        } else {
            emptyList()
        }
        // S187 — a coverage pin never resolves an article (`agentic-open` decision 6): the country, language and demonyms
        // come off the settlement's own Wikidata item through the same resolver, else the country OSM placed the pin in.
        anchor.open?.let { open ->
            val place = open.wikidata?.let { q ->
                try {
                    placeContextOfItem(q)
                } catch (t: Throwable) {
                    Log.w(TAG, "PlaceContext fetch failed for coverage pin '${anchor.label}' ($q)", t); null
                }
            }?.takeIf { it.country != null } ?: PlaceContext(open.country, null)
            return ItineraryContext(place, null, live, if (stripKnownNames) pins.map { it.redactedFor(listOf(anchor.label)) } else pins)
        }
        val resolved = try {
            resolveArticle(anchor)
        } catch (t: Throwable) {
            Log.w(TAG, "Itinerary-context resolution failed for '${anchor.label}'", t)
            null
        }
        // S89 — the anchor label is all we know on the failure path, and it is the term the leak was
        // actually measured on (the town, not the country), so the strip still applies here.
        if (resolved == null) {
            return ItineraryContext(
                PlaceContext(null, null), null, live,
                if (stripKnownNames) pins.map { it.redactedFor(listOf(anchor.label)) } else pins,
            )
        }

        val (title, wikitext) = resolved
        val placeContext = try {
            fetchPlaceContext(title)
        } catch (t: Throwable) {
            Log.w(TAG, "PlaceContext fetch failed for '$title'", t); PlaceContext(null, null)
        }
        val image = try {
            client.leadImage(title)
        } catch (t: Throwable) {
            Log.w(TAG, "Lead-image fetch failed for '$title'", t); null
        }?.let { img ->
            // S63 — redact the answer (country / anchor label / article title) from the postcard credit so
            // the subtext can't give the place away.
            img.copy(attribution = deLeakAttribution(img.attribution, listOfNotNull(placeContext.country, anchor.label, title)))
        }
        // S89 — THE TOWN-NAME STRIP, applied here because this is the first point at which the terms
        // of the known answer are in hand: the anchor label and the resolved article title. The pins
        // were fetched before the resolve (they need only coordinates), so they arrive carrying
        // whatever Wikipedia's intro said — including, in 4 of the 5 leaks S88 measured, the town's
        // own name. Same discipline as [deLeakAttribution] on the line below: redact the KNOWN answer
        // out of OUR OWN input, never the model's output.
        //
        // `placeContext.country` was in this list for one batch and is NOT any more. It caused two
        // thirds of the excision damage, no measured leak needed it, and the model is told the
        // country outright three lines into the same message — see [redactKnownPlace]. It comes back
        // only if `leaksLocation` starts flagging the country in openers.
        val known = listOfNotNull(anchor.label, title)
        val redacted = if (stripKnownNames) pins.map { it.redactedFor(known) } else pins
        Log.i(
            TAG,
            "Itinerary context '${anchor.label}' → country=${placeContext.country ?: "—"}, " +
                "language=${placeContext.language ?: "—"}, image=${if (image != null) "✓" else "—"}, " +
                "weather=${live?.conditionNow ?: "—"} ${live?.tempC?.roundToInt()?.toString().orEmpty()}, " +
                "date=${live?.localDate ?: "—"}, " +
                "pins=${redacted.size}${redacted.firstOrNull()?.let { " (top ${it.label}, ${it.km} km)" }.orEmpty()}",
        )
        return ItineraryContext(placeContext, image, live, redacted, articleTitle = title)
    }

    /**
     * Article title → Wikidata item (`wikibase_item`) → P17 (country) → P37 (official language),
     * resolving English labels. Cached ("wikidata-vN::<title>" in the article cache) so replaying the
     * same place is one string read. Returns nulls at any missing link (no item / no P17 / no P37).
     *
     * Session 51 — the cache key carries a VERSION ([PLACE_CONTEXT_CACHE_VERSION]). The 7-day TTL let a
     * pre-fix buggy resolution linger: e.g. Winter Haven FL was cached "United States / Hawaiian" during
     * the pre-P518-filter era and kept serving a Hawaiian ("Aloha") LINGUIST clue for Florida long after
     * the resolution logic was fixed. Bumping the version invalidates every stale entry at once — do so
     * whenever [resolvePlaceContext]/[firstClaimEntityId] changes.
     */
    private suspend fun fetchPlaceContext(title: String): PlaceContext {
        // Cache only a POSITIVE result (country resolved). getOrFetch never caches a null/blank, so a
        // transient empty response re-resolves next game instead of disabling steering for the TTL; a
        // genuinely country-less place is rare in the pool and simply re-resolves. Resolves once either
        // way (the fetch lambda runs at most once).
        val fetch: suspend () -> String? = {
            resolvePlaceContext(title).takeIf { it.country != null }?.let(::serializePlaceContext)
        }
        val key = "wikidata-v$PLACE_CONTEXT_CACHE_VERSION::$title"
        val cached = if (cache != null) cache.getOrFetch(key, fetch) else fetch()
        return cached?.let(::deserializePlaceContext) ?: PlaceContext(null, null)
    }

    private suspend fun resolvePlaceContext(title: String): PlaceContext {
        val placeQ = client.pageWikidataId(title) ?: return PlaceContext(null, null)
        return placeContextOfItem(placeQ)
    }

    /** The place context off a Wikidata item: [resolvePlaceContext]'s body, split at S187 so a coverage pin's QID reads it. */
    private suspend fun placeContextOfItem(placeQ: String): PlaceContext {
        // S81 — the town's own native label (P1705) is a leak-rail input, and it is worth reading even
        // when the country lookup below fails, so it is fetched off the place item first.
        val nativeLabel = wikidata.textClaims(placeQ, "P1705").firstOrNull()
        // S124 — the admin parents, read off the PLACE item (not the country's), so they are
        // available even when the country lookup below fails.
        val adminParents = adminParentsOf(placeQ)
        val countryQ = wikidata.firstClaim(placeQ, "P17")
            ?: return PlaceContext(null, null, nativeLabel = nativeLabel, adminParents = adminParents)
        // S100 — ONE entity read for every property this country contributes. It was three identical
        // `wbgetentities` calls (P37, P1549, P2046) and is now one, which is what made reading two
        // more properties off it free rather than a 66% cost increase.
        val entity = wikidata.read(countryQ)
            ?: return PlaceContext(null, null, nativeLabel = nativeLabel, adminParents = adminParents)
        val country = entity.label
        // ── S100 — EVERY official language, not the first statement ────────────────────────────────
        //
        // The carried S99 finding: `labelAndFirstClaim` takes the FIRST P37 statement, which is not
        // the principal language — Brazil's is *Brazilian Sign Language*, Australia's *Australian
        // English*, and both already steer the opener. Taking the first is picking one arbitrarily;
        // taking them all and letting the **share count** order them is a measurement, and the count
        // is one we already make.
        val languageQs = entity.allItems("P37")
        val languageLabels = wikidata.labelsOf(languageQs)
        // The count is what [languageIsShared] rests on, so it is read for every candidate rather
        // than only for the one that wins — an unread count degrades to "not shared", which would
        // silently keep a language in the forbidden set for the whole cache TTL.
        val counted = languageQs.mapNotNull { q ->
            languageLabels[q]?.let { label -> Triple(q, label, wikidata.statesSharing("P37", q)) }
        }
        // **Most-shared wins.** For Brazil that is Portuguese over Brazilian Sign Language (1 state);
        // for Canada, English over French, both shared and both therefore free at the country rung.
        // Ties keep Wikidata's own preferred-rank order, which is what [allItems] returns.
        val principal = counted.maxByOrNull { it.third ?: 0 }
        // The languages that did NOT win and are unique to this country are still leaks — the rail
        // has to forbid every one of them, not only the one we happened to feed.
        val otherLanguages = counted
            .filter { it !== principal && (it.third ?: 0) < PlaceContext.MIN_SHARING_STATES }
            .map { it.second }
        val demonyms = entity.texts("P1549")
        // S94 — P2046 area: the ladder's one data input (does this country get a region rung, and how
        // wide is the search space below it).
        val areaKm2 = entity.areaKm2("P2046")
        // S100 — P297 ISO 3166-1 alpha-2, the one field that lets a caller check that this country is
        // the country the answer's geocode found. See [PlaceContext.countryCode].
        val countryCode = entity.texts("P297").firstOrNull()?.lowercase()
        return PlaceContext(
            country = country,
            language = principal?.second,
            demonyms = demonyms,
            nativeLabel = nativeLabel,
            countryAreaKm2 = areaKm2,
            languageStates = principal?.third,
            otherLanguages = otherLanguages,
            countryCode = countryCode,
            adminParents = adminParents.filterNot { it.equals(country, ignoreCase = true) },
        )
    }

    /**
     * S124 — walk P131 up from [placeQ], collecting each administrative parent's label.
     *
     * Bounded at [ADMIN_PARENT_MAX_HOPS] for the reason every walk in this file is: Wikidata's
     * administrative chains are not uniform in depth and a cycle is a hang, not an error. Stops at
     * the first missing link, and the caller drops the country, which the rail already forbids.
     */
    private suspend fun adminParentsOf(placeQ: String): List<String> {
        val out = mutableListOf<String>()
        val seen = mutableSetOf(placeQ)
        var current = placeQ
        repeat(ADMIN_PARENT_MAX_HOPS) {
            val parent = wikidata.firstClaim(current, "P131") ?: return out
            if (!seen.add(parent)) return out
            out += wikidata.read(parent)?.label ?: return out
            current = parent
        }
        return out
    }

    private companion object {
        const val TAG = "WikivoyageFetcher"
    }
}

// PlaceContext ↔ cache string. One line per field, "" for a missing one (never null-vs-empty
// ambiguity — a cached miss is PlaceContext(null, null), same as a live miss). S81 added lines 3 and
// 4; demonyms are tab-joined because a country has several and the line separator is already taken.
// Reading is index-based and length-tolerant, so a pre-S81 two-line entry still deserialises — but
// the cache version below is bumped anyway, because such an entry would carry no leak-rail terms.
internal fun serializePlaceContext(ctx: PlaceContext): String = listOf(
    ctx.country.orEmpty(),
    ctx.language.orEmpty(),
    ctx.demonyms.joinToString("\t"),
    ctx.nativeLabel.orEmpty(),
    // S94 — line 5, the country's P2046 area in km². Round-trips through the same length-tolerant
    // reader; a pre-S94 four-line entry deserialises to a null area, which is the safe degrade
    // (no region rung, global bands) — though the cache version below invalidates them anyway.
    ctx.countryAreaKm2?.toString().orEmpty(),
    // S99 — line 6, the count of states sharing the country's official language. A pre-S99 entry has
    // no line 6 and deserialises to null, which [PlaceContext.languageIsShared] reads as NOT shared —
    // the safe degrade (the language stays forbidden). The cache version is bumped anyway.
    ctx.languageStates?.toString().orEmpty(),
    // S100 — line 7, the country's OTHER official languages that are unique to it. Tab-joined for the
    // same reason the demonyms are: the line separator is already taken.
    ctx.otherLanguages.joinToString("\t"),
    // S100 — line 8, the country's ISO 3166-1 alpha-2 code (P297).
    ctx.countryCode.orEmpty(),
    // S124 — line 9, the admin parents from the P131 walk. Tab-joined, like the demonyms.
    ctx.adminParents.joinToString("\t"),
).joinToString("\n")

internal fun deserializePlaceContext(blob: String): PlaceContext {
    val parts = blob.split("\n")
    return PlaceContext(
        country = parts.getOrNull(0)?.ifBlank { null },
        language = parts.getOrNull(1)?.ifBlank { null },
        demonyms = parts.getOrNull(2)?.split("\t")?.filter { it.isNotBlank() } ?: emptyList(),
        nativeLabel = parts.getOrNull(3)?.ifBlank { null },
        countryAreaKm2 = parts.getOrNull(4)?.ifBlank { null }?.toDoubleOrNull(),
        languageStates = parts.getOrNull(5)?.ifBlank { null }?.toIntOrNull(),
        otherLanguages = parts.getOrNull(6)?.split("\t")?.filter { it.isNotBlank() } ?: emptyList(),
        countryCode = parts.getOrNull(7)?.ifBlank { null },
        adminParents = parts.getOrNull(8)?.split("\t")?.filter { it.isNotBlank() } ?: emptyList(),
    )
}

// ── Session 46 (itinerary spike) — country/language + postcard image + the itinerary channels ─────
//
// The content half of the product pivot (docs/plans/itinerary-opener-spike.md). We hand the model the
// one input it was missing — the country/language as STEERING — plus the four palette channels
// (see/do stops, eat, way-around, sign language) so it can be distinctive without naming the place.

/**
 * The country + written language of a place, from Wikidata (P17 country → P37 official language),
 * resolved from the article's `wikibase_item`. Both nullable — the itinerary degrades gracefully when
 * a place has no Wikidata item / no P17 / no P37. Never printed to the player (leak rule); it steers
 * what Pip foregrounds and data-fires the LINGUIST clue lens.
 */
@Serializable
data class PlaceContext(
    val country: String?,
    val language: String?,
    // S81 — two LEAK-RAIL inputs, both data-supplied rather than hardcoded.
    //
    // [demonyms] is the country's Wikidata P1549 ("American"/"Americans", "Thai", "Finnish"/"Finn",
    // "Madrilenian"). The host harness carried a hand-written table for exactly two countries, which
    // cannot survive a random draw; S80 proved P1549 produces the same terms and many more with
    // nothing hardcoded ([[feedback-ai-driven-choices]]). Pip writing "the American couple" gives the
    // country away as surely as writing its name.
    //
    // [nativeLabel] is the TOWN's P1705 native label. The Latin-token leak check literally cannot see
    // a native-script bare-name, so the town's own name in its own script is an unguarded hole; this
    // closes it. Note the asymmetry with `alt=` on a listing, which is a wanted CLUE channel — the
    // town's native name is the answer and can never be printed.
    val demonyms: List<String> = emptyList(),
    val nativeLabel: String? = null,
    /**
     * S124 — **the administrative units the answer sits inside**, from a bounded P131 walk on the
     * town's own Wikidata item. Outermost last; the country itself is excluded.
     *
     * ## Why it exists: the opener's rail was missing a whole rung
     *
     * The CLUE's rail walks the chain and forbids every rung name at or below it
     * ([uk.co.zlurgg.game.forbiddenAtOrBelow]), so a clue has never been able to name the region.
     * The OPENER's ([forbiddenPhrases]) is built from the anchor's own names plus the COUNTRY, and
     * nothing else — so the region has been unguarded since the rung existed. Measured over the
     * corpus: **8 of 142 games with a region rung (6%)** name it outright in the opener with the
     * scan reading clean: Perth naming *Western Australia*, Halifax *Nova Scotia*, Chicago
     * *Illinois*. (Written without a slash before the italics on purpose — `/` immediately followed
     * by `*` opens a NESTED block comment in Kotlin and silently swallows the rest of the file.)
     * The played case that found it served *"the Bookstore in Moab, Utah"* and logged `leaked: []`.
     *
     * By the severity order the repo already uses — **town > region > country > demonym** (S121) —
     * the region is the second-worst thing an opener can say, and it was the only one of the four
     * with no rail at all.
     *
     * ## Why a WALK, and why every hop is forbidden
     *
     * P131 is *located in the administrative territorial entity*, and one hop is often not the rung:
     * Arches National Park's parent is **Grand County**, and *Utah* is the hop above it. Forbidding
     * both is correct rather than merely convenient — a county resolves the region as surely as the
     * state does, and this is the same "everything at or below" shape the clue rail already has.
     *
     * ## Why this cannot cause mush
     *
     * [forbiddenPhrases] feeds the opener's **output scan** and the mask's hidden set, and nothing
     * else — the opener's input strip is [anchorOwnNames] only. So a term added here makes the leak
     * RETRY fire; it never excises anything from the feed, and cannot leave the ` .` residue that
     * [uk.co.zlurgg.game.ArmRails.maskAnswerTerms] exists to repair
     * ([[feedback-answer-leak-definition]] — the enemy is mush).
     */
    val adminParents: List<String> = emptyList(),
    /**
     * S94 — the COUNTRY's Wikidata P2046 area in km², or null when it could not be read.
     *
     * The ladder's one data input, and unlike the fields above it never touches a prompt. It decides
     * (a) whether the chain gets a REGION rung between country and town — the data-driven replacement
     * for the nine hardcoded `GIANT_COUNTRIES` codes (decision #8, §12b) — and (b) how wide "warm"
     * reaches once the player is inside the country ([rungSpanKm]).
     *
     * Null degrades to the majority behaviour: no region rung, global distance bands.
     */
    val countryAreaKm2: Double? = null,
    /**
     * S99 — how many sovereign states have [language] as an official language, or null if unread.
     *
     * A leak-rail input like [demonyms] and [nativeLabel], but the first one that is a *measurement*
     * rather than a term: it decides whether the country-rung clue may say the language out loud.
     * See [WikidataClient.statesWithOfficialLanguage] for the count behind it and [languageIsShared]
     * for the rule.
     */
    val languageStates: Int? = null,
    /**
     * S100 — the country's **other** official languages, kept only where each is unique to this
     * country (fewer than [MIN_SHARING_STATES] existing states).
     *
     * A leak-rail input, and it exists because [language] stopped being "the first P37 statement" and
     * became "the most-shared one". Once you choose among several values you have to say what happens
     * to the ones you did not choose, and the answer is not "nothing": a language spoken in exactly
     * one country resolves that country whether or not it is the one we fed. Shared ones are omitted
     * for the same reason [language] itself can be freed — they narrow rather than resolve.
     */
    val otherLanguages: List<String> = emptyList(),
    /**
     * S100 — the country's Wikidata **P297** ISO 3166-1 alpha-2 code, lowercased, or null.
     *
     * The one field that lets a caller check that Wikidata's country and Nominatim's country are the
     * same country, and it exists because of a measured case: **Virgin Gorda** took its rung *name*
     * from P17 (`United Kingdom`), its *match key* from Nominatim (`vg`), and Britain's 242,495 km²
     * scaled the bands and the bullseye for a 21 km² island. The game played 0 guesses. P17 on a
     * dependent territory names the sovereign state, which is correct data and the wrong answer for a
     * ladder whose rungs are scored against Nominatim — so the two sources are compared rather than
     * assumed to agree ([[feedback-verify-the-control-is-held]]).
     */
    val countryCode: String? = null,
) {
    /**
     * S99 — **may a clue name the language once the country rung is established?**
     *
     * Only when the language is official in at least [MIN_SHARING_STATES] *currently existing* states.
     * Measured over the 79 recorded games with a country rung: **true in 47 (59%), false in 32 (41%)**.
     * The false cases are the ones that matter — *Hungarian* resolves Hungary, *Amharic* resolves
     * Ethiopia — and they are why the kickoff's proposed blanket "the language comes out of the
     * forbidden set" was not adopted.
     *
     * **The threshold is 3, not 2, and the two-state cases are why.** The corpus has exactly two of
     * them and both are damning: *Korean* is `{North Korea, South Korea}` and *Japanese* is
     * `{Japan, Palau}` — Palau lists it as official for a single village. Naming either resolves the
     * country for any real player, because **a language official in exactly two states nearly always
     * has one dominant state**; the second is a neighbour, a dependency or a partition. Three is the
     * smallest count at which the term genuinely fails to point at one country. The cost of the
     * tightening is **5 of 79 games** (66% → 59%), which is what made it cheap enough to take rather
     * than argue. Set on that reasoning, and re-argued the same way as `MAX_FRAME_EDGE_KM`: by
     * re-running the count, not by adjusting it to a case.
     *
     * **Null counts as NOT shared.** A count we failed to read is not evidence that a term is safe to
     * print, and every rail in this codebase degrades toward still-forbidding.
     */
    val languageIsShared: Boolean get() = (languageStates ?: 0) >= MIN_SHARING_STATES

    companion object {
        /** See [languageIsShared] — how many existing states must share a language before it is free. */
        const val MIN_SHARING_STATES = 3
    }
}

/**
 * The article's lead image (curated — skips the map/GPX/banner junk `prop=images` returns) + a
 * one-line Wikimedia Commons attribution. Clue-shaped for obscure places (a town square, fishing
 * boats), a giveaway only for famous ones — leaks are fame-relative ([[feedback-answer-leak-definition]]).
 */
@Serializable
data class PostcardImage(val url: String, val attribution: String)

/**
 * Everything the itinerary opener needs beyond the menu: [placeContext] (country/language steering),
 * [image] (the postcard), and [live] (today's real weather + the real local date). No MODEL call —
 * all HTTP + structural parse over the (cached) wikitext.
 *
 * S81 Phase 1 cut this from five channels to three:
 *  - **`getAround` deleted.** Zero live consumers, and it was actively harmful: the S80 Madrid opener
 *    wandered into the metro and "Zone A", which is the Get-around block narrated back at us.
 *  - **`climate` deleted**, replaced by [live]. Climate prose is an average; it produced August snow
 *    at Igls. Feeding both would hand 1-bit a contradiction to arbitrate.
 *  - **`eateries` merged into the menu.** One parse, one balance, split by type at render — the
 *    separate channel was a second helping of the same listings, capped separately.
 */
@Serializable
data class ItineraryContext(
    val placeContext: PlaceContext,
    val image: PostcardImage?,
    val live: LiveFacts?,
    /**
     * S88 — the near-pins, best-first ([NearPinFetcher]). Empty when the arm is off, and also when
     * the anchor genuinely has no eligible landmark within 15 km — one anchor in eight, measured.
     *
     * **Feed-ready**: descriptions have been through [NearPin.redactedFor] against this game's known
     * answer. Anything reading this list is reading what the model was given.
     *
     * The whole list, not just the winner: S88 measured the model using **several at once** (4 of 5
     * at Semarang).
     *
     * **S98 — the opener no longer feeds them all.** The ranking's remaining job named here has been
     * done: the head (`CLUE_RESERVED_PINS`) is split off for the clues and the tail goes to the
     * opener. The split happens in [uk.co.zlurgg.game.GameSession], after `withoutMenuDuplicates`,
     * not here — this stays the whole ranked list, which is what the record needs to show what was
     * available before anything was held back.
     */
    val nearPins: List<NearPin> = emptyList(),
    /**
     * S100 — **the Wikivoyage article this anchor resolved to**, which the fetch has always known and
     * always thrown away.
     *
     * It is the seed of the region rung's `{{IsPartOf}}` walk ([UpperRungFetcher]): a parent title
     * read off the town's own article exists on Wikivoyage by construction, which is the one way of
     * getting a region title that cannot land on a disambiguation page. Null when the resolve failed,
     * in which case the walk is simply unavailable and the title falls back to the naming
     * conventions.
     */
    val articleTitle: String? = null,
)

// S81 — the Get-around / Climate / clue-reserve caps went with the channels they bounded: Get-around
// and Climate are deleted from the message, and the clue-enrichment reserve went with the E2B lens
// rotation in S80. Phase 3's ladder fetches per rung, not from a pre-built reserve.

// Total candidates [balanceListings] round-robins to — the ONE menu ceiling since S82, and what
// arm B of the S79 feed-width A/B fed. Declared here rather than beside `balanceListings` only
// because Kotlin resolves top-level constants in declaration order.
internal const val MAX_LISTING_CANDIDATES = 18

// Menu-line CEILING (lever D) — a ceiling, never a target: a rich place offers a fuller day, a thin
// place returns its honest few.
//
// S82 — this was 13, and 13 was the DISTILLER's output ceiling: the number of lines that model pass
// was asked to surface. The distiller went in S80 and the number stayed, so it kept working as a
// second cap on top of [balanceListings]'s own [MAX_LISTING_CANDIDATES] — silently dropping up to
// five balanced candidates. That is the same shape as the `ITINERARY_STOP_CAP` gap S81 closed one
// stage later: arm B of the S79 feed-width A/B was adopted, and arm B fed **18** listing lines (the
// full balanced set), not 13.
//
// So the cap MOVES rather than disappearing — exactly as the Eat/Drink cap did in S81. One ceiling
// now, [MAX_LISTING_CANDIDATES], applied where the balancing happens.
const val DEFAULT_MAX_MENU_LINES = MAX_LISTING_CANDIDATES

// Lever 0 resolution bounds: how many search hits to fetch, and how many to inspect for a
// specific-type article before accepting the top hit (the richness floor). Most curated city
// anchors resolve on the first hit → one wikitext fetch; a region anchor costs up to this many.
private const val RESOLVE_SEARCH_LIMIT = 6
private const val MAX_RESOLVE_CANDIDATES = 4

// ── Article-type detection (lever 0) ──────────────────────────────────────────

internal enum class ArticleSpecificity { SPECIFIC, AGGREGATE, UNKNOWN }

// Wikivoyage status templates encode the article type: e.g. `{{outlinecity}}`, `{{guidecity}}`,
// `{{usablepark}}`, `{{guideregion}}`, `{{outlinecountry}}`. We read the type keyword as the
// structural signal — a city/town/village/district/park is a specific destination (one place's
// day); a region/country/continent is an aggregate (category-aggregation bias). The `}}` anchor
// keeps prose mentions of "region"/"city" from matching. Heuristic with an accept-fallback —
// a misfire only means we keep the top hit.
// NB: literal `}` and `]` are escaped — Android's ICU regex engine rejects them unescaped
// outside a quantifier/char-class (the host JVM is lenient, so unit tests don't catch it).
private val SPECIFIC_TYPE_RE = Regex("""\{\{[a-z ]{0,14}(city|town|village|district|park)\}\}""")
private val AGGREGATE_TYPE_RE = Regex("""\{\{[a-z ]{0,14}(region|country|continent)\}\}""")

internal fun articleSpecificity(wikitext: String): ArticleSpecificity {
    val t = wikitext.lowercase()
    val specific = SPECIFIC_TYPE_RE.containsMatchIn(t)
    val aggregate = AGGREGATE_TYPE_RE.containsMatchIn(t)
    return when {
        specific -> ArticleSpecificity.SPECIFIC   // a specific-type marker wins even if "region" appears too
        aggregate -> ArticleSpecificity.AGGREGATE
        else -> ArticleSpecificity.UNKNOWN
    }
}

// ── Structured listing parse (lever A) ────────────────────────────────────────

/**
 * The listing kinds we keep, in round-robin presentation order (lever C). Eat & Drink are CAPPED
 * (the model over-pulls food/drink on its own — S14a "end-on-a-drink"; [[feedback-postcard-action-first]]).
 * Sleep / Go / logistics listings map to null in [listingTypeFor] and are dropped. The
 * `heading` labels the kind in the distiller input so the model reads a kind-grouped candidate list.
 */
// S81 — public (was internal) because `Listing` now travels through `MenuFetch` and the recorder,
// both of which are public API in this module.
@Serializable
enum class WikiSection(val heading: String) {
    SEE("To see"),
    DO("To do"),
    BUY("To buy"),
    EAT("Food"),
    DRINK("Drink"),
}

internal val LISTING_ORDER: List<WikiSection> = listOf(
    WikiSection.SEE, WikiSection.DO, WikiSection.BUY, WikiSection.EAT, WikiSection.DRINK,
)

/**
 * One parsed Wikivoyage listing: a named, typed thing with a short description, plus the typed
 * fields the template carries.
 *
 * S81 Phase 1 — the fields below were parsed into a map and then THROWN AWAY. The S79 field census
 * over 1,168 listings measured what we were binning: `address` 78% · `lat`/`long` 67% ·
 * `directions` 43% · `hours` 41% · `price` 35% · `alt` 17% · `wikidata` 9%. That matters because
 * S77 measured the model *fabricating replacements* for exactly this material — invented signage and
 * invented addresses — while we held the real ones and dropped them.
 *
 * Two properties this buys, both of which the flattened shape could not:
 *  - **Typed fields cannot weld.** A parsed `address` is present or absent; it cannot be stapled
 *    onto a neighbouring listing the way S77's Bangkok adjacency weld fused three listings out of
 *    one prose sentence.
 *  - **Identity survives.** The distiller *rewrote* listings, so `address`/`hours` could never be
 *    joined back to a menu line (S79 §8b). Nothing rewrites now, so a record stays joinable.
 *
 * [alt] is the native-script channel (S79: 132/770 listings, 45% non-Latin, concentrated exactly
 * where romanisation loses the most). It is carried, not yet fed — whether Bonsai renders non-Latin
 * script faithfully at 1-bit is unmeasured and gates that channel.
 *
 * WHICH of these reach the prompt is deliberately NOT decided here. The menu still renders
 * `name — description`, the shape v9 was tuned against; feeding more is a content change and wants a
 * measurement, not a guess (richness is structure, not volume — [[feedback-ai-driven-choices]]).
 */
@Serializable
data class Listing(
    val name: String,
    val type: WikiSection,
    val description: String,
    val alt: String? = null,
    val address: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val directions: String? = null,
    val hours: String? = null,
    val price: String? = null,
    val wikidata: String? = null,
)

// The typed-shorthand templates ({{see}}/{{do}}/…) fix the type by their name; the generic
// {{listing}}/{{marker}} carry it in a `type=` param.
private fun fixedTypeForTemplate(name: String): WikiSection? = when (name) {
    "see" -> WikiSection.SEE
    "do" -> WikiSection.DO
    "buy" -> WikiSection.BUY
    "eat" -> WikiSection.EAT
    "drink" -> WikiSection.DRINK
    else -> null
}

private val GENERIC_TEMPLATES = setOf("listing", "marker")

internal fun listingTypeFor(type: String?): WikiSection? = when (type?.trim()?.lowercase()) {
    "see" -> WikiSection.SEE
    "do" -> WikiSection.DO
    "buy" -> WikiSection.BUY
    "eat" -> WikiSection.EAT
    "drink" -> WikiSection.DRINK
    else -> null   // sleep, go, vicinity, typeless markers → dropped
}

/**
 * Pull the listing templates out of raw Wikivoyage wikitext. Scans for top-level `{{…}}`
 * invocations (listings are never nested in each other), depth-matching braces so a nested
 * `{{lang|…}}` inside a name doesn't end the template early. Only see/do/buy/eat/drink listings
 * with a non-blank name survive; everything else is dropped. Pure structural parse — no content
 * judgment, no place handling ([[feedback-ai-driven-choices]]).
 */
internal fun parseListings(wikitext: String): List<Listing> {
    val out = mutableListOf<Listing>()
    var i = 0
    val n = wikitext.length
    while (i < n - 1) {
        if (wikitext[i] == '{' && wikitext[i + 1] == '{') {
            val end = matchTemplateEnd(wikitext, i)
            if (end < 0) break
            parseOneTemplate(wikitext.substring(i + 2, end - 1))?.let { out += it }
            i = end + 1
        } else {
            i++
        }
    }
    return out
}

// Index of the second `}` of the `}}` that closes the `{{` at [start], depth-matched. -1 if none.
private fun matchTemplateEnd(s: String, start: Int): Int {
    var depth = 0
    var i = start
    while (i < s.length - 1) {
        if (s[i] == '{' && s[i + 1] == '{') {
            depth++; i += 2
        } else if (s[i] == '}' && s[i + 1] == '}') {
            depth--; i += 2
            if (depth == 0) return i - 1
        } else {
            i++
        }
    }
    return -1
}

private fun parseOneTemplate(inner: String): Listing? {
    val parts = splitTopLevelPipe(inner)
    if (parts.isEmpty()) return null
    val templateName = parts[0].trim().lowercase()
    val isGeneric = templateName in GENERIC_TEMPLATES
    val fixed = fixedTypeForTemplate(templateName)
    if (!isGeneric && fixed == null) return null

    val params = HashMap<String, String>()
    for (p in parts.drop(1)) {
        val eq = p.indexOf('=')
        if (eq <= 0) continue
        val key = p.substring(0, eq).trim().lowercase()
        if (key.isNotEmpty()) params[key] = p.substring(eq + 1).trim()
    }

    val type = fixed ?: listingTypeFor(params["type"]) ?: return null
    val name = cleanWikitext(params["name"] ?: params["alt"] ?: "").ifBlank { return null }
    val description = cleanWikitext(params["content"] ?: params["description"] ?: "")

    // S81 Phase 1 — the typed fields were already parsed into `params` and dropped on the floor.
    // Keep them. `alt` is only taken when it is a genuine ALTERNATE name: when `name` is absent we
    // already promoted `alt` above, and carrying it in both slots would make a native-script listing
    // look like it has a translation of itself.
    fun field(key: String): String? = params[key]?.let(::cleanWikitext)?.ifBlank { null }
    return Listing(
        name = name,
        type = type,
        description = description,
        alt = if (params["name"].isNullOrBlank()) null else field("alt"),
        address = field("address"),
        // Wikivoyage's param is `long`, not `lng`. Blank/garbled coordinates parse to null rather
        // than 0.0, which would silently place the listing in the Gulf of Guinea.
        lat = field("lat")?.toDoubleOrNull(),
        lng = field("long")?.toDoubleOrNull(),
        directions = field("directions"),
        hours = field("hours"),
        price = field("price"),
        wikidata = field("wikidata"),
    )
}

// Split a template's inner text on top-level `|` only — not pipes inside nested `{{…}}` or
// `[[…]]` (wikilinks like `[[A|B]]` use a pipe that is NOT a param separator).
private fun splitTopLevelPipe(inner: String): List<String> {
    val parts = mutableListOf<String>()
    val cur = StringBuilder()
    var brace = 0
    var bracket = 0
    var i = 0
    while (i < inner.length) {
        val c = inner[i]
        val c2 = if (i + 1 < inner.length) inner[i + 1] else ' '
        when {
            c == '{' && c2 == '{' -> { brace++; cur.append("{{"); i += 2 }
            c == '}' && c2 == '}' -> { if (brace > 0) brace--; cur.append("}}"); i += 2 }
            c == '[' && c2 == '[' -> { bracket++; cur.append("[["); i += 2 }
            c == ']' && c2 == ']' -> { if (bracket > 0) bracket--; cur.append("]]"); i += 2 }
            c == '|' && brace == 0 && bracket == 0 -> { parts.add(cur.toString()); cur.setLength(0); i++ }
            else -> { cur.append(c); i++ }
        }
    }
    parts.add(cur.toString())
    return parts
}

// S111 — `RegexOption.DOT_MATCHES_ALL` is JVM-only (it is `Pattern.DOTALL`); common `RegexOption`
// carries only IGNORE_CASE and MULTILINE. `(?s)` is the same flag written inline, and inline flags
// are the one regex spelling JVM, Kotlin/Native and Android's ICU all agree on — which matters here,
// because a regex dialect difference on this repo is a KNOWN silent failure ([[project-android-icu-regex]]).
private val RE_REF = Regex("""(?s)<ref[^>]*>.*?</ref>""")
private val RE_REF_SELF = Regex("""<ref[^>]*/>""")
private val RE_COMMENT = Regex("""(?s)<!--.*?-->""")
private val RE_HTML = Regex("""<[^>]+>""")
private val RE_WIKILINK_PIPED = Regex("""\[\[[^\]|]*\|([^\]]*)\]\]""")
private val RE_WIKILINK = Regex("""\[\[([^\]]*)\]\]""")
private val RE_EXTLINK_LABEL = Regex("""\[https?://\S+\s+([^\]]*)\]""")
private val RE_EXTLINK_BARE = Regex("""\[https?://\S+\]""")
private val RE_TEMPLATE_FLAT = Regex("""\{\{[^{}]*\}\}""")
private val RE_WS = Regex("""\s+""")

/**
 * Reduce a wikitext fragment to clean display text: drop refs / comments / HTML, render
 * `[[link|display]]`→display and `[[link]]`→link, render `[ext label]`→label, strip remaining
 * flat templates and bold/italic markup, collapse whitespace.
 */
internal fun cleanWikitext(raw: String, dropCaptions: Boolean = false): String {
    var t = raw
    t = RE_REF.replace(t, "")
    t = RE_REF_SELF.replace(t, "")
    t = RE_COMMENT.replace(t, "")
    // S106 — **before** the generic wikilink rules, because they destroy the evidence.
    t = renderFileLinks(t, dropCaptions)
    t = RE_WIKILINK_PIPED.replace(t, "$1")
    t = RE_WIKILINK.replace(t, "$1")
    t = RE_EXTLINK_LABEL.replace(t, "$1")
    t = RE_EXTLINK_BARE.replace(t, "")
    // S106 — **before** the blanket strip, because a template that renders a VALUE must not be
    // deleted like one that renders nothing ([renderValueTemplates]).
    t = renderValueTemplates(t)
    // Strip flat templates repeatedly to unwind one level of nesting (e.g. {{climate|…}}).
    repeat(3) { t = RE_TEMPLATE_FLAT.replace(t, "") }
    t = RE_HTML.replace(t, "")
    // S123 — **after** the tag strip, so a decoded `&lt;` cannot be mistaken for markup and deleted,
    // and **before** the whitespace collapse, so a decoded `&nbsp;` folds into an ordinary space.
    t = decodeHtmlEntities(t)
    t = t.replace("'''", "").replace("''", "")
    return RE_WS.replace(t, " ").trim()
}

/**
 * S123 — **HTML entities, decoded, because one reached a player.**
 *
 * The Fox Glacier playtest served this clue verbatim: *"I drove down Cook Flat Rd for 10&nbsp;km
 * west of the township…"*. The source is Wikivoyage's own wikitext, so the raw entity was in the
 * fed slice too — the model was reading it as text and copying it, the same way it copies an
 * excision's hole ([uk.co.zlurgg.game.ArmRails.maskAnswerTerms]). Decoding here fixes both ends at
 * once: the feed is clean, so there is nothing left for the output to reproduce.
 *
 * The named set is short and CLOSED on purpose. An unknown `&word;` is left alone rather than
 * guessed at or stripped — a wrong expansion is a silent content change, and `&` is a legitimate
 * character in prose. Numeric and hex references are general, so those are handled in full.
 */
internal fun decodeHtmlEntities(text: String): String {
    if ('&' !in text) return text
    var t = text
    for ((name, ch) in NAMED_ENTITIES) t = t.replace("&$name;", ch)
    t = RE_ENTITY_HEX.replace(t) { m -> codePointOrSelf(m.groupValues[1], 16, m.value) }
    return RE_ENTITY_NUM.replace(t) { m -> codePointOrSelf(m.groupValues[1], 10, m.value) }
}

/**
 * The reference's character, or the reference itself when it does not name one.
 *
 * The surrogate pair is built by hand because `StringBuilder.appendCodePoint` is JVM-only and this
 * file is common code — the failure mode a shared function has that a per-platform one does not.
 * A lone surrogate is rejected rather than emitted: it is not a character, and pasting one into a
 * fed slice would produce an invalid string the model reads as noise.
 */
private fun codePointOrSelf(digits: String, radix: Int, whole: String): String {
    val cp = digits.toIntOrNull(radix) ?: return whole
    if (cp !in 1..0x10FFFF || cp in 0xD800..0xDFFF) return whole
    if (cp < 0x10000) return cp.toChar().toString()
    val v = cp - 0x10000
    return charArrayOf((0xD800 + (v shr 10)).toChar(), (0xDC00 + (v and 0x3FF)).toChar()).concatToString()
}

/**
 * Ordered, and `amp` is LAST on purpose: decoding it first would turn a literal `&amp;nbsp;` — which
 * the source means as the visible text `&nbsp;` — into a real non-breaking space.
 */
private val NAMED_ENTITIES = listOf(
    // `nbsp` becomes an ORDINARY space, not U+00A0. The point is that the text reads as text: `\s`
    // does not match a non-breaking space on the JVM, so keeping one would survive [RE_WS] and leave
    // an invisible oddity in a fed slice — swapping one silent artefact for a quieter one.
    "nbsp" to " ", "hellip" to "\u2026", "mdash" to "\u2014", "ndash" to "\u2013",
    "middot" to "\u00B7", "times" to "\u00D7", "deg" to "\u00B0",
    "lsquo" to "\u2018", "rsquo" to "\u2019", "ldquo" to "\u201C", "rdquo" to "\u201D",
    "quot" to "\"", "apos" to "'", "lt" to "<", "gt" to ">",
    "amp" to "&",
)

// S123 — bounded repeats rather than `+`, so a long digit run cannot be scanned as a candidate code
// point. Android's ICU engine is the strict one here ([[project-android-icu-regex]]).
private val RE_ENTITY_NUM = Regex("""&#(\d{1,7});""")
private val RE_ENTITY_HEX = Regex("""&#[xX]([0-9a-fA-F]{1,6});""")

/**
 * S106 — render `[[File:…|thumb|300px|caption]]` as its **caption, terminated**, and do it while the
 * brackets still exist.
 *
 * ## The defect
 *
 * A File link is not special to [RE_WIKILINK_PIPED]: `[[…|($1)]]` captures everything after the first
 * pipe, so `[[File:Blue Ridge.jpg|thumb|The Appalachian Mountains in Georgia]]` came out as the bare
 * string `thumb|The Appalachian Mountains in Georgia` — a caption with **no terminator**, immediately
 * followed by the next paragraph. Whitespace collapse then produced:
 *
 * ```
 * The Appalachian Mountains in Georgia In short, much of the contiguous U.S. has climates
 * ranging between subtropical in the south, and continental temperate in the north.
 * ```
 *
 * and the S106 playtest's country clue made the caption the **subject** of the climate sentence:
 * *"The Appalachian Mountains in Georgia feature a range of climates from subtropical in the south to
 * continental temperate in the north."* The answer was San Francisco. **The weld does not merely
 * recite — it invents geography and points the player at the wrong state**, which is why this is a
 * rail fix and not a tidy-up.
 *
 * ## Why here and not in [cleanRungProse]
 *
 * `cleanRungProse` already deletes `thumb|300px|` residue, and it is **structurally too late**: by
 * the time it runs, the `]]` that marked the caption's right edge has been consumed, so nothing
 * downstream can tell where the caption ended. That is what CLAUDE.md's carried item means by *"needs
 * a raw-section extractor"*. This is that extractor, and it is the one place both surfaces share.
 *
 * ## The blast radius is the point
 *
 * The upper-rung path at least *scrubbed* the format keywords. **The opener path never did** —
 * measured over the recorded corpus, **108 openers were fed the literal token `thumb|`**, welded the
 * same way: `thumb|Public transport, Ko Lipe style All of Ko Lipe can be covered on foot`,
 * `thumb|277px|Map of the Madrid Metro Madrid proudly sports one of the best…`. So the shipping
 * surface was worse off than the one the carried item was written about
 * (*build the rail for the failure on the SHIPPING path*, S102).
 *
 * ## [dropCaptions] — and the S106 batch is why it exists
 *
 * Terminating the caption stops it corrupting the sentence after it. It does **not** make it good
 * prose, because a caption's meaning lives in a photograph we do not feed: isolated, it is a bare
 * noun the model has to invent a predicate for. Measured over the S106 ladder batch, **four served
 * upper-rung clues were fed a caption and two confabulated on it** — `Cepelinai or "Zeppelins"`
 * became *"the local airship, used for transport"* (it is a potato dumpling), and
 * `Outdoor café in Yangon` became *"The café serves rice-based dishes"* in a game whose answer was
 * Pyin U Lwin. A survey of 66 captions across eight fed articles found roughly three quarters are
 * labels rather than sentences, and a large share of those name a specific place **inside the unit
 * that is not the answer** — which is the S106 Georgia failure's whole class.
 *
 * S80 measured caption-stripping as a sub-continent-and-above rule, and this narrows that: at the
 * upper rungs the captions go. **It costs nothing in supply** — those articles clean to
 * 8,127–36,060 characters against a [RUNG_CONTEXT_CAP] of 900, so over 90% is discarded anyway.
 * Everywhere else the default keeps them, because nothing has measured them there.
 */
internal fun renderFileLinks(raw: String, dropCaptions: Boolean = false): String {
    val out = StringBuilder()
    var i = 0
    while (true) {
        val open = RE_FILE_OPEN.find(raw, i) ?: break
        val close = matchingBracketClose(raw, open.range.first)
        if (close < 0) break
        out.append(raw, i, open.range.first)
        // Everything after `[[File:` and before `]]` — the filename, its parameters, and the caption.
        out.append(if (dropCaptions) " " else fileCaptionOf(raw.substring(open.range.last + 1, close)))
        i = close + 2
    }
    out.append(raw, i, raw.length)
    return out.toString()
}

/**
 * The index of the `]]` closing the `[[` at [open], counting nesting — a caption routinely contains
 * its own wikilinks, and `[^\]]*` cannot span them, which is the second way the old rule failed.
 * -1 when the link is unterminated, in which case the caller leaves the text alone rather than
 * guessing where it should have ended.
 */
private fun matchingBracketClose(s: String, open: Int): Int {
    var depth = 0
    var i = open
    while (i < s.length - 1) {
        when {
            s[i] == '[' && s[i + 1] == '[' -> { depth++; i += 2 }
            s[i] == ']' && s[i + 1] == ']' -> { depth--; if (depth == 0) return i; i += 2 }
            else -> i++
        }
    }
    return -1
}

/**
 * The caption inside a File link's body, as a terminated sentence padded with spaces, or a single
 * space when there is no caption at all.
 *
 * MediaWiki's own rule: the caption is the **last** unnamed parameter that is not a format keyword.
 * Taking the last rather than the first is what gets `thumb|right|410px|Map of the Borobudur area`
 * right; testing each segment against [RE_FILE_PARAM] rather than dropping a fixed number of them is
 * what gets `thumb|Sunrise, viewed from the hawker stalls` right, which has only one.
 *
 * The spaces are load-bearing in both directions — a caption must not weld to what follows it, and
 * a preceding sentence that ran up to the `[[` must not weld to the caption.
 */
private fun fileCaptionOf(body: String): String {
    val segments = splitTopLevelPipes(body)
    // Segment 0 is the filename. Nothing after it that looks like a format keyword can be a caption.
    val caption = segments.drop(1).lastOrNull { it.isNotBlank() && !RE_FILE_PARAM.matches(it) }?.trim()
    if (caption.isNullOrBlank()) return " "
    val terminated = if (caption.last() in ".!?\u2026:;") caption else "$caption."
    return " $terminated "
}

/** Split on `|`, ignoring pipes nested inside a wikilink or a template. */
private fun splitTopLevelPipes(body: String): List<String> {
    val parts = mutableListOf<String>()
    val cur = StringBuilder()
    var depth = 0
    var i = 0
    while (i < body.length) {
        val two = if (i < body.length - 1) body.substring(i, i + 2) else ""
        when {
            two == "[[" || two == "{{" -> { depth++; cur.append(two); i += 2 }
            two == "]]" || two == "}}" -> { depth--; cur.append(two); i += 2 }
            body[i] == '|' && depth <= 0 -> { parts += cur.toString(); cur.clear(); i++ }
            else -> { cur.append(body[i]); i++ }
        }
    }
    parts += cur.toString()
    return parts
}

private val RE_FILE_OPEN = Regex("""\[\[\s*(?:File|Image)\s*:""", RegexOption.IGNORE_CASE)

/**
 * A File-link parameter rather than a caption. The list is MediaWiki's image syntax, not a guess:
 * format, horizontal alignment, vertical alignment, sizing, and the named options. A `px` size is
 * matched as a shape (`300px`, `100x200px`, `upright=1.5`) so no numbers are enumerated.
 */
private val RE_FILE_PARAM = Regex(
    """\s*(?:thumb|thumbnail|frame|frameless|border|left|right|cent(?:er|re)|none|upright(?:\s*=\s*[\d.]+)?|""" +
        """\d+\s*(?:x\s*\d+\s*)?px|(?:link|alt|lang|page|class|thumbtime|start|end|loop|muted)\s*=.*|""" +
        """baseline|sub|super|top|text-top|middle|bottom|text-bottom)\s*""",
    RegexOption.IGNORE_CASE,
)

/**
 * S106 — **a template that renders a value is not a template that renders nothing**, and
 * [RE_TEMPLATE_FLAT] deleted both.
 *
 * ## The defect
 *
 * The United States article says:
 *
 * ```
 * Temperatures over {{f|100}} sometimes invade the Midwest and Great Plains, with all time
 * records as high as {{f|115}}.
 * ```
 *
 * Deleting every `{{…}}` left the sentence with its frame and no number —
 * *"Temperatures over  sometimes invade the Midwest and Great Plains, with all time records as high
 * as ."* — and the S106 batch's clue **filled the holes it was handed**: *"exceeding 90°F"*,
 * *"105°F or higher"*, *"120°F"*. None of those is in the article. It is the caption lesson in another
 * costume: the model does not read a gap as absence, it reads it as something to supply.
 *
 * It is also part of the *dangling punct* row — `as high as .` is what a deleted value leaves behind.
 *
 * ## Why this is not a one-finding change
 *
 * Measured over the fed sections of **40 articles: 199 of 387 deleted templates carry a number**, and
 * the class is dominated by temperature — `{{c}}` ×56 and `{{f}}` ×44 are half of it, with
 * `{{km}}` ×7, `{{km2}}` ×3, `{{ft}}`/`{{m}}`/`{{convert}}`/`{{cvt}}` ×2 each. That is a property of
 * the source, not a behaviour generalised from a handful of observations.
 *
 * ## ONE unit, never the conversion — this is the load-bearing part
 *
 * The real templates render **both**: `{{c|20}}` is `20 °C (68 °F)` and `{{f|100}}` is
 * `100 °F (38 °C)`. Feeding that invites exactly the failure the S106 batch already produced from
 * prose of the same shape — *"evenings remained cool and fell between 20°C and 68°F"*, which is one
 * temperature read as a range. **So we render the primary value and its own unit and stop**, which
 * fills the hole without handing over a second number to misread.
 *
 * ## What is deliberately still deleted
 *
 * Everything not in [TEMPLATE_UNITS] is left untouched here and falls through to [RE_TEMPLATE_FLAT]
 * exactly as before — `{{isbn}}`, `{{infobox}}`, `{{listing}}`, `{{see also}}`, `{{dead link}}` are
 * metadata and a hole is the right outcome for them.
 *
 * **Currency is excluded on purpose** (`{{sek}}` ×3, `{{eur}}`/`{{€}}` ×2). S102 measured a clue
 * spending half its words on a forint price list, and a currency symbol is a typed forbidden term at
 * some rungs — so rendering prices is a change with its own risk and only seven instances behind it.
 * Left deleted, and named here rather than silently included.
 */
internal fun renderValueTemplates(raw: String): String {
    // `{{snd}}` renders a spaced en-dash and takes no arguments, so it is not value-bearing — but
    // deleting it WELDS the words either side of it, which is the same class of damage.
    val dashed = RE_SPACED_DASH.replace(raw, " – ")
    return RE_TEMPLATE_VALUE.replace(dashed) { m ->
        val name = m.groupValues[1].trim().lowercase()
        // Positional arguments only: a named one (`disp=x`, `abbr=on`) is a formatting switch.
        val args = m.groupValues[2].split('|').map { it.trim() }.filter { it.isNotEmpty() && '=' !in it }
        val value = args.firstOrNull()?.takeIf { RE_HAS_DIGIT.containsMatchIn(it) }
        // {{convert|100|F|C}} and {{cvt|5|km}} name their unit in the second argument; the rest ARE
        // their unit. Anything unrecognised is handed back untouched, so it is deleted downstream
        // exactly as it was before — this function only ever ADDS a rendering.
        val unit = if (name == "convert" || name == "cvt") {
            TEMPLATE_UNITS[args.getOrNull(1)?.lowercase()]
        } else {
            TEMPLATE_UNITS[name]
        }
        if (value == null || unit == null) m.value else "$value $unit"
    }
}

/**
 * The units we render, and **the whole list is measured** — every entry appeared in the fed sections
 * of the 40-article census. Degrees carry the degree sign because `100 F` reads as a grade.
 */
private val TEMPLATE_UNITS = mapOf(
    "c" to "°C", "f" to "°F",
    "km" to "km", "km2" to "km²", "m" to "m", "m2" to "m²", "mi" to "mi", "ft" to "ft",
)

private val RE_TEMPLATE_VALUE = Regex("""\{\{([^{}|]*)\|([^{}]*)\}\}""")
private val RE_SPACED_DASH = Regex("""\{\{\s*snd\s*\}\}""", RegexOption.IGNORE_CASE)
private val RE_HAS_DIGIT = Regex("""\d""")

// Pull the body under a level-2 `== Heading ==` (e.g. Understand), cleaned. "" if absent. Used
// for the short context blob — listings carry the clues, Understand carries culture/material.
internal fun extractSection(wikitext: String, heading: String, dropCaptions: Boolean = false): String {
    val start = Regex("""(?m)^==\s*${Regex.escape(heading)}\s*==\s*$""").find(wikitext) ?: return ""
    val from = start.range.last + 1
    val nextL2 = Regex("""(?m)^==[^=].*==\s*$""").find(wikitext, from)
    return cleanWikitext(wikitext.substring(from, nextL2?.range?.first ?: wikitext.length), dropCaptions)
}

// S58 — Climate is a level-3 SUBSECTION (`===Climate===`) under `== Understand ==` on Wikivoyage, not a
// level-2 section like Get around, so [extractSection] misses it. Match 2-or-3 `=` and bound at the next
// heading of ANY level (next line starting `==`). "" if absent → the opener just gets no weather line.
internal fun extractSubsection(wikitext: String, heading: String, dropCaptions: Boolean = false): String {
    val start = Regex("""(?m)^==+\s*${Regex.escape(heading)}\s*==+\s*$""").find(wikitext) ?: return ""
    val from = start.range.last + 1
    val next = Regex("""(?m)^==""").find(wikitext, from)
    return cleanWikitext(wikitext.substring(from, next?.range?.first ?: wikitext.length), dropCaptions)
}

// ── Type-balance + cap (lever C) ──────────────────────────────────────────────

private const val EAT_DRINK_CAP = 2          // combined Eat+Drink candidates fed to the distiller
// [MAX_LISTING_CANDIDATES] — the total-candidate ceiling — is declared with the other menu bounds
// above, so `DEFAULT_MAX_MENU_LINES` can be defined as it.
private const val MAX_UNDERSTAND_CHARS = 600

// S82 — the two description budgets the host harness actually fed, which had never been ported.
//
// A flat 160-char cut applied to everything, and that number was an EATERY-line rendering choice
// from the E2B era. For a STOP it severs exactly the material S71-L1 proved is load-bearing: the
// Kaaba's "Covered in black cloth" sits at char ~152 and was cut at 160, which is why the model
// went on confabulating red sandstone. `fetch_context.cap_desc` replaced it with a sentence-aware
// cap, and every Bonsai scaffold from v4 to v9 was tuned against that feed.
//
// Measured on the S79 arm-B messages (the adopted feed): **78% of the 139 stop descriptions fed
// were longer than 160 chars** — median 267, max 496. The app was feeding roughly 60% of the tuned
// material, cut mid-word.
//
// The asymmetry is deliberate, not an accident of the harness: identity facts live in the first
// one or two sentences of a stop's description, while an eatery line only needs to say what the
// place is ([[feedback-port-every-surface]] — port the intent, and the intent was per-channel).
private const val EATERY_DESC_CHARS = 160
private const val STOP_DESC_MAX_CHARS = 500
private const val STOP_DESC_MAX_SENTENCES = 3

// S83 arm B — a per-field bound for the typed facts. Wikivoyage `address` and `hours` are free text
// and occasionally carry a paragraph; a typed fact that runs to prose length is no longer a typed
// fact, and this arm has to answer whether STRUCTURE helps without smuggling in VOLUME.
private const val TYPED_FIELD_CHARS = 120

/**
 * Round-robin across the listing kinds so no single kind dominates the distiller's INPUT — the
 * structural fix for the region-article category-aggregation bias (6 railways crowding out
 * everything else). Eat+Drink are capped combined; the per-play [rng] shuffles within each kind
 * so a rich article surfaces different candidates each game (input-side variety). Total is
 * bounded by [MAX_LISTING_CANDIDATES] for the token budget. No content judgment — kind + name
 * are source metadata ([[feedback-ai-driven-choices]]).
 */
internal fun balanceListings(
    listings: List<Listing>,
    rng: Random,
    eatDrinkCap: Int = EAT_DRINK_CAP,
    maxCandidates: Int = MAX_LISTING_CANDIDATES,
    /**
     * S188 — pin variety (`ArmRails.pinCentre`): with a centre, each kind is ordered nearest-first from it after the shuffle,
     * and a listing with no coordinates follows in its shuffled order (the sort is stable). The round-robin, the Eat+Drink
     * cap and the ceiling are untouched, so the kind mix holds and only which listings make the menu, and their order, move.
     */
    centre: Pair<Double, Double>? = null,
): List<Listing> {
    val seen = HashSet<String>()
    val byType = LinkedHashMap<WikiSection, MutableList<Listing>>()
    for (l in listings) {
        if (!seen.add(l.name.lowercase())) continue   // dedupe by name (markers duplicate listings)
        byType.getOrPut(l.type) { mutableListOf() }.add(l)
    }
    byType.values.forEach { it.shuffle(rng) }
    if (centre != null) byType.values.forEach { kind ->
        kind.sortBy { l -> if (l.lat != null && l.lng != null) haversineKm(centre.first, centre.second, l.lat, l.lng) else Double.MAX_VALUE }
    }

    val cursors = HashMap<WikiSection, Int>()
    val out = mutableListOf<Listing>()
    var eatDrinkTaken = 0
    var progressed = true
    while (out.size < maxCandidates && progressed) {
        progressed = false
        for (type in LISTING_ORDER) {
            if (out.size >= maxCandidates) break
            val list = byType[type] ?: continue
            val idx = (cursors[type] ?: 0)
            if (idx >= list.size) continue
            if (type == WikiSection.EAT || type == WikiSection.DRINK) {
                if (eatDrinkTaken >= eatDrinkCap) { cursors[type] = list.size; continue }
                eatDrinkTaken++
            }
            out.add(list[idx])
            cursors[type] = idx + 1
            progressed = true
        }
    }
    return out
}

// ── Menu rendering ────────────────────────────────────────────────────────────

/**
 * A STOP as a menu line: name, plus its description under the sentence-aware cap.
 *
 * S81 — public, and called at the point the PROMPT is built rather than at the fetch boundary. The
 * shape is unchanged (`name — description`, what v9 was tuned against); what changed is that the
 * typed fields are still available either side of it.
 *
 * S82 — the description budget is [capStopDescription], the harness's, not a flat 160-char cut.
 */
fun renderListingLine(l: Listing): String =
    if (l.description.isBlank()) l.name else "${l.name} — ${capStopDescription(l.description)}"

/**
 * An EAT/DRINK listing as a menu line. Hard 160 chars — the budget the harness fed this channel,
 * and enough to say what the place serves.
 */
fun renderEateryLine(l: Listing): String =
    if (l.description.isBlank()) l.name else "${l.name} — ${l.description.take(EATERY_DESC_CHARS)}"

/**
 * A listing's TYPED fields as discrete facts, one per entry, ready to be rendered as sub-bullets
 * under its menu line. Empty when the arm feeds none or the listing carries none, so arm A and a
 * thin listing both simply feed the line and nothing more.
 *
 * **Which fields each arm feeds lives HERE and nowhere else.** S83 split the mapping across two
 * files — this function chose the fields, the caller decided whether to call it at all — which meant
 * "what does arm X feed" had two answers in two places. With three arms that is how an arm ends up
 * feeding something nobody intended, so the caller now always calls and the arm decides here.
 *
 * Why this shape at all: the fields are fed as LABELLED FACTS rather than folded into the
 * description, because "rich" has consistently meant STRUCTURE and not VOLUME at 1-bit — every time
 * this model got more prose it got worse, and every time it got more typed fact it got better
 * (S71-L1, S79). Folding them into the line would test the opposite of what the arm is for.
 *
 * `alt=` (native script) is in no arm: it is a separate variable with its own unmeasured gate,
 * whether Bonsai renders Thai / Cyrillic / Korean faithfully at 1-bit or garbles it
 * ([[project-linguist-signs-data-not-prompt]]). Read the gate before designing that arm.
 */
fun renderListingFacts(l: Listing, arm: FeedArm): List<String> = buildList {
    if (arm == FeedArm.B_TYPED_FIELDS) {
        l.address?.trim()?.takeIf { it.isNotEmpty() }?.let { add("address: ${it.take(TYPED_FIELD_CHARS)}") }
    }
    if (arm == FeedArm.B_TYPED_FIELDS || arm == FeedArm.C_HOURS_ONLY) {
        l.hours?.trim()?.takeIf { it.isNotEmpty() }?.let { add("open: ${it.take(TYPED_FIELD_CHARS)}") }
    }
}

/**
 * A stop description, capped the way the tuned feed capped it: whole if it fits inside
 * [STOP_DESC_MAX_CHARS], otherwise the first [STOP_DESC_MAX_SENTENCES] sentences bounded at that
 * length — cut at a SENTENCE boundary, never mid-word. The first sentence is always kept even when
 * it alone exceeds the bound, because a truncated identity fact is worse than a long one.
 *
 * Behaviour of `fetch_context.cap_desc` (S71-L1), with one change: **S157 — the sentences are
 * [rungSentences]'**, so a dotted abbreviation is not a sentence end (S107). This cap kept the
 * pre-S107 `[^.!?]*[.!?]+|\S+$` and fed *"part of U."* and *"the city of St."* into town clue bullets
 * and opener menu lines alike (S156). `rungSentences` is that same pattern plus the abbreviation rule,
 * differentially tested against it, so the cut moves only where a dot follows a single letter or a
 * listed abbreviation, or sits between two digits (`16.6`). A decimal at the very END of an
 * unterminated description still splits, as the oracle does.
 */
internal fun capStopDescription(raw: String): String {
    val d = raw.trim()
    if (d.length <= STOP_DESC_MAX_CHARS) return d
    var out = ""
    for ((i, sentence) in rungSentences(d).withIndex()) {
        if (i >= STOP_DESC_MAX_SENTENCES) break
        val candidate = out + sentence.value
        if (out.isNotEmpty() && candidate.length > STOP_DESC_MAX_CHARS) break
        out = candidate
    }
    return out.trim().ifEmpty { d.take(STOP_DESC_MAX_CHARS) }
}

// ── Wikivoyage read access (free public MediaWiki Action API, no auth) ─────────

class WikivoyageClient(
    private val client: HttpClient = HttpClient {
        install(ContentNegotiation) { json(WvJson) }
        install(HttpTimeout) {
            requestTimeoutMillis = 15_000
            connectTimeoutMillis = 8_000
            socketTimeoutMillis = 15_000
        }
    },
) : AutoCloseable {

    private val api = "https://en.wikivoyage.org/w/api.php"

    /**
     * Wikivoyage's full-text search over a query (the anchor label). PRIMARY resolver — the
     * curated label avoids the natural-feature geo-drift [nearestArticleTitle] suffers. Returns
     * up to [limit] titles, best first, so lever 0 can down-rank aggregate hits.
     */
    suspend fun searchArticleTitles(query: String, limit: Int = 1): List<String> {
        val body = client.get(api) {
            url {
                parameters.append("action", "query")
                parameters.append("format", "json")
                parameters.append("list", "search")
                parameters.append("srsearch", query)
                parameters.append("srlimit", limit.toString())
            }
            ua()
        }.bodyAsText()
        return WvJson.decodeFromString<SearchResp>(body).query?.search?.map { it.title }.orEmpty()
    }

    /** Single best title for a query (back-compat convenience over [searchArticleTitles]). */
    suspend fun searchArticleTitle(query: String): String? = searchArticleTitles(query, 1).firstOrNull()

    /** Nearest article to a coordinate. Fallback resolver only — used when label-search misses. */
    suspend fun nearestArticleTitle(lat: Double, lng: Double, radiusM: Int = 10_000): String? {
        val body = client.get(api) {
            url {
                parameters.append("action", "query")
                parameters.append("format", "json")
                parameters.append("list", "geosearch")
                parameters.append("gscoord", "$lat|$lng")
                parameters.append("gsradius", radiusM.toString())
                parameters.append("gslimit", "1")
            }
            ua()
        }.bodyAsText()
        return WvJson.decodeFromString<GeoResp>(body).query?.geosearch?.firstOrNull()?.title
    }

    /**
     * Raw wikitext for a title (lever A). `action=parse&prop=wikitext` returns the source markup
     * with the `{{see}}`/`{{do}}`/`{{listing}}` templates intact — [parseListings] needs them
     * (the prose-extract path flattened these to text and lost the type structure). formatversion=2
     * makes `parse.wikitext` a plain string. Returns null on a missing page / API error.
     */
    suspend fun parseWikitext(title: String): String? {
        val body = client.get(api) {
            url {
                parameters.append("action", "parse")
                parameters.append("format", "json")
                parameters.append("formatversion", "2")
                parameters.append("prop", "wikitext")
                parameters.append("redirects", "1")
                parameters.append("page", title)
            }
            ua()
        }.bodyAsText()
        return WvJson.decodeFromString<ParseResp>(body).parse?.wikitext
    }

    /**
     * Session 46 — all article-namespace member titles of a maintenance category (e.g. "Guide
     * cities"), paged via `cmcontinue`. Used to build the random-location pool from the Guide/Star
     * place-type status categories. Compliant UA → 200 req/min; the whole pool build is ~10 one-time
     * requests. Returns titles best-effort; a mid-paging error surfaces (the caller falls back).
     */
    suspend fun categoryMembers(category: String, pageLimit: Int = 500): List<String> {
        val titles = mutableListOf<String>()
        var cont: String? = null
        do {
            val body = client.get(api) {
                url {
                    parameters.append("action", "query")
                    parameters.append("format", "json")
                    parameters.append("formatversion", "2")
                    parameters.append("list", "categorymembers")
                    parameters.append("cmtitle", "Category:$category")
                    parameters.append("cmnamespace", "0")
                    parameters.append("cmlimit", pageLimit.toString())
                    cont?.let { parameters.append("cmcontinue", it) }
                }
                ua()
            }.bodyAsText()
            val resp = WvJson.decodeFromString<CategoryMembersResp>(body)
            resp.query?.categorymembers?.forEach { titles += it.title }
            cont = resp.continuation?.cmcontinue
        } while (cont != null)
        return titles
    }

    /**
     * Session 46 — the Wikidata item id (`Q…`) linked to this article's page, via `pageprops`
     * `wikibase_item` (Wikivoyage sitelinks connect a place article to its Wikidata item). The entry
     * point for the country/language steering. Null when the page has no linked item.
     */
    suspend fun pageWikidataId(title: String): String? {
        val body = client.get(api) {
            url {
                parameters.append("action", "query")
                parameters.append("format", "json")
                parameters.append("formatversion", "2")
                parameters.append("prop", "pageprops")
                parameters.append("ppprop", "wikibase_item")
                parameters.append("redirects", "1")
                parameters.append("titles", title)
            }
            ua()
        }.bodyAsText()
        return WvJson.decodeFromString<PagePropsResp>(body).query?.pages?.firstOrNull()?.pageprops?.wikibaseItem
    }

    /**
     * Session 46 — the article's curated lead image + a Wikimedia Commons attribution line. Two calls:
     * `pageimages` (original URL + file name) then `imageinfo` `extmetadata` on the File page (author +
     * license; Commons files resolve transparently through this API). Null when the article has no lead
     * image. HTML is stripped from the author field.
     */
    suspend fun leadImage(title: String): PostcardImage? {
        val body1 = client.get(api) {
            url {
                parameters.append("action", "query")
                parameters.append("format", "json")
                parameters.append("formatversion", "2")
                parameters.append("prop", "pageimages")
                parameters.append("piprop", "original|name")
                parameters.append("redirects", "1")
                parameters.append("titles", title)
            }
            ua()
        }.bodyAsText()
        val page = WvJson.decodeFromString<PageImagesResp>(body1).query?.pages?.firstOrNull() ?: return null
        val url = page.original?.source ?: return null
        val fileName = page.pageimage ?: return PostcardImage(url, "via Wikimedia Commons")

        val body2 = client.get(api) {
            url {
                parameters.append("action", "query")
                parameters.append("format", "json")
                parameters.append("formatversion", "2")
                parameters.append("prop", "imageinfo")
                parameters.append("iiprop", "extmetadata")
                parameters.append("titles", "File:$fileName")
            }
            ua()
        }.bodyAsText()
        val meta = WvJson.decodeFromString<ImageInfoResp>(body2).query?.pages?.firstOrNull()
            ?.imageinfo?.firstOrNull()?.extmetadata
        return PostcardImage(url, buildImageAttribution(meta))
    }

    private fun io.ktor.client.request.HttpRequestBuilder.ua() = headers {
        append(HttpHeaders.UserAgent, WEND_USER_AGENT)
    }

    override fun close() = client.close()
}

// ── Session 46 — Wikidata read access (free public API, no auth) ───────────────
//
// Small client for the country/language steering: P17 (country) on the place item → P37 (official
// language) on the country item, plus English labels. wbgetentities is deeply/variably nested, so we
// navigate JsonElement rather than model strict DTOs.

class WikidataClient(
    private val client: HttpClient = HttpClient {
        install(ContentNegotiation) { json(WvJson) }
        install(HttpTimeout) {
            requestTimeoutMillis = 15_000
            connectTimeoutMillis = 8_000
            socketTimeoutMillis = 15_000
        }
    },
) : AutoCloseable {

    private val api = "https://www.wikidata.org/w/api.php"

    /** The entity object for [id] (claims + English labels), or null. */
    private suspend fun entity(id: String): JsonObject? {
        val body = client.get(api) {
            url {
                parameters.append("action", "wbgetentities")
                parameters.append("format", "json")
                parameters.append("ids", id)
                parameters.append("props", "claims|labels")
                parameters.append("languages", "en")
            }
            ua()
        }.bodyAsText()
        val root = runCatching { WvJson.parseToJsonElement(body).jsonObject }.getOrNull() ?: return null
        return root["entities"]?.jsonObject?.get(id)?.jsonObject
    }

    /**
     * S100 — **one entity read, many properties.**
     *
     * Each convenience method below fetches the entity again, so the country resolve was making
     * three identical `wbgetentities` calls for P37, P1549 and P2046 — and S100 reads two more
     * properties off the same item (P297, and every P37 value rather than the first), which would
     * have made it five. The single-property helpers stay where only one property is wanted and a
     * wrapper would be noise; `label` and `labelAndFirstClaim` went, because nothing called them
     * once the country resolve read its entity once.
     */
    suspend fun read(id: String): WikidataEntity? = entity(id)?.let(::WikidataEntity)

    /**
     * S100 — English labels for many ids in **one** request (`wbgetentities` takes up to 50).
     *
     * The upper-rung feed turns a handful of claim QIDs into readable words, and one lookup per QID
     * would be six requests where the API offers one. Ids that resolve to no English label are absent
     * from the map rather than present as null — a channel with no readable name has nothing to feed.
     */
    suspend fun labelsOf(ids: List<String>): Map<String, String> {
        val wanted = ids.filter { QID.matches(it) }.distinct().take(MAX_LABEL_IDS)
        if (wanted.isEmpty()) return emptyMap()
        val body = runCatching {
            client.get(api) {
                url {
                    parameters.append("action", "wbgetentities")
                    parameters.append("format", "json")
                    parameters.append("ids", wanted.joinToString("|"))
                    parameters.append("props", "labels")
                    parameters.append("languages", "en")
                }
                ua()
            }.bodyAsText()
        }.getOrNull() ?: return emptyMap()
        val entities = runCatching {
            WvJson.parseToJsonElement(body).jsonObject["entities"]?.jsonObject
        }.getOrNull() ?: return emptyMap()
        return wanted.mapNotNull { id ->
            entities[id]?.jsonObject?.let(::labelEn)?.let { id to it }
        }.toMap()
    }

    /** First (preferred-rank-first, non-deprecated) wikibase-item claim id for [property] on [id]. */
    suspend fun firstClaim(id: String, property: String): String? = entity(id)?.let { firstClaimEntityId(it, property) }

    /**
     * S81 — every string/monolingual-text value of [property] on [id]. Serves the two leak-rail
     * inputs: **P1549 demonym** on the country (American/Americans, Thai, Madrilenian — data-supplied,
     * replacing the host harness's hardcoded America/Britain table, which cannot survive a random
     * draw, [[feedback-ai-driven-choices]]) and **P1705 native label** on the town (so a
     * native-script bare-name can't slip past a Latin-token check).
     *
     * Unlike [firstClaimEntityId] this returns ALL values, because a country has several demonyms
     * and each is equally forbidden.
     */
    suspend fun textClaims(id: String, property: String): List<String> =
        entity(id)?.let { textClaimValues(it, property) } ?: emptyList()

    /**
     * S94 — the first quantity value of [property] on [id], **normalised to km²**, or null.
     *
     * Serves P2046 `area` on the country, which is what replaces the nine hardcoded `GIANT_COUNTRIES`
     * ISO codes (decision #8, §12b): "is this country big enough to need a region rung?" becomes a
     * read rather than an enumeration, and it generalises to every country instead of nine.
     *
     * Null on an unknown unit rather than a guess — a mis-scaled area would silently give (or deny)
     * every game a rung, and null degrades to the majority behaviour (no region rung, global bands).
     */
    suspend fun areaKm2(id: String, property: String): Double? =
        entity(id)?.let { areaClaimKm2(it, property) }

    /**
     * S99 — **how many sovereign states have a value as an official language.** The one number that
     * decides whether naming the language is a clue or the answer.
     *
     * The S99 kickoff proposed freeing the language at the country rung outright, on the reasoning that
     * a language *narrows* where a demonym *resolves* — *French* is Senegal, Belgium, Canada,
     * Switzerland, the DRC. **Counted against the corpus first (the S96 rule), that is true of two
     * thirds of games and false of the rest:** over the 79 recorded games with a country rung, the
     * language this pipeline actually feeds is unique to its country in **25 of them (32%)** —
     * *Hungarian*, *Estonian*, *Thai*, *Armenian*, *Amharic*, *Luxembourgish*, *Bokmål*, *Standard
     * Chinese*. Naming those hands the country over as squarely as the demonym does. So the rule is not
     * "the language is free" but **"the language is free unless it is spoken in exactly one state"**,
     * and that qualifier needs a number nothing in [PlaceContext] carried.
     *
     * **A count, not a table.** 201 official languages worldwide is small enough to hardcode and that is
     * exactly what makes hardcoding tempting; it would be a curated database of the kind
     * [[feedback-ai-driven-choices]] and [[feedback-watch-creeping-curation]] exist to prevent, and it
     * would rot. One SPARQL `COUNT` is cheap, rides the place-context cache, and is never on the guess
     * path — the country clue is pre-generated.
     *
     * Returns null when the query fails, which the caller must treat as **not shared** — an unknown
     * count is not evidence that a language is safe to print, and the safe degrade for a leak rail is
     * to keep forbidding.
     *
     * ## S100 — the same count, for any typed attribute
     *
     * [property] is a parameter now, so this counts how many existing sovereign states share
     * **[value]** for **any** attribute. The generalisation is the S100 probe's finding: what decides
     * whether naming a fed fact is a clue or the answer is not *which* attribute it is, it is **how
     * many countries share that value**. Probed over every existing sovereign state:
     *
     * | channel | distinct values | values that resolve ONE country | widest value |
     * |---|---|---|---|
     * | highest point (P610) | 192 | **186** | Mont Blanc (2) |
     * | currency (P38) | 154 | **141** | Euro (28), USD (10), CFA franc (8) |
     * | official religion (P3075) | 12 | 8 | Islam (18) |
     * | plug type (P2853) | 14 | **0** | Europlug (126), Schuko (67), BS 1363 (48) |
     * | driving side (P1622) | 2 | **0** | right (143), left (55) |
     *
     * ⇒ an attribute with about one value per country is **structurally** a leak, and one with a
     * handful of values across 200 countries structurally cannot be — and the same threshold sorts
     * them all, so the rule is a measurement per *value* rather than a judgement per *channel*.
     * *Forint* is refused and *Euro* admitted by the identical test.
     *
     * **Nothing in the S100 feed uses this beyond P37**, and that is worth saying rather than
     * leaving as an accident: the upper rungs are fed the unit's own article prose ([UpperRungFetcher]),
     * which subsumes the typed channels — the Talk section *is* the language, the Eat section *is* the
     * dish. The generalisation is here because the **rail** needs it: [allClaimEntityIds] now returns
     * every P37 value rather than the first, and each one has to be counted before it can be freed.
     */
    suspend fun statesSharing(property: String, value: String): Int? {
        if (!QID.matches(value) || !PID.matches(property)) return null
        // **The dissolved-state filter is load-bearing, not tidiness.** Without it Wikidata counts
        // historical states: the **Russian Empire** has Finnish and Polish as official languages, so
        // *Finnish* comes back as 2 and *Polish* as 3 — and both would then be freed at the country
        // rung, naming Finland and Poland outright. That is precisely the leak this count exists to
        // prevent, and the first draft of this query shipped without the filter.
        val query = """
            SELECT (COUNT(DISTINCT ?state) AS ?n) WHERE {
              ?state wdt:P31 wd:Q3624078 ; wdt:$property wd:$value .
              FILTER NOT EXISTS { ?state wdt:P576 ?dissolved }
            }
        """.trimIndent()
        val n = runQuery(query).firstOrNull()?.get("n")
        return n?.toIntOrNull()
    }

    /**
     * S100 — run [query] and return its bindings as plain `variable → value` maps.
     *
     * Extracted when the count query stopped being the only caller: a six-deep JSON walk copied per
     * query is how one of them ends up quietly reading the wrong key. Returns empty on any failure —
     * every caller's degrade is "this channel has nothing", which is a state they all handle.
     */
    private suspend fun runQuery(query: String): List<Map<String, String>> {
        val body = runCatching {
            client.get(SPARQL) {
                url {
                    parameters.append("query", query)
                    parameters.append("format", "json")
                }
                ua()
            }.bodyAsText()
        }.getOrNull() ?: return emptyList()
        return runCatching {
            WvJson.parseToJsonElement(body).jsonObject["results"]?.jsonObject
                ?.get("bindings")?.jsonArray.orEmpty()
                .mapNotNull { it as? JsonObject }
                .map { row ->
                    row.mapNotNull { (k, v) ->
                        (v as? JsonObject)?.get("value")?.jsonPrimitive?.contentOrNull?.let { k to it }
                    }.toMap()
                }
        }.getOrElse { emptyList() }
    }

    private fun io.ktor.client.request.HttpRequestBuilder.ua() = headers {
        append(HttpHeaders.UserAgent, WEND_USER_AGENT)
    }

    override fun close() = client.close()

    private companion object {
        const val SPARQL = "https://query.wikidata.org/sparql"

        /** Guards the string interpolated into the query — a QID and nothing else. */
        val QID = Regex("^Q[0-9]+$")

        /** The same guard for a property id, now that the property is interpolated too (S100). */
        val PID = Regex("^P[0-9]+$")

        /** `wbgetentities` takes 50 ids per call; the upper-rung feed never approaches it. */
        const val MAX_LABEL_IDS = 50
    }
}

/**
 * S100 — one Wikidata entity, read once and asked several questions.
 *
 * See [WikidataClient.read]. Every accessor here is the same private reader the single-property
 * convenience methods use, so a value read through this wrapper and one read through
 * [WikidataClient.firstClaim] can never disagree.
 */
class WikidataEntity internal constructor(private val json: JsonObject) {
    val label: String? get() = labelEn(json)
    fun firstItem(property: String): String? = firstClaimEntityId(json, property)
    fun allItems(property: String): List<String> = allClaimEntityIds(json, property)
    fun texts(property: String): List<String> = textClaimValues(json, property)
    fun areaKm2(property: String): Double? = areaClaimKm2(json, property)

    /**
     * S108 — [property]'s claims reduced to (file, rank, qualifiers), for the unit-image pick.
     *
     * NOT [texts]: that helper drops deprecated statements and nothing else, so `texts("P41")` on
     * Germany returns all six historical flags alongside the current one, in Wikidata's own order.
     * The pick needs the rank and the qualifiers, which is a different read of the same claims —
     * see [uk.co.zlurgg.harness.pickUnitMedia] for what it does with them.
     */
    internal fun mediaStatements(property: String): List<MediaStatement> =
        json["claims"]?.jsonObject?.get(property)?.jsonArray.orEmpty()
            .mapNotNull { it as? JsonObject }
            .map { st ->
                val snak = st["mainsnak"]?.jsonObject
                val value = snak?.get("datavalue")?.jsonObject?.get("value")
                MediaStatement(
                    // A `novalue` / `somevalue` snak has no datavalue, and a seal is often an ENTITY
                    // rather than a filename (Germany's P237 is Q133018) — both land as null here,
                    // which the pick reads as "this property says nothing usable".
                    file = (value as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() },
                    rank = st["rank"]?.jsonPrimitive?.contentOrNull ?: "normal",
                    qualifiers = (st["qualifiers"]?.jsonObject?.keys).orEmpty().toSet(),
                )
            }
}

private fun labelEn(entity: JsonObject): String? =
    entity["labels"]?.jsonObject?.get("en")?.jsonObject?.get("value")?.jsonPrimitive?.contentOrNull

// Preferred-rank statements win, deprecated dropped. ALSO skip sub-national + historical statements
// so a country's language resolves to its actual national one: P1001 "applies to jurisdiction" +
// P518 "applies to part" (on the USA item, English is *deprecated* and only Hawaiian/Spanish remain,
// each scoped by P518 — which was leaking Hawaiian as the US language, giving "Aloha" clues for
// Alaska) and P582 "end time" (a former value). If every statement is scoped/former → null → no
// language → LINGUIST skipped (the safe outcome, e.g. English-signage USA). Returns the first
// wikibase-item id among the surviving statements.
// S108 — **and a SET, and internal**, because the unit-image pick applies the identical rule to P41
// ([pickUnitMedia]). A former flag is a former value, which is exactly what P582 already encodes for
// a former language: it is what removes six of Germany's seven flags, including the 1935-1945 one,
// and the United States' 49-star 1959-1960 one from the most-drawn unit in the corpus.
internal val SUBNATIONAL_QUALIFIERS = setOf("P1001", "P518", "P582")

// S51 — bump whenever the PlaceContext resolution logic (above) changes, to invalidate stale cached
// results under the 7-day TTL. v2 discards the pre-S51 entries that served "United States / Hawaiian".
// v3 (S81) discards entries cached before P1549 demonyms + P1705 native label existed — those would
// deserialise fine and silently run the leak rail with no demonym terms in it.
// v4 (S94) discards entries cached before P2046 area existed — same failure shape: they deserialise
// fine and silently deny every game its region rung for the TTL.
// v5 (S99) discards entries cached before the official-language state COUNT existed. Same shape
// again, and this time the silent degrade is on a LEAK RAIL: they deserialise fine, read as "not
// shared", and every country clue in the TTL loses the language channel it was built for.
// v6 (S100) discards entries cached before the OTHER official languages and the ISO country code
// existed — and before `language` meant "the most-shared P37 value" rather than "the first P37
// statement", which changes the stored value itself. Two silent degrades in one: a rail missing its
// terms, and a country whose area is Britain's because nothing checked that P17 agreed with the
// geocode.
// S124 — bumped to 7 for the P131 admin-parent walk. The doc on `fetchPlaceContext` says to bump
// this whenever `resolvePlaceContext` changes, and it means it: a v6 entry has no line 9, so every
// cached place would deserialise to an empty parent list and keep the region unguarded for the TTL.
private const val PLACE_CONTEXT_CACHE_VERSION = 7

/** How far up the P131 chain to walk. Arches NP → Grand County → Utah is two; three leaves headroom. */
private const val ADMIN_PARENT_MAX_HOPS = 3

/**
 * S100 — **every** surviving wikibase-item value of [property], preferred-rank first, under the same
 * deprecated / sub-national / historical filter [firstClaimEntityId] applies.
 *
 * Written because "the first P37 statement" is not the same thing as "the official language", and the
 * gap is a carried S99 finding: **Quebec City was fed *English*** (Canada's first P37), Brazil gets
 * *Brazilian Sign Language* and Australia *Australian English*. Taking the first value is picking one
 * arbitrarily; taking them all and letting the share-count admit each is a measurement. Canada then
 * feeds *English* **and** *French*, Brazil feeds *Portuguese* and drops the sign language (one state),
 * and Australia feeds nothing at all — *Australian English* is one state and carries the demonym, so
 * refusing it is the rail working, not a loss.
 */
private fun allClaimEntityIds(entity: JsonObject, property: String): List<String> {
    val statements = entity["claims"]?.jsonObject?.get(property)?.jsonArray ?: return emptyList()
    return statements
        .mapNotNull { it as? JsonObject }
        .filter { (it["rank"]?.jsonPrimitive?.contentOrNull ?: "normal") != "deprecated" }
        .filter { st ->
            val quals = st["qualifiers"]?.jsonObject
            quals == null || SUBNATIONAL_QUALIFIERS.none { quals.containsKey(it) }
        }
        .sortedByDescending { if (it["rank"]?.jsonPrimitive?.contentOrNull == "preferred") 1 else 0 }
        .mapNotNull {
            it["mainsnak"]?.jsonObject?.get("datavalue")?.jsonObject
                ?.get("value")?.jsonObject?.get("id")?.jsonPrimitive?.contentOrNull
        }
        .distinct()
}

private fun firstClaimEntityId(entity: JsonObject, property: String): String? {
    val statements = entity["claims"]?.jsonObject?.get(property)?.jsonArray ?: return null
    val ranked = statements
        .mapNotNull { it as? JsonObject }
        .filter { (it["rank"]?.jsonPrimitive?.contentOrNull ?: "normal") != "deprecated" }
        .filter { st ->
            val quals = st["qualifiers"]?.jsonObject
            quals == null || SUBNATIONAL_QUALIFIERS.none { quals.containsKey(it) }
        }
        .sortedByDescending { if (it["rank"]?.jsonPrimitive?.contentOrNull == "preferred") 1 else 0 }
    for (st in ranked) {
        val id = st["mainsnak"]?.jsonObject?.get("datavalue")?.jsonObject
            ?.get("value")?.jsonObject?.get("id")?.jsonPrimitive?.contentOrNull
        if (id != null) return id
    }
    return null
}

/**
 * S81 — all string / monolingual-text values of [property], deprecated statements dropped. A
 * monolingual value is `{"text": …, "language": …}`; a plain string value is the string itself. Both
 * shapes appear across the properties we read, so both are handled rather than assumed.
 */
private fun textClaimValues(entity: JsonObject, property: String): List<String> {
    val statements = entity["claims"]?.jsonObject?.get(property)?.jsonArray ?: return emptyList()
    return statements
        .mapNotNull { it as? JsonObject }
        .filter { (it["rank"]?.jsonPrimitive?.contentOrNull ?: "normal") != "deprecated" }
        .mapNotNull { st ->
            val value = st["mainsnak"]?.jsonObject?.get("datavalue")?.jsonObject?.get("value")
            when (value) {
                is JsonObject -> value["text"]?.jsonPrimitive?.contentOrNull
                else -> value?.jsonPrimitive?.contentOrNull
            }
        }
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
}

/**
 * S94 — Wikidata's area units, converted to km². A quantity value is
 * `{"amount": "+9833520", "unit": "http://www.wikidata.org/entity/Q712226"}`; the unit is an entity
 * URI, so it is matched on its trailing QID.
 *
 * Four units cover P2046 on countries in practice. Anything else returns null — see [areaClaimKm2].
 */
private val AREA_UNIT_TO_KM2 = mapOf(
    "Q712226" to 1.0,            // square kilometre
    "Q25343" to 1e-6,            // square metre
    "Q232291" to 2.589988,       // square mile
    "Q35852" to 0.01,            // hectare
)

/**
 * The first non-deprecated quantity value of [property], in km², preferred-rank first.
 *
 * Sub-national and historical statements are skipped by the same [SUBNATIONAL_QUALIFIERS] rule the
 * entity reader uses — a country's area carries "as of" and "applies to part" statements (mainland
 * vs overseas) and taking one of those for the whole country is the same class of error that gave
 * Alaska a Hawaiian language clue.
 */
private fun areaClaimKm2(entity: JsonObject, property: String): Double? {
    val statements = entity["claims"]?.jsonObject?.get(property)?.jsonArray ?: return null
    val ranked = statements
        .mapNotNull { it as? JsonObject }
        .filter { (it["rank"]?.jsonPrimitive?.contentOrNull ?: "normal") != "deprecated" }
        .filter { st ->
            val quals = st["qualifiers"]?.jsonObject
            quals == null || SUBNATIONAL_QUALIFIERS.none { quals.containsKey(it) }
        }
        .sortedByDescending { if (it["rank"]?.jsonPrimitive?.contentOrNull == "preferred") 1 else 0 }
    for (st in ranked) {
        val value = st["mainsnak"]?.jsonObject?.get("datavalue")?.jsonObject
            ?.get("value") as? JsonObject ?: continue
        val amount = value["amount"]?.jsonPrimitive?.contentOrNull
            ?.removePrefix("+")?.toDoubleOrNull() ?: continue
        val unitQid = value["unit"]?.jsonPrimitive?.contentOrNull?.substringAfterLast('/')
        val factor = AREA_UNIT_TO_KM2[unitQid] ?: continue
        if (amount > 0.0) return amount * factor
    }
    return null
}

private val RE_HTML_TAG = Regex("<[^>]+>")

/** Reduce a Commons extmetadata HTML value to plain text (author fields are often `<a>…</a>`). */
internal fun stripHtml(raw: String): String =
    RE_HTML_TAG.replace(raw, "")
        .replace("&amp;", "&").replace("&nbsp;", " ").replace("&#160;", " ")
        .replace("&quot;", "\"").replace("&#039;", "'").replace("&#39;", "'")
        .replace("&lt;", "<").replace("&gt;", ">")
        .replace(RE_WS, " ").trim()

internal fun buildImageAttribution(meta: Map<String, ExtMetaValue>?): String {
    val artist = meta?.get("Artist")?.value?.let(::stripHtml)?.ifBlank { null }
    val license = meta?.get("LicenseShortName")?.value?.let(::stripHtml)?.ifBlank { null }
    return buildString {
        append(artist ?: "Unknown author")
        if (license != null) append(" · $license")
        append(" · via Wikimedia Commons")
    }
}

// S63 — the postcard credit is Pip's own photo caption, so it must not hand the answer over. The Commons
// "Artist" field is free text and often embeds the place (a "Kyotofan" username, "Photo by X, Malaysia",
// the town in a self-description). This redacts any segment of the attribution that names the answer — its
// country, the anchor label, or the article title (and each of their significant word-tokens) — replacing
// that segment with "Unknown author". Deterministic leak-prevention against the KNOWN answer only, the
// same discipline as the opener's leaksLocation pre-filter ([[feedback-answer-leak-definition]]) — not
// content curation: we redact the one place-name we're hiding, nothing else. License + "via Wikimedia
// Commons" are never touched.
private val ATTR_TOKEN_STOP = setOf(
    "the", "of", "and", "de", "la", "le", "el", "new", "city", "park", "national", "state",
    "north", "south", "east", "west", "great", "old", "town", "island", "mount", "saint",
)

internal fun deLeakAttribution(attribution: String, leaks: List<String>): String {
    // Substring (not word-boundary) match — usernames concatenate the place ("Kyotofan99"), so a boundary
    // check misses exactly the leak we care about. Whole phrases match at ≥3 chars (short anchor names like
    // "Fez"); word-tokens at ≥4 (minus generic geographic stopwords) to avoid over-redacting a surname that
    // merely contains a short common word. Erring toward redaction is safe here — the cost is only a lost
    // credit line, never a leak.
    val phrases = leaks.mapNotNull { it.trim().lowercase().takeIf { s -> s.length >= 3 } }
    val tokens = phrases
        .flatMap { it.split(Regex("[^\\p{L}\\p{N}]+")) }
        .map { it.trim() }
        .filter { it.length >= 4 && it !in ATTR_TOKEN_STOP }
    if (phrases.isEmpty() && tokens.isEmpty()) return attribution
    val needles = (phrases + tokens).toSet()
    fun leaky(segment: String): Boolean {
        val low = segment.lowercase()
        return needles.any { low.contains(it) }
    }
    return attribution.split(" · ").joinToString(" · ") { seg ->
        if (seg != "via Wikimedia Commons" && leaky(seg)) "Unknown author" else seg
    }
}

private val WvJson = Json { ignoreUnknownKeys = true; isLenient = true }

@Serializable private data class GeoResp(val query: GeoQuery? = null)
@Serializable private data class GeoQuery(val geosearch: List<GeoHit> = emptyList())
@Serializable private data class GeoHit(val title: String)

@Serializable private data class SearchResp(val query: SearchQuery? = null)
@Serializable private data class SearchQuery(val search: List<SearchHit> = emptyList())
@Serializable private data class SearchHit(val title: String)

@Serializable private data class ParseResp(val parse: ParseResult? = null)
@Serializable private data class ParseResult(val title: String? = null, val wikitext: String? = null)

@Serializable private data class CategoryMembersResp(
    val query: CategoryMembersQuery? = null,
    @SerialName("continue") val continuation: ContinueToken? = null,
)
@Serializable private data class CategoryMembersQuery(val categorymembers: List<CategoryMember> = emptyList())
@Serializable private data class CategoryMember(val title: String)
@Serializable private data class ContinueToken(val cmcontinue: String? = null)

// Session 46 — pageprops (wikibase_item), pageimages (lead image), imageinfo (attribution).
@Serializable private data class PagePropsResp(val query: PagePropsQuery? = null)
@Serializable private data class PagePropsQuery(val pages: List<PagePropsPage> = emptyList())
@Serializable private data class PagePropsPage(val pageprops: PageProps? = null)
@Serializable private data class PageProps(@SerialName("wikibase_item") val wikibaseItem: String? = null)

@Serializable private data class PageImagesResp(val query: PageImagesQuery? = null)
@Serializable private data class PageImagesQuery(val pages: List<PageImagesPage> = emptyList())
@Serializable private data class PageImagesPage(
    val pageimage: String? = null,
    val original: OriginalImage? = null,
)
@Serializable private data class OriginalImage(val source: String? = null)

@Serializable private data class ImageInfoResp(val query: ImageInfoQuery? = null)
@Serializable private data class ImageInfoQuery(val pages: List<ImageInfoPage> = emptyList())
@Serializable private data class ImageInfoPage(val imageinfo: List<ImageInfoEntry> = emptyList())
@Serializable private data class ImageInfoEntry(val extmetadata: Map<String, ExtMetaValue> = emptyMap())
@Serializable data class ExtMetaValue(val value: String? = null)
