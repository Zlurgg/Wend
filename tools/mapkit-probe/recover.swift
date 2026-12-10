import Foundation
import MapKit
// burst until throttled, then one probe every 5 s; report when it recovers and how many go through after
func one(_ i: Int) async -> Bool {
    let req = MKLocalSearch.Request(); req.naturalLanguageQuery = "cafe"
    req.region = MKCoordinateRegion(center: CLLocationCoordinate2D(latitude: 48.856 + Double(i) * 0.001, longitude: 2.351), latitudinalMeters: 5000, longitudinalMeters: 5000)
    do { _ = try await MKLocalSearch(request: req).start(); return true } catch { return false }
}
@main struct R { static func main() async {
    let t0 = Date(); func t() -> String { String(format: "%.0fs", Date().timeIntervalSince(t0)) }
    var i = 0
    while await one(i) { i += 1 }
    print("throttled after \(i) ok at \(t())")
    let tt = Date()
    while !(await one(i)) { i += 1; try? await Task.sleep(for: .seconds(5)) }
    print("recovered \(Int(Date().timeIntervalSince(tt)))s after the first throttle, at \(t())")
    var n = 1; while await one(i + n) { n += 1; if n > 60 { break } }
    print("then \(n) ok before the next throttle, at \(t())")
}}
