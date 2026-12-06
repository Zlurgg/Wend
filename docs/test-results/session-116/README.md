# S116 — the shipping arm, twice, fresh draws. **The between-draw band is wide.**

```
tools/run_ios_arm.sh ladder baseline 10 docs/test-results/session-116/ladder-baseline-10
tools/run_ios_arm.sh ladder baseline 10 docs/test-results/session-116/ladder-baseline-10-b
```

Same arm, same n, **two independent random draws** — `ladder` mode never replays (user, S94). Read with
`tools/read_ladder.py <dir>`.

**Why two.** S117 is a tuning session, and *a baseline is a measurement, so get it wrong before the
batch* (S98). One draw gives a number; two give the **spread that number sits in**, which is what
decides whether any arm next session can be called an improvement — *one draw is not a band* (S107).

## The band

| | batch 1 | batch 2 | |
|---|---|---|---|
| opener leaks SHIPPED | **5/10** | **2/10** | **wide** |
| leak gate fired / rescued | 5, **0** | 2, **0** | **0 rescues in 7 firings** |
| viability gate fired | 5/10 | 2/10 | wide |
| town clues grounded | 61% | 40% | wide |
| opener naming, median | 2 | 3 | |
| recitation ≥6 words verbatim | 33% | 33% | **stable** |
| `ends_clean` | 8/10 | 8/10 | **stable** |
| longest opener | 2,098 w | 2,118 w | **a runaway in each** |
| outcomes | 5 win / 5 out | 5 win / 5 out | **stable** |

**It earned itself immediately.** An arm scoring 2/10 on leaks next session would read as a 60%
improvement and be **entirely inside this baseline's own spread**. At n=10 the leak rate, the grounding
and the viability gate cannot be read at all — **n=12 steers, n≈30 concludes.**

**What is readable, because it barely moved:** recitation, `ends_clean`, a runaway per draw, and the
**leak retry rescuing 0 of 7 firings** — not a rate with a spread but a mechanism that cannot fire.
Apple is seedless and greedy, so attempt N+1 IS attempt N (S111), confirmed on the human game where
both attempts were byte-identical.

**Structure is sound and is not the work.** Bands spread at every rung and every wrong-country pin in
both batches was voiced at COUNTRY — the S95 routing holds.

Record: [`session-116`](../../dev-logs/sessions/session-116-the-playtest-fixes-and-the-baseline.md) ·
next: [`session-117-kickoff`](../../plans/archive/session-117-kickoff.md).
