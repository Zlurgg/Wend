### Session 21 — Controllability pilot, gate 1: corpus build + tuned-vs-stock variety A/B (POSITIVE)

**Host-side build (M3/16GB), no device.** Executed pilot gate 1 from
[`custom-model-controllability-pilot.md`](../../plans/custom-model-controllability-pilot.md)
end to end — milestone 0 → corpus → LoRA → A/B — and got a **positive** read: training a
small open-weight model to obey a bare `FORM = X` token makes the form-rotation variety lever
grip where it slides off the stock model. The variety floor that V3/V5 (S14a/b) could not
cross *from the prompt side* **is crossable at the substrate by training.** Full numbers +
method in the local results doc [`session-21-gate1-variety-ab`](../../test-results/session-21-gate1-variety-ab.md).

#### What ran

- **Env:** `mlx-lm` 0.29.1 in a venv on the Mac's system Python 3.9 (no `python@3.12`
  needed). All host-side; nothing touched a device.
- **Milestone 0 (stock baseline)** — `tools/pilot/stock_baseline.py` on
  `mlx-community/Llama-3.2-1B-Instruct-4bit` (the **pilot** base — easiest to train; ≠ the
  production Gemma E2B by design). Confirmed the floor cleanly: the **bare `FORM` token
  carries almost no signal** — the model collapses every form toward one default ("Dear
  friend … Yours, Pip" letter); ~7/8 outputs open with a salutation on both test menus. Under
  the *spelled-out condition* it half-obeys (CHRONO/NOTEBOOK/LETTER) but LIST/REVERSE/MOMENT
  fail even then. This is the harness's "obeys-on-condition, collapses-on-bare" case — exactly
  the gap the LoRA must close.
- **Corpus (steps 2–7)** — built 24 place-agnostic, place-withheld, *described-particular*
  menus (12 place-types × 2 variants) by rewriting the S16/S18 named Wikivoyage menus into the
  gold-seed style (the model — me — making the semantic rewrite per [[feedback-ai-driven-choices]];
  generic/un-describable items dropped, not fabricated). User steer settled the menu-style
  fork: **consistent with the gold seed + place-agnostic** so the trained skill is "a
  different writing style each time, for a story that could be from anywhere," not
  place-memorisation. Authored all **192 teacher postcards** (24 menus × 8 forms) myself as the
  teacher (no sub-agents, by request), validated via `parse_validate_teacher.py`
  (form-adherence + leak + species + length): **0 flags across 192 cells** after 3 trivial
  false-positive fixes. Formatted to mlx chat-format mirroring the bare-token inference
  (`format_training.py`): **train 176 / valid 16**, gold m1–m4 held out for the A/B.
- **Training** — mlx-lm LoRA, light: `--num-layers 8 --batch-size 4 --iters 300 --lr 1e-4
  --mask-prompt`. Peak mem 5.8 GB, ~30 min. Val loss bottomed ~iter 50–100 then drifted up
  while train loss → 0.06 — heavy overfit *by val loss*, **but val loss is not the arbiter**
  here (we want form-steering + variety, not exact reproduction of held-out targets). The
  structural A/B chose the checkpoint instead: **iter-300 beat iter-100** (7 vs 4 distinct
  shapes on m1, cleaner imagery) → iter-300 is the adapter.

#### Result (`ab_score.py`, stock vs tuned-300, 4 held-out gold menus × 8 forms)

| Menu | Stock obeys | Tuned obeys | Stock shapes | Tuned shapes |
|---|---|---|---|---|
| m1 mountain-village | 3/8 | 6/8 | 3 | 7 |
| m2 famous-city | 3/8 | 8/8 | 3 | 5 |
| m3 coast | 5/8 | 8/8 | 4 | 5 |
| m4 inland | 2/8 | 7/8 | 3 | 5 |
| **Total** | **13/32 (41%)** | **29/32 (91%)** | 3–4 | 5–7 |

The gap is larger than the totals: stock's "obeys" are the *lenient* forms (CHRONO/LETTER
pass loosely as its letter-collapse); it **never** produces a numbered LIST, an end-first
REVERSE, or a bare CAPTION block on any menu — the tuned model does, on menus never seen in
training. Species slips (stock's "my paws/fur/wheels") are gone — the corpus's
species-neutral voice transferred.

#### Two evaluation insights surfaced (user-driven)

1. **Val loss is the wrong arbiter for a steering pilot** — pick the checkpoint by the
   structural A/B, not perplexity; the "overfit" iter-300 was the *better* steerer.
2. **Judge generated detail by fit-to-place, not phrase-origin** — apt cross-menu imagery
   transfer ("fells doubled in the water" on a mountain-lake menu; "engine hissing green and
   gold" for a steam train) is *good generalisation and a bonus variation source*, not
   "menu-bleed." The enemy is wrong-for-place detail + true garble, not phrase reuse. Saved as
   [[feedback-judge-detail-by-fit]]; mirrors [[feedback-answer-leak-definition]] ("enemy is
   mush, not leaks").

#### Honest caveats / model-state clarification

- **This is NOT the product model.** We trained a **Llama-1B** LoRA (a stand-in), host-only,
  on **one** skill (form obedience over openers). The shipped/investigation model **Gemma 4
  E2B is untouched**, and the pilot did not test the full pipeline (planner/writer split,
  lens-gated clue rounds, the locale-distinctive narration validated on E2B across 18
  sessions). The adapter does **not** transfer to Gemma (different family).
- **Coherence wobble** — the 4-bit 1B emits occasional word-garble ("burrus", "terrailed", a
  `6)` slip) and LETTER sometimes loses its `— Pip` frame. Orthogonal to the steering thesis;
  expected to ease on a stronger base.
- **Guessability-didn't-regress NOT formally measured** — that's the gated guesser-eval
  ([[feedback-guesser-eval-explicit]]); qualitatively the tuned outputs keep the menus'
  distinctive clues, but the formal check is a separate explicit step.

#### What it means + next

Positive gate-1 reframes the deliverable toward **Path 3 / the top branch of the Path-2
breakpoint map**: *a small open-weight model can be made reliably steerable by a conditioning
token — here is the recipe* (described-menu corpus + 8-form taxonomy + light LoRA). Per the
pilot's decision gates this answers *"is training worth doing at all?"* (yes), **not** *"ship
this model."* Next, each its own session ([[feedback-session-separation]]):

- **Pick the production base + gate 2** — the immediate next thread (this session's close):
  *actually research current on-device-capable open models* and choose the best base to train
  for this, then redo the LoRA on it + verify on-device LiteRT-LM conversion (the
  conclusion-bearing, riskier work — Gemma-3n's MatFormer LoRA + conversion path is the
  flagged unknown). Fork to weigh: (a) bring steering to Gemma E2B, (b) adopt a different/
  cleaner trained base and re-validate the pipeline, (c) Path-1 platform move (a bigger *free*
  model may dissolve the variety floor without training).
- **Menu tightening (gate-2 prep)** — a few low-signal "filler" items (c01/c02 harbour-city
  worst: "disused suburban airfield", shopping arcades; scattered "small-town museum / arts
  centre / public gardens / student brewpub") give the model bland material where vivid
  particulars transfer best. Improvement axis is *vividness*, not identifiability (stays
  "from anywhere"). Fold into the gate-2 retrain (touching a menu means re-authoring its 8
  postcards).

#### Artifacts (committed)

- Harness: `tools/pilot/{stock_baseline,build_corpus_menus,parse_validate_teacher,format_training,ab_score}.py` + `.gitignore`.
- Corpus: `docs/plans/pilot-corpus/{menus,teacher-raw}.jsonl` (+ the S20 gold seed).
- Local (gitignored, `docs/test-results/` + `tools/pilot/runs/`): the full results doc,
  milestone-0 findings, raw A/B outputs, train log, adapters.

#### S21 continuation — on-device model-selection research (a real finding; gate-2 path decided)

After the gate-1 close the question "if we trained *this* model, do we still need Gemma?" forced a
research pass (live web search, June 2026) on **which model to train for an *on-device* goal**.
Output: [`gate-2-ondevice-base-selection.md`](../../plans/gate-2-ondevice-base-selection.md). The
load-bearing finding is a reframe worth recording:

- **The bottleneck is fine-tune → on-device *conversion*, not the model's trainability or quality.**
  Every 0.3–4B candidate (Gemma / Qwen3 / Phi-4-mini / Llama 3.2) is easy to LoRA-train and good
  enough. What decides "best for on-device" is whether you can get the *fine-tuned* weights running
  in LiteRT-LM — and that is overwhelmingly a **Gemma-family advantage** (LiteRT-LM LoRA documented
  for "all Gemma variants"; converter built around Gemma), and **currently rough even for Gemma 4
  E2B**: a May-2026 writeup needed multi-day reverse-engineering, and the HF conversion thread for
  *our exact* `gemma-4-E2B-it-litert-lm` has an unresolved `"Unknown special model: GEMMA_4_E2B"`
  blocker. You must **merge** the LoRA (no runtime hot-swap adapter for published Gemma bundles yet)
  and match Google's quant recipe + tokenizer exactly or it outputs gibberish. **→ Gate 2 is a
  conversion problem, not a training problem.** (This vindicates the pilot's standing caution about
  Gemma-3n/4 LoRA+conversion being "less-proven.")
- **Landscape:** Gemma 4 ships E2B (our model) / E4B / 12B / 26B-MoE / 31B (E2B/E4B = mobile tier;
  E2B "better quality at compact 2B"); **Gemma 3 270M** is Google's purpose-built on-device-tune
  model (QLoRA→`.litertlm`, Colab-minutes, <300 MB, cleanest path); Phi-4-mini / Qwen3 lead on
  quality but lack Gemma's conversion path.

**Decision (chosen this session):** gate 2 = **de-risk the toolchain on Gemma 3 270M first**
(prove our recipe survives fine-tune→convert→on-device on the most documented path; bonus probe:
270M might even suffice as the product base if the constrained-RAG menu carries the content), **then
port to Gemma 4 E2B** (the validated target). Plus a **cheap Path-1 check to run early** —
V5 form-rotation *prompt-only on Gemma 4 E4B*; if a bigger free base obeys forms from the prompt,
the train→convert pipeline may be unnecessary (afternoon vs days). Next session is gate 2:
handover [`session-22-gate2-toolchain-derisk`](../../handovers/session-22-gate2-toolchain-derisk.md).
