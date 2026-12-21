# S196 kickoff: goal 2, session 3 — Parts 2 and 3

> The plan is [`results-writeup`](../results-writeup.md) (S193, signed off). This is its implementation session 3; §4 says
> what happens to each part and §5 says when it is done. The verdict page (S195) is
> [`docs/deliverable/README.md`](../../deliverable/README.md). **The user's working style:** small, tight sessions with a
> checkable end point.

## The work

- **Part 3 → `docs/deliverable/archive/`**, unchanged apart from a banner pointing to the verdict page and
  [`project-goals`](../project-goals.md). Nothing in it is refreshed.
- **Part 2:** move it to the archive with a superseded banner, **except two sections**: the C axis (data enrichment) and
  the judgement axis. Refresh those two from the sources §4 names (near-pins S85–S89, feed order S163/S169, enumeration
  cannot close leaks S102; mask not strip S125, prefer leaks to mush S116) and place them in Part 1 or a short Part 2 of
  their own, **whichever is shorter**.
- **Re-read each §4 row's source before acting on it**: the inventory was an Explore pass, spot-checked twice.

## Known before starting

- **The verdict page's section 7 links Parts 1–3 by their current paths**, and says Part 2 is *"folded into this page"*.
  Both change with the move.
- `docs/test-results/` is gitignored; a refreshed claim cites the session file, not an artefact.

## Done when

- Both archived files carry a banner linking the verdict page.
- **`grep` finds no link in the repo still pointing at the old paths** (README, CLAUDE.md, notes, plans, the verdict page).
- The two kept sections cite a session for every new claim. **A review subagent, given the kept sections and the repo,
  finds no uncited figure** (give it the text, not this kickoff's conclusions).

## Not this session

Part 1's refresh (session 4), the repo README (goal 1e). No bench run, no default change, no guesser-eval.
