package uk.co.zlurgg.slice

import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.AnchorPicker
import uk.co.zlurgg.harness.CuratedAnchorPicker
import uk.co.zlurgg.harness.MenuFetch
import uk.co.zlurgg.harness.MultiCountryAnchors
import uk.co.zlurgg.harness.WikivoyageClient
import uk.co.zlurgg.harness.WikivoyagePrimaryFetcher
import uk.co.zlurgg.harness.buildItineraryUserMessage
import uk.co.zlurgg.harness.withoutMenuDuplicates
import uk.co.zlurgg.game.splitOpenerPins
import uk.co.zlurgg.narrator.BonsaiPrompts
import uk.co.zlurgg.narrator.PlaceNarrator
import uk.co.zlurgg.platform.Log
import uk.co.zlurgg.platform.textFingerprint
import kotlin.random.Random

/**
 * S111 — THE VERTICAL SLICE. One Pip opener for a real anchor, on whatever narrator it is handed.
 *
 * It exists so a front-end can prove the whole chain in one call: pick a real place, fetch its real
 * Wikivoyage material, build **the shipping opener prompt**, and generate. It is deliberately not a
 * game — no ladder, no guessing, no recorder — because the four claims S111 set out to test are all
 * upstream of the game loop.
 *
 * **This is not a measured arm, and must not be read as one.** It feeds every deduped pin rather
 * than applying `GameSession`'s S98 hold-back (which reserves the head of the ranking for the clues),
 * so its prompt is the S89 shape, not today's. Numbers for the write-up come from the ladder batch
 * or from the replay harness, never from here.
 *
 * What it does share with the game is everything that matters for the question being asked: the same
 * `OPENER_SYSTEM_V11`, the same `buildItineraryUserMessage`, the same fetchers, the same seam.
 */
class OpenerSlice(
    private val narrator: PlaceNarrator,
    private val fetcher: WikivoyagePrimaryFetcher = WikivoyagePrimaryFetcher(WikivoyageClient()),
    private val picker: AnchorPicker = CuratedAnchorPicker(MultiCountryAnchors.corpus),
) {

    /**
     * Swift-facing convenience. **Kotlin default arguments do not survive the Objective-C export**,
     * so the primary constructor reaches Swift as `init(narrator:fetcher:picker:)` and a caller that
     * only wants the defaults would have to build both collaborators by hand — each of which has
     * defaulted parameters of its own that are equally gone. One secondary constructor is cheaper
     * than pushing that up into every front-end.
     */
    constructor(narrator: PlaceNarrator) : this(
        narrator,
        WikivoyagePrimaryFetcher(WikivoyageClient()),
        CuratedAnchorPicker(MultiCountryAnchors.corpus),
    )

    /**
     * Pick a place, fetch it, prompt it, generate it. Throws [OpenerSliceFailure] if the fetch could
     * not produce a menu — a failure to reach Wikivoyage is not a failure of the narrator, and the
     * two must stay distinguishable in whatever the front-end prints.
     */
    /**
     * The last place handed out, so the next pick can avoid it. `AnchorPicker.pick` takes the
     * last-played label for exactly this reason and `GameSession` has always passed it; S111 passed
     * `null` and got Bristol harbourside three times running.
     */
    private var lastAnchorLabel: String? = null

    suspend fun writeOne(withNearPin: Boolean = true): OpenerSliceResult {
        val anchor: Anchor = picker.pick(lastAnchorLabel)
        lastAnchorLabel = anchor.label
        Log.i(TAG, "Anchor: ${anchor.label} (${anchor.lat}, ${anchor.lng})")

        val fetch = fetcher(anchor, 0)
        if (fetch !is MenuFetch.Success) {
            throw OpenerSliceFailure(
                "No menu for '${anchor.label}': " +
                    when (fetch) {
                        is MenuFetch.Failure -> fetch.message
                        is MenuFetch.AnchorExhausted -> "anchor exhausted after ${fetch.attempts} attempts"
                        is MenuFetch.Success -> error("unreachable — guarded above")
                    },
            )
        }
        val stops = fetch.menu
        val ctx = fetcher.fetchItineraryContext(anchor, withNearPin)

        // S91 — dedup against the menu, then S98's hold-back, EXACTLY as `GameSession` does. S111
        // originally fed every deduped pin here, which handed this arm the three most famous pins
        // the Android arm withholds for its clues — in the primacy slots, the strongest naming lever
        // the message has. The two arms exist to be compared, so they are fed by one function.
        val ranked = ctx.nearPins.withoutMenuDuplicates(stops)
        val (pins, cluePins) = splitOpenerPins(ranked)

        val sys = BonsaiPrompts.OPENER_SYSTEM_V11
        val angle = BonsaiPrompts.OpenerAngle.WEATHER_V11
        val user = buildItineraryUserMessage(
            menu = stops,
            placeContext = ctx.placeContext,
            live = ctx.live,
            task = angle.task,
            nearPins = pins,
        )
        // The ~tokens figure is chars/4 — a rough industry estimate, NOT a tokeniser count, and
        // labelled so nobody reads it as one. It is here because S111 discovered Apple's window is
        // 4,096 tokens the hard way, and an anchor's prompt size is the one input that decides
        // whether this arm can run at all. York came out at 8,777 chars ~= 2,200 tokens.
        val approxTokens = (sys.length + user.length) / 4
        Log.i(
            TAG,
            "Prompt built: system ${sys.length} chars, user ${user.length} chars, " +
                "~$approxTokens tokens (chars/4), ${stops.size} stops, ${pins.size} pins",
        )

        val seed = Random.nextInt(0, 900_000)
        val r = narrator.opener(sys, user, seed)
        val fingerprint = textFingerprint(r.text)
        Log.i(
            TAG,
            "Generated ${r.text.length} chars in ${r.durationMs} ms on ${narrator.backend} " +
                "[$fingerprint]",
        )

        return OpenerSliceResult(
            anchorLabel = anchor.label,
            country = ctx.placeContext.country,
            stops = stops.size,
            pins = pins.size,
            reservedPins = cluePins.size,
            systemChars = sys.length,
            userChars = user.length,
            text = r.text,
            durationMs = r.durationMs,
            textHash = fingerprint,
            backend = narrator.backend,
            modelName = narrator.modelName,
        )
    }

    private companion object {
        const val TAG = "OpenerSlice"
    }
}

/**
 * What one slice run produced, plus enough about the INPUT to tell a thin generation from a thin
 * feed — [stops] and [pins] are here for exactly that reason.
 */
data class OpenerSliceResult(
    val anchorLabel: String,
    val country: String?,
    val stops: Int,
    /** Pins the OPENER was fed, after the S98 hold-back — not the number fetched. */
    val pins: Int,
    /** Pins held back for the clue ladder. Recorded so the split is visible, never inferred. */
    val reservedPins: Int,
    val systemChars: Int,
    val userChars: Int,
    val text: String,
    val durationMs: Long,
    /**
     * FNV-1a 64 of [text], 16 hex digits. Two runs of the same prompt sharing a fingerprint is
     * greedy reproduction MEASURED; equal [text] length is not evidence of it, which is what this
     * field exists to stop anyone concluding.
     */
    val textHash: String,
    val backend: String,
    val modelName: String,
)

/** The fetch failed, not the model. Kept distinct so a front-end cannot report one as the other. */
class OpenerSliceFailure(message: String) : Exception(message)
