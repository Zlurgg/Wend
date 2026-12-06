# Session 70 — Bonsai-4B opener tuning pass: v4 locked, the info-gap direction found

**Date:** 2026-07-28. **Scope:** the S70 plan ([`bonsai-4b-tuning-pass`](../../plans/bonsai-4b-tuning-pass.md)) —
port our E2B lessons to a Bonsai-specific host-side harness and answer the load-bearing question:
**is Bonsai-4B-Q1_0's confabulation / non-termination a fixable harness gap, or a 1-bit ceiling?**
All work host-side (llama.cpp / `llama-server` / Metal, local Mac, no device), on the committed 10-place set.
Harness: `~/StudioProjects/quant-spike/tune_opener.py` (the opener tuning loop, built this session).

## Headline

**Mostly a harness gap, not a ceiling.** Every "unshippable" symptom from S69 came to heel with the right
scaffold — and the fix was **subtraction**, not more E2B levers. The locked **v4** scaffold produces
**terminating, ~0-leak, vividly-painted, mostly-grounded** days at **572 MB that beat E2B on the core
"spark + paint" axis** (user + my read agree). The one genuine residual is **low-frequency factual-recall
confab about landmarks** (Kaaba-as-red-sandstone) — the 1-bit ceiling the research predicted, and now
understood as an **info-gap**, which seeds the next session. **The bundle prize is go-leaning.**

## The tuning arc (host-side, best-of-5, temp swept then locked 0.5)

The harness reuses each place's **real data block** (byte-identical to what E2B saw — capped stops/eateries,
climate) and swaps only the **SYSTEM + TASK scaffold**, so the model is the only variable. Best-of-N with a
**leak / termination / grounding** pick-gate (the levers S69 ran without). Human read is the verdict
([[feedback-good-clue-not-no-defects]]); the pick is a nav aid.

- **v1** (anti-invention + best-of-5, temp 0.8) — prose beats E2B decisively, but **0–3/10 land an ending**
  (writes to the token cap, trails off mid-sentence), leaks frequent, confab persists (Goldbichl-as-a-drink,
  Abita-as-rice). Established the two hard axes: **termination + confabulation**.
- **v2** (closing-beat + "finish your sentence" + more room + **temp sweep 0.5/0.8/1.0**) — termination fix
  **failed** (5/150 candidates clean); confab temp-invariant; **temp 0.5 best** (fewest leaks 3/10, most
  clean ends). Also **reclassified leaks** per the user: an **activity leak** (town inside a real multi-word
  venue name — "Algiers Courthouse", "Roppongi Hills") is ALLOWED (stripping it mushes the clue —
  [[feedback-answer-leak-definition]]); only a **bare** town/country/language announcement flags.
- **v3** (SUBTRACTIVE + short-note purpose, drop get-around) — **the breakthrough.** Stripped the E2B
  richness-push (*"paint what it looked/sounded/tasted/felt…"* = an instruction to elaborate forever), framed
  the artifact as *a few short lines, like a note to yourself*, dropped the junk-prone get-around section.
  **Termination SOLVED: picks 10/10 clean, 34/50 candidates clean, avg 410w→243w.** The server log confirms
  the model now self-terminates (~150–240 decoded tokens, under the cap) — **purpose gave it a model of
  "done."** The user's two hypotheses both landed: **(Q2) clearer purpose** + **(Q3) the E2B lessons were
  actively hindering us** (accelerant on a model whose failure is over-generation).
- **v4** (kill the sign-quote invitation + food-from-eateries-only + drop the transit ask; + research belt-and-
  suspenders `--jinja` / `top_k 20` / explicit `<|im_end|>` stop) — **the two invited confab classes killed.**
  Invented sign-text (Soltau's *"1900–1945"*, Rome's garbled *"molto abatto"*) **gone**; food now sourced
  correctly (New Orleans gets a **silver pendant** from the jeweller, not "a cold beer"). Prose **held
  completely.** Picks 10/10 clean, 42/50 candidates clean, 1/10 bare leak (the Igls data quirk). **← LOCKED.**
- **v5** (v4 + "describe don't assert": no age/history/made-of) — killed the **worst** recall-confab (no
  Kaaba-red-sandstone; 0/10 leaks) **but it's whack-a-mole**: a couple of invented signs crept back
  (Five Guys "Fajitas"), termination softened (30/50), prose drifted slightly generic. **A lateral move, not
  an improvement** → this IS the finding: **v4 is the floor of what prompt buys; the rest is the model.**
  Bonsai's equivalent of the S57 "armature floor" — further tightening now trades error classes rather than
  removing them.

**Lock decision (user): v4.** For a *guessing* game an invented sign is worse than an occasional
monument-material slip (a fake sign misleads the guesser), and v4's termination is cleaner. `SCAFFOLD_VERSION`
= "v4 (LOCKED S70)"; v5's describe-don't-assert paragraph reverted out of `tune_opener.py`.

## Why the failures were harness, not ceiling — the mechanism

The confab split into three classes by **cause**, each with a different lever:
1. **Invented signs** — we *invited* it (*"you may copy the real words on a sign"*) while supplying **zero
   real sign data** → it could only invent. Killed by not inviting. ([[project-linguist-signs-data-not-prompt]].)
2. **Dish-from-a-non-food-name / venue-conflation** — we let food come from anywhere → it made dishes out of
   hills and cable cars, got a beer from a jeweller. Killed by food-from-eateries-only.
3. **Factual recall about the monument itself** (Kaaba's material, Goldbichl's nature) — the **info-gap**: the
   model doesn't *know* and we don't *tell* it. This is the genuine 1-bit residual, per the research below.

## Research (parallel subagent, verified w/ URLs — see below)

- **Non-termination is a known Qwen3-family issue** (Bonsai = Qwen3-4B arch): the EOS shifted `<|im_end|>` →
  `<|endoftext|>` while the template still emits `<|im_end|>`, so a mismatched/fallback template = the model
  "won't learn where to stop." Mitigation: `--jinja` (use the GGUF's embedded template) + explicit stop
  sequences. **BUT** v3 showed purpose-framing alone fixed termination — the model *does* emit EOS once it
  feels done; `--jinja`/stop are belt-and-suspenders (folded into v4).
- **Confabulation is the expected 1-bit signature:** aggressive (sub-2-bit) quantization degrades
  **instruction-following + factual recall disproportionately to fluency** — exactly our "gorgeous prose,
  shaky facts" pattern. Sources: arxiv 2506.09104 (2-bit QAT), BitNet (JMLR v26/24-2050), the Qwen3 EOS
  writeup (kaitchup), llama.cpp #20099.
- **PrismML sampler (official 4B card):** temp 0.5, top_p 0.9, top_k 20, rep-penalty 1.0. **No higher-bit 4B
  exists** (only Q1_0 @ 572 MB) — the clean control to isolate quant-vs-model is **stock Qwen3-4B at Q8/BF16**.
- **Strongest structural lever if needed:** llama.cpp **GBNF grammar / `--json-schema`** constraints.

## The next direction (user insight — the session's most important output)

**The residual confab is an info-gap, not a prose gap — and retrieval substitutes for recall.** The model
confabulates the Kaaba's material because it neither *knows* it nor is *given* it. Currently we feed a
**parsed, capped structured profile** (≤4 stops / ≤2 eateries / climate) — **not** the full article, and there
is **no retrieval**. But the data layer **already fetches the full Wikivoyage article**; we just cap it away.
So *more info is nearly free to test*. Two flavours, very different cost/risk:
- **(A) Fatter static context** — feed more/all of what we already fetched. Cheap, deterministic, testable
  host-side now. Watch: does 1-bit *use* it faithfully; leak-surface; termination.
- **(B) On-demand retrieval / tool-use (agentic)** — the [[agentic-retrieval-pcc]] concept. **Capability
  question:** full-precision Qwen3-4B tool-calls, but the 1-bit build's tool-use is unmeasured and **likely
  poor** (same degraded axis). Bounded test only, gated behind (A) showing the model can use provided context.

## Go/no-go status: **go-leaning** for the 572 MB bundle prize

v4 = terminating + ~0-leak + paints-better-than-E2B + mostly-grounded, bundled at 572 MB (install-time asset
pack, no first-run fetch). Honest caveat: low-frequency factual-recall slips about landmarks (the 1-bit
ceiling / info-gap). **Not a final go** — the info-sufficiency session (below) is the next input, and the real
builder fidelity check + a `PlaceNarrator` adapter are still ahead ([`track-b-clean-build`](../../plans/track-b-clean-build.md)).

## Two queued next sessions (order = user)

1. **Information-sufficiency (next; my rec).** Test (A) fatter context → does feeding Bonsai the richer/full
   article kill the recall-confab, and does a 1-bit model use it faithfully? Gate (B) on any tool-use signal.
   Closes the opener's last real weakness; cheap (data already fetched). Ties to
   `docs/notes/data-enrichment-direction.md` + [[agentic-retrieval-pcc]].
2. **Responsive-clue-on-miss (the big-upside capability probe).** Can the extra 2B do the thing E2B
   structurally couldn't — take a wrong guess and steer toward the real place with a hint calibrated to
   near/far (geometry owns near/far, model voices + hints)? [[project-clues-are-country-level]] says this is
   clues' real home; [`responsive-clue-on-miss`](../../plans/responsive-clue-on-miss.md).

Then plan → Track-B.

## Artifacts

- Harness: `~/StudioProjects/quant-spike/tune_opener.py` (LOCKED at v4). Reads: `out/read_tuned.md` (v1),
  `read_tuned_v2.md` (temp sweep), `read_tuned_v3.md`, `read_tuned_v4.md`, `read_tuned_v5.md`; candidate
  sidecar `out/tuned_4b_candidates.json` (currently v5's — re-run v4 to regenerate). Prompts: `out/prompts.json`.
- No repo code changed (research/dev-piece — [[feedback-session-separation]]); this is the bench.
