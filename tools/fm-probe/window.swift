import Foundation
import FoundationModels

/// S112 — **where the 4,096-token window actually bites, and whether an output cap moves it.**
///
/// S111 lost 2 of 10 games to `CONTEXT WINDOW EXCEEDED` and the kickoff's fix was to cut the feed.
/// Before cutting a constant, measure the thing it is being cut to fit — and note that the two arms
/// are NOT matched on the output side: `BonsaiNarrator` caps generation at `OPENER_MAX_TOKENS = 400`
/// and `AppleNarrator` passes no `maximumResponseTokens` at all. If the window check reserves room
/// for an uncapped response, the cheapest fix is the cap, not the feed.
///
/// Bisects prompt length (a real captured opener prompt, padded by repeating its own menu block) for
/// each cap setting and prints the largest length that still generates.
@main
struct Window {

    static func pad(_ user: String, to target: Int) -> String {
        if user.count >= target { return String(user.prefix(target)) }
        // Repeat the menu block — the part that actually grows with MAX_LISTING_CANDIDATES — rather
        // than arbitrary filler, so the padded prompt keeps the real token/char ratio.
        let lines = user.split(separator: "\n", omittingEmptySubsequences: false).map(String.init)
        let menu = lines.filter { $0.hasPrefix("- ") }
        guard !menu.isEmpty else { return user + String(repeating: "x", count: target - user.count) }
        var out = user
        var i = 0
        while out.count < target {
            out += "\n" + menu[i % menu.count]
            i += 1
        }
        return out
    }

    /// One generation. Returns nil on success, the error kind on failure.
    static func attempt(sys: String, user: String, cap: Int?) async -> (String?, Int, Int) {
        let session = LanguageModelSession(instructions: sys)
        let opts = GenerationOptions(sampling: .greedy, temperature: 0.5, maximumResponseTokens: cap)
        let t0 = Date()
        do {
            let r = try await session.respond(to: user, options: opts)
            return (nil, Int(Date().timeIntervalSince(t0) * 1000), r.content.count)
        } catch let e as LanguageModelSession.GenerationError {
            let ms = Int(Date().timeIntervalSince(t0) * 1000)
            if case .exceededContextWindowSize = e { return ("WINDOW", ms, 0) }
            return ("OTHER: \(e)", ms, 0)
        } catch {
            return ("NON-GENERATION: \(error)", Int(Date().timeIntervalSince(t0) * 1000), 0)
        }
    }

    static func main() async {
        let sys = (try? String(contentsOfFile: "sys.txt", encoding: .utf8)) ?? ""
        let user = (try? String(contentsOfFile: "user.txt", encoding: .utf8)) ?? ""
        guard SystemLanguageModel.default.isAvailable else { print("UNAVAILABLE"); return }
        print("base prompt: sys \(sys.count) + user \(user.count) = \(sys.count + user.count) chars")

        for cap in [nil, 400] as [Int?] {
            let label = cap.map { "maximumResponseTokens=\($0)" } ?? "maximumResponseTokens=nil (S111)"
            print("\n── \(label) ──────────────────────────────")
            // Bisect on TOTAL prompt chars (sys + user).
            var lo = sys.count + user.count   // known to generate in S111
            var hi = 40_000
            var lastOk = -1
            // Probe the top first: if 40k generates there is no ceiling to find in this range.
            while hi - lo > 600 {
                let mid = (lo + hi) / 2
                let padded = pad(user, to: mid - sys.count)
                let (err, ms, chars) = await attempt(sys: sys, user: padded, cap: cap)
                let total = sys.count + padded.count
                if err == nil {
                    print(String(format: "  %6d chars (~%5d tok)  OK      %6d ms  %4d chars out", total, total / 4, ms, chars))
                    lastOk = total; lo = mid
                } else {
                    print(String(format: "  %6d chars (~%5d tok)  %@  %6d ms", total, total / 4, err!, ms))
                    hi = mid
                }
            }
            print("  → largest generating prompt: \(lastOk) chars (~\(lastOk / 4) tokens)")
        }
    }
}
