### Session 8 — Probe 1: Gemma 3 1B → Gemma 4 E2B

**Headline.** First Phase 2 measurement probe — like-for-install-tier model swap from Gemma 3 1B to Gemma 4 E2B, replayed against the Session 6 fixture so the only variable is the model. Both Session 6 hard reliability floors fall: **length-loops 5/48 → 0/48**, **`imagined` conceit-leak 4/48 → 0/48**. The reflex pool partially shifts (`surprisingly` chippy tic 11/16 → 0/16; `old/weathered` 12/16 → 9/16) but doesn't break — `air/atmosphere` *grew* from 9/16 → 12/16, model still has lexical attractors at this scale. **Model scale alone within the small-model regime does not fix the pool — it relocates it.** Wall-clock far better than expected (~14 min for 48 samples on emulator vs the handover's 4.5–5 hr estimate; the 1B baseline emulator timing remains unexplained).

**Why this session is the inflection point of the investigation.** Sessions 5–7 were instrument-building. Probe 1 is the first time the investigation produces *comparative* data on the Q1 question ("can a fully-offline on-device AI produce reliable narrative results?"). At 1B the answer was *yes, with significant caveats* (Pattern N rescuing a non-trivial raw failure rate). At E2B the answer crystallises into something cleaner — the same prompt, same menus, same scorer all give a meaningfully more honest "yes" before Pattern N even runs. Three of the five Probe-1 questions land as clear wins; one as a partial; one as a wall-clock surprise.

---

#### Setup (~30 min)

Six small bits, all wired clean:

1. **Code edits:**
   - `BatchRunner.kt`: added `modelName: String = "Gemma 3 1B IT"` constructor arg so probe JSON labels the active model (the runner doesn't actually load the model — `HarnessActivity` does — but the JSON is what the analysis tools read).
   - `Prompts.kt`: added `PROMPT_STRATEGY_GEMMA4_E2B = "gemma4-e2b-temp08-150-300"`.
   - `HarnessActivity.kt`: flipped `MODEL_PATH` to E2B, added `MODEL_NAME` const, added `probe1BatchRunner` wired with `FixtureReplayFetcher`, `batchIdPrefix = "session-8-batch-probe-1-gemma-4-e2b"`, full SESSION4 matrix.
   - `HarnessScreen.kt`: fourth button "Run Probe 1 (48, fixture)" below the verify button, same pattern as the existing buttons.
2. **78/78 unit tests still green.** No test changes needed; the `modelName` plumbing is exercised by every existing BatchRunnerTest path.
3. **Model push:** Gemma 4 E2B `.litertlm` (2.6 GB, generic CPU build) pushed to both `/data/local/tmp/llm/` on the emulator (5s loopback) and the OnePlus 12 (65s USB-3). Gemma 3 1B kept in place for cross-comparison runs later.

The "engine loads OK on emulator" sanity check was meaningful — LiteRT-LM 0.12.0 is supposed to handle Gemma 4's PLE (Per-Layer Embeddings) architecture, but the [on-device AI notes](../../notes/on-device-ai-notes.md) hadn't been verified against an E2B model yet. Log line `Creating Gemma4DataProcessor` followed by clean inference confirms the framework wired without code changes.

#### Run (~14 min wall-clock — surprise)

Tapped "Run Probe 1 (48, fixture)" on the Pixel_8 emulator. The harness header counted up `Batch: X/48` and the run finished in ~14 min instead of the predicted 4.5–5 hr.

Per-sample inference times from logcat:

| Sample | Time |
|---|---|
| 1 (warmup) | 9.1 s |
| 2–6 | 4.4 – 6.5 s |
| Steady-state avg | **~5.4 s/sample** |

For ~180-word postcards, that's ~33 words/sec ≈ ~45 tokens/s on emulator CPU. The handover's 4.5–5 hr estimate came from (Session 6's 3.5 hr × ~1.3× E2B-per-token slowdown). The Session 6 number is suspect — 3.5 hr / 48 samples ≈ 4.4 min/sample is much slower than the per-token rates a 1B model should produce. The investigation hasn't unpacked this delta cleanly. Hypotheses:

- LiteRT-LM version delta (Session 6's framework version may have been slower).
- Session 6's 3.5h includes set-up / pause time the dev log absorbed into "wall-clock" generously.
- Emulator host differences (arm64 native vs x86 translation; emulator throughput is very sensitive to this).

A targeted Gemma 3 1B re-run on this machine would resolve it. **Deferred** — the answer is "E2B is fast enough on emulator, daily-postcard latency budget is comfortable," which is what Probe 1's Q4 asked. The number for the investigation's writeup is the steady-state ~5–6 s/sample on emulator.

#### Findings — Q-by-Q

**Q1 (loops): FIXED.** Session 6 baseline: 5/48 raw catastrophic loops (10.4%) — four of them >2,900-word runaways (`"I have I have I have..."` × 2,735; `mura` × 1,243; etc.). Probe 1: **0/48.** The combined scorer (5-gram + char-substring) reports `loop_detected=false` for all 48 samples. Manual scan of the raw outputs confirms no near-miss loops. The "length bump is a loop attractor at 1B" Session-6 finding stands; **at E2B-class scale, the same 150–300 word budget is comfortably handled.**

**Q2 (`imagined`): FIXED.** Baseline: 4/48 raw (8.3%); Pattern 3: 1/16 in winners. Probe 1: **0/48 raw, 0/16 in winners.** The system instruction's `"Pip really goes — never imagined"` rule is honored across all 48 samples. Session 6 called this the "new hard reliability floor" — at E2B the floor vanishes. This is the second hard-floor break of the session.

**Q3 (reflex pool): PARTIALLY FIXED, NOT BROKEN.** The most interesting Probe 1 finding:

| Category | Baseline (1B) | E2B | Delta |
|---|---|---|---|
| `surprisingly` (chippy) | 11/16, 14 mentions | **0/16, 0** | **-11 picks** — entirely killed |
| `amazing/incredibly` (chippy) | (Session 6 ~14 mentions) | 0/16, 0 | killed |
| `old/weathered` | 12/16, 53 mentions | 9/16, 21 mentions | -3 picks, -32 mentions |
| `metal/stone` | 8/16, 13 mentions | 8/16, 10 mentions | unchanged |
| `quiet/calm` | 9/16, 18 mentions | 9/16, 16 mentions | unchanged |
| `sensory/scent` | 9/16, 11 mentions | 9/16, 10 mentions | unchanged |
| **`air/atmosphere`** | **9/16, 9 mentions** | **12/16, 12 mentions** | **+3 picks — grew** |
| Closing reflex (`"I am tired now…"`) | (not measured) | ~12/16 | new attractor |

The chippy register is essentially gone — `surprisingly` / `amazing` / `incredibly` all drop to zero. But `air/atmosphere` *grew*: more than 3/4 of E2B postcards reference the air or atmosphere of the place. The `old/weathered` register persists at 56% of postcards. A new closing reflex ("I am tired now, but it was a good day") appears in ~75% of picks.

**This confirms and extends [`project-1b-reflex-pool`](../../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md).** The memory predicted that at 1B, constant prompt + sampler-only variance produces a constant lexical pool. Probe 1 closes lever 3 (model scale within small-model regime): **growing the model doesn't break the pool, it shifts it.** The chippy vocabulary moves out; the atmospheric vocabulary moves in. The pool's existence is structural — *any* constant prompt at small-model scale crystallises into one register. Levers 1 (input-side rotation) and 2 (persona-as-domains) become the active hypotheses for Session 9.

**Q4 (wall-clock): COMFORTABLE.** ~5–6 s/sample on emulator. Real-device cadence will be faster (handover's OnePlus 12 / SD 8 Gen 3 estimate is ~45 min for the same 48; per-sample that's still ~1 s on real hardware). The v1 spec's "Pip is out exploring (~10–20s)" UX target is met with headroom even on emulator-equivalent devices.

**Q5 (voice register, qualitative): IMPROVED.** Side-by-side reading of Session 6 vs Probe 1 picks (same anchors, same menus):

- **Multi-paragraph structure appears.** Most E2B picks break their day into 2–4 paragraphs (morning / afternoon / evening). 1B picks were monolithic blocks. The most visible qualitative shift.
- **Enumeration-drift is muted.** "I did X. Then I did Y. And then I did Z." gives way to actual scene transitions ("After lunch, I walked towards the river…"). Still drifts toward listing when menus have 10 items and prompts ask for 300 words, but the failure mode is meaningfully reduced.
- **Less chippy.** Cleared by the reflex-pool numbers above — register is now matter-of-fact instead of breathless.
- **Confabulation persists at the same scale.** London/j4: Pip "ordered the salmon and the pasta" at Sketch when the menu just says `"restaurant, Sketch"`. London/j3 still has "National Submarine War Memorial." Model-class-bounded; E2B doesn't fix confabulation, same as 4B was unlikely to.

The qualitative read matches the headline: same prompt, same menus, recognisably the same prompt-response shape, executed at a higher quality floor. The investigation's writeup will draw heavily on this side-by-side.

#### Infrastructure flags surfaced during the run

Two cleanup items for Session 9 (not measurement-affecting, but worth flagging while in context):

1. **`BenchmarkInfo` unavailable on E2B.** Logcat repeats `Failed to get benchmark info: INTERNAL: Benchmark is not enabled. Please make sure the BenchmarkParams is set in the EngineSettings.` per sample. Result: every sample in the JSON has `tokens_per_sec: null`. Wall-clock from `durationMs` still works for the analysis, but tok/s isn't populated. Fix: plumb `BenchmarkParams` into `EngineSettings` in `GemmaEngine.kt`. ~15 min.
2. **Fixture replay still incurs the 30s Overpass cooldown.** `BatchRunner.kt` runs `delay(OVERPASS_COOLDOWN_MS)` unconditionally between cells, even when the fetcher is `FixtureReplayFetcher` and no network call was made. 15 cell transitions × 30s = 7.5 min wasted per probe — half of Probe 1's total runtime. Fix: thread `requiresCooldown: Boolean` (or equivalent) into the `MenuFetchSource` interface. ~10 min.

#### What this probe locks for the investigation

1. **Q1 strengthens.** "Reliable narrative results possible on-device" goes from *yes-with-caveats* (1B + Pattern N) to *yes-with-headroom* (E2B + Pattern N) for the postcard class of work. The reliability instrument has a clean answer when given a clean model.
2. **Q4 partially answered.** The 1B → E2B model-axis breakpoint is *not* a cliff for this class of work — E2B is **strictly better** on reliability metrics, with no measurable downside other than install size (2.59 GB vs 557 MB). The bigger-still breakpoint (E4B and beyond) remains open but Probe 1 reduces its urgency.
3. **Q5 (hardware floor) untouched** — Probe 1 was a model-axis probe. Probe 2 (hardware floor) is still open.
4. **Reflex pool finding is now a Q2 substrate.** "How much refining does it take?" — for the lexical reflex pool, the answer is *not model scale within the small-model regime*. Lever 1 (input-side rotation) and lever 2 (persona-as-domains) are the next attempts.
5. **Install-tier becomes the dominant shipping constraint.** At 2.59 GB on disk, E2B forces Play Asset Delivery / dynamic delivery (Wend's v1 spec already plans this — see `docs/specs/wend-v1.md`). The methodology writeup gains a real number for the "breakpoint between off-the-shelf 1B and off-the-shelf 2B" decision.

#### Process notes

- **The wall-clock surprise was useful.** A 20× over-estimate by the handover led to a conversation mid-run about why — which surfaced that the Session 6 baseline's emulator wall-clock is suspect, that the fixture-replay path is paying for cooldowns it doesn't use, and that the `BenchmarkInfo` API has a config gap. Three cleanup items, none on the critical path, all worth knowing about.
- **The fixture-replay infrastructure paid off immediately.** Probe 1's 16 picks compare directly against Session 6's 16 picks — same anchors, same menus, same jittered coords. Three of the five Q-table rows are crisp numeric deltas instead of "vibes differ" notes. The Session 7 half-day was load-bearing for this probe.
- **The build → install → screenshot → tap → screenshot loop worked well.** The screencap-driven feedback loop (especially the mid-run check at sample 6/48) caught the wall-clock surprise quickly and let me revise the ETA in front of the user. Worth keeping as a pattern for probe-day sessions.

#### Source pointers

- Modified code: `BatchRunner.kt` (modelName arg), `Prompts.kt` (gemma4-e2b strategy), `HarnessActivity.kt` (probe1BatchRunner + MODEL_PATH flip), `HarnessScreen.kt` (probe button).
- Batch JSON: `docs/test-results/session-8-batch-probe-1-gemma-4-e2b-20260608-1437.json`
- Results doc: `docs/test-results/session-8-batch-probe-1-gemma-4-e2b-20260608-1437-results.md`
- Postcards: `docs/test-results/session-8-batch-probe-1-gemma-4-e2b-20260608-1437-postcards.md`
- Pattern-N output: `docs/test-results/session-8-batch-probe-1-gemma-4-e2b-20260608-1437-pattern-n.txt`
- Reflex-pool output: `docs/test-results/session-8-batch-probe-1-gemma-4-e2b-20260608-1437-reflex.txt`
- Session 9 handover: `docs/handovers/session-9-prompt-axis-rotation.md`
