package uk.co.zlurgg.game

/**
 * S94 — the message for an EARNED advance: the guess cleared one or more rungs, so Pip names what the
 * player just got right and points at what is left.
 *
 * Replaces `buildCountryWinMessage` / `buildStillRightCountryMessage` /
 * `buildRightCountryWrongRegionMessage` — three near-identical strings that existed only because the
 * giant/normal split had to be spelled out at each branch. The chain says which rungs were cleared, so
 * one function covers every shape of it, including clearing two at once ("United States, Texas").
 *
 * Deterministic, not model-voiced: the player must understand unambiguously that they got something
 * right ([[e2b-voice-not-referee]]).
 *
 * S143 — [lastAsk] is the line that sends the player to the LAST rung. The bench's asks for the exact
 * spot; the web page asks for the place (plan `web-generator-kmp` §3e), so it passes its own and the
 * app's string stays byte-identical.
 */
fun buildAdvanceMessage(chain: List<Rung>, from: Int, to: Int, lastAsk: String = LAST_RUNG_ASK): String {
    val lo = from.coerceIn(0, chain.size)
    val hi = to.coerceIn(lo, chain.size)
    val cleared = chain.subList(lo, hi).joinToString(", ") { it.name }.ifBlank { "that one" }
    if (to >= chain.lastIndex) {
        return "🎉  You've got it — $cleared! That's where I went.\n$lastAsk"
    }
    val ask = when (chain[to].kind) {
        RungKind.REGION -> "Which part of it, though?"
        RungKind.TOWN -> "Now — whereabouts exactly?"
        RungKind.COUNTRY -> "Keep going."
    }
    return "✅  Right — $cleared! $ask"
}

/** The bench's ask for the last rung; see [buildAdvanceMessage]. */
const val LAST_RUNG_ASK = "Now — can you pin down exactly where I was?"

/**
 * S94 — reveal-and-advance: three guesses spent at one rung, so Pip gives it away and the ladder drops.
 * The concession is deliberate — it is what keeps the ladder always progressing and the town rung a
 * bonus rather than a wall (design, 2026-08-04).
 */
fun buildRungRevealMessage(rung: Rung): String =
    "📜  That's three guesses gone, so I'll give you that one — I was in ${rung.name}."

/**
 * S125 — **what the last guess is told**, and it is one string rather than a per-band set.
 *
 * ONE line, deliberately. A per-band variant would be a second thing that can disagree with the
 * distance printed beside it — which is the defect it exists to fix: a 857 km miss was called *"you
 * were close"*. This states the end and nothing else, and the emote and the distance the caller
 * appends carry the geometry. `endGame(OUT_OF_GUESSES)` fires immediately after, so *"here is where
 * I went"* is a promise the very next frame keeps.
 */
const val LAST_GUESS_LINE = "That was your last guess — here is where I actually went."

/**
 * S94 — the deterministic line used when the model call throws, returns blank, or leaks. Rung-aware
 * for the same reason [buildVerdictUserMessage] is: the band's own [DistanceBand.verdict] strings are
 * written against the planet, and the bands are no longer measured against it below the country rung.
 */
fun fallbackVerdictLine(band: DistanceBand, rung: RungKind?): String =
    if (rung == null || rung == RungKind.COUNTRY) band.verdict else band.withinRungVerdict

/**
 * S124 — **does this guess end the game?** The ONE definition, asked by two callers.
 *
 * Three spent at the last rung: there is no rung to drop to, so the ladder stops instead of
 * advancing. It exists as a function because the two places that need it are 90 lines apart — the
 * verdict has to know before it speaks, and the ladder has to know after — and *a rail with two
 * matching rules has two answers to one policy question* (S81/S101/S102, three times already).
 */
fun endsTheGame(chain: List<Rung>, fromRung: Int, spentAfter: Int): Boolean =
    spentAfter >= GUESSES_PER_RUNG && fromRung >= chain.lastIndex

/**
 * S95 — **a refused pin: free, no distance, and why** ([outsideEstablishedUnit]). Moved out of
 * `GameSession` at S141 so the page's refusal ([refusedPin]) speaks the same line.
 *
 * [where] is the guess's place label. The app always has one to give (`"there"` when the geocode named
 * nothing); the page has no geocoder and passes null, which drops the clause rather than inventing one.
 */
fun buildPinRefusalMessage(unit: Rung, where: String?): String {
    val that = if (where == null) "" else "That's $where — "
    return "🚫  ${that}I didn't leave ${unit.name}. Have another go, this one's free."
}
