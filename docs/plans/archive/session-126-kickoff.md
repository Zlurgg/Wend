# S126 kickoff — THE USABLE BUILD

> **The goal is a usable iOS build** (user, S125), so this session is ordered by **measured defect
> rate**, not by which arm is next in the queue. Every item ends in **ships / dropped / still open**.
> S125's read: [`session-125`](../../dev-logs/sessions/session-125-the-loop-nobody-could-count.md) ·
> S124's prereg is **still unconsumed** and still the live read for `path`/`askpip`/`seam`:
> [`session-124-prereg`](session-124-prereg.md).

**STEP ZERO** — expect **786 tests, 0 failures** (21 `androidApp` + 765 shared, **756 on Native**).
*(786 = 21 + 765. **Add them up.**)* **Check the XML mtimes.**

> **S126 correction — the arithmetic was right and the COMPONENT was wrong.** This line read
> *"777 = 21 + 756"*, which adds up perfectly: it took **756**, the **Native** count, and used it as
> the **shared** count. Shared is **765**; Native runs 756 of them because 9 are JVM-host only.
> CLAUDE.md's S125 state line had 786/765/756 right all along, so the two disagreed by exactly those
> 9 and the check that exists to catch a miscount could not see it. **ADD THE COMPONENTS UP names the
> operation; it does not name the operands** — say which number is which, or the sum re-derives the
> error. Measured green at S126 open: 21 + 765 = 786, 0 failures, 756 on Native, XML mtimes fresh.

```sh
./gradlew :androidApp:assembleDebug :androidApp:testDebugUnitTest --rerun \
          :shared:testAndroidHostTest --rerun :shared:iosSimulatorArm64Test --rerun
cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp \
  -destination 'platform=iOS Simulator,id=E3DE9F18-C106-40DB-89F9-BC19F7482F11' build
```

---

## 1 · WHAT IS ACTUALLY BETWEEN US AND USABLE

Measured, not impressions. **The S125 playtest lost 2 of 4 games and the corpus says that was an
unlucky draw, not a trend** — every rate below is FLAT from S111 to S125.

| defect | rate | instrument | state |
|---|---|---|---|
| **a leak reaches the player** | **31%** of openers — 368/1,187, 27–37% and flat | `leaked` in the pick key | **RE-AUDITED S126, HOLDS.** Partly by design (*prefer leaks to mush*), but see §3 |
| **a runaway >600 words** | **8%** — 95/1,187 | `words` | **RE-AUDITED S126, HOLDS.** `-arm looptrim` |
| **the opener repeats itself** | **10–12%**, offline recompute | `looping` — but only **3 corpus rows** carry the field | serialised at S125, so this batch is the FIRST that can read it directly. `-arm looptrim`, **needs its read** |
| ~~an empty or ≤8-word clue~~ → **a THIN clue** | ~~**~35%**~~ → **5.1%** of clue rows carrying words | `text` vs `fed_slice`, **wordless** rows excluded | **THE 35% WAS THE IMAGE CHANNEL** — see §4, diagnosed with a mechanism |

> **S126 re-audit — three of the four rows survived and the fourth was off by 8×.** Every number here
> was re-measured against the corpus before the session used it to order itself, because a priority
> table is a decision and *check the denominator before reading the number*. The leak and the runaway
> came back where they were. The thin-clue row did not: **258 of the 1,601 served clue rows carry NO
> WORDS AT ALL** — the image channel, so a word-count scan over every served row was
> reading a second channel as an empty first one — the exact failure S108's own rule names, in the
> session the image channel landed. Correct denominator: **0 truly empty, 68 thin of 1,343 = 5.1%.**
> `tools/read_thin_clues.py`. **The table is re-ordered by the corrected rates, and the thin clue is
> now the SMALLEST of the four, not the second-largest.**

**Nothing here is new damage.** The repeat rate was invisible for fourteen sessions because `looping`
was computed at S113 and never serialised. Assume the other three have the same shape until a counter
proves otherwise: **the defect you cannot count is not the defect you do not have.** *(S126: acting
on that suspicion is what found the 8× error — and note the third row is still in that state. The
`looping` rate is an offline recompute over stored text, not a read of the serialised field; the
batch running this session is the first that can read it directly.)*

## 2 · TWO BATCHES, BECAUSE THE SURFACES ARE DIFFERENT

**Do not run one four-arm batch.** Match the instrument to the surface — an opener batch cannot see a
clue, and a ladder batch is an expensive way to read an opener.

### 2a · `fresh looptrim 30` — the opener batch

The trim itself is deterministic and **was already read offline over 1,769 corpus openers** (inert
87%, fires 12%, after-trim median 155 words). **Do not re-measure that with a batch.** What a batch
must answer is the thing offline cannot: **the gate interaction.**

The trim now runs **above** both gates, so viability and the leak scan judge what the player will see.
Pre-registered rows:

1. **Does the viability gate fire more, and does it buy a real opener?** 41 of 214 corpus firings trim
   to under 60 words; those should now be caught and retried rather than served.
2. **The row this could buy its win with:** does the extra retrying push the **leak** rate up, or
   produce openers that name fewer fed items? Trading a runaway for mush is a loss (S121).
3. **Control:** on a non-looping opener the arm must be byte-identical to `default`. 87% of the corpus
   is that case, so a difference there is the arm reaching past its scope.

### 2b · `ladder` — the clue batch, `default` · `seam`

Whole games, because **the clue is the surface** and an opener pass generates none. **Never `pass`** —
it freezes `itinerary-context.json` upstream of the rung slice and reports both feed arms as flawless
nulls (S122). **Say out loud that it is unpaired.**

**`mask` MERGED INTO THE DEFAULT at S125** (user), so it is no longer an arm to run — it is the thing
being run. Two consequences:

- **`default` now changes the FEED**, because the mask switches the input strip off and hands the
  model a whole article. Every pre-S125 number was taken with the strip. This is the first batch that
  can see what that does.
- **The covered clue is now READABLE IN NORMAL PLAY.** *Is a covered clue playable* was unanswerable
  because `0 of 48` rows had ever carried a block and only a mask run could serve one. Any game now
  can. **It is the first thing to look at, and it shipped unread.**

`seam` still has **zero reads of any kind** and still changes the fed slice, so it stays its own arm.

## 3 · THE LEAK IS THE BIGGEST NUMBER, AND S125 FOUND ITS BEST ARGUMENT

San Francisco, played S125. The served opener says *"the **San Francisco** Maritime National
Historical Park"* with `leaked: []`, and the fed text shows why:

```
FED: "…which sailed between and various Asian Pacific ports"
FED: "…striking a submerged reef at the entry to Bay while inward bound…"
FED: "- San Francisco Maritime National Historical Park — The park consists of…"
```

**The input strip removed the town from the descriptive prose — leaving two broken sentences the model
copied onto the player surface — and left it standing in the handed item name three lines later.**
`detectLeak` strips handed names before scanning, so the scan read clean while the answer sat on
screen. **The excision paid the full cost and bought nothing.**

⇒ this is `mask`'s argument (*cover, don't delete*), and it is the second in-play case of the
handed-name swallow after S124's Oulu — **n=2, no longer n=1**.

## 4 · ~~THE EMPTY CLUE~~ THE THIN CLUE — **DIAGNOSED S126. STILL DO NOT BUILD.**

**There is no empty clue. There never was one.** `tools/read_thin_clues.py`, over 2,105 corpus clue
rows:

| the carried claim | measured S126 |
|---|---|
| ~35% of served clue rows are empty or ≤8 words | **5.1%** — 68 of 1,343 served rows that carry words |
| — | **0 truly empty.** The class is THIN, not empty |
| birthday at S111 (Bonsai → Apple) | **survives, and gets cleaner** — 0/717 Bonsai, 68/626 Apple (10.9%) |
| fed slice 142 vs 151 words | **confirmed** — 142 vs 150 median |
| TOWN 9% vs COUNTRY 2% | **confirmed** — TOWN 8.1%, COUNTRY 1.6%, REGION 2.4% |
| lead: refusal-adjacent minimal compliance | **2 of 68.** `'I was there.'`, twice |

**The 35% was the IMAGE CHANNEL.** 400 of the 1,540 served rows are image clues and **242 carry no
text by design**; a word-count scan over every served row read a second channel as an empty first
one. That is precisely **S108's own rule** — *a new channel's rows must leave the old reader before
its counters run* — failing in the session the image channel landed, which is also why the defect
appeared to be born at S108–S110. Take the image rows out and those three sessions are **0%**, and
the S111 line stands alone and unmuddied. ⚠ It is **still confounded** (front-end, harness and prompt
all moved at S111), so *the Apple route causes it* remains a lead.

**Read the 47 before calling any of them a defect.** *'I saw a mastodon skull.'* · *'Sacsayhuamán sits
at an altitude of 3,701 meters.'* · *'I ate Mopane worms and Seswaa.'* · *'I saw the golden-domed
Ukrainian Catholic church.'* These are **good clues that are short**, and two of them arguably leak.
**A length row is blind in both directions** (S121/S122) and this is the blind end of it. The
refusal-adjacent reading describes 2 rows of 1,140 — **0.18%**, not a class.

### What the corrected set exposes instead — a MECHANISM, not a lead

- **A retried clue is ~3× as likely to be thin** — **16.9% (38/225) vs 7.5% (30/401)**, z=3.63,
  **p=0.0003** — and the median falls **25 → 17 words**.
- **0 of 626 served rows carry a leak.** The leak gate is clean at this surface, so **every clue
  retry is fired by the NAMING bar, never the leak bar.**
- `MIN_CLUE_NAMED = 1`, and **30 of the 56 gated thin rows named nothing.** A short clue names fewer
  fed items ⇒ fails the bar ⇒ becomes `fallback` ⇒ **is served anyway** when the retry cannot beat it.

⇒ **THE THIN CLUE IS THE GATE'S OWN REJECT, HANDED TO THE PLAYER.** Not a generation failure, not a
supply failure, not a guardrail. The gate identifies these clues correctly and then serves them.

### Pre-registered, for whenever a fix is built — NOT this session

The obvious move (*prefer the longer candidate when both fail the naming bar*) is **best-of-N by the
back door**, the premise S122 re-opened and S89/S94 already reversed on cost. So, before anything:

1. **The row it should move:** thin rate among `attempts=2` rows, 17.1% → target ≤ the 6.3% baseline.
2. **The row it could buy its win with** (S121): the **leak** rate at the clue surface, currently a
   perfect 0/445. A longer kept candidate has more surface to leak from. **Any non-zero is a loss.**
3. **The row nobody would think to pre-register:** `named` on the served clue. If the fix raises
   length without raising naming, it bought words and not grounding — **a rising `named` count can
   still be a loss and so can a rising word count** ([[feedback-list-vs-story-5050]]).
4. **The control:** rows that passed on attempt 1 must be byte-identical. The change is inside the
   fallback branch and must not reach the 270 rows that never entered it.

## 5 · THE PLAYTEST — STILL ZERO READS, AND CHECK THE ARM FIRST

`path` and `askpip` have **never been read**. The S125 attempt ran on `default` because launching from
the icon drops the `-arm` — the same failure S123 hit on 10 of 10 records.

```sh
xcrun simctl launch <sim> uk.co.zlurgg.Wend -arm path-askpip
```

**Verify `arm_rails` in the record before reading a single game.** Both control rows are already
settled statically (S125) and need not be re-taken. Four rows need the player to CREATE them: a
>10,000 km guess, a Pacific-crossing reveal, and a rung where Ask Pip is tapped early and then dry.

## 6 · CARRIED

The Android fork — **not blocked, never an emulator**, a session after this one:
[`android-on-device-fork`](../android-on-device-fork.md) · Pip in the third person (3/49, needs a bar) ·
the handed-name swallow (n=2 now; the fix is selection, rejected S117) · best-of-N ·
**no Apple number has ever run on a phone.**
