package uk.co.zlurgg.harness

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * S122 — **the leak SEVERITY ladder**, and the trap it exists to avoid.
 *
 * The opener's leak gate accepted a retry only when it leaked nothing at all, so **42 of 43 strict
 * improvements** in the sampled corpus were discarded and the leaking original shipped. The repair
 * ranks the two attempts on [LeakSeverity]; the thing that makes it a repair rather than a second
 * defect is that it ranks on the ORDER and never on the list's length.
 *
 * The five accept cases and the one reject case below are the measured pairs from the corpus, not
 * invented examples — they are the known answers this classifier is read against (S102/S103: a new
 * instrument is an unread instrument, and both directions get validated).
 */
class LeakSeverityTest {

    private val canada = PlaceContext("Canada", "English", listOf("Canadian", "Canadians"), null)
    private val usa = PlaceContext("United States", "English", listOf("American", "Americans"), null)

    // ── THE ORDER ───────────────────────────────────────────────────────────────────────────────

    @Test
    fun `every forbidden phrase of a real anchor classifies and the TOWN-fallback is unreached`() {
        // Coverage stated as a table rather than as "nothing hit the fallback": a fallback is only
        // unreachable if every phrase has a tier of its own, and this says which.
        val label = "Cheshire (Massachusetts)"
        val tiers = forbiddenPhrases(label, usa).associateWith { leakSeverityOf(it, label, usa) }
        assertEquals(LeakSeverity.TOWN, tiers["Cheshire"], "the title part is the answer town")
        assertEquals(LeakSeverity.REGION, tiers["Massachusetts"], "the parenthetical is the region")
        assertEquals(LeakSeverity.COUNTRY, tiers["United States"])
        assertEquals(LeakSeverity.DEMONYM, tiers["American"])
        assertEquals(LeakSeverity.DEMONYM, tiers["Americans"], "the plural demonym is its own phrase")
        assertEquals(LeakSeverity.DEMONYM, tiers["English"], "a language name sits with the demonym")
        assertEquals(6, tiers.size, "no phrase went unclassified")
    }

    @Test
    fun `the town's native-script label is a TOWN leak and not a lesser one`() {
        val ctx = PlaceContext("Thailand", "Thai", listOf("Thai"), "กรุงเทพ")
        assertEquals(LeakSeverity.TOWN, leakSeverityOf("กรุงเทพ", "Bangkok", ctx))
    }

    @Test
    fun `when a term is both the town and the country the MORE severe reading wins`() {
        // A city state names its own country. Ranking Luxembourg as a country leak would let a retry
        // that bare-names the answer beat one that only says the demonym.
        val ctx = PlaceContext("Luxembourg", "Luxembourgish", listOf("Luxembourger"), null)
        assertEquals(LeakSeverity.TOWN, leakSeverityOf("Luxembourg", "Luxembourg", ctx))
    }

    @Test
    fun `matching folds diacritics on both sides`() {
        // `detectLeak` does not fold and `namedInOpener` does, which is how Rīga passed a filter
        // built for Riga (S117). A classifier keyed on these strings inherits that unless it folds.
        val ctx = PlaceContext("Latvia", "Latvian", listOf("Latvian"), null)
        assertEquals(LeakSeverity.TOWN, leakSeverityOf("Riga", "Rīga", ctx))
        assertEquals(LeakSeverity.TOWN, leakSeverityOf("Rīga", "Riga", ctx))
    }

    // ── THE PARTITION: one definition of the answer's name ───────────────────────────────────────

    @Test
    fun `town and region names partition the anchor's own names exactly`() {
        for (label in listOf(
            "Kingston (Ontario)",
            "Wilmington (North Carolina)",
            "Bangkok/Yaowarat",
            "Norfolk Island",
            "Canberra/Tuggeranong and Country ACT",
            "Visegrád",
        )) {
            val own = anchorOwnNames(label).map { it.lowercase() }.toSet()
            val town = anchorTownNames(label).map { it.lowercase() }.toSet()
            val region = anchorRegionNames(label).map { it.lowercase() }.toSet()
            assertEquals(own, town + region, "$label: the two halves must cover anchorOwnNames")
            assertTrue((town intersect region).isEmpty(), "$label: and must not overlap")
        }
    }

    @Test
    fun `a slash-separated title has no region half — both parts name the place`() {
        // Bangkok/Yaowarat is a district OF Bangkok; naming the parent gives the answer away as
        // squarely as naming the district, so nothing here is demoted to REGION.
        assertTrue(anchorRegionNames("Bangkok/Yaowarat").isEmpty())
        assertEquals(listOf("Bangkok", "Yaowarat"), anchorTownNames("Bangkok/Yaowarat"))
    }

    // ── THE GATE'S QUESTION: is the retry strictly better? ───────────────────────────────────────

    @Test
    fun `the five measured pairs all accept the retry`() {
        val mongolia = PlaceContext("Mongolia", "Mongolian", listOf("Mongolian", "Mongol"), null)
        val uk = PlaceContext("United Kingdom", "English", listOf("British", "Briton"), null)
        val indonesia = PlaceContext("Indonesia", "Indonesian", listOf("Indonesian"), null)
        val cases = listOf(
            Triple("Ulaanbaatar", listOf("Ulaanbaatar", "Mongolia") to listOf("Mongolian"), mongolia),
            Triple(
                "Chipping Norton",
                listOf("Chipping Norton", "English", "United Kingdom") to listOf("United Kingdom"),
                uk,
            ),
            Triple("Chicago", listOf("American", "Americans", "Chicago") to listOf("Americans"), usa),
            Triple("Bandung", listOf("Bandung", "Indonesia") to listOf("Indonesia"), indonesia),
            Triple("Cheshire (Massachusetts)", listOf("Cheshire", "Massachusetts") to listOf("Massachusetts"), usa),
        )
        for ((label, pair, ctx) in cases) {
            val (shipped, discarded) = pair
            assertTrue(
                leakStrictlyBetter(discarded, shipped, label, ctx),
                "$label: $discarded is strictly better than $shipped and must be taken",
            )
        }
    }

    @Test
    fun `A COUNT IS NOT A SEVERITY — the shorter list that names the TOWN is rejected`() {
        // The one case in the corpus where ranking on `size` ships the worse opener.
        val label = "Kingston (Ontario)"
        assertTrue(
            listOf("Kingston").size < listOf("Canada", "Ontario").size,
            "the trap: the retry really is the shorter list",
        )
        assertFalse(
            leakStrictlyBetter(listOf("Kingston"), listOf("Canada", "Ontario"), label, canada),
            "a town name is worse than a region plus a country, however short the list",
        )
        assertTrue(
            leakStrictlyBetter(listOf("Canada", "Ontario"), listOf("Kingston"), label, canada),
            "and the comparison is the right way round",
        )
    }

    @Test
    fun `the ON rule accepts everything the OFF rule accepts`() {
        // The control row depends on this: a game whose retry came back clean must ship the same
        // bytes on both arms, so an empty profile has to beat every non-empty one.
        val label = "Kingston (Ontario)"
        for (incumbent in listOf(
            listOf("Kingston"), listOf("Ontario"), listOf("Canada"), listOf("Canadian"),
            listOf("Kingston", "Ontario", "Canada", "Canadian"),
        )) {
            assertTrue(
                leakStrictlyBetter(emptyList(), incumbent, label, canada),
                "a clean retry must still win against $incumbent",
            )
        }
    }

    @Test
    fun `an equal or worse retry is refused so the gate cannot thrash`() {
        val label = "Kingston (Ontario)"
        assertFalse(leakStrictlyBetter(listOf("Canada"), listOf("Canada"), label, canada), "identical")
        assertFalse(
            leakStrictlyBetter(listOf("Ontario"), listOf("Canada"), label, canada),
            "a region for a country is a step UP the order, not down",
        )
        assertFalse(
            leakStrictlyBetter(listOf("blank"), listOf("Canada"), label, canada),
            "a blank retry classifies to the fail-safe tier and loses",
        )
    }

    @Test
    fun `within one tier fewer terms wins`() {
        val label = "Chicago"
        assertTrue(leakStrictlyBetter(listOf("Americans"), listOf("American", "Americans"), label, usa))
        assertFalse(leakStrictlyBetter(listOf("American", "Americans"), listOf("Americans"), label, usa))
    }

    @Test
    fun `the profile is one count per tier most severe first`() {
        val label = "Cheshire (Massachusetts)"
        assertEquals(
            listOf(1, 1, 1, 2),
            leakProfile(listOf("Cheshire", "Massachusetts", "United States", "American", "English"), label, usa),
        )
    }
}
