### Session 4 — Single persona, Pattern N, and a hidden loop the scorer didn't see

**Headline:** Collapsed three orthogonal personas to one base "Pip" voice. Wired offline Pattern N evaluation. Ran a 48-sample batch across 16 distinct OSM locations spanning London / Mt Fuji (Kawaguchiko) / Old City of Jerusalem / Venice (San Marco). Result: **0/48 catastrophic loops as scored, 1/48 true loops** — and the one true loop was hidden from the scorer by a sub-token tokenisation bug that whitespace-splitting 5-gram detection can't see. Pattern N still picked the right sample at every anchor, but accidentally (via length-band failure), not deliberately. The session ended with the realisation that we are within one weekend's work of "good enough to ship v1" and locked a definition-of-done as the next session's gate.

**The architecture decision — variance + selection, not persona-fitting.** Going into the session we had three orthogonal personas and a known 8% catastrophic-loop rate from Session 3. Two things crystallised when we looked at the data together:

1. **Persona differentiation is paused, not dead.** At 1B, asking Gemma for three structurally distinct voices is a content-shape lever (Surveyor's "numbers in most sentences" is followable, just dangerous) more than a voice lever (the prose reads as one register regardless of system instruction). Session 3 couldn't distinguish "personas differentiate" from "personas all converge" without a blind read we never ran.
2. **One persona with N samples is the same compute cost as N personas with 1 sample each, but cleaner to measure.** If voice-variation at 1B isn't a thing, there's no reason to spend prompt budget on per-persona personality. Spend the budget on *more samples* and let the picker do the differentiation work.

So personas collapsed to a single `Persona.BASE("Pip")` with a rewritten calmer prompt. Drops the "delight" / "numbers" / "overheard speech" through-lines. Adds explicit permission to switch register (*"You can be warm, curious, or matter-of-fact as the day calls for it"*) — the direct lesson from Surveyor's failure mode (prompts that strip the model's escape hatches loop).

**The matrix change.** 4 anchors × 4 jitters × 1 persona × 3 samples = 48 samples over 16 distinct OSM locations. **Test anchors are deliberately international**: Central London, Mt Fuji (Kawaguchiko), Old City of Jerusalem, Venice (San Marco). Three of four are outside v1's UK-only scope (which holds) — they're *stress-test* anchors chosen to find failure modes the UK-only batches couldn't surface: non-English place names, non-Latin character sets, dense-historic-religious geography, OSM coverage variation.

**The Pattern N eval script.** Offline Python tool (`tools/pattern_n_eval.py`) that reads a batch JSON, groups samples by (anchor, jitter_index), and reports raw / Pattern 2 / Pattern N stats with a counterfactual picker that mirrors what a v1 product wrapper would do: prefer no-loop → in-band → no-banned → near-band-centre → stable tiebreak. Also reports per-anchor loop rate and Jaccard menu-overlap between jitter pairs (does jitter actually produce different menus?).

**Headline numbers from the 48-sample batch:**

| Criterion | Raw 48 | Pattern 2 (best-of-2) | Pattern 3 (best-of-3) |
|---|---|---|---|
| 5-gram loops *(as scored)* | 0/48 | 0/48 | 0/16 |
| 5-gram loops *(true, incl. sub-token)* | **1/48 (2.1%)** | 0/48 | 0/16 |
| Out of length band (70–170) | 11/48 (22.9%) | 2/48 (4.2%) | 0/16 (0.0%) |
| Banned phrases | 2/48 (4.2%) | 0/48 | 0/16 |
| Menu grounding | 48/48 (100%) | 48/48 | 16/16 |

Compared to Session 3 (3 personas × 4 anchors × 4 samples, raw): **catastrophic-loop rate 8.3% → 2.1%** (true) or **0%** (as scored). The base prompt eliminates 75% of catastrophic loops by removing the per-persona structural rules that were creating loop attractors. Pattern N takes out-of-band from 22.9% to 0% — the safety net is doing real work even with the scorer hole.

**The hidden Kawaguchiko "mura" loop.** Sample #16 (Mt Fuji j2) decoded for **74 seconds** and produced 6,394 characters:

> *"Mt Fuji! The air up here smells like pine and something… sweet? I spent most today watching the snow drift down over the chapel here at Kawaguchiko-dera-mura-mura-mura-mura-mura-mura-mura-mura-mura-mura-mura-mura…"* — **1,243 repetitions of "mura"**.

Scorer reported `word_count=31, five_gram_max_repeat=1, loop_detected=false`. Why: it splits on whitespace, then trims `,.!?;:"'` — **hyphens are not in the trim set**, so `"Kawaguchiko-dera-mura-mura-mura-..."` is *a single word* to the tokenizer. The 5-gram check never sees the repetition.

A second Kawaguchiko sample (#20) shows the same failure trying to form: *"Kawaguchiko-mura-san-bashi"* — three Japanese place-name suffixes glued and looping, pulling out after only a few tokens. **Hypothesis:** Gemma's tokeniser fragments transliterated Japanese place names into Latin-character sub-tokens (`Kawaguchiko`, `dera`, `mura`, `san`, `bashi`). Once the model emits one of these suffixes, the local next-token statistics make repeating it very cheap. This is a *new* loop attractor specific to non-English place names — structurally similar to Bristol/Cambridge English-token attractors, but in sub-word space. Anchor-correlated (both Kawaguchiko, none at the other three anchors). For UK-only v1 this is moot; for post-v1 world expansion it's a real concern.

Pattern N picked the right sample at Kawaguchiko j2 (chose #15 over #16 over #17) — but for the wrong reason: #16 self-truncated to 31 words, failing the length band, which the picker uses as a higher-priority tiebreak than loop detection. **The safety net worked here accidentally.** If a future sub-token loop generated 75 words before exploding, the picker would happily pick it.

**Implication: the scorer needs a sub-token check before any subsequent "0 loops" headline is trustworthy.** Two fixes: split tokens on `-` as well as whitespace, or add a character-substring repetition check (e.g. flag any 4-char alphanumeric substring appearing > 50 times). Both would catch #16. Trivial Kotlin patch — the gate for Session 5.

**Data spotlight.** Two anchor-correlated patterns worth carrying forward beyond the loop story:

- **Jitter variance is real, except at Jerusalem.** Jaccard menu-overlap between same-anchor jitter pairs: London / Kawaguchiko / Venice all have median ≤0.18 (very different menus per jitter). **Jerusalem is 0.33–0.82** — the 0.5km radius is too tight for the Old City's ~1km² footprint, so jitters overlap. Predicted at the radius-choosing step, confirmed empirically. Test-anchor problem, not v1.
- **Length-band misses cluster at Venice.** 5/12 Venice samples cross 170 words; mean 162. Other anchors median 124–149. **Anchor-correlated length bias is real** — Gemma's training data is loaded on Venice and the model wants to spend it. Likely persists wherever Gemma has strong topical knowledge (Paris, Rome, Kyoto). Pattern N filters it out from displayed output; worth tracking if the bias bleeds into UK anchors with strong training-data presence (Edinburgh? London itself?).

**Voice convergence — what we fought in Session 3 is now what we want.** Same Pip across London / Fuji / Jerusalem / Venice, recognisably one voice. Sample #02 opens *"Right then! Central London's buzzing as always."* Sample #37 opens *"The city smells like salt and something else — something floral and sweet you can't quite place."* Same persona prompt, four different anchors, recognisably one diarist. The collapse to single persona traded persona-differentiation (which 1B couldn't deliver) for voice-coherence (which is what the product actually needs).

**Prose quality — honest soft observations not captured in the auto-scorer:**

- **The voice registers chippier than "calmer base" aimed for.** Exclamation marks, "amazing", "beautiful", "impressive" surface frequently. The Enthusiast tonal inheritance persists despite the explicit rewrite. Mitigable with concrete in-prompt examples, not more adjectives.
- **Geographic confabulation around the menu.** Sample #12 mentions *"Hakata-style ramen"* at Mt Fuji (Hakata is in Fukuoka, 1,000km away). The menu had a real hōtō shop; the model knew *"Japan → ramen → famous styles"* and reached for the famous one. No prompt fixes this — it's a 1B-parameter limit on world knowledge depth.
- **Confabulated venue interactions.** *"I sat at their table for ages listening as they explained how they made them!"* The model fills plausible texture. Reads natural; technically a hallucination beyond what the menu authorised.
- **Reflex pool is anchor-dependent.** Session 2 found "salt and old men" surfacing in 4/8 UK samples. This batch: Venice still gets salt; London / Kawaguchiko / Jerusalem don't. Different anchors invoke different reflex pools, which means single-persona variety comes partly from anchor variety, not just sampler temperature.

**The stopping-point reckoning.** Looking at the data honestly: 48/48 menu grounding holds across non-UK anchors and non-Latin character sets (Hebrew, Japanese, Arabic, Syriac all quoted verbatim by Pip and rendered correctly). Voice is coherent. Pattern N filters duds. The remaining problems are *engineering problems we can fix on our end* (scorer patch, picker post-processing, retry-on-thin-menu, length-budget bump) — not *model problems we can't*. **The test bench is producing reliable enough output that the foundation is stable enough to start running controlled comparative probes against** — which is where the investigation actually generates portfolio value.

Phrased the other way: continuing to iterate the foundation in isolation has diminishing returns. The next round of refinement that actually moves the investigation forward is *comparative* — what does a bigger model buy you, what does few-shot buy you, what does real weather injection buy you, where's the hosted-model breakpoint — not another round of monolithic prompt iteration.

**The v1 architectural shape that crystallised in this session:**

1. Daily: pick anchor uniformly at random from the curated UK list.
2. Jitter, fetch Overpass. If menu thin (< 5 items), retry jitter up to 3 times. If still thin after retries, mark anchor `valid=false` and pick another.
3. Once a good menu is in hand, generate Y postcards (single persona — current thinking is Y=9, same compute cost as a 3×3 persona×sample design but cleaner to measure).
4. Sanity-check + score all Y candidates. Post-process the winner (strip intro leaks, trim to length-band ceiling on sentence boundary).
5. Pick the best with the picker; discard the rest.
6. Log failures with structured reasons (`loop` / `out_of_band` / `banned_intro` / `confab_geography` / etc.) so the scorer/picker can be tuned over time. Closest approximation to a "learning loop" within v1's scope.

**Length budget grows.** Currently 80–150 words. Bumping to **150–300** in Session 5. It's a once-a-day artefact; more time should land on it. The model wants to write more about content-rich anchors — work with that, don't fight it.

**Material worth using in the writeup:**

- **The "variance + selection" framing.** v1's quality story is no longer *"make one good prompt"* — it's *"produce N candidates and pick the best."* This is a transferrable design pattern for any small-model narrative product.
- **The hidden mura-loop.** A 1,243-rep catastrophic failure that the obvious 5-gram check misses because of one missing character in the trim set. Concrete, memorable, narrates *"if you write a quality metric, write the failure mode that breaks it"* in one paragraph. Quote the *"Kawaguchiko-dera-mura-mura-mura-mura-mura-mura"* string verbatim — it tells the whole story.
- **The voice-coherence pivot.** *"Multi-persona didn't differentiate at 1B"* → *"single persona with sampler-driven variance is what produces shippable variety."* One paragraph that re-frames the entire persona discussion of Sessions 2–3.
- **The non-English anchor stress test.** Hebrew, Japanese, Arabic, Syriac all round-trip cleanly through the Ktor + kotlinx.serialization + Gemma stack. The mechanism generalises, *modulo* the sub-token loop attractor in transliterated place names. *"Pip went to Jerusalem and Kawaguchiko in the same week"* is a memorable artefact.
- **The scope-creep refusal.** Naming *"we are within shipping distance"* and choosing to lock a definition-of-done over more iteration is itself a portfolio-relevant decision worth narrating. Most writeups on on-device AI optimise for "make it better"; this one optimises for "ship the proof."

**Postscript — the framing landed harder than "stabilise to ship".** The Session 4-to-5 conversation clarified that the `prototype-llm` branch is a *feasibility investigation*, not product implementation: *"we need to stop worrying about ship / don't ship. This is all exploring what can be done."* The questions the branch exists to answer: can fully-offline on-device AI produce reliable narrative results, how much refining does it take, how reliable does it get, where's the breakpoint where a hosted model (Cloudflare Workers AI etc.) becomes necessary, what's the user-device hardware floor. Saved as the `project-feasibility-investigation` memory.

Session 5 picks up with the *foundation* work — scorer patch, picker + post-processor, retry-on-thin-menu, length-budget bump, failure-log JSONL — explicitly framed as the measurement instrument every subsequent probe (model swap to Gemma 3 4B, few-shot exemplars, hardware floor, hosted-model breakpoint, etc.) will run on. Detailed scope in [`docs/handovers/session-5-foundation-then-probes.md`](../../handovers/session-5-foundation-then-probes.md). The session ends not with a *ship* verdict but with a foundation-baseline batch JSON that every Phase 2 probe is measured against.
