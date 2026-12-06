# Session 97 — the town clue: the ladder serves content at last

> Kickoff: [`session-97-kickoff`](../../plans/archive/session-97-kickoff.md). Previous:
> [`session-96b`](session-96b-the-clamp-and-the-edge-that-was-not-a-wrap.md).
> **365 tests green** (was 344). Debug APK builds under `-PwendOpencl`. **And it was played**: a
> ten-game ladder batch ran on the emulator at the user's call, mid-session — the read is
> [`session-97/README`](../../test-results/session-97/README.md) and §7 below.

Every rung below the opener has been structure since S94, and the town rung served a hardcoded string
that said so out loud. S97 replaces it with a generation, off a pool that was already in hand.

---

## 1. What was built, in one paragraph

`serveRungClueIfDue` became a suspend function. It draws a pool of **(fed menu ∪ near-pins) minus
everything already named** — by the opener and by every clue this game has already served —
renders it as the same `name — description` lines the opener's own menu uses, and generates one clue
against S76's measured recipe (`BonsaiPrompts.CLUE_SYSTEM_V1` + `CLUE_TASK_TOWN_V1`, ported byte-exact
from `read_clues.py`). **No fetch**: all three inputs have been on `OpenerInfo` since S94. One
generation, one retry on a hard failure, never best-of-N. Only the TOWN rung serves; the upper rungs
stay arrow-only until S99.

## 2. Three decisions that were not the obvious ones

### (a) Ship the measured recipe including the clause we have measured inert

S76's clue system prompt ends *"Never judge a thing (\"lovely\", \"amazing\", \"the best\")"* — which
is, word for word, the ban S86 **removed from the opener** after measuring it firing **0/60** on
Bonsai along with eleven unbanned synonyms, and after finding it does active harm: a fed description
reading *"one of the best new bakeries"* contains a forbidden *string*, so the whole line looks
unusable. That argument transfers on its face. It is a property of the model, not of the surface, and
the clue feeds three listings where the opener feeds thirteen, so a line lost costs four times as
much.

**It stays anyway.** This surface has no baseline at all, and
[[feedback-validate-channel-before-refining]] is explicit: prove the channel is used before
optimising which variant to send. Shipping the recipe means a disappointing first read belongs to the
recipe rather than to an untested edit made before anyone had read a single clue. The subtraction is
written up in the KDoc as a well-formed one-clause arm, and it is the first thing to try if the clues
come back dry.

### (b) The forbidden set is scoped to the rung — and that is where the bug was

The leak rail's forbidden set has always been `forbiddenPhrases`, i.e. the **whole answer**: the
town, the country, its demonyms, the language, the native label. That is right for the opener, where
the player knows nothing. It is wrong for a clue, which is served at an altitude the player has
already reached — **at the town rung the country is not a secret, they were told it in the chat
several bubbles up**, and refusing a clue for saying it would refuse clues for repeating the game.

So `forbiddenAtOrBelow(chain, rungIndex, ctx)` walks from this rung down. The first draft read the
ban off **chain membership** — country terms are forbidden if the COUNTRY rung is at an index ≥ where
you stand — and a self-review of the diff found the hole: **a degraded chain has no country rung at
all.** S96's Baku resolved at no zoom, so the chain is a bare town rung, the player stands on it from
the first guess, and *nothing has been established* — but a membership test frees the country name in
exactly the game where it is still the whole secret. The rule is now the same question the map
constraint asks: **is there a COUNTRY rung ABOVE where they stand**. Established, not merely present.

⇒ **A scoping rule keyed to what is in the structure is not the same as one keyed to what the player
has been told, and they diverge precisely where the structure degrades.**

### (c) The record had no text field, so the read this session exists for was impossible

`ClueRevealRecord` carried a rung, a timestamp and a leak flag. That was enough while the clue was a
stub — a batch only had to prove that *a* clue fired. From S97 the clue **is** the deliverable and the
read is a human one ([[feedback-good-clue-not-no-defects]]), so a record with no text would have made
the session's own question unanswerable offline. It now carries `text`, `fed_items` (what the pool
was, after every subtraction — without it "is it grounded?" and "is it new?" have no denominator),
`leaked`, `named`, `attempts` and `duration_ms`.

And it carries **`served: false`** rows for a clue that was attempted and not delivered. A rung that
silently serves nothing is indistinguishable on disk from one that was never asked — which is
S96b's reader lesson arriving one session later at a different surface.

## 3. The gate: two failures, two different rules

The kickoff's instruction was *one attempt with a failure gate, not best-of-N*. Two things can fail,
and they are not the same kind of thing, so they do not fail the same way:

| failure | rule | why |
|---|---|---|
| **the clue leaks** (rung-scoped, handed names stripped) | **refuse**, and if both attempts leak, serve **nothing** | a rule breach, the game's one hard invariant. Naming the town at the town rung ends the game with no play. The verdict surface already refuses on leak; unlike the verdict there is no deterministic fallback line, and a silent rung is the better failure |
| **the clue names nothing it was fed** (`MIN_CLUE_NAMED = 1`) | **retry once, then keep the first non-leaking attempt** | a viability failure, the clue analogue of the opener's `namedFedItems < 2` gate. Keeping the first is what stops it becoming a ranking |

The second gate is not fussiness about quality. A clue naming nothing it was handed is either mush —
which cannot narrow at any altitude, failing S76's first pass criterion outright — or a **paraphrase**
of a fed place, which is worse: S84's guesser-eval pilot measured that a paraphrased pin becomes a
**false pin**, sending a player after somewhere that exists in no data we hold.

## 4. The pool's ordering, and a conflation in the kickoff

The kickoff listed *"eat-first section order"* and *"the `alt=`-strip / keep-captions cleanup"* as
parts of S76's recipe to implement. **Neither applies at the town altitude, and neither has been
silently implemented somewhere.** Both are rules for assembling *prose article sections*, which is
what the COUNTRY and REGION rungs feed; the town rung feeds parsed Wikivoyage listings, cleaned at the
fetch boundary. S76's own ordering rule at the town altitude is the *opposite* one —
`fresh_town_listings` sorts **SEE/DO first**, because a place-anchored stop locates a town better than
a meal does.

So the pool is **near-pins, then SEE/DO, then everything else**. The pins lead because they are the
one line a player has any chance of recognising (S85: only 22% of fed listings resolve to a Wikidata
item at all, while a pin has an enwiki article by construction) and because the leading line dominates
a 1-bit model. Most pins will already be spent — S90 measured a fed pin named 44% of the time in the
primacy slot — and anything the opener named is subtracted here.

An item with a **blank description is dropped** rather than fed as a bare name: *"pick one thing and
write about what you saw"*, handed a name and no facts, is an instruction to invent them
([[project-clue-gate-principle]]). The near-pin fetch already drops a pin whose article has no intro,
so this is the same rule at the other end of the pipe.

## 5. A concurrency hole that only opened because the clue got slow

`GameState.clueRequested` now goes up **before** the generation rather than after it, and it joins
`canCommit`. Under the stub the flag was true for the length of one `_state.update` and it did not
matter. A real generation holds it for ~15 s, and without the gate a player could commit a second
guess inside that window — two `resolveGuess` coroutines racing on `guessesAtRung` and `rungIndex`,
which is the one thing the verdict's own 15–35 s window has always been protected from by
`verdictPending`. It also raises the "Pip is typing…" bubble the thread already knew how to draw, and
the Commit button says why it is disabled.

⇒ **Making a stub real can open a hole that the stub's speed was hiding.** Nothing about the clue's
logic changed; its *duration* did.

## 6. The test that was passing while asserting nothing

`LadderBatchTest` fed three listings — Alpha, Beta, Gamma — and a fake opener naming all three. The
moment the pool subtracted what the opener named, **the pool was empty in every game**, so no clue
was generated, a `served: false` row was written, and the existing assertion (`clueReveals` is not
empty, all at TOWN, at most three) **passed on data that could not produce a clue**.

The fixture now feeds six, of which the opener names three, and the fake narrator **reads the first
fed name out of its own user message** — the same trick the verdict fake already used, and for the
same reason: a fixed clue string would pass the grounding gate only by luck of which listings were
left, and every newness assertion would then be about the fixture rather than about
`buildTownCluePool`.

Each new gate was **mutation-checked** rather than assumed to bite (the S94 rule about decorative
regression tests): dropping the opener subtraction fails four tests, ignoring the leak fails the leak
test, and cutting the retry fails the retry test. The leak test needed a second pass — its first
version returned a clue that named nothing *and* leaked, so the **grounding** gate caught it and the
test passed with the leak check deleted.

## 7. The read — the batch ran, and the channel works

The user called it mid-session rather than carrying an unread feature into S98, which was the right
call: **it changed what S98 is.** Ten games, fresh random draw, 23 clues attempted, **22 served**,
every one grounded in fed material, **no leak reached a player**, and the ladder itself unchanged
(median 6 guesses, 5/10 won, camera 10/10). Full read in
[`session-97/README`](../../test-results/session-97/README.md). The four findings, shortest first:

- **The pool head is STICKY — 9 of 13 consecutive clues in a game were fed the same lead item.** The
  newness rule subtracts what has been **named**, and a clue can spend an item by **describing** it;
  the item then survives the subtraction and returns to the *primacy slot* of the next pool. Boston
  told the Saugus Iron Works story twice, Puerto Vallarta described the same pier twice. ⇒ **A
  newness rule keyed on OUTPUT only works if the output always names what it spent.** This is S76's
  third pass criterion failing, and it is structural, not a model failure.
- **"Pick one thing" is not obeyed.** Median **57 words** against *a sentence or two*, max 135, and
  three clues covered all three fed items at once — a gazetteer entry, which
  [[feedback-list-vs-story-5050]] scores half. It also spends the rung's whole pool in one go, which
  is part of why the third clue repeats.
- **The grounding gate reads 16/22, and by hand it is ~18/22.** Two of the six "named nothing" are
  the *matcher's* fault — `namedInOpener` wants every distinctive token, so `Canal Lighthouses` misses
  *"the Canal Light"* and `Saugus Iron Works National Historic Site` misses *"Saugus Iron Works"*. The
  other four are genuine paraphrases, which is exactly the false-pin risk the gate exists for. **The
  retry rescued 1 of 7** — a double generation on 32% of clues for a 14% rescue.
- **Invented detail is on this surface too, and the enumerated ban did not stop it** (consistent with
  S92): two invented street addresses, an invented sign, an invented showtime, and a 2,257 ft mountain
  with alpine plants above 6,000 ft. An invented address is the **false-pin** failure S86 deleted the
  signs invitation for.

Two shapes worth naming rather than fixing: **Washington, D.C./National Mall is structurally clueless**
— every attempt leaked and had to, because the town *is* Washington — and **the pool reaches outside
the town**, once outside the *country* (Brownsville's pool contained a cathedral in Matamoros, Mexico).

One instrumentation gap the read exposed was closed in-session: a **drop row now records the leaked
terms and the pool**, because "every attempt leaked" could not say whether the refusal was structural.

## 8. What this session did NOT do

- **Nobody has watched the clamped frame render.** S96b's one owed item is still owed, and it is ten
  minutes on the same device. The batch proves the camera fired (whole-unit 3, bulk-only 7); no human
  has looked at one.
- **Nobody has played a game by hand.** The batch is a scripted player, so the clue's *placement* in
  the thread, the typing bubble and the 15 s wait are still unjudged.
- **`buildClueCellUserMessage` and the `ClueLens` machinery are still in the tree.** They are
  confined to `Prompts.kt` plus nine test-only callers and nothing live references them; decision #9
  of [`test-2-ladder-build`](../../plans/test-2-ladder-build.md) says delete. Left alone deliberately
  — the diff was already seven files, and the trap it poses is to S99, not to today.
- **No prefetch.** Phase 3's *"speculatively prefetch the coarsest un-served rung"* is about upper-rung
  **material**, and the town rung fetches nothing at all. It belongs to S99 with the fetch it guards.

## 9. Cost, now measured

**Median 33 s per clue** on the emulator's CPU tier (22–69 s), up to three per game; ten games took
~55 minutes. It is inline and awaited on purpose — the scripted player must not place its next pin
while the previous guess's clue is still generating, and the batch would record no clues if it did.

## 10. What the read changed for S98 (decided with the user at close)

The read reshaped the next session rather than confirming it. Three decisions:

1. **Pre-generate the clues in the background** once the opener lands, so nobody waits. The queue was
   built for this — S94's own comment anticipated it — and we have been using it as a pass-through, at
   a measured median 33 s per clue *in game*. This **dissolves** two of the four decisions the read
   handed over rather than solving them: the retry's 32%-cost / 14%-rescue stops mattering when nobody
   is waiting, and the Commit lock stops firing.
2. **Reserve the top-ranked pins out of the opener's feed for the clues** (user), so a clue is led by
   something a player might recognise. Two facts settled it: **the menu is not ranked at all**
   (`balanceListings` is a balanced shuffle by section type — only the pins are ranked, best-first by
   sitelinks), and **the S79 note forbidding reserves was written before anyone counted** — median 20
   items fed, the opener names 2, **17 spare**. The risk is real and measured: reserving 3 leaves the
   opener no pin in **7 of 10 games**, on the channel S88/S90 measured as its main naming lever, so
   the opener's naming is S98's pre-registered check and the revert to 1 is named in advance.
3. **Partition the pool into disjoint 2-item slices**, which takes `namedInOpener` off the clue↔clue
   path and leaves it guarding only the opener boundary. ⇒ **S57's dedup-by-output still holds at the
   opener↔clue boundary; within a set of clues generated together, partition beats it.**

**S98b takes the flavour** — the user's own read, and it is structural: **the clue has no
attention-domain axis at all.** Decision #9 deleted `ClueLens` because *"the rung axis replaces the
attention-domain axis"*, but the rung axis has no resolution **within** a rung, so three town clues
run one constant task — a constant tic by S90's own rule. The opener rotates `OpenerAngle` on a gated
typed channel; the clue rotates nothing. `Listing.type` and `NearPin.category` gate a per-clue
question by construction, and Probe 5 measured that mechanism biting at this exact surface.

## 11. Files

`BonsaiPrompts.kt` (the two scaffolds) · `Prompts.kt` (`ClueItem`, `buildClueUserMessage`) ·
`GameSession.kt` (`buildTownCluePool`, `forbiddenAtOrBelow`, `generateRungClue`, `recordClueFailure`,
the seam) · `GameState.kt` (`ClueGeneration`, `canCommit`) · `SessionRecorder.kt` (the record) ·
`GameScreen.kt` (the button label) · `LadderBatchTest.kt` + `CluePoolTest.kt` (21 new tests) ·
`tools/read_ladder.py` (the clue read, refusing to answer on pre-S97 records) ·
`docs/test-results/session-97/` (the batch and its read).
