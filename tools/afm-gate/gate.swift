// AFM pivot gate — throwaway. Feeds Apple Foundation Models the IDENTICAL Wend
// writer prompt (GUESS_OPENER_STANCE) + menu/picks that Gemma E2B got, so the
// only variable is the model. Prints AFM vs E2B side by side for a human read.
//
// Run:  cd tools/afm-gate && swift gate.swift [gate-input.json] [anchor ...]
//   e.g. swift gate.swift                 # all 6 anchors
//        swift gate.swift gate-input.json Fez Salvador   # just the thin-place tests

import Foundation
import FoundationModels

struct Cell: Codable {
    let anchor: String
    let thin: Bool
    let form: String
    let appetite: String
    let picked: [String]
    let system: String
    let user: String
    let e2b: String
}

let args = CommandLine.arguments
let path = args.count > 1 && args[1].hasSuffix(".json") ? args[1] : "gate-input.json"
let filterAnchors = Set(args.dropFirst().filter { !$0.hasSuffix(".json") })

guard let data = FileManager.default.contents(atPath: path) else {
    FileHandle.standardError.write("Cannot read \(path)\n".data(using: .utf8)!); exit(1)
}
var cells = try JSONDecoder().decode([Cell].self, from: data)
if !filterAnchors.isEmpty { cells = cells.filter { filterAnchors.contains($0.anchor) } }

let model = SystemLanguageModel.default
switch model.availability {
case .available:
    print("AFM 3 Core available — running \(cells.count) cell(s)\n")
case .unavailable(let reason):
    FileHandle.standardError.write("AFM unavailable: \(reason)\n".data(using: .utf8)!); exit(1)
@unknown default:
    FileHandle.standardError.write("AFM availability unknown\n".data(using: .utf8)!); exit(1)
}

let rule = String(repeating: "=", count: 78)

for c in cells {
    print(rule)
    print("\(c.anchor)\(c.thin ? "  [THIN — bleed test]" : "")   form=\(c.form)  appetite=\(c.appetite)")
    print("picks: \(c.picked.joined(separator: ", "))")
    print(rule)

    do {
        let session = LanguageModelSession(instructions: c.system)
        let response = try await session.respond(to: c.user)
        print("\n--- AFM ---\n")
        print(response.content)
    } catch {
        print("\n--- AFM ERROR: \(error) ---")
    }

    print("\n--- E2B (Gemma 4 E2B, the baseline) ---\n")
    print(c.e2b)
    print()
}

print(rule)
print("READ FOR: (1) wrong-place landmark bleed — does AFM name picks/real-place")
print("only, not a famous-but-wrong icon (Fez->Jemaa el-Fnaa = Marrakech)?")
print("(2) gesture tic — does '[texture] under my [body-part]' vary?")
print("(3) INVERSION (#21) — does AFM name the CITY/COUNTRY outright (harder leak)?")
