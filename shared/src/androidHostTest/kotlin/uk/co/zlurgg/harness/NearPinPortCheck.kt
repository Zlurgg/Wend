package uk.co.zlurgg.harness

import java.io.File
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * S89 — THE PORT-CHECK, re-based from `near_pin.py` onto **`cat_pins`** (`pin_ab.py`). Runs the real
 * [NearPinFetcher] against live Wikidata + Wikipedia on the exact coordinates of the S88 A/B and
 * diffs the pins it returns against the ones that A/B actually fed.
 *
 * **This is the session's verification bar, and a green unit-test suite is not it.** Every failure
 * mode this pipeline has is silent — a dead category reads as a place with no museums, a redaction
 * that eats a description reads as an article with no intro, a tie that resolves differently between
 * runs breaks menu-matching without breaking anything visible — so the only check that means
 * anything is running the shipped class and comparing named pins against a reference a human read.
 *
 * It also prints **what would be fed**: label plus the redacted, capped description, i.e.
 * [renderNearPinLine] on the output of [NearPin.redactedFor]. The town-name strip is the one part of
 * this session with no host-side reference at all, so the table is where it gets read.
 *
 * **Opt-in.** It makes ~70 live requests and takes minutes, so `./gradlew test` must not run it:
 *
 * ```
 * ./gradlew :shared:testAndroidHostTest --tests '*NearPinPortCheck*' -DwendPortCheck=1 --info
 * ```
 *
 * It writes a markdown table to `docs/test-results/session-89/port-check.md`. Read the table; do not
 * read the green tick. The assertion at the end is deliberately weak (it only catches a pipeline
 * that returns nothing at all) because the interesting outcome is *which* pins differ and why, and
 * that is a judgement no assertion can make.
 */
class NearPinPortCheck {

    @Test
    fun `the kotlin per-category fetch returns the reference pins`() {
        if (System.getProperty("wendPortCheck") == null) {
            println("NearPinPortCheck skipped — pass -DwendPortCheck=1 to run it (live network).")
            return
        }
        val repoRoot = File(System.getProperty("user.dir")).parentFile
        val reference = File("${System.getProperty("user.home")}/StudioProjects/quant-spike/out/pin_ab_s88ab.json")
        assertTrue(reference.exists(), "reference output missing at $reference — run pin_ab.py first")

        val json = Json { ignoreUnknownKeys = true; isLenient = true }
        val records = json.parseToJsonElement(reference.readText()).jsonArray.map { it.jsonObject }
        assertTrue(records.size >= 8, "expected the 8 S88 anchors, found ${records.size}")

        val fetcher = NearPinFetcher()
        val rows = mutableListOf<String>()
        val fed = mutableListOf<String>()
        val elapsed = mutableListOf<Int>()
        var pinned = 0
        var overlapping = 0
        try {
            for (rec in records) {
                val anchor = rec["anchor"]?.jsonPrimitive?.contentOrNull ?: continue
                val coord = rec["coord"]?.jsonArray ?: continue
                val lat = coord[0].jsonPrimitive.doubleOrNull ?: continue
                val lng = coord[1].jsonPrimitive.doubleOrNull ?: continue
                val want = rec["cats"]?.jsonArray?.mapNotNull {
                    it.jsonObject["label"]?.jsonPrimitive?.contentOrNull
                }.orEmpty().distinct()

                val started = System.currentTimeMillis()
                // A remote failure must NOT read as "no eligible pin" — that conflation cost S88 two
                // wrong rows before it was caught.
                val got = try {
                    runBlocking { fetcher.fetch(anchor, lat, lng) }
                } catch (e: NearPinFetchException) {
                    rows += "| $anchor | ${want.size} | **FETCH FAILED** | | ${e.message} |"
                    println("port-check %-45s FETCH FAILED: %s".format(anchor, e.message))
                    continue
                }
                val seconds = ((System.currentTimeMillis() - started) / 100).toInt()
                elapsed += seconds
                if (got.isNotEmpty()) pinned++

                // The redaction runs against the same term the game passes: the anchor. (The resolved
                // article title is the other, and on these anchors it equals the label.) The COUNTRY
                // is deliberately absent — it was in this list for one batch and came out; if it is
                // added back here the check stops reporting what the game actually feeds.
                val known = listOf(anchor)
                val redacted = got.map { it.redactedFor(known) }
                val shared = redacted.count { it.label in want }
                if (shared > 0) overlapping++
                rows += "| %s | %d | %d | %d | %s |".format(
                    anchor, want.size, redacted.size, shared,
                    redacted.joinToString("; ") { "${it.label} (${it.category}, ${it.sitelinks} sl)" },
                )
                fed += buildString {
                    appendLine("### $anchor — ${redacted.size} pin(s), ${seconds / 10.0}s")
                    appendLine()
                    if (want.isNotEmpty()) appendLine("*reference fed:* ${want.joinToString("; ")}")
                    appendLine()
                    redacted.forEach { appendLine("- ${renderNearPinLine(it)}") }
                    if (redacted.any { it.description.isBlank() }) {
                        appendLine()
                        appendLine("> a blank description above is a pin the STRIP emptied — read it.")
                    }
                }
                println(
                    "port-check %-38s ref=%d kotlin=%d shared=%d  %.1fs  %s"
                        .format(anchor.take(38), want.size, redacted.size, shared, seconds / 10.0,
                            redacted.firstOrNull()?.label.orEmpty()),
                )
            }
        } finally {
            fetcher.close()
        }

        val out = File(repoRoot, "docs/test-results/session-89/port-check.md")
        out.parentFile.mkdirs()
        out.writeText(
            buildString {
                appendLine("# S89 — Kotlin per-category fetch vs `cat_pins`, same coordinates")
                appendLine()
                appendLine("Generated by `NearPinPortCheck`. The reference column is the S88 A/B's own")
                appendLine("`cats` (`out/pin_ab_s88ab.json`) — the pins that produced the 6/8 naming result.")
                appendLine("Wikidata moves under both, so the bar is overlap and shape, not equality.")
                appendLine()
                appendLine("**$pinned of ${records.size} anchors return a pin; $overlapping share at least one with the reference.**")
                appendLine("**Median fetch ${median(elapsed) / 10.0}s** (S88 measured 12.2s for per-category, 14.4s for the S87 pipeline).")
                appendLine()
                appendLine("| anchor | ref pins | kotlin pins | shared | kotlin pins (category, sitelinks) |")
                appendLine("|---|---|---|---|---|")
                rows.forEach { appendLine(it) }
                appendLine()
                appendLine("## What would be fed — the redacted, capped lines")
                appendLine()
                appendLine("Exactly the menu lines the opener message gets, town-name strip applied.")
                appendLine()
                fed.forEach { appendLine(it) }
            },
        )
        println("\nWrote $out — $pinned/${records.size} have a pin, $overlapping/${records.size} overlap the reference.")

        // Deliberately weak: the table is the deliverable, not this line. S88 measured one anchor in
        // eight returning nothing, so "most anchors get a pin" is the only claim that holds.
        assertTrue(pinned >= records.size - 2, "the pipeline returned no pin for more than two anchors")
    }
}
