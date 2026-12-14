package uk.co.zlurgg.game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import uk.co.zlurgg.game.agentic.AgenticRecord
import uk.co.zlurgg.harness.FeedArm
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.PinFraming
import uk.co.zlurgg.harness.PinPlacement
import uk.co.zlurgg.harness.SampleError
import uk.co.zlurgg.narrator.BonsaiPrompts

/**
 * S80 — the opener's record, moved out of the deleted E2B harness and slimmed to what the Bonsai
 * game actually populates.
 *
 * It used to be `TwoStageOpenerCell`, defined by `TwoStageOpenerRunner`: a two-stage planner→writer
 * record whose planner half has been null on the game path since the S46 itinerary pivot, plus
 * `appetite`/`tense`/`person` axes from the E2B rotation experiments and a `scorer` block the game
 * never filled. Carrying always-null fields for stages that no longer exist is the same E2B residue
 * this session removed everywhere else, so they are gone rather than ported.
 *
 * Kept: enough to read an opener back offline — what Pip was given, what every attempt produced, and
 * which one was picked.
 *
 * S81 Phase 1 — `menu`/`pickedItems` are now typed [Listing]s, so a pulled record carries the
 * address / coordinates / hours the model was holding when it wrote. That is what makes the S77
 * fabrication residuals *checkable* offline: an invented address can be compared against the real
 * one instead of just being noticed.
 */
@Serializable
data class OpenerCell(
    @SerialName("anchor_label") val anchorLabel: String,
    @SerialName("jittered_coord") val jitteredCoord: JitteredCoord?,
    val menu: List<Listing>,
    @SerialName("picked_items") val pickedItems: List<Listing>,
    @SerialName("system_instruction") val systemInstruction: String,
    @SerialName("user_message") val userMessage: String?,
    val attempts: List<OpenerAttempt>,
    @SerialName("picked_attempt_index") val pickedAttemptIndex: Int?,
    /**
     * S83 — which menu-line shape fed this run. Recoverable from [userMessage] by inspection, but
     * recorded explicitly because the A/B is two separate pulls of the same ten anchors and the one
     * thing that must never be guessed offline is which arm a record belongs to.
     */
    @SerialName("feed_arm") val feedArm: FeedArm = FeedArm.A_DESCRIPTION,
    /**
     * S88 — the fetched near-pins, best-first, or empty when the arm was off.
     *
     * They are recorded with their category, sitelinks and distance, for the same reason [OpenerCell]
     * keeps `menu` as well as `picked_items`: the read has to be able to ask *what else was there*
     * when a pin lands badly, without re-running the fetch.
     *
     * **S89 — every one of these was fed**, so the count is also the count of pins in the message,
     * which is what separates a no-pin game from a six-pin one in the playtest read. Their
     * descriptions are the redacted ones ([NearPin.redactedFor]) — what the model saw, not what
     * Wikipedia said.
     */
    @SerialName("near_pins") val nearPins: List<NearPin> = emptyList(),
    /**
     * S98 — **the pins held back from this opener for the clues** (`CLUE_RESERVED_PINS`), best-first,
     * disjoint from [nearPins].
     *
     * Recorded because the read cannot otherwise distinguish an anchor that had **no pins at all**
     * from one whose pins **all went to the clues** — both look like `near_pins: []`, and they are
     * opposite findings. The reserve is this session's one change to the opener's feed, and the
     * revert is pre-registered on the opener's naming, so what was taken away has to be on disk
     * beside what was left.
     */
    @SerialName("reserved_pins") val reservedPins: List<NearPin> = emptyList(),
    /**
     * S90 — where those pins sat in the menu. Same reasoning as [feedArm]: the gate is two pulls of
     * the same ten anchors differing in one thing, and the one thing must not be guessed offline.
     */
    @SerialName("pin_placement") val pinPlacement: PinPlacement = PinPlacement.FIRST,
    /**
     * S118 — how the pins were FRAMED, beside where they were placed. A record that does not say
     * which heading produced it cannot be read afterwards, and this arm's whole variable is the
     * heading.
     */
    @SerialName("pin_framing") val pinFraming: PinFraming = PinFraming.STOPS,
    /**
     * S90 — which task variant / rotation cell wrote this one. Recoverable from [userMessage] by
     * inspection, recorded anyway for the same reason as [feedArm]: with a rotating slot, every
     * record in a single batch was written under a *different* instruction, and the read is worthless
     * if that has to be inferred.
     */
    @SerialName("opener_angle") val openerAngle: BonsaiPrompts.OpenerAngle = BonsaiPrompts.OpenerAngle.WEATHER_V11,
    /**
     * S123 — **the opener as the player first reads it**, block characters and all; `null` when the
     * mask was not running. See [uk.co.zlurgg.game.ClueRevealRecord.maskedText] for why the render
     * is recorded rather than recomputed offline.
     *
     * Nothing is resolved at game start, so this is the whole ladder covered — the strictest state
     * the opener is ever in, and it un-covers rung by rung from there. Taken from the DISPLAY copy
     * (`OpenerInfo.text`, capped and emphasis-stripped), never from [attempts], which keep the raw
     * generation every offline counter reads.
     */
    @SerialName("masked_opener_text") val maskedOpenerText: String? = null,
    /**
     * S125 — **what the player was shown when the loop trim fired**, or null when it did not.
     *
     * The raw generation stays in `attempts`, so this is the only place the SERVED string exists once
     * a trim has removed a repeating tail. Null is "the trim changed nothing", which keeps a firing
     * count a one-field read rather than a diff.
     */
    @SerialName("loop_trimmed_opener_text") val loopTrimmedText: String? = null,
    /**
     * S132 — **the fed places this opener NAMED, with their coordinates**: the win discs it adds,
     * from [uk.co.zlurgg.game.landmarksNamedIn], the function the game scores with. The web game has no
     * Kotlin, and re-deriving it offline would be a port of a string rule (`namedInOpener`, with its
     * fold). Null on every record before S132 — *cannot answer*, not *named nothing*.
     */
    @SerialName("named_landmarks") val namedLandmarks: List<Landmark>? = null,
    val error: SampleError? = null,
    /**
     * S179 — **the agentic arm's pass 1, whole** (`agentic-day-probe` §4): the request, every tool call verbatim, the
     * plan, credits, each stop's provenance and fed text, and the clue reserve. Null on every other arm. Pass 2's own
     * prompt is [userMessage]; [menu] stays what the game fetched, and [pickedItems] is what pass 2 was fed.
     */
    val agentic: AgenticRecord? = null,
    /** S188 — the row's search centre (`pin-variety`), recorded on every arm; `arm_rails.pin_centre` says whether it was used. */
    @SerialName("pin_centre") val pinCentre: uk.co.zlurgg.harness.PinCentre? = null,
)

/**
 * One generation attempt for an opener. `text` is null when the attempt threw.
 *
 * S83 — the PREFILL fields ([promptTokens] / [promptMs]) are recorded per attempt, not just decode.
 * Prompt size stopped being free when the feed widened: S82 read 1,401 prompt tokens on an 18-line
 * menu with prefill at ~88% of CPU wall clock. Recording them per attempt (rather than reading the
 * native log) is what lets the cost be attributed to a NAMED anchor and a known menu width, which is
 * the only form in which "what does the tuned feed cost" is answerable.
 */
@Serializable
data class OpenerAttempt(
    val seed: Int,
    val text: String?,
    @SerialName("duration_ms") val durationMs: Long?,
    @SerialName("tokens_per_sec") val tokensPerSec: Double?,
    @SerialName("prompt_tokens") val promptTokens: Int? = null,
    @SerialName("prompt_ms") val promptMs: Double? = null,
    @SerialName("gen_tokens") val genTokens: Int? = null,
    /** S83 — the pick key this attempt scored. Null when the attempt threw. See [OpenerPickScore]. */
    @SerialName("pick_key") val pickKey: OpenerPickScore? = null,
    val error: SampleError? = null,
)

/**
 * S83 — the picker's scoring of one attempt, recorded rather than only logged.
 *
 * These are exactly the axes the read scores on, and every one of them was previously reachable only
 * by scraping logcat. Recording them also settles a correctness question: `leaked` comes from
 * `leaksLocation`, which is fed the country, the P1549 demonyms, the language and the P1705 native
 * label for THIS anchor. Any offline reimplementation would be a second, quietly diverging copy of
 * the game's one hard invariant — so the app reports what it actually decided, and the analysis
 * script stays pure reporting.
 *
 * [leaked] carries WHICH terms tripped it (S82), because `clean = false` alone cannot separate a real
 * bare-name leak from the accepted-by-design flag where a forbidden phrase genuinely appears in the
 * place's own fed material.
 */
@Serializable
data class OpenerPickScore(
    val clean: Boolean,
    @SerialName("ends_clean") val endsClean: Boolean,
    @SerialName("next_day") val nextDay: Boolean,
    val named: Int,
    @SerialName("menu_size") val menuSize: Int,
    val words: Int,
    val leaked: List<String>,
    /**
     * S125 — **does one sentence occur [uk.co.zlurgg.game.OPENER_LOOP_REPEATS]+ times?**
     *
     * Computed since S113 and **serialised only now**, which is why a repetition rate of roughly one
     * opener in ten has sat unreported in the corpus for fourteen sessions: no batch reader could
     * see it (S115 — *a surface no batch reads keeps its defects*). Defaulted so every prior record
     * still deserialises; a `false` on a pre-S125 record means **not recorded**, not *not looping*.
     */
    val looping: Boolean = false,
)
