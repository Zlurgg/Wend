### Session 33.5 — manufacturer on-device tier (A2): access + coverage fact-checked (research + docs)

**No code, no device run; web research + three doc updates.** S34 (the iOS writer-stage slice) is
blocked on the PCC entitlement grant (applied 2026-06-28, awaiting Apple), and the slice's only
pre-access value is "plumbing ready to flip" against the *wrong* target (on-device AFM Core, which
S33 already showed writes blander on our prompt). So we **parked the slice** and pivoted to the
question it was crowding out: *did we ever actually explore the manufacturer-packaged on-device tier
(A2)?* — the rung the breakpoint map grades "inferred, never measured." We can't measure A2 *quality*
without an Apple grant / a supported device, but **access and device-coverage are public facts**, and
they were never written down. They are now.

#### What the manufacturer on-device models actually are (mid-2026)

- **iOS — on-device AFM 3 Core (~3B): free, callable by any third-party app with NO entitlement** for
  basic on-device text generation (the *adapter* entitlement is only for shipping custom LoRA
  adapters; PCC cloud is the separately-gated tier). Floor = iPhone 15 Pro / A17 Pro and up, all
  iPhone 16/17, iPad M1+/A17 Pro — eligible base **~940M devices (Q1 2026), and uniform** (every
  device runs the identical model, one Swift API). **But the on-device window is 4096 tokens, fixed,
  "no possibility of it changing"** — the *same cap* as our Gemma E2B. On-device AFM does not buy the
  context win; only PCC's 32K does. Empirical backbone of S33's "PCC, not on-device, is the iOS target."
- **Android — AICore + Gemini Nano: free, no API key, offline — but fragmented three ways.** Apps
  don't bundle; they request the resident model via ML Kit GenAI / AI Edge SDK. (1) **Flagship-only**
  (Pixel 8+, Galaxy S24+, a few Xiaomi/Motorola). (2) **Version-non-uniform** — Nano 1 (Pixel 8/8a) vs
  Nano 2 (Pixel 8 Pro/9/S24) vs Nano v3 vs Nano 4, *different capabilities per device*, so a tuned
  prompt stack behaves differently across the fleet. (3) **The newest tier is 2026-only and the floor
  is rising** — "Gemini Intelligence" / Nano v3 (Android 17) needs **12GB RAM + flagship chipset + 5yr
  OS support + Nano v3+** → Pixel 10 (not 10a), Galaxy S26, OnePlus 15, and *excludes* Pixel 9 / Galaxy
  S25 / Z Fold 7; Google "has not committed to a timeline" for cheaper hardware. **There is no single
  resident model an Android third-party app can target** — the opposite of iOS's uniformity. (Also: the
  polished ML Kit GenAI APIs are *task-shaped* — summarize/rewrite — not open free-form generation;
  open-prompt access to Nano is the experimental, gated AI Edge SDK.)

#### The crux correction — "download a smaller model to broaden reach" is measured-closed

The session's sharpest output, because the user caught me overstating it. We've justified the
self-bundled (A1) architecture partly on "letting users download the model lets lower-end devices
play." **S23/S24 already measured this, and the answer is no:**
- Smallest **content-USABLE** self-bundled bundle = **Gemma 3 1B int8 = 1.2 GB** (~2× < E2B, *not* the
  spec's <300 MB). Sub-1GB is dead: **270M** is content-nonsense at any precision (base-capacity, not
  quantization — int8=435 MB but word-salad/loops; int4=228 MB gibberish); **1B-int4 (0.58 GB) is
  gibberish** too (the 262k-vocab embedding table is the floor — survives int8, collapses at int4).
  **FORM-control is trainable at any size; CONTENT coherence is base-capacity**, cliff between 270M and
  1B ([[feedback-judge-content-not-shape]]).
- And whether even the 1.2 GB 1B runs acceptably on *mid-range* (non-flagship) silicon was **never
  tested** — the planned S25 device run never happened (pivoted to E2B-prompt-only at S26; a handover
  exists, no dev-log entry), and all latency (S19) was flagship-only (CPH2581 / SD 8 Gen 3).

So "download broadens reach" is **unsupported by our own data**: we can't go meaningfully smaller, and
we never confirmed 1.2 GB even runs on mid-range. The corrected framing (now in the docs): **A1's real
advantage over A2 is a uniform model you tuned, with a floor you control — not lower-spec reach.**

#### How A2 relates to the model we've actually been testing

The bench has always been **A1 — self-bundled Gemma 4 E2B** (+ the pilot 270M/1B). We have **never
tested A2** (AICore/Nano on Android or AFM on iOS — the S33 AFM gate was the on-device Apple model,
the closest we've come). Three relationships fell out:
1. **The tested model is the *escape* from the Android trap, not a victim of it** — self-bundling is
   what gives one version-pinned model identical on every device above the floor.
2. **The Android A2 model is the *same Gemma 4 family* as our E2B** (AICore serves Gemma 4 / Nano 4),
   so on Android, A2 isn't a quality leap — it'd be trading a sibling *you control* for one *you don't*
   and paying fragmentation + flagship reach for it. A useful corollary: our E2B results are a decent
   *proxy* for what Android A2 would produce, which is *why* the trade looks bad. (Contrast iOS, where
   A2 = a different architecture and PCC is a genuine jump — there the trade can be worth it.)
3. **The "consistency" stake is the whole tuning investment** — appetite×form, the reflex-suppression
   stack, the two-stage opener, the form set, the scorer — all tuned against E2B's specific quirks; on
   A2-Android (Nano 1 on a Pixel 8, Nano 2 on a Pixel 9, …) none of it transfers cleanly. On reach,
   E2B already runs at least as broadly as A2 and its floor is *stable*, where Nano v3's is 2026-only
   and rising.

**The genuine "graduate to something better" story is iOS → PCC, not Android → A2.** On Android there
is no better manufacturer model to graduate to — it's the same family, fragmented.

#### Docs updated

- `notes/manufacturer-hosted-tiers.md` — dated update box: iOS/Android A2 access + coverage + the
  size-floor correction, sourced.
- `deliverable/archive/part-2-breakpoint-map.md` — A1→A2 refinement: **access + coverage now fact-checked,
  only quality still inferred (Probe 10)**; the flat "narrow" cell reads *iOS-broad-uniform /
  Android-narrow-fragmented*; the "make it smaller to broaden reach" intuition is measured-closed.
- `notes/data-enrichment-direction.md` — dated note: the "A2 + C is the likely v1 config" call **must
  split by platform**; the "download broadens reach" intuition is closed.

#### Verdict + next

Parking the iOS slice was right, and the pivot earned its keep: the deliverable's most load-bearing
*inferred* rung (A1→A2) is upgraded to **access+coverage measured (quality still inferred / Probe 10)**,
and a soft product-framing assumption was corrected before it shipped into the planning doc. **Next is
still the parked S34 iOS slice when the PCC entitlement lands.** Optional, low-priority, conditional:
a cheap manual **AICore/Nano vs E2B gate** (same N=1 shape as the S33 AFM gate) — *only* if an
AICore-capable device (Pixel 8+/Galaxy S24+) is already in hand and open-prompt access via the AI Edge
SDK is obtainable; it would convert Probe 10 from inference to a real read, but because Android A2 is
the same Gemma 4 family it would not flip the Android verdict. Don't procure hardware for it. See
[[feedback-judge-content-not-shape]], [[project-pilot-training-toolchain]], [[project-afm-gate-criterion]],
[[project-ios-cloud-tier]], [[project-android-cloud-tier]].
