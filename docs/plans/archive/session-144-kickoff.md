# S144 kickoff — RECORDING

> **The plan is [`web-game-and-site`](web-game-and-site.md) §7, with [`web-generator-kmp`](web-generator-kmp.md) §3d's
> Form row; §3g's S144 row is the exit.** S143's record: [`session-143`](../dev-logs/sessions/session-143-the-page.md).
> **Scope: what the page sends when a game ends, the consent line, the opt-out, the share line and the *anything to
> add?* box. Not the batch (S145).**

## 0 · Settled — do not re-derive

- **The page plays** (S143): `web/src/jsMain/resources/` over the compiled `game-rules` bundle, every rule a `wend*`
  call. MapLibre `6.16.0`, the clue cap 3 per rung, and both answered in the plan. Its state (`st` in `game.js`) already
  holds what a row needs: clues per rung, guesses, the rung reached, outcome, and the closest km.
- **A miss leads with the ladder** (S143, from S123). The page's copy is in `game.js`'s top block and is the user's to change.
- **Recording asks the player for nothing; no account, no server of our own** (user, S131). One row per finished game,
  a second only if the box is filled. **Opted out ⇒ nothing is sent and no id is created.**
- **Look at it, don't infer it:** `tools/drive_page.mjs` plays the page at 390×844 (caveats in `tools.md`).
- **Since S143b** ([`session-143b`](../dev-logs/sessions/session-143b-play-it-locally.md)): the page opens on a **launch
  card** (Start Day N), the natural home for the consent line; it has a **dark theme** (`WEND_SCHEME=dark|light` on the
  driver, which otherwise inherits the host's). **The user floated Firebase for a daily percentile** (*"you are in the
  top 10% today"*, S143b #1a): **a Form is write-only and cannot answer that query**, so if the score is wanted, step 1's
  sink choice is a Form vs a free-tier store decision, and it is the user's.

## 1 · Build, settling each unknown before building on it

0. **Choose the store first — the user leans Firebase** (*"I think firebase would solve alot of issues - is it our best
   option … lets explore that as part of next session"*, S143b close). Compare, from **current** docs, not memory: Firebase
   (Firestore on Spark: free quotas, server-side `count()`, security rules, REST with no SDK), Supabase (does a free
   project still pause when idle?), Cloudflare D1 (needs a Worker: is that *"a server of our own"*?), and the Form
   (write-only: cannot serve the percentile). Criteria: £0 with no card, no server of our own, reads back for a
   percentile, no user data, spoof and replay limits, what the site's privacy note must then say. **The choice is the
   user's**; write it and the reason in `web-game-and-site` §7. If it is not the Form, step 1 below becomes that store's
   round trip (write one row, read it back), and the percentile needs a score rule in `game-rules` (S143b #1).
1. **The Google Form POST (§3d's row), first, and the user's step comes first:** the user creates the Form and its
   Sheet. Then POST one test row from a served page with `fetch(…/formResponse, {mode: "no-cors"})` and **read it back
   from the Sheet**. `no-cors` hides the response, so the fetch resolving proves nothing. If it fails, §7's fallback (a
   free-tier store) is the user's call. Write the answer in the plan either way.
2. **The row:** §7's fields only (anonymous id, day, clues per rung, guesses, rung reached, solved, final km, seconds,
   page version). The id is random, made once in `localStorage`, **only after consent**. Every storage access is wrapped
   in try/catch, and the page must work without storage.
3. **The consent line before the first game, with the toggle**, the opt-out read both ways: opted out, the driver shows
   no request to the Form and no id in storage.
4. **The share line** (*Wend #N 🧊🥶☀️🎯 · 2 clues*) and **the box** (optional, a second row with the same id and day).

**Exit:** the Form POST answered in the plan; a finished game's row read back from the Sheet; opted out, nothing is
sent and no id is created, **each read off the output, not inferred**.

## 2 · Carried, not this session

- **The user's calls:**
  - MapLibre from the CDN or vendored, before the public copy.
  - The page's copy (S143 §5).
- **Not built yet:**
  - The day-number unlock (§5; the page reads `?day=N`).
  - 2–3 copy variants per band (§2.3).
- **Untried:** a real phone and Safari.
- **Untested:** the landmark-win reveal line (F7 cannot produce one).
- **Carried from earlier sessions:**
  - The national-park win area (the first batch's pins decide).
  - `Rome/Vatican` and the mask's head-word miss (the review gate's).
  - `wend-gen`'s `git_commit` caveat.
  - macOS 27 deprecations.
  - Grapheme vs UTF-16 (note only).
  - What writes `review.json` (S145).
