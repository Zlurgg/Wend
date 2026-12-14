package uk.co.zlurgg.game

import uk.co.zlurgg.platform.Log
import uk.co.zlurgg.platform.foldDiacritics
import uk.co.zlurgg.platform.formatFixed
import kotlin.concurrent.Volatile
import kotlin.time.TimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.builtins.ListSerializer
import uk.co.zlurgg.harness.Anchor
import uk.co.zlurgg.harness.FoodPlace
import uk.co.zlurgg.harness.STOP_FURTHER_KM
import uk.co.zlurgg.harness.BatchJson
import uk.co.zlurgg.harness.AnchorPicker
import uk.co.zlurgg.harness.ClueItem
import uk.co.zlurgg.harness.ClueItemSource
import uk.co.zlurgg.harness.ITEM_IMAGE_PROPERTY
import uk.co.zlurgg.harness.ItemImage
import uk.co.zlurgg.harness.clueItemQid
import uk.co.zlurgg.harness.CuratedAnchorPicker
import uk.co.zlurgg.harness.FeedArm
import uk.co.zlurgg.harness.GeoLookup
import uk.co.zlurgg.harness.ReverseGeocoder
import uk.co.zlurgg.harness.ItineraryContext
import uk.co.zlurgg.harness.JitteredCoord
import uk.co.zlurgg.harness.Leak4a
import uk.co.zlurgg.harness.leakStrictlyBetter
import uk.co.zlurgg.harness.withoutMenuDuplicates
import uk.co.zlurgg.harness.Listing
import uk.co.zlurgg.harness.MenuFetch
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import uk.co.zlurgg.harness.LiveFacts
import uk.co.zlurgg.harness.MenuFetchSource
import uk.co.zlurgg.harness.ModelInfo
import uk.co.zlurgg.harness.MultiCountryAnchors
import uk.co.zlurgg.harness.NearPin
import uk.co.zlurgg.harness.PinFraming
import uk.co.zlurgg.harness.PinPlacement
import uk.co.zlurgg.harness.PlaceContext
import uk.co.zlurgg.harness.PostcardImage
import uk.co.zlurgg.harness.RungTier
import uk.co.zlurgg.harness.UnitImage
import uk.co.zlurgg.harness.UpperRungMaterial
import uk.co.zlurgg.harness.UpperRungRequest
import uk.co.zlurgg.narrator.BonsaiPrompts
import uk.co.zlurgg.narrator.PlaceNarrator
import uk.co.zlurgg.harness.SampleError
import uk.co.zlurgg.harness.WikiSection
import uk.co.zlurgg.harness.ABOUT_THE_COUNTRY
import uk.co.zlurgg.harness.ABOUT_THIS_CORNER
import uk.co.zlurgg.harness.SAW_AND_DID
import uk.co.zlurgg.harness.buildClueUserMessage
import uk.co.zlurgg.harness.buildUpperRungClueUserMessage
import uk.co.zlurgg.harness.rotationSeedFor
import uk.co.zlurgg.harness.buildItineraryUserMessage
import uk.co.zlurgg.harness.detectAnchorLeak
import uk.co.zlurgg.harness.detectLeak
import uk.co.zlurgg.harness.forbiddenPhrases
import uk.co.zlurgg.harness.answerWordsHiddenAt
import uk.co.zlurgg.harness.maskForbidden
import uk.co.zlurgg.harness.phrasesHiddenAt
import uk.co.zlurgg.harness.renderListingLine
import uk.co.zlurgg.harness.renderNearPinLine
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random

private const val TAG = "GameSession"

// S66 — where [GameSession.captureAnchors] persists the captured random-anchor list for A/B replay.
private const val AB_ANCHORS_FILE = "ab-anchors.json"

// S112 — where a batch writes the games it could NOT play. See [BatchFailure].
private const val BATCH_FAILURES_FILE = "batch-failures.json"

// S112 — the FROZEN fetched context for a place-matched replay. See [GameSession.frozenContext].
private const val FROZEN_CONTEXT_FILE = "itinerary-context.json"

// S94 — Nominatim's usage policy is 1 req/sec. A played game fires one reverse-geocode per guess,
// and in the scripted ladder batch an ADVANCING guess returns with no model call at all, so two
// can land back-to-back. A human never generates that burst; the auto-player would.
private const val NOMINATIM_COURTESY_MS = 1_100L

// S94 — the scripted auto-player's runaway guard. Exhausting every rung of the deepest chain we can
// build (country → region → town) takes nine misses; 14 leaves room for the advances in between
// without letting a bug spin forever inside a batch.
private const val MAX_SCRIPTED_GUESSES = 14

// S95 — the map constraint refuses pins outside an established unit, and a refusal costs no guess, so
// it cannot be bounded by [MAX_SCRIPTED_GUESSES]. The script aims by bearing-and-distance from the
// answer and cannot know where borders are, so it has to correct — but **which** correction matters
// more than it looks.
//
// **Rotate first, shrink only if rotation runs out.** The script's DISTANCES are the experiment: they
// are what spreads the within-rung bands, and the pre-registered question this batch exists to answer
// is whether the constrained town hunt has become trivial. The BEARING is arbitrary. A first pass that
// shrank on every refusal answered that question with a lie — Singapore took four refusals, so its
// 200 km town guess became 12 km and bullseyed instantly; Lenti took five and bullseyed at 6 km. The
// batch reported a 7/3 win rate that the harness had manufactured.
//
// So: try [SCRIPTED_ROTATIONS] bearings at the intended distance, and only then halve. A unit that
// defeats every bearing genuinely is smaller than the distance — Singapore is 719 km² — and shrinking
// is then the honest reading rather than a shortcut.
private const val SCRIPTED_ROTATIONS = 6
private const val MAX_SCRIPTED_REFUSALS = 14
private const val REFUSED_REACH_SHRINK = 0.5

// The opening three: far enough to be a different country essentially anywhere on Earth, at falling
// distances so the read can see the band move while the RUNG does not.
private val FAR_MISSES = listOf(12_000.0 to 45.0, 8_000.0 to 200.0, 3_000.0 to 300.0)

// S95 — the guess that EARNS the ladder instead of conceding it, on half the games.
//
// The S94 batch earned a rung **2 times against 12 conceded**: its mid-range guesses use fixed
// bearings from the answer, so they seldom land in the answer's own admin-1 — Mesa Verde went Arizona,
// Nevada, Utah, never Colorado. Earning is the path a real player takes and the one the batch least
// exercised, and a rung that is always conceded cannot answer whether earning one reads as progress.
//
// 120 km: comfortably outside the 25 km bullseye, which it has to be or the earning game ends on the
// guess meant to start it; and close enough to be the answer's own country almost everywhere, so the
// rung is genuinely cleared rather than half-cleared by luck.
//
// **It does not, by itself, fix the other S94 limit** — that the COUNTRY rung only ever showed
// COLD/FROZEN. A guess this close in the RIGHT country advances, so it is voiced at the finer rung it
// just reached, not at COUNTRY. What reaches the country rung's warm end is a pin that is close in km
// and in the WRONG country, and S95's routing is what delivers it: any wrong-country pin is now voiced
// at COUNTRY on the global table whatever rung the player stands on, so the batch's ordinary mid-range
// guesses supply it whenever one crosses a border — 10 of 25 did on S94. Not simulated, and not
// simulable: where the borders are is Nominatim's to say, and the record says which happened.
private const val EARNED_MISS_KM = 120.0
private const val EARNED_MISS_BEARING = 37.0

// S96 — the mid-range guesses, as FRACTIONS of the established unit rather than absolute km.
//
// They were 600 km and 200 km, and the S95 batch showed what a fixed global scale costs once the
// search space is the thing that varies: **2 of 10 games ended GAVE_UP at the refusal cap** —
// Vianden (Luxembourg, 2,586 km²) and Lijiang, where the established unit was Yunnan. Reaching the
// inside of an 80 km-wide country from a 600 km start needs more rotate-then-shrink attempts than
// the cap allows, and raising the cap would only buy more thrashing. This is the same lesson that
// produced `rungSpanKm` at S94, arriving at the last place in the codebase still using absolute
// distances.
//
// The fractions are chosen to REPRODUCE 600 and 200 at a USA-sized span (3,135 km × 1.8 = 5,643 km
// framed; 600/3135 ≈ 0.19, 200/3135 ≈ 0.064), so US games — 5 of the S95 batch's 10 — play the same
// script they played before and the two batches stay comparable on everything except the thing that
// changed.
private const val SCRIPT_FAR_FRACTION = 0.19
private const val SCRIPT_NEAR_FRACTION = 0.064

// A scripted guess must never land inside the bullseye: the batch exists to answer "has the
// constrained hunt become trivial?", and a script that wins by accident answers it with a lie. That
// is not hypothetical — S95's contaminated batch reported 7 wins and a median of 5 because a
// carried-over shrink turned Singapore's town guess into 12 km. Twice the bullseye is the floor.
private const val SCRIPT_MIN_BULLSEYE_MULTIPLE = 2.0

// Session 46 — the itinerary opener generates this many attempts and picks the best.
// S63 bumped it 2→3 to give the (now-replaced) naming tier room to find a non-generic attempt.
// S81 cuts it back to 2, on cost. Host-side best-of-N was FREE — a Mac Metal server generating in
// parallel with nothing waiting on it — and on device it is the dominant latency: an attempt is
// ~21–35 s on the Adreno GPU tier and ~2:15 on the CPU fallback (894 prefill tokens at ~10 tok/s,
// which is 63–71% of the wall clock — the Q1_0 general-kernel signature, S73/S80). N=3 is therefore
// a minute to three and a half minutes before the player sees a single word.
//
// S83 restores 3, on the measurement S81 could not make. S81's cut was reasoned but rested on
// CPU-fallback latency, and the real-hardware check that gated it has now run: on the Adreno tier an
// attempt is **~27 s** (Wernigerode, 1,631 prompt tokens — prefill 14.9 s, decode 198 tok at
// 16.1 tok/s), with prefill down to **54%** of wall clock from the emulator's 88%. Best-of-3 is
// ~81 s, not the three and a half minutes the CPU figure implied.
//
// The reason to spend it is ALIGNMENT, not quality-chasing. Both harnesses this session reads
// against run N=3 — `tune_opener_v5.py`, which produced the v9 baseline, and `ab_feed_width.py`,
// the feed-width A/B that arm B extends. At N=2 the app's best-of-2 would be compared against the
// harness's best-of-3, so part of any measured gap would be N rather than a finding, and the
// session's central question ("does the app now produce what the harness produced?") would be
// unanswerable by construction. That is precisely the error S82 found in the verdict, which took one
// unfiltered sample against a harness that reads best-of-5 and CHOOSES: raising N is a PORT, not
// tuning ([[feedback-port-every-surface]]).
//
// Note for the later rail audit: best-of-N is itself a small-model compensation, so S81's cut was a
// partial subtraction of a rail as well as a latency fix. This restores it. Neither move should be
// counted as a rail decision in its own right — the audit's question is whether best-of-N earns its
// keep at all, which is untouched by this ([[feedback-subtract-dont-port-for-new-model]]).
//
// S89 — THAT AUDIT HAPPENED, AND BEST-OF-N DOES NOT EARN ITS KEEP. N drops 3 → 1. Measured over 19
// games (57 generations, `docs/test-results/session-89/`):
//
//   • the picker chose attempt 0 / 1 / 2 in a **7 / 5 / 7** split — no position is reliably better,
//     which is what "the results are similar" looks like in the record;
//   • it rescued a not-clean opener into a clean one in **2 of 19 games**;
//   • median naming gain over simply taking attempt 0 was **+1 stop**;
//   • and it cost **~68 s of the ~102 s median generation time per game** (32.6 s per attempt, run
//     serially). The near-pin block everyone assumed was the latency problem is ~8 s of that.
//
// The reasoning is the user's and it is the general point, not a latency trade: **we cannot code for
// "best", only gate failure.** Ranking candidates by a proxy score pretends to judge quality we have
// no way to measure — the S77 lesson that naming can't discriminate scaffolds inside a ~20pp noise
// floor, arriving again one level down. What we CAN detect is hard failure, and that is where the
// refinement effort belongs.
//
// Nothing else changes, and that is deliberate: `openerPickKey` still runs, still logs, and still
// goes into the record. It is now a FAILURE GATE we can keep sharpening rather than a ranker. The
// picker below takes the best of what it has, so a single non-clean opener is still used; a game
// fails only when the one generation errors or returns blank, exactly as it did when all three did.
private const val ITINERARY_ATTEMPTS = 1

// S92 — THE VIABILITY GATE, and it is the sharpening the block above asked for rather than a
// reversal of it. `ITINERARY_ATTEMPTS` stays 1: this is not best-of-N returning by the back door,
// because it never RANKS. It asks one yes/no question of the opener we have — did it write a day at
// all — and only when the answer is no does it spend a second generation. If the retry also fails
// the question, the FIRST opener is kept, so nothing is ever chosen on a quality proxy.
//
// **The threshold is read off the corpus, not off the two cases that prompted it.** Over **100**
// recorded openers carrying the shipping prompt (`docs/test-results/session-91/` + `session-92/`) the
// stop distribution is sharply bimodal: **14 at 1 stop, 1 at 2, 73 at 3**, tailing to 8. The gate
// fires on **15/100 = 15%**. At n=70 there was nothing at 2 at all, which made `< 3` and `< 2` look
// interchangeable; the hundredth record (St. Louis, 2 stops, 171 words) is exactly the case `< 2`
// would have missed, so the threshold is `< 3` — and it is also the system prompt's own number
// ("Three stops").
//
// **These are not truncations.** All 15 are `ends_clean` — the model finished its
// sentence and simply stopped after one paragraph, which is why no existing counter flags them:
// `clean` and `ends_clean` both pass and the game ships an unplayable opener (Washington D.C./East
// End, 75 words and one named place off an 18-item menu; San Diego/Downtown, 58 words).
//
// **Why stops and not words or names.** Their 44–117 word range overlaps healthy openers, so a
// `words < 100` test misses a 1-stop opener at 117w; and `named < 2` would retry **seven
// full-length three-stop openers** (Sendai at 189w, Little Rock at 184w) — a quality ranking, which
// is the thing the block above forbids. Stops is a structural failure against an explicit
// instruction, which is what a failure gate is allowed to test.
//
// **Cost:** ~15% of a batch's latency, against the ~67% that best-of-3 cost. And S92 arm 1 is
// independent evidence the retry can work — anything that pushed stop count rescued exactly these
// records (Canberra 1 → 3, Dalton 1 → 3, Alishan 1 → 3), and the seed is the whole difference: San
// Diego wrote 58, 231 and 44 words across three runs on an identical menu.
//
// ── S94: THE UNIT CHANGES, THE GATE DOES NOT ─────────────────────────────────────────────────────
//
// S93 verified the gate on device — both branches, log and record agreeing, 2 firings in 10 — and
// found it was **measuring paragraphs**. `stopCount` counted non-blank LINES, so all eight non-firing
// openers scored exactly 3 because they had three paragraphs, and both firings were single-paragraph.
// Buenos Aires attempt 0 was **a complete day in one paragraph** — a fed menu item, a fed near-pin and
// the correct river in 84 words — scored 1 stop, and the gate burned a ~76 s generation on an opener
// that had already worked. (The retry it then discarded welded two fed menu items into a false
// location; it was rejected on line count, not on the weld. Alignment, not detection.)
//
// The unit is now **NAMED FED ITEMS**: how many of the things we handed the model — menu listings and
// near-pins alike — the opener actually names ([namedFedItems]). It is the same match
// [namedInOpener] has always done, applied to both fed channels rather than to whitespace.
//
// **The threshold is re-derived against the new unit over the same corpus**, 130 recorded openers
// carrying the shipping prompt (`docs/test-results/session-91/` + `92/` + `93/`; the Python port of
// [namedInOpener] reproduces the recorded `pick_key.named` on 130/130, so this is the app's own rule).
// Distribution of named fed items: **0:1, 1:11, 2:15, 3:50, 4:16, 5:20, 6:10, 7:3, 8:3, 9:1**.
//
//   • `< 2` fires on **12/130 = 9%** — cheaper than the old gate's 15% estimate / 20% observed.
//   • `< 3` fires on 27/130 = 21%, and it is **a naming ranking, which the block above forbids**: the
//     15 records at exactly 2 include full three-stop openers whose third stop was an unnamed
//     observation, and naming swings ~20pp on the anchor draw alone ([[feedback-fresh-anchors-each-pass]]).
//   • `< 1` fires on 1/130 — too rare to write code for, and it misses San Diego at 44 words.
//
// **The new unit is strictly better on both S93 cases.** Buenos Aires attempt 0 names 2 → the gate no
// longer fires and the ~76 s is not spent. Nusa Penida attempt 0 names 1 and its retry names 2 → the
// one true rescue is preserved. And it catches a class the line count structurally cannot see:
// **Cancún, 191 words over three paragraphs, naming NOTHING of the 18 listings and 3 pins it was
// given** — plus Jenolan Caves (193 w, 1) and Bedugul (190 w, 1). An opener that grounds in nothing
// fed is unplayable in exactly the way this gate exists to catch, and the paragraph count passed all
// three.
//
// This is still a FAILURE test, not a ranker: one yes/no question, one retry, and the first opener is
// kept if the retry also fails it. `ITINERARY_ATTEMPTS` stays 1.
private const val MIN_OPENER_NAMED = 2

/**
 * How many of the items we FED the model this opener actually names — menu listings plus near-pins.
 *
 * The viability gate's unit (see [MIN_OPENER_NAMED]). Both channels count because both are fed: a pin
 * is a line in the same menu block, and S88 measured a fed landmark being named ~3× as often as an
 * ordinary listing, so counting only listings would systematically under-read a grounded opener.
 *
 * Deliberately NOT the same number as `OpenerPickScore.named`, which stays menu-only. That field is
 * the metric every offline read since S83 has been scored against; quietly widening it would change
 * what a recorded number means without changing its name.
 */
/**
 * S113 — **how many times the most-repeated sentence occurs.** 1 means every sentence is distinct.
 *
 * The definition is `tools/compare_arms.py`'s, deliberately character-for-character: split on
 * terminal punctuation, drop fragments of 8 characters or fewer, compare case-insensitively, take the
 * largest count. A harness must not be weaker than the thing it measures (S101), and a picker scoring
 * on one definition while the read scores on another is two instruments that cannot be compared.
 *
 * The 8-character floor is what stops `"Yes"` or `"It was"` reading as a loop; the runaways it is
 * built for repeat whole clauses — *"After the hotel, I went to the hotel"* ×84.
 */
/**
 * S113 — **a stable seed for a place**, so a sampled replay of the same anchor reproduces.
 *
 * FNV-1a over the label rather than `String.hashCode()`: the built-in hash is not specified to agree
 * across Kotlin/Native and the JVM, and a seed that silently differs by platform is the exact shape
 * of defect this function exists to remove — *a mechanical port's failure mode is a value that
 * changes and still compiles* (S111).
 */
internal fun stableSeedFor(label: String): Int {
    var h = 2166136261u
    for (c in label) {
        h = h xor c.code.toUInt()
        h *= 16777619u
    }
    return (h % 900_000u).toInt()
}

internal fun worstSentenceRepeat(text: String): Int {
    val counts = mutableMapOf<String, Int>()
    for (raw in text.split(Regex("[.!?]+"))) {
        val s = raw.trim()
        if (s.length <= 8) continue
        val k = s.lowercase()
        counts[k] = (counts[k] ?: 0) + 1
    }
    return counts.values.maxOrNull() ?: 0
}

/** S113 — the bar the pick key treats as a loop. Three occurrences of one sentence is not a refrain. */
internal const val OPENER_LOOP_REPEATS = 3

/**
 * S125 — **cut the opener where it starts repeating itself, and keep everything before that.**
 *
 * ## Why a trim and not a retry
 *
 * Repetition is the one opener defect with **no generation-side lever on this route**: Apple exposes
 * no repetition penalty (S122), so nothing can ask the model to stop. The two gates that exist
 * (viability, leak) both answer by generating again — and **a retry is just another sample**, which
 * S122 established for leaks and which bites harder here: a retry loops at the same ~10% rate. This
 * is deterministic and costs no generation, which matters on a surface a player waits for.
 *
 * ## Why it is safe to throw the tail away
 *
 * **The good opener is already written before the loop starts.** Measured over every looping opener
 * in the S125 batch and playtest, words BEFORE the first repetition: 377 (Washington D.C., which then
 * repeats one sentence 82 times), 724 (Copenhagen), 288 (Sallandse), 283 (Culver City), 129
 * (Munga-Thirri, which goes on to repeat one sentence 153 times). **The corpus median opener is 138
 * words**, so every one of them is a normal opener with a broken tail welded on.
 *
 * ## What it is not
 *
 * **A display transform, like [capForDisplay] (S121).** The raw generation stays in the record's
 * `attempts`, so `words`, `ends_clean` and `looping` keep measuring what the MODEL did — a trim that
 * moved them would destroy the counter that detects the thing it is fixing (S113/S121). What was
 * SHOWN is recorded separately, because the policy is Kotlin and the reader is not (S123).
 *
 * The sentence notion is [worstSentenceRepeat]'s, character for character. A trim keyed differently
 * from the detector that triggers it is the S117 class — two rails normalising two ways.
 */
internal fun trimAtLoop(text: String): String {
    val counts = mutableMapOf<String, Int>()
    for (raw in text.split(Regex("[.!?]+"))) {
        val s = raw.trim()
        if (s.length <= 8) continue
        val k = s.lowercase()
        counts[k] = (counts[k] ?: 0) + 1
    }
    val looping = counts.filterValues { it >= OPENER_LOOP_REPEATS }.keys
    if (looping.isEmpty()) return text

    // Walk the ORIGINAL text so the kept half comes back with its own punctuation and spacing, and
    // cut at the end of the sentence BEFORE a looping one says itself a second time. The first
    // occurrence is kept: one mention is prose, and it is the repeat that is the defect.
    val seen = mutableMapOf<String, Int>()
    var lastEnd = 0
    for (m in Regex("[^.!?]+[.!?]*").findAll(text)) {
        val key = m.value.trim().trimEnd('.', '!', '?').trim().lowercase()
        if (key.length > 8 && key in looping) {
            val n = (seen[key] ?: 0) + 1
            seen[key] = n
            if (n == 2) return if (lastEnd > 0) text.substring(0, lastEnd).trimEnd() else text
        }
        lastEnd = m.range.last + 1
    }
    return text
}

/**
 * S116 — **every fed place whose name has actually reached the player**, with its coordinate.
 *
 * The union-of-discs win region ([scoreGuess]) is built from this, and the filter is what makes the
 * rule *the level of CLUE* rather than *the level of FEED*:
 *
 *  - [pool] is everything the game had in hand with a coordinate — the opener's picked items and the
 *    clue reserve. [NearPin] carries `km` and no lat/lng so pins cannot join, and that costs nothing:
 *    a pin's `km` is its distance from the answer, and the near ones are already inside the bullseye.
 *  - [shown] is what was SAID. An item we fed and the model ignored is not a place the player was
 *    told about and must not widen the win region — S115's Mangshi clues named 0 of 3 fed items, and
 *    a rule keyed on the feed would have handed away area for all three.
 *
 * The match is [namedInOpener], the same rule the grounding gate and the town image key on, on
 * purpose: *a second copy of the one matching rule is how two numbers quietly stop meaning the same
 * thing* (S94).
 */
internal fun landmarksNamedIn(shown: String, pool: List<Listing>): List<Landmark> =
    pool.mapNotNull { item ->
        val lat = item.lat ?: return@mapNotNull null
        val lng = item.lng ?: return@mapNotNull null
        if (namedInOpener(item.name, shown)) Landmark(item.name, lat, lng) else null
    }

internal fun namedFedItems(text: String, menu: List<Listing>, pins: List<NearPin>): Int =
    menu.count { namedInOpener(it.name, text) } + pins.count { namedInOpener(it.label, text) }

/**
 * Two rules: (1) normalised full-name match; (2) a CONSERVATIVE token-subset — match only when ALL of
 * the name's distinctive tokens appear in the opener, so a shortening is caught WITHOUT over-matching
 * a venue that merely shares one common word ("Central Cafe" vs "Central Station"). S80: survives the
 * clue-path deletion because Phase 3's ladder dedups each rung's clue against what the opener NAMED.
 * S81: takes the listing NAME directly — the caller used to hand it a rendered "name — description"
 * line and it stripped the description back off.
 *
 * S94 — lifted out of [GameSession] unchanged, because the viability gate now needs it too and a
 * second copy of the one matching rule is how two numbers quietly stop meaning the same thing.
 */
internal fun namedInOpener(listingLine: String, openerText: String): Boolean {
    fun norm(s: String): String =
        foldDiacritics(s.lowercase().replace("&", " and "))
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
    val name = norm(listingLine.substringBefore(" \u2014 "))
    if (name.length < 3) return false
    val opener = " ${norm(openerText)} "
    if (opener.contains(" $name ")) return true
    val stop = setOf("the", "and", "of", "de", "la", "le", "el", "cafe", "bar", "restaurant", "hotel",
        "pub", "grill", "museum", "church", "iglesia", "casa", "house")
    val tokens = name.split(" ").filter { it.length >= 3 && it !in stop }
    return tokens.size >= 2 && tokens.all { opener.contains(" $it ") }
}

/**
 * S98 — **the town rung's clue pools, DEALT ONCE into disjoint slices** rather than re-derived per
 * clue off what the last one happened to name.
 *
 * No fetch. Every input was fetched for the opener and has been on [OpenerInfo] since S94, so the
 * first content the ladder serves costs one generation and no network at all.
 *
 * ## Why this stopped being a subtraction (the S97 read's third finding)
 *
 * S97 built the pool as *(menu ∪ near-pins) minus everything already NAMED* — S57's dedup-by-output,
 * recomputed before every clue. Played, it repeated itself: **9 of 13 consecutive clues in one game
 * were fed the same lead item**, and Boston told the Saugus Iron Works story twice. The mechanism is
 * exact — a clue can spend an item by **describing** it without ever writing its name, so the item
 * survives a subtraction keyed on names and returns to the *primacy slot* of the next pool, which is
 * the slot a 1-bit model reads loudest ([[project-1bit-vivid-detail-hijack]]).
 * ⇒ **A newness rule keyed on OUTPUT only works if the output always NAMES what it spent.**
 *
 * So within the clue set, newness is now structural: each item is dealt to exactly one slice and
 * cannot appear in another. [namedInOpener] still runs, and still decides the **opener↔clue**
 * boundary — that one is genuinely a question about output, because we cannot know in advance which
 * listings the opener will use. It no longer decides clue↔clue, which takes its measured ~9%
 * false-alarm rate (`Canal Lighthouses` vs *"the Canal Light"*) off the critical path.
 *
 * S57's rule is **refined, not overturned**: partition beats dedup only *within* a set generated
 * together, where we control the inputs of every member.
 *
 * ## The order, and what leads
 *
 *  - **A reserved pin leads each slice.** [reservedPins] is the head of the sitelink ranking, held
 *    back from the opener's feed on purpose (see `CLUE_RESERVED_PINS`) so every clue is led by
 *    something a player might actually recognise — S85 measured only 22% of fed listings resolving
 *    to a Wikidata item at all, while a pin has an enwiki article by construction.
 *  - **Then the pins the opener was fed and did not name**, which are un-spent by the same rule.
 *  - **Then menu items, SEE/DO first.** S76's own town-tier rule (`read_clues.fresh_town_listings`
 *    sorts SEE/DO first): a place-anchored stop locates a town better than a meal does. The
 *    "eat-first" half of the S76 recipe does NOT apply here — that was tuned for assembling prose
 *    sections at country/region altitude, and the town rung feeds listings.
 *
 * The fill is dealt **round-robin, to the emptiest slice**, not greedily front-to-back: a greedy
 * deal gives the first clue the two best items and leaves the third with the fourth-best, which is
 * the ladder's *last* clue at its *hardest* rung.
 *
 * **A blank description disqualifies an item.** A bare name gives the model nothing to say about it,
 * and "pick one thing and write about what you saw" handed a name and no facts is an instruction to
 * invent them ([[project-clue-gate-principle]]). Upstream agrees: the near-pin fetch already drops a
 * pin whose article has no intro.
 *
 * [alreadyNamed] is the opener's text at pre-generation time. The inline degrade
 * ([GameSession.serveRungClueIfDue]) passes the opener plus every clue already revealed, because
 * that path re-deals a pool the queue could not supply and must not hand back spent material.
 *
 * A returned slice may be **empty** — a thin anchor genuinely runs out of material — and the caller
 * records that rather than inventing something to say ([GameSession.recordClueFailure]).
 */
internal fun dealTownCluePools(
    reservedPins: List<NearPin>,
    fedPins: List<NearPin>,
    menu: List<Listing>,
    alreadyNamed: String,
    /**
     * S100 — **item names already FED to a served clue at this rung**, lowercased.
     *
     * The carried S97 finding, in the one path S98 did not replace. The partition governs the
     * pre-generated deal, where nothing has been served yet; the inline degrade re-deals against
     * [alreadyNamed], which is dedup-by-OUTPUT — and *"a newness rule keyed on OUTPUT only works if
     * the output always NAMES what it spent"*. A clue that described `Highest place on the Arlberg
     * pass` without writing its name left it looking unspent, and the re-deal served it twice.
     *
     * Keyed on what was **fed**, which is on the record ([ClueGeneration.fedItems]) precisely because
     * it is the honest half. Empty on the pre-generated path, where it is a no-op by construction —
     * applied uniformly anyway, because a subtraction that only one caller performs is a subtraction
     * the next caller will forget.
     */
    alreadySpent: Set<String> = emptySet(),
    /**
     * S106 — **the terms a clue served at this rung may not bare-name** ([forbiddenAtOrBelow]), used
     * to DEMOTE a fed item whose own NAME contains one, never to drop it.
     *
     * ## What the playtest found
     *
     * The town rung fed `San Francisco Opera` at `San Francisco/Civic Center-Tenderloin`. The model
     * wrote it, the player read the town's name in the clue, and gave up four seconds later. The leak
     * scan reported the clue **clean**, correctly and by design: [detectLeak] strips handed names
     * before scanning, longest-first, so the handed name swallowed the forbidden phrase inside it.
     * That rule is what lets *Whitstable Castle* clear when Whitstable Castle was on the menu (S86),
     * and it is right — for an OBSCURE name. It is wrong for `<town> + generic noun`, where the
     * player needs no knowledge at all: they are simply reading the answer.
     *
     * ## Why demote and not drop, and the number that decides it
     *
     * Measured over the recorded corpus (`tools/probe_name_hand.py`, 1,044 games / 343 clues with fed
     * items): **9.1% of fed items** carry the anchor's own name, **12.8% of clues** are fed at least
     * one — and a blanket drop would leave **4.1% of clue pools empty**. A silent rung is the worse
     * failure (*the clue has a fallback, the opener has none*, S98), and an anchor whose own name is
     * unavoidable is a known structurally-clueless class (D.C./National Mall, S97) that we accept
     * rather than mute.
     *
     * So the rule is **last resort, not forbidden**: a stable sort sinks these below everything else
     * in their own tier, so they are fed only when nothing cleaner exists — which is exactly the 4.1%
     * where today's behaviour is the only behaviour available. In the other 8.7% the pool has an
     * alternative and now uses it.
     *
     * A separate 16.5% of fed items carry the COUNTRY's name (*National Museum of Pakistan*), and
     * those are deliberately NOT demoted: [forbiddenAtOrBelow] frees the country's terms once the
     * country rung is established, because at the town rung the player was told it several bubbles
     * up. Passing that function's output rather than a fresh split is what keeps the two in step.
     */
    answerNames: List<String> = emptyList(),
    slices: Int = GUESSES_PER_RUNG,
    size: Int = CLUE_POOL_SIZE,
): List<List<ClueItem>> {
    // One namespace across both channels: a pin and a listing of the same name are one item, dealt
    // once. `withoutMenuDuplicates` already removes the exact-match overlap upstream, but the deal is
    // where disjointness has to be true, so it is enforced here rather than assumed.
    val taken = mutableSetOf<String>()
    fun fresh(items: List<ClueItem>): List<ClueItem> = items.filter { item ->
        val key = item.name.lowercase()
        key !in taken && key !in alreadySpent &&
            !namedInOpener(item.name, alreadyNamed) && taken.add(key)
    }
    // S106 — **does this item's own NAME hand the answer over?** Routed through [detectLeak] with no
    // handed names to scrub, so the question is asked with the SAME matching rule the output scan
    // uses. A second rule here is how a rail ends up with two answers to one policy question
    // (the S81 `detectBareLocationLeak` mistake, and S101's repeat of it inside one rail).
    fun handsAnswer(item: ClueItem): Boolean =
        answerNames.isNotEmpty() && detectLeak(item.name, answerNames, handedNames = emptyList()).isNotEmpty()

    // Stable, so the ordering each tier already earned survives inside both groups — S105b's distance
    // band for the leads, SEE/DO-first for the fill.
    fun lastResortLast(items: List<ClueItem>): List<ClueItem> = items.sortedBy { if (handsAnswer(it)) 1 else 0 }

    // ── S105b — NEAREST first, not most FAMOUS first ─────────────────────────────────────────────
    //
    // The pins arrive ranked by sitelinks ([NearPinFetcher] sorts them that way for the opener), and
    // measured across 29 recorded games that ranking put **the famous thing furthest away** at the
    // head of the clue: the lead was not the nearest available pin in **17 of the 19 games that had
    // a choice**. The misses are not marginal —
    //
    //   San Francisco/CASTRO-Noe   led with Alcatraz Island 7.4 km (65 sitelinks)
    //                              while  Pink Triangle Park 0.2 km sat in the same pool
    //   Mykonos                    led with Delos 7.9 km (80)   over Paraportiani 0.4 km
    //   Karachi                    led with Mazar-e-Quaid 3.5 km over Masjid e Tooba 0.0 km
    //   Heerlen                    led with Aachen 13.8 km (143) — a different COUNTRY
    //   Basel                      led with the Goetheanum 9.1 km — a different TOWN
    //
    // The mechanism is not a bug in the sort, it is what sitelinks measure: **fame rises with
    // distance**, because a wider net catches bigger fish, so "most famous within the radius" trends
    // toward "somewhere else". That is the same finding `probe_sitelink_fame.py` reached from the
    // other side — sitelink count tracks fame, not local identifying power.
    //
    // Every pin has already cleared the notability gate (a category slot AND an enwiki article, by
    // construction), so among things that are all recognisable, the nearer is the one Pip could
    // actually have gone to — the conceit, not a heuristic.
    //
    // **But NOT pure distance: it is too blunt at a near tie.** Replayed offline over the same 28
    // games, sorting on raw km moved Amsterdam's lead from the **Rijksmuseum (1.2 km, 70 sitelinks)**
    // to **Natura Artis Magistra (1.1 km, 30)** — a hundred metres discarding the most identifying
    // building in the city — and Vilnius's from the **Vilnia (0.9 km, 33)**, the river the city is
    // named after, to Šventaragis' Valley (0.5 km, 3). Where distance is a wash, fame is doing real
    // work and must not be overridden by noise.
    //
    // So the key is the distance **BAND**, then fame within it: ~1 km is "the same part of town",
    // inside which recognisability is the better question and outside which proximity wins. The
    // number is measured, not asserted — 1 km keeps every win pure distance had (Mykonos's
    // Paraportiani, Karachi's Masjid e Tooba, Newport's Touro Synagogue, Heerlen's Kasteel
    // Hoensbroek) and recovers the two it lost, while 2 km over-corrects and gives Karachi's 0.0 km
    // mosque away to a museum 1.1 km off.
    //
    // **Scoped to the CLUE lead on purpose.** The opener is fed pins in the fetcher's own order and
    // S92 declared that surface finished; re-ordering it is a real change to a settled thing and
    // wants its own read, not a side effect of this one.
    val leads = fresh(
        (reservedPins + fedPins)
            .filter { it.description.isNotBlank() }
            .sortedWith(
                // Stable, and deliberately WITHOUT a label tiebreak: an exact tie on both keys keeps
                // the order the fetcher already ranked them in. A label tiebreak would re-sort an
                // order that is already deterministic, alphabetically, for nothing.
                compareBy<NearPin> { (it.km / CLUE_LEAD_BAND_KM).toInt() }
                    .thenByDescending { it.sitelinks },
            )
            // S109 — the QID travels with the item so the clue's picture can be keyed on what it
            // NAMED. A pin's is always well-formed (it came out of SPARQL); a listing's is wikitext.
            .map { ClueItem(it.label, renderNearPinLine(it), it.qid, ClueItemSource.PIN) },
    ).let(::lastResortLast)
    val fill = fresh(
        menu
            .filter { it.description.isNotBlank() }
            .sortedBy { if (it.type == WikiSection.SEE || it.type == WikiSection.DO) 0 else 1 }
            .map { ClueItem(it.name, renderListingLine(it), clueItemQid(it.wikidata), ClueItemSource.LISTING) },
    ).let(::lastResortLast)
    val pools = List(slices) { mutableListOf<ClueItem>() }
    leads.take(slices).forEachIndexed { i, lead -> pools[i] += lead }
    // Leftover pins join the fill rather than being wasted — a fourth pin is better material than a
    // fifth listing, it just doesn't get to lead.
    for (item in fill + leads.drop(slices)) {
        val target = pools.filter { it.size < size }.minByOrNull { it.size } ?: break
        target += item
    }
    return pools
}

/**
 * S100 — **an UPPER rung's clue pool: the unit's own article, sliced.** Replaces S99's one-typed-fact
 * country pool, and serves the region rung, which had no pool at all.
 *
 * ## Why the shape changed
 *
 * S99 fed one fact — the official language, when shared — because the upper-rung fetch was deferred,
 * and its read is the reason this session exists: **the clue worked once in three**, and the two
 * failures invented everything in them and opened with the same sentence. ⇒ *one bare fed fact is not
 * material*, and *a thin surface makes the model write MORE, not less* (113 words against the town's
 * 59: it fills what it was not given with invention).
 *
 * What replaces it is not "more facts" but the measured recipe. S76's Test 1 — the read that said
 * both these tiers have real clues in them, with zero leaks — fed **the unit's own Wikivoyage
 * article**: Eat / Climate / Talk / Understand, capped per section, name-stripped, 900 characters,
 * under one prose heading. The *"language + dish"* both CLAUDE.md and the S100 kickoff describe is
 * what the model **wrote**, not what it was **fed** (see [UpperRungFetcher]).
 *
 * ## ONE slice, and the reason survives from S99 unchanged
 *
 * The town rung deals [GUESSES_PER_RUNG] slices because it has that many disjoint sets to deal. This
 * rung has one context. Splitting it by section would be a partition — and an unmeasured change to
 * the composition S76 read — while generating twice from the same context would be two near-identical
 * clues at ~40 s each on a narrator that serialises on one mutex. A rung can deliver at most two
 * clues anyway (the third miss triggers `revealAndAdvance` before the clue fires), so one context
 * earns one clue and the rung's later misses are honestly arrow-only.
 *
 * ## What is in the [ClueItem]
 *
 * [ClueItem.name] is the **source article's title** and [ClueItem.line] is the fed prose, so
 * `fed_items` on the record says *which article this clue came out of* — without which a thin clue on
 * disk cannot be told from a thin article on disk, and those have opposite fixes. It is emphatically
 * **not** a thing the clue is supposed to name: at these altitudes the article title *is* the answer,
 * which is why [GameSession.generateRungClue] neither scrubs it before the leak scan nor counts it
 * for the grounding gate.
 */
internal fun buildUpperRungCluePool(
    material: UpperRungMaterial?,
    // S99 — **has this rung already spent its context?** The town rung's newness comes from
    // subtracting what has been named ([dealTownCluePools]); this rung has nothing to subtract, so
    // without an explicit stop the inline degrade regenerates from the same article on every
    // subsequent miss. Keyed on the RUNG having served, not on the text, because a clue can spend
    // material by describing it — the S97 finding that made S98 partition rather than dedup.
    alreadyServed: Boolean = false,
): List<List<ClueItem>> {
    if (alreadyServed || material == null || material.prose.isBlank()) return listOf(emptyList())
    return listOf(listOf(ClueItem(material.title, material.prose)))
}

/**
 * How many items one clue picks from. **Two, down from S76's three (and S97's).**
 *
 * The S97 read measured the task's *"pick one thing"* not being obeyed — a median of 57 words
 * against *a sentence or two*, and three clues that covered all three fed items, which is a
 * gazetteer and scores half by [[feedback-list-vs-story-5050]]. Narrowing the pool is the structural
 * half of that: with two items in front of it the model has less to enumerate. It is **watched, not
 * gated** on the pre-registered read — the prompt is untouched this session.
 *
 * It is also what makes the partition affordable: [GUESSES_PER_RUNG] slices × 2 is six items, and
 * the S97 batch measured a median of 17 spare after the opener names its two.
 */
private const val CLUE_POOL_SIZE = 2

/**
 * S105b — the distance band the clue lead ranks by, before fame breaks the tie inside it.
 *
 * **Measured over 28 recorded games, not chosen.** See [dealTownCluePools] for the comparison: raw
 * km loses the Rijksmuseum and the Vilnia to hundred-metre differences; 2 km gives away Karachi's
 * 0.0 km mosque. 1 km is the width at which "the same part of town" and "somewhere else" separate on
 * this corpus. Re-derive it against a fresh batch before trusting it anywhere else.
 */
private const val CLUE_LEAD_BAND_KM = 1.0



/**
 * The one honest degrade the clue surface has: a thin anchor whose every listing and pin the opener
 * already named. Written as a constant because [tools/read_ladder.py](../../../../../../../../tools/read_ladder.py)
 * groups drop rows by their note, and two spellings of the same reason read as two failures.
 */
private const val POOL_EMPTY = "pool empty — everything fed was already named"

/**
 * S99 — the clue task for [kind]. A separate prompt per rung (user), not one task with the altitude
 * substituted in: the town points at a thing on a list, the country describes a condition, and the
 * framing is what steers whether Bonsai narrates or confabulates
 * ([[project-clue-task-framing-steers-confab]]).
 *
 * REGION reuses the town's task and is unreachable for now — [cluePoolsFor] gives it an empty pool
 * until the upper-rung fetch lands, so it degrades to arrow-only exactly as before.
 */
internal fun clueTaskFor(kind: RungKind): String = when (kind) {
    // S107 — V3/V2 add the scope clause; V2/V1 stay byte-exact so the arm can be re-run.
    RungKind.COUNTRY -> BonsaiPrompts.CLUE_TASK_COUNTRY_V3
    RungKind.REGION -> BonsaiPrompts.CLUE_TASK_REGION_V2
    RungKind.TOWN -> BonsaiPrompts.CLUE_TASK_TOWN_V1
}

/**
 * S99 — the heading above the fed material, which has to agree with [clueTaskFor]. A country-level
 * fact is not a thing Pip saw, and labelling it as one re-introduces the framing the country task
 * drops. S100 replaces both upper headings with the ones `read_clues.py` measured.
 */
internal fun clueHeadingFor(kind: RungKind): String = when (kind) {
    RungKind.COUNTRY -> ABOUT_THE_COUNTRY
    RungKind.REGION -> ABOUT_THIS_CORNER
    RungKind.TOWN -> SAW_AND_DID
}

/**
 * S100 — the fed message for [kind], which is a **different shape** above the town rung.
 *
 * The town feeds a bulleted list of parsed listings; the upper rungs feed one continuous prose slice
 * of an article. Both shapes are byte-exact with `read_clues.py`, which is what makes S76's read the
 * baseline for this one — rendering a 900-character article slice as a single bullet would be an
 * unmeasured delta on the only surface with a baseline to diverge from.
 */
internal fun clueUserMessageFor(kind: RungKind, pool: List<ClueItem>): String = when (kind) {
    RungKind.TOWN -> buildClueUserMessage(pool, clueTaskFor(kind), clueHeadingFor(kind))
    RungKind.COUNTRY, RungKind.REGION -> buildUpperRungClueUserMessage(
        heading = clueHeadingFor(kind),
        prose = pool.joinToString(" ") { it.line },
        task = clueTaskFor(kind),
    )
}

/**
 * S97 — **the names at or below [rungIndex]**: what a clue served there must not bare-name.
 *
 * The leak rail's forbidden set has always been [forbiddenPhrases], which is the whole answer — the
 * town, the country, its demonyms, the language, the native label — because until now the only
 * surface it guarded was the OPENER, where the player knows nothing. A clue is different: it is
 * served at an altitude the player has already reached, so **the country is not a secret at the town
 * rung — they were told it, in the chat, several bubbles up.** Forbidding it there would refuse
 * clues for saying something the game itself has already said.
 *
 * So the set is walked from this rung down. Each rung contributes its own name, phrase-split on the
 * same structural rule [forbiddenPhrases] uses (Wikivoyage separates title parts with `/` and `,`
 * and holds the disambiguator in parentheses, so "Norfolk Island" stays one phrase rather than
 * becoming a ban on the word *island*).
 *
 * **The country's terms are gated on the country rung being ESTABLISHED, not on it being absent from
 * the walk, and the difference is a real case rather than a nicety.** A chain can have no country
 * rung at all — the answer's reverse-geocode failed at every zoom, S96's Baku — and then the player
 * is standing on the town rung having been told nothing. Reading the ban off chain membership would
 * quietly free the country name in exactly the game where it is still the whole secret. So the test
 * is "is there a COUNTRY rung ABOVE where they stand", which is the same question the map constraint
 * asks about a unit. Demonyms and the language ride with it: a demonym gives the country away as
 * surely as its name. The town's P1705 native label is never free — it is the answer in another
 * script, the one term a Latin-token scan could not catch.
 *
 * Written for the chain rather than for the case — a scoping rule that only knows about one altitude
 * is not a scoping rule — which is what let S99 add the COUNTRY rung's clue without reopening it.
 */
internal fun forbiddenAtOrBelow(chain: List<Rung>, rungIndex: Int, ctx: PlaceContext): List<String> {
    val here = rungIndex.coerceAtLeast(0)
    val out = mutableListOf<String>()
    for (i in here..chain.lastIndex) {
        chain[i].name.split("/", ",", "(", ")")
            .map { it.trim() }
            .filter { it.length >= 3 }
            .forEach { out += it }
    }
    val countryEstablished = chain.take(here).any { it.kind == RungKind.COUNTRY }
    if (!countryEstablished) {
        ctx.country?.let { out += it }
        out += ctx.demonyms
        // ── S99 — THE LANGUAGE AND THE DEMONYM COME APART ─────────────────────────────────────────
        //
        // They arrived in the same commit (S81) and have been treated as one thing ever since, and
        // they are not: a demonym RESOLVES the country (*Senegalese* is one country) where a language
        // usually only NARROWS it (*French* is Senegal, Belgium, Canada, Switzerland, the DRC). By the
        // leak definition — a leak is a thing famous enough to resolve the answer *without* knowledge
        // ([[feedback-answer-leak-definition]]) — a shared language does not qualify, and it is the
        // best country-level clue channel there is (S76's Test 1 fed exactly this, zero leaks).
        //
        // **But "the language is free" is wrong, and counting is what showed it.** The kickoff proposed
        // freeing it outright. Over the 79 recorded games with a country rung, the language this
        // pipeline actually feeds is unique to its country in **25 (32%)** — *Hungarian*, *Estonian*,
        // *Thai*, *Armenian*, *Amharic*, *Luxembourgish*, *Bokmål*, *Standard Chinese* — so the blanket
        // rule would have leaked in a third of games, in exactly the way the demonym ban exists to
        // stop. ⇒ **free the language only when it is SHARED**, which is a measurement
        // ([[PlaceContext.languageIsShared]]), not a judgement.
        //
        // **The split is not really "language vs demonym" — it is two different REASONS to withhold a
        // term, which had been collapsed.** The country's NAME is withheld because the player has not
        // earned it; that is a fact about the chain, and it is why a degraded chain (S96's Baku) still
        // forbids it though no country rung exists. A demonym, and a one-country language, are
        // withheld because they RESOLVE the answer; that is a fact about the term, true in every
        // chain. A shared language is neither, so it comes out. Worth stating because the two reasons
        // disagree in exactly one place — the degraded chain — and only the first one belongs there.
        //
        // Note this is the CLUE's rail. The OPENER's ([forbiddenPhrases]) still forbids the language
        // outright, and should: at the opener the country is the whole secret and there is no rung to
        // scope to, so *Finnish* is a leak there whatever it is in a clue. Same term, two surfaces,
        // opposite answers — which is the point of scoping a set to the rung at all.
        // S126 — **the MASK now asks this same question** ([uk.co.zlurgg.harness.freeSharedLanguage]).
        // It was built on the OPENER's rail and so covered *English* on an Ottawa clue whose own scan
        // had cleared it. Both sites defer to [PlaceContext.languageIsShared], which is the one
        // definition — so this line and the mask cannot drift apart again.
        if (!ctx.languageIsShared) ctx.language?.let { out += it }
        // S100 — the same rule applied to the languages [PlaceContext.language] did not win. They are
        // in the context only when they are unique to this country ([PlaceContext.otherLanguages]),
        // which is exactly the condition that makes a language a leak, so they are always forbidden
        // here rather than re-tested.
        out += ctx.otherLanguages
    }
    ctx.nativeLabel?.let { out += it }
    return out.filter { it.length >= 3 }.distinctBy { it.lowercase() }
}

// S82 — the verdict generated this many and PICKED, aligning the game with the host harness, which
// reads this surface at best-of-5 while the app took one unfiltered sample. 3 rather than 5 on cost:
// a verdict is ~215 prompt tokens against an opener's ~2,000, so it is not prefill-bound and was
// judged able to afford an N the opener could not.
//
// ── S94: 3 → 1. BEST-OF-N LEAVES THE VERDICT TOO (user) ──────────────────────────────────────────
//
// The user's reasoning, and it is the S89 opener decision applied one surface later: **the attempts
// run SERIALLY, so best-of-N just costs us time.** They are three separate `nativeGenerate` calls,
// each building its own `llama_context` and paying its own prefill, and they cannot usefully be
// overlapped — generation is compute/bandwidth-bound, not latency-bound, so three concurrent decodes
// on 6 threads each get two cores and each runs ~3x slower for the same wall clock.
//
// Underneath the cost sits the principle S89 settled and this does not re-open: **we cannot code for
// "best", only gate failure.** `verdictPickKey` ranks on `(clean, endsClean, brief, -words)`, and
// `brief`/`-words` are proxies for a judgement we have no way to measure. S82's justification was
// ALIGNMENT with a host-harness read; that read is done and nothing downstream compares against it.
//
// **The ladder is what forced the question now.** A model-voiced verdict used to fire only on a
// wrong-country miss, at most 3 per game. Under the ladder every non-advancing guess at every rung
// is voiced — up to 9 in a three-rung game — so the same per-verdict cost is paid up to 3x as often,
// and always between the player's tap and any response to it.
//
// **Measured on the S94 device run** (Adelaide, CPU-tier emulator, GPU unavailable): three attempts
// at ~12 s each made a miss cost **~36 s**, while both ADVANCING guesses returned instantly, taking
// the deterministic [buildAdvanceMessage] branch. At N=1 a miss is ~12 s here, ~2 s on the GPU tier.
// All six attempts across those two misses scored `clean=true ends_clean=true` — the picker had
// nothing to choose between.
//
// **Not closed, and the reason it is worth revisiting:** every attempt runs the IDENTICAL prompt and
// differs only in seed, so llama.cpp's shared-prefix batched decode (prefill once,
// `llama_kv_cache_seq_cp` into N sequences, decode all N per step) would make best-of-N cost barely
// more than best-of-1 — worth far more on the opener, whose prefill is 82% of wall clock at 2,031
// tokens, than here. That is native work in `wend_llama.cpp` and its own session. It would dissolve
// the COST half of this decision and not the principle half — but it would make a **failure gate**
// with a free retry, which is the S89-sanctioned shape, essentially free.
private const val VERDICT_ATTEMPTS = 1

/**
 * S97 — **one attempt, and one retry on a hard failure. This is not best-of-N.**
 *
 * The distinction is the one S89 settled and S94 carried to the verdict: *we cannot code for "best",
 * only gate failure*. A ranker would need a quality metric for clues and there isn't one — the human
 * read is the read ([[feedback-good-clue-not-no-defects]]). So the loop below stops at the FIRST
 * generation that clears the bar and never compares two that both do.
 *
 * `ITINERARY_ATTEMPTS` and [VERDICT_ATTEMPTS] are both 1 with the same reasoning; the clue is a
 * ~200-token generation on a ~200-token prompt, so a retry is the cheapest one on any surface.
 */
private const val CLUE_GENERATIONS_MAX = 2

/**
 * S97 — a clue must name at least this many of the items it was fed.
 *
 * The clue analogue of the opener's viability gate ([MIN_OPENER_NAMED]), and the same shape: a yes/no
 * question about a typed channel, asked once, retried once, never used to rank two passing candidates.
 * One rather than two because the task says *pick one thing*.
 *
 * **What it is actually guarding.** A clue naming nothing it was handed is one of two things, and
 * both are bad: generic mush, which cannot narrow at any altitude and so fails S76's first pass
 * criterion outright; or a PARAPHRASE of a fed place, which is worse than mush — S84's guesser-eval
 * pilot measured that a paraphrased pin becomes a **false pin**, sending a player after somewhere
 * that exists in no data we hold.
 *
 * It cannot become a ranking: a second failure keeps the first non-leaking attempt rather than
 * choosing between them, so the worst case is a weak clue that is recorded as weak.
 */
private const val MIN_CLUE_NAMED = 1

/**
 * S127 — the throwable as [ClueAttempt.detail]: the type, and the message when there is one.
 *
 * **The type is the load-bearing half.** *Is a clue drop the model's guardrail refusing?* is the
 * question §2 of this session exists to make answerable, and a guardrail refusal, a context-window
 * error and a transport failure are three different throwables that were collapsed into one `null`.
 * The message is included because Apple's surface puts the distinguishing text there, and truncated
 * because it reaches a record that is read as a column, not as prose.
 */
private fun throwableDetail(t: Throwable): String {
    val kind = t::class.simpleName ?: "Throwable"
    val message = t.message?.trim()?.takeIf { it.isNotEmpty() } ?: return kind
    return "$kind: ${message.take(THROWABLE_DETAIL_MAX)}"
}

private const val THROWABLE_DETAIL_MAX = 200

/**
 * S127 — the drop row's [ClueRevealRecord.note], derived from what the attempts actually did.
 *
 * **Low-cardinality on purpose**: `read_ladder.py` groups drops with `Counter(note)`, so the terms
 * and the throwable messages stay on [ClueRevealRecord.attemptOutcomes] and this stays a bucket
 * name. The one exception is the leak, which has carried its terms here since S97 and is read that
 * way — *"which term refused it"* was the S97 finding that put them in the note.
 *
 * A **mixed** set gets its own bucket naming the kinds, rather than being reported as whichever kind
 * happened to be last. That case is exactly the defect this replaces: an attempt that leaked
 * followed by one that came back blank was written as *"every attempt leaked"*.
 */
internal fun clueDropReason(outcomes: List<ClueAttempt>): String {
    val kinds = outcomes.map { it.outcome }.distinct()
    val single = kinds.singleOrNull()
        ?: return "no attempt was usable: " + kinds.joinToString { it.name.lowercase() }
    return when (single) {
        ClueAttemptOutcome.THREW ->
            "every attempt threw: " + outcomes.mapNotNull { it.detail }.distinct().joinToString()
        ClueAttemptOutcome.RETURNED_EMPTY -> "every attempt returned empty"
        ClueAttemptOutcome.BLANK_AFTER_TRIM -> "every attempt was blank after normalisation"
        // S97's wording and S97's reason: the record has to name the TERM, or a structural refusal
        // (the town IS Washington) and an incidental one are the same row. The union across
        // attempts, not the last one's — see [clueLeakedTerms].
        // The join is for DISPLAY only, which is why the terms are STORED as a list and rendered
        // here rather than stored joined and split back out. See [ClueAttempt.terms].
        ClueAttemptOutcome.LEAKED ->
            "every attempt leaked: " + clueLeakedTerms(outcomes).joinToString()
        // Neither can reach a drop: a SERVED attempt returns, and a NAMED_NOTHING one is clean of
        // leaks by construction and so becomes the fallback. Named rather than thrown on, because a
        // reason string is not the place to discover an invariant broke.
        ClueAttemptOutcome.NAMED_NOTHING -> "every attempt named nothing"
        ClueAttemptOutcome.SERVED -> "served"
    }
}

/**
 * S127 — every term any attempt leaked, de-duplicated, in the order they were first flagged.
 *
 * The union rather than the last attempt's, which is what [ClueRevealRecord.leaked] used to hold on
 * a drop row: a variable overwritten per attempt reports the second refusal and silently drops the
 * first, and on a two-attempt loop that is half the evidence.
 */
internal fun clueLeakedTerms(outcomes: List<ClueAttempt>): List<String> =
    outcomes.flatMap { it.terms }.distinct()

// A number in the verdict is a rule breach, not a content judgement — v6 says "never a number".
private val DIGIT = Regex("""\d""")

// Sentence-enders, for the verdict's "one or two short sentences" ranking term.
private val SENTENCE_END = Regex("""[.!?]+""")

// S94 — `GIANT_COUNTRIES` is DELETED (decision #8, §12b). It was nine hardcoded ISO codes defended
// in-code as "reference geography, like the Earth-radius constant"; that defence stops holding the
// moment the data can supply it, and Wikidata P2046 does, on every country rather than nine
// (standing rule, user S79: avoid hardcoding whenever the data can supply it —
// [[feedback-ai-driven-choices]] extended past content judgement to our own reference lists). The
// question it answered — does this country need a region step? — is now [REGION_RUNG_AREA_KM2]
// against [PlaceContext.countryAreaKm2], and it is asked by [buildChain], not here.

// S81 — what "the opener finished" means, ported byte-for-byte from the host harness's `ends_clean`
// (`t.rstrip()[-1:] in '.!?"”'`). A generation that hit the token cap mid-sentence ends on a word.
private val TERMINAL_PUNCTUATION_CHARS = setOf('.', '!', '?', '"', '”')

// S81 — `MIN_NAMED_STOPS` is gone with the tier scheme it belonged to. Its motivation survives (the
// S63 Tangier game: 12 named stops handed in, generic atmosphere out, naming NONE — and the old pick
// accepted it because a nameless opener trivially can't leak), and the host key keeps it as the THIRD
// ranking term rather than a threshold. Making it a threshold was the part that didn't hold up: a
// count-based gate reads as signal at n=1, and naming swings ~20pp on the anchor draw alone.


/**
 * Session 13a — process-scoped game state holder. Owned by [uk.co.zlurgg.WendApplication];
 * not an Android ViewModel because the in-flight generation must survive activity recreation
 * (rotation, config change) and the narrator is process-scoped anyway. Compose layer observes
 * [state] as a StateFlow.
 *
 * Flow per game:
 *   1. [startNewGame] picks a random Wikivoyage anchor, fetches its balanced listing menu (S16 —
 *      no Overpass on the game path), generates the opener through [PlaceNarrator], sets ASKING.
 *   2. [placePin] / [commitGuess] / [askForClue] / [giveUp] / [playAgain] are user actions. S63:
 *      placing a pin is silent; [commitGuess] scores it and voices Pip's warmer/colder line.
 *   3. Game ends on a correct guess or give up.
 *
 * S80 — there is NO clue stage here. The E2B lens rotation was deleted with the rest of that
 * pipeline: it generated every clue up front, before any guess existed, which cannot express a
 * ladder that fires at the altitude of a FAILED guess. Phase 3 rebuilds clues on the rung chain,
 * with a speculative prefetch of the next rung (required, not optional — prefetching used to hide
 * a ~20 s generation, and on-demand exposes it at the worst moment).
 */
class GameSession(
    // S80 Phase 0 — the game generates through the narrator seam, on Bonsai-4B-Q1_0 (llama.cpp),
    // not GemmaEngine/LiteRT. Every scaffold the ladder depends on was tuned on Bonsai (S76-S79),
    // so the swap has to land before Test 2 can be built or read.
    private val narrator: PlaceNarrator,
    private val menuFetchSource: MenuFetchSource,
    private val appScope: CoroutineScope,
    private val recorder: RecordSink? = null,
    private val gitCommit: String? = null,
    // S110 — the arm selector and the platform probe. Optional and null by default: the bench's
    // tests construct a GameSession with a fake narrator and have no arms to switch between.
    private val armBonsai: (() -> String)? = null,
    private val armNano: (() -> String)? = null,
    private val nanoProbe: (suspend () -> String)? = null,
    // Session 46 (itinerary spike) — the opener's context: country/language steering, the postcard
    // image, and today's live weather, in one article resolve, no model call. Passed as a function to
    // keep GameSession decoupled from the fetcher (DI wires
    // WikivoyagePrimaryFetcher::fetchItineraryContext). Null → the itinerary runs on the menu alone
    // (no steering, no image, no weather) — tests + fixture replays still work.
    // S81 — no longer takes the stops: eateries used to be excluded against them, and eateries are
    // now part of the one balanced menu rather than a second channel.
    // S88 — the second parameter is `withNearPin`, the near-pin arm's one variable.
    private val itineraryContext: (suspend (Anchor, Boolean) -> ItineraryContext)? = null,
    // S100 — the UPPER rungs' material ([UpperRungFetcher]). Same seam as `itineraryContext` and for
    // the same reason: the game asks a question and does not know which client answers it. Null means
    // the country and region rungs have no material and degrade to arrow-only, which is exactly the
    // state every test and fixture path wants — no network call it did not ask for.
    private val upperRungMaterial: (suspend (UpperRungRequest) -> UpperRungMaterial?)? = null,
    // S108 — **the unit image when the article did NOT clear the floor**, and only then. A second
    // seam rather than a field on the material because the two answer different questions: the
    // material is *what can this rung SAY*, and this is *what does this unit LOOK like*, which is
    // still answerable when the first is no. Where the article did clear, the image rides in on
    // [UpperRungMaterial.image] off the entity read the typed leak terms already make, and this is
    // never called. Null → no unit channel at all, which is every fixture path.
    private val unitImageFor: (suspend (UpperRungRequest) -> UnitImage?)? = null,
    // S109 — **the TOWN channel: the picture of the fed item a clue named**
    // ([uk.co.zlurgg.harness.ItemImageFetcher]). A third seam rather than a widening of the second,
    // because they key on different things: the unit image is *what does this COUNTRY look like* and
    // is fetched once per rung before any clue exists, while this one cannot be asked until a clue
    // has been written and its named item is known. Null → the town rung serves text exactly as it
    // did before this session, which is every fixture path and every test that does not opt in.
    private val itemImageFor: (suspend (ClueItem, Boolean) -> ItemImage?)? = null,
    // Session 46 — where the game's place comes from. Default = the curated corpus (keeps every
    // existing test + fixture path unchanged); production wires a RandomWikivoyageAnchorPicker so the
    // game draws a truly random worldwide place (roadmap C, step 1 — the random substrate the graded
    // guess ladder needs). The bench never uses this; it iterates the curated corpus directly.
    private val anchorPicker: AnchorPicker = CuratedAnchorPicker(GAME_ANCHORS),
    // S62/S63 — reverse-geocodes a point to a place label ("📍 France?") AND its ISO country code (the
    // country-match WIN signal, S63). Best-effort + async (the km/band fires first from geometry); null →
    // the bubble keeps its fallback and the win falls back to the geometric exact-spot check. Passed as a
    // function so GameSession stays decoupled from the concrete client (DI wires ReverseGeocoder::lookup).
    // S95 — the third parameter is Nominatim's `zoom`, i.e. WHICH unit to resolve. The ladder needs two
    // from the same endpoint: the admin-1 (every guess, as before) and the country (once per game, for
    // the box the map constraint frames). Widening the seam beats a second injected function — one
    // geocoder, one policy, one place to rate-limit.
    private val reverseGeocode: (suspend (Double, Double, Int) -> GeoLookup?)? = null,
    /**
     * S112 — **which compensation rails this arm runs**, defaulting byte-exact to what S111 ran. See
     * [ArmRails] for why an arm is allowed to vary this and nothing else, and why it is a declared,
     * recorded object rather than an edit to the constants.
     */
    private val armRails: ArmRails = ArmRails.BASELINE,
    /** S179 — the agentic arm's pass 1 ([ArmRails.agenticDay], `agentic-day-probe`); null on every other arm. */
    private val dayPlanner: DayPlanner? = null,
    /** S182 — the research pass ([ArmRails.agenticResearch], `agentic-day-probe` §1d); null on every other arm. */
    private val stopResearcher: StopResearcher? = null,
    /**
     * S182 — **pass 1 from a paired record** (`agentic-day-probe` §1d Q4): the anchor's recorded [AgenticRecord], replayed
     * through the planner so the research arm runs on the no-research arm's exact plan. Null plans live.
     */
    private val planReplay: ((String) -> AgenticRecord?)? = null,
    /** S186 — the MapKit arm's fetches ([ArmRails.agenticList], `ListDay.kt`); null on every other arm. */
    private val placeHarness: PlaceHarness? = null,
    /** S187 — the `agentic-open` arm's sights and food fetches ([ArmRails.agenticOpen], `OpenDay.kt`); null on every other arm. */
    private val openData: OpenDataFetch? = null,
) {
    /**
     * S128 — **the arm this session is actually running**, for a front-end that wants to say so.
     *
     * Read-only, and deliberately read off the session rather than from whatever value the caller
     * happens to still be holding. That distinction is the entire job of the badge this exists for:
     * it has failed twice at exactly this (S123, 10 of 10 records; S125, 4 of 4), and a label taken
     * from a second copy of the rails can disagree with the game underneath it. This one cannot.
     */
    val arm: ArmRails get() = armRails

    private val _state = MutableStateFlow(GameState(phase = Phase.IDLE))
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var openerJob: Job? = null

    /**
     * S98 — the background job that resolves the chain and pre-generates the town rung's clues.
     *
     * Separate from [openerJob] because it deliberately outlives the opener's own coroutine: it is
     * launched once the opener lands and keeps generating while the player reads. Cancelled by
     * [cancelInFlight] and [endGame]; a cancel does not stop an in-flight native decode (see
     * [PlaceNarrator.cancel]), which is why every write it makes is guarded rather than trusted.
     */
    private var cluePrefetchJob: Job? = null

    // Session 38 — anti-repeat guard for anchor selection. With only 8 anchors, uniform-random picks
    // repeat often within a short session (and can land the same place several games running). We
    // simply avoid drawing the SAME anchor twice in a row. NB for the real product: replace this with
    // frequency-weighted selection over a persisted per-anchor play count (bias toward less-played
    // places), so variety holds across a user's whole history, not just consecutive games.
    private var lastAnchorLabel: String? = null

    /**
     * S119 — **the rotation's position, for the paths that are not the opener batch.**
     *
     * [BonsaiPrompts.OpenerAngle.rotating] takes an index and `runBatch` hands it the loop counter,
     * so the opener pass cycles the cells correctly. **[startNewGame] and [runLadderBatch] passed
     * nothing and took the default of 0**, which under [AnglePolicy.ROTATE] means `viable[0]` every
     * single time — the first cell the menu can answer, which is [OpenerAngle.EATEN] for almost any
     * menu. The arm would have looked inert on a ladder batch and inert for a real player, while
     * working on the one path that happened to be measured.
     *
     * That is S106's rule about reading an unexercised control, arriving one layer down: the arm
     * fires, the ROTATION does not. Counted per session rather than per batch because a player's
     * variety has to hold across consecutive games, which is the same reason [lastAnchorLabel]
     * exists.
     */
    private var rotationCounter: Int = 0

    // S62 — a monotonic per-session guess id, stamped on each GuessScored so the async reverse-geocode
    // can find and patch the right timeline entry when its label resolves.
    private var guessSeq = 0

    // S63 — the answer's reverse-geocode (country code + S64 admin-1 region), resolved once per game
    // and cached, so each guess only compares strings. Kicked off in the background when the opener
    // resolves (well before the first guess), with a lazy fallback resolve at commit time if not ready.
    @Volatile
    private var answerLookup: GeoLookup? = null
    @Volatile
    private var answerResolved = false

    /**
     * S100 — **the country area this game's geometry may use**, which is not always the one
     * [PlaceContext] carries.
     *
     * Set by [ensureChain], reset by [beginGame], and null until the chain resolves — which is safe
     * because every consumer runs after `ensureChain` on the same code path.
     *
     * It exists because of Virgin Gorda: P17 on a dependent territory names the **sovereign state**,
     * so the context said `United Kingdom` / 242,495 km² while Nominatim said `vg` and the island is
     * 21 km². Everything geometric scales off that number — the bullseye radius, the warmth bands,
     * the scripted player's distances — so the first pin anywhere near the Caribbean was a win and the
     * game played **0 guesses**. `chain[0].spanKm` already goes null when the two sources disagree
     * (see [ensureChain]); this is the same correction for the consumers that read the area directly
     * rather than through a rung. Null degrades to the flat 25 km bullseye and the global band table,
     * which is the pre-S96 behaviour and cannot be wrong by 4 orders of magnitude.
     */
    @Volatile
    private var scoringAreaKm2: Double? = null

    // Session 13b — recorder state. Populated incrementally as the game progresses;
    // serialised to disk at endGame. Null between games.
    private var record: GameRecordBuilder? = null

    /**
     * S112 — the size of the last opener prompt built, so a game that dies in the model can report
     * it. Written in [generateItinerary] and read only by a batch loop's failure handler; a value
     * left over from the previous game would be attributed to this one, so it is CLEARED per game
     * rather than trusted to be overwritten.
     */
    private var lastPromptChars: Int? = null
    /** S179 — this game's pass 1 and pass-2 message, so a game lost AFTER the plan still records both (review). */
    private var lastAgentic: AgenticRecord? = null
    private var lastAgenticUserMessage: String? = null

    /**
     * S112 — **the whole fetched context, frozen for the duration of a place-matched replay.**
     *
     * The replay's claim is that two arms differ by the PROMPT alone. Twice now they did not, and the
     * second time is the lesson:
     *
     *  1. **The weather.** `renderLiveBlock` is fetched per run and moves with wall-clock time, so two
     *     arms an hour apart got different prompts on **17 of 20 anchors**. Frozen — and the control
     *     went from 3/20 identical to **18/20**.
     *  2. **The near-pins.** The remaining 2 were `NearPinFetcher`: Munich was fed the `Bavaria`
     *     statue in one arm and the `Eisbach` canal in the other, New Orleans lost `Industrial Canal`
     *     entirely. Worse than the weather, because a pin sits in the primacy slot — the line the
     *     model names most often.
     *
     * So this freezes the **whole [ItineraryContext]**, not the field that was seen moving. Fixing
     * one channel and re-running is how a second channel stays hidden; the honest unit is the fetch
     * ([[feedback-verify-the-control-is-held]] — diff the actual inputs each arm got).
     *
     * Null outside a replay: a real game must show today's real weather and today's real
     * neighbourhood, which is load-bearing for the conceit — Pip really went, today.
     */
    private var frozenContext: MutableMap<String, ItineraryContext>? = null

    /**
     * S187 — the `agentic-open` arm's shared data ([OpenDayData]) frozen beside [frozenContext], so the second variant on a
     * pin is fed the first's list, food and food research ([OPEN_DAY_FILE]). Null outside a replay over a fixed list.
     */
    private var frozenOpenDay: MutableMap<String, OpenDayData>? = null

    /** S187 — this run's own open data, by anchor: the coverage menu and the arm read one fetch, never two. */
    private val openDayThisRun = mutableMapOf<String, OpenDayData>()

    fun startNewGame() {
        cancelInFlight()
        answerLookup = null
        answerResolved = false
        // Session 46 — the anchor pick is now a suspend network call (RandomWikivoyageAnchorPicker),
        // so it moves INSIDE the launch. Show a "finding a place" state first; the record is still
        // built right after the pick (before the opener call) so a mid-opener failure stays
        // recordable. The picker never throws (it falls back to a curated anchor), but the pick is
        // inside the try anyway — an unexpected throw surfaces as ERROR instead of a stuck spinner.
        _state.value = GameState(
            phase = Phase.LOADING_OPENER,
            loadingDetail = "Pip is finding somewhere to go…",
        )
        openerJob = appScope.launch {
            try {
                val anchor = anchorPicker.pick(lastAnchorLabel)
                lastAnchorLabel = anchor.label
                record = newRecordBuilder(anchor)
                _state.value = GameState(
                    phase = Phase.LOADING_OPENER,
                    loadingDetail = "Pip is heading out…",
                )
                // S89 — the played game fetches pins. S88 answered the channel question (a fed
                // landmark is named ~3× as often as an ordinary listing) and this session's job is to
                // PLAY one; the flag survives only as the batch's no-pin baseline.
                // S119 — advance the rotation so consecutive PLAYED games do not all take the
                // first viable cell. Inert under the default [AnglePolicy.CALLER].
                val (openerInfo, openerCell) =
                    generateItinerary(anchor, withNearPin = true, rotationIndex = rotationCounter++)
                record?.openerCell = openerCell
                beginGame(openerInfo)
                // S94 — resolve the answer's geocode and build the rung chain in the background now,
                // so the ladder is ready by the time the player (who reads the opener first) commits.
                // Cached; the first commit lazily resolves if it beats this.
                // S98 — and then pre-generate the town rung's clues off the back of it, in the same
                // job, so the first clue is waiting rather than generated under a held Commit button.
                prefetchClues(openerInfo)
            } catch (c: CancellationException) {
                // S86 — a CANCELLED game must not touch `record`, and this guard is why.
                //
                // `record` is one shared field. When something replaces this game — `runBatch`,
                // `captureAnchors`, another `startNewGame` — it calls `cancelInFlight()` and then
                // immediately installs its OWN builder. Cancellation unwinds asynchronously, so the
                // dying coroutine reached the generic `catch (t: Throwable)` below *after* the
                // replacement had installed its record, and `finalizeRecord` writes "the current
                // record" — the replacement's — as ABANDONED_PRE_OPENER with zero attempts, then
                // nulls the field. The replacement's own finalize then finds null and silently
                // writes nothing.
                //
                // Measured cost (S86): the batch's first anchor was lost outright. The app
                // auto-starts a game on launch, that game was cancelled by the replay, and the
                // replay's Kathmandu record — three attempts, all generated, visible in logcat —
                // was overwritten by the dying game's finalize and never written. The batch reported
                // 9/10 with no error. `runBatch` has always had this guard (its own comment: "a
                // Play/new-batch cancel — drop the partial record, don't write it"); this path did
                // not, so a cancel here corrupted whichever run did the cancelling.
                throw c
            } catch (t: OpenerFailure) {
                Log.e(TAG, "Opener generation failed (${t.kind})", t)
                finalizeRecord(GameOutcome.ABANDONED_PRE_OPENER)
                _state.value = GameState(
                    phase = Phase.ERROR,
                    errorKind = t.kind,
                    errorDetail = t.detail,
                )
            } catch (t: Throwable) {
                Log.e(TAG, "Opener generation failed (unknown)", t)
                finalizeRecord(GameOutcome.ABANDONED_PRE_OPENER)
                _state.value = GameState(
                    phase = Phase.ERROR,
                    errorKind = ErrorKind.UNKNOWN,
                    errorDetail = t.message,
                )
            }
        }
    }

    /**
     * S94 — **the one way a game begins.** Every field that is per-GAME rather than per-session is
     * reset here, and it replaces the whole [GameState] rather than copying it.
     *
     * This exists because copying it was a real bug, caught on the ladder batch's first run. The batch
     * entered each game with `_state.update { it.copy(phase = ASKING, opener = …) }`, which silently
     * carried the previous game's [GameState.rungIndex], [GameState.guessesAtRung] and — worst —
     * [GameState.chain] across. [ensureChain] then short-circuited on the stale non-empty chain, so
     * **nine of ten games were routed against the FIRST game's rung chain**: Erlangen was scored
     * against `United States → California → Point Reyes`, at rung 2 with two guesses already spent, and
     * ended after a single guess. The `answerLookup`/`answerResolved` cache carried over too, so even
     * the answer's geocode was the wrong game's.
     *
     * **The bug class is structurally invisible to an opener-only batch**, which never touches
     * per-game game state — which is most of the argument for having this harness at all.
     *
     * [startNewGame] always got this right by construction (it assigns a fresh [GameState] at the top
     * and only copies afterwards); making it one function means the next entry point cannot get it
     * wrong by being written differently.
     */
    private fun beginGame(
        openerInfo: OpenerInfo,
        autoPlaying: Boolean = false,
        batchDetail: String? = null,
        // S100 — the clue-only batch begins a "game" only to get the per-game reset; nothing is
        // played, so it must not open the game screen. A parameter rather than flipping the phase
        // back on the next line, because that leaves a window in which a recompose renders an empty
        // opener — and because this stays the ONE place a game's state is established.
        phase: Phase = Phase.ASKING,
    ) {
        answerLookup = null
        answerResolved = false
        scoringAreaKm2 = null
        _state.value = GameState(
            phase = phase,
            opener = openerInfo,
            autoPlaying = autoPlaying,
            loadingDetail = batchDetail,
            // S122 — set ONCE, here, where the played game's state begins. Every later update is a
            // `copy`, so the projection's policy cannot drift from the arm the game was started on.
            maskHiddenTerms = armRails.maskAnswerTerms,
            maskAnswerWords = armRails.maskAnswerWords,
            // S124 — same rule, same reason: set here and carried by `copy`, so a player-surface
            // policy cannot drift from the arm the game was started on.
            guessPathLine = armRails.guessPathLine,
            clueOnDemand = armRails.clueOnDemand,
        )
    }

    fun submitGuess(guess: String) {
        val s = _state.value
        if (s.phase != Phase.ASKING) return
        val opener = s.opener ?: return
        val trimmed = guess.trim()
        if (trimmed.isEmpty()) return
        val matched = matchesGuess(trimmed, opener.anchorLabel)
        record?.guesses?.add(GuessRecord(text = trimmed, submittedIso = isoNow(), matched = matched))
        _state.update { it.copy(guesses = it.guesses + trimmed) }
        if (matched) {
            endGame(outcome = GameOutcome.GUESSED_CORRECTLY)
        }
    }

    // S63 — placing is SILENT now (best-of-3): a map tap just MOVES the pin, no scoring, no timeline
    // event, no feedback. The player drops/repositions freely, then presses Commit to actually spend a
    // guess. This kills the S62 free-re-tapping triangulation tap-fest — you get three informed attempts,
    // not infinite nudges.
    fun placePin(lat: Double, lng: Double) {
        val s = _state.value
        if (s.phase != Phase.ASKING) return
        if (s.opener == null) return
        _state.update { it.copy(guessPin = LatLng(lat, lng)) }
    }

    /**
     * S94 — commit the placed pin as a guess, and route it against **the ladder** ([Ladder]).
     *
     * The five booleans this used to branch on (`sameCountry` × `isGiant` × `sameRegion` ×
     * `alreadyWon` × `reachedWin`) collapse into one computation: [failureAltitude] — the coarsest
     * rung this guess got wrong (§12, "one divergence computation replaces five booleans"). Three
     * outcomes follow from it:
     *
     *  • **BULLSEYE** — within 25 km of the spot, at any rung. You found it; the game ends.
     *  • **ADVANCE (earned)** — the guess cleared the rung you were on, so the ladder drops to the
     *    failure's altitude and the guess count resets. Reaching the town rung this way is the WIN.
     *  • **MISS** — Pip voices a warmer/colder nudge, scaled to the rung ([rungSpanKm]), with an
     *    arrow. Three of these at one rung and it is **reveal-and-advance**: Pip gives that rung away
     *    and the ladder drops anyway, so the game always progresses. At the last rung it ends instead
     *    — the town is "how close can you get, then end", not an unlimited nail-the-spot round.
     *
     * **S95 — the counter and the description read that computation differently, and must.** The rung
     * INDEX is monotonic (a wrong-country guess never demotes a player who earned the country), but
     * the verdict's wording and the band's scale are facts about *this guess* and route on
     * [failureAltitude] instead. S94 shared one variable between the two jobs and told 10 of 25
     * below-country guesses — pins in an entirely different country — that they were near misses.
     *
     * The arrow is attached at **every** rung now (design, 2026-08-04): triangulation via the arrow is
     * accepted, because the objective is engagement rather than beating the player.
     *
     * Geometry owns all of it — km, band, bearing, and which rung you are on
     * ([[e2b-voice-not-referee]]). The model only ever voices a miss.
     *
     * A GuessScored lands immediately (verdict=null → "Pip is thinking…"); one async coroutine
     * resolves the geocode, the routing and the message, patches them in, then decides the game-end.
     */
    fun commitGuess() {
        val s = _state.value
        if (s.phase != Phase.ASKING) return
        val opener = s.opener ?: return
        val pin = s.guessPin ?: return
        if (!s.canCommit) return
        appScope.launch { resolveGuess(opener, pin) }
    }

    /**
     * S94 — the whole of a committed guess as ONE awaitable suspend function.
     *
     * [commitGuess] fires it into [appScope] and returns, exactly as before. The scripted auto-player
     * ([runLadderBatch]) calls it directly and **awaits** it, which is the only way a headless run can
     * play a guess and then know the ladder has finished moving before placing the next one — polling
     * the state flow for `!verdictPending` would race the rung update that follows it.
     *
     * This is the "inject by lat/lng through a test hook into `placePin`/`commitGuess`, never faked
     * taps" the parked automated-playtesting design asked for: one real code path, driven from either
     * end, so a batch cannot pass through a path the player does not.
     */
    /**
     * S116 — the state half of [landmarksNamedIn]: the text the player has actually been shown.
     *
     * The opener plus every clue that reached the timeline. Recomputed per guess rather than
     * accumulated, because it grows as clues land and the cost is a few dozen string matches against
     * text already in memory.
     */
    private fun namedLandmarks(opener: OpenerInfo): List<Landmark> = landmarksNamedIn(
        shown = buildString {
            append(opener.text)
            _state.value.timeline.forEach { event ->
                if (event is TimelineEvent.ClueRevealed) event.clue.text?.let { append(' '); append(it) }
            }
        },
        pool = opener.pickedItems + opener.reserveMenu,
    )

    private suspend fun resolveGuess(opener: OpenerInfo, pin: LatLng): Boolean {
        val answer = opener.jitteredCoord
        // ── S95 Build 1 — THE MAP CONSTRAINT, and it has to run BEFORE anything is written down ─────
        //
        // A refused pin must cost nothing: no guess spent, and — the part that matters — no distance,
        // no band and no arrow. Bouncing *after* posting the bubble would leave the km on screen, and
        // an unlimited supply of free distances outside the country is a triangulation exploit far
        // worse than the state it was meant to prevent. So the geocode moves ahead of the record and
        // the timeline, which costs the ~1 s of Nominatim before the bubble appears; [guessChecking]
        // holds the Commit button while it runs, and the verdict behind it takes 15–35 s anyway.
        _state.update { it.copy(guessChecking = true, committedPin = pin) }
        val guess = lookupPoint(pin.lat, pin.lng)
        val chain = ensureChain(opener)
        val fromRung = _state.value.rungIndex
        outsideEstablishedUnit(chain, fromRung, guess)?.let { unit ->
            val where = guess?.label ?: "there"
            val message = buildPinRefusalMessage(unit, where)
            _state.update {
                it.copy(
                    guessChecking = false,
                    timeline = it.timeline + TimelineEvent.PinRefused(unit, message),
                )
            }
            record?.pinRefusals?.add(
                PinRefusalRecord(rung = unit.kind.name, guessLabel = guess?.label, refusedIso = isoNow()),
            )
            Log.i(TAG, "Pin refused: $where is outside ${unit.kind} (${unit.name}) — no guess spent")
            return false
        }
        _state.update { it.copy(guessChecking = false) }
        // S95 — the DISTANCE is pure geometry and lands now; the BAND cannot, because it is measured
        // inside the space *this guess* failed in and that needs the reverse-geocode. This provisional
        // reading is S94's — the rung the player is standing on — and is re-derived from the failure
        // altitude below, then patched in.
        //
        // The only thing it settles synchronously is the BULLSEYE, and that is independent of which
        // rung the guess routes to, so no win, no advance, no arrow and no game ending depends on
        // which reading got there first.
        //
        // S96 — the bullseye is no longer a flat 25 km, so that independence stopped being free and
        // is now bought deliberately: [bullseyeRadiusKm] derives the radius from the COUNTRY's area,
        // which is fixed for the whole game, rather than from the per-guess span. Read its doc before
        // changing either — a bullseye that moved with the routing would make a 20 km pin in
        // Luxembourg a win under one reading and a miss under the other, decided by a race.
        val bullseyeKm = bullseyeRadiusKm(scoringAreaKm2)
        // S116 — **the win region is the answer's disc UNION a disc around everywhere Pip named.**
        // Built here, at commit time, so it is fixed for this pin and cannot move between the two
        // band readings below (see [scoreGuess]'s doc for why that matters).
        val landmarks = namedLandmarks(opener)
        val provisional = scoreGuess(
            pin.lat, pin.lng, answer.lat, answer.lng,
            spanKm = rungSpanKm(_state.value.currentRung, scoringAreaKm2),
            bullseyeKm = bullseyeKm,
            landmarks = landmarks,
            // S123 — the disc scales with the country like the bullseye does. Passed explicitly
            // even though it is the parameter's default, because this is the line that decides it.
            landmarkRadiusKm = landmarkRadiusKmFor(scoringAreaKm2),
        )
        provisional.landmark?.let {
            Log.i(
                TAG,
                "Landmark win: pin is ${formatFixed(provisional.landmarkKm ?: 0.0, 1)} km from " +
                    "\"${it.name}\" (named to the player), ${provisional.distanceKm.toInt()} km from the answer",
            )
        }
        val seq = guessSeq++
        // S68 — record the geometry-immediate fields now; the async block below patches in the rung
        // routing + resolved place + Pip's verdict once the reverse-geocode lands (recorder-gap fix).
        // Kept as a synchronous add (index captured) so a guess is still recorded if the async dies.
        val guessIndex = record?.guesses?.size
        record?.guesses?.add(
            GuessRecord(
                text = "pin(${formatFixed(pin.lat, 4)},${formatFixed(pin.lng, 4)}) ${provisional.band} ${provisional.distanceKm.toInt()}km",
                submittedIso = isoNow(),
                matched = provisional.isCorrect,
                landmarkName = provisional.landmark?.name,
                landmarkKm = provisional.landmarkKm,
            ),
        )
        _state.update {
            val prevBest = it.bestGuessResult
            val best = if (prevBest == null || provisional.distanceKm < prevBest.distanceKm) provisional else prevBest
            it.copy(
                guessResult = provisional,
                bestGuessResult = best,
                timeline = it.timeline + TimelineEvent.GuessScored(provisional, pin.lat, pin.lng, seq),
            )
        }
        run {
            // `guess`, `chain` and `fromRung` are resolved above the constraint check — S95 moved the
            // geocode ahead of the record so a refused pin leaves no trace. Nothing re-looks-it-up.
            val altitude = failureAltitude(chain, guess)
            val advanced = !provisional.isCorrect && altitude > fromRung
            val toRung = if (advanced) altitude else fromRung
            // The win is reaching the town rung by GUESSING. Reaching it by reveal-and-advance below
            // is not, which is why this is explicit state rather than a position test.
            val wonNow = advanced && toRung == chain.lastIndex

            // ── S95 — THE COUNTER FOLLOWS THE PLAYER, THE DESCRIPTION FOLLOWS THE GUESS ───────────
            //
            // [fromRung] is monotonic and must stay so: a later wrong-country guess cannot cost the
            // player progress they already earned. S94 drove the verdict's WORDING and the band's
            // SCALE off that same variable, and the S94 clean batch showed what that costs — **10 of
            // 25 below-country verdicts went to pins in another country**, so a pin in Poland was
            // told "you're a long way off, but still in the right place" and measured against
            // Hungary's 305 km span.
            //
            // Two jobs, one variable. They separate here: the counter keeps [fromRung], and both
            // halves of the description move to [altitude] — the coarsest rung THIS guess got wrong.
            // For a wrong-country pin that is the country rung, which carries the global band table
            // ([rungSpanKm] returns null for COUNTRY), so the guess is described at world scale and
            // told it is in the wrong country, whatever rung the player has reached.
            //
            // On an EARNED advance `altitude > fromRung` and the same rule still reads correctly: the
            // guess is described against the rung it has just dropped to, which is where it now sits.
            //
            // **Unless the geocode is silent, and it often is** — 42% of the S95 batch's pins resolved
            // to no country at all, because a pin 12,000 km from a random anchor usually lands in
            // water. [failureAltitude] answers 0 for those, and it is right to: the COUNTER must not
            // credit a rung it cannot verify. The DESCRIPTION cannot follow it there, because "we
            // could not look this up" is not the same claim as "you are in the wrong country", and
            // asserting the latter to a player who may be 30 km away in the right one is the S94 bug
            // with the sign flipped. [describedAltitude] holds both rules: it drops to a coarser rung
            // only on positive evidence, and otherwise speaks from where the player stands.
            // S123 — **the finer name for the pin bubble.** Resolved HERE, not beside the scoring
            // lookup at the top: the bubble is already on screen by now and the verdict call below
            // costs 15-35 s, so a second ~1 s geocode is invisible, where the same call before the
            // commit would have doubled the wait the player actually feels (S95).
            val fineLabel = finePlaceLabel(pin.lat, pin.lng, fromRung, guess)
            val verdictRung = chain.getOrNull(describedAltitude(chain, guess, fromRung, altitude, advanced))
            val span = rungSpanKm(verdictRung, scoringAreaKm2)
            // S116 — via [rebandedAt], NOT a bare `copy(band = …)`: re-deriving the band from the
            // distance alone throws away a landmark win, because that win is a BULLSEYE at a distance
            // outside the bullseye. Read its doc — this exact line shipped the bug.
            val result = provisional.rebandedAt(span, bullseyeKm)

            // S124 — **hoisted above the message, because the message has to know it is the last
            // one.** It used to be computed after the verdict had already been generated and shown,
            // which is precisely why a game could end on *"So warm! You're almost right on me."*
            val spentAfter = if (advanced) 0 else _state.value.guessesAtRung + 1
            val message = when {
                result.isCorrect -> buildWinMessage(result)
                advanced -> buildAdvanceMessage(chain, fromRung, toRung)
                // The `when` has already excluded a win and an advance, so [endsTheGame] is the whole
                // remaining condition.
                else -> voiceMiss(
                    result, opener, verdictRung?.kind,
                    lastGuess = endsTheGame(chain, fromRung, spentAfter),
                )
            }
            // S94 — the arrow at every rung. Null only on the bullseye: you are there, and there is
            // nothing to point at.
            val bearing = if (result.isCorrect) {
                null
            } else {
                bearingDegrees(pin.lat, pin.lng, answer.lat, answer.lng).toFloat()
            }
            _state.update { st ->
                st.copy(
                    rungIndex = toRung,
                    guessesAtRung = spentAfter,
                    cluesAtRung = if (advanced) 0 else st.cluesAtRung,
                    winReached = st.winReached || wonNow,
                    guessResult = result,
                    // Identity, not a distance comparison: [provisional] is the object the block above
                    // stored, so `===` says exactly "this guess is still the closest" without
                    // re-deriving the rule, and two guesses that happen to tie on km cannot confuse it.
                    // The two readings share a [GuessResult.distanceKm], so which guess is closest can
                    // never change here — only the band on it.
                    bestGuessResult = if (st.bestGuessResult === provisional) result else st.bestGuessResult,
                    guesses = st.guesses + "${result.band} (${result.distanceKm.toInt()} km)",
                    timeline = st.timeline.map { ev ->
                        if (ev is TimelineEvent.GuessScored && ev.seq == seq) {
                            ev.copy(
                                result = result,
                                verdict = message,
                                label = fineLabel ?: guess?.label ?: ev.label,
                                isWin = result.isCorrect || wonNow,
                                bearingToAnswer = bearing,
                            )
                        } else {
                            ev
                        }
                    },
                )
            }
            // S68/S94 — patch the guess record with everything the async resolved: where the ladder
            // was, where it went, the resolved guess place and Pip's line. This is what makes a
            // playtest readable offline; `matched` (the exact bullseye) is left as the async found it.
            if (guessIndex != null) {
                record?.guesses?.let { list ->
                    if (guessIndex < list.size) {
                        list[guessIndex] = list[guessIndex].copy(
                            // S95 — the band in `text` is the FINAL one (the provisional was written
                            // synchronously, before the altitude was known); everything that reads a
                            // batch reads `text` for the band the player was shown.
                            text = "pin(${formatFixed(pin.lat, 4)},${formatFixed(pin.lng, 4)}) " +
                                "${result.band} ${result.distanceKm.toInt()}km",
                            rung = chain.getOrNull(fromRung)?.kind?.name,
                            rungIndex = fromRung,
                            failureAltitude = altitude,
                            verdictRung = verdictRung?.kind?.name,
                            guessesAtRung = spentAfter,
                            advancedToRung = if (advanced) toRung else null,
                            winReached = _state.value.winReached,
                            guessLabel = guess?.label,
                            // S100 — WHY the bubble said "📍 Here?" rather than a place name. The
                            // code makes a three-way split and the record collapsed it to one null.
                            geocodeResolved = guess?.isResolved,
                            guessCountryCode = guess?.countryCode,
                            guessRegion = guess?.region,
                            verdict = message,
                        )
                    }
                }
            }
            Log.i(
                TAG,
                "Guess $seq: ${result.band} ${result.distanceKm.toInt()} km (span=${span?.toInt() ?: "global"}) " +
                    "rung=$fromRung/${chain.lastIndex} ${chain.getOrNull(fromRung)?.kind} " +
                    "altitude=$altitude voiced-at=${verdictRung?.kind} " +
                    (if (provisional.band != result.band) "(was ${provisional.band} at the player's rung) " else "") +
                    "${if (advanced) "ADVANCED → $toRung" else "spent $spentAfter/$GUESSES_PER_RUNG"}",
            )

            if (result.isCorrect) {
                endGame(GameOutcome.GUESSED_CORRECTLY)
                return@run
            }
            // Reveal-and-advance: three spent at this rung with nothing cleared. At the last rung
            // there is nowhere to advance to, so the game ends there instead.
            if (spentAfter >= GUESSES_PER_RUNG) {
                if (endsTheGame(chain, fromRung, spentAfter)) {
                    endGame(GameOutcome.OUT_OF_GUESSES)
                    return@run
                }
                revealAndAdvance(chain, fromRung)
            }
            serveRungClueIfDue(opener, chain)
        }
        return true
    }

    /**
     * Reveal-and-advance — the rule that makes the ladder always progress (design, 2026-08-04).
     *
     * Pip gives away the rung the player could not crack and the game drops to the next one, guesses
     * reset. The town rung then stays a bonus rather than a wall.
     */
    private fun revealAndAdvance(chain: List<Rung>, fromRung: Int) {
        val revealed = chain[fromRung]
        val message = buildRungRevealMessage(revealed)
        _state.update {
            it.copy(
                rungIndex = fromRung + 1,
                guessesAtRung = 0,
                cluesAtRung = 0,
                timeline = it.timeline + TimelineEvent.RungRevealed(revealed, message),
            )
        }
        Log.i(TAG, "Reveal-and-advance: gave away ${revealed.kind} (${revealed.name}), now at rung ${fromRung + 1}")
    }

    /**
     * S94/S97 — **the clue seam. S97 gave it something to serve.**
     *
     * The ladder's clue fires in response to a failed guess, at the failure's altitude — so this runs
     * after every committed guess that leaves the game open, on the rung the player is now standing
     * on, capped at one per guess available at that rung. **S99 — the COUNTRY rung serves too**, so
     * the queue is drained by RUNG rather than by position ([GameState.queuedClueHere]) and a rung
     * with no material bails before the typing flag goes up ([rungHasMaterial]). REGION still degrades
     * to arrow-only, waiting on the upper-rung fetch. Everything around the generation — the queue,
     * the drain, the timeline entry, the record, the leak flag — is the surviving pre-S80 machinery.
     *
     * **[GameState.clueRequested] goes up BEFORE the generation, not after it**, and that is doing
     * two jobs. It raises the "Pip is typing…" bubble the thread already knows how to draw, for the
     * ~15 s a real generation takes; and it holds the Commit button ([GameState.canCommit]), so a
     * second guess cannot be resolved concurrently with this one's clue. Under the stub the flag was
     * true for the length of one `_state.update` and neither mattered.
     *
     * `cluesAtRung` is spent only when a clue is actually delivered. A rung that could not produce
     * one keeps its budget, so the next failed guess tries again rather than the rung going quietly
     * silent for the rest of the game.
     *
     * ── S98: IT DRAINS THE QUEUE, IT DOES NOT GENERATE ───────────────────────────────────────────
     *
     * The clues were generated in the background the moment the opener landed
     * ([pregenerateTownClues]), so the common path here is a queue pop and the player waits for
     * nothing. Measured cost of the S97 pass-through it replaces: **median 33 s per clue, in game,
     * with the Commit button held**.
     *
     * Three paths, in order:
     *  1. **a clue is queued** → deliver it, `wait_ms` ≈ 0;
     *  2. **the queue is empty and the prefetch is still running** → [awaitQueuedClue], which returns
     *     the moment the *first* clue lands rather than joining the whole job. Joining would make a
     *     player who needs one clue wait for three, which is the failure this session exists to fix.
     *     The scripted batch plays instantly and takes this path almost always — deliberately, since
     *     racing it would have the batch generate every clue on demand and measure the old
     *     architecture ([[feedback-verify-the-control-is-held]]);
     *  3. **the prefetch finished and produced nothing** → generate inline. S97's path, kept as the
     *     degrade, and it re-deals against the opener *plus every clue already revealed*, because a
     *     pool the queue could not supply must not hand back spent material.
     *
     * **Two S97 decisions this dissolves rather than answers.** The clue gate's retry cost 32% of
     * generations for a 14% rescue; off the critical path, that trade stops mattering. And
     * [GameState.canCommit]'s clue hold stops firing in practice. Both are kept — they are the
     * degrade path, and a degrade nobody exercises is a degrade nobody has tested.
     */
    private suspend fun serveRungClueIfDue(opener: OpenerInfo, chain: List<Rung>) {
        val s = _state.value
        if (s.phase != Phase.ASKING) return
        val rung = s.currentRung ?: return
        if (!rung.servesClues) return
        if (s.cluesAtRung >= GUESSES_PER_RUNG) return
        // ── S99 — a rung with NO MATERIAL must bail before the flag goes up ───────────────────────
        //
        // `servesClues` is a property of the chain and says the rung is *allowed* to speak; whether it
        // has anything to say is the pool's question, and for the country rung the answer is no in
        // roughly a third of games (the language is unique to the country, so the rail forbids it).
        //
        // Without this the cost is not a silent rung, it is a **~45 s stall that produces nothing**:
        // raising `clueRequested` shows "Pip is typing…" and holds Commit, then [awaitQueuedClue]
        // waits for a COUNTRY clue that is never coming — and its other exit is the prefetch job
        // finishing, which means generating all three TOWN clues first. Then the inline degrade also
        // returns nothing. Before S99 the country rung failed the `servesClues` test and returned here
        // instantly, so this is a regression the second serving rung introduced rather than a
        // pre-existing hole.
        //
        // Only asked when nothing is queued for this rung, and only of rungs whose material is a pure
        // function of context — the TOWN rung's own emptiness is answered by the existing degrade,
        // which must stay reachable so a queued clue is never skipped.
        if (s.queuedClueHere == null && !rungHasMaterial(rung, opener)) {
            Log.i(TAG, "No clue material at ${rung.kind} for ${opener.anchorLabel} — staying arrow-only")
            return
        }
        _state.update { it.copy(clueRequested = true) }
        val startedWaiting = TimeSource.Monotonic.markNow()
        try {
            // S99 — "is one queued FOR THIS RUNG", not "is anything queued". The prefetch fills the
            // country's slices and the town's into one queue, so an unfiltered emptiness test would
            // report a town clue as satisfying a country-rung request and skip the wait entirely.
            if (_state.value.queuedClueHere == null) awaitQueuedClue(rung.kind)
            if (_state.value.queuedClueHere == null) {
                generateInlineClue(opener, chain, s.rungIndex, rung)
                    ?.let { clue -> _state.update { it.copy(queuedClues = it.queuedClues + clue) } }
            }
        } catch (t: Throwable) {
            // Including cancellation: the flag must not survive the coroutine, or the Commit button
            // stays disabled for a game that is still perfectly playable.
            _state.update { it.copy(clueRequested = false) }
            throw t
        }
        // The player can give up mid-wait, which ends the game underneath us; a clue delivered into a
        // REVEALED game would never be seen and would spend the rung's budget for nothing.
        if (_state.value.phase != Phase.ASKING) {
            _state.update { it.copy(clueRequested = false) }
            return
        }
        tryFulfillClueRequest(waitMs = startedWaiting.elapsedNow().inWholeMilliseconds)
    }

    /**
     * S98 — wait for the **first** pre-generated clue, or for the prefetch to give up.
     *
     * A plain `job.join()` would be wrong in the one case that matters: the queue is empty precisely
     * because the job is still on its first clue, and joining would then wait for all three. The two
     * children race — whichever resolves first ends the wait — and the loser is cancelled.
     *
     * Returns immediately when there is no prefetch job or it has already finished, so the caller's
     * "still empty ⇒ degrade inline" test reads correctly in every case.
     */
    private suspend fun awaitQueuedClue(kind: RungKind) {
        val job = cluePrefetchJob?.takeIf { it.isActive } ?: return
        coroutineScope {
            // S99 — wait for a clue at THIS rung, or for this rung's own prefetch phase to end.
            //
            // Waiting for "any clue" would return the instant the prefetch queued its first, which is
            // the country's, and a town-rung player would fall through to the inline degrade with the
            // town's clues still generating. But waiting only for "a clue at my rung" leaves the whole
            // job as the other exit — which is the `join()` S98 deleted, wearing a different hat: a
            // town-rung player would wait out the country's generation, and a rung whose pool was
            // empty would wait out everything to be told nothing. [GameState.cluePrefetchDone] is the
            // third exit and the reason this is bounded by the rung rather than by the job.
            val queued = launch {
                state.first { s -> s.queuedClues.any { it.rung == kind } || kind in s.cluePrefetchDone }
            }
            val finished = launch { job.join(); queued.cancel() }
            queued.join()
            finished.cancel()
        }
    }

    /**
     * S98 — **the degrade**: the prefetch produced nothing usable, so generate one clue now.
     *
     * This is S97's path verbatim, with one change forced by the partition: the deal is recomputed
     * against the opener **plus every clue already revealed**, and the first non-empty slice is
     * taken. The pre-generated deal only subtracted the opener, which is correct there because
     * nothing had been served yet; here something may have been.
     */
    private suspend fun generateInlineClue(
        opener: OpenerInfo,
        chain: List<Rung>,
        rungIndex: Int,
        rung: Rung,
    ): RevealedClue? {
        val alreadyNamed = (listOf(opener.text) + _state.value.revealedClues.mapNotNull { it.text })
            .joinToString("\n")
        // S99 — routed through [cluePoolsFor] so the degrade serves whatever rung the player is on.
        // Left as `dealTownCluePools` it would hand town material to a country-rung request, which is
        // the same leak [GameState.queuedClueHere] closes on the queued path.
        val pool = cluePoolsFor(rung, opener, alreadyNamed).firstOrNull { it.isNotEmpty() }
        if (pool == null) {
            Log.w(
                TAG,
                "No clue material at ${rung.kind} for ${opener.anchorLabel}: every fed listing and " +
                    "pin has already been named. Serving nothing.",
            )
            recordClueFailure(rung, POOL_EMPTY, into = record, pregenerated = false)
            return null
        }
        Log.i(TAG, "Clue prefetch had nothing for ${opener.anchorLabel} — generating inline (the degrade)")
        return generateRungClue(opener, chain, rungIndex, rung, pool, into = record, pregenerated = false)
    }

    /**
     * S98 — **generate the town rung's clues in the background, the moment the opener and the chain
     * land, so nobody waits for one.**
     *
     * The queue was built for exactly this and has been used as a pass-through since S94 — its own
     * comment says it survives *"because a real generation can take ~20 s, at which point a
     * queued-but-unrevealed clue becomes possible again"*. Under S97 that possibility was every clue:
     * a median 33 s wait per clue, in game.
     *
     * **The chain has to resolve first**, which is why this hangs off [prefetchClues] rather than off
     * the opener alone: [forbiddenAtOrBelow] needs to know whether a COUNTRY rung has been
     * established, and a degraded chain (S96's Baku) still forbids the country.
     *
     * **[into] is captured at launch, and every record write goes to it rather than to `record`.**
     * This is the S86 bug class, one surface later: a prefetch can outlive its game — `narrator.cancel`
     * is a no-op on the llama.cpp JNI, so a cancelled coroutine is still inside a ~30 s native decode
     * — and `record?.clueReveals?.add` would then append this game's clue to the NEXT game's record.
     * Writing to a captured builder makes a late write land on a detached object instead, which is
     * harmless.
     *
     * **The identity guard on the push is required, not belt-and-braces**, for the same reason:
     * `_state.update` is not a suspension point, so a cancelled job can still reach it after
     * [beginGame] has installed the next game's state, and a stale clue would be delivered to a
     * player in a different country.
     */
    private suspend fun pregenerateTownClues(
        opener: OpenerInfo,
        chain: List<Rung>,
        into: GameRecordBuilder?,
    ) {
        // S99 — every serving rung, coarsest first, rather than only the deepest one. `indexOfLast`
        // was correct while TOWN was the only rung with `servesClues`; now it would silently skip the
        // country's clues, which is the whole point of the session.
        //
        // **Coarsest first is deliberate.** The country rung is where the player starts, so its clue
        // is the one wanted soonest; generating the town's first would leave the opening minutes
        // waiting on material for a rung most games take several guesses to reach.
        // S100 — the upper rungs' articles first, so a pool built below has something in it. It is
        // HTTP against a long-TTL shared cache, not a generation, so it does not delay the first clue
        // in the way an extra decode would.
        ensureRungMaterial(opener, chain)
        chain.forEachIndexed { rungIndex, rung ->
            if (!rung.servesClues) return@forEachIndexed
            if (!currentCoroutineContext().isActive) return
            // S99 — the identity guard aborts the WHOLE prefetch, not just the rung it noticed on.
            // The extraction below turned S98's `return` into a return from one rung, which would have
            // let the loop carry on generating for a game that had already been replaced — the exact
            // record-corruption class the guard's own doc calls "required, not belt-and-braces".
            if (!pregenerateRungClues(opener, chain, rungIndex, rung, into)) return
        }
    }

    /**
     * S99 — one serving rung's slices, pre-generated into the queue. Extracted from the loop above.
     *
     * Returns **false when this game is no longer the current one**, which the caller must treat as
     * "stop the whole prefetch" rather than "skip this rung".
     */
    private suspend fun pregenerateRungClues(
        opener: OpenerInfo,
        chain: List<Rung>,
        rungIndex: Int,
        rung: Rung,
        into: GameRecordBuilder?,
    ): Boolean {
        val pools = cluePoolsFor(rung, opener, alreadyNamed = opener.text)
        Log.i(
            TAG,
            "Pre-generating ${rung.kind} clues for ${opener.anchorLabel} — " +
                pools.joinToString(" | ") { p -> p.joinToString(" + ") { it.name }.ifEmpty { "—" } },
        )
        for (pool in pools) {
            if (!currentCoroutineContext().isActive) return false
            if (pool.isEmpty()) {
                recordClueFailure(rung, POOL_EMPTY, into = into)
                continue
            }
            val clue = generateRungClue(opener, chain, rungIndex, rung, pool, into = into) ?: continue
            if (_state.value.opener !== opener) return false
            _state.update { it.copy(queuedClues = it.queuedClues + clue) }
        }
        // ── S108 — THE UNIT IMAGE GOES ON THE QUEUE LAST, AND THAT IS THE PLACEMENT RULE ─────────
        //
        // The queue is a per-rung FIFO ([GameState.queuedClueHere]), so pushing the image after the
        // text clues **is** "text first, image last" — no new ordering machinery, and the rule is
        // visible in one line rather than spread across a policy object.
        //
        // Two shapes at once, and they are the two the plan recommends
        // ([`image-channel`](../../../../../../../docs/plans/image-channel.md)'s three, minus the one
        // it calls weakest):
        //
        //  - **the degrade path.** A rung under `MIN_RUNG_SOURCE_CHARS` queues NO text clue, so the
        //    image is the rung's first and only clue. It fills total silence and competes with
        //    nothing — the plan's "recommended first cut";
        //  - **by guess index.** Where the article did clear, the image is the SECOND clue at the
        //    rung, which matches the high-resolution argument (late, not first).
        //
        // **And the second clue at an upper rung is an empty slot today**, which is what makes this
        // cost nothing: [buildUpperRungCluePool] returns one pool and then refuses to regenerate
        // (`alreadyServed`), so a rung with three guesses in it serves ONE clue and is silent for the
        // other two misses. The image is not displacing a text clue; it is occupying a slot that has
        // been empty since S99. The third shape — displacing a working text clue by seed — is the one
        // the plan calls weakest, and nothing here does it.
        val image = _state.value.rungImage[rung.kind]
        if (image != null) {
            if (_state.value.opener !== opener) return false
            _state.update { it.copy(queuedClues = it.queuedClues + unitImageClue(rung.kind, image)) }
        }
        // S99 — this rung is done, whether it produced anything or not. [awaitQueuedClue] needs the
        // "produced nothing" case most: without it a player at a rung with an empty pool waits for the
        // entire prefetch before being told there is no clue.
        if (_state.value.opener !== opener) return false
        _state.update { it.copy(cluePrefetchDone = it.cluePrefetchDone + rung.kind) }
        return true
    }

    /**
     * S99 — the pool for [rung], which is a different shape at each altitude and must be, because the
     * material is different in kind: the town deals from a menu we fetched, the country narrates a
     * typed field we already had. [alreadyNamed] only bites on the town's deal — the country's one
     * item is not something the opener could have "named", since the opener's own rail forbids it.
     */
    /**
     * S99 — **could [rung] produce a clue at all**, asked before the typing bubble goes up.
     *
     * Deliberately not "is the pool non-empty right now". The TOWN rung answers `true` unconditionally
     * because its material depends on what has already been named, and re-dealing here to test
     * emptiness would race the queue: a slice that is empty on a re-deal can still have a perfectly
     * good clue sitting queued from the pre-generation, and skipping it would throw that away. The
     * town's genuine exhaustion is the degrade path's job, and it is measured there ([POOL_EMPTY]).
     *
     * COUNTRY is the one whose answer is a pure function of context, and it is the one that needed
     * asking.
     */
    private fun rungHasMaterial(rung: Rung, opener: OpenerInfo): Boolean = when (rung.kind) {
        // S100 — **"looked up and empty" is false; "not looked up yet" is TRUE.** They are different
        // states ([GameState.rungMaterial]) and collapsing them fails in both directions: read as
        // "empty" a rung whose fetch is still in flight goes permanently silent, and read as "has
        // material" a rung that was looked up and found nothing holds Commit for ~45 s to serve
        // nothing — the S99 finding that put this test here in the first place.
        RungKind.COUNTRY, RungKind.REGION -> {
            val s = _state.value
            // S108 — BOTH lookups have to have happened. They are written in one `_state.update`, so
            // this can only be half-true in the window before [ensureRungMaterial] reaches this rung
            // — but reading one key and not the other is how a rung whose article is absent and whose
            // FLAG is not gets silenced for the flag it was about to be handed.
            if (!s.rungMaterial.containsKey(rung.kind) || !s.rungImage.containsKey(rung.kind)) {
                true
            } else {
                // Same `alreadyServed` test as [cluePoolsFor], so a SECOND miss at an upper rung bails
                // here rather than raising the typing bubble and then finding an empty pool.
                cluePoolsFor(rung, opener, alreadyNamed = "").any { it.isNotEmpty() } ||
                    (s.rungImage[rung.kind] != null && !unitImageServedAt(rung.kind))
            }
        }
        RungKind.TOWN -> true
    }

    private fun cluePoolsFor(
        rung: Rung,
        opener: OpenerInfo,
        alreadyNamed: String,
    ): List<List<ClueItem>> = when (rung.kind) {
        RungKind.COUNTRY, RungKind.REGION -> buildUpperRungCluePool(
            _state.value.rungMaterial[rung.kind],
            // S108 — **a TEXT clue at this rung**, not any clue. The question the flag answers is
            // "has this rung already spent its 900 characters of article", and an image spends none
            // of them; without the `text != null` the unit image would close the text channel behind
            // it on any rung it happened to reach first.
            alreadyServed = _state.value.revealedClues.any { it.rung == rung.kind && it.text != null },
        )
        RungKind.TOWN -> dealTownCluePools(
            reservedPins = opener.cluePins,
            fedPins = opener.nearPins,
            menu = opener.pickedItems,
            alreadyNamed = alreadyNamed,
            // S106 — the same set the output scan is built from, read at this rung's own index, so
            // the selection and the scan cannot disagree about what counts as the answer.
            answerNames = _state.value.chain.let { chain ->
                forbiddenAtOrBelow(
                    chain,
                    rungIndex = chain.indexOfFirst { it.kind == rung.kind }.coerceAtLeast(0),
                    ctx = opener.placeContext,
                )
            },
            alreadySpent = _state.value.revealedClues
                .filter { it.rung == RungKind.TOWN }
                .flatMap { it.gen?.fedItems.orEmpty() }
                .map { it.lowercase() }
                .toSet(),
        )
    }

    /**
     * S100 — **fetch each upper rung's material once per game**, before anything asks for its pool.
     *
     * Off the guess path by construction: it hangs off [prefetchClues], which starts the moment the
     * opener lands, and the articles are cached with a long TTL and **shared across games** — every
     * game in the USA wants the same *United States of America* article, and 43 of 80 recorded games
     * are `COUNTRY→TOWN`, so the hit rate rises with how much the bench is used.
     *
     * A rung is written into the map **whether or not it produced anything**, because the absent key
     * and the null value are what tell [rungHasMaterial] to wait or to stay silent.
     *
     * The forbidden set is computed here, at this rung's own index, so the prose is stripped of
     * exactly what a clue served there may not say — the same rail, applied to our own input rather
     * than only to the model's output ([[feedback-answer-leak-definition]]).
     */
    private suspend fun ensureRungMaterial(opener: OpenerInfo, chain: List<Rung>) {
        chain.forEachIndexed { rungIndex, rung ->
            if (rung.kind == RungKind.TOWN || !rung.servesClues) return@forEachIndexed
            if (_state.value.rungMaterial.containsKey(rung.kind)) return@forEachIndexed
            if (!currentCoroutineContext().isActive) return
            // A null fetcher — every test and fixture path — writes the key with a null value rather
            // than skipping the rung. Skipping would leave the key ABSENT, which [rungHasMaterial]
            // reads as "not looked up yet, wait", and the rung would raise the typing bubble on every
            // miss for a clue that is never coming. Absent means unknown; present-and-null means
            // silent, and only one of those is true here.
            val material = try {
                // S101 — the town's title seeds the rotation, so two games in one country get
                // different slices (they are always different towns) and a replay of one anchor
                // reproduces. S108 — built by [requestFor], shared with the unit-image fetch.
                upperRungMaterial?.invoke(requestFor(opener, chain, rungIndex, rung))
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                Log.w(TAG, "Upper-rung fetch failed at ${rung.kind} for ${opener.anchorLabel}", t); null
            }
            // S108 — the unit image, on the same absent-vs-null contract. Where the article cleared
            // the floor it is already in hand and costs nothing; where it did not, this is the
            // arrow-only rung and the fetch is the only reason the rung will say anything at all, so
            // it is worth its own resolve.
            // **"Read and found nothing" is not "the read failed"**, and [UpperRungMaterial.qid] is
            // on the record to tell them apart. A material with a qid and no image is definitive —
            // the entity was read and this unit has no P41/P94/P237 — so a second resolve could only
            // spend a round trip to arrive back at null. A material with NO qid means the sitelink or
            // the entity read fell over, which is transient, and is worth one retry through the
            // fallback. Same null-vs-unknown distinction the whole rungMaterial map turns on.
            val needsResolve = material == null || material.qid == null
            val image = material?.image ?: try {
                if (needsResolve) unitImageFor?.invoke(requestFor(opener, chain, rungIndex, rung)) else null
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                Log.w(TAG, "Unit-image fetch failed at ${rung.kind} for ${opener.anchorLabel}", t); null
            }
            // The identity guard the prefetch uses everywhere: a fetch can outlive its game, and
            // writing another game's article into this state would feed a clue about the wrong place.
            if (_state.value.opener !== opener) return
            _state.update {
                it.copy(
                    rungMaterial = it.rungMaterial + (rung.kind to material),
                    rungImage = it.rungImage + (rung.kind to image),
                )
            }
            if (image != null) {
                Log.i(
                    TAG,
                    "Unit image at ${rung.kind} '${rung.name}' for ${opener.anchorLabel}: " +
                        "${image.property} ${image.file} (${image.qid}, ${image.candidates} candidate(s), " +
                        (if (material == null) "the arrow-only rung" else "beside the text clue") + ")",
                )
            }
        }
    }

    /**
     * S108 — one rung's [UpperRungRequest], extracted so the material fetch and the unit-image fetch
     * cannot drift apart. They resolve the same unit through the same title candidates, and building
     * that request twice by hand is how one of them ends up walking a different `IsPartOf` chain.
     */
    private fun requestFor(
        opener: OpenerInfo,
        chain: List<Rung>,
        rungIndex: Int,
        rung: Rung,
    ) = UpperRungRequest(
        tier = if (rung.kind == RungKind.REGION) RungTier.REGION else RungTier.COUNTRY,
        unitName = rung.name,
        countryName = chain.firstOrNull { it.kind == RungKind.COUNTRY }?.name,
        townTitle = opener.articleTitle,
        // S122 — the mask arm hands the rung's article over whole. `forbiddenAtOrBelow` is what
        // produced *"Aboriginal people have been living in for at least 65,000 years"*; under the
        // mask the sentence survives and the term is covered on screen instead.
        forbidden = if (armRails.maskAnswerTerms) {
            emptyList()
        } else {
            forbiddenAtOrBelow(chain, rungIndex, opener.placeContext)
        },
        rotationSeed = rotationSeedFor(opener.articleTitle.orEmpty()),
        sectionSeam = armRails.sectionSeam,
    )

    /** S108 — has this rung already shown its unit image? Keyed on the provenance, not on `image`. */
    private fun unitImageServedAt(kind: RungKind): Boolean =
        _state.value.revealedClues.any { it.rung == kind && it.unitImage != null }

    /**
     * S108 — one unit image as a servable clue.
     *
     * It reuses [RevealedClue.image] and therefore the whole S62 photo path — the projection, the
     * bubble, the frame, the Coil failure placeholder — so nothing new renders and the channel
     * cannot introduce a layout bug. [RevealedClue.gen] stays **null**, which is the honest value: a
     * fetched image has no generation, no attempts, no duration, no fed slice and nothing for the
     * leak scan to read.
     *
     * **The attribution line is deliberately NOT the filename.** `Flag of Iowa.svg` names the region
     * rung's own answer, and while nothing renders [PostcardImage.attribution] today (S102 removed
     * it from the play surface), a field that would leak *if* something rendered it is a rail waiting
     * to fail on the shipping path (S102). The filename lives on [RevealedClue.unitImage] instead,
     * which only the record reads.
     */
    private fun unitImageClue(kind: RungKind, image: UnitImage) = RevealedClue(
        rung = kind,
        // S126 — **the BLURRED url, so the flag arrives covered** (user, playtest). This served
        // `image.url` — the sharp one — while the item channel two hundred lines up already served
        // `blurUrl` and sharpened on a tap. Same surface, same bubble, two behaviours, and the flag
        // was the one that needed it more: it is the highest-resolution clue the game owns, and
        // handing it unbidden is the half of *derive, don't hand* about WHERE a clue fires.
        // The sharp bytes ride on [UnitImage.url] and are not fetched until the player asks.
        image = PostcardImage(image.blurUrl, "via Wikimedia Commons"),
        unitImage = image,
    )

    /**
     * S97 — generate one clue for [rung], or null if none could be served.
     *
     * **The shape is the sanctioned one: generate one, test it, retry once on a hard failure**
     * ([CLUE_GENERATIONS_MAX]). Two tests, and they are different kinds of thing, so they fail
     * differently:
     *
     *  - **the leak is a RULE**, the game's one hard invariant
     *    ([[feedback-answer-leak-definition]]), scoped to the names at or below this rung
     *    ([forbiddenAtOrBelow]) with every handed name stripped first — so naming a listing that
     *    happens to embed the town still clears, exactly as it does for the opener. A clue that
     *    bare-names the town at the town rung hands over the answer and ends the game with no play,
     *    so a leaking candidate is **refused**, and if both attempts leak nothing is served. That is
     *    the verdict surface's rule; unlike the verdict there is no deterministic fallback line, and
     *    a silent rung is the better failure.
     *  - **naming nothing is a VIABILITY failure** ([MIN_CLUE_NAMED]), so it retries once and then
     *    keeps the first non-leaking attempt. Same rule as the opener's gate, for the same reason:
     *    a gate that discarded both would be choosing between candidates, which is a ranking.
     *
     * The clue goes through [stripMarkdownEmphasis] and [trimToLastSentence] like the opener does —
     * S94 measured the trim fixing a truncated tail 81/81, and a clue capped at
     * `BonsaiNarrator.CLUE_MAX_TOKENS` can hit the wall the same way a 400-token opener can.
     */
    private suspend fun generateRungClue(
        opener: OpenerInfo,
        chain: List<Rung>,
        rungIndex: Int,
        rung: Rung,
        // S98 — the pool is DEALT by the caller, not derived here. See [dealTownCluePools]: within a
        // set of clues generated together, an item is spent once by construction, because a clue can
        // spend an item by describing it and a name-keyed subtraction cannot see that.
        pool: List<ClueItem>,
        // S98 — the record builder this generation belongs to, captured by the caller. The prefetch
        // can outlive its game; writing through `record` would append to the next game's record.
        into: GameRecordBuilder?,
        pregenerated: Boolean = true,
    ): RevealedClue? {
        // S157 — from the arm, so the clue screen varies this and nothing else. V1 on every other arm.
        val sys = armRails.clueRail.system
        // S99 — the task AND the heading come from the rung; the system prompt does not, because S76
        // measured one grounding rail working at all three altitudes and giving each rung its own
        // would be two unmeasured deltas where the read can only attribute one.
        // S100 — and so does the message SHAPE ([clueUserMessageFor]): bullets at the town, prose above.
        val userMsg = clueUserMessageFor(rung.kind, pool)
        // S101 — the rotation's own two facts, read off the material rather than threaded through the
        // pool: a [ClueItem] is shared with the town rung, where a lead section means nothing. Null
        // above means "this rung does not rotate", which is what a null on the record has to mean too.
        val rotation = _state.value.rungMaterial[rung.kind]
        // S102 — the chain's terms UNION the rung's own typed ones (its capital, and an unshared
        // currency with its symbol and ISO code). `forbiddenAtOrBelow` is built from the chain, so it
        // is structurally blind to anything that resolves the unit without being one of its parents —
        // the S102 batch printed *Honolulu* at the Hawaii region rung and a price list in *Ft* at
        // Hungary's, and the rail called both clean. The fetch already excised them from the input;
        // this is the same terms reaching the OUTPUT scan, so the two halves police one set.
        val forbidden = (forbiddenAtOrBelow(chain, rungIndex, opener.placeContext) +
            rotation?.typedForbidden.orEmpty()).distinct()
        val handed = pool.map { it.name }
        // ── S99 — an UPPER rung does NOT scrub its handed name, and the reason is Malaysia ─────────
        //
        // [detectLeak] strips handed names from the text before scanning, as raw substrings, so a
        // listing whose own name embeds the town is a clue rather than a leak (S86's rule). At the
        // town rung the handed names are venues, unrelated to the forbidden terms. Above it the handed
        // name is not a venue at all: at S99 it was the language, and a language can be a substring of
        // its own country — Malaysia's first P37 claim is **"Malay"**, so scrubbing it turned
        // *"Malaysia"* into *" sia"* and the country-name check found nothing. *"Malaysian"* died the
        // same way. **S100 makes the case starker rather than removing it**: the handed name is now
        // the SOURCE ARTICLE's title, which at these altitudes is literally the answer — scrubbing
        // *"Germany"* out of a clue before scanning it for *"Germany"* would disable the rail
        // completely, on the rung it was extended for.
        val scrubNames = if (rung.kind == RungKind.TOWN) handed else emptyList()
        // ── S100 — THE GROUNDING GATE IS A TOWN-RUNG GATE ─────────────────────────────────────────
        //
        // [MIN_CLUE_NAMED] asks *did the clue name something it was fed*, and S99 measured that
        // question going wrong at the country rung in the one way that matters: St. Christoph's clue
        // **used** German — *"Guten Morgen"* — without ever writing the word, scored `named = 0`, and
        // the retry fired on the best clue in the batch. Naming and grounding point in opposite
        // directions there, and systematically: at an altitude where naming the unit is **forbidden**,
        // demonstrating the material is more natural than naming it.
        //
        // S100 makes that structural rather than a near-miss. The upper rungs are fed a 900-character
        // prose slice whose only "name" is the source article — the answer — so a naming count could
        // only ever reward a leak. So the gate is scoped to the rung that has nameable items, and
        // above it `named` is **not computed at all** rather than computed and ignored: a number on
        // disk that means something different per rung is how a read divides by the wrong denominator.
        //
        // What still guards these rungs is the leak rail, which is the hard invariant, plus the
        // article floor upstream ([uk.co.zlurgg.harness.MIN_RUNG_SOURCE_CHARS]) — a rung with nothing
        // to say stays silent rather than generating mush to be gated afterwards. The *"is it generic
        // scene-setting"* question is the human read's, and this session pre-registers it as such.
        val gateOnNaming = rung.kind == RungKind.TOWN
        // S157 — **a seeded arm seeds its clues too.** Until now only the opener did, so every clue on a
        // `seeded-*` arm was an independent draw and no clue A/B was paired on the seed — an unseeded arm
        // cannot answer a prompt question at all (S113 run 5). Keyed on what the clue is ABOUT (anchor,
        // rung, handed items), so arms holding the same opener get the same seed per clue, and two TOWN
        // clues in one game get different ones. Off arms keep the random base every prior number used.
        val seedBase = if (armRails.deterministicSeed) {
            stableSeedFor("${opener.anchorLabel}|clue|${rung.kind}|${handed.joinToString("|")}")
        } else {
            Random.nextInt(0, 900_000)
        }
        val started = TimeSource.Monotonic.markNow()
        var attempts = 0
        var fallback: RevealedClue? = null
        // The fallback's own named set, kept beside it for the same reason the candidate's is: the
        // image is keyed on the attempt that was KEPT, and re-deriving it after the loop would run
        // the string test against whichever attempt happened to be last.
        var fallbackNamed: List<ClueItem> = emptyList()
        // ── S127 — WHAT EACH ATTEMPT DID, ONE ENTRY PER ATTEMPT, IN ORDER ────────────────────────
        //
        // This was `var lastLeaked: List<String>`, and it was wrong in both directions at once. It
        // was assigned only on a NON-BLANK attempt, so the drop row's reason came out as:
        //
        //  - *"every attempt came back blank"* whenever it stayed empty — which is not a measured
        //    reason at all, it is the `else` of *did anything leak*. A guardrail refusal, a
        //    context-window error and an empty completion were **one row on disk**, and 36 of 898
        //    Apple TOWN clues dropped into it with no cause recoverable (S126).
        //  - *"every attempt leaked"* whenever a leak was followed by a blank — attributing the
        //    drop to a term the last attempt never produced, and erasing the blank entirely.
        //
        // A single summary variable cannot describe a mixed pair. This can, and both the note and
        // the recorded terms are derived from it ([clueDropReason], [clueLeakedTerms]) rather than
        // from whichever attempt happened to write last.
        val outcomes = mutableListOf<ClueAttempt>()
        // S112 — the clue's second generation is the third retry the Apple arm measured inert: it
        // varies the seed and nothing else (`seedBase + n`, same `sys`, same `userMsg`), and a
        // seedless greedy backend returns the same bytes for it.
        val clueGenerations = if (armRails.retries) CLUE_GENERATIONS_MAX else 1
        for (n in 0 until clueGenerations) {
            attempts++
            val raw = try {
                narrator.clue(sys, userMsg, seed = seedBase + n).text
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                Log.w(TAG, "Clue attempt $n failed at ${rung.kind} for ${opener.anchorLabel}", t)
                outcomes += ClueAttempt(ClueAttemptOutcome.THREW, throwableDetail(t))
                null
            }
            // Its own statement rather than an elvis on the `try`: with a bare `null` as the catch
            // block's last expression, `?: continue` reads as though it might belong to the catch.
            // Both parses behave identically here, which is exactly why it should not be left to one.
            if (raw == null) continue
            // S127 — the two blank states, told apart. **The model returning nothing and our own
            // normaliser erasing what it returned are different failures with different owners**,
            // and the single `?.takeIf { it.isNotBlank() }` that used to stand here folded them
            // together with the throw above. A completion with no sentence end in it is a decoder or
            // a cap problem; an empty completion is the model declining to write.
            if (raw.isBlank()) {
                Log.w(TAG, "Clue attempt $n at ${rung.kind} for ${opener.anchorLabel}: returned empty")
                outcomes += ClueAttempt(ClueAttemptOutcome.RETURNED_EMPTY)
                continue
            }
            val text = trimToLastSentence(stripMarkdownEmphasis(raw))
            if (text.isBlank()) {
                Log.w(
                    TAG,
                    "Clue attempt $n at ${rung.kind} for ${opener.anchorLabel}: " +
                        "${raw.length} chars normalised away to nothing",
                )
                outcomes += ClueAttempt(ClueAttemptOutcome.BLANK_AFTER_TRIM, "${raw.length} chars in")
                continue
            }
            val leaked = detectLeak(text, forbidden, scrubNames)
            // S109 — **WHICH items were named, not just how many.** `namedInOpener` has run here
            // since S100 for the grounding gate and thrown the identities away; keeping them is the
            // whole of the town image's keying (see [withItemImage]). The gate's own number is this
            // list's size, so the two cannot disagree about what "named" means.
            val namedItems = if (gateOnNaming) pool.filter { namedInOpener(it.name, text) } else emptyList()
            val named = if (gateOnNaming) namedItems.size else null
            val words = text.split(Regex("\\s+")).count { it.isNotBlank() }
            Log.i(
                TAG,
                "Clue attempt $n at ${rung.kind} for ${opener.anchorLabel}: " +
                    "named=${named?.let { "$it/${pool.size}" } ?: "n/a"} words=$words " +
                    "leaked=${leaked.ifEmpty { "none" }} fed=${handed.joinToString(" · ")}",
            )
            val candidate = RevealedClue(
                rung = rung.kind,
                text = text,
                gen = ClueGeneration(
                    fedItems = handed,
                    fedSlice = userMsg,
                    leadSection = rotation?.leadSection,
                    sliceWindow = rotation?.sliceWindow,
                    // S103 — the typed half of `forbidden`, written down rather than only used. The
                    // union above is not recoverable from the chain, so without this the widening's
                    // firing is invisible on disk; null at TOWN, where there is no rung material.
                    typedForbidden = rotation?.typedForbidden,
                    leaked = leaked,
                    named = named,
                    attempts = attempts,
                    durationMs = started.elapsedNow().inWholeMilliseconds,
                    pregenerated = pregenerated,
                ),
            )
            if (leaked.isEmpty() && (named == null || named >= MIN_CLUE_NAMED)) {
                outcomes += ClueAttempt(ClueAttemptOutcome.SERVED)
                return withItemImage(
                    candidate.copy(gen = candidate.gen?.copy(attemptOutcomes = outcomes.toList())),
                    pool,
                    namedItems,
                )
            }
            // S127 — LEAKED outranks NAMED_NOTHING, matching the gate and the log line below: an
            // attempt that did both is refused for the leak, which is the hard invariant, and
            // recording it as the softer failure would hide a leak on a row that had one.
            outcomes += if (leaked.isNotEmpty()) {
                ClueAttempt(ClueAttemptOutcome.LEAKED, terms = leaked)
            } else {
                ClueAttempt(ClueAttemptOutcome.NAMED_NOTHING, "$named/${pool.size}")
            }
            if (leaked.isEmpty() && fallback == null) {
                fallback = candidate
                fallbackNamed = namedItems
            }
            Log.i(
                TAG,
                "Clue gate FIRED at ${rung.kind} for ${opener.anchorLabel} " +
                    (if (leaked.isNotEmpty()) "(leaked ${leaked.joinToString()})" else "(named nothing)") +
                    (if (n < clueGenerations - 1) " — retrying once" else " — no attempt left"),
            )
        }
        if (fallback == null) {
            val why = clueDropReason(outcomes)
            Log.w(TAG, "No usable clue at ${rung.kind} for ${opener.anchorLabel} — $why")
            recordClueFailure(
                rung, why, fedItems = handed, fedSlice = userMsg,
                leadSection = rotation?.leadSection, sliceWindow = rotation?.sliceWindow,
                typedForbidden = rotation?.typedForbidden,
                leaked = clueLeakedTerms(outcomes), into = into, pregenerated = pregenerated,
                attemptOutcomes = outcomes.toList(),
            )
            return null
        }
        // The kept candidate was scored on the attempt that produced it; the COST is the whole cycle.
        return withItemImage(
            fallback.copy(
                gen = fallback.gen?.copy(
                    attempts = attempts,
                    // S127 — the WHOLE loop's history, not the kept attempt's. The fallback is by
                    // definition the attempt that failed the softer gate, so what the other attempt
                    // did is the only thing that says why this one was kept.
                    attemptOutcomes = outcomes.toList(),
                    durationMs = started.elapsedNow().inWholeMilliseconds,
                ),
            ),
            pool,
            fallbackNamed,
        )
    }

    /**
     * S109 — **the town clue's own picture: the fed item it named, or the item it was fed.**
     *
     * Called at both of [generateRungClue]'s exits rather than once at the end, because the two are
     * genuinely different clues — the gated winner and the kept fallback — and each must be keyed on
     * the attempt that produced IT. One function, two call sites: the thing to avoid is two matching
     * RULES (S81/S101/S102), not two callers of one.
     *
     * ## The rule, and the 5% it costs to buy zero mismatches
     *
     * *"The named item's image; if the clue named nothing, the fed item's."* Measured over 266
     * recorded town clues (`tools/probe_town_image_supply.py`):
     *
     * | key | coverage | true mismatches |
     * |---|---|---|
     * | the item the clue was FED | 65% | **15** |
     * | the item the clue NAMED | 50% | 0 |
     * | **NAMED, else fed-when-it-named-nothing** | **59%** | **0** |
     *
     * The middle row's 15-point gap is two different things and only one is a defect. **5% named the
     * OTHER fed item**, and that is the true mismatch: when a clue named something, only what it
     * named is eligible here, so a photograph of the item it passed over can never be served.
     *
     * ## …and the other half of that gap needed a batch to get right (S109)
     *
     * The rule shipped admitting the [namedItems]-empty case at **any pool size**, on the plan's
     * argument that *"there is no other item it wrote about instead, so no mismatch is possible"*.
     * **That sentence is true only when there is no other item**, and the first batch found both
     * halves of the difference in three rows:
     *
     *  - **Erice** was fed a salt-pan reserve and a winery, wrote *"salt pans lined with ancient
     *    windmills"* without printing the reserve's name, and got the reserve's photograph. The
     *    designed case, working — S99's *"Guten Morgen"* class one altitude down.
     *  - **Figueres** was fed a basilica and a typewriter museum, wrote about *"the museum"*, and was
     *    served **the basilica**. **Oakland** was fed San Francisco Bay and a redwood park, wrote
     *    about *"the trail … redwood trees"*, and was served **the bay**.
     *
     * The mechanism is that the clue names its subject with a **common noun**, so [namedInOpener]
     * scores 0 and the rule reads that as *"it wrote about nothing in particular"* when it means
     * *"it wrote about one of these without using its name"*. **Case C arriving through case B's
     * door**, on the one rule chosen to close it — a check keyed on a string test inherits the string
     * test's blindness.
     *
     * ⇒ **the unnamed case is served only when the pool held ONE item**, where the plan's own
     * argument is literally true. Measured over 268 served town clues: 64 named nothing and **33 of
     * them (52%) were fed exactly one item**, so this keeps about half of that branch. It is not a
     * tuning change — it makes the code match the argument written to justify it, the same shape as
     * S108 swapping P237 for a property that can actually fire.
     *
     * Nothing is served in the excluded case — there is no fallback to the town's lead photo, which
     * is already in the opener and is not a clue the second time.
     *
     * ## What it costs, and where
     *
     * One `wbgetentities` read per candidate, and the common case is one. On the pre-generation path
     * that is free — it happens while the player reads the opener. On the **inline degrade** it sits
     * behind a held Commit button, where it adds a round trip to a path that has just spent ~40 s on
     * a generation; that is a ~1% addition to a wait the player is already in, and the alternative —
     * skipping the picture on the degrade only — would make the channel's supply depend on which
     * path served the clue, which is a denominator moving silently (S98).
     *
     * Above the town rung this is a no-op: [namedItems] is empty there **by design** (the gate is a
     * town-rung gate, S100) and no upper-rung [ClueItem] carries a QID, so the `qid == null` skip
     * would empty the loop anyway. The explicit rung test is there so that stays true on purpose
     * rather than by two accidents lining up.
     */
    private suspend fun withItemImage(
        clue: RevealedClue,
        pool: List<ClueItem>,
        namedItems: List<ClueItem>,
    ): RevealedClue {
        if (clue.rung != RungKind.TOWN) return clue
        val fetch = itemImageFor ?: return clue
        val eligible = when {
            // Case A/C: it named something ⇒ only what it named is eligible.
            namedItems.isNotEmpty() -> namedItems
            // Case B: it named nothing, and there was only one thing it could have been about. This
            // is the ONLY shape in which "no mismatch is possible" is a fact rather than a hope.
            pool.size == 1 -> pool
            // It named nothing and was dealt several. The batch says this is where the wrong
            // photograph comes from, so the rung serves its words alone.
            else -> return clue
        }
        for (item in eligible) {
            if (item.qid == null) continue
            val image = try {
                fetch(item, namedItems.isNotEmpty())
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                Log.w(TAG, "Item-image fetch failed for ${item.name} (${item.qid})", t); null
            } ?: continue
            Log.i(
                TAG,
                "Town image: ${image.file} for '${image.item}' (${image.qid}, ${image.source}, " +
                    "${if (image.named) "NAMED" else "fed, named nothing"}, ${image.candidates} candidate(s))",
            )
            // [RevealedClue.image] carries the BLURRED url — the bubble shows that until the player
            // taps, and the sharp bytes ride on [ItemImage.url] and are not fetched before then.
            return clue.copy(
                image = PostcardImage(image.blurUrl, "via Wikimedia Commons"),
                itemImage = image,
            )
        }
        return clue
    }

    /**
     * S97 — a clue that was attempted and not delivered, written down rather than only logged.
     *
     * A surface that silently serves nothing is indistinguishable on disk from one that was never
     * asked, which is precisely the reading failure S96b found in the batch reader. `served = false`
     * makes the difference a fact a batch reports.
     */
    private fun recordClueFailure(
        rung: Rung,
        why: String,
        // S97 read — a drop row that carried neither the pool nor the leaked terms could not say WHY
        // the rung went silent. Washington, D.C./National Mall dropped its only clue and the record
        // said "every attempt leaked", with no way to tell whether the term was `Washington` (a
        // structural refusal, since the town IS Washington) or something incidental. Same discipline
        // as [ClueRevealRecord.text] itself: the states have to be distinguishable on disk.
        fedItems: List<String> = emptyList(),
        // S101 — and the same argument one step further: a drop row that carries the pool's NAMES can
        // say which term refused it, but not whether the slice it was refusing was even the right
        // slice. With the rotation live, "this rung dropped" and "this rung dropped on THIS slice" are
        // different facts, and only the second one is actionable.
        fedSlice: String? = null,
        leadSection: String? = null,
        sliceWindow: Int? = null,
        // S103 — a DROP row needs it for the same reason a served one does, and more sharply: a rung
        // that refused every attempt is exactly where the question "which forbidden term refused it"
        // is asked, and a term the chain never held cannot be looked up from the chain.
        typedForbidden: List<String>? = null,
        leaked: List<String> = emptyList(),
        // S127 — what each attempt did; see [ClueRevealRecord.attemptOutcomes]. Defaults to null
        // rather than to an empty list, because the two `pool empty` callers never reach the
        // generation loop and have no attempt to describe — and "did not run" and "ran and did
        // nothing" are the null-vs-empty distinction this record already draws three times.
        attemptOutcomes: List<ClueAttempt>? = null,
        // S98 — the builder this failure belongs to, captured by the caller; see [pregenerateTownClues].
        into: GameRecordBuilder?,
        pregenerated: Boolean = true,
    ) {
        into?.clueReveals?.add(
            ClueRevealRecord(
                rung = rung.kind.name,
                revealedIso = isoNow(),
                anchorLeak = false,
                served = false,
                fedItems = fedItems,
                fedSlice = fedSlice,
                leadSection = leadSection,
                sliceWindow = sliceWindow,
                typedForbidden = typedForbidden,
                leaked = leaked,
                pregenerated = pregenerated,
                note = why,
                attemptOutcomes = attemptOutcomes,
            ),
        )
    }

    // S63/S64 — Pip voices a warmer/colder nudge for a WRONG-country miss. The model is handed the computed
    // warmth band only (never the km or coords — [[e2b-voice-not-referee]]); it improvises the wording.
    // S64: the exact km IS appended here — deterministically, by us, not model-derived. This is the
    // country-FINDING phase (a wrong-country miss = still hunting the country), where km can't be exploited
    // (3 guesses, no arrow, global scale) but rescues the "Spanish → which continent" disambiguation the
    // coarse far-end bands throw away (Mexico read: Italy 10,237 km and Argentina 7,017 km both read
    // FROZEN). km is REMOVED only once you win, when the arrow takes over and km would let you triangulate
    // the town (the S63 exploit). Falls back to the band string on any failure so the game never blocks.
    // Behind generateMutex → queues safely behind any in-flight prefetch.
    //
    // S82 — the SYSTEM prompt is Bonsai's v6, not the E2B persona. This was the last E2B prompt on the
    // game path: S80 swapped the model and S81 converted the opener's pipeline, and both were quietly
    // assumed to cover the game. The verdict was tuned on Bonsai in S77 and never ported, so every
    // played verdict since has run the v1 baseline that arc was measured against
    // ([[feedback-port-every-surface]]). See [BonsaiPrompts.VERDICT_SYSTEM_V6] for the four edits.
    //
    // S82 — and it is BEST-OF-[VERDICT_ATTEMPTS] with a picker, which the app never had. The host
    // harness reads this surface at best-of-5 and chooses; the app took ONE unfiltered sample, so
    // every played verdict was systematically worse than the read that adopted v6 — for reasons that
    // have nothing to do with the model or the prompt. That was not a decision anyone made: it sat
    // next to `ITINERARY_ATTEMPTS = 2` (which IS a reasoned S81 latency call) and inherited its
    // framing. Same error class as `DEFAULT_MAX_MENU_LINES` — a leftover that reads as a decision
    // because it is adjacent to one. Aligning it is a PORT, not tuning: leaving it would confound
    // the S83 read and invite re-deriving verdict behaviour the harness already established.
    private suspend fun voiceMiss(
        result: GuessResult,
        opener: OpenerInfo,
        rung: RungKind?,
        lastGuess: Boolean = false,
    ): String {
        // ── S125 — **THE LAST GUESS IS NOT ASKED OF THE MODEL AT ALL** ──────────────────────────
        //
        // S124 hoisted `spentAfter` so the verdict would KNOW it was the last one, and told the model
        // so. That was necessary and it was not sufficient: a playtest still ended on *"Well, you were
        // close, but not quite there"* at **857 km**, after *"I've been trying to keep my distance
        // from you… I'm sure you'll find me eventually"* — Pip actively hiding, which the conceit
        // forbids outright, and an invitation to a guess that can never happen.
        //
        // The message that ENDS THE GAME has one job and it is a statement of fact, not a piece of
        // voice. Every other terminal surface here is already deterministic and reads correctly for
        // exactly that reason — [buildWinMessage] and [buildAdvanceMessage] were the two lines the
        // same playtest had no complaint about. Asking a model for it buys nothing and risks the one
        // thing this surface must never do (S76: the verdict stays short and geometric;
        // [[e2b-voice-not-referee]]: geometry decides, the model narrates).
        //
        // Refusing to call is free: the deterministic band line was ALREADY this surface's failure
        // path for a leak, a wrong-guess affirmation and a guardrail refusal. This makes the last
        // guess a fourth case of the same rule rather than a new mechanism.
        if (lastGuess) {
            Log.i(TAG, "Last guess (${result.band}) — deterministic close, the model is not asked")
            return "${result.band.emote}  $LAST_GUESS_LINE  ·  ~${formatDistance(result.distanceKm)} away"
        }
        val sys = BonsaiPrompts.VERDICT_SYSTEM_V7
        val userMsg = buildVerdictUserMessage(result, rung, lastGuess)
        val seedBase = Random.nextInt(0, 900_000)
        var best: String? = null
        var bestKey: VerdictPickKey? = null
        for (n in 0 until VERDICT_ATTEMPTS) {
            val text = try {
                val r = narrator.verdict(sys, userMsg, seed = seedBase + n)
                stripMarkdownEmphasis(r.text).takeIf { it.isNotBlank() }
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                Log.w(TAG, "Verdict attempt $n failed (${result.band})", t)
                null
            } ?: continue
            val key = verdictPickKey(text, opener)
            Log.i(
                TAG,
                "Verdict attempt $n (${result.band}): clean=${key.clean} ends_clean=${key.endsClean} " +
                    "brief=${key.brief} words=${key.words} leaked=${key.leaked.ifEmpty { "none" }} " +
                    "digits=${key.digits}",
            )
            // S94 — the picker is INSTRUMENTATION now, not a ranker: with N=1 there is nothing to
            // rank, and the log line above is what a playtest reads the surface's health off.
            //
            // The one term still allowed to DECIDE is the leak, and it decides by refusal rather
            // than by preference. Best-of-3 was incidentally providing leak cover (a clean candidate
            // beat a leaking one), and dropping N removes that; refusing costs nothing, because the
            // deterministic band line below is already this surface's failure path. Leaking is the
            // game's one hard invariant — [[feedback-answer-leak-definition]] — and it is the only
            // axis here that is a rule breach rather than a judgement about quality.
            if (key.leaked.isNotEmpty()) {
                Log.w(TAG, "Verdict attempt $n LEAKED ${key.leaked} — refusing it")
                continue
            }
            // S123 — **the second refusal, and it is the same class as the leak.** Telling a player
            // their wrong guess is right is not a quality judgement, it is a false statement about
            // the state of the game, and geometry owns that ([[e2b-voice-not-referee]]). The S123
            // prompt rewrite above removes every word that invited it; this is the rail that does
            // not depend on the rewrite having worked, on this model or the next one.
            //
            // Refusing costs nothing: the deterministic band line below is already this surface's
            // failure path, and it is correct by construction.
            if (!result.isCorrect && affirmsWrongGuess(text)) {
                Log.w(TAG, "Verdict attempt $n AFFIRMED a wrong guess — refusing it: $text")
                continue
            }
            // S123 — **the third refusal: the model's guardrail, served to the player as Pip.**
            //
            // 4 of 59 verdicts in the confirming batch were an assistant refusal, and the worst
            // of them left the persona entirely: *"Oh, I'm sorry, but I'm afraid I can't help
            // you with that. I'm just a bot, and I don't..."*. Apple's guardrail fails closed
            // (see `apple-foundation-model-verdict.md`) and nothing downstream was reading the
            // result for it, so the refusal shipped as a game bubble.
            //
            // Refused rather than repaired, for the same reason as the two above: the
            // deterministic band line is correct by construction, and a refusal is the one
            // output we can be certain carries no verdict at all.
            if (refusedByGuardrail(text)) {
                Log.w(TAG, "Verdict attempt $n was a GUARDRAIL REFUSAL — refusing it: $text")
                continue
            }
            if (bestKey == null || key > bestKey) {
                bestKey = key
                best = text
            }
        }
        val line = best ?: fallbackVerdictLine(result.band, rung).also {
            Log.w(TAG, "No usable verdict for ${result.band}; using the fallback band string")
        }
        // S104 — the player's unit, so this agrees with the map's scale bar ([formatDistance]). The
        // RECORDED string stays km; it is built separately in the recorder and read by read_ladder.py.
        return "${result.band.emote}  ${unquote(line)}  ·  ~${formatDistance(result.distanceKm)} away"
    }

    /**
     * The verdict pick key, best-first: `(clean, endsClean, brief, -words)`.
     *
     * Same SHAPE as the host harness's (`read_verdict.pick`) and as the opener's — hard rules compose
     * into `clean`, then structural tiebreakers — but `clean` is composed from what we can source
     * honestly. The harness scores `clean` off hardcoded landscape / direction / address VOCABULARIES,
     * and `read_verdict.py` says in its own docstring that those are *"a DETECTOR in a throwaway
     * harness — never a filter in shipped code"* ([[feedback-ai-driven-choices]]). So they are not
     * ported. What replaces them:
     *
     *  - **the leak rail**, which is DATA-supplied (country, P1549 demonyms, language, P1705 native
     *    label) and which the harness could not check at all, because its cases had no anchor. This is
     *    the one hard invariant of the game, and it is a stronger term than any word list.
     *  - **digits**, a `\d` scan rather than a vocabulary. The prompt forbids a number outright, so
     *    this is a rule check, not a judgement about content.
     *
     * The no-landscape rail stays where S77 measured it working — in the prompt (ocean confab
     * 5/30 → 1–2/30). A picker is not the right place to re-litigate it.
     */
    private fun verdictPickKey(text: String, opener: OpenerInfo): VerdictPickKey {
        val leaked = leaksLocation(text, opener.anchorLabel, opener.placeContext, opener.pickedItems)
        val digits = DIGIT.containsMatchIn(text)
        return VerdictPickKey(
            clean = leaked.isEmpty() && !digits,
            endsClean = text.trimEnd().lastOrNull() in TERMINAL_PUNCTUATION_CHARS,
            // v6 asks for one or two short sentences; over-running that is the "poetry" failure S77
            // capped v4 against. A soft ranking term, never a gate.
            brief = SENTENCE_END.findAll(text).count() <= 2,
            words = text.split(Regex("\\s+")).count { it.isNotBlank() },
            leaked = leaked,
            digits = digits,
        )
    }

    private data class VerdictPickKey(
        val clean: Boolean,
        val endsClean: Boolean,
        val brief: Boolean,
        val words: Int,
        val leaked: List<String>,
        val digits: Boolean,
    ) : Comparable<VerdictPickKey> {
        override fun compareTo(other: VerdictPickKey): Int = compareValuesBy(
            this, other,
            { it.clean }, { it.endsClean }, { it.brief }, { -it.words },
        )
    }

    // S63 — best-effort reverse-geocode of a point → label + ISO country code.
    //
    // S99 split the two failures it used to collapse. **Null now means the lookup FAILED** (timeout,
    // 429, no network — the exception path below). **[GeoLookup.UNRESOLVED] means Nominatim ANSWERED
    // and could not place the point.** Callers that read `countryCode`/`region` are unaffected — both
    // are null either way, which is what [failureAltitude] and [firstKnownOutside] already act on —
    // but a caller testing *nullness* must now say which it means.
    /**
     * S123 — **a settlement name for the pin bubble, once the country is no longer the question.**
     *
     * The played bubble read "📍 Luxembourg" for a pin in Luxembourg City and "📍 Thailand" for one
     * in central Bangkok: the player pointed at a town and was echoed a country. The scoring
     * lookup runs at [ReverseGeocoder.REGION_ZOOM], which names the admin-1 unit and no settlement,
     * so the finer name is a second ask at [ReverseGeocoder.FALLBACK_ZOOM].
     *
     * **Display only, and it touches nothing scored.** The ladder routes on `countryCode` and
     * `region` from the FIRST lookup, which is unchanged; this result's geometry is never read at
     * all — at zoom 8 the matched unit is a town, and its centroid would frame the camera on the
     * guess rather than the country (the S96 hazard [lookupAnswerPoint] documents).
     *
     * Null while the player is still hunting the country, where a town name would answer a
     * question they have not earned — the same rung rule the mask uses.
     */
    private suspend fun finePlaceLabel(
        lat: Double,
        lng: Double,
        fromRung: Int,
        coarse: GeoLookup?,
    ): String? {
        if (fromRung < 1) return null
        val label = coarse?.label ?: return null
        val locality = lookupPoint(lat, lng, ReverseGeocoder.FALLBACK_ZOOM)?.locality ?: return null
        return if (label.startsWith(locality, ignoreCase = true)) null else "$locality, $label"
    }

    private suspend fun lookupPoint(
        lat: Double,
        lng: Double,
        zoom: Int = ReverseGeocoder.REGION_ZOOM,
    ): GeoLookup? {
        val geocode = reverseGeocode ?: return null
        return try {
            geocode(lat, lng, zoom)
        } catch (c: CancellationException) {
            throw c
        } catch (t: Throwable) {
            Log.w(TAG, "Reverse geocode failed for $lat,$lng (zoom $zoom)", t)
            null
        }
    }

    /**
     * S96 — a lookup on the ANSWER's side, which re-asks at [ReverseGeocoder.FALLBACK_ZOOM] when the
     * coarse zoom returns no address at all.
     *
     * The S95 batch lost a whole game's ladder this way — Baku resolved to `chain: TOWN(Baku)`, so
     * there was no country rung, therefore no map constraint, no reveal-and-advance and no ladder, and
     * it degraded so safely that nobody noticed until the reader printed chain shapes. The obvious fix
     * was a retry, and the obvious fix was wrong: central Baku returns `address: null` at zoom 3 *and*
     * zoom 5 deterministically, so a second ask at the same zoom fails identically every time. It
     * resolves at zoom 8.
     *
     * **The fallback's geometry is dropped, and that is the whole safety argument.** At zoom 8 the
     * matched unit is the answer's own town, so its centroid is the answer. Feeding that to the camera
     * as a "country centre" would frame a few hundred km squarely around the place the player is
     * trying to find. So the fallback contributes what unlocks the ladder — the country code and the
     * admin-1 name — and contributes nothing the camera can point at. Baku gets its country rung and
     * its constraint back; it stays on the globe.
     *
     * Only the answer side. The guess path keeps its single zoom-5 lookup: it is on the critical path
     * S95 deliberately moved the geocode onto, 42% of pins land in open water where no zoom helps, and
     * changing it would move the input S95's batch was measured against
     * ([[feedback-verify-the-control-is-held]]).
     */
    private suspend fun lookupAnswerPoint(lat: Double, lng: Double, zoom: Int): GeoLookup? {
        // S99 — `isResolved`, not a null check. Nominatim answering "no address here" now returns
        // [GeoLookup.UNRESOLVED] rather than null, and Baku IS that case: a bare `?.let { return it }`
        // would take the empty record as an answer and never re-ask at zoom 8, silently undoing the
        // S96 fix this function exists for.
        lookupPoint(lat, lng, zoom)?.takeIf { it.isResolved }?.let { return it }
        delay(NOMINATIM_COURTESY_MS)
        // S99 — `isResolved` on the fallback too, so the log means what it says. The zoom-8 call also
        // returns a non-null [GeoLookup.UNRESOLVED] when it finds nothing, and an unguarded `?.also`
        // would announce a successful fallback for a lookup that resolved no more than the first —
        // blinding the one log line that identifies the Baku case.
        return lookupPoint(lat, lng, ReverseGeocoder.FALLBACK_ZOOM)
            ?.takeIf { it.isResolved }
            ?.copy(bounds = null, centre = null)
            ?.also { Log.i(TAG, "Answer geocode fell back to zoom ${ReverseGeocoder.FALLBACK_ZOOM} (no address at zoom $zoom); geometry dropped") }
    }

    /**
     * S63/S94/S98 — resolve the answer's geocode, build the rung chain, then pre-generate the town
     * rung's clues, once per game, in the background the moment the opener lands.
     *
     * The player reads the opener first, so all of it is normally done well before the first commit;
     * [ensureChain] lazily resolves if they beat it.
     *
     * [chain] is supplied by a caller that has already built it ([runLadderBatch], which needs the
     * chain to script against). Passing it in rather than letting this job build its own is not an
     * optimisation: two concurrent [ensureChain] calls would each fire the answer's reverse-geocode
     * and the country lookup behind it, doubling the request rate on an endpoint whose policy is
     * 1 req/sec.
     */
    private fun prefetchClues(opener: OpenerInfo, chain: List<Rung>? = null) {
        cluePrefetchJob?.cancel()
        // Captured now, while it is unambiguously this game's — see [pregenerateTownClues].
        val builder = record
        cluePrefetchJob = appScope.launch {
            pregenerateTownClues(opener, chain ?: ensureChain(opener), builder)
        }
    }

    /**
     * S94 — the chain, built once and cached in state.
     *
     * Built from the answer's own reverse-geocode (see [Ladder]) plus the two things already in hand
     * from the opener fetch: Wikidata's country name, for the reveal line, and its P2046 area, which
     * decides whether there is a region rung at all. No fetch of its own.
     *
     * Idempotent under the two callers that race (the prefetch and a fast first commit): the update
     * only writes into an empty chain, and both callers read back whatever landed.
     */
    private suspend fun ensureChain(opener: OpenerInfo): List<Rung> {
        // Belt and braces after the S94 batch bug (see [beginGame]): a cached chain is only THIS
        // game's if its town rung is this game's answer. The reset makes that always true; checking
        // it means a future entry point that forgets cannot silently route against another game's
        // geography, which is a failure that looks like a scoring bug rather than a state bug.
        _state.value.chain
            .takeIf { it.isNotEmpty() && it.last().name == opener.anchorLabel }
            ?.let { return it }
        val geo = resolveAnswer(opener.jitteredCoord.lat, opener.jitteredCoord.lng)
        // S95/S96 — the country's own centroid, for the map constraint's camera. A SECOND lookup, at a
        // coarser zoom, because the answer's geocode matched the admin-1 and framing the map on that
        // when the player has only landed the country would give away the region. Once per game, on
        // the prefetch, so it is off the guess path entirely. Null degrades to the globe.
        //
        // S96 takes both the centroid and the box from it — the box frames the whole country, the
        // centroid is what the fallback squares up around when the box turns out to be a wrap.
        //
        // Plain [lookupPoint], NOT [lookupAnswerPoint]: this call wants geometry and nothing else, and
        // the fallback's geometry is stripped by design, so re-asking at zoom 8 here could only ever
        // spend a courtesy delay and a request to arrive back at null.
        val countryGeo = if (geo?.countryCode != null) {
            delay(NOMINATIM_COURTESY_MS)   // it lands right behind resolveAnswer's own call
            lookupPoint(
                opener.jitteredCoord.lat,
                opener.jitteredCoord.lng,
                zoom = ReverseGeocoder.COUNTRY_ZOOM,
            )
        } else {
            null
        }
        // ── S100 — DO WIKIDATA AND NOMINATIM MEAN THE SAME COUNTRY? ───────────────────────────────
        //
        // Until now the chain took its NAME from Wikidata P17 and its MATCH KEY from Nominatim and
        // never checked that the two described the same place. **Virgin Gorda** is where that broke:
        // P17 on a dependent territory names the sovereign state, so the rung was called *United
        // Kingdom*, matched on `vg`, and scaled by Britain's 242,495 km² for a 21 km² island. The
        // bullseye it produced swallowed the first pin and the game played **0 guesses**.
        //
        // Where they disagree the RUNG wins, for the reason it always does: the rung is what the guess
        // is scored against, and Nominatim is on both sides of that comparison
        // ([[feedback-verify-the-control-is-held]]). So the name falls back to Nominatim's own label
        // and the area is dropped entirely — an unknown area degrades to the global bands and the flat
        // bullseye, which is the majority behaviour and cannot be wrong by orders of magnitude.
        //
        // Silence is not disagreement: a missing P297 or a geocode with no country code leaves the
        // Wikidata values in place, because "we could not check" is not "we checked and they differ".
        val wdCode = opener.placeContext.countryCode
        val geoCode = geo?.countryCode?.lowercase()
        val countryMismatch = wdCode != null && geoCode != null && !wdCode.equals(geoCode, ignoreCase = true)
        if (countryMismatch) {
            Log.w(
                TAG,
                "Country mismatch for ${opener.anchorLabel}: Wikidata says " +
                    "${opener.placeContext.country} ($wdCode), the geocode says $geoCode — " +
                    "using the geocode's own label and dropping the area",
            )
        }
        scoringAreaKm2 = opener.placeContext.countryAreaKm2.takeIf { !countryMismatch }
        val built = buildChain(
            answerGeo = geo,
            countryName = opener.placeContext.country.takeIf { !countryMismatch },
            countryAreaKm2 = scoringAreaKm2,
            townName = opener.anchorLabel,
            countryCentre = countryGeo?.centre,
            countryBounds = countryGeo?.bounds,
        )
        _state.update { if (it.chain.isEmpty()) it.copy(chain = built) else it }
        val chain = _state.value.chain
        record?.ladder = chain.map { rung ->
            // S96 — what the camera got, per rung, so a batch can say whether the board could narrow
            // rather than only whether the rule fired.
            val frame = rungFrame(rung)
            RungRecord(
                kind = rung.kind.name,
                name = rung.name,
                servesClues = rung.servesClues,
                matchKey = rung.matchKey,
                centreLat = frame?.lat,
                centreLng = frame?.lng,
                spanKm = rung.spanKm,
                frame = frame?.box?.let {
                    FrameRecord(
                        south = it.south, north = it.north, west = it.west, east = it.east,
                        wholeUnit = frame.wholeUnit,
                    )
                },
            )
        }
        record?.countryAreaKm2 = scoringAreaKm2
        record?.chainDegraded = chain.none { it.kind == RungKind.COUNTRY }
        // S96 — the frame is logged as well as recorded, because the on-device check for "did the map
        // actually move" is a human watching the screen, and a logged centre is what lets them tell a
        // camera that did not fire from one that had nothing to point at.
        val frame = establishedFrame(chain, rungIndex = 1)
        val frameLog = when {
            frame == null -> "none — stays on the globe"
            frame.box == null -> "(${formatFixed(frame.lat, 2)}, ${formatFixed(frame.lng, 2)}) centre-only"
            frame.wholeUnit -> "the whole unit — ${frame.box}"
            else -> "the BULK only (its box reaches past the clamp) — ${frame.box}"
        }
        Log.i(
            TAG,
            "Ladder for ${opener.anchorLabel}: ${chain.joinToString(" → ") { "${it.kind}(${it.name})" }} " +
                "— country area ${scoringAreaKm2?.toInt() ?: "unknown"} km², " +
                "frame $frameLog",
        )
        return chain
    }

    // S64 — resolve + cache the FULL answer geocode (country code + admin-1 region), one lookup per game.
    // The region is what the giant-country win check compares (a state, not the whole landmass).
    private suspend fun resolveAnswer(lat: Double, lng: Double): GeoLookup? {
        if (answerResolved) return answerLookup
        answerLookup = lookupAnswerPoint(lat, lng, ReverseGeocoder.REGION_ZOOM)
        answerResolved = true
        return answerLookup
    }

    /**
     * S94 — the manual drain, kept as a seam rather than the main path.
     *
     * Under the ladder a clue is **earned by a failed guess and delivered at that failure's altitude**
     * (design, 2026-08-04 — the table reads "wrong country → arrow + country-info clues"), so
     * [serveRungClueIfDue] pushes and drains in one go and this normally finds an empty queue. It
     * stays because a real generation (S95) can take ~20 s, at which point a queued-but-unrevealed
     * clue becomes possible again — and because whether the player should have to *ask* is a
     * playtest question for S96, not something to settle by deleting the affordance now.
     *
     * ── S98: THE QUEUE IS FULL FROM THE START NOW, SO THE BUDGET HAS TO MOVE HERE ────────────────
     *
     * Pre-generation makes "queued but unrevealed" the *normal* state rather than the rare one, and
     * the old enable rule — *is anything queued* — would therefore hand the player all three town
     * clues before they had guessed once. That is not a UI wrinkle: under the ladder a clue is
     * **earned by a failed guess, at the failure's altitude** (design, 2026-08-04), and a free
     * dispenser deletes the mechanism the whole session is built to measure.
     *
     * So the gate is [GameState.clueAvailable] — *is a clue owed for a guess already spent* — and a
     * manual drain spends the rung's budget exactly as an automatic one does. Under the normal flow
     * [serveRungClueIfDue] delivers immediately after each miss, so `cluesAtRung == guessesAtRung`
     * and this button stays dark: **the same behaviour a player saw before pre-generation**, which
     * is what keeps the S98 batch comparable to S97's.
     */
    fun askForClue() {
        val s = _state.value
        if (s.phase != Phase.ASKING) return
        if (s.clueRequested) return
        if (!s.clueAvailable) return
        _state.update { it.copy(clueRequested = true) }
        tryFulfillClueRequest()
    }

    fun giveUp() {
        if (_state.value.phase != Phase.ASKING) return
        endGame(outcome = GameOutcome.GAVE_UP)
    }

    /**
     * S109 — **the player tapped a blurred item photo.** Records the QID and nothing else; the swap
     * to the sharp image is the bubble's own local state, because a reveal changes no game state —
     * it spends no guess, moves no rung and ends nothing.
     *
     * On disk so *"does revealing end the game"* — the town rung IS the answer, so this is the
     * channel's leak question — is a join rather than something to remember about a played game.
     *
     * **A tap on the REVEAL screen is deliberately not recorded**: [finalizeRecord] has already
     * written and dropped the builder by then, so `record` is null and this is a no-op. The record
     * answers *did the player spend a look while the place was still a secret*, which is the only
     * version of the question that means anything.
     */
    fun recordImageReveal(qid: String) {
        val builder = record ?: return
        if (qid in builder.imageReveals) return
        builder.imageReveals += qid
        Log.i(TAG, "Player revealed the item photo for $qid")
    }

    /**
     * Decision 9 — 13a-only dev affordance for playtest iteration. Daily-cadence
     * persistence (13b/13c) will gate replays and this entry point will be
     * removed when the today's-game-already-played check lands.
     */
    fun playAgain() {
        startNewGame()
    }

    /**
     * Session 46 — the headless baseline batch. Generates opener + all clues for [count] random
     * places back-to-back, recording each to game-sessions/ (a [GameOutcome.BATCH_SAMPLE] per run),
     * with no guessing — so we get a real baseline to read instead of playing one game at a time.
     * Runs the SAME game pipeline (random anchor → itinerary → clue rotation), serially on the one
     * narrator. Cancellable (Play / another batch cancels it). Dev affordance, off the normal loop.
     */
    // S66 — [fixed] replays a captured, place-matched anchor list (iterate in order, skip the random
    // picker) so the prompt-review A/B runs the SAME real-random places under the baseline prompts and
    // the rewrite. Null keeps the S46 random-worldwide behaviour. See [captureAnchors]/[replayCapturedBatch].
    // S83 — [arm] selects the menu-line shape for the whole batch (the session's one A/B). It is a
    // per-batch parameter rather than session state so the two replays cannot be confused: each is
    // launched from its own button, and each record carries the arm it ran under.
    fun runBatch(
        count: Int,
        fixed: List<Anchor>? = null,
        arm: FeedArm = FeedArm.A_DESCRIPTION,
        withNearPin: Boolean = false,
        // S90 — the gate's variable, per-batch for the same reason [arm] is: each arm gets its own
        // button and each record carries what it ran under.
        pinPlacement: PinPlacement = PinPlacement.FIRST,
        // S90 — a FIXED task variant for the whole batch, or null to ROTATE one cell per game
        // ([BonsaiPrompts.OpenerAngle]). Rotating is the point of the mechanism but it is not an A/B:
        // ten games over five cells is two samples each, which reads as "did the tic rate fall across
        // the batch", never as "which cell is best". Fixed is how an arm gets measured.
        angle: BonsaiPrompts.OpenerAngle? = BonsaiPrompts.OpenerAngle.WEATHER_V11,
    ) {
        cancelInFlight()
        val total = fixed?.size ?: count
        // S84 — an exhaustive `when`, not an if/else defaulting to "arm A". With two arms the else
        // branch was merely terse; with three it would have silently labelled arm C's whole batch as
        // the baseline, and the label is what the operator reads to know which run is on screen.
        val armLabel = when (arm) {
            FeedArm.A_DESCRIPTION -> " [arm A: baseline]"
            FeedArm.B_TYPED_FIELDS -> " [arm B: typed fields]"
            FeedArm.C_HOURS_ONLY -> " [arm C: hours only]"
        } +
            (if (withNearPin) " [+near-pin ${pinPlacement.name.lowercase()}]" else "") +
            " [${angle?.name?.lowercase() ?: "rotating angles"}]"
        _state.value = GameState(phase = Phase.BATCH, loadingDetail = "Baseline batch$armLabel: starting $total runs…")
        // S112 — a REPLAY freezes the weather; a fresh-draw batch does not. The condition is
        // `fixed != null` rather than a new flag, because a replay over a captured anchor list is by
        // definition the thing trying to hold its inputs still.
        frozenContext = null
        frozenOpenDay = null
        openDayThisRun.clear()
        if (fixed != null) beginFrozenContext()
        openerJob = appScope.launch {
            var recorded = 0
            // S112 — the games that could NOT be played, kept beside the ones that could. See
            // [BatchFailure]: the partial record is still discarded, and this is one line instead.
            val failures = mutableListOf<BatchFailure>()
            for (i in 1..total) {
                if (!currentCoroutineContext().isActive) break
                var label = "?"
                try {
                    val anchor = fixed?.get(i - 1) ?: anchorPicker.pick(lastAnchorLabel)
                    label = anchor.label
                    lastAnchorLabel = anchor.label
                    lastPromptChars = null
                    lastAgentic = null
                    lastAgenticUserMessage = null
                        record = newRecordBuilder(anchor)
                    _state.update { it.copy(loadingDetail = "Baseline $i/$total$armLabel — ${anchor.label}: writing the day…") }
                    // S90 — the rotation's cell is resolved inside, against this anchor's own fetched
                    // menu and pins; the batch only hands over its position in the cycle.
                    val (openerInfo, openerCell) =
                        generateItinerary(anchor, arm, withNearPin, pinPlacement, angle, rotationIndex = i - 1)
                    record?.openerCell = openerCell
                    _state.update { it.copy(loadingDetail = "Baseline $i/$total — ${anchor.label}: finding clues…") }
                    finalizeRecord(GameOutcome.BATCH_SAMPLE)
                    recorded++
                } catch (c: CancellationException) {
                    throw c   // a Play/new-batch cancel — drop the partial record, don't write it
                } catch (t: Throwable) {
                    Log.e(TAG, "Baseline sample $i/$total failed", t)
                    record = null   // discard the partial; don't pollute the baseline with a half-run
                    failures += batchFailure(label, t)
                }
            }
            writeBatchFailures(failures)
            if (currentCoroutineContext().isActive) {
                _state.update {
                    it.copy(
                        phase = Phase.BATCH_DONE,
                        loadingDetail = "Baseline complete$armLabel — $recorded/$total runs recorded to game-sessions/" +
                            failuresSuffix(failures),
                    )
                }
            }
        }
    }

    /**
     * S94 — **THE LADDER BATCH: the scripted/peek auto-player.**
     *
     * [runBatch] generates an opener and stops — everything below it (the verdict, the rung routing,
     * reveal-and-advance, the clue) has never been exercised headlessly, so the ladder's paths could
     * only be reached by a human playing one game at a time and hoping to land on them. The S94
     * device run reached exactly two of them (earned advance, win) in one game.
     *
     * This un-parks the scripted half of the S63 automated-playtesting design, to its spec:
     * **injected by lat/lng through [resolveGuess], never faked taps** — one real code path, so a
     * batch cannot pass through a path a player does not.
     *
     * **Peek, not cheat.** The script reads the answer coord to place guesses at *known distances*
     * ([destinationPoint]), because the anchor is random and a fixed coordinate table could not hit a
     * chosen rung. It never feeds the answer to the model, and every guess goes through the same
     * geocode → [failureAltitude] → band the player's does.
     *
     * **The script is built to reach the paths a human rarely does.** Deliberate wrong-country misses
     * at falling distances exhaust rung 0 and force **reveal-and-advance**; mid-range guesses then
     * exercise the **within-rung bands** at depth; the last guess is a **bullseye on odd games and a
     * miss on even ones**, so a single batch records both endings ([GameOutcome.GUESSED_CORRECTLY]
     * and [GameOutcome.OUT_OF_GUESSES]) without needing a flag.
     *
     * **S95 crosses that with a second axis: half the games EARN the ladder rather than conceding
     * it** ([EARNED_MISS_KM]). The S94 batch earned a rung twice against twelve concessions, because
     * every guess it made was far — so the path a real player takes was the one the batch least
     * exercised, and the country rung never showed a band warmer than COLD. Both are the same fix.
     *
     * Every game is finalised by [endGame] with its true outcome, so the record carries the real
     * ending rather than [GameOutcome.BATCH_SAMPLE], and [GuessRecord]'s rung fields make the whole
     * descent readable offline.
     *
     * **ALWAYS a fresh random draw — there is deliberately no place-matched replay (user, S94).**
     * Every other batch here takes a `fixed: List<Anchor>?` for a captured-anchor A/B, and this one
     * was written with the same parameter before it was taken back out. The two standing rules pull
     * opposite ways and this is where they are resolved: S86 wants a place-matched control
     * ([[feedback-verify-the-control-is-held]]) because a prompt or feed arm has to be read against a
     * ~20pp between-draw naming noise floor, whereas the LADDER is structure — does the chain build,
     * does routing work, does reveal-and-advance fire, do the bands spread — and those are near
     * deterministic given a place. So matching buys no signal here and costs the one thing
     * [[feedback-fresh-anchors-each-pass]] exists to prevent: *"it avoids the trap of tuning /
     * changing for the same spot"* (user). The parameter is gone rather than left unwired, because an
     * unused hook for a rejected practice is how it gets wired back in three sessions from now.
     *
     * **This does not overturn S86 for prompt/feed arms** — `replayCapturedBatch` keeps its captured
     * anchors, and should.
     */
    /** S110 — arm the Bonsai baseline. Between batches only ([uk.co.zlurgg.narrator.SwitchableNarrator]). */
    fun armBonsai() {
        val label = armBonsai?.invoke() ?: return
        _state.update { it.copy(loadingDetail = label) }
    }

    /** S110 — arm the platform model. */
    fun armNano() {
        val label = armNano?.invoke() ?: return
        _state.update { it.copy(loadingDetail = label) }
    }

    /**
     * S110 — the pre-registered platform readiness + seed read.
     *
     * Runs before any Nano batch, because if the seed does not reproduce the batch is measuring
     * something that cannot be replayed and the comparison plan changes.
     */
    fun runNanoProbe() {
        val probe = nanoProbe ?: return
        cancelInFlight()
        _state.value = GameState(phase = Phase.BATCH, loadingDetail = "Nano probe: checking status…")
        openerJob = appScope.launch {
            val summary = runCatching { probe() }
                .getOrElse { "Nano probe FAILED — ${it::class.simpleName}: ${it.message}" }
            Log.i(TAG, "nano probe: $summary")
            _state.update { it.copy(phase = Phase.BATCH, loadingDetail = summary) }
        }
    }

    /**
     * S132 — **WHOLE GAMES OVER THE CAPTURED ANCHORS, EVERY CLUE GENERATED: the web game's generation
     * mode.** A generation run, not a measurement; [runLadderBatch] stays the ladder read.
     *
     * Two things the plain ladder cannot do, both read off the S128 records:
     *
     *  - **it plays a list it is handed.** [runLadderBatch] draws its own anchors, so three arms over
     *    one place was impossible on either platform. This reads [AB_ANCHORS_FILE] (iOS `-capture`, or
     *    the Android capture button, or a copy of either) and freezes the fetch exactly as the opener
     *    replay does, so the arms meet the same place and the same context;
     *  - **it finishes the prefetch before the game starts.** [endGame] cancels it, so a bullseye
     *    landing while the last TOWN slice was still generating lost that clue: **5 of 10 won games**
     *    at S128 held two TOWN clues of three. A hosted game needs every clue the pipeline can write,
     *    and the queue's leftovers are already recorded as `served = false` with their text.
     *
     * The cost is the one the S98 prefetch was built to avoid — the first clue waits on the whole
     * ladder — and nobody is waiting here, so `wait_ms` from this mode is not a latency figure.
     */
    fun generateCapturedLadders() {
        val anchors = readCapturedAnchors()
        if (anchors.isNullOrEmpty()) {
            _state.value = GameState(
                phase = Phase.ERROR,
                loadingDetail = "No $AB_ANCHORS_FILE to generate from — capture anchors first.",
            )
            return
        }
        runLadders(anchors.size, fixed = anchors, completeLadder = true)
    }

    fun runLadderBatch(count: Int) = runLadders(count, fixed = null, completeLadder = false)

    private fun runLadders(count: Int, fixed: List<Anchor>?, completeLadder: Boolean) {
        cancelInFlight()
        val total = fixed?.size ?: count
        _state.value = GameState(phase = Phase.BATCH, loadingDetail = "Ladder batch: starting $total games…")
        // The same switch [runBatch] throws: frozen over a handed list, live otherwise — and reset
        // either way, so a replay earlier in the process cannot freeze a fresh draw.
        frozenContext = null
        frozenOpenDay = null
        openDayThisRun.clear()
        if (fixed != null) beginFrozenContext()
        openerJob = appScope.launch {
            var played = 0
            val failures = mutableListOf<BatchFailure>()
            // S179 — a search key or quota failure in the agentic arm's pass 1 ENDS the batch (`agentic-day-probe` §1b):
            // every later game would fail the same way and read as the model failing.
            var harnessFault: String? = null
            for (i in 1..total) {
                if (!currentCoroutineContext().isActive) break
                var label = "?"
                try {
                    val anchor = fixed?.get(i - 1) ?: anchorPicker.pick(lastAnchorLabel)
                    label = anchor.label
                    lastAnchorLabel = anchor.label
                    lastPromptChars = null
                    lastAgentic = null
                    lastAgenticUserMessage = null
                    record = newRecordBuilder(anchor)
                    _state.update {
                        it.copy(phase = Phase.BATCH, loadingDetail = "Ladder $i/$total — ${anchor.label}: writing the day…")
                    }
                    // S119 — the ladder batch cycles the cells too. Without this it passed the
                    // default 0 and every game took `viable[0]`, so a rotation arm read as inert on
                    // the one batch that measures openers AND clues together.
                    val (openerInfo, openerCell) =
                        generateItinerary(anchor, withNearPin = true, rotationIndex = rotationCounter++)
                    record?.openerCell = openerCell
                    // Enter the game exactly as [startNewGame] does — the auto-player plays a REAL
                    // game, phase transitions included, or it is not testing the thing it claims to.
                    beginGame(openerInfo, autoPlaying = true, batchDetail = "Ladder $i/$total — ${anchor.label}")
                    val chain = ensureChain(openerInfo)
                    // S98 — the same background pre-generation the played game gets, started off the
                    // chain this loop already built. The scripted player commits instantly, so it
                    // will usually be waiting on the first clue rather than draining a full queue —
                    // which is why [serveRungClueIfDue] joins the job instead of racing it. A batch
                    // that generated its clues on demand would be measuring the S97 architecture.
                    prefetchClues(openerInfo, chain)
                    if (completeLadder) {
                        _state.update { it.copy(loadingDetail = "Ladder $i/$total — ${anchor.label}: every clue…") }
                        cluePrefetchJob?.join()
                    }
                    playScriptedLadder(
                        openerInfo,
                        chain,
                        endOnBullseye = i % 2 == 1,
                        // S95 — the second axis. Crossed with the ending parity it gives a batch all
                        // four cells (earn/concede × win/run-out) without a flag, the same way
                        // `endOnBullseye` already covers both endings.
                        earnTheLadder = (i / 2) % 2 == 0,
                    )
                    if (_state.value.phase == Phase.ASKING) endGame(GameOutcome.GAVE_UP)
                    played++
                } catch (c: CancellationException) {
                    throw c   // a Play/new-batch cancel — drop the partial record, don't write it
                } catch (t: Throwable) {
                    Log.e(TAG, "Ladder game $i/$total failed", t)
                    record = null
                    failures += batchFailure(label, t)
                    if ((t as? PlannerFailure)?.record?.harnessFault == true) {
                        harnessFault = "${t.message} — batch stopped at game $i/$total ($label)"
                        break
                    }
                }
            }
            writeBatchFailures(failures)
            if (harnessFault != null) {
                _state.update { it.copy(phase = Phase.ERROR, loadingDetail = harnessFault) }
            } else if (currentCoroutineContext().isActive) {
                _state.update {
                    it.copy(
                        phase = Phase.BATCH_DONE,
                        loadingDetail = "Ladder batch complete — $played/$total games played to game-sessions/" +
                            failuresSuffix(failures),
                    )
                }
            }
        }
    }

    /**
     * S100 — **THE CLUE-ONLY BATCH: the upper rungs' clues, and nothing else** (user, S99 close).
     *
     * [runLadderBatch] plays a whole game, and a whole game is expensive: measured over S99's eleven
     * games on the CPU emulator, the median was **340 s** — a 112 s opener plus up to four 41 s clues,
     * an hour for eleven anchors. This generates at COUNTRY and REGION only: **no opener, no town
     * clues, no guessing.** One country generation plus ~0.45 of a region one, ≈60–90 s including
     * fetches, roughly **4× faster** — which is what makes iterating on new upper-rung material
     * affordable at all, on a surface that has no baseline to iterate against.
     *
     * ## Why it is possible here and NOT at the town rung
     *
     * An architectural fact worth stating rather than discovering later: **the upper rungs do not
     * depend on the opener.** [buildUpperRungCluePool] reads the material fetched for the rung and
     * nothing else; the town pool subtracts what the opener *named* ([dealTownCluePools]) and
     * therefore cannot be built without one. So this mode is available at the upper rungs and must
     * **not** be generalised down without re-checking that.
     *
     * ## What it still does exactly as a game does, because otherwise the read is not comparable
     *
     *  - **the chain is resolved the same way** — the answer's geocode plus the coarse country lookup,
     *    through [ensureChain]. The forbidden set is `forbiddenAtOrBelow(chain, rungIndex, ctx)`, so a
     *    chain built any other way changes what is forbidden ([[feedback-verify-the-control-is-held]]);
     *  - **every rung in the chain generates**, not only the ones a player would reach. There are no
     *    guesses here, so rung progression does not apply — and generating all of them is *better*
     *    coverage than a game gives;
     *  - **the same record rows** ([servedClueRecord] / [recordClueFailure]), so `read_ladder.py` needs
     *    no new shape. The whole file is marked [GameOutcome.CLUE_ONLY_SAMPLE], which is what tells a
     *    reader that a null `opener_cell` and an empty `guesses` are the mode and not a failure.
     *
     * ## What it deliberately cannot answer
     *
     *  - **does the clue read differently from the OPENER.** S98b's carried finding is that it reads
     *    exactly like one, and S99's two failures are generic scene-setting — which is also what a bad
     *    opener does. With no opener in the batch there is nothing to compare against in-run; compare
     *    against the S99 openers already on disk, and say so in the read.
     *  - **does it help a PLAYER.** This is a generation read, the S76 Test-1 shape. The ladder read is
     *    a normal [runLadderBatch] afterwards. Cheapest gate first, then the real thing.
     */
    fun runClueOnlyBatch(count: Int) {
        cancelInFlight()
        _state.value = GameState(phase = Phase.BATCH, loadingDetail = "Clue-only batch: starting $count anchors…")
        openerJob = appScope.launch {
            var done = 0
            for (i in 1..count) {
                if (!currentCoroutineContext().isActive) break
                try {
                    val anchor = anchorPicker.pick(lastAnchorLabel)
                    lastAnchorLabel = anchor.label
                    record = newRecordBuilder(anchor)
                    _state.update {
                        it.copy(phase = Phase.BATCH, loadingDetail = "Clue-only $i/$count — ${anchor.label}: fetching…")
                    }
                    // No menu fetch and no near-pins: neither reaches an upper rung's pool, and the
                    // near-pin fetch alone is eight concurrent WDQS geo queries. What is needed from
                    // the context is [PlaceContext] — the country, its area, the language and the
                    // leak-rail terms.
                    val ctx = try {
                        itineraryContext?.invoke(anchor, false)
                    } catch (c: CancellationException) {
                        throw c
                    } catch (t: Throwable) {
                        Log.w(TAG, "Itinerary context failed for ${anchor.label}", t); null
                    } ?: ItineraryContext(PlaceContext(null, null), null, null)
                    // A stand-in opener carrying only what the upper rungs read. `text` is empty on
                    // purpose and is never fed anywhere: the town pool is the one consumer that would
                    // subtract against it, and this mode never builds one.
                    val opener = OpenerInfo(
                        text = "",
                        anchorLabel = anchor.label,
                        pickedItems = emptyList(),
                        reserveMenu = emptyList(),
                        openerCellId = "${anchor.label}-clue-only",
                        jitteredCoord = JitteredCoord(anchor.lat, anchor.lng),
                        placeContext = ctx.placeContext,
                        image = ctx.image,
                        articleTitle = ctx.articleTitle,
                    )
                    // [beginGame] rather than a hand-rolled state copy — it is the one place every
                    // per-game field is reset, and the S94 batch bug was a caller that copied instead
                    // (nine of ten games routed against the first game's chain). It stays in
                    // [Phase.BATCH] because nothing here is played and the game screen must not open.
                    beginGame(
                        opener,
                        autoPlaying = true,
                        batchDetail = "Clue-only $i/$count — ${anchor.label}",
                        phase = Phase.BATCH,
                    )
                    val chain = ensureChain(opener)
                    generateUpperRungClues(opener, chain, "Clue-only $i/$count — ${anchor.label}")
                    finalizeRecord(GameOutcome.CLUE_ONLY_SAMPLE)
                    done++
                    // Nominatim asks for 1 req/sec and this loop is the one place that could burst
                    // it: a game whose rungs both come back with no material spends no generation at
                    // all, so the next anchor's two lookups would land straight behind this one's.
                    delay(NOMINATIM_COURTESY_MS)
                } catch (c: CancellationException) {
                    throw c   // a Play/new-batch cancel — drop the partial record, don't write it
                } catch (t: Throwable) {
                    Log.e(TAG, "Clue-only sample $i/$count failed", t)
                    record = null
                }
            }
            if (currentCoroutineContext().isActive) {
                _state.update {
                    it.copy(
                        phase = Phase.BATCH_DONE,
                        loadingDetail = "Clue-only batch complete — $done/$count anchors recorded to game-sessions/.",
                    )
                }
            }
        }
    }

    /**
     * S100 — every serving rung ABOVE the town, generated straight into the record.
     *
     * Not routed through [pregenerateRungClues], and the difference is the queue: that path pushes
     * into [GameState.queuedClues] for a player to draw from, and anything still queued at
     * [endGame] is written as `served = false`. Here there is no player and every generation is the
     * deliverable, so the rows are written directly — a queued clue recorded as unserved would put the
     * session's headline number (*clues served at COUNTRY*) at zero however well it went.
     */
    private suspend fun generateUpperRungClues(opener: OpenerInfo, chain: List<Rung>, detail: String) {
        ensureRungMaterial(opener, chain)
        chain.forEachIndexed { rungIndex, rung ->
            if (rung.kind == RungKind.TOWN || !rung.servesClues) return@forEachIndexed
            if (!currentCoroutineContext().isActive) return
            val builder = record
            val pools = cluePoolsFor(rung, opener, alreadyNamed = "")
            _state.update { it.copy(loadingDetail = "$detail: ${rung.kind} clue…") }
            Log.i(
                TAG,
                "Clue-only ${rung.kind} for ${opener.anchorLabel} — " +
                    pools.joinToString(" | ") { p -> p.joinToString(" + ") { it.name }.ifEmpty { "—" } },
            )
            for (pool in pools) {
                if (!currentCoroutineContext().isActive) return
                if (pool.isEmpty()) {
                    recordClueFailure(rung, POOL_EMPTY, into = builder, pregenerated = false)
                    continue
                }
                val clue = generateRungClue(
                    opener, chain, rungIndex, rung, pool, into = builder, pregenerated = false,
                ) ?: continue
                builder?.clueReveals?.add(
                    servedClueRecord(
                        clue, opener.anchorLabel, waitMs = null,
                        hidden = hiddenAtRung(opener, chain, rungIndex),
                    ),
                )
            }
            // S108 — the unit image, written straight to the record like the text clues above it.
            //
            // **A clue-only batch cannot answer the two questions that matter** — *does it resolve
            // the unit* and *does it resolve it too fast* are both questions about a player, and this
            // mode has none. Saying so out loud is the point (S98: a pre-registered check nobody can
            // compute is not a check), because it would be easy to run this batch, print the text
            // counters unchanged, and report a clean pass on a channel none of them can see.
            //
            // What it DOES answer, and could not otherwise: **supply on the shipping path** (the QID
            // resolved from the sitelink, not from a label, which is the floor S103 had to hedge),
            // **which property answered**, **whether the pick was unique**, **the degrade rate**, and
            // **repeat across a batch**.
            _state.value.rungImage[rung.kind]?.let { image ->
                builder?.clueReveals?.add(
                    servedClueRecord(
                        unitImageClue(rung.kind, image), opener.anchorLabel, waitMs = null,
                        hidden = hiddenAtRung(opener, chain, rungIndex),
                    ),
                )
            }
        }
    }

    /**
     * The guess script, in (distance km, bearing°) from the answer.
     *
     * The first three are far enough to be a different country essentially anywhere (the failure
     * altitude is *recorded*, not assumed, so a Russia-sized exception is visible rather than fatal),
     * which is what forces the rung-0 exhaustion. The last two sit inside the country to exercise the
     * within-rung bands — for a giant they will often be same-country/wrong-region, which is the
     * region rung's own path.
     */
    private suspend fun playScriptedLadder(
        opener: OpenerInfo,
        chain: List<Rung>,
        endOnBullseye: Boolean,
        earnTheLadder: Boolean,
    ) {
        val answer = opener.jitteredCoord
        Log.i(
            TAG,
            "Ladder batch playing ${opener.anchorLabel}: ${chain.size} rungs " +
                "(${chain.joinToString("→") { it.kind.name }}), " +
                "${if (earnTheLadder) "EARNING" else "conceding"} the ladder, " +
                "ending on ${if (endOnBullseye) "a BULLSEYE" else "OUT_OF_GUESSES"}",
        )
        var n = 0
        var refused = 0
        // A fixed-length script cannot finish a 3-rung game — exhausting every rung takes nine misses,
        // and stopping early would record GAVE_UP for a game that simply ran out of script. Loop until
        // the game ends on its own; the cap is a runaway guard, not the plan.
        while (_state.value.phase == Phase.ASKING && n < MAX_SCRIPTED_GUESSES) {
            val st = _state.value
            val atTown = st.currentRung?.kind == RungKind.TOWN
            // S95 — both correction dials, and both are LOCAL TO THIS GUESS. A previous guess having
            // been bounced says nothing about where this one should go, and carrying the correction
            // forward is what let the constraint quietly rewrite the batch's distances.
            var rotation = 0
            var reach = 1.0
            // Retry the SAME scripted guess at a different bearing (then, if bearings run out, closer
            // in) until the map constraint accepts it. Both dials start fresh above, per guess.
            var accepted = false
            while (!accepted) {
                val target = when {
                    // Fire the bullseye only after the town rung has already taken a miss, so the odd
                    // games still record a town-rung band, its stub clue, and then the win.
                    endOnBullseye && atTown && st.guessesAtRung >= 1 -> LatLng(answer.lat, answer.lng)
                    // S95 — on an earning game the LAST of the three far misses becomes a near one, so
                    // the ladder is climbed rather than conceded and the country rung gets a warm
                    // reading. The two earlier misses still stand, so the game still spends real
                    // guesses at rung 0 first — which is what a player working it out does.
                    earnTheLadder && n == FAR_MISSES.lastIndex -> destinationPoint(
                        answer.lat, answer.lng,
                        EARNED_MISS_BEARING + rotation * (360.0 / SCRIPTED_ROTATIONS),
                        EARNED_MISS_KM * reach,
                    )
                    // The first three are far enough to be a different country essentially anywhere,
                    // which is what forces rung 0 to exhaust and reveal-and-advance to fire. The
                    // altitude is RECORDED, not assumed, so a Russia-sized exception shows up rather
                    // than corrupting. Nothing is established yet, so these are never refused.
                    n < FAR_MISSES.size -> FAR_MISSES[n].let { (km, brg) ->
                        destinationPoint(answer.lat, answer.lng, brg, km)
                    }
                    // Then inside the country, to exercise the within-rung bands at depth. For a giant
                    // these are often same-country/wrong-region, which is the region rung's own path.
                    // S96 — scaled to the established unit, not absolute km (see [SCRIPT_FAR_FRACTION]).
                    // S106 — and AIMED at that unit, not at an arbitrary bearing ([scriptedMissInside]).
                    else -> establishedRung(chain, st.rungIndex).let { unit ->
                        scriptedMissInside(
                            answerLat = answer.lat,
                            answerLng = answer.lng,
                            unit = unit,
                            desiredKm = scriptedMidRangeKm(
                                fraction = if (n % 2 == 0) SCRIPT_FAR_FRACTION else SCRIPT_NEAR_FRACTION,
                                unitSpanKm = unit?.spanKm,
                                bullseyeKm = bullseyeRadiusKm(scoringAreaKm2),
                            ) * reach,
                            bullseyeKm = bullseyeRadiusKm(scoringAreaKm2),
                            spin = n,
                            rotation = rotation,
                        )
                    }
                }
                // A refused pin costs the PLAYER nothing, and it must not cost the SCRIPT its
                // termination either. It does not advance `n` — no guess was spent, and pretending one
                // was would end games early and quietly under-test the ladder — so the runaway guard
                // is the refusal counter instead.
                accepted = resolveGuess(opener, target)
                if (!accepted) {
                    refused++
                    // Rotate through the compass at the intended distance first; only when every
                    // bearing has been refused is the unit genuinely smaller than the guess.
                    rotation++
                    if (rotation >= SCRIPTED_ROTATIONS) {
                        rotation = 0
                        reach *= REFUSED_REACH_SHRINK
                    }
                    if (refused >= MAX_SCRIPTED_REFUSALS) {
                        Log.w(
                            TAG,
                            "Ladder script refused $refused times on ${opener.anchorLabel} — no bearing " +
                                "or distance found inside the established unit",
                        )
                        break
                    }
                    delay(NOMINATIM_COURTESY_MS)
                }
            }
            if (!accepted) break
            n++
            // Nominatim asks for 1 req/sec. A miss pays for itself in generation time, but an ADVANCE
            // returns instantly (deterministic message, no model call), so two in a row would burst.
            delay(NOMINATIM_COURTESY_MS)
        }
        if (n >= MAX_SCRIPTED_GUESSES) {
            Log.w(TAG, "Ladder script hit the $MAX_SCRIPTED_GUESSES-guess cap on ${opener.anchorLabel} — game did not end on its own")
        }
    }

    // S66 — capture [count] random real-Wikivoyage places and persist them (ab-anchors.json, alongside
    // the session records) so the SAME places can be replayed against both prompt versions for the
    // place-matched prompt-review A/B. The random picker sets each anchor's resolvedTitle, so a replay
    // re-fetches the exact validated articles rather than fuzzily re-resolving by label. Dedups by label.
    fun captureAnchors(count: Int) {
        cancelInFlight()
        _state.value = GameState(phase = Phase.BATCH, loadingDetail = "Capturing $count random anchors…")
        openerJob = appScope.launch {
            val picked = mutableListOf<Anchor>()
            var attempts = 0
            while (picked.size < count && attempts < count * 4 && currentCoroutineContext().isActive) {
                attempts++
                val a = try {
                    anchorPicker.pick(lastAnchorLabel)
                } catch (c: CancellationException) {
                    throw c
                } catch (t: Throwable) {
                    Log.w(TAG, "Anchor capture pick failed (attempt $attempts)", t); continue
                }
                lastAnchorLabel = a.label
                if (picked.any { it.label == a.label }) continue
                picked += a
                Log.i(TAG, "Captured ${picked.size}/$count: ${a.label} (resolved=${a.resolvedTitle}) @ ${a.lat},${a.lng}")
                _state.update { it.copy(loadingDetail = "Captured ${picked.size}/$count — ${a.label}") }
            }
            // S111 — through the [RecordSink] seam rather than `java.io.File`, which was one of the
            // two platform imports holding `GameSession` on Android.
            val ok = recorder?.writeBlob(
                AB_ANCHORS_FILE,
                BatchJson.encodeToString(ListSerializer(Anchor.serializer()), picked),
            ) == true
            _state.update {
                it.copy(
                    phase = Phase.BATCH_DONE,
                    loadingDetail = if (ok) {
                        "Captured ${picked.size} anchors to $AB_ANCHORS_FILE — pull it (backup), then run the A/B batch."
                    } else {
                        "Captured ${picked.size} anchors but FAILED to write $AB_ANCHORS_FILE (no recorder dir)."
                    },
                )
            }
        }
    }

    /** The list [captureAnchors] wrote, or null when nothing was captured or it does not parse. */
    private fun readCapturedAnchors(): List<Anchor>? = recorder?.readBlob(AB_ANCHORS_FILE)?.let { blob ->
        runCatching { BatchJson.decodeFromString(ListSerializer(Anchor.serializer()), blob) }.getOrNull()
    }

    // S66 — replay the captured anchor list (see [captureAnchors]) through the real opener + clue
    // pipeline. Run once on the baseline prompts, once on the rewrite → a place-matched A/B on the same
    // real-random places. Errors to Phase.ERROR if nothing has been captured yet.
    // S83 — [arm] picks the menu-line shape. Run it once per arm over the SAME captured file: that is
    // what makes the A/B place-matched rather than a re-draw.
    fun replayCapturedBatch(
        arm: FeedArm = FeedArm.A_DESCRIPTION,
        withNearPin: Boolean = false,
        pinPlacement: PinPlacement = PinPlacement.FIRST,
        angle: BonsaiPrompts.OpenerAngle? = BonsaiPrompts.OpenerAngle.WEATHER_V11,
    ) {
        val anchors = readCapturedAnchors()
        if (anchors.isNullOrEmpty()) {
            _state.value = GameState(
                phase = Phase.ERROR,
                loadingDetail = "No $AB_ANCHORS_FILE to replay — capture random anchors first.",
            )
            return
        }
        runBatch(
            anchors.size, fixed = anchors, arm = arm,
            withNearPin = withNearPin, pinPlacement = pinPlacement, angle = angle,
        )
    }

    /**
     * S98 — **the single writer of a delivered clue**, and therefore the single place the rung's
     * clue budget is spent.
     *
     * Both callers used to increment `cluesAtRung` themselves before calling in. That was survivable
     * while [serveRungClueIfDue] was the only real path, and it stops being so once [askForClue] can
     * fire: an early return here would leave the budget spent, the request flag stuck true and the
     * Commit button dead for the rest of the game. The rule the doc already claimed — *spent only
     * when a clue is actually delivered* — is now enforced by there being one place that can spend
     * it. A request that cannot be met clears its own flag instead.
     */
    private fun tryFulfillClueRequest(waitMs: Long = 0L) {
        val s = _state.value
        if (!s.clueRequested) return
        // S99 — the clue for THIS rung, not the head of the queue. See [GameState.queuedClueHere]:
        // with two rungs serving, popping blindly can serve a town clue to a player still hunting the
        // country, and that clue was cleared to name the country.
        val head = s.queuedClueHere
        val opener = s.opener
        if (head == null || opener == null) {
            _state.update { it.copy(clueRequested = false) }
            return
        }

        _state.update {
            it.copy(
                revealedClues = it.revealedClues + head,
                queuedClues = it.queuedClues - head,
                cluesAtRung = it.cluesAtRung + 1,
                clueRequested = false,
                timeline = it.timeline + TimelineEvent.ClueRevealed(head),
            )
        }

        // Session 38 — the honest-failure leak-END is OFF for the clue loop. The S37 lens set is
        // DESIGNED to name distinctive features (York Minster, Yorkshire pudding, a named ferry),
        // which the bare-token [detectAnchorLeak] can't tell from Pip actually stating his location
        // ([[feedback-answer-leak-definition]]: named features are clues, not leaks). Ending the game
        // on those broke the loop (e.g. "Yorkshire pudding" ⊃ "york"). We still RECORD the flag for
        // measurement — read it in the recorder JSON, don't act on it.
        // S97 — the generation's own metadata rides in on [RevealedClue.gen] so this stays the single
        // writer of a served clue's record on the PLAYED path.
        // S123 — `s` is the pre-update snapshot, which is right: the mask depends on the rung, the
        // chain and the outcome, and none of them move when a clue is added to the timeline.
        record?.clueReveals?.add(
            servedClueRecord(head, opener.anchorLabel, waitMs, s.hiddenPhrases(), clueIndex = s.cluesAtRung),
        )
    }

    /**
     * S123 — the phrases a player standing at [rungIndex] would still have covered.
     *
     * [runClueOnlyBatch] walks the chain itself and never advances [GameState.rungIndex], so it
     * cannot ask the projection what it is hiding — it asks [resolvedSeverityAt], the same mapping
     * `GameState.hiddenPhrases` uses, with the index it is actually on. Empty off the mask arm,
     * which is what keeps [servedClueRecord]'s null honest.
     */
    /** S132 — the win discs a clue's text adds, from the current game's pool; see `named_landmarks`. */
    private fun clueLandmarks(text: String?): List<Landmark>? {
        val opener = _state.value.opener ?: return null
        return text?.takeIf { it.isNotBlank() }?.let { landmarksNamedIn(it, opener.pickedItems + opener.reserveMenu).distinct() }
    }

    /** S154 — the record's mask, with the arm's word cover; the one place the recorder calls the mask. */
    private fun cover(text: String, hidden: List<String>, anchorLabel: String): String =
        maskForbidden(text, hidden, if (armRails.maskAnswerWords) answerWordsHiddenAt(anchorLabel, hidden) else emptySet())

    private fun hiddenAtRung(opener: OpenerInfo, chain: List<Rung>, rungIndex: Int): List<String> =
        if (!armRails.maskAnswerTerms) emptyList()
        else phrasesHiddenAt(opener.anchorLabel, opener.placeContext, resolvedSeverityAt(chain, rungIndex))

    /**
     * S100 — one served clue's record row, extracted from [tryFulfillClueRequest].
     *
     * Extracted because [runClueOnlyBatch] serves clues with no player to deliver them to, and a
     * second hand-written copy of this row is how two batches end up with quietly different fields —
     * `text` is what the human read needs and `fed_items` is what makes *grounded?* and *new?*
     * answerable offline at all, so neither may be present in one writer and absent in the other.
     */
    private fun servedClueRecord(
        clue: RevealedClue,
        anchorLabel: String,
        waitMs: Long?,
        // S123 — **the phrases covered on screen at the moment this clue arrived.** Required rather
        // than defaulted: an omitted list would silently record an unmasked string as the display
        // copy, which is the exact failure mode a field named for what the player saw must not have.
        hidden: List<String>,
        // S108 — **which clue at this rung this was**, counted before the reveal increments it. It is
        // the placement row's own column: *"which rung did it fire on, and had that rung anything
        // else to say"* is a join of this index against whether a text row exists at the same rung,
        // and neither half is recoverable from a timestamp.
        clueIndex: Int? = null,
    ): ClueRevealRecord {
        // Session 38 — the honest-failure leak-END is OFF for the clue loop. The S37 lens set is
        // DESIGNED to name distinctive features (York Minster, Yorkshire pudding, a named ferry),
        // which the bare-token [detectAnchorLeak] can't tell from Pip actually stating his location
        // ([[feedback-answer-leak-definition]]: named features are clues, not leaks). Ending the game
        // on those broke the loop (e.g. "Yorkshire pudding" ⊃ "york"). We still RECORD the flag for
        // measurement — read it in the recorder JSON, don't act on it.
        // S62 — the photo clue has no text; it can't leak the anchor name, so skip the check.
        // S111 — bound locally: `text` is now a public property of another MODULE and Kotlin will
        // not smart-cast across that boundary. Same value, same check.
        val clueText = clue.text
        val isLeak = clueText != null && detectAnchorLeak(clueText, anchorLabel) != Leak4a.NONE
        // S123 — see [ClueRevealRecord.maskedText]. Null off the mask arm, so a null reads as "this
        // game did not cover anything" rather than as "nothing here needed covering".
        val masked = if (armRails.maskAnswerTerms) clueText?.let { cover(it, hidden, anchorLabel) } else null
        return ClueRevealRecord(
            rung = clue.rung?.name ?: "PHOTO",
            revealedIso = isoNow(),
            anchorLeak = isLeak,
            text = clue.text,
            maskedText = masked,
            namedLandmarks = clueLandmarks(clueText),
            fedItems = clue.gen?.fedItems ?: emptyList(),
            fedSlice = clue.gen?.fedSlice,
            leadSection = clue.gen?.leadSection,
            sliceWindow = clue.gen?.sliceWindow,
            typedForbidden = clue.gen?.typedForbidden,
            leaked = clue.gen?.leaked ?: emptyList(),
            named = clue.gen?.named,
            attempts = clue.gen?.attempts,
            // S127 — null when there is no generation at all (the postcard photo), which is the same
            // "cannot answer" a pre-S127 record carries, rather than an empty list claiming a loop
            // ran and did nothing.
            attemptOutcomes = clue.gen?.attemptOutcomes,
            durationMs = clue.gen?.durationMs,
            // S98 — the two halves of "did the player wait", and they are different questions.
            // [ClueGeneration.durationMs] is what the clue COST; [waitMs] is what the player
            // actually sat through, which is ~0 whenever the queue had one ready. The
            // pre-registered read asks for the second and S97 could only report the first.
            // Null in a clue-only batch: there is no player, so there is no wait to report, and a
            // zero would read as "the queue had one ready" rather than "the question does not apply".
            waitMs = waitMs,
            pregenerated = clue.gen?.pregenerated,
            clueIndex = clueIndex,
            // S108 — the unit channel's own four facts. Null on a text clue and on the town's
            // postcard, so a reader can separate the three producers of a row at the same rung.
            imageUrl = clue.unitImage?.url ?: clue.itemImage?.url,
            imageFile = clue.unitImage?.file ?: clue.itemImage?.file,
            imageProperty = clue.unitImage?.property ?: clue.itemImage?.let { ITEM_IMAGE_PROPERTY },
            imageQid = clue.unitImage?.qid ?: clue.itemImage?.qid,
            imageCandidates = clue.unitImage?.candidates ?: clue.itemImage?.candidates,
            // S109 — the town channel's own three, plus the blurred url the bubble actually showed.
            // Null on a unit image, which is of the unit and has no item to have chosen among.
            imageItem = clue.itemImage?.item,
            imageSource = clue.itemImage?.source,
            imageNamed = clue.itemImage?.named,
            // S126 — either channel's covered url, because both channels now arrive covered and
            // a record that only knows about one cannot say what the player was actually shown.
            imageBlurUrl = clue.itemImage?.blurUrl ?: clue.unitImage?.blurUrl,
        )
    }

    private fun endGame(outcome: GameOutcome) {
        narrator.cancel()
        cluePrefetchJob?.cancel()
        // S98 — a pre-generated clue the player never reached leaves a row, and that row is the
        // architecture's own cost. Without it the record is silently biased: S97 wrote one row per
        // clue ATTEMPTED, and pre-generation would otherwise write one per clue DELIVERED, so a
        // batch would read as cheaper than it is while the count of generations rose.
        val endOpener = _state.value.opener
        val endChain = _state.value.chain
        _state.value.queuedClues.forEach { c ->
            // S132 — **the display copy too, masked as it would have been on arrival at its own
            // rung.** This row carried `text` and no `masked_text`, so a clue nobody reached had no
            // record of what a player would see — and the web game serves exactly these (a third of
            // the S128 queue). The mask is Kotlin policy; the export copies it, it never recomputes.
            val rungIndex = endChain.indexOfFirst { it.kind == c.rung }
            val masked = if (armRails.maskAnswerTerms && endOpener != null && rungIndex >= 0) {
                c.text?.let { cover(it, hiddenAtRung(endOpener, endChain, rungIndex), endOpener.anchorLabel) }
            } else {
                null
            }
            record?.clueReveals?.add(
                ClueRevealRecord(
                    rung = c.rung?.name ?: "PHOTO",
                    revealedIso = isoNow(),
                    anchorLeak = false,
                    served = false,
                    text = c.text,
                    maskedText = masked,
                    namedLandmarks = clueLandmarks(c.text),
                    fedItems = c.gen?.fedItems ?: emptyList(),
                    fedSlice = c.gen?.fedSlice,
                    leadSection = c.gen?.leadSection,
                    sliceWindow = c.gen?.sliceWindow,
                    typedForbidden = c.gen?.typedForbidden,
                    leaked = c.gen?.leaked ?: emptyList(),
                    named = c.gen?.named,
                    attempts = c.gen?.attempts,
                    durationMs = c.gen?.durationMs,
                    pregenerated = c.gen?.pregenerated,
                    // S108 — a unit image queued and never reached is the channel's own cost, in the
                    // same way a pre-generated clue nobody read is the prefetch's (S98). Without
                    // these the supply half of the read would count only the games that got far
                    // enough down the ladder to see it.
                    imageUrl = c.unitImage?.url ?: c.itemImage?.url,
                    imageFile = c.unitImage?.file ?: c.itemImage?.file,
                    imageProperty = c.unitImage?.property ?: c.itemImage?.let { ITEM_IMAGE_PROPERTY },
                    imageQid = c.unitImage?.qid ?: c.itemImage?.qid,
                    imageCandidates = c.unitImage?.candidates ?: c.itemImage?.candidates,
                    // S109 — and a town image that was generated and never reached the player is the
                    // channel's own cost in exactly the way S98's unread clue is the prefetch's. The
                    // town rung deals three slices and serves at most two, so this row is the
                    // difference between *supply* and *supply the player saw* — read them apart.
                    imageItem = c.itemImage?.item,
                    imageSource = c.itemImage?.source,
                    imageNamed = c.itemImage?.named,
                    imageBlurUrl = c.itemImage?.blurUrl ?: c.unitImage?.blurUrl,
                    note = "pre-generated, never reached the player",
                ),
            )
        }
        finalizeRecord(outcome)
        _state.update {
            it.copy(
                phase = Phase.REVEALED,
                correctGuess = outcome == GameOutcome.GUESSED_CORRECTLY,
                outcome = outcome,
                clueRequested = false,
            )
        }
    }

    private fun finalizeRecord(outcome: GameOutcome) {
        val builder = record ?: return
        record = null
        if (recorder == null) return
        recorder.write(builder.build(endedIso = isoNow(), outcome = outcome))
    }

    private fun cancelInFlight() {
        openerJob?.cancel()
        cluePrefetchJob?.cancel()
        narrator.cancel()
    }

    /**
     * S112 — one line for a game that could not be played. See [BatchFailure].
     *
     * The message is the exception's own, verbatim: `AppleNarratorError` names its failure mode
     * (`CONTEXT WINDOW EXCEEDED — …`, `REFUSED — guardrail violation`), and those are different
     * findings about the arm that a generic string would merge.
     */
    private fun batchFailure(anchorLabel: String, t: Throwable) = BatchFailure(
        anchorLabel = anchorLabel,
        error = t.message ?: "(no message)",
        errorType = t::class.simpleName,
        promptChars = lastPromptChars,
        armRails = armRails,
        agentic = (t as? PlannerFailure)?.record ?: lastAgentic,
        userMessage = lastAgenticUserMessage.takeIf { t !is PlannerFailure },
    )

    /**
     * S112 — substitute the replay's frozen weather, or record this anchor's as the frozen one.
     *
     * A no-op unless [frozenLive] is non-null, which only [runBatch] sets and only for a replay over
     * a fixed anchor list. Writes through on every new anchor rather than once at the end, so a run
     * that is interrupted still leaves the arms that follow it something to match.
     */
    private fun withFrozenContext(anchor: Anchor, ctx: ItineraryContext): ItineraryContext {
        val frozen = frozenContext ?: return ctx
        frozen[anchor.label]?.let {
            if (it != ctx) {
                Log.i(
                    TAG,
                    "Frozen context for ${anchor.label}: replaying the first arm's fetch — " +
                        "${it.nearPins.size} pin(s), ${it.live?.conditionNow ?: "no"} weather",
                )
            }
            return it
        }
        frozen[anchor.label] = ctx
        recorder?.writeBlob(
            FROZEN_CONTEXT_FILE,
            BatchJson.encodeToString(MapSerializer(String.serializer(), ItineraryContext.serializer()), frozen),
        )
        return ctx
    }

    /**
     * S188 — **pin variety on main** (`pin-variety` decision 1): the near-pins fetched at the row's centre, through the same
     * fetch (so the same categories, ranking and redaction), and nothing else of [ctx] moves: the weather and place are the
     * answer's, frozen on the label, so a moved row pairs with its control. Not frozen itself: each row is played once per
     * arm. Off, on a row with no centre, on a fallback row, and on the `agentic-open` arm (its sights move instead,
     * decision 2), this returns [ctx] untouched. A failed fetch feeds no pins rather than the answer's.
     */
    private suspend fun withCentredPins(anchor: Anchor, ctx: ItineraryContext, withNearPin: Boolean): ItineraryContext {
        val c = anchor.centre?.searchFrom ?: return ctx
        if (!armRails.pinCentre || !withNearPin || (armRails.agenticDay && armRails.agenticOpen)) return ctx
        val pins = try {
            itineraryContext?.invoke(anchor.copy(lat = c.lat, lng = c.lng), true)?.nearPins
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w(TAG, "Centred near-pin fetch failed for ${anchor.rowKey}", t); null
        } ?: emptyList()
        Log.i(TAG, "Pin centre for ${anchor.rowKey}: ${c.listing} (${c.kmFromAnswer} km) — ${pins.size} near-pin(s)")
        return ctx.copy(nearPins = pins)
    }

    /** Load the replay's frozen context, or start collecting it if this is the first arm. */
    private fun beginFrozenContext() {
        val existing = recorder?.readBlob(FROZEN_CONTEXT_FILE)?.let { blob ->
            runCatching {
                BatchJson.decodeFromString(MapSerializer(String.serializer(), ItineraryContext.serializer()), blob)
            }.getOrNull()
        }
        frozenContext = existing?.toMutableMap() ?: mutableMapOf()
        // S187 — the open data freezes with the context: same switch, same lifetime.
        frozenOpenDay = recorder?.readBlob(OPEN_DAY_FILE)?.let { blob ->
            runCatching { BatchJson.decodeFromString(MapSerializer(String.serializer(), OpenDayData.serializer()), blob) }.getOrNull()
        }?.toMutableMap() ?: mutableMapOf()
        Log.i(
            TAG,
            "Place-matched replay: ${frozenContext?.size ?: 0} anchor(s) of frozen context loaded from $FROZEN_CONTEXT_FILE",
        )
    }

    /** Write the batch's failures beside its records, or nothing at all if there were none. */
    private fun writeBatchFailures(failures: List<BatchFailure>) {
        if (failures.isEmpty()) return
        val ok = recorder?.writeBlob(
            BATCH_FAILURES_FILE,
            BatchJson.encodeToString(ListSerializer(BatchFailure.serializer()), failures),
        ) == true
        Log.w(
            TAG,
            "${failures.size} game(s) could not be played" +
                (if (ok) ", written to $BATCH_FAILURES_FILE" else " and $BATCH_FAILURES_FILE could NOT be written") +
                ": " + failures.joinToString(" · ") { "${it.anchorLabel} (${it.promptChars ?: "?"} chars) ${it.error}" },
        )
    }

    /** The batch's completion line says what did not run, so the denominator is on screen. */
    private fun failuresSuffix(failures: List<BatchFailure>) =
        if (failures.isEmpty()) "." else " — ${failures.size} could NOT run, see $BATCH_FAILURES_FILE."

    private fun newRecordBuilder(anchor: Anchor) = GameRecordBuilder(
        sessionId = newSessionId(anchorLabel = anchor.label),
        sessionLabel = SESSION_LABEL,
        startedIso = isoNow(),
        // S110 — every one of these comes off the NARRATOR now. They were a constant and a
        // constructor param, which wrote "Bonsai 4B Q1_0" onto whatever the active arm produced.
        modelName = narrator.modelName,
        modelPath = narrator.modelPath,
        modelVersion = narrator.modelVersion,
        backend = narrator.backend,
        gitCommit = gitCommit,
        anchorLabel = anchor.label,
        armRails = armRails,
    )

    /**
     * S81 Phase 2 — the host harness's pick key, ported from `tune_opener.pick`.
     *
     * Compared lexicographically, higher is better: `clean` first, then termination, then how much of
     * the menu the opener actually used, then brevity. `clean` deliberately folds in `endsClean`, so a
     * candidate that leaks AND terminates still loses to one that merely terminates — the same
     * ordering the v4→v9 lineage was read against.
     */
    // S113 — `internal` rather than `private` so the comparator can be read by a test. A ranking
    // whose only check is the batch it produced is a fix and its instrument written in one sitting
    // (S103); `compareValuesBy` is exactly the shape where a reordered term still compiles.
    internal data class OpenerPickKey(
        val clean: Boolean,
        val endsClean: Boolean,
        val named: Int,
        val words: Int,
        val nextDay: Boolean,
        val leaked: List<String> = emptyList(),
        /** S113 — does one sentence occur [OPENER_LOOP_REPEATS]+ times? */
        val looping: Boolean = false,
        /** S113 — whether THIS ARM lets [looping] participate. Off for every prior measurement. */
        val loopAware: Boolean = false,
    ) : Comparable<OpenerPickKey> {
        /**
         * S113 — **true unless this arm is loop-aware and this attempt loops.**
         *
         * It sits directly above [named], which is the term it corrects. Across 68 openers a RUNAWAY
         * names a median of 8 fed items against 2 for everything else, so `named` — the deciding term
         * once `clean` and `endsClean` tie — is maximised by the failure. Where the retry gave the
         * picker a real choice it kept the MORE repetitive attempt 11 times to 3, discarding a clean
         * 144-word Cape Town opener for a 426-word one repeating a line twelve times.
         *
         * Above [named] and below [endsClean] on purpose: this corrects one term, it does not
         * re-rank the key. See `docs/test-results/session-113/the-picker-selects-the-list.md`.
         */
        private val notLooping: Boolean get() = !(loopAware && looping)

        override fun compareTo(other: OpenerPickKey): Int = compareValuesBy(
            this, other,
            { it.clean }, { it.endsClean }, { it.notLooping }, { it.named }, { -it.words },
        )

        /** S83 — the serializable face of the key, for the record. [menuSize] gives `named` a base. */
        fun toScore(menuSize: Int) = OpenerPickScore(
            clean = clean,
            endsClean = endsClean,
            nextDay = nextDay,
            named = named,
            menuSize = menuSize,
            words = words,
            leaked = leaked,
            looping = looping,
        )
    }

    private fun openerPickKey(
        text: String,
        anchorLabel: String,
        ctx: PlaceContext,
        menu: List<Listing>,
    ): OpenerPickKey {
        val leaked = leaksLocation(text, anchorLabel, ctx, menu)
        // The scripted "head home" close is gone, so an opener that runs on into a second day is the
        // remaining shape failure; the host counts it against `clean` the same way a leak is.
        val nextDay = text.contains("the next day", ignoreCase = true) ||
            text.contains("the next night", ignoreCase = true)
        val endsClean = text.trimEnd().lastOrNull() in TERMINAL_PUNCTUATION_CHARS
        return OpenerPickKey(
            clean = leaked.isEmpty() && endsClean && !nextDay,
            endsClean = endsClean,
            named = countNamedMenuItems(text, menu),
            words = text.split(Regex("\\s+")).count { it.isNotBlank() },
            nextDay = nextDay,
            looping = worstSentenceRepeat(text) >= OPENER_LOOP_REPEATS,
            loopAware = armRails.loopAwarePick,
            // S82 — WHICH term leaked, not just that one did. `clean=false` alone can't be read: a
            // real bare-name leak and an accepted-by-design flag (a forbidden phrase that genuinely
            // appears in the place's own fed material) look identical from outside. S83's read needs
            // to tell them apart.
            leaked = leaked,
        )
    }

    // S63 — how many of the menu stops the opener actually named. A ranking term now, not a gate.
    // S94: still MENU-ONLY on purpose — this is what `OpenerPickScore.named` records, and every
    // offline read since S83 is scored against it. The gate's wider count lives in [namedFedItems].
    private fun countNamedMenuItems(text: String, menu: List<Listing>): Int =
        menu.count { namedInOpener(it.name, text) }

    /**
     * S83 — prefill as a share of the attempt's wall clock, for the log line.
     *
     * Against `durationMs` (the seam's own measurement) rather than `promptMs + genMs`, because the
     * question is what fraction of the wait the user actually sits through is prefill — staging and
     * the JNI round-trip are part of that wait. `—` when the backend reports no prefill stats.
     */
    private fun prefillShare(a: OpenerAttempt): String {
        val total = a.durationMs ?: return "—"
        val prompt = a.promptMs ?: return "—"
        if (total <= 0L || prompt <= 0.0) return "—"
        return "${(prompt / total * 100).toInt()}%"
    }

    /**
     * Session 46 (itinerary spike) — the content-pivot opener. Replaces the two-stage appetite×form
     * STORY with ONE data-rich generation: fetch the distilled distinctive stops (the strength — the
     * existing distiller), the itinerary context (country/language steering + image + food + transit),
     * then generate a short voiced itinerary from all of it. The reframe (S46 playtest): E2B can't tell
     * varied sustained stories (the stock-beat armature buries the locating signal), so we keep the day
     * AS an itinerary and hand it the country/language it was missing. Small-N with a light leak pick.
     */
    private suspend fun generateItinerary(
        anchor: Anchor,
        // S83 — the A/B's one variable. The played game always runs arm A; only the dev-dialog
        // replay can select B, so an experiment cannot leak into normal play.
        arm: FeedArm = FeedArm.A_DESCRIPTION,
        // S88 — the near-pin arm, deliberately a SEPARATE axis from [FeedArm]. FeedArm decides the
        // shape of a listing's own line; this decides whether lines that are not listings at all join
        // the menu. Folding it into the enum would have made "pin + typed fields" inexpressible and,
        // worse, made an arm label ambiguous about which of two changes it names.
        //
        // S89 — no longer an experiment on the played path: `startGame` passes true. It stays a
        // parameter because the BATCH still needs both arms, and the pinless one is the baseline
        // every naming number is read against.
        withNearPin: Boolean = false,
        // S90 — THE GATE. A third axis for the same reason the second one exists: it names ONE change
        // (where the pin lines sit), so an arm label can't be ambiguous about which change it means.
        // Only the dev-dialog replay selects MIDDLE; the played game keeps the measured FIRST.
        pinPlacement: PinPlacement = PinPlacement.FIRST,
        // S90 — which task variant wrote this one, or null to pick a rotation cell from what this
        // game's data can actually answer. Defaults to v11 verbatim, so every existing caller keeps
        // the arm all prior numbers were measured under; the subtraction and the rotation are opt-in
        // from the dev dialog until a read adopts one.
        fixedAngle: BonsaiPrompts.OpenerAngle? = BonsaiPrompts.OpenerAngle.WEATHER_V11,
        // Which cell a rotating game lands on — the batch's game index. Ignored when [fixedAngle] is set.
        rotationIndex: Int = 0,
    ): Pair<OpenerInfo, OpenerCell> {
        _state.update { it.copy(loadingDetail = "Pip is asking around…") }
        // S187 — a coverage pin's menu is the arm's open data (`agentic-open` decision 6); Wikivoyage is never resolved.
        val fetch = if (anchor.open != null) openMenuFetch(anchor) else menuFetchSource(anchor, 0)
        if (fetch !is MenuFetch.Success) {
            throw OpenerFailure(
                errorKindFor(if (fetch is MenuFetch.AnchorExhausted) "anchor_exhausted" else "menu_fetch"),
                (fetch as? MenuFetch.Failure)?.message ?: "menu fetch failed for ${anchor.label}",
            )
        }
        val stops = fetch.menu
        val coord = fetch.coord

        _state.update { it.copy(loadingDetail = "Pip is finding their way around…") }
        val fetchedCtx = try {
            itineraryContext?.invoke(anchor, withNearPin)
        } catch (c: CancellationException) {
            throw c
        } catch (t: Throwable) {
            Log.w(TAG, "Itinerary context failed for ${anchor.label}", t)
            null
        } ?: ItineraryContext(PlaceContext(null, null), null, null)
        // S112 — inside a place-matched replay the whole fetched context is whatever the FIRST arm
        // got, so the arms differ by the prompt alone. Outside one this returns `fetchedCtx` untouched.
        // S188 — pin variety: main's near-pins come from the row's centre; the weather and place stay the frozen answer's.
        val ctx = withCentredPins(anchor, withFrozenContext(anchor, fetchedCtx), withNearPin)

        _state.update { it.copy(loadingDetail = "Pip is writing about it…") }
        // S80 Phase 0 — the Bonsai-tuned v9 scaffold replaces the E2B GUESS_ITINERARY persona. The
        // SENSE-LENS append goes with it: it is an E2B register compensation (S48), and v9's register
        // is carried by its own "real specifics" clause — stacking both would confound the first
        // on-device read ([[feedback-subtract-dont-port-for-new-model]]). `SenseLens` itself is
        // deleted in Phase 2 along with the rest of the compensation stack.
        //
        // The MESSAGE around the scaffold is still E2B-shaped (capped stops, climate prose, Get-around),
        // so expect worse output than the host-side v9 read until Phase 1 rebuilds the data layer. That
        // is the plan, not a scaffold regression.
        // S86 — v11 = v9 with the town ban scoped to Pip's own statement, the listing's name
        // explicitly permitted, and the measured-inert E2B rails subtracted. Reject the arm by
        // swapping both constants back to `OPENER_SYSTEM_V9` / `OPENER_TASK_V9`, which stay in the
        // file byte-exact for exactly that purpose.
        // S112 — the arm's rail, defaulting to v11. [OpenerRail.V11] IS `OPENER_SYSTEM_V11`, asserted
        // in `OpenerRailPartsTest`, so a default-constructed session feeds the byte-exact S111 prompt.
        val sys = armRails.openerRail.system
        // S90 — the rotation cell is chosen HERE, after the fetch, because its whole point is that it
        // is gated on what came back. Choosing it up front would let a cell name a stop this anchor
        // does not have, which is an instruction to invent one.
        // S91 — the pin channel is deduped against the menu BEFORE anything reads it, so the gate,
        // the message and the record all see the same list: what was actually fed. A pin whose name
        // is already a listing name was spending the message's most valuable slot on a line the model
        // already had — 52% of recorded pin-bearing games ([NearPin.withoutMenuDuplicates]).
        // S98 — THE HOLD-BACK, and the OPENER IS FED FIRST. The dedup runs first (so we never
        // reserve a pin the menu already carries); then, only if there are more than
        // [OPENER_MIN_PINS], the head of the sitelink ranking is split off for the clues and never
        // reaches [buildItineraryUserMessage]. At or below the floor the opener keeps every pin and
        // the clue slices fall back to menu listings, which is what S97 fed throughout.
        //
        // `pins` keeps its meaning throughout the rest of this function — **what the opener was
        // fed** — so the viability gate, the angle rotation and the record all continue to count the
        // same list, and none of them can credit the opener for something it was never given.
        // S111 — the split moved to `OpenerPins.kt` in `commonMain` so the iOS arm applies the
        // identical hold-back. Same arithmetic, same constants, one implementation.
        val ranked = ctx.nearPins.withoutMenuDuplicates(stops)
        // S164 — the planned-day arm splits on distance first (`splitOpenerPinsWithinReach`); OFF is S98's split.
        val (pins, cluePins) = if (armRails.pinsWithinReach) {
            splitOpenerPinsWithinReach(ranked, STOP_FURTHER_KM)
        } else {
            splitOpenerPins(ranked)
        }
        if (cluePins.isNotEmpty()) {
            Log.i(
                TAG,
                "Reserved ${cluePins.size} pin(s) for the clues at ${anchor.label} " +
                    "(${cluePins.joinToString(" · ") { it.label }}); the opener is fed ${pins.size}",
            )
        }
        // S113 — `armRails.rotateAngle` overrides the caller's fixed cell. See that field: the arm is
        // the thing that varies, and a second way to set the same policy is a rail with two rules.
        val fixed = when (armRails.anglePolicy) {
            AnglePolicy.CALLER -> fixedAngle
            AnglePolicy.ROTATE -> null
            AnglePolicy.HOME -> BonsaiPrompts.OpenerAngle.WEATHER_V11_HOME
        }
        val angle = fixed
            ?: BonsaiPrompts.OpenerAngle.rotating(rotationIndex, stops, pins)
        if (fixed == null) {
            Log.i(TAG, "Opener angle for ${anchor.label}: ${angle.name} (${stops.size} stops, ${pins.size} pins)")
        }
        // S179 — THE AGENTIC ARM (`agentic-day-probe` §4). Everything above is the control's: the fetch, the context, the
        // pin split and the angle (chosen from what the GAME fetched, so the task line matches the control's). From here
        // only the feed changes: pass 1's stops replace the menu and the pins, and every gate below judges what pass 2
        // was fed. The clue stage keeps the game's own menu and pins ([OpenerInfo] below is unchanged).
        val agentic = when {
            !armRails.agenticDay -> null
            // S187 — the open-data arm: near-pins at 5 km, food by research bounded by OSM, one picker (`OpenDay.kt`).
            armRails.agenticOpen -> planOpenTheDay(anchor, ctx)
            // S186 — the MapKit arm: the list, pass 1 with no tools, the stops' detail (`ListDay.kt`).
            armRails.agenticList -> planFromTheList(anchor, coord, ctx)
            else -> planTheDay(anchor, coord, ctx)
        }
        lastAgentic = agentic
        val plannedStops = agentic?.fedStops()
        val fedMenu = plannedStops?.map { it.listing } ?: stops
        val fedPins = if (agentic != null) emptyList() else pins
        val userMsg = buildItineraryUserMessage(
            menu = fedMenu,
            placeContext = ctx.placeContext,
            live = ctx.live,
            // S148 — the rail carries the task's story shape, so both halves move together.
            task = angle.task(armRails.openerRail.story),
            arm = arm,
            // S89 — ALL the fetched pins, not the head of the ranking. The arm that measured the 3×
            // naming lift fed all of them, and S88 watched the model use several in one piece (4 of 5
            // at Semarang); feeding one would be a different arm than the one that was read
            // ([[feedback-verify-the-control-is-held]]). Empty when the arm is off or the anchor
            // genuinely has no pin — one in eight, and the playtest is meant to notice those.
            nearPins = fedPins,
            pinPlacement = pinPlacement,
            // S118 — the framing arm, read off the declared rails like every other one.
            pinFraming = armRails.pinFraming,
            countryLean = armRails.openerRail.countryLean,
            countryName = armRails.openerRail.countryName,
            weatherFelt = armRails.openerRail.weatherFelt,
            weatherOneFigure = armRails.openerRail.weatherOneFigure,
            weatherNoFigure = armRails.openerRail.weatherNoFigure,
            // S163 — the anchor: the point the pins' `km` was measured from, so pins and listings share a ruler.
            stopDistanceOrigin = if (armRails.openerRail.stopDistance) anchor.lat to anchor.lng else null,
            // S170 — the feed-order arm: the same lines, banded by distance within each block.
            feedOrder = armRails.feedOrder,
            plannedStops = plannedStops,
        )

        // S112 — **the prompt's SIZE, logged before it is sent.** A generation that fails on the
        // context window writes no record ([runBatch] discards the partial), so S111's two
        // `CONTEXT WINDOW EXCEEDED` games left no measurement of the one quantity that explains them
        // — and the session after it was left inferring the feed was "too big at the top tail" from
        // eight records that all fitted. The size is knowable before the call; print it there
        // ([[feedback-judge-content-not-shape]] — read the artefact, not the account).
        lastPromptChars = sys.length + userMsg.length
        if (agentic != null) lastAgenticUserMessage = userMsg
        Log.i(
            TAG,
            "Opener prompt for ${anchor.label}: sys ${sys.length} + user ${userMsg.length} = " +
                "${sys.length + userMsg.length} chars (${fedMenu.size} menu, ${fedPins.size} pins, " +
                "longest line ${userMsg.lineSequence().filter { it.startsWith("- ") }.maxOfOrNull { it.length } ?: 0})",
        )

        // S81 Phase 2 — THE HOST PICKER, ported. The app's own tier scheme (3 = clean and names
        // ≥ MIN_NAMED_STOPS, 2 = clean, 1 = leaks) ignored TERMINATION entirely, so it could prefer a
        // candidate that trails off mid-sentence over one that finishes — and termination is the axis
        // v9's adoption actually rests on (all-candidate ends_clean 22/30 → 29/30 was the replicated
        // result; the naming difference that the tiers optimise for did NOT replicate and sits inside
        // a ~20pp noise floor, [[feedback-fresh-anchors-each-pass]]).
        //
        // The host key is a lexicographic tuple, best-first:
        //   (clean, ends_clean, named, -words)   where clean = no leak AND ends_clean AND no next_day
        // so a clean candidate always beats a leaking one, termination breaks the next tie, naming the
        // one after that, and brevity last. Same ordering the whole v4→v9 lineage was read against.
        //
        // There is no early break any more. The old one exited on the first tier-3, which made the
        // pick order-dependent; with N cut to 2 the saving is one generation at most, and comparing
        // both is what the key is for.
        // S113 — **a paired replay of a SAMPLED arm is only paired if the seed is too.** Run 5 ran
        // two arms over identical prompts, identical decoder settings and the same anchors, and came
        // back different on all twelve games: `Random.nextInt` is drawn per run, so 0 of 12 seeds
        // matched. Pairing removed place variance and left sampling variance untouched — which is
        // the difference between "one draw, one variable changed" and "two independent draws".
        //
        // Default OFF so the Bonsai arm keeps the seeds every prior number was measured under.
        // S188 — keyed on the ROW (`label#k` on a centred row, else the label: every prior seed unchanged), so an anchor's
        // three rows differ by the sampler on every arm, and a moved row pairs with its control row by seed.
        val seedBase = if (armRails.deterministicSeed) stableSeedFor(anchor.rowKey)
        else Random.nextInt(0, 900_000)
        val attempts = mutableListOf<OpenerAttempt>()
        var best: Pair<Int, String>? = null
        var bestKey: OpenerPickKey? = null
        // S92 — extracted so the viability retry below runs the identical generation rather than a
        // near-copy of it; a retry that drifted from the main path would confound its own record.
        suspend fun generate(n: Int): OpenerAttempt {
            val seed = seedBase + n
            return try {
                val r = narrator.opener(sys, userMsg, seed = seed)
                OpenerAttempt(
                    seed = seed,
                    text = r.text,
                    durationMs = r.durationMs,
                    tokensPerSec = r.tokensPerSec,
                    promptTokens = r.promptTokens,
                    promptMs = r.promptMs,
                    genTokens = r.genTokens,
                )
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                Log.w(TAG, "Itinerary attempt $n failed for ${anchor.label}", t)
                OpenerAttempt(seed = seed, text = null, durationMs = null, tokensPerSec = null, error = SampleError("write", t.message ?: t::class.simpleName ?: ""))
            }
        }

        for (n in 0 until ITINERARY_ATTEMPTS) {
            val attempt = generate(n)
            val text = attempt.text
            if (text.isNullOrBlank()) { attempts += attempt; continue }
            val key = openerPickKey(text, anchor.label, ctx.placeContext, fedMenu)
            // S83 — the key goes INTO the record, not just the log. These are the axes the read
            // scores on, and `leaked` in particular is computed from this anchor's own country /
            // demonyms / language / native label — not something an offline script should re-derive.
            attempts += attempt.copy(pickKey = key.toScore(fedMenu.size))
            Log.i(
                TAG,
                "Itinerary attempt $n for ${anchor.label}: clean=${key.clean} ends_clean=${key.endsClean} " +
                    "next_day=${key.nextDay} named=${key.named}/${fedMenu.size} words=${key.words} " +
                    "leaked=${key.leaked.ifEmpty { "none" }} " +
                    // S83 — the prefill half, live in the log as well as the record, so a run can be
                    // watched rather than only autopsied.
                    "prompt_tok=${attempt.promptTokens} prefill=${prefillShare(attempt)}",
            )
            if (bestKey == null || key > bestKey) {
                bestKey = key
                best = n to text
            }
        }
        var (pickedIdx, pickedText) = best
            // S118 — **name WHY there was nothing to pick.** This threw a bare "No usable itinerary"
            // and the partial record goes nowhere ([BatchFailure]), so the attempts — which DO carry
            // the narrator's own [SampleError] — were discarded at exactly the boundary where they
            // are the only evidence left. S112 put the prompt SIZE in the failure line for this
            // reason; the size says a context-window error is not what happened and then stops.
            //
            // It cost a real diagnosis: S118's framing arm lost Gyenesdiás on both of two runs
            // (deterministic, 11/11 openers byte-identical), and the record could not say whether
            // the model REFUSED on a guardrail or returned an empty string — two different findings
            // about the arm, with different fixes.
            ?: throw OpenerFailure(
                ErrorKind.MODEL_FAILED,
                "No usable itinerary for ${anchor.label} — " +
                    attempts.joinToString("; ") { a ->
                        a.error?.let { "${it.stage}: ${it.message}" } ?: "returned blank"
                    }.ifEmpty { "no attempts ran" },
            )

        // S92/S94 — the viability gate (see [MIN_OPENER_NAMED]). One retry, and the retry only wins if
        // it clears the same bar; a second failure keeps the first opener, so this can never become a
        // ranking. Both attempts stay in the record with `pickedAttemptIndex` naming the winner, which
        // is what makes the gate's hit rate readable off a batch afterwards.
        //
        // S94 — the log line names the unit and prints the retry's own count on both branches. S93
        // read the gate off a batch and found the RETRY logs no `Itinerary attempt` line, so a
        // log-only read undercounts the generations; these three lines are the whole instrument.
        // S112 — `armRails.retries` gates BOTH gates below, and the gate still FIRES (and still logs)
        // when it is off; only the retry is skipped. That is deliberate: the firing rate is the row
        // the read wants, and a subtraction that also deleted the measurement would leave the arm
        // unable to say what it gave up.
        // S125 — **the gates judge what the PLAYER WILL SEE, not what the model emitted.**
        //
        // The loop trim cuts a repeating tail off the display copy, and 41 of its 214 firings across
        // the recorded corpus leave under 60 words — because in those the loop starts early and there
        // was never more than 60 words of content. Judged on the RAW text, Washington D.C. names 5 fed
        // items across 1,750 words and sails through viability; judged on what survives the trim it
        // may name none. Gating the raw would ship the thin opener the trim exposes, which is exactly
        // the row this fix could have bought its win with (S121).
        //
        // So the trim is applied HERE, above both gates, and the existing viability gate catches the
        // degenerate cases and buys a retry. No third gate: the machinery already exists and this
        // only stops it from being lied to.
        fun shown(t: String) = if (armRails.loopTrim) trimToLastSentence(trimAtLoop(t)) else t
        fun named(t: String) = namedFedItems(shown(t), fedMenu, fedPins)
        if (named(pickedText) < MIN_OPENER_NAMED) {
            Log.i(
                TAG,
                "Viability gate FIRED for ${anchor.label}: ${named(pickedText)} named fed item(s) " +
                    "of ${fedMenu.size} listings + ${fedPins.size} pins < $MIN_OPENER_NAMED — " +
                    if (armRails.retries) "retrying once" else "retries OFF for this arm, keeping it",
            )
        }
        if (named(pickedText) < MIN_OPENER_NAMED && armRails.retries) {
            val retry = generate(ITINERARY_ATTEMPTS)
            val retryText = retry.text
            val retryKey = if (retryText.isNullOrBlank()) null else {
                openerPickKey(retryText, anchor.label, ctx.placeContext, fedMenu)
            }
            attempts += if (retryKey == null) retry else retry.copy(pickKey = retryKey.toScore(fedMenu.size))
            if (retryText != null && named(retryText) >= MIN_OPENER_NAMED) {
                Log.i(TAG, "Viability retry PASSED for ${anchor.label}: ${named(retryText)} named")
                pickedIdx = attempts.lastIndex
                pickedText = retryText
            } else {
                Log.i(
                    TAG,
                    "Viability retry FAILED for ${anchor.label} " +
                        "(${retryText?.let { named(it) } ?: "blank"} named) — keeping the first",
                )
            }
        }

        // ── S99 — THE LEAK GATE, and the asymmetry it closes ─────────────────────────────────────
        //
        // The S98 read: **4 of 10 shipped openers named the answer**, the same rate as S97, with every
        // handed listing name stripped before the scan (S86's rule) — so three of the four are the
        // model writing the town outright in Pip's own voice. *"I walked down the narrow path to
        // Seaspray"*, and the player is then asked to guess where Pip went. It is a standing level
        // nothing was measuring, because the reader only started printing the opener at S98.
        //
        // The clue refuses a leak (S97) and the verdict refuses a leak (S94). **The opener shipped it**
        // — not by decision, but because `openerPickKey.leaked` was computed, logged and recorded while
        // gating nothing: with `ITINERARY_ATTEMPTS = 1` there was no second candidate to prefer it over.
        //
        // **This is not best-of-N returning.** It is the sanctioned shape, already running twice on this
        // exact code path: one yes/no question, one retry, and on a second failure keep the first. It
        // never ranks.
        //
        // **The one decision — what to do when both attempts leak.** The clue serves nothing, because a
        // silent rung is survivable. **An opener cannot be silent; it is the game.** So a second leak
        // keeps the leaking opener, which means this gate REDUCES the leak rate rather than eliminating
        // it. Pre-registered expectation, from the S92-era corpus where a retry fixed a different
        // failure 56% of the time: **~4/10 → ~2/10, not 0.**
        //
        // **Kept SEPARATE from the viability gate above rather than merged into one condition.** A
        // merged gate would let a leaking retry lose to a non-viable first opener, which silently
        // changes the rescue rate S94 measured and validated (Nusa Penida). Two independent gates cost
        // two retries on the ~4% of games that fire both; that is the price of leaving a working
        // instrument alone ([[feedback-verify-the-control-is-held]]).
        //
        // **The retry must clear BOTH bars.** Trading a leak away for an opener that grounds in nothing
        // fed is not a fix — it is the failure the gate above exists to catch, arriving by the back door.
        fun leaks(t: String) = leaksLocation(t, anchor.label, ctx.placeContext, fedMenu)
        // S125 — on the SHOWN copy for the same reason: a term that only ever appeared in a tail
        // the player was never given is not a leak that reached them.
        val pickedLeak = leaks(shown(pickedText))
        if (pickedLeak.isNotEmpty()) {
            Log.i(
                TAG,
                "Leak gate FIRED for ${anchor.label}: opener names ${pickedLeak.joinToString()} — " +
                    if (armRails.retries) {
                        "retrying once"
                    } else {
                        // S112 — with retries off the leak SHIPS, and it shipped 3 times in 3 under
                        // the baseline anyway: on this arm the retry is byte-identical to the attempt
                        // it is retrying, so 0 of 3 were rescued (S111). The gate's firing rate is the
                        // measurement; the rescue was never the mechanism doing the work here.
                        "retries OFF for this arm — SHIPPING THE LEAK"
                    },
            )
        }
        if (pickedLeak.isNotEmpty() && armRails.retries) {
            val retry = generate(ITINERARY_ATTEMPTS + 1)
            val retryText = retry.text
            val retryKey = if (retryText.isNullOrBlank()) null else {
                openerPickKey(retryText, anchor.label, ctx.placeContext, fedMenu)
            }
            attempts += if (retryKey == null) retry else retry.copy(pickKey = retryKey.toScore(fedMenu.size))
            val retryLeak = retryText?.let { leaks(it) } ?: listOf("blank")
            // S122 — **the gate is binary and the leaks are not.** OFF, a retry is taken only when
            // it leaks NOTHING, so a strictly better one is discarded and the leaking original
            // ships — 42 times in 43 across the sampled corpus. ON, the two attempts are ranked on
            // [LeakSeverity] (town > region > country > demonym) and the retry wins when it is
            // strictly better. Never on list length: a Kingston game shipped `['Canada','Ontario']`
            // over a retry leaking `['Kingston']`, which is shorter and names the TOWN.
            //
            // The ON rule ACCEPTS EVERYTHING THE OFF RULE ACCEPTS — an empty profile beats every
            // non-empty one — so a game whose retry came back clean is byte-identical on both arms.
            val leakImproved = if (armRails.leakSeverityGate) {
                leakStrictlyBetter(retryLeak, pickedLeak, anchor.label, ctx.placeContext)
            } else {
                retryLeak.isEmpty()
            }
            if (retryText != null && leakImproved && named(retryText) >= MIN_OPENER_NAMED) {
                Log.i(
                    TAG,
                    "Leak retry PASSED for ${anchor.label}: " +
                        "${pickedLeak.joinToString().ifEmpty { "none" }} → " +
                        "${retryLeak.joinToString().ifEmpty { "none" }}, ${named(retryText)} named",
                )
                pickedIdx = attempts.lastIndex
                pickedText = retryText
            } else {
                Log.w(
                    TAG,
                    "Leak retry FAILED for ${anchor.label} (leaked=${retryLeak.ifEmpty { "none" }} " +
                        "named=${retryText?.let { named(it) } ?: "blank"}) — SHIPPING THE LEAK, " +
                        "an opener cannot be silent",
                )
            }
        }

        // S125 — the DISPLAY text, computed once so the record and the player see the same string.
        // Order matters: trim the loop off the raw first, then re-trim to a sentence, then apply the
        // display cap. Capping first would measure a length the loop inflated.
        val displayBase = trimToLastSentence(stripMarkdownEmphasis(pickedText))
        val loopTrimmed = shown(displayBase)
        val shownText = armRails.displayWordCap?.let { capForDisplay(loopTrimmed, it) } ?: loopTrimmed

        val cell = OpenerCell(
            anchorLabel = anchor.label,
            jitteredCoord = coord,
            menu = stops,
            // S179 — what pass 2 was FED: the menu on every arm but the agentic one, whose feed is the plan.
            pickedItems = fedMenu,
            systemInstruction = sys,
            userMessage = userMsg,
            attempts = attempts,
            pickedAttemptIndex = pickedIdx,
            feedArm = arm,
            nearPins = fedPins,
            // S98 — what was held back, recorded beside what was fed. The read cannot otherwise tell
            // an anchor that had no pins from one whose pins all went to the clues, and those are
            // opposite readings of the same `near_pins: []`.
            reservedPins = cluePins,
            pinPlacement = pinPlacement,
            pinFraming = armRails.pinFraming,
            openerAngle = angle,
            // S125 — null unless the trim actually fired, so a reader can count firings without
            // diffing every record against its own raw attempt (S123 — a display-only transform is
            // recorded beside the raw).
            loopTrimmedText = if (armRails.loopTrim && loopTrimmed != displayBase) shownText else null,
            agentic = agentic,
            pinCentre = anchor.centre,
        )
        val info = OpenerInfo(
            // S94 — trim AFTER the emphasis strip (which removes trailing `***` break lines that
            // would otherwise be what the sentence scan sees) and AFTER the viability gate, which
            // asks its question of what the model actually wrote.
            // S121 — the display copy, and the ONLY place the cap applies. `attempts` above keeps the
            // raw generation, so the pick key, `ends_clean` and every offline counter are unaffected.
            text = shownText,
            anchorLabel = anchor.label,
            pickedItems = stops,
            reserveMenu = stops,
            openerCellId = "${anchor.label}-itinerary",
            jitteredCoord = coord,
            // S94 carry-in — the deduped pins the model was actually fed. Same list the record gets;
            // the clue pool at S95 is (menu items the opener did not name) ∪ (pins it did not name).
            nearPins = pins,
            // S98 — the reserve, which nothing on the opener path can reach.
            cluePins = cluePins,
            placeContext = ctx.placeContext,
            image = ctx.image,
            // S100 — the resolved article, carried so the region rung can walk its `{{IsPartOf}}`.
            articleTitle = ctx.articleTitle,
        )
        // S123 — the opener as the player first reads it. Nothing is resolved at game start, so the
        // whole ladder is covered; `resolved = null` says exactly that. Applied to `info.text` — the
        // display copy the projection masks — so the record's render and the screen's agree.
        val cellRendered = (if (!armRails.maskAnswerTerms) cell else cell.copy(
            maskedOpenerText = cover(
                info.text,
                phrasesHiddenAt(anchor.label, ctx.placeContext, resolved = null),
                anchor.label,
            ),
        )).copy(namedLandmarks = landmarksNamedIn(info.text, info.pickedItems + info.reserveMenu).distinct())
        return info to cellRendered
    }

    /**
     * S179 — **pass 1 of the agentic arm** (`agentic-day-probe` §1, §1b, §4). The pin is the game's jittered coordinate;
     * `where()` answers with the game's OWN geocode (the answer lookup the ladder scores, plus the town at
     * [PLANNER_WHERE_ZOOM], S181: the reveal's zoom 8 names the county), and `weather()` with this game's forecast in words. A game with no plan throws
     * [PlannerFailure] carrying every call, so the batch failure keeps the query that tripped it.
     */
    private suspend fun planTheDay(anchor: Anchor, coord: JitteredCoord, ctx: ItineraryContext): AgenticRecord {
        _state.update { it.copy(loadingDetail = "Pip is planning the day…") }
        val label = lookupAnswerPoint(coord.lat, coord.lng, ReverseGeocoder.REGION_ZOOM)?.label
        delay(NOMINATIM_COURTESY_MS)
        val localDate = ctx.live?.localDate
        // S183 — a null lookup is a FAILED one (a resolved pin with no town returns a lookup whose locality is null). Asked once
        // more after the courtesy delay; failing twice loses the game, named, instead of planning from the region's name.
        val whereLookup = lookupPoint(coord.lat, coord.lng, PLANNER_WHERE_ZOOM)
            ?: run { delay(NOMINATIM_COURTESY_MS); lookupPoint(coord.lat, coord.lng, PLANNER_WHERE_ZOOM) }
            ?: throw PlannerFailure(
                AgenticRecord(
                    request = PlannerRequest(coord.lat, coord.lng, localDate, null, null, user = "", seed = 0),
                    calls = emptyList(),
                    error = "$WHERE_LOOKUP_FAILED — ${anchor.label} at zoom $PLANNER_WHERE_ZOOM, twice",
                ),
            )
        val locality = whereLookup.locality
        val recorded = planReplay?.let { replay ->
            replay(anchor.label) ?: throw PlannerFailure(
                AgenticRecord(
                    request = PlannerRequest(coord.lat, coord.lng, localDate, null, null, user = "", seed = 0),
                    calls = emptyList(), error = "$NO_RECORDED_PLAN — ${anchor.label}",
                ),
            )
        }
        val request = recorded?.request?.copy(replay = recorded.calls) ?: PlannerRequest(
            lat = coord.lat,
            lng = coord.lng,
            localDate = localDate,
            whereText = plannerWhereText(locality, label),
            weatherText = plannerWeatherText(ctx.live),
            user = plannerUserPrompt(coord.lat, coord.lng, localDate),
            // The writer's own seed, so a seeded arm plans the same way on a re-run of the same anchor.
            seed = if (armRails.deterministicSeed) stableSeedFor(anchor.rowKey) else Random.nextInt(0, 900_000),
        )
        val planner = dayPlanner ?: throw PlannerFailure(
            AgenticRecord(request = request, calls = emptyList(), error = "$HARNESS_FAULT — no day planner wired"),
        )
        var record = agenticRecord(request, planner.plan(request))
        if (recorded != null) {
            // The research arm reads only on the no-research arm's EXACT plan: a replay that does not reproduce it is a
            // lost game, counted, never a different plan read as the same one.
            record = record.copy(replayedPlan = true)
            // The plan AND what pass 2 is fed (S182 review: a replay miss answers a lookup differently, which moves the
            // passage a stop is fed while the names can still match): matched on one axis is not matched (S112).
            val why = when {
                record.error != null -> null
                record.replayMisses > 0 -> "${record.replayMisses} lookup(s) had no recorded answer"
                record.plan != recorded.plan -> "recorded ${recorded.plan?.map { it.name }}, replayed ${record.plan?.map { it.name }}"
                record.stops != recorded.stops -> "the same plan fed different text"
                else -> null
            }
            if (why != null) {
                record = record.copy(error = "$REPLAY_MISMATCH — $why")
                throw PlannerFailure(record)
            }
        }
        Log.i(
            TAG,
            "Planner for ${anchor.label}: ${record.calls.size} call(s), ${record.searchCredits} credit(s), " +
                (record.plan?.joinToString(" · ") { it.name } ?: "NO PLAN — ${record.error}") +
                (if (record.unprovenanced > 0) " — ${record.unprovenanced} UNPROVENANCED" else ""),
        )
        if (record.plan.isNullOrEmpty()) throw PlannerFailure(record)
        if (!armRails.agenticResearch) return record
        return researchTheDay(record, researchTown(locality, label))
    }

    /**
     * S186 — **the MapKit arm's pass 1** (`ListDay.kt`): the list from the jittered pin, pass 1 with no tools, then each stop's
     * detail. Seeded as [planTheDay] seeds, so a re-run of the anchor plans the same way. No research, no replay.
     */
    private suspend fun planFromTheList(anchor: Anchor, coord: JitteredCoord, ctx: ItineraryContext): AgenticRecord {
        _state.update { it.copy(loadingDetail = "Pip is planning the day…") }
        val seed = if (armRails.deterministicSeed) stableSeedFor(anchor.rowKey) else Random.nextInt(0, 900_000)
        val localDate = ctx.live?.localDate
        fun lost(error: String) = PlannerFailure(
            AgenticRecord(PlannerRequest(coord.lat, coord.lng, localDate, null, null, user = "", seed = seed), emptyList(), error = error),
        )
        val harness = placeHarness ?: throw lost("$HARNESS_FAULT — no place harness wired")
        val planner = dayPlanner ?: throw lost("$HARNESS_FAULT — no day planner wired")
        if (planReplay != null) throw lost("$HARNESS_FAULT — the MapKit arm has no plan replay")
        val record = planFromList(coord.lat, coord.lng, localDate, seed, harness, planner)
        val l = record.list
        Log.i(
            TAG,
            "List plan for ${anchor.label}: ${l?.sights?.size} sights + ${l?.eats?.size} eats" +
                (if (l?.widened.isNullOrEmpty()) "" else " (widened ${l?.widened})") + " → " +
                (l?.stops?.joinToString(" · ") { "${it.name} [${it.slot?.let { s -> "${s.block}${s.position}" } ?: "OFF-LIST"}, ${it.source ?: "no detail"}]" }),
        )
        return record
    }

    /**
     * S187 — **the `agentic-open` arm's day** (`OpenDay.kt`): the shared open data (fetched, or replayed from [OPEN_DAY_FILE]),
     * then the variant's picker. Centred on the anchor's own coordinate, never the jitter: on a coverage pin that IS the
     * settlement (decision 1), and in the paired half it is the article's, as main's answer is.
     */
    private suspend fun planOpenTheDay(anchor: Anchor, ctx: ItineraryContext): AgenticRecord {
        _state.update { it.copy(loadingDetail = "Pip is planning the day…") }
        val seed = if (armRails.deterministicSeed) stableSeedFor(anchor.rowKey) else Random.nextInt(0, 900_000)
        val picker = armRails.openPicker
            ?: throw openFault(anchor, "$HARNESS_FAULT — the agentic-open arm has no picker")
        if (planReplay != null) throw openFault(anchor, "$HARNESS_FAULT — the agentic-open arm has no plan replay")
        val (shared, replayed) = openDayFor(anchor, ctx.placeContext.country)
        val data = centredOpenDay(anchor, shared)
        val record = planOpenDay(data, picker, ctx.live?.localDate, seed, dayPlanner, replayed)
        val o = record.open
        Log.i(
            TAG,
            "Open day for ${anchor.label} [${picker.name.lowercase()}${if (replayed) ", replayed" else ""}]: " +
                "${data.sights.size} sights, food ${data.food.status.name.lowercase()} (${data.food.osmCount} OSM) → " +
                (o?.stops?.joinToString(" · ") { "${it.item?.name ?: it.name} [${it.slot?.let { s -> "${s.block}${s.position}" } ?: "OFF-LIST"}, ${it.source ?: "by name"}]" }),
        )
        return record
    }

    /** S187 — the coverage pin's menu (decision 6): the arm's open data as listings. Only the open arm can serve one. */
    private suspend fun openMenuFetch(anchor: Anchor): MenuFetch {
        if (!(armRails.agenticDay && armRails.agenticOpen)) {
            return MenuFetch.Failure("'${anchor.label}' is a coverage pin and this arm has no open data", query = null, attempts = 1)
        }
        val (data, _) = openDayFor(anchor, anchor.open?.country)
        val menu = openMenu(data, armRails.maxMenuLines)
        if (menu.isEmpty()) return MenuFetch.Failure("No open data within 5 km of '${anchor.label}'", query = "open:${anchor.label}", attempts = 1)
        return MenuFetch.Success(1, JitteredCoord(anchor.lat, anchor.lng), "open:${anchor.label}", "", menu.size, menu)
    }

    /**
     * S187 — the shared open data for [anchor]: this run's own fetch, else the frozen one ([OPEN_DAY_FILE], replayed = true),
     * else fetched now (sights, the food research, the food query; serial) and frozen for the next variant.
     */
    private suspend fun openDayFor(anchor: Anchor, country: String?): Pair<OpenDayData, Boolean> {
        openDayThisRun[anchor.label]?.let { return it to false }
        frozenOpenDay?.get(anchor.label)?.let { return it to true }
        val fetch = openData ?: throw openFault(anchor, "$HARNESS_FAULT — no open data fetch wired")
        val researcher = stopResearcher ?: throw openFault(anchor, "$HARNESS_FAULT — no stop researcher wired")
        _state.update { it.copy(loadingDetail = "Pip is finding somewhere to eat…") }
        val data = fetchOpenDay(anchor, anchor.open?.country ?: country, fetch, researcher, stableSeedFor(anchor.label) + 1) {
            openFault(anchor, it)
        }
        openDayThisRun[anchor.label] = data
        frozenOpenDay?.let { frozen ->
            frozen[anchor.label] = data
            recorder?.writeBlob(OPEN_DAY_FILE, BatchJson.encodeToString(MapSerializer(String.serializer(), OpenDayData.serializer()), frozen))
        }
        return data to false
    }

    /**
     * S188 — **pin variety on the `agentic-open` arm** (`pin-variety` decision 2): the 5 km sights fetched at the row's
     * centre and measured from it; the food (research and OSM) stays the shared day's, keyed on the label, so the moved arm
     * pairs with its control on everything but the sights. Off, or on a row with no centre or a fallback, [shared] as is.
     */
    private suspend fun centredOpenDay(anchor: Anchor, shared: OpenDayData): OpenDayData {
        val c = anchor.centre?.searchFrom ?: return shared
        if (!armRails.pinCentre) return shared
        val fetch = openData ?: throw openFault(anchor, "$HARNESS_FAULT — no open data fetch wired")
        val got = runCatching { fetch.sights(anchor.label, c.lat, c.lng) }
            .getOrElse { if (it is CancellationException) throw it; throw openFault(anchor, "$HARNESS_FAULT — sights fetch failed: ${it.message}") }
        if (got.dropped.size >= got.categories) throw openFault(anchor, "$HARNESS_FAULT — every sights category dropped: ${got.dropped}")
        val sights = withinOpenRadius(got.pins, c.lat, c.lng)
        Log.i(TAG, "Pin centre for ${anchor.rowKey}: ${c.listing} (${c.kmFromAnswer} km) — ${sights.size} sight(s) within 5 km")
        // S188 review — the shared food stays the answer's place, but its km is re-measured from the centre, so the list line
        // gives distance and bearing from one point (the food can then sit past 5 km of the centre: a row, not a filter).
        fun fromCentre(f: FoodPlace) = f.copy(km = haversineKm(c.lat, c.lng, f.lat, f.lng))
        return shared.copy(
            centreLat = c.lat, centreLng = c.lng, sights = sights, sightsDropped = got.dropped,
            foodNearest = shared.foodNearest.map(::fromCentre),
            food = shared.food.copy(place = shared.food.place?.let(::fromCentre)),
        )
    }

    private fun openFault(anchor: Anchor, error: String) = PlannerFailure(
        AgenticRecord(PlannerRequest(anchor.lat, anchor.lng, null, null, null, user = "", seed = 0, tools = LIST_TOOLS, cap = 0), emptyList(), error = error),
    )

    /**
     * S182 — **the research pass** (`agentic-day-probe` §1d Q2): one fresh session per planned stop, in sequence (never
     * fanned out, §1f), each told the stop and the town. A refused or failed session leaves its stop unnoted and the game
     * goes on; a HARNESS FAULT (key, quota, 429, the batch's credit ceiling) ends it as one, so the batch stops.
     */
    private suspend fun researchTheDay(record: AgenticRecord, town: String?): AgenticRecord {
        val researcher = stopResearcher
            ?: throw PlannerFailure(record.copy(error = "$HARNESS_FAULT — no stop researcher wired"))
        val researched = researchPlannedStops(
            record, town, researcher,
            onStop = { k, n -> _state.update { it.copy(loadingDetail = "Pip is reading up on ${k + 1} of $n…") } },
            onSession = { k, session ->
                Log.i(
                    TAG,
                    "Research ${k + 1}: ${session.request.stop} — ${session.calls.size} call(s), ${session.searchCredits} credit(s), " +
                        (session.error ?: "${session.fedNotes?.length ?: 0} chars fed") +
                        (if (session.inventedInNotes.isNotEmpty()) " — invented-in-notes ${session.inventedInNotes}" else ""),
                )
            },
        )
        if (researched.research.lastOrNull()?.harnessFault == true) throw PlannerFailure(researched)
        return researched
    }

    /**
     * True when the itinerary gives the answer away: Pip naming the town, the country, its demonym,
     * the language, or the town's native-script name — in his own voice. Named features that were
     * HANDED to him are clues, not leaks ([[feedback-answer-leak-definition]]), which is what passing
     * the menu in buys: [detectLeak] strips every handed name before scanning.
     *
     * S81 — this used to be `detectBareLocationLeak` plus an ad-hoc country regex, with no demonym,
     * no language, no native label, and no comma in the phrase split.
     */
    private fun leaksLocation(
        text: String,
        anchorLabel: String,
        ctx: PlaceContext,
        menu: List<Listing>,
    ): List<String> = detectLeak(
        text = text,
        phrases = forbiddenPhrases(anchorLabel, ctx),
        handedNames = menu.map { it.name },
    )

}

// Session 42 — the recorder's session_label + internal batch/prompt-strategy IDs for game playtests.
// Was "session-13b-game-run" (stale — carried unchanged through S38/S40 playtests); bumped so this
// session's recordings are distinguishable when pulled.
private const val SESSION_LABEL = "session-42-game-run"

// Session 38 — display-only markdown-emphasis strip. E2B italicises foreign dish words (`*beignet*`,
// `*moqueca*` in FORAGER clues) and the UI renders text raw (BasicText, no markdown), so the asterisks
// show. This is FORMAT normalisation, not content editing — the word is preserved, and it's applied
// only to the display copies (OpenerInfo.text / RevealedClue.text); the recorder keeps the raw cell
// text untouched, so measurement/analysis stays honest. Bold before italic so `**x**` collapses to `x`.
// S47 — also strip literal thematic-break lines (`***`, `---`, `___`) the itinerary model sometimes
// inserts between stops (Paris/Grand-Bassam, run 3); they'd render as bare punctuation. Only a full
// line of 3+ break chars is removed (not inline "2 * 3"); the resulting extra blank lines collapse.
private val MD_BOLD = Regex("""\*\*([^*]+)\*\*""")
private val MD_ITALIC = Regex("""\*([^*\n]+)\*""")
private val MD_THEMATIC_BREAK = Regex("""(?m)^[ \t]*[*_-]{3,}[ \t]*$""")
private val EXTRA_BLANK_LINES = Regex("""\n{3,}""")

// S63 — the win / nail-phase messages are DETERMINISTIC (not model-voiced), so the win reads unambiguously
// (the user must understand getting the country IS the win). NO exact km in the live thread (S63): the
// number let players triangulate instead of reading clues, so it's reveal-only now; the arrow + warmth
// carry the nail phase.
/**
 * S106 — **a scripted miss aimed INTO the established unit** (user), instead of at an arbitrary
 * bearing from the answer.
 *
 * ## What it fixes
 *
 * The old bearing was `(67° × n + rotation × 60°) % 360` — a fan around the ANSWER that knows nothing
 * about where the unit is. An answer near a border therefore points straight out of it roughly half
 * the time, and the pin is refused. The script then pays a full reverse-geocode plus a courtesy delay
 * for each refusal and retries at the next bearing, which is why a batch spends real minutes placing
 * pins in the wrong state. The S106 playtest saw the human end of the same geometry: three refusals in
 * sixty seconds.
 *
 * ## The rule
 *
 * Aim at the unit's own centre and never travel further than the centre is. A point on the
 * answer→centre segment is inside any unit whose centre is interior, which is every unit the corpus
 * draws; the fan is kept as a small deterministic spread around that bearing so successive misses are
 * not collinear, and the refusal [rotation] still widens it as a backstop. **The retry loop is not
 * removed** — a box is not a polygon and a centre is not a proof, so the constraint stays the
 * authority and this only stops it firing so often.
 *
 * ## The floor is load-bearing, for the reason [scriptedMidRangeKm] already documents
 *
 * Aiming at the centre shortens the distance, and a scripted guess that lands inside the bullseye
 * **manufactures a win** — S95's contaminated run is the worked example of a batch answering
 * confidently and wrongly. So the distance is floored clear of the bullseye even when that means
 * overshooting the centre, and it is the floor rather than the aim that wins the argument.
 *
 * With no usable centre this is the old behaviour exactly, which is what a rung with no geometry
 * (S106's `unframed` Iwakuni) has to fall back to.
 */
internal fun scriptedMissInside(
    answerLat: Double,
    answerLng: Double,
    unit: Rung?,
    desiredKm: Double,
    bullseyeKm: Double,
    spin: Int,
    rotation: Int,
): LatLng {
    val fan = rotation * (360.0 / SCRIPTED_ROTATIONS)
    val centre = unit?.centre?.takeIf { it.isUsable }
        ?: return destinationPoint(answerLat, answerLng, (67.0 * spin + fan) % 360.0, desiredKm)
    val toCentre = bearingDegrees(answerLat, answerLng, centre.lat, centre.lng)
    val centreKm = haversineKm(answerLat, answerLng, centre.lat, centre.lng)
    // A deterministic −2..+2 step spread, so consecutive misses differ without leaving the unit.
    val spread = (spin % SCRIPT_MISS_SPREAD_STEPS - SCRIPT_MISS_SPREAD_STEPS / 2) * SCRIPT_MISS_SPREAD_DEG
    val floorKm = bullseyeKm * SCRIPT_MIN_BULLSEYE_MULTIPLE
    val km = desiredKm.coerceAtMost(kotlin.math.max(centreKm, floorKm)).coerceAtLeast(floorKm)
    return destinationPoint(answerLat, answerLng, (toCentre + spread + fan) % 360.0, km)
}

/** The spread's step size and how many steps it fans through — small, so the aim survives it. */
private const val SCRIPT_MISS_SPREAD_DEG = 18.0
private const val SCRIPT_MISS_SPREAD_STEPS = 5

/**
 * S96 — one scripted mid-range guess distance, scaled to the unit the auto-player is constrained to.
 *
 * [unitSpanKm] null means nothing is established yet — the world is the space — so the pre-S96
 * absolutes stand, and they are what the fractions were calibrated against anyway.
 *
 * The floor is the load-bearing part. A scripted guess that lands inside the bullseye manufactures a
 * win, and the batch's whole job is to answer whether the constrained hunt has become trivial;
 * S95's contaminated run is the worked example of that answer coming back confidently wrong. In a
 * country small enough for the fractions to fall under the bullseye, the honest reading is "no
 * mid-range guess exists here", and clamping to twice the bullseye says that without ending the game.
 */
internal fun scriptedMidRangeKm(fraction: Double, unitSpanKm: Double?, bullseyeKm: Double): Double {
    val span = unitSpanKm?.takeIf { it > 0.0 }
        ?: return fraction * SCRIPT_FRACTION_REFERENCE_SPAN_KM
    return kotlin.math.max(bullseyeKm * SCRIPT_MIN_BULLSEYE_MULTIPLE, fraction * span)
}

/**
 * The span the fractions were calibrated at — `sqrt(9.83M km²)`, the USA, which is 5 of the 10 games
 * in the S95 batch. `0.19 × 3,135 ≈ 600 km` and `0.064 × 3,135 ≈ 200 km`, i.e. exactly the constants
 * this replaced, so a US game plays the same script it played before.
 */
private const val SCRIPT_FRACTION_REFERENCE_SPAN_KM = 3_135.0

/**
 * S123 — **the win line, and it must not claim more precision than the win had.**
 *
 * The S123 playtest won four games at 14, 15, 15 and 18 km and was told *"that's exactly where I
 * went"* every time. The geometry was right — a 25 km bullseye in any country over ~28,000 km² is
 * the tuned rule — but the SENTENCE was false, and a correct behaviour that reads as wrong is the
 * defect this session exists to find (the same shape as the near-antipodal arrow).
 *
 * Three cases, because the win has three genuinely different meanings:
 *
 *  * a **landmark win** ([GuessResult.landmark]) — the player pinned somewhere Pip NAMED, not the
 *    answer. Naming it is the honest thing and it is free: the game is over, so there is nothing
 *    left to give away, and it tells the player what they actually got right.
 *  * **on the nose** — inside [EXACT_WIN_KM], the precision the bullseye floor actually demands.
 *  * **close enough** — a bullseye at country scale. Say the distance rather than assert exactness.
 */
internal fun buildWinMessage(result: GuessResult): String {
    result.landmark?.let {
        return "🎯  You found ${it.name} — that's where I was. You got me!"
    }
    if (result.distanceKm <= EXACT_WIN_KM) {
        return "🎯  Spot on — that's exactly where I went. You found me!"
    }
    return "🎯  You got me — that's within ~${formatDistance(result.distanceKm)} of where I was."
}

/**
 * S123 — how close counts as *exactly*. [BULLSEYE_FLOOR_KM]'s value, and its reason: 5 km is the
 * precision the bullseye never demands more than, so it is the honest bar for the word "exactly".
 */
private const val EXACT_WIN_KM = 5.0

/**
 * S63 — the verdict call's user message. Hands the model ONLY the computed warmth band with a scale
 * gloss — no km (the thread appends that itself), no coords, no place names. Geometry owns the band
 * ([[e2b-voice-not-referee]]); the model only voices the warmth.
 *
 * S94 — **it takes the rung**, and it has to, for two reasons the band change created:
 *
 *  1. The first line asserted "the guess is the wrong country". Once a miss can happen *inside* the
 *     right country (the region and town rungs), that sentence is simply false, and the model was
 *     going to be handed a false fact about the one thing it is being asked to react to.
 *  2. The **gloss is load-bearing data** — S77 measured that stripping it collapsed every band to
 *     "far off", including HOT — but the glosses were written against the world, and "the wrong side
 *     of the world entirely" is nonsense for a pin 600 km away inside France. So there is a parallel
 *     set phrased at within-rung scale.
 *
 * The country-rung glosses are S77's v6 strings verbatim — that surface was read and adopted and this
 * is not the session to re-tune it. The within-rung set is NEW and untuned; it exists because the
 * band scale changed under it, and it should be read at the S96 playtest.
 */
internal fun buildVerdictUserMessage(
    result: GuessResult,
    rung: RungKind?,
    lastGuess: Boolean = false,
): String {
    val within = rung != null && rung != RungKind.COUNTRY
    // ── S123 — **the LADDER first, and nothing in here may read as praise** ──────────────────────
    //
    // Two playtest failures, one cause. A pin in Île-de-France against Switzerland is a country MISS
    // that happens to be 416 km away, so it banded WARM and was fed *"They have the right corner of
    // the world"* alongside *"They pinned the wrong country"* — and the model resolved the conflict
    // in favour of the compliment: **"Oh, you're right. I'm glad you guessed the right corner of the
    // world."** A pin in Finland against Norway got **"Oh, you're right. You're just a little bit
    // off."** at 1,336 km. The player is told they have it when they have not.
    //
    // So the state of the LADDER leads and is stated categorically — a wrong country is wrong at any
    // distance — and the distance is a magnitude with no evaluative word in it. The word "right"
    // does not appear in this message at any band or rung, because the model leads with whatever in
    // here sounds like a verdict, and a positive phrase is the only thing that reads like one.
    //
    // The second failure is the same rule from the other end: a 921 km pin at the TOWN rung was fed
    // *"They pinned roughly the right area"*, which is simply false. What the player has earned is a
    // fact about the RUNG (they found the country); how close they are is a fact about the DISTANCE.
    // Stating them separately is what stops one being asserted on the strength of the other.
    val ladder = when (rung) {
        null, RungKind.COUNTRY -> "They have not found the country."
        RungKind.REGION -> "They have the country. They have not found the region."
        RungKind.TOWN -> "They have the country. They have not found the exact spot."
    }
    // S77 — the magnitude is load-bearing: stripping it collapsed every band to "far off". These are
    // that session's SCALE terms (border / country / continent / world), which is the scale the
    // country-rung thresholds were tuned at, with the evaluation taken out.
    val distance = if (!within) {
        when (result.band) {
            DistanceBand.BULLSEYE -> "They are standing on it."
            DistanceBand.HOT -> "They are just the other side of a border from you."
            DistanceBand.WARM -> "They are a country or so away from you."
            DistanceBand.LUKEWARM -> "They are most of a continent away from you."
            DistanceBand.COLD -> "They are a continent away from you."
            DistanceBand.FROZEN -> "They are on the other side of the world from you."
        }
    } else {
        // Below the country the search space is one country, so the scale terms are distances
        // within it rather than continents.
        when (result.band) {
            DistanceBand.BULLSEYE -> "They are standing on it."
            DistanceBand.HOT -> "They are almost on top of you."
            DistanceBand.WARM -> "They are near you, but not near enough."
            DistanceBand.LUKEWARM -> "They are a fair way from you."
            DistanceBand.COLD -> "They are a long way from you."
            DistanceBand.FROZEN -> "They are nowhere near you."
        }
    }
    // ── S124 — **THE LAST GUESS HAS TO SAY SO** ──────────────────────────────────────────────────
    //
    // Played, twice in four games. Gaspé ended on *"🔥 So warm! You're almost right on me."* and
    // Amed on *"🥶 Oh, dear, that's not quite right, you see. It's a bit further north than you
    // thought, and a little bit closer to the sea."* — the second is worse than merely reading like
    // play continues: it is **giving directions for a guess that can never happen**, and handing out
    // hints at the one moment they are worthless.
    //
    // The cause was ordering, not wording. `spentAfter` was computed AFTER this message had been
    // generated and shown, so the model was asked to react to a guess without being told it was the
    // final one — and a model told only *"they have not found the exact spot"* will of course invite
    // another. Structurally that is **every one of the 155 OUT_OF_GUESSES games in the corpus**; a
    // lexical probe flags 59 of them as explicitly inviting another go, and that is a floor, since it
    // missed Gaspé's own line.
    //
    // Stated categorically and as a FACT ABOUT THE LADDER, which is the shape the rest of this
    // message already uses (S123): the model leads with whatever in here sounds like a verdict, so
    // the end of the game has to be one of the flat declarative sentences, not a hedge appended to
    // the task line.
    val ending = if (lastGuess) " That was their last guess. The game is over." else ""
    return "$ladder$ending $distance Tell them, in your own voice, in one or two sentences."
}

/**
 * S123 — **drop the quotation marks the model wraps its own line in.** Display-only, like
 * [stripMarkdownEmphasis]: the recorder keeps the raw generation, so the true rate stays measurable.
 *
 * From the S123 playtest, on screen and inside the bubble's own quotation styling:
 * *«"Oh, that's interesting. Not too far off, but not quite there yet."»*. It is the model reading
 * the verdict task as *report a line of dialogue* rather than *speak*.
 *
 * A string operation rather than a prompt clause, for the S94 reason a truncated opener is trimmed
 * rather than regenerated — and for a sharper one here: a directive naming quotation marks is a
 * directive containing them, and S85 traced a `French` leak to exactly that shape. Only a pair
 * wrapping the WHOLE line is removed, so a quoted phrase inside a sentence is untouched.
 */
internal fun unquote(text: String): String {
    val t = text.trim()
    if (t.length < 2) return t
    val open = t.first()
    val close = t.last()
    val paired = (open == '"' && close == '"') ||
        (open == '\u201C' && close == '\u201D') ||
        (open == '\'' && close == '\'')
    if (!paired) return t
    val inner = t.substring(1, t.length - 1)
    // A line that opens and closes on a quote but carries another pair inside it is dialogue we did
    // not write and must not re-punctuate.
    return if (inner.none { it == open || it == close }) inner.trim() else t
}

/**
 * S123 — **does this line tell the player their wrong guess was right?**
 *
 * Played, twice in one session: *"Oh, you're right. I'm glad you guessed the right corner of the
 * world."* for a pin in France against Switzerland, and *"Oh, you're right. You're just a little bit
 * off."* for one in Finland against Norway, 1,336 km out.
 *
 * A short CLOSED list of affirmations, negation-aware: *"that's not quite right"* is the same words
 * and the opposite claim, so a `not`/`n't` in the run-up exempts the phrase. It is deliberately not
 * a general sentiment test — this is a rail, and a rail that fires on prose it merely dislikes would
 * silently replace good verdicts with the fallback and nothing would record that it had.
 *
 * **What it cannot see**, and the limit is real: an affirmation phrased in words not on the list
 * (*"got it in one"*), or a line that is merely too warm without claiming correctness. It closes the
 * shape that was observed, not the category.
 */
/**
 * S123 — **is this the model refusing, rather than Pip speaking?**
 *
 * Apple's guardrail fails closed and answers in the assistant's own voice, which on a game
 * surface reads as Pip having a breakdown: *"I'm sorry, but I'm afraid I can't help you with
 * that."*, and once *"I'm just a bot, and I don't..."* — the one sentence that cannot appear in
 * a game whose whole conceit is that Pip really goes.
 *
 * Keyed on the refusal FRAME rather than on an apology: *"I'm sorry"* alone is something Pip
 * might legitimately say about a bad guess, and refusing that would throw away good verdicts.
 * It is the inability-to-answer that identifies a guardrail.
 */
internal fun refusedByGuardrail(text: String): Boolean {
    val t = text.lowercase()
    return GUARDRAIL_FRAMES.any { it in t }
}

/**
 * S123 — keyed on the frame, and the first version was keyed on the frame PLUS its object.
 *
 * `"can't help you with that"` let through *"I'm sorry, but I cannot help you with this request."*
 * — one refusal in 49 on the confirming batch, surviving a rail written from the four the batch
 * before it happened to produce. Enumerating the objects is the mistake ([[a leak rail cannot be
 * closed by enumeration]], S102); the refusal is in the INABILITY, so that is all this matches.
 *
 * None of these is something Pip can legitimately say about a guess. Pip's whole job on this surface
 * is to react to one, so "I can't help" is never his line — which is what makes the short frame safe
 * here and would not make it safe on a surface where the model is answering a question.
 */
private val GUARDRAIL_FRAMES = listOf(
    "can't help", "cannot help", "can not help", "unable to help",
    "can't assist", "cannot assist", "unable to assist",
    "can't provide", "cannot provide", "can't answer", "cannot answer",
    "not able to", "i'm just a bot", "i am just a bot",
    "as an ai", "i'm an ai", "i am an ai", "language model",
)

internal fun affirmsWrongGuess(text: String): Boolean {
    val t = text.lowercase()
    return AFFIRMATIONS.any { phrase ->
        var from = 0
        while (true) {
            val at = t.indexOf(phrase, from)
            if (at < 0) return@any false
            val runUp = t.substring(maxOf(0, at - NEGATION_WINDOW), at)
            if (NEGATIONS.none { it in runUp }) return@any true
            from = at + 1
        }
        @Suppress("UNREACHABLE_CODE")
        false
    }
}

private val AFFIRMATIONS = listOf(
    "you're right", "you are right", "that's right", "that is right", "quite right",
    "exactly right", "you've got it", "you have got it", "you got it", "spot on",
    "you found me", "nailed it", "bang on", "that's correct", "that is correct",
)

/** Enough run-up to catch the negation attached to the phrase, short enough to stay in its clause. */
private const val NEGATION_WINDOW = 16
private val NEGATIONS = listOf("not ", "n't ", "nowhere ", "hardly ", "far from ")

internal fun stripMarkdownEmphasis(text: String): String {
    val noEmphasis = MD_ITALIC.replace(MD_BOLD.replace(text, "$1"), "$1")
    val noBreaks = MD_THEMATIC_BREAK.replace(noEmphasis, "")
    return EXTRA_BLANK_LINES.replace(noBreaks, "\n\n").trim()
}

/**
 * S94 — cut a **truncated** opener back to its last complete sentence, for DISPLAY only.
 *
 * ~7% of openers hit the `OPENER_MAX_TOKENS = 400` cap and stop mid-word, and the player sees a day
 * that ends in the middle of a phrase. The measured shape of it is narrow and worth recording: **every
 * one of the 18 truncated first attempts in the corpus is 303–343 words**, so this is not open-ended
 * rambling but a hard wall that a small share of openers run into.
 *
 * Why a string operation rather than a retry. A retry on the same prompt fixes it **56%** of the time
 * (10/18 by one retry, 12/18 by two) and costs a full extra generation on ~7% of games; trimming fixes
 * the visible symptom **81/81** at zero cost, dropping a median of **13 words** — the incomplete
 * fragment and nothing else. Spending a generation on what a string operation fixes better is the
 * trade rejected for best-of-N in the same session (user), applied consistently.
 *
 * **The raw text still goes to the recorder** ([OpenerCell.attempts]), exactly as it does for
 * [stripMarkdownEmphasis]: this is format normalisation on the display copy, so `ends_clean` stays an
 * honest instrument and the true truncation rate stays measurable off a batch. Blinding the metric
 * that detects the failure would be the one unacceptable version of this fix.
 *
 * Validated against every truncated attempt on disk: **81/81 end cleanly afterwards.** One cosmetic
 * miss in those 81 — Paris cut at the `!` inside a venue name (*"I stopped at Bang!"*), because the
 * scan cannot tell a sentence end from punctuation inside a name. Left alone: the result is still
 * terminated, and the alternative would have dropped 49 further words.
 *
 * **The residual it does NOT fix, and nothing here does:** a trimmed opener ends on whatever sentence
 * happened to complete, **not on a day-ending**. S91 adopted "Close on one detail"; an opener that
 * runs to the cap never reaches its close, so there is no close to preserve. The 44% of retries that
 * fail have the same problem. Fixing that means a shorter opener, which is a prompt lever, and the
 * opener prompt is settled (S92 rejected both arms; the stylistic-count noise floor makes another arm
 * unreadable at n=10). Carried as a known residual rather than chased.
 */
internal fun trimToLastSentence(text: String): String {
    val t = text.trimEnd()
    if (t.isEmpty() || t.last() in TERMINAL_PUNCTUATION_CHARS) return text
    val cut = t.indexOfLast { it == '.' || it == '!' || it == '?' }
    if (cut < 0) return text
    // Carry any closing quote that belongs to that sentence — the host's `ends_clean` counts `"` and
    // `”` as terminal, so cutting at the `.` inside `…home."` would strip a mark that was fine.
    var end = cut
    while (end + 1 <= t.lastIndex && (t[end + 1] == '"' || t[end + 1] == '”')) end++
    return t.substring(0, end + 1)
}

// Session 38/46 — the CURATED anchor pool. As of S46 the production game draws a truly random
// worldwide place (RandomWikivoyageAnchorPicker, wired in WendApplication); this curated corpus is now
// (a) the default AnchorPicker for tests + fixture paths, and (b) the random picker's fallback when a
// pool build fails or re-rolls exhaust. The multi-country set (8 UK + Kyoto/Lyon/Fez/Salvador/New
// Orleans/Sydney) keeps LINGUIST-firing internationals in the fallback. Revert to UkAnchors.seed for
// a UK-only build.
private val GAME_ANCHORS = MultiCountryAnchors.corpus

/**
 * Session 13b — mutable accumulator for the in-progress game record. Lives only
 * inside [GameSession] for the duration of one game; never exposed. Built up
 * incrementally as the opener generates, prefetch runs, the user guesses and
 * clues reveal, then sealed into an immutable [GameSessionRecord] at game-end.
 */
private class GameRecordBuilder(
    val sessionId: String,
    val sessionLabel: String,
    val startedIso: String,
    val modelName: String,
    val modelPath: String,
    val modelVersion: String?,
    val backend: String,
    val gitCommit: String?,
    val anchorLabel: String,
    // S112 — which compensation rails produced this record. Stamped at construction so it cannot be
    // forgotten on a path that ends early, and so no record can be misattributed to the wrong arm.
    val armRails: ArmRails,
) {
    var openerCell: OpenerCell? = null
    // S94 — the rung chain, stamped by [GameSession.ensureChain] once the answer's geocode lands.
    var ladder: List<RungRecord> = emptyList()
    var countryAreaKm2: Double? = null
    // S96 — the answer's own geocode produced no country, so there is no ladder above the town rung.
    var chainDegraded: Boolean = false
    val guesses: MutableList<GuessRecord> = mutableListOf()
    // S95 — pins the map constraint bounced. Separate from [guesses] because none of them cost a guess.
    val pinRefusals: MutableList<PinRefusalRecord> = mutableListOf()
    val clueReveals: MutableList<ClueRevealRecord> = mutableListOf()
    // S109 — QIDs whose blurred item photo the player tapped, in tap order. Not a flag on the clue
    // row: that row is written when the clue is served and the tap comes later, so amending it would
    // put a second writer on the one object S98 made single-writer on purpose.
    val imageReveals: MutableList<String> = mutableListOf()

    fun build(endedIso: String, outcome: GameOutcome): GameSessionRecord = GameSessionRecord(
        sessionId = sessionId,
        sessionLabel = sessionLabel,
        startedIso = startedIso,
        endedIso = endedIso,
        outcome = outcome,
        device = uk.co.zlurgg.platform.currentDeviceInfo(),
        model = ModelInfo(
            name = modelName,
            filePath = modelPath,
            backend = backend,
            modelVersion = modelVersion,
        ),
        gitCommit = gitCommit,
        armRails = armRails,
        anchorLabel = anchorLabel,
        jitteredCoord = openerCell?.jitteredCoord,
        openerCell = openerCell,
        ladder = ladder,
        countryAreaKm2 = countryAreaKm2,
        chainDegraded = chainDegraded,
        guesses = guesses.toList(),
        pinRefusals = pinRefusals.toList(),
        clueReveals = clueReveals.toList(),
        imageReveals = imageReveals.toList(),
    )
}

/** Typed opener failure with enough information for the UI to render specific copy. */
private class OpenerFailure(val kind: ErrorKind, val detail: String) : RuntimeException(detail)

/**
 * Map [TwoStageOpenerRunner]'s `SampleError.stage` values to the UI-facing
 * [ErrorKind]. The stage strings come from [TwoStageOpenerRunner.failureCell] —
 * `"menu_fetch"`, `"anchor_exhausted"`, `"plan"`, `"parse_plan"`, `"write"`.
 */
private fun errorKindFor(stage: String): ErrorKind = when (stage) {
    "menu_fetch" -> ErrorKind.MENU_FETCH_FAILED
    "anchor_exhausted" -> ErrorKind.AREA_TOO_QUIET
    "plan", "parse_plan", "write" -> ErrorKind.MODEL_FAILED
    else -> ErrorKind.UNKNOWN
}
