import Foundation
import Shared
import SwiftUI

/// S114 — **the SwiftUI side of the game, and the whole of its state.**
///
/// `GameSession` lives in `commonMain` and owns every rule: the ladder, the rungs, the clue budget,
/// the scoring, the recording. This holds one `GameState` and forwards intent. It deliberately
/// contains **no game logic at all** — the moment a front-end starts deciding something the engine
/// could decide, the two platforms can disagree about what the game IS, which is the S111 defect
/// (two wirings differing because nobody noticed) one layer up from where S111 found it.
///
/// The division this branch settled on: **the MEANING of a state is shared, its PRESENTATION is not.**
/// `GameState.toChatItems()` is in `commonMain` for that reason; how a bubble looks is this file's
/// business and Compose's separately, and they are free to differ.
@Observable
@MainActor
final class GameModel {

    /// The latest state the engine published. Every view reads this and nothing else.
    private(set) var state: GameState

    let session: GameSession

    /// The arm this build runs, printed in the debug strip. Games play on the platform narrator.
    let rails: ArmRails

    private let scope: Kotlinx_coroutines_coreCoroutineScope

    init(session: GameSession, rails: ArmRails, scope: Kotlinx_coroutines_coreCoroutineScope) {
        self.session = session
        self.rails = rails
        self.scope = scope
        self.state = session.state.value as! GameState
        // `StateFlow.collect` is a suspending interface method, which Kotlin/Native does not export in
        // a form Swift can call. `observeState` is the commonMain wrapper that launches the collect
        // and hands each value back through a plain callback — the same bridge the bench harness uses.
        session.observeState(scope: scope) { [weak self] newState in
            // The engine publishes from its own dispatcher; SwiftUI mutation belongs on the main actor.
            Task { @MainActor in self?.state = newState }
        }
    }

    // MARK: - Intent. Every one of these is a straight forward to the engine.

    func startNewGame() { session.startNewGame() }
    func placePin(lat: Double, lng: Double) { session.placePin(lat: lat, lng: lng) }
    func commitGuess() { session.commitGuess() }
    func askForClue() { session.askForClue() }
    func giveUp() { session.giveUp() }
    func playAgain() { session.playAgain() }

    /// S109 — a town-rung photo arrives blurred and sharpens on a tap; the record wants to know which
    /// item was revealed, because *"does revealing end the game"* is that channel's leak question.
    func recordImageReveal(qid: String) { session.recordImageReveal(qid: qid) }

    // MARK: - Reads the views want, named for what they mean rather than how they are computed.

    var chatItems: [ChatItem] { state.toChatItems() }
    var phase: Phase { state.phase }
    var isPlaying: Bool { state.phase == .asking }
    var canCommit: Bool { state.canCommit }
    var clueAvailable: Bool { state.clueAvailable }
    var guessesRemaining: Int32 { state.guessesRemaining }

    /// S115 — what the reveal says, decided in `commonMain` so both front-ends say the same thing.
    var reveal: RevealCopy? { state.revealCopy() }

    /// S115 — typed copy for a failed game. iOS used to print the raw `errorDetail` for every kind.
    var errorMessage: ErrorCopy { state.errorCopy() }

    /// S95 — **the board narrows to the finest unit the player has established.** Null until they
    /// land the country, which is the whole world and needs no framing.
    var boardFrame: MapFrame? { state.boardFrame }

    /// S106 — **how many pins the map constraint has bounced.** Any change re-frames the board, so a
    /// player told *"that's outside Iowa"* is then shown Iowa rather than left where they panned to.
    var pinRefusals: Int32 { state.pinRefusals }

    /// **The QUESTION at this rung, never the rung's name** — `Rung.name` is the answer
    /// (`Hungary` while the country is what you are hunting), and this model deliberately exposes no
    /// way to reach it. See `RungKind.huntingQuestion`.
    var huntingQuestion: String? { state.currentRung?.kind.huntingQuestion }

    /// How far down the chain the player is, for a "step 1 of 2" line.
    var rungStep: String? {
        guard state.currentRung != nil else { return nil }
        return "step \(state.rungIndex + 1) of \(state.chain.count)"
    }

    /// Where Pip actually was. The **jittered** coord, exactly as the Android screen pins it — the
    /// jitter is what stops the answer being pixel-identical to a lookup.
    var answerPin: LatLng? {
        guard let c = state.opener?.jitteredCoord else { return nil }
        return LatLng(lat: c.lat, lng: c.lng)
    }

    /// S124 — **the great-circle path, decided in `commonMain`.** The arm check, the both-pins-shown
    /// leak rail and the antimeridian split all live in `guessPathSegments`; this only hands it what
    /// the map is already showing. A Swift copy of that policy would be a second place to get it
    /// wrong, which is exactly what S114 caught.
    func pathSegments(guessPin: LatLng?, answerPin: LatLng?) -> [[LatLng]] {
        GuessScoringKt.guessPathSegments(
            guessPin: guessPin,
            answerPin: answerPin,
            enabled: state.guessPathLine
        )
    }
}
