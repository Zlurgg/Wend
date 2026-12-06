# S88 kickoff — build the near-pin fetch in Kotlin

> Handoff written at S87 close. Paste this to start the session.

**S88 — build the near-pin fetch in Kotlin.**

Read first: the S87 block in `CLAUDE.md`, then [`session-87-near-pin-fetch`](session-87-near-pin-fetch.md)
(the spec — items 1–8 are the build), then `docs/test-results/session-87/README.md` (the evidence, if
you need to know *why* any of it is that way). The working reference implementation is
`~/StudioProjects/quant-spike/near_pin.py` — **mirror it, don't redesign it.** S87 spent the whole
session settling this spec host-side and reversed itself twice; the shape is measured, not assumed.

The pipeline: union pool (nearest-100 ∪ most-linked-100, merged by QID) → variant D place-root
allow-list → admin/settlement exclusion → name-leak exclusion → rank by pageviews. No sitelink floor,
no band.

**Four things that fail silently if ported carelessly** — each produces plausible-looking wrong output
with no error:

1. Resolve pageviews through the **enwiki sitelink title, never the Wikidata label**. A mismatch
   returns some *other* article's traffic. This already fabricated one wrong conclusion in S87.
2. **`occurrence` (Q1190554), never `event` (Q1656682).** The wrong root is why S85's filter passed
   battles and air crashes.
3. **Never truncate the pool by sitelinks.** S85's `LIMIT 60 DESC(?sl)` bound on 19 of 20 anchors and
   cut the best pin.
4. **Batch the pageview lookup** — `action=query&prop=pageviews&titles=A|B|C…&pvipdays=60`, 50
   titles/call. The bench's per-candidate REST endpoint would be ~140 calls per game.

**Do not extend the type filter.** It was tuned three times and reverted twice; a root list scored
against sentinels you wrote can only confirm your own priors ([[feedback-watch-creeping-curation]]).
Remaining misses go to the model-ranker, not to a list.

**Verification bar: a fed line, not a green test suite.** Unit tests will pass on a pipeline that
quietly returns the wrong pin. The session isn't done until you've seen the actual pin text in a real
prompt for a handful of anchors *and* confirmed it matches what `near_pin.py` returns for the same
coordinates. Cached anchors are in `docs/test-results/session-83/` and `session-84/arm-a-400/`.

**Scope:** build + port-check + a few real openers to confirm the line lands. **The scored A/B read is
its own session** — don't bundle it.

**Three things known-unresolved. Don't silently decide them:**

- **The 60-day window is a bench/device divergence.** Every threshold was measured on a 12-month
  median; the device gets 60 days. Spot-checked on 8 items, ordering held — but thin anchors' top pins
  sit at 1–5 views/day, where one view reorders them. Sanity-check on a real anchor.
- **The name-leak trade at the weak end** costs Erice its mountain for a local stadium and collapses
  Paris's eligible pool 130 → 15. Fine for the opener's one pin; possibly wrong for the clue ladder,
  which needs several.
- **The extent problem is untouched.** Macau International Airport for Zhuhai (13.1 km, across a
  border), London Luton for Stevenage. A point coordinate can't say whether Pip could have been there.
  That's the model-ranker's job.

**Finally, the thing S87 got wrong repeatedly:** it proposed configurations and wrote them up before
running them — one filter was agreed, documented and committed on the strength of a *different*
configuration's output. The pool JSON is cached, so testing a variant costs zero API calls. **Run the
configuration you're about to adopt, on the output you're about to ship.**

Nothing has ever been fed to Bonsai. "Does the model use the pin" is entirely unmeasured — that's the
half that actually matters, and it's still ahead of you.
