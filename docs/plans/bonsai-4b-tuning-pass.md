# Bonsai-4B tuning pass — can our E2B lessons make the bundle candidate shippable?

> **Written S69-close (2026-07-28), a planning doc — no code ([[feedback-session-separation]]).** The S69
> extreme-quant host-side read (see [`session-69`](../dev-logs/sessions/session-69-extreme-quant-read.md))
> showed **Bonsai-4B Q1_0 (572 MB) has the best *prose* of the three candidates** — real voice, sensory
> grounding, a day that reads like a *story* — but is the least *reliable*: it **confabulates wrong-for-place
> facts** and **never terminates** (florid openers trailing off at the token cap). Crucially, a large part of
> that unreliability is our **E2B-tuned prompt harness not transferring** — we gave a Qwen-based 1-bit model
> E2B's homework, untuned, single-shot, no leak-pick. This session tests the one question that decides the
> **bundle prize**: *is the 4B's unreliability a fixable harness gap, or a 1-bit ceiling?*

Read alongside: [`extreme-quant-model-spike`](extreme-quant-model-spike.md) (the parent spike — Options A/B,
the load-bearing "param-class ≠ quality" risk) and [`track-b-clean-build`](track-b-clean-build.md) (the
`PlaceNarrator` seam a tuned Bonsai adapter would eventually plug into).

## Why this session exists — the bundle prize, and the question that gates it

The strategic win the user surfaced in S69: **Bonsai-4B @ 572 MB is the only candidate that fits an
install-time asset pack** (≤ 1 GB), so shipping it **bundles the model into the app** — no first-run fetch,
no hosting/CDN, no download-wait/failure UX, model present at launch. That kills a whole class of *deployment*
problems our current fetch-at-first-run E2B carries. (Our E2B is int4 @ 2.4 GB — over the bundle line, and it
can't be shrunk under it: sub-int4 Gemma = gibberish, our own pilot finding [[project-pilot-training-toolchain]].
So a bundle-able model *has* to be a different, 1-bit-trained one — hence Bonsai.)

But the bundle win is only bankable **if the bundled model is good enough to ship.** And the 4B — our only
bundle candidate — was the *least reliable* of the three on the raw read. So:

> **THE QUESTION: is Bonsai-4B's confabulation / non-termination a tunable harness gap, or a 1-bit ceiling?**
> If tunable → the bundle prize is real and worth going hard for. If a ceiling → the 4B can't carry the game
> and the bundle option dies with it.

This session answers it directly, the only honest way: **build a Bonsai-specific harness** — port the levers
we learned across ~60 sessions of E2B work — and re-read the tuned 4B against E2B on the same 10 places.

## What S69 established (the starting point)

- **Runtime is solved, host-side.** llama.cpp (Homebrew, Metal) runs Q1_0 on mainline — no fork; Bonsai
  sampler defaults `temp 0.5 / top_p 0.85 / top_k 20 / min_p 0`; ~83 tok/s (4B) on an M3.
- **The place-matched harness is built.** `~/StudioProjects/quant-spike/` (`extract.py` → `prompts.json`,
  `run_read.py` → `read.md`, per-model result caches). Models live in `~/StudioProjects/models/`. The 10-place
  set is the committed S66 `ab-anchors.json` (Igls, Washington DC, Mecca, Montserrat, Soltau, Andorra la
  Vella, Berkeley, Tokyo/Roppongi, Rome/Vatican, New Orleans/Algiers) — continuity with every prior read.
- **The read verdict (single-shot, E2B prompts, untuned):** 4B = best prose, but **confabulates**
  (Goldbichl-as-a-sweet, "Old Courthouse built 1181", New Orleans "soufflé à la française") and **won't
  finish**; 8B = more grounded but **leaks** (names the country/city/language, forbidden by the rails) +
  geography confab ("St. Louis, MO" for DC landmarks) + a bold-spam garble.
- **The reframe:** the failures split into (1) **instruction-following** (leaks, naming the language →
  plausibly tunable) and (2) **confabulation of wrong-for-place detail** (maybe base-capacity at 1-bit). This
  session's job is to find out which dominates for the 4B.

## The levers to port (our E2B lessons, applied to the 4B)

Everything below is *already proven on E2B*; the pass is about re-deriving each **for the 4B's reflexes**
(a persona/prompt attractor pool is model-specific — [[project-1b-reflex-pool]]) via the same
prompt-tuning-as-training-loop ([[feedback-prompt-tuning-beat-baseline]], human read = the loss signal).

1. **Real menus, not free invention (the #1 pattern, and the 4B's biggest problem).** The opener's job is to
   narrate *the handed stops*, inventing nothing. The 4B confabulates *past* the menu — the strongest anti-
   invention rails go here ("use ONLY these places; if you don't know a detail, don't invent one"). This is
   the lever most likely to separate "harness gap" from "1-bit ceiling": if hard rails *can't* stop the
   confabulation, that's the ceiling.
2. **Termination / cap the input (S47/S67).** The 4B writes a novel and runs out. Port `ITINERARY_STOP_CAP`
   (≈4) + `ITINERARY_EATERY_CAP` + an explicit "N stops, then stop — no 'the next day'" backstop, and set a
   sane `max_tokens` / stop sequence host-side. Cap-the-input was the S67 lever that bought a *day-arc*.
3. **Best-of-N + the content gate + leak-pick (S63/S64, already in the bench).** E2B is best-of-3 with a
   tiered pick (non-leaking AND names ≥ `MIN_NAMED_STOPS`). S69 ran the 4B *single-shot* with none of this —
   an unfair handicap. Port the multi-attempt + pick host-side; it directly attacks both leaks and thin/
   confabulated openers.
4. **No-leak rails (country / town / language).** The 4B leaks less than the 8B but still names places; keep
   the rails, and lean on the leak-pick (#3) to route around residual leaks.
5. **Own-words / anti-recital + persona-as-appetite (S55/S56, [[project-persona-voice-only]]).** The 4B's
   rich voice is the *asset* — the tuning must preserve it while tethering it to source (narrate the ONE
   distinctive thing in Pip's words, don't paste, don't confabulate). Persona = appetite/attention-domain,
   never tone.
6. **Structured profile, not history-in-context.** Already how the prompt is shaped; keep it.

## Method — the host-side tuning loop (fast, no device)

The big advantage this session inherits: **the loop is host-side, so no rebuild/emulator per iteration.**
Edit the prompt scaffolding → `run_read.py` → human-read → repeat. Two ways to vary the scaffolding while
keeping the *real place data* fixed:

- **(Recommended) A host-side prompt-assembler.** The captured `user` messages have a stable structure
  (country steer / language steer / "Things you saw and did today:" list / eateries / get-around / climate /
  task paragraph). Split each into **[place-data block] + [task/rails scaffolding]**, and tune the scaffolding
  while re-using the identical data block. Fastest iteration; the data stays byte-identical to what E2B saw.
- **(Fidelity check) Edit `Prompts.kt` + re-replay.** Slower (device loop), but proves a winning scaffold in
  the *real* builder before we trust it. Do this once at the end on the chosen scaffold, not per iteration.

Judge per [[feedback-good-clue-not-no-defects]] (full comparative human read, not a defect scan) and
[[feedback-judge-content-not-shape]] (content coherence). Aim to **beat** E2B, re-add only what the read
proves load-bearing. Try both samplers (Bonsai `temp 0.5` vs the bench's `temp 0.8`) if variety is thin.

## Deliverable / decision

A tuned-4B `read.md` vs E2B on the same 10 places, and a **go/no-go on the bundle option**:
- **Fixable → bundle prize is real.** The confabulation/termination came to heel with rails + best-of-N;
  the 4B (or a best-of-N 4B) reads at least as well as E2B *and* bundles at 572 MB. Next: prove it in the
  real builder, then it becomes a Track-B `PlaceNarrator` adapter + a bundle-vs-fetch decision.
- **Ceiling → bundle prize dies with the 4B.** Hard anti-invention rails *couldn't* stop the 1-bit
  confabulation → capacity, not prompt, is the lever, and we stay on fetch-at-first-run (E2B, or a fetched
  bigger model — the 8B-tuned or E4B paths).

## Open decisions to resolve in-session
1. **Assembler vs re-replay** (see Method) — recommend the host-side assembler for speed, `Prompts.kt`
   re-replay as the end fidelity check.
2. **How hard to push best-of-N** — E2B is N=3; a cheap 1-bit model could afford N=5–8 host-side. More N is
   the cheapest lever against both leaks and thin openers; find the knee.
3. **Sampler** — Bonsai `temp 0.5` (its default, more literal) vs the bench `temp 0.8` (more varied, maybe
   more confabulation). The read decides.
4. **Chat template** — llama.cpp applies Qwen3.6's template automatically; confirm it's the one PrismML
   intends (a wrong template quietly degrades everything).
5. **Scope of the port** — start with the *opener* (the confabulation + termination live there and it's the
   product's spine); bring the clue lenses in only once the opener holds.

## Sibling experiments (not this session's spine, but they inform it)
- **E4B control (Gemma-4 E4B, our runtime, our harness).** Not a deployment candidate (3.66 GB, can't
  bundle) but a diagnostic: if a bigger model *in our own family* also leaks/confabulates on these exact
  prompts, our harness is E2B-overfit → tuning any swapped-in model (Bonsai included) is expected work. Cheap
  to run on the emulator; run it if the 4B tuning stalls and we need to attribute the failure.
- **8B tuning / Ternary-4B.** The 8B (grounded but leaky) is the fetch-not-bundle alternative; the Ternary-4B
  needs the PrismML llama.cpp fork (upstream can't load its Q2_0 — tensor-offset mismatch, S69). Both are
  follow-ups only if the 4B ceiling turns out real.
