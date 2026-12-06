package uk.co.zlurgg.narrator

import kotlin.concurrent.Volatile

/**
 * S110 — the arm selector. One [PlaceNarrator] the game holds, delegating to whichever generator is
 * currently armed.
 *
 * **Why a delegate rather than two GameSessions or a rebuild-per-arm:** the comparison is only worth
 * anything if both arms go through the SAME instrument — the same ladder batch, the same scripted
 * player, the same recorder, the same `resolveGuess`. Two build variants would make the arms differ
 * by everything that differs between two builds, which is the control failure
 * [[feedback-verify-the-control-is-held]] exists to prevent. Swapping one field cannot.
 *
 * **Every identity member forwards**, so a record written mid-session names the generator that
 * actually produced it. That is the whole point: a record labelled by a constant chosen at
 * construction would say "Bonsai" for a Nano game and nothing downstream could tell.
 *
 * Not thread-safe against a swap DURING a generation, and deliberately so — swapping arms mid-batch
 * is not a thing to make safe, it is a thing not to do. Swap between batches.
 */
class SwitchableNarrator(initial: PlaceNarrator) : PlaceNarrator {

    @Volatile
    var active: PlaceNarrator = initial
        private set

    /** Arm a generator. Between batches only — see the class note. */
    fun arm(narrator: PlaceNarrator) {
        active = narrator
    }

    override val backend: String get() = active.backend
    override val modelName: String get() = active.modelName
    override val modelPath: String get() = active.modelPath
    override val modelVersion: String? get() = active.modelVersion

    override suspend fun opener(system: String, user: String, seed: Int) = active.opener(system, user, seed)
    override suspend fun verdict(system: String, user: String, seed: Int) = active.verdict(system, user, seed)
    override suspend fun clue(system: String, user: String, seed: Int) = active.clue(system, user, seed)
    override fun cancel() = active.cancel()
}
