# S165 — how it went and reactions: asking buys register, not events (2026-11-25, branch `planned-day`)

> Kickoff: [`session-165-kickoff`](../../plans/archive/session-165-kickoff.md). Plan, pre-registration and result:
> [`session-165-how-it-went`](../../plans/session-165-how-it-went.md).
>
> **Done:**
> - Step 1: a count of the two untouched columns over S163 + S164's 180 openers, with an instrument validated both ways.
> - The user's invention decision.
> - Two arms built OFF from S164's reach arm.
> - A paired n=30 batch, read blind: **both arms FAIL**. The primary row is a null (3 / 3 / 4 against a +8 line) and the register
>   veto trips on both.
>
> **Tests: 943** (29 `androidApp` + 914 Android-host), **899 Native, 897 JVM, 15 `generator`, 129 js**. Every suite ran this session
> (2026-11-25 11:54, re-run at the close because the build directory had been cleaned).
>
> **Commits:** `3311f28` (instrument + count), `d21f8ed`, `9275c12` (invention decision), `082cb38` (arms + pre-registration),
> `dec807b` (result), `cb844cc` (next-step correction).
>
> Next: [`session-166-kickoff`](../../plans/session-166-kickoff.md), on `planned-day`.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"start 1"* | step 1: `tools/day_beats.py`, validated both ways, the count |
| 2 | (question) Pip's day yes, place facts no | first invention decision |
| 3 | *"would there be more Pip reactions / actions and events if we allowed for invention?"* | answered: the rule sets the read, not the generation; the prompt's ask is the lever |
| 4 | *"Invented place facts … most as those as you describe them aren't too bad · I think we just allow them, let the model speculate"* · *"the goal of this branch is still … a day out plan to create a more structured story of a day for the geoguesser yes?"* | invention allowed with no veto (wrong-town stays a veto); goal confirmed; memory `feedback-let-the-model-speculate` |
| 5 | *"go ahead"* | the two arms, the pre-registration, the batch |
| 6 | *"can you pick up where we got to"* | resumed after the previous session ended mid-batch |
| 7 | *"ok let me know when it lands"* · *"try again"* | the read, the result, the doc correction |

## 1 · Step 1: the count (no batch)

**`tools/day_beats.py`** labels each sentence of an opener: `went`, `reaction`, `why`, `mood` and `stock`.

- **37/37 planted sentences:** 22 written before the corpus run, 15 taken from the corpus.
- **The other direction, misses:** a blind full read of the 180 openers found that `went` catches only 2 of 9 clear events, so the
  counter is a floor and the read carries every arm's primary row.
- **The first pass fired on the model's tics:** objects *"waiting"*, *"the day folded shut"*, *crowd* as scenery. Those cues were cut.

**What the count found:**
- Across all 180 openers there are 9 clear how-it-went events and one clear reaction: Innamincka's *"the green grass surprised me — so
  alive in the dry stretch"*.
- `stock` (*"drawn by"*, *"I stayed because the warmth pulled me in"*, *"the weight of the day"*) sits in 6–10 of every 30 openers.
- 116 of 180 feeds carry a hook a beat could stand on.

## 2 · The arms

Both derive from `reachArm()`:
- **`-reach-went`:** the task gains `WENT_REACT`, *"Say how it went and what you made of it."*
- **`-reach-went-speculate`:** the same, plus S153's `NO_GROUND` system. That drops *"Stay to what you were given."* and *"If you
  weren't given it, leave it out."*

**Two arms where the kickoff said one, said out loud:** once the user allowed invention, *"leave it out"* became a suspect, and only
removing it attributes it.

Tests pin each arm as its control plus the one change. The S163 test asserting *"no other rail feeds distances"* was widened to admit
the two arms.

## 3 · The run

- **Control:** a fresh draw; fm-writer 26B131, commit `082cb38`.
- **The previous Claude session ended with `went` at 26/30.** Resuming the 4 missing games on their own restarted the angle rotation,
  which is keyed on batch position, so they had another task cell. **The whole arm was re-run (`went-full`). The 26 came back
  byte-identical**: seeded determinism confirmed, and the interrupted run is kept as `went/`.
- **Wiring 30/30.** One moving input: Sheki's Silk Factory listing is a live fetch, not frozen, and gained one clause mid-batch. It is
  recorded and the game is kept.

## 4 · The result: both FAIL

| | control | went | speculate | line |
|---|---|---|---|---|
| clear went/reaction beat (blind read) | 3 | 3 | 4 | +8 |
| story + clue beat | 3 | 4 | 4 | +4 |
| reactions only generic | 9 | 16 | 17 | **veto +4** |
| `stock` | 6 | 13 | 8 | **veto +5 (went)** |
| words median | 149 | 195 | 178 | **veto ×1.25 (went)** |

`far`, leaks, wrong place, invented place, `ends_clean` and tense all stay clear.

New, small tics:
- An echo of the prompt (*"I made of it the clarity after the storm"*), 2–3 per arm.
- Conceit-meta (*"it felt real, not imagined"*), 4 on speculate.

**What it settled:**
- **An ask for reaction buys a voice.** That is the warm-diarist collapse (S2/S4), now measured on Apple, and exactly what *persona =
  appetite, never tone* predicts.
- **The grounding line was not what held the beats back.**
- **The beats that work come from FED hooks in every arm:** Staten Island's closed beach, Zion's closed shuttle, Göttingen's
  hard-to-find path, Cork's bus. Some are lifted facts wearing a beat.

**Limits:** one blind reader, plus my unblinded second read. A 3-vs-4 null does not need a second reader.

## 5 · Process notes

- *"Try again"* followed a turn where I said I would fix the doc and did not make the call. Say-then-do in the same turn.
- **This session's commits carried a `Co-Authored-By` trailer, against the commit-style memory** (no co-author trailer). The close
  commit drops it; the earlier ones are left unrewritten unless the user asks.
