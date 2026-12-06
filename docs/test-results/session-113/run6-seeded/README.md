# S113 run 6 — the seed fix, proven. **The first sampled control arm to come back identical.**

`pass 12 … seeded seeded-notloop` · `ArmRails.deterministicSeed` on both arms — the opener's seed is
FNV-1a over the anchor label instead of `Random.nextInt(0, 900_000)`.

## The control row

| row | run 5 (random seed) | run 6 (stable seed) |
|---|---|---|
| `feed` / `system` / `task identical` | 12/12 each | 12/12 each |
| **`identical to baseline`** | **0/12** | **12/12** |

**A sampled arm now reproduces exactly.** Every row in the table is identical between the arms —
words, named, leak, timing to within 2 seconds — because both arms generated the same text from the
same seed.

That is what a paired comparison of a sampled decoder is supposed to look like, and it is the first
time this branch has had one. *A control arm's job is to come back identical* (S112) — under
sampling it could not, and now it can.

## The `notloop` term is UNEXERCISED, not ineffective

It never fired. The term can only act where a retry produced genuinely different text **and** exactly
one attempt loops; across these 12 games the worst sentence repeat was **3**, one opener reached the
loop bar, and no game presented the choice.

So `seeded-notloop` is byte-identical to `seeded`, and **the correct report is that the batch has no
denominator for it** — *check a control is EXERCISED before reading it; a null result needs one*
(S106). A batch that reported "no effect" here would be claiming a measurement it does not have.

Measuring it needs a batch selected for the condition, not a random draw — the conjunction held on
14 of 68 games (21%) across runs 1–4, so **n≈12 will often show it zero times.** That is a sizing
fact for the next session, stated with the number attached.

## What run 6 leaves adopted, and what it does not

**Adopted as method, not as a product change:** `deterministicSeed` for every sampled A/B from here.
It is off by default so the **Bonsai** arm keeps the seeds every prior number was measured under, and
it costs nothing — the same distribution, drawn reproducibly.

**Not adopted:** `loopAwarePick`. It is built, its comparator is pinned in both directions on the
recorded Cape Town case, and it has **never been exercised on a device**. That is exactly the state
[[feedback-no-change-on-one-finding]] asks for.
