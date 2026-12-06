### Session 17 — Guesser-eval loop, Step 0 (proof-of-concept): the leak is fame, not the name

**Thread E of the post-14b roadmap — the feedback instrument.** Goal (from [`session-17-guesser-eval-loop`](../../handovers/session-17-guesser-eval-loop.md)): make "is it guessable?" a *measurable* signal by running a no-lookup guesser against the openers, mimicking a real player. Step 0 was the explicit opening move — no code, run guessers over the existing S16 batch, get a first read and decide whether the runner is worth building. It was, and it surfaced a sharper finding than expected: **the leak definition the investigation has been carrying was scored from an omniscient seat, and the real leak vector is place *fame*, not place *naming*.**

Full data + tables: [`docs/test-results/session-17-step0-guesser-eval-poc.md`](../../test-results/session-17-step0-guesser-eval-poc.md).

#### What was run (no code)

Corpus: the S16 batch `session-16-wikivoyage-openers-all-anchors-20260619-1600.json` — all 24 cells (8 anchors × 3 runs), picked opener each. Two passes, each = 24 fresh-context Agent guessers, **one opener per agent, opener text inline only** (no anchor label / menu / conversation context → no answer-leak path), **no tools / no web / no file lookup** (0 tool calls each, confirmed) — a player with no internet.

1. **Ceiling pass** — a knowledgeable, well-travelled guesser. Asked to cite what it keyed on and whether it *triangulated* from described detail or was *handed* a name off the page.
2. **Median pass** — a casual player: knows famous cities/landmarks/parks + broad cultural markers, explicitly **not** small villages / regional galleries / niche institutions / named fells. Asked to flag niche-vs-common per cue, and to say what it could reach **if the niche names were stripped** (the cleanest triangulation read).

The spread between the two passes is the measurement.

#### Results

- **Ceiling: 24/24 correct** at town level, high confidence — a useless 100% on its own, which is the point: an omniscient judge can't distinguish a giveaway from a clue.
- **Median: splits cleanly into three groups** —

| Group | Casual-player experience | n | cells |
|---|---|---|---|
| **G1 — Fame giveaway** | Solved from famous landmarks/mountain; still solvable names-stripped. Intrinsic to the anchor. | **12** | Edinburgh ×3, Snowdonia-via-Snowdon ×3, York ×3, Cambridge ×3 |
| **G2 — Copy-to-win on an obscure name** | Wins only by *copying the printed town name* while admitting it doesn't know the location. Fixable. | **8** | Keswick 10/11, Whitstable 13/14, St Ives 18/19/20, Bristol 00 |
| **G3 — Real guessing headroom** | No copyable name; casual reaches region/type, expert pins town. The design sweet spot. | **4** | Bristol 01/02 (Banksy), Keswick 09 (fells+pencil), Whitstable 12 (oyster beds) |

#### The finding — leak is player-relative, and the vector is fame

The session's load-bearing correction (driven by user pushback mid-session): **"the town name is on the page → leak" is wrong because it scores from a seat that knows all geography.** A leak is player-relative — a giveaway is only a place a *typical* player resolves *without* knowledge. Two results settle it:

1. **Bare-naming an obscure place did nothing for the median player.** On "started at Llanberis" (07) and "into Keswick" (11) the casual guesser flagged the names as niche/unplaceable and reached the region from *other* cues (Snowdon's fame, slate, "fells"). So those bare namings — which an earlier draft called "the 3 true leaks" — **are not leaks.** What leaks the region is *Snowdon being famous*, not the village being named.
2. **Fame is the dominant, largely-intrinsic leak vector (G1 = half the cells).** You can't write a real Edinburgh / York / Cambridge / Snowdon day without invoking landmarks a casual player knows. Hiding them = mush. For famous anchors the game is inherently easy; the lever is *rules* (guess granularity, fewer clues), not prose.
3. **The one fixable leak is narrow: G2's copy-to-win.** 8 cells where the player wins purely by transcribing the printed token ("Tate St Ives" → "St Ives"). Not printing the exact answer-token converts each into a G3 puzzle *without* touching the texture — same lever as "the Minster" vs "York Minster", applied where the town is obscure enough that hiding the token changes the game.
4. **G3 proves the design works AND that richer data — not less — produced it.** Banksy, graphite, oyster beds are what let the casual player reach the region at all. Stripping names "for safety" deletes exactly this → back to mush. The enemy is mush, not leaks.

**Guess-match granularity is a confirmed difficulty knob:** region-level answers (Snowdonia / Lake District / Cornwall) weaken G2's copy-to-win and keep G1 easy; town-level makes every printed-token cell a giveaway. A real planning-step decision.

#### Methodology

- **Closes the #14 gap (scorer-novel ≠ user-extractable) by making user-extraction measurable** — and shows the measurement requires a *knowledge-stratified guesser spread*, because a single omniscient judge returns a flat 100%. **#25 candidate (evaluation principle):** *at small-model scale, substitute a knowledge-stratified guesser spread (ceiling vs median player) for eyeballed user-extraction; the gap between knowledge levels is what separates a giveaway from a clue — a single all-knowing judge cannot.* Triad with #14 + #24.
- Refines [[feedback-answer-leak-definition]]: leak is player-relative (resolves-without-knowledge), the enemy is mush not leaks, and omniscient/substring judges over-count — updated in memory + MEMORY.md this session.
- Kept AI-driven ([[feedback-ai-driven-choices]]): guessers reason from text only; our scoring grades guess-vs-truth + buckets the reasoning; the anchor-token grep is a logged descriptive field, never the leak metric.

#### What it means for the build (thread E)

- **Loop is viable → build the runner.** Fresh-context guessers gave clean, attributable reasoning; the spread is the fitness function.
- **The runner needs ≥2 knowledge tiers**, not one — ceiling + median minimum. Primary outputs: G1/G2/G3 distribution + per-cell failure reasons. Raw correctness is not a metric.
- **Iteration target:** grow the G3 band by killing G2's copy-to-win (don't print the obscure town's exact token) — *not* by stripping texture. Feeds thread B (V5 form-rotation) and any opener-prompt work with a real signal.
- **Untested:** progressive-clue scoring (Step 0 was opener-only; the S13b recorder JSONs carry the clue cells) — the next cut after the runner.

#### Honesty / limits

- Spike-grade, N=1 per cell per tier, single batch. Claude-as-median can't truly un-know geography → bias is *toward* over-solving, so G3 (real headroom) is if anything understated. The "if-stripped" answers are the load-bearing signal (resolvable-from-non-name cues, which Claude can reason about honestly even knowing the answer).
- No code, no build, no measurement against the device — pure offline analysis over existing JSON. ~fits the Step 0 scope in the handover exactly.

#### Verification

- 48 guesser agents run (24 ceiling + 24 median), 0 tool calls each (no lookup, confirmed in usage), all returned structured guesses.
- Results doc written with both passes, per-cell tables, and the three-tier text-property + spread analysis.
- No source changes; no tests to run.

#### Not in scope / follow-ups

- The automated runner (offline over pulled JSON, ≥2 knowledge tiers) — the build, next.
- Progressive-clue scoring over the recorder JSONs.
- Guess-match granularity decision (region vs town) — planning step.
- #25 promotion pending a second corpus / the runner corroborating the spread.
