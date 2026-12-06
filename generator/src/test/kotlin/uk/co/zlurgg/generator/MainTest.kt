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
