### Session 22 — Path-1 prompt-only variety check: a bigger open model crosses the floor with no training

**Host-side (M3/16GB), no device, no production code.** Session 22 was *meant* to be
gate 2 (land a trained tiny model on-device). It opened instead on the gate-2 handover's
**cheap parallel check** — *"do early, may shortcut everything"* — and that check returned
a strong enough signal to reshape the forward plan, so it took the whole session. Gate 2
proper (landing Gemma 3 270M on-device) is now the next session.

#### What we ran and why

The handover's Path-1 check: run **V5 form-rotation prompt-only on a bigger free base** —
if a larger model *obeys* the `FORM` condition where stock E2B slid off (S14a/S14b), the
whole train→convert pipeline may be unnecessary for the product. Target was **Gemma 4
E4B** (the 4B mobile tier). It could not be run on this 16 GB machine (toolchain section
below), so **Gemma 3 4B** stood in as the capacity proxy for the research question
(*does more capacity grip V5 prompt-only?*).

#### Result — POSITIVE (data: [`session-22-path1-gemma3-4b-variety`](../../test-results/session-22-path1-gemma3-4b-variety.md))

**Gemma 3 4B (mlx 4-bit), prompt-only, no LoRA: ~6/8 forms reliably obeyed across the 4
gold menus (≈26/32 ≈ 81%), with genuinely distinct shapes** — numbered LIST, captioned
SNAPSHOTS, fragment NOTEBOOK, compressed CAPTION, LETTER, REVERSE. That's the **same band
as the gate-1 *trained* Llama-1B (91% / 5–7 shapes)**, with no training. Stock E2B/Llama
collapsed all 8 to one "Dear friend… Yours, Pip" letter; this doesn't.

- **The 5 "shape" forms (LIST/SNAPSHOTS/NOTEBOOK/CAPTION/LETTER) are bulletproof (20/20).**
- **MOMENT + REVERSE are the unreliable pair** — and they're the *conceptually hardest*
  (hold one scene; tell it backwards). Coherent failure pattern, not random.
- **Letter-voice bleed**: prose forms keep opening "Dearest [name]… Pip" — structure
  obeyed, greeting is a sticky default. Minor wrapper junk too (`***`, `~~~`, `[Image:]`).
- N=1 seed/cell (**#23** — hypothesis-generating), but 4-menu consistency gives it legs.

**Multi-seed confirm (same session, 3 seeds × 4 menus = 12/form)** — added a `--seed` flag
and re-ran. It corrected the single-seed read *in both directions* (vindicating #23):
**SNAPSHOTS overrated** (looked 4/4, actually ~8/12) and **MOMENT underrated** (looked
~1/4, actually 7/12, and *menu-correlated* — holds on evocative single-scene menus,
collapses on day-itinerary menus). Confirmed bulletproof 12/12: CHRONO, LIST, LETTER,
NOTEBOOK, CAPTION. SNAPSHOTS ~8/12 (mild drift to short-prose). **MOMENT 7/12 and REVERSE
6/12 are coin-flips even at 4B prompt-only** — the residual the hardest ~25% of forms that
*training* would target. Also confirmed robust: the **letter-greeting bleed** makes CHRONO
and LETTER structurally overlap (de-greeting CHRONO is the one cheap fix to recover a clean
6th distinct shape).

**Decision — lock the reliable set, drop the coin-flips: keep CHRONO / LIST / SNAPSHOTS /
CAPTION / NOTEBOOK / LETTER; drop MOMENT + REVERSE.** A coin-flip form in rotation is
anti-variety (silently collapses to default half the time, spending a slot for nothing),
and both are weakest for the guess-game goal anyway (REVERSE = gimmick; MOMENT reduces
locale-clue spread). **Consequence:** variety is now solved *prompt-only* on the bigger
model → gate-2 training's remaining value is the **on-device size win, not form-obedience**,
and the reduced 6-form set is *easier* for a tiny model to learn. The lock is
model-independent — re-confirm on whatever model ships (esp. a trained 270M).

#### The strategic reframe — a third option the deliverable didn't have

The deliverable framed the variety-floor exits as **Path 1 = manufacturer A2 (iOS / AFM)**
and **Path 2 = train a tiny model (the pilot)**. This result opens **Path 1′: a bigger
*open* model, still self-bundled (tier A1), that crosses the floor prompt-only** — no
training, no iOS pivot, no manufacturer dependency, at **~the same on-device size as the
E2B we ship** (Gemma 3 4B 4-bit ≈ 2.5 GB vs E2B ≈ 2.6 GB). And Gemma 3 is the *blessed*
conversion family (see below), unlike the gemma4 E-series.

The genuine fork is **simplest-path vs smallest-on-device**:

| | Path 1′ (this session) | Path 2/3 (the size goal) |
|---|---|---|
| Model | Gemma 3 4B, prompt-only | trained Gemma 3 **270M** (or 1B) |
| On-device size | ~2.5 GB (no win) | **<0.3 GB** (8× smaller) |
| Training | none | LoRA + convert |
| Convert risk | n/a | **low** — Gemma 3 is blessed (today's finding) |
| Variety floor | crossed (≈81%) | crossed at 1B host-side; 270M unproven |

**The on-device size axis is what decides it.** On Android a large model **can't ship
inside the app** (Play size limits) — it's a separate first-run download regardless (this
is already Wend's E2B architecture). So Path 1′ buys variety for free but keeps the big
download; the **trained-tiny 270M (<300 MB) is the only route that meaningfully shrinks
(or could bundle) the install** — the spec's ~600 MB free-app-conversion concern. (On
iOS the question dissolves differently — Apple *ships* the model via Foundation Models,
so nothing is bundled at all; the B2/A2 tiers.) **Smallest-on-device → trained-tiny;
least-pipeline-risk → bigger open model prompt-only.**

Both findings point at the **Gemma 3 family**: Path 1′ uses Gemma 3 4B; the size-winning
route should train **Gemma 3 270M/1B** because that's the conversion family we confirmed
actually works.

#### E4B toolchain intel (vindicates + sharpens the gate-2 base-selection thesis)

Trying to run E4B-exact surfaced concrete facts now folded into
[`gate-2-ondevice-base-selection`](../../plans/gate-2-ondevice-base-selection.md):

- Gemma is a **gated** HF repo (first time it mattered — gate-1's Llama was ungated).
- Gate-1's env (Py 3.9 / mlx-lm 0.29.1) **predates `gemma4`**; rebuilt on Py 3.13 /
  mlx-lm 0.31.3.
- **mlx's `gemma4` loader cannot load E4B at all** — inference *and* `mlx_lm.convert` both
  die on the same `k_norm`/`k_proj`/`v_proj` key mismatch (q_proj *not* missing → the
  E-series MatFormer/KV-share layout isn't implemented). **E-series conversion is broken
  in current mlx; Gemma 3 is the blessed path.**
- **transformers 5.12.1 supports `Gemma4ForConditionalGeneration`** and loads the bf16
  base — but bf16 E4B is **~15 GB**, spilling to disk on 16 GB → unusably slow. (Plus a
  transformers-5.x break: `apply_chat_template` returns a dict not a tensor.)
- **Gemma 3 4B (mlx 4-bit) loaded clean.**

Net for gate 2: **train the tiny model on Gemma 3 (270M/1B), not gemma4 E-series** — the
conversion path is the bottleneck and Gemma 3 is the one that works today.

#### Housekeeping

- Cleaned up the E4B dead-ends: deleted the 15 GB bf16 base cache + the broken community
  4-bit quant + the failed run logs. Gate-1's Llama cache and the production `.litertlm`
  files untouched.
- **Kept**: the Gemma 3 4B model cache (~2.5 GB, for the multi-seed confirm) and the run
  JSONs (`tools/pilot/runs/g3-4b-path1-check/` — the evidence).
- The gate-1 trained artifacts are where they were: `tools/pilot/adapters/` +
  `adapters-100/` (host-only 11 MB LoRA adapters; never deployed — gate 2 is the landing).

#### Queued / for later work

- ~~**Multi-seed confirm**~~ **DONE this session** (3 seeds × 4 menus) — confirmed; led to
  the form-set lock (keep 6, drop MOMENT/REVERSE) above.
- **De-greet CHRONO** (one prompt fix) to re-separate it from LETTER — product pass, not now.
- **Fold Path 1′ into the deliverable** — Part 2 breakpoint map's **A1 row** gains a
  "bigger open model crosses the variety floor prompt-only, install-size = separate
  download on Android" nuance; Part 3 gains the simplest-path-vs-smallest fork. *Flagged,
  not done* (avoid editing the finished deliverable mid-investigation).
- **Guessability + latency** for any Gemma 3 4B swap (gated guesser-eval; on-device
  latency vs the S19 E2B numbers).

#### Next session

**Gate 2 proper — land a trained Gemma 3 270M on-device for testing.** Brief:
[`session-22-gate2-toolchain-derisk`](../../handovers/session-22-gate2-toolchain-derisk.md)
(updated this session with the toolchain intel + the sharpened goal). No build/tests
(host-side analysis only this session).
