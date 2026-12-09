# S183 — the look: agentic openers exist (2026-12-08, `agentic-day`)

> Kickoff: [`session-183-kickoff`](../../plans/archive/session-183-kickoff.md). Plan: [`agentic-day-probe`](../../plans/agentic-day-probe.md)
> §1h (corrected), **§1i (spike B, parked), §1j (new)**. New: [`planner-feasibility`](../../plans/planner-feasibility.md) (parked).
>
> **Done:** kickoff steps 1–2 built; **step 3 (activity score) dropped and spike B parked by the user**, who re-scoped the probe to one IF:
> *same anchor, the agentic opener from the place name alone vs main's Apple opener.* In its place, **a look**: 4 fresh anchors through the
> whole `agentic-day-research` arm, then the control on the same anchors, read by eye. **Agentic openers can be built** (4 of 4, ~5 credits
> a game). Run 1 found a harness defect (a timed-out town lookup fell back to the state: Boston and Chicago planned 170–285 km out) and a
> prompt gap (3 of 12 stops were the town itself); both fixed, run 2 had every plan in the right city and 0 towns as stops. Then a list-number
> splitter fix, a calendar-word fix, and `wend-gen stop-distance`. **39 credits; Tavily's account reads 105 of 1,000 for December.**
> Commits `4b02b6b` `f0da2c8` `b40a962` `4438d84` `9600c4d` `ac6f58f` `e35a316` + this close (`e4a55f3`), pushed to `origin/agentic-day`.
>
> **Tests** (`tools/test_totals.py`; shared, generator, androidApp and game-rules' Android-host ran this session; game-rules' Native, JVM
> and js have no report on disk this session and game-rules was untouched):
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-08 12:37
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-08 11:58
> generator:test                         35 run    0 failed  2026-12-08 15:58
> shared:iosSimulatorArm64Test          842 run    0 failed  2026-12-08 16:04
> shared:jvmTest                        840 run    0 failed  2026-12-08 15:58
> shared:testAndroidHostTest            857 run    0 failed  2026-12-08 15:58
>
> androidApp 29 + (shared ∪ game-rules) Android-host 986 = 1015 (the headline count)
> Native 842 · JVM 840 · generator 35 · js 0 (each separate, never added in)
> ```
> `androidApp` and `game-rules` last ran at 12:37 / 11:58, before the afternoon's shared changes (the splitter, `properNames`, the
> geocoder's `search`); neither depends on them in a way their suites test. Native 842 / JVM 840 are `shared` only this time.
>
> Next: [`session-184-kickoff`](../../plans/archive/session-184-kickoff.md): **the paired n=12.**

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"claude"* | summarised the kickoff |
| 2 | *"possible pivot… agentic day planner… pin dropped… time awareness… transport… is it worth after the agentic work doing an evaluation of if there is an actual app"* | a recommendation: yes, as a feasibility question after S185, not a pivot |
| 3 | *"yes write the doc, then start build step 1"* | `planner-feasibility.md`; step 1 (`researchPlannedStops`, `plan-spike --research`) |
| 4 | *"yes commit, then step 2"* | the hit counter; S181's baseline corrected |
| 5 | *"why are we still using wiki with the agentic stuff?"* | the planner has no wiki since S178; wiki remains in the game frame and the activity score |
| 6 | *"won't the second pass just use the wiki stuff rather than the first model's plan?… lay out how you currently see the 2 passes"* | checked the code: pass 2 is fed pass 1's stops; only clues, the task-line angle and the country line come from the wiki fetch |
| 7 | *"we don't worry about clues… we don't have free land pins… all we should be doing is comparing openers we can make agentically with the openers we currently make… same location… place name, no other data"* | saved as the probe's scope (memory) |
| 8 | *"yes, drop step 3 and draft spike B"* | §1i drafted |
| 9 | *"lets not stress on numbers… see if we can actually get some openers created… we've not even seen the plans"* | the look, run 1 + control |
| 10 | *"fix the lookup and rerun boston and chicago… the place itself shouldn't be a stop"* | lookup retry, the stop rule; run 2 (all four) |
| 11 | *"commit it, what are your proposed fixes? are we still just doing pass 1… any way of checking if the day is viable"* | `9600c4d`; five proposals; both passes are in use |
| 12 | *"do 1 and 5, add the distance check, skip 4… add the mapkit viability check to the plan… drop the wiki completely… how are we on tokens"* | splitter + calendar fixes, `stop-distance`, §1j; Tavily 105 / 1,000 |
| 13 | *"run the native tests then close the session"* | Native 842/0; this close |

## 1 · Built

- **One research loop** (`researchPlannedStops`, shared): the game and `plan-spike` both call it. `plan-spike` gains `--research` (needs
  `--credit-ceiling`) and `--prompts three`.
- **The hit counter** (§1h step 2), per lookup: fed / unused / empty / failed / capped, serialised on each plan and research session;
  `wend-gen hit-count` re-counts written records. **S181's baseline was inflated twice:** one "paid" search was capped (74 → 73), and 9 of
  97 fed lookups were fed only by a stop `where()` had already named (*Anhui*, *Liepāja*). Corrected: **49 / 73 = 67%**, town given 68%
  vs none 66%: **the town gap was mostly the artefact.** Blind spot kept: a long descriptive stop never appears whole (5 lookups).
- **The town lookup** is retried once; failing twice loses the game as `WHERE LOOKUP FAILED`, never a plan from the state's name.
- **No town as a stop:** pass 1 asks for *"three places to go there"*; `Stop.name`'s guide says *"not the town or city itself"*.
- **A list number is not a sentence end** (`rungSentences`): corpus diff over 15,691 recorded descriptions, 20 moved, 4 dangling list
  numbers gone (Millennium Park's notes among them), 0 new fragments. **Weekdays and months are not names** (`properNames`).
- **`wend-gen stop-distance`**: each planned stop through Nominatim search, counted only when the hit's name matches; km from the pin and
  per leg. A row, never a gate. It caught run 1's 170 km and 285 km stops; the name guard caught the fallback matching *Port Angeles Cafe*
  to *Angeles Taproom*.

## 2 · The look (`docs/test-results/session-183/look-1/`, ignored)

Anchors (drawn by `wend-gen`): Cologne · Boston/South End · Port Angeles · Chicago/Near West Side.

| | run 1 (before fixes) | run 2 |
|---|---|---|
| plans in the right city | 2 of 4 (Boston → Clarksburg SP 170 km; Chicago → Springfield 285 km: a timed-out lookup) | 4 of 4 |
| stops that are the town itself | 3 of 12 | 0 of 12 |
| research on a generic food stop | *"A local café in Springfield"* → The Coffee Hound (right job, wrong city) | *Cologne Brewery* → Früh am Dom |
| laundering by eye | *Port Angeles Cafe* (invented) got town notes and was written as real | none seen |
| credits | 20 | 19 |

**Not matched on context:** the control run fetched its own `itinerary-context.json` (it differs from the agentic run's), so weather and
pins could drift between the sides. Fine for a look by eye; S184's kickoff copies the file first.

**Read (one reader, by eye, n=4):** the openers are readable and in Pip's voice. They are **famous-sights days** (the cathedral, the Tea
Party Ships, the Bean), so easier to guess; main's are neighbourhood listings (SoWa, Maxwell Street, Reissdorf). That difference is what
S184 measures. **Carried as rows:** run 2's Port Angeles opener ends on the ferry to Victoria (Canada), from research on *Olympic National
Park* that answered about the town; Chicago planned no food stop; research notes carry street addresses (not recited; act only if a
batch recites one, user).

## 3 · Decisions (user)

- **The probe's scope is one IF**: same anchor, agentic opener from the place name alone vs main's Apple opener. Clues sync to the agentic
  data later; free land pins and the coverage probe wait (memory `project-agentic-probe-scope`).
- **Not a deal breaker, for later:** a MapKit viability check. **If the arm works, Wikipedia leaves the agentic game entirely** and map pins
  come another way: more days out in different parts of one town, a better game (§1j).
- **The planner app** is a feasibility question after the probe, not a pivot (`planner-feasibility.md`).

## 4 · What S184 inherits

- Three commands in order (S182's note): `agentic-day` on a fresh draw → `agentic-day-research --anchors … --replay-plans … --credit-ceiling`
  → the control on the same anchors. Then `hit-count` and `stop-distance`; the user's blind read decides.
- **A replayed pass 1 carries no credits**, so the research arm has no paid hit rate: compare on `hit_rate`.
- Unacted, carried: the cap is text; Yemen refuses the three-stop line; the band rule reads admin keys; `plan-spike` calls the geocoder
  without the lookup retry (the game has it).
