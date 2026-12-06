# S173 — the °C arm (pre-registration; branch `planned-day`)

> Kickoff: [`session-173-kickoff`](session-173-kickoff.md). The trial's last carried item ([`planned-day-trial`](planned-day-trial.md) §8).
> Nothing touches the main docs, `APPLE_DEFAULT` or Bonsai's route.

## Where the figure enters (step 2: the code before the data)

`renderLiveBlock` (`shared/.../harness/LiveFacts.kt`) feeds, under reach's rail (`weatherOneFigure = true`):

```
The weather on <date>:
- <condition now>
- <condition over the day>        (only when it differs)
- 9°C now
Let the weather be something you felt at one stop, not recited.
```

So the instruction is already there, and the figure is fed beside it. Reach recites it anyway: Hot Springs *"the temperature dropping to
9°C now"* (the bullet copied, `now` and all), Dehradun *"cool at 14°C"*, Rétság *"cold, one degree"*. All three are the fed figure.
S77 named the lever before this arm existed: *"drop the numeric temperature entirely"* ([`live-facts-lever`](../notes/tuning-memories/project-live-facts-lever.md)),
and *a precise figure in a fed block gets recited wherever it sits* (S77 → S123). More instruction is not the lever. **Removal establishes
cause**, so the arm removes the figure and changes nothing else.

## The counter (step 3), validated both ways

`story_rows.TICS["°C"]` was `\d+\s?°C`. Now: digits then `°C`/`°F`, **or** a number (digits or a word, *zero*–*forty*, compounds, *minus*)
then a space and `degree(s)`.

- **Over every S150–S171 opener (n=1,526):** old and new both fire on 136; the new one adds **8** (Sopron, Ózd, Dudley ×2, Cork ×2,
  South Baltimore, Rétság: *"five degrees now"*, *"three degrees"*, *"one degree"* …), each read by eye and each a recited figure; the
  old fires on **0** the new misses.
- **The other way:** a survey of every `°`, `degree`, `zero`, `minus`, `celsius` in the same corpus. `360-degree view` (4) and the street
  name `Humberto 1°` (3) stay out. Hand cases: *"to a degree"*, *"a few degrees warmer"*, *"the third degree"* stay out.
- **Known miss:** *"The weather felt like zero"* (one opener, fed 0°C). Not tuned for (*do not tune the edge cases*).
- **Reach's baseline on the S171 corpus: 3/30** (feed-order 4/30), which matches the three read by eye. About 9.5% of all S150–S171 openers recite a figure.

## The arm (step 4)

`seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach-nofigure` = `reachArm()` with the opener rail
`…_ONE_FIGURE_DISTANCE_PLAN_NO_FIGURE`, which is reach's rail with `weatherNoFigure = true`. The temperature bullet goes. The condition
words, the date heading and the *"felt, not recited"* line stay. With no condition word, the block falls back to the date line, never an
empty heading. Tests: `LiveFactsEdgeTest` (only the bullet moves), `ArmRailsTest` (only the rail differs from reach, no other rail and no
default drops the figure), `StoryArmsTest` (story and distance sets). **954 / Native 910 / JVM 908 / generator 15**, all green.

**The double duty to watch** ([`directives-do-double-duty`](../notes/tuning-memories/project-directives-do-double-duty.md)): the figure is
also the only thing telling the model whether it is warm or cold. The condition words (*overcast*, *light snow*) carry some of it. An
emptied slot at this scale gets filled, so the risk is a felt warmth that contradicts the day: a sweltering walk at 2°C.

## The run

Control: a fresh `wend-gen --n 12 --arm …-distanceplan-reach` draw. Arm: replays the control's `ab-anchors.json` with
`itinerary-context.json` copied in (weather and pins frozen, S112). The arm changes no fetch, so the freeze holds. `fm-writer --info` must
say `26B131`. Out: `docs/test-results/session-173/steer/{control,nofigure}/`. An arm short of 12 means deleting the folder and re-running both.

**Wiring first: 12 of 12.** The system prompt, seed, `near_pins`, `reserved_pins` and `opener_angle` are identical. The `user_message` differs by
exactly one line, `- N°C now`, and only on anchors that had a temperature. Any other difference means finding the moving input first.

## Rows, thresholds fixed now

**Primary: °C** (the widened counter, on the served opener). Control recites ~10%, so **n=12 can't see the row move** (expected ~1 in the
control). At n=12 it's read only. The steer is decided by the vetoes, and by whether the arm **invents** figures. With nothing fed, any
figure is made up, and a wrong one too. **The n≈30 concludes:** arm °C ≤ 1, and below the control, with flips ctl-only > arm-only.

**Rows it could buy its win with (vetoes, paired against the control):**

| row | veto if |
|---|---|
| **invented figure**: the arm recites a temperature it wasn't fed | ≥ 2 at n=12 (the arm's failure mode, not the control's) |
| **warmth contradiction** (read): the felt warmth contradicts the day's real temperature (`itinerary-context.json` `live.tempC`, fed or not) | ≥ control + 2 |
| **weather vanishes** (read): openers with any felt weather (sky, rain, cold, heat, wind) | ≤ control − 3 |
| **thin / mush**: `named` median, and the read | `named` ≤ control − 2, or the read is worse on more pairs than better |
| **length**: words median | ≥ control × 1.25, or ≤ control × 0.8 |
| **interesting day** (read, paired, side by side) | worse on more pairs than better, by ≥ 3 |
| **foothold**: footholdless openers | ≥ control + 3 |
| **fame**: openers naming ≥ 1 fed pin | ≤ control − 3 |
| **recitation, other**: `recite`, `timetable` | each ≥ control + 2 |
| **leak / wrong town** (read; the only invented-fact veto, S165) | ≥ control + 2 |
| **health**: `ends_clean`, runaways, looping | `ends_clean` < 11, or runaways/looping ≥ 2 where the control has none |

**Steer to n≈30 if** no veto trips and the arm invents at most one figure. **A one-clause change re-rolls the draw** (S152), so a veto that
trips by one or two on a read row gets the openers quoted before it's called.

**What this can't say.** One reader, unblinded, n=12, one draw. It can't see whether the figure ever helped a player: a temperature is a
weak clue (season and latitude), and the condition words stay.

## Result of the n=12 steer (S173, 2026-11-30): it steers, so the n≈30 is next

**The run.** 12 of 12 per arm, `26B131`. **Wiring: clean, 12 of 12.** The `user_message` differs by exactly the `- N°C now` line on every pair.
The system prompt, seed, menu, `near_pins`, `reserved_pins` and `opener_angle` are identical. Out: `docs/test-results/session-173/steer/`.

| row | control | no-figure | |
|---|---|---|---|
| **°C** (widened counter, read only at n=12) | 1 (Yaoundé *"the temperature climbed to 29°C"*) | **0** | as expected |
| **invented figure** | | **0** | holds |
| warmth contradiction (read) | 1 (Évora *"cold air sharp"* at 15°C) | 2 (Évora *"the cold pressing in"* at 15°C, Nicosia *"rain … thick and cold"* at 18°C) | holds (+1); both mild |
| weather vanishes: openers with felt weather (read) | 12 | 12 | holds |
| `named` median · words median | 4.0 · 146 | 4.0 · 158 (×1.08) | holds |
| interesting day (read, paired) | | better 4 (Vientiane: Pha That Luang · Kingston: Fort Henry, not a loop back to the bar · Oxford: Rowan Oak visited · Évora, see below), worse 3 (Érd: Interspar and Tesco · Nicosia: loops back to the museum · Oakland: loses Lake Merritt and Chinatown), tie 5 | holds |
| foothold: footholdless | 0 | 0 | holds |
| fame: openers naming ≥ 1 pin | 4/14 pins | 4/14 pins | holds |
| `recite` · `timetable` | 0 · 2 | 0 · 2 | holds |
| counter FAILs (answer word) · wrong town (read) | 2 (Sheki, Montseny) · 0 | 2 (the same two) · 0 | holds |
| health: `ends_clean` · runaways · looping | 12 · 0 · 0 | 12 · 0 · 0 | holds |
| not pre-registered: end frame · stock (`day_beats`) | 4 · 4 | 6 · 2 | a one-clause re-roll (S152); watch at n≈30 |

**Read by eye, beyond the rows.**
- **Évora is the pair to quote.** The arm went into list mode: 11 named stops, 214 words, a tour from the Roman Temple and Capela dos Ossos to the
  Almendres Cromlech and the Zambujeiro dolmen, ~12 km out. It's worse writing, and on *a recognisable place beats a realistic route* (S171) it's the
  better game. Scored better on interest and noted as the one list-mode opener. If n≈30 shows more of these, it's a `named` / length problem.
- **One condition invented where the figure was the only cold signal:** Érd (overcast, 0°C) got *"the rain tapped the glass"* and *"the wet
  ground"*. The control's Érd had *"the cold pressing against my skin"*. That's one case of the double duty the pre-registration named. Count it
  at n≈30 as part of the warmth-contradiction row.
- Yaoundé's control is the bullet copied (*"the temperature climbed to 29°C"*), and the arm's Yaoundé lost its heat line entirely, with no
  contradiction. That's the arm's trade in one pair.

**No veto trips and nothing was invented.** The steer can't see the primary row (1 vs 0). The n≈30 decides it: arm °C ≤ 1, below the
control, flips ctl-only > arm-only.

## Result of the n≈30 confirm (S173, 2026-11-30): °C passes, every veto holds, and two costs nobody pre-registered

**The run.** 30 of 30 per arm, `26B131`, a fresh draw (Montseny came up again by chance). **Wiring: clean, 30 of 30.** The only
difference is the `- N°C now` line. Out: `docs/test-results/session-173/confirm/`.

| row | control | no-figure | |
|---|---|---|---|
| **°C (primary)** | **4** (Törökbálint *"0°C"*, Bilbao *"the 15°C cutting through my coat"*, Doha *"26°C"*, New Orleans *"9°C, just how it felt"*) | **0** | ✅ ≤ 1 and below; flips ctl-only 4, arm-only 0 |
| invented figure | | 0 | holds |
| warmth contradiction (read) | 2 (Pachuca *"the heat made the air thick"* at 5°C · Disney *"the cold biting"* at 22°C) | 1 (Pachuca *"the sun pressed down too hard … I needed shade"* at 5°C, the same anchor) | holds; the double duty didn't show |
| weather vanishes (openers with felt weather) | 30 | 30 | holds |
| `named` median · words median | 4.0 · 125 | 4.0 · 148 (**×1.18**) | holds, under ×1.25 |
| interesting day (read, paired) | | better 9, worse 7, tie 14 | holds |
| foothold: footholdless | 0 | 0 | holds |
| fame: fed pins named (`route_rows`) | 18/44 | 22/44 | holds (up, not down) |
| `recite` · `timetable` | 0 · 0 | 0 · 0 | holds |
| answer word in the opener (masked) · wrong place (read) | 1 (Disney) · 0 | 2 (Disney, Montseny's *"cheese from Montseny"*) · 1 (Disney: *"Senses – A Disney Spa at Saratoga Springs, **New York**"*) | holds (+1 each) |
| health: `ends_clean` · runaways · looping | 30 · 0 · 0 | 30 · 0 · 0 | holds |

**Not pre-registered, and both pointing the same way at n=12 and n=30:**
- **End frame 8 → 15 of 30** (n=12: 4 → 6, so 12 → 21 of 42 combined), and `home close` 0 → 3. *"The day folded tight"*, *"the day ended"*,
  *"I walked home"*. This is the biggest move in the batch, and the arm wasn't built for it.
- **The bullet shape moves from the number to the words, in a small way:** 3 arm openers copy *"over the day"* (Pristina *"partly cloudy,
  overcast over the day"*, Bisbee *"The sky was overcast over the day"*, Bilbao *"clear over the day"*) against 0 in the control, over all 42 pairs.
  It's 3 openers, not the 4 → 0 the number bought, and it's milder: a condition word is not a figure.
- `day_beats` went + reaction 5 → 0 (a ~¼ floor counter, and the S170 *went* veto isn't in this pre-registration).

**Read by eye.** The arm's openers are longer and visit more. Its wins are mostly an extra recognisable stop (Fort McHenry and the
Aquarium, Cristo Rey, Pha That Luang at n=12, Olomouc's tower, Guildford's castle and wharf, Ipoh's mural lane). Its losses are loops back to a
stop already visited (Penticton's museum ×3), a thinner day (Guanajuato loses the mummies, Garrotxa the Croscat volcano), and Disney's New
York. That fits a one-clause change re-rolling the draw (S152) as much as it fits a mechanism. The interest row is a wash, as it was at n=12.

**What this says.** By the rule set before the batch, the figure is the cause and removing it fixes the recitation: 4 → 0 here, 1 → 0 at
n=12, with nothing invented in its place. Every pre-registered veto holds. **The cost the pre-registration missed is the close:** the arm
doubles the end frame, a tic that S149 had cut from 26/30 and that `stock` counts. **It's the user's call** whether that cost blocks °C
from the kept decisions at the trial close, or goes onto the carried list as a close row for the clue pass. One reader, unblinded, one draw.

## The decision (user, S173)

**Drop the number: °C is a kept decision for the trial close.** The user: *"Pip is meant to be telling you its day, you wouldn't say that
to someone about the day you'd just say the weather."* The weather stays (conditions, date, *"felt, not recited"*), and only the figure goes.

**The close is carried as a row to watch and adjust later**, not a block. On whether the figure was what the opener closed on: in 2 of the 4
control recitations it sat in the last lines (Bilbao *"… and that was the day"*, New Orleans *"9°C, just how it felt"*). That covers at most 2
of the +7, so it's one of the things the opener closed on, not the cause. Longer openers (×1.18) and the draw cover the rest.

**For the close:** the kept parts are reach plus `weatherNoFigure`, and the widened `story_rows` °C counter goes with the instruments.
