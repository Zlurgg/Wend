### Session 23 — Gate 2: a trained Gemma 3 270M, converted to `.litertlm` and verified through the real LiteRT-LM runtime (on the Mac)

**Host-side (M3/16 GB), no device this session, no production app code.** Gate 2's
load-bearing question — *does our controllability recipe survive fine-tune → merge →
conversion → running in LiteRT-LM?* — is answered **YES, end-to-end, on the Mac.** The
only remaining gate-2 step is the literal Android run (the host runtime is a strong
proxy: same `Engine`/`Conversation` C API, same `.litertlm` bundle).

Data: [`session-23-gate2-270m-ondevice-conversion`](../../test-results/session-23-gate2-270m-ondevice-conversion.md).

#### What ran

1. **Corpus trim 8→6 (the S22 lock), non-destructively.** Added `LOCKED_FORMS`
   (CHRONO/LIST/SNAPSHOTS/CAPTION/NOTEBOOK/LETTER) to `stock_baseline.py`;
   `format_training.py` filters `teacher-raw.jsonl` (kept whole as the gate-1 record) to
   the 6 → 132 train / 12 valid. MOMENT/REVERSE stay runnable via `--forms`.
2. **Stock floor** of `gemma-3-270m-it-bf16`: collapses on the bare token (4/24) —
   greeting-bleed letters + **empty** LIST/SNAPSHOTS/CAPTION.
3. **LoRA train** (gate-1 recipe verbatim: rank 8 / scale 20 / `num_layers 8` / lr 1e-4 /
   300 iters / mask-prompt). Same overfit signature as gate-1 (val loss climbs); pick by
   the structural A/B, not val loss.
4. **Host A/B (mlx): stock 4/24 (17%) → tuned 20/24 (83%)** across gold m1–m4 — the
   gate-1 result (41%→91% on Llama-1B) **reproduced on an 8×-smaller, production-family
   model.** iter-300 best (i100 18, i200 19, i300 20).
5. **Fuse → convert → run, all on the Mac.** `mlx_lm.fuse` → HF merged dir (still obeys
   6/6); `litert-torch export_hf` → **`model.litertlm` in 44 s** (int8
   `dynamic_wi8_afp32`, valid LiteRT-LM v1.5.0 bundle).
6. **Verified the converted bundle through the real LiteRT-LM runtime** (`litert_lm`
   Python API = the Android API): **stock 4/24 → tuned 19/24 (79%)**, 6 distinct shapes,
   coherent on-task prose — within sampling noise of the mlx 20/24. **Conversion did not
   degrade the skill.** New harness: `tools/pilot/litertlm_verify.py`.

#### The two headline findings

- **Conversion on Gemma 3 270M is genuinely the blessed path — and it runs on the Mac.**
  The gate-2 handover budgeted Colab/Linux for the convert step (the E2B reverse-
  engineering wall). For 270M it's one documented CLI (`litert-torch export_hf`), the
  whole stack has **macOS-arm64 wheels**, and host inference uses the same C API as
  Android. Vindicates the S21 "train tiny on Gemma 3, conversion is the bottleneck"
  decision — the bottleneck barely exists at this size. **Toolchain gotcha:** the
  `dev20260624` nightly is broken (missing `experimental.minijinja_transpile`) — **pin
  `dev20260623`**.

- **Smallest-functional is bounded by the embedding table, not the transformer.**
  Sweep: int8 = **435 MB, functional**; int4 (per-tensor *and* per-channel) = **228 MB,
  gibberish**. The 262 k-vocab embedding is 167 M params (64% of the model); it survives
  int8 (166 MiB) but collapses at 4-bit. Mixed precision (int8 embedder / int4
  transformer) is **rejected by this converter nightly** (the embedder `GATHER` has no
  int8-INTEGER policy). So today it's all-int8 (works) or all-int4 (gibberish):
  **435 MB is the smallest confirmed-functional artifact** — still **6× smaller than the
  shipped E2B (~2.6 GB)**. Sub-300 MB needs per-op mixed precision or a smaller-vocab
  tokenizer (retrain) — a follow-up, not a blocker. This sharpens the S22 "gate-2's
  value is the size win" framing: the size win is real and large (6×) but **the
  big-vocab embedding floor caps it short of the spec's <300 MB at this precision.**

#### Wired + ran the on-device harness (emulator) — gate-2 criterion met on CPU

Built the on-device FORM-rotation harness and ran it through the real Wend app:
`FormRotationRunner` (PILOT_SYSTEM + the gold menus + the bare-FORM rotation), a
`ModelStaging` pilot path (`gemma-3-270m-pilot.litertlm`, staged independently of E2B), a
dedicated activity-owned pilot `GemmaEngine`, and a "Run 270M FORM rotation" harness button.
adb-pushed `model.litertlm`, installed, tapped: **stock 4/24 → tuned 19/24 (79%), identical
to the host runtime** — no degradation through stage → load → generate via the production
LiteRT-LM 0.12.0 path. Staging 535 ms, pilot CPU load 1295 ms, 24 cells ~42 s, coherent
on-task output (with the expected 270M wobble). The 24 openers are readable at
`tools/pilot/runs/ondevice-emulator/openers-readable.md`. **The binary gate-2 criterion is
met on the emulator (CPU).** Note: the FORM-rotation harness produces *openers only* — clue
generation is out of scope for the pilot (the model was trained for opener form-obedience).

#### Critical content read (session close) — the structure passed; the meaning didn't

Reading the actual 270M openers (not just the shape score) flipped the read: **the content
is not usable.** Two modes — nonsense-under-compression ("a wall to a book, a spire to a
palace"; `不上`) and confabulation/loops (random centuries, invented "retirement home", a
"lemon" loop ×8). **And it's base-capacity, not int8:** the bf16 mlx originals are just as
bad. The score I'd been quoting (`ab_score`) only measures FORM-obedience / shape — it was
blind to meaning, and that blindness rode all the way to the device. Lesson saved as
[[feedback-judge-content-not-shape]]: judge content sanity host-side, before convert/device.

**Mined existing data on the same gold menus** to place the cliff without spending anything:
Gemma 3 270M (LoRA) = nonsense; Llama-1B (LoRA, gate 1) = borderline; **Gemma 3 4B
(prompt-only, untrained, S22) = genuinely usable.** So **FORM-control is trainable at any
size; CONTENT coherence is base-capacity** — a form-LoRA adds the knob, not fluency (which
is why the untrained 4B writes well and the trained 270M can't). The capability cliff sits
between 270M and 1B.

#### Where gate 2 stands

The **toolchain + steering mechanism are fully proven** (train → merge → int8 convert →
real LiteRT-LM runtime → real app on the emulator, 19/24 *structurally* at every stage).
But **270M is below the content floor** — gate 2's binary criterion is met for *mechanism*,
failed for *usable output*. The real-device GPU run is now low-value (a content-dead model;
only a latency datapoint). The live question has moved from "does it convert/run" (yes) to
"**what is the smallest base whose content is actually usable**" — answered host-side, since
content is a property of the model, not the device.

#### Next session — smallest content-usable model (host-side)

Brief: [`session-24-smallest-usable-model`](../../handovers/session-24-smallest-usable-model.md).
(1) Build a **content/sanity check** beside `ab_score` (grounding, loop, garble, coherence)
so model-tier decisions are gated on meaning, not shape. (2) Test **Gemma 3 1B** host-side
(blessed convert family, ~0.58 GB 4-bit — 4.5× < E2B): prompt-only form-rotation first (does
it obey forms like the 4B, or need training like Llama-1B), then content-judge. (3) Decision
tree: smallest content-usable base wins → convert + device only that one. Fallbacks: Gemma 3
4B prompt-only already works (no size win, ~2.5 GB); and if *no* shippable size is coherent
enough even with training, that's a clean, publishable **Path-3** finding. The 270M
device-run + the <300 MB size lever are deprioritized (content-dead model).
