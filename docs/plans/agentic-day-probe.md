# Agentic day probe: how much can the model do itself? (planned S177; built on branch `agentic-day`)

> Raised by the user at S171. Planned at S177 ([`session-177-kickoff`](archive/session-177-kickoff.md)) with three runtime spikes on `26B131` (§2).
> **The build session cuts `agentic-day` from `main` at its start** (the third throwaway branch, CLAUDE.md). The probe changes no default.

## 1. The question and the shape (user, S177)

**The question.** *"I want to see how much we can let the model work."* The feed grew to help a small model. How much of the day can Apple's
on-device model build itself, from nothing but the place, by researching through tool calls? This is the parked road's agentic A/B
(**sourcing and selection**), which never ran.

**Where it runs.** On the host harness (`tools/fm-writer`, macOS), **pregenerating the web demo's games**, not live on a phone. So the tools may
fetch from the internet. The model has none of its own: it decides what to look up, and harness code makes the call.

**Two passes, then today's clues:**

1. **Pass 1, the planner: a user asking an assistant.** *"Plan me a day out at {lat}, {lng} for today, {weekday} {date}: three stops, one of
   them somewhere to eat or drink."* The system prompt is one line: *"You are a helpful assistant that plans days out. Use the tools to find out
   about the location before you plan."* **Nothing else is given.** No name, no country, no feed, no weather. Tools:
   - `search(query)`: Wikivoyage + Wikipedia full-text search, titles + snippets.
   - `read(title, source)`: a page's text, cut to fit.
   - `nearby()`: Wikipedia pages near **the pin**, nearest first. No arguments, so the model can't guess coordinates.
   - `weather()`: the forecast at the pin for the date (Open-Meteo, free, no key).

   It returns a structured `DayOut { stops: [Stop { name, what }] }`, three stops in visiting order.
2. **Pass 2, Pip:** a fresh session with today's writer: `APPLE_DEFAULT`'s system prompt and task lines. Its feed blocks are built **only from
   pass 1**: the three stops, each with the text pass 1 actually fetched about it, and the weather in words (no figure, S173). It writes the
   day as the guessing game.
3. **Clues:** today's clue stage by rung, unchanged, re-run on each row's opener (S133). Pages pass 1 fetched but didn't plan are recorded as a
   clue reserve; this probe does not feed them in. The clue pass waits for the probe.

**The model never referees. The guess stays a map pin + Haversine.**

### 1b. S178 revision (user): the WEB tool set — the model picks its own sources

**What the wiki tools tested was narrower than the question** (user, S178: *"I wanted the agent to make its own travel plan without being
given sources"*). `search`, `read` and `nearby` all go to Wikipedia / Wikivoyage, and they lean to Wikipedia by construction (3 of 5 search
slots, `read` defaults to it, `nearby` is Wikipedia only). So §2d's *"it rarely opens the guide"* is partly the tools, not the model.
A model never has the internet itself; the harness runs whatever tools it is given. The closest to *"its own sources"* is a general web
search and a page fetch. **L0 becomes:**

- `web_search(query)`: **Tavily**, basic depth (1 credit), 5 results as title + address + a snippet cut short. Tavily's own extracted page
  content is NOT used, so no second model pre-filters for this one. (Google's API is closed to new customers, Brave needs a card; Tavily's
  free tier is 1,000 credits a month, no card.)
- `fetch(url)`: any page the model names, stripped to readable text by our code, cut to fit the window.
- `where()` (user's choice over a `nearby` list, coordinates-only, or the name in the prompt): the place at the pin, **the harness's own
  Nominatim label**, passed in by the caller like the weather. A person planning with Google knows where they are standing; calling it is
  the model's choice.
- `weather()`: unchanged.

**A search quota or key failure is a HARNESS FAULT that stops the batch**, never text to the model (it would read as the model failing).
Each call's credits are recorded. The wiki set stays in `fm-writer` (`"tools": "wiki"`) as the S177/S178 instrument.

### 1c. S179 (user): pass 1 first, and a research pass between plan and writer

**Built at S179 (OFF, `agentic-day`):** the arm in the generator, pass 2 derived from the control, provenance and record per §4.
Fetched text is fed without listing debris: sentences with a phone number, clock time, coordinate or price are **dropped whole**
(user, S179: *"we don't want those figures in the data"*); the raw passage and the dropped sentences stay on the record.

**The focus moves to pass 1** (user, S179): *if the day it produces is good, all the second model does is re-write it as its own
day out.* The evidence is pass 1's: on S178's 8 web plans, **17 of 24 stops appear in no tool output**, and it searched for food
once in 8. The writer has never run on this arm, so *"the writer lacks context"* is not a finding.

**The shape agreed for the next build: three passes.**
1. **Plan:** pass 1, as built.
2. **Research:** a fresh session per planned stop, with the web tools: *"You're going to X today. Find out what there is to do,
   see, eat or buy there."* It returns notes; every call is recorded.
3. **Write:** the control's writer, **unchanged**, fed the plan plus the notes. The debris filter and the provenance check apply to
   the notes.

**Not tools on the writer:** a writer with tools is a different writer (the read rests on it matching the control), it would read
fetched figures directly past the filter (S173), and every fetch adds window pressure and guardrail risk.

**Open at the S179 close, for S180's planning** (from the S179 review):
- The task **angle** rotates over the GAME's menu and pins, which the arm does not feed: WATER and OLDEST need pins, DID and BOUGHT
  need a DO or BUY listing, and every planned stop is typed SEE. Pre-register it as a row, or read results by angle.
- `where()` names the town at the **jittered** pin (Nominatim's zoom-8 locality, as S178's smoke test did), not the anchor; a pin in
  a suburb or the next town plans there.
- The generator always sends `replay: null`; the frozen re-run (§5) needs the record's calls passed back.

### 1d. S180: the research pass, planned (proposal; the user's calls are marked **[user]**)

**What S179's 17-of-24 actually is (S180, by eye, one reader, over the same 8 records):** exact-name provenance mixes two things.

| the 24 stops | n | examples |
|---|---|---|
| real, right town, fetched | 7 | Fort Henry, Rideau Canal, Arusha NP, Bay Cities Italian Deli |
| **real, right town, recalled** (named in no output) | ~9 | Széchenyi Thermal Bath, Santa Monica Pier (seed 143342), Budapest Castle District, Kingston Waterfront |
| **invented or generic** | 8 | **7 of the 8 food stops** (*Café Maasai*, *Local Diner*, *Café du Monde* in Kingston, *The Santa Monica Beach Grill*, *Restaurants in Pest* …) + *University of Kingston* |

**So pass 1's sights are already mostly good, and its defect is the food stop.** The research pass is aimed at that. It cannot make an invented
place real; what it *can* do is research the right town for food (*"Restaurants in Pest"* researched becomes a named place in Pest).

**Q1. "Pass 1 good" as rows, read on the plan before any writer runs.** Per stop, by eye against the anchor: **real & right town / real
elsewhere (wrong town) / invented / generic category**, plus **fame** (recognisable, S171) and **food stop named**. Then the same read on
the plan + notes. This read needs no writer run, so it is the first gate (Q6).

**Q2. The research pass's shape:**
- **One fresh session per stop** (user, S179). Three sessions keep each in its own 8,192 window, and a guardrail refusal costs one stop's notes
  instead of the game.
- **Prompt.** User line: *"You're going to {stop} in {town} today. Find out what there is to do, see, eat or buy there."* System line:
  *"You are a helpful assistant that researches places. Use the tools before you answer."* **The town is in the prompt** because *Fort Henry*
  and *Café du Monde* are ambiguous without it: research without the town would *find* the New Orleans café.
- **Tools: `web_search` + `fetch` only.** `where()` is unnecessary because the town is given, and `weather()` because pass 1 already asked. The
  default is to leave them out.
- **Cap 8 calls**, returned as text, the same as pass 1. It is the same window and the same job, so the constant travels (S112). **Plus a credit
  ceiling per batch** in the harness, as a HARNESS FAULT, since the account stops dead at its limit.
- **Returns notes as text**: one `@Generable` string, no `do/see/eat/buy` lists (*a tool that returns a list is a list*, S177). It is cut by the
  same `capStopDescription` and fed through the debris filter. It is fed under the stop as *"You found out: …"* beside the fetched sentence and
  *"You planned: …"*.
- **It describes; it never changes the plan.** A research pass that may swap stops is a second planner, and the plan-only read could no longer
  attribute the day. Naming a place it found *at* the stop (a café in the district) is describing.
- **A stop research cannot find** (or a refused session) is fed as now, with no notes, and **counted**: "unfound" is a row, not a hidden loss.

**Q3. Provenance now:**
- **Cleared:** the stop is named in pass 1's OR its own research session's outputs. **Names in the notes** that appear in no research output are
  counted as invented-in-notes.
- **A recalled-real place in the right town is NOT a defect** (S165, S171). The veto targets places that are **invented or in the wrong town**,
  read by eye. Exact-name provenance stays on the record as the instrument, never as the verdict (*a counter cannot see a broken game*).
- **The row it could buy its win with (pre-registered, S121): LAUNDERING.** Research "finds" an invented stop through a same-name hit elsewhere,
  or a page about something beside it. For every stop that only its own research cleared, the reader reads the clearing passage; **≥ 2 laundered
  in the batch vetoes the provenance claim.**

**Q4. The three S179 items:**
- **Angle:** no build. Record the angle per game, and read the cells the arm cannot feed (WATER, OLDEST, DID, BOUGHT) as a separate row:
  *invented-for-the-angle*. Research notes may now feed DID/BOUGHT; that is a finding, not a target.
- **`where()` / jittered pin:** first a deterministic count, no batch: over the requests, is the zoom-8 locality ≠ the anchor's town, and how
  often? Fix it only if the count says it matters (*check the code before the data*). `where_text` already carries the answer's label beside it.
- **Replay: build it.** It is what makes the research pass measurable: the research arm **replays the no-research arm's pass 1 from the record**,
  so the two arms share identical plans and differ only by the research pass (*matched on one axis is not matched*, S112).

**Q5. Cost (from S178's 8 runs: pass 1 used 10 credits, ~1.3 searches a run):** about **60 credits per n=12 arm** (pass 1 ~16 + research
3 × 12 × ~1.3 ≈ 47); the cap's worst case is 8 × 3 × 12 = 288, which is what the batch ceiling is for. **989 left in December.** Latency
~3 × 5–37 s added per game. Each session starts at a fresh 8,192 (pass 1's max was 4,337). **Guardrail exposure roughly triples** (four sessions
read the web, not one). The games-lost veto stays ≥ 3 of 12; **research refusals get their own row** (stops unnoted), because they lose notes,
not games.

**Q6. Order:**
1. **Build (S181):** research sessions in `fm-writer`; the arm's research switch in the generator (OFF); replay of pass 1 from a record; the
   batch credit ceiling; the `where()` count. Tests pin the §4 wiring for notes.
2. **Plan + research spike, no writer:** 4 fresh anchors × 2 seeds (~40 credits). Q1's rows on the plan, then on plan + notes. **The gate:**
   does research turn generic/invented food into named, right-town places, without laundering?
3. **n=12, one fresh draw, three rows:** the control; `agentic-day` (as built); `agentic-day` + research, replaying the second's pass 1. ~65 credits.
   §5's rows plus Q1–Q3's, and the user's blind read A/B.

### 1e. S180 (user): maximise what the different style can do: more places, more stops

> *"we should maximise the gains we get from this different style … I mean both — more places and more potential stops in them building the
> day narrative."* Today's game is bounded by the feed twice: anchors are drawn where an article exists, and the day is built from what that
> article lists. The agentic arm needs only a pin, so neither bound applies. **Do not hold it to the control's shape.**

**More stops per day.** The cap on three is a constant from S177's spec, not something earned; the feed never forced it on this arm.
- **Pass 1, open count:** *"Plan me a day out at {lat}, {lng} for today, {weekday} {date}, with somewhere to eat or drink."* The model picks
  how many stops. Leaving the number out is the default (rails must be earned). Built beside the three-stop prompt, and read against it in the
  spike (Q6.2), plan only.
- **Research surfaces beats inside each stop** (what to eat, buy or do there). Those are the "potential stops" the writer builds the story from;
  that is already Q2's notes.
- **The writer stays the control's.** A bigger feed is only a feed change, which is what the arm varies anyway.
- **The row a bigger day buys its win with (pre-registered, S121): LIST.** `named` rises while story falls ([[feedback-list-vs-story-5050]]),
  and length. Both are in S176's veto set already (story/list, length ×1.25). **Prompt size is logged before every call** (S112), since five
  stops × notes is the first feed that could reach the writer's window.
- Cost scales with stops: ~5 stops ⇒ ~1.7× research credits.

**More places: the coverage probe** (after the paired n=12, its own run). The pool becomes **any point on land**, and the filter becomes
"does research find a day there?" ([[feedback-dont-curate-anchors]], applied fully).
- **It cannot be paired with the control**, which needs a feed, so the paired n=12 stays on drawn anchors and answers *better / equal / worse*.
- **Plan + research only, no writer:** random land pins, read by population band (city / town / rural / remote). **The output is the
  breakpoint map**: where a day can be researched, where it goes thin, where it drifts or is refused.
- **The answer becomes the place the day is about, not the pin.** A rural pin plans in the nearest town, and Haversine must score against
  where Pip went. This promotes S179's `where()` item from a defect count to **a rule the build decides**.
- **Guessability is a row, not a filter yet:** a real day in an unknown hamlet may be unguessable. Measure it first; the user decides any cut.
- ~5 credits a pin (pass 1 + research) ⇒ n=12 ≈ 60–100.

**The order with 1e:** S181 builds (research, open count, replay, credit ceiling) → spike: 4 fresh anchors × 2 seeds, 3-stop vs open-count, both
with research, plan + notes only (~80 credits) → paired n=12 with the pass 1 the spike picks → coverage probe. **Credits: ~250–300 of 989**;
the coverage probe can wait for January's reset if the spike runs hot.

### 1f. S180: the session order, reviewed against the end point (supersedes 1e's order)

**The end point:** any pin on land ⇒ research ⇒ a day of as many stops as the place supports ⇒ the control's writer ⇒ clues ⇒ a playable game
scored against where Pip went, pregenerated at no spend. Reviewed against that, there are three changes to 1e's order and three additions.

**Changes:**
1. **Measure before building (*probe the data before picking the fix*).** Both open questions on pass 1, the stop count and how a non-wiki pin
   behaves, are **plan-only and run on the existing harness**: the open-count prompt is a string in the request, and the web planner exists.
   So they come **before** the research build, which needs both answers: research cost scales with stop count, and rural pins decide what
   "the town" in research's prompt is.
2. **Random land pins enter at that first spike, not last.** A small sample (4) makes the answer rule something designed on evidence, not
   argued, and gives the coverage probe a measured baseline.
3. **The `where()` count runs on that spike's records** (deterministic, no extra batch).

**Additions to the plan:**
- **Clues from research** are on the end point's critical path: today's clue stage reads the game's feed, and a free pin has none. The probe
  already records the clue reserve. **It is a named session after the coverage probe**, not part of this probe's reads.
- **Credits per game is a feasibility answer**, not only a cost row: the free tier is 1,000 a month, and the demo is no-spend. At ~5 stops ×
  ~1.3 searches + pass 1, ≈ 8–10 credits a game ⇒ **~100 games a month**. It is reported on every run and stated in the deliverable.
- **A random land pin drawer** (a small tool: random point, reverse-geocoded, oceans and empty results rejected and *counted*, not hidden).
  **Oceans are rejected offline with a land mask before any request** (~71% of random points are water, so geocoding every draw would roughly
  triple the Nominatim calls), and the land points that remain go through the game's own geocoder at its courtesy delay, which is Nominatim's
  1/s policy. This is the one new place this plan could hammer a free service (S115: a 42-URL 429 was the sweep's own footprint).
- **Request rate (S180 check):** the agent loop paces itself: one search or fetch per model turn, seconds apart, games in sequence. That is
  a few requests a minute against Tavily and against any one site, with the identifying User-Agent already on every `fm-writer` request.
  **Research sessions stay sequential, never fanned out in parallel.** No throttle is added unless a 429 appears. **A Tavily 429 is a HARNESS FAULT**
  that stops the batch (§1b), never text to the model; a site's 429 is an ordinary failed fetch, returned as text. S182 checks that the code
  maps a Tavily 429 this way.

**The order:**

| session | what | credits |
|---|---|---|
| S181 | build the land-pin drawer + the open-count request; **spike A, pass 1 only:** 4 drawn anchors + 4 land pins × 2 seeds × {3-stop, open} = 32 plans; read Q1's rows, stop count, rural behaviour, the `where()` count | ~45 |
| S182 | build: research sessions, replay of pass 1, batch credit ceiling, stop count from A | 0 |
| S183 | build the §1h hit counter (the activity score dropped, user S183) + `plan-spike` research; **spike B, plan + notes:** fresh anchors; gate = food named and right town, no laundering | ~50 |
| S184 | **paired n=12** (control · agentic · agentic + research on replayed plans) + the blind read | ~100 |
| S185 | ~~the answer rule + coverage probe~~ **parked until S184 answers the IF (user, S183)** | — |
| S186 | ~~clues from research~~ **parked: clues sync to the agentic data later (user, S183)** | — |

Each build and run is split by the session-separation rule; reads can share a session with their run. **The user decides any merge.**

**[user] decisions (taken as agreed at S180, *"yes agreed to above"*; say if any is not):** (a) research describes only, never changes the plan; (b) notes as text, fed under each stop; (c) a recalled-real place is
not a defect, while laundering is pre-registered; (d) two agentic arms on one draw via replay. **The pass-1 prompt:** the three-stop prompt as built is
one spike arm, and the open count (§1e) is the other. The spike picks which one goes into the n=12, so the paired run changes only the research
pass. **§1e's order supersedes Q6.**

### 1g. S181: spike A read ([`session-181`](../dev-logs/sessions/session-181-land-pins-and-spike-a.md))

- **Two harness defects, fixed:** `DayOut`'s `.count(3)` forced the open line to three stops (now `"stops": "open"` ⇒ `DayOutOpen`), and
  `where()` at zoom 8 named the county, not the town, on 3 of 4 anchors (now `PLANNER_WHERE_ZOOM` = 10, S178's value). With the town given,
  anchor plans moved from ~10 wrong-town stops of 24 to **0**; the food stop is still the defect (0 of 8 a named real place).
- **The open count plans one stop, the meal** (median 1). No pre-registered reject fired, and it is still not taken: the pre-registration had
  no fewer-stops row. **Pass 1 stays three-stop for S182.**
- **A free pin with no zoom-10 town plans the region's famous centre, 150–250 km off** (S185). Yemen refuses the three-stop line 4 of 4 and
  plans on the open line 4 of 4.

### 1h. S182: hit rate and the activity heatmap (user, S182: *"a way of ensuring hit rate, so we don't waste tokens on missed searches; some kind of heatmap of activity"*)

**Baseline, S181's 64 plans (pass 1, `web` tools), 74 paid searches.** The proxy is new and unvalidated (a NEW instrument is an unread
instrument): a search counts as *fed a stop* if a planned stop's name appears in its output.

| pins | paid searches | fed a stop |
|---|---|---|
| town given | 25 | 21 (84%) |
| no town | 49 | 33 (67%) |
| all | 74 | 54 (~73%) |

- **Fetches cost no credits.** 14 failed on HTTP errors (404/403/432/402): tokens, not credits.
- **The largest waste was one plan:** Sturbridge made 63 calls past the cap, all answered with the cap text: 0 credits, a full context.
- **The miss tracks the town, not the planet.** Research always gets the town, so it should sit nearer the 84% row. No research-pass data
  yet: S183's spike is the first.

**S183 correction: the counter built, run over the same 64 plans (`wend-gen hit-count`).** The table above over-counts twice:
- **One "paid" search was capped** (Sturbridge, answered with the cap text, 0 credits): 74 → **73** paid.
- **9 of 97 fed lookups (5 of 54 paid) were fed only by a stop `where()` had already named:** *Anhui* at an Anhui pin, *Liepāja*,
  *Zsámbék*, *Nicosia* at Nicosia. Every page about the area names it. The counter excludes a stop the where-text names, as research
  excludes its handed stop and town.

| pins | paid searches | fed a stop (counter) |
|---|---|---|
| town given | 25 | 17 (68%) |
| no town | 48 | 32 (66%) |
| all | 73 | 49 (67%) |

**The town gap was mostly the artefact** (84 vs 67 → 68 vs 66). Over every lookup sent (fetches too): 88 fed, 45 unused, 2 empty, 14
failed of 149 (59%), plus 64 capped. **Blind spot:** a long descriptive stop (*Levantine meze at Syrian Arab Friendship Club*) never
appears whole, so the page that fed it reads unused: 5 lookups held every word of a stop and not the phrase. Kept, because it is the
provenance rule and the two counters must agree.

**Scope (user, S183): the probe answers one IF.** Same anchor: the agentic opener, built from the place name alone (no Wikipedia
feed), against the current Apple opener on main (`APPLE_DEFAULT`). **Clues** sync to the agentic data later (a third pass or extras), and
**free land pins / the coverage probe** wait on the IF, so steps 1, 3 and 4 below are parked; step 2 (the hit counter) stays because it
measures wasted credits inside the comparison itself.

**The build, in order (each step a row before it is a gate, *no change on one finding*):**
1. ~~**An activity score per pin, at 0 credits** (S183):~~ **Dropped (user, S183):** see *scope* below. Was: Wikipedia articles near the pin (the API the game already uses), and optionally
   OSM places to do, see, eat or buy within a few km. Serialised on every record. **OSM goes through a downloaded density grid looked up
   locally, or a handful of pins at a time.** A bulk sweep through Overpass breaks its usage policy (S115: the 42-URL 429 was the sweep's own footprint).
2. **A hit counter per call, serialised** (S183): empty / failed / fed a stop, per search and fetch, and a hit rate per record (plan and
   each research session). It is deterministic, so it runs over S181's records at no cost and is validated on known answers both ways before
   S183's read quotes it.
3. **The heatmap = hit rate × activity score** (S185's coverage probe, random land pins by population band). That plot is the breakpoint
   map: where research pays, where it goes thin. It names the cut point.
4. **A draw filter on the score, OFF until 3 earns it:** pins below the cut are skipped before a credit is spent and *counted*, not hidden.
   A filter, not a curated list ([[feedback-dont-curate-anchors]]: reject only if there is nothing to do). Guard it both ways: a cut
   that skips the hamlets research *can* serve is the row it could buy its win with.


### 1i. S183: spike B pre-registration (plan + research, no writer) — **NOT RUN (user, S183)**

> **Parked before the draw (user, S183):** *"what I want is to see if we can actually get some openers created in this manner; we've not even
> seen the plans."* S183 instead runs a **look**: 4 fresh anchors through the whole `agentic-day-research` arm (plan, research, writer), then
> the control on the same anchors, read by eye with the user. No gate, no rate. The rows below stay as a checklist for what to look at.


**The question:** does the research pass make pass 1's day better *as material for an opener*: does it turn the generic or invented stop
(the food stop: 0 of 8 named at S181) into a named, real, right-town place, **without laundering** and without feeding noise? It is a gate
for S184: whether the paired n=12 carries a third row (agentic + research) or only control vs agentic.

**The run.**
- **Draw:** 4 fresh anchors, `draw_anchors.py --n 4` (seed from the clock, recorded); drawn, never picked; never reused (S184 draws its own).
  Points are the anchors' coordinates, `kind: anchor`.
- **Command:** `wend-gen plan-spike --fm-writer <bin> --points points.json --out plans.jsonl --prompts three --research --credit-ceiling 80`.
  4 anchors × seeds {778422, 143342} × three-stop = **8 plans, 24 research sessions**. `fm-writer` built from the same commit.
- **Credits:** expected ~45–60 (pass 1 ~1.2 a plan at S181; research unmeasured live, guessed 1.3–2 a session). **Ceiling 80**: the session
  that crosses it runs to its end, at most 8 searches more. 84 of 1,000 used in December.
- **Records stay in the ignored `docs/test-results/session-183/spike-b/`** (they hold Tavily results). The read commits rows and counts,
  never fetched text.

**Instrument first (deterministic, before any by-eye row):** `wend-gen hit-count` (pass 1 and research hit rates), and from the record:
`unnoted`, `invented_in_notes`, `uncleared`, research `error`s by kind, `research_credits`, calls past the cap per session. **A HARNESS
FAULT ends the run and is reported as one**, never as the model.

**Per-stop read, by eye (one reader, me; the user spot-checks every laundering case and any stop I mark uncertain).** For each of the 24
stops, twice: on the **plan alone**, then on **plan + fed notes**:
- **real & right town** (fetched or recalled: recalled is not a defect, S165/S171) · **real, wrong town** · **invented** · **generic** (a
  category, not a place: *Local Diner*, *Restaurants in Pest*);
- the **food stop**: named real place in the right town, yes / no.

**The gate (primary row):** of the plan's food stops that are **generic or invented**, the share whose **fed notes** name a real,
right-town place to eat or drink at that stop. **Passes at ≥ half.** If fewer than 3 food stops are generic or invented in the plan, the
gate reads **untested** (the plans got better on their own), not passed.

**Vetoes (each fixed now; any one fired ⇒ the research row does not go into S184 as built):**
1. **Laundering ≥ 2 in the batch** (S180, Q3): a stop cleared only by its own research, where the clearing passage is a same-name place
   elsewhere or a page about something else. Every research-only clearing is read.
2. **Invented or wrong-town names in fed notes ≥ 3 sessions** (guard on *more notes*): `invented_in_notes` is the shortlist; the verdict is
   by eye, and a recalled-real right-town name is not a defect.
3. **Unnoted ≥ 8 of 24** (a third: guard on *fewer notes*): refused, failed, or all debris. Research that feeds nothing cannot be the reason
   an opener got better.

**Rows (counted and reported, not gates):**
- **No-find notes fed as findings:** fed notes whose content is *"Unable to find…"* / *"I could not find…"* or similar (S182's smoke test),
  which pass 2 would read as *"You found out: Unable to find…"*. **≥ 2 ⇒ the user decides a fix before S184** (built OFF, its own row).
- **Research refusals** by kind (guardrail / model refusal / locale), against S184's games-lost veto (≥ 3 of 12): guardrail exposure triples.
- **Thin notes:** fed notes of one sentence or less.
- **Re-planning:** notes that steer to a different place *instead of* the stop (research describes only, §1d (a)).
- **Hit rate per research session** vs pass 1's 67% (S181, §1h correction): the first live measurement, no bar.
- **Credits per plan, pass 1 + research:** the feasibility row (§1f: ~100 games a month on the free tier at ~8–10 a game).
- **Calls past the cap** per session (the cap is text, not a stop: 1 of 64 S181 plans ran 63 past it).

**What each outcome does:**
- **Gate passes, no veto:** S184 runs three rows (control · agentic · agentic + research on replayed plans).
- **Gate fails or untested, no veto:** S184 runs control vs agentic; research is recorded as a result (negative, or not needed) and stays
  OFF.
- **A veto fires:** the same, and the veto's row names what research would need before it is tried again.


### 1j. S183: the look, what it fixed, and where this goes if it works

**The look** (`docs/test-results/session-183/look-1/`, ignored): 4 fresh anchors (Cologne, Boston/South End, Port Angeles,
Chicago/Near West Side) through `agentic-day-research`, then the control on the same anchors. Read by eye with the user, no gate.
- **Run 1 (20 credits):** Boston and Chicago planned 200–300 km out (Clarksburg State Park, Springfield): the zoom-10 town lookup
  timed out and `where()` silently fell back to the state. 3 of 12 stops were the town itself (*Cologne*, *Port Angeles*, *Chicago*),
  which research turned into the guidebook list.
- **Fixed (`9600c4d`):** the lookup is retried once, then the game is lost as `WHERE LOOKUP FAILED`; pass 1 asks for *"three places to
  go there"* and `Stop.name` says *"not the town or city itself"* (user: Pip visits a location and tells you about the day there).
- **Run 2 (19 credits):** every plan in the right city, 0 of 12 stops the town; research turned the generic *Cologne Brewery* into
  Früh am Dom. **Openers can be built this way.** They read as famous-sights days (easier to guess) where main's are neighbourhood
  listings: the difference S184 measures.
- **Fixed after run 2:** a list number (*"2."*) is no longer a sentence end in `rungSentences` (Millennium Park's notes were fed as
  *"…October. 2."*; corpus diff 20 of 15,691 descriptions moved, 4 dangling list numbers gone, 0 new fragments); weekdays and months are
  not names in `properNames` (*Monday-Sunday*, *Fridays* were "invented in notes").
- **Carried as S184 rows, not fixed (one instance each):** the writer took Pip on the ferry to Victoria (research on *Olympic National
  Park* answered about Port Angeles; if it recurs, research's line becomes *"…at {stop}"*); Chicago planned no food stop.
- **Carried, user (S183): street addresses in research notes** (*"Domkloster 4, 50667 Köln"*). Not recited in the look. **Act only if a
  batch shows an opener reciting one**: then a debris rule for address sentences, beside phone / clock time / price.

**The distance row (`wend-gen stop-distance`, built S183): is the plan physically plausible?** Each planned stop through Nominatim's
search (*"{stop}, {where}"*, then the name alone within ±0.5° of the pin), counted only when the hit's own name matches the stop's;
then km from the pin and each leg. **A row, never a gate** (S171: recognisable beats a realistic route). On the look: run 1's
Clarksburg 170 km and Springfield 285 km; run 2 everything ≤ 5.3 km. **Blind to:** beats the writer adds (Victoria), unresolved ≠
invented (OSM misses businesses; 4 of 12 in run 2), and a big area resolving to whatever shares its name (*Olympic National Park
Maintenance Yard*).

**Later: a MapKit viability check** (detail in [`planner-feasibility`](planner-feasibility.md) §3–§4). MapKit local search to confirm a
stop exists, MapKit directions for leg times, opening hours if MapKit exposes them (unverified). **Not a deal breaker for the agentic
arm** (user, S183): the game does not need a doable day.

**Where it goes if the agentic arm works (user, S183): drop Wikipedia from the agentic game entirely.** The anchor stops being a
Wikipedia article: map pins come some other way, so the same town can give more days out in different parts of it. More places, more
days, a better game. That is what the free-pin and coverage work (§1h steps 1, 3–4, parked) becomes once the IF is answered.

**Tavily credits, December:** 105 of 1,000 used (the account's own count, read 2026-12-08), 895 left. Our running tally from the logs
(84 + 20 + 19 = 123) over-counts; the account's figure is the one that binds.

---

## 2. The spikes (S177) — evidence, n small, read as shapes not rates

All in `docs/test-results/session-177/spike/` (source, fixture, logs; gitignored, local). Decoder = the default's (top-k 20, seed 778422, temp 0.5).

### 2a. The API on `26B131` is real (runtime calls, not package presence, S110)

| check | result |
|---|---|
| `Tool` conformance in a host process (`swiftc` + `@Generable` macro) | works |
| `capabilities.contains(.toolCalling)` | `true` |
| **`contextSize`** | **8,192**. **The record says 4,096, "fixed"** ([`manufacturer-hosted-tiers`](../notes/manufacturer-hosted-tiers.md), TN3193; failures at 4,089/4,096 in `lessons.md`). That was the iOS 26 asset; this is the macOS 27.2 host's. The demo runs on the host, so 8,192 is the working figure here. A phone is unverified. |
| tools + a `@Generable` result in one `respond(to:generating:)` | works: tool rounds first, then the schema |
| parallel tool calls | yes, several per round |
| 3 tool schemas in context | 234 tokens |
| new in 27: `GenerationOptions.toolCallingMode` | `.allowed / .required / .disallowed` (not exercised) |

**Failure shapes:**

| failure | what came back | design consequence |
|---|---|---|
| a tool **throws** | the whole `respond` fails, `LanguageModelSession.ToolCallError`, 0.9 s; the model gets no chance to recover | tools **return** failures as text, never throw |
| a tool returns ~25 k tokens | `GenerativeError` (**not** `LanguageModelError`): *"Provided 25,680 tokens, but the maximum allowed is 8,192"* | `read` cuts its text; map this case by name (S127) |
| **guardrail on the place name** | Gunnedah, name only: refused at 0 calls, *"May contain unsafe content"* | give coordinates (Gunnedah by coordinates ran) |
| **guardrail on fetched content** | Miryang by coordinates: searched *"Miryang hospital fire"*, refused at call 5 | a new loss path that today's curated feed never had. **A cost row** (§5). For pregenerated games, a lost game is a skipped anchor. |

### 2b. A tool that hands over a list: the order chooses (16 of 16)

The first spike replayed S176's Bilbao feed through `listPlaces` / `readPlace`. **Feed order: 9 of 9 plans were sights S1 + S2 + food F1. Reversed:
7 of 7 were S19 + S18 + F1**, across 6 seeds. It reads only the stops it has already picked, and asked for the weather 0 of 20 times. That's S169's
habit, stronger, and the tuning rule **DO NOT ASK THE MODEL TO PICK FROM A LIST** (S105) arriving through the tool API. **So no tool returns the
feed.** The agent's choices have to be its *questions*. The design above does that.

### 2c. Research from the place alone (live Wikipedia / Wikivoyage / Open-Meteo)

**Name only** (*"The place: Bilbao, Spain"*, an earlier framing):

| anchor | calls · s · tokens | day |
|---|---|---|
| Bilbao | 23 · 85 · 7,177 of 8,192 | three metro stations (it wandered, nearly out of context) |
| Ravello | 10 · 32 · 4,239 | Villa Rufolo, Villa Cimbrone, Amalfi Cathedral (**another town**) |
| Miryang | 10 · 20 · 2,501 | a temple and a mountain ~150 km away (**it guessed its own coordinates**), Yeongnamnu |
| Gunnedah | 0 · 0.5 | refused on the name |
| Bilbao, *coordinates only* | 5 · 13 · 2,086 | Bilbao Cathedral, Casco Viejo, Mercado de la Ribera (**the best day**) |

**The user's framing** (§1: coordinates + date, `nearby`/`weather` on the pin, cap 8):

| anchor | calls · s · tokens | day |
|---|---|---|
| Bilbao | 9 (cap) · 16 · 2,686 | Ibaiondo (old-town district), Bilbao Cathedral, Basque Museum: real, recognisable; **no food stop** |
| Ravello | 5 · 11 · 1,922 | "Amalfi Coast", Minori "a meal at a local restaurant", Villa Romana: **drifted to the next town**; generic food |
| Gunnedah | 4 · 9 · 1,631 | the town, Mooki River, "a meal at the airport's café": thin (one page read); the café is probably invented |
| Miryang | 5 · refused | guardrail on fetched content (above) |

**What the spikes say, as shapes:**
- **It can do it.** It researches, follows a lead, and plans a real day in 9–16 s, using 1.6–2.7k of 8,192 tokens.
- **The pin must be coordinates.** Every name-only run guessed coordinates, and every guess was wrong.
- **A cap is earned:** 23 calls without one. Cap = 8, returned as text (*"No more lookups today…"*).
- **The date makes it ask for the weather** (4 of 4; without a date, 0 of 20).
- **Its weak spots:** a named food stop (0 of 3 runs named a real eating place). **The wrong town / drift** (Ravello → Minori, Amalfi). **Thin
  research** (Gunnedah read one page). **Invented stops** (an airport café).
- `read` cuts the page's start, so the Wikivoyage *Eat* section (deep in the article) is out of reach. That's a **tool limit, not a model
  one**. `read(title, section)` is the obvious next tool, and the build's first spike tests it (§6).

### 2d. The section-aware `read` spike (S178, §6.3) — **L0 starts WITHOUT it**

4 FRESH anchors (`draw_anchors.py --n 4`, seed 1796210172: Lady Elliot Island, Medan, Rauma, Sierra Vista), each on L0's start-cut `read`
and on a section-aware `read(title, source, section)` (no section ⇒ the page's start + its list of sections), 2 seeds, everything else held:
same pin, date, worded weather, cap 8. 16 runs; artefacts in `docs/test-results/session-178/read-spike/` (local).

| row | L0 (start-cut) | L1 (sections) |
|---|---|---|
| completed | 7 of 8 | 6 of 8 |
| **an `Eat` / `Drink` section read** | — | **1 of 6** (Sierra Vista, a *region* guide's `Eat`) |
| **food stop = a named eating place from fetched text** | **0 of 7** | **0 of 6** (the one `Eat` read became *"The Mall at Sierra Vista"*) |
| reads of the GUIDE at all | 1 of 7 runs | 1 of 6 runs |
| cap reached | 0 of 7 | 3 of 6 (reading `References`, `See also`, `External links` one by one) |
| wrong place | Rauma → Great Sandy NP, Queensland (searched its own coordinates) | Lady Elliot → Castellammare del Golfo, Sicily (searched *"places to eat or drink"*) |

**Read as shapes, n small:** the *Eat* gap is **not** the tool's cut. The model almost never opens the travel guide (2 guide reads in 13
completed runs); it reads the encyclopedia. Given sections, it walks the encyclopedia's section list and burns the cap. **So L0 stays as
planned, and L1's premise (*"a tool limit, not a model one"*, §2c) is weakened:** the limit is upstream, in which source it goes to.
Built and left in `fm-writer` OFF (`read_sections`), for the ladder.

**Every unprovenanced stop in the 13 plans is the food stop** (5 of 5: *"Lady Elliot Island Café"*, *"– dining options"*, a visitor centre on
another continent). The food row (§5) and the unprovenanced row will be read together.

**Not asked, and it bears on §5's loss veto:** Rauma was **refused on 3 of 4 runs**, 2 s in, straight after `nearby()` returned
*"1989 Raumanmeri school shooting"* among the town's pages. The same shape as Miryang (§2a, *"hospital fire"*). Two of the five coordinate
pins tried so far met a violent-event title in `nearby`. **No fix taken** (filtering the list is curation, [[feedback-watch-creeping-curation]]);
it is a cost row, and the n=12 will count it. Also seen: search snippets carry listing debris (coordinates, ☏ numbers) for the model to read.

### 2e. The web tool set, smoke test (S178, §1b) — it runs; a shape, not a rate

4 FRESH anchors (`draw_anchors.py --n 4`, seed 1796220518: Arusha, Kingston (Ontario), Santa Monica, Budapest/Víziváros), web tools,
2 seeds, cap 8, `where_text` as the harness builds it. 8 runs, **10 search credits**. Artefacts in `docs/test-results/session-178/web-smoke/`.

| row | result |
|---|---|
| completed | **8 of 8**; no guardrail loss on these four |
| calls · s · tokens | 3–11 · 5–37 s · 1,150–4,337 of 8,192; the cap reached once (Santa Monica, three fetches refused) |
| first query | **the `where()` text verbatim, 7 of 8** (*"Kingston, Ontario, Canada"*); one appended its coordinates and fetched a lat/long page |
| sources it chose | travel blogs, tour operators, the city's tourism site, Britannica, Wikipedia: **its pick from the results now**, not ours |
| **food stop = a named eating place from fetched text** | **1 of 8**: Bay Cities Italian Deli, the one run that searched *"Santa Monica restaurants"* |
| the other seven food stops | invented or generic: *"Café du Monde"* (in Kingston, Ontario), *"Café Maasai"*, *"Local Diner"*, *"Restaurants along the Danube"* |

**Shapes:** the loop works on the open web, and when it asks a food question it gets a real place (1 of 1). Mostly it doesn't ask; it plans
the food stop from nothing. That is the probe's food row and its unprovenanced row, and the first query copying `where()` bears on the
choice row (formula vs place). **Nothing tuned on this**; n=12 reads it.

---

## 3. "How much can we let it work": the ladder

**Absence is the default; a rail is added only on this pass's evidence** ([[feedback-rails-must-be-earned]]). The probe runs at the top of the ladder
first. A rung down is taken only if a pre-registered row fails, and **only the rung that row names**:

| rung | given to pass 1 | added because |
|---|---|---|
| **L0 (the arm)** | pin (coordinates) + date; four tools; cap 8 | the cap: 23 calls uncapped (2c) |
| L1 | + a section-aware `read` | the food / *Eat* gap, if it persists (a tool, not a hint). **S178 spike: 0 of 6 food stops from an `Eat` section; the gap is source choice (§2d)** |
| L2 | + the place name | only if L0's wrong-town row fails AND the name fixes it on a re-run. Name-only was worse (2c). |
| L3 | + a structured food stop in the schema | only if L1 still leaves the food stop generic |
| floor | today's feed (`APPLE_DEFAULT`) | the control |

The answer to *"how much"* is **the highest rung that passes**, and the rows that pushed it down.

---

## 4. Wiring and provenance (the probe's check, replacing "same items as the control")

Real research reaches beyond today's feed, so the arm's items **can't** match the control's. What has to hold is that **nothing is in pass 2's
feed that pass 1 didn't fetch**, and that the record keeps all of it:

- **Record per game:** every tool call (name, arguments, latency), every tool output **verbatim**, the plan, pass 2's `user_message`. A counter
  computed and never serialised is a defect nobody can count (S125).
- **Provenance check, 12 of 12:** each planned stop's name appears in a tool output, and each pass-2 feed line is text from a tool output (the
  `what` field is the planner's words, so it is fed as Pip's plan, not as a fact). An unprovenanced stop is **counted** (the invented row, §5),
  not hidden.
- **Pass 2 matches the control** on system prompt, seed, angle, task lines and decoder. Only the feed blocks differ (derived, not rebuilt: S111/S125).
- **Same sources as the harness** (Wikivoyage, Wikipedia; Open-Meteo for the weather if the harness's own source differs, which the build
  checks and names).

---

## 5. Pre-registration (thresholds fixed now; paired against `APPLE_DEFAULT`, fresh draw)

**Run:** `fm-writer --info` first, `26B131` before and after. A fresh `wend-gen --n 12` control. The arm replays the control's `ab-anchors.json` (same
pins, same dates). n=12 steers; n≈30 concludes. **An arm short of 12 is re-run whole with its control** (S165). A game lost to pass 1 is a row,
not a re-draw.

**Does the agent choose?** (the probe's own question):

| row | the probe is a **null on choice** if |
|---|---|
| queries per anchor: do they follow the place (content words from earlier tool outputs) or a formula (`"{place} travel guide"`, then the top hits)? | ≥ 10 of 12 anchors follow one formula, with stops = the first results read |
| **reseed spread**: 3 seeds on 4 anchors | the same plan on every seed AND formulaic queries (deterministic and formulaic ⇒ a pipeline, not an agent) |

**Cost (pass 1, per game):**

| row | veto / report |
|---|---|
| tool calls | median, max; **the cap hit** on ≥ 8 of 12 = the cap is binding, so report it beside the quality rows |
| latency, pass 1 + pass 2 vs the control's opener | reported (spike: pass 1 9–16 s) |
| **games lost**, by named case (guardrail, `ToolCallError`, `GenerativeError`, refusal, locale) | **≥ 3 of 12** vetoes. Quote every one, with the query that tripped it. |
| transcript tokens at the end of pass 1 | max > 6,000 reported as a risk |

**Quality (the S176 veto set, unchanged, [`session-176-stock-close`](session-176-stock-close.md) §Rows), plus three this arm can buy its win with:**
- **The S176 set:** story / list · stacks / name-led · recitation (max span, flagged ≥ 10) · `recite` · `timetable` · `named` both ways ·
  **length** (×1.25 / ×0.8) · **thin** (≥ control + 2) · interesting day · foothold (≥ control + 3) · health (`ends_clean` < 11, runaways /
  looping ≥ 2) · **leak / wrong town** (≥ control + 2, the only invented-fact veto, S165).
- **NEW: wrong-town stop in the plan** (read against the pin's town): ≥ control + 2 vetoes. The spike drifted 2 of 3.
- **NEW: unprovenanced stop** (§4): ≥ 2 of 36 stops vetoes. *Invented flavour is accepted (S165); an invented place to go is a wrong-town-class defect.*
- **NEW: food stop**: a named place to eat or drink, with something local about it (the S172 bar). Reported. A day built from generics vetoes (S172).
- **Fame, recognisable stops** (S171: *recognisable beats realistic*): fame-led stops ≤ control − 3 vetoes. Read by eye; the control's
  `route_rows` pin count doesn't transfer, since the arm has no pin feed.
- **The close is a row, not a target** (S176, accepted): stock openers reported, never steered on.

**The benefit is the user's read:** the S163 columns (*planned · what it did where · how it went · reactions*), paired, served blind as pages A/B
(S167). **No counter can see a better day.**

**Decides:** a null on choice ⇒ the answer is *"at this size it runs a formula"*, and no n≈30. Choice present, no veto, and the read prefers the arm
⇒ n≈30. A veto ⇒ quote it (S152), then take the rung (§3) that row names and re-run whole. **The user decides any merge.**

**What this can't say:** one reader; n=12; live sources move between runs, so **a re-run is a new draw unless the tool outputs are frozen from
the record** (the build adds a replay mode for exactly that). The host model is macOS 27.2's.

---

## 6. The build session (S178), in order

1. Cut **`agentic-day`** from `main`.
2. `fm-writer` gains a planner request: the four tools, the cap, failures as text, `GenerativeError` mapped, every call and output recorded.
   **A replay mode** answers tools from a recorded transcript, so an arm can be re-run on frozen research. The writer path stays byte-identical:
   check it against a S176 record (S111).
3. **The section-aware `read` spike** on 4 fresh anchors: does the *Eat* section reach the plan? This decides whether L0 starts with it. **Done (§2d): it does not; L0 starts without it.**
4. The arm in the generator (built OFF; pass 2 derived from `APPLE_DEFAULT`). Tests pin §4.
5. n=12, then the read.

## 7. The answer it can give

- **"Given only the pin, it researches and builds a better / equal / worse day"**, at the rung named, with the costs.
- **"It runs a formula"** (a null on choice): the feed is doing the work the agent would.
- **"Handed a list, the agent is the list's order"**: already 16/16 on one anchor (2b).

**Not this probe:** clue prompts (the clue pass), the stock close (closed, S176), on-phone running (the demo is pregenerated).
