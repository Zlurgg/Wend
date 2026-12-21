# S195 — the verdict page: two blind checks passed, and the path the record never named (2026-12-21, `main`)

> Kickoff: [`session-195-kickoff`](../../plans/archive/session-195-kickoff.md). Plan: [`results-writeup`](../../plans/results-writeup.md) §2.
>
> **Done:** goal 2, session 2. Sections 0–2 and 4–7 of [`docs/deliverable/README.md`](../../deliverable/README.md) written
> around *The routes*. Documentation only; no code, no batch, credits 0. Commit `f138b1e`, plus this close.
>
> **Tests:** no Kotlin was changed, so no suite ran this session. `tools/test_totals.py` reports S191's run:
> ```
> androidApp:testDebugUnitTest           29 run    0 failed  2026-12-14 17:24
> game-rules:testAndroidHostTest        129 run    0 failed  2026-12-08 11:58
> generator:test                         35 run    0 failed  2026-12-14 17:06
> shared:iosSimulatorArm64Test          866 run    0 failed  2026-12-14 17:06
> shared:jvmTest                        865 run    0 failed  2026-12-14 17:06
> shared:testAndroidHostTest            881 run    0 failed  2026-12-14 17:06
>
> androidApp 29 + (shared ∪ game-rules) Android-host 1010 = 1039 (the headline count)
> Native 866 · JVM 865 · generator 35 · js 0 (each separate, never added in)
> ```
>
> Next: [`session-196-kickoff`](../../plans/archive/session-196-kickoff.md): **Parts 2 and 3** (goal 2, session 3).

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"next session"* | The page written, both checks run, fixes applied. |
| 2 | *"commit it"* | `f138b1e`. |

## What the page says, and where it came from

Every source was re-read before its figure entered the page, as the kickoff required: the Apple verdict (§0, §a, §b, §c,
§d, §e, the one-paragraph answer), S135 §3–§4, S154 §3–§5, S136b, S110, S130 §0, S42, S43, S74, S113, S116, S118, S119,
S120 §3, S125, S158, S159, S162 §5, S184, `agentic-day-findings` and `investigation.md`. A script confirmed every link and
anchor on the page resolves.

**The answer:** *yes, within bounds.* Apple's platform model writes a playable story (15/15 on the demo's process, S154);
it works only as a narrator, since code scores the guess and masks the answer (S42/S43/S125); Bonsai invents (S135 §4).

## Two findings

1. **No session ever named an outcome path.** `investigation.md` set three at the start. S129's kickoff called choosing
   one *"a planning decision, not a measurement one"*, and nothing after it decided. The page calls the result Path 2
   and says in the same sentence that the label is its own reading.
2. **The 0/119 claim was wider than its source.** The verdict's one-paragraph answer says Apple *"never invents a place
   from recall (0/119)"*; its own S120 correction under §c says the figure holds for those 119 seeded openers and the
   universal claim does not (Palenque, a played game, filled a fed hole from recall). The routes table's cell repeated the
   one-paragraph wording. **Its figure is unchanged**; the cell now says *seeded openers* and cites the correction. The
   verdict's one-paragraph answer still carries the wide wording: recorded, not edited (a route doc, not this goal's).

## The checks

| check | result |
|---|---|
| **A fresh subagent, given only the text above the first rule** | Answered all four: the question, *yes within bounds*, Apple because Bonsai invents, the Mac-only caveat. It flagged *broken*/*good*/*opener* undefined and *why Apple won* only implied: a definition and one sentence added. |
| **A second subagent, the whole page and the repo** | No uncited figure; ~45 claims verified. **One wrong citation:** *"the reads are blind"* cited S113/S116, which never mention blind reads (now S135 §4). **Three over-strong:** the 0/119 (above); S43's 7/100 is obscure entities only (now says *0 of 95 on famous ones*); *"four agentic and list designs"* mislabelled pin variety. All fixed. |
| **Sections 0–3 on one screen** | The question, the answer and a four-line summary do. The nine-column table cannot at any width; the summary is the kickoff's planned answer to that. |
| **Under ~150 lines** | **Not met: 172.** The two tables are 35 of them. The user said to commit it. |

**The first fresh-reader check is the useful one to repeat:** it caught what a writer who knows the record cannot see,
terms used as if defined.

## Carried to session 3

- Section 7 links Parts 1–3 by their current paths. Moving Parts 2 and 3 must update them (the grep check covers it).
- The page has no play link: the site is not live (goal 1d).

## Memory

None new.
