# Extreme-quant model spike — can a 1-bit/ternary model break the E2B floor *and/or* let us bundle?

> **Written S67-side (2026-07-27), a planning doc — no code ([[feedback-session-separation]]).** Triggered
> by *Bonsai 27B* (PrismML, 2026-07-14): a family of 1-bit (Q1_0) / ternary (Q2_0) post-training quants of
> Qwen3.6, shipped as mainline-llama.cpp GGUFs. The research pass this session (web, un-workflowed) turned
> up two concrete moves against our two live constraints — the **E2B armature floor** and the
> **fetch-at-first-run** deployment. This plan scopes the session that tests whether either is real *for our
> prose*. It inherits the methodology, not a decision: the gate is a **human read of Pip's openers/clues**,
> because every published number is benchmark-retention and **none measures narrative-prose fitness.**
>
> Read alongside: [`track-b-clean-build.md`](track-b-clean-build.md) (the `PlaceNarrator` seam this would
> plug a new adapter into) and the research this seeds from (S67 conversation; sizes verified from the
> `prism-ml` HF repos).
>
> **Verify at session start ([[feedback-verify-current-standards]]).** Everything below is dated 2026-07 —
> the Bonsai sizes, the Play asset-pack thresholds, and the runtime options (llama.cpp / Cactus /
> RunAnywhere-on-Hexagon) all move fast. Re-check them live before committing to any Phase 2/3 numbers, and
> state what changed vs this doc. Treat the table and thresholds as a starting hypothesis, not settled fact.

## Why this session exists — the two options, stated plainly

Our current on-device tier is **Gemma 3 E2B int4 (~1 GB) on LiteRT-LM, fetched at first run**. Two things
landed in mid-2026 that bear on the two things we most want (more capability; skip the runtime fetch):

- **Gemma 4 + QAT** — a newer base in our *exact* tier + runtime. The cheap capacity control (see Arm 0).
- **Bonsai extreme-quant GGUFs** — sub-4-bit quants that make a *bigger param-class* model *smaller*.

The Bonsai sizes (verified, `prism-ml` HF):

| Model | Quant | Size | Serves which goal |
|---|---|---|---|
| Bonsai **4B** | 1-bit Q1_0 | **572 MB** | **Option B — bundle it** (½ our current download, 4B-class, clears the 1 GB install-time pack) |
| Bonsai **8B** | 1-bit Q1_0 | **1.16 GB** | **Option A — upgrade at ~our weight** (8B-class params, ≈ E2B footprint; just over the bundle line → fetched) |
| Ternary Bonsai **4B** | Q2_0 (1.58-bit) | 1.07 GB | Option A alt — 4B-class, higher quality-per-bit than 1-bit |
| Ternary Bonsai **8B** | Q2_0 | 2.18 GB | too big to bundle; only if 8B ternary prose is worth a bigger fetch |

**Play thresholds that define "bundle it" ([Play Console Help](https://support.google.com/googleplay/android-developer/answer/9859372)):** raw APK ≤ 200 MB (nothing fits); **install-time asset packs ≤ 1 GB combined** (= shipped with the install, present at launch, no runtime fetch); on-demand/fast-follow 512 MB/pack; 4 GB device total. So **Option B = get a useful model under ~1 GB as an install-time asset pack.** Bonsai 4B Q1_0 @ 572 MB is the one candidate that clears it *and* out-classes our current 2B.

### The two options this session tests
- **Option A — upgrade at similar download weight.** Keep fetch-at-first-run, swap E2B (~1 GB, 2B-class) for **Bonsai 8B Q1_0 (1.16 GB, 8B-class)** or **Ternary 4B (1.07 GB)**. Question: does the bigger param-class *read* better — enough to break the FORAGER-stapling / ARCHITECT-grey-stone floor?
- **Option B — ship bundled.** Swap for **Bonsai 4B Q1_0 (572 MB)**, delivered as an install-time asset pack → **no first-run fetch at all.** Question: is 1-bit 4B prose *good enough to ship*?

## The load-bearing risk (do not skip) — param-class ≠ quality, and prose is unmeasured

"Bonsai 8B" at 1-bit is **not** an 8B-quality model. Published retention is ~90% of *benchmark* (27B: 76.11
vs 85.07), and the field caveat is explicit: **below 2 bits "the model learns fundamentally different
representations."** Q1_0 (1-bit) is the lossiest; Q2_0 (ternary) is "effectively lossless *for ternary
weights*" but the model was still squeezed to ternary. Our floor is **prose-shaped** (confabulation,
stapling, voice collapse) — exactly what no benchmark touches ([[feedback-good-clue-not-no-defects]],
[[feedback-judge-content-not-shape]]). **The read is the verdict.** Treat every size/benchmark number as
"worth testing," never "will write better."

## Plan — cheapest-gate-first, stop the moment prose collapses

### Arm 0 (control, no runtime swap) — Gemma 4 E4B int4 on the *existing* stack
Before crediting any gain to *Bonsai specifically*, get the capacity control: **Gemma 4 E4B int4 (3.66 GB,
LiteRT-LM)** through the current bench. Same runtime, same seam, zero integration risk — it answers "does
*more capacity of any kind* move the floor?" If E4B doesn't move it, capacity isn't our lever and the whole
Bonsai path is moot. (E4B is too big to bundle — it's a control, not an Option.)

### Phase 1 — host-side prose gate (the cheap kill-switch; do this first)
llama.cpp on the Mac (Metal), no Android plumbing. For each candidate GGUF — **Bonsai 4B Q1_0**, **Bonsai
8B Q1_0**, **Ternary 4B Q2_0** — feed the **real opener + clue prompts** (pull the exact strings the bench
uses; reuse the S66 **`ab-anchors.json`** 10-place set so it's place-matched) and **read the output as a
human** against baseline captures from **Gemma 3 E2B** (and Arm 0's E4B).
- **Gate:** if a candidate confabulates, garbles, loops, or loses voice on the opener/clue prompts → that
  option is **dead**; do not carry it to Android.
- Judge per [[feedback-good-clue-not-no-defects]] (full comparative read, not a defect scan) and
  [[feedback-judge-content-not-shape]] (content coherence, host-side, before device).
- Deliverable: a captured A/B table (place × model → opener/clue), verbatim, in the session log.

### Phase 2 — device feasibility (only for survivors of Phase 1)
Stand up llama.cpp on **Android / SD8 Gen 3** (Vulkan GPU path; CPU fallback). Measure **tok/s + active
RAM** for the surviving candidate(s); confirm it runs on-device at usable latency. Resolve the runtime
question here (see Open decisions).

### Phase 3 — bundle mechanics (only if Option B's 572 MB survives Phases 1–2)
Prototype **Play Asset Delivery install-time asset pack** carrying `Bonsai-4B-Q1_0.gguf` (572 MB); confirm
it ships with the install and loads at launch with **no runtime fetch**. This is the whole point of Option
B — verify it end-to-end, don't assume it.

### Decision
Per option, go/no-go from the **read + the device numbers**:
- **A:** does Bonsai 8B / Ternary 4B read *meaningfully better* than E2B at ≈ the same download? (And better than Arm 0's E4B, which needs no runtime swap — if E4B matches it, prefer E4B.)
- **B:** is Bonsai 4B Q1_0 prose *good enough to ship bundled*, trading fetch-friction for 1-bit quality?

## Open decisions to resolve in-session
1. **Android runtime for the GGUFs** — mainline **llama.cpp** (JNI, most control) vs **Cactus** (one API, Gemma/Qwen/LFM2, sub-120 ms TTFT) vs **RunAnywhere** SDK (ships Bonsai on Hexagon v75 today — our chip). Pick per plumbing cost vs NPU speed. *Decide only after Phase 1 says a candidate is worth device work.*
2. **1-bit vs ternary bias for Option A** — Q1_0 8B (1.16 GB) is lossier but bigger-class; Q2_0 4B (1.07 GB) is higher-fidelity but smaller-class. The read decides; don't pre-judge.
3. **Seam impact** — this is a new **`PlaceNarrator` adapter** (a llama.cpp/Bonsai narrator) behind the Track-B seam; host-side Phase 1 sidesteps the app entirely, so we don't touch the seam until a candidate earns it. De-risks a **Track-B model choice** either way.
4. **Native BitNet 2B (~400 MB) as an Option-B alt?** — trained-ternary (not post-hoc squeezed) may hold prose better at a bundleable size, but only 2B-class. Add to Phase 1 only if a ready llama.cpp build exists.

## What this de-risks for Track-B
Either result is a Track-B input, not a bench change. A win → a concrete non-LiteRT narrator adapter + a
bundle-vs-fetch decision backed by a prose read. A loss → we've *measured* that sub-2-bit doesn't hold our
prose, and stay on Gemma-4-QAT/LiteRT with eyes open. The `PlaceNarrator` seam is exactly what makes
"try a different model" a bounded experiment rather than a rewrite.

**The strategic upside this could unlock (a Track-B architecture fork worth naming).** llama.cpp/GGUF is
**cross-platform**, so a Bonsai/llama.cpp `PlaceNarrator` adapter could serve **both Android and iOS from one
adapter** — potentially collapsing the planned **LiteRT (Android) + PCC (iOS)** split into a *single* narrator
with no per-platform model story. That's a bigger prize than either Option A or B alone. Weigh it against PCC
being the **free, higher-quality, verified-private** iOS tier ([[project-afm-gate-criterion]]) — a shared
on-device llama.cpp narrator trades that cloud quality for one codepath and true on-device privacy on both
platforms. Not an automatic win, but a real fork this spike is the first evidence for; carry it into the
planning session regardless of the A/B outcome.
