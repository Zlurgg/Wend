# Climate / weather as a data axis — next session (after the S57 spike, before planning/Track-B)

> **DONE S58 (2026-07-15).** Built as OPENER-integration (the user's lean). Real Wikivoyage "Climate"
> prose fed into `buildItineraryUserMessage`; fetch fix = `extractSubsection` (Climate is a level-3
> `===Climate===` subsection, not level-2). Validated over device batches: present ~5–6/10 (gates out
> cleanly), E2B USES it felt-not-recited, leak held on the prompt alone (→ NOT code-stripping the data).
> See [`session-58`](../dev-logs/sessions/session-58-climate-axis.md) + [[project-climate-weather-axis]].
> Kept below as the original plan for reference.

> **Planned S57 (2026-07-14).** Sequencing (user's call): finish the S57 bench spike (clue-newness lock-in)
> → **this climate session** → **map-pin + Haversine + end-to-end playtest session** (Part A, moved out of
> S57 — [`bench-spike-game-loop-playtest`](bench-spike-game-loop-playtest.md)) → planning session → Track-B
> build. A small, self-contained spike, same shape as the S57 clue work.

## Why (probed S57, the data is real)

Unlike famous-people (dead — [[project-famous-people-events-probe]]) and nature (marginal — already in the
See channel + the postcard image), **weather/climate has a real, fetchable source and strong clue value:**
- **Source:** the Wikivoyage **"Climate" section** — prose, ~**4/6** on the S57 probe (bigger/notable places
  have it; small places like Ko Tao/Erice don't → gates out gracefully, same as LINGUIST/TRANSIT).
- **The prose is gold** (conceit-safe, feel-it, strong locator, LOW leak risk — narrows to latitude/region,
  never names the town):
  - Galway: *"'Summer is my favourite week of the year' is a common joke… wet and windy and cold, pretty
    much year round… one of the windiest cities…"*
  - Quito: *"Located on the equator, almost no variation in daily temperatures year-round. The altitude
    makes it cooler…"*
  - Trondheim: *"Comparable to Scotland, oceanic, warmed by the Gulf Stream…"*
- **Caveat:** some Climate sections are a **weatherbox / climate-chart TABLE** (Reykjavík — just numbers,
  less narratable than prose). Parse the prose; skip/strip the template.

## The decision for that session — OPENER vs CLUE (user leans OPENER)

**User's lean (recorded): integrate into the OPENER** — "let the model have it and see if it can use it to
improve the opener." I.e. feed the Climate prose into `buildItineraryUserMessage` so Pip's weather sensory
is **real/grounded** instead of the current generic-confabulated sensory ("air thin and cold" at Pichincha,
"damp chill" Vancouver). The alternative — a dedicated **clue lens** (weather earned as a clue) — stays on
the table; decide on the read.

**Load-bearing design warning (from what killed TRANSIT this session):** do NOT feed the same climate to
BOTH the opener and a clue lens — that recreates the exact opener→clue copy-bleed the S57 spike just fixed
(the clue lifts the opener's line). Pick ONE lane. If it goes in the opener, there is no separate weather
clue; if it becomes a clue, keep it OUT of the opener.

## Build notes
- Data-fired, narrate-from-retrieval only — hand the fetched Climate prose, NEVER "what's the climate here?"
  from recall ([[project-clue-gate-principle]]; the TRANSIT/LINGUIST confabulation lesson).
- Fetch: add a `Climate`-section extract to `WikivoyageFetcher.fetchItineraryContext` (same `extractSection`
  path as `getAround`); strip weatherbox/climate-chart templates to prose; null when absent → the opener
  just doesn't get a weather line (or the clue gates out).
- Measure-first (#23): one lever → device batch → human read (does the opener read more grounded/place-true?
  does E2B USE the climate, or ignore/confabulate it like it did the getAround section?).

## Read-first
- [`bench-spike-game-loop-playtest`](bench-spike-game-loop-playtest.md) — the S57 spike this follows; the
  clue-newness findings (dedup + opener-drop for FORAGER/ARCHITECT + TRANSIT dropped) + why TRANSIT failed
  (the partition lesson above).
- CLAUDE.md small-model prompt patterns + the conceit ("Pip really goes"; weather is something Pip *feels*).
