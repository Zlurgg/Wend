# S163 — the 15-game read, the route probe, and the distance arm (2026-11-24)

> Kickoff: [`session-163-kickoff`](../../plans/archive/session-163-kickoff.md). **Done:** S162's 15 default games read (*"overall much
> improved"*; the default confirms). A route probe found the opener's impossible days are the **near-pins**, read top-down from feed
> slots 1–3. Three planned-day arms were built OFF and run at n=30: **distance words PASS** (`far` 23 → 17), the plan sentence alone
> is a null, and **distance + plan moves it most** (→ 13) **but trips the pre-registered leak veto at its line**. The user floated a
> fuller opener — a planned day, what Pip did where, how it went, its reactions — as **a trial kept off the main docs**, and
> **branched it as `planned-day`**, with the far famous landmarks moving to the clues.
> **935 tests** (29 `androidApp` + 906 Android-host), **891 Native, 889 JVM, 15 `generator`** (shared 14:02, `androidApp` and `generator`
> 13:57); **`game-rules` did not run** (unchanged; 129 js and its other suites are S162's, 2026-11-23).
> Commits: `50531b4` (arms + instrument, `main`), `e59a788` (result + the branch said out loud, `main`), `8be9278` (trial plan + S164
> kickoff, `planned-day`). Next: [`session-164-kickoff`](../../plans/archive/session-164-kickoff.md), **on `planned-day`**.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"lets put the games up on the server first … I want yours as well as mine"* | S162's 15 default games served on :8745; Claude's read (§1) |
| 2 | *"I agree with your takes · overall much improved · I think we need a bit more intro into openers … build a day out that works for me in this location without giving the place away? Push the model to plan more than just randomly talk · we'd lose the Pip did this tone if we weren't careful · don't make any changes"* | three routes to a planned day discussed (§2) |
| 3 | *"agreed to your plan lets do the probe 1st"* | §3 the route probe |
| 4 | *"write it into the session record, then build option 1"* | this record; §4 the distance arm |
| 5 | *"yes commit and start the batch"* | `50531b4`; §5 |
| 6 | *"Pip doing a planned day out … what it did where and how it went — alongside its reactions (as if a person was doing it)"* · *"lets call this a seperate thing from the main … before we change any main docs lets see what results we get"* | the trial's four parts added to the read before it; kept off the main docs |
| 7 | *"idea is worth it - we can use the famous landmarks for clues … lets branch and do this properly"* | §6 the branch |

## 1 · The read of S162's 15 default games

Read off the exported JSON (the masked text the page serves; layout, camera and images were the user's). The user: *"I agree
with your takes · overall much improved"*. **The default (`APPLE_DEFAULT`) confirms**: one-figure weather composed with the process
arm shows nothing to roll back.

- **Openers are the stronger half.** Day 2 (Cheongsong) and day 12 (Phnom Penh) read as a real day out.
- **Opener defects (Apple route, the arm):** routes no one could walk (Chicago Uptown → Northerly Island → Scoville Park in Oak Park →
  Buckingham Fountain; San Francisco Lombard St → Muir Woods → back; Boston Charlestown → Quincy; Tezpur from rafting in Arunachal);
  stops revisited (Kunming's Horti-Expo twice, SF's Lombard twice); shared stock phrasing across games (*"the air thick with"* ~8,
  *"the drizzle clung"*, *"like sentinels"* ×2, *"I did not stop"* ×2, contradicting itself on day 14).
- **Clue defects (the clue prompt, not the arm):** Pip witnessing history (*"I saw the two lanterns … illuminated on April 18, 1775"*,
  *"the grand ceremony … in the 1950s"*), two unrelated facts welded (Old North Church lanterns pinned to Savin Hill Beach), country
  clues that are mush or wrong (US *"desert along a long northern border"*, *"115 °F in the Midwest"*) or hand the answer (UK *"243,610
  km², four home countries"*), listing copy served raw (Ukulhas *"Ginger — Quiet outdoor cafe run by…"*), a postal code recited, an empty
  clue (*"a long silver spoon resting on the polished stone plate"*), a town clue repeating the opener (Tezpur's rafting), and a likely
  invention (*"Tent Sisters of Plentiful Redemption"*). These feed the carried clue-half arm (INVENTION its risk row).
- **Known before the play:** the unmasked one-word town names (days 2, 8, 9; day 3's *Resorts World Genting*), flag-only rungs.

## 2 · A planned day: three routes, and the tone to protect

The user wants the opener to read as **a day planned to suit the place**, not the model talking down a list, with **a bit more intro**,
without losing *Pip did this*. Three routes were discussed: (1) a prompt asking for a day you could really do; (2) a hidden plan
generation, then the narration (a second call; and *do not ask the model to pick from a list*, S105); (3) geometry in code narrows the
feed to a walkable set. Claude leaned 3 then 1; **the probe was run first** (*probe the data before picking the fix*, S96).

A planned day carries its own reason for going, which may be the "intro" the user asked for in Pip's voice. Its risk is a reason that
names the place or headlines the guessing.

## 3 · The route probe: the far stops are the near-pins, and the model reads top-down

A deterministic read of S162's 15 default records (`docs/test-results/session-162/default/batch/`, local), no batch: each fed item's
distance from the anchor (menu by haversine on its recorded lat/lng, near-pins by their recorded `km`), which items the opener named
(literal name match, so a **floor**; Boston's two pins and Hull's Market Cross were traced by hand), and the feed position of each.
Script: `route_probe.py` (scratch, not committed).

- **The menu is local and carries coordinates.** 221 of 253 fed listings have lat/lng (87%); in most games the menu median is ~1 km
  from the anchor (Cheongsong County, a county, 7.3 km).
- **The far stops are the near-pins.** Pin median **6.7 km** against the menu's ~1 km, and the opener names a fed pin **≥16 of 25
  (~64%)** against ~16% for a listing. Every impossible route but one is pins:

| game | far stops named | source |
|---|---|---|
| Chicago/Uptown | Buckingham Fountain 10.6 km, Northerly Island 12.5, Scoville Park 14.1 (Oak Park) | all three pins |
| San Francisco | Lombard St 5.9, Muir Woods 11.4 | pins |
| Boston/Dorchester | Bunker Hill Monument 6.7, Adams National Historical Park 7.4 (Quincy) | pins |
| Kingston upon Hull | Market Cross 10.7 km — Beverley's, so the opener moved to Beverley | pin |
| Kunming | World Horti-Expo Garden 6.1, Xishan Forest Park 11.7 | pins |
| Tokyo/Roppongi · Tezpur | Odaiba 5.3 · Kameng River 9.2 | pins |
| Neuland | Centro Chaqueño 39.1 km | **the one menu item** |

- **The model reads from the top.** **28 of 51** named stops sat in feed slots 1–3. The task asks for three stops starting where Pip
  ate, and food is fed last, so the typical opener is the bottom food line plus slots 1–3, which are the pins (`PinPlacement.FIRST`,
  S88). *Do not ask the model to pick from a list* (S105), showing up in the opener.
- **Two feed defects in passing:** a Chicago listing geocoded 4,448 km away, a Presidente Prudente one 508 km away.

**What it does to the plan.** Geometry in code is viable (the coordinates exist), but the cause is narrower than *the menu spans the
city*: it is the pins. The pins are not a defect: they tripled real-landmark naming (S88) and they are where the fame lives
(Buckingham Fountain, Bunker Hill), so dropping far pins buys routes with mush. A planning prompt alone has nothing to plan with: the
model cannot know Muir Woods is across a bridge. **So option 1 becomes: tell the model how far each item is, in words, and ask for a
day it could really do.** Words, not figures: *a precise figure in a fed block gets recited wherever it sits* (S77 → S123). Fallback:
frame the far pins as things passed (`PinFraming.PASSED`, whose wording alone was a null at S119).

n=15, one draw: a steer, not a conclusion.

## 4 · The distance arm: built, OFF, pre-registered

Three arms on the Apple default's bench twin (`…-onefigure`), so the composite can be attributed (S91): **distance** (every fed line
with coordinates tagged after its name: *close by* ≤ 2 km, *further out* ≤ 6 km, *a long way out* beyond, from the anchor), **plan**
(the task gains *"Plan a day you could really do: stops close enough to get between."*), and **distance + plan**. Words, not figures
(S123); no transport mode. `OpenerRail.stopDistance` + `TaskStory.plan`, both default off, so every other arm is byte-identical
(test-pinned: stripping the tags gives the control's message exactly). Bonsai untouched.

Instrument: `tools/route_rows.py`, validated both ways before any batch — it reproduces the probe exactly on S162's 15 games and reads
S162's n=30 fixes control at **far 24/30**, so the primary row has room; planted sentences for tense / timetable / recite pass both
directions (one miss, *"I'll"*, fixed before use). Pre-registration: [`session-163-distance-arm`](../../plans/session-163-distance-arm.md).

**A fresh-agent review** found no Kotlin defect (byte-identity off, the distance origin, tag placement and enumerations all traced)
and three instrument defects — nested names over-counted, `maxkm` scoring a no-distance opener 0, an unpaired run printing *0 flips* —
plus an untested framed-pin path; all fixed, the instrument re-validated, the framed path tested. Known and recorded, not fixed: a
missing WDQS distance is stored as 0.0 km (9 of 2,450 pins) and would be tagged *close by*.

**935 tests** (29 `androidApp` + 906 Android-host), **891 Native, 889 JVM, 15 `generator`**, all green (shared 14:02, `androidApp` and
`generator` 13:57; `game-rules` unchanged, not re-run: 129 js from S162).

## 5 · The batch: distances move the day home; the plan sentence only helps with them

n=30 paired, wiring 30/30 on every arm, control in band. **`far` (openers naming a stop > 5 km out): control 23, distance 17
(PASSES), plan 24 (null), distance + plan 13** (flips 11 to 1, median furthest stop 11.4 → 4.8 km) — **but distance + plan trips the
pre-registered leak veto at exactly its line** (4 vs 2: four fed place names carrying the country, masked on the page). The read:
the day stays local and reads planned, at a cost — the far famous landmark is what gets dropped (mush on some anchors), more food
stops, more back-and-forth, more recited temperatures. *How it went* and *reactions* were moved by no arm. *Pip did this* held
(future tense 0 on every arm). Full table and read in [`session-163-distance-arm`](../../plans/session-163-distance-arm.md) §Result.
**A trial: nothing adopted, no main doc changed** (user).

## 6 · The branch: `planned-day`, said out loud

The user: *"idea is worth it - we can use the famous landmarks for clues · treat clues and other things to see that don't have to fall
into the openers day (they've always been this way they are clues about the country / region / place at those levels) rather than
part of the opener we serve · lets branch and do this properly so nothing is lost while working and we can use small focused sessions
with handovers as usual"*.

**The principle this sets for the trial:** the opener is Pip's day, so it gets only what fits a day there; **the far famous landmarks
become clue material**, as the clue rungs have always been about the country, region and town rather than the day. This answers
the batch's main cost (the far landmark dropped from the opener was a loss of fame, not of the landmark: it moves to a clue). The
mechanism already exists: `splitOpenerPins` holds surplus pins back as a clue reserve (by fame today), and S117's tuning rule says
the same thing from the other side: *near-pins are right as CLUES and wrong as lunch stops ⇒ fix the framing, never the supply*.

Results committed on `main`; **`planned-day` branched from there.** `main` keeps `APPLE_DEFAULT` unchanged; the arms stay OFF on both.
Plan and session sequence: [`planned-day-trial`](../../plans/planned-day-trial.md) (on the branch).
