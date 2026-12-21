# S198 kickoff: goal 1a — scope the game-mechanics step

> Goal 2 is done bar the README link (goal 1e). The finish line is [`project-goals`](project-goals.md); goal 1's road is
> its table (1a → 1e) and [`web-game-and-site`](web-game-and-site.md) §0.1 step 3. **The user's working style:** small,
> tight sessions with a checkable end point; plan, then implement in separate sessions.

## The work — a planning session, no code

- **Scope the game-mechanics step seeded at S161** ([`session-161`](../dev-logs/sessions/session-161-the-look-and-first-play.md) §2):
  a share card, visible clue cost, streak and stats (tier 2), a passport of countries and an archive of days (tier 3).
  The user, S161: *"good ideas but should be scoped and done properly as they are more changes rather than just ui"*.
- **For each item, decide:** before the playtest (1b) or after launch; what it changes (page only, or `game-rules`); and
  its own *done*. S161 placed tier 3 after the playtest; re-check that rather than inherit it.
- **Write the result as a plan section** in `web-game-and-site` (or its own plan if it outgrows a section), with the
  implementation sessions listed, as `results-writeup` §5 did. The user signs it off.

## Known before starting

- **Visible clue cost is a `game-rules` change:** `wendGameScore` takes no clue count (S161). It is the one item that
  touches scoring, so it needs `:game-rules:jsTest`, and S161 tied it to the share card.
- **§0.1 step 3 says the step is "not yet placed against the brevity arm".** Find what that refers to in the record
  (S160 found the clue brevity is the prompt's) before placing anything against it; do not assume an arm exists.
- **Recording is in place** (Firestore, S144); streak and stats may read local state only. Check what the page already
  stores before designing new state.
- **Spark plan, no spending** ([`project-goals`](project-goals.md), goal 1d).

## Done when

- Every S161 item has a decision (before playtest / after launch / dropped), the files it touches, and a checkable
  *done*.
- The implementation sessions are listed, each ending in something runnable.
- **The user signs off the plan.**

## Not this session

Any code, the playtest's own *done* (1b's session), generating or exporting games, the README (1e). No bench run, no
default change, no guesser-eval.
