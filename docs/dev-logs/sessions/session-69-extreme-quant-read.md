# Session 69 — Extreme-quant host-side read: Bonsai 1-bit vs E2B

**One line:** Ran the extreme-quant spike's Phase-1 host-side prose read — three Bonsai 1-bit GGUFs vs our
E2B baseline on the same 10 places. **Bonsai-4B Q1_0 (572 MB) has the best prose of the three** (real voice,
sensory grounding, a day that reads as a *story*) but is the least *reliable* — it **confabulates
wrong-for-place facts and never terminates**; **8B (1.16 GB)** is more grounded but **leaks the answer**
(names country/city/language) + confabulates geography. **The reframe (user-driven): much of the
unreliability is our E2B-tuned harness not transferring, not the model's ceiling** — and the strategic prize
is that the **4B bundles at 572 MB** (fits an install-time asset pack, no first-run fetch). So the next
session is a **Bonsai-4B tuning pass** to find out if the bundle candidate can be made shippable.

## What was done (Phase 1 of the extreme-quant spike, host-side)

Method chosen S69-side (user): **host-side-first** on the Mac — read the 1-bit prose before any Android
build ([[feedback-judge-content-not-shape]], the plan's cheapest-gate-first). The Arm-0 E4B control and
device/bundle phases are deferred; this session is the kill-switch read.

1. **Verified current standards** ([[feedback-verify-current-standards]]) — Bonsai sizes hold (4B Q1_0 =
   **572 MB**, 8B Q1_0 = **1.16 GB**, Ternary-4B Q2_0 = **1.07 GB**), and the one material update: **Q1_0 is
   merged into mainline llama.cpp** (build b8682, Metal kernels) — **no fork needed**. Play install-time
   asset-pack ceiling still **≤ 1 GB** → 572 MB clears it. Gemma-4 E4B control is runnable on the existing
   LiteRT bench (already on disk, `.litertlm`).
2. **Built the host-side read harness** (`~/StudioProjects/quant-spike/`, out of the repo):
   - `llama.cpp` via Homebrew (Metal) — smoke-tested 4B Q1_0 at ~83 tok/s, clean coherent prose.
   - Downloaded the 3 GGUFs to `~/StudioProjects/models/` (alongside the E2B/E4B `.litertlm`).
   - **No bench instrumentation needed** — the `GameSessionRecord` *already* serialises both the exact prompt
     inputs (`opener_cell.writer_system_instruction`/`writer_user_message`; each `clue_cells[]`'s
     `system_instruction`/`user_message`) **and** the E2B outputs. So one bench **replay** of the committed
     10-place `ab-anchors.json` (on the emulator, E2B) gave the place-matched prompts + the E2B baseline in
     one pull. `extract.py` → `prompts.json`; `run_read.py` feeds the *identical* strings to each GGUF via
     `llama-server` /v1/chat/completions (each model wraps the identical content in its own native chat
     template — faithful) and lays them side-by-side. **Presenter, not judge** — no auto-scoring, the human
     read is the verdict ([[feedback-good-clue-not-no-defects]]).
   - Fixed two harness bugs mid-run: `llama-cli` defaults to an interactive REPL (hung + spun a 4.7 GB log) →
     switched to `llama-server`; and the read script only wrote its output at the very end, so the Ternary
     load-crash discarded the 4B+8B work → made it **resilient** (cache each model's results the moment it
     finishes; tolerate a model that won't load).
3. **Ran the read** — 4B + 8B across all 10 places (`read.md`). **Ternary-4B Q2_0 would not load on mainline
   llama.cpp** — `blk.0.attn_k.weight has offset … expected …`, a **tensor-offset/alignment mismatch** (file
   size matched exactly, not corrupt) → **Q2_0 needs the PrismML llama.cpp fork**; the two Q1_0 models load
   fine on upstream. Ternary deferred.

## The read (the verdict — full side-by-side in `quant-spike/out/read.md`)

**Neither Q1_0 model is a clean drop-in win over E2B — but not because the prose is worse; it's often
richer. They fail on the two things this guess-game's whole prompt architecture protects: truth and
not-leaking.**

- **Bonsai-4B Q1_0 (572 MB — the bundle candidate): best prose, least reliable.** Real voice + atmosphere
  E2B lacks. But (a) **confabulates wrong-for-place** — Igls "Goldbichl, a traditional sweet" (it's a hill),
  New Orleans "soufflé à la française at the Seafood Zone", "Old Courthouse built 1181"; and (b) **never
  finishes** — florid openers trail off mid-sentence at the token cap (writes a novel, runs out before a
  bounded 4–6-stop day).
- **Bonsai-8B Q1_0 (1.16 GB — the upgrade candidate): more grounded, but leaks.** Completes more of the day,
  but **names the country/city** (Mecca spam-bolds **Kaaba**/**Mecca**) and **every LINGUIST clue names the
  language** ("in German/Latin/Japanese") — the exact rail the prompt forbids and E2B obeys; plus **geography
  confabulation** ("St. Louis, MO" for the DC Basilica, Rock Creek Cemetery, *and* Lincoln's Cottage) and a
  near-every-noun bold-spam garble on the Mecca opener. Its *clues* are sometimes clean (Soltau ARCHITECT
  matched E2B).
- **Both are smaller than what we ship** (E2B int4 = 2.4 GB): 4B is <¼ the size, 8B ~½.

**The reframe (from the user's questions, and it changes how to read the above):** we fed a Qwen-based 1-bit
model **E2B's tuned prompts, untuned, single-shot, with no leak-pick**. E2B's best-of-3 + tiered content
gate + no-leak rails are behaviours drilled *into E2B specifically* over ~60 sessions; they don't transfer.
So the failures split into (1) **instruction-following** (leaks, naming the language — plausibly *tunable*)
and (2) **confabulation of wrong-for-place detail** (maybe a *1-bit ceiling*). We have **not** separated
these yet — this read tested E2B-tuned-prompt-following, which is real to know but ≠ raw capability.

Fairness caveats logged in `read.md`: E2B is best-of-3 @ temp 0.8; Bonsai was single-shot @ temp 0.5; prompts
are E2B-era (a real swap gets its own tuning pass). "param-class ≠ quality at 1-bit" showed up live — the
**8B did not beat the 4B**; the 4B (fewer params) had the best prose.

## The strategic frame (user) — bundling is the prize

The clear win the user identified: **the 4B @ 572 MB fits an install-time asset pack**, so shipping it
**bundles the model into the app** — no first-run fetch, no hosting/CDN, no download-wait/failure UX. That
removes a whole class of *deployment* problems E2B (int4, 2.4 GB, over the bundle line) carries — and E2B
*can't* be shrunk under the line (sub-int4 Gemma = gibberish, [[project-pilot-training-toolchain]]), so a
bundle-able model must be a 1-bit-trained one. **But the bundle win is only bankable if the bundled model is
good enough — and the 4B is currently the least reliable.** Hence the pivot.

## Decision — next session is a Bonsai-4B tuning pass (model investigation continues; features deferred)

**THE QUESTION for next session: is the 4B's confabulation/non-termination a fixable harness gap or a 1-bit
ceiling?** Answer it directly — **build a Bonsai-specific harness** porting our E2B lessons (real-menu-not-
invention, cap-the-input/termination, best-of-N + content-gate + leak-pick, no-leak rails, own-words/persona-
as-appetite) and re-read the tuned 4B vs E2B on the same 10 places. Host-side loop = fast (no rebuild/
emulator). Full plan: [`bonsai-4b-tuning-pass`](../../plans/bonsai-4b-tuning-pass.md).

**Session reorder (user):** the previously-queued **features session** (responsive-clue-on-miss + verify the
S68 builds + captured tuning) **moves to *after* the model-investigation sessions.** Reason: it is itself a
*tuning* session and is **model-dependent** — if the model changes underneath it, it substantively changes.
Settle the model first, then tune the features against it.

## Artifacts / housekeeping
- Host-side harness + outputs: `~/StudioProjects/quant-spike/` (`extract.py`, `run_read.py`, `out/read.md`,
  `out/prompts.json`, `out/results_*.json`). Models: `~/StudioProjects/models/` (3 Bonsai GGUFs + E2B/E4B).
- **Doc staleness to fix:** CLAUDE.md and `extreme-quant-model-spike.md` say "Gemma **3** E2B" in places, but
  the bench actually stages **Gemma 4 E2B** (`ModelStaging.kt` → `gemma-4-E2B-it.litertlm`, `MODEL_NAME =
  "Gemma 4 E2B IT"`). The on-device tier is Gemma 4 E2B int4.
- Sibling experiments left for later (see the plan): **E4B control** (diagnostic — is our harness E2B-overfit),
  **8B tuning** (fetch-not-bundle alt), **Ternary-4B** (needs the PrismML fork).
