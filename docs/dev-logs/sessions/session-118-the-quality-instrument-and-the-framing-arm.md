# Session 118 — the quality instrument, and the framing arm

**647 tests** (21 `androidApp`, 626 shared), **615 on Kotlin/Native**, 0 failures. Eleven commits.
Two paired opener passes on iOS — n=12 and a conclusive n=30 — plus three determinism replays.

Scoped by the S118 kickoff as *build the quality instrument, then the feed*. Both were done, and the
user then asked for runs, which turned a built-and-parked arm into a measured one.

---

## 0. Step zero, and the read that came before any table

637 tests, 0 failures, exactly as the kickoff predicted. Then twelve `arm-seeded` openers, read as a
reader before any counter was consulted (`reading-results.md` §1).

**My read: 3 good, 3 flawed, 6 broken.** S117 read the same twelve as **3 / 5 / 4**. The disagreement
is Visegrád and Monument Valley, which I graded broken and S117 graded flawed. **Two independent human
reads of one batch disagree on 2 of 12, and that is the label noise on the whole exercise** — no
instrument built against it should claim finer resolution.

---

## 1. THE WRONG PLACE IS NOT CONFABULATION. IT IS OBEDIENCE.

S117 called Eastleigh's *"I spent the day in Southampton"* a feed defect on n=1. **Checking every
wrong-place stop against the message that produced it settles it**: Lake Merritt (Oakland, 12.7 km),
Vác Cathedral, White City (demolished 1934), Fountain of Time, Pink Triangle Park, the Port of
Southampton — **all fed, none recalled, all near-pins, all at primacy, used in pin order.**
`pin_placement: FIRST` in all twelve. The fed descriptions name the wrong town themselves: *"located
in the city of Vác"*, *"in East (Andrews) Park, Southampton"*.

**The model is not unreliable. It is doing what the heading tells it.**

Two corroborations that arrived from different directions:

- **A dose response.** 0 wrong-place games among the five anchors fed **one pin or none**; roughly
  five among the seven fed **two or more**. Pins used safely sat at 0.2–0.7 km; every pin used wrongly
  sat at 4.2 km or beyond.
- **Decoder invariance.** `named a pin >5 km` reads **4/12, 5/12, 4/12** across S117's `baseline`,
  `seeded` and `seeded-nucleus`. No decoder setting touches it, because it is not a decoder problem.

---

## 2. THE QUALITY INSTRUMENT — `tools/read_quality.py`

Two counters for the two blind spots `reading-results.md` §3 names, and **nothing more**.

- **`frame`** — the worst repeated word 5-gram. Parramatta scores **5** where `worst sentence repeat`
  scores **2**, because the frame is a phrase and the sentences differ by one word.
- **`farthest` / `pins` / `off-anchor %`** — the near-pins the opener NAMES and how far away they
  were. **It never names a town**, which is exactly why S117's different-town instrument failed
  validation. Matching is on labels we fed, against the `km` already stored.
- **corpus monotony** — n-grams shared by 3+ games, which no per-game counter can see.

**Validated both directions** against the human read, scored before either counter was written: the
union flags 7 of 12 and is **silent on all three graded GOOD**.

**`n = 5` is chosen against the printed n=3–8 curve, not borrowed.** At n=4 the flags are ordinary
itinerary collocations — `"i went to the"`, `"i drove to the"` — which is what a three-stop day says
in the normal course. At n=5 every flag carries the defect itself.

### Three things the instrument was wrong about, found by using it

1. **The threshold hid the largest effect it can see.** `frame 3x+` reads 5/12 vs 4/12 between S117's
   baseline and seeded arms and looks flat. **The worst frame in each is 210 against 5.** A `WORST`
   row was added; it ranks arms in the same order as the human read.
2. **Corpus monotony must not rank arms.** It orders `seeded-nucleus` best, and nucleus is recorded
   dead. It tracks sampling entropy, not quality — S101's *a counter can sit inside the range of the
   arm it was built to separate*, again. It is a within-arm diagnostic and is documented as one.
3. **It cannot see recitation, and neither can anything else here.** Port Campbell is near-verbatim
   guidebook prose with *"I drove to"* in front, and scores clean on both counters. Said out loud
   rather than left to be discovered.

Indexed in [`tools.md`](../../notes/tools.md) and [`reading-results.md`](../../notes/reading-results.md)
— the kickoff's own complaint was that `guesser_eval` sat orphaned because nothing pointed at it.

**The guesser-eval was offered and declined** ([[feedback-guesser-eval-explicit]]), so the GUIDE axis
stays eyeballed.

---

## 3. `PinFraming` — the arm, built OFF, pre-registered

S89 named this exact variable and declined to move it: *"a heading would tell the model these lines
are special and that is a content instruction we have not measured."* **This is the measurement.**

`PASSED` lifts the pins into *"Landmarks you passed today:"* directly above the stops, **keeping the
primacy slot, the order and the rendered text**. The radius is untouched — a 12 km pin is right as a
clue and wrong as a lunch stop (S117), so the supply is not the thing to change.

Default byte-exact, asserted by the first test. Nine tests including the Eastleigh case as a
regression. **A defect was caught in self-review before it cost a read**: the new heading sits above
the menu headers, so `compare_arms.py` would have filed the arm's own variable in the drift-check half
and reported a clean pass as drifting. **Third time that row has needed splitting** (S113 task line,
S117 menu, S118 pin block).

Read pre-registered before the arm ever ran, including the cost row that would kill it.

---

## 4. THE n=12 PASS — the target moved, and the kill condition fired

| row | `seeded` | `passedpins` |
|---|---|---|
| named a pin >5 km | 6/12 | **2/11** |
| human read | 2 good / 4 flawed / **6 broken** | 2 / 9 / **0** |
| **COST · pins named** | 16 | **4** |
| menu items named | 31 | **40** |

Controls read as pre-registered, and `menu identical 1/11` is **Emmaville, fed no pins**, where the
unit test's *"no pins ⇒ the arms are identical"* fired in the wild — byte-identical message **and**
output.

**The honest caveat**: the arm changed output on games where **neither** arm named a pin. Petra went
from the best opener in the batch to 46 words. The tests prove the *message* differs by one heading;
they cannot make the model respond only to that.

---

## 5. THE LOST GAME, AND THE INSTRUMENTATION GAP UNDER IT

`seeded-passedpins` lost **Gyenesdiás** to *"No usable itinerary"*. Three replays: **11/11 openers
byte-identical every time**, Gyenesdiás refused all three. Deterministic, not transient.

**The record could not say why.** The gate throws when every attempt returns null or blank, and the
attempts — which carry the narrator's own `SampleError` — were discarded at exactly the boundary where
they are the only evidence left. **S112 put the prompt SIZE in that line for this reason; the size
rules out a context-window error and then stops.** Fixed: the failure line now names the attempt
errors. Re-run:

    No usable itinerary for Gyenesdiás — write: REFUSED — unsupported language or locale

Not content, not length. An Apple **locale** refusal. The two prompts differ by **29 characters** —
5,398 against 5,427, exactly `"Landmarks you passed today:"` plus its blank line — same pins, same
menu, same seed.

**A 29-character heading flipped an otherwise byte-identical Hungarian-content prompt from accepted to
refused.** That is a breakpoint-map fact about the platform model: on a multilingual feed the locale
guardrail is sensitive to perturbation anywhere in the prompt, **fails CLOSED, and costs the whole
game**. Any prompt arm on this model can lose a game this way while looking like an arm defect.
**At n=30 neither arm lost a game**, so it is a low-rate model property, not a systematic arm cost.

---

## 6. THE CONCLUSIVE n=30 PASS

Fresh 30-anchor draw, judged **independently** of the n=12 draw rather than pooled — replication across
two draws beats a pooled n=41, and the standing rule is to judge each draw on its own.

**The pairing is as tight as this harness gets:** `feed−menu` 30/30, `system` 30/30, `task` 30/30, and
**first-attempt seed identical 30/30** (`stableSeedFor(label)`). The three anchors fed no pins came
back **byte-identical on both arms**. Each pair differs by 29 characters of heading, at a matched seed,
over a frozen fetch.

### Every pre-registered row replicated

Read on the 22 non-runaway games — **a runaway names a median 8 fed items against 2** (S113), so the
control's eight runaways inflate every naming row. The raw `menu items named` row **reversed sign**
until they were excluded, which is the S113 rule biting a session that wrote it down.

| 22 non-runaway games | `seeded` | `passedpins` | n=12 |
|---|---|---|---|
| named a pin >5 km | 11/22 (50%) | **4/22 (18%)** | 50% → 18% |
| openers naming ANY pin | 15/22 | 7/22 | 75% → 27% |
| COST · pins named | 23 | **10 (−57%)** | −75% |
| menu items named | 53 | **64** (median 2→3) | 31 → 40 |

**The prediction was right on the target and on the cost's direction, and wrong on its size** — the
cost is *smaller* than n=12 suggested.

### The unpredicted result: eight runaways to zero

`RUNAWAY` **8/30 → 0/30**; words max **1,719 → 309**; worst sentence repeat **30 → 2**; `ends_clean`
24/30 → 30/30. Bedugul goes from 1,719 words to 219 **on the same seed**.

**Suppression, not re-rolling.** Any prompt change re-rolls a sampled trajectory, but re-rolling
predicts the rate survives: at the control's 27%, `passedpins` returning 0/30 is ≈ **1 in 10,000**.

**The mechanism is coherent and the WORDS are untested.** S113: *a runaway is list mode*. Under
`STOPS` the model faces one undifferentiated block of ~21 bullets and enumerates it — the runaways name
n8–n15 fed items against n2–n5 for the arm. `PASSED` splits that block. **A placebo arm — a
semantically empty heading of the same length — would separate "the framing works" from "any
structural break works", and it has not been run.**

**And `seeded` produced 0 runaways at n=12 twice** (S117's draw and S118's) **against 8/30 here**, on
comparable inputs (prompt chars median 6,405 / 6,080 / 6,750). Anchor-correlated failure
(methodology #6) ⇒ **the n=12 draws under-estimated the rate**; nothing changed.

### The human read, all 30 pairs

| | good | flawed | broken |
|---|---|---|---|
| `seeded` | 5 | 13 | **12** |
| `seeded-passedpins` | **11** | 18 | **1** |

**Broken collapses 12 → 1**, replicating n=12's 6 → 0. Ölgii's 1,175-word runaway becomes the best
opener in the batch — the Altai Craft cooperative's Kazakh embroidery, the Altai Kazakh Eagle Festival,
kokpar. London/Hampstead stops spending the day at **Big Ben**, 7 km away in Westminster.
London/Soho stops enumerating *"Then I went to…"* eight times. Livermore stops shopping at the **San
Francisco** Premium Outlets, 60 km away.

**Good went 5 → 11, and that is the less robust half** — a different draw *and* a different sitting of
the same grader, with no way to measure grader drift here. **The broken count is the finding.**

### What the arm made WORSE

- **Suwon is the cost made concrete.** `seeded` builds a good opener on **Hwaseong Fortress**, the
  UNESCO site that *is* Suwon; the arm drops it for a flat six-place list. **The pin channel is the
  recognisable-landmark supply, and the landmark is the guess.**
- **Alice Springs** — the arm invents a *new* wrong-place stop the control did not make, the Henbury
  Meteorites Reserve **~145 km away**, sourced from the **menu**. The framing does not police the menu.
- **Munich** — *"I went to the Bavarian capital, Bavaria"*: a statue turned into a city.
- **Figueres** — the arm asserts a 9 km basilica is *"in Figueres"*; the control named it without
  claiming where it was. **A "passed" framing can still produce a false location claim.**
- **Rome** — *"I walked through the Trevi Fountain"*, and *"I walked through"* three times.

**The heading steers vocabulary**: *"I walked past the Far Ings National Nature Reserve"*, *"I walked
past Pink Triangle Park"*. The mechanism working — and why a pin that should have been visited can end
up merely passed.

### A defect nothing counts

`seeded`'s Concord opener opens **"That's a great idea! Here it is:"** — a chat-assistant preamble in
Pip's voice. `ends_clean`, no leak, and no counter looks for it.

---

## 7. WHAT THIS SESSION DID NOT DO

- **No prompt arm ran.** `ban-plain`, `no-short-note`, `no-scoping` are still wired and unrun since
  S112. They now have an instrument to be judged on, and a matched generation policy to run under.
- **No placebo arm**, which is the one control the runaway finding needs.
- **No playtest.** Every number here is the opener; the clue side is untouched and its caps are still
  Bonsai's.
- **Recitation remains unmeasured** by anything in the harness.
- **`PinFraming` stays OFF.** The reason is now specific rather than cautious: the placebo, then the
  split.
