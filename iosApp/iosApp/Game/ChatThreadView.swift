import Shared
import SwiftUI

/// S114 — **the conversation with Pip, rendered natively.**
///
/// The list of bubbles is decided in `commonMain` (`GameState.toChatItems()`), so this file never
/// asks *what should be shown* — only *how it should look*. That split is what lets the two
/// front-ends look completely different without ever disagreeing about the game.
struct ChatThreadView: View {

    let items: [ChatItem]
    /// Called when a blurred town photo is tapped, with the item's QID for the record.
    let onReveal: (String) -> Void

    /// How many bubbles the thread has already settled on, so the FIRST fill does not scroll.
    ///
    /// S115 — the S114 port dropped this guard and it is the reason the opener read as running under
    /// the map: Android skips the initial 0 → N fill deliberately, because *"the opener arrives as
    /// several bubbles at once and auto-scrolling to its last line would hide the start of the
    /// opener — the thing you most want to read first"* (S62). Without it iOS landed the player
    /// halfway down their own opener with a bubble clipped at the map edge.
    ///
    /// A mechanical port's failure mode is a value that changes and still compiles (S111), and a
    /// dropped guard is that with nothing to compile at all.
    @State private var settledCount = 0

    var body: some View {
        ScrollViewReader { proxy in
            ScrollView {
                LazyVStack(alignment: .leading, spacing: 10) {
                    ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                        row(for: item).id(index)
                    }
                }
                .padding(.horizontal, 14)
                .padding(.vertical, 12)
            }
            // The view is built with the opener's bubbles already in hand — the phase only flips to
            // ASKING once they exist — so `onChange` never fires for the initial fill and this is
            // where the count has to be seeded. Without it the FIRST clue would be skipped too.
            .onAppear { settledCount = items.count }
            .onChange(of: items.count) { _, count in
                defer { settledCount = count }
                // Follow the conversation as it GROWS. A new clue or verdict should not require a
                // scroll to read — but the opener is not growth, it is the starting position.
                guard settledCount > 0, count > settledCount else { return }
                withAnimation(.easeOut(duration: 0.25)) {
                    proxy.scrollTo(count - 1, anchor: .bottom)
                }
            }
        }
    }

    @ViewBuilder
    private func row(for item: ChatItem) -> some View {
        // Kotlin's sealed interface exports as a protocol with one class per case, so the render is a
        // cast ladder. Order matters only for readability — the cases are disjoint.
        switch item {
        case let it as ChatItemPipText:      PipBubble(text: it.text)
        case let it as ChatItemPipPhoto:     PhotoBubble(item: it, onReveal: onReveal)
        case let it as ChatItemPlayerPin:    PlayerBubble(label: it.label)
        case let it as ChatItemVerdict:      VerdictBubble(item: it)
        case let it as ChatItemLadderStep:   LadderStepBubble(text: it.text)
        case is ChatItemTyping:              TypingBubble()
        default:                             EmptyView()
        }
    }
}

// MARK: - Bubbles

/// Pip's prose — an opener paragraph or a text clue.
private struct PipBubble: View {
    let text: String

    private var isMasked: Bool { text.contains(maskGlyph) }

    var body: some View {
        Group {
            if isMasked {
                // S126 — the covered run is DRAWN, not typed. See [MaskedRunRenderer].
                //
                // **`.textSelection` is deliberately absent here, and that is load-bearing.** A
                // selectable Text renders through the selectable-text path, which never reaches a
                // custom `TextRenderer` — so the first cut, which set `.textSelection(.enabled)` on
                // the whole bubble, silently drew the raw glyphs and looked exactly like the solid
                // bar it was replacing. The renderer only runs when SwiftUI owns the drawing.
                maskedRuns(of: text)
                    .textRenderer(MaskedRunRenderer())
            } else {
                // The common path is untouched: no custom renderer, and selection as it always was.
                Text(text).textSelection(.enabled)
            }
        }
        .font(.body)
        .padding(.horizontal, 14).padding(.vertical, 10)
        .background(.regularMaterial, in: .rect(cornerRadius: 18))
        .frame(maxWidth: 300, alignment: .leading)
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

// MARK: - The mask, as something drawn rather than typed

/// The character `maskForbidden` writes. `MASK_BLOCK` is three of these; matching on the GLYPH rather
/// than on the three-character string means an adjacent pair of covered phrases still reads as one
/// run, and a change to `MASK_BLOCK`'s length does not silently stop this from finding anything.
private let maskGlyph: Character = "█"

/// Marks the runs of [maskGlyph] so [MaskedRunRenderer] can find them again after layout.
private struct MaskedRun: TextAttribute {}

/// Splits `s` into plain and covered runs, tagging the covered ones.
///
/// Concatenation rather than `AttributedString` because the attribute has to survive into
/// `Text.Layout`, and `Text.customAttribute` is what carries a `TextAttribute` through.
private func maskedRuns(of s: String) -> Text {
    var out = Text(verbatim: "")
    var plain = ""
    var i = s.startIndex
    while i < s.endIndex {
        guard s[i] == maskGlyph else {
            plain.append(s[i]); i = s.index(after: i); continue
        }
        if !plain.isEmpty { out = out + Text(verbatim: plain); plain = "" }
        var j = i
        while j < s.endIndex, s[j] == maskGlyph { j = s.index(after: j) }
        out = out + Text(verbatim: String(s[i..<j])).customAttribute(MaskedRun())
        i = j
    }
    if !plain.isEmpty { out = out + Text(verbatim: plain) }
    return out
}

/// S126 — **the covered term as a frosted, rounded block instead of three solid glyphs** (user,
/// playtest).
///
/// The policy is unchanged and stays in `commonMain`: `maskForbidden` still writes `MASK_BLOCK`, the
/// record still stores it, and every leak counter still reads the same string. This is presentation
/// only — S114's rule, share the MEANING of a state and never its presentation — so Android is free
/// to draw the same state differently, and does, being untouched.
///
/// Solid `███` read as damage: a hard black bar looks like the text was destroyed, which is exactly
/// the impression the mask exists to avoid. A rounded, blurred block reads as *something is here and
/// you have not earned it yet*, which is what is true.
///
/// **The block's width is the glyphs' width, and that is deliberate.** `MASK_BLOCK` is a fixed three
/// characters whatever the covered phrase was, so the pill cannot leak the length of the answer —
/// drawing over the run's own typographic bounds keeps that property rather than reintroducing it.
private struct MaskedRunRenderer: TextRenderer {
    func draw(layout: Text.Layout, in context: inout GraphicsContext) {
        for line in layout {
            for run in line {
                guard run[MaskedRun.self] != nil else {
                    context.draw(run)
                    continue
                }
                let bounds = run.typographicBounds
                // Tight to the glyphs horizontally, and to the x-height band vertically, so the pill
                // sits on the line like a word rather than like a highlighted row.
                let rect = CGRect(
                    x: bounds.rect.minX - 1,
                    y: bounds.rect.minY + bounds.rect.height * 0.14,
                    width: bounds.rect.width + 2,
                    height: bounds.rect.height * 0.72
                )
                // A `GraphicsContext` filter applies to a LAYER's contents, not to a bare `fill`,
                // so the fill goes inside `drawLayer`. Set the filter and fill directly and the
                // filter is simply never crossed — hard edges, no frosting.
                var frosted = context
                frosted.addFilter(.blur(radius: 5))
                frosted.drawLayer { layer in
                    layer.fill(
                        Path(roundedRect: rect, cornerRadius: rect.height * 0.45),
                        with: .color(.primary.opacity(0.40))
                    )
                }
            }
        }
    }
}

/// The player's committed guess — "📍 France?" once reverse-geocoded, "📍 Here?" until then.
private struct PlayerBubble: View {
    let label: String?
    var body: some View {
        Label(label.map { "\($0)?" } ?? "Here?", systemImage: "mappin.circle.fill")
            .font(.body.weight(.medium))
            .foregroundStyle(.white)
            .padding(.horizontal, 14).padding(.vertical, 10)
            .background(Color.accentColor, in: .rect(cornerRadius: 18))
            .frame(maxWidth: .infinity, alignment: .trailing)
    }
}

/// Pip's reply to a guess. Geometry owns the band and the km; the model only picks the wording
/// ([[e2b-voice-not-referee]]), so the arrow here is drawn from the bearing, never from the text.
private struct VerdictBubble: View {
    let item: ChatItemVerdict
    var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: 8) {
            if let text = item.text {
                Text(text).font(.body)
                if let bearing = item.bearingDeg?.doubleValue {
                    Image(systemName: "location.north.fill")
                        .font(.caption)
                        .rotationEffect(.degrees(bearing))
                        .foregroundStyle(.secondary)
                        .accessibilityLabel("towards Pip")
                }
            } else {
                // The async resolve is still in flight.
                Text("Pip is thinking…").font(.body).foregroundStyle(.secondary)
            }
        }
        .padding(.horizontal, 14).padding(.vertical, 10)
        .background(item.isWin ? AnyShapeStyle(.tint.opacity(0.22)) : AnyShapeStyle(.regularMaterial),
                    in: .rect(cornerRadius: 18))
        .frame(maxWidth: 300, alignment: .leading)
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

/// S94/S95 — structural feedback about the BOARD: a conceded rung, or a pin refused for sitting
/// outside a unit already established. Deliberately not a verdict — there is no warmth or distance.
private struct LadderStepBubble: View {
    let text: String
    var body: some View {
        Text(text)
            .font(.callout)
            .foregroundStyle(.secondary)
            .padding(.horizontal, 14).padding(.vertical, 8)
            .background(.quaternary, in: .capsule)
            .frame(maxWidth: .infinity, alignment: .center)
    }
}

private struct TypingBubble: View {
    @State private var phase = 0.0
    var body: some View {
        HStack(spacing: 4) {
            ForEach(0..<3, id: \.self) { i in
                Circle().frame(width: 6, height: 6)
                    .foregroundStyle(.secondary)
                    .opacity(phase == Double(i) ? 1 : 0.3)
            }
        }
        .padding(.horizontal, 14).padding(.vertical, 12)
        .background(.regularMaterial, in: .rect(cornerRadius: 18))
        .frame(maxWidth: .infinity, alignment: .leading)
        .task {
            // A cosmetic loop; it stops when the bubble leaves the thread.
            while !Task.isCancelled {
                try? await Task.sleep(for: .milliseconds(350))
                phase = (phase + 1).truncatingRemainder(dividingBy: 3)
            }
        }
        .accessibilityLabel("Pip is typing")
    }
}

/// Pip's photo. S109 — a town-rung item photo arrives **blurred** and swaps to the sharp image on a
/// tap; the opener's postcard and the unit image carry no `revealUrl` and render as plain pictures.
private struct PhotoBubble: View {
    let item: ChatItemPipPhoto
    let onReveal: (String) -> Void
    @State private var revealed = false

    private var url: URL? {
        URL(string: revealed ? (item.revealUrl ?? item.image.url) : item.image.url)
    }

    var body: some View {
        // S115 — not `AsyncImage`: it cannot carry the Wikimedia `User-Agent`, and its failure case
        // cannot say WHY. See [RemoteImageView].
        RemoteImageView(url: url) { image in
            image.resizable().scaledToFill()
                // S126 — **the covered state is a real blur, not just a small raster** (user,
                // playtest). The first cut relied on the thumbnail width alone and the flag was
                // still obvious: downscaling destroys DETAIL, and a flag has almost none — its whole
                // content is a few large colour fields, and colour survives any downscale. Only a
                // render-side blur takes the SHAPE away.
                //
                // `opaque: true` because the default samples transparency in from outside the
                // bounds, which would fade the picture's own edges to nothing inside the rounded
                // clip and undo the S125 hairline.
                .blur(radius: covered ? 42 : 0, opaque: true)
        } failure: { reason in
            // S108 — an image channel fails INVISIBLY; no text counter can see it. Say so on screen,
            // and say what happened, or the next one has to be reasoned about from a screenshot.
            Label("picture didn't load — \(reason)", systemImage: "photo.badge.exclamationmark")
                .font(.caption).foregroundStyle(.secondary)
                .frame(maxWidth: .infinity, minHeight: 120)
        }
        .frame(maxWidth: 300, maxHeight: 220)
        .clipShape(.rect(cornerRadius: 18))
        // S125 — **a hairline edge, because a picture with white in it has no edge of its own.** The
        // unit-rung clue is often a FLAG, and the ones with a white field (Indonesia, Japan, Poland)
        // bled into the thread background with no boundary at all (user, playtest). `.separator` is
        // semantic, so it stays correct when the thread is dark and the flag is not.
        .overlay { RoundedRectangle(cornerRadius: 18).strokeBorder(.separator, lineWidth: 1) }
        .overlay(alignment: .bottomTrailing) { blurHint }
        .frame(maxWidth: .infinity, alignment: .leading)
        .onTapGesture { reveal() }
        .accessibilityAddTraits(canReveal ? .isButton : [])
    }

    private var canReveal: Bool { item.revealUrl != nil && !revealed }

    /// Whether this picture is still holding something back. Identical to [canReveal] today and named
    /// separately because they answer different questions — one is *can the player act*, the other is
    /// *is the image covered* — and a bubble with no `revealUrl` must render sharp, not blurred.
    private var covered: Bool { canReveal }

    /// S128 — **the hint names what the tap will show** (user, playtest).
    ///
    /// The wording comes from `commonMain` (`PhotoCover.hint`) rather than being written here, for
    /// `RungKind.huntingQuestion`'s reason: the unit channel degrades `P41 → P94 → P158`, and a
    /// front-end that mapped that itself is a second chance to call a coat of arms a flag.
    ///
    /// The playtest was on ANDROID, and the fix lands on both because the defect is shared: the
    /// covered flag is a 12-px raster, so *"tap to look closer"* invites a look at something the
    /// player cannot see is a flag. This side blurs on top of that raster and is the less bad of the
    /// two; the sentence was still not saying what was on offer.
    @ViewBuilder private var blurHint: some View {
        if canReveal {
            Label(item.covers?.hint ?? PhotoCover.picture.hint, systemImage: "eye")
                .font(.caption2).padding(6)
                .background(.thinMaterial, in: .capsule)
                .padding(8)
        }
    }

    private func reveal() {
        guard canReveal else { return }
        revealed = true
        if let key = item.revealKey { onReveal(key) }
    }
}
