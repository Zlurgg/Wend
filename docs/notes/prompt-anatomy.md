# Prompt anatomy — every clause of the shipping opener prompt, and what earned it

> **Built at S152** for the user's S151 question: *"do we have a master doc / understanding of what each
> part of the prompting achieves, is our work a reasoned one?"* Kickoff:
> [`session-152-kickoff`](../plans/archive/session-152-kickoff.md) §1.
>
> **The short answer.** Every change since S117 was reasoned, paired and pre-registered. The prompt as a
> whole was not. **Of 32 clauses, 10 carried Apple evidence and 20 were inherited** from Bonsai or E2B and
> had never been removed on this model. **After S152's removals it is 15 and 15** (§4a): two were
> load-bearing, three were inert and are gone from the process arm, and one does double duty. Of the 10, two were only screened at n=12. The other two clauses
> are the conceit and the leak rule. Those are the premise and the invariant, so they are not rails.
> The inherited clauses are the removal queue in [§4](#4--the-removal-queue).
>
> **After S153 ([§4b](#4b--s153--the-inherited-clauses-on-apple-and-what-transfers)), every clause the kickoff screened has an
> Apple status:** one more is load-bearing (the close's target, double duty), ten are inert alone but not together (kept),
> scoping is kept, and the carry sentence is reworded. Still inherited: S3's naming core, S5, U6 and the U8 data.

## 0 · What ships, and the record it is pinned to

**The arm:** `wend-gen --arm seeded-default-joined-past` → `armRailsNamed` (`GameEngine.kt:360`) →
`ArmRails.DEFAULT.copy(deterministicSeed = true, openerRail = OpenerRail.V11_NO_SHORT_NOTE_JOINED_PAST)`.
- **System prompt:** `BonsaiPrompts.OPENER_SYSTEM_V11_NO_SHORT_NOTE_JOINED` = `assemble(note = null, close = PART_CLOSE_JOINED)`.
- **Task:** `plainTask(emphasis, TaskStory.JOINED_PAST)`. The emphasis comes from the rotating cell (`AnglePolicy.ROTATE`).
- **User message:** `buildItineraryUserMessage` (`harness/Prompts.kt`), with `FeedArm.A_DESCRIPTION`, `PinPlacement.FIRST`,
  `PinFraming.STOPS`, `maskAnswerTerms = true` (feed whole, cover at display) and `FEED_WIND = false`.

**Pinned to:** `docs/test-results/session-150/batch/game-20261113-180732-bisbee.json` (`git_commit 828c4e3`).
- **System prompt:** byte-identical across all 15 S150 batch records.
- **User message:** the same five fixed lines in every record, with only the angle cell varying (DID 6 · BOUGHT 3 · OLDEST 3 ·
  EATEN 2 · WATER 1).
- **Unchanged since:** `git diff 828c4e3 HEAD` on `BonsaiPrompts.kt`, `Prompts.kt` and `LiveFacts.kt` shows only the S151 loose arm
  added. The shipping text has not moved.

### The assembled prompt (Bisbee, verbatim; the 18-line menu is abridged to 3)

**System:**
```
You are Pip. You really go out into the world, then come home and jot down the day — never "imagined" or "dreamed". You were there.

Stay to what you were given. Name the real places below, by their names — that is enough. Do not invent anything else: no made-up dishes, signs, notices, dates, addresses, prices, or history. If you ate, eat only at the places listed to eat — don't turn another stop into a meal. If you weren't given it, leave it out. A short true note beats a rich made-up one.

Rules, obey exactly:
- The names in the list are yours to write, exactly as given — a place's own name is never off limits. If its description names the town, write the place and leave that part out.
- Never write the name of the town, city, country, or language yourself, and never say what language anything is written in.

Three stops, one day going by. Keep it tight and finish your sentences.
```

**User:**
```
You are in United States. Lean into what is particular to here.

Things you saw and did today:
- Mount Ballard — Mount Ballard, with an elevation of 7,374 feet (2,248 m) is located in Cochise County, Arizona, …
- St. Patrick's Roman Catholic Church — … a historic church on Oak Avenue, on Higgins Hill in Bisbee, Arizona, …
- Bisbee Mining & Historical Museum
  … (18 lines: near-pins first, then sights) …

Places you could eat and drink:
- Bisbee Breakfast Club — Open for breakfast and lunch, and particularly noted for their pancakes and omelets.
- Old Bisbee Brewing Company — Has a tasting room and offers tours of the brewery.

The weather on a Friday in November:
- overcast
- moderate rain over the day
- 15°C now, feels like 10°C
- high 16°C, low 6°C
Let the weather be something you felt at one stop, not recited.

Write it now — three stops, starting with the stop where you bought something, as one day going by rather than a list of places. Let something carry you from one stop to the next — why you went, how you got there, what happened. Write it in the past. Real specifics from what you were given, no generic scene-setting. Name the real places you went; if you ate, only the places listed to eat. Close on one detail, then stop — with your last sentence finished.
```

## 1 · The status key

| status | meaning |
|---|---|
| **REMOVED-LB** | removed on Apple and the read went worse, so it is load-bearing **on this model** |
| **SCREENED** | removed on Apple in a **screen**: one n=12 draw, a context since changed. Points the same way, concludes nothing |
| **ADDED** | added on Apple and tested against a control |
| **ALT-TESTED** | an alternative was tested on Apple and not adopted; the clause itself was never removed |
| **INHERITED** | evidence is Bonsai or E2B only. **Never removed on Apple** |
| **UNTRACED** | inherited, and its origin is not in the record |
| **INVARIANT** | the game's premise or the measured invariant. Not a rail, not a candidate |

Sizing, from CLAUDE.md: **n=12 steers, n≈30 concludes**, and **two human reads of one batch disagree on ~2 of 12**. So a
SCREEN row with *broken 0 → 2* is inside human-read noise on its own.

## 2 · The system prompt, in order

| # | clause (verbatim) | the job it does | evidence: session · **model** | Apple status | what removing it risks |
|---|---|---|---|---|---|
| S1 | *You are Pip. You really go out into the world, then come home and jot down the day — never "imagined" or "dreamed". You were there.* | The conceit. Pip really goes. | E2B persona → S70 v4 · **Bonsai**. In every variant, `MINIMAL` included | **INVARIANT** | The product. *"come home"* is also the S148 home-close word, but the control closed on home **0/12**, so the conceit is not what drives it |
| S2 | *Stay to what you were given.* | Grounding, statement 1 of 3 (S6, U15) | S70 v1 anti-invention · **Bonsai** | **SCREENED-INERT** (S153, n=12, with S6). In the `-trim2` bracket, which was REJECTED at n=30, but the probe puts the thinning in the task half | Confabulation, and an invented stop is a **false pin**, the most damaging failure for a guesser (S84/S90) |
| S3 | *Name the real places below, by their names — that is enough.* | Naming. *"that is enough"* caps how much else gets added | S70 v4 · **Bonsai**. S85 traced the name/ban collision to it | **INHERITED; *"— that is enough"* REMOVED-INERT** (S152, n=12 + n=30 in `-trim`): `named` 3 → 3. The phrase is gone from the process arm | `named` falls (naming is the clue, S77). **But *"that is enough"* is a cap phrase**, and caps are what S120 found harmful here |
| S4 | *Do not invent anything else: no made-up dishes, signs, notices, dates, addresses, prices, or history.* | Anti-invention, with an enumerated list | S70 v4 · **Bonsai**. S92 removed the list on Bonsai: **inert** (31% → 25%). **S120 `ban-plain` on Apple:** broken 0 → 2, one 820-word Bangkok runaway (×14 repeat) | **SCREENED twice, now INERT** (S153 n=12 on `-trim`: no invented names, numbers, quotes or documents; similes 3, inside the 0–3 spread). S120's *harmful* was one runaway on a context since changed. In the rejected bracket | Runaways (S120). Invented documents run ~21% even with it in (S92) |
| S5 | *If you ate, eat only at the places listed to eat — don't turn another stop into a meal.* | Food from the eat list only | S70 v4 · **Bonsai** (*"got a beer from a jeweller"*) | **INHERITED**, stated twice (U17) | Meals at non-eateries. **Its own measured Apple cost is bleed:** *"I did not eat"* in 3–4 of 30 (S150), *"the places listed to eat"* (Davenport, S150, a conceit break), and Kununurra *"ate at the Leisure Centre's … swimming pool"* got through anyway |
| S6 | *If you weren't given it, leave it out.* | Grounding, statement 2 of 3 | S70 · **Bonsai** | **SCREENED-INERT** (S153, with S2) | As S2 |
| S7 | *A short true note beats a rich made-up one.* | Grounding framed as length: *short* beats *rich* | S70 v3/v4 short-note purpose · **Bonsai** | **REMOVED-INERT (S152, n=12 alone + n=30 in `-trim`)**: nothing moved. **Gone from the process arm.** **A leftover:** S120/S121 removed ¶2 (*"a few short lines… Short and true, never long and embroidered"*) on Apple evidence, and this sentence from the same family stayed | Little, on S120's evidence: removing the short-note cap **helped** (median 94 → 122.5w, named 2.5 → 3.0, `ends_clean` held 12/12). Its anti-invention half is said twice elsewhere |
| S8 | *Rules, obey exactly:* | Marks the next two lines as hard rules | S70 · **Bonsai** | **SCREENED-INERT** (S153 n=12: leaks 1, inside the spread; the blank line kept, so the split stays) | Leak-rule compliance, if the header lends it weight. S119 found heading **words** do nothing on Apple, but the **split** does, and this header is a split |
| S9 | *- The names in the list are yours to write, exactly as given — a place's own name is never off limits. If its description names the town, write the place and leave that part out.* | Scoping: a listing's own name is allowed, and the town is dropped from its description | S86 · **Bonsai**. A data bind: 18% of descriptions carry the town (S85). **S120 `no-scoping` on Apple:** shortest median (72w), recites the feed, a wrong-town day (*Goondiwindi* on Boggabilla), broken 0 → 2 | **SCREENED twice, KEPT.** S153 n=12 read inert by count, but its one failure was the one it exists for (Narrabri recites *"Grade 2, formed, no steps, wheelchair accessible"* in name-led paragraphs), so it was held out of the bracket. Since **S125 the feed goes in whole** (the mask covers at display), so every description that names the town now reaches the model. The second sentence matters more now, not less | Thinness, recitation, wrong-town days (S120) |
| S10 | *- Never write the name of the town, city, country, or language yourself, and never say what language anything is written in.* | The leak rule, the one invariant every read scores on | E2B → S70 → S86 (*"yourself"*) · **Bonsai**. Byte-exact in every variant by design | **INVARIANT** | Not a candidate. (Known gap, out of scope: no region rung, S124) |
| S11 | *Three stops,* | The count. It also bounds length and is the leak control | S70 · **Bonsai**. **S148 on Apple:** dropping it inventories (`named` 2 → **10**; *"a few stops"* → 8) | **REMOVED-LB** (S148, two arms) | Inventory: a list read aloud, more names, more leaks |
| S12 | *one day going by.* | The arc | S77 v6 · **Bonsai** (it fixed the gazetteer once v4's scripted *"head home"* was dropped) | **SCREENED-INERT** (S153 n=12: story 11, no stacks). Stated twice (U12), and the task's copy carries it | Gazetteer. The task's *"as one day going by"* may carry it alone |
| S13 | *Keep it tight* | Length bound | S70 · **Bonsai**. **S151 `-loose` on Apple, n=12 blind:** cuts the short list-like draws AND holds back filler. Without it: *"I was there."* closes ×2, °C recited ×2, a loop; story 10 → 8 | **REMOVED-LB, both ways** (S151) | Filler, recitation, loops |
| S14 | *and finish your sentences.* | Termination | S70 v2 · **Bonsai**. Kept even by `MINIMAL` | **SCREENED-INERT** (S153 n=12: `ends_clean` 12/12; the only stacks, 3 on one anchor, at the line). Stated twice (U18) | Truncation. `ends_clean` is also the runaway detector (S113), so losing it blinds a gate |

**Already subtracted on Apple** (kept here so the queue does not re-add them):
- **¶2, the short-note framing.** Removed at S120 and adopted at S121.
- ***"two or three sentences each"*.** Removed at S148: a per-stop quota is a template.
- ***"from setting out to coming home"*.** Added at S148, then removed: a scripted endpoint becomes a constant ending.

The E2B rails (*"the next day"*, *"never judge it"*) came out at S86 on **Bonsai** evidence. The removal was never re-checked on Apple, but S150 measured `next_day` at **0** anyway.

## 3 · The user message, in order

| # | clause / block | the job it does | evidence: session · **model** | Apple status | what removing it risks |
|---|---|---|---|---|---|
| U1 | *You are in {country}.* | Country as steering. The only place the country enters | S46/S66 · **E2B** (withholding it costs distinctiveness). S86 removed its trailing ban | **SCREENED-INERT** (S153 n=12, the lean line kept: story 8, counters in the spread). The task/user half it sits in thinned the openers when composed (S153 probe). S126 named it the lead for the resident register (*"proud to be from Buffalo"*, 0.6%), **accepted, do not re-open** | Distinctiveness (E2B evidence only). Wrong-country colour |
| U2 | *Lean into what is particular to here.* | Pushes local particularity | **origin not in the record.** No session, KDoc or harness comment justifies it, and the only mention is S126's register note | **UNTRACED; S152 n=12: leans load-bearing**: blind story 8 → 5, counters flat | Unknown, which is the point. Plausibly blander openers. It may also be the half of U1 that invites *"from here"* |
| U3 | heading *Things you saw and did today:* | Labels the menu as Pip's day | S70 harness data shape · **E2B/Bonsai**. S90: *"saw"* is handed over here and in the close | **INHERITED.** S119 (Apple): heading *words* tested at p = 1.000 against placebos, so the words likely do nothing. The heading is a split | Low on S119's evidence. Hypothesis: *"saw **and did**"* over ~20 items asserts Pip did all of them, which invites inventory |
| U4 | near-pins folded at the top of U3 (`STOPS` · `FIRST`) | Primacy for the one line a player can recognise | S88/S90 · **Bonsai** (fed pin named 5–6/8 vs 19%) | **ALT-TESTED.** S118/S119: a separate heading cut wrong-place 50→18% / 44→28% (n.s.) for 35–55% less pin naming. Not adopted | *(placement, not a clause)* |
| U5 | up to 18 `name — description` lines, whole (mask at display) | The material | S81–S84 · **Bonsai** (A_DESCRIPTION, ceiling 18). S112 measured that it fits. **S125 on Apple:** feed whole, cover at display | **ADDED** (the mask decision, S125). The ceiling is **INHERITED** | *(data, not a clause)*. Fewer lines means less to work with. S90: position 1–3 named 60% vs 11% at 7+ |
| U6 | heading *Places you could eat and drink:* and ≤2 eateries | A separate food block for the eat rule to point at | S70/S81 · **Bonsai** (eat-first ordering, S76 clue read) | **INHERITED** | S5/U17 would point at nothing |
| U7 | heading *The weather on a {weekday} in {month}:* | Date as the weather's LABEL | S81 · **Bonsai** (live facts). **S123 on Apple:** as its own line, 3 of 5 openers opened on the date; as a bullet, weather went unused and a 3-day diary appeared | **ADDED** (S123, played games, small n) | Date-led openers, multi-day bleed |
| U8 | bullets: condition · day condition · °C now + feels like · high/low (wind **off**) | Real weather | S81/S90/S91 · **Bonsai** (wind was privileged 10/10 and is not fed) | **INHERITED.** °C recited **0–2** per batch (S150/S151); *a precise figure gets recited wherever it sits* (S77 → S123) | *(data)*. The °C figures are what gets recited |
| U9 | *Let the weather be something you felt at one stop, not recited.* | Weather felt, not reported | S90 · **Bonsai**: removed and restored, removal cost +15% words, one `ends_clean`, one `clean` | **SCREENED-INERT** (S153 n=12: °C 0, words 121 vs 132). In the task/user half that thinned when composed | Length and recitation (Bonsai evidence) |
| U10 | *Write it now — three stops,* | Task opener and count, twin of S11 | S70 · **Bonsai**. S148 changed both halves together | **REMOVED-LB** (as a pair with S11) | As S11 |
| U11 | *{emphasis}*: one rotating cell, e.g. *starting with the stop where you bought something* (EATEN / DID / BOUGHT / OLDEST / WATER; PLAIN fallback), gated on a typed channel | Varies where the piece starts. Primacy, and an exit from *"I walked…"* | S90 · **Bonsai**. **S119 on Apple:** `named a pin >5 km` 12/27 → 5/27, **p = 0.0156**, the arc's only significant row | **ADDED** (S119; in the S121 default) | Grounding (the S119 row), monotony |
| U12 | *as one day going by rather than a list of places.* | Arc against gazetteer | S77 v6 · **Bonsai** (labelled-list 5/10 → 0/10, together with S12) | **REMOVED-LB (S152, n=12)**: stacks 1 → 13 over 5 anchors, blind lists 1 → 5. Naming the failure **suppresses** it | Gazetteer. **And it names the failure mode:** S119 kept *list* out of placebo headings because *a runaway is list mode*, and the DID cell lost a contrast because *a contrast gets echoed back*. Neither test was run on this clause |
| U13 | *Let something carry you from one stop to the next — why you went, how you got there, what happened.* | Joins the stops | **S148 on Apple:** arm B alone *"joins, still stacks"*; composed into arc-three and joined, confirmed at n=30 (S149/S150) | **ADDED; the wording CHANGED at S153** to *"why you went, what happened on the way"* (`-onway`, n=30: bearings 12 → 7, end frame 11 → 12, every guard held; adopted into the process arm). **S152 n=12, *"how you got there"* removed:** bearings 2 → 0, story 8 → 6 (at the noise line). **n=30: bearings 5 → 3 (S152 published 5 → 1; the re-derived counter, S153) but the stock end frame 6 → 11, so the phrase does DOUBLE DUTY and stays.** A fix has to keep the movement and lose the invention | Stacked paragraphs return. **Known cost:** *"how you got there"* names no fed channel (no transport is fed), so it invites invented transport (S148, user Q3) |
| U14 | *Write it in the past.* | Tense | S77 v6 · **Bonsai** (present-tense drift). S149: *"The day is done:"* removed on Apple, **tense kept on purpose** | **SCREENED-INERT** (S153 n=12: **zero present-tense sentences on every arm**, guidebook voice included — Apple holds the past unprompted). In the task half that thinned when composed | Present-tense guidebook drift (Bonsai ~1/10) |
| U15 | *Real specifics from what you were given, no generic scene-setting.* | A register instruction: reportorial voice, so naming is idiomatic. Grounding, statement 3 of 3 | S76 clue rail → S77 v5/v9 · **Bonsai**. Removal cost naming **~15–20pp uniformly** | **SCREENED-INERT alone** (S153 n=12: story 12, `named` 2.5 vs 3.5 but inside the spread). In the task half that thinned when composed | Naming falls (Bonsai, strongly). The S77 v6 note says *"Real specifics"* also reads as *produce* specifics, which invites inventions |
| U16 | *Name the real places you went;* | Naming, twin of S3 | S70 · **Bonsai** (*"present but weak"*, S77 v7 note) | **SCREENED-INERT alone** (S153 n=12; `named` 2.5, shortest opener 55w). In the task half that thinned when composed | Naming |
| U17 | *if you ate, only the places listed to eat.* | Food rule, twin of S5 | S70 · **Bonsai** | **REMOVED-INERT (S152, n=30 in `-trim`)**: meals at a non-eatery 1 → 0, *did not eat* 3 → 0. **Gone from the process arm.** The bleed swings 0–3 between arms that all keep the clause, so it is not this clause's effect. Its measured Apple cost is the bleed under S5 (*"listed"*, *"did not eat"*) | Meals at non-eateries (the system copy stays) |
| U18 | *Close on one detail, then stop — with your last sentence finished.* | The close's target (one concrete thing) plus termination | S77 v5 → S90/S91 · **Bonsai**. Removing the target cost inventories + leaks (named 25 → 38, leaks 1 → 6). *"with your last sentence finished"* took `ends_clean` 22/30 → 29/30 | **REMOVED-LB, double duty (S153 n=12).** Without the target: blind story 9 → 5, list 0 → 4, recitation (max 29 copied six-word spans) — **but the stock close goes**, end frame 3 → 0. It keeps the piece on one thing, and it makes the flat close. A fix must keep the first job | Inventories, leaks, truncation (Bonsai). Hypothesis for the flat last line (*"The rain stayed."*, ~4/15, S151): *"one detail, then stop"* asks for exactly that |

## 4 · The removal queue

**Not candidates:**
- **S1 and S10:** the conceit and the leak rule (INVARIANT).
- **S11/U10 and S13:** the count and *Keep it tight*, removed on Apple and load-bearing.
- **U11, U13, U7:** the rotation cell, the carry sentence and the date label, all added and tested on Apple.

**S4 and S9 (ban, scoping) were only screened**, on a context that has since changed (¶2 present, strip era). They sit at the
bottom as re-tests, not as fresh candidates.

**Ranked by what each could cost if it turns out to be load-bearing, cheapest first.** Each one is a single subtraction from
`seeded-default-joined-past`, built OFF, run paired at n=12 to steer and n≈30 to conclude, with its risk row pre-registered.

| rank | subtract | why it is a candidate | the risk row to pre-register |
|---|---|---|---|
| 1 | **S7** *A short true note beats a rich made-up one.* | A leftover from the short-note family; S120 measured removing that cap as **the one helpful subtraction**. Anti-invention is stated twice more | invented documents/content; words max (runaway) |
| 2 | **U17** the task's *if you ate, only the places listed to eat* | A duplicate (S5 stays), and the only clause with **measured Apple bleed** (*"listed"*, *"did not eat"*) | meals at non-eateries; bleed count |
| 3 | **U2** *Lean into what is particular to here.* | **UNTRACED**: no evidence on any model. It sits beside the resident-register lead | blind story/picture read (blandness); register hits |
| 4 | ***"that is enough"*** in S3 (the naming sentence kept) | A cap phrase, the class S120 found harmful here | `named` in both directions (S148: guarded both ways); words |
| 5 | **U12**'s *"rather than a list of places"* (*"as one day going by"* kept) | It names the failure mode; never tested on either model alone | list/stack rows (`story_rows.py`); `named` up |
| 6 | **S12** the system's *one day going by* | A duplicate of U12's arc | gazetteer / name-led paragraphs |
| 7 | **U16** the task's *Name the real places you went;* | A duplicate of S3 | `named` down |
| 8 | **S8** *Rules, obey exactly:* | A Bonsai-era hard-rule header | picked + first-attempt leaks (the invariant's row) |
| 9 | **U9** *Let the weather be something you felt…* | Bonsai round-trip only | °C recited; words; `ends_clean` |
| 10 | **S14** *finish your sentences* (U18 stays) | A duplicate of U18's termination | `ends_clean`, runaways (it is the detector) |
| 11 | **U18**'s target *"Close on one detail, then stop —"* | The flat-last-line hypothesis | **expensive on Bonsai** (inventories + leaks); the flat-close count |
| 12 | **U15** *Real specifics from what you were given…* | Bonsai's register clause | **expensive on Bonsai** (naming −15–20pp); `named` |
| 13 | **U14** *Write it in the past.* | Kept deliberately at S149 | present-tense drift |
| 14 | **S2 + S6** the two remaining grounding sentences | Three statements of one rule | **false pins**, the costliest failure; off-anchor rows |
| — | re-test **S4**, **S9** | screened on a context since changed | as S120's rows: runaways (S4); thinness, wrong-town (S9) |

Ranks 1–4 are cheap: each is a duplicate, a leftover or untraced, and each has a measured or structural reason to expect no
loss. Ranks 11–14 carry strong Bonsai evidence of cost. They are on the list because *subtract, don't port* requires
it, not because anything suggests they are inert here.

**One thing the table cannot show.** S120 established that on this model **subtractions are more often harmful than not**
(three of four). The queue's prior is therefore *"this one is load-bearing too"*, and every arm has to beat the
baseline, not just hold it ([[feedback-prompt-tuning-beat-baseline]]).

## 4a · S152 — the first six removals, read

[`session-152-anatomy-arms`](../plans/session-152-anatomy-arms.md) (n=12, one blind read):
- *"rather than a list of places"* is **load-bearing**.
- *"Lean into…"* **leans load-bearing**.
- *"how you got there"* **does double duty** (n=30): it invents compass bearings (5 → 3 without it; S152 published 5 → 1, corrected at S153) **and** holds back the
  stock close (6 → 11 without it). It stays until a fix keeps the second job without the first.
- *"A short true note…"*, *"— that is enough"* and the task's eat rule are **inert** (n=12 alone, n=30 together) and are
  **removed from the process arm**: `seeded-default-joined-past-trim`.

**Two of the four "not understood" clauses turned out to be doing work**, which is S120's prior again: on this model, an
inherited clause is more often load-bearing than not.

## 4b · S153 — the inherited clauses on Apple, and what transfers

[`session-153-anatomy-arms`](../plans/session-153-anatomy-arms.md): twelve single removals from `-trim` at n=12, the ten that
read inert composed into `-trim2` at n=30, and the carry fix `-onway` at n=30.
- **One clause is load-bearing:** U18's target *"Close on one detail, then stop"*, and it does **double duty**. Without it the
  openers list and recite (story 9 → 5, list 0 → 4). It also writes the flat stock close the blind reader counted ~45 times
  in 167. It stays until a fix keeps the focus without the close.
- **Ten read inert one at a time** (S2+S6, S4's list, S8, S12, S14, U1, U9, U14, U15, U16). **Composed, they are not:**
  `-trim2` wrote a three-bare-names opener (*"Naas River / Bimberi Peak / Corin Forest Mountain Resort"*) and was rejected on the
  user's thinness bar. A repeat-seed probe put the thinning in the **task/user half**. The system half alone read like `-trim`.
- **Scoping (S9) was held out:** its one screen failure was exactly what it exists to stop, and S120 found the same.
- **The carry sentence changed:** *"how you got there, what happened"* → *"what happened on the way"*. Bearings 12 → 7, the stock
  close held. It is in the process arm, **`seeded-default-joined-past-trim-onway`**.

**The finding this part adds: a removal screen run one clause at a time cannot see a cost that needs two removals.** A duplicate
reads inert because its twin carries the job. The task's closing sentences read inert singly, and removed together the task
loses most of its body and the openers thin. **A single-removal screen finds the candidates; only a composed arm can clear
them.**

### The transfer table — Bonsai's verdict against Apple's, every clause tested on both

| clause | Bonsai | Apple | transfers? |
|---|---|---|---|
| S11 *three stops* · S13 *Keep it tight* · U12 *rather than a list* | load-bearing | load-bearing | **yes** |
| U18 *Close on one detail* | load-bearing (inventories, leaks) | load-bearing (lists, recitation) **plus** a cost Bonsai never showed (the stock close) | **yes, with a new side effect** |
| S9 scoping | load-bearing (a data bind) | screened harmful twice; kept | **yes** (screens only) |
| S7 *a short true note* · ¶2 short-note | load-bearing (florid-and-won't-stop) | inert / harmful | **no** |
| U14 *Write it in the past* | load-bearing (~1/10 drift) | inert: zero present tense on any arm | **no** |
| U15 *Real specifics…* | load-bearing (naming −15–20pp) | inert alone; part of the half that thins when composed | **no, alone** |
| U9 the weather line | removal cost +15% words | inert | **no** |
| S4's list of nouns | inert (S92) | inert (S153; S120's harm was one runaway) | **yes (inert both)** |
| S3 *— that is enough* · U17 the task eat copy · S12 · S14 · U16 · S8 · S2+S6 · U1 | duplicates / framing, weak or untested evidence | inert alone | — (no Bonsai verdict to transfer) |
| U13 the carry sentence | — (Apple-only) | added; reworded at S153 | — |

**Of the eight clauses with a real verdict on both models, four transfer and four do not.** The ones that transfer are the
**structural** clauses: the count, the length bound, the arc contrast, the close's focus. The ones that fail to transfer are
**compensations for a Bonsai failure Apple does not have**: florid length, tense drift, thin naming, weather recitation.
**That is the reusable answer:** a small-model prompt's structure survives a model change, and its compensations mostly do not.
Which clause is which cannot be read off the prompt. It costs one n=12 removal screen to find the candidates, and one composed
n=30 arm to clear them.

## 5 · Outside the prompt, noted only so it is not mistaken for settled

`temperature 0.5` is a borrowed Bonsai constant. S113 argued it works *against* the repetition failure, and temperature
1.0 moved the runaway *set* but not the rate. `top_k 20` **was** measured (S117). Both are decoder settings, not prompt
clauses.
