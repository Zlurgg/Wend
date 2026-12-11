# S187 kickoff: take the MapKit lessons to open data, and off the wiki (branch `agentic-day`)

> **Re-scoped by the user in S187's opening, before any build.** The four-arm split (A MapKit / B no planner / C tight wiki / main) is
> dropped: it refines a question on the wiki's home ground, where agentic has not beaten main on stories (S184: about as good, readers leaned
> main; S186: won on wrong town, but the user's partial read went to main 3 of 4). **The branch question is unchanged: does the agentic,
> travel-researched day earn its place and make better games than the wiki alone?** Its likeliest place is where the wiki cannot go, so this
> session tests it there. **The user decides any merge.**

## What S186 taught that carries without MapKit

1. **A bounded list kills wrong town.** The planner has no sense of distance (S184); give it a list inside a tight radius, not an open search.
2. **The harness fetches the detail, not the model** (S185 lost 5 of 12 to the window when the model looked things up).
3. **Wikipedia joined by coordinates was clean; every defect came through the web fallback** (S186).
4. **The planner mostly picked from the top** (28 of 36 stops `see1`/`see2`/`eat1`), so test position against the planner, not assume either.

MapKit stays as the iOS arm's play-time candidate (verdict §e.6) and the S186 reference. **Nothing from it is used here.**

## The question

**On any pin on land, can an open-data agentic day make a good game, and where it can be paired with main, is it better than the wiki?**

## The arm: `agentic-open` (built OFF, 0 credits)

- **List (open data only):** main's own near-pins, Wikidata's per-category query ranked by sitelinks with an enwiki article required
  (`NearPin.kt`, so fame and detail come together), cut to the tight radius; plus **food from OSM** via `OverpassClient` (named `amenity`
  restaurant/café/pub etc.). **OSM food has no fame order**, so the food slot is where a planner could earn its call.
- **Pick:** two variants from one factory (S111), identical but for the picker: **`-planner`** (S186's pass 1, no tools) and **`-position`**
  (code: two sights from the top of the ranked list + one food stop by a pre-registered rule).
- **Detail:** Wikipedia only (the near-pin's own article), **no web**; a stop with no article is fed by name.
- **Writer:** main's pass 2, unchanged, fed as the agentic arm feeds its stops. Clues: the game's own.
- **`where()`** and the forecast as the agentic arm has them.

## Decide before the build (each one goes in the pre-registration)

1. **The answer on a free pin.** S181's townless pin planned the region's centre 150–250 km out. Proposed: reverse-geocode the pin to its
   **nearest settlement**, centre the list on it, and make that settlement the answer; no settlement within a set distance ⇒ the pin is
   **rejected and counted** (that is coverage data, not a failure to hide).
2. **The radius.** S186 used 5 km; near-pins run at 15 km (`NEAR_PIN_RADIUS_KM`). Pick one for the list and say why (the veto: a stop far
   enough that pinning it misses the answer).
3. **The food rule for `-position`** (OSM has no ranking): e.g. nearest named place, or first with a `cuisine` tag. Written down before the draw.
4. **The population band.** `draw_land_pins.py`'s band reads Nominatim's admin keys and was wrong 2 of 4 by eye (S181). Use the settlement's
   own OSM `place=` (city / town / village / hamlet) instead, and record it per pin.
5. **Overpass and WDQS courtesy:** n=24 pins at a few queries each is small; serial, logged, a 429 is a HARNESS FAULT (S115).

## The batch: two halves, drawn, never picked

| half | pins | arms | answers |
|---|---|---|---|
| **Paired** | n=12 fresh anchors (`draw_anchors.py`), the arm run at the article's coordinate | `-planner`, `-position`, main | **better than the wiki?** |
| **Coverage** | n=12 fresh land pins (`draw_land_pins.py`), no Wikivoyage article needed | `-planner`, `-position` | **can it make a game where the wiki cannot?** |

Pin variety (the queued item) is answered by the coverage half for free: every game is a new point.

## Pre-register (before the batch)

- **Reader rubric, story first (user, S187):** *a well-written, interesting story that gives the player a foothold to guess.* **Wrong town is
  its own veto row**, never folded into the preference: S186's reader wins on 10 and 12 were the veto, not the writing.
- **Primary, paired half:** blind preference **`-planner` vs main** (story rubric) and wrong-town vetoes per arm (≤ 1/12 on the arm).
- **Primary, coverage half:** playable rate (a game made, right town, a story the reader would play), against an absolute bar since main
  cannot run there; by population band.
- **Planner earns its call:** blind preference **`-planner` vs `-position`**, as its own pair read in each half (S184: split by the variable,
  never a set of three). The food slot's picks recorded separately.
- **Guards:** games lost; rejected pins (with reason); a figure in the opener; a food stop; list size per pin (thin story ⇐ thin data?); cost
  per game (should be 0 credits).
- **Rows:** slots picked by `-planner`; undetailed stops; opener words; settlement band; km from answer per stop.
- **Readers:** the user's, plus fresh blind subagents on **two different models** with the story rubric.
- **n=12 per half steers.**

## Build order

1. Read [`tuning-rules`](../notes/tuning-rules.md) whole before touching a feed.
2. Settle decisions 1–5 above with the user; write them into [`mapkit-arm`](mapkit-arm.md)'s successor plan doc (`agentic-open.md`).
3. Build `agentic-open` OFF with both pickers from one factory; tests for the list cut, the food rule, the settlement answer and rejection.
4. A 2-pin smoke run (one anchor, one land pin) and read it before the draw.
5. Draw, run, read.

## Not this session

The four-arm MapKit split. MapKit anywhere. Web search or Tavily. Travel times or a doable day (parked with `planner-feasibility`). Clues
from research. Opening hours. The guesser-eval (explicit request only).
