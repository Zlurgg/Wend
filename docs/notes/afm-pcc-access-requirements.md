# Apple Private Cloud Compute (PCC) — access requirements & action list

> **For the Apple Developer account holder.** Written 2026-06-28 (Session 33). Plain-language
> summary of what we found and what we need from you to unlock the next phase of the Wend
> on-device-AI work on iOS. Technical verification + sources at the bottom.

## TL;DR — what we're asking for

We want to use **Apple's free, privacy-preserving cloud LLM (Foundation Models on Private Cloud
Compute)** as the engine for the iOS version of the app. It's free for our scale, needs no API keys,
and keeps user data private. But it's **entitlement-gated** — Apple has to grant access to the
developer account. We need three things:

0. **Hold (or take out) a paid Apple Developer Program membership** — the prerequisite for everything
   below. **~£99/year** in the UK (US $99); confirm the exact current figure at enrolment. This is the
   **one real cost** of the whole pivot.
1. **Enrol** the developer account in the **App Store Small Business Program** (free, but requires the
   paid membership above).
2. **Request the "Private Cloud Compute entitlement"** for the account (a free form on Apple's site).
3. Agree to a **toolchain upgrade** on the dev machine (Xcode 27 + a macOS/iOS 27 test environment)
   so we can build against the new API once the entitlement lands.

**The only money involved is the ~£99/year Developer Program membership (item 0).** Everything above
it — the Small Business Program, the PCC entitlement, and the AI model itself — is free. Items 0–2 are
account-holder actions; item 3 is ours.

---

## Why this matters (the one-paragraph context)

Wend has been a research project into how well a *small, on-device* AI can write a guessing-game
travelogue. We've taken the small on-device model about as far as it goes — it works, but it has two
quality ceilings we can't fix by prompting (it occasionally invents the wrong landmark for a place,
and its writing falls into a repetitive sensory tic). The plan is to test whether a **bigger** model
lifts those ceilings. Apple's new Private Cloud Compute model is the ideal candidate: it's
**bigger, free, private, and needs no servers or API keys of our own**.

## What we verified (and a correction)

- **It is real and it is developer-accessible.** Apple's page
  [developer.apple.com/private-cloud-compute](https://developer.apple.com/private-cloud-compute/)
  offers developers the ability to run their app's own AI prompts on Apple's Private Cloud Compute,
  at **zero cloud cost** for eligible developers.
- **It's a new (June 2026 / WWDC 2026) capability.** The model is called
  `PrivateCloudComputeLanguageModel`. Switching the app from the on-device model to this cloud model
  is reportedly a **one-line code change**. It offers a **much larger context window** (≈32,000
  tokens vs ≈4,000 on-device — i.e. it can read far more of our place data at once) and stronger
  reasoning.
- **Correction to our earlier note.** An internal doc had assumed this was reachable from the
  developer tools already installed. It is **not** — the machine here runs the **2025-generation**
  Apple developer tools (Xcode 26.5), which predate this feature. We confirmed the new model is
  absent from the installed SDK. Reaching it requires the **2026-generation** tools (Xcode 27) plus
  the entitlement. (This is why the test we ran today used the *old, smaller* on-device model and
  under-performed — that result is not representative of the model we actually want to ship.)

## The requirements in detail

| # | Requirement | Who | Notes |
|---|---|---|---|
| 0 | **Paid Apple Developer Program membership** | **Account holder** | **The prerequisite for everything below** and the **only cost** — **~£99/year UK** (US $99); confirm at enrolment. A free "Personal Team" cannot get the PCC entitlement, so the paid membership is required even to *test*. No fee waiver applies (waivers are nonprofit/education/government only). |
| 1 | **App Store Small Business Program** enrolment | **Account holder** | Free, **but requires the paid membership (row 0)**. Apple lists it as a hard eligibility condition for free PCC access. (It's also a fee benefit — reduced App Store commission to 15%.) |
| 2 | **Fewer than 2M first-time downloads** | — | We clear this trivially (portfolio app). Flagged only because it's an official condition. |
| 3 | **"Private Cloud Compute entitlement"** assigned to the account | **Account holder** | Requested via Apple's form: [developer.apple.com/contact/request/private-cloud-compute](https://developer.apple.com/contact/request/private-cloud-compute/). This is a **manual grant by Apple** — it's the long-lead item, so worth starting first. |
| 4 | **Xcode 27 + macOS/iOS 27 test environment** | **Us (dev)** | Required to build against the new API. Free download; it's a beta-track toolchain. No account-holder action. |

## How it's billed (so there are no surprises)

- **One recurring cost: the ~£99/year Apple Developer Program membership** (row 0). That's it.
- The **AI model usage itself is free** for eligible developers (under 2M downloads + Small Business
  Program + entitlement).
- Usage is **metered against the end-user's own iCloud account**, with a **daily per-user limit** —
  *not* billed to us. There's no API key and no per-token charge to the developer.
- **Migration clause:** if the app ever exceeds **2M downloads** or leaves the Small Business
  Program, Apple gives **6 months** to migrate to an alternative. Not a near-term concern, but worth
  knowing it's a condition, not a permanent guarantee.

## What happens after we have access

Once the entitlement is granted and the toolchain is upgraded, our side is small:
1. Build a minimal test app that sends our existing writing prompt to `PrivateCloudComputeLanguageModel`.
2. Compare its output to the current on-device model on the same inputs (we already have the test
   data prepared).
3. If it clears the quality bar (very likely, given it's a much larger model with 8× the context),
   we proceed to port the app's writing stage onto it.

This is a **measure-first gate**, not a commitment to rebuild — if the bigger model doesn't visibly
beat what we have, we'll have learned that cheaply.

## Open questions to confirm with the account holder

1. Is there **already a paid Apple Developer Program membership** (~£99/year), or does one need taking
   out? This is the gating cost.
2. Is the account **already in the Small Business Program**, or is that a fresh (free) enrolment on top?
3. Is anyone comfortable **submitting the entitlement request** (it asks for app/account details)?
4. Any concern with the dev machine running **beta-track Apple tools (Xcode 27 / macOS 27)** for this
   testing phase?

---

## Technical appendix (verification + sources)

- **Installed SDK check (this machine):** Xcode 26.5 / macOS 26.5 SDK. Grep of the shipped
  `FoundationModels` framework interface: `PrivateCloudComputeLanguageModel` → **absent**,
  `LanguageModel` protocol → **absent**, on-device `SystemLanguageModel` context size → **4096**.
  Confirms the PCC developer model is a newer-SDK feature, not present here.
- **On-device gate run (today):** fed our exact writer prompt + menus to the *2025* on-device model
  (`SystemLanguageModel.default`). It fixed the two on-device quality ceilings but wrote blander and
  named the place outright; 3 of 6 inputs exceeded the 4096-token cap. Not representative of PCC.
- **Sources:**
  - [Private Cloud Compute developer access — Apple](https://developer.apple.com/private-cloud-compute/)
  - [Entitlement request form — Apple](https://developer.apple.com/contact/request/private-cloud-compute/)
  - [Build with the new Apple Foundation Model on PCC — WWDC26 session 319](https://developer.apple.com/videos/play/wwdc2026/319/)
  - [What's new in the Foundation Models framework — WWDC26 session 241](https://developer.apple.com/videos/play/wwdc2026/241/)
  - [WWDC 2026 — Apple's new server LLM on Private Cloud Compute (developer summary)](https://dev.to/arshtechpro/wwdc-2026-apples-new-server-llm-on-private-cloud-compute-whats-in-it-for-developers-2edd)

*Note on `PrivateCloudComputeLanguageModel` specifics (32K context, one-line switch, per-user iCloud
metering): drawn from WWDC 2026 session coverage + developer write-ups; eligibility/billing facts are
from Apple's official PCC developer page. To be re-confirmed first-hand once we're on the Xcode 27
SDK.*
