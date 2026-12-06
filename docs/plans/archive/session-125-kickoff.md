# S125 kickoff — THE MERGE AND THE CLEAN-UP

> **S124 built three more arms and never ran a batch.** There are now **46 `-arm` names across 44
> branches and 43 distinct configurations**, and most of them are an archive nobody can read.
> **This session brings the best together and throws the rest away.** Read:
> [`session-124`](../../dev-logs/sessions/session-124-the-map-the-button-and-the-rung-with-no-rail.md).

**STEP ZERO** — expect **758 tests, 0 failures** (21 `androidApp` + 737 shared, **729 on Native**).
*(758 = 21 + 737. **Add them up.**)* **Check the XML mtimes** — an all-`UP-TO-DATE` pass reports last
session's results. Then rebuild and install; the arm list is new since any installed binary.

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest --rerun \
          :shared:testAndroidHostTest --rerun :shared:iosSimulatorArm64Test --rerun
cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp \
  -destination 'platform=iOS Simulator,id=E3DE9F18-C106-40DB-89F9-BC19F7482F11' build
```

**Two changes landed on the SHIPPING PATH last session and both move generation** — the region is now
in the opener's forbidden set, and the last guess is told the game is over. **Every Apple number taken
before S124 was taken without them.** Say so when quoting one.

---

## 1 · THE INVENTORY — what is actually alive

**43 distinct configurations is not 43 candidates.** The breakdown, before deciding anything:

| group | count | what to do |
|---|---|---|
| **already merged** — `DEFAULT` = sampling + `ROTATE` + `V11_NO_SHORT_NOTE` | 1 | it IS the merge of the three measured wins (S117/S119/S120), settled on two independent n=30 draws at S121 |
| **measurement scaffolding** — every `seeded-*`, `no-retries`, `home`, `t10`, `notloop` | ~20 | `deterministicSeed` is a BENCH setting and must never ship (a player would get the same day twice for one anchor). Keep only what a future paired A/B needs |
| **measured and rejected** — `nucleus`, `passedpins`, both placebos, `leakrank`, `menu-filter`, `floor`, `floor-trim`, `ban-plain`, `no-scoping`, `minimal` | ~10 | delete, or keep ONLY where a published number needs to stay reproducible — and say which |
| **live, unmerged** | 4 | `mask`, `seam`, `path`, `askpip` |

**`baseline`/`v11` stays whatever else happens** — it is the reproducibility anchor for every
pre-S121 number, and deleting it silently orphans the corpus.

## 2 · THE THING THAT DECIDES THE BATCH PLAN

**`path` and `askpip` CANNOT be read by a ladder batch.** One is a render; the other needs a person to
press it. A batch would report a flawless null for both and it would mean nothing — the same shape as
S122's inert `pass` arm reporting 30/30. **They are playtest-only instruments and the merge doc must
say so**, or someone will "read" them off a batch in three sessions' time.

That leaves exactly **two batch questions**, and they both touch the FEED:

- **`mask`** — the strongest candidate. Passed its first human read at S123, **0 rail misses in 30
  games**. But **a covered clue has never once been served** (0 of 48 rows carried a block), so *is a
  covered clue playable* is **unanswered, not answered**. That is the only thing between it and the
  default.
- **`seam`** — zero reads of any kind.

**They interact**, and that is why they cannot be one arm on the first pass: `mask` hands the article
over WHOLE (no excision) and `seam` marks its section boundaries. Both change the fed slice, so a
combined arm cannot say which did what.

⇒ **Suggested pass:** `default` (control) · `seam` · `mask` · and `mask`+`seam` only if the first
three come back clean and the budget allows. **Use `ladder` or `fresh`, never `pass`** — a
place-matched replay freezes `itinerary-context.json`, which is upstream of the rung slice, so an arm
that changes the feed comes back inert as a flawless null (S122). **Say out loud that it is unpaired.**

**Pre-register before running**, including the row each fix could buy its win with (S121):
[`session-124-prereg`](session-124-prereg.md) already holds `seam`'s.

## 3 · THE CLEAN-UP, AND THE ONE RULE IT MUST NOT BREAK

**A deleted arm is a number nobody can reproduce.** Before removing any branch, check whether a
published figure was taken on it — `arc-map.md` and the session files are the index. Where one was,
either keep the branch or move the figure's provenance into the arm's own doc.

Worth doing in the same pass:

- **`ArmRails` has 16 fields and several are dead** (`menuFilter`, `pinFraming`'s placebos,
  `displayWordCap` — the arc-map calls the last *"built OFF and now without a question"*, since the
  floor arm it was built to bound was rejected). Deleting a field is a bigger change than deleting a
  name: it moves the record schema. **Check what reads it first.**
- **`ArmRails.label`** grows a token per field and every batch status line carries it.
- **THE CONTEXT BUDGET HAS DRIFTED AND THIS IS THE SESSION FOR IT.** Target is **≈40 KB** for
  CLAUDE.md + the `@`-import ([`session-close.md`](../../notes/session-close.md)). S120 measured **39.0
  KB**; it is **46.4 KB** now (40.6 + 5.9), and S124 took it *down* by 1.0 KB rather than up — so the
  drift is four sessions old, not last session's. **Standing rules are 25.7 KB of the 40.6** — 63% of
  the file, 150 rules. S120 deliberately refused to compress them further (at a 116 B mean the
  trailing clause is what makes a trigger recognisable, and the derivations are already in
  `lessons.md`), **so the win is unloading a CATEGORY, not shortening prose** — which is exactly what
  S106 and S120 both did. Find the next category.
- **The three S123 leftovers nobody has touched**: a covered clue never served, **17 of 48 served clue
  rows ≤8 words or empty** (the biggest clue defect in the corpus, supply-side not decoder), and Pip
  in the third person, 3 of 49.

## 4 · CARRIED, AND NOT FOR THIS SESSION

The Oulu repetition loop — one case, no lever, Apple exposes no repetition penalty · the handed-name
swallow (*Oulu* inside *Oulu Castle*, `leaked: []`), a DETECTION fact whose fix is selection and
selection is rejected under *prefer leaks to mush* · best-of-N · **no Apple number has ever run on a
phone.**

## THE DEFAULT, FOR THE RECORD

`armRailsNamed(null)` is **sampling + `ROTATE` + `V11_NO_SHORT_NOTE`** since S121, with
`maskAnswerTerms`, `leakSeverityGate`, `guessPathLine`, `clueOnDemand` and `sectionSeam` **all OFF**.
`baseline` and `v11` stay reachable by name, and **every Apple number before S121 was taken on
`baseline`** — say which arm when quoting one.
