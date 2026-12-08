# S182 — the research pass, built OFF (2026-12-04, `agentic-day`)

> Kickoff: [`session-182-kickoff`](../../plans/archive/session-182-kickoff.md). Plan: [`agentic-day-probe`](../../plans/agentic-day-probe.md) §1d, §1f, **§1h (new)**.
>
> **Done:** all five kickoff items, OFF, **0 credits** (84 of 1,000 used in December, unchanged). `fm-writer` gains a `research` task;
> the generator gains the arm `agentic-day-research`, pass-1 replay from a record (`--replay-plans`) and a batch credit ceiling
> (`--credit-ceiling`); a Tavily 429 is now a HARNESS FAULT. An adversarial review found seven defects behind green tests; all seven fixed.
> Then the user asked for **search hit rate and an activity heatmap**: a baseline from S181's records and a four-step plan (§1h).
> Commit `f025d09`, not pushed.
>
> **Tests** (`tools/test_totals.py`; shared, generator and androidApp ran this session; game-rules did not, untouched):
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-04 13:50
> game-rules:iosSimulatorArm64Test      129 run    0 failed  2026-12-03 13:08
> game-rules:jsBrowserTest              129 run    0 failed  2026-11-25 11:54
> game-rules:jvmTest                    129 run    0 failed  2026-12-03 13:08
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-03 13:08
> generator:test                         30 run    0 failed  2026-12-04 13:50
> shared:iosSimulatorArm64Test          828 run    0 failed  2026-12-04 13:50
> shared:jvmTest                        826 run    0 failed  2026-12-04 13:50
> shared:testAndroidHostTest            843 run    0 failed  2026-12-04 13:50
>
> androidApp 29 + (shared ∪ game-rules) Android-host 972 = 1001 (the headline count)
> Native 957 · JVM 955 · generator 30 · js 129 (each separate, never added in)
> ```
> The last change after this run was Swift only (the `tools: "research"` guard), checked on the binary.
>
> Next: [`session-183-kickoff`](../../plans/archive/session-183-kickoff.md): **the §1h counters, `plan-spike` research, spike B.**

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"whats our next session plan"* | summarised the S182 kickoff |
| 2 | *"yes"* | built items 1–5, adversarial review, fixes, 0-credit smoke test |
| 3 | *"yes commit it"* | `f025d09` |
| 4 | *"we should look at a way of ensuring hit rate (so we don't waste tokens on missed searches) — some kind of heatmap of activity"* | baseline from S181's records; a four-step proposal |
| 5 | *"yes add it to the plan"* | plan §1h, order table rows S183 and S185 |
| 6 | *"commit it with the session close"* | this close |

## 1 · What was built (all OFF)

**`fm-writer` (Swift).** A request's `task` is `"plan"` (default) or `"research"`; anything else is `BAD REQUEST`. A research session gets
`web_search` + `fetch` only, cap 8, and generates `ResearchNotes { notes: String }`. **The task is echoed** (`planner.task`), and a missing or
different echo is a HARNESS FAULT on the Kotlin side (S181's echo pattern, for the new field). A plan request may not ask for the research
tool set (`tools: "research"` → `unknown tools`, checked on the binary). **Tavily 401/403/429/432/433 are HARNESS FAULTs**: before this a
429 came back to the model as *"The search failed"*.

**The arm `agentic-day-research`** = `agentic-day` + `agenticResearch`. After pass 1, one research session per planned stop, sequential,
seed `plan seed + 1 + k`. System: *"You are a helpful assistant that researches places. Use the tools before you answer."* User: *"You're
going to {stop} in {town} today. Find out what there is to do, see, eat or buy there."* **{town} = the zoom-10 locality, else the region.**
The notes go through the listing-debris filter and `capStopDescription`, and are fed under the stop as `· You found out: …`; **a message
without notes is byte-identical to before** (pinned).

**Counted and serialised per session and per record:** `unnoted` (no notes: unfound or refused), `invented_in_notes` (proper names in the
notes that are in no output of that session, and not handed in as the stop or town), `uncleared` (a stop neither pass 1 nor its own
research provenanced; **null on an arm without research**, so a paired table can't read it as "all cleared"), `research_credits`,
`replayed_plan`.

**Replay (`--replay-plans <dir>`, needs `--anchors`):** pass 1 is replayed from the paired batch's record (`opener_cell.agentic`). No record
for an anchor ⇒ `NO RECORDED PLAN`. **A missed replayed lookup, a different plan, or a different fed stop text ⇒ `REPLAY MISMATCH`.** The
paired batch's frozen `itinerary-context.json` is copied into the new `--out`, and refused if missing or different (*matched on one axis
is not matched*: otherwise weather, pins and date would be fetched live beside a replayed plan).

**Credit ceiling (`--credit-ceiling N`, required on an agentic arm, refused otherwise):** checked before each call; a HARNESS FAULT once spent
≥ N. **The session that crosses it runs to its end, and the cap is text, so the overrun is not bounded**: set N with headroom.

## 2 · The review (fresh subagent, diff + plan): seven fixed, one accepted

1. The replay check compared the stop names only; a lookup with no recorded answer could change the fed text under matching names. Now misses, plan and fed text.
2. A research HARNESS FAULT at stop 3 dropped stops 1–2's sessions (their calls and credits). Now kept.
3. `--replay-plans` froze pass 1 but nothing else (the frozen context, above).
4. The ceiling's KDoc claimed a bound it does not have.
5. `uncleared` read 0 without research. Now null.
6. `properNames` joined across newlines and across *"Visit the …"*. Fixed, tested.
7. Swift: a plan request with `tools: "research"` got the research tools. Refused.

Accepted: every record gains `agentic_research: false` and agentic records six default keys (additive; old records still load).

## 3 · Smoke test (0 credits: replay `[]`, `TAVILY_API_KEY` unset)

The research session called `web_search` only, echoed `task: research`, 4 replay misses, 0 credits; the plan path echoed `task: plan`; an
unknown task was refused. **With nothing found, the notes said *"Unable to find specific activities … at Fort Henry"*** — which would be fed
as *"You found out: Unable to find…"*. One artificial case: recorded, not fixed; S183 counts it.

## 4 · Hit rate and the heatmap (user, §1h)

**Baseline over S181's 64 plans, 74 paid searches** (the proxy is new and unvalidated: *fed a stop* = a planned stop's name in the output):
town given 21 of 25 (84%), no town 33 of 49 (67%), all 54 of 74 (~73%). Fetches cost no credits; 14 failed on HTTP errors. **The largest
waste was one plan** (Sturbridge, 63 calls past the cap, 0 credits). **The miss tracks the town, not the planet**, and research always has the town.

**The plan (§1h), each a row before a gate:** (1) an activity score per pin at 0 credits (Wikipedia articles near it; OSM only from a local
grid or a few pins at a time, never an Overpass sweep, S115); (2) a hit counter per call, serialised, run over S181 first and validated both
ways; (3) the heatmap = hit rate × activity in S185's coverage probe; (4) a draw filter on the score, OFF until (3) earns it, guarded against
skipping places research could serve.

## 5 · What S183 inherits

- **`plan-spike` has no research option**; spike B (plan + notes, no writer) needs it.
- **The "Unable to find" notes are fed as a finding.** A row in spike B's read.
- **Spike B's pre-registration must guard both directions** (S181's failure): more notes ⇒ more invented-in-notes; fewer ⇒ thin / unnoted.
- **The paired run (S184) is three commands in order:** `agentic-day` batch → `agentic-day-research --anchors <its list> --replay-plans <its dir> --credit-ceiling N` → the control on the same anchors.
- Unacted, carried: the cap is text (research triples the exposure); Yemen refuses the three-stop line 4 of 4; the band rule reads admin keys.
