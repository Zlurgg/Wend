package uk.co.zlurgg.platform

import platform.Foundation.NSDiacriticInsensitiveSearch
import platform.Foundation.NSString
import platform.Foundation.stringByFoldingWithOptions

/**
 * `stringByFoldingWithOptions(.diacriticInsensitive)` is Foundation's name for exactly this
 * operation — decompose and drop the marks — and is what Apple's own search paths use. Preferred
 * over decomposing by hand and stripping `\p{M}`, because Kotlin/Native's regex engine is a
 * different implementation from the JVM's and this repo has been bitten by a regex dialect
 * difference before ([[project-android-icu-regex]]).
 */
actual fun foldDiacritics(s: String): String =
    (s as NSString).stringByFoldingWithOptions(NSDiacriticInsensitiveSearch, locale = null)
