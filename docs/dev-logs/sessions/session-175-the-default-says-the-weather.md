# S175 — the default says the weather: no-figure steered on `APPLE_DEFAULT` and flipped (2026-11-30, `main`)

> Kickoff: [`session-175-kickoff`](../../plans/archive/session-175-kickoff.md). Plan and record: [`session-175-default-nofigure`](../../plans/session-175-default-nofigure.md).
>
> **Done:**
> - **Built the arm OFF** (`a0a6019`): rail `V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE_NO_FIGURE` (the default's rail plus `weatherNoFigure`);
>   arm `seeded-default-joined-past-trim-onway-onefigure-nofigure`, derived from `APPLE_DEFAULT`. The control `…-onefigure` was already pinned
>   equal to the default (bench seed aside).
> - **Pre-registered** S173's rows minus reach's, **plus the end frame and stock as vetoes** (line: control + 3 at n=12, from S162's 9–16/30 spread).
>   A trip sends it to n≈30 and does not block.
> - **Ran the paired n=12** (`6a5a196`): `26B131`, 12/12 per arm, **wiring 12/12**. Cebu was fed no temperature, so its prompts and its seeded output
>   came out **byte-identical** across arms. **No veto tripped:** end frame **6 → 4**, stock **4 → 1**, home close 1 → 2, °C 0/0, nothing invented,
>   interest 4–4–4, words ×0.83 (line ×0.8), pins 18 → 16, `bearing` 0 → 2 (not registered; S162's floor).
> - **The user flipped it** (`e291875`). `APPLE_DEFAULT` feeds no temperature. The `ArmRailsTest` assertion is turned round, Bonsai is untouched, and the pre-S175
>   default stays reachable as `…-onefigure`. `settled.md` no longer says *pending*.
>
> **Commits:** `a0a6019`, `6a5a196`, `e291875`, the close `55d61b1`. **Pushed** (`f94c032..55d61b1`). **Every merged branch was deleted, local and remote**
> (`end-to-end-spike`, `planned-day`, `prototype-llm`, `on-device-model-test`), all checked merged into `main` first, so only `main` is left.
> **After the close (user, *"make sure we can build"*):** the Android debug APK built, the web bundle built and `check_web_bundle.py` passed (50/50 controls),
> the iOS sim app built, and a `wend-gen --n 3` with no arm ran 3/3 with clues on the new default (`…_ONE_FIGURE_NO_FIGURE`, no `°C` fed, none recited).
> **Tests** (`tools/test_totals.py`, all ran this session at `2026-11-30 16:05`): **955** (29 `androidApp` + 926 Android-host),
> **911 Native, 909 JVM, 15 `generator`**. `game-rules` did not run (untouched; its 129 per platform, js included, date from `2026-11-25`).
>
> Next: [`session-176-kickoff`](../../plans/session-176-kickoff.md): the stock close, removed or attempted.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session plan what is it"* · *"ok go"* | the kickoff, run end to end through the read |
| 2 | *"random weather is okay - it adds flavor not ideal but accepted"* | invented conditions (overcast fed, rain written) accepted: `settled.md`, memory |
| 3 | *"removing reach doubled the end figure what does this mean, eg"* | corrected: removing the FIGURE doubled the end frame, and only on reach's base. Examples given (§2) |
| 4 | *"ok - we are owed a session on removing the stock tick (or attempting it) but we can flip it"* | the flip; the stock close is owed (`carried.md`) and is S176 by the user's choice at the close |

## 1 · The steer

The table is in the plan doc. Two things matter beyond the rows:
- **The base mattered.** On reach's base (distance + plan wording) the removal took the end frame 8 → 15 of 30. On the default's base it goes 6 → 4.
  *Matched on one axis is not matched* (S112) held up: the kickoff's reason for the run was the cost question, and that's where the answer came in.
- **The double duty shows up as an invented condition, not a contradiction.** With only *overcast* fed, Ravello got rain and Manama got fog (control: one, Ravello's fog).
  Accepted by the user.

**Instruments:** a scratchpad wiring diff (control vs arm, per anchor: system, menu, pins, angle, seed equal; `user_message` differs only by
`- N°C now`) was checked first on S173's known-clean pair (12/12) and then run on this one. It isn't committed. `post_batch_check` /
`story_rows` / `day_beats` / `route_rows` ran as in S173.

## 2 · What "end frame" is, as explained to the user

A last line that announces the day's end instead of landing on a thing: *"I finished the day with the sound of the water"*, *"That was
the end of the day."*, *"…and the day folded into the quiet."* `story_rows.END_FRAME` counts it over the last two sentences, and
`day_beats` counts `stock` (*"drawn by"*, *"the weight of the day"*). S149 cut it from 26/30, and it has run at roughly a third to a half
of Apple openers since.

## Carried

- **S176: the stock close** (user's choice over the agentic probe). After it come the agentic probe and the clue pass.
- The iOS build was not installed or played on the sim, and no web games were regenerated on the new default.
