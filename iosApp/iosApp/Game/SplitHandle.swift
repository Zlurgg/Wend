import SwiftUI

/// S115 — **the boundary between the thread and the map, made into a thing you can grab.**
///
/// The playtest asked for three things here and they turned out to be one: *"no clear break between
/// map and text"*, *"no way of resizing the map"*, and *"it looks like the text goes under"* (user).
/// A one-pixel `Divider` answers none of them. A bar with a grip answers all three at once — it reads
/// as a hard edge, it says *drag me*, and it is what does the dragging.
///
/// Android's equivalent is `ResizableSplit`, which the S115 kickoff listed as a **decide** — *"a fixed
/// 260 pt map may be right on iOS; the playtest says"*. The playtest said.
///
/// The clamp is this file's own rather than Android's 30–80%: the map sits BELOW the thread here, so
/// the fraction being clamped means something different, and a map dragged to nothing is a game with
/// no board.
struct SplitHandle: View {

    /// The fraction of the available height given to the map, clamped to [Self.range].
    @Binding var mapFraction: CGFloat
    /// The height the fraction is a fraction OF, so a drag in points becomes a change in fraction.
    let available: CGFloat

    static let range: ClosedRange<CGFloat> = 0.25...0.75

    /// The fraction the drag started from. Nil between drags — a drag translation is cumulative from
    /// its own start, so reading the live fraction each frame would compound it.
    @State private var dragOrigin: CGFloat?

    var body: some View {
        ZStack {
            Rectangle().fill(.bar)
            Capsule()
                .fill(.tertiary)
                .frame(width: 44, height: 5)
        }
        .frame(height: 26)
        .overlay(alignment: .top) { Divider() }
        .overlay(alignment: .bottom) { Divider() }
        // The grip is 5 pt tall and the bar is 26; without this the hit area would be the grip.
        .contentShape(.rect)
        .gesture(
            DragGesture(minimumDistance: 1)
                .onChanged { value in
                    guard available > 0 else { return }
                    let origin = dragOrigin ?? mapFraction
                    dragOrigin = origin
                    // The map is BELOW: dragging the handle UP (negative translation) makes it taller.
                    let moved = origin - value.translation.height / available
                    mapFraction = min(max(moved, Self.range.lowerBound), Self.range.upperBound)
                }
                .onEnded { _ in dragOrigin = nil }
        )
        .accessibilityElement()
        .accessibilityLabel("Resize the map")
        .accessibilityAdjustableAction { direction in
            let step: CGFloat = direction == .increment ? 0.05 : -0.05
            mapFraction = min(max(mapFraction + step, Self.range.lowerBound), Self.range.upperBound)
        }
    }
}
