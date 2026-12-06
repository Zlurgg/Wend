package uk.co.zlurgg.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GuessScoringTest {

    // ── S116 — the union-of-discs win region ────────────────────────────────────────────────────
    //
    // Coordinates are the REAL ones from `game-20260905-093148-mangshi.json`, the playtest game that
    // forced the rule. Answer 24.27/98.36; the opener named three venues, the nearest 30.7 km away;
    // the player's last pin was 30.0 km from the answer and 1.28 km from one of them.

    private val mangshi = 24.27 to 98.36

    // ── S116 — WHICH fed places become win area ────────────────────────────────────────────────
    //
    // The half that makes the rule "the level of CLUE" rather than "the level of FEED". The Mangshi
    // menu held 18 items; the opener named 3 of them, and only those 3 may widen anything.

    private fun listing(name: String, lat: Double?, lng: Double?) = uk.co.zlurgg.harness.Listing(
        name = name,
        type = uk.co.zlurgg.harness.WikiSection.DO,
        description = "",
        lat = lat,
        lng = lng,
    )

    @Test
    fun `only the fed places the text NAMED become landmarks`() {
        val pool = listOf(
            listing("Mangshi Cultural and Art Center", 24.45, 98.59),
            listing("Dai Tea House", 24.4539, 98.5891),
            listing("Mangshi Border Trade Market", 24.6, 98.9),   // fed, never named
            listing("Wuyun Temple", 24.28, 98.35),                // fed, never named
        )
        val opener = "I headed to the Mangshi Cultural and Art Center, then sipped at the Dai Tea House."
        assertEquals(
            listOf("Mangshi Cultural and Art Center", "Dai Tea House"),
            landmarksNamedIn(opener, pool).map { it.name },
        )
    }

    @Test
    fun `a place named by a CLUE counts and not just the opener`() {
        val pool = listOf(listing("Tree Encased Pagoda", 24.26, 98.35))
        assertTrue(landmarksNamedIn("Today I walked by the river.", pool).isEmpty())
        // The shown text is the opener PLUS every served clue, which is what the caller assembles.
        assertEquals(
            listOf("Tree Encased Pagoda"),
            landmarksNamedIn("Today I walked by the river. I saw the Tree Encased Pagoda.", pool)
                .map { it.name },
        )
    }

    @Test
    fun `a named place with no coordinate cannot be a landmark`() {
        val pool = listOf(
            listing("Yifeng Market", null, null),
            listing("Nanqiao Jewelry Street", 24.5, 98.6),
        )
        val shown = "I browsed Yifeng Market and walked down Nanqiao Jewelry Street."
        assertEquals(listOf("Nanqiao Jewelry Street"), landmarksNamedIn(shown, pool).map { it.name })
    }

    @Test
    fun `an ignored feed hands away no area — the S115 mangshi clues named nothing`() {
        // All three town clues were fed real listings and named none of them ("I saw a group of
        // people diving into the water"). A rule keyed on the FEED would have opened three discs.
        val pool = listOf(
            listing("Castaway Divers", 6.5, 99.3),
            listing("Davy Jones Locker", 6.51, 99.31),
            listing("Satun Dive", 6.52, 99.32),
        )
        val clues = "I saw a group of people diving into the water. " +
            "I saw a group of people on a speedboat, diving. " +
            "I saw a group of people sitting on a bench, talking and laughing."
        assertTrue(landmarksNamedIn(clues, pool).isEmpty())
    }
}
