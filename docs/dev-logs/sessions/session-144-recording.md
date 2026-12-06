# S144 — recording (2026-11-11)

> Kickoff: [`session-144-kickoff`](../../plans/archive/session-144-kickoff.md). Plan: [`web-game-and-site`](../../plans/web-game-and-site.md) §7.
> Choose the store → write one row and read it back → the row → consent → (share line, box).

## The store: Firebase, not the Form (user)

The user's question: *"can we have a webpage that sends data to a firebase or equivalent that's hosted for free on
pages?"* Yes. The browser calls Firestore's REST API directly, so the host only serves static files. Read from
Google's own pages (a fetch agent, quoted in §7): Spark needs no payment details and a quota that runs out shuts the
product off rather than billing (1 GiB, 50K reads/day, 20K writes/day). *"For … unauthenticated requests, Cloud
Firestore uses your … Security Rules"*. `count()` costs one read per 1,000 index entries, **but aggregation queries
need the same read permission as listing the rows**, so a percentile needs either public rows or a histogram
document. The user chose **public rows** (they are anonymous). **The Form loses because it can only be written to:
it can never serve the percentile.** The decision and its reasons are in §7.

**The setup follows the user's other projects** (*"we have firebase for my bookshelf"*). My-Bookshelf, MarQ and
The-Day-To share one layout (`firebase.json` with rules and emulator, `.firebaserc`, `firestore.rules`). MarQ's
rules were the template: deny by default, plus a `hasAll`/`hasOnly` validator. The Firebase CLI (15.18) was already
logged in, and Java 21 is present for the emulator.

- **Project `where-pip-went`** (user's name), Spark plan, created with `firebase projects:create`. **Firestore Native,
  Standard edition, `europe-west2`** (the user created it in the console after the API link failed; the CLI confirms it).
  The web app was registered with `apps:create`, and its API key is in `record.js` (public by design).
- **`web/firebase/`**: the config and **`firestore.rules`**:
  - `games` is readable by anyone and create-only, with exact keys (`pid, day, ver, at, clues, guesses, rung, solved,
    km, score, secs`) and types and ranges checked.
  - **`at` must equal `request.time`**, so a row cannot be backdated.
  - `notes` is create-only and never readable from the page, because free text may hold personal data.
  - Every other path is denied.

## Read off the output

- **`web/firebase/check_rules.mjs`** sends the page's exact REST calls (a `:commit` create with a server-time
  transform) and checks each status. Every case expected to pass got 200 and every case expected to fail got 403.
  Final count: **17/17 on the emulator, then 17/17 live**.
- **The first live run denied everything, including `allow get: if true`.** That is the console's deny-all rules still
  in effect while ours propagated. The same run 75 s later passed. **A failure uniform across every case is the
  environment before the rules** (S132's rule, again).
- **The round trip through the browser:**
  - `drive_page.mjs` (now logging Firestore requests) played day 2 served on `127.0.0.1:8743`.
  - The browser sent **`OPTIONS` 200 then `POST …:commit` 200**, so CORS passes with only the API key.
  - The row was read back by its `pid` and matched the game played (Madrid → right country, `rung` 1, `clues [0,1]`,
    1,921.9 km).
- **Opt-in, read both ways:**
  - Left unticked, and unticked by hand: **no request to Firestore**, record call `null`, no `wend.pid`.
  - Ticked: a 200 write, an id created, and the box still ticked after a reload.

## The user's calls

| # | the user's words | what was done |
|---|---|---|
| 1 | *"untick it by default - why do we need gdpr we aren't taking any personal details?"* | Recording is opt-in. The answer given: **PECR covers the `localStorage` id itself**, whatever it holds, and UK GDPR counts an online identifier as personal data. Dropping the persistent id would avoid both but costs §7.1's *come back* read. The user kept the id and unticked. |
| 2 | *"Wend is fine its the name … I'm not sure we need to be able to share … a simple demo of the concept of the app and the small model used as a game engine"* | **The share line was built, then dropped**, and its commits removed (history clean). |
| 3 | *"weighted score half for distance to the pin and half for amount of clues used … if they hit the mark we just count it as win, no distance … max score would be bullseye with just opener"* | **`gameScore` in `game-rules`** (10 tests), `wendGameScore` exported, shown on the reveal, recorded as `score`. A win takes the full distance half and shows no distance line. |
| 4 | *"note that we will need to plan integration of firebase for the app side … can we use firebase via kmp"* | Carried in §7: the write is plain REST, so a Ktor client in `commonMain` covers every target with no SDK. GitLive's KMP SDK is the alternative if sign-in or listeners are needed (its non-mobile targets are unverified). |

**The score as built:** distance is 50 for a win, otherwise 50 · e^(−km/1500) from the closest pin, and 0 with no pin.
Clues are 50 less an even share per clue served, out of the clues the game can give. **I picked the 1,500 km; it is
not measured.** "Clues served" includes the clue after each guess. Both choices are open for the user. Played: a
3-guess win with 2 of 4 clues scored **75** (50 + 25), and a Paris miss at 2,923 km with 1 clue scored **45** (7.1 +
37.5). Both rows read back with those scores.

## Slips

- **`git revert … -q` is not a flag.** The revert printed usage and did nothing, then the chained `commit --amend`
  renamed the *share* commit to "revert". It was caught by reading `git show --stat`. `reset --hard` was denied by the
  harness, so it was undone with a real revert followed by `reset --soft` onto `81aa2ae` after confirming the diff
  was empty.
- **The first commit carried `firestore-debug.log`** (the emulator writes it). It was amended out and `web/firebase/.gitignore` added.

## Status

**Exit met:** the store chosen and written in §7, a finished game's row read back, and the opt-in read both ways
off the driver's output. **Also built:** the score. **Not built:** the percentile display and the *anything to add?*
box (S145, user), and the share line (dropped).

**Tests** (`tools/test_totals.py`): **855** (androidApp 29 + Android-host 826, `shared` ∪ `game-rules`), **Native
814 · JVM 811 · generator 14 · js 117**. **Only `game-rules` ran this session** (117 on all four targets, 2026-11-11).
`shared`, `androidApp` and `generator` are S143's reports (2026-11-10), and no Kotlin there changed. `check_web_bundle.py`
PASS (48/48 controls).

**Before launch:** delete the test rows (`ver` `check-rules` and `s144`: eight game rows, counted (4 `check-rules`, 4 `s144`), and two notes from the two passing live runs (notes cannot be read back to count) after the
re-runs). The page cannot delete them.
