# The web game and the site — the plan (S131)

> **Planned at S131, built from S132.** Inputs: [`session-131-kickoff`](archive/session-131-kickoff.md) and the
> decisions in [`session-130`](../dev-logs/sessions/session-130-the-options.md). Every item in §1 of the
> kickoff stays fixed: hosted pre-generated games, a new small PUBLIC repo, no spending, Apple parked,
> the bench stops, and the design axioms carry.
>
> **The reframe the user made at S131:** *"we are focused on testers but really this is just a demo of
> the product that the blog post describes."* **The site is the demo, and the fun test comes along with
> it.** That moves two things. Results are **stored automatically** as a side effect of play, so nobody
> is asked to report anything; and the stop criterion (§7) is a read of what the demo shows, not a gate
> the demo has to pass to exist.
>
> **S136 (user):** the generator and the page become KMP targets on the shared backend — see
> [`web-generator-kmp`](web-generator-kmp.md). It supersedes the sim harness and §6.1/§6.3's hand-ported
> JS scoring; everything else here stands.

---

## 0 · The order of work

| step | what | where | needs |
|---|---|---|---|
| **G1** | draw 15 anchors and generate them three ways: Apple sim, Bonsai, strong model | `Wend` (private) | §2 |
| **G2** | the blind read, by the user, which picks the writer | `Wend` | §2.3 |
| **G3** | review the winner's games and export the first 10 that pass as game JSON | `Wend` → public repo | §1, §3, §4 |
| **G4** | build the page; this can run in parallel with G1–G3 against a fixture game | public repo | §6 |
| **G5** | go live with day 1 = the start date; 10 days of play, results stored | public repo | §5, §7 |
| **G6** | the blog, written after day 10 and carrying the results | public repo | §8 |

**G4 does not wait for G2.** The page is built against a game JSON written by hand from one bench
record, which is **a fixture, never one of the ten**. Its one obligation is to match the schema
(§1) that the export will produce.

### 0.1 · The road to G3, from S155 (user, S154: *"a loose plan"*)

G1, G2 and the writer are settled (Apple, S136b), and the opener process reads 15/15 on the §4.1 bar (S154). What stands
between that and exporting the ten, in order. Each step settles something the next one needs:

1. **The opener text's format** (S155): paragraph breaks and agreement between page and app. **Layout only**, no change to a
   word ([[feedback-no-rewriting-model-prose]]). Typography and styling wait for step 3, so they are not done twice.
2. **The clue prompts get the opener's treatment** (likely 2–3 sessions: map, removal screen, confirm). The clue side has
   been parked since S134 and its prompt is mostly ported. S154's batch shows the symptoms: a garbled country clue,
   recited peak heights, the slicer's *"part of U."*.
   - **Extend the instrument first:** `post_batch_check.py` is mostly openers, so it needs clue rows (recitation, thin,
     rung-relative leaks, guardrail).
   - **Replay is cheap:** each record stores its clue prompt, so clue arms can run through `fm-writer` with the opener held
     fixed. **Never across openers:** a clue's slice depends on its opener (S133).
   - **Settle the word mask here** (`maskAnswerWords`, built OFF at S154): it changes what players see in clues, so it is
     decided before anyone plays.
3. **The overall appearance of the game**: after the clues, since their length and shape decide part of the layout.
   **S161 did the presentation half:** the dimmed `liberty` dark map, the rung track, guesses-left dots, pins that wear
   their verdict's emote, and Pip's stops at the reveal.
   - **Seeded at S161: the game-mechanics step** (user: *"good ideas but should be scoped and done properly as they
     are more changes rather than just ui"*). It covers a share card, visible clue cost (a `game-rules` change, since
     `wendGameScore` takes no clue count), streak/stats, a passport of countries, and an archive of days.
   - **Not yet placed against the brevity arm or the playtest.** Scope it in its own kickoff, with its own "done",
     and decide there which parts must land before step 4 judges the game.
4. **The playtest**, with **"done" written down before playing**, as §7.1 does for the demo: what counts as broken, how
   many are allowed, and who plays.
5. **Then G3:** generate on the final process, review on §4.1, export the ten. G5 and G6 follow.

---

## 1 · What a game IS, as data

**One file per game: `games/NNN.json`. Each holds only what the page shows or what scoring needs.** The
bench record is 45–58 KB (S122, S128 samples; not the 3.2 KB S109 measured — the image and clue channels
since then grew it); almost all of it is method.

```jsonc
{
  "id": 1,                       // day number; unlock = start_date + id − 1
  "schema": 1,
  "opener": "…",                 // on-device: the record's `masked_opener_text` (S132 confirms the app shows
                                 // mask-over-loop-trim, not `loop_trimmed_opener_text`); strong: raw (§3)
  "landmarks": [ { "lat": 0, "lng": 0 } ],   // the fed places' WIN discs (scoreGuess, ≤ LANDMARK_MAX_KM
                                 // = 200, radius by country) — coordinates only, never names
  "ladder": [                    // in play order, COUNTRY first; REGION absent when the bench had none
    { "kind": "COUNTRY",
      "polygon": { /* simplified GeoJSON, the answer's country only — §6.3 */ },
      "clues": [ { "text": "…" }, { "image": "<commons file>", "covered": true } ] },
    { "kind": "REGION",  "polygon": { … }, "span_km": 0, "clues": [ … ] },
    { "kind": "TOWN",                       "span_km": 0, "clues": [ … ] }
  ],
  "answer": { "name": "Matsue", "region": "Shimane", "country": "Japan",
              "lat": 0, "lng": 0, "country_area_km2": 0 },   // ⇒ bullseye radius (§6.3)
  "images": { "<hash>.jpg": { "author": "…", "license": "CC BY-SA 4.0", "page": "…" } },  // copied in, §6.4
  "sources": [ { "title": "Matsue", "site": "Wikivoyage", "url": "…", "license": "CC BY-SA 4.0" } ]
}
```

**Never ship any of these:** `system_instruction`, `user_message`, `menu`, `picked_items`, every
attempt that was not picked, `seed`, `pick_key`, timings and token counts, `fed_slice`, `fed_items`,
`typed_forbidden`, `leaked`, `named`, `near_pins`, `reserved_pins`, `pin_framing`, `opener_angle`,
`arm_rails`, `device`, `model`, `git_commit`, `guesses` and their `verdict`s, `image_candidates`, the
frozen context, and `session_label`. **The export takes fields in by name and copies nothing else.**
A forgotten field then goes missing from the page, which you notice, rather than leaking into it,
which you don't.

**The export script lives in `Wend/tools/`.** It is not a new instrument; it is the one-way door from
the bench. The public repo holds only its output.

**S132 must check two things before trusting this schema, by reading records, not code:**
1. **Clue coverage per rung.** The `ladder` batch mode auto-plays, and `clue_reveals` records only the
   clues the auto-player *asked for*: the S128 Matsue record has two COUNTRY and two TOWN clues and no
   REGION. A hosted game needs **every clue the pipeline can write for every rung**. If the records
   cannot provide that, the generation run needs a mode that reveals the full ladder before ending. That
   is the **one bench change this plan allows**, and it is generation, not measurement.
2. **The answer and region names, and the jitter.** `anchor_label` is a Wikivoyage title
   (`New Orleans/Bywater`), not a display name. The display name comes from the ladder's `name`, and
   the coordinate is the article's raw `{{geo}}`, because jitter is 0 (S96).

---

## 2 · Which model writes the games: a THREE-WAY blind read (user, S131)

**The arms** (user: *both on-device models, three-way*):

| arm | how it runs | inputs |
|---|---|---|
| **Apple** | iOS **simulator**, `run_ios_arm.sh ladder` | live fetch, the default arm |
| **Bonsai** | the OnePlus, sized small ([[project-handset-is-personal]]): 15 games, then clean up | the same anchors |
| **Strong** | **Claude, in-session**: it replays each Apple record's exact prompts. No API spend (S130 §3) | Apple's prompts, verbatim |

**Matching, and what each pair is matched on**, since *matched on one axis is not matched*:
- **Strong vs Apple are matched on the input by construction**: the strong model gets the record's own
  `system_instruction` + `user_message` for the opener. **Clue prompts are NOT serialised** (review,
  S131: `clue_reveals` holds `fed_slice` only), so **the clue prompts are rebuilt from the same commit's
  templates plus each row's `fed_slice`**. That makes the clue half matched by reconstruction, not by
  record, and the read's notes say so. S132 diffs one rebuilt opener prompt against its recorded one to
  check the rebuild is faithful.
- **Bonsai vs the others is matched on the anchor, and on the fetch only if the place-matched capture
  works on Android.** S132 checks whether `ab-anchors.json` replay is cross-platform. If it is not, record
  the fed text side by side and treat the Bonsai column as *same place, near-same material*. That is
  weaker, and the read must say so.
- **What is being compared, said plainly:** the on-device arms are the **shipping pipeline with its
  rails**; the strong arm is **the same inputs with no rails**. That is the real choice on offer, so it is
  the right comparison. It is not a model-vs-model test of raw writing, and the blog must not describe
  it as one.

### 2.1 · The anchors

**15, drawn worldwide with `draw_anchors.py`** (the bench has been worldwide since well before S109,
and v1's UK limit belonged to a deprecated build). **The role is fixed by DRAW POSITION, before
anything is generated**, so the blog set cannot end up as the rejects:
- **positions 1–5 are the blog's side-by-side set** (user: *publish the blind read on non-test
  places*). No tester ever plays them;
- **positions 6–15 are the game candidates.** The ones that pass review (§4) become days 1–10 in draw
  order;
- **a rejected candidate is replaced by a fresh draw appended at the end, generated by the WINNING model
  only**, since the read is already over. Never pick.
- All 15 are in the blind read (45 versions).

### 2.2 · The read

- **Read by anchor: three versions of one place together, shuffled within the triplet, labels hidden.**
  Pairing within the anchor removes place variance, which is the largest noise term. 15 triplets is 45
  games: a long read, so split it over sittings.
- `tools/blind-shuffle.py` reads a `samples` batch, not game records. **It needs a small adapter**
  (records → samples, grouped by anchor). That is tooling for a decided read, not a new instrument, and
  it is the only addition besides the export.
- **Per version the user records:** *broken* (wrong landmark, loop, a leak that resolves the place
  without knowledge, a refusal shipping as voice); *good* or *not*; and a free line. **The BROKEN count
  is the comparable number** (S118: two human reads disagree on about 2 in 12 for *good*). **The bar a
  batch is passed on, with the S151 rulings added, is [§4.1](#41--the-pass-bar--one-bar-so-yields-compare-across-batches-s151-rulings-written-down-s154).**
- **Pre-registered decision (rewritten S134, before any game was read — user: *"open to the best
  winning regardless of time taken"*).** The three arms compete **as equals on quality alone**;
  generation time decides nothing unless quality cannot separate them. The margins are the read's own
  noise (S118: ~2 in 12 for *good*):
  1. **Fewest broken wins** if it is more than **2 of 15** clear of every other arm.
  2. Otherwise, among the arms within 2 of the fewest broken, **most good wins** if it is more than
     **3 of 15** clear of the others in that set.
  3. Otherwise those arms are **tied**, and the tie goes to the **faster writer on the Mac** — Claude
     or Apple over Bonsai (3h23 for 15 on the emulator) — since a tie costs nothing in quality.
     *(Replaces S131's tie-break to Bonsai, which was mine; the user's S133 direction was the faster
     models, and S134 made quality the decider.)*
  - **If the strong arm wins**, the blog's story is *here's what works instead*; if an on-device arm
    wins, it is *small on-device models can do this, with these rails*.
- **The rejection rate of the winner is a result either way.** It goes in the blog.

> **SUPERSEDED at S135 (user, 2026-11-05) — before the key was opened, after place 1 of 15 was read.**
> **The web game's writer is Bonsai, decided on the product, not on the read:** *"it should be the small
> model and in that case it has to be bonsai to allow for it to be ran without emulator or simulator —
> we've done the most work on this angle … it's a story — small model generation of a game (no one
> doubts that a larger model can do these things and the game isn't novel enough to be worth having on
> its own) … otherwise we aren't demoing the product just the game."* The strong arm demos the game,
> not the product.
> - **Revised the same session (user):** *"we can use apple foundation or bonsai, both count as on device
>   models … if apple is truly better than bonsai worth considering."* **The writer is an ON-DEVICE
>   model — Bonsai or Apple — chosen between those two on this read.** The line above that Apple needs
>   the simulator was mine and is wrong in principle: `FoundationModels` exists on macOS 26+, and the
>   simulator already uses the host's model (S132), so a Mac-native harness could call it. **Unverified
>   until run**; Bonsai stays the default because it also runs on Android and pre-Apple-Intelligence iOS.
> - **Known when this was decided:** the S134 judge's per-WRITER totals (strong 3/15 broken, Apple 4,
>   Bonsai 11) — the decision was made knowing the judge ranked Bonsai last.
> - **The read's job changes:** it no longer picks a writer. It measures **Bonsai's broken rate** (≈ how
>   many generations a batch of 10 costs at review, §4) and gives the blog its **small vs large vs
>   Apple** comparison, blind. The §2.2 rule above is kept as written, as the record of what was
>   pre-registered, and is not applied.
> - **The read's result (S135, fact-checked, `session-133/g1/fact-check.md`):** combined broken **strong 3 ·
>   Apple 4 · Bonsai 10 (7 strict)**. **Apple is the writer** unless S136b's Bonsai-on-its-own-rail
>   comes back ≤ 1 broken (> 2 clear of Apple).
> - **S136b's result: Bonsai on `V11` 9 broken (7 strict) — APPLE IS THE WRITER, decided.** One judge
>   sitting: Apple 3 · Bonsai S133 7 · Bonsai v11 9. **Host timing now exists:** Bonsai 10.6 s per opener
>   on M3 Metal (S136b), Apple 5.4 s native (S136). [`session-136b`](../dev-logs/sessions/session-136b-bonsai-on-its-own-rail.md).
> - **Consequence — a host harness (S136 planning):** the chosen on-device writer generating without the app — the shared
>   pipeline (fetch, ladder, clue slices, mask) off-device (`shared` has no `jvm()` target today) and
>   llama.cpp on the Mac instead of the emulator CPU. **No host timing exists; measure it** (the 3h23/15
>   is emulator CPU, 120 s/run is the handset GPU).

### 2.3 · No verdict is written at play time

The bench writes a verdict per guess at play time. **A hosted game has no model at play time, so every
reaction is plain copy picked by geometry.** The model never referees ([[e2b-voice-not-referee]]),
and the starting copy is `DistanceBand.verdict` (global) and `withinRungVerdict` (inside a rung).
**That copy is the bench's FALLBACK**, so a player will see the same six lines over and over. That
is the named cost of having no model at play time. The fix is **2–3 variants per band, as UI copy**
(system text, not Pip's writing), picked at random. **Rules that port with the copy:**
- a wrong country is wrong at any distance, so the rung message comes first and the band never reads
  as the verdict (S123);
- the win line does not claim more precision than the win had (S123). **The BULLSEYE string *"exactly
  where I went"* breaks this**, so the web copy says *"You found me!"* and the reveal's km carries the
  precision;
- **every verdict shows `~N mi/km away`** (since S104; S63's *no km* is stale). Units follow the
  browser locale (`deviceUsesMiles`' meaning).

---

## 3 · Which rails survive a human reviewer

**Absence is the default** ([[feedback-rails-must-be-earned]]). With a human reading every game:

| rail | on-device winner | strong winner | why |
|---|---|---|---|
| **mask** (`maskAnswerTerms`) | **keep**: ship `masked_text`, drawn as a frosted block | **drop** | It is part of the on-device shipping pipeline, already applied and recorded (S123: the page has no Kotlin, so it shows the recorded transform). The reviewer reads the masked text the player will see. A strong model given the same prompt has no earned need for it. |
| leak retry, viability gate, newness, naming bar | already applied at generation | not applied | All generation-time. Nothing is re-run. |
| **leak policy** | the reviewer rejects | the reviewer rejects | Only a leak that **resolves the place without knowledge** is a reject. **Leak by fame is accepted** ([[feedback-answer-leak-definition]]), and a leak at or below the resolved rung is not a leak (S121). |
| flag cover | **keep** | **keep** | It is a property of the image, not the writer. CSS `filter: blur()` at a size checked by eye. **Colour survives any blur, so the cover only makes revealing a choice** (S126). |

**The reviewer may REJECT but never EDIT and never SWAP.** A rejection is logged with its reason and
the next anchor in draw order takes the slot. An edited game would be hand-authored
([[feedback-ai-driven-choices]]), and it would make *a human only rejected the broken ones* untrue.

---

## 4 · The review gate (G3)

- The user reads the winner's games for the first 10 surviving anchors **as the player will see them**
  (masked, with images), against the same *broken* list as §2.2.
- Output: `review.json` in `Wend` (anchor, verdict, reason). **It never goes to the public repo**, but
  its counts go into the blog.
- The export runs only over the anchors that passed.

### 4.1 · The pass bar — one bar, so yields compare across batches (S151 rulings, written down S154)

**Order:** `tools/post_batch_check.py <batch>` first (writes `check.json`), then the human read of every game, flags or not:
the counters say where to look and **cannot see a broken game** (S117).

**A game FAILS on any one of:**
1. **an answer word readable in the opener or a clue**: a word of the town's name the mask left, in the opener or in any
   clue row with text. The check marks it `FAIL`. *(Opener: user, S154. It is the first thing read, and the same mask
   missed.)* *(S151 said "a served clue". The export serves every clue row with text, the app's unserved
   ones after its served ones (`clues_for`), so on the web an unserved row is just a later clue. The bar covers all of
   them. S150 day 1 failed on both.)*
2. **§2.2's broken list:** a wrong landmark, a loop, a leak that resolves the place without knowledge (leak by fame is
   accepted; a term at or below the resolved rung is not a leak), a refusal shipping as Pip's voice.

**A game PASSES despite:**
- **an infrequent list or `Name —` stack.** Variety reads better than one shape (user, S151). *Infrequent* is across the
  batch: S150's 3 lists in 15 passed.
- **a short opener**, unless it is broken: short is usually the input's limit (user, S151). The check's `thin` flag
  (≤85 words or a bare stop) is a place to look, not a verdict.

**Not yet ruled, so the user decides when one appears:**
- **an opener that is only bare names, *nothing Pip did there*** (S153's `-trim2` Canberra: 8 words, three names). It came
  from an arm that was rejected, so no batch has had to rule on it.

**`review.json` per game:** `day`, `record`, `anchor`, `opener_read` (`story` · `in between` · `list`), `read_by`,
`verdict` (`pass` · `fail`), `reason`; and `counts` (`n`, `pass`, `fail`, the three `opener_*`). **The yield is
`pass / n`**, comparable only between batches read on this bar: S150's **14/15** was read on these rulings.

---

## 5 · "Daily": one a day, unlocked (user, S131)

- **Game N unlocks on `START_DATE + N − 1`, local midnight.** Past days stay playable; future days are
  visible as locked. One constant decides the start date, and it is set on the day of launch.
- **Why this and not binge** (user): a daily game is the format being demoed, and **coming back** is
  the fun signal that needs no question asked. The cost is a 10-day test.
- **Accepted:** anyone can read ahead in the page source or change their clock (kickoff §3). Nothing
  defends against it.
- **After the 10 days, games come in batches of 10** (user, S134 — S133's *weekly 7* is withdrawn): each
  batch is a **fresh draw**, generated by the §2.2 winner only, through the same G3 review, unlocking one
  a day from its own start date. §7.1 is read on the FIRST batch, so its 10-day sizing stands.

---

## 6 · The page

### 6.1 · Stack

**Static, with no build step for the game.** One `play/index.html` + `play/game.js` + `play/style.css`.
**MapLibre GL JS** (exact version pinned, checked current at S132: [[feedback-verify-current-standards]])
on **OpenFreeMap** `tiles.openfreemap.org/styles/liberty`, with no key. These are the app's own tiles.
**No framework.** The JSON is fetched by day number.

### 6.2 · The states: port the MEANING, not the app's presentation (S114)

1. **Today:** the day number and Pip's opener. Nothing headlines the guessing; Pip writes to a friend
   who knows (the conceit).
2. **Hunting at rung R:** the question comes from the rung's KIND, never its `name` (S114: a label built
   from `name` prints the answer). *Which country? / Which region? / Which town?*
3. **Ask for a clue:** the next unrevealed clue for the current rung. An image clue arrives covered, and
   tapping reveals it.
4. **Drop a pin → guess:** Haversine to the answer; the rung check (§6.3); a band emote, plain-copy
   verdict and `~N km away` (§2.3).
5. **Rung advance**, earned or given:
   - **earned:** the pin lands inside the answer's polygon for the current rung → the next rung;
   - **given:** after **`GUESSES_PER_RUNG` = 3** misses at a rung, the rung is revealed and play
     advances, with the bench's line (*"That's three guesses gone, so I'll give you that one — I was
     in X"*), ported verbatim.
   - **The clues per rung are capped at what the game JSON holds.** S132 confirms whether the bench
     enforces a separate cap. The reviewer read 3 as the cap; I could not find the constant.
6. **Win (bullseye) or end:** the reveal. The answer's name, the map framed on **both** points with the
   path line (the box must cross the antimeridian correctly: S125), km shown now, and the attribution
   line. Then the share line and the *anything to add?* box (§7).
7. **The game-end condition is the bench's.** S132 reads `GameSession` for the guess limit and the
   final-guess message, which states a fact and does not ask for another guess (S124), and ports it as
   it is.

**Mobile first:** testers open a link on a phone. The map takes the screen, and Pip's text sits in a
sheet over it.

### 6.3 · Scoring in the browser, with no geocoder

The bench decides the rung by reverse-geocoding the pin. **A static page has no geocoder, and it does not
need one: it only has to answer *is this pin inside the ANSWER's country / region?*** So each game ships
**the answer's own boundary polygons**, simplified to a fixed 0.01° error bound (S142; was "≤ 20 KB each"). They are fetched once at export
from OSM through Nominatim (`polygon_geojson=1`, a polygon threshold, the project User-Agent
[[feedback-project-contact-address]]) and tested with a ray-cast of about 20 lines.

- **The win is the bench's `scoreGuess`:** inside the answer's disc **or any landmark disc** (the
  places the player was told about, already filtered to ≤ 200 km at export). Dropping landmarks would
  silently shrink the win area the on-device games were played with.
- **Bullseye radius:** port `bullseyeRadiusKm(country_area_km2)` **as a computation, not a constant**:
  min(25, HOT-band width), floored at 5 km (S96/S123).
- **Bands:** the global `maxKm` table at the COUNTRY rung, and `withinRungFraction × span_km` below it.
  The constants come from `GuessScoring.kt` at export, with the commit in a comment.
- **Fixtures:** S132 writes a few JS tests that pin the ported scoring against values **from the
  Kotlin tests' own fixtures** (S125: *pin a value with fixtures measured before the change*). That
  includes Palau, the antimeridian pair, and a pin just outside a coastline.

### 6.4 · Licensing and credit

- **On every reveal:** *"Written by an AI model from [Wikivoyage: X](…) and [Wikipedia: Y](…), CC
  BY-SA 4.0"* plus the photo credits from `images`.
- **The site footer:** the game text is AI-generated from those sources, and the game JSON is CC BY-SA
  4.0 (a `LICENSE-content` file). The page code is MIT.
- **OSM, under ODbL, is credited twice.** The map shows *"© OpenStreetMap contributors · OpenFreeMap"*,
  and `about.html` says the same. The boundary polygons are OSM data, so `LICENSE-content` states they
  are **ODbL, not CC BY-SA**.
- **Commons images are COPIED into the repo under hash names, not hotlinked.** A `Special:FilePath/
  Matsue_Castle.jpg` URL names the answer to anyone who long-presses the image, which goes beyond the
  accepted cost (that cost is the page source, not the page). Their licences allow copying. Author and
  licence come from the Commons `extmetadata` at export, never by hand, and are shown **on the reveal
  only**.

---

## 7 · The demo's record: stored automatically (user, S131)

> User: *"can't we just store the results + a[n] anything to add box at the end."*

**Recording asks the player for nothing.** It happens when the game ends, with no account and no server
of our own:

- **Where it goes: Cloud Firestore on Firebase's Spark plan, written from the page over REST** (user, S144;
  replaces the Google Form). **Why:** the user wants a daily percentile (*"top 10% today"*, S143b), and a Form
  can only be written to, never queried. Firestore can be read back and counts on the server. Read from Google's own docs at S144:
  - **£0 with no card:** *"No payment information needed"* on Spark. A quota that runs out shuts that product
    off; it cannot bill. The quotas are 1 GiB stored, 50K reads/day, 20K writes/day, 20K deletes/day and
    10 GiB/month egress, far above a 10-day demo's one or two writes per game.
  - **No server of our own:** the browser calls `firestore.googleapis.com/v1/` directly. *"For …
    unauthenticated requests, Cloud Firestore uses your … Security Rules"*. The web config in the page is public
    by design, and **the rules are the only protection**: create-only, with the fields and types checked, and
    no update or delete.
  - **The percentile:** `count()` runs on the server and bills *"one read operation for each batch of up to 1000
    index entries"*. But *"Security Rules work the same on aggregation queries as on queries that return
    documents"*, so a count needs read access to the rows. Either the rows become publicly readable (they are
    anonymous) or the score is kept in a per-day histogram document. That choice is the user's.
  - **Spoofing is accepted:** a static page cannot stop a made-up row. This is true of every option that has no
    server. App Check (reCAPTCHA Enterprise, Spark limits it to four score levels) is not used unless junk
    actually shows up.
  - **No idle shutdown** is stated for Spark projects (unlike Supabase's pause, which went unchecked once Firestore won).
  - **The round trip, read off the output (S144):** a page served on `127.0.0.1` and played by `drive_page.mjs` sent
    `OPTIONS` 200 then `POST …:commit` 200 (CORS passes with only the API key), and the row read back by its `pid`
    matched the game played. Left unticked (the default since S144) and unticked by
    hand, the driver logged **no request to Firestore** and no `wend.pid` was stored. Ticked, the choice survived a
    reload. The rules: `web/firebase/check_rules.mjs`, 16/16 on the emulator and live.
  - **Before launch:** delete the test rows (`ver` `check-rules` and `s144`, written S144). The page cannot delete
    them, by design.
  - **The app side is carried, not planned** (user, S144): if an app is ever built, it writes to the same project.
    The page's write is plain REST, so a Ktor client in `commonMain` covers Android, iOS, JVM and js with no Firebase
    SDK and no platform split. GitLive's `firebase-kotlin-sdk` is the alternative if the app needs auth or live
    listeners. Its targets beyond mobile were not verified at S144.
- **What one row holds:** an anonymous player id (random, created once in `localStorage`), day, the
  clues used per rung, the guess count, the rung reached, solved or not, final km, the score (S144),
  seconds played, and the page version. **No name, and no location beyond the pins already scored.** Google does receive
  the IP, like any request to it, so the page does not claim more anonymity than that.
- **The *anything to add?* box** is shown at the end and is optional. If filled, it sends a second row
  with the same id and day.
- **Local too:** `localStorage` keeps the player's own history (streak, past days), wrapped in try/catch.
  The page works without it.
- **No share line** (user, S144: *"I'm not sure we need to be able to share — a simple demo of the concept"*).
  It was built and dropped in the same session, and "Wend" is fine as the name: only the repo is private.
- **The score, out of 100** (user, S144; `gameScore` in `game-rules`, `wendGameScore` on the page): half for
  distance and half for guesses. **Clues were dropped at S145** (user): a clue after a miss is the same information
  as one asked for, and clues do not carry equal information.
  - **Distance (50):** a win takes all 50 whatever its distance (the reveal shows no distance on a win). A miss
    gets 50 · e^(−km / 1500), using the closest pin. No pin gets 0. **The 1,500 km is a demo constant, not measured.**
  - **Guesses (50), a win only:** `50 · (1 − (pins − 1) / (3 · rungs))`, three pins per rung being the ladder's
    most. A miss earns none of it, so any win beats any miss and quitting early never beats finishing (S145).
  - **The maximum is a win on the first pin.** The score is on the reveal and in the row (`score`).
- **The percentile** (S145): when ticked, after the row's write returns 200, two counts on `day == N` (one with
  `score < mine`; composite index in `web/firebase/firestore.indexes.json`) → *"Better than X% of today's players"*
  over the others, or *"You're the first to finish today"* at n=1. The *anything to add?* box sends one `notes` row.
- **Disclosed BEFORE the first game, and OFF until ticked** (user, S144: the box starts unticked; it was planned as an opt-out) (a persistent id used for analytics probably
  needs consent under UK PECR). One line on first visit: *anonymous results are kept for a write-up
  about this experiment*, with a toggle that is also on `about.html`. **Opted out ⇒ nothing is sent and
  no id is created.**
- **The collection is deleted 3 months after the blog goes up** (it was the Sheet before S144); `about.html` gives the
  date.
- **The free text may contain personal data:** the blog paraphrases it and quotes no one. The box's
  label says *"we may quote this anonymously"* only if the user later wants quotes. That is decided at
  G6, not assumed.
- **Accepted:** the Firestore config is in the page source, so junk rows are possible. Read the rows by
  player id.

### 7.1 · Pre-registered: what the 10 days would mean (written now, read at day 10)

Who plays: people who don't know the answers. The user shares the link; **≥ 8 players on day 1
steers**, and nothing here concludes (n=10 games, S112 sizing).

| read | measured as | **stop** if |
|---|---|---|
| **come back** | of the players who played day 1, the share who play **≥ 3 more days** | **< 1/3** |
| **solvable** | the share of games ending in a bullseye | **< 30%** (a chore) or **> 95%** (no game) |
| **clues do work** | median clues used among solved games | **0** (the opener alone gives it away) |
| **anything to add** | the free text, read whole, never counted | most say it was a chore / confusing |

**"Stop" means the blog's story is *the game isn't fun yet*, and no app is built on it.** It does not
mean the site comes down: the site is the demo either way (user).

---

## 8 · The blog: after the games, carrying their results

1. **Order: games first.** The blog has no post until day 10 has played, and **none of the 10 places
   appears in it before then**. The blind-read side-by-sides use only the ≥5 non-test anchors (§2.1).
2. **What it is:** parts 1–3 of [`docs/deliverable/`](../deliverable/), written at S20 on E2B, rewritten
   against the current record, plus the Q1–Q5 re-score from [`investigation.md`](../investigation.md).
   **Findings, not machinery:** no bench code, standing rules, tools or session notes. Apple speed figures
   are labelled *simulator* (S130).
3. **Say plainly which model wrote the games**, what the reviewer rejected and why (counts from
   `review.json`), and what the blind read found. That makes the story either *on-device works with a
   human gate* or *here's what works instead*.
4. **The blind read published:** same place, three writers, labelled after the reveal. **Disclose that
   the strong arm was Claude, run in the same sessions that built the bench and wrote this plan.** The
   read was blind to the user, not to the system that produced one of the arms.
5. **The testers' results** from §7.1, as read on day 10.

---

## 9 · The public repo

> **Superseded 2026-12-06 (user):** Wend itself went public (a snapshot; the old history is the private
> `Zlurgg/Wend-archive`), so the separate repo was folded in and deleted. The site is **`site/`** in Wend, served at
> **`zlurgg.github.io/Wend`** by `.github/workflows/pages.yml` (an upload-only Action, not Pages-from-root), licensed
> by `LICENSE` (MIT) + `LICENSE-CONTENT.md` (CC BY-SA 4.0). The layout below still holds, rooted at `site/`.

- **Name: `Zlurgg/where-pip-went`** (my recommendation; GitHub names are case-insensitive, so a public
  `wend` would collide with the private `Wend`). Pages URL: `zlurgg.github.io/where-pip-went`. **The user
  confirms it at S132 before creating the repo**, since the repo is outward-facing.
- **Layout:**
  ```
  index.html          landing: today's game, big; one line "an experiment in small AI writing games"
  play/               the game (index.html, game.js, style.css, vendor-free)
  games/001.json …    the ten, plus LICENSE-content (CC BY-SA 4.0)
  blog/               empty until day 10; then the posts
  about.html          credits, sources, licences, what is recorded
  LICENSE             MIT (code)
  ```
- **How a reader moves between them:** the landing goes to today's game. The reveal links to *about*,
  and after day 10 also to *how this was made* (the blog). The blog links back to play every day.
- **Deploy: Pages from the default branch, root**, with no Action. **Plain HTML for the blog too, so
  there's no Jekyll** (`.nojekyll`). Ten games and a handful of posts don't earn a build step.
- **Commits:** author `Zlurgg <zlurgg.marq@gmail.com>`, Conventional Commits, no co-author trailer
  ([[feedback-commit-style]], [[feedback-project-contact-address]]). **The user's personal address never
  appears.**
- **What it copies from `Wend`: only the ten JSON files and the ported scoring constants.** No prompts,
  no Kotlin, no notes.

---

## 10 · What S132 starts with

1. **Confirm the repo name** and create the repo (outward-facing ⇒ ask first).
2. **Read records for clue coverage and prompt serialisation** (§1, §2), and **check whether Android
   capture works cross-platform**. These three facts decide whether G1 needs the one bench change.
3. **Write the export + blind-shuffle adapter** and the one fixture game.
4. **Start G4 (the page) against the fixture** while G1 runs.
5. **Verify the Form POST and the MapLibre version** before building on either.

**Not in S132:** the blog (G6). It needs day 10.
