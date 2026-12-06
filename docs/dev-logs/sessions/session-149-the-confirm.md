# S149 — the confirm: joined holds at n=30, and the close was a stated end state (2026-11-13)

> Kickoff: [`session-149-kickoff`](../../plans/archive/session-149-kickoff.md). Arms and S148's cycles:
> [`session-148-story-arms`](../../plans/session-148-story-arms.md) §8. Results (gitignored, local):
> `docs/test-results/session-149/confirm/`.
> **`seeded-default-joined` against shipping, fresh draw, n=30 paired. Every pre-registered row holds; the
> close frame is the cost (26/30).** Then one close cycle (user): **joined-past** drops *"The day is done:"* and
> the frame goes 7/12 → 3/12 with no row worse. **Candidate; its n=30 confirm is next.**

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | The kickoff, in order: the counter, the build, the run, the rows, the read. |

## Before the run

**`tools/story_rows.py` — rewritten, not recovered.** Heading lines, inline `Name —`, name-led paragraphs, and a
new **at-led** row (`At <fed name>,`) reported BESIDE name-led, never inside it: the same stack behind a
preposition, and the place a story arm could hide one. Fed names come from the user message's bullets, which
carry the near-pins; `picked_items` does not (pass-2 Vienna led all three paragraphs on pins). It reads the
RAW text, so a masked heading is visible to it.

**Validated on S148's passes, both directions:**

| pass / arm | S148 recorded | `story_rows.py` | read |
|---|---|---|---|
| 3 · joined | 0 + 0, 1/13 | **0 + 0, 1/13** | match |
| 2 · arc-three | 0/23 | **0/23** | match |
| 3 · arc-three | 2/24 | **2/24** | match |
| 1 · control | 3 + 0, all Bergen | **3 + 0, Bergen** | match |
| 1 · carried | 0 + 2 (blind spot) | **0 + 3** | the masked `███ Raceway —` found — 3 of 3 |
| **2 · control** | **3 + 6, 20/34** | **6 + 9, 27/34** | **all 15 lines and 27 paragraphs checked by hand: S148's lost script undercounted** |
| 3 · control | 6 + 5, 13/28 | 6 + 6, 12/28 | within one |

One false positive found and fixed on the way: `I bought something at **Bóvedas** — …` read as inline.
**The undercount ran against the control**, so S148's margin for joined was wider than recorded, not narrower.

**Build:** iOS rebuilt (commit `9cb7991`); `seeded-default-joined` present in `Wend.debug.dylib` as UTF-16LE,
1 hit, and a nonsense name 0. The sim's leftover records were checked byte-identical to S148 pass 3 (11/11)
before `capture` cleared them.

**`wend-gen --arm <name>`** — optional, through `armRailsNamed`, unknown name refused at parse. No flag still
plays `armRailsNamed(null)`, so what anything plays is unchanged. S139's test used `--arm` as its example
unknown flag; it now uses `--seed`. `generator` 15/15.

## The run

`run_ios_arm.sh pass 30 … seeded-default seeded-default-joined`, seeded, **macOS 27.2 host model via the iOS
27.1 sim**. **Wiring:** system 0/30 + task 0/30 identical (the arm), feed / feed−menu / menu **30/30**.
**Guardrail: 0 losses on either arm** — 30/30 run on both, so every denominator below is 30.

| row (pre-registered) | control | joined | holds? |
|---|---|---|---|
| heading + inline lines | **12 + 30 over 14 anchors** | **3 + 0, one anchor** (Bundarra) | yes — clumped, not a rate |
| name-led paragraphs | 49/90 over 17 (+ at-led 10 over 4) | **4/46 over 2** (+ 0) | yes |
| `named` median (range) | 2 (0–4; 11 below 2) | **3** (1–6; 3 below 2, 2 above 5) | yes — in 2–5 |
| leaks | 4/30 | 2/30 — Vaals, Igls, both also leak on control | yes |
| runaways · `ends_clean` · worst repeat | 0 · 30/30 · 3 | 0 · 30/30 · 1 | yes |
| "home" in the close | 0/30 | 3/30 | yes, low |
| *"the day ended/was done/folded…"* in the last two sentences | 9/30 | **26/30** | **named row — near-constant** |
| paragraphs per opener | 3.0 | 1.5 | reported |
| words median (max) | 104.5 (143) | 124 (226) | reported |

**Tics counted on both arms** (found in the read, so counted after it — not pre-registered): *"I did not eat"*
5 vs 6; *"listed"* (Pip naming the prompt's list — a conceit break) **0 vs 2** (Amsterdam, São Paulo); °C
recited 0 vs 3 (Vaals, Bilbao, Igls). The narrower *"The day ended"* alone is 10/30, matching S148's 7/11.

## The read — all 30 joined openers masked, six control openers paired

**Do I learn what the place is like, and is any line a free answer?**

- **Yes, on almost all of them, and the control cannot do it.** The control is three name-headed vignettes
  that each say a place was damp. Joined walks: Chengdu's buns on the Anshun Bridge → the Tibetan shops →
  the cathedral; Helsinki's Maxim → river → *"the fountain where the statue watched the dark water — Havis
  Amanda"* → Oodi; Saba's fog lifting on the climb to Mount Scenery. Facts arrive as actions, and paragraphs
  no longer open on a name.
- **Broken: 1/30** — **Vancouver** (226w): it stops at Nitobe Memorial Garden three times (*"I stopped at the
  Nitobe Memorial Garden again"*). Repeat-of-stop, which the sentence-repeat counter cannot see.
- **Flawed, not broken:** Bundarra keeps the heading stack (the one structural miss); Hanover inventories by
  negation (*"I didn't eat at … I didn't eat at Pepe's either"*); Amsterdam and São Paulo say *"listed"*;
  Vaals hands the three-country point and recites 7°C (leaks on both arms); Olomouc and Hanover at 6 named
  are walks, not lists, but they are the ceiling.
- **Free answers:** Vaals (tripoint) and Igls are leak-gated cases already shared with the control; nothing
  new that I could see.
- **The close.** *"The day ended there." / "The day folded shut." / "The day was done."* — 26 of 30. One game
  reads fine. Ten in a row read as a template. It does not mislead the player or cost the guess.

**Not blind:** I knew which arm I was reading. The structure rows are mechanical; the read's verdict (*joined
paints a place, the control lists one*) rests on a gap wide enough that I doubt labels moved it, but it is
one reader.

## Decision

**Joined holds**, on every row the kickoff pre-registered. It is the arm for the S150 batch. Open for the user:
**move the default, or pass `--arm`** (moving it changes what the app plays); and **whether the close gets a
steer cycle** before the batch: 26/30 is a template across a 10-game export, but it is not game-costing.

## The user's decisions

| # | the user's words | what was done |
|---|---|---|
| 2 | *"Pass --arm"* | The S150 batch runs `wend-gen --arm …`; `ArmRails.DEFAULT` stays shipping. |
| 3 | *"One steer cycle first"* | The close gets one n=12 cycle before the batch (below). |
| 4 | *"so do we think we can tune off the stock openers / phrases?"* | Counted both arms. The one phrase the PROMPT causes (the close) yes, partly. The model's own register (*"I passed the"* 10→15/30, *"the weight of"* 9/8, *"…my coat as I"* 10/30; 25 of 30 openings `I walked/bought/sat/stood`) is the same on both arms. No repetition penalty, the repeat is ACROSS games, and a phrase ban is enumeration. Levers if wanted: rotate attention (voice is an output), or a batch-level check, which is the user's call. |
| 5 | *"commit then new session for the confirm"* | `dfc87c8`; the S150 kickoff is joined-past's n=30 confirm. |

## Cycle 4 — the close (pre-registered before the run)

**Diagnosis.** Joined's task still says *"The day is done: write it in the past."* (S77, Bonsai: it restored the
arc and the tense after *"head home"* was cut). The control carries it too and closes framed 9/30, because its
three vignettes each end on their own detail; once the opener is ONE arc, the model narrates that end STATE as
its last line — *"The day was done."* Removal is what establishes cause ([[feedback-removal-establishes-cause]]).

| arm | change |
|---|---|
| `seeded-default-joined` | control — the confirmed candidate |
| `seeded-default-joined-past` | task: *"The day is done: write it in the past."* → *"Write it in the past."*; system byte-exact |

**Rows** (fresh n=12, paired; `story_rows.py` + the tic counter above):

| row | joined-past must |
|---|---|
| day-end frame in the last two sentences | **fall well below joined** — the row the arm exists for |
| a frame that just moves (*"I left…"*, *"home"*, a constant last line in another shape) | read for, as S148's home → *"The day ended"* migration did |
| present tense / next-day (`next_day`) | not rise — the tense job the removed words shared |
| heading + inline · name-led | stay ≈ 0 — S77's sentence also held the arc on Bonsai |
| `named` 2–5 · leaks · runaways · `ends_clean` | not worse than joined |

**If it fails** (frame unchanged or migrated to another constant): the close is the arc's own shape, not this
sentence. Carry it as a named defect and run the batch on joined.

### Cycle 4 result (`docs/test-results/session-149/close`, fresh n=12; wiring: system 12/12, task 0/12, feed 12/12)

**Guardrail: 0 losses.** Both arms 12/12.

| row | joined | joined-past |
|---|---|---|
| **end frame, last two sentences** | **7/12** | **3/12** — Port Campbell *"folded into the next"*, Chipping Norton *"folded shut"*, Mexico City *"that was the end"* |
| home close | 0 | 0 |
| `next_day` (picked / any attempt) | 0 / 0 | 0 / 0 |
| heading + inline · name-led | 0 + 0 · 0/22 | 0 + 0 · 0/24 |
| `named` median | 2 | 3.5 |
| leaks · runaways · `ends_clean` | 1 (Coyoacán → *Mexico*) · 0 · 12/12 | same anchor, same leak · 0 · 12/12 |
| °C recited | 1 | 2 (Vall de Boí, Lijiang) |
| words median (max) | 134.5 (248) | 125 (182) |

**Read (all 12 joined-past in full, joined's closes beside them):**
- **The frame falls and does not migrate into a new constant.** Joined-past ends on a detail (Schiermonnikoog's
  bunker, Namadgi's *"the view sharp and real"*), an action (*"turned back toward the valley"*, *"I ate at
  Palmas"*), or the leftover *"day folded"* on 2. Nothing new recurs across endings. All past tense.
- **The removed words did NOT also hold the arc on this model** (S77's worry was Bonsai): structure stays 0 and
  every opener is still a walked day.
- **Flawed:** Vall de Boí lists the resort road's villages (*"Pont de Suert, then Llesp, Barruera…"*) and recites
  °C, a small inventory. Chicago/Uptown walks to Oak Park, a feed fact the same arm shares. Joined's Singapore
  was *"stepped out at dawn… the chill in my bones"* at 26°C, so neither arm is clean.
- **Broken: 0 on either.**

**Decision (delegated tuning call):** **joined-past is the candidate**, as it fixes the close without costing any
row. **It is n=12, a steer,** and *n≈30 concludes*, so it gets its own n=30 confirm against joined before it
becomes the batch arm. That is the next step, before `wend-gen --arm`. If the confirm keeps the frame down with
the structure held, the batch runs on joined-past; if not, it runs on joined, which is already confirmed.

## What this session got wrong

- **The tic rows were counted after the read that found them**, so *"listed"* 0 vs 2 and °C 0 vs 3 are a
  shortlist, not pre-registered results. They are in `story_rows.py` now, so S150 counts them in advance.
- **The read was not blind** (said above), and the cycle-4 read compared joined-past's full text against joined's
  CLOSES only.
- **The end-frame regex is mine and broad** (`ended|done|finished|folded…` in the last two sentences). It
  reproduces S148's narrower *"The day ended"* count (10/30), but the 26/30 headline depends on the broad version.

## Not done

- **joined-past's n=30 confirm** (S150), then `wend-gen --writer apple --arm <winner> --n 15`, G3 review, export 10.
- **The model's own stock register** is unaddressed by design (row 4); read it across the batch's 10 games.
- Carried unchanged: the badge omits the rail; the clue cycle; camera parity and the S145 note row.

## Tests

`tools/test_totals.py`: **867 (29 `androidApp` + 838 Android-host), Native 826, JVM 823, `generator` 15, js 116.**
`shared`, `androidApp` and `generator` ran this session (2026-11-13); `game-rules` is S146's.
