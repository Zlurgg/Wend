# Map camera parity — apps vs the web page

> **Raised at S146's play-test (user):** *"on the apps when we pin we get a zoom to the pin — lets do a check for
> and compare behavior between the two. make no changes in this session plan for the next session to do this."*
> **For the next session.** S146 read the code only; nothing was changed.

## 0 · What the code says (S146 read, not yet looked at on screen)

Every camera move on each front-end, found by searching for the camera calls (`animateCamera*`, `setVisibleCoordinateBounds`/`setCenter`,
`fitBounds`/`flyTo`):

| moment | Android (`MapGuessSurface.kt`) | iOS (`GuessMapView.swift`) | web (`game.js`) |
|---|---|---|---|
| start | world, zoom 0.4 constant | world, zoom computed from width | world, zoom 0.6 |
| **tap to place a pin** | **no camera move found** | **no camera move found** | no camera move |
| rung established (S95/S96) | fit the unit's box, 24 dp pad; pan-only if no box | same | `frameRung()` fits the last `frame`, sheet padding, 800 ms |
| **pin refused** (S106 `refitToken`) | **re-fits the established unit** | **re-fits** (`pinRefusals`) | **no move**: says the refusal, button reads *Move the pin* |
| reveal, guess + answer | `revealBounds` box, 24 dp pad | same | same box, sheet padding, `maxZoom: 12` |
| reveal, no pair | answer at zoom 3 | answer at zoom 3 | answer at zoom **11** (with a pin) / **9** (none) |

**What "zoom to the pin" means is not identified.** No app zooms on a plain tap, according to the code. The candidates
are the S106 refit on a refused pin (a real difference, since the page never got it), the rung fit after a correct
country guess (the page has it), or something the code search missed. **Chase the symptom, not this theory** (S115).

## 1 · The session

1. **The user plays one game on the app** (iOS sim via `WEND_SIM`, or Android) **and one on the page**, and names the moment
   the camera moves. The user drives ([[feedback-harness-driving]]). I record their words.
2. **Look at each moment on screen on both** (S126): same game, same pins, screenshots before and after. The page has
   `tools/drive_page.mjs`; the app shots are the user's or the sim's.
3. **Fill in the table above from the screenshots** and mark each row *same*, *different on purpose* or *port defect*.
   **A native front-end is not a 1:1 port** (S114), so a difference is a defect only if the app's reason applies to
   the page. Read the source comments for the REASON (S111→S115): S106's reason (*"a player who has panned away and
   been told 'that's outside Iowa' is answered"*) applies to the page as written.
4. **Decide with the user**, then build. A port follows the S114 rule: share the meaning, keep the presentation the page's.
   Check the reveal's no-pair zoom (3 on the apps vs 9/11 on the page) for the same reason: one of them was tuned
   against a viewport (a constant is a rail too, S112/S115).

**Exit:** the table filled in from screenshots, the user's call on each difference, and any port built and looked at.

## 2 · Sequencing

S146's kickoff put the **first batch at S147**. This plan is small (one table, probably one port). Fit it in before
the batch, or give it its own session; **the user's call.**
