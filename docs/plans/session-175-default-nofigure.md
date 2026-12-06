# S175 — the no-figure steer on `APPLE_DEFAULT` (pre-registration; `main`)

> Kickoff: [`session-175-kickoff`](archive/session-175-kickoff.md). Concluded on reach's base at S173 ([`session-173-celsius-arm`](session-173-celsius-arm.md)):
> °C 4 → 0 at n≈30, every veto held, and the stock end frame went 8 → 15 of 30, which nobody had pre-registered. The user's call (S174): no-figure goes to
> the default once it is measured on the default. **The benefit half is concluded. This run checks the COST half** on the default's base, with
> no distance, plan or reach wording. *A cost can ship on one well-exercised run* (S106).

## The arm (step 1)

`seeded-default-joined-past-trim-onway-onefigure-nofigure` = `APPLE_DEFAULT.copy(deterministicSeed = true, openerRail = …_ONE_FIGURE_NO_FIGURE)`.
The rail is the default's `V11_NO_SHORT_NOTE_JOINED_PAST_TRIM_ON_WAY_ONE_FIGURE` plus `weatherNoFigure = true`, with the same system, story,
country lines, felt line, one-figure and no distance. **The control is the default:** `…-onefigure` resolves to `APPLE_DEFAULT` plus the
bench seed, and `ArmRailsTest` pins that both ways. Tests: `ArmRailsTest` (only the rail differs, and nothing of reach rides along; Bonsai's default is
untouched), `StoryArmsTest` (story set, named-arm set), and `LiveFactsEdgeTest` (*only the bullet moves*), unchanged. **955** (29 + 926) / Native 911 /
JVM 909 / generator 15, all green (`tools/test_totals.py`).

## The run

A fresh draw: control `wend-gen --n 12 --arm seeded-default-joined-past-trim-onway-onefigure`. The arm replays the control's `ab-anchors.json` with
its `itinerary-context.json` copied in, so weather and pins are frozen (S112). `fm-writer --info` comes first, and S173's was `26B131`. Out:
`docs/test-results/session-175/steer/{control,nofigure}/`. **An arm short of 12 means deleting both and re-running** (a batch is re-run whole, S165).

**Wiring first: 12 of 12.** The system prompt, seed, `near_pins`, `reserved_pins` and `opener_angle` are identical. The `user_message` differs by
exactly `- N°C now`, and only where a temperature was fed. Any other difference means finding the moving input before reading a row.

## Rows, thresholds fixed now

**The close: a VETO this time** (*pre-register the close on every opener arm*, S173). On the default's own base the end frame has swung
**9–16 of 30 across arms that never touch it** (S162), about ±1.5 at n=12. That spread sets the line:

| row | veto if | then |
|---|---|---|
| **end frame** (`story_rows`, last two sentences) | arm ≥ control + 3 | **not a stop: the n≈30 decides** (kickoff step 4), with the same line scaled (≥ control + 6) |
| **stock** (`day_beats`, openers with ≥ 1) | arm ≥ control + 3 | read beside the end frame, and goes to n≈30 with it |
| `home close` | arm ≥ control + 2 | quote the openers |

At +2 on the end frame (S173's own n=12 move was 4 → 6), the openers' last lines are quoted and the n=12 still stands. That's the line set
before the batch, so it is not moved after it.

**°C:** read only. About 1 is expected on the control at n=12, so the row can't move visibly (S173). **The arm must not invent a figure.**

**Rows it could buy its win with (paired against the control, S173's set without the reach rows):**

| row | veto if |
|---|---|
| **invented figure**: the arm recites a temperature it was not fed | ≥ 2 |
| **warmth contradiction** (read): the felt warmth contradicts the day's `live.tempC` (`itinerary-context.json`, fed or not) | ≥ control + 2 |
| **weather vanishes** (read): openers with any felt weather | ≤ control − 3 |
| **thin / mush**: `named` median, and the read | `named` ≤ control − 2, or the read is worse on more pairs than better |
| **length**: words median | ≥ control × 1.25, or ≤ control × 0.8 |
| **interesting day** (read, paired, side by side) | worse on more pairs than better, by ≥ 3 |
| **foothold**: footholdless openers | ≥ control + 3 |
| **fame**: fed pins named (`route_rows`) | ≤ control − 3 |
| **recitation, other**: `recite`, `timetable` | each ≥ control + 2 |
| **leak / wrong town** (read; the only invented-fact veto, S165) | ≥ control + 2 |
| **health**: `ends_clean`, runaways, looping | `ends_clean` < 11, or runaways/looping ≥ 2 where the control has none |

**Decides:** if no veto trips and the arm invents at most one figure, **the user decides the flip** (kickoff step 4). If the end frame or stock
trips, it goes to n≈30. Any other veto blocks the flip. A read row that trips by one or two gets its openers quoted before it is called (*a one-clause
change re-rolls the draw*, S152).

**What this can't say.** One reader, unblinded, n=12, one draw. The base differs from S173's (no distance or plan wording), so a close that moves
here and did not there, or the reverse, is the base talking.

## Result of the n=12 steer (S175, 2026-11-30): no veto trips, so the flip is the user's call

**The run.** 12 of 12 per arm, `26B131`, `git_commit a0a6019`. **Wiring: clean, 12 of 12.** The `user_message` differs by exactly `- N°C now` on 11
pairs. Cebu City had no temperature fed, so the two prompts are identical and the seeded output is **byte-identical**: the pairing holds, and the
feed line is the only thing that moved. Out: `docs/test-results/session-175/steer/`.

| row | control | no-figure | |
|---|---|---|---|
| **end frame** (`story_rows`) | 6 (Buffalo, Penticton, Cebu, São Paulo, Apsley, Ravello) | **4** (Buffalo, Penticton, Cebu, Ravello) | ✅ holds; it moved down, not up |
| **stock** (`day_beats`) | 4 | **1** | ✅ holds |
| `home close` | 1 (Buffalo) | 2 (Vaals *"I was home"*, Ashikaga *"carried me home"*) | holds (+1, under +2) |
| °C (read only) | 0 | 0 | as expected |
| invented figure | | **0** | holds |
| warmth contradiction (read) | 1 (Werris Creek *"after the heat"* at 14°C) | 1 (Manama *"the air turned sharp"* at 24°C) | holds; both mild |
| weather vanishes: openers with felt weather (read) | 12 | 12 | holds |
| `named` median (`story_rows` · `route_rows`) | 2.5 · 4.0 | 2.5 · 3.0 | holds (−1 on `route_rows`) |
| words median | 130 | 108 (**×0.83**) | holds, near the ×0.8 line |
| interesting day (read, paired) | | better 4 (Vaals: Mellechet, Rott, Boombergweg · Manama: Bab Al Bahrain · Werris Creek: a 60-word control filled out · Ravello: Villa Rufolo), worse 4 (Buffalo: loses Amherst State Park · Penticton: loses the pub stop · Apsley: 61 words · Monterrey: loses Cervecería Cuauhtémoc and the Carta Blanca), tie 4 | holds |
| foothold: footholdless | 0 | 0 | holds |
| fame: fed pins named (`route_rows`) | 18/30 | 16/30 | holds (−2) |
| `recite` · `timetable` | 0 · 1 | 0 · 0 | holds |
| counter FAILs · leaked · wrong town (read) | 3 · 3 · 0 | 3 · 4 (+ Manama *"Bab Al Bahrain"*, leak by fame, accepted S105) · 0 | holds |
| health: `ends_clean` · runaways · looping | 12 · 0 · 0 | 12 · 0 · 0 | holds |
| not registered: `bearing` | 0 | 2 (São Paulo, Werris Creek: *"walked east"*, neither fed) | inside S162's 1–2-per-arm floor |

**Read by eye, beyond the rows.**
- **The close that S173 doubled does not move here.** On reach's base the end frame went 8 → 15 of 30. On the default's base it goes 6 → 4, and stock 4 → 1.
  The base made the difference (*matched on one axis is not matched*), and on this base the S173 cost is not there.
- **The double duty shows up as an invented condition, not as a contradiction:** Ravello (overcast, 11°C) got *"the rain came down soft and heavy"*, and Manama
  (overcast, 24°C) got *"the fog clung to the metal"*. The control invents one too (Ravello *"the fog thickening"*). This is S173's Érd again, mild,
  2 against 1.
- The arm runs a little shorter (×0.83). The losses are the thinner days (Buffalo, Apsley), and Monterrey drops its food stop. The wins add a
  recognisable stop. That fits a one-clause re-roll (S152) as much as it fits a mechanism.

**What this says.** On the default's base, removing the figure costs nothing the pre-registration can see. The close is flat-to-down, every veto
holds, and nothing is invented in place of the figure. The benefit half (°C 4 → 0) was concluded at S173 and the n=12 cannot see it (0 vs 0).
**Kickoff step 4: the user decides the flip.** One reader, unblinded, n=12, one draw.

## The decision (user, S175)

**Flipped:** `APPLE_DEFAULT` now feeds no temperature (`…_ONE_FIGURE_NO_FIGURE`). The `ArmRailsTest` assertion is turned round (the Apple default drops
the figure, Bonsai's does not). The pre-S175 default stays reachable as `seeded-default-joined-past-trim-onway-onefigure`, so **every Apple number before this
commit was taken on the figure-fed default.** 955 / Native 911 / JVM 909 / generator 15, green.

**The invented condition is accepted:** *"random weather is okay — it adds flavor, not ideal but accepted."*

**Owed:** a session on removing the stock close, or trying to (`carried.md`).
