# S111 — the iOS arm plays a whole game, and `read_ladder.py` reads it unchanged

**n=1. Nothing here is a rate.** The value of this run is that the ARM WORKS, not what it scored.

## What ran

`GameSession.runLadderBatch` on the iPhone 17 Pro simulator (iOS 26.5), narrator =
`AppleNarrator` (Apple's on-device `SystemLanguageModel`). Everything else — the fetchers, the
ladder, the clue pools, the leak rails, the image channels, the scripted player — is the same
`commonMain` code the Android arm runs, wired by the same `buildGameSession`.

Record written by `FileRecordSink` to Documents, then read by **`tools/read_ladder.py` with no
changes**: same keys, same filename shape, same `BatchJson` encoder.

```
model:  Apple SystemLanguageModel.default · Apple on-device (FoundationModels)
device: iPhone / iPhone 17 Pro / arm64 / iOS 26.5
```

The `device.android_version` key holds `iOS 26.5`. The key name is kept deliberately — it is a
serialised field every tool and every record since S13b reads, and renaming it would orphan the
corpus. Track-B renames it once, with the readers.

## The game

**Køge, Denmark — `GUESSED_CORRECTLY`.** Chain `COUNTRY(Denmark) → TOWN(Køge)`, 5 guesses,
5 clue reveals, 1 image reveal, reveal-and-advance fired once.

```
0. COUNTRY FROZEN   12000km  spent 1/3   pin Chuuk, Federated States of Micronesia
1. COUNTRY FROZEN    7999km  spent 2/3
2. COUNTRY HOT        119km  REVEAL-AND-ADVANCE   pin Sweden
3. TOWN    WARM         20km  spent 1/3
4. TOWN    BULLSEYE      0km  spent 2/3
IMAGE [COUNTRY] P41 'Flag of Denmark.svg' (Q35) — clue #2 at the rung
```

Both image channels and the whole ladder are exercised. The S95 routing held (both wrong-country
pins were voiced at COUNTRY).

## What the single game already suggests — all n=1, none of it a finding

- **The clue gate fired repeatedly.** `named=0/2` three times, twice with no attempt left. The
  grounding gate exists because a clue that names nothing fed is a clue about nothing.
- **The mush is vivid.** One TOWN clue, 52 words: *"The medieval cellar at the spa was dimly lit…
  The steam bath was located in a separate room, and the shower was located in a separate room."*
  It named none of its two fed items. Mush is the enemy the whole design is pointed at
  ([[feedback-answer-leak-definition]]), and this is a clean specimen.
- **Recitation is present.** Two clues lifted ≥7 words verbatim from the fed slice — the same
  behaviour measured at ~55–60% on Bonsai across four batches. A stronger model did not remove it.
- **The opener named 1 of 18 fed items.** Low against Bonsai's median of 2, on one game.
- **The opener leak gate fired on a different game in the same batch** — Yantai, *"opener names
  china"*, retried once. The country leak is real and the rail catches it.

## What this does NOT say

- **No cost figure.** The simulator runs on the Mac's M3 and may not even reach the Neural Engine.
  A per-run cost for this arm needs a real iPhone.
- **No comparison yet.** One iOS game against a corpus of Bonsai games is not a comparison. The
  rows the arm plan pre-registers — refusal rate, mush, leak, greedy reproduction — want n≈20 on
  each arm, and the machinery to run that now exists on both.
