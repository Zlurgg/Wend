# S116 — the control arm, three times over. **Within-place variance is ZERO.**

```
tools/run_ios_arm.sh capture 5
tools/run_ios_arm.sh baseline docs/test-results/session-116/repeat-baseline-run1
tools/run_ios_arm.sh baseline docs/test-results/session-116/repeat-baseline-run2
tools/run_ios_arm.sh baseline docs/test-results/session-116/repeat-baseline-run3
```

Five anchors — Tucson, Törökbálint, Yantai, Guadalupe Island, Shenyang — replayed on the **same arm**
three times, over a frozen `ab-anchors.json` + `itinerary-context.json` (the anchor list fixes the
places; the frozen context fixes the weather **and** the near-pins).

**Scope: OPENERS ONLY.** Every record is `outcome: BATCH_SAMPLE` — one opener, `ladder: 0`,
`clue_reveals: 0`, `guesses: 0`. Generation was 3.3–5.4 s per opener, 16 generations per run, so a run
is ~25 s of model time; the replay path (`-replay`) does not play games. **Determinism on the clue path
is NOT measured here and must not be assumed** — it also depends on pool state, image fetches and
`wait_ms`, and it cannot be tested with what exists, because `ladder` mode is always a fresh draw and
there is deliberately no full-game replay (user, S94).

**Result: 15 of 15 openers byte-identical.** The `user_message`, the menu, the near-pins and the output
text all matched across all three runs, on all five anchors. Diagnostic order matters and was followed:
inputs first, output last — only *"output moved on a fixed input"* would have been a nondeterminism
finding, and nothing moved at all.

## Why this was run, and what it buys

*A control arm's job is to come back identical — if it does not, find the moving input before reading
any other row* (S112, which lost a whole comparison to exactly this). Run **before** a tuning session
rather than after one, so the harness is known-good before any arm is read through it.

**Apple is seedless and greedy, so within-place, within-arm variance is zero** — now measured rather
than assumed. Three consequences:

1. **Place variance is the ENTIRE noise term.** A paired comparison removes essentially all of it.
2. **On a PAIRED opener arm, any difference observed is REAL, not sampling noise.** The residual
   question is only whether it *generalises* to other places — which is a question about how many
   places, not about repeat draws. **This is a different inferential situation from the unpaired
   ladder batches, where 5/10 and 2/10 came from the same arm.**
3. **The retry rail cannot work, structurally.** Greedy + seedless + frozen context ⇒ attempt N+1 IS
   attempt N. This is the mechanism behind the batches' *0 rescues in 7 firings* and S115's
   byte-identical human game.

**And leaks are deterministic per (place × prompt).** Shenyang leaked its own name in all three runs,
identically. So a prompt arm can be read on **exactly which places flip**, not on a rate that might
have moved by luck.

## The sizing rule, corrected

CLAUDE.md's *n=12 steers, n≈30 concludes* is derived for a **rate with between-place noise** and still
governs `ladder` batches, which are unpaired fresh draws. It **over-states what a paired opener arm
needs**: with zero repeat-draw noise, a paired arm is read on its discordant places, and n sizes the
*generalisation*, not the *signal*.

Record: [`session-116`](../../dev-logs/sessions/session-116-the-playtest-fixes-and-the-baseline.md) ·
next: [`session-117-kickoff`](../../plans/archive/session-117-kickoff.md).
