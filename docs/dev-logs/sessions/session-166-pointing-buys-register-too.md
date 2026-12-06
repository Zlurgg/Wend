# S166 — point the carry at the fed hooks: pointing buys register too (2026-11-25, branch `planned-day`)

> Kickoff: [`session-166-kickoff`](../../plans/archive/session-166-kickoff.md). Plan, pre-registration and result:
> [`session-166-hook-arm`](../../plans/session-166-hook-arm.md).
>
> **Done:**
> - One arm built OFF from the reach arm: `…-reach-hook`, *"Let something you were given change the plan."*
> - Pre-registered before the batch.
> - A paired n=30 batch, read blind by a different reader from S165's (Sonnet, claim rubric): **FAILS**. The primary row is a null
>   (2 → 4 against a +8 line), and the register (16 → 21) and `stock` (12 → 17) vetoes trip.
> - Three ask-arms have now given three nulls, so how it went is not a prompt lever on this model.
>
> **Tests: 945** (29 `androidApp` + 916 Android-host), **901 Native, 899 JVM, 15 `generator`, 129 js**. `shared`, `androidApp` and
> `generator` ran this session (2026-11-25 12:05). **`game-rules` did not**: its 11:54 dates are S165's close run, and nothing in it
> changed.
>
> **Commits:** `8fe1616` (arm, tests, pre-registration), `743f3ad` (result, with the blind read and its key).
>
> Next: [`session-167-kickoff`](../../plans/archive/session-167-kickoff.md), on `planned-day`.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"start session"* | the kickoff's step, whole: arm, pre-registration, batch, blind read, result |

## 1 · The arm

`TaskStory.TRIM_ON_WAY_PLAN_HOOK` puts `WENT_HOOK` in S165's slot, after the carry. Nothing else changes: the system prompt is
byte-equal, grounding lines kept, and the arm derives from `reachArm()`.

**The wording** is the kickoff's own example, taken as written. It names no kind of hook, because a listed example is an instruction
(S158), and *"the plan"* is `PLAN_DAY`'s noun.

**Tests:**
- `ArmRailsTest`: the arm is the reach arm with only the opener rail changed.
- `StoryArmsTest`: the task is the control's plus the one sentence on every cell, and the system prompt is equal.
- S165's *"no other rail asks how it went"* now keys on `WENT_REACT`'s content rather than on any `went` value. The distance assertion
  admits the new rail.

## 2 · The batch

- **Model:** `fm-writer --info` reported 26B131, the same build as S165.
- **Control:** a fresh `wend-gen --n 30` draw. **The hook arm** replayed its `ab-anchors.json` with `itinerary-context.json` copied in.
  Both arms ran under `caffeinate`, ~27 min each, and both exited 0, 30/30.
- **Wiring, 30/30:** seed, angle, near and reserved pins identical; the system prompt byte-equal; and `user_message` the control's plus
  the sentence, exactly. So no live-fetch drift this time.

## 3 · The read and the result

The blind reader was a Sonnet subagent on a claim rubric (quote each beat, then yes/no per row). The packet showed the feed with the
task paragraph cut, because that paragraph would unblind the arm, plus A/B shuffled with seed 166. The packet, the key, the read and the
builder are saved in `docs/test-results/session-166/hook/read/`.

| row | control | hook | line |
|---|---|---|---|
| clear how-it-went beat | 2 | 4 | +8 **FAIL** |
| story + clue | 1 | 3 | +4 **FAIL** |
| reactions only generic | 16 | 21 | +4 **VETO** |
| `stock` (`day_beats.py`) | 12 | 17 | +5 **VETO** |
| lifted fact as the only beat | 3 | 3 | clear |
| better of two | 10 | 20 | — |

The full table, with the carried counters, all clear, is in the plan doc's §Result.

**My read (unblinded, the second read) agrees in kind:**
- **Narrabri is the one bar beat.** The fed *"slippery when wet"* becomes *"made slippery by the drizzle, so I turned back"*: the feed
  handing over a consequence.
- **Munich** is incoherent: *"I left when the photo-ID request came — someone needed proof"*.
- **Goroka's** wait is real, but it is decorated with an invented bag of greens carried *"not knowing why"*.
- **Every `stock` hit read as real.** Pointing at the feed is read as an invitation to narrate motive, and the motive vocabulary is
  *drawn by* / *pulled me* / *the weight of the day*.

**Said out loud:**
- The pre-registration attributed `stock` to `post_batch_check.py`. The counter of that name is `day_beats.py`'s, which S165 used, and
  that is what was read. `post_batch_check.py`'s end frame moves the same way (9 → 15).
- The reader's register base (16) is far above S165's reader's (9). That is the rubric moving, so absolute counts do not carry across
  sessions; the paired difference does.
- The 20–10 preference (S165: 12–8) rides on paragraphing, and on looping control twins, which no row counts. It is not the bar.

## 4 · Carried

- **New:**
  - The prompt echo (*"what was given"*), 3 of 30.
  - Timetable openers 0 → 4 (*"Finally"*).
  - `post_batch_check.py`'s thin count 1 → 3, under its line.
- **Still carried from S164/S165:** wrong-place far-pin clues, pinless suburbs as mush, clue-side recitation, back-and-forth routes,
  °C recited, the Silk Factory listing.
