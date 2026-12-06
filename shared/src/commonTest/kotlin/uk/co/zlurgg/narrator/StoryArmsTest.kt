package uk.co.zlurgg.narrator

import uk.co.zlurgg.game.ArmRails
import uk.co.zlurgg.game.OpenerRail
import uk.co.zlurgg.game.ModelRoute
import uk.co.zlurgg.game.armRailsFor
import uk.co.zlurgg.game.armRailsNamed
import uk.co.zlurgg.narrator.BonsaiPrompts.OpenerAngle
import uk.co.zlurgg.narrator.BonsaiPrompts.TaskStory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * S148 — **the story arms vary exactly what they claim to**, on both halves of the prompt.
 *
 * Structure and negative invariants only ([[feedback-dont-unit-test-prompt-prose]]): each arm is
 * checked by a round trip back to the default's text, so an arm that changed a second thing could
 * not pass. The prose is judged in the blind read (`docs/plans/session-148-story-arms.md` §6).
 */
class StoryArmsTest {

    /** Every cell the default's rotation can feed, [OpenerAngle.PLAIN] fallback included. */
    private val cells = OpenerAngle.ROTATION + OpenerAngle.PLAIN

    /**
     * Pinned to a record measured BEFORE the change (S125: labels read off the code cannot catch the
     * change the code is about to make) — the `user_message` task line of
     * `docs/test-results/session-132/g1/arm-apple-premask/game-20261102-182634-rome-old-rome.json`.
     */
    @Test
    fun `the shipping task matches a pre-change record byte for byte`() {
        assertEquals(
            "Write it now — three stops, two or three sentences each, starting with the stop where you " +
                "ate or drank, as one day going by rather than a list of places. The day is done: write it " +
                "in the past. Real specifics from what you were given, no generic scene-setting. Name the " +
                "real places you went; if you ate, only the places listed to eat. Close on one detail, " +
                "then stop — with your last sentence finished.",
            OpenerAngle.EATEN.task(TaskStory.SLOTS),
        )
    }

    @Test
    fun `arm A's system prompt is the default's with only the close swapped`() {
        val arm = OpenerRail.V11_NO_SHORT_NOTE_NO_SLOTS.system
        assertFalse(arm.contains("Three stops"))
        assertEquals(
            OpenerRail.V11_NO_SHORT_NOTE.system,
            arm.replace(BonsaiPrompts.PART_CLOSE_NO_SLOTS, BonsaiPrompts.PART_CLOSE),
        )
    }

    @Test
    fun `arm A's task is the shipping task with only the slot clause swapped`() {
        for (cell in cells) {
            val arm = cell.task(TaskStory.NO_SLOTS)
            assertFalse(arm.contains("three stops"), cell.name)
            assertFalse(arm.contains("sentences each"), cell.name)
            assertEquals(cell.task, arm.replace(TaskStory.NO_SLOTS.head, TaskStory.SLOTS.head), cell.name)
        }
    }

    @Test
    fun `arm B's system prompt is the default's byte for byte`() {
        assertEquals(OpenerRail.V11_NO_SHORT_NOTE.system, OpenerRail.V11_NO_SHORT_NOTE_CARRIED.system)
    }

    @Test
    fun `arm B's task is the shipping task plus one sentence`() {
        for (cell in cells) {
            val arm = cell.task(TaskStory.CARRIED)
            assertTrue(arm.contains(TaskStory.CARRIED.carry), cell.name)
            assertEquals(cell.task, arm.replace(TaskStory.CARRIED.carry, ""), cell.name)
        }
    }

    private val storyRails = mapOf(
        OpenerRail.V11_NO_SHORT_NOTE_NO_SLOTS to TaskStory.NO_SLOTS,
        OpenerRail.V11_NO_SHORT_NOTE_CARRIED to TaskStory.CARRIED,
        OpenerRail.V11_NO_SHORT_NOTE_ARC_THREE to TaskStory.ARC_THREE,
        OpenerRail.V11_NO_SHORT_NOTE_ARC_FEW to TaskStory.ARC_FEW,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED to TaskStory.JOINED,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST to TaskStory.JOINED_PAST,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_LOOSE to TaskStory.JOINED_PAST,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_ROUTE to TaskStory.JOINED_PAST_NO_ROUTE,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_LIST to TaskStory.JOINED_PAST_NO_LIST,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_EAT to TaskStory.JOINED_PAST_NO_EAT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_SHORT_TRUE to TaskStory.JOINED_PAST,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_ENOUGH to TaskStory.JOINED_PAST,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_LEAN to TaskStory.JOINED_PAST,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM to TaskStory.JOINED_PAST_NO_EAT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_DAY to TaskStory.JOINED_PAST_NO_EAT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_FINISH to TaskStory.JOINED_PAST_NO_EAT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_RULES_HEAD to TaskStory.JOINED_PAST_NO_EAT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_GROUND to TaskStory.JOINED_PAST_NO_EAT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_BAN_PLAIN to TaskStory.JOINED_PAST_NO_EAT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SCOPING to TaskStory.JOINED_PAST_NO_EAT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_COUNTRY to TaskStory.JOINED_PAST_NO_EAT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_WEATHER_FELT to TaskStory.JOINED_PAST_NO_EAT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_PAST to TaskStory.TRIM_NO_PAST,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SPECIFICS to TaskStory.TRIM_NO_SPECIFICS,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_NAME to TaskStory.TRIM_NO_NAME,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_CLOSE_TARGET to TaskStory.TRIM_NO_CLOSE_TARGET,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY to TaskStory.TRIM_ON_WAY,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_NO_COUNT to TaskStory.TRIM_ON_WAY_NO_COUNT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE to TaskStory.TRIM_ON_WAY,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_NO_THEN_STOP to TaskStory.TRIM_ON_WAY_NO_THEN_STOP,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_ROUTE to TaskStory.TRIM_NO_ROUTE,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE to TaskStory.TRIM_ON_WAY,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_PLAN to TaskStory.TRIM_ON_WAY_PLAN,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN to TaskStory.TRIM_ON_WAY_PLAN,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT to TaskStory.TRIM_ON_WAY_PLAN_WENT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT_NO_GROUND to TaskStory.TRIM_ON_WAY_PLAN_WENT,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_HOOK to TaskStory.TRIM_ON_WAY_PLAN_HOOK,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_NO_FIGURE to TaskStory.TRIM_ON_WAY_PLAN,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE to TaskStory.TRIM_ON_WAY,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_NO_LAST to TaskStory.TRIM_ON_WAY_NO_LAST,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_PLACE_DETAIL to TaskStory.TRIM_ON_WAY_PLACE_DETAIL,
        OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM2 to TaskStory.TRIM2,
    )

    @Test
    fun `only the story rails carry a story`() {
        for ((rail, story) in storyRails) assertEquals(story, rail.story, rail.name)
        for (rail in OpenerRail.entries - storyRails.keys) assertEquals(TaskStory.SLOTS, rail.story, rail.name)
    }

    /** Cycle 2: each composite is the default with only the close swapped, on the system side. */
    @Test
    fun `each composite's system prompt differs from the default only in the close`() {
        val cases = mapOf(
            OpenerRail.V11_NO_SHORT_NOTE_ARC_THREE to BonsaiPrompts.PART_CLOSE_ARC_THREE,
            OpenerRail.V11_NO_SHORT_NOTE_ARC_FEW to BonsaiPrompts.PART_CLOSE_ARC_FEW,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED to BonsaiPrompts.PART_CLOSE_JOINED,
        )
        for ((rail, close) in cases) {
            assertFalse(rail.system.contains("sentences each"), rail.name)
            assertEquals(OpenerRail.V11_NO_SHORT_NOTE.system, rail.system.replace(close, BonsaiPrompts.PART_CLOSE), rail.name)
        }
    }

    /** Cycle 2: the composite task is the shipping task with the head swapped and B's sentence added. */
    @Test
    fun `each composite's task is the head swap plus the carry sentence and nothing else`() {
        for (story in listOf(TaskStory.ARC_THREE, TaskStory.ARC_FEW, TaskStory.JOINED)) {
            assertEquals(TaskStory.CARRIED.carry, story.carry, story.name)
            for (cell in cells) {
                val arm = cell.task(story)
                assertFalse(arm.contains("sentences each"), "${story.name} ${cell.name}")
                assertEquals(
                    cell.task,
                    arm.replace(story.carry, "").replace(story.head, TaskStory.SLOTS.head),
                    "${story.name} ${cell.name}",
                )
            }
        }
        assertEquals(
            TaskStory.ARC_THREE.head.removePrefix("three"),
            TaskStory.ARC_FEW.head.removePrefix("a few"),
            "the pair must differ only in the bound",
        )
    }

    /** A story asked of a base with no slot must fail, not feed the slots silently (S106 → S119). */
    @Test
    fun `a story on a base with no slot is refused`() {
        for (base in listOf(OpenerAngle.WEATHER_V11, OpenerAngle.WEATHER_V11_HOME)) {
            assertEquals(base.task, base.task(TaskStory.SLOTS))
            assertFailsWith<IllegalArgumentException> { base.task(TaskStory.NO_SLOTS) }
            assertFailsWith<IllegalArgumentException> { base.task(TaskStory.CARRIED) }
        }
    }

    /** Cycle 3 is a pure subtraction from arc-three: put the endpoint back and arc-three returns. */
    @Test
    fun `joined is arc-three minus the endpoint on both halves`() {
        assertFalse(OpenerRail.V11_NO_SHORT_NOTE_JOINED.system.contains("coming home"))
        assertEquals(
            OpenerRail.V11_NO_SHORT_NOTE_ARC_THREE.system,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED.system.replace(
                "one day going by.", "one day going by, from setting out to coming home.",
            ),
        )
        for (cell in cells) {
            assertEquals(
                cell.task(TaskStory.ARC_THREE),
                cell.task(TaskStory.JOINED).replace(TaskStory.JOINED.head + ",", TaskStory.ARC_THREE.head + ","),
                cell.name,
            )
        }
    }

    /** Each arm is the control with ONE field moved — derived, so the control cannot drift (S125). */
    @Test
    fun `each story arm is seeded-default with only the rail moved`() {
        val control = armRailsNamed("seeded-default")!!
        val cases = mapOf(
            "seeded-default-noslots" to OpenerRail.V11_NO_SHORT_NOTE_NO_SLOTS,
            "seeded-default-carried" to OpenerRail.V11_NO_SHORT_NOTE_CARRIED,
            "seeded-default-arc-three" to OpenerRail.V11_NO_SHORT_NOTE_ARC_THREE,
            "seeded-default-arc-few" to OpenerRail.V11_NO_SHORT_NOTE_ARC_FEW,
            "seeded-default-joined" to OpenerRail.V11_NO_SHORT_NOTE_JOINED,
            "seeded-default-joined-past" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST,
            "seeded-default-joined-past-loose" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_LOOSE,
            "seeded-default-joined-past-noroute" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_ROUTE,
            "seeded-default-joined-past-nolist" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_LIST,
            "seeded-default-joined-past-noeat" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_EAT,
            "seeded-default-joined-past-noshorttrue" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_SHORT_TRUE,
            "seeded-default-joined-past-noenough" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_ENOUGH,
            "seeded-default-joined-past-nolean" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_LEAN,
            "seeded-default-joined-past-trim" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM,
            "seeded-default-joined-past-trim-noday" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_DAY,
            "seeded-default-joined-past-trim-nofinish" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_FINISH,
            "seeded-default-joined-past-trim-norules" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_RULES_HEAD,
            "seeded-default-joined-past-trim-noground" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_GROUND,
            "seeded-default-joined-past-trim-banplain" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_BAN_PLAIN,
            "seeded-default-joined-past-trim-noscoping" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SCOPING,
            "seeded-default-joined-past-trim-nocountry" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_COUNTRY,
            "seeded-default-joined-past-trim-nofelt" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_WEATHER_FELT,
            "seeded-default-joined-past-trim-nopast" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_PAST,
            "seeded-default-joined-past-trim-nospecifics" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SPECIFICS,
            "seeded-default-joined-past-trim-noname" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_NAME,
            "seeded-default-joined-past-trim-notarget" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_CLOSE_TARGET,
            "seeded-default-joined-past-trim-onway" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY,
            "seeded-default-joined-past-trim-onway-nocount" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_NO_COUNT,
            "seeded-default-joined-past-trim-onway-onefigure" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE,
            "seeded-default-joined-past-trim-onway-nothenstop" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_NO_THEN_STOP,
            "seeded-default-joined-past-trim-onway-noroute" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_ROUTE,
            "seeded-default-joined-past-trim-onway-onefigure-distance" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE,
            "seeded-default-joined-past-trim-onway-onefigure-plan" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_PLAN,
            "seeded-default-joined-past-trim-onway-onefigure-distanceplan" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN,
            "seeded-default-joined-past-trim-onway-onefigure-nofigure" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE,
            "seeded-default-joined-past-trim-onway-onefigure-nofigure-nolast" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_NO_LAST,
            "seeded-default-joined-past-trim-onway-onefigure-nofigure-placedetail" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_PLACE_DETAIL,
            "seeded-default-joined-past-trim2" to OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM2,
        )
        for ((name, rail) in cases) {
            val arm = armRailsNamed(name)!!
            assertEquals(control.copy(openerRail = rail), arm, name)
            assertNotEquals(control.label, arm.label, "$name must be told apart from the control in a record")
        }
    }

    /** S149: joined-past is joined with only the end state removed — same system prompt, tense kept. */
    @Test
    fun `joined-past is joined minus the day's end state`() {
        assertEquals(OpenerRail.V11_NO_SHORT_NOTE_JOINED.system, OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST.system)
        for (cell in cells) {
            val arm = cell.task(TaskStory.JOINED_PAST)
            assertFalse(arm.contains("The day is done"), cell.name)
            assertTrue(arm.contains("Write it in the past."), cell.name)
            assertEquals(cell.task(TaskStory.JOINED), arm.replace("Write it in the past.", BonsaiPrompts.DAY_DONE), cell.name)
        }
        // S152 — the anatomy arms are joined-past variants and carry its tense sentence; every other story keeps the end state.
        // S153 — so are the trim arms, except the one that removes it.
        val pastFamily = TaskStory.entries.filter { it.name.startsWith("JOINED_PAST") || it.name.startsWith("TRIM_") } -
            TaskStory.TRIM_NO_PAST
        val noTense = setOf(TaskStory.TRIM_NO_PAST, TaskStory.TRIM2)
        for (story in pastFamily) assertEquals(BonsaiPrompts.PAST, story.done, story.name)
        for (story in noTense) assertEquals("", story.done, story.name)
        for (story in TaskStory.entries - pastFamily - noTense) {
            assertEquals(BonsaiPrompts.DAY_DONE, story.done, story.name)
        }
    }

    /** S151: loose is joined-past with only "Keep it tight" removed — the count and termination kept. */
    @Test
    fun `joined-past-loose is joined-past minus keep it tight`() {
        val loose = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_LOOSE
        assertFalse(loose.system.contains("tight"))
        assertTrue(loose.system.contains("Three stops"))
        assertTrue(loose.system.contains("Finish your sentences."))
        assertEquals(
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST.system,
            loose.system.replace("Finish your sentences.", "Keep it tight and finish your sentences."),
        )
        assertEquals(OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST.story, loose.story, "the task must be byte-exact")
    }

    /**
     * S152 — pinned to a record measured BEFORE the anatomy arms changed `plainTask`'s template: the
     * `user_message` task line of `docs/test-results/session-150/batch/game-20261113-180732-bisbee.json`.
     */
    @Test
    fun `the joined-past task matches a pre-change record byte for byte`() {
        assertEquals(
            "Write it now — three stops, starting with the stop where you bought something, as one day going " +
                "by rather than a list of places. Let something carry you from one stop to the next — why you " +
                "went, how you got there, what happened. Write it in the past. Real specifics from what you " +
                "were given, no generic scene-setting. Name the real places you went; if you ate, only the " +
                "places listed to eat. Close on one detail, then stop — with your last sentence finished.",
            OpenerAngle.BOUGHT.task(TaskStory.JOINED_PAST),
        )
    }

    /** S152: each task-side anatomy arm is joined-past with one clause gone, and the system byte-exact. */
    @Test
    fun `each task-side anatomy arm removes exactly one clause`() {
        val removed = mapOf(
            TaskStory.JOINED_PAST_NO_ROUTE to " how you got there,",
            TaskStory.JOINED_PAST_NO_LIST to BonsaiPrompts.ARC_NOT_LIST,
            TaskStory.JOINED_PAST_NO_EAT to BonsaiPrompts.TASK_EAT,
        )
        for ((story, clause) in removed) {
            for (cell in cells) {
                val control = cell.task(TaskStory.JOINED_PAST)
                val arm = cell.task(story)
                assertTrue(control.contains(clause), "${story.name} ${cell.name}")
                assertFalse(arm.contains(clause), "${story.name} ${cell.name}")
                assertEquals(control.replaceFirst(clause, ""), arm, "${story.name} ${cell.name}")
            }
        }
        for (rail in listOf(
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_ROUTE,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_LIST,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_EAT,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_LEAN,
        )) assertEquals(OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST.system, rail.system, rail.name)
    }

    /** S152: each system-side anatomy arm is joined-past's system with one phrase gone. */
    @Test
    fun `each system-side anatomy arm removes exactly one phrase`() {
        val control = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST.system
        val removed = mapOf(
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_SHORT_TRUE to " A short true note beats a rich made-up one.",
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_ENOUGH to " — that is enough",
        )
        for ((rail, phrase) in removed) {
            assertTrue(control.contains(phrase), rail.name)
            assertFalse(rail.system.contains(phrase), rail.name)
            assertEquals(control.replaceFirst(phrase, ""), rail.system, rail.name)
        }
    }

    /** S152: trim is exactly the three inert removals composed — nothing else on either half. */
    @Test
    fun `trim is the three inert removals and nothing else`() {
        val trim = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM
        assertEquals(
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST.system
                .replaceFirst(" A short true note beats a rich made-up one.", "")
                .replaceFirst(" — that is enough", ""),
            trim.system,
        )
        assertEquals(TaskStory.JOINED_PAST_NO_EAT, trim.story)
        assertTrue(trim.countryLean)
    }

    /** S152: only the no-lean arm drops the lean line, and nothing else in the rail moves with it. */
    @Test
    fun `only the no-lean arm drops the country lean`() {
        for (rail in OpenerRail.entries - OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_LEAN) {
            assertTrue(rail.countryLean, rail.name)
        }
        assertFalse(OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_NO_LEAN.countryLean)
    }

    /** S153: only the no-country and no-felt arms drop their user-message line, and nothing else in the rail moves. */
    @Test
    fun `only the user-message arms drop their line`() {
        val noCountry = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_COUNTRY
        val noFelt = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_WEATHER_FELT
        val trim2 = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM2
        for (rail in OpenerRail.entries - noCountry - trim2) assertTrue(rail.countryName, rail.name)
        for (rail in OpenerRail.entries - noFelt - trim2) assertTrue(rail.weatherFelt, rail.name)
        val trim = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM
        for (rail in listOf(noCountry, noFelt)) {
            assertEquals(trim.system, rail.system, rail.name)
            assertEquals(trim.story, rail.story, rail.name)
            assertTrue(rail.countryLean, rail.name)
        }
        assertFalse(noCountry.countryName)
        assertFalse(noFelt.weatherFelt)
    }

    /**
     * S153 — pinned to a record measured BEFORE part 2 changed `plainTask`'s template and `assemble`'s
     * signature: `docs/test-results/session-152/confirm/arm-seeded-default-joined-past-trim/
     * game-20261116-140729-apsley-falls.json` (EATEN cell). Its system prompt and task line, verbatim.
     */
    @Test
    fun `trim matches a pre-change record byte for byte`() {
        val trim = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM
        assertEquals(
            "You are Pip. You really go out into the world, then come home and jot down the day — never " +
                "\"imagined\" or \"dreamed\". You were there.\n\nStay to what you were given. Name the real places " +
                "below, by their names. Do not invent anything else: no made-up dishes, signs, notices, dates, " +
                "addresses, prices, or history. If you ate, eat only at the places listed to eat — don't turn " +
                "another stop into a meal. If you weren't given it, leave it out.\n\nRules, obey exactly:\n- The " +
                "names in the list are yours to write, exactly as given — a place's own name is never off limits. " +
                "If its description names the town, write the place and leave that part out.\n- Never write the " +
                "name of the town, city, country, or language yourself, and never say what language anything is " +
                "written in.\n\nThree stops, one day going by. Keep it tight and finish your sentences.",
            trim.system,
        )
        assertEquals(
            "Write it now — three stops, starting with the stop where you ate or drank, as one day going by " +
                "rather than a list of places. Let something carry you from one stop to the next — why you went, " +
                "how you got there, what happened. Write it in the past. Real specifics from what you were given, " +
                "no generic scene-setting. Name the real places you went. Close on one detail, then stop — with " +
                "your last sentence finished.",
            OpenerAngle.EATEN.task(trim.story),
        )
    }

    /** S153: each system-side part-2 arm is trim's system with one clause gone, and trim's task. */
    @Test
    fun `each system-side part-2 arm removes exactly one clause from trim`() {
        val trim = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM
        val swapped = mapOf(
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_DAY to listOf(", one day going by" to ""),
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_FINISH to listOf(" and finish your sentences" to ""),
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_RULES_HEAD to listOf("Rules, obey exactly:\n" to ""),
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_GROUND to listOf(
                "Stay to what you were given. " to "",
                " If you weren't given it, leave it out." to "",
            ),
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_BAN_PLAIN to listOf(
                ": no made-up dishes, signs, notices, dates, addresses, prices, or history." to ".",
            ),
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SCOPING to listOf(BonsaiPrompts.PART_SCOPING to ""),
        )
        for ((rail, edits) in swapped) {
            var expected = trim.system
            for ((from, to) in edits) {
                assertEquals(1, trim.system.split(from).size - 1, "${rail.name}: '$from' must occur once in trim")
                assertFalse(rail.system.contains(from), rail.name)
                expected = expected.replaceFirst(from, to)
            }
            assertEquals(expected, rail.system, rail.name)
            assertEquals(trim.story, rail.story, rail.name)
        }
        assertTrue(OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_RULES_HEAD.system.contains("leave it out.\n\n- The names"))
    }

    /** S153: each task-side part-2 arm is trim's task with one clause gone (or, for on-way, swapped), and trim's system. */
    @Test
    fun `each task-side part-2 arm changes exactly one clause of trim's task`() {
        val trim = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM
        val swapped = mapOf(
            TaskStory.TRIM_NO_PAST to (" Write it in the past." to ""),
            TaskStory.TRIM_NO_SPECIFICS to (" " + BonsaiPrompts.SPECIFICS to ""),
            TaskStory.TRIM_NO_NAME to (" Name the real places you went." to ""),
            TaskStory.TRIM_NO_CLOSE_TARGET to
                ("Close on one detail, then stop — with your last sentence finished." to BonsaiPrompts.CLOSE_FINISH_ONLY),
            TaskStory.TRIM_ON_WAY to ("how you got there, what happened." to "what happened on the way."),
        )
        for ((story, edit) in swapped) {
            for (cell in cells) {
                val control = cell.task(trim.story)
                val arm = cell.task(story)
                assertTrue(control.contains(edit.first), "${story.name} ${cell.name}")
                assertFalse(arm.contains(edit.first), "${story.name} ${cell.name}")
                assertEquals(control.replaceFirst(edit.first, edit.second), arm, "${story.name} ${cell.name}")
                assertFalse(arm.contains("  "), "${story.name} ${cell.name}: a removed slot left a double space")
            }
        }
        for (rail in listOf(
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_PAST,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SPECIFICS,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_NAME,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_CLOSE_TARGET,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY,
        )) assertEquals(trim.system, rail.system, rail.name)
    }

    /**
     * S153 — **trim2 is the ten n=12 inerts composed, DERIVED from the single arms** (S125: a control rebuilt
     * beside its subject drifts). Each single arm's own diff against trim is applied in turn, so trim2 cannot
     * carry a change the screen did not measure, nor miss one it did.
     */
    @Test
    fun `trim2 is exactly the ten screened removals composed`() {
        val trim = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM
        val trim2 = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM2
        val systemEdits = listOf(
            ", one day going by" to "",
            " and finish your sentences" to "",
            "Rules, obey exactly:\n" to "",
            "Stay to what you were given. " to "",
            " If you weren't given it, leave it out." to "",
            ": no made-up dishes, signs, notices, dates, addresses, prices, or history." to ".",
        )
        assertEquals(systemEdits.fold(trim.system) { acc, (from, to) -> acc.replaceFirst(from, to) }, trim2.system)
        assertTrue(trim2.system.contains(BonsaiPrompts.PART_SCOPING), "scoping is held out of the bracket")
        assertTrue(trim2.system.endsWith("Three stops. Keep it tight."))
        val taskEdits = listOf(
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_PAST,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_SPECIFICS,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_NAME,
        )
        for (cell in cells) {
            // each single arm's task diff is one removed span; remove all three from trim's task
            val removed = taskEdits.map { rail ->
                val c = cell.task(trim.story)
                val a = cell.task(rail.story)
                val i = c.commonPrefixWith(a).length
                c.substring(i, i + (c.length - a.length))
            }
            assertEquals(removed.fold(cell.task(trim.story)) { acc, span -> acc.replaceFirst(span, "") }, cell.task(trim2.story), cell.name)
            // the story machinery stays: arc contrast, carry, close target
            for (kept in listOf(BonsaiPrompts.ARC_NOT_LIST, "how you got there", "Close on one detail")) {
                assertTrue(cell.task(trim2.story).contains(kept), "${cell.name}: $kept")
            }
        }
        assertFalse(trim2.countryName)
        assertFalse(trim2.weatherFelt)
        assertTrue(trim2.countryLean)
    }

    @Test
    fun `the story arms are OFF`() {
        assertEquals(OpenerRail.V11_NO_SHORT_NOTE, ArmRails.DEFAULT.openerRail)
        assertEquals(OpenerRail.V11_NO_SHORT_NOTE, armRailsFor(ModelRoute.BONSAI, null)!!.openerRail)
    }

    /**
     * S162 — pinned to a record measured BEFORE `plainTask` learned to drop an empty head: the process
     * arm's `user_message` task line and system close in
     * `docs/test-results/session-159/confirm/control/game-20261118-135428-edinburgh-old-town.json`.
     */
    @Test
    fun `the process arm's task and close match a pre-change record byte for byte`() {
        val onway = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY
        assertEquals(
            "Write it now — three stops, starting with the stop where you ate or drank, as one day going by " +
                "rather than a list of places. Let something carry you from one stop to the next — why you went, " +
                "what happened on the way. Write it in the past. Real specifics from what you were given, no " +
                "generic scene-setting. Name the real places you went. Close on one detail, then stop — with " +
                "your last sentence finished.",
            OpenerAngle.EATEN.task(onway.story),
        )
        assertTrue(onway.system.endsWith("\n\nThree stops, one day going by. Keep it tight and finish your sentences."))
    }

    /** S162: the no-count arm is the process arm with "three stops" gone from both halves, and nothing else. */
    @Test
    fun `no-count is the process arm minus the count on both halves`() {
        val onway = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY
        val arm = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_NO_COUNT
        assertFalse(arm.system.contains("Three stops", ignoreCase = true))
        assertEquals(onway.system.replaceFirst("Three stops, one day", "One day"), arm.system)
        for (cell in cells) {
            val control = cell.task(onway.story)
            val task = cell.task(arm.story)
            assertFalse(task.contains("three stops", ignoreCase = true), cell.name)
            assertEquals(control.replaceFirst("— three stops, ", "— "), task, cell.name)
            assertFalse(task.contains("  ") || task.contains(", ,") || task.contains("— ,"), cell.name)
        }
        assertEquals(onway.countryLean, arm.countryLean)
        assertEquals(onway.countryName, arm.countryName)
        assertEquals(onway.weatherFelt, arm.weatherFelt)
    }

    /** S162: the play's three fixes are each the process arm with exactly one span changed. */
    @Test
    fun `each play fix is the process arm with one span changed`() {
        val onway = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY
        val oneFigure = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE
        val noThenStop = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_NO_THEN_STOP
        val noRoute = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_NO_ROUTE
        for (arm in listOf(oneFigure, noThenStop, noRoute)) {
            assertEquals(onway.system, arm.system, arm.name)
            assertEquals(onway.countryLean, arm.countryLean, arm.name)
            assertEquals(onway.countryName, arm.countryName, arm.name)
            assertEquals(onway.weatherFelt, arm.weatherFelt, arm.name)
        }
        assertTrue(oneFigure.weatherOneFigure)
        assertFalse(onway.weatherOneFigure || noThenStop.weatherOneFigure || noRoute.weatherOneFigure)
        for (cell in cells) {
            val control = cell.task(onway.story)
            assertEquals(control, cell.task(oneFigure.story), cell.name)
            assertEquals(control.replaceFirst("one detail, then stop —", "one detail —"), cell.task(noThenStop.story), cell.name)
            assertFalse(cell.task(noThenStop.story).contains("then stop"), cell.name)
            assertEquals(control.replaceFirst("what happened on the way.", "what happened."), cell.task(noRoute.story), cell.name)
            assertFalse(cell.task(noRoute.story).contains("on the way"), cell.name)
        }
    }

    /** S176: each stock-close arm is the Apple default's rail with exactly one span of the close changed. */
    @Test
    fun `each stock-close arm is the default rail with one span of the close changed`() {
        val base = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE
        val noLast = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_NO_LAST
        val placeDetail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE_PLACE_DETAIL
        for (arm in listOf(noLast, placeDetail)) {
            assertEquals(base.system, arm.system, arm.name)
            assertEquals(base.countryLean, arm.countryLean, arm.name)
            assertEquals(base.countryName, arm.countryName, arm.name)
            assertEquals(base.weatherFelt, arm.weatherFelt, arm.name)
            assertEquals(base.weatherOneFigure, arm.weatherOneFigure, arm.name)
            assertEquals(base.weatherNoFigure, arm.weatherNoFigure, arm.name)
            assertEquals(base.stopDistance, arm.stopDistance, arm.name)
        }
        for (cell in cells) {
            val control = cell.task(base.story)
            assertTrue(control.endsWith("Close on one detail, then stop — with your last sentence finished."), cell.name)
            assertEquals(control.replaceFirst("with your last sentence", "with every sentence"), cell.task(noLast.story), cell.name)
            assertFalse(Regex("\\blast\\b").containsMatchIn(cell.task(noLast.story)), cell.name)
            assertEquals(
                control.replaceFirst("one detail, then stop", "one detail of a place you went, then stop"),
                cell.task(placeDetail.story),
                cell.name,
            )
            // The arm adds no `saw` (S91: echoed 43/60); OLDEST's own emphasis carries one already.
            val saw = Regex("\\bsaw\\b")
            assertEquals(saw.findAll(control).count(), saw.findAll(cell.task(placeDetail.story)).count(), cell.name)
        }
    }

    /** S163: the planned-day arms are the Apple default's bench twin with the distance feed, the plan sentence, or both. */
    @Test
    fun `each planned-day arm is the one-figure arm with its part added`() {
        val oneFigure = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE
        val distance = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE
        val plan = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_PLAN
        val both = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN
        for (arm in listOf(distance, plan, both)) {
            assertEquals(oneFigure.system, arm.system, arm.name)
            assertEquals(oneFigure.countryLean, arm.countryLean, arm.name)
            assertEquals(oneFigure.countryName, arm.countryName, arm.name)
            assertEquals(oneFigure.weatherFelt, arm.weatherFelt, arm.name)
            assertTrue(arm.weatherOneFigure, arm.name)
        }
        assertTrue(distance.stopDistance && both.stopDistance)
        assertFalse(oneFigure.stopDistance || plan.stopDistance)
        // S165 — the went arms derive from distance + plan, so they feed distances too; nothing else does.
        val went = setOf(
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT_NO_GROUND,
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_HOOK, // S166, also distance + plan
            OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_NO_FIGURE, // S173, also distance + plan
        )
        assertFalse(OpenerRail.entries.any { it.stopDistance && it !in setOf(distance, both) + went }, "no other rail feeds distances")
        for (cell in cells) {
            val control = cell.task(oneFigure.story)
            assertEquals(control, cell.task(distance.story), cell.name)
            val planned = control.replaceFirst(
                "rather than a list of places.",
                "rather than a list of places. Plan a day you could really do: stops close enough to get between.",
            )
            assertEquals(planned, cell.task(plan.story), cell.name)
            assertEquals(planned, cell.task(both.story), cell.name)
            assertTrue(planned != control, "the plan sentence must land: ${cell.name}")
        }
    }

    /**
     * S165: the went arm is distance + plan with one sentence added after the carry, and the speculate arm is the
     * went arm with only the system's two grounding lines gone — so the pass can attribute each part.
     */
    @Test
    fun `the went arms are distance plus plan with the sentence and then the grounding removed`() {
        val both = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN
        val went = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT
        val speculate = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_WENT_NO_GROUND
        for (arm in listOf(went, speculate)) {
            assertEquals(both.countryLean, arm.countryLean, arm.name)
            assertEquals(both.countryName, arm.countryName, arm.name)
            assertEquals(both.weatherFelt, arm.weatherFelt, arm.name)
            assertEquals(both.weatherOneFigure, arm.weatherOneFigure, arm.name)
            assertEquals(both.stopDistance, arm.stopDistance, arm.name)
        }
        assertEquals(both.system, went.system)
        assertEquals(
            both.system.replace("Stay to what you were given. ", "").replace(" If you weren't given it, leave it out.", ""),
            speculate.system,
        )
        assertFalse(speculate.system.contains("leave it out"))
        assertFalse(speculate.system.contains("Stay to what you were given"))
        for (cell in cells) {
            val control = cell.task(both.story)
            val withWent = control.replaceFirst(
                "what happened on the way.",
                "what happened on the way. Say how it went and what you made of it.",
            )
            assertTrue(withWent != control, "the went sentence must land: ${cell.name}")
            assertEquals(withWent, cell.task(went.story), cell.name)
            assertEquals(withWent, cell.task(speculate.story), cell.name)
        }
        assertFalse(OpenerRail.entries.any { it.story.went == BonsaiPrompts.WENT_REACT && it !in setOf(went, speculate) }, "no other rail asks how it went")
    }

    /** S166: the hook arm is distance + plan with one sentence added after the carry and nothing else — no ask for feeling. */
    @Test
    fun `the hook arm is distance plus plan with the hook sentence after the carry`() {
        val both = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN
        val hook = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_DISTANCE_PLAN_HOOK
        assertEquals(both.system, hook.system)
        assertEquals(both.countryLean, hook.countryLean)
        assertEquals(both.countryName, hook.countryName)
        assertEquals(both.weatherFelt, hook.weatherFelt)
        assertEquals(both.weatherOneFigure, hook.weatherOneFigure)
        assertEquals(both.stopDistance, hook.stopDistance)
        assertFalse(BonsaiPrompts.WENT_HOOK.contains("made of"), "the hook sentence asks for no reaction")
        for (cell in cells) {
            val control = cell.task(both.story)
            val withHook = control.replaceFirst(
                "what happened on the way.",
                "what happened on the way. Let something you were given change the plan.",
            )
            assertTrue(withHook != control, "the hook sentence must land: ${cell.name}")
            assertEquals(withHook, cell.task(hook.story), cell.name)
        }
        assertFalse(OpenerRail.entries.any { it.story.went == BonsaiPrompts.WENT_HOOK && it != hook }, "no other rail carries the hook")
    }
}
