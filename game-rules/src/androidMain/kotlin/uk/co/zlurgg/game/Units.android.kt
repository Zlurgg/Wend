package uk.co.zlurgg.game

import android.icu.util.LocaleData
import android.icu.util.ULocale
import android.os.Build
import java.util.Locale

/**
 * The Android half of the unit read. **The rule is the LIBRARY's rule, deliberately** — mirrored
 * from maplibre-compose's `ScaleBarMeasure.android.kt` so the scale bar and the chat cannot disagree
 * on one screen (S104). Those library symbols are `internal`, so this is a copy and can drift;
 * [UnitsTest] pins the cases that matter.
 */
fun usesMiles(locale: Locale = Locale.getDefault()): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        when (LocaleData.getMeasurementSystem(ULocale.forLocale(locale))) {
            LocaleData.MeasurementSystem.SI -> return false
            LocaleData.MeasurementSystem.US, LocaleData.MeasurementSystem.UK -> return true
            else -> Unit  // unknown — fall through to the region lists
        }
    }
    return regionUsesMiles(locale.country)
}

actual fun deviceUsesMiles(): Boolean = usesMiles()

/** Locale-explicit overload, for the tests that pin the region behaviour. */
fun formatDistance(km: Double, locale: Locale): String = formatDistance(km, usesMiles(locale))
