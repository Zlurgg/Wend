package uk.co.zlurgg.harness

import uk.co.zlurgg.platform.foldDiacritics

/**
 * The LEAK POLICY — what counts as Pip giving the answer away.
 *
 * S80: extracted from `ClueCellScorer`/`Scorer` when the E2B clue-scoring stack was deleted. The
 * re-base plan lists the leak *policy* as portable core — it belongs to the GAME, not to whichever
 * model is narrating ([[feedback-subtract-dont-port-for-new-model]]) — so it survives while the
 * novelty / distinctiveness / picker metrics around it did not. Track-B moves this to `commonMain`.
 *
 * The definition is player-relative ([[feedback-answer-leak-definition]]): the ONLY leak is Pip
 * bare-naming the place in his own voice. A famous landmark, or a handed venue name that happens to
 * embed the town, is a CLUE — recognising it is the game. The enemy is mush, not names.
 *
 * S81 Phase 2 — re-based on the host harness's structural fix. See [forbiddenPhrases] and
 * [detectLeak] below.
 */

/** How many times the anchor's own tokens appear. Mild — one mention may function as a clue. */
enum class Leak4a { NONE, ONCE, MULTIPLE }

internal fun detectAnchorLeak(response: String, anchorLabel: String): Leak4a {
    val lower = response.lowercase()
    val tokens = anchorTokens(anchorLabel)
    val count = tokens.sumOf { token ->
        if (token.length < 3) 0 else countOccurrences(lower, token.lowercase())
    }
    return when {
        count == 0 -> Leak4a.NONE
        count == 1 -> Leak4a.ONCE
        else -> Leak4a.MULTIPLE
    }
}

internal fun anchorTokens(anchorLabel: String): List<String> {
    val parens = Regex("\\(([^)]+)\\)").findAll(anchorLabel).map { it.groupValues[1].trim() }.toList()
    val outsideParens = anchorLabel.replace(Regex("\\([^)]+\\)"), "").trim()
    val structural = setOf("of", "the", "and", "city", "old", "new")
    val tokens = mutableListOf<String>()
    if (outsideParens.isNotBlank()) tokens.add(outsideParens)
    outsideParens.split(Regex("\\s+"))
        .filter { it.length >= 4 && it.lowercase() !in structural }
        .forEach { tokens.add(it) }
    tokens.addAll(parens)
    return tokens.distinct()
}

internal fun countOccurrences(haystack: String, needle: String): Int {
    if (needle.isEmpty()) return 0
    var count = 0
    var idx = 0
    while (true) {
        val found = haystack.indexOf(needle, idx)
        if (found < 0) break
        count += 1
        idx = found + needle.length
    }
    return count
}

/**
 * S81 — the terms Pip must not introduce in his own voice, assembled from DATA, never hardcoded.
 *
 * The anchor label contributes its own **phrases**, not its tokens. Tokenising split "Norfolk Island"
 * into {Norfolk, Island}, so Pip writing "the island" about an island scored as a leak; likewise
 * "Cape" for Cape Canaveral and the literal strings "(North" / "Carolina)" for
 * "Wilmington (North Carolina)". A leak is bare-naming the PLACE, so match the name. The split is
 * structural rather than a curated list of generic nouns to ignore
 * ([[feedback-ai-driven-choices]]): **slashes and commas separate Wikivoyage title parts and
 * parentheses hold its disambiguator**, so each becomes its own phrase, while single-word segments
 * (Igls, Roppongi, Algiers) still stand whole — which is what S71 wanted.
 *
 * Accepted by design: a phrase that genuinely appears in the place's own material (a "Norfolk Island
 * pine", the "Great Algiers Fire") still flags. It IS the name; it is a heavy clue we accept rather
 * than mangle to mush.
 *
 * From [ctx] come the country, its P1549 demonyms, the official language name, and the town's P1705
 * native label — the last of which is the only term here a Latin-token scan could never catch.
 */
fun forbiddenPhrases(anchorLabel: String, ctx: PlaceContext): List<String> {
    val out = mutableListOf<String>()
    out += anchorOwnNames(anchorLabel)
    // S124 — **the REGION, which this rail has never had.** The clue's rail forbids every rung name
    // at or below (`forbiddenAtOrBelow`); this one had the town and the country and nothing between
    // them, so 8 of 142 corpus games with a region rung named it in the opener with the scan reading
    // clean. See [PlaceContext.adminParents] for the measurement and for why it cannot cause mush.
    //
    // Before the country deliberately: [detectLeak] reports in list order, and the severity order the
    // repo ranks on is town > region > country (S121), so a reader sees the worse term first.
    out += ctx.adminParents
    ctx.country?.let { out += it }
    out += ctx.demonyms
    ctx.language?.let { out += it }
    // S100 — and every OTHER official language that is unique to this country. `language` used to be
    // the first P37 statement and is now the most-shared one, so the values it passes over are real
    // terms rather than a theoretical case: Brazil's *Brazilian Sign Language* was what the opener
    // was steered with until this session, and it names Brazil as squarely as the demonym does.
    out += ctx.otherLanguages
    ctx.nativeLabel?.let { out += it }
    return out.filter { it.length >= 3 }.distinctBy { it.lowercase() }
}

/**
 * S116 — **the anchor's own names**: the parts of its label, and nothing else.
 *
 * Split out of [forbiddenPhrases] so the answer town's name has ONE definition. It is the subset the
 * menu filter ([withoutAnchorNamedItems]) polices, and it must be the same strings the output scan
 * looks for — a filter built on its own private split is how a rail acquires a second matching rule
 * and two answers to one policy question (S81/S101/S102, three times now).
 *
 * The country, demonyms and languages [forbiddenPhrases] adds are deliberately NOT here. Those are a
 * different rung's answer and a different accepted cost; stripping *Chinese* from a listing called
 * "Chinese Garden" would be a content edit wearing a rail's clothes.
 */
fun anchorOwnNames(anchorLabel: String): List<String> =
    anchorLabel.split("/", ",", "(", ")")
        .map { it.trim() }
        .filter { it.length >= 3 }
        .distinctBy { it.lowercase() }

/**
 * S116 — **the menu with the answer's own name taken out of it. OFF ON EVERY SHIPPING PATH.**
 *
 * ## Status: this is an EXPERIMENT AXIS, not a rail
 *
 * S116 built this and wired it into the fetcher unconditionally. **S117 reverted that** (`b567200`):
 * it is against a standing user preference — [[feedback-answer-leak-definition]] says never propose
 * menu filtering or name-stripping, restated at the S116 close as *"I'd rather it have leaks and
 * sometimes games are just easy, than they just become mush."*
 *
 * It survives only behind [uk.co.zlurgg.game.ArmRails.menuFilter], **default `false`**, so the
 * revert can be READ rather than merely asserted — the S116 baselines were all taken with it ON, and
 * comparing them to anything needs the OFF side run against the same places. If you are reading this
 * because you are about to turn it on for a real game: don't. Read `ArmRails.menuFilter` first.
 *
 * ## The defect it was built for — real, and NOT evidence it is the fix
 *
 * Measured over 216 recorded games (3,475 fed menu items): the anchor's name appears in **10.7% of
 * item NAMES (61% of games)** and **19.2% of item DESCRIPTIONS (80% of games)** — **26.1% of fed
 * items somewhere**. The opener then prints the answer town's name in **24% of games**, and
 * [detectLeak] reports `leaked: []` on every one of them, correctly: it strips handed names before
 * scanning, on the S81 policy that naming a handed stop is accepted and unpreventable. That policy
 * assumed a handed name does not CONTAIN the answer, and that DETECTION fact still stands: the scan
 * reports clean while the answer is on screen. What does not stand is S106's ⇒ *the fix belongs in
 * SELECTION*, which is the line that licensed this and is struck out in CLAUDE.md as of S117.
 *
 * Nothing on the listing path redacted anything before it: [redactForbidden] was wired only into
 * [UpperRung], and [redactKnownPlace] only into a pin's description, never a label. **And S117's
 * trace says this was aimed at the wrong half anyway** — on the S116 Tromsø game every leaked term
 * was handed over verbatim as the COUNTRY and the DEMONYM (`Norway`, `Norwegian`, `Troms`), which
 * [anchorOwnNames] deliberately excludes. A filter this narrow could not have caught it.
 *
 * ## Why the two fields are treated DIFFERENTLY
 *
 * **A description is prose and gets excised.** That is exactly [redactForbidden]'s job and it already
 * carries S102/S103's residue handling — the orphaned punctuation and the stranded `'s`.
 *
 * **A name is dropped, not excised**, and the simulation is why: run over the corpus, excision turns
 * `Køge Market` into `Market`, `Adelaide Arcade` into `Arcade`, `Bayreuth Shop` into `Shop`. That is
 * **mush, which the design calls the enemy** — and worse, it is actively unsafe downstream, because
 * [uk.co.zlurgg.game.namedInOpener] matching a bare common noun would fire on any text containing it
 * and spray false win area through S116's landmark rule. *A check keyed on a string test inherits its
 * blindness* (S109). It also mangles proper nouns that merely contain the town: `Bayern Munich
 * training ground` → `Bayern training ground`.
 *
 * ## The cost, and where this runs
 *
 * Dropping costs the town's eponymous venues — its museum, its park — and that is a real content
 * loss, named rather than hidden. It is affordable: applied to the FINAL menu it moves the median
 * from 18 items to 15 and empties no game in the corpus (2 of 216 fall below 3 items). It runs
 * **before `take(maxMenuLines)`**, so wherever the candidate pool is deeper than the ceiling the menu
 * simply refills and the cost is zero; the 18→15 figure is the worst case, not the expected one.
 *
 * ## What it deliberately does NOT catch
 *
 * A NATIVE-SCRIPT rendering of the anchor: `Dai Tea House (芒市傣族茶馆)` survives, and 芒市 *is*
 * Mangshi. [anchorOwnNames] holds the Latin label only, and the native label lives on `PlaceContext`,
 * which is not fetched until after the menu. **Accepted, on the user's call (S116) — "native names
 * are fine in non-Latin"** — and it is 1 item in 3,475 across the corpus (0.03%). Recorded so the
 * next reader knows it is a decision rather than an oversight.
 */
fun withoutAnchorNamedItems(menu: List<Listing>, anchorLabel: String): List<Listing> {
    val names = anchorOwnNames(anchorLabel)
    if (names.isEmpty()) return menu
    return menu.mapNotNull { item ->
        // `detectLeak` with no handed names IS "does this string contain a forbidden phrase", run
        // through [leakRegex] — the same rule the output scan uses, which is the point.
        if (detectLeak(item.name, names, emptyList()).isNotEmpty()) null
        else item.copy(description = redactForbidden(item.description, names))
    }
}

/**
 * S81 — does [text] introduce a forbidden term in Pip's own voice?
 *
 * The mechanism is the host harness's: **strip every name we HANDED the model before scanning**.
 * Naming a given stop is accepted and unpreventable — the model cannot know that an obscure handed
 * name is the sensitive town ([[feedback-answer-leak-definition]]) — so "Whitstable Castle" clears
 * when Whitstable Castle was on the menu, while a bare "Whitstable" the model reached for from recall
 * still flags. Stripping runs longest-first so a shorter venue name can't pre-clear a longer one that
 * contains it.
 *
 * This REPLACES the old "is the adjacent word capitalised?" heuristic, which was a proxy for the same
 * question. Adjacency asks whether a name *looks* like part of a feature; stripping asks the question
 * that actually matters — was it handed to us? — and gets the recalled-landmark case right, which
 * adjacency silently cleared.
 *
 * Native-script terms are matched by plain containment: the `\b` word boundary is defined on Latin
 * word characters and does not fire between, say, Thai glyphs and surrounding text.
 */
fun detectLeak(text: String, phrases: List<String>, handedNames: List<String>): List<String> {
    var scrubbed = foldForMatch(text).lowercase()
    for (name in handedNames.filter { it.isNotBlank() }.sortedByDescending { it.length }) {
        scrubbed = scrubbed.replace(foldForMatch(name).lowercase(), " ")
    }
    return phrases.filter { phrase -> leakRegex(foldForMatch(phrase)).containsMatchIn(scrubbed) }
}

/**
 * S122 — **fold diacritics WITHOUT moving a single index.**
 *
 * The rail has always been diacritic-blind, and S117 named the cost: `namedInOpener` folds and
 * [detectLeak] did not, so `Rīga` passed a filter built for `Riga`. It stayed a known hole while the
 * consequence was *a term the strip left in a feed*. **[maskForbidden] changes the consequence to
 * the answer printed on the player's screen** — the S122 ladder batch served
 * *"a sign that said \"Centre d'histoire de Montréal\""* at the TOWN rung with `leaked = []` — so
 * the hole is now load-bearing and closes here.
 *
 * ## Why it is per character
 *
 * [redactForbidden] and [maskForbidden] must hand the text back with its ORIGINAL characters, so a
 * match found in folded text has to address the same offsets in the unfolded string. Folding the
 * whole string does not guarantee that: the two platforms implement [foldDiacritics] differently —
 * NFD-then-drop-marks on Android, Foundation's `diacriticInsensitive` on iOS — and a fold that
 * expands or contracts anywhere would silently shift every later index.
 *
 * Folding **one character at a time and keeping the fold only when it is itself one character**
 * makes `length` equal by construction on both platforms, whatever either one decides `ø` is.
 * `LeakPolicyTest` asserts the invariant rather than trusting it. ASCII short-circuits, so ordinary
 * prose costs nothing.
 */
internal fun foldForMatch(s: String): String {
    if (s.all { it.code < 128 }) return s
    return buildString(s.length) {
        for (ch in s) {
            if (ch.code < 128) {
                append(ch)
            } else {
                val folded = foldDiacritics(ch.toString())
                append(if (folded.length == 1) folded[0] else ch)
            }
        }
    }
}

/**
 * S122 — run [phrase] over [text] diacritic-insensitively and rewrite the matches, **returning the
 * ORIGINAL characters everywhere else**.
 *
 * The one place the fold and the rewrite meet, so [redactForbidden] and [maskForbidden] cannot drift
 * apart or from [detectLeak] (S81/S101/S102 — one policy, one matching rule). Safe because
 * [foldForMatch] preserves length, which is the whole reason it is written the way it is.
 */
private fun replaceFolded(text: String, rx: Regex, with: String): String {
    val folded = foldForMatch(text)
    val out = StringBuilder(text.length)
    var last = 0
    for (m in rx.findAll(folded)) {
        out.append(text, last, m.range.first)
        out.append(with)
        last = m.range.last + 1
    }
    if (last == 0) return text
    out.append(text, last, text.length)
    return out.toString()
}

/**
 * S101/S102 — **the one matching rule.** Both halves of the rail go through it, so they cannot drift.
 *
 * Native-script terms are matched by plain containment: `\b` is defined on Latin word characters and
 * does not fire between, say, Thai glyphs and their surroundings. Everything else is bounded by
 * **letter** lookarounds rather than `\b`, which is what lets the rail see `D.C.` — `\b` cannot fire
 * after a trailing `.`, so a word-boundary rail is blind to every dotted abbreviation.
 */
private fun leakRegex(phrase: String): Regex {
    // IGNORE_CASE rather than a lowercased haystack: [detectLeak] can lowercase its copy because it
    // only returns which phrases matched, but [redactForbidden] has to hand the text back with its
    // case intact. Matching case-insensitively is the one rule that serves both — lowercasing the
    // pattern alone silently matched nothing in the strip, which is how `D.C.` survived a first draft
    // of the very function written to catch it.
    val opts = setOf(RegexOption.IGNORE_CASE)
    return if (phrase.any { it.isLetter() && it.code > 0x24F }) {
        Regex(Regex.escape(phrase), opts)
    } else {
        Regex("(?<!\\p{L})" + Regex.escape(phrase) + "(?!\\p{L})", opts)
    }
}

/**
 * S102 — **excise from the INPUT exactly what [detectLeak] would flag in the output.**
 *
 * ## The defect this closes
 *
 * The rail had **two matching rules for one policy question**: the input strip
 * ([redactKnownPlace]) is token-based — runs of ≥3 letters, minus a `GENERIC` list — while
 * [detectLeak] is phrase-based with letter lookarounds. They disagree in exactly the places that
 * cost us:
 *
 *  - **`D.C.`** yields no tokens at all, so the DC region article went in with the answer's name
 *    intact, twice (S100 §3.3);
 *  - **`New South Wales`** tokenises to `{wales}` alone, because *new* and *south* are generic — so
 *    the strip removed *Wales* and left **"New South"**, which a player completes instantly and which
 *    the phrase-based scan cannot see either (S101, in the shipping path).
 *
 * **S81 deleted `detectBareLocationLeak` for this exact reason** — *"keeping both detectors would
 * have left two contradictory answers to one policy question"* — and it had reappeared inside a
 * single rail. The fix is not a better token list; it is making the strip and the scan share
 * [leakRegex], so the invariant *"nothing the strip passes can be flagged by the scan"* is
 * structural rather than hoped for. `LeakPolicyTest` asserts it.
 *
 * ## The weld pass, and why it removes MORE than the scan flags
 *
 * A caption with no terminator welds into the next paragraph, and the weld **defeats the strip**:
 * `brunchesAustralian` has no left boundary, so a bounded rule cannot see *Australian* at all. The
 * model then un-welds it and writes *"Australian cuisine"*, the scan flags that, and the clue is
 * refused — S101 lost a generation to exactly this. So a second pass removes a forbidden phrase
 * **welded to the end of a lowercase word**, which is the weld's own signature and cannot occur in
 * ordinary prose. Removing more than the scan flags is always safe; removing less is the bug.
 *
 * [redactKnownPlace] is deliberately **not** changed. It strips an anchor's own label out of a short
 * venue description, where token matching is right (*Newcastle International Sports Centre* contains
 * the town) and where it also feeds pin SELECTION. That path has the same asymmetry and it is
 * unmeasured; naming it here rather than silently widening the change.
 */
fun redactForbidden(text: String, phrases: List<String>): String {
    if (text.isBlank()) return text
    var out = text
    for (phrase in phrases.filter { it.isNotBlank() }.sortedByDescending { it.length }) {
        out = replaceFolded(out, leakRegex(foldForMatch(phrase)), "")
        val welded = Regex("(?<=\\p{Ll})" + Regex.escape(foldForMatch(phrase)), RegexOption.IGNORE_CASE)
        out = replaceFolded(out, welded, " ")
    }
    // Mechanical, not grammatical: an excision leaves a double space and orphaned punctuation.
    // The possessive goes FIRST: removing it is what leaves the double space the next pass collapses.
    return out.replace(ORPHAN_POSSESSIVE, "").replace(COLLAPSE_WS, " ")
        .replace(ORPHAN_PUNCT, "$1").trim()
}

private val COLLAPSE_WS = Regex("""[ \t]{2,}""")

/** ` in .` -> ` in.` — the dangling clause a removed place name leaves (S102, Utah's fry sauce). */
private val ORPHAN_PUNCT = Regex("""\s+([.,;:!?])""")

/**
 * S103 — `New Zealand's economy` -> `'s economy` -> `economy`: the possessive an excision strands.
 *
 * [ORPHAN_PUNCT] was the same defect one character to the left and did not reach this one, because a
 * possessive is a *suffix*, not punctuation: the phrase ends before the apostrophe, so [leakRegex]'s
 * letter lookahead matches and removes the name while `'s` survives as its own word. Fox Glacier's
 * feed carried `(the canoe of Māui). 's economic, social, linguistic and cultural…` into a real
 * generation — a **sentence beginning with a possessive**, and [[project-1bit-vivid-detail-hijack]]
 * says the model treats a fragment as a noun rather than as noise (S100's *"the ha Road sign"*).
 *
 * Safe by construction rather than by tuning: a possessive is always bound to the word it follows, so
 * a free-standing `'s` between two spaces cannot occur in prose that was not cut. It was the only
 * excision residue left in the S102 post-rail batch — **1 of 16 feeds, against 7 of 15 before it**,
 * and the one shape [ORPHAN_PUNCT] could not reach.
 */
private val ORPHAN_POSSESSIVE = Regex("""(?<!\S)['’]s(?!\S)""")

// S81 — `detectBareLocationLeak` is DELETED, superseded by [detectLeak]. It answered the same
// question with a weaker proxy: "is the adjacent word capitalised?", i.e. does this name LOOK like
// part of a feature. That silently cleared a landmark the model pulled from RECALL — "Whitstable
// Castle" read as a feature whether or not we ever fed it. Stripping the names we actually handed
// over asks the question that matters, and gets the recall case right. Keeping both detectors would
// have left two contradictory answers to one policy question, so the old one goes.

/**
 * S122 — **the SEVERITY ORDER of a leak.** The ordinal IS the order: `TOWN` is the worst.
 *
 * ## Why this exists
 *
 * [detectLeak] returns a LIST of matched terms and, until this session, every consumer treated that
 * list as a boolean. The opener's leak gate then accepted a retry **only when it leaked nothing at
 * all**, so a retry that was strictly better but not perfect was discarded and the leaking original
 * shipped: measured across the sampled corpus, **42 of 43 strict improvements were thrown away**.
 *
 * The rule was harmless under greedy, where a retry is byte-identical to the attempt it retries and
 * there is never a better candidate to discard (S121: 52 retries, 52 inert). **The S121 default
 * change made retries live and turned a dead branch into a live defect.**
 *
 * ## The order, and why it is not a count
 *
 * > **town name > region > country > demonym / language**
 *
 * **A COUNT IS NOT A SEVERITY.** The corpus holds a Kingston (Ontario) game that shipped
 * `['Canada', 'Ontario']` and discarded `['Kingston']` — *fewer terms, but the discarded one names
 * the TOWN*. Ranking on `size` would ship the worse opener there, which is why [leakProfile]
 * compares tier by tier from the most severe down and only uses the count as a tie-break WITHIN a
 * tier.
 *
 * ## What it deliberately does not encode
 *
 * The user's definition has a second axis — *"I went to Lyon"* is a leak while *"the Lyon Opera
 * House"* is an accepted clue — which is about **how** the name appears, not which unit it names.
 * That needs the match's surrounding context, which [detectLeak] throws away by construction. It is
 * NOT built here: this session ranks on unit type alone, which is what repairs every case in the
 * measured defect, and the context axis gets its own read on the ladder this builds.
 *
 * Nor does it encode the **rung**. A leak is relative to what the player has resolved — naming the
 * country in a town-rung clue gives away nothing (user, S121) — but the opener is generated before
 * the player has resolved anything, so every tier is still above them. The clue path records the
 * flag and never acts on it (S38); this changes neither.
 */
enum class LeakSeverity {
    /** The answer town's own name, in any of its label's parts, or its native-script label. */
    TOWN,

    /** The label's parenthetical disambiguator — *Cheshire (**Massachusetts**)*, *Kingston (**Ontario**)*. */
    REGION,

    /** [PlaceContext.country]. */
    COUNTRY,

    /** A P1549 demonym, or an official language name. One tier: both name the country and nothing finer. */
    DEMONYM,
}

/**
 * S122 — the anchor label's **parenthetical** parts: Wikivoyage's disambiguator, which is a REGION.
 *
 * Derived from the same delimiters [anchorOwnNames] splits on, and its result is a subset of that
 * function's — a rail with two matching rules has two answers to one policy question (S81/S101/S102),
 * and the answer town's name has ONE definition (S116). `LeakSeverityTest` asserts the partition:
 * [anchorTownNames] and this are disjoint and together they are exactly [anchorOwnNames].
 */
fun anchorRegionNames(anchorLabel: String): List<String> {
    val inParens = Regex("\\(([^)]*)\\)").findAll(anchorLabel).map { it.groupValues[1] }.toList()
    val own = anchorOwnNames(anchorLabel).map { it.lowercase() }.toSet()
    return inParens
        .flatMap { it.split("/", ",") }
        .map { it.trim() }
        .filter { it.length >= 3 && it.lowercase() in own }
        .distinctBy { it.lowercase() }
}

/** S122 — the anchor's own names MINUS its disambiguator: the TOWN half. See [anchorRegionNames]. */
fun anchorTownNames(anchorLabel: String): List<String> {
    val region = anchorRegionNames(anchorLabel).map { it.lowercase() }.toSet()
    return anchorOwnNames(anchorLabel).filter { it.lowercase() !in region }
}

/**
 * S122 — which tier a leaked term belongs to. **The MOST severe match wins.**
 *
 * A term can sit in more than one set — a city state names its own country, and Luxembourg is both
 * — and the tie must go to the worse reading: mis-ranking a town name as a country is exactly the
 * failure this order exists to prevent.
 *
 * **An unrecognised term falls back to [LeakSeverity.TOWN]**, which is the fail-safe direction: it
 * makes the gate less willing to accept a retry, i.e. it degrades toward the pre-S122 behaviour
 * rather than toward shipping something worse. Terms reaching here come from [forbiddenPhrases] and
 * should always classify; `LeakSeverityTest` asserts the fallback is unreachable for a real anchor.
 *
 * Matching folds diacritics and case on BOTH sides. [detectLeak] does neither and `namedInOpener`
 * folds, which is how `Rīga` once passed a filter built for `Riga` (S117) — a classifier keyed on
 * these strings inherits that mismatch unless it normalises here.
 */
fun leakSeverityOf(term: String, anchorLabel: String, ctx: PlaceContext): LeakSeverity {
    fun norm(s: String) = foldDiacritics(s).lowercase().trim()
    val t = norm(term)
    fun any(vararg xs: String?) = xs.any { it != null && norm(it) == t }
    if (any(*anchorTownNames(anchorLabel).toTypedArray(), ctx.nativeLabel)) return LeakSeverity.TOWN
    if (any(*anchorRegionNames(anchorLabel).toTypedArray())) return LeakSeverity.REGION
    if (any(ctx.country)) return LeakSeverity.COUNTRY
    if (any(*ctx.demonyms.toTypedArray(), ctx.language, *ctx.otherLanguages.toTypedArray())) {
        return LeakSeverity.DEMONYM
    }
    return LeakSeverity.TOWN
}

/**
 * S122 — the leak list as **one count per tier, most severe first**. Compare these, never the sizes.
 */
fun leakProfile(terms: List<String>, anchorLabel: String, ctx: PlaceContext): List<Int> {
    val counts = MutableList(LeakSeverity.values().size) { 0 }
    for (term in terms) {
        val tier = leakSeverityOf(term, anchorLabel, ctx).ordinal
        counts[tier] = counts[tier] + 1
    }
    return counts
}

/**
 * S122 — **is [candidate] a strictly better leak than [incumbent]?** The gate's whole question.
 *
 * Lexicographic over [leakProfile]: the first tier at which the two disagree decides, so a single
 * town name loses to any number of demonyms and *fewer terms* never wins on its own.
 *
 * **It is a strict superset of the rule it replaces.** An empty profile beats every non-empty one,
 * so every retry the old `retryLeak.isEmpty()` gate accepted is still accepted — which is what makes
 * the control row readable: games where the retry came back clean must be byte-identical.
 */
fun leakStrictlyBetter(
    candidate: List<String>,
    incumbent: List<String>,
    anchorLabel: String,
    ctx: PlaceContext,
): Boolean {
    val a = leakProfile(candidate, anchorLabel, ctx)
    val b = leakProfile(incumbent, anchorLabel, ctx)
    for (i in a.indices) if (a[i] != b[i]) return a[i] < b[i]
    return false
}

/**
 * S122 — **the block a hidden term is rendered as.** Fixed width, whatever it covers.
 *
 * Length is information. A block matching the word would tell the player that the answer is four
 * letters or nine, which at the town rung is a leak by this project's own definition — so `Hall`,
 * `Canberra` and `Australia` all render identically (user, S122).
 */
const val MASK_BLOCK = "███"

/**
 * S122 — **cover the term, do not delete it.** The replacement for [redactForbidden] on every
 * surface a player reads.
 *
 * ## The defect this closes
 *
 * [redactForbidden] EXCISES, and an excision leaves a sentence that is not English. Measured across
 * the recorded corpus: **127 of 1,105 clue fed-slices (11.5%) carry a hole**, and **62 of 1,048
 * clue texts served to a player (5.9%)** do. The Canberra/Hall game played on 2026-09-07 fed the
 * model *"Aboriginal people have been living in for at least 65,000 years"* and *"an artificial lake
 * in the centre of , the capital of Australia"*, and the model then **copied the damage verbatim**
 * into a clue the player read: *"a suburb of the Australian capital city of ."*
 *
 * So the excision does three things at once — it breaks the sentence, it teaches the model that
 * broken sentences are the register, and the break reaches the player unchanged. **A mask does none
 * of them.** *"a suburb of the Australian capital city of ███"* reads as a deliberately hidden word,
 * which is what it is, and the sentence around it survives intact.
 *
 * ## Why it is safe where a strip was not
 *
 * It goes through [leakRegex], the same one matching rule as [detectLeak] and [redactForbidden]
 * (S81/S101/S102) — so what the scan flags is exactly what the mask covers, structurally rather than
 * by hope. Longest phrase first, so `New South Wales` cannot be left as a masked `Wales` inside
 * `New South ███`. [MASK_BLOCK] contains no letters, so no later phrase can match inside a block
 * already placed.
 *
 * **It deliberately does NOT tidy.** [redactForbidden] has to collapse the double space and the
 * orphaned punctuation an excision strands (S102/S103); a mask strands nothing, because the word is
 * still occupying its slot. The possessive rides along correctly for free: `Canberra's` → `███'s`.
 */
fun maskForbidden(text: String, phrases: List<String>, answerWords: Set<String> = emptySet()): String {
    if (text.isBlank()) return text
    var out = text
    for (phrase in phrases.filter { it.isNotBlank() }.sortedByDescending { it.length }) {
        out = replaceFolded(out, leakRegex(foldForMatch(phrase)), MASK_BLOCK)
    }
    return if (answerWords.isEmpty()) out else maskAnswerWordsIn(out, answerWords)
}

/**
 * S154 — **the answer's distinctive words, while its name is still hidden; empty once it is not.**
 *
 * The words are [answerTokens] — the one definition of *the distinctive words of the anchor's own
 * name* the near-pin exclusion already polices — so this rail cannot acquire a private split of the
 * label (S81/S101/S102). They are hidden exactly when [phrasesHiddenAt] still hides the label itself,
 * which is every rung until the game is won: the town is the bottom of the staircase.
 */
fun answerWordsHiddenAt(anchorLabel: String, hidden: List<String>): Set<String> {
    val own = anchorOwnNames(anchorLabel).map { it.lowercase() }.toSet()
    // Folded and apostrophe-free BEFORE the split, because the word side is matched that way: `Xi'an`
    // split as-is yields `xi` and `an`, both under three letters, and no token at all (S154 review);
    // and `İzmir` lowercased first keeps a combining dot the fold cannot take back out.
    val normalised = foldForMatch(anchorLabel).filter { it != '\'' && it != '’' }
    return if (hidden.any { it.lowercase() in own }) answerTokens(normalised) else emptySet()
}

/** A name-shaped word: letters, with an apostrophe allowed inside (`Mary's`, `Ko'olau`). */
private val NAME_WORD = Regex("""\p{L}+(?:['’]\p{L}+)*""")
private val POSSESSIVE = Regex("""['’]s$""")

/**
 * S154 — **cover a word of the answer's name where the PHRASE mask cannot see it.** Behind
 * [uk.co.zlurgg.game.ArmRails.maskAnswerWords]; see that field for the measurement.
 *
 * [maskForbidden] covers the label as a whole phrase, so a word of a multi-word answer survives inside
 * another name (*"the **Daintree** Discovery Centre"* on Daintree Rainforest), and nothing letter-bounded
 * sees a compound (*Pyeongtaek**ho** Lake*), a spelling variant (*Iguazú* on Iguaçu Falls) or an
 * apostrophe the label lacks (*St. Mary's* on St. Marys). The whole word goes under one block, because
 * covering only the stem would leave `███ho` — and a possessive rides along as it does on the phrase
 * path, `Altai's` → `███'s`.
 *
 * **Capitalised words only.** That is what separates the name from the noun: *"the falls"*, *"the
 * sound"*, *"a sandwich"* are lowercase in every corpus hit, and the same word capitalised is a name.
 */
private fun maskAnswerWordsIn(text: String, answerWords: Set<String>): String {
    val stems = answerWords.map { foldForMatch(it).lowercase() }  // already folded via [answerWordsHiddenAt]; idempotent
    fun hit(w: String): Boolean {
        val bare = foldForMatch(w).lowercase().filter { it != '\'' && it != '’' }
        return stems.any { answerWordMatches(bare, it) }
    }
    return NAME_WORD.replace(text) { m ->
        val w = m.value
        val poss = POSSESSIVE.find(w)
        when {
            !w[0].isUpperCase() -> w
            // The possessive first, or the compound rule takes `Altai's` whole and eats the `'s`.
            poss != null && hit(w.substring(0, poss.range.first)) -> MASK_BLOCK + poss.value
            hit(w) -> MASK_BLOCK
            else -> w
        }
    }
}

/**
 * S154 — **is [word] the answer word [stem], as a player would read it?** Both already folded and
 * lowercased, apostrophes out.
 *
 *  - **the word itself** — *Malpais* in *El Malpais Visitor Center*;
 *  - **a compound on it** — *Pyeongtaekho*, *Danyanggang*, *Milano*, but only on a stem of five letters
 *    or more, or with a bare `s` (*Baths*, *Lunds*): a short stem at the start of a sentence is
 *    capitalised by grammar, not by name, and `San` would otherwise take *Sandwich*;
 *  - **one letter off, on a stem of six or more** — *Iguazu* for *Iguacu*, *Neunkircher* for
 *    *Neunkirchen*. Six because a short word one edit away is usually a different word.
 */
internal fun answerWordMatches(word: String, stem: String): Boolean = when {
    word == stem -> true
    word.startsWith(stem) -> stem.length >= 5 || word == stem + "s"
    stem.length >= 6 -> withinOneEdit(word, stem)
    else -> false
}

private fun withinOneEdit(a: String, b: String): Boolean {
    if (kotlin.math.abs(a.length - b.length) > 1) return false
    if (a.length == b.length) return a.indices.count { a[it] != b[it] } <= 1
    val (short, long) = if (a.length < b.length) a to b else b to a
    var i = 0
    while (i < short.length && short[i] == long[i]) i++
    return short.substring(i) == long.substring(i + 1)
}

/**
 * S122 — **which terms are still hidden from a player standing at [resolved].**
 *
 * The reveal schedule, and it is the [LeakSeverity] ladder read as a staircase rather than as a
 * ranking: **a unit at or below the rung the player has resolved is not hidden at all** (user,
 * S121 — *"saying in Mongolia after the user has got that they are in Mongolia is not a problem"*).
 *
 * | the player has resolved | still masked |
 * |---|---|
 * | nothing | town, region, country, demonym |
 * | the country | town, region |
 * | the region | town |
 * | the town — the game is won | nothing |
 *
 * [resolved] is `null` while the board is still the whole world. The caller passes `null` on a
 * finished game too, having already decided to reveal everything — see `GameState.hiddenPhrases`,
 * which is the only place that mapping is made.
 */
fun phrasesHiddenAt(anchorLabel: String, ctx: PlaceContext, resolved: LeakSeverity?): List<String> =
    forbiddenPhrases(anchorLabel, ctx)
        // S126 — **the mask judges a CLUE, so it must use the CLUE's rule about a language.**
        .filterNot { freeSharedLanguage(it, anchorLabel, ctx) }
        .filter { phrase ->
            resolved == null || leakSeverityOf(phrase, anchorLabel, ctx).ordinal < resolved.ordinal
        }

/**
 * S126 — **is [phrase] the country's language, and shared widely enough that covering it is mush?**
 *
 * ## The defect this closes
 *
 * There are deliberately TWO language rails, and they disagree on purpose:
 *
 *  - **the CLUE's** (`forbiddenAtOrBelow`) frees a language shared by at least
 *    [PlaceContext.MIN_SHARING_STATES] existing states, because such a language NARROWS the country
 *    without resolving it, and it is the best country-level clue channel there is (S99).
 *  - **the OPENER's** ([forbiddenPhrases]) forbids the language outright, and should: at the opener
 *    the country is the whole secret and there is no rung to scope to. *"Same term, two surfaces,
 *    opposite answers — which is the point of scoping a set to the rung at all."*
 *
 * [phrasesHiddenAt] builds the MASK, and the mask covers clues. It was built on [forbiddenPhrases] —
 * **the opener's rail** — so it applied the opener's answer to the clue's surface. Ottawa, S126,
 * the first covered clue ever served:
 *
 * ```
 * RAW     'The English and French languages are the only official languages in the country.'
 * SHOWN   'The ███ and French languages are the only official languages in the country.'
 * leaked  []                                    <- the clue's own scan called it clean
 * ```
 *
 * The clue's rail frees *English* (shared), so the clue's leak scan returned no leak — and the mask
 * covered the very word that scan had cleared, **on the same surface, in the same game**. It also
 * left *French* standing, which is the more identifying of the two, so the block bought nothing and
 * cost a hole. **The enemy is mush** ([[feedback-answer-leak-definition]]).
 *
 * ⇒ **A CHANNEL BUILT FOR ONE SURFACE IS WRONG ON ANOTHER** (S117), and a rail with two matching
 * rules has two answers to one policy question (S81/S101/S102).
 *
 * ## Why this is not a third definition
 *
 * The single definition is [PlaceContext.languageIsShared] and it already existed — the mask simply
 * never asked it. This function is the QUESTION applied at a phrase, not a new answer: it defers to
 * `languageIsShared` exactly as `forbiddenAtOrBelow` does, so freeing the rule in one place frees it
 * in both. An unread count deserialises to `null` and reads as NOT shared, so a language we failed
 * to count stays covered — every rail here degrades toward still-forbidding (S99).
 *
 * ## The severity guard
 *
 * A town, region or country whose name IS the language name stays covered. [leakSeverityOf] resolves
 * those tiers before the demonym tier, so requiring [LeakSeverity.DEMONYM] means the answer's own
 * name can never be freed by this rule — the failure would be silent and total, and it costs one
 * comparison to make impossible.
 */
fun freeSharedLanguage(phrase: String, anchorLabel: String, ctx: PlaceContext): Boolean {
    val language = ctx.language ?: return false
    if (!ctx.languageIsShared) return false
    fun norm(s: String) = foldDiacritics(s).lowercase().trim()
    if (norm(phrase) != norm(language)) return false
    return leakSeverityOf(phrase, anchorLabel, ctx) == LeakSeverity.DEMONYM
}
