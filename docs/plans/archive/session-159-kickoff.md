# S159 kickoff — the clue prompts, part 4: own words on invention alone

> **Seeded at S158** (user: *"B, then A"*). This is one more step on the clue side before step 3 of the road to G3
> ([`web-game-and-site`](web-game-and-site.md) §0.1). S158's n=30 confirm **did not adopt** own words: voice +5 against a placebo
> band of 35, invented −12 / −8 against 18 / 19. But **it is the only arm that lowered invention, in both batches and on both
> readers** (S157 10 → 4; S158 24 → 12 / 21 → 13, paired 7 worse / 19 better), and **about 1 in 5 control clues invents a fact**. That is the
> clue side's largest measured defect, on the *factually correct* axis. Record: [`session-158-own-words-confirm`](session-158-own-words-confirm.md)
> § Result. **Read [`tuning-rules.md`](../notes/tuning-rules.md) whole first.**

## The question

**Does *"Tell it in your own words, keeping names as given."* lower invented facts past a placebo band that a working placebo sets?**
Invention is the ONE verdict row. Voice is dropped as a verdict: any appended clause swings it ±35 (S158), so no plausible effect can clear it.

## Before the batch

1. **A placebo with nothing to act out.** S158's *"Kick off your boots and hang your coat on the peg."* landed in **20 of 118** clues:
   in a persona's system prompt, an imageable clause is something Pip did. The new one needs to be 50 chars, in the same slot, about
   neither the writing nor an action or object Pip could perform or see. Draft 2–3, then **check each against the S158 lesson before
   choosing.** Keep S157's notebook placebo as the second (it moved invention 24 → 29, with no clause content in any clue).
2. **Pre-register a VOID row for placebos:** a placebo whose content words appear in more than 5% of its served clues is void.
   Its numbers are reported and do not set the band. Count it with the S158 grep (`boots|coat|peg|notebook`, adapted).
3. **A real second reader** (S158: two subagents on one prompt agreed **99% / 98%**, a re-read and not independence). Pick one
   before the batch: **the user** reading a sample, **a different model** (`Agent` with `model` set), or a **reworded rubric**.
   Pre-register the independence check: agreement over 95% on invented ⇒ report as one read.
4. **Pre-register the verdict:** own words works if invented Δ < −band (band = the larger |placebo − control| over the
   placebos that are not void) **on each independent reader**, and the narrowing veto does not fire. Carry the veto as S158
   registered it, fed-free with plants. A split is not adopted. **Also register the signed alternative beside it** (does each
   placebo move invention UP?). S158's band scored a placebo moving invention UP as noise for own words' DOWN. Decide now which one
   rules, rather than after.

## The run

Exactly as S158 (`docs/test-results/session-158/confirm/read/` has `confirm_read.py`, `narrow_packet.py`, `verdict.py`). Fresh `--n 30`
on the control, then own words, the new placebo and the notebook placebo, replaying `ab-anchors.json` + `itinerary-context.json`.
**Read the control row first** (opener byte-identical). Runtime is **~27 min per arm** (S158 measured, not the 1¼ h estimate). Run `fm-writer --info` first
(S158: 26B131). **`caffeinate -is -w <runner pid>`, and keep the lid open**: S158's Mac slept mid-arm.

## If it holds

Own words becomes the clue default (one `ClueRail` change on the shipping arm), and the opener gets a separate own-words arm later
(user, S156). **If it fails, the clue side is closed on V1** and the 1-in-5 invention rate goes on record as what V1 costs.
**Either way, S160 is step 3** (the overall appearance of the game).

## Carried

- `post_batch_check.py` false-fails *"Siam"* (S157). `maskAnswerWords` stays OFF (settled S157).
- The app's paragraphing on a phone (S155), and the page styling, both belong to step 3.
