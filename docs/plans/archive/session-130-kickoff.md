# S130 kickoff — THE OPTIONS SESSION: WHAT DO WE TURN THIS INTO?

> **This session discusses every route from here and makes the decisions** (user, S129). Both of us
> bring proposals; nothing below is pre-decided. The range is deliberately wide — from *"a blog piece
> and we call it"* to *"a fully on-device app in the store, because that was the goal"*.
>
> S129 was the **assessment** (the board, read as it stands). This session is the **choice**. Building
> anything it decides is S131+ with fresh context ([[feedback-session-separation]]).

**STEP ZERO — look-ups, not builds.** The options below rest on four external facts that move. Check
them on the web at the start ([[feedback-verify-current-standards]]) and note the date:

1. **Android built-in models now** — ML Kit GenAI Prompt API / AICore: which devices, does it serve
   third-party apps reliably, background-use limits. (S110: our handset passed every check and still
   got `606-FEATURE_NOT_FOUND`.)
2. **Apple's third-party cloud model on iOS 27** — is Private Cloud Compute (or a successor) open to
   third-party apps, and what account does it need? ([`afm-pcc-access-requirements`](../../notes/afm-pcc-access-requirements.md) is the old read.)
3. **Distribution costs and routes** — Apple Developer Program (TestFlight, App Store), Google Play
   one-off fee, and what a *non-store* download looks like on each (APK from a GitHub release is easy;
   iOS without TestFlight is effectively build-from-source).
4. **CC BY-SA on generated text** — attribution is certainly owed; does share-alike reach text a model
   wrote from Wikivoyage/Wikipedia? Not legal advice — enough to know whether it blocks a route.

---

## 1 · THE BOARD (S129's assessment, compressed)

| | state |
|---|---|
| **Apple on-device model** | works; ~7 s/opener, ~49 s/game — **simulator only, never on a phone**. Unpinnable, fails closed on some non-English places (`unsupportedLanguageOrLocale`). iOS 26+, Apple-Intelligence devices only. |
| **Bonsai / llama.cpp (Android)** | works; **~120 s/game on device GPU**, 572 MB model, flagship-only (≈SD 8 Gen 1+). |
| **Android built-in model** | blocked externally (S110). |
| **Quality** | S119 human read: **~1 in 3 openers good, ~1 in 7 broken**; clue ladder *"not yet"*. Nobody who did not know the answer has ever played. |
| **The code** | a bench, not a product: `GameSession` takes 48 imports from `harness/`, arm rails on the shipping path, **no persistence at all** (no run store, history or scores). |
| **The write-up** | Parts 1–3 in [`docs/deliverable/`](../../deliverable) were written at **S20** on E2B (deleted S80) — **108 sessions of findings never went in**. The Q1–Q5 scoreboard in [`investigation.md`](../../investigation.md) is equally stale. |
| **Licensing** | live Wikimedia fetches at play time; CC BY-SA attribution owed nowhere (parked since S102). |

**The drift, said plainly (S129):** S19 diagnosed *"deferring the writeup while extending
instruments"*; S20 wrote it; then 108 sessions extended instruments. Whatever this session picks, it
should say what stops.

## 2 · THE OPTIONS — EVERY ROUTE ON THE TABLE

Each with what it costs, what already exists, and the unknown that would sink it. **Proposals are
labelled by whose they are.**

**O1 · Write-up only, and call it.** Rewrite Parts 1–3 against the current record; re-score Q1–Q5.
*Exists:* the deliverable drafts, [`lessons.md`](../../notes/lessons.md), [`the verdict`](../../notes/apple-foundation-model-verdict.md), the arc-map. *Cost:* writing sessions, no measurement — except **one Apple run on a phone** or every speed figure says *simulator*. *Risk:* low; it is Path 2/3 of the investigation, named at the start as legitimate.

**O2 · Write-up + a playable demo linked from it.** O1, plus something a reader can download.
- Android: an **APK on a GitHub release** is easy — but Bonsai means 572 MB and a flagship phone.
- iOS: no real route without TestFlight (paid account) or build-from-source.
- *Unknown:* is a demo that only runs on recent flagships worth shipping as a demo?

**O3 · The on-device app, because that was the goal** (user, S129, as the far end of the range).
iOS on Apple's model and/or Android on Bonsai, in a store. *Needs:* Track-B clean build, the **run
store + backfill** (S109's design: unique per user, ~3 in reserve, generated overnight), product shell,
licensing, a phone measurement of Apple's speed/heat/battery. *Unknowns:* the 1-in-7 broken rate with
no human in the loop; Android flagship-only reach; Apple's model changing under every iOS update.

**O4 · Hosted generation, shared daily game** (user's proposal, S129). One strong model writes full
games (opener, ladder, images) host-side; the app fetches the day's game.
- *S129 view (mine):* right direction; **static JSON on a CDN** (GitHub Pages / R2 / Firebase
  Hosting), no database, no sign-in; a game is **~3.2 KB** (S109) so a year is ~1.2 MB — **keep the
  archive** as a back catalogue rather than rotating old games out; automate generation as a weekly
  job that opens a PR, so the **human review is the quality gate** and the upkeep is one sitting a week.
- *Reverses S109's user decision* (*"unique per user, device-driven — not a shared corpus"*) — allowed,
  but record it. The S109 cost (no shareable score) becomes O4's gain.
- *The app stops being an on-device AI app.* The honest framing: AI is the production pipeline, the
  product is the puzzle.

**O5 · Hybrid: hosted daily + on-device free play where the device can** (mine). Daily from O4; an
"extra game" mode on Apple-Intelligence iPhones. Keeps the on-device finding live in the product.
*Risk:* two content paths, double the scope; probably a later step, not a first one.

**O6 · A different game shape that asks less of the model** (S109's third candidate, never tried).
Parked shapes: [`yes-no-locate-quiz`](../yes-no-locate-quiz.md),
[`twenty-questions-breakpoint-spike`](../twenty-questions-breakpoint-spike.md),
[`live-qa-constrained-spike`](../live-qa-constrained-spike.md). The one route that might make **on-device
genuinely sufficient** — but it is new design work, not a finish.

**O7 · Apple's cloud tier** (user, S129, ideal but blocked). Depends on step-zero look-up 2 and an
account we do not have. If it opens, it is O3 with a stronger model and the same per-user shape.

**These combine.** O1 is compatible with any of them; the real decision is probably *O1 + which app,
in what order, and when the bench stops*.

## 3 · THE DECISIONS THIS SESSION SHOULD MAKE

1. **Destination(s) and order** — which of O1–O7, and which comes first.
2. **What *done* means** — say it out loud in the plan doc if it changes (S128 kickoff rule).
3. **Does the bench stop?** And if not, what is it still for. The backlog in [`carried.md`](../../notes/carried.md) is the default answer to *"what next"* unless this is decided.
4. **Platform(s) and distribution** — store, GitHub release, TestFlight; and whether to spend money on accounts.
5. **The first concrete step** — the cheapest thing that tests the riskiest assumption of the chosen route.
   *S129 view (mine):* for any app route, **get ~10 games played by people who don't know the answers**
   before building infrastructure — whether the game is fun is the biggest unknown and nothing has measured it.

## 4 · DO NOT RE-LITIGATE

[`settled.md`](../../notes/settled.md) · the design axioms (derive, don't hand; the model never referees;
anchors are a filter) · the thin clue needs no fix and the resident register is accepted (S126) · the
mask replaces the strip (S125) · **the bench/app break** (S78, S109) — Track A is not becoming the
product. *Note:* the **unique-per-user** run decision (S109) **is open**, because O4 proposes reversing it.

## 5 · WHAT CARRIES OVER TO ANY PRODUCT, AND WHAT DOESN'T

**Carries:** the place-data pipeline (Wikivoyage, Wikidata, Commons), the clue ladder, the leak policy
and mask, map pin + Haversine + reveal, the design rules. **Stays in the bench / goes into the
write-up:** the arm rails, recorders, readers, the 40 tools, and most of the ~160 standing rules —
they are about making a *small* model behave.

## 6 · HOUSEKEEPING FROM S129 (facts, not decisions)

- **The iOS simulator needed changing.** macOS 27's model asset cannot be loaded by the iOS 26.5
  runtime (`promptTemplateNotFound`, every game `ABANDONED_PRE_OPENER`). New simulator:
  **iPhone 17 Pro (iOS 27.0)**, `B5A6374A-91F5-4663-A8D3-93147453CF1B`. `tools/run_ios_arm.sh` still
  defaults to the old one — pass `WEND_SIM=` or update it. iOS 27.1 only supports "iPhone Duo".
- **Xcode 27 has no Simulator.app**; `DeviceHub.app` inside Xcode appears to replace it (unconfirmed).
  Command-line run: `xcodebuild … -destination id=<sim>` then `xcrun simctl install/launch`.
- **The verdict's `instruct_300m` correction needs revisiting**: the simulator log names
  `com.apple.fm.language.instruct_300m.safety` — the *guardrail* model, not proof of the generator's
  size, but the string is real.
- **The context-budget denominator** (S129 kickoff §7) was not decided; still open.
