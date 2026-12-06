package uk.co.zlurgg.platform

import java.text.Normalizer

/** The Android actual verbatim — `java.text.Normalizer` is the JDK's, so the fold is identical. */
actual fun foldDiacritics(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
