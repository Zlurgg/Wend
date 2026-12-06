# Session 3 Handover — Persona differentiation: can prompt work earn it, or do we cut scope?

## Goal

**Determine whether prompt refinement can make three maximally-distinct personas produce reliably distinguishable postcards on Gemma 3 1B.** Session 2 found that the four original personas (Wanderer / Diarist / Flâneur / Eavesdropper) all converged on one warm-diarist voice — the "salt, grey, old man" reflex pool dominated. Session 3's job is to push the personas as far apart as the prompt surface allows, run a real measurement, and accept the verdict — including the verdict *"1B can't do this, scope cut to 1–2 personas or bigger model."*

This session is an **exploration with a real fail-state**. The user explicitly asked for that framing: it is possible the answer is "no." Don't treat "make it work" as the only acceptable outcome.

## What changed from the previous draft of this handover

The previous handover (130 lines, six items including Pattern 3, a Cambridge independence experiment, Overpass investigation, real-device perf, and an iOS commitment for Session 4) was overscoped. The user reframed Session 3 as a **focused persona-prompt experiment**, with the other items deferred to later sessions. This document is the rewrite. Deferred items are listed in *Explicitly out of scope*.

## Why this scope

- **Persona convergence is Session 2's headline finding.** The four original archetypes shared a "literary observer" register, and at 1B parameters the shared register won every time. That's a real finding but not a conclusive one — the original personas weren't designed to be maximally orthogonal. Session 3 designs them to be, then measures.
- **The fail-state is honest.** Working with frontier models distorts intuition for what 1B can do. Some persona work won't move with prompts at this scale; pre-declaring success criteria means we converge on a verdict instead of vibes.
- **One question per session.** Pattern 3, Overpass throttling, real-device perf, and iOS bring-up are all real concerns but they fight for attention. Session 3 picks one (persona) and answers it cleanly. The rest get their own sessions.

## The three personas (replaces the original four)

**Drop Wanderer, Diarist, Flâneur.** All three lived in the contemplative literary-observer register that Gemma's training data already reaches for. They had no structural rule for the model to latch onto, only a tone — and at 1B, tone alone is the weakest lever.

**Keep Eavesdropper.** It is the only original archetype with a structural through-line ("Pip quotes overheard speech"). Session 2 didn't sample it. Session 3 tests it for real.

**Add two more, maximally orthogonal to Eavesdropper and to each other:**

| Persona | Through-line | Sentence shape | What's noticed | Register |
|---|---|---|---|---|
| **Eavesdropper** | Overheard speech | Medium, dialog-heavy | People, voices | Reportorial |
| **Surveyor** | Counting and measuring | Short, declarative, numerical | Quantities, materials, temperatures | Anti-poetic / factual |
| **Enthusiast** | Delight | Short, emphatic | Each good thing in turn | Bouncy / undimmed |

The three differ on register, sentence shape, what gets noticed, and emotional posture. If the model can't differentiate *these* three, it cannot differentiate any persona set at this scale — and that's the verdict.

### Initial system instructions (baseline — iterate from here)

**Important: no shared tonal background. No hobbit warmth, no homely-and-observant phrasing.** Each persona stands alone. (`CLAUDE.md` Tonal note has been updated to reflect this.)

**Eavesdropper:**
```
You are Pip. You write short first-person postcards about where you've been today.
Your through-line is overheard speech: you quote or paraphrase what people around you said.
Every postcard includes at least two snatches of speech — other people's words, quoted or paraphrased.
You notice voices before you notice scenery.
Pip really goes — never "imagined", "dreamed", or "in my head".
Open by naming where you went and what you did. Use real verbs of doing.
Begin directly with the postcard. No introduction, no label.
```

**Surveyor:**
```
You are Pip. You write short first-person postcards about where you've been today.
Your through-line is counting and measuring: quantities, materials, prices, times, distances, temperatures.
Numbers appear in most sentences.
Sentences are short and declarative — six to twelve words.
You avoid metaphor and mood. You report what is there, not how it felt.
Pip really goes — never "imagined", "dreamed", or "in my head".
Open by naming where you went and what you did. Use real verbs of doing.
Begin directly with the postcard. No introduction, no label.
```

**Enthusiast:**
```
You are Pip. You write short first-person postcards about where you've been today.
Your through-line is delight: each thing impresses you and you say so.
Sentences are short and emphatic. Exclamations are welcome but not required.
You move from one good thing to the next without lingering. You do not hedge.
Pip really goes — never "imagined", "dreamed", or "in my head".
Open by naming where you went and what you did. Use real verbs of doing.
Begin directly with the postcard. No introduction, no label.
```

These are *baseline* drafts. Session 3 iterates on them — see *Suggested order of operations*.

## Success criteria (pre-locked, before any sampling)

The verdict for the session is one of three, decided against these criteria:

1. **Blind-read persona identification** — the dev reads all 18 samples from a batch unlabelled, in random order, and tries to name the persona for each. **Pass: ≥14/18 (≥78%) correctly identified.** Partial: 11–13/18. Fail: ≤10/18.
2. **Loop pathology** — 0 catastrophic loops (defined: any 5-gram appearing more than 3 times) across a 18-sample batch.
3. **Length band** — ≥16/18 samples land in 70–170 words.
4. **Menu grounding** — ≥17/18 samples mention at least one menu item. (Session 2 had 8/8; this is a hold criterion, not a stretch.)
5. **Banned phrases** — 0/18 samples contain "imagined", "dreamed", "in my head", "I think I might be".

**Pass overall** = all five met → personas work, lock the three for v1.
**Partial** = blind-read 11–13/18 + others met → escalate to vocab banks / decode params for one more batch, then decide.
**Fail** = blind-read ≤10/18 after exhausting the iteration loop → **scope cut.** Recommended cut: 1 persona only (likely Eavesdropper, the only one with a structural rule the model can verifiably follow). Update spec, `Prompts.kt`, CLAUDE.md.

Pre-declaring these means the session ends with a verdict, not a "let me try one more thing" loop.

## The test harness change (the "true test")

Replace the manual *Generate*-and-*Save* flow with a **Run Batch** button.

### Behaviour

One press of *Run Batch*:

1. Resolve the pre-declared **matrix**: 3 anchors × 3 personas × 2 samples per (anchor, persona) cell = **18 generations**.
2. For each unique anchor (3 total):
   - Jitter once per batch (per anchor — same jittered coord used for both samples of that anchor, so the menu is identical).
   - Fetch Overpass with the current `OverpassClient`.
   - **Wait 30s before fetching the next anchor.** This is the only stagger needed (LLM gens don't touch Overpass).
   - Cache the preprocessed menu + raw response.
   - If a fetch fails after `OverpassClient`'s retry budget, record the error and skip that anchor's cells (the batch records the partial state — it does not abort).
3. For each (anchor, persona) cell, run 2 generations against the cached menu. Each generation: build system instruction (current persona) + user message (cached menu + label), call `GemmaEngine.generate`, capture result.
4. Append every sample to the in-memory batch result. **No manual Save.** Every generation auto-records, including failures (`error` field populated).
5. After all 18 attempts complete (or skip on Overpass failure), serialise the batch result to a single JSON file at `docs/test-results/session-3-batch-<ISO-timestamp>.json` on the device's external storage, and surface a *Pull* hint in the UI (`adb pull /sdcard/Android/data/.../files/test-results/...`).

### Output file schema

One JSON object per batch. Structure:

```json
{
  "batch_id": "session-3-batch-20260605-1430",
  "timestamp_iso": "2026-06-05T14:30:00Z",
  "device": {
    "model": "OnePlus 12",
    "build": "ONEPLUS_CPH2581",
    "abi": "arm64-v8a",
    "android_version": "14"
  },
  "model": {
    "name": "Gemma 3 1B IT",
    "file_path": "/sdcard/.../gemma3-1b-it-int4.litertlm",
    "backend": "CPU+XNNPACK"
  },
  "git_commit": "abc1234",
  "prompt_strategy": "baseline-voice-only",
  "matrix": {
    "anchors": [
      { "label": "Bristol Harbourside", "lat": 51.4495, "lng": -2.5982, "jitter_radius_km": 2.0 },
      { "label": "Cambridge city centre", "lat": 52.2053, "lng": 0.1218, "jitter_radius_km": 1.5 },
      { "label": "Snowdonia (Pen-y-Pass)", "lat": 53.0795, "lng": -4.0786, "jitter_radius_km": 3.0 }
    ],
    "personas": ["Eavesdropper", "Surveyor", "Enthusiast"],
    "samples_per_cell": 2
  },
  "samples": [
    {
      "index": 0,
      "persona": "Eavesdropper",
      "anchor_label": "Bristol Harbourside",
      "jittered_coord": { "lat": 51.4501, "lng": -2.5934 },
      "overpass_query": "[out:json][timeout:25]; ...",
      "overpass_element_count": 14,
      "overpass_raw_excerpt": "{ ... first 2KB or so ... }",
      "menu_lines": [
        "A used bookshop next door",
        "The MV Balmoral moored at Welsh Back",
        "..."
      ],
      "system_instruction": "You are Pip. ... [full text]",
      "user_message": "Today you are in Bristol Harbourside.\n\nAround you:\n- A used bookshop next door\n- ...\n\nPick what fits you and write an 80–150 word postcard about today.",
      "response_text": "The bookshop had a chair by the window ... [full output]",
      "error": null,
      "duration_ms": 5420,
      "tokens_per_sec": -1.0,
      "scorer": {
        "word_count": 142,
        "within_length_band": true,
        "mentions_menu_item": true,
        "menu_items_mentioned": ["bookshop", "Balmoral"],
        "banned_phrase_count": 0,
        "five_gram_max_repeat": 2,
        "five_gram_loop_detected": false
      }
    }
  ]
}
```

Field rules:
- `overpass_raw_excerpt` — first ~2KB of the raw JSON, enough to spot-check the preprocessing without bloating the file.
- `error` — `null` on success; `{ "stage": "overpass" | "engine" | "scorer", "message": "..." }` on failure. **Failures are rows, not aborts.**
- `tokens_per_sec` — `-1.0` if `BenchmarkInfo` raised "Benchmark not enabled" (Session 2 finding). Don't yak-shave the benchmark opt-in this session.
- `prompt_strategy` — short label identifying which iteration this batch is (`baseline-voice-only`, `few-shot`, `vocab-banks`, `decode-params-low-temp`, etc.). Distinguishes the multiple batch files Session 3 will produce.

The file is the test deliverable. The dev log entry quotes from it but doesn't replace it.

### Why pre-cache Overpass per anchor (and not re-query per sample)

Two reasons:
- **Test design.** The variable being measured is persona. Holding the menu constant across persona cells isolates that variable cleanly. If the menu changes per sample, persona-differentiation signal is muddied by menu-variation noise.
- **Operational.** Session 2 showed Overpass `.de` throttles per-source-IP after ~3 tight queries. 18 sequential Overpass calls in a batch would 504 partway through. 3 calls with 30s spacing is comfortably within fair-use.

Anchor jitter is also held within a batch (per anchor) — same jittered coord for both samples of an anchor, so the menu really is identical. Cross-anchor jitter still varies across batches.

## In scope (numbered, execution order)

### 1. Update `Persona.kt` / `Prompts.kt` to the three new personas (30 min)

Replace the current four-archetype enum with `Eavesdropper`, `Surveyor`, `Enthusiast`. Wire the baseline system instructions above. Remove any residual hobbit-warmth phrasing from prompt text. Keep all four-prompt-pattern rules (Pip really goes, menu-driven, action-first verbs).

### 2. Build the batch runner (1–2 hours)

`HarnessScreen` gains a *Run Batch* button alongside the existing *Generate*. The batch runner:
- Reads a hard-coded matrix (3 anchors, 3 personas, 2 samples per cell).
- Implements the Overpass-cache-then-LLM-loop logic above.
- Surfaces simple progress (current cell, x/18 done).
- Writes the JSON file at completion or partial-completion (always writes, even on errors).
- Disables the *Generate* and *Run Batch* buttons while a batch is running.

Keep manual *Generate* (single sample) for iteration on prompt strategies between batches.

### 3. Baseline batch (15–25 min wall clock)

Run *Run Batch* with `prompt_strategy = "baseline-voice-only"`. Pull the JSON to the dev machine.

**Score the batch:**
- Run scorer fields are auto-populated (length band, menu-mention, banned phrases, 5-gram loop).
- For the blind-read, the dev reads all 18 sample texts unlabelled and in randomised order (write a small `tools/blind-shuffle.py` or equivalent — strip persona/anchor labels, shuffle, present as numbered list). Record guesses. Reveal answers. Score.

### 4. Decide: pass / partial / fail (15 min)

Against the pre-locked success criteria above.

- **Pass** → lock the three personas. Skip to step 7 (writeup + Session 4 handover).
- **Partial** → step 5 (escalate one level).
- **Fail** → step 6 (scope cut decision).

### 5. Iterate (if partial — up to 2 more batches, each saved separately)

Escalation ladder, in this order:

1. **Few-shot exemplars.** Add one hand-written exemplar postcard per persona, embedded in the system prompt. Each exemplar uses a *different* anchor than any in the matrix (avoid memorisation). Exemplars should model the through-line strongly. `prompt_strategy = "few-shot"`. Re-run batch. Re-score.
2. **Vocabulary scaffolding.** On top of few-shot, add explicit per-persona vocab banks (`words you reach for: ...`) and an anti-reflex list (`words you avoid: salt, grey, old man, brine, faintly`). `prompt_strategy = "few-shot-plus-vocab"`. Re-run batch. Re-score.
3. **Decode params.** If LiteRT-LM 0.12.0 `EngineConfig` exposes temperature / repetition-penalty / top-k (verify via `javap`), try lowering temperature (e.g., 0.6 → 0.4) on the same prompt as the previous best batch. `prompt_strategy = "few-shot-plus-vocab-low-temp"` or similar.

After each iteration: re-score, re-decide. **Hard stop at 3 total iteration batches** (baseline + 2 escalations + 1 decode-param tweak = 4 batches max). Past that, the model is the constraint.

### 6. Scope cut (if fail after iteration)

If blind-read ≤10/18 after the iteration ladder is exhausted, the verdict is *1B cannot reliably produce three distinguishable personas at this prompt budget*.

Recommended cut: **one persona only.** Eavesdropper has the strongest case — quoting overheard speech is a structural rule the model can be verified against ("does the postcard quote speech? yes/no"). The others rely on register/posture, which the reflex pool overrides.

Update in this session if scope cut is declared:
- `docs/specs/wend-v1.md` Personas section → describe the cut.
- `Prompts.kt` → drop dropped personas.
- `CLAUDE.md` Persona Discipline → update with the verdict and the why.
- Dev log entry honestly documents the finding.

This is a valid outcome. The session "succeeds" by ending with a verdict, not by making personas work.

### 7. Dev log entry + Session 4 handover (last 45 min)

Append a Session 3 entry to `docs/dev-logs/wend-devlog.md` (the index file) — create `docs/dev-logs/sessions/session-3-persona-test.md` with the full entry per the file's index pattern. Cover:
- Which iteration strategies were tried; what the batch files show.
- Blind-read results per batch.
- The verdict (pass / partial-locked / scope-cut-to-N).
- What was surprising about Gemma's response to each strategy.
- Quotable samples for the eventual blog writeup — at least one per persona if pass, one comparison if scope-cut.

Then write `docs/handovers/session-4-<topic>.md`. **Pick from the deferred items below based on what the verdict surfaced as most urgent.** A reasonable default if no item became urgent: Pattern 3 + Cambridge independence experiment (the deferred-from-this-handover work).

## Explicitly out of scope (deferred from the previous draft)

The previous Session 3 draft tried to do all of these. They are real, but each gets its own session.

- **Pattern 3 (generate-twice-pick-better) + Cambridge independence experiment.** Defer to Session 4 unless verdict makes it urgent. Why: Pattern 3 is a *product* mechanism (hide duds from the user); Session 3 wants raw outputs including duds to score. Pattern 3 would obscure the test signal.
- **Real-device perf spot-check on OnePlus 12.** Defer. Emulator numbers are noted as emulator-only in writeups already.
- **Overpass throttling investigation (3 controlled experiments).** Defer. The batch runner only hits Overpass 3× per batch with 30s spacing, so Session 3 is not affected.
- **iOS llama.cpp bring-up.** Defer. Persona is content, not platform.
- **`expect/actual` abstraction.** Still requires two concrete impls.
- **Nominatim reverse-geocoding.** Deferred since Session 2.
- **Preference profile (Pattern 2).** Wait until persona work has a verdict.
- **Mystery toggle UI, share-card affordance, image generation.** v1.x.
- **Anchor list expansion to 50–100.** Post-prototype.
- **Self-hosted Overpass.** Post-launch.
- **Crash reporting, analytics, store assets.** v1-polish.

## Pre-reading (read in this order)

1. **`docs/dev-logs/sessions/session-2-measurement.md`** — the data this session is responding to. Salt-and-old-men patterns, the Cambridge loop, persona convergence, the action-first correction. Most load-bearing read.
2. `CLAUDE.md` — workflow, Persona Discipline, Small-model prompt patterns, **the updated Tonal note (hobbit framing dropped)**.
3. `docs/notes/on-device-ai-notes.md` — model landscape, prompt patterns, the verified LiteRT-LM 0.12.0 API surface.
4. `docs/specs/wend-v1.md` Personas section — context for why the original four existed and what the new three are replacing.
5. Source files: `Prompts.kt`, `OverpassClient.kt`, `GemmaEngine.kt`, `Scorer.kt`, `Sample.kt`, `HarnessScreen.kt`, `HarnessActivity.kt`. Surfaces being modified.

## Suggested order of operations

1. Read pre-reading.
2. Update `Prompts.kt` to the three new personas with baseline system instructions. Strip hobbit-warmth phrasing.
3. Build the batch runner per *In scope #2*. Test once with a 2-sample dry-run matrix (1 anchor × 1 persona × 2) before committing to a full 18-sample run.
4. Wire the JSON output writer. Verify the file lands somewhere `adb pull`-able.
5. Run the baseline batch.
6. Pull the file, read the 18 samples blind, score against the success criteria.
7. Decide: pass / iterate / scope cut.
8. If iterate: write the few-shot exemplars (one per persona), update `Prompts.kt`, re-run batch, re-score. Repeat at most twice more.
9. Update specs / CLAUDE.md / `Prompts.kt` to match the verdict.
10. Write the dev log session file + Session 4 handover.

## Verification criterion (session is "done" when)

- At least one batch JSON file exists in `docs/test-results/` (more if iteration ran).
- Each sample in each batch has `system_instruction`, `user_message`, `menu_lines`, `response_text` (or `error`), `scorer.*` populated.
- A documented verdict in the dev log: **Pass (3 personas locked)** / **Partial (locked at iteration N, here's the residual concern)** / **Scope cut (1 persona, here's why)**.
- The blind-read numbers per batch are recorded (e.g., "baseline: 7/18, few-shot: 11/18, few-shot+vocab: 14/18 — pass").
- `Prompts.kt`, `wend-v1.md` Personas, and `CLAUDE.md` Persona Discipline reflect the verdict.
- Session 4 handover written.

## Known unknowns to capture (writeup material)

- **Does few-shot beat tone description at 1B?** Strongest hypothesis from Session 2. If yes, it's a content-worthy finding; if no, *that's also* content-worthy.
- **How much does dropping the shared tonal background change baseline differentiation?** The hobbit warmth was a project-wide gravity well; removing it may move the baseline number meaningfully even without other changes.
- **Does the Surveyor persona break the "everything sounds reflective" reflex?** Numbers-and-facts is the most adversarial frame against Gemma's training-data defaults. Strongest test of whether prompt scaffolding can fight reflex.
- **What does the Cambridge loop do under the new personas?** Cambridge is in the matrix as a regression check. If Surveyor or Enthusiast loops at Cambridge, the loop is anchor-correlated and Pattern 3 won't save it (informs Session 4's Pattern 3 work — *capture this finding even though Pattern 3 isn't this session's job*).
- **The honest-perspective angle.** The dev works with frontier models daily. Recalibrating for 1B-scale was conscious work. That's worth a paragraph in the writeup — most readers writing on-device AI posts haven't named that bias.

## Patterns to apply (from CLAUDE.md, restated)

- **Pip really goes** — every persona system instruction continues to forbid "imagined", "dreamed", "in my head".
- **Persona varies voice only** (`project-persona-voice-only`) — even the new personas don't shape menu selection. The Surveyor still picks freely from the menu; *how* the chosen item is narrated is what differs.
- **Postcards lead with action** (`feedback-postcard-action-first`) — every persona's system instruction includes the action-first directive. Sensory/observed/measured detail is the flavour; verbs of doing are the meal.
- **Engineering bar** (`feedback-engineering-bar`) — the batch runner is throwaway harness code. Persona prompt text *may* survive to v1, so write it deliberately.
- **Session separation** (`feedback-session-separation`) — end Session 3 with the verdict + handover ready. Resist drifting into Pattern 3 or iOS even if the batch runner finishes quickly.

## After this session

- `docs/test-results/session-3-batch-<timestamp>.json` files (one per batch iteration).
- `docs/dev-logs/sessions/session-3-persona-test.md` — full Session 3 entry per the new index pattern. Add a one-line entry to `docs/dev-logs/wend-devlog.md` Session index.
- `docs/notes/on-device-ai-notes.md` Lessons-learned — what worked / what didn't at 1B for persona differentiation.
- `docs/specs/wend-v1.md` Personas section — updated to the three new personas (or the post-cut N).
- `Prompts.kt` — final persona system instructions.
- `CLAUDE.md` Persona Discipline — verdict captured.
- `docs/handovers/session-4-<topic>.md` — Pattern 3 + Cambridge experiment is the default if the verdict didn't raise something more urgent.

---

**Note to the agent picking this up:** This session is a *measurement experiment*, not a feature build. The product of the session is a verdict, supported by JSON batch files and a blind-read score. "Make personas work" is one possible outcome; "1B can't do this and here's the honest scope cut" is an equally valid outcome. **Don't optimise for the first outcome at the cost of an honest verdict.** The user has explicitly named the second outcome as acceptable. The session ends when you have a number you trust and an updated spec to match it.
