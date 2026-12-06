# S145 kickoff — THE PERCENTILE, THE BOX, AND THE USER PLAYS

> **The plan is [`web-game-and-site`](../web-game-and-site.md) §7.** S144's record: [`session-144`](../../dev-logs/sessions/session-144-recording.md).
> **Scope (user, S144 close):** the percentile on the reveal, the *anything to add?* box, then **the user plays the
> page locally and gives feedback**. The first batch moves to S146.
> **Moved (user, S145):** the play-test is **S146, its own session**; the first batch follows it (S147). S145 built
> the percentile and the box (`bc0f82b`) and dropped clues from the score (`14233d6`).

## 0 · Settled — do not re-derive

- **Store: Firestore on Spark**, project `where-pip-went`, `europe-west2`. The rules live in `web/firebase/`:
  `games` is public-read and create-only, `notes` is create-only and unreadable, `at` is the server's time.
  **`check_rules.mjs` passes 17/17 on the emulator and live.** It runs as `firebase emulators:exec --only firestore
  "node check_rules.mjs"` from `web/firebase/`. A rules deploy takes ~1 minute to propagate, and before that every
  case reads 403.
- **The page writes over REST** (`record.js`, no SDK). **Recording is OFF until the box is ticked** (user). Unticked,
  nothing is sent and no id is created, read both ways at S144.
- **The score** is `gameScore` in `game-rules`, out of 100: half distance, half guesses (**clues dropped**, user S145:
  a clue after a miss is the same information as one asked for, and clues do not carry equal information). A win
  takes the full distance half plus `50 · (1 − (pins − 1) / (3 · rungs))`; a miss scores distance only, so any win
  beats any miss. The maximum is a win on the first pin. It is on the reveal and in the row (`clues` stays recorded).
- **No share line** (user). The page is *"a simple demo of the concept of the app and the small model used as a game
  engine."*
- **Serve and drive:** build with `./gradlew :web:jsBrowserDistribution`. Serve
  `web/build/dist/js/productionExecutable` plus `docs/test-results/session-143b/games/` on `127.0.0.1:8743`.
  `drive_page.mjs` logs every Firestore request with its status (`WEND_WATCH`).

## 1 · Build

1. **The percentile:** two `runAggregationQuery` counts on today's `games` (`day == N`): `score < mine` and the
   total. Show *"better than X% of today's players"* on the reveal. **Only when recording is on**: unticked, the page
   sends nothing, reads included. Decide what a day with only your own row says (n=1). Read it off the driver, both ways.
   - **The two counts likely need a composite index** (`day` equality + `score` range). Check before building on it:
     a missing index is a 400 with a console link.
   - **Your own row must have landed before the count**, or the denominator is short by one. Await the write first.
2. **The box:** optional, on the reveal, and it sends one `notes` row with the same `pid` and `day` via `recordNote`.
   Shown only when recording is on. Check the row arrives (it cannot be read back from the page, by design, so read
   it with the CLI or the console).
3. **The user plays locally** (S143b's shape): serve, the user plays with the box ticked, and record their read
   **in their words** in a table, sorted by where each item goes. Fix page items on the spot; record larger ones.

**Exit:** the percentile and the box read off the output, both ways, and the user's read recorded.

## 2 · Carried

- **Score constant, the user's:** the 1,500 km decay (not measured). *(Clues: decided S145, dropped from the score.)*
- **Before launch:** delete the test rows (`ver` `check-rules`, `s144` and `s145`; S145 added two games, days 2 and 3, and one note). The page cannot delete them.
- **The app side of Firebase** (§7): REST via Ktor in `commonMain`, or GitLive. Planned only if an app is built.
- From S144's kickoff, still open: MapLibre from the CDN or vendored, the page copy, the day-number unlock, 2–3 copy
  variants per band, a real phone and Safari, the landmark-win reveal line, the miss line's miles/km following the
  host locale, and the older carry-overs listed in [`session-144-kickoff`](session-144-kickoff.md) §2.
