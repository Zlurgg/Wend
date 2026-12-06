# Session 87 — fetch the pin

> Written S85-close as S86; **re-ordered behind the rails** by the user (*"rails first then the
> fetch"*), because a pin is only worth fetching if the model is allowed to name it — see
> [`session-86-rails`](session-86-rails.md). Small and focused by explicit request (user, S85:
> *"lets try for smaller focused sessions"* — [[feedback-session-cost-ceiling]]). One build, one
> read, one decision. Evidence:
> [`session-85`](../../dev-logs/sessions/session-85-the-pin-is-not-in-the-menu.md).

## The one thing this session does

**Feed the opener a resolvable pin that is not in the Wikivoyage menu, and read whether the model
uses it.** S85 measured that 22% of fed listings resolve to a Wikidata item while **20/20** anchors
have a resolvable entity within 15 km. The pin exists; we have never fetched it.

## The build (data layer, `get(category, anchor)` shape — S78)

A geo query against Wikidata's index around the anchor's coordinate, returning `(label, sitelinks,
km)`, folded into the menu as **one line, placed first** (primacy is measured: menu lines 1–3 are
named ~2× lines 7+).

> **§1 IS DONE — settled host-side, no device time.** Results and evidence:
> [`session-87/`](../../test-results/session-87). The spec below is rewritten to what was measured; the
> original four points are kept struck-through beneath it, because two of them were **wrong** and the
> way they were wrong is the session's main finding.

**The build, as measured:**

1. **Rank on PAGEVIEWS.** Median monthly views over a trailing year, via the Wikimedia REST API
   (keyless). Sitelinks is *backwards* on real data — bot-created settlement stubs around Saintes
   carry 35–39 sitelinks and 20–37 views, while the Arch of Germanicus carries 14 and 190. Sitelinks
   measures editorial coverage; pageviews measures recognition.
2. **Resolve every candidate through its enwiki SITELINK TITLE, never its Wikidata label.** A
   mismatch does not error — it silently returns another article's traffic. `Warner Bros. Studios,
   Leavesden` (label) scores 165/mo; `Warner Bros. Studios Leavesden` (title) scores 5,555.

2b. **On device, BATCH the pageview lookup — do not port the bench's per-candidate REST calls.**
   The bench uses `wikimedia.org/api/rest_v1/.../per-article/...`, which is **one HTTP call per
   candidate**; at 60–140 eligible candidates per anchor that is unshippable. Use the MediaWiki
   Action API instead — **`action=query&prop=pageviews&titles=A|B|C…&pvipdays=60`, 50 titles per
   call** — on the same host the app already queries. 140 candidates becomes **3 calls**, and with
   the type filter folded into the pool SPARQL the whole fetch is **~5 HTTP calls per game**.
   **Do not "solve" this by prefiltering on sitelinks** — that reintroduces exactly the bias this
   session removed, dropping Alice's Restaurant (7 sl) and Hanoi Train Street (4 sl).
   **Verified equivalent on 8 spot-checked items** (Golden Gate 1,767/day vs 56,711/mo; Alice's
   Restaurant 306 vs 9,727; Arch of Germanicus 5 vs 190; Chermignac 1 vs 36 — identical ordering).
   **Carry the caveat:** `pvipdays` caps at **60 days** against the 12-month median every threshold
   here was measured on, so it is noisier to news and season. Sanity-check it on a full anchor before
   trusting it, rather than assuming the 8-item agreement generalises.
3. **Fetch the pool as a UNION: nearest-N ∪ most-linked-M**, merged by QID. Neither sort alone covers
   the disc — sitelink-sorted truncation cut the Studio Tour, distance-sorted truncation collapsed
   Paris/10th to 0.5 km of the intended 15. Sitelinks survives here only as a *reach* mechanism (the
   sole fame proxy expressible in SPARQL), never as the score.
4. **No sitelink floor.** `sl >= 5` was discarding the best tier: Hanoi Train Street (4 sl, 5,356
   pv), Glide Memorial Church (3 sl, 996), Karaweik (3 sl, 592).
5. **Type filter: the variant-D allow-list** — `architectural structure · landform · body of water ·
   park · protected area · archaeological site · monument · tourist attraction · museum`, plus the
   admin/settlement exclusion. **Chosen on OUTPUT, not on sentinels.** A minimal exclusion-only form
   was adopted first and then actually run: it returns **`French` for Paris/10th** (a language, and a
   country leak), **`Pinterest`** for San Francisco and the **Bakerloo line** for Abbots Langley,
   where D returns Notre-Dame, the Golden Gate Bridge and St Albans Cathedral. 13/20 anchors get the
   same pin either way; of the 7 that differ D wins 4 decisively and loses one good one (October
   Mountain's *Alice's Restaurant*, which D drops for Tanglewood).
   **Do not tune it further** ([[feedback-watch-creeping-curation]]) — the targeted root search that
   tried to close D's last gaps over-fit a hand-written sentinel set.
   **Not `event` (Q1656682)** anywhere: Wikidata's event root is `occurrence` (Q1190554), and that
   wrong root is why battles and air crashes survived S85's filter.
6. **Exclude the anchor's own administrative chain.** Unchanged from S85 — in **13 of 20** anchors the
   most-linked thing within 15 km *is the answer*. A pin that is the answer is not a pin.
7. **Exclude pins that NAME the answer.** Strip generic type-nouns (`national`, `park`, `mount`,
   `glacier`, `county`…) from the anchor's label, then reject any candidate whose name contains a
   remaining distinctive token. Measured across 29 anchors: **8 top pins name their own anchor**, ~6
   genuinely — *Tunis–Carthage International Airport*, *Newcastle International Sports Centre*,
   *Yeongdong Station*, *Notre-Dame de Paris*, *Monte Erice*, *Rinjani*. **Dropping them costs
   nothing: 29/29 anchors still have a pin.** This is the admin-chain rule ("a pin that is the answer
   is not a pin") by a second route, and it is selection among retrieved candidates — not the
   text-redaction pass S58 reverted. Stripping the generic nouns is required, or "Fox Glacier"
   rejects "Franz Josef Glacier" for sharing the word *Glacier*.
   It also absorbs most of the **airport problem** (3 of 10 fresh top pins were airports), since
   airports are usually named for the city they serve.

8. ~~**Band, don't maximise.**~~ **REJECTED — measured and neither cut earns its keep.** Top-pin
   traffic across 29 anchors runs min 21 · p25 2,166 · median 3,464 · p75 5,999 · max 58,752.
   *No floor:* a thin anchor's best pin **is** the low-traffic one (Arch of Germanicus 190, Komoé
   River 140), so a floor deletes it rather than upgrading it — a weak pin beats no pin.
   *No ceiling:* it does not make famous places harder. Paris's top six are Notre-Dame 58,752 · Arc
   de Triomphe 51,215 · Louvre 48,515 · Panthéon 26,410 · Champs-Élysées 23,316 · Père Lachaise
   22,596; any ceiling swaps one instantly-recognisable landmark for another (San Francisco is
   identical — Golden Gate → Alcatraz → Candlestick). **Famous cities will be easy, and that is
   consistent with the ladder's own design decision that the objective is engagement, not beating
   the player.**
   What the ranking *is* for is the **clue-reserve vs opener split** (user, this session): route the
   top-N to the ladder and the remainder to the opener. A routing rule, not a discard rule.

~~1. Rank on sitelinks, filter on distance.~~ **Wrong** — the ranker was the thing that needed
testing, and it failed. ~~3. Type-filter by INCLUSION at a high ontology node — the session's one
real unknown.~~ **The wrong question.** Both inclusion and exclusion lists were measured; the
inclusion search over-fit to a hand-written sentinel set (it selected *"any human-made thing"*, and
one root traced to a typo'd QID), and the honest resolution is a coarse gate plus letting the model
choose.

**Leak exposure to check as you build:** the fetched pin's own name may contain the town (`Bosco
Sacro di Erice`), and `alt`-style native labels are invisible to a Latin-token scan. Not a blocker —
under [[feedback-answer-leak-definition]] a famous landmark is a clue — but the counter should see
it rather than under-report by construction.

## The read (needs the phone)

One place-matched replay against S84's captured anchors — the pin arm against arm A — scored
**per-anchor, not as a batch mean** (S84: between-draw swing ±7/30 on an unchanged arm; the error bar
that survives pairing is **±2–3 at n=30**).

Two questions only:

- **Does the model name the fetched pin?** The mechanical proxy, and it is the thing being optimised.
  Baseline: fed items are named **19%** overall, 23.4% when they carry a Wikidata id.
- **Does the opener get more resolvable?** Human read as a player, plus the **casual-tier**
  guesser-eval on the anchors that changed — explicit-request only, ask before running
  ([[feedback-guesser-eval-explicit]]); the expert tier looked saturated, so casual-only halves the
  cost.

## What S86 must have settled first

The rails are prompt-only and they gate this build: **18% of fed descriptions contain a banned town
phrase and 10% a banned judgement word**, and on that material the model's escape route is
paraphrase — which is what turned Paris's unnamed canal into a Venice guess. A fetched pin whose
description carries the town lands in exactly that trap. The measured evidence, the four candidate
changes and the read live in [`session-86-rails`](session-86-rails.md).

**Carry forward into this session whichever rail arm was adopted**, and feed the fetched pin as its
**name** — its description is optional and is the part that can carry the town.

## Explicitly not this session

- **The model-ranker A/B.** Open and now cheap, but it needs the retrieved ranker first as the
  baseline it has to beat. Next session at the earliest. **§1 raised its status from optional to
  load-bearing:** the question a type list cannot answer is whether a candidate is somewhere Pip
  **stood**, **rode past**, or **saw from a distance** — and linear features prove no list can, since
  a tube line's and a river's point coordinates are both centroids, so distance is meaningless for
  each regardless of which side of the list they fall on. A sentence can express that; an ontology
  cannot.
- **Any further rail arm.** S86 adopts one; the rest stay queued there, one per run.
- **The `@600` ceiling run** and the **`alt=` gate** — each a single variable, each its own short run.
- **The pick-key weighting (b).** Unblocked by the fetch but a separate variable; `repick.py --fame`
  reads it offline on the existing 90 candidates once a fame table exists, so it costs no device time
  and should not ride along with a generation change.

---

## Added at S86-close (user): the `alt=` script gate rides along

**Why it belongs here rather than in its own slot.** S86 deleted the signs invitation — *"Signs here
are in X. You may show the real words on signs"* — because we fed **no sign text at all**, so the
only way to satisfy it was invention: 8 of 9 quoted inscriptions in the S84 records were fabricated,
including an invented street corner naming streets from the wrong district of the right city. That
removed the *dishonest* half of the feature. This gate decides whether the honest half can exist.

It is the same move as the fetch: **retrieve the real thing instead of letting the model invent it**
([[feedback-ai-driven-choices]], [[project-linguist-signs-data-not-prompt]]).

**The question, and it is a READ not an arm — nothing ships from it this session.** Can Bonsai-4B at
Q1_0 reproduce a non-Latin string faithfully, or does it garble it? Everything downstream depends on
that and nothing else does.

**The material is already confirmed** (S85): `alt` is present on **173 of 662 listings (26%)**, of
which **96 are non-Latin**. So there is no coverage question to answer first — only a rendering one.

**How to run it (host-side, no device):**
- Pull the non-Latin `alt` values from the cached anchors and group them by script — Thai, Cyrillic,
  Korean, Chinese, Japanese, Arabic, Greek, Georgian, Armenian.
- Feed a listing with its `alt` and ask for the day in the ordinary way. **Do not build a special
  prompt** — the question is whether the shipped path can carry the string.
- Score by **exact codepoint match** of the emitted string against the fed one, per script. A
  near-miss is a fail: a garbled sign is worse than no sign, because it is a confident-looking false
  detail, and worse still if a player tries to read it.
- Report per script, not as one rate. The plausible outcome is that it splits — Cyrillic and Greek
  survive tokenisation where Thai or Korean do not — in which case the feature is **script-gated**,
  not dead, and the gate is a data-side filter on the `alt` field.

**What each outcome means.** Garbles everywhere ⇒ `alt` stays out of every arm and the native-script
want goes back to the data layer permanently. Holds everywhere ⇒ it becomes the fed sign channel, and
the system prompt's *"no made-up … signs"* rail finally has a true alternative to point at. Splits ⇒
ship it behind a script filter, which is a `P282`-shaped question we already anticipated.

**One thing to check while there, since the records answer it for free:** S85 measured that a listing
with `alt` present is named **less** (13.7% vs 17.2%). Nobody has explained that. If feeding `alt`
makes it worse, this gate is where it shows up.
