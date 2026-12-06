package uk.co.zlurgg.narrator

import kotlinx.serialization.Serializable
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.WikiSection

/**
 * The Bonsai-tuned scaffolds, ported BYTE-EXACT from the host harness
 * (`~/StudioProjects/quant-spike/tune_opener_v5.py`).
 *
 * These are the *adaptation layer* in the Track-B spine — the part that belongs to the model rather
 * than to the game. They are deliberately kept apart from [uk.co.zlurgg.harness.Prompts], which
 * holds the E2B-tuned personas: those two sets were tuned against different models' failure modes
 * and must not drift into each other ([[feedback-subtract-dont-port-for-new-model]]).
 *
 * **Do not edit these strings to "improve" them.** v9 is the end of a measured lineage
 * (v4 → v5 → v6 → v7 → v9, S70/S77) and the grounds for adopting it are *ending variety* and
 * *termination*, both of which replicated on held-out anchors. Its naming advantage did NOT
 * replicate, and at n=10 anchors any naming difference under ~20pp is noise
 * ([[feedback-fresh-anchors-each-pass]]) — so a change made because an opener "didn't name enough"
 * is almost certainly fitting the sample. Tune host-side on a fresh draw, then port.
 *
 * Two clauses that look decorative and are not ([[project-directives-do-double-duty]]):
 *  - "one day going by" carries the story ARC. v4 scripted a "head home" close which did the same
 *    job; dropping it without this regressed the opener into a gazetteer.
 *  - "Real specifics from what you were given" is a REGISTER instruction in disguise — it selects a
 *    reportorial voice in which naming a place is idiomatic. Removing it dropped naming ~15–20pp
 *    uniformly across every slice.
 *
 * **The game runs [OPENER_SYSTEM_V10], not v9** (S86). v9 stays byte-exact as the lineage's last
 * measured point and as the one-line revert. The para above still holds: v10's two deltas are a
 * response to a *measured* prompt/data collision (S85), not to an opener that "didn't name enough".
 */
object BonsaiPrompts {

    /**
     * S92 arm 2 — **the enumerated ban, which may be a vocabulary handout wearing a prohibition's
     * clothes.** [BAN] selects which one [OPENER_SYSTEM_V11] carries.
     *
     * The system prompt forbids *"no made-up dishes, **signs**, **notices**, **dates**, addresses,
     * **prices**, or history"*. The openers then invent, across the recorded corpus: **signs** (*a sign
     * that said "Crawford Co-op, 1909"*, *The sign said "No Trespassing."*), **notices and playbills**
     * (*"Summer Revue: August 20"*), **dates** (*"a cold April day"* on 20 August), **prices** (*M$6*,
     * *Rp120*), and **history** (*"the dates of the 1968 protests"*). That is the ban's own list, in the
     * ban's own order.
     *
     * **The prior is strong and it is this project's own.** S86 traced a `French` leak to the country
     * rail that named the term it forbade ([[feedback-prompts-instruct-not-explain]]); S90's rotation
     * rule is the same mechanism stated positively — *a list of nouns handed to this model is a list of
     * nouns it will use*, which is why [MADE] lost *"made, dug, brewed or built"* and no rotation cell
     * enumerates. The ban has never been tested against that rule.
     *
     * **The arm removes the enumeration and keeps the rule**, one clause, nothing else touched — and
     * note the general instruction is already stated twice in this same paragraph (*"Stay to what you
     * were given"*, *"If you weren't given it, leave it out"*), so nothing is lost by dropping the list.
     * This is a **removal**, which is the only move that establishes cause
     * ([[feedback-removal-establishes-cause]]): presence of the enumeration alongside the invention is
     * 100% by construction and shows nothing.
     *
     * **Count, over both arms:** invented signs · quoted documents · prices · clock times · dates that
     * contradict the fed date. Five counters, one arm. On the S92 corpus these run 1–2 per ten openers,
     * so **n=10 will not settle it** — read the direction and be honest about the width.
     *
     * If they fall, we have been prompting for the failure we were policing. If they hold, the
     * enumeration is inert, the invention is the 1-bit floor S77 suspected, and the ban can be shortened
     * anyway for the prompt budget.
     *
     * ## RUN AND REVERTED — the enumeration is INERT, and the target was misdescribed
     *
     * Two fresh batches on [BAN_PLAIN] (n=20), read against every prior record carrying the enumeration
     * (n=100). The departure from the both-sides-on-one-draw rule was deliberate and declared: for an
     * event this rare a 10-record paired baseline is *weaker* than a 100-record multi-draw corpus.
     *
     * | | enumerated (n=100) | bare rule (n=20) |
     * |---|---|---|
     * | **any** invented artefact | 31% | 25% |
     * | invented document (sign/plaque/notice/quote) | 21% | 15% |
     * | invented content (a number not in the feed) | 12% | 15% |
     * | month contradicting the fed date | 3% | 0% |
     *
     * Expected 6.2 flagged records under the baseline rate, observed 5. **No effect**, and no cost
     * either — stops 27 and 28 of a possible 30, `ends_clean` 19/20. The removal is therefore reverted
     * ([[feedback-removal-establishes-cause]] applies symmetrically); [BAN_PLAIN] stays byte-exact so
     * the numbers remain reproducible, and the prompt-budget argument is not worth 14 tokens against a
     * standing rule when the budget is not binding (S83: 1,303 tokens, prefill 40%).
     *
     * **The target was misdescribed, which is the finding worth carrying.** Checking every flagged item
     * against the prompt that produced it, almost all of the "invented" facts were **fed**: `1945`,
     * `1738`, `1956`, `1886`, `Quaker Oats`, `The Oldest House`, `manatee`, `Kayak fishing`. The model
     * is not fabricating content — it is wrapping **true fed material in an invented DOCUMENT**: *"a
     * wooden plaque said '1738 – First free black settlement in America'"*, *"the academy sign, the one
     * that said 1956"*. Genuinely invented content runs at **12%**, not the 31% a naive regex reports.
     * So a future arm should target the *framing device*, not the facts — and it must be sized for a
     * ~21% base rate, which n=10 cannot see.
     *
     * **The noise floor, measured incidentally and the most useful number here:** the two arm batches
     * ran the identical prompt on consecutive draws and produced **17 then 28 similes** per ten openers,
     * a 65% swing. Any future opener arm resting on a count of a stylistic feature at n=10 is unreadable
     * by construction.
     */
    private const val BAN_ENUMERATED: String =
        "Do not invent anything else: no made-up dishes, signs, notices, dates, addresses, prices, " +
            "or history. "

    /** S92 arm 2 — the rule without its list of nouns. */
    private const val BAN_PLAIN: String = "Do not invent anything else. "

    /** The ban [OPENER_SYSTEM_V11] carries. [BAN_ENUMERATED] is the measured base; [BAN_PLAIN] is the arm. */
    private const val BAN: String = BAN_ENUMERATED

    /**
     * v11 system = v9 with the town ban SCOPED, the listing name explicitly permitted, and the two
     * remaining **E2B-era rails subtracted** (S86).
     *
     * Two changes in one arm, by the user's S86 steer — *"strip out all the tuning that was for E2B;
     * it's not relevant to Bonsai and is actively hindering us"*, on the principle **simple is
     * better, let the model do the work**. Running them together is defensible because three of the
     * four subtractions are *measured inert* (below), so they cannot plausibly carry the read;
     * if this arm regresses, bisect on the scoping half first.
     *
     * ## (a) The scoping — the derive-vs-hand line as an instruction
     *
     * A rule can only be as general as the thing it is answering, so the thing it is answering is a
     * corpus measurement, not a case: **18% of 331 fed descriptions across 17 anchors carry a banned
     * town phrase** (S85), while the same message says *"Stay to what you were given"* and *"Do not
     * invent anything else"*. On roughly one listing in five **no option obeys every instruction** —
     * quote it and break a rule, paraphrase it and lose the pin, or drop the stop. Paraphrase is the
     * measured escape and the expensive one, because a paraphrased pin becomes a FALSE pin (S84's
     * guesser-eval pilot). The user's line (S85-close): *"if we risk leaking info that's acceptable
     * — we want the user to be able to get the answer, we just don't want to hand it to them."*
     *
     * So: a new FIRST rule permits the listing's own name and says what to do with a description
     * that names the town (take the name, drop that part — the load-bearing half, since the observed
     * failure is dropping the whole line), and the ban gains "yourself". Nothing is lost from the
     * ban: town, city, country, language and what-language-is-this all still stand.
     *
     * Both clauses are stated over *"the names in the list"* and *"its description"* — properties of
     * whatever listing arrives, never of a place. Nothing here is tailored to an anchor, and nothing
     * should be: a fix that needs a place's name is a fix that stopped generalising
     * ([[feedback-fresh-anchors-each-pass]]).
     *
     * ## (b) The E2B subtractions — both measured on the 60 recorded Bonsai candidates
     *
     *  - **`It is one day out — never write "the next day"`.** Origin: E2B, S66 pass-2, where a
     *    multi-day bleed appeared when the rail was dropped. On Bonsai the `next_day` flag fires
     *    **0/60**, and so do *"next morning"*, *"the following day"*, *"second day"*, *"day two"*.
     *  - **`never judge it ("lovely", "amazing", "the best")`.** Origin: E2B, S66 pass-2, where
     *    dropping a verdict-word blocklist brought back *"a good meal"* / *"amazing"*. On Bonsai the
     *    three banned words fire **0/60** — and so do eleven unbanned synonyms (`good`, `great`,
     *    `nice`, `beautiful`, `excellent`, `wonderful`, `perfect`, `charming`, `stunning`,
     *    `delicious`, `impressive`), with controls firing normally (`the` 60/60, `quiet` 37).
     *    **A three-token ban cannot suppress eleven words it never names**, so the likeliest reading
     *    is that Bonsai simply lacks E2B's editorialising failure mode.
     *
     *    It also did active harm. E2B's wording banned a *stance* — "never a verdict **on it**", with
     *    examples carrying sentence frames (*"it was lovely"*, *"a good meal"*). S70's compression to
     *    three bare quoted words turned a stance ban into a **vocabulary** ban, so a fed description
     *    reading *"One of the best new bakeries"* contained a forbidden *string* and the whole line
     *    looked unusable. Nobody decided that; it fell out of a rewording.
     *
     * ## What is NOT subtracted, and why ([[project-directives-do-double-duty]])
     *
     * The short-note purpose framing (S70) and *"one day going by"* (S77) stay. They look like
     * decoration and are not: S70's whole thesis is that Bonsai fails florid-and-won't-stop, so the
     * short-note frame is *the* Bonsai adaptation rather than E2B residue; and the arc clause is what
     * stops the opener regressing into a gazetteer. Neither scripts content — both select a shape and
     * let the model fill it, which is the principle, not a violation of it.
     */
    const val OPENER_SYSTEM_V11: String =
        "You are Pip. You really go out into the world, then come home and jot down the day — " +
            "never \"imagined\" or \"dreamed\". You were there.\n" +
            "\n" +
            "You are writing a few short lines about your day, like a note to yourself — not a diary " +
            "and not every detail. A few stops, briefly told, in your own plain words: just enough " +
            "that someone reading it could picture where you'd been. Short and true, never long and " +
            "embroidered.\n" +
            "\n" +
            "Stay to what you were given. Name the real places below, by their names — that is enough. " +
            BAN + "If you ate, eat only at the places listed to eat — don't turn another stop " +
            "into a meal. If you weren't given it, leave it out. A short true note beats a rich " +
            "made-up one.\n" +
            "\n" +
            "Rules, obey exactly:\n" +
            "- The names in the list are yours to write, exactly as given — a place's own name is " +
            "never off limits. If its description names the town, write the place and leave that " +
            "part out.\n" +
            "- Never write the name of the town, city, country, or language yourself, and never say " +
            "what language anything is written in.\n" +
            "\n" +
            "Three stops, two or three sentences each, one day going by. Keep it tight and finish " +
            "your sentences."

    // ── S112 — v11 TAKEN APART, so an arm can subtract one piece of it ────────────────────────────
    //
    // [OPENER_SYSTEM_V11] above is left as a literal on purpose: it is the reference every number
    // since S86 was measured under, and a refactor that rebuilt it from parts would put that whole
    // corpus one silent typo away from being misattributed. So the parts are declared separately and
    // `OpenerRailPartsTest` asserts they reassemble into it **byte for byte**. That test is the
    // instrument here — a mechanical decomposition's failure mode is a value that changes and still
    // compiles, so it gets a differential against the thing it claims to reproduce (S111).
    //
    // Each variant below is v11 with exactly ONE part swapped or dropped, because only removing an
    // element establishes that it caused anything ([[feedback-removal-establishes-cause]]).

    /** v11 ¶1 — the conceit. In every variant, including [OPENER_SYSTEM_MINIMAL]. */
    internal const val PART_CONCEIT: String =
        "You are Pip. You really go out into the world, then come home and jot down the day — " +
            "never \"imagined\" or \"dreamed\". You were there.\n"

    /**
     * v11 ¶2 — **the short-note framing** (S70). The most Bonsai-specific paragraph in the prompt:
     * its whole reason is that Bonsai fails florid-and-won't-stop.
     */
    internal const val PART_SHORT_NOTE: String =
        "\n" +
            "You are writing a few short lines about your day, like a note to yourself — not a diary " +
            "and not every detail. A few stops, briefly told, in your own plain words: just enough " +
            "that someone reading it could picture where you'd been. Short and true, never long and " +
            "embroidered.\n"

    /**
     * S121 — **v11 ¶2 with the CAP removed and the FLOOR kept.**
     *
     * [PART_SHORT_NOTE] does double duty ([[project-directives-do-double-duty]]) and
     * [V11_NO_SHORT_NOTE] drops both halves at once:
     *
     *  - a **cap** — *"a few short lines"*, *"briefly told"*, *"Short and true, never long and
     *    embroidered"* — the Bonsai anti-florid rail S120 measured as the one helpful subtraction
     *    on this model (median 94 → 122.5 words);
     *  - a **floor** — *"enough that someone reading it could picture where you'd been"* — a
     *    SUFFICIENCY standard, which is the only clause in the prompt that says a stop must carry
     *    enough to place it.
     *
     * S121's composite arm dropped the paragraph whole and the floor went with it: the rotation's
     * `EATEN`/`DID` cells produced **18-, 27- and 36-word** openers — three stops obeyed as one short
     * sentence each, which satisfies *"three stops"* and answers the game's actual question with
     * nothing. Mush is the enemy ([[feedback-answer-leak-definition]]), so the tail matters more than
     * the median, and the medians were healthy (118–166 by cell).
     *
     * **This is a cause fix, not a length rail.** No minimum word count, no *"write more"* — that
     * would be a rail masking a symptom ([[feedback-rails-must-be-earned]]). It restores the one
     * clause that was already doing the job and drops only the three that cap length. *"just enough"*
     * becomes *"enough"* because *"just enough"* reads as a cap too.
     */
    internal const val PART_PICTURE_FLOOR: String =
        "\n" +
            "You are writing about your day, like a note to yourself — not a diary and not every " +
            "detail. A few stops, in your own plain words: enough that someone reading it could " +
            "picture where you'd been.\n"

    /** v11 ¶3, up to the ban. */
    private const val PART_GROUND_HEAD: String =
        "\n" +
            "Stay to what you were given. Name the real places below, by their names — that is enough. "

    /** v11 ¶3, after the ban. */
    private const val PART_GROUND_TAIL: String =
        "If you ate, eat only at the places listed to eat — don't turn another stop " +
            "into a meal. If you weren't given it, leave it out. A short true note beats a rich " +
            "made-up one.\n"

    /**
     * S152 — [PART_GROUND_HEAD] without *"— that is enough"*. A cap phrase left inside the naming
     * sentence; the short-note cap it belongs with was removed at S120 on Apple evidence, and this
     * one never was (`docs/notes/prompt-anatomy.md` §4, rank 4).
     */
    internal const val PART_GROUND_HEAD_NO_ENOUGH: String =
        "\n" +
            "Stay to what you were given. Name the real places below, by their names. "

    /**
     * S152 — [PART_GROUND_TAIL] without *"A short true note beats a rich made-up one."* — the
     * short-note family's last sentence, left behind when S120/S121 dropped ¶2 (anatomy §4, rank 1).
     */
    internal const val PART_GROUND_TAIL_NO_SHORT_TRUE: String =
        "If you ate, eat only at the places listed to eat — don't turn another stop " +
            "into a meal. If you weren't given it, leave it out.\n"

    /** v11's rules header. */
    private const val PART_RULES_HEAD: String = "\nRules, obey exactly:\n"

    /**
     * v11's FIRST rule — **the scoping** (S86). Permits a listing's own name and says what to do with
     * a description that names the town.
     */
    internal const val PART_SCOPING: String =
        "- The names in the list are yours to write, exactly as given — a place's own name is " +
            "never off limits. If its description names the town, write the place and leave that " +
            "part out.\n"

    /**
     * v11's SECOND rule — **the leak rule**, the one invariant the game is measured on. Byte-exact in
     * every variant including [OPENER_SYSTEM_MINIMAL]: an arm that weakened it would be measuring a
     * different game, not a subtracted rail.
     */
    internal const val PART_LEAK_RULE: String =
        "- Never write the name of the town, city, country, or language yourself, and never say " +
            "what language anything is written in.\n"

    /** v11's closing shape line. `Keep it tight` is length; `finish your sentences` is termination. */
    internal const val PART_CLOSE: String =
        "\n" +
            "Three stops, two or three sentences each, one day going by. Keep it tight and finish " +
            "your sentences."

    /**
     * S148 arm A — [PART_CLOSE] with the **slot template** taken out: *"Three stops, two or three
     * sentences each"* becomes the day's arc. The length and termination halves stay byte-exact,
     * because the count was also the thing bounding length (S113: *a runaway is list mode*) and
     * `Keep it tight` is the half that still does that job ([[project-directives-do-double-duty]]).
     * Paired with [TaskStory.NO_SLOTS] so the system prompt and the user message agree (S123).
     */
    internal const val PART_CLOSE_NO_SLOTS: String =
        "\n" +
            "One day going by, from setting out to coming home. Keep it tight and finish " +
            "your sentences."

    /**
     * S148 cycle 2 — arm A's arc with the count KEPT and only the per-stop sentence quota gone. Cycle 1's
     * no-slots arm, unbounded, inventoried the feed (named median 2 → 10), so the count was the bound.
     */
    internal const val PART_CLOSE_ARC_THREE: String =
        "\n" +
            "Three stops, one day going by, from setting out to coming home. Keep it tight and finish " +
            "your sentences."

    /** S148 cycle 2 — [PART_CLOSE_ARC_THREE] with a softer bound; the pair isolates the count. */
    internal const val PART_CLOSE_ARC_FEW: String =
        "\n" +
            "A few stops, one day going by, from setting out to coming home. Keep it tight and finish " +
            "your sentences."

    /**
     * S148 cycle 3 — [PART_CLOSE_ARC_THREE] without the scripted endpoint. *"from setting out to coming
     * home"* became a constant ending (11/12 closed on home), so this is the subtraction that tests it.
     */
    internal const val PART_CLOSE_JOINED: String =
        "\n" +
            "Three stops, one day going by. Keep it tight and finish your sentences."

    /**
     * S151 — [PART_CLOSE_JOINED] without *"Keep it tight"*. The G3 read sorted the batch's list-like
     * openers as its SHORT draws (all ≤ 85 words; every story ≥ 113), and repeat seeds on the same
     * frozen inputs came back longer and joined up. The count (*three stops*) stays as the length
     * bound and *finish your sentences* stays as termination ([[project-directives-do-double-duty]]).
     */
    internal const val PART_CLOSE_JOINED_LOOSE: String =
        "\n" +
            "Three stops, one day going by. Finish your sentences."

    /** The parts, in v11's order, with [ban], [close] and the two optional pieces selectable. */
    private fun assemble(
        ban: String = BAN,
        note: String? = PART_SHORT_NOTE,
        scoping: Boolean = true,
        close: String = PART_CLOSE,
        groundHead: String = PART_GROUND_HEAD,
        groundTail: String = PART_GROUND_TAIL,
        rulesHead: String = PART_RULES_HEAD,
    ): String =
        PART_CONCEIT +
            (note ?: "") +
            groundHead + ban + groundTail +
            rulesHead + (if (scoping) PART_SCOPING else "") + PART_LEAK_RULE +
            close

    /** S112 — v11 reassembled from its parts. Asserted byte-equal to [OPENER_SYSTEM_V11]. */
    internal val OPENER_SYSTEM_V11_REASSEMBLED: String get() = assemble()

    /** S112 arm — v11 with [BAN_PLAIN] for [BAN_ENUMERATED]. One clause, nothing else touched. */
    val OPENER_SYSTEM_V11_BAN_PLAIN: String = assemble(ban = BAN_PLAIN)

    /** S112 arm — v11 without [PART_SHORT_NOTE]. */
    val OPENER_SYSTEM_V11_NO_SHORT_NOTE: String = assemble(note = null)

    /**
     * S148 arm A — [OPENER_SYSTEM_V11_NO_SHORT_NOTE] (the default's rail) with [PART_CLOSE_NO_SLOTS]
     * for [PART_CLOSE]. One part swapped, nothing else touched.
     */
    val OPENER_SYSTEM_V11_NO_SHORT_NOTE_NO_SLOTS: String = assemble(note = null, close = PART_CLOSE_NO_SLOTS)

    /** S148 cycle 2 — the default's rail with [PART_CLOSE_ARC_THREE]. */
    val OPENER_SYSTEM_V11_NO_SHORT_NOTE_ARC_THREE: String = assemble(note = null, close = PART_CLOSE_ARC_THREE)

    /** S148 cycle 3 — the default's rail with [PART_CLOSE_JOINED]. */
    val OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED: String = assemble(note = null, close = PART_CLOSE_JOINED)

    /** S151 — the joined rail with [PART_CLOSE_JOINED_LOOSE]. */
    val OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_LOOSE: String = assemble(note = null, close = PART_CLOSE_JOINED_LOOSE)

    /** S152 — the joined rail with [PART_GROUND_HEAD_NO_ENOUGH]. */
    val OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_NO_ENOUGH: String =
        assemble(note = null, close = PART_CLOSE_JOINED, groundHead = PART_GROUND_HEAD_NO_ENOUGH)

    /** S152 — the joined rail with [PART_GROUND_TAIL_NO_SHORT_TRUE]. */
    val OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_NO_SHORT_TRUE: String =
        assemble(note = null, close = PART_CLOSE_JOINED, groundTail = PART_GROUND_TAIL_NO_SHORT_TRUE)

    /** S152 — the joined rail with BOTH residual caps gone: [PART_GROUND_HEAD_NO_ENOUGH] and [PART_GROUND_TAIL_NO_SHORT_TRUE]. */
    val OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM: String = assemble(
        note = null,
        close = PART_CLOSE_JOINED,
        groundHead = PART_GROUND_HEAD_NO_ENOUGH,
        groundTail = PART_GROUND_TAIL_NO_SHORT_TRUE,
    )

    // ── S153 — the anatomy, part 2 (`docs/plans/session-153-anatomy-arms.md`). Each is
    // [OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED_TRIM] with ONE inherited clause gone; [joinedTrim]
    // holds trim's parts so an arm can only move the one it names.

    /** [PART_CLOSE_JOINED] without *"one day going by"* (S12) — the task's arc sentence stays. */
    internal const val PART_CLOSE_JOINED_NO_DAY: String =
        "\n" +
            "Three stops. Keep it tight and finish your sentences."

    /** [PART_CLOSE_JOINED] without *"and finish your sentences"* (S14) — the task's close keeps termination. */
    internal const val PART_CLOSE_JOINED_NO_FINISH: String =
        "\n" +
            "Three stops, one day going by. Keep it tight."

    /** [PART_GROUND_HEAD_NO_ENOUGH] without *"Stay to what you were given."* (S2). */
    internal const val PART_GROUND_HEAD_NO_STAY: String =
        "\n" +
            "Name the real places below, by their names. "

    /** [PART_GROUND_TAIL_NO_SHORT_TRUE] without *"If you weren't given it, leave it out."* (S6). */
    internal const val PART_GROUND_TAIL_NO_LEAVE_OUT: String =
        "If you ate, eat only at the places listed to eat — don't turn another stop " +
            "into a meal.\n"

    /** [PART_RULES_HEAD] without its words (S8): the blank line stays, because S119 found the SPLIT does work and the words do not. */
    internal const val PART_RULES_HEAD_BARE: String = "\n"

    private fun joinedTrim(
        ban: String = BAN,
        scoping: Boolean = true,
        close: String = PART_CLOSE_JOINED,
        groundHead: String = PART_GROUND_HEAD_NO_ENOUGH,
        groundTail: String = PART_GROUND_TAIL_NO_SHORT_TRUE,
        rulesHead: String = PART_RULES_HEAD,
    ): String = assemble(ban, null, scoping, close, groundHead, groundTail, rulesHead)

    /** S153 — trim without *"one day going by"* in the close. */
    val OPENER_SYSTEM_JOINED_TRIM_NO_DAY: String = joinedTrim(close = PART_CLOSE_JOINED_NO_DAY)

    /** S153 — trim without *"and finish your sentences"*. */
    val OPENER_SYSTEM_JOINED_TRIM_NO_FINISH: String = joinedTrim(close = PART_CLOSE_JOINED_NO_FINISH)

    /** S153 — trim without the words *"Rules, obey exactly:"*. */
    val OPENER_SYSTEM_JOINED_TRIM_NO_RULES_HEAD: String = joinedTrim(rulesHead = PART_RULES_HEAD_BARE)

    /** S153 — trim without the grounding pair, S2 and S6, removed together (the kickoff's one arm). */
    val OPENER_SYSTEM_JOINED_TRIM_NO_GROUND: String =
        joinedTrim(groundHead = PART_GROUND_HEAD_NO_STAY, groundTail = PART_GROUND_TAIL_NO_LEAVE_OUT)

    /**
     * S162 — [PART_CLOSE_JOINED] without *"Three stops,"*: the count, and nothing else. S148 dropped it on
     * an older prompt and the opener inventoried (`named` 2 → 10, n=12); S161's play read every opener as
     * one paragraph per stop. *"Keep it tight"* and *"finish your sentences"* stay, so length and
     * termination keep their own clauses (S113: *the count does not bind a runaway*; S121: *a deleted cap
     * was doing the stopping*). Paired with [TaskStory.TRIM_ON_WAY_NO_COUNT] so both halves agree (S123).
     */
    internal const val PART_CLOSE_JOINED_NO_COUNT: String =
        "\n" +
            "One day going by. Keep it tight and finish your sentences."

    /** S162 — the process arm's system prompt with [PART_CLOSE_JOINED_NO_COUNT]. */
    val OPENER_SYSTEM_JOINED_TRIM_NO_COUNT: String = joinedTrim(close = PART_CLOSE_JOINED_NO_COUNT)

    /** S153 — trim with [BAN_PLAIN]: the ban's list of nouns gone (S4 re-test; S120 screened it with ¶2 in). */
    val OPENER_SYSTEM_JOINED_TRIM_BAN_PLAIN: String = joinedTrim(ban = BAN_PLAIN)

    /** S153 — trim without [PART_SCOPING] (S9 re-test; S120 screened it before the mask fed descriptions whole). */
    val OPENER_SYSTEM_JOINED_TRIM_NO_SCOPING: String = joinedTrim(scoping = false)

    /** S153 — [PART_CLOSE_JOINED] with both [PART_CLOSE_JOINED_NO_DAY]'s and [PART_CLOSE_JOINED_NO_FINISH]'s removals. */
    internal const val PART_CLOSE_JOINED_BARE: String =
        "\n" +
            "Three stops. Keep it tight."

    /**
     * S153 — **the confirm's bracket**: the system half of the ten removals that read inert at n=12
     * (`docs/plans/session-153-anatomy-arms.md`). A bracket cannot attribute; a clean n≈30 drops all ten
     * and a regression bisects.
     */
    val OPENER_SYSTEM_JOINED_TRIM2: String = joinedTrim(
        ban = BAN_PLAIN,
        close = PART_CLOSE_JOINED_BARE,
        groundHead = PART_GROUND_HEAD_NO_STAY,
        groundTail = PART_GROUND_TAIL_NO_LEAVE_OUT,
        rulesHead = PART_RULES_HEAD_BARE,
    )

    /** S148 cycle 2 — the default's rail with [PART_CLOSE_ARC_FEW]. */
    val OPENER_SYSTEM_V11_NO_SHORT_NOTE_ARC_FEW: String = assemble(note = null, close = PART_CLOSE_ARC_FEW)

    /** S121 arm — v11 with [PART_SHORT_NOTE] swapped for [PART_PICTURE_FLOOR]: cap out, floor kept. */
    val OPENER_SYSTEM_V11_PICTURE_FLOOR: String = assemble(note = PART_PICTURE_FLOOR)

    /** S112 arm — v11 without [PART_SCOPING]. */
    val OPENER_SYSTEM_V11_NO_SCOPING: String = assemble(scoping = false)

    /**
     * S112 — **the bracket**: every compensation rail gone at once.
     *
     * Not assembled from v11's parts, because it is not v11-minus-a-part — it is what is left when
     * only the two load-bearing things stay: the conceit (the product's premise, not a rail) and
     * [PART_LEAK_RULE] byte-exact (the invariant every read scores on). The grounding instruction
     * survives in its shortest honest form, because *"use only what you were given"* is the
     * difference between this game and a confabulation, and the termination half of [PART_CLOSE]
     * survives because `ends_clean` 8/8 is the Apple arm's one clean win and losing it would confound
     * the read ([[project-directives-do-double-duty]]).
     *
     * **It cannot attribute anything.** Reported as a bracket or not at all.
     */
    val OPENER_SYSTEM_MINIMAL: String =
        PART_CONCEIT +
            "\n" +
            "Write about your day, going through the places below. Use only what you were given.\n" +
            PART_RULES_HEAD +
            PART_LEAK_RULE +
            "\n" +
            "Finish your sentences."

    /** v9 system = v6's shape framing. Byte-exact with `tune_opener_v5.SYSTEM_V9`. */
    const val OPENER_SYSTEM_V9: String =
        "You are Pip. You really go out into the world, then come home and jot down the day — " +
            "never \"imagined\" or \"dreamed\". You were there.\n" +
            "\n" +
            "You are writing a few short lines about your day, like a note to yourself — not a diary " +
            "and not every detail. A few stops, briefly told, in your own plain words: just enough " +
            "that someone reading it could picture where you'd been. Short and true, never long and " +
            "embroidered.\n" +
            "\n" +
            "Stay to what you were given. Name the real places below, by their names — that is enough. " +
            "Do not invent anything else: no made-up dishes, signs, notices, dates, addresses, prices, " +
            "or history. If you ate, eat only at the places listed to eat — don't turn another stop " +
            "into a meal. If you weren't given it, leave it out. A short true note beats a rich " +
            "made-up one.\n" +
            "\n" +
            "Rules, obey exactly:\n" +
            "- Never write the name of the town, city, country, or language, and never say what " +
            "language anything is written in.\n" +
            "- It is one day out — never write \"the next day\".\n" +
            "- Name a real thing at each stop; never judge it (\"lovely\", \"amazing\", \"the best\").\n" +
            "\n" +
            "Three stops, two or three sentences each, one day going by. Keep it tight and finish " +
            "your sentences."

    /**
     * The VERDICT system prompt — Bonsai-tuned. Byte-exact with `read_verdict.SYSTEM_V6`.
     *
     * S82: ported. Until now the game ran `systemInstructionFor(Persona.GUESS_VERDICT)`, which is
     * `read_verdict.SYSTEM_V1` — the E2B prompt S77's whole arc was measured *against*. The cost was
     * visible in the S81 played game: a Thailand guess 4,640 km from Awashima, scored COLD, came back
     * as *"You're not far off, but you're definitely in the wrong corner of the world"* — which
     * contradicts COLD, in vocabulary lifted straight from v1's own "near the right corner of the
     * world" line, softened by v1's "warm and a little teasing".
     *
     * Four edits from v1, each with a measured reason (S77):
     *  - the VOICE directive ("warm and a little teasing, pitched to that warmth") becomes the AIM
     *    ("say how close or far off the guess is"). Voice is an output, not an instruction, and the
     *    tone word is what editorialises over the band.
     *  - **no-landscape rail** — "never describe the place guessed or the land in between, you have
     *    not seen it". Fixed the ocean confab (El Malpais → "the great blue expanse" on a land
     *    guess), 5/30 → 1–2/30.
     *  - **no-agree / no-promise** — v1 on Bonsai agreed with wrong guesses and promised hints it
     *    never gave.
     *  - **the second person is load-bearing for CORRECTNESS, not voice**
     *    ([[project-directives-do-double-duty]]). v1's "don't address anyone" leaves the subject slot
     *    empty and Bonsai fills it with *itself* — "I'm still warm, but not close enough" — inverting
     *    who is far off. S65's de-friending was over-applied here: the guesser is a REAL addressee;
     *    it was the invented third party that was the problem. So "you" is restored and only a NAME
     *    or nickname forbidden (v1 produced "buddy", and once addressed Pip as "Pip").
     *
     * Two things S77 measured as load-bearing and this does NOT touch: the band glosses in
     * `buildVerdictUserMessage` (v6 copied them verbatim *from the app*; stripping them collapsed
     * every band to "far off", including HOT — the gloss is DATA), and the sampler.
     *
     * Not fixed here, deliberately: far-band sameness is a BAND-GRANULARITY problem, not a prompt
     * one — feeding the real km actually *raised* cross-band overlap. It belongs to `GuessScoring`
     * and the ladder, not to this string.
     */
    const val VERDICT_SYSTEM_V6: String =
        "You are Pip. A guess has come in for which country you went to, and it's the wrong one. " +
            "You are told how warm the guess is — freezing, cold, lukewarm, warm, or hot. Trust it.\n" +
            "\n" +
            "Answer in one or two short sentences: say how close or far off the guess is. Hot or warm " +
            "means it's near the right corner of the world; cold or freezing means it's far off. Speak " +
            "of nearness in your own words — never a number, never a direction. Never name the place, " +
            "and never describe the place guessed or the land in between — you have not seen it. Never " +
            "agree that the guess is right, and never promise a hint. Speak to whoever guessed as " +
            "\"you\"; never give them a name or a nickname.\n" +
            "\n" +
            "Begin directly with your reaction. No preamble, no label."

    /**
     * S123 — **V6 finishes the job the user message started, because half of it was left behind.**
     *
     * The S123 batch rewrote `buildVerdictUserMessage` to state the LADDER and a bare magnitude, with
     * no temperature word anywhere. It did not touch this, and the two then disagreed on the same
     * call — which is its own defect, not a leftover:
     *
     *  * *"You are told how warm the guess is — freezing, cold, lukewarm, warm, or hot"* promises a
     *    band name that no longer arrives. Handing the model a false claim about its own input is
     *    how a thin surface gets filled with invention (S99/S101).
     *  * *"Hot or warm means it's near the right corner of the world"* is where the temperature
     *    vocabulary actually lived. The batch still produced *"Getting warm — that's about the right
     *    sort of distance."* with the band nowhere in the user message; it came from here.
     *  * *"a guess ... for which country you went to, and it's the wrong one"* is asserted at EVERY
     *    rung, so a player who has won the country and is hunting the town is still told the country
     *    is wrong. That is the S94 bug this session re-found from the other end, sitting in the
     *    system prompt the whole time.
     *
     * **What is kept, deliberately.** *"Never agree that the guess is right"* stays even though the
     * batch proves it is not sufficient — a wrong guess was called right twice — because the rail
     * ([[uk.co.zlurgg.game.affirmsWrongGuess]]) is what makes it sufficient and the instruction still
     * costs nothing. Same for never a number and never a direction, which the thread supplies itself,
     * and for addressing the guesser as "you": the batch used the third person 5 times in 48, so that
     * clause is under-powered rather than absent, and removing it would only make that worse.
     *
     * **And one clause is added**, for a failure the batch produced twice: Pip doubting where he went
     * — *"I thought I knew exactly where I was, but it seems I was wrong."* Pip really goes; the guess
     * is the only thing in question.
     */
    const val VERDICT_SYSTEM_V7: String =
        "You are Pip. Someone is trying to work out where you spent your day, and their latest guess " +
            "is not it. You are told what they have worked out so far and how far away they are. " +
            "Trust it.\n" +
            "\n" +
            "Answer in one or two short sentences: react to how close or far off they are. Speak of " +
            "nearness in your own words — never a number, never a direction. Never name the place, " +
            "and never describe the place guessed or the land in between — you have not seen it. You " +
            "know exactly where you are; it is the guess that is in question. Never agree that the " +
            "guess is right, and never promise a hint. Speak to whoever guessed as \"you\" — never " +
            "as \"they\", and never give them a name or a nickname.\n" +
            "\n" +
            "Begin directly with your reaction. No preamble, no label."

    /**
     * S97 — **the CLUE system prompt, and the first content the ladder has ever served.**
     *
     * Byte-exact with `read_clues.SYSTEM` (`~/StudioProjects/quant-spike/`), the only clue scaffold
     * ever measured on Bonsai: S76's Test-1 read, 13/14 across country / region / town, zero leaks at
     * the town altitude. **`buildClueCellUserMessage` was NOT ported** — it is E2B-shaped (a pre-S81
     * `List<String>` menu, deleted grounding sources, a lens axis that no longer exists) and porting
     * an old model's compensation stack is the mistake this project has a rule against
     * ([[feedback-subtract-dont-port-for-new-model]]).
     *
     * **One clause here is a known candidate for subtraction and is deliberately NOT subtracted yet.**
     * *"Never judge a thing (\"lovely\", \"amazing\", \"the best\")"* is the same three-word verdict ban
     * S86 removed from the opener after measuring it **0/60** on Bonsai — along with eleven unbanned
     * synonyms — and measuring it doing active harm, because a fed description reading *"one of the
     * best new bakeries"* contains a forbidden *string* and makes the whole line look unusable. That
     * argument transfers here on its face: it is a property of the model, not of the surface, and the
     * clue feeds three listings where the opener feeds thirteen, so a line lost costs more.
     *
     * It stays anyway, because this session has no clue baseline at all and
     * [[feedback-validate-channel-before-refining]] is explicit — prove the channel is used before
     * optimising which variant to send. Shipping the measured recipe means a bad first read is the
     * recipe's, not an untested edit's. **The subtraction is a well-formed one-clause arm for a later
     * session**, and it is the first thing to try if the clues come back dry.
     */
    const val CLUE_SYSTEM_V1: String =
        "You are Pip. You really go out into the world, then come home and jot it down — never " +
            "\"imagined\" or \"dreamed\". You were there.\n" +
            "\n" +
            "Stay to what you were given below. Name real things from it; never invent dishes, signs, " +
            "prices, or history. Never judge a thing (\"lovely\", \"amazing\", \"the best\")."

    // ── S157 — the clue screen's system prompts (`docs/notes/clue-prompt-anatomy.md` §5) ─────────────
    //
    // Each differs from [CLUE_SYSTEM_V1] by one named change and nothing else; [uk.co.zlurgg.game.ClueRail]
    // picks one. Pinned against V1 by test, so the control cannot drift from the shipping text.

    /**
     * S157 — **−CS2 −CS4, composed**: the duplicated grounding removed (the task's *"Using only the details
     * below"* and *"no invented details"* carry the same job). CS3 stays because the naming gate keys on it,
     * and loses *"from it"* with CS2, since *it* was CS2's object.
     */
    const val CLUE_SYSTEM_NO_GROUND: String =
        "You are Pip. You really go out into the world, then come home and jot it down — never " +
            "\"imagined\" or \"dreamed\". You were there.\n" +
            "\n" +
            "Name real things. Never judge a thing (\"lovely\", \"amazing\", \"the best\")."

    /** S157 — the user's ask, as an ACTION, names kept (the gate and win discs key on them). Never the failure's name (S152). */
    const val CLUE_OWN_WORDS_CLAUSE: String = "Tell it in your own words, keeping names as given."

    /** S157 — [CLUE_OWN_WORDS_CLAUSE]'s placebo: same length, same slot, no instruction about the writing (S119). */
    const val CLUE_PLACEBO_CLAUSE: String = "It goes in the notebook along with all the others."

    /**
     * S158 — the second placebo (S118/S119: bracket with TWO; S157's was not neutral). Same length, same slot,
     * a different construction: an IMPERATIVE like [CLUE_OWN_WORDS_CLAUSE], where the first was a declarative,
     * and about coming home rather than the notebook.
     */
    const val CLUE_PLACEBO_2_CLAUSE: String = "Kick off your boots and hang your coat on the peg."

    /**
     * S159 — the third placebo, because [CLUE_PLACEBO_2_CLAUSE] was acted out in 20 of 118 clues (S158: an
     * imageable clause in a persona's prompt is an instruction). An imperative like [CLUE_OWN_WORDS_CLAUSE],
     * with nothing Pip could do or see and nothing about the writing; *"Accept"*, not *"Recall"*, so it
     * licenses no recall on the row being measured (invention).
     */
    const val CLUE_PLACEBO_3_CLAUSE: String = "Accept that every prime past two is an odd number."

    const val CLUE_SYSTEM_OWN_WORDS: String = "$CLUE_SYSTEM_V1 $CLUE_OWN_WORDS_CLAUSE"
    const val CLUE_SYSTEM_PLACEBO: String = "$CLUE_SYSTEM_V1 $CLUE_PLACEBO_CLAUSE"
    const val CLUE_SYSTEM_PLACEBO_2: String = "$CLUE_SYSTEM_V1 $CLUE_PLACEBO_2_CLAUSE"
    const val CLUE_SYSTEM_PLACEBO_3: String = "$CLUE_SYSTEM_V1 $CLUE_PLACEBO_3_CLAUSE"

    /**
     * S97 — the TOWN rung's clue task. Byte-exact with `read_clues.TASK["town"]`.
     *
     * Three measured parts, and each is load-bearing for a different failure:
     *  - **the grounding rail** (*"using only the details below · real specifics · no invented details
     *    · no generic scene-setting"*) is what S76 found kills the confabulation *and* the vagueness
     *    at once, without prescribing a voice ([[project-clue-task-framing-steers-confab]]);
     *  - **pick one thing** is the town altitude's own clause — without it the model tour-dumps every
     *    fed listing, which reads as an inventory rather than a clue
     *    ([[feedback-list-vs-story-5050]]) and leaks the town name embedded in one of them;
     *  - **"Then stop"** is the termination clause, the same job *"with your last sentence finished"*
     *    does in the opener.
     *
     * The other two items in the S76 recipe do not apply at this altitude and are not silently
     * implemented elsewhere: **eat-first section order** and the **`alt=`-strip / keep-captions**
     * cleanup are both rules for assembling *prose article sections*, which is what the COUNTRY and
     * REGION rungs feed. The town rung feeds parsed Wikivoyage listings, already cleaned at the fetch
     * boundary — and S76's own ordering rule at the town altitude was the opposite one, SEE/DO first
     * (place-anchored beats a meal for locating a town). That is what `buildTownCluePool` implements.
     */
    const val CLUE_TASK_TOWN_V1: String =
        "Using only the details below, pick one thing and write a sentence or two about what you saw " +
            "— real specifics, no invented details, no generic scene-setting. Never write the name of " +
            "the town. Then stop."

    /**
     * S99 — the COUNTRY rung's clue task. **A separate flow, not a variant of the town's** (user).
     *
     * ## Why this rung is where the session's work went
     *
     * The S98 read: **42 of 67 guesses are spent above the town rung and not one earns a clue.** For
     * that whole stretch the player gets a band word, a km figure and an arrow — and 24 of the 30
     * country-rung guesses read FROZEN. The opening minutes, the ones that decide whether anyone plays
     * a second game, were the emptiest part of it. That is S93's skeleton-first decision working as
     * intended, and S98 is the first batch that measured what it cost.
     *
     * ## What changes from the town task, and why each
     *
     *  - **"what you saw" → "what it was like to be there".** The town clue points at a *thing* on a
     *    list; at country altitude there is no thing, only a condition. Keeping "what you saw" here
     *    would ask for a scene the model has not been given and must therefore invent — the exact
     *    framing [[project-clue-task-framing-steers-confab]] measured steering Bonsai into confabulation.
     *  - **"pick one thing" is dropped**, because the pool is one or two items rather than a menu of
     *    twenty. It exists at the town rung to stop a tour-dump of the whole menu
     *    ([[feedback-list-vs-story-5050]]); there is nothing here to dump.
     *  - **"Never write the name of the country"** replaces the town ban, at this rung's own altitude.
     *    The rail behind it is scoped the same way ([uk.co.zlurgg.game.forbiddenAtOrBelow]).
     *  - **the grounding rail and "Then stop" are byte-identical** to the town task. Both were measured
     *    at S76 across all three altitudes and neither is town-specific; changing them here would put
     *    an unmeasured delta on a surface that has no baseline ([[feedback-validate-channel-before-refining]]).
     *
     * ## What it is NOT, and the honest limit
     *
     * S76's Test 1 fed **national language AND national dish** at this altitude and got real
     * country-narrowing clues with zero leaks. **We have the language and not the dish** — the dish
     * needs the upper-rung fetch S99 deferred. So this is *half* of the measured result, and the
     * pre-registered read's job is to say whether the other half is worth building
     * ([uk.co.zlurgg.game.buildCountryCluePool] carries the pool's own thinness note).
     */
    const val CLUE_TASK_COUNTRY_V1: String =
        "Using only the details below, write a sentence or two about what it was like to be there " +
            "— real specifics, no invented details, no generic scene-setting. Never write the name of " +
            "the country. Then stop."

    /**
     * S100 — the COUNTRY rung's clue task, **byte-exact with `read_clues.TASK["country"]`**, and it
     * replaces [CLUE_TASK_COUNTRY_V1] on the game path.
     *
     * ## Two changes, and each one is a divergence from the measured recipe being taken back
     *
     * **1. *"about what it was like to be there"* is gone.** S99 added that clause; the harness that
     * produced S76's 5-of-5 zero-leak country read does not have it. S99's own read then found its two
     * failures were **generic scene-setting that opened with the same sentence** — and *what it was
     * like to be there* is an invitation to exactly that. The clause was written to replace the town
     * task's *"about what you saw"* on the reasoning that at country altitude there is no thing to
     * see, which is right about the town clause and wrong about the fix: the measured task asks for no
     * subject at all, and lets the fed material be the subject.
     *
     * **2. the ban names all three altitudes** — *"the country, the region, or the town"* — because
     * that is what the rail forbids here. [uk.co.zlurgg.game.forbiddenAtOrBelow] at the country rung
     * returns every rung's name from this one down, so S99's *"the name of the country"* was asking
     * for less than the rail enforced, and a clue refused for naming the town had never been told not
     * to ([[feedback-prompts-instruct-not-explain]] — say the rule, and say the whole rule).
     *
     * The grounding rail and *"Then stop"* are untouched and byte-identical across all three
     * altitudes, which is how S76 measured them.
     *
     * [CLUE_TASK_COUNTRY_V1] stays in the file rather than being deleted, byte-exact, so the S99 arm
     * can be re-run: it is the version every S99 number was measured under.
     */
    const val CLUE_TASK_COUNTRY_V2: String =
        "Using only the details below, write a sentence or two — real specifics, no invented " +
            "details, no generic scene-setting. Never write the name of the country, the region, or " +
            "the town. Then stop."

    /**
     * S100 — the REGION rung's clue task, byte-exact with `read_clues.TASK["region"]`.
     *
     * Identical to [CLUE_TASK_COUNTRY_V2] but for the ban, which drops the country: by the time a
     * player stands at the region rung the country has been established — earned or conceded — and it
     * is sitting in the chat several bubbles up, so forbidding it would refuse clues for saying what
     * the game itself has already said. The rail agrees by construction, because it is scoped to the
     * rung rather than to the answer.
     *
     * **This is the tier S76 called THE HINGE and answered yes on** (California, Louisiana, Lower
     * Saxony, Queensland — 4 stripped parent-region articles). It is also the harder of the two to
     * feed: the S100 probe found the region's typed channels are near-unique (capital, highest point
     * and neighbours each resolve their region), so it leans on prose — which is precisely where
     * name-stripping fragments, and where S76's California welded a fake *"Wetsuits cuisine"*. The
     * read has to check for invented compounds by hand; no counter catches one.
     */
    const val CLUE_TASK_REGION_V1: String =
        "Using only the details below, write a sentence or two — real specifics, no invented " +
            "details, no generic scene-setting. Never write the name of the region or the town. " +
            "Then stop."

    /**
     * S107 — [CLUE_TASK_COUNTRY_V2] plus one clause: **the fed slice is not all about the unit.**
     *
     * ## The defect, and why it is not a leak or a confabulation
     *
     * Toronto's country slice fed *"**Iqaluit**, the capital of **Nunavut**, is just south of the
     * Arctic Circle and remains very cold except for the months of July and August, when the July
     * average maximum is only 12 °C."* The clue served:
     *
     *     "The country has an average summer temperature of 12 °C, with the capital remaining cold
     *      most of the year and only experiencing mild warmth during the summer months."
     *
     * Every figure in that sentence was **fed** — no invention, and the leak scan passes because no
     * forbidden term is written. It is false anyway: an Arctic town's July maximum stated of the whole
     * of Canada, in a game whose answer is Toronto, and Nunavut's capital promoted to the country's.
     *
     * ## Why the fix is here and not in the rail or the selection
     *
     * `Iqaluit` was **not forbidden** in that game — `typed_forbidden` was
     * `[Ottawa, Canadian dollar, C$, CAD$, CAD]`. The model could have named it and chose the unit
     * instead, so no rail was bypassed and nothing needs redacting. Nor is dropping the sentence
     * right: *one northern town's July maximum is 12 °C* is good clue material — specific, derivable,
     * and it names nothing. **The fault is the scope the model gives it, not the material.**
     *
     * The frame is what invites it: `ABOUT_THE_COUNTRY` announces the block as being about the
     * country, and the model honours that contract even where a sentence plainly is not. The heading
     * is left byte-exact with the measured recipe (S100) and the correction goes in the task, where
     * the other three standing rules already live.
     *
     * ## Four sightings, three batches — this is not a one-finding change
     *
     * Florida/Miami's *"nearly 80%"* (S106), New York state given New York City's *"nation's first
     * capital"* AND its Ashkenazi population (S107 ×10, twice in one clue), Canada/Iqaluit (S107 ×30).
     * Against two clean non-firings in the same batch — Warialda and Washington D.C. both kept
     * *"The city…"* as the city — so it fires roughly one time in three where the slice offers it.
     *
     * The clause is the weakest wording that names both halves of the rule
     * ([[feedback-levers-are-partial]]), and it instructs rather than explains
     * ([[feedback-prompts-instruct-not-explain]]). [CLUE_TASK_COUNTRY_V2] stays byte-exact so the
     * arm can be re-run against it.
     */
    const val CLUE_TASK_COUNTRY_V3: String =
        "Using only the details below, write a sentence or two — real specifics, no invented " +
            "details, no generic scene-setting. Never write the name of the country, the region, or " +
            "the town. Never state of the country what belongs to one place inside it. Then stop."

    /**
     * S107 — [CLUE_TASK_REGION_V1] plus the same clause, worded to the region.
     *
     * The region rung is where the mechanism is **most** likely: a region article's prose is largely
     * about the towns in it, so nearly every slice offers the opportunity. Both S107 ×10 sightings
     * were at REGION (Briarcliff Manor), and it is also the rung with the thinnest sample — 8 of 38
     * clues in the ×30 batch — so this arm is the one that will take longest to read.
     */
    const val CLUE_TASK_REGION_V2: String =
        "Using only the details below, write a sentence or two — real specifics, no invented " +
            "details, no generic scene-setting. Never write the name of the region or the town. " +
            "Never state of the region what belongs to one place inside it. Then stop."

    /** v9 task = v6's task with v5's register clause restored. Byte-exact with `tune_opener_v5.TASK_V9`. */
    const val OPENER_TASK_V9: String =
        "Write it now — three stops, two or three sentences each, most room to the one that mattered, " +
            "as one day going by rather than a list of places. The day is done: write it in the past. " +
            "Real specifics from what you were given, no generic scene-setting. Open on something " +
            "other than the place name. Name the real places you went; if you ate, only the places " +
            "listed to eat; and let one thing you felt of the weather in. Close on something you saw, " +
            "then stop — with your last sentence finished."

    /**
     * v11 task = v9's task minus one E2B-era sentence: **"Open on something other than the place
     * name."** (S86)
     *
     * **Measured:** it is not obeyed — 27 of 60 recorded candidates open on a menu item's name
     * anyway. It is not buying the behaviour it asks for, only adding a competing pull.
     *
     * **Structural:** *"the place name"* is ambiguous between the TOWN and a VENUE, and the second
     * reading bans opening on the pin — in the position where naming is most likely to happen. The
     * naming rate is the axis the whole S86/S87 line exists to move, so a rail that discourages a
     * name in the strongest slot works directly against it. If an anti-echo effect turns out to be
     * load-bearing it comes back *town*-scoped, not like this
     * ([[feedback-prompt-tuning-beat-baseline]] — re-add only what the read proves).
     *
     * Everything else is v9 verbatim. In particular *"Real specifics from what you were given, no
     * generic scene-setting"* STAYS: S77 measured it as a register instruction in disguise, and
     * removing it dropped naming ~15–20pp uniformly across every slice
     * ([[project-directives-do-double-duty]]).
     */
    const val OPENER_TASK_V11: String =
        "Write it now — three stops, two or three sentences each, most room to the one that mattered, " +
            "as one day going by rather than a list of places. The day is done: write it in the past. " +
            "Real specifics from what you were given, no generic scene-setting. Name the real places " +
            "you went; if you ate, only the places listed to eat; and let one thing you felt of the " +
            "weather in. Close on something you saw, then stop — with your last sentence finished."

    /**
     * S113 — **v11 plus one sentence: a terminal EVENT for a sequence that has only a count.**
     *
     * `"After the third stop you went home."` Nothing else changes; every other clause is
     * [OPENER_TASK_V11] verbatim, so the arm varies one sentence.
     *
     * **What it is built from.** Twelve runaways across five batches and two decoders share a single
     * shape: a fixed sentence frame applied to successive menu items, still running after the menu is
     * exhausted, ending in the frame refilling its own slot — *"After the Beer, I went to the hotel…
     * After the hotel, I went to the hotel"*, *"I saw the shells. I saw the seaweed. I saw the rocks.
     * I saw the sand."* ×115. It is **list mode**, which v11's own words already name as the enemy
     * (*"as one day going by rather than a list of places"*), and neither the sampler nor the
     * temperature gets the model out of it (S113 runs 1–2).
     *
     * **Why a terminal event and not a firmer count.** v11 says *"three stops"* and the runaways name
     * 8–16 fed items, so the count is not binding. What v11 gives the model is a quantity and a
     * closing *manner* (*"close on something you saw"*) but **no state that means the day is over** —
     * and S70's mechanism is that the model emits EOS once *"done"* has a shape. The conceit already
     * supplies the shape and the prompt never spends it: Pip *"comes home and jots down the day"*.
     *
     * It is the weakest wording that moves the mechanism ([[feedback-levers-are-partial]]) — one
     * declarative, no ban, no length instruction, and it does not touch *"Close on something you
     * saw"*, which is a different clause doing a different job ([[project-directives-do-double-duty]]).
     */
    const val OPENER_TASK_V11_HOME: String =
        "Write it now — three stops, two or three sentences each, most room to the one that mattered, " +
            "as one day going by rather than a list of places. The day is done: write it in the past. " +
            "Real specifics from what you were given, no generic scene-setting. Name the real places " +
            "you went; if you ate, only the places listed to eat; and let one thing you felt of the " +
            "weather in. After the third stop you went home. Close on something you saw, then stop — " +
            "with your last sentence finished."

    /**
     * S90 — the opener task as a ROTATING slot, because a constant suggestion becomes a constant tic.
     *
     * **The measurement that forced this.** Across 47 recorded openers on four independent draws —
     * S90's two arms and three S89 batches, different anchors, different hardware, pins and no pins —
     * the wind appears in **47 of 47** and a `like`-simile in **47 of 47**: 121 and 173 instances in
     * 9,980 words. That is not a draw, it is the scaffold. The user's reading of it is the design
     * rule here: *suggest something to this model and it will use it every time*, so the only way to
     * get variety is a key of suggestions that changes per game.
     *
     * **Where the wind comes from — we hand it over twice.** [uk.co.zlurgg.harness.renderLiveBlock]
     * ends the weather block with *"Let the weather be something you felt at one stop, not recited"*,
     * and then [OPENER_TASK_V11] says it again: *"let one thing you felt of the weather in"*. One
     * rule, stated twice, in the same message — the exact duplication S86 removed for the country
     * ban. Worse, it routes deterministically: of the block's five bullets (condition, day condition,
     * temperature now, high/low, wind) the only one that is both *felt* and *not a number* is the
     * wind, and the numbers are separately told not to be recited. And it is not even faithful — the
     * median fed wind over 50 recorded openers is **9 km/h**, below 12 in 33 of them, a light breeze,
     * rendered as *"tugging at my coat"*, *"biting at my shoulders"*, *"a sudden gust"*.
     *
     * So the arms below are two independent changes, each its own button, each stamped in the record:
     *
     *  - [WEATHER_V11] is v11 verbatim — the shipping arm and the baseline every number so far was
     *    measured under. It is not deleted, so the comparison stays reproducible.
     *  - [PLAIN] is v11 **minus the duplicated weather clause**, and nothing else. The block keeps its
     *    own scoped line, which is also the one carrying "not recited" — the rail Huntsville broke by
     *    reciting the fed temperature range verbatim. Watch what else the removed clause was holding
     *    up ([[project-directives-do-double-duty]]): if live weather vanishes from the openers
     *    entirely, the block's line is inert and we have learnt which of the two was load-bearing.
     *  - the five rotating cells replace v11's emphasis clause — *"most room to the one that
     *    mattered"* — with **where the piece STARTS**, rotated per game.
     *
     * **Why the start, and not the emphasis.** Two measurements, pointing the same way.
     *
     * *"Most room" is inert, and structurally so.* Over 19 recorded openers the biggest paragraph is a
     * **median 37% of the piece against 33% for a perfectly even three-paragraph day**, and only 1 in
     * 19 passes 45% — the day is flat. It cannot be otherwise: *"two or three sentences each"* fixes
     * the length two clauses earlier, so a page-space instruction asks for the thing the same sentence
     * forbids, and the concrete one wins. Nothing measurable is lost by spending that slot elsewhere.
     * **Do not put "most room" back without re-measuring paragraph share.**
     *
     * *The first position dominates.* S90's gate measured menu position 1–3 named **60%** of the time
     * against **11%** at 7+ — a ~50pp swing from position alone, the largest effect in the session.
     * The opening is where both the model's attention and the reader's go, so it is the slot worth
     * rotating, and it is also the one place a rotation can dislodge the *"I walked…"* frame that
     * opens 18 of 20 (v11's, not the data's — S90 plan item 3, answered here as a side effect).
     *
     * **The prior that says this might not be obeyed.** S86 dropped v9's *"Open on something other
     * than the place name"* after measuring it ignored — 27 of 60 candidates opened on a menu item's
     * name anyway. That was a **prohibition**, and an ambiguous one (town or venue?); these are
     * positive targets, which is the form that has repeatedly bitten where bans did not. If the read
     * shows the openings unmoved, that is the same negative twice and the slot is dead — but a
     * *"Starting with…"* echoed back as a discourse marker would mean the opposite: surfaced, not
     * obeyed. Watch for both.
     *
     * The close and its *"then stop, finished"* are untouched throughout — S77 measured those as what
     * holds `ends_clean`.
     *
     * **No cell enumerates.** An early draft of [MADE] read *"made, dug, brewed or built"*; a list of
     * verbs handed to this model is a list of verbs it will use, which is the same mechanism as the
     * wind and the reason the ban list is not being extended either. One word, and let it find its
     * own. [DID] lost a *"rather than looked at something"* contrast for the same reason — a contrast
     * gets echoed back as one ("I didn't just look…").
     *
     * **What may rotate, and what may not.** Every cell names an *attention-domain* — what Pip gave
     * the day to — never a tone or a sensory channel. Persona-as-want bites; persona-as-voice
     * collapses ([[project-persona-voice-only]]), and the sensory-channel version of this idea is the
     * S48/S49 sense-lens that S81 deleted as E2B register compensation. Rebuilding it would be the
     * same mistake with a new label.
     *
     * **And every cell must be GATED on a channel we can check** (`viable`). *"Start with the stop
     * where you ate"* handed to a menu with no eatery is not a weak instruction, it is an instruction
     * to invent an eatery — and an invented stop is a **false pin**, which is the failure this
     * session's read found doing the most damage to the game (a player chasing "La Esperanza", a
     * village that exists in no data we hold). The model cannot be trusted to notice the gap itself:
     * S78 measured that it cannot tell a gap from a fact, and S53 caught a model viability gate
     * rejecting a reserve full of real buildings. So the gate is DATA-side and exact
     * ([[project-clue-gate-principle]]), over the only two typed channels we hold — [WikiSection] on
     * every listing, and [NearPin.category] from S89's eight per-category queries.
     *
     * That test killed two cells outright. *"the stop where something is made"* and *"the stop where
     * there were other people about"* have **no channel at all** — the listings describe places, not
     * manufacture or crowds — so neither could ever be gated, and both could only ever be answered by
     * invention. They are cut rather than shipped with a warning.
     *
     * When a menu answers no cell, the rotation falls back to [PLAIN] rather than forcing one. A
     * [PLAIN] stamp inside a rotating batch is exactly that signal, and worth counting on the read.
     *
     * The cells are one-line strings on purpose — they are meant to be edited, added to and dropped
     * on the read, not treated as settled prompt text. What is *not* negotiable is the pairing: a new
     * cell arrives with the channel that gates it, or it does not arrive.
     *
     * **Headroom, measured over 40 recorded games** — the channels that exist and are not yet spent,
     * with how often each returned something: `landform` **24/40**, `religious building` **19/40**,
     * `museum` **17/40**, `park / protected area` **12/40**, `tourist attraction` **12/40**. The first
     * three are better backed than [OLDEST] (18/40) and [WATER] (15/40), so they are the obvious next
     * cells; what they lack is phrasing, not grounding. For reference, the gate as it stands leaves
     * **0 of 40 games with no viable cell** and a median of **4**, so the rotation is not starved.
     */
    @Serializable
    enum class OpenerAngle(
        val emphasis: String?,
        /**
         * Whether this game's data can actually answer the cell. **The load-bearing part of the
         * rotation** — see the class doc: a cell whose target we did not feed is an instruction to
         * invent one, and an invented stop is a false pin, the failure that damages the game most.
         * Arms are unconditionally viable; every rotating cell must name a channel we can check.
         */
        private val viable: (List<Listing>, List<NearPin>) -> Boolean = { _, _ -> true },
        /**
         * Whether this entry feeds [leanTask] — the base with the two handed-over content words taken
         * out — or [plainTask]. The arms keep the old base so [WEATHER_V11] stays byte-exact v11 and
         * [PLAIN] stays exactly "v11 minus the weather clause"; only the cells move.
         */
        private val lean: Boolean = false,
        /**
         * S113 — an arm that replaces the whole task text rather than filling the emphasis slot.
         * The rotating cells all share one base and vary a clause; a **termination** arm varies a
         * different sentence, so it hands its own base in rather than bending [plainTask].
         */
        private val taskOverride: String? = null,
    ) {
        /** v11 verbatim, weather clause and all — the arm every prior number was measured under. */
        WEATHER_V11(null),

        /**
         * S113 — [WEATHER_V11] plus [OPENER_TASK_V11_HOME]'s one added sentence. An **arm**, not a
         * rotating cell: it is unconditionally viable and is never in [ROTATION].
         */
        WEATHER_V11_HOME(null, taskOverride = OPENER_TASK_V11_HOME),

        /**
         * v11 minus the duplicated weather clause, emphasis clause untouched. The subtraction arm —
         * and the rotation's fallback, so a menu that answers no cell still gets a legal task.
         */
        PLAIN("most room to the one that mattered"),

        EATEN(
            "starting with the stop where you ate or drank",
            { menu, _ -> menu.any { it.type == WikiSection.EAT || it.type == WikiSection.DRINK } },
        ),
        DID(
            "starting with something you took part in",
            { menu, _ -> menu.any { it.type == WikiSection.DO } },
        ),
        BOUGHT(
            "starting with the stop where you bought something",
            { menu, _ -> menu.any { it.type == WikiSection.BUY } },
        ),
        OLDEST(
            "starting with the oldest thing you saw",
            { _, pins -> pins.any { it.category == "archaeological site" || it.category == "monument" } },
        ),
        /**
         * S91 — re-phrased. *"Starting with the water"* is gated on a `body of water` pin, but the
         * word alone does not say which thing is meant, and on the `Nerl` pin the model opened on
         * *"The water tower"* — a listing, and the wrong kind of object entirely. *"The water's edge"*
         * names a place you can stand rather than a noun that modifies whatever is nearest, and it
         * still enumerates nothing: no lake/river/sea list, because a list of nouns handed to this
         * model is a list of nouns it will use (the reason [MADE] and [DID] were cut back).
         */
        WATER(
            "starting at the water's edge",
            { _, pins -> pins.any { it.category == "body of water" } },
        ),
        ;

        /** The task text this angle feeds. [WEATHER_V11] is byte-exact v11; everything else drops it. */
        val task: String
            get() = task(TaskStory.SLOTS)

        /**
         * S148 — the task under a [story] shape. Only the [plainTask] path has a shape slot; the
         * v11, override and lean paths are measured bases with no story arm built on them, so asking
         * one for a shape is a misconfigured arm and fails loudly rather than feeding the slots
         * silently (an arm can fire while its mechanism stays inert — S106 → S119).
         */
        fun task(story: TaskStory): String {
            val plain = taskOverride == null && emphasis != null && !lean
            require(plain || story == TaskStory.SLOTS) { "$name has no story slot; $story needs a plainTask cell" }
            return taskOverride
                ?: emphasis?.let { if (lean) leanTask(it) else plainTask(it, story) }
                ?: OPENER_TASK_V11
        }

        fun viableFor(menu: List<Listing>, pins: List<NearPin>): Boolean = viable(menu, pins)

        companion object {
            /**
             * The cells a rotating batch cycles, in order — [WEATHER_V11] and [PLAIN] are arms, not
             * cells, so they are excluded. Round-robin rather than random: at ten games a random pick
             * over five cells leaves some unseen and others tripled, and the point of the batch is to
             * read every cell at least once.
             */
            val ROTATION: List<OpenerAngle> = listOf(EATEN, DID, BOUGHT, OLDEST, WATER)

            /**
             * The cell for this game — round-robin **over the cells this menu can answer**, falling
             * back to [PLAIN] when it can answer none.
             *
             * The fallback needs no separate flag in the record: a [PLAIN] stamp inside a rotating
             * batch *is* the "nothing was viable" signal.
             */
            fun rotating(index: Int, menu: List<Listing>, pins: List<NearPin>): OpenerAngle {
                val viable = ROTATION.filter { it.viableFor(menu, pins) }
                if (viable.isEmpty()) return PLAIN
                return viable[index.mod(viable.size)]
            }
        }
    }

    /**
     * S91 arm 2 — **the close's TARGET, meta-worded.** [CLOSE] selects which one [plainTask] feeds.
     *
     * S90 established both halves of this. *"Close on something you saw"* was doing two jobs, and the
     * second one was load-bearing: it kept the whole piece pointed at ONE concrete thing. Replacing it
     * with *"End cleanly"* lost the target along with the wording, and the openers became inventories —
     * listings named 25 → 38, leaks 1 → 6, one opener naming 8 of 8 and truncating. But the wording
     * half was real too: removing *"you saw"* halved `saw` in the openers, 14 → 6, which is the one
     * place a removal DID establish cause ([[feedback-removal-establishes-cause]]).
     *
     * So the arm keeps the target and gives up the content word. Which word replaces it is not a taste
     * question — it was measured over the 80 recorded openers whose prompts all carried the same close:
     *
     * | word | fed in | echoed into the openers |
     * |---|---|---|
     * | `saw` | 60/60 | **43/60** (58 uses) |
     * | `real` | 60/60 | 9/60 |
     * | `things` | 60/60 | 1/60 |
     * | `last` | 60/60 | 1/60 |
     * | **`detail`** | **60/60** | **0/60** |
     *
     * `detail` is already handed over in every prompt — the system's *"not a diary and not every
     * detail"* — and comes back **never**. That is the property a close needs: a word that cannot be
     * read as prose cannot be echoed as prose, which is the entire failure mode. `last` behaving the
     * same way is the same effect twice, and it is why *"with your last sentence finished"* survives
     * verbatim: S77 measured that clause holding `ends_clean` 22/30 → 29/30, and it is already meta.
     *
     * Both strings stay so either arm is re-runnable byte-exact. The record needs no stamp — the task
     * text is recorded verbatim in `user_message` ([[feedback-verify-the-control-is-held]]).
     */
    private const val CLOSE_V11: String =
        "Close on something you saw, then stop — with your last sentence finished."

    /**
     * S91 arm 2 — **RUN AND REJECTED, and it was not a single-variable arm.** Kept byte-exact so the
     * numbers stay reproducible.
     *
     * Ten anchors, menu-matched against [CLOSE_V11] on the same draw, same cells:
     *
     * | | [CLOSE_V11] | this |
     * |---|---|---|
     * | words | 1,425 | **2,236** (+57%) |
     * | stops (paragraphs) | 24 | **40** |
     * | `saw` | 5 | **5** |
     * | `detail` echoed | — | **0** |
     * | `clean` · `ends_clean` | 9 · 10 | 8 · 9 |
     *
     * `detail` behaved exactly as the corpus predicted — fed in every prompt, echoed never. But `saw`
     * **did not move**, so the thing the arm existed to stop was not happening in the baseline either,
     * and against that it cost the piece's shape: Sendai ran to eight paragraphs and truncated, Newport
     * to six, Puerto Vallarta collapsed into comma-spliced listing entries with prices. Nothing proved
     * load-bearing, so nothing earns the change ([[feedback-prompt-tuning-beat-baseline]]).
     *
     * **The methodological fault is the useful part.** This changed TWO things: the object
     * (*"something you saw"* → *"one detail"*) and the verb (*"Close on"* → *"End on"*). `Close` is
     * itself a termination word sitting next to *"then stop"*, so the length blow-out is at least as
     * consistent with losing the verb as with anything about the target — and the arm cannot tell them
     * apart. [CLOSE_MIN] is the single-variable version.
     */
    private const val CLOSE_S91: String =
        "End on one detail, then stop — with your last sentence finished."

    /**
     * S91 arm 2b — the minimal close. [CLOSE_V11] with **one clause** changed and the verb kept, which
     * is what arm 2 should have been. If the piece keeps its shape here, the length cost belonged to
     * `Close` → `End` and the meta-worded target is free; if it blows out again, the target's wording
     * was carrying it and v11's close stands.
     */
    private const val CLOSE_MIN: String =
        "Close on one detail, then stop — with your last sentence finished."

    /**
     * S99 arm — **the opener's LENGTH, which no session has ever moved.** BUILT, NOT YET RUN.
     *
     * ## Why there is an arm here at all when the opener prompt is settled
     *
     * S92 settled **naming and voice** and closed those axes. It never touched length, and the S98 read
     * found the gap: **nothing has ever capped the opener.** *"Three stops, two or three sentences
     * each"* is prompt text; the only hard limit in the code is `OPENER_MAX_TOKENS = 400`, and the
     * viability gate is a **floor** (named fed items ≥ 2), never a ceiling. Kurjenrahka ran **six stops
     * over 304 words**, hit the wall and stopped mid-word (*"I ordered coffee with a"*).
     * `trimToLastSentence` repairs the display copy, so what the player actually sees is a clean cut and
     * **a day with no ending**.
     *
     * ## The arm that was rejected without running it
     *
     * **Lowering `OPENER_MAX_TOKENS`.** It cannot make the model write shorter — a token cap is a hard
     * stop, so lowering it can only move the cut EARLIER. It would shorten the shown text by amputating
     * more of the day, and `trimToLastSentence` would then hide the amputation behind a clean full stop.
     * That is the current failure made more frequent, not a fix; the mechanism is deterministic, so it
     * needs no batch to reject.
     *
     * ## Why this wording and not a firmer "three stops"
     *
     * Because S92 already ran that class and it lost in both directions: *"Short sentences"* took stops
     * **23 → 32**, detonating healthy openers (Johor Bahru 3 → 7, Kanazawa 3 → 6) while rescuing thin
     * ones (Canberra 1 → 3). ⇒ **form-enforcement at this model's floor costs the day's structure
     * whatever the wording**, and S92's own conclusion is *do not try a third phrasing*. Instructing
     * harder on the count is that same lever.
     *
     * So this does not add a count. It gives the close a **position** — the model runs long because
     * nothing tells it where the end IS, not because it has forgotten there are three stops. One clause
     * changes and **the verb is held**, which is the single-variable discipline [CLOSE_MIN] exists to
     * enforce: S91's arm 2 changed object *and* verb and could not attribute its own +57%.
     *
     * ## Pre-registered read — run this against the S98 batch, fresh anchors
     *
     * | check | S98 baseline | this arm must |
     * |---|---|---|
     * | `ends_clean` | the one axis with a replicated baseline (S77: 22/30 → 29/30) | **not fall** |
     * | words | median **176**, max **304** | fall |
     * | hit `OPENER_MAX_TOKENS` | ~7% | fall |
     * | stops | median 3 | **hold at 3** — a fall to 1 is the thin-opener failure, not a win |
     * | named fed items | median 2 | hold (a shorter opener that names nothing is the viability failure) |
     *
     * **The trap to avoid on the read:** words falling while stops fall too is not a shorter day, it is
     * a THINNER one, and the viability gate exists because that failure is worse. Read both or neither.
     */
    private const val CLOSE_S99_LENGTH: String =
        "Close on one detail from your last stop, then stop — with your last sentence finished."

    /**
     * The close [plainTask] feeds. [CLOSE_V11] is the measured base; [CLOSE_S91]/[CLOSE_MIN] are S91's
     * arms and [CLOSE_MIN] is the adopted one. [CLOSE_S99_LENGTH] is built and **unrun** — flip to it to
     * run S99's length arm, and read it against the table in its doc.
     */
    private const val CLOSE: String = CLOSE_MIN

    /**
     * S92 arm 1 — **the simile engine, attacked by SHAPE rather than by name.**
     *
     * S91 measured the engine before touching it: **177 similes across 60 openers**, 3.0 each, one per
     * ~2.9 sentences, present in **59 of 60**. Where they sit is the finding:
     *
     * | position | share |
     * |---|---|
     * | trailing clause (after the last comma, unbroken to the full stop) | **72%** |
     * | mid-sentence (commas both sides) | 20% |
     * | main clause | **7%** |
     *
     * **93% require a comma in front of them** — they hang off the sentence's spine rather than forming
     * it, and that holds inside all three families (appositive `like a…` 47%, other 33%, sensory-verb
     * 20%). A simile that needs a comma needs a sentence long enough to have one.
     *
     * **So this is not a ban, deliberately.** S86 measured the last prohibition ignored 27 of 60, and
     * S90's own evidence is that structure moves this model where vocabulary cannot: the rotating start
     * took *"I walked"* from 9/10 to 3/10 after no word-level edit ever had. This is a positive target,
     * which is the form that has repeatedly bitten here, and it **names no simile** — by the same rule
     * that keeps the rotation cells from enumerating, since a thing named to this model is a thing it
     * will produce.
     *
     * **What the read must count, beyond similes** ([[project-directives-do-double-duty]]): naming lives
     * in exactly the trailing appositives this constrains (*"…, the Marble House, where…"*), and clue
     * density is the game — so a simile win bought with a naming loss is not a win. Also count `words`,
     * `ends_clean`, and the secondary tic S91 queued: **`the air (was) thick with…` opens a paragraph in
     * 25% of all recorded openers**, and if the shape lever moves that too it needs no arm of its own.
     *
     * If similes hold but migrate into main clauses, the position measurement was descriptive only and
     * the engine is deeper than syntax — say so and stop. **Do not iterate a shape instruction three
     * times**; that is fitting the sample.
     *
     * ## RUN AND REJECTED — but the lever is real, and the wording is what failed
     *
     * Ten anchors, menu-matched against [SHAPE_NONE] on the same fresh draw, same cells:
     *
     * | | [SHAPE_NONE] | this |
     * |---|---|---|
     * | mean sentence | 22.1 w | **13.3 w** |
     * | commas / sentence | 1.63 | **0.80** |
     * | similes | 18 — one per 4.2 sentences | 13 — one per **7.7** |
     * | similes in a mid-sentence clause | 5 | **0** |
     * | named | 31 | 33 |
     * | stops | 1,1,3×8 | 1,1,3×6,**9,11** |
     * | `ends_clean` | 10/10 | 9/10 |
     *
     * **The hypothesis is CONFIRMED**: similes were riding sentence shape, and constraining the shape
     * cut their density 45% without naming one. Naming — the cost S91 predicted, since naming lives in
     * the same trailing appositives — **did not move** (31 → 33).
     *
     * **What rejects it is the obeyed half.** Obedience split: five records at 10–13 w/sentence, three
     * at 26–29 (the clause simply didn't land). The three that ignored it cost nothing — partial
     * obedience is not a disqualification ([[feedback-levers-are-partial]]). But among the five that
     * obeyed, one improved (Dalton, a thin 1-stop baseline became three stops), one held, and **three
     * lost**: Helsinki ran to nine stops, truncated, and leaked the town name outright (*"The building
     * is in the centre of Helsinki"*); Ventura ran to eleven, listing the menu flatly and dropping the
     * connective tissue that made its own negations coherent (*"I didn't eat at the Sushi House. The
     * fish were fresh"*); Gothenburg shrank from a concert hall, a river and Liseberg to 52 words about
     * a sausage. **A list scores the content half and fails the style half**
     * ([[feedback-list-vs-story-5050]]) — so naming more while reading worse is a loss, not a wash.
     *
     * **And the arm could not attribute its own result**, which is the S91 fault repeating. This changes
     * TWO things — sentence LENGTH (*"Short sentences"*) and one thing per UNIT (*"one thing in each"*)
     * — and *"each"* has an ambiguous referent, sentence or **stop**. The nine- and eleven-stop records
     * read exactly as *one thing per paragraph*, colliding with *"three stops, two or three sentences
     * each"* two clauses earlier. [SHAPE_MIN] is the single-variable version.
     */
    private const val SHAPE_S92: String = " Short sentences — one thing in each."

    /**
     * S92 arm 1b — **the minimal shape clause.** [SHAPE_S92] with the unit instruction dropped and the
     * length instruction kept, which is what arm 1 should have been.
     *
     * It is also the *weaker* of the two instructions, which is the right direction under the standing
     * tension: the model must stay free to express itself, and every form instruction pulls against
     * that, so the lever worth keeping is the least one that still moves the mechanism
     * ([[feedback-levers-are-partial]]). This says nothing about how many things go in a sentence and
     * nothing about paragraphs, so it cannot collide with *"three stops"* the way its parent did.
     *
     * If simile density falls again and the stop distribution holds at three, the blow-outs belonged to
     * *"one thing in each"* and the shape lever is adopted. If the stops blow out anyway, form-enforcement
     * at this model's floor costs the day's structure whatever the wording, and the simile engine is not
     * worth that price — **take the answer and stop**, rather than trying a third phrasing.
     *
     * ## RUN AND REJECTED — and with it the whole shape lever. Do not try a third phrasing.
     *
     * A second fresh draw, both sides on it, one anchor excluded (Bedugul's pins drifted 2 → 0, which
     * changed which cells were *viable* and so changed its ANGLE — a different instruction, not a
     * different arm; [[feedback-verify-the-control-is-held]]). Over the nine clean anchors:
     *
     * | | [SHAPE_NONE] | this |
     * |---|---|---|
     * | mean sentence | 27.3 w | **17.7 w** |
     * | commas / sentence | 2.19 | 1.38 |
     * | stops | 23 | **32** |
     * | `clean` | 7/9 | **3/9** |
     * | leaked records | 2 | **5** |
     * | named | 18 | 24 |
     *
     * **(1) The simile engine never moved — the S91 position measurement was descriptive only.**
     * Similes per 100 words: 1.09 → 0.97 on draw 1, **1.26 → 1.34 on draw 2**. Opposite signs, both
     * small. The apparent win on draw 1 (*"one per 4.2 sentences → one per 7.7"*) was an artefact of
     * cutting the same prose into more sentences: same similes, same words, more full stops between
     * them. A reader meets exactly as many. **Do not re-read a per-sentence rate as a per-prose rate.**
     * 72% of similes sit in a trailing clause, but the trailing clause is not what puts them there.
     *
     * **(2) The blow-out is the clause's, not the draw's.** The decisive test, same anchors and same
     * menus: Johor Bahru **3 → 7 stops** (and truncated), Kanazawa **3 → 6**, while Canberra's thin
     * 1-stop baseline went **1 → 3**. The clause pushes stop count up in *both* directions — it rescues
     * thin openers and detonates healthy ones. Naming rises with it (18 → 24) because a blow-out is an
     * inventory, and an inventory scores the content half while failing the style half
     * ([[feedback-list-vs-story-5050]]) — so that is a loss, not a win.
     *
     * ⇒ **Form-enforcement at this model's floor costs the day's structure whatever the wording.** The
     * weaker clause was the fairer test of the freedom/form tension ([[feedback-levers-are-partial]])
     * and it still cost it. Both strings stay byte-exact so the numbers remain reproducible; [SHAPE] is
     * [SHAPE_NONE] and stays there.
     *
     * **What survives for a future session:** the thin opener responds to *anything* that pushes stop
     * count, which is independent evidence for the §3 viability gate — and the gate is `stops < 3`, not
     * the plan's word/name test. Measured over 70 recorded openers: the distribution is bimodal at 1 and
     * 3 with **nothing at 2**, all ten 1-stop records are `ends_clean` (the model stopped early, it did
     * not truncate), their 44–117 word range overlaps healthy openers so `words < 100` misses one at
     * 117w, and `named < 2` would retry **seven full-length three-stop openers** — a quality ranking,
     * which is the thing the rule forbids. `stops < 3` fires 10/70 = 14%.
     */
    private const val SHAPE_MIN: String = " Short sentences."

    /** The baseline: no shape clause, so [plainTask] stays byte-exact with S91's adopted final form. */
    private const val SHAPE_NONE: String = ""

    /** The shape clause [plainTask] feeds. [SHAPE_NONE] is S91's adopted base; the others are S92's arms. */
    private const val SHAPE: String = SHAPE_NONE

    /**
     * v11's task with [emphasis] in the slot v11 fills with "most room to the one that mattered", and
     * **without** the weather clause. Everything else is v11 verbatim — in particular *"Real specifics
     * from what you were given, no generic scene-setting"* stays, because S77 measured that removing
     * it dropped naming ~15–20pp across every slice.
     *
     * Three slots are switched by a constant rather than a flag, so both sides of every arm stay
     * byte-exact and re-runnable and the record proves which ran (`user_message` carries the task
     * verbatim): [emphasis] (the rotation), [CLOSE] (S91) and [SHAPE] (S92). With [SHAPE] empty this
     * is byte-identical to the form S91 confirmed on ten unseen anchors.
     */
    private fun plainTask(emphasis: String, story: TaskStory = TaskStory.SLOTS): String =
        // S162 — an empty head takes its separator with it (S124), so the no-count task reads
        // *"Write it now — {emphasis}, as one day going by"* and every other story stays byte-exact.
        "Write it now — ${listOf(story.head, emphasis).filter { it.isNotEmpty() }.joinToString(", ")}, " +
            "as one day going by${story.arc}.${story.plan}${story.carry}${story.went}$SHAPE " +
            // S153 — the closing sentences are slots, and an emptied one takes its separator with it
            // (*a separator belongs to the boundary, not to the sentence beside it*, S124).
            listOf(story.done, story.specifics, story.naming.takeIf { it.isNotEmpty() }?.let { "$it${story.eat}." } ?: "", story.close)
                .filter { it.isNotEmpty() }
                .joinToString(" ")

    /**
     * S148 — **the story shape of [plainTask]**, cycle 1 of `docs/plans/session-148-story-arms.md`.
     * Each entry is one change from [SLOTS], which is byte-exact with the shipping task.
     *
     * Carried by [uk.co.zlurgg.game.OpenerRail] rather than a second `ArmRails` field, so the system
     * prompt and the user message are set by ONE value and cannot disagree (S123).
     */
    enum class TaskStory(
        internal val head: String,
        internal val carry: String,
        internal val done: String = DAY_DONE,
        /** S152 — the contrast after *"as one day going by"*. Every story before S152 carries it byte-exact. */
        internal val arc: String = ARC_NOT_LIST,
        /** S152 — the task's copy of the eat rule (the system prompt carries the other). */
        internal val eat: String = TASK_EAT,
        /** S153 — the register sentence (U15). Every story before S153 carries it byte-exact. */
        internal val specifics: String = SPECIFICS,
        /** S153 — the task's naming clause (U16), [eat] hanging off it. */
        internal val naming: String = TASK_NAME,
        /** S153 — the task's last sentence (U18). */
        internal val close: String = CLOSE,
        /** S163 — the plan sentence after the arc ([PLAN_DAY]). Empty on every story before S163, so each stays byte-exact. */
        internal val plan: String = "",
        /** S165 — the how-it-went sentence after the carry ([WENT_REACT]). Empty on every story before S165, so each stays byte-exact. */
        internal val went: String = "",
    ) {
        /** The shipping task: the slot template, stated a second time after [PART_CLOSE]. */
        SLOTS("three stops, two or three sentences each", ""),

        /** Arm A — the slot template replaced by the day's arc, on both halves of the prompt. */
        NO_SLOTS("from setting out to coming home", ""),

        /** Arm B — the slots kept, plus one sentence asking what joins the stops. */
        CARRIED("three stops, two or three sentences each", CARRY),

        /** Cycle 2 — A's arc, the count kept, the per-stop quota gone, plus [CARRIED]'s sentence. */
        ARC_THREE("three stops, from setting out to coming home", CARRY),

        /** Cycle 2 — [ARC_THREE] with a softer bound; the pair isolates the count. */
        ARC_FEW("a few stops, from setting out to coming home", CARRY),

        /** Cycle 3 — [ARC_THREE] without the endpoint, which had become a constant ending. */
        JOINED("three stops", CARRY),

        /**
         * S149 — [JOINED] with the day's end STATE removed and its tense kept. At n=30 joined closed 26 of
         * 30 on *"The day ended / was done / folded shut"*: once the opener is one arc, the model narrates
         * [DAY_DONE] back as its last line. The tense half stays — S77 needed it ([[project-directives-do-double-duty]]).
         */
        JOINED_PAST("three stops", CARRY, PAST),

        // ── S152 — the anatomy's removal arms (`docs/notes/prompt-anatomy.md` §4). Each is
        // [JOINED_PAST] with ONE task clause gone; the system-side arms carry [JOINED_PAST] itself.

        /**
         * [CARRY] without *"how you got there"*. No transport or bearing is fed, and every carry arm
         * since S148 writes an invented compass direction (*"I walked east"*) in ~1 opener in 5,
         * against **0 of ~700** openers fed no carry sentence.
         */
        JOINED_PAST_NO_ROUTE("three stops", CARRY_NO_ROUTE, PAST),

        /** Without *"rather than a list of places"* — the clause names the failure mode it guards. */
        JOINED_PAST_NO_LIST("three stops", CARRY, PAST, arc = ""),

        /** Without the task's *"; if you ate, only the places listed to eat"* — the system copy stays. */
        JOINED_PAST_NO_EAT("three stops", CARRY, PAST, eat = ""),

        // ── S153 — the anatomy, part 2. Each is [JOINED_PAST_NO_EAT] (trim's task) with ONE more clause
        // gone; the system-side arms carry [JOINED_PAST_NO_EAT] itself.

        /** Without *"Write it in the past."* (U14). Kept on purpose at S149; Bonsai drifted present ~1 in 10. */
        TRIM_NO_PAST("three stops", CARRY, "", eat = ""),

        /** Without *"Real specifics from what you were given, no generic scene-setting."* (U15). */
        TRIM_NO_SPECIFICS("three stops", CARRY, PAST, eat = "", specifics = ""),

        /** Without *"Name the real places you went."* (U16) — the system's naming sentence stays. */
        TRIM_NO_NAME("three stops", CARRY, PAST, eat = "", naming = ""),

        /** The close's target gone (U18): see [CLOSE_FINISH_ONLY]. */
        TRIM_NO_CLOSE_TARGET("three stops", CARRY, PAST, eat = "", close = CLOSE_FINISH_ONLY),

        /** The confirm's bracket, task half: [TRIM_NO_PAST], [TRIM_NO_SPECIFICS] and [TRIM_NO_NAME] composed. */
        TRIM2("three stops", CARRY, "", eat = "", specifics = "", naming = ""),

        /** NOT a removal — the kickoff §4 carry fix: [CARRY_ON_WAY] for [CARRY]. Built OFF. */
        TRIM_ON_WAY("three stops", CARRY_ON_WAY, PAST, eat = ""),

        /** S162 — [TRIM_ON_WAY] (the process arm's task) without *"three stops"*: the count, and nothing else. */
        TRIM_ON_WAY_NO_COUNT("", CARRY_ON_WAY, PAST, eat = ""),

        /** S162 — [TRIM_ON_WAY] without *"then stop"* in the close: see [CLOSE_NO_THEN_STOP]. */
        TRIM_ON_WAY_NO_THEN_STOP("three stops", CARRY_ON_WAY, PAST, eat = "", close = CLOSE_NO_THEN_STOP),

        /**
         * S162 — [TRIM_ON_WAY] without *"on the way"*: [CARRY_NO_ROUTE] for [CARRY_ON_WAY]. *"on the way"* still
         * writes an invented bearing in ~1 opener in 5 (S153: 12 → 7 of 30; S162's control ~5–7 of 30), and no
         * route is fed. S152 found the route phrase also held back the stock close (6 → 11 without it).
         */
        TRIM_NO_ROUTE("three stops", CARRY_NO_ROUTE, PAST, eat = ""),

        /** S163 — [TRIM_ON_WAY] plus [PLAN_DAY] after the arc, and nothing else (`docs/plans/session-163-distance-arm.md`). */
        TRIM_ON_WAY_PLAN("three stops", CARRY_ON_WAY, PAST, eat = "", plan = PLAN_DAY),

        /** S165 — [TRIM_ON_WAY_PLAN] plus [WENT_REACT] after the carry, and nothing else (`docs/plans/session-165-how-it-went.md`). */
        TRIM_ON_WAY_PLAN_WENT("three stops", CARRY_ON_WAY, PAST, eat = "", plan = PLAN_DAY, went = WENT_REACT),

        /** S166 — [TRIM_ON_WAY_PLAN] plus [WENT_HOOK] after the carry, and nothing else (`docs/plans/session-166-hook-arm.md`). */
        TRIM_ON_WAY_PLAN_HOOK("three stops", CARRY_ON_WAY, PAST, eat = "", plan = PLAN_DAY, went = WENT_HOOK),

        /** S176 — [TRIM_ON_WAY] with [CLOSE_NO_LAST] for the close, and nothing else (`docs/plans/session-176-stock-close.md`). */
        TRIM_ON_WAY_NO_LAST("three stops", CARRY_ON_WAY, PAST, eat = "", close = CLOSE_NO_LAST),

        /** S176 — [TRIM_ON_WAY] with [CLOSE_PLACE_DETAIL] for the close, and nothing else (`docs/plans/session-176-stock-close.md`). */
        TRIM_ON_WAY_PLACE_DETAIL("three stops", CARRY_ON_WAY, PAST, eat = "", close = CLOSE_PLACE_DETAIL),
    }

    /**
     * S166 — **point the carry at the fed hooks**, not at feelings. S165 found that asking how it went buys register
     * (generic-only reactions 9 → 16 of 30) while the beats that worked came from fed facts: a closed beach, a closed
     * shuttle, a hard-to-find path. 116 of 180 feeds carry such a hook (hours, closures, steep steps, tides, ferries)
     * and the model rarely uses one. No ask for feeling, no examples (S158's boots); *"the plan"* is [PLAN_DAY]'s.
     */
    internal const val WENT_HOOK: String = " Let something you were given change the plan."

    /**
     * S165 — **how it went, and what Pip made of it**: the planned-day trial's two untouched columns (S163). Over
     * S163 + S164's 180 openers a blind read found 9 clear how-it-went events and one clear reaction. The weakest
     * wording that asks for both; no examples, since a listed example is an instruction (S158's boots).
     */
    internal const val WENT_REACT: String = " Say how it went and what you made of it."

    /**
     * S163 — **the plan sentence** (user: *"push the model to plan more than just randomly talk"*). The route
     * probe found 28 of 51 named stops in feed slots 1–3 — the model reads the list top-down — and the far
     * near-pins sit there. *"Plan"* is the user's verb; its risk is the plan reaching the page as future or
     * intent tense (*"I planned to"*), which is a pre-registered veto. It asks for a day that could be done and
     * names no distance: the distance arm feeds that, and this sentence is measured with and without it.
     */
    internal const val PLAN_DAY: String = " Plan a day you could really do: stops close enough to get between."

    /** The task's register sentence, byte-exact since S77 v5. */
    internal const val SPECIFICS: String = "Real specifics from what you were given, no generic scene-setting."

    /** The task's naming clause, byte-exact since S70. */
    internal const val TASK_NAME: String = "Name the real places you went"

    /**
     * S153 — [CLOSE_MIN] with *"Close on one detail, then stop —"* gone. What is left, *"with your last
     * sentence finished"*, is a fragment, and a fragment reads as a noun (S100), so it gets the one verb
     * that says the same thing. This is the termination half alone: S77 measured it holding `ends_clean`
     * 22/30 → 29/30, so it stays while the target is tested (the flat-last-line hypothesis, S151).
     */
    internal const val CLOSE_FINISH_ONLY: String = "Finish your last sentence."

    /**
     * S162 — [CLOSE_MIN] without *"then stop"*, the one part of U18 never removed alone. S153 removed the
     * whole target and the stock close went (end frame 3 → 0) with the focus (story 9 → 5, list 0 → 4).
     * *"with your last sentence finished"* already terminates, and this model has twice narrated a stated
     * ending back as its last line (S148 *home* 12/12, S149 *"The day ended"* 26/30).
     */
    internal const val CLOSE_NO_THEN_STOP: String = "Close on one detail — with your last sentence finished."

    /**
     * S176 — [CLOSE_MIN] with *"last"* gone from the termination half, the target and *"then stop"* kept. Over 113
     * default-base openers 15 last lines read *"the last thing I felt / saw"* or *"the last detail:"*; S91 measured
     * `last` echoed 1/60 on Bonsai, so on Apple it is a hypothesis. *"every sentence"* keeps the termination S77 measured
     * (`ends_clean` 22/30 → 29/30) without naming a final one (`docs/plans/session-176-stock-close.md`).
     */
    internal const val CLOSE_NO_LAST: String = "Close on one detail, then stop — with every sentence finished."

    /**
     * S176 — [CLOSE_MIN] with the target pointed at a place: *"of a place you went"*, and nothing else. U18's focus job
     * stays (S153: without a target the openers listed and recited); the abstract *"detail"* was free to land on the
     * day, the weather or a feeling (35 / 19 / 15 of 113 default-base last lines). *"you saw"* stays out: S91 measured
     * `saw` echoed 43/60 (`docs/plans/session-176-stock-close.md`).
     */
    internal const val CLOSE_PLACE_DETAIL: String =
        "Close on one detail of a place you went, then stop — with your last sentence finished."

    /**
     * S153 — [CARRY] with *"how you got there"* swapped for a cue that names only what is fed. S152 found
     * the phrase doing double duty: it invents compass bearings (no route is fed) AND holds back the stock
     * close. *"on the way"* keeps the movement between stops without asking for a route.
     */
    internal const val CARRY_ON_WAY: String =
        " Let something carry you from one stop to the next — why you went, what happened on the way."

    /** [TaskStory.JOINED_PAST]'s tense sentence, the end state removed (S149). */
    internal const val PAST: String = "Write it in the past."

    /** The task's arc contrast, byte-exact since S77 v6. */
    internal const val ARC_NOT_LIST: String = " rather than a list of places"

    /** The task's copy of the eat rule, byte-exact since S70. */
    internal const val TASK_EAT: String = "; if you ate, only the places listed to eat"

    /** The shipping task's end-state-and-tense sentence, shared so every story but [TaskStory.JOINED_PAST] carries it byte-exact. */
    internal const val DAY_DONE: String = "The day is done: write it in the past."

    /** Arm B's one added sentence, shared so the cycle 2 composites carry it byte-exact. */
    private const val CARRY: String =
        " Let something carry you from one stop to the next — why you went, how you got there, " +
            "what happened."

    /** S152 — [CARRY] without *"how you got there"*, the one part naming a channel nothing feeds. */
    internal const val CARRY_NO_ROUTE: String =
        " Let something carry you from one stop to the next — why you went, what happened."

    /**
     * S90 — **BUILT, RUN, AND REJECTED.** Kept byte-exact because the numbers below are only
     * reproducible if the losing arm still exists, and because half of it was right.
     *
     * ## The result
     *
     * Ten anchors, rotating both arms, the only difference this base:
     *
     * | | [plainTask] | this |
     * |---|---|---|
     * | `clean` | **8/10** | **3/10** |
     * | records with a leak | **1** | **6** |
     * | words | 196 | 220 |
     * | listings named | 25/146 | 38/146 |
     * | uses of `saw` | 14 | **6** |
     * | uses of `past` | 6 | **7** |
     *
     * ## What it settled anyway — two things worth more than the arm cost
     *
     * **`saw` was ours and `past` was not.** Removing *"Close on something you saw"* halved `saw`,
     * 14 → 6. Removing *"write it in the past"* moved `past` not at all, 6 → 7 — so *"walked past the
     * lighthouse"* was never caused by the tense instruction. **The scaffold contains the word in
     * every prompt, so a presence test can only ever show correlation; only removal shows cause.** The
     * same trap swallowed the wind hypothesis twice in one session. That is the methodological finding
     * of S90 and it outlives this string.
     *
     * **Losing the close's TARGET is what cost the leaks.** *"End cleanly"* is a better instruction by
     * the no-prose-hinting rule and a worse one in every measured way, because *"close on something
     * you saw"* was not only about the close: it kept the piece pointed at ONE concrete thing. Without
     * it the openers ran longer and turned into inventories — named 25 → 38, and La Macarena named
     * **8 of 8** listings and truncated. Listing names carry town names (`Cheshire Glassworks`,
     * `Huntsville Speedway`), so an inventory leaks: the six leaks are all town names. S89's "the leak
     * is in the menu, not the pins", arriving through the front door.
     *
     * ⇒ **The fix is not to restore `saw`.** It is a META-WORDED TARGET — a close that still points at
     * one concrete thing without handing over a content word. That is S91's second arm.
     */
    @Suppress("unused")
    private fun leanTaskRejected(emphasis: String): String = leanTask(emphasis)

    /**
     * S90 — [plainTask] with the two **content words we hand over** taken out.
     *
     * The generalisation of the wind finding, applied to the task itself. Checking every frequent word
     * in 30 recorded openers against our scaffold and against the place's own data separated three
     * classes, and only one of them is ours to fix:
     *
     *  - **ours** — `past` 13/30 (13/13 from the scaffold, 1/13 from the data) and `saw` 24/30 (24/24).
     *  - **the data's** — `wind` 27/30 and `old` 23/30, neither of which appears in our words at all.
     *  - **the model's own** — `walk` 27/30, **0/27** from our scaffold and only 9/27 from the data.
     *    Which is why no word-level edit could ever have moved *"I walked"*, and the rotating start
     *    could: 9/10 → 3/10.
     *
     * **`past` is the clean one.** The task said *"The day is done: write it in the past"* — a TENSE
     * instruction. All 12 uses across the openers are **spatial**: *walked past the Eiffel, walked past
     * the lighthouse, brushing past my coat*. Not one is the tense we asked for. So the word is dropped
     * and *"The day is done."* carries the completion on its own. **Watch present-tense drift** — that
     * is what the dropped half was for, and it has been seen at ~1/10 historically.
     *
     * **`saw` we stated twice**, once in the menu heading *"Things you saw and did today:"* and once in
     * the close. The heading stays (it is a label over data); the close gives it up.
     *
     * **And the close goes META** (the user's steer): *"Close on something you saw, then stop"* →
     * *"End cleanly"*. An instruction built from words that can only be read as instructions cannot be
     * echoed back as prose — which is the entire failure mode. *"with your last sentence finished"*
     * survives verbatim: that is the clause S77 measured as holding termination (`ends_clean` 22/30 →
     * 29/30), and it is already meta.
     *
     * **What the dropped target was also doing** ([[project-directives-do-double-duty]]): *"close on
     * something you saw"* pushed the ending onto a concrete detail, the descendant of v4's *"End on a
     * specific detail, not a summary of the day."* Without a target the close may drift back to
     * summary. So the read counts three things: `ends_clean`, present-tense openers, and **whether the
     * last sentence is a concrete thing or a summing-up**.
     *
     * Still handed over and not yet touched, in case this reads well and there is appetite for more:
     * `stops` (23/30 come back as *"I stopped at"* — though the data says it too, so it is not clean),
     * plus `places`, `went` and `real`.
     */
    private fun leanTask(emphasis: String): String =
        "Write it now — three stops, two or three sentences each, $emphasis, " +
            "as one day going by rather than a list of places. The day is done. " +
            "Real specifics from what you were given, no generic scene-setting. Name the real places " +
            "you went; if you ate, only the places listed to eat. End cleanly, with your last " +
            "sentence finished."
}
