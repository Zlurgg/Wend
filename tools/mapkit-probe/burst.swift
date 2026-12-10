import Foundation
import MapKit
// usage: burst <tsv> <n>  — n searches back to back in ONE process, cycling anchors × queries
@main struct B { static func main() async {
    let rows = try! String(contentsOfFile: CommandLine.arguments[1], encoding: .utf8).split(separator: "\n").map { $0.split(separator: "\t") }
    let n = Int(CommandLine.arguments[2])!
    let qs = ["things to do", "restaurant", "museum", "park", "cafe", "market", "viewpoint", "beach"]
    let t0 = Date(); var ok = 0, thr = 0, other = 0
    for i in 0..<n {
        let r = rows[i % rows.count], q = qs[(i / rows.count) % qs.count]
        let c = CLLocationCoordinate2D(latitude: Double(r[1])!, longitude: Double(r[2])!)
        let req = MKLocalSearch.Request(); req.naturalLanguageQuery = q
        req.region = MKCoordinateRegion(center: c, latitudinalMeters: 10000, longitudinalMeters: 10000); req.regionPriority = .required
        let t = Date()
        do { let x = try await MKLocalSearch(request: req).start(); ok += 1
             print(i, String(format: "%.1fs", Date().timeIntervalSince(t0)), Int(Date().timeIntervalSince(t)*1000), "ms ok", x.mapItems.count, r[0], q)
        } catch let e as MKError where e.code == .loadingThrottled { thr += 1; print(i, String(format: "%.1fs", Date().timeIntervalSince(t0)), "THROTTLED", e.userInfo) }
          catch { other += 1; print(i, "ERR", (error as NSError).code, r[0], q) }
    }
    print("total \(n) ok \(ok) throttled \(thr) other \(other) in \(Int(Date().timeIntervalSince(t0)))s")
}}
