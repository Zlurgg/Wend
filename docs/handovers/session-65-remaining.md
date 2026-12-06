# S65 handover — S66 = full prompt review + drop TOWN_REVEAL + test the restructure

**Next session bundles three things that land together (they all touch the same prompts): a FULL prompt
review, dropping the town-reveal, and the first real playtest of the S65 clue restructure. Then plan →
Track-B.**

## State at S65 close
Built on top of S64. Compiles, **278 tests green**. What's live but **barely playtested** (~3 games —
Nuremberg + 2 US):
- **Clue restructure:** clues gated post-win (`askForClue` needs `countryWon`); country phase = opener
  alone; pre-win leak rails lifted from `CLUE_VOICE` + FORAGER/ARCHITECT/LINGUIST → freed post-win
  town-narrowers, asked via "Ask Pip".
- **De-friended prompts:** invented-recipient "friend"/"the user" stripped from `GUESS_VERDICT` /
  `GUESS_ITINERARY` / `CLUE_VOICE` / `GUESS_OPENER_STANCE` / `TOWN_REVEAL` + the user-messages (reworded
  to keep tuned behavior).
- **`TOWN_REVEAL` (#3)** built but slated to DROP (see below).
- **Giant "right country, wrong state"** message fix — done + verified building.

Full detail: [`session-65`](../dev-logs/sessions/session-65-clue-restructure-defriend.md). Endgame
decisions + provenance: [`endgame-geoguessr-scoring`](../plans/endgame-geoguessr-scoring.md).

## 1. Drop TOWN_REVEAL (#3) — first, it's a clean deletion
The auto-fired town-reveal (a) hands the location the instant you win ("the game just told me where it
was") and (b) asks the model to JUDGE the most-locating place, which E2B can't do ([[e2b-voice-not-referee]]).
The restructure's freed post-win lens clues supersede it (retrieval-not-judgment, opt-in). **Remove:** the
`TOWN_REVEAL` persona + `PERSONA_VOICES` entry (`Prompts.kt`), `voiceTownReveal`, `buildTownRevealUserMessage`,
and the `if (wonNow) { … }` town-clue trigger in `commitGuess` (`GameSession.kt`). On the win the player
gets the celebration + arrow + warmth, then chooses to Ask Pip for the freed clues.

## 2. Full prompt review (the parked whole-prompt cleanup — [[feedback-prompts-instruct-not-explain]])
Rewrite the prompts to the user's four principles:
- **simple**
- **clear instructions**
- **no justifications** — directives only, no "…because that gives it away" reasoning baked into the string
- **apply the lessons learnt across the project** (persona = appetite not tone; narrate-from-retrieval not
  judge-from-recall; length-tracks-material; own-words-not-recital; no invented recipient; the leak
  posture — enemy is mush not names; small-model reflex-pool suppression).
Scope = the opener + all clue lenses + `CLUE_VOICE` + the verdict/win messages.
**A/B method:** the **BASELINE = the committed S65 prompts (commit `1780c7e`)** — but only ~3 live games
were played this session, NOT a full batch. So at S66 **start, before rewriting, run a baseline device
batch on this commit** (the `runBatch` dev tool, ~10 places, seed the same list), then rewrite and run the
**same** places. **Read the two batches as a whole** ([[feedback-good-clue-not-no-defects]]) — does the
opener still reach the country, do clues still name-in-own-words, does voice hold — not a line-by-line diff.

## 3. Test the restructure (unread — do it in the same playtest)
- **Is the opener alone enough to reach the country/region?** (The load-bearing question — the country
  phase is now opener + km only, no clues.)
- Do the **freed post-win lens clues** actually narrow the town (name the landmark/dish), and does asking
  for them feel like a hunt (vs the old auto-handover)?
- Giant **"right country, wrong state"** message reads right; small countries unregressed; km on the
  first-3 misses (#2) still helps.

## Parked (recorded this session, not for S66)
- **Country-weighting the anchor pick** — measured **~30% of games are USA** (uniform pick over
  US-heavy en.wikivoyage Guide/Star categories). Weight the pick down by country. Track-B/data-layer —
  [`android-showcase-poc`](../plans/android-showcase-poc.md) parked-idea section.

## Then
Planning session → Track-B clean build ([`track-b-clean-build`](../plans/track-b-clean-build.md)) — inherit
the endgame + restructure DECISIONS (country/state-win, opener-carries-country, freed-post-win-clues,
geometry-referees) and fold in country-weighting; not this bench code.
