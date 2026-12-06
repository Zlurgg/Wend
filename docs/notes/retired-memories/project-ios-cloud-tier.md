---
name: project-ios-cloud-tier
description: "WWDC 2026 — iOS Foundation Models framework gives small devs free access to Apple's PCC cloud model (AFM 3 Cloud), pluggable third-party providers (Claude/Gemini) via one Swift API, and Core AI for on-device BYOM. Reshapes the on-device-vs-hosted breakpoint map."
metadata: 
  node_type: memory
  type: project
  originSessionId: 26928976-5df5-4c17-88a8-cac0390e93b3
---

> **RETIRED S82 — not wrong, no longer in live use.** **Hosted-tier research** for the investigation's Q4, and the pair to [[project-android-cloud-tier]]. Not live design since S75 put one llama.cpp narrator on both platforms and PCC off the critical path. Retained as write-up material.


WWDC 2026 (June) introduced a third generation of Apple Foundation Models that meaningfully changes the on-device-vs-hosted tier map for iOS — directly relevant to the [[project-feasibility-investigation]]'s Q4 (hosted-model breakpoint) and the eventual writeup.

**Three distinct capabilities** (often conflated in coverage):

1. **Free PCC cloud model** — devs with <2M first-time App Store downloads get free access to AFM 3 Cloud via the Foundation Models framework. Apple eats the infrastructure cost. Closest match to "free larger model, off-device" for small apps. Wend would trivially qualify.
2. **Pluggable third-party providers** — Foundation Models framework now exposes a Language Model protocol. Same Swift API can route to: on-device AFM, Apple PCC, or third-party clouds (Claude, Gemini). Dev pays the third-party API bill; Apple does not free-tier those calls.
3. **Core AI** — new framework for bring-your-own-model *on-device* (load/specialise/run user-supplied models via Swift API). On-device, not cloud.

**Privacy posture — three tiers, NOT a binary** (critical for Wend's calm-tech framing):

| Tier | Examples here | Offline? | Data leaves device? |
|------|---------------|----------|---------------------|
| On-device | AFM 3 Core / Core Advanced, Core AI BYOM | Yes | No |
| Verified-private cloud (PCC) | AFM 3 Cloud / Cloud / Cloud Pro via Foundation Models framework | No (needs network) | Yes, but into hardware-attested stateless enclaves; encrypted in transit; not retained; not used for training; not introspectable even by Apple; server binaries published for researcher verification |
| Standard cloud | Claude/Gemini plug-ins via Language Model protocol | No | Yes; governed by the provider's privacy policy and terms |

Wend's "calm-tech, offline" framing survives tier 1 cleanly. Tier 2 (PCC) is defensible with a qualifier ("data sent to a verified privacy enclave, not retained, not trainable") but breaks strict "works on a plane." Tier 3 breaks the framing.

**On-device AFM 3 models:** AFM 3 Core (3B dense) + AFM 3 Core Advanced (20B sparse, 1-4B active per request, multimodal). **Cloud models:** AFM 3 Cloud, ADM 3 Cloud (image), AFM 3 Cloud Pro (most capable, runs on NVIDIA GPUs in Google Cloud under extended PCC, "while maintaining Apple's powerful security and privacy protections").

**Why:** changes the Wend tier map. iOS now has a "free hosted manufacturer-foundational tier" that didn't exist when the investigation started. Distinct from both the deferred Probe 1e (Gemini Nano via AICore — on-device, free) and the queued Probe 5i (Claude API — hosted, paid).

**How to apply:** treat as a possible Probe 1f if the iOS path opens. Mention in the writeup's breakpoint-map section — on iOS, "hosted" is now free up to product scale, which dents Q4's commercial-tradeoff framing. Apple has said the framework will go open source later this summer — worth tracking. The Foundation Models framework would replace the planned llama.cpp Swift-bindings path in `iosMain` for the `expect/actual` LLM wrapper. See [[project-android-cloud-tier]] for the Android-side equivalent (or lack thereof).

Sources verified June 2026: machinelearning.apple.com third-generation post; WWDC26 session 241 (What's new in the Foundation Models framework); MacRumors 2026-06-09 Platforms State of the Union coverage.
