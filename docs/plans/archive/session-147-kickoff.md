# S147 kickoff — the batch, and the camera

> **Plans:** [`web-game-and-site`](web-game-and-site.md) §5 and §7 (the batch) · [`map-camera-parity`](map-camera-parity.md) (the camera).
> S146's record: [`session-146`](../dev-logs/sessions/session-146-the-user-plays.md).

## Reordered (user, S147) — TUNING BEFORE THE BATCH

> *"if we are going to a session refining the apple model … shouldn't it come before this"* — the user, S147.

**The order is now: camera (S147, done) → Apple tuning (next session, its own) → the batch (the session after).**
§0's *"the batch is its measurement, so tuning comes after"* does not hold: a tuning pass draws its OWN fresh
anchors and pairs both arms on them (`run_ios_arm.sh pass`, S112), so it makes its own baseline. Batch-first would
launch 10 games written by the prompt the user wants changed. **The batch is generated on the winning arm**, and is
then both the launch set and a fresh-draw check of it. §1's heading-opener count moves with the batch.

**The tuning brief (user, S147):** *"tuning them to tell more of a 'story' / have more around the clues … so they
don't just read as listed tidbits with name of place - fact."* Discussed and designed IN that session, not before. Start from:
- **This is STRUCTURE, not thinness.** S126's *thin clue needs no fix — do not re-open* was about clues with too
  little in them. The session says out loud whether it widens or lifts that rule (the user's to do).
- **Prior evidence points the same way:** [[feedback-list-vs-story-5050]] (a rising `named` can still be a loss),
  [[feedback-postcard-action-first]] (centre on what Pip did). The lever is the FRAMING around a fact, not the count.
- **Method:** a new arm, left OFF; pre-register the row it could buy its win with (a story arm can buy readability
  by naming less, which is mush, S121); fresh paired anchors, n=12 steers, ~30 concludes. Read
  [`tuning-rules`](../notes/tuning-rules.md) whole and [`the verdict`](../notes/apple-foundation-model-verdict.md) first.

**The camera (S147):** the user played both: *"zoom is happening like I expect"*, so the tap-zoom row needs no port.
**Distance check, closed:** Big Sur → San Luis Obispo read 86 mi. The page gave ~77 mi for a pin on central SLO,
which matches a hand Haversine from the answer point (36.1, −121.6), and the scale bar measured within a few percent
against Paso Robles–SLO. It *seems* further because the point is ~10 mi south of Big Sur village: the village to SLO
is 94 mi, Bixby Bridge ~105 mi. The numbers are right; a 90-mile coast reduced to one point is the cause. **Still
open, not urgent:** the refused-pin refit (the page has none) and the reveal's answer-only zoom (3 on the apps vs 9–11 on the page).
Noted, not acted on: *"So warm! You're almost right on me"* at 77 mi.

## 0 · First, the user's call: the order *(answered above)*

S146's read added work beside the batch. **Ask before starting:**

1. **The camera comparison** ([`map-camera-parity`](map-camera-parity.md)): small, user-driven, probably one port.
   It goes before the batch, or gets its own session.
2. **The first batch** (S145's order): a fresh draw of 10 from the Mac's model, exported, reviewed.
3. **Apple tuning** (user, S146: *"we are due a session tuning the apple model"*): S143b's wiki-prose and blind review
   are still carried. **The batch is its measurement**, so tuning comes after the batch, not before.

## 1 · Read on the batch, pre-registered

- **The heading opener** (S146, day 3): count the openers where a paragraph starts with a bare place name on its own
  line, and separately the ones that start with the landmark as a sentence's subject. **One game was the finding; ten is
  the count.** Quote it with the denominator, and check whether it clusters on a few anchors (S127).

## 2 · Carried from S146

- **Distance check** (user: *"reported as 97 miles away but seemed further"*, day 3): not checked. Compute the
  Haversine for that pin against the answer by hand. The pin is not recorded unless the box was ticked, so ask.
- **The S145 note row** is still unread. The user checks the console.
- **The scale bar** is `top-left` and follows `wendUsesMiles()`. If a round of page changes moves the sheet, look at it again.
- **The map** stays on `liberty` (user liked the detail). Protomaps vs CDN is decided with the vendoring question.
- **The test rows** must be deleted before launch (`check-rules`, `s144`, `s145`, plus anything written later).
- **Still the user's:** a miss earning some of the guess half, the 1,500 km decay, the n=1 wording.
- The older carry-overs: [`session-146-kickoff`](archive/session-146-kickoff.md) §2.
