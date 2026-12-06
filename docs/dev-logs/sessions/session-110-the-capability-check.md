# S110 — the capability check

**2026-09-03.** The first BRANCH session. Step zero said the platform arm was buildable, so it was
built — and then the arm's own first runtime call said the thing three `adb` commands could not:
**the feature is not on this device.** Along the way the session produced the number the roadmap has
been arguing without: **what a run actually costs on a phone.**

**526 tests**, unchanged — no new tests, and deliberately: the session's verification was on-device
and the one thing that could have been unit-tested (a narrator against an absent platform model) is
the thing that cannot be faked. One ×10 ladder batch, three probe runs, one enrolment.

---

## 1. THE RESULT: a run costs 120 s on the phone, not 273 s

The corpus had **no device-GPU cost-per-run figure at all** (S109), and the run-store/backfill
arithmetic rested on one that was emulator-CPU. Same instrument both sides — the ×10 **LADDER**
batch, the only control that exercises anything below the opener.

| | S110 device GPU | S109 emulator CPU |
|---|---|---|
| device | OnePlus CPH2581 / Adreno 750 | `sdk_gphone16k_arm64` |
| **median** | **120 s** | **350 s** |
| mean | 133 s | 448 s |
| min–max | 83 – 255 s | 216 – 1426 s |

**2.92× median speedup**; 22.3 minutes for ten played games.

**The comparator is S109's batch, not the corpus.** The figure in circulation was **273 s**, a median
over 75 games spanning many sessions — and S106's rule says why that is the wrong baseline: *a
corpus-wide count can describe a dead architecture*. S109's own ladder batch, same code, is **350 s**.
⇒ **the backfill argument was conservative in two directions at once** — slowest hardware we own,
*and* a corpus median below what the current architecture runs at.

**Two independent corroborations.** S74 measured the Adreno tier at 15.14 tok/s against 5.27 on CPU —
**2.87×**, by a different instrument three sessions earlier, agreeing to within 2%. And the tail
collapses: emulator max 1426 s (Rome/Vatican, 14 pin refusals) against device max 255 s.

**The thermal caveat, measured not assumed.** The handset is the **user's personal daily-driver**
(user, S110), and it reached **`Thermal Status: 3` — SEVERE** by the end. It did not cost throughput
*over this batch*: first-five median 116 s against last-five 124 s, a **1.07× drift**, and game 9
(100 s) beat game 1 (110 s). ⇒ **the figure is sound for a ~20-minute run and is not licensed beyond
one.** A sustained overnight backfill — the thing the run store would actually depend on — is a
different measurement.

Detail: [`device-gpu-cost`](../../test-results/session-110/device-gpu-cost.md).

## 2. THE METHOD FINDING: a package-presence check is not a capability check

The kickoff's step zero was a two-way fork — **present** ⇒ build the arm, **absent** ⇒ different
hardware. **This handset is in a third state neither branch covers.** It has:

- `com.google.android.aicore` installed, enabled, and updated
- the SoC-specific system feature **`com.google.android.feature.AICORE_QC_SM8650`**
- `com.google.android.apps.aicore.service.BIND_SERVICE` at `prot=normal`
- a locked bootloader, and an AICore process that starts, binds and answers

…and it **cannot run the Prompt API**. Every check step zero performed passed. None was a capability
check. The only thing that answers *can this device host the arm* is a **runtime call**, and on this
device that call **throws**:

```
[ErrorCode 606] AICore failed with error type 3-PREPARATION_ERROR
and error code 606-FEATURE_NOT_FOUND: Feature 636 is not available.
```

**The documented four-state `FeatureStatus` has no value for "present but not provisioned"**, so the
fifth state arrives as a `GenAiException`. Code trusting the enum reports a crash where the answer is.

⇒ the S104 lesson in a new place: three `adb` commands and a docs page produced a confident wrong
answer that one runtime call overturned in a second.

**Two corrections to S109's read, both from the device:** the SoC is **Qualcomm SM8650 (Snapdragon 8
Gen 3)**, not the MediaTek part that read guessed; and the **bootloader is locked**, so ML Kit's
unlocked-bootloader exclusion never applied.

## 3. The AICore Developer Preview moved the gate without opening it

Enrolment is free and it **demonstrably took** — the version string is the proof:

```
before:  0.release.qc.prod_aicore_20260723.00_RC11...           (vc 494422)
after:   0.thirdpartyexperimental.qc.ffdf_aicore_20260820...    (vc 513248)
```

**And the feature is still absent.** Three probes, all `606`. The AICore app's own model picker was
empty throughout.

⇒ **enrolment updates AICore; it does not add a device to the supported list.** `OnePlus CPH2581` is
not on it — Pixel 9/10/11, Galaxy S25/S26, Honor Magic, **OPPO Find X8/X9/N5 and Reno 14/15**, POCO
F7/F8. OPPO is on it and OnePlus is not, which is a per-device list behaving like one.

⚠ **And a correction against my own write-up.** I recorded the retry as *"at +40 min, fully settled"*.
The file timestamps say **+2.0, +6.2 and +6.6 minutes**. I asserted a settling interval the evidence
does not contain; the artefacts caught it. **A retry after genuine settling time was never run**, so
*the preview build does not provision this device* is the likely reading, not a measured one — cheap
to re-open, and the cleanup forecloses nothing.

## 4. A DEFECT IN THE HARNESS, found by the user reading it aloud

The Dev-tools **arm** button printed `nanoNarrator.modelName` — a **hardcoded constant**, set at
construction, checking nothing. Tapped on a handset whose probe had *already* returned
FEATURE_NOT_FOUND, it printed a confident model name and was read as **confirmation the model
existed**. It would have printed identically on a device with no AICore at all.

**This is the S105 class — a defect that pushes toward the expected answer** — and it was in the
instrument, on the session the instrument was built, agreeing with the outcome we wanted.

Fixed by making the arms deliberately **asymmetric**: Bonsai may name itself because `backend` is set
by a load that actually happened and reads `none` until it does; the platform arm prints
**UNVERIFIED** unless `modelVersion` is non-null, which only a successful probe can set.

## 5. What the artifact said that the documentation did not

`NanoNarrator` compiled against **`com.google.mlkit:genai-prompt:1.0.0-beta2`**, and compiling is what
found these — the published docs describe a **newer** artifact.

1. **There is NO system-instruction channel in beta2.** `SystemInstruction` is documented and absent;
   the builder takes one `TextPart`. **S109's read recorded the opposite** — *"`CLUE_SYSTEM_V1` has
   somewhere to go"* — from that newer page. The system prompt would have to be **concatenated**,
   where Bonsai gets a real system role through llama.cpp's chat template: a **structural** difference
   between the arms, invisible until compiled. `PromptPrefix` is the candidate fix and would also
   cache the prefix, where Bonsai spends 82–88% of wall clock.
2. **`enableThinking` does not exist in beta2** either.
3. **`FinishReason` is STOP / MAX_TOKENS / OTHER — no safety value.** A guardrail refusal is
   therefore **not directly observable**; S109's pre-registered refusal row needs a proxy, not a field.
4. **`ErrorCode` carries `BACKGROUND_USE_BLOCKED` and `PER_APP_BATTERY_USE_QUOTA_EXCEEDED`.** The run
   store rests on *"a phone does it overnight on charge without noticing"* — background generation on
   a battery budget, for which the platform API has **explicit refusals**. ⇒ **the backfill argument
   is Bonsai-only** until someone measures whether AICore will do overnight work at all.
5. **The sampler cannot be matched.** No `top_p`, no `min_p`, against a Bonsai sampler locked at
   `temp 0.5 / top_p 0.9 / top_k 20 / min_p 0` that every scaffold S70–S79 was tuned at.
6. **minSdk 24 → 26**, forced by the library. AGP's escape hatch is `tools:overrideLibrary`, which its
   own message says *"may lead to runtime failures"* — a silent failure, declined.

## 6. What was built, and why none of it is wasted

| | |
|---|---|
| `NanoNarrator` | the second `PlaceNarrator`; records `Unsupported` as a **result**, not a throw |
| `SwitchableNarrator` | both generators through the **same** ladder button — the control an arm comparison needs, where two build variants would differ by everything |
| `NanoProbe` | the pre-registered readiness + seed read, writing JSON |
| `ModelInfo.model_version` | **and the record now names itself off the narrator** |

**That last one was a live mislabelling bug, not tidying.** `modelName`/`modelPath` were a constant
and a constructor parameter on `GameSession`, so a Nano game would have been recorded as
**"Bonsai 4B Q1_0"** — the arm silently wrong in the one field a reader would trust to tell them
apart. They come off `narrator` now.

## 7. Housekeeping

The handset was **wiped of dev state** at the user's request: app uninstalled, the 572 MB GGUF and all
caches gone with it, `/data/local/tmp/llm` removed, records and probe JSON pulled to the host first.
**Still on the phone:** USB debugging, the `thirdpartyexperimental` AICore build, and the
`aicore-experimental` group / Play testing-programme membership. **The AICore enrolment STAYS** (user,
S110) — it is a low-risk state and undoing it buys nothing.

⚠ **But it means the handset is no longer a default device, and that is a constraint on any FUTURE
read, not a risk to the phone.** Enrolment is ongoing: this device now receives **preview** AICore
builds rather than production ones. So a later re-probe runs against a generator that can move
underneath it — **the S109 unpinnable-model problem, now true of the test bench itself**. If a future
session gets a different answer here, it cannot distinguish *the supported-device list changed* from
*the preview build changed* without recording the AICore versionName alongside the result. At S110
close that string is:

```
0.thirdpartyexperimental.qc.ffdf_aicore_20260820.00_RC09.974378940   (vc 513248)
```
