---
name: project-pilot-training-toolchain
description: "Host-side pilot training/conversion toolchain facts — env, gated models, mlx gemma4 broken, Gemma 3 is the blessed convert family, .litertlm conversion runs on the Mac (pin nightly dev20260623), embedding table is the int4 floor"
metadata: 
  node_type: memory
  type: project
  originSessionId: 219601c4-fe14-4ee7-9502-28452f4adcd1
---

> **⚠️ STALE — checked S82.** This memory records: *host-side fine-tuning / conversion toolchain*. **What is true now:** **There is no fine-tuning path any more.** The pilot era ended with the model decision: Bonsai-4B-Q1_0 is used as-is via mainline llama.cpp, and mlx / LiteRT conversion are both off the map. Retained as breakpoint-map evidence for the write-up.


Host-side controllability-pilot env (`tools/pilot/.venv`, M3/16GB) and the on-device-conversion landscape, learned S21–S22:

- **Env**: rebuilt on **Python 3.13 / mlx-lm 0.31.3** (S22). Gate-1's Python 3.9 / mlx-lm 0.29.1 predates the modern Gemma archs — 0.29.1 has `gemma3*.py` but no `gemma4`. Rebuilding the venv is fine; reproducibility isn't pinned (venv is gitignored; the committed scripts + corpus + `adapters/` are the artifacts).
- **Gemma is a gated HF repo** — needs an accepted license + an HF token (`hf auth login`, logged in as `Zlurgg`). Gate-1's Llama-3.2-1B was *un*gated, so this first bit at S22.
- **mlx's `gemma4` E-series loader is BROKEN** (mlx-lm 0.31.3): inference *and* `mlx_lm.convert` both die on a `load_weights(strict)` key mismatch — expects per-layer `k_norm`/`k_proj`/`v_proj` the checkpoint lacks (`q_proj` *not* missing → E-series MatFormer/KV-share layout unimplemented). transformers 5.12.1 *can* load gemma4 but bf16 E4B ≈15 GB → disk-offload on 16 GB → unusable.
- **Gemma 3 is the blessed on-device-convert family** — Gemma 3 4B (mlx 4-bit) loads/runs clean; a `gemma-3-1b` LiteRT bundle already exists. **Train the tiny pilot model on Gemma 3 (270M/1B), never gemma4 E-series.** The on-device *conversion* (not training) is the gate-2 bottleneck — see [[feedback-engineering-bar]] and the gate-2 docs.
- **On-device size (4-bit)**: Gemma 3 270M <0.3 GB; Llama-1B ~0.7 GB; Gemma 4 E2B (prod) ~2.6 GB; Gemma 3 4B ~2.5 GB. A 4-bit 4B ≈ same footprint as E2B despite 2× params — "size on device" ≠ params. On Android a large model can't ship inside the app (Play size limits) → separate first-run download regardless (already Wend's E2B shape); only the trained-tiny 270M can shrink/bundle the install. On iOS Apple ships the model (AFM) — nothing bundled.
- **mlx-lm CLI**: `stock_baseline.py --backend mlx --model <hf-id>` auto-pulls to `~/.cache/huggingface/hub` (not the repo). `mlx_lm.convert --hf-path X --mlx-path Y -q` self-converts to a guaranteed-compatible 4-bit (use this over prebuilt community quants for bleeding-edge archs — they're a version lottery). Don't double-background (`nohup … &` inside a backgrounded tool call) — and don't `tail -N` a backgrounded run's stdout or you'll truncate the real error.

**Gate-2 conversion landscape (S23 — the bottleneck barely exists for Gemma 3 270M):**
- **`.litertlm` conversion RUNS ON THE MAC** for Gemma 3 270M — the gate-2 handover's "needs Colab/Linux" caution does NOT hold at this size. The whole stack has **macOS-arm64 wheels**: `litert-torch-nightly` (the `export_hf` converter), `ai-edge-litert-nightly`, `litert-converter`, `litert-lm-builder`, and the **`litert-lm` runtime + `litert_lm` Python API**. Path = `mlx_lm.fuse` (→ HF merged dir, bf16, no dequant) → `litert-torch export_hf <dir> <out> --task text_generation --externalize_embedder True --use_jinja_template True --bundle_litert_lm True` (≈44 s, int8 `dynamic_wi8_afp32`). The whole gate-1→gate-2 chain (train→merge→convert→run) is one M3 session.
- **PIN `litert-torch-nightly==0.10.0.dev20260623`** — `dev20260624` is broken (imports a missing `generative.export_hf.experimental.minijinja_transpile`).
- **The `litert_lm` Python runtime API mirrors Android 1:1** — `Engine(path, backend=Backend.CPU())` → `create_conversation(system_message=…, sampler_config=SamplerConfig(temperature,seed))` → `send_message(str)`. So conversion can be verified host-side through the *real* runtime before touching the device (harness: `tools/pilot/litertlm_verify.py`). S23: trained 270M survived merge→int8→runtime intact (A/B stock 4/24 → tuned 19/24).
- **Smallest-functional is bounded by the embedding table, not the transformer.** The 262k-vocab embedding is ~64% of params; int8 (166 MiB) works, **int4 (per-tensor AND per-channel) = gibberish**. So int8 = 435 MB functional, int4 = 228 MB broken. Mixed int8-embedder/int4-transformer is **rejected by the converter nightly** (the embedder `GATHER` op has no int8-INTEGER quant policy). 435 MB is the smallest confirmed-functional 270M today (still 6× < E2B); sub-300 MB needs per-op mixed precision or a smaller-vocab retrain.

**Gate-2 on Gemma 3 1B (S24 — same recipe works; one new convert gotcha):**
- **The whole 270M chain reproduces on 1B verbatim** — train LoRA (gate-1 recipe) → `mlx_lm fuse` → `litert-torch export_hf` → host-runtime verify. Trained 1B obedience **29% → 71%, content survived training, and survived conversion (17/24 through the real runtime, = no degradation).** 1B is the **smallest content-USABLE** base (270M is nonsense, content is base-capacity not int8 — [[feedback-judge-content-not-shape]]); 1B int8 `.litertlm` = **1.2 GB** (still ~2× < E2B; the int4 path would be ~0.58 GB but hits the same embedder-floor gibberish as 270M).
- **GOTCHA — `mlx-community/gemma-3-1b-it-bf16` ships NO `generation_config.json`** (the 270M repo *did*). Without it, `mlx_lm fuse` carries none into the merged dir, so `litert-torch` bakes **no valid stop token** → the converted bundle **never halts** (runaway garbage tails: `armafit<end_of_turn>` loops, `<unused900>`; runtime log `Stop token sequence {-1}`; each form runs to max-decode). **FIX: before converting, author `merged-<model>/generation_config.json` with `eos_token_id: [1, 106]`** (`<eos>`=1, `<end_of_turn>`=106 across Gemma 3) and re-run only the convert — no retrain. After: clean stop, CAPTION lands its 50 w, LETTER signs off. **Always check the merged dir has `generation_config.json` with `106` in `eos_token_id` before `export_hf`.** This would bite on-device too (the app would emit the garbage tail).
- **Harness EOT note**: `stock_baseline.py` (mlx generate) also doesn't honor `<end_of_turn>` — fixed S24 with `_stop_at_turn_end` (post-hoc truncate at first `<end_of_turn>`/`<eos>`). Different layer from the bundle stop-token, same symptom (runaway/inflated word counts) — both must be right for clean scores.

Related: [[project-emulator-litertlm-constraints]] (on-device runtime side), [[feedback-judge-detail-by-fit]], [[feedback-judge-content-not-shape]].

## Detail carried in the index (moved here S82)

host-side pilot env is Py3.13/mlx-lm 0.31.3; Gemma is gated (HF token); mlx `gemma4` E-series loader is BROKEN; Gemma 3 is the blessed on-device-convert family (train tiny pilot on 270M/1B); 4-bit on-device size ≠ params; Android can't bundle large models. .litertlm conversion runs on the Mac for Gemma 3 270M (pin litert-torch-nightly dev20260623); int8 works / int4 = gibberish (embedding table is the floor).
