# S91 — opener quality: the voice, not the scaffold

> **DONE — outcome in [`session-91`](../../dev-logs/sessions/session-91-the-wind-and-the-verb.md).**
> §1 the wind bullet: dropped, and **wind persists at 7/10 with nothing feeding it** ⇒ the model's own
> register, structural levers only. §2 the close: the meta-worded target was built as a **two-variable
> arm and rejected** (+57% words); the re-run holding the verb — *"Close on one detail"* — is
> **adopted** (`saw` 5 → 1, shape unchanged). §3 the simile engine: **measured, not built** — 72% sit
> in a trailing clause, 93% need a comma in front of them, so shape is the lever; the arm is S92's.
> §4: the dedup landed at **52%**, `WATER` was re-phrased, and *"feed 2–3 pins not six"* **died on the
> data** (median 3 fed, only 4/40 games at six or more). Successor plan:
> [`session-92-the-voice`](session-92-the-voice.md).
>
> Follows [`session-90`](../../dev-logs/sessions/session-90-the-gate-and-the-rotating-key.md). The user's
> framing for the arc, unchanged: **we are not optimising for CPU speed** — the target is the GPU tier,
> and the axis is *does each opener read well and give real clues to the location.*
>
> S90 fixed the **structure** (the rotating key: openings 9/10 → 3/10, leaks 4 → 1, `clean` 5 → 8).
> What it did not touch is the **voice**, and that is now the largest readability problem left.

## The rule this session inherits, and must not break

**Only removal establishes cause** ([[feedback-removal-establishes-cause]]). S90 lost an arm to this:
`past` appears in 13/13 prompts and 13/30 openers, which looks damning and meant nothing — removing it
moved the count 6 → 7. The scaffold contains its own words in *every* prompt, so a presence test can
only ever show correlation. **Any "we hand it X" claim gets a removal arm before it gets a fix.**

Two corollaries S90 also paid for:

- **A directive can be doing a second job.** *"Close on something you saw"* was not about the close; it
  kept the piece pointed at one concrete thing, and losing it turned openers into inventories that leak
  ([[project-directives-do-double-duty]]).
- **Don't keep a removal the read doesn't earn, either.** The weather-block line came out, did not move
  its target, cost +15% words, and went back.

## 1. THE WIND BULLET — written, unit-tested, never run

The last untested lever. Both weather *instructions* were removed and wind stayed **10/10** each time.
Per fed bullet: **wind 10/10, condition word 6–7/10, a temperature figure 0–1/10** — wind is privileged,
plausibly because it is the only weather fact that can *act* in a sentence.

**The arm:** drop `- wind N km/h` from `renderLiveBlock`. Everything else in the block untouched.

- wind **vanishes** ⇒ the bullet licensed it, and a median-9 km/h non-fact stops being fed. No loss.
- wind **persists** ⇒ it is the model's own register, the same answer `walk` gave (0/27 from our
  scaffold), and **no data change will ever touch it** — only a structural one, like the rotation.

Either result closes the question. The code and its reasoning are in `LiveFacts.renderLiveBlock`; the
drop is one line and the comment says which.

## 2. THE CLOSE — a meta-worded target

S90 replaced *"Close on something you saw, then stop"* with *"End cleanly"* and it failed: `clean`
8/10 → 3/10, leaks 1 → 6, one opener naming **8 of 8** listings and truncating. But the *reason* it
failed is now known, and it is not the meta wording — it is that the **target** went with it.

**The arm:** a close that still points at one concrete thing without handing over a content word.
`saw` was genuinely ours (14 → 6 when removed), so it should not simply come back. Sketches, to be
chosen and then measured, not argued:

- *"End on one real thing, then stop — with your last sentence finished."*
- *"End on a single detail, then stop — with your last sentence finished."*

Keep *"then stop — with your last sentence finished"* verbatim in any variant: S77 measured it holding
`ends_clean` 22/30 → 29/30, and it is already meta.

## 3. THE SIMILE ENGINE — the biggest untouched readability problem

**One `like a…` per two sentences, in 47 of 47 openers**, unmoved by every arm tried (32 → 30 → 28).
*like wet cloth, like a gray shawl, like a living tapestry, like a cracked mirror, like silent
sentinels, like a wound that never fully heals, like a broken clock.* It is what makes ten openers read
as one voice, and it is not in our scaffold — so by §1's logic it is likely the model's own register,
in the same class as `walk`.

**Do not start with a ban.** *"No similes"* is a prohibition, and S86 measured the last prohibition
(`open on something other than the place name`) being ignored 27/60. The structural lever worked on
`walk` where no word-level fix could have; the honest first move here is to find the structural
equivalent, and the cheapest candidate is **sentence budget** — the similes ride on trailing subordinate
clauses (*"…, the wind carrying X like Y"*), so an arm that constrains sentence shape may starve them
where an instruction naming them will not.

Measure before building: count what fraction of similes sit in a trailing clause versus a main clause.
That decides whether "shape" is even the right lever.

## 4. Cheap and queued, each its own arm

- **Feed 2–3 pins, not all six.** The gate says a pin at 7+ is named 14%, indistinguishable from any
  other line, so the tail buys nothing and costs ~600 prompt tokens. Naming-neutral by prediction —
  which makes it a clean test of the gate's own conclusion.
- **Dedup the pin channel against the menu.** 6 of 10 anchors feed the same place twice.
- **`WATER` is ambiguously phrased** — gated on the `Nerl` pin, the model opened on *"The water tower"*,
  a listing. Name the pin's kind, not the word.
- **More cells**, all better-backed than the two rarest in use: `landform` 24/40, `religious building`
  19/40, `museum` 17/40. They need phrasing, not grounding. **A cell arrives with the channel that
  gates it, or it does not arrive.**

## Carried, unresolved — not for this session unless it forces itself

- **Number recitation against an explicit rail** — *"34°C today, feels like 30"*; Milford's opener is a
  gazetteer of waterfall heights. If §1 removes the wind figure, re-count before treating this as live.
- **False pins, two named classes** — listings relocated to neighbouring towns (*Snack Shack in
  **Lanesborough***), and welds (*Blast Furnace VI at **Wörschweiler Abbey***).
- **The extent problem, now visible in the feed** — Paris/9th fed the Louvre and an arboretum 15 km out.
- **Does naming a pin move a PLAYER?** Still the real question and still the expensive one — the
  guesser-eval, explicit-request-only ([[feedback-guesser-eval-explicit]]).

## Do not re-litigate

`ITINERARY_ATTEMPTS = 1` · the town strip stays minimal · the leak lives in the **menu**, not the pins ·
the pin lift is **primacy** · *"most room to the one that mattered"* is **inert** (biggest paragraph
37% vs 33% even — don't restore it without re-measuring paragraph share) · **don't optimise for CPU**.
