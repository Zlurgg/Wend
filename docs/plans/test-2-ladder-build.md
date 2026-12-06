# Test 2 — the bench ladder build (the plan)

> Written S79 from the stage-by-stage pipeline review. The analysis behind every decision here is
> in [`e2b-vs-bonsai-workflow-map`](e2b-vs-bonsai-workflow-map.md) — this doc is the *build order*,
> that one is the *reasoning*. Arc context: [`bonsai-pipeline-rebase`](bonsai-pipeline-rebase.md).

## What this is

Step 1 of the S78-close road: **build the 3-tier — now N-rung — narrowing ladder in the bench and
play it.** Its job is *does the game work*: does each rung's clue help, does the ladder read as
progress, is the tap-fest gone, is reveal-and-advance fair.

Scope grew during the review, honestly and for good reasons. It is now **narrator swap + data-layer
rebuild + ladder + playtest**, because the ladder cannot be built on the E2B data layer (the clue
architecture is structurally incompatible — §11 of the map) and cannot be read on E2B clues (the
tiers were proven on Bonsai; an E2B baseline would also invalidate the step-2 agentic A/B).

**This is several sessions, not one.** Phases below are ordered so each ends in something runnable
(the CLAUDE.md verification bar), and so an early stop still leaves the repo coherent.

**What it is NOT:** Track-B. This is the bench — throwaway engineering bar
([[feedback-engineering-bar]]), no product scaffolding, no asset packs, no signing.

> ## STATUS at S103 close
>
> **One line per phase and a session citation.** This table was five paragraphs re-telling what each
> session did, which is a copy of [`arc-map.md`](../dev-logs/arc-map.md) and of the session files —
> the same defect CLAUDE.md was pruned for, in the doc it `@`-imports. Go to the arc map to find
> *which* session answers a question, then read that session file.
>
> | phase | state |
> |---|---|
> | **0 — narrator seam** | **DONE.** Built S80 (E2B removed entirely, −7,170 lines); the owed device check was met at S83, GPU tier confirmed on hardware. |
> | **1 — data layer** | **BUILT, and its premise is SETTLED.** Town rung S80–S89, upper rungs S100 (`UpperRung.kt`), slice rotation S101, per-section windows S102. S101 proved the fetch **load-bearing** (zero-data recall fails at country *and* region) and settled the source (**do not swap**). **Still owed: the region's AREA**, so bands under a giant scale to the country. |
> | **2 — opener** | **DONE, and closed at S92** — both remaining levers failed and the noise floor says the next arm is unreadable at n=10. Treat it as finished. |
> | **3 — the ladder** | **STRUCTURE DONE (S94), CONTENT BUILT AT ALL THREE RUNGS** (town S97, country S99, region S100). Decisions #6/#7/#8 landed; #9's replacement axis is `RungKind`. **No continent rung** — it joins with the `IsPartOf` walk. |
> | **4 — playtest + S68 debts** | **THE LIVE PHASE, and the only one still open.** It has a harness (`runLadderBatch` + `tools/read_ladder.py`, S94), several batches, and one debt discharged (S96, the bullseye). **Nobody has played a game since S100** — every batch since is clue-only, a *generation* read by construction. See [`session-104-kickoff`](archive/session-104-kickoff.md). |
>
> **The session slicing lives in
> [`session-93-the-clue-surface`](session-93-the-clue-surface.md) → "The session map"** — cut finer
> than these five phases so no session runs long (user, S92-close). **Read that table, not any
> ordering restated here**; it is the live one, it has been re-ordered four times, and restating it
> here is how this doc went stale twice.
>
> **One decision this plan did not anticipate — taken at S93 (user):** build the ladder **skeleton
> first** and serve only the TOWN rung, letting the upper rungs degrade to arrow-only. *Structure
> problems invalidate content work done underneath them*, and the road's own question is a question
> about structure. That moved Phase 1's upper-rung half below Phase 3's structure; nothing was
> dropped, only deferred to the session that served it.

---

## The decisions this implements

Every one traced to where it was decided. Nothing here is a fresh guess.

| # | decision | basis |
|---|---|---|
| 1 | Narrator = **Bonsai** (llama.cpp JNI), not E2B | user, S79; the tiers were proven on Bonsai (S76) and step 2's A/B needs a Bonsai baseline |
| 2 | Data layer = **`get(category, anchor)`**, category-addressed | S78 |
| 3 | **Delete both distiller calls** | §8b — it *rewrites*, so no key survives to attach typed fields |
| 4 | **Un-flatten `Listing`**; keep `address`/`lat`/`lng`/`directions`/`hours`/`price`/`alt`/`wikidata` | §6a census — 78%/67%/43%/41%/35%/17%/9% coverage, all currently binned |
| 5 | **Feed the full balanced menu** (arm B), no `ITINERARY_STOP_CAP` | §8c A/B — no measured cost, and the model chooses instead of a shuffle |
| 6 | Ladder = **every `IsPartOf` rung with material**, not a fixed 3 | user, S79; §5 — 20/20 resolve, mean 5.3 rungs, min 3 |
| 7 | **Distance bands operate within the current rung** | user, S79; §12a — supersedes "split FROZEN" |
| 8 | **`GIANT_COUNTRIES` deleted**, win unit read from P2046 area | user, S79; §12b |
| 9 | **Delete the clue lens machinery** (~1,000 ln) | §11 — the rung axis replaces the attention-domain axis |
| 10 | `alt=` is the **native-phrase channel**; P1705 is a **leak-rail input** | §9a — 45% of alts non-Latin, concentrated where it matters |
| 11 | Sampler **locked at temp 0.5 / top_p 0.9 / top_k 20 / min_p 0** | every Bonsai scaffold was tuned there; 0.8 was an E2B sweep result |

---

## Phase 0 — narrator seam, Bonsai in the game — **DONE (S80, device-checked S83)**

The bench game ran on `GemmaEngine` (LiteRT). Nothing else could proceed until it didn't.

- A `PlaceNarrator`-shaped interface — `opener` / `clue` / `verdict`. Same seam Track-B will use, so
  the shapes are exercised here first.
- `BonsaiNarrator` over the existing `BonsaiLlama` JNI (GPU-first, CPU-fallback). Model staging
  reuses `BonsaiStaging`.
- `GameSession` takes the narrator, not the engine.

**The ICD-shadowing watch is moot** — it was a coexistence risk with LiteRT's bundled `libOpenCL.so`,
and there is no LiteRT in the build. The `-PwendOpencl` exclude stays as belt-and-braces against a
transitive dependency reintroducing a shadowing copy, because that failure is **silent** (a CPU
fallback at ~1/3 the speed). **Read the reported backend on a device run rather than inferring it.**

---

## Phase 1 — the data layer (`get(category, anchor)`) — **BUILT, one item owed**

The whole phase is retrieval. **Zero model calls** — E2B's layer made two, and both are deleted.

**Town rung** — `Listing` carries the binned fields; the menu is balanced listings rendered as
`name — description`; `fetchItineraryContext` returns `(placeContext, image, weather)`; eateries merge
into the menu. A per-category **near-pin** fetch (S89) was added that this plan did not anticipate.

**Upper rungs** — the `{{IsPartOf}}` walk for the title (a title read off a real article's parent link
cannot be a disambiguation page), rung selection **content-driven not hop-count-driven**, a
**1,500-char floor on raw sections** that rejects a thin article and a disambiguation page with one
guard, section caps that cut **at a sentence**, the rung-scoped name-strip applied to our own input,
one shared long-TTL cache (upper-rung articles are shared across games; Wikimedia 429s a burst hard).
Prefer the chain level matching the Nominatim admin-1 so the clue narrows toward the unit the win is
scored on; **degrade to arrow-only** if nothing is usable.

**Image captions are KEPT at country and below and STRIPPED at sub-continent and above** — S76's
keep-captions rule was tuned at country/region altitude and does not extend upward (S80: captions gave
Britain and Ireland a confabulated *"McDonal Wales"*). Live, and the reason the **caption weld** is an
open backlog item rather than a solved one: a caption with no terminator welds into the next
paragraph, is recited verbatim, and carries a forbidden term past a boundary-anchored strip (S100–S102).

**Live facts** — Open-Meteo current + daily off `anchor.lat/lng`, the **lean** block (S77: condition
word first, rounded temps, no clock times or decimals), real date fed. Live weather **replaces**
climate prose; never both.

**STILL OWED: the region's AREA is not fetched**, so a town hunt inside Texas is scaled against the
whole USA. S100 fetched the region's *article*, not its area.

**Superseded by measurement, recorded so it is not re-proposed:** the per-rung **typed** Wikidata
skeleton this phase planned (P1082, P2046, P31, P47, P610, P36, P1549, P1705, P421 *as clue
material*) — S100 found the unit's own **prose subsumes it**: the Talk section *is* the language, the
Eat section *is* the dish. Typed claims survive where they are load-bearing, on the **rail** (P36,
P38, P1549, P37's share-count) rather than in the feed. **The continent rung takes no article and
there is no continent rung** — see Phase 3.

---

## Phase 2 — the opener on the new data — **DONE, and CLOSED at S92**

- `SYSTEM_V9` + `TASK_V9` ported byte-exact, then taken well past the port (S83–S92): v11
  system/task, the S90 rotating start, S91's close + wind + pin dedup, S92's viability gate, S99's
  leak gate.
- `senseLensInstruction` / `SenseLens` deleted. Temp 0.5 and the locked sampler (#11). Full menu, no
  `STOP_CAP` (#5); `EAT_DRINK_CAP = 2` stays inside `balanceListings`.
- The host picker ported — `(clean, ends_clean, named, -words)`; termination is the axis v9's
  adoption rests on and the app's old tier scheme ignored it.
- Leak rail re-based: phrase-split `forbidden_terms`, venue-name stripping before the scan, plus the
  town's P1705. **S102 made both halves share one `leakRegex`** with an invariant test.
- ~~Decide `N` deliberately~~ — **SETTLED: `ITINERARY_ATTEMPTS = 1`** (S89) and `VERDICT_ATTEMPTS = 1`
  (S94). **Best-of-N is a RANKER and we only gate FAILURE.** Do not re-open it for any surface.

**Unmeasured and it gates decision #10:** does Bonsai render Thai / Cyrillic / Korean `alt=`
faithfully at 1-bit, or garble it? The native-phrase channel does not ship until someone looks.

---

## Phase 3 — the ladder — **STRUCTURE AND CONTENT BUILT, UNPLAYED SINCE S100**

- Rung state on `GameState`: the resolved chain, which rungs are served, guesses used at the current
  rung. **Failure altitude** from the guess's Nominatim country/admin-1 against the answer's chain;
  serve at altitudes we can *test*, draw material from the finer rungs as you descend.
- 3 guesses per rung with reset; **reveal-and-advance** on exhaustion; arrow at every rung
  (triangulation accepted — the objective is engagement, not beating the player). Bands scoped
  **within the current rung** (#7); win unit from **P2046 area** (#8).
- ~~The continent rung fires on a wrong-continent guess~~ — **THERE IS NO CONTINENT RUNG** (S94), and
  it is a consequence of the source rather than a scope cut: Nominatim at zoom 5 returns
  country / admin-1 / county and no continent. It joins with the `IsPartOf` walk, and the S80 tuning
  notes — recall not article, ask for food and signage rather than landscape mood — apply **when** it
  arrives.
- Clue generation: S76's shared `SYSTEM` + a per-rung task, **one attempt with a failure gate**,
  deterministic pick, forbidden set = names at-or-below the **rung** (the country is not a secret at
  the town rung; a *degraded* chain still forbids it, since nothing was established).
- **Newness is two rules, not one** (S57, refined by S97/S98): **dedup by OUTPUT** at the
  opener↔clue boundary (`namedInOpener` survives), but **within a set generated together, partition**
  — a clue can spend an item by *describing* it without writing its name, so a name-keyed subtraction
  leaves it in the next pool's primacy slot, which is the slot a 1-bit model reads loudest.
- **Speculatively prefetch the coarsest un-served rung** — required, not optional. Prefetching was
  hiding a ~20 s generation; on-demand exposes it at the worst moment.
- **The counter and the description are separate** (S95): the rung index stays monotonic for the
  guess counter while the verdict's wording and the band's span follow *this guess's* failure
  altitude. Evidence rules differ by act — `failureAltitude` stops where it cannot *confirm*,
  `firstKnownOutside` acts only on a positive *contradiction*.
- **The map constraint** (S95): once a unit is established a pin outside it is **refused, not
  scored** — no guess spent, no distance, band or arrow. The geocode drives it; point-in-polygon is
  Track-B scale. The camera frames the unit's **own box**, **clamped per edge at 3,400 km** (S96b,
  after Norway framed pole-to-pole), falling back to a `sqrt(area)` square only for a **missing** box.

---

## Phase 4 — playtest, and the S68 debts — **THE LIVE PHASE**

> **Paste-to-start: [`session-104-kickoff`](archive/session-104-kickoff.md).** Everything below is what this
> phase is *for*; the kickoff is what the next session *does*.

Read for: does each rung's clue help · does the ladder read as progress · is the tap-fest gone · is
reveal-and-advance fair · is clue latency tolerable.

**Owed verifications that have never been exercised** (S67's playtest drew no giant and never won a
country) — **this is the single copy of this list**; CLAUDE.md and the kickoffs point here:

- the giant path (`countryReached` split from `countryWon`)
- postcard-in-opener
- no "Follow the arrow" copy
- ~~bullseye scaled by country size~~ — **DONE S96**
- arrow-over-distance
- image relates to content
- map zoom centres on pin
- **the map surface after the S103 maplibre-compose 0.15.0 port** — compile-verified only. Check the
  **OSM / OpenFreeMap attribution renders** (0.15.0 made ornaments an opt-in overlay, so losing it is
  a licence problem, not a cosmetic one), that the scale bar is ours and reads km, and that pan and
  zoom work while rotate and tilt stay locked.

**Why it is still open after ten sessions of building:** every batch since S100 is **clue-only**,
which is a *generation* read by construction and cannot say whether a clue helps a player. The
harness exists and has been earning its keep — on its first run it found a per-game state-reset bug
an opener-only batch structurally could not have, then a contamination bug in its own refusal
handling (S95), then a **fidelity bug in its own fake** (S96: a country modelled as a circle centred
on its own answer, the one shape that cannot produce a border crossing).

---

## Measured vs assumed — the honesty register

**Measured S79:** `IsPartOf` resolves 20/20 · listing field coverage over 1,168 listings · upper rungs
have prose but no listings (35/71 zero) · the distiller is faithful (<1% untraceable) · feed-width
A/B, 60 generations, no measured cost to the wide feed · `alt=` 45% non-Latin over 770 listings ·
P1705 6/14 at town level.

**Measured S80:** `IsPartOf` resolves 10/10 on a second fresh draw · the **continent rung fails both
with captions and without** ⇒ dropped · the **sub-continent rung passes 4/4 but exists for only 4/10
chains** (decision #6's territory — the ladder is N rungs because availability is uneven) · rung
failures track **article size, not altitude** · the leak rail holds at every altitude (2/59, both
benign) · the town rung is 10/10.

**Since answered, and each one moved a decision:**

- ~~Wikidata's typed skeleton makes good clues~~ — **NO (S100).** §6d measured *availability*, not
  usefulness. The unit's own prose subsumes the typed channels; typed claims are load-bearing on the
  **rail**, not in the feed.
- ~~The upper-rung fetch might be unnecessary if the model just knows~~ — **IT IS LOAD-BEARING
  (S101).** Zero-data recall fails at country *and* region, exhibiting both failure modes in the same
  unit run to run.
- ~~Wikivoyage is the right source above the town~~ — **DO NOT SWAP, but not because it is better
  (S101).** Wikivoyage's schema is a TEMPLATE and Wikipedia's is proportional to NOTABILITY, so the
  challenger thins out exactly where the rung needs help most. The **hybrid** is still open.
- ~~Images are plentiful, so the channel needs a cap~~ — **NO (S103).** Keyed on what the opener
  NAMED, mean supply is 0.98 a game and 44% of games have none. The **fallback** is the design.

**Still assumed, and worth naming:**

- **Bonsai handles non-Latin script at 1-bit.** Still untested; it gates decision #10.
- **The wide feed holds on other draws.** n=10 anchors, and the human read was 2-of-3, not a rout.
- **Ladder depth is playable.** 7 rungs × 3 guesses = 21 guesses is likely too long; no rule chosen
  for capping depth or spending fewer guesses as you descend. **This is Phase 4's question and it has
  never been asked of a player.**

---

## Carried into Track-B, not solved here

- **Geocoding** (user, S79) — Nominatim fires once per guess under a 1 req/sec policy. Bench-fine,
  product-not. Needs its own plan.
- **Country-weighting the anchor pick** — ~30% USA (S65). Left alone deliberately: US-heavy draws
  *help* Test 2 exercise the giant/region path that has never been tested. **It does bias a
  measurement** — S103's admin-1 flag coverage is 56% US states — so read a corpus-wide number with
  the non-US split beside it.
- **`wikidata=` at 9%** — a bonus where present, never a foundation. Don't design on it.
- **Native-script beyond `alt=`** — if Bonsai renders it well, the channel deserves a real design
  pass rather than the opportunistic one here.
