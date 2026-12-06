# S173 — say the weather, not the number: the °C arm passes and is kept (2026-11-30, branch `planned-day`)

> Kickoff: [`session-173-kickoff`](../../plans/archive/session-173-kickoff.md). Pre-registration and both results: [`session-173-celsius-arm`](../../plans/session-173-celsius-arm.md).
> Plan: [`planned-day-trial`](../../plans/planned-day-trial.md) §8.
>
> **Done:**
> - **Found where the figure enters:** `renderLiveBlock` feeds `- 9°C now` right beside *"Let the weather be something you felt at one stop,
>   not recited."* The instruction was already there, and all three of reach's recitations are the fed figure.
> - **Widened the °C counter** (`story_rows.TICS["°C"]`) to spelled-out figures, validated both ways over 1,526 S150–S171 openers: +8 found,
>   0 lost, `360-degree` and `Humberto 1°` stay out, one known miss (*"felt like zero"*). Reach on S171: **3/30**, as by eye.
> - **Built the arm OFF:** `…-distanceplan-reach-nofigure` = reach with `weatherNoFigure` (the temperature bullet goes, and nothing else).
> - **n=12 steer:** wiring clean 12/12, no veto, 0 invented figures.
> - **n≈30 confirm: °C 4 → 0** (flips 4 / 0), 0 invented, **every pre-registered veto holds.** Unregistered: end frame **8 → 15**, length ×1.18.
> - **The user kept it for the trial close**, and carried the end frame as a row to watch.
>
> **Commits:** `a06951b` (arm, counter, pre-registration), `86a72a6` (steer), `2ec6546` (confirm), `c9c0f00` (the decision), and this close.
> **Tests** (`tools/test_totals.py`, `2026-11-30 12:05–12:06`, all ran this session except js and `game-rules`, which are untouched since
> S165's `2026-11-25`): **954** (29 `androidApp` + 925 Android-host), **910 Native, 908 JVM, 15 `generator`**, js 129.
>
> Next: [`session-174-kickoff`](../../plans/archive/session-174-kickoff.md): the trial closes into `main`.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | the S173 kickoff, steps 1–6 |
| 2 | *"read the n=30 when it lands"* | read: counters, wiring, all 30 pairs by eye |
| 3 | *"so our choices are loss it completely or have it repeat sometimes?"* | no: the weather stays, only the number goes; a coarse warmth word is a third option that isn't needed |
| 4 | *"we can remove the number - Pip is meant to be telling you its day, you wouldn't say that to someone about the day you'd just say the weather … as you said we can carry the close issue to watch and adjust later"* | the arm kept for the close; the end frame carried; memory updated (say it as a person would) |

## 1 · Code before data

Step 2 decided the arm. The instruction not to recite was already in the block, and the figure was fed beside it. So more instruction couldn't
be the lever. S77 had named this exact next step and it was never run: *drop the numeric temperature entirely*. Removing it is also the clean
causal test (*removal establishes cause*).

## 2 · The counter

`\d+\s?°C` → digits then `°C`/`°F`, or a number (digits or a word, compounds, *minus*) then a space and `degree(s)`. Over all S150–S171 openers:
136 both, **8 new-only** (*"five degrees now"*, *"three degrees"*, *"one degree"* …, each read), **0 old-only**. Survey of every `°`, `degree`,
`zero`, `minus` and `celsius` for the other direction. About 9.5% of openers since S150 recite a figure.

## 3 · The two batches

| | steer n=12 (ctl / arm) | confirm n=30 (ctl / arm) |
|---|---|---|
| °C | 1 / 0 | **4 / 0** |
| invented figure | — / 0 | — / 0 |
| warmth contradiction (read) | 1 / 2 | 2 / 1 |
| weather present | 12 / 12 | 30 / 30 |
| words median | 146 / 158 | 125 / 148 |
| interesting day (arm better / worse / tie) | 4 / 3 / 5 | 9 / 7 / 14 |
| end frame (not pre-registered) | 4 / 6 | **8 / 15** |
| copies *"over the day"* (not pre-registered) | 0 / 0 | 0 / 3 |

The double duty the pre-registration feared (the figure as the model's only sense of warmth) didn't show. The only case was n=12's Érd,
with rain invented at 0°C. The cost nobody pre-registered is the stock close. The figure sat in the last lines of 2 of the 4 control
recitations, so it explains at most 2 of the +7. The longer openers and the draw cover the rest.

## 4 · Lessons (for the close; nothing on this branch edits `lessons.md`)

- **A "not recited" instruction beside a fed figure doesn't stop the recitation; removing the figure does** (4 → 0). It adds evidence to
  *a precise figure in a fed block gets recited wherever it sits* (S77 → S123), which until now had only the date's three moves behind it.
- **Pre-register the close.** A removal that changes length moved the stock close more than anything else in the batch, and it wasn't a row.
  It's the S121 rule (*pre-register the row the fix could buy its win with*) on a row nobody thought a weather line could reach.
- **The user's test for a fed fact:** say it the way a person would about their own day (memory: `feedback-opener-picture-not-answers`).
