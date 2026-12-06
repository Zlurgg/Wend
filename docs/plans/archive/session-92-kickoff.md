# S92 kickoff — paste this to start

> The handoff written at S91-close. The full plan is
> [`session-92-the-voice`](session-92-the-voice.md) — arms, rules, and the run mechanics. `CLAUDE.md`
> carries the S91 state. This file is the short version you paste into a fresh session.

---

**S92 — the voice, and the enumerated ban.** Read [`session-92-the-voice`](session-92-the-voice.md)
first; it has the arms, the rules and the run mechanics. `CLAUDE.md` carries the S91 state.

**Where things stand.** S91 settled the opener's *structure* and confirmed it on ten unseen anchors:
close = *"Close on one detail, then stop — with your last sentence finished"*, wind bullet out, pins
deduped against the menu, `WATER` re-phrased. 252 tests green, every arm byte-exact and re-runnable.
What is left is the **voice** — ten openers still read as one, and S91 measured why without acting on
it.

**Run these in order.**

1. **The simile shape arm.** 177 similes across 60 openers, one per ~2.9 sentences, and **93% require
   a comma in front of them** — they hang off the sentence's spine rather than forming it. So
   constrain sentence shape (*"Short sentences — one thing in each"*), name no similes. Do **not**
   open with a ban; S86 measured the last prohibition ignored 27/60. Watch what the constraint costs —
   naming lives in those same trailing appositives, and clue density is the game.
2. **The enumerated ban.** The system prompt forbids *"no made-up dishes, **signs**, **notices**,
   **dates**, addresses, **prices**, or history"* — and the openers invent signs (*a sign that said
   "Crawford Co-op, 1909"*), playbills, dates (*"a cold April day"* on 20 August), prices and history,
   **in the ban's own order**. S86 already found this shape once, in the country rail that leaked the
   term it named. Remove the enumeration, keep the rule.
3. **The thin opener.** 3–4 in 50 are unplayable — D.C. gave 75 words and one named place off an
   18-item menu; San Diego gave 58, 231 and 44 words on an *identical* menu. That is sampling, not
   prompting. It does not re-open `ITINERARY_ATTEMPTS = 1`: propose one retry on a **viability gate**
   (under ~100 words, or fewer than two named places), which is a failure test, not a quality
   ranking — the user's own rule is *we cannot code for "best", only gate failure*.

**Four rules that are not negotiable, and S91 broke one of them.**

- **Only removal establishes cause.** The scaffold contains its own words in every prompt, so a
  presence test shows correlation and nothing else.
- **One variable per arm.** S91 changed a close's object *and* its verb in one arm, got +57% words,
  and could attribute none of it — the re-run showed the verb was carrying all of it. An arm that
  cannot attribute its own result is not an arm.
- **A fresh draw per arm, both sides run on it.** Never inherit a baseline from an earlier draw. The
  one exception — holding the menu fixed across three variants of the same thing — must be said out
  loud when taken.
- **Judge by reading, not by counters** — a full human read of every opener, asking *does it read well
  and does it give real clues to the location*. The counters missed both of S91's worst failures.

**Two traps in the numbers.** Seeds are drawn per game, so menu-matched is not sample-matched. And
leak counts ran **0, 5, 1, 2, 2, 4** across six near-identical batches — unreadable at n=10, and
nearly every flagged term is a name we fed ourselves.

**Also carried:** `the air (was) thick with…` opens 25% of all recorded openers (count it on arm 1
before giving it its own); the leak rail is blind to states (*"the first real Texas brew"*); false
geography with real names (*"La Lombarda in the heart of **Glasgow**"* on an Aberdeen game) is worse
than a leak because a player can chase it.

**Not optimising for CPU** — that steer stands.
