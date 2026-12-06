import Foundation
import FoundationModels

/// S137 — F5 of `web-generator-kmp`: **Apple's writer as a host process.** The JVM generator's writer
/// seam is `(system, user, seed) → text`; this is the Apple side of it.
///
/// JSONL on stdin, one request per line; one JSON response per line on stdout, in order, until EOF —
/// so a batch keeps ONE process open rather than paying start-up per call. Logs go to stderr.
///
/// **It reproduces `AppleNarrator.generate` exactly, and nothing else:** a fresh
/// `LanguageModelSession(instructions: system)` per call, `.random(top:seed:)` or
/// `.random(probabilityThreshold:seed:)` with the seed as `UInt64(bitPattern: Int64(seed))`, or
/// `.greedy`; the caller's temperature and token cap. The caller owns every number — a constant
/// rebuilt here would be a second copy to drift (S111 → S125).
///
/// Request:  {"id":…, "system":"…", "user":"…", "seed":307527, "max_tokens":1872,
///            "sampling":"top_k"|"nucleus"|"greedy", "top_k":20, "top_p":0.9, "temperature":0.5}
/// Response: {"id":…, "text":"…", "duration_ms":8325}  or  {"id":…, "error":"REFUSED — …", "duration_ms":…}
///
/// `fm-writer --info` prints availability and the host OS, then exits.
///
/// **S169 — an optional `schema` makes it a PLAN call** (`structured-day-plan` §1, §5): the request adds
///   "schema": {"ids":["S1",…], "stops_guide":"…", "turn_stop_guide":"…", "fact_guide":"…"}
/// and the call becomes `respond(to:schema:options:)` with the SAME `GenerationOptions`. The schema is built
/// here from parts (ids as a plain list, never a JSON Schema string — §1.3, unverified): `stops` is an array of
/// exactly 3 `anyOf` ids, then `turn {stop: anyOf the ids, fact: string}`, in that declaration order (properties
/// generate in order, so `stops` is chosen before the free-text fact). The caller owns every guide string.
/// **Neither `jsonString` nor `orderedKeys` is byte-stable** (S169: three replays on one seed gave identical values
/// with `turn`'s keys as `stop, fact` or `fact, stop`; one streamed call flipped `orderedKeys` between snapshots while
/// the fields still GENERATED in declaration order, `stops` complete before `turn` began). So `text` is the content
/// with SORTED keys, a canonical form no hash order can move, and Apple's `jsonString` rides beside it as
/// `json_string` (a record, not a key), plus `"structured": true`. Without `schema` the request takes the
/// text path untouched.

struct Request: Decodable {
    let id: String?
    let system: String
    let user: String
    let seed: Int64
    let max_tokens: Int
    let sampling: String
    let top_k: Int?
    let top_p: Double?
    let temperature: Double
    let schema: PlanSchema?
}

/// S169 — the plan call's schema, as parts. `ids` is the per-game candidate list (§1.1).
struct PlanSchema: Decodable {
    let ids: [String]
    let stops_guide: String
    let turn_stop_guide: String
    let fact_guide: String
}

struct Response: Encodable {
    let id: String?
    var text: String? = nil
    var error: String? = nil
    var structured: Bool? = nil
    var json_string: String? = nil
    let duration_ms: Int64
}

/// S169 — iOS/macOS 27's error type. `GenerationError` is deprecated at 27.0 and has `decodingFailure`; this one
/// has `timeout` and `unsupportedCapability` instead. Map BOTH, or a structured failure lands unnamed (S127).
@available(macOS 27.0, *)
func describe(_ e: LanguageModelError) -> String {
    switch e {
    case .contextSizeExceeded: return "CONTEXT WINDOW EXCEEDED — the prompt did not fit in the model's window"
    case .guardrailViolation: return "REFUSED — guardrail violation"
    case .refusal: return "REFUSED — model refusal"
    case .unsupportedLanguageOrLocale: return "REFUSED — unsupported language or locale"
    case .unsupportedCapability: return "UNSUPPORTED CAPABILITY"
    case .unsupportedGenerationGuide: return "UNSUPPORTED GENERATION GUIDE"
    case .unsupportedTranscriptContent: return "UNSUPPORTED TRANSCRIPT CONTENT"
    case .rateLimited: return "RATE LIMITED"
    case .timeout: return "TIMEOUT"
    @unknown default: return "LANGUAGE MODEL ERROR — \(e)"
    }
}

/// S169 — `GeneratedContent` as canonical JSON, keys sorted: `orderedKeys` is not stable, so it is not used.
func orderedJSON(_ c: GeneratedContent) -> String {
    func esc(_ s: String) -> String { String(decoding: try! JSONEncoder().encode(s), as: UTF8.self) }
    switch c.kind {
    case .null: return "null"
    case .bool(let b): return b ? "true" : "false"
    case .number(let d): return String(decoding: try! JSONEncoder().encode(d), as: UTF8.self)
    case .string(let s): return esc(s)
    case .array(let xs): return "[" + xs.map(orderedJSON).joined(separator: ", ") + "]"
    case .structure(let props, _):
        return "{" + props.keys.sorted().map { esc($0) + ": " + (props[$0].map(orderedJSON) ?? "null") }.joined(separator: ", ") + "}"
    @unknown default: return c.jsonString
    }
}

/// S169 — the plan schema (§1.2). `StopId` is defined once and referenced twice, so no type is duplicated.
func planSchema(_ p: PlanSchema) throws -> GenerationSchema {
    let stopId = DynamicGenerationSchema(name: "StopId", anyOf: p.ids)
    let turn = DynamicGenerationSchema(name: "Turn", properties: [
        .init(name: "stop", description: p.turn_stop_guide, schema: DynamicGenerationSchema(referenceTo: "StopId")),
        .init(name: "fact", description: p.fact_guide, schema: DynamicGenerationSchema(type: String.self)),
    ])
    let root = DynamicGenerationSchema(name: "DayPlan", properties: [
        .init(name: "stops", description: p.stops_guide,
              schema: DynamicGenerationSchema(arrayOf: DynamicGenerationSchema(referenceTo: "StopId"), minimumElements: 3, maximumElements: 3)),
        .init(name: "turn", schema: DynamicGenerationSchema(referenceTo: "Turn")),
    ])
    return try GenerationSchema(root: root, dependencies: [stopId, turn])
}

func describe(_ e: LanguageModelSession.GenerationError) -> String {
    // The same names as AppleNarrator.describe, so a host record reads like a sim one.
    switch e {
    case .exceededContextWindowSize: return "CONTEXT WINDOW EXCEEDED — the prompt did not fit in the model's window"
    case .guardrailViolation: return "REFUSED — guardrail violation"
    case .unsupportedLanguageOrLocale: return "REFUSED — unsupported language or locale"
    case .assetsUnavailable: return "UNAVAILABLE — model assets not present"
    case .decodingFailure: return "DECODING FAILURE"
    case .rateLimited: return "RATE LIMITED"
    default: return "GENERATION ERROR — \(e)"
    }
}

func samplingMode(_ r: Request) throws -> GenerationOptions.SamplingMode {
    let s = UInt64(bitPattern: r.seed)
    switch r.sampling {
    case "greedy": return .greedy
    case "top_k":
        guard let k = r.top_k else { throw WriterError("sampling top_k needs top_k") }
        return .random(top: k, seed: s)
    case "nucleus":
        guard let p = r.top_p else { throw WriterError("sampling nucleus needs top_p") }
        return .random(probabilityThreshold: p, seed: s)
    default: throw WriterError("unknown sampling '\(r.sampling)'")
    }
}

struct WriterError: Error, CustomStringConvertible {
    let description: String
    init(_ d: String) { description = d }
}

func generate(_ r: Request) async -> Response {
    let t0 = Date()
    func ms() -> Int64 { Int64(Date().timeIntervalSince(t0) * 1000) }
    do {
        let opts = GenerationOptions(sampling: try samplingMode(r), temperature: r.temperature, maximumResponseTokens: r.max_tokens)
        let session = LanguageModelSession(instructions: r.system)
        if let p = r.schema {
            let schema: GenerationSchema
            do { schema = try planSchema(p) } catch {
                return Response(id: r.id, error: "SCHEMA ERROR — \(error)", duration_ms: ms())
            }
            let out = try await session.respond(to: r.user, schema: schema, options: opts)
            return Response(id: r.id, text: orderedJSON(out.content), structured: true, json_string: out.content.jsonString, duration_ms: ms())
        }
        let out = try await session.respond(to: r.user, options: opts)
        return Response(id: r.id, text: out.content, duration_ms: ms())
    } catch let e as LanguageModelSession.GenerationError {
        return Response(id: r.id, error: describe(e), duration_ms: ms())
    } catch {
        if #available(macOS 27.0, *), let e = error as? LanguageModelError {
            return Response(id: r.id, error: describe(e), duration_ms: ms())
        }
        // Never filed as a refusal — named as what it is (AppleNarrator's NON-GENERATION FAILURE).
        return Response(id: r.id, error: "NON-GENERATION FAILURE — \(type(of: error)): \(error)", duration_ms: ms())
    }
}

func emit<T: Encodable>(_ v: T) {
    let enc = JSONEncoder()
    enc.outputFormatting = [.sortedKeys, .withoutEscapingSlashes]
    FileHandle.standardOutput.write(try! enc.encode(v) + Data("\n".utf8))
}

@main
struct FMWriter {
    static func main() async {
        let os = ProcessInfo.processInfo.operatingSystemVersionString
        if CommandLine.arguments.contains("--info") {
            print("\(SystemLanguageModel.default.isAvailable ? "AVAILABLE" : "UNAVAILABLE: \(SystemLanguageModel.default.availability)") — macOS \(os)")
            return
        }
        guard SystemLanguageModel.default.isAvailable else {
            FileHandle.standardError.write(Data("fm-writer: model UNAVAILABLE — \(SystemLanguageModel.default.availability)\n".utf8))
            exit(2)
        }
        FileHandle.standardError.write(Data("fm-writer: ready — macOS \(os)\n".utf8))
        while let line = readLine(strippingNewline: true) {
            if line.trimmingCharacters(in: .whitespaces).isEmpty { continue }
            guard let req = try? JSONDecoder().decode(Request.self, from: Data(line.utf8)) else {
                emit(Response(id: nil, error: "BAD REQUEST — not a request object", duration_ms: 0)); continue
            }
            emit(await generate(req))
        }
    }
}
