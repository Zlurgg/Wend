# Session 53 handover — bring the rest of the clues up to standard

> **Cold-pickup for a fresh session** ([[feedback-session-separation]]). Continues the bench clue-tuning
> arc ([`clue-bench-tuning`](../plans/clue-bench-tuning.md)). S52 tuned ARCHITECT (grounding) + LINGUIST;
> this session brings the **remaining** lenses up to standard and fixes what S52's full read surfaced.
> Two-track unchanged: bench game path + clue runners only; harness untouched; one model (E2B).

## The goal

**Get the rest of the clues up to standard, using the previous work, and correct any issues found.**
Not new invention — *apply the mechanisms the opener/clue sessions already proved, and check against
them.* Almost every S52 "problem" turned out to be a **documented floor with a known verdict** — cite
and apply it, don't rediscover it.

## LEARN FROM S52 — the process lesson (read this first, it changes how you read)

S52's early reads were **scripted single-lens extracts** (pull the ARCHITECT clue, string-match it) and
they **gave a false positive**: they reported Aarhus "named a listed building (Rådhuset)" when the full
cell showed **Rådhuset was NOT in its material** — it *confabulated* it and ignored the listed buildings
(*KØN / former City Hall*, *Den Gamle By*). Only reading the **whole cell against the material it saw**
caught it — and the same read surfaced that **FORAGER confabulates the same way** (Aarhus "Europa", not
listed) and that **TRANSIT failed on Sedona** (it listed itinerary stops instead of transit). Scripted
extraction hid all of that.

So, for every decision this session:
1. **Human-read the FULL result — all 4 lenses, every cell, against the material each saw** (the
   `Around you:` / grounding block in the cell's `user_message`). The `_read.py` extractor +
   `READ*.md` file are a **navigation aid, not the verdict** — the load-bearing signal is the
   qualitative read ([[feedback-good-clue-not-no-defects]], #14/#23/#24). Check: *did it name a LISTED
   item? did it narrate the real feature from the note, or confabulate/fall back to a reflex?*
2. **Ground every finding against the prior work** — read the session files / `git log` before calling
   something new. The S52 residuals all had precedents (below). If you think you've found a fresh
   problem, check first.

## What S52 did (the record)

- **LINGUIST (lever 2) — SOLID, keep.** Two tightens (don't name the source language in the gloss; don't
  transcribe a sign that *contains* the place name). Clean across Danish/Hungarian/Japanese/Korean over 3
  batches — words + gloss, no language-naming, no town-name. The S46/S47 data-fired LINGUIST working.
- **ARCHITECT lever 1 — full menu.** `menuForLens(ARCHITECT)` no longer filters out the opener stops
  (the iconic buildings ARE the stops — S52 read: 3/10 rich places were skipping). Reuses S46's
  "don't withhold the locating material" + [[feedback-answer-leak-definition]] (a named landmark is a clue).
- **ARCHITECT grounding lever — the build.** A data-fired **`buildings` channel** (See-type listings
  rendered WITH their descriptions, `name — description`) parallel to FORAGER's `eateries` and TRANSIT's
  `getAround`, so ARCHITECT narrates the *real* distinctive feature from the note instead of the
  shape-word pool. Dropped the "a tower, a dome, a spire…" example list (#16 — it was crystallising).
  Two follow-up fixes: killed the "the note says" meta-echo; forced name-from-list ("only name a
  building that is listed").
- **Result:** where the model uses the note it WORKS (Kobe "pipe structure… 108 m tall"; Gönc "its tower
  is Gothic" from "the nave and the tower are Gothic"). The grounding direction is right — it's the S37
  reserve-grounding/name-first principle extended to the description.
- **State:** committed as the S52 checkpoint (see the S52 dev-log entry / `git log`). Files:
  `harness/Prompts.kt` (ARCHITECT + LINGUIST), `harness/OpenerFixture.kt` (`buildings` + `menuForLens`),
  `harness/WikivoyageFetcher.kt` (`fetchClueEnrichment` buildings channel + `ClueEnrichment`),
  `game/GameSession.kt` + `game/GameState.kt` (thread `buildings`), + tests.

Reads (local, gitignored): `docs/test-results/session-52-clue-arc/` — `READ.md` (batch 1, levers 1+2),
`READ-buildings.md` (batch 2, grounding), `READ-arch-fixes.md` (batch 3, note+name-from-list); raw JSONs
in `raw*/`; extractor `_read.py`.

## What remains (this session's work) — each grounded in prior work

### 1. ARCHITECT gate — apply the S37 TRANSIT precedent (the priority; a KNOWN fix, not new)
The ARCHITECT skips are **gate false-negatives**, not thin places: **Rétság** (Nógrád Castle + 4 churches
+ 3 mansions) and **Sedona** (Chapel of the Holy Cross) skipped, while **Gönc** — same country, same
batch, same kind of material — fired. The ARCHITECT viability gate asks the *model* to judge "is there a
building?" — **this is exactly the model-gate S37 found unreliable for TRANSIT** ("which iconic transit?"
false-negatived Sydney ferry / NOLA streetcar) and **removed** (commit `e4f8312` — *"ungate it; narrate
from data, don't judge from recall"*, [[project-clue-gate-principle]]). **Apply the same move:** stop
model-gating ARCHITECT; fire it data-driven when the `buildings` channel has real content, with an
honest-out in the prompt (like TRANSIT's "if the only ways are walking, say so"). Open sub-question the
data can't yet answer: is the skip the gate saying "no" on a populated list, or the **See-only channel
missing buildings** that live outside `See`? → **make skips diagnosable first** (record the gate's
menu/material on the *skipped* cell — S52 couldn't confirm the cause because skipped cells store no
`user_message`). Decide the gate fix on that evidence (#23).

### 2. The steer × name-first confab tension — CROSS-LENS (ARCHITECT + FORAGER)
The S51 country/region steer (*"prefer what this place is famous for"*) invites the **S31 knowledge-density
bleed** (*"thin knowledge → reach for the famous-but-wrong prior"*) → the model confabulates a famous
*unlisted* item: ARCHITECT "Rådhuset" (Aarhus), FORAGER "Europa" (Aarhus, not listed), and FORAGER
**missed the Buffalo wing that was in the material** ("*the Buffalo chicken wing was invented… here*") to
pick a generic beer. The name-first / reserve discipline (S37: *lenses that select a real reserve item
work; ones that invent → mush*) and the S51 steer are pulling against each other. **Reconcile them** —
harden name-from-list and/or soften the steer so it biases *selection among the listed items* rather than
*recall of a famous one*. Measure, don't thrash (#23). This lifts FORAGER too (its distinctiveness misses).

### 3. TRANSIT — bring to standard (a full-read finding)
Inconsistent: strong on named transit (Kobe *ICOCA / Hankyu / Hanshin*), but **Sedona TRANSIT listed
itinerary stops** (*"I walked to Honanki… I drove to Bell Rock…"*) instead of describing transit — the
S37 "stay strictly on transport" guard slipping on walk/car places. Tighten so it either names distinctive
transit from the Get-around text or honest-outs, never recites the itinerary.

### 4. Re-confirm LINGUIST holds + the parked Māori confab
LINGUIST looked solid this arc, but the **batch-2 Māori confab** (Great Barrier Island: named the
language + confabulated "Aloha") is still open — a base-capacity confab on a minority/indigenous language
the model barely knows. Watch for recurrence; decide whether it needs a guard or is an accepted rare miss.

### 5. Accepted E2B floor — do NOT chase (grounded)
The **grey-stone "[texture] under my [body-part]" gesture reflex** (Aarhus "stone felt cool under my
hand", Danyang "stone walls felt rough under my fingertips") is the **S30/S31 base-model armature** —
S31 classified it an E2B floor (a nudge didn't move it, E4B didn't clear it, S33 AFM = 0 tic). The name
carries the locating work (S37 name-first). PCC clears it. **Don't spend E2B prompt iterations on it.**

## Constraints / method (carried)
- **Reuse-from-openers/clues, don't recreate** — apply the proven mechanisms (S37 gate/name-first/data-fire,
  S31 findings, S46 data-fire, S51 steer, grey-stone-is-floor). Check `git log` / session files first.
- One model (E2B), constrained-RAG #2 name-first/never-invent, [[project-clue-gate-principle]]
  (narrate-from-retrieval, not judge-from-recall), #16 conditions-not-examples, #23 measure-first (never
  commit on one read; batch → full human read → one tweak → re-batch).
- Two-track: bench game path + clue runners only; harness untouched. User drives the device
  ([[feedback-harness-driving]]); prep + read on this side.
- Arbiter: the cheap human good-clue read (default); guesser-eval **explicit-only**
  ([[feedback-guesser-eval-explicit]]).

## How to run + read (the loop)
1. `./gradlew :androidApp:installDebug`, launch Wend, tap **Run baseline batch (×10) (dev)** (`GameScreen.kt`).
2. Pull + clear (move-not-copy): `adb` at `$HOME/Library/Android/sdk/platform-tools/adb`; device dir
   `/sdcard/Android/data/uk.co.zlurgg/files/game-sessions`; land in
   `docs/test-results/session-53-clue-arc/raw/` (gitignored); verify pulled==device count BEFORE `rm`.
3. Regenerate the read: adapt `docs/test-results/session-52-clue-arc/_read.py` (point RAW/OUT at the S53
   dir) → then **human-read the full `READ.md`, all 4 lenses, every cell vs its material** (see the
   process lesson above).

## Read-first
- The S52 dev-log entry (the arc so far) + this handover.
- [`clue-bench-tuning`](../plans/clue-bench-tuning.md) — the arc plan + the reuse-from-openers checkpoint.
- [`session-37-clue-refinement`](../dev-logs/sessions/session-37-clue-refinement.md) — the gate principle
  + name-first + the TRANSIT ungate precedent (commit `e4f8312`).
- [`session-31-opener-refinement`](../dev-logs/sessions/session-31-opener-refinement.md) — knowledge-density
  bleed + the gesture-armature E2B floor.
- Code: `harness/Prompts.kt` (`ClueLens`, `buildClueCellUserMessage`, steer), `harness/OpenerFixture.kt`
  (`menuForLens`, `buildings`), `harness/MultiCandidateClueCellRunner.kt` + the gate (`runGate`,
  `buildLensViabilityUserMessage`), `harness/WikivoyageFetcher.kt` (`fetchClueEnrichment`),
  `game/GameSession.kt` (`generateClue`, `enrichForClues`).
- See [[project-clue-gate-principle]], [[feedback-good-clue-not-no-defects]], [[feedback-answer-leak-definition]],
  [[feedback-ai-driven-choices]], #2, #16, #23.
