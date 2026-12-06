### Session 33 — the AFM gate: on-device read, then the PCC target + access path

**Manual probe + web/SDK verification + docs; no Android device run, no port.** The S33 handover's
job was the one-hour manual AFM gate before any iOS port — paste our writer prompt into Apple
Foundation Models, read one opener, decide. We did that, and it turned into the more consequential
finding that **the model we'd actually ship is Apple's PCC cloud model, not the on-device one** — and
that it's free but entitlement-gated. Read first:
[`session-33-afm-gate`](../../handovers/session-33-afm-gate.md); access requirements (for the account
holder): [`afm-pcc-access-requirements`](../../notes/afm-pcc-access-requirements.md).

#### The gate, built and run (on-device AFM 3 Core)

A ~50-line throwaway Swift CLI (`tools/afm-gate/gate.swift`) reads a Wend batch JSON, pulls each
cell's `writer_system_instruction` + `writer_user_message` (= `GUESS_OPENER_STANCE` +
`buildOpenerWriteUserMessage`, **byte-for-byte the Android prompt**), feeds them to
`SystemLanguageModel.default` via `LanguageModelSession`, and prints AFM vs the cell's E2B
`writer_attempts` side by side. Environment was ready with zero setup: macOS 26.5 / Swift 6.3 / Xcode
26.5, `FoundationModels` links from a bare script, **AFM available, free, no API key**. Ran the S31
probe batch (Fez/Salvador/Kyoto/Lyon/New Orleans/Sydney).

**Read (N=1 per cell, #23 — hypothesis-generating):**
- **Both E2B model-floors FIXED.** Zero wrong-place landmark bleed in any cell (E2B's Fez literally
  named *Jemaa el-Fnaa* — Marrakech's icon, not in the picks; AFM stayed on real Fez). Zero
  "[texture] under my [body-part]" gesture tic anywhere. The two things S30/S31 classified as
  E2B-deep, AFM cleared — the premise's core bet.
- **But AFM 3 Core writes WORSE here.** Blander, travel-blog filler ("a sense of peace… a sense of
  excitement"), repetitive templates (two different New Orleans picks got near-identical paragraphs),
  and it **recited prompt scaffolding into the output** (the FORAGER appetite directive + the stance
  line appeared verbatim as prose). E2B's prose is more sensory and specific.
- **#21 inversion confirmed at on-device scale.** AFM names the place/country outright every cell
  ("my day in Salvador", "Moroccan", "New Orleans") where E2B mostly didn't — the bigger-model
  place-name leak the handover predicted.
- **Same 4096 context cap.** 3/6 cells (Kyoto/Lyon/Sydney) errored `exceededContextWindowSize` — our
  ~4090-token prompt is right at AFM's on-device limit; the bigger model does **not** buy a window.

Caveat that reframes all of the above: **the prompt is E2B-tuned**, so AFM's blandness/leak is partly
it reacting to scaffolding shaped for Gemma's failure modes — a confound, not a clean verdict.

#### The pivot the gate surfaced: PCC, not on-device, is the ship target

Discussion (user-led) reframed the target. Since **network is already required** (the Wikivoyage data
layer), offline-first was never on the table — so optimising for on-device is protecting a constraint
already given up. The right target is the **biggest free private model**, which on Apple is the
**PCC cloud model**: bigger (quality), **32K context** (dissolves our 4096 problem), server-side (so
**wider device reach** — not gated on the A17 Pro+ on-device silicon floor), and still private (PCC
sealed enclaves = tier B2).

A mid-session error worth recording: I grepped the **installed** `FoundationModels` SDK, found no
cloud symbols, and wrongly declared PCC "not dev-accessible." The user pushed back with Apple's
[PCC developer page](https://developer.apple.com/private-cloud-compute/). Verification resolved it:
PCC **is** dev-callable — `PrivateCloudComputeLanguageModel` (WWDC 2026 / iOS 27) backs a
`LanguageModelSession`, a **one-line swap** from on-device. The symbol was absent from *my* machine
because Xcode 26.5 is the **2025 / iOS-26 SDK**, which predates the API. So the gate I ran tested the
*old, small* on-device model — not representative of what we'd ship.

#### The access path (verified) + the real cost

Free model, but **entitlement-gated**, and the chain bottoms out at a paid membership:
**paid Apple Developer Program (~£99/yr UK — the only cost + prerequisite)** → **App Store Small
Business Program** (free, needs the paid membership) → **PCC entitlement** (free, manual Apple grant,
<2M downloads) → **Xcode 27 + iOS/macOS 27** to build against the API. PCC usage itself is free,
metered to the *end-user's* iCloud. Wrote the account-holder doc
[`afm-pcc-access-requirements`](../../notes/afm-pcc-access-requirements.md). **The user had already
applied for the entitlement and is awaiting Apple's response.**

#### What's left before access (the next session)

The entitlement is the long pole and out of our hands. But the port is **mostly model-agnostic** (the
swap is one line), so the pre-access work is real and not wasted: build the **Swift writer-stage
slice** against the on-device model now (reads the Kotlin batch JSON → writer → output JSON), wire it
to the **unchanged Python analysis tools**, and install **Xcode 27** so the `PrivateCloudComputeLanguageModel`
path is ready to flip on the day access lands. Handover:
[`session-34-ios-writer-slice`](../../handovers/session-34-ios-writer-slice.md).

#### Verdict

The gate did its job and then some: confirmed AFM clears both E2B floors (premise intact), confirmed
the #21 place-name leak inversion is real, and — more importantly — relocated the target to the **free
PCC cloud model** and pinned its exact access requirements (incl. the ~£99/yr membership as the one
cost). E2B exploration stays closed; the iOS pivot is now gated on an Apple entitlement grant, with
non-blocked Swift-slice prep to do while waiting. See [[project-afm-gate-criterion]],
[[feedback-judge-content-not-shape]], [[feedback-answer-leak-definition]], [[project-ios-cloud-tier]],
#21, #23.
