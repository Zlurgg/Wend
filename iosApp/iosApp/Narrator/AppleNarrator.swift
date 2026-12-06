import Foundation
import FoundationModels
import Shared

/// S111 — the iOS half of the S75 narrator seam, and the point of the whole session.
///
/// `PlaceNarrator` is a Kotlin `interface` in `commonMain`. Kotlin/Native exports it as an
/// Objective-C protocol, so **this is a Swift class conforming to it** — no `expect`/`actual`, no
/// cinterop, no Kotlin binding to FoundationModels. The shared engine holds a `PlaceNarrator` and
/// cannot tell that the object on the other side of the call is Swift.
///
/// Apple's split maps onto ours exactly, which is why the seam needed no reshaping: `instructions`
/// is our `system`, `prompt` is our `user`. ML Kit's beta2 had no system channel at all and forced a
/// concatenation (S110); this does not.
final class AppleNarrator: NSObject, PlaceNarrator {

    /// S113 — **sample, or run argmax?** Comes from `ArmRails.sampled`, so a record always says which
    /// decoder produced it. See that field for why this is an arm rather than a setting.
    private let sampled: Bool

    /// S113 — from `ArmRails.temperature`. `0.5` is Bonsai's borrowed constant and the default;
    /// see that field for why a lower temperature is the wrong direction for this arm's failure.
    private let temperature: Double

    /// S117 — **which sampling mode**, from `ArmRails.samplingMode`. Taken as a plain `Bool` rather
    /// than the exported Kotlin enum so this file has no opinion about how that enum bridges; the
    /// arm is resolved once, in Kotlin, and both platforms still name it identically.
    ///
    /// `false` is `top: 20` — Bonsai's `TOP_K` and every sampled Apple number since S113. `true` is
    /// `probabilityThreshold: 0.9` — Bonsai's `TOP_P`, the half of its sampler that was dropped when
    /// this arm was wired, never run on this model.
    private let nucleus: Bool

    init(sampled: Bool = false, temperature: Double = 0.5, nucleus: Bool = false) {
        self.sampled = sampled
        self.temperature = temperature
        self.nucleus = nucleus
        super.init()
    }

    /// **No cached session.** S111 shipped one and it was wrong three ways at once, all invisible
    /// until the third run: a `LanguageModelSession` accumulates a TRANSCRIPT, so reusing it meant
    /// (1) run 2's opener was generated with run 1's place still in context — silent contamination
    /// no counter would have caught, (2) the transcript grew past the 4,096-token window and run 3
    /// simply failed, and (3) `instructions` were taken from the FIRST call only, so a later
    /// `clue()` would have run under the OPENER's system prompt.
    ///
    /// `PlaceNarrator`'s contract is stateless per call — it passes `system` and `user` on every
    /// call precisely because each generation is self-contained, and `BonsaiNarrator` is stateless.
    /// A session-based API makes it easy for an implementer to break that silently, which is the
    /// seam lesson worth carrying to Track-B.

    // S119 — **"on-device" is a claim, and under the simulator it is the wrong one.** Apple states
    // that *"simulators use the host Mac's model and ML stack for inference"* (WWDC25), so a
    // simulator run executes the HOST macOS asset on the Mac's silicon. The whole S111–S119 arc was
    // measured that way while every record said `iPhone 17 Pro`, which made a Mac cost figure read
    // as a phone one — the error S110 exists to prevent, arriving in a different field.
    var backend: String {
        switch SystemLanguageModel.default.availability {
        case .available:
            return AppleNarrator.isSimulator
                ? "Apple on-device (FoundationModels) — SIMULATOR, host macOS asset on Mac silicon"
                : "Apple on-device (FoundationModels)"
        case .unavailable(let reason): return "UNAVAILABLE — \(reason)"
        @unknown default: return "UNAVAILABLE — unknown case"
        }
    }

    /// Set by CoreSimulator and by nothing else, so it answers at runtime — the axis that matters,
    /// because the thing being labelled is a record written at runtime.
    static var isSimulator: Bool {
        ProcessInfo.processInfo.environment["SIMULATOR_DEVICE_NAME"] != nil
    }

    /// Apple does not expose a model identifier, so this names the API, not a model we checked for.
    var modelName: String { "Apple SystemLanguageModel.default" }

    /// Empty by the interface's own contract: a PLATFORM model has no file we ship or can point at.
    var modelPath: String { "" }

    /// **S110's asymmetry, now applied to this arm: print what was verified, or say nothing was.**
    ///
    /// `BonsaiNarrator` may name itself because `backend` is set by a load that happened. Nothing
    /// here loaded anything — `SystemLanguageModel` exposes `availability`, `isAvailable` and
    /// `supportedLanguages`, and **no version identifier at all**, while the asset itself
    /// (`com_apple_MobileAsset_UAF_FM_GenerativeModels`) is SIP-protected and unreadable.
    ///
    /// So this was `nil`, and `nil` is what let 552 records carry `model_version: null` while being
    /// read as measurements of one fixed generator. **They are not**: the weights ship and update
    /// with the OS, and under the simulator they come from the HOST macOS release — a different
    /// train from the simulated iOS. Saying UNVERIFIED out loud is the whole fix; inventing a
    /// version would be worse than the silence it replaces.
    var modelVersion: String? {
        AppleNarrator.isSimulator
            ? "UNVERIFIED — no version exposed; simulator, so the asset is the HOST macOS one"
            : "UNVERIFIED — no version exposed by SystemLanguageModel; ships and updates with the OS"
    }

    // S112 — **the per-surface caps, matched to the Bonsai arm** (`NarratorBudgets`, commonMain).
    //
    // S111 passed no `maximumResponseTokens` at all while `BonsaiNarrator` capped every surface, and
    // that single unmatched axis cost two of ten games: Bilbao and Washington, D.C./Shaw filled the
    // 4,096-token context to 4,089 and 4,090 **after 38 seconds** — a runaway generation, not an
    // oversized prompt (theirs were 7,150 and 6,485 chars, both smaller than a prompt that played).
    // Nothing was there to stop the model writing.
    //
    // This is harness alignment, not a rail: generation policy is the thing both arms must share.

    // **The opener gets HEADROOM, not Bonsai's 400.** Matching the Bonsai cap fixed the two runaway
    // games and then cut 3 of 20 openers off mid-sentence — a model that does not have Bonsai's
    // won't-stop failure being held to the constant that exists to treat it. `headroomCap` gives the
    // whole remaining window instead, which on a real prompt is 4–6× that. The cap's job here is to
    // stop a runaway, not to set a length.
    //
    // The verdict and clue keep the shared budgets: those are SURFACE definitions — a warmer/colder
    // line is one sentence and a clue is a sentence or two on any model — not compensation for a
    // model that rambles. Both are far below the window, so neither is a limit in practice.

    func opener(system: String, user: String, seed: Int32) async throws -> NarratorResult {
        let cap = NarratorBudgets.shared.headroomCap(promptChars: Int32(system.count + user.count))
        return try await generate(system: system, user: user, seed: seed, maxTokens: cap)
    }

    func verdict(system: String, user: String, seed: Int32) async throws -> NarratorResult {
        try await generate(system: system, user: user, seed: seed,
                           maxTokens: NarratorBudgets.shared.VERDICT_MAX_TOKENS)
    }

    func clue(system: String, user: String, seed: Int32) async throws -> NarratorResult {
        try await generate(system: system, user: user, seed: seed,
                           maxTokens: NarratorBudgets.shared.CLUE_MAX_TOKENS)
    }

    /// **`seed` is honoured under sampling and unused under greedy** — S113 acted on the correction
    /// this comment used to only describe.
    ///
    /// S111 wrote *"`GenerationOptions` has no seed"* and drew a standing rule from it: every retry
    /// on this arm is byte-identical, so the leak retry, the viability retry and best-of-N are all
    /// inert. The measurement was right; **the premise is false.**
    /// `GenerationOptions.SamplingMode.random(top:seed:)` and `.random(probabilityThreshold:seed:)`
    /// both take one. The seedless-ness is a property of `.greedy`, which is what S111 CHOSE.
    ///
    /// Three things followed, and `ArmRails.sampled` is the arm that tests them:
    ///
    ///  1. **The retries are not inherently inert** — they are inert under greedy decoding, which is
    ///     why `"sampled"` turns them back ON (`armRailsNamed`, GameEngine.kt).
    ///  2. **The arms were unmatched on decoding.** `BonsaiNarrator` samples (`temp 0.5, top_k 20,
    ///     top_p 0.9`); greedy is argmax. That is a bigger difference than any prompt rail.
    ///  3. **Greedy plausibly explains the degenerate repetition** S111 read as a model property —
    ///     Miryang's *"I saw the valley, and I felt the cold / I saw the stream, and I felt the
    ///     cold / …"* is the classic argmax loop.
    ///
    /// **What the sampler does NOT buy: an exit from every loop.** A two-game smoke at the S112 close
    /// found a 52× sentence repeat surviving `.random(top: 20)` at temperature 0.5 — top-k does not
    /// help when the attractor still dominates the sampled twenty. And **Apple exposes no repetition
    /// penalty**: `GenerationOptions` is `sampling`, `temperature`, `maximumResponseTokens`, and
    /// nothing else. That is a breakpoint-map entry, not a gap to work around here.
    ///
    /// Greedy stays reachable because every S112 number was taken under it, so it is the only honest
    /// baseline for a sampled arm to be read against.
    private func generate(system: String, user: String, seed: Int32,
                          maxTokens: Int32) async throws -> NarratorResult {
        // Fresh every call. See the note above.
        let session = LanguageModelSession(instructions: system)
        // S113 — the seed is HONOURED under sampling and unused under greedy, which is the honest
        // shape: `.random(top:seed:)` takes one, so a sampled generation is still exactly reproducible
        // and the engine's retry rails become real for the first time on this arm. `top: 20` matches
        // `BonsaiNarrator.TOP_K`; the temperature already matched.
        // S117 — the MODE is an arm. Apple's `SamplingMode` is an either/or where Bonsai runs top-k
        // and top-p together, so `top: 20` was never "the Apple setting" — it is half of another
        // model's, carried over unexamined. Both constants come from Kotlin so the two arms differ in
        // the MODE and not in a second number as well.
        let sampling: GenerationOptions.SamplingMode? = {
            guard sampled else { return nil }
            let s = UInt64(bitPattern: Int64(seed))
            return nucleus
                ? .random(probabilityThreshold: ArmRailsKt.SAMPLING_NUCLEUS_P, seed: s)
                : .random(top: Int(ArmRailsKt.SAMPLING_TOP_K), seed: s)
        }()
        let opts = GenerationOptions(
            sampling: sampling ?? .greedy,
            temperature: temperature,
            maximumResponseTokens: Int(maxTokens),
        )
        let t0 = Date()
        do {
            let r = try await session.respond(to: user, options: opts)
            let ms = Int64(Date().timeIntervalSince(t0) * 1000)
            NSLog("I/AppleNarrator: %d chars in %lld ms (cap %d tok, prompt %d chars)",
                  r.content.count, ms, maxTokens, system.count + user.count)
            return NarratorResult(
                text: r.content,
                durationMs: ms,
                tokensPerSec: -1,      // the interface's "unknown"; Apple reports no token counts
                promptTokens: 0,
                promptMs: 0,
                genTokens: 0
            )
        } catch let error as LanguageModelSession.GenerationError {
            // NAME the failure mode. "exceeded the context window" and "the guardrail refused" are
            // different findings about the arm, and a generic error string would merge them — the
            // arm plan pre-registers refusal rate as its own row.
            let ms = Int64(Date().timeIntervalSince(t0) * 1000)
            let kind = Self.describe(error)
            // LOG it. S111 lost a Salvador failure because the error went to the UI status and
            // nowhere else: the log showed a prompt built, then 41 s, then nothing. A failure that
            // leaves no line cannot be counted, and this arm's failure RATE is a pre-registered row.
            NSLog("E/AppleNarrator: %@ after %lld ms — %@", kind, ms, String(describing: error))
            throw AppleNarratorError(kind: kind, underlying: error)
        } catch {
            // Anything not a GenerationError — cancellation, an XPC drop, an unmapped case. Named
            // separately so it is never silently filed as a refusal.
            let ms = Int64(Date().timeIntervalSince(t0) * 1000)
            NSLog("E/AppleNarrator: NON-GENERATION FAILURE after %lld ms — %@ / %@",
                  ms, String(describing: type(of: error)), String(describing: error))
            throw error
        }
    }

    private static func describe(_ e: LanguageModelSession.GenerationError) -> String {
        switch e {
        case .exceededContextWindowSize:
            return "CONTEXT WINDOW EXCEEDED — the prompt did not fit in the model's window"
        case .guardrailViolation:
            return "REFUSED — guardrail violation"
        case .unsupportedLanguageOrLocale:
            return "REFUSED — unsupported language or locale"
        case .assetsUnavailable:
            return "UNAVAILABLE — model assets not present"
        case .decodingFailure:
            return "DECODING FAILURE"
        case .rateLimited:
            return "RATE LIMITED"
        default:
            return "GENERATION ERROR — \(e)"
        }
    }

    func cancel() {
        // Nothing to honour, and now nothing to hold either: each generation owns its own session,
        // so there is no long-lived handle to tear down. The interface's contract already allows a
        // backend that cannot interrupt — callers may only assume nothing further is issued.
    }
}

/// A named generation failure, so the UI can print WHICH way it failed rather than a generic string.
struct AppleNarratorError: LocalizedError {
    let kind: String
    let underlying: Error
    var errorDescription: String? { kind }
}
