package uk.co.zlurgg.platform

import java.text.Normalizer

/** Unchanged from what `namedInOpener` did before the move: NFD, then drop the combining marks. */
actual fun foldDiacritics(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
