# Session 13.1 — Multi-seed diagnostic: prompt-bite vs sampler-roll

A short, in-flight session that started as a prompt-direction experiment and ended as a methodology check. Reading the post-13.0 Probe 5h output, the user observed the clues felt "very vague" — many cells defaulting to generic surface descriptions (a red jacket, a distant bell, a stone roof) when the model demonstrably knew distinctive locale things (エビスや, *kaba*, scone, St Stephen's Tavern). The hypothesis: refine CLUE_VOICE + lens prompts toward distinctiveness + local-naming, see whether direct prompt suppression of the generic-descriptor reflex (lever #10) would surface the named alternatives.

The change shipped, the rerun completed, the comparison looked mixed but reasonable. Then the seed-rotation diagnostic ran. **0/7 v9 wins survived seed rotation. 5/8 regressions stayed stable across seeds, 3/8 recovered.** The picture flipped: the prompt rewrite hadn't earned any of its apparent wins; the apparent wins and apparent regressions were both single-seed roll noise on roughly the same reachable distribution.

The session reverts v9 cleanly and adds a provisional methodology principle: **single-seed prompt comparisons cannot reliably attribute output differences to prompt direction at small-model scale**. The path forward is the structural lever — Probe 6 (sampler variance + selection) — which the seed-rotation evidence shows would lift the missed wins (kaba, エビスや, scone, etc.) from baseline prompts alone, without needing v9.

## The v9 rewrite — what was added, what was dropped

Three concrete edits to `Prompts.kt`:

1. **CLUE_VOICE** — replaced the third paragraph's permissive "Use specific, concrete words — name what you saw, even if the word is a regional or foreign one" with a directive carrying two clauses:
   - Local-naming: *"Name what you saw the way it would be named locally — use the local word where you know one, even if it's foreign."*
   - Distinctiveness: *"Pick the kind of detail that only here would have — what's around Pip is full of those, even small ones."*

2. **GUESS_OPENER** — added a single sentence into the "Notice the day through specifics" paragraph: *"When you name what you ate, who you saw briefly, or what you held, use the local name where you know one — a detail named locally narrows where Pip is."* Targeting the connective tissue between menu items (where the opener was going generic — "I sat at a wooden stool", "a woman in a dark coat").

3. **Per-lens audit per principle #17** — dropped redundant "use specific words" lines from Watcher / Forager / Walker / Architect, trusting the new CLUE_VOICE clause to carry them. Kept the Sound lens-specific anchor clause as a separate lever (Sound has its own failure mode — sounds are intrinsically locale-thin).

Strategy bumps: `gemma4-e2b-temp08-opener-writer-v3-local-naming` and `gemma4-e2b-temp08-clue-cells-v9-distinctiveness`. PromptsTest updated to drop the obsolete ARCHITECT "fit the place" assertion; 129 tests green.

## The first read — single-seed comparison looked mixed-but-reasonable

Compared the v9 batch (06-15 10:56, seed-288) against the v8 baseline (06-15 09:51, seed-288). Median word count 29 → 32, 45/48 cells produced different text. Qualitatively classified each cell as a win, regression, or neutral:

**Apparent wins (7 cells):**
- Forager Jerusalem-j1: bread+honey → *hummus*
- Forager Kawag-j1: sake from Ide → cup at エビスや
- Forager Venice-j1: water → dried fish *sardine* at Osteria Ae Spezie
- Walker Venice-j1: cobblestone alleyway → cobblestones near Osteria Oliva Nera + canal + Trattoria da Denis
- Walker Venice-j3: damp cobblestones → near the library, smell of damp stone and old paper
- Sound Jerusalem-j2: distant bell → clatter of dishes from **Rimon**
- Architect Jerusalem-j2: roof of Burnt House → roof of Al-Yaqoubi Mosque

**Apparent regressions (8 cells):**
- Watcher Jerusalem-j1: ***kaba*** → "long, dark robe"
- Walker Kawag-j1: **エビスや + red telephone box** → "smooth grey stones + bicycle rental"
- Walker London-j4: **Trafalgar Square** → "station out onto the pavement"
- Linguist Kawag-j1: "Japanese characters" → "bright red characters"
- Linguist Kawag-j2: "black characters near sports pitch" → "white chalk marks"
- Linguist London-j4: menu at **Aubaine** → "small signs in the window of the pub"
- Forager London-j2: "**scone**" → "small pastry from a vendor"
- Watcher London-j2: dark coat at **St Stephen's Tavern** → "at the bar"

Reading this single batch, the rewrite looked roughly even with a slight tilt toward regression on the strongest baseline cells. The provisional conclusion at this point was: "the wins don't clearly outweigh the regressions; need multi-seed verification before committing."

That instinct was right; the magnitude of what multi-seed verification would actually show was not anticipated.

## The seed-rotation run

The seed-rotation diagnostic ran the same v9 prompts with a rotated generator seed offset (288 → 5288) while pinning the gate seed offset (5000 unchanged) so the same lenses gated yes/no across runs. First attempt produced a 48/48 byte-identical batch — turned out the activity passed `seedOffset = 288` explicitly, overriding the runner's default that the first edit had moved. Second attempt (offset moved at the activity level) produced 45/48 cells different — seed rotation working as intended.

The check on the 8 regression cells:

| Cell | Lens | Baseline-lost token | v9 seed-288 | v9 seed-5288 |
|---|---|---|---|---|
| Jerusalem-j1 | WATCHER | *kaba* | ✗ | ✗ |
| Kawag-j1 | WALKER | エビスや + red telephone box | ✗ | **✓ recovered (エビスや)** |
| London-j4 | WALKER | Trafalgar Square | ✗ | ✗ |
| Kawag-j1 | LINGUIST | "Japanese characters" | ✗ | ✗ |
| Kawag-j2 | LINGUIST | "characters" (any) | ✗ | **✓ recovered (Japanese script)** |
| London-j4 | LINGUIST | Aubaine | ✗ | **✓ recovered** |
| London-j2 | FORAGER | "scone" | ✗ | ✗ |
| London-j2 | WATCHER | St Stephen's Tavern | ✗ | ✗ |

**3/8 regressions recover under seed rotation. 5/8 stay stably broken under v9 prompts.**

Then the check on the 7 wins:

| Cell | Lens | v9 win token | base | v9 s288 | v9 s5288 |
|---|---|---|---|---|---|
| Jerusalem-j1 | FORAGER | hummus | · | ✓ | · |
| Kawag-j1 | FORAGER | エビスや | · | ✓ | · |
| Venice-j1 | FORAGER | sardine | · | ✓ | · |
| Venice-j1 | WALKER | Osteria Oliva Nera | · | ✓ | · |
| Venice-j3 | WALKER | library | · | ✓ | · |
| Jerusalem-j2 | SOUND | Rimon | · | ✓ | · |
| Jerusalem-j2 | ARCHITECT | Al-Yaqoubi | · | ✓ | · |

**0/7 v9 wins survive seed rotation.** Every "win" was a one-seed roll, not a stable prompt effect.

## What this means

The v9 prompt rewrite is **at best neutral, more likely net-negative**:

- The 7 apparent wins were the rewrite producing different word choices that happened to roll into the named-locale region on seed-288; rolled differently on seed-5288, all wins vanished.
- The 8 apparent regressions split into: 3 that recover under seed rotation (the v9 prompt allows them — seed-288 just happened to suppress them) + 5 that stay stable across seeds (the v9 prompt structurally suppresses them).
- The combined picture: v9 has the same reachable distribution as v8 minus the 5 stable regressions. No clear gain anywhere.

The 5 stable regressions share a pattern. All five are cells where v8 produced a named locale anchor (*kaba*, *Trafalgar Square*, *scone*, *St Stephen's Tavern*, the Japanese-characters language register) and v9 produced a descriptive substitute ("long dark robe", "the station / the river", "small pastry", "at the bar", "bright red / blue characters"). The new CLUE_VOICE clause *"use the local word where you know one"* is hedged — the model interprets "where you know one" as license to skip when uncertain, defaulting to descriptive paraphrase that also satisfies "name what you saw" because the model treats "long dark robe" as naming.

The Sound and Watcher lenses' per-lens "use specific words" lines that #17 audit dropped were doing more work than the audit credited. Their removal was the load-bearing change; the new CLUE_VOICE clause was the substitute. Substitute didn't bite as hard as the original.

The 3 seed-noise recoveries (エビスや, Aubaine, Japanese script) tell a clear story about the framework lever:

The model has the world-knowledge to produce these. The v9 prompts allow them. The single-sample architecture just doesn't always roll into them. **A multi-candidate runner with even a noisy distinctiveness signal would catch them.** This is principle #3 in action — the framework around the model is a higher leverage point than the prompt itself.

## Provisional methodology principle #23

*Single-seed prompt comparisons cannot reliably attribute output differences to prompt direction at small-model scale. Read N=1 prompt-vs-prompt comparisons as hypothesis-generating, not decisive — and never commit a prompt change on N=1 evidence. The cheapest valid test is N≥2 seeds per prompt; even at N=2, the seed-rotation passes through ~half of the "wins" / "regressions" the N=1 read surfaced. A clean reading needs the multi-candidate framework that Probe 6 builds anyway.*

Triad with #1 (variance + selection beats prompt-fitting) and #3 (framework matters more than prompt). #23 names the specific reading-error that #1 + #3 prevent: pattern-matching N=1 deltas as prompt direction when they're sampler roll. The user-facing consequence is real: this session almost committed v9 to the line based on the 10:56 batch alone. Without the seed rotation, v9 would have shipped with worse production output than the baseline it replaced.

## Decision

**Revert v9 → v8.** Single commit; no probe artifact preserved. The dev log entry above is the artifact.

**Move to Probe 6** — sampler variance + scorer-led candidate selection on v8 prompts. The seed-rotation evidence is the design rationale: the model reaches kaba, エビスや, scone, Aubaine, Trafalgar Square, St Stephen's Tavern under v8 prompts — just not every roll. A 3-candidate runner with a distinctiveness scorer should lift those reliably. Probe 6 design follows in the next handover.

Stay on **v8 prompts** for Probe 6's evaluation — holds the prompt-axis constant while measuring the framework-axis (per #5: vary one axis at a time).

## File artifacts

The 06-15 batch JSON files are kept in `docs/test-results/`:

- `session-12.7-batch-probe-5h-clue-cells-v8-20260615-0951.json` — v8 baseline, seed-288 (the canonical 13.0-validated state)
- `session-12.7-batch-probe-5h-clue-cells-v8-20260615-1056.json` — v9 distinctiveness, seed-288 (the rewrite's first read)
- `session-12.7-batch-probe-5h-clue-cells-v8-20260615-1253.json` — v9 distinctiveness, seed-5288 (the seed-rotation diagnostic; filename retains `v8` because the runner's `batchIdPrefix` hardcodes it)

The 06-15 11:44 batch is also on disk — that was the failed first seed-rotation attempt (byte-identical to the 10:56 because the activity override won). Keeping it as evidence of the diagnostic process.

Two rendered representative-run files are committed alongside:

- `session-12.7-representative-run.md` — the baseline (v8)
- `session-13.0-representative-run-v9-distinctiveness-20260615.md` — the v9 single-seed read

The seed-5288 batch was not rendered as a representative-run file; the comparison tables in this entry are the artifact.

## What the next session does

The handover for Probe 6 is the next document. Design questions to settle before building:

1. **N candidates per cell** — start at 3? Higher costs more emulator time per batch (current Probe 5h is 48 cells × ~70s = ~55 min; N=3 would be ~2h45min). Trade-off: more candidates = more chances at the distinctive word, diminishing returns past N≈5.
2. **Scorer composition** — multi-axis to defeat principle #14's "scorer-novel ≠ user-extractable" concern. Candidate axes (each one a 0–1 signal):
   - Menu-mention rate (count of menu items mentioned ÷ N expected)
   - Non-English character presence (1 if the response includes any non-ASCII letter; signal for Linguist + occasional Forager / Watcher)
   - Named-entity rate (proper-noun count post first-word; rough but cheap)
   - Lens-specific slot fill (Forager: food-noun present? Architect: building-noun present? — a one-liner per lens)
3. **Pick rule** — sum-of-normalised vs lex-rank vs weighted-sum? Simple sum is probably enough at N=3.
4. **Recording** — write all N candidates + scores into the batch JSON so the post-hoc qualitative read can second-guess the picker.

The Probe 6 handover will lay these out as a single decision document for sign-off before code.
