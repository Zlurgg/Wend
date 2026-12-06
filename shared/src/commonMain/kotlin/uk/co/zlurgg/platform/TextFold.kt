package uk.co.zlurgg.platform

/**
 * S111 — strip diacritics so `namedInOpener` matches "Sao Paulo" against "São Paulo".
 *
 * Was `java.text.Normalizer.normalize(s, NFD)` followed by a `\p{M}+` strip, written fully qualified
 * and therefore invisible to the import audit. Unicode normalisation is one of the few genuinely
 * platform-provided text operations — neither platform's implementation is expressible in common
 * Kotlin — so it is an `expect`, and the SURROUNDING rules (lowercasing, `&` → `and`, the
 * punctuation collapse) stay shared where they belong.
 */
expect fun foldDiacritics(s: String): String
