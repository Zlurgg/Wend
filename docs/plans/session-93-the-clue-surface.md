# S93 — the clue surface: verify, audit, decide

> Follows [`session-92`](../dev-logs/sessions/session-92-the-voice-and-the-inert-ban.md). This is a
> **short session by design** (user, S92-close: *"split the above into multiple sessions so as not to
> run long"*). It runs **one batch**, reads code, and ends in a decision — **no building**
> ([[feedback-session-separation]]).
>
> It opens the Test-2 arc. The build order already exists and is not being rewritten:
> [`test-2-ladder-build`](test-2-ladder-build.md) is the spine, and the **session map** at the end of
> this doc slices its phases into sessions that fit.

## Why the opener work stops here

S92 tried the last two prompt levers on the carry list and **both failed** — the simile engine did not
move on a shape constraint (per 100 words: 1.09 → 0.97, then 1.26 → **1.34**), and the enumerated ban
is inert. With S91 (close, wind, dedup) and S90 (the rotation) behind it, **the opener's wording is
out of cheap moves**, and S92 also measured *why the next arm would be unreadable*: the identical
prompt gave **17 then 28 similes** on consecutive draws.

**So the opener is done.** Not perfect — done. The remaining items are small, well-characterised, and
none blocks a playtest. The user's axis stands unchanged — *does each opener read well and give real
clues to the location* — and the second half of it is now the part with headroom, which lives in the
**clues**, not the opener text.

## 1. Verify the viability gate — S92's one open item

Built and unit-tested at S92 close, **never observed firing on device**. This is the whole device cost
of the session.

- Run **one** rotating batch: *"Run batch — rotating angles (×10, random)"*.
- Confirm in logcat: `Viability gate FIRED`, then `Viability retry PASSED` or `FAILED`.
- Confirm in the record: a game whose `opener_cell.attempts` has **two** entries, with
  `picked_attempt_index` naming the winner.
- Expect **~1–2 firings in ten** (measured 15/100 over the corpus). **Zero firings is a null result,
  not a pass** — say so and re-run once rather than declaring it verified.

**What to record:** the **rescue rate** — of the firings, how often the retry actually cleared three
stops. The gate is correct either way (it keeps the first opener on a second failure), but the rescue
rate decides whether it is worth its ~15% latency, and nothing predicts it yet.

## 2. The clue-surface audit — confirm before planning on it

**Preliminary finding (S92-close, worth 20 minutes to confirm):** the clue surface does not exist in
the app. Nothing calls `narrator.clue(`; `queuedClues` is drained (`.drop(1)`, `GameSession.kt:808`)
but never populated; `clue_reveals` is `[]` in all 100 recorded games.

**This is by design, not a regression** — decision **#9** in
[`test-2-ladder-build`](test-2-ladder-build.md) is *"delete the clue lens machinery (~1,000 ln) — the
rung axis replaces the attention-domain axis"*, and S80 executed it alongside the E2B removal. The
rebuild has always been **Phase 3**. The audit exists to establish exactly what survived, so Phase 3
is a build against a known surface rather than a guess.

Enumerate and write down, one line each:

- **What survives and is reusable:** `PlaceNarrator.clue` (the seam), `RevealedClue` / `queuedClues` /
  `totalLensRounds` (state), the "Ask Pip for a clue" button (`GameScreen.kt:268`), `ClueRevealRecord`
  (the record schema), `namedInOpener` / `countNamedMenuItems` (the dedup mechanism, S57).
- **What is E2B-shaped and must NOT be ported:** `buildClueCellUserMessage` (`harness/Prompts.kt:546`)
  and anything reaching into `Persona`. The verdict surface was found still E2B-tuned at S82 by exactly
  this kind of audit ([[feedback-port-every-surface]]) — assume the same here until checked.
- **What is missing entirely:** the rung chain, per-rung material, failure-altitude routing, clue
  generation itself.
- **Whether `totalLensRounds` still encodes the deleted lens axis** — if so it is a rung count now, and
  the rename belongs in Phase 3.

## 3. The decision this session exists to make — ladder scope

The one genuine fork, and it should be taken deliberately rather than discovered mid-build.

**The user's clue idea (S92-close):** draw clues from *"the 10 activity list that openers used"* — i.e.
the same fetched menu, using the items the opener **did not name**. That is exactly the settled
newness mechanism (dedup-by-output, S57 — [[project-clue-newness-locked]]), it costs **no new fetch**,
and it is the cheapest real clue surface available.

**But it is the TOWN rung only.** The settled ladder is N rungs off the `IsPartOf` chain, and the
upper rungs need data we do not fetch at runtime: a parent-region article, and country-level
language/dish. So:

| | **A — town-first** | **B — full ladder** |
|---|---|---|
| build | Phase 3 clue generation only | Phase 1 upper rungs **then** Phase 3 |
| sessions | ~2 | ~4 |
| playable when | next session but one | four sessions out |
| risk | the ladder's *structure* stays untested longest — and structure problems invalidate content work done under them | more built before anything is played |

**The recommendation is a third option: build the ladder SKELETON first, serve only the town rung.**
Rung state, failure-altitude routing, 3-guess reset, reveal-and-advance and arrows are all structure
and cost no fetch; the upper rungs then **degrade to arrow-only**, which the design already supports
(*"degrade to arrow-only if neither is usable"*, Phase 1). That gets the structure playable early —
which is where the road's own question lives (*does the ladder read as progress, is the tap-fest
gone*) — while the expensive upper-rung fetch waits until the shape is proven.

**Decide it in this session and write it down.** Everything after depends on it.

## 4. Two things the audit should also settle, cheaply

- **Does the town clue want the pins as well as the listings?** The opener is fed both. The pins are
  the higher-resolution channel (S88's ~3× naming lift) and carry a QID, so they are also the image
  channel's key. Cheap to decide now, awkward to retrofit.
- **Which items the opener NAMED is already computable.** `countNamedMenuItems` uses
  `namedInOpener(name, text)` per item — turning that `count` into a `filter` yields the named set,
  which is both the clue pool's complement *and* the correct key for
  [`image-channel`](image-channel.md). **That keying gap is this doc's one substantive amendment to
  the image plan:** keying images on pin *category* does not guarantee the pin appears in the opener,
  and an image of a stop Pip never mentioned is a **false lead a player can chase** — the same class
  as the false-geography failure already carried. Key on what was named.

## 5. Not in this session

The image **fetch** half moves to S94, where it sits with the rest of the retrieval work rather than
padding a decision session. It remains inert to the narrator and safe to land any time — the only
standing condition is *before an arm starts, never between the two sides of one*, and no further
opener arms are planned.

---

## The session map — Test-2's phases, sliced to fit

> **RE-ORDERED AT S100 CLOSE — one row inserted (user), everything below shifts by one.** The
> S100 read found the upper-rung feed monocultured on food and repeating per country, and the
> user's question was upstream of both: *have we skipped a step — what does the model know on
> its own?* Zero-data recall is measured at TOWN and at CONTINENT and **never at the two rungs
> just built**, so **S101 becomes the recall probe** and the image channel moves to 102. Same
> principle the map has been re-ordered on three times already: *do not tune a feed before
> knowing whether it is needed.*
>
> **RE-ORDERED AGAIN AT S95 CLOSE — TWO more rows inserted (user), everything below shifts by two.**
> S95 built both halves and they hold, but it surfaced enough that **the findings get their own
> session (96)**, and the **image channel is scheduled at last, as its own session (100), after the
> clue rungs are built**. The image ordering is deliberate and is the same principle the map has been
> re-ordered on twice: images keyed to what a clue *named* need the clues to exist first, and the 2–3
> cap is a budget against a finished ladder rather than a stub. Everything from the town clue down
> moves two rows.
>
> **RE-ORDERED AT S94 CLOSE — one row inserted, everything below shifts by one.** The S94
> clean ladder batch found Pip describing wrong-country pins as near misses (10 of 25 below-country
> verdicts), and the user's fix for it is structural rather than textual: **narrow the map to the unit
> the player has established.** That precedes the clue content by this doc's own §3 principle —
> *structure problems invalidate content work done underneath them* — because halving the search area
> beneath a tuned clue would invalidate the read. So **S95 becomes the map constraint + the verdict
> fix**, town clues move to 96, and each later row moves one. Session numbering follows the work, as
> it did at S93.
>
> **RE-ORDERED AT S93 CLOSE — the table below is the LIVE order; the pre-decision draft is in git
> history.** The scope decision (§3) came out **skeleton-first**, which inverted the draft's first two
> rows: the town rung needs **no new fetch** (the menu and the near-pins are already fetched for the
> opener), so the upper-rung data layer is not a prerequisite until the session that *serves* those
> rungs — and the draft's own late row already hedged *"the upper-rung fetch **if S93 chose the
> skeleton-first path**"*. Building it first would have been four sessions of retrieval before a single
> game was played, which is the exact cost the decision was taken to avoid. **One session shorter, and
> the first playable game lands one session out instead of four.** See
> [`session-93`](../dev-logs/sessions/session-93-the-clue-surface.md) §4.

Maps onto [`test-2-ladder-build`](test-2-ladder-build.md); phase numbers are that doc's. Each session
ends in something runnable, so an early stop leaves the repo coherent.

| S | session | phase | ends when |
|---|---|---|---|
| **93** | **the clue surface: verify, audit, decide** *(this doc)* | — | gate verified on device · surface audited · ladder scope decided |
| **94** | **the ladder skeleton** — rung state, failure altitude from the guess, 3-guess reset, reveal-and-advance, arrow every rung, bands within the rung, win unit from P2046 (`GIANT_COUNTRIES` deleted), upper rungs arrow-only. **Clues stubbed.** Plus the two S93 carry-ins (`stopCount` on named items, `OpenerInfo.nearPins`) and — only if there is room — the image fetch half | 3 (structure) | a full game plays end to end on device: guess → wrong rung → arrow → reset → advance → reveal |
| **95** | **narrow the board to the rung you earned** *(inserted S94)* — zoom the map to the established country/region off Nominatim's `boundingbox` (already returned, currently discarded) and **refuse a pin outside it** via the geocode we already fire, an out-of-unit guess costing nothing · plus **the verdict fix**: route wording and band span on *this guess's* failure altitude, leaving the counter monotonic · plus the two harness limits the reader now prints | 3 (structure) | a game cannot pin outside the unit it established, and a wrong-country pin that still gets through is described as one |
| **96** | ~~**the S95 findings**~~ **DONE** *(inserted S95, user)* — all four decided and built, **three against the fix the kickoff recommended**, each time because probing the data changed the question. the camera now **frames the whole unit** it re-frames to — its own bounding box, centred on it, at the region rung too (**it does not leak: the player was just told the unit**) — falling back to a `1.8 × sqrt(area)` square only when that box is an antimeridian *artefact* (the USA and France run −180…+180), then to centre-only, then to the globe. **15 of the corpus's 17 units frame whole** · the **bullseye scales** (`min(25, max(5, 0.05 × sqrt(area)))`), S68's debt discharged, and the jitter its premise rested on **does not exist** · Baku is a coarse-zoom **coverage hole**, so a **zoom-8 fallback with its geometry stripped**, not a retry · the script scales to the **established unit**. 338 tests. **Owed: the on-device camera check** — no device was attached, and it now has a log line and a record field to read it by | 3 (structure) | ~~the constraint is confirmed on a real game~~ — decided and built; the real-game confirmation carries into S97 |
| **97** | ~~**town clues**~~ **BUILT, UNPLAYED** — the stub became a generation off (menu ∪ near-pins) minus everything the opener *and* prior clues named, on S76's byte-exact recipe, **no fetch**; the forbidden set scoped to the **rung** (the country is not a secret at the town rung — but a **degraded** chain still forbids it, since nothing was established); leak ⇒ refuse, names-nothing ⇒ retry-then-keep; the record finally carries the clue's **text** and its **pool**. **365 tests.** Two items in this row were the wrong altitude or the wrong session: *prefetch the next rung* is upper-rung **material** and goes with S99's fetch (the town rung fetches nothing), and *images keyed to what was named* is **S100's row**. **PLAYED**: ten games, **22 of 23 clues served**, all grounded, no leak, ladder unchanged — S76's first two pass criteria hold and **the third fails structurally**, because the pool head is sticky (9 of 13 consecutive clues fed the same lead item) | 3 (content) | a played game gives real town clues that help — **yes, with four decisions handed to S98** |
| **98** | ~~**pre-generate, reserve, lock**~~ **DONE AND READ** — clues pre-generated in the background; the top-ranked pins **reserved** out of the opener's feed *above an `OPENER_MIN_PINS` floor* (**corrected mid-session by the user: the opener is fed first** — the unconditional hold-back cost it its pin in 7 games of 10, and the floor cuts that to 3); the pool **partitioned** into disjoint 2-item slices. **376 tests.** **Every pre-registered row passed** on the ten-game read: repeats 19 → **0**, wait 33 s → **0/25**, opener naming median **2** unchanged, gate **0/10**, grounded 73% → **80%**, no opener left pinless. One expectation **refuted** — 2 items per clue did *not* shorten it (median 57 → **67 w**) ⇒ *the pool size was never what made the clue long.* The findings are elsewhere and become S99 | 4 | ~~the read~~ **answered**: the ladder is unchanged and the clue channel works — what is wrong is *where* the clues are and *how* they read |
| **98b** | ~~**the clue's flavour**~~ **FOLDED INTO S99, and its TARGET MOVED.** The S98 read says the diagnosis was half right: the clue *opens* like the opener and then **stops sounding like anything after the first clause**, reciting the fed description with the dates and dimensions left in (*"…approximately 1086 kilometers from its source in the highlands of the Central African Republic"* — and the Senegal rises in **Guinea**) ⇒ **the failure is RECITATION, not sameness**, and the recitations are where the false facts are. The typed-channel question may still be the cure — *"what did you eat there?"* cannot be answered with a founding date — but it is now a hypothesis with a mechanism, run as **one arm** against the S98 batch. It also inherits: **the grounding gate and the goal have come apart** (the best-written clue in the batch scored `named = 0`) | 3 (content) | clues read as a person seeing something, not as an encyclopedia entry |
| **99** | ~~**prune first, then the country clue**~~ **DONE AND READ.** The prune is structural — a session auto-loaded **≈108 KB ≈ 27k tokens** and the `@`-imports had never been counted; four sections were **copies of files that already existed** and were removed rather than trimmed ⇒ **108 KB → 62**. The country rung serves clues, on its own prompt. Its blocker was **decided by counting it and the count inverted the decision**: the fed language is unique to its country in **32 of 79 games**, so it is freed only when official in **≥3 currently existing** states ⇒ *a relaxation written before anyone counted is not a relaxation*. **403 tests. READ (11 games): 3 served at COUNTRY, 0 leaks reached a player — and the clue works ONCE IN THREE.** The two failures are generic invention that **open with the same sentence**, and the clue is **twice as long** as the town's (113 w vs 59) ⇒ **one bare fed fact is not material**, S76's data-density finding arriving where it predicted. Also: **the grounding gate is wrong at this rung** (a clue that *uses* German without writing the word scores 0) · the opener leak fell 4/10 → 1/11 and **the gate did not do it** · coverage is **36% and correct** | 3 (content) | ~~a country-rung clue helps at its own altitude~~ **answered: not on one fact.** S76 fed language AND dish; we shipped half on purpose, and the half is not enough |
| **100** | ~~**the upper-rung FETCH**~~ **DONE AND READ.** The kickoff's frame was wrong and reading the harness is what showed it: S76's Test 1 fed **the unit's own article**, not *language + dish* — that phrase describes what the model WROTE. Ported byte-exact; country coverage **27% → 100%**, REGION serves for the first time, clue words **113 → 59**, 0 leaks, 0 retries, and a **clue-only batch** at ~7×. **The read moved every pre-registered row the right way and then found the real problem: 12 of 15 clues open on FOOD** (Eat is 35% of the feed and fed FIRST) and **both USA games open with the identical sentence** — one fixed article head ⇒ **the same defect twice**. Caps cut mid-word and the model welds the fragments (fixed at a sentence boundary); a caption with no full stop is welded and recited verbatim (**live**); `D.C.` is never stripped. **421 tests** | 1 (data) + 3 (content) | ~~material rather than one noun~~ **yes — and the material is the wrong material from a source nobody chose** |
| **101** | **what the model KNOWS, the rotation, and the source we never compared** — **DONE.** Recall fails at country AND region ⇒ the fetch is **load-bearing**; slice rotation built; Wikipedia vs Wikivoyage run ⇒ **do not swap**. See [`session-101`](../dev-logs/sessions/session-101-what-the-model-knows.md) |
| **102** | ~~**the leak rail + the rotation ceiling**~~ **DONE, TWO BATCHES.** The first device run of S101's rotation found a **ceiling** (caps 1,080 vs a 900 budget ⇒ every section fed every game ⇒ rotation reordered a FIXED set of facts) and two leaks the chain-built rail cannot see (*Honolulu*, *Ft*). Built: one matching rule for both halves with an **invariant test**, the rung's own P36/P38, and **per-section windows**. Second batch: strip defects gone — **and the chain hole CANNOT BE CLOSED BY ENUMERATION** (*Hershey*, *New York*, *the Kaaba*). See [`session-102`](../dev-logs/sessions/session-102-the-rail-and-the-ceiling.md) |
| **103** | ~~**the image channel**~~ **DONE, BUT NOT AS WRITTEN — the instruments first, then SUPPLY, and the build did not happen.** The row said *build both halves*; S102 left three defects in the reader that judges them, so a device batch would have reported wrong or uncomputable numbers, and fixing them came first. All three done (`typed_forbidden` on the record · the weld row's **five** false positives, not the two the kickoff named · the rotation warning judging one window when five decide the slice) plus a fourth found while validating the second — the name-strip strands a possessive. **Then both supply questions, and they are why nothing was built: keyed on what the opener NAMED, the pin channel is mean 0.98 images a game with 44% at zero, so the 2–3 cap is MEASURED AWAY** — and the unit channel's P41 coverage is 94% at admin-1 but its **placement needs a player**. Also an unplanned **maplibre-compose 0.15.0** port; the build did not compile on arrival. **444 tests.** See [`session-103`](../dev-logs/sessions/session-103-the-instruments-and-the-supply.md) | — (instruments) | ~~a played game shows blurred images~~ **not attempted — supply says design the FALLBACK, not the cap** |
| **104** | **the end-to-end read** — many games played properly · **guesser-eval only if explicitly authorised** ([[feedback-guesser-eval-explicit]]). Paste-to-start: [`session-104-kickoff`](archive/session-104-kickoff.md) | 4 | a judgement on whether the game works | **The gate for three things now: leak-by-fame (probe in front of it), PLACEMENT for unit-imagery clues, and the S103 map port, which is compile-verified only.** Both image BUILDS sit behind it — S103 answered *can they serve*, which is not a build order.
| **105** | **Track-B write-up** — [`track-b-clean-build`](track-b-clean-build.md) re-based; it exists and is already Bonsai-shaped, so this is a finalise, not a blank page | — | the plan that seeds the separate product build |

**Two rules carried into all of them.** Clue quality will hit S92's noise wall immediately: **a
stylistic count at n=10 is unreadable** (17 vs 28 similes, identical prompt), so judge clues by the
**full human read** ([[feedback-good-clue-not-no-defects]]) on the **50:50 of content and style**
([[feedback-list-vs-story-5050]]), not by counters. And **this is the bench** — throwaway engineering
bar ([[feedback-engineering-bar]]), no product scaffolding until the Track-B write-up.
