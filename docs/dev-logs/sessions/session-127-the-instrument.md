# S127 — MAKE THE UNCOUNTABLE COUNTABLE

**CLOSED.** Two commits, one batch, one instrument, one answer that was on nobody's list.
Sections 1–2 were written as the session ran rather than at the close, because
`docs/test-results/` is gitignored and a measured result that lives only there is one `rm`
from gone — which is the failure mode this whole session is about.

**Every kickoff item ends in ships / dropped / still open** — the table is §4.

---

## 1 · The instrument (`d66906a`)

`ClueAttempt(outcome, detail, terms)`, one entry per attempt, in order, on **every** clue
row — dropped and served. Six outcomes: `THREW` (type + message), `RETURNED_EMPTY`,
`BLANK_AFTER_TRIM`, `LEAKED` (terms), `NAMED_NOTHING` (score), `SERVED`.

**The collapse ran in both directions, and only one half was in the kickoff.** The known
half: a throw and an empty completion were the same `null` at one `catch`, so the drop row
said *"every attempt came back blank"* — the `else` of *did anything leak*, not a measured
reason. The half nobody had written down: `lastLeaked` was assigned **only on a non-blank
attempt**, so leak-then-blank was recorded as *"every attempt leaked: \<terms\>"*, blaming
the drop on a term the last attempt never produced and erasing the blank. **So S126's
*36 of 898* is a ceiling on two mixed populations, and the corpus cannot be re-read to
separate them.**

Two defects found reviewing the diff before committing: the terms round-tripped through a
string joined and split on `", "` — the separator *and* a substring of `Washington, D.C.`,
the exact anchor that made S97 record terms at all; and `?: continue` sat on a `try` whose
catch ends in a bare `null`, where it reads as if it might belong to the catch.

Validated in both directions on known answers (S102/S103): three mutations → three distinct
failures, each the test owning that claim; the reader against the real S126 batch (6 drops,
all *UNREAD not zero*, defect visible as `'every attempt came back blank': 3`); the reader
against a planted corpus, reproducing the plant exactly. **799 tests** (21 `androidApp` +
778 shared), 0 failures, **769 of the 778 on Native**.

Three test names contained commas. Kotlin/Native rejects them; the JVM run was green.

## 2 · The first batch — `ladder default 12`, fresh draw, Apple arm

Records: `docs/test-results/session-127/ladder-instrument` (gitignored, on disk).
**n=12 STEERS. Every number here is a steer, not a conclusion.**

### THE BLANK CLUE IS A LOCALE REFUSAL, AND IT IS NOT THE GUARDRAIL

```
6 of 6 throws   ObjCErrorException: REFUSED — unsupported language or locale
0 of 6 throws   guardrail violation
```

Apple's own named `LanguageModelSession.GenerationError` case, mapped in
`AppleNarrator.describe` — the cause is the framework's, not our string. **The kickoff's
live hypothesis was the guardrail**, carried from S123's *"I'm just a bot"* (4 of 48).
**Not supported here.**

### Against [`the prereg`](../../plans/archive/session-127-prereg.md)

| # | row | result |
|---|---|---|
| 1 | the split of drops | `THREW` 3 rows / 6 attempts · `RETURNED_EMPTY` **0** · `BLANK_AFTER_TRIM` **0** · `LEAKED` 2 rows / 4 attempts |
| 2 | is it the guardrail? | **no** — one refusal type, 6 of 6, and it is the locale |
| 3 | does TOWN survive the split? | **yes, harder than expected** — `THREW` is 6/6 TOWN, `LEAKED` is 6/8 COUNTRY. Different rungs entirely |
| 4 | Apple vs Bonsai | **UNREAD** — Apple-only batch |
| 5 | mixed pairs | **0.** Every shape homogeneous, so the S126 miscount did not occur here. Not evidence it never does |
| 6 | retried and served | 16 rows — 8 `NAMED_NOTHING→SERVED`, 4 `NAMED_NOTHING→NAMED_NOTHING`, 3 `LEAKED→SERVED`, 1 `NAMED_NOTHING→LEAKED`. Both predicted shapes present; the falsifier (a served row with non-empty `leaked`) is **0** |

### IT CLUSTERS BY ANCHOR, NOT BY RATE

3 of 32 TOWN rows threw = **9.4%**, against S126's 4.0% corpus figure — but the three are
**Košice 1-of-3 and Tykocin 2-of-4**, and the other ten anchors threw nothing. Quoting 9.4%
as a per-clue rate would describe a uniform failure that is not there.

### AND THE OPENER ON THOSE SAME ANCHORS WAS FINE

**21 opener attempts across the batch, ZERO errors.** Košice wrote 172 and 215 words,
Tykocin 161 and 191. So it is **not that the place is unsupported** — the same model, same
session, same anchor, refuses the TOWN clue and writes the opener.

What differs is the prompt. The TOWN clue's feed is the shortest and most proper-noun-dense
of any rung, and these two are Slovak and Polish:

```
Košice   - East Slovak Museum — The East Slovak Museum (Slovak: Východoslovenské múzeum) …
           founded on 25 June 1876 as Felső-Magyarországi Muzeum (Museum of Upper Hungary)
Tykocin  - Kiermusy – Dworek nad Łąkami — … includes Karczma Rzym restaurant …
```

**Hanoi's fed items carry `Hoàn Kiếm` and did not refuse**, so it is not simply non-ASCII.

**THAT IS A HYPOTHESIS AND IT IS RECORDED AS ONE.** The prereg says no third reading is
pre-registered and that a result neither branch describes is a finding to write down, not a
licence to pick a fix. Nothing is being changed on one batch of twelve
([[feedback-no-change-on-one-finding]]).

### The instrument itself read clean

63 clue rows: **51 with a log, 12 without — and all 12 are the unit image channel**
(COUNTRY, no text, `P41`, no generation), correctly `null` rather than an empty list
claiming a loop ran and did nothing. No log terminates in `SERVED` on an unserved row. The
reader's `WHY A DROP DROPPED` and `RETRIED AND SERVED` sections both printed.

**Carried:** the throws need Bonsai beside them (row 4), the mixed pair is still unobserved
in the wild (row 5), and **n≥30 concludes**.

## 3 · Housekeeping

Two playtest games from 10:32 on 2026-09-09 existed only in the simulator container and
would have been destroyed by the batch's own `rm`, so they were pulled aside first and the
user asked afterwards. **Confirmed throwaway (user) and deleted.**

The reusable half is the order, not the outcome: the check that they were unsaved cost one
command, and the batch runner's first act is `rm -f "$RECORDS"/game-*.json`. **Preserve, then
ask** — the reverse is not available.


## 4 · Every item, and where it ended

| kickoff | item | state |
|---|---|---|
| §2 | the clue-drop instrument | **SHIPS** — `d66906a`, plus the reader and the prereg |
| §2 | *is it the guardrail?* | **ANSWERED, and the answer is no** — `unsupportedLanguageOrLocale`, 6 of 6 |
| §2 | the served/dropped merge (`'I was there.'`) | **STILL OPEN** — this batch served no refusal-adjacent row, so the two halves have not been joined on real data |
| §3 | the demonym mask's compound mush | **STILL OPEN — never counted.** Carried to S128 |
| §3 | the opener leak gate's shared-language asymmetry | **STILL OPEN.** Carried |
| §4 | `looptrim`'s paired baseline (`pass 30 default looptrim`) | **STILL OPEN.** Carried |
| §5 | the playtest, pixels verified against fixed content | **STILL OPEN.** Carried, and S128 changes its shape — it becomes the paired Android/iOS run |
| §6 | the context budget | **MEASURED, NOT CUT** — see §6 below |

## 5 · What this session is evidence for

Five standing rules, derivations in [`lessons.md`](../../notes/lessons.md):

- **A SUMMARY VARIABLE CANNOT DESCRIBE A MIXED PAIR — RECORD PER ATTEMPT.** `lastLeaked` was
  assigned only on a non-blank attempt, so leak-then-blank was written down as *"every
  attempt leaked"*. The known half of the collapse had a kickoff section; this half had
  nobody looking at it, and it is the half that silently moved rows between two buckets.
- **A FRAMEWORK NAMES ITS OWN REFUSAL KIND, AND IT MAY NOT BE THE ONE YOU EXPECTED.** The
  kickoff carried the guardrail as the live hypothesis for two sessions. Six of six throws
  are the locale. **And the OPENER on the same anchor succeeded** — 172/215 words on Košice
  — so it is the PROMPT, not the place, which no amount of reasoning about the anchor would
  have reached.
- **A FAILURE CLUSTERED ON TWO ANCHORS IS NOT A RATE.** 3 of 32 TOWN rows is 9.4%, and
  quoting it describes a uniform failure that is not there: ten of twelve anchors threw
  nothing, and the two that did threw on most of their rungs.
- **A LITERAL SEARCH IN THE WRONG ENCODING REPORTS ABSENT.** Kotlin/Native stores string
  literals as **UTF-16LE**, so `strings` on the app binary found none of the instrument and
  read exactly like *the code did not ship*. Search both encodings, or verify some other way.
- **A BACKTICKED TEST NAME'S LEGAL CHARACTERS DIFFER BY PLATFORM.** A comma is fine on the
  JVM and **fatal on Kotlin/Native**. The Android host run was green on all three.

## 6 · The context budget — measured, and the copy test run

The carried item (§6 of the kickoff) asked for the *is any section a copy?* test rather than
a prune, and to re-open the number if the test passes.

**Measured at close:** CLAUDE.md **41.1 KB** + the S128 kickoff, against a ≈40 KB target. The
kickoff's own §6 figures were stale — it said 40.7 + 6.0 = 46.7 when the file was 41.1 and
the kickoff 7.8. **A budget line that reports its own size from memory is the same class of
error as the rest of this session.**

**The copy test:** no section of CLAUDE.md duplicates a file that exists. The standing rules
are an accumulator by design, and this session adds five with their derivations elsewhere.
**Carried to S128 as a number to re-open, not prose to cut.**
