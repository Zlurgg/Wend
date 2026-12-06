package uk.co.zlurgg.game

import uk.co.zlurgg.harness.LeakSeverity
import uk.co.zlurgg.harness.PostcardImage
import uk.co.zlurgg.harness.answerWordsHiddenAt
import uk.co.zlurgg.harness.maskForbidden
import uk.co.zlurgg.harness.phrasesHiddenAt

/*
 * S114 — **the chat projection, moved out of `androidApp` so BOTH front-ends share it.**
 *
 * This was Compose-adjacent by accident of where it was written, not by nature: `ChatItem` names no
 * UI type and [toChatItems] is a pure function of [GameState]. It moved because the iOS front-end is
 * SwiftUI and the alternative was a second hand-written projection — **the S111 defect exactly**, one
 * layer up: two wirings that differ because nobody noticed they differ, where the difference would
 * read as a difference in the GAME.
 *
 * The split it makes is the one that matters for native front-ends: **the MEANING of a state is
 * shared and its PRESENTATION is not.** What bubbles a game produces, in what order, with the
 * lead-in joins and the paragraphing — one answer, tested once, on both platforms. How a bubble
 * looks is each platform's own business, and should be.
 *
 * Nothing here changed in the move. The bodies are byte-identical to the Compose file's so the
 * Android surface keeps every measured baseline (S62/S98/S99/S109), and the tests that pin it run on
 * Kotlin/Native too — which is a real check rather than a formality, because [splitSentences]
 * carries a LOOKBEHIND and a shared regex must clear the ENGINE at production length (S111).
 */

/**
 * S62 — the chat-thread component. The redesign folds the opener, clues, and guess-verdicts into one
 * scrolling conversation with Pip (the ONLY scroller on the game surface; the map is a fixed sibling).
 *
 * A [ChatItem] is a rendered bubble; [toChatItems] projects the ordered [GameState.timeline] (plus the
 * always-first opener paragraphs and, when a clue is pending, a trailing "Pip is typing…") into that
 * list. Pure — no persistence, derived fresh from state each recomposition.
 */
/**
 * S128 — **what a covered picture is covering**, so the hint line can say so (user, playtest).
 *
 * The bubble arrives covered and sharpens on a tap, and until this session every covered bubble said
 * the same thing: *"tap to look closer"*. That is the right sentence for a photograph of a thing the
 * clue named, and it is the wrong one for the unit rung's flag, whose covered state is a 12-px raster
 * — **`UNIT_IMAGE_BLUR_WIDTH`, deliberately chosen so the source carries barely more than its colour
 * fields.** On iOS a `.blur(radius: 42)` sits on top of that; Android has no render-side blur at all
 * (`Modifier.blur` is API 31+ against `minSdk = 24`), so the same state reads there as an empty
 * panel. *"Tap to look closer"* under an empty panel says **nothing is here**; the player was meant
 * to read **something is here and you have not earned it yet** (user: *say what we are giving them*).
 *
 * **The noun is decided here, not per platform**, for `RungKind.huntingQuestion`'s reason (S114):
 * getting it wrong is a correctness failure, not a wording preference — the unit channel degrades
 * `P41 → P94 → P158`, and a front-end that mapped that itself is a second chance to call a coat of
 * arms a flag. [PICTURE] is the fallback precisely so an unrecognised property can never do that.
 */
enum class PhotoCover {
    /** A photograph of a thing the clue named — and any unit property we have no noun for. */
    PICTURE,
    FLAG,
    ARMS,
    SEAL;

    /** The line under a covered bubble. Says what is on offer; never says where it is. */
    val hint: String
        get() = when (this) {
            PICTURE -> "tap to look closer"
            FLAG -> "tap to show the flag"
            ARMS -> "tap to show the coat of arms"
            SEAL -> "tap to show the seal"
        }
}

/**
 * S128 — the unit rung's degrade chain, as the noun the player is offered.
 *
 * `UNIT_IMAGE_PROPERTIES` is the one list this must agree with; anything not on it falls to
 * [PhotoCover.PICTURE] rather than guessing, because the failure mode being avoided is a confident
 * wrong noun, not a vague right one.
 */
internal fun coverForUnitProperty(property: String): PhotoCover = when (property) {
    "P41" -> PhotoCover.FLAG
    "P94" -> PhotoCover.ARMS
    "P158" -> PhotoCover.SEAL
    else -> PhotoCover.PICTURE
}

sealed interface ChatItem {
    /** Pip's prose — an opener paragraph or a text clue. */
    data class PipText(val text: String) : ChatItem
    /**
     * Pip's postcard photo, folded into the clue rotation (S62).
     *
     * S109 — [revealUrl] is the **sharp** image, and it is non-null only for a town-rung item photo,
     * which arrives blurred and swaps on a tap ([revealKey] identifies the item for the record). The
     * opener's postcard and S108's unit image both leave it null and render exactly as they always
     * have: one URL, no tap, no state.
     */
    data class PipPhoto(
        val image: PostcardImage,
        val revealUrl: String? = null,
        val revealKey: String? = null,
        /**
         * S128 — what the cover is hiding, or null when nothing is hidden. Non-null exactly when
         * [revealUrl] is: the opener's postcard renders plain and carries no hint line.
         */
        val covers: PhotoCover? = null,
    ) : ChatItem
    /** The player's guess bubble — "📍 France?" once reverse-geocoded, "📍 Here?" until then. */
    data class PlayerPin(val label: String?) : ChatItem
    /**
     * Pip's reply to a committed guess (S63). [text] is the full display line — a deterministic win/nail
     * message, or a model-voiced warmer/colder nudge with km ([[e2b-voice-not-referee]] — geometry owns
     * the band + km, the model only picks the miss wording). Null while the async resolve is in flight →
     * the bubble shows "Pip is thinking…". [isWin] styles a win (right country or exact) as a celebration.
     */
    data class Verdict(val text: String?, val isWin: Boolean, val bearingDeg: Float?) : ChatItem
    /**
     * S94 — reveal-and-advance: the player spent all three guesses at a rung, so Pip gave it away and
     * the ladder dropped. Rendered as its own bubble rather than a Pip line so the ladder's one piece
     * of structural feedback is visibly not a warmth nudge.
     */
    data class LadderStep(val text: String) : ChatItem
    /** A pending clue — generation hasn't produced it yet. */
    object Typing : ChatItem
}

/**
 * Project a [GameState] into the ordered bubble list. Opener paragraphs first (each its own Pip bubble),
 * then the [timeline] in order (a clue → text/photo bubble; a scored guess → the player's "📍 Here?"
 * bubble then Pip's verdict), then — if a clue is outstanding — a trailing "Pip is typing…". The reveal
 * screen builds on this (appending the postcard if it was never unlocked in play).
 */
/**
 * S99 — the sentence that turns a conceded rung and the clue behind it into one beat. Deliberately a
 * hand-written constant, not a generation: the reveal is structural feedback about the board, and the
 * ladder's one piece of structural feedback should not depend on a model call landing.
 */
private const val REVEAL_CLUE_LEAD_IN = "Here's something to go on:"

/**
 * True when [ev] is a clue that will actually render as prose — not a bare photo, not an empty draw.
 *
 * S109 — the test is on the TEXT alone. It used to also require `image == null`, which was the same
 * statement while a clue was text XOR photo; a town clue now carries both, and the old form would
 * have dropped the *"Here's something to go on:"* lead-in from exactly the clues that have the most
 * to go on.
 */
private fun TimelineEvent?.hasClueText(): Boolean =
    this is TimelineEvent.ClueRevealed && !clue.text.isNullOrBlank()

/**
 * S122 — **the terms this thread still covers**, empty when it covers nothing.
 *
 * The only place [RungKind] is mapped onto [LeakSeverity], so the staircase has one definition.
 * A finished game hides nothing: the answer is on the reveal screen, and leaving the thread masked
 * behind it would be the app keeping a secret it has already told.
 */
internal fun GameState.hiddenPhrases(): List<String> {
    if (!maskHiddenTerms || outcome != null) return emptyList()
    val op = opener ?: return emptyList()
    return phrasesHiddenAt(op.anchorLabel, op.placeContext, resolvedSeverityAt(chain, rungIndex))
}

/**
 * S123 — **the severity a player standing at [rungIndex] has resolved**, `null` while the board is
 * still the whole world.
 *
 * Extracted out of [hiddenPhrases] so the RECORDER can ask the same question. The clue-only batch
 * walks the chain itself and never advances [GameState.rungIndex], so it cannot ask the projection
 * — and a second hand-written copy of this mapping is a second chance to pick the wrong rung
 * (S114). One definition, two callers.
 */
/**
 * S123 — **which paragraph the opener's photo follows**, in `0 until paragraphs`.
 *
 * A pure function of the game's own identity, and that is the requirement rather than a detail:
 * `toChatItems` re-runs on every state change, so a random slot would move the photo mid-game as
 * clues arrive and rungs fall. This varies across games and cannot move within one.
 */
internal fun photoSlotFor(anchorLabel: String, paragraphs: Int): Int =
    if (paragraphs <= 1) 0 else stableSeedFor(anchorLabel) % paragraphs

internal fun resolvedSeverityAt(chain: List<Rung>, rungIndex: Int): LeakSeverity? =
    when (establishedRung(chain, rungIndex)?.kind) {
        RungKind.COUNTRY -> LeakSeverity.COUNTRY
        RungKind.REGION -> LeakSeverity.REGION
        RungKind.TOWN -> LeakSeverity.TOWN
        null -> null
    }

fun GameState.toChatItems(): List<ChatItem> {
    val items = mutableListOf<ChatItem>()
    // S122 — computed ONCE per projection. `toChatItems` re-runs whenever the state changes, so a
    // rung advance un-covers everything that rung earned, across the whole thread at once, with no
    // stored string to migrate. **Only PIP'S PROSE is masked**: the verdict and ladder lines are our
    // own deterministic copy, already written to respect the rung (S63), and masking them would
    // produce "You're in \u2588\u2588\u2588!" the moment the player won the country.
    val hidden = hiddenPhrases()
    val words = opener?.takeIf { maskAnswerWords }?.let { answerWordsHiddenAt(it.anchorLabel, hidden) } ?: emptySet()
    // S68 — the postcard is part of the opener now (always shown, not gated behind "Ask Pip"). It's
    // slotted after the first paragraph as a visual break in the day's text — if it gives the place away,
    // that's fine (user call): the image earns its keep as a visual anchor. Only shown when one exists.
    opener?.let { op ->
        val paragraphs = messageParagraphs(op.text)
        // S111 — bound locally: `image` is now a public property of another MODULE, and Kotlin will
        // not smart-cast across that boundary. Same value, one name for it.
        val opImage = op.image
        // S123 — **the photo's slot rotates between games** (user, S123 playtest). It was pinned
        // after the first paragraph, so every opener in a session broke in the same place.
        //
        // Keyed on the anchor label through [stableSeedFor], NOT on a random draw: this projection
        // re-runs on every state change, so a random slot would make the photo JUMP mid-game as
        // clues arrive and rungs fall. A pure function of the game's own identity is varied across
        // games and fixed within one, which is the property this surface needs.
        val photoAfter = photoSlotFor(op.anchorLabel, paragraphs.size)
        paragraphs.forEachIndexed { i, para ->
            items += ChatItem.PipText(maskForbidden(para, hidden, words))
            if (i == photoAfter && opImage != null) items += ChatItem.PipPhoto(opImage)
        }
    }
    timeline.forEachIndexed { i, ev ->
        when (ev) {
            is TimelineEvent.ClueRevealed -> {
                val c = ev.clue
                // ── S109 — TEXT AND IMAGE, not text OR image ────────────────────────────────────
                //
                // This `when` was an `image != null -> photo` branch tested FIRST, which is correct
                // for a clue that is one or the other and **silently eats the words** of one that is
                // both. A town clue served with the picture of the item it named is both, by design
                // (`image-channel.md` §4, shape (a)), so the two are now independent statements and
                // the order is the reading order: what Pip wrote, then a glimpse of the thing.
                //
                // S99 — the text gets the same paragraphing as the opener. It had been rendering as
                // one bubble however long it ran (median 67 words, max 104), including when the model
                // had already broken it into two messages with a newline.
                // S111 — bound locally; see the note on `opImage` above.
                val cText = c.text
                val cImage = c.image
                if (cText != null) {
                    messageParagraphs(cText, splitSingleNewlines = true)
                        .forEach { items += ChatItem.PipText(maskForbidden(it, hidden, words)) }
                }
                if (cImage != null) {
                    items += ChatItem.PipPhoto(
                        image = cImage,
                        // S126 — **the unit picture reveals too.** `revealUrl` non-null is what makes
                        // a bubble arrive covered and sharpen on a tap, and only the item channel set
                        // it, so a flag rendered as a plain sharp picture. Both channels now answer
                        // the same question the same way; a bubble with neither (the opener postcard)
                        // still renders plain, which is the case this field exists to distinguish.
                        revealUrl = c.itemImage?.url ?: c.unitImage?.url,
                        revealKey = c.itemImage?.qid ?: c.unitImage?.qid,
                        // S128 — the same precedence as the two lines above, so the noun cannot
                        // describe a different channel from the one the tap will actually reveal.
                        covers = if (c.itemImage != null) PhotoCover.PICTURE
                        else c.unitImage?.let { coverForUnitProperty(it.property) },
                    )
                }
            }
            is TimelineEvent.GuessScored -> {
                items += ChatItem.PlayerPin(ev.label)
                items += ChatItem.Verdict(ev.verdict, ev.isWin, ev.bearingToAnswer)
            }
            // S99 — a reveal that is about to be followed by a clue says so. `revealAndAdvance` cannot
            // know: `serveRungClueIfDue` runs after it and may serve nothing (an upper rung with no
            // material, an empty pool, a refused generation). The projection CAN know, because by then
            // both events are on the timeline — so this is a render-time join, like [messageParagraphs],
            // and it touches no surface that has a measured baseline. Without it the concession and the
            // clue read as two unrelated beats: "I was in Senegal." then a paragraph about a river.
            is TimelineEvent.RungRevealed -> items += ChatItem.LadderStep(
                if (timeline.getOrNull(i + 1).hasClueText()) "${ev.text} $REVEAL_CLUE_LEAD_IN" else ev.text,
            )
            // S95 — a refused pin reuses the LadderStep bubble: it is a statement about the BOARD
            // ("that's outside where I was"), the same class of thing as a conceded rung, and
            // deliberately NOT a Verdict — there is no warmth, distance or arrow to show.
            is TimelineEvent.PinRefused -> items += ChatItem.LadderStep(ev.text)
        }
    }
    if (clueRequested) items += ChatItem.Typing
    return items
}

/** [messageParagraphs] and [splitSentences] moved to `game-rules` at S155, so the web page runs them too. */
private val PARAGRAPH_BREAK = Regex("\\n\\s*\\n")


/**
 * S121 — **a LENGTH bound on the displayed opener, cut at a paragraph boundary.**
 *
 * ## What this is not
 *
 * It is **not** a fix for mid-sentence cut-aways: [trimToLastSentence] has done that since S62, so
 * the player already never sees *"I ordered coffee with a"*. What that repair cannot do is bound
 * LENGTH — S99 named the result exactly, *"a clean cut and a day with no ending"* — and a 2,020-word
 * runaway is still 2,020 words after it ends on a full stop.
 *
 * ## Why it is at RENDER and not at generation
 *
 * Because `endsClean` is `text.trimEnd().lastOrNull() in TERMINAL_PUNCTUATION_CHARS` — it asks only
 * whether the text ends on a `.`. **Trimming a runaway before the pick would set that true for every
 * one of them**, and the viability gate, the retry rail and the pick key are all keyed on it. That is
 * S113's lesson arriving again: *a fix that removes a symptom can remove a filter keyed on it* —
 * `endsClean` was rejecting runaways for an unrelated reason, and this is the reason.
 *
 * So the raw generation reaches the record, the pick key and every offline counter untouched, and
 * only the string handed to the thread is bounded. The gate keeps its evidence; the player stops
 * getting a 2,000-word list.
 *
 * ## The rule, and where it is known to be imperfect
 *
 * Paragraphs are accumulated while the running total fits. Measured against the nine runaways of the
 * S121 default pass, **seven trim to 578–599 words**. The two that do not are the honest cases:
 *
 *  - **Bangkok/Ratchadaphisek** — six ordinary paragraphs, then one holding *"I saw a stingray."*
 *    sixty times. The cut lands before it and leaves **61 words**. That is short, and it is the right
 *    answer: what precedes the loop is a coherent day, and the loop is not.
 *  - **Vientiane** — the whole runaway is ONE paragraph, so there is no boundary to cut at and the
 *    sentence fallback below fires instead.
 *
 * **No floor is applied to the paragraph result.** A floor would pull the stingrays back in, which
 * is the opposite of what the cap is for.
 *
 * @param maxWords the bound. 600 is not borrowed — it is the threshold `compare_arms.py` already uses
 *   to call something a RUNAWAY, so the cap says *do not show the player what the harness already
 *   counts as one* (a constant is a rail too, so its job is stated rather than assumed — user, S112).
 */
fun capForDisplay(text: String, maxWords: Int): String {
    fun words(s: String) = s.split(Regex("\\s+")).count { it.isNotBlank() }
    if (maxWords <= 0 || words(text) <= maxWords) return text

    val paras = PARAGRAPH_BREAK.split(text.trim()).map { it.trim() }.filter { it.isNotBlank() }
    val kept = mutableListOf<String>()
    var n = 0
    for (p in paras) {
        val pw = words(p)
        if (kept.isNotEmpty() && n + pw > maxWords) break
        // A first paragraph that already busts the cap has no boundary to cut at — fall back to
        // sentences INSIDE it. This is the Vientiane shape: one paragraph, 1,362 words.
        if (kept.isEmpty() && pw > maxWords) return trimToLastSentence(sentenceCap(p, maxWords))
        kept += p
        n += pw
    }
    return trimToLastSentence(kept.joinToString("\n\n"))
}

/**
 * The within-paragraph fallback: whole sentences while they fit.
 *
 * Reuses [splitSentences], whose lookbehind is the reason these tests matter on Kotlin/Native
 * (S111 — a shared regex must clear the ENGINE, not just the syntax). Since S155 it does not cut at an
 * abbreviation (`St.`), which can only move the cut one sentence later. If even the first sentence
 * busts the cap it is returned whole: overshooting slightly beats emitting a fragment, because
 * **the model does not treat a fragment as noise, it treats it as a NOUN** (S100).
 */
private fun sentenceCap(paragraph: String, maxWords: Int): String {
    fun words(s: String) = s.split(Regex("\\s+")).count { it.isNotBlank() }
    val sentences = splitSentences(paragraph)
    val kept = mutableListOf<String>()
    var n = 0
    for (sentence in sentences) {
        val sw = words(sentence)
        if (kept.isNotEmpty() && n + sw > maxWords) break
        kept += sentence
        n += sw
        if (kept.size == 1 && sw > maxWords) break
    }
    return kept.joinToString(" ")
}
