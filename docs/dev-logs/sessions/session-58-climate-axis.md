# Session 58 — Climate/weather as a data axis (opener-integration) + agentic-retrieval parked

**Date:** 2026-07-15. **Branch:** `end-to-end-spike`. **Focus:** build + validate the climate/weather
data axis (probed S57, [[project-climate-weather-axis]]) as **opener-integration** — feed the real
Wikivoyage "Climate" prose so Pip's weather sensory is grounded, not generic-confabulated. Then a
reframing discussion (model-driven retrieval) parked into the planning docs.

## What shipped (bench)

Wired the Climate prose into the opener, opener-only lane (no clue lane — double-feeding opener + clue
would recreate the S57 TRANSIT copy-bleed).

- `WikivoyageFetcher.fetchItineraryContext` — extract the Climate section (`CLIMATE_CAP = 800`),
  `.ifBlank { null }` gates it out when absent; new `climate=✓/—` fetch log.
- `ItineraryContext` gains `climate: String?`; `buildItineraryUserMessage` gains a **"What the weather
  is like here:"** block + the steer *"Let the weather be something you actually felt today — work it
  into a stop, don't recite it."*
- **The fetch bug that mattered:** Climate is a **level-3 `===Climate===` subsection under
  `== Understand ==`**, not a level-2 section like "Get around" — so the existing level-2
  `extractSection` missed it entirely (first two device batches showed `climate=—` for *all* anchors,
  incl. Sendai/Mexico City which plainly have climate prose). Fix: **`extractSubsection`** (matches
  2-or-3 `=`, bounds at the next `^==` heading of any level). This is the load-bearing change.
- Tests: `ItinerarySpikeTest` — subsection extraction (prose survives, weatherbox `{{Climate|…}}` table
  stripped by existing `cleanWikitext`; a numbers-only section → null → gates out); climate channel
  present-when-fed / omitted-when-null.

## The read (device batches on the E2B AVD)

**Present-rate ~5–6/10** across batches (Leavenworth, Buffalo, Palenque, Iqaluit, Nkhata Bay; then
La Macarena, Winter Park, Montserrat, Košice, Buffalo, El Hierro) — the rest gate out cleanly, no crash.
Matches the S57 ~4/6 expectation.

**E2B USES it, and reads *felt* not recited (~5/5, then 6/6).** Standout Palenque: fed *"hot, 26°C, high
humidity, torrential downpours"* → *"mist sticking to my skin… humidity thick as soup, pavement sticky."*
vs the baseline (batch-1, no climate): Sendai's generic *"a raw guitar riff that vibrated in the air."*
The confabulation gap closed.

**Leak held on the PROMPT ALONE (single attempt, no picker fallback).** The severe case — Iqaluit's fed
prose named "Iqaluit" ~4× plus a `thumb|Road to Nowhere, Iqaluit` File-caption — produced an opener that
echoed **none** of it. This **validated NOT code-stripping the data** (see below).

## Two decisions (user steers)

1. **Don't strip the data; let prompts/model do the leak work.** Mid-session I started adding a File-embed
   strip + place-name redaction (the Climate prose often opens "[Town] has an oceanic climate…", against
   the plan's "never names the town" premise). User: *"let the prompts / model do the load-bearing work
   rather than manually stripping the data."* **Reverted both**; kept only the structural subsection fix
   (locating `===Climate===` = retrieval, not filtering). The batch then proved the guard holds anyway.
   → memory [[feedback-ai-driven-choices]] (S58 leak addendum).
2. **Climate doubles as a VARIETY lever** (user's framing) — feeding real weather alternatives pulls E2B
   off its generic sensory reflexes, same mechanism as appetite rotation ([[project-persona-voice-only]],
   [[project-1b-reflex-pool]]). Not just weather grounding; more true material to reach for.

## The "weather needn't lead" nudge — partial win

3/5 batch-3 openers opened on an identical *"[weather] hit me as I walked toward [stop]"* frame. Added
*"It needn't open the day; let it surface at whichever stop it mattered most."* Re-batch: the **rigid
frame broke** (phrasings now varied — *"heat was thick today"*, *"fog rolled in thick over the northern
part"*; Košice leads with the stop, weather second), but weather still gravitates to the opening slot
(~5/6). Soft lever on a small model — acceptable (one opener per game); not pushed further.

## Accepted risk (not a bug)

Two openers named the anchor via **venue names** ("Montserrat Volcano Observatory", "Isla de El Hierro").
**Known, accepted** — orthogonal to climate (same class as "Shea's Buffalo Theatre"), and the **map-pin
mechanic declaws it**: the player must still *locate* the place to pin it; knowing the name ≠ knowing
where. → memory [[feedback-answer-leak-definition]] (map-pin nuance).

## Parked (planning docs) — model-driven / agentic retrieval

User raised a reframe: instead of stuffing the prompt, hold the fetched data and let the model *fetch by
category when it wants* (agentic retrieval). Parked whole into
[`agentic-retrieval-pcc.md`](../../plans/agentic-retrieval-pcc.md), cross-linked from
[`track-b-clean-build.md`](../../plans/track-b-clean-build.md) + CLAUDE.md's parked list. Verdict:
- **Leak fork:** viable *only* if the model queries abstractly ("weather *here*") and our code resolves
  "here" → hidden anchor; if the model knows the place name to query, leak risk explodes → reject.
- **More context? No** (same Wikivoyage well, re-timed). **More freedom? Only via a leaner prompt →
  less menu-walking** — and that's testable **for free** by feeding less; no fetch layer needed.
- **The "extra held-data + fetch layer" on E2B: not worth it.** It bets on E2B's weakest axis
  (judgement/tool-calls, [[e2b-voice-not-referee]]) + costs an inference per fetch; and the model
  *already self-selects* inside the stuffed blob (picks 4–6 stops, drops the rest). It's a **PCC-tier**
  capability behind the `PlaceNarrator` seam, not an E2B-now one.

## State / next

Climate axis **done** (opener lane, a win). Sequencing unchanged: **next = the map-pin + Haversine +
end-to-end playtest session** ([`bench-spike-game-loop-playtest`](../../plans/bench-spike-game-loop-playtest.md)
"Part A"), then the planning session, then Track-B.
