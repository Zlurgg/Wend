import Shared
import SwiftUI

/// S114 — **the game, on iOS.**
///
/// The Android screen is the reference for what the game DOES; this is not a copy of how it looks.
/// Native front-ends over one shared engine was the Track-B shape (user, S78-close), and the point of
/// it is that each platform gets to be itself — a bottom sheet and a toolbar here, a Compose column
/// there, one `GameSession` deciding the game underneath both.
struct GameScreenView: View {

    @State var model: GameModel
    /// The bench harness is still reachable — this build is a measurement instrument as well as a game.
    @State private var showingBench = false
    /// S115 — the map's share of the play area, dragged by [SplitHandle]. Held HERE rather than in
    /// `PlayingView` so a size the player chose survives the ASKING → REVEALED change.
    ///
    /// **It starts at the MINIMUM** (user): the reading comes before the guessing. Pip's writeup is
    /// what the player works from and it is the first thing on screen, so the opening split gives it
    /// everything the split will allow and the board takes the floor. Pulling the map up is one drag,
    /// and it is a drag the player makes when they have something to say — which is exactly the
    /// moment they know how much board they want.
    @State private var mapFraction: CGFloat = SplitHandle.range.lowerBound

    var body: some View {
        NavigationStack {
            content
                .navigationTitle("Wend")
                .navigationBarTitleDisplayMode(.inline)
                .toolbar { toolbar }
                .sheet(isPresented: $showingBench) { OpenerView() }
                // S114 — `-play` sends Pip out on launch. A dev affordance, and the only way to get a
                // screenshot of the PLAYING surface without a human tap ([[feedback-harness-driving]]
                // keeps me off the buttons; this asks the engine directly instead).
                .task {
                    if ProcessInfo.processInfo.arguments.contains("-play"),
                       model.phase == .idle {
                        model.startNewGame()
                    }
                }
        }
    }

    @ViewBuilder private var content: some View {
        switch model.phase {
        case .idle:           IdleView(start: model.startNewGame)
        case .loadingOpener:  LoadingView(detail: model.state.loadingDetail)
        case .asking, .revealed: PlayingView(model: model, mapFraction: $mapFraction)
        case .error:          ErrorView(model: model)
        default:
            // BATCH / BATCH_DONE belong to the harness, not the game surface.
            LoadingView(detail: model.state.loadingDetail)
        }
    }

    @ToolbarContentBuilder private var toolbar: some ToolbarContent {
        ToolbarItem(placement: .topBarLeading) {
            // S110's rule, kept: print what the runtime RETURNED, never a compile-time constant.
            //
            // S125 — `switches`, not `label`. The toolbar renders this in about five characters, and
            // the full label put `default` and `path-askpip` on screen as the same string, `v11_…`.
            // A badge whose whole job is to say which arm is playing, and which cannot separate the
            // two arms a playtest is choosing between, has failed at the only thing it does — twice
            // (S123: 10 of 10 records on the wrong arm; S125: 4 of 4).
            Text(model.rails.switches).font(.caption2.monospaced()).foregroundStyle(.secondary)
        }
        ToolbarItem(placement: .topBarTrailing) {
            Menu {
                Button("New game", systemImage: "arrow.clockwise") { model.playAgain() }
                Button("Give up", systemImage: "flag.slash") { model.giveUp() }
                    .disabled(!model.isPlaying)
                Divider()
                Button("Bench harness…", systemImage: "wrench.and.screwdriver") { showingBench = true }
            } label: {
                Image(systemName: "ellipsis.circle")
            }
        }
    }
}

// MARK: - Phases

private struct IdleView: View {
    let start: () -> Void
    var body: some View {
        ContentUnavailableView {
            Label("Pip is ready to go out", systemImage: "figure.walk.departure")
        } description: {
            Text("Pip goes somewhere in the world and writes about the day. Read it, then guess where.")
        } actions: {
            Button("Send Pip out", action: start).buttonStyle(.borderedProminent)
        }
    }
}

private struct LoadingView: View {
    let detail: String?
    var body: some View {
        VStack(spacing: 12) {
            ProgressView()
            if let detail, !detail.isEmpty {
                Text(detail).font(.footnote).foregroundStyle(.secondary)
                    .multilineTextAlignment(.center)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}

private struct ErrorView: View {
    let model: GameModel
    var body: some View {
        // S115 — the typed copy per `ErrorKind`, shared with Android. This printed the raw
        // `errorDetail` for every kind before, which is the engine's string and not a sentence.
        let copy = model.errorMessage
        ContentUnavailableView {
            Label(copy.headline, systemImage: "exclamationmark.triangle")
        } description: {
            if let detail = copy.detail, !detail.isEmpty { Text(detail) }
        } actions: {
            Button("Try another place") { model.playAgain() }.buttonStyle(.borderedProminent)
        }
    }
}

/// The playing surface: the conversation, the map, and the two things a player can do.
private struct PlayingView: View {
    let model: GameModel
    @Binding var mapFraction: CGFloat

    private var revealed: Bool { model.phase == .revealed }

    var body: some View {
        // The map is a fixed sibling of the thread, not a child of it — the thread is the only
        // scroller. Its height is a FRACTION of what it is given rather than S114's flat 260 pt: the
        // board is the surface the player answers on, and 260 pt on a 6.3" phone was a strip too
        // short to hold the world (the first MapLibre render put Australia off the bottom edge).
        //
        // S115 — and the fraction is now the PLAYER'S, via [SplitHandle]. The kickoff left the
        // draggable split as a decide and the playtest decided it: *"no way of resizing map"* (user).
        // The floor is only where it starts. Android splits 55/45 in the MAP's favour and puts it on
        // top; this starts the other way round entirely, because the map stays at the bottom here and
        // the surface above it is the one the player reads before they have anything to guess with.
        GeometryReader { geo in
            VStack(spacing: 0) {
                // S115 — where Pip was and how close you got, above the thread. The map keeps the
                // whole of its own space underneath: the two pins side by side ARE the payoff, so
                // nothing is allowed to sit on top of them.
                if revealed, let reveal = model.reveal {
                    RevealSummaryView(copy: reveal)
                    Divider()
                }

                ChatThreadView(items: model.chatItems, onReveal: model.recordImageReveal)
                    .frame(maxHeight: .infinity)

                // Not a `Divider`. The playtest read a one-pixel line as no boundary at all — *"no
                // clear break between map and text … it looks like the text goes under"* (user).
                SplitHandle(mapFraction: $mapFraction, available: geo.size.height)

                GuessMapView(
                    guessPin: model.state.guessPin,
                    answerPin: revealed ? model.answerPin : nil,
                    onTap: revealed ? nil : { lat, lng in model.placePin(lat: lat, lng: lng) },
                    // S95/S106 — fit-on-advance, and the re-fit on a refused pin. NOT in the kickoff's
                    // table of unported surfaces, which is why it is worth naming: it is a settled
                    // game mechanic carried on shared state that the S114 port simply did not read,
                    // so iOS was playing without the board ever narrowing to the unit just earned.
                    fitFrame: revealed ? nil : model.boardFrame,
                    refitToken: model.pinRefusals,
                    // S124 — the path needs BOTH pins, and the answer pin exists only once
                    // `revealed`, so the same expression that hides the answer hides the line. It is
                    // passed the pins the map is drawing, never the state's own answer.
                    pathSegments: model.pathSegments(
                        guessPin: model.state.guessPin,
                        answerPin: revealed ? model.answerPin : nil
                    )
                )
                .frame(height: geo.size.height * mapFraction)

                controls
            }
        }
    }

    @ViewBuilder private var controls: some View {
        if revealed {
            Button("Play again") { model.playAgain() }
                .buttonStyle(.borderedProminent)
                .frame(maxWidth: .infinity)
                .padding()
                .background(.bar)
        } else {
            // Three flexible items in one HStack squeezed the buttons until "Commit" hyphenated.
            // The status is an OVERLAY instead: it is centred on the bar rather than competing with
            // the buttons for width, and the buttons get to size to their own labels.
            HStack {
                Button {
                    model.askForClue()
                } label: {
                    Label("Ask Pip", systemImage: "questionmark.bubble").lineLimit(1)
                }
                .buttonStyle(.bordered)
                .disabled(!model.clueAvailable || model.state.clueRequested)

                Spacer(minLength: 0)

                Button {
                    model.commitGuess()
                } label: {
                    Label("Commit", systemImage: "mappin.and.ellipse").lineLimit(1)
                }
                .buttonStyle(.borderedProminent)
                .disabled(!model.canCommit)
            }
            .overlay {
                if let question = model.huntingQuestion {
                    // What the player is being ASKED, and how much rope is left at this rung. Never
                    // the rung's name — that is the answer.
                    VStack(spacing: 1) {
                        Text(question).font(.caption.weight(.medium))
                        Text("\(model.guessesRemaining) left").font(.caption2).foregroundStyle(.secondary)
                    }
                    .allowsHitTesting(false)
                }
            }
            .padding(.horizontal).padding(.vertical, 10)
            .background(.bar)
        }
    }
}
