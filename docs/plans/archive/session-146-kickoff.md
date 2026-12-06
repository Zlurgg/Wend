# S146 kickoff — THE USER PLAYS

> **The plan is [`web-game-and-site`](web-game-and-site.md) §7.** S145's record: [`session-145`](../dev-logs/sessions/session-145-percentile-and-box.md).
> **Scope (user, S145):** the play-test, **its own session**. The first batch moves to S147.

## 0 · Settled — do not re-derive

- **Store: Firestore on Spark**, project `where-pip-went`, `europe-west2`. The rules and the one composite index
  (`day`↑ `score`↑) are in `web/firebase/`. `games` is public-read and create-only; `notes` is create-only and
  unreadable from the page. **`check_rules.mjs` passes 17/17** (`firebase emulators:exec --only firestore "node
  check_rules.mjs"` from `web/firebase/`).
- **Recording is OFF until the box is ticked** (user). Unticked, nothing is sent, reads included. Read both ways at
  S144 and S145.
- **The score** (`gameScore`, out of 100): **distance and guesses, no clues** (user, S145). A win takes 50 plus
  `50 · (1 − (pins − 1) / (3 · rungs))`; a miss scores 50 · e^(−km/1500) from the closest pin and nothing for
  guesses, so any win beats any miss.
- **On the reveal, when ticked:** *"Better than X% of today's players"* (others only; a tie is not better), *"You're
  the first to finish today"* at n=1, and the *anything to add?* box (one `notes` row).
- **Serve:** `./gradlew :web:jsBrowserDistribution`, then copy `web/build/dist/js/productionExecutable` and
  `docs/test-results/session-143b/games/` into one directory and serve it on `127.0.0.1:8743`. The three days
  are Big Sur, El Hierro and Zalaszentgrót. **The live table holds test rows, so today's percentiles are skewed**
  (day 2 also counts two S144 rows that predate `score`).

## 1 · The play-test (S143b's shape)

1. Serve, give the user the three URLs, and **the user drives** ([[feedback-harness-driving]]). The box is ticked,
   so their games and notes land as `ver` `s145`.
2. Record their read **in their words** in a table, sorted by where each item goes: **page** (fix on the spot,
   re-serve, re-play), **plan**, **tuning**, or **carried**.
3. **Fix page items on the spot**, and read each fix off the pixels against fixed content (S126's rule). Record the
   larger ones.

**Exit:** the user's read recorded, and every page item either fixed and looked at, or carried with a reason.

## 2 · Carried

- **Owed from S145:** the note row was never read back (no page or CLI read exists). The user checks the console for
  *"S145 driver test note"* (day 3).
- **The user's to decide:** whether a miss should earn some of the guess half (S145's call was none); the 1,500 km
  decay (not measured); the n=1 wording.
- **Before launch:** delete the test rows (`ver` `check-rules`, `s144`, `s145`, plus whatever S146 writes). The page
  cannot delete them.
- **The app side of Firebase** (§7): REST via Ktor in `commonMain`, or GitLive. Planned only if an app is built.
- **Still open from S144's kickoff:** MapLibre from the CDN or vendored, the page copy, the day-number unlock, 2–3
  copy variants per band, a real phone and Safari, the landmark-win reveal line, and miles/km following the host
  locale. Also the older carry-overs in [`session-144-kickoff`](archive/session-144-kickoff.md) §2, and S143b's
  wiki-prose tuning and blind review.
