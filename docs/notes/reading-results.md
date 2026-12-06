# Reading a batch — the method, and what "good" means

**Read this when RESULTS LAND, before writing a conclusion. It is deliberately NOT auto-loaded**,
for the same reason as [`session-close.md`](session-close.md): it fires once per batch, at one moment,
and carrying it in every context window is the cost the budget rule exists to stop.

**Written at the S117 close** because that session read a table, called an arm a winner, and only found
out it was wrong when the user asked: *"make sure we are doing human reads of the results, its not just
about leaks — do they guide a user, are they interesting, well written, factually correct."*

---

## 0. State the GOAL before reading anything

A quality judgement needs a target or it collapses into a defect scan. The target is not in this file —
it is CLAUDE.md's **The conceit (load-bearing)** and the **design axioms**, and it is worth
re-reading rather than remembering:

- **The app is verbal Geoguessr.** Read Pip's writeup, guess where Pip went. **An opener's job is to
  be worked out from**, not admired.
- **Derive, don't hand** (user, S85). The player working the answer out of a named thing **is** the
  game. **Exposure is an accepted cost; MUSH IS THE ENEMY.** A safe, generic opener is a worse failure
  than a leaky one — *"I'd rather it have leaks and sometimes games are just easy, than they just
  become mush"* (user, S116).
- **Pip really goes**, and writes **to a friend who already knows where Pip is.** No headlining the
  guess, no faked intimacy, no invented recipient.
- **Voice is an OUTPUT** of (what Pip foregrounds × how it is structured), never an instruction
  ([[project-persona-voice-only]]).

So the question is never *"is this opener clean?"* It is *"would a player enjoy this and get somewhere
with it?"*

## 1. The four axes (user, S117 — use these words)

For every item, grade against all four. They fail independently.

| axis | what it asks | the failure it catches |
|---|---|---|
| **Does it GUIDE a user?** | could a player get closer to the place from this? | generic-anywhere prose; also the opposite — a giveaway |
| **Is it INTERESTING?** | would a person want to read it? | flat, safe, nothing to react to |
| **Is it WELL WRITTEN?** | does it read as prose, not a list or a template? | repeated frames, list mode, filler sentiment |
| **Is it FACTUALLY CORRECT?** | is what Pip says about this place true, and possible on this day? | recitation out of season, a demolished venue, an impossible walk |

**Grade good / flawed / broken and report the counts.** Say *"3 good, 5 flawed, 4 broken"*, never
*"no defects found"*.

## 2. The method — full, human, comparative

Carried in [[feedback-good-clue-not-no-defects]] and not repeated here. Three parts, each catching
something a per-item scan cannot:

1. **Full, not sampled** — every item, against the material it actually saw.
2. **As a reader, not a checker** — does it feel alive, is it stamped from one die, is the length right.
3. **Comparatively** — monotony and shared frames exist only *across* items.

**And read the FED MESSAGE before concluding anything about the model** (S116). S117 twice suspected
confabulation and twice found the "invented" detail had been handed over verbatim.

## 3. What the counters provably cannot see

**Single failure modes will defeat single quality metrics — write the failure mode that breaks each
metric** ([`methodology-principles`](methodology-principles.md) #5, and it predates S117 by a hundred
sessions).

Measured blind spots, all live:

- **A wrong-place day.** *"I spent the day in Southampton"* for a different anchor records
  `leaked: []`, `ends_clean`, `named 0` (S117).
- **A repeated FRAME.** *"a nice, cool day, and to go to a nice, cool X"* ×3 scores
  `worst sentence repeat = 2`, because the sentences differ by one word (S115 clues, S117 openers).
- **Recitation.** A guidebook with *"I drove to"* prefixed scores well on everything.
- **`named` runs INVERSE to quality** — three sessions running (S113/S116/S117). The recitation and
  list-mode openers score highest. **It is a grounding proxy and it is not a quality proxy.**
- **A leak counter FALSE-POSITIVES on a handed proper noun** — `American` inside *"Hunter Museum of
  American Art"* (S117).

**S118 — two of these are now COUNTABLE, and one still is not.** `tools/read_quality.py` measures the
repeated frame (worst repeated word 5-gram) and the wrong-place day (which near-pins the opener names,
and how far away they were), validated both directions against a human read of the same twelve.
**RECITATION remains blind on every instrument this harness owns.** And the counters are an addition
to the read below, never a replacement for it — the four axes are still graded by eye.

⇒ **never report an arm from its table alone.**

## 4. When the eyeball is not enough — the designed instrument

**Scorer-novel ≠ user-extractable** ([`methodology-principles`](methodology-principles.md) #14), and
**#25 is the designed answer**: run the downstream task itself at two knowledge levels and read the
**spread**.

The load-bearing insight is *why one judge fails*: an omniscient judge solves everything and returns a
flat 100% — it **cannot separate a giveaway from a clue**, because it recognises both. The **gap**
between a ceiling tier and a median tier is the signal. *Both tiers solve it* = giveaway. *Neither* =
mush. *Only the ceiling* = the design sweet spot. And **the spread is rung-dependent** — a saturated
rung tells you nothing, so match the tier spread to the rung being measured.

**The runner exists: [`tools/guesser_eval/`](../../tools/guesser_eval)** — runner, scoring, prompts,
corpus, tests.

**IT IS EXPLICIT-REQUEST ONLY** ([[feedback-guesser-eval-explicit]]) — heavy and billable, **never run
as standard work.** So the escalation is: do §1–§3 always; **propose** §4 and let the user decide.

## 5. Before writing the conclusion

- **A rate and a set are different findings** (S112) — say which places flipped, not just how many.
- **Do not change on one finding** (user, S106) — and it is *at least as much a rule about CONCLUDING*
  (S116, three n=1 reads killed by the corpus).
- **Count it against the corpus** before calling an n=12 observation structural (S117 did; it held).
- **A failed instrument's number is not published** — record that it failed and why (S117).
- **Break a corpus count down by session** — it can describe a dead architecture (S106).
