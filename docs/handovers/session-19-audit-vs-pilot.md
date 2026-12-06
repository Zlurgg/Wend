# Session 19 Handover — deliverable gap-audit vs the controllability pilot

> **Written 2026-06-22 at S18 close.** S18 (thread E, guesser-eval) is **done**;
> a mid-session strategic re-orientation surfaced (a) that the investigation may
> have drifted into instrument-building vs its stated deliverable, and (b) a new
> high-ceiling thread — **train a controllable small model**. Next session has a
> genuine fork. Read this first.

## Where S18 left things (done, committed)

- **Thread E (guesser-eval) complete.** Step A (multi-country corpus: 8 UK +
  Kyoto/Lyon/Fez/Salvador), Step B (manual ceiling/global-median pass), Step C
  (the offline runner `tools/guesser_eval/`) — all committed (`f27cfbd`,
  `64afc23`). Key finding: at country granularity the **country rung saturates**
  (both tiers 24/24), **G2 copy-to-win dissolved (0/24)**, discrimination moved
  to the **town rung** → the **graded ladder is mandatory**; and saturation is a
  small-distinctive-set artefact that full corpus breadth dissolves. See
  [`session-18-step-ab-country-guesser`](../dev-logs/sessions/session-18-step-ab-country-guesser.md).
- **The runner is gated explicit-only** ([[feedback-guesser-eval-explicit]]) — a
  real run is billed API; offline `--mock` + `python test_scoring.py` are free.
  Do NOT run the eval (manual 48-agent pass OR a real runner pass) as routine.
- No billing/API key on the current machine — factor this into any plan.

## The re-anchor (the actual purpose)

Wend is **not** the thing shipped. The deliverable ([`investigation.md`](../investigation.md))
is **planning docs that seed a future product**, landing on one of three paths:
**Path 1** methodology · **Path 2** methodology + **breakpoint map** · **Path 3**
negative finding / "train a specialised model instead." Q1–Q4 are substantially
answered; Q5 partial (GPU runs on-device, latency unmeasured = thread A). The
data-thinness problem is solved (Wikivoyage, S16); the binding limit is
characterised (S14b: opener armature mostly prompt-prescribed → on-device-fixable,
with one E2B floor — the watched-stranger reflex + day-to-day sameness).

**Honest read: we likely have enough to write the deliverable, and have been
deferring it while extending instruments. That's the drift.**

## The fork for Session 19

The user picked **"audit the gap first"** as next-session direction — but a new
thread appeared that the audit must now weigh against. Two live options:

### Option A — Deliverable gap-audit (the chosen direction)

Map exactly what the Path-2 deliverable (breakpoint map + future-product planning
doc) needs vs what the docs already contain; produce a **writing outline + gap
list + a build-vs-write decision per gap.** Cheapest way to answer "are we done?"
No code, no probes, no agents (do it by reading — the candidate docs are
`methodology-principles.md` (24 principles), `data-enrichment-direction.md`
(A1/A2/B2+C tiers), `manufacturer-hosted-tiers.md`, `on-device-ai-notes.md`,
`investigation.md`'s outcome paths + process nucleus). **Method note:** the user
stopped a doc-state survey at S18 close because it's a *planning* task for a fresh
session ([[feedback-session-separation]]) — start it fresh here.

### Option B — Controllability pilot (the new high-ceiling thread)

[`docs/plans/custom-model-controllability-pilot.md`](../plans/custom-model-controllability-pilot.md)
— design-only, written this session. Thesis: **training a small open model for
*controllability* (obedience to an external "today's form = X" token) makes the
pipeline's variety levers grip where they slide off the stock model** — attacking
the one floor the framework can't cross (S14a/b stock-beat armature, S16 variety
collapse). This is literally **Path 3**, pre-registered. Decoupled pilot model
(easy-to-train Gemma 3 1B / Llama 3.2 1B / Qwen2.5 1.5B) from production E2B;
LoRA trainable **in-house free** (Apple Silicon MLX or free Colab/Kaggle T4); the
**only real cost is corpus generation** (and even that has free routes — free
local teacher, reuse on-disk pairs, hand-written gold set; scraping stories does
NOT work — see the doc). Reuses the S13b recorder + the S18 guesser-eval as its
fitness function (so the "drift" instruments become this thread's eval harness).

### How they relate — what Session 19 should actually do

**They are not mutually exclusive, and the audit is the deciding instrument.** The
gap-audit's job grows: not just "what does the deliverable need," but **"is the
honest answer to write-it-now, or is the controllability pilot the missing
experiment that changes the answer?"** Recommended Session 19: **run the
gap-audit (Option A), and have it explicitly weigh the pilot (Option B) as the
top-of-list build-vs-write candidate.** Output: a decision — write the
deliverable now, or run the pilot first because it would sharpen the Path-2/3
answer.

## Roadmap context (unchanged, for reference)

Post-14b order was **E → B → A**. E is now done. **B** (V5 form-rotation,
emulator-only) and **A** (Q5 GPU latency, needs the physical CPH2581) remain — but
note the controllability pilot, if pursued, **supersedes B's premise** (B patches
variety around the stock model; the pilot fixes the model). The audit should
fold that in too.

## Uncommitted at close

- `docs/plans/custom-model-controllability-pilot.md` (this thread's design)
- `docs/handovers/session-19-audit-vs-pilot.md` (this file)
- S18 dev-log close note (the re-orientation)
(plus the explicit-eval memory, written this session, lives outside the repo.)

## Read-first for Session 19

- This file.
- [`custom-model-controllability-pilot`](../plans/custom-model-controllability-pilot.md) — the pilot design.
- [`investigation.md`](../investigation.md) — the three outcome paths + RQ status + process nucleus (the deliverable definition).
- [`session-18-step-ab-country-guesser`](../dev-logs/sessions/session-18-step-ab-country-guesser.md) — what thread E settled.
- [[feedback-guesser-eval-explicit]] + [[feedback-session-separation]] — the two process rules that bound Session 19's options.
