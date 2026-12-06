package uk.co.zlurgg.game

import android.util.Log
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import uk.co.zlurgg.harness.MASK_BLOCK
import uk.co.zlurgg.harness.maskForbidden
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import uk.co.zlurgg.harness.PostcardImage


@Composable
fun ChatThread(
    items: List<ChatItem>,
    modifier: Modifier = Modifier,
    // S109 — a tap on a blurred item photo, by the item's QID. Defaulted so the reveal screen and
    // every preview keep working; the playing screen wires it to the session so *was it revealed* is
    // a fact on disk rather than something to remember about a game.
    onReveal: (String) -> Unit = {},
) {
    val listState = rememberLazyListState()
    // S62 — keep the NEWEST bubble in view as the conversation GROWS, but NOT on the first load: the
    // opener arrives as several bubbles at once, and auto-scrolling to its last line would hide the
    // start of the opener (the thing you most want to read first). So skip the initial fill (prevCount
    // 0 → N) and only scroll on later additions (a clue, a guess).
    var prevCount by remember { mutableStateOf(0) }
    LaunchedEffect(items.size) {
        if (items.size > prevCount && prevCount > 0) listState.animateScrollToItem(items.size - 1)
        prevCount = items.size
    }
    LazyColumn(
        modifier = modifier.background(PAPER),
        state = listState,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items.size) { i ->
            when (val item = items[i]) {
                is ChatItem.PipText -> PipBubble(item.text)
                is ChatItem.PipPhoto ->
                    PhotoBubble(item.image, item.revealUrl, item.revealKey, item.covers, onReveal)
                is ChatItem.PlayerPin -> PlayerBubble(item.label)
                is ChatItem.Verdict -> VerdictBubble(item.text, item.isWin, item.bearingDeg)
                is ChatItem.LadderStep -> LadderStepBubble(item.text)
                ChatItem.Typing -> PipTypingBubble()
            }
        }
    }
}

/** A left (Pip) / right (player) chat bubble that hugs its content up to ~300dp wide. */
@Composable
private fun ChatBubble(fromPip: Boolean, bg: Color, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromPip) Arrangement.Start else Arrangement.End,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(bg, RoundedCornerShape(12.dp))
                .border(1.dp, DIVIDER, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun PipBubble(text: String) {
    ChatBubble(fromPip = true, bg = Color.White) {
        MaskedText(text, TextStyle(fontSize = 15.sp, color = INK, lineHeight = 21.sp))
    }
}

/**
 * S128 — **the masked bubble on FIXED content, so the pill can be looked at on demand.**
 *
 * CLAUDE.md: *a defect only running it can find is not reachable from a passing build* — and S126's
 * own entry adds the sharp edge, that waiting on a draw which fires about half the time is an
 * unbounded gamble. Measured on this session's Android batch, a covered term appears in **3 of 12**
 * games, and a game costs ~7 minutes on emulator CPU. Watching for one is not a check, it is a wait
 * with no bound, and the two S126 UI changes that compiled and altered nothing on screen are what
 * that wait actually buys.
 *
 * So the drawing gets fixed input. Two bubbles: one with covered terms, one without, because *the
 * pill renders* and *it renders only where it should* are different claims and a single bubble
 * cannot separate them.
 *
 * **Built by the real [maskForbidden] rather than typed.** A hand-written `███` would keep rendering
 * happily after the policy stopped producing one, which makes the preview agree with itself instead
 * of with the app ([[feedback-verify-the-control-is-held]]).
 */
@Composable
internal fun MaskedBubblePreview() {
    val covered = remember {
        maskForbidden(
            "I walked out along the front at Blackpool, then took the tram north towards Fleetwood " +
                "and watched the tide come a long way in over the flats.",
            listOf("Blackpool", "Fleetwood"),
        )
    }
    Column {
        PipBubble(covered)
        Spacer(Modifier.height(6.dp))
        PipBubble("Nothing is covered in this one — it is here for the comparison.")
        Spacer(Modifier.height(6.dp))
        // The OTHER covered state, and it is here for the same reason: the unit rung serves a flag in
        // a minority of games, so the hint that names it is as hard to catch in play as the pill is.
        // A real Commons URL at `UNIT_IMAGE_BLUR_WIDTH`, so this is the covered flag the player gets
        // rather than a stand-in — the point is to see whether it reads as withheld or as broken.
        PhotoBubble(
            image = PostcardImage(
                "https://commons.wikimedia.org/wiki/Special:FilePath/Flag%20of%20South%20Africa.svg?width=12",
                "via Wikimedia Commons",
            ),
            revealUrl =
                "https://commons.wikimedia.org/wiki/Special:FilePath/Flag%20of%20South%20Africa.svg?width=640",
            revealKey = "Q258",
            covers = PhotoCover.FLAG,
        )
    }
}

/**
 * The character `maskForbidden` writes. Taken from [MASK_BLOCK]'s first character rather than typed
 * again, so this cannot drift from the shared constant.
 *
 * **Matched on the GLYPH, not on the three-character string** — the same choice `ChatThreadView.swift`
 * makes. An adjacent pair of covered phrases then reads as one run rather than two abutting pills,
 * and a change to [MASK_BLOCK]'s length does not silently stop this finding anything.
 */
private val MASK_GLYPH: Char = MASK_BLOCK.first()

/**
 * S128 — **the covered term as a soft rounded block instead of three solid glyphs** (user).
 *
 * Ported from iOS, where it landed at S126 after a playtest, and ported as the MEANING rather than
 * the drawing (S114). The reason travels intact: **solid `███` reads as damage.** A hard black bar
 * says the text was destroyed, which is the exact impression the mask exists to avoid — the whole
 * point of covering rather than excising is that the sentence survives. A rounded, softened block
 * says *something is here and you have not earned it yet*, which is what is true. The S128 emulator
 * playtest saw the bar version on a real game (São Paulo, `Av. ███`) and it read as damage.
 *
 * **The policy is untouched and stays in `commonMain`.** `maskForbidden` still writes [MASK_BLOCK],
 * the record still stores it, and every leak counter still reads the same string. This is the
 * drawing only.
 *
 * **The block's width is the glyphs' width, deliberately.** [MASK_BLOCK] is a fixed three characters
 * whatever the covered phrase was, so a pill drawn over the run's own laid-out bounds cannot leak the
 * length of the answer — measuring the phrase instead would reintroduce exactly that.
 *
 * **Where it differs from Swift, and why.** iOS frosts the fill with a `GraphicsContext` blur;
 * Compose's `Modifier.blur` is API 31+ against `minSdk = 24` and `BlurMaskFilter` is unreliable on a
 * hardware-accelerated canvas, so the softness here is a wider low-alpha halo behind the block. Same
 * statement, drawn with what this platform actually has — which is the rule, not a compromise.
 */
@Composable
private fun MaskedText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    // Nothing covered is the overwhelmingly common case, and it must cost nothing: no annotation, no
    // layout capture, no draw override. Only a bubble that actually carries a block pays for this.
    if (MASK_GLYPH !in text) {
        BasicText(text = text, style = style, modifier = modifier)
        return
    }
    val runs = remember(text) { maskGlyphRuns(text) }
    val annotated = remember(text, runs) {
        buildAnnotatedString {
            append(text)
            // The glyphs are never painted. The pill is not drawn OVER them — it replaces them, so
            // the block's colour is ours and no hard edge shows through a translucent fill.
            runs.forEach { addStyle(SpanStyle(color = Color.Transparent), it.first, it.last + 1) }
        }
    }
    var layout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    BasicText(
        text = annotated,
        style = style,
        onTextLayout = { layout = it },
        modifier = modifier.drawWithContent {
            drawContent()
            val l = layout ?: return@drawWithContent
            runs.forEach { run ->
                lineRects(l, run).forEach { r ->
                    // iOS's proportions: tight to the glyphs horizontally, and to the x-height band
                    // vertically, so the pill sits on the line like a word and not like a highlighted
                    // row. Kept as fractions of the laid-out height so they survive a font-size change.
                    val top = r.top + r.height * 0.14f
                    val h = r.height * 0.72f
                    val radius = CornerRadius(h * 0.45f)
                    drawRoundRect(
                        color = INK.copy(alpha = 0.14f),
                        topLeft = Offset(r.left - 2.5f, top - 1.5f),
                        size = Size(r.width + 5f, h + 3f),
                        cornerRadius = radius,
                    )
                    drawRoundRect(
                        color = INK.copy(alpha = 0.40f),
                        topLeft = Offset(r.left - 1f, top),
                        size = Size(r.width + 2f, h),
                        cornerRadius = radius,
                    )
                }
            }
        },
    )
}

/** The index ranges of consecutive [MASK_GLYPH]s in [text], each one block to draw. */
internal fun maskGlyphRuns(text: String): List<IntRange> {
    val out = mutableListOf<IntRange>()
    var i = 0
    while (i < text.length) {
        if (text[i] != MASK_GLYPH) { i++; continue }
        val start = i
        while (i < text.length && text[i] == MASK_GLYPH) i++
        out += start until i
    }
    return out
}

/**
 * The laid-out rectangles a [run] occupies, **one per line it spans**.
 *
 * A run is normally three glyphs and sits on one line, but two covered phrases with only a space
 * between them merge into a longer one, and a long enough run can wrap. Unioning the whole run into a
 * single rect would then draw a pill straight across the gutter — so the boxes are grouped by the
 * line each character landed on, which is the thing that actually decides where a block belongs.
 */
private fun lineRects(layout: TextLayoutResult, run: IntRange): List<Rect> {
    val out = mutableListOf<Rect>()
    var current: Rect? = null
    var currentLine = -1
    for (offset in run) {
        val line = layout.getLineForOffset(offset)
        val box = layout.getBoundingBox(offset)
        if (line != currentLine) {
            current?.let { out += it }
            current = box
            currentLine = line
        } else {
            current = current?.let {
                Rect(
                    left = minOf(it.left, box.left),
                    top = minOf(it.top, box.top),
                    right = maxOf(it.right, box.right),
                    bottom = maxOf(it.bottom, box.bottom),
                )
            } ?: box
        }
    }
    current?.let { out += it }
    return out
}

@Composable
private fun PlayerBubble(label: String?) {
    // "📍 France?" once the reverse-geocode resolves; "📍 Here?" until then (or if it fails).
    ChatBubble(fromPip = false, bg = PLAYER_BUBBLE) {
        BasicText(
            text = label?.let { "📍 $it?" } ?: "📍 Here?",
            style = TextStyle(fontSize = 15.sp, color = INK, fontWeight = FontWeight.Medium),
        )
    }
}

@Composable
private fun VerdictBubble(text: String?, isWin: Boolean, bearingDeg: Float?) {
    // S63 — Pip's reply to a committed guess. [text] already carries the emote + km (built in GameSession);
    // a win is tinted so it reads unmistakably as "you got it". While the async resolve is in flight
    // ([text] null) the bubble reads "Pip is thinking…". Once the country's won, [bearingDeg] draws a
    // "this way to the exact spot" arrow — the map and chat are both north-up 2D, so an arrow rotated by
    // the geographic bearing points the same way you'd move the pin.
    if (text == null) {
        PipTypingBubble()
        return
    }
    ChatBubble(fromPip = true, bg = if (isWin) WIN_BUBBLE else Color.White) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            bearingDeg?.let {
                BasicText(
                    text = "↑",
                    style = TextStyle(fontSize = 30.sp, color = ACCENT, fontWeight = FontWeight.Bold),
                    modifier = Modifier.rotate(it),
                )
                Spacer(Modifier.width(10.dp))
            }
            BasicText(
                text = text,
                style = TextStyle(
                    fontSize = 15.sp,
                    color = INK,
                    fontWeight = if (isWin) FontWeight.SemiBold else FontWeight.Medium,
                    lineHeight = 21.sp,
                ),
            )
        }
    }
}

/**
 * S94 — reveal-and-advance. Full width and tinted rather than a Pip bubble, because it is the
 * ladder's own move (Pip conceding a rung), not another warmth nudge — and the playtest question is
 * whether the ladder READS as progress, which a line indistinguishable from the last three verdicts
 * cannot answer.
 */
@Composable
private fun LadderStepBubble(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(WIN_BUBBLE, RoundedCornerShape(12.dp))
            .border(1.dp, DIVIDER, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        BasicText(
            text = text,
            style = TextStyle(fontSize = 14.sp, color = INK, fontWeight = FontWeight.Medium, lineHeight = 20.sp),
        )
    }
}

@Composable
private fun PipTypingBubble() {
    ChatBubble(fromPip = true, bg = Color.White) {
        BasicText(text = "Pip is typing…", style = TextStyle(fontSize = 14.sp, color = MUTED))
    }
}

/**
 * S102 — **the image, and nothing under it** (user).
 *
 * The Commons credit line used to sit beneath the photo during play. S63 redacted it against the
 * answer's own names, and that is the wrong shape of rail for this field: `Artist` is free text —
 * a username, a self-description, a "Photo by X, near Y" — so it can name something famous that is
 * **not the answer's own name and therefore not in any list we can build**. That is the S102 finding
 * applied to a second surface: **a leak rail keyed on an enumerable set cannot police free text.**
 * The cheap, complete fix is not to render it while the place is still a secret.
 *
 * **[PostcardImage.attribution] is still fetched, still redacted and still on the record** — this
 * removes a *render*, not the data. Which matters, because it is also a **licence obligation**:
 * Commons images are CC BY-SA and attribution is owed. It is owed to the *viewer*, not to a
 * particular screen, so the place for it is the **reveal** — where the answer is already known and
 * nothing it says can leak. That is a Track-B requirement rather than a bench one
 * ([[feedback-engineering-bar]]), and it is written down in CLAUDE.md's parked list beside the rest
 * of the Wikimedia-for-production checklist.
 */
/**
 * S109 — **blur-to-reveal, and the blur is asked of Commons.**
 *
 * [revealUrl] non-null means this is a town-rung item photo: [image] holds the `?width=40`
 * thumbnail — 837 bytes, upscaled into the bubble, which is the heavy blur the plan asks for — and
 * a tap swaps in the sharp `?width=640`. Null means the opener's postcard or S108's unit image, and
 * the bubble behaves exactly as it did before this session: one URL, no tap, no state.
 *
 * **`Modifier.blur` is deliberately not used.** It is API 31+ against `minSdk = 24`, and below 31 it
 * is a **silent no-op that renders the sharp photograph** — the worst available failure for this
 * feature, and one no counter could catch. Asking Commons for a tiny image also keeps the sharp
 * bytes off the device until the player chooses to spend the request, which is strictly stronger
 * than the concession the plan used to make about client-side blurring.
 *
 * The hint line is there because *"does the blurred state read as a clue, or as a broken
 * thumbnail?"* is a pre-registered read row (§7) — an unlabelled smudge answers it the wrong way
 * before anyone gets to look. It says nothing about the place.
 */
@Composable
private fun PhotoBubble(
    image: PostcardImage,
    revealUrl: String? = null,
    revealKey: String? = null,
    covers: PhotoCover? = null,
    onReveal: (String) -> Unit = {},
) {
    var revealed by remember(revealUrl) { mutableStateOf(false) }
    val shown = if (revealed && revealUrl != null) PostcardImage(revealUrl, image.attribution) else image
    ChatBubble(fromPip = true, bg = Color.White) {
        Column {
            PostcardImageFrame(
                shown,
                // S128 — **the covered picture is actually covered now** (user, playtest).
                //
                // It was not. `UNIT_IMAGE_BLUR_WIDTH` went 64 -> 12 at S126 so the source would carry
                // barely more than its colour fields, with the front-end's blur taking the shape
                // away — *"neither alone was enough"*. Android had the width and none of the blur, and
                // colour survives any downscale, so a 12-px flag rendered `ContentScale.Crop` into a
                // 160.dp bubble came out an unmistakable flag. That is the exact thing the covered
                // state exists to prevent: a flag resolves the country outright, and S126's whole
                // argument is that it should be the player's CHOICE rather than an announcement.
                //
                // Seen on fixed content, not inferred — `MaskedBubblePreview` renders the real
                // Commons URL and the South African flag was fully readable under a caption offering
                // to reveal it.
                covered = revealUrl != null && !revealed,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .let { m ->
                        if (revealUrl != null && !revealed) {
                            m.clickable {
                                revealed = true
                                revealKey?.let(onReveal)
                            }
                        } else {
                            m
                        }
                    },
            )
            if (revealUrl != null && !revealed) {
                Spacer(Modifier.height(6.dp))
                // S128 — **the hint NAMES what is covered** (user, playtest). The wording is decided
                // in `commonMain` ([PhotoCover.hint]) rather than here: the unit channel degrades
                // P41 → P94 → P158 and a per-platform mapping is a second chance to call a coat of
                // arms a flag. The fallback covers a null too, which is the pre-S128 sentence.
                BasicText(
                    text = (covers ?: PhotoCover.PICTURE).hint,
                    style = TextStyle(fontSize = 12.sp, color = MUTED),
                )
            }
        }
    }
}

/**
 * S57/S62 — the framed postcard image. A visible Box behind the [AsyncImage] so a slow/failed load
 * still shows a placeholder (a bare AsyncImage renders nothing on a silent Coil failure, reading as
 * "no image"); [AsyncImage.onState] logs the outcome (tag PostcardImage) to tell a render failure from
 * an un-revealed clue. Shared by [PhotoBubble] and the reveal screen.
 */
@Composable
fun PostcardImageFrame(image: PostcardImage, modifier: Modifier = Modifier, covered: Boolean = false) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(8.dp)).background(BUTTON_BG),
        contentAlignment = Alignment.Center,
    ) {
        var failed by remember(image.url) { mutableStateOf(false) }
        AsyncImage(
            model = image.url,
            contentDescription = if (covered) "A picture Pip has not shown you yet" else "A view of where Pip went",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .let { if (covered) it.blur(COVER_BLUR, BlurredEdgeTreatment(RoundedCornerShape(8.dp))) else it },
            onState = { state ->
                when (state) {
                    is AsyncImagePainter.State.Error -> {
                        failed = true
                        Log.w("PostcardImage", "load failed: ${image.url}", state.result.throwable)
                    }
                    is AsyncImagePainter.State.Success -> Log.i("PostcardImage", "loaded: ${image.url}")
                    else -> Unit
                }
            },
        )
        // S128 — **the scrim, and it is the FLOOR rather than the effect.** `Modifier.blur` is API
        // 31+ and does nothing below that, so on 26..30 this wash is the only thing covering the
        // picture and has to work alone; above it, it is the frosting on top of a real blur.
        if (covered) Box(Modifier.matchParentSize().background(PAPER.copy(alpha = coverScrimAlpha())))
        if (failed) {
            BasicText(text = "(couldn't load the postcard)", style = TextStyle(fontSize = 12.sp, color = MUTED))
        }
    }
}

/**
 * S128 — **how hard the covered picture is washed out**, and it depends on whether the blur ran.
 *
 * `Modifier.blur` needs API 31. Below that it is a documented no-op, so a value tuned to sit on top
 * of a blur would leave 26..30 looking at the picture — and for the unit channel that picture is a
 * FLAG, which resolves the country outright. The scrim therefore carries the whole cover where the
 * blur cannot run, and only the frosting where it can.
 *
 * Stated as a branch rather than one compromise value because the two jobs are genuinely different,
 * and a single number would be too weak on one side or too opaque on the other.
 */
private fun coverScrimAlpha(): Float =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.38f else 0.88f

/**
 * S128 — the blur over an un-revealed picture, the Android half of iOS's `.blur(radius: 42)`.
 *
 * Applied to the ALREADY-TINY covered raster rather than to the sharp image, so the sharp bytes
 * still never reach the device until the player asks. That is also why the pre-31 no-op is not the
 * failure the old comment feared: the fallback renders the 12-px thumbnail, not the photograph.
 */
private val COVER_BLUR = 42.dp

