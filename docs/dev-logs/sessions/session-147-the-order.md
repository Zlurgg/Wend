# S147 — the order: camera checked, tuning moved ahead of the batch (2026-11-13)

> Kickoff: [`session-147-kickoff`](../../plans/archive/session-147-kickoff.md). Plans: [`map-camera-parity`](../../plans/map-camera-parity.md) · [`web-game-and-site`](../../plans/web-game-and-site.md) §4/§5.
> **No code changed.** The camera matched the user's expectation; a distance report checked out; the next two sessions reordered.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"okay load up the app on simulator and web game"* | iOS app built (Debug) and launched on the iOS 27.1 iPhone Duo sim; page rebuilt (`jsBrowserDistribution`, so it carries S146's scale bar), served with the S143b games on `127.0.0.1:8743`. |
| 2 | *"zoom is happening like I expect"* | **The camera row needs no port.** The rest of the parity table (refused-pin refit, the reveal's answer-only zoom) was not filled in. |
| 3 | *"distance is saying 86 miles away and scale is 20mi … that seems further? Big Sur to San Luis Obispo"* | **Checked, both correct** (below). |
| 4 | *"if we are going to a session refining the apple model … shouldn't it come before this"* / *"tuning them to tell more of a 'story' / have more around the clues so they don't just read as listed tidbits with name of place - fact"* / *"this would be a separate session"* | **Agreed: tuning goes before the batch.** The S148 kickoff is written for it. |

## The distance (item 3)

`screencapture` could not read the display from this shell, so day 1 was replayed headless with `drive_page.mjs`,
pinned on central San Luis Obispo (35.2828, −120.6596).
- **The page said ~77 mi; a hand Haversine from the answer point (36.1, −121.6) gives 124.4 km = 77.3 mi.** The
  user's 86 mi is a pin about 9 mi further out.
- **The scale bar measured right:** 30 mi ≈ 92 CSS px in the shot; Paso Robles → SLO (~24 mi) spans ~77 px, i.e.
  ~95 px per 30 mi, within a few percent.
- **Why it seems further:** the answer point is ~10 mi south of Big Sur village. From the village SLO is 94 mi;
  from Bixby Bridge, which the clue names, ~105 mi; by Highway 1, 110+. A 90-mile coast reduced to one point. No change.
- Noted, not acted on: the verdict line at 77 mi is *"So warm! You're almost right on me."*

## The reorder (item 4)

S147's kickoff put tuning after the batch because *"the batch is its measurement"*. That reason does not hold: a
tuning `pass` draws its own fresh anchors and pairs both arms on them (S112), so it makes its own baseline. Running the
batch first would launch ten games written by the prompt the user wants changed. **New order: S148 Apple tuning →
S149 the batch, on the winning arm**, which is then both the launch set and a fresh-draw check of it. Three starting
points went into the kickoff: the ask is STRUCTURE, not S126's thin clue (the user decides whether that rule widens or
lifts); [[feedback-list-vs-story-5050]] and [[feedback-postcard-action-first]] already point at framing over count;
and a story arm can buy readability by naming less, so that row gets pre-registered.

## Not done

- The parity table beyond the tap row; the S145 note row (console); the pre-launch test-row delete.

## Tests

`tools/test_totals.py`: **854 (29 `androidApp` + 825 Android-host), Native 813, JVM 810, `generator` 14, js 116.**
**No suite ran this session** (no Kotlin changed). `game-rules` is S146's (2026-11-12); the rest are S143's (2026-11-10).
