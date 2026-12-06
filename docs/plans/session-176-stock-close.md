# S176 — the stock close, removed or attempted (pre-registration; `main`)

> Kickoff: [`session-176-kickoff`](archive/session-176-kickoff.md). The user (S175): *"we are owed a session on removing the stock tick (or attempting it)"*.
> "Attempted" is an allowed outcome (S154).

## Step 1 — the probe (before any arm)

**Corpus:** every default-base opener there is, **113**: S162 `fixes/onefigure` (29) and `default/batch` (15), S163 `plan/control` (30),
S167 `play/control` (15), S175 `steer/control` (12) and `steer/nofigure` (12). Rails checked per record (`opener_rail` = `…_ONE_FIGURE` or
`…_ONE_FIGURE_NO_FIGURE`, no reach).

**Counters:** `story_rows` end frame **27/113**, home close **13/113**; `day_beats` stock **27/113**.

**All 113 last-two-sentence pairs read by eye.** The shapes of the LAST sentence, counted with a regex written AFTER the read (a shortlist,
unvalidated; one close can carry several):

| shape | ~n | examples |
|---|---|---|
| **"the day" as subject** | 35 | *"the day folded shut"*, *"I knew the day had passed"*, *"the day done"*, *"That was the end of the day."* |
| home / turned back | 30 (inflated: *turned back* is often movement) | *"the path led me home"*, *"I was home."* |
| clean, concrete detail | 27 | *"I finished by buying a map at mARTadero, the metal edges sharp under my fingers."* |
| weather / air as the flat close | 19 | *"The sky stayed heavy above me."*, *"The air stayed heavy."* |
| **"last thing / last detail"** | 15 | *"that was the last thing I felt"*, and literally *"the last detail: the sky stayed overcast"* (Encs, Georgetown) |
| **stop / stay as the close** | 15 | *"I stayed."*, *"I did not move again."*, *"—no more."*, *"I knew I'd seen enough."* |

**The closes echo the prompt.** (1) *"one day going by"* sits in the system (*"Three stops, one day going by."*) and the task, beside
*"come home and jot down the day"* — S149's mechanism. (2) U18 read literally: *"Close on one detail, then stop — with your last sentence
finished"* comes back as *"the last detail:"* / *"the last thing I felt"* and as a narrated stop (*"I stayed there."*).

**Already known, so not run:** the system's *"one day going by"* removed is S153's `-noday` (trim's base, n=12): end frame 3 → 2, day-subject
6 → 4, **weather-flat 0 → 3** — the slot refilled, against a control near the floor. *"then stop"* removed: 16 vs 14 (S162). The whole target
removed: end frame 3 → 0 but story 9 → 5, list 0 → 4 (S153). *"something you saw"*: `saw` echoed 43/60 (S91, Bonsai). Example prose was
discussed and deferred (it is the "attempted" option if both arms null; a constant element becomes the output, S148/S149).

## The arms (step 2) — built OFF, derived from `APPLE_DEFAULT`, one change each

**Control:** `seeded-default-joined-past-trim-onway-onefigure-nofigure` = `APPLE_DEFAULT.copy(deterministicSeed = true)` (pinned by `ArmRailsTest`).

| arm | name | the close (U18) becomes | mechanism tested |
|---|---|---|---|
| control | `…-onefigure-nofigure` | *Close on one detail, then stop — with your last sentence finished.* | |
| **A′ no last** | `…-onefigure-nofigure-nolast` | *Close on one detail, then stop — with **every** sentence finished.* | *"last"* is narrated as *"the last thing I felt / saw"* |
| **B place detail** | `…-onefigure-nofigure-placedetail` | *Close on one detail **of a place you went**, then stop — with your last sentence finished.* | an abstract *"detail"* lands on the day, the weather or a feeling |

A′ (user's pick over re-running `-noday`) keeps the termination S77 measured (`ends_clean` 22/30 → 29/30) without naming a final sentence; the
system's *"finish your sentences"* is untouched. B keeps U18's focus job and its meta word *detail*, and keeps *saw* out (S91).
Tests: `StoryArmsTest` (each arm's task = the control's with exactly one span replaced, on every cell; no `\blast\b` in A′; B adds no `saw`),
`ArmRailsTest` (each arm = the control with only `openerRail` changed; labels differ; built OFF; Bonsai untouched). **957** (29 + 928) /
Native 913 / JVM 911 / generator 15, all green (`tools/test_totals.py`).

## The run (step 4)

`fm-writer --info` first. A fresh draw: control `wend-gen --n 12 --arm seeded-default-joined-past-trim-onway-onefigure-nofigure`; each arm replays the
control's `ab-anchors.json` with `itinerary-context.json` copied in. `26B131` last. Out: `docs/test-results/session-176/steer/{control,nolast,placedetail}/`.
**An arm short of 12 means re-running that arm and its control whole** (S165).

**Wiring first: 12 of 12 per arm.** System prompt, seed, `near_pins`, `reserved_pins`, `opener_angle` identical; the `user_message` differs by exactly
the one close span. Anything else: find the moving input before reading a row.

## Rows, thresholds fixed now

**Primary (benefit) — the stock close, per opener, paired:** an opener is *stock* if ANY of `story_rows` end frame, `story_rows` home close, or
`day_beats` stock fires. Read beside the three rows separately. The end frame swings 9–16/30 across arms that never touch it (S162), ~±1.5 at n=12.

| row | steers if | then |
|---|---|---|
| **stock openers** (union) | arm ≤ control − 3, with net paired flips ≥ 3 | **n≈30** on that arm (both, if both steer — the user picks) |
| end frame · home · `day_beats` stock | read beside it | quote every flip's last line |
| mechanism (shortlist regex, last sentence) | A′: *last thing/detail* falls; B: day-subject + weather-flat fall | explains, never decides |

**A NEW constant last line** (S149's check): a ≥3-word phrase in the last sentence of ≥ 3 arm openers and ≤ 1 control opener — including the
arm's own words (A′ *"every"*; B *"a place"*, *"place you went"*) — is a veto on the benefit: it is the same tic in new clothes. Quote them.

**Vetoes — U18's other job, and the rows the arm could buy its win with (paired against the control):**

| row | instrument | veto if |
|---|---|---|
| **story / list** (read, every pair side by side) | read | list openers ≥ control + 2, or story ≤ control − 3 (S153: 9 → 5, 0 → 4) |
| stacks / name-led | `story_rows` | ≥ control + 3 |
| **recitation** | `post_batch_check` (six-word spans in the user message, flagged ≥ 10) | flagged openers ≥ control + 2, or the arm's max span ≥ control's + 10 |
| `recite` · `timetable` | `route_rows` | each ≥ control + 2 |
| **`named`** (both ways) | `story_rows` · `route_rows` | median moves ≥ 2 either way |
| **length** | words median | ≥ control × 1.25, or ≤ control × 0.8 |
| **thin** | `post_batch_check` | ≥ control + 2 |
| **interesting day** (read, paired) | read | worse on more pairs than better, by ≥ 3 |
| **foothold**: footholdless openers | read | ≥ control + 3 |
| fame: fed pins named | `route_rows` | ≤ control − 3 |
| **health**: `ends_clean`, runaways, looping | `post_batch_check` / `play_fix_rows` | `ends_clean` < 11, or runaways / looping ≥ 2 where the control has none (**A′'s own risk**) |
| **leak / wrong town** (read; the only invented-fact veto, S165) | read + `post_batch_check` FAIL | ≥ control + 2 |

**Decides:** no veto and the primary steers ⇒ n≈30 on a fresh draw, same rows scaled (steer line ≤ control − 6). No steer on either arm ⇒
**attempted**: record the null, and the user chooses between acceptance (S154) and the example-prose arm. A read row tripping by one or two gets
its openers quoted before it is called (S152). **The user decides any flip.**

**What this can't say.** One reader, unblinded, n=12, one draw. The shape regex was written after the read that found the shapes, so it is a
shortlist until validated. A one-clause change re-rolls the draw (S152): a single arm's move against the control is read against the
between-arm spread, which here is two arms wide.

## Result of the n=12 steer (S176, 2026-12-01): `-nolast` vetoed three ways, `-placedetail` on the line → n≈30

**The run.** 12 of 12 per arm, `26B131` before and after, `git_commit 3619915`. **Wiring: clean, 12 of 12 on both.** The `user_message` differs by exactly
the one close span (`your last` → `every`; `+ of a place you went`); system prompt, seed, pins, angle, menu identical. Out: `docs/test-results/session-176/steer/`.
The wiring and primary scripts were validated on S175's pair first (11 `°C` diffs + 1 identical; end 6 → 4, home 1 → 2, stock 4 → 1 reproduced).

| row | control | no last | place detail |
|---|---|---|---|
| **stock openers** (union, primary) | 7 | **0** (cleared 7, new 0) | **4** (cleared 4: Briarcliff, Havana, Iguaçu, Bloomsbury · new 1: Xi'an · **net 3**, on the line) |
| end frame · home · `day_beats` stock | 5 · 0 · 2 | 0 · 0 · 0 | 1 · 0 · 3 |
| new constant last line | | none (no *every*) | none (no *a place*; three *"left …"* closes share no 3-word phrase) |
| story / list (read) | 1 stop-per-line stack (El Malpais) | **~9 stop-per-line stacks** (Havana: seven bare sentences) | 0 new; all stories |
| stacks / name-led (`story_rows`) | 0 · 0/16 | 0 · 0/20 | 0 · 0/14 |
| `named` median (`story_rows` · `route_rows`) | 3.0 · 4.0 | 2.0 · 3.5 | 3.0 · 4.0 |
| **words median** | 124 | **79 (×0.64)** | 135 (×1.09) |
| **thin** (`post_batch_check`) | 2 | **8** | 1 |
| recitation: max span · flagged ≥ 10 | 5 · 0 | 4 · 0 | 4 · 0 |
| `recite` · `timetable` | 0 · 0 | 0 · 0 | 0 · 0 |
| fame: pins named | 15/29 | 13/29 | 13/29 |
| interesting day (read, paired) | | worse on most (thin) | worse 3 (Briarcliff thinner · Copenhagen *"I ate the cup"* · Xi'an loops the South Gate), better 1–2 (Bloomsbury · Webster) |
| foothold: footholdless | 0 | 0 | 0 |
| opener FAIL · wrong town (read) | 4 · 0 | 3 · 0 | 5 (+ Valle de Guadalupe, a fed museum name) · 0 |
| health: `ends_clean` · runaways · looping | 12 · 0 · 0 | 12 · 0 · 0 | 12 · 0 · 0 |

**`-nolast`: VETOED** on length (×0.64), thin (2 → 8) and list (the read). The 7 → 0 is real and it is bought with the body: without *"your last
sentence"* Apple writes one sentence per stop and stops. **`story_rows` cannot see this stack** — each line opens on *"I"*, not a fed name, so
heading/name-led read 0 on nine stacked openers. ⇒ **On Apple, *"with your last sentence finished"* is not only termination: it is what the model
builds the piece towards.** The stock close and the full opener sit on one lever there.

**`-placedetail`: every veto holds, and the primary is exactly on the line** (net 3). By eye the day survives in new words in three closes
(*"the weight of the day settling"*, *"I finished the day by…"*, *"the last echo of the day"*), so the mechanism is partial. Pre-registered ⇒ n≈30.
One reader, unblinded, n=12, one draw.

## Result of the n≈30 confirm (S176): the primary concludes, the fame veto trips by the letter — the user's call

**The run.** 30 of 30 per arm, a fresh draw, `26B131` before and after, `git_commit 1437447`. **Wiring: clean, 30 of 30** — the `user_message` differs by
exactly `+ of a place you went`. Out: `docs/test-results/session-176/confirm/`. Thresholds scaled ×2.5 from n=12 (steer line ≤ control − 6, as registered).

| row | control | place detail | |
|---|---|---|---|
| **stock openers** (union, primary) | 15 | **7** (cleared 13, new 5, **net 8**) | ✅ concludes (≤ 9) |
| end frame · home · `day_beats` stock | 10 · 4 · 6 | 3 · 0 · 4 | |
| `play_fix_rows` close (last sentence, counts *"I finished at"* and *turned back*) | 11 | 9 (flips 9 / 7) | the stricter frame row barely moves: see below |
| **fame: fed pins named** (`route_rows`) | 38/61 | **29/61** (top-3 slots 50 → 40) | ❌ **trips** (line −6 to −7.5); 12 of 14 changed pairs lose a pin, spread not clumped |
| `named` median (`story_rows` · `route_rows`) | 3.0 · 4.0 | 3.0 · 4.0 | holds |
| words median | 112 | 112 | holds |
| thin · stacks · name-led | 4 · 0 · 1/38 | 5 · 0 · 0/42 | holds |
| recitation max · flagged ≥ 10 · `recite` · `timetable` | 3 · 0 · 0 · 0 | 3 · 0 · 0 · 3 | holds |
| opener FAIL · wrong town (read) | 4 · 0 | 5 · 0 | holds |
| `ends_clean` · runaways · looping | 30 · 0 · 0 | 30 · 0 · 0 | holds |
| story / list (read) | all stories | all stories | holds |
| interesting day (read, paired) | | better 6 (Bangkok, Geneva, Gunnedah, Miryang, Moree, York) · worse 5 (Arthur-Pieman, Bilbao, Budapest/South Buda, Mungindi, Petrified Forest) | holds |
| foothold: footholdless | 0 | 0 | holds |

**Fame, against the spread.** The pre-registered line trips, and it is not moved. But one-clause arms with no fame mechanism lost 6–7 pins against their
control at S162 (`-nothenstop`, also a close edit, 45 → 38), and S163's arms 4–11. **−9 is at the edge of what a re-roll does.** The read shows a plausible
mechanism: the control's stock close often sits right after the last, most recognisable stop (*"I finished at St Stephen's Presbyterian Church… The day
folded shut."*), and a close aimed at *a place you went* tends to end on a listing or a sight instead.

**What the close became, by eye.** The S149 day frame mostly goes: about 13 of 30 control last lines frame the day's end, 4 on the arm (Ashford, Santa Fe,
Budderoo, Zalaegerszeg). **Part of it relocates into a flat stop on a place**: *"I finished there."* ×2 (Budaörs, Gunnedah), *"I finished the last bite"* ×2,
*"I stayed at Kopaszi dam."*, *"—no more."*, *"I did not speak. The silence stayed."* No ≥3-word phrase reaches 3 openers, so no constant-line veto; by eye
the stock goes from ~19/30 to ~12/30, not 15 → 7. `play_fix_rows`' 11 → 9 is that relocation (it counts *"I finished at X"* on purpose).

**What this says.** *"of a place you went"* removes most of the day-end frame on Apple at n≈30, costs nothing on length, `named`, story, thinness, recitation
or health, and leaves a flatter *"I finished there."* in some of the slot. It costs recognisable pins at the edge of the re-roll band. **The user decides
the flip**; acceptance (S154) and leaving it OFF are both on the table. One reader, unblinded, one draw per n.

## The decision (user, S176)

**Left OFF; the stock close is accepted.** *"leave it off, accept the stock close"* — after the read: `-placedetail` gives a better last line on balance,
a wash on the body, and trades away recognisable pins, which the game runs on (S171). Both arms stay built and reachable by name; `APPLE_DEFAULT` is
unchanged. **Attempted, the allowed outcome** (kickoff). The close stays a pre-registered row on every opener arm (S173), never a target to tune.
