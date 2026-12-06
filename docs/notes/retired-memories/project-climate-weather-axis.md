---
name: project-climate-weather-axis
description: "Climate data axis — BUILT + validated S58: Wikivoyage Climate prose fed into the opener, grounds weather + doubles as a variety lever, leak-held on the prompt alone"
metadata: 
  node_type: memory
  type: project
  originSessionId: 17ede33f-f3e9-4597-9833-a16c5460fd59
---

> **⚠️ STALE — checked S82.** This memory records: *feed Wikivoyage Climate prose into the opener*. **What is true now:** **Climate prose was DELETED from the message in S81** and replaced by real live weather on the anchor's own coordinates ([[project-live-facts-lever]]). Feeding both is a contradiction 1-bit cannot arbitrate — climate is an average, and it produced August snow at Igls. The fetch/extraction lesson (Climate is a level-3 `===Climate===` subsection) still holds if it is ever wanted again.


Probed S57 (2026-07-14). Of the user's three candidate new axes, **weather/climate is the one worth
building** — real source + strong clue value, unlike famous-people (dead, [[project-famous-people-events-probe]])
and nature (marginal — already in the See channel + the postcard image).

- **Source:** Wikivoyage **"Climate" section** prose, ~4/6 hit rate on the probe (gates out where absent,
  like LINGUIST/TRANSIT). Prose is gold (Galway "wet and windy… one of the windiest cities"; Quito "on the
  equator, no seasonal variation, altitude cools it"; Trondheim "oceanic, Gulf Stream"). Some are a
  weatherbox/climate-chart TABLE (Reykjavík — just numbers) → parse prose, strip the template.
- **Strong axis:** orthogonal locator, LOW leak risk (narrows to latitude/region, never names the town),
  conceit-safe (Pip *feels* the weather).

**BUILT + validated S58 (2026-07-15) — OPENER lane, a WIN.** Wired into `buildItineraryUserMessage` (opener-only, no clue lane). Device batch (E2B AVD): 5/10 carried climate (rest gate out cleanly), and **5/5 USED it, felt not recited** — Palenque threaded "26°C + high humidity" through the day as "mist sticking to skin… humidity thick as soup, pavement sticky" (vs the baseline generic "guitar riff vibrated in the air"). Fetch fix that mattered: Climate is a **level-3 `===Climate===` subsection under `== Understand ==`**, not a level-2 section like Get around → needed `extractSubsection` (matches 2-or-3 `=`, bounds at next `^==`); the level-2 `extractSection` missed it entirely (first batch showed climate=— for all).

**Two findings:**
1. **Leak held on the PROMPT ALONE** — even Iqaluit, whose fed prose named "Iqaluit" ~4× + a `thumb|Road to Nowhere, Iqaluit` File-caption, produced an opener that echoed NONE of it (single attempt, no picker fallback). This **validated NOT code-stripping the data** — the plan's "climate never names the town" premise was wrong (prose often opens "[Town] has an oceanic climate…"), but the "never name the town/country" guard handles it. See [[feedback-ai-driven-choices]] (S58 leak addendum).
2. **Climate doubles as a VARIETY lever** (user's insight) — feeding real weather alternatives pulls E2B off its generic sensory reflexes, same mechanism as appetite rotation ([[project-persona-voice-only]]). It's not just weather grounding; it's more true material to reach for.

Prompt tweak added S58: "the weather needn't open the day; let it surface at whichever stop it mattered most" — heads off an opening-line tic (3/5 opened "[weather] hit me as I walked toward [first stop]"). Not yet re-measured.

**Plan (done):** [`climate-weather-axis`](../../plans/climate-weather-axis.md).

**Why / How to apply:** the user leans **integrate into the OPENER** ("let the model have it and see if it
improves the opener") — grounds Pip's currently generic/confabulated weather sensory. A clue lens is the
alternative. **Load-bearing warning:** do NOT feed the same climate to BOTH opener and a clue — that
recreates the S57 opener→clue copy-bleed that killed TRANSIT (the clue lifts the opener's line). Pick one
lane. Data-fired only ([[project-clue-gate-principle]]) — hand the fetched prose, never recall.

## Detail carried in the index (moved here S82)

BUILT+validated S58: Wikivoyage Climate prose fed into the opener (5/10 present, 5/5 used it felt-not-recited). Fetch fix: it's a level-3 ===Climate=== subsection (needed extractSubsection). Leak held on the prompt alone → validated NOT code-stripping the data; doubles as a variety lever.
