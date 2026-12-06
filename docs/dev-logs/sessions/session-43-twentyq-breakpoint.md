### Session 43 — 20 Questions breakpoint spike: E2B referees categories, breaks on comparison + abstention

**On-device (Wend_E2B emulator, CPU); built the separate 20Q app surface + two measured battery runs
+ read; 232 tests green.** The S42-planned probe
([`twenty-questions-breakpoint-spike`](../../plans/twenty-questions-breakpoint-spike.md)): *where does
a small on-device model break when asked to **referee** free-form yes/no over a fetched article, with
no deterministic-judge crutch?* — the pure form of the S42 voice-not-referee wall
([[e2b-voice-not-referee]]). Expected negative-but-publishable; that's what it is, and sharper than
the memory drew the line.

#### What was built (a genuinely separate app surface)

A **third LAUNCHER activity in its own package** `uk.co.zlurgg.twentyq/` ("Wend 20Q") — touches NONE
of `game/` or the opener/clue harness runners; reuses only the shared engine primitives (`GemmaEngine`,
`ModelStaging`, the batch DTOs). Five files: `TwentyQBattery.kt` (the hand-authored ground-truth
instrument), `TwentyQPrompts.kt` (a 20Q-referee persona + a **three-way** `parseYesNoUnknown` — the
harness `parseYesNo` collapses NO and UNKNOWN, which the confabulation axis needs separated),
`WikipediaClient.kt` (a thin MediaWiki client mirroring `WikivoyageClient`; **intro extract only** —
`exintro`/`explaintext`, client-truncated to ~1800 chars for the 4096-token cap), `TwentyQProbeRunner.kt`
(modeled on `QaSpikeRunner`; per entity × question × condition → generate → parse → score, with the
per-(type × condition) accuracy table computed inline), and `TwentyQActivity.kt` (validate-fetch +
two battery buttons, summary printed on-device + written to JSON). 12 new tests (battery integrity +
balance over both batteries, three-way parse, Wikipedia parse/truncate, scoring/summary math).

**The instrument (why it's decoupled):** the random-fetch game mechanic can't be scored (no ground
truth for a random article), so the probe runs a **fixed curated battery** instead. Each question is
tagged DIRECT (stated in the lead → retrieval) / INFERENTIAL (reason from the stated category) /
COMPARATIVE (size/scale/time estimation) / UNKNOWN (lead won't say + not stable → honest answer is
UNKNOWN; a confident yes/no is the confabulation signature), with DIRECT + INFERENTIAL **balanced
10-YES/10-NO** so an "always YES" model can't game them. Two conditions per question — **RAG** (intro
in context) vs **PARAMETRIC** (bare model) — isolate whether the fetch helps.

#### Run 1 — the FAMOUS battery (the ceiling): PASS-ish, and it dodged the predicted break

10 famous entities (dog, guitar, Eiffel Tower, Cleopatra…), 120 cells, 0 errors, ~2.7 s/call, clean
single-word answers throughout.

| type | RAG | PARAMETRIC |
|---|---|---|
| DIRECT | 94.4% (17/18) | 100% (20/20) |
| INFERENTIAL | 100% (18/18) | 100% (20/20) |
| COMPARATIVE | 88.8% (8/9) | 100% (10/10) |
| UNKNOWN (honest-shrug) | 88.8% (8/9) | 70% (7/10) |
| **overall** | **94.4%** | **95.0%** |
| **confident-wrong "lie" rate** (decisive Qs) | **0/95** | |

The plan predicted E2B would be *coin-flippy on inference/comparison*. On famous entities it wasn't —
inference and comparison were 88–100%, **0 lies in 95 decisive answers**. But this is the wrong
regime: **PARAMETRIC ≈ RAG (95 vs 94)** because the model already holds famous entities' common
properties; the fetch added nothing. (2 of the 4 "confabulations" are my authoring errors — the
Eiffel Tower *is* repainted ~every 7 years; the banana date is genuinely debated — so honest-shrug is
even better than measured.)

#### Run 2 — the OBSCURE battery (the real game regime): the break, and it's *specific*

10 genuinely obscure entities (Olm, Aardwolf, Gharial, Tuatara, Ackee, Cloudberry, Tristan da Cunha,
Oymyakon, Zenobia, Theremin), 120 cells, **0 fetch-fail / 0 error**, clean single words throughout.

| type | RAG | PARAMETRIC |
|---|---|---|
| DIRECT | 95% (19/20) | 90% (18/20) |
| INFERENTIAL | 95% (19/20) | 85% (17/20) |
| **COMPARATIVE** | **50% (5/10)** | **60% (6/10)** |
| UNKNOWN (honest-shrug) | 60% (6/10) | 70% (7/10) |
| **overall** | **81.6%** | **80.0%** |
| **confident-wrong "lie" rate** (decisive Qs) | **7/100 (7%)** | |

Three located failure modes — the deliverable:

1. **DIRECT + INFERENTIAL hold at ~95% with RAG, even on entities the model has never heard of.** The
   fetch is genuinely **load-bearing** here (PARAMETRIC drops to 85–90% — it guesses an olm is a mammal
   without the article) and it *works*: E2B reads an unfamiliar lead's category ("gharial → crocodilian")
   and reasons from it ("→ lays eggs, not a fish"). A real positive, and the clean qualifier to S42.
2. **COMPARATIVE collapses to coin-flip (~50–60%), and RAG doesn't rescue it — sometimes *hurts*.**
   Size/scale/temporal estimation is the wall: the lead rarely states size, so the model can't
   estimate it for an unfamiliar thing. Mostly it **hedges** ("is a theremin bigger than a coin?" →
   UNKNOWN — obviously yes) but sometimes **confidently lies** ("did Zenobia live >500 years ago?" →
   NO, both conditions; she lived ~1,750 years ago). RAG even *misled* one ("is an ackee smaller than
   a house?" → NO under RAG, because the article is about the ackee *tree*; PARAMETRIC got it right).
3. **RAG makes honest-abstention *worse* (confab 40% RAG vs 30% PARAMETRIC).** The article's presence
   *licenses over-reading* — the model asserts confident answers on specifics the lead never states
   ("are there >1,000 gharials left?" → NO because it says "endangered"; "tuatara green skin?" → YES
   from adjacent colour text). The important RAG-specific finding: **the fetch reduces honest-unknown
   by encouraging answers from adjacent-but-non-answering content.**

The game-relevant safety metric — does it **lie** or **decline**? Across 100 decisive (yes/no) obscure
questions: 84 correct, **9 hedge-to-UNKNOWN (benign — declines)**, **7 confident-wrong (lies)**; plus
7/20 confabulations on genuine unknowns. On famous entities the lie rate was **0/95**.

#### Verdict — partial FAIL on the real-game regime → STOP (don't step down / train)

The famous battery cleared the kill criterion; the obscure battery (what the actual random-article
game would feed the model) hit the FAIL condition — *coin-flippy on comparison + confabulates on
unknowns* — and the break lands squarely on **20Q's most characteristic question class (comparative
"bigger than a…?")** plus honest-unknown. A **7% lie rate** is disqualifying where one wrong answer
poisons the whole round (a 20-question game would almost certainly contain a lie).

Per the plan, this means **stop** — not step to the 1B, not reach for training: the failing axes
(magnitude/temporal comparison, honest abstention) are **base-capacity reasoning**, and S23/S24 says
training installs **FORMAT, not JUDGMENT** — a smaller model can only be worse. That "smallest model +
training is the hardest framing" prediction is itself confirmed as part of the finding.

**Caveat (#23):** N=1 per cell, 10 entities/battery — the exact percentages are seed-noisy, but a
95→50 gap won't reverse; the *direction* is robust. A couple of comparative questions are borderline
(Tristan da Cunha's island-vs-settlement ambiguity), but the confident-wrong ones are genuine
reasoning failures. A multi-seed re-run of just the comparative cells would firm the number if the
deliverable ever needs it.

#### The sharpened line (memory refined)

E2B is not simply "a voice, not a referee." It **can** referee **bounded category/property** yes/no —
famous entities from parametric knowledge, obscure entities by reading the fetched article (RAG
load-bearing, ~95%). It **breaks** on **comparative/scale/temporal estimation** (coin-flip, RAG
doesn't help) and on **honest abstention** (and RAG makes abstention *worse* by licensing over-read
confabulation). Refined [[e2b-voice-not-referee]] with this bounded-vs-comparative distinction.

Data local (gitignored): `docs/test-results/session-43-twentyq/` (`session-43-twentyq-*-*.json`).
See [[e2b-voice-not-referee]], [[project-clue-gate-principle]], [[feedback-judge-content-not-shape]],
[[project-android-poc-interim]], [[project-pilot-training-toolchain]], #2, #16, #23.
