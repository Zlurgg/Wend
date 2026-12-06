package uk.co.zlurgg.game

/*
 * S115 — **the reveal and the error, projected once for both front-ends.**
 *
 * These are the two surfaces S114's port left behind, and the kickoff called both *needed*: on iOS
 * the reveal said only "Play again" and the error screen printed the raw `errorDetail`.
 *
 * They are here rather than written twice for the reason [ChatItems] is here: **a second hand-written
 * copy is a second chance to pick the wrong field** (S114). That is not hypothetical for this exact
 * surface — S62 fixed a mislabel where the reveal's "closest guess" line was rendering the LAST guess
 * instead of [GameState.bestGuessResult], and a Swift copy written from the Compose one is precisely
 * how that comes back on one platform only.
 *
 * The line the split falls on is S114's: **the MEANING of a state is shared, its PRESENTATION is
 * not.** What the reveal SAYS is one answer; whether it is a band above the thread, a dialog, or a
 * whole screen is each front-end's own business and they already differ.
 */

/**
 * What the reveal tells the player: the headline, the answer, and how close they got.
 *
 * [closest] is null when no guess was ever committed — a player who gave up on the first rung has no
 * closest guess, and "your closest guess was ~0 km away" would be a lie rather than an omission.
 */
data class RevealCopy(
    val headline: String,
    val anchorLabel: String,
    val closest: String?,
    /**
     * S116 — **why this was a win when the two pins are far apart**, or null when it wasn't one.
     *
     * A landmark win ([uk.co.zlurgg.game.LANDMARK_RADIUS_KM]) is earned by pinning somewhere Pip
     * named rather than the answer itself, so the reveal frames a guess pin and an answer pin that
     * can be 30 km apart under a headline saying "You got it!". Without a line naming what the
     * player actually found, that reads as the game being broken.
     */
    val foundVia: String?,
)

/**
 * The reveal copy for this state, or null when there is nothing to reveal (no opener yet).
 *
 * Two arities rather than one with a default, because **a Kotlin default argument does not cross the
 * ObjC seam** — Swift would see only the two-argument form and the iOS front-end would have to name
 * the unit itself, which is one more place for the two platforms to disagree about a rule that is
 * supposed to be shared (S104: one rule, one unit, both surfaces).
 */
fun GameState.revealCopy(): RevealCopy? = revealCopy(deviceUsesMiles())

/** [revealCopy] with the unit supplied, which is what makes the projection testable. */
fun GameState.revealCopy(usesMiles: Boolean): RevealCopy? {
    val opener = opener ?: return null
    return RevealCopy(
        // S116 — **three endings, three headlines.** It read `correctGuess || winReached`, and
        // [GameState.winReached] is a LADDER POSITION, not a win: a player who took the country and
        // then ran out of guesses at the town was congratulated and then shown the answer. The
        // playtest hit it — `game-20260904-173228-ko-lipe.json`, `outcome: OUT_OF_GUESSES`,
        // `matched: false` on all four guesses, `win_reached: true` on all four — and a human saw it
        // on `game-20260905-093148-mangshi.json`.
        //
        // S63's reason for crediting [winReached] is *"a country win counts, even when they revealed
        // via **Show me** without nailing the town"*, and that reason assumes **the player chose to
        // stop**. It does not reach [GameOutcome.OUT_OF_GUESSES]. Rather than patch the boolean, the
        // three endings get three lines: you found it, you stopped while ahead, you ran out. The
        // middle one still credits the ladder S63 wanted credited — it just doesn't claim the win.
        //
        // Deliberately phrased for a ladder that may have no REGION rung: [winReached] means the town
        // rung was reached by guessing, which is COUNTRY alone in some chains and country + region in
        // others, so the line cannot name the unit it cleared.
        headline = when {
            correctGuess -> "You got it!"
            outcome == GameOutcome.OUT_OF_GUESSES -> "Out of guesses!"
            winReached -> "You were closing in!"
            else -> "Pip went to…"
        },
        anchorLabel = opener.anchorLabel,
        // S62 — exact km lives on the REVEAL only (the live thread is band-only), and it is the
        // CLOSEST guess, not the last one.
        closest = bestGuessResult?.let {
            "Your closest guess was ~${formatDistance(it.distanceKm, usesMiles)} away."
        },
        // S116 — the winning guess, not the closest one: a landmark win need not be the nearest pin
        // to the ANSWER, which is the whole reason it exists. [GameState.guessResult] is the last
        // scored guess, and on a win the game ends on it.
        foundVia = guessResult?.takeIf { correctGuess }?.landmark?.let {
            "You pinned ${it.name} — one of Pip's stops that day."
        },
    )
}

/** A headline and an optional supporting line for a failed game. */
data class ErrorCopy(
    val headline: String,
    val detail: String?,
)

/**
 * Typed copy per [ErrorKind].
 *
 * [detail] is the raw engine string and is used ONLY by [ErrorKind.UNKNOWN] — the kinds we named are
 * the ones we can say something useful about, and printing a stack-shaped string underneath a plain
 * sentence helps nobody. iOS was showing that raw string for every kind before this existed.
 */
fun GameState.errorCopy(): ErrorCopy = errorCopy(errorKind, errorDetail)

/** [errorCopy] by parts, for the test and for any caller holding a kind rather than a state. */
fun errorCopy(kind: ErrorKind?, detail: String?): ErrorCopy = when (kind) {
    ErrorKind.MENU_FETCH_FAILED -> ErrorCopy(
        "Pip couldn't find their bearings.",
        "The guidebook for that place didn't load just now. Try again in a moment — Pip will head out again.",
    )
    ErrorKind.AREA_TOO_QUIET -> ErrorCopy(
        "Pip wandered too far from anything interesting.",
        "Try again — Pip will start somewhere new.",
    )
    ErrorKind.MODEL_FAILED -> ErrorCopy(
        "Pip got stuck thinking.",
        "Try again — the model didn't write anything usable that time.",
    )
    ErrorKind.UNKNOWN, null -> ErrorCopy("Something went wrong.", detail)
}
