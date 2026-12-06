# Session 93 — the gate fires on paragraphs, and the clue surface is empty exactly as designed

> Follows [`session-92`](session-92-the-voice-and-the-inert-ban.md). Plan:
> [`session-93-the-clue-surface`](../../plans/session-93-the-clue-surface.md). **One batch** on the
> emulator CPU tier (`Wend_Bonsai`, API 37), ten openers on a fresh random draw, plus a code audit and
> two scope decisions. **Deliberately short, and nothing was built** (user, S92-close: *"split the
> above into multiple sessions so as not to run long"* — [[feedback-session-separation]]).
>
> The session opens the Test-2 arc. All three items landed: the S92 viability gate was **observed
> firing on device on both branches**, the clue surface was **audited and confirmed empty by design**,
> and the **ladder scope was decided** — skeleton first, town rung only.
>
> The one thing the plan did not anticipate: the gate's measurement is **paragraph count**, and a
> paragraph is not a day.

## 1. The viability gate — verified, and not yet earning its latency

Built and unit-tested at S92 close, never observed running. One rotating batch answered it.

**Ten games, two firings (20%)**, against the 15/100 estimate the threshold was set from. Both
branches of the mechanism executed, and the log and the record agree on each:

| anchor | attempt 0 | retry | log | record |
|---|---|---|---|---|
| **Buenos Aires** | 1 stop, 84 w | 1 stop | `Viability retry FAILED … keeping the first` | `attempts=2, picked=0` |
| **Nusa Penida** | 1 stop, 76 w | 3 stops | `Viability retry PASSED … 3 stops` | `attempts=2, picked=1` |
| the other 8 | 3 stops | — | gate silent | `attempts=1, picked=0` |

So the gate is **correct as built**: it retries only on a failure, it takes the retry only when the
retry clears the bar, and on a second failure it keeps the first opener rather than shipping a worse
one. That is the whole contract, and the whole contract ran on hardware.

**The rescue rate is 1/2 by the gate's own criterion.** By a human read it is closer to 0/2, and the
reason is the finding below.

### THE GATE MEASURES PARAGRAPHS, NOT STOPS

`stopCount` is `text.trim().lineSequence().count { it.isNotBlank() }` (`GameSession.kt:139`). CLAUDE.md
already carried the caveat that this counts **non-blank LINES, not blank-line blocks** — S92 caught it
corrupting its own arm-1 read. What this batch adds is the *behavioural* consequence: **all eight
non-firing openers have exactly 3 non-blank lines, and both firings were single-paragraph openers.**
The gate is asking *did the model break the day into paragraphs*, which is a proxy for *did it write a
day* and not the thing itself.

**Buenos Aires attempt 0 was a complete day.** One paragraph, 84 words:

> I ate at **Confiteria Ideal**, where the air smelled of cinnamon and old wood … I walked past the
> **Río de la Plata**, the water still and glassy, and saw the **Torre Monumental** glowing in the
> fading light, its hands still ticking.

Confiteria Ideal is a fed menu item; Torre Monumental is a fed near-pin; the river is correct for
Buenos Aires. Three real locations, two of them from the fed material, in one paragraph — scored as
**1 stop**. The gate spent a full generation (~76 s on this CPU tier) re-writing an opener that had
already done its job. That is a **false positive on shape**.

**And the retry it rejected was rejected for the wrong reason.** Attempt 1 put Confiteria Ideal *in*
**San Fernando** — both are fed menu items, welded into a false location about 30 km apart, which is
the carried **false-geography-with-real-names** class — and served "a small fried egg with a side of
salted ham" from a confitería. The gate was right to discard it, but discarded it on **line count**,
having no view of the weld at all. Alignment, not detection.

**The one true rescue is not clean either.** Nusa Penida attempt 0 was genuinely thin — Atuh Beach
alone, 76 words. Attempt 1 reached three stops and broke its own chronology inside them: *"The light
drizzle fell just after noon"* → *"The sun rose slowly, painting the cliffs"* → *"Atuh Beach greeted
me in the morning"*. It also confabulated against attempt 0's own figure (a "700-step cliff" became
"the 400-m steps"). The gate traded thinness for incoherence and, by its own criterion, called that a
pass.

**⇒ The gate is safe and does not need reverting — it can only ever keep the better-or-equal opener by
its own test — but at n=2 it has not earned its ~15% latency.** The likely fix is to count **named fed
items** rather than lines, which is a measurement the code can already make: `countNamedMenuItems`
does exactly this matching over the menu, and S93 has now decided the pins join that pool (§3).
**Deliberately not changed this session** — S93 builds nothing. It goes on the S95 list.

*(Small instrument note: the retry generation logs no `Itinerary attempt` line — ten openers produced
ten log lines across twelve generations. The retry is present in the record's `attempts`, so nothing
is lost, but a log-only read undercounts.)*

## 2. The clue-surface audit — the preliminary finding confirmed, and one thing it missed

Nothing generates clues. `narrator.clue(` has **zero callers**; `queuedClues` is drained at
`GameSession.kt:808` and **never written**; `clue_reveals` is `[]` in **60/60** S92 records (and
10/10 of this session's). **This is by design** — decision #9 of
[`test-2-ladder-build`](../../plans/test-2-ladder-build.md) deleted the clue lens machinery because the
rung axis replaces the attention-domain axis, and S80 executed it alongside the E2B removal.

Three independent belts hold it shut, which is why nothing half-works:

- `GameScreen.kt:248` — `private const val CLUES_AVAILABLE = false`; the button is not rendered.
- `GameState.kt:31` — `totalLensRounds` is **never assigned**, so `askForClue` returns at
  `GameSession.kt:628` even if the button were enabled.
- `GameSession.kt:839` — `startPrefetch` logs *"the lens rotation is retired; Phase 3 builds the
  ladder"* and sets `prefetchComplete = true` so the UI does not hang on a queue that will never fill.

**Survives, reusable as-is**

| thing | where | note |
|---|---|---|
| `PlaceNarrator.clue(system, user, seed)` | `PlaceNarrator.kt:32` | model-agnostic strings; the seam is clean and needs no change |
| `tryFulfillClueRequest` | `GameSession.kt:800` | drain + timeline + record + leak-flag all work; only the **fill** is missing |
| `askForClue`'s `countryReached` gate | `GameSession.kt:620` | already rung-0 routing in embryo |
| `RevealedClue` / `TimelineEvent.ClueRevealed` / `timeline` | `GameState.kt:144,156` | the chat interleave is done |
| the Ask-Pip button + its label logic | `GameScreen.kt:255–292` | intact behind the flag, deliberately (S81 comment) |
| `namedInOpener` / `countNamedMenuItems` | `GameSession.kt:941–978` | the S57 dedup, S81-updated to take `Listing.name`; `count` → `filter` yields the named set |

**E2B-shaped — do NOT port** (checked, not assumed — [[feedback-port-every-surface]])

- **`buildClueCellUserMessage`** (`Prompts.kt:546`) takes `menuItems: List<String>` — the **pre-S81
  flattened shape** — plus a `ClueLens`, a `grounding` section whose sources are *deleted* (`getAround`
  removed S81, `eateries` merged into the balanced menu), and `steerByRegion` off
  `PlaceContext.language`. **Its only callers are nine tests in `PromptsTest.kt`.** The S82 verdict
  finding repeats exactly.
- **`buildLensViabilityUserMessage`** (`Prompts.kt:~603`) — the S12.6 two-stage gate, textbook E2B
  compensation ([[feedback-subtract-dont-port-for-new-model]]).
- **`ClueLens` + `CLUE_LENSES`** (`Prompts.kt:271, 524`) — the replaced axis, carrying ~250 lines of
  S32→S57 tuning history. **One live thread remains:** `RevealedClue.lens: ClueLens?`
  (`GameState.kt:145`) is the last reference from the game into the dead machinery.
- **`Persona.CLUE_VOICE` / `LENS_VIABILITY_GATE` / `QA_GATE` / `QA_VOICE`** (`Prompts.kt:175–232`).

**Missing entirely:** the rung chain, per-rung material, failure-altitude routing, clue generation
itself — and **`BonsaiPrompts` has no clue prompt at all**. Its whole surface is `OPENER_SYSTEM_V9/V11`,
`OPENER_TASK_V9/V11`, `VERDICT_SYSTEM_V6` and `OpenerAngle`.

**`totalLensRounds` does still encode the deleted lens axis** — it is a rung count now. Same for
`ClueRevealRecord.lens: String` (`SessionRecorder.kt:55`). Both renames belong in Phase 3.

**What the audit found that the plan did not list:** `OpenerInfo` (`GameState.kt:119`) carries
`pickedItems` and `reserveMenu` (both the same `stops` list) but **not `nearPins`**. The pins reach
the *recorder* (`OpenerCell.nearPins`, `GameSession.kt:1183`) and die there. So any pin-fed clue costs
one field on `OpenerInfo` — trivial now, exactly the retrofit §4 of the plan warned about.

## 3. The two decisions (user)

**Ladder scope → build the SKELETON first, serve only the town rung.** Rung state, failure-altitude
routing, the 3-guess reset, reveal-and-advance, arrows and bands-within-the-rung are all structure and
cost no fetch; the upper rungs **degrade to arrow-only**, which Phase 1 already allows for. Rejected:
town-clues-with-no-structure (fastest to a clue on screen, but leaves the ladder's structure untested
longest) and upper-rungs-first (four sessions before anything is played). **The reason is the one that
decided it: structure problems invalidate content work done underneath them**, and the road's own
question — *does the ladder read as progress, is the tap-fest gone* — is a question about structure.

**Clue pool → the near-pins join the un-named menu items.** The pins are the higher-resolution channel
(S88's ~3× naming lift), they carry a QID which is also the image channel's key, and S91 already dedups
them against the menu on exact match. The cost is the one `OpenerInfo.nearPins` field above. Taken now
rather than at S96 precisely because it is a plumbing decision that gets awkward once clue generation
exists.

## 4. The decision re-ordered the session map

Worth writing down because the map in the plan does not survive the choice unchanged. As written, S94
was the upper-rung data layer and S95 the skeleton. **Skeleton-first inverts that**: the town rung
needs **no new fetch** — the menu and the near-pins are already fetched for the opener — so the
upper-rung data layer is not a prerequisite for anything until the session that serves those rungs.
Building it first would put four sessions of retrieval in front of the first played game, which is the
exact cost the decision was taken to avoid. The map already anticipated half of this: its S98 row reads
*"the upper-rung fetch **if S93 chose the skeleton-first path**"*.

**So the data layer moves down and the skeleton moves up**, and the numbering follows the work:

| was | is |
|---|---|
| S94 upper-rung data layer | **S94 the ladder skeleton, clues stubbed** |
| S95 skeleton | **S95 town clues** |
| S96 town clues | **S96 playtest the feel + the S68 debts** |
| S97 playtest + S68 debts | **S97 the upper rungs — data *and* clues, together** |
| S98 clue quality + upper rungs | **S98 the end-to-end read** |
| S99 end-to-end read · S100 Track-B | **S99 the Track-B write-up** |

The arc gets a session shorter, and the first playable game moves from four sessions out to one.

## What this changes for the sessions after it

- **S94 inherits a fix, not just a build:** `stopCount` should count **named fed items**, not lines.
  The gate stays a failure test either way — this is about what "failure" means.
- **S94 must add `OpenerInfo.nearPins`** as part of the skeleton's plumbing.
- **S95's clue pool is decided:** menu items the opener did not name, **plus** the near-pins it did not
  name, dedup via `namedInOpener` turned from a `count` into a `filter`.
- **The image keying amendment stands** ([`image-channel`](../../plans/image-channel.md)): key on what the
  opener **named**, not on pin category — the same `filter`, read the other way round. The fetch half
  is now a side-item on S94, to be dropped rather than run long.

## Records

`docs/test-results/session-93/gate-verify/` — ten records, fresh random draw, rotating angles, arm A
+ near-pin. `ab-anchors.json` alongside. Device records cleared after the pull
([[feedback-clear-device-records-after-pull]]).
