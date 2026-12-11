# `agentic-open`: the MapKit lessons on open data, off the wiki (S187)

> Decided with the user in S187's opening, before any build. Kickoff: [`session-187-kickoff`](session-187-kickoff.md). Predecessor:
> [`mapkit-arm`](mapkit-arm.md). **The branch question is unchanged:** does the agentic, travel-researched day earn its place and make
> better games than the wiki alone? This arm tests it where the wiki cannot go: any pin on land. **Built OFF; the user decides any merge.**

## The arm

| stage | what | from |
|---|---|---|
| **Answer** | the pin's nearest settlement (decision 1) | Nominatim reverse geocode |
| **Sights list** | main's near-pins (Wikidata per category, sitelinks-ranked, enwiki article required), within **5 km** of the settlement | `NearPin.kt`, radius overridden |
| **Pick sights** | two variants, one factory (S111): **`-planner`** (S186's pass 1, no tools) or **`-position`** (the top two of the ranked list) | — |
| **Sights detail** | the near-pin's own Wikipedia article; no web; none ⇒ fed by name | Wikipedia |
| **Food** | research, bounded by OSM (decision 3); **shared by both variants** | `research()` + `OverpassClient` |
| **Writer** | main's pass 2, unchanged, fed as the agentic arm feeds its stops | — |
| **Clues** | the game's own | — |

## Decisions (user, S187)

1. **The answer on a free pin is the nearest settlement**, not the raw pin. The list is centred on the settlement and the game scores against
   it. **No settlement within reach ⇒ the pin is rejected and counted** with its reason: coverage data, never hidden. (S181's townless pin
   planned the region's centre 150–250 km out.) The reach distance is set at the build and recorded beside the draw.
2. **Radius 5 km**, as S186, for the sights list and the OSM food boundary. Near-pins' own 15 km (`NEAR_PIN_RADIUS_KM`) is not borrowed:
   a constant is a rail (S112), and 5 km is the one that held wrong town at 0/12.
3. **Food by research, bounded by OSM:**
   - one research session per game, a food variant of `researchUserPrompt`: *"You're eating in {settlement} today. Find a well-loved local
     place and what to order there."* (the S172 bar: a named local place + a local dish; final wording at the build, under
     [`tuning-rules`](../notes/tuning-rules.md));
   - **the pick must match a named OSM food place** (`amenity` restaurant / café / pub / fast_food / bakery etc.) inside 5 km, joined on a
     shared name word as S186 joined Wikipedia; **no match ⇒ rejected and counted** (the Bnei Brak case);
   - **fallback:** the nearest named OSM food place, fed by name, counted;
   - **shared by `-planner` and `-position`**, so the pair read isolates the sights picker. The cost: the planner's food choice is not tested.
   - Notes through the existing debris filter. **Known gap, a row not a fix:** the filter has no street-address case (S186 Penticton).
4. **Population band = the settlement's own OSM `place=`** (city / town / village / hamlet), recorded per pin. Not `draw_land_pins.py`'s
   band, which reads admin keys (wrong 2 of 4, S181).
5. **Courtesy and cost:** every request serial; Nominatim at 1.1 s; one Overpass query per pin; Wikidata as main runs it (its categories in
   parallel, per pin). A 429 is a HARNESS FAULT (S115). **Tavily ceiling 120 credits** (estimate ~2–3 a session × 24 pins ≈ 50–75); **read
   the account balance before the draw** (not read at S186).

## The batch

| half | pins | arms | answers |
|---|---|---|---|
| **Paired** | n=12 fresh anchors (`draw_anchors.py`); the arm runs at the article's coordinate | `-planner`, `-position`, main | better than the wiki? |
| **Coverage** | n=12 fresh land pins (`draw_land_pins.py`) | `-planner`, `-position` | a game where the wiki cannot? |

Pin variety is answered by the coverage half: every game is a new point.

## Pre-registered reads

- **Rubric, story first (user, S187):** a well-written, interesting story that gives the player a foothold to guess. **Wrong town is its own
  veto row**, never folded into the preference.
- **Primary, paired:** blind preference `-planner` vs main; wrong-town vetoes per arm (≤ 1/12 on the arm).
- **Primary, coverage:** playable rate (a game made, the right town, a story the reader would play), against that absolute bar, by band.
- **The planner's call:** blind preference `-planner` vs `-position`, its own pair read in each half (S184: split by the variable).
- **Guards:** games lost; rejected pins and why; a figure in the opener; a food stop; list size per pin; credits per game.
- **Rows:** `-planner`'s slots; undetailed sights; food: research matched / rejected / fallback, and whether a dish was named; recited
  addresses; opener words; band; km from the answer per stop.
- **Readers:** the user, plus fresh blind subagents on two different models, story rubric.
- **n=12 per half steers.**

## Build order

1. Read [`tuning-rules`](../notes/tuning-rules.md) whole.
2. Build `agentic-open` OFF, both pickers from one factory; tests for the settlement answer and rejection, the 5 km cut, the OSM name join,
   the food fallback.
3. Smoke: one anchor + one land pin, read before the draw.
4. Read the Tavily balance; draw; run; read.
