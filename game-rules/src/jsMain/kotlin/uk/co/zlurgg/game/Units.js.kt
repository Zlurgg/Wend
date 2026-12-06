package uk.co.zlurgg.game

/**
 * S137 — the browser locale's region through the SHARED region lists, as iOS and the JVM do
 * (`web-game-and-site` §2.3: units follow the browser locale). `en-GB` → `GB`; a bare `en` → no
 * region, which the lists read as metric.
 */
actual fun deviceUsesMiles(): Boolean = regionUsesMiles(browserRegion())

private fun browserRegion(): String? = js("(new Intl.Locale(navigator.language)).region || null")
