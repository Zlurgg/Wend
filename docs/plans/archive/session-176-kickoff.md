# S176 kickoff: the stock close, removed or attempted (on `main`)

> Last session: [`session-175`](../dev-logs/sessions/session-175-the-default-says-the-weather.md) — no-figure steered on `APPLE_DEFAULT` and flipped (`e291875`).
> The user (S175): *"we are owed a session on removing the stock tick (or attempting it)"*, chosen over the agentic probe at the close.

## The target

The close that announces the day's end instead of landing on a thing: *"That was the end of the day."*, *"the day folded into the
quiet"*, *"I finished the day with…"*, plus `day_beats`' `stock` (*"drawn by"*, *"the weight of the day"*) and `home close`.
**On the new default it's 4/12 end frame and 1/12 stock** (S175 arm), and on the old one 6/12 and 4/12. It swings **9–16/30 across arms that never touch it** (S162), so
**n=12 can only steer this row; n≈30 concludes.** "Attempted" is an allowed outcome: S154 already named acceptance as an option.

## What's known — do not re-run it

- **U18 *"Close on one detail, then stop"* is load-bearing, and it does double duty** (S153, [`prompt-anatomy`](../notes/prompt-anatomy.md) U18). Removing it took the end frame
  3 → 0, **but** the openers listed and recited (story 9 → 5, list 0 → 4). A fix has to keep the focus and lose the flat close.
- **A stated end state becomes the last line** (S149: *"The day is done"* → 26/30, removed → 3/12). **A scripted endpoint becomes a constant close** (S148).
- **Other clauses feed it too:** removing *"how you got there"* lifted it 6 → 11 (S152). *"No then stop"* didn't move it (16 vs 14, S162). Removing the figure on reach's base: 8 → 15 (S173).
- **Never post-edit the model's words** ([[feedback-no-rewriting-model-prose]]): trimming a stock last line off the output is out. A layout change is fine.

## The steps

1. **Probe the data before picking a fix** (S96). Run `story_rows` + `day_beats` over every default-base opener there is (S162 onward,
   `…-onefigure` arms and S175), and read ~30 closes by eye. Which shapes are they (end announced, home, flat detail, *"the weight of the day"*)?
   Which task words do they echo? Pick at most two arms from what the closes show, not from this list.
2. **Build OFF, derived from `APPLE_DEFAULT`** (the control is `seeded-default-joined-past-trim-onway-onefigure-nofigure`, the default bench-seeded).
   One change per arm, and the weakest wording that moves the mechanism ([[feedback-levers-are-partial]]). Read `tuning-rules.md` whole first (its *On deciding* close rules).
3. **Pre-register** in `docs/plans/session-176-stock-close.md`. Primary: end frame + stock (paired flips). **Vetoes are U18's other job**: story/list,
   recitation (`recite`, max copied span), `named`, length, thin, interesting day, foothold, `ends_clean`/runaways, leak/wrong town. Count a NEW constant last line in the read (S149's check).
4. **Run** paired n=12 on a fresh draw (`wend-gen`, the arm replaying `ab-anchors.json` + `itinerary-context.json`; `fm-writer --info` first, `26B131` last). Wiring 12/12.
   If it steers, n≈30. The user decides any flip.

## After it

The agentic probe ([`agentic-day-probe`](agentic-day-probe.md), planned in its own session, on a branch cut from `main`), then the clue pass ([`web-game-and-site`](web-game-and-site.md) §0.1).
