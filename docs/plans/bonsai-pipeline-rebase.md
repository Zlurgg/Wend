# Re-base the pipeline onto Bonsai — the model swap (PLAN → TUNE)

> **Seed written S74-close (2026-08-03); RESOLVED into a plan S75 (2026-08-04)** — beat-1 planning
> session ([[feedback-session-separation]]). The on-device gate is answered: **S74 = GO**, Bonsai-4B-Q1_0
> runs comfortably on a modern-flagship GPU (Adreno OpenCL, GPU-first / CPU-fallback), scoped to ~2022+
> Snapdragon 8-series. The model is decided → this doc now specifies *how* it goes into the pipeline and
> the order the tuning runs. See [`session-74`](../dev-logs/sessions/session-74-gpu-opencl-bringup.md) +
> [`session-75`](../dev-logs/sessions/session-75-bonsai-rebase-plan.md) +
> [`on-device-bring-up`](on-device-bring-up.md) (S74 results) + [[project-extreme-quant-model-options]].

## The two beats (user, S74-close)

1. **PLAN putting the new model in place — DONE (S75, this doc).** Decided *how* Bonsai replaces E2B
   across the pipeline + the Track-B seam; the open questions are resolved below; the tuning-arc is
   sequenced. No code.
2. **Then = TUNE the pipeline around Bonsai** to get the results we want (the clue + verdict surfaces,
   plus the deferred features, re-tuned on Bonsai — the opener's host-side → on-device path, repeated).
   Sequenced in "Beat-2 sequencing" below.

## Two headline decisions locked S75 (user)

- **Re-base HOST-SIDE FIRST.** Tune the clue + verdict surfaces on Bonsai in the bench harness
  (`~/StudioProjects/quant-spike/`) — the opener's proven arc (host-side read/tune → on-device confirm)
  — *then* Track-B. Cheapest gate; keeps model-tuning off the architecture-build critical path.
- **ONE llama.cpp narrator serves BOTH platforms → the cross-platform fork COLLAPSES.** Bonsai-4B-Q1_0
  on mainline llama.cpp runs on Android (JNI, proven S73/74) *and* iOS (llama.cpp Swift bindings). So the
  old **LiteRT-Android + Apple-PCC-iOS split is dropped**, and **PCC + its still-pending entitlement come
  off the critical path**. Track-B becomes a single `:narrator-bonsai` behind an `expect/actual` load-path
  (JNI on Android, Swift on iOS); the model weights, the tuned scaffolds, and the leak policy are shared
  `commonMain`. This is the first hard payoff of the extreme-quant spike's cross-platform prize
  ([`extreme-quant-model-spike`](extreme-quant-model-spike.md)); PCC survives only as a *possible later*
  premium tier behind the same seam, no longer the iOS story ([[project-afm-gate-criterion]] superseded as
  the iOS plan).

## What changed: E2B → Bonsai (the re-base surface)

- **Runtime.** LiteRT-LM → **mainline llama.cpp**; the narrator loads **GPU-first (Adreno OpenCL) /
  CPU-fallback** (the `GemmaEngine` shape). Vendor OpenCL driver via `<uses-native-library>` +
  `-PwendOpencl` exclude of LiteRT's `libOpenCL.so` — **proven S74, but the spike is throwaway**;
  production needs the `PlaceNarrator` seam + install-time asset pack (572 MB) + signing, not
  adb-push/`:bonsai`.
- **Build integration (Track-B decision, user S74-close).** The spike references llama.cpp as a loose
  **sibling clone** (`-DLLAMA_DIR=~/StudioProjects/llama.cpp`, unpinned) + a hand-built OpenCL prefix —
  a dev shortcut. **The real app builds llama.cpp IN**: vendored (git submodule or subtree) at a
  **pinned commit**, its CMake driven from the app's own build, with the OpenCL headers/ICD-loader
  cross-compile folded into the build (no off-repo `opencl-android` prefix, no loose sibling). Makes the
  GPU build reproducible from a clean clone.
- **Only the OPENER is validated on Bonsai** (the v4 subtraction-tuned scaffold, S70/S71). The **CLUE
  and VERDICT surfaces are still E2B-tuned** and must be re-tuned on Bonsai — same arc the opener went
  through: host-side read/tune (`~/StudioProjects/quant-spike/`) → on-device confirm.
- **Don't port the E2B adaptation stack wholesale** ([[feedback-subtract-dont-port-for-new-model]]).
  ROTATE-v2 sense-lens, appetite×form, two-stage gating, multi-candidate+leak-pick, clue-lens gates
  were **E2B-compensation**; the opener re-base won by **subtraction** (strip the richness-push,
  purpose-frame). Diagnose Bonsai's *own* clue/verdict failure modes and subtract, don't re-apply E2B
  rails. Bonsai's residual is the **1-bit info-gap** — feed **structured listing descriptions** (S71 L1),
  not raw prose; retrieval substitutes for recall.
- **Device range is scoped** — modern-GPU flagships (~2022+ SD8-series, min spec ≈ SD 8 Gen 1). A
  Track-B target-device input; the old/mid range is out (6T proved CPU-only unusable).

## Resolved (S75) — the five open questions, answered

1. **Where the re-base happens first → HOST-SIDE BENCH FIRST** (headline decision above). Clue + verdict
   tuned on Bonsai in `~/StudioProjects/quant-spike/` (the opener's proven read/tune → on-device-confirm
   arc), *then* Track-B.
2. **The Track-B seam → a single `:narrator-bonsai`, serving both platforms (see #3).** The
   `PlaceNarrator` interface (`opener` / `clue` / `explainGiveaway`) is **unchanged**. The Bonsai narrator
   owns the GPU-first/CPU-fallback llama.cpp load path + the tuned scaffolds. **Sheds** from the E2B
   adaptation stack (the S33 AFM-gate list in [`track-b-clean-build`](track-b-clean-build.md)): ROTATE-v2
   sense-lens, appetite×form, two-stage gating, multi-candidate+leak-pick, clue-lens gates — all
   E2B-compensation ([[feedback-subtract-dont-port-for-new-model]]). **Survives** as portable core: the
   leak *policy* (`LeakPolicy`), the data layer, the pipeline shape, the map-pin/Haversine mechanic, the
   eval instruments. Bonsai's tuned scaffolds (v4 opener validated; clue-ladder + verdict to tune)
   *replace* the shed stack — thinner, purpose-framed, structured-facts-fed.
3. **Cross-platform prize → COLLAPSE THE FORK** (headline decision above). One llama.cpp narrator, both
   platforms; PCC off the critical path. The seam becomes a single `:narrator-bonsai` with an
   `expect/actual` load-path (JNI Android / Swift iOS); weights + scaffolds + leak policy shared in
   `commonMain`.
4. **The deferred features → folded into beat-2 Bonsai tuning, model-appropriately.** The big one:
   **responsive-clue-on-miss is no longer a separate feature — the tiered narrowing ladder below IS its
   evolved/expanded form** (clues fire in response to a failed guess, at the failure's altitude). The rest
   attach to the surface they touch: **verify the S68 builds** (giant Ask-Pip / `countryReached` path,
   postcard-in-opener, no "Follow the arrow") during the Test-2 bench build; the **captured closed-prompt
   tuning** — verdict-voice (ocean confab / LUKEWARM garble / far-band sameness → "don't describe the
   landscape/where the guess is" in the verdict); opener "a sign that said '[place]'" reflex (likely
   already handled by v4's no-sign-quote rule — confirm, don't re-add a rail); **weekday bleed → the
   live-facts lever** ([[project-live-facts-lever]], feed the real date); **ending variety + opener-echo**
   (S71 residuals) — all re-based E2B → Bonsai and read host-side alongside Test 1.
5. **Portable vs adaptation split (the Track-B spine), re-drawn for Bonsai.** Portable core
   (model-agnostic): data layer + map-pin/Haversine mechanic + eval instruments + leak *policy* + pipeline
   shape. Adaptation layer (now Bonsai's, not E2B's): the tuned opener/clue/verdict scaffolds + the
   GPU-first/CPU-fallback llama.cpp load path (`expect/actual`). Same principle as
   [`track-b-clean-build`](track-b-clean-build.md) — swapping the model is deleting a layer — but the layer
   is now **thinner** (subtraction, not the E2B compensation stack).

## Beat-2 sequencing (the tuning arc — each its own session, [[feedback-session-separation]])

Runs host-side first (decision #1), on Bonsai, mirroring the opener's proven arc. Steps 1–2 are cheap
host-side reads (no device); step 3 is the bench build; step 4 is the separate product codebase.

1. **Test 1 — host-side clue-generation read (THE gate, `quant-spike/`).** Cheapest-gate-first: before
   building any flow, confirm each ladder tier *has real clues* on Bonsai. Feed the three altitudes
   (country language/dish; stripped parent-region articles; structured town listings) for a handful of
   real places; read against the per-tier pass criteria (narrows at altitude / no bare-name
   [[feedback-answer-leak-definition]] / distinct from opener + other tiers). **The region row is the
   hinge** — it decides whether Tier 2 has clues or is arrow-only. Town proven (S71 L1); country + region
   unproven. (Full spec in "How we test it → Test 1" below.)
2. **Host-side verdict + opener-polish read (`quant-spike/`) — DONE S77** (see the outcome section below).
   *(original spec follows)* Tune the verdict
   surface on Bonsai (the captured verdict-voice items) + the residual opener closed-prompt items (ending
   variety, opener-echo, weekday-bleed via the live-facts lever). Small; shares Test 1's harness.
   **Apply the S76 clue lessons to the opener** (they transfer — same model, same data layer):
   - **Ending variety** — v4 *mandates* "head home", which homogenises the close the same way "headline"
     over-instructed the clues. **Drop the scripted ending; let it close on a grounded real detail** (the
     grounding rail let voice + closes emerge on their own in the clues). v4's termination came from the
     short-note *purpose*, not the "head home" line, so it should hold — verify it does.
   - **Grounding-rail framing** — carry the clue rail's "real specifics · no invented details · no generic
     scene-setting" into the opener against its residuals (the "a sign that said '[place]'" reflex +
     generic openings). It sharpens without prescribing voice; don't re-add rails v4 already handles
     ([[feedback-subtract-dont-port-for-new-model]]).
   - **Weekday-bleed → the live-facts lever** — feed the real date/weekday; S76 reconfirmed 1-bit uses
     fed facts faithfully, so a fed weekday displaces the confabulated one ([[project-live-facts-lever]]).
   - **Data-side (shared, already live in `fetch_context`)** — the opener inherits the **`alt=`-strip /
     keep-captions** cleanup and the **primacy effect** ([[project-1bit-vivid-detail-hijack]]): order the
     opener's fed sections so distinctive material leads, and remember **richness is gated on data
     density, not the prompt** — feed more real facts rather than instructing for richer prose.
   - **Opener-echo** (repeats its opening line) — read whether the grounded framing reduces it before
     adding any anti-echo rail.
3. **Test 2 — bench ladder build + playtest** (its own larger session — the game-structure change). Build
   the 3-tier ladder in the bench (reveal-and-advance, 3-guess reset, arrow all tiers, town =
   how-close-then-end, lazy per-tier fetch) + verify the S68 builds; playtest the *feel* (does each tier's
   clue help, does the ladder read as progress, is the tap-fest gone, is reveal-and-advance fair). (Full
   spec in "How we test it → Test 2" below.)
4. **Then Track-B — the clean product build** with the single `:narrator-bonsai` (both platforms), the
   tuned scaffolds, the portable core. Kicks off the new-product-app plan
   ([`track-b-clean-build`](track-b-clean-build.md), now re-based to Bonsai + single-narrator).

## The clue re-design — the tiered narrowing ladder (design hashed 2026-08-04, pre-planning)

> Input to the planning session, not the finished plan. Settles **the goal** for clues (the user's
> "settle the goal first, then work toward it if possible") before any Bonsai clue tuning. Grounds out
> the S68 finding ([[project-clues-are-country-level]]) that E2B clues resolve to country/region level —
> reframed here as: **region is the resolution a clue naturally sits at**, so feed it region data on
> purpose instead of getting there by accident.

### The core diagnosis (why today's clues fall flat)

The opener and today's batch-clues draw from **the same well at the same altitude** — pull an unused
town listing, narrate it. If the fresh listing happens to be one the player recognises, great; if not,
it's *lateral, not narrowing* — "more of the same." A clue's job must be redefined as **narrowing
relative to where the player is stuck**, which the batch design structurally can't do (it's generated
before the guess exists).

### The ladder (replaces the S65/S68 "clues locked until country-win" structure)

> **⚠️ SUPERSEDED IN ITS MECHANICS, KEPT FOR ITS INTENT (noted S95).** This section is the 2026-08-04
> design as it was hashed out, and its *shape* still governs — clues fire in response to a failed
> guess, at the altitude of the failure, three per rung with a reset, arrow everywhere,
> reveal-and-advance, town = how-close-then-end. **Three of its mechanics have since changed and the
> table below is out of date on all three:**
>
> - **`GIANT_COUNTRIES` no longer exists.** S94 deleted the nine hardcoded ISO codes for a live
>   **Wikidata P2046** area read on the country the demonyms already come from; ≥2.5M km² earns the
>   region rung. Same nine countries, from data rather than a table.
> - **It is N rungs, not a fixed 3** (user, S79) — the chain comes from the answer's own
>   reverse-geocode today and from the `IsPartOf` walk later. **There is no continent rung**, because
>   Nominatim has none.
> - **Distance bands operate WITHIN the current rung** (S94), so "tier" is no longer only a clue
>   altitude — it is also the scale warmth is measured against.
>
> The live build order is [`test-2-ladder-build`](test-2-ladder-build.md); the live session map is in
> [`session-93-the-clue-surface`](session-93-the-clue-surface.md).

Clues fire **in response to a failed guess**, at the altitude of the failure. Adaptive depth — normal
countries run 2 tiers, giant countries get the region tier in the middle (*originally the ~9
`GIANT_COUNTRIES` codes; now P2046 area ≥ 2.5M km²*):

| Tier | Trigger | Player gets | Cap |
|---|---|---|---|
| **1 · Country** | wrong country | arrow + **country-info** clues | 3 (reset) |
| **2 · Region** *(giants only)* | right country, wrong region | "right country" ack + **region-narrowing** clues + arrow | 3 (reset) |
| **3 · Town** | right country (+region) | **town-narrowing** clues + arrow + **end option** | 3 (reset) |

**Decisions locked (user, 2026-08-04):**
- **Arrow at every tier.** Triangulation-via-arrow is accepted — the game's objective is *engagement,
  not beating the player*; anyone who wants to cheat can just look it up. (Overrides the original
  arrow-post-win-only design and the S64 "km-only in country phase" caution.)
- **Reveal-and-advance** on exhausting 3 guesses at a tier — the ladder always progresses; the town tier
  stays a bonus.
- **Town tier = "how close can you get, then end"** — capping at 3 concedes the exact-town as a realistic
  win (kills the unlimited-tap-fest, e.g. Ouro Preto in 26) and makes it a closeness flourish. The real
  win is country (+ region for giants).
- **3 guesses reset per tier** — the anti-tap-fest, and what makes showing geometry early safe.

### Generation risk per tier (what's proven on Bonsai vs not)

- **Town (Tier 3):** strongest — structured Wikivoyage listings + descriptions (the S71 L1 win). Same
  altitude as the opener → the existing opener→town-clue dedup stays as-is.
- **Country (Tier 1):** unproven on Bonsai. Feedable facts = national language / national dish; the task
  is "nudge toward the country without naming it."
- **Region (Tier 2):** unproven **and** blocked on data we don't fetch. Needs a **parent-region
  Wikivoyage article** (Understand / cuisine / dialect prose), stripped of the region + city names.
  Coverage is good for US/AU/CA giants, thinner for RU/CN/BR/IN — so it needs a **safe-degrade gate**
  (no usable region article → skip region clues, arrow-only).

The enabling property: Bonsai **narrates fed in-context facts faithfully but confabulates from recall**
(S71). So each tier only narrows to the resolution we've *fed facts for* — clue quality is a
**data-fetch lever, not a prompt lever**.

### Fetch / data architecture (resolves the "keep clue info separate" question)

- **Lazy per-tier fetch** — fetch each tier's data when the player *enters* that tier (optionally
  background-prefetch the next tier). Rationale is **cost + on-device latency**, not leak: region/country
  data is a heavier fetch that *most games never reach* (you must nail the country first), and Bonsai
  already eats ~25 s on the opener — don't block game-start on data you may never use.
- **Leak into the opener prompt is a prompt-construction concern, not a fetch-timing one** — what you
  *fetch* ≠ what you *feed*; the opener message simply omits clue-tier data regardless of when it's
  fetched.
- **Newness = dedup-by-output, not partition-by-input** — keep the proven S57 mechanism (subtract the
  opener's *named* items from the clue pool; withhold opener *text* from the narrating lenses). Don't
  reserve listings up front — you can't predict the model's picks, so partitioning starves the opener or
  fails anyway. Extend the subtraction to **tier-vs-tier**.
- **Altitude separation gives newness for near-free** — country / region / town facts barely overlap, so
  cross-tier repetition is structurally low; residual risk is *within* a tier (≤3 same-altitude clues),
  handled by ~~the existing best-of-3-candidates~~ + dedup-against-revealed. (**S89/S94: attempts are
  now 1 on every surface** — best-of-N is a ranker and we only gate failure. Within-rung repetition is
  handled by the dedup alone.)

### How we test it

**Test 1 — host-side clue-generation read (the gate, `~/StudioProjects/quant-spike/`, on Bonsai).**
Cheapest-gate-first: before building any flow, confirm each tier *has real clues* on Bonsai. Feed the
three altitudes for a handful of real places and read the output:
- Country: language + national-dish facts → country nudge, no bare-naming.
- Region: 3–4 stripped parent-region articles (a couple of US states, a German state, an Aussie state)
  → region narrowing, no leak. **This is the hinge** — it decides whether Tier 2 has clues or is
  arrow-only.
- Town: structured listings → confirm the S71 win holds for *clues* on Bonsai.
- Cross-tier newness: run all three for the same place; check they don't overlap.
- **Pass criteria per tier:** (a) narrows at its altitude, (b) doesn't bare-name the answer
  ([[feedback-answer-leak-definition]]), (c) distinct from the opener + other tiers.

**Test 2 — bench flow build + playtest (after Test 1 says the tiers have clues).**
Build the 3-tier ladder in the bench app (reveal-and-advance, 3-guess reset, arrow all tiers, town =
how-close-then-end, lazy per-tier fetch) and playtest the *feel*: does each tier's clue actually help,
does the ladder read as progress, is the tap-fest gone, does reveal-and-advance feel fair. Separate,
larger session — the game-structure change.

### S76 Test-1 outcome (done — the gate passed for all three tiers)

The host-side clue read ran ([`session-76`](../dev-logs/sessions/session-76-clue-generation-read.md)):
**all three tiers produce real clues on Bonsai, zero leaks — the region hinge is answered YES** (a stripped
parent-region article yields genuine narrowing; Tier 2 is not arrow-only). The tuned **recipe** (generalizes
13/14): a **grounding-rail task** ("using only the details below · real specifics · no invented details · no
generic scene-setting"), **pick-one at town**, `alt=`-strip / keep-captions data cleanup, **eat-first**
section order (primacy effect: the leading section dominates). "Both prose *and* grounded" is achievable but
**gated on data density/cleanliness, not the prompt** (Germany's dense facts → rich+true; USA's thin facts →
true-but-dry). See [[project-clue-task-framing-steers-confab]] + [[project-1bit-vivid-detail-hijack]].

**The one persistent failure → the data-shape lever.** California (region) welds a fake "Wetsuits cuisine"
because stripping the compound answer-name from prose fragments it; every prose fix regressed or dulled
other places. **⇒ the region tier wants DISCRETE facts from a real structured source, not name-stripped
prose** — the concrete case that earns the **multi-source / on-demand data layer** (user's S76 steer: not
against new/deeper data, use the model's upper capacity). Constraint: the discrete facts must be *retrieved*
from a real source, never hand-authored ([[feedback-ai-driven-choices]]) — which is exactly what the queued
**agentic-retrieval capability probe** ([`agentic-retrieval-pcc`](agentic-retrieval-pcc.md)) gates.

### S77 outcome — beat-2 step 2 done (opener adopted at v9, verdict re-based at v6)

Full detail in [`session-77`](../dev-logs/sessions/session-77-opener-verdict-rebase.md).

**Opener.** Dropping the scripted "head home" close **solved ending variety and improved termination**
(all-candidate `ends_clean` 22/30 → 29/30 — it was *costing* termination). **Live weather + the real date**
(new keyless `fetch_live.py`) killed the Igls August-snow confab. But that close was doing **double duty**,
ending *and* story-arc, so removing it regressed the opener into a gazetteer; and the fix for *that*
(v6) collapsed naming, because **shape and register are separate knobs** — v6's framing selects an
impressionistic register in which a common noun is idiomatic, while naming is reportorial.
**v9 = v6's shape + v5's register clause**, and the two were never in conflict. **Adopted.**

**Verdict.** The no-landscape rail fixes the ocean confab; **LUKEWARM garble did not reproduce** on Bonsai
(an E2B artefact — do not carry a rail for it); **far-band sameness is a band-granularity problem, not a
prompt one** — feeding the real km *raised* cross-band overlap. Two revisions: **the second person is
load-bearing for correctness** (removing the voice directive removed the addressee and Bonsai made itself
the subject, inverting who is far off — S65's de-friending over-applied here), and **the band gloss is
load-bearing data** (stripped, every band collapsed to "far off", including HOT). **v6 adopted.**

**The methodology change (standing, applies to every future pass).** The whole v4→v9 lineage had only ever
seen the same ten anchors, so single-place swings were being read as signal. **Every pass now draws a
fresh random anchor set** ([[feedback-fresh-anchors-each-pass]]) via `draw_anchors.py`, which mirrors the
app's real data path (category pool → reject rules → Wikidata P17/P37 → balanced listings → L1
descriptions → live weather), drawn never picked. **Fixes must be general, never tailored or hardcoded to
one place's quirk.** The held-out read confirmed v9 better-or-equal on every axis on unseen places, **but
its naming advantage did not replicate** — the iterations chasing that were fitting the sample.

**The noise floor (measured on a second fresh draw).** Re-scored with one identical metric, the same v9
scaffold names 73% / 78% / 58% across three anchor draws — a **~20pp swing from the draw alone** — while
v4 and v9 name *identically* on the tuning set. **At n=10 anchors, any naming difference under ~20pp is
nothing; naming is not an axis to tune on.** v9's adoption rests on ending variety and termination, which
replicated. The same draw settled the wind-as-Beaufort-word change: its premise (recited wind figures) held
1/50 numeric vs 0/50 Beaufort, so it is **not adopted**.

**Design inputs to Test 2:** split the **FROZEN** band in `GuessScoring.kt`; **the verdict stays short and
geometric while the ladder's clue does the narrowing**; **native-language phrases** are a data-layer want
(Wikidata labels via P37 — [[project-linguist-signs-data-not-prompt]]), not a prompt rail.

### S78 outcome — the agentic capability probe is DONE (the data layer's shape is decided)

Full detail in [`session-78`](../dev-logs/sessions/session-78-agentic-capability-probe.md); the gate spec
+ outcome live in [`agentic-retrieval-pcc`](agentic-retrieval-pcc.md).

**Bonsai CAN drive a retrieval loop** — via its native tool-call format, with a lenient parser (it never
emits the opening `<tool_call>` tag), bounded by the category menu rather than a hop counter. **But the
A/B fork partly dissolves:** the multi-source data layer must exist and be category-addressed either way.

**⇒ The Track-B data layer is built as `get(category, anchor)`** — B (we orchestrate) calls it in a fixed
order; A (model-driven) lets the model call it. Adopting A later is a **narrator** change, not a
data-layer rebuild. Test 2 and the first Track-B build proceed on **B**, with the interface shaped so A
stays reachable.

Two inputs this adds to Test 2 / Track-B:

- **Retrieval is load-bearing, not an accuracy upgrade** — the pure-recall floor (place name only, zero
  retrieval) fails hard at 1-bit and leaks the town name **7/20 despite an explicit rail**. The model is
  the **narrator**, never the **source**. This raises the stakes on source *breadth*, which is what the
  S76/S77 convergence (prose blobs where discrete facts were needed) was already asking for.
- **KV-cache reuse across turns is a load-path requirement** if the agentic path is ever taken — it is what
  makes a hop cost ~36 generated tokens instead of a full generation.

## Deliverable of the arc

A generation pipeline (opener + clue + verdict) tuned on Bonsai-4B-Q1_0, behind a GPU-first/CPU-fallback
`PlaceNarrator` seam — the input that kicks off the **new-product-app plan** (the separate Track-B build).
