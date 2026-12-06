# S101 kickoff — what does the model KNOW? The zero-data recall probe. Paste this to start.

> **S100 built the upper-rung fetch and the read produced a better question than the one it was
> asked.** The country rung went from 3 clues in 11 games to **10 in 10**, the region rung spoke for
> the first time, the clue halved in length (113 w → 59), nothing leaked. And then: **12 of 15 clues
> opened on food**, because we hand food the primacy slot with 35% of the budget; and **both USA games
> opened with the identical sentence**, because the article is fixed and the pool is one item.
>
> **The user's question, and it is the right one: have we skipped a step?** We inherited Wikivoyage
> from the town rung without ever asking whether it is the right source one rung up — or whether the
> upper rungs need a source *at all*.
>
> Read: [`session-100`](../../dev-logs/sessions/session-100-the-upper-rung-fetch.md) ·
> evidence: [`session-100/clue-only`](../../test-results/session-100/clue-only).

---

## The one job

**Measure what Bonsai knows about a COUNTRY and a REGION with no article fed, and decide from that
whether the fetch is LOAD-BEARING or an ACCURACY UPGRADE.**

Everything else in the backlog is downstream of the answer. That is not a scheduling opinion, it is
the shape of the map:

| altitude | zero-data recall | measured |
|---|---|---|
| **town** | **fails** — Xi'an → the Great Wall, which is in Beijing. False pins. | S78 `probe_pure.py` |
| **country** | — | **← this session** |
| **region** | — | **← this session** |
| **continent** | **fails** — stereotype mush. Africa: *"dust, cracked earth, acacias"*; Europe: *"cobblestones, bread, cheese, a bell tower"*. 5 runs each, all unusable. | S80 `probe_continent_recall.py` |

**Both ends are measured and both fail, for opposite reasons** — the town confabulates a *specific*
thing that is false, the continent produces a *true* thing that narrows nothing. S80's own docstring
refused to extrapolate: *"a continent is the opposite end of the scale, so 'retrieval is load-bearing'
should not be assumed to carry up the ladder — this measures where it stops."* It measured one end.
**The two rungs we just built are the untested cells, and they sit exactly between the two failures.**

---

## 1. Run it host-side. It costs minutes, not device batches.

`Bonsai-4B-Q1_0.gguf` is at `~/StudioProjects/models/` and `llama-server` is on the PATH.
`probe_continent_recall.py` is the harness to copy: it spawns the server, runs arms, and writes a
markdown read. **Sampler locked at temp 0.5 / top_p 0.9 / top_k 20 / min_p 0** — every Bonsai scaffold
was tuned there and this is not the session to move it.

**Use the S100 anchors** (`docs/test-results/session-100/clue-only/`) so arm C is a real control
against clues that already exist, then **draw fresh anchors for anything that gets adopted**
([[feedback-fresh-anchors-each-pass]]). The ten are: Tangier · Winter Park (Florida) · Washington
D.C./Near Northeast · St Davids · Ein Gedi · Sydney/The Rocks · Johor Bahru · Ushuaia · Quebec City ·
Tel Aviv. Five have a region rung (Florida, District of Columbia, New South Wales, Tierra del Fuego,
Quebec).

---

## 2. Three arms, one variable each

Same system prompt (`CLUE_SYSTEM_V1`) and the same task in all three — the measured
`CLUE_TASK_COUNTRY_V2` / `CLUE_TASK_REGION_V1`. **The only thing that changes is what sits above the
task.**

**A — the unit only.** *"A little about the country you were in:"* followed by nothing but the unit's
name, or by no context line at all. Zero leak surface: it is never told the answer town.
→ *is it TRUE? does it REPEAT across runs? does it narrow?*

**B — anchor-aware, no article.** Told the real town, asked for a clue about the country / the region,
forbidden everything at-or-below the country. This is S80's arm B lifted one rung down, and it is the
arm most likely to work.
→ *does it VARY BY PLACE? does it stay true of the answer's country? does it LEAK?*

**C — the S100 fed slice**, as the control, on the same anchors, so all three are read on one page.

**Read each cell as a human** ([[feedback-good-clue-not-no-defects]]) for the four things S76 asked:
narrows at its own altitude · no bare name · **true** · distinct from the other arms. Plus the two
this session adds: **run-to-run overlap** (S80 printed mean pairwise Jaccard of content words — reuse
it) and **cross-place overlap**, which is the *actual* repetition question and which S80 never
measured because at continent altitude there are only six places.

---

## 3. The pre-registered read

| check | what would decide it |
|---|---|
| **truth in arm A/B** | a clue that asserts something false about the country. **This is the whole gate** — a false clue is worse than no clue ([[project-clue-gate-principle]]), and S78's Xi'an → Great Wall is what failure looks like |
| **does it narrow** | could a Geoguessr player use it to eliminate countries? "cobblestones and bread" cannot; "smashed avo" can |
| **cross-place repetition** | two different countries getting interchangeable clues is arm A's predicted failure and the reason S80 killed the continent rung |
| **leaks in arm B** | S78 measured **7/20 at town level** when the model was told the place. It is being told the answer, so this is the arm's real risk |
| **arm C as control** | it should reproduce S100's clues closely. If it does not, the host harness and the app have diverged and **nothing else on the page is readable** ([[feedback-verify-the-control-is-held]]) |

**The trap to pre-register against:** arm A will read *beautifully*. S80's continent mush is
well-written, atmospheric, and completely useless — *"the sun rises over a vast expanse of golden
plains"*. **Judge on narrowing, not on prose.** A clue that could be forty countries has failed even
if it is the nicest sentence on the page.

---

## 4. What each outcome means, decided in advance

- **Recall works at country, fails at region.** The likeliest result, and the most useful: the country
  rung drops its fetch entirely (zero leak surface, varies by place for free), and the region keeps
  it. The upper-rung fetch shrinks to one tier.
- **Recall works at both.** The fetch becomes an accuracy upgrade, and S100's food monoculture and
  same-country repetition **dissolve without a line of feed-tuning** — the clue varies because the
  place does.
- **Recall fails at both.** The fetch is load-bearing, and the question becomes **which source**
  (§5), with a comparison rather than an inheritance.
- **Arm B leaks badly.** Then recall is unusable *whatever* it knows, because the only way to get
  place-specific recall is to tell it the place. That is a real possible answer and it closes the
  question cleanly.

---

## 5. Only if the fetch turns out to be load-bearing: which source?

**Do not start here.** It is §4's third branch and nothing else.

The point the user made and the batch confirmed: **a Wikivoyage country article is written for someone
who has already chosen the destination.** Its job is *get in, get around, stay safe, sleep, eat* — it
is not written to identify the country, because the reader already knows which one it is. That is why
S100 fed *"Politics and government. The only constitutional monarchy in North Africa… 12 regions. Name
transcriptions."* **We inherited the source from the town rung, where it IS right** (Wikivoyage's
listings are "named things in this town"), and nobody asked one rung up.

Candidates, none yet compared: **Wikipedia's** country/region article (written to *describe*, not to
*visit*) · Wikivoyage **Respect / Talk** only, dropping Understand · the kickoff's **typed channels**,
already probed and admitted by share-count (driving side, plug type, script — weak alone, strong in
combination) · the model's own recall as the *base* with retrieval only where it is thin.

⇒ **A source is not right because it is the one already wired up.**

---

## 6. Carried from S100 — only if there is room, and in this order

1. **The caption weld, which the sentence fix does not touch.** `Beavertail with sugar and cinnamon,
   [[Ottawa]]` is an image caption with no full stop running into the next paragraph; the model
   recited the weld verbatim **and printed *Ottawa***, which resolves the country. Needs a terminator
   on a caption line *before* `cleanWikitext` collapses it, so it wants a raw-section extractor.
2. **Record the fed prose.** `fed_items` holds only the article title, so *is it grounded* and *did it
   recite* are uncheckable offline — every S100 finding needed the feed reproduced host-side. **Same
   class as S97's missing `text`.**
3. **`D.C.` / `U.S.` / `USA` are never stripped.** `answerTokens` keeps runs of ≥3 letters, so an
   abbreviation yields no tokens; the DC region article went in with the answer's name intact, twice.
   The fix is an abbreviation table, which is curation ⇒ **a decision, not a patch**.
4. **The slice rotation** (S100 §3.4) — deliberately deferred, because tuning a feed before knowing
   whether it is needed is what S100 already did once.
5. **`CLOSE_S99_LENGTH`** is still built and unrun, and **cannot ride a clue-only batch** — it is an
   opener arm.

---

## Do not re-litigate

`ITINERARY_ATTEMPTS = 1` / `VERDICT_ATTEMPTS = 1` / `CLUE_GENERATIONS_MAX = 2` — best-of-N is a ranker
and we only gate failure · the opener prompt's naming and voice (S92) · dedup by OUTPUT at the
opener↔clue boundary (S57) · the shared-language rule and its **≥3-state** threshold (S99, measured) ·
the camera and the clamp · point-in-polygon (Track-B) · **no continent rung** (S80, measured failing
both with and without the article) · the ladder batch is always a fresh random draw · the sampler ·
**the clue-only batch is a GENERATION read and cannot say whether a clue helps a player** — the ladder
read is a normal batch, afterwards.

## After this

**S102** the image channel ([`image-channel`](../image-channel.md); its own first task is re-measuring
supply) · **S103** the end-to-end read · **S104** Track-B. The live table is in
[`session-93-the-clue-surface`](../session-93-the-clue-surface.md) — read that, not any ordering restated
elsewhere.
