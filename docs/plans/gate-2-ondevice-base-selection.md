# Gate-2 base selection — the on-device *conversion* is the bottleneck, not the model

> **Captured Session 21 close (2026-06-23), from a live web-research pass.** Read-first for the
> gate-2 session. Decides which model to train for on-device controllability and *why*, given
> the gate-1 positive result ([`session-21-pilot-gate1`](../dev-logs/sessions/session-21-pilot-gate1.md)).
> Companion to [`custom-model-controllability-pilot.md`](custom-model-controllability-pilot.md)
> (the pilot design; gate 2 = "redo on the production base + on-device conversion").

## The finding (the real worth of this research)

The instinct is to pick the gate-2 base on **model quality / trainability**. That instinct is
wrong. Every candidate in the 0.3–4B class (Gemma, Qwen3, Phi-4-mini, Llama 3.2) is easy to
LoRA-train and good enough in quality. **The thing that actually decides "best model for
on-device" is whether you can get the *fine-tuned* weights running in LiteRT-LM** — and that is
overwhelmingly a **Gemma-family advantage**, and currently *hard even for Gemma*.

- LiteRT-LM's LoRA support is documented as working for **"all Gemma variants"** (and Phi-2) on
  the GPU backend; the official converter (`ai-edge-torch` / MediaPipe Python converter) is built
  around Gemma. For Qwen/Llama, *inference* is supported but the fine-tune→`.litertlm` path is far
  less blessed. **→ Model choice is driven by the conversion path, not benchmark scores.**
- The conversion is **rough even for Gemma 4 E2B today** (this vindicates the pilot's caution):
  - A May-2026 writeup got a fine-tuned Gemma 4 onto Android only via *multi-day reverse-
    engineering* — writing a missing `vision_exportable.py`, splicing the tokenizer byte-for-byte
    from Google's bundle, bypassing the public API to append raw section objects.
  - The HF conversion thread **for our exact model** (`litert-community/gemma-4-E2B-it-litert-lm`)
    has **unresolved blockers**: an `"Unknown special model: GEMMA_4_E2B"` error, no fix posted.
  - You currently must **merge** the LoRA into the base (no runtime hot-swap adapter for published
    Gemma bundles yet — LiteRT-LM issue #1188 open), ship a ~3–4 GB merged `.litertlm`, and match
    Google's quantization recipe (`dynamic_wi8_afp32`) and tokenizer **exactly** or it outputs
    gibberish.

**So the gate-2 cost is the on-device conversion, not the LoRA training.** Plan the session
around de-risking conversion, not around training (training is the cheap, solved part — gate 1).

## Landscape (June 2026)

- **Gemma 4**: E2B (2B-eff, phones — *our model*), E4B (4B-eff, edge), 12B, 26B-MoE, 31B. E2B/E4B
  are the mobile-optimised tier; E2B is rated "better quality at a compact 2B size."
- **Gemma 3 270M**: Google's *purpose-built on-device fine-tune* model — QLoRA on a free Colab T4
  in minutes, clean LiteRT/ONNX export, <300 MB. The cleanest fine-tune→on-device path that
  exists. Demoed on narrow tasks (emoji translation) → narrative-quality is the open risk.
- **Quality leaders on-device**: Phi-4-mini (3.8B) best small reasoner; Gemma 3 4B for multimodal;
  Qwen3 most granular (0.6/4/8/14B). None has Gemma's conversion advantage.

## Decision (chosen Session 21 close)

**De-risk the toolchain on Gemma 3 270M first, then port to Gemma 4 E2B.** Mirrors gate-1's
"prove the mechanism on the easy thing first":

1. **Gemma 3 270M = the de-risk vehicle.** It is Google's documented, blessed on-device fine-tune
   model (cleanest QLoRA→`.litertlm` path). Train our controllability LoRA recipe on it and get
   *something* steered actually running on-device. Answers the load-bearing gate-2 question — *does
   our recipe survive fine-tune → conversion → on-device at all?* — cheaply and on the path with the
   most documentation. **Bonus probe:** if 270M (with the constrained-RAG menu carrying the content)
   narrates Pip acceptably, it could even be the *product* base — by far the cheapest ship path.
2. **Gemma 4 E2B = the real target** (quality validated across 18 sessions; what the app runs).
   Port the working toolchain to E2B, tackling the E2B-specific blockers (merge → `ai-edge-torch` /
   `litert-torch export_hf` with the exact quant recipe + spliced tokenizer; the `GEMMA_4_E2B`
   converter gap).

## Alternatives weighed (and why not first)

- **Gemma 3 270M as the production base outright** — cheapest ship path *if* quality holds; folded
  into the de-risk step above as a bonus probe rather than the assumption.
- **Path 1 — don't train at all (cheap, run it early).** A bigger *free* base may dissolve the
  variety floor by prompting alone: test **V5 form-rotation prompt-only on Gemma 4 E4B** (the 4B
  mobile tier, better quality than E2B) before investing in any fine-tune→convert pipeline. If E4B
  obeys forms from the prompt, gate-2 training becomes optional. This is the deliverable's
  Path-1-vs-Path-2 fork with real model options — and an afternoon's check vs days of conversion.
- **Qwen3 / Phi-4-mini / Llama 3.2** — strong to *train*, weakest *on-device-conversion* support.
  Off the table for the on-device goal unless their LiteRT conversion matures.

## Session 22 evidence — the thesis confirmed, with a sharper gemma4 verdict

S22 tried to run **Gemma 4 E4B** host-side (for the Path-1 prompt-only check) and hit the
conversion wall directly — concrete corroboration of "the bottleneck is conversion, and it's a
Gemma-3 advantage":

- **mlx's `gemma4` E-series loader is broken** in mlx-lm 0.31.3: **both** plain inference **and**
  `mlx_lm.convert` die on the identical `load_weights(strict)` mismatch — the loader expects
  per-layer `k_norm` / `k_proj` / `v_proj` the checkpoint doesn't supply (`q_proj` is *not* in the
  missing set → the E-series MatFormer/KV-share attention layout simply isn't implemented yet).
  So the "rough even for Gemma 4 E2B" caution is, today, **"can't even load the E-series in mlx."**
- **transformers 5.12.1 *does* know `Gemma4ForConditionalGeneration`** and loads the bf16 base —
  but bf16 E4B is **~15 GB**, so it disk-offloads on a 16 GB Mac and is unusable. (HF is the more
  complete loader, but memory-gated.)
- **Gemma 3 4B (mlx 4-bit) loaded and ran clean** — confirming Gemma 3 is the path that works
  today. **→ Train the tiny model on Gemma 3 (270M / 1B). Do not fight gemma4 E-series in mlx.**
- Env note: gate-1's Python 3.9 / mlx-lm 0.29.1 predates these archs; the working env is now
  **Python 3.13 / mlx-lm 0.31.3** (ships `gemma3*.py` and `gemma4*.py`, the latter incomplete).

Full detail: [`session-22-path1-gemma3-4b-variety`](../test-results/session-22-path1-gemma3-4b-variety.md).

## Session 23 evidence — thesis confirmed AND much cheaper than feared

S23 trained the controllability LoRA on **Gemma 3 270M** and took it all the way to a
running `.litertlm` — **all on the Mac, in one session.** Confirms "conversion is the
bottleneck, Gemma 3 is the advantage" *and* softens it: for Gemma 3 270M the bottleneck
barely exists.

- **`.litertlm` conversion runs natively on macOS-arm64** — the whole stack
  (`litert-torch-nightly`, `ai-edge-litert-nightly`, `litert-converter`,
  `litert-lm-builder`, the `litert-lm` runtime + `litert_lm` Python API) has Mac wheels.
  **The "conversion likely needs Linux/Colab" caution in this doc does NOT hold for
  Gemma 3 270M.** Path: `mlx_lm.fuse` → `litert-torch export_hf <merged> <out>
  --task text_generation --externalize_embedder True --use_jinja_template True
  --bundle_litert_lm True` (≈44 s).
- **Pin `litert-torch-nightly==0.10.0.dev20260623`** — `dev20260624` is broken (missing
  `generative.export_hf.experimental.minijinja_transpile`).
- **The skill survives conversion**: host A/B (mlx) stock 4/24 → tuned 20/24; the
  converted int8 `.litertlm` through the real LiteRT-LM runtime stock 4/24 → tuned 19/24
  (within sampling noise). Verified host-side via the runtime's Android-identical
  `Engine`/`Conversation` API (`tools/pilot/litertlm_verify.py`) before any device.
- **Size floor = the embedding table, not the transformer.** int8 = 435 MB functional;
  int4 = 228 MB gibberish (the 262k-vocab embedder can't take 4 bits); mixed
  int8-emb/int4-transformer is rejected by the converter nightly (`GATHER` has no
  int8-INTEGER policy). **435 MB is the smallest confirmed-functional 270M** (6× < E2B);
  the spec's <300 MB needs per-op mixed precision or a smaller-vocab retrain.

Full detail: [`session-23-gate2-270m-ondevice-conversion`](../test-results/session-23-gate2-270m-ondevice-conversion.md).
Remaining gate-2 step (device run): [`session-24-gate2-ondevice-run`](../handovers/session-24-gate2-ondevice-run.md).

## Practical constraints to carry into the session

- **Training env**: MLX-LM (what gate 1 used) or PyTorch+MPS on the M3, or free Colab QLoRA (270M
  is Colab-T4-in-minutes). **Conversion tooling (`ai-edge-torch` / MediaPipe) likely wants
  Linux/Colab**, not the Mac — budget a Colab/Linux step for the convert phase.
- **Merge, don't adapter** — ship a merged bundle (no runtime LoRA hot-swap for published Gemma yet).
- **Tokenizer + quant recipe must match Google's bundle exactly** or gibberish.
- **Reuse the gate-1 corpus** (`docs/plans/pilot-corpus/`), ideally after a small **menu-tightening
  pass** (c01/c02 harbour-city filler — see the S21 devlog) so the gate-2 retrain trains on the
  best corpus.

## Sources

- [LiteRT-LM overview](https://developers.google.com/edge/litert-lm/overview) ·
  [Fine-tuned Gemma 4 on Android, May 2026](https://medium.com/@amanie.elhajj/how-i-got-a-fine-tuned-gemma-4-working-on-android-51484e6369ed) ·
  [HF: convert gemma-4-E2B to litertlm](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/discussions/7) ·
  [Google: fine-tune Gemma 3 270M on-device](https://developers.googleblog.com/en/own-your-ai-fine-tune-gemma-3-270m-for-on-device/) ·
  [Welcome Gemma 4 (sizes)](https://huggingface.co/blog/gemma4) ·
  [Fine-tuning Gemma LoRA on-device (separate weights)](https://medium.com/google-developer-experts/fine-tuning-gemma-with-lora-for-on-device-inference-android-ios-web-with-separate-lora-weights-f05d1db30d86) ·
  [Small LMs 2026 ranked](https://localaimaster.com/blog/small-language-models-guide-2026)
