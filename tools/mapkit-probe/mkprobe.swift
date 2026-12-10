// S185 step 0 — MapKit from a CLI: does it run, what does it return, what does it cost.
// usage: mkprobe <label> <lat> <lng> [radius_m]   → one JSON object per line
import Foundation
import MapKit
import CoreLocation

func ms(_ t: Date) -> Int { Int(Date().timeIntervalSince(t) * 1000) }
func hav(_ a: CLLocationCoordinate2D, _ b: CLLocationCoordinate2D) -> Double {
    CLLocation(latitude: a.latitude, longitude: a.longitude).distance(from: CLLocation(latitude: b.latitude, longitude: b.longitude)) / 1000
}
func bearing(_ a: CLLocationCoordinate2D, _ b: CLLocationCoordinate2D) -> String {
    let p1 = a.latitude * .pi / 180, p2 = b.latitude * .pi / 180, dl = (b.longitude - a.longitude) * .pi / 180
    let y = sin(dl) * cos(p2), x = cos(p1) * sin(p2) - sin(p1) * cos(p2) * cos(dl)
    let deg = (atan2(y, x) * 180 / .pi + 360).truncatingRemainder(dividingBy: 360)
    return ["N", "NE", "E", "SE", "S", "SW", "W", "NW"][Int((deg + 22.5) / 45) % 8]
}
func emit(_ d: [String: Any]) {
    let data = try! JSONSerialization.data(withJSONObject: d, options: [.sortedKeys])
    print(String(decoding: data, as: UTF8.self)); fflush(stdout)
}
func items(_ r: MKLocalSearch.Response, _ c: CLLocationCoordinate2D) -> [[String: Any]] {
    r.mapItems.map { m in
        let loc = m.location.coordinate
        return ["name": m.name ?? "?", "cat": m.pointOfInterestCategory?.rawValue.replacingOccurrences(of: "MKPOICategory", with: "") ?? "-",
                "km": (hav(c, loc) * 10).rounded() / 10, "dir": bearing(c, loc),
                "city": m.addressRepresentations?.cityWithContext ?? "-"]
    }
}

@main struct Probe {
    static func main() async {
        let a = CommandLine.arguments
        let label = a[1], c = CLLocationCoordinate2D(latitude: Double(a[2])!, longitude: Double(a[3])!)
        let radius = a.count > 4 ? Double(a[4])! : 5000

        // 1. reverse geocode — the finer where()
        var t = Date()
        if let req = MKReverseGeocodingRequest(location: CLLocation(latitude: c.latitude, longitude: c.longitude)) {
            do {
                let m = try await req.mapItems.first
                emit(["anchor": label, "call": "reverse", "ms": ms(t), "name": m?.name ?? "-",
                      "short": m?.address?.shortAddress ?? "-", "full": m?.address?.fullAddress ?? "-",
                      "city": m?.addressRepresentations?.cityWithContext ?? "-"])
            } catch { emit(["anchor": label, "call": "reverse", "ms": ms(t), "error": "\(error)"]) }
        }

        // 2. points of interest, tourist-ish filter, then unfiltered
        let tourist: [MKPointOfInterestCategory] = [.museum, .landmark, .castle, .nationalPark, .park, .beach, .zoo, .aquarium,
                                                    .amusementPark, .theater, .marina, .nationalMonument, .fortress, .planetarium,
                                                    .restaurant, .cafe, .bakery, .winery, .brewery, .foodMarket, .hiking, .spa]
        for (tag, filter) in [("poi_tourist", MKPointOfInterestFilter(including: tourist)), ("poi_all", MKPointOfInterestFilter.includingAll)] {
            t = Date()
            let req = MKLocalPointsOfInterestRequest(center: c, radius: radius)
            req.pointOfInterestFilter = filter
            do {
                let r = try await MKLocalSearch(request: req).start()
                emit(["anchor": label, "call": tag, "ms": ms(t), "n": r.mapItems.count, "items": items(r, c)])
            } catch { emit(["anchor": label, "call": tag, "ms": ms(t), "error": "\(error)"]) }
        }

        // 3. natural-language search in the region
        var firstTwo: [MKMapItem] = []
        for q in ["things to do", "restaurant"] {
            t = Date()
            let req = MKLocalSearch.Request()
            req.naturalLanguageQuery = q
            req.region = MKCoordinateRegion(center: c, latitudinalMeters: radius * 2, longitudinalMeters: radius * 2)
            req.regionPriority = .required
            do {
                let r = try await MKLocalSearch(request: req).start()
                if firstTwo.count < 2 { firstTwo += r.mapItems.prefix(2 - firstTwo.count) }
                emit(["anchor": label, "call": "search:\(q)", "ms": ms(t), "n": r.mapItems.count, "items": items(r, c)])
            } catch { emit(["anchor": label, "call": "search:\(q)", "ms": ms(t), "error": "\(error)"]) }
        }

        // 4. ETAs between the first two hits, three modes; transit steps?
        if firstTwo.count == 2 {
            for (tag, mode) in [("walk", MKDirectionsTransportType.walking), ("drive", .automobile), ("transit", .transit)] {
                t = Date()
                let req = MKDirections.Request()
                req.source = firstTwo[0]; req.destination = firstTwo[1]; req.transportType = mode
                do {
                    let e = try await MKDirections(request: req).calculateETA()
                    emit(["anchor": label, "call": "eta:\(tag)", "ms": ms(t), "from": firstTwo[0].name ?? "?", "to": firstTwo[1].name ?? "?",
                          "min": Int(e.expectedTravelTime / 60), "km": (e.distance / 100).rounded() / 10])
                } catch { emit(["anchor": label, "call": "eta:\(tag)", "ms": ms(t), "error": "\(error)"]) }
            }
            t = Date()
            let req = MKDirections.Request()
            req.source = firstTwo[0]; req.destination = firstTwo[1]; req.transportType = .transit
            do {
                let r = try await MKDirections(request: req).calculate()
                emit(["anchor": label, "call": "route:transit", "ms": ms(t), "steps": r.routes.first?.steps.map(\.instructions) ?? []])
            } catch { emit(["anchor": label, "call": "route:transit", "ms": ms(t), "error": "\(error)"]) }
        }
    }
}
