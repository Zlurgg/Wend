# Session 85 — resolvable AND readable, first time, every time

> Written S84 (2026-08-13), out of the arm-A read and the conversation that followed it. Supersedes
> nothing; it re-frames what the opener work is *for*. Evidence lives in
> [`session-84`](../../dev-logs/sessions/session-84-noise-floor-and-arm-c.md). The arm-C result folds
> in when it lands.

## The framing (user, S84)

Three questions, in this order, asked of every opener and every clue:

1. **Would a player be able to resolve this thing?**
2. **Is it well written and interesting?**
3. **Can we produce both, consistently — without generating several and picking from them?**

That is the product's actual acceptance test, and we have never scored against it. Every instrument
to date scores *absence of defects* — leaks, termination, ungrounded numbers, next-day — which is a
floor, not a value ([[feedback-good-clue-not-no-defects]]). An opener can pass every counter we own
and still be a lavender croissant beside an unnamed canal.

## Why now — what S84 measured

- **Naming is not noise, it is the game axis.** We have been treating naming as report-only because
  of its ~20pp draw variance. That was right for *scaffold discrimination* and wrong as a product
  judgement: the openers that work as a game are the ones that named one resolvable thing.
- **The model names 19% of what it is fed (91/474 item×candidate pairs), and that is compliance,
  not refusal.** The prompt asks for *"three stops"* against a mean menu of **15.8 items**. Three of
  sixteen *is* 19%. The failure is not that it ignores the data; it is that **nothing tells it which
  three are clues**.
- **Its own preferences are measurable but weak** — SEE 25% vs EAT 3%, menu lines 1–3 ~31% vs lines
  7+ 15%, 2–3-word names 21% vs 4+ words 16%, has-a-Wikidata-id 27.5% vs 15.8%. Directions replicate
  on S83's 60 candidates. So ordering and trimming the menu has measured leverage, and the
  resolvability signal is one the model *already* leans on slightly.
- **Paris/10th is the whole argument in one anchor.** Menu of 8 held Porte Saint Denis (a dated
  triumphal arch), the Canal St-Martin, Du Pain et des Idées, Palais des Glaces, Marché St-Quentin.
  The shipped opener named exactly one thing: **Baxo, a lounge bar** — the least resolvable item on
  the list — and referred to the canal and the theatre generically. The candidate that *did* name
  the bakery and the theatre was rejected for hitting the 400-token ceiling. The pipeline discarded
  the clue twice: once in generation, once in selection.
- **The pin signal we already hold does not cover the corpus.** `wikidata` is present on 0–79% of
  listings depending on the place — **zero for 6 of S83's 10 anchors**. Ranking on the field as-is
  would silently no-op on half of places, which is the same class of failure as S84a's silent
  reader bugs.

## Do I agree with the framing? Yes — with three sharpenings

**Agreed, and the third question is the one with teeth.** On our own numbers, best-of-N is not
paying for itself: attempt 0 already passes leak+termination **22/30 games** (S84 6/10, S83 16/20),
best-of-3 lifts that to **26/30** — one extra game per ten — and it costs 3× the latency. Worse,
S84's read found the picker actively choosing the *worse game-opener* in 4 of 10 anchors, because it
ranks on naming **count** and a count scores "Centre E. Leclerc" and "Arc de Germanicus" alike.

1. **Keep "retry on invariant failure" strictly separate from "generate several and rank".** The
   first is not what the user is arguing against and must survive: the leak rail is the game's
   invariant, and with a bare N=1 we ship whatever came out. Generate one → check leak + termination
   → regenerate only on failure reaches the same 26/30 at **~1.3 attempts mean, ≈50 s against
   116 s**. What gets deleted is *selection on quality*, which is the part we measured is harmful.
2. **"Consistently" is the hard word, so measure it as a distribution, not a mean.** S84's headline
   is that the anchor draw moves quality more than any lever we have tested (`ends_clean` 26/30 →
   19/30, leaks 1/30 → 7/30 on an unchanged arm). Report **per-anchor pass rates**, not batch means,
   or a lever that fixes six places and breaks four looks like progress.
3. **The error bar that survives pairing is seed variance, and we have never measured it.** Pairing
   on anchors removes the between-draw swing but not the seed swing — arm A and arm C draw different
   seeds by design. S84's interrupted arm C left 7 anchors that can be re-run at fresh seeds, which
   gives that number for free. **Do this before believing any paired A/B delta**, including arm C's.

Where I would push back slightly: question 1 and question 2 are treated as separate axes, and S84's
read suggests they are largely **the same axis** — every opener that was guessable was also the more
interesting one to read, because a real, specific, resolvable thing is what makes prose concrete.
The tension we should actually expect is not resolvable-vs-readable but **resolvable-vs-too-easy**
(see the difficulty band below).

## The user's read of the pilot (S84 close) — NAME THE THING

**"We are stripping useful clues down to vague mush… a distinct thing like the Louvre becomes
'I went to an art museum'. We can just have the Louvre — if the user knows that's Paris, great,
Paris should be easy for most people. The objective of preventing the user from guessing is
fighting with the purpose of the app."** (user)

The guesser pilot backs this with a mechanism stronger than "vague": **a paraphrased pin becomes a
FALSE pin.** Paris was fed Porte Saint Denis, Canal St-Martin, Du Pain et des Idées, Palais des
Glaces and Marché St-Quentin; it named only *Baxo*, a lounge bar. "The palace… the mirrors" sent the
expert tier to **Versailles**; "the canal" sent the casual tier to **Venice**. Both wrong, from
correctly-fed data.

**This is enforcement of existing policy, not a change to it** — S83 already recorded *"the goal is
to GUIDE the user to the answer, not to stump them"* ([[feedback-answer-leak-definition]]).

**One correction to the causal story: the leak rail did not cause the Paris failure.** That prompt
bans exactly three strings — the country name, the town name, the language name — and in the same
message instructs *"Name the real places you went."* The model was already permitted, and already
told, to name Palais des Glaces. Relaxing leak policy would not have saved that opener. So the two
issues are as the user split them:

1. **Selection** — leak is a hard gate at the top of the pick key and naming is the last tiebreak,
   scored as a flat count. Where the rail *does* wrongly discard: on district-slice anchors a
   candidate saying "Hofbräuhaus **München**" is scored a leak, penalising the very thing that makes
   the day legible. Narrow `detectLeak` so a parent-city name **inside a venue's proper name** is
   not a leak, and lift naming out of the tiebreak position.
2. **Realisation** — the model names **19%** of fed items (91/474), prefers short names to long
   (21% vs 16% at 4+ words) and sights to food (25% vs 3%). Whether the gap is instruction or a
   1-bit cost of copying exact multi-word strings is **open and testable**: A/B the naming
   instruction (position and force) as a single variable and read the naming rate.

**Read the result with the casual-tier guesser, not the counters** — the fabrication counters score
every sentence in the Paris opener as clean, because each is grounded in fed data. Only the guesser
sees that it points at Venice.

## The work

### 1. Can we even get the signal? (measure first, build second)

Before designing on it: what fraction of menu listings can be resolved to a Wikidata entity by
*search* (name + the coordinates we already carry), given the on-listing id covers only 0–79%? Run
it host-side over the S83 + S84 menus (20 anchors, ~300 listings) and report coverage per anchor.
**If search coverage is also poor for the thin places, the pin guarantee cannot fire where it is
most needed, and the plan changes shape.** Do not build the ranking until this number exists.

### 2. The pin, and the difficulty band

If coverage holds: take a retrieved fame measure (sitelink count is the obvious one — how many
language Wikipedias carry the thing) and use it to

- **guarantee one resolvable item in the menu, placed first** (primacy is measured: lines 1–3 are
  named ~2× lines 7+), and
- **choose it from a BAND, not the maximum.** Too famous ends the game in one word — accepted
  exposure under [[feedback-answer-leak-definition]], but it wastes the ladder; too obscure is
  unresolvable. In between is a clue. **This makes difficulty a dial on retrieved data instead of a
  prompt rail**, which is where S76–S79 independently kept concluding the levers live, and it hands
  the clue design a knob it does not currently have.

**Rule from the read: guarantee one pin, do not sort the whole menu by fame.** The openers that
worked had one resolvable thing *plus* texture; a menu sorted by fame is a landmark tour and loses
the Grand-Bassam lagoon.

### 3. The prune

The tail is the prize, not the food: lines 7+ are **60% of the menu** and are named 15% of the time.
Feeding ~8 chosen lines instead of ~16 roughly halves the largest section of a 1,276-token prompt and
buys back prefill — the one axis that reproduces across draws (±2%). Eat/drink is already capped at
2, so cutting it is a ~2-line saving and it drags the prompt's *"if you ate, only the places listed
to eat"* clause with it ([[project-directives-do-double-duty]]) — do it as a separate variable, not
folded in.

### 4. Score it against the framing

- **Resolvable** — mechanical proxy first: does the opener name ≥1 item whose fetched fame score is
  in band? Free, and it is the thing being optimised. The real instrument is the **guesser-eval**
  ([[project-guesser-eval-loop]]), which is exactly what question 1 asks — but it is
  explicit-request-only because it is agent- and billing-heavy
  ([[feedback-guesser-eval-explicit]]). **This session is the strongest case it has ever had; ask
  before running it, do not assume.**
- **Readable** — the human read, on the picked/only candidate, judged as a player
  ([[feedback-good-clue-not-no-defects]]). Add the **cross-anchor** sameness check S84 could only do
  by hand: a coat is tugged in 4 of 10 openers, "the wind" carries something in 6, five open with
  "I walked past". Within one opener that is voice; across ten it is a template.
- **Consistently, first time** — per-anchor pass rate at N=1-with-retry, against best-of-3 on the
  same anchors.

### 5. The `alt=` gate — native script as the median-resolvable clue

**User, S84 close: *"it'd be great to use the actual language as it is a great clue."*** Agreed, and
it sits exactly where S84 says the gap is. Script is the most **median-resolvable** signal there is:
hardly anyone can *read* Thai, nearly everyone can *recognise* it, and recognising it puts a casual
player in the right country. That is the inverse of the Newcastle failure — a pin the expert
resolved and the casual player couldn't. It is also the standing answer to
[[project-linguist-signs-data-not-prompt]]: Pip writing a real local phrase has always been a **data**
problem, because en.wikivoyage is romanised.

**We already fetch it and throw it away.** `Listing.alt` is populated on **28 of 158 listings (18%)**
in the S84 draw (S83 measured 33%; ~18 tok/anchor either way — cheap).

**It is a GATE, not an arm, because of an unmeasured prerequisite:** can a **1-bit** model reproduce
non-Latin characters faithfully, or does it garble them? Rare-script tokens are where extreme
quantisation is most likely to have lost fidelity, and a mangled Thai string is **worse than
nothing** — it is a fabricated sign. Feed Bonsai a handful of Thai / Cyrillic / Korean / Japanese
`alt` values and **read the output**. Binary answer, host-side, **no device, no A/B**. Only if it
passes does an arm make sense.

Three things the gate must get right:

- **Choose non-Latin anchors deliberately.** The S84 draw's `alt` values are mostly Italian and
  English translations (`Castle of Venus` → `Castello di Venere`), so a random draw would test
  nothing. Pick anchors in Thai / Greek / Cyrillic / Korean / Japanese / Arabic script on purpose —
  this is the one place the fresh-anchor rule does not apply, because the gate is about the *script*,
  not about generalising across places.
- **`alt` can leak invisibly.** `detectLeak` scrubs the **Latin** town name; it would not catch the
  town written in Thai or Cyrillic. Same class as the exonym hole S84 found (Yangon's *"Rangoon"*
  scored clean). Close both together, or the exposure counter under-reports by construction.
- **If it fails, the want does not die — the source changes.** The route to native script is then
  Wikidata native labels (P37 → P1705), which is the multi-source data layer's job, not the prompt's.

## Explicitly not in this session

- **The register question.** Whether a *chosen* stop gets named or called "the palace" is a separate
  axis from which items we feed, and S77's v6→v9 lineage says the prompt controls it hard. Inferred,
  not measured — it needs its own single-variable run and would confound this one.
- **A second model pass to pick the items.** Considered and rejected in the S84 conversation:
  picking a clue is a *fame* judgement, fame is recall, and 1-bit recall is the failure mode
  (S71, S78). It would select on vividness ([[project-1bit-vivid-detail-hijack]]) — Paris already
  shows the model preferring the lounge bar to the arch — for ~15 s more prefill per game, and that
  stage was deleted at S80 ([[feedback-subtract-dont-port-for-new-model]]).
- **The rail audit** — still its own session; this one hands it the best-of-N evidence.

## Runnable when

Wikidata-search coverage is a number; the pin-and-band menu is built or explicitly abandoned on that
number; one place-matched run scores per-anchor against all three questions; and the N=1-with-retry
shape is measured against best-of-3 rather than argued about.

---

## OUTCOME (S85, host-side only — §1 answered, §2 re-shaped, (b) and (c) read offline)

Full detail: [`session-85`](../../dev-logs/sessions/session-85-the-pin-is-not-in-the-menu.md).

**§1 answered, and it is the number that changes the plan: 22% of fed listings resolve** (85/388;
on-listing 16%, search adds 5pp). **The radius is not the limit** — 22% at 2 km, 22% at 25 km, and
200 of 227 unresolved listings have no coordinate-bearing hit at any distance. Median fame of what
does resolve is **3 sitelinks**; only 9% of listings sit in a 5–60 band and **8 of 20 anchors have
nothing in band at all**. Four anchors resolve **0%** — the thin places, where the guarantee was
most needed. The plan said this would change its shape, and it does.

**§2 is re-shaped, not abandoned: the pin becomes a FETCH.** Asking the inverted question — is
anything resolvable *near* the anchor — returns hits for **20/20** anchors, at least two at ≥10
sitelinks each. Shwedagon Pagoda sits 200 m from the Yangon anchor at 54 sitelinks and **was never on
the menu**; Warner Bros. Studios Leavesden sits 1.4 km from Abbots Langley, whose menu was Tesco
Express, Budgens and Spar. **Rank on retrieved fame; distance is a filter, never the sort key**
(Paris/10th's nearest high-fame hits are the 2015 attacks and the Paris Agreement; San Francisco's is
the Osborne 1 computer). Two hard constraints the data imposed: exclude the anchor's own admin chain
(in 13/20 the most-linked thing within 15 km *is* the answer), and **filter type by INCLUSION —
exclusion by superclass is measured to fail**, dropping Shwedagon via `work` while battles survive
because Wikidata's event root is `occurrence`, not `event`.

**(c) is real but small.** Every one of the 22 leak flags on record is a term **we handed the model**;
**zero** were reached from recall in 90 candidates. But splitting the gate on provenance moves the
pick in only **1 of 40** anchor-runs — the better openers S84 identified lose on naming count or
termination, not on the leak rail. Selection therefore rests entirely on the naming term, which is
why the fame signal had to be measured first.

**(b) is unblocked but not yet built** — `repick.py` takes a fame table and scores the weighted key
offline, so it can be read against the same 90 candidates the moment the fetch exists.

**Realisation, sharpened:** the model writes the **full proper name 83%** of the time when it names
anything, so "full placenames" is not a shortening problem. It *avoids* long ones — 7+ word names
0/8. A `wikidata`-carrying listing is named 23.4% vs 14.7% (1,986 pairs).

**Still owed, unchanged:** the `@600` ceiling run, the `alt=` gate (material confirmed: `alt` on
**26%** of listings, 96 non-Latin), the naming-instruction A/B (a), and the rail question — whether
`never name the language` suppresses adjacent legitimate material, which records cannot answer and a
rail-off arm can.

Next: [`session-86-rails`](session-86-rails.md), then [`session-87-near-pin-fetch`](session-87-near-pin-fetch.md).
