# S194 kickoff: goal 2, session 1 — the routes table, every cell cited

> The plan is [`results-writeup`](results-writeup.md) (S193, signed off by the user). This is its implementation session 1.
> **The user's working style:** small, tight sessions with a checkable end point.

## The work

1. **Close every LOOKUP in `results-writeup` §3** from the record: the main routes table (Apple, Bonsai, Android AICore,
   the strong model) and the **tried-and-dropped** table (Gemma 3 1B, Gemma 3 4B, Gemma 4 E2B, and whether Llama 3.2 3B
   was ever run). Find a session in `arc-map.md` (rows start at S70; earlier sessions by their files), then read it.
   **A cell the record cannot fill says *not measured*.** Never a number from memory, and never one from the plan:
   its figures name sources, and each is re-read before use.
2. **Write both tables into `docs/deliverable/README.md`**, under the heading *The routes* only. Nothing else on the
   page this session: the other headings come in session 2.

## Done when

- Every cell cites a session or file, and no LOOKUP is left.
- **A review subagent, given the tables and the repo, finds no figure without a source and no source that does not say
  what its cell says.** Give it the tables, not this kickoff's conclusions.
- The plan's two traps hold: the cost column states the unit and hardware in every cell, and S135's broken counts are
  the one-sitting comparison with S136b as the check, never set beside it.

## Not this session

The rest of the verdict page, Parts 1–3, the README (goal 1e). No bench run, no default change, no guesser-eval.
