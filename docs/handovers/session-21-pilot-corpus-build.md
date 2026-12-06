# Session 21 Handover — Controllability pilot: corpus build + variety A/B (gate 1)

> **Picked up from S20.** The user chose Path 2 (the controllability pilot) as the next
> direction. The thesis, design, training-data sourcing, and the hand-written gold seed are
> all done; this session **builds the corpus, LoRA-tunes an easy base model, and runs the
> tuned-vs-stock variety A/B** — pilot **decision gate 1** (the go/no-go on the thesis).
> This is a **host-side Python build, no device** — fresh context per [[feedback-session-separation]].

## The thesis being tested (one line)

Training a small open-weight model for **controllability** — reliable obedience to an
external `FORM = X` token — makes the pipeline's variety levers grip where they slide off
the stock model. **Success (binary):** on a fixed menu, rotating the FORM token produces N
*structurally distinct* openers from the **tuned** model where the **stock** model collapses
toward its default — measured, not eyeballed. If it fails on an easy-to-train model, we do
**not** pursue the production fine-tune. That's the point of doing this first.

## What's already done (do NOT redo)

- **Design + decision gates:** [`custom-model-controllability-pilot.md`](../plans/custom-model-controllability-pilot.md) — read it first, in full.
- **Training-data sourcing — settled (S20).** No off-the-shelf dataset fits (needs grounding + a form axis + Pip-voice at once; no public set has all three). The plan: *reuse the mechanism* (start from an instruct/format-tuned base), *reuse the grounding* (our on-disk pairs), *generate only the small form-diversity+voice slice*. Considered-and-filed: gutenberg-style DPO de-slop (sibling lever, optional Phase B) + an HF/Kaggle per-ingredient search guide.
- **Gold seed — drafted + saved (S20):** [`plans/pilot-corpus/`](../plans/pilot-corpus/) — `form-taxonomy.md` (the settled **8 forms** + 6 design rules) and `gold-seed.jsonl` (**32 examples = 4 menus × 8 forms**, JSON-validated, balanced; menus span the guesser-spread — `m1` mountain-village, `m2` famous-city, `m3` coast, `m4` inland).
- **Milestone-0 harness — scaffolded + smoke-tested (S20):** [`tools/pilot/stock_baseline.py`](../../tools/pilot/stock_baseline.py) (+ `README.md`). Loads an instruct model and prints its output for one menu across all 8 FORM tokens. Compiles, CLI works, menu-loading + prompt-building verified (no model run yet — needs `pip install mlx-lm` + the env). Already carries an `--adapter` flag, so the *same* harness becomes the tuned-vs-stock A/B at milestone 4. **This is the first thing to run** (see below).

## Decisions to make at the top of the session

1. **Base model** — `Gemma 3 1B-it` / `Llama 3.2 1B-Instruct` / `Qwen2.5-1.5B-Instruct`. Pick by LoRA-tooling maturity + licence. **Dev machine confirmed: MacBook Air M3, 16 GB, arm64** — so *lean to a **1B** base* (`Llama-3.2-1B-Instruct` or `Gemma-3-1B-it`) for training comfort; Qwen2.5-1.5B is fine for *inference* but tighter to *train* in 16 GB (4-bit QLoRA, close other apps). Inference is never the constraint; training is where 16 GB bites. (Pilot base ≠ production base; Gemma E2B conversion is a later gate-2 concern.)
2. **Teacher** (the cost lever) — *free local* (a stronger open model on MLX/Colab; zero-cost; weaker) vs *paid hosted* (Claude/GPT; cleaner, needs billing this machine lacks). *Lean: start free* — the 32-example gold seed is strong enough to few-shot a free teacher onto voice; escalate to paid only if bulked outputs come out muddy.
3. **Training environment** — **local `mlx-lm` LoRA on the M3/16 GB is the plan** (free; a pilot run is hours; close heavy apps during the run). Cloud (free Colab/Kaggle T4 QLoRA) is the fallback only if 16 GB proves too tight for the chosen base. *Setup note:* the Mac's system Python is 3.9.6 — if `pip install mlx-lm` complains, use a venv with 3.11/3.12 (`brew install python@3.12`); 181 GB disk free, so model downloads are no issue.
4. **Where the code lives** — a `tools/pilot/` dir (parallels `tools/guesser_eval/`). Throwaway-grade harness per [[feedback-engineering-bar]] — it's an experiment, not product.

## The build (pilot steps 2–7, then train + A/B)

- **Milestone 0 — run the stock baseline FIRST (harness already scaffolded).** `pip install
  mlx-lm`, then `python tools/pilot/stock_baseline.py`. It prints the stock instruct model's
  output for one menu across all 8 forms. Cheapest "test the model": confirms the env works,
  gives the **stock** half of the final A/B, and may *resize the project* — if a fresh
  instruct base already partly obeys a form token, the pilot sharpens obedience rather than
  installs it. Try both modes: default (token + condition = best-shot prompting) and `--bare`
  (token-only = what the tuned model keys off). **Read the result before building the corpus** —
  it tells you how hard the obedience problem actually is.
- **Step 2 — assemble ~30–60 menus.** Extract the `menu` half from data we already have. Two routes (no device needed for either): the **S16/S18 batch JSONs** (`docs/test-results/` + wherever the batch output lands) and the **S13b recorder JSONs** (game-session files; the recorder writes verbatim menus). Span anchor types so the variety read isn't confounded. The 4 gold menus double as held-out eval candidates — keep them out of training.
- **Step 4 — teacher-bulk.** For each menu × 8 forms, generate the postcard with the chosen teacher, conditioned on `(menu + the FORM structural condition + 1–2 gold examples of that form as few-shot)` so voice + form match.
- **Step 5 — judge-filter (highest-value step).** Drop failures: (a) **form-adherence** — auto-check the verifiable forms (`LIST` numbered lines, `CAPTION` word count, `SNAPSHOTS` label lines), LLM-judge the rest; (b) **grounding** — mentions menu items, no fabricated places (#2); (c) **no leak** — no bare city/country, incl. compound forms (#21); (d) **clue-sufficiency** — reaches country/region (the form-taxonomy rule); (e) voice + length band.
- **Step 6 — format pairs.** `INPUT: <menu> + FORM=<token>` → `OUTPUT: <postcard>`, JSONL in the base's instruction format.
- **Step 7 — held-out eval split.** Reserve ≥2 menus (the gold ones), run *all 8 forms* on them — never in training.
- **Train.** LoRA/QLoRA, **light** (low rank, few epochs) — the form-diverse corpus is the main defence against collapse-to-sameness; light training is the defence against memorisation/forgetting.
- **A/B (the gate-1 read).** Tuned vs stock on identical `(menu, rotated-form)` inputs. Two measures: **structural divergence** across forms (the S16 variety metric / word-overlap — tuned should diverge, stock should collapse) and **guessability didn't regress** (the [`tools/guesser_eval`](../../tools/guesser_eval/) runner — offline `--mock` for plumbing; a real run is billed/gated per [[feedback-guesser-eval-explicit]]). The variety gap *is* the thesis result.

## Success criterion + what each outcome means

- **Positive** (tuned diverges across forms, stock collapses, guessability holds) → reframes the deliverable toward Path 3 / the top branch of the breakpoint map: *"distil a controllable specialised small model — here's the recipe."* Then gate 2 (redo on Gemma E2B + on-device conversion).
- **Negative** (tuned can't be made to obey, or obeys but loses guessability) → an equally publishable, sharper Path-3 caution than we can write today. Either way, gate 1 is cheap and conclusion-bearing.

## Risks to name up front (from the pilot doc)

Overfit-to-sameness (a non-diverse corpus makes it *worse* — diversity is the mitigation); catastrophic forgetting (light LoRA + grounding menu mitigate); too-weak teacher muddies the thesis; free-GPU quotas drift. The pilot uses an easy base by design — carrying a positive result to the production model is a separate, later gate.

## Read-first

- [`custom-model-controllability-pilot.md`](../plans/custom-model-controllability-pilot.md) — the full design (thesis, sourcing, 7-step procedure, gates, risks).
- [`plans/pilot-corpus/form-taxonomy.md`](../plans/pilot-corpus/form-taxonomy.md) + `gold-seed.jsonl` — the 8 forms, the 6 design rules, the 32 examples.
- The S16 + S18 session entries — for the menus + the variety metric.
- `tools/guesser_eval/README.md` — the eval harness reused for the guessability check.
- Methodology #1 (variance+selection), #2 (constrained-RAG), #16 (conditions-not-examples), #20 (framework substitutes structure for reasoning — a trained model changes the *substrate*).

## What this session is NOT

- Not the production fine-tune (that's gate 2 — Gemma E2B + on-device conversion).
- Not an on-device session (gate 1 is host-side Python; the model is evaluated on the host).
- Not the iOS spike (that's the *other* forward path — Path 1, separate session).
