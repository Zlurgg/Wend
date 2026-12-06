import SwiftUI
import Shared

// S111 — the Compose-Multiplatform template's `ComposeView`/`MainViewControllerKt` is gone. Track-B's
// stated shape is NATIVE front-ends (user, S78-close), so the iOS front-end is SwiftUI over the
// exported `Shared` framework, not a Compose surface hosted in a UIViewControllerRepresentable.
//
// S114 — **and now it is a game, not only a harness.** One build, two faces: `-autorun` keeps the
// measurement instrument that S112–S114 run on, and everything else opens the game. That the bench
// and the product are the same binary is the point of this repo — the app IS the test bench.
struct ContentView: View {

    @State private var engine = Engine()

    private var isHarnessRun: Bool {
        ProcessInfo.processInfo.arguments.contains("-autorun")
    }

    var body: some View {
        if isHarnessRun {
            OpenerView()
        } else {
            GameScreenView(model: GameModel(session: engine.session,
                                            rails: engine.rails,
                                            scope: engine.scope))
        }
    }
}
