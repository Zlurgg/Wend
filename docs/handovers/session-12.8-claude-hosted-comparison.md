# Session 12.8 Handover — Probe 5i: hosted-model clue-cell comparison (Claude)

## What this session is

The investigation's first hosted-model comparison. ~1 session. Runs the same v4 fixture + same lens prompts + same gate stage through Claude's API, produces a side-by-side comparison batch against the on-device canonical close. Answers Q4 (hosted-model breakpoint) for the first time with real measurement and validates how much of the residual reflex pool is small-model-scale-specific vs family-deep.

Q1 (reliable narrative results possible) is answered with high confidence at E2B. Q3 (reliability ceiling) has been lifting probe-by-probe. **Q4 has been "None yet" since the investigation began.** Probe 5i is the first probe that gets data into the Q4 row.

The headline questions:

1. **Does the residual reflex pool exist at hosted scale?** The on-device residual pool (`air/atmosphere`, `surprisingly`, closing-day-summary, etc.) is dissolvable at E2B with direct suppression but never *eliminated* — it shifts. Does Claude have any equivalent? Or is the pool a small-model-prior artefact that disappears entirely at hosted scale?
2. **Does the constrained-RAG menu-grounding still bite at hosted scale?** Claude knows Venice, London, Jerusalem, Mt Fuji intimately. Given the same OSM-derived menu, does Claude pick from it — or does it freelance from training data (`I went to St Mark's Square`, `I had a Bellini at Harry's Bar`)? Either answer is informative: bites → framework generalises; freelance → framework is a small-model-specific value-add.
3. **Does the gate stage work at hosted scale?** Probe 5f run 1 surfaced that Linguist's gate question reads literally at E2B (8/8 `no`). Does Claude read it the same way, the opposite way (8/8 `yes`), or correctly (per-opener nuance)?
4. **Is the qualitative output appreciably better?** Reading 8 cells side-by-side: is Claude's clue noticeably more locale-coherent, more specific, more *clue-shaped*? Or surprisingly similar to E2B?
5. **Cost/benefit at product scale:** if Claude is 5× better, hosted dependency may be worth it for a v1.1+ release. If 1.5×, on-device wins on calm-tech / offline / install-size grounds. The qualitative read calibrates this.

## Why this session depends on 12.7 landing first

The Linguist prompt is the most-iterated prompt in the investigation, and 12.7 (Probe 5h) is testing the constraint-shaped recovery directive. Running 5i against the 5g Linguist prompt would compare Claude against a known-suboptimal on-device baseline — the comparison's "is Claude better" axis would be partly noise from Linguist's locale-character regression rather than the actual hosted vs on-device delta.

**Order:** 12.7 first (Linguist recovery measured) → 12.8 runs against whatever Linguist prompt 12.7 settled on. If 12.7 recovers, 5i uses v8. If 12.7 crystallises, 5i uses v7 (5g's prompt). Either way, 5i compares Claude against the *current canonical on-device state*, not against a known-stale state.

## Read first (in order)

1. **Session 12.6 dev log** in [`sessions/session-12.6-two-stage-clue-gating.md`](../dev-logs/sessions/session-12.6-two-stage-clue-gating.md) — particularly the Probe 5g headline numbers (48/48 generated, 0/48 anchor leaks, 0/48 opener regurgitation) that 5i compares against.
2. **Session 12.7 dev log addendum** (will exist after 12.7 lands) — particularly the Linguist column outcome, which determines which prompt 5i runs against.
3. **[`investigation.md`](../investigation.md) Q4 row** — currently "Open, urgency further reduced." Probe 5i changes that.
4. **`docs/notes/on-device-ai-notes.md` — Model landscape section** — context on why hosted vs on-device is the question this probe lives in.
5. **The 5g batch JSON** at `docs/test-results/session-12.6-batch-probe-5g-clue-cells-v7-20260612-1829.json` — the on-device baseline. If 12.7 produces a 5h batch, that's the baseline instead. Gitignored; on disk.

## The architectural choice — Python script, not in-app

Wend has no hosted-LLM Kotlin integration and this comparison doesn't need one. Hosted-LLM client code in `androidApp/` would be overkill for a one-off probe; it would also pull an API key into Android's runtime which is the wrong shape for a calm-tech offline app.

**Build the comparison as a Python script** in `tools/claude_clue_cells.py`:
- Loads the v4 opener fixture from `androidApp/src/main/assets/session-12.5-opener-fixture-v4.json`.
- For each opener × lens, builds the same gate user message + same clue cell user message that `GatedClueCellRunner` would build (the prompt-building logic is small enough to port; alternatively, expose it via a minimal CLI on the Kotlin side and have the Python script call it).
- Calls Claude's API with `Persona.LENS_VIABILITY_GATE` system + gate user message (for gated lenses) and `Persona.CLUE_VOICE` system + clue cell user message (for the generator).
- Writes a comparable `GatedClueCellBatchResult`-shaped JSON to `docs/test-results/session-12.8-batch-probe-5i-claude-{timestamp}.json`.

The existing analysis tools (`tools/clue_cell_eval.py`, `tools/clue_cell_narrative.py`) work on the JSON shape unchanged. A new tool `tools/clue_cell_compare.py` produces the headline deliverable: a per-cell side-by-side Markdown table of E2B vs Claude.

## Invoke the `claude-api` skill when building the script

CLAUDE.md's session-specific guidance lists the `claude-api` skill (Build, debug, and optimize Claude API / Anthropic SDK apps). It triggers on "code imports `anthropic`/`@anthropic-ai/sdk`" — exactly what `tools/claude_clue_cells.py` will do. **Invoke it.** The skill ensures the SDK is used correctly, prompt caching is enabled where appropriate, and the model IDs are current.

Specifically, the script should:
- Use the official `anthropic` Python SDK (not raw HTTP).
- Enable prompt caching on the system instruction (`Persona.CLUE_VOICE` is reused across all 48 generator cells; `Persona.LENS_VIABILITY_GATE` across the gate cells — both are cache candidates).
- Use the latest Claude model IDs from CLAUDE.md (Claude 4.X family — Sonnet 4.6 default, Opus 4.7 optional).
- Read the API key from `ANTHROPIC_API_KEY` env var; never commit it.

## The model choice within Claude

Three reasonable picks; suggest **Sonnet 4.6 as the default** and **Opus 4.7 as a stretch second batch**:

- **`claude-sonnet-4-6`** — current Sonnet generation. Fastest, cheapest, comparable in quality to a generic small-Claude. Best signal/cost for the headline comparison.
- **`claude-opus-4-7`** — strongest Claude available. Asks the "what's the absolute ceiling" question. Cost is ~5× Sonnet but still sub-$5 for the 48-cell matrix.
- **(Optional) `claude-haiku-4-5-20251001`** — the fast/cheap tier. Could surface a "small-Claude vs E2B" comparison point if curious; not required.

Recommended: **two batches — Sonnet 4.6 + Opus 4.7**. Sonnet gives the practical comparison; Opus gives the ceiling. Both into `docs/test-results/` with model names in the filename. If running both isn't worth the cost, default to Sonnet alone.

## Items in order

### Item 0 — Pre-flight (~10 min)

- Branch `prototype-llm`. Pull latest. Working tree clean.
- 12.7 / Probe 5h has landed. The current Linguist prompt is decided. Note the version (v7 or v8) for the comparison.
- `ANTHROPIC_API_KEY` exported to the shell.
- Python deps installable: `pip install anthropic` (or `uv`/`pipx` if preferred).
- The 5g (or 5h, post-12.7) baseline JSON exists at `docs/test-results/`.

### Item 1 — Build `tools/claude_clue_cells.py` (~1–2 hr)

**Invoke the `claude-api` skill** before writing the script.

The script's responsibilities:
- Argparse: `--model` (default `claude-sonnet-4-6`), `--fixture` (default v4 path), `--output-dir` (default `docs/test-results/`), `--seed-offset` (informational only; Claude doesn't take seeds the way LiteRT-LM does), `--max-tokens` (default 200 — comfortable for 2-3-sentence clues).
- Load the v4 fixture.
- For each opener × lens (the 8 × 6 = 48 matrix):
  - If lens is gated (Forager / Architect): call Claude with `LENS_VIABILITY_GATE` system + gate user message (the same `buildLensViabilityUserMessage` shape). Parse yes/no using the same `parseYesNo` logic. If `no`, record a skipped cell.
  - If viable (or always-on lens): call Claude with `CLUE_VOICE` system + clue cell user message (same `buildClueCellUserMessage` shape). Record the response.
- Score each output using the same scorer logic as `ClueCellScorer.kt` — port the scorer to Python in this session OR have the script just write the response text and run a separate scoring step. **Recommendation: write Claude's responses now, score in a second pass.** Avoids porting Kotlin code under time pressure; the scorer port can be a future chore if multiple hosted probes happen.
- Write the JSON with the same fields as `GatedClueCellBatchResult` plus Claude-specific fields (`input_tokens`, `output_tokens`, `cost_usd` if computed). Use `gate_response_text` / `gate_duration_ms` / `lens_was_viable` exactly as the on-device JSON does.

The prompt-building logic — `buildLensViabilityUserMessage` and `buildClueCellUserMessage` — needs to be either ported to Python or exposed via a CLI. **Suggested port** because they're short (~30 lines combined) and the port is self-documenting; the lens prompts are duplicated in the script as Python multi-line strings. The system instructions (`CLUE_VOICE`, `LENS_VIABILITY_GATE`) likewise duplicated.

Yes, the duplication is a smell. The alternative — exposing the Kotlin builders via a Gradle task or a minimal HTTP server — is overkill for a one-off probe. Worth a follow-up if the hosted comparison becomes a recurring thing.

### Item 2 — Run Probe 5i (~5–10 min wall-clock + API time)

Expected: ~62 API calls per batch (8 × 2 gates + 8 × 6 generators; minus the 3 skipped cells that the gate prevents). Sonnet 4.6 at typical latency: 30s–2min per call → 30–120 min wall-clock per batch. **API cost estimate (back-of-envelope, Sonnet 4.6):** ~600 input tokens × 50 calls × ~$3/MTok input + ~150 output tokens × 50 calls × ~$15/MTok output ≈ $0.20 per batch. Opus 4.7 ~5×. Sub-dollar for both.

Run Sonnet first; check the output makes sense; then optionally run Opus.

### Item 3 — Pull + analyse (~1 hr)

```sh
python3 tools/clue_cell_eval.py docs/test-results/session-12.8-batch-probe-5i-claude-sonnet-4-6-{ts}.json
```

The existing eval works on the JSON shape if the script writes the standard fields. Caveat: `tokens_per_sec` may be null (Claude doesn't expose decode tokens/sec the same way); the eval handles null gracefully.

**Build `tools/clue_cell_compare.py`** to produce the side-by-side. Takes two batch JSONs (e.g. `5g_or_5h.json` and `5i_claude_sonnet.json`) and emits Markdown:

```markdown
## Per-cell side-by-side (E2B 5h v8 vs Claude Sonnet 4.6)

### London-j2 / FORAGER

| E2B | Claude |
|-----|--------|
| I ate a small pastry from a vendor. It tasted sweet and buttery, served in a flaky paper wrapper. A woman with bright blue hair brought it to me. | ... |
```

8 openers × 6 lenses = 48 cells; one section per cell.

### Item 4 — Read + decide (~1 hr)

The qualitative read is the main deliverable. Headline questions to answer:

1. **Reflex pool at hosted scale?** Run `tools/reflex_pool_check.py` against the Claude batch. Compare to the 5g residual (`air/atmosphere` at single-digit cells; lexical attractors prompt-controlled). Does Claude show *any* attractor? Or is the lexical distribution flat?
2. **Menu-grounding rate?** Per the existing scorer's `menu_items_mentioned`. Does Claude's per-cell menu-mention rate match E2B's (~all)? Or does Claude freelance to training-data places?
3. **Gate behaviour at hosted scale?** Claude's Forager/Architect yes-rate. If 8/8 yes — Claude treats every opener as having Forager material (probably wrong for Kawag-j2's nature day). If matches E2B's pattern (Kawag-j2 no, others yes) — gate calibration generalises.
4. **Linguist verbatim characters?** Does Claude write エビスや or kanji or Arabic script verbatim at the relevant cells? This is the most direct test of "does scale dissolve the small-model failure mode that 12.7 tried to fix with prompt design."
5. **Length compliance?** Claude is famously chatty. Does it respect "two or three sentences"? Or does every Claude clue cell run 100+ words?
6. **Anchor leak rate?** Probably 0/48 (Claude follows "do not name the city or country" directives reliably). If non-zero, that's a finding.
7. **Qualitative locale-specificity uplift?** Read 8 Linguist cells side-by-side. Read 8 Forager cells. Read 8 Sound cells. Note where Claude is noticeably better, noticeably worse, or comparable.

**Pre-named methodology principles 5i could earn:**

- *Constrained-RAG generalises across model tiers.* If Claude respects the menu at the same rate as E2B (no training-data freelance), the constrained-RAG framework isn't a small-model-specific patch — it's a general principle for narrative agents at any scale.
- *The residual reflex pool is small-model-prior-deep.* If Claude shows no equivalent of `air/atmosphere` / `surprisingly`, the reflex pool finding gets a confident hosted-vs-on-device boundary instead of "presumed small-model-specific."
- *Lens viability gate behaviour scales with model judgement.* If Claude's gates correctly skip Forager on Kawag-j2 AND correctly enable Linguist everywhere (where E2B got Linguist 8/8 wrong), the gate stage's calibration sensitivity is a small-model issue not a framework issue.

### Item 5 — Document + commit (~45 min)

The dev log gets a new file `sessions/session-12.8-claude-comparison.md` (not an addendum to 12.6 — this is its own session arc, hosted vs on-device is a new investigation axis). The file structure mirrors 12.6:

- What the session was; the headline numbers.
- The five qualitative questions, each with the answer from the side-by-side.
- The methodology principle outcome (which of the three above earned, if any).
- Q4 status row update — first time it gets a real answer.
- What's next (whether the constrained-RAG framework benefits more from hosted compute or whether on-device is good enough at the product layer).

Update `wend-devlog.md` index, `investigation.md` (Probe 5i row + Q4 row), `CLAUDE.md` handover pointer to the next session (likely back to `session-13-guess-game-ui.md`).

Memory: `project-1b-reflex-pool` gets a hosted-comparison addendum naming whether the pool's existence is family-deep or small-model-prior-deep.

Commit per [[feedback-commit-style]] — single coherent commit.

## Verification — 12.8 is done when

- Probe 5i ran cleanly (at least Sonnet 4.6; Opus 4.7 if budget allowed).
- Side-by-side comparison written.
- Q4 row in investigation.md has a real answer for the first time.
- One or more of the pre-named methodology principles earned.
- Tests green (no Kotlin code changed; Python side has its own minimal test if appropriate).
- Single commit; CLAUDE.md handover pointer updated to the next session.

## What NOT to do this session

- **Don't change the Wend lens prompts to compare against Claude.** The lens prompts are pinned at the 12.7 outcome. The hosted comparison runs the same prompts; otherwise the comparison is "different model AND different prompt" which is the worst kind of two-variable change.
- **Don't build hosted-LLM Kotlin client code in androidApp/.** Python script for the comparison. Wend stays calm-tech offline by design.
- **Don't ship the API key.** `ANTHROPIC_API_KEY` env var only. Add `.env` to `.gitignore` if a `.env` file is convenient locally.
- **Don't expand to a sampler-variance run on Claude.** Claude's sampling is opaque enough that variance comparison is noisy; treat Claude as deterministic-ish and run one sample per cell.
- **Don't re-run on-device 5g/5h to "warm up the comparison."** The baselines are committed. Re-running burns time.
- **Don't conclude Claude is "better" or "worse" from numeric scores alone.** Principle #14 (scorer-novel ≠ user-extractable) applies doubly here. The qualitative side-by-side is the headline; metrics are sanity-check.
- **Don't add Llama 3.1 70B via Cloudflare in this session.** That's the original Probe 3. If 5i surfaces a clear "hosted is dramatically better" finding, Llama 70B becomes the next probe — does the hosted advantage hold at a smaller hosted tier? But running both in one session muddles the attribution.

## Pre-named failure modes

1. **Claude's gate responses preamble.** `"Let me consider — yes, there is a food item..."` → `parseYesNo` returns false → cell skipped incorrectly. Tune the gate prompt for Claude if needed, OR loosen `parseYesNo` to accept preamble-then-yes. Defer the choice to Claude's actual behaviour.
2. **Claude ignores "two or three sentences."** Outputs run 100–200 words. Document; this is itself a finding (Claude needs different length scaffolding than E2B). Don't silently truncate; report the length-compliance rate.
3. **Claude names the city or country.** Probably won't (good rule-following), but if it does, that's a Q3 hosted-ceiling finding worth recording. The scorer's 4a/4b detection works the same on Claude's text as E2B's.
4. **Cost-per-cell surprises.** Sonnet 4.6 should be sub-cent per cell; Opus 4.7 ~5×. If the bill comes in dramatically higher, surface the per-cell cost in the dev log — it's part of the cost/benefit answer.
5. **Claude hallucinates an OSM-shaped venue name.** *"I had a Bellini at Harry's Bar."* If Bellini-at-Harry's-Bar isn't in the menu but the model recalls it from Venice training data, that's the freelance case. Tag those cells distinctly in the comparison; don't lump them with menu-grounded cells.
6. **The 5g residual `air/atmosphere` at 3/24 Walker cells re-surfaces under Claude.** Unlikely but informative if true — would mean the attractor is text-corpus-deep rather than scale-deep.

## Reference — relevant file paths

- `tools/claude_clue_cells.py` — to be created (the probe runner).
- `tools/clue_cell_compare.py` — to be created (the side-by-side diff tool).
- `tools/clue_cell_eval.py` — should work unchanged on the Claude JSON.
- `tools/clue_cell_narrative.py` — should work unchanged on the Claude JSON.
- `androidApp/src/main/assets/session-12.5-opener-fixture-v4.json` — input fixture (unchanged).
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — the source of truth for the persona system instructions + lens prompts + gate prompts (port the relevant strings to Python for the script).
- `docs/test-results/session-12.6-batch-probe-5g-clue-cells-v7-20260612-1829.json` — the 5g on-device baseline.
- `docs/test-results/session-12.7-batch-probe-5h-*` — the 5h on-device baseline if 12.7 lands recovery; either way, the comparison runs against whichever is canonical post-12.7.

## Memory pointers

- [`project-feasibility-investigation`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-feasibility-investigation.md) — investigation framing; Q4 was deferred, this session opens it.
- [`project-1b-reflex-pool`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md) — the reflex-pool entry expects a hosted comparison eventually; this is that comparison.
- [`feedback-engineering-bar`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-engineering-bar.md) — Python comparison script is throwaway-shape (one-off probe; expand if hosted becomes recurring).
- [`feedback-harness-driving`](../../.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/feedback-harness-driving.md) — user drives any environment-touching command (env vars, API key); Claude prep + monitor + analyse.

## After this session

- **If Claude is dramatically better on Linguist locale-specific output**: the on-device path may have a real ceiling for that lens, and 13a's UI might surface Linguist as a "limited" tier or post-process to detect non-ASCII menu items as a separate clue type.
- **If Claude is comparable to E2B**: the constrained-RAG + two-stage architecture is the value-add; model scale is decorative. Strong validation of the investigation's on-device-AI thesis.
- **If Claude is dramatically better across the board**: the hosted-model breakpoint is closer to the product floor than the investigation assumed; this informs the Wend v2 architecture discussion.
- **Regardless of outcome**: 13a UI work is next. The hosted comparison informs UX copy and feature-tier decisions but doesn't change 13a's scope.
- **Possible follow-ups**: Llama 3.1 70B via Cloudflare Workers AI (the original Probe 3 — "is there a cheaper hosted tier that's still better than E2B?"); Gemini Nano via AICore on Pixel 8 Pro (the deferred Probe 1e — "is the manufacturer-foundational tier the sweet spot between on-device install size and hosted dependency?"). Both fall out naturally once the Claude comparison frames the breakpoint question.
