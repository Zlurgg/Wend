package uk.co.zlurgg.game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import uk.co.zlurgg.harness.DeviceInfo
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.ModelInfo
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * S111 — the game RECORD moved to `commonMain`; the thing that WRITES it did not.
 *
 * These types are pure `@Serializable` data and were the last reason `GameSession` could not be
 * shared: it builds a `GameSessionRecord` as it plays. `SessionRecorder` — which needs a real
 * filesystem — stays in `androidMain` as the Android implementation of [RecordSink].
 */

@Serializable
data class GameSessionRecord(
    @SerialName("session_id") val sessionId: String,
    @SerialName("session_label") val sessionLabel: String,
    @SerialName("started_iso") val startedIso: String,
    @SerialName("ended_iso") val endedIso: String,
    val outcome: GameOutcome,
    val device: DeviceInfo,
    val model: ModelInfo,
    @SerialName("git_commit") val gitCommit: String?,
    /**
     * S112 — **which compensation rails this game ran under.** Defaulted so the whole prior corpus
     * still deserialises, and a missing key reads as [ArmRails.BASELINE], which is what those records
     * in fact ran. Top-level rather than on [OpenerCell] because the rails reach the clue path too.
     */
    @SerialName("arm_rails") val armRails: ArmRails = ArmRails.BASELINE,
    @SerialName("anchor_label") val anchorLabel: String?,
    @SerialName("jittered_coord") val jitteredCoord: JitteredCoord?,
    @SerialName("opener_cell") val openerCell: OpenerCell?,
    /**
     * S94 — the resolved rung chain this game was played against, coarse first.
     *
     * Without it a [GuessRecord]'s `rung_index` is an integer with no referent, and the ladder batch
     * exists precisely to make the descent readable offline. Empty for a record whose game never
     * resolved a chain (an opener-only batch sample, or a pre-S94 record).
     */
    val ladder: List<RungRecord> = emptyList(),
    /** S94 — the country's Wikidata P2046 area, which decided whether [ladder] has a region rung. */
    @SerialName("country_area_km2") val countryAreaKm2: Double? = null,
    /**
     * S96 — true when the answer's own reverse-geocode produced no country, so [ladder] is a bare
     * town rung and the game silently degraded to the pre-S94 three-guess bullseye hunt: no
     * constraint, no reveal-and-advance, no camera.
     *
     * It happened to 1 game in 10 on the S95 batch (Baku) and went unnoticed until the reader printed
     * chain shapes, because degrading *safely* is exactly what makes a failure invisible. Recorded so
     * the residual rate after the zoom-8 fallback is a number rather than something to spot by eye.
     */
    @SerialName("chain_degraded") val chainDegraded: Boolean = false,
    val guesses: List<GuessRecord>,
    /** S95 — pins the map constraint bounced. Not guesses: none of these cost the player anything. */
    @SerialName("pin_refusals") val pinRefusals: List<PinRefusalRecord> = emptyList(),
    @SerialName("clue_reveals") val clueReveals: List<ClueRevealRecord>,
    /**
     * S109 — **the QIDs whose blurred picture the player actually tapped**, in tap order.
     *
     * A game-level list rather than a flag on the clue row, and the reason is the S98 two-writers
     * rule: a clue's row is written the moment it is served, and a tap happens minutes later — so a
     * flag there would mean amending a row that is already on the builder, which is exactly how one
     * clue ends up counted twice. Joined to [clueReveals] by `image_qid`.
     *
     * **Empty is honest in a batch and ambiguous in a game**: a clue-only or ladder batch has no
     * player, so nothing can be tapped and this is empty by construction. In a played game empty
     * means the blurred state was never worth a tap, which is one of the two things the UI read row
     * asks.
     */
    @SerialName("image_reveals") val imageReveals: List<String> = emptyList(),
)

/**
 * S94 — one rung of the chain, as played. [servesClues] is false for every rung above the town until
 * S97 builds the upper rungs' material, so a batch read can tell an arrow-only rung from a silent one.
 */
@Serializable
data class RungRecord(
    val kind: String,
    val name: String,
    @SerialName("serves_clues") val servesClues: Boolean = false,
    /**
     * S95 — the value a guess is COMPARED against at this rung ([Rung.matchKey]); never displayed.
     *
     * Recorded because the S94 wrong-country finding could not be read off a record: a reader could
     * see that a guess landed in Poland but had nothing to compare it to, so "was this pin even in
     * the answer's country" had to be worked out by hand, place by place. With the country rung's
     * match key on disk, `read_ladder.py` computes it.
     */
    @SerialName("match_key") val matchKey: String? = null,
    /**
     * S96 — **what the camera was actually given for this rung**, and the reason it is on disk at all.
     *
     * S95 built fit-on-advance and then could not read whether it worked: `pin_refusals` proved the
     * *rule* fired 39 times, and nothing anywhere proved the map ever moved. The rule and the camera
     * take their inputs from different places — the rule from the geocode's country match, the camera
     * from a centroid and a box — so the rule firing says nothing about the camera having anything
     * to point at. A null [centreLat] means that rung was un-frameable and the board stayed on the
     * globe; a null [frame] with a centre present is the centre-only degrade, panned but not zoomed.
     * Both are now facts a batch reports rather than ones a human has to watch for.
     */
    @SerialName("centre_lat") val centreLat: Double? = null,
    @SerialName("centre_lng") val centreLng: Double? = null,
    /** The unit's own width in km — the script's scale, and the camera's fallback size. */
    @SerialName("span_km") val spanKm: Double? = null,
    /** The box the camera fitted: the unit's real extent, or a square around its centroid. */
    val frame: FrameRecord? = null,
)

/**
 * S96 — the box handed to the camera, and whether it is the unit's own extent.
 *
 * [wholeUnit] false means the unit's bounding box was an antimeridian artefact (the USA and France
 * both report −180…+180) and the camera fitted a square around the centroid instead — so the player
 * saw the bulk of the country rather than all of it. Worth distinguishing on disk: it is the one case
 * where the frame does not do what it says.
 */
@Serializable
data class FrameRecord(
    val south: Double,
    val north: Double,
    val west: Double,
    val east: Double,
    @SerialName("whole_unit") val wholeUnit: Boolean,
)

@Serializable
data class GuessRecord(
    val text: String,
    @SerialName("submitted_iso") val submittedIso: String,
    val matched: Boolean,
    /**
     * S116 — **the named place that won this guess**, when the answer's own disc did not.
     *
     * Null on every other guess, so a non-null value IS the union rule firing and a batch can count
     * it without re-deriving anything. Without it the row is unreadable: [matched] is true while the
     * distance in [text] is well outside the bullseye, which reads as a scoring bug rather than as
     * the rule working. *A fix nobody can compute is not a fix* (S98/S101).
     */
    @SerialName("landmark_name") val landmarkName: String? = null,
    /** S116 — how far the pin was from [landmarkName], in km. Null whenever that is. */
    @SerialName("landmark_km") val landmarkKm: Double? = null,
    // S68 — the win phase, previously invisible offline (`matched` = the 25 km bullseye ONLY, so a
    // right-country guess and Pip's warmth line were unrecorded). Populated for map-pin guesses
    // (commitGuess) once the async reverse-geocode resolves; null on the legacy text path
    // (submitGuess) and on any guess whose geocode failed.
    //
    // S94 — the LADDER's fields replace `reached_win` / `country_won`, which encoded a two-level
    // country/giant-region win that no longer exists. Without these a playtest record cannot answer
    // the question the playtest exists to ask — *does the ladder read as progress* — because a guess
    // and the rung it was spent at would be unrelatable offline.
    /** Which rung the player was standing on when this guess was committed ([RungKind]). */
    val rung: String? = null,
    @SerialName("rung_index") val rungIndex: Int? = null,
    // ── S95 — the counter/description split, made readable offline ────────────────────────────────
    // [rung]/[rungIndex] are the player's position and are MONOTONIC. [failureAltitude] is where THIS
    // guess went wrong, and it can be coarser: a pin in the wrong country while the player stands on
    // the town rung. S94 drove the verdict off the former and told a pin in Poland it was "still in
    // the right place"; both are recorded now precisely so that divergence is visible in a batch read
    // rather than being something a human has to notice.
    /** The index of the coarsest rung THIS guess got wrong ([uk.co.zlurgg.game.failureAltitude]). */
    @SerialName("failure_altitude") val failureAltitude: Int? = null,
    /** The rung the verdict's wording and the band's scale were measured at — `chain[failureAltitude]`. */
    @SerialName("verdict_rung") val verdictRung: String? = null,
    /** Guesses spent at that rung AFTER this one — 0 when this guess advanced the ladder. */
    @SerialName("guesses_at_rung") val guessesAtRung: Int? = null,
    /** The rung this guess EARNED, or null when it did not advance the ladder. */
    @SerialName("advanced_to_rung") val advancedToRung: Int? = null,
    /** The game's cumulative win state after this guess (the town rung, reached by guessing). */
    @SerialName("win_reached") val winReached: Boolean? = null,
    @SerialName("guess_label") val guessLabel: String? = null,
    /**
     * S100 — **why the guess bubble said "📍 Here?"**, which a batch could not compute.
     *
     * The code makes a three-way split and the record collapsed it to a single null [guessLabel]:
     * `null` here is *the lookup itself failed* (timeout, 429, no network); `false` is Nominatim
     * answering and there being **nothing at that point** ([uk.co.zlurgg.harness.GeoLookup.UNRESOLVED]
     * — 42% of scripted pins land in open water); `true` with a null label cannot happen today and
     * would mean a resolved lookup with no display name. Two of those are normal and one is a defect,
     * and they were indistinguishable offline.
     */
    @SerialName("geocode_resolved") val geocodeResolved: Boolean? = null,
    @SerialName("guess_country_code") val guessCountryCode: String? = null,
    @SerialName("guess_region") val guessRegion: String? = null,
    // Pip's voiced verdict/warmth line for this guess (the exact text shown in the thread). Doubles as the
    // S69 hint-probe capture point — when a responsive hint is added, it lands in this same line.
    val verdict: String? = null,
)

/**
 * S95 — a pin the map constraint REFUSED: outside a unit the player had already established, so it was
 * bounced rather than scored ([outsideEstablishedUnit]).
 *
 * Recorded separately from [GuessRecord] because it is not a guess — no distance, no band, no guess
 * spent. Kept at all because "how often does the constraint fire, and on what" is the whole question
 * the first constrained batch has to answer, and a refusal that left no trace would make the answer
 * "never" whether or not that was true.
 */
@Serializable
data class PinRefusalRecord(
    /** The rung whose unit the pin fell outside ([RungKind]). */
    val rung: String,
    @SerialName("guess_label") val guessLabel: String? = null,
    @SerialName("refused_iso") val refusedIso: String,
)

/**
 * S127 — **what one clue attempt actually did**, one entry per attempt, in the order they ran.
 *
 * Until this session a throw, an empty completion and a completion that normalised away were the
 * same `null` at one `catch` in [uk.co.zlurgg.game.GameSession.generateRungClue], and the drop row
 * said *"every attempt came back blank"* — which was never a measured reason, only the `else` of
 * *did anything leak*. A guardrail refusal, a context-window error and an empty completion were one
 * row on disk, so *is it the guardrail?* could not be asked at all — and S123 has already caught this
 * model's guardrail shipping as the persona (*"I'm just a bot"*, 4 of 48), which makes the question
 * live rather than hypothetical.
 *
 * **Per attempt, not last-writer-wins**, because the collapse ran in both directions. `lastLeaked`
 * was assigned only on a non-blank attempt, so an attempt that leaked followed by one that came back
 * blank was written down as *"every attempt leaked"* and the blank one vanished. A single summary
 * variable cannot describe a mixed pair; a list can, and [note] is derived from it rather than from
 * whichever attempt happened to write last.
 */
@Serializable
data class ClueAttempt(
    val outcome: ClueAttemptOutcome,
    /**
     * What distinguishes this attempt from another with the same [outcome], and nothing more: the
     * throwable's type and message on [ClueAttemptOutcome.THREW] — **the field that answers whether
     * a drop was a refusal, a context-window error or something else** — the naming score on
     * [ClueAttemptOutcome.NAMED_NOTHING], the raw length on [ClueAttemptOutcome.BLANK_AFTER_TRIM].
     *
     * Null where the outcome says everything there is to say ([ClueAttemptOutcome.RETURNED_EMPTY],
     * [ClueAttemptOutcome.SERVED]), and on [ClueAttemptOutcome.LEAKED], whose terms are [terms].
     */
    val detail: String? = null,
    /**
     * S127 — the terms the leak rail flagged, on [ClueAttemptOutcome.LEAKED]. Empty on every other
     * outcome.
     *
     * **A list, never a joined string.** The first draft of this packed them into [detail] with
     * `joinToString()` and split them back out on `", "` — which is the separator *and* a substring
     * of `Washington, D.C.`, the exact anchor whose drop row made S97 record the terms in the first
     * place. A field that corrupts the one case it was built for is worse than not having it.
     */
    val terms: List<String> = emptyList(),
)

/**
 * S127 — the six states one clue attempt can end in. **The first three are the split this session
 * exists to make**; the last three were already distinguishable and are here so one field describes
 * the whole loop rather than only its failures.
 */
@Serializable
enum class ClueAttemptOutcome {
    /** The narrator call threw. [ClueAttempt.detail] carries the type and message. */
    THREW,

    /** The call returned, and its text was blank before we touched it. An empty completion. */
    RETURNED_EMPTY,

    /**
     * The call returned text, and `stripMarkdownEmphasis` + `trimToLastSentence` left nothing.
     *
     * Distinct from [RETURNED_EMPTY] because the fix is ours, not the model's: a completion with no
     * sentence end in it is a decoder or a cap problem that our own normaliser then erases, and the
     * two would be indistinguishable if both were called *blank*.
     */
    BLANK_AFTER_TRIM,

    /** The leak rail flagged it. [ClueAttempt.detail] carries the terms. */
    LEAKED,

    /**
     * It named none of what it was fed (`MIN_CLUE_NAMED`), at the one rung that gate applies to.
     *
     * **Ranked below [LEAKED]**, matching the gate itself: an attempt that both leaked and named
     * nothing is refused for the leak, which is the hard invariant, and recording it as the softer
     * failure would make the leak invisible on a row that had one.
     */
    NAMED_NOTHING,

    /** It cleared both gates and is the clue the player got. At most one per row, and it is last. */
    SERVED,
}

/**
 * S94 — one clue the ladder served. S97 gave it something to say.
 *
 * **Everything below [anchorLeak] is S97, and the first field is the one that mattered.** Until this
 * session the clue was a hardcoded stub, so a record needed only to prove that *a* clue fired; from
 * S97 the clue is the session's whole deliverable and the record carried **no text at all**, which
 * would have made the human read — the read that IS the verdict here
 * ([[feedback-good-clue-not-no-defects]]) — impossible offline.
 *
 * A row with [served] false is a clue that was ATTEMPTED and not delivered: no material left in the
 * pool, or every attempt leaked. It is written deliberately rather than logged, because a surface
 * that silently serves nothing looks identical on disk to one that was never asked
 * — the S96b lesson about a reader answering the wrong question.
 */
@Serializable
data class ClueRevealRecord(
    // S94 — `lens` → `rung`. The E2B attention-domain axis was deleted with the lens machinery
    // (decision #9); a clue is identified by the ALTITUDE it was served at, which is the axis the
    // ladder rotates on. "PHOTO" is still the postcard's value.
    val rung: String,
    @SerialName("revealed_iso") val revealedIso: String,
    /**
     * The blunt token scan ([detectAnchorLeak]), recorded and never acted on since S38.
     *
     * Kept alongside S97's [leaked] rather than replaced by it, because they answer different
     * questions: this one counts the anchor's raw tokens anywhere in the text, [leaked] is the
     * rung-scoped policy check the generation gate actually refused on, with handed names stripped
     * first. One of them is a measurement and the other is a rule; collapsing them would lose which.
     */
    @SerialName("anchor_leak") val anchorLeak: Boolean,
    /** S97 — false when a clue was attempted and nothing was delivered; see [note]. */
    val served: Boolean = true,
    /** S97 — the clue as it was GENERATED. THE field the human read needs, and every counter's input. */
    val text: String? = null,
    /**
     * S123 — **the clue as it was RENDERED**, block characters and all.
     *
     * `null` when the mask was not running on this game, and on a row that was never served — there
     * is no display copy of something nobody was shown, and a field named for what the player saw
     * must not claim a render that never happened (S110/S119).
     *
     * **Why it is on disk rather than recomputed.** *Nothing records a display-only transform*
     * (S115 → S122): [text] holds `Canberra` where the screen held `███`, so *"did a term print in
     * the clear"* — the highest-value observation a mask playtest can produce — was unanswerable
     * from a pulled record. It cannot be derived offline either, because
     * [uk.co.zlurgg.harness.forbiddenPhrases] is Kotlin policy and `read_ladder.py` is not.
     *
     * **It is the snapshot at SERVE time**, which is the most-covered state this text was ever in.
     * The thread un-covers as rungs fall, so a term blocked here is *by design* in the clear later;
     * a reader asking what a finished thread looked like must not read this as the final render.
     */
    @SerialName("masked_text") val maskedText: String? = null,
    /** S97 — the names fed to this generation, in the order fed: the pool, after every subtraction. */
    @SerialName("fed_items") val fedItems: List<String> = emptyList(),
    /**
     * S101 — the user message verbatim. See [uk.co.zlurgg.game.ClueGeneration.fedSlice].
     *
     * Null on every pre-S101 record, which is why `read_ladder.py` must treat it as *"this record
     * cannot answer the question"* rather than as an empty feed — the S95 rule about refusing to
     * answer on unreadable data rather than reporting a clean "none".
     */
    @SerialName("fed_slice") val fedSlice: String? = null,
    /**
     * S101 — the rotation's two facts. Null at TOWN (no rotation) and on every pre-S101 record, so a
     * reader must treat null as *"this record cannot answer"* rather than as "did not rotate".
     */
    @SerialName("lead_section") val leadSection: String? = null,
    @SerialName("slice_window") val sliceWindow: Int? = null,
    /**
     * S103 — the rung's own typed leak terms (its capital, its unshared currency), which S102 fetched,
     * excised and forbade **without recording**. See [uk.co.zlurgg.game.ClueGeneration.typedForbidden]:
     * null at TOWN and on every pre-S103 record, empty where the widening found nothing.
     */
    @SerialName("typed_forbidden") val typedForbidden: List<String>? = null,
    /** S97 — terms the rung-scoped leak rail flagged in Pip's own voice, handed names stripped. */
    val leaked: List<String> = emptyList(),
    /** S97 — how many of [fedItems] the clue named. The grounding gate's own count. */
    val named: Int? = null,
    /** S97 — generations spent (1 normally; 2 when the gate retried). Never best-of-N. */
    val attempts: Int? = null,
    @SerialName("duration_ms") val durationMs: Long? = null,
    /**
     * S98 — **what the PLAYER waited**, which [durationMs] never was.
     *
     * `duration_ms` is what the generation cost; this is how long the Commit button was held between
     * the clue becoming due and it landing in the thread. They were the same number under S97's
     * pass-through (median 33 s) and come apart under pre-generation, where the common case is ~0.
     * The pre-registered S98 read asks for this one.
     */
    @SerialName("wait_ms") val waitMs: Long? = null,
    /** S98 — generated by the background prefetch rather than inline. Null on pre-S98 records. */
    val pregenerated: Boolean? = null,
    /**
     * S108 — **which clue at this rung this was**, zero-based, at the moment it was served.
     *
     * The placement row. *"Which rung did it fire on, and had that rung anything else to say?"* is
     * this index joined against whether a text row exists at the same rung — and neither half can be
     * recovered from [revealedIso], because the queue can deliver two clues in the same second.
     * Null in a clue-only batch, where nothing is served to anybody and there is no index to report.
     */
    @SerialName("clue_index") val clueIndex: Int? = null,
    /**
     * S108 — **the unit channel's four facts.** Null on a text clue and on the town's postcard, which
     * is what lets a reader tell the three producers of a row at one rung apart.
     *
     * [imageProperty] is the degrade firing (`P41` → `P94` → `P237`) and [imageCandidates] is the
     * pick's own confidence — 1 means the rank + historical filter left exactly one current value,
     * more than 1 means it chose arbitrarily among several. Both exist because *did the pick work* is
     * not answerable from a URL: the same reason [typedForbidden] had to be added at S103, and the
     * fourth time this arc has learned that a fix nobody can compute is not a fix.
     *
     * [imageFile] **names the answer** — *Flag of Iowa.svg* — and is on disk for exactly one reason:
     * a read that cannot say *which* flag cannot check the pick. It reaches no prompt and no screen.
     */
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("image_file") val imageFile: String? = null,
    @SerialName("image_property") val imageProperty: String? = null,
    @SerialName("image_qid") val imageQid: String? = null,
    @SerialName("image_candidates") val imageCandidates: Int? = null,
    /**
     * S109 — **the TOWN channel's three extra facts**, null on a unit image and on a text clue.
     *
     * The five fields above are shared with S108's unit channel because they mean the same thing in
     * both — a file, an entity, a property, a pick width. These do not exist there: a unit image is
     * *of the unit*, full stop, while a town image is of **one fed item among several**, and the
     * whole design question was which one.
     *
     * [imageItem] is which item, and it **names a venue in the answer's own town**, so it is on disk
     * for the same single reason [imageFile] is: a read that cannot say which item cannot check the
     * key. It reaches no prompt and no screen.
     *
     * [imageSource] is `pin` or `listing` — the read's *which source answered* row, predicted 28% /
     * 24%. A listing's id is [uk.co.zlurgg.harness.Listing.wikidata], fetched and recorded since S81
     * and read by nothing until this session, and it is a quarter of the supply.
     *
     * [imageNamed] is the keying rule's own branch: **true** = the clue named this item (case A),
     * **false** = the clue named nothing and this is what it was fed (case B). It separates *the
     * picture is provably the sentence's subject* from *no mismatch is possible* — the two halves of
     * the 59% that a coverage count alone would fold together. `image_property` is `P18` here and
     * `P41`/`P94`/`P158` there, so the two channels stay separable even on a row that predates these
     * fields.
     */
    @SerialName("image_item") val imageItem: String? = null,
    @SerialName("image_source") val imageSource: String? = null,
    @SerialName("image_named") val imageNamed: Boolean? = null,
    /**
     * S109 — the **blurred** url, which is what the bubble actually rendered first. `image_url` is
     * the sharp one the tap fetches. Both, because *"did the blurred state read as a clue"* is a
     * pre-registered read row and a record holding only the sharp bytes cannot say what was shown.
     */
    @SerialName("image_blur_url") val imageBlurUrl: String? = null,
    /**
     * S97 — why nothing was served, when [served] is false.
     *
     * S127 — **derived from [attemptOutcomes]**, so it describes every attempt rather than whichever
     * one wrote to a summary variable last. Deliberately low-cardinality: `read_ladder.py` groups
     * drops with `Counter(note)`, and folding a throwable's message in here would turn every drop
     * into its own bucket. The message rides on [attemptOutcomes] instead.
     */
    val note: String? = null,
    /**
     * S127 — **the per-attempt outcome log**; see [ClueAttempt].
     *
     * On a **drop** it is the reason, split three ways at the boundary that used to destroy it. On a
     * **served** row it is the retry's own history, which was previously an [attempts] count with no
     * account of what the discarded attempt did — the join S126 had to make offline to find that a
     * retried clue is 3× as likely to be thin.
     *
     * **Null means the question cannot be answered from this record**, not that nothing happened:
     * every row written before this session, and a `pool empty` drop, which never reaches the
     * generation loop and so has no attempt to describe. The same null-vs-empty distinction
     * [typedForbidden] and [named] already carry.
     */
    @SerialName("attempt_outcomes") val attemptOutcomes: List<ClueAttempt>? = null,
    /**
     * S132 — the fed places this clue's text NAMED, as the opener's `named_landmarks`: revealing the
     * clue adds these to the win region ([GameSession]'s `namedLandmarks`). On served AND unserved
     * rows, because the web game serves both. Null before S132 and on rows with no text.
     */
    @SerialName("named_landmarks") val namedLandmarks: List<Landmark>? = null,
)

@Serializable
enum class GameOutcome {
    GUESSED_CORRECTLY,
    GAVE_UP,
    // Session 63 — best-of-3: the player committed all three guesses without a bullseye, so the game
    // revealed. Distinct from GAVE_UP ("Show me" before using every guess) for an honest playtest read.
    OUT_OF_GUESSES,
    ANCHOR_LEAK_END,
    ABANDONED_PRE_OPENER,
    // Session 46 — a headless baseline sample: opener + all clues generated + recorded, no guessing.
    // Produced by GameSession.runBatch so a batch of random places can be read for a baseline.
    BATCH_SAMPLE,

    /**
     * S100 — **the CLUE-ONLY sample: the upper rungs' clues and nothing else.** No opener, no town
     * clues, no guessing (`GameSession.runClueOnlyBatch`).
     *
     * A distinct outcome rather than [BATCH_SAMPLE] because the two have different *denominators* and
     * a reader that could not tell them apart would divide by the wrong one — the S98 rule about an
     * architecture moving what gets counted. A `BATCH_SAMPLE` record has an opener and no ladder; this
     * one has a ladder and no opener, so `opener_cell` is null and `guesses` is empty **by design**,
     * not because a game failed early.
     */
    CLUE_ONLY_SAMPLE,
}

/**
 * Where a finished game goes. The engine builds the record; the platform decides what "write" means.
 *
 * S111 — the third of the seams that let `GameSession` move. It is deliberately narrow: the engine
 * only ever needed to persist a finished record and to stash one dev-harness blob, so those are the
 * only two things on it. An iOS implementation is free to be a no-op until something on iOS needs
 * to record, which is what `GameSession(recorder = null)` already means today.
 */
interface RecordSink {

    /** Persist a finished game. Returns a human-readable location, or null if the write failed. */
    fun write(record: GameSessionRecord): String?

    /** Stash a named blob (the captured A/B anchor list). Returns false if it could not be written. */
    fun writeBlob(name: String, text: String): Boolean

    /** Read back a blob written by [writeBlob], or null if absent/unreadable. */
    fun readBlob(name: String): String?
}

// ── the clock ────────────────────────────────────────────────────────────────────────────────────
//
// S111 — was `SimpleDateFormat` pinned to UTC, which is JVM-only. `kotlin.time.Clock` is in the 2.4
// stdlib, so this needs no `expect/actual` and no date library: `Instant.toString()` is ISO-8601 in
// UTC by definition, and both formats this file wants are substrings of it.
//
// Cross-checked against the JVM formatters they replace, in `androidHostTest`.

@OptIn(ExperimentalTime::class)
internal fun nowEpochMillis(): Long = Clock.System.now().toEpochMilliseconds()

@OptIn(ExperimentalTime::class)
private fun isoUtcSeconds(epochMillis: Long): String {
    // "2026-09-03T12:13:27.123456Z" or "2026-09-03T12:13:27Z" -> "2026-09-03T12:13:27Z".
    // Truncation, never rounding, which is what SimpleDateFormat's second-precision pattern did.
    val raw = kotlin.time.Instant.fromEpochMilliseconds(epochMillis).toString()
    return raw.substringBefore('.').removeSuffix("Z") + "Z"
}

/** `2026-09-03T12:13:27Z` — UTC, second precision, exactly the shape every record field carries. */
fun isoNow(): String = isoUtcSeconds(nowEpochMillis())

/**
 * `game-20260903-121327-blackpool` — the record's filename and its id.
 *
 * [nowMillis] is a parameter so the id is testable without a clock; it was `now: Date = Date()`.
 */
fun newSessionId(nowMillis: Long = nowEpochMillis(), anchorLabel: String? = null): String {
    val iso = isoUtcSeconds(nowMillis)
    val ts = iso.substring(0, 10).replace("-", "") + "-" + iso.substring(11, 19).replace(":", "")
    val slug = anchorLabel?.lowercase()
        ?.replace(Regex("[^a-z0-9]+"), "-")
        ?.trim('-')
        ?.takeIf { it.isNotEmpty() }
    return if (slug != null) "game-$ts-$slug" else "game-$ts"
}
