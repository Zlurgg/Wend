---
name: feedback-isolated-model-envs
description: "For model A/B comparisons, prefer a separate clean AVD per model over loading multiple models in one app"
metadata: 
  node_type: memory
  type: feedback
  originSessionId: 2683e2cf-d1af-4db1-a894-79b6a8661a8f
---

> **⚠️ STALE — checked S82.** This memory records: *a clean AVD per model for A/B*. **What is true now:** There is **one model** now (Bonsai), so the multi-model A/B this was written for no longer arises. The preference itself — clean isolated environments over two engines in one app — still applies if a second model is ever compared.


When comparing on-device models (e.g. the Phase-1 E2B-vs-E4B gate), the user prefers a
**separate clean emulator/AVD per model** (clone the working AVD, sideload one model on
each) over my instinct to wire **two engines into one app** on a single device.

**Why:** clean isolated test environments — no memory contention between two large resident
models, no risk one engine's state leaks into the other, and each batch JSON is
unambiguously one model. The cost (E4B on emulator CPU is slow; ~5 GB extra disk per clone)
is accepted for the isolation.

**How to apply:** the app resolves which bundle to load per-AVD from what's sideloaded
(`ModelStaging.resolveModel()` — prefer E4B if its bundle is present, else E2B), so ONE APK
serves both AVDs and the existing harness buttons run whichever model that AVD has. Don't
add per-model engines/buttons inside one app for a comparison. Clone the AVD (inherits the
S14b 16 GB-partition fix) rather than making a fresh one. See [[project-emulator-litertlm-constraints]],
[[feedback-harness-driving]], [[project-android-poc-interim]].
