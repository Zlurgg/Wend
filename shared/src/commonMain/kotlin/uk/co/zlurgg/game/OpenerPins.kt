package uk.co.zlurgg.game

import uk.co.zlurgg.harness.NearPin

// S111 — MOVED HERE FROM `GameSession`, so the two narrator arms feed the same opener.
//
// `OpenerSlice` (the iOS front-end) fed EVERY deduped pin while `GameSession` applied this
// hold-back, which meant the iOS opener was handed the three most famous pins Android deliberately
// withholds — and pins occupy the primacy slots, the strongest naming lever the message has. A
// difference in what the two arms are FED is a difference the read would have scored as a
// difference in the MODEL. One implementation, both callers.

/**
 * S98 — **the opener's floor. Nothing is reserved for the clues until the opener has this many
 * near-pins** (user, S98 mid-session).
 *
 * The reserve was first written as *"take the best three, unconditionally"*, which is the version
 * the kickoff costed: it leaves the opener **no pin at all in 7 of 10 games**, on the channel S88 and
 * S90 measured as its strongest naming lever (a fed landmark named ~3× as often as an ordinary
 * listing; 60% naming at menu position 1–3 against 11% at 7+). That is the wrong way round. **The
 * opener is the surface every game has and the clue is the surface some games reach**, so the opener
 * is fed first and the clues take the **surplus**, best-first.
 *
 * Three, because that is the count at which a game has *just enough for one surface or the other*:
 * at three or fewer the opener keeps all of them and the clue slices fall back to menu listings,
 * which is what S97 fed all the way through and what 22 of its 23 clues were grounded in.
 *
 * **The clues are much less starved by this than the arithmetic suggests**, and the reason is worth
 * stating because it is what makes the floor cheap: [dealTownCluePools] leads its slices with the
 * reserve *and then with the fed pins the opener did not name*. The opener names a median of 2 items
 * of ~20, so most fed pins survive unnamed and are still the recognisable line at the head of a clue.
 * The reserve buys **certainty** that the best pin reaches a clue, not the pins themselves.
 */
const val OPENER_MIN_PINS = 3

/**
 * S98 — **the most near-pins that can be held back from the opener for the clues**, taken from the
 * head of the ranking and only out of the surplus above [OPENER_MIN_PINS].
 *
 * [NearPinFetcher] returns pins best-first by sitelinks; the reserve is split off after
 * `withoutMenuDuplicates` (so a pin the menu already carries is never reserved) and carried on
 * [OpenerInfo.cluePins], which nothing on the opener path can reach.
 *
 * **This overturns a note, and the note was written before anyone counted.** S79 forbade reserving
 * listings up front because *"you cannot predict the model's picks, so partitioning starves the
 * opener"*. Measured on the S97 batch: the opener is fed a **median of 20 items and names 2**, with
 * a median of 17 spare. There is no starvation to protect against on the menu side — and on the pin
 * side, which is genuinely scarce, [OPENER_MIN_PINS] is what protects it.
 *
 * The opener's naming stays the **pre-registered** first row of this session's read, because the
 * reserve still changes its feed in the games that have surplus. **The revert is named in advance:
 * drop this to 1** and re-run — not to a third value on one batch, which is fitting the sample.
 *
 * **The menu cannot be held back the same way**, which is why the reserve is pins-only:
 * `balanceListings` dedups, groups by section type, shuffles within type and round-robins across
 * types. It is a balanced shuffle with no ranking to take a head off. When there is no surplus — and
 * two of ten S97 games had **zero** pins at all — the slices top up from the menu instead
 * ([dealTownCluePools]).
 */
const val CLUE_RESERVED_PINS = 3

/**
 * How a game's ranked near-pins divide between the opener and the clue reserve.
 *
 * Two lists rather than a count, because both halves are recorded: [opener] is what the prompt was
 * actually given and [reservedForClues] is what the ladder may lead a slice with.
 */
data class OpenerPinSplit(
    val opener: List<NearPin>,
    val reservedForClues: List<NearPin>,
)

/**
 * Split [ranked] — best-first by sitelinks, already `withoutMenuDuplicates` — into the opener's
 * feed and the clue reserve.
 *
 * The opener is fed first and the clues take the **surplus** above [OPENER_MIN_PINS], best-first,
 * capped at [CLUE_RESERVED_PINS].
 */
fun splitOpenerPins(ranked: List<NearPin>): OpenerPinSplit {
    val surplus = (ranked.size - OPENER_MIN_PINS).coerceAtLeast(0)
    val reserved = ranked.take(minOf(CLUE_RESERVED_PINS, surplus))
    return OpenerPinSplit(opener = ranked.drop(reserved.size), reservedForClues = reserved)
}

/**
 * S164 — **the planned-day split: the opener keeps only the pins a day there could reach; the rest go to the
 * clues** (user, S163: *"we can use the famous landmarks for clues … rather than part of the opener we serve"*).
 * Off unless [ArmRails.pinsWithinReach].
 *
 * Pins further than [reachKm] (the distance arm's *further out* edge, so nothing the opener is fed is ever
 * *"a long way out"*) go to the reserve, **uncapped**. Then [splitOpenerPins] runs on the near pins exactly as it
 * runs on all of them today, so this arm differs from its control by the distance cut alone.
 *
 * **Why the cap does not apply to the far pins:** [CLUE_RESERVED_PINS] limits how much the reserve may take
 * *from the opener* — it protects the opener's floor, and this arm sets that floor aside on purpose. So the
 * reserve records every far pin, honestly. **That buys the clues nothing extra:** [dealTownCluePools] leads its
 * three slices with the first three pins (nearest band first, S105b) and queues the rest behind the menu fill,
 * so a pin past the third lead is not dealt either way. **And where no pin is near, far pins take every lead**
 * — the wrong-place risk S105b was built against, concentrated in the newly pinless games.
 *
 * **What it costs, counted before building** (`docs/plans/session-164-reach-arm.md`): over 361 unique
 * anchors the opener has no pin at all in 35% of games, against 10% today, and the angle rotation's
 * OLDEST/WATER cells can move with the pins (14 of S163's 30 games change their viable set).
 *
 * A pin with a missing WDQS distance is recorded at 0.0 km and stays with the opener (a known defect,
 * 9 of 2,450 pins, S163).
 */
fun splitOpenerPinsWithinReach(ranked: List<NearPin>, reachKm: Double): OpenerPinSplit {
    val (near, far) = ranked.partition { it.km <= reachKm }
    val nearSplit = splitOpenerPins(near)
    return OpenerPinSplit(opener = nearSplit.opener, reservedForClues = nearSplit.reservedForClues + far)
}
