# S184 — the paired read: the prose ties, the plan reaches (2026-12-09, `agentic-day`)

> Kickoff: [`session-184-kickoff`](../../plans/archive/session-184-kickoff.md). Plan: [`agentic-day-probe`](../../plans/agentic-day-probe.md)
> §1j. Added: [`planner-feasibility`](../../plans/planner-feasibility.md) §7 (a day sized by time).
>
> **Done:** the kickoff's run, steps 1–4, on a fresh draw of 12; three blind reads (one by the user, three by fresh subagents); the
> wrong-town veto defined by the user; the three vetoes diagnosed. **No code changed.** **46 credits** (14 agentic + 32 research); the
> Tavily account was not read this session. Commits `a4f268e` `9407a63` `8e9cc91` + this close (`1e49beb`), pushed to `origin/agentic-day`.
>
> **Tests:** none ran (no code). `tools/test_totals.py`, every suite dated S183:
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
>
> Next: [`session-185-kickoff`](../../plans/session-185-kickoff.md): **MapKit as step 0, what it costs; then a planner that knows distances.**

## The run (records in the ignored `docs/test-results/session-184/paired/`)

`fm-writer` and `wend-gen` built from `a4f268e`, macOS 27.2.1 (26B131). Anchors drawn by step 1: Bromo-Tengger-Semeru · Yerevan · Dunedin ·
Tokyo/Asakusa · Alexandria · Ixtapa · Fortaleza · Paris · Mexico City/Centro · Parral · Poblet Natural Park · Shimonoseki.

| arm | games | credits | lost |
|---|---|---|---|
| `agentic-day` | 12/12 | 14 (ceiling 40) | 0 |
| `agentic-day-research` (`--replay-plans` step 1) | 10/12 | 32 (ceiling 80) | Tokyo/Asakusa, Fortaleza: `REPLAY MISMATCH` |
| control `seeded-default-joined-past-trim-onway-onefigure-nofigure` | 12/12 | 0 | 0 |

**The control was held:** step 1's `itinerary-context.json` copied in before the run; all three files byte-identical (`cmp`).

**Rows (counted, not gates):**
- **Games lost:** 2, both research replays. Fortaleza: *5 lookups had no recorded answer*. Tokyo: the message prints recorded and replayed
  stop lists that are **identical**, so the comparison or its message is wrong. Carried.
- **Refusals:** 1 research session (Parral, *Site of Pancho Villa's Death*).
- **Hit rate (`hit-count`):** agentic pass 1 paid 12/14 fed (85%), sent 38: fed 27 (71%); research paid 30/32 (93%), sent 71: fed 62 (87%).
  The town split does not apply (see *Tools*).
- **Wrong-town beats (the veto, user's definition below):** **agentic 3 of 12** (Bromo: Trowulan, Ijen; Fortaleza: Jericoacoara, Canoa
  Quebrada; Paris: Provins), **main 0**. Both readers of read 2 found the same three.
- **Debris through pass 1's page grab:** a blog's table of contents fed as Yerevan's Genocide Memorial description; a street address
  (*Sierra Ventanas 700-5*) recited in agentic's Mexico City opener. One each; the address is the user's debris-rule trigger, **from pass 1,
  not research**. Counted, not acted on.
- **Stop distances (`stop-distance`):** many unresolved (Alexandria and Parral 0 of 3; OSM misses), and one false resolution: *Provins*
  matched a Paris shop called *À la ville de Provins*, 2.2 km — the name-match rule lets a business named after a town stand in for the town.

## The reads

**The blind design had to change twice.** Sets of three per anchor leaked: research replays pass 1's plan, so the two agentic openers share
stops and main is the odd one out (the user saw it on Paris). Pairs across two parts leaked the other way (the same agentic text in both).
**Split by the variable instead:** read 1 = agentic vs agentic + research (same plan, truly blind); read 2 = the winner vs main (main
identifiable by its stops; judged as which day makes the better game).

**Read 1 — research adds nothing visible** (n=10). Fresh Sonnet reader: research 5 · agentic 3 · tie 2. The first reader's three-way ranks,
restricted: research 5 · agentic 4 · tie 1. They agree on 7 of 10. The user did not give a read 1 verdict; plain agentic went forward
(research has not earned ~3 credits a game and 2 lost games).

**Read 2 — agentic vs main** (n=12). Fresh reader: **main 8 · agentic 4**, 3 of main's by veto; without vetoes 5–4, two near noise. First
reader: main 10 · agentic 2. They agree on 10 of 12 (main 8, agentic Parral and Shimonoseki). **The user's read: split, not definite.**

**The answer to the one IF:** from coordinates and `where()`, the agentic planner makes openers about as good as main's, not better, and
carries a wrong-town beat on ~a quarter of games where main has none. n=12 steers.

## The user's calls (S184)

- **The wrong-town veto, defined:** the opener is flavour for the guess, not a viable day, so doability never counts. A beat vetoes when it
  is **a separately named destination far enough away that a player who pinned it would miss the anchor**; a neighbour inside the area is
  flavour (Zihuatanejo from Ixtapa, Ueno from Asakusa, Capafonts from Poblet). By eye, km beside it, no threshold set on one batch. In
  [[feedback-recognisable-beats-realistic-route]] and the archived kickoff. Prompted by the two readers disagreeing on exactly these stops.
- **Main vs agentic compares how the day's data is fed, not the prose:** the writer is the same. Main's Wikipedia pins are near-first;
  agentic finds more famous places but reaches further. **Do not give up before trying to control it.**
- **The next architecture:** pin → MapKit places around it with distances (from the pin and each other) → pass 1 plans a day from that →
  pass 2, Pip writes. **MapKit integration and its cost are step 0 of S185.**
- **A day sized by time** (stops fill *x* hours with visit and leg times) is an ideal, not the working setup: noted in
  [`planner-feasibility`](../../plans/planner-feasibility.md) §7 with a 0-credit desk check, not run.

## Why the planner reaches (diagnosed on the three vetoes, from the recorded calls)

The planner's whole input is *"Plan me a day out at {lat}, {lng} for today…"*; `where()` is its only place name. **It never sees where a
candidate stop is.**
- **Paris:** `where()` → *Paris, Ile-de-France, France*; its query *"Paris Ile-de-France France places"* fetched region guides (Versailles,
  Provins). The admin name in the query widened the search.
- **Fortaleza:** Frommers says *"Fortaleza's main attractions are the beaches outside of the city"* (Canoa Quebrada, Jericoacoara). It
  believed the source; nothing let it check distance. It also hit the 8-call cap.
- **Bromo:** the park pin resolves to *East Java, Indonesia*. **It never knew it was at Bromo**, and planned the province.

**Not a knowledge limit: an input one.** Candidates (S185): MapKit places with distances as the input; a finer `where()`; a "within reach"
line only beside a real distance input.

## Tools

- **`wend-gen hit-count` reads `plan-spike` JSONL, not game records** (it threw on a pretty-printed record). This session wrapped each game's
  `opener_cell.agentic` as a line with a blank `locality`, so every plan lands in *no town*: only the totals mean anything. Caveat in
  [`tools.md`](../../notes/tools.md).
- **`stop-distance`'s name match accepts a business named after a place** (*À la ville de Provins* for Provins). Caveat in `tools.md`.

## Carried

- The Tokyo `REPLAY MISMATCH` printing identical lists (a comparison or message defect).
- Pass 1's page grab feeds page structure (a table of contents) and addresses as stop descriptions.
- From S183, unchanged: the cap is text; Yemen refuses the three-stop line; the band rule reads admin keys; `plan-spike` lacks the lookup retry.
