### Session 14b — Opener armature: prescribed-vs-floor diagnostic (in progress)

**Question (from S14a close):** is the opener's fixed narrative armature — same stock beats every day — *prescribed by `GUESS_OPENER`* or a *model capability floor*? S14a flagged "armature = floor" but noted the beats map almost 1:1 onto the prompt's enumerations, so it was an over-claim until tested. This session tests it on the deterministic harness fixture (`TwoStageOpenerRunner` over `FixtureReplayFetcher(probe4MenuFixture)` — fixed menus, fixed seeds; only the system instruction varies). All runs Gemma 4 E2B, CPU+XNNPACK.

#### Framing-generator gate (V3) — DROPPED

Ran the throwaway `FramingGeneratorSpike` ×8 first (it gated V3/V4-meta). **All 8 seeds collapsed to one angle** — "centre the day on a single sensory detail, weave around it non-chronologically" — varying only in adjective. Textbook recursion, and the single attractor is sensory-moodboard framing (the mode we've spent sessions suppressing). **V3 + V4's meta-prompt leg are dead.** Reinforces #1: you can't ask a small model to self-generate structural variety; supply it externally. Output saved at `docs/test-results/session-14b-framing-generator-probe.txt`. (The working inversion — externally-supplied *forms* — is queued as **V5** in the handover, with Probe 2 / S9 as precedent.)

#### V0 baseline → V1 beat-strip — the hinge: **armature is MOSTLY PRESCRIBED, with one narrow floor**

Stock-beat tally over 16 cells (qualitative re-read per #24):

| beat | V0 | V1 | source |
|---|---|---|---|
| watched-stranger (present) | 16 | 15 | **genuine E2B floor** |
| reading-stranger (the activity) | 10 | 1 | prompt-crystallised (#16) |
| hold/touch/carry an object | 16 | 7 | substantially prescribed |
| sit-at-venue-and-order | 15 | 14 | menu-driven (planner) |
| "small ___" tic | 16 | 16 (46×) | persona-seeded |

The armature decomposes into **four sources, only one a model floor.** Stripping the enumerations dissolved the object-handling (halved) and the *reading* activity (10→1 — the strip removed the model's default answer to "what were they doing," not the stranger itself; #16 crystallisation of the activity). What persisted came from elsewhere: the **watched-stranger reflex** (15/16, zero prompting — the real, narrow floor), the **sit-and-order** beat (the two-stage planner keeps picking eateries off the OSM menu), and the **"small" tic** (seeded by "a small companion" / "voice is small"). V1 beat-strip is a net improvement (varied endings, reading reflex gone, coherence/length held) → **on-device-fixable, a Path-1/2 signal.** Files: `session-14b-v0-baseline-opener-two-stage.json`, `session-14b-v1-beatstrip-opener-two-stage.json`.

#### V2 + V2b — purpose-framing (#19 at opener level), settled

V2 bundled three changes vs V1 (purpose-framing paragraph + "small" de-seed + voice-line removal); V2b isolated the voice line by restoring it. Four-way tally (V0/V1/V2/V2b; V2b on the OnePlus, the rest on emulator — count deltas approximate per #23): watched-stranger 16/15/15/**15**, reading 10/1/3/1, hold 16/7/8/10, sit-order 15/14/12/14, "small" total 61/46/18/24, avg-words 191/197/209/212, answer-leaks —/5/7/6.

- **Watched-stranger = confirmed E2B floor** (15/16 in V1, V2, V2b, both hardware). The one genuinely model-limited beat; no prompt lever moves it.
- **Purpose-framing is the distinctiveness driver and survives the plain register** (V2b keeps Aperol Spritz / cacciucco / St. Mark's Basilica / terracotta roofs / Temple Mount / Lake Kawaguchi under the restored plain voice). **Keep it.**
- **Voice line ≈ neutral** — corrects the V2-only read: V2 (no voice) and V2b (voice) are the same length (~210), so the richer register came from *purpose-framing*, not from dropping the voice line.
- **"small" de-seed works** (61→~20s); **purpose-framing raises answer-leaks** (5→6-7/16, clustered in Fuji [menu venue literally "Fuji Museum"] + Venice; Jerusalem 0/4).

**Verdict: candidate product opener = V2b** (beat-strip + purpose-framing + small-deseed, plain voice). Remaining items are non-prompt: the watched-stranger floor (→ Path-2/3) and the answer-leak path (the known opener-leak, aggravated by purpose-framing — needs the writer-message/menu fix). V5 (form-rotation) still queued.

#### Infra: the emulator saga (reusable lesson)

Most of the session's wall-clock went to an emulator fight that produced a durable, evidence-backed conclusion (see [[project-emulator-litertlm-constraints]]):
- **The harness has run CPU+XNNPACK on every one of 34 recorded batches (Session 3 → now). GPU has never worked on the emulator** — `tryLoad(GPU)` always fell back to CPU. The only change this session: under memory pressure the GPU attempt started *segfaulting* a native worker thread (uncatchable) instead of falling back cleanly, crashing the process on launch. Fix: `GemmaEngine` now skips the GPU attempt entirely on emulators (real hardware keeps GPU-first).
- **The OOM-kills were swap starvation, not RAM size** — it ran fine historically on a *6GB* emulator and OOM'd on *8GB*, because the data partition had filled to ~94% and starved swap (E2B-on-CPU needs ~5.8GB resident and leans on swap). Built a fresh `Wend_E2B` AVD (16GB data partition, 8GB RAM) → 12GB free, no OOM.
- Two IDE run configs added (`.idea/runConfigurations/`): **Wend (Game)** → `WendActivity`, **Wend (Harness)** → `HarnessActivity` (both old configs used `default_activity`, which always resolved to the game since both are LAUNCHER).

#### The backend realisation (whole-investigation)

Surfaced this session while moving to a real device: **all 35+ batches ran CPU; GPU has never run.** Emulator GPU is impossible (no OpenCL); real-device GPU needs a manifest `<uses-native-library libOpenCL.so>` declaration we'd never added — adding it turned the OnePlus SIGSEGV into a clean CPU fallback, but GPU still doesn't fully init (next: writable `cacheDir`, OEM OpenCL-lock check, QNN/NPU). **No quality finding is affected** (output is backend-invariant), but **latency/Q5 is unmeasured** — that's now its own session: [`session-14b-gpu-acceleration`](../../handovers/session-14b-gpu-acceleration.md). Methodology lesson banked: validate the real-device accel path early; a silent CPU fallback hides for a week because output looks identical.

#### Status / next

V0/V1/V2/V2b done and read; **V2b is the candidate product opener.** Next session is **GPU-focused** (the handover above) — get real-device GPU running + first Q5 latency numbers. Then back to prompt work: **V5 (form-rotation)** and the **answer-leak fix** (writer-message/menu). Code state: manifest GPU libs added; `GUESS_OPENER` = V2b; CPU-on-emulator / GPU-first-on-device in `GemmaEngine`. Nothing committed yet.
