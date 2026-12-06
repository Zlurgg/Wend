package uk.co.zlurgg.game

/**
 * S62/S99 — **where a message ends: the paragraphing every front-end draws.**
 *
 * S155 — moved here from `shared`'s `ChatItems.kt` so the web page runs the same rule as the app. The
 * page had split only on a blank line, and every Apple opener is one block, so it drew S154's 15
 * openers as 15 walls of 90–226 words. The MEANING of a state is shared and its presentation is not
 * (S114): which sentences belong together is meaning, how a bubble looks is each front-end's own.
 *
 * Three tiers, weakest evidence last:
 *  1. **A blank line** is the writer's own paragraphing, and is trusted.
 *  2. **A single newline**, for the clue only: S98's Travemünde clue is two messages joined by one `\n`
 *     (*"…into the Baltic Sea."* ⏎ *"I saw a 60-minute sea and harbour cruise…"*).
 *  3. **Neither** → group sentences, so an unparagraphed roll does not read as a wall of text.
 *
 * **Layout, never words** (S154, user): every tier moves where words SIT, never which words are shown,
 * so the stored and recorded text is the whole record of what the player read, and every gate that
 * judges the text is upstream of this and untouched (S125).
 *
 * Renamed from `openerParagraphs` at S99, when the clue started getting it too.
 */
/** At or below this many sentences an unparagraphed text stays one bubble — the clue's length (S99, S162). */
private const val SENTENCES_PER_PARAGRAPH = 3

/**
 * S162 — **the sentence tier's chunk sizes and their weights** (user: *"so that it reads like someone
 * messaging"*, 1–4 weighted to 2–3). Index `i` is the weight of a chunk of `i + 1` sentences. The fixed
 * 3-at-a-time rule drew every ~8-sentence opener as the same three blocks, so one-block openers looked
 * the same on the page as DEFAULT's one-paragraph-per-stop (S161).
 */
private val CHUNK_WEIGHTS = intArrayOf(1, 3, 3, 1)

/**
 * S162 — **the most words a drawn chunk may hold before it closes early** (user: *"very long sentences"*,
 * the wall bubble). Over the 164 process-arm openers the draw alone put 18% of bubbles over 70 words, the
 * longest 144; at 60 none is over 70 and the median stays 3 bubbles (50 made it 4, choppier). A chunk
 * closes BEFORE the sentence that would take it past this, never inside one, so a single sentence longer
 * than 60 words (none in that corpus; the longest was 56) is still one bubble — the words are the model's.
 */
private const val BUBBLE_WORDS_MAX = 60

/**
 * Whitespace spelled out, never `\\s`: on js `\\s` also matches U+00A0 and U+202F and on the JVM and
 * Native it does not, so one opener could break differently on the page and in the app. The two
 * non-breaking spaces are listed because S123's `&nbsp;` decode puts U+00A0 into fetched prose.
 */
private const val SPACE = "[ \\t\\n\\r\\u00A0\\u202F]"
private val SENTENCE_BOUNDARY = Regex("(?<=[.!?])$SPACE+(?=[A-Z\"'])")
private val PARAGRAPH_BREAK = Regex("\\n\\s*\\n")
private val LINE_BREAK = Regex("\\n")

/**
 * S155 — **a token the boundary must not end a sentence on**: an initial or a two-letter
 * abbreviation (`U.`, `St.`, `Mt.`, `Dr.`, `No.`) or a dotted acronym (`U.S.`, `D.C.`).
 *
 * S154's batch held one in an opener — *"walked back to St. Thomas Church"*, cut after `St.` — and its
 * SF clue was cut at *"part of U."* by the clue slicer, the same class in a different splitter.
 *
 * Wrong in the safe direction only: a real sentence ending on such a token (*"…back in the U.S. Then"*)
 * is joined to the next, which makes one paragraph a sentence longer. A name cut in half is a defect
 * the player sees; a long paragraph is not.
 *
 * Anchored by hand and asked with `containsMatchIn`, not `matches`: on js, `matches` takes the first
 * alternative's match and does not backtrack into the second, so `U.S.` failed there and passed on the JVM.
 */
private val ABBREVIATION = Regex("^(?:[A-Z][a-z]?\\.|(?:[A-Z]\\.)+)$")

private fun endsOnAbbreviation(s: String): Boolean =
    // The trailing run of letters and dots, so `to\nSt.`, `(St.`, `‘St.` and `coast—St.` all read `St.`.
    ABBREVIATION.containsMatchIn(s.takeLastWhile { it.isLetter() || it == '.' })

/**
 * Sentences, split on [SENTENCE_BOUNDARY] and rejoined across an [ABBREVIATION]. The rejoin is a loop
 * rather than a wider lookbehind because the boundary must clear Kotlin/Native's and JS's regex engines
 * as well as the JVM's (S111), and a fixed one-character lookbehind is the shape all three agree on.
 */
fun splitSentences(text: String): List<String> {
    val out = mutableListOf<String>()
    for (piece in SENTENCE_BOUNDARY.split(text)) {
        if (piece.isBlank()) continue
        val prev = out.lastOrNull()
        if (prev != null && endsOnAbbreviation(prev)) out[out.lastIndex] = "$prev $piece" else out += piece
    }
    return out
}

/**
 * [splitSingleNewlines] is **off for the opener and on for the clue**, and that asymmetry is the
 * point rather than an oversight: on the opener a stray newline making paragraph 0 a one-line fragment
 * would climb the app's postcard, which `toChatItems` slots after a paragraph.
 *
 * S162 — **the sentence tier draws its chunk sizes** from [CHUNK_WEIGHTS] (1–4 sentences, mostly 2–3)
 * instead of balancing 3-at-a-time chunks (S155), so a run of openers no longer breaks into one shape.
 * The draw is **seeded by the text itself** ([textSeed]), never by a clock: `toChatItems` re-runs on
 * every state change, so a random split would re-break the opener and move the photo mid-game, and the
 * app and the page must break one text the same way. Tiers 1 and 2 and the ≤ 3-sentence bubble are
 * unchanged, so the model's own breaks and the clue boxes look as they did. A drawn chunk past
 * [BUBBLE_WORDS_MAX] words closes early at a sentence boundary.
 */
fun messageParagraphs(text: String, splitSingleNewlines: Boolean = false): List<String> {
    val trimmed = text.trim()
    val onBreak = { re: Regex -> re.split(trimmed).map { it.trim() }.filter { it.isNotBlank() } }
    if (PARAGRAPH_BREAK.containsMatchIn(trimmed)) return onBreak(PARAGRAPH_BREAK)
    if (splitSingleNewlines && LINE_BREAK.containsMatchIn(trimmed)) return onBreak(LINE_BREAK)
    val sentences = splitSentences(trimmed)
    if (sentences.size <= SENTENCES_PER_PARAGRAPH) return listOf(trimmed)
    val sizes = chunkSizes(sentences.size, textSeed(trimmed))
    var at = 0
    return sizes.flatMap { n -> capWords(sentences.subList(at, at + n)).also { at += n } }
}

/**
 * S162 — one drawn chunk, closed early before any sentence that would take it past [BUBBLE_WORDS_MAX].
 * A chunk under the cap comes back whole, so a text with no long chunk breaks exactly as the draw says.
 */
private fun capWords(chunk: List<String>): List<String> {
    val out = mutableListOf<String>()
    var cur = mutableListOf<String>()
    var words = 0
    for (sentence in chunk) {
        val w = wordCount(sentence)
        if (cur.isNotEmpty() && words + w > BUBBLE_WORDS_MAX) {
            out += cur.joinToString(" ")
            cur = mutableListOf()
            words = 0
        }
        cur += sentence
        words += w
    }
    if (cur.isNotEmpty()) out += cur.joinToString(" ")
    return out
}

private val WORD_GAP = Regex("$SPACE+")

internal fun wordCount(s: String): Int = s.trim().split(WORD_GAP).count { it.isNotEmpty() }

/**
 * S162 — chunk sizes summing to [count], each drawn from [CHUNK_WEIGHTS] and the last clipped to what
 * is left (so it never exceeds 4, and may be the 1 a message's last line often is).
 */
internal fun chunkSizes(count: Int, seed: Int): List<Int> {
    val total = CHUNK_WEIGHTS.sum()
    var state = seed.toLong() and 0xFFFFFFFFL
    val out = mutableListOf<Int>()
    var left = count
    while (left > 0) {
        // A 32-bit LCG written out here, not `kotlin.random.Random`, so the draw is the same on JVM,
        // Native and js by construction rather than by a library's implementation staying put.
        state = (state * 1664525L + 1013904223L) and 0xFFFFFFFFL
        var pick = ((state ushr 8) % total).toInt()
        var size = 1
        for (w in CHUNK_WEIGHTS) { if (pick < w) break; pick -= w; size++ }
        out += minOf(size, left)
        left -= out.last()
    }
    return out
}

/**
 * S162 — FNV-1a over the text's UTF-16 units: the same `Int` on every target, which `String.hashCode`
 * is not guaranteed to be across Kotlin's backends.
 */
internal fun textSeed(text: String): Int {
    var h = 0x811C9DC5.toInt()
    for (c in text) { h = h xor c.code; h *= 0x01000193 }
    return h
}
