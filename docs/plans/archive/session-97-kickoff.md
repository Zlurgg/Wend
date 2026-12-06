# S97 kickoff — the town clue. Paste this to start.

> **The first content the ladder has ever served.** Every rung below the opener has been structure
> since S94; the town rung serves a hardcoded stub. S97 replaces it with a generation.
> Previous session: [`session-96b`](../../dev-logs/sessions/session-96b-the-clamp-and-the-edge-that-was-not-a-wrap.md).

---

## State at handoff

**344 tests green.** Debug APK builds (`-PwendOpencl`) and installs on the emulator, which has the model
staged. The ladder plays end to end: chain, failure-altitude routing, bands within the rung, the map
constraint, reveal-and-advance, the clamped camera. Ten-game batch clean on every pre-registered check.

**The camera arc is CLOSED.** Do not reopen it — S96 chose the unit's own box, S96b replaced its
artefact test with a per-edge clamp at 3,400 km, and the residuals (Norway loose, Australia's two
sub-threshold edges, the USA slightly wide) are **accepted, with the argument written down**: the frame
is a hint, the country is named in the chat beside it, and a loose one costs a wasted guess and a clue
round. One thing is genuinely owed and it is ten minutes: **nobody has watched the clamped frame
render.** Play one game, draw Norway if you can, confirm it reads as "zoomed out too far" and not as
broken.

## The job: one stub becomes a generation

**`GameSession.kt:858` `serveRungClueIfDue`** — the whole change is here. Lines 864–867:

```kotlin
val stub = RevealedClue(
    rung = rung.kind,
    text = "[${rung.kind.name.lowercase()}-rung clue — S95 generates this]",
)
```

(That comment says S95 and means S97; the surface slipped two sessions.)

**Only the TOWN rung serves clues.** `rung.servesClues` is false everywhere above it until S99 builds
the upper-rung fetch, and the upper rungs degrade to arrow-only by design (S93's decision: skeleton
first, structure before content). Do not widen it here.

### The pool is already in hand — no fetch

All three inputs are on `OpenerInfo` (`GameState.kt:152`) and need no new request:

| | field | note |
|---|---|---|
| the menu Pip was fed | `pickedItems: List<Listing>` | typed since S81 — address, coords, hours survive |
| what it didn't get | `reserveMenu: List<Listing>` | |
| the near-pins | `nearPins: List<NearPin>` | threaded at S94; a fed landmark is named ~3× as often (S88) |

**The pool is (menu ∪ near-pins) MINUS what the opener already named**, and the matcher exists:
`namedInOpener(name, openerText)` at `GameSession.kt:269`, which reproduces the recorded `pick_key.named`
on 130/130. Use `openerInfo.text` as the haystack. This is S57's proven mechanism — **dedup by output,
not partition by input**; do not reserve listings up front.

Extend the subtraction to **prior clues in the same game** as well as the opener.

### The prompt has to be written, not ported

**`BonsaiPrompts` has no clue prompt at all** (S93 audit). `buildClueCellUserMessage` still exists and
is **E2B-shaped** — a pre-S81 `List<String>` menu and deleted grounding sources, with nine test-only
callers. **Do not port it** ([[feedback-subtract-dont-port-for-new-model]]).

What to write instead is S76's measured recipe, which passed 13/14 and is the only clue evidence we
have on Bonsai:

- a **grounding-rail task** — "using only the details below · real specifics · no invented details ·
  no generic scene-setting"
- **pick-one** at the town altitude, not a survey
- **eat-first section order** (the primacy effect — the leading section dominates,
  [[project-1bit-vivid-detail-hijack]])
- the `alt=`-strip / keep-captions data cleanup (captions stay at town altitude; the strip rule is for
  sub-continent and above)

**One attempt with a failure gate — not best-of-N.** Settled across every surface (`ITINERARY_ATTEMPTS`
and `VERDICT_ATTEMPTS` are both 1): best-of-N is a *ranker* and we only gate *failure*. Generate one,
test it, retry once on a hard failure.

**Leak rail:** the forbidden set is names at-or-below the rung. A clue that bare-names the answer is the
failure ([[feedback-answer-leak-definition]]) — but remember the standing finding that **the leak lives
in the MENU, not the pins** (S89: Dunedin, 9 mentions in listing *names* against 1 in a pin).

## Read it as a human, not as a checklist

[[feedback-good-clue-not-no-defects]] — the question is *does this clue help a stuck player narrow
down*, not *does it contain no defects*. And [[feedback-list-vs-story-5050]]: content and style weigh
equally, so an inventory that names three things and reads like a gazetteer has scored half.

The three per-tier pass criteria from S76 still stand: **narrows at its altitude · does not bare-name
the answer · distinct from the opener and from the other clues in the game.**

## Do not re-litigate

The camera and the clamp (above) · `ITINERARY_ATTEMPTS = 1` and `VERDICT_ATTEMPTS = 1` · the opener
prompt (settled S92; the run-on report measured and refuted at S94) · point-in-polygon for the map rule
(Track-B scale) · a `sqrt(area)` frame, or any multiple of `sqrt(area)` as a camera constant (S96b:
Germany needs 0.8×, Palau 14×) · **no continent rung** until the `IsPartOf` walk · the ladder batch is
always a fresh random draw, never place-matched.

## Carried into this session

- **The scripted player oscillates at the town rung** — it re-pins its first guess as its third
  (Budaörs 30 → 57 → 30, Paris 51 → 152 → 51). So `OUT_OF_GUESSES` at the town rung is partly the
  harness, not difficulty. It matters more now: **the town rung is where clues will be measured**, and
  a wasted third guess is a wasted third clue.
- **The bands still scale to the country, not the region** (S94) — a town hunt inside Texas is measured
  against the whole USA. Fixed by S99's upper-rung fetch; untouched deliberately, because it moves what
  every band means.
- **CLAUDE.md is over budget** (~45 KB against ~40 KB). The S96 block is demoted; the next prune should
  look at the S95 row and the plan index, which is where S95 found the regrowth.

## After this

**S98 playtest + the S68 debts · S99 upper rungs · S100 the image channel · S101 the end-to-end read ·
S102 Track-B.** The live table is in
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md) — read that one, not any ordering
restated elsewhere.
