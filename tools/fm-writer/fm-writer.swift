import Foundation
import FoundationModels
import MapKit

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
///
/// **S178 — an optional `planner` makes it the agentic probe's PASS 1** (`docs/plans/agentic-day-probe.md` §1, §4;
/// branch `agentic-day`, built OFF). The session gets four tools — `search`, `read`, `nearby`, `weather` — and returns
/// `DayOut { stops: [Stop { name, what }] }` (3 stops) as sorted-key JSON in `text`, like the plan call. It runs in
/// its own function with its own catch, so the writer path above it is byte-identical (checked against S176 records).
///   "planner": {"lat":43.26, "lng":-2.93, "cap":8, "read_chars":2500,
///               "weather_text":"…" | null,        // the CALLER's weather (the harness's Open-Meteo + WMO decode)
///               "replay":[{"name":…,"arguments":{…},"output":"…"}] | null}
/// - **A tool never throws** (a throw fails the whole respond, S177 §2a): a failed lookup, the cap and a replay miss
///   all come back as text the model can read.
/// - **Every call is recorded verbatim** in `planner.calls` — name, canonical arguments, output, latency, and whether it
///   was capped or replayed — on success AND on failure, so a lost game keeps the query that tripped it (S125).
/// - **Replay** answers each call from a recorded transcript by (name, arguments), first unused match; live sources
///   move, so a re-run is otherwise a new draw. Pass the record's calls WHOLE, capped ones included: the recorded
///   answer wins over the cap. A miss is counted, never sent live.
/// - `weather()` returns the caller's text: the tool cannot fetch a second copy of the harness's weather.
///
/// **S182 — `"task": "research"` makes it a RESEARCH session** (plan §1d Q2): one fresh session per planned stop, tools
/// `web_search` + `fetch` only, returning `ResearchNotes { notes }` as sorted-key JSON in `text`. The same recorder, cap,
/// replay and harness-fault rules as pass 1; the caller owns the system and user lines. `planner.task` echoes what ran,
/// so a binary older than S182 (which would drop `task` and plan a day) is caught by the caller (S181's echo rule).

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
    let planner: PlannerConfig?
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
    var planner: PlannerRecord? = nil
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
        if let p = r.planner { return await plan(r, p, opts, t0) }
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

// MARK: - S178 — the agentic day probe's pass 1 (the planner)

/// The planner's knobs. The caller owns every number; the tool surface and the `DayOut` schema below are the
/// probe's fixed instrument, defined once here (Kotlin never rebuilds them).
struct PlannerConfig: Decodable {
    let lat: Double
    let lng: Double
    let cap: Int
    let read_chars: Int
    let weather_text: String?
    let replay: [ToolCall]?
    /// S178 step 3 — the section-aware `read` (rung L1). Absent = false = L0's start-cut `read`.
    let read_sections: Bool?
    /// S178 (user) — the tool set: "web" (web_search, fetch, where, weather; plan §1b) or "wiki" / absent (search, read,
    /// nearby, weather: the S177 instrument).
    let tools: String?
    /// web: the place at the pin, the HARNESS's Nominatim label, passed in like the weather (plan §1b).
    let where_text: String?
    /// web: each search result's snippet is cut to this many characters (Tavily's run 900–1,400).
    let snippet_chars: Int?
    /// S181 — "open": the `DayOutOpen` schema, the same guide with no count, so the model picks how many stops (plan §1e).
    /// Absent = "three" = `DayOut`. S181's first spike sent the open USER line into `DayOut`'s `.count(3)`: 16 of 16 had 3.
    let stops: String?
    /// S182 — "research": `web_search` + `fetch` and the `ResearchNotes` schema (plan §1d). Absent = "plan" = pass 1.
    let task: String?
}

/// One tool call, verbatim. `arguments` is the model's arguments as canonical (sorted-key) JSON text.
struct ToolCall: Codable {
    let name: String
    let arguments: String
    let output: String
    var i: Int? = nil
    var ms: Int64? = nil
    var capped: Bool? = nil
    var replayed: Bool? = nil
    /// web_search: the search credits this call spent (Tavily's own `usage.credits`).
    var credits: Int? = nil
}

struct PlannerRecord: Encodable {
    let calls: [ToolCall]
    let transcript_tokens: Int?
    let context_size: Int
    let replay_misses: Int
    let search_credits: Int
    /// S181 — the schema this binary ran ("three" / "open"). Decodable ignores unknown keys, so a binary built before
    /// `stops` existed would take "open" silently and decode `.count(3)`; the caller checks this echo instead.
    let stops: String
    /// S182 — the task this binary ran ("plan" / "research"), echoed for the same reason as `stops`.
    let task: String
}

/// The project's identity on every outbound request (Wikimedia's User-Agent policy; `WEND_USER_AGENT`'s contact).
let PLANNER_UA = "Wend/0.1 (on-device AI research bench; zlurgg.marq@gmail.com) fm-writer"
let CAP_TEXT = "No more lookups today. Plan the day from what you have found."
let REPLAY_MISS_TEXT = "No answer for that lookup."

/// Shared by the four tools: the cap, the call record and the replay answers. Tools run in parallel, so every
/// mutation is under one lock, and a call's slot is RESERVED before it runs (the cap is checked atomically).
final class Recorder: @unchecked Sendable {
    private let lock = NSLock()
    private var calls: [ToolCall] = []
    private var unused: [ToolCall]
    private(set) var misses = 0
    let cap: Int
    let replaying: Bool

    init(cap: Int, replay: [ToolCall]?) {
        self.cap = cap; self.unused = replay ?? []; self.replaying = replay != nil
    }

    var all: [ToolCall] { lock.withLock { calls.sorted { ($0.i ?? 0) < ($1.i ?? 0) } } }

    /// Runs one call: the cap first, then replay or live, and records it whatever happens.
    func run(_ name: String, _ arguments: String, live: () async -> String) async -> String {
        await runCounted(name, arguments) { (await live(), nil) }
    }

    /// A harness failure (search key or quota): the tool THROWS after recording it, so the game ends as a
    /// harness fault and is never read as the model's failure.
    private(set) var fault: String? = nil
    func setFault(_ f: String) { lock.withLock { if fault == nil { fault = f } } }
    var credits: Int { lock.withLock { calls.compactMap(\.credits).reduce(0, +) } }

    func runCounted(_ name: String, _ arguments: String, live: () async -> (String, Int?)) async -> String {
        let i: Int = lock.withLock { defer { next += 1 }; return next }
        let t0 = Date()
        var replayed: Bool? = nil
        let output: String
        let capped: Bool
        var credits: Int? = nil
        if replaying {
            // The RECORDED answer wins, the cap's text included: which call of a parallel round meets the cap
            // depends on start order, so recomputing it would let a frozen replay drift.
            output = take(name, arguments) ?? REPLAY_MISS_TEXT
            capped = output == CAP_TEXT
            replayed = true
        } else if i >= cap {
            output = CAP_TEXT; capped = true
        } else {
            (output, credits) = await live(); capped = false
        }
        let ms = Int64(Date().timeIntervalSince(t0) * 1000)
        lock.withLock {
            calls.append(ToolCall(name: name, arguments: arguments, output: output, i: i, ms: ms, capped: capped ? true : nil,
                                  replayed: replayed, credits: credits))
        }
        FileHandle.standardError.write(Data("  > \(i) \(name)\(arguments)\(capped ? " CAPPED" : "") — \(output.count) chars\n".utf8))
        return output
    }
    private var next = 0

    /// The first unused recorded call with this name and these arguments. A miss is counted, never sent live.
    private func take(_ name: String, _ arguments: String) -> String? {
        lock.withLock {
            guard let k = unused.firstIndex(where: { $0.name == name && $0.arguments == arguments }) else { misses += 1; return nil }
            return unused.remove(at: k).output
        }
    }
}

/// A failed fetch is `nil`; the tool turns it into text (never a throw).
func getJSON(_ url: URL) async -> [String: Any]? {
    var r = URLRequest(url: url)
    r.setValue(PLANNER_UA, forHTTPHeaderField: "User-Agent")
    r.timeoutInterval = 20
    guard let (d, resp) = try? await URLSession.shared.data(for: r),
          (resp as? HTTPURLResponse)?.statusCode == 200 else { return nil }
    return (try? JSONSerialization.jsonObject(with: d)) as? [String: Any]
}

func wikiAPI(_ site: String, _ q: [String: String]) -> URL {
    var c = URLComponents(string: "https://en.\(site).org/w/api.php")!
    c.queryItems = q.merging(["format": "json", "formatversion": "2"]) { a, _ in a }
        .sorted { $0.key < $1.key }.map { URLQueryItem(name: $0.key, value: $0.value) }
    return c.url!
}

/// Search snippets are HTML: tags out, entities decoded AT THE FETCH (an entity is text to the model, S123).
func plainText(_ s: String) -> String {
    var t = s.replacingOccurrences(of: "<[^>]+>", with: "", options: .regularExpression)
    for (e, c) in [("&quot;", "\""), ("&#039;", "'"), ("&#39;", "'"), ("&lt;", "<"), ("&gt;", ">"), ("&nbsp;", " "),
                   // S179 — the named ones S178's fetched pages carried (`&rsquo;`, `&mdash;` …), decoded here for the same reason.
                   ("&rsquo;", "\u{2019}"), ("&lsquo;", "\u{2018}"), ("&rdquo;", "\u{201D}"), ("&ldquo;", "\u{201C}"),
                   ("&mdash;", "\u{2014}"), ("&ndash;", "\u{2013}"), ("&hellip;", "\u{2026}"), ("&apos;", "'")] {
        t = t.replacingOccurrences(of: e, with: c)
    }
    // Decimal `&#39;` and, since S179, hex `&#x27;`: `The city&#x27;s` reached the agentic arm's feed from a fetched page.
    for (pattern, radix) in [("&#(\\d+);", 10), ("&#[xX]([0-9a-fA-F]+);", 16)] {
        guard let re = try? NSRegularExpression(pattern: pattern) else { continue }
        for m in re.matches(in: t, range: NSRange(t.startIndex..., in: t)).reversed() {
            if let r = Range(m.range, in: t), let nr = Range(m.range(at: 1), in: t),
               let n = UInt32(t[nr], radix: radix), let u = Unicode.Scalar(n) { t.replaceSubrange(r, with: String(Character(u))) }
        }
    }
    return t.replacingOccurrences(of: "&amp;", with: "&")   // last, so `&amp;quot;` stays `&quot;`
}

func argsJSON(_ a: some ConvertibleToGeneratedContent) -> String { orderedJSON(a.generatedContent) }

struct SearchTool: Tool {
    let name = "search"
    let description = "Searches the travel guide and the encyclopedia. Returns up to 5 page titles, each with a short snippet."
    @Generable struct Arguments { @Guide(description: "what to search for") var query: String }
    let rec: Recorder
    func call(arguments: Arguments) async throws -> String {
        await rec.run(name, argsJSON(arguments)) {
            var out: [String] = []
            var failed = 0
            for site in ["wikivoyage", "wikipedia"] {
                guard let j = await getJSON(wikiAPI(site, ["action": "query", "list": "search", "srsearch": arguments.query,
                                                            "srlimit": site == "wikivoyage" ? "2" : "3"])) else { failed += 1; continue }
                let hits = ((j["query"] as? [String: Any])?["search"] as? [[String: Any]]) ?? []
                for h in hits {
                    out.append("- \(h["title"] as? String ?? "?") [\(site == "wikivoyage" ? "guide" : "encyclopedia")]: \(plainText(h["snippet"] as? String ?? ""))")
                }
            }
            if failed == 2 { return "The search failed. Try again or try something else." }
            return out.isEmpty ? "Nothing found." : out.joined(separator: "\n")
        }
    }
}

struct ReadTool: Tool {
    let name = "read"
    let description = "Returns the text of one page by its exact title from search. Long pages are cut short."
    @Generable struct Arguments {
        @Guide(description: "the page title") var title: String
        @Guide(description: "guide or encyclopedia") var source: String
    }
    let rec: Recorder
    let chars: Int
    func call(arguments: Arguments) async throws -> String {
        await rec.run(name, argsJSON(arguments)) {
            guard let text = await pageText(arguments.title, arguments.source) else { return "The page could not be fetched." }
            // The window is the only constraint: an uncut page overflowed it at 25,680 tokens (S177 §2a).
            return text.isEmpty ? "No page by that title." : String(text.prefix(chars))
        }
    }
}

/// A page's plain text, blank lines collapsed; `nil` when the fetch failed, "" when there is no such page.
func pageText(_ title: String, _ source: String) async -> String? {
    let site = source.lowercased().contains("guide") ? "wikivoyage" : "wikipedia"
    guard let j = await getJSON(wikiAPI(site, ["action": "query", "prop": "extracts", "explaintext": "1",
                                                "redirects": "1", "titles": title])) else { return nil }
    let page = ((j["query"] as? [String: Any])?["pages"] as? [[String: Any]])?.first
    return (page?["extract"] as? String ?? "").replacingOccurrences(of: "\n+", with: "\n", options: .regularExpression)
}

/// A page split at its `== Heading ==` lines: the lead (heading "") first, then each section with its subsections
/// folded into the top-level section they sit under (so `Eat` carries `Budget`, `Mid-range`, `Splurge`).
func sections(_ text: String) -> [(heading: String, body: String)] {
    var out: [(String, String)] = [("", "")]
    for line in text.split(separator: "\n", omittingEmptySubsequences: false) {
        let l = line.trimmingCharacters(in: .whitespaces)
        if l.hasPrefix("== "), l.hasSuffix(" =="), !l.hasPrefix("=== ") {
            out.append((String(l.dropFirst(3).dropLast(3)).trimmingCharacters(in: .whitespaces), ""))
        } else {
            out[out.count - 1].1 += (out[out.count - 1].1.isEmpty ? "" : "\n") + l
        }
    }
    return out.filter { !$0.0.isEmpty || !$0.1.isEmpty }
}

/// S178 step 3 (plan §6.3) — the SECTION-AWARE read, rung L1's tool. Without a section it returns the page's start
/// and the list of its sections; with one, that section. A tool, not a hint: nothing tells the model to read `Eat`.
struct SectionReadTool: Tool {
    let name = "read"
    let description = "Returns one page by its exact title from search. Without a section: the start of the page and a list of its sections. With a section: that section's text. Long text is cut short."
    @Generable struct Arguments {
        @Guide(description: "the page title") var title: String
        @Guide(description: "guide or encyclopedia") var source: String
        @Guide(description: "a section name from the page's list of sections, or empty for the start of the page") var section: String
    }
    let rec: Recorder
    let chars: Int
    func call(arguments: Arguments) async throws -> String {
        await rec.run(name, argsJSON(arguments)) {
            guard let text = await pageText(arguments.title, arguments.source) else { return "The page could not be fetched." }
            if text.isEmpty { return "No page by that title." }
            let secs = sections(text)
            let want = arguments.section.trimmingCharacters(in: .whitespaces).lowercased()
            let names = secs.map(\.heading).filter { !$0.isEmpty }
            if want.isEmpty {
                let list = names.isEmpty ? "" : "\n\nSections: " + names.joined(separator: ", ")
                return String((secs.first?.body ?? "").prefix(max(0, chars - list.count))) + list
            }
            guard let hit = secs.first(where: { $0.heading.lowercased() == want }) else {
                return "No section called that. Sections: " + names.joined(separator: ", ")
            }
            return hit.body.isEmpty ? "That section is empty." : String(hit.body.prefix(chars))
        }
    }
}

struct NearbyTool: Tool {
    let name = "nearby"
    let description = "Lists encyclopedia pages about things close to the location, nearest first."
    @Generable struct Arguments {}
    let rec: Recorder
    let lat: Double, lng: Double
    func call(arguments: Arguments) async throws -> String {
        await rec.run(name, argsJSON(arguments)) {
            guard let j = await getJSON(wikiAPI("wikipedia", ["action": "query", "list": "geosearch", "gscoord": "\(lat)|\(lng)",
                                                               "gsradius": "10000", "gslimit": "8"])) else {
                return "The lookup failed."
            }
            let hits = ((j["query"] as? [String: Any])?["geosearch"] as? [[String: Any]]) ?? []
            return hits.isEmpty ? "Nothing found." : hits.map { "- \($0["title"] as? String ?? "?")" }.joined(separator: "\n")
        }
    }
}

struct WeatherTool: Tool {
    let name = "weather"
    let description = "Returns the weather forecast at the location for the day."
    @Generable struct Arguments {}
    let rec: Recorder
    let text: String?
    func call(arguments: Arguments) async throws -> String {
        await rec.run(name, argsJSON(arguments)) { text ?? "No forecast available." }
    }
}

// MARK: - S178 — the WEB tool set (plan §1b, user): the model picks its own sources

struct HarnessFault: Error, CustomStringConvertible { let description: String }

let TAVILY_KEY = ProcessInfo.processInfo.environment["TAVILY_API_KEY"]

/// S186 — one Tavily search, shared by `WebSearchTool` and the harness's `web_search` call (the MapKit arm's detail
/// fallback). Returns the text the tool hands back, the credits spent, and a HARNESS FAULT (key, quota, auth, 429) when
/// there is one: never text the model reads.
func tavilySearch(_ query: String, snippetChars: Int) async -> (text: String, credits: Int?, fault: String?) {
    guard let key = TAVILY_KEY, !key.isEmpty else { return ("HARNESS FAULT — no search key", nil, "TAVILY_API_KEY not set") }
    var r = URLRequest(url: URL(string: "https://api.tavily.com/search")!)
    r.httpMethod = "POST"; r.timeoutInterval = 30
    r.setValue("application/json", forHTTPHeaderField: "Content-Type")
    r.setValue("Bearer \(key)", forHTTPHeaderField: "Authorization")
    r.setValue(PLANNER_UA, forHTTPHeaderField: "User-Agent")
    // Basic depth only (1 credit); never `advanced` or `auto_parameters`, which can spend 2.
    let body: [String: Any] = ["query": query, "search_depth": "basic", "max_results": 5,
                               "include_answer": false, "include_raw_content": false, "include_usage": true]
    r.httpBody = try? JSONSerialization.data(withJSONObject: body)
    guard let (d, resp) = try? await URLSession.shared.data(for: r) else {
        return ("The search failed. Try again or try something else.", nil, nil)
    }
    let code = (resp as? HTTPURLResponse)?.statusCode ?? 0
    // S182 — 429 joins them (plan §1f): Tavily's rate limit is the harness's, never text the model reads.
    if [401, 403, 429, 432, 433].contains(code) {
        return ("HARNESS FAULT — search HTTP \(code)", nil, "search HTTP \(code): \(String(decoding: d.prefix(300), as: UTF8.self))")
    }
    guard code == 200, let j = (try? JSONSerialization.jsonObject(with: d)) as? [String: Any] else {
        return ("The search failed. Try again or try something else.", nil, nil)
    }
    let credits = (j["usage"] as? [String: Any])?["credits"] as? Int
    let hits = (j["results"] as? [[String: Any]]) ?? []
    if hits.isEmpty { return ("Nothing found.", credits, nil) }
    let lines = hits.map { h -> String in
        let snip = plainText((h["content"] as? String) ?? "")
            .replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
        let cut = snip.count > snippetChars ? String(snip.prefix(snippetChars)) + "…" : snip
        return "- \(h["title"] as? String ?? "?")\n  \(h["url"] as? String ?? "")\n  \(cut)"
    }
    return (lines.joined(separator: "\n"), credits, nil)
}

struct WebSearchTool: Tool {
    let name = "web_search"
    let description = "Searches the web. Returns up to 5 results, each with its title, address and a short snippet."
    @Generable struct Arguments { @Guide(description: "what to search for") var query: String }
    let rec: Recorder
    let snippetChars: Int
    func call(arguments: Arguments) async throws -> String {
        let out = await rec.runCounted(name, argsJSON(arguments)) {
            let (text, credits, fault) = await tavilySearch(arguments.query, snippetChars: snippetChars)
            if let f = fault { rec.setFault(f) }
            return (text, credits)
        }
        if let f = rec.fault { throw HarnessFault(description: f) }
        return out
    }
}

/// A page's readable text: scripts, styles and page chrome out, tags out, entities decoded, whitespace collapsed.
/// A reader mode, not a choice: the page's `<article>` (else `<main>`) when it has one; headings kept as `## …`; other
/// lines kept only at `minLine` characters or more, because the short ones are the site's menus (S178: Britannica's
/// first 2,500 characters were all navigation). What to read and use stays the model's call.
func readableText(_ html: String, minLine: Int = 30) -> String {
    func inner(_ tag: String, _ s: String) -> String? {
        guard let re = try? NSRegularExpression(pattern: "<\(tag)\\b[^>]*>([\\s\\S]*?)</\(tag)>", options: .caseInsensitive) else { return nil }
        let ms = re.matches(in: s, range: NSRange(s.startIndex..., in: s))
        return ms.compactMap { Range($0.range(at: 1), in: s).map { String(s[$0]) } }.max { $0.count < $1.count }
    }
    var t = html
    for tag in ["script", "style", "noscript", "svg", "nav", "header", "footer", "form", "aside"] {
        t = t.replacingOccurrences(of: "<\(tag)\\b[^>]*>[\\s\\S]*?</\(tag)>", with: " ", options: [.regularExpression, .caseInsensitive])
    }
    t = t.replacingOccurrences(of: "<!--[\\s\\S]*?-->", with: " ", options: .regularExpression)
    if let a = inner("article", t), a.count > 500 { t = a } else if let m = inner("main", t), m.count > 500 { t = m }
    t = t.replacingOccurrences(of: "<h[1-4]\\b[^>]*>", with: "\n\u{1}", options: [.regularExpression, .caseInsensitive])
    t = t.replacingOccurrences(of: "<(br|/p|/div|/li|/h[1-6]|/tr)\\b[^>]*>", with: "\n", options: [.regularExpression, .caseInsensitive])
    t = plainText(t)
    t = t.replacingOccurrences(of: "[ \\t\\x{00A0}]+", with: " ", options: .regularExpression)
    let lines = t.split(separator: "\n").map { $0.trimmingCharacters(in: .whitespaces) }.compactMap { l -> String? in
        if l.hasPrefix("\u{1}") {
            let h = l.dropFirst().trimmingCharacters(in: .whitespaces)
            return h.isEmpty ? nil : "## " + h
        }
        return l.count >= minLine ? l : nil
    }
    return lines.joined(separator: "\n")
}

struct FetchTool: Tool {
    let name = "fetch"
    let description = "Returns the readable text of one web page by its address from a search result. Long pages are cut short."
    @Generable struct Arguments { @Guide(description: "the page's address, starting with https://") var url: String }
    let rec: Recorder
    let chars: Int
    func call(arguments: Arguments) async throws -> String {
        await rec.run(name, argsJSON(arguments)) {
            guard let u = URL(string: arguments.url.trimmingCharacters(in: .whitespaces)),
                  ["http", "https"].contains(u.scheme?.lowercased() ?? "") else { return "That is not a web address." }
            var r = URLRequest(url: u); r.timeoutInterval = 20
            r.setValue(PLANNER_UA, forHTTPHeaderField: "User-Agent")
            guard let (d, resp) = try? await URLSession.shared.data(for: r), let h = resp as? HTTPURLResponse else {
                return "The page could not be fetched."
            }
            guard h.statusCode == 200 else { return "The page could not be fetched (HTTP \(h.statusCode))." }
            let type = (h.value(forHTTPHeaderField: "Content-Type") ?? "").lowercased()
            guard type.contains("html") || type.contains("text/plain") else { return "That page is not text." }
            let text = readableText(String(decoding: d, as: UTF8.self))
            return text.isEmpty ? "The page had no readable text." : String(text.prefix(chars))
        }
    }
}

struct WhereTool: Tool {
    let name = "where"
    let description = "Tells you the name of the place at the location: the town, region and country."
    @Generable struct Arguments {}
    let rec: Recorder
    let text: String?
    func call(arguments: Arguments) async throws -> String {
        await rec.run(name, argsJSON(arguments)) { text ?? "The place could not be named." }
    }
}

@Generable struct Stop {
    // S183 (user): a place to go there, never the town itself.
    @Guide(description: "the name of a place to go there, not the town or city itself") var name: String
    @Guide(description: "what to do there, from what you found") var what: String
}

@Generable struct DayOut {
    @Guide(description: "three stops, in the order of the day; one is somewhere to eat or drink", .count(3)) var stops: [Stop]
}

/// S181 — `DayOut` with the count removed and nothing else changed (`"stops": "open"`).
@Generable struct DayOutOpen {
    @Guide(description: "the stops, in the order of the day; one is somewhere to eat or drink") var stops: [Stop]
}

/// S182 — the research session's output (plan §1d Q2): notes as text, no `do/see/eat/buy` lists (a tool that returns
/// a list is a list, S177).
@Generable struct ResearchNotes {
    @Guide(description: "what you found out") var notes: String
}

/// Every failure the planner can meet, NAMED (S127). `GenerativeError` is not public API: the window overflow from a
/// long tool output arrives as that runtime type, so it is matched by its type name.
func describePlannerError(_ error: Error) -> String {
    if let e = error as? LanguageModelSession.GenerationError { return describe(e) }
    if #available(macOS 27.0, *), let e = error as? LanguageModelError { return describe(e) }
    if let e = error as? LanguageModelSession.ToolCallError {
        if let f = e.underlyingError as? HarnessFault { return "HARNESS FAULT — \(f.description)" }
        return "TOOL CALL ERROR — \(e.tool.name): \(e.underlyingError)"
    }
    let type = String(describing: Swift.type(of: error))
    if type == "GenerativeError" {
        let s = "\(error)"
        return s.contains("maximum allowed") || s.contains("context window")
            ? "CONTEXT WINDOW EXCEEDED (GenerativeError) — \(s)" : "GENERATIVE ERROR — \(s)"
    }
    return "NON-GENERATION FAILURE — \(type): \(error)"
}

func plan(_ r: Request, _ p: PlannerConfig, _ opts: GenerationOptions, _ t0: Date) async -> Response {
    func ms() -> Int64 { Int64(Date().timeIntervalSince(t0) * 1000) }
    let rec = Recorder(cap: p.cap, replay: p.replay)
    let model = SystemLanguageModel.default
    let task = p.task ?? "plan"
    guard ["plan", "research"].contains(task) else {
        return Response(id: r.id, error: "BAD REQUEST — unknown task '\(task)'", duration_ms: ms())
    }
    let tools: [any Tool]
    // "research" is a TASK's tool set, never a plan's: a plan sent `tools: "research"` is refused below (S182 review).
    switch task == "research" ? "research" : ((p.tools ?? "wiki") == "research" ? "" : (p.tools ?? "wiki")) {
    case "research":
        tools = [WebSearchTool(rec: rec, snippetChars: p.snippet_chars ?? 300), FetchTool(rec: rec, chars: p.read_chars)]
    case "web":
        tools = [WebSearchTool(rec: rec, snippetChars: p.snippet_chars ?? 300), FetchTool(rec: rec, chars: p.read_chars),
                 WhereTool(rec: rec, text: p.where_text), WeatherTool(rec: rec, text: p.weather_text)]
    // S186 — the MapKit arm's pass 1: the list is in the user line, and there is nothing to look up (a cap that answers
    // in text is not a cap, S185).
    case "none":
        tools = []
    case "wiki":
        tools = [SearchTool(rec: rec),
                 p.read_sections == true ? SectionReadTool(rec: rec, chars: p.read_chars) as any Tool : ReadTool(rec: rec, chars: p.read_chars),
                 NearbyTool(rec: rec, lat: p.lat, lng: p.lng), WeatherTool(rec: rec, text: p.weather_text)]
    default:
        return Response(id: r.id, error: "BAD REQUEST — unknown tools '\(p.tools ?? "")'", duration_ms: ms())
    }
    guard ["three", "open"].contains(p.stops ?? "three") else {
        return Response(id: r.id, error: "BAD REQUEST — unknown stops '\(p.stops ?? "")'", duration_ms: ms())
    }
    let session = LanguageModelSession(model: model, tools: tools, instructions: r.system)
    func record() async -> PlannerRecord {
        PlannerRecord(calls: rec.all, transcript_tokens: try? await model.tokenCount(for: session.transcript),
                      context_size: model.contextSize, replay_misses: rec.misses, search_credits: rec.credits,
                      stops: p.stops ?? "three", task: task)
    }
    do {
        let c: GeneratedContent
        if task == "research" {
            c = try await session.respond(to: r.user, generating: ResearchNotes.self, options: opts).content.generatedContent
        } else if p.stops == "open" {
            c = try await session.respond(to: r.user, generating: DayOutOpen.self, options: opts).content.generatedContent
        } else {
            c = try await session.respond(to: r.user, generating: DayOut.self, options: opts).content.generatedContent
        }
        return Response(id: r.id, text: orderedJSON(c), structured: true, json_string: c.jsonString,
                        planner: await record(), duration_ms: ms())
    } catch {
        let named = rec.fault.map { "HARNESS FAULT — \($0)" } ?? describePlannerError(error)
        return Response(id: r.id, error: named, planner: await record(), duration_ms: ms())
    }
}

// MARK: - S186 — HARNESS calls: one fetch, recorded, no model (the MapKit arm, `session-186-kickoff`)

/// A request with `harness` makes ONE call and no generation: the MapKit arm's pre-fetch (reverse geocode, region-bounded
/// search) and its per-stop detail (Wikipedia near the stop, then the web). The caller (Kotlin) decides which calls to make
/// and owns every number; this side only fetches. The answer is a call record shaped like a planner tool call, so the
/// game keeps it verbatim. A MapKit throttle or a search-key failure is a HARNESS FAULT, never text to the model.
///   {"id":…, "harness": {"call": "mapkit_reverse" | "mapkit_search" | "wiki_search" | "web_search",
///                        "lat":…, "lng":…, "radius_m":…, "query":"…", "limit":…, "snippet_chars":…}}
///   → {"id":…, "harness": {"name":…, "arguments":"<sorted-key JSON>", "output":"…", "ms":…, "credits":…}, "error": "HARNESS FAULT — …"?}
struct HarnessEnvelope: Decodable {
    let id: String?
    let harness: HarnessCall?
}

struct HarnessCall: Decodable {
    let call: String
    let lat: Double?
    let lng: Double?
    let radius_m: Double?
    let query: String?
    let limit: Int?
    let snippet_chars: Int?
}

struct HarnessResponse: Encodable {
    let id: String?
    let harness: ToolCall
    var error: String? = nil
    let duration_ms: Int64
}

func canonical(_ d: [String: Any]) -> String {
    String(decoding: try! JSONSerialization.data(withJSONObject: d, options: [.sortedKeys, .withoutEscapingSlashes]), as: UTF8.self)
}

/// MapKit's throttle (S185: 50 calls a rolling minute per executable) arrives as `MKError.loadingThrottled` or as
/// `GEOErrorDomain` −3; either is the harness's limit, never an empty result.
func isThrottle(_ e: Error) -> Bool {
    let n = e as NSError
    if n.domain == MKError.errorDomain, n.code == Int(MKError.Code.loadingThrottled.rawValue) { return true }
    return n.domain == "GEOErrorDomain" && n.code == -3
}

/// A MapKit item as data: the caller computes every distance and direction from the coordinates.
/// S186 review — MapKit's "nothing here" (`placemarkNotFound`) is an empty answer; every other error (offline, a server
/// failure) is the harness's, so it is a HARNESS FAULT and never an empty list the model plans around.
func isNoResult(_ e: Error) -> Bool {
    let n = e as NSError
    return n.domain == MKError.errorDomain && n.code == Int(MKError.Code.placemarkNotFound.rawValue)
}

func mapItemJSON(_ m: MKMapItem) -> [String: Any] {
    let c = m.location.coordinate
    return ["name": m.name ?? "", "category": m.pointOfInterestCategory?.rawValue.replacingOccurrences(of: "MKPOICategory", with: "") ?? "",
            "lat": c.latitude, "lng": c.longitude, "city": m.addressRepresentations?.cityWithContext ?? ""]
}

func harness(_ id: String?, _ h: HarnessCall) async -> HarnessResponse {
    let t0 = Date()
    func ms() -> Int64 { Int64(Date().timeIntervalSince(t0) * 1000) }
    var args: [String: Any] = [:]
    for (k, v) in [("lat", h.lat as Any?), ("lng", h.lng), ("radius_m", h.radius_m), ("query", h.query),
                   ("limit", h.limit), ("snippet_chars", h.snippet_chars)] { if let v { args[k] = v } }
    let arguments = canonical(args)
    func done(_ output: String, credits: Int? = nil, fault: String? = nil) -> HarnessResponse {
        FileHandle.standardError.write(Data("  > harness \(h.call)\(arguments)\(fault.map { " FAULT \($0)" } ?? "") — \(output.count) chars\n".utf8))
        return HarnessResponse(id: id, harness: ToolCall(name: h.call, arguments: arguments, output: output, ms: ms(), credits: credits),
                               error: fault.map { "HARNESS FAULT — \($0)" }, duration_ms: ms())
    }
    switch h.call {
    case "mapkit_reverse":
        guard let lat = h.lat, let lng = h.lng,
              let req = MKReverseGeocodingRequest(location: CLLocation(latitude: lat, longitude: lng)) else {
            return done("", fault: "mapkit_reverse needs lat and lng")
        }
        do {
            guard let m = try await req.mapItems.first else { return done("{}") }
            return done(canonical(["name": m.name ?? "", "short": m.address?.shortAddress ?? "", "full": m.address?.fullAddress ?? "",
                                   "city": m.addressRepresentations?.cityWithContext ?? ""]))
        } catch {
            if isThrottle(error) { return done("", fault: "MapKit throttled (reverse): \(error)") }
            if !isNoResult(error) { return done("", fault: "MapKit reverse failed: \(error)") }
            return done(canonical(["error": "\(error)"]))
        }
    case "mapkit_search":
        guard let lat = h.lat, let lng = h.lng, let r = h.radius_m, let q = h.query else {
            return done("", fault: "mapkit_search needs lat, lng, radius_m and query")
        }
        let req = MKLocalSearch.Request()
        req.naturalLanguageQuery = q
        req.region = MKCoordinateRegion(center: CLLocationCoordinate2D(latitude: lat, longitude: lng), latitudinalMeters: r * 2, longitudinalMeters: r * 2)
        // S185: `.required` is what bounds the results to the region (S184's wrong towns cannot come back).
        req.regionPriority = .required
        do {
            let resp = try await MKLocalSearch(request: req).start()
            return done(canonical(["items": resp.mapItems.map(mapItemJSON)]))
        } catch {
            if isThrottle(error) { return done("", fault: "MapKit throttled (search): \(error)") }
            if !isNoResult(error) { return done("", fault: "MapKit search failed: \(error)") }
            // No results is MKError.placemarkNotFound: an empty list, recorded with its error, never a fault.
            return done(canonical(["items": [Any](), "error": "\(error)"]))
        }
    case "wiki_search":
        // S186 — the stop's Wikipedia article: a search on its name, each result with its coordinates and lead section
        // (what main's near-pins feed: exintro + explaintext). The CALLER picks the result, by distance from the stop's
        // own MapKit coordinates: MapKit says "Notre-Dame Cathedral", the article is "Notre-Dame de Paris".
        guard let q = h.query, let limit = h.limit else { return done("", fault: "wiki_search needs query and limit") }
        guard let j = await getJSON(wikiAPI("wikipedia", ["action": "query", "generator": "search", "gsrsearch": q, "gsrlimit": "\(limit)",
                                                           "prop": "coordinates|extracts", "colimit": "max", "exintro": "1",
                                                           "explaintext": "1", "exlimit": "max", "redirects": "1"])) else {
            return done(canonical(["error": "the lookup failed"]))
        }
        let pages = ((j["query"] as? [String: Any])?["pages"] as? [[String: Any]]) ?? []
        let rows: [[String: Any]] = pages.sorted { ($0["index"] as? Int ?? 0) < ($1["index"] as? Int ?? 0) }.map { p in
            var row: [String: Any] = ["index": p["index"] as? Int ?? 0, "title": p["title"] as? String ?? "",
                                      "extract": (p["extract"] as? String ?? "").replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
                                          .trimmingCharacters(in: .whitespaces)]
            if let c = (p["coordinates"] as? [[String: Any]])?.first { row["lat"] = c["lat"]; row["lng"] = c["lon"] }
            return row
        }
        return done(canonical(["pages": rows]))
    case "web_search":
        guard let q = h.query, let chars = h.snippet_chars else { return done("", fault: "web_search needs query and snippet_chars") }
        let (text, credits, fault) = await tavilySearch(q, snippetChars: chars)
        return done(text, credits: credits, fault: fault)
    default:
        return done("", fault: "unknown harness call '\(h.call)'")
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
        // S178 — `--reader <file.html>` prints what `fetch` would hand the model, so the reader can be checked on saved pages.
        if let k = CommandLine.arguments.firstIndex(of: "--reader"), k + 1 < CommandLine.arguments.count,
           let d = FileManager.default.contents(atPath: CommandLine.arguments[k + 1]) {
            print(readableText(String(decoding: d, as: UTF8.self)))
            return
        }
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
            // S186 — a harness call makes one fetch and no generation.
            if let env = try? JSONDecoder().decode(HarnessEnvelope.self, from: Data(line.utf8)), let h = env.harness {
                emit(await harness(env.id, h)); continue
            }
            guard let req = try? JSONDecoder().decode(Request.self, from: Data(line.utf8)) else {
                emit(Response(id: nil, error: "BAD REQUEST — not a request object", duration_ms: 0)); continue
            }
            emit(await generate(req))
        }
    }
}
