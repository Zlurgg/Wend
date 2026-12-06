# S164 — far pins to the clues: the reach arm (pre-registration)

> The planned-day trial, step 1 ([`planned-day-trial`](planned-day-trial.md), branch `planned-day`). The user (S163): *"we can use the
> famous landmarks for clues … rather than part of the opener we serve."* **The opener is fed only the near-pins a day there could reach;
> the far ones go to the clue reserve.** A feed change on the Apple route only; no prompt text changes, nothing is fetched or dropped.

## The arms

| arm | `--arm` | the change |
|---|---|---|
| **control** | `seeded-default-joined-past-trim-onway-onefigure-distanceplan` | S163's best: distance words + the plan sentence |
| **reach** | `…-onefigure-distanceplan-reach` | the same, with `pinsWithinReach`: pins beyond `STOP_FURTHER_KM` (6 km, the *further out* edge) go to the clue reserve, uncapped; S98's split then runs on the near pins as today (`splitOpenerPinsWithinReach`) |

Derived as `distancePlanArm().copy(pinsWithinReach = true)`, tested equal to the control in every other field. The label gains ` reach`.

## The three open questions, answered on S163's records before building (*a deterministic transform needs no batch*)

**1. The cap: distance takes precedence, and the far pins are uncapped.** `CLUE_RESERVED_PINS` limits what the reserve may take *from the
opener*; it protects the opener's floor, which this arm sets aside on purpose (*a constant is a rail too: ask its job*). Uncapped, the reserve
*records* every far pin (S163: 4 of 30 games had more than 3; Carrollton has 7). **It buys the clues nothing extra** (review): the deal leads
its 3 slices of `CLUE_POOL_SIZE = 2` with the first three pins and queues the rest behind the menu fill, so a fourth pin is not dealt with
or without a cap.

**2. A game with no near pin is common, and it is the mush veto's case.** Over **361 unique anchors** (S140–S163 records): the opener has
**no pin at all in 127 (35%)** against 36 (10%) today; **91 (25%) newly lose every pin**. S163's 30: 7 newly pinless (Carrollton, Ózd, Encs,
Vancouver/City Centre, Snowdonia, Taketomi, Dilijan), every one keeping a menu of 8–18 sights. Pins are where the recognisable landmark comes
from (S88), so the read must look at these games specifically. **Not mitigated in code:** feeding the nearest far pin when none is near
puts the impossible day back, and *do not tune the edge cases*.

**3. The clue side: far pins already reach clues, only at the TOWN rung, and the risk is wrong place, not leak.** Of S163's 48 far pins,
17 (control) and 22 (distance + plan) were already fed to TOWN clues, via the unnamed fed pins. None tripped the leak scan. The read is
mixed: rivers as recitation (*"The Rimava flows 83 km long…"*, the Dee *"113 km … to Chester"*), and leads that put Pip somewhere else
(*"the gardens on the island of Ishigaki"* for Taketomi). That is S105b's *fame rises with distance*, which is why leads sort nearest band
first. **Where a game has near pins, the far ones still sort behind them** and the clue side changes little (they stay fresh, since the
opener can no longer name them). **Where it has none — the newly pinless 25% — far pins take every lead** (review): Nearest-first cannot
help when every pin is far, and before, the opener named some and spent them. **So the clue rows are read split by newly pinless vs not.** **A rung check by distance is not available:** TOWN `span_km` is empty on every record, and REGION spans
23–2,500 km where it exists (8 of 30), so a 6–15 km pin cannot be told regional from neighbouring.

**A confound, counted and kept:** the rotation's OLDEST and WATER cells are viable only if the *fed* pins include a monument/site or a body
of water, so moving pins moves the task cell. **14 of S163's 30 games change their viable set** (mostly losing WATER/OLDEST). Pointing
viability at unfed pins would ask about water Pip was not given, so it stays. **The read splits every row by angle changed vs held**
(`opener_angle` is on every record).

## The run

- `fm-writer --info` first (26B131 at S163; a different build is a model change, S132).
- **Control:** a fresh `wend-gen --n 30` draw on the control arm. **reach** replays its `ab-anchors.json` with `itinerary-context.json`
  copied in. The arm changes no fetch, only the split after it, so the freeze holds the comparison (S122's caveat does not apply).
  Out: `docs/test-results/session-164/reach/{control,reach}/`. ~28 min per arm, under `caffeinate`, no `set -e`.
- Then `post_batch_check.py` per arm, `tools/route_rows.py control reach --show`, `story_rows.py`, and the clue trace below.

## Before any row: wiring and the control

1. **30/30 per arm:** system and seed identical. Every recorded `near_pins` entry on reach is ≤ 6 km; `near_pins ∪ reserved_pins` equals
   the control's on every game; `user_message` differs from the control's only in the pin lines (and the task cell where the angle moved).
2. **The control lands in band** — S163's distance + plan on `route_rows.py`: `far` 13/30, `maxkm` median 4.8, `tense` 0; `ends_clean` ≥ 29/30,
   0 runaways. Outside it, find the moving input first.

## The rows, thresholds fixed now

| | the row it is for | adopt if | veto (the row it could buy its win with) |
|---|---|---|---|
| opener | `far` (names an item > 5 km out) | `far` ≤ control − **5**, **or** flips ctl-only ≥ 5 and arm-only ≤ 1 | **mush:** on the newly pinless games, the read finds no recognisable thing in the opener on ≥ **4** more anchors than the control · **thin:** `named` median ≤ control − 2, or a 3-statement opener (S153) on ≥ 3 more anchors · `ends_clean` < 29, runaways or looping ≥ 2 where the control has none · words median ≥ control × 1.25 · opener leaks ≥ control + 2 · tense ≥ 3 · recite ≥ 3 |
| opener | pins named | — | **none: falls by construction.** Read it, don't veto on it |
| clues | far pins fed to served TOWN clues | read, no threshold (expected to rise) | **wrong place:** served clues that put Pip in another named town or island ≥ control + **3** · clue leaks ≥ control + 2 · recitation of a far pin (a length/figure sentence lifted from its description) ≥ control + 3 |

**The clue veto rows are counted separately on the newly pinless games and the rest**, since only the first group's leads change.

**The instruments, validated before the batch:**
- **`tools/route_rows.py`, fixed after review:** it matched names against the *fed* pins only, so on the reach arm a far pin the opener
  still named (from the article or recall) would vanish from `far` on the arm alone, a defect pushing toward the expected answer (S105).
  It now matches the reserve too (`rsv named`; out of `top3`/`named`, in `far`). **Read both ways:** S163's four arms are unchanged (`far`
  23/17/24/13). On a synthetic reach arm (S163's distance + plan records with the far pins moved to the reserve, text untouched) it reads
  `far` **13 vs 13**; the old version read **13 vs 8, 5 control-only flips**, exactly the adopt bar, on identical text.
- **`tools/clue_far_pins.py`** (new): per arm, far pins in the set and fed to the opener, pinless openers, far pins fed to clues by rung,
  served and leaked, `--show` for the read. Reproduces S163: 17 (control) and 22 (distance + plan) far pins fed to TOWN clues. On the reach
  arm *opener fed* must read 0: a wiring check.

**The benefit half is the read**, on the trial's four columns: *planned* (could the day really be done), *what it did where*, *how it went*,
*reactions*. The last two are untouched by this arm and S165's job. Read both arms side by side on the same anchors, the newly pinless
games first.

**n=30 limits:** the control's `far` base is ~13/30, so a drop of 5 is a clear move. Far stops that remain come from menu listings
(not moved) and pins 5–6 km out. A null on `far` would say the remaining far stops were never the pins.

## Carried, to watch in this read

The leak veto (national museums surfacing once the opener is local), food-stop drift, back-and-forth loops, recited temperatures, and the
anchor-vs-menu-centre ruler on district anchors.

## Result (n=30 paired, `b4ec6df`, fm-writer 26B131) — PASSES, no veto tripped

Records: `docs/test-results/session-164/reach/{control,reach}/` (local). **Wiring 30/30:** system and seed identical, pin sets identical,
no reach opener fed a pin past 6 km (`clue_far_pins.py`: *opener fed* 37 → **0**). Angle changed on 6, all explained by the fed pins (a far
pin in the opener's three replaced by a near pin the fame split used to reserve: Belair 13.9 km → River Torrens 2.1 km, so WATER became
viable). **Control off S163's band:** `far` 18 against S163's 13. A fresh draw with more far pins (55 against 48); the pairing within the
pass is the control, and the control is read against itself, not S163.

| row | control | reach | bar | |
|---|---|---|---|---|
| **`far`** (> 5 km named) | 18 | **11** | ≤ ctl − 5, or flips ≥ 5 / ≤ 1 | **PASS** (−7; flips 7 / 0) |
| `far`, angle held / changed | 14 / 4 | 9 / 2 | — | not the angle confound |
| `far`, newly pinless / rest | 6 / 12 | 3 / 8 | — | moves in both |
| `maxkm` median | 6.4 | 3.5 | — | |
| pins named | 30/67 | 18/39 | none (by construction) | |
| `rsv named` (reserve named anyway) | 0 | 3 | — | Wadden Sea (Rømø's region), Göta älv, Glenrock 6.5 km |
| `named` median | 4 | 4 | ≤ ctl − 2 | clear |
| thin (post_batch) | 3 | 2 | ≥ 3 more | clear |
| opener leaks | 1 | 0 | ≥ ctl + 2 | clear |
| `ends_clean` / runaways / looping | 30 / 0 / 0 | 30 / 0 / 0 | | clear |
| words median | 142 | 122 | ≥ × 1.25 | clear |
| tense / timetable / recite | 0 / 3 / 1 | 0 / 0 / 0 | ≥ 3 | clear |
| pinless openers | 4 | 11 | — | 7 newly pinless, as counted beforehand (S163: 7) |
| far pins fed to TOWN clues / served | 24 / 17 | 38 / 27 | read | rises, as expected |
| served clue leaks | 0 | 0 | ≥ ctl + 2 | clear |
| **wrong place** (clue puts Pip in another named town/island) | 0 | **2** | ≥ ctl + 3 | **clear, one short** |
| far-pin recitation (figure lifted from the description) | ~4 | ~5–6 | ≥ ctl + 3 | clear |

**The mush veto, read on the 7 newly pinless games side by side (one reader):** better 2 (London: the control walked out to Richmond Park
13 km and back, reach stays on the Strand; Falmouth: control leaked), level 2 (DC/Brookland, Gimcheon), **worse 3**: Concord is the clear
mush (a shopping centre, golf and a drive-in, out of order: *"ate at the snack bar after the film ended"* at the golf course), Rømø loses
Marsk Tower and goes thin, Bangkok marginal (Dusit Zoo for a tailor). **2 clear + 1 marginal against a line of 4: clear.**

**Wrong place, read in full:** reach — Mataró's *"hermitage in Dosrius, Spain"* (Santuari del Corredor 10.6 km), Falmouth's carousel
*"moved to the island"* (the Flying Horses are on Martha's Vineyard, 11.5 km); borderline, not counted, one each side: Ansan's river *"flows
west into Anyang"*, Concord's Mount Diablo *"south of Clayton"*. **Most far-pin clues read well** (Marsk Tower, Vimanmek, Gunnebo House,
Lindsay Wildlife). The concentration the review predicted is there in kind: in the pinless games far pins now lead (11 of 27 served).

**The four-part read:** *planned* — moves (the far landmark days go: London, Concord's Lindsay Wildlife back-and-forth). *What it did where*
— held. *How it went* and *reactions* — untouched, as expected (S165's step). **Carried:** back-and-forth persists (Bangkok returns to
Benjakiti Park, Concord to Willows); food stops not counted; °C recited 6 → 4.

**Verdict: reach becomes the trial's current best** and S165's control. **Limits:** one reader on the mush and wrong-place rows, and wrong
place sits one short of its line; Concord-style suburbs with only far pins are where the cost lands.
