# Session 80 — the continent rung (don't feed it an article), Phase 0, and the full E2B removal

> Plan: [`session-80-continent-check-and-narrator-bringup`](../../plans/archive/session-80-continent-check-and-narrator-bringup.md).
> Two independent pieces, cheapest first. Piece 1 host-side (`~/StudioProjects/quant-spike/`, no
> device); Piece 2 in the bench `androidApp`. Build order:
> [`test-2-ladder-build`](../../plans/test-2-ladder-build.md) · reasoning:
> [`e2b-vs-bonsai-workflow-map`](../../plans/e2b-vs-bonsai-workflow-map.md).

---

## Piece 1 — does the continent rung have real clues? **Yes, from recall — never from the article.**

### What ran

A **fresh** draw ([[feedback-fresh-anchors-each-pass]]) of 10 anchors via `draw_anchors.py`
(`--stamp s80rungs`, seed 1786191398): Chicago/Near South · Chicago/Bronzeville ·
Bangkok/Yaowarat and Phahurat · Paris/5th · Mexico City/Condesa and Roma · Banff · Buckingham ·
Paris/18th · Madrid · Nuuksio National Park.

New harness `read_rungs.py` — the S76 `read_clues.py` shape, with three differences that matter:

- **Rungs are resolved from `{{IsPartOf}}`, never hand-listed.** S76 used a fixed fixture list; the
  point now is that the chain addresses the rungs automatically. **10/10 resolve**, 5–7 rungs each
  (mean 6.2), which reproduces S79's n=20 measurement on unseen places.
- **Every rung is generated, not just the two unproven ones.** The S76-proven country/region/town
  rows become an in-place control, and pass criterion (c) — *distinct from the other rungs for the
  same place* — only becomes readable that way.
- **Forbidden names are data-supplied.** `read_clues.py` carried a hand-written `variants()` lookup
  (`"United States" -> {American, Americans, USA, …}`), which cannot survive a random draw. Replaced
  by the rung's own **label phrases** (S77's structural slash/comma/parens rule) plus **Wikidata
  P1549 demonyms** — which produced American/Americans, Thai, Finnish/Finn, Chicagoan, Madrilenian,
  Illinoisan/Illinoian/Illinoisian and Banfite with nothing hardcoded ([[feedback-ai-driven-choices]]).
  The country rung is located by matching P17, not by a country list.

62 rung-reads, 59 generated, 3 skipped as material-less shells. Best-of-3, temp 0.5, locked sampler.

### The leak rail holds at every altitude

2/59 picked candidates flagged, both benign: a venue name embedding "Chicago" (the Chicago Defender
Building — an accepted, unpreventable clue per [[feedback-answer-leak-definition]]) and "English" as
England's P1549 demonym. Criterion (b) passes everywhere.

### CORRECTION (user, in session) — the bar was wrong; the finding is "don't FEED it the article"

Everything below was graded against *does the clue narrow toward the answer*. That is the wrong bar
for this rung. **Its job is to move a player who guessed the wrong continent onto the right one** —
the player clicks Canada because the opener had French in it, the answer is in France, and the
clue's job is *Europe*, not *France*. Re-measured against that bar (`probe_continent_recall.py`, no
article fed):

- **It does not need Wikivoyage.** Words appearing for one continent and no other: *acacia /
  antelope / savanna / barefoot* (Africa) · *bakery / bread / cheese / archway / cart* (Europe) ·
  *banana leaves / buns / bridge* (Asia) · *terraced / maize / beans / deltas* (South America) ·
  *coral / crabs / birdsong* (Oceania). **Stereotype is the wrong register for narrowing and the
  right one for identifying a continent.** Recall-only also removes the name-stripping collapse
  outright (it existed only because we fed the article) and has **zero leak surface** — the
  generator is never told the answer.
- **But the signal is buried.** Within-continent overlap 0.146 vs cross-continent 0.095 — a **1.53×
  ratio** — because all six share one purple-prose register: ~100 words of interchangeable
  atmosphere carrying ~5 identifying words. That is a **task** fix (ask for food, signage, what
  people are doing, in Pip's grounded register), not a data fix. Phase 3.
- **Two things to watch.** **North America is the weak case** — its unique markers were *diesel /
  gas / industrial / bike / chimneys*, which could be anywhere developed. And if stereotype is the
  *mechanism* rather than a bug, **Africa resolves to savanna, mud-brick huts and barefoot children
  every game** — a product problem, not a quality one.
- **The anchor-aware variant is not the route.** Told the real place and asked for a wider-world
  clue, it stops writing at continent altitude and invents a town: "the clock tower chimed at
  10:03 a.m.", a Paris bakery sign reading *"Boulangerie des Petites"*, **Madrid on a coast**,
  **Nuuksio in mountains**. Cross-anchor overlap is low (0.09/0.11) — it varies by inventing
  *different* fiction, not by being differently true — and it drifts into country-identifying detail
  the rung leak-check cannot see ("I walked along the Seine").

**So: the rung stays, fed nothing. What follows is why feeding it the article fails.**

### Feeding it the article fails — and not in the predicted way

The plan predicted **stereotype collapse** ("the food is varied and the cities are old"). What
actually happens is worse, and it has a mechanism.

**A continent article is *about* the name we strip.** Stripping it leaves subjectless wreckage:

> "cuisines are extremely varied" · "Most of has a temperate climate" · "Most languages belong to
> the Indo- language family" · "has 745 million inhabitants" · "nations came to dominate the world"

What survives stripping **intact** is the image captions — and at continent altitude a caption names
**a different place from the answer**. So the model is choosing between fragments and one concrete,
vivid, *wrong* thing, and it takes the concrete one every time:

| answer | continent clue it got |
|---|---|
| **Nuuksio National Park** (Finnish forest, 60°N) | "The coastal climate along the Mediterranean Sea is milder than inland areas…" |
| Madrid (inland, 300 km from any sea) | "The coastal climate on the southern edge of the Mediterranean Sea…" |
| Buckingham (England) | "The coastal climate near **Paphos** features a milder, subtropical Mediterranean sea" |
| Paris/18th | "**Paphos**, located on a coastal stretch of the Mediterranean Sea…" |
| **Mexico City** | "extreme cold, with a consistent presence of **permafrost** and limited summer vegetation… fermented dairy and smoked fish" |
| Banff (Canada) | "The **pre-Columbian Mexicans** cultivated chocolate using cacao beans…" |

Europe was fed five times from five different anchors and returned the **same Paphos caption four
times**. A misleading clue is worse than no clue: this one sends a player hunting Finland toward
Cyprus.

**This is S76's California "Wetsuits cuisine" weld one altitude higher, and it generalises:**
name-stripping degrades **in proportion to how central the stripped name is to the article**. A town
listing barely notices; a country article mostly survives; a continent article collapses.

### The single-variable follow-up closes it: it fails *either* way

`read_rungs_nocap.py` — same rungs, same forbidden sets, same prompts, same sampler, whole
`[[File:…]]` blocks removed before section extraction. One variable.

- **Europe** → *"temperate climate moderated by the Gulf Stream… Most languages are part of the
  Indo-Indo language family… population estimated at 745 million."* Exactly the predicted mush,
  garble included.
- **North America** → *"The North country has a distinct culinary identity… year-round cold and arid
  conditions… salted fish, dried roots, and preserved meats."* Still wrong for Chicago, Mexico City
  and Banff, and now garbled too.
- **Asia** → Turkish kebabs to Chinese noodles: true of the continent, names nothing in Thailand.
  Under the corrected bar this one is arguably a *pass* — it does identify Asia — which is part of
  why the bar mattered.

⇒ **Don't feed the continent rung an article.** Both failure modes are measured rather than one
measured and one inferred: with captions it is confidently wrong about the wrong part of the
continent, without them it is mush. The rung itself survives on recall (see the correction above).

### The sub-continent rung passes — on n=4, and it exists for only 4/10 ladders

Present for Bangkok (Southeast Asia), Buckingham (Britain and Ireland), Madrid (Iberia) and Nuuksio
(Nordic countries). All four narrow genuinely:

- **Southeast Asia** — "The durian is a signature smell in the street food scene, especially during
  the rainy season… humidity remains high… around 30°C, with frequent afternoon rains."
- **Nordic countries** — "smoked salmon, fresh dill, and a layer of buttered rye bread… seafood…
  boiled potatoes and a side of pickled vegetables."
- **Iberia** — bacalhau, jamón ibérico, Portuguese and Basque co-officiality.
- **Britain and Ireland** — confabulated *with captions kept*: *"every school-age child knows the
  name of the local fast food chain — 'McDonal Wales' — because it's the longest name in the
  region."* **Stripping captions fixed it**: "meat and two veg" displaced by Indian/Chinese/Middle
  Eastern, fish and chip shops, the Isle of Man and Channel Islands as Crown dependencies.

So at this altitude captions cut both ways — they carry the vivid hook (durian, salmon on rye) *and*
the worst confabulation. **The S76 keep-captions rule does not extend upward**: it was tuned at
country/region where captions carry the concrete gold (buffalo wings, Duden/Zuse). **Caption policy
is per-altitude**, decided against the continent, ambiguous at the sub-continent.

**Honest limits:** n=4, one article each, and only 4/10 chains have this rung at all — the "free band
of narrowing" S79 hoped for is missing from more than half of them.

### The middle band is the real find, and its failures track ARTICLE SIZE not altitude

Excluding the continent, **mean 4.9 usable rungs** (min 4, max 6). The intermediate rungs are mostly
strong — Midwest ("west of Appalachia, north of the Ohio River, east of the Great Plains"; German,
Irish, Polish, Czech and Ukrainian immigration), Île-de-France (Château de Fontainebleau, bounded by
the Seine, Marne and Oise), Uusimaa (coastal Swedish-speaking, now 3–9%), Chicagoland (Italian beef,
deep dish, Polish sausage), Banff National Park (6,641 km², 1885, Canada's first).

Where they fail, they fail **thin**, not high:

| rung | source chars | what it produced |
|---|---|---|
| Alberta Rockies | 609 | "The car-park is located about 300 metres from the main trailhead." |
| Buckinghamshire | 1,196 | "many country pubs, serving excellent food" (also breaks the no-judgement rule) |
| Southern Finland | 191 after extraction | skipped |
| Bangkok Metropolitan Area · Community of Madrid | 0 | skipped — the empty administrative shells S79 predicted |

⇒ **Rung selection must filter on MATERIAL, and a character floor is a usable proxy.** 200 chars of
built context was the floor here; the qualitative failures sit under ~1,500 chars of source sections.

### Town: 10/10, unchanged

Adler Planetarium's solar-system model · the Chicago Defender Building's terracotta art-deco façade ·
the Guru Tawan Sikh Temple · the Panthéon · Museo del Juguete Antiguo · Banff Park Museum's
turn-of-the-century taxidermy · the Chantry Chapel restored by George Gilbert Scott · Sacré-Cœur ·
the Orquesta Nacional at the Auditorio Nacional · the Haukankierros loop from Haukanpesä.
S71-L1 / S76 reconfirmed on fresh anchors.

### One structural consequence, visible only because the draw repeated places

**Above the country the clue is PLACE-INDEPENDENT.** The fed article is identical for every game on
that continent, so the clue repeats *across games*, not merely within one — Europe returned the same
Paphos caption to five different anchors. The draw made this visible by chance (two Chicago
districts, two Paris arrondissements, five European anchors). It is an argument for starting the
ladder low enough that the clue actually depends on the place.

**Ladder depth**, carried: with the continent dropped, ~4.9 rungs × 3 guesses ≈ 15. Smaller than
before, still probably too long. No capping rule chosen.

---

## Piece 2 — Phase 0, then the full E2B removal (built and compiling; the device check is owed)

**Scope grew mid-session, correctly (user):** the first pass left the E2B path alive beside Bonsai and
justified the separation as architecture ("adaptation layer", `BonsaiPrompts` kept apart from
`Prompts.kt`). That is Track-B product reasoning imported into a bench that is explicitly throwaway —
this repo's own stated bar, missed ([[feedback-engineering-bar]]) — and it left an E2B task as the
*live default* of the opener message builder. The whole arc exists to **replace** E2B, not to run it
alongside. So the removal was taken all the way.

- **`PlaceNarrator`** (`narrator/PlaceNarrator.kt`) — `opener` / `verdict` / `clue`, plus `backend`
  and `cancel`. Three methods rather than one `generate` because the surfaces differ in generation
  *policy*: ~400 tokens and several attempts for an opener, one line for a verdict.
- **`BonsaiNarrator`** — over the S73/S74 `BonsaiLlama` JNI. GPU-first with CPU fallback, staged via
  `BonsaiStaging`, sampler **locked at temp 0.5 / top_p 0.9 / top_k 20 / min_p 0**. `cancel()` is
  honestly a no-op: the JNI decode loop is one uninterruptible native call, so it can only stop the
  *next* call, and the docs say so rather than implying an interrupt that doesn't exist.
- **`BonsaiPrompts`** — `SYSTEM_V9` / `TASK_V9` ported from `tune_opener_v5.py` and **verified
  byte-exact by diff, not by eye** (1,144 and 487 chars). Kept apart from the E2B `Prompts.kt`
  personas: the two sets were tuned against different models' failure modes.
- **`GameSession` takes the narrator, not the engine.** Opener and verdict route through it;
  `senseLensInstruction` is dropped from the opener (an E2B register compensation stacking on top of
  v9's own register clause would confound the first on-device read).
- **`buildItineraryUserMessage` gained a swappable `task`**, defaulting to the E2B S66 pass-2 text
  (now `ITINERARY_TASK_E2B`), so every harness batch and test is untouched.
- **The E2B clue rotation is off the game path.** Not tidying: it is structurally incompatible with
  the ladder — every clue is generated *before any guess exists* — and keeping it would mean loading
  LiteRT *and* llama.cpp, putting a second multi-GB model in the process whose GPU tier Phase 0
  exists to verify. `prefetchComplete` is set immediately, so the button reads "No more clues"
  instead of hanging. Clues return in Phase 3 as the ladder.
**Then the full removal — LiteRT is gone from the build entirely (−7,170 lines).**

- **The distiller is deleted** (Phase 1's first item, pulled forward — it was the *only* remaining
  thing on the game path that wanted LiteRT). `WikivoyagePrimaryFetcher` loses its `engine`, and the
  menu is now the balanced listings rendered directly as `name — description` — **the same shape the
  host harness feeds**, which removes a divergence from what v9 was tuned against. The data layer
  now makes **zero model calls**.
- **Deleted:** `GemmaEngine`, `ModelStaging`, `HarnessActivity`/`HarnessScreen`/`RawChatScreen`, the
  four batch runners, the whole `twentyq` package, `ClueBatch`, `ClueCellScorer`,
  `DistinctivenessScorer`, `ClueGate`, `Picker`, `Scorer`, `Sample`, `OpenerFixture`,
  `fetchClueEnrichment`, `SenseLens` from the game path, the `litertlm` dependency, and the two
  harness activities from the manifest.
- **Preserved deliberately:** the **leak policy** — `Leak4a`, `detectAnchorLeak`, `anchorTokens`,
  `detectBareLocationLeak` — extracted into `harness/LeakPolicy.kt` with its tests carried into a new
  `LeakPolicyTest`. The re-base plan lists the leak policy as portable core: it belongs to the game,
  not to whichever model narrates. Also `namedInOpener`, which Phase 3's ladder needs to dedup each
  rung's clue against what the opener named.
- **The record format was slimmed rather than ported:** `TwoStageOpenerCell` → `game/OpenerCell`,
  dropping the planner fields (null on the game path since S46), the appetite/tense/person rotation
  axes and the `scorer` block. Carrying always-null fields for stages that no longer exist is the
  same residue as everything else here.
- `buildItineraryUserMessage`'s `task` is now a **required** parameter — no E2B default.

**Verified:** compiles clean · **186 tests green** (71 went with the code they tested; 8 new leak
tests) · `assembleDebug -PwendOpencl` builds. The APK contains **zero LiteRT files**, `libggml-opencl.so`
and **no `libOpenCL.so`** (so ggml's `NEEDED libOpenCL.so` resolves to the vendor Adreno driver — the
S74 fix), and dropped **32 MB → 28 MB**.

**The coexistence risk this session was written to watch for no longer exists** — there is one model
in the process. The `-PwendOpencl` `libOpenCL.so` exclude is kept as belt-and-braces against a
transitive dependency reintroducing a shadowing copy, because that failure is silent.

### Verified live on the emulator at session close

The full game path ran on `Wend_Bonsai` (arm64, no OpenCL → CPU tier), random anchor **Madrid**:

```
BonsaiStaging: already staged … Bonsai-4B-Q1_0.gguf
BonsaiNarrator: ggml devices: CPU (CPU)   →  GPU tier unavailable — falling back to CPU
BonsaiNarrator: Bonsai loaded on CPU in 555 ms
WendApplication: narrator ready on CPU
WikivoyageFetcher: Resolved 'Madrid' (29 listings → 18 balanced candidates); 13 menu lines
GameSession: Itinerary attempt 0 / 1 / 2   →  picked the one non-leaking attempt
GameSession: Clue prefetch skipped — the lens rotation is retired; Phase 3 builds the ladder
```

**⇒ the game runs on Bonsai, with no E2B anywhere in it.** Map, postcard, opener, pin; no clues.

**And the timing question is answered — it is NOT a Bonsai-vs-E2B regression:**

```
prefill 894 tok in 80.0 s = 11.2 tok/s  |  gen 390 tok in 46.1 s = 8.5 tok/s  |  prefill = 63% of wall clock
prefill 894 tok in 84.3 s = 10.6 tok/s  |  gen 381 tok in 49.4 s = 7.7 tok/s  |  prefill = 63%
prefill 894 tok in 96.1 s =  9.3 tok/s  |  gen 296 tok in 39.0 s = 7.6 tok/s  |  prefill = 71%
```

**Prefill runs at ~10 tok/s — barely faster than decode**, which is the exact S73 signature of Q1_0
on llama.cpp's *general un-optimized* kernel, measured again here in the app. S74 measured the fix:
**GPU prefill is ~18× faster**, so 894 tokens is ~5 s rather than ~90 s and an attempt drops from
~2:15 to ~30 s. **The emulator is a correctness loop, not a speed loop**, and **prompt size is now a
latency lever** — which bites the arm-B full-menu decision on any CPU fallback.

**Three gaps the live run exposed:**

- **`ITINERARY_STOP_CAP = 4` is still applied** — the run fetched **13 menu lines and fed 4**. S79's
  decision #5 (adopt arm B, the full menu) was measured, adopted, and never implemented.
- **`getAround` is still fed, and the model narrated it** — the opener wandered into the metro and
  "Zone A". Both `getAround` and `climate` are on Phase 1's delete list.
- **The picker chose a leak-free opener naming 1 stop over two leaking ones naming 4** — correct on
  leak, but it shows why Phase 2 ports the host picker (the app's tiers ignore termination).

**Owed — the on-device check. No device was attached this session**, so Phase 0's runnable bar is not
met. Its pass condition: logcat shows `narrator ready on GPU/OpenCL Adreno …` and one opener
generates. If it reports **CPU**, that is the silent ~3× fallback (an opener at ~85 s instead of
~25 s), and the remedies are the plan's: put the narrator back in its own process, or drop LiteRT
from the bench build entirely — Phase 1 removes the last thing that needs it.

Expect the opener to read **worse than the host-side v9 read**: it is still fed the E2B-shaped
message (capped stops, climate prose, Get-around). Confirmed above — that is Phase 1's job, not a
scaffold regression.

**Next session is planned:** [`session-81-ui-and-content-refinement`](../../plans/session-81-ui-and-content-refinement.md)
— it opens with the honest audit of which S79 decisions actually landed (few) and which did not.

---

## Harness files (off-repo — `~/StudioProjects/quant-spike/` is not git-tracked)

`read_rungs.py` (new) · `read_rungs_nocap.py` (new) · `probe_continent_recall.py` (new) · outputs `read_rungs_s80rungs.md`,
`read_rungs_nocap_s80rungs.md`, `out/rung_cache_s80rungs.json`,
`out/rung_candidates_s80rungs.json`, `out/rung_nocap_s80rungs.json`,
`out/prompts_fresh_s80rungs.json`, `out/live_fresh_s80rungs.json`.
