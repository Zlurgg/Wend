# S110 — the platform-model arm. Step zero ran, and AICore is PRESENT.

**Step zero decided the session** ([`session-110-kickoff`](session-110-kickoff.md) §0): the OnePlus is
connected, `com.google.android.aicore` is installed and enabled, and the device declares the AICore
**system feature for its exact SoC**. This session is **§1 — build the platform-model arm.**

Everything already known about the API is in
[`platform-model/read`](../../test-results/session-109/platform-model/read.md); it is not re-derived here.
This file records **what the device said**, **what that corrects**, and **the build order**.

---

## 0. Step zero, as run — the record

```sh
adb devices -l
adb shell pm list packages | grep -iE 'aicore'
adb shell dumpsys package com.google.android.aicore | head -20
```

| | |
|---|---|
| device | `1c4ce27` · OnePlus **CPH2581** · `OP595DL1` · Android **16** / SDK **36** |
| AICore package | `com.google.android.aicore` **present**, and not in the disabled list |
| AICore version | `0.release.qc.prod_aicore_20260723.00_RC11.964081323` · versionCode **494422** · updated **2026-08-20** |
| the OEM stub, also present | `0.stub.oem.aicore_stub_for_android_B_RC02` — superseded, the prod build carries `UPDATED_SYSTEM_APP` |
| **system feature** | **`com.google.android.feature.AICORE_QC_SM8650`**, alongside `AICORE_QC` |
| bind permission | `com.google.android.apps.aicore.service.BIND_SERVICE` · `prot=normal` ⇒ bindable by an ordinary app |
| bootloader | `verifiedbootstate=green` · `flash.locked=1` · `vbmeta.device_state=locked` |
| SoC | `SM8650` · QTI · platform `pineapple` |

**The system feature is the strongest signal short of a call.** AICore being *installed* is a package
fact; `AICORE_QC_SM8650` is the platform asserting it is an AICore device **for this silicon**. It is
still not the same thing as the model being on disk — see §1.

## 0b. Three things this corrects, and the third moves the session's order

1. **The SoC is Qualcomm, not MediaTek.** S109's read said *"`CPH2581` is a MediaTek Dimensity part
   and MediaTek is one of the three supported platforms, but support is a per-device list, not a
   per-vendor one"*. It is **SM8650 — Snapdragon 8 Gen 3**. The caution was right and the fact behind
   it was wrong; the device answered the per-device question directly with `AICORE_QC_SM8650`, so the
   inference is not needed. *(It also reconciles the corpus: S74 measured the Adreno OpenCL tier
   "on a SD8 Gen 3" — this handset.)*
2. **The bootloader constraint does not bite.** ML Kit is unsupported on an unlocked bootloader and
   S109 filed that as *"worth knowing before a bench device is chosen"*. It is locked and verified.
3. **The handset carries no bench state, so no device measurement is one command away.** Installed
   `uk.co.zlurgg` is **2026-08-18** (S86-era, matching the read's "the handset's 98 games predate the
   ladder"). `files/` holds the MapLibre offline DB and the Wikivoyage caches — **no staged GGUF, and
   no `game-sessions/` directory at all**. Every device number this session wants, the Bonsai
   device-GPU cost figure included, starts from a fresh build + install + model stage.

**Stamp the AICore versionName before anything else is read.** The unpinnable-model problem is the
headline risk in S109's §C, and today it has a concrete value —
`...aicore_20260723.00_RC11.964081323`. A baseline whose generator moved silently is the failure the
whole arm is being run to detect, and the cheapest moment to prevent it is now.

---

## 1. What step zero did NOT settle

**`checkStatus()` — `AVAILABLE` / `DOWNLOADABLE` / `UNAVAILABLE`.** `adb` cannot answer it: AICore's
data directory is not readable and the package is not debuggable, so the model's on-disk state is
invisible from the host. **It is answered by the first ML Kit call — i.e. by the build, not before
it.**

⇒ **presence is settled; availability is not.** The first implementation must handle all three, and
two of them are real branches on this device today:

- `DOWNLOADABLE` — a first-run download on Google's schedule, not ours (S109 §C.3).
- `UNAVAILABLE` — the arm is dead on this handset **despite** the feature flag, and that outcome is a
  finding, not a bug to work around.

---

## 2. The build order, and why it is this order

The device is a serial resource: a Bonsai batch occupies it for the length of the batch. So the
long-running measurement starts first and the code is written while it runs.

### Step 1 — restore the handset as a bench device *(blocks everything else)*
Fresh build, install, stage the GGUF. Confirm the backend line reports **`GPU/OpenCL Adreno`** and not
CPU — that failure is silent and costs 3× (CLAUDE.md, `-PwendOpencl`).

### Step 2 — the Bonsai device-GPU cost figure *(user drives; ~5 runs, not a batch)*

**The handset is the user's personal daily-driver, not a bench device** (user, S110), and that is a
constraint on the measurement, not just on the schedule. Sized accordingly:

- **~5 runs, not 75.** The corpus median needed 75 games; a **comparator for the backfill arithmetic
  does not**. The standing rule is already this: *the COST half of a decision can ship on one
  well-exercised run; the BENEFIT half cannot* (S106). ~25 min at the S74 GPU rate, not an afternoon.
- **The Bonsai QUALITY baseline is NOT re-run on device.** Same weights, same locked sampler, same
  prompts ⇒ the existing emulator corpus stands as the quality baseline; **only cost is
  hardware-dependent**. *Caveat, stated because it is the kind of thing this bench gets wrong:* GPU
  and CPU can diverge on an identical seed through floating-point reduction order, so this holds for
  **rates over a batch**, not for byte-identical replay.
- **Read the figure knowing it is thermally contaminated.** A personal phone — cased, already at
  78–90 °C core / 41.5 °C battery at idle, with background sync — throttles differently from a bench
  unit. **A COST FIGURE INHERITS THE HARDWARE IT WAS MEASURED ON** (S109) applies twice over here.
  Record the thermal status alongside the figure or it is another unlabelled number.

Batches are the user's to run ([[feedback-harness-driving]]) — I prep and analyse.

**No danger to the device, and worth writing down so it is not re-asked:** nothing here needs root, a
bootloader unlock, or a wipe — **the bootloader stays locked, which is also what keeps ML Kit
supported**. Both generators are on-device inference, so no prompt text leaves the phone. The GGUF is
app-owned and goes on uninstall. The costs are heat, battery cycling, and the phone being unusable
while a batch runs. **At close: uninstall the staged model and turn USB debugging back off.**

### Step 3 — `NanoNarrator : PlaceNarrator` *(written while step 2 runs)*
The seam is not the work (S109 §E). Concretely:

| | |
|---|---|
| new file | `androidApp/src/main/kotlin/uk/co/zlurgg/narrator/NanoNarrator.kt` |
| dependency | ML Kit GenAI Prompt API — `gradle/libs.versions.toml` + `androidApp/build.gradle.kts`. **Nothing AICore-shaped exists in the build today**; clean start. |
| `backend` | the AICore versionName, so the tier is one glance in the record — the `BonsaiNarrator` pattern |
| selection | `WendApplication.kt:169` is a hard `val narrator = BonsaiNarrator()`. Gate on `checkStatus()` + a flag. **Bonsai must stay runnable — it is the baseline the arm is measured against**, so this is a switch, not a replacement. |
| schema | `ModelInfo(name, file_path, backend)` in `harness/Batch.kt:28` has **no version field**, and a platform model has **no file path** and a **moving version**. Add an optional `model_version`; additive, defaulted, and `tools/read_ladder.py` does not read the model block at all, so no reader breaks. |

**One thing S109's read left open and the first run must answer:** whether ML Kit reports prompt and
generated token counts. `NarratorResult` carries `promptTokens` / `promptMs` / `genTokens` because
S82/S83 measured prefill at ~88% of wall clock and built the fields for it. **A backend that cannot
report them leaves them at 0**, which does not fail — it silently empties the cost half of every
comparison.

### Step 4 — the two rows with no counter, cheapest-first
Both are pre-registered in [`platform-model/read`](../../test-results/session-109/platform-model/read.md)
§F. **Order is by cost, not by importance.**

1. **Does the seed reproduce?** Same prompt, same seed, twice. **Two generations, no batch, no anchor
   draw** — the cheapest thing in this session and the one with the largest blast radius: if it does
   not reproduce, **every place-matched A/B in the roadmap is off the table** and the bench cannot
   replay. Run it before writing anything that assumes replay.
2. **Does it refuse?** Guardrail rate over a random anchor draw, **opener and clue counted
   separately**. A new failure mode with no counter, landing on the one surface with no fallback
   (*the clue has a fallback, the opener has none*, S98).

### Step 5 — subtraction, one rail at a time
**Not a port** ([[feedback-subtract-dont-port-for-new-model]]). The naming gate and
`trimToLastSentence` first, removed **singly** ([[feedback-removal-establishes-cause]]) — a rail that
exists because Bonsai does something a stronger model may not do at all will hide exactly what this
arm is being run to measure. And before subtracting any one of them, check what else it was holding
up ([[project-directives-do-double-duty]]).

---

## 3. What this session is NOT

- **Not the run store or backfill** — the main line is **reserved, not next** (user, S109), and its
  decisions and measured sizes are already written in [`session-roadmap`](../session-roadmap.md).
- **Not the carried clue-surface work.** Kickoff §3 is explicit: *do NOT start here*. The case-B
  restriction is unread and wants a **ladder batch**, which a branch session is not.
- **Not a Track-B rebuild.** A platform arm is a second `PlaceNarrator`, and the seam was built at S75
  for exactly this.

## 4. A note on the git branch

The repo standing rule is **work on `main`**, and [`session-roadmap`](../session-roadmap.md) says
outright *"there is no git branch"*. This session is on **`on-device-model-test`**. CLAUDE.md's own
exception is *a genuinely throwaway experiment, and worth saying out loud* — a platform-model spike on
hardware we may not keep is one. **Said out loud here**; the roadmap line should be corrected at close
rather than left contradicting the repo.
