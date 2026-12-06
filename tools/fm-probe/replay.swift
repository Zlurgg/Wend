import Foundation
import FoundationModels

@main
struct Replay {
    static func main() async {
        let sys = (try? String(contentsOfFile: "sys.txt", encoding: .utf8)) ?? ""
        let user = (try? String(contentsOfFile: "user.txt", encoding: .utf8)) ?? ""

        guard SystemLanguageModel.default.isAvailable else {
            print("UNAVAILABLE"); return
        }

        // Apple's split maps onto ours EXACTLY: instructions ~ system, prompt ~ user.
        // No concatenation, unlike ML Kit beta2.
        let session = LanguageModelSession(instructions: sys)
        let opts = GenerationOptions(sampling: .greedy, temperature: 0.5)

        let t0 = Date()
        do {
            let r = try await session.respond(to: user, options: opts)
            let ms = Int(Date().timeIntervalSince(t0) * 1000)
            print("OK  \(ms) ms  \(r.content.count) chars")
            print("---")
            print(r.content)
        } catch {
            let ms = Int(Date().timeIntervalSince(t0) * 1000)
            print("REFUSED/ERROR after \(ms) ms")
            print("  \(type(of: error)): \(error)")
        }
    }
}
