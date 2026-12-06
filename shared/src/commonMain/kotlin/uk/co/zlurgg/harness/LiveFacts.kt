package uk.co.zlurgg.harness

import uk.co.zlurgg.platform.Log
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.roundToInt

/**
 * THE LIVE-FACTS CHANNEL — real weather and the real local date, fed to the opener.
 *
 * S81 Phase 1, ported from the host harness's `fetch_live.py` (proven S77). It exists because of a
 * measured failure: fed the Wikivoyage *Climate* prose, Pip walked home through "snow falling
 * softly" at Igls **in August**. Fed the real weather, the same scaffold wrote "the rain slide down
 * the roof like silver beads" ([[project-live-facts-lever]]). Same mechanism as the S71-L1 win — 1-bit
 * narrates fed facts faithfully and confabulates from recall — so the fix is to hand it a fact.
 *
 * Live weather **replaces** the climate prose rather than joining it: feeding a climate average and
 * today's actual weather is a contradiction, and 1-bit has no way to arbitrate one.
 *
 * The only thing decoded here is the **WMO weather-code enumeration**, which is an API enum with
 * documented meanings, not vocabulary we author ([[feedback-ai-driven-choices]]). Everything else is
 * numbers straight from the API.
 *
 * Keyless and free — Open-Meteo needs no API key, and the coordinates are already in hand from the
 * anchor, so this costs one HTTP call and no extra resolve.
 */

/**
 * S91 arm 1 — whether the weather block feeds `- wind N km/h` at all. The one variable of the
 * session's first arm; the reasoning is at the drop site in [renderLiveBlock]. `true` restores v11's
 * feed byte-exact, which is what every number before S91 was measured under.
 */
private const val FEED_WIND = false

/** Open-Meteo's documented WMO WW code table (docs: open-meteo.com/en/docs). An enum decode. */
private val WMO: Map<Int, String> = mapOf(
    0 to "clear sky", 1 to "mainly clear", 2 to "partly cloudy", 3 to "overcast",
    45 to "fog", 48 to "depositing rime fog",
    51 to "light drizzle", 53 to "moderate drizzle", 55 to "dense drizzle",
    56 to "light freezing drizzle", 57 to "dense freezing drizzle",
    61 to "slight rain", 63 to "moderate rain", 65 to "heavy rain",
    66 to "light freezing rain", 67 to "heavy freezing rain",
    71 to "slight snowfall", 73 to "moderate snowfall", 75 to "heavy snowfall",
    77 to "snow grains",
    80 to "slight rain showers", 81 to "moderate rain showers", 82 to "violent rain showers",
    85 to "slight snow showers", 86 to "heavy snow showers",
    95 to "thunderstorm", 96 to "thunderstorm with slight hail", 99 to "thunderstorm with heavy hail",
)

/**
 * Today's real weather where Pip is, plus [localDate] — the local date AT THE PLACE (Open-Meteo
 * resolves the timezone from the coordinates), which is what makes the fed weekday right for Pip
 * rather than right for the phone.
 */
// S112 — @Serializable so a place-matched replay can FREEZE it. The weather is the one part of the
// feed that moves with wall-clock time, and it moved 17 of 20 prompts between two arms run an hour
// apart — enough to perturb the output and put a ±2/20 wobble on the leak row under identical rails.
// An arm comparison that lets its own input drift is measuring the drift.
@kotlinx.serialization.Serializable
data class LiveFacts(
    val localDate: String?,          // "YYYY-MM-DD" in the place's own timezone
    val conditionNow: String?,
    val conditionDay: String?,
    val tempC: Double?,
    val feelsC: Double?,
    val highC: Double?,
    val lowC: Double?,
    val windKmh: Double?,
)

/**
 * The fed block. **Lean by deliberate design** (S77): the fat version got RECITED rather than felt —
 * Rome wrote "the sun hits the Tiber at just above 34°C", New Orleans "the light from 06:22 to
 * 19:50". Precise figures are exactly the vivid detail 1-bit latches onto
 * ([[project-1bit-vivid-detail-hijack]]), so the fix is on the DATA side, not the prompt: no clock
 * times, no percentages, no decimals, temperatures rounded. Condition word FIRST — the distinctive
 * fact leads (primacy).
 *
 * Wind stays a NUMBER. The Beaufort-word variant was built to stop the figure being recited, then
 * read on a fresh draw: km/h was recited in 1/50 candidates and Beaufort in 0/50, with wind narrated
 * either way — the problem it targets barely exists, so it was not adopted
 * ([[feedback-fresh-anchors-each-pass]]). Settled; don't revisit.
 *
 * Returns null when there is nothing worth feeding, so the opener simply gets no weather block —
 * the same gate-out every other optional channel uses.
 */
fun renderLiveBlock(f: LiveFacts, felt: Boolean = true, oneFigure: Boolean = false, noFigure: Boolean = false): String? {
    // S173 — [noFigure] feeds NO temperature: the condition words and the date stay. The °C arm's removal
    // (`docs/plans/session-173-celsius-arm.md`): reach recited the fed figure in 3 of 30 openers beside the
    // "not recited" line, so the figure, not the instruction, is the variable. Defaults off, byte-exact.
    // S162 — [oneFigure] feeds the temperature now and nothing else: no *feels like*, no high/low. The
    // openers copied the bullets near-verbatim (*"—0°C now, feels like -3°C—"*, *"high 14°C, low 3°C"*),
    // 65 of 685 openers S150–S162. Defaults off, byte-exact.
    // S153 — [felt] is the anatomy's U9 arm (`docs/notes/prompt-anatomy.md`); defaults on, byte-exact.
    // The two halves gate INDEPENDENTLY. A partial Open-Meteo response could otherwise print a
    // "The weather where you are, today:" heading with nothing under it — an empty slot at 1-bit gets
    // filled, usually with confabulation ([[project-directives-do-double-duty]]).
    val bullets = mutableListOf<String>()
    f.conditionNow?.let { bullets += "- $it" }
    if (f.conditionDay != null && f.conditionDay != f.conditionNow) bullets += "- ${f.conditionDay} over the day"
    f.tempC?.takeUnless { noFigure }?.let { t ->
        val feels = f.feelsC?.takeUnless { oneFigure }?.let { ", feels like ${it.roundToInt()}°C" } ?: ""
        bullets += "- ${t.roundToInt()}°C now$feels"
    }
    if (!oneFigure && !noFigure && f.highC != null && f.lowC != null) bullets += "- high ${f.highC.roundToInt()}°C, low ${f.lowC.roundToInt()}°C"
    // S90 — DROPPING THIS BULLET IS S91's FIRST ARM. It is the third and last thing that could be
    // putting wind in every opener, and the first two were measured out:
    //
    //   • the opener task's "let one thing you felt of the weather in" — removed, wind stayed 10/10.
    //   • this block's "Let the weather be something you felt at one stop, not recited" — removed,
    //     wind stayed 10/10 (21 → 18 mentions, inside noise).
    //
    // With both hints gone, wind is in 47+ of 47 openers across five draws. And it is NOT simply that
    // every fed fact gets used — measured per bullet on the same records: the **wind figure is used
    // 10/10**, the **condition word 6–7/10**, and a **temperature figure 0–1/10**. Wind is privileged,
    // and the readable reason is that it is the only weather fact that can ACT in a sentence — it
    // carries a scent, tugs a coat, moves leaves. Sky and temperature are states; the prose engine
    // wants an agent and we hand it one.
    //
    // It is also barely a fact. Median fed wind over 50 recorded openers is **9 km/h**, below 12 in 33
    // of them — a light breeze, which arrived as "tugging at my coat" and "biting at my shoulders".
    //
    // **What this arm decides.** If wind vanishes from the openers, the bullet was licensing it and a
    // non-fact stops being fed — no loss. If wind persists with nothing feeding it, it is the model's
    // own register, the same answer `walk` gave (0/27 from our scaffold), and no data change will ever
    // touch it; only a structural one will. Either result closes the question.
    //
    // S91 — THE ARM IS RUNNING. [FEED_WIND] is the whole variable; its paired baseline is
    // `docs/test-results/session-91/baseline-rotating/` (same captured anchors, same cells, wind fed
    // in 9 of 10). The arm is legible from the record without a stamp: the recorded `user_message`
    // either carries a `- wind N km/h` line or it does not ([[feedback-verify-the-control-is-held]]).
    if (FEED_WIND) f.windKmh?.let { bullets += "- wind ${it.roundToInt()} km/h" }

    // S123 — the FED date is lean; [formatLongDate] stays the record's and the tests' date.
    val date = formatLeanDate(f.localDate)
    if (date == null && bullets.isEmpty()) return null

    val lines = mutableListOf<String>()
    // ── S123 — **the date is the block's LABEL, not a headline and not a bullet** ────────────────
    //
    // Two goes at this, and the second is the one that works. It was `Today is <date>.` on its own
    // line at the head of the block, and the model copied the shape — 3 of 5 played openers opened
    // on the date, two near-verbatim. Moving it into the bullet list fixed that and broke two other
    // things at once, which is what changing two things at once earns:
    //
    //  * **the weather stopped being used at all** in 2 of 3 openers. The heading had moved with it,
    //    from `The weather where you are, today:` to `Today, where you are:` — and that heading is
    //    what TELLS the model the bullets are weather. A list of bare facts under a vague label is
    //    not the same feed ([[project-directives-do-double-duty]]).
    //  * **a list invites enumeration.** Mataró came back as a three-day diary with three invented
    //    date headings — *Monday, 8 September 2026* / *Tuesday, 9 September* / *Wednesday, 10
    //    September* — the weekday wrong and the day count wrong. The old sentence had been holding
    //    the trip to ONE day, and nothing else was doing that job.
    //
    // So the date rides on the heading LINE: present, singular, labelling the weather rather than
    // announcing itself — and not a sentence the opener can lift, which is what started this.
    if (bullets.isNotEmpty()) {
        lines += date?.let { "The weather on $it:" } ?: "The weather where you are, today:"
        lines += bullets
        // S90 — REMOVED AND RESTORED, and the round trip is the finding. There were two instructions
        // to feel the weather, one here and one in the opener task. Both were taken out in turn and
        // **wind stayed in 10 of 10 openers either way** (21 → 18 mentions, inside noise). It was never
        // the hints.
        //
        // Removing this one was not free: on the paired PLAIN arm it cost **+15% words (198 → 228)**,
        // one `ends_clean` and one `clean`, for no movement on the thing it was removed for. Nothing
        // proved load-bearing, so nothing earns the change ([[feedback-prompt-tuning-beat-baseline]]),
        // and the line goes back — the configuration below is the one the best-measured batch ran.
        //
        // What the round trip did establish, and it is the useful part: it is **not** that every fed
        // fact gets used. Measured per bullet on the same records — the wind figure **10/10**, the
        // condition word **6–7/10**, a temperature figure **0–1/10**. Wind is privileged, plausibly
        // because it is the only weather fact that can ACT in a sentence; the rest are states. That is
        // what makes dropping the BULLET (above) the next arm rather than another wording pass.
        if (felt) lines += "Let the weather be something you felt at one stop, not recited."
    } else if (date != null) {
        // Weather gated out and a date survived. A sentence is the only shape left, but it is not
        // the old opening line: it names the day as a property of the trip rather than announcing it.
        lines += "You are writing about $date."
    }
    return lines.joinToString("\n")
}

/**
 * "2026-08-09" → "Sunday 9 August 2026".
 *
 * S111 — abstraction #3 of the four the S110 audit named, and it turned out not to need a date
 * LIBRARY. The original hand-rolled `SimpleDateFormat("EEEE d MMMM yyyy", Locale.UK)` in UTC; both
 * the locale and the pattern are FIXED, so the only thing the JDK contributed was an English name
 * table and a day-of-week calculation. Both are written out here, which is why `kotlinx-datetime`
 * is not a dependency — and it could not have supplied the names anyway, having no locale support.
 *
 * Still parsed as a pure calendar date, so the device's own timezone can never shift the date we
 * were handed — that was the point of the UTC pinning and it survives.
 *
 * Cross-checked against the JVM original on known answers in BOTH directions, over every date in
 * a 12-year span — `LiveFactsEdgeTest.formatLongDate matches the JVM SimpleDateFormat it replaced`.
 */
private val MONTHS = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private val WEEKDAYS = listOf(
    "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday",
)

internal fun formatLongDate(iso: String?): String? {
    val date = iso?.take(10)?.takeIf { it.length == 10 } ?: return null
    val y = date.substring(0, 4).toIntOrNull() ?: return null
    val m = date.substring(5, 7).toIntOrNull() ?: return null
    val d = date.substring(8, 10).toIntOrNull() ?: return null
    if (date[4] != '-' || date[7] != '-') return null
    if (m !in 1..12 || d !in 1..daysInMonth(y, m)) return null
    return "${WEEKDAYS[dayOfWeekIndex(y, m, d)]} $d ${MONTHS[m - 1]} $y"
}

/**
 * S123 — **the date as the opener should feel it: a weekday and a month, nothing precise.**
 *
 * Third attempt at one defect, and the first two are why this shape. `Today is <date>.` at the
 * head of the block was copied verbatim into 3 of 5 openers. Demoting it to a bullet stopped
 * that and produced a three-day diary instead, because a list gets enumerated. On the heading
 * line it still opened 3 of 10 — *"Tuesday, 8 September 2026. I went to the Jinbo Sikjajae
 * Mart."* — because the thing being copied was never the position. It is the PRECISION.
 *
 * This block already knows that. It rounds every temperature, bans clock times and forbids
 * decimals, on the measured grounds that exact figures get RECITED rather than felt
 * ([[project-1bit-vivid-detail-hijack]], S77) — and the full date was the last precise figure
 * left in it. `a Tuesday in September` carries the season and the day-of-week feel the user
 * asked for and leaves nothing that reads as a dateline.
 *
 * [formatLongDate] is kept: it is the RECORD's date and is cross-checked against the JVM
 * original over a 12-year span. Only what the model is fed changes.
 */
internal fun formatLeanDate(iso: String?): String? {
    val date = iso?.take(10)?.takeIf { it.length == 10 } ?: return null
    val y = date.substring(0, 4).toIntOrNull() ?: return null
    val m = date.substring(5, 7).toIntOrNull() ?: return null
    val d = date.substring(8, 10).toIntOrNull() ?: return null
    if (date[4] != '-' || date[7] != '-') return null
    if (m !in 1..12 || d !in 1..daysInMonth(y, m)) return null
    return "a ${WEEKDAYS[dayOfWeekIndex(y, m, d)]} in ${MONTHS[m - 1]}"
}

private fun isLeap(y: Int): Boolean = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0

private fun daysInMonth(y: Int, m: Int): Int = when (m) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    else -> if (isLeap(y)) 29 else 28
}

/** Sakamoto, shifted so index 0 is Monday. Exact for any proleptic-Gregorian date. */
private fun dayOfWeekIndex(y: Int, m: Int, d: Int): Int {
    val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    val yy = if (m < 3) y - 1 else y
    val sundayBased = (yy + yy / 4 - yy / 100 + yy / 400 + t[m - 1] + d) % 7
    return (sundayBased + 6) % 7
}

class OpenMeteoClient(
    private val client: HttpClient = HttpClient {
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
            connectTimeoutMillis = 6_000
            socketTimeoutMillis = 10_000
        }
    },
) : AutoCloseable {

    private val api = "https://api.open-meteo.com/v1/forecast"
    private val json = Json { ignoreUnknownKeys = true }

    /** One call for current + today's daily. Returns null on any failure — the block gates out. */
    suspend fun fetch(lat: Double, lng: Double): LiveFacts? = try {
        val body = client.get(api) {
            url {
                parameters.append("latitude", lat.toString())
                parameters.append("longitude", lng.toString())
                parameters.append(
                    "current",
                    "temperature_2m,apparent_temperature,weather_code,wind_speed_10m",
                )
                parameters.append(
                    "daily",
                    "temperature_2m_max,temperature_2m_min,weather_code",
                )
                // `auto` resolves the timezone FROM the coordinates, so `current.time` is the local
                // date where Pip is — the whole point of feeding the date at all.
                parameters.append("timezone", "auto")
                parameters.append("forecast_days", "1")
            }
            headers { append(HttpHeaders.UserAgent, LIVE_UA) }
        }.bodyAsText()

        val root = json.parseToJsonElement(body).jsonObject
        val cur = root["current"]?.jsonObject
        val day = root["daily"]?.jsonObject

        fun JsonObject?.num(key: String): Double? =
            this?.get(key)?.jsonPrimitive?.doubleOrNull

        fun JsonObject?.code(key: String): Int? =
            this?.get(key)?.jsonPrimitive?.intOrNull

        fun JsonObject?.firstNum(key: String): Double? =
            this?.get(key)?.jsonArray?.firstOrNull()?.jsonPrimitive?.doubleOrNull

        fun JsonObject?.firstCode(key: String): Int? =
            this?.get(key)?.jsonArray?.firstOrNull()?.jsonPrimitive?.intOrNull

        LiveFacts(
            localDate = cur?.get("time")?.jsonPrimitive?.content,
            conditionNow = cur.code("weather_code")?.let { WMO[it] },
            conditionDay = day.firstCode("weather_code")?.let { WMO[it] },
            tempC = cur.num("temperature_2m"),
            feelsC = cur.num("apparent_temperature"),
            highC = day.firstNum("temperature_2m_max"),
            lowC = day.firstNum("temperature_2m_min"),
            windKmh = cur.num("wind_speed_10m"),
        )
    } catch (t: Throwable) {
        Log.w("LiveFacts", "Open-Meteo fetch failed for $lat,$lng", t)
        null
    }

    override fun close() = client.close()

    private companion object {
        // Wikimedia's policy asks for a descriptive UA with a contact; Open-Meteo doesn't require
        // one, but sending the same courteous UA everywhere costs nothing.
        const val LIVE_UA = WEND_USER_AGENT
    }
}
