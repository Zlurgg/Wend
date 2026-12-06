package uk.co.zlurgg.harness

import uk.co.zlurgg.narrator.BonsaiPrompts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S118 — [PinFraming], the arm that changes what the near-pin lines are CALLED.
 *
 * The defect it is aimed at is in `docs/plans/session-118-*`: of the twelve `arm-seeded` openers,
 * every stop that put Pip in the wrong town — Southampton on an Eastleigh anchor, Vác Cathedral on
 * Visegrád, Lake Merritt on Union Square — had been fed verbatim, at primacy, under a heading that
 * says *"Things you saw and did today"*. None was recalled.
 *
 * These tests lock the two halves that make the arm readable: the default must be a byte-exact no-op
 * (or every prior number is re-attributed), and `PASSED` must move **only the heading**.
 */
class PinFramingTest {

    private fun see(name: String, desc: String = "") = Listing(name, WikiSection.SEE, desc)

    private fun pin(label: String, km: Double) = NearPin(
        qid = "Q$label", category = "museum", label = label, title = label,
        sitelinks = 5, km = km, description = "An article intro about $label.",
    )

    private val pins = listOf(pin("SeaCity Museum", 7.1), pin("Cheesefoot Head", 12.3))
    private val stops = listOf(see("The Swan Centre", "most of the shops"), see("Eastleigh Museum"))

    private fun build(
        framing: PinFraming = PinFraming.STOPS,
        placement: PinPlacement = PinPlacement.FIRST,
        near: List<NearPin> = pins,
    ) = buildItineraryUserMessage(
        menu = stops,
        placeContext = PlaceContext(country = "United Kingdom", language = null),
        live = null,
        task = BonsaiPrompts.OPENER_TASK_V11,
        nearPins = near,
        pinPlacement = placement,
        pinFraming = framing,
    )

    /** S152: dropping the lean keeps the country and changes nothing else in the message. */
    @Test
    fun `the no-lean country line differs only by the lean sentence`() {
        val withLean = build()
        val noLean = buildItineraryUserMessage(
            menu = stops,
            placeContext = PlaceContext(country = "United Kingdom", language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V11,
            nearPins = pins,
            countryLean = false,
        )
        assertTrue(withLean.startsWith("You are in United Kingdom. Lean into what is particular to here.\n"))
        assertTrue(noLean.startsWith("You are in United Kingdom.\n"))
        assertEquals(withLean.replace(" Lean into what is particular to here.", ""), noLean)
    }

    /** S153: dropping the country name keeps the lean sentence and changes nothing else in the message. */
    @Test
    fun `the no-country line differs only by the country sentence`() {
        val noCountry = buildItineraryUserMessage(
            menu = stops,
            placeContext = PlaceContext(country = "United Kingdom", language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V11,
            nearPins = pins,
            countryName = false,
        )
        assertTrue(noCountry.startsWith("Lean into what is particular to here.\n\n"))
        assertFalse(noCountry.contains("United Kingdom"))
        assertEquals(build().replace("You are in United Kingdom. ", ""), noCountry)
    }

    /** S153: dropping the weather instruction keeps the weather block and changes nothing else. */
    @Test
    fun `the no-felt message differs only by the weather instruction`() {
        val live = LiveFacts("2026-08-09", "overcast", "light rain", 11.0, 9.0, 14.0, 6.0, null)
        fun msg(felt: Boolean) = buildItineraryUserMessage(
            menu = stops,
            placeContext = PlaceContext(country = "United Kingdom", language = null),
            live = live,
            task = BonsaiPrompts.OPENER_TASK_V11,
            nearPins = pins,
            weatherFelt = felt,
        )
        val line = "Let the weather be something you felt at one stop, not recited."
        assertTrue(msg(true).contains("- overcast\n"))
        assertTrue(msg(true).contains("$line\n"))
        assertFalse(msg(false).contains(line))
        assertTrue(msg(false).contains("- overcast\n"))
        assertEquals(msg(true).replace("\n$line", ""), msg(false))
    }

    @Test
    fun `the default is a byte-exact no-op`() {
        // The control that makes every S88–S117 number still attributable. A new parameter whose
        // default quietly moves the baseline would re-label thirty sessions of records
        // ([[feedback-verify-the-control-is-held]]).
        val untouched = buildItineraryUserMessage(
            menu = stops,
            placeContext = PlaceContext(country = "United Kingdom", language = null),
            live = null,
            task = BonsaiPrompts.OPENER_TASK_V11,
            nearPins = pins,
            pinPlacement = PinPlacement.FIRST,
        )
        assertEquals(untouched, build(PinFraming.STOPS), "STOPS must equal omitting the parameter")
        assertFalse(untouched.contains(LANDMARKS_PASSED), "the default arm must not emit the new heading")
    }

    @Test
    fun `STOPS leaves the pins inside the stops list unmarked`() {
        val sights = build(PinFraming.STOPS).substringAfter(SAW_AND_DID)
        assertTrue(sights.contains("SeaCity Museum"), "a pin is a stop under STOPS — that IS the defect")
        assertTrue(sights.contains("Cheesefoot Head"))
    }

    @Test
    fun `PASSED lifts the pins into their own heading ABOVE the stops`() {
        val msg = build(PinFraming.PASSED)
        assertTrue(msg.contains(LANDMARKS_PASSED), "the arm's whole variable is this heading")
        assertTrue(
            msg.indexOf(LANDMARKS_PASSED) < msg.indexOf(SAW_AND_DID),
            "the pins keep the primacy slot — position must not be the thing that moved (S88/S90)",
        )
        val sights = msg.substringAfter(SAW_AND_DID)
        assertFalse(sights.contains("SeaCity Museum"), "a pin is no longer listed among the day's stops")
        assertFalse(sights.contains("Cheesefoot Head"))
        val passed = msg.substringAfter(LANDMARKS_PASSED).substringBefore(SAW_AND_DID)
        assertTrue(passed.contains("SeaCity Museum") && passed.contains("Cheesefoot Head"))
        assertTrue(sights.contains("The Swan Centre"), "the menu listings stay exactly where they were")
    }

    @Test
    fun `PASSED changes the heading and nothing about the pin lines themselves`() {
        // Supply is untouched: the same pins, the same order, the same rendered text. "Do not shrink
        // the radius" is the standing rule (S117 §2) and this is the test that says the arm obeys it.
        fun pinLines(msg: String) = msg.lines().filter { it.startsWith("- ") && "article intro" in it }
        assertEquals(pinLines(build(PinFraming.STOPS)), pinLines(build(PinFraming.PASSED)))
    }

    @Test
    fun `PASSED owns the position so PinPlacement cannot disagree with it`() {
        // A rail with two matching rules has two answers to one policy question (S81/S101/S102).
        assertEquals(
            build(PinFraming.PASSED, PinPlacement.FIRST),
            build(PinFraming.PASSED, PinPlacement.MIDDLE),
        )
    }

    @Test
    fun `PASSED emits no heading when there are no pins`() {
        // One in eight anchors has no pin at all (S89). An empty block would feed a heading with
        // nothing under it, which is a gap the model fills rather than reads as absence (S106).
        val msg = build(PinFraming.PASSED, near = emptyList())
        assertFalse(msg.contains(LANDMARKS_PASSED))
        assertEquals(build(PinFraming.STOPS, near = emptyList()), msg, "no pins ⇒ the arms are identical")
    }

    @Test
    fun `the heading states what the lines are without negating or explaining`() {
        // [[feedback-prompts-instruct-not-explain]], and the sharper reason: a small model handed
        // "you did not go to these" has been handed the sentence it will write.
        assertFalse(LANDMARKS_PASSED.contains("not"), "no negation")
        assertFalse(LANDMARKS_PASSED.contains("km"), "no distance — a number gets recited, not narrated")
    }

    @Test
    fun `the Eastleigh case - a day spent in the next city over`() {
        // The motivating record, with the pins and descriptions it was actually fed
        // (`session-117/decoder/arm-seeded/game-20260905-143635-eastleigh.json`). The opener it
        // produced opens *"I spent the day in Southampton"* and never leaves — three Southampton
        // stops, none of them from the Eastleigh menu, and it scores `leaked: []`, `ends_clean`,
        // `named 0` on every counter the harness owned before S118.
        val eastleigh = listOf(
            NearPin(
                qid = "Q1023973", category = "landform", label = "Port of Southampton",
                title = "Port of Southampton", sitelinks = 7, km = 7.8,
                description = "The Port of Southampton is a passenger and cargo port in the central " +
                    "part of the south coast of England.",
            ),
            NearPin(
                qid = "Q7809616", category = "monument", label = "Titanic Engineers' Memorial",
                title = "Titanic Engineers' Memorial", sitelinks = 6, km = 6.7,
                description = "The Titanic Engineers' Memorial is a memorial in East (Andrews) Park, " +
                    "Southampton, United Kingdom, to the engineers who died in the Titanic disaster.",
            ),
        )
        val stopsArm = buildItineraryUserMessage(
            menu = stops, placeContext = PlaceContext(country = "United Kingdom", language = null),
            live = null, task = BonsaiPrompts.OPENER_TASK_V11,
            nearPins = eastleigh, pinFraming = PinFraming.STOPS,
        )
        val passedArm = buildItineraryUserMessage(
            menu = stops, placeContext = PlaceContext(country = "United Kingdom", language = null),
            live = null, task = BonsaiPrompts.OPENER_TASK_V11,
            nearPins = eastleigh, pinFraming = PinFraming.PASSED,
        )
        assertTrue(
            stopsArm.substringAfter(SAW_AND_DID).contains("Port of Southampton"),
            "STOPS calls the next city over a thing Pip did today — this is the defect, asserted so " +
                "the arm has something to be different FROM",
        )
        assertFalse(
            passedArm.substringAfter(SAW_AND_DID).contains("Port of Southampton"),
            "PASSED must not present it as one of the day's stops",
        )
        // The supply is untouched. Both the pin and the word Southampton are still fed, because the
        // fix is the framing and never the radius (S117 §2) — a landmark 7.8 km away is exactly what
        // the clue ladder is built on.
        assertTrue(passedArm.contains("Port of Southampton"), "the pin is still FED — do not shrink the radius")
        assertTrue(passedArm.contains("Southampton, United Kingdom"), "its description is unchanged too")
    }

    @Test
    fun `the arm is stamped in the label only when it is on`() {
        assertFalse(uk.co.zlurgg.game.ArmRails.BASELINE.label.contains("pins"))
        assertTrue(
            uk.co.zlurgg.game.ArmRails.BASELINE.copy(pinFraming = PinFraming.PASSED).label.contains("passedpins"),
        )
    }

    // ─── S119, the placebos ───────────────────────────────────────────────────────────────────
    //
    // These lock the properties that make the three-way read legible. The arm's EFFECT is measured
    // on device and graded by eye ([[feedback-dont-unit-test-prompt-prose]]); what a test can hold is
    // the structure and the negative invariants, which is exactly what a placebo's validity rests on.

    private val placebos = listOf(PinFraming.PLACEBO_TIGHT, PinFraming.PLACEBO_WIDE)

    @Test
    fun `the tight placebo is a byte-exact length match with PASSED`() {
        // The point of the tight arm: the two prompts differ by ten characters in ONE span, so the
        // total length is not a variable at all. "Comparable length" was the requirement; this is
        // stronger and costs nothing.
        assertEquals(
            LANDMARKS_PASSED.length, LANDMARKS_AND_SIGHTS.length,
            "27 characters each — the varied span is `you passed` → `and sights`",
        )
        assertEquals(build(PinFraming.PASSED).length, build(PinFraming.PLACEBO_TIGHT).length)
    }

    @Test
    fun `every framing costs exactly its heading plus a blank line`() {
        // S118's "the two prompts differ by 29 characters" as a structural fact rather than a
        // sentence in a record: 27 for the heading, one newline, one blank line. The pins RELOCATE;
        // nothing is added to or taken from the supply.
        val stopsLen = build(PinFraming.STOPS).length
        for (f in listOf(PinFraming.PASSED) + placebos) {
            assertEquals(
                stopsLen + f.heading!!.length + 2, build(f).length,
                "$f must add its heading and a blank line, and nothing else",
            )
        }
    }

    @Test
    fun `every placebo lifts the pins into its own heading above the stops`() {
        for (f in placebos) {
            val msg = build(f)
            val heading = f.heading!!
            assertTrue(msg.contains(heading), "$f must emit its heading")
            assertTrue(
                msg.indexOf(heading) < msg.indexOf(SAW_AND_DID),
                "$f must keep the primacy slot — position is held constant across every arm (S88/S90)",
            )
            val sights = msg.substringAfter(SAW_AND_DID)
            assertFalse(sights.contains("SeaCity Museum"), "$f must not leave a pin among the stops")
            assertTrue(sights.contains("The Swan Centre"), "$f leaves the menu listings alone")
        }
    }

    @Test
    fun `every framing renders the identical pin lines in the identical order`() {
        // Supply is NEVER the variable — "do not shrink the radius" (S117 §2) applies to the placebos
        // exactly as it applies to the arm they control for.
        fun pinLines(msg: String) = msg.lines().filter { it.startsWith("- ") && "article intro" in it }
        val expected = pinLines(build(PinFraming.STOPS))
        for (f in listOf(PinFraming.PASSED) + placebos) assertEquals(expected, pinLines(build(f)), "$f")
    }

    @Test
    fun `no placebo names the failure mode`() {
        // S113: a runaway IS list mode. A placebo containing "list" could re-arm the behaviour under
        // test, and an underperforming arm could not be told apart from a re-triggered one — which is
        // what ruled out "Also on the list today:".
        for (f in placebos) {
            assertFalse(f.heading!!.lowercase().contains("list"), "$f must not name the failure mode")
        }
    }

    @Test
    fun `no placebo asserts a relation to Pip's day`() {
        // The whole definition of the control: it may say WHAT the lines are, never how they stand to
        // the day. Any of these words would make it a second dose of the arm rather than a placebo.
        val relational = listOf("you", "passed", "saw", "seen", "went", "visit", "walk", "near", "around")
        for (f in placebos) {
            val h = f.heading!!.lowercase()
            for (w in relational) assertFalse(h.contains(w), "$f must carry no relational term — found `$w`")
        }
    }

    @Test
    fun `no framing shares a heading with another`() {
        val headings = PinFraming.entries.mapNotNull { it.heading }
        assertEquals(headings.size, headings.toSet().size, "two arms sharing a heading would be one arm")
        assertFalse(headings.any { it == SAW_AND_DID }, "a pin heading must not collide with the stops heading")
    }

    @Test
    fun `no framing emits a heading when there are no pins`() {
        // One in eight anchors has no pin at all (S89), and S118 saw three of thirty come back
        // byte-identical on both arms because of it. That is the observable that proves the pairing.
        for (f in listOf(PinFraming.PASSED) + placebos) {
            assertEquals(
                build(PinFraming.STOPS, near = emptyList()), build(f, near = emptyList()),
                "no pins ⇒ $f is byte-identical to the control",
            )
        }
    }

    @Test
    fun `each placebo is stamped in the label under its own token`() {
        // `PLACEBO_TIGHT.name.lowercase()` would stamp `placebo_tightpins`; the token exists so an
        // arm's label stays readable and `passedpins` stays byte-stable with S118's records.
        for ((f, token) in listOf(
            PinFraming.PASSED to "passedpins",
            PinFraming.PLACEBO_TIGHT to "placebotightpins",
            PinFraming.PLACEBO_WIDE to "placebowidepins",
        )) {
            val label = uk.co.zlurgg.game.ArmRails.BASELINE.copy(pinFraming = f).label
            assertTrue(label.contains(token), "$f must stamp `$token`, got `$label`")
            assertFalse(label.contains("_"), "an underscore in an arm label reaches the batch status line")
        }
    }
}

/**
 * S118 — the arm-name registry entry. An unknown name is fatal by design rather than a silent fall
 * back to the baseline, and a batch mislabelled as the baseline is the one error that would quietly
 * corrupt the comparison ([[feedback-verify-the-control-is-held]]).
 */
class PinFramingArmNameTest {

    @Test
    fun `seeded-passedpins is seeded plus the framing and nothing else`() {
        val control = uk.co.zlurgg.game.armRailsNamed("seeded")
        val arm = uk.co.zlurgg.game.armRailsNamed("seeded-passedpins")
        assertTrue(control != null && arm != null, "both arms must resolve")
        assertEquals(PinFraming.STOPS, control!!.pinFraming, "the control keeps the measured framing")
        assertEquals(PinFraming.PASSED, arm!!.pinFraming)
        assertEquals(
            control, arm.copy(pinFraming = PinFraming.STOPS),
            "the framing must be the ONLY difference — match on generation policy, subtract one rail (S112)",
        )
    }

    @Test
    fun `each placebo arm is seeded plus its framing and nothing else`() {
        val control = uk.co.zlurgg.game.armRailsNamed("seeded")!!
        for ((name, framing) in listOf(
            "seeded-placebo-tight" to PinFraming.PLACEBO_TIGHT,
            "seeded-placebo-wide" to PinFraming.PLACEBO_WIDE,
        )) {
            val arm = uk.co.zlurgg.game.armRailsNamed(name)
            assertTrue(arm != null, "$name must resolve — an unknown name is fatal, not a silent baseline")
            assertEquals(framing, arm!!.pinFraming)
            assertEquals(
                control, arm.copy(pinFraming = PinFraming.STOPS),
                "$name must differ from `seeded` by the framing alone (S112)",
            )
        }
    }

    @Test
    fun `the four arms of the pass differ from each other by the framing alone`() {
        // The pass is only a pass if every pair is matched. Four arms is four rows in
        // `compare_arms.py` and six pairwise comparisons; this is the one that says they are legible.
        val names = listOf("seeded", "seeded-passedpins", "seeded-placebo-tight", "seeded-placebo-wide")
        val rails = names.map { uk.co.zlurgg.game.armRailsNamed(it)!! }
        assertEquals(
            names.size, rails.map { it.pinFraming }.toSet().size,
            "every arm in the pass must carry a distinct framing",
        )
        assertEquals(
            1, rails.map { it.copy(pinFraming = PinFraming.STOPS) }.toSet().size,
            "with the framing removed the four arms must be one arm",
        )
        assertEquals(names.size, rails.map { it.label }.toSet().size, "and four distinct labels")
    }
}
