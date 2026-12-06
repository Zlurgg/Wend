### Session 36 — the trained Gemma 3 1B on-device: out (base-capacity floor), Phase 1 closed

**On-device (Wend_1B emulator, CPU); one-line wiring + setup + read; 197 tests green.** The skipped
S25 device run, finally done — and the last open rung of the Android PoC Phase-1 model gate. The
*small-as-possible* candidate, the **trained Gemma 3 1B** (S24, int8 `.litertlm`, 1.2 GB), staged
through the real Wend app and run through the **current S29 appetite×form opener pipeline**. Read first:
[`session-35-android-poc-model-gate`](session-35-android-poc-model-gate.md) + S24
[`session-24-smallest-usable-1b`](session-24-smallest-usable-1b.md). Data:
[`session-36-trained-1b-device`](../../test-results/session-36-trained-1b-device.md).

#### The question + bar

**Is the half-size trained 1B good enough to ship in the showcase instead of E2B?** (E2B int4 2.59 GB →
1B int8 1.2 GB — the *good as possible, small as possible* trade, pointed at the small end.) Bar set
before reading: adopt **only if content through the real pipeline is good-enough**, judged content not
shape ([[feedback-judge-content-not-shape]]); else E2B holds.

#### The fair-run setup (off-distribution by design)

The 1B learned **bare FORM tokens** (`PILOT_SYSTEM`), **not** the product appetite×form /
`GUESS_OPENER_STANCE` stack — so the ①②③ buttons feed it off-distribution prompts. That's the right
test: **primary = content through the REAL pipeline** (does a 1.2 GB model produce usable, grounded
openers in the actual product loop?); form/appetite obedience is **secondary, don't over-read** (a low
number is expected off-distribution, not disqualifying). One code change (the only one left for this
session per session-separation): added the pilot to `ModelStaging.CANDIDATES` so the `Wend_1B` AVD
auto-resolves to `"Gemma 3 1B (trained)"`. Env per [[feedback-isolated-model-envs]] (clone AVD, one
bundle each); header verified `model=Gemma 3 1B (trained)` before running. Two arms, 32 cells each,
**0 errors** — the `-fixed` stop-token bundle halts cleanly on-device (the S24 runaway did not recur).

#### Verdict — OUT: the content floor breaks in ways E2B never does

Half the install, but **base-capacity floor failures** (E2B is 0-error / grounded / clean across
S29–S31). Four classes, all content not form:
- **Catastrophic decode loops** (the S8-era small-model failure): [8] Snowdonia (544w) repeats *"the
  valley dropping away… one long one sided run of the slate hills"* **~20×**; [26] St Ives (402w) loops
  a full paragraph **6× verbatim**; [16] Whitstable (710w) ends *"I followed him…"* / *"I got down on
  the ground…"* on repeat.
- **`<pad>` / stray tokens in prose** ([2], [11], a bare `7`, a truncated *"made of wood and v."*).
- **Foreign-script garble** — *"theষম"* (Bengali), *"tuneful lغات"* (Arabic), *"Shysuckle"* for Shambles.
- **Confabulated geography** — Bristol gets *"The tube"*, *"Oxford Street"*, *"Whitby"*; names *"Bristol"*
  outright.

**Fair credit:** the trained appetite/form skill **partially transfers even off-distribution** (Forager
→ markets, Magpie → objects, Talker → voices; ~6/32 passable). But ~8/32 hitting loops/garble/pad and the
rest reading fragment-y is disqualifying for a showcase.

#### The decisive interpretation (and the training-stack answer)

The failures are **base-capacity decode breakdown, NOT off-distribution-prompt artifacts** — two proofs:
(1) the **BASELINE arm shows the identical floor** on a *different* off-distribution prompt (plain
`GUESS_OPENER`) → it's the model, not the prompt; (2) off-distribution prompting **cannot** cause
repetition loops / `<pad>` leakage / Bengali script — only base-decoder failure can; it can only weaken
form/appetite obedience, which is the part that *did* partially work. This is the **S23/S24 split landing
on-device: FORM/appetite control is trainable; CONTENT coherence is base-capacity.**

So the question the user raised — *do we update the training stack with the appetite×form improvements
made since the 1B was trained?* — resolves to **no**. Retraining would fix the *trainable* axis
(form/appetite obedience) but do **nothing** for the loops/garble/pad/confab — the *base-capacity*
failures that disqualify it. The handover's pre-registered rule (retrain only if content is
*borderline-but-promising*) → the read is sub-bar with catastrophic failures, not borderline → don't
invest; the 1B can't be rescued by training.

#### Phase 1 closed — the three-way settled

| model | size vs E2B | verdict | why |
|---|---|---|---|
| Gemma 4 E4B | +41% | out (S35) | marginal edge, leaves gesture floor; same Gemma-4 family |
| Gemma 3 4B | int8 ≈5 GB | undeployable (S35) | no functional int4; int8 kills size-parity |
| **trained 1B** | **−54%** | **out (S36)** | base-capacity floor: loops / garble / pad / confab |
| **E2B** | — | **holds** | 0-error, grounded, clean (S29–S31) |

**Scaling within self-bundled A1 is a wall in both directions** — bigger doesn't fix the floors (E4B),
smaller breaks down on-device past the 270M↔1B cliff (1B), same-size-more-capable is undeployable (4B).
**E2B is the floor we control** — and this on-device run is the measured close of "go smaller via
training" (the S25 run that was skipped), confirming S23/S24/S33.5 on the device.

#### Next — Phase 2: clue refinement on E2B

The clue rounds have **never been measured on the current S16/S29 pipeline** — S32 was a *deliberately
light* pass (read + one edit) on **old-pipeline data** (S13.2 Probe 6), premised on "tune clues AFM-side"
— a premise now **void** since E2B ships in the PoC. So Phase 2 is the real measure-and-refine: bring
the clues up to the opener's standard on E2B (weak lenses LINGUIST/SOUND/WATCHER per S32), judged with
the guesser question ([[feedback-good-clue-not-no-defects]]). Then Phase 3 (game integration — wire the
current appetite×form opener + clue config into the playable loop), finish the spike, build the PoC.
See [[feedback-judge-content-not-shape]], [[feedback-isolated-model-envs]],
[[project-pilot-training-toolchain]], [[project-android-poc-interim]], #23.
