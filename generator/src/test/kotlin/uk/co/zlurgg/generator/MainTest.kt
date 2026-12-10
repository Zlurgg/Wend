package uk.co.zlurgg.generator

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import uk.co.zlurgg.harness.Anchor

class MainTest {

    private val base = arrayOf("--writer", "apple", "--fm-writer", "/bin/fm", "--out", "out")

    @Test
    fun `a fresh draw needs a count`() {
        assertTrue(parseOptions(base).isFailure)
        assertEquals(3, parseOptions(base + arrayOf("--n", "3")).getOrThrow().n)
    }

    @Test
    fun `a saved list can replace the count`() {
        assertEquals(File("a.json"), parseOptions(base + arrayOf("--anchors", "a.json")).getOrThrow().anchors)
    }

    @Test
    fun `only the apple writer is accepted`() {
        val args = arrayOf("--writer", "bonsai", "--fm-writer", "/bin/fm", "--out", "out", "--n", "2")
        assertTrue(parseOptions(args).isFailure)
    }

    @Test
    fun `an unknown flag and a bad count are errors`() {
        assertTrue(parseOptions(base + arrayOf("--n", "2", "--seed", "1")).isFailure)
        assertTrue(parseOptions(base + arrayOf("--n", "0")).isFailure)
    }

    @Test
    fun `an arm is optional and must resolve`() {
        assertNull(parseOptions(base + arrayOf("--n", "2")).getOrThrow().arm)
        assertEquals("seeded-default-joined", parseOptions(base + arrayOf("--n", "2", "--arm", "seeded-default-joined")).getOrThrow().arm)
        assertTrue(parseOptions(base + arrayOf("--n", "2", "--arm", "no-such-arm")).isFailure)
    }

    // ── S182: the credit ceiling and the replay ──

    @Test
    fun `an agentic arm must state its credit ceiling and no other arm may`() {
        val agentic = base + arrayOf("--n", "2", "--arm", "agentic-day")
        assertTrue(parseOptions(agentic).isFailure, "no ceiling on an agentic arm")
        assertEquals(60, parseOptions(agentic + arrayOf("--credit-ceiling", "60")).getOrThrow().creditCeiling)
        assertTrue(parseOptions(agentic + arrayOf("--credit-ceiling", "0")).isFailure)
        assertTrue(parseOptions(base + arrayOf("--n", "2", "--credit-ceiling", "60")).isFailure, "a ceiling on a control is a mistake")
    }

    @Test
    fun `a replay is only for an agentic arm and only on the paired list`() {
        val research = base + arrayOf("--arm", "agentic-day-research", "--credit-ceiling", "40", "--replay-plans", "recs")
        assertTrue(parseOptions(research + arrayOf("--n", "2")).isFailure, "a fresh draw has no paired records")
        assertEquals(File("recs"), parseOptions(research + arrayOf("--anchors", "a.json")).getOrThrow().replayPlans)
        assertTrue(parseOptions(base + arrayOf("--anchors", "a.json", "--replay-plans", "recs")).isFailure)
    }

    @Test
    fun `the MapKit arm takes a ceiling and refuses a plan replay`() {
        val mapkit = base + arrayOf("--anchors", "a.json", "--arm", "agentic-mapkit", "--credit-ceiling", "30")
        assertEquals(30, parseOptions(mapkit).getOrThrow().creditCeiling)
        assertTrue(parseOptions(mapkit + arrayOf("--replay-plans", "recs")).isFailure, "no tools, no transcript to replay")
    }

    private fun gameRecord(label: String, agentic: Boolean = true) =
        """{"anchor_label":"$label","opener_cell":{"agentic":""" +
            (if (agentic) """{"request":{"lat":1.0,"lng":2.0,"local_date":null,"where_text":"W","weather_text":null,"user":"u","seed":7},""" +
                """"calls":[{"name":"where","arguments":"{}","output":"W","i":0}],"plan":[{"name":"Fort Henry","what":"see"}]}"""
            else "null") + "}}"

    @Test
    fun `recorded plans are read per anchor and a non-agentic or doubled record is refused`() {
        val plans = recordedPlans(listOf(gameRecord("Kingston"), gameRecord("Bilbao")))
        assertEquals(setOf("Kingston", "Bilbao"), plans.keys)
        assertEquals(7, plans["Kingston"]!!.request.seed)
        assertEquals("Fort Henry", plans["Kingston"]!!.plan!!.single().name)
        assertEquals(1, plans["Kingston"]!!.calls.size)
        assertTrue(runCatching { recordedPlans(listOf(gameRecord("Kingston", agentic = false))) }.isFailure)
        assertTrue(runCatching { recordedPlans(listOf(gameRecord("Kingston"), gameRecord("Kingston"))) }.isFailure)
    }

    @Test
    fun `a replay brings the paired batch's frozen context and refuses without it or against another`() {
        val paired = tempDir(); val out = tempDir()
        assertNotNull(pairFrozenContext(paired, out), "no frozen context: the pair would fetch live")
        File(paired, FROZEN_CONTEXT_FILE).writeText("{\"Kingston\":{}}")
        assertNull(pairFrozenContext(paired, out))
        assertEquals("{\"Kingston\":{}}", File(out, FROZEN_CONTEXT_FILE).readText())
        assertNull(pairFrozenContext(paired, out), "a re-run on the same file is fine")
        File(out, FROZEN_CONTEXT_FILE).writeText("{}")
        assertNotNull(pairFrozenContext(paired, out))
    }

    private fun tempDir(): File = Files.createTempDirectory("wend-gen").toFile().also { it.deleteOnExit() }
    private fun options(out: File, anchors: File? = null) = Options(File("/bin/fm"), 2, out, anchors)

    @Test
    fun `a fresh draw takes an empty or absent directory`() {
        assertNull(refusal(options(tempDir())))
        assertNull(refusal(options(File(tempDir(), "not-yet"))))
    }

    @Test
    fun `a fresh draw refuses a directory holding an anchor list`() {
        val out = tempDir().also { File(it, "ab-anchors.json").writeText("[]") }
        assertNotNull(refusal(options(out)))
    }

    @Test
    fun `existing records are refused on either path`() {
        val out = tempDir().also { File(it, "game-20261109-120000-x.json").writeText("{}") }
        val list = File(tempDir(), "a.json").also { it.writeText("[]") }
        assertNotNull(refusal(options(out)))
        assertNotNull(refusal(options(out, list)))
    }

    @Test
    fun `a replay accepts its own list and refuses a different one`() {
        val list = File(tempDir(), "a.json").also { it.writeText("[1]") }
        assertNull(refusal(options(tempDir(), list)))
        val same = tempDir().also { File(it, "ab-anchors.json").writeText("[1]") }
        assertNull(refusal(options(same, list)))
        val different = tempDir().also { File(it, "ab-anchors.json").writeText("[2]") }
        assertNotNull(refusal(options(different, list)))
    }

    @Test
    fun `a replay of a list that does not exist is refused`() {
        assertNotNull(refusal(options(tempDir(), File("/no/such/list.json"))))
    }

    private fun record(label: String, clue: String? = "a clue") =
        """{"anchor_label":"$label","clue_reveals":[{"text":${clue?.let { "\"$it\"" }}}]}"""

    @Test
    fun `every anchor written with a clue is complete`() {
        val done = completion(listOf("A", "B"), listOf(record("A"), record("B")))
        assertEquals(emptyList(), done.missing)
        assertEquals(emptyList(), done.clueless)
    }

    @Test
    fun `fewer records than anchors names which are missing`() {
        assertEquals(listOf("B", "C"), completion(listOf("A", "B", "C"), listOf(record("A"))).missing)
    }

    @Test
    fun `a label listed twice needs two records`() {
        assertEquals(listOf("A"), completion(listOf("A", "A"), listOf(record("A"))).missing)
    }

    @Test
    fun `a record whose clues are all empty is named`() {
        val done = completion(listOf("A", "B"), listOf(record("A", null), record("B", " ")))
        assertEquals(listOf("A", "B"), done.clueless)
        assertEquals(emptyList(), done.missing)
    }

    @Test
    fun `an anchor with no resolved title was not drawn`() {
        val drawn = Anchor("Drawn", 1.0, 2.0, 0.0, resolvedTitle = "Drawn")
        val curated = Anchor("Curated", 1.0, 2.0, 5.0)
        assertEquals(listOf("Curated"), notDrawn(listOf(drawn, curated)))
    }
}
