# S121 kickoff — THE DEFAULT: three arms, two instruments, one decision

> **S120** ran the prose arms (three of four subtractions are harmful), landed *rails must be earned*,
> found an excision leaves an invitation, and compressed the context budget. Read:
> [`session-120`](../../dev-logs/sessions/session-120-the-prose-arms-and-the-invitation.md) ·
> [`the verdict`](../../notes/apple-foundation-model-verdict.md) ·
> [`prose`](../../test-results/session-120/prose/README.md) · [`rotation`](../../test-results/session-119/rotation/README.md).

**The session answers one question: should the app stop playing greedy, and if so with what?**

---

## STEP ZERO

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest \
          :shared:testAndroidHostTest :shared:iosSimulatorArm64Test
```

**Expect 668 tests, 0 failures — 21 `androidApp`, 647 shared, 639 of them also on Native.**
*(668 = 21 + 647. S120 carried an inflated total for four commits — right in its components, never added up, the S115 slip exactly. **Add them up.**)*
**Check they RAN**: an all-`UP-TO-DATE` pass reports the previous session's XML, and `--rerun` binds to
the *preceding* task only (`:a --rerun :b --rerun :c --rerun`).

Then **rebuild and install the iOS app** — the arms below are new since the installed binary:

```sh
cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp \
  -destination 'platform=iOS Simulator,id=E3DE9F18-C106-40DB-89F9-BC19F7482F11' build
xcrun simctl install E3DE9F18-C106-40DB-89F9-BC19F7482F11 <path>/Wend.app
```

---

## THE THREE ARMS — all registered, all currently OFF

| arm | what it is | why it is in the pass |
|---|---|---|
| **`baseline`** | greedy, `sampled = false` | **what the app plays today.** The control. |
| **`sampled`** | sampling on, **varying seed**, retries on | isolates the decoder change alone |
| **`sampled-rotate-no-short-note`** | **the shipping candidate** — sampling + `ROTATE` + `V11_NO_SHORT_NOTE` | everything the arc measured, composed |

**Why a varying seed and not `seeded`.** `deterministicSeed` hashes the anchor's **name**
(`stableSeedFor`), so the same place reproduces byte-for-byte. That is a **measurement** setting — it
is what makes a paired A/B legible at n=12 — and in a shipped game it means a player who draws the
same anchor twice gets the same day. **The bench keeps it; the product must not.** `ProseArmsTest`
asserts the bench twin and the product arm differ in exactly that one field, so a future session
cannot find two configs and assume one is a bug.

**The composite has never been validated as a composite.** Each part was measured alone —
`sampled` (S117), `ROTATE` (S119, p = 0.0156), `no-short-note` (S120) — and an interaction is exactly
what a composite hides. That is why it runs beside `sampled` and not instead of it.

---

## TWO INSTRUMENTS, AND SAY WHICH IS WHICH

**They answer different questions and only one of them is paired.**

### A · the opener pass — PLACE-MATCHED, n=30

```sh
tools/run_ios_arm.sh pass 30 docs/test-results/session-121/default \
    baseline sampled sampled-rotate-no-short-note
```

Fixes the anchor list and freezes the fetch, so the arms differ by the decoder alone. **Place-matched
but not seed-matched, which is correct here** — we are comparing *decoders*, not isolating a prompt
word, and two of the arms have no stable seed by design.

**n=30, not 10, because of the sameness row** — see §3.

### B · the ladder batches — UNPAIRED BY DESIGN, n=10 per arm

```sh
tools/run_ios_arm.sh ladder <arm> 10 docs/test-results/session-121/ladder-<arm>
```

Whole games: openers **and** clues, both image channels, the reserve, the reveal. **`runLadderBatch`
has no place-matched replay by design (S94)**, so three batches of ten are **three independent draws**
with place variance left in. Read them for **clue quality, structure and defects — never as a scored
arm comparison.** Say so in the write-up.

This is also the only instrument that exercises **the pin reserve**, which matters: the reserve takes
the surplus above `OPENER_MIN_PINS = 3`, so **half of all games reserve nothing** (348/690) and the
clue slices fall back to fed-but-unnamed pins and the menu.

---

## THE PRE-REGISTERED READ

Write it down before running ([[feedback-no-change-on-one-finding]]).

### 1. The human read — the deciding row
All openers and all clues, **four axes**, one sitting ([`reading-results.md`](../../notes/reading-results.md)).
**Quote BROKEN** — it is the only count stable across sittings (S118: two reads of one batch disagree
on ~2 of 12). Report `good`/`flawed` but do not compare them across sessions.

### 2. Leaks — and a row that has NEVER had a number
`openers leaking` against S98's 4/10 baseline, plus **the leak gate's RESCUE rate**.

**This is the strongest single argument for the change and nobody has ever seen the number.** Under
greedy a retry is byte-identical, so S112 measured **0 of 3 rescued** and S120 watched the Kathmandu
`Nepal` leak ship through a gate that had fired and retried (seeds 836670 → 836672, identical output).
**Sampling makes every retry rail live for the first time on the shipping path** — the leak gate, the
viability gate, best-of-N. Expect `rescued` to become non-zero; **if it does not, that is a finding.**

### 3. Sameness — the stock phrases, and the instrument was FIXED for this
`tools/read_quality.py` now prints **the ranked shared phrases with their counts** rather than a count
of phrases above a fixed threshold. **The old row would have sunk this plan**: the same arm scored
**24 shared 5-grams at n=30 and 0 at n=12**, so three 10-game batches would have read clean on every
arm and we would have concluded the sameness was fixed.

- **Read the ranked list, not the integer.** At n=10, *"today i went to the"* in 4 of 10 games IS the
  finding.
- **The counts are NOT comparable across batch sizes** — the tool now says so on the row itself.
- Known Apple tics to watch: *"i felt a sense of"*, *"finally i went to the"*, *"about the history of
  the"*, *"i learned a lot about"*.

### 4. Free, and it needs no batch — what Apple's tics actually ARE
The corpus holds **485 Bonsai openers and 680 Apple openers**. Diff the top repeated 5-grams **between
backends** to separate *this model's* preferences from *what small models do*. It costs one script run
and it tells you whether a prompt fix is even the right lever.

### 5. The rows that must not regress
`ends_clean`, `words max` (greedy's 2,262-word tail), grounding (`named`, `fed items named`), and
`named a pin >5 km` — the composite carries `ROTATE`, so **its grounding win must survive the
composition**.

---

## THEN THE DECISION

**Changing the default re-attributes every future record.** If the read supports it:

- change `armRailsNamed(null)`, **keep `baseline` reachable by name**, and say in the record which
  arm every prior number was measured under;
- state the **bench/product divergence** explicitly — the bench keeps `deterministicSeed` for paired
  passes, the product does not;
- and note that the formal greedy-vs-sampled comparison was **n=12 paired (S117)** before this pass.

**If the read does not support it, that is equally a result** — and the fallback is `sampled` alone
rather than the composite, because it is the part with the largest independent evidence.

---

## IF THERE IS ROOM

- **The phone.** No Apple number has ever run on hardware. Install, replay a captured anchor list,
  diff against the simulator records. **Byte-identical ⇒ determinism transfers and the quality
  findings hold**; different ⇒ the paired-A/B method is simulator-only. Plus the real per-game cost
  and the thermal curve. **Needs the user and their device.**
- **The leak-provenance counter** (S120) — nothing separates a leak the FEED handed over from one the
  model RECALLED, so four sessions of *"every leak was fed verbatim"* rest on an unasked question. The
  records already hold both halves. **Validate both directions before publishing a number.**
- **The clue gate accepts an ungrounded retry** — it detects *named nothing fed* (9 of 21, then 9 of
  23) and keeps it anyway.

## WHAT NOT TO DO

- **Do not read the ladder batches as a paired comparison** — they are three independent draws.
- **Do not quote a sameness count across batch sizes**; read the ranked phrases.
- **Do not add a rail to mask a symptom** ([[feedback-rails-must-be-earned]]) — the length tail is a
  decoder problem, not a case for a cap.
- **Do not quote `good` across sessions**; only BROKEN has been stable.
- **Do not read a batch rate as a property of the arm** — one fixed arm gave 0/12, 0/12, 8/30, 1/30 on
  runaways. Pair on the anchor.
- **Do not run the guesser-eval** unless the user asks ([[feedback-guesser-eval-explicit]]).
