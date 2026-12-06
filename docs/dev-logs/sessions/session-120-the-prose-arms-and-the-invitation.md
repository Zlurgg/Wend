# S120 — the prose arms, and what an excision actually leaves behind

**668 tests** (21 `androidApp`, 647 shared, **639 also on Native**) — *corrected: the session reported 699 for four commits, which is right in its components and never added up (S115's slip).* Four commits, one five-arm screen, and
three findings that came from the user playing rather than from a batch.

A short session with an unusually high ratio of *conclusions* to *code*: two of the four commits are
documentation, and both correct something the project previously believed.

---

## 1. THE PROSE ARMS — three of four subtractions are HARMFUL

S119 left the prompt tier half-answered: the rotation fixed the **place** (`named a pin >5 km` 12/27 →
5/27, p = 0.0156) and left the **prose** where it was. Four arms aim at the prose and had never run.

**Composed on `seeded-rotate`, not on `seeded`** — rotate is the better arm on grounding, so the open
question is what improves the writing *on top of* it. Each arm differs from that base by one opener
rail, and every one is a **subtraction**, the only design that establishes cause
([[feedback-removal-establishes-cause]]).

**Run as a SCREEN at n=12, deliberately smaller than the S120 kickoff's n=30.** These rows are
distributional rather than rare-event rates, and 60 openers can be read in full where 150 would force
sampling. **That call was right for length and grounding and wrong for monotony** — see §2.

### The result

| row | base | ban-plain | minimal | no-scoping | **no-short-note** |
|---|---|---|---|---|---|
| words, median | 94 | 101 | 90 | **72** | **122.5** |
| words, max | 274 | **820** | 242 | 144 | 257 |
| worst sentence repeat | 1 | **66** | 2 | 1 | 1 |
| fed items named, median | 2.5 | 3.0 | 2.0 | 2.0 | **3.0** |
| named a pin >5 km | 4/12 | 3/12 | **6/12** | 2/12 | **2/12** |
| **human read — broken** | **0** | 2 | **3** | 2 | 1 |

**`ban-plain` re-earns a rail S92 found INERT on Bonsai.** Bangkok ran to **820 words** of *"I walked
there because it was the right thing to do."* ×14. A length rail turns out to be a property of the
(prompt × model) pair, exactly as a leak rate is (S111).

**`no-scoping` makes the thinness worse** — the shortest median in the pass — **recites** its feed
verbatim, and produced a wrong-town day: *"Today was a beautiful day in Goondiwindi"* on a
**Boggabilla** anchor.

**`minimal` is the recitation arm.** Gillette reproduced the Wikivoyage listing **including its
editorial voice**: *"It's Walmart, but it has to be listed because everyone, including all the locals
extolling the virtues of buying local still go here."* That is the guidebook speaking, not Pip. It also
**ungrounds** — 6/12 off-anchor pins against the base's 4.

**`no-short-note` is the only candidate and the prediction held.** Median **94 → 122.5** words, fed
items named **2.5 → 3.0**, frame 3×+ **1/12 → 0/12**, off-anchor **4/12 → 2/12**, no repetition or
truncation cost. **The double-duty check came back clean**: `ends_clean` held 12/12, so the short-note
framing was *not* propping it up ([[project-directives-do-double-duty]], asked and answered). Its cost
is **variance, not thinness** — the four richest openers in the pass, and also a 49-word one.

**⇒ The v11 scaffold's rails are load-bearing on THIS model.** The standing suspicion for the whole arc
has been that they are Bonsai compensation hindering a different model. For three of four that is now
**measured false**.

## 2. THE ROW THE SCREEN COULD NOT READ

**Monotony — the row the user's complaint actually turns on — was unreadable at n=12.** The same base
arm scored **24** shared 5-grams at n=30 (S119) and **0** here, because the *3+ games* threshold is far
harder to hit at 12. A baseline on a different denominator is not a baseline (S107). Recorded rather
than quietly dropped, because a 0 that looks like a win is worse than a gap.

## 3. RAILS MUST BE EARNED (user)

> *"If we don't need it we don't have it. Always only use rules / limitations if we need them."*

Stated on the opener cap: Apple runs on `headroomCap`, Bonsai on `OPENER_MAX_TOKENS = 400`, and **that
asymmetry is correct behaviour rather than an inconsistency to tidy up.** Bonsai's cap treats Bonsai's
florid-and-won't-stop failure; Apple does not have it.

A rail is not neutral — it is a cost paid on every generation, and one carried without a reason stops
being a decision and becomes furniture nobody can later justify or remove. **§1 is the measured half
and it cuts both ways**: three rails earned their place, one turned out to be furniture, and neither
half was knowable without running the removals.

**The corollary is about symptoms.** Apple's 2,000-word tail *looks* like an argument for a cap. It is
not — the cause is the decoder, and `seeded` takes the longest opener from 1,504 words to 218 (S117).
Fix the cause rather than adding a rail that masks it. Landed as a CLAUDE.md design axiom, with the
derivation in [`lessons.md`](../../notes/lessons.md) and as [[feedback-rails-must-be-earned]].

## 4. TWO QUESTIONS FROM PLAYING, ANSWERED FROM THE CORPUS

**"Why so many paragraphs compared to Android?"** — the premise is wrong and the perception is right.
**Median paragraphs is 3 on BOTH arms**, and Apple's median is *shorter*: 127 words against Bonsai's
197 (n = 680 / 485). What differs is the **ceiling**: Bonsai's p90 is 289 and its max **339**, because
400 tokens binds it; Apple's p90 is 328 and its max **2,118**, because nothing does. The played
opener at 346 words sat above Apple's 90th percentile — on Android that game would have been
*truncated*, not written shorter. Three things stack: the count instruction *"three stops"* **does not
bind** (S113), nothing physically stops it, and the app runs **greedy**, the arm with the fat tail.

**"Are we still holding the top-ranked pins in reserve?"** — yes, but **half the time there is nothing
to hold.** Across 690 recent games the reserve is **0 in 348 of them (50%)**, because `splitOpenerPins`
only takes the surplus above `OPENER_MIN_PINS = 3`, and **403 games are fed exactly 3**. That is S98's
deliberate floor: reserving the best three unconditionally left the opener with **no pin at all in 7 of
10 games**, on its strongest naming lever. The reserve buys **certainty that the best pin reaches a
clue**, not the pins themselves — the clue slices also lead with fed pins the opener never named, and
the opener names a median of 2 of ~20.

## 5. THE PALENQUE SPECIMEN — an excision leaves an INVITATION, not damage

A played game, and it falsifies the universal form of a claim S119 put in the verdict.

Fed, after `redactKnownPlace` removed the answer:
> *"…inside Temple XIII in the ruins of the ancient Maya city of **,** now the National Park, in the
> southern Mexican state of Chiapas."*

Written:
> *"It was a burial chamber inside Temple XIII in the ruins of the ancient Maya city of **Palenque**."*

**S119 measured 0 of 119 seeded openers naming a town absent from the feed and concluded the model
never supplies a redacted name from recall. The figure holds; the universal claim does not.**

**Both halves matter and they are different.** S89's excise-don't-repair decision **still holds** — the
model did not reproduce the scar, exactly as measured, and 47 of those 119 games were fed one. What it
did instead was **fill the gap** (S106, on the shipping path). So: an excision does not leave damage in
the output, **it leaves an invitation**, and it bites where the surviving material nearly determines
the answer. That is **leak by fame**, an accepted cost under *derive, don't hand*.

**The methodological half is the sharper one.** `detectLeak` catches the term; **nothing separates *fed
verbatim* from *supplied by recall*.** The whole S116/S117/S119 line — *every leak was fed verbatim* —
rests on a check that only ever asked whether the term appeared in the message. **A leak's PROVENANCE
is a separate question from its presence, and it has never been measured.**

**The same specimen carries three more known rules arriving together**, all on the shipping path:
- **A 5-item menu exhausted and then CYCLED** — 19× to **2,262 words**. Same anchor and same 5-item
  menu as S116's recorded Palenque case, replicated a session later.
- **The headroom cap was the only thing that stopped it** (`ends_clean: false`) — doing exactly the job
  S112 gave it, *stop a runaway, not set a length*. **A rail with a demonstrated need**, which is §3's
  test applied to itself.
- **Both attempts byte-identical** at seeds 80816 / 80818, so the leak gate and the viability gate both
  fired and neither could act, because the arm is greedy (S111).

## CARRIED

- **`seeded` is STILL not the default.** Three separate failures this session — the fat tail, the inert
  retry rails, the Palenque loop — trace to the app running the untuned decoder. It is now the most
  over-determined open decision in the project.
- **`seeded-rotate-no-short-note` earns an n≈30 confirm**, and that confirm is the only way to read the
  monotony row.
- **A leak-provenance counter does not exist** — new, from §5.
- **The context budget** — untouched again, and now the oldest owed item.
- **No Apple number has been measured on a phone.**
