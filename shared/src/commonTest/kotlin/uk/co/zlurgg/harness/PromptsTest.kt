package uk.co.zlurgg.harness

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PromptsTest {

    private val menu = listOf("a small bakery", "a tram stop")

    private val shapeWords = listOf(
        "postcard", "letter", "list", "story", "caption", "notebook", "moment", "quick note",
    )

    // Word-boundary check so substring-overlap false positives don't trigger ("list" inside
    // "realistic" is not the model being told to write a list).
    private fun containsShapeWord(text: String, word: String): Boolean =
        Regex("\\b${Regex.escape(word)}\\b").containsMatchIn(text)

    // ---- GUESS_OPENER persona + user message ----

    @Test
    fun `GUESS_OPENER system instruction contains no shape word`() {
        val sys = systemInstructionFor(Persona.GUESS_OPENER).lowercase()
        for (word in shapeWords) {
            assertTrue(
                !containsShapeWord(sys, word),
                "GUESS_OPENER must not contain shape word \"$word\" — found in system instruction",
            )
        }
    }

    @Test
    fun `GUESS_OPENER system instruction does not headline the guess game`() {
        // Pip writes as if to a friend who already knows where Pip is — the prompt must
        // not break the fourth wall.
        val sys = systemInstructionFor(Persona.GUESS_OPENER).lowercase()
        for (phrase in listOf("guess", "figure out", "where i went", "where i am")) {
            assertTrue(
                phrase !in sys,
                "GUESS_OPENER must not headline the guess game — found \"$phrase\"",
            )
        }
    }

    @Test
    fun `GUESS_OPENER system instruction polices coherence and anti-reflex`() {
        val sys = systemInstructionFor(Persona.GUESS_OPENER)
        assertTrue(
            "fit the place" in sys || "would actually be there" in sys,
            "GUESS_OPENER must direct details to fit the place",
        )
        assertTrue(
            "Do not describe the air or the atmosphere" in sys,
            "GUESS_OPENER must suppress air/atmosphere reflex",
        )
        assertTrue(
            "not a summary of the day" in sys && "specific detail" in sys,
            "GUESS_OPENER must direct an end-on-specific-detail close",
        )
    }

    @Test
    fun `GUESS_OPENER preserves the load-bearing conceit clause`() {
        // The conceit clause is load-bearing — Session 11.5 confirmed reflex words
        // (e.g. `imagined`) reappear when it's stripped.
        val sys = systemInstructionFor(Persona.GUESS_OPENER)
        assertTrue("Pip really goes" in sys, "GUESS_OPENER must keep the really-goes conceit")
        assertTrue("\"imagined\"" in sys, "GUESS_OPENER must keep the banned-conceit list")
    }

    @Test
    fun `buildGuessOpenerUserMessage carries no shape word in the ask line`() {
        val out = buildGuessOpenerUserMessage("Central London", menu).lowercase()
        for (word in shapeWords) {
            assertTrue(
                !containsShapeWord(out, word),
                "guess-opener user message must not contain shape word \"$word\"",
            )
        }
    }

    @Test
    fun `buildGuessOpenerUserMessage frames place and echoes the menu`() {
        val out = buildGuessOpenerUserMessage("Central London", menu)
        assertTrue(out.startsWith("Today you are in Central London."))
        assertTrue("- a small bakery" in out)
        assertTrue("- a tram stop" in out)
        assertTrue(
            out.trimEnd().endsWith("do not invent places that are not there."),
            "guess-opener must close with the menu-grounding direction",
        )
    }

    @Test
    fun `buildGuessOpenerUserMessage names the 150-280 length target`() {
        val out = buildGuessOpenerUserMessage("Central London", menu)
        assertTrue("150–280" in out, "ask line must state the 150–280 word target")
    }

    // ---- Session 12 / Probe 5 — CLUE_VOICE persona + ClueLens enum ----

    @Test
    fun `CLUE_LENSES is the S57 three-lens rotation in stable order TRANSIT dropped`() {
        // S37: WATCHER + SOUND dropped; WALKER replaced by TRANSIT. S57: TRANSIT dropped from the
        // rotation (7/9 verbatim opener-bleed, unfixable — its Get-around material is already handed to
        // the opener, so the clue just lifts the opener's line). FORAGER/ARCHITECT are reserve-grounded;
        // LINGUIST is section-grounded (Talk). Order is stable so per-cell deterministic seeds stay
        // reproducible across runs. (ClueLens.TRANSIT stays defined — the opener still uses Get-around for
        // flavour — it's simply out of CLUE_LENSES.)
        assertEquals(3, CLUE_LENSES.size)
        assertEquals(ClueLens.FORAGER, CLUE_LENSES[0])
        assertEquals(ClueLens.ARCHITECT, CLUE_LENSES[1])
        assertEquals(ClueLens.LINGUIST, CLUE_LENSES[2])
        assertFalse(ClueLens.TRANSIT in CLUE_LENSES, "TRANSIT is dropped from the clue rotation (S57)")
    }

    @Test
    fun `no ClueLens prompt carries a leak-the-location guard S65 — clues are post-win town-narrowers`() {
        // S65 restructure: clues unlock only AFTER the country/region is won, as the town-narrowing
        // toolkit, so naming the place is the GOAL, not the enemy. The pre-win "Do not give away the
        // city or country" rail (S53) is lifted from every lens + CLUE_VOICE. This guards against it
        // creeping back (which would re-neuter the clues to country-echoes shown when the country's
        // already known).
        for (lens in CLUE_LENSES) {
            assertFalse(
                "Do not give away the city or country" in lens.promptText,
                "${lens.displayName} lens must NOT carry the pre-win leak rail (S65 — post-win, naming is the goal)",
            )
        }
    }

    @Test
    fun `no ClueLens prompt contains a shape word`() {
        for (lens in CLUE_LENSES) {
            val lower = lens.promptText.lowercase()
            for (word in shapeWords) {
                assertTrue(
                    !containsShapeWord(lower, word),
                    "${lens.displayName} lens must not contain shape word \"$word\"",
                )
            }
        }
    }

    @Test
    fun `no ClueLens prompt re-imposes a fixed sentence count S53 loosening`() {
        // S66 — length-tracks-material now lives in CLUE_VOICE (the shared clue voice), so the per-lens
        // "and no more"/anti-pad WORDING moved out of each lens. Asserting that good wording per-lens was
        // brittle prose-testing ([[feedback-dont-unit-test-prompt-prose]]); the stable NEGATIVE invariant
        // kept here is that a lens must never re-impose a fixed sentence count (the S53 loosening).
        for (lens in CLUE_LENSES) {
            assertTrue(
                "two or three sentence" !in lens.promptText.lowercase(),
                "${lens.displayName} lens must NOT re-impose the fixed sentence count (S53 loosening)",
            )
        }
    }

    @Test
    fun `every ClueLens prompt explicitly invites culturally-anchored specifics`() {
        for (lens in CLUE_LENSES) {
            val lower = lens.promptText.lowercase()
            // S37: name-first lenses say "name"; LINGUIST (generative) says "exact" characters.
            assertTrue(
                "specific" in lower || "name" in lower || "exact" in lower,
                "${lens.displayName} lens must invite culturally-anchored specifics",
            )
        }
    }

    @Test
    fun `ARCHITECT lens names a listed building and draws on what is distinctive`() {
        // S53: the S37 "name it, THEN one distinctive thing" recipe was loosened (it crystallised the
        // "I walked past X. It has Y." skeleton). The invariants kept: focus on a building, name it,
        // and lean on what's distinctive — but no fixed name-then-one-attribute sequence.
        val text = ClueLens.ARCHITECT.promptText.lowercase()
        assertTrue("building" in text || "structure" in text, "Architect must focus on a building/structure")
        assertTrue("name" in text, "Architect must name the actual building")
        assertTrue("distinctive" in text, "Architect must lean on what is distinctive, not a generic recital")
    }

    @Test
    fun `ARCHITECT lens drops the example vocabulary list`() {
        // Probe 5c showed stucco/terracotta in 8/8 outputs; the example list crystallised
        // as fixed vocabulary at small-model scale (principle #16).
        val text = ClueLens.ARCHITECT.promptText.lowercase()
        // Probe 5c words + the S52 shape-word list (a tower, a dome, a spire) the S52 read showed
        // crystallising into the fixed shape-word pool — both dropped per #16.
        for (example in listOf("pagoda", "minaret", "half-timbered", "stuccoed", "terracotta", "a tower", "a dome", "a spire")) {
            assertTrue(
                example !in text,
                "Architect prompt must not list example word \"$example\" — the list crystallises as a fixed vocabulary (#16)",
            )
        }
    }

    @Test
    fun `ARCHITECT lens narrates from the fetched description and only names a listed building S52`() {
        // S52 — ARCHITECT was the one lens describing-from-recall (bare name → shape-word pool). It
        // now sees See listings WITH descriptions and must narrate the distinctive feature from how
        // the building is described, the grounding that made TRANSIT/LINGUIST strong
        // ([[project-clue-gate-principle]]). Two S52-batch-2 fixes: (1) it must NOT refer to the
        // description as "a note" (the "Its note mentioned…" meta-leak); (2) it must name only a
        // LISTED building (the Pine City "Pine County Courthouse" confab — constrained-RAG #2, the
        // FORAGER discipline).
        val text = ClueLens.ARCHITECT.promptText.lowercase()
        assertTrue("described" in text || "description" in text, "Architect must narrate from how the building is described (S52 grounding)")
        assertTrue("note" !in text, "Architect must not call the description 'a note' — it leaks into the clue (S52 batch-2)")
        assertTrue("invent" in text, "Architect must forbid inventing detail not in the description")
        assertTrue("isn't listed" in text || "not listed" in text || "on the list" in text || "never one that isn't" in text,
            "Architect must only name a LISTED building — do not confabulate one (S52 batch-2, constrained-RAG #2)")
    }

    @Test
    fun `FORAGER lens directs the pick to come from the reserve`() {
        // Structural: the pick is grounded in the eateries around Pip (the reserve). The exact
        // "not-already-eaten" phrasing is prose that varies by pass ([[feedback-dont-unit-test-prompt-prose]]).
        val text = ClueLens.FORAGER.promptText.lowercase()
        assertTrue(
            "around you" in text && "pick" in text,
            "Forager must direct the pick to come from the eateries around Pip (reserve at clue time)",
        )
    }

    @Test
    fun `FORAGER lens names a listed eatery and forbids inventing one S42 eatery-filter fix`() {
        // S42: FORAGER draws from a food-only reserve of real eateries, but still free-invented
        // "sourdough at the cafe" for Whitstable, ignoring the named oyster bars in front of it.
        // The prompt now leads with naming a LISTED place and forbids inventing a dish/place.
        val text = ClueLens.FORAGER.promptText.lowercase()
        assertTrue(
            "isn't listed" in text || "not listed" in text,
            "Forager must forbid mentioning a place that isn't in the listed eateries",
        )
        assertTrue(
            "do not invent" in text || "don't invent" in text,
            "Forager must forbid inventing a dish (the Whitstable sourdough slip)",
        )
    }

    @Test
    fun `FORAGER lens does not ask who brought it S32 confabulation fix`() {
        // S13.2 read: "who brought it" made 5/7 Forager cells confabulate a server identity
        // ("Mr. Henderson", "a server named Chloe") — invented, zero guess value. Dropped and
        // re-pointed at the clue-bearing aspect (preparation / ingredients). Constrained-RAG #2.
        // Stable NEGATIVE guard: never ask "who brought it" (S32 server-identity confab). The positive
        // "describe from how it's described" is prose the read judges ([[feedback-dont-unit-test-prompt-prose]]).
        val text = ClueLens.FORAGER.promptText.lowercase()
        assertTrue(
            "who brought it" !in text,
            "Forager must not ask 'who brought it' — it confabulates a server identity (no clue value)",
        )
    }

    @Test
    fun `every ClueLens prompt carries the guess-and-clue framing 12_6 Probe 5g`() {
        // Loose logic invariant (robust to rewording, [[feedback-dont-unit-test-prompt-prose]]): every
        // lens frames the task as helping someone guess, and asks for a clue. The exact opener sentence
        // is prose the read judges.
        for (lens in CLUE_LENSES) {
            val text = lens.promptText.lowercase()
            assertTrue("guess" in text, "${lens.displayName} must frame the task as helping someone guess")
            assertTrue("clue" in text, "${lens.displayName} must ask for a clue")
        }
    }

    @Test
    fun `LINGUIST lens drops the example surface list 12_6 Probe 5g`() {
        val text = ClueLens.LINGUIST.promptText.lowercase()
        for (example in listOf("on a sign, a menu", "shop front, a poster", "a menu, a shop front")) {
            assertTrue(
                example !in text,
                "Linguist prompt must not list example writing surfaces \"$example\" — Probe 5g dropped these per principle #16",
            )
        }
    }

    @Test
    fun `LINGUIST lens never enumerates example scripts 12_7 Probe 5h principle 16`() {
        val text = ClueLens.LINGUIST.promptText.lowercase()
        // The positive "own script if not the English alphabet" directive is prose the read judges
        // ([[feedback-dont-unit-test-prompt-prose]]). The stable NEGATIVE invariant kept: the directive
        // must condition on a property, never LIST example scripts (principle #16, the crystallisation risk).
        for (example in listOf("kanji", "kana", "hiragana", "katakana", "cyrillic", "hebrew", "arabic", "hangul")) {
            assertTrue(
                example !in text,
                "Linguist prompt must not list example script \"$example\" — principle #16",
            )
        }
    }

    @Test
    fun `LINGUIST lens renders exact words and carries no pre-win leak rail S65`() {
        val text = ClueLens.LINGUIST.promptText.lowercase()
        // Functional invariant kept: render the EXACT words (the locating signal). The never-name-the-
        // language + English-gloss + place-name-sign guards are prose the read judges
        // ([[feedback-dont-unit-test-prompt-prose]]).
        assertTrue("exact words" in text, "Linguist must render the exact words (the locating signal)")
        // S65 stable NEGATIVE: the pre-win city/country leak rail stays LIFTED (clues are post-win now).
        assertFalse(
            "do not give away the city or country" in text,
            "Linguist must NOT carry the pre-win city/country leak rail (S65)",
        )
    }

    @Test
    fun `CLUE_VOICE carries no pre-win leak rail S65`() {
        // S66 — the brevity / no-retell / anti-pad WORDING is prose the read judges
        // ([[feedback-dont-unit-test-prompt-prose]]). The stable NEGATIVE invariant kept: the pre-win
        // "don't name the place" rail stays LIFTED (S65 — clues are post-win town-narrowers, naming is
        // the goal). Robust to phrasing so a reworded rail ("never name the town") is still caught.
        val sys = systemInstructionFor(Persona.CLUE_VOICE).lowercase()
        assertFalse(
            "do not name the city or country" in sys || "never name the town or country" in sys ||
                "don't name the town or country" in sys,
            "CLUE_VOICE must NOT carry the pre-win leak rail (S65 — post-win, naming is the goal)",
        )
    }

    @Test
    fun `CLUE_VOICE system instruction excludes opener-shaped directives`() {
        val sys = systemInstructionFor(Persona.CLUE_VOICE).lowercase()
        for (word in shapeWords) {
            assertTrue(!containsShapeWord(sys, word), "CLUE_VOICE must not contain shape word \"$word\"")
        }
        for (lengthTarget in listOf("150", "200", "280", "300", "350", "400", "700")) {
            assertTrue(
                lengthTarget !in sys,
                "CLUE_VOICE must not name an opener-scale length target \"$lengthTarget\"",
            )
        }
        assertTrue(
            "about the day" !in sys && "about today" !in sys,
            "CLUE_VOICE must not frame the task as writing about the day",
        )
    }

    @Test
    fun `CLUE_VOICE preserves the load-bearing conceit clause`() {
        // The really-goes conceit is THE load-bearing anti-reflex lever (S11.5 — reflex words return
        // without it), so it keeps a guard, but a ROBUST one: "really go" survives the person-swap
        // ("Pip really goes" → "You really go") so it doesn't false-fail on a reword
        // ([[feedback-dont-unit-test-prompt-prose]]).
        val sys = systemInstructionFor(Persona.CLUE_VOICE).lowercase()
        assertTrue("really go" in sys, "CLUE_VOICE must keep the really-goes conceit")
    }

    @Test
    fun `buildClueCellUserMessage frames place echoes menu ends with lens FORAGER no opener since S57`() {
        val opener = "Woke up near the chapel. It was cold when I stepped outside."
        val out = buildClueCellUserMessage("Mt Fuji (Kawaguchiko)", menu, opener, ClueLens.FORAGER)
        assertTrue(out.startsWith("Today you are in Mt Fuji (Kawaguchiko)."))
        assertTrue("Around you:" in out)
        assertTrue("- a small bakery" in out)
        assertTrue("- a tram stop" in out)
        // S57 — FORAGER/ARCHITECT no longer see the opener (it was a copy-temptation: the model lifted
        // opener items verbatim). They narrate only from the fresh deduped listings. Opener → LINGUIST only.
        assertTrue("Earlier you wrote:" !in out, "FORAGER must NOT carry the opener (S57 opener-drop)")
        assertTrue(opener !in out, "the opener must not appear for FORAGER (S57)")
        assertTrue(
            out.trimEnd().endsWith(ClueLens.FORAGER.promptText),
            "lens prompt must appear last so it's the model's most-recent instruction",
        )
    }

    @Test
    fun `buildClueCellUserMessage still supplies the opener to LINGUIST its real-sign source S57`() {
        // S57 — LINGUIST alone keeps the opener: it's the source of a real SEEN sign (S55). LINGUIST is
        // section-grounded (Talk), so it takes the grounding text, not the Around-you reserve.
        val opener = "Woke up near the chapel. A sign read GESCHLOSSEN when I stepped outside."
        val out = buildClueCellUserMessage(
            "Mt Fuji (Kawaguchiko)", menu, opener, ClueLens.LINGUIST,
            grounding = "Locals greet with a warm hello.",
        )
        assertTrue("Earlier you wrote:" in out, "LINGUIST must carry the opener")
        assertTrue(opener in out, "the opener must appear verbatim for LINGUIST")
        assertTrue(
            out.trimEnd().endsWith(ClueLens.LINGUIST.promptText),
            "lens prompt must appear last so it's the model's most-recent instruction",
        )
    }

    @Test
    fun `buildClueCellUserMessage keeps Around-you for reserve-grounded lenses`() {
        // S37: reserve-grounded lenses (FORAGER/ARCHITECT) see the Around-you reserve list.
        val opener = "Walked from the bakery to the tram stop."
        for (lens in CLUE_LENSES.filter { it.grounding == null }) {
            val out = buildClueCellUserMessage("Central London", menu, opener, lens)
            assertTrue("Around you:" in out, "${lens.displayName} must keep the Around-you reserve section")
            for (item in menu) {
                assertTrue("- $item" in out, "${lens.displayName} must echo menu item '$item' as a bullet")
            }
        }
    }

    @Test
    fun `buildClueCellUserMessage swaps reserve for the grounding section on grounded lenses`() {
        // S37: section-grounded lenses (TRANSIT/LINGUIST) get their section text (their material),
        // not the menu reserve (which would prime the listing reflex).
        val opener = "Walked from the bakery to the tram stop."
        for (lens in CLUE_LENSES.filter { it.grounding != null }) {
            val ground = "Distinctive local transport / language text."
            val out = buildClueCellUserMessage("Central London", menu, opener, lens, grounding = ground)
            assertTrue(lens.grounding!!.heading in out, "${lens.displayName} must show its grounding heading")
            assertTrue(ground in out, "${lens.displayName} must include the grounding section text")
            assertTrue("Around you:" !in out, "${lens.displayName} must NOT show the reserve list")
        }
    }

    @Test
    fun `buildClueCellUserMessage injects country steering for steered lenses only`() {
        // S51 — country steering (FORAGER/ARCHITECT): a "never print it" line so they prefer what's
        // distinctive to the country. LINGUIST/TRANSIT are not steered (steerByCountry == false).
        val opener = "Walked from the bakery to the tram stop."
        for (lens in CLUE_LENSES) {
            val ground = if (lens.grounding != null) "section text" else null
            val out = buildClueCellUserMessage("Nørrebro", menu, opener, lens, grounding = ground, country = "Denmark")
            if (lens.steerByCountry) {
                assertTrue("Steering only" in out, "${lens.displayName} must carry the steering line")
                assertTrue("Denmark" in out, "${lens.displayName} steering must name the country to the model")
            } else {
                assertTrue("Steering only" !in out, "${lens.displayName} must NOT be country-steered")
                assertTrue("Denmark" !in out, "un-steered ${lens.displayName} must not see the country")
            }
        }
        // FORAGER/ARCHITECT are the two steered lenses this pass.
        assertEquals(setOf(ClueLens.FORAGER, ClueLens.ARCHITECT), CLUE_LENSES.filter { it.steerByCountry }.toSet())
    }

    @Test
    fun `buildClueCellUserMessage omits country steering when country is null`() {
        val out = buildClueCellUserMessage("Nørrebro", menu, "opener", ClueLens.FORAGER, country = null)
        assertTrue("Steering only" !in out, "no steering line without a country")
    }

    @Test
    fun `buildClueCellUserMessage region-steers English-speaking places country-steers others`() {
        // S51 lever-2b — steerByRegion swaps the country steer for a "this place/region" steer, because
        // the country is too diffuse a unit for English-speaking places (Pad Thai in Australia).
        val ctry = buildClueCellUserMessage("Baltimore", menu, "op", ClueLens.FORAGER, country = "United States")
        val region = buildClueCellUserMessage("Baltimore", menu, "op", ClueLens.FORAGER, country = "United States", steerByRegion = true)
        assertTrue("distinctive to United States" in ctry, "country steer uses the country as the unit")
        assertTrue("PARTICULAR PLACE" in region, "region steer points at the place/region")
        assertTrue("distinctive to United States" !in region, "region steer must not use the country as the unit")
        // un-steered lenses get no steering line regardless of steerByRegion
        val ling = buildClueCellUserMessage("Baltimore", menu, "op", ClueLens.LINGUIST, grounding = "x", country = "United States", steerByRegion = true)
        assertTrue("Steering only" !in ling, "LINGUIST is never steered")
    }

    @Test
    fun `buildClueCellUserMessage requires grounding text for a grounded lens`() {
        val ex = kotlin.runCatching {
            buildClueCellUserMessage("Central London", menu, "opener", ClueLens.TRANSIT, grounding = null)
        }.exceptionOrNull()
        assertTrue(ex is IllegalArgumentException, "grounded lens without grounding text must throw")
    }

    // ---- Session 12.5 continuation — two-stage opener (planner + writer) ----

    @Test
    fun `OPENER_PLANNER system instruction names the load-bearing output-format directive`() {
        val sys = systemInstructionFor(Persona.OPENER_PLANNER).lowercase()
        assertTrue("one per line" in sys, "OPENER_PLANNER must direct one-per-line output")
        assertTrue(
            "exactly as they appear" in sys,
            "OPENER_PLANNER must direct verbatim copy from the menu (anti-paraphrase)",
        )
        assertTrue(
            "no introduction" in sys && ("no commentary" in sys || "no explanation" in sys),
            "OPENER_PLANNER must suppress preamble",
        )
    }

    @Test
    fun `OPENER_PLANNER system instruction does not carry writer voice or conceit`() {
        val sys = systemInstructionFor(Persona.OPENER_PLANNER)
        assertTrue(
            "Pip really goes" !in sys,
            "OPENER_PLANNER must NOT carry the writer's conceit clause",
        )
        assertTrue(
            "plain-spoken" !in sys && "lived-in" !in sys,
            "OPENER_PLANNER must NOT carry the writer's voice register",
        )
    }

    @Test
    fun `buildOpenerPlanUserMessage frames place echoes menu names the flexible-count directive`() {
        val out = buildOpenerPlanUserMessage("Central London", menu)
        assertTrue(out.startsWith("Today you are in Central London."))
        assertTrue("Around you:" in out)
        assertTrue("- a small bakery" in out)
        assertTrue("- a tram stop" in out)
        // Session 28 (lever E) — flexible count, not a fixed 3-5 range.
        assertTrue("make a real day out" in out, "planner must direct a flexible 'what makes a real day' pick count")
        assertTrue("3 to 5" !in out, "planner must NOT pin a fixed 3-5 range any more")
    }

    @Test
    fun `buildOpenerPlanUserMessage carries the realism + reserve + match-to-material clauses`() {
        val out = buildOpenerPlanUserMessage("Central London", menu).lowercase()
        assertTrue("two meals in a row" in out, "planner must call out two-meals-in-a-row as unrealistic")
        assertTrue("visit a place twice" in out, "planner must call out visit-a-place-twice as unrealistic")
        assertTrue("another day" in out, "planner must name the reserve idea (leave the rest for another day)")
        assertTrue(
            "quiet place is a short day" in out,
            "planner must tie pick count to material (quiet → short, busy → fuller)",
        )
    }

    @Test
    fun `buildOpenerPlanUserMessage directs verbatim list output`() {
        val out = buildOpenerPlanUserMessage("Central London", menu).lowercase()
        assertTrue("one per line" in out, "planner user message must direct one-per-line output")
        assertTrue("exactly as they appear" in out, "planner user message must direct verbatim copy from menu")
    }

    @Test
    fun `buildOpenerWriteUserMessage frames place and lists picked items`() {
        val picks = listOf("a chapel", "a sake brewery", "Hoto Fudo")
        val out = buildOpenerWriteUserMessage("Mt Fuji (Kawaguchiko)", picks)
        assertTrue(out.startsWith("Today you are in Mt Fuji (Kawaguchiko)."))
        assertTrue(
            "Today you visited:" in out,
            "writer must frame the picks as already-decided ('Today you visited:')",
        )
        for (item in picks) {
            assertTrue("- $item" in out, "writer must echo picked item '$item'")
        }
    }

    @Test
    fun `buildOpenerWriteUserMessage writes natural length by default and pins a band when given one`() {
        // Session 28 (lever E) — default = no hard word target; length follows the material.
        val flexible = buildOpenerWriteUserMessage("Central London", listOf("a pub", "a museum", "a park"))
        assertTrue("natural length" in flexible, "default writer must direct a natural, material-led length")
        assertTrue("150–280" !in flexible, "default writer must NOT pin the old 150–280 band")
        // An explicit band still pins a worded count (the long-form comparison runs).
        val banded = buildOpenerWriteUserMessage("Central London", listOf("a pub", "a museum"), lengthBand = "350–500")
        assertTrue("350–500 words" in banded, "an explicit band must still name a worded word target")
    }

    @Test
    fun `buildOpenerWriteUserMessage v3 drops the heavy menu-grounding closing`() {
        val out = buildOpenerWriteUserMessage("Central London", listOf("a pub", "a museum"))
        assertTrue(
            "do not invent" !in out,
            "writer v3 must NOT carry the heavy 'do not invent' closing — the structural pre-trim is the constraint",
        )
    }

    @Test
    fun `buildOpenerWriteUserMessage gives the model permission to invent locale-fitting transit`() {
        val out = buildOpenerWriteUserMessage("Central London", listOf("a pub", "a museum"))
        val lower = out.lowercase()
        assertTrue(
            "the way pip moves between them" in lower || "way pip moves" in lower,
            "writer must license narration of how Pip moves between places",
        )
        assertTrue(
            "pip travels the way the place suggests" in lower || "the way the place suggests" in lower,
            "writer must tie transit choice to the locale (without listing examples)",
        )
        for (example in listOf("vaporetto", "gondola", "tube line", "tube", "taxi", "tram")) {
            assertTrue(
                example !in lower,
                "writer must not list example transport \"$example\" — example lists crystallise as fixed vocabulary",
            )
        }
    }

    @Test
    fun `parsePlannerPicks extracts exact-match lines in order`() {
        val menuLines = listOf("a small bakery", "a tram stop", "a quiet park")
        val planText = """
            a small bakery
            a tram stop
            a quiet park
        """.trimIndent()
        assertEquals(menuLines, parsePlannerPicks(planText, menuLines))
    }

    @Test
    fun `parsePlannerPicks strips leading bullet and number prefixes`() {
        val menuLines = listOf("a small bakery", "a tram stop", "a quiet park")
        val planText = """
            1. a small bakery
            - a tram stop
            * a quiet park
        """.trimIndent()
        assertEquals(menuLines, parsePlannerPicks(planText, menuLines))
    }

    @Test
    fun `parsePlannerPicks matches by substring when the model adds trailing commentary`() {
        val menuLines = listOf("a small bakery", "a tram stop")
        val planText = """
            a small bakery — for breakfast
            a tram stop (near the corner)
        """.trimIndent()
        assertEquals(menuLines, parsePlannerPicks(planText, menuLines))
    }

    @Test
    fun `parsePlannerPicks drops lines that match nothing`() {
        val menuLines = listOf("a small bakery", "a tram stop")
        val planText = """
            a small bakery
            the post office
            a tram stop
        """.trimIndent()
        assertEquals(menuLines, parsePlannerPicks(planText, menuLines))
    }

    @Test
    fun `parsePlannerPicks deduplicates when the model repeats an item`() {
        val menuLines = listOf("a small bakery", "a tram stop")
        val planText = """
            a small bakery
            a small bakery (for lunch)
            a tram stop
        """.trimIndent()
        assertEquals(menuLines, parsePlannerPicks(planText, menuLines))
    }

    @Test
    fun `parsePlannerPicks matches by abbreviation when the model strips suffixes`() {
        val menuLines = listOf(
            "Dung Gate, an attraction worth a stop",
            "a viewpoint just up the way",
            "the ruins of Cardo",
            "restaurant, Rimon",
            "café, Menorah",
        )
        val planText = """
            Dung Gate
            restaurant, Rimon
            viewpoint
            ruins of Cardo
        """.trimIndent()
        assertEquals(
            listOf(
                "Dung Gate, an attraction worth a stop",
                "restaurant, Rimon",
                "a viewpoint just up the way",
                "the ruins of Cardo",
            ),
            parsePlannerPicks(planText, menuLines),
        )
    }

    @Test
    fun `parsePlannerPicks picks the unique generic when both generic and suffixed exist`() {
        val menuLines = listOf(
            "a chapel",
            "chapel, Apostle Peter's Prison",
            "chapel, Small Kotel",
            "a notable tree",
        )
        val planText = """
            chapel
            notable tree
        """.trimIndent()
        assertEquals(listOf("a chapel", "a notable tree"), parsePlannerPicks(planText, menuLines))
    }

    @Test
    fun `parsePlannerPicks drops ambiguous abbreviation when no generic anchor exists`() {
        val menuLines = listOf(
            "chapel, Apostle Peter's Prison",
            "chapel, Mohammed Al-Fateh Mosque",
            "chapel, Small Kotel",
            "a notable tree",
        )
        val planText = """
            chapel
            notable tree
        """.trimIndent()
        assertEquals(listOf("a notable tree"), parsePlannerPicks(planText, menuLines))
    }

    @Test
    fun `parsePlannerPicks strips leading articles on both sides`() {
        val menuLines = listOf("the ruins of Cardo", "an old archaeological site")
        val planText = """
            ruins of Cardo
            old archaeological site
        """.trimIndent()
        assertEquals(menuLines, parsePlannerPicks(planText, menuLines))
    }

    @Test
    fun `parsePlannerPicks ignores blank lines and preamble`() {
        val menuLines = listOf("a small bakery", "a tram stop")
        val planText = """
            Here are the items I picked:

            a small bakery
            a tram stop
        """.trimIndent()
        assertEquals(menuLines, parsePlannerPicks(planText, menuLines))
    }

    // ---- Session 12.6 — lens viability gate ----

    @Test
    fun `LENS_VIABILITY_GATE system instruction is minimal and yes-no only`() {
        val sys = systemInstructionFor(Persona.LENS_VIABILITY_GATE)
        assertTrue(
            "yes" in sys && "no" in sys,
            "LENS_VIABILITY_GATE must name `yes` and `no` as the allowed answers",
        )
        assertTrue(
            "No introduction" in sys || "no introduction" in sys.lowercase(),
            "LENS_VIABILITY_GATE must suppress preamble",
        )
        assertTrue(
            "Pip really goes" !in sys,
            "LENS_VIABILITY_GATE must NOT carry the writer's conceit clause",
        )
        assertTrue(
            "plain-spoken" !in sys && "lived-in" !in sys,
            "LENS_VIABILITY_GATE must NOT carry the writer's voice register",
        )
        val lower = sys.lowercase()
        for (word in shapeWords) {
            assertTrue(
                !containsShapeWord(lower, word),
                "LENS_VIABILITY_GATE must not contain shape word \"$word\"",
            )
        }
    }

    @Test
    fun `model-gated lenses have a question and grounded lenses are data-fired not judged S37 S46 S53`() {
        // FORAGER is the sole remaining model-gated lens (reserve affinity — reliable model
        // world-knowledge). TRANSIT (S37), LINGUIST (S46) and now ARCHITECT (S53) are NOT gated: a
        // gate asked the model to JUDGE from recall (which transit is iconic / whether the place is
        // non-English / whether there's a building), which it can't reliably do and which gated out
        // the wins (S53: Amsterdam's Beurs van Berlage / Nationaal Monument / Zuiderkerk all
        // rejected). Instead they fire wherever their section/data exists and the model NARRATES from
        // it (Get-around text / the written language / the buildings channel).
        val q = checkNotNull(ClueLens.FORAGER.viabilityQuestion) { "Forager must have a viabilityQuestion" }
        assertTrue(q.endsWith("?"), "Forager viabilityQuestion must end in a question mark, got: $q")
        assertEquals(null, ClueLens.TRANSIT.viabilityQuestion, "TRANSIT is data-fired (grounded), not model-gated")
        assertEquals(ClueGrounding.GET_AROUND, ClueLens.TRANSIT.grounding, "TRANSIT fires from the Get-around section")
        // S46 — LINGUIST is now data-fired on the written language, replacing the S37 recall gate.
        assertEquals(null, ClueLens.LINGUIST.viabilityQuestion, "LINGUIST is data-fired (grounded), not model-gated (S46)")
        assertEquals(ClueGrounding.LANGUAGE, ClueLens.LINGUIST.grounding, "LINGUIST fires from the written language")
        // S53 — ARCHITECT is data-fired on the buildings channel (the runner skips it when empty),
        // no longer model-gated (the S37 TRANSIT ungate precedent applied).
        assertEquals(null, ClueLens.ARCHITECT.viabilityQuestion, "ARCHITECT is data-fired on the buildings channel, not model-gated (S53)")
    }

    @Test
    fun `buildLensViabilityUserMessage frames place echoes menu supplies opener ends with question`() {
        val opener = "Walked from the chapel to the lake."
        val out = buildLensViabilityUserMessage("Mt Fuji (Kawaguchiko)", menu, opener, ClueLens.FORAGER)
        assertTrue(out.startsWith("Today you are in Mt Fuji (Kawaguchiko)."))
        assertTrue("Around you:" in out)
        assertTrue("- a small bakery" in out)
        assertTrue("- a tram stop" in out)
        assertTrue("Earlier you wrote:" in out)
        assertTrue(opener in out)
        assertTrue(
            ClueLens.FORAGER.viabilityQuestion!! in out,
            "viability builder must include the lens's question text",
        )
        assertTrue(
            out.trimEnd().endsWith("Reply only `yes` or `no`."),
            "viability builder must close with the yes/no enforcement directive",
        )
    }

    @Test
    fun `parseYesNo accepts a clean yes`() {
        assertTrue(parseYesNo("yes"))
        assertTrue(parseYesNo("Yes"))
        assertTrue(parseYesNo("YES"))
        assertTrue(parseYesNo("  yes  "))
        assertTrue(parseYesNo("yes\n"))
    }

    @Test
    fun `parseYesNo accepts yes with trailing punctuation or commentary`() {
        assertTrue(parseYesNo("yes."))
        assertTrue(parseYesNo("yes,"))
        assertTrue(parseYesNo("yes - there is a bakery"))
        assertTrue(parseYesNo("yes — Pip walked past one"))
        assertTrue(parseYesNo("Yes, there's a small bakery on the corner."))
    }

    @Test
    fun `parseYesNo rejects no and rejects ambiguous answers`() {
        assertFalse(parseYesNo("no"))
        assertFalse(parseYesNo("No."))
        assertFalse(parseYesNo("it depends"))
        assertFalse(parseYesNo("not really"))
        assertFalse(parseYesNo("maybe"))
        assertFalse(parseYesNo("perhaps"))
    }

    @Test
    fun `parseYesNo rejects preamble + yes`() {
        assertFalse(parseYesNo("Let me think - yes"))
        assertFalse(parseYesNo("Looking at the list, yes."))
        assertFalse(parseYesNo("Hmm, yes."))
    }

    @Test
    fun `parseYesNo rejects empty and blank responses`() {
        assertFalse(parseYesNo(""))
        assertFalse(parseYesNo(" "))
        assertFalse(parseYesNo("\n\n"))
        assertFalse(parseYesNo("  \n  \t  "))
    }

    // ---- Session 29 — appetite × form ----

    @Test
    fun `GUESS_OPENER_STANCE keeps the load-bearing conceit and air-suppression`() {
        // The stance rewrite must not drop what GUESS_OPENER earned: the really-goes conceit +
        // banned list (Session 11.5 — reflexes reappear without it), the air/atmosphere
        // suppression (Probe 4, 70%→6%), and the end-on-specific close.
        val sys = systemInstructionFor(Persona.GUESS_OPENER_STANCE)
        assertTrue("Pip really goes" in sys, "stance must keep the really-goes conceit")
        assertTrue("\"imagined\"" in sys, "stance must keep the banned-conceit list")
        assertTrue(
            "Do not describe the air or the atmosphere" in sys,
            "stance must keep the air/atmosphere suppression",
        )
        assertTrue("not a summary of the day" in sys, "stance must keep the end-on-specific close")
    }

    @Test
    fun `GUESS_OPENER_STANCE carries the anti-tour-log stance and reflex suppressions`() {
        val sys = systemInstructionFor(Persona.GUESS_OPENER_STANCE)
        val lower = sys.lowercase()
        // The anti-tour-log core: lead with the bit worth telling, don't walk the day flatly.
        assertTrue("lead with the part that was worth the trip" in lower, "stance must direct lead-with-the-bit")
        assertTrue("flatly place by place" in lower, "stance must suppress the flat place-by-place tour")
        // The passive-observer reflex (S28): active verbs, not looked-at/watched/stood-near.
        assertTrue("verbs of doing" in lower, "stance must direct active verbs of doing")
        assertTrue(
            "looked at, watched, or stood near" in lower,
            "stance must name the passive-observer reflex it suppresses",
        )
        // The inland-tide confabulation (S28, #10 direct suppression).
        assertTrue(
            "do not reach for the sea, a tide, or water" in lower,
            "stance must suppress the inland-tide confabulation",
        )
    }

    @Test
    fun `GUESS_OPENER_STANCE suppresses wrong-place landmark bleed S31 lever 1`() {
        // Session 31 (lever 1) — the writer reaches into parametric knowledge for a famous landmark
        // NOT in the picks (Fez → Marrakech's Djemaa el-Fna; Salvador → Charleston's Battery). A
        // positive stay-on-the-picks directive (#16), same family as the inland-tide suppression.
        val lower = systemInstructionFor(Persona.GUESS_OPENER_STANCE).lowercase()
        assertTrue(
            "the places you actually went today and what is genuinely there" in lower,
            "stance must direct Pip to stay on the picked places",
        )
        assertTrue(
            "do not name a famous landmark" in lower && "you did not actually go to" in lower,
            "stance must forbid naming a famous landmark that isn't in the picks (S31 lever 1)",
        )
    }

    // Session 31 lever 2 (gesture tic) — the light nudge was TRIED and REVERTED (it didn't move the
    // tic: UK 59% vs S30's 50%, within noise → model-deep E2B floor). No live directive to assert;
    // the finding is logged in the dev log + the GUESS_OPENER_STANCE comment.

    @Test
    fun `GUESS_OPENER_STANCE contains no shape word and does not headline the guess game`() {
        val sys = systemInstructionFor(Persona.GUESS_OPENER_STANCE).lowercase()
        for (word in shapeWords) {
            assertTrue(!containsShapeWord(sys, word), "stance must not contain shape word \"$word\"")
        }
        for (phrase in listOf("guess", "figure out", "where i went", "where i am")) {
            assertTrue(phrase !in sys, "stance must not headline the guess game — found \"$phrase\"")
        }
    }

    @Test
    fun `Appetite crew is the starter 5 each a distinct non-blank want`() {
        val crew = Appetite.values().toList()
        assertEquals(5, crew.size, "starter crew is 5 (Drifter + mood deferred)")
        assertEquals(crew, OPENER_ROTATION_APPETITES, "rotation list mirrors the enum")
        for (a in crew) {
            assertTrue(a.want.isNotBlank(), "${a.displayName} must have a non-blank want")
            // A want is an attention-domain noun phrase, not a tone instruction (the discipline).
            for (toneWord in listOf("voice", "tone", "warm", "wry", "cheerful", "melancholy")) {
                assertFalse(
                    Regex("\\b${Regex.escape(toneWord)}\\b").containsMatchIn(a.want.lowercase()),
                    "${a.displayName} want must be an appetite, not a tone — found \"$toneWord\"",
                )
            }
        }
        val wants = crew.map { it.want }
        assertEquals(wants.size, wants.toSet().size, "every appetite's want is distinct")
    }

    @Test
    fun `buildOpenerWriteUserMessage injects the appetite foregrounding block when given one`() {
        val picks = listOf("a slate quarry", "a mountain railway")
        val out = buildOpenerWriteUserMessage("Snowdonia", picks, appetite = Appetite.FORAGER)
        assertTrue("drawn to ${Appetite.FORAGER.want}" in out, "writer must inject today's appetite want")
        assertTrue("dwell on" in out, "writer must direct appetite-led foregrounding")
        // Baseline (no appetite) must NOT carry the foregrounding block — keeps the A/B anchor clean.
        val baseline = buildOpenerWriteUserMessage("Snowdonia", picks)
        assertTrue("drawn to" !in baseline, "baseline writer must not carry an appetite block")
    }

    @Test
    fun `buildOpenerPlanUserMessage injects the appetite pick-bias when given one`() {
        val out = buildOpenerPlanUserMessage("Snowdonia", menu, appetite = Appetite.TALKER)
        assertTrue("drawn to ${Appetite.TALKER.want}" in out, "planner must inject today's appetite want")
        assertTrue(
            "still pick a real, varied day" in out,
            "planner appetite-bias must keep the varied-day caveat (no single-kind collapse)",
        )
        // Baseline (no appetite) must NOT carry the bias — keeps the S28 planner intact.
        val baseline = buildOpenerPlanUserMessage("Snowdonia", menu)
        assertTrue("drawn to" !in baseline, "baseline planner must not carry an appetite bias")
        // The verbatim-output directive must still close the message after the injected bias.
        assertTrue(out.trimEnd().endsWith("just the items."), "planner must still end on the output directive")
    }

    @Test
    fun `opener form set drops THROUGH_THREAD and tidies REVERSE_CHRONO`() {
        assertTrue("THROUGH_THREAD" !in OPENER_FORM_SHAPES, "THROUGH_THREAD dropped (≈ CHRONO, S28)")
        assertEquals(
            listOf("CHRONO", "NOTEBOOK", "SNAPSHOTS", "REVERSE_CHRONO"),
            OPENER_ROTATION_FORMS,
            "S29 form set: the three story registers + the tidied reverse",
        )
        val reverse = OPENER_FORM_SHAPES.getValue("REVERSE_CHRONO")
        assertTrue(
            "do not start again from the morning" in reverse,
            "REVERSE_CHRONO must carry the anti-double-start clause (S28 double 'the morning started…')",
        )
        // Session 30 (handover lever B) — the S29 tidy didn't stop the redundant "I started the day
        // by…" recap tail; the explicit stop-on-the-first-thing + no-recap clause forbids it.
        assertTrue(
            "recaps the day" in reverse && "restates how the morning began" in reverse,
            "REVERSE_CHRONO must forbid the closing recap/restart tail (S30 lever B)",
        )
        // Session 31 (lever 3) — the S30 fix was partial (Fez j2 still recapped). One more tightening:
        // the first thing is the FINAL sentence, end there, no sentence after it.
        assertTrue(
            "end there with no sentence after it" in reverse,
            "REVERSE_CHRONO must pin the first thing as the final sentence (S31 lever 3)",
        )
    }

    @Test
    fun `GUESS_OPENER_STANCE carries the show-don't-tell pull-tic suppression S30 lever C`() {
        // Session 30 (handover lever C) — the stance over-narrated Pip's motive ("the whole day was
        // about…", "the pull was always toward…", "that's what I chased."). The show-don't-tell line
        // keeps lead-with-the-bit but forbids naming the thesis.
        val lower = systemInstructionFor(Persona.GUESS_OPENER_STANCE).lowercase()
        assertTrue("let the pull show" in lower, "stance must direct the pull to SHOW, not be named")
        assertTrue(
            "chased" in lower && "the pull comes through" in lower,
            "stance must forbid telling the reader what the day was 'about' / what was 'chased'",
        )
    }

    // ── Session 39 — style-lever spike (Lever A / Lever B) ────────────────────────────────────────

    @Test
    fun `style levers off leave the S38 appetite-form message byte-identical clean A-B baseline`() {
        // The whole A/B rests on ② appetite×form being unchanged when the levers are off.
        val baseline = buildOpenerWriteUserMessage("York", menu, form = "CHRONO", appetite = Appetite.FORAGER)
        val leversOff = buildOpenerWriteUserMessage(
            "York", menu, form = "CHRONO", appetite = Appetite.FORAGER, doingLed = false, tense = null, person = null,
        )
        assertEquals(baseline, leversOff, "levers off must not alter the baseline writer message")
        assertFalse(
            OPENER_DOING_LED_DIRECTIVE.take(30) in baseline,
            "the doing-led block must NOT appear in the baseline",
        )
    }

    @Test
    fun `Lever A injects the opening-line disruption + doing-led block`() {
        val msg = buildOpenerWriteUserMessage("York", menu, form = "CHRONO", appetite = Appetite.FORAGER, doingLed = true)
        assertTrue(OPENER_DOING_LED_DIRECTIVE in msg, "doingLed=true must inject the Lever-A block")
        assertTrue(
            "Do not begin by arriving or walking" in msg,
            "Lever A must forbid opening on movement (the new contribution over the stance)",
        )
    }

    @Test
    fun `Lever B appends the per-cell tense and person voice instructions`() {
        OpenerTense.values().forEach { tense ->
            OpenerPerson.values().forEach { person ->
                val msg = buildOpenerWriteUserMessage(
                    "York", menu, form = "CHRONO", appetite = Appetite.FORAGER, doingLed = true,
                    tense = tense, person = person,
                )
                assertTrue(tense.instruction in msg, "tense ${tense.displayName} instruction must be appended")
                assertTrue(person.instruction in msg, "person ${person.displayName} instruction must be appended")
            }
        }
    }

    @Test
    fun `tense axis is past-and-present only no future — Pip already went`() {
        assertEquals(setOf("past", "present"), OPENER_ROTATION_TENSES.map { it.displayName }.toSet())
    }

    @Test
    fun `person axis is first and third only S39 dropped second — it breaks the guess mechanic`() {
        assertEquals(listOf("first", "third"), OPENER_ROTATION_PERSONS.map { it.displayName })
    }

    @Test
    fun `present-tense directive keeps a concrete verb-form example S39 load-bearing for obedience`() {
        // Removing "climb not climbed" dropped present obedience 7/11 → 2/16. Restored, person-neutral.
        assertTrue("climbed" in OpenerTense.PRESENT.instruction, "present directive must contrast the past verb form")
    }

    // ---- Session 41 — constrained live Q&A (docs/plans/live-qa-constrained-spike.md) ----

    @Test
    fun `isLocationQuestion catches free-form location phrasings`() {
        for (q in listOf("where are you?", "Whereabouts is this", "what's the name of this place", "which region")) {
            assertTrue(isLocationQuestion(q), "must catch: \"$q\"")
        }
        for (q in listOf("what did you eat?", "was it cold?", "did you see anyone")) {
            assertFalse(isLocationQuestion(q), "must not catch: \"$q\"")
        }
    }

    @Test
    fun `QA gate and answer messages both frame the full material and the question`() {
        val gate = buildQaGateUserMessage(
            placeLabel = "somewhere",
            material = listOf("a slate-roofed chapel", "a harbour market"),
            getAround = "narrow-gauge steam railway",
            openerText = "Earlier prose.",
            question = "What did you eat today?",
        )
        val answer = buildQaAnswerUserMessage(
            placeLabel = "somewhere",
            material = listOf("a slate-roofed chapel", "a harbour market"),
            getAround = "narrow-gauge steam railway",
            openerText = "Earlier prose.",
            question = "What did you eat today?",
        )
        for (msg in listOf(gate, answer)) {
            assertTrue("a slate-roofed chapel" in msg, "material must be framed")
            assertTrue("narrow-gauge steam railway" in msg, "get-around enrichment must be framed")
            assertTrue("Earlier prose." in msg, "opener prose must be framed")
            assertTrue("What did you eat today?" in msg, "the user question must be present")
        }
        // Only the gate asks for a yes/no verdict; the answer stage does not.
        assertTrue("yes" in gate && "no" in gate, "gate must ask for yes/no")
        assertFalse("`yes`" in answer, "answer message must not ask for a yes/no verdict")
    }

    @Test
    fun `QA gate persona is a minimal yes-no judge QA voice forbids inventing and naming the place`() {
        val gate = systemInstructionFor(Persona.QA_GATE).lowercase()
        assertTrue("yes" in gate && "no" in gate, "gate persona must instruct a yes/no reply")

        val voice = systemInstructionFor(Persona.QA_VOICE).lowercase()
        assertTrue("do not name the city or country" in voice, "answer voice must forbid naming the location")
        assertTrue("only what was actually around you" in voice, "answer voice must ground on the material")
        // S41 run-3 light-touch nudge: shrug plainly + don't dodge to a landmark recap.
        assertTrue("in one short sentence" in voice, "answer voice must instruct a clean one-line shrug")
        assertTrue("don't list off other places" in voice, "answer voice must forbid the landmark-recap dodge")
    }

}
