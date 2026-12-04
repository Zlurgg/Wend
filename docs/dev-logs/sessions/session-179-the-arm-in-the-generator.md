# S179 — the agentic arm in the generator, and pass 1 first (2026-12-03, `agentic-day`)

> Kickoff: [`session-179-kickoff`](../../plans/archive/session-179-kickoff.md). Plan: [`agentic-day-probe`](../../plans/agentic-day-probe.md) (§1c new).
>
> **Done:**
> - **The kickoff's open question, answered by the user before the build:** fetched listing debris (☏ numbers, hours, coordinates) is
>   **discarded**, not pre-registered: *"we don't want those figures in the data we can discard them"*.
> - **Step 2, the arm in the generator, built OFF** (`6d3add4`): `agentic-day` = the bench control
>   (`seeded-default-joined-past-trim-onway-onefigure-nofigure`) + one switch, `agenticDay`. Pass 1 through `fm-writer`'s web planner; pass 2
>   the control's writer with only the stops block changed; provenance, the record and the harness-fault stop per plan §4.
> - **The real functions over S178's 8 recorded web plans** (*a deterministic transform needs no batch*) found **two defects no fixture had**:
>   a start-anchored cap fed Fort Henry and the Rideau Canal Britannica's opening lines about Kingston, and `&#x27;` reached the feed. Both fixed.
> - **An adversarial review** (fresh subagent, diff + plan) found three more, fixed: `rungSentences` returns only the LAST WORD of an
>   unterminated tail, so a snippet cut with "…" and an unpunctuated list item were mangled (one fed only *"Ottawa"*); a curly apostrophe made a
>   real stop unprovenanced; a game lost in pass 2 dropped its plan record. Three it raised went to the user, not fixed (§5).
> - **The user re-aimed the probe** (§6): pass 1 first; the next build is a **research pass** between plan and writer.
>
> **Commits (on `agentic-day`, not pushed):** `6d3add4`, and the close. **No Tavily credits spent** (11 of 1,000 used in December).
> **Tests** (`tools/test_totals.py`, every suite below ran this session except js):
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-03 13:17
> game-rules:iosSimulatorArm64Test      129 run    0 failed  2026-12-03 13:08
> game-rules:jsBrowserTest              129 run    0 failed  2026-11-25 11:54
> game-rules:jvmTest                    129 run    0 failed  2026-12-03 13:08
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-03 13:08
> generator:test                         18 run    0 failed  2026-12-03 13:17
> shared:iosSimulatorArm64Test          807 run    0 failed  2026-12-03 13:17
> shared:jvmTest                        805 run    0 failed  2026-12-03 13:17
> shared:testAndroidHostTest            822 run    0 failed  2026-12-03 13:17
>
> androidApp 29 + (shared ∪ game-rules) Android-host 951 = 980 (the headline count)
> Native 936 · JVM 934 · generator 18 · js 129 (each separate, never added in)
> ```
> js did not run (`game-rules` untouched; its date is S165's run). `fm-writer` rebuilt and `--info` reads `26B131`.
>
> Next: [`session-180-kickoff`](../../plans/archive/session-180-kickoff.md): **plan the research pass** (pass 1 first).

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"whats our plan for this session"* | the kickoff's order, read back |
| 2 | *"we don't want those figures in the data we can discard them"* / *"yes start"* | debris dropped as whole sentences (§2); the build |
| 3 | *"can the second pass also be agentic, so model 2 goes I went here what can I do there / buy / eat / see / etc and researches it? … is the limitation the second model not having the context it needs?"* | **corrected the premise:** the evidence is pass 1's (17 of 24 stops in no tool output); the writer has never run on this arm. Recommended a research pass in the middle instead of tools on the writer (§6) |
| 4 | *"my mistake about the 2nd model — lets correctly focus on getting the pass 1 good first. ideally if the day it produces is good all the 2nd model is doing is re-writing it to be about its day out using it. agree to the 3 step plan above. lets close this session here and plan that as the next"* | plan §1c; this close |

## 1 · What was built

- **The request** (`AgenticDay.kt`): the jittered pin; the place's local date; `where_text` = Nominatim's zoom-8 locality at the pin + the
  answer's scored label (`lookupAnswerPoint`), so the game's own geocoder, never a second client; `weather_text` = the condition words only;
  `tools: "web"`, cap 8, the S177/S178 instrument's numbers. Seeded with the writer's own `stableSeedFor` on a seeded arm.
- **Pass 2** reuses `buildItineraryUserMessage` with one new parameter, `plannedStops`: null is byte-identical (tested). The angle is chosen
  from what the GAME fetched, before the swap, so the task line matches the control. Each stop renders as a listing line (the fetched passage,
  through the same `capStopDescription`) and a sub-line `You planned: <what>`. All three stops sit under *"Things you saw and did today:"*;
  no food block, since the planner does not type its stops.
- **Gates** (viability, leak, pick key) judge `fedMenu`/`fedPins`; on every other arm those ARE `stops`/`pins`. `OpenerInfo` keeps the game's
  menu and pins, so the clue stage is unchanged.
- **The record:** `opener_cell.agentic` (request, every call verbatim, plan, credits, per-stop provenance with raw passage, fed text and dropped
  sentences, the clue reserve); `opener_cell.picked_items` = what pass 2 was fed. A game lost in either pass keeps the record in
  `batch-failures.json`, plus pass 2's `user_message` when it got that far.
- **A harness fault** (`HARNESS FAULT …`, or no planner wired) ends `runLadders` in `Phase.ERROR`; an ordinary refusal loses only that game.
  `wend-gen` refuses up front without `TAVILY_API_KEY` (set / not set; never printed).
- **`fm-writer`:** hex (`&#x27;`) and the common named entities (`&rsquo;`, `&mdash;` …) decoded at the fetch (S123's rule).

## 2 · Debris, and why whole sentences

A sentence with a phone number, a clock time or hours range, a coordinate (≥ 4 decimals, or a degree sign) or a price (before or after the number)
is dropped whole; years and year ranges stay. Whole sentences because excision leaves mush the model copies as the register (S125). The raw passage
and the dropped sentences are on the record beside the fed text (S115 → S123). **Known misses the review found and I left:** `Open daily 9–17`,
`Open 9 to 5`, phone numbers under 7 digits; and space-grouped thousands or year lists can drop a prose sentence. Distances (`135 miles (220 km)`)
are not debris by the user's scope and stay.

## 3 · The corpus read: S178's 8 web plans through the real functions

| | |
|---|---|
| stops | 24 |
| **unprovenanced** (name in no research output) | **17** — invented (*Café du Monde* in Kingston, *Local Diner*) and real-but-recalled (*Széchenyi Thermal Bath*, *Santa Monica Pier* on the run that never fetched it) alike; exact-name matching cannot tell them apart, and the §5 veto is ≥ 2 of 36 |
| plans with every stop provenanced | 1 of 8 (Santa Monica, seed 778422, the run that searched for restaurants) |
| plans with none | 3 of 8 |

Before the fixes it showed the cap defect (Fort Henry fed *"Kingston, city, seat (1792) of Frontenac county…"*) and the entity. After: each stop is
fed the sentence naming it. **Not fixed, shapes for the read:** a passage can be about something beside the stop (Santa Monica Pier fed a paragraph
on *The Lobster* at its entrance), and Britannica's tails carry junk (*"Inc. town, 1838; city, 1846. Area 174 square miles (450 sq"*).

## 4 · The review's fixes

1. **`rungSentences`' tail.** Its KDoc says a trailing run with no terminator yields only the final token; `sentencesOf` assumed it returned the
   tail and so lost it. A 300-character Tavily snippet nearly always ends unterminated. Fixed by taking only the terminated spans and cutting the
   tail from the text; tested on a cut snippet and an unpunctuated list item. Re-run over the corpus: tails whole.
2. **Punctuation folding** in `namesIn`: curly quotes and dash variants as plain. It did not move the count (17 of 24).
3. **The pass-2 loss record**: `lastAgentic` and the pass-2 message, reset per game beside `lastPromptChars`.
4. Debris: European hours and post-number prices caught; `12.345 visitors` kept.

## 5 · Raised, not fixed (in plan §1c for S180)

- **The angle feeds nothing on the arm for some cells.** `APPLE_DEFAULT` rotates over the game's menu and pins; WATER and OLDEST need pins, DID and
  BOUGHT a DO / BUY listing, and the arm feeds no pins and types every stop SEE. The spec's *"same angle"* holds and asks for an invention there.
- **`where()` names the town at the jittered pin**, not the anchor; a pin in a suburb or the next town plans there.
- **No replay from the generator** (`replay: null` always), so a frozen re-run (§5 of the plan) is not yet possible.
- Latent: the harness-fault stop exists only in `runLadders`, the one loop `wend-gen` uses.

## 6 · The user's re-aim: pass 1 first

The user read the corpus numbers as the writer lacking context and asked for a second agentic pass. The evidence says otherwise, and I said so:
the planner mostly does not look its stops up (17 of 24 in no output; one food search in 8 plans), and the writer has never run on this arm.
**Tools on the writer were not recommended:** a writer with tools is a different writer, so the paired read could not attribute a difference; it
would read fetched figures directly, past the user's filter (S173); and every fetch adds window pressure (pass 1 alone reached 4,337 of 8,192) and
guardrail risk. **A research pass between plan and writer** keeps the writer the control's and makes the research agentic: a fresh session per
stop with the web tools (*"You're going to X today. Find out what there is to do, see, eat or buy there."*), its notes fed through the same filter
and provenance check. The user agreed and set the order: **get pass 1 good first**; if the day is good, the writer only re-tells it.
