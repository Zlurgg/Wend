package uk.co.zlurgg.platform

import kotlin.math.abs

/**
 * S111 — `String.format` is JVM-only and carries no import, so the coupling audit could not see it.
 *
 * **This is not cosmetic.** `"%.4f".format(pin.lat)` builds the recorded guess text
 * (`pin(lat,lng) BAND Nkm`) that `tools/read_ladder.py` parses, so a formatter that merely *looked*
 * right would change the corpus underneath the one instrument that reads it. Cross-checked digit for
 * digit against the JVM formatter it replaces, in `androidHostTest` where that formatter still
 * exists — the same treatment `formatLongDate` got, and for the same reason.
 *
 * ## Why this rounds on DIGITS rather than on `round(v * 10^n)`
 *
 * The obvious implementation is wrong and the cross-check proved it: `0.00005 * 10000` evaluates to
 * `0.49999999999999994`, so scaling-then-rounding prints `0.0000` where the JVM prints `0.0001`.
 * The JVM rounds the double's decimal expansion, not a rescaled binary approximation, so this does
 * too — it takes the shortest round-trip representation (which identifies the double uniquely) and
 * rounds it as a digit string, half-up.
 */
fun formatFixed(value: Double, decimals: Int): String {
    require(decimals >= 0) { "decimals must be >= 0, was $decimals" }
    if (value.isNaN()) return "NaN"
    if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"

    // The SIGN BIT, not `value < 0.0` — which is false for -0.0, because IEEE says -0.0 == 0.0.
    // The JVM formatter prints "-0"; the cross-check caught this and nothing else in 60,000 values.
    val negative = value.toRawBits() < 0

    // `toString()` is the shortest representation that round-trips, so it names this double and no
    // other. Forms: "51.45", "5.0E-5", "1.23E10".
    val repr = abs(value).toString()
    val mantissa = repr.substringBefore('E').substringBefore('e')
    val exponent = repr.substringAfter('E', repr.substringAfter('e', "")).let {
        if (it.isEmpty()) 0 else it.toInt()
    }

    var digits = mantissa.replace(".", "")
    val dot = mantissa.indexOf('.')
    // How many of `digits` sit to the LEFT of the decimal point.
    var pointPos = (if (dot < 0) mantissa.length else dot) + exponent

    // Normalise so the point is not left of the first digit; "0.00005" becomes "000050" with pointPos 0.
    if (pointPos < 0) {
        digits = "0".repeat(-pointPos) + digits
        pointPos = 0
    }

    val keep = pointPos + decimals
    if (keep >= digits.length) {
        digits += "0".repeat(keep - digits.length)
    } else {
        val roundUp = digits[keep] >= '5'
        var kept = digits.substring(0, keep)
        if (roundUp) {
            kept = incrementDecimal(kept)
            if (kept.length > keep) pointPos++      // the carry grew an extra leading digit
        }
        digits = kept
    }

    val intPart = if (pointPos <= 0) "0" else digits.substring(0, pointPos).ifEmpty { "0" }
    val frac = if (decimals == 0) "" else "." + digits.substring(pointPos).padEnd(decimals, '0').take(decimals)
    return (if (negative) "-" else "") + intPart.trimStart('0').ifEmpty { "0" } + frac
}

/** Add one to a decimal digit string, carrying. `""` becomes `"1"`; `"99"` becomes `"100"`. */
private fun incrementDecimal(s: String): String {
    val c = s.toCharArray()
    var i = c.size - 1
    while (i >= 0) {
        if (c[i] == '9') { c[i] = '0'; i-- } else { c[i] = c[i] + 1; return c.concatToString() }
    }
    return "1" + c.concatToString()
}
