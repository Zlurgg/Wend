package uk.co.zlurgg.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.maplibre.compose.camera.CameraFit
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.value.LineCap
import org.maplibre.compose.expressions.value.LineJoin
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.map.LocalMapState
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.overlay.AttributionDefaults
import org.maplibre.compose.overlay.AttributionLinks
import org.maplibre.compose.overlay.MapOverlayScope
import org.maplibre.compose.overlay.MaplibreLogo
import org.maplibre.compose.overlay.ScaleBar
import org.maplibre.compose.overlay.ScaleBarMeasure
import org.maplibre.compose.overlay.ScaleBarMeasures
import org.maplibre.compose.overlay.attributions
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.DpPadding
import org.maplibre.spatialk.geojson.BoundingBox
import org.maplibre.spatialk.geojson.Position

/**
 * S59 — the map surface for the pin-drop guess mechanic. Tap to drop the guess pin ([onTap] non-null,
 * ASKING); on reveal ([onTap] null) it's read-only and shows both the guess pin (red) and the answer
 * pin (green).
 *
 * The map is the whole world at first (a global anchor pool → "which country?" is a real question).
 * Coordinates are GeoJSON order [longitude, latitude]; [Position] takes them as named args.
 *
 * S62 — the camera is now hoisted to [MapPane] (as a `MapState` since maplibre-compose 0.20) (so the `+/−` zoom buttons can drive it) and the map
 * fills whatever [modifier] it's given (it's a fixed sibling of the chat thread, not a child of the
 * scroller — which is what resolves the S60 pan/pinch-vs-scroll gesture fight).
 *
 * S62b — the base style is now OpenFreeMap "liberty" (a full OSM vector style — towns, cities, roads,
 * POI labels), not the maplibre demo tiles (countries-only, unusable for guessing a place). Free, no
 * API key, no signup. If the style host is ever unreachable the map falls back to blank tiles; the pin
 * layers still work. Loaded once per map; MapLibre caches the vector tiles on-device.
 */
private val GUESS_COLOR = Color(0xFFD84315)   // deep orange-red — the user's dropped pin
private val ANSWER_COLOR = Color(0xFF2E7D32)  // green — where Pip actually went (reveal only)
// S124 — the path is a muted grey-blue: legible on both land and sea tiles, and deliberately quieter
// than either pin. It explains the arrow; it is not a third thing to look at.
private val PATH_COLOR = Color(0xFF5A6B7A)
private val MAP_STYLE = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty")

// S63 — LOCK rotate + tilt. The chat "this way to the spot" arrow (drawn at the geographic bearing)
// assumes the map is north-up 2D; a rotate/tilt gesture breaks that, so the arrow would point wrong.
// Scroll (pan) + zoom stay on.
// S103 — 0.15.0 expressed that as the `GestureOptions.RotationLocked` preset. 0.20.0 replaced the
// gesture flags with `MapInteractions` and has no locked preset, so this is the same policy written
// as the two axes it turns off — `MapInteractions.None` minus its pan and zoom lines.
private val MAP_INTERACTIONS = MapInteractions {
    camera {
        rotate { enabled = false }
        pitch { enabled = false }
    }
}

// S103 — the overlay is `MapOverlay.Default` minus the compass, and the attribution is the
// load-bearing half: the tiles are served under a licence that requires it, so an empty overlay
// would be the silent way to break the terms while making the build pass. The compass goes because
// under the rotation lock above the bearing is always 0.
//
// S104 — the scale bar is the library's (user's call), with the GAME speaking the device's unit
// too — see [formatDistance]. `ScaleBar` rather than Default's `DisappearingScaleBar`: this is a
// distance-judgement game, so the bar earns permanent screen space. The viewport is read INSIDE the
// lambda, as the library's own Default does, so it is sampled at draw time rather than recomposing
// the overlay on every camera frame.
//
// 0.20.0's default measures add a SECOND unit beneath the first (mi over km on a US locale), which
// is two units on a surface S104 decided speaks one. So the bar gets exactly the unit
// [formatDistance] uses, from the same [deviceUsesMiles] — one rule, one unit, both surfaces.
private val SCALE_BAR_MEASURES
    get() = ScaleBarMeasures(
        primary = if (deviceUsesMiles()) ScaleBarMeasure.FeetAndMiles else ScaleBarMeasure.Metric,
    )

@Composable
private fun MapOverlayScope.GameMapOverlay() {
    val mapState = checkNotNull(LocalMapState.current)
    val measures = remember { SCALE_BAR_MEASURES }
    ScaleBar(
        metersPerDp = { mapState.viewport?.metersPerDpAtCenter ?: 0.0 },
        modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
        measures = measures,
    )
    Row(
        Modifier.align(Alignment.BottomStart).fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MaplibreLogo()
        CollapsedAttribution(mapState)
    }
}

/**
 * S104 — **the attribution starts COLLAPSED to its ⓘ** (user). 0.20.0's `ExpandingAttributionButton`
 * remembers `expanded = true` with no way to start it closed — the 0.15.0 `(expanded, onClick)`
 * overload is gone — and that is what put a full-width pill over the MapLibre logo. So this is the
 * same ⓘ and the same links from the library's own parts, starting closed.
 *
 * **Still compliant** — OSM/OpenMapTiles require attribution to be PRESENT and reachable, not
 * permanently expanded, and a tap-to-open ⓘ is the pattern MapLibre and Mapbox both ship. The logo
 * stays: it is the credit that is always visible.
 */
@Composable
private fun CollapsedAttribution(mapState: MapState) {
    var open by remember { mutableStateOf(false) }
    val attributions = mapState.style.attributions()
    if (attributions.isEmpty()) return
    Row(
        Modifier.padding(4.dp).background(AttributionDefaults.ContainerColor, RoundedCornerShape(24.dp)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (open) AttributionLinks(attributions, Modifier.padding(start = 12.dp).weight(1f, fill = false))
        AttributionDefaults.button { open = !open }
    }
}

@Composable
fun GuessMap(
    mapState: MapState,
    onTap: ((lat: Double, lng: Double) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val interactions = remember(onTap) {
        MapInteractions(MAP_INTERACTIONS) {
            callbacks {
                click {
                    onEvent { clickEvent ->
                        val pos = clickEvent.position
                        if (onTap != null && pos != null) {
                            onTap(pos.latitude, pos.longitude)
                            ClickResult.Consume
                        } else {
                            ClickResult.Pass
                        }
                    }
                }
            }
        }
    }

    MaplibreMap(
        modifier = modifier,
        state = mapState,
        interactions = interactions,
        overlay = { GameMapOverlay() },
    )
}

@Composable
private fun pinCircle(id: String, pin: LatLng, color: Color) {
    val source = rememberGeoJsonSource(data = GeoJsonData.JsonString(pointFeatureJson(pin)))
    CircleLayer(
        id = id,
        source = source,
        color = const(color),
        radius = const(9.dp),
        strokeColor = const(Color.White),
        strokeWidth = const(2.dp),
    )
}

/**
 * S124 — **the great-circle route from the guess pin to the answer** (see
 * [uk.co.zlurgg.game.greatCirclePath]). One layer for every segment: the path is already split at
 * the antimeridian, and a MultiLineString is how you tell the renderer those halves are not joined.
 *
 * Dashed and thinner than a pin's stroke, because it is an EXPLANATION rather than a game object —
 * on a world-scale reveal it can run half the globe, and a solid heavy line would be the loudest
 * thing on the board instead of the two pins it connects.
 */
@Composable
private fun greatCircleLine(segments: List<List<LatLng>>) {
    val source = rememberGeoJsonSource(data = GeoJsonData.JsonString(multiLineFeatureJson(segments)))
    LineLayer(
        id = "guess-path",
        source = source,
        color = const(PATH_COLOR),
        width = const(2.dp),
        dasharray = const(listOf(2f, 2f)),
        cap = const(LineCap.Round),
        join = const(LineJoin.Round),
    )
}

/** A MultiLineString FeatureCollection — coordinates are [longitude, latitude], as GeoJSON wants. */
private fun multiLineFeatureJson(segments: List<List<LatLng>>): String {
    val coordinates = segments.joinToString(",") { segment ->
        segment.joinToString(",", prefix = "[", postfix = "]") { "[${it.lng},${it.lat}]" }
    }
    return """{"type":"FeatureCollection","features":[{"type":"Feature","properties":{},""" +
        """"geometry":{"type":"MultiLineString","coordinates":[$coordinates]}}]}"""
}

/** A single-Point GeoJSON FeatureCollection at [pin] — coordinates are [longitude, latitude]. */
private fun pointFeatureJson(pin: LatLng): String =
    """{"type":"FeatureCollection","features":[{"type":"Feature","properties":{},""" +
        """"geometry":{"type":"Point","coordinates":[${pin.lng},${pin.lat}]}}]}"""

// S62 — the map first frames the whole world (a global anchor pool → "which country?" is a real
// question). zoom 0.4 ≈ the whole globe; the `+/−` buttons step it in/out from there.
private val WORLD_START = CameraPosition(center = Position(latitude = 25.0, longitude = 5.0), zoom = 0.4)
private const val MIN_ZOOM = 0.0
private const val MAX_ZOOM = 18.0

// S62 — on the reveal (read-only map with an answer pin) start zoomed in on where Pip actually went,
// rather than the whole globe — otherwise the payoff (the green answer pin next to your red guess) is
// two specks the user has to hunt for. A mid zoom shows the region; they can zoom out to find a far-off
// guess.
//
// S128 — **this is now the ONE-PIN fallback, not the reveal's framing.** The parenthetical that stood
// here said framing both pins "would need a bounding-box animate — deferred as a playtest polish";
// S125 wrote that box in `commonMain` ([revealBounds]) and iOS started calling it. The animate below
// is the deferred half, arriving three sessions after the geometry it needs. This constant keeps the
// case `revealBounds` returns null for and hands back to the camera: a game with no guess pin, where
// there is no pair to frame and centring on the answer is still the right answer.
private const val REVEAL_ZOOM = 3.0

/**
 * S62 — the map pane: a [GuessMap] filling the pane, with `+/−` zoom buttons overlaid top-end. The
 * camera is owned here (hoisted out of [GuessMap]) so the buttons can drive it — no gesture dependency,
 * which is what makes zoom work on the emulator where pinch is unreliable. As a fixed sibling of the
 * chat thread (not a child of a scroller) the map owns its own pan/tap gestures — the S60 fix.
 */
@Composable
fun MapPane(
    guessPin: LatLng?,
    answerPin: LatLng?,
    onTap: ((lat: Double, lng: Double) -> Unit)?,
    modifier: Modifier = Modifier,
    fitFrame: MapFrame? = null,
    /**
     * S106 — **a token that changes every time the map bounces a pin**, which re-runs the fit below.
     *
     * Not a second frame: the board goes back to the SAME [fitFrame] it was already showing. What
     * changes is that it goes back at all — see [GameState.pinRefusals] for the playtest this comes
     * from. Any value works as long as it differs from the last one; the caller passes a count.
     */
    refitToken: Int = 0,
    /** S124 — the great-circle path to draw, from [uk.co.zlurgg.game.guessPathSegments]. */
    pathSegments: List<List<LatLng>> = emptyList(),
) {
    // Reveal (read-only + an answer pin) lands on the answer; play (tappable) starts on the whole globe.
    val firstPosition = if (onTap == null && answerPin != null) {
        CameraPosition(center = Position(latitude = answerPin.lat, longitude = answerPin.lng), zoom = REVEAL_ZOOM)
    } else {
        WORLD_START
    }
    val mapState = rememberMapState(
        baseStyle = MAP_STYLE,
        initialCameraPosition = firstPosition,
    ) {
        // S124 — the great-circle path, FIRST so both pins draw on top of it. It is empty unless the
        // arm is on and both pins are already on the board ([uk.co.zlurgg.game.guessPathSegments],
        // which owns that rule for both front-ends).
        if (pathSegments.isNotEmpty()) greatCircleLine(pathSegments)
        guessPin?.let { pinCircle("guess-pin", it, GUESS_COLOR) }
        answerPin?.let { pinCircle("answer-pin", it, ANSWER_COLOR) }
    }
    // S95 Build 1 — **the board shrinks to the unit the player has earned.** Keyed on [fitFrame], so
    // it fires once per rung established and never fights a pan afterwards: the player is free to move
    // around inside (and outside — the commit is what gets refused, not the gesture).
    //
    // Fit-on-advance rather than clamping the pan, deliberately. Clamping is more forceful but reads as
    // the map fighting you, and the commit-time check already catches anyone who pans away — so the
    // clamp would buy nothing but friction.
    //
    // S96 — **re-frame the board to the level of the guess the player just got right** (user): show
    // the WHOLE of the unit they have established, centred on it, zoomed to fit. It does not leak —
    // they were just told this country or region, so its extent is information they already hold.
    //
    // Which box that is, and the one case where there isn't one, is [establishedFrame]'s decision:
    // the unit's own extent normally, a square around its centroid when the extent is an antimeridian
    // artefact (the USA and France both report −180…+180), and null when there is no usable span at
    // all — in which case pan to the unit and leave the zoom alone.
    //
    // S106 — **and again on every refused pin** ([refitToken]). A player who has panned away and been
    // told *"that's outside Iowa"* is not being fought by a board that returns to Iowa — they are being
    // answered. It is deliberately NOT a clamp: the gesture stays free; only the refusal moves the
    // camera, and the refusal is already a moment the game speaks.
    LaunchedEffect(fitFrame, refitToken) {
        val frame = fitFrame ?: return@LaunchedEffect
        val b = frame.box
        if (b == null) {
            mapState.animateCamera(
                CameraUpdate(center = Position(latitude = frame.lat, longitude = frame.lng)),
            )
            return@LaunchedEffect
        }
        mapState.animateCameraToBounds(
            boundingBox = BoundingBox(west = b.west, south = b.south, east = b.east, north = b.north),
            fit = CameraFit(fitPadding = DpPadding(24.dp, 24.dp, 24.dp, 24.dp)),
        )
    }
    // S128 — **the reveal frames BOTH pins, the short way round** — the behaviour iOS has had since
    // S125. The box comes from `commonMain` ([revealBounds]) rather than from `min`/`max` here: a
    // camera that disagreed with the great-circle path drawn through it would make the path unreadable
    // on one platform only (S125 caught the iOS copy framing a 2,200 km miss as a 544° span).
    //
    // **`box.east` runs past 180 when the short way crosses the antimeridian and is handed over
    // unwrapped**, exactly as the Swift side hands it to `MLNCoordinateBounds`. That is how MapLibre
    // expresses a crossing bound, so clamping here would restore the bug the shared function removes.
    //
    // Null is "there is no pair to frame": [firstPosition] has already centred on the answer.
    LaunchedEffect(guessPin, answerPin, onTap == null) {
        if (onTap != null || answerPin == null) return@LaunchedEffect
        val box = revealBounds(guessPin, answerPin) ?: return@LaunchedEffect
        mapState.animateCameraToBounds(
            boundingBox = BoundingBox(
                west = box.west,
                south = box.south,
                east = box.east,
                north = box.north,
            ),
            fit = CameraFit(fitPadding = DpPadding(24.dp, 24.dp, 24.dp, 24.dp)),
        )
    }

    Box(modifier) {
        GuessMap(
            mapState = mapState,
            onTap = onTap,
            modifier = Modifier.matchParentSize(),
        )
        Column(
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        ) {
            ZoomButton("+") {
                mapState.setCameraPosition(
                    mapState.cameraPosition.copy(
                        zoom = (mapState.cameraPosition.zoom + 1).coerceIn(MIN_ZOOM, MAX_ZOOM),
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            ZoomButton("−") {   // U+2212 minus sign (reads better than a hyphen at this size)
                mapState.setCameraPosition(
                    mapState.cameraPosition.copy(
                        zoom = (mapState.cameraPosition.zoom - 1).coerceIn(MIN_ZOOM, MAX_ZOOM),
                    )
                )
            }
        }
    }
}

@Composable
private fun ZoomButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(PAPER.copy(alpha = 0.92f), RoundedCornerShape(8.dp))
            .border(1.dp, DIVIDER, RoundedCornerShape(8.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = label,
            style = TextStyle(fontSize = 22.sp, color = INK, fontWeight = FontWeight.Medium),
        )
    }
}
