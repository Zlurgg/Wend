package uk.co.zlurgg.game

import uk.co.zlurgg.harness.ItemImage
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.PlaceContext
import uk.co.zlurgg.harness.PostcardImage
import uk.co.zlurgg.harness.UnitImage
import uk.co.zlurgg.harness.UpperRungMaterial

/**
 * Single-source-of-truth state for the guess game, exposed by [GameSession] as a
 * StateFlow. Mutable fields are recomposed via `.copy()`; never mutate in place.
 *
 * Two fields carry information the UI must NOT render in [Phase.ASKING]:
 *  - [opener]`.anchorLabel` is the secret — shown only on reveal.
 *  - [queuedClues] is buffer state; render only [revealedClues].
 *
 * S94 — the flat "three guesses, then reveal" is replaced by the LADDER ([chain]). Guesses are spent
 * against **the rung you are on**, not the game, and a rung you clear resets the count. See [Ladder].
 */
data class GameState(
    val phase: Phase,
    val loadingDetail: String? = null,
    val opener: OpenerInfo? = null,
    val revealedClues: List<RevealedClue> = emptyList(),
    val queuedClues: List<RevealedClue> = emptyList(),
    /**
     * S99 — the rungs the prefetch has FINISHED, so a wait can end without joining the whole job.
     *
     * S98 removed a plain `job.join()` for exactly this reason — *"a player who needs one clue would
     * wait for three"* — and a second serving rung reintroduced the same shape one level up: waiting
     * for "a clue at MY rung" has only two exits, one of which is the entire prefetch. A player at the
     * town rung would then wait out the country's generation, and a rung whose pool was empty would
     * wait out everything to be told nothing. This is the third exit.
     */
    val cluePrefetchDone: Set<RungKind> = emptySet(),
    val guesses: List<String> = emptyList(),
    val clueRequested: Boolean = false,
    // S62 — the ordered conversation log the chat thread renders from. `revealedClues` and `guesses`
    // are two parallel append-only lists, so they can't reconstruct the interleave order (clue, guess,
    // clue, guess…); [timeline] records each reveal/guess in the order it happened. The opener is NOT
    // logged (it's always first, drawn from [opener]); the "📍 Here?" player bubble is synthesized from
    // each [TimelineEvent.GuessScored].
    val timeline: List<TimelineEvent> = emptyList(),
    // S59 — the map-pin guess mechanic. [guessPin] is where the user last dropped a pin; S63 makes
    // placing SILENT (no scoring until Commit), so this is the placed-but-uncommitted pin. [guessResult]
    // is the scored verdict (Haversine + band) of the last COMMITTED guess. Both null until the user
    // interacts. The answer coord is opener.jitteredCoord — hidden until REVEALED.
    val guessPin: LatLng? = null,
    val guessResult: GuessResult? = null,
    // S63 — [committedPin] is the pin of the most recent committed guess, so the Commit button can
    // require the pin to have MOVED before spending another guess.
    val committedPin: LatLng? = null,
    /**
     * S95 — a committed pin whose reverse-geocode is in flight, before we know whether the map
     * constraint will accept it ([outsideEstablishedUnit]).
     *
     * A short window (~1 s of Nominatim) that exists because a refused pin must leave no trace — no
     * bubble, no distance, no band — so nothing can be written down until the answer comes back. It
     * only holds the Commit button; there is no bubble to suppress yet.
     */
    val guessChecking: Boolean = false,
    // ── S94, the ladder ──────────────────────────────────────────────────────────────────────────
    /**
     * The resolved rung chain, coarse → fine ([buildChain]). Empty until the answer's reverse-geocode
     * lands — it is kicked off the moment the opener resolves, and lazily awaited at the first commit
     * if the player beats it. A game whose geocode fails entirely still gets a one-rung TOWN chain, so
     * this is empty only in the window before the first guess resolves.
     */
    val chain: List<Rung> = emptyList(),
    /**
     * S100 — **the fetched material for each upper rung**, once per game.
     *
     * A key with a **null value** is a rung that was looked up and has nothing usable — no article, a
     * disambiguation page, or an article under the character floor — and that is the arrow-only
     * degrade. A key that is **absent** is a rung not looked up yet, which is a different state and
     * must not be read as the same one: the first means "stay silent", the second means "wait".
     * ([GameSession.rungHasMaterial] is where the two diverge, and collapsing them would either stall
     * a player on a rung that will never speak or silence one that was about to.)
     *
     * The town rung never appears here — its material is the opener's own menu and pins.
     */
    val rungMaterial: Map<RungKind, UpperRungMaterial?> = emptyMap(),
    /**
     * S108 — **the unit image for each upper rung**, on the same absent-vs-null-value contract as
     * [rungMaterial]: absent means *not looked up yet, wait*, a null value means *looked up and there
     * is none*.
     *
     * A **separate map**, not a field on [UpperRungMaterial], and that is the whole design of the
     * channel. A rung whose article is under `MIN_RUNG_SOURCE_CHARS` has **no material at all** — it
     * is the arrow-only degrade, the case this channel was proposed for — so an image hung off the
     * material would be unreachable in exactly the games it is most wanted. The two are fetched
     * together where both exist and independently where only one does.
     *
     * The town rung never appears here: a flag is a fact about a unit, and the town is the answer.
     */
    val rungImage: Map<RungKind, UnitImage?> = emptyMap(),
    /** Which rung the player is on. Monotonic — a later wrong-country guess never demotes you. */
    val rungIndex: Int = 0,
    /** Guesses spent at [rungIndex]. Resets to zero on every advance, earned or revealed. */
    val guessesAtRung: Int = 0,
    /** Clues served at [rungIndex], capped at [GUESSES_PER_RUNG]. Resets with the rung. */
    val cluesAtRung: Int = 0,
    /**
     * S94 — the WIN, and it is now a position on the ladder: the player reached the town rung by
     * guessing, having cleared every rung above it. Replaces `countryWon`, which had to encode the
     * giant/normal split by hand ([GIANT_COUNTRIES], deleted). Reaching the town rung by
     * reveal-and-advance is NOT a win, which is why this is explicit state rather than
     * `rungIndex == chain.lastIndex`.
     */
    val winReached: Boolean = false,
    /**
     * S94 — this game is being played by the scripted auto-player
     * ([GameSession.runLadderBatch]), not by a person.
     *
     * The game itself is identical — that is the whole point, a batch that took a different code
     * path would not be testing anything. This flag only changes what the SCREEN does around it:
     * the reveal modal is suppressed (ten games would pop ten modals the operator has to dismiss,
     * which turns a headless batch into a manual one) and the batch's progress line stays visible
     * while the game plays underneath it.
     */
    val autoPlaying: Boolean = false,
    /**
     * S122 — **whether the thread COVERS the answer's terms instead of the feed DELETING them.**
     *
     * Carried on the state rather than read from [ArmRails] because [toChatItems] is a pure function
     * of this class and both front-ends call it — a projection that had to be handed the rails would
     * be a second place the policy could be got wrong, and *a second hand-written copy is a second
     * chance to pick the wrong field* (S114).
     *
     * See [uk.co.zlurgg.harness.maskForbidden] for the defect and
     * [uk.co.zlurgg.harness.phrasesHiddenAt] for the reveal schedule.
     */
    val maskHiddenTerms: Boolean = false,
    /** S154 — mirrored from [ArmRails.maskAnswerWords] for the reason [maskHiddenTerms] is. */
    val maskAnswerWords: Boolean = false,
    /**
     * S124 — **whether the guess map draws the great-circle path at the reveal.**
     *
     * Mirrored from [ArmRails.guessPathLine] onto the state for the same reason [maskHiddenTerms]
     * is: both front-ends read it, and [guessPathSegments] is a pure function of what the map is
     * already showing. A view that had to be handed the rails would be a second place the policy
     * could be got wrong.
     */
    val guessPathLine: Boolean = false,
    /**
     * S124 — **whether "Ask Pip for a clue" can be pressed**, spending the rung's clue budget.
     *
     * Mirrored from [ArmRails.clueOnDemand]. It changes [clueAvailable] and nothing else; see that
     * property for the gate and the arm's doc for what the button has been doing until now (nothing
     * — the condition could never be true).
     */
    val clueOnDemand: Boolean = false,
    // S62 — the CLOSEST (min-distance) scored guess of the round, kept alongside [guessResult] (the LAST
    // one). The reveal screen shows "your closest guess" and previously read guessResult — which is the
    // last pin, not the best (GameScreen bug). Live thread verdicts still use guessResult (the last).
    val bestGuessResult: GuessResult? = null,
    val correctGuess: Boolean = false,
    /**
     * S116 — **HOW the game ended**, null until it has.
     *
     * [correctGuess] answered "was it a win" and nothing answered "why did it stop", so the reveal
     * could not tell a player who CHOSE to stop from one who ran out — and told both of them they
     * had got it. S63's *"a country win counts, even when they revealed via Show me"* is a
     * justification about the first case only: **a justification's scope is part of the rule** (S109).
     *
     * The whole enum rather than a boolean, because the reveal is not the only thing that will want
     * to know, and a second boolean per ending is how three outcomes ended up with two headlines.
     */
    val outcome: GameOutcome? = null,
    val errorKind: ErrorKind? = null,
    val errorDetail: String? = null,
) {
    // S63 — a committed guess whose voiced verdict hasn't landed yet (the model call is in flight). Drives
    // the Commit-button disable + the "Pip is thinking…" bubble. Derived, so no extra field to keep in sync.
    val verdictPending: Boolean
        get() = timeline.any { it is TimelineEvent.GuessScored && it.verdict == null }

    /** The rung the player is on, or null before the chain resolves. */
    val currentRung: Rung? get() = chain.getOrNull(rungIndex)

    /**
     * True when a freshly-placed (moved) pin can still be committed — the Commit button's enable rule.
     *
     * S94 — the cap NO LONGER LIFTS on the win. Under the ladder the town rung is "how close can you
     * get, then end", and conceding the exact town as a realistic win is what kills the unlimited-tap
     * bonus round (design, 2026-08-04: Ouro Preto took 26 taps). Three guesses, every rung, always.
     */
    // S97 — [clueRequested] joins the gate, and it is a correctness fix rather than a nicety. Until
    // this session the clue was a stub, so the flag was true for the length of one `_state.update`;
    // a real generation holds it for ~15 s, and without the gate a player could commit a second
    // guess inside that window. Two concurrent [GameSession.resolveGuess] coroutines would then
    // race on `guessesAtRung` / `rungIndex` — the one thing the verdict's own ~15–35 s window has
    // always been protected from by `verdictPending`.
    val canCommit: Boolean
        get() = guessPin != null && guessPin != committedPin && !verdictPending && !guessChecking &&
            !clueRequested && guessesAtRung < GUESSES_PER_RUNG

    /**
     * S95/S96 — what the map should be framing: the finest unit the player has established, or null
     * while they are still hunting the country and the board is the whole world.
     */
    val boardFrame: MapFrame? get() = establishedFrame(chain, rungIndex)

    /**
     * S106 — **how many pins the map constraint has bounced**, so the board can be put back where the
     * player was told to look.
     *
     * The camera fits the established unit once per rung ([MapPane]'s `LaunchedEffect`) and then
     * deliberately never fights a pan again. The S106 playtest found what that costs: Davenport was
     * reveal-and-advanced to the town rung with *"it was Iowa"*, and the player — who had just said
     * they knew nothing of Iowa — pinned Tennessee, Michigan and Arkansas in sixty seconds, was
     * refused three times, and gave up four seconds later. **They were told the region and still
     * could not find it**, because after the first refusal nothing brought the board back.
     *
     * Counted off the timeline rather than held as its own field: it is already recorded there, and a
     * second copy is a second thing that can drift from the first. It changes exactly once per
     * refusal, which is what makes it usable as a re-fit key.
     */
    val pinRefusals: Int get() = timeline.count { it is TimelineEvent.PinRefused }

    /**
     * S98 — **a clue is waiting AND the rung owes you one**: the "Ask Pip for a clue" enable rule.
     *
     * The second half is new and it is load-bearing. Before pre-generation the queue was empty
     * except in the seconds around a generation, so *"is anything queued"* was an adequate proxy for
     * *"are you owed a clue"*. Now the queue is full from the moment the opener lands, and the old
     * rule would hand a player all three town clues before their first guess — deleting the
     * ladder's own mechanism, which is that a clue is **earned by a failed guess**.
     *
     * `cluesAtRung < guessesAtRung` says exactly that: a guess has been spent at this rung that no
     * clue answered. Under the normal flow [GameSession.serveRungClueIfDue] answers each miss
     * immediately, so the two counters stay level and the button stays dark — which is the behaviour
     * a player saw before this session, and what keeps the two batches comparable.
     *
     * ── S124: AND THAT IS WHY THE BUTTON HAS NEVER ONCE BEEN LIVE ───────────────────────────────
     *
     * The paragraph above describes the intended behaviour and it is also a proof that the affordance
     * is dead: [GameSession.serveRungClueIfDue] answers every miss immediately, so the counters are
     * level at every moment a player could tap, and the label reads "No clue waiting" for the whole
     * game. Neither rule is wrong; together they leave nothing.
     *
     * [clueOnDemand] drops the `guessesAtRung` term and **keeps the [GUESSES_PER_RUNG] ceiling**, so
     * asking spends the rung's clue budget without spending a guess and a rung still deals at most
     * the slices it always dealt. The `queuedClueHere` half is untouched under both rules: an empty
     * pool still darkens the button honestly.
     */
    val clueAvailable: Boolean
        get() = queuedClueHere != null && cluesAtRung < clueCeilingAtRung

    /** How many clues this rung may still serve — see [clueAvailable] and [ArmRails.clueOnDemand]. */
    private val clueCeilingAtRung: Int
        get() = if (clueOnDemand) GUESSES_PER_RUNG else minOf(guessesAtRung, GUESSES_PER_RUNG)

    /**
     * S99 — **the first queued clue that belongs to the rung the player is standing on**, or null.
     *
     * The queue was a flat FIFO and that was safe for exactly as long as one rung served clues. With
     * the COUNTRY rung serving too, a plain `first()` would pop a TOWN clue for a player who has not
     * found the country — and that is a **leak**, not just a non-sequitur: a town clue's forbidden set
     * is computed at the town rung, where [GameSession.forbiddenAtOrBelow] has already freed the
     * country name because the player was told it. Served three rungs early, it can hand over the
     * thing the player is still hunting.
     *
     * Matching on [RevealedClue.rung] rather than on queue position is what makes the pre-generation
     * order irrelevant, which matters because the prefetch generates the country's clues first and the
     * town's after.
     */
    val queuedClueHere: RevealedClue? get() = currentRung?.kind?.let { here ->
        queuedClues.firstOrNull { it.rung == here }
    }

    val guessesRemaining: Int get() = (GUESSES_PER_RUNG - guessesAtRung).coerceAtLeast(0)
}

/**
 * Distinguishes the failure modes the user can actually take a useful action on.
 * [MENU_FETCH_FAILED] = the place data (Wikivoyage, S16 — Overpass is off the game path) didn't
 * load. S40: renamed from OVERPASS_DOWN — the game hasn't used Overpass since S16, and the old
 * "OpenStreetMap busy" copy misdescribed non-network failures (e.g. a transient model-session error
 * surfacing through the distiller). The label is source-agnostic and the copy no longer names a
 * service we don't use.
 */
enum class ErrorKind {
    MENU_FETCH_FAILED,
    AREA_TOO_QUIET,
    MODEL_FAILED,
    UNKNOWN,
}

enum class Phase {
    IDLE,
    LOADING_OPENER,
    ASKING,
    REVEALED,
    ERROR,
    // Session 46 — the headless baseline batch (GameSession.runBatch): generate opener + clues for N
    // random places back-to-back, recording each, then stop. [loadingDetail] carries the progress line.
    BATCH,
    BATCH_DONE,
}

/**
 * Opener + the menus the planner picked and held back. [anchorLabel] is the secret
 * the user is trying to guess; render only when [GameState.phase] is REVEALED.
 */
data class OpenerInfo(
    val text: String,
    val anchorLabel: String,
    // S81 — typed listings, so what Pip was handed keeps its address / coordinates / hours through
    // to the reveal instead of being flattened to a line at the fetch boundary.
    val pickedItems: List<Listing>,
    val reserveMenu: List<Listing>,
    val openerCellId: String,
    val jitteredCoord: JitteredCoord,
    /**
     * S94 carry-in — **the near-pins the model was fed**, deduped against the menu exactly as the
     * message saw them ([NearPin.withoutMenuDuplicates]).
     *
     * They already reached the recorder ([OpenerCell.nearPins]) and died there; nothing in the live
     * game could see them. S93 decided **the pins JOIN the un-named menu items in the clue pool** —
     * a fed landmark is named ~3× as often as an ordinary listing (S88), and each carries the QID
     * that keys an image ([`image-channel`](../../../../../../../docs/plans/image-channel.md)). Taken
     * now, before the clue generation exists, because threading a field through afterwards is the
     * awkward version of the same change.
     *
     * It is also the second half of the viability gate's unit: a pin the opener named is a fed item
     * the opener named ([namedFedItems]).
     */
    val nearPins: List<NearPin> = emptyList(),
    /**
     * S98 — **the pins held back from the opener's feed for the clues** (`CLUE_RESERVED_PINS`).
     *
     * The head of [uk.co.zlurgg.harness.NearPinFetcher]'s sitelink ranking, split off after
     * `withoutMenuDuplicates` and carried in its own field precisely so it **cannot** reach
     * [uk.co.zlurgg.harness.buildItineraryUserMessage] — a reserve that lived in the same list as
     * the fed pins would be one careless call site away from being fed anyway.
     *
     * Disjoint from [nearPins] by construction. Both are counted separately by everything that asks
     * what the opener was given: the viability gate, the pick key and the record.
     */
    val cluePins: List<NearPin> = emptyList(),
    // Session 46 (itinerary spike) — the country/language steering + the postcard image, from
    // WikivoyagePrimaryFetcher.fetchItineraryContext. [image] is shown on the opener + reveal screens.
    // S81 — the three E2B clue-lens channels (`getAround` for TRANSIT, `eateries` for FORAGER,
    // `buildings` for ARCHITECT) are gone; Phase 3's ladder fetches per rung, not from a pre-built
    // reserve.
    val placeContext: PlaceContext = PlaceContext(null, null),
    val image: PostcardImage? = null,
    /**
     * S100 — the Wikivoyage article this game's anchor resolved to, carried through so the upper-rung
     * fetch can walk its `{{IsPartOf}}` chain for a real region title
     * ([uk.co.zlurgg.harness.UpperRungFetcher]). Null when the resolve failed.
     */
    val articleTitle: String? = null,
)

/**
 * One clue in the thread.
 *
 * S62 folded the postcard photo into the clue rotation, and the contract was *"exactly one of
 * [text]/[image] is set"* — a clue was text OR a photo.
 *
 * **S109 breaks that on purpose, and it is the change everything else in the town channel waits on.**
 * A town clue is served **with** the picture of the item it named ([uk.co.zlurgg.harness.ItemImage]),
 * so both fields are set at once. That was a silent word-eater until this session: `toChatItems`
 * branched on `image != null` **first**, so a clue carrying both would have rendered the photograph
 * and **dropped the words** with nothing anywhere reporting it.
 *
 * The three producers are still distinguishable, and the record needs them to be:
 *  - **text only** — every generated clue, at any rung;
 *  - **image only** — S108's unit image ([unitImage]), which speaks where a rung is silent;
 *  - **both** — S109's town image ([itemImage]), which enriches a rung that already spoke.
 *
 * S94 — [rung] replaces the E2B `ClueLens`. The attention-domain axis was deleted with the lens
 * machinery (decision #9); a clue is now identified by the **altitude it was served at**, which is the
 * axis the ladder actually rotates on.
 */
data class RevealedClue(
    val rung: RungKind? = null,
    val text: String? = null,
    val image: PostcardImage? = null,
    /**
     * S108 — **which unit image this is, when the clue IS one.**
     *
     * [image] is what the bubble renders and is a [PostcardImage] so the existing photo path is
     * reused byte-for-byte; this is the provenance beside it — the QID, the property that answered,
     * the Commons filename, and how many statements survived the pick. Null for the town's postcard,
     * which is the other producer of a photo clue and has none of those facts.
     *
     * It exists because *did the pick work* is not answerable from a URL on disk: `P41` versus `P94`
     * is the degrade firing, and `candidates > 1` is the rule choosing arbitrarily. Same reason
     * [ClueGeneration.typedForbidden] exists — a fix nobody can compute is not a fix.
     */
    val unitImage: UnitImage? = null,
    /**
     * S109 — **the picture of the fed item this clue is about**, when it had one.
     *
     * [image] is what the bubble renders and holds the **blurred** URL, because blur-to-reveal is
     * asked of Commons rather than of the client (`Modifier.blur` is API 31+ against `minSdk = 24`,
     * where it is a silent no-op that renders the sharp photograph). This is the provenance beside
     * it, and it carries [uk.co.zlurgg.harness.ItemImage.url] — the sharp bytes the tap fetches, and
     * the reason the projection needs more than [image] to render a reveal.
     *
     * Null on a text-only clue and on S108's unit image, which is the other producer of a photo and
     * has none of these facts. Set **together with** [text]: an [itemImage] with no text would be a
     * town rung that traded its words for a picture, which is the shape the plan rejected (§4).
     */
    val itemImage: ItemImage? = null,
    /**
     * S97 — how this clue was generated, carried through the queue so the RECORD can hold it. Null
     * for the postcard photo, which is not generated at all.
     */
    val gen: ClueGeneration? = null,
)

/**
 * S97 — what one served clue cost and what it was made of.
 *
 * It rides on [RevealedClue] rather than being written at generation time because
 * [GameSession.tryFulfillClueRequest] is the single writer of a served clue's record, and two
 * writers is how one clue ends up counted twice.
 *
 * [fedItems] is the honest half. Without it a clue on disk cannot be checked for either of the two
 * things the S76 pass criteria ask — *is it grounded in what we handed over* and *is it new* — so a
 * batch read would be reduced to a vibe. [named] is the gate's own count, kept so a clue that
 * scraped through as a fallback is distinguishable from one that passed.
 */
data class ClueGeneration(
    val fedItems: List<String>,
    /**
     * S101 — **the user message as it was actually sent**, which is the only thing that answers *is it
     * grounded* and *did it recite*.
     *
     * [fedItems] carries the article TITLE at the upper rungs and nothing else (S100 §3.6), so every
     * finding in the S100 read — the mid-word welds, the caption weld, the dropped negation, the
     * unstripped `D.C.` — had to be made by reproducing the feed host-side from a cached article. That
     * is the same class of hole as S97's missing `text`, one surface later, and it is the reason the
     * S101 rotation would otherwise ship unverifiable: the read cannot say a slice rotated if the slice
     * is not on disk.
     *
     * The *message*, not a reconstruction of it. Reconstructing is exactly the mistake S100 made when
     * it carried a description of the feed in place of the feed
     * ([[feedback-verify-the-control-is-held]] — diff the actual inputs, do not narrate them). The
     * constant task text rides along; ~200 characters a clue is the price of the field being literally
     * true.
     */
    val fedSlice: String? = null,
    /**
     * S101/S102 — the rotation's own two facts: which section took the primacy slot, and **which
     * window of it** the slice began at. **Null at the TOWN rung**, which feeds listings and does not
     * rotate. Renamed from `sentenceOffset` at S102, when the dial stopped being a sentence count.
     *
     * [fedSlice] makes the rotation *inferrable* — you can read which section leads off the prose — and
     * that is exactly the manual reconstruction that made the S100 read expensive. Stating it costs two
     * fields and turns *did the rotation fire, and differently per game* into a column.
     */
    val leadSection: String? = null,
    val sliceWindow: Int? = null,
    /**
     * S103 — **the rung's own typed leak terms** ([uk.co.zlurgg.harness.UpperRungMaterial.typedForbidden]),
     * so *did the S102 rail widening fire* can be answered offline.
     *
     * S102 fetched the rung's capital (P36) and its unshared currency (P38, with symbol and ISO code),
     * excised them from the fed prose, added them to the output scan's forbidden set — and wrote none
     * of it down. On disk a rung that forbade two terms and a rung that forbade none look identical,
     * so the widening shipped **unverifiable**, and neither of the two anchors that would have
     * exercised it was drawn. This is the **third** field this arc has had to add for the same reason,
     * after [fedSlice] and [leadSection]; the rule it keeps breaking is that a fix nobody can compute
     * is not a fix.
     *
     * With [fedSlice] beside it both halves of the widening become checkable rather than one: a typed
     * term must appear in **neither** the fed slice (the input strip did its job) nor the clue (the
     * output scan did). `read_ladder.py` prints exactly that.
     *
     * **Null means the question does not apply** — the TOWN rung has no rung material — while an
     * **empty list** means the widening ran and this unit had nothing to add. Different facts, and the
     * same null-vs-zero distinction [named] and [leadSection] already carry.
     */
    val typedForbidden: List<String>? = null,
    val leaked: List<String>,
    /**
     * S100 — how many fed items the clue named, or **null where the question does not apply**.
     *
     * Null at the COUNTRY and REGION rungs, whose fed "item" is a source article whose name is the
     * answer. See [GameSession.generateRungClue] — a naming count there could only ever reward a leak,
     * and a field that means something different per rung is how a read divides by the wrong
     * denominator.
     */
    val named: Int?,
    val attempts: Int,
    /**
     * S127 — **what each of those [attempts] did**, in order; see [ClueAttempt].
     *
     * [attempts] is a count and has never been able to say what the discarded attempt failed on, so
     * a served clue that scraped through on a retry and one that passed first time were separable
     * only by the number. This is the same loop's history, and on a drop it is the reason the drop
     * row could not previously state.
     */
    val attemptOutcomes: List<ClueAttempt> = emptyList(),
    val durationMs: Long,
    /**
     * S98 — generated by the background prefetch rather than inline under a held Commit button.
     *
     * Kept as a fact about the generation rather than inferred from the wait, because they can come
     * apart in both directions: a pre-generated clue the player caught mid-flight is pre-generated
     * *and* waited for, and an inline one on a fast anchor could be quick. The read needs to be able
     * to separate "the architecture worked" from "this clue happened to be cheap".
     */
    val pregenerated: Boolean = true,
)

/**
 * S62 — one entry in [GameState.timeline]: something Pip surfaced, or a guess the player scored.
 * Recorded in the order it happened so the chat thread can interleave them faithfully (the opener is
 * implicit, always first). The player's "📍 Here?" bubble is synthesized from each [GuessScored].
 */
sealed interface TimelineEvent {
    data class ClueRevealed(val clue: RevealedClue) : TimelineEvent

    /**
     * S94 — **reveal-and-advance**: the player spent all three guesses at a rung, so Pip gives that
     * rung away and the ladder moves down one. Only fires on a REVEALED advance; an *earned* one (the
     * guess got the rung right) is carried by that guess's own [GuessScored.verdict], because a
     * separate bubble saying the same thing one line later reads as a stutter.
     */
    data class RungRevealed(val rung: Rung, val text: String) : TimelineEvent

    /**
     * S95 — **the map constraint bounced a pin**: the player placed it outside a unit they had already
     * established, so it was refused instead of scored.
     *
     * A distinct event rather than a [GuessScored] with a flag, because it carries no geometry at all.
     * That is the point: a refused pin must not report a distance, a band or a bearing, or the
     * constraint becomes an unlimited supply of free measurements from outside the country — a worse
     * triangulation exploit than the wrong-country verdict it replaced.
     */
    data class PinRefused(val rung: Rung, val text: String) : TimelineEvent

    /**
     * A scored guess. [lat]/[lng] are the committed point; [seq] is a stable per-game guess id so the
     * async reverse-geocode can patch [label] in on the right entry ("📍 France?") AND the async verdict
     * call can patch [verdict] (Pip's voiced warmer/colder line, S63) onto the same entry. [label] is
     * null until the geocode resolves (bubble keeps its "📍 Here?" fallback otherwise); [verdict] is null
     * while the model call is in flight (the bubble shows "Pip is thinking…"), then Pip's line, or the
     * deterministic band string if the call fails ([[e2b-voice-not-referee]] — geometry owns the band,
     * the model only voices it).
     */
    data class GuessScored(
        val result: GuessResult,
        val lat: Double,
        val lng: Double,
        val seq: Int,
        val label: String? = null,
        val verdict: String? = null,
        // S63 — true when this guess is a win (the town rung reached, or the exact spot), so the bubble
        // reads as a celebration rather than a warmer/colder nudge.
        val isWin: Boolean = false,
        /**
         * The bearing (° clockwise from north) FROM this guess TO the exact spot, so the chat bubble
         * can draw a "this way" arrow.
         *
         * S94 — **at every rung**, not just once the country is won. Triangulation via the arrow is
         * accepted: the objective is engagement, not beating the player, and anyone who wants to cheat
         * can look the place up (design, 2026-08-04). Null only on the bullseye — you are already
         * there and there is nothing to point at.
         */
        val bearingToAnswer: Float? = null,
    ) : TimelineEvent
}
