package uk.co.zlurgg

import uk.co.zlurgg.game.ArmRails
import uk.co.zlurgg.game.ModelRoute
import uk.co.zlurgg.game.armRailsFor
import uk.co.zlurgg.game.armRailsNamed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * S128 — **which arm the Android app plays, as a thing that can fail rather than a thing you read.**
 *
 * This test exists because the answer was wrong for seven sessions and nothing could say so.
 * [uk.co.zlurgg.game.GameSession]'s `armRails` parameter defaults to [ArmRails.BASELINE] — correct
 * and deliberate, because a default-constructed `ArmRails` is byte-exact with what S111 ran, which is
 * what keeps the Bonsai baseline untouched by construction. What was missing is that **this app never
 * passed one**, so it silently inherited that default while iOS resolved [armRailsNamed] and got
 * [ArmRails.DEFAULT]. S121 moved what an unnamed launch plays and only one front-end followed.
 *
 * The failure was invisible from every direction available at the time: the build passed, 799 tests
 * passed, a symbol grep for the missing capabilities found them present in `commonMain`, and the app
 * had no badge that named its arm. So the check is not "does the code compile" — it is **what value
 * does this platform actually hand the engine**, asserted against the resolver iOS uses.
 *
 * Pinned per rail rather than as one equality, so a future default move that drops one of them says
 * which one. The equality is asserted too — the two together mean *the same arm, for the same reasons*.
 */
class PlayedArmTest {

    @Test
    fun `the app plays the resolver's default and not the parameter default`() {
        assertEquals(armRailsFor(ModelRoute.BONSAI, null), playedArm, "the app must play what an unnamed launch plays")
        assertEquals(playedArm, playedArmFor(null), "an absent launch extra is the unnamed launch")
        assertEquals(ArmRails.DEFAULT, playedArm)
        // S162 — Android's narrator is Bonsai: it must never play the Apple route's default.
        assertNotEquals(ArmRails.APPLE_DEFAULT, playedArm)
        // The specific regression. BASELINE is a fine arm and a necessary one; it is not the product.
        assertNotEquals(ArmRails.BASELINE, playedArm, "S121 moved the default and Android must follow")
    }

    @Test
    fun `the three player-surface rails reach this platform`() {
        // Each merged into the default after a played game rather than a batch read — S122/S124 built
        // them and S125 merged the last two. All three were dark on Android until S128.
        assertTrue(playedArm.maskAnswerTerms, "the answer's terms are covered on screen (S122 -> S125)")
        assertTrue(playedArm.guessPathLine, "the reveal draws the great-circle path (S124 -> S125)")
        assertTrue(playedArm.clueOnDemand, "Ask Pip can be pressed (S124 -> S125)")
    }

    @Test
    fun `the badge names the arm in the width a badge has`() {
        // What `GameScreen` renders in the top-start corner. `switches` and not `label` for S125's
        // reason: the full label truncates to `v11_…` for both arms a playtest is choosing between.
        assertEquals("default", playedArm.switches)
    }
}
