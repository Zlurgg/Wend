# The bigger local model — a branch candidate, NOT the next session

> **Written as S110's close as the S111 kickoff, then DEMOTED the same session** (user, S110): the
> Apple arm turned out to run on the Mac with no iPhone at all, which makes it both cheaper and more
> informative than this. Kept whole — the design below is good and nothing about it has expired.
> S111 is [`ios-foundation-models-arm`](ios-foundation-models-arm.md).

> **S110 built the platform arm and the device refused it** — `606-FEATURE_NOT_FOUND`, and the
> AICore Developer Preview moved the build without opening the gate. It also produced the number the
> roadmap had been arguing without: **a run costs 120 s on the phone, not 273 s.** Read:
> [`session-110`](../dev-logs/sessions/session-110-the-capability-check.md) ·
> [`device-gpu-cost`](../test-results/session-110/device-gpu-cost.md).

**Branch candidate 2 of the exploration branch** ([`session-roadmap`](session-roadmap.md)), **which closed at S128 without reaching this candidate** — the branch became the iOS build instead, so this is unstarted rather than superseded. The main
line — run store + backfill — stays **reserved**. This is **a bigger local model**, the honest control
for the ceiling, and it is still the right experiment *when a local-model question is next asked*.

---

## 0. The question, and why the models we already have answer it well

*"We've been running into the self-imposed glass ceiling of the quant model"* (user, S109). **Is the
ceiling PARAMETERS or QUANTISATION?** Nobody has separated them, and the two answers point at
completely different products.

Three GGUFs already sit in `~/StudioProjects/models/`, and they happen to form the right design:

| model | size | vs baseline |
|---|---|---|
| `Bonsai-4B-Q1_0` | 546 MB | **the baseline** — every scaffold S70–S79 was tuned on it |
| `Bonsai-8B-Q1_0` | 1.1 GB | **2× parameters**, same quant |
| `Ternary-Bonsai-4B-Q2_0` | 1.0 GB | **2× quant precision**, same parameters |

**Two single-axis moves off one baseline.** That is worth more than "try a bigger model": whichever
arm moves the clue quality tells you which wall you are actually against, and that is the breakpoint
map rather than a shopping decision.

## 1. STEP ZERO — does it load, and does it fit

**The device is clean** (wiped at S110 close), so this starts with a reinstall and a stage.

`BonsaiStaging.MODEL_FILE` and `BonsaiNarrator` are **hardcoded to the 4B**. First build task is a
model selector — a constructor parameter and a Dev-tools arm button per model, the shape
`SwitchableNarrator` already established at S110.

**Then the fit question, and it may end an arm before any batch:**

- The 4B on the Adreno 750 took **576 MiB of OpenCL KV cache + 301 MiB compute**, all 37 layers
  offloaded, and loaded in **14.9 s**. An 8B roughly doubles the weights *and* the KV cache.
- **Read the reported backend, do not infer it.** If the GPU cannot take all layers, llama.cpp will
  fall back — and a partial offload or a CPU fallback is a **silent 3× cost** that would read as
  "the bigger model is slower", which is the wrong conclusion from the right observation.
- Log `load_tensors: offloaded N/N layers` per model. **An arm that does not fully offload is a
  different experiment** and must be labelled as one.

## 2. The build the comparison needs — and S110 identified it but did not do it

**`runLadderBatch` draws FRESH RANDOM ANCHORS** (`GameSession.kt`, `anchorPicker.pick`). That is
deliberate for a ladder read — *the ladder is near-deterministic given a place, so matching buys no
signal* — **and it is wrong for a GENERATOR arm**, which changes the prose, where the ~20pp naming
noise floor at n=10 bites hardest.

⇒ **add a captured-anchor path to the ladder batch** so every model plays the *same* places. The
machinery exists: `captureAnchors` writes `ab-anchors.json` and `replayCapturedBatch` reads it, but
replay is the opener/feed A/B path and does not play a ladder.

**Without this the quality comparison is unreadable**, and no amount of batch size fixes it at the
sizes this bench can afford.

## 3. Hold the scaffolds CONSTANT on the first pass

Tempting to subtract, and wrong here. **S110's arm was a different model family; these are the same
family**, so the scaffolds are not obviously mis-fitted. Change one thing:

1. **Pass 1 — model only.** Identical prompts, identical rails, identical sampler, same anchors. This
   is the controlled read and the only one that answers *does size/precision move the clue*.
2. **Pass 2 — subtract, one rail at a time**, and only on an arm that pass 1 showed moving
   ([[feedback-removal-establishes-cause]]). Subtracting from an arm that did not move measures
   nothing.

**The sampler is locked** at `temp 0.5 / top_p 0.9 / top_k 20 / min_p 0` and stays locked — it is the
one thing S110's platform arm could not hold and this one can.

## 4. Where to run it, because the handset is not a bench device

**The handset is the user's personal daily-driver** (S110) and hit **`Thermal Status: 3` SEVERE**
after 22 minutes on the 4B. Three models × 10 games, at bigger-model speeds, is hours. **Do not spend
that on the phone.**

**Split the two reads by what each actually depends on:**

| read | where | why |
|---|---|---|
| **quality** | **emulator** | hardware-independent, unattended, and **92% of the corpus lives there** — including S109's ×10 ladder baseline |
| **cost** | **device, short** | s/run is hardware-bound; S110 measured the 4B at **120 s** median there |

⇒ the quality baseline is an **emulator** 4B run on the captured anchors (fresh, because matching
needs the same set), and each new model's cost is a **short** device run against 120 s — the S106 rule
that *the cost half ships on one well-exercised run and the benefit half does not*.

## 5. Pre-register the read BEFORE the first batch

S98/S101, and S110's own write-up is a fresh reminder that a claim written afterwards drifts toward
the outcome. Name the rows and the thresholds first. Candidates, from what the clue surface already
counts: recitation rate (~55–60%, flat across four batches and two feed changes), invented figures,
welds, strip residue, the S107 §2 list — **and the noise floor**: an arm must clear ~20pp at n=10 to
be a result rather than a draw.

**And say in advance what a NEGATIVE buys**, because it is the likelier outcome and it is still the
deliverable: *2× parameters does not move the clue* is a load-bearing sentence in a breakpoint map,
and it argues directly for the third candidate — **a different game shape** — over more model.

## 6. Carried — do NOT start here

1. **The case-B restriction is UNREAD.** Shipped S109, pre-registered at coverage 45–55% / mismatches
   0; the corpus and the S109 batch disagree at n=3. Wants a ladder batch — and **this session runs
   ladder batches**, so it may come free. Read it if so; do not build for it.
2. **`Rome/Vatican` is unplayable** — 14 pin refusals, `GAVE_UP`, a 0.49 km² established country. The
   most player-visible defect open, and nothing to do with models.
3. **The platform arm's carried items**, all blocked on hardware, all recorded in S110: the refusal
   row needs a proxy (no safety `FinishReason`), `BACKGROUND_USE_BLOCKED` + the battery quota make the
   run-store overnight argument **Bonsai-only**, and the settling-time retry was never actually run.
4. **53 rungs, 0 arrow-only** · **P18 can be a satellite image** · **P948 page banner unbuilt.**
5. **The clue surface** — S107's §2 list, still uncountered.

## 7. What S110 settled, so it is not re-opened

| | |
|---|---|
| **a run costs 120 s on device GPU** | ×10 ladder batch, Adreno 750, 2.92× the emulator; corroborated by S74's 2.87× |
| **the comparator is the previous SESSION's batch** | not the corpus median — S106's dead-architecture rule |
| **the platform model is unavailable on this handset** | `606`, three probes; enrolment moves AICore, not the device list |
| **a package-presence check is not a capability check** | only a runtime call answers, and it throws rather than returning a status |
| **print what has been verified, or say nothing is** | the arm label named a model it had not checked |
| **the record names itself off the narrator** | `modelName`/`modelPath`/`model_version` — a Nano game would have been recorded as Bonsai |
