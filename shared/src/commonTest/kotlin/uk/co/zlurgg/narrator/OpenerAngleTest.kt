package uk.co.zlurgg.narrator

import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.narrator.BonsaiPrompts.OpenerAngle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S90 — the two changes to the opener task, held apart so a read can attribute either one.
 *
 * These test STRUCTURE and the invariants a rotation has to hold, not the prose
 * ([[feedback-dont-unit-test-prompt-prose]]) — the cells are meant to be rewritten on the read.
 */
class OpenerAngleTest {

    private val weatherClause = "let one thing you felt of the weather in"

    @Test
    fun `WEATHER_V11 is v11 verbatim — the arm every prior number was measured under`() {
        assertEquals(BonsaiPrompts.OPENER_TASK_V11, OpenerAngle.WEATHER_V11.task)
        assertTrue(OpenerAngle.WEATHER_V11.task.contains(weatherClause))
    }

    @Test
    fun `PLAIN differs from v11 by the weather clause the close and the shape clause — nothing else`() {
        // The point is unchanged from S90: every delta must be NAMED, or an arm measures more than it
        // claims ([[feedback-verify-the-control-is-held]]). There are three now, one per session —
        // S90's weather-clause subtraction, S91's close, S92's shape clause. Undo all three and v11
        // must reappear byte-exact; a fourth change anywhere fails this.
        // Written to survive each arm switch: whichever close and whichever shape clause are live,
        // putting v11's back must reproduce v11 exactly. With S92 arm 1 off, the shape replace is a
        // no-op and this is the same assertion S91 passed.
        val restored = OpenerAngle.PLAIN.task
            .replace(" Short sentences — one thing in each.", "")
            .replace(" Short sentences.", "")
            .replace("only the places listed to eat.", "only the places listed to eat; and $weatherClause.")
            .replace("End on one detail, then stop", "Close on something you saw, then stop")
            .replace("Close on one detail, then stop", "Close on something you saw, then stop")
        assertEquals(BonsaiPrompts.OPENER_TASK_V11, restored)
    }

    @Test
    fun `S92 arm 2 — the ban keeps its RULE in both arms and the enumeration is all-or-nothing`() {
        // The arm removes the list of nouns and keeps the rule. What must never happen is a half-state:
        // a ban that lost the rule (nothing forbidden) or one that kept three nouns of six (still a
        // vocabulary handout, and now an unattributable arm). The nouns are the ones the openers were
        // measured inventing, in the ban's own order.
        val sys = BonsaiPrompts.OPENER_SYSTEM_V11
        assertTrue(sys.contains("Do not invent anything else"), "the rule itself must survive either arm")
        val nouns = listOf("made-up dishes", "signs", "notices", "dates", "addresses", "prices", "history")
        val present = nouns.count { sys.contains(it) }
        assertTrue(present == 0 || present == nouns.size, "the enumeration is half-removed: $present of ${nouns.size}")
        // The general rule is stated twice more in the same paragraph, which is why dropping the list
        // costs nothing — if either of these goes, the arm is removing more than it claims.
        assertTrue(sys.contains("Stay to what you were given"))
        assertTrue(sys.contains("If you weren't given it, leave it out"))
        // No whitespace artefact from the swapped-in constant.
        assertFalse(sys.contains("  "), "double space — the ban constant's spacing is wrong")
        // v9 is the frozen lineage point and keeps the enumeration whatever v11 does.
        assertTrue(BonsaiPrompts.OPENER_SYSTEM_V9.contains("no made-up dishes, signs, notices"))
    }

    @Test
    fun `no rotating cell carries the weather clause`() {
        // The rotation sits ON TOP of the subtraction; a cell that re-added the clause would make
        // arm #2 unreadable against arm #1.
        OpenerAngle.ROTATION.forEach {
            assertFalse(it.task.contains(weatherClause), "${it.name} must not re-add the weather clause")
        }
    }

    @Test
    fun `every angle keeps the clauses S77 measured as load-bearing`() {
        // "Real specifics … no generic scene-setting" is a register instruction in disguise —
        // removing it dropped naming ~15-20pp uniformly. "with your last sentence finished" is what
        // holds termination (ends_clean 22/30 -> 29/30) and survives the lean rewrite verbatim
        // ([[project-directives-do-double-duty]]).
        OpenerAngle.entries.forEach {
            assertTrue(it.task.contains("Real specifics from what you were given, no generic scene-setting"), it.name)
            assertTrue(it.task.contains("last sentence finished"), it.name)
            assertTrue(it.task.contains("three stops, two or three sentences each"), it.name)
        }
    }

    @Test
    fun `S91 — the close keeps a TARGET which is what the rejected lean base threw away`() {
        // The lean base scored clean 3/10 against 8/10 and leaked in 6 records against 1, because
        // "End cleanly" dropped the close's target along with its wording: the openers became
        // inventories (named 25 -> 38, one naming 8 of 8 and truncating), and inventories leak town
        // names because listing names carry them. So the invariant is not a particular phrase — it is
        // that a target is present and the bare lean close is not.
        // Either arm satisfies it — arm 2's "one detail" or its paired baseline's "something you saw".
        // What must never appear is a close with no target at all.
        OpenerAngle.entries.filter { it != OpenerAngle.WEATHER_V11 }.forEach {
            assertTrue(
                listOf("End on one detail", "Close on one detail", "Close on something you saw")
                    .any { close -> it.task.contains(close) },
                "${it.name} must close on a target",
            )
            assertFalse(
                it.task.contains("End cleanly"),
                "${it.name} is on the rejected lean base — a close with no target",
            )
        }
        // The arm's own baseline stays byte-exact, so both closes remain re-runnable.
        assertEquals(BonsaiPrompts.OPENER_TASK_V11, OpenerAngle.WEATHER_V11.task)
        assertTrue(OpenerAngle.WEATHER_V11.task.contains("Close on something you saw"))
    }

    @Test
    fun `every cell is a DIFFERENT instruction — a rotation that repeats itself is a constant`() {
        val tasks = OpenerAngle.entries.map { it.task }
        assertEquals(tasks.size, tasks.toSet().size, "two cells feed identical text")
        // And the cells differ from EACH OTHER in the emphasis slot alone — swap one cell's emphasis
        // for another's and you must get that other cell's task exactly.
        val first = OpenerAngle.ROTATION.first()
        OpenerAngle.ROTATION.drop(1).forEach {
            assertEquals(
                it.task,
                first.task.replace(first.emphasis!!, it.emphasis!!),
                "${it.name} changes more than the emphasis",
            )
        }
    }

    // ── The gate: a cell may only fire on data that can answer it ────────────────────────────────

    private fun listing(type: WikiSection) = Listing("somewhere", type, "a description")
    private fun pin(category: String) =
        NearPin(qid = "Q1", category = category, label = "a pin", title = "a pin", sitelinks = 10, km = 1.0)

    /** A menu and pin set that answers every cell — the "everything present" control. */
    private val richMenu = listOf(WikiSection.SEE, WikiSection.DO, WikiSection.BUY, WikiSection.EAT).map(::listing)
    private val richPins = listOf(pin("archaeological site"), pin("body of water"))

    @Test
    fun `the rotation is round-robin over the cells when every cell is answerable`() {
        val ten = (0 until 10).map { OpenerAngle.rotating(it, richMenu, richPins) }
        assertEquals(OpenerAngle.ROTATION.toSet(), ten.toSet(), "a ten-game batch must cover every cell")
        OpenerAngle.ROTATION.forEach { c -> assertEquals(2, ten.count { it == c }, "$c") }
        // Negative indices must not throw — floorMod, not %.
        assertEquals(OpenerAngle.ROTATION.last(), OpenerAngle.rotating(-1, richMenu, richPins))
    }

    @Test
    fun `NO cell is ever chosen for data that cannot answer it`() {
        // The invariant the whole gate exists for. "Start with the stop where you ate" on a menu with
        // no eatery is an instruction to invent an eatery, and an invented stop is a false pin.
        // Exhaustive: every cell, against every single-channel world.
        val worlds = listOf(
            "empty" to (emptyList<Listing>() to emptyList<NearPin>()),
            "see only" to (listOf(listing(WikiSection.SEE)) to emptyList()),
            "do only" to (listOf(listing(WikiSection.DO)) to emptyList()),
            "buy only" to (listOf(listing(WikiSection.BUY)) to emptyList()),
            "eat only" to (listOf(listing(WikiSection.EAT)) to emptyList()),
            "drink only" to (listOf(listing(WikiSection.DRINK)) to emptyList()),
            "museum pin only" to (emptyList<Listing>() to listOf(pin("museum"))),
            "water pin only" to (emptyList<Listing>() to listOf(pin("body of water"))),
            "ruin pin only" to (emptyList<Listing>() to listOf(pin("archaeological site"))),
        )
        worlds.forEach { (label, world) ->
            val (menu, pins) = world
            repeat(12) { i ->
                val chosen = OpenerAngle.rotating(i, menu, pins)
                assertTrue(
                    chosen == OpenerAngle.PLAIN || chosen.viableFor(menu, pins),
                    "$label chose ${chosen.name}, which its data cannot answer",
                )
            }
        }
    }

    @Test
    fun `a menu that answers no cell falls back to PLAIN rather than forcing one`() {
        val nothing = OpenerAngle.rotating(0, listOf(listing(WikiSection.SEE)), emptyList())
        assertEquals(OpenerAngle.PLAIN, nothing)
        // And the fallback is readable off the record without an extra field.
        assertFalse(OpenerAngle.PLAIN in OpenerAngle.ROTATION)
    }

    @Test
    fun `every cell gates on a channel so none can be answered only by inventing`() {
        // "made" and "people" were cut for failing exactly this — the listings describe places, not
        // manufacture or crowds, so no data we hold could ever have gated them.
        OpenerAngle.ROTATION.forEach {
            assertFalse(
                it.viableFor(emptyList(), emptyList()),
                "${it.name} fires on empty data — it is ungated, and will invent its own stop",
            )
        }
    }

    @Test
    fun `no cell is an arm and no arm is a cell`() {
        assertFalse(OpenerAngle.WEATHER_V11 in OpenerAngle.ROTATION)
        assertFalse(OpenerAngle.PLAIN in OpenerAngle.ROTATION)
    }

    @Test
    fun `every cell rotates WHERE THE PIECE STARTS — the position that dominates`() {
        // The gate measured menu position 1-3 named 60% against 11% at 7+. The opening is the slot
        // worth rotating; "most room" was measured inert (biggest paragraph 37% vs 33% even).
        // The invariant is the START POSITION, not the preposition — S91 re-phrased WATER to
        // "starting AT the water's edge", which rotates the same slot.
        OpenerAngle.ROTATION.forEach {
            assertTrue(it.emphasis!!.startsWith("starting "), "${it.name}: ${it.emphasis}")
        }
        assertFalse(OpenerAngle.ROTATION.any { it.task.contains("most room") })
    }

    @Test
    fun `no cell hands the model a list of words to use`() {
        // The mechanism this whole rotation exists to dodge: suggest something and it gets used every
        // time. An enumeration inside a cell is a vocabulary handout — "made, dug, brewed or built"
        // would come back as dug, brewed and built. One target per cell, no lists, no contrasts.
        OpenerAngle.ROTATION.forEach { cell ->
            val e = cell.emphasis!!
            assertFalse(e.contains(" or ") && e.contains(","), "${cell.name} enumerates: $e")
            assertFalse(e.contains("rather than"), "${cell.name} hands over a contrast to echo: $e")
        }
    }
}
