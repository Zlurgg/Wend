# S197 kickoff: goal 2, session 4 — refresh Part 1

> The plan is [`results-writeup`](results-writeup.md) (S193, signed off). This is its implementation session 4; §4's
> *Part 1, methodology* table says what is stale and why, and §5 says when it is done. The verdict page is
> [`docs/deliverable/README.md`](../deliverable/README.md). **The user's working style:** small, tight sessions with a
> checkable end point.

## The work

- **Refresh [`part-1-methodology.md`](../deliverable/part-1-methodology.md) in place**, row by row of §4's table: the
  header names the three routes; rewrite the leverage hierarchy and *the one floor*; fix the partly-stale rows.
- **Add §4's *Missing from Part 1* items as links to [`lessons.md`](../notes/lessons.md)**, without copying the evidence in.
- **Re-read each row's source before acting on it**: the inventory was an Explore pass, spot-checked twice.

## Known before starting

- **S196 added *The feed and the judgement*** (lines ~249–301), kept from Part 2 and already cited and audited. Leave it
  alone except to fit it to the refreshed text around it.
- **Parts 2 and 3 are archived** (`docs/deliverable/archive/`). Part 1 still names them in plain text, not links, at
  lines 5, 40, 42, 59, 305, 318, 321 and 331; each has to point at the verdict page, the archive or the new section.
- The architectural-patterns bullet *"Judgement is data; the model is the voice"* now overlaps the new section; one of
  the two should go.
- `docs/test-results/` is gitignored; a refreshed claim cites the session file, not an artefact.

## Done when

- **A review subagent, given §4's Part 1 table and the edited file, finds no row left unaddressed and no uncited figure**
  (give it the table and the file, not this kickoff's conclusions).
- The header names the three routes; no mention of Part 2 or Part 3 is left unlinked or stale.

## Not this session

The repo README (goal 1e), the verdict page beyond its section-7 line on Part 1. No bench run, no default change, no
guesser-eval.
