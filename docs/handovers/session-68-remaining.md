# S68 handover — the clue direction (responsive-clue probe) + what S68 built

**Sequencing note (S68-close):** the user chose to **front-load the extreme-quant model spike as S69**
([`extreme-quant-model-spike`](../plans/extreme-quant-model-spike.md), `@`-loaded in CLAUDE.md). This handover
is the **queued clue-work + the S68 bench-verification** to pick up after (or alongside) that spike.

**S68 closed the recorder gap and ran the owed interactive playtest. The headline finding: E2B clues are
country/region-level at best (and hard-leak the town at worst), so the S65 "freed clues = post-win
town-narrowers" premise does NOT hold — the town-hunt runs on the arrow + warmth (geometry), not clues**
([[project-clues-are-country-level]]). The user's direction: **clues' real home is a responsive hint after a
wrong guess.** Full S68 detail: [`session-68`](../dev-logs/sessions/session-68-recorder-fix-playtest-clue-unlock.md).

## The queued clue-work — run the responsive-clue-on-miss probe
Full seed (read it): [`responsive-clue-on-miss`](../plans/responsive-clue-on-miss.md). In short:
- On a **wrong country-phase guess**, KEEP the geometry warmth+km verdict; ADD a **second** bubble — a
  bounded model **hint of where Pip went** (same leak rules, never name it).
- Two variants, run BOTH: (1) **grounded-reserve** (surface an un-named retrieved detail — the axis that
  works, [[project-clue-gate-principle]]); (2) **"use what you know"** recall hint — the untested weak-axis
  push. Measure confab rate, leak rate, usefulness/fun, opener contradiction.
- Why it's worth running despite [[e2b-voice-not-referee]]: those findings are all **broad/interactive**
  scopes (S42 conversational, S43 20Q, S65 judgment/ranking). This is **≤3 responses, non-interactive** —
  never tested. The recorder fix (S68) logs `verdict` per guess, so the read is legible; the hint lands in
  that same field.
- Method: play interactively on a spread incl. a giant; **human-read every hint** against the fetched article
  ([[feedback-good-clue-not-no-defects]] — not a defect scan; the truncation false-confab trap).

## What S68 already built (live on the bench — verify, don't rebuild)
- **Recorder:** `GuessRecord.reached_win/country_won/guess_label/guess_country_code/guess_region/verdict`.
- **`GameState.countryReached`** (clues unlock on country-reach; arrow still on `countryWon`). NB: a giant
  clue-reveal was **still not exercised live** (the user didn't press Ask Pip on Minot) — confirm the giant
  Ask-Pip path opens clues mid-hunt when you get to it.
- **Postcard in the opener** (always visible, off the clue rotation). **"Follow the arrow"** copy removed.

## Captured for later (NOT S69)
- **Verdict-voice tuning** (closed-prompt pass): ocean confabulation + LUKEWARM garble + far-band sameness →
  add "don't describe the landscape / where the guess is" to `GUESS_VERDICT`.
- **Opener prompt defects** (S67 carryover, user chose *capture*): the *"a sign that said '[place name]'"*
  same-language reflex (keep the foreign-script version) + the **weekday bleed** ("On Sunday").
- **Scale the bullseye by country size** (user idea) · **arrow > distance in the town-hunt** · **image
  placement relate-to-content** · **map zoom-centers-on-pin** · **post-win clues can hard-leak the town** ·
  **anchor country-weighting** (~30% USA, consecutive-only anti-repeat).

## The other new plan on the table — the extreme-quant model spike
A separate planning doc landed this session: [`extreme-quant-model-spike`](../plans/extreme-quant-model-spike.md)
— test whether a 1-bit/ternary GGUF (Bonsai/Qwen3.6) breaks the E2B prose floor (Option A, upgrade at ~same
download) and/or lets us **bundle** (Option B, Bonsai-4B-Q1_0 @ 572 MB as an install-time asset pack, no
first-run fetch). Cheapest-gate-first (Arm 0 = Gemma-4-E4B control; Phase 1 = host-side llama.cpp prose read;
Phase 2 = device; Phase 3 = bundle). It's a **Track-B model-tier input**, parallel to S69 — sequence TBD with
the user.

## Then
Planning session → Track-B clean build ([`track-b-clean-build`](../plans/track-b-clean-build.md)) — inherit
the S68 endgame/clue DECISIONS (town-hunt = geometry, clues = responsive-on-guess), not this bench code.
