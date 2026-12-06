---
name: project-android-cloud-tier
description: "Google I/O 2026 Android-side equivalent of Apple's PCC tier. AICore + Gemma 4 / Gemini Nano 4 on-device free; Firebase AI Logic + Gemini Developer API free tier for cloud Gemini calls (rate-limited rather than app-size gated). Hybrid APIs select on-device vs cloud per call."
metadata: 
  node_type: memory
  type: project
  originSessionId: 26928976-5df5-4c17-88a8-cac0390e93b3
---

> **RETIRED S82 — not wrong, no longer in live use.** **Hosted-tier research** for the investigation's Q4 (where on-device stops being viable). Not live design — the on-device gate is answered (S74 GO) and the platform fork collapsed (S75). Retained as write-up material for the breakpoint map.


Google I/O 2026 (May) Android-side rollout — the rough analogue of [[project-ios-cloud-tier]] but with a different gating shape. Relevant to [[project-feasibility-investigation]]'s Q4 (hosted-model breakpoint) and the eventual breakpoint-map writeup.

**On-device (free, no API key):**
- AICore Developer Preview running **Gemma 4** now; **Gemini Nano 4** in flagship devices later 2026.
- Production access via **ML Kit GenAI Prompt API**.
- No API key, no cloud round-trip, offline-capable.

**Verified-private cloud — Google Private AI Compute (PAIC), launched November 2025:**
- Google's direct architectural answer to Apple PCC. Same shape: hardware-attested enclaves (**Titanium Intelligence Enclaves / TIE**), custom TPUs, remote attestation, encrypted in transit, **inputs discarded immediately**, not accessible to Google.
- Currently powers **first-party Pixel 10 features** (Magic Cue, upgraded Recorder).
- **Open question: third-party developer access.** Apple's PCC is open to all devs through the Foundation Models framework (free under 2M App Store downloads). Google PAIC's third-party-dev exposure via Firebase AI Logic / AICore isn't yet clearly stated in public docs as of June 2026. Worth re-checking before a Probe 1g design.

**Standard cloud (free tier exists, rate-limited):**
- **Firebase AI Logic SDK** — Android/iOS/Flutter/Web/Unity/RN — wraps Gemini API.
- Two providers behind the SDK: **Gemini Developer API** (has free tier, no credit card) and **Vertex AI Gemini API** (paid).
- Developer API free tier is gated by **rate/quota limits**. Standard cloud privacy posture — Google's terms apply; Developer API has historically used data for product improvement on the free tier, Vertex AI has stricter no-train guarantees.

**Privacy posture — three tiers, NOT a binary** (critical for Wend's calm-tech framing):

| Tier | Examples here | Offline? | Data leaves device? |
|------|---------------|----------|---------------------|
| On-device | AICore + Gemma 4 / Gemini Nano 4, ML Kit GenAI Prompt API | Yes | No |
| Verified-private cloud (PAIC) | AFM 3 Cloud-equivalent path via TIE; first-party Pixel features today, third-party access TBC | No (needs network) | Yes, but into hardware-attested enclaves; encrypted; inputs discarded; not accessible to Google |
| Standard cloud | Firebase AI Logic → Gemini Developer API or Vertex AI Gemini API | No | Yes; governed by the chosen provider's policy (Developer API less strict than Vertex AI) |

Wend's "calm-tech, offline" framing survives tier 1 cleanly. Tier 2 (PAIC) would be defensible with the same qualifier as Apple PCC. Tier 3 breaks the framing.

**Hybrid:**
- Devs set explicit modes: `PREFER_ON_DEVICE`, `PREFER_CLOUD`, `ONLY_ON_DEVICE`, `ONLY_CLOUD`.
- Same call site routes to on-device Gemini Nano / Gemma or cloud Gemini.

**Cross-platform interesting nugget:** Google publishes a Firebase Apple SDK that plugs Gemini cloud models *into* Apple's Foundation Models framework. On iOS, you can call Gemini through Apple's own API surface alongside Apple's AFM models. The two ecosystems are converging at the framework interface.

**Why:** Android has effectively had a free Gemini cloud tier (via Gemini Developer API) since before Apple's PCC. WWDC 2026's PCC announcement was Apple catching up on the cloud-hosted free tier, not opening a new category. **For Wend specifically:** Android can already use Firebase AI Logic for free cloud Gemini up to the rate limit, and AICore for free on-device Gemma 4 / Gemini Nano 4 with no quota. The hybrid is mature on Android first.

**How to apply:** the Android `androidMain` LLM wrapper has two free-tier routes — AICore (on-device, the LiteRT-LM path's natural successor in spirit) and Firebase AI Logic (cloud Gemini Developer API). LiteRT-LM stays the right call for the investigation (on-device-first); AICore enters as the deferred Probe 1e; Firebase AI Logic Gemini cloud would be a Probe 1g parallel to a possible Probe 1f on iOS PCC. Writeup tier map should note both platforms now have a free hosted manufacturer tier, with different gating models.

Sources verified June 2026: Android Developers blog I/O '26 AI roundup; Firebase AI Logic pricing + get-started docs; Google AI Studio I/O 2026 post; Google's Private AI Compute announcement (blog.google, November 2025).

## Detail carried in the index (moved here S82)

AICore on-device free; Google Private AI Compute (TIE enclaves) is the PCC analogue but currently first-party Pixel only; Firebase AI Logic standard cloud. Same three-tier privacy split.
