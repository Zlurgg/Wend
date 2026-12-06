# Session 24 Handover — the smallest content-USABLE model (host-side)

> **Supersedes the device-run framing.** S23 proved the gate-2 *toolchain + FORM-steering
> mechanism* end-to-end (train → merge → int8 `.litertlm` → real LiteRT-LM runtime → real
> Wend app on the emulator, 19/24 *structurally*). But a critical read showed the **270M
> content is not usable** (confabulation, loops, word-salad) — and it's **base-capacity, not
> int8** (the bf16 originals are equally bad). So the live question is no longer "does it
> convert/run" (yes) but **"what is the smallest base whose CONTENT is actually usable."**
> Read-first: [`session-23-gate2-270m-ondevice-conversion`](../test-results/session-23-gate2-270m-ondevice-conversion.md)
> ("Critical content read") + [[feedback-judge-content-not-shape]].

> **RESOLVED (S24, 2026-06-25) — Gemma 3 1B is the winner, validated host-side end-to-end.**
> (1) **Content is USABLE prompt-only at bf16 + 4-bit** (coherent, grounded, correct landmarks —
> Greyfriars Bobby, Scott Monument, Tate St Ives, 13th-c. castle; holds at 4-bit ~0.58 GB — the
> int4 floor that killed 270M doesn't bite at 1B). (2) **Form-obedience prompt-only weak (~2/6)**
> — the Llama-1B pattern — so **trained the FORM-LoRA** (gate-1 recipe verbatim): **29% → 71%
> obedience, shapes 1 → 4–6, and content survived training** (Greyfriars Bobby / Scott Monument /
> wool church all preserved; no confab/loops/garble). **First pilot model with BOTH usable content
> AND the installed form knob.** (3) **Fused → int8 `.litertlm` → verified through the real
> LiteRT-LM runtime: 17/24 (71%) = NO degradation from conversion**, content intact. int8 bundle
> **1.2 GB** (~2× < E2B; int4 ≈0.58 GB but hits the same embedder-floor gibberish as 270M). Fixed
> two stop-token bugs en route — the `stock_baseline.py` EOT harness bug, and a **convert bug: the
> 1B repo ships no `generation_config.json` so no stop token gets baked → runaway**; fix = author it
> with `eos_token_id:[1,106]` pre-convert ([[project-pilot-training-toolchain]]). Device-ready
> bundle: `tools/pilot/litertlm-out-1b-fixed/model.litertlm`. Data: [`session-24-smallest-usable-1b`](../test-results/session-24-smallest-usable-1b.md).
> **Gate-2 for the 1B is proven host-side, end-to-end. Remaining = the literal device run only**
> (CPH2581 GPU + latency, use the *fixed* bundle). The content-checker is now low priority (the
> 270M-vs-1B read was decisive); build it lean only to calibrate the cliff for the deliverable.

## The load-bearing finding to carry in

**FORM-control is trainable at any size; CONTENT coherence is base-model capacity.** A small
form-LoRA installs the "obey FORM=X" knob but adds no fluency/world-knowledge. Evidence
(existing runs, same 4 gold menus): **Gemma 3 270M (LoRA) = nonsense; Llama-1B (LoRA) =
borderline; Gemma 3 4B (prompt-only, UNTRAINED) = genuinely usable.** The capability cliff
is between 270M and 1B. The untrained 4B already gives form-varied *and* usable output — so
for a big-enough base, no training is needed at all.

## The goal

Find the **smallest base whose content clears the usable bar** — judged by content, host-side,
before any conversion/device. Then convert + device only that one. If no shippable size is
coherent enough even with training, that is the honest **Path-3** finding (publishable).

## Gemma 3 1B is THE test, not a step

The whole size-win route hinges on a **single binary: is Gemma 3 1B content-usable?** The
Gemma 3 family is 270M / 1B / 4B / 12B / 27B, and Gemma 3 is the *only* blessed-convert
family — so 1B is the lone point between the content-dead 270M and the usable 4B, and there is
no other sub-4B option that also converts + bundles. The answer decides the route:

- **1B usable** → the winner (~0.58 GB 4-bit, bundle-able in-app, ~4.5× < E2B). Train the FORM
  knob if prompt-only doesn't obey, convert, device — the S23 toolchain is proven and identical.
- **1B not usable** → the cliff sits between 1B and 4B, and *no smaller Gemma 3 exists*, so the
  trained-tiny size-win route is dead. Fall back to **Gemma 3 4B prompt-only** (already usable,
  no training, but ~2.5 GB = no size win vs E2B — S22's Path 1′) or the clean **Path-3** negative.

So treat 1B as the crux: run it and **read it** before building any tooling.

## Steps (spike the binary first, then right-size the instrument)

1. **Generate + read Gemma 3 1B first.** `bf16` for a clean base-capacity read without quant
   confound (`mlx-community/gemma-3-1b-it-bf16`, ungated), prompt-only **full condition** to
   match S22's 4B reference: `stock_baseline.py --model … --menu-id m{1..4}` (no `--bare`). Then
   do the **content read** against the two calibrated references — the contrast is decisive at
   the extremes (270M = word-salad/confabulation: *"floors of steel and cake"*, *"11th century"*
   when the menu said 13th; 4B = coherent, grounded, recognisable Edinburgh). This binary is
   answerable in under an hour and is the session's crux. Form-obedience is secondary now (we
   know it's trainable) — judge **content** first; if content fails, form is moot. If usable,
   re-check **4-bit** (deployment precision) before any training investment.
2. **Build a content/sanity check — sized to the 1B outcome.** The methodology fix (we shipped
   270M nonsense because `ab_score` only measures shape), but don't over-build it on spec:
   - **Automate the cheap, objective flags** — they catch 270M-style failures objectively and
     are reusable for the deliverable: **grounding** (menu-content-word overlap, no invented
     places), **loop/repetition** (port the Kotlin charSubstring loop detector to a small Python
     version), **garble** (non-Latin / foreign-script token + nonsense-fragment ratio).
   - **Keep coherence a read.** It's the load-bearing axis and the one an automated metric gets
     unreliably — a careful human/Claude read nails it (see the 270M-vs-4B contrast). Skip the
     LLM-judge *number* unless explicitly wanted for the writeup (billing-heavy, gated per
     [[feedback-guesser-eval-explicit]]).
   - **Calibrate on all four models** (270M / Llama-1B / 4B / **+1B**) against the verdicts we
     already trust (nonsense / borderline / usable), so the cliff claim is defensible +
     repeatable. Lean harder into the instrument only if 1B lands genuinely **borderline** — the
     one case where an objective tool actually earns the judgment call.
3. **Decide.** Smallest content-usable base wins → train the FORM knob if needed (corpus +
   recipe + the proven 270M toolchain all ready), convert, device. The convert/run path is
   already proven (S23) and identical for 1B.

## Decision tree

- **Gemma 3 1B usable** → the winner (~0.58 GB, big size win, blessed convert). Train FORM if
  prompt-only doesn't obey; convert + device.
- **1B borderline/not usable** → the size route bottoms out above 1B. Options: **Gemma 3 4B
  prompt-only** (already usable, no training, but ~2.5 GB = no size win vs E2B — S22's Path 1′),
  or accept the Path-3 negative for tiny models.
- **Nothing shippable is coherent enough** → clean Path-3 finding: "off-the-shelf sub-XB
  on-device models can be *steered* but can't *write* this; here's the floor."

## What's done / reusable (don't rebuild)

- **Toolchain proven (S23):** `mlx_lm fuse` → `litert-torch export_hf` → `.litertlm` on the
  Mac (pin `litert-torch-nightly==0.10.0.dev20260623`); host runtime verify via `litert_lm`
  (`litertlm_verify.py`); on-device harness wired (`FormRotationRunner` + `ModelStaging` pilot
  path + pilot button) and emulator-tested.
- **Corpus + recipe:** `docs/plans/pilot-corpus/` (6-form locked); gate-1 LoRA recipe.
- **Existing content data to mine/calibrate:** `tools/pilot/runs/ab-m*-tuned300.json` (Llama-1B),
  `runs/g3-4b-path1-check/` (4B prompt-only), `runs/ondevice-emulator/` + `g3-270m-*` (270M).

## Deprioritized (content-dead 270M)

- The 270M real-device GPU run (only a latency datapoint now).
- The <300 MB size lever (per-op mixed precision / smaller tokenizer) — moot until a
  content-usable tiny model exists.
- Old handover [`session-24-gate2-ondevice-run`](session-24-gate2-ondevice-run.md) — superseded by this.
