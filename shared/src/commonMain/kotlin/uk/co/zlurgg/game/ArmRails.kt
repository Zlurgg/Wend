package uk.co.zlurgg.game

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import uk.co.zlurgg.harness.DEFAULT_MAX_MENU_LINES
import uk.co.zlurgg.harness.PinFraming
import uk.co.zlurgg.narrator.BonsaiPrompts

/**
 * S112 — **the compensation rails, as a value an arm can subtract from.**
 *
 * ## Why this exists
 *
 * S111 measured Apple's model running **Bonsai's** rails, which is the one thing the branch's own
 * rule forbids ([[feedback-subtract-dont-port-for-new-model]]): thirty sessions of compensation
 * exist because Bonsai does things a stronger model may not do at all, and carrying them into a new
 * arm hides the thing the arm is being run to measure. The result was the measurement that says so
 * out loud — the leak rails took Bonsai from 40% to 0% and leave Apple at **3/8**, its own pre-rail
 * baseline.
 *
 * Subtracting them needs somewhere for the subtraction to live. Editing the constants would move the
 * **Bonsai** arm too, and a change to both arms measures nothing.
 *
 * ## What it does to the S111 rule, and what it does not
 *
 * `buildGameSession`'s rule is *"the narrator is the only thing an arm may vary"*, and it was
 * written against a real defect: two hand-written wirings fed different pins and the difference read
 * as a difference in the MODEL. That rule is about **implicit** variation — a collaborator that
 * differs because nobody noticed it differed.
 *
 * This is the opposite shape. It is **one declared object, defaulting byte-exact to what every prior
 * number was measured under, stamped into every record** ([GameSessionRecord.armRails]) — the same
 * discipline as [uk.co.zlurgg.harness.FeedArm] and [uk.co.zlurgg.harness.PinPlacement], which are
 * per-batch parameters for exactly this reason. A default-constructed `ArmRails` produces the same
 * bytes S111 ran, so **the Bonsai baseline is untouched by construction** and a record can never be
 * misattributed to the wrong arm.
 *
 * ## The discipline for using it
 *
 * **One field per arm.** Only removing an element establishes that it caused a tic
 * ([[feedback-removal-establishes-cause]]), and only if it is the one thing that moved. A batch that
 * subtracts two rails at once is a bracket — it can say the direction is worth walking, never which
 * rail did it — and it must be reported as one.
 */
@Serializable
data class ArmRails(
    /**
     * Which opener system prompt this arm feeds. [OpenerRail.V11] is what S111 ran and what every
     * prior number was measured under.
     */
    @SerialName("opener_rail") val openerRail: OpenerRail = OpenerRail.V11,
    /**
     * Whether the **retry gates** run: the opener's viability retry, its leak retry, and the clue's
     * second generation ([uk.co.zlurgg.game] `CLUE_GENERATIONS_MAX`).
     *
     * **Measured inert on the Apple arm, and structurally so** (S111): `GenerationOptions` has no
     * seed and `sampling: .greedy` is deterministic, so attempt *N+1* IS attempt *N* — 3 anchors, 7
     * attempts, **0 producing different text**. Every retry here assumes the seed varies the sample.
     * On this arm they are cost with no effect, which makes them the one subtraction that is free by
     * definition and needs no read to justify.
     *
     * It stays a knob rather than a narrator property because the *reason* is a property of the pair
     * (rail × model), not of either alone — a future Apple arm with a sampler would want them back.
     */
    val retries: Boolean = true,
    /**
     * The menu ceiling ([uk.co.zlurgg.harness.MAX_LISTING_CANDIDATES]), which is what an arm cuts if
     * the feed genuinely does not fit the model's context window.
     *
     * **S112 measured that it does fit**, so this is not currently cut for any arm — see the session
     * record. It is a knob because the *question* is live for any platform model with a smaller
     * window, and because cutting it blind was the kickoff's plan until the probe said otherwise.
     */
    @SerialName("max_menu_lines") val maxMenuLines: Int = DEFAULT_MAX_MENU_LINES,
    /**
     * S113 — **whether the platform narrator SAMPLES or runs argmax.** `false` (greedy) is what S112
     * measured and what every number in its record was taken under.
     *
     * It lives here rather than as a launch flag on the front-end because it is **the largest single
     * difference between the arms** and therefore the last thing that should be un-recorded:
     * `BonsaiNarrator` samples (`temp 0.5, top_k 20, top_p 0.9`) and the Apple arm does not. A record
     * that does not say which decoder produced it cannot be read afterwards.
     *
     * **Why it is an arm at all.** 5 of 20 S112 openers were degenerate loops — one sentence repeated
     * 145 times — and argmax has no exit from a repetition attractor. That is what top-k sampling
     * exists to prevent, so the decoder is the first thing to try and the fix is not a prompt.
     *
     * **It does not cost reproducibility.** S111 recorded *"`GenerationOptions` has no seed"* and that
     * is wrong — `SamplingMode.random(top:seed:)` takes one, and the seed the [PlaceNarrator] interface
     * already passes is honoured. A paired replay stays exact; what sampling adds is that one seed is
     * one draw from a distribution, which pairing cannot remove.
     */
    val sampled: Boolean = false,
    /**
     * S113 — **the sampling temperature, and it is a BORROWED CONSTANT.**
     *
     * `0.5` is `BonsaiNarrator`'s and is what run 1 measured under. It arrived here the same way the
     * 400-token cap did: it was the other arm's number and nobody asked what its job was
     * (**a constant is a rail too**, user, S112).
     *
     * **Ask what its job is, and the direction is the wrong one.** Temperature below 1.0 *sharpens*
     * the distribution — it concentrates mass on the already-likely token. The failure this arm has
     * is a **repetition attractor that argmax cannot escape**, and run 1 measured that `.random(top:
     * 20)` at 0.5 does not escape it either: **loops stayed at 3/12**, with a 13x repeat over 1,996
     * words. Sharpening is the thing that makes an attractor dominate the sampled twenty, so 0.5 is
     * not a neutral inheritance — it is actively working against the failure it was hoped to fix.
     *
     * So `1.0` is a **subtraction**: the model's own distribution, with Bonsai's sharpening removed.
     * It is not a new rail and it is not tuning toward a number — it is declining to keep one that
     * was never justified on this model ([[feedback-subtract-dont-port-for-new-model]]).
     *
     * **What it can cost** is the reason it is measured rather than adopted: a flatter distribution
     * confabulates more, so `fed items named` and the leak rows are the ones to read against it, not
     * just the loop row.
     */
    val temperature: Double = 0.5,
    /**
     * S113 — **who chooses the opener's task cell.** One field, because a rail with two matching
     * rules has two answers to one policy question (S81/S101/S102) — this started as a `rotateAngle`
     * boolean and a second arm would have made it two booleans that can disagree.
     *
     * **Why this arm and not another prompt edit.** Runs 1 and 2 took the decoder off the table:
     * greedy → `.random(top: 20)` → temperature 1.0 moved the runaway *set* every time and the
     * *rate* not at all. Reading a runaway end to end says why. The opener starts well and grounded,
     * then collapses into a chain — *"After the Beer, I went to the hotel… After the hotel, I went
     * to the hotel"* — and the terminal state is the frame refilling its own slot with its own last
     * value. **That is a template with no exit, not a sampling artefact**, which is exactly
     * [[project-rotate-gated-cells]]: a constant directive becomes a constant tic.
     *
     * The rotation is **built and has never run on this arm** — round-robin over the cells this
     * menu can actually answer, `PLAIN` when it can answer none, and the cell is stamped into every
     * record ([OpenerRecord.openerAngle]) so the arm can be checked to have varied at all.
     *
     * It overrides the caller's `fixedAngle` rather than being threaded through every batch
     * signature, because **the arm is the thing that varies** and a second way to set the same
     * policy is a rail with two matching rules (S81/S101/S102).
     */
    @SerialName("angle_policy") val anglePolicy: AnglePolicy = AnglePolicy.CALLER,
    /**
     * S113 — **whether the opener pick key can see a repetition loop.** `false` is what every prior
     * number was measured under, including all four of this session's arms.
     *
     * **The defect it addresses is ours, not the model's.** `OpenerPickKey` ranks by `named` once
     * `clean` and `endsClean` tie, and a RUNAWAY names a median of 8 fed items against 2 for a normal
     * opener — enumerating the menu is precisely what it does. Where a retry gave the picker a real
     * choice it kept the more repetitive attempt **11 times to 3**, discarding a clean 144-word Cape
     * Town opener for a 426-word one repeating a line twelve times.
     *
     * **It was invisible until run 1.** Under greedy every retry was byte-identical, so the picker
     * never had a choice and was never exercised (S106: check a control is EXERCISED before reading
     * it). Worse, `endsClean` outranks `named` and a greedy runaway always hit the cap — so the key
     * rejected runaways for a reason unrelated to repetition, and **making them terminate cleanly
     * removed the accidental guard.**
     *
     * Off by default and unrun: a finding this size gets built, tested, left OFF and pre-registered
     * ([[feedback-no-change-on-one-finding]]), not adopted in the session that found it.
     */
    @SerialName("loop_aware_pick") val loopAwarePick: Boolean = false,
    /**
     * S113 — **whether the opener's seed is derived from the place instead of drawn at random.**
     *
     * The S113 kickoff stated that both arms of a pass get *"the same anchors and the same seeds,
     * which is as matched as this can be"*. **That was false.** `seedBase` is `Random.nextInt` drawn
     * per run, so run 5 — identical prompts on all three control rows, identical decoder settings,
     * same anchors — came back different on **all twelve** games with **0 of 12 seeds matching**.
     *
     * Pairing removed place variance, the largest noise term, and left **sampling variance entirely
     * untouched**. Every sampled-against-sampled pass this session (runs 2–5) is therefore **two
     * independent draws**, not one draw with one variable changed, and each carries the full ~20pp
     * noise floor a paired replay was supposed to buy off. It is the S112 lesson one turn further
     * on: **a place-matched replay is not input-matched, and a prompt-matched replay is not
     * seed-matched.**
     *
     * Default OFF because the seed draw is shared with the **Bonsai** arm, and the Bonsai arm is the
     * baseline — an instrument fix that also moved it would measure the harness (S112).
     */
    @SerialName("deterministic_seed") val deterministicSeed: Boolean = false,
    /**
     * S117 — **whether the answer's own name is filtered out of the fed menu**
     * ([uk.co.zlurgg.harness.withoutAnchorNamedItems]). **`false` is the shipping path and the
     * default**, and unusually for this class that default is a REVERT rather than an inheritance.
     *
     * **Why it is off.** S116 built the filter and shipped it unconditionally. It is against a
     * standing user preference — never propose menu filtering or name-stripping
     * ([[feedback-answer-leak-definition]]) — restated at that session's close: *"I'd rather it have
     * leaks and sometimes games are just easy, than they just become mush."* The batch it shipped in
     * agreed: Palenque was fed a 5-item menu and the opener leaked "Palenque" regardless, so the
     * content cost was paid and the leak was not bought off. `b567200` reverted the wiring.
     *
     * **Why it is still here.** Every S116 number was measured with it ON — verified, not assumed:
     * **0 of 278 fed items** across `ladder-baseline-10` and `-10-b` carry the anchor name. So the
     * whole n=20 baseline is the filter-ON arm, and a revert that is never run against those places
     * is an assertion rather than a result (user, S117: *"make sure we are comparing runs pre and
     * post reversions"*).
     *
     * **This field is the only honest way to run that comparison.** The alternative was two binaries,
     * which makes the arms differ by a rebuild instead of by one flag — *when two arms exist to be
     * compared, the wiring is part of the experiment* (S111). The menu is deliberately NOT part of
     * the frozen replay context ([GameSession] `itinerary-context.json` holds place context, image,
     * live facts and near-pins), so a place-matched replay re-fetches it and this flag is genuinely
     * the one thing that moves.
     *
     * **How to read the arm.** Apple openers are byte-deterministic per (place × prompt) — 15 of 15
     * identical over three replays (S116 `REPEAT-README`) — so on a paired opener pass **any place
     * that flips is a real difference** and n sizes the generalisation, not the signal. Read *which
     * places flip*, never the rate.
     *
     * Built, tested, left OFF, pre-registered ([[feedback-no-change-on-one-finding]]).
     */
    @SerialName("menu_filter") val menuFilter: Boolean = false,
    /**
     * S117 — **which sampling mode, and it is the last unexamined Bonsai constant on this arm.**
     * Only meaningful when [sampled]; greedy has no distribution to truncate.
     *
     * **`BonsaiNarrator` is locked at `temp 0.5 / top_k 20 / top_p 0.9 / min_p 0`, and applies top-k
     * AND top-p together.** Apple's `GenerationOptions.SamplingMode` is an either/or —
     * `.random(top:seed:)` or `.random(probabilityThreshold:seed:)`, never both — so S113 took the
     * top-k half *because that is the half Bonsai's config made visible*, and the top-p half has
     * never been tried on this model. `top: 20` is not "the Apple setting"; it is half of another
     * model's setting, carried over unexamined (**a constant is a rail too**, user, S112).
     *
     * **Why it is worth an arm rather than a tidy-up.** The live failure is a repetition attractor —
     * 2 runaways per 10 games, one opener repeating a sentence 201 times — and **Apple exposes no
     * repetition penalty at all**: `sampling`, `temperature`, `maximumResponseTokens` is the entire
     * surface (S113). The sampling mode is therefore the only lever there is, and the two modes act
     * differently on exactly this failure: `top: 20` is a HARD truncation to twenty candidates, so an
     * attractor that dominates those twenty is inescapable, which is what S113 measured (loops flat
     * 3/12 → 3/12). A probability threshold is ADAPTIVE — where the attractor is overwhelming the
     * nucleus collapses, but where it merely leads it keeps a longer tail to escape into.
     *
     * **It is not a prediction that nucleus wins.** It may loop identically or confabulate more, and
     * `fed items named` plus the leak rows are what would show that. The point is that nobody has
     * looked, and the number currently in the code arrived from a model with a different failure
     * mode ([[feedback-subtract-dont-port-for-new-model]]).
     */
    @SerialName("sampling_mode") val samplingMode: SamplingMode = SamplingMode.TOP_K,
    /**
     * S118 — **how the near-pins are framed in the opener's feed**
     * ([uk.co.zlurgg.harness.PinFraming]). `STOPS` is what S88–S117 fed and the default.
     *
     * **The one arm on this list aimed at a defect that is not the model's.** Every other field here
     * subtracts a rail or moves a decoder setting; this one changes a heading, because S118 traced
     * the wrong-place day to the feed and not to recall — of the twelve `arm-seeded` openers, every
     * stop that put Pip in the wrong town had been **handed to it verbatim, at primacy, in pin
     * order**. `named a pin >5 km` is flat across all three S117 decoder arms, which is the same
     * finding arriving from the other direction.
     *
     * Read it on the pin-naming rows first, not the leak rows: the risk is that a landmark merely
     * *passed* stops being named at all, and a channel nobody uses has not been fixed. Built, tested,
     * left OFF, pre-registered ([[feedback-no-change-on-one-finding]]).
     */
    @SerialName("pin_framing") val pinFraming: PinFraming = PinFraming.STOPS,
    /**
     * S121 — **a word bound on the DISPLAYED opener, or null for none.** See [capForDisplay] for the
     * rule and for why it lives at render rather than at generation.
     *
     * `null` is current behaviour and the default: the opener is shown in full, however long it ran.
     * The arm sets 600 — the threshold `compare_arms.py` already uses to call something a RUNAWAY, so
     * the cap's job is *do not show the player what the harness already counts as one*.
     *
     * **It changes no recorded value.** The record, the pick key, `ends_clean`, the leak gate and
     * every offline counter see the raw generation; only the string handed to the chat thread is
     * bounded. Trimming any earlier would set `ends_clean` true on every runaway and blind the gate
     * that currently rejects them (S113).
     */
    @SerialName("display_word_cap") val displayWordCap: Int? = null,
    /**
     * S122 — **whether the opener's leak retry may accept a PARTIAL win.** `false` is every prior
     * number and the shipping path.
     *
     * The gate accepts a retry only when it leaks nothing at all
     * ([uk.co.zlurgg.harness.detectLeak] returning empty), so a retry that is *strictly better* but
     * still imperfect is discarded and the leaking original ships. Across the sampled corpus that is
     * **42 of 43 strict improvements thrown away** — `['Ulaanbaatar', 'Mongolia']` shipped over a
     * retry leaking only `['Mongolian']`.
     *
     * **It was a dead branch until S121.** Under greedy a retry is byte-identical to the attempt it
     * retries (52 of 52 inert), so there was never a better candidate to discard. Moving the default
     * to sampling made every retry rail live and turned the branch into a live defect — the causal
     * chain, not a coincidence of timing.
     *
     * ON, the gate ranks the two attempts on [uk.co.zlurgg.harness.LeakSeverity] — **town > region >
     * country > demonym** — and takes the retry when it is strictly better. **Not on list length:**
     * a Kingston (Ontario) game shipped `['Canada', 'Ontario']` over `['Kingston']`, which has fewer
     * terms and names the TOWN.
     *
     * **The viability bar is unchanged.** A retry must still clear `MIN_OPENER_NAMED`; trading a
     * leak for an opener grounded in nothing fed is the failure the gate above it exists to catch
     * (S99).
     *
     * The acceptance set is a strict SUPERSET of the OFF rule — an empty leak beats every non-empty
     * one — so every game whose retry came back clean must be byte-identical across the two arms.
     * That is the control row, and if it does not hold the change is reaching further than intended.
     *
     * Built, tested, left OFF, pre-registered ([[feedback-no-change-on-one-finding]]).
     */
    @SerialName("leak_severity_gate") val leakSeverityGate: Boolean = false,
    /**
     * S122 — **COVER the answer's terms on the player surface instead of DELETING them from the
     * feed** (user). `false` is every prior number and the shipping path.
     *
     * ## The defect, measured
     *
     * `redactForbidden` excises, and an excision leaves a sentence that is not English. Across the
     * recorded corpus: **127 of 1,105 clue fed-slices (11.5%) carry a hole**, and **62 of 1,048
     * clue texts a player actually read (5.9%)**. The Canberra/Hall game fed the model *"Aboriginal
     * people have been living in for at least 65,000 years"* and it **copied the damage into a
     * served clue**: *"a suburb of the Australian capital city of ."*
     *
     * ## What ON does
     *
     * The feed goes in CLEAN — the model reads coherent source and writes coherent prose — and
     * [uk.co.zlurgg.harness.maskForbidden] covers the terms at the projection, as a fixed-width
     * block. *"the capital city of ███"* reads as a word deliberately hidden for the game, which is
     * what it is. The block is fixed width because length is information (user, S122).
     *
     * Terms un-cover as the ladder falls — country when the player is inside that band, everything
     * at game end ([uk.co.zlurgg.harness.phrasesHiddenAt]) — which is the rung rule the clue path
     * has recorded and never acted on since S38, finally acting.
     *
     * ## What it costs, and it is the reason this is an arm
     *
     * **The strip is fail-safe and the mask is fail-open.** Today a term the leak rail cannot see is
     * one the strip failed to remove from a feed; ON, it is one the mask failed to cover on screen —
     * and the rail has known blind spots (a dotted abbreviation, a weld, a native-script rendering).
     * A miss PRINTS THE ANSWER. And the model, fed the real name, will reach for it far more often,
     * so the mask carries load the strip used to. **`detectLeak` on the RAW text against the masked
     * render is the row that reads this**, not the leak rate.
     *
     * Built, tested, left OFF, pre-registered — *a user request and a structural count are not
     * findings* ([[feedback-no-change-on-one-finding]]).
     */
    @SerialName("mask_answer_terms") val maskAnswerTerms: Boolean = false,
    /**
     * S154 — **also cover a WORD of the answer's name, not only the whole name** (S152 §2). `false`
     * is every prior number and the shipping path; meaningless without [maskAnswerTerms].
     *
     * [uk.co.zlurgg.harness.maskForbidden] covers the label as a phrase, so *Daintree* survives in
     * *"the Daintree River"*, *Pyeongtaek* in *Pyeongtaekho Lake*, *Iguaçu* as *Iguazú*. ON, the
     * label's distinctive words ([uk.co.zlurgg.harness.answerTokens]) are covered as words too — the
     * word itself, a compound on it, one letter off — capitalised only. See
     * [uk.co.zlurgg.harness.answerWordMatches] for the rule and `MaskWordsCorpusRead` for its read
     * over every Apple mask-arm record, both directions.
     *
     * Display only, like the mask it extends: [uk.co.zlurgg.harness.detectLeak] and the leak retry do
     * not see it, so turning it on changes what the player reads and nothing the model generates.
     */
    @SerialName("mask_answer_words") val maskAnswerWords: Boolean = false,
    /**
     * S124 — **draw the great-circle PATH from the guess pin to the answer, not just the arrow**
     * (user). `false` is every prior number and the shipping path.
     *
     * ## The defect is in the reading, not the maths
     *
     * The arrow is [bearingDegrees], the *initial* great-circle bearing, and it is **correct**. From
     * a near-antipodal guess it points north because the shortest way runs over the pole: Mangshi →
     * New Orleans is **9° (N)** great-circle against **88° (E)** rhumb. At the COUNTRY rung that
     * arrow is the only spatial feedback the player has, so being right is not enough — Mercator
     * hides *why* it is right, and the player reads "north" as wrong.
     *
     * ON, [greatCirclePath] samples the route and both front-ends render it as a line. The arc bends
     * toward the pole, which **explains itself**: the line leaves the pin heading north and still
     * arrives at the answer.
     *
     * ## What it could cost
     *
     * A path is drawn between the pin and the ANSWER, so it exists only where the answer does —
     * after the reveal, or on the arrow the country win unlocks. It cannot leak earlier because
     * there is nothing to draw from. The real risk is the opposite one: a line across half the world
     * is a large graphic on a small board, and it may simply bury the two pins it connects.
     *
     * **The read is human** — *does the player understand the direction?* No counter can answer it.
     *
     * Built, tested, left OFF, pre-registered ([[feedback-no-change-on-one-finding]]).
     */
    @SerialName("guess_path_line") val guessPathLine: Boolean = false,
    /**
     * S124 — **"Ask Pip for a clue" can be pressed**, spending the rung's clue budget (user).
     * `false` is every prior number and the shipping path.
     *
     * ## The button has never once been live
     *
     * [GameState.clueAvailable] is *a guess was spent at this rung that no clue answered*, and
     * [GameSession.serveRungClueIfDue] answers every miss immediately — so the two counters are
     * level at every moment a player could tap, and the condition **can never be true**. The label
     * reads "No clue waiting" for the whole game. That is not a bug in either half; it is what the
     * two rules do together, and the doc on each has said so since S98.
     *
     * ## What ON does, and what it costs
     *
     * Pressing serves the rung's next queued clue **as if a guess had been failed**, and spends the
     * rung's clue budget only: `cluesAtRung` rises, `guessesAtRung` does not. The gate drops the
     * `guessesAtRung` term and keeps the [GUESSES_PER_RUNG] ceiling, so a rung still deals at most
     * the slices it always dealt — **the pool is bounded and this cannot become a dispenser.**
     *
     * The cost is real but it is the player's to spend: reading the rung dry in ten seconds leaves
     * every guess unspent and no help left for them. Spending a GUESS was the alternative and it is
     * harsher than the failure it imitates; free was the third, and it removes the decision.
     *
     * **The button must still go dark honestly when the pool is empty** — that is the
     * `queuedClueHere` half of the gate, which has always worked and is untouched.
     *
     * The read is human — *does having it change how the rung is played?* Offline, `clue_index` and
     * `wait_ms` already separate an asked-for clue from a served one.
     *
     * Built, tested, left OFF, pre-registered ([[feedback-no-change-on-one-finding]]).
     */
    @SerialName("clue_on_demand") val clueOnDemand: Boolean = false,
    /**
     * S124 — **mark where one article section ends and the next begins in the upper-rung feed.**
     * `false` is every prior number and the shipping path.
     *
     * ## Measured: it is not an edge case, it is every game
     *
     * [uk.co.zlurgg.harness.buildRungSlice] joins each section's window with a bare `" "`, so the
     * model receives Climate → Eat → History as one unseamed paragraph. `tools/read_sections.py`
     * over the recorded corpus: **652 of 654 upper-rung fed slices span two or more sections
     * (100%)**, the modal case is **three**, and only 2 rows in the whole corpus ever fed one. Every
     * session since S102 reads the same, so it is the architecture rather than a regression.
     *
     * What it looks like on the board — one Provo game's COUNTRY slice, in order: *"The variety of
     * restaurants throughout the U.S. is remarkable."* (Eat) → *"much of the contiguous U.S. has
     * climates ranging between subtropical…"* (Climate) → *"Meetup.com is the most popular website
     * listing many of these groups"* (Talk) → *"Its only land borders… are shared with Canada"*
     * (Understand). Four topics, no seams, presented as one description of one thing.
     *
     * This is **the S106 weld class on the upper rungs**, arriving through the JOIN rather than
     * through a cap or a name-strip: the model does not read a boundary it was not given, and it
     * does not read a fragment as noise either — it builds a sentence across the gap (S100).
     *
     * ## What ON does, and why it is a newline and nothing else
     *
     * Each section's window becomes its own line. **No words are added** — not a heading, not a
     * bullet. A heading is a token the model can recite onto a player surface, and a bullet is the
     * one shape known to invite list mode, which is what a runaway IS (S113). A line break is the
     * weakest mark that still says *these are separate*
     * ([[feedback-levers-are-partial]] — prefer the weakest wording that moves the mechanism).
     *
     * **It does not change WHICH text is fed**, only what sits between the pieces: same sections,
     * same windows, same rotation, same caps. So a fed slice differing by anything other than
     * whitespace is the control row failing, and that is the first thing to read.
     *
     * The pre-registered read is the ski-fields clue: a REGION-rung slice ran climate → food →
     * history and the model wrote *"There are ski fields in the Snowy Mountains"* for a warm
     * September day in suburban Sydney — fact-checked TRUE, fed verbatim, and it steers the player
     * at alpine NSW. **Measure the seam before touching the clue prompt's own unenforced rule**
     * (*"Never state of the region what belongs to one place inside it"*): fixing the prompt first
     * would hide whether the feed was the cause.
     *
     * Built, tested, left OFF, pre-registered ([[feedback-no-change-on-one-finding]]).
     */
    @SerialName("section_seam") val sectionSeam: Boolean = false,
    /**
     * S125 — **cut the opener where it starts repeating itself.** `false` is every prior number and
     * the shipping path.
     *
     * ## The defect, measured
     *
     * A fresh n=29 draw on [DEFAULT]: **2 runaways (7%)**, **3 openers repeating one sentence three
     * or more times (10%)**, worst case **one sentence 82 times in a 1,750-word opener**. Per session
     * across the whole Apple corpus the repeat rate runs **5–20% and is FLAT from S111 to S125** — it
     * is not a regression, it is a standing level nobody could see, because `looping` was computed at
     * S113 and never serialised until this session (S115 — *a surface no batch reads keeps its
     * defects*).
     *
     * ## Why the existing gates cannot catch it
     *
     * There are two, and a runaway passes both. Washington D.C. shipped 1,750 words on **one
     * attempt**: it leaked nothing, and it named 5 fed items, so neither the leak gate nor the
     * viability gate had anything to say. Nothing asked for a second attempt. And where the gate DID
     * fire — Copenhagen — it discarded a 151-word retry for a 1,198-word original, because the leak
     * gate takes only a perfectly clean retry (S121). `looping` exists in the pick key but is a
     * RANKING term, inert with one attempt, and **15 of 29 openers had exactly one attempt**.
     *
     * ## Why a trim rather than a third gate
     *
     * **A retry is just another sample** (S122) and loops at the same rate, and this route has no
     * repetition penalty to reach for (S122) — so the display is the only available lever. See
     * [uk.co.zlurgg.game.trimAtLoop] for the measurement that says the tail is safe to drop.
     *
     * Built, tested, left OFF, pre-registered ([[feedback-no-change-on-one-finding]]).
     */
    @SerialName("loop_trim") val loopTrim: Boolean = false,
    /**
     * S157 — **which clue system prompt this arm feeds**, the clue screen's one variable. [ClueRail.V1] is
     * every prior clue and the shipping path. Only the system half moves; the task and heading are the rung's.
     */
    @SerialName("clue_rail") val clueRail: ClueRail = ClueRail.V1,
    /**
     * S164 — **the opener is fed only the pins a day there could reach**; pins beyond
     * [uk.co.zlurgg.harness.STOP_FURTHER_KM] go to the clue reserve ([splitOpenerPinsWithinReach]). `false` is
     * every prior number and the shipping path. A feed change, not a prompt change, which is why it is a field
     * here rather than an [OpenerRail]. Built, tested, left OFF (`docs/plans/session-164-reach-arm.md`).
     */
    @SerialName("pins_within_reach") val pinsWithinReach: Boolean = false,
    /**
     * S170 — **the feed-order arm** (`structured-day-plan` §8): within each block of the opener's feed, lines go
     * by distance band (close by, further out, a long way out, then no coordinates), pins by sitelinks first
     * within a band. S169 measured that Apple's plan takes the top of the list, so sorting the list is the
     * planning, with no second call. Geometry only; it removes nothing. Inert unless the opener rail feeds
     * distances. `false` is every prior number and the shipping path. Built, tested, left OFF.
     */
    @SerialName("feed_order") val feedOrder: Boolean = false,
    /**
     * S179 — **the agentic day probe** (`agentic-day-probe` §1, §4): pass 1, a planner given the pin, the date and web
     * tools, picks three stops; pass 2 is this arm's own writer, fed those stops in place of the menu and pins. The
     * fetch, the angle, the seed and every gate are the control's; only the feed blocks differ. Needs a [DayPlanner]
     * wired into the session. `false` is every prior number and the shipping path. Built, tested, left OFF.
     */
    @SerialName("agentic_day") val agenticDay: Boolean = false,
    /**
     * S182 — **the research pass** (`agentic-day-probe` §1d): after pass 1, one fresh research session per planned stop
     * (`web_search` + `fetch`), its notes fed under the stop as *"You found out: …"*. It describes, never re-plans. Inert
     * without [agenticDay]; needs a [StopResearcher] wired into the session. Built, tested, left OFF.
     */
    @SerialName("agentic_research") val agenticResearch: Boolean = false,
    /**
     * S186 — **the MapKit arm** (`session-186-kickoff`, `ListDay.kt`): pass 1 plans from a MapKit list with no tools, and the
     * harness fetches each chosen stop's detail (Wikipedia near the stop, then the web). Inert without [agenticDay]; needs a
     * [PlaceHarness] wired into the session. Built, tested, left OFF.
     */
    @SerialName("agentic_list") val agenticList: Boolean = false,
    /**
     * S187 — **the `agentic-open` arm** (`docs/plans/agentic-open.md`, `OpenDay.kt`): the sights are main's near-pins at
     * 5 km, food is one research session bounded by OSM, and [openPicker] picks the day; pass 2 is main's writer. On a
     * coverage pin ([uk.co.zlurgg.harness.Anchor.open]) the game's menu is the same open data and Wikivoyage is never
     * resolved (decision 6). Inert without [agenticDay]; needs an [OpenDataFetch] and a [StopResearcher] wired into the
     * session. Built, tested, left OFF.
     */
    @SerialName("agentic_open") val agenticOpen: Boolean = false,
    /** S187 — the `agentic-open` variant's picker; null on every other arm. */
    @SerialName("open_picker") val openPicker: OpenPicker? = null,
    /**
     * S188 — **pin variety** (`docs/plans/pin-variety.md`): the row's search centre ([uk.co.zlurgg.harness.Anchor.centre])
     * moves the day, never the answer. On main it orders each listing kind nearest-first from the centre and fetches the
     * near-pins there; on the `agentic-open` arm it fetches the 5 km sights there and nothing else moves. Inert on a row
     * with no centre. Built, tested, left OFF.
     */
    @SerialName("pin_centre") val pinCentre: Boolean = false,
) {
    /**
     * The tokens that make this arm DIFFERENT from a plain run of its opener rail — the switches and
     * nothing else, in [label]'s own order.
     *
     * Split out at S125 so a badge with no room for the full label can still say which arm is
     * playing. It is built here rather than by trimming [label] in a view, because a second copy of
     * the naming policy is a second chance to get it wrong (S114) — and this one would be wrong on a
     * player-facing surface that exists to prevent exactly that class of mistake.
     */
    private val switchTokens: List<String>
        get() = buildList {
            // Only when it is NOT the borrowed default, so a baseline label stays byte-stable.
            if (temperature != 0.5) add("t=$temperature")
            if (anglePolicy != AnglePolicy.CALLER) add(anglePolicy.name.lowercase())
            if (loopAwarePick) add("notloop")
            if (deterministicSeed) add("seeded")
            if (menuFilter) add("menufilter")
            // S119 — the framing's own token, not its enum name: `PLACEBO_TIGHT` would otherwise
            // stamp `placebo_tightpins`, and `passed` must stay byte-stable with S118's records.
            if (pinFraming != PinFraming.STOPS) add("${pinFraming.labelToken}pins")
            // Only when sampling, because the mode is meaningless under argmax and a label that
            // implied otherwise would misattribute every greedy record.
            if (sampled && samplingMode != SamplingMode.TOP_K) add(samplingMode.name.lowercase())
            if (displayWordCap != null) add("cap=$displayWordCap")
            if (leakSeverityGate) add("leakrank")
            if (maskAnswerTerms) add("mask")
            if (maskAnswerWords) add("maskwords")
            if (guessPathLine) add("path")
            if (clueOnDemand) add("askpip")
            if (sectionSeam) add("seam")
            if (loopTrim) add("looptrim")
            if (!retries) add("\u2212retries")
            if (maxMenuLines != DEFAULT_MAX_MENU_LINES) add("menu=$maxMenuLines")
            if (clueRail != ClueRail.V1) add("clue=${clueRail.name.lowercase()}")
            if (pinsWithinReach) add("reach")
            if (feedOrder) add("feedorder")
            if (agenticDay) add("agentic")
            if (agenticDay && agenticResearch) add("research")
            if (agenticDay && agenticList) add("mapkit")
            if (agenticDay && agenticOpen) add("open-${openPicker?.name?.lowercase() ?: "?"}")
            if (pinCentre) add("pincentre")
        }

    /**
     * S125 — **what a cramped badge shows**: the switches alone, or `default` when there are none.
     *
     * The iOS toolbar rendered the whole [label] in a space that fits about five characters, so
     * `default` and `path-askpip` both displayed as `v11_…`. That badge exists for one reason — to
     * stop a playtest being read against the wrong arm — and it has now failed at exactly that twice
     * (S123: 10 of 10 records; S125: 4 of 4). An instrument that cannot separate the two arms it is
     * watching is not a check.
     */
    val switches: String get() = when (this) {
        // The two arms with names worth more than their switch lists: one is what an unnamed launch
        // plays, the other is what every pre-S121 number was taken on. "rotate" would be true of the
        // first and would tell a playtester nothing.
        DEFAULT -> "default"
        BASELINE -> "baseline"
        else -> switchTokens.joinToString(" ").ifEmpty { "\u2014" }
    }

    /** What the batch's status line and the session record call this arm. */
    val label: String
        get() = buildString {
            append(openerRail.name.lowercase())
            append(if (sampled) " sampled" else " greedy")
            switchTokens.forEach { append(" ").append(it) }
        }

    companion object {
        /** Byte-exact with S111: every rail on. The Bonsai arm and the Apple baseline both run this. */
        val BASELINE = ArmRails()

        /**
         * S121 — **what an unnamed launch plays**, and it is no longer [BASELINE].
         *
         * S162 — **now the BONSAI route's default only** ([defaultFor]), kept byte-exact so Android plays
         * what it played; the Apple route plays [APPLE_DEFAULT]. Every Apple bench arm still derives from
         * this value, so it is also their common base.
         *
         * Every Apple number before S121 was measured on greedy ([BASELINE]); the S121 pass moved the
         * default to this composite on a place-matched n=30 read. **When quoting an older number, say
         * which arm it was measured under** — the arm label is in every record, so this is a reading
         * discipline, not a data loss (S119: *the arm you measure may not be the arm the app plays*).
         *
         * What it buys, against [BASELINE] on that pass: **BROKEN openers 14/30 → 6/30**, repeated
         * frames 13/30 → 3/30, 5-grams shared by 3+ games 60 → 17, openers naming a pin >5 km away
         * 14/30 → 8/30, leaks 16/30 → 11/30, and it is the **fastest** arm (270 s against 388 s).
         *
         * **And the retry rails become live for the first time on the shipping path.** Under greedy
         * every retry is byte-identical — S121 measured **16 of 16 inert, 0 of 16 leaks rescued**,
         * with Budapest re-deriving the same 2,020-word runaway. Sampling makes the leak gate, the
         * viability gate and best-of-N able to act at all.
         *
         * `deterministicSeed` stays **false** here: `stableSeedFor` hashes the anchor's name, which is
         * what makes a paired bench A/B legible and would mean a player drawing the same anchor twice
         * got the same day. **The bench keeps it; the product must not.**
         */
        val DEFAULT = BASELINE.copy(
            sampled = true,
            anglePolicy = AnglePolicy.ROTATE,
            openerRail = OpenerRail.V11_NO_SHORT_NOTE,
            // ── S125 — **the two player-surface switches, MERGED after their first real playtest** ──
            //
            // Both passed their pre-registered reads (S124's prereg, taken at last on S125's third
            // launch — the first two ran on `default` because launching from the icon drops `-arm`).
            //
            //  - `guessPathLine` — *"arrow looks fine"* (user). The great-circle line is drawn at the
            //    REVEAL only, and that is a leak rail rather than a detail: a line to a hidden answer
            //    hands over the exact spot.
            //  - `clueOnDemand` — *"definitely worth keeping in"* (user), with the reason that makes it
            //    safe: **the shape of it is just what would be given for a failed guess, so it is a
            //    different way of getting the same result.** That is exactly what the code does — it
            //    re-times a clue already in the queue and generates nothing (S125 settled that
            //    statically), which is why it cannot become a dispenser.
            //
            // **Neither can move a generation**, so no prior number is affected and none needs
            // re-taking. `baseline` still reproduces the pre-S121 arm; the pre-merge default is
            // `DEFAULT.copy(guessPathLine = false, clueOnDemand = false)` and is recorded in
            // `docs/notes/arm-archive.md`.
            guessPathLine = true,
            clueOnDemand = true,
            // ── S125 — **COVER THE ANSWER, DO NOT DELETE IT** (user) ────────────────────────────
            //
            // A design decision, taken on a played game rather than on a rate. San Francisco/SoMa
            // showed the strip failing in BOTH directions at once: it removed the town from the fed
            // prose, leaving *"which sailed between and various Asian Pacific ports"* and *"the entry
            // to Bay"* for the model to copy onto the player's screen — and it left the town standing
            // in a handed item name three lines later, where `detectLeak` cannot see it. **The
            // excision paid the full cost and bought nothing.**
            //
            // The mask is the other answer to the same question: the article goes to the model WHOLE
            // (`forbidden = emptyList()` on the feed), and the terms are covered at the projection as
            // a block that keeps its slot. So the sentence survives, the model is never taught that
            // broken sentences are the register, and **the cover reaches inside a handed name** —
            // which is the S106/S124 swallow the scan is structurally blind to:
            // `Rochester Institute of Technology` → `███ Institute of Technology`, on a real record.
            //
            // It uncovers as the ladder falls (`phrasesHiddenAt`), so naming the country once the
            // player has resolved the country is not hidden at all (user, S121).
            //
            // **What was known when this merged:** S123's human read, 30 games, 0 rail misses; and 13
            // of 30 recorded masked openers carry a block and read coherently. **What was NOT:** a
            // covered CLUE had never once been served — 0 of 48 rows — so the clue side ships unread
            // and is the first thing to look at in play.
            maskAnswerTerms = true,
        )

        /**
         * S162 — **what an unnamed launch plays on the APPLE route** (web generator and iOS: one model).
         * The lessons of S148–S162 on that model, composed: the bench process arm's opener
         * (`seeded-default-joined-past-trim-onway`, measured at n=30 at S153, S159 and S162 and played at
         * S154 and S162) plus the one-figure weather block (`docs/plans/session-162-play-fixes.md`: does
         * no harm, and the line it copied is gone). **`deterministicSeed` stays false** — the seed pairs a
         * bench A/B and must not make a player drawing one anchor twice get the same day ([DEFAULT]'s note).
         *
         * **Not Bonsai's:** none of this was measured on Bonsai, and what works on one model is a hypothesis
         * on another ([[feedback-subtract-dont-port-for-new-model]]). Bonsai keeps [DEFAULT].
         *
         * **S175 — no temperature fed** (user): the one-figure rail plus `weatherNoFigure`. The benefit was concluded on reach's
         * base at S173 (°C 4 → 0 at n≈30), and the cost was checked on this base at S175, n=12 paired, with no veto tripped (end frame
         * 6 → 4). The pre-S175 default is still reachable by name as `seeded-default-joined-past-trim-onway-onefigure`
         * (`docs/plans/session-175-default-nofigure.md`).
         */
        val APPLE_DEFAULT = DEFAULT.copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE)

        /** S162 — **the default arm for a model route.** One arm per model, each earned on that model's evidence. */
        fun defaultFor(route: ModelRoute): ArmRails = when (route) {
            ModelRoute.APPLE -> APPLE_DEFAULT
            ModelRoute.BONSAI -> DEFAULT
        }
    }
}

/**
 * S113 — **who chooses the opener's task cell**, as one value rather than a boolean per arm.
 *
 * The task line lives in the USER message, not the system prompt, which is why an angle arm shows as
 * `task identical 0/n` in `compare_arms.py` while its `feed identical` stays n/n.
 */
@Serializable
/**
 * S117 — **how the sampler truncates the distribution.** Apple's `GenerationOptions.SamplingMode`
 * offers these as an EITHER/OR; `BonsaiNarrator` runs both at once, which is why picking one for the
 * Apple arm was a choice nobody registered as a choice.
 *
 * See [ArmRails.samplingMode] for why this is an arm and not a tidy-up.
 */
enum class SamplingMode {
    /**
     * `.random(top: 20, seed:)` — Bonsai's `TOP_K`, and what every sampled Apple number since S113
     * was measured under. A hard truncation to twenty candidates.
     */
    TOP_K,

    /**
     * `.random(probabilityThreshold: 0.9, seed:)` — Bonsai's `TOP_P`, the half of its policy that was
     * dropped when the Apple arm was wired. **Never run on this model.**
     */
    NUCLEUS,
}

/** Bonsai's `TOP_K`, and the Apple arm's hardcoded value since S113. */
const val SAMPLING_TOP_K = 20

/** Bonsai's `TOP_P`. Kept identical so the arm varies the MODE and not a second number as well. */
const val SAMPLING_NUCLEUS_P = 0.9

enum class AnglePolicy {
    /** The caller's `fixedAngle` — [BonsaiPrompts.OpenerAngle.WEATHER_V11] for every batch path. */
    CALLER,

    /**
     * `fixedAngle = null` — round-robin over the cells this game's menu can answer
     * ([[project-rotate-gated-cells]]). **Measured on the Apple arm at S113 run 3: no signal in the
     * good direction**, RUNAWAY 0 → 1 and the leak 2/12 → 5/12 at n=12.
     */
    ROTATE,

    /**
     * S113 run 4 — [BonsaiPrompts.OpenerAngle.WEATHER_V11_HOME]: v11's task plus one sentence giving
     * the day a terminal event. See that constant for the twelve runaways it was built from.
     */
    HOME,
}

/**
 * S157 — which clue system prompt an arm feeds. Each entry names a constant in [BonsaiPrompts], as
 * [OpenerRail] does, so an arm's text is greppable and byte-stable.
 */
@Serializable
enum class ClueRail(val system: String) {
    /** Every clue before S157: S76's Bonsai recipe, never alt-tested on Apple. */
    V1(BonsaiPrompts.CLUE_SYSTEM_V1),
    /** −CS2 −CS4, composed (S153: duplicates read inert alone because the twin carries the job). */
    NO_GROUND(BonsaiPrompts.CLUE_SYSTEM_NO_GROUND),
    /** V1 + *"Tell it in your own words, keeping names as given."* (user, S156). */
    OWN_WORDS(BonsaiPrompts.CLUE_SYSTEM_OWN_WORDS),
    /** V1 + a same-length clause that instructs nothing, in the same slot (S119). */
    PLACEBO(BonsaiPrompts.CLUE_SYSTEM_PLACEBO),
    /** S158 — the second placebo: same length and slot, an imperative where [PLACEBO] is a declarative. */
    PLACEBO_2(BonsaiPrompts.CLUE_SYSTEM_PLACEBO_2),
    /** S159 — the third placebo: nothing Pip could act out, since [PLACEBO_2] was acted out (S158). */
    PLACEBO_3(BonsaiPrompts.CLUE_SYSTEM_PLACEBO_3),
}

/**
 * S162 — **a narrator route, as far as the arm is concerned** (CLAUDE.md *The three routes*). Each route
 * has its own default arm ([ArmRails.defaultFor]) because each model earns its own rails: Apple's
 * `SystemLanguageModel` serves the web generator and iOS, Bonsai serves Android.
 */
enum class ModelRoute { APPLE, BONSAI }

/**
 * S112 — which opener system prompt an arm feeds.
 *
 * Every entry names a **constant in [BonsaiPrompts]** rather than assembling a prompt here, so the
 * text of an arm is greppable, diffable and byte-stable across sessions — the same reason
 * [BonsaiPrompts.OPENER_SYSTEM_V9] survives its own replacement.
 *
 * The order is the kickoff's: cheapest-to-justify first. A subtraction is *cheap to justify* when
 * the thing removed is already measured inert on the model it was built for.
 */
@Serializable
enum class OpenerRail(
    val system: String,
    /**
     * S148 — the [BonsaiPrompts.plainTask] shape this rail's user message takes. Lives on the rail
     * so one value sets both halves of the prompt: arm A changes both and must not be able to change
     * only one (S123: *a system prompt and its user message can disagree*).
     */
    val story: BonsaiPrompts.TaskStory = BonsaiPrompts.TaskStory.SLOTS,
    /**
     * S152 — whether the country line keeps *"Lean into what is particular to here."* It is the one
     * clause of the prompt with no recorded origin on any model (`docs/notes/prompt-anatomy.md` U2),
     * and it lives in the user message, so the rail carries it for the same reason it carries [story].
     */
    val countryLean: Boolean = true,
    /** S153 — whether the country line keeps *"You are in {country}."* (U1). User message, so the rail carries it like [countryLean]. */
    val countryName: Boolean = true,
    /** S153 — whether the weather block keeps *"Let the weather be something you felt at one stop, not recited."* (U9). */
    val weatherFelt: Boolean = true,
    /** S162 — whether the weather block feeds only the temperature now (no *feels like*, no high/low). */
    val weatherOneFigure: Boolean = false,
    /** S173 — whether the weather block feeds no temperature at all (condition words and date only). */
    val weatherNoFigure: Boolean = false,
    /**
     * S163 — whether every fed line carries its distance from the anchor in words (*"close by"*, *"further
     * out"*, *"a long way out"*: `stopDistanceWords`). User message, so the rail carries it like [weatherOneFigure].
     */
    val stopDistance: Boolean = false,
) {
    /** S111's arm, and Bonsai's. `BAN_ENUMERATED`, the short-note framing, the scoping rule, all of it. */
    V11(BonsaiPrompts.OPENER_SYSTEM_V11),

    /**
     * v11 minus the ban's **list of nouns**, nothing else touched.
     *
     * Cheapest to justify: S92 ran this removal on Bonsai over n=20 against a 100-record corpus and
     * measured **no effect** — invented artefacts 31% → 25%, inside the noise. It was reverted there
     * because a removal the read does not earn goes back ([[feedback-removal-establishes-cause]]),
     * not because it was shown to be load-bearing. On a model with different failure modes it is
     * untested, and a list of nouns handed to a model is a list of nouns it will use.
     */
    V11_BAN_PLAIN(BonsaiPrompts.OPENER_SYSTEM_V11_BAN_PLAIN),

    /**
     * v11 minus the **short-note framing** — *"a few short lines… not a diary… Short and true, never
     * long and embroidered."*
     *
     * The most Bonsai-specific paragraph in the prompt. S70's whole thesis is that Bonsai fails
     * *florid-and-won't-stop*, so this is **the** Bonsai adaptation rather than E2B residue — and
     * S111 measured Apple's openers at **half the length** (median 103 words against 213) naming
     * **half as many** fed items (1 against 2). An anti-florid rail aimed at a model that is already
     * terse is the textbook case of a compensation rail hindering the arm it was ported into.
     *
     * Watch what else it was holding up ([[project-directives-do-double-duty]]): `ends_clean` is
     * Apple's one clean win at 8/8, and the closing *"Keep it tight and finish your sentences"* is a
     * different clause that this arm does **not** remove.
     */
    V11_NO_SHORT_NOTE(BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE),

    /**
     * S121 — **[V11_NO_SHORT_NOTE]'s cap removed, its FLOOR kept.** See
     * [BonsaiPrompts.PART_PICTURE_FLOOR] for the mechanism and the evidence.
     *
     * The composite arm subtracted the short-note paragraph whole, and it was doing two jobs. The cap
     * is what S120 earned the right to drop (median 94 → 122.5 words); the floor — *"enough that
     * someone reading it could picture where you'd been"* — is what stopped an 18-word errand, and it
     * left with it. This rail keeps the win and restores the floor, and it adds **no length
     * instruction** ([[feedback-rails-must-be-earned]]).
     */
    V11_PICTURE_FLOOR(BonsaiPrompts.OPENER_SYSTEM_V11_PICTURE_FLOOR),

    /**
     * S148 arm A · **no slots** — [V11_NO_SHORT_NOTE] (the default's rail) with *"three stops, two
     * or three sentences each"* replaced by *"from setting out to coming home"* in BOTH the system
     * close and the task. The slot template is the diagnosed cause of one-paragraph-per-place
     * (`docs/plans/session-148-story-arms.md` §2). `Keep it tight` stays: the count also bounded
     * length, and a runaway is list mode (S113).
     */
    V11_NO_SHORT_NOTE_NO_SLOTS(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_NO_SLOTS,
        BonsaiPrompts.TaskStory.NO_SLOTS,
    ),

    /**
     * S148 arm B · **carried** — [V11_NO_SHORT_NOTE]'s system prompt byte-exact, and one sentence
     * added to the task asking what joins the stops. **Ungated**: *"how you got there"* names no
     * typed channel, so read it for invented transport and reasons ([[project-rotate-gated-cells]]).
     */
    V11_NO_SHORT_NOTE_CARRIED(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE,
        BonsaiPrompts.TaskStory.CARRIED,
    ),

    /**
     * S148 cycle 2 · **arc, three stops** — A's arc and B's carry sentence composed, the count KEPT and
     * only *"two or three sentences each"* removed. Cycle 1's A, unbounded, inventoried the feed; this
     * asks whether the per-stop QUOTA, not the count, is what stacks one paragraph per place.
     */
    V11_NO_SHORT_NOTE_ARC_THREE(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_ARC_THREE,
        BonsaiPrompts.TaskStory.ARC_THREE,
    ),

    /**
     * S148 cycle 3 · **joined** — [V11_NO_SHORT_NOTE_ARC_THREE] without *"from setting out to coming
     * home"*, which closed 11 of 12 openers on home. The count and the carry sentence stay.
     */
    V11_NO_SHORT_NOTE_JOINED(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED,
        BonsaiPrompts.TaskStory.JOINED,
    ),

    /**
     * S149 · **joined, past** — [V11_NO_SHORT_NOTE_JOINED]'s system prompt byte-exact, and the task's
     * *"The day is done:"* removed (the tense kept). See [BonsaiPrompts.TaskStory.JOINED_PAST].
     */
    V11_NO_SHORT_NOTE_JOINED_PAST(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED,
        BonsaiPrompts.TaskStory.JOINED_PAST,
    ),

    /**
     * S151 · **joined-past, loose** — [V11_NO_SHORT_NOTE_JOINED_PAST]'s task byte-exact, and the system
     * close without *"Keep it tight"*. See [BonsaiPrompts.PART_CLOSE_JOINED_LOOSE].
     */
    V11_NO_SHORT_NOTE_JOINED_PAST_LOOSE(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_LOOSE,
        BonsaiPrompts.TaskStory.JOINED_PAST,
    ),

    // ── S152 — **the anatomy's removal arms** (`docs/notes/prompt-anatomy.md` §4). Each is
    // [V11_NO_SHORT_NOTE_JOINED_PAST] with ONE clause gone, the four the anatomy found not understood
    // (a leftover cap, a cap phrase, an untraced line, a clause naming its own failure) plus the two
    // with a measured cost (invented compass bearings, the eat-rule bleed). Built, tested, OFF.

    /** Without *"how you got there"* in the carry sentence. See [BonsaiPrompts.TaskStory.JOINED_PAST_NO_ROUTE]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_NO_ROUTE(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_ROUTE,
    ),

    /** Without *"rather than a list of places"*. See [BonsaiPrompts.TaskStory.JOINED_PAST_NO_LIST]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_NO_LIST(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_LIST,
    ),

    /** Without the task's copy of the eat rule. See [BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_NO_EAT(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT,
    ),

    /** Without *"A short true note beats a rich made-up one."* See [BonsaiPrompts.PART_GROUND_TAIL_NO_SHORT_TRUE]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_NO_SHORT_TRUE(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_NO_SHORT_TRUE,
        BonsaiPrompts.TaskStory.JOINED_PAST,
    ),

    /** Without *"— that is enough"*. See [BonsaiPrompts.PART_GROUND_HEAD_NO_ENOUGH]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_NO_ENOUGH(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_NO_ENOUGH,
        BonsaiPrompts.TaskStory.JOINED_PAST,
    ),

    /** Without *"Lean into what is particular to here."* — the country line stays. See [countryLean]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_NO_LEAN(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED,
        BonsaiPrompts.TaskStory.JOINED_PAST,
        countryLean = false,
    ),

    /**
     * S152 · **the bracket of the three inert removals** — [V11_NO_SHORT_NOTE_JOINED_PAST_NO_SHORT_TRUE],
     * [V11_NO_SHORT_NOTE_JOINED_PAST_NO_ENOUGH] and [V11_NO_SHORT_NOTE_JOINED_PAST_NO_EAT] composed. Each read
     * inert at n=12; a bracket cannot attribute, so a clean n≈30 drops all three and a regression bisects.
     */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT,
    ),

    // ── S153 — the anatomy, part 2: [V11_NO_SHORT_NOTE_JOINED_PAST_TRIM] with ONE inherited clause gone
    // (`docs/plans/session-153-anatomy-arms.md`). Built, tested, OFF.

    /** S153 · trim without the system's *"one day going by"* (S12). */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_DAY(
        BonsaiPrompts.OPENER_SYSTEM_JOINED_TRIM_NO_DAY,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT,
    ),

    /** S153 · trim without the system's *"and finish your sentences"* (S14). */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_FINISH(
        BonsaiPrompts.OPENER_SYSTEM_JOINED_TRIM_NO_FINISH,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT,
    ),

    /** S153 · trim without the words *"Rules, obey exactly:"* (S8), the split kept. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_RULES_HEAD(
        BonsaiPrompts.OPENER_SYSTEM_JOINED_TRIM_NO_RULES_HEAD,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT,
    ),

    /** S153 · trim without *"Stay to what you were given."* and *"If you weren't given it, leave it out."* (S2 + S6). */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_GROUND(
        BonsaiPrompts.OPENER_SYSTEM_JOINED_TRIM_NO_GROUND,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT,
    ),

    /** S153 · trim with the ban's list of nouns gone (S4 re-test). */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_BAN_PLAIN(
        BonsaiPrompts.OPENER_SYSTEM_JOINED_TRIM_BAN_PLAIN,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT,
    ),

    /** S153 · trim without the scoping rule (S9 re-test). */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SCOPING(
        BonsaiPrompts.OPENER_SYSTEM_JOINED_TRIM_NO_SCOPING,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT,
    ),

    /** S153 · trim without *"You are in {country}."* (U1) — the lean line stays. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_COUNTRY(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT,
        countryName = false,
    ),

    /** S153 · trim without the weather instruction line (U9) — the weather bullets stay. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_WEATHER_FELT(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.JOINED_PAST_NO_EAT,
        weatherFelt = false,
    ),

    /** S153 · trim without *"Write it in the past."* (U14). */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_PAST(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_NO_PAST,
    ),

    /** S153 · trim without *"Real specifics from what you were given, no generic scene-setting."* (U15). */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SPECIFICS(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_NO_SPECIFICS,
    ),

    /** S153 · trim without the task's *"Name the real places you went."* (U16). */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_NAME(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_NO_NAME,
    ),

    /** S153 · trim with the close's target gone (U18). See [BonsaiPrompts.CLOSE_FINISH_ONLY]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_CLOSE_TARGET(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_NO_CLOSE_TARGET,
    ),

    /**
     * S153 · **the confirm's bracket** — the ten removals that read inert at n=12, composed: S12, S14, S8, S2+S6,
     * S4's list on the system side; U16, U14, U15 in the task; U1 and U9 in the user message. Scoping (S9) is
     * held out: its one screen failure was the failure it exists for, and S120 screened it harmful too.
     */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM2(
        BonsaiPrompts.OPENER_SYSTEM_JOINED_TRIM2,
        BonsaiPrompts.TaskStory.TRIM2,
        countryName = false,
        weatherFelt = false,
    ),

    /** S153 · **not a removal** — trim with the carry fix. See [BonsaiPrompts.CARRY_ON_WAY]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY,
    ),

    /**
     * S162 · **no count** — [V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY] (the process arm) with *"three
     * stops"* removed from BOTH the system close and the task, and nothing else. See
     * [BonsaiPrompts.PART_CLOSE_JOINED_NO_COUNT] (`docs/plans/session-162-kickoff.md`). Built, tested, OFF.
     */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_NO_COUNT(
        BonsaiPrompts.OPENER_SYSTEM_JOINED_TRIM_NO_COUNT,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY_NO_COUNT,
    ),

    // ── S162 — the play's three fixes (`docs/plans/session-162-play-fixes.md`). Each is the process arm,
    // [V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY], with ONE thing changed. Built, tested, OFF.

    /** S162 · **one figure** — the weather block feeds the temperature now only. See [weatherOneFigure]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY,
        weatherOneFigure = true,
    ),

    /** S162 · **no "then stop"** in the task's close. See [BonsaiPrompts.CLOSE_NO_THEN_STOP]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_NO_THEN_STOP(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY_NO_THEN_STOP,
    ),

    /** S162 · **no "on the way"** in the carry sentence. See [BonsaiPrompts.TaskStory.TRIM_NO_ROUTE]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_ROUTE(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_NO_ROUTE,
    ),

    // ── S163 — the planned day (`docs/plans/session-163-distance-arm.md`). Each is the Apple default's bench twin,
    // [V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE], with the distance feed, the plan sentence, or both.
    // Two parts and three arms so the composite can be attributed (S91). Built, tested, OFF.

    /** S163 · **distance** — every fed line tagged with how far it is, in words. See [stopDistance]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY,
        weatherOneFigure = true,
        stopDistance = true,
    ),

    /** S163 · **plan** — the task gains [BonsaiPrompts.PLAN_DAY]; no distances fed. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_PLAN(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY_PLAN,
        weatherOneFigure = true,
    ),

    /** S163 · **distance + plan** — option 1 as the user chose it: the information and the ask, composed. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY_PLAN,
        weatherOneFigure = true,
        stopDistance = true,
    ),

    // ── S165 — how it went and reactions (`docs/plans/session-165-how-it-went.md`). Both are distance + plan with
    // [BonsaiPrompts.WENT_REACT] in the task; the second also drops the system's two grounding lines (S153's
    // [BonsaiPrompts.OPENER_SYSTEM_JOINED_TRIM_NO_GROUND]), since the user allowed invention (S165) and *"If you
    // weren't given it, leave it out"* forbids the invented wait the sentence asks for. Built, tested, OFF.

    /** S165 · **went** — distance + plan, the task gains [BonsaiPrompts.WENT_REACT]. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY_PLAN_WENT,
        weatherOneFigure = true,
        stopDistance = true,
    ),

    /** S165 · **went, speculate** — [V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT] without the grounding lines. */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT_NO_GROUND(
        BonsaiPrompts.OPENER_SYSTEM_JOINED_TRIM_NO_GROUND,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY_PLAN_WENT,
        weatherOneFigure = true,
        stopDistance = true,
    ),

    /**
     * S166 · **hook** — distance + plan, the task gains [BonsaiPrompts.WENT_HOOK]: the carry pointed at the feed, no ask
     * for feeling (`docs/plans/session-166-hook-arm.md`). Grounding lines kept. Built, tested, OFF.
     */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_HOOK(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY_PLAN_HOOK,
        weatherOneFigure = true,
        stopDistance = true,
    ),

    /**
     * S173 · **no figure** — distance + plan with no temperature fed: the °C arm's removal, the trial's last carried
     * item (`docs/plans/session-173-celsius-arm.md`). Everything else is reach's rail. Built, tested, OFF.
     */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_NO_FIGURE(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY_PLAN,
        weatherOneFigure = true,
        weatherNoFigure = true,
        stopDistance = true,
    ),

    /**
     * S175 · **the default, no figure** — [V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE] (the Apple default's
     * rail) with no temperature fed, and nothing else: S173's removal measured on the default's own base
     * (`docs/plans/session-175-default-nofigure.md`). **ON in [ArmRails.APPLE_DEFAULT] since S175** (user).
     */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY,
        weatherOneFigure = true,
        weatherNoFigure = true,
    ),

    /**
     * S176 · **no "last"** — [V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE] (the Apple default's rail) with
     * the close's *"your last sentence"* → *"every sentence"*, and nothing else (`docs/plans/session-176-stock-close.md`).
     * Built, tested, OFF.
     */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_NO_LAST(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY_NO_LAST,
        weatherOneFigure = true,
        weatherNoFigure = true,
    ),

    /**
     * S176 · **place detail** — the Apple default's rail with the close aimed at *"one detail of a place you went"*, and
     * nothing else (`docs/plans/session-176-stock-close.md`). Built, tested, OFF.
     */
    V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_PLACE_DETAIL(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM,
        BonsaiPrompts.TaskStory.TRIM_ON_WAY_PLACE_DETAIL,
        weatherOneFigure = true,
        weatherNoFigure = true,
    ),

    /** S148 cycle 2 · **arc, a few stops** — [V11_NO_SHORT_NOTE_ARC_THREE] with a softer bound. */
    V11_NO_SHORT_NOTE_ARC_FEW(
        BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_ARC_FEW,
        BonsaiPrompts.TaskStory.ARC_FEW,
    ),

    /**
     * v11 minus the **scoping rule** — the first "Rules, obey exactly" bullet permitting a listing's
     * own name and telling the model what to do with a description that names the town.
     *
     * Built for a bind that is a property of the DATA, not the model: 18% of fed descriptions carry a
     * banned town phrase (S85), so on one listing in five no option obeys every instruction. That
     * bind exists on this arm too, which is why this is the **most expensive to justify** of the
     * three and goes last. It is here because the kickoff names it and because the S111 leaks are the
     * answer's own unit stated outright — a *rule-following* failure, which is the failure mode a
     * competing instruction produces.
     */
    V11_NO_SCOPING(BonsaiPrompts.OPENER_SYSTEM_V11_NO_SCOPING),

    /**
     * **The bracket, not an arm.** Conceit, grounding, the one leak rule, finish your sentences —
     * every compensation rail gone at once.
     *
     * It cannot attribute anything, and it is not reported as if it could. What it can do is say
     * whether the direction is worth walking at all: if the maximal subtraction moves nothing, the
     * one-at-a-time arms below it are measuring inside noise and the session's answer is *"the rails
     * are inert on this model, in both directions"*. If it moves something, it says how much there is
     * to find and the one-at-a-time arms say where.
     */
    MINIMAL(BonsaiPrompts.OPENER_SYSTEM_MINIMAL),
}

/**
 * S112 — **a game that could not be played, kept.**
 *
 * Both batch loops discard a failed game's record (*"don't pollute the baseline with a half-run"*),
 * which is right for the corpus and wrong for the read: S111's headline row is **8 of 10 games ran**,
 * and the two that did not left nothing on disk at all. The count came off console scrollback, which
 * is the thing S110's rule says not to trust — *an asserted interval is not a measured one; take it
 * from the artefacts*.
 *
 * So the partial record still goes nowhere, and this one line per failure is written beside the batch
 * instead. It is deliberately tiny: which anchor, which failure, and — the quantity S111 needed and
 * did not have — how big the prompt was when it broke.
 */
@Serializable
data class BatchFailure(
    @SerialName("anchor_label") val anchorLabel: String,
    /** The exception's own message, verbatim. `CONTEXT WINDOW EXCEEDED — …` names itself. */
    val error: String,
    @SerialName("error_type") val errorType: String?,
    /** Total prompt chars, or null if the game died before a prompt was built. */
    @SerialName("prompt_chars") val promptChars: Int? = null,
    @SerialName("arm_rails") val armRails: ArmRails = ArmRails.BASELINE,
    /** S179 — a game lost to the agentic arm's pass 1 keeps every call it made: the query that tripped it (§5). */
    val agentic: AgenticRecord? = null,
    /** S179 — the agentic arm's pass-2 message, when the game was lost in pass 2 (null on a pass-1 loss and every other arm). */
    @SerialName("user_message") val userMessage: String? = null,
)
