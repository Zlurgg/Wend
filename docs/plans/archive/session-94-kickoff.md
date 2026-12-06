# S94 kickoff — paste this to start

> The handoff written at S93-close. **There is no separate S94 plan doc, deliberately** — the scope was
> decided at S93 and the build is already written as **Phase 3** of
> [`test-2-ladder-build`](../test-2-ladder-build.md) (`@`-loaded). A second doc would only duplicate it.
> `CLAUDE.md` carries the S93 state; the live session order is in the session map at the end of
> [`session-93-the-clue-surface`](../session-93-the-clue-surface.md).

---

**S94 — the ladder skeleton, clues stubbed.** The first **building** session of the Test-2 arc, and the
first build since S92. Read **Phase 3** of [`test-2-ladder-build`](../test-2-ladder-build.md) first —
structure only, clues stubbed.

**Where things stand.** S93 closed the arc's opening questions and built nothing. The **viability gate
is verified on device** on both branches (2 firings in 10) — but it measures **paragraphs, not stops**,
and one firing burned a ~76 s generation on a complete-day-in-one-paragraph that had already worked.
The **clue surface is empty exactly as designed** (decision #9 deleted the lens machinery; `narrator.clue(`
has zero callers, `clue_reveals` is `[]` in 60/60 records) — what survives, what is E2B-shaped, and what
is missing outright are all enumerated in the S93 session file. And the **scope is decided**: ladder
**skeleton first, town rung only**, upper rungs degrading to arrow-only.

## Do the two carry-ins first — small, mechanical, and they touch the files the build then rewrites

1. **`stopCount` should count NAMED FED ITEMS, not non-blank lines** (`GameSession.kt:139`). The gate
   fires on paragraph shape: all eight non-firing S93 openers had exactly 3 non-blank lines, and both
   firings were single-paragraph — including Buenos Aires, a complete day (a fed menu item, a fed
   near-pin, the correct river, 84 words) scored as **1 stop**. `countNamedMenuItems`
   (`GameSession.kt:941`) already does the match. **`MIN_OPENER_STOPS = 3` is a threshold on the old
   unit** — re-derive it against the new one rather than carrying the 3 across, and update
   `StopCountTest.kt` (its cases assert the line-counting behaviour by construction).
2. **`OpenerInfo` needs a `nearPins` field** (`GameState.kt:119`). The pins reach the recorder
   (`OpenerRecord.kt:59`) and die there. S93 decided **the near-pins JOIN the un-named menu items** in
   the clue pool — S88's ~3× lift, they carry the QID that keys images, and S91's exact-match dedup
   already runs. Taken now because it gets awkward once generation exists.

## Then the skeleton (Phase 3, structure only)

- **Rung state on `GameState`** — the resolved chain, which rungs are served, guesses used at the
  current rung.
- **Failure altitude** from the guess's Nominatim country/admin-1 against the answer's chain.
- **3 guesses per rung with reset** · **reveal-and-advance** on exhaustion · **arrow at every rung**
  (triangulation accepted — the objective is engagement, not beating the player).
- **Bands scoped within the current rung** (`GuessScoring.kt`) — this is decision #7 and it supersedes
  "split the FROZEN band"; nothing lives at 5,000–20,000 km any more.
- **Win unit from P2046 area**; **`GIANT_COUNTRIES` deleted** (`GameSession.kt:163`, used at `:415`).
- **Upper rungs degrade to arrow-only.** The town rung is the only one that serves text, and this
  session it serves a **stub**.

**One design question to settle early, because the build depends on it: what is the chain made of?**
The `IsPartOf` walk is Phase-1 upper-rung work and does not exist until S97 — but the skeleton needs
rungs to route against now. **The recommendation is to build the chain from the answer's existing
reverse-geocode** (`answerGeo.countryCode` / `.region`, already resolved at `GameSession.kt:407`) plus
the anchor's town: it needs **no fetch**, it is the same source the failure-altitude comparison reads,
and it is the unit the win is already scored on. The `IsPartOf` walk then **enriches** rungs with
material at S97 rather than being what creates them. Phase 3 already says to serve at the altitudes we
can *test* — continent / country / admin-1 — so this is that rule, made concrete.

**`totalLensRounds` (`GameState.kt:31`) and `ClueRevealRecord.lens` still encode the deleted lens
axis.** They are a rung count now; Phase 3 is where the rename belongs.

## Optional, only if the session has room

The **image FETCH half** of [`image-channel`](../image-channel.md) — a separate lookup, **never an
`OPTIONAL` inside `byCategory`**. Inert to the narrator and safe to land any time. **Drop it rather
than run long.** Its keying is amended: **key on what the opener NAMED, not on pin category** — an
image of a stop Pip never mentioned is a false lead a player can chase.

## Ends when

**A full game plays end to end on device:** guess → wrong rung → arrow → reset → advance → reveal, with
the town rung serving a stub where the clue will go.

## The steers that apply

**The scope is decided (S93, user) — don't re-open it.** Skeleton first, town rung only. *Structure
problems invalidate content work done underneath them*, and the road's own question — does the ladder
read as progress, is the tap-fest gone — is a question about structure.

**This is the bench.** Throwaway engineering bar ([[feedback-engineering-bar]]) — no product
scaffolding, no asset packs, no signing, none of that until the Track-B write-up.

**Don't re-litigate:** the simile shape lever (rejected twice) · the enumerated ban (inert, reverted) ·
the close, the wind bullet, the pin dedup (exact match only) · `ITINERARY_ATTEMPTS = 1` as a *quality*
mechanism — the S92 gate is a **failure test** and changing its unit does not re-open it · the leak
lives in the **menu** · the pin lift is **primacy** · **don't optimise for CPU**.

**Two rules the clue work inherits, and they start biting at S95 rather than here:** a **stylistic count
at n=10 is unreadable**, so size an arm to its base rate before running it; and **judge on the 50:50** —
content and style weigh equally, so a rising count bought with an inventory is a **loss**
([[feedback-list-vs-story-5050]], [[feedback-good-clue-not-no-defects]]).
