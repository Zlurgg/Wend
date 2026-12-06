# Gate 2 Handover — land a trained Gemma 3 270M on-device for testing

> **Picked up from S21.** Gate 1 was **POSITIVE** — a small open model can be made to obey a bare
> `FORM` token, crossing the variety floor at the substrate (see
> [`session-21-pilot-gate1`](../dev-logs/sessions/session-21-pilot-gate1.md)). Gate 1 used a
> **Llama-1B stand-in, host-only**. Gate 2 answers the question gate 1 left open: **does our
> controllability recipe survive fine-tune → conversion → actually running on-device in LiteRT-LM?**
> Decided S21 close: **de-risk the toolchain on Gemma 3 270M first, then port to Gemma 4 E2B.**
> Read-first: [`gate-2-ondevice-base-selection.md`](../plans/gate-2-ondevice-base-selection.md).
>
> **Update — Session 22 ran the cheap Path-1 check first (this handover is now the NEXT session's
> brief).** S22 ran the gate-2 "do-early" Path-1 check (V5 form-rotation prompt-only on a bigger
> free base) instead of gate 2, and it came back **POSITIVE**: **Gemma 3 4B, prompt-only, no
> training, obeyed ~6/8 forms across 4 gold menus (≈81%) — the same band as the gate-1 *trained*
> model.** See [`session-22-path1-prompt-only-variety`](../dev-logs/sessions/session-22-path1-prompt-only-variety.md)
> + [`session-22-path1-gemma3-4b-variety`](../test-results/session-22-path1-gemma3-4b-variety.md).
> That gives us a **second variety-floor exit** (Path 1′: bigger open model, no training) — but it
> buys **no on-device size win** (Gemma 3 4B ≈ E2B ≈ 2.5 GB). **This session's goal stands and is
> the one that serves the smallest-on-device goal: land a trained Gemma 3 270M (<300 MB) on-device.**
>
> **Toolchain intel S22 surfaced (carry in — it changes step 0):** Gemma is a **gated** HF repo
> (need a token + accepted license — already done as `Zlurgg`). The pilot env was rebuilt on
> **Python 3.13 / mlx-lm 0.31.3** (gate-1's Py 3.9 / mlx-lm 0.29.1 predates modern Gemma archs).
> **mlx's `gemma4` E-series loader is BROKEN** (can't load E4B at all — `mlx_lm.convert` dies on a
> `k_norm`/`k_proj`/`v_proj` key mismatch), which is exactly why we train **Gemma 3** (the blessed
> conversion family), not gemma4. Gemma 3 4B (mlx 4-bit) loaded clean — Gemma 3 270M will too.
>
> **Form-set LOCKED (S22, multi-seed-confirmed):** keep **CHRONO / LIST / SNAPSHOTS / CAPTION /
> NOTEBOOK / LETTER** (the reliable shapes); **drop MOMENT + REVERSE** (coin-flips at 4B
> prompt-only — 7/12 and 6/12 — and weakest for the guess-game goal). Two consequences for gate 2:
> (a) **train on the reduced 6-form corpus** — drop MOMENT/REVERSE from the gate-1 corpus +
> `pilot-corpus/form-taxonomy.md` (the 8→6 trim is *easier* for a 270M to learn); (b) **gate-2's
> value is now the on-device SIZE win, not form-obedience** — variety is already solved prompt-only
> on the bigger model, so the question gate 2 answers is "can a <300 MB trained 270M still obey
> these 6 forms *and* convert/run on-device?" Re-confirm the locked set on the 270M (smaller model
> may lose some). Optional cheap product fix noted: de-greet CHRONO (it overlaps LETTER via the
> letter-greeting bleed).

## Why this sequencing (the load-bearing finding)

The gate-2 cost is **the on-device conversion, not the training** — and the conversion is rough
even for Gemma 4 E2B today (multi-day reverse-engineering reported; the HF thread for *our exact*
`gemma-4-E2B-it-litert-lm` has an unresolved `"Unknown special model: GEMMA_4_E2B"` blocker). So
gate 2 mirrors gate 1's "prove the mechanism on the easiest documented thing first":
**Gemma 3 270M** is Google's purpose-built on-device-fine-tune model (QLoRA→`.litertlm`, clean,
documented, Colab-T4-in-minutes). Get *our* recipe steered and running on-device there, *then*
fight the E2B-specific conversion. Full rationale + sources in the base-selection note.

## The goal (binary success for the session)

**A fine-tuned Gemma 3 270M, carrying our controllability LoRA, runs in LiteRT-LM and obeys the
bare `FORM` token** (rotating the token visibly changes opener structure) — i.e. the gate-1 A/B
result reproduced on a real on-device-capable model through the *real* conversion pipeline. Not
product-quality; a toolchain-and-mechanism proof.

## Steps

1. **Prep the corpus (optional but recommended first):** small **menu-tightening pass** on the
   gate-1 corpus — replace low-signal filler (c01/c02 harbour-city: "disused suburban airfield",
   shopping arcades; scattered "small-town museum / arts centre / public gardens / student
   brewpub") with vivid place-agnostic particulars (axis = *vividness*, not identifiability). Each
   touched menu needs its 8 teacher postcards re-authored → `parse_validate_teacher.py` (0 flags)
   → `format_training.py`. Reuse the gate-1 harness verbatim. *(Skippable for a pure toolchain
   proof; do it if you want the gate-2 model trained on the best corpus.)*
2. **Train the LoRA on Gemma 3 270M** — QLoRA, light (as gate 1). MLX-LM on the M3, or free Colab
   T4 (270M is minutes). Same train/valid split + bare-`FORM` chat format the gate-1
   `format_training.py` already emits.
3. **Merge** the LoRA into the base (`merge_and_unload` / `save_pretrained_merged` — dequantise to
   fp16; no runtime hot-swap adapter for published Gemma bundles yet, LiteRT-LM #1188).
4. **Convert to `.litertlm`** via `ai-edge-torch` (ai-edge-torch-genai) / MediaPipe Python
   converter / `litert-torch export_hf`. **Conversion tooling likely needs Linux/Colab, not the
   Mac** — budget that. Match Google's quant recipe + **splice the exact tokenizer from the base
   bundle** (mismatch → gibberish).
5. **Run on-device** — load in the Wend LiteRT-LM harness (the app already loads `.litertlm` on
   GPU per S14b). Rotate the 8 FORM tokens on a held-out gold menu; confirm structural divergence
   on-device (the gate-1 A/B, on the phone).
6. **Then (separate effort) port to Gemma 4 E2B** — the real target. Same recipe, tackle the
   E2B-specific converter blockers.

## Cheap parallel check (do early — it may shortcut everything)

**Path-1, no-train:** run **V5 form-rotation prompt-only on Gemma 4 E4B** (the 4B mobile tier,
better quality than our E2B). If a bigger free base obeys the FORM token *from the prompt alone*,
the whole train→convert pipeline may be unnecessary for the product. An afternoon vs days of
conversion — worth running before committing to step 4.

## What's already in place (don't rebuild)

- **Harness** (committed, `tools/pilot/`): `stock_baseline.py` (`--adapter` does the A/B),
  `build_corpus_menus.py`, `parse_validate_teacher.py`, `format_training.py`, `ab_score.py`. The
  venv/runs/adapters/mlx-data are gitignored (`pip install mlx-lm` to rebuild the env).
- **Corpus** (committed, `docs/plans/pilot-corpus/`): 24 menus + 192 teacher postcards + the gold
  seed. Reuse as-is, or after the menu-tightening pass.
- **Gate-1 result** to reproduce on-device: form-obedience 41%→91%, distinct shapes 3–4 → 5–7.

## Read-first

- [`gate-2-ondevice-base-selection.md`](../plans/gate-2-ondevice-base-selection.md) — the model
  decision + the conversion gotchas + sources.
- [`custom-model-controllability-pilot.md`](../plans/custom-model-controllability-pilot.md) —
  decision gates (this is gate 2), risks.
- [`session-21-pilot-gate1`](../dev-logs/sessions/session-21-pilot-gate1.md) — what gate 1 did +
  the two evaluation insights ([[feedback-judge-detail-by-fit]], val-loss-not-the-arbiter).
- [`project-emulator-litertlm-constraints`] + the S14b GPU-acceleration handover — on-device
  loading specifics (model staged to app-owned storage + cacheDir; real-device GPU works).

## What this session is NOT

- Not the product fine-tune (270M is a de-risk vehicle; Gemma 4 E2B is the target, step 6).
- Not a quality bar — toolchain + mechanism proof. Pip-quality narration is a later concern.
- Not the guessability check (gated; explicit-only — [[feedback-guesser-eval-explicit]]).
