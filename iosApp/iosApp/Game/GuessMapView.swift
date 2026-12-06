import CoreLocation
import MapLibre
import Shared
import SwiftUI

/// S114/S115 — **the pin-drop guess surface, now on MapLibre.**
///
/// Tap to drop the guess pin while playing; on the reveal it becomes read-only and shows both pins —
/// the guess and the answer. The map is the whole world at first, because the anchor pool is global
/// and *"which country?"* is a real question.
///
/// ## Why MapLibre and not MapKit
///
/// S114 shipped this on MapKit as a deliberate interim, because adding the MapLibre SPM package means
/// hand-editing `project.pbxproj` and that file is what the S112–S114 measurement harness runs on.
/// S115 did the edit, as its own commit, with the build verified either side of it.
///
/// The reason it was worth doing: **Android renders this with MapLibre on `openfreemap/liberty`, and
/// this now renders it with MapLibre on the same style URL** (user, S114). Two arms on one basemap
/// means a playtest observation about the map — a label that gives the answer away, a town that is
/// unfindable at the zoom the board fits to — carries between them instead of being confounded by
/// Apple's cartography differing from OSM's.
///
/// ## What is shared and what is not
///
/// The interface is unchanged from S114: **one input, one callback.** That is what made this swap a
/// contained change touching no caller, and it is worth keeping for the same reason next time.
///
/// Presentation still differs from Android on purpose ([[feedback-port-every-surface]] is about not
/// LOSING a surface, not about making two look identical): the reveal frames **both** pins here, where
/// Android centres on the answer at a fixed zoom and left both-pin framing as a deferred polish.
struct GuessMapView: View {

    /// Where the player's pin currently sits, if anywhere.
    let guessPin: LatLng?
    /// The answer, non-nil only on the reveal.
    let answerPin: LatLng?
    /// Nil makes the map read-only — that is exactly how the reveal screen asks for it.
    let onTap: ((Double, Double) -> Void)?
    /// S95 — the unit the player has established, for the board to shrink to. Null is the whole world.
    var fitFrame: MapFrame? = nil
    /// S106 — any change re-runs the fit. The caller passes a count of refused pins.
    var refitToken: Int32 = 0
    /// S124 — the great-circle route, from shared `guessPathSegments`. Empty is "draw nothing", which
    /// is every surface but the reveal and every arm but `path`.
    var pathSegments: [[LatLng]] = []

    /// Drives the camera from the SwiftUI zoom buttons. A reference type because the buttons and the
    /// `UIViewRepresentable` need to reach the same `MLNMapView`, and the representable is a struct
    /// rebuilt on every state publish.
    @State private var zoom = MapZoomControl()

    var body: some View {
        ZStack(alignment: .topTrailing) {
            MapLibreGuessMap(guessPin: guessPin, answerPin: answerPin, onTap: onTap,
                             fitFrame: fitFrame, refitToken: refitToken, zoom: zoom,
                             pathSegments: pathSegments)
            // S62's `+`/`−` buttons, which Android has and the S114 port did not — *"no controls on
            // map so can't zoom"* (user, S115 playtest). They are not a convenience: Android added
            // them because they have **no gesture dependency**, and pinch is unreliable on an
            // emulator and on a simulator alike. A distance-judgement game whose board cannot be
            // zoomed on the bench is a board nobody can measure with.
            VStack(spacing: 8) {
                ZoomButton(symbol: "plus", label: "Zoom in") { zoom.step(+1) }
                ZoomButton(symbol: "minus", label: "Zoom out") { zoom.step(-1) }
            }
            .padding(10)
        }
    }
}

// MARK: - The MapLibre bridge

/// The style Android uses, byte for byte — that identity is the whole point of the swap.
private let STYLE_URL = URL(string: "https://tiles.openfreemap.org/styles/liberty")!

/// The opening view: as much of the globe as MapLibre will show, centred so the land masses sit in
/// frame.
///
/// **The zoom is computed, not copied.** Android's `WORLD_START` is a constant 0.4, and lifting that
/// number put Australia and most of the Pacific off the bottom and right of the first render — a
/// MapLibre zoom is only meaningful against a viewport size, and Android's map pane is 55% of a tall
/// phone where this one is a strip above the action bar. **A constant is a rail too** (user, S112):
/// what travels is the constant's JOB — "fit the world" — not its value.
private let WORLD_CENTER = CLLocationCoordinate2D(latitude: 15, longitude: 5)
private let MIN_ZOOM: Double = 0
private let MAX_ZOOM: Double = 18

/// The Mercator world is 512 pt square at zoom 0, so the zoom that fits it to [width] is
/// `log2(width / 512)` — **floored at 0, because MapLibre Native iOS will not go below it.**
///
/// That floor is measured, not assumed: with `minimumZoomLevel = -2` and a requested −0.35, two
/// builds rendered at zoom 0 while the *centre* set in the same call took effect, so the request
/// reached the map and only the zoom was clamped. The consequence is that **the whole world cannot
/// fit a phone width** — at 402 pt of a 512 pt world, about 280° of longitude is visible and the
/// player pans for the rest.
///
/// This is parity rather than a shortfall: Android's `MIN_ZOOM` is 0.0 for the same reason, and it
/// opens *narrower* still at zoom 0.4. Nothing in the game has ever assumed the board shows all of
/// it — the country rung is answered by panning, and S106's playtest ran on the tighter view.
private func worldZoom(fitting width: CGFloat) -> Double {
    guard width > 0 else { return MIN_ZOOM }
    return max(log2(Double(width) / 512), MIN_ZOOM)
}

/// Android's pin colours. Matching them is what lets a screenshot from either arm be read the same way.
let GUESS_COLOR = UIColor(red: 0xD8 / 255, green: 0x43 / 255, blue: 0x15 / 255, alpha: 1)
let ANSWER_COLOR = UIColor(red: 0x2E / 255, green: 0x7D / 255, blue: 0x32 / 255, alpha: 1)
/// S124 — the great-circle path. Muted grey-blue, matching Android's `PATH_COLOR`: legible on land
/// and sea tiles alike, and deliberately quieter than either pin, because it explains the arrow
/// rather than being a third thing to look at.
let PATH_COLOR = UIColor(red: 0x5A / 255, green: 0x6B / 255, blue: 0x7A / 255, alpha: 1)

private let PATH_SOURCE_ID = "guess-path-src"
private let PATH_LAYER_ID = "guess-path"

private struct MapLibreGuessMap: UIViewRepresentable {

    let guessPin: LatLng?
    let answerPin: LatLng?
    let onTap: ((Double, Double) -> Void)?
    let fitFrame: MapFrame?
    let refitToken: Int32
    let zoom: MapZoomControl
    /// S124 — the great-circle route, already split at the antimeridian by `guessPathSegments`.
    /// Empty unless the arm is on and BOTH pins are on the board; that rule lives in shared Kotlin,
    /// not here, so the two front-ends cannot disagree about when a path may be drawn.
    let pathSegments: [[LatLng]]

    func makeCoordinator() -> Coordinator { Coordinator(onTap: onTap) }

    func makeUIView(context: Context) -> SizeAwareMapView {
        let map = SizeAwareMapView(frame: .zero, styleURL: STYLE_URL)
        map.delegate = context.coordinator
        map.autoresizingMask = [.flexibleWidth, .flexibleHeight]

        // The world framing needs TWO things that are not true yet, and they arrive in either order:
        // a laid-out viewport (`makeUIView` runs before layout, so `map.bounds` is zero here) and a
        // loaded style (the zoom constraints are not settled until MapLibre has the style, and a
        // camera set before then gets clamped — which is what left ~280° of the world visible instead
        // of 360°). The coordinator applies it when both have happened.
        let coordinator = context.coordinator
        map.onFirstSize = { [weak coordinator, weak map] size in
            guard let coordinator, let map else { return }
            coordinator.noteSize(size, on: map)
        }

        // S63's rule, kept: LOCK rotate and tilt. The chat's "this way to the spot" arrow is drawn at
        // the geographic bearing and assumes a north-up 2D board, so a rotate gesture would make it
        // point wrong. Pan and zoom stay on.
        map.allowsRotating = false
        map.allowsTilting = false

        map.minimumZoomLevel = MIN_ZOOM
        map.maximumZoomLevel = MAX_ZOOM

        // The logo and the ⓘ stay. OpenFreeMap serves OSM data under a licence that requires
        // attribution to be present and reachable — turning them off is the silent way to break the
        // terms while keeping the build green (S103's note on the Android side says the same).
        map.compassView.isHidden = true   // under the rotation lock the bearing is always 0.

        let tap = UITapGestureRecognizer(target: context.coordinator,
                                         action: #selector(Coordinator.handleTap(_:)))
        // MLNMapView owns a single-tap recogniser of its own for annotation selection. Ours must not
        // fire in place of it, or a tap on a pin would drop a second pin underneath it.
        for existing in map.gestureRecognizers ?? [] where existing is UITapGestureRecognizer {
            tap.require(toFail: existing)
        }
        map.addGestureRecognizer(tap)
        context.coordinator.map = map
        zoom.map = map
        return map
    }

    func updateUIView(_ map: SizeAwareMapView, context: Context) {
        let coordinator = context.coordinator
        coordinator.onTap = onTap
        coordinator.sync(guessPin: guessPin, answerPin: answerPin, on: map)
        coordinator.syncPath(pathSegments, on: map)
        coordinator.fit(fitFrame, token: refitToken, on: map)
    }

    // MARK: -

    final class Coordinator: NSObject, MLNMapViewDelegate, UIGestureRecognizerDelegate {

        var onTap: ((Double, Double) -> Void)?
        weak var map: MLNMapView?

        /// What is currently on the board, so a state publish that changed neither pin redraws neither.
        /// Every `GameState` emission runs `updateUIView`, and re-adding annotations each time makes
        /// the pins blink.
        private var shownGuess: LatLng?
        private var shownAnswer: LatLng?
        private var guessAnnotation: MLNPointAnnotation?
        private var answerAnnotation: MLNPointAnnotation?
        /// S124 — the drawn path, kept for the same reason the pins are: every `GameState` emission
        /// runs `updateUIView`, and re-adding a 129-vertex line each time makes it flicker.
        private var shownPath: [[LatLng]] = []
        private var pathPending: [[LatLng]]?

        init(onTap: ((Double, Double) -> Void)?) {
            self.onTap = onTap
        }

        // MARK: The world framing — applied once, when both preconditions have arrived.

        private var size: CGSize?
        private var styleLoaded = false
        private var worldFramed = false

        func noteSize(_ size: CGSize, on map: MLNMapView) {
            self.size = size
            frameTheWorldIfReady(on: map)
        }

        private func frameTheWorldIfReady(on map: MLNMapView) {
            guard !worldFramed, styleLoaded, let size, size.width > 0 else { return }
            // Do not steal the camera back off a reveal that has already framed its two pins, nor off
            // a player who has started panning.
            guard shownAnswer == nil else { worldFramed = true; return }
            worldFramed = true
            map.minimumZoomLevel = MIN_ZOOM
            map.maximumZoomLevel = MAX_ZOOM
            map.setCenter(WORLD_CENTER, zoomLevel: worldZoom(fitting: size.width), animated: false)
        }

        func sync(guessPin: LatLng?, answerPin: LatLng?, on map: MLNMapView) {
            if !same(shownGuess, guessPin) {
                guessAnnotation = replace(guessAnnotation, with: guessPin, role: .guess, on: map)
                shownGuess = guessPin
            }
            let answerArrived = shownAnswer == nil && answerPin != nil
            if !same(shownAnswer, answerPin) {
                answerAnnotation = replace(answerAnnotation, with: answerPin, role: .answer, on: map)
                shownAnswer = answerPin
            }
            // The reveal is the one moment the camera moves on its own. Frame it once, when the answer
            // appears — not on every publish afterwards, or the player could never pan away from it.
            if answerArrived { frameTheReveal(guessPin: guessPin, answerPin: answerPin, on: map) }
        }

        private func same(_ a: LatLng?, _ b: LatLng?) -> Bool {
            switch (a, b) {
            case (nil, nil): return true
            case let (l?, r?): return l.lat == r.lat && l.lng == r.lng
            default: return false
            }
        }

        /// Swap one pin for another and hand back what is now on the board.
        ///
        /// **It returns rather than taking an `inout`, and that is the fix for a hard crash.**
        /// `MLNMapView.addAnnotation` calls `mapView(_:viewFor:)` back SYNCHRONOUSLY, so an `inout`
        /// on a stored property is still held exclusively when the delegate runs — and the delegate
        /// used to read that same property to decide the pin's colour. Swift's exclusivity check
        /// traps on the overlap, which killed the app on the answer pin, i.e. on **every reveal**.
        ///
        /// A passing build cannot find this and neither can any test we have: it needs a real
        /// `MLNMapView` to do the re-entering (S114's rule, earned again — a defect only running it
        /// can find is not reachable from a green build).
        private func replace(_ existing: MLNPointAnnotation?,
                             with pin: LatLng?,
                             role: PinRole,
                             on map: MLNMapView) -> MLNPointAnnotation? {
            if let existing { map.removeAnnotation(existing) }
            guard let pin else { return nil }
            let annotation = RolePointAnnotation()
            annotation.role = role
            annotation.coordinate = CLLocationCoordinate2D(latitude: pin.lat, longitude: pin.lng)
            annotation.title = role.title
            map.addAnnotation(annotation)
            return annotation
        }

        // MARK: The great-circle path (S124)

        /// Draw the route the arrow has always pointed along, or clear it.
        ///
        /// **A STYLE LAYER, not an `MLNPolyline` annotation**, and the reason is the dash: an
        /// annotation polyline can be given a colour and a width by the delegate and nothing else,
        /// and a solid heavy line running half the globe would be the loudest thing on a reveal.
        /// A layer also renders BENEATH annotations, so the two pins stay on top for free — which is
        /// the same order Android gets by adding this layer before the pin layers.
        ///
        /// The style may not have loaded yet, and on this screen it usually has not: `makeUIView`
        /// returns before MapLibre has parsed the style, and the reveal publishes immediately. So an
        /// early call PARKS the segments and `didFinishLoading` plays them back — the same
        /// two-preconditions-in-either-order shape the world framing above already needed.
        func syncPath(_ segments: [[LatLng]], on map: MLNMapView) {
            guard let style = map.style else {
                pathPending = segments
                return
            }
            pathPending = nil
            guard !samePath(shownPath, segments) else { return }
            shownPath = segments

            if let existing = style.layer(withIdentifier: PATH_LAYER_ID) { style.removeLayer(existing) }
            if let existing = style.source(withIdentifier: PATH_SOURCE_ID) { style.removeSource(existing) }
            guard !segments.isEmpty else { return }

            let polylines = segments.map { segment -> MLNPolylineFeature in
                var coordinates = segment.map {
                    CLLocationCoordinate2D(latitude: $0.lat, longitude: $0.lng)
                }
                return MLNPolylineFeature(coordinates: &coordinates, count: UInt(coordinates.count))
            }
            let source = MLNShapeSource(
                identifier: PATH_SOURCE_ID,
                shape: MLNShapeCollectionFeature(shapes: polylines),
                options: nil
            )
            style.addSource(source)

            let layer = MLNLineStyleLayer(identifier: PATH_LAYER_ID, source: source)
            layer.lineColor = NSExpression(forConstantValue: PATH_COLOR)
            layer.lineWidth = NSExpression(forConstantValue: 2)
            layer.lineDashPattern = NSExpression(forConstantValue: [2, 2])
            layer.lineCap = NSExpression(forConstantValue: "round")
            layer.lineJoin = NSExpression(forConstantValue: "round")
            style.addLayer(layer)
        }

        private func samePath(_ a: [[LatLng]], _ b: [[LatLng]]) -> Bool {
            guard a.count == b.count else { return false }
            for (left, right) in zip(a, b) {
                guard left.count == right.count else { return false }
                for (p, q) in zip(left, right) where p.lat != q.lat || p.lng != q.lng { return false }
            }
            return true
        }

        /// S95 — **the board shrinks to the unit the player has earned**, and S106 — **it comes back
        /// there whenever a pin is refused.**
        ///
        /// Keyed on (frame, token) so it fires once per rung established and never fights a pan
        /// afterwards. It does not leak: the player was just TOLD this country or region, so its
        /// extent is information they already hold.
        ///
        /// A null box is a real state, not a missing value — "centre on the unit, leave the zoom
        /// where the player put it" — which is what the REGION rung falls back to when Nominatim
        /// omitted its box. Panning without zooming is still far better than staying on the globe.
        private var fittedFrame: MapFrame?
        private var fittedToken: Int32 = -1

        func fit(_ frame: MapFrame?, token: Int32, on map: MLNMapView) {
            guard let frame else { return }
            if fittedFrame == frame && fittedToken == token { return }
            fittedFrame = frame
            fittedToken = token
            // Once a frame has been fitted the world framing has been superseded; do not let a late
            // style-load snap the board back out to the globe.
            worldFramed = true
            guard let box = frame.box, box.isUsable else {
                map.setCenter(CLLocationCoordinate2D(latitude: frame.lat, longitude: frame.lng),
                              animated: true)
                return
            }
            map.setVisibleCoordinateBounds(
                MLNCoordinateBounds(
                    sw: CLLocationCoordinate2D(latitude: box.south, longitude: box.west),
                    ne: CLLocationCoordinate2D(latitude: box.north, longitude: box.east)
                ),
                edgePadding: .init(top: 24, left: 24, bottom: 24, right: 24),
                animated: true,
                completionHandler: nil
            )
        }

        /// On the reveal, show both pins rather than leaving the player to hunt for the answer.
        ///
        /// **S125 — the box is computed in `commonMain`**, for the same reason the path it frames is:
        /// a camera that disagreed with the line drawn through it would make the line unreadable on
        /// one platform only. The arithmetic that used to live here took raw `min`/`max` of the two
        /// longitudes, so a guess at −170° against an answer at +170° — a ~2,200 km miss — produced
        /// `west = −272, east = 272`, a 544° span framing the long way round and then some. That is
        /// not a rare shape: the S123 Mangshi/New Orleans pair the `path` arm exists to explain is
        /// itself a crossing.
        private func frameTheReveal(guessPin: LatLng?, answerPin: LatLng?, on map: MLNMapView) {
            guard let answerPin else { return }
            // Null is "there is no pair to frame" — one pin or none — and what to do about that is a
            // camera decision, so it stays here rather than in the geometry.
            guard let box = GuessScoringKt.revealBounds(guessPin: guessPin, answerPin: answerPin) else {
                map.setCenter(CLLocationCoordinate2D(latitude: answerPin.lat, longitude: answerPin.lng),
                              zoomLevel: 3, animated: true)
                return
            }
            // `box.east` runs past 180 when the short way crosses the antimeridian, and it is handed
            // over unwrapped on purpose: that is how MapLibre expresses a crossing bound, and
            // clamping it here would restore the bug the shared function just removed.
            let bounds = MLNCoordinateBounds(
                sw: CLLocationCoordinate2D(latitude: box.south, longitude: box.west),
                ne: CLLocationCoordinate2D(latitude: box.north, longitude: box.east)
            )
            map.setVisibleCoordinateBounds(bounds,
                                           edgePadding: .init(top: 24, left: 24, bottom: 24, right: 24),
                                           animated: true,
                                           completionHandler: nil)
        }

        @objc func handleTap(_ recognizer: UITapGestureRecognizer) {
            guard let onTap, let map, recognizer.state == .ended else { return }
            let point = recognizer.location(in: map)
            let coord = map.convert(point, toCoordinateFrom: map)
            onTap(coord.latitude, coord.longitude)
        }

        // MARK: MLNMapViewDelegate

        func mapView(_ mapView: MLNMapView, viewFor annotation: MLNAnnotation) -> MLNAnnotationView? {
            // **The role travels ON the annotation**, so this reads nothing the coordinator owns.
            // Neither of the two obvious alternatives is safe here: the title is display copy (one
            // edit to a string and the answer pin turns red), and comparing identity against a
            // stored property is what crashed — MapLibre re-enters this from inside `addAnnotation`,
            // while the property being compared against is mid-write.
            let role = (annotation as? RolePointAnnotation)?.role ?? .guess
            let view = mapView.dequeueReusableAnnotationView(withIdentifier: role.reuseIdentifier)
                as? PinDotView ?? PinDotView(reuseIdentifier: role.reuseIdentifier)
            view.fill = role.color
            return view
        }

        func mapView(_ mapView: MLNMapView, didFinishLoading style: MLNStyle) {
            styleLoaded = true
            frameTheWorldIfReady(on: mapView)
            // S124 — a path that arrived before the style did. Without this it is silently dropped,
            // which is the usual case on the reveal rather than the rare one.
            if let pending = pathPending {
                pathPending = nil
                syncPath(pending, on: mapView)
            }
        }

        /// The pins are markers, not buttons — a callout would cover the board and says nothing the
        /// player does not already know.
        func mapView(_ mapView: MLNMapView, annotationCanShowCallout annotation: MLNAnnotation) -> Bool {
            false
        }
    }
}

/// The seam between the SwiftUI zoom buttons and the map they drive.
@MainActor
final class MapZoomControl {

    weak var map: MLNMapView?

    /// One zoom level in or out, clamped to the same bounds the gestures obey.
    func step(_ delta: Double) {
        guard let map else { return }
        map.setZoomLevel(min(max(map.zoomLevel + delta, MIN_ZOOM), MAX_ZOOM), animated: true)
    }
}

/// S115 — *"zoom controls seem to overlap with the pin sometimes so they seem unresponsive"* (user).
///
/// They were not overlapping anything: **the tap target was the glyph.** A `.plain` button hit-tests
/// its LABEL, an `Image` hit-tests the shape it draws, and the rounded-rect background was applied to
/// the Button from the outside — so the visible control was 36 pt of chrome around a `+` sign a few
/// points across, and every tap that missed the strokes fell through to the map and dropped a pin
/// instead. Which is exactly what *"overlaps with the pin"* looks like from the outside.
///
/// The background moves INSIDE the label and `contentShape` makes the whole square tappable. 44 pt
/// because that is the minimum touch target, and this one had been failing it by a wide margin.
private struct ZoomButton: View {
    let symbol: String
    let label: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: symbol)
                .font(.body.weight(.semibold))
                .frame(width: 44, height: 44)
                .background(.regularMaterial, in: .rect(cornerRadius: 10))
                .overlay(RoundedRectangle(cornerRadius: 10).stroke(.separator))
                .contentShape(.rect(cornerRadius: 10))
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
    }
}

/// An `MLNMapView` that reports the first non-zero size it is laid out at.
///
/// SwiftUI's `makeUIView` runs before layout, so the world zoom — which is a function of the viewport
/// width — cannot be computed there. Doing it in `updateUIView` instead is not reliable either: the
/// first update can arrive before the first layout pass.
final class SizeAwareMapView: MLNMapView {

    /// Called exactly once, with the first non-zero bounds size.
    var onFirstSize: ((CGSize) -> Void)?

    private var reported = false

    override func layoutSubviews() {
        super.layoutSubviews()
        guard !reported, bounds.width > 0, bounds.height > 0 else { return }
        reported = true
        onFirstSize?(bounds.size)
        onFirstSize = nil
    }
}

/// Which pin this is. Everything that differs between the two hangs off here, so there is one place
/// to look and no second copy to disagree with.
enum PinRole {
    case guess
    case answer

    var color: UIColor { self == .answer ? ANSWER_COLOR : GUESS_COLOR }
    var reuseIdentifier: String { self == .answer ? "answer-pin" : "guess-pin" }
    var title: String { self == .answer ? "Pip was here" : "Your guess" }
}

/// An `MLNPointAnnotation` that knows which pin it is.
final class RolePointAnnotation: MLNPointAnnotation {
    var role: PinRole = .guess
}

/// Android draws its pins as a `CircleLayer` — 9 dp radius, 2 dp white stroke. This is that circle.
private final class PinDotView: MLNAnnotationView {

    var fill: UIColor = .red { didSet { setNeedsDisplay() } }

    init(reuseIdentifier: String) {
        super.init(reuseIdentifier: reuseIdentifier)
        frame = CGRect(x: 0, y: 0, width: 22, height: 22)
        backgroundColor = .clear
        isUserInteractionEnabled = false
        layer.cornerRadius = 11
        layer.borderWidth = 2
        layer.borderColor = UIColor.white.cgColor
        layer.shadowColor = UIColor.black.cgColor
        layer.shadowOpacity = 0.3
        layer.shadowRadius = 3
        layer.shadowOffset = .zero
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func layoutSubviews() {
        super.layoutSubviews()
        layer.backgroundColor = fill.cgColor
    }
}
