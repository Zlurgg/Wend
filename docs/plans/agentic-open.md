# `agentic-open`: the MapKit lessons on open data, off the wiki (S187)

> Decided with the user in S187's opening, before any build. Kickoff: [`session-187-kickoff`](archive/session-187-kickoff.md). Predecessor:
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

6. **A coverage pin's game is off the wiki end to end (user, S187, at the build).** The game's menu came from a Wikivoyage
   article, and a pin with none would have label-searched the settlement and fallen back to the *nearest* article by coordinates:
   another place's menu, country context and town-rung clues, unseen by a story read. So on a coverage pin:
   - **the menu is the arm's own open data**: the 5 km sights (as listings, the article intro as the description) and the nearest
     named OSM food places, under the game's menu ceiling; **Wikivoyage is never resolved**;
   - **country context from the settlement's Wikidata item** (OSM's `wikidata=` tag) through main's own resolver, so the leak rails
     get the country, language and demonyms; with no tag, the country alone from OSM (`is_in`, `admin_level=2`);
   - the clues are the game's own machinery over that menu and the game's own near-pins; **played, not read** (the reads are the story);
   - **the paired half is unchanged**: main's Wikivoyage menu, shared by all three arms, so the pair stays matched.

## The build's own calls (S187, recorded before the batch)

- **The settlement (decision 1):** the nearest OSM `place=city|town|village|hamlet` node with a `name`, within a **reach of 20 km** of
  the drawn pin, by one Overpass query per pin (the same query reads the country). None ⇒ rejected, counted. A `wend-gen
  settle-pins` step turns `draw_land_pins.py`'s points into the batch's anchor list, so the answer is fixed before any arm runs.
- **The pickers feed the same shape:** stop name + its text, **no plan line on either** (the planner's `what` is recorded, not fed),
  so `-planner` vs `-position` differs only in which stops and in what order. `-position` reads the list as fed: `see1, see2, eat`.
  The planner is S186's pass-1 line over the sights list, with the food pick as the only *"Somewhere to eat"* line.
- **Shared and frozen across the variants:** the sights list, the OSM food list and the food research are fetched by the first arm
  and replayed from `open-day.json` by the second (matched on one axis is not matched, S112); so food research runs once per pin.
- **The food join:** the first OSM food place (inside 5 km) the notes name, by a shared name word of four letters or more that is not
  a category or town word (S186's rule). Fed: the notes from the sentence naming it, debris dropped, at the listing cap.
- **Main's near-pins for the clues are unchanged** (15 km); only the arm's sights list is cut to 5 km.

## Review (fresh subagent on the diff + this doc, S187, before the smoke)

No blocker in the arm's logic (slots, the one factory, main unchanged by `?loc`, no Wikivoyage path for a coverage pin). Acted on five:
1. **The variants were not paired**: nothing copied `open-day.json` into the second variant's `--out`, so `-position` would have re-fetched
   and re-researched. **`wend-gen --pair-with <batch dir>`** now copies `itinerary-context.json` and `open-day.json`, refusing a batch whose
   `ab-anchors.json` is not `--anchors` byte for byte. The record says `replayed: true` on the second variant: checkable.
2. **A WDQS outage read as an empty town**: the near-pin fetch drops a failed category silently. Dropped categories are now recorded
   (`sights_dropped`), and all eight dropped is a HARNESS FAULT.
3. **Research had no country**: a bare *Springfield* searches the world. The food line is told *"{town}, {country}"* (both halves).
4. **Food-join false positives**: a name made only of kind words (*Pub*, *Pizza*) never joins; the country is a town word; the join reads
   the notes after the debris goes, so a name only in a dropped address sentence cannot join.
5. **Two pins on one settlement collide** (the freeze is keyed by label): `settle-pins` rejects the second, counted.

**Carried:** the planner line still says *"one of them somewhere to eat or drink"* when a pin has no food place; the coverage menu can lose
its food lines under the ceiling when a pin has 8 sights (8 + 6 < 18, so not today).

**Smoke finding (settle-pins, live):** S181's Anhui pin settled on *溪沸*: no `name:en`, so the label and the research line would be Chinese,
and Apple has refused a prompt it reads as another locale (S127). **Settlements and food places take OSM's own romanisation**
(`name:*-Latn*`) after `name:en` / `int_name` and before the local `name`; never one of ours. Overpass also answered *"at capacity"* (502)
three times on one pin: `settle-pins` stopped and wrote nothing, as built.

## Smoke (S187: Penticton from S186's batch + S181's Anhui pin; both variants, `-position` paired with `--pair-with`)

- **Pairing holds:** `-position` replayed the open data (`replayed: true`, 0 credits) and was fed byte-identical stops, so the seeded opener
  was identical: where the two plans coincide the pair is a literal tie.
- **A false food join (fixed):** the notes named *The Book Shop* and *Poplar Grove Winery*; the word rule joined OSM's *Balance Vegetarian
  **Shop** and Tea Room* on "Shop", and the day was fed a café its notes never mention. **A single shared word no longer joins:** the whole
  OSM name, or a name the notes use inside it (or it inside that name) carrying half the longer one's words (S186's list-match rule).
- **Penticton's sights list was 2** (one per category, and only two categories had an article inside 5 km), so the planner had no choice:
  it planned `see1, see2, eat1`, exactly `-position`. Main fed 10–21 items at the same anchor (S186).
- **The Anhui pin made no game:** no sight with an article and no named OSM food place inside 5 km of 溪沸 (counted as a failed game, not a
  fault). Research answered a Chinese-script town in Chinese names (溪头村, 羊汤). 2 credits in all.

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
  **Read only where the planner had a choice (user, S187, after the smoke):** 3+ sights with a food stop, 4+ without. Elsewhere the two
  plans are the same list read top down, so the pair is a tie by construction: reported as such, never read; list size per pin is the row.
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

## The batch (S187; records in the ignored `docs/test-results/session-187/`, rows by its `open_rows.py`)

**Coverage half** (`ea1178f`): `draw_land_pins.py` seed **717442950**, 20 land pins (69 drawn, 47 water, 2 unresolved); `settle-pins`
settled **12 of 20** (8 with no named settlement within 20 km), exactly n=12, nothing cut. **3 of 12 made a game** (Улу, Dzika Wola,
Münchweiler: three hamlets); the other 9 had no sight with an article and no named OSM food place inside 5 km. Lists: 0, 0 and 1 sights.
The planner filled the empty lists with **invented off-list stops** (*Local Museum*, *Dzika Wola Park*, *Münchweiler Park*); `-position`
wrote *"At the second stop… I reached the third place"* off a one-stop day. **Food research: 0 of 3 joined** (Gdańsk for Dzika Wola,
Khartoum for Al Ghurayd, Crimea for Улу, generic filler, one refusal, answers in Russian), so every food stop was the nearest OSM place by
name. **Readers: playable 0 of 3, both.** Credits 13 (research ran on all 12 pins before the menu knew 9 had nothing).

**Paired half:** main 12/12 (`ea1178f`). The open arms first stopped at game 6 on an Overpass 504 that outlasted six attempts (a HARNESS
FAULT, as built; `paired/*-stopped`) and showed a false join on an OSM café named *a* (Mexico City); fixed (`efde99c`: no join under four
letters, eight attempts) and **both open arms re-run whole** on main's frozen context, open data fetched fresh. `-planner` **11/12**
(North West River: no list), `-position` **10/12** (also Sarajevo: Apple guardrail). Credits 13.

| row | `-planner` | main | bar | verdict |
|---|---|---|---|---|
| **Blind preference, story rubric** (11 pairs) | Sonnet **2**, Opus **1** | Sonnet **8**, Opus **9** | — | **main**; readers agree on 10 of 11; 1 tie (Mexico City) |
| **Wrong town** | 1 (Opus firm, Sonnet borderline: *Arctic Circle Viewpoint*, Saariselkä, ~250 km; a planner-invented off-list stop) | 0 firm; 2 borderline (Los Vaqueros ~20 km; the Fluvià, scenery) | ≤ 1/12 | at the bar; **not better than main** |
| Games lost | 1 (no list) | 0 | ≤ 1/12 | pass |
| Figure in the opener | 1 (Ózd) | 1 (Saariselkä) | not above main | level |
| List size (sights inside 5 km) | 0 ×3, 2 ×4, 3 ×2, 4, 5 | — | row | **thin**: main fed 10–21 items at S186 |
| Off-list (invented) stops | 6, on the 3 empty lists | — | row | the planner invents when it has nothing |
| Food: research joined / rejected | 6 / 5, and **3 of the 6 false** (OSM names *City*, *Central*, *The Mission* on "the city", "central market", "Mission Valley") | — | row | **a real research pick 3 of 11** (Lido, Huippu, Café Vlissinghe) |
| Opener words (median) | 86 | 115 | — | — |

**The planner's call:** it had a choice on 4 pins; on São Paulo and Mexico City it planned exactly `see1, see2, eat1` (identical openers
to `-position`), on Riga it swapped the two sights, Sarajevo has no pair (`-position` lost it). **One readable pair: the planner plans from
the top** (S163/S169, again). Not read; nothing to read.

**What it answers (n=12 steers):**
1. **Better than the wiki? No.** Where the wiki is, its menu beat open data on the story, 8–9 of 11, and the arm bought no wrong-town
   win (S186's 0 vs 3 came with MapKit's list; this list is 0–5 sights, and the arm's one veto came from a stop the planner made up).
2. **A game where the wiki cannot go? Not from this data.** 3 of 12 land pins made a game and none was playable: a uniform pin on land is
   mostly a hamlet with no Wikidata sight and no named food place inside 5 km.
3. **Food by research bounded by OSM does not work as built:** research rarely names a food place in the town, and a name join over OSM
   has generic names (*City*, *Central*) a word-level instrument cannot tell from prose. Three joins and three false ones.
4. **The planner adds nothing on a list:** top-down where it has a choice, invention where it has none.

**Carried:** the user's own blind read (`read/paired-pairs.md`, key in `keys/`); the join's generic-name false positives (a row, not
fixed: the arm is not going forward on this evidence); research before the list check (cost on empty pins).

