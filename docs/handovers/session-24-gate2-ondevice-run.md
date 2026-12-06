# Gate 2 Handover (final step) — land `model.litertlm` on the CPH2581

> **SUPERSEDED (S23 close) by [`session-24-smallest-usable-model`](session-24-smallest-usable-model.md).**
> The emulator run proved the toolchain but a critical content read found the 270M output is
> *not usable* (base-capacity, not int8). The 270M device run is now only a latency datapoint
> (deprioritized); the live work is finding the smallest *content-usable* base. Kept for the
> push/install/score mechanics if a 270M latency number is ever wanted.

> **Picked up from S23.** Gate 2 is **done on the host, end-to-end**: a trained Gemma 3 270M
> obeys the bare FORM token (host A/B stock 4/24 → tuned 20/24), and the skill **survives
> merge → int8 convert → the real LiteRT-LM runtime** (stock 4/24 → tuned 19/24, 6 distinct
> shapes, coherent). See [`session-23-gate2-270m-conversion`](../dev-logs/sessions/session-23-gate2-270m-conversion.md)
> + [`session-23-gate2-270m-ondevice-conversion`](../test-results/session-23-gate2-270m-ondevice-conversion.md).
>
> **The on-device harness is BUILT + COMMITTED, and the EMULATOR (CPU) run PASSED (S23):
> stock 4/24 → tuned 19/24, identical to the host runtime.** So gate 2 is proven through the
> real Wend app on the emulator; the one thing left is the **real-device (GPU) run** — same
> artifact, same code path, GPU auto-selected on hardware. Low-risk confirmation + the latency
> read, not new discovery.
>
> **The device run is now just push + tap** (the harness wiring — `FormRotationRunner`, the
> `ModelStaging` pilot path, the dedicated pilot `GemmaEngine`, the "Run 270M FORM rotation"
> button — is already in the app):
> 1. `adb push tools/pilot/litertlm-out/model.litertlm /data/local/tmp/llm/gemma-3-270m-pilot.litertlm`
> 2. install the debug APK (`./gradlew :androidApp:assembleDebug` → `adb install -r`)
> 3. open the harness, tap **"Run 270M FORM rotation"** (GPU auto-selected on the real device)
> 4. `adb pull` the 4 `session-23-form-rotation-270m-m*.json` from `…/files/test-results/`
> 5. score: `ab_score.py --stock g3-270m-stock-mX.json --tuned <pulled mX.json>`; note per-form latency.

## The artifact (ready, gitignored — regenerate if missing)

- **`tools/pilot/litertlm-out/model.litertlm`** — int8, **435 MB**, LiteRT-LM v1.5.0 bundle.
- Regenerate (env `tools/pilot/.venv`, Py 3.13.14): see the convert recipe in the S23
  test-results doc. **Pin `litert-torch-nightly==0.10.0.dev20260623`** (`dev20260624` is broken).

## The goal (binary success)

`model.litertlm` loads in the Wend LiteRT-LM harness on the CPH2581 (SD8 Gen 3, GPU backend)
and **obeys the bare FORM token** — rotating CHRONO/LIST/SNAPSHOTS/CAPTION/NOTEBOOK/LETTER on a
held-out gold menu produces visibly different structures (the host A/B, on the phone). That's
the gate-1 mechanism proven on a real on-device-converted model through the real pipeline.

## Steps

1. **Stage the model to app-owned storage** — copy `model.litertlm` into the app's
   `noBackupFilesDir` via `ModelStaging` (the S14b pattern), pass an app-writable `cacheDir`
   to `GemmaEngine.load`. Do **not** sideload to `/data/local/tmp` (SELinux blocks the GPU
   shader/weight cache — the S14b finding). See [[project-emulator-litertlm-constraints]] +
   the S14b GPU-acceleration handover.
2. **Build the bare-FORM prompt path in the harness** — the trained model keys off the bare
   token: system = the pilot `SYSTEM` string (in `stock_baseline.py`), user =
   `"{menu}\n\nWrite today's postcard.\nFORM = {TOKEN}"`. A throwaway harness button that
   rotates the 6 tokens on one gold menu is enough; this is a mechanism check, not the product
   loop.
3. **Run + confirm divergence** on the GPU backend; eyeball that LIST→numbered,
   SNAPSHOTS→labelled, CAPTION→~50w block, etc., as the host run showed.
4. **(Cheap, while on the device) latency** — per-form decode tok/s vs the S19 E2B numbers
   (14.3 s GPU/opener). 270M should be much faster; fills the last open Q5 comparison for a tiny model.

## Then (separate efforts, not this session)

- **Size lever, only if <300 MB is wanted** — S23 found the **262k-vocab embedding is the
  floor**: int8 embedder = 166 MiB works, int4 = gibberish, and the converter nightly won't
  let the embedder (`GATHER`) take int8 while the transformer goes int4. Options: a newer
  converter with per-op mixed precision, a hand-authored quant policy that permits
  `GATHER`+int8, or a smaller-vocab tokenizer (retrain). 435 MB is already 6× < E2B.
- **Port the recipe to Gemma 4 E2B** — the real product target; tackle the E2B-specific
  converter blockers (the S21/S22 base-selection note).
- **Guessability** (gated, explicit-only — [[feedback-guesser-eval-explicit]]).

## What's already in place (don't rebuild)

- `tools/pilot/`: `stock_baseline.py` (`--adapter` A/B, `LOCKED_FORMS`), `format_training.py`
  (6-form filter), `ab_score.py`, **`litertlm_verify.py`** (host runtime A/B), adapters,
  merged dir, `model.litertlm`. Venv has the full convert + runtime stack.
- Corpus: `docs/plans/pilot-corpus/` (8-form record; training uses the locked 6).

## What this session is NOT

- Not the product fine-tune (270M is the de-risk vehicle; E2B is the target).
- Not a quality bar — mechanism + on-device proof. Pip-quality is later.
