# Session 89 — per-category lands, and everything unmeasured comes out

Planned as a build: port `cat_pins` into the app, solve the town-name leak, then play a game. All
three happened. What the session actually produced is different — **four batches on real hardware,
and every intervention that could not show its working was removed.** Two of the removals were things
this session had itself added an hour earlier.

Setup is done. The findings below are about **openers**, and they are the input to S90 alongside
[`big-model-control-read`](../../plans/big-model-control-read.md).

## 1. The per-category fetch — built, and verified live

`NearPin.kt` is now `cat_pins`: eight narrow SPARQL queries, one per ontology root, **run
concurrently**, first acceptable row each, deduped by QID, ranked by sitelinks, then one batched
`prop=extracts&exintro` for the intros. A category that exceeds **20 s is dropped, not waited on**.

**Deleted with it:** the union pool, `PLACE_ROOTS`/`ADMIN_ROOTS` as a filter stage, `rootsFor`, the
`POOL_ORDERS` two-arm merge, and the whole `PageviewClient` with its cold-cache continuation trap.
The category is the filter, so none of that had anything left to do.

`NearPinPortCheck` was re-based from `near_pin.py` onto `cat_pins` and run against live Wikidata:
**8/8 anchors return a pin, 8/8 share at least one with the reference, median fetch 5.3 s** against
the bench's 12.2 s. San Francisco returned **6 pins where the reference got 3**, led by *Alcatraz
Island* and *Golden Gate*.

Three deliberate divergences from the reference, each because the reference has a defect the port
would otherwise inherit:

- **Dedupe by QID.** Semarang's *Port of Tanjung Emas* won both `body of water` and `tourist
  attraction` in the S88 run and was fed **twice**.
- **A `label` tiebreak on the sitelink sort.** The reference collects in completion order, so its own
  ties resolve differently run to run — a fetch that re-rolls is not menu-matched
  ([[feedback-verify-the-control-is-held]]).
- **Retry the intro batch.** The reference swallows a failed batch, which drops *every* pin the anchor
  has and reads downstream as "this place has no landmarks" — the S88 conflation, on the one call that
  can cause it.

## 2. The town-name strip, and then most of it removed again

**The design decision was measured before it was written.** Two candidates, run over the 27 pins of
the S88 A/B: dropping every sentence that names the answer removes the **identity sentence of 25 of
them** and leaves **6 with nothing at all** — [[project-name-stripping-degrades-by-centrality]]
exactly, because the town is most central to the one sentence worth feeding. Excising the token keeps
all 27. Excision adopted.

The first build also excised the **country** and ran **eight repair regexes** to fix the grammar the
excision broke. Neither was measured; both were added on the way past. Batch 1 priced them:

- **Nine scarred descriptions were fed across 30 attempts and no opener reproduced the damage.**
  *"the National Assembly of was converted into a museum"* went in; nothing broken came out.
- **Six of the nine scars came from the country term**, because `answerTokens` — written to compare
  two place *names*, where dropping "south" as a type-noun is correct — strands the orphan when reused
  to excise from prose. *South Korea* → *"…Gyeongsangbuk-do, South."*
- And the country is not withheld anyway: the message opens **"You are in $country."**

So the country term and all eight repairs came out ([[feedback-subtract-dont-port-for-new-model]]).
What is left is one excision, a whitespace collapse, and a guard for a description that was nothing
but the answer. **Batch 2 showed no cost:** 3/21 attempts leaked without them against 7/30 with them.

**The country strip had never worked in the first place.** Batch 1 leaked *Senegal* **twice while
actively stripping Senegal from every pin description**, and *Mississippi* three times — a state that
was never in the list.

## 3. THE LEAK IS IN THE MENU, NOT THE PINS

The load-bearing finding of the batches, and it holds twice:

| anchor | leaked | pin lines | **menu listing lines** |
|---|---|---|---|
| Dunedin | `Dunedin`, `New Zealand`, `Māori` | 1 | **9** |
| Hancock | `Hancock` ×2 | 0 | *"Hancock Shaker Village"* |

Dunedin's nine are listing **names** — *Dunedin Town Hall*, *Dunedin Prison*, *Dunedin Public Art
Gallery*, *North Dunedin*. Hancock's opener wrote *"near Hancock"*, extracted out of *"Hancock Shaker
Village"*. The detector gets this exactly right: the attempt that wrote *"the Hancock Shaker Village"*
scored `leaked=[]`, the ones that wrote a bare *"near Hancock"* flagged.

And the one Dunedin pin occurrence shows the strip **working**: it removed *Dunedin*, and what survived
was **"Dunedinensis"**, the Latin adjectival form — a genuinely different word.

**⇒ Every town leak observed this session came through the un-stripped menu, via names we keep on
purpose.** It cannot be fixed on the data side without deleting the clue. The pin channel, meanwhile,
sits *below* the no-pin baseline: **9/30 attempts leaked with no pins at all** (S86 fresh-draw v11)
against 7/30 and 3/21 with them.

## 4. Best-of-3 does not earn its keep — 102 s → 29 s per game

Measured over 19 games / 57 generations before the change:

- the picker chose attempt **0 / 1 / 2 in a 7 / 5 / 7 split** — no position is reliably better
- it rescued a not-clean opener into a clean one in **2 of 19 games**
- median naming gain over simply taking attempt 0: **+1 stop**
- and it cost **~68 s of the ~102 s median generation per game** (32.6 s per attempt, serial)

**`ITINERARY_ATTEMPTS` 3 → 1.** Batch 4 at one attempt: **median 29 s per game, max 36 s**, with
**1/10 gate failures**. The user's framing is the general point and is now in the code beside the
constant: *we cannot code for "best", only gate failure.* `openerPickKey` still runs, still logs, still
goes into every record — it is a failure gate to sharpen, not a ranker.

For scale, the near-pin block everyone assumed was the latency problem is **~8 s** of that 102: pin
descriptions are 21% of the fed message (34% worst), ~323 tokens per attempt.

## 5. A native crash that killed two batch runs — `n_batch`, not the phone

Batch 2 died at 7 of 10 and batch 3 at 3 of 10. With logcat captured the third time:

```
F/libc: Fatal signal 6 (SIGABRT) in tid (DefaultDispatch), pid uk.co.zlurgg
  #01 libggml-base.so (ggml_abort+228)
  #02 libllama.so (llama_context::decode(llama_batch const&)+5732)
```

`cp.n_ctx = 4096` but **`cp.n_batch = 2048`**, and the prefill submits the entire prompt as one
`llama_batch_get_one` with no chunking — so `n_batch` was a hard ceiling on prompt length, and
crossing it calls `GGML_ABORT`, which takes the process down. **Edmonton/South Central** did it: 18
unusually long Wikivoyage listings plus the pin block.

The value was not a trade-off, it was stale. Prompts were ~1,300 tokens when it was written and are
1,600–2,000+ now that pins are fed, and raising it is close to free — the captured log shows compute
buffers are reserved at **`n_ubatch` = 512**, which llama.cpp splits into internally. `n_batch = 4096`.

Two more fixes fell out:

- **A guard**: prompt + `maxTokens` > `n_ctx` now returns `__ERROR__` instead of decoding. A crash costs
  the whole batch run; a refusal costs one anchor, which the batch already catches and logs.
- **`__ERROR__` had no Kotlin end at all.** The convention existed natively — a failed context init
  returns it — but `generate()` handed the string straight back, so a load failure would have been
  rendered to the player as Pip's writing.

## 6. "I walked…" is v11, not the data

Challenged on asserting this from 12 samples, so it was measured against the pre-pin batches:

| batch | prompt | pins | opens *"I walked"* |
|---|---|---|---|
| S83 | v9 | no | 12 / 20 |
| S84 arm-a | v9 | no | 5 / 10 |
| S86 baseline | v9 | no | 3 / 9 |
| **S86 fresh-draw** | **v11** | **no** | **9 / 10** |
| **S89 batch-1** | **v11** | **yes** | **9 / 10** |

**Identical with and without pins.** v9 ran ~51% across 39 openers; v11 runs 90% across 20. It arrived
with v11 in S86 and has been unnoticed since. [`big-model-control-read`](../../plans/big-model-control-read.md)
counts it independently at **8/8**.

The one opener in twenty that broke the frame is also the one that read best — Copenhagen, which opens
on the **place as subject** (*"Tivoli Gardens smelled of wet concrete and old popcorn"*), is the
shortest at 135 words, puts a person doing something in every paragraph, and recites no fed numbers.
Four properties co-occurring in one sample; which is load-bearing is untested.

## 7. What did NOT replicate — and was therefore not built for

Three failures were caught at n=1–2 and deliberately left alone until batch 4 could count them:

- **`landform` admitting the Korean Peninsula** (a whole peninsula as a day out) — **0/10**
- **Sde Boker writing em-dash headers** instead of prose — **0/10**
- **the neighbouring-town relocation** (Alcamo→*Trapani*, Hancock→*Pittsfield*) — still only those
  two; the crude detector fired 9 times but most were false positives (*Roman*, *Zealand* out of *New
  Zealand*). **No rate yet.**

An earlier attempt to fix the first two off n=2 was stopped by the user: *"lets not try and do fixes
on 2 results."* Both would have been dead code.

## 8. The extent problem, with numbers — and a correction

34 fed pins: **median 7.7 km, 35% over 10 km, max 14.9 km.** Nothing reaches further than the fixed
15 km disc; there is no widening.

**Biatorbágy** is the real failure — a town of ~14,000 that drew four **Budapest** landmarks (Memento
Park at 14.2 km, Belvedere Tower 11.3), and the opener walks Pip through Szoborpark. **Copenhagen was
not** — Tivoli is **1.6 km** from Christianshavn, Rosenborg 1.7. An earlier read in this session called
those "across the water" and that was wrong.

**⇒ One fixed disc is applied to a village and a city district alike.** Fifteen km around Christianshavn
is all still Copenhagen; fifteen km around Biatorbágy is a different and far more famous city. A point
coordinate cannot say how far "here" extends.

## Verified

**232 unit tests green** (was 225) · `assembleDebug -PwendOpencl` clean, with the fix confirmed present
in the shipped `libwendllama.so` · live port-check re-run twice against Wikidata, table in
`port-check.md`.

**Four batches on real hardware, 32 anchors recorded**, all under `docs/test-results/session-89/`
(gitignored, as test-results always has been — this file is the durable read):

| dir | n | configuration |
|---|---|---|
| `played/` | 2 | the first games ever played with pins (Hyden, Alcamo) |
| `batch-1/` | 10 | 3 attempts · town **+ country** strip · 8 repair regexes |
| `batch-2/` | 7 | 3 attempts · **town only**, no repairs — died at 7 (`n_batch`) |
| `batch-3-partial/` | 3 | 1 attempt — died at 3, and `batch-3-crash-logcat.txt` is why |
| `batch-4/` | 10 | 1 attempt · minimal strip · `n_batch` fixed — **the clean run** |

## What this leaves for S90

The openers are readable and the plumbing is done; what is left are the **refinements**, and every
candidate now has either a measurement or an explicit "not yet measured" beside it. Ranked with
[`big-model-control-read`](../../plans/big-model-control-read.md) in
[`session-90-opener-refinement`](../../plans/archive/session-90-opener-refinement.md).
