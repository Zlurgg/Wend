# The Android on-device fork — which route, and how to test the one that is gated

**Written S125**, when the question *"can we run an emulator with an on-device model"* was asked and
answered. **It is a session AFTER S126** (user, S125); this file exists so the analysis is not
carried in a kickoff that is about something else.

**The emulator cannot host the platform model, and the reason is not the one usually given.** Four
gates fail in order, and the LAST one is the wall:

1. no `com.google.android.aicore` in any emulator system image — it is a GMS **system** service;
2. no SoC system feature — S110 found the gate is device-specific (`…feature.AICORE_QC_SM8650`);
3. no NPU to route to — Nano runs on Tensor TPU / Hexagon / Dimensity APU, and AICore now carries an
   `ACCESS_NPU_MODEL_MANAGER_API` permission;
4. **server-side per-device provisioning.**

**Gate 4 is the wall, and our own handset proves it.** `OnePlus CPH2581` passes 1–3 — AICore
installed, enabled and updated, the SoC feature present, `BIND_SERVICE` at `prot=normal`, bootloader
locked, AICore starting and binding — and the runtime call still throws `606-FEATURE_NOT_FOUND:
Feature 636 is not available`. Enrolment updated AICore's version string and **did not** add the
device to the list. An emulator is strictly worse placed: provisioning requires attesting as a genuine
supported device, and failing attestation is what an emulator *is*.

**And side-loading the weights would not mirror the setup — it would destroy it.** The weights are not
a published artefact (AICore provisions them and picks Nano 1 vs Nano 2 per device), but the real
objection is conceptual: an arm that loads its own weights **is Bonsai with a different GGUF**. The
properties that make the platform arm worth measuring — an unpinnable model, non-disableable
guardrails, system-managed updates and provisioning — are exactly the ones side-loading removes
(S109). *Do not build it.*

### The route that does work: a real Pixel, remotely

**Android Device Streaming** (Firebase-backed, stable since I/O 2025) gives **ADB-over-SSL access to
physical devices in Google's data centres** from Android Studio, and the catalogue includes **Pixel 9,
9 Pro, 9 Pro XL and 9 Pro Fold** — the Pixel 9 series is on the supported list S110 recorded. Real
silicon, real provisioning, real attestation, and ADB, so the APK installs and `tools/pull_records.sh`
works unchanged.

**Cost, checked rather than assumed:** **30 free minutes per project per month on BOTH the Spark and
Blaze plans**, then **$0.15/minute**; set-up and wipe time is not billed. Against S110's measured
120 s median per game that is a ×10 ladder inside the free quota and a ×30 at roughly **$4.50**. **The
capability probe costs nothing and needs no billing account.**

⚠ **Three things to carry into that session, each of which has already bitten this project once:**

- **Only a RUNTIME CALL answers *can this device host the arm*** (S110). Nano provisioning on a
  data-centre device is **unverified**, and a package-presence check would report the wrong answer
  confidently — that is the exact defect S110 found in its own instrument.
- **The device is FACTORY RESET and wiped between sessions.** Records must be pulled **before the
  session ends** or they are gone, and `pull_records.sh` pulls-then-clears as one step.
- **A wiped device is a COLD CACHE**, so wall-clock will be inflated by the fetch, not the decode —
  a stall window must clear the slowest link, and the slowest link is the fetch (S121).

### Which route the Android build is actually for

| | route | state |
|---|---|---|
| **Bonsai** — llama.cpp/JNI | GPU-first on Adreno OpenCL | **buildable today**, on the handset we own, 120 s median (S110) |
| **Gemini Nano** — ML Kit/AICore | provisioned per device | **testable via Device Streaming for ~£0**, never on an emulator |

⇒ the fork is gated on **choosing a route**, not on finding hardware. **Read the reported backend on
any device run, never infer it** — `-PwendOpencl` failure is SILENT and falls back to CPU at ~1/3
speed (S75).

