import Shared
import SwiftUI

/// S115 — **the reveal, which S114's port left saying only "Play again".**
///
/// Where Pip actually was and how close the player got. WHAT it says is `GameState.revealCopy()` in
/// `commonMain`, shared with the Compose surface; this file decides only how it looks.
///
/// It is a band above the thread rather than Android's `RevealDialog`, deliberately. A modal that has
/// to be dismissed before the player can look at the map is the wrong shape for the payoff — the
/// green pin next to the red one IS the reveal, and a sheet sits on top of it. Android pops the
/// dialog *and* renders a summary band underneath; iOS keeps the band and drops the dialog.
struct RevealSummaryView: View {

    let copy: RevealCopy

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(copy.headline)
                .font(.footnote)
                .foregroundStyle(.secondary)
            Text(copy.anchorLabel)
                .font(.title2.weight(.bold))
                .lineLimit(2)
                .minimumScaleFactor(0.7)
            // S116 — above the distance, because it is what explains a guess pin and an answer pin
            // sitting 30 km apart under a headline that says "You got it!". Primary colour, unlike
            // the distance beneath it: this one is the reason, not a footnote.
            if let foundVia = copy.foundVia {
                Text(foundVia)
                    .font(.caption)
            }
            if let closest = copy.closest {
                Text(closest)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(.bar)
    }
}
