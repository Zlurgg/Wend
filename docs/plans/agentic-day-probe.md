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
