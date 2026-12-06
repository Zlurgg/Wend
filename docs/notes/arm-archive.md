# The arm archive — every name removed from `armRailsNamed`, and how to get it back

**Written S125 at the merge-and-clean-up.** The arm table had grown to **46 names across 43 distinct
configurations** and most of them were an archive nobody could read. This file is where a removed arm
goes, so that deleting it costs nothing that mattered.

## What a deleted arm actually costs — measured, not assumed

The S125 kickoff's rule was *"a deleted arm is a number nobody can reproduce"*. **That is half right,
and the half it gets wrong is the half that decides how much to delete.**

**A session record does not store the arm's NAME.** It stores the resolved field values:

```json
"arm_rails": { "opener_rail": "V11_NO_SHORT_NOTE", "retries": true, "max_menu_lines": 18,
               "sampled": true, "temperature": 0.5, "angle_policy": "ROTATE",
               "deterministic_seed": false, "sampling_mode": "TOP_K", … }
```

There is no `arm_label` key anywhere in the corpus. So **every record stays fully readable after its
arm's name is deleted** — the provenance is *in* the record. What a deletion breaks is a doc that
says *"run `-arm seeded-passedpins`"*: the **re-run**, not the **read**. Restoring three lines from
the table below fixes that, which is why the table is the whole mitigation.

**The second kickoff premise did not reproduce either.** It proposed deleting `ArmRails` fields
because `label` *"grows a token per field and every batch status line carries it"*. `label` only
appends fields that are **set**, not fields that are **defined** — measured across every live arm:

| arm | label | length |
|---|---|---|
| `baseline` | `v11 greedy` | 10 |
| `default` | `v11_no_short_note sampled rotate` | 32 |
| `path-askpip` | `v11_no_short_note sampled rotate path askpip` | 44 |
| `seeded-rotate-leakrank` | `v11_no_short_note sampled rotate seeded leakrank` | 48 |

48 characters is the worst case. **Deleting a field buys nothing on the label**, and it *would* move
the record schema — so the field clean-up was dropped, and `menuFilter`, the placebo `pinFraming`
values and `displayWordCap` all stay. `sampled-rotate-floor-trim` is kept for the same reason: it is
the only arm that sets `displayWordCap`, and removing it alone would leave the field unreachable.
**The arm and its field are one decision, and it is not this session's.**

## The rule used to choose

**An arm was removed only if it is named in NO result** — no session file, no `docs/test-results`
entry. A mention in a *kickoff* does not count: a kickoff proposes an arm, a session file reports one.
Every arm below was registered and then never reported.

Two of them were also **structurally unable to answer the question they were built for**: an arm
without `deterministicSeed` cannot answer a prompt or decoder question at all, because a sampled
replay is only paired if the seed is too (S112/S113 run 5/S120). The `sampled-*` prompt arms are that
class — S119 says so in as many words, which is why it registered the `seeded-*` twins that survive.

## The removed arms

All fourteen are `ArmRails.BASELINE.copy(…)`. To restore one, paste its line back into
`armRailsNamed` in `GameEngine.kt`.

| name | rails | why it went |
|---|---|---|
| `sampled-ban-plain` | `sampled = true, openerRail = V11_BAN_PLAIN` | unseeded prompt arm — cannot answer a prompt question |
| `sampled-no-short-note` | `sampled = true, openerRail = V11_NO_SHORT_NOTE` | same; the shipping rail reached `DEFAULT` by another route |
| `sampled-no-scoping` | `sampled = true, openerRail = V11_NO_SCOPING` | same |
| `sampled-minimal` | `sampled = true, openerRail = MINIMAL` | same |
| `sampled-nucleus` | `sampled = true, samplingMode = NUCLEUS` | unseeded decoder arm; S117 read NUCLEUS on `seeded-nucleus`, which stays |
| `sampled-no-retries` | `sampled = true, retries = false` | never reported; `no-retries` (greedy) stays as the S112 control |
| `seeded-ban-plain` | `+ deterministicSeed, openerRail = V11_BAN_PLAIN` | S119's seeded prompt tier, registered and never run |
| `seeded-no-short-note` | `+ deterministicSeed, openerRail = V11_NO_SHORT_NOTE` | same |
| `seeded-no-scoping` | `+ deterministicSeed, openerRail = V11_NO_SCOPING` | same |
| `seeded-minimal` | `+ deterministicSeed, openerRail = MINIMAL` | same |
| `seeded-home` | `+ deterministicSeed, anglePolicy = HOME` | same; `sampled-home` carries S113 run 4's read and stays |
| `seeded-rotate-ban-plain` | `+ deterministicSeed, ROTATE, V11_BAN_PLAIN` | S120's prose tier — it reported `seeded-rotate` and `seeded-rotate-no-short-note` only |
| `seeded-rotate-no-scoping` | `+ deterministicSeed, ROTATE, V11_NO_SCOPING` | same |
| `seeded-rotate-minimal` | `+ deterministicSeed, ROTATE, MINIMAL` | same |

## MERGED, not removed — S125

**`path`, `askpip` and `path-askpip` are gone from the table because they became the default**, which
is a different thing from being deleted and must not be read as a rejection. Both passed their
pre-registered playtest reads (S124's prereg, taken at last on S125's third launch — the first two
ran on `default`, because launching from the icon drops `-arm`).

| name | rails | verdict |
|---|---|---|
| `path` | `guessPathLine = true` | *"arrow looks fine"* (user) — **merged** |
| `askpip` | `clueOnDemand = true` | *"definitely worth keeping in"* (user) — **merged** |
| `path-askpip` | both | the playtest combination; both halves shipped |

| `mask` | `maskAnswerTerms = true` | *cover the answer, do not delete it* (user) — **merged** |
| `seeded-rotate-mask` | `seeded-default` + the rail | the same arm under two names once the rail moved |

**To turn them back off:** `ArmRails.DEFAULT.copy(guessPathLine = false, clueOnDemand = false,
maskAnswerTerms = false)`.
`path` and `askpip` cannot move a generation, so **no prior number of theirs is affected**. **`mask`
CAN** — it switches the input strip off, so the model is fed a whole article instead of an excised
one. Every pre-S125 number was taken with the strip; say so when quoting one.

The mask merged on a played game rather than a rate: San Francisco/SoMa showed the strip removing the
town from the fed prose (*"which sailed between and various Asian Pacific ports"*, copied to screen)
while leaving it standing in a handed item name where `detectLeak` cannot see it — **the excision paid
the full cost and bought nothing**. Known at merge: S123's 30-game read, 0 rail misses, and 13 of 30
recorded masked openers carrying a coherent block. **Not known: a covered CLUE had never been served
(0 of 48), so the clue side shipped unread.**

The two player-surface arms — the two
are player-surface only, which S125 settled statically rather than by batch.

**And the merge split a name in two.** `seeded-rotate-no-short-note` was doing two jobs: S120's closed
PROSE arm (`seeded-rotate` plus one subtracted rail) and the live BENCH CONTROL for the default. They
were identical only while the default happened to equal that composite, and the merge broke the
coincidence silently. The prose arm keeps its name and its definition; the control is now
**`seeded-default`** = `DEFAULT.copy(deterministicSeed = true)`, derived rather than rebuilt, so it
tracks by construction and cannot drift again (S111 — the wiring is part of the experiment).

## What stays, and why each one has a job

**32 names remain.** The ones that are not obvious:

- **`baseline` / `v11`** — the reproducibility anchor for every pre-S121 Apple number, all of which
  were taken on it. Deleting it silently orphans the corpus.
- **`default` / `sampled-rotate-no-short-note`** — what an unnamed launch plays since S121.
- **`seeded-rotate-no-short-note`** — `DEFAULT` plus a fixed seed: the **control for any future
  paired A/B against the shipping arm**, and the one S122's leak arm was read against.
- **`mask`, `seam`, `path`, `askpip`, `path-askpip`** — the four live arms plus the one legitimate
  combination. `mask` and `seam` still owe a batch; `path` and `askpip` are playtest-only.
- **`seeded-rotate-mask`** — `mask`'s seeded twin, needed for the paired bench replay that reads it.
- **the rejected arms with published numbers** — `nucleus`, `passedpins`, both placebos, `leakrank`,
  `menu-filter`, `sampled-rotate-floor`. Each is a **rejection someone can re-run**, which is the
  thing this bench exists to produce.
