# S170 — the feed-order arm (pre-registration; branch `planned-day`)

> Plan: [`structured-day-plan`](structured-day-plan.md) §7–§8. Why: [`session-169-position-probe`](session-169-position-probe.md),
> where Apple's plan call took the top of the list (7 of 12 shuffled plans were `S1, S2, S3`). **The user chose this arm at the
> start of S170** over the plan arm. Nothing touches the main docs, `APPLE_DEFAULT` or Bonsai's route.

## The arms

| arm | `--arm` | the change |
|---|---|---|
| **control** | `seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach` | the trial's current best (S164) |
| **feed-order** | `…-distanceplan-reach-feedorder` | the same lines, re-ordered **within each block** by distance band |

`reachArm().copy(feedOrder = true)`, tested equal to the control in every other field; the label gains ` feedorder`.

**The sort (§8, as built).** Bands are `stopDistanceWords`' (close by ≤ 2 km, further out ≤ 6 km, a long way out), then items with no
coordinates. Within the *"Things you saw and did"* block it goes band by band: that band's pins by sitelinks, then its listings in the menu's
own order. The *"Places you could eat and drink"* block is banded on its own, and both headings stay. Nothing is added or removed. It's inert
without distance tags, and the arm's rail has them (tested). `PinPlacement` places nothing under the sort, because the band is the placement.
Code: `buildItineraryUserMessage(feedOrder =)` in `Prompts.kt` and `stopDistanceBand`. The flag is `ArmRails.feedOrder` (`feed_order`).

## What the build checked before any batch

- **Unit tests** (`StopDistanceTest`, `ArmRailsTest`) cover band-by-band order with pins by fame first and no-coordinate items last, food
  banded under its own heading, the same lines as a multiset, OFF byte-identical to the message before the flag, no origin making the flag
  inert, framed pins banded under their own heading, and the arm deriving from reach.
- **The real call site, no model** (`wend-gen` with a stub writer, the S169 method). 4 fresh anchors on each arm: the candidate bullets are
  identical as a multiset on 4 of 4 and re-ordered on 4 of 4. *The arm fires through `GameSession`, not just in the builder.*
- **An instrument defect, found and fixed before the batch.** `tools/route_rows.py` rebuilt the feed order from the record's lists and
  *assumed* pins-then-sights (S88's `FIRST`). On this arm, its `top3` (named items from slots 1–3) would have read the control's slots.
  That's the row this arm exists to move. It now orders by the recorded `user_message` (`fed_order`), and falls back to the lists for
  anything with no bullet. **Validated both ways:** on 406 recorded games S163–S169 the order is identical to the old one, 406 of 406. On 16
  feed-order stub records the order moves on 15 (the 16th is Mexico City, where no listing has coordinates) and bands never go down
  within a block, 16 of 16.

## What the sort does to the feed (deterministic, no model, before the batch)

Stub feeds through the real call site, both arms on the same anchors: the 4 fresh ones above, plus S169's 12 re-run on reach so the two
arms share a fetch. **Two of S169's are excluded: the pin fetch itself drifted between runs** (Munich came back with no pins on one,
Mexico City with one pin against two). That's a moving input, not the sort, and it's why the batch replay copies `itinerary-context.json` in.
The weather lines differ too, an hour apart, and they're excluded from the comparison. **14 pairs, top of the *"Things you saw and did"* block:**

| | reach | feed-order |
|---|---|---|
| the same item in the top 3 | — | **15 of 42** |
| pins in the top 3 | **20** | **5** |
| *close by* items in the top 3 | 10 | 33 |
| anchors whose top 3 holds no *close by* item | — | 3 (Corpus Christi, Três Coroas, Aigüestortes: nothing is close, so *further out* rises) |

**So the sort moves the top a lot, and mostly by demoting pins.** Under reach a further-out pin led the list (pins render first); under the
sort a close listing outranks it. **That makes the fame veto the arm's likeliest failure, not a formality.** Kanazawa's sorted top is
Kenroku-en, Ishikawa Prefectural Museum and Kanazawa Castle (the famous things are close). Quirindi's is an IGA supermarket, a bowling club
and a pharmacy, and Renton's is a shopping centre, a memorial and a theatre. Feed only: what the model does with it is the batch's question.

## Handover (S170 paused mid-batch, 2026-11-26)

**State at the pause:** the arm, the tests (952 / Native 908 / JVM 906 / generator 15), the `route_rows.py` fix and this pre-registration are
committed (`75f8579`). The batch was started from the session and paused with **control at 6 of 12 and feed-order not started**. It ran
as a child of the session, so assume it died.

**Next session, in order:**
1. Count `game-*.json` in `docs/test-results/session-170/feedorder/{control,feedorder}/`. **If either arm is short of 12, delete
   `docs/test-results/session-170/feedorder/` and re-run both arms from scratch.** Never top up a partial control: the draw is
   `wend-gen`'s, and a second draw is not the same anchors.
2. Rebuild the writer (the scratchpad copy is gone): `swiftc -O -parse-as-library tools/fm-writer/fm-writer.swift -o <dir>/fm-writer`, and
   `--info` must say **26B131**. Then `./gradlew :generator:installDist`.
3. Run it (no `set -e`, under `caffeinate`):
   ```sh
   O=docs/test-results/session-170/feedorder; A=seeded-default-joined-past-trim-onway-onefigure-distanceplan-reach
   G=generator/build/install/wend-gen/bin/wend-gen; mkdir -p $O/control $O/feedorder; <dir>/fm-writer --info > $O/host.txt
   caffeinate -i $G --writer apple --fm-writer <dir>/fm-writer --n 12 --out $O/control --arm $A > $O/control.log 2>&1
   cp $O/control/itinerary-context.json $O/feedorder/
   caffeinate -i $G --writer apple --fm-writer <dir>/fm-writer --anchors $O/control/ab-anchors.json --out $O/feedorder --arm $A-feedorder > $O/feedorder.log 2>&1
   ```
   That's about 12 minutes per arm.
4. Read [`reading-results.md`](../notes/reading-results.md), then do the wiring check below and the rows below. **Watch hardest: the fame
   veto and the co-op opener**, where the feed check put pins in the top 3 at 20 → 5.

## The run

- `fm-writer --info` first. The S164–S169 build was 26B131, and a different build is a model change (S132).
- **Control:** a fresh `wend-gen --n 12 --arm …-distanceplan-reach` draw. **Feed-order** replays its `ab-anchors.json` with
  `itinerary-context.json` copied in. The arm changes no fetch, only the order after it, so the freeze holds (S122's caveat doesn't apply).
  Out: `docs/test-results/session-170/feedorder/{control,feedorder}/`.
- Then `post_batch_check.py` per arm, `route_rows.py control feedorder --show`, `day_beats.py`, `story_rows.py`.

## Before any row: wiring

**12/12 per arm.** The system prompt and seed are identical, and so are the `near_pins`, `reserved_pins` and `opener_angle`. The `user_message`
candidate bullets are identical as a multiset and differ only in order. Any other diff means finding the moving input first. An anchor whose
order did not move (no coordinates) is listed, and it is not a pair the arm could change.

## The rows, thresholds fixed now (n=12 steers, n≈30 concludes)

**The claim:** if the top of the list plans the day, a sorted list gives a nearer day with the same story, with no second call.

| | row | instrument | steer toward feed-order if |
|---|---|---|---|
| **primary** | named items from slots 1–3 (`top3`) | `route_rows.py` (fixed) | read only. It is the mechanism check: the model still reads top-down |
| **primary** | `maxkm` median (furthest named stop) | `route_rows.py` | ≤ the control's, **and** lower on more pairs than higher |
| **primary** | `far` (names a fed item > 5 km out) | `route_rows.py` | ≤ the control's, with flips ctl-only ≥ arm-only |
| **primary** | the read's *planned* column (could the day really be done) | the read, side by side | better on more pairs than worse |

**Rows it could buy its win with (vetoes, against the control on the same anchors):**

| row | veto if |
|---|---|
| **fame of named stops**: openers naming ≥ 1 fed pin | ≤ the control's − 3. S167's co-op worry: near listings now outrank further-out pins. Baltimore's Fort McHenry drops out of the top 3 |
| **the co-op opener**: the opener's first named stop is a shop, supermarket, pharmacy or service (one reader) | ≥ the control's + 3. Quirindi's and Sárospatak's sorted tops are a supermarket and a chemist |
| **thin / mush**: `named` median, or the read of pinless openers | `named` ≤ control − 2, or the read is worse on more pairs than better |
| **length**: words median | ≥ control × 1.25 |
| **recitation**: `recite`, `timetable`, °C | each ≥ control + 2 |
| **went beats**: clear events in the read (`day_beats.py` is a ~1/4 floor) | fewer than the control. The sort should not cost the *how it went* column |
| **leak / wrong place**: opener leaks, and a beat in the wrong town (the only invented-fact veto, S165) | ≥ control + 2 |
| **health**: `ends_clean`, runaways, looping | `ends_clean` < 11, or runaways/looping ≥ 2 where the control has none |

**What this steer cannot say.** One reader, n=12, and one draw. It measures the sort against reach, not against the plan arm, whose
second call stays unbuilt. If feed-order steers well, S171 runs the paired n≈30 to conclude, read blind by the user as S167 was.

## Result (S171, 2026-11-27): steers toward feed-order, so the n≈30 is next

**The run.** S170's partial folder (control 12, feed-order 5, killed with the session) was deleted and both arms re-ran from scratch,
per the handover. 12 of 12 each, `26B131`, ~22 minutes. The only failure was Rochester's REGION clue, guardrail-refused in **both** arms.
**Wiring: clean, 12 of 12.** Only `feed_order` differs. The system prompt, `near_pins`, `reserved_pins`, `opener_angle` and the menu are
identical. The bullets are the same multiset, and the order moved on all 12.

| row | control | feed-order | |
|---|---|---|---|
| `maxkm` median | 3.3 | **2.0** | ✅ lower on 5 pairs, higher on 3 |
| `far` | 2 | **0** | ✅ flips: ctl-only 2, arm-only 0 |
| `top3` (read only) | 19/44 | 23/50 | the model still reads top-down |
| *planned* (read) | | better 6, worse 1, tie 5 | ✅ Rochester loses the 5.6 km park, Szob the 13 km lake in another village |
| fame: openers naming ≥ 1 fed pin | 7 | 7 | holds |
| co-op, **as pre-registered** (first stop is a shop or service) | 2 | 5 | ⚠ trips at +3. Counting Ballarat's farmers market as a shop would make it 3 vs 5 |
| `named` median · words median | 4.0 · 159 | 4.0 · 150 | holds |
| recite · timetable · °C | 0 · 1 · 0 | 0 · 0 · 1 | holds. Vall de Boí's recitation went 12 → 33 |
| went beats | `day_beats` 2, read about equal | `day_beats` 0 | holds on the read. The counter is a floor |
| leak / wrong town | 1 + Szob's lake | 1 (Albany *"New York"*) | holds |
| health | 12/12 clean, 0 looping | 12/12 clean, 0 looping | holds |

**The co-op row measured the wrong thing (user, S171).** S167's worry (*"I went to the co-op … rather than I saw the Eiffel Tower"*) is
about a day that gives the player nothing to start guessing from. It isn't about a shop's category. *"If it was I went to the Louvre and after got a
coffee at a cafe (with the cafe just being a generic sounding chain, Starbucks etc) then that's fine."* The category proxy catches stops that
do identify the place (Taüll Orgànics names the village, Maxima is a Baltic chain) and misses generic stops that aren't shops (Hollywood
Tavern, Pizzería Girasoles, Peetri Toll). **Re-scored on the user's meaning, after seeing the batch, and said so:** a generic first stop
8 vs 7, and **openers with no foothold 0 vs 0** (every day in both arms names something a player could start from). The
*interesting day* read comes out about even: worse on Paldiski (three generic shops out of six stops, and *"drank from the tap at Maxima, the
Russian-style borscht"*), Szob (82 words in four one-line paragraphs) and Montevideo (the Palacio Legislativo turned into a mall). Better on
Westerkwartier (a route instead of a return to the same café), Edinburgh and Ballarat. One reader, n=12, one draw: **it steers, and the
n≈30 concludes** ([`session-171-feed-order-confirm`](session-171-feed-order-confirm.md), with the row redefined before that batch).
