### Session 24 — the smallest content-USABLE model: Gemma 3 1B, trained + converted, gate-2 proven host-side

**Host-side (M3/16 GB), no device this session, no production app code.** S23 proved the gate-2
*toolchain + FORM-steering mechanism* but a critical read found the 270M content **not usable**
(base-capacity, not int8). S24 answered the question that left open — **what is the smallest base
whose CONTENT is usable** — and carried the winner all the way to a verified `.litertlm`.

**Answer: Gemma 3 1B.** It is the first pilot model with *both* usable content (the thing a
form-LoRA can't add) *and* the installed form knob — and the trained model survives conversion
into a working LiteRT-LM bundle. Gate-2 for the 1B is now proven host-side, end-to-end; the only
remaining step is the literal device run.

Data: [`session-24-smallest-usable-1b`](../../test-results/session-24-smallest-usable-1b.md) (local).

#### What ran

1. **The crux first (spike before instrument).** Generated Gemma 3 1B **prompt-only, untrained**
   over the 4 gold menus, **bf16 + 4-bit**, and *read* the content (the S23 lesson —
   [[feedback-judge-content-not-shape]]). **Content is USABLE at both precisions** — coherent,
   grounded, correct landmarks surfaced unprompted (Greyfriars Bobby, the Scott Monument, Tate St
   Ives, 13th-c. castle). Decisive vs the 270M word-salad on the same menus. **Content holds at
   4-bit** — the 262k-vocab embedder floor that turned 270M-int4 to gibberish doesn't bite at 1B.
   The cliff is between 270M and 1B, 1B on the usable side.
2. **Form-obedience prompt-only is weak (~2/6)** — the Llama-1B pattern, not the 4B's: the 1B
   defaults to flowing letter-prose and resists the compressed/structured forms. So it needs the
   FORM-LoRA (unlike the untrained 4B). *(Found + fixed a confound here: `stock_baseline.py` never
   honored `<end_of_turn>`, running generation to max-tokens with EOT-spam tails — added
   `_stop_at_turn_end`, mirroring the LiteRT-LM runtime.)*
3. **Trained the FORM-LoRA on `gemma-3-1b-it-bf16`** (gate-1 recipe verbatim: rank 8 / scale 20 /
   `num_layers 8` / lr 1e-4 / 300 iters / `--mask-prompt`, locked 6-form corpus, 132 train / 12
   valid). Same overfit signature; checkpoint by structural A/B → i300, peak mem 7.9 GB.
   **Clean A/B (bare token): stock 7/24 (29%) → tuned 17/24 (71%), shapes 1 → 4–6** — the
   install-the-knob lift (cf. gate-1 41%→91% Llama-1B, gate-2 17%→83% 270M). **Content survived
   training** (landmarks preserved, no confab/loops/garble; even the species cat-slips suppressed).
4. **Fused → int8 `.litertlm` → verified through the real LiteRT-LM runtime.** `mlx_lm fuse` →
   `litert-torch export_hf` → `model.litertlm` (int8, **1.2 GB** — ~2× < E2B; the int4 path would
   be ~0.58 GB but hits the same embedder-floor gibberish as 270M). **17/24 (71%) through the real
   runtime = no degradation from conversion**, content intact across all 4 menus.

#### The convert gotcha (toolchain finding)

The first 1B bundle **never halted** — coherent body then runaway garbage to max-decode
(`armafit<end_of_turn>` loops, `<unused900>`, ~13 min/menu; runtime log `Stop token sequence
{-1}`). Root cause: **`mlx-community/gemma-3-1b-it-bf16` ships no `generation_config.json`** (the
270M repo did), so `mlx_lm fuse` carried none into the merged dir and `litert-torch` baked **no
valid stop token**. **Fix: author `merged-g3-1b/generation_config.json` with
`eos_token_id: [1, 106]`** (`<eos>`=1, `<end_of_turn>`=106) and re-run *only* the convert — no
retrain. After: clean stop (108 KB → 3 KB, CAPTION lands its 50 w, LETTER signs off "— Pip").
Would bite on-device too — folded into [[project-pilot-training-toolchain]]. Device-ready bundle:
`tools/pilot/litertlm-out-1b-fixed/model.litertlm`.

#### Where gate-2 stands

**Proven host-side end-to-end for the 1B:** train → fuse → int8 convert → real runtime, with
content usable + form obedience preserved (71%) + clean stopping. This is the size-win route
realised — a bundle-able trained tiny model that *also writes usably* (the 270M couldn't). The
**load-bearing split holds: FORM-control is trainable at any size; CONTENT coherence is
base-capacity** — 1B is simply the smallest base with enough of the latter.

The 1.2 GB int8 size is real and large (~2× < E2B) but short of the spec's <300 MB — the sub-GB
int4 path is still blocked by the embedder floor (same as 270M; a sub-300 MB run needs per-op
mixed precision or a smaller-vocab retrain — unchanged from S23, a separate follow-up).

#### Next session — land the trained 1B on-device

Brief: [`session-25-1b-ondevice-run`](../../handovers/session-25-1b-ondevice-run.md). **Emulator
first** (does the fixed bundle load + run cleanly through the real Wend app, CPU — the S23
harness, repointed at the 1B), **then sanity-check the results** (content read + A/B vs the host
17/24), **then the physical device** (CPH2581 GPU + latency — the 1B should beat the S19 E2B
14.3 s/opener). Use the **fixed** bundle (`litertlm-out-1b-fixed/`) — the unfixed one runs away
on-device too. Deferred (unchanged): the <300 MB int4 lever, guessability (gated), and the E2B
port.
