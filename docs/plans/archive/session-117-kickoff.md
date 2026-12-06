# S117 kickoff — DEDICATED TUNING FOR THE APPLE MODEL. Paste this to start.

> **S116** fixed what the first playtest found, played it again, and ran the shipping arm twice.
> Read: [`session-116`](../../dev-logs/sessions/session-116-the-playtest-fixes-and-the-baseline.md).

**The session's job: make the Apple arm's PROMPTS AND GENERATION POLICY its own, and measure it.**
Every prompt and every rail in this repo was tuned against Bonsai. S116 measured what that costs and
the user's call is that this is now the work: *"I think we need to work on our prompts for the apple
foundational model / tuning first."*

**S116 was RESULTS ONLY by instruction** — nothing below was acted on, deliberately. It is all here.

---

## STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest \
          :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

**Expect 634 tests, 0 failures — 21 `androidApp`, 613 shared, 602 of them on Native.**

**Then read the baseline you already have.** S116 ran the shipping arm twice, fresh draws, n=20 total:
`docs/test-results/session-116/ladder-baseline-10` and `…-10-b`, via `tools/read_ladder.py`.

**THE BAND IS WIDE, AND READING IT WRONG IS THIS SESSION'S EASIEST FAILURE.**

| | batch 1 | batch 2 |
|---|---|---|
| opener leaks SHIPPED | **5/10** | **2/10** |
| leak gate fired / rescued | 5, **0** | 2, **0** |
| viability gate fired | 5/10 | 2/10 |
| town clues grounded | 61% | 40% |
| recitation ≥6 words | 33% | 33% |
| longest opener | 2,098 w | 2,118 w |

**An arm scoring 2/10 on leaks is INSIDE the baseline's own spread** and would read as a 60% win. At
n=10 the leak rate, the grounding and the viability gate cannot be read at all. **n=12 steers, n≈30
concludes** — plan the arm sizes from that, not from the batch size S116 happened to run.

**What IS readable because it barely moved:** recitation (33% twice), `ends_clean` (8/10 twice), a
runaway in each draw, and **the leak retry rescuing 0 of 7 firings** — not a rate with a spread but a
mechanism that cannot fire.

---

## 1. THE RETRY IS INERT, AND IT IS THE FIRST FIX

**Measured, batch 1: the opener leak gate fired 5/10 and rescued 0/5.** Batch 2's figure is in the
session file. The mechanism is not in doubt — S115's human game showed both attempts byte-identical,
same `leaked`, same `named`, same 96 words, same opening 110 characters.

**Apple is seedless and greedy, so attempt N+1 IS attempt N** (S111). Every retry rail in the app is
therefore dead on this arm: the leak retry, the viability retry, the clue retry. **Fix this first,
because it is what makes every other rail able to work at all.**

- `sampled` and `seeded` **already exist** as arms (`armRailsNamed`, `GameEngine.kt`).
- **`sampled` is the same lever as §2's** — do not run them as two experiments.

## 2. TWO OPENERS IN TEN ARE RUNAWAYS

1,514 words (Tagbilaran) and **2,098** (Inverell) against a median of 184, both `ends_clean=false`.
Inverell's tail is a literal decoder loop: *"I saw the golf course. I saw the bushwalking trails. I saw
the golf course…"*. That is S112's greedy loop, and **S113 already measured that top-k does not unloop
it — what sampling fixes is the TRUNCATION**, so read the right axis.

## 3. THE LEAK IS IN THE FEED, NOT THE PROMPT — the sharpest finding

**Traced end to end on the S116 Tromsø game. Every leaked term was HANDED TO THE MODEL VERBATIM** — the
superlative *"the world's most northerly aquarium"*, *"(Norwegian) … in Troms county, Norway"*, *"books
on Norwegian themes"*, all straight out of near-pin and menu descriptions. The strip visibly ran and
removed `Tromsø` while leaving `Norway`, `Norwegian`, `Troms`, `Northern Sami`: **`redactKnownPlace`
takes the anchor's own label, while the country and demonyms are on `forbiddenPhrases` for the OUTPUT
SCAN and are never removed from the INPUT.**

⇒ **No prompt wording stops a model repeating a sentence we hand it.** And it re-reads the model
comparison: Apple names the anchor **24%** against Bonsai's **8%**, with leaking games naming **more**
fed items — not worse at the rails, but **using the feed more thoroughly than the feed can stand.**

Full derivation: [`lessons.md`](../../notes/lessons.md). **A "recall competes with the feed" hypothesis was
formed from that game and the corpus killed it — do not re-derive it.**

## 4. REVERT THE MENU FILTER — `1268c4e`

S116 built `withoutAnchorNamedItems` (drops menu items named after the anchor). **It is against a
standing user preference and should not have been built** — [[feedback-answer-leak-definition]] says
*never propose menu filtering or name-stripping*, restated at close: ***"I'd rather it have leaks and
sometimes games are just easy, than they just become mush."*** The batch agreed: **Palenque was fed a
5-item menu and leaked "Palenque" anyway.**

**Revert it.** The tension is real and stays open: CLAUDE.md's *"a handed name swallows the forbidden
phrase inside it ⇒ the fix belongs in SELECTION"* (S106) points the other way. **The user's line wins**
— re-scope or drop that rule when the revert lands, or a later session builds this again.

## 5. THE CONTENT NUMBERS — full read in the session file

- **Recitation 33% on both draws** — the tightest number the batches produced, so the readable one.
- **Grounding 40–61%**, and **9 then 15 clues named nothing they were fed** and were kept anyway.
- **Opener naming is BIMODAL** — batch 1 was {0:1, 1:4, 2:1, 6:1, 10:1, 12:2}. A median hides two
  populations; do not read one.
- **Do not touch structure.** Bands spread at every rung and every wrong-country pin in both batches
  was voiced at COUNTRY — the S95 routing holds.

## 6. CARRIED

1. **The three S112 prompt arms have STILL never run** — `ban-plain`, `no-short-note`, `no-scoping`.
   They are wired, and **this is a prompt-tuning session**.
2. **§1b — the verdict prose.** S115: refereeing (*"right on the money"* at 100 km). S116: reading the
   band word as **literal weather** (*"like stepping into a sauna"* at 30 km). Two mechanisms, one
   conclusion — and the cheap rail is host-side rejection against the known band, not a prompt.
   **Base rate first.**
3. **The upper-rung FEED** — recites or confabulates. Still wants its own session.
4. **The landmark radius may be loose where the country is small** — its one firing in 20 games was a
   pin **18.34 km** from the named castle, in a country whose bullseye scales to 9.7 km. The user set
   25 km deliberately and said *"we can raise it based on ux"*; this points the other way.
   **Playtest evidence, not batch evidence.**
5. **`seeded-notloop` has never fired** — ~21% of games meet its condition ⇒ n≈30, denominator first.
6. **No iPhone cost figure**; the Android platform arm is blocked on hardware (S110).
7. **The main line is RESERVED** — the run store + backfill ([`session-roadmap`](../session-roadmap.md)).
8. **[`model-voiced-responses`](../model-voiced-responses.md)** — the user's own S116 proposal, deferred
   by them to its own session. **Not this one.**

## 7. METHOD — the part that is easy to get wrong here

- **`ladder` mode is an UNPAIRED fresh draw and there is deliberately no replay** (user, S94). It
  measures STRUCTURE. **A prompt arm needs pairing it does not provide** — use `tools/run_ios_arm.sh
  pass <n> <outdir> <armA> <armB>`, which draws its own anchors, replays every arm over them, and
  never uses that list again ([[feedback-fresh-anchors-each-pass]]).
- **MATCH THE ARMS ON GENERATION POLICY, SUBTRACT ONLY THE RAILS** (S112). If `sampled` wins §1, every
  prompt arm after it runs sampled — a capped arm against an uncapped one measures the harness.
- **PAIRED AND UNPAIRED NEED DIFFERENT n, and S116 measured why — FOR OPENERS ONLY.** Five anchors
  replayed on the same arm three times came back **15 of 15 OPENERS byte-identical** — inputs and
  outputs both, and every record is a `BATCH_SAMPLE`: no ladder, no clues, no guesses
  ([`REPEAT-README`](../../test-results/session-116/REPEAT-README.md)). Within-place variance is **zero**,
  so **on a paired opener arm any difference observed is REAL** and n sizes the *generalisation*, not
  the signal. *n=12 steers, n≈30 concludes* is derived for a rate with between-place noise and still
  governs `ladder` batches — which are unpaired, and where this arm produced 5/10 then 2/10.
- **Leaks are deterministic per (place × prompt)** — Shenyang leaked identically in all three runs. Read
  a prompt arm on **which places flip**, not on a rate.
- **THE CLUE SIDE IS UNTESTED FOR THIS.** Determinism is measured on the opener path and **must not be
  assumed to carry** — clue generation also depends on pool state, image fetches and `wait_ms`. It
  cannot be tested with what exists: `ladder` mode is always a fresh draw and **there is deliberately
  no full-game replay** (user, S94). **A clue-prompt arm therefore has no paired instrument** — either
  size it as unpaired, or decide to build the replay, but do not read it as if it were paired.
- **Do not touch the Bonsai arm.** It is the baseline and the point is what the stronger model needs
  that is different.

## 8. WHAT NOT TO DO

- **Do not add a leak rail, and do not add leak enumeration.** Four measurements say the prompt does
  not control it, and §4 is a revert of the last attempt.
- **Do not tune on the S116 human games.** n=2, and both are in the session file as illustrations.
- **Do not claim a cost number** — everything is simulator on an M3.
