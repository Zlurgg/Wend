# Session 83 — THE READ: the app measured against the host-side v9 baseline

> Plan: [`session-83`](../../plans/archive/session-83-the-read.md). Deferred twice on purpose (clue design,
> then the S82 port audit) because until the port landed it would have measured unported work rather
> than the model. Ran on **real hardware** — a OnePlus CPH2581 (SD8 Gen 3 / Adreno 750) — not the
> emulator, which also closed the GPU check owed since S74.

## The headline

**The app now produces what the harness produced.** On the like-for-like comparison — same feed
shape, same v9 scaffold, same N, all-candidate, fresh anchors — every axis that replicated matches:

| all-candidate | cands | ends_clean | leaks | next_day | ungr. nums | ungr. propers | named | words |
|---|---|---|---|---|---|---|---|---|
| **harness arm B** (S79, host) | 30 | 25/30 | 6/30 | 0/30 | 6 | 6 | 2.7 | 219 |
| **app arm A** (S83, device) | 30 | 26/30 | 1/30 | 0/30 | 5 | 8 | 2.1 | 245 |

That is the question the S81 conversion existed to make answerable, and the answer is yes. The
scaffold work of S76–S79 transfers to the product; tuning can resume on the app.

**The typed-fields A/B is REJECTED on its own pre-registered criterion** — see Measurement 3.

## The anchors

Fresh, drawn never picked ([[feedback-fresh-anchors-each-pass]]), all ten accepted on the picker's
first attempt with **no curated fallbacks** (which would have silently corrupted the draw):

Fox Glacier · Zhuhai · Abbots Langley · Miyoshi (Tokushima)/Iya Valley · Mount Rinjani ·
Clarence (New York) · October Mountain State Forest · Yeongdong County · Hanoi · Amed

Records: [`session-83/`](../../test-results/session-83/) — 10 arm A + 10 arm B + `ab-anchors.json`.

## What had to be built first

Four instrument changes, no tuning:

1. **Prefill entered the record.** `NarratorResult` → `OpenerAttempt` now carry `promptTokens` /
   `promptMs` / `genTokens`. They previously existed only in one native `LOGi` per generation, so
   Measurement 2 would have meant pairing 60 interleaved logcat lines to anchors by hand.
2. **The pick key entered the record** (`OpenerPickScore`). `leaked` is computed from *this anchor's*
   country / P1549 demonyms / language / P1705 native label; a Python reimplementation would have
   been a second, quietly diverging copy of the game's one hard invariant. The app now reports what
   it actually decided and the analysis script is pure reporting.
3. **Arm B** — `FeedArm`, `renderListingFacts`, two dev-dialog buttons (not a toggle: state you can
   forget you set is the one thing a place-matched A/B cannot tolerate), and the arm stamped into
   every record. 6 unit tests, including that arm A is byte-identical to before — without which the
   A/B is not single-variable.
4. **`read_s83.py`** (off-repo, `quant-spike/`) — reuses `ab_feed_width.py`'s fabrication counters so
   the numbers stay comparable to S79's rather than being re-derived.

## THE BLOCKER — Wikimedia rate-limiting, and it was not us

The first two runs on device died with `You are making too many requests`: the anchor picker 429'd on
all five rerolls, fell through to a **curated anchor** — which would have violated the fresh-anchors
rule invisibly — and then failed that fetch too.

**Root cause, checked against the live policy rather than priors** ([[feedback-verify-current-standards]]):
Wikimedia's User-Agent policy makes contact information *mandatory*
(`<client>/<version> (<contact>) <library>/<version>`) and their rate-limit docs state that
non-compliant clients **"fall to the lowest class of rate limits"**. Ours read
`Wend/0.1 (bench; on-device AI research)` — a name and a version, nothing anyone could reach.

Three things worth recording:

- **It was not caused by anything this repo changed.** S82's menu 13→18 widened how many listings are
  parsed out of *one* article, not how many articles are fetched. Wikimedia began deploying global API
  rate limits through 2026 to cut unauthenticated automated traffic; enforcement changed underneath us.
- **It was not volume in absolute terms.** The documented anonymous ceiling is 100 req/s per IP; a
  capture burst is ~20 requests over five seconds. We were in the lowest bucket, where it is far lower.
- **It was not mobile.** The phone was on wifi, sharing the Mac's public address — so the Mac's
  successful curls and the phone's throttled burst came from the same IP. Purely bucket + burst.

Fixed as **one shared `WEND_USER_AGENT`** (`harness/UserAgent.kt`), not five literals — five copies is
how three of them ended up carrying a stale contact. The contact is a project address supplied by the
maintainer; the personal address that had been committed since `55061ce` and going out to Nominatim,
Open-Meteo and Wikimedia Commons on every run is gone from source ([[feedback-project-contact-address]]).
It remains in git history, which removing would need a rewrite — not done.

After the fix: `Random pull accepted 'Wernigerode' (attempt 1/5)`, and both arms ran clean.

## The GPU check — CLOSED (owed since S74)

`ggml devices: GPUOpenCL (GPU);CPU (CPU)` → `Bonsai loaded on GPU/OpenCL GPUOpenCL`. Confirmed for
*this* build, in the main process, rather than inferred from S74's separate one. The device string
reports no Adreno name, so `backend` reads `GPU/OpenCL GPUOpenCL` — cosmetic.

Measured, on 60 real attempts:

| | prefill | attempt | best-of-3 | prefill share |
|---|---|---|---|---|
| arm A | 15.4 s | **38.6 s** | **116 s** | 40% |
| arm B | 24.1 s | 55.9 s | 168 s | 43% |

Against the emulator's CPU tier (S82: 123 s prefill, 88% of a 140 s attempt) prefill is **~9.6x
faster** — S74 predicted ~18x, so record the shortfall. Decode 16.1 tok/s vs S74's 15.14.

**Do not quote a single prefill percentage.** It moves inversely with generation length: 14% on
Abbots Landley's short prompt with a long output, 66% on Iya Valley's 1,899-token prompt with a short
one. A first single-attempt reading (Wernigerode, 27 s) also under-read the mean by a third — one
attempt is not a latency measurement.

## `ITINERARY_ATTEMPTS` 2 → 3, and why that was a port

S81 cut it to 2 on **CPU-fallback** latency. The device check removed that premise, and the value was
then not a judgement call: **both harnesses this session reads against run N=3** —
`tune_opener_v5.py`, which produced the v9 baseline, and `ab_feed_width.py`, the feed-width A/B arm B
extends. (`N=5` belongs to the older v4 harness and the verdict read.) At N=2 part of any measured
app-vs-harness gap would have been N, making the session's central question unanswerable by
construction — the error S82 found in the verdict ([[feedback-port-every-surface]]).

## Measurement 1 — the baseline read

Two traps cleared first, either of which would have manufactured a false gap:

- **Naming cannot be compared as a percentage.** The v9 tuning read ran at `STOP_CAP = 4`, so its
  73% is 3-of-4; the app divides by ~18. Compared as counts it is 2.1 vs the harness's 2.7 — inside
  the ~20pp noise floor, and naming is report-only regardless.
- **Picked-attempt figures are not comparable to the harness's all-candidate totals.** The picker
  exists to surface the clean candidate, so scoring only the picked one measures model *and* picker
  against a number that never had one. The report now carries both tables, never mixed.

**Leaks: 1/30, and it was accepted-by-design** — `American Chestnut`, fed verbatim in the Arboretum
listing. S82's `leaked=` instrumentation earned its keep on its first outing: `clean=false` alone
could not have told that from a real bare-name leak.

## THE TOWN-NAME EXPOSURE — measured, and by design

**5/30 candidates wrote the anchor town outright and 2/10 games shipped it to the player** — *"I
jumped from the plane at **Skydive Fox Glacier**"*, *"**The Hanoi Museum** had a section on the lower
floor"*. Half the anchors carry fed listing names embedding the town (`Amed Dive Center`,
`Clarence Arboretum`, `Zhuhai Opera House`).

Both `detectLeak` and the harness's `leak_check` scrub handed names on purpose, so neither reports it.
**I initially wrote this up as a silent hole in the rail. It is not a hole, it is the policy**, and
the user's correction is the frame to keep:

> *"we have to accept the risk of the answer leaking if it's just a part of the activity — the goal is
> to GUIDE the user to the answer, not to stump them. We can prevent them answering easily — just turn
> it into purple prose mush and strip all detail. We don't want that."*

Skydiving at Skydive Fox Glacier **is** what Pip did. Recorded as **measured exposure, never a
defect**; no menu filtering or name-stripping ([[feedback-answer-leak-definition]], now updated with
this measurement and a third drift-warning).

## Measurement 2 — prompt size

**Mean 1,303 prompt tokens, range 706–1,899** (arm A). S82's lone emulator reading of 1,401 sat near
the top of that range, not the middle — the spread is the finding, and it tracks menu size and
description length, not anything tunable.

The question "can any of the feed be given back" is **answered in the negative for now**: on the GPU
tier prefill is 15.4 s of a 38.6 s attempt. It is a real cost but not a design constraint, and the
S71-L1 grounding it buys is what the whole feed exists for. This was a CPU-fallback problem.

**A correlation NOT to act on:** across 30 candidates, `corr(prompt tokens, stops named) = −0.49`.
It is confounded — prompt size, menu size and *place character* all move together, effective n is ~10
not 30, and **S79's controlled within-anchor comparison found the opposite** (naming 1.7 → 2.7 when
the menu widened). A between-anchor correlation does not beat a within-anchor experiment. Recorded as
a place effect; the full-menu adoption stands.

## Measurement 3 — the typed-fields A/B: REJECTED

Single variable, same ten anchors, best-of-3 both arms. Arm B fed `address` + `hours` as indented
sub-facts; verified fed (every anchor's address-line count equalled what was available).

| | A | B |
|---|---|---|
| ungrounded numbers | 5 | **3** |
| ungrounded propers | 8 | **6** |
| stops named | 2.1 | **3.0** |
| weather contradiction | 1 | **0** |
| prompt tokens | 1,303 | **1,599 (+23%)** |
| attempt latency | 38.6 s | **55.9 s (+45%)** |
| hit the 400-token cap | 4/30 | **9/30** |
| town in Pip's voice via a street | 1/30 | **4/30** |

**Rejected on the criterion the plan registered in advance:** *"a wash that raises prefill is not a
wash."* The fabrication gains are 5→3 and 8→6 on n=30 — suggestive, not significant. The one sizeable
delta is naming, the axis we are bound not to decide on. Against that, +23% prefill and +45% latency
are consistent and measured.

Three things worth carrying:

- **The truncation is confounded, not a quality regression.** 13 of the 14 non-terminating candidates
  stopped at exactly `gen_tokens = 400` — the `OPENER_MAX_TOKENS` ceiling, which **matches the
  harness's** (checked; not a fourth port gap). Arm B is not written worse, it is written *longer*
  (321 vs 294 mean gen tokens) against a fixed budget.
- **Recitation did NOT happen** — the failure the arm was built to detect. Read in context the fed
  addresses are used as places: *"I walked past Gallows Hill Lane"*, *"the Fine Arts Museum on Nguyen
  Thai Hoc St"*. That is the plan's own definition of *not* recitation ("something Pip walked past").
- **Addresses introduce a street-name route to the town name** — `Fox Glacier Access Rd`,
  `Jl Raya, Amed`. Same accepted-risk class as above, but it is the arm's doing.

⇒ **Arm C, next session: `hours` only.** Address is 62% coverage on this draw and disproportionately
token-expensive (street names and abbreviations fragment badly — the per-field char estimate said
~101 tokens for address+hours, the measured delta was 297). Dropping it removes ~all the cost and all
four street-name leaks, keeping the field that targets S82's open question: does a seasonal condition
survive as a typed field when it demonstrably gets dropped from prose?

## The watch-list, on 10 unseen anchors

| item | result |
|---|---|
| weekday bleed | **0/10** — S82's Deventer defect did not reproduce |
| recited weather figures | **0/10** — the lean block held |
| **contradicts** fed weather | **1/30** — new counter; Zhuhai, "a heavy coat" against a fed 30 °C / feels-like 36 °C |
| detail-stapling weld | **confirmed alive** — Abbots Langley rendered `The Compasses`, a fed *pub*, as "a plastic cup labeled 'The Compasses'" |
| invented dialogue | **confirmed alive** — Zhuhai, *"You're lucky. The legend lives here."* So S80's Madrid case was **not** just junk-fed descriptions |
| invented signage | not observed this draw |

Two new counters were added mid-session (weekday bleed; weather-figure recitation) and a third built
when the read surfaced a failure neither could see (**contradiction** — the complement of recitation).
All are detectors in a throwaway harness, never filters in shipped code ([[feedback-ai-driven-choices]]).

Note the weld and the contradiction both **survived the picker** — `clean` covers leak, termination
and next_day and nothing else, so best-of-N cannot filter them.

## BEST-OF-N IS BUYING LESS THAN IT LOOKS LIKE (input to the rail audit)

| | |
|---|---|
| attempt 0 already clean | **9/10** |
| N rescued an unusable first roll | **1/10** |
| picker chose attempt 0 | 4/10 |

In 9 games the first generation was already structurally fine; in 5 of those the picker still
preferred a later attempt, but on the **naming/brevity tiebreakers** — the axis inside the noise
floor. Strip that and best-of-3 does real work in **one game in ten**, for 116 s of latency.

**A cheaper shape:** generate one, check `clean` in code (leak / termination / next_day are all
mechanical), roll again only on failure ⇒ ~43 s average instead of 116 s, with the safety net exactly
where it earns its keep, and it adapts if a future draw is worse. The cost is that it makes the pick
order-dependent, which is precisely why S81 removed the early break — a real trade, not a free win.
**Not actioned:** N=3 stays for now (user), and this belongs to the rail audit.

## Instrument corrections made mid-read

Recorded because each would have produced a false finding, and two were caught only by reading the
prose rather than the counters:

1. **Address recitation over-counted** — a listing whose `address` is the bare town "Washington"
   matched the fed trail *name*. Fixed: an address that is part of a handed name cannot be evidence.
2. **Then under-counted** — exact-string matching missed partial use. Token-level matching found 12,
   but reading them in context showed they are natural place references, not recitation. The honest
   answer was neither 0 nor 12.
3. **Picked-only vs all-candidate** — see Measurement 1.

Two shell-script bugs also produced false reports and are worth the memory: `grep` under `set -e` /
`set -o pipefail` (a legitimate zero-match, and `grep -q` SIGPIPE-ing its upstream, both read as
failure), and `adb shell` merging device stderr into local stdout. The teardown script reported the
app removed **while it was still installed** — the device was verified clean independently afterwards.

## Verified

- **208 unit tests green** (was 202) · `assembleDebug -PwendOpencl` clean · installed and run on real
  hardware on the GPU tier.
- **Device restored**: app, sideloaded GGUF and external app data all removed and independently
  verified absent; the maintainer's four other `uk.co.zlurgg.*` apps untouched (they share the prefix —
  teardown must name the exact package, never a glob).
- All 20 records + the anchor file pulled to `docs/test-results/session-83/` **before** teardown.

## Owed / carried

- **Arm C (`hours` only)** — next session.
- **A second draw of arm A** would let us measure *our own* between-draw noise floor rather than
  inheriting S77's ~20pp from host-side infrastructure. Cheap; the baseline-batch button does it.
- **Shipped-N is a separate decision from measurement-N** — 116 s of loading screen is a product
  question, not a read question.
- The rail audit; the clue design (S84); Phase 3, the ladder.
