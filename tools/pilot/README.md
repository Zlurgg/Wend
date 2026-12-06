# tools/pilot — controllability-pilot harness

Host-side Python for the [controllability pilot](../../docs/plans/custom-model-controllability-pilot.md)
(gate 1). **Not on-device** — the pilot model is evaluated on the host. Throwaway
experiment grade.

## `stock_baseline.py` — Milestone 0 (the stock baseline)

Loads an **untrained** instruct model and prints its output for one menu across all 8
`FORM` tokens. The question it answers, before any training is built:

> Does the stock model **vary** structure across forms (LIST vs LETTER vs MOMENT), or
> **collapse** every form toward its one default shape?

That collapse is the variety floor the pilot exists to cross. This is also the **stock**
half of the eventual tuned-vs-stock A/B — rerun it with a LoRA adapter once one exists.

### Why run this first

It's the cheapest possible "test the model," and it's high-information:
- confirms the inference environment works end to end;
- gives the **stock baseline** the tuned model must beat;
- might **resize the project** — a good instruct base may *already* partly obey a form
  token, in which case the pilot is sharpening obedience, not installing it.

### Setup

Apple Silicon (default):
```
pip install mlx-lm
```
Non-Mac / Colab / Kaggle:
```
pip install "transformers>=4.44" torch        # then add --backend hf
```
First run downloads the base model (~1 GB for a 4-bit 1.5B).

### Run

```
# default: Qwen2.5-1.5B-Instruct (mlx 4-bit), menu m1, all 8 forms, full condition text
python tools/pilot/stock_baseline.py

python tools/pilot/stock_baseline.py --menu-id m2 --max-tokens 320
python tools/pilot/stock_baseline.py --forms CHRONO,LIST,LETTER,REVERSE
python tools/pilot/stock_baseline.py --bare          # bare token only (what the tuned model keys off)
python tools/pilot/stock_baseline.py --model mlx-community/Llama-3.2-1B-Instruct-4bit
python tools/pilot/stock_baseline.py --backend hf    # transformers, e.g. on Colab
python tools/pilot/stock_baseline.py --out runs/stock-m1.json
```

### Two modes worth trying

- **default (token + condition):** the *best-shot prompting* baseline — the stock model
  is told exactly what the form is. If it still collapses, prompting alone can't do this
  (which is what V5 form-rotation already suggested).
- **`--bare` (token only):** what the *tuned* model will eventually key off. The stock
  model has no idea what `FORM = LIST` means here, so this shows the "before" for the
  exact signal the LoRA installs.

### What you're looking for

| Outcome | Reading |
|---|---|
| 8 clearly different structures | the instruct base already obeys — the pilot's job is smaller (sharpen, don't install) |
| forms collapse toward one shape | the variety floor is confirmed — this is the baseline the tuned model must beat |
| obeys with full condition, collapses on `--bare` | exactly the gap the LoRA is meant to close (obey the short token reliably) |

### Forms / voice

The 8 forms (structural conditions) and Pip's system prompt are inlined at the top of the
script; they **mirror** [`docs/plans/pilot-corpus/form-taxonomy.md`](../../docs/plans/pilot-corpus/form-taxonomy.md)
(the canonical taxonomy) and use the menus from
[`gold-seed.jsonl`](../../docs/plans/pilot-corpus/gold-seed.jsonl).

## Gate 1 (S21) + Gate 2 host-side (S23) — DONE

- **Gate 1 (S21):** corpus build → LoRA on Llama-1B → tuned-vs-stock A/B, form-obedience
  41%→91%. Run via `stock_baseline.py --adapter <dir>`.
- **Gate 2 host-side (S23):** trained **Gemma 3 270M** (`mlx-community/gemma-3-270m-it-bf16`,
  gate-1 recipe) → **host A/B stock 4/24 → tuned 20/24** → `mlx_lm.fuse` → **`litert-torch
  export_hf` → `model.litertlm` (int8, 435 MB), all on the Mac** → verified through the real
  LiteRT-LM runtime (**`litertlm_verify.py`**, stock 4/24 → tuned 19/24). The 6-form lock
  lives in `LOCKED_FORMS` (`stock_baseline.py`); `format_training.py` filters the kept-whole
  8-form `teacher-raw.jsonl` to the 6. Full recipe + numbers:
  [`session-23-gate2-270m-ondevice-conversion`](../../docs/test-results/session-23-gate2-270m-ondevice-conversion.md).
  - Convert/runtime deps: `pip install "litert-torch-nightly==0.10.0.dev20260623" litert-lm`
    (**pin that nightly — `dev20260624` is broken**).

## `litertlm_verify.py` — verify a converted `.litertlm` (host runtime A/B)

Loads a `.litertlm` via the `litert_lm` runtime (same `Engine`/`Conversation` API as the
Android app) and rotates the locked forms — mirrors `stock_baseline.py`'s prompt, writes the
same JSON, scores with `ab_score.py`.

```
python tools/pilot/litertlm_verify.py tools/pilot/litertlm-out/model.litertlm --menu-id m2 \
    --out tools/pilot/runs/g3-270m-litertlm-m2.json
```

## Next (needs the device)

The only remaining gate-2 step: load `model.litertlm` on the CPH2581 via the Wend harness and
confirm the bare FORM token steers structure on-device — see
[`docs/handovers/session-24-gate2-ondevice-run.md`](../../docs/handovers/session-24-gate2-ondevice-run.md).
