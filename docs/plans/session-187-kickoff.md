# S187 kickoff: pull the MapKit win apart: source, narrowing, or the planner? (branch `agentic-day`)

> Last session: S186 built the MapKit arm OFF and ran it paired with main ([`mapkit-arm`](mapkit-arm.md), code `6e4357a`). Records in the
> ignored `docs/test-results/session-186/paired/`. **The user decides any merge.**

## Where S186 left it

- **The arm passed its pre-registered bar on a fresh n=12:** wrong-town vetoes **0/12** (main 3/12: Baradla Cave, Lammerklamm, Dune 7);
  0 games lost; a figure in the opener 1/12 each; a food stop 12/12; 26 credits, pass 1 2–3 s.
- **Blind reads (two fresh subagents, pairs, key unseen):** arm **9**, main 2 (1 tie) / main 3; they agree on 9 of 12. **The user's own
  read of `blind-read.md` is still open**; do it before the new batch if it is going to count.
- **But the batch moved three things at once:** the **source** (MapKit, 5 km, Apple's ranking), the **narrowing** (3 stops reach the writer,
  against main's ~20), and the **detail** (a description fetched for those 3). **Position:** 28 of 36 stops were `see1`, `see2` or `eat1`,
  so pass 1 may be adding nothing a line of code would not (S163/S169/S177).
- **Every arm defect came through the web fallback** (19 of 36 descriptions): a recited street address (Penticton), a page for another
  branch (*"in Bnei Brak"*, Tel Aviv), site menus fed as text. The Wikipedia path (10 of 36) was clean; 7 stops had no detail.
- **Licensing (user, S186):** MapKit's terms bar storing the data and derived datasets, and the web game publishes stored stories. So MapKit
  cannot be the web game's source; at play time in an iOS app it is the intended use.

## The question

**Which part of the win survives without MapKit, and does the planner earn its call?**

## The batch: one fresh n=12, four arms, paired on one frozen context

| arm | source | who picks the 3 | detail |
|---|---|---|---|
| **A** `agentic-mapkit` (S186, unchanged) | MapKit | pass 1, no tools | Wikipedia → web |
| **B** no planner | the same MapKit list | code: `see1`, `see2`, `eat1` | as A |
| **C** open data | main's own Wikivoyage listings + near-pins, cut to the same tight radius | code: main's own order, two sights + one eat | main's own descriptions |
| **main** (`seeded-default-…-nofigure`) | as today | the writer | as today |

- **A ≈ B ⇒** the planner adds nothing but cost; the two-pass style has not earned its place.
- **C ≈ A ⇒** the win is *tight and narrowed*, MapKit is not needed, and the licensing question goes away (all of C's data is open).
- **C well below A ⇒** MapKit's ranking is the part that matters: an iOS-only answer, and the web game needs another open source
  (OSM via the harness's `OverpassClient` is the candidate).

## The build (before the batch)

1. **B:** the MapKit arm with pass 1 replaced by the position pick; the same list, detail and feed code (one factory, S111). B's slots
   are fixed by construction; A's are recorded as at S186.
2. **C:** main's fetch, then a cut to the radius (listings with no coordinates: decide and pre-register whether they are dropped or kept)
   and a position pick of two sights + one eat from main's own order. No MapKit, no web. Fed as the agentic arm feeds its stops.
3. **Decide the web fallback before the batch** and pre-register it: keep it as at S186 (so A matches its read), or make A and B
   Wikipedia-only with a miss fed by name. **Either way A and B must match on detail**, so the only thing between them is the picker.
4. **Read [`tuning-rules`](../notes/tuning-rules.md) whole** before touching a feed. A new arm is built OFF.

## Pre-register (before the batch)

- **Primary:** wrong-town vetoes on each arm (≤ 1/12), and the **pairwise blind preference** A vs B and C vs A.
- **Guards:** games lost; a figure in the opener; a food stop; recognisable stops; cost per game.
- **Rows:** the position slots of A's plans; detail source mix; undetailed stops; opener words.
- **Readers:** the user's, plus fresh blind subagents (vary the model). **Split by the variable** (S184): A vs B and C vs A as separate pair
  reads, never a set of four (stops shared between A and B would leak the pair).
- **n=12 steers.**

## Not this session

Travel times or a doable day (user, S186: recognisable beats realistic; the 5 km box already makes the days compact; parked with
`planner-feasibility`). Clues. Research. Free land pins. Opening hours. The guesser-eval (explicit request only). Anything from MapKit
reaching the public site.

## Queued after S187: pin variety (user, S187, its own session)

**The pin is the same point every game** (`AnchorPicker.kt:85`, `jitterRadiusKm = 0.0` since S16), so a 5 km search at it returns the same
list, and a position pick plays the same day for an anchor every time. S187 runs one game per anchor and cannot see this. The follow-up:
keep the anchor as the answer, move the search centre within the town per game, and measure stop overlap across 2–3 pins per anchor
against wrong-town drift. Priors: the parked district slice (`android-showcase-poc`), S181's `draw_land_pins.py` (a townless pin planned
the region's centre), S16's single-headline collapse (St Ives). Shape it after S187 says which source survives.
