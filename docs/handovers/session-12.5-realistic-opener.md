# Session 12.5 (continuation) Handover — Realistic-day opener + clue reserve

## What this session is

Session 12.5 landed [Probe 5b](../test-results/session-12-batch-probe-5-clue-cells-results.md) — 5 lenses, 39/40 novel, 0/40 leaks. The numbers were strong. **Reading the per-opener narrative ([`-narrative.md`](../test-results/session-12.5-batch-probe-5b-clue-cells-v2-20260610-2113-narrative.md)) closely surfaced two qualitative problems the scorer missed:**

1. **The openers menu-walk unrealistically.** Pip visits ~10 places in 188-222 words — three restaurants in a row, museum + another museum + brewery + cafe, two consecutive meals. Not a believable half-day, not even a believable full day. (Methodology principle #14: scorer-novel ≠ user-extractable — applies again here, this time to the opener.)
2. **Clue rounds repeat opener content.** Kawag-j1 Forager clue: *"I had local rice and miso soup at 土浦. It was served in a bowl. Someone else brought it to me."* — but the opener already says *"I ordered some local rice and miso soup at 土浦."* The clue adds the bowl + "brought to me" but the substantive content is restated. Same pattern at Jerusalem-j2 (Watcher and Walker both restate opener material) and several other cells. **Scorer says NEW_DETAIL because new content words appear; user-extractability says "this isn't a new clue, it's a paraphrase."**

This session's job is to fix both with **one architectural change**: get the model to pick a *realistic subset* of menu items for the opener and *hold the rest in reserve* for the clue rounds. Clues then have fresh material to surface instead of paraphrasing opener content.

**Critical design constraint the user surfaced**: the harness does NOT enforce curation through Kotlin code. No `OsmCategory.kt` enum, no `MenuCuration.kt` algorithm, no "1 food + 1 drink + 2 attractions" Kotlin rule. The **model** picks the day, guided by prompt directives. This aligns with the broader Wend principle (constrained-RAG: menu = ground truth, narrative = model's job — and now *selection* = model's job too). Hardcoded categorisation would also be culturally brittle (a half-day in Tokyo isn't the same shape as a half-day in Venice; the model has better judgment about that than a Kotlin function).

This is **Session 12.5 continuation work** — the existing Session 13 handover ([harness refactor](session-13-harness-refactor.md)) stays untouched. After 12.5 continuation lands, Session 13 (refactor → guess game UI → variance probe) picks up as planned.

## Read first (in order)

1. **[Probe 5b results doc](../test-results/session-12-batch-probe-5-clue-cells-results.md)** — the per-lens metrics and the Session 12.5 (initial) findings. The "What this means" section reads "39/40 novel, 0 leaks, great" — that's still true at the scorer-signal level. The next session's job is to fix the qualitative gap *underneath* those numbers.
2. **[Probe 5b narrative file](../test-results/session-12.5-batch-probe-5b-clue-cells-v2-20260610-2113-narrative.md)** — read this end-to-end. This is where the menu-walking + clue-repetition problems become obvious. Pick a couple of openers (Kawag-j1, Jerusalem-j2) and notice how the opener visits every menu item, then read the clues for the same opener — most just paraphrase opener content.
3. [Session 11.5 dev log](../dev-logs/sessions/session-11.5-bare-baseline-diagnostic.md) — established **menu-walking is model-default at E2B scale**, not prompt-induced. The bare-baseline prompt (just identity-setting, no `Pick from what's around you` directive) still produced menu-walking output. **Whatever you do prompt-side, expect partial bite at best.** Two-stage prompt is the fallback if single-stage doesn't move the needle.
4. [Session 12 + 12.5 dev log](../dev-logs/sessions/session-12-probe-5-clue-cells.md) — the full session-12 + initial-12.5 narrative. The "Session 12.5" header partway down is where the 5-lens diagnostic write-up sits.
5. [`project-feasibility-investigation`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-feasibility-investigation.md) memory + [`investigation.md`](../investigation.md) — the framing that prevents drift back to ship-thinking. Especially: methodology principles #14 (scorer-novel ≠ user-extractable) and #15 (characters AS content vs meta-text) — they apply directly to this session.
6. **The user's last few messages in the 12.5 continuation conversation** (preserved in git history of the session-12 dev log + this handover) — they capture the design intent that no hardcoded enforcement is wanted.

## The problem (concretely)

From the Probe 5b narrative, two patterns surface:

### Menu-walking openers — Kawag-j1 illustrative

The Kawag-j1 menu has 10 items. Pip's opener visits **all of them** in 188 words:

> Woke up near the chapel. […] I walked to the Fuji Museum next. […] I went to 土浦. I ordered some local rice and miso soup. Later, I walked to エビスや. […] I went to Alladin Indo Restaurant & Kebab House. I had a piece of grilled chicken. I needed to see the Gem Museum. […] I drove over to the Ide Sake Brewery. […] I picked up a rental bicycle there. Finally, I went to Hoto Fudo for dinner. I ordered a small bowl of local noodles.

That's three sit-down restaurants (土浦, エビスや, Alladin, Hoto Fudo = four restaurants actually). Two meals minimum. No half-day in any culture looks like this.

### Clue-repetition — Kawag-j1 Forager illustrative

Opener (cited above) mentions: rice + miso soup at 土浦, grilled chicken at Alladin, noodles at Hoto Fudo. Forager clue:

> *"I had local rice and miso soup at 土浦. It was served in a bowl. Someone else brought it to me."*

Same dish, same restaurant, same vague locale signal. Scorer flags NEW_DETAIL because *"It was served in a bowl. Someone else brought it to me"* adds new content words. **From a guess-game user's POV, asking Pip for a clue and getting the noodles-and-miso restated is useless.** They've already read about rice and miso in the opener.

Where Forager *does* bring new info, it's because the opener missed something — e.g. Venice-j1 Forager: *"I ate a slice of focaccia at Osteria Oliva Nera"* — Pip didn't mention focaccia in the opener. (Probe 5 Forager wasn't told to use a place the opener missed; it happened by luck of which item the model picked.)

### Why this matters

The Probe 5b headline (39/40 novel) is true but hides the fact that ~half the clues are paraphrases of opener content. For the guess-game product loop to work, **clues must surface NEW menu items or NEW locale detail** — otherwise the user is being asked to keep playing on the same information they already have.

The fix is upstream: shrink the opener to a realistic subset, hold the rest for clues, prompt the clues to draw from the held-back items. The opener gets more realistic AND the clues get more useful, from one architectural change.

## The proposed fix — prompt-only

Two prompt changes plus one fixture regeneration. **No new Kotlin code paths.** No `OsmCategory` enum, no `MenuCuration` function, no harness-side filtering.

### Change 1 — `buildGuessOpenerUserMessage` in `Prompts.kt`

Current:

```
Today you are in $placeLabel.

Around you:
- $menu items...

Pick what fits you and write 150–280 words about the day. Choose from what's around you — do not invent places that are not there.
```

Proposed:

```
Today you are in $placeLabel.

Around you:
- $menu items...

Pick a realistic half-day from what's around you — three to five places that fit together. You don't need to mention everything; Pip can save some places for another day. Pip wouldn't have two meals in a row, or visit a place twice. Write 120–220 words about the day. Choose from what's around you — do not invent places that are not there.
```

Specific elements (each load-bearing):

- *"three to five places that fit together"* — explicit subset rule. (Don't lock to exactly 3 or 5; the model has better judgment about what "fits together" in a given locale.)
- *"You don't need to mention everything; Pip can save some places for another day"* — the **reserve permission**. Tells the model omission is intentional, not failure. Names the design intent.
- *"Pip wouldn't have two meals in a row, or visit a place twice"* — realism constraint. Two specific cases (the most common menu-walking failure modes).
- *"Write 120–220 words"* — narrower word target. A 3-5 place day is shorter than a 10-place crawl. Drops from 150–280 because we expect less content. Scorer band (currently 130–320 in `PostProcessor` / `Scorer`) likely doesn't need tightening because the picker handles it; tune if multiple openers fall outside.
- Closing "Choose from what's around you — do not invent" stays — the menu-grounding directive earned its place at Probes 1-4.

### Change 2 — each `ClueLens.promptText` gets a gentle reserve hint

Append to each of the 5 lens prompts:

> *"If you can, mention something from around you that you didn't write about earlier."*

Phrasing matters:
- *"If you can"* — gentle, not "you must." Lets the model judge fit.
- *"mention something from around you that you didn't write about earlier"* — explicit but not naming items. The model decides what fits the lens question.

The lens question itself (e.g. "What did you eat or drink today?") stays primary. The reserve hint is secondary.

### Change 3 — `PROMPT_STRATEGY_*` and `Persona` naming

For traceability in batch JSONs:
- New `PROMPT_STRATEGY_OPENER_REALISTIC_V1` constant for the opener strategy.
- New `PROMPT_STRATEGY_CLUE_CELLS_V3` constant for the clue side.
- `Persona.GUESS_OPENER` itself doesn't need renaming — the system instruction stays the same. Only the user-message changes (via `buildGuessOpenerUserMessage`). Keep `Persona.CLUE_VOICE` as-is too.

Probe 4 (the existing opener fixture) was generated under `gemma4-e2b-temp08-guess-opener-v1` and the original `buildGuessOpenerUserMessage`. After this session's edits, that exact configuration is no longer reachable from the harness — but the fixture JSON is on disk and the result document is in git, so the historical baseline is preserved.

### What the harness side looks like

The harness changes are minimal:
- Edit the two functions in `Prompts.kt`. That's it for code.
- Add a button to the harness for "Regenerate Openers (V1-realistic)" — this is a fresh Probe-4-shape batch using the new `buildGuessOpenerUserMessage`. Alternatively, just re-purpose the existing "Run Probe 4" button by updating its prompt-strategy constant — but a fresh button is cleaner for the post-session reproducibility story.
- The Probe 5b button stays where it is. After regenerating the opener fixture, the existing Probe 5b runner picks up the new openers automatically (the fixture is loaded from disk).

## Items in order

### Item 0 — Pre-flight (~15 min)

- Branch `prototype-llm`. Pull latest.
- **Working-tree state at handover**: there are uncommitted Session 12.5 changes from the previous session (5-lens set, tightened Walker/Watcher, raised length cap, Probe 5b button, scorer revert). These changes are tested + working — don't revert them. Run `git status` to confirm; the changed files should match what the dev log mentions under "What got committed (12.5 additions)".
- Test suite green: 149 tests / 11 suites. `./gradlew :androidApp:testDebugUnitTest`.
- Emulator running with `gemma-4-E2B-it.litertlm` at `/data/local/tmp/llm/`.
- Overpass available (or use fixture replay — see Item 3 design choice).
- adb at `~/Library/Android/sdk/platform-tools/adb`.

### Item 1 — Edit `buildGuessOpenerUserMessage` + add the realistic-half-day directives (~30 min)

The change is mechanical. Test additions:
- `buildGuessOpenerUserMessage` contains the phrase "three to five places that fit together".
- `buildGuessOpenerUserMessage` contains the phrase "save some places for another day" or equivalent reserve permission marker.
- `buildGuessOpenerUserMessage` contains the realism constraint phrase "two meals in a row" or "visit a place twice".
- Word target reads "120–220" (not 150–280).
- Existing menu-grounding directive ("Choose from what's around you — do not invent") still present — regression marker.

### Item 2 — Add the reserve hint to each `ClueLens.promptText` (~15 min)

Append the gentle hint to all 5 lens prompts. Test additions:
- Each `ClueLens` carries "If you can, mention something from around you that you didn't write about earlier" or close paraphrase.
- The hint is at the end of each prompt (not in the middle — the lens question stays primary).
- The existing "Do not name the city or country" directive still present per lens.

### Item 3 — Decide live-Overpass vs fixture replay for the opener regeneration (~5 min decision)

The 8 Probe 4 anchors were `SESSION4_ANCHORS` (London, Mt Fuji / Kawaguchiko, Old City Jerusalem, Venice San Marco) × 4 jitters × 3 samples = 48 generations, run live against Overpass.

For regeneration:
- **Live**: fresh Overpass call, fresh jitter, model picks. The menu items will differ from Probe 4's because jitter is random. Comparison to Probe 4's openers won't be cell-by-cell.
- **Fixture replay**: use the existing Probe 4 menus (preserved on disk in the batch JSON or in `assets/session-11-opener-fixture.json`'s menus). Same menus, new prompts, new openers. Pure A/B on the prompt change. **Strongly recommended**.

Implementation: add a `FixtureReplayFetcher` instance to `HarnessActivity` that reads menus from `session-11-opener-fixture.json` (which has the 8 menus the user's care about). Construct a `BatchRunner` with that fetcher + the new opener prompt strategy. Add a button.

### Item 4 — Regenerate opener fixture (~25 min wall-clock)

Run the regeneration batch. With 8 anchors × N samples per anchor (suggest N=3 for Pattern N picking), ~24 generations × ~10s each = ~4 min generation + reading/picking time.

Pick the best opener per anchor (same Pattern N method as Probe 4): scorer signals + manual read against the 5 success criteria from Probe 4 (locale-coherent specificity, length-band, no leaks, no `imagined`, ends on a specific detail). Generate a new opener fixture JSON file — `assets/session-12.5-opener-fixture-v2.json` or similar — with the same shape as `session-11-opener-fixture.json`.

The `identified_clues` arrays from the existing fixture are still valid (they're per-anchor curated lists, independent of which opener was picked) — copy them over to the new fixture.

### Item 5 — Update Probe 5b runner to use the new fixture (~10 min)

The existing `probe5bClueCellRunner` in `HarnessActivity` is constructed with `fixtureSet = openerFixtureSet` loaded from `session-11-opener-fixture.json`. Either:

A. Update the runner to load `session-12.5-opener-fixture-v2.json` instead — but this breaks Probe 5b's historical reproducibility.
B. Add a NEW runner `probe5cClueCellRunner` with the v2 fixture and a `batchIdPrefix = "session-12.5-batch-probe-5c-clue-cells-v3"`. Wire a new button.

**Recommended B.** Preserves the existing Probe 5b results JSON on disk as the "before" baseline.

### Item 6 — Run Probe 5c (~8 min wall-clock)

Tap the new button. 40 cells × ~9 s.

### Item 7 — Read + analyse (~45 min)

Generate the narrative file (same Python script pattern as `session-12.5-…-2113-narrative.md`).

Read the openers first:
- Do they look like realistic half-days? (3-5 places, not 10. No double-dinners.)
- Did the reserve permission take? (Are there menu items the opener obviously skipped?)
- Did the model write *about* the day or just list the half-day items?

Then read the clues:
- Do they surface *new* menu items vs. paraphrasing opener content?
- Compare cell-by-cell vs. Probe 5b — same opener / lens / seed (since seeds re-use the cell-index pattern), different opener content → very different clue outputs expected.
- Per-lens: did Forager start naming places the opener skipped? Did Watcher / Walker / Architect / Linguist do the same?

Use the existing `clue_cell_eval.py --baseline` to compare Probe 5c to Probe 5b.

### Item 8 — Decide on two-stage fallback (~variable)

If the openers still menu-walk despite the new directives (per the 11.5 finding — *menu-walking is model-default*), the fallback is **two-stage**: ask the model to plan the day first (a 3-5 item list), then ask it to write the opener about those items. Two LLM calls per opener, slightly more cost. Captured as fallback design here so it's available without re-planning:

```kotlin
// Pseudocode — both prompts use Persona.GUESS_OPENER's system instruction
val plan = engine.generate(
  systemInstruction = systemInstructionFor(GUESS_OPENER),
  userMessage = """
    Today you are in $placeLabel.
    
    Around you:
    - $menu
    
    Plan a realistic half-day. Pick three to five places that fit together. 
    Pip won't have two meals in a row, won't visit a place twice. List them, 
    one per line, no other text.
  """,
)
// Parse `plan` into a List<String> of menu items.
val opener = engine.generate(
  systemInstruction = systemInstructionFor(GUESS_OPENER),
  userMessage = """
    Today you are in $placeLabel.
    
    You decided to visit these places, in this order:
    - $planItem 1
    - $planItem 2
    - ...
    
    Write 120–220 words about the day, using only these places.
  """,
)
```

Don't reach for this on Item 1. Try single-stage first. The fallback is here only if the single-stage prompt change fails to bite.

### Item 9 — Decide next-step direction (~15 min)

Based on what Items 6–8 land:
- **If openers + clues both improve cleanly**: this session is done. Next session resumes the Session 13 handover (harness refactor → guess game UI → variance probe Probe 6).
- **If openers improve but clues still repeat**: the clue-reserve hint isn't biting. Try strengthening the hint ("Mention a place you have not yet talked about") or trial a **per-clue menu filter** at the prompt layer (give the clue prompt only the unmentioned-menu-items in its "Around you" list — still no Kotlin enforcement, just a prompt-level menu filter).
- **If single-stage opener prompt is ignored**: switch to two-stage (Item 8 design above). Run, measure, decide.
- **If two-stage also fails to make the day realistic**: that's a methodology finding worth its own write-up — "menu-walking persists across both single-stage and two-stage prompt levers at E2B scale; the only remaining lever is hard-coded curation, which the user rejected on philosophical grounds." Document and accept; the v1 product can ship with menu-walking-but-with-clue-reserve, which is partial uplift. Note in the doc that a model swap (Probe 1e — AICore via Gemini Nano) may dissolve menu-walking and is the next lever above prompt-only.

### Item 10 — Write up + dev log + Session 13 handover update (~60 min)

Append a new section to `docs/test-results/session-12-batch-probe-5-clue-cells-results.md` (parallel to the existing "Session 12.5 / Probe 5b" section) — "Session 12.5 continuation / Probe 5c — realistic-half-day opener". Cover:

- The qualitative diagnosis (menu-walking + clue repetition from reading the 5b narrative).
- The prompt-only fix (with the design constraint explicit: no hardcoded enforcement).
- Per-anchor read of the new openers vs. Probe 4's: do they look like half-days?
- Per-cell read of Probe 5c clues vs. Probe 5b clues: do they bring new info?
- Whether single-stage worked, or two-stage fallback was needed.
- New methodology principle if surfaced.

Then update `docs/dev-logs/sessions/session-12-probe-5-clue-cells.md` with a new sub-section under 12.5 continuation. Update the dev-log index entry.

`docs/handovers/session-13-harness-refactor.md` doesn't need editing — the refactor still applies; it just gets bumped behind 12.5 continuation. But update CLAUDE.md's "Next session brief" pointer back to Session 13 once 12.5 continuation is done.

## Verification — session is "done" when

- New opener prompt + new clue reserve hint code-complete + tested.
- New opener fixture regenerated and the 8 openers visibly look like realistic half-days (or two-stage fallback ran if not).
- Probe 5c re-ran on the new fixture.
- Manual read confirms (or refutes) clue-uplift: clues bringing new info rather than paraphrasing opener content.
- Test suite green.
- Results doc + dev log + memory updated.
- CLAUDE.md `Next session brief` pointer back to Session 13 handover (or wherever the next direction lands).

## What NOT to do this session

- **Don't add hardcoded categorisation or curation logic to the harness.** The user explicitly rejected this on philosophical grounds — the model picks the day, the harness doesn't enforce. No `OsmCategory` enum, no `MenuCuration` function, no "1 food + 1 drink + 2 attractions" Kotlin rule. Even if the prompt-only approach underperforms, the next lever is two-stage prompt, not Kotlin enforcement.
- **Don't touch the existing Probe 5 / Probe 5b runners.** Those are pinned for reproducibility. Add new runners (5c) instead.
- **Don't iterate the lens content** (Forager, Watcher, Walker, Architect, Linguist) — Session 12.5 settled them. Just append the reserve hint.
- **Don't merge the Session 13 (harness refactor) work into this session.** The refactor is a separate concern; the user wants to do it cleanly after 12.5 continuation.
- **Don't regenerate openers with live Overpass + random jitter.** Use fixture replay against the existing Probe 4 menus so the comparison is on the prompt change alone, not on differing menus.
- **Don't ship two-stage on the first attempt.** Single-stage is sufficient if it works; two-stage doubles the inference cost per opener. Use the fallback only if Item 6 reads as menu-walking-persists.
- **Don't expect 5c to outperform 5b on the scorer metrics.** 5b was 39/40 novel + 0 leaks. 5c may match or worse on scorer-novelty (because the openers will be shorter and the model has less material to work with on the clue side). The win is qualitative — realistic half-days + clue-bringing-new-info — not the headline number.

## Pre-named failure modes

So the read at the end of the session is clean:

1. **Single-stage opener prompt is ignored.** The model continues to visit every menu item. Per 11.5, this is the expected base case for prompt-only levers against structural reflexes. Fallback: two-stage. Don't be surprised; it's predicted by prior evidence.
2. **Opener picks 3-5 places but they're all the same type.** "Visited the chapel, the museum, and the gem museum" — three attractions, no food, no drink. Realism partially holds; not a half-day in the lived sense. Refinement: explicit type-balance directive in the opener prompt ("Pick at least one place to eat or drink AND at least two attractions or stops"). Hold this in reserve too.
3. **Clue reserve hint is ignored, clues still paraphrase opener.** "If you can, mention something from around you that you didn't write about earlier" gets brushed past, model still surfaces the noodles-at-土浦 it already mentioned. Refinement: at the clue prompt level, replace the "Around you" menu with only the unmentioned items (still no Kotlin enforcement — the harness can extract the opener-mentioned items via the existing `matchMenuItems` from `ClueCellScorer.kt`, then filter the displayed menu accordingly). This is a prompt-layer menu filter, not a hardcoded curation rule. Bookmark.
4. **The 120–220 word target produces openers that feel "thin".** If the realistic-day directive cuts the opener to 3 places with 20 words each = 60 words, locale signal density drops below useful. Adjust the target up (say 150–220) and re-run.
5. **The picker (Pattern N=3) reliably picks the longest opener, which is the menu-walker.** The picker's length-band tiebreak pulls toward the band centre; if the centre is in the menu-walked zone, the picker chooses menu-walked output even when realistic options are available. Spot-check: are the picker logs flagging the 2/3 lost candidates as "out of band"? If so, the lengthLo / lengthHi need re-tuning. Pickier scoring (e.g. demote outputs that mention >5 menu items) is also an option but smells like hardcoded enforcement — defer.

## If something blocks

- **Engine errors / model crashes during regeneration.** Diagnostic: 1 anchor × 1 sample direct from the harness's Generate button (which respects the persona dropdown). If that fails too, engine is the issue, not the prompts.
- **The fixture replay path returns a stale jittered_coord.** That's fine — same coordinate as Probe 4. The opener fixture v2 should record the original coords so cross-batch comparison is sensible.
- **Picker logs show every regeneration sample as "out_of_band".** The 120–220 word target may be too tight for 3-5 places. Raise to 100–250 and re-run.

## After this session

Two possible directions:

- **If 12.5 continuation lands well**: Session 13 (harness refactor) per the existing handover, then 13a (guess game UI). The clue substrate at that point is in good shape AND the openers are realistic.
- **If menu-walking persists despite both single-stage and two-stage**: the next architectural lever above prompt-only is a **model swap** — Probe 1e (Gemini Nano via AICore on Pixel 8 Pro). This was deferred at Session 10.5 because the residual reflex pool was wallpaper under the guess-game framing; menu-walking is a structural issue not a reflex-pool issue, and a manufacturer-foundational model may have different defaults. Capture as a 12.5 continuation result; Session 13 still works but the AICore probe becomes more urgent than it was.

## Reference — relevant file paths

- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — `buildGuessOpenerUserMessage` + `ClueLens` enum + `Persona.GUESS_OPENER`'s system instruction + the strategy constants.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessActivity.kt` — runner construction + asset loading + button wiring.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessScreen.kt` — button row layout.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/ClueCellRunner.kt` — clue-cell orchestration (also relevant: `OpenerFixture.kt`).
- `androidApp/src/main/assets/session-11-opener-fixture.json` — existing Probe 4 opener fixture (8 openers). Source for the regeneration menus.
- `androidApp/src/test/resources/session-11-opener-fixture.json` — test classpath mirror of the same fixture.
- `tools/clue_cell_eval.py` — analysis script with `--baseline` arg for cell-by-cell diffs.
- `docs/test-results/session-12.5-batch-probe-5b-clue-cells-v2-20260610-2113.json` — Probe 5b final batch JSON (the "before" baseline for this session).
- `docs/test-results/session-12.5-batch-probe-5b-clue-cells-v2-20260610-2113-narrative.md` — per-opener narrative view; the file that surfaced the menu-walking problem visually.

## Memory pointers

- [`project-feasibility-investigation`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-feasibility-investigation.md) — investigation framing.
- [`project-persona-voice-only`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-persona-voice-only.md) — dual-role personas; Session 12.5 measurement results live here.
- [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) — three reflex types (lexical / positional / structural) with menu-walking flagged as the unbroken structural reflex.
- [`feedback-engineering-bar`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-engineering-bar.md) — product vs throwaway tiers. The opener prompt + lens prompts are product-tier (every probe runs on them). The regeneration script is throwaway.
