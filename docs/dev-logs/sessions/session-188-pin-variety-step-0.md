# S188 — pin variety, built OFF and step 0 run: the moved centre changes the head of main's feed and empties the open arm's (2026-12-14, `agentic-day`)

> Kickoff: [`session-188-kickoff`](../../plans/archive/session-188-kickoff.md). Output: [`pin-variety`](../../plans/pin-variety.md)
> (the code read, decisions 1–4, the build, the review, step 0's read, step 1 pre-registered with its run order).
>
> **Done:** the S187 blind read reported to the user from the two subagent reads (the key left closed); the code read that reshaped
> the kickoff's premise; three decisions from the user; `pinCentre` built OFF on main and `agentic-open -position`; `wend-gen vary-pins`
> and `pin-probe`; an adversarial review (no blocker, three fixes); step 0 on a fresh n=12 × 3 centres (`b5f9306`); step 1's run order
> (`bfdfb6c`); the close (`a2e27e0`). **No model ran; no credits.** Pushed.
>
> **Tests** (`tools/test_totals.py`; shared, generator and androidApp ran this session, game-rules did not, untouched):
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-14 11:51
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-08 11:58
> generator:test                         43 run    0 failed  2026-12-14 11:55
> shared:iosSimulatorArm64Test          901 run    0 failed  2026-12-14 12:11
> shared:jvmTest                        899 run    0 failed  2026-12-14 12:10
> shared:testAndroidHostTest            916 run    0 failed  2026-12-14 12:10
>
> androidApp 29 + (shared ∪ game-rules) Android-host 1045 = 1074 (the headline count)
> Native 901 · JVM 899 · generator 43 · js 0 (each separate, never added in)
> ```
>
> Next: [`session-189-kickoff`](../../plans/archive/session-189-kickoff.md): **step 1, the model batch.**

## The user's calls (S188)

- **Scope:** pin variety on both styles, main and the agentic arm, measured here on the branch. After it: the branch's findings written
  up and merged, most of it kept OFF and separate from main's method so it can be built on (to discuss); MapKit kept as an idea for iOS.
  This session only starts pin variety.
- **After the code read** (decisions 1–3): main's lever is the pin ordering the menu; the agentic arm is `agentic-open -position` only;
  the centre is a random geotagged listing of the article.
- **Step 1 in a fresh session.**

## The code read that changed the premise

The kickoff blamed `jitterRadiusKm = 0.0`. **Main's menu never reads the pin:** it is the article's listings shuffled by
`Random(title.hashCode())` (S86, made deterministic for menu-matched replays, writing off *"the same town twice looks different"*). Main's
near-pins read it weakly: one per category in 15 km, ranked by sitelinks. Only `agentic-open`'s 5 km sights centre on it. So for main,
"move the pin" means nothing unless the pin is allowed to shape the menu: hence decision 1.

## The build

- `ArmRails.pinCentre`, OFF everywhere; arms `pin-centre` and `agentic-open-position-pin-centre`, each its control plus the switch.
- `Anchor.centre` (`PinCentre`: k, point, listing, km from the answer, fallback) and `Anchor.rowKey` (`label#k`); `opener_cell.pin_centre`.
- **Main:** `balanceListings(centre=)` sorts each kind nearest-first after the seeded shuffle (no coordinates last; the round-robin, the
  Eat+Drink cap and the ceiling untouched); near-pins re-fetched at the centre after the frozen context, which stays the answer's.
- **Open arm:** sights fetched at the centre and measured from it; the food stays the shared day's, re-measured from the centre.
- **Seeds key on the row on every arm.** The bench seed is per label: without this, an anchor's three control rows are one game three
  times, and the control would report overlap 1.0 by construction. Rows with no centre key on the label: every prior seed holds.
- **Review (fresh subagent): no blocker.** Fixed: food km from the answer beside a bearing from the centre; centres not distinct by point;
  the probe blind to a dropped category. Carried as rows: the shared food dilutes the open arm's overlap; the empty-list guard counts
  from `list_size`, not lost games; no centre distance cap; a swallowed near-pin failure reads as no pins on the moved arm only; records
  share `anchor_label` three ways.

## Step 0 (no model)

`vary-pins --n 12 --k 3 --seed 1324982078`: 0 fallbacks; centres 0–30 km from the answer (El Malpais, a park, 14–30; Nonsan, 9–15).

| fed list | overlap across centres (median) |
|---|---|
| main's menu, all 18 | 0.79 |
| **main's menu, top 3** | **0.25** |
| main's near-pins (raw) | 0.73 |
| open arm's top 2 sights | 0.44 |

Main's lever moves the head of the feed and mostly reorders the body; an article under 18 listings (4 of 12) feeds the same set in a new
order. The open arm moves and empties: 13 of 36 centres under 2 sights, 7 with none. **The gate passed: a model batch measures something.**
