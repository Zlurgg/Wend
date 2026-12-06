# Session 65 — Clue restructure (post-win town toolkit) + de-friend the prompts + endgame fixes

**Build session on top of S64. Playtest-driven: the finding is that the town-reveal (#3) should be
dropped, not kept. Human read is the arbiter ([[feedback-good-clue-not-no-defects]]); user drives the
device ([[feedback-harness-driving]]).**

## What shipped

### 1. Decision #3 — the post-win town clue (BUILT, then found wanting → DROP in S66)
Built `TOWN_REVEAL` (persona + `voiceTownReveal` + `buildTownRevealUserMessage` + a `commitGuess`
trigger): on the country win, auto-fire a clue naming the single most-locating place Pip visited.
Reviewed clean, 278 tests. **First playtest (Nuremberg, won Germany on g1 at 163 km) killed it:**
- It **auto-hands the location** the instant you win — "the game just told me where it was." `picked_items`
  often literally contain the town ("Nuremberg Dungeons"), so it states the town outright.
- Picking *the most recognisable/locating* place is a **judgment** task, and E2B narrates-from-retrieval
  but **can't judge** ([[e2b-voice-not-referee]], [[project-clue-gate-principle]]) — it grabs whatever's
  salient, often the leakiest.
- The **restructure (below) supersedes it** — the whole clue toolkit is now post-win, which is
  retrieval-not-judgment and a hunt you opt into. → **S66 removes `TOWN_REVEAL`.** (Recorder gap noted:
  its text was never logged — moot once dropped.)

### 2. The restructure (user, S65) — clues become the post-win town toolkit
The real fix for the S64 clue-less grind, and it makes #3 redundant:
- **Gated `askForClue` on `countryWon`** — the country phase is now the **opener alone** (+ the km nudge,
  #2). Pre-win the "Ask Pip" button reads a disabled "Clues unlock once you find the country."
- **Lifted the pre-win leak rails** from `CLUE_VOICE` + FORAGER/ARCHITECT/LINGUIST, so post-win the freed
  lens clues **name the locating place** (building/dish/town) — genuine town-narrowers, not
  never-leak country-echoes. Asked one at a time via "Ask Pip."
- The clue-path country-steer ("never write the country's name") stays — harmless post-win (country
  known) and it never blocked the city/landmark name, which is what locates.
- Updated 3 `PromptsTest` assertions from "must carry the leak rail" → regression guards that it does NOT
  creep back.
- **Barely playtested** (the one Nuremberg game ended right after the town-reveal) → S66 tests it.

### 3. De-friend the prompts (user: "drop all this your-friend stuff — Pip doesn't address the user")
The invented-recipient creep (CLAUDE.md conceit forbids "a friend back home") had spread. Stripped it from
all prompt TEXT, **rewording to preserve tuned behavior, not just deleting**:
- `GUESS_VERDICT`: "A friend back home is trying to work out…" → "A guess has just landed on a map…".
- `GUESS_ITINERARY` (opener): "telling a friend back home about your day" → "recounting your day"; the
  purpose-framing "someone who stayed home will read this…" → just "lead with what is specific to here".
- `CLUE_VOICE`: "The user is asking you…" → "You are answering…"; "the way you'd tell a friend" → "in your
  own words" (kept the anti-recital "not a line read off a page" — the S54/S55 lever).
- `GUESS_OPENER_STANCE`, `TOWN_REVEAL`, and both user-message builders — same.
- Only code comments still say "friend" (they describe the conceit, matching CLAUDE.md). **Touches the
  opener + all clues + verdict → the S66 prompt review + playtest is where this gets read as a whole.**

### 4. Giant-country fix — "right country, wrong state" (bug, done now)
Playtest (2 US games): pinning the right country / wrong state fell through to the **wrong-country** miss
("The guess is the wrong country") — telling you to *leave* a country you nailed. Added a branch: for a
giant, right country / wrong state (not a win — the win unit is the state) →
`buildRightCountryWrongRegionMessage` "✅ Right country — that's the United States! Not the right part of
it yet… Warm — ~340 km off. Find the right region." Deterministic + warmth + km; no arrow (post-win aid).
Extracted `bandWarmthWord` (shared with the nail-phase message).

### 5. Measured the anchor skew — ~30% USA
"How often do we end up in the US?" → measured over 174 games / 158 unique places: **~30% land in the
USA** (~28% after trimming Canada/Mexico border cities a bbox over-counts), by far the most
over-represented country. Cause: the pool is picked **uniformly** from en.wikivoyage's Guide/Star place
categories, which are English-and-US-heavy. Parked the fix with the existing frequency-weighting idea:
**weight the pick down by country** (Track-B/data-layer). This is *also* why the giant/state-win work
carries real weight — a giant is 30% of games. See [`android-showcase-poc`](../../plans/android-showcase-poc.md).

## Verification
- `compileDebugKotlin` clean; **278 unit tests green** (updated the 3 leak-rail assertions).
- Adversarial review of the #3 build (before the restructure) → one phase-guard NIT fixed.
- **Playtest incomplete** — ~3 games (Nuremberg + 2 US); the restructure (opener-only country phase,
  freed post-win clues) is essentially unread. The device batch this session doubles as the A/B
  **baseline** for the S66 prompt rewrite.

## Then
S66 = full prompt review (simple / clear instructions / no justifications / apply project lessons, A/B vs
this session's prompts) + **drop `TOWN_REVEAL`** + **test the restructure**. Then plan → Track-B (fold in
country-weighting). Handover: [`session-65-remaining`](../handovers/session-65-remaining.md).
