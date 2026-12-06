# S127 kickoff — MAKE THE UNCOUNTABLE COUNTABLE, THEN FIX WHAT THE PLAYER SEES

> **Still aiming at a usable iOS build.** S126 re-measured the defect table before using it and found
> the second-biggest number was **8× wrong**; what is left is three real defects, one of which
> **cannot be diagnosed at all until an instrument exists**. Every item ends in **ships / dropped /
> still open**. S126's read:
> [`session-126`](../../dev-logs/sessions/session-126-the-usable-build.md) ·
> S124's prereg is **still unconsumed**: [`session-124-prereg`](session-124-prereg.md).

**STEP ZERO** — expect **791 tests, 0 failures**: **21 `androidApp` + 770 shared = 791**, and **761 of
the 770 run on Native** (9 are JVM-host only). *Say which number is which — S126's kickoff added up
perfectly and used the Native count as the shared count.* **Check the XML mtimes.**

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest --rerun \
          :shared:testAndroidHostTest --rerun :shared:iosSimulatorArm64Test --rerun
cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp \
  -destination 'platform=iOS Simulator,id=E3DE9F18-C106-40DB-89F9-BC19F7482F11' build
```

---

## 1 · THE TABLE, RE-AUDITED AND RE-ORDERED

| defect | rate | state |
|---|---|---|
| **a leak reaches the player** | **31%** of openers — 368/1,187 | re-audited, holds; partly by design |
| **a runaway >600 words** | **8%** — 95/1,187 | re-audited, holds; `looptrim` unread |
| **the opener repeats itself** | **10–12%** | offline recompute; **one batch has ever serialised it** |
| **a clue drop — every attempt blank** | **4.0%** Apple, **0.1%** Bonsai, **100% TOWN** | **§2 — no instrument** |
| ~~a thin served clue~~ | ~~5.1% (68/1,343)~~ | **DROPPED at S126 close — see below** |

**THE THIN-CLUE FIX IS DROPPED, AND THAT IS A DECISION, NOT AN OMISSION.** Reading all 68 leaves
**2 of 1,343 = 0.15%** genuinely broken, and **all four candidate mechanisms fail their own risk
row** — the table is in [`lessons.md`](../../notes/lessons.md) under *S126 — the thin clue needs no fix*.
**Do not rebuild it from the 5.1% figure.**

**The two clue rows were one budget and are now one QUESTION** — §2 owns both sides. `seam` moved four
thin clues into three extra blanks and the total did not change. Do not fix one and report a win.

## 2 · THE ONE THING TO BUILD: SAY WHY A CLUE PRODUCED NOTHING USABLE

**This is instrumentation, not a behaviour change, and it is the session's first commit.**

```kotlin
val raw = try { narrator.clue(sys, userMsg, seed = seedBase + n).text }
          catch (t: Throwable) { Log.w(TAG, "Clue attempt $n failed…", t); null }
val text = raw?.let { … }?.takeIf { it.isNotBlank() } ?: continue
```

A **throw** and an **empty string** become the same `null`, and the drop row is written *"every
attempt came back blank"* — which is not a measured reason, it is the `else` of *did anything leak*.
So a guardrail refusal, a context-window error and an empty completion are **one row on disk**.

Record, at that boundary: **threw** (with the throwable's type and message) / **returned empty** /
**blank after normalisation**. Only then is *is it the guardrail?* answerable — and S123 already found
the guardrail shipping as the persona (*"I'm just a bot"*, 4 of 48), so the hypothesis is live and
currently untestable.

**Pre-register the read before the next batch:** the split of those three across ~36 corpus-rate
drops, and whether the TOWN concentration survives the split.

### And it owns the thin clue's remainder too (S126 close)

`'I was there.'` served, and *every attempt came back blank* dropped, are **the same suspected
behaviour landing either side of a threshold** — refusal-adjacent minimal compliance, the class S123
caught shipping as the persona. Both are Apple-only and both concentrate at **TOWN**. So the read is
one read, not two:

- **served** rows whose text is refusal-adjacent (`'I was there.'`, `'I'm just a bot'`), currently
  **2 of 1,343**, and
- **dropped** rows, once the boundary says whether the model **threw** or **returned empty** —
  currently **36 of 898 on Apple against 1 of 964 on Bonsai**.

**If the instrument shows the drops are refusals, the two are one defect with one fix and a 4% rate.
If it shows they are empty completions, they are a decoder problem and the served rows are unrelated.**
Nothing can choose between those today, which is the whole reason §2 comes first.

## 3 · WHAT THE PLAYER SEES — TWO VISIBLE DEFECTS, NEITHER MEASURED

Both are **mush**, which is the enemy the mask exists to prevent.

- **The demonym mask makes mush on compounds.** Franklin (Pennsylvania) shipped ***"I saw Native ███
  artifacts"*** on `leaked: ['American', 'Američan']`; `Nature Park Bulgarka` flagged **its own name**.
  A rail built on word tokens cannot see a compound (S100). **Count it first** — nobody has.
- **The opener's leak GATE still counts a shared language as a leak**, so an opener naming one is
  retried while its display is no longer masked (S126 fixed the mask only). Freeing it in
  `forbiddenPhrases` moves `leaked` across **every arm in the corpus** and the input strip with it.
  **The row it could buy its win with is the opener leak rate itself, 31%.**

## 4 · THE TRIM STILL HAS NO READ, AND ITS BASELINE MUST BE RE-TAKEN

`fresh looptrim 30` fired **once in thirty**, and it cannot be read against S125's `fresh-default-30`
because **that batch predates the mask merge** — the two differ by the trim *and* the feed.

**`loopTrim` touches nothing upstream of generation** (verified: three call sites, all display/record),
so unlike `seam` it is safe to pair. Use **`pass 30 <out> default looptrim`** — one fresh draw, both
arms replayed over it, place variance removed. At a ~12% firing rate expect ~4 discordant pairs, so
**say out loud that the gate-interaction rows stay underpowered** and read the trim's *behaviour when
it fires*, not a rate.

**Control row 3 needs no batch** — settled statically at S126, 0 and 0 over 1,774 openers.

## 5 · THE PLAYTEST — AND VERIFY THE PIXELS, NOT THE BUILD

S126 shipped **two UI changes that compiled, passed 791 tests, and changed nothing on screen**. A
passing build is not a verified surface (S115, and again here).

- **`-play` starts a game with no human tap**, and `-maskdemo`-style fixed-content scaffolding is how
  to check a render deterministically — the mask only fires when the model names the answer, so
  waiting on the draw is an unbounded gamble (7 launches, 0 masked openers).
- Four rows still need a human to create them: a **>10,000 km guess**, a **Pacific-crossing reveal**,
  and a rung where **Ask Pip is tapped early and then dry**.

```sh
xcrun simctl launch <sim> uk.co.zlurgg.Wend -play -arm default
```

**Valid arm names are `default`, `seam`, `looptrim`, `baseline`, `v11`, `seeded`** — `path` and
`askpip` were retired at S125 and **an unknown name is fatal**, not a silent fallback.

## 6 · CARRIED

**⚠ THE CONTEXT BUDGET IS OVER AND NOBODY HAS RUN A PASS SINCE S120.** Measured at S126 close:
**CLAUDE.md 40.7 KB + this kickoff 6.0 KB = 46.7 KB controlled** against a ≈40 KB target (S120 left
it at 39.0). `MEMORY.md` is 6.9 KB and is *watched, not capped* — cutting it means forgetting an
instruction. **The byte count is only the proxy; the real test is *is any section a copy?*** — run
that test, and if it passes, re-open the number rather than pruning prose
([`session-close.md`](../../notes/session-close.md)). The standing rules are an accumulator by design and
S126 added three.


`seam` (relocates the failure; short batch, unpaired) · the Android fork, **not blocked, never an emulator**
([`android-on-device-fork`](../android-on-device-fork.md)) · Pip in the third person (3/49) · the
handed-name swallow · best-of-N · **the resident-register slip is ACCEPTED at 0.6% — do not re-open**
· **no Apple number has ever run on a phone.**
