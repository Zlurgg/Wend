# S131 kickoff — PLAN THE WEB GAME: 10 "DAILY" GAMES ON GITHUB PAGES

> **A planning session** (user, S130). Output: a plan doc in `docs/plans/` that S132 can build from
> with fresh context ([[feedback-session-separation]]). **Nothing is built here.**
>
> **Why this is next:** nobody who did not know the answer has ever played Wend. Whether the game is
> fun is the biggest unknown on every route, and a static web page tests it for £0 before any app,
> store or account. Decisions behind it: [`session-130`](../../dev-logs/sessions/session-130-the-options.md).

## 1 · Fixed by S130 — do not re-open

- **Hosted, pre-generated games** (O4). S109's *unique per user* is reversed, on the record.
- **GitHub Pages in a NEW, SMALL, PUBLIC repo.** `Zlurgg/Wend` stays private: the public repo shows
  the game without giving away the method, and is the likely home of the blog later.
- **No spending; Apple parked.** If an app follows, it is Android.
- **The bench stops.** No new instruments, rails or readers in this repo. The public repo copies
  nothing from the bench beyond what the page needs to play.
- **Design axioms carry:** derive, don't hand · the guess is a **map pin + Haversine**, and the model
  never referees · anchors are drawn, not curated · the conceit (Pip really goes; writes to a friend
  who knows).

## 2 · What the plan must decide

1. **What a game IS, as data.** One JSON per game: the opener, the clue ladder by rung (TOWN /
   REGION / COUNTRY), images and their attribution, the answer's coordinates and name, and the
   scoring bands. **Start from what the bench already serialises** — a game record is ~3.2 KB (S109)
   — and list what it holds that the page must NOT ship (arm rails, gate traces, fed text).
2. **WHICH MODEL WRITES THE GAMES — OPEN, and decided by a BLIND READ, not assumed** (user, S130
   close: *"I'm not sure the stronger model shows a real improvement over the on-device one in terms
   of writing"*). Nobody has measured it; S119's *1 in 3 good, 1 in 7 broken* is the small model
   alone, and its known failures are FACTUAL (wrong landmark, loop, leak) — the kind a human reviewer
   rejects. Plan the read: the same drawn anchors generated **on-device** (Apple simulator, or Bonsai
   on Android sized small — [[project-handset-is-personal]]) and by **a strong model host-side** from
   the same fetched material, shuffled with labels hidden (`tools/blind-shuffle.py`), read by the
   user. **If comparable, ship the on-device games** — *written by a small model, a human only
   rejected the broken ones* is the investigation's own finding, and the rejection rate is a result.
   **On-device generation also removes the fetch problem**: the bench already runs the real pipeline
   there; the host route has no JVM `main` and would need one. Retrieved, never hand-authored either
   way ([[feedback-ai-driven-choices]]).
   **Pre-generated means nothing reacts to the guess**: the bench writes verdict lines per guess at
   play time. A hosted game needs them per distance band or as plain copy — the model never referees.
3. **Which rails survive a strong model plus a human reviewer.** The mask, the leak policy, the
   newness rule and the clue gates were earned on a 1-bit/3B model
   ([[feedback-rails-must-be-earned]], [[feedback-subtract-dont-port-for-new-model]]). With a human
   reading every game before it ships, **absence is the default** — keep a rail only if the plan can
   say what it catches that the review would not.
4. **Anchors.** Ten drawn fresh with `draw_anchors.py`, not picked. Say whether the draw is
   worldwide or keeps v1's UK limit, and that a reviewer may REJECT a broken game but not swap in a
   favourite.
5. **"Daily".** One game unlocked per calendar day from a start date, or all ten open with a
   day-number label? It decides whether testers can binge, and so what the test measures.
6. **The page.** Static HTML + MapLibre GL JS on OpenFreeMap (`tiles.openfreemap.org/styles/liberty`,
   no key — the app's own tiles). Read the opener → ask for clues → drop a pin → Haversine → reveal
   with the path line. **Port the MEANING of each state, not the app's presentation** (S114). Mobile
   first: testers will open a link on a phone.
7. **The fun test itself — pre-register it.** Who plays (people who don't know the answers; how many
   is enough to *steer*), and what gets recorded with no backend: per game, clues used, distance,
   solved or not, and one free-text *"was that fun?"* — a form link or a copy-paste result string
   (the Wordle share line doubles as the record). **Say beforehand what result would mean *stop*.**
8. **Licensing and credit.** A visible attribution line per game (Wikivoyage/Wikipedia/Commons,
   CC BY-SA), the game JSON licensed CC BY-SA. The page states the text was AI-written from those
   sources.
9. **Repo name and layout**, and the deploy (Pages from the default branch, or an Action). Commit
   identity per [[feedback-commit-style]] and [[feedback-project-contact-address]].

## 3 · Accepted costs — not problems to solve

- **The answers are in the page source.** A server is the only fix, and it is not worth one for a
  fun test.
- **Ten games is a sample, not a season** — n=10 steers, nothing more (the S112 sizing rule).

## 4 · The site is BOTH — the write-up and the demo (user, S130 close)

**One public repo, one site: the blog and the game together.** This answers S130's open item —
the write-up (O1) is no longer unscheduled; it is half of this build. The plan must cover:

1. **Order: games first, blog after.** Testers must not know the answers, so the blog cannot go out
   before the fun test or use any of the 10 places as examples. The testers' results go *into* the
   blog — the one result the investigation has never had.
2. **What the blog is.** Parts 1–3 of [`docs/deliverable/`](../../deliverable) (written at S20, on E2B)
   rewritten against the current record, plus the Q1–Q5 re-score from
   [`investigation.md`](../../investigation.md). **Findings, not machinery** — the bench code, standing
   rules, tools and session notes stay private.
3. **Say plainly which model wrote the games** and what the reviewer rejected — the blind read (§2.2)
   decides which story that is: *on-device works with a human gate*, or *here's what works instead*.
4. **Optional — decide here:** publish the blind read itself — the same place written by both models,
   side by side. The read produces the material anyway.
5. **Site layout**: blog pages and game pages in one static site, and how a reader moves between them.
