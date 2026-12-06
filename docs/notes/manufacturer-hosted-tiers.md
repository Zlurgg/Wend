# Manufacturer Hosted Tiers — Landscape & Implications for Wend

Reference doc capturing the on-device-vs-hosted landscape as of June 2026, the three-tier privacy framework that emerged from the comparison, and what this means for the investigation's Q4 (hosted-model breakpoint) and any "what comes after this branch" decisions.

Sits alongside [`on-device-ai-notes.md`](on-device-ai-notes.md) (technical reference) and [`methodology-principles.md`](methodology-principles.md) (principles index). Eventually publishable as standalone reference material.

## TL;DR

Between WWDC 2026 (June) and Google I/O 2026 (May), both manufacturers shipped a meaningful new tier between on-device and standard-cloud LLM access — **verified-private cloud**. Apple PCC and Google PAIC use the same architectural shape (custom-silicon enclaves, remote attestation, no retention, encrypted in transit, not introspectable by the provider). The breakpoint map the investigation set out to draw has gained a third tier, not just a second one.

For Wend's investigation: this doesn't invalidate any of Sessions 1–12.7. It does change the shape of Q4 and adds new probes worth running. It also opens — but does not force — a strategic question about whether iOS becomes the primary platform for the productisation phase.

> **Update — S33 (2026-06-28): the PCC developer path verified first-hand + an on-device AFM gate run.** The iOS pivot reached this doc's tier 2 (verified-private cloud) in practice. Concrete facts to layer on top of the WWDC-2026 summary below:
> - **The PCC developer model is real and dev-callable:** `PrivateCloudComputeLanguageModel` (WWDC 2026 / iOS 27) backs a `LanguageModelSession` — switching on-device→PCC is a **one-line model swap**. ~**32K context** (vs 4096 on-device), reasoning + image input, **no API keys, no token cost**; usage is **metered against the END-USER's iCloud** (daily per-user cap), not billed to the developer.
> - **Access chain (all required), the real cost:** a **paid Apple Developer Program membership (~£99/yr UK — the *only* cost and the prerequisite)** → **App Store Small Business Program** (free, requires the paid membership) → **Private Cloud Compute entitlement** (free, *manual* Apple grant via [request form](https://developer.apple.com/contact/request/private-cloud-compute/), eligibility <2M downloads) → **Xcode 27 + iOS/macOS 27 SDK** to build against the API. Account-holder requirements doc: [`afm-pcc-access-requirements.md`](afm-pcc-access-requirements.md). **Entitlement applied for 2026-06-28; awaiting Apple.**
> - **A caution for readers of the section below:** "the framework exposes all of this as a single Swift API" is correct *for the 2026/iOS-27 SDK* — it is **not** present in the 2025/iOS-26 SDK (Xcode 26.5). Verified: a grep of the installed iOS-26 `FoundationModels` interface shows `PrivateCloudComputeLanguageModel` **absent**, on-device `SystemLanguageModel` context = **4096**. The cloud model needs the newer toolchain *and* the entitlement.
> - **On-device AFM gate (the tier-1 baseline, measured):** fed our exact Wend writer prompt + menus to the 2025 on-device `SystemLanguageModel.default` (AFM 3 Core). It **fixed both E2B model-floors** (no wrong-place landmark bleed, no "[texture] under my [body-part]" gesture tic) but wrote **blander**, **recited prompt scaffolding into the output**, **named the place/country outright** (provisional #21 inversion at on-device scale), and **3/6 inputs exceeded the 4096 cap**. This is the *small on-device* tier, not the PCC ship target — its under-performance is not representative of the cloud model. Data: `tools/afm-gate/`.

> **Update — 2026-06-29: the on-device manufacturer tier (A2), access + device-coverage fact-checked.**
> While the PCC entitlement (above) is pending, a research pass pinned down what the *strictly
> on-device, no-network* manufacturer models actually are and who can run them — the half of the
> A1→A2 breakpoint that the deliverable graded "inferred, never measured." **Quality is still
> unmeasured (Probe 10); access and device-reach are now known from public facts:**
> - **iOS — on-device AFM 3 Core (~3B): free, callable by any third-party app with NO entitlement**
>   for basic on-device text generation (the *adapter* entitlement is only for shipping custom LoRA
>   adapters; PCC cloud is the separately-gated tier). Floor = iPhone 15 Pro / A17 Pro and up, all
>   iPhone 16/17, iPad M1+/A17 Pro — an eligible base of **~940M devices (Q1 2026), and uniform**
>   (every eligible device runs the identical model, one API). **But the on-device context window is
>   4096 tokens, fixed, "no possibility of it changing"** ([Apple TN3193](https://developer.apple.com/documentation/technotes/tn3193-managing-the-on-device-foundation-model-s-context-window))
>   — the *same cap* as our Gemma E2B. So on-device AFM does **not** solve the context problem; only
>   PCC's 32K does. This is the empirical backbone of S33's "PCC, not on-device, is the iOS ship target."
> - **Android — AICore + Gemini Nano: free, no API key, offline — but fragmented three ways.** Apps
>   don't bundle a model; they request the resident one via ML Kit GenAI / AI Edge SDK. (1) **Flagship-
>   only** (Pixel 8+, Galaxy S24+, a few Xiaomi/Motorola). (2) **Version-non-uniform** — Nano 1 (Pixel
>   8/8a) vs Nano 2 (Pixel 8 Pro/9/S24) vs Nano v3 vs Nano 4, *different capabilities per device*, so a
>   tuned prompt stack behaves differently across the fleet. (3) **The newest tier is 2026-only and the
>   floor is rising** — "Gemini Intelligence" / Nano v3 (Android 17) needs **12GB RAM + flagship
>   chipset + 5yr OS support + Nano v3+** → Pixel 10 (not 10a), Galaxy S26, OnePlus 15, and *excludes*
>   Pixel 9 / Galaxy S25 / Z Fold 7; Google "has not committed to a timeline" for cheaper hardware.
>   **There is no single resident model an Android third-party app can target** — the opposite of iOS's
>   uniformity. Sources: [9to5google](https://9to5google.com/2026/05/15/gemini-intelligence-android-spec-requirements/),
>   [androidpolice](https://www.androidpolice.com/what-phones-support-gemini-nano/),
>   [ML Kit GenAI](https://developers.google.com/ml-kit/genai).
> - **The "ship a smaller self-bundled model to broaden device reach" lever is largely closed — and we
>   already measured it (S23/S24).** Smallest content-USABLE bundle = **Gemma 3 1B int8 = 1.2 GB**
>   (~2× smaller than E2B, *not* the spec's <300 MB). Going smaller is dead: **270M** is content-
>   nonsense at any precision (base-capacity, not quantization — int8=435 MB but word-salad/loops;
>   int4=228 MB gibberish), and **1B-int4 (0.58 GB) is gibberish** too (the 262k-vocab embedding table
>   is the floor — survives int8, collapses at int4). **FORM-control is trainable at any size; CONTENT
>   coherence is base-capacity**, cliff between 270M and 1B. And whether even the 1.2 GB 1B runs
>   acceptably on *mid-range* (non-flagship) silicon was **never tested** — the planned S25 device run
>   never happened (pivoted to E2B-prompt-only at S26), and all latency (S19) was flagship-only. So the
>   self-bundled route's real advantage over A2 is **a uniform model you tuned with a floor you
>   control**, not reaching dramatically lower-spec devices.

## The three-tier privacy framework

The instinct to read "on-device vs hosted" as a binary breaks down once the verified-private-cloud category is real. Three distinct postures:

| Tier | Architecture | Offline? | Data leaves device? | Examples |
|------|---|---|---|---|
| **1. On-device** | Inference on the user's device | Yes | No | Apple AFM 3 Core / Core Advanced; AICore + Gemma 4 / Gemini Nano 4; LiteRT-LM + Gemma 3/4 (the investigation's current bench); Core AI BYOM on iOS |
| **2. Verified-private cloud** | Hardware-attested enclaves; encrypted in transit; no retention; not accessible to the provider; verifiable | No (needs network) | Yes — but into a sealed enclave that discards inputs and isn't introspectable | Apple Private Cloud Compute (PCC); Google Private AI Compute (PAIC) via Titanium Intelligence Enclaves |
| **3. Standard cloud** | Provider-hosted, terms-of-service-governed | No | Yes — governed by provider's privacy policy | Claude API; Gemini Developer API; Vertex AI Gemini API; everything plugged into Apple's Foundation Models framework via the Language Model protocol |

Wend's calm-tech "offline" framing survives tier 1 cleanly. Tier 2 is defensible with a qualifier ("data sent to a verified privacy enclave, not retained, not trainable"). Tier 3 breaks the framing.

## Apple — WWDC 2026

Apple's third-generation Foundation Models (June 8, 2026) shipped five models:

- **AFM 3 Core** — 3B dense, on-device
- **AFM 3 Core Advanced** — 20B sparse, 1–4B active per request, on-device, multimodal
- **AFM 3 Cloud** — general server model on PCC
- **ADM 3 Cloud** — image model on PCC
- **AFM 3 Cloud Pro** — most capable; runs on NVIDIA GPUs in Google Cloud under extended PCC ("while maintaining Apple's powerful security and privacy protections")

The **Foundation Models framework** exposes all of this as a single Swift API. Three substantive developer-facing changes:

1. **Free PCC access** — devs with fewer than 2M first-time App Store downloads call AFM 3 Cloud on PCC at no cost. Apple eats the infrastructure bill.
2. **Pluggable third-party providers** — the same Swift call site can route to Apple on-device, Apple PCC, or third-party clouds (Claude, Gemini) through the Language Model protocol. Dev pays the third-party API bill.
3. **Core AI** — new framework for loading/specialising/running user-supplied models *on-device* via Swift. BYOM, but on-device.

The framework reportedly goes open source later in summer 2026.

## Android — Google I/O 2026 + PAIC (November 2025)

Google's stack landed in two pieces:

**Google I/O 2026 (May):**
- **AICore Developer Preview** running **Gemma 4** now; **Gemini Nano 4** in flagship devices later 2026. On-device, free, no API key, offline-capable.
- **ML Kit GenAI Prompt API** as the production path.
- **Firebase AI Logic SDK** wrapping Gemini API (Developer API free tier; Vertex AI Gemini API paid). Cross-platform — Android, iOS, Flutter, Web, Unity, React Native.
- **Hybrid mode selectors** — `PREFER_ON_DEVICE` / `PREFER_CLOUD` / `ONLY_ON_DEVICE` / `ONLY_CLOUD` baked into the API.

**Google Private AI Compute (PAIC) — announced November 2025:**
- Architectural answer to Apple PCC: custom TPUs in **Titanium Intelligence Enclaves (TIE)**, remote attestation, encrypted in transit, inputs discarded immediately, not accessible to Google.
- Currently powers first-party Pixel 10 features (Magic Cue, upgraded Recorder).
- **Third-party developer access** via Firebase AI Logic / AICore is not clearly stated in public docs as of June 2026. This is the meaningful gap vs Apple PCC.

A useful cross-pollination point: Google publishes a Firebase Apple SDK that plugs Gemini cloud models into Apple's Foundation Models framework. On iOS, the same Swift call site can reach Apple on-device, Apple PCC, AND Google Gemini cloud. Ecosystems are converging at the framework interface.

## Apple PCC vs Google PAIC — direct comparison

At the architecture level, near-parity. The substantive deltas:

| | Apple PCC | Google PAIC |
|---|---|---|
| **Hardware** | Apple silicon servers | TPUs + Titanium Intelligence Enclaves |
| **Verifiability** | Apple publishes server binaries for security researchers | Verification posture less publicly documented |
| **Third-party dev access** | Open to all devs via Foundation Models framework; free under 2M App Store downloads | Currently first-party Pixel features only; third-party access TBC |
| **Maturity** | Launched June 2024 (WWDC 2024); ~2 years of dev-facing iteration | Announced November 2025; ~7 months in-market |
| **Gating model** | App-store-downloads gate (<2M = free) | Not yet applicable to third-party devs |

**For Wend specifically:** at the privacy-posture level they're equivalent. At the can-Wend-actually-use-it level, only Apple PCC is available to a third-party indie dev today. PAIC is a platform-internal tier.

## What this changes for the investigation

Investigation work to date (Sessions 1–12.7) stands. The methodology principles aren't undermined — constrained RAG, two-stage opener, two-stage clue cells, prompt-suppression dynamics, the reflex pool finding, the scorer-novel-vs-user-extractable gap — all hold regardless of which model tier runs them. They're cross-tier principles.

What changes:

**Q4 (hosted-model breakpoint) row in `investigation.md`** — currently "Open, urgency further reduced." The breakpoint map is now three-tier, not two. Probes 5i (Claude API — queued) gives Q4 its first paid-hosted data point. The verified-private-cloud tier is currently un-probed and is its own breakpoint question.

**Possible new probes:**

- **Probe 1f** — Apple PCC + AFM 3 Cloud via Foundation Models framework on iOS. Tests the verified-private-cloud tier directly. Free for Wend's dev scale. Comparable to the queued Probe 5i (Claude API hosted) but on the privacy-preserving tier.
- **Probe 1g** — Google PAIC via Firebase AI Logic, *if and when* third-party dev access opens. Currently not viable for a third-party app. Worth re-checking quarterly.
- **Probe 1h** (informal) — Foundation Models framework's pluggable Language Model protocol pointing at Gemini cloud from iOS. Tests whether the same prompt scaffolding ports cleanly across providers behind one Swift API.

**Writeup framing** — the breakpoint map gains a third tier and a privacy axis. The deliverable shape changes from "on-device methodology + when to fall back to hosted" to "on-device methodology + when verified-private-cloud earns its cost + when standard-cloud is the right answer." That's a more interesting story.

## The iOS-only pivot question — honest analysis

The user-raised question: does WWDC 2026 make iOS the strategic platform for the productisation phase?

**What going iOS-only would gain:**

- A single Swift call site for on-device + PCC + third-party clouds (no `expect/actual` abstraction needed).
- Free access to a 20B sparse on-device model (AFM 3 Core Advanced) — substantially more capable than the E2B / Gemma 3 1B currently on the bench.
- Free PCC fallback for harder generations, without API costs — a clean upgrade path the Android side can't match for indie scale today.
- Pluggable third-party providers behind the same API — easy A/B against Claude or Gemini without re-architecting.
- Foundation Models framework going open source — possibly contribution-worthy for portfolio visibility.

**What going iOS-only would lose:**

- Cross-platform coverage — the investigation's premise has been that the methodology is *general*. Single-platform findings are less defensible as a reusable toolkit.
- The existing Android bench, including ~12 sessions of probe results, scorer infrastructure, fixture replay, and the LiteRT-LM 0.12.0 verified-API notes.
- The cross-platform `expect/actual` story that's part of the KMP angle in the dev log's intended writeup.
- The Android methodology data (E2B reflex pool, two-stage architecture, lens framing) — still publishable, but loses the "demonstrated on both platforms" claim.
- Hardware floor (AFM 3 Core Advanced needs Apple silicon; iOS 18+ presumed minimum; presumed iOS 19+ for AFM 3) — narrows the floor question (Q5).

**Positions worth distinguishing — this isn't binary:**

1. **Stay Android-primary, finish the investigation as scoped.** The existing bench is mature; the principles transfer to any model tier. iOS work happens after the investigation closes.
2. **Add iOS as a comparative arm, post-Session 12.8.** Run Probe 1f (Apple PCC) and Probe 1h (Foundation Models framework's pluggable providers from iOS) as comparative probes. Investigation's writeup becomes cross-platform with real data on both sides.
3. **Pivot to iOS-primary for the next phase.** Close the Android probes as a Phase 1 deliverable; open Phase 2 on iOS using the methodology already established. Honest, frames the WWDC 2026 changes as the trigger.
4. **Fully iOS-only going forward.** Accept the cross-platform loss; double down on what iOS uniquely enables (single API, free PCC, 20B sparse on-device).

**Recommendation framing (not a decision):** position 2 looks most defensible for the investigation's deliverable shape. The Android probes are too valuable as methodology data to abandon mid-stream, but iOS post-WWDC-2026 is too interesting to ignore until the productisation phase. A comparative arm makes the writeup stronger, not weaker, and the verified-private-cloud tier is genuinely new material that the existing investigation can't reach on its current bench.

The strict iOS-only product decision (position 4) is a v1.1+ question that doesn't need to be answered now. Worth flagging in the eventual scrapbook of "things to revisit before commit to a release platform."

## Open questions worth revisiting

- **Google PAIC third-party access** — quarterly check. If it opens, Probe 1g becomes viable and the Android side of the tier map gains parity.
- **Apple PCC's >2M-downloads pricing** — what's the cost above the free tier? Determines the long-tail commercial model.
- **Foundation Models framework open-sourcing** — what's released, when. Affects whether the iOS path becomes contribution-worthy.
- **The Language Model protocol's quality across providers** — does Gemini-via-Apple-framework behave the same as Gemini-via-Firebase? Or does Apple's wrapper add prompt-side scaffolding that subtly changes results?
- **PAIC verifiability** — is Google publishing TIE enclave binaries for independent audit the way Apple does for PCC? If not, the verified-private-cloud tier on Android is "trust Google" rather than "verify Google," which is a meaningful gap.

## Sources

- [Introducing the Third Generation of Apple's Foundation Models — Apple ML Research](https://machinelearning.apple.com/research/introducing-third-generation-of-apple-foundation-models)
- [What's new in the Foundation Models framework — WWDC26 session 241](https://developer.apple.com/videos/play/wwdc2026/241/)
- [Apple Outlines Major AI and Developer Tool Updates at 2026 Platforms State of the Union — MacRumors](https://www.macrumors.com/2026/06/09/apple-outlines-major-ai-and-developer-tool-updates/)
- [Android Developers Blog — Top AI on Android updates from I/O '26](https://android-developers.googleblog.com/2026/05/android-ai-intelligence-system.html)
- [Firebase AI Logic — Google](https://firebase.google.com/products/firebase-ai-logic)
- [Google AI Studio at I/O 2026 — blog.google](https://blog.google/innovation-and-ai/technology/developers-tools/google-ai-studio-io-2026/)
- [Private AI Compute advances AI privacy — blog.google (November 2025)](https://blog.google/innovation-and-ai/products/google-private-ai-compute/)
- [Google Announces Its Own Version of Apple's Private Cloud Compute — MacRumors (November 2025)](https://www.macrumors.com/2025/11/12/google-announces-version-of-private-cloud-compute/)
- [Bringing the latest Gemini models to Apple developers — blog.google](https://blog.google/innovation-and-ai/technology/developers-tools/bringing-gemini-models-to-apple-developers/)
