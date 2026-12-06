import SwiftUI
import Shared

/// S111 — the iOS front-end. Two buttons, because the arm has two questions.
///
/// **One opener** is the vertical slice: does the chain work end to end. **A ladder batch** is the
/// comparable one — `GameSession.runLadderBatch` plays whole games with the scripted player,
/// generating the opener, every clue rung and both image channels, and writing the same record
/// shape Android writes. That is what makes Apple-vs-Bonsai a comparison rather than an impression:
/// same engine, same fetchers, same scripted player, one narrator swapped.
struct OpenerView: View {

    @State private var engine = Engine()
    @State private var result: OpenerSliceResult?
    @State private var status = ""
    @State private var batchLine = ""
    @State private var running = false

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {

                    // S110's rule: print what the runtime RETURNED, never a compile-time constant.
                    Text("\(engine.narrator.backend)\n[arm: \(engine.rails.label)]")
                        .font(.footnote.monospaced())
                        .foregroundStyle(.secondary)

                    HStack {
                        Button(running ? "…" : "One opener") { Task { await sendOne() } }
                            .buttonStyle(.borderedProminent)
                            .disabled(running)
                        Button(running ? "…" : "Ladder batch ×3") { runBatch(3) }
                            .buttonStyle(.bordered)
                            .disabled(running)
                    }

                    if !status.isEmpty {
                        Text(status).font(.footnote.monospaced()).foregroundStyle(.secondary)
                    }
                    if !batchLine.isEmpty {
                        Text(batchLine).font(.footnote.monospaced()).foregroundStyle(.orange)
                    }

                    if let r = result {
                        Divider()
                        // The INPUT beside the output, so a thin opener is distinguishable from a
                        // thin feed without going to the logs.
                        Text("\(r.anchorLabel)\(r.country.map { " · \($0)" } ?? "")").font(.headline)
                        Text("""
                             \(r.stops) stops · \(r.pins) pins fed (\(r.reservedPins) held for clues)
                             prompt \(r.systemChars)+\(r.userChars) chars · \(r.durationMs) ms
                             \(r.textHash)
                             """)
                            .font(.caption.monospaced())
                            .foregroundStyle(.secondary)
                        Text(r.text).font(.body).textSelection(.enabled)
                    }
                }
                .padding()
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .navigationTitle("Wend — S112")
            .task {
                engine.observe { line in batchLine = line }
                let args = ProcessInfo.processInfo.arguments
                guard args.contains("-autorun") else { return }
                // `-runs N` generates N times IN ONE PROCESS. The session-reuse bug S111 shipped was
                // invisible across separate launches and only appeared on the third generation
                // inside a single one, so the regression test has to hold the process open.
                var runs = 1
                if let i = args.firstIndex(of: "-runs"), i + 1 < args.count, let n = Int(args[i + 1]) { runs = n }
                if let i = args.firstIndex(of: "-batch"), i + 1 < args.count, let n = Int(args[i + 1]) {
                    runBatch(Int32(n))
                    return
                }
                // S112 — the place-matched pair. `-capture N` draws N random anchors and writes
                // `ab-anchors.json`; `-replay` runs every one of them through the opener under THIS
                // launch's `-arm`. Greedy + seedless means one draw per prompt is exact, so the two
                // arms differ by the prompt alone.
                if let i = args.firstIndex(of: "-capture"), i + 1 < args.count, let n = Int(args[i + 1]) {
                    running = true
                    status = "Capturing \(n) anchors to \(engine.recordsDir)"
                    engine.session.captureAnchors(count: Int32(n))
                    return
                }
                // S113 — **a FRESH random draw of openers**, the mode the next session runs in.
                // `runBatch` with no fixed list picks a new anchor per game, so no two runs share a
                // place and nothing can be tuned to a sample (user, S112-close;
                // [[feedback-fresh-anchors-each-pass]]). The frozen context does NOT fire here — it
                // is keyed on a replay — so each game also gets its own live fetch, which is correct:
                // there is nothing to hold still when there is nothing to match against.
                if let i = args.firstIndex(of: "-openers"), i + 1 < args.count, let n = Int(args[i + 1]) {
                    running = true
                    status = "Fresh opener batch x\(n) [\(engine.rails.label)] → \(engine.recordsDir)"
                    engine.session.runFreshOpeners(count: Int32(n))
                    return
                }
                // S132 — whole games over `ab-anchors.json`, every clue generated before play: the web
                // game's generation run, not a measurement. Frozen like `-replay`, so a second arm
                // over the same capture meets the same fetch.
                if args.contains("-generate") {
                    running = true
                    status = "Generating whole games over ab-anchors.json [\(engine.rails.label)] → \(engine.recordsDir)"
                    engine.session.generateCapturedLadders()
                    return
                }
                if args.contains("-replay") {
                    running = true
                    status = "Replaying ab-anchors.json [\(engine.rails.label)] → \(engine.recordsDir)"
                    engine.session.replayCapturedOpeners()
                    return
                }
                for i in 1...runs {
                    status = "run \(i)/\(runs)…"
                    await sendOne()
                }
            }
        }
    }

    private func sendOne() async {
        running = true; result = nil
        status = "Picking a place, fetching Wikivoyage, building the prompt…"
        do {
            let r = try await engine.slice.writeOne(withNearPin: true)
            result = r
            status = "\(r.modelName) · \(r.backend)"
        } catch {
            status = "FAILED — \(error.localizedDescription)"
            NSLog("E/OpenerView: run failed — %@ / %@",
                  String(describing: type(of: error)), String(describing: error))
        }
        running = false
    }

    /// Whole games — opener, ladder, clues, both image channels — recorded to Documents.
    private func runBatch(_ count: Int32) {
        running = true
        status = "Ladder batch ×\(count) — records to \(engine.recordsDir)"
        engine.session.runLadderBatch(count: count)
    }
}

/// Holds the narrator, the engine and the scope for the app's lifetime.
///
/// All of it must outlive a view update: a SwiftUI `View` is a struct rebuilt on every render, so
/// anything constructed in a property initialiser is rebuilt with it — which is why the slice's
/// last-anchor memory could never work until this existed.
@MainActor
final class Engine {
    // S113 — the narrator's DECODER comes from the arm, so a record says which one produced it.
    // `rails` is resolved first because the narrator depends on it.
    lazy var narrator = AppleNarrator(
        sampled: rails.sampled,
        temperature: rails.temperature,
        // S117 — the enum is resolved in Kotlin (`armRailsNamed`) and crosses as a Bool, so the
        // arm table stays the single place a name becomes a policy.
        nucleus: rails.samplingMode == SamplingMode.nucleus,
    )
    let recordsDir = FileRecordSinkKt.defaultRecordsDir()
    lazy var scope = GameEngineKt.defaultAppScope()
    lazy var sink = FileRecordSink(dir: recordsDir)
    lazy var slice: OpenerSlice = OpenerSlice(narrator: narrator)

    /// S112 — **which rails this launch runs**, from `-arm <name>`.
    ///
    /// Resolved in Kotlin (`armRailsNamed`) so both platforms name an arm identically, and an
    /// UNKNOWN name is fatal rather than a silent fall back to the baseline — a batch mislabelled as
    /// the baseline is the one error that would quietly corrupt the comparison.
    let rails: ArmRails = {
        let args = ProcessInfo.processInfo.arguments
        var name: String? = nil
        if let i = args.firstIndex(of: "-arm"), i + 1 < args.count { name = args[i + 1] }
        // S162 — the iOS narrator is Apple's model, so an unnamed launch plays the Apple default.
        guard let r = GameEngineKt.armRailsFor(route: ModelRoute.apple, name: name) else {
            fatalError("unknown -arm '\(name ?? "")' — see armRailsNamed in GameEngine.kt")
        }
        return r
    }()

    lazy var session: GameSession =
        GameEngineKt.standardGameSession(narrator: narrator, recorder: sink, appScope: scope, armRails: rails)

    /// Follow the batch's progress line. `StateFlow.collect` is a suspending interface method, the
    /// one shape the Objective-C export cannot carry, so Kotlin bridges it to a callback.
    func observe(_ onLine: @escaping (String) -> Void) {
        // Exported as a MEMBER of GameSession — Kotlin/Native surfaces an extension function on a
        // type as a method on it, not as a free function on the file's Kt class.
        session.observeState(scope: scope) { state in
            onLine(state.loadingDetail ?? "")
        }
    }
}
