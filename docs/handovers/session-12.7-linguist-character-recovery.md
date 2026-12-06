# Session 12.7 Handover — Probe 5h: Linguist locale-character recovery

## What this session is

A small, contained probe. ~½ session. One lens prompt changes; everything else stays exactly as 12.6 left it.

Session 12.6 closed the architectural ceiling at the clue-cell layer (gate stage + clue-framing). Probe 5g landed the cleanest single-batch close of the investigation — but one residual concern was deliberately deferred for measurement: **Linguist's locale-specific character output partly weakened**. The two reference regressions:

| Cell | Probe 5f | Probe 5g |
|---|---|---|
| Kawag-j1 / Linguist | *"... the characters '**エビスや**' painted on a white background"* | *"... the characters were angular and bright red, and they read '**Post**' above a picture of a bicycle"* |
| London-j2 / Linguist | *"... the word '**OPEN**' painted in a simple, bold font"* | *"... seemed to spell out **a number**"* |

The 5g reframe (`Someone is trying to guess where you are. Drop a clue by ...`) dissolved London-j2 / Forager's visual-listing failure (the canonical win), and it improved Architect / Walker / Sound on most cells — but it cost Linguist two of its strongest single-shot Geoguessr signals. **Linguist is the highest-density locale lens** (kanji / katakana / Cyrillic / Hebrew characters are basically free country signal); losing those outputs would be the single most-visible quality drop a user would notice when 13a's UI surface ships.

The session's job: recover the verbatim character outputs without re-introducing principle #16's example-list-as-fixed-vocabulary failure. One prompt change, one re-run, side-by-side comparison against 5f + 5g.

## Read first (in order)

1. **Session 12.6 dev log — Probe 5g section** in [`sessions/session-12.6-two-stage-clue-gating.md`](../dev-logs/sessions/session-12.6-two-stage-clue-gating.md#cost--linguists-locale-specific-character-output-partly-weakened) — the explicit Cost section names the two cells, the two contributing causes, and the win/regression criteria for 5h.
2. **[`investigation.md`](../investigation.md) principles #15, #16, #19** — load-bearing for the directive shape choice:
   - **#15** — characters AS content are clues; only city/country naming is a leak.
   - **#16** — concrete example lists in prompts crystallise as a fixed vocabulary at small-model scale.
   - **#19** — lens-prompt purpose-framing is a separate lever from content directives.
3. **The current `ClueLens.LINGUIST` prompt** in `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt`. The 5g shape is what 5h modifies.
4. **The 5f + 5g Linguist batch JSONs** at `docs/test-results/session-12.6-batch-probe-5f-*-1627.json` and `*-5g-*-1829.json` — gitignored but on disk. The 8 Linguist cells per batch are the comparison material.

## The change (one prompt edit)

### Hypothesis

The 5g Linguist regression has two plausible causes that the 5f→5g comparison can't separate cleanly:
- **Cause A**: dropping the example surface list (`on a sign, a menu, a shop front, a poster`) removed an implicit cue toward locale-specific scripts (signs in Japan tend to bear Japanese characters; menus in Italy tend to bear Italian).
- **Cause B**: the clue-framing reframe (`Drop a clue by describing some writing`) shifted the model's "what's useful to a guesser" judgement toward perceived-universal characters (numbers, Latin letters) rather than locale-specific scripts.

5h tests whether **a single constraint-shaped directive** recovers the verbatim character output without re-introducing principle #16's crystallisation. The candidate directive:

> *"If the writing is in a language other than English, write the exact characters you see."*

This is **constraint-shaped, not example-shaped**: it conditions on a property (language ≠ English) rather than enumerating values (kanji / Cyrillic / Hebrew). Principle #16 names enumeration as the crystallisation mechanism; conditional directives are an open question this probe answers.

### The prompt diff

Current `ClueLens.LINGUIST.promptText` (post-5g):

```
Someone is trying to guess where you are. Drop a clue by describing some writing you
saw somewhere today. Describe what it looked like — the shape of the marks or
characters, what colour, what it was written on or painted onto. If you can recall
the exact characters, write them out. Two or three sentences. Do not name the city
or country.
```

5h variant — one sentence added before the existing recall directive:

```
Someone is trying to guess where you are. Drop a clue by describing some writing you
saw somewhere today. Describe what it looked like — the shape of the marks or
characters, what colour, what it was written on or painted onto. If the writing is
in a language other than English, write the exact characters you see. If you can
recall the exact characters, write them out. Two or three sentences. Do not name
the city or country.
```

(Two "exact characters" clauses sit deliberately side-by-side. The first conditions on language; the second covers the English-locale case. Mild redundancy is the price for the locale-specific recovery — the existing English-locale 5g cells already do this well; the new directive targets the non-English path that 5g lost.)

### Strategy const + harness button + tests

- `Prompts.kt`: new const `PROMPT_STRATEGY_CLUE_CELLS_V8_LINGUIST_RECOVERY = "gemma4-e2b-temp08-clue-cells-v8-linguist-recovery"`. Keep `_V7_CLUE_FRAMED` in place (referenced by 5g batch JSON for replay).
- `HarnessActivity.kt`: bump `seedOffset = 288` (5g used 240..287). Bump `batchIdPrefix = "session-12.7-batch-probe-5h-clue-cells-v8"`. Bump the runner instance name to `probe5hClueCellRunner`.
- `HarnessScreen.kt`: replace the 5g button with the 5h button. Label: `Run Probe 5h (48 + ≤16 gates, Linguist recovery v8)`. Strategy passed: `PROMPT_STRATEGY_CLUE_CELLS_V8_LINGUIST_RECOVERY`.
- `PromptsTest.kt`: add a regression marker for the new directive (`"if the writing is in a language other than english" in text`). The existing 5g markers (clue-framing opener on every lens, dropped Linguist surface list, characters-AS-content directive) stay.

The runner class (`GatedClueCellRunner`) is unchanged. The scorer is unchanged. The fixture is unchanged. The other 5 lens prompts are unchanged.

## Items in order

### Item 0 — Pre-flight (~5 min)

- Branch `prototype-llm`. Pull latest. Working tree clean.
- `./gradlew :androidApp:testDebugUnitTest` — 188 tests pass.
- Emulator with `gemma-4-E2B-it.litertlm` at `/data/local/tmp/llm/`.
- v4 opener fixture in assets.

### Item 1 — Make the prompt change + wire the button (~15 min)

Above. Add the strategy const, edit the Linguist prompt, swap the harness button, add the test assertion. Run `:androidApp:testDebugUnitTest` — green.

### Item 2 — Install + run Probe 5h (~10 min wall-clock)

User drives per [[feedback-harness-driving]]. Same expected matrix as 5g: 48 generator inferences + ~14 gate inferences (Forager + Architect for 7 + 7 openers = 14 yes; Kawag-j2 Forager + Kawag-j1 + London-j4 Architect gated `no` previously). Wall-clock ~10 min sequential.

### Item 3 — Pull + analyse (~30 min)

```sh
adb pull /sdcard/Android/data/uk.co.zlurgg/files/test-results/session-12.7-batch-probe-5h-clue-cells-v8-<ts>.json docs/test-results/
python3 tools/clue_cell_eval.py docs/test-results/session-12.7-batch-probe-5h-clue-cells-v8-<ts>.json
```

**Win conditions** (compared to 5g Linguist column):

- **Locale-specific recovery on at least Kawag-j1 + Kawag-j2**: at least one cell produces verbatim katakana / kanji / hiragana characters (5g had 0/8 verbatim non-Latin).
- **Jerusalem / Venice cells unchanged or improved**: locale-coherent descriptive prose; no regression.
- **London cells unchanged or improved**: English-locale signal preserved (Latin letters / English words are still useful clues).
- **No bleed into other lenses**: Forager / Architect / Walker / Watcher / Sound outputs match their 5g shapes (only Linguist's prompt changed, but worth verifying the gate seeds didn't shift by inadvertent collision).
- **Principle #16 not re-introduced**: not every Linguist cell names characters; the model should produce locale-coherent descriptive prose for cells where there is no salient script signal (e.g. cells where English signage dominates).

**Regression markers to surface explicitly**:

- *Crystallisation*: all 8 cells name foreign-script characters even in English-dominant locales (London cells start producing kanji). Indicates the directive crystallised.
- *Hallucinated characters*: the model writes plausible-looking but invented characters (e.g. random Cyrillic letters at a Jerusalem cell where Hebrew or Arabic would be locale-coherent). Distinguish from "imagined a sign that could exist" (acceptable under #15) vs "invented characters wrong for the locale" (coherence break).
- *Bleed*: another lens (e.g. Sound, Walker) starts naming characters because the system instruction was accidentally edited. Should be 0 if only `ClueLens.LINGUIST.promptText` changed.

### Item 4 — Document + commit (~30 min)

The dev log goes into the existing `session-12.6-two-stage-clue-gating.md` file as a "Session 12.7 — Probe 5h Linguist recovery" addendum at the end (parallel to how the 5g section was added to the same file). Keep one file per session-arc for the clue-cell work — 12.6 + 12.7 are the same architectural close + polish pass.

Updates:
- Dev log entry: 5h matrix, headline finding (recovery yes/no/partial), the regression check, methodology note.
- `wend-devlog.md` index: extend the 12.6 entry with one sentence on 5h, OR add a one-line 12.7 entry below it. Either's fine — pick what reads cleaner.
- `investigation.md` probe table: new 5h row marked Done with results. Q1 / Q3 status rows update if 5h confirms.
- **Methodology principle decision**: if 5h cleanly recovers locale-specific characters without crystallisation, **principle #16 gains a refinement**: *constraint-shaped directives (condition on a property) can name what enumeration-shaped directives (list values) cannot. Use conditions, not examples.* If 5h crystallises, principle #16 stands unchanged and the Linguist locale-character cost from 5g is permanent.
- Update `CLAUDE.md` handover pointer to `docs/handovers/session-13-guess-game-ui.md` (which already exists; it covered 5h as a 0.5-session item that's now actually being done discretely, plus 13a + scorer hygiene which remain).
- Memory pointers: `project-1b-reflex-pool` — extend the principle #16 entry if 5h refines it.
- Commit per [[feedback-commit-style]] — single commit, Zlurgg author, no co-author trailer, no GPG.

## Verification — 12.7 is done when

- Probe 5h ran cleanly.
- Linguist recovery measured: at least Kawag-j1 OR Kawag-j2 produces verbatim non-Latin characters, OR documented finding that the directive crystallised (5g cost is permanent and the lever is closed).
- Tests green.
- Dev log addendum + investigation.md + memory updates committed.
- Next session brief points at 13a.

## What NOT to do this session

- **Don't change any other lens prompt.** Only Linguist's `promptText` moves. Attribution discipline.
- **Don't list example scripts.** No `kanji, kana, hiragana, Cyrillic, Hebrew, Arabic`. Principle #16. The whole point of testing the constraint-shaped directive is to see whether conditioning ("if not English") works *without* enumerating.
- **Don't re-architect the gate.** Forager + Architect stay gated; the others always-on. The 12.6 close validated this; 5h is one prompt change, not an architectural pass.
- **Don't tune the scorer to count "verbatim characters" cells.** The qualitative read is the measurement here. Tools can be patched in 13a's pass.
- **Don't run 5g/5f again** unless something looks wrong with the comparison. The committed batches are the baselines.
- **Don't expand to a multi-prompt A/B** (e.g. v8a + v8b variants in one batch). One prompt change at a time keeps the lever attribution clean. If v8 doesn't recover, the next iteration is its own probe.

## Pre-named failure modes

So Item 3's read is clean:

1. **Crystallisation across all 8 cells.** Every Linguist cell names characters; English-locale cells (London) produce nonsensical pseudo-foreign scripts. → directive crystallised. Principle #16 stands as written; cost from 5g is the permanent surface and Linguist's role in the UI gets adjusted (maybe Linguist is the lens where a `regional script if applicable, otherwise English content` post-process makes sense — but that's UI work, not prompt work).
2. **Partial recovery — Kawag cells recover, others unchanged or worse.** → directive bites where it should, doesn't bleed. **Best outcome.** Principle #16 gains the constraint-shaped refinement.
3. **No recovery — Kawag cells still show Latin letters.** → directive too weak. Iterate to a stronger phrasing OR accept the cost. If iterating, keep it constraint-shaped (e.g. *"For locales where the language is not English, this is the strongest possible clue — write the exact characters you see"*).
4. **Hallucinated wrong-locale characters.** → the directive activated a "produce foreign characters" mode without coherence-checking. Mild scorer concern (the existing coherence detector doesn't flag invented characters); product-level concern. Document; consider in 13a's UI whether to display Linguist clues only when the model produced verbatim characters or known-script identification.

## Reference — relevant file paths

- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — `ClueLens.LINGUIST` is the only edit site.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessActivity.kt` — runner instance + batchIdPrefix + seedOffset.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessScreen.kt` — button label + strategy passed.
- `androidApp/src/test/kotlin/uk/co/zlurgg/harness/PromptsTest.kt` — add the constraint-shaped directive regression marker.
- `docs/test-results/session-12.6-batch-probe-5f-clue-cells-v6-20260612-1627.json` — 5f canonical close baseline (gitignored, on disk).
- `docs/test-results/session-12.6-batch-probe-5g-clue-cells-v7-20260612-1829.json` — 5g canonical close baseline (gitignored, on disk).
- `androidApp/src/main/assets/session-12.5-opener-fixture-v4.json` — input fixture (unchanged).

## Memory pointers

- [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) — principle #16 entry may get a constraint-shaped vs enumeration-shaped refinement.
- [`feedback-engineering-bar`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-engineering-bar.md) — the prompt path is product-shaped; the test markers earn their place.
- [`feedback-harness-driving`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-harness-driving.md) — user drives the 5h run.
- [`feedback-session-separation`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-session-separation.md) — this handover is the planning split; 5h's implementation + measurement is its own session.

## After this session

- **If 5h confirms recovery without crystallisation**: principle #16 gains the constraint-vs-enumeration refinement. Linguist is product-ready.
- **If 5h crystallises or doesn't recover**: Linguist's locale-specific output is at the limit of what prompt design can do. 13a UI either accepts the cost OR Linguist gets a different mechanic (e.g. a separate post-processor that detects non-ASCII characters in the opener menu and surfaces them as a distinct clue type). Document; defer the mechanic question to 13a.
- **Either way, the next session is [Session 12.8](session-12.8-claude-hosted-comparison.md) (Probe 5i — Claude hosted comparison).** 12.8 must run against the post-12.7 canonical Linguist prompt; running 12.8 against a known-stale Linguist baseline confounds the hosted-vs-on-device attribution. After 12.8 lands, the queue resumes at [Session 13](session-13-guess-game-ui.md) (guess-game UI).
