package uk.co.zlurgg.game

import kotlin.math.roundToInt

/**
 * S104 — the unit the PLAYER is shown, and nothing else.
 *
 * S62b drew our own always-km scale bar because the library's follows the device locale and the game
 * spoke km, so the two could disagree on one screen. S104 resolves that the other way (user's call):
 * the library's bar comes back and **the game speaks the device's unit too**. One rule, both surfaces.
 *
 * ## The rule is the LIBRARY'S rule, deliberately
 *
 * Mirrored from maplibre-compose 0.15.0 `ScaleBarMeasure.android.kt` + `ScaleBarMeasures.kt`, because
 * "so they match" is only true if we compute the same answer it does:
 *
 *  - API 28+: `LocaleData.getMeasurementSystem` — `SI` → km, `US` → miles, `UK` → miles.
 *  - Below 28 (minSdk is 24), or an unknown system: the library's own region lists.
 *
 * Note **`UK` is miles**, not km — the library maps it to `YardsAndMiles`, which matches how the UK
 * actually signs road distances. A GB device therefore reads miles on both the bar and in the chat.
 *
 * Those library symbols are `internal`, so this is a copy and can drift when the library changes its
 * lists. [UnitsTest] pins the cases that matter; if the bar and the chat ever disagree on a device,
 * this file is the first place to look.
 *
 * ## What this does NOT touch
 *
 * **Only the two player-facing strings.** Records, logs, scoring, the bands and `MAX_FRAME_EDGE_KM`
 * stay in km, because `tools/read_ladder.py` parses the recorded guess text (`pin(lat,lng) BAND Nkm`,
 * built in `GameSession.recordGuess`) and reads `band[2]` as the distance. A locale-varying record
 * would make the instrument depend on a device setting — the standing rule about a denominator moving
 * silently, in its most literal form. Locale lives at the render edge; km lives everywhere a number is
 * stored or measured.
 */

// S111 — SPLIT. The region lists and the arithmetic are pure and moved to `commonMain` with
// `GameSession`; only the question "what does THIS device read?" is per-platform, and that is the
// measurement-system half of the S110 audit's fourth abstraction.

const val KM_PER_MILE = 1.609344

/** Regions that read distance in miles. From the library's `regionsUsingFeetAndMiles`. */
val REGIONS_USING_FEET_AND_MILES = setOf(
    "US", "AS", "GU", "MP", "PR", "VI",  // US and its unincorporated territories
    "FM", "MH", "PW",                    // former US territories / Compact of Free Association
    "LR",                                // Liberia
)

/** Regions that read distance in miles. From the library's `regionsUsingYardsAndMiles`. */
val REGIONS_USING_YARDS_AND_MILES = setOf(
    "GB", "AI", "BM", "FK", "GG", "GI", "GS", "IM", "IO", "JE", "KY", "MS", "PN", "SH", "TC", "VG",
    "BS", "BZ", "GD", "KN", "VC",        // former British overseas territories / colonies
    "MM",                                // Myanmar
)


/**
 * Does [region] (an uppercase ISO country code, or null) read distances in miles?
 *
 * The pure half — no locale object, no ICU — so it is testable on every platform and is what both
 * actuals fall back to. Null or unknown means metric, which is the right default: it is what the
 * overwhelming majority of regions use.
 */
fun regionUsesMiles(region: String?): Boolean {
    val r = region?.uppercase() ?: return false
    return r in REGIONS_USING_FEET_AND_MILES || r in REGIONS_USING_YARDS_AND_MILES
}

/** What THIS device reads. Android consults ICU first; iOS asks `NSLocale` for the region. */
expect fun deviceUsesMiles(): Boolean

/**
 * Format a distance held in km for the player, in the device's unit. Rounds to a whole unit,
 * matching what the call sites did when they were km-only — this changes the UNIT, not the precision.
 */
fun formatDistance(km: Double, usesMiles: Boolean = deviceUsesMiles()): String =
    if (usesMiles) "${(km / KM_PER_MILE).roundToInt()} mi" else "${km.roundToInt()} km"
