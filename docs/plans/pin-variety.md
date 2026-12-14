# `pin-variety`: a moved search centre per game, on main and on `agentic-open` (S188)

> Decided with the user in S188's opening, before any build. Kickoff: [`session-188-kickoff`](archive/session-188-kickoff.md).
> Branch `agentic-day` (user, S188: measured here, on both styles, before the branch's findings are written up and merged).
> **Built OFF.** The question: **does moving the search centre within the town make an anchor's games differ, without buying it
> with wrong town or mush?**

## What the code does today (read S188, before deciding)

- **The answer and the pin are one point**: `RandomWikivoyageAnchorPicker` returns the article's `{{geo}}` with `jitterRadiusKm = 0.0`
  (`AnchorPicker.kt:85`, since S16).
- **Main's menu ignores the pin.** It is the article's listings, `balanceListings` round-robin across kinds (Eat+Drink capped at 2,
  ceiling 18), each kind shuffled by `Random(title.hashCode())` (`WikivoyageFetcher.kt:103`, S86: made deterministic so a re-run
  is menu-matched; S86 wrote off *"the same town twice looks different"* as a property nothing depends on). **This is where main's
  sameness comes from**, not the jitter: a rich article feeds the same 18 lines in the same order every game.
- **Main's near-pins see the pin weakly**: one per Wikidata category inside 15 km, ranked by sitelinks (`NearPin.kt:416`). A centre
  moved inside a town moves the disc's edge; the famous items that win their category stay inside it.
- **`agentic-open`'s sights list centres on the pin**: near-pins at 5 km, and `-position` takes the top two. A moved centre does
  change its day, and can empty it (S187: 0–5 sights per place; an empty list is where the planner invents stops).

## Decisions (user, S188)

1. **Main's lever: the pin orders the menu.** With a centre, each kind is ordered **nearest-first from the centre** instead of the
   title-seeded shuffle; listings with no coordinates follow, in the seeded order. The round-robin, the Eat+Drink cap and the ceiling
   are unchanged, so the kind mix holds and only *which* listings make the 18, and their order, move. (S169/S170: the model plans
   from the top of the feed, so order is the lever.) **Main's near-pins are fetched at the centre** too, at their own 15 km.
2. **The agentic arm: `agentic-open -position`**, its 5 km sights fetched at the centre. `-planner` is not run (S187: it plans from
   the top where it has a choice and invents where it has none). The Wikivoyage menu it shares stays main's fixed one, so its pair
   isolates the sights.
3. **The centre is a random geotagged listing** of the anchor's own article (any parsed listing with `lat`/`long`): in town, on land,
   and scaled to the town's own spread. Its distance from the answer is recorded per game. **An article with fewer geotagged
   listings than the draw needs plays the fixed pin, counted** (never hidden).
4. **The answer does not move.** The game still scores against the article's `{{geo}}`; weather stays on the answer (town-wide, and
   moving it would add a moving input to every pair).

## Build (OFF; one factory, S111)

- **`ArmRails.pinCentre`** (default off on both routes): when on, the fetcher takes the anchor's `centre` for the menu order and the
  near-pins (main), or the sights (`agentic-open`). Off ⇒ byte-identical to today; a test pins that.
- **The centres are drawn before any arm runs**, like `settle-pins`: a `wend-gen vary-pins` step reads the drawn anchors' articles
  and writes the list with **3 centres per anchor** (seeded, recorded), each row keyed `label#k` so the freeze cannot collide (S187
  review 5). Every arm replays that one list: paired by centre.
- Recorded per game: the centre, its km from the answer, its source listing, the menu as fed (already recorded), the sights list.

## Built (S188)

- `ArmRails.pinCentre`, OFF on every default; arms **`pin-centre`** (the Apple bench control + the switch) and
  **`agentic-open-position-pin-centre`** (`agentic-open-position` + the switch). `Anchor.centre` (`PinCentre`) and
  `Anchor.rowKey`; `opener_cell.pin_centre` on every record. `wend-gen vary-pins` and `wend-gen pin-probe`.
- **Seeds key on the row on every arm** (`stableSeedFor(anchor.rowKey)`): the bench seed is per label, so without it an
  anchor's three control rows would be one game three times. A row with no centre keys on its label: every prior seed holds.
- **Frozen on the label, so the moved arm pairs with its control:** the weather, place and the open arm's food
  (`itinerary-context.json`, `open-day.json`); main's centred near-pins and the open arm's centred sights are fetched per
  row and not frozen. The moved arm runs second, `--pair-with` the control's batch.

**Review (fresh subagent on the diff + this doc, S188): no blocker.** Acted on: the open arm's shared food is re-measured
from the centre (it gave km from the answer and bearing from the centre); centres distinct by point as well as by name; the
probe counts dropped categories and survives a failed fetch, and reports `-position`'s top 3 as well as its top 2.
**Carried into the read** (rows, not fixes):
- **Food dilutes the open arm's overlap:** both open arms play the one shared food stop, so stop overlap is read on the
  sights alone as well as on all stops. The food can sit past 5 km of a moved centre.
- **The empty-list guard is counted from `open.list_size`**, not from lost games: the shared food keeps a 0-sight centre
  playing a food-only day.
- **No distance cap on the centre** (none earned): the centre's km is the column wrong town is read against. Step 0's
  draw: 0–30 km, the far end a park (El Malpais, 14–30 km) and a city-county (Nonsan, 9–15 km).
- **A swallowed near-pin failure reads as "no pins" on the moved arm only** (the context fetch catches it): the per-row
  pin count is in the log and the record; read it before the mush row.
- **The probe's near-pins are the raw ranked list** (the game also dedupes them against the menu and reserves the head for
  the clues): an upper bound on what moves.
- **Records share `anchor_label` three ways:** any reader keys them on `opener_cell.pin_centre.k` too.

## Step 0: does the lever move the input? (no model; a deterministic transform needs no batch, S125)

Over the drawn anchors × 3 centres, fetch only and compute:
- **main:** fed-menu overlap across an anchor's 3 centres (Jaccard of the 18; and of the top 3, which the opener reads first) against
  the fixed menu's 1.0; the share of each article's listings with coordinates;
- **`agentic-open`:** overlap of the top-2 sights across centres; **sights list size per centre** (0, 1, 2+), against the same at
  the answer;
- the centre's km from the answer (spread by town size).

If the fed lists barely move, the model batch measures nothing: stop and say so.

### Step 0, read (S188; `docs/test-results/session-188/step0/`, ignored)

`vary-pins --n 12 --k 3 --seed 1324982078`: 12 fresh anchors, 36 rows, **0 fallbacks** (every article had ≥ 3 geotagged
listings; 8–152 per article). `pin-probe`: one dropped category on one fetch (Columbia, *park*), nothing lost. Medians over the
12 anchors, overlap across an anchor's 3 centres (the fixed arms are 1.0 by construction):

| fed list | moved: overlap across centres | moved vs fixed |
|---|---|---|
| main's menu, all 18 | **0.79** (0.22–1.00) | 0.52 |
| **main's menu, top 3** (what the opener plans from) | **0.25** (0.00–1.00) | 0.15 |
| main's near-pins (raw, 15 km) | 0.73 (0.19–1.00) | 0.77 vs the answer's |
| open arm's top 2 sights (5 km) | **0.44** (0.17–1.00) | — |

- **Main: the lever moves the head of the feed, not its body.** A rich article keeps most of its 18 lines and reorders them
  (Dunedin's top 3 at three centres: *Town Hall / Rialto / Octagon Pharmacy*, *Art Gallery / Rialto / Hard to Find*, *Knox
  Church / Moana Pool / Meridian Mall*; fixed: *North Dunedin / St Clair Pool / University Book Shop*). An article with fewer
  than 18 listings (4 of 12: 11–12 lines) feeds the same set in a new order.
- **Near-pins barely move, as read from the code:** fame-ranked within 15 km; they move only where the centres are far
  (Nonsan 9–15 km: 0.19; El Malpais 14–30 km: 0.33).
- **The open arm moves and empties:** **13 of 36 centres have under 2 sights, 7 have none** (the answer: 6 of 12 under 2);
  Monticello and Nonsan have none at any centre. The S187 prior holds: a moved 5 km disc is often empty.
- **Gate: passed** — the fed lists move, so a model batch measures something. Main is the arm with something to win; the open
  arm's read will be dominated by its empty lists.

## Step 1: the batch (pre-registered; Apple, `wend-gen`, fresh anchors, paired)

**n = 12 anchors × 3 centres**, freshly drawn from main's random pool. Four arms over the one list:

| arm | centre | its job |
|---|---|---|
| `main` | ignored (today) | **control**: the overlap the sampler alone gives across 3 games at one pin |
| `main-pin` | moved | the subject |
| `open-position` | ignored (S187) | **control** |
| `open-position-pin` | moved | the subject |

The control runs the same 3 rows ignoring the centre, so its 3 games per anchor differ by the sampler alone: **that is the baseline**,
measured, not assumed (S98).

**Rows:**
- **Primary: stop overlap.** Named stops in the opener, mean pairwise Jaccard across an anchor's 3 games, moved against its control.
  Reported per anchor, not only pooled (a mean can hide a clump, S127).
- **Guard: wrong town** (S184's definition: a named destination far enough that pinning it misses the anchor). ≤ 1/12 anchors per arm,
  and the moved arm not above its control. **The row this could buy its win with**: a centre at the town's edge orders the
  neighbour's listings first; read wrong town against the centre's km.
- **Guard: mush** (the other side, S121/S181): named stops per opener and the fame of what is named (near-pin share, sitelinks) not
  below control. Nearest-first can trade a famous stop for an obscure one: variety bought with a lost foothold is a loss.
- **Guard: empty lists** (`open-position-pin`): games lost, lists under 2 sights, off-list (invented) stops, against control.
- **Blind story read**: one pair per anchor (game 1, moved vs control), two subagent models, story rubric; the user's optional.
  Split by the variable (S184): each pair shares everything but the centre.
- **Coverage**: anchors that fell back to the fixed pin (too few geotagged listings), counted.

**n = 12 steers.** A win here is a reason to run n≈30, not to switch a default.

**Run order (next session).** A fresh draw (`vary-pins`, new seed, never step 0's list), then the controls first and each
moved arm paired on its control (`source ~/.zshrc` for `TAVILY_API_KEY`; read the Tavily balance before the draw):

```
G=generator/build/install/wend-gen/bin/wend-gen; R=docs/test-results/session-189; FM=<fm-writer binary, as S187>
$G vary-pins --n 12 --k 3 --seed <drawn> --out $R/ab-anchors.json
$G --writer apple --fm-writer $FM --anchors $R/ab-anchors.json --out $R/main      --arm seeded-default-joined-past-trim-onway-onefigure-nofigure
$G --writer apple --fm-writer $FM --anchors $R/ab-anchors.json --out $R/main-pin  --arm pin-centre --pair-with $R/main
$G --writer apple --fm-writer $FM --anchors $R/ab-anchors.json --out $R/open      --arm agentic-open-position --credit-ceiling <n>
$G --writer apple --fm-writer $FM --anchors $R/ab-anchors.json --out $R/open-pin  --arm agentic-open-position-pin-centre --credit-ceiling <n> --pair-with $R/open
```

Then the rows above, with records keyed on `anchor_label` + `opener_cell.pin_centre.k`.

### Step 1, read (S189; `docs/test-results/session-189/`, reader `pin_rows.py`)

`vary-pins --n 12 --k 3 --seed 81308118` (fresh): 36 rows, **0 fallbacks**. `fm-writer` 26B131 before and after, built from
`3357197`. Tavily **277** of 1,000 before the draw; **13** credits spent (the open control's food; its pair replayed, 0).
**143 of 144 games**: one control row lost, Hiroshima, `REFUSED — guardrail violation` (the moved arm's three Hiroshima rows played).

**Control check (open arm):** 28 of 36 moved rows had the control's sights list, and all 28 openers came back **byte-identical**.
The centre moved the sights on **8 rows** (Asunción, Koror, La Macarena, Lausanne, Santa Fe); every difference is on those.

| row | `main` | `main-pin` | `open` | `open-pin` |
|---|---|---|---|---|
| **stop overlap** (median per anchor, mean pairwise Jaccard of named stops) | 0.38 | **0.25** (lower on 10 of 12) | 1.00 | 0.72 (lower on 4, tied 8) |
| on sights/pins alone | 0.50 | 0.61 | 1.00 | 0.83 |
| named stops / opener, median (sum) | 4 (136, n=35) | 3 (126) | 2 (66) | 2 (65) |
| named, paired by row | — | **fewer on 15, more on 7**, same 13 | — | fewer 3, more 2 |
| near-pins / sights named; their sitelinks median | 42; 7 | 47; 7 | 34; 11 | 33; 9 |
| wrong-town anchors | 1 (Edelény) | 1 (Edelény) | 0 | 0 |
| lists under 2 sights / empty | — | — | 21 / 15 | 23 / 13 |
| off-list stops; games lost | 0; **1** | 0; 0 | 0; 0 | 0; 0 |
| **blind story, Sonnet** (main: 12 pairs at k=1; open: its 8 moved rows) | **7** | 5 | 3 | 4 (1 tie) |
| **blind story, Opus** | **9** | 3 | 4 | 3 (1 tie) |

Readers agree on 10 of 12 main pairs (7 control, 3 moved: Edelény, Lausanne, Perpignan) and 7 of 8 open pairs.

- **Main: the lever buys variety and the story pays for it.** The sampler alone already gives 0.38 across one pin's 3 games; the
  moved centre takes it to 0.25. It reaches core listings the control never named (Asunción's Palacio de López and Casa de la
  Independencia, Santa Fe's cathedral and Plaza, Perpignan's Loge de Mer). But both readers prefer the control (7–5, 9–3), the
  named count falls (15 rows fewer, 7 more; not settled at this n, and pointing the wrong way), and the losses read as mush:
  Hiroshima's moved games name *Costco* and *Round One* where the control names the Peace Bell and Shukkeien; nearest-first puts
  a shop or a café at the head where the seeded order often had the landmark.
- **Wrong town, the row it could buy its win with:** 1/12 on each arm, so the guard passes by count. But the count hides the
  game. Edelény's article spans its district (listings to 30 km), so the control already names Szendrő and Derenk; it keeps
  Edelény's own church and palace in every game. The moved arm's centres at 12.4 and 25.5 km build **the whole day** in
  Rakacaszend and Szendrő. Elsewhere the moved arm's far names are fame-ranked near-pins at 11–21 km (Rock Islands, Mormont,
  Cà Ty River, Glorieta Baldy): neighbours, flavour. The S188 prior holds: a far centre is a district article's edge.
- **Open arm: nothing to win.** The centre moves the sights on 8 of 36 rows; the 5 km list is empty at every centre on four
  anchors (Edelény, Karakol, Mui Ne, Vonyarcvashegy). Where it moved, the readers split (4–3, 3–4). La Macarena's moved rows
  gained Caño Cristales (both readers, strong/clear); Asunción's lost its sights (both, clear/strong).
- **The guardrail row is n=1:** the control lost a Hiroshima row and the moved arm (Peace Park off the head) lost none. Not a finding.

**Verdict (n=12 steers):** the primary row passes and the story read goes the other way on both readers, with the mush guard
leaning against. **Not a reason for n≈30.** Main's sameness is real but the sampler already varies a game more than the plan
assumed (0.38, not near 1.0), and a centre-ordered feed trades the article's landmark head for whatever is nearest. Built OFF,
it stays OFF. If variety is ever wanted again, the read points at the ordering, not the point: a centre that reorders *within*
fame (or picks among the famous) rather than nearest-first, and a cap on the centre's km for district-sized articles. Neither is
earned here; both are noted, not built.

## Not this plan

Merging the branch (after this; the user decides). Wiring the centre into the app's own `AnchorPicker` (only if the read earns it).
MapKit (kept as an iOS idea). `-planner`. Food research.
