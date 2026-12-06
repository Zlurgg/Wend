# S124 — the pre-registered read for `path`, `askpip` and `seam`

> **Written before any of the three has been played.** That is the whole point: a row decided after
> the batch is a row chosen to fit it, and this arc has three separate cases of a fix buying its win
> on a row nobody registered (S121's floor arm passed its primary row and tripled runaways).
>
> All three are **built, tested, left OFF** ([[feedback-no-change-on-one-finding]]). None is on the
> shipping path; `armRailsNamed(null)` is unchanged and every prior number still reproduces.

**Launch:** `xcrun simctl launch <sim> uk.co.zlurgg.Wend -arm path` (or `askpip`, or `seam`).
**Tapping the app icon does NOT carry `-arm`** — check `arm_rails` in the record before reading a
played game. S122 lost a game to this and S123 found 10 of 10 prior records on the wrong arm.

---

## What is common to all three

**Each arm is `ArmRails.DEFAULT` plus exactly one switch**, so a playtest of one is a playtest of the
shipping arm plus that switch. `deterministicSeed` is deliberately **off** on all three: it is a
measurement setting that makes a sampled A/B legible at n=12, and none of these is read by a paired
byte-diff — two are player-surface changes the model never sees, and the third's control row
whitespace-normalises. Leaving it on would also hand a playtester the same day twice for one anchor
(S121).

**Two of the three cannot move a generation at all**, and that is their control row:

| arm | control row | how it fails |
|---|---|---|
| `path` | every generated string identical to a `default` run | the arm reached past the map |
| `askpip` | same | the arm reached past the button |
| `seam` | fed slices differ **only in whitespace** | the arm reached past the separator |

`seam`'s control is checked by a unit test as well as on the batch
(`UpperRungTest.the seam changes the separators and NOTHING else`).

---

## 1 · `path` — the great-circle line

**The question is human and no counter answers it:** *does the player understand the direction?*

**What is drawn.** `greatCirclePath` samples the route with `destinationPoint` along
`bearingDegrees` — the same number the arrow already uses, so the line and the arrow cannot disagree
— split at the antimeridian so the renderer never streaks a line back across the map.

**WHERE it is drawn, and this is a rail rather than a detail.** `guessPathSegments` requires **both
pins**, and the answer pin exists only on the reveal. A path drawn to a hidden answer would hand over
the exact spot: an arrow gives a direction, a line gives the destination. So the path explains the
arrow **retrospectively**, at the moment the player finds out that north really was the way. Showing
it during play is not a smaller version of this feature; it is a different one, and it leaks.

**Pre-registered rows.**

1. **The read:** on a near-antipodal reveal, does the curve make the earlier north-pointing arrow
   make sense? Play at least one game whose closest guess is >10,000 km away, or the arm has not been
   exercised at all — a short path is a straight line and shows nothing.
2. **The row the fix could buy its win with** (S121's rule): **does the line bury the pins?** On a
   world-scale reveal it can run half the globe. If the reveal reads as *a line* rather than as *two
   pins and a line*, the arm has cost more than it bought. Judge the reveal screenshot, not the line.
3. **Antimeridian:** any Pacific-crossing reveal must show two arcs meeting at the map edges and
   **no** straight streak across the middle. A streak means the split failed on a real coordinate
   pair that the unit tests' fixtures did not reach.
4. **Control:** the record's generated text is untouched.

**Not measured, and named rather than tuned away:** whether a path drawn *during* play would help
more. It would leak, so it is not a variant of this arm.

## 2 · `askpip` — the button that has never once been live

**The question is human:** *does having it change how the rung is played?*

**What was actually wrong.** `clueAvailable` is *a guess was spent at this rung that no clue
answered*, and `serveRungClueIfDue` answers every miss immediately — so the counters are level at
every moment a player could tap and the condition **can never be true**. The label has read "No clue
waiting" for the whole game since S98. Neither rule is wrong; together they leave nothing.

**What ON costs** (user's choice of the three): pressing spends **the rung's clue budget only** —
`cluesAtRung` rises, `guessesAtRung` does not. The gate drops the `guessesAtRung` term and keeps the
`GUESSES_PER_RUNG` ceiling, so a rung still deals at most the slices it always dealt. **This cannot
become a dispenser**; the risk is the opposite one.

**Pre-registered rows.**

1. **The read:** does the rung get played differently — asked for early and then guessed, or held?
2. **The row the fix could buy its win with:** **does the player empty the rung and then have
   nothing?** Reading all three slices in ten seconds with every guess unspent is the failure mode of
   the costing that was chosen, and it is the reason the other two were on the table. Watch for a
   rung where the clues are gone and the guesses are not.
3. **The button goes dark honestly when the pool is dry** — the `queuedClueHere` half, untouched.
   A live button with nothing behind it is a defect regardless of the read above.
4. **Offline:** `clue_index` and `wait_ms` already separate an asked-for clue from a served one, so
   the split is computable without watching.
5. **Control:** the record's generated text is untouched.

## 3 · `seam` — the fed slice that welds across sections

**Measured first, before the switch was built**, which is the order the kickoff asked for.
`tools/read_sections.py` over the recorded corpus:

| | |
|---|---|
| upper-rung fed slices spanning **≥2 sections** | **652 of 654 — 100%** |
| modal case | **three** sections |
| slices that ever fed **one** section | **2**, both in session-108 |
| stable across sessions | S102 → S123, every row 95–100% |

So this is **the architecture, not a regression**. One Provo COUNTRY slice, in order: *"The variety
of restaurants throughout the U.S. is remarkable."* (Eat) → *"much of the contiguous U.S. has
climates ranging between subtropical…"* (Climate) → *"Meetup.com is the most popular website listing
many of these groups"* (Talk) → *"Its only land borders… are shared with Canada"* (Understand). Four
topics, no seams, presented as one description of one thing.

**What ON does.** Each section's window becomes its own line. **No words are added** — not a heading,
not a bullet. A heading is a token that can be recited onto a player surface; a bullet invites list
mode, which is what a runaway IS (S113). A line break is the weakest mark that still says *these are
separate* ([[feedback-levers-are-partial]]).

**Pre-registered rows.**

1. **The primary read is the ski-fields clue.** Sydney/Parramatta, REGION rung: *"There are ski
   fields in the Snowy Mountains."* — fact-checked TRUE, fed verbatim, and it steers the player at
   alpine NSW for a warm September day in suburban Sydney. Does a clue still state of the region
   what belongs to one place inside it? Hand-read every REGION clue; there is no counter for it.
2. **Register.** Three anchors carried the same non-Pip encyclopedia voice (Luxembourg's *"under the
   control of the Habsburg family"*, Fox Glacier's *"Gillespies Beach is a black sand/quartz pebble
   beach"*, and the ski fields). Does any of that move? A pattern across three anchors is worth a
   row; it is not yet a finding.
3. **The row the fix could buy its win with:** **does the seam thin the feed?** `capAtSentence` cuts
   at a sentence and the newline costs exactly one character, so the slice length must not move —
   but if a seam makes the model treat each line as a separate short task, the failure would be
   S99's, *a thin surface makes the model write MORE and reach past what it was led with*. Watch
   clue length and invention, not just the weld.
4. **Control:** fed slices differ from `default` **only in whitespace**. Anything else and the arm is
   reaching past its scope. This is the first row to read.

**Do NOT fix the clue prompt's own unenforced rule in the same pass.** *"Never state of the region
what belongs to one place inside it"* is real and it is unenforced, but fixing the prompt first would
hide whether the FEED was the cause — which is exactly what the kickoff said to avoid.

**And `seam` cannot be read by `run_ios_arm.sh pass`.** `pass` replays a frozen
`itinerary-context.json`, which is upstream of the rung slice, so an arm that changes what the model
is fed comes back inert as a flawless null (S122). Use `ladder` or `fresh`, and **say out loud that
it is unpaired.**
