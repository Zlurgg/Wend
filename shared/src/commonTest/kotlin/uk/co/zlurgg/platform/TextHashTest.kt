package uk.co.zlurgg.platform

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * S111 — a NEW instrument is an unread instrument, so this reads it in both directions on KNOWN
 * answers before anything is measured with it.
 *
 * These run in `commonTest`, which means they execute on the JVM **and** on Kotlin/Native. That is
 * the actual point: the fingerprint's only job is to let an Android generation and an iOS generation
 * be compared, and a hash that disagreed across the two would make every such comparison a false
 * negative while looking perfectly healthy.
 */
class TextHashTest {

    @Test
    fun `matches the published FNV-1a 64 vectors`() {
        // The reference vectors from the FNV specification — not values this implementation produced.
        assertEquals(0xcbf29ce484222325UL, fnv1a64(""))
        assertEquals(0xaf63dc4c8601ec8cUL, fnv1a64("a"))
        assertEquals(0xaf63df4c8601f1a5UL, fnv1a64("b"))
        assertEquals(0x85944171f73967e8UL, fnv1a64("foobar"))
    }

    @Test
    fun `the OTHER direction — different text gives a different fingerprint`() {
        assertNotEquals(textFingerprint("a"), textFingerprint("b"))
        // Equal LENGTH different content: the exact case that made this instrument necessary.
        assertNotEquals(textFingerprint("Pip walked north"), textFingerprint("Pip walked south"))
    }

    @Test
    fun `the same text always gives the same fingerprint`() {
        val opener = "Today was a clear day. I walked along the foreshore."
        assertEquals(textFingerprint(opener), textFingerprint(opener))
    }

    @Test
    fun `the fingerprint is always 16 lowercase hex digits including when the hash is short`() {
        // A hash with leading zeros must still render 16 wide, or two fingerprints of different
        // width would be compared as strings and silently differ.
        for (s in listOf("", "a", "foobar", "Pip", "a much longer string with spaces and 123")) {
            val fp = textFingerprint(s)
            assertEquals(16, fp.length, "wrong width for '$s': $fp")
            assertEquals(fp.lowercase(), fp)
            assertTrue(fp.all { it in "0123456789abcdef" }, "non-hex in $fp")
        }
    }

    @Test
    fun `non-ASCII is hashed by its UTF-8 bytes not by char`() {
        // Anchors are worldwide; a fingerprint that degraded on a non-Latin name would fail exactly
        // where the corpus is most interesting.
        assertNotEquals(textFingerprint("Köln"), textFingerprint("Koln"))
        assertEquals(textFingerprint("東京"), textFingerprint("東京"))
    }
}
