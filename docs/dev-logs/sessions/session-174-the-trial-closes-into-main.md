# S174 — the trial closes into `main`: no-figure kept pending a steer on the default, reach stays off (2026-11-30, `main`)

> Kickoff: [`session-174-kickoff`](../../plans/archive/session-174-kickoff.md). Plan: [`planned-day-trial`](../../plans/planned-day-trial.md) (closed).
>
> **Done:**
> - **The user's call on `APPLE_DEFAULT`:** no-figure only. Reach stays OFF (S167's *no merge* stands).
> - **No-figure is NOT flipped yet.** It was measured on reach only (`…-distanceplan-reach-nofigure` vs reach), and its unregistered cost
>   (end frame 8 → 15) came on that base. *Matched on one axis is not matched*, so S175 runs a paired n=12 steer on the default itself first.
> - **Merged `planned-day` into `main`** with a merge commit (`0eb8a0b`, no squash: the records cite commits; `main` had not moved, all 34 kept).
> - **The docs:** 12 lessons into `lessons.md` (only S173 had a lessons section; the rest are from the session bodies), their triggers into
>   `tuning-rules.md`, one CLAUDE.md rule extended (a reader's base moves with its rubric, S166), the trial's closed questions into
>   `settled.md`, four Apple facts into the verdict, the widened °C row and `looping`'s gap into `tools.md`, five open rows into `carried.md`.
> - **Pushed** `main` (`e59a788..fbcaff1`).
>
> **Commits:** `0eb8a0b` (merge), `fbcaff1` (docs), and this close.
> **Tests:** none ran (no code changed; `main`'s code is the branch's as of S173). `tools/test_totals.py` reports S173's: **954** (29
> `androidApp` + 925 Android-host), **910 Native, 908 JVM, 15 `generator`** (`2026-11-30 12:05–12:06`), js 129 (`2026-11-25`, S165).
>
> Next: [`session-175-kickoff`](../../plans/session-175-kickoff.md): the no-figure steer on `APPLE_DEFAULT`.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"whats your take on this my feeling is 1. but do you think anything else we did holds its value?"* | my take (§1) |
| 2 | *"merge and do the docs now, steer next session"* | the merge, the docs (§2, §3); the steer is S175 |
| 3 | *"okay lets do the push"* | `main` pushed; the remote `planned-day` is stale at `a06951b`, left alone |

## 1 · The take, as given

- **Reach: leave it OFF.** It rides on S163's distance + plan wording, which pushes toward the realistic route S171 ruled second to a
  recognisable place. Its one remaining job, preventing a beat in the wrong town (the only distance veto), has no rate on the default:
  two broken games at S167 (n=15) and one sighting at S171 are findings, not a count.
- **No-figure: yes, but unmeasured on the default.** The mechanism carries (the default also feeds `- N°C now` beside the "not recited"
  line), but the end-frame cost came on reach's base. One flag (`weatherNoFigure = true`) on a new rail beside `…_ONE_FIGURE`.
- **What else holds value, though not as an arm:** the order of the feed plans the day, from the top (S163/S169/S171: the trial's
  largest finding, and it shapes the agentic probe and the clue feed), and three nulls on *how it went* (events are a feed property).

## 2 · The merge

`git merge --no-ff planned-day` on `main`: 60 files, +4,485 / −42. `main` had no commits since the branch, so nothing conflicted and every
trial hash is kept. The arms (`…-distanceplan`, `-reach`, `-went`, `-went-speculate`, `-hook`, `-feedorder`, `-nofigure`) are built and
reachable by name; `APPLE_DEFAULT` is still `DEFAULT.copy(openerRail = V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE)`.

## 3 · The docs, and where each finding went

| finding | home |
|---|---|
| feed order plans the day (top on Apple, last on Bonsai) | `lessons.md`, `tuning-rules.md` *On deciding*, the verdict (feed section + rules) |
| an instruction with no data is a null; distance words move the route | `lessons.md`, `tuning-rules.md` |
| an instrument keyed on the control's feed reads the control (S164, S170) | `lessons.md`, `tuning-rules.md` *On measuring* |
| ask-arms buy register (three nulls) | `lessons.md`, `tuning-rules.md` *Persona discipline*, the verdict |
| re-run a batch whole; overlap scores a copy; category rows miss both ways; pre-register the close | `lessons.md`, `tuning-rules.md` |
| structured calls: canonical JSON | `lessons.md`, the verdict |
| no figure, not "not recited" | `lessons.md`, `tuning-rules.md` (extends S77 → S123), the verdict |
| a reader's base moves with its rubric | `lessons.md`, CLAUDE.md (extends *TWO HUMAN READS*) |
| recognisable > realistic; reach OFF; food; leaks; how-it-went; no-figure pending | `settled.md` |
| widened °C counter; `looping` misses loops | `tools.md` (the other trial instruments were already there) |
| no-figure on the default; end frame; wrong-town rate; `looping`; plan-arm prerequisites | `carried.md` |

**Said out loud:** the lessons for S163–S172 were written from the session bodies at the close, by the session that wrote them up; no
independent reader checked them against the records.

## Carried

- **S175: the no-figure steer on `APPLE_DEFAULT`** (n=12 paired, °C and end frame pre-registered).
- The local and remote `planned-day` branches still exist (remote stale at `a06951b`); the user's call.
- Everything in `carried.md`'s new *planned-day* block.
