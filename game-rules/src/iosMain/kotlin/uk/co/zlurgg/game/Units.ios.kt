package uk.co.zlurgg.game

import platform.Foundation.NSLocale
import platform.Foundation.countryCode
import platform.Foundation.currentLocale

/**
 * iOS asks `NSLocale` for the region and reuses the SHARED region lists, rather than reading
 * `usesMetricSystem`. Two reasons: the lists are the maplibre rule the Android side mirrors, so both
 * platforms answer identically for a given region; and `usesMetricSystem` conflates the measurement
 * system with distance units, which is exactly the distinction S104 had to get right for the UK
 * (metric system, miles on the roads).
 */
actual fun deviceUsesMiles(): Boolean = regionUsesMiles(NSLocale.currentLocale.countryCode)
