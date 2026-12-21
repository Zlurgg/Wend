# Goal 2 plan: the results and the three routes (S193)

> **Planning doc, written S193 (2026-12-21) for [`project-goals`](project-goals.md) goal 2.** It settles the readers, the
> verdict page's skeleton, the routes table's rows and sources, what happens to Parts 1–3, and the implementation
> sessions. **It contains no verdict prose and no figure meant to be quoted.** Every figure below is here only to name
> its source; the implementation session re-reads the source before it enters the page (*a figure that enters at a
> planning doc gets laundered into the deliverable*).
>
> **Status: SIGNED OFF by the user at S193** (2026-12-21): history rows kept, the page is `docs/deliverable/README.md`,
> and the Parts 1–3 decisions in §4 are agreed.

---

## 1 · The readers, and what each one sees

| | the hiring reader (goal 7) | the AI developer |
|---|---|---|
| **arrives from** | the README (goal 1e) or the blog | the README, the blog, or a link to one claim |
| **time** | about 2 minutes, top of one page | as long as it takes, following links |
| **needs** | what was asked, what the answer is, that it was measured honestly, that the person can do this work | the claim, its number, its denominator, and the record it was read from |
| **sees** | the verdict page **above its first rule**: the question, the answer in three sentences, the routes table, one line on how it was measured, and the play link | the rest of the verdict page, then the cited session files, the route docs and `docs/test-results/` |

**Order on the page:** answer first, then the routes table, then the evidence. The hiring reader stops after the table;
nothing below the table may be needed to understand the answer.

**One rule serves both readers: every figure links to its source session.** For the hiring reader it shows the work is
traceable. For the developer it is the path down.

**Not on the verdict page:** the dev-log narrative (that's the blog, goal 5), the code tour (README, goal 1e), and the
carve-outs (goal 3).

---

## 2 · The verdict page's skeleton

**File:** `docs/deliverable/README.md`. GitHub renders it when someone opens the folder, so it becomes the top of
`docs/deliverable/` without changing a link. Parts 1–3 sit below it (§4 decides their fate).

Each heading below names **the one line it must answer**. The "draft answer" column is a pointer to where the answer
comes from, so the implementation session can check it. **It is not the wording, and its figures are not cleared for
the page.**

| # | heading | the one line it must answer | draft answer, and where it comes from |
|---|---|---|---|
| 0 | *(title + one-sentence frame)* | What is this page? | The results of a ~190-session investigation into small on-device LLMs for a narrative game; Wend was the bench. `investigation.md` |
| 1 | **The question** | What was asked? | *How far can a small on-device model carry a narrative product?* The five research questions, compressed. `investigation.md` §research questions |
| 2 | **The answer** | Which of the three outcome paths did it land on? | Path 2, bounded: a platform on-device model writes a playable day's story, and code, not the model, does the judging. Apple verdict *one-paragraph answer* (S119/S120), S154 (opener 15/15 through the process), S135/S136b (the writer decision). **Check against the inventory (§4) before writing.** |
| 3 | **The routes** | Which models were tried, and what did each produce? | The routes table (§3). |
| 4 | **Where each tier breaks** | For each route, what is the failure that stops it? | Bonsai invents by fusing fed items (S135 fact-check); Apple's guardrail fails closed and every Apple number is simulator/Mac (verdict §0, §e); AICore was unavailable on a flagship (S110); the strong model leaks with no rails (S133/S135). |
| 5 | **What works instead** | Where the model is not enough, what carries the weight? | The model narrates and code referees (Haversine, `e2b-voice-not-referee`); retrieval as the feed; the mask, not the strip (S125); input order is the lever, not an agent (agentic findings, S177–S189); rails earned on the model in use (S120, S162). |
| 6 | **How it was measured** | Why should the numbers be trusted, and where shouldn't they be? | Paired, fresh anchors per pass; Apple's byte-determinism (S116/S118/S119); blind reads; n=12 steers, n≈30 concludes. The caveats stay on the page: simulator-only Apple, judges from the strong model's family (S135), two human reads disagree on ~2 of 12 (S118). |
| 7 | **Where to go next** | Where's the evidence? | Links: Parts 1–3 (as §4 leaves them), the route docs, `methodology-principles.md`, `lessons.md`, `arc-map.md`, `docs/test-results/`. |

**Length target:** sections 0–3 fit on one screen. The whole page is under ~150 lines (Parts 1–3 are 270–470 each, so
the verdict page is not another part).

---

## 3 · The routes table

**The rows are routes and the columns are the same for every route** (the shape `project-goals` set). Each cell below
names its source. **A cell marked LOOKUP has no source yet** and becomes a task in session 1; it never gets a number
from memory.

**Columns:**

| column | what goes in it |
|---|---|
| model and runtime | the model, quantisation and how it runs |
| runs on | the hardware and OS it needs |
| status | where it stands now |
| what it produced | the quality result on the comparable read |
| how it fails | the character of its defects |
| cost and speed | a time per unit, **with the hardware it was measured on** |
| what it is good for in measurement | determinism or noise |
| verdict | one line |

**Rows and sources:**

| route | model and runtime | runs on | status | what it produced | how it fails | cost and speed | measurement | verdict |
|---|---|---|---|---|---|---|---|---|
| **Apple `SystemLanguageModel`** | FoundationModels; **size not in the record** (verdict §0a) | iOS 26+ / macOS with Apple Intelligence (verdict §a; Mac: S136 §1) | the web writer (S135 §3, S136b) | G1 combined broken 4/15 (S135 §4); the process passes 15/15 (S154) | retrieval, not invention: off-anchor stops and handed names (S135 fact-check); guardrail fails closed (verdict §e3) | 5.4 s per opener on the M3 Mac (S136 §1, n=1); ~7 s/opener and ~49 s/game via simulator (verdict §d). **No phone figure** (verdict §0b) | byte-deterministic per place × prompt × seed (S116/S118/S119) | LOOKUP: write from rows, not memory |
| **Bonsai, llama.cpp via JNI** | Bonsai-4B Q1_0, 572 MB (S69; spot-checked S193, re-read in session 1) | Android (S73); **older iOS: LOOKUP**, the only source is `project-goals` and CLAUDE.md, so check whether it was ever built | the Android route; not the writer (S136b) | G1 combined broken 10/15, 7 strict (S135 §4); own rail 9/15, 7 strict (S136b) | invents: fuses two fed items into one false claim (S135 fact-check) | 120 s median per ×10 ladder game, device GPU, OnePlus CPH2581 (S110 §1); **not per opener, so not comparable with Apple's row: LOOKUP per-opener or say so** | ~20 pp between-draw floor at n=10 (verdict §d; S77) | LOOKUP |
| **Android on-device (ML Kit / AICore)** | Gemini Nano via AICore (LOOKUP: S110 names the model?) | **which devices: LOOKUP**; not the OnePlus CPH2581, Snapdragon 8 Gen 3, despite AICore installed and bound (S110) | blocked: `606-FEATURE_NOT_FOUND` on the test device (S110) | nothing | n/a | n/a | n/a | LOOKUP: does anything after S110 change it? |
| *reference: strong model* | `claude-opus-5-5` via `claude -p` (`tools/generate_strong_arm.py`, S133) | hosted | a reference only (S135 §3: the writer must be on-device) | G1 combined broken 3/15, good 12 (S135 §4) | leaks with no rails: unmasked handed names (S133, S135) | LOOKUP (S133 `calls.jsonl` has the timings, or say "not measured") | judges are the same family, which flatters it (S135 limits) | LOOKUP |


**Tried and dropped (user, S193: keep them, as rows or at least a mention).** A short second table under the main one,
headed as models tried before the three routes. Each row has the model and runtime, when it was tried, the one finding
that mattered, and why it was dropped, every cell cited. Session 1 decides between a table and a cited list, whichever
the record can fill.

| model | known so far | LOOKUP |
|---|---|---|
| Gemma 3 1B (the first model) | Part 1 header; `investigation.md` axis 1 | the sessions and why it was dropped |
| Gemma 3 4B | crossed the variety floor prompt-only (S22, per the inventory) | confirm S22; why it was not kept |
| Gemma 4 E2B IT int4, LiteRT-LM 0.12.0 | 14.3 s per opener on the GPU, OnePlus CPH2581 (S19, `on-device-ai-notes` §Performance); removed at S80 (arc-map) | why Bonsai replaced it (S69–S75) |
| anything else | `investigation.md` axis 1 also names Llama 3.2 3B | was it ever run? |

**Two traps the table must not walk into:**

1. **The cost column compares unlike units.** Apple's is per opener on a Mac, Bonsai's is per whole game on a phone,
   and Gemma's is per opener on a phone. The column states the unit and the hardware in every cell, and the page says
   in words that no speed ranking can be read from it (verdict §d: *the comparison cannot be made*).
2. **The broken counts come from one sitting (S135), except S136b's.** S135 compares all three writers on one read;
   S136b re-read Bonsai on its own rail in a separate judge sitting. Quote the S135 row as the comparison and S136b as
   the check on it, never side by side as if they were one read.

---

## 4 · Parts 1–3: what is stale, and what happens to each

**When they were written:** S19–S20 (`session-20-part-2-breakpoint-map`). S44 added the judgement axis. **Nothing after
S44 has been folded in**, so they predate Bonsai (S69–S75), the removal of E2B (S80), the whole Apple arc (S111 onward),
*rails must be earned* (S120), one arm per route (S162), the writer decision (S135/S136b) and the agentic probe
(S177–S191). An Explore subagent made the inventory below. Two of its claims were spot-checked against the record and
both held: E2B fully removed at S80, and Bonsai at 572 MB (S69). **Session 3 re-reads each row's source before acting on it.**

### Part 1, methodology: REFRESH

| section (lines) | status | why |
|---|---|---|
| header (1–12) | superseded | names Gemma via LiteRT-LM as the model; now three routes (S80, S120) |
| what this answers (14–28) | partly stale | *"the model is the least important part"* vs *a leak rate is a property of the prompt × model pair* (S111) and Apple's rails being load-bearing (S120). *Narrator, not reasoner* holds |
| problem class (30–42) | current | keep |
| process nucleus (44–92) | partly stale | N≥3 selection is inert under greedy (S111/S112); on Apple the prompt tier was the largest grounding lever (S119). Constrained RAG holds |
| leverage hierarchy (94–136) | partly stale | suppression was never the lever (S92); missing *rails must be earned* (S120) |
| eval-hygiene backbone (138–178) | partly stale | the bar has moved: ~20 pp noise floor (S77), fresh anchors paired within a pass (S112), n=12 steers / n≈30 concludes |
| architectural patterns (180–247) | partly stale | the viability gate kept 9/21 ungrounded clues (S119); the plan call picks by slot (S105, S169). *The model never referees* holds |
| the one floor (249–267) | superseded | the variety floor was crossed (S21, S22, S26) |
| is / isn't (269–277) | partly stale | *"lifts cleanly up-tier"* vs *a new model gets a new arm* (S162) |

**Missing from Part 1:** the placebo control (S119); determinism as a method asset (S116–S119); a control arm must come
back identical (S112/S113); a defect scan is not a quality measure (S117/S118); read the fed message before blaming the
model (S116); blind reads leak through shared stages (S184); 137 of 144 standing rules are arm-independent.

**Decision: refresh in place.** Its problem class and process nucleus survive, and it is the natural home for the
evaluation-hygiene material goal 3 may carve out. The refresh rewrites the floor and lever sections and adds the
missing items as links to `lessons.md`, without copying the evidence in.

### Part 2, breakpoint map: FOLD into the verdict page, then archive the rest

Its tier ladder (A1 = E2B on LiteRT, A2 *never run*, B1 *blocked on billing*) is built on a model that was removed and
tiers that have since been measured. Each tier's current answer goes into the verdict page's routes table and *where each
tier breaks*. **Two sections survive as content:** the **C axis** (data enrichment; refresh it: near-pins S85–S89, feed
order plans the day S163/S169, enumeration cannot close leaks S102) and the **judgement axis** (refresh it: masking, not
stripping, S125; *prefer leaks to mush*, S116). Those two go into Part 1 or a short Part 2 of their own (decided in
session 3, whichever is shorter). The rest moves to `docs/deliverable/archive/` with a superseded banner.

**Missing from Part 2, needed by the verdict page:** the guardrail fails closed (S118); the record named hardware it
never ran on (S119); a host OS update is a model change (S132); the agentic findings (S177–S191); a package being present
is not a capability check (S110).

### Part 3, planning: ARCHIVE

Every decision it makes or defers was overtaken: both paths ran (S21–S26, S111–S119), the pilot it calls *not run* ran
(S21, S23/S24, S36), the platform question was settled (S120, S136–S143), and *what transfers* is contradicted by S111,
S120 and S162. It moves to `docs/deliverable/archive/` with a banner pointing to the verdict page and `project-goals`.
**Nothing in it is refreshed**: the planning it was for is now goal 3's job.

---

## 5 · The implementation sessions

Each session ends with a check that can be run, and none of them runs a bench, changes a default or runs the
guesser-eval.

| session | the work | done when |
|---|---|---|
| **1 · the routes table** | Close every LOOKUP in §3 from the record, including the tried-and-dropped table. Write both tables into `docs/deliverable/README.md`, under section 3's heading only. | Every cell cites a session or file. **A review subagent, given the table and the repo, finds no figure without a source and no source that does not say what the cell says.** No LOOKUP left; a cell with no answer in the record says *not measured*. |
| **2 · the verdict page** | Write sections 0–2 and 4–7 around the table. | Sections 0–3 fit on one screen. **A fresh subagent given only the text above the first rule can answer: the question, the answer, which route won and why, and one caveat.** A second review subagent finds no uncited figure on the whole page. The user reads it. |
| **3 · Parts 2 and 3** | Part 3 and Part 2's dead sections go to `docs/deliverable/archive/` with banners; the C axis and judgement axis are refreshed and placed. | Both archived files carry a banner linking the verdict page. **`grep` finds no link in the repo still pointing at the old paths** (README, CLAUDE.md, notes). The two kept sections cite S85–S169 for every new claim. |
| **4 · Part 1** | Refresh Part 1 per §4: rewrite the floor and lever sections, fix the partly-stale rows, link the missing items to `lessons.md`. | **A review subagent, given §4's Part 1 table and the edited file, finds no row left unaddressed and no uncited figure.** The header names the three routes. |

Sessions 3 and 4 are independent of each other, and either can go first after session 2.

**After goal 2:** goal 1 (1a → 1e). The README's link to the verdict page is goal 1e, not this goal's work.

---

## 6 · Decided at sign-off (user, S193)

1. **Earlier models stay visible:** the tried-and-dropped table under the routes table (§3).
2. **The page is `docs/deliverable/README.md`.**
3. **Parts 1–3:** refresh Part 1, fold Part 2 into the verdict page and keep two of its sections, archive Part 3.
