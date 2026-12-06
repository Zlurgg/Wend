# S162 — the play's three prompt fixes: pre-registration

> The user played five process-arm games (`docs/test-results/session-162/play/`) and agreed four defects: wall bubbles, recited
> weather, the stock close, invented bearings. **#1 was display only** and shipped (`6abcaf7`, a 60-word bubble limit). The other
> three are in the model's text, so each is an arm, built OFF, paired against one control on one fresh draw. The user ruled out
> limiting sentence length (*"it will impact the prose / expression of the model and push us back to just listing wiki facts"*),
> and S154 ruled out rewriting endings after generation.

## The arms: each is the process arm with ONE thing changed

| arm | `--arm` | the change | why this and not something else |
|---|---|---|---|
| **control** | `seeded-default-joined-past-trim-onway` | the process arm | — |
| **one figure** | `…-onway-onefigure` | weather block feeds `- N°C now` only: no `feels like`, no `high/low` | openers copy the bullets near-verbatim (*"—0°C now, feels like -3°C—"*), 65 of 685 openers S150–S162. Data side, as S77. One figure stays so heat/cold can't contradict the day (S106's frozen rink at 25 °C) |
| **no "then stop"** | `…-onway-nothenstop` | task close *"Close on one detail, then stop — with your last sentence finished."* → *"Close on one detail — with your last sentence finished."* | S153: removing the whole U18 target killed the stock close and cost the focus (story 9 → 5, list 0 → 4). *"then stop"* was never removed alone; termination is still carried by *"with your last sentence finished"* |
| **no "on the way"** | `…-onway-noroute` | carry *"why you went, what happened on the way."* → *"why you went, what happened."* | no route is fed; *"on the way"* still writes a bearing (S153 12 → 7 of 30). S152 found the route phrase also held back the stock close (6 → 11 without it), so the close row is this arm's veto |

Every arm: same system prompt as the control (test-pinned), same seed, same frozen feed. Not built: feeding real directions from
the listings' coordinates (a bigger feed change; it waits on whether the removal is enough), a phrase ban on *"the day ended"*
(enumeration; the model moves to the next phrase), a "don't recite figures" line (S90: the "felt, not recited" wording measured
inert).

## The run

- `fm-writer --info` first; a different build than 26B131 is a model change (S132).
- **Control:** a fresh `wend-gen --n 30` draw. **Each arm** replays its `ab-anchors.json` with its `itinerary-context.json` copied in.
  Out: `docs/test-results/session-162/fixes/{control,onefigure,nothenstop,noroute}/`. About 28 min per arm, ~2 h in all, under
  `caffeinate`. No `set -e` (S121).
- Then `post_batch_check.py` per arm, `tools/play_fix_rows.py control onefigure nothenstop noroute --show`, `story_rows.py`.

## Before any row: wiring and the control

1. **Diff the recorded prompts, 30/30 per arm.** System identical to control. Task differs only by the one span (none for one-figure).
   `user_message` minus the task is identical, except one-figure's weather block, which drops exactly the `feels like` clause and
   the `high/low` line. Seed identical.
2. **The control lands in band** (S159 confirm control, S162 control): temp 2–4, close 15–18, bearing 2–4, `named` median 3,
   `ends_clean` ≥ 29/30, 0 runaways. Outside it, find the moving input first.

## The instrument

`tools/play_fix_rows.py`, **validated both ways before the batch** on S162's control and no-count (every hit read with `--show`)
and on planted sentences: `East Harbor`, `North Beach Festival`, `Aldea Home + Baby`, `Route 66` count nothing; *"walked east"*,
*"from the south"*, *"0°C now, feels like -3°C"*, *"The day ended there"*, *"Then I turned back"* each count. *"I finished at X"* counts
as a close on purpose (the user's *"as I finished the day"*). Its docstring lists what it misses.

## The rows, thresholds fixed now

| arm | moves (the row it is for) | adopt if | veto (the row it could buy its win with) |
|---|---|---|---|
| one figure | `temp` openers | `copied` = **0** (structural: if not 0, the wiring failed) **and** `temp` ≤ control | `temp` ≥ control + 3 (the one figure copied more to fill the gap); the read finds weather contradicting the fed weather in ≥ 2 openers the control has right |
| no "then stop" | `close` | `close` ≤ control − **5** | runaways (> 600 w) or looping ≥ 2 where the control has none; `ends_clean` < 29; `words` median ≥ control × 1.25; `named` median ≥ control + 2 or ≥ 6 named on ≥ 5 more; the read finds list mode or thinness (V6, S153) on ≥ 3 more anchors |
| no "on the way" | `bearing` | `bearing` ≤ **1** with control ≥ 3, or ctl-only flips ≥ 3 and arm-only ≤ 1 | `close` ≥ control + **5** (S152's cost); the read finds the stops unjoined (a stack) on ≥ 3 more anchors; the same length/`named` vetoes as above |

**n=30 limits:** the bearing and temperature rows sit at 2–4 of 30. A drop is weak evidence; a rise is clear. If either base is
under 3 on this draw, that arm is read for **does no harm**, not for the win, and the structural argument (the phrase it reacts to
is gone) carries the benefit half. Not for any arm: a counter win alone. **The read is the benefit half** — the openers beside
the control, story vs list, and does it still use what it is given.

**If two arms pass,** the composite is its own n=30 (S153: *clauses inert one at a time are not inert together*), and no-route's
close veto is read against no-then-stop's result first.

## Result (n=30): no "then stop" and no "on the way" are NOT ADOPTED (nulls). One figure passes "does no harm".

**Run:** `8ba282b`, host 26B131, under `caffeinate`. Control 14:24 → 14:51, one-figure → 15:17, no-then-stop → 15:46, no-route
→ 16:14. **30/30 on three arms; one-figure 29/30:** Tsuyama refused at the opener, *"LanguageModelError: Response may contain
sensitive or unsafe content"*, which ends retries (a NON-GENERATION failure). The control's Tsuyama on the same feed passed. One
anchor, so not a rate (S127), but it's seeded and will likely reproduce. Records in `docs/test-results/session-162/fixes/` (local).

**Wiring: clean.** Each arm's `user_message` equals the control's with its one change applied: **29/29, 30/30, 30/30**, and that
change altered the control's message on every game. System prompt identical and first seed identical on every game.

**Control: partly out of band.** `temp` **0** (band 2–4) and `close` **14** (band 15–18) are below band; `bearing` 3, `named`
median 2, `ends_clean` 30/30 and 0 runaways are in band. The weather row's base is under 3, so one-figure is read for *does no
harm*, as pre-registered.

| arm | temp (copied) | close | bearing | `named` med / ≥6 | leaks | words med / max | `ends_clean` | flips on its row (ctl-only, arm-only) |
|---|---|---|---|---|---|---|---|---|
| control | 0 (0) | 14 | 3 | 2.0 / 2 | 1 | 130 / 186 | 30 | — |
| one figure | 2 (**0**) | 9 | 3 | 2.0 / 1 | 1 | 115 / 183 | 29/29 | temp 0, 2 |
| no "then stop" | 3 (3) | **15** | 2 | 2.5 / 1 | 1 | 129 / 206 | 30 | close 7, 8 |
| no "on the way" | 1 (1) | 16 | **2** | 2.0 / 0 | 2 | 111 / 181 | 30 | bearing 3, 2 |

- **No "then stop": NOT ADOPTED.** `close` 14 → 15 against a required ≤ 9; the flips are 7 and 8, so it is a churn, not a move.
  No veto fired either, so removing it costs nothing measurable, but nothing is earned.
- **No "on the way": NOT ADOPTED.** `bearing` 3 → 2 against a required ≤ 1, flips 3 and 2. Its close veto did not fire (16, ctl 14).
  **Reading the hits:** Lovina's *"followed the path east"* (in three arms) and Praia's *"moved south"* are **fed**
  (*"8 kilometres east of Singaraja"*, *"in the south of Santiago"*). The truly invented bearing is **1–2 per arm on this draw**,
  including the control, which is the floor no arm can be read under.
- **One figure: passes "does no harm".** Its doubled copy (`feels like`, `high/low`) is **0 of 29**, against **4 of 90** across the
  three arms still fed it. Its two hits are the single figure (*"overcast, 3°C now"*, *"-19°C"*). No veto fired: `temp` 2 is
  under control + 3, and the warm-on-a-cold-day check flags 4 against the control's 7, almost all of them warm soup and coffee.
  Guards in line. **Not a demonstrated win** (base 0 on this draw); the benefit half is structural: the line it copied is gone.

**What the batch says beyond the arms:** the **close row swings 9–16 across arms that never touch it** (one-figure moved it
14 → 9 with 11 and 6 flips). The stock close is a property of the draw, and neither phrase removal moves it beyond that spread.
S153's ~45 in 167 holds. The prompt-side levers left are U18's whole target (which costs focus), or acceptance (S154).
