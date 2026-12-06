# S99 kickoff — prune first, then the country clue. Paste this to start.

> **S98 built pre-generate/reserve/lock and it all passed; then the ten-game read said the interesting
> things.** Every pre-registered row held — the partition went 19 repeats → **0**, the clue's wait went
> 33 s → **0/25**, opener naming held at a median of 2 and the floor left no opener without a pin. The
> findings are elsewhere: **the rung where every guess is spent serves no clues**, **the clue recites
> its fed description**, **the opener has never been length-capped and leaks 4 times in 10**, and
> **every message is one bubble however long it runs**.
> Previous: [`session-98`](../../dev-logs/sessions/session-98-pregenerate-reserve-lock.md) ·
> read: [`session-98/README`](../../test-results/session-98/README.md).

---

## The order (user, S98 close)

**The prune first, then cheap-and-feel, then the content.** The prune leads because every session
after it pays for it, and because it is the one item that gets cheaper the earlier it happens. Then
three small items, none needing a model change; the country clue is the session's real work and sits
last so the read of it is not confounded by three simultaneous UI changes.

1. **Prune CLAUDE.md, the memory index and the `@`-imports** — measured below; it is a **structural**
   fix, not another editing pass.
2. **Split the bubbles** — pure `ChatThread`, no model, no prompt.
3. **Cap the opener's length** — one number and one decision about the ending.
4. **Gate the opener on leaks** — the shape already exists twice in the codebase.
5. **The country clue: a separate flow** (user) — feed the model country-level facts, ask for a few
   clues that do not name the country; separate prompt, separate response, pre-generated like the
   town's.

**S98b is folded in, and its target has moved** — see the last section. **The rest of S99's original
row (the `IsPartOf` walk, per-rung prose, the long-TTL cache) is deferred** unless the country clue
turns out to need it; it does not, for a first version, and that is the point of doing it this way.

---

## 1. The prune — and it has to be structural, because editing has failed three times

**Nobody has ever counted what a session actually loads.** CLAUDE.md has a stated ~40 KB budget and
gets audited against it; the two `@`-imported plan docs are **almost as large again** and have never
been in the number.

| auto-loaded every session | bytes | ≈ tokens |
|---|---|---|
| `CLAUDE.md` | **50,055** | ~12,500 |
| `docs/plans/bonsai-pipeline-rebase.md` (`@`) | **25,700** | ~6,400 |
| `docs/plans/test-2-ladder-build.md` (`@`) | **22,087** | ~5,500 |
| `MEMORY.md` (45 entries) | **10,559** | ~2,600 |
| **total** | **≈ 108 KB** | **≈ 27,000 tokens before a word of work** |

**Editing has not worked and will not.** S95 pruned 53 KB → 40; S97 was 47; S98 removed two
paragraph-sized blocks and still finished at **50**. The file grows because three of its sections are
*copies of files that already exist*, and a copy regrows every time its original does.

CLAUDE.md by section, largest first:

```
13,414  Earlier arcs            10,945  Next session brief       5,745  Parked / doc index
 5,441  Current state            3,619  The agreed road          2,541  Workflow
 2,458  (preamble)               2,454  Persona discipline       …
```

**The four cuts, each with the duplicate it removes:**

- **Earlier arcs → 13.4 KB.** Its rows have grown from one line to paragraphs, and
  `docs/dev-logs/wend-devlog.md` is *already described in this repo as "a thin index"* carrying
  exactly this content at greater length. **Cut each row to one sentence**, or move the table wholesale
  and keep five lines. This is the single biggest win and the least information lost, because nothing
  in it is unique.
- **The next-session brief → 10.9 KB.** CLAUDE.md's own workflow rule says *"the findings belong in
  the kickoff"* — and this brief is a précis of the file you are reading. **Keep the headline, the
  order, and the cross-session rules; delete the findings.**
- **Un-`@` `bonsai-pipeline-rebase.md` → 25.7 KB, the biggest single saving in the table.** The
  `@`-convention says un-`@` an arc's docs when the arc closes. Its beat-1 planning is done, its five
  open questions are resolved in-place, and its S76/S77/S78 outcome sections are each duplicated by a
  session file. `test-2-ladder-build.md` is the live spine and **stays `@`-loaded**.
- **`MEMORY.md`, 45 entries.** Audit for superseded ones rather than trimming prose — S98 alone
  refined `project-clue-newness-locked` (S57's dedup-by-output now partitions *within* a clue set) and
  the S98 read makes `feedback-answer-leak-definition` load-bearing in a new way (language vs demonym,
  §5 below). Memory bodies are recalled on demand and cost nothing; **only the index is always
  loaded**, so this is about the number of lines, not their length.

**The test that it worked** is not the byte count on the day — S95 hit 40 KB and it grew back. It is
whether **any section is still a copy of a file that exists**. If one is, it will regrow.

⇒ **A budget audited on one file is not a budget.** The `@`-imports were exempt by never being
counted, and they are 44% of the load.

---

## 2. Split the bubbles

**Measured on the S98 batch:** opener **median 176 words, max 304**; clue **median 67, max 104**. Each
renders as a single `BasicText` bubble however long it runs. Travemünde's clue already contains a hard
line break — it is two messages and we draw it as one:

> *"The Trave river flows from its source near Gießelrade… before joining the Elbe–Lübeck Canal in
> Lübeck, where it flows into the Baltic Sea.*  ⏎  *I saw a 60-minute sea and harbour cruise along the
> Trave…"*

**Split on blank line, then on single newline**, into consecutive bubbles in `ChatThread`. The opener
already comes out in paragraphs (3 in 9 of 10 games, 6 in the long one), so the structure is there and
we are throwing it away at render time.

**Not a prompt change and not a text change.** `stripMarkdownEmphasis` and `trimToLastSentence` stay
exactly as they are; this is the renderer deciding where a message ends, which is the one place it can
be done without touching a surface that has a measured baseline.

**Two things to decide while in there**, both copy-only and both from the read:

- **The reveal already has a clue behind it and does not say so.** `revealAndAdvance` resets the
  budget and `serveRungClueIfDue` runs immediately after, so *"That's three guesses gone, so I'll give
  you that one — I was in Senegal."* is followed by a clue bubble that reads as unrelated. Make it one
  beat: name the rung, then hand over the clue as part of the same concession.
- **"📍 Here?" fires on 22 of 67 guesses (32%)** — the no-label fallback, mostly open water. The copy
  says nothing. `lookupPoint` returns null for **both** *"resolved, no address"* and *"the lookup
  failed"*, so telling the player *"that's open sea"* needs `ReverseGeocoder` to distinguish them
  first. Small, and worth doing while the thread is open.

## 3. Cap the opener

**Nothing has ever capped it.** *"Three stops, two or three sentences each"* is prompt text; the only
hard limit in the code is `OPENER_MAX_TOKENS = 400`, and the viability gate is a **floor** (named fed
items ≥ 2), never a ceiling. Kurjenrahka ran **six stops over 304 words**, hit the cap and stopped
mid-sentence (*"I ordered coffee with a"*); `trimToLastSentence` repairs the display copy, so the
player sees a clean cut and **a day with no ending**.

This is the S94 truncation residual arriving in a read rather than a corpus scan, and S94's own
conclusion still stands: *the real fix is a shorter opener, i.e. a prompt lever.* **The prompt is
settled on naming and voice (S92) — it was never settled on length**, so this is not re-litigating
S92; it is an axis nobody has moved.

**Do the cheap half first and measure before touching the prompt.** Lowering `OPENER_MAX_TOKENS`
does not shorten the writing, it just moves where the truncation lands — so the first question is
whether the ~7% that run to the cap can be brought inside it by the *token budget* at all, or whether
they need the instruction changed. The honest experiment is the one arm at a time rule:

- **arm 1**, no prompt change: does a lower cap simply truncate more games? (Predicted yes ⇒ rejected.)
- **arm 2**, the prompt: tighten the stop instruction and read `ends_clean`, stop count and words
  against this batch. **`ends_clean` is the axis with a replicated baseline** (S77: 22/30 → 29/30) —
  it is the one number on this surface that has ever moved reliably, so it is what the arm is read on.

## 4. Gate the opener on leaks

**The read's worst finding, and it is not new: 4 of 10 shipped openers name the answer.**

| | leaked |
|---|---|
| Saint-Louis | `Saint-Louis` |
| Seaspray | `Seaspray` |
| Travemünde | `Travemünde` |
| Vaasa | `Finnish` |

**Same rate as S97 (4/10)**, so it is not the reserve and not the pre-generation — it is a standing
level that nothing was measuring, because `read_ladder.py` only started printing the opener at S98.
Three of the four name the **town outright, in Pip's own voice**, with every handed listing name
stripped before the scan (S86's rule). Seaspray's opener says *"I walked down the narrow path to
Seaspray"* and the player is then asked to guess where Pip went.

**The asymmetry is the whole fix:**

| surface | on a leak |
|---|---|
| **clue** (S97) | **refuses**, retries once, serves **nothing** if both attempts leak |
| **verdict** (S94) | **refuses**, falls back to the deterministic band line |
| **opener** | **ships it** |

`openerPickKey.leaked` is already computed, already logged and already in the record — it simply gates
nothing, because with `ITINERARY_ATTEMPTS = 1` there is no second candidate to prefer. **This is not
best-of-N returning.** It is the sanctioned shape, already running twice on this exact code path: one
question, one retry, and on a second failure **keep the first** — the viability gate's structure
verbatim.

**The one decision:** what to do when both attempts leak. The clue serves nothing, because a silent
rung is a survivable failure. **An opener cannot be silent — it is the game.** So the second failure
must keep the leaking opener, which means this gate *reduces* the leak rate rather than eliminating
it. Predict the reduction before running: on the S92-era corpus a retry fixed a different failure 56%
of the time, so ~4/10 → ~2/10 is the shape to expect, not 0.

**Pre-register it**, because it costs a generation on ~40% of games: leak rate 4/10 → materially
lower, `ends_clean` and naming unchanged.

## 5. The country clue — a separate flow (user, S98 close)

### Why it is the session's real work

```
guesses spent by rung:   COUNTRY 30   TOWN 25   REGION 12
clues served by rung:    TOWN 25      REGION 0   COUNTRY 0
```

**Forty-two of 67 guesses are spent above the town rung and not one of them earns a clue.** For that
whole stretch the player gets a band word, a km figure and an arrow — and **24 of the 30 country-rung
guesses read FROZEN**. The opening minutes, the ones that decide whether anyone plays a second game,
are the emptiest part of it; content only starts once the country is already known and the search is
nearly over.

That is S93's deliberate skeleton-first decision working exactly as intended, and this is the first
batch that measures what it costs.

### The shape (user)

**A separate flow: feed the model country-level info, ask it for a few clues without naming the
country. Separate prompt, separate response.** Not a variant of the town task with different
material — its own system/task pair, generated in the background exactly as the town's clues now are,
into the same queue, drained by the same `serveRungClueIfDue` at the COUNTRY rung.

**It is measured, not speculative.** S76's Test 1 fed national language and national dish at this
altitude and got real country-narrowing clues with **zero leaks** — that was the gate that let the
whole ladder be built. This is the port of a result we already have.

**It needs no new fetch for a first version.** `PlaceContext` already carries `country` (Wikidata),
`language` (P37), `demonyms` (P1549), `countryAreaKm2` (P2046) and `nativeLabel` (P1705), all resolved
for the opener. S76's *dish* is the one thing missing and it is the reason the `IsPartOf` walk is in
S99's original row — **do the version that needs nothing first**, read it, and let that say whether the
fetch is worth building.

### The blocker, and it has to be decided before a line is written

**Our own leak rail forbids the language at the country rung.** `forbiddenAtOrBelow` with no country
rung established adds the country name, **its demonyms and its language** to the forbidden set. So a
clue fed *"the language is French"* could never say *French* and would be refused outright.

**And naming the language is the best country-level clue there is.** By our own definition — a leak is
a thing famous enough to **resolve** the answer without knowledge ([[feedback-answer-leak-definition]])
— the language does not qualify: *French* is Senegal, Belgium, Canada, Switzerland, DRC, and a dozen
more. **The demonym does resolve** (*Senegalese* is one country), and we have been treating the two as
the same thing because they arrived in the same commit.

⇒ **Split them.** The demonym and the country name stay forbidden at the country rung; **the language
comes out of the forbidden set**, at that rung only. One line in `forbiddenAtOrBelow`, and it is the
difference between the country clue having its best channel and having none.

**Check it against the data before shipping it**, the S96 rule: the corpus already has every game's
`language`, so count how many of them are spoken in exactly one country before deciding whether the
rule is *"the language is free"* or *"the language is free unless it is spoken in one country"*. If
that count is small the simple rule wins; if it is large the rule needs the qualifier, and either way
it is ten minutes of counting rather than an argument.

### Pre-registered read for the country clue

| check | S98 baseline | S99 must |
|---|---|---|
| clues served at COUNTRY | **0** | most games, most rungs |
| leaks at the country rung | — (none served) | **zero reaching a player** — the hard invariant |
| grounded (names ≥1 fed fact) | town: 20/25 | comparable |
| does it narrow *at its altitude* | — | the human read; S76's own pass criterion |
| town-rung behaviour | 25/25 served, 0 repeats | **unchanged** — the country clue must not disturb it |

---

## S98b is folded in here, and the read moved its target

S98b was *"the clue reads exactly like the opener ⇒ give it an attention-domain axis"*. **The read says
that diagnosis was half right and the other half is worse.** The clue *opens* like the opener —
*"I saw…"*, *"I walked…"* — and then **stops sounding like anything after the first clause**, handing
back the fed description with the numbers left in:

> *"The Senegal River flows approximately 1086 kilometers from its source in the highlands of the
> Central African Republic…"* — and the Senegal rises in **Guinea**, not the CAR.

> *"an impact crater from the Proterozoic era, around 640 million years old, with a diameter of
> 6 kilometres"* · *"rebuilt in 1852–1853 under Carl Axel Setterberg's direction"* · *"dedicated on
> November 3, 1990 … a Vigenère cipher"*

against the ones that work, which are scenes:

> *"…a row of old wooden benches, one of which had a small rusted plaque with the words 'Ravenna Park –
> Charles Burns.'"*

**The failure is RECITATION, not sameness**, and the two diagnoses do not have the same fix. A rotating
question may well be the cure — *"what did you eat there?"* cannot be answered by reciting a founding
date — but that is now a hypothesis with a stated mechanism rather than the obvious next step, and it
should be run as one arm against this batch. **The recitations are also where the false facts are**,
which is the reason to care beyond taste.

**One more thing the read hands S98b:** the grounding gate and the goal have come apart. Five clues
named nothing they were fed; two were genuine mush, but Kurjenrahka's *"coffee roasted with pine
needles and served in ceramic cups"* is **the best-written clue in the batch** and the gate scored it
**0**, because `Kuhankuonon puoti` is a name it had no reason to say. **Naming is a proxy for
grounding and they diverge on exactly the clue we would most want to keep.**

## Carried in, unchanged

- **`buildClueCellUserMessage` and `ClueLens` are still in the tree**, E2B-shaped, no live callers.
  Decision #9 says delete. It has been a trap since S97; it is still a trap.
- **The pool reaches outside the town, and once outside the country** — Brownsville's contained a
  cathedral in Matamoros, Mexico. Untouched.
- **An anchor whose own name is unavoidable is structurally clueless** — Washington D.C./National Mall
  at S97, **Saint-Louis at S98** (every attempt leaked `Saint-Louis`; its only dropped clue). Two in
  twenty games, so it is a real class rather than a one-off.
- **The bands still scale to the country, not the region** (S94) — fixed by the upper-rung fetch,
  which this session defers.
- **The scripted player oscillates at the town rung**, so `OUT_OF_GUESSES` there is partly the harness.
- **CLAUDE.md is ~48 KB against a ~40 KB budget.** The next prune has to *remove* a section; S98
  removed two paragraphs' worth and still grew.

## Do not re-litigate

`ITINERARY_ATTEMPTS = 1` / `VERDICT_ATTEMPTS = 1` / `CLUE_GENERATIONS_MAX = 2` — **best-of-N is a
ranker and we only gate failure**; the opener leak gate in §3 is a *failure gate*, which is the
sanctioned shape · the opener prompt's **naming and voice** (S92 — its **length** was never settled and
is §2) · the partition and the reserve (S98, all rows passed) · the camera and the clamp · a clue that
reacts to **the specific place guessed** — it needs the guess fed to the model and S78 measured Bonsai
cannot tell a gap from a fact; geometry does that job honestly and the model never referees
([[e2b-voice-not-referee]]) · point-in-polygon (Track-B) · no continent rung until the `IsPartOf` walk
· the ladder batch is always a fresh random draw.

## After this

**S100 the image channel · S101 the end-to-end read · S102 Track-B.** The live table is in
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md).
