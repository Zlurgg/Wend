package uk.co.zlurgg.platform

/**
 * S111 — a stable content fingerprint, so "did the model produce the same text again" becomes a
 * MEASUREMENT rather than an inference.
 *
 * It exists because S111 watched two runs of the same anchor and the same prompt both report 612
 * chars and concluded nothing from it: equal length is not equal text. Greedy reproduction is a
 * pre-registered row for the Apple arm (which exposes no seed, so determinism is the only
 * reproducibility it can offer), and a row needs a value.
 *
 * **FNV-1a, 64-bit, over UTF-8 bytes.** Chosen for the one property that matters here: it is fully
 * specified, so a JVM run and a Kotlin/Native run must agree, and the tests check exactly that on
 * the published vectors. `String.hashCode` would not do — 32 bits collides far too readily for a
 * corpus of generations, and it is a JVM contract this project would then be leaning on across a
 * boundary it does not control.
 *
 * NOT a cryptographic hash and never to be used as one.
 */
fun fnv1a64(text: String): ULong {
    var hash = 0xcbf29ce484222325UL
    for (byte in text.encodeToByteArray()) {
        hash = hash xor (byte.toUByte().toULong())
        hash *= 0x100000001b3UL
    }
    return hash
}

/** [fnv1a64] as 16 lowercase hex digits — what goes in a log line or a record. */
fun textFingerprint(text: String): String {
    val hex = fnv1a64(text).toString(16)
    return "0".repeat(16 - hex.length) + hex
}
