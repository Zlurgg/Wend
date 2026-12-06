package uk.co.zlurgg.game

import java.util.Locale

/** The JDK has no measurement-system API, so the host uses the shared region lists, as iOS does. */
actual fun deviceUsesMiles(): Boolean = regionUsesMiles(Locale.getDefault().country)
