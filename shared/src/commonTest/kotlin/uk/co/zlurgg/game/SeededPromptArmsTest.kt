package uk.co.zlurgg.game

import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.narrator.BonsaiPrompts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * S119 — **the seeded prompt tier.** The five prompt arms existed only as `sampled-*` (S113), which
 * are NOT seed-matched, so running them would have measured sampling variance alongside the prompt
 * and nobody could have separated the two. That is why the arc's verdict records the whole tier as
 * UNKNOWN. These lock the property that makes them readable: seeded, and differing by ONE rail.
 */
class SeededPromptArmsTest {

    private val control = armRailsNamed("seeded")!!

    // S125 — the four prompt arms of this tier were registered at S119 and never run, and went to
    // `docs/notes/arm-archive.md`. `seeded-rotate` is the one S120 reported, so it is what is left to
    // hold the property: the property was never about how MANY arms there were.
    private val armsAndRails = listOf(
        "seeded-rotate" to { r: ArmRails -> r.copy(anglePolicy = AnglePolicy.CALLER) },
    )

    @Test
    fun `every seeded prompt arm is seeded - and differs from the control by one rail`() {
        for ((name, undo) in armsAndRails) {
            val arm = armRailsNamed(name)
            assertNotNull(arm, "$name must resolve — an unknown name is fatal, never a silent baseline")
            assertTrue(arm.sampled, "$name must sample")
            assertTrue(
                arm.deterministicSeed,
                "$name must be SEED-MATCHED — an unseeded prompt arm measures sampling variance too " +
                    "(S113 run 5), which is exactly why the sampled-* variants were never run",
            )
            assertEquals(control, undo(arm), "$name must differ from `seeded` by its one rail alone (S112)")
        }
    }

    @Test
    fun `the seeded arms differ from their sampled twins only in the seed`() {
        // The pairs exist so a record's arm is unambiguous about BOTH axes (S113's own reason for
        // registering the sampled-* set separately).
        for ((seededName, sampledName) in listOf(
            // The only surviving pair: S125 removed the `sampled-*` prompt twins, because an unseeded
            // arm cannot answer a prompt question and none of them was ever named in a result.
            "seeded-rotate" to "sampled-rotate",
        )) {
            val a = armRailsNamed(seededName)!!
            val b = armRailsNamed(sampledName)!!
            assertEquals(b, a.copy(deterministicSeed = false), "$seededName vs $sampledName")
        }
    }

    @Test
    fun `the rotation cycles cells rather than returning one`() {
        // **The check that would have caught the defect this session found.** `rotating()` takes an
        // index, and two of the three call sites passed the default 0 — so ROTATE resolved to
        // `viable[0]` every game and the arm was inert everywhere except the opener batch. An arm
        // that cannot move is worse than no arm, because a null result reads as "it does not work"
        // (S106).
        val menu = listOf(
            Listing("A Cafe", WikiSection.EAT, ""),
            Listing("A Walk", WikiSection.DO, ""),
            Listing("A Shop", WikiSection.BUY, ""),
        )
        val seen = (0 until 6).map { BonsaiPrompts.OpenerAngle.rotating(it, menu, emptyList()) }
        assertTrue(
            seen.toSet().size > 1,
            "a rotation that returns one cell for six consecutive indices is not a rotation: $seen",
        )
        assertEquals(seen[0], seen[3], "round-robin over three viable cells must wrap")
    }

    @Test
    fun `index zero is what a non-advancing call site would have fed forever`() {
        // Named so the failure mode stays legible: this is the value both `startNewGame` and
        // `runLadderBatch` passed before S119, and it is the FIRST viable cell every time.
        val menu = listOf(Listing("A Cafe", WikiSection.EAT, ""), Listing("A Walk", WikiSection.DO, ""))
        assertEquals(
            BonsaiPrompts.OpenerAngle.rotating(0, menu, emptyList()),
            BonsaiPrompts.OpenerAngle.rotating(0, menu, emptyList()),
        )
        assertEquals(BonsaiPrompts.OpenerAngle.EATEN, BonsaiPrompts.OpenerAngle.rotating(0, menu, emptyList()))
    }
}

/**
 * S120 — **the PROSE arms, composed on the rotation.** S119 found the rotation fixes the place and not
 * the prose, so the base for a prose comparison is `seeded-rotate`. These lock the pairing: each arm
 * differs from that base by its ONE opener rail, and every one is a SUBTRACTION, which is the only
 * design that establishes cause ([[feedback-removal-establishes-cause]]).
 */
class ProseArmsTest {

    private val base = armRailsNamed("seeded-rotate")!!

    // S125 — S120 reported two of the four: `seeded-rotate` (the base) and the arm below. The other
    // three were never run and went to `docs/notes/arm-archive.md`.
    private val arms = listOf(
        "seeded-rotate-no-short-note" to OpenerRail.V11_NO_SHORT_NOTE,
    )

    @Test
    fun `each prose arm is the rotation base plus one subtracted rail`() {
        for ((name, rail) in arms) {
            val arm = armRailsNamed(name)
            assertNotNull(arm, "$name must resolve")
            assertEquals(rail, arm.openerRail, "$name must carry its own rail")
            assertEquals(AnglePolicy.ROTATE, arm.anglePolicy, "$name must keep the rotation — it is the BASE")
            assertTrue(arm.sampled && arm.deterministicSeed, "$name must be seed-matched")
            assertEquals(
                base, arm.copy(openerRail = base.openerRail),
                "$name must differ from `seeded-rotate` by the opener rail alone (S112)",
            )
        }
    }

    @Test
    fun `the prose pass is distinct arms with distinct labels`() {
        val names = listOf("seeded-rotate") + arms.map { it.first }
        val rails = names.map { armRailsNamed(it)!! }
        assertEquals(names.size, rails.map { it.openerRail }.toSet().size, "each must feed a distinct prompt")
        assertEquals(names.size, rails.map { it.label }.toSet().size, "and stamp a distinct label")
        assertEquals(
            1, rails.map { it.copy(openerRail = base.openerRail) }.toSet().size,
            "with the rail removed the five arms must be one arm",
        )
    }
}

/**
 * S121 — **the shipping candidate.** The first arm built for the PRODUCT rather than the bench, and
 * the property that makes it a product arm is the one it does NOT have: a deterministic seed.
 */
class ShippingCandidateTest {

    private val arm = armRailsNamed("sampled-rotate-no-short-note")!!

    @Test
    fun `it samples and its seed VARIES - which is what makes it a product arm`() {
        assertTrue(arm.sampled, "sampling is what escapes the greedy loop and makes the retry rails live")
        assertFalse(
            arm.deterministicSeed,
            "`stableSeedFor` hashes the anchor NAME, so a deterministic seed means a player who draws " +
                "the same place twice gets the same day. That is a bench setting, not a product one.",
        )
    }

    @Test
    fun `it composes the three things the arc actually measured`() {
        assertEquals(AnglePolicy.ROTATE, arm.anglePolicy, "S119's grounding win, p = 0.0156")
        assertEquals(OpenerRail.V11_NO_SHORT_NOTE, arm.openerRail, "S120's only prose win of four")
        assertTrue(arm.retries, "retries are only meaningful once the seed varies (S111)")
    }

    @Test
    fun `it differs from the greedy baseline by exactly its named rails and nothing else`() {
        // Stripping the named rails must land back on `baseline`, or the comparison is measuring
        // something unnamed as well (S112).
        //
        // **Three at S121, six since S125.** The additions are the player surfaces `path` and
        // `askpip`, merged after their playtest, and `mask` — cover the answer rather than delete it. They are listed here rather than excused because
        // this assertion is the only thing standing between "the default is a composite of things we
        // measured" and "the default is whatever accumulated" — and the second is how an arm table
        // reaches 46 names. Neither of the two can move a generation, which is why the GENERATION
        // arms above are still the three S121 named.
        assertEquals(
            armRailsNamed("baseline"),
            arm.copy(
                sampled = false,
                anglePolicy = AnglePolicy.CALLER,
                openerRail = armRailsNamed("baseline")!!.openerRail,
                guessPathLine = false,
                clueOnDemand = false,
                maskAnswerTerms = false,
            ),
        )
    }

    @Test
    fun `the bench arm and the product arm differ ONLY in the seed`() {
        // `seeded-default` is the same composite with the measurement setting on, and it is DERIVED
        // from the default rather than rebuilt beside it — so this holds by construction and cannot
        // be broken by a future merge the way S125's broke the hand-built one (S111).
        assertEquals(armRailsNamed("seeded-default"), arm.copy(deterministicSeed = true))
    }
}


/**
 * S121 — **the DEFAULT moved off greedy, and the thin-cell fix that rides on it.**
 *
 * Two things are asserted here and they fail independently: that an unnamed launch now plays the
 * composite, and that `baseline` is still reachable by name. The second is what keeps every pre-S121
 * number reproducible — *the arm you measure may not be the arm the app plays* (S119).
 */
class DefaultArmTest {

    @Test
    fun `an unnamed launch plays the composite - NOT the greedy baseline`() {
        val d = armRailsFor(ModelRoute.BONSAI, null)!!
        assertEquals(ArmRails.DEFAULT, d)
        assertTrue(d.sampled, "greedy is what made every retry rail inert (S121: 16 of 16 identical)")
        assertEquals(AnglePolicy.ROTATE, d.anglePolicy)
        assertEquals(OpenerRail.V11_NO_SHORT_NOTE, d.openerRail)
    }

    @Test
    fun `baseline is still reachable BY NAME and is still greedy`() {
        val b = armRailsNamed("baseline")!!
        assertEquals(ArmRails.BASELINE, b)
        assertFalse(b.sampled, "every Apple number before S121 was measured here")
        assertEquals(armRailsNamed("v11"), b)
    }

    @Test
    fun `the default is NOT seed-stable - a player must not replay the same day`() {
        assertFalse(
            armRailsFor(ModelRoute.BONSAI, null)!!.deterministicSeed,
            "`stableSeedFor` hashes the anchor NAME. The bench keeps it; the product must not.",
        )
    }

    @Test
    fun `the two names for the default resolve to the same rails`() {
        assertEquals(armRailsFor(ModelRoute.BONSAI, null), armRailsNamed("sampled-rotate-no-short-note"))
        assertEquals(armRailsFor(ModelRoute.BONSAI, null), armRailsNamed("default"))
    }

    @Test
    fun `the floor arm is the default with ONE rail swapped`() {
        val floor = armRailsNamed("sampled-rotate-floor")!!
        assertEquals(OpenerRail.V11_PICTURE_FLOOR, floor.openerRail)
        // Match on generation policy, subtract only the rail (S112) — or the pass measures the harness.
        assertEquals(
            armRailsFor(ModelRoute.BONSAI, null),
            floor.copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE),
        )
    }

    @Test
    fun `the default-v11 arm is the default with ONE rail swapped`() {
        val v11 = armRailsNamed("default-v11")!!
        assertEquals(OpenerRail.V11, v11.openerRail)
        assertEquals(armRailsFor(ModelRoute.BONSAI, null), v11.copy(openerRail = OpenerRail.V11_NO_SHORT_NOTE))
    }

    @Test
    fun `an unknown arm name is still fatal rather than a silent baseline`() {
        assertNull(armRailsNamed("no-such-arm"))
    }
}
