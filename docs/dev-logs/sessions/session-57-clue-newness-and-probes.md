# Session 57 — clue newness (dedup + opener-drop + TRANSIT dropped), image-as-clue + 403 fix, data probes

**Branch:** `end-to-end-spike`. The bench spike (plan: [`bench-spike-game-loop-playtest`](../../plans/bench-spike-game-loop-playtest.md))
ran deeper than planned on the clue work, so **Part A (map-pin + Haversine + end-to-end playtest) was split
into its own session** (after the climate session). What landed this session:

## Part B — LINGUIST opener-sign grounding → FINDING, reverted

Tried the S56-parked lever: feed LINGUIST the real fetched listing names as candidate sign strings so it
renders a *seen* sign instead of confabulating a greeting. Built, device-batched (10 places), read, **reverted**.
- **The wall is translation-in-data (user's hypothesis confirmed).** The grounding mechanically worked (0/4
  greetings, was 4/6) but the fetched en.wikivoyage listing names are **romanized/English for exactly the
  non-Latin places where script is the clue** → HK "Gloucester Road meant that road", Ko Tao "Roctopus Dive"
  (English pun, not Thai), Trondheim leaked the town. Only the Latin-script-language case worked (Valle de
  Guadalupe "Viñedos = vineyards").
- **Probe:** native script is **absent from the fetched data entirely** — not in `name`, not in `alt` (Ko Tao:
  8 Thai chars in 67k, all in the forbidden place-name gloss). So "prefer `alt`" is dead. **P282 "writing
  system"** IS data-reachable (Spanish/Norwegian→Latin, Thai→Thai, Mandarin→Han) → a Latin-vs-not gate.
- **Finding ([[project-linguist-signs-data-not-prompt]]):** a reliable foreign-script LINGUIST sign is a
  **Track-B data-acquisition item** (native-script source gated on P282=Latin), not a prompt. Reverted to the
  S56 baseline (a greeting signals the language; beats a confabulated non-sign).

## Part C — image as a click-to-reveal clue (BUILD) + the 403 image bug + email scrub

- **Image-as-clue:** the Commons postcard was pulled out of the always-on ASKING view; it's now unlocked by a
  tap that **costs a clue** (`GameState.imageRevealed`, `GameSession.revealImage`, counted in the reveal
  tally), still shown at REVEAL.
- **Images never actually displayed on-device** — a silent **HTTP 403** from upload.wikimedia.org: Coil's
  default OkHttp User-Agent is blocked (Wikimedia bans generic UAs; the data layer already sets a descriptive
  UA). Fixed with a `SingletonImageLoader.Factory` in `WendApplication` that gives Coil a UA-setting OkHttp
  client. First visual eyeball of the postcards: they render well, generally good region-clues; **new caveat**
  — the image channel can leak via legible signage (Baltimore's boat lettering "BALTIMORE").
- **Scrubbed the private contact email** from all four User-Agent strings (image loader, `WikivoyageFetcher`
  ×2, `OverpassClient`, `WikipediaClient`) → `Wend/0.1 (bench; on-device AI research)`. A descriptive UA is
  what clears the 403; Wikimedia only *recommends* a contact. (Email persists in past git commits + the git
  author identity — not rewritten.)

## Clue newness — the session's real focus (LOCKED IN)

**Problem** (S57 opener-vs-clue read): clues echoed the opener — 4 near-verbatim copies (HK FORAGER "Nic et
Pic", Innes TRANSIT + ARCHITECT, Provo TRANSIT). **User's principle (load-bearing):** the named
activities/places ARE the location clue; E2B only adds *flavour*, and it isn't strong enough to make new
info out of the *same* thing — so a clue reusing an opener item is worthless → **new named thing or SKIP.**

**The build (validated over 3 device batches):**
1. **Hard-dedup the clue channels against what the opener actually NAMED** (`GameSession.namedInOpener` vs the
   opener text — normalises accents + `&`→`and` + a conservative all-tokens subset so "Compañ**i**a"/"Compañ**í**a"
   and "Crane **&**/**and** Company" match). Drops any listing the opener named; an emptied channel makes the
   lens SKIP (no more `ifEmpty { opener.reserveMenu }` fallback that restated the opener's own stops).
   **Reverses the S52 "buildings NOT deduped" choice** — re-naming an opener building adds no new location info.
2. **DROPPED TRANSIT from the rotation** (`CLUE_LENSES` → FORAGER/ARCHITECT/LINGUIST). It copied the opener's
   movement line 7/9 with 0 clean-new; the prompt nudge did nothing; its material (Get-around) is also handed
   to the opener, and transit mode is a weak location signal (S30/S56). The user's call: the model can't make
   new info of it. (The `ClueLens.TRANSIT` entry + GET_AROUND grounding stay defined; opener still uses the
   section for flavour.)
3. **Removed the opener text from FORAGER/ARCHITECT prompts** (kept only for LINGUIST, its sign source). The
   read proved the residual bleeds were the model **copying the opener text even when fresh deduped material
   was right there** (Gaspé fed "Café de l'Anse…" but wrote "Nic et Pic"; Dalton fed "Cranesville Historic
   District" but wrote "Crane and Company"). Removing the opener forces narration from the fresh listing.
   **The S55 opener-drop fear (voice flattens to guidebook) did NOT materialise** under the new conditions
   (dedup + listing descriptions + the CLUE_VOICE regurgitation lever) — the opposite result; voice held.
4. **Opener no longer names the language** (leak fix): it wrote "labels in Hungarian script". Now handed the
   language for context but told "show the real words on the signs, but never write the name of the language",
   + "language" added to the never-write list. Confirmed: Göttingen (German) never says German; Putrajaya
   writes "a sign in the local script that read 'Taman Putra Perdana'".

**Result:** FORAGER/ARCHITECT ~9–10/10 name a fresh listing, zero opener-copies, voice intact (rich, specific:
"All Saints, Margaret Street. Gothic Revival, built 1859 by William Butterfield"; "Faber-Castell HQ… a big
pencil, a Castell 9000"). LINGUIST at its S56 baseline (greetings + skips; residual town-leak "Bienvenidos a
Mazatlán" + greeting-confab are the known baseline).

**KEY FINDING (methodology milestone):** with the pipeline clean, **the residual floor is now the E2B
armature, not pipeline/prompt defects** — the user's read: "the floor is clearly the model armature rather
than obvious mistakes." The remaining slips are base-capacity (FORAGER stapling two details "a pint… the
burger"; ARCHITECT's grey-stone fallback "a big stone structure" at thin-material places — S30/S31/S54 floor).
Further gains need a bigger model, not more prompt. **Locked in as-is.**

## Side-probes (feed the planning session)
- **Famous people / events** ([[project-famous-people-events-probe]]) — DON'T build a Wikidata lens. P19
  "born here" is wrong-signal (the famous usually weren't *born* there) + leak-or-obscure + district-mismatched
  + heavy SPARQL; P793 events empty. The good version (statues via the buildings channel, festivals via
  Wikivoyage) is already fetched.
- **Weather / climate** ([[project-climate-weather-axis]], plan [`climate-weather-axis`](../../plans/climate-weather-axis.md))
  — the promising new axis. Wikivoyage "Climate" prose ~4/6, strong+conceit-safe+low-leak. **Its own session
  next** (user leans OPENER-integration; don't double-feed opener+clue or it recreates the TRANSIT bleed).

## Plan / sequencing adjustment
Part A moved out of this spike into its own session. **New sequencing:** S57 spike (done) → **climate session**
→ **map-pin + Haversine + end-to-end playtest session** → planning session → Track-B build. The bench guess is
still plain text-match (`game/GuessMatching.kt`); the map-pin mechanic is built + playtested in that dedicated
session, not here.

## Files touched
`game/GameSession.kt` (namedInOpener dedup, enrichForClues, revealImage), `game/GameState.kt` (imageRevealed),
`game/GameScreen.kt` (image gate + framed/error postcard), `harness/Prompts.kt` (LINGUIST revert, TRANSIT
dropped from CLUE_LENSES, opener-only-for-LINGUIST, opener language-name guard), `WendApplication.kt` (Coil UA
ImageLoader), UA scrub in `WikivoyageFetcher.kt`/`OverpassClient.kt`/`twentyq/WikipediaClient.kt`. Plans:
`bench-spike-game-loop-playtest.md` (Part A moved, findings), new `climate-weather-axis.md`.
