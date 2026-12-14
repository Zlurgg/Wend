# S191 kickoff: the fast-forward of `agentic-day` into `main` (the user's call)

> S190 built [`agentic-seam`](agentic-seam.md) on `agentic-day` (`f600fb9` drop, `4296fd9` seam, `78d7709`, `d0ce101`, plus this
> close): main and `agentic-open-position` 12/12 byte-identical on S189's frozen inputs after each step, the MapKit arm byte-identical
> by replay (`ListDayReplay`), an adversarial review with nits only. Not pushed; `main` is at `7a9ab82`, the merge base.

## The work

1. **The user decides the merge.** If yes: `git checkout main && git merge --ff-only agentic-day`, then all suites on `main`
   (`tools/test_totals.py` should read S190's: 1039, Native 866, JVM 865, generator 35). **Any push is a separate yes.**
2. **What a merge changes for main's games** (answered at S190's end, from the diff `main..agentic-day`): one text change,
   `rungSentences` no longer ending a sentence at a list number (S183, 20 of 15,691 descriptions moved); the near-pin query also
   selects `?loc` (same rows); records gain OFF/null fields. Defaults, prompts, `androidApp/`, `iosApp/`, `web/` untouched.
   **Offered, not asked for:** a small paired batch `main` vs merged on fresh anchors to measure the list-number fix rather than
   quote S183's corpus diff. Only if the user wants it.
3. After the merge: CLAUDE.md's branching paragraph (the exception used three times; `agentic-day` merged at S191), and the
   user's next direction. The branch's arc is closed; nothing is queued behind it.

## Not this session

An Android place source or an in-app MapKit source. Any default change. Pin variety. The guesser-eval (explicit request only).
