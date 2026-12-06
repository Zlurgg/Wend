# Session 67 — prompt-review pass-3: the structural length cap (closes the tuning loop)

**One line:** cut the opener's INPUT (stops 6→4, eateries→2) + a one-day backstop line, re-ran the SAME 10
through the A/B harness, and read pass-2 → pass-3: **multi-day bleed 4/10 → 0/10, stops down to ~5, every
pass-2 win survived, and 7/10 openers read as a genuinely better story of a day.** Prompts committed at
pass-3 — the tuning loop (baseline → pass-1 → pass-2 → pass-3) is closed. 279 tests green.

## The problem pass-3 was for
The one lever S66 couldn't move with wording: openers ran **6–9 stops** and spilled into **"the next day"**
(4/10). Length + multi-day are the same fault, and it's **structural** — too much material is handed to the
writer, so it can't stay inside one day / four-to-six stops no matter what the prompt says. The S47 lesson:
**cap the input, don't add prompt words.**

## What changed (`Prompts.kt`, three input-side caps — no pass-2 prose reverted)
1. **`ITINERARY_STOP_CAP` 6 → 4** — fewer see/do stops handed. The FULL stop list stays the clue reserve
   (`GameSession` threads `stops`, not the capped view, to the recorder + `reserveMenu`), so no clue
   material is lost.
2. **New `ITINERARY_EATERY_CAP = 2`** — `buildItineraryUserMessage` was handing *all* of `ctx.eateries`;
   the eateries channel was a big part of why openers reached 8–9 stops. Full eatery list stays the FORAGER
   reserve.
3. **One-day backstop** in the opener task text: *"It all happens in one day — never write 'the next day'
   or 'the next night'; everything is this single day out."* — belt-and-braces on top of the structural cap
   (the pass-2 "four to six stops" alone hadn't held the seam).

All pass-2 wins left untouched: verdict-suppression, FORAGER distinctive-dish + named eatery, ARCHITECT
concrete-described-detail-not-verdict, the grounded linking lever (no confabulated transport), LINGUIST.

**Tests:** added a structural `ITINERARY_EATERY_CAP` test mirroring the stop-cap one (references the live
constant, no prose assertions — [[feedback-dont-unit-test-prompt-prose]]). 279 green.

## The read — same 10, pass-2 → pass-3
Harness = `WendActivity` dev dialog → *Replay A/B batch (captured)*, the committed `ab-anchors.json` pushed
first. Records in `s66-ab-artifacts/read-pass3.md`. Confirmed the caps applied on-device (writer messages
showed 4 see/do + ≤2 eateries) — i.e. it *was* the pass-3 build.

**Metric — length: WIN.**
- **Multi-day bleed 4/10 → 0/10.** The "next day"/"next night" seam is gone across all ten.
- **Stops down to ~5** for 8/10 (was 6–9). Paragraph counts: mostly 4–6; Mecca 8 (outlier), Soltau 6.

**Human read — does it tell the day BETTER (not just shorter)?** ([[feedback-good-clue-not-no-defects]] —
the arbiter is the read, not the metric.) The tighter input **bought storytelling room**: the tell is the
day now has a morning→evening→home **shape** and closes on a **beat**, where pass-2 covered stops and then
stopped dead.
- **Igls** — pass-2 lurched into *"The next day, the weather was wet"* and ended on a stray *"oriental
  specialties"*; pass-3: morning ascent → afternoon dumplings → evening pilgrimage church → *"The sky
  turned a deep, cold grey as I drove back down."* A homecoming, not a last bullet.
- **Washington DC** — pass-2 hedged every stop (*"near a place with a bookstore"*) and died on *"The sugar
  was sweet."*; pass-3 closes on a rooftop beer at dusk watching traffic.
- **Mecca** — the 8-paragraph "outlier" actually reads as a *fuller day* than pass-2's clipped 6-stop list:
  *"Woke up, the air already thick and dry. Got on the metro early… people moving in a flow,"* an awed Kaaba
  paragraph, **metro bookends** out and back. Length flag and story quality point opposite ways here → left
  it.
- **Tokyo / Berkeley / New Orleans** each gained a sensory anchor + reflective close (Tokyo *"spent the last
  hour just looking out over the city, taking in the sheer scale"*; NOLA café *"dark roast and warm bread…
  watching the ferry traffic"*; Berkeley soft-closing in the Rose Garden).

**Verdict:** 7/10 read as a better day-story, 2 unchanged mid/weak (Soltau, Andorra), 0 worse.

**Wins survived the shorter opener — and one improved:**
- **FORAGER** 8/10 named distinctive local dishes (Mecca *jareesh*, Soltau *Heidschnucke*, Andorra *arroz
  caldoso*, NOLA gumbo). **Tokyo "fantastic sushi" → *tsukemen* @ TETSU** — the pass-2 generic-sushi
  residual fixed *itself* under the tighter input. Rome still `no_food`-skips.
- **ARCHITECT** 9/10 concrete described facts, not verdicts (DC "Rosary Portico, fifteen chapels"; Berkeley
  "nine-minute student-led tours"; Tokyo "360º from 250 m"). Only Soltau garbles ("has a delicio").
- **LINGUIST** untouched: grounded translations or clean skips; native script where it exists (Mecca
  مياه الشرب, Rome "Prezzi al coperto"). Tokyo still slips a place-name (東京タワー).
- **No confabulated transport** — movement stays generic ("took the bus", "drove a short distance"), no
  invented vehicle numbers ([[project-transit-confabulates-e2b]] holds).

## Residuals (base-capacity, not obviously prompt-fixable — the E2B armature floor, S57)
- **Mecca length** — obeyed the input cap (4+2) but wrote **two extra metro-framing paragraphs** even with
  `get-around` handed empty (0). A transit-prominent place pulls the model into narrating movement it wasn't
  given; plausible-grounded (Mecca Metro is real), one place in ten.
- **Soltau** — the weakest read: station-to-station **list-march**, no arc, non-ending ("looked at the menu
  board displaying various drinks") + the ARCHITECT "delicio" garble. Same as pass-2.
- **Andorra** — two pizzerias in one day, flat "a sign that read 'Pizzas'" close. Mid.
- **Tokyo LINGUIST place-name** (東京タワー) — known residual.

## S67 also — first interactive playtest (partial) + de-friend fix + two captured ideas
After committing pass-3, ran the **first interactive restructure playtest** (owed since S66 brief #3) — 6
real games (Gorongosa, Yaoundé, Guildford, Biatorbágy, Entebbe, Copenhagen; 3 Africa, 0 USA — n=6 noise).

**It only HALF-answered the owed questions:**
- **`clue_reveals = 0` in all six** → the freed **post-win town-hunt clues were never exercised** (the 4
  losses never won the country so clues stayed gated; the 2 wins nailed the exact town on a ≤25 km bullseye,
  so no town-hunt fired). **Still unseen.** No giant came up → "right country, wrong state" **still untested.**
- **Opener→country (Q#1) reads GOOD where the player has the knowledge** — openers gave placeable grounded
  specifics (Yaoundé *Place du 20 Mai* / yellow taxi / Monument de la Réunification; Copenhagen → Berlin
  WARM 389 km). The 4 failures were **player knowledge, not clue-poverty** (user's read: francophone-Africa
  French clues are a fair player trap, not a defect). Entebbe "Chinese fried rice" = **grounded** (real
  venues), one mild FORAGER dish-venue staple.

**Bug found + fixed — the "my friend" leak.** The guess-verdict is **model-voiced** (`voiceMiss` →
`Persona.GUESS_VERDICT`; the `GuessScoring.kt` band strings are only the timeout fallback), and its prompt
**still literally opened "A friend has guessed…"** — the S65 de-friend pass missed it. Reframed light-touch
(Pip reacts to "a guess" as a thing, not to a person; no hardcoded prohibition). Commit `3b64b6c`. 279 green.

**Recorder gap found (→ S68 first task).** The guess record's `matched` = `result.isCorrect` = the **25 km
bullseye ONLY**; the **country-win** (`wonNow`/`countryWon`) and **Pip's verdict text** are NOT serialized,
so the country phase is invisible offline (couldn't verify Biatorbágy g1 Hungary/55 km → country win).

**Two ideas captured:**
1. **Responsive clue on a wrong guess** (user) — keep the hot/cold verdict, ADD a model hint of where Pip
   went. The pushback holds: the narrow scope (**≤3 responses, no user interaction**) was **never tested** —
   [[e2b-voice-not-referee]] is all from broad interactive scopes (S42/S43/S65). Two variants (grounded-
   reserve safe; "use what you know" = the weak-axis push). **S69** seed:
   [`responsive-clue-on-miss`](../../plans/responsive-clue-on-miss.md).
2. **Country-weighting refined** (user) — keep a **per-country play-count, nudge the pick toward lower
   counts** (soft, self-corrects the corpus skew AND continent-runs). Data-layer/Track-B.

## Status / next
- **Prompts committed at pass-3.** The prompt-review tuning loop is **closed** — the residual floor is the
  E2B armature, not the pipeline ([[project-clue-newness-locked]] methodology milestone holds).
- **S68 = (b) fix the recorder gap → (a) the proper playtest** (win-country-not-town to fire the post-win
  hunt + Ask-Pip clues; force a giant for the "wrong state" message). Handover:
  [`session-67-remaining`](../handovers/session-67-remaining.md).
- **S69 = the responsive-clue-on-miss probe** (after S68's post-win read is legible).
- **Also discussed: pushing the openers further** — two live levers are the **Mecca-style transit-framing
  paragraphs** (last length leak) and the **Soltau list-march** (arc/variety); the game opener dropped the
  **appetite variety engine** in the S46 content pivot (all records `appetite: None`) — reintroducing
  appetite-as-*want* into the itinerary opener is the untapped arc/variety lever ([[project-persona-voice-only]]).
  Spike territory, not more prompt review.
- Then: planning session → Track-B clean build (inherits the pass-3 winners, not this bench code).

**Parked (unchanged):** country-weighting the anchor pick (~30% USA); prune the dead launcher activities
(`HarnessActivity`, `TwentyQActivity`); `CLUE_VOICE` "the way you'd tell a friend" simile (left as-is).
