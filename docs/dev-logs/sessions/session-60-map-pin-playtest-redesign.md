# Session 60 — Map-pin playtest → the finding is a screen redesign

**Date:** 2026-07-16
**Branch:** `end-to-end-spike`
**Type:** testing/debug playtest → design decision (no code changed; two plan docs written).

## Goal

Run the end-to-end playtest of the S59-built map-pin guess mechanic (built but never played on-device)
and work the kinks — per `docs/plans/bench-spike-game-loop-playtest.md` "Part A". User drives the
emulator; I prep/monitor/analyse ([[feedback-harness-driving]]).

## What happened

Played a few real games. **The mechanic works** — contrary to the #1 feared kink (Vulkan-on-emulator
render), the map tile-renders, pins drop, and the Haversine distance-band verdict scores. So the core is
sound. But the *screen* around it doesn't hold together, and the playtest turned into a design
conversation. Net outcome: **no code changed this session; the finding is that the ASKING screen needs a
redesign**, captured as a plan for a dedicated next session ([[feedback-session-separation]]).

## Findings (the kinks, and what they really mean)

1. **The ASKING screen is one flat scroll container.** `GameScreen.kt:64-69` — everything (postcard
   image, opener, map, clue list, buttons) is stacked in a single `Column` with
   `.verticalScroll(rememberScrollState())`. User's read: "a bit of a mess of different things." It reads
   as a form, not a game.

2. **The map can't be operated — same root cause as #1.** Because `GuessMap` lives *inside* the parent
   scroll, vertical drags belong to the scroll, not the map. So only taps reach it: double-tap zooms
   *in*, and there is **no way to zoom out** (pan and pinch are eaten by the scroll). This is why "some
   gestures interfere (scrolling the screen rather than the map)." **Pulling the map out of the scroll is
   the fix** — the gesture bug and the layout mess are the same problem.
   - Emulator caveat noted: even with gestures freed, pinch on the emulator needs ⌥/Cmd-drag (two-finger
     sim), unreliable → **`+/-` zoom buttons** are the robust answer (drive `rememberCameraState`, no
     gesture dependency).

3. **The guess verdict text is fully hardcoded** — 6 canned `DistanceBand.verdict` strings in
   `GuessScoring.kt` keyed purely on Haversine km (BULLSEYE ≤25km → FROZEN >4000km), plus `~N km away`
   interpolated. No "if user from X" logic, no model. This is correct by design — geometry referees, the
   model never does ([[e2b-voice-not-referee]]) — the question is only tone/wording, and whether the E2B
   voice later *dresses* the flat verdict.

4. **"Your closest guess" is mislabelled** — `GameScreen.kt:397` reads `state.guessResult`, which
   `submitPinGuess` (`GameSession.kt:231`) overwrites on every submit. So it shows the *last* guess, not
   the closest of the round. Fix in the redesign: track the min-distance guess, or relabel "last guess."

5. **One image per place** — `WikivoyageFetcher.leadImage` uses `prop=pageimages` (single curated lead,
   deliberately skips the `prop=images` map/banner junk). So the postcard is one fixed asset — which
   suits a reserve-its-space, blur-in-place, click-to-reveal treatment (no load wait, no layout jump).

## Decision — redesign the ASKING screen (user's vision)

Rather than patch the gestures, redesign the screen into **one engaging surface: a conversation with Pip
over a map.**
- **Split screen:** map = top half (non-scrolling, owns its gestures, `+/-` zoom buttons; landscape =
  side half-screen). Chat thread = bottom half (the scrollable part).
- **One chat thread** interleaving opener bubbles, clue bubbles, and guess-responses — tap map → drop
  pin → Pip replies in a bubble. "Opener 1 → response to your guess → clue 2" as a running conversation,
  so it feels like Pip is really talking to you.
- **Image always present but blurred, click-to-reveal** — loaded up-front so it reserves its space (no
  wait, no jump) and reads obviously as an unlockable clue; still costs a clue (S57 economy kept).

Written up as `docs/plans/game-screen-redesign.md` with the open design decisions to resolve *before*
coding (km-vs-band in the live thread, where the ask-clue/give-up buttons sit, exact split ratio +
landscape, whether reveal keeps the split). Design-first: agree the layout, then build, then resume the
coherence playtest on the new surface.

## Housekeeping

- `docs/plans/game-screen-redesign.md` — new (the redesign brief; next session's active-work).
- `docs/plans/bench-spike-game-loop-playtest.md` "Part A" — its map-pin/playtest job is now done; the
  redesign supersedes the flat-screen it assumed.
- CLAUDE.md — Current state → S60; next-session brief re-pointed to the redesign; `@`-import swapped to
  `game-screen-redesign.md`, bench-spike un-`@`'d (context-diet convention).

## Next

**Game-screen redesign session (S61)** — resolve the open design decisions, build the chat-thread + fixed
map split + blur-reveal image + zoom buttons, then resume the ~5–8-game coherence playtest on the new
surface. Then the Track-B planning session, then the Track-B build.
