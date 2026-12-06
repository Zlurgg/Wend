# S128 kickoff — BRING ANDROID LEVEL, THEN PLAY BOTH AT ONCE

> **The shared engine is already common to both front-ends.** Since S111, `shared/` has taken 51
> commits and Android has every one of them — including S127's clue-drop instrument. What has
> diverged is **presentation and interaction**, because S114–S126 were an iOS arc.
> S127's read: [`session-127`](../../dev-logs/sessions/session-127-the-instrument.md) ·
> its prereg, **row 4 still UNREAD**: [`session-127-prereg`](session-127-prereg.md).

**STEP ZERO** — expect **799 tests, 0 failures**: **21 `androidApp` + 778 shared = 799**, and **769 of
the 778 run on Native** (9 are JVM-host only). *Say which number is which.* **Check the XML mtimes.**

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest --rerun \
          :shared:testAndroidHostTest --rerun :shared:iosSimulatorArm64Test --rerun
cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp \
  -destination 'platform=iOS Simulator,id=E3DE9F18-C106-40DB-89F9-BC19F7482F11' build
```

**And a step zero this session actually needs: RUN THE ANDROID APP.** Nobody has played it since
S124, and a passing `assembleDebug` is not a verified surface — that rule has now fired at S114,
S115 and S126. Do this before planning any port.

---

## 1 · THE DIVERGENCE, MEASURED — AND IT IS SMALLER THAN THE COMMIT COUNT

Four iOS commits have no Android counterpart, but **most of each one is `shared/` and Android
already has that half.** What is missing is the render/interaction half:

| shared capability | iOS uses | Android uses |
|---|---|---|
| `revealBounds` (the antimeridian camera fix) | **yes** | **NO** |
| `maskForbidden` / `MASK_BLOCK` (the mask) | **yes** | **NO** |
| `guessPathSegments` (the great-circle line) | yes | yes |
| `greatCirclePath` | — | yes |

⇒ **two concrete, checkable gaps, and both are player-visible:**

- **The mask does not render on Android at all.** The engine computes it (`hiddenPhrases`,
  `maskForbidden`, `masked_text` on the record); the Compose thread never asks. So an Android game
  prints the answer in the clear wherever the model names it — the exact failure the mask was merged
  at S125 to close, still live on one platform.
- **Android's reveal can still frame an antimeridian pair the long way round** — S125's 2,200 km
  miss shown as a 544° span. `revealBounds` is in `commonMain` with 177 lines of test behind it and
  the Compose map does not call it.

Plus **S115's playtest four**, which are pure interaction and were never ported: a grabbable split
boundary (`SplitHandle.swift`), map zoom controls, and the opener scrolled from its first line.

**⚠ THIS TABLE IS A SYMBOL GREP AND SYMBOL GREPS ARE BLIND** — an inline fully-qualified use or an
API needing no import does not show up (S111, and the rule is in CLAUDE.md). **Confirm each row by
running the app**, not by re-running the grep.

## 2 · WHAT "UP TO DATE" MEANS HERE, BECAUSE THE RULE SAYS IT IS NOT A PORT

**A NATIVE FRONT-END IS NOT A 1:1 PORT** (user, S114) — *share the MEANING of a state, never its
presentation; port only what a playtest asks for.* So:

- **Port the meaning of the two gaps in §1**, which are behaviours the engine already decided and
  one platform is ignoring. Those are not presentation choices; they are a front-end declining to
  honour a merged decision.
- **S115's four are presentation**, so they go through the rule: play Android first, and port the
  ones the playtest actually asks for. If the Compose split already works by drag, it needs nothing.

## 3 · THEN PLAY BOTH AT ONCE — AND NAME THE CONFOUND FIRST

**iOS runs Apple `SystemLanguageModel`; Android runs Bonsai.** There is no Bonsai route on iOS today
(`OpenerView` constructs `AppleNarrator` directly; CLAUDE.md's *"older iOS falls back to Bonsai"* is
the route table, not a build). So a simultaneous game **varies the front-end and the model together**
— *matched on one axis is not matched* (S112/S113/S120).

**What the comparison CAN answer:** layout, affordances, whether the board narrows, whether the
reveal reads, whether the mask lands, how the thread paces. **UX.**

**What it CANNOT answer:** anything about what Pip *writes*. A difference in clue quality, leak rate,
length or naming is the **model**, and reading it as a UI finding is the mistake this project has
made in the other direction four times.

**Remove the largest noise term anyway: play the SAME ANCHOR on both.** Place variance is the biggest
term by a distance (S112-close), and it is free to control here.

## 4 · THE ROW S127 LEFT UNREAD, AND IT IS CHEAP NOW

**Prereg row 4 — Apple vs Bonsai, per outcome.** S126 measured the drop at **4.0% Apple against 0.1%
Bonsai**, a ~40× gap with no cause on either side. S127 found Apple's side is
`unsupportedLanguageOrLocale`, **6 of 6, on Slovak and Polish anchors, while the OPENER on those same
anchors succeeded**.

**A Bonsai ladder batch answers whether the gap IS that refusal** — llama.cpp has no locale guard, so
the prediction is *Bonsai throws none of these and its 0.1% is something else entirely*. One batch,
and the instrument already ships on Android.

```sh
# the Android equivalent of tools/run_ios_arm.sh ladder — check what exists before writing one
```

## 5 · CARRIED FROM S127, UNTOUCHED

- **The demonym mask's compound mush — STILL NEVER COUNTED.** Franklin shipped *"I saw Native ███
  artifacts"* on `leaked: ['American']`; `Nature Park Bulgarka` flagged its own name. **Count it
  first.** Note this is now *doubly* worth doing: it is the surface Android is about to gain.
- **The opener's leak GATE still counts a shared language as a leak**, so an opener naming one is
  retried while its display is no longer masked. The row it could buy its win with is the opener leak
  rate itself, **31%**.
- **`looptrim` has no paired read** — `pass 30 <out> default looptrim`; safe to pair (three call
  sites, all display/record).
- **The served/dropped merge** — this batch served no refusal-adjacent row, so `'I was there.'` and
  the drops have still never been joined on real data.
- **Mixed attempt pairs are still unobserved in the wild** (prereg row 5) — 0 in a batch of twelve.
- **n≥30 concludes; n=12 steers.** Every S127 number is a steer.

## 6 · THE CONTEXT BUDGET — A NUMBER TO RE-OPEN, NOT PROSE TO CUT

S127 ran the carried test. **No section of CLAUDE.md duplicates a file that exists**, which is the
real test ([`session-close.md`](../../notes/session-close.md)); the byte count is only the proxy, and
the ≈40 KB target was set when there were 83 standing rules against today's ~149. **Re-open the
number.** *(And S127's own kickoff reported its size from memory and was wrong by 30% — measure it.)*
