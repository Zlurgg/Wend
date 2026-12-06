# S132 kickoff — BUILD THE WEB GAME: THE THREE FACTS FIRST, THEN THE PAGE

> **The plan is [`web-game-and-site`](../web-game-and-site.md). Read it whole before anything else.** This
> kickoff carries only what has to happen first, in order. S131's record:
> [`session-131`](../../dev-logs/sessions/session-131-the-web-plan.md).

## 1 · Fixed: do not re-open

Everything in §1 of [`session-131-kickoff`](session-131-kickoff.md) still holds, plus S131's four user
decisions: **a three-way blind read**, **one game unlocked per day**, **results stored automatically
plus an *anything to add?* box**, and **side-by-sides published only on non-test anchors**. **The site is
the demo; the fun test rides along** (user, S131).

## 2 · Step zero: three facts, read from RECORDS, not from code

These decide whether G1 needs the one bench change the plan allows. **A symbol grep is blind in both
directions (S128): run the thing.**

1. **Clue coverage.** Can a `ladder` record supply every clue, for every rung, that the pipeline
   writes? If not, generation needs a mode that reveals the full ladder before ending.
2. **The clue-prompt rebuild.** Clue prompts are NOT on disk (`fed_slice` only), so the strong arm
   rebuilds them from templates. Check the rebuild against what is recorded before trusting it.
3. **Android capture.** Does the place-matched replay (`ab-anchors.json`) run on Android? If not, the
   Bonsai column is matched on the anchor only, and the read must say so.

## 3 · Then

4. **Ask the user to confirm the repo name** (`where-pip-went` is the recommendation). Create the repo
   only after they confirm, because it is outward-facing.
5. **Write the export (allowlist) and the blind-shuffle adapter**, plus one **fixture** game that is
   never one of the ten.
6. **Build the page against the fixture** (plan §6) while G1 generates. **Before building on them,
   verify the Google Form POST and the current MapLibre GL JS version.**
7. **Port the scoring with JS fixtures taken from the Kotlin tests' own values** (plan §6.3), including
   Palau and the antimeridian pair.
8. **Verify the page on a phone-width screen with fixed content.** A passing build has never once been
   evidence the screen changed (S114/S115/S126).

**Not in S132:** the blind read itself (G2, the user's read), the review, go-live, and the blog.
