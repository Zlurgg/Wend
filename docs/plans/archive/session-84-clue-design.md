# Session 84 — design the clue setup (a design session, no code)

> Called by the user at S81 close, on noticing that removing "Ask Pip for a clue" left **nothing in
> its place**. It sits after the port audit ([`session-82`](session-82-port-audit.md)) and the read ([`session-83`](session-83-the-read.md)).
> A design session — review, decide, write it down; no product code ([[feedback-session-separation]]).

## Why now

The game currently has **no clue affordance at all**. That is a deliberate consequence, not an
oversight — S80 deleted the E2B lens rotation because it was structurally incompatible with a
guess-responsive ladder (every clue was generated *before any guess existed*), and S81 hid the button
because it advertised something that no longer arrives. But it means the loop the whole product rests
on — read, narrow, guess again — currently has no *narrow* in it.

The ladder that replaces it has been designed on paper across four sessions and **never played**. Its
component parts have been measured; the assembled experience has not. So before building it, go over
what those sessions actually established and settle the questions they left open.

**What is being reviewed is a real body of measurement, not a blank page.** The point of the session
is to arrive at a clue design that is *decided* rather than accumulated.

## The material to go over (in order)

Read for what each *settled* and what it left open — not for a summary.

| Session | What it established about clues |
|---|---|
| **S57** | Clue **newness** is the hard constraint: a clue must surface a NEW named thing or skip. Hard-dedup against what the opener NAMED; don't feed the opener to the narrating lenses. Also the first "E2B armature floor" call. |
| **S65** | Restructured the economy: clues locked until the country is reached, pre-win leak rails lifted, freed clues re-aimed as **town-narrowers**. Barely playtested. |
| **S67** | First interactive playtest — and `clue_reveals=0` in **all six games**. The post-win town clues were never once exercised. |
| **S68** | **The finding that broke the S65 premise:** E2B clues resolve to **country/region level at best and hard-leak the town at worst** (Chipping Norton named the town; Lake Alfred gave "Taste of Florida Café"). The town hunt was already running on **arrow + warmth geometry**, not on clues ⇒ clues' real home is a **response to a failed guess**. |
| **S75** | The **tiered narrowing ladder** adopted as the design: fire at the altitude of the failure, 3-guess reset per tier, reveal-and-advance, arrow at every tier. Absorbs the old "responsive-clue-on-miss" idea. |
| **S76** | **Test 1 — the gate passed:** all three tiers have real clues on Bonsai, zero leaks; the **region tier is not arrow-only**. Produced the clue **recipe** (grounding-rail task · pick-one at town · eat-first section order · keep captions) and two mechanisms: [[project-1bit-vivid-detail-hijack]] and [[project-clue-task-framing-steers-confab]]. |
| **S79** | The ladder is **already in the data** — `IsPartOf` resolves 20/20, mean **5.3 rungs** ⇒ country→region→town is the *floor, not the design*. Rung selection must be **content-driven**. Bands operate **within** the current rung. Clue latency stops being hidden ⇒ **speculative prefetch is required, not optional**. |
| **S80** | **Don't feed the continent rung an article** — it works from *recall*, and its job is to move a wrong-continent guess onto the right continent, not to narrow toward the answer. Sub-continent passes 4/4 but exists for only **4/10** chains. The middle band is the real find (**mean 4.9 usable rungs**), and where it fails it fails **thin, not high** ⇒ filter on **material**. Ladder depth **~15** flagged as probably too long, **with no capping rule chosen**. |

Current Phase 3 spec as it stands: [`test-2-ladder-build`](../test-2-ladder-build.md) §Phase 3.
Stage-by-stage reasoning: [`e2b-vs-bonsai-workflow-map`](../e2b-vs-bonsai-workflow-map.md).

## The played game (S81 close) — the clue-less loop, measured end to end

The user played the converted build to completion and it "highlighted what we spoke about with
clues". The record is worth reading before the design starts, because it is the first full game on
the converted pipeline and the first with **no clue path at all**
(outcome `GUESSED_CORRECTLY`, 52 minutes, `clue_reveals: []`). Record committed at
[`session-81-game-awashima-20260809.json`](../../test-results/session-81-game-awashima-20260809.json).

| # | pin resolves to | band | km | note |
|---|---|---|---|---|
| 1 | Thailand | COLD | 4,640 | |
| 2 | **Japan** | WARM | 206 | **country won — on the second guess** |
| 3 | Hokkaido Region | WARM | 501 | *further away than guess 2* |
| 4 | Hokkaido Region | WARM | 377 | |
| 5 | Japan | WARM | 158 | |
| 6 | Japan | HOT | 45 | |
| 7 | Japan | HOT | 66 | *backwards again* |
| 8 | Japan | **BULLSEYE** | 21 | won |

**Three things fall out of it, and they sharpen the questions below.**

**(a) The country was never the hard part — the opener solved it in two guesses.** Awashima's opener
named Kanon-ji, Kamaya Beach and Shop Kinbei; that is legible as Japan to anyone who has seen a
Japanese place name. So on this anchor the *upper* rungs — continent, sub-continent, country — had
nothing to do. **Six of the eight guesses were spent below the country**, which is exactly where the
ladder currently has the least design attention and where S80 measured the middle band to be strong
(mean 4.9 usable rungs; Uusimaa, Île-de-France, Chicagoland, Banff all read well).

*Caveat, and it matters:* **n=1, on an anchor with unusually legible names.** A generic European town
would likely invert this — S77 already measured openers naming 0–1 stops on some draws (Bangkok 0/4,
York 1/4). The honest reading is not "the upper rungs are useless" but "**which rung the player is
stranded at is anchor-dependent**, so a fixed ladder shape may serve the wrong altitude". That is a
design input, not a settled finding.

**(b) The town hunt is a pure hill-climb, and it visibly regresses.** Guesses 3→8 run 501 → 377 → 158
→ 45 → **66** → 21 km: twice the player moved *further away* (3 and 7). With no information beyond a
warmth band and an arrow there is nothing to reason *from* — only a gradient to feel your way along.
This is the S62/S63 tap-fest, still present, and it is the single clearest argument for the ladder.
**It also says where the ladder earns its keep: below the country, not above it.**

**(c) A verdict-voice defect, worth catching before it is designed around.** Guess 1, at **4,640 km**
and scored COLD, was voiced: *"You're not far off, but you're definitely in the wrong corner of the
world."* **"Not far off" contradicts the band it is voicing.** This is the same class as S77's
inversion (where subtracting the voice directive removed the addressee and Bonsai made itself the
subject) — the geometry is right and the prose fights it. S77's rule was that the band **gloss is
load-bearing data**; here the model has talked over it. Belongs to the verdict surface rather than the
clue ladder, but it is live *now*, and if the ladder is going to sit alongside these verdicts the two
must not contradict each other.

## The open questions to settle

These are the ones the prior sessions explicitly left open or flagged. Evidence is noted where it
already points somewhere — but none of these has been *decided*.

**1 · Ladder depth — the biggest one.** ~4.9 usable rungs × 3 guesses ≈ **15 guesses to reach the
town**. S80 called that "smaller than 21 but still probably too long" and chose no capping rule. So:
cap the rungs, cap the guesses per rung, make later rungs cheaper, or something else? This is the
question that decides whether the ladder is a game or a slog. **The played game is a data point
against the fixed shape**: it took 8 guesses with the country solved by guess 2, so a ladder that
spent 3 guesses each on continent and sub-continent first would have made a game the player was
*already winning* substantially longer.

**2 · Which rungs get served.** Every usable rung, or a selection? S79 says use every level available;
S80 measured that they are not equal — the continent needs recall-only, the sub-continent is strong
but missing from 6/10 chains, the middle band is mostly strong but fails when the source article is
thin (Alberta Rockies at 609 chars → "the car-park is located about 300 metres from the main
trailhead"). A **character floor** is a measured-usable proxy. Does selection happen up front, or
lazily as the player descends?

**3 · Does the country phase get clues at all?** S65 deliberately made the first three guesses
**opener-only**. The ladder changes the premise — a wrong-continent guess now has an answer for it. Is
the opener still alone, or does the ladder start firing immediately? **And the played game asks the
sharper version:** should the ladder fire at the altitude the player is *stuck* at rather than
descending a fixed chain from the top? There, the top three rungs were solved by the opener and the
player drowned in the bottom two.

**4 · The continent rung's task.** Recall-only, zero fetch, zero leak surface — but the identifying
signal is **buried**: within-continent overlap 0.146 vs cross-continent 0.095, a **1.53× ratio**,
because ~100 words of interchangeable atmosphere carry ~5 identifying words. S80 says the fix is a
**task** change (ask for food, signage, what people are doing, in Pip's grounded register — the S76
lesson that task framing steers confab). Worth designing now.

**5 · The Africa problem — a product question, not a technical one.** If stereotype is the *mechanism*
that makes the continent rung work, then **Africa resolves to savanna / mud-brick huts / barefoot
children every game**. North America is separately weak (*diesel, gas, industrial* — anywhere
developed). Decide what to do about both before building, because "it works" and "it is acceptable"
are different questions here.

**6 · Reveal-and-advance.** Settled on paper (exhaust 3 guesses → reveal that rung, move down). Never
played. Does it feel fair, or does it feel like losing repeatedly?

**7 · What the player actually sees.** The old model was a button that dispensed a clue. The ladder
fires *in response to a miss*. Is a clue pushed automatically with the verdict, or still pulled by
asking? Does the thread show which rung you're on, or is that hidden? This is where the removed
affordance actually gets replaced, and it hasn't been designed.

**8 · Prefetch and latency.** Speculative prefetch of the next rung is **required** — a clue is a
~20–25 s generation on GPU and far worse on CPU, and the old rotation was hiding it. What gets
prefetched, when, and what does the player see if they outrun it?

**9 · Newness across rungs.** S57's rule (surface a new named thing or skip) plus dedup against the
opener and prior clues. Altitude separation gives most of this for free — but the *thin* middle rungs
are where repetition would bite.

**10 · Channels not yet used.** The `alt=` native-script phrase channel is available today and carried
in `Listing` (17% of listings, 45% non-Latin) — S77's "a real phrase in the local language, unnamed"
ideal. Gated on an unmeasured question: does Bonsai render non-Latin script faithfully at 1-bit? Also
the typed fields (address, hours), whose value is being measured in S83.

## Constraints that are NOT up for redesign

Settled by measurement; changing them needs new evidence, not a preference.

- **The leak invariant.** Pip never bare-names the place in his own voice; naming a *handed* thing is a
  clue, not a leak ([[feedback-answer-leak-definition]]). Re-based in S81.
- **The model narrates, it never sources.** Zero-retrieval fails at 1-bit and leaked the town 7/20
  through an explicit rail (S78). Every clue is narrated from fetched material — except the continent
  rung, which is recall-only *because* it needs no place knowledge, only continent stereotype.
- **The clue task stays in the narrate-the-thing register** ("write what you saw there"), not
  "point at this place", which produced invented town-origin myths ([[project-clue-task-framing-steers-confab]]).
- **Lead the feed with the distinctive sections** — 1-bit latches onto the most vivid fed detail
  ([[project-1bit-vivid-detail-hijack]]).
- **Caption policy is per-altitude** — keep at country and below, strip at sub-continent and above.
- **Arrow at every rung.** Triangulation is accepted; the objective is engagement, not beating the
  player.
- **No hardcoded content.** Rungs from `IsPartOf`, forbidden terms from the data (label phrases +
  P1549 + P1705), win unit from P2046 ([[feedback-ai-driven-choices]]).

## Done when

A written clue design that answers 1–10 with reasons, marks each answer **measured** or **decided**,
and leaves Phase 3 as a build task rather than a design task. Update
[`test-2-ladder-build`](../test-2-ladder-build.md) §Phase 3 to match, rather than leaving two specs.

**No code.** If the design turns out to need a number we don't have, that becomes a scoped host-side
probe — named, not run in this session.
