# Session 68 — Recorder gap fix → the proper interactive playtest → clues unlock on country-match

**One line:** Fixed the recorder blind-spot (the country phase is now legible offline), then ran the owed
interactive playtest across ~18 games — which produced the session's real finding: **E2B clues are
country/region-level at best (and can hard-leak the town at worst), so the S65 "freed clues = post-win
town-narrowers" premise does not hold on E2B.** The town-hunt runs on the arrow + warmth (geometry), not
clues. Built two small changes off the read (clues unlock on country-*reach* not country-*win*, so a giant's
right-country/wrong-state guess gets help mid-hunt; the postcard moved into the opener as an always-visible
visual break) + dropped "Follow the arrow" copy. **Direction set (user): clues' real home is a
responsive-hint-on-guess — that's S69.**

## What was built

### (b) Recorder gap fix — first, so the read is legible
The guess record's `matched` = `result.isCorrect` = the 25 km **bullseye only**; the country-win phase and
Pip's voiced verdict were unserialized → the whole country phase was invisible offline (S67's blind spot).
`GuessRecord` now also logs, per map-pin guess: `reached_win`, `country_won` (cumulative after the guess),
the resolved `guess_label` / `guess_country_code` / `guess_region` from `lookupPoint`, and Pip's `verdict`
text (the S69 hint will land in this same field). Implemented as a **synchronous add + async patch** — the
geometry-immediate fields land at commit, the reverse-geocode + win-tier + verdict patch the same list entry
by index when the coroutine resolves (so a guess is still recorded if the async is cancelled). Legacy
text-guess path leaves the new fields null. Two serialization tests, no prose asserts
([[feedback-dont-unit-test-prompt-prose]]). Validated immediately on the playtest pull — the country phase
read cleanly (right-country / region / verdict per guess).

### (a) The interactive playtest — ~18 games (2 pulls), the owed phases finally exercised
Round 1 (10 games, incl. USA/AU giants). Round 2 (8 games) on the mid-session build (clue-unlock +
image-in-opener). Findings drove three small builds:

- **Clues unlock on country-*reach*, not country-*win*.** New `GameState.countryReached` (= ever guessed the
  right country by ISO code), split from `countryWon` (the real win = region for a giant). `askForClue`
  gates on `countryReached`; the arrow stays gated on `countryWon`. So a giant's right-country/wrong-state
  guess now opens the "Ask Pip" clues **during** the hard region-hunt instead of after it — the fix for the
  Chicago/Boston loss (right country ×3, clues stranded, pure km dartboard). *(Mechanism verified in code +
  tests; a giant clue-reveal was still not exercised live — the user didn't press Ask Pip on Minot.)*
- **Postcard moved into the opener** (user call). It was a blurred/gated "Ask Pip" photo-clue (S62); now it's
  shown **always, unblurred**, slotted after the first opener paragraph as a visual break — "if it gives it
  away that's fine." Removed from the clue rotation (`startPrefetch` no longer enqueues it, `totalLensRounds`
  drops the +1), `toChatItems` inserts it, reveal no longer appends it.
- **Dropped "Follow the arrow" copy** — the ↑ is drawn in the bubble; the words are redundant.

279+ tests green throughout; each change built + installed for the next round.

## The read — findings

### THE finding: clues are country-level, not town-narrowers
Clues finally fired (unlock working) and confirmed the user's instinct:
- **Lake Alfred** [FORAGER]: *"lunch at Lang's Taste of **Florida** Café"* — state-level, half-leaks Florida.
- **Chipping Norton** [ARCHITECT], `anchor_leak=true`: *"I was steering through **Chipping Norton**. I walked
  past the Parish Church of St Mary…"* — **hard-leaked the exact town**; [FORAGER] *"pork pie at The Swan"* =
  generic UK.

So post-win clues are **either too vague to narrow below country, or they blurt the town name** — never a
graded town-narrower. **The S65 restructure premise (lifted leak-rails → freed clues become town-narrowers)
is not validated on E2B.** The town-hunt works on the **arrow + warmth band (geometry)**, not clues. This is
the load-bearing S68 finding and it points straight at S69 (clues' home = responsive-hint-on-guess).

### The verdict voice — the [[e2b-voice-not-referee]] floor, on the record
- **Geography confabulation:** El Malpais LUKEWARM (guess on land in Mexico) → *"a little further out on the
  great blue expanse"* — invented an ocean it can't know about. (User: "it's saying we're over the ocean but
  I don't think it knows that." Correct.)
- **LUKEWARM garble** (recurring): Shimla ×3 — *"a pleasant, gentle embrace of the world," "warming up the
  edges of things."* The middle band is where the voice consistently breaks.
- **Far bands don't differentiate:** Nanao FROZEN 16,642 km and COLD 4,142 km got near-identical *"trek across
  the globe/map"* wording despite the 4× gap (the user's "16K and 4K same response").
- → all captured for the closed-prompt tuning bucket (add "don't describe the landscape / where the guess
  is" to `GUESS_VERDICT`).

### Q#3 — the giant "right country, wrong state" message reads correctly ✅
Chicago/Boston/Canberra/Minot all read *"✅ Right country — that's the United States! Not the right part of it
yet… Find the right region"* (not as *wrong country*). The S64 giant message is good; the problem was the
clue-gating around it (now fixed).

### Positives worth keeping
- **Descriptive first paragraph** (El Malpais/Nanao open on pure atmosphere before naming a place) — the user
  found it "hard but interesting, makes me want to find out more" — one of the product goals (spark
  curiosity). Keep as-is.
- **Variety held** on a repeated place (the day read differently).

## Captured (not built) — for later sessions
- **Verdict-voice tuning** (ocean confab, LUKEWARM garble, far-band sameness) → closed-prompt tuning pass.
- **Opener prompt defects** (S67-brief carryover, user chose *capture*): the *"a sign that said '[place
  name]'"* reflex — pervasive same-language name-signs (Bath/Reykjavík/Stevenage/Chicago/Boston); the
  *foreign-script* version (Nara 東大寺, Ein Gedi Hebrew) must survive. Plus the **weekday bleed** ("On Sunday",
  Bath) slipping past the one-day rail.
- **Scale the bullseye radius by country size** (user idea) — like the giant-region logic, a bigger win spot
  for big countries.
- **Arrow > distance in the town-hunt** — lean on the arrow, de-emphasize km.
- **Image placement** — relate to content vs always-after-para-1 (hard with one generic postcard).
- **Map: zoom centers on the pin** (user idea) — map UX.
- **Post-win clues can hard-leak the town** (Chipping Norton) — more evidence to rethink, not patch.
- **Anchor repeat** — anti-repeat is consecutive-only; the fix is the parked per-country/place weighting
  (~30% USA skew, S65).

## Next — S69: responsive clue on a wrong guess
The user's direction, now airtight: **clues don't narrow the town, so their real home is a
responsive-hint-on-guess.** Run the seeded probe: [`responsive-clue-on-miss`](../../plans/responsive-clue-on-miss.md)
— keep the geometry warmth verdict, ADD a bounded model hint of where Pip went (two variants:
grounded-reserve = safe; "use what you know" = the weak-axis push). The narrow ≤3-response non-interactive
scope was never tested; the recorder fix (this session) makes the read legible. Handover:
[`session-68-remaining`](../handovers/session-68-remaining.md).
