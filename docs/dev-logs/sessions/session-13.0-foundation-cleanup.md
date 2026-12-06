# Session 13.0 — Foundation cleanup: scorer measures, doesn't enforce

The codebase had quietly accumulated three eras of code. Probes 1–3 (Gemma 3 1B) earned the hardcoded banned-phrase lists, length-band rejection, char-substring loop detection, and the eight `MessageType` shapes. Probes 4–5 (Gemma 4 E2B + prompts that absorb most of those reflexes) made many of the 1B-era rules redundant but layered new structure on top of them. Probes 5c–5g (two-stage opener, lens viability gate, purpose-framing) introduced architectural changes that, per principle #17, dissolved entire failure classes the earlier rules were guarding against.

The result was a 2,800-line harness where the live surface (3 buttons in `HarnessScreen`) routed through two runners (`TwoStageOpenerRunner`, `GatedClueCellRunner`) that called scorers carrying hardcoded blocklists for failure modes the prompts themselves now suppress. The picker had seven sort dimensions; only two were structural. The `PostProcessor` had a sole live caller — `firstThreeWords` for the picker's cross-day staleness signal — and the staleness signal hadn't been load-bearing since the investigation stopped running cross-day batches.

The session was a four-block cleanup under one rule: **strip what's hardcoded against model output; keep what's structural.** Net: ~3,400 lines deleted across 22 files; 4 commits; 150 tests green.

## Why now

Two trigger conditions converged this session.

First, the Probe 5h close (Session 12.7) gave the cleanest snapshot of the investigation so far — 48/48 novel, 0/48 4a, 0/48 4b, 0/48 opener regurgitation, Kawag-j1 verbatim エビスや recovered. The Session 13a handover (guess-game UI) was queued and would be the first product-shaped code path; building it on top of a 2,800-line harness most of which was dead probe scaffolding would invite the wrong engineering bar to leak into the product code.

Second, the user named the underlying objection while planning Session 13a: *we can't use the Overpass API freely if we don't trust the model to be able to work in a location we've not vetted*. The implicit framing was that hardcoded blocklists (`COMMON_NON_LANDMARKS`, `breaksByAnchor` per-anchor incoherence patterns, scorer banned-phrase enforcement) are a scaling dead-end — the UK seed list alone is 50–100 anchors; covering arbitrary world locations with anchor-specific allowlists doesn't work. The handover's planned *"extend `COMMON_NON_LANDMARKS` with more strings"* (personal names, dish modifiers, quoted content) is the same shape as the wrong direction.

The two converged into a session-shape decision: rather than building 13a on top of accumulated cruft, do the foundation cleanup first.

## What was kept vs deleted

The structural keepers and the deleted scaffolding map almost cleanly onto principle #17. The pattern: every rule that fired on string content of the model's output went; every rule that fired on output *shape* stayed.

### Kept (structural)

| Component | Why it stays |
|---|---|
| 5-gram loop detector | Whitespace-window structural check. Caught the Session 2 "as I watched as I watched..." reflex; will catch any future analogue. |
| Char-substring loop detector | Whitespace-independent structural check. Caught the Session 4 Kawaguchiko `-mura-` sub-token loop the 5-gram check missed. |
| Menu-mention check | Constrained-RAG enforcement (principle #2). The opener has to touch real OSM ground truth; this is what makes the model a narrator rather than a knowledge source. |
| `OPENER_PLANNER` plan-stage gate (`MIN_PLAN_PICKS = 2`) | Two-stage opener structural constraint (principle #17 *positive* — the new architecture that earned the deletion of older rules). |
| `LENS_VIABILITY_GATE` | Same pattern at the clue layer (principle #18). |
| `Leak4a` anchor-name echo counter | Pure-structural — counts anchor token occurrences. |
| `Leak4b` proper-noun detector | Made pure-structural this session — see below. |
| `openerRegurgitated` 30-word contiguous overlap | Structural detection of the 11.7 sample-4 failure mode. |

### Deleted

| Component | Why it goes | Principle |
|---|---|---|
| `BatchRunner` + `MatrixSpec`/`BatchResult`/`BatchSample` types | Pre-12.5 single-shot runner; no live probe uses it. Last reached Probe 4 (Session 11). | Dead code. |
| `ClueCellRunner` (pre-gate) | Superseded by `GatedClueCellRunner` (Session 12.6). | Dead code. |
| 7 of 8 `MessageType` shapes (`POSTCARD` survived briefly until its only consumer `buildUserMessage` was also deleted) | Probe 2 rotation. Closed at Session 9. | Dead code. |
| `BASE` / `WATCHER` / `FORAGER` / `WALKER` / `BARE_BASELINE` personas + `probe3Prompt` | Probes 1–3 + Session 11.5 diagnostic. The live opener path is `GUESS_OPENER` + `OPENER_PLANNER`; clue rounds use `CLUE_VOICE` + `LENS_VIABILITY_GATE`. | Dead code. |
| 11 closed-probe `PROMPT_STRATEGY_*` constants | Only the 4 referenced by live runners survive. | Dead code. |
| `HARD_BANNED_PHRASES` + `SOFT_BANNED_PHRASES` (in `Scorer.kt`) | Session 11.5 confirmed the conceit clause in `GUESS_OPENER` + `CLUE_VOICE` suppresses `imagined` / `dreamed` / `as an AI` at E2B scale. The blocklist was guarding a failure mode the prompts already handle. | #17 |
| Length-band rejection (`withinLengthBand`, `DEFAULT_LENGTH_LO/HI`, `CLUE_CELL_LENGTH_LO/HI`) | 1B-era 150–300 / 10–80 word floors. At E2B the writer asks 150–280 with structural pre-trim; the band hasn't rejected anything load-bearing since Probe 4. `wordCount` survives as an observational field. | #17 |
| `COMMON_NON_LANDMARKS` allowlist | The classic don't-scale hardcoding. Pronouns + 13 languages + 6 scripts patching `Leak4b` false positives on a metric that doesn't gate output. The next round of false positives (personal names, dish modifiers, quoted content) would have extended the list arbitrarily. | #22 |
| `breaksByAnchor` 5-anchor incoherence blocklist | Marrakech bans ski racks; London bans palm trees; Venice bans desert; etc. 5 anchors covered; UK seed list alone is 50–100. The check was observational only (set a flag in the JSON, no runtime effect) but the asymmetric measurement (every uncovered anchor auto-OK) is methodology bug, not just bloat. | #22 |
| `CoherenceFlag` enum + `scoreCoherence` | Carrying the `breaksByAnchor` output. Useless without it. | Cascade. |
| Picker dimensions: `OUT_OF_BAND`, `HARD_BANNED`, `STALE`, `SOFT_BANNED` | All four were content-string gates or were tied to deleted components. Picker collapses from 7 dimensions to 3: `LOOP` (structural) + `NO_MENU` (constrained-RAG) + `lengthDistance` (tiebreak). | #22 |
| `firstThreeWords` + the cross-day staleness wiring | Investigation doesn't run cross-day batches; the staleness signal is product-shaped (Wend would care) but not investigation-load-bearing. | Scope. |
| `PostProcessor` (whole file) | Sole live caller was `firstThreeWords`. With that gone, `PostProcessor` was orphaned. The intro-strip regexes (`Okay! Here's my postcard`) were 1B-era; the 320-word trim was the 1B 150–300 ask's hard cap. Neither fires at E2B. | #17 cascade. |
| `MODEL_PATH_GEMMA_3_1B` const + `session-5-fixture.json` (assets + test resources) | Gemma 3 era. User stated "we won't be using that whatever happens in the future." | Per session brief. |
| `MenuFixtureTest` + `FixtureReplayFetcherTest` | Both bound to the deleted Gemma 3 fixture and asserted Session 5-specific counts. The `FixtureReplayFetcher` itself is exercised live every probe run; the test surface was redundant. | Cascade. |
| `PromptsTest` Probe 1–3 assertions (`buildUserMessage` byte-identity, `messageTypeFor`, `messageTypeForProbe3`, `PROBE3_SHAPES`, `Persona.BASE` byte-identity) | Reproducibility tests for closed probes. | Dead code. |

The pure-structural `Leak4b` refactor is the substantial behaviour change. Previously the detector excluded an allowlist of capitalised tokens (`I`, `Then`, `Pip`, languages, scripts). Now any non-sentence-initial capitalised proper noun (or multi-word capitalised span) that isn't in the menu and isn't part of the anchor label flags as `NAMED_LANDMARK`. The behaviour is noisier — "I saw Japanese characters" now flags where it previously didn't — but it's honest. The scorer records the observation; downstream readers (the dev, the eval scripts) interpret. This is the methodology shift #22 captures.

## What didn't get done

Two pieces from the dead-session.md scope didn't land this session, both deliberately deferred:

1. **Re-run Probe 5h through the simplified framework.** Would confirm zero regression and produce a comparison snapshot for the writeup. Requires emulator + model load + ~15 min wall-clock. Slot into Session 13 close once the 13a UI work has emulator time scheduled anyway.
2. **Python evaluator updates.** `tools/clue_cell_eval.py` reads `withinLengthBand` and `coherenceFlag` from the batch JSON. Until a 13a-era batch is regenerated against the new ScorerBlock schema, the older batch files on disk still carry those fields — so the evaluator still works against historical data and can be updated when the first post-13a batch is written.

Both are honest small-scope follow-ups, not regressions. The framework code is internally consistent — the JSON shape change is downstream-of-this-session work.

## The four blocks (commit-by-commit)

| Block | Commit | Net | What |
|---|---|---|---|
| 1 + 1-extra | `c9c3213` | −2,690 / +185 | Dead-code purge + Gemma 3 1B removal |
| 2 + 3 | `1430b69` | −709 / +142 | Scorers become observational; picker collapses 7 → 3 dims |
| 4 | `fd0c417` | −235 | Delete orphaned `PostProcessor` |
| 5 (this entry) | (this commit) | — | Documentation |

## Methodology principle #22 (new)

**Scorer measures; the prompt enforces.** At small-model scale with prompts that absorb the prior failure mode, framework-side content-string gates earned against pre-prompt-suppression failures can be safely promoted to observational fields. The split: structural detectors (loop, length, menu-mention) carry no string content and stay enforcing. Content-string gates (banned-phrase lists, blocklists, anchor-specific incoherence patterns, allowlists) get demoted to logged observations the framework records but doesn't act on. The architecture that earned the deletion — direct prompt suppression (#10) + two-stage planner/writer (#17) + lens viability gate (#18) + purpose-framing (#19) — must already be in place; #22 is the cleanup that follows once the new floor is real.

Two corollaries:

- **Hardcoded allowlists scale into walls.** `COMMON_NON_LANDMARKS` patched false positives lens-by-lens (pronouns, then languages, then scripts; next on the handover's list was personal names + dish modifiers + quoted content). Each extension makes the list less principled. The exit is to make the metric pure-structural and accept that the qualitative read is what filters false positives — already named in principle #14.
- **Asymmetric measurement is methodology bug, not just bloat.** `breaksByAnchor` covered 5 anchors; every uncovered anchor reported `coherenceFlag = OK` by default. We were comparing covered vs uncovered cells without realising they used different metrics. Symmetric absence (delete the check) is honest; partial coverage is misleading.

The new principle goes onto the methodology-principles backbone alongside #14 and #17 — those three sit together as the small-model-framework-design triad: scorer-novel ≠ user-extractable (#14), audit constraints against new architecture (#17), framework measures don't enforce at this scale (#22).

## Regression check — Probe 5h re-run against the simplified framework

Re-ran the `Run Probe 5h` button at session close: same emulator, same v4 opener fixture, same prompts, same `seedOffset=288`. Pulled the new batch JSON and diffed cell-by-cell against the canonical Session 12.7 result (`session-12.7-batch-probe-5h-clue-cells-v8-20260613-0729.json`).

| Check | Result |
|---|---|
| Cells generated | 48 / 48 (same) |
| `response_text` byte-identical | **48 / 48** |
| Gate `lens_was_viable = false` cells | same 3 (London-j4 Architect, Kawag-j1 Architect, Kawag-j2 Forager) |
| Errors | 0 / 0 |
| `leak_4b` flips NONE → NAMED_LANDMARK | 2 |
| `leak_4b` flips NAMED_LANDMARK → NONE | 0 |

The 2 metric flips both fall on Linguist cells flagging the literal word `"Japanese"`: Kawag-j1 (*"I saw a sign with Japanese characters. … It read: エビスや."*) and Kawag-j2 (*"…looked like Japanese script"*). Kawag-j1 is the canonical Probe 5h recovery — verbatim エビスや intact; only the metric moved. Both responses are excellent clues; the flag is the honest output of the new pure-structural detector. The pre-13.0 `COMMON_NON_LANDMARKS` allowlist included `"japanese"` to suppress exactly this case; that allowlist was the deletion #22 covers.

Two things this confirms:

1. **The simplification did not touch the generation path.** 48 generator inferences + 16 gate inferences (= 64 total) all returned bit-identical text. The Block 2/3 changes are scorer-side only; the model loop is unaffected.
2. **Principle #22 in practice.** The framework now records `Leak4b = NAMED_LANDMARK` on cells where the output is *good but contains a non-menu/non-anchor proper noun*. The downstream eval interprets — a script that filters out language names can do so without the framework hardcoding the policy. Honest noise beats opaque suppression.

The new batch (`session-12.7-batch-probe-5h-clue-cells-v8-20260613-1732.json`) is preserved as the post-13.0 evidence snapshot.

## What this enables

- **Session 13a can be built on a 1,200-line harness instead of a 2,800-line one.** Every persona / prompt / runner / scorer / picker / batch type in the codebase is now load-bearing for the live model loop. Reading the harness for the first time, a new dev sees only what the current probe runs.
- **Adding any anchor to the world (post-UK) needs no per-anchor scorer tuning.** The framework no longer encodes anchor-specific assumptions; the model + prompt handle locale-fit, and the scorer records what it sees.
- **Future probe additions don't accumulate dead PROMPT_STRATEGY constants.** The pattern was to keep them indefinitely "in case bisect needs them"; git history is the actual answer.
