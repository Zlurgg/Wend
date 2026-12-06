package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * S113 — **the arm-name table, which is what makes a record attributable.**
 *
 * `armRailsNamed` is the single place both platforms turn `-arm <name>` into rails, and the front-end
 * treats an unresolved name as fatal precisely so a typo cannot silently produce a baseline batch
 * filed under another arm's name. That contract is worth a test: it is structure, not prose
 * ([[feedback-dont-unit-test-prompt-prose]]), and a mis-resolved arm makes every number in a batch
 * unreadable rather than merely wrong.
 *
 * The bar this clears is narrow on purpose — **that each name varies the axis it says it varies, and
 * only that axis.** "The narrator is the only thing an arm may vary" was written against two wirings
 * that differed because nobody noticed they differed (S111); the same failure at this layer is an arm
 * that quietly moves a second field.
 */
class ArmRailsTest {

    @Test
    fun `the mask is the DEFAULT now — and baseline still strips`() {
        // S125 — merged (user): *cover the answer, do not delete it*. The strip is not added to, it
        // is switched OFF — the feed's `forbidden` list is empty under the mask, so the article
        // reaches the model whole and nothing downstream copies a hole.
        assertTrue(ArmRails.DEFAULT.maskAnswerTerms, "the mask merged at S125")
        assertTrue(armRailsFor(ModelRoute.BONSAI, null)!!.maskAnswerTerms, "and an unnamed launch plays it")
        // Reversible, and the line that reverses it is in docs/notes/arm-archive.md.
        assertTrue(!ArmRails.DEFAULT.copy(maskAnswerTerms = false).maskAnswerTerms)
        // Every arm a PRIOR number was measured on must still strip, or that number moves without
        // being rerun. `baseline` is the anchor for every pre-S121 Apple figure.
        for (n in listOf(
            // NOT `default` or `sampled-rotate-no-short-note` — that pair IS the default, and it
            // masks by design since S125. These are the arms older numbers were taken on.
            "baseline", "v11", "sampled", "seeded",
            "seeded-rotate", "seeded-rotate-no-short-note", "seeded-rotate-leakrank", "menu-filter",
        )) {
            assertTrue(!armRailsNamed(n)!!.maskAnswerTerms, "arm '$n' must still strip")
        }
        // The two names are retired: both resolved to the default once the rail moved into it.
        assertNull(armRailsNamed("mask"))
        assertNull(armRailsNamed("seeded-rotate-mask"))
    }

    @Test
    fun `the default is byte-exact with what every prior number was measured under`() {
        val d = ArmRails.BASELINE
        assertEquals(OpenerRail.V11, d.openerRail)
        assertTrue(d.retries)
        assertEquals(false, d.sampled, "greedy is what S112 measured")
        assertEquals(0.5, d.temperature, "Bonsai's borrowed constant, and run 1's")
    }

    @Test
    fun `an unknown arm does not resolve`() {
        // The front-end turns this into a fatalError. A silent fall back to BASELINE is the failure
        // this returns null to prevent.
        assertNull(armRailsNamed("smapled"))
        assertNull(armRailsNamed("sampled-t9"))
        assertNull(armRailsNamed(""))
    }

    /**
     * S121 — **this test used to read `an absent arm is the baseline`, and the default moved.**
     *
     * Kept as one test rather than split, because the pair is the point: the unnamed launch changed
     * and the NAMED baseline did not. `baseline` staying reachable is what keeps every pre-S121
     * number reproducible (S119: *the arm you measure may not be the arm the app plays*).
     */
    @Test
    fun `an absent arm is the DEFAULT - and baseline is still reachable by name`() {
        assertEquals(ArmRails.DEFAULT, armRailsFor(ModelRoute.BONSAI, null))
        assertNotEquals(ArmRails.BASELINE, armRailsFor(ModelRoute.BONSAI, null))
        assertEquals(ArmRails.BASELINE, armRailsNamed("baseline"))
        assertEquals(ArmRails.BASELINE, armRailsNamed("v11"))
    }

    @Test
    fun `the decoder arm varies the decoder and nothing else`() {
        val a = armRailsNamed("sampled")!!
        assertTrue(a.sampled)
        // Retries come back ON under sampling — a varying seed is what makes attempt N+1 a genuinely
        // different generation, so leaving them off would keep the rails inert for a reason that no
        // longer holds.
        assertTrue(a.retries)
        assertEquals(ArmRails.BASELINE.openerRail, a.openerRail)
        assertEquals(ArmRails.BASELINE.temperature, a.temperature)
        assertEquals(ArmRails.BASELINE.maxMenuLines, a.maxMenuLines)
    }

    @Test
    fun `the temperature arm varies the temperature and nothing else`() {
        val a = armRailsNamed("sampled-t10")!!
        assertEquals(1.0, a.temperature)
        // It is read against `sampled`, not against greedy, so every OTHER field must match that arm.
        val sampled = armRailsNamed("sampled")!!
        assertEquals(sampled.copy(temperature = 1.0), a)
    }

    @Test
    fun `each angle arm varies the angle policy and nothing else`() {
        val sampled = armRailsNamed("sampled")!!
        assertEquals(sampled.copy(anglePolicy = AnglePolicy.ROTATE), armRailsNamed("sampled-rotate"))
        assertEquals(sampled.copy(anglePolicy = AnglePolicy.HOME), armRailsNamed("sampled-home"))
        // It must NOT be on anywhere else — every prior number was measured on the caller's cell.
        assertEquals(AnglePolicy.CALLER, ArmRails.BASELINE.anglePolicy)
        assertEquals(AnglePolicy.CALLER, armRailsNamed("sampled-t10")!!.anglePolicy)
    }

    /**
     * S117 — **the sampling-mode arm.** `top: 20` is Bonsai's `TOP_K` and has been hardcoded on the
     * Apple arm since S113; Apple's `SamplingMode` is an either/or where Bonsai runs top-k and top-p
     * together, so the Apple arm has been running half of another model's sampler and calling it a
     * setting. This arm swaps the half.
     *
     * It is read against `seeded`, not against greedy — a mode is meaningless without sampling — so
     * every other field must match that arm.
     */
    @Test
    fun `the nucleus arm varies the sampling mode and nothing else`() {
        val seeded = armRailsNamed("seeded")!!
        assertEquals(SamplingMode.TOP_K, seeded.samplingMode, "S113's arms are all top-k")
        assertEquals(seeded.copy(samplingMode = SamplingMode.NUCLEUS), armRailsNamed("seeded-nucleus"))
        // `sampled-nucleus` was removed at S125 — unseeded, never reported, and S117 read NUCLEUS on
        // the seeded arm above precisely because a sampled replay is only paired if the seed is too.
        // The default is what every prior number was measured under, greedy and sampled alike.
        assertEquals(SamplingMode.TOP_K, ArmRails.BASELINE.samplingMode)
        for (n in listOf("baseline", "sampled", "sampled-t10", "seeded", "menu-filter")) {
            assertEquals(SamplingMode.TOP_K, armRailsNamed(n)!!.samplingMode, n)
        }
    }

    /**
     * S117 — a label is how a record is attributed, and a mode under argmax would be a claim about a
     * decoder that never ran. Greedy has no distribution to truncate.
     */
    @Test
    fun `the label names the sampling mode only when the arm actually samples`() {
        assertTrue(armRailsNamed("seeded-nucleus")!!.label.contains("nucleus"))
        assertTrue(!ArmRails.BASELINE.copy(samplingMode = SamplingMode.NUCLEUS).label.contains("nucleus"))
        assertTrue(!armRailsNamed("seeded")!!.label.contains("nucleus"))
    }

    /**
     * S117 — **the revert's guard.** S116's menu filter shipped unconditionally and was reverted
     * (`b567200`) because it is against a standing user preference; it survives ONLY as this arm, so
     * the revert can be measured against the places the S116 baselines were taken on rather than
     * merely asserted.
     *
     * The assertion that matters is the DEFAULT, not the arm: a later session flipping `menuFilter`
     * to `true` would re-ship the thing the user twice said they do not want, and it would do it
     * silently, because nothing in a game's output announces that a menu item was dropped.
     */
    @Test
    fun `the menu filter is OFF on the shipping path and varies nothing else when on`() {
        assertTrue(!ArmRails.BASELINE.menuFilter, "the revert IS the default — see b567200")
        assertEquals(ArmRails.BASELINE.copy(menuFilter = true), armRailsNamed("menu-filter"))
        // Greedy on both sides: the arms are matched on generation policy and only the rail is
        // subtracted (S112). A sampled arm against a greedy one would measure the harness.
        assertEquals(ArmRails.BASELINE.sampled, armRailsNamed("menu-filter")!!.sampled)
        // And it must be off on every arm that is not this one, or an S113 number becomes unreadable.
        for (n in listOf("sampled", "sampled-t10", "sampled-rotate", "sampled-home", "seeded")) {
            assertTrue(!armRailsNamed(n)!!.menuFilter, n)
        }
    }

    @Test
    fun `the harness arm varies the pick key and nothing else`() {
        val sampled = armRailsNamed("sampled")!!
        assertEquals(sampled.copy(loopAwarePick = true), armRailsNamed("sampled-notloop"))
        // OFF everywhere else — all four of S113's measured arms ran the old key.
        assertTrue(!ArmRails.BASELINE.loopAwarePick)
        for (n in listOf("sampled", "sampled-t10", "sampled-rotate", "sampled-home")) {
            assertTrue(!armRailsNamed(n)!!.loopAwarePick, n)
        }
    }

    @Test
    fun `the seed-matched arms differ from sampled only where they say they do`() {
        val sampled = armRailsNamed("sampled")!!
        assertEquals(sampled.copy(deterministicSeed = true), armRailsNamed("seeded"))
        assertEquals(
            sampled.copy(deterministicSeed = true, loopAwarePick = true),
            armRailsNamed("seeded-notloop"),
        )
        // OFF for the Bonsai baseline and for every arm S113 actually measured.
        assertTrue(!ArmRails.BASELINE.deterministicSeed)
        for (n in listOf("sampled", "sampled-t10", "sampled-rotate", "sampled-home", "sampled-notloop")) {
            assertTrue(!armRailsNamed(n)!!.deterministicSeed, n)
        }
    }

    @Test
    fun `the stable seed is a function of the place and nothing else`() {
        // The property the whole seed fix rests on: same label, same seed, every call and every run.
        assertEquals(stableSeedFor("Somerville"), stableSeedFor("Somerville"))
        assertTrue(stableSeedFor("Somerville") != stableSeedFor("Stuttgart"))
        // In range for the caller, which adds a small attempt offset to it.
        for (p in listOf("Somerville", "Stuttgart", "Zacatecas", "Vonyarcvashegy", "", "Ōsaka/Kita")) {
            assertTrue(stableSeedFor(p) in 0 until 900_000, p)
        }
    }

    @Test
    fun `the home arm adds exactly one sentence to the v11 task`() {
        // The arm's whole claim is "v11 plus one sentence". A prompt arm that silently changed a
        // second clause would be a bracket reported as an arm.
        val v11 = uk.co.zlurgg.narrator.BonsaiPrompts.OpenerAngle.WEATHER_V11.task
        val home = uk.co.zlurgg.narrator.BonsaiPrompts.OpenerAngle.WEATHER_V11_HOME.task
        val added = "After the third stop you went home. "
        assertEquals(v11.replace("Close on something you saw", added + "Close on something you saw"), home)
        // …and it is an ARM, never dealt by the rotation.
        assertTrue(uk.co.zlurgg.narrator.BonsaiPrompts.OpenerAngle.WEATHER_V11_HOME !in
            uk.co.zlurgg.narrator.BonsaiPrompts.OpenerAngle.ROTATION)
    }

    @Test
    fun `every prompt arm varies only the opener rail`() {
        // S125 — read on the GREEDY tier, which is where these four arms have always been registered.
        // Their `sampled-*` twins were removed: never named in a result, and an unseeded arm cannot
        // answer a prompt question anyway (S113 run 5).
        val cases = mapOf(
            "ban-plain" to OpenerRail.V11_BAN_PLAIN,
            "no-short-note" to OpenerRail.V11_NO_SHORT_NOTE,
            "no-scoping" to OpenerRail.V11_NO_SCOPING,
            "minimal" to OpenerRail.MINIMAL,
        )
        val base = armRailsNamed("no-retries")!!
        for ((name, rail) in cases) {
            assertEquals(base.copy(openerRail = rail), armRailsNamed(name), name)
        }
    }

    @Test
    fun `the label names both axes so a record says which decoder produced it`() {
        assertTrue(ArmRails.BASELINE.label.contains("greedy"))
        assertTrue(armRailsNamed("sampled")!!.label.contains("sampled"))
        // The borrowed default stays OFF the label, so a baseline label is byte-stable across the
        // session that added the knob.
        assertTrue(!armRailsNamed("sampled")!!.label.contains("t="))
        assertTrue(armRailsNamed("sampled-t10")!!.label.contains("t=1.0"))
        assertTrue(armRailsNamed("sampled-rotate")!!.label.contains("rotate"))
        assertTrue(armRailsNamed("sampled-home")!!.label.contains("home"))
        assertTrue(!armRailsNamed("sampled")!!.label.contains("rotate"))
    }

    // ── S124's three arms: two MERGED at S125, one still OFF ─────────────────────────────────────

    @Test
    fun `the two player-surface switches are ON in the default after the S125 merge`() {
        // `path` and `askpip` merged after their first real playtest — see `ArmRails.DEFAULT`. Both
        // are player-surface only and neither can move a generation, so no prior number is affected.
        assertTrue(ArmRails.DEFAULT.guessPathLine, "the path merged at S125")
        assertTrue(ArmRails.DEFAULT.clueOnDemand, "Ask Pip merged at S125")
        // And the pre-merge default is still expressible, which is what makes the merge reversible.
        val preMerge = ArmRails.DEFAULT.copy(guessPathLine = false, clueOnDemand = false)
        assertTrue(!preMerge.guessPathLine && !preMerge.clueOnDemand)
        // `baseline` is untouched by the merge — it is the pre-S121 arm and every older number's anchor.
        assertTrue(!ArmRails.BASELINE.guessPathLine, "baseline must not gain a player surface")
        assertTrue(!ArmRails.BASELINE.clueOnDemand, "baseline must not gain a player surface")
    }

    @Test
    fun `the S124 arms are off everywhere they were not asked for`() {
        // The rule the whole arc runs on: built, tested, left OFF
        // ([[feedback-no-change-on-one-finding]]). Every arm any prior number was measured on must
        // still behave exactly as it did, or that number moves without being rerun.
        for (n in listOf(
            "baseline", "v11", "sampled", "seeded", "default", "sampled-rotate-no-short-note",
            "seeded-rotate", "seeded-rotate-no-short-note", "seeded-default",
            "seeded-rotate-leakrank", "menu-filter",
        )) {
            val a = armRailsNamed(n)!!
            // `path`/`askpip` are no longer "not asked for" — they are the default since S125. The
            // seam is, and it still has zero reads of any kind.
            assertTrue(!a.sectionSeam, "arm '$n' seamed the feed")
            assertTrue(!a.loopTrim, "arm '$n' trimmed a loop")
        }
        assertTrue(!ArmRails.DEFAULT.sectionSeam, "the seam is unread and must stay OFF")
        assertTrue(!ArmRails.DEFAULT.loopTrim, "the loop trim is unread and must stay OFF")
    }

    @Test
    fun `the arms that remain sit on the default and turn on only what they name`() {
        // Each is `DEFAULT` plus its own switch — so a playtest of one is a playtest of the shipping
        // arm plus that switch, and nothing else moved underneath it.
        assertEquals(ArmRails.DEFAULT.copy(sectionSeam = true), armRailsNamed("seam"))
        assertEquals(ArmRails.DEFAULT.copy(loopTrim = true), armRailsNamed("looptrim"))
        // Retired at S125 when they merged: an arm name resolving to the default says nothing, and
        // `docs/notes/arm-archive.md` holds the line that turns them back off.
        assertNull(armRailsNamed("path"))
        assertNull(armRailsNamed("askpip"))
        assertNull(armRailsNamed("path-askpip"))
    }

    @Test
    fun `the label names each S124 arm so a record says which one played`() {
        // A record that cannot say which arm produced it cannot be read afterwards — and S122 lost a
        // played game to exactly this, then S123 found 10 of 10 prior records on the wrong arm.
        assertTrue(armRailsNamed("seam")!!.label.contains("seam"))
        assertTrue(armRailsNamed("looptrim")!!.label.contains("looptrim"))
        // S125 — the default's label DID grow two tokens, deliberately, when the two player surfaces
        // merged. `ArmLabelStabilityTest` is where that move is pinned and acknowledged.
        assertTrue(ArmRails.DEFAULT.label.contains("path"))
        assertTrue(ArmRails.DEFAULT.label.contains("askpip"))
        assertTrue(!ArmRails.DEFAULT.label.contains("seam"))
    }

    /** S162 (user): *"different arms for different models"* — each route's default is its own model's arm. */
    @Test
    fun `each model route has its own default arm`() {
        assertEquals(ArmRails.APPLE_DEFAULT, armRailsFor(ModelRoute.APPLE, null))
        assertEquals(ArmRails.DEFAULT, armRailsFor(ModelRoute.BONSAI, null))
        assertNotEquals(armRailsFor(ModelRoute.APPLE, null), armRailsFor(ModelRoute.BONSAI, null))
        assertNotEquals(ArmRails.APPLE_DEFAULT.label, ArmRails.DEFAULT.label, "a record must say which model's default it ran")
        // An unnamed launch must say its route: the bare resolver no longer guesses one.
        assertNull(armRailsNamed(null))
        // A named arm is the same on either route, and an unknown name is still null on both.
        for (route in ModelRoute.entries) {
            assertEquals(armRailsNamed("baseline"), armRailsFor(route, "baseline"))
            assertNull(armRailsFor(route, "smapled"))
        }
        assertEquals(ArmRails.APPLE_DEFAULT, armRailsNamed("apple-default"))
        assertEquals(ArmRails.DEFAULT, armRailsNamed("bonsai-default"))
    }

    /**
     * S162 — the Apple default is the measured bench arms composed, with the bench's pairing seed taken off.
     * S175 — and no temperature fed: its bench twin is `…-onefigure-nofigure`, and the pre-S175 default stays
     * reachable as `…-onefigure`, which differs from it by that one field.
     */
    @Test
    fun `the Apple default is the process arm plus one figure and no figure without the bench seed`() {
        val bench = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!
        assertTrue(bench.deterministicSeed)
        assertEquals(bench.copy(deterministicSeed = false), ArmRails.APPLE_DEFAULT)
        assertFalse(ArmRails.APPLE_DEFAULT.deterministicSeed, "a player drawing one anchor twice must not get the same day")
        assertEquals(OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE, ArmRails.APPLE_DEFAULT.openerRail)
        assertTrue(ArmRails.APPLE_DEFAULT.openerRail.weatherOneFigure)
        assertTrue(ArmRails.APPLE_DEFAULT.openerRail.weatherNoFigure)
        val preS175 = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure")!!
        assertEquals(OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE, preS175.openerRail)
        assertEquals(preS175.copy(deterministicSeed = false, openerRail = ArmRails.APPLE_DEFAULT.openerRail), ArmRails.APPLE_DEFAULT)
        // Everything else is the Bonsai default's, field for field.
        assertEquals(ArmRails.DEFAULT, ArmRails.APPLE_DEFAULT.copy(openerRail = ArmRails.DEFAULT.openerRail))
    }

    /** S164 — the reach arm is its control plus the one field, and the label says so. */
    @Test
    fun `the reach arm is distance plus plan with only the pin split changed`() {
        val control = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan")!!
        val arm = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach")!!
        assertFalse(control.pinsWithinReach)
        assertTrue(arm.pinsWithinReach)
        assertEquals(control, arm.copy(pinsWithinReach = false))
        assertTrue(arm.label.endsWith(" reach"), arm.label)
        assertFalse(control.label.contains("reach"))
        assertFalse(ArmRails.APPLE_DEFAULT.pinsWithinReach)
        assertFalse(ArmRails.DEFAULT.pinsWithinReach)
    }

    /** S170 — the feed-order arm is the reach arm plus the one field, its rail feeds distances, and the label says so. */
    @Test
    fun `the feed-order arm is the reach arm with only the sort switched on`() {
        val reach = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach")!!
        val arm = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-feedorder")!!
        assertFalse(reach.feedOrder)
        assertEquals(reach, arm.copy(feedOrder = false))
        assertTrue(arm.openerRail.stopDistance, "the sort is inert without distances (S106 → S119: an arm can fire while inert)")
        assertTrue(arm.label.endsWith(" reach feedorder"), arm.label)
        assertFalse(ArmRails.APPLE_DEFAULT.feedOrder)
        assertFalse(ArmRails.DEFAULT.feedOrder)
    }

    /** S165 — the went arms are the reach arm with only the opener rail changed, and their labels say so. */
    @Test
    fun `the went arms are the reach arm with only the opener rail changed`() {
        val reach = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach")!!
        val went = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-went")!!
        val speculate = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-went-speculate")!!
        assertEquals(reach.copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT), went)
        assertEquals(
            reach.copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT_NO_GROUND),
            speculate,
        )
        assertEquals(3, setOf(reach.label, went.label, speculate.label).size, "a record must tell the three apart")
        assertTrue(went.pinsWithinReach && speculate.pinsWithinReach)
        assertFalse(ArmRails.APPLE_DEFAULT.openerRail.story.went.isNotEmpty())
        assertFalse(ArmRails.DEFAULT.openerRail.story.went.isNotEmpty())
    }

    /** S166 — the hook arm is the reach arm with only the opener rail changed, and its label says so. */
    @Test
    fun `the hook arm is the reach arm with only the opener rail changed`() {
        val reach = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach")!!
        val hook = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-hook")!!
        assertEquals(reach.copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_HOOK), hook)
        assertTrue(hook.label != reach.label, "a record must tell the two apart")
        assertTrue(hook.pinsWithinReach)
    }

    /** S173 — the °C arm is the reach arm with only the weather figure removed. S175 — the Apple default drops it too; Bonsai's does not. */
    @Test
    fun `the no-figure arm is the reach arm with only the temperature removed`() {
        val reach = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach")!!
        val arm = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-nofigure")!!
        val rail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_NO_FIGURE
        assertEquals(reach.copy(openerRail = rail), arm)
        val control = reach.openerRail
        assertTrue(rail.weatherNoFigure && !control.weatherNoFigure)
        assertEquals(control.system, rail.system)
        assertEquals(control.story, rail.story)
        assertEquals(control.countryLean, rail.countryLean)
        assertEquals(control.countryName, rail.countryName)
        assertEquals(control.weatherFelt, rail.weatherFelt)
        assertEquals(control.weatherOneFigure, rail.weatherOneFigure)
        assertEquals(control.stopDistance, rail.stopDistance)
        assertTrue(arm.label != reach.label, "a record must tell the two apart")
        assertEquals(
            setOf(
                rail,
                OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE,
                OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_NO_LAST,
                OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_PLACE_DETAIL,
            ),
            OpenerRail.entries.filter { it.weatherNoFigure }.toSet(),
        )
        assertTrue(ArmRails.APPLE_DEFAULT.openerRail.weatherNoFigure, "S175: the Apple default feeds no figure")
        assertFalse(ArmRails.DEFAULT.openerRail.weatherNoFigure, "Bonsai's default is untouched (S162)")
    }

    /** S175 — the default's no-figure arm is the Apple default, bench-seeded, with only the temperature removed. */
    @Test
    fun `the default no-figure arm is the Apple default with only the temperature removed`() {
        val control = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure")!!
        val arm = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!
        val rail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE
        // The control is the pre-S175 default (bench seed aside); since the flip, the arm is the default, bench-seeded.
        assertEquals(control.copy(deterministicSeed = false, openerRail = rail), ArmRails.APPLE_DEFAULT)
        assertEquals(ArmRails.APPLE_DEFAULT.copy(deterministicSeed = true), arm)
        assertEquals(control.copy(openerRail = rail), arm)
        val base = control.openerRail
        assertTrue(rail.weatherNoFigure && !base.weatherNoFigure)
        assertEquals(base.system, rail.system)
        assertEquals(base.story, rail.story)
        assertEquals(base.countryLean, rail.countryLean)
        assertEquals(base.countryName, rail.countryName)
        assertEquals(base.weatherFelt, rail.weatherFelt)
        assertEquals(base.weatherOneFigure, rail.weatherOneFigure)
        assertEquals(base.stopDistance, rail.stopDistance)
        assertTrue(arm.label != control.label, "a record must tell the two apart")
        assertFalse(arm.pinsWithinReach || arm.feedOrder, "nothing of reach rides along")
        // Bonsai's route is untouched (S162).
        assertEquals(ArmRails.DEFAULT, armRailsFor(ModelRoute.BONSAI, null))
        assertFalse(ArmRails.DEFAULT.openerRail.weatherNoFigure)
    }

    /** S176 — each stock-close arm is the Apple default, bench-seeded, with only the opener rail's close changed. */
    @Test
    fun `each stock-close arm is the Apple default with only the close changed`() {
        val control = armRailsNamed("seeded-default-joined-past-trim-onway-onefigure-nofigure")!!
        assertEquals(ArmRails.APPLE_DEFAULT.copy(deterministicSeed = true), control)
        val arms = mapOf(
            "seeded-default-joined-past-trim-onway-onefigure-nofigure-nolast" to
                OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_NO_LAST,
            "seeded-default-joined-past-trim-onway-onefigure-nofigure-placedetail" to
                OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_PLACE_DETAIL,
        )
        for ((name, rail) in arms) {
            val arm = armRailsNamed(name)!!
            assertEquals(control.copy(openerRail = rail), arm, name)
            assertTrue(arm.label != control.label, "a record must tell $name from its control")
            assertTrue(rail != ArmRails.APPLE_DEFAULT.openerRail, "$name is built OFF")
        }
        assertEquals(ArmRails.DEFAULT, armRailsFor(ModelRoute.BONSAI, null))
    }
}
