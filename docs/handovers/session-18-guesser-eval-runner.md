# Session 18 Handover — Guesser-eval runner (thread E, build phase)

> **STATUS (cold-pickup, updated 2026-06-22 at S18 Step C build).** Planning **DONE** (country-graded ladder). **Steps A, B & C DONE** — corpus generated, manual guesser pass run, and the **runner built + offline-verified** (`tools/guesser_eval/`; scoring core unit-tested 9/9; full pipeline runs over the real S18 batch via `--mock`, no key needed). The runner has **not been run for real yet** (a billed API pass; Step B already produced the one-batch measurement, so the payoff is cheap re-runs against future prompt iterations + the Step-D corpus). **A real run is GATED on an explicit user ask** ([[feedback-guesser-eval-explicit]]) — it's a billed pay-per-token API pass, and the heavy 48-agent Step-B pass is too; never fire either as routine. Offline `--mock` + `python test_scoring.py` are free and fine any time. When the user asks for a real run: `python -m guesser_eval <batch>.json` with `ANTHROPIC_API_KEY`. **Then Step D** (expand the corpus toward breadth — a `corpus.GROUND_TRUTH` entry + a `MultiCountryAnchors.corpus` anchor + one device batch per country). v1 is opener-only; progressive-clue scoring (S13b recorder JSONs) is the next cut. See [`session-18-step-ab-country-guesser`](../dev-logs/sessions/session-18-step-ab-country-guesser.md) (Step C section) + `tools/guesser_eval/README.md`. Carry forward the Step-B findings below.
>
> **What Steps A+B settled (don't re-derive):** (1) **Global-median persona VALIDATED** — clean reasoning, honest niche-flagging, no home-country bias → safe to hardcode; prompts versioned at [`session-18-stepb-guesser-prompts`](../test-results/session-18-stepb-guesser-prompts.md) (v1). (2) **The COUNTRY rung is SATURATED** — both tiers solved 24/24 → zero country-rung spread (distinctive countries leak through unhideable language/cultural cues; "if names stripped" still reaches country). (3) **G2 copy-to-win DISSOLVED (0/24)** as predicted (S17 was 8/24) → bare town-naming fully declawed as a leak at country scope; thread-B's "don't print the obscure token" lever is unnecessary at this granularity. (4) **Discrimination lives at the TOWN rung (~15/24 spread):** ceiling pins town on ~all, median reaches town only for globally-famous anchors → **the graded ladder is mandatory** (no single rung discriminates) and **the median's ladder-climb height is the fitness signal** (G3 sweet spot = country-reached-but-town-not). (5) **Saturation is a small-distinctive-set artefact that full corpus breadth dissolves — do NOT design the runner around it.** The median nailed each country from a single coarse cue (English→UK, Portuguese+caipirinha→Brazil, medina+tannery→Morocco) only because the PoC's countries own their fingerprints uniquely. At the end-game corpus (many places + landmarks per country, most/all countries) those cues stop resolving (English no longer → UK with USA/Ireland/Australia in; Portuguese no longer → Brazil with Portugal/Angola in) → the country rung goes from saturated to discriminating. Full breadth supplies the confusable clusters *for free*, so Step D's job is **achieve breadth**, not hand-pick neighbours. Durable at scale: famous-landmark days stay intrinsically G1-easy (fame is unhideable), and the ladder + median persona are corpus-size-robust (why Step C builds now).
>
> **Original Step-A/B plan + rationale preserved below for the record.** Planning rationale: [`session-17.5-s18-planning`](../dev-logs/sessions/session-17.5-s18-planning.md).
>
> **Written 2026-06-22 at S17 close.** Thread E's **Step 0 proof-of-concept is DONE** ([`session-17-guesser-eval-step0`](../dev-logs/sessions/session-17-guesser-eval-step0.md)); this session is the **build phase** — automate the loop into a runner. Read this *instead of* leading with the original [`session-17-guesser-eval-loop`](session-17-guesser-eval-loop.md) handover, which predates Step 0 and still carries the pre-correction (omniscient) leak framing. The original is fine for the *why*; this file carries the *now*.

## What Step 0 settled (don't re-derive)

Ran 48 fresh-context no-lookup guessers (24 ceiling + 24 median-player) over the S16 batch's 24 openers, opener text inline only, 0 tool calls each. Findings that change the build:

1. **One guesser is not enough — the metric is the SPREAD across knowledge tiers.** The ceiling (omniscient) guesser solved 24/24 — a useless flat 100%. An all-knowing judge *cannot* separate a giveaway from a clue. The signal lives in ceiling-vs-median:
   - solved by **both** tiers → **giveaway** (real leak)
   - solved by **ceiling only** → **knowledge clue** (the band we want to grow)
   - solved by **neither** → **generic mush** (the worst outcome)
2. **The leak is player-relative — fame, not naming.** Bare-naming an obscure place ("started at Llanberis", "into Keswick") did **nothing** for the median player (flagged niche, reached the region via *other* cues — Snowdon's fame, slate, "fells"). The leak vector is place **fame**, not the printing of an obscure token. See the reframed [[feedback-answer-leak-definition]] (player-relative; spread-not-substring; enemy is mush not leaks).
3. **The median split (the target distribution to reproduce + move):**
   - **G1 fame-giveaway (12 cells):** Edinburgh / York / Cambridge / Snowdon — solved from famous landmarks even names-stripped. **Intrinsic** — can't hide without mush. Lever is *rules* (guess granularity, fewer clues), not prose.
   - **G2 copy-to-win (8 cells):** Keswick / Whitstable / St Ives — casual player wins **only by transcribing the printed town name** while admitting it can't place it. **The one fixable leak** — don't print the obscure town's exact token. Same lever as "the Minster" vs "York Minster".
   - **G3 real headroom (4 cells):** Bristol-via-Banksy, Keswick-via-fells, Whitstable-via-oysters — no copyable name → casual gets region, expert pins town. **The design sweet spot, and richer data is what produced it.**
4. **Iteration target:** grow G3 by killing G2's copy-to-win (don't print the obscure exact token) — **not** by stripping texture (that's the road back to S14a mush).

Data + per-cell tables: [`session-17-step0-guesser-eval-poc`](../test-results/session-17-step0-guesser-eval-poc.md).

## SETTLED (planning session 2026-06-22): guess-match granularity = COUNTRY-graded

The load-bearing design choice is **decided** (user call). Geoguessr-true: the guess target is **country**, scored as a **graded ladder country → region → town** (closer guess = more credit, not binary). Region and town were both considered and rejected as the *single* granularity; the reasoning chain (keep for context):

- **Town** rejected — every printed-token cell is a giveaway; and it only challenges players who already know UK micro-geography.
- **Region** rejected as the ceiling — region names only work for *countries you know well*. A player dropped in a French town won't name the French region; region granularity silently assumes a home-country player.
- **Country chosen** — the original Geoguessr inspiration, and the move that **converts place-names and region-names from giveaways into genuine clues**: "Cornwall" / "Tate St Ives" / "the Lake District" all just point at *the UK*, reachable only by *knowing* those are British. Nothing on the page is the answer; everything is a clue you convert with knowledge.

**Crucial distinction — this is NOT the deferred S14 country-scope narrative coarsening.** S14 ([`session-14-country-scope`](session-14-country-scope.md)) proposed coarsening *what Pip writes* (country-level travel impressions) — which would throw away the rich Wikivoyage town detail S16 validated. **Here, Pip's narrative stays specific and town-level (unchanged); only the *guess target* widens to country.** Richness stays, the ruler coarsens. This keeps the conceit ("Pip really went to a specific real place") *and* gets the Geoguessr win-condition — resolving the S14 conceit worry. It partially **un-defers S14**: only the anchor-list-and-corpus half, not the narrative-coarsening half.

Consequences baked into the build:

1. **Graded scoring, not single-granularity.** Score country (floor) → region → town as a ladder. This is Geoguessr-faithful *and* it makes the runner robust across corpora (see corpus note below). First rung of the eventual hot/cold similarity scoring (Köppen climate / language-family / cultural-distance — `location-data-api-options`); don't build that now, but the ladder is its first step.
2. **Correctness is a superset up the ladder** — naming the town proves the region and the country; naming the region proves the country. Grade with an LLM judge over guess-vs-truth (so "the Lakes" / "Lake District" / "Cumbria" all match), **not** substring.
3. **CORPUS MUST GO MULTI-COUNTRY for country-granularity to mean anything.** The current UK-only S16 batch scores a **flat 100% at country level for every tier** (Edinburgh, York, slate, oysters → unmistakably UK to ceiling *and* median) → zero spread → the runner measures nothing at the country rung. This forces a multi-country corpus *and* re-sequences the session: a **country Step-0 (corpus + manual guesser pass) comes before the runner build** — see the "Sequence" section below.
4. **Leak policy relaxes further.** Place + region names are *clues* at this granularity, not leaks. The only thing left to suppress is a bare *country* statement ("I'm in Japan today") — rarer and easier than the town-naming case.

Pip's narrative: **unchanged** — specific, rich, town-level (keep the S16 Wikivoyage data layer as-is). Target tier: **median player** (challenge-not-stump).

## Sequence — Country Step-0 FIRST, then the runner

**Re-sequenced 2026-06-22 (supersedes the earlier "build runner on UK data first" lean).** The country-granularity decision changes the *guesser itself*, not just the scoring rule — so building the runner around the UK-town guesser would mean re-authoring the load-bearing artefact (the prompts) and re-deriving the buckets anyway. Two things are granularity-dependent and must be settled *before* the runner is built around them:

- **The median persona flips.** Step 0's median assumed UK-resident knowledge ("knows famous UK cities/parks, not small villages"). The country-scope median is a **global Geoguessr casual** — recognises scripts, world landmarks, climate, broad cultural markers, **no home-country assumption** (the "drop me in France and I won't name the region" case).
- **The G1/G2/G3 taxonomy may transform.** It was derived from UK-town observation. At country scope G1 fame-giveaway survives (Eiffel Tower → France), but **G2 copy-to-win largely dissolves** (copying a town name no longer wins without knowing its country — the whole reason country was chosen) and G3 grows. Per #23, don't *assume* the UK taxonomy transfers — measure it.

The runner *plumbing* (pull JSON → drive agents → LLM-judge grade → bucket → output spread) is granularity-agnostic and survives either way; only the prompts + buckets are throwaway if built on UK data. So build the runner **once**, against the validated country-scope guesser.

### Step A — generate a small multi-country corpus (the one device-run prerequisite)

Expand the anchor list with a handful of **distinctive countries** — ~6-8 is enough for the PoC (Japan, France, Egypt, Morocco, Brazil, India), not the full 20-30 yet. Generate one batch through the **S16 Wikivoyage-primary pipeline** (already resolves worldwide — the post-14b coverage audit confirmed 14/14 diverse global anchors incl. remote villages all return See/Do/Eat). Keep Pip's narrative town-level and rich (unchanged). This is the prerequisite the old plan was dodging.

### Step B — country Step-0: manual guesser pass (no code, exactly as S17 did for UK)

Run a manual ceiling + global-median guesser pass over the Step-A openers (fresh-context Agents, opener text inline only, no tools). Purpose: validate the **global-median persona** and confirm **whether/how G1/G2/G3 transforms at country scope** before hardcoding any of it. Cheap, no build. Output: the country-scope guesser prompts (kept) + the country bucket taxonomy.

### Step C — build the runner around the validated country guesser

**Offline runner over pulled JSON.** Inputs: the Step-A multi-country batch (primary) + existing S16 UK batch + S13b per-game recorder JSONs (`externalFilesDir/game-sessions/{id}.json` — carry verbatim openers + clue cells + ground-truth). Shape:
1. **≥2 knowledge tiers, not one.** Ceiling + global-median personas — the prompts validated in Step B (not Step 0's UK-tuned prompts). Each guesser: **fresh context, opener text only, no anchor label / menu / answer-bearing context, no tools/web.**
2. **Score per cell on the graded ladder** (country → region → town): LLM-judge guess-vs-truth at each rung (superset up the ladder); bucket from the tier spread + cited cues + the "if-names-stripped" answer. Anchor-token grep is a **logged descriptive field, never the leak metric** ([[feedback-ai-driven-choices]] — the guesser reasons; our code only grades + greps structure).
3. **Outputs:** per-rung tier spread + G1/G2/G3 distribution + per-cell failure reasons (the gradient). **Raw correctness is not a metric** (flat ~100% at the ceiling; flat 100% at the country rung on a UK-only corpus — which is why the country rung is measured on the Step-A corpus).
4. **Then progressive-clue scoring** (untested in Step 0, opener-only): reveal clue cells one at a time, re-ask each tier, measure clues-to-solve at each knowledge level. The recorder JSONs carry the clue cells.

### Step D — expand the corpus

Once the runner reads clean on the ~6-8-country PoC, grow the anchor list to the full distinctive country set (~20-30) for the production measurement. The UK S16 batch stays useful for the region/town rungs (it just reads flat at the country rung).

**Engineering bar** ([[feedback-engineering-bar]]): the runner is an analytical instrument re-run across future prompt iterations → product-shaped (real tests, clean structure), unlike a throwaway batch script. The guesser *prompts* are the load-bearing artefact — keep them in one place, versioned. The Step-A anchor additions are also product-shaped (they feed the real corpus); the Step-B manual pass is throwaway.

**Secondary (optional):** an on-device-model-as-guesser tier — cheaper, fully automated, but weaker and slightly circular (same model that wrote it). Keep it a *third* tier, not a replacement for the hosted ceiling/median.

## Open design questions

**Settled in the 2026-06-22 planning session** (don't re-litigate): guess-match granularity = **country-graded ladder** (country→region→town); scoring = **graded, LLM-judged** (not binary, not substring); sequence = **country Step-0 first** (multi-country corpus + manual guesser pass), *then* build the runner around the validated country-scope guesser. See the SETTLED + Sequence sections above.

Still open:
1. Hosted-guesser mechanism: in-session fresh-context Agents (Step 0's method — clean, repeatable) vs Workbench paste (Probe 5i precedent). Agents are the natural fit for an automated runner.
2. Median-tier honesty: Claude-as-median can't truly un-know (biases *toward* over-solving → G3 understated; at country granularity the bias is *worse* — Claude knows world geography too). The "if-names-stripped" answer is the load-bearing signal. The genuinely-ignorant fix is the on-device-model-as-guesser third tier (it actually doesn't know), but it's weak + slightly circular — a later add, not v1.
3. Multi-country anchor list: which ~20-30 countries, and the region/town ground-truth keys per anchor for the graded ladder (defining answer keys is grading config, fine to hardcode — not content-filtering).
4. Region-key definition for the ladder's middle rung: clean for natural anchors (Snowdon→Snowdonia, St Ives→Cornwall), fuzzier for cities (Edinburgh→"Scotland" almost free, or "the Lothians" obscure; York→"Yorkshire"). The LLM judge absorbs most of this, but the canonical label per anchor still needs picking.

## #25 promotion criterion

Provisional **methodology principle #25 (evaluation):** *at small-model scale, substitute a knowledge-stratified guesser spread (ceiling vs median player) for eyeballed user-extraction; the gap between knowledge levels separates a giveaway from a clue — a single all-knowing judge cannot.* Triad with #14 + #24. **Promote to a numbered principle in `investigation.md` only once the runner corroborates the spread on a second corpus** (#23 — no commit on N=1; Step 0 was one batch).

## Position in the roadmap

Order is **E → B → A** ([`post-14b-roadmap`](post-14b-roadmap.md)). This finishes E. Then:
- **B (V5 form-rotation)** — now gets the guesser-eval runner as its fitness function instead of eyeballing. **Coordinate `Prompts.kt` edits if run close to this** — E's "don't print the obscure token" lever (G2→G3) is a writer/distiller change that overlaps B's prompt work.
- **A (Q5 GPU latency)** — last, needs the physical CPH2581, self-contained.

## Read-first

- [`session-17-guesser-eval-step0`](../dev-logs/sessions/session-17-guesser-eval-step0.md) — what Step 0 found (this build's premise).
- [`session-17-step0-guesser-eval-poc`](../test-results/session-17-step0-guesser-eval-poc.md) — the data, per-cell tables, and the **two guesser prompts to reuse**.
- [[feedback-answer-leak-definition]] — the reframed (player-relative) leak definition.
- [[project-guesser-eval-loop]] + the original [`session-17-guesser-eval-loop`](session-17-guesser-eval-loop.md) — the *why* (mimic-training feedback); this file supersedes its build framing.
- `GameSession.matchesGuess` + S13b `SessionRecorder.kt` — ground-truth + scoring starting points.
- Methodology #14, #24 (the user-extraction gap this instrument fills).
