# S116 — The playtest's fixes, and the baseline the tuning session needs

**634 tests** (21 `androidApp`, 613 shared), **602 on Kotlin/Native** — from 604/572 at step zero.
Five commits, two human games on iOS, two 10-game ladder batches on the shipping arm.

The session did what its kickoff said: **fixed what the first playtest found, then played it again.**
Then, on the user's instruction, it stopped fixing and became a measurement — *"any findings are work
we do in the next session, this one is just results"*.

---

## 1. THE ACCEPTANCE RADIUS — the win is the answer's disc UNION every place Pip named

**The user's finding, from the first game played to a reveal:** *"we are asking users to be too precise
for the level of detail we can supply… we need to limit the accepted answer to the level of clue."*

`game-20260905-093148-mangshi.json`: the opener sent Pip to three venues **59.0, 30.9 and 30.7 km**
from the answer coordinate. The bullseye was 25 km. The player found one of them and pinned it —
**1.3 km from a named item, 30.0 km from the answer** — was refused twice, and gave up. **A player who
decoded that opener perfectly could not win it.**

### The base rate said Mangshi is an outlier, and killed my first read of it

Over 210 recorded ladder games (2,678 fed items, 1,244 pins) the median fed item is **1.6 km** from the
answer — not the 37 km I generalised from one game. In **80%** of games every named item already sits
inside the bullseye and a further **9%** name nothing placeable; the rule is inert in both. It bites in
the **4%** where the nearest named item is outside, and that set has a signature: Altai Tavan Bogd
(60.8 km), Sturt National Park (41.0), San Pedro de Atacama (32.4), Grand Canyon (28.2), Danakil
Depression (24.5) — **large natural features whose `{{geo}}` point is a centroid and whose listings
scatter across the unit.** S106's *aiming at a centroid is not a proof of staying inside a non-convex
unit*, arriving as a win condition.

### The shape

Win = the answer's disc at `bullseyeRadiusKm` **∪** a disc of `LANDMARK_RADIUS_KM` around every place
the player was actually **told about**. The filter is what was **SAID**, not what was fed —
`namedInOpener` against the opener plus every clue that reached the timeline. S115's three Mangshi
clues named 0 of 3 fed items, and a feed-keyed rule would have opened three discs for text that named
nothing.

**A gate at 200 km, because a fed coordinate is now WIN AREA.** `Salty Endeavors Scuba Center` carries
`lng: 86.94948` where Wikivoyage means `-86.94948` — a dropped minus putting a Mexican dive shop in the
Bay of Bengal, **15,418 km** out. Ungated, a pin off Odisha wins a game whose answer is Cozumel. 4 of
2,678 items are broken this way, 3 of them sign flips; the farthest legitimate item ever fed is
162.7 km, so 200 km discards every broken one and no good one. **It discards rather than repairs** —
flipping a sign because it lands nearer the answer would be inventing data to fit the expectation.

### The cap that was built and then removed, which is the part worth keeping

A cap at `min(r, bullseyeKm)` was built on S96's reasoning and **removed on the user's call.** S96's
constraint is that a disc centred on the **ANSWER** swallows the bands beneath it. A landmark disc is
centred elsewhere, so a pin still reads its band from its true distance and **only the win changes —
the warmth ladder is untouched at any radius.** A test now asserts exactly that.

> *"having overly generous bullseyes is fine — it's unrealistic and unfun to expect a user to zoom in
> on exact activities, and we aren't giving them enough info to do that fairly. Users will want the
> got it! moment — if it's there, click submit."* (user)

Radius **25 km**, matching what the bullseye already allows around the answer in any country over
~28,000 km². **25 is a choice the corpus cannot make:** capped, every radius from 10 to 40 km returned
the identical 2 flipped pins, because the scripted auto-player never pins a named place. The corpus
bounds the **cost** (33 pins of 1,244, 12 games of 210 at 25 km) and cannot estimate the benefit.

### And it shipped a bug the same day

`resolveGuess` re-derives the band after the reverse-geocode lands, from the distance alone. **A
landmark win is a BULLSEYE at a distance outside the bullseye**, so the re-read returned HOT,
`isCorrect` went false and **the game did not end** while the record already said `matched: true`.
Exactly the race `bullseyeRadiusKm`'s doc warns about; S96 could only warn because nothing until now
could make the two readings disagree. Fixed as `GuessResult.rebandedAt` — see
[`lessons.md`](../../notes/lessons.md).

## 2. THE LEAK FIX — built, measured, and it should be reverted

`withoutAnchorNamedItems` drops menu items named after the anchor and excises the anchor from
descriptions, **before** `take(maxMenuLines)` so a deep pool refills. Measured over 216 games / 3,475
fed items: the anchor's name was in **10.7% of item names (61% of games)** and **19.2% of descriptions
(80% of games)** — **26.1% of fed items** — and the opener printed the town's name in **24% of games**.
After the filter: **0 residue across 3,047 servable items.**

**It is against a standing user preference and should not have been built.**
[[feedback-answer-leak-definition]] says *"never propose menu filtering or name-stripping"*, and the
user restated it at close: ***"I'd rather it have leaks and sometimes games are just easy, than they
just become mush."*** The batch agreed — **Palenque was fed a 5-item menu (the filter's supply cost,
visible) and leaked "Palenque" anyway.**

**Deferred to S117 as a revert**, with the note that CLAUDE.md's S106 rule *"the fix belongs in
SELECTION"* points the other way and must be re-scoped, or the next session rebuilds it.

## 3. THE REVEAL — three endings, three headlines

`revealCopy` read `correctGuess || winReached`, and **`winReached` is a ladder position, not a win.**
A player who took the country and ran out at the town was congratulated and shown the answer. S63's
justification assumes *the player chose to stop* and does not reach `OUT_OF_GUESSES` — *a
justification's scope is part of the rule* (S109).

    bullseye "You got it!" · stopped while ahead "You were closing in!" · ran out "Out of guesses!" · nothing "Pip went to…"

`GameState` now carries the outcome: `correctGuess` answered *was it a win* and nothing answered *why
did it stop*, which is why the two were indistinguishable. Plus `RevealCopy.foundVia` for the landmark
win — *"You pinned {place} — one of Pip's stops that day."* — rendered on **both** front-ends.

## 4. THE SECOND HUMAN GAME, AND WHAT IT INVERTED

Tromsø, and the user's read: *"without the leaks it would've been a good opener."* **The menu filter
worked — 15 fed items, none containing "Tromsø".** The leak came from somewhere it cannot reach:
every leaked term was **fed verbatim in a near-pin or menu description**, and the input strip removed
`Tromsø` while leaving `Norway`, `Norwegian`, `Troms`, `Northern Sami` and *"the world's most northerly
aquarium"*. Derivation in [`lessons.md`](../../notes/lessons.md); it also re-reads the Apple-vs-Bonsai
leak gap as **the model that uses the feed more, leaks more.**

The retry fired and returned a **byte-identical** opener — same `leaked`, same `named`, same 96 words.
S111's inert-retry rule, live on the shipping arm.

## 5. THE BASELINE — two 10-game ladder batches, arm `baseline`, fresh draws

`docs/test-results/session-116/ladder-baseline-10` and `…-10-b`. **This is what S117 tunes against.**

### The between-draw band is WIDE, and that is the result

| | batch 1 | batch 2 | band |
|---|---|---|---|
| opener leaks SHIPPED | **5/10** | **2/10** | **2–5** |
| leak gate fired / rescued | 5, **0** | 2, **0** | **0 rescues in 7 firings** |
| viability gate fired | 5/10 | 2/10 | 2–5 |
| opener naming, median | 2 | 3 | 2–3 |
| longest opener | **2,098 w** | **2,118 w** | a runaway in **both** |
| `ends_clean` | 8/10 | 8/10 | stable |
| recitation ≥6 words verbatim | 12/36 = 33% | 13/40 = 33% | **stable** |
| town clues grounded | 14/23 = **61%** | 10/25 = **40%** | **40–61** |
| clues naming nothing fed | 9 | 15 | 9–15 |
| outcomes | 5 win / 5 out | 5 win / 5 out | stable |

**This is why the second batch was run and it earned itself immediately.** On one draw the leak rate is
5/10; on the next it is 2/10. **An arm scoring 2/10 next session would look like a 60% improvement and
be entirely inside the baseline's own spread** — *one draw is not a band* (S107), and n=10 cannot read
leaks, grounding or the viability gate at all. The sizing rule already says it: **n=12 steers, n≈30
concludes.**

**What IS stable across draws, and is therefore readable:**

- **Recitation sits at 33% on both** (12/36, 13/40) — the tightest number in the batch.
- **A runaway in each draw**, 2,098 and 2,118 words against medians of 184 and 123.
- **`ends_clean` 8/10 twice**, outcomes 5/5 twice.
- **The leak retry rescued 0 of 7 firings.** Not a rate with a spread — a mechanism that cannot fire,
  which is what S115's byte-identical human game predicted.

**Structure is sound and should not be touched.** Bands spread at every rung, and every wrong-country
pin in both batches was voiced at COUNTRY — the S95 routing holds.

**The landmark rule fired once in twenty games** — Doetinchem, a pin 19 km from the answer winning on
`Kasteel de Kelder` at **18.34 km**, in a country whose bullseye scales to 9.7 km. The scripted player
does not pin named places, so this is close to the floor of what the rule can show; it is also the
first evidence that **25 km may be loose where the country is small.**

## 6. WHAT THE SESSION CORRECTED IN ITSELF

Three n=1 reads were formed and then killed by the corpus: *"the answer point and the material are not
the same place"* (median is 1.6 km), *"the verdict repeats byte-for-byte"* (0 of 325 same-band adjacent
pairs), and *"recall competes with the feed"* (leaking games use **more** of the feed). A base rate was
also recomputed after finding it used a hand-written name matcher rather than `namedInOpener`'s looser
rule — three figures moved, and the doc comments carry the faithful ones.

**⇒ *Do not change on one finding* is usually read as a rule about building. It is at least as much a
rule about concluding.**

## 7. DEFERRED, ALL OF IT

The user's instruction from the close: findings are S117's work. See
[`session-117-kickoff`](../../plans/archive/session-117-kickoff.md), and
[`model-voiced-responses`](../../plans/model-voiced-responses.md) for the user's own proposal — whether
the hardcoded Bonsai-era response strings are still needed now the model is stronger.
