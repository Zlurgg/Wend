### Session 18 (thread E) — Steps A+B: multi-country corpus + country-scope guesser pass

**Thread E build phase, Steps A and B done (Step C — the runner — not yet built).** Step A
generated the multi-country corpus the country-graded guesser needs; Step B ran the manual
ceiling/global-median guesser pass over it (no code, fresh-context Agents, exactly as S17 did for
UK). The pass **validated the flipped global-median persona** and surfaced a sharp, build-shaping
finding: **at country granularity the country rung is saturated — both tiers solve 24/24 — so the
discrimination (and the spread) lives at the region/town rungs, which vindicates the graded ladder
as load-bearing rather than optional.**

Data: [`session-18-stepb-country-guesser-poc.md`](../../test-results/session-18-stepb-country-guesser-poc.md)
· prompts (versioned): [`session-18-stepb-guesser-prompts.md`](../../test-results/session-18-stepb-guesser-prompts.md)
· corpus batch: `session-18-multicountry-openers-20260622-1537.json`.

#### Step A — the corpus (one device run)

Added `MultiCountryAnchors.corpus` (`OverpassClient.kt`) = the 8 UK anchors **+ Kyoto (Japan), Lyon
(France), Fez (Morocco), Salvador (Brazil)** — one distinctive place per new country, each verified
live to resolve to its city Wikivoyage article with full See/Do/Eat (Kyoto 53k / Lyon 118k / Fez
41k / Salvador 43k chars). `UkAnchors.seed` left untouched (the game's anchor pool is unaffected).
Harness pointed at the corpus at 2 repeats × 1 sample = **24 cells**; `batchIdPrefix =
session-18-multicountry-openers`. One on-device run, **0 errors**, all 24 openers rich and
town-level (Kyoto's Kinkaku-ji/Ryōan-ji/soba; Lyon's Fourvière/traboules/Saône; Fez's
tannery/medina/zellij; Salvador's Pelourinho/caipirinha). Compiles green.

#### Step B — the guesser pass (48 fresh-context Agents, 0 tool calls each)

Two tiers, one opener per agent, opener text inline only, no tools. Ceiling = knowledgeable
traveller; median = **global Geoguessr casual, NO home-country assumption** (the S17→country
change). Results:

- **Country rung saturated → zero spread.** Ceiling 24/24 *and* median 24/24. Distinctive countries
  leak through cues the casual can't miss and the writer can't hide without mush: English narration
  → UK (even obscure Whitstable/Keswick reached "UK" from language + pub/ale + cool maritime
  climate); French vocab → France; Portuguese + caipirinha → Brazil; matcha + Zen rock garden →
  Japan; medina + dye-pit tannery + zellij + mint → Morocco. The **"if names stripped"** answer was
  *still yes (reaches country)* on essentially every median cell.
- **G2 copy-to-win DISSOLVED (0/24)** — exactly as the granularity decision predicted. S17's median
  won 8/24 UK cells purely by transcribing the printed obscure town name; at country scope copying
  "Whitstable"/"Fez" yields no country without already knowing it. Median buckets: **(c) triangulated
  17 · (a) recognised-famous-name 7 · (b) copied-unknown-name 0.** Bare town-naming is **fully
  declawed as a leak** at country granularity (confirms the player-relative leak definition live).
- **Discrimination moved to the town rung (~15/24 spread).** Ceiling pins the town on ~all 24; the
  median reaches town only for globally-famous places (Edinburgh, York, Cambridge, Kyoto-r0) and
  stalls at country/region for the obscure ones (Bristol, Whitstable, Keswick, St Ives, Fez-town,
  Salvador-town, Lyon-town). The median's ladder score = *how far up it climbs* — country always,
  town iff famous.

#### What it changes for Step C (and the granularity decision)

The S17.5 "country-graded ladder" decision is **vindicated, not reversed — and sharpened**: the
*graded ladder is mandatory*, because no single rung discriminates (country trivial/saturated, town
too hard for casuals except on famous anchors). Concretely for the runner:

1. **Score the ladder with partial credit** (country → region → town), LLM-judge over guess-vs-truth
   (so "the Lakes"/"Cumbria"/"Lake District" match), never substring. A binary country check reads a
   meaningless flat 100%.
2. **The median is the discriminating tier; the metric is its ladder-climb height.** The G3
   "design sweet spot" is now the **country-reached-but-town-not** band, not S17's resolve/don't
   binary. Iteration target: grow that band.
3. **G2 gone → thread B's "don't print the obscure token" lever is unnecessary at country
   granularity** (bare town-naming is a clue). The country-scope leak surface shrinks to a bare
   *country* statement ("I'm in Japan today") — absent in all 24 openers.
4. **Saturation is a small-distinctive-set artefact that full corpus breadth dissolves — don't
   design the runner around it.** (User framing, S18 close.) The median nailed each country from a
   *single coarse cue* only because the PoC's countries own their fingerprints uniquely (English→UK,
   Portuguese+caipirinha→Brazil, medina+tannery→Morocco). At the end-game corpus (many places +
   landmarks per country, most/all countries) those cues stop resolving — English no longer → UK
   with USA/Ireland/Australia in; Portuguese no longer → Brazil with Portugal/Angola in — so the
   country rung goes from saturated to genuinely discriminating. **Full breadth supplies the
   confusable clusters for free**, so Step D's job is *achieve breadth*, not hand-pick neighbours.
   Durable at scale: famous-landmark days stay intrinsically G1-easy (fame is unhideable → each
   country gets a built-in difficulty range from its landmark vs ordinary-town anchors), and the
   ladder + median persona are corpus-size-robust (why Step C builds now).

#### Methodology

- **Global-median persona validated** → safe to hardcode into the runner (clean attributable
  reasoning, honest niche-flagging, no home-country bias).
- **#25** (knowledge-stratified spread vs eyeballed extraction) holds and gains a *rung-dependent*
  refinement: the spread is flat at country, wide at town; a single all-knowing judge returns flat
  100% at every rung, so only the ceiling-vs-median gap *at the finer rungs* separates giveaway from
  clue. Promotion still pending the automated runner corroborating on a second corpus (#23).
- Kept AI-driven ([[feedback-ai-driven-choices]]): guessers reason from text only; scoring grades
  guess-vs-truth + buckets the reasoning; the anchor-token grep stays a descriptive field.

#### Honesty / limits

Spike-grade, N=1 per cell per tier, single batch, Claude-as-both-tiers (cannot truly un-know → bias
toward over-solving, so country-rung saturation may *overstate* real-human ease; the "if-stripped"
column is the honest signal and also said yes nearly everywhere). One data slip: Fez-r1 names
"Hassan Tower" (Rabat, not Fez) — still Morocco, country-correct. No build/tests beyond Step A's
compile (offline analysis over pulled JSON).

#### Step C — the offline runner (built + offline-verified, real run pending)

Built `tools/guesser_eval/` — the automated re-runnable instrument that replaces the Step-B manual
Agent pass. Shape: for each opener × 2 tiers (ceiling + global-median, the **validated Step-B
personas**, versioned in `prompts.py`), guess (opener text only, no anchor/truth) → LLM-judge the
guess against per-anchor ground truth → **superset-enforce + score on the country→region→town
ladder** → bucket + aggregate. Output: the ceiling-vs-median **spread per rung** + the **G1/G2/G3
distribution** + per-cell records — *not* raw correctness.

Design (engineering bar — product-shaped, re-run across future prompt iterations):
- **Pure, dependency-free scoring core** (`scoring.py`: superset, ladder-score, spread-class,
  G-bucket, aggregate) → unit-tested by `test_scoring.py` (`python test_scoring.py`, no pytest, 9/9
  green). LLM calls are thin + pluggable around it.
- **LLM judge** (not substring) for synonym tolerance — "the Lakes"/"Cumbria"/"Lake District" match;
  anchor-token grep stays a descriptive field, never the leak metric ([[feedback-ai-driven-choices]]).
- Anthropic SDK via `messages.parse(output_format=PydanticModel)` (structured output validated at the
  SDK layer); guessers use adaptive thinking, judge does not (cheaper). Default `claude-opus-4-8`;
  `--judge-model claude-sonnet-4-6` is the cost lever.
- **Offline `--mock` path** + a bare-Python pydantic fallback → the whole pipeline runs with no API
  key, no SDK install, matching the repo's no-requirements convention. Verified end-to-end over the
  real S18 batch: mock (always-guess-UK) returns the expected 16/24 country-solved (8 UK × 2) + 8
  mush (foreign) + 0 region/town → plumbing + scoring are correct.

**Not yet run for real** — that's a billed API pass, and Step B already produced the one-batch manual
measurement, so the runner's payoff is *cheap re-runs* against future prompt iterations (thread B) and
the Step-D corpus. Real run = `python -m guesser_eval <batch>.json` with `ANTHROPIC_API_KEY` set. v1
is **opener-only**; progressive-clue scoring (S13b recorder JSONs) is the next cut.

#### Next

Real run of the Step-C runner (when a key's available), then Step D (expand the corpus toward
breadth — a `corpus.GROUND_TRUTH` entry + a `MultiCountryAnchors.corpus` anchor + one device batch
per country). Read the updated S18 handover SETTLED + Sequence + the Step B results doc.

#### Session close — strategic re-orientation (no code)

Late-session the user flagged **drift**: we keep building instruments (S13b recorder, now the S18
guesser-eval) while the *stated* deliverable — planning docs that seed a future product, landing on
one of the three outcome paths — sits unassembled. Re-anchored on purpose: Q1–Q4 substantially
answered, data-thinness solved (S16), the binding limit characterised (S14b) → **likely enough to
write the deliverable.** User chose **"audit the gap first"** for next session (map what the Path-2
deliverable needs vs what the docs already hold). Two process rules locked this session:
[[feedback-guesser-eval-explicit]] (never run the eval — 48-agent pass OR billed runner — as
routine) and the clarification that a **real runner pass spends API $ but does NOT spawn agents or
eat session context** (unlike the Step-B manual pass).

Then the user surfaced a genuinely new, high-ceiling thread: **train a controllable small model.**
We already ship an open model (Gemma E2B, used stock); fine-tuning is the unused 4th refinement axis
and literally **Path 3**. Reframed the goal away from "train it to write better postcards" (style
transfer) to **train it to obey an external form/style token** — the pipeline holds the
variety-state it always had; the model becomes *steerable*, fixing the one floor the framework can't
(S14a/b stock-beat armature, S16 sameness). Established it's **trainable in-house for free** (Apple
Silicon MLX or free Colab/Kaggle T4 — the cost is *corpus generation*, not GPU), with free corpus
routes (free local teacher / reuse on-disk pairs / hand-written gold set) and why **scraping stories
doesn't work** (output without our grounded inputs + form labels + licensing). Sketched it as a
design-only plan: [`custom-model-controllability-pilot`](../../plans/custom-model-controllability-pilot.md).
Its eval harness is the S13b recorder + S18 guesser-eval — so the "drift" instruments are this
thread's fitness function. Next-session fork captured in
[`session-19-audit-vs-pilot`](../../handovers/session-19-audit-vs-pilot.md): run the gap-audit, and
have it weigh the pilot as the top build-vs-write candidate. No build/tests (planning + doc).
