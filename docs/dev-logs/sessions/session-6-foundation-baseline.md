### Session 6 — Foundation baseline batch (Phase 1 close)

**Headline:** Ran the foundation baseline batch on an ARM64 Pixel_8 emulator (~3.5 hours, CPU+XNNPACK, model loaded clean). Foundation works: the patched scorer caught a new mura loop that the 5-gram check missed again — exact case the patch was built for. **But the length bump introduced its own loop attractor**: 5× the catastrophic-loop rate at 150–300 vs Session 4's 80–150. Pattern N still picks past everything (0/16 loops, 0/16 out-of-band, 0/16 no-menu in Pat-3 winners), but the raw model is meaningfully worse at the longer length. **`imagined` conceit-leak at 8.3%** is the new hard floor — neither PostProcessor nor Picker can fully clean it. Foundation code, Python evaluator updated for the new combined `loop_detected`, results doc, dev log, and Session 7 handover written. **Phase 1 locked.**

---

#### Setup and what changed since Session 5

Session 5 closed with the foundation code written + 72 unit tests green, but **no baseline batch** — the batch needs on-device LLM execution. Session 6 was that. Key environment notes:

- **Emulator instead of Pixel.** The Pixel_8 AVD on Apple Silicon (arm64-v8a, 6GB RAM, API 37) was confirmed viable. GPU backend init failed on emulator (expected), CPU fallback worked cleanly via `GemmaEngine`'s built-in fallback (line 30-31). Software GL warning surfaced in emulator log — irrelevant to LLM inference, only affects UI rendering.
- **Wall-clock cost.** ~3.5 hours for 48 samples on emulator CPU vs Session 4's ~17 minutes on Pixel SD8 Gen 3 hardware. Roughly 12× slower. Acceptable for iteration; a real Pixel is preferable for any session running multiple batches.
- **The fixture capture was NOT implemented before the run.** The Session 6 handover added a pre-batch item (~30-45 min code work) to wire `MenuFetchSource` + `RecordingFetcher` so the baseline doubles as a menu fixture for Phase 2 probes. That code wasn't written this session — we ran the baseline as-is. Session 7 will retro-fit a partial fixture from this JSON (menu + coord + attempts, no raw OSM elements) since that's all the replay path actually needs.

#### Headline (full data in [results doc](../../test-results/session-5-batch-foundation-20260607-1614-results.md))

| Criterion | Session 4 raw 48 | Session 5 raw 48 | Session 5 Pat 3 |
|---|---|---|---|
| Loops (combined, incl. sub-token) | 1/48 (2.1%) | **5/48 (10.4%)** | 0/16 (0.0%) |
| Hard-banned (`imagined`) | 2/48* | 4/48 (8.3%) | 1/16 (6.2%) |
| Out-of-band | 11/48 (band 70–170) | 9/48 (band 130–320) | 0/16 |
| Menu grounding | 48/48 | 46/48 (95.8%) | 16/16 (100%) |
| Retry-on-thin-menu | — | 3/16 cells (19%) | n/a |

\* Session 4 didn't split hard/soft banned phrases; recounted here as hard-equivalent.

#### Three findings

**1. The foundation patch did its job.** A new mura loop fired at Kawaguchiko j2 (idx 20): the model started clean, then degenerated into `-mura-mura-mura...` × 1,243 reps in one whitespace-free run. **Scorer caught it cleanly** — `char_substring_max_repeat=1243`, `char_substring_max_repeat_token='mura'`. The 5-gram check still missed it (same failure mode as Session 4) but the new char-substring detector fired exactly as designed. Score one for the foundation patch.

The Python evaluator had to be updated too — it was reading `five_gram_loop_detected` directly, so it undercounted the combined rate (4/48 instead of 5/48). Patched in this session: reads `loop_detected` if present, falls back to `five_gram_loop_detected` for old batches. Backward-compatible.

**2. The length bump is a loop attractor.** This is the surprise. Same model, same anchors, same sampler — only the prompted length range changed (80–150 → 150–300). Raw catastrophic-loop rate went from 1/48 to 5/48. Three of the four 5-gram loops are runaway >2,900-word outputs — the model uses the bigger budget to fall into loop attractors that didn't have room to form at the shorter ask:

- idx 2 London: 3,721 words of `"I have I have I have..."`
- idx 21 Kawaguchiko: 3,805 words of `"as I watched as I watched..."`
- idx 29 Jerusalem: 2,909 words of `"This feeling *pressed* into my soul –"`

The longer the model is allowed to generate, the more chances it gets to repeat itself. **Pattern N rescues all of them** — every catastrophic loop is also massively out-of-band, so the picker rejects on two dimensions — but the raw rate is the honest measurement of what the unfiltered model produces.

**This is a real finding for the investigation.** It bears directly on Research Question #2 (refining cost, which axes matter). The **length axis trades off directly against reliability** at this model scale. Adding length to the budget is cheap on the prompt side; expensive on the failure-rate side. Worth tracking how this scales with model size — does Gemma 4B handle longer budgets without the same loop-attractor sensitivity? That's exactly what Probe 1 will measure.

**3. The hard-banned `imagined` rate is the new floor.** Gemma leaks the banned phrase `imagined` 4/48 times (8.3%) despite the explicit `"Pip really goes, never imagines"` system instruction. PostProcessor can't fix this — `imagined` mid-sentence isn't strippable without mangling prose. Picker correctly deselects against it, but Pat-3 still has 1/16 winners carrying `imagined` because in one cell all three candidates failed something worse than `imagined`.

**Critically: this is the hard reliability floor of the current setup.** Moving past it needs either a stronger prompt (Probe 4 — few-shot exemplars), a bigger model (Probe 1 — Gemma 4B), or a post-gen rewrite pass (adds latency + complexity). Worth tracking `imagined` rate as a top-line success metric for every subsequent probe.

#### What the foundation work doesn't fix (and now we know)

The Session 5 code work fixed a known scorer hole (mura), added the post-processor (intro strip + length trim), gave the picker upgrades (soft vs hard banned, cross-day staleness), and wired retry-on-thin-menu. **What it didn't and couldn't fix is what Gemma 1B actually emits.** Three things now visible at the raw layer:

- **`imagined`-leak**: model-side, prompt-resistant at 1B.
- **Length-induced loops**: model-side, sampler doesn't break them at temperature 0.8.
- **Drift into list-of-things at 200+ words**: model-side, the Diarist register collapses into enumeration when given budget.

These are exactly the things probes need to test against. The foundation is the instrument; the probes test what the instrument measures.

#### Notes on the four picked-sample postcards

Pulled one Pattern-3-pick per anchor for the results doc (verbatim there). Honest reads:

- **London (194 words)**: lists menu items competently — Cheshire Cheese, Fountain & Ink, post box, PizzaExpress, Oxo Tower — but **drifts into enumeration mode** by the back half. Confabulates "National Submarine War Memorial" (doesn't exist in Central London) and misattributes "London Pride" to a mural.
- **Kawaguchiko (213 words)**: cleaner narrative arc, anchors on the chapel from the menu. Markdown leakage in the opening (`**Mt Fuji – ...**`).
- **Jerusalem (193 words)**: quotes the Hebrew name `שער האשפות` verbatim from the menu. Chippy register (`"I'm still waiting! I'm waiting!"`). Mentions a "café" not in the menu.
- **Venice (175 words)**: cleanest of the four. Tight menu grounding on Osteria Ae Spezie, library, bench, tree, memorial.

All four start with `"Okay. Here's my postcard:"` / `"Okay! Here's my postcard:"`. Soft-banned in the picker; PostProcessor would strip on the way out. The picker did exactly what we built it to do — picked them despite the intro leak because they were otherwise clean.

#### Process notes

- **Naming bug.** `BatchRunner.kt:235` hardcodes `"session-4-batch-${...}"` as the batch_id prefix. Means this batch's in-JSON `batch_id` reads `session-4-batch-20260607-1614` even though we're past Session 4. The file was renamed to match the Session 5/6 convention post-pull. Session 7 should fix the hardcoded prefix or parameterise it.
- **Python evaluator was one foundation version behind.** Now reads combined `loop_detected` with backward-compat fallback. Single-line fix, but it changed the headline number from 4/48 to 5/48 raw loops — meaningful.
- **No menu fixture captured.** The retro-fit path (extracting from the existing batch JSON) is cheap; Session 7 does it. Means Probe 1 can use deterministic menus despite this session not implementing RecordingFetcher.

#### What's deferred to Session 7

- Retro-fit a `MenuFixture` from this batch JSON (`menu_lines`, `jittered_coord`, `overpass_query`, `overpass_attempts` are all there — `elements` and full `raw_body` aren't, but `FixtureReplayFetcher` doesn't need them).
- Implement `FixtureReplayFetcher` per the Session 6 handover design.
- Fix `BatchRunner.kt:235` batch_id prefix.
- **Probe 1: Gemma 3 1B → 4B model swap**, running on the replay source for byte-identical menus.
- Decide what to do about the length bump (keep 150–300, cap at 250, or roll back) once Probe 1 says whether 4B handles 150–300 cleanly.

#### Source pointers

- Batch JSON: `docs/test-results/session-5-batch-foundation-20260607-1614.json`
- Results doc: `docs/test-results/session-5-batch-foundation-20260607-1614-results.md`
- Python evaluator patch: `tools/pattern_n_eval.py` (one-line change, reads combined `loop_detected`)
- The mura sample: idx 20 in the batch JSON; opens clean, ends in 1,243 reps of `-mura-`
- The four picked samples for verbatim quoting: idx 6 (London j2), idx 13 (Kawaguchiko j0), idx 28 (Jerusalem j1), idx 39 (Venice j1)
