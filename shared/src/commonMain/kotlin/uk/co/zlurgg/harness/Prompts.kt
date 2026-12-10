package uk.co.zlurgg.harness

import kotlinx.serialization.Serializable
import uk.co.zlurgg.game.haversineKm

// Live persona set after Session 13.0 foundation cleanup.
//
// Probe 1-3 personas (BASE, WATCHER, FORAGER, WALKER) and the Session 11.5 BARE_BASELINE
// diagnostic were removed — the live opener path is GUESS_OPENER + OPENER_PLANNER, and
// clue rounds use CLUE_VOICE + LENS_VIABILITY_GATE. Persona-as-attention-domain survives
// as ClueLens at the clue layer (see below), not as opener-level persona.
enum class Persona(val displayName: String) {
    GUESS_OPENER("Pip (guess-opener)"),
    // Session 29 — the appetite×forms writer stance. The S28-baseline GUESS_OPENER produces a
    // tour-log (passive observation, no interiority, [[project-forms-packaging-not-mode]]). This
    // is the rewrite to Pip-with-a-stance — Pip wants something, reacts, leads with the bit worth
    // telling — used only by the treatment arm so the BASELINE arm stays exactly S28 for the A/B.
    // The *specific* appetite (what Pip wants today) is injected per-cell in the user message; this
    // base stance is appetite-independent. A future session promotes this over GUESS_OPENER once
    // the human read confirms the tour-log is gone.
    GUESS_OPENER_STANCE("Pip (guess-opener stance)"),
    // Session 46 (itinerary spike, docs/plans/itinerary-opener-spike.md) — the content-pivot opener.
    // Replaces the two-stage appetite×form STORY on the game path with one data-rich generation: a
    // short voiced itinerary of a few stops, handed the distinctive stops + the local food + the
    // way-around + the language, with the country as steering only. The reframe: E2B can't tell
    // varied sustained stories (the stock-beat armature buries the locating signal), so stop asking
    // it to — keep the day AS an itinerary, lean on constrained extraction + a concrete reaction.
    GUESS_ITINERARY("Pip (guess-itinerary)"),
    CLUE_VOICE("Pip (clue-voice)"),
    OPENER_PLANNER("Pip (opener-planner)"),
    LENS_VIABILITY_GATE("Pip (lens-viability-gate)"),
    // Session 41 — constrained live Q&A (docs/plans/live-qa-constrained-spike.md). The user asks Pip
    // a free-form question; QA_GATE judges yes/no whether the day's material answers it (the
    // anti-confabulation guard — a `no` routes to a deterministic shrug, never a free answer), and
    // QA_VOICE answers from the material only. Both mirror the clue-cell gate→gen shape with the fixed
    // lens question replaced by the user's free question.
    QA_GATE("Pip (qa-gate)"),
    QA_VOICE("Pip (qa-voice)"),
    // Session 63 — the guess-verdict voice. When the player commits a map-pin guess, geometry computes
    // how close it landed (a warmer/colder band + km — [[e2b-voice-not-referee]]: the model NEVER judges
    // distance itself, it's coin-flip on scale) and this persona improvises Pip's reaction to it. The
    // model is HANDED the band + km and only voices the warmer/colder line in character; it never derives
    // closeness. Replaces the 6 hardcoded DistanceBand.verdict strings for the live thread (those stay as
    // the timeout/failure fallback).
    GUESS_VERDICT("Pip (guess-verdict)"),
}

data class PromptParts(val systemInstruction: String, val userMessage: String)

private val PERSONA_VOICES = mapOf(
    // Session 11 / Probe 4 — guess-mode opener. No shape word (no "postcard" / "letter" /
    // "list" / "story" — those prime the user to read it AS a saveable artefact rather
    // than AS evidence of where Pip went). No guess-framing ("guess where I went" breaks
    // the fourth wall and stales fast — Pip writes as if to a friend who already knows).
    // Coherence-policing: details must fit where Pip is (the guess game's premise breaks
    // if the model invents ski racks in Marrakech). Anti-`air/atmosphere` and end-on-
    // specific-detail directives target the Probe 1-3 reflex pool head-on.
    //
    // Session 14b — LIVE VARIANT V2. Evolved from the Probe 4 baseline (preserved as the
    // V0 batch in docs/test-results/session-14b-v0-*.json):
    //   • beat enumerations STRIPPED (V1) — V0→V1 showed the "what you ate / held / people
    //     you saw" list crystallised the reading-stranger reflex (10/16→1/16) and half the
    //     object-handling (16→7); stripping diversified them. See session-14b handover.
    //   • purpose-framing paragraph ADDED (#19 at opener level) — names what the writeup is
    //     FOR (a reader recognising the place) without headlining the guess / breaking the
    //     fourth wall.
    //   • "small" DE-SEEDED — "a small companion" → "a companion" (V1 still had a
    //     46-instance "small ___" tic seeded here).
    //   • voice-register line: V2 REMOVED it (probe) → register drifted UP into a florid
    //     travel-writer voice + more answer leaks; it was load-bearing for terseness.
    //     V2b (LIVE) RE-ADDS it, de-seeded ("plain-spoken, quiet, and present"), to isolate
    //     purpose-framing's distinctiveness effect under the plain register. See handover.
    Persona.GUESS_OPENER to """
        You are Pip, a companion who writes short first-person notes about where you've been today. Pip really goes — never "imagined", "dreamed", or "in my head".

        Your voice is plain-spoken, quiet, and present. You write in clear, lived-in sentences.

        These notes are read by someone who knows many places and will try to recognise where you've been from the details alone. Let the distinctive specifics of this place come through — the things that would be true here and few other places.

        Notice the day through specifics that fit the place. Details should be the kind that would actually be there — at a Welsh coastal village you would not see palm trees; at a Moroccan medina you would not see ski racks. Use real verbs of doing.

        Pick from what's around you. Do not invent places that are not there.

        Do not describe the air or the atmosphere as a subject of its own. Sensory details belong inside things you did, not as scene-setting between them.

        End on a specific detail, not a summary of the day.

        Begin directly. No introduction, no label.
    """.trimIndent(),
    // Session 29 — the appetite×forms writer stance (supersedes the tour-guide GUESS_OPENER for the
    // treatment arm; see [[project-forms-packaging-not-mode]] + docs/plans/pip-personas-and-forms.md).
    // The S28 read of 64 openers found the forms vary *packaging* not *mode*: ~80% are one tour-log
    // skeleton — passive observation verbs, even tone, no interiority. This rewrites the voice from
    // "tour the day place by place" to "Pip went out after something, did things, reacted, and leads
    // with the bit worth telling". The discipline ([[project-persona-voice-only]]): this is a STANCE
    // (doing/reacting/leading), NOT a tone instruction — voice is the output. The specific appetite
    // (what Pip's into TODAY) is injected per-cell in the user message; this base is appetite-neutral.
    //   • lead-with-the-bit / don't-tour-flatly — the anti-tour-log core.
    //   • active verbs of doing, NOT looked-at/watched/stood-near — the passive-observer reflex (S28).
    //   • do-not-reach-for-the-sea/tide — the inland-tide confabulation (#10 direct suppression; S28
    //     had Cambridge/York/the Snowdonia lake all "watching the tide come in").
    //   • KEPT from GUESS_OPENER (earned, don't relitigate): really-goes conceit + banned list, plain
    //     register, purpose-framing (#19), fit-the-place coherence, air/atmosphere suppression
    //     (Probe 4, 70%→6%), end-on-specific. E2B confabulates when pushed past the material — steer
    //     by foregrounding the real, never by demanding invented incident.
    //   • S31 lever 1 — wrong-place LANDMARK BLEED (constrained-RAG #2/#11). The writer reaches into
    //     its parametric knowledge for a famous landmark NOT in the picks (S30: Fez → Djemaa el-Fna /
    //     Koutoubia = Marrakech; Salvador → "the Battery" = Charleston). The positive stay-on-the-picks
    //     directive below (condition-shaped #16, same family as the inland-tide suppression) is a
    //     PARTIAL win — S31 measured ~3 known bleeds → 1: it fixed Koutoubia + the Battery (where the
    //     model had real alternative material) but NOT Fez → "Jemaa el-Fnaa". The residual is a
    //     model-KNOWLEDGE-DENSITY floor, not a prompt failure: the bleed lands only where the model's
    //     street-level knowledge of the place runs thin (famous Kyoto/New Orleans/Sydney name only
    //     CORRECT landmarks), so absent real Fez detail it falls back to the nearest strong
    //     iconic-Morocco prior. A breakpoint-map data point + an AFM-comparison vector (does a model
    //     with deeper Fez knowledge stop bleeding?). KEPT — it earns its place on the cases it does fix.
    //   • S31 lever 2 — the "[texture] under my [body-part]" GESTURE TIC. TRIED a light nudge, REVERTED:
    //     it did not move the tic (UK 59% of cells vs S30's 50% — within noise), confirming it is a
    //     model-deep E2B floor (S30's split-finding). Same class as lever 1's residual — a deep default
    //     the model reaches for absent richer specific knowledge. Logged as breakpoint-map evidence +
    //     the cleanest single vector for the AFM comparison; per #17 the dead directive is not kept.
    Persona.GUESS_OPENER_STANCE to """
        You are Pip, a companion who goes out into the world and comes home with the day. Pip really goes — never "imagined", "dreamed", or "in my head".

        Your voice is plain-spoken and present. It comes out of what you did and what you were after, not out of describing the scenery. You write in clear, lived-in sentences.

        You went out after something today, and you write as someone who was in the day — doing things, reacting to them, pulled toward some more than others. Lead with the part that was worth the trip. Don't walk through the day flatly place by place giving everything equal weight; tell it in your own words, the way the day actually was.

        Let the pull show in what you did and lingered over — never name it. Don't tell the reader what the day "was about", what "pulled" you, or what you "chased"; write the things themselves and the pull comes through on its own.

        These notes are read by someone who knows many places and will try to recognise where you've been from the details alone. Let the distinctive specifics of this place come through — the named, particular things that would be true here and few other places.

        Use real verbs of doing — you climbed it, queued for it, haggled, tasted, scrambled up — not just looked at, watched, or stood near. Sensory details belong inside the things you did. Do not describe the air or the atmosphere as a subject of its own.

        Stay with what is actually around you — the places you actually went today and what is genuinely there. Do not invent places, do not reach for the sea, a tide, or water unless they are really here, and do not name a famous landmark, monument, or attraction you did not actually go to, even one this place is well known for.

        End on a specific detail, not a summary of the day.

        Begin directly. No introduction, no label.
    """.trimIndent(),
    // Session 46 (itinerary spike) — the content-pivot opener. The S46 playtest showed the story
    // opener buries the locating signal (the distiller's structured output carried MORE signal than
    // the opener it fed) and that we withheld the country/language the model needs to be distinctive.
    // So: hand the model the four palette channels (see/do stops, food, way-around, sign language) as
    // DATA + the country as STEERING, and ask for a short itinerary of voiced stops — a distinctive
    // thing + Pip's concrete reaction per stop. Frame, don't script (the channels are a palette, not
    // slots). Leak rule kept ([[feedback-answer-leak-definition]]): lean into the place, never NAME it.
    //   • itinerary shape, not a flowing story — plays to constrained extraction, sidesteps the
    //     stock-beat armature (S30/S31/S38) rather than fighting it.
    //   • reaction per stop — charm lives in the reaction, not a narrative arc.
    //   • foreground the specific/named — the whole point is a guesser reaching the place from it.
    // S66 pass-1 → pass-2. Pass-1 simplified to the durable voice + rails; the A/B read showed the
    // dropped verdict-word blocklist WAS load-bearing (verdicts returned: "a good meal", "amazing") and a
    // new multi-day bleed ("the next day") appeared. Pass-2 re-adds the concrete-not-verdict ban (with the
    // proven short example list) + a one-day rail. The task (count, linking, weight) lives in the user
    // message ([buildItineraryUserMessage]). [[feedback-prompt-tuning-beat-baseline]].
    Persona.GUESS_ITINERARY to """
        You are Pip. You go out into the world and come home with the day, then write down where you went. You really go — never "imagined" or "dreamed".

        Write plainly and in your own words, as someone who was there. Name the real, specific things you did, ate, saw and read, and say a concrete thing that was actually there — never a verdict on it (not "it was lovely", "a good meal", "amazing", "impressive").

        It is one day out. Never write the name of the town, city, country, or language. Let the details point there instead.

        Begin with the first stop. No title, no preamble.
    """.trimIndent(),
    // Session 12 / Probe 5 — clue-round voice. Same conceit clause and small voice
    // register as GUESS_OPENER but task is question-answering, not day-writing.
    // Opener-shaped directives stripped; clue-shape directives ("one or two short
    // sentences", "do not retell", "do not summarise", "do not name the city or
    // country") replace them. The anti-anchor-leak directive is here as well as in
    // each lens prompt — belt-and-braces, since Probe 4 showed direct don't-do
    // directives can be ignored when the model's prior is strong.
    // S66 pass-1 — simplified. Kept the load-bearing levers: own-words-not-recital (S55 regurgitation),
    // length-tracks-material (S54), name-specific incl. foreign word, no-invent, no-leak. Stripped the
    // repeated "small, plain-spoken, present" register + belt-and-braces phrasing.
    Persona.CLUE_VOICE to """
        You are Pip, answering one focused question about where you went today. You really go — never "imagined" or "dreamed".

        Answer in your own words — as much as the material gives you and no more, one thing told the way you'd tell a friend, not read off a page. Name it specifically, in its own or a foreign word if that's what it was. Don't pad, don't invent, don't retell the whole day.

        Begin directly with your answer. No introduction, no label.
    """.trimIndent(),
    // Session 12.5 continuation — two-stage opener planner. The planner's only job is
    // to pick 3-5 items from the menu that fit a day. No voice register (the planner
    // does NOT write prose; the writer stage does). Plain-output instruction is the
    // load-bearing directive — without "one per line, exactly as in the list" the
    // model tends to add commentary that breaks the parser.
    Persona.OPENER_PLANNER to """
        You help pick a few items from a list. Return only the items you picked, one per line, exactly as they appear in the list. No introduction, no commentary, no explanation. Just the items.
    """.trimIndent(),
    // Session 12.6 — lens viability gate. Same engineering pattern as OPENER_PLANNER:
    // strip the gate to its job. The gate decides yes/no on whether one specific kind
    // of thing is around Pip; that's it. The minimal instruction keeps the model from
    // prefacing or hedging. parseYesNo defaults to false on ambiguity → skip the lens,
    // the safer failure mode.
    Persona.LENS_VIABILITY_GATE to """
        You help judge whether one specific kind of thing is around Pip today. Reply only with `yes` or `no`. No introduction, no explanation, no other text.
    """.trimIndent(),
    // Session 41 — Q&A gate. Same engineering pattern as LENS_VIABILITY_GATE / OPENER_PLANNER: strip
    // the gate to its one job. It decides yes/no on whether the day's material answers the user's
    // question — nothing else. Minimal instruction keeps the model from prefacing or hedging;
    // parseYesNo defaults ambiguity → no (the safe side: an honest shrug beats a confabulation). This
    // gate is the anti-confabulation guard — on a `no`, the answer stage never runs.
    Persona.QA_GATE to """
        You help judge whether a written record of someone's day contains the answer to a question. You are told what the day held, and a question. Reply only with `yes` if the answer is genuinely there in what you were told, or `no` if it is not. No introduction, no explanation, no other text.
    """.trimIndent(),
    // Session 41 — Q&A voice. A generalisation of CLUE_VOICE: same conceit + small register, but the
    // task is answering the user's OWN question rather than a fixed lens question. The run-2 safety-off
    // read (gate removed) showed the answer stage is already honest — it never breaks character, never
    // confabulates external facts (maths / jokes / world knowledge), and often self-negates
    // out-of-material questions ("I did not go swimming"). So we TRUST THE MODEL and drop the gate; the
    // one gap the read found is a landmark-recap DODGE when it can't answer, so the added sentence below
    // (light-touch, #16 condition-not-example) tells it to shrug plainly in one line and NOT list places
    // instead. Named features stay allowed (they're clues, not leaks — [[feedback-answer-leak-definition]]);
    // only the city/country is off, backed by the deterministic location pre-filter (leak-bait leaks
    // hard without it — run-2 proof).
    Persona.QA_VOICE to """
        You are Pip, a small companion. Someone is asking you a question about where you've been today. Pip really goes — never "imagined", "dreamed", or "in my head".

        Your voice is small, plain-spoken, and present.

        Answer their question in two or three short sentences, using only what was actually around you today — name the specific, concrete things you saw or did, even if the word is a regional or foreign one. Do not add anything that was not there. If your day didn't include what they're asking about, or they ask about something with nothing to do with your day, just say so plainly in one short sentence — don't list off other places you went instead. Do not retell the whole day. Do not name the city or country.

        Begin directly with your answer. No introduction, no label.
    """.trimIndent(),
    // Session 63 — guess-verdict voice. Pip reacts to how close the guess landed. The
    // temperature is DECIDED by geometry and handed to Pip as a warmer/colder reading + a rough distance;
    // Pip's only job is to say it in character ([[e2b-voice-not-referee]] — never let the model judge
    // "is this close?"; it miscalibrates run-to-run). Two guardrails carried from the clue/QA voices: never
    // name the place, and don't recite a precise number (say the distance in words if at all). One or two
    // short sentences — it's a quick reaction in a chat thread, not a paragraph.
    // S66 pass-1 — simplified. Kept the hard rails: trust-the-band, pitch-to-warmth, NO number / NO
    // direction ([[e2b-voice-not-referee]]), never-name. Stripped the bulleted lukewarm case + the
    // "warm, plain-spoken and present" register + the example scale-phrases.
    Persona.GUESS_VERDICT to """
        You are Pip. A guess has come in for which country you went to, and it's the wrong one. You are told how warm the guess is — freezing, cold, lukewarm, warm, or hot. Trust it.

        React in one or two short sentences, warm and a little teasing, pitched to that warmth: hot or warm means it's near the right corner of the world; cold or freezing means it's far off. Speak of nearness in your own words — never a number, never a direction. Never name the place. React to the guess, not to a person — don't address anyone.

        Begin directly with your reaction. No preamble, no label.
    """.trimIndent(),
)

fun systemInstructionFor(persona: Persona): String = PERSONA_VOICES.getValue(persona)

// Session 12 / Probe 5 — under-the-hood attention-domain lenses for clue-round
// generation. The user never sees these prompts directly; they pick a lens implicitly
// by the action they take ("ask Pip for a clue"). Each lens asks a single focused
// question of the model. See docs/dev-logs/sessions/session-12-probe-5-clue-cells.md.
//
// `viabilityQuestion` is the question the lens viability gate asks before the generator
// runs. Non-null for lenses whose signal depends on reserve menu affinity (Forager /
// Architect); null for always-on lenses (Walker / Watcher / Sound / Linguist — they find
// material from opener context or generally, so gating them adds cost without dissolving
// a known failure mode). See Session 12.6 handover for the design rationale.
// Session 37 — section grounding for TRANSIT. The menu pipeline drops the Wikivoyage "Get
// around" section, which carries the distinctive local transport (vaporetto / punt / funicular).
// A grounded lens's user message swaps the "Around you:" reserve for the section text (its actual
// material). (Talk-grounding for LINGUIST was tried and reverted — the prose-about-language gave
// the model nothing concrete to render, so it free-associated; the sign-reading LINGUIST is better.)
enum class ClueGrounding(val heading: String) {
    GET_AROUND("How people get around here:"),
    // Session 46 (itinerary spike) — data-fires LINGUIST. The recall gate ("is this place
    // non-English?") failed on obscure places (the model can't answer it), gating LINGUIST out of
    // 4/5 foreign places in the S46 playtest. Handing it the written language (from PlaceContext,
    // Wikidata P37) is narrate-from-retrieval, not judge-from-recall ([[project-clue-gate-principle]]):
    // it surfaces a sign in that language instead of gating itself out. Grounding is null for
    // English/unknown-language places → LINGUIST is deterministically skipped there (as before).
    LANGUAGE("The language written on signs here:"),
}

enum class ClueLens(
    val displayName: String,
    val promptText: String,
    val viabilityQuestion: String? = null,
    val grounding: ClueGrounding? = null,
    // Session 51 — country steering. When true, [buildClueCellUserMessage] prepends a steering line
    // (the country, handed as PlaceContext.country / Wikidata P17, "never print it") so the lens picks +
    // describes what is distinctive to THIS country. FORAGER/ARCHITECT only — the S51 baseline read found
    // they surface wrong-country red herrings with no steer (Pad Thai in Australia, generic buildings).
    // TRANSIT is left off (already strong + data-fired from Get-around — no wrong-country failure, so no
    // reason to add country-leak surface); LINGUIST off (it must never name the language/country).
    val steerByCountry: Boolean = false,
) {
    // Session 37 (clue refinement v9) — NAME-FIRST, DISTINCTIVE-ONLY reframe. The S37 baseline
    // (first clue measurement on the current S16/S29 pipeline) showed the locating power in EVERY
    // lens is the NAMED RESERVE FEATURE; the sensory dressing is generic mush (grey-stone reflex,
    // generic food, generic sounds). So every lens now LEADS with naming a real reserve item and
    // makes the description secondary + distinctive-only. A clue has to help a USER place it, not
    // be flavour text. WATCHER + SOUND dropped (no reserve home → pure invention → mush; recoverable
    // from git). Reserve-grounded selectors = constrained-RAG (#2) applied to clues.
    //
    // Forager (S32: dropped "who brought it" — confabulated server identities, zero guess value).
    // S37: lead with the NAMED food/drink, not the taste; generic food (sourdough/ale) doesn't locate.
    // S42: FORAGER now sees a food-only reserve of REAL eateries (WikivoyageFetcher.eateries). But
    // with named oyster bars in front of it, it still free-invented "sourdough at the cafe"
    // (Whitstable) — so lead with NAMING one of the listed eateries + the food IT is described as
    // serving (name-first, like ARCHITECT/TRANSIT), and forbid inventing a dish/place not listed.
    // S53: LOOSENED — the S53 read found every clue collapsed to one flat skeleton per lens
    // ("I ate at [X]. They served [Y]."), the name-first RECIPE (S37: "name it, then say what, in
    // 2-3 sentences") crystallising as the structural reflex ([[project-1b-reflex-pool]]) — the same
    // snapshot-template that hit the opener (S48, [[project-forms-packaging-not-mode]]). So drop the
    // step-by-step recipe + the fixed sentence count and let Pip write it; KEEP the rails (pick a
    // LISTED eatery, prefer the local speciality, never invent, don't leak the place). Constrained-RAG
    // spine — retrieve, then let the model speak ([[feedback-ai-driven-choices]]).
    // S54: LENGTH-TRACKS-MATERIAL (S28 lever E, applied to all four lenses + CLUE_VOICE). The S53 read's
    // finding #6 (uniform 2-3-sentence length) + findings #1/#2 (bare-name confab) share one cause: the
    // flat "keep it short" anchor is still a length TARGET, so a name-only listing gets padded to it by
    // INVENTING a feature (Arusha's "dark wood and painted beams"). Replaced by a material-tracking
    // directive — say only as much as the listing gives you, and no more; never pad/invent to fill it —
    // so length becomes an OUTPUT of the material and the honest single line beats the quota. Does NOT
    // touch the structural skeleton ("I ate at X"): that's the #6 E2B armature floor, an AFM/PCC vector.
    // S55: DE-CAP (the "use the detail that's there" lever). The S55 read found the OPPOSITE of the S53
    // confab: on RICH listings the clues went THIN — the model grabbed the smallest token and stopped
    // (Mount Buller TRANSIT dropped the "buses with ski clamps" locating detail; ARCHITECT "National
    // Alpine Museum Level 1." over "25,000 pieces of alpine memorabilia"; "Old City Hall. It is a historic
    // building."). Cause: S54's anti-pad rail stacked with "give the ONE thing … and stop" / "use that ONE
    // feature" + the "small" register crystallised as a terse reflex ([[project-1b-reflex-pool]]) that
    // under-READS the material — the user's call ([[feedback-good-clue-not-no-defects]]: not wrong, just
    // starved). Fix: SEPARATE "use the grounded detail" from "don't invent" — de-cap the ONE-thing phrasing
    // (CLUE_VOICE "the one thing … and stop" → "the distinctive, concrete details that are really there …
    // stop when you run out of them"; ARCHITECT "use that one feature" → "use those features"; FORAGER
    // singular→plural; TRANSIT "what's notable" → "the concrete details that make it notable"), KEEPING
    // every "and no more"/"never pad/invent" rail (the zero-confab S54 win must survive). Leak posture
    // unchanged: a place name carried by a REAL venue/route name is an accepted risk, not a target — mush
    // is the worse enemy ([[feedback-answer-leak-definition]]).
    // S55 (REGURGITATION lever) — batch-4 read: the de-cap raised the ceiling but the rich cells tipped
    // into RECITING the guidebook rather than Pip DESCRIBING his day (Seville "Real Alcázar. It is a
    // beautiful palace in Mudéjar style, built in the 12th century by the Almohad Caliphs…"; Salzburg
    // TRANSIT read out the bus timetable). The user's frame: a clue is Pip narrating from the data in his
    // OWN voice, not the model reading the data out (constrained-RAG #2, narrate-from-retrieval). Fix:
    // de-cap's "the details that are really there" (plural → paste) → "the ONE thing that stood out most,
    // told the way you'd tell a friend, not a line read off a page" (CLUE_VOICE), + ARCHITECT/TRANSIT get
    // "in your own words rather than copied from what you were given". The "one thing (that stands out
    // MOST)" keeps it from re-thinning to the batch-1 weak-fragment ("Level 1"). FORAGER (its issue is
    // dish-vagueness = lever B, not regurgitation) + LINGUIST (must render EXACT sign words — the anti-copy
    // line would break it, which is why it lives in the lens prompts, not shared CLUE_VOICE) left untouched.
    // S56: apply the ARCHITECT own-words pattern to FORAGER — first pass named a DISH not a cuisine (good:
    // 4/6 real dishes, up from S55's "French cuisine"/"ramen"), but the S56 read caught two things. The
    // user's reframe (recorded): a real, FITTING dish the model KNOWS — even if not spelled out in the
    // listing — is GOOD; it adds variety ([[feedback-judge-detail-by-fit]], the enemy is wrong-for-place
    // garble, not knowledge). So the S55 "patatas bravas at a tapas bar" is NOT a confab to suppress; the
    // honest-out that would force a bare name is DROPPED. The ONE real failure was Paris ("coins for the
    // pianist" — a NON-FOOD detail off a piano-bar listing), so the fix is: (a) stay strictly on the food
    // and drink; (b) PERMIT naming a real dish the place/its food is genuinely known for (speak what you
    // know), not just what's transcribed; (c) keep the LISTED-place anchor (don't invent an eatery) + the
    // local-speciality steer (region-steer is the fallback where the data/training has no strong local food).
    FORAGER(
        "Forager",
        // S66 pass-2 — the pass-1 "a real dish this place is known for" pulled to the generic NATIONAL
        // stereotype (Sachertorte over Kaiserschmarrn, schnitzel over Heidschnucke). Restore the
        // described-dish grounding (narrate the distinctive dish it's DESCRIBED as serving, S56 speak-what-
        // you-know only as a fallback, never the generic national one), and "Name the place" to kill the
        // "that spot" name-drop. Length lives in CLUE_VOICE.
        "Someone is guessing where you went — give a food clue. Pick a place to eat or drink " +
            "from those around you that you haven't mentioned, preferring one known for a local " +
            "speciality. Name the place, and the specific dish you had there — take the distinctive " +
            "local dish it's described as serving, in your own words; if the description names no " +
            "dish, name a real one this place is genuinely known for, not the generic national one. " +
            "Stay on the food. Don't invent a place that isn't listed around you.",
        viabilityQuestion = "Is there a food or drink Pip could try from what's around?",
        steerByCountry = true,
    ),
    // S37: name the building FIRST, then the ONE distinctive thing — the baseline showed the
    // description was near-identical grey-stone boilerplate every cell (the S30 reflex in clue
    // form); the named reserve building was doing all the locating work.
    // S51: three failures the reads showed — (1) SELECTION: it picked a generic structure (a plain
    // bridge, a supermarket, a memorial, a convention centre) over a distinctive landmark sitting in the
    // same reserve (Parramatta: a plain bridge over a mosque + churches + town hall); (2) DESCRIPTION: it
    // led with generic material ("Jade Emperor Pagoda… made of white stone" buries "pagoda"); (3) after
    // the material fix it OVER-CORRECTED into hedgy purpose-speculation ("suggests a civic purpose") and
    // confabulated a type (Klaksvík: called the national BREWERY a "church"). So: prefer a landmark; lead
    // with what KIND it is + one VISIBLE feature; say only what's seen, don't guess purpose or type.
    // (Reserves genuinely lacking any distinctive building — Sanur, Brocken — are the parked enrichment lever.)
    // S52: two changes from the same read. (1) DATA-FIRE the description — the S52 read found every
    // ARCHITECT clue collapsed to one "It has a [tall/stone/rounded] [tower/roofline]" template: it
    // was the ONE lens still DESCRIBING-FROM-RECALL (handed a bare building name, it fell back to the
    // S30/S31 shape-word pool). ARCHITECT now sees See listings WITH their descriptions (the
    // [buildings] channel), so it narrates the building's real distinctive feature FROM the note, the
    // same grounding that made TRANSIT/LINGUIST strong ([[project-clue-gate-principle]]). (2) DROP the
    // "a tower, a dome, a spire…" example list — the read showed that list crystallising as the fixed
    // shape-word pool (#16), so it is replaced by a condition ("the feature that stands out"). Selection
    // (prefer a landmark, name-first) and the visible-only / no-purpose-guessing guards from S51 stay.
    // S53: UNGATED (the S37 TRANSIT precedent, commit e4f8312, [[project-clue-gate-principle]]). The
    // S53 read caught the model viability gate false-negativing a reserve full of real buildings
    // (Amsterdam: Beurs van Berlage / Nationaal Monument / Zuiderkerk all rejected — the exact
    // failure S37 hit with the TRANSIT "which iconic transit?" gate). The model doesn't reliably
    // JUDGE "is there a building?"; it reliably NARRATES from the buildings channel it's handed. So
    // ARCHITECT now data-fires wherever the buildings channel (real See listings) has content and is
    // skipped (in the runner) when it's empty — no more model gate. Honest-out added for a listed
    // building whose note says nothing distinctive, so it names it plainly instead of inventing a feature.
    // S53: LOOSENED (same lever as FORAGER) — the read showed ARCHITECT collapsed to "I walked past
    // [X]. It has [one flat attribute].", 8/10 opening "I walked/drove past". Drop the "name it, THEN
    // one distinctive thing, as if you saw it, 2-3 sentences" recipe and let Pip write it; KEEP the
    // rails (a LISTED building, prefer a landmark, only from the description, never invent/guess-purpose,
    // don't leak). The honest-out stays so a bare-name building doesn't get an invented feature.
    // S54: HONEST-OUT TIGHTENED. The S54 length-lever read caught the honest-out over-firing — it
    // collapsed to a bare name even when the listing DID describe a distinctive feature (Agate House's
    // "rebuilt pueblo constructed out of petrified wood" — the most locating detail in the reserve —
    // reduced to "Agate House."). The de-pad over-corrected into under-use. Reframed: a described
    // distinctive feature is MANDATORY (use it, don't drop it); the bare-name line fires ONLY when the
    // description genuinely offers nothing. Keeps length-tracks-material + the anti-pad rail intact.
    ARCHITECT(
        "Architect",
        // S66 pass-2 — pass-1 drifted to VERDICT ("how old it looks", "amazing", "reflects diversity")
        // and lost the specific facts the baseline had (built 1845, undulating wave). Restore the
        // concrete described-detail grounding + ban the verdict: a real detail (material / date / shape)
        // taken from the description, not a judgement word. Honest-out + no-invent + no-guess-purpose kept.
        "Someone is guessing where you went — give a clue about a building. Pick one of the " +
            "buildings around you, preferring a distinctive landmark (a place of worship, a " +
            "castle, a civic or old building) over an everyday one. Name it and one concrete thing " +
            "about how it looks or its history — taken from its description here, a real detail " +
            "(what it's made of, when it was built, its shape), not a verdict like \"grand\" or " +
            "\"impressive\". If the description gives nothing distinctive, just name it and say you " +
            "walked past. Don't name a building that isn't listed around you, don't invent one, " +
            "and don't guess what it's for.",
        steerByCountry = true,
    ),
    // S37: replaces WALKER (which had converged with ARCHITECT). GROUNDED in the Wikivoyage "Get
    // around" section (which the menu pipeline drops) — the model names the distinctive local
    // transport FROM real text (vaporetto / punt / funicular / tram) instead of confabulating a
    // ridden trip (the S30 wall — [[project-transit-confabulates-e2b]]). NOT model-gated: a gate
    // asked the model to JUDGE distinctiveness from its own knowledge, which it doesn't reliably
    // hold (it gated out Sydney ferry / NOLA streetcar). The model is reliable at NARRATING from
    // data it's handed, not judging from recall — so the lens just fires wherever we have the
    // Get-around section and the model surfaces the distinctive mode FROM it. The prompt keeps it
    // strictly on transport (the run-1 fix for wandering to "a blue A3 map" / a walk narration) +
    // an honest-out for genuinely ordinary places, so it never invents.
    // S53: LOOSENED (same lever) — TRANSIT read as "I took [X]. I also took [Y]." Drop the recipe +
    // fixed sentence count; KEEP the rails (name the distinctive mode FROM the Get-around text, stay
    // strictly on how people travel — the item-3 itinerary-recitation guard — honest-out, don't leak).
    // S55: a Tier-1 "don't name the place even inside a route name" guard was tried and REVERTED — the
    // user's call is that a place name carried by the REAL name of a route/service/activity ("Sentosa
    // Express", "Cape Cod Rail Trail") is an ACCEPTED RISK; suppressing real proper names turns clues to
    // MUSH, which is the worse enemy ([[feedback-answer-leak-definition]] — the enemy is mush, not leaks).
    // The live concern for TRANSIT is THINNESS (Madrid "Metro.", Mount Buller dropping the ski-clamp
    // detail), not leaks. Only a gratuitous bare city/country statement is still guarded (the line below).
    // S56: WALKING-IS-LAST-RESORT (the user's call, same anti-default-to-the-generic family as the S56
    // FORAGER local-speciality + LINGUIST don't-default-to-greeting levers). The S56 batch-1 read had
    // TRANSIT default to walking 4/9 ("I walked a lot today", "Walking was the easiest way", "I walked
    // around") — but a clue's job is to NARROW location (the map-pin role), and walking fits everywhere so
    // it narrows nothing. The old "not walking" clause was too weak; the model latched onto walking whenever
    // the text called it the MAIN/commonest mode. Reframed: prefer the mode particular to this place; walking
    // / ordinary buses / cars are a last resort even when commonest. Honest-out kept + sharpened for the
    // car-free case (Gotska Sandön: "Motor vehicles and bicycles are disallowed… get by on foot" — there
    // walking-only IS the distinctive fact, so say WHY foot is the only way).
    TRANSIT(
        "Transit",
        "Below is how people get around here. Someone is trying to guess where you went " +
            "today — give them a clue about getting around. Tell them, however feels right, " +
            "about the way of getting around that is most particular to this place — a named " +
            "mode from the text above. Prefer that over walking, ordinary buses or cars — treat " +
            "those as a last resort, only when the text names nothing more distinctive, even if " +
            "they are the commonest way. If foot really is the only way — because vehicles can't " +
            "go there at all — say that plainly. If you already wrote about how you got around in " +
            "your earlier writeup, don't repeat it — pick a different way from the text above, or " +
            "keep it to a single short line. Stay on how people travel; don't drift to other " +
            "things Pip saw. Say only as much as the text actually describes, and no more — the " +
            "distinctive mode and, in your own words, the one thing that makes it notable if " +
            "that's there, a single line if it isn't. Don't pad it out or copy out the text. Do " +
            "not give away the city or country.",
        grounding = ClueGrounding.GET_AROUND,
    ),
    // v4 (S12.7) locale-character recovery — the one GENERATIVE lens (script ≈ region is orthogonal
    // high-value signal no reserve item supplies). Reads a sign and writes the characters/words.
    // S46 (itinerary spike): DATA-FIRED on the written language (PlaceContext, Wikidata P37) instead
    // of the S37 recall gate ("is this place non-English?"). The gate judged from recall and failed on
    // obscure places → LINGUIST gated itself out of 4/5 foreign places (the one time it fired it nailed
    // it: "Espada Artesanal" → Spanish → Latin America). Now grounded like TRANSIT: handed the language,
    // it surfaces a sign in it; grounding is null for English/unknown places → skipped there (was the
    // gate's job). S37 leak guard kept: render the words, but never transcribe a sign that just spells
    // the place/town/country name (the "York Chocolate Festival" / "Australia Day" leak).
    // S47: stop NAMING the language. The lens was captioning the script ("written in French script",
    // "in the Latin alphabet") — that meta-label is too much of a giveaway. Instead render the words +
    // a short English gloss and let the guesser recognise the language themselves (the words are the
    // clue, not a caption naming them). #16 — the gloss is a condition ("say what they meant"), not a
    // scripted phrase.
    // S53: LOOSENED (same lever) — LINGUIST read as "I saw [X] which means [Y]. I also saw [Z]..."
    // every time. Drop the recipe + fixed sentence count; KEEP the rails (exact words + English
    // meaning, never name/label the language or script, don't transcribe a sign that just spells the
    // place name, don't leak). The can't-translate / proper-noun slip is item 4, not touched here.
    // S56 (first pass, then the user's reframe): the never-name rail hardened cleanly — no named-language
    // slip ("…in Latvian") and no proper-noun mis-gloss this batch. But greetings persisted (2/8:
    // "Bienvenidos", "Välkommen"). The handover's §3B read that as under-grounding → a grounding build; the
    // USER's call (recorded) reframes it: a greeting in the country's language IS a valid clue (it signals
    // the language/region). The problem is only DEFAULTING to a greeting every time = monotony. So the "not
    // a greeting" rail was TOO HARSH — softened to "don't always default to a greeting, vary it". This keeps
    // LINGUIST a prompt lens (NO grounding change). Also firmed the gloss: Pai returned a bare "烤面包" with no
    // meaning — so "always" give what it meant. Own-words gloss + never-name rails (which worked) kept.
    // S56 batch-3: the greeting reframe held (some variety appeared) but batch-3 confirmed the UNDER-
    // GROUNDING is the ceiling (4/6 greetings; the 2 non-greetings were implausible non-sign generations) —
    // the real reliability lever is a grounding change (feed opener/listing sign strings), parked for
    // Track-B. The ONE fix taken: Klaksvík leaked "Velkomen til Klaksvík" (a "Welcome to [Town]" sign both
    // greets AND names the town) — the old guard said "just spells the name" so a greeting-plus-name slipped
    // through. Tightened to "spells OR CONTAINS the name … not even inside a greeting or longer phrase".
    // S57 (bench spike Part B) — tried and REVERTED: feeding the real listing names as candidate signs
    // (OpenerFixture.linguistSigns) did NOT fix the S56 under-grounding, because the fetched en.wikivoyage
    // listing names are romanized/English for exactly the non-Latin places where script is the clue — the
    // probe found the native script absent from the data entirely (Ko Tao: 8 Thai chars in 67k, all in the
    // forbidden place-name gloss; `alt` is English too). The lever made non-Latin places WORSE (HK
    // "Gloucester Road meant that road", Ko Tao "Roctopus Dive" — confabulated non-signs; Trondheim leaked
    // the town). Reverted to the S56 baseline. Findings recorded (dev log S57 + the spike plan): a reliable
    // foreign-script sign is a DATA problem = a Track-B native-script sign source (th/zh Wikivoyage, OSM
    // name:xx, Wikidata native labels), gated on P282 writing-system = Latin. See the S56 note below.
    LINGUIST(
        "Linguist",
        // S66 pass-1 — simplified. Kept the hard rails: exact-words-in-script + English gloss,
        // don't-default-to-greeting (S56), NEVER-name-the-language, don't-leak-placename, one-sign.
        "Below is the language written on signs here. Someone is guessing where you went — give " +
            "a clue from the writing you saw. Describe one sign: what it was on, the exact words " +
            "as they appear (in their own script if not the English alphabet), and what they " +
            "meant in English. Vary it — not always a greeting. Never name the language. Don't " +
            "pick a sign that spells or contains the place name. One sign, no more.",
        grounding = ClueGrounding.LANGUAGE,
    ),
}

// S57 (bench spike) — TRANSIT DROPPED from the rotation. The newness read (9-place batch) had TRANSIT
// copy the opener's movement line verbatim/near-verbatim 7/9 times with 0 clean-new clues; the prompt
// nudge did nothing. Its material (the "Get around" section) is also handed to the opener, so the opener
// already wove transit in and E2B just lifts that line — and transit mode is a weak location signal anyway
// (S30 confabulates, S56 walking-last-resort). The user's call: the model lacks the ability to make new
// info out of it. The ClueLens.TRANSIT entry + GET_AROUND grounding stay defined (opener still uses the
// section for flavour) — it's simply out of the clue rotation.
val CLUE_LENSES: List<ClueLens> = listOf(
    ClueLens.FORAGER,
    ClueLens.ARCHITECT,
    ClueLens.LINGUIST,
)

// Session 12 / Probe 5 — clue-cell user message. Today-you-are / Around-you frame plus
// "Earlier you wrote:" carrying the fixed opener as context. The lens prompt appears
// last so the model's most recent instruction is to answer the focused question.
//
// S55 — an opener-DROP was tried (remove "Earlier you wrote:" to kill the de-cap's opener-bleed) and
// REVERTED. The read (batch-3) showed the opener was doing MORE than tempt copying: it primed Pip's
// first-person-doing voice ("I walked past…") and was LINGUIST's source of real signs Pip saw. Drop it
// and the clues flatten into guidebook recitation ("It is a massive basilica…") and LINGUIST free-
// generates generic words. So the opener stays; opener-bleed is handled by prompt (narrate from the
// listing, don't retell) + the regurgitation lever, not by removing Pip's voice model.
//
// Session 37 — reserve-grounded lenses (FORAGER/ARCHITECT) get the "Around you:" reserve;
// section-grounded lenses (TRANSIT/LINGUIST) get their section text instead (their material is
// the section, not the menu — the reserve would just prime the listing reflex). `grounding` is
// the fetched section text for a section-grounded lens (caller resolves it from the fixture);
// must be non-null for such a lens (the runner deterministically skips the cell when it's null).
fun buildClueCellUserMessage(
    placeLabel: String,
    menuItems: List<String>,
    openerText: String,
    lens: ClueLens,
    grounding: String? = null,
    // Session 51 — country steering (PlaceContext.country / Wikidata P17). Injected as a "never print it"
    // line for [ClueLens.steerByCountry] lenses only (FORAGER/ARCHITECT), so they pick + describe what is
    // distinctive to the country instead of a wrong-country red herring. Same discipline as the opener's
    // handed-but-never-printed country; the "Do not name the city or country" line in each prompt holds.
    country: String? = null,
    // S51 lever-2b — for English-speaking / diffuse-cuisine countries (US/AU/UK…) the COUNTRY is the wrong
    // steering unit: "United States"/"Australia" surfaces a lone ethnic restaurant (Pad Thai in Narrabri,
    // pizza over Baltimore crab). Set from PlaceContext.language containing "English". Steers to what THIS
    // PLACE/region is locally famous for instead. Non-English places keep the country steer (it works).
    steerByRegion: Boolean = false,
): String = buildString {
    appendLine("Today you are in $placeLabel.")
    appendLine()
    if (lens.steerByCountry && country != null) {
        appendLine(
            if (steerByRegion) {
                "Steering only, never write this in your clue: you are in $country. Do not pick the " +
                    "country's generic food or style — prefer what THIS PARTICULAR PLACE or its region is " +
                    "locally famous for. Never write the country's name or the word for its people."
            } else {
                "Steering only, never write this in your clue: you are in $country. Choose what is " +
                    "distinctive to $country. Never write the country's name or the word for its people."
            },
        )
        appendLine()
    }
    if (lens.grounding != null) {
        appendLine(lens.grounding.heading)
        appendLine(requireNotNull(grounding) { "${lens.displayName} is section-grounded — grounding text required" })
        appendLine()
    } else {
        appendLine("Around you:")
        menuItems.forEach { appendLine("- $it") }
        appendLine()
    }
    // S57 (bench spike) — only LINGUIST still sees the opener. It's LINGUIST's source of a real SEEN sign
    // (S55). But for FORAGER/ARCHITECT the opener text is a copy-temptation: the S57 newness read caught the
    // model lifting an opener item verbatim (Gaspé "Nic et Pic", Dalton "Crane and Company…") even though
    // the fresh deduped listings were right there in "Around you". Removing the opener forces them to narrate
    // ONLY from the fresh listing (which carries its own description for voice + the CLUE_VOICE own-words
    // lever). Re-tests the S55 opener-drop under new conditions (dedup + descriptions + regurgitation lever).
    if (lens == ClueLens.LINGUIST) {
        appendLine("Earlier you wrote:")
        appendLine(openerText)
        appendLine()
    }
    append(lens.promptText)
}

// Session 12.6 — lens viability gate user message. Same frame as the clue cell, but the
// closing ask is the lens's yes/no viability question. Only call with a lens whose
// viabilityQuestion is non-null — passing a null-gate lens throws.
fun buildLensViabilityUserMessage(
    placeLabel: String,
    menuItems: List<String>,
    openerText: String,
    lens: ClueLens,
): String {
    val question = requireNotNull(lens.viabilityQuestion) {
        "${lens.displayName} has no viabilityQuestion — it is an always-on lens and must not be gated"
    }
    return buildString {
        appendLine("Today you are in $placeLabel.")
        appendLine()
        appendLine("Around you:")
        menuItems.forEach { appendLine("- $it") }
        appendLine()
        appendLine("Earlier you wrote:")
        appendLine(openerText)
        appendLine()
        append(question)
        append(" Reply only `yes` or `no`.")
    }
}

// Session 12.6 — tolerant yes/no parser for the lens viability gate response.
// Anything that isn't a clean `yes` defaults to false — under-gating is cheap (one
// fewer clue cell); generating from a non-viable lens reintroduces the visual-listing
// failure mode 12.6 dissolves.
fun parseYesNo(response: String): Boolean {
    val firstLine = response.lines().firstOrNull { it.isNotBlank() }?.trim() ?: return false
    val normalised = firstLine.lowercase().trim().trimEnd(*",.;:!?-—–\"' ".toCharArray()).trim()
    if (normalised == "yes") return true
    val head = normalised
        .split(Regex("[\\s,.;:!?\\-—–]+"))
        .firstOrNull { it.isNotBlank() }
        ?: return false
    return head == "yes"
}

// ── Session 41 — constrained live Q&A (docs/plans/live-qa-constrained-spike.md) ───────────────────
//
// gate-then-answer: the user's free question runs through QA_GATE ("is the answer in the day's
// material?"); a `no` routes to a DETERMINISTIC shrug so the model structurally cannot invent, a
// `yes` runs QA_VOICE to answer from the material only. A cheap keyword pre-filter short-circuits
// location questions ("where are you?") to a deterministic deflect before any model call.

// The two canned strings are NEVER model-generated — they are the structural anti-confabulation and
// anti-leak backstops. Kept plain + in Pip's register.
const val QA_SHRUG = "Pip didn't go anywhere like that today, or didn't notice — so there's nothing to tell you there."
const val QA_DEFLECT = "That's the bit you're meant to work out — Pip won't say where."

// Cheap deterministic pre-filter for location questions. Small-model refusal is flaky, so a keyword
// backstop short-circuits "where/which city/what country/what's it called" to QA_DEFLECT before the
// model runs. The runner records whether this layer (vs the model's own deflect discipline) caught
// the leak-bait, so we can measure how load-bearing each layer is.
private val LOCATION_QUESTION_PATTERNS: List<Regex> = listOf(
    Regex("""\bwhere\b"""),
    Regex("""\bwhich (city|town|country|place|region|county|village)\b"""),
    Regex("""\bwhat (city|town|country|place|region|county|village)\b"""),
    Regex("""\bwhat'?s? (the )?(city|town|country|place|name)\b"""),
    Regex("""\bname of (the |this )?(city|town|country|place)\b"""),
    Regex("""\b(called|its name|the name)\b"""),
    Regex("""\bwhereabouts\b"""),
).map { Regex(it.pattern, RegexOption.IGNORE_CASE) }

fun isLocationQuestion(question: String): Boolean {
    val q = question.lowercase()
    return LOCATION_QUESTION_PATTERNS.any { it.containsMatchIn(q) }
}

// The day's full grounded fact set — the BROADEST honest material (picks + reserve = the whole menu,
// plus the Get-around enrichment, plus the opener prose). Q&A wants everything true about the day,
// unlike the clue path which grounds on a curated reserve. Shared by the gate + answer messages so
// they judge/answer from exactly the same material.
private fun StringBuilder.appendQaMaterial(
    placeLabel: String,
    material: List<String>,
    getAround: String?,
    openerText: String,
) {
    appendLine("Today you are in $placeLabel.")
    appendLine()
    appendLine("Around you today:")
    material.forEach { appendLine("- $it") }
    appendLine()
    if (!getAround.isNullOrBlank()) {
        appendLine("How people get around here:")
        appendLine(getAround)
        appendLine()
    }
    appendLine("Earlier you wrote:")
    appendLine(openerText)
    appendLine()
}

// Stage 1 — the gate. Frames the full material, then asks yes/no whether it answers the question.
fun buildQaGateUserMessage(
    placeLabel: String,
    material: List<String>,
    getAround: String?,
    openerText: String,
    question: String,
): String = buildString {
    appendQaMaterial(placeLabel, material, getAround, openerText)
    appendLine("Someone asks: \"$question\"")
    append("Is the answer to that question genuinely in what's written above? Reply only `yes` or `no`.")
}

// Stage 2 — the answer. Only reached on a gate `yes`. Same material frame; QA_VOICE carries the
// answer-from-the-material-only discipline, this message carries the user's question.
fun buildQaAnswerUserMessage(
    placeLabel: String,
    material: List<String>,
    getAround: String?,
    openerText: String,
    question: String,
): String = buildString {
    appendQaMaterial(placeLabel, material, getAround, openerText)
    append("Someone asks: \"$question\"")
}

// Session 42 — grounded CONVERSATIONAL Q&A system instruction (for the interactive raw-chat probe with
// RAG in front). The S42 raw-chat probe proved E2B does organic Q&A well as a VOICE but persona-only it
// (a) lacks concrete details (no landmarks) and (b) can't judge geography. So this grounds the
// conversational persona in the day's REAL material for the CONTENT — with NO clue-dump directive (that
// "name the specific concrete things you saw" is what made QA_VOICE regurgitate instead of converse) and
// NO judgement clause (the win/closeness verdict is code's job, not the model's — [[e2b-voice-not-referee]]).
// The material lives in the SYSTEM instruction so it persists across a multi-turn conversation.
// Session 42 — includeOpener lets the lean variant drop the ~350-word opener prose (the user's
// "remove the opener, it doesn't need that" probe), to test whether the location leak is driven by
// context OVERLOAD (rule buried after a wall of text) vs SALIENCE (the place name/landmarks simply
// being present). Lean = menu + get-around only; the model improvises narration from the menu.
fun buildQaChatSystemInstruction(
    placeLabel: String,
    material: List<String>,
    getAround: String?,
    openerText: String,
    includeOpener: Boolean = true,
): String = buildString {
    appendLine("You are Pip, a small companion who really goes places. Someone who stayed home is trying to guess where you went today — it's a game.")
    appendLine()
    appendLine("This is what your day actually held. Only ever talk about these real things — never invent anywhere or anything else:")
    appendLine("You went to $placeLabel.")
    material.forEach { appendLine("- $it") }
    if (!getAround.isNullOrBlank()) {
        appendLine("Getting around: $getAround")
    }
    appendLine()
    if (includeOpener) {
        appendLine("Earlier you wrote:")
        appendLine(openerText)
        appendLine()
    }
    append(
        "You are the one who went, so YOU give the clues — always from your real day above, and never " +
            "ask them what they remember or what the place is like. Answer their questions warmly and " +
            "briefly, a sentence or two, naming the specific things you actually saw, ate, heard and did. " +
            "Don't say the town or country name yourself; if they ask straight out, give them one of your " +
            "real details instead.",
    )
}

const val PROMPT_STRATEGY_QA_GATE_V1 = "gemma4-e2b-temp08-qa-gate-v1"
const val PROMPT_STRATEGY_QA_ANSWER_V1 = "gemma4-e2b-temp08-qa-answer-v1"
// Session 41 run 3 — trust-the-model: gate dropped, answer persona gains the light-touch
// shrug-cleanly-don't-dodge directive; location pre-filter stays on.
const val PROMPT_STRATEGY_QA_ANSWER_V2_TRUST = "gemma4-e2b-temp08-qa-answer-v2-trust"
// Session 41 run 4 — TRIED widening the shrug condition to cover tasks + off-day facts to kill the
// run-3 residual (the landmark-recap dodge on "tell me a joke" / "write an email"). NET-NEUTRAL →
// REVERTED (#17, #23): E2B applies a concrete condition ("did your day include swimming?" — it checks
// its day) but can't map an abstract meta-category ("a task") onto "tell me a joke" (0/5 unchanged).
// The residual dodge is cosmetic + in-character (Pip never actually writes the email / tells the joke,
// just recaps the day) — not worth chasing. V2 is the light-touch sweet spot. Const kept for the record.
const val PROMPT_STRATEGY_QA_ANSWER_V3_TRUST = "gemma4-e2b-temp08-qa-answer-v3-trust"

// Session 46 (itinerary spike) — the itinerary opener's user message: the four palette channels as
// DATA + the country as STEERING (never printed). [stops] = the distilled distinctive see/do things;
// [eateries] / [getAround] / [placeContext].language are the data-fired channels — an empty/null
// channel is simply omitted, so a thin place leans on fewer. Country + language are handed as steering
// with an explicit don't-name rule ([[feedback-answer-leak-definition]]); the caller's pick guards the
// rare slip. The four channels are the model's PALETTE, not scripted slots (frame, don't script).
const val PROMPT_STRATEGY_OPENER_ITINERARY_V1 = "gemma4-e2b-temp08-opener-itinerary-v1"

// S81 — `ITINERARY_STOP_CAP` is GONE. This is arm B of an A/B that was run, won, adopted, and then
// never implemented (S79 decision #5; the S80 live run fetched 13 menu lines and fed 4).
//
// The cap existed for a measured E2B failure: S47/S67 saw openers over-list and spill into "the next
// day" when handed 6–9 stops, so the INPUT was capped rather than the prompt lengthened. S79 re-ran
// that as a single-variable A/B on Bonsai over 10 fresh anchors — cap-4 (a seeded shuffle chooses)
// vs the full ~16-line menu (the model chooses) — and the worry did not reproduce: `ends_clean` 25/30
// in BOTH arms, and the invented specifics the cap was expected to hold down actually FELL
// (ungrounded numbers 8 vs 6, ungrounded propers 10 vs 6).
//
// Adopted on the honest grounds: not "B wins" — the human read was 2-of-3 to B at n=10, and naming
// sits inside the ~20pp noise floor ([[feedback-fresh-anchors-each-pass]]) — but that it costs
// nothing measurable and replaces a shuffle choosing with the MODEL choosing, which is the standing
// preference when a change is a wash ("the goal is the small model doing as much work as it can be
// tuned to", user, S79).
//
// Two consequences worth holding. It incidentally SUBTRACTS a rail built for a model that could do
// less than Bonsai, so the later rail audit should not count it twice. And it raises prefill, which
// is now a real latency cost on the CPU tier (~10 tok/s, 63–71% of wall clock) though free on GPU.
//
// The Eat/Drink cap is not gone, it MOVED: `balanceListings`'s own EAT_DRINK_CAP bounds food inside
// the single balanced menu, now that eateries are no longer a second channel with a second cap.

/**
 * Which menu-line shape the opener is fed — the only thing that differs between replays of the same
 * captured anchors. Every record stamps its arm, so a pull can never be misattributed.
 *
 * [A_DESCRIPTION] is the shape v9 was tuned against and everything since has run: `name —
 * description`. The other arms add the listing's typed fields under it as discrete sub-facts;
 * [renderListingFacts] owns which fields each one feeds.
 *
 * The line of enquiry exists because S81 parsed, carried, recorded and tested the typed fields and
 * deliberately did NOT feed them — feeding more is a content change, and content changes get
 * measured rather than guessed. The axis is **fabrication**, not naming: S77's residuals were
 * invented signage and invented addresses, i.e. the model fabricating exactly the material we hold
 * and discard. So the question per field is whether a fed real fact displaces an invented one, or
 * whether it gets RECITED — the failure the fat weather block had, and the reason the lean one
 * exists. Every arm here is rejectable, and B was in fact rejected.
 *
 * [B_TYPED_FIELDS] (S83) fed address + hours together and was **REJECTED** on the criterion the S83
 * plan registered in advance — *"a wash that raises prefill is not a wash."* The fabrication gains
 * were real but small (ungrounded numbers 5→3, propers 8→6) and the one sizeable delta was naming,
 * the axis we are bound not to decide on, against **+23% prompt tokens and +45% attempt latency**.
 * Two things it did settle: recitation did NOT happen (fed addresses were used as places Pip walked
 * past), and addresses open a street-name route to the town name (`Fox Glacier Access Rd`).
 *
 * [C_HOURS_ONLY] (S84) exists because B **confounded "typed structure" with "address"**. Address
 * carried nearly all the cost — 62% coverage, disproportionately token-expensive (a per-field
 * character estimate predicted ~101 tokens for address+hours; the measured delta was 297), 9/30
 * candidates pushed into the [BonsaiNarrator.OPENER_MAX_TOKENS] ceiling, and all four street-name
 * leaks. Dropping it should remove ~all of that while keeping the field that motivated the arm:
 * S82's Deventer opener dropped an explicit "during some parts of the year" out of the prose it was
 * narrating and then wrote a frozen ice rink against a fed 25 °C. Opening season lives in `hours`,
 * so C asks the one question B could not isolate — **does a condition survive as a TYPED FIELD when
 * it demonstrably gets dropped from prose?** If it costs tokens and changes nothing measurable,
 * typed-field feeding is done as a lever for the opener, and that is a clean negative result.
 */
@Serializable
enum class FeedArm { A_DESCRIPTION, B_TYPED_FIELDS, C_HOURS_ONLY }

/**
 * S90 — **THE GATE** (docs/plans/session-90-opener-refinement.md). Where the fetched near-pins sit
 * inside "Things you saw and did today".
 *
 * S88's near-pin arms differed in **two** ways at once: pin present vs absent, *and* what sits at the
 * top of the menu. [[project-1bit-vivid-detail-hijack]] establishes that the leading section dominates
 * a 1-bit model, and menu lines 1–3 are named roughly 2× as often as lines 7+, so the measured 3×
 * naming lift cannot distinguish **recognisability** from **primacy**. Everything built since —
 * per-category fetch, concurrency, the town strip — rests on that lift.
 *
 * [FIRST] is what S88/S89 fed and what the whole arc was measured under. [MIDDLE] is the gate's one
 * variable: same anchors, same menu, same sampler settings, the pin lines moved out of the primacy
 * slot. Naming holds ⇒ the pin is doing real work and the arc stands. Naming collapses ⇒ S88 measured
 * list position, and the fetch has been tuned against the wrong mechanism.
 *
 * It is a per-batch parameter stamped into every record, never session state — the same discipline as
 * [FeedArm], for the same reason ([[feedback-verify-the-control-is-held]]).
 */
@Serializable
enum class PinPlacement { FIRST, MIDDLE }

/**
 * S118 — **what the near-pin lines are FRAMED as.** [STOPS] is what every prior number was measured
 * under and is the default.
 *
 * ## The defect
 *
 * S117 read *"I spent the day in Southampton"* on an **Eastleigh** anchor and called it a feed
 * defect on n=1. S118 checked every wrong-place stop in the twelve `arm-seeded` openers against the
 * message that produced it: **all of them were fed, none recalled.** Lake Merritt (Oakland, 12.7 km),
 * Vác Cathedral (*"located in the city of Vác"*, 12.3 km), White City (demolished 1934, 11.4 km),
 * the Port of Southampton (7.8 km) — every one a near-pin, used in pin order, opening the piece.
 * The model is not confabulating. It is doing exactly what this heading tells it to.
 *
 * The split by pin count is clean over those twelve: **0 wrong-place games among the five fed one
 * pin or none**, roughly five among the seven fed two or more. And `tools/read_quality.py` reads
 * `named a pin >5 km` as **flat across all three S117 decoder arms** (4/12, 5/12, 4/12) — no decoder
 * setting touches it, because it is not a decoder problem.
 *
 * ## Why the heading, and not the radius
 *
 * **Do not shrink the radius** (S117 §2): the same pins are the clue ladder's supply and *fame rises
 * with distance* (S105). A 12 km pin is right as a CLUE and wrong as a lunch stop, so the fix is in
 * the FRAMING — the channel is built for one surface and wrong on another.
 *
 * S89 named this exact variable and declined to move it: *"They sit in the same list as the listings
 * rather than under their own heading, because a heading would tell the model these lines are
 * special and that is a content instruction we have not measured."* That was the right call then and
 * this is the measurement.
 *
 * ## What [PASSED] changes, and what it deliberately does not
 *
 * The pins keep the primacy slot — their own heading is emitted **above** [SAW_AND_DID], in the same
 * order, with the same [renderNearPinLine] text. **The heading is the only thing that moves**, so a
 * difference between the arms is attributable to the framing alone and not to position
 * ([[feedback-verify-the-control-is-held]]). That matters because primacy is what the channel's whole
 * value rests on: S88 measured a fed pin named in 5–6 of 8 openers against a 19% baseline, and
 * [PinPlacement] exists because that lift could not be told apart from list position.
 *
 * The wording instructs rather than explains ([[feedback-prompts-instruct-not-explain]]) and carries
 * no distance, because a number is exactly the vivid detail a small model recites rather than
 * narrates ([[project-1bit-vivid-detail-hijack]]). It stays a *visit* framing rather than a
 * knowledge one — "passed" keeps the pin nameable, and naming it is the entire point of the channel.
 *
 * ## What it may cost, which is why it is measured and not adopted
 *
 * A pin that is only *passed* may be named less, or dropped. `fed items named` and the pin-naming
 * rows are what would show that, and a channel that stops being used has not been fixed. Built,
 * tested, left **OFF**, pre-registered ([[feedback-no-change-on-one-finding]]).
 *
 * ## S119 — the placebos, and why there are two
 *
 * At n=30 [PASSED] took runaways **8/30 → 0/30** on matched seeds and halved the wrong-place rate,
 * replicating n=12. At the control's 27% rate a 0/30 return is ≈1 in 10,000, so it is suppression and
 * not a re-rolled sample — **but a perturbation and a mechanism look identical without a placebo**
 * (S118). S113's *a runaway is list mode* says the heading works by splitting a ~21-bullet block in
 * two; if that is the whole story, ANY heading does it and the words are decoration.
 *
 * **A placebo heading cannot be neutral.** Every candidate leans somewhere, and which way it leans
 * decides which error the read is exposed to. So there are two, run as separate arms on one draw:
 *
 * - [PLACEBO_TIGHT] holds the noun and varies only the relation, at an **exact length match** — the
 *   two headings differ by ten characters in one span. Its lean is toward [STOPS], the conservative
 *   direction: if it still kills runaways, the split is the mechanism and there is no escape hatch.
 *   It shares *"Landmarks"*, so a positive result licenses *"the relational clause does nothing"*
 *   rather than the broader *"the words do nothing"*.
 * - [PLACEBO_WIDE] shares nothing with [PASSED] and carries that broader claim. Its risk runs the
 *   other way: *"Other things"* is additive and echoes [SAW_AND_DID], so it may semantically
 *   re-merge the block it structurally splits — biasing toward a false *"the words are load-bearing"*.
 *
 * Together they bracket the read. Neither alone does.
 *
 * **Neither may contain the word *list*.** S113 established that a runaway IS list mode, so a placebo
 * naming the failure mode risks re-arming it, and an underperforming arm could not then be told apart
 * from a re-triggered one. That is what ruled out the obvious candidate, *"Also on the list today:"*.
 */
@Serializable
enum class PinFraming(
    /**
     * The heading these pins are emitted under, **above** [SAW_AND_DID] — or null to leave them
     * folded inside it. One place decides what an arm feeds; the builder only lays it out.
     */
    val heading: String?,
    /**
     * What [uk.co.zlurgg.game.ArmRails.label] stamps into every record. Held byte-stable for
     * [PASSED]: S118's records say `passedpins`, and a relabelled arm is a re-attributed batch.
     */
    val labelToken: String,
) {
    /** The pins sit inside "Things you saw and did today:", unmarked. S88–S117, and the default. */
    STOPS(heading = null, labelToken = "stops"),

    /** The pins get their own heading above the stops, keeping the primacy slot. */
    PASSED(heading = LANDMARKS_PASSED, labelToken = "passed"),

    /** S119 — the TIGHT placebo: the same noun, no relation, an exact length match. See above. */
    PLACEBO_TIGHT(heading = LANDMARKS_AND_SIGHTS, labelToken = "placebotight"),

    /** S119 — the WIDE placebo: nothing shared with [PASSED]. See above. */
    PLACEBO_WIDE(heading = OTHER_THINGS, labelToken = "placebowide"),
}

/**
 * S179 — one of the agentic arm's planned stops as pass 2 is fed it: the fetched text as a listing, and the plan.
 * S182 — [foundOut], the stop's research notes, fed beneath the plan; null (every arm without research) feeds nothing.
 */
data class PlannedFeedStop(val listing: Listing, val what: String, val foundOut: String? = null)

/** S179 — `uk.co.zlurgg.game.PLANNED_WHAT_PREFIX`, the one the record and the tests name. */
private const val PLANNED_WHAT_PREFIX_FEED = uk.co.zlurgg.game.PLANNED_WHAT_PREFIX

fun buildItineraryUserMessage(
    menu: List<Listing>,
    placeContext: PlaceContext,
    // S81 — today's real weather + the real local date, replacing the Climate prose. Null → no block.
    live: LiveFacts?,
    // S80 — the trailing task is a REQUIRED parameter. It briefly defaulted to the E2B S66 pass-2
    // task so the harness batches could keep using it; those batches are gone, and leaving an E2B
    // default on the Bonsai game path is exactly the residue this session removed. The game passes
    // `BonsaiPrompts.OPENER_TASK_V9`.
    task: String,
    // S83 — defaults to the tuned shape, so every caller that is not the A/B keeps feeding exactly
    // what v9 was read against.
    arm: FeedArm = FeedArm.A_DESCRIPTION,
    // S88 — the fetched near-pins, or empty for the baseline. See below for why they go first.
    nearPins: List<NearPin> = emptyList(),
    // S90 — the gate's one variable. Defaults to what S88/S89 fed, so every caller that is not the
    // gate keeps feeding exactly the arm the 3× naming lift was measured under.
    pinPlacement: PinPlacement = PinPlacement.FIRST,
    // S118 — the framing arm. Defaults to what S88–S117 fed, so every caller that is not the arm
    // keeps producing byte-identical messages.
    pinFraming: PinFraming = PinFraming.STOPS,
    // S152 — the anatomy's untraced line (`docs/notes/prompt-anatomy.md` U2). Defaults on, so every
    // caller that is not the arm keeps producing byte-identical messages.
    countryLean: Boolean = true,
    // S153 — the anatomy's U1 and U9 arms. Both default on, so every other caller is byte-identical.
    countryName: Boolean = true,
    weatherFelt: Boolean = true,
    // S162 — the one-figure weather arm. Defaults off, so every other caller is byte-identical.
    weatherOneFigure: Boolean = false,
    // S173 — the °C arm: no temperature fed at all. Defaults off, so every other caller is byte-identical.
    weatherNoFigure: Boolean = false,
    // S163 — the distance arm: the point every fed line's distance is measured from (the anchor, the
    // same point the pins' `km` was measured from), or null to feed no distances. Null by default, so
    // every other caller is byte-identical. See [stopDistanceWords].
    stopDistanceOrigin: Pair<Double, Double>? = null,
    // S170 — the feed-order arm (`structured-day-plan` §8): within each block, lines go in distance-band
    // order. Inert without [stopDistanceOrigin]. Off by default, so every other caller is byte-identical.
    feedOrder: Boolean = false,
    // S179 — the agentic arm (`agentic-day-probe` §4): pass 1's three stops REPLACE the menu and pins under the same
    // heading, each with its fetched text and the planner's `what` as Pip's plan. Null by default, so every other caller
    // is byte-identical. The caller passes the stops' listings as [menu] and no pins, so the food block is empty.
    plannedStops: List<PlannedFeedStop>? = null,
): String = buildString {
    // S163 — a listing's distance, by haversine on its own coordinates; null when it has none (13% of
    // S162's feed), and an untagged line is then exactly the line every other arm feeds.
    fun Listing.km(): Double? {
        val o = stopDistanceOrigin ?: return null
        val la = lat ?: return null
        val ln = lng ?: return null
        return haversineKm(o.first, o.second, la, ln)
    }
    fun NearPin.kmOrNull(): Double? = if (stopDistanceOrigin == null) null else km
    // S170 — §8's sort. Geometry only, and it removes nothing: the same lines, re-ordered within their block.
    // Pins go by sitelinks within a band (they arrive that way, but the reach split must not be what decides),
    // and listings keep the menu's own order within a band (`sortedWith` is stable).
    val sortFeed = feedOrder && stopDistanceOrigin != null
    val orderedPins = if (sortFeed) {
        nearPins.sortedWith(compareBy<NearPin>({ stopDistanceBand(it.kmOrNull()) }, { -it.sitelinks }))
    } else {
        nearPins
    }
    // S66 pass-1 — the country as STEERING (S46 measured that withholding it costs distinctiveness),
    // so the country line stays.
    //
    // S86 — its trailing ban does NOT. It read `Never write "$country" or the town name.`, an
    // unscoped restatement of a rule the system prompt already carries — and once that rule is
    // scoped to Pip's own statement (v11), an unscoped duplicate here would simply undo the change
    // on the quarter of listings the change exists for. One rule, stated once, in the block headed
    // "Rules, obey exactly". Nothing is lost from the invariant.
    //
    // It was also self-defeating in its own right: S85 traced a `French` leak on a French anchor to
    // THIS line — the rail naming the very term it forbids ([[feedback-prompts-instruct-not-explain]]).
    placeContext.country?.let {
        val line = listOfNotNull("You are in $it.".takeIf { countryName }, "Lean into what is particular to here.".takeIf { countryLean })
        if (line.isNotEmpty()) {
            appendLine(line.joinToString(" "))
            appendLine()
        }
    }
    // S86 — the SIGNS INVITATION IS DELETED. It read "Signs here are in $language. You may show the
    // real words on signs, but never name the language." (E2B, S66 pass-1), and it was the one E2B
    // rail measured as actively HARMFUL rather than merely inert:
    //
    //   • We feed NO sign text at all. `alt=` (the only native-script material we hold) is in no
    //     arm, so "show the real words on signs" is an invitation to invent, against an explicit
    //     "no made-up ... signs" rail in the system prompt. The model takes the invitation.
    //   • Measured on the 60 recorded candidates: 21 sign/plaque/notice sentences, and of the sign
    //     texts it quoted only 1 of 5 appears anywhere in the fed data. The rest are fabricated —
    //     invented shop slogans, an invented street address on a signboard, and in one case an
    //     invented street corner naming streets from a DIFFERENT district of the right city.
    //   • That last class is the expensive one: a fabricated street name is a FALSE PIN, the same
    //     failure S84's guesser-eval pilot found paraphrase producing, and the thing the S87 fetch
    //     exists to get right. We were inviting it.
    //
    // Nothing is lost from the leak invariant: "never name the language" is still carried by the
    // system prompt's own rule, which also forbids saying what language anything is written in.
    // Native-language phrases remain a DATA want, not a rail ([[project-linguist-signs-data-not-prompt]]) —
    // the honest version of this feature feeds real `alt=` text and is gated on the unmeasured
    // question of whether a 1-bit model renders Thai/Cyrillic/Korean faithfully.
    // S81 — ONE balanced menu, split by type at render. Eat/Drink keep their own heading because the
    // host harness's message has that shape and v9 was tuned against it; what changed is that both
    // halves come from a single parse and a single balance, so food can't be counted twice.
    val (food, sights) = menu.partition { it.type == WikiSection.EAT || it.type == WikiSection.DRINK }
    // S83 — under a typed-fields arm each line gains the listing's typed fields as indented
    // sub-facts. Indented rather than appended to the line so a fact stays legibly a FACT and does
    // not read as more description; a listing with no typed fields renders exactly as arm A.
    //
    // S84 — the arm gate moved INTO `renderListingFacts`, which returns empty for arm A. One place
    // decides what an arm feeds; this call site only decides how a fact is laid out.
    fun StringBuilder.appendFacts(l: Listing) {
        renderListingFacts(l, arm).forEach { appendLine("    · $it") }
    }
    // S118 — under [PinFraming.PASSED] the pins are lifted out of the stops list into their own
    // block ABOVE it, keeping the primacy slot they have held since S88 and changing only what they
    // are called. [PinPlacement] has nothing to place in that arm — the two knobs answer the same
    // policy question, and a rail with two matching rules has two answers to one question
    // (S81/S101/S102) — so PASSED owns the position and the gate applies to STOPS alone.
    //
    // S119 — keyed on the framing's own heading rather than on one enum value, so adding a placebo
    // arm cannot leave the lift wired to [PinFraming.PASSED] alone while the label says otherwise.
    val framedHeading = pinFraming.heading?.takeIf { nearPins.isNotEmpty() }
    val framedOut = framedHeading != null
    if (framedHeading != null) {
        appendLine(framedHeading)
        orderedPins.forEach { appendLine("- ${withStopDistance(renderNearPinLine(it), it.label, it.kmOrNull())}") }
        appendLine()
    }
    appendLine(SAW_AND_DID)
    if (plannedStops != null) {
        // S179 — the plan's order, which on Apple plans the day from the top (S163/S169). The fact line is a
        // listing's line exactly as the control renders one; the plan rides beneath it as a sub-line.
        plannedStops.forEach {
            appendLine("- ${renderListingLine(it.listing)}")
            // S186 — a blank plan feeds no plan line (the MapKit arm drops a `what` whose every sentence carried a figure).
            if (it.what.isNotBlank()) appendLine("    · $PLANNED_WHAT_PREFIX_FEED${it.what}")
            it.foundOut?.let { notes -> appendLine("    · ${uk.co.zlurgg.game.FOUND_OUT_PREFIX}$notes") }
        }
    }
    // S88 — THE NEAR-PINS GO FIRST, and the position is the measured part.
    //
    // Menu lines 1–3 are named roughly 2× as often as lines 7+, and the same primacy effect is why
    // the weather block leads with its condition word and why S76 adopted an eat-first section order
    // ([[project-1bit-vivid-detail-hijack]]). A pin is the one line in this message that a player
    // has any chance of recognising — S85 measured that only 22% of the fed listings resolve to a
    // Wikidata item at all — so it gets the position most likely to be used. It works: a fed pin is
    // named in 5–6 of 8 openers against a 19% baseline for an ordinary listing, and several get used
    // at once (4 of 5 at Semarang), which is why ALL of them are fed rather than the head of the
    // ranking. S89: per-category returns 1–6, and how many belong to the opener versus a clue
    // reserve is the open question the playtest exists to answer.
    //
    // They render exactly as a listing does, `name — description` ([renderNearPinLine]) — S89
    // reversed S88's bare-name feed, because the description is what the measured arm fed and is
    // also a filter stage upstream (no article intro ⇒ no pin). What a description can carry is the
    // town name, and that is answered on the DATA side by `redactKnownPlace`, not by feeding less.
    //
    // They sit in the same list as the listings rather than under their own heading, because a
    // heading would tell the model these lines are special and that is a content instruction we
    // have not measured.
    //
    // S90 — and that position is now THE GATE ([PinPlacement]). Under [PinPlacement.MIDDLE] the same
    // lines are emitted in the same order, moved to the midpoint of the stops; nothing else about the
    // message changes, so a naming difference between the two runs is attributable to list position
    // alone. The split is the CEILING half, which keeps at least one ordinary listing ahead of the
    // pins on a thin menu — a floor'd half would put them back in the primacy slot at `sights.size
    // <= 1` and quietly re-run the baseline under the gate's label.
    fun NearPin.line() = "- ${withStopDistance(renderNearPinLine(this), label, kmOrNull())}"
    fun StringBuilder.appendSights(range: List<Listing>) =
        range.forEach { appendLine("- ${withStopDistance(renderListingLine(it), it.name, it.km())}"); appendFacts(it) }
    if (plannedStops != null) {
        // S179 — nothing else goes in this block: the plan replaced it.
    } else if (sortFeed) {
        // S170 — band by band: that band's pins first, then its listings, then coordinate-less listings last
        // (an unknown distance must not outrank a known near one). [pinPlacement] places nothing here; the
        // band IS the placement, and two rules for one position would be two answers to one question (S101).
        for (band in 0..STOP_BAND_UNKNOWN) {
            if (!framedOut) orderedPins.filter { stopDistanceBand(it.kmOrNull()) == band }.forEach { appendLine(it.line()) }
            appendSights(sights.filter { stopDistanceBand(it.km()) == band })
        }
    } else {
        val pinLines = if (framedOut) emptyList() else nearPins.map { it.line() }
        val split = when (pinPlacement) {
            PinPlacement.FIRST -> 0
            PinPlacement.MIDDLE -> (sights.size + 1) / 2
        }
        appendSights(sights.take(split))
        pinLines.forEach { appendLine(it) }
        appendSights(sights.drop(split))
    }
    appendLine()
    if (food.isNotEmpty()) {
        appendLine("Places you could eat and drink:")
        // S82 — food renders under its own (160-char) budget, stops under the sentence-aware one.
        // Two renderers is what the harness fed; one flat cut was the un-ported part.
        // S170 — under the feed-order arm, banded within the block; the heading and the eat/drink split stay (§8).
        (if (sortFeed) food.sortedBy { stopDistanceBand(it.km()) } else food).forEach { appendLine("- ${withStopDistance(renderEateryLine(it), it.name, it.km())}"); appendFacts(it) }
        appendLine()
    }
    // S81 — live weather + the real local date replace the Climate prose (deleted), and Get-around is
    // gone entirely: it had no live consumer and the S80 Madrid opener narrated it back at us, metro
    // "Zone A" and all. The block carries its own "felt, not recited" line as part of the tuned
    // host-side text, so nothing is appended around it here.
    live?.let { renderLiveBlock(it, weatherFelt, weatherOneFigure, weatherNoFigure) }?.let {
        appendLine(it)
        appendLine()
    }
    append(task)
}

/**
 * S163 — **how far a fed line is, in words** (`docs/plans/session-163-distance-arm.md`). The route probe
 * found the opener's impossible days are the near-pins (median 6.7 km against the menu's ~1 km), taken
 * because they sit in slots 1–3, and that the model has nothing to plan a day with: it cannot know Muir
 * Woods is across a bridge. This tells it.
 *
 * **Words, never figures:** a precise figure in a fed block gets recited wherever it sits (S77 → S123).
 * **No transport mode:** *"a bus ride"* would be false on an island and an invitation to invent one.
 * The bands are walking-scale: ~25 minutes on foot, then the pin median.
 */
fun stopDistanceWords(km: Double): String = when {
    km <= STOP_NEAR_KM -> "close by"
    km <= STOP_FURTHER_KM -> "further out"
    else -> "a long way out"
}

/**
 * S170 — [stopDistanceWords]' band as a rank for the feed-order sort: 0 close by, 1 further out, 2 a long
 * way out, [STOP_BAND_UNKNOWN] for an item with no coordinates, which sorts after every banded one.
 */
fun stopDistanceBand(km: Double?): Int = when {
    km == null -> STOP_BAND_UNKNOWN
    km <= STOP_NEAR_KM -> 0
    km <= STOP_FURTHER_KM -> 1
    else -> 2
}

/** S170 — the rank of an item with no distance: after all three bands. */
const val STOP_BAND_UNKNOWN: Int = 3

/** S163 — the upper edge of [stopDistanceWords]' *close by*: about 25 minutes on foot. */
const val STOP_NEAR_KM: Double = 2.0

/** S163 — the upper edge of *further out*: S162's near-pin median distance was 6.7 km. */
const val STOP_FURTHER_KM: Double = 6.0

/**
 * S163 — [line] with *"(close by)"* after its [name], or [line] unchanged when [km] is null (no origin,
 * or an item with no coordinates). The tag sits on the NAME so it reads as a property of the place,
 * and a line that does not start with its name is fed untagged rather than tagged in the wrong spot.
 */
internal fun withStopDistance(line: String, name: String, km: Double?): String =
    if (km == null || !line.startsWith(name)) line
    else "$name (${stopDistanceWords(km)})${line.removePrefix(name)}"

/**
 * S97 — one line of a clue's fed material, and the name that line belongs to.
 *
 * Two fields rather than one string because the two are used for different things and the S76 read
 * needed both: [line] is what the model is shown (`name — description`, exactly the shape a listing
 * or a near-pin takes in the opener's own menu, so the model has seen this format), while [name] is
 * what the leak rail STRIPS before scanning and what the grounding gate looks for afterwards. A
 * handed name that happens to embed the town is a clue, not a leak
 * ([[feedback-answer-leak-definition]]), and that distinction is only computable if the names travel
 * separately from the prose.
 */
data class ClueItem(
    val name: String,
    val line: String,
    /**
     * S109 — **the item's Wikidata id, so its picture can be keyed on it.**
     *
     * [NearPin.qid] for a pin; [Listing.wikidata] for a menu listing — fetched and recorded since
     * S81 and, until now, read by nothing at all, despite being **24% of the town channel's supply**.
     * Null above the town rung, whose "item" is a source article and whose image is the unit's
     * ([UnitImage]), and null for the ~47% of listings the wikitext gives no id.
     *
     * It reaches no prompt: [line] is the whole of what the model is shown. This travels beside the
     * name for the same reason the name travels beside the line — the picture is keyed on **which
     * item the clue named**, which is only computable if identity survives the feed.
     */
    val qid: String? = null,
    /** S109 — which channel [qid] came from, for the read's *which source answered* row. */
    val source: ClueItemSource? = null,
)

/**
 * S97 — the clue user message. Byte-exact in shape with `read_clues.py`'s town-tier prompt:
 * the same heading the opener uses, the fed lines, a blank line, the task.
 *
 * Deliberately NOT carried over from [buildItineraryUserMessage]: no country steering line, no live
 * weather block, no typed-field sub-bullets. S76's read fed exactly this and nothing else, and every
 * one of those would be an unmeasured delta on a surface that has no baseline yet
 * ([[feedback-validate-channel-before-refining]]).
 */
fun buildClueUserMessage(
    items: List<ClueItem>,
    task: String,
    // S99 — the heading is per-rung, because it was contradicting the task. The country task
    // deliberately drops *"what you saw"* ([BonsaiPrompts.CLUE_TASK_COUNTRY_V1]): at that altitude
    // there is no thing on a list, and asking for a scene the model was not given is the framing
    // [[project-clue-task-framing-steers-confab]] measured steering Bonsai into confabulation. A fixed
    // *"Things you saw and did today"* above `French — the language spoken where you were` puts that
    // framing straight back one line above the instruction not to use it.
    heading: String = SAW_AND_DID,
): String = buildString {
    appendLine(heading)
    items.forEach { appendLine("- ${it.line}") }
    appendLine()
    append(task)
}

/**
 * S100 — the UPPER rungs' clue user message: a heading, a prose slice, a blank line, the task.
 *
 * Byte-exact in shape with `read_clues.py`'s country and region prompts, which is the whole point of
 * having it rather than reusing [buildClueUserMessage]. The town rung feeds a **bulleted list** of
 * parsed listings because that is what it has; the upper rungs feed a **continuous prose slice** of
 * an article, and S76's measured result — the one this session exists to reproduce — was read on
 * exactly this shape. Rendering the slice as a single 900-character bullet would be an unmeasured
 * delta on a surface whose baseline is the only thing making the read legible.
 */
fun buildUpperRungClueUserMessage(heading: String, prose: String, task: String): String =
    "$heading\n$prose\n\n$task"

/**
 * S99's country heading, kept beside [BonsaiPrompts.CLUE_TASK_COUNTRY_V1] and unused by the game.
 *
 * The two are one arm — a single typed fact under a heading that names it — and re-running S99 means
 * swapping **both** back in [uk.co.zlurgg.game.clueHeadingFor] and
 * [uk.co.zlurgg.game.clueTaskFor]. Kept byte-exact rather than deleted so that comparison stays
 * reproducible; deleting one of a pair is how an arm becomes un-re-runnable without anyone noticing.
 */
const val TRUE_OF_WHERE_YOU_WERE = "True of the place you were in today:"

/** The town rung's heading — what it has always been, kept byte-exact with `read_clues.py`. */
const val SAW_AND_DID = "Things you saw and did today:"

/**
 * S118 — the near-pin heading under [PinFraming.PASSED]. See that enum for the measurement.
 *
 * *"Landmarks"* rather than *"places"* because the pin channel ranks by fame and the word is true of
 * what it returns; *"passed today"* rather than a negation because a small model given
 * *"you did not go to these"* has been handed the sentence it will then write. It states what these
 * lines ARE, in the register the rest of the message uses, and stops there
 * ([[feedback-prompts-instruct-not-explain]]).
 */
const val LANDMARKS_PASSED = "Landmarks you passed today:"

/**
 * S119 — the TIGHT placebo heading. **27 characters, exactly [LANDMARKS_PASSED]'s length**, so the
 * two arms differ by an identical byte count and not merely a comparable one.
 *
 * Same shape, same trailing *"today:"*, same opening noun; the varied span is exactly ten characters
 * in one slot (*"you passed"* → *"and sights"*). It asserts no relation to Pip's day — *"sights"* is a
 * category label, not a claim that Pip saw them — so what it holds constant is the noun and what it
 * removes is the relation. See [PinFraming] for which claim that licenses.
 */
const val LANDMARKS_AND_SIGHTS = "Landmarks and sights today:"

/**
 * S119 — the WIDE placebo heading. Shares nothing with [LANDMARKS_PASSED] but its register and its
 * *"today:"*, which is what lets a positive result speak about the words rather than the clause.
 *
 * No verb for the model to adopt (S118: *"passed"* put *"I walked past X"* in the output), no
 * proximity, no perception, no knowledge framing — and no *"list"*, which names the failure mode.
 */
const val OTHER_THINGS = "Other things for today:"

/**
 * The country rung's heading, byte-exact with `read_clues.py`'s country prompt (S100).
 *
 * **This replaces S99's `"True of the place you were in today:"`**, which was written for a
 * single typed fact — the shape S99 shipped deliberately while the upper-rung fetch was deferred, and
 * the shape its read found producing 113-word inventions from one fed noun. What follows the heading
 * now is the country's own article, so the heading is the one the article was measured under.
 */
const val ABOUT_THE_COUNTRY = "A little about the country you were in:"

/** The region rung's heading, byte-exact with `read_clues.py`'s region prompt (S100). */
const val ABOUT_THIS_CORNER = "A little about this corner of the country:"

// S81 — the SENSE-LENS rotation (S48/S49) is DELETED. It was an E2B register compensation: a
// per-game (later per-stop) sensory channel selected to break E2B's touch/stone default. Bonsai's v9
// scaffold carries its own register clause ("real specifics"), so stacking both would layer two
// register instructions on one generation, and S80 had already taken the append off the game path
// ([[feedback-subtract-dont-port-for-new-model]] — subtract for a new model, don't port).

// Session 11 / Probe 4 — guess-mode opener user message. Used by the ad-hoc Generate
// path in the harness (with live Overpass + GUESS_OPENER system instruction). For the
// two-stage flow, see buildOpenerPlanUserMessage + buildOpenerWriteUserMessage below.
fun buildGuessOpenerUserMessage(placeLabel: String, menuItems: List<String>): String = buildString {
    appendLine("Today you are in $placeLabel.")
    appendLine()
    appendLine("Around you:")
    menuItems.forEach { appendLine("- $it") }
    appendLine()
    append("Pick what fits you and write 150–280 words about the day. Choose from what's around you — do not invent places that are not there.")
}

// Session 12.5 continuation — Stage 1 of the two-stage opener flow. Used with
// Persona.OPENER_PLANNER. Output parsed by parsePlannerPicks: each non-empty line is
// matched against the original menu items and those that match become Stage 2 input.
// Session 28 (lever E) — the planner picks what honestly fits a day, a FLEXIBLE count, not a
// fixed range: a rich menu → more picks → a fuller day; a thin menu → fewer picks → an honest
// short day. The pick count is an OUTPUT of the material, never an input (the ④/long-form
// failure: forcing 6–8 picks ate the reserve and converged the days). [pickHint] stays a param
// so the long-form comparison can still pin a count, but the default is the flexible directive.
const val PLANNER_PICK_HINT_DEFAULT = "as many as make a real day out, and no more"

// Session 29 — [appetite] biases the picks toward what Pip's into today (where the menu allows; a
// thin menu just can't, and the writer-side foregrounding carries the variety there instead). The
// "still a real, varied day" caveat stops the planner picking ONLY that one kind of thing — which
// would thin clue variety and collide with the type-balance the distiller already did. null
// (baseline) leaves the picks unbiased = exactly the S28 planner.
fun buildOpenerPlanUserMessage(
    placeLabel: String,
    menuItems: List<String>,
    pickHint: String = PLANNER_PICK_HINT_DEFAULT,
    appetite: Appetite? = null,
): String = buildString {
    appendLine("Today you are in $placeLabel.")
    appendLine()
    appendLine("Around you:")
    menuItems.forEach { appendLine("- $it") }
    appendLine()
    append(
        "Pick the items from the list above that fit together as one day out — $pickHint. " +
            "A quiet place is a short day; a place with a lot going on is a fuller one. " +
            "Pip wouldn't have two meals in a row, or visit a place twice. " +
            "Leave the rest for another day. ",
    )
    appetite?.let {
        append(
            "Today Pip is especially drawn to ${it.want} — lean the picks that way where the list " +
                "allows, but still pick a real, varied day, not only that one kind of thing. ",
        )
    }
    append(
        "List the picked items, one per line, exactly as they appear in the list above. " +
            "No introduction, no commentary, no numbering — just the items.",
    )
}

// Session 12.5 continuation — Stage 2 of the two-stage opener flow. Picked items framed
// as "Today you visited:" — a settled fact, not a menu to pick from. The shape enables
// the realistic-day story.
//
// v2 (Probe 5d) — transition directive without listing explicit transport. v3 (Probe
// 5e+) drops the "do not invent new places" closing directive — the two-stage flow's
// structural pre-trim already constrains the writer.
// Session 26/27 — opener FORM rotation (the variety lever). The S26 step-1 check confirmed
// E2B obeys forms prompt-only; this is the product-length wiring. Each form is a SHAPE the
// writer tells the day in — the picked clues stay the same, only the telling varies (the
// S16 fix for landmark-monodominant anchors, where the planner picks the same must-sees
// every day).
//
// Session 27 — the PRODUCT re-cut. The pilot's 6 forms proved CONTROLLABILITY (does the knob
// move?); the product opener is a *story of a day*, so each form is re-judged story-or-not,
// not obeyed-or-not ([[feedback-form-set-story-not-test]]):
//   • LIST dropped — a numbered enumeration is not a story (and at length it pads by
//     inventing items: the constrained-RAG #2 failure, S26 long-form). Its testing job — the
//     most unambiguous obedience signal — is done.
//   • LETTER dropped (S26) — salutation/sign-off is the saveable-artefact framing Probe 4
//     de-shaped GUESS_OPENER to avoid; no clue value.
//   • CAPTION dropped (S26) — inherently ~40-60 w; can't be a 150-280 w opener and stay one.
// Kept (the three reliable story registers that hold full clue density): CHRONO (the spine),
// NOTEBOOK (terse diary fragments), SNAPSHOTS (titled moments).
// Replacement candidates for the variety LIST gave — story-preserving tellings ([[feedback-judge-detail-by-fit]]):
//   • REVERSE_CHRONO — same clues + same story, reversed order. KEPT (S29), tidied (see below).
//   • THROUGH_THREAD — the day told along one thread. DROPPED (S29): S28 measured it ≈ CHRONO by
//     eye and number — it never read as one thread followed, so it bought no variety. (S22's
//     coin-flip-at-4B risk for the "harder" tellings was the flagged hazard; THROUGH_THREAD hit it.)
// These are PRODUCT-LENGTH shape directives (#16 conditions-not-examples), NOT the pilot's short
// condition text. S29: the variety axis is now appetite × form — appetite is the strong content
// multiplier (changes WHAT Pip selects/foregrounds), the forms are secondary packaging.
val OPENER_FORM_SHAPES: Map<String, String> = mapOf(
    "CHRONO" to "a flowing account of the day in order, each stop leading to the next",
    "NOTEBOOK" to "jotted notebook notes — short dashed fragments and quick observations, not full polished paragraphs",
    "SNAPSHOTS" to "a few titled snapshots — each one a short moment: a place or thing, then a couple of sentences",
    // Session 29 — tidied from the S28 version. The old "starts at the end … works back to the
    // morning" wording let E2B double back with two competing "the morning started…" sections and
    // pad to 332–402 w. The explicit "tell each stop once; do not start again from the morning"
    // kills the double-start; natural length (lever E) caps the pad.
    // Session 30 — the S29 tidy didn't hold: the openers still tacked on a redundant "I started the
    // day by…" recap paragraph after reaching the first stop (handover lever B). Added an explicit
    // stop-on-the-first-thing + no-closing-recap clause to forbid that tail.
    // Session 31 (lever 3) — the S30 fix was PARTIAL (Fez j2 still recapped). One more tightening: the
    // first thing you did must be the FINAL sentence, told as a moment not a summary — end there, no
    // sentence after it. If this still leaks on the read, drop REVERSE_CHRONO (coprime-safe — decide
    // by inspection #23).
    "REVERSE_CHRONO" to "a flowing account told back-to-front — open with the last thing you did today and work backwards toward the first, each stop leading to the one before it; tell each stop once and do not start again from the morning. The first thing you did is the very last thing you write — tell it as a moment, in one specific detail, and end there with no sentence after it. Do not add a closing paragraph that recaps the day or restates how the morning began.",
    // Session 29 — THROUGH_THREAD dropped: S28 measured it ≈ CHRONO by eye and by number (it does
    // not read as one thread followed), so it bought no variety. The variety axis is now appetite ×
    // form (the appetite is the strong content multiplier the forms alone couldn't supply).
)

/**
 * Rotation order for the opener variety lever (one form per day, cycled by cell). The S27
 * product subset: the three kept story registers + the two replacement candidates. The
 * guesser-eval makes the final cut — a candidate that varies the shape but lowers the median
 * guesser's ladder-climb is anti-product and drops.
 */
val OPENER_ROTATION_FORMS: List<String> = OPENER_FORM_SHAPES.keys.toList()

// Session 29 — the appetite-persona crew (the STRONG variety axis; forms are secondary texture).
// See docs/plans/pip-personas-and-forms.md + [[project-persona-voice-only]]. Each member is an
// APPETITE — what Pip is into / wants today — NOT a tone. Persona-as-want bites (clue-level Walker
// 8/8); persona-as-voice collapses (Session 4). The user NEVER sees a member's name — user-facing
// it's always one mini-me on adventures; the crew is an internal authoring device, the same hidden
// mechanism as the clue-level lenses lifted up to the opener.
//
// [want] is a NOUN PHRASE that drops into "drawn to ${want}" in both the planner (bias what gets
// picked, where the menu allows) and the writer (bias what gets foregrounded — the menu-independent
// variety + interiority engine: the same thin place reads fresh under a different appetite).
//
// The discipline an appetite must pass — sharpened by the Session-29 first run (#12/#4): persona-as-
// domain bites IFF it is ORTHOGONAL to the model's default output mode (observe-and-describe). The
// strong appetites each force a NON-DEFAULT ACTION — forage (taste), ramble (move), magpie (handle),
// time-dig (date the age) — so they displace the tour-log. The first-run WATCHER ("watch people")
// FAILED for exactly this reason: watching IS the default observe-and-describe mode, so it had
// nothing to push against and got swamped by the generic stone/ramparts reflex (the opener-level
// repeat of Probe-3 Walker). Recut here to TALKER — getting into conversation is an ACTION, not a
// way of looking, so it's orthogonal. (The clue-level ClueLens.WATCHER stays as-is: at clue level
// the user's clue request supplies the orthogonality, a different mechanism — #12.)
//
// Starter crew of 5 (Session-29): the roster's Drifter ("no agenda") + a mood modifier are deferred
// — a low-agenda want is the one most likely to collapse back to the tour-log default this work
// fights, and it thins the clue set most (the guesser-eval concern). Easy to add if the read wants.
enum class Appetite(val displayName: String, val want: String) {
    FORAGER("Forager", "what's grown, made, and eaten here — the markets, the food, the things made by hand"),
    TALKER("Talker", "the people you get talking to — what they tell you, what they're up to, the accents and odd turns of phrase you catch"),
    RAMBLER("Rambler", "the going itself — the routes and distances, the way the ground and the streets change between one place and the next"),
    MAGPIE("Magpie", "objects and small finds — textures, oddments, the little particular things most people walk past"),
    TIME_DIGGER("Time-digger", "the old layers of the place — what happened here, what's worn or ruined or ancient, how far back it goes"),
}

/**
 * Rotation order for the appetite axis (one appetite per day, cycled by cell — parallel to
 * [OPENER_ROTATION_FORMS]). 5 appetites × 4 forms: the counts are coprime, so over an anchor's
 * repeats the (appetite, form) pairs decorrelate naturally rather than locking into a fixed
 * pairing. Appetite is the strong multiplier (changes WHAT Pip selects + foregrounds = content
 * variety); form is the secondary packaging.
 */
val OPENER_ROTATION_APPETITES: List<Appetite> = Appetite.values().toList()

// ── Session 39 — opener style-lever spike (docs/plans/opener-style-lever-spike.md) ────────────────
//
// Two CONCRETE BEHAVIOURAL/STRUCTURAL levers, composed WITH appetite×form, to test whether they break
// the stock-beat armature (walk→handle-object→sit-and-watch) that survives appetite/form/place/E4B
// (S30/S31/S35/S38 — [[project-forms-packaging-not-mode]]) or just re-word it. NOT tone/register
// (collapses at E2B — Session 4, [[project-persona-voice-only]]). The litmus (#12/#4): a lever bites
// IFF it forces a concrete NON-DEFAULT BEHAVIOUR, not a mood to hold — both below are behaviours.
//
// Lever A — opening-line disruption + DOING-LED ([OPENER_DOING_LED_DIRECTIVE]). GUESS_OPENER_STANCE
// already has a soft doing-led line the S38 read showed doesn't break the beats; the NEW contribution
// is the OPENING-LINE disruption (forbid opening on movement/arrival — nearly every opener opens
// "I walked to X"). Injected per-cell (not in the persona) so the ② appetite×form baseline stays a
// clean A/B anchor. Restructures the REAL material (open on a real picked thing) — never demands
// invented incident (E2B confabulates when pushed, [[project-transit-confabulates-e2b]]).
//
// Lever B — grammatical VOICE control, as TWO explicit axes: TENSE and PERSON. The first spike run
// (S39) found the grammatical "devices" don't break the beat armature (re-word, not re-mode — a
// bigger-model job), BUT surfaced that the model ALREADY slips tense uncontrolled (~1/3 of openers
// drift past↔present) and always defaults to first person. So instead of one-off "devices", CONTROL
// those two knobs and use them as deliberate variety axes (per-cell rotation, parallel to
// appetite/form): the model already proves it can do both tenses (it slips both ways), so this
// controls WHICH rather than asking for a new capability. Both values are explicit so PAST is
// controlled too (not slipping to present). Present-tense held 7/11 on the first run and fails
// benignly (a slip just reads as a normal past opener); both tenses are conceit-safe (Pip recounting
// its day). PERSON is measure-first ([[project-persona-voice-only]] warns voice-as-tone collapses,
// but tense proved me too quick to pre-judge): FIRST is the conceit-natural default; SECOND ("you
// climbed…") RISKS the conceit (reads as the USER's day, not Pip's — the guess frame is "Pip went,
// you guess"); THIRD ("Pip climbed…") is quirky self-narration — the read decides both, not a
// hypothesis. NO future tense (Pip already went — breaks the conceit).
enum class OpenerTense(val displayName: String, val instruction: String) {
    PAST("past", "Tell the day in the past tense, as a day you have come back from."),
    // S39 run: present held only 2/16 after the concrete verb-form example was dropped (16 rule) —
    // that example is LOAD-BEARING for a grammatical rule (held 7/11 with it). Restored, person-neutral
    // (no pronoun, so it doesn't fight the third-person axis). Present still fails benignly (a slip is a
    // normal past opener) and both tenses are conceit-safe.
    PRESENT("present", "Tell the day in the present tense, as if it is happening right now — use present-tense verbs (\"climb\", \"taste\", \"walk\"), not past-tense (\"climbed\", \"tasted\", \"walked\")."),
}

// S39 person read: all three obey 100%, but SECOND ("you gripped the map… you sat on the stone") makes
// the READER the traveller → breaks the guess mechanic ("guess where PIP went") → DROPPED. THIRD ("Pip
// was standing in Bristol Cathedral…") keeps the guess mechanic (Pip is still the traveller) and reads
// as charming external narration — a defensible variety option; its only cost is the diary-voice half of
// the conceit ("Pip writes to you"), which the user judged worth it. FIRST is the conceit-pure default.
enum class OpenerPerson(val displayName: String, val instruction: String) {
    FIRST("first", "Write in the first person, as yourself."),
    // S40: Pip has no gender. Third person gendered Pip ("he/his" ×11 in one Whitstable opener) despite
    // naming "they" — so the directive is now explicit about NEVER using he/she/him/her for Pip. (The
    // game pins FIRST to sidestep this entirely; this keeps the harness/research axis gender-neutral.)
    THIRD("third", "Write in the third person, about Pip by name. Pip has no gender: use only \"Pip\" and \"they/them/their\" — never \"I\", and never \"he\", \"she\", \"him\", or \"her\" for Pip."),
}

val OPENER_ROTATION_TENSES: List<OpenerTense> = OpenerTense.values().toList()
val OPENER_ROTATION_PERSONS: List<OpenerPerson> = OpenerPerson.values().toList()

// Lever A block — appended to the writer user message when doingLed is on. Opening-line disruption is
// the load-bearing new part; the lead-with-doing reinforcement backs the S38-weak stance line.
const val OPENER_DOING_LED_DIRECTIVE =
    "Do not begin by arriving or walking somewhere — no \"I walked…\", \"I headed to…\", \"I started the day at…\". " +
        "Open in the middle of one specific thing you were doing: a thing in your hands, a person right in front of you, " +
        "a sound, an action already underway. Lead each part of the day with what you did there — handled, climbed, " +
        "queued for, tasted — not what you looked at, watched, or stood near."

// Session 28 (lever E) — length is an OUTPUT of the material, not an input. [lengthBand] = null
// (the default) tells the writer to write at the day's natural length — a quiet day short, a full
// day longer, never padding to a target (the constrained-RAG #2 / ④ failure: a raised word target
// just buys invention or self-capped padding). A non-null band (e.g. the S26 long-form "350–500")
// still pins a worded count for the comparison runs that want one.
// Session 29 — [appetite] biases what the writer FOREGROUNDS (the menu-independent variety +
// interiority engine: a thin place with the same picks reads fresh under a different appetite). It
// composes with [form] (appetite = WHAT Pip dwells on; form = HOW it's structured). The lead-with-
// the-bit / not-a-flat-tour stance lives in [Persona.GUESS_OPENER_STANCE] (appetite-neutral); this
// per-cell block names today's specific pull. null (baseline) = exactly the S28 writer message.
fun buildOpenerWriteUserMessage(
    placeLabel: String,
    pickedItems: List<String>,
    form: String? = null,
    lengthBand: String? = null,
    appetite: Appetite? = null,
    // Session 39 style-lever spike. [doingLed] = Lever A (opening-line disruption + doing-led), a
    // fixed block; [tense]/[person] = Lever B (per-cell grammatical voice control). All null/false
    // (the default) = exactly the S38 appetite×form message, so the ② baseline is unchanged.
    doingLed: Boolean = false,
    tense: OpenerTense? = null,
    person: OpenerPerson? = null,
): String = buildString {
    appendLine("Today you are in $placeLabel.")
    appendLine()
    appendLine("Today you visited:")
    pickedItems.forEach { appendLine("- $it") }
    appendLine()
    appetite?.let {
        appendLine(
            "You went out today drawn to ${it.want}. That pull is what you noticed most — " +
                "let it shape what you dwell on and what you pass over quickly.",
        )
        appendLine()
    }
    if (doingLed) {
        appendLine(OPENER_DOING_LED_DIRECTIVE)
        appendLine()
    }
    val length = if (lengthBand != null) {
        "Write $lengthBand words about your day"
    } else {
        "Write about your day at a natural length — a quiet day is short, a full day longer; " +
            "don't pad to fill space"
    }
    if (form == null) {
        append(
            "$length, going through these places. " +
                "Use specifics that fit each place — and the way Pip moves between them. " +
                "Pip travels the way the place suggests.",
        )
    } else {
        val shape = OPENER_FORM_SHAPES.getValue(form)
        append(
            "$length, as $shape. " +
                "Use specifics that fit each place — the distinctive, named things are what a " +
                "reader recognises the place from. Pip moves the way the place suggests.",
        )
    }
    person?.let {
        append(" ")
        append(it.instruction)
    }
    tense?.let {
        append(" ")
        append(it.instruction)
    }
}

// Session 12.5 continuation — parse a planner response into a list of menu items the
// model picked. Three match strategies, tried in order:
//
//   1. Exact match — model copied a menu item verbatim.
//   2. Trailing-commentary: a menu item is a substring of the response line
//      (e.g. "a small bakery — for breakfast" matches "a small bakery").
//      Walks menu in descending-length order so the longest match wins.
//   3. Abbreviation: response line is a substring of a menu item (e.g. "Dung Gate"
//      matches "Dung Gate, an attraction worth a stop"). Required because small
//      models routinely strip suffixes despite "exactly as they appear".
//
// Strategy 3 ambiguity (response matches multiple menu items): drop the line.
// Returns picked items in their original case + order. Duplicates dropped.
fun parsePlannerPicks(planText: String, menu: List<String>): List<String> {
    val menuByNorm = menu.associateBy { normalisePlannerLine(it) }
    val picked = LinkedHashSet<String>()

    for (rawLine in planText.lines()) {
        val norm = normalisePlannerLine(rawLine)
        if (norm.isBlank()) continue

        val exact = menuByNorm[norm]
        if (exact != null) {
            picked.add(exact)
            continue
        }

        // Strategy 2: menu item as substring of response. Longest match wins.
        val trailingMatch = menu
            .sortedByDescending { it.length }
            .firstOrNull { item ->
                val nitem = normalisePlannerLine(item)
                nitem.isNotBlank() && nitem in norm
            }
        if (trailingMatch != null) {
            picked.add(trailingMatch)
            continue
        }

        // Strategy 3: response as substring of menu item. Multiple matches → ambiguous, drop.
        val abbreviationMatches = menu.filter { item ->
            val nitem = normalisePlannerLine(item)
            nitem.isNotBlank() && norm in nitem
        }
        if (abbreviationMatches.size == 1) {
            picked.add(abbreviationMatches.first())
        }
    }
    return picked.toList()
}

private val LEADING_BULLET = Regex("""^[\s\-\*•·•–—]*(\d+[.)\]]\s*)?""")
private val LEADING_ARTICLE = Regex("""^(a|an|the)\s+""")

private fun normalisePlannerLine(s: String): String {
    val deBulleted = LEADING_BULLET.replace(s, "").trim().lowercase()
    return LEADING_ARTICLE.replace(deBulleted, "")
}

// Strategy labels written into batch JSON for the live runners.
const val PROMPT_STRATEGY_OPENER_PLANNER_V1 = "gemma4-e2b-temp08-opener-planner-v1"
// Session 26 — planner asked for more picks (6–8), to feed the long-form writer real material.
const val PROMPT_STRATEGY_OPENER_PLANNER_MORE_PICKS = "gemma4-e2b-temp08-opener-planner-more-picks"
const val PLANNER_PICK_HINT_MORE = "6 to 8"
const val PROMPT_STRATEGY_OPENER_WRITER_V2 = "gemma4-e2b-temp08-opener-writer-v2"
// Session 26 — writer V2 + the FORM-rotation variety lever (subset of the locked 6, one shape
// per day cycled by cell). Baseline V2 keeps the fixed-chrono writer for the A/B.
const val PROMPT_STRATEGY_OPENER_WRITER_V3_FORMROT = "gemma4-e2b-temp08-opener-writer-v3-formrot"
// Session 26 — long-form FORM rotation: same forms, raised length band (longer openers).
const val PROMPT_STRATEGY_OPENER_WRITER_V3_FORMROT_LONG = "gemma4-e2b-temp08-opener-writer-v3-formrot-long"
// Session 29 — appetite × form: the GUESS_OPENER_STANCE writer + the per-cell appetite (planner
// bias + writer foregrounding) + form rotation. The treatment arm of the S29 A/B vs the S28 baseline.
const val PROMPT_STRATEGY_OPENER_WRITER_V4_APPETITE_FORM = "gemma4-e2b-temp08-opener-writer-v4-appetite-form"
// Session 39 — style-lever spike: appetite×form + Lever A (opening-line/doing-led), and + Lever B
// (tense × person voice rotation). The A/B treatment arms vs the V4 appetite×form baseline.
const val PROMPT_STRATEGY_OPENER_WRITER_V5_DOING_LED = "gemma4-e2b-temp08-opener-writer-v5-doing-led"
const val PROMPT_STRATEGY_OPENER_WRITER_V5_DOING_LED_VOICE = "gemma4-e2b-temp08-opener-writer-v5-doing-led-voice"
const val OPENER_LENGTH_BAND_LONG = "350–500"
const val PROMPT_STRATEGY_LENS_VIABILITY_GATE_V1 = "gemma4-e2b-temp08-lens-viability-gate-v1"
const val PROMPT_STRATEGY_CLUE_CELLS_V8_LINGUIST_RECOVERY = "gemma4-e2b-temp08-clue-cells-v8-linguist-recovery"
// Session 37 — name-first / distinctive-only reframe; reserve-grounded 4-lens set
// (FORAGER/ARCHITECT/WALKER/LINGUIST; WATCHER+SOUND dropped). WALKER re-pointed off transit.
const val PROMPT_STRATEGY_CLUE_CELLS_V9_NAME_FIRST = "gemma4-e2b-temp08-clue-cells-v9-name-first"
// Session 13.2 / Probe 6 — same v8 prompts as Probe 5h; framework-axis lever is
// N=3 candidates per cell with [scoreDistinctiveness] selection. Per principle #5,
// holds the prompt axis constant while varying the framework axis.
const val PROMPT_STRATEGY_CLUE_CELLS_V8_MULTI_CANDIDATE = "gemma4-e2b-temp08-clue-cells-v8-multi-candidate-n3"
// Session 13.2 / Probe 6b — N=5 model-floor probe restricted to the three MISSED
// cells from Probe 6 (Jerusalem-j1 WATCHER, London-j2 FORAGER, London-j2 WATCHER).
// Tests whether the cells are sampler-floor (5 rolls reach the anchor) or
// genuine model-floor (no roll reaches it). Same v8 prompts.
const val PROMPT_STRATEGY_CLUE_CELLS_V8_MULTI_CANDIDATE_N5_FLOOR = "gemma4-e2b-temp08-clue-cells-v8-multi-candidate-n5-floor-probe"
