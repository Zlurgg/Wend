### Session 20 — Deliverable completed (Parts 2 + 3) + controllability-pilot kickoff

**A long single-session arc — docs + web research + corpus authoring, no production code.**
What began as "write Part 2 of the deliverable" became, as the user elected to continue at
each junction, the completion of the **entire Path-2 deliverable** *and* the **kickoff of the
controllability pilot**. Outputs, in order (details in the sections below):

1. **Part 2 — breakpoint map** (`deliverable/archive/part-2-breakpoint-map.md`) — the tier map, honestly graded.
2. **Part 3 — planning doc** (`deliverable/archive/part-3-planning.md`) — the A2+C recommendation + the two forward paths; **the deliverable is complete (all 3 parts).**
3. **Principle backfill** — `notes/methodology-principles.md` #19/#20/#21/#25 written in (the file had jumped #18→#22); every `#N` cited by the index + all 3 deliverable parts now resolves.
4. **Pilot picked + training-data research** — Path 2 chosen; web-researched the dataset landscape (no drop-in dataset fits → reuse the mechanism + grounding, generate only the form/voice slice); gutenberg-DPO considered + filed; per-ingredient HF/Kaggle search guide.
5. **Gold seed authored + saved** — `plans/pilot-corpus/` (the 8-form taxonomy + 32 hand-written examples across 4 anchor types).
6. **Milestone-0 harness scaffolded** — `tools/pilot/stock_baseline.py` (+ README): the first runnable pilot code, loading an instruct model and printing its output for one menu across all 8 FORM tokens (the stock baseline / the eventual tuned-vs-stock A/B via `--adapter`). Compiles + CLI + data-loading smoke-tested; no model run yet (needs the env).

**Next-session plan:** [`handovers/session-21-pilot-corpus-build.md`](../../handovers/session-21-pilot-corpus-build.md) — run the stock baseline, build the corpus, LoRA an easy base, run the tuned-vs-stock variety A/B (pilot gate 1).

---

#### Part 2 — the breakpoint map (deliverable, part 2 of 3)

**Writing session, no code, no measurement.** Continued the deliverable from S19's
[gap-audit](../../plans/deliverable-gap-audit.md) recommendation order: Part 1
(methodology) was drafted in S19, this session drafts **Part 2 (the breakpoint map)**.
Output: [`docs/deliverable/archive/part-2-breakpoint-map.md`](../../deliverable/archive/part-2-breakpoint-map.md).
Per [[feedback-session-separation]] each part is its own fresh session; this one synthesises
existing source docs, it does not produce new evidence.

#### What Part 2 is

The Path-2 core — *when each model tier earns its cost* — written as a synthesis layer over
`data-enrichment-direction.md` (the A1/A2/B2/B1 + C tier table), `manufacturer-hosted-tiers.md`
(the B2 verified-private-cloud landscape), the S19 Q5 latency results, and the Q1–Q5 status in
`investigation.md`. Structure follows the gap-audit's "Part 2 — The breakpoint map" outline.

The load-bearing design choice: **the map is honestly uneven, and says so up front.** Each tier
carries an explicit evidence grade rather than a uniform confident voice:

- **A1 self-bundled floor — measured.** Q1–Q3 at E2B; two limits named — data-thinness (solved
  by C, *not* a tier breakpoint) and the stock-beat variety floor (the one genuine A1 limit →
  the Path-2/3 hinge handed to Part 3).
- **C data enrichment — measured.** The orthogonal axis; highest-leverage *non-model* lever;
  Wikivoyage (50k/mo free) as the headline find; the 4096-token `.litertlm` cap caveat.
- **A1→A2 — inferred.** Probe 10, device-gated, never run; flagged as the central unmeasured step
  that Part 3's v1 recommendation rests on — stated as inference, not laundered into measurement.
- **A1→B1 — single-anchor.** Q4's first answer (Probe 5i / Jerusalem); the five-axis differential
  (#20 — framework substitutes structure for reasoning) and the compound place-name leak class
  (#21), both provisional pending cross-anchor work.
- **B2 verified-private cloud — named, un-probed.** Emerged mid-investigation; the availability +
  verifiability asymmetries (effectively iOS-only for a third-party app today); Probe 1f.
- **Q5 hardware floor — measured (latency).** SD 8 Gen 2+ floor now carrying the S19 GPU/CPU
  numbers (14.3 s GPU vs 38.0 s CPU per opener; prefill 8.3× / decode 2.2×), with the noted
  interaction that a long constrained-RAG menu (the C axis) makes the prefill stage the biggest
  single GPU beneficiary — the data lever and the hardware lever reinforce.

Closes with a one-read summary table and the map's single thesis: **you move up the model tiers
for range and reasoning (the variety floor, genuine multi-turn), not for reliability or facts —
the Part 1 framework and the C axis already supply those.** A1 + C clears the bar for a reliable
locale-clue narrative feature today.

#### Methodology / verification

Adversarial fact-check (fresh Explore subagent vs the doc + six source files) per the CLAUDE.md
workflow. Every numeric claim, principle citation (#8/#16/#20/#21), tier-table fact, probe number,
and evidence grade cross-checked. **One error caught and fixed:** the Probe 5h restatement had
drifted to "0/48 fabrication, 0/48 banned-conceit leaks" — corrected to the source's actual
metrics, "0/48 prompt-echo/fabrication (4a/4b), 0/48 opener-regurgitation." Everything else
verified clean. No build/tests (writing only).

#### Part 3 also drafted this session — the deliverable is complete

The user elected to continue past Part 2 into **Part 3 (future-product planning doc)** —
[`docs/deliverable/archive/part-3-planning.md`](../../deliverable/archive/part-3-planning.md) — after a planning
discussion that reframed the close around **two forward paths** the user wanted understood (and
which turned out to be Part 3's two pillars):

- **Path 1 — the platform move (A2 / B2 on iOS).** Apple's free tiers for a sub-2M-download indie
  dev: A2 (AFM 3 Core 3B / Core Advanced 20B-sparse, on-device, free, offline) + B2 (AFM 3 Cloud
  via PCC, free under 2M downloads, verified-private cloud — keeps user-data-locality though not
  offline). The **product recommendation**: a much better model for free, very likely dissolving
  the variety floor with no training. User's honest note captured: the cost isn't the inference,
  it's the **setup** — a return to `main`, merge, new branch, and standing up the iOS toolchain /
  A17 Pro+ device / Foundation Models path (the deferred `expect/actual` iOS arm). It's Probe 1f,
  un-probed; budget it as a phase, not an afternoon.
- **Path 2 — the controllability pilot (pre-registered Path-3 branch).** Train an easy open-weight
  model (Gemma 3 1B / Llama 3.2 1B / Qwen2.5 1.5B) for *controllability* — obedience to a `FORM=X`
  token so V5 form-rotation grips. User's honest note captured: the **corpus cost is the
  reluctance**, but the free route (reuse the S16/S18 batches + S13b recorder JSONs we already
  produced + a hand-written gold set + a free local teacher; free MLX/Colab compute) is **the most
  natural extension of the current work** — our own on-disk `(menu→postcard)` pairs are the seed
  corpus. Scraping stories off the internet is the one free shortcut that *doesn't* work (output
  without our grounded-menu input → trains free invention; unlabelled; licensing).

The **strategic spine** of Part 3 (the load-bearing observation): the two paths are partial
**substitutes** for the same wall (the variety floor) — and they don't compete for one slot.
**Path 1 = the product answer** (bigger model dissolves the floor for free); **Path 2 = the
research answer** (can a small open model be made steerable at all — conclusion-changing either
way). If Path 1 dissolves the floor for free, Path 2 stops being a product necessity and becomes a
portfolio/research finding — still publishable, just no longer urgent. Which one runs next depends
on whether the next phase is product-shaped (iOS spike) or research-shaped (the pilot). Part 3 also
covers what transfers A1→A2/B2 (constrained-RAG + C + structural patterns + eval-hygiene lift;
direct-suppression reflex work loosens) and flags the iOS-primary platform question (un-decided,
"comparative arm" framing).

Adversarial fact-check (fresh subagent vs the pilot doc + manufacturer-hosted-tiers +
data-enrichment + principles) on Part 3: AFM lineup, pilot design, decision gates, corpus, the four
iOS positions, A2+C all verified clean; fixed one shorthand (`ONLY_*` → spelled out). **Surfaced a
real pre-existing doc-sync gap (not a Part 3 bug):** the canonical `methodology-principles.md` jumps
#18 → #22 — it is **missing the full text of #19/#20/#21 (provisional) and #25 (candidate)** even
though `investigation.md`'s index lists them and all three deliverable parts cite them. Citations
are correct relative to the index, but the "cited here by #N" link doesn't resolve in the canonical
file. Backfilling those four into `methodology-principles.md` is a small queued cleanup.

#### Next steps (deliverable complete)

All three parts drafted — `docs/deliverable/` is the finished Path-2 deliverable. Remaining is no
longer *writing* but *doing* (or not):
1. ~~**Backfill `methodology-principles.md`**~~ **DONE this session** — wrote the full text of #19
   (purpose-framing), #20 (five-axis hosted differential / structure-for-reasoning), #21
   (compound place-name leak class) + #25 candidate (knowledge-stratified guesser spread) into the
   canonical file (it had jumped #18→#22). All deliverable `#N` citations now resolve; file is
   #1–#25 complete and in order.
2. **Path 1 — the iOS spike** (Probe 1f): merge to `main`, new branch, iOS toolchain, measure A2/B2.
   The product-shaped next phase.
3. **Path 2 — the controllability pilot** (gate 1): build the free form-conditioned corpus from the
   on-disk pairs + gold set, LoRA an easy model, A/B the variety read host-side. The research-shaped
   next phase, and the conclusion-changing one.
Per [[feedback-session-separation]] each is its own fresh session.

#### Path 2 picked + training-data sourcing researched (S20 continuation)

User chose **Path 2 (the controllability pilot)** as the next direction and asked the load-bearing
question — *is there existing training data we can use instead of generating our own?* Researched
the current (June 2026) dataset landscape (web search; sources logged in the pilot doc). **Answer:
no drop-in dataset exists, for a structural reason** — the corpus needs three properties at once
(grounding to our menu #2; a labelled *structural-form* axis; Pip's postcard voice + no-leak), and
every public family supplies one or two but never all three, always missing the property that's
*ours*: data-to-text (E2E/WebNLG/ToTTo/DART) has grounding, no form axis / wrong voice;
style-transfer parallel (GYAFC/CDS) has form-conditioning, no grounding / wrong taxonomy;
format-following (Tulu 3 / RLVR-IFEval; IFEval is eval-only) has the **controllability mechanism**,
no grounding/domain; travel-domain (TravelPlanner etc.) has domain, wrong task.

The useful reframe: the three properties source **separately**, which narrows what we generate.
(1) **Mechanism is reusable** — start from an instruction/format-tuned base (Gemma 3 1B-it / Llama
3.2 1B-Instruct / Qwen2.5-1.5B-Instruct), already knows *how* to obey a token; don't generate it.
(2) **Grounding is reusable** — our on-disk `(menu→postcard)` pairs (S16/S18 + recorder JSONs) have
it, they just lack a FORM label, so "generate" = *re-label + augment our own pairs*. (3) **Only the
form-diversity + voice slice is ours** — generate it, small; it *is* the thesis. Matches the field
norm (2025–26 strong small models all built by generate-your-own distillation; standard recipe =
seed → Self-Instruct/Evol-Instruct → **judge-filter**, the highest-value step).

Folded into [`custom-model-controllability-pilot.md`](../../plans/custom-model-controllability-pilot.md)
as two new sections: **"Reusing existing data"** (landscape + three-property reframe) and a concrete
**7-step "Creating the corpus" procedure** (pick instruct base → define ~8-form taxonomy as
conditions-not-examples #16 with an auto-verifiable column → reuse our menus → hand-write a ~24–40
gold set [the only real time cost] → bulk out with a free/paid teacher few-shot on the gold →
judge-filter on form-adherence/grounding/no-leak/voice → JSONL → hold out an eval split for the
tuned-vs-stock variety A/B). Corpus is small by design — diversity, not volume, is the lever.

**Then drafted + saved the gold seed (S20):** new [`docs/plans/pilot-corpus/`](../../plans/pilot-corpus/)
folder — `form-taxonomy.md` (the settled **8 forms** as conditions-not-examples #16 — CHRONO /
MOMENT / LIST / SNAPSHOTS / CAPTION / NOTEBOOK / LETTER / REVERSE — + the 6 design rules) and
`gold-seed.jsonl` (**32 hand-written examples = 4 menus × 8 forms**, balanced, JSON-validated). Menus
span the guesser-spread on purpose: `m1` mountain-village (obscure), `m2` famous-city (G1 giveaway),
`m3` coast (G3 sweet spot), `m4` inland wool-town (obscure). Two design rules surfaced authoring
these: **clue-sufficiency is invariant while length varies** (every form must reach the
country/region from the opener *alone* — short forms by density, never by going vague; mush is the
failure, not leaks) and **Pip's voice may shift across forms** (clipped NOTEBOOK vs warm LETTER vs
still MOMENT — a feature for a steering PoC, not drift). Considered + filed `sam-paech/gutenberg3-dpo`
and a per-ingredient HF/Kaggle search guide (no drop-in dataset; format-following SFT is the one
reusable hit; DPO de-slop is an optional Phase B). No build/tests (planning + authoring). Pilot still
**designed-and-queued, not run** — next human step when picked up is the teacher-bulk (step 4) over
~30–60 menus, few-shot on this seed.

**Then scaffolded the milestone-0 harness (S20, first runnable pilot code):**
[`tools/pilot/stock_baseline.py`](../../../tools/pilot/stock_baseline.py) + README. After a
"talk me through the hands-on path" exchange, the user asked for the lowest-commitment first
step — a harness that loads an instruct model and prints its output for one menu across all 8
FORM tokens, so the **stock baseline** is visible the moment an env exists. Design: mlx-lm
(Apple-Silicon default) + a transformers `--backend hf` fallback (Colab); lazy ML imports so the
CLI/data path runs without deps; reads menus from `gold-seed.jsonl`; FORMS + Pip system prompt
inlined (mirror `form-taxonomy.md`); `--bare` toggles token-only vs token+condition; an `--adapter`
flag makes the *same* harness the tuned-vs-stock A/B at milestone 4. Smoke-tested: `py_compile` +
`--help` + menu-load + prompt-build all green (no model run — needs `pip install mlx-lm`).
Throwaway-grade per [[feedback-engineering-bar]]. The point (told to the user): run this **first**
next session — it confirms the env, gives the A/B's stock half, and may *resize the pilot* if a
fresh instruct base already partly obeys a form token. The S21 handover now opens on it.
