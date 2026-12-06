package uk.co.zlurgg.harness

/**
 * S83 — the one User-Agent every outbound request carries.
 *
 * **Why this is not cosmetic.** Wikimedia's User-Agent policy makes contact information
 * *mandatory* — `<client>/<version> (<contact>) <library>/<version>` — and their rate-limit docs
 * state that non-compliant clients "fall to the lowest class of rate limits". Ours previously read
 * `Wend/0.1 (bench; on-device AI research)`: a name and a version, but nothing anyone could reach.
 * That cost nothing for as long as the limits were unenforced, and then stopped being free: S83's
 * first run on real hardware had the anchor picker 429'd on all five rerolls
 * (`You are making too many requests`), fall through to a curated anchor — which would have
 * silently violated [[feedback-fresh-anchors-each-pass]] — and then fail that fetch too.
 *
 * The trigger was NOT request volume in absolute terms. The documented anonymous ceiling is 100
 * req/s per IP and a capture burst is ~20 requests over five seconds; we were nowhere near it. We
 * were in the lowest bucket, where the ceiling is far lower. Nor was it anything this repo changed
 * — S82's menu 13→18 widened how many listings are parsed out of ONE article, not how many articles
 * are fetched. Wikimedia began deploying global API rate limits through 2026 to cut unauthenticated
 * automated traffic, and enforcement is what changed underneath us
 * ([[feedback-verify-current-standards]] — checked against the live policy, not from priors).
 *
 * Applies to every service we call, not only Wikimedia: Nominatim's usage policy asks for an
 * identifying agent on the same grounds, and Open-Meteo and Overpass are shared free
 * infrastructure. One constant rather than five string literals, because five copies of a contact
 * address is five chances for one of them to drift out of date.
 *
 * The contact is a general-purpose project address supplied by the maintainer, deliberately not a
 * personal one.
 */
const val WEND_USER_AGENT = "Wend/0.1 (on-device AI research bench; zlurgg.marq@gmail.com) ktor/3.5.0"

/**
 * The same identity for the Coil image pipeline, which fetches from upload.wikimedia.org over
 * OkHttp rather than Ktor. Split only so the library half of the string stays honest — S57/S62 found
 * Coil's *default* OkHttp agent getting 403'd by Commons, which is the same policy biting one layer
 * down.
 */
const val WEND_USER_AGENT_OKHTTP = "Wend/0.1 (on-device AI research bench; zlurgg.marq@gmail.com) okhttp/5"

/**
 * The same identity for the iOS image pipeline, which fetches from Commons over `URLSession`.
 *
 * S115 — **`AsyncImage` cannot carry a header at all**, so the S114 port shipped the one request
 * path in the app with no agent on it: every Kotlin fetcher sets [WEND_USER_AGENT], Android's Coil
 * pipeline sets [WEND_USER_AGENT_OKHTTP], and the iOS postcard sent URLSession's default — a string
 * with no contact address in it, which is the lowest rate-limit class by Wikimedia's own policy and
 * the exact condition under which an image silently does not arrive.
 *
 * Third copy of one identity, and the file's own argument applies: the library half is what differs,
 * so only the library half is written twice.
 */
const val WEND_USER_AGENT_URLSESSION =
    "Wend/0.1 (on-device AI research bench; zlurgg.marq@gmail.com) URLSession/1"
