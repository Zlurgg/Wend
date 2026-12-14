# Tools — the host-side probes and readers, and what each one is wrong about

> **Read on demand. CLAUDE.md carries WHAT each tool answers; this file carries HOW IT CAN MISLEAD
> YOU.** Split at S103, on the same principle as [`lessons.md`](lessons.md): the trigger has to be
> loaded, the caveat only has to be reachable before you trust a number.
>
> **One caveat stayed in CLAUDE.md deliberately** — `pull_records.sh`'s destructive-action guard. A
> warning you need *before* you act is not the same as a warning you need *before you believe a
> result*, and only the second kind belongs in a file you have to remember to open.
>
> **Every entry ends with the same question: what is this tool blind to?** That is the S96b standing
> rule applied to our own instruments — a test is blind along every axis it does not measure — and
> S102/S103 found four instrument defects that this file exists to stop recurring.

---

## What each tool ANSWERS — the index, moved from CLAUDE.md at S115

*Every number one of these produces should be read against its own entry below.*

**Tools — what each one ANSWERS. What each is WRONG about is in
[`tools.md`](docs/notes/tools.md), and every number one produces should be read against its entry
there** (S103 — four instrument defects across S102/S103 are why that file exists).

- `tools/pull_records.sh` — pull the device's records THEN clear, as one step. **Never run the bare
  `rm` on `game-sessions/`** ([[feedback-clear-device-records-after-pull]]); it destroyed a live batch once.
- `tools/read_ladder.py` — **the only reader of anything below the opener**, and the only one that reads either image channel, and the source of every
  clue-side row. Two weld classes are not lexically detectable and stay a human read; **MISATTRIBUTION's
  flags are a shortlist to hand-read, never a count** (S107).
- `tools/read_sections.py` — S124. **How many ARTICLE SECTIONS one upper-rung fed slice runs together.**
  Verdict: **652 of 654 (100%) span two or more**, modally three. It is a LOWER BOUND — see its entry.
- `tools/probe_country_frames.py` — **it set `MAX_FRAME_EDGE_KM`**; re-run it to re-argue that constant.
- `tools/probe_country_channels.py` — which country-level channels identify without naming.
- `tools/probe_image_supply.py` — S103, both image-channel supply questions. **Its 0.98/44% is the OPENER keying** (S108).
- `tools/probe_leak_by_fame.py` — S104. **Verdict: no link-based rail.**
- `tools/probe_sitelink_fame.py` — S105. **Verdict: sitelinks are NOT SEPARABLE; the threshold is dead.**
- `tools/probe_unit_flag.py` — S108. **WHICH flag, not whether** — it set the rank+qualifier filter.
- `tools/probe_town_image_supply.py` — S108. Image supply keyed on the CLUE, not the opener: **2.45 / 20% zero**.
- `tools/probe_name_hand.py` — S106. **Verdict: demote, don't drop** — a blanket drop empties 4.1% of pools.
- `tools/drive_page.mjs` — S143. **The web page played in a phone-sized headless Chrome, screenshotted per state.**
- `tools/post_batch_check.py` — S154. **The one command after `wend-gen`:** every counter we own, per game, flags for the human read, `check.json` beside the batch.
- `web/firebase/check_rules.mjs` — S144. **The record's Firestore rules, read off the wire** with the page's own REST calls.
- **Off-repo (`~/StudioProjects/quant-spike/`):** `draw_anchors.py` (fresh anchors) · `probe_upper_recall.py`
  · `probe_rotation.py` (**the port of `buildRungSlice`**, pinned by a unit test) · `probe_source_ab.py`
  (**verdict: DO NOT SWAP**) · `probe_continent_recall.py` · `probe_pure.py` · **`read_clues.py` IS the
  record of the S76 clue recipe** — read it before quoting an S76 number.

## `tools/pull_records.sh` — get the device's records

Pull THEN clear, as one step. It refuses if there is nothing to pull, and only clears after verifying
the count.

**Why it is one script and not two commands.** The two halves got separated once and the bare `rm`
destroyed a live 25-minute batch ([[feedback-clear-device-records-after-pull]]). That is why the
warning lives in CLAUDE.md rather than here.

---

## `tools/read_ladder.py` — the only reader of anything below the opener

    python3 tools/read_ladder.py docs/test-results/session-NNN/<batch>

**Reads:** chain shapes · where guesses were spent · earned vs conceded rung moves · bands **by the
rung the player stood on AND by the rung the guess was voiced at** · clues and their pools · refusals
· a wrong-country check · the opener's own numbers (S98) · and **seven** rows computed off `fed_slice`:

| row | since | what it answers |
|---|---|---|
| ROTATION | S101, fixed S103 | did the slice rotation fire, and did two games at one unit get different feeds |
| RECITATION | S101 | longest verbatim run lifted from the feed into the clue |
| WELDS | S101, recalibrated S103 | fragments the caps or the name-strip welded into nouns, **split fed vs reached-the-player** |
| HEADER RESIDUE | S101 | bare subheading tokens in the feed — by design, not a defect on its own |
| STRIP RESIDUE | S103, **widened S107** | what an excision left behind: a dangling ` .`, a stranded `'s`, a **headless article** (*"the comprises an area of"*), a **stranded preposition** (*"the official languages of,"*) |
| TYPED FORBIDDEN | S103 | did the S102 rail widening fire, and did a typed term survive into the feed or the clue |
| MISATTRIBUTION | S107 | a clue stating **of the unit** a figure its slice gives to a place **inside** it — prints an OPPORTUNITY denominator, and `UNEXERCISED` rather than 0 when no slice offered the chance. **Numeric subclass only**; the non-numeric shape stays a human read |

**What it is blind to, in its own words.** Two weld classes are **not lexically detectable** and stay a
human read: a caption welded to the next paragraph (Canada's Beavertail/Ottawa, Florida's orange
grove — both read as grammatical prose), and a subheading welded to a *truncated* sentence (Ein Gedi's
`History. Until the Middle Ages`). **Absence in the WELDS row is not absence.**

**It refuses rather than degrading.** On data that cannot carry an answer — a pre-S95 record, an
upper-rung clue with no `fed_slice`, a clue with no `typed_forbidden` — it says so and declines,
because a clean result on unreadable data is worse than no result (S95). An all-empty TYPED FORBIDDEN
batch reports **unexercised, not passed**.

**S107 — MISATTRIBUTION's flags are a SHORTLIST, never a count.** It decides whether a fed sentence
is about a place inside the unit by reading its first capitalised word, and a capitalised
sentence-opening non-place defeats that. It raised one on **every batch it has run on** — `Archaeological`,
`Nation-wide`, `These`, `Around` — each patched, each followed by a new one next batch. **Read every
flag by hand before quoting the number**; the stoplist is a filter, not a solution. Its OPPORTUNITY
denominator is the more reliable half.

**S107 — STRIP RESIDUE reported a false CLEAN for four sessions.** Its two S103 shapes both require
the excision to have left the WHITESPACE behind (` .`, a spaced `'s`). Where the space collapsed with
the noun, the scaffolding stands adjacent to its punctuation or its verb and nothing matched — so the
row printed *"none on either side — every excision closed up after itself"* on batches carrying
**4-to-6 affected feeds in every ten**, back to S105 and probably earlier. It was found by hand, off
a clue that reached a player: Taxila's *"and English are the official languages of, serves as the
lingua franca of."* Re-read with the two new shapes, the same archived batches report fed **5/40**
(S105), **12/36** and **9/39** (S106) rather than the near-zero they showed at the time. **Any S102–S106
claim resting on that row being at 0 is unread, not verified.**

One known false positive is accepted in the new shapes and named in the code: a phrasal verb closing a
sentence (*"watching the tide pull in."*). Admitting the prepositions *to/by/between/around* cost four
more on clean idiom, so the list is *of/in/from* only.

**Its history of being wrong, which is why the row above says "fixed S103".** It crashed on the first
clue-only batch (dividing by an empty guess sequence, S100). It printed *"the partition is BROKEN"* on
a healthy build twice (S99: counting across rungs, then across *dropped* clues). Its weld row
over-reported on Roman numerals, quoted phonetics, name particles and initialisms (S102, corrected
S103 after finding **five** false positives where the kickoff named two). Its rotation warning judged
`(lead, window)` when five windows decide the slice (S102, fixed S103).

---

## `tools/probe_country_frames.py` — what a country's bounding box actually spans

S96b. Reverse-geocodes a point in each of 26 countries **at the camera's own zoom** and prints how far
every box edge sits from the centroid.

**It is what set `MAX_FRAME_EDGE_KM = 3,400`**, and re-running it is how that constant gets re-argued
rather than re-guessed. The separation it found: every antimeridian artefact ≥3,620 km, every honest
extent ≤3,239 (China).

**Blind spot:** its `area km²` column is **unreliable** — `MIN()` over multiple P2046 statements. The
clamp never uses area, so this has not bitten, but do not quote the column.

---

## `tools/probe_country_channels.py` — which country-level channels identify without naming

S100 kickoff. Reads every country's Wikivoyage **Eat** section (all 37 exist) and pairs it with a
SPARQL half on typed channels, sorted by share-count.

**Its typed half is NOT what shipped.** S100 found the unit's own article prose **subsumes** these
channels — the Talk section *is* the language, the Eat section *is* the dish — so the feed is prose
and the share-count survives only on the **rail**, generalised as `statesSharing`.

**Keep it for its RULE, which is what generalises:** an attribute with ~one value per country resolves
and leaks; one with a handful of values across 200 countries never can. Re-run it to re-argue a
channel rather than arguing about one.

**Blind spots:** the naive bold/italic Eat parse returns etiquette and region names as often as
dishes. And **the region half is the harder one** — 26 of 27 admin-1 articles exist but **3 resolve to
a disambiguation page** (*Washington*, *Victoria*, *New York*), and the region's typed channels are
thinner than the country's, so it leans on prose.

---

## `tools/probe_image_supply.py` — both image-channel supply questions, in one cached run

S103. **Half A** joins the records' `opener_cell.near_pins[].qid` to the opener text through a port of
`namedInOpener`, then to Wikidata P18 — answering *how many images can the pin channel serve in one
game* once keyed on what the opener **named**. **Half B** asks P41 / P94 / P237 over **the admin-1
units this corpus actually draws** — answering *can the unit channel serve at the region rung*.

**The port is checked before its numbers are used:** `named_in_opener` reproduces the app's recorded
`pick_key.named` on 390/390 openers, and the check is printed at the top of the read rather than the
bottom. A supply figure computed with a looser rule than the app's would be measuring a channel we do
not have.

**Blind spots, all three stated in the read itself:**

- **Half B resolves a unit by NAME; the app can resolve it by sitelink QID** (`pageWikidataId`), so
  the coverage figures are a **floor**. *Tierra del Fuego* label-matches an archipelago and a
  territory, neither of them the province.
- **The corpus denominator is 56% US states**, whose flags are universal, so every headline number is
  flattered by the anchor pick's known US weighting — hence the non-US column beside each one.
- **Present is not distinctive, and neither is it recognisable or licensed.** Coverage counts
  existence. Whether a seal resolves anything a player can use is a human read on the files.

**Its own instrument defect, fixed in session:** the first run counted SPARQL *rows* rather than
entities, so an item with two flags answered twice and *"Minas Gerais (Q39109, Q39109)"* was reported
as ambiguous between an item and itself — dropping two units out of the denominator. And its first
arrow-only row pooled builds from before the region rung had a voice, reporting a 71% silence rate
that was entirely build history.

---

## `tools/probe_leak_by_fame.py` — is a leak-by-fame term linked, or bare prose?

S104. Reads the **raw wikitext** of the sections the records say each known leak was fed from
(*New York* ← `United States/Eat` and `/Climate`, *Hershey* ← `Pennsylvania/Eat`, *Kaaba* ←
`Saudi Arabia/Talk`) and classifies every occurrence of the term **LINKED / EMBED / BARE**. It exists
to answer the one question that decides which leak-by-fame options are available, before any argument
about thresholds. **Verdict: 1 entity-linked · 1 media-embed · 5 bare ⇒ no link-based rail.**

**Read the split, never the ratio.** The headline number is not the finding — *Hershey* carries a bare
and a linked occurrence **in the same sentence**, so a link rail strips the citation and leaves the
bolded, line-leading leak. A tool that only printed `1/7` would have been read as *partial coverage*
when the truth is *actively wrong on the case that matters*.

**Its own instrument defect, fixed in session and worth remembering as a class:** the first run scored
`[[File:Carnegie_Deli_Cheesecake.jpg|thumb|New York–style cheesecake…]]` as a **linked** occurrence of
*New York*. That bracket resolves to a photograph. It over-stated the one number the probe exists to
produce, **in the direction that keeps a dead option alive**. File/Image/Category embeds are now their
own column rather than folded into either bucket, because that is the case which *looks* like a link
and is not.

**Blind spots:**

- **It reads TODAY's article, not the one S102 fed.** Two of four cases are already unscoreable — the
  terms left those sections within eight days. The probe now prints which sections hold the term today
  instead of reporting "none", so *missing evidence* cannot be misread as *evidence of absence*.
- **It scores the SOURCE, not our `fed_slice`.** A term reported "linked" is *available* to a
  link-based rail; whether our extractor still holds the link by the time it builds the feed is a
  second question, and visibly no — `fed_slice` is plain prose.
- **Four cases is not a corpus.** It measures the leaks a batch happened to surface, not the class.
  The standing rule that a leak rail cannot be closed by enumeration applies to the probe too.

---

## Off-repo — `~/StudioProjects/quant-spike/`

- **`draw_anchors.py`** — fresh anchors, mirroring the app's real data path. Drawn, never picked
  ([[feedback-fresh-anchors-each-pass]]).

**The S101 trio.** Each spawns `llama-server` and writes a markdown read into
`docs/test-results/session-101/recall-probe/`:

- **`probe_upper_recall.py`** — zero-data recall at country and region, four arms. **Its leak scan is
  the APP's letter-lookaround rule**, not `read_rungs`' weaker `\b` one. Verdict: recall **fails** at
  both altitudes, so the upper-rung fetch is load-bearing.
- **`probe_rotation.py`** — **the port of `buildRungSlice`**, and its seed is pinned against Kotlin by
  a unit test, so a divergence fails there first rather than silently producing a read about a
  different algorithm.
- **`probe_source_ab.py`** — Wikipedia vs Wikivoyage. **Verdict: DO NOT SWAP.** Its **section mapping
  is the experiment's own risk** — matching a Wikipedia section to a Wikivoyage one is a judgement —
  so every matched heading is recorded in the output.

**The older recall pair:** `probe_continent_recall.py` (CONTINENT) and `probe_pure.py` (TOWN).

**`read_clues.py` IS the record of the S76 clue recipe** — read it before quoting an S76 number. S100
lost most of a session to a sentence *about* this harness being carried in place of the harness: *"S76
fed language + dish"* describes what the model **wrote**, not what it was **fed**.

## `tools/probe_sitelink_fame.py` — does a sitelink count separate a leak from a good clue?

S105, kickoff §2 step (2). Scores the known leak-by-fame entities and the settled-good clue terms by
**Wikidata sitelink count**, to decide whether a fame threshold could ever split them.
**Verdict: NOT SEPARABLE — the option is dead.** Overlap band `[32, 52]`; *Procambarus clarkii* and
The Hershey Company both sit on **exactly 32**, and kale (52) outranks Hershey, PA (41).

**It scores PINNED QIDs, not a search — and that is the point, not a shortcut.** A threshold of this
shape is typed (the `statesSharing` shape), so it would run on QIDs already in hand and never do a
string lookup. Scoring a top-search-hit would measure a resolver we would not build.

**Its two instrument defects, both recorded because both pushed toward the expected answer:**

- The first cut *did* score `wbsearchentities` top hits, and was wrong on half the rows — `poutine`
  scored a **2015 rap song** (0 sitelinks) rather than the dish (43), `Hershey` a **surname** (2)
  rather than the town (41), `crawfish` the **spiny-lobster** family rather than crayfish. It printed
  NOT SEPARABLE off those numbers: **the right verdict for the wrong reason.** Only the rejected
  runners-up column exposed it.
- A hand-pinned QID was then also wrong — `Q207006` is **Wolfram Alpha**, not *Procambarus clarkii*
  (`Q1133124`). Caught by the live label print, which is why the pins are never trusted silently.

**Blind spots:**

- **Five leak entities is not a corpus** — the enumeration rule applies to the probe as it does to the
  rail. This measures the leaks a batch happened to surface.
- **Sitelink counts move**, and S104's finding that the *source* moves applies here too.
- **It tests separability only.** A NOT SEPARABLE result kills the threshold option outright; a
  SEPARABLE one would not have endorsed it, because S96b's rule still bites — a threshold that
  separates a corpus by each item's worst case does not separate every case.

## `tools/probe_name_hand.py` — how often does a fed clue item's own NAME contain the answer?

S106, from the playtest. The town rung fed `San Francisco Opera` at
`San Francisco/Civic Center-Tenderloin`, the model wrote it, and the leak scan reported the clue
**clean** — `detectLeak` strips handed names before scanning, longest-first, so the handed name
swallowed the forbidden phrase inside it. That clearance is deliberate and it is what lets
*Whitstable Castle* clear. The probe does not ask whether it is a bug; it asks **what a drop rule
would cost**, because that is what decides between *drop*, *demote* and *leave alone*.

**Verdict: DEMOTE, don't drop.** Over 1,044 recorded games / 343 clues with fed items — 9.1% of fed
items carry the anchor's own name, 12.8% of clues are fed at least one, **16 reached a player**, and a
blanket drop would leave **4.1% of clue pools empty**. So they sink to the back of their own tier and
are fed only when nothing cleaner exists.

**Read the two classes separately — the headline number merges them.** A further **16.5%** of fed
items carry the COUNTRY's name (*National Museum of Pakistan*, *Senegal River*), and those are **not**
a leak at the town rung: `forbiddenAtOrBelow` frees the country's terms once the country rung is
established, because the player was told it several bubbles up. Running the probe without splitting
anchor-name from country-name reports 25.7% and recommends a change that would be wrong.

**Blind spots:**

- **It is a FLOOR.** The record carries the anchor label and the chain, but not the demonyms, the
  official language or the P1705 native label, so it reconstructs only part of `forbiddenPhrases`.
- **It cannot re-deal.** It reports what *was* fed, so it measures the exposure, not what a demotion
  recovers — the post-fix number has to come from a batch (S106: 8.5% → 1.5%, 2 → 0 reaching a player).
- **"The model wrote it" is a substring test on the clue text**, so a name the clue paraphrases rather
  than quotes is invisible to it.

---

## `tools/probe_unit_flag.py` — S108. WHICH flag, not whether

Answers the question `probe_image_supply.py` half B could not: given that a unit has a P41, **which
of its values is the current one**. `wdt:P41` flattens rank and qualifiers, so a coverage figure says
nothing about the pick. Reports the naive-vs-filtered disagreement, the survivor count per unit, the
degrade chain's coverage, and a content-type check on every picked file.

**Verdict: the filter is load-bearing.** 3 of 86 units disagree, one of them the United States at 98
draws. The pick is unique for 83 of 86. All 161 picked files rasterise through `?width=`.

**Blind spots:**

- **The admin-1 denominator is S103's 31 units, hardcoded, and the corpus now draws 49.** Reusing
  that table avoided re-deriving a resolution S103 already published and hedged; it also means the
  REGION rows describe a corpus 18 units smaller than today's. The COUNTRY rows resolve live.
- **It resolves units by LABEL**, so it inherits S103's floor caveat exactly — *Tierra del Fuego*
  matches an archipelago. **The app does not**: it takes the QID from the Wikivoyage sitelink, so live
  coverage is at or above what this reports.
- **13 of 68 corpus "countries" do not resolve** to a single sovereign state (Macau, the Faroes, the
  BVI, `Paraná, Brazil`). They are absent from the denominator rather than counted as failures.
- **It cannot see whether a flag is a GOOD clue.** That is a player question.

## `tools/probe_town_image_supply.py` — S108. Image supply keyed on the CLUE, not the opener

The same measurement as `probe_image_supply.py` half A on the denominator the town-rung channel will
actually run on: the items a TOWN clue was **fed**, joined back to that game's own pins and menu
listings. **mean 2.45, 20% zero**, against S103's 0.98 / 44% — see
[the lesson](lessons.md#s108--when-the-surface-moves-the-key-moves-and-the-supply-figure-moves-with-it).

**Blind spots:**

- **It reports FED, not NAMED.** A clue is dealt two items and writes about one; 15 of 266 clues name
  the item that has **no** image while the sibling has one. The rule the plan settles on
  (named, else fed-when-it-named-nothing) is **59%**, not this tool's 65%.
- **Name matching is exact-and-lowercased** against the game's own pins and menu. An item fed under a
  name that does not appear in either list counts as `unmatched` rather than as missing an image.
- **It reads `wdt:P18` only.** Verified sufficient at S108 — every other image property on those 226
  QIDs sits on an item that already has P18 (2.45 → 2.46) — but that is a finding about this corpus,
  not a guarantee.
- **The corpus is 105 games**, every one of them a build old enough to record `fed_items` at TOWN.

## `tools/read_ladder.py` — the S108 additions

- **The UNIT IMAGE section is branched out before every text counter**, so an image row cannot be
  counted by an instrument that has no string to read and cannot move the text channel's
  denominators. Adding a channel to this reader means doing the same.
- **Two of its six rows are printed as MATERIAL, not counts** — *does it resolve the unit* and *does
  it resolve it TOO FAST*. Both are questions about a player and neither is computable from a record.
- **`clue index` reads UNREAD on a clue-only batch**, because nothing there is served to anybody.
- **The degrade row says UNEXERCISED when every unit answered on P41** — a null result needs a
  denominator (S106), and here it needed a datatype too (S108).
- **Per-game keys are `session_id`, never `anchor_label`** — the draw repeats about once in thirty.

## `tools/read_ladder.py` — the S109 additions

- **The TOWN IMAGE row prints and then FALLS THROUGH.** It is the S108 rule's opposite and both are
  right: a unit image is a photograph alone and must leave before the text counters, a town image
  rides **with** a clue whose words those same counters must read. A row that carries a picture and no
  words leaves, like a unit one.
- **The channel discriminator is `image_item` / `image_property`, never text presence.** Text presence
  is true today by coincidence of the shipped shape, and would re-file every row the day an image
  ships without words.
- **Its denominator is SERVED TOWN CLUES**, counted in the text path so it can only move with the
  clue it divides. Not `clues_served`, which spans three rungs.
- **Two of its six rows are MATERIAL, not counts** — *does the blurred state read as a clue* and
  *does revealing end the game*. Both need a player.
- **`revealed n/m` is not a player-behaviour rate.** The scripted batch never taps; a non-zero count
  means a human tapped while the batch rendered the live game underneath.
- **`keying` prints every case-B row for a HUMAN read.** The picture is provably the sentence's
  subject only in case A; case B says no *name* matched, which is not the same as no *item* matched.

## `tools/read_ladder.py` — S111: it reads an iOS record unchanged

No change was needed, and that is the point. `FileRecordSink` (iosMain) writes the same
`<sessionId>.json` shape with the same `BatchJson` encoder as the Android `SessionRecorder`, so a
batch from either arm reads identically. Verified on the S111 Apple batch.

**What it is WRONG about on an iOS record:**

- **`device.android_version` carries the iOS version** (`"iOS 26.5"`). The key name is deliberate —
  it is a serialised field every tool and every record since S13b reads, so renaming it would orphan
  the corpus. **Read the key as "platform version", not as an Android version.** Track-B renames it
  once, with the readers.
- **`model.file_path` is empty** on a platform model. There is no file we ship or can point at; the
  `PlaceNarrator` contract says so explicitly. An empty path is not a missing value.
- **`prompt_tokens` / `tokens_per_sec` are 0 / -1** on the Apple arm. `FoundationModels` reports no
  token counts, so **the prefill/decode split S83 added is unavailable on that arm** — it is
  unreported, not zero. Any cost row keyed on those silently reads as free.
- **The `seed` is recorded and was ignored.** `GenerationOptions` has no seed, so two attempts with
  different recorded seeds are the same generation. **Do not read distinct seeds as distinct
  samples** — S111 measured 7 attempts producing 3 distinct outputs.

## The iOS app IS a batch harness — `-autorun`

`xcrun simctl launch booted uk.co.zlurgg.Wend -autorun -batch N` plays N whole ladder games and
writes records to the app's Documents directory; `-runs N` instead generates N single openers in one
process. Pull them with `xcrun simctl get_app_container booted uk.co.zlurgg.Wend data`.

**It drives itself deliberately** — the standing rule is that the user drives the UI
([[feedback-harness-driving]]), so a run that has to be verified from a script must not be tapped by
coordinate. It is also the more reproducible of the two.

**What it is WRONG about:** the batch is `count` ATTEMPTS, not `count` games. A game that fails
before its opener (S111: `CONTEXT WINDOW EXCEEDED`) consumes an attempt and writes no record, so
**`N` requested can yield fewer than `N` records and the shortfall is a result, not a lost run** —
count the `Ladder game i/N failed` lines in the log before reading a denominator.

## S112 — three tools, and what each is wrong about

### `tools/fm-probe/window.swift` — where Apple's context window actually bites
**Answers:** the largest prompt that still generates, by bisection, at a given `maximumResponseTokens`.
**Verdict it produced:** ~**17,100 chars** of natural prompt, and `maximumResponseTokens` **does not
move it** — the check is on the prompt alone.

**WRONG ABOUT:** it pads by **repeating the prompt's own menu lines**, and repeated text tokenises
better than novel text, so its char ceiling is an **upper bound**. Reason with the independent
**4.18 chars/token** figure from a real captured prompt instead. It also cannot distinguish *prompt
too long* from *generation ran to the wall* — only the **elapsed time** does that (a pre-check is
0.9–6.6 s; a runaway took 38 s).

### `tools/run_ios_arm.sh` — run one Apple arm over the captured anchors
**Answers:** `capture N` draws the anchor list; `<arm> <outdir>` replays every anchor under that arm.

**WRONG ABOUT — two bugs it already had, both of which produced plausible wrong answers:**
- Its first completion check was *"record count steady for 60 s"*, which **called a partial batch
  complete** because a 38-second runaway outlasts the idle window. It reported **3 of 20 as done.**
  Now waits on the exact condition (every anchor produced a record or a failure) with a stall
  backstop that reports **SHORT**, never *complete*.
- `capture` polled `until [ -f ab-anchors.json ]` on a file that already existed, so it returned
  instantly and **reported the PREVIOUS capture as this one's result.**

**It does not build or install the app** (S150 — the command was in no doc). Rebuild first:
`xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug -destination id=$WEND_SIM
-derivedDataPath <scratchpad>/dd build`, then `xcrun simctl install $WEND_SIM <dd>/Build/Products/Debug-iphonesimulator/Wend.app`
and `cmp` the installed `Wend.debug.dylib` against the build. The default DerivedData copy is stale (Nov 2), so
checking strings there reads the wrong binary.

It deletes `game-*.json` between arms but **never `ab-anchors.json` or `itinerary-context.json`** —
those two are what make the arms comparable. Deleting either silently turns a paired comparison into
two independent draws.

### `tools/read_quality.py` — the QUALITY counters (S118)

    python3 tools/read_quality.py docs/test-results/session-NNN/<batch>/arm-* [--sensitivity]

**Answers:** the two failures `compare_arms.py` provably cannot see, which is why S117 scored four
broken games green on every counter it owned.

- **`frame`** — the worst repeated word 5-gram. Parramatta's *"a nice, cool day, and to go to a nice,
  cool X"* scores **5** here and **2** on `worst sentence repeat`, because the frame is a phrase and
  the sentences differ by one word.
- **`farthest` / `pins` / `off-anchor %`** — the near-pins the opener NAMES, and how far away they
  were. It **never names a town**: S117's different-town rate failed validation trying to (it counted
  `Marin County`, `Nada-ku`, the bare word `District`, and **its 42%/72% must not be quoted**). This
  one matches the pin labels we fed and reads the `km` we already stored.
- **corpus monotony** — n-grams shared by 3+ games. *"a sense of peace and tranquility"* is in 3 of
  12 `arm-seeded` openers and 5 of 12 baseline ones. No per-game counter can see it.

**Validated both directions** against an independent human read of the twelve `arm-seeded` openers
(S102/S103 — a new instrument is an unread instrument): the union of the two counters flags 7 of 12
and is **silent on all three graded GOOD**.

**WRONG ABOUT:**
- **It cannot see RECITATION, and neither can anything else here.** Port Campbell is near-verbatim
  guidebook prose with *"I drove to"* in front and scores `frame 1`, `farthest —`, `off-anchor 0%`.
  `reading-results.md` §3 names this blind spot and **S118 did not close it.**
- **DO NOT rank arms on corpus monotony.** It orders `seeded-nucleus` best and nucleus is recorded
  dead — the row tracks sampling entropy, not quality, which is S101 (*a counter can sit inside the
  range of the arm it was built to separate*) arriving again. It is a **within-arm** diagnostic: it
  names the die the corpus is stamped from, which is actionable for prompt work.
- **`off-anchor %` is the weaker of the two pin rows.** It misses Visegrád, whose first three stops
  are 6.8/12.3/11.7 km pins in two other towns but whose share is diluted by seven menu items named
  afterwards. **Read `farthest`.**
- **Matching is substring, not word-bounded**, deliberately — `\b` breaks on fed labels ending in
  punctuation (`Majestic Monument Valley Touring Co.`). The risk it carries, a short label matching
  inside a longer word, did not fire over these 24 games but is not ruled out for `Coop` or `CBA`.
- **It is not in `pick_key` and must not be.** A quality proxy built for the old failure selects the
  new one (S113).

### `tools/compare_arms.py` — place-matched arm comparison, anchor by anchor
**Answers:** the pre-registered rows per arm, plus `identical to baseline` and the per-anchor grid.
Every scored field is read off the record's own `pick_key` (S83 put it there so an offline script
would not re-derive `leaked`).

**WRONG ABOUT:**
- Its `seconds` row originally summed **only the picked attempt**, so six inert retries showed as
  costing two seconds — the row existed to measure exactly that. Now sums every attempt.
- **`identical to baseline` only means anything under a DETERMINISTIC decoder.** Under
  `.random(top:seed:)` two arms will differ unless seed *and* prompt match, so the input-drift check
  has to be re-established by diffing prompts directly.
- **`words` cannot tell a rambling opener from a LOOPING one**, and the fix for each is different —
  prompt for the first, **sampler** for the second. Read `openers repeating a line 3x+` beside it.
- **…and `openers repeating a line 3x+` merges two failures** (S113): a 3x refrain inside a 104-word
  opener and a 13x repeat across 1,996 words are not the same event and do not have the same fix.
  **`RUNAWAY (>600w AND rep 3x+)` is the game-costing row**; the other is a tic. And the RUNAWAY row
  itself **over-counts** — run 2's `Richmond Hill` is 1,666 w at ×27 and *finishes its sentence*. It
  is a shortlist to read, never a count to quote.
- **`identical to baseline` is NOT an input check under sampling** — read **`feed identical`**, which
  must be n/n on every arm in a pass. `system identical` and `task identical` say which axis the arm
  varied (a prompt-rail arm moves `system`, an **angle** arm moves `task` — it lives in the user
  message — a decoder arm moves neither). `angles used` says whether a rotation actually rotated.
- **Its pooled comparisons across passes are UNPAIRED** and carry the ~20pp noise floor; only rows
  within one `pass` are paired, and even those are seed-matched **only if the arm sets
  `deterministicSeed`** (S113).

## `tools/guesser_eval/` — **the designed quality instrument, and it has never been wired into a session**

**What it answers:** *is this actually guessable, and is it a clue or a giveaway?* — by running the
downstream task itself (a no-lookup guesser) at **two knowledge tiers** and reading the **spread**.
Design and evidence: [`methodology-principles`](methodology-principles.md) #25.

**Why the spread and not a score.** An omniscient judge solves everything and returns a flat 100%: it
**cannot separate a giveaway from a clue**, because it recognises both. Both tiers solve it ⇒
**giveaway**. Neither ⇒ **mush**. Ceiling only ⇒ **the design sweet spot**.

**What it is WRONG about / what to watch:**
- **It is EXPLICIT-REQUEST ONLY** ([[feedback-guesser-eval-explicit]]) — heavy and billable. **Never
  run it as standard work.** Propose it; do not reach for it.
- **The spread is RUNG-DEPENDENT.** S18 measured the country rung *saturating* — both tiers 24/24,
  zero spread — while discrimination sat at the town rung (~15/24). **A flat rung tells you nothing**,
  so match the tier spread to the rung being measured or the instrument reports its own ceiling.
- **It was flagged CANDIDATE, not provisional** — per #23 an instrument earns promotion only once it
  has driven a real iteration, and **it never has**. Treat its first run as instrument validation
  (S102/S103: a new instrument is an unread instrument; validate both directions on known answers).
- **It predates the ladder architecture.** Its corpus assumptions are from the E2B era; check what it
  reads before trusting a number (S106: a corpus count can describe a dead architecture).
- **S135 — first real run, and how to run it free:** `python -m guesser_eval <export>/games --export
  --cli --model claude-opus-5-5 --out X.json`. `--cli` = one isolated `claude -p` call per guess and
  grade (no API key); `--export` = a web-game export, truth from each game's `answer`. **Those games have
  no REGION rung, so the region column is a copy of the town one.** **Result: valid, and FLAT across
  writers** — ceiling town 13/15 for strong, Apple and Bonsai alike, because every opener names local
  landmarks a knowledgeable guesser knows. Apple and Bonsai matched on every summary number; the inputs
  were checked and do differ. **It confirms the difficulty band, it cannot rank these writers at n=15.**

---

## `tools/read_sections.py` — how many sections one fed slice welds together (S124)

    python3 tools/read_sections.py docs/test-results/            # or one session dir, or one file

One row per session, then the corpus. It answers the question S124's kickoff called *the data bug and
the one to measure first*: `buildRungSlice` joins each section's window with a bare `" "`, so the
model receives Climate → Eat → History as one unseamed paragraph, and nobody had ever counted how
often that happens.

**Verdict: it is not an edge case, it is the architecture.** 652 of 654 upper-rung fed slices span
two or more sections (100%), the modal case is three, and only 2 rows in the whole corpus ever fed
one. Every session from S102 to S123 reads the same, so this is not a regression — it is what the
upper rungs have always done. (Broken down by session because *a corpus-wide count can describe a
dead architecture*, S106.)

### What it is blind to

**It is a LOWER BOUND and it says so in its own output — do not quote it as a count.** The record
stores the assembled prose, not the per-section lengths, so the number of sections is *derived* from
the caps: a section contributes at most its cap, so a prose of length L needed at least enough
sections to cover L. Ties resolve toward FEWER sections (after the lead, remaining caps are taken
largest-first), and the bound holds whichever sections the article actually had — which matters,
because `rungSections` returns only the ones present. **A row reported at 2 may have spanned 3; a row
reported at 1 spanned exactly 1.** That asymmetry is why "100% cross" is safe to state and "modally
three" is the softer claim.

**It counts CROSSINGS, not damage.** Crossing a section boundary is not itself a defect — S102 fed
all four sections deliberately, and the rotation exists to move which one leads. What this tool
measures is the *opportunity*: how often the model is handed a boundary it was never shown. Whether
the output then welds across it is a human read of the clue, and no counter here attempts it.

**It cannot see the seam arm working.** With `-arm seam` the separator is a newline instead of a
space; this reader's counts are computed from prose LENGTH and are therefore identical on both arms
by construction. That is the point — the seam changes no other byte — but it means this tool is the
wrong instrument for reading the arm. Use it to size the problem, not to score the fix.

**It reads `fed_slice`, so it is blind wherever that field is.** 473 records carry `lead_section`;
records predating S101 do not, and the town rung never sets it. Rows without both fields are skipped
silently rather than counted as single-section — a slice this tool cannot parse is not a slice that
did not cross.

## S132 — the web game's three tools, and what each is wrong about

### `tools/run_ios_arm.sh generate <arm> <outdir>` — whole games over the CAPTURE, every clue

Drives `GameSession.generateCapturedLadders`: the captured anchors in captured order, the fetch frozen
as `-replay` freezes it, and the clue prefetch JOINED before play so a bullseye cannot cut the last
TOWN slice (5 of 10 won S128 games lost one). Android has the same mode as a menu button.
- **The default device moved at S132** to the iOS 27.1 "iPhone Duo" (`7B4CC044-…`). The S111 device
  is iOS 26.5 and fails every call since the host's macOS 27.2 update — see the Apple verdict.
- **The frozen fetch is the opener's `ItineraryContext` only.** The answer's geocode and the
  country/region articles are fetched live per arm — long-TTL, so near-equal, never guaranteed.
- **`wait_ms` from this mode is not a latency figure** — the first clue waits on the whole ladder.
- **A single Apple generation can stall ~900 s** (S132: Angkor's opener 905,084 ms and a TOWN clue
  900,814 ms in one game; every other call 1–8 s; cause unread). `wait_for_batch`'s 30-min window
  clears it; a 15-game run can take an hour rather than fifteen minutes.

### `tools/export_web_game.py` — one record → the public game's `games/NNN.json`

An ALLOWLIST. Copies the mask (`masked_text`, `masked_opener_text`) and the win discs
(`named_landmarks`) from the record and never recomputes them; fetches the answer's own boundary from
Nominatim (bench zooms 3/5, simplified at a fixed 0.01° error bound (S142), the country checked against the rung's
`match_key`) and copies Commons images in under hash names with `extmetadata` credits.
- **Refuses a pre-S132 record** (no mask on unserved clues, no `named_landmarks`) unless
  `--legacy-ok`, which is for a development fixture and prints what it dropped.
- **Refuses a loop-trimmed opener** — which copy the app shows over a trim is unconfirmed.
- **Shows the opener at its STRICTEST mask throughout**; the app uncovers rung by rung. That only ever
  covers what the player was already told.
- **A clue's win discs are matched on its own text**, not the concatenated timeline the game uses —
  different only for a name spanning two bubbles.
- **The display name is formatted here** (S142, §3e): `London/Covent Garden` → `London`, unless the
  parent IS an upper rung's name (`Singapore/East Coast` → `East Coast, Singapore`); a trailing
  `(Ontario)` dropped. The TOWN rung's `name` is the same string. The app's reveal prints the raw title,
  and so does `sources` (attribution), **which therefore names the district**.
- **Holds a game whose answer falls outside its own simplified polygon** (`contains`, even–odd like
  `Boundary.kt`; read both ways at S142). It prints each polygon's tolerance, parts kept and size.
- **`covered` is `image_blur_url` presence.** Right for flags and item photos today; an image channel
  that ships unblurred would need its own rule.

### `tools/blind_read.py <out.md> name=<export-root> …` — the G2 read

Reads EXPORTS (what a player sees), grouped by draw position and shuffled within each place, writer
hidden, **nothing truncated** — `blind-shuffle.py`'s 400-word cut would hide a runaway. The place is
named in each heading because *broken* cannot be judged without it.
- **Images are a placeholder** (`[photo, covered]`); the read does not see the picture.
- **It cannot tell a missing arm from a rejected one** — a writer with no game at a place is listed as
  missing in the reveal key, nothing more.

## S133 — the strong arm's tools, and the emulator as a Bonsai bench

### `tools/generate_strong_arm.py <apple-arm-dir> <out-dir>` — the strong arm

One isolated `claude -p` per Apple prompt: Apple's own `system_instruction`/`user_message` for the
opener, `CLUE_SYSTEM_V1` (read out of `BonsaiPrompts.kt`, not retyped) + `fed_slice` for each clue.
`--tools ""`, `--strict-mcp-config`, `--setting-sources ""`, `--no-session-persistence`, run from a temp
dir. Every call's prompt, response and usage goes to `calls.jsonl`.
- **It copies the clue slices it is given — and those were dealt against APPLE's opener.** Run
  `TownRedealRead` + `redeal_strong_arm.py` after it, every time (S133: 11 repeated clues before).
- **It retries a FAILED call, never a text**, and writes `named_landmarks: null` everywhere — the
  win discs come from `WinDiscsRead`, never from Python.
- **It clears Apple's auto-play from the copied record** (guesses, outcome, verdicts); the strong record
  has no play of its own, so nothing reads it as a played game.

### `tools/redeal_strong_arm.py <strong-dir>` — apply the re-deal

Swaps each pre-generated TOWN row's slice for `town-redeal.json`'s in DEAL ORDER and regenerates only
the rows whose slice changed **position or content** (S133: 31 changed + 2 moved = 33). **Drops the
INLINE town rows** — they exist only because Apple's gate dropped a clue mid-play.

### The three host reads — `./gradlew :shared:testAndroidHostTest --tests '<Read>' -D<prop>=<dir> --rerun`

Each runs the REAL Kotlin and writes a JSON beside the records; a Python step merges it. Not assertions
— they print and skip without their property (forwarded in `shared/build.gradle.kts`).
- **`WinDiscsRead`** (`-DwendWinDiscs`) — `landmarksNamedIn` over `picked_items`, plus each clue's
  `clue_overlap` (fed items the record's opener names). **On an Apple arm it is the validation**: 72/72
  recorded lists, 35 non-empty; overlap 0 by construction.
- **`TownRedealRead`** (`-DwendRedeal`, `-DwendRedealContext=<itinerary-context.json>`) —
  `dealTownCluePools` with `alreadyNamed = opener`, rendered by `clueUserMessageFor`. **On Apple: 45/45
  pre-generated slices byte-exact.** Pre-generation path only; it does not model the inline degrade.
- **`EmphasisStripRead`** (`-DwendStripRead`) — `stripMarkdownEmphasis`; lists only texts it CHANGES.
  It removes asterisks, **not a heading line** — `**Monday**` becomes a bare `Monday`.
- **`MaskWordsCorpusRead`** (`-DwendMaskWords=1`, S154) — the word mask (`answerWordsHiddenAt` → `maskForbidden`) over every
  Apple mask-arm record's `masked_*` text, one line per covered (anchor, word), for a human to judge both directions. It
  reads the walk of `docs/test-results`, not a directory. **Wrong about:** a label that yields NO tokens prints zero hits,
  the same as *nothing to cover* (S154's Xi'an); and the answer as a SUFFIX (*Buenaventura*) or as fused parts
  (*Gyenes* + *Diás*) is invisible to both the rule and the read.
- **`StopCapCorpusRead`** (`-DwendStopCap=<out.json>`, S157) — the real `capStopDescription` over every RAW description the
  records kept (`opener_cell.menu`, `picked_items`, `near_pins`, `reserved_pins`), one row per distinct description with every
  (dir, anchor) it fed. Run it before and after a cap change and diff the two files. **Wrong about:** EAT/DRINK rows are listed but
  use the flat 160 cut; a description only reaches the cap past 500 chars, so 10,803 of 13,580 rows can never move.
- **`UpperSplitCorpusRead`** (`-DwendUpperSplit=<out.json>`, S157) — the upper-rung splitters over TODAY's article for every unit
  the corpus served: every (section, window) slice, each recorded town's whole-rung slice, the window-start disagreements and
  the word-cut (F2) fragments. **The network:** ~270 Wikivoyage requests at 1/s on first run, cached as `upper-wikitext/` beside the
  output, so a second run is offline. **Wrong about:** titles come from `rungTitleCandidates` without the IsPartOf walk or search
  (7 of 150 units miss: Russian oblasts, `Córdoba`, `Paraná, Brazil`); the text is today's, not the recorded game's; the forbidden
  set is the unit and country names only (no typed terms), so a whole-rung slice is close to, not byte-exact with, the shipped one;
  the window-start line reports where the OLD bare regex disagrees, which the current code cannot.
- **`--rerun` is needed** to run one again over the same directory; a test result is otherwise cached.

### The emulator as a Bonsai bench (`Wend_Bonsai`, Play Store image)

- **CPU only** — the reported backend is `CPU`, and no timing taken on it is Bonsai's (S109/S110).
- **`monkey -c LAUNCHER` starts the S73 SPIKE**, which autoruns a 10-place benchmark: the app has two
  launchers. `adb shell am start -n uk.co.zlurgg/.game.WendActivity`.
- **NEVER make `game-sessions/` from the shell.** A shell-made directory is `shell`-owned and the app
  cannot enter it; `chmod 777` lets it in **and clears setgid**, after which records are written `660`
  in the app's private group and `pull_records.sh` is denied. No `adb root` on a Play image, and `run-as`
  is blocked by FUSE. **Launch the app first** so it makes the directory, then push. (`SessionRecorder`
  now makes its own files readable and sweeps at start-up, so a locked batch is released by one launch
  of the current build — reinstall, never uninstall, which deletes `Android/data`.)
- The first boot can hang with QEMU "hanging thread" errors; `-no-snapshot-load` booted it.

### Xcode 27 has no Simulator.app

The simulator window is **`/Applications/Xcode.app/Contents/Applications/DeviceHub.app`**; `open -a
Simulator` fails. `xcrun simctl boot` is unchanged.

## S134 — two caveats

### `tools/blind_read.py` has no notes option
Input notes for the reader are prepended to the output by hand after it runs. **Word them so they name
no letter**, and know that the mask unblinds partly on its own: a version showing `███` is an arm that
had the mask.

### zsh does not word-split an unquoted variable
`L="a b c"; for f in $L` runs **once**, with `"a b c"` as one word — bash splits, zsh does not. S134's
memory move hit it: `cp`/`rm` failed on *File name too long* and nothing was lost only because the
chain stopped. Use an array (`L=(a b c)`) or do file moves in Python with a compare before each delete.


## S137 — the host generator's tools, and what each is wrong about

### `tools/fm-writer/` — Apple's model as a JSONL process
- **Answers:** `(system, user, seed, max_tokens, sampling) → text` on the host, call-for-call
  `AppleNarrator.generate`. Byte-exact with the iOS 27.1 sim on a recorded seed (S137 F5).
- **Wrong about:** it builds against the macOS SDK, which deprecates `GenerationOptions.init(sampling:)`
  and `GenerationError` — kept deliberately to match iOS; move both together, by differential. **A macOS
  update is a model change (S132)** — `--info` prints the build; record it. The binary is not committed:
  `swiftc -O -parse-as-library`. The caller owns every number; the CLI sets none.
- **S169 — an optional `schema` makes it a plan call** (`ids` + three guide strings; `StopId` `anyOf`, `stops` ×3, `turn {stop, fact}`).
  **Wrong about:** Apple's `jsonString` is NOT byte-stable across replays (key order moves; `orderedKeys` flips even between stream
  snapshots), so `text` is sorted-key JSON and `jsonString` is only recorded (`json_string`). `LanguageModelError` (macOS 27) is mapped
  beside `GenerationError`. `AppleNarrator` has no schema path yet, so host↔sim agreement on a plan call is unchecked.
- **S178 — an optional `planner` makes it the agentic probe's pass 1** (branch `agentic-day`): tools, cap, `DayOut` (3 stops) as sorted-key
  JSON, every call verbatim in `planner.calls`. `"tools": "web"` = `web_search` (Tavily, needs `TAVILY_API_KEY` in the env) · `fetch` ·
  `where` · `weather`; `"wiki"` = the S177 set. `replay` answers from a record; `--reader page.html` prints what `fetch` would hand over.
  **Wrong about:** the order of calls inside a parallel round is NOT stable, only the set; replay keys on (name, arguments), and the
  recorded answer wins over the cap or a frozen replay drifts. **`transcript_tokens` after a failure is not the transcript** (307 on a
  5-call refusal), so read it on successes only. `GenerativeError` is matched by its runtime type NAME (not public API). `arguments`
  JSON escapes `/` (`https:\/\/…`), cosmetic and consistent. **The reader is a heuristic** (`<article>`/`<main>`, headings, lines ≥ 30
  chars): a list of short names outside a heading is dropped, and some sites refuse one client and serve another (Britannica: curl 403,
  URLSession 200). **The key is only in an interactive profile:** this harness's shell needs `source ~/.zshrc` before a web run, or every
  game ends `HARNESS FAULT — TAVILY_API_KEY not set` (by design: never text to the model).
- **S186 — a `harness` request makes ONE recorded fetch and no generation** (the MapKit arm): `mapkit_reverse`, `mapkit_search` (region-bounded),
  `wiki_search` (search results with coordinates + intro), `web_search` (Tavily); the answer is a call record like a planner tool call. Pass 1
  takes `"tools": "none"`. **Wrong about:** MapKit throttles per EXECUTABLE (~50/min, S185), and only `placemarkNotFound` is "no results":
  any other MapKit error is a HARNESS FAULT, so an offline host stops the batch rather than planning from an empty list. A binary older than
  S186 answers a harness line as a bad writer request; the generator reads that as a fault. Coordinates in `arguments` print at full double
  precision (`48.853000000000002`), cosmetic. **Web snippets carry Markdown marks, hashtags, site chrome and addresses**: the Kotlin side
  strips marks and hashtags only, so chrome and addresses still reach the feed (S186 carried).

### `wend-gen` (`generator/`) — the host generator, Apple writing (S139)
- **Answers:** a batch of whole games from the real `buildGameSession` wiring on the `DEFAULT` arm.
  `./gradlew :generator:installDist`, then `generator/build/install/wend-gen/bin/wend-gen --writer apple
  --fm-writer <binary> --n 15 --out <dir> [--anchors <ab-anchors.json>]`, run from inside the checkout
  (`git_commit` comes from `HEAD`). Exit 0 only when the draw was random (no curated fallback) and every
  captured anchor has a record with at least one clue; 1 prints `NOT DRAWN:`, `MISSING:` or `NO CLUES:` and
  keeps what was written; 2 is a refusal.
- **Wrong about:** `git_commit` is the working directory's `HEAD` at run time: run from another repo it names
  that repo, a stale `installDist` names a commit it was not built from, and it says nothing about a dirty
  tree. A record with one clue passes, so a partly failed clue set is the review's to see. **An `--out` already holding
  `game-*.json` is refused on both paths**, so a re-run after a failure takes `--anchors` and a new `--out`.
  **The Mac sleeping pauses it silently** (S158: ~11 min mid-arm on battery, resumed cleanly). Run it under
  `caffeinate -is -w <runner pid>` with the lid open; a JVM thread's `elapsed` far below wall time is the tell. Per-arm cost on
  the S157 feed is **~27 min for 30 games**.

### `HeadlessGameRead` (jvmTest) — the fake-writer check, NOT the generator
- **Answers:** one game through the REAL `buildGameSession` wiring on the JVM with a fake writer.
  `-DwendHeadless=<dir>` (captures one anchor first if `ab-anchors.json` is absent).
- **Wrong about:** **`buildGameSession` defaults to `BASELINE`** — the driver passes `armRailsNamed(null)`;
  anything built from it must too. `FmWriterNarrator`'s opener cap is `String.length` (UTF-16), the app's is
  Swift `count` (graphemes) — a runaway cap, can differ by a token on emoji text. Skips silently ("skipped")
  without its flag, so the ungated jvmTest count is 780, not 779.

### `tools/check_web_bundle.py` — does the web bundle hold any of the method (S140)
- **Answers:** `tools/check_web_bundle.py web/build/dist/js/productionExecutable`, after
  `./gradlew :web:jsBrowserDistribution`. Probes regenerated from source (233 prompt segments, 31 rail and
  persona names); exit 0 needs zero hits, zero `@js-joda`, zero `io.ktor`, no `.map` file and all 21 controls
  (the band names, every `@JsExport`). Read both ways at S140: a planted prompt, `\u`-escaped prompt, persona,
  `@js-joda` and `.map` each fail it, and so does a dist missing the controls.
- **Wrong about:** a prompt built from segments under 24 characters, a string the bundler encodes in a way
  `normalise` does not undo, and sensitive prose outside `BonsaiPrompts.kt` and `Prompts.kt`.
- **Also wrong about (S141):** its Kotlin literal reader does not follow a string nested inside `${…}`, and
  dies on one with a `ValueError` rather than reading it. Write the line without the nesting (as
  `buildPinRefusalMessage` does) rather than loosening the reader. The control count is 46 since S141.
- **Also, the task:** `jsBrowserProductionWebpack` writes `build/kotlin-webpack/`, not `dist/`, and the check
  then reads zero files and correctly reports a broken instrument. Build with `jsBrowserDistribution`.

- **Also (S143):** the bare `Pip` probe reads `web.js` only, because the page's own `index.html`/`game.js` name
  the character; the persona display names still read every file, and a dist with no `web.js` is a broken
  instrument. Since the page landed, it scans the page's JS too, so its copy is checked against the prompts. Controls: 47.

### `tools/drive_page.mjs` — play the page in a phone-sized browser and look (S143)
- **Answers:** headless Chrome over CDP at 390×844 (DPR 2, `mobile: true`), a JSON list of steps (navigate, tap a
  pin at a lat/lng, tap a button, scroll, screenshot, evaluate). It prints the console, exceptions, failed requests
  and taps on a disabled button. At S143 it found three layout defects behind a green build. Serve
  `web/build/dist/js/productionExecutable` plus an export's `games/` with `python3 -m http.server 8743`.
- **Wrong about:**
  - **It is Chrome's mobile emulation, not a phone:** no Safari, no real touch, no iOS safe areas.
  - **The viewport is 390×844 unless `WEND_VIEWPORT=WxH` is set** (S161). At 720 px or wider the page lays out the desktop sheet
    beside the map and the driver turns `mobile` off; S161's first desktop run is the only one, so the wide layout is barely looked at.
  - **A pin step moves the camera with `wendMap.easeTo`** (the page exposes the map for this) before its real
    tap. So it never tests the player panning there, and the target lands 260 px above centre to clear the sheet.
  - **Within one step, `sel`/`pin` run before `button`.** The S143 first draft had it the other way round, and every
    guess landed one step late.
  - **`net::ERR_ABORTED` lines are tile requests MapLibre cancelled on a camera move,** not failures.
  - **WebGL is SwiftShader,** so it says nothing about render speed.
  - **The theme is the HOST's unless `WEND_SCHEME=dark|light` is set** (S143b): headless Chrome inherits the Mac's
    appearance, so on a Mac in Dark an unset "light" run screenshots the dark theme.
  - **The page opens on a launch card** (S143b): a map `pin` or a sheet `button` step before `{"button": "start"}`
    taps the overlay, not the target.
  - **It logs requests to `WEND_WATCH`'s hosts with their status** (a regex, default `firestore.googleapis.com`;
    S144). That is how an opt-out is READ: no `[request]` line means nothing was sent. **Each run is a fresh profile**
    (`<outdir>/profile`), so storage starts empty. A test of a remembered choice needs the reload inside one run.
  - **With the box ticked it writes REAL rows** to the live project. Mark them, or note them for deletion.

### `web/firebase/check_rules.mjs` — the record's rules, read off the wire (S144)
- **Answers:** sends the page's exact calls (a `:commit` create with `currentDocument.exists=false` and an `at`
  server-time transform, a `get`, a `count()` aggregation, and the bad shapes) and checks each status: 200 or 403.
  It covers both directions, so a deny-all and an allow-all each fail it. Run it on the emulator with `firebase
  emulators:exec --only firestore "node check_rules.mjs"` from `web/firebase/`. Run it live with
  `WEND_FS_BASE=https://firestore.googleapis.com WEND_FS_KEY=<web key>`.
- **Wrong about:**
  - **Node is not a browser:** it never sends a CORS preflight, so a 17/17 says nothing about the page's origin. The
    browser round trip (`drive_page.mjs`) is what answered CORS.
  - **A deploy takes ~1 minute to propagate.** Inside that window every case reads 403, including `allow get: if true`.
  - **Live, it leaves rows behind** (a game and a note, `ver` `check-rules`) that only the console or an admin can delete.
  - **The emulator writes `firestore-debug.log`** into `web/firebase/` (gitignored since S144).

### `tools/make_polygon_fixtures.py` — what the page's polygon test is checked against (S141)
- **Answers:** run with a Python that has `shapely`; writes `game-rules/…/PolygonFixtures.kt`. Each boundary is
  fetched the way `export_web_game.py::polygon_for` fetches it and passed through its own `simplify_geojson` at its bound, so
  the test reads what ships; `inside` is shapely's answer, not Kotlin's. Raw responses cached in
  `~/.cache/wend-polygon-fixtures`, so a re-run makes no requests. Read both ways at S141: removing the hole
  test, the ring unwrap, or the win-first guard each turns `BoundaryTest` red.
- **Wrong about:** anything across the ±180 seam. shapely is planar, so the script refuses a ring that jumps
  it and keeps the edge pins off the seam; Fiji's longest edge IS the seam, and shapely called −180.001 outside.
  The Kotlin's seam handling is covered only by the hand-written cases in `BoundaryTest`.

### `tools/probe_win_area.py` — can the win disc miss a player who read the place right? (S142, §3f)
- **Answers:** for `City/District` labels, the parent article's coordinate against the district's, as a
  multiple of the bullseye; for every label without `/`, Wikidata P2046 area against the disc's area. Read-only,
  50 titles a call, 1.1 s apart. Prints and decides nothing.
- **Wrong about:** area is an upper bound, not a miss count: it cannot see where the article's point sits
  inside the place, and it ranks administrative areas nobody pictures (a Chinese prefecture-level city) beside
  national parks. A pre-S96 record has no `country_area_km2` and gets the widest disc, flagged `*`, which
  understates its ratio. Landmark discs are ignored.

### `tools/story_rows.py` — the opener's stack shape and stock close, per arm (S149)
- **Answers:** heading lines, inline `Name —`, name-led paragraphs (opens on a FED name: the user message's
  bullets, near-pins included), at-led (`At <fed name>,`, reported beside name-led), paragraphs per opener,
  `named` median, and the S149 tic rows — end frame and *home* in the last two sentences, *"did not eat"*,
  *"listed"*, °C. `--show` prints the marks per anchor. Reads the picked attempt's RAW text, so a masked
  heading is visible.
- **Wrong about:** **a rewrite, not S148's script** — S148's recorded counts do not all reproduce (pass-2 control
  6 + 9 / 27/34 here vs 3 + 6 / 20/34 recorded; this one was checked by hand). Name-led misses a name after an
  article (*"The Treasury held…"*) or not at the start; heading needs a short capitalised line with prose below.
  **The end-frame regex is broad and was written after the read** that found the tic. Repeat-of-STOP (Vancouver
  visiting one garden 3×) is invisible to it and to `compare_arms`' sentence repeat. It cannot see story (S117).
- **S153 — the `bearing` row** (movement verb + lowercase compass word; S152's regex was never saved). It reproduces 7
  of S152's 10 published counts and every miss ran LOW, so **S152's bearing numbers are not on this scale** (`-noroute`
  confirm is 5 → 3 here, not 5 → 1). **Wrong about:** a direction after a verb it does not list (*"crossed east"*), and it
  counts a bearing the feed DID give, so read the hits before calling one invented.
- **S173 — the °C row widened** to digits + `°C`/`°F` and a spelled-out number + `degree(s)` (*"one degree"*, *"minus four degrees"*).
  Validated both ways over 1,526 openers: +8 found, 0 lost; S171's reach reads 3/30 as by eye. **Wrong about:** *"the weather felt like
  zero"* (1 opener) and any figure with no `degree`; hyphenated *360-degree* and a street's `1°` stay out on purpose.
- **S176 — blind to an `I`-led stack.** One sentence per stop, each line opening on *"I walked / I moved / I stopped"*, reads heading 0 and name-led 0
  (it keys on a FED name at the start): `-nolast`'s ~9 stacked openers of 12 scored clean. Read stacks by eye; `paras/opener` rising (1.3 → 1.7) was the only hint.

### `tools/shown_paragraphs.mjs <batch dir> …` — bubbles per opener, by the page's own rule (S162)
- **Answers:** per batch, the histogram of bubbles each opener SHOWS (calls the built bundle's `wendMessageParagraphs`, never a port),
  the modal count's share, and the model's own `\n\n` blocks beside it. `WEND_BUNDLE` points it at another bundle.
- **Wrong about:** it reads `web/build`, so a stale build reports the OLD rule; rebuild first. It counts bubbles, not words.

### `tools/play_fix_rows.py <control> <arm> … [--show]` — recited temperature, stock close, invented bearing (S162)
- **Answers:** per arm, openers with a temperature figure (`copied` = the feed's `feels like`/`high/low` form), a stock close in the
  LAST sentence, a bearing after a movement verb or in `from the <bearing>`, plus `named`/leaks/words/runaways/`ends_clean`, and
  paired flips against the control. `--show` prints every hit. Validated both ways on S162's control/no-count and planted names.
- **Wrong about:** **bearing counts a FED direction as invented** (Lovina's *"east of Singaraja"*, Praia's *"south of Santiago"*
  at S162): read `--show` against `user_message` before calling one invented. **Close** keys on frames (the day ended/done, end of
  the day, *I finished*, turned back, lowercase `home`); a flat ending phrased otherwise is missed, and *"I finished at X"* counts on
  purpose. **Temperature** counts any `N°`/`N degrees`. The close row's between-arm spread was 9–16 of 30 at S162, so a ±5 move is noise.

### `tools/route_rows.py <control> <arm> … [--show] [--far-km 5]` — where the opener's stops sit, and what a plan cost (S163)
- **Answers:** per arm, `far` (openers naming a fed item > `--far-km` from the anchor: listings by haversine on their lat/lng, pins by
  their recorded `km`), the median furthest named stop, pins named / fed, named items from feed slots 1–3, `named` median, and three
  text rows: future/intent `tense`, `timetable` openers (First/Next/Finally/After that — NOT "Then"), `recite` (the distance arm's tag
  words). Paired far flips by `anchor_label`; two different draws print *NO PAIRED ANCHORS*. Validated both ways (S163 pre-registration).
- **Wrong about:** naming is a literal, word-bounded FLOOR (*"the monument on Breed's Hill"* counts nothing; nested names are de-duped
  by span). **Distance is from the ANCHOR, not between stops**, and district anchors sit off their menu (San Francisco/Golden Gate's
  menu median 4.4 km), so `far` there can be the anchor's offset. Untagged items (no coordinates, 13%) can never be far. A missing WDQS
  `dist` is stored as pin `km` 0.0 and reads close. `tense` cannot tell a past intention from a plan on the page, and *close by* is
  ordinary English: read every hit with `--show`. ~~Feed order assumes `PinPlacement.FIRST`.~~ **S170: slots come from the recorded
  `user_message`** (`fed_order`; a bullet is the item's when it is the name, or the name + ` (` / ` —`), falling back to the S88 lists for
  anything with no bullet — a line that does not start with its name sorts last. Validated: 406/406 S163–S169 records unchanged, 16/16
  feed-order records banded. **The stub-feed method also diffs an arm's FEED** (S170): run both arms on one `ab-anchors.json`, compare
  candidate bullets minus the weather lines; feeds hours apart are no control — the WDQS pin set itself drifts (Munich: 3 pins, then 0).

- **S164 — the reserve is matched too** (`rsv named`): a reserved pin the opener names anyway (article or recall) counts in `far` but
  not in `top3`/`named`. Before the fix, an arm moving far pins to the reserve read `far` 13 → 8 (5 flips, an adopt bar) on IDENTICAL text.
  Validated both ways: S163 unchanged, a synthetic reach arm 13 → 13.

### `tools/clue_far_pins.py <dir> … [--far-km 6] [--show]` — where the far pins go: opener, clues, or nowhere (S164)
- **Answers:** per arm, far pins (`km` > 6) in the pin set and how many the opener was fed, pinless openers, far pins fed to clues by rung
  (distinct per game), served and leaked; `--show` lists every served far-pin clue. Reproduces S163 (17 / 22 fed to TOWN). On the reach arm
  *opener fed* must read 0: a wiring check.
- **Wrong about:** a pin is matched in `fed_items` by exact label; **fed is not used** (a clue fed a far pin often writes about a listing);
  wrong place and recitation are the read's. Missing WDQS distance = 0.0 km reads near.

### `tools/post_batch_check.py` — every counter, per game, after a batch (S154)
- **Answers:** per game, the picked opener's `words`/`ends_clean`/`looping`/`leaked`/`named` (from `pick_key`), the
  town's name readable on any rendered surface (opener and every clue row, served or not; `read_mask` +
  `count_mask_misses.variants_in`), the stack and tic rows (`story_rows`, `bearing` included), **recitation** (six-word
  spans of the opener found verbatim in the user message, flagged ≥10), **thin** (≤85 words, or a bare stop: a line or
  sentence that is a fed name plus ≤3 words) and the guardrail frame. **`FAIL`** only for an answer word in the opener or a clue
  row, served or not (`web-game-and-site` §4.1 rule 1: the export serves both); everything else is a flag. Writes `check.json` unless `--no-write`. Validated on S150 (day 1 fails, the
  four games clean on every counter were all user passes, thin = the three user-read lists + an 85-word in-between) and on
  S153 (`-trim2`'s three-bare-names Canberra; bearing 12 → 7 reproduced).
- **Wrong about:** **recitation is a rewrite** of S153's lost scratch counter: St. Marys reads 36 where S153 quoted a max of
  29, so S153's recitation numbers are not on this scale. A bare stop is only *short*; whether Pip DID anything at a stop
  is the human read's. The answer-word row is the town's name only (no region, country, demonym), and it scans the
  RECORDED mask, so it reads the arm the batch ran, not the one you are thinking of. It cannot see a broken game (S117).
- **`looping` misses real loops** (S167/S171): it read 0 on Baltimore's 312-word circuit of Fort McHenry ×4, St Davids' bookshop ×4
  and Montevideo's cathedral ×3. A repeat of a STOP in new words is invisible to it; read for loops by eye.
- **S156 — the clue rows**, per text clue, each imported from its owner: **unit named** (`read_ladder.leak_hit` over
  `masked_text` for REGION/COUNTRY names still secret at the clue's rung; flag), **recited** (`read_ladder.longest_shared_run`
  ≥6, carried.md's definition; reported only), **slice cut** (a fed line ending `U.`/`St.`/…; flagged only when the clue
  **copied** the fragment) plus `opener_feed_cuts`, **thin** (`read_thin_clues.THIN_WORDS`; reported only), guardrail
  tagged by surface. Validated both ways: fixtures for rung scoping, the six S154 cuts and the S123 refusal strings
  (curly apostrophes included); corpus 0 for unit named and guardrail is the app's rails holding (raw text 0 too, and the
  app's own broader verdict frames find 0 of 2,273 clues). Upper-rung recitation reads 12/22 on S154, on carried.md's 55–60%.
- **Wrong about (clue rows):** an abbreviated or demonym unit (`U.S.`, *Missourian*) and a single word of a multi-word
  unit (*Korea*; 13 of 923, 10 are NSW's `South`/`Wales`). Slice-cut false positives: *World War I.* and a line-closing
  `D.C.`. A copied cut followed by a new sentence (*"architect J. It stands"*) reads as completed. A bad upper-rung window
  START (`RUNG_SENTENCE_BOUNDARY`, still unguarded) is invisible: the row reads line ends. Mask-arm rows with no
  `masked_text` (S122–S132) scan the raw text. The guardrail row has no clue/opener positive anywhere (S123's were verdicts).
  Unit named can only fire if the app's clue leak rail regresses: it duplicates that rail, by design.

### `tools/test_totals.py` — the suite totals, summed from the XML
- **Answers:** run and failed per suite, and the headline sum (`androidApp` + the set union of `shared` and
  `game-rules` Android-host; Native and JVM are unions too), from `*/build/test-results/`. Warns if a case name
  is in both modules. Quote this rather than adding by hand.
- **Wrong about:** a report's currency: the XML outlives the run, so read the date beside each suite. A new
  module's suite prints in the table but joins no named total until it is added to the script.

### `.claude/hooks/` — the commit gate and the command guard
- **Answers:** `tests_fresh.py` blocks a `git commit` with changed Kotlin when the newest report predates an
  edit or any report holds a failure. `guard_commands.py` blocks `rm` on `game-sessions`.
- **Wrong about:** whether every suite ran: one fresh target satisfies the gate. Deleted Kotlin and Swift are
  outside it. A comment-only edit leaves Gradle up to date, so the gate blocks until `--rerun`. The guard is a
  regex for accidents, not a boundary: a variable holding the path passes it, and it scans the whole command
  text, so a commit message naming both words on one line is refused.

### `tools/day_beats.py` — how it went, reactions, mood and stock, per opener sentence (S165)
- **Answers:** `tools/day_beats.py DIR [DIR ...] [--show]` reads the picked opener of each `game-*.json`, splits it into sentences and
  labels `went` (an event: wait, closure, change of plan, detour), `reaction` (to something specific), `why` (a reaction with a
  reason), `mood` (a feeling with no object) and `stock` (*"drawn by"*, *"pulled me in"*, *"I stayed because"*, *"the weight of the
  day"*, *"that was enough"*). `--validate` runs the 37 planted sentences, 15 of them taken from the corpus.
- **Wrong about:** **`went` is a FLOOR at ~1/4 recall.** Against a blind full read of S163 + S164 it caught 2 of 9 clear events, so it
  never carries a primary row; the read does. It cannot tell fed from invented, nor content from register: *"I was glad"* counts as a
  reaction either way, and S165's register row was the reader's. Its tic exclusions (objects *"waiting"*, *"the day folded shut"*,
  *crowd* as scenery, *late* as an era) were cut on the corpus, so a new tic will read as `went` until someone looks at `--show`.

### `tools/plan_probe.py` — call 1 of the plan arm, built from a record (S169)
- **Answers:** `determinism --fm-writer BIN --out F RECORD…` (each request ×3) and `position --fm-writer BIN --out F DIR` (per record:
  feed order, feed order seed+1, and a within-block seeded derangement, permutation recorded). Candidates are the record's own
  `user_message` bullets from the two candidate blocks, ids numbered by the SHOWN slot; `candidates RECORD` prints the parse.
- **Wrong about:** the prompt is the probe's, not an arm's — a wording change re-rolls the draw. It refuses a record whose arm is not
  seeded top-k at 0.5. **Fresh feeds with no prose:** `wend-gen` with a stub writer (a script that answers `--info` with
  `AVAILABLE — STUB …` and returns a constant text) fetches real feeds; the stub's name lands in every record's `backend`, and those
  records' openers and clues are constants — feeds only, never a batch to read.

### `tools/plan_rows.py FILE [--show] [--position] [--leg-km 6]` — the plan call's rows (S169)
- **Answers:** `valid` / out-of-list ids, `dup`, `turn_off_plan`, legs (haversine on listings' lat/lng), `reachable` / `far_leg` /
  `unknown` with the raw max leg, the fact's grounding (`verbatim` word-bounded / `overlap` ≥ 60% content words / `elsewhere` / `unfed`),
  leg coverage, and with `--position` the item-vs-slot overlaps, the re-seed band, chance, and the slot histogram. Validated both ways on
  S167 known answers and synthetic item/slot picks (S169); the validation found an unbounded-substring `verbatim`, fixed.
- **Wrong about:** **near-pins carry no lat/lng**, so a pin-touching leg is a triangle BOUND and straddling 6 km reads `unknown`.
  **The fact row counts recitation as grounding** — S169's facts were median 27.5-word copied descriptions and read 11/12 grounded.
  A paraphrase in new words (*"Boomi had no fuel"*) reads `unfed`. The position `P` statistic matches the ordered run's slots, so a
  top-of-list habit scores 0 when the ordered run reached down — read the slot histogram beside it.

### `tools/draw_land_pins.py --n N --land <ne_50m_land.geojson> --out F [--seed S]` — random pins on land (S181)
- **Answers:** drawn points, never picked: uniform on the sphere, an **offline Natural Earth 1:50m mask first** (no request; ~80% water), then the
  game's answer geocode mirrored (Nominatim zoom 5, re-ask at 8; resolved = label or country code), 1.1 s between calls. Writes the pins and a
  `.draw.json` beside them (seed, counts of water / unresolved / kept, rejected points). The mask file is downloaded, not committed.
- **Wrong about:** the **population band reads Nominatim's ADMIN keys, not settlement size**: *"city"* = a Saudi governorate, *"town"* = a Chinese
  township, **2 of 4 wrong by eye** (S181). The mask is coarse at coasts and counts lakes and Antarctica as land (Antarctica then fails the
  geocode). A 429/5xx raises and loses the partial draw.

### `wend-gen plan-spike --fm-writer BIN --points F --out F.jsonl` — the agentic planner (pass 1) alone, no writer (S181)
- **Answers:** for each point × seeds {778422, 143342} × {three, open}: the request `planTheDay` builds (the game's geocodes, `where()` at
  `PLANNER_WHERE_ZOOM`, forecast in words, place-local date, `agentic-day` decoder) and the full `AgenticRecord`. Reader:
  `docs/test-results/session-181/spike-a/read_spike.py` (stop counts, credits, calls, tokens, the `where()` count).
- **Wrong about:** the seeds are fixed (S178's), not the arm's `stableSeedFor`. It calls the geocoder directly, so a Nominatim error ends the run
  where the game would plan with a null `where()`. **Build `fm-writer` from the same commit**: a stale binary ignores `stops`, and since S181 that
  is a HARNESS FAULT via the schema echo.
- **S183 flags:** `--prompts three` (default `three,open`); `--research` runs the `agentic-day-research` arm's research pass after each plan
  through the game's own `researchPlannedStops`, sessions in `record.research`; it needs `--credit-ceiling`, which stops the run as a HARNESS FAULT.
  The ceiling is checked before each call, so the session that crosses it runs to its end: set it with headroom.

### `wend-gen stop-distance DIR...` — is the planned day physically plausible (S183)
- **Answers:** per agentic game: each planned stop through Nominatim's search (*"{stop}, {where}"*, then the name alone inside ±0.5° of
  the pin), km from the pin and each leg between matched stops; writes `stop-distances.json` beside the records. A row, never a gate.
- **Wrong about:** a hit counts only when its own name matches the stop's (one inside the other, folded), so a generic or invented
  name is *mismatched*, not resolved (the look: *Port Angeles Cafe* → *Angeles Taproom*). Unresolved ≠ invented: OSM misses many
  businesses. A big area resolves to whatever shares its name. It checks the plan, not the opener: a beat the writer adds is not a stop.
  One request per stop or two, at 1.1 s: keep it to batches, never a sweep.
  **S184: the name match accepts a business named after a place** — *Provins* (85 km out) resolved to the Paris shop *À la ville de
  Provins*, 2.2 km. A far stop can read near; check a resolved town-named stop by eye.

### `wend-gen hit-count F.jsonl... [--calls]` — the §1h hit counter over records already written (S183)
- **Answers:** per plan and split by town given / no town: paid searches that fed a stop, and every lookup sent as fed / unused / empty /
  failed, plus capped. Recomputed with the game's `planHits` (so pre-S183 records count the same); research from each session's stored `hits`.
  `--calls` prints every lookup's class beside its output's first line, for a read on known answers.
- **Wrong about:** *fed* is the provenance rule: a stop's name appearing whole. A long descriptive stop (*X at Y*) never does, so the page
  that fed it reads unused (5 lookups on S181). A stop `where()` already named feeds nothing (9 of 97 on S181 fed only that way). *Fed*
  means the name appeared, not that the page's content reached the writer.
  **A replayed call carries no credits**, so a `--replay-plans` record has no paid searches and no `paid_hit_rate`: compare
  arms on `hit_rate`, or on the live records. A replay miss and a harness fault count as *failed*, inside `sent`. Pre-S183 research
  records carry no `hits`, so `hit-count` prints no research row for them.
  **S184: it reads `plan-spike` JSONL only** — a game record (`game-*.json`, pretty-printed) throws at line 1. Wrap each record's
  `opener_cell.agentic` as `{"record": …, "locality": …, "label": …}` per line; with no `locality` every plan lands in *no town*, so
  only the totals mean anything.

### `wend-gen vary-pins --n N --k K --seed S --out F` — an anchor list with K search centres per anchor (S188)
- **Answers:** N fresh anchors drawn by the game's own random picker (a curated fallback is a HARNESS FAULT), each written as K rows
  centred on distinct geotagged listings of its article (`pinCentresFor`), keyed `label#k`; prints each article's geotagged share and
  each centre's km from the answer. Fewer than K geotagged ⇒ K **fallback** rows at the answer, counted.
- **Wrong about:** no distance cap — a park or a city-county draws centres 14–30 km out (S188 step 0: El Malpais, Nonsan); read wrong town
  against the km. The draw is per anchor from `seed xor label.hashCode()`, so a re-run reproduces it only on the same code: S188's
  point-dedupe came after step 0's draw. Records share `anchor_label` three ways: any reader keys on `opener_cell.pin_centre.k` too.

### `wend-gen pin-probe --anchors F --out F` — step 0: what each pin-variety arm is fed, no model (S188)
- **Answers:** per anchor, main's menu fixed and centre-ordered (all lines and top 3), near-pins at the answer and each centre (15 km),
  the open arm's 5 km sights at both; mean pairwise Jaccard across centres and against the fixed list; dropped categories and failed
  fetches as `faults`.
- **Wrong about:** the near-pins are the **raw** ranked list (the game dedupes them against the menu and holds the head back for the
  clues), so their overlap is an upper bound on what the opener is fed. The open arm's food is not fetched; `-position` takes 2 sights
  with a food place and 3 without, so both are reported. The fixed arms are 1.0 by construction, not measured.

### `tools/mapkit-probe/` — what MapKit returns near a pin, and its throttle (S185)
- **Build:** `swiftc -O -parse-as-library tools/mapkit-probe/mkprobe.swift -o <out>/mkprobe` (likewise `burst`, `recover`). No bundle,
  entitlement or key. `mkprobe <label> <lat> <lng> [radius_m]` prints JSONL: reverse geocode, points of interest (filtered and all),
  `MKLocalSearch` "things to do" and "restaurant", walk/drive/transit ETAs between the first two hits, a transit route.
  `burst <anchors.tsv> <n>` fires n searches back to back; `recover` bursts to the throttle and times the recovery.
- **Wrong about:** km and direction are from the PIN, computed here (Haversine), not MapKit's; `MKLocalSearch` caps at 25 per query, in
  MapKit's relevance order. **The throttle is keyed on the executable:** after `burst` is throttled, `mkprobe` still runs clean, so a
  probe under one binary name says nothing about another's budget, and a back-to-back run of the same binary inherits the last one's
  refusals. About 50 calls a minute, rolling; undocumented by Apple, so re-measure on an OS update.

