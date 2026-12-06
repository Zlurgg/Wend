### Session 9 — Probe 2: 8-shape message-type rotation on Gemma 4 E2B

**Headline.** Second Phase 2 measurement probe — same model (Gemma 4 E2B), same fixture-replayed menus, same Pattern N framework, but each (anchor, jitter) cell asks Pip for a different *shape* of message back from the day instead of always a "postcard." Eight shapes rotated by `(2a + 3j) mod 8` across the 16 cells so each shape covers 2 cells in 2 different anchors. **The lever bites — partially.** Where the asked shape is *structurally* distinct from a postcard (`LIST`, `CAPTION`, `MOMENT`), the model produces visibly different artefacts. Where the asked shape is *verbally* distinct but structurally still "narrative prose about my day" (`LETTER`, `STORY`, `QUICK_NOTE`), the postcard mould survives. The closing-reflex `(busy|long|full) day` halves — **11/16 → 4/16**. The dominant lexical attractor `air/atmosphere` drops **12/16 → 8/16 cells** without dissolving. **Constant prompt elements crystallise; varying input shape varies output shape *and* moves the attractor space, but does not break attractors at this scale.**

**Why this session matters for the writeup.** Probe 2 is the first session that puts genuine pressure on the structural-reflex observation Session 8 surfaced ("asking the same model the same question gets the same result"). That observation could have been a tautology in disguise — *of course* asking for a postcard gets postcard shape. Probe 2 turns it into a falsifiable claim by varying the ask. The result lets us promote the structural-reflex finding from "observed" to "tested": asking for different shapes does change output, but only along structural axes, and the lexical attractor space tracks the structural change without dissolving. The methodology gains a candidate principle worth carrying forward.

---

#### Session shape (~2.5 hr)

Plan was the handover-as-written. The actual session started with substantive pushback on the handover's design before the first code edit — that conversation produced a revision that the rest of the session executed against.

##### Pre-flight: pushback on the handover (~15 min)

Going through the handover surfaced four real problems with the design as written:

1. **The 8-shape rotation `cellIdx % 8` puts POSTCARD baseline only in London + Jerusalem.** The handover claimed POSTCARD was kept "for direct cell-by-cell comparison against Probe 1" — but in Probe 1, POSTCARD ran in all 4 anchors. With the proposed rotation, the Kawag + Venice POSTCARD comparison points are lost. And: the "structurally weirder" shapes (`NOTEBOOK`, `CAPTION`, `STORY`) cluster on Kawag + Venice, which already had quality issues in prior probes (Kawag attracts sub-token loops, Venice over-writes). Bad confound.

2. **Widening the scorer band to 20–700 effectively kills the `withinLengthBand` filter.** With that band, every output passes — the picker's 7-dimension sort collapses to 6 effective dimensions for this session. The handover acknowledged the band needed widening but proposed flat 20–700 rather than per-shape.

3. **The picker centre stays hardcoded at 225.** `LENGTH_BAND_CENTRE` is a `private const val` in `Picker.kt`; same constant duplicated in `pattern_n_eval.py`. Within a CAPTION cell the picker's length tiebreak would prefer whichever sample drifted *longer* toward 225 — actively picking the sample that least matched the asked shape.

4. **8 shapes × 2 cells × 3 samples = 6 raw generations per shape.** Per-shape reflex-pool claims with that few generations are anecdote, not measurement. The Probe 1 reflex-pool table that Probe 2 compares against had 16 picks of depth.

Proposed a revision to **4 shapes (POSTCARD/LIST/MOMENT/STORY), one-per-jitter, every anchor sees every shape, per-shape bands + centres.** The user countered with "go with 8, we want the variance." That's a fair call for a "does the lever bite at all" probe — breadth over per-shape statistical power — so I went with 8 but applied the rotation, band, and centre fixes independently. Final design:

- **8 shapes, `(2a + 3j) mod 8` rotation** so each shape hits 2 *different* anchors (POSTCARD lands in London + Kawag, LETTER in Kawag + Jerusalem, etc).
- **Per-shape length bands** baked into the `MessageType` enum and threaded into the scorer.
- **Per-shape picker centre** plumbed through `pickBest` / `pickBestWithReasons` as a defaulted parameter; same change in `pattern_n_eval.py` via a new shape → centre table.
- **`messageType` field added to `BatchSample`** so the offline tools can look up the per-shape band centre per sample.

The pushback-then-revise added ~20 min to the session and saved running a probe whose data would have been weaker than necessary.

##### Implementation (~50 min)

Six concrete edits, all backwards-compatible (defaults preserve Probe 1 / foundation behaviour):

1. **`Prompts.kt`:** added `MessageType` enum with 8 entries; each entry carries `label`, `askLine`, `lengthLo`, `lengthHi`, and a computed `lengthCentre`. Added `messageTypeFor(anchorIdx, jitterIdx) = entries[((2a + 3j)).mod(8)]`. Extended `buildUserMessage` with a defaulted `messageType: MessageType = MessageType.POSTCARD` parameter so existing call sites are unchanged and Probe 1's text is byte-identical to the new POSTCARD output (verified by `PromptsTest`). Added `PROMPT_STRATEGY_MESSAGE_TYPES = "gemma4-e2b-temp08-message-type-rotation"`.

2. **`Scorer.kt`:** `score()` gained `lengthLo: Int = 130, lengthHi: Int = 320` parameters. `withinLengthBand = words.size in lengthLo..lengthHi`. Default identical to foundation behaviour.

3. **`Picker.kt`:** replaced `private const val LENGTH_BAND_CENTRE = 225` with a top-level `DEFAULT_LENGTH_BAND_CENTRE = 225` and added a `lengthBandCentre: Int` parameter to `pickBest` and `pickBestWithReasons` with that constant as the default. The `lengthDistance` helper became `(c, centre) -> abs(...)`.

4. **`Batch.kt`:** added `messageType: String? = null` to `BatchSample`. Nullable + defaulted so old batch JSON parses unchanged. Probe 2 populates from `MessageType.label`.

5. **`BatchRunner.kt`:** added `messageTypeFor: ((Int, Int) -> MessageType)? = null` constructor param. The cell loop now uses `messageTypeFor?.invoke(anchorIdx, jitterIdx) ?: MessageType.POSTCARD` per cell. `generateOne` passes `messageType.lengthLo/Hi` to the scorer and `messageType.label` into the BatchSample. Side-task win: detect `menuFetchSource is FixtureReplayFetcher` once at construction and skip the 30s between-cell Overpass cooldown — reclaims ~7.5 min on a 16-cell probe run.

6. **`HarnessActivity.kt` + `HarnessScreen.kt`:** added `probe2BatchRunner` wired with `messageTypeFor = ::messageTypeFor` and the fourth "Run Probe 2 (48, fixture, 8 shapes)" button.

7. **`tools/pattern_n_eval.py`:** added `MESSAGE_TYPE_CENTRES` table mirroring the Kotlin enum. `SampleStats.from_sample` reads `sample.message_type` and stashes the per-shape centre; `pick_key` uses `abs(word_count - self.length_centre)` for the length tiebreak. Legacy batches (no `message_type` field) fall through to the foundation 225 centre.

##### Tests (~10 min)

Created `PromptsTest.kt` with 7 tests:
- `buildUserMessage` default produces byte-identical Probe 1 text (regression marker for the comparison).
- POSTCARD-arg result == default-arg result.
- LIST `askLine` swap leaves everything else intact.
- `messageTypeFor` covers all 8 shapes across the 4×4 grid (each shape exactly twice).
- `messageTypeFor` places each shape in two *different* anchors (this is the whole point of `(2a + 3j)` over `cellIdx % 8`).
- London-j0 is POSTCARD baseline (anchored sanity check).
- Every `MessageType` has a sane band and centre.

Extended `ScorerTest` with 2 tests confirming the default band matches foundation 130..320 and a custom CAPTION band 10..80 behaves correctly at boundaries.

Extended `PickerTest` with 2 tests proving the length tiebreak honours a custom centre (CAPTION centre 45 picks the 35-word draft over the 130-word one; default centre 225 picks the opposite).

**Total: 89 tests / 8 suites, all green** (Probe 1 left it at 78/7).

##### Run (~20 min wall-clock)

Built + installed APK, launched harness, model loaded clean. Tapped "Run Probe 2 (48, fixture, 8 shapes)" and the progress label counted from 1/48 to 48/48 in ~20 min — meaningfully longer than Probe 1's ~14 min, which is what the per-shape STORY (400–700 word) and LETTER (250–400 word) cells add to the wall-clock. The fixture-replay cooldown skip clawed back ~7 of the ~12 minutes that would have been pure waiting. Net: probe-2 wall-clock ≈ probe-1 wall-clock + ~6 min for the long-shape generations − ~7 min for the cooldown skip = roughly the same, give or take noise.

##### Analysis (~50 min)

`adb pull` of the 346 KB batch JSON, then the three analysis tools:
- `pattern_n_eval.py` → 0/48 raw catastrophic failures (same as Probe 1), 4/48 raw out-of-band (1 POSTCARD, 1 LETTER, 2 STORY — all under-shot length). Pattern 3 drains everything to 0/16.
- `postcards_from_batch.py` → 463-line markdown of all 16 picks verbatim with losers' reasons.
- `reflex_pool_check.py` → see the comparison numbers below.

The qualitative read was the most important part. Spent ~25 min cell-by-cell with the postcards file open, answering "did the model produce the asked shape?" for each. The full table is in the [results doc](../../test-results/session-9-batch-probe-2-message-types-20260608-1753-results.md); the rough headline:
- **7/16 cells clearly broke the postcard shape** (both STORY, both QUICK_NOTE, Kawag-LIST, Venice-CAPTION, Venice-MOMENT).
- **3/16 partial** (London-CAPTION 4-sentences-not-1, Kawag-NOTEBOOK paragraphs-not-fragments, Jerusalem-MOMENT 2-places-with-one-foregrounded).
- **6/16 collapsed to postcard prose** (both POSTCARD correctly, both LETTER incorrectly, London-LIST prose-as-list, Jerusalem-NOTEBOOK opens "Postcard from Jerusalem.").

---

#### What surprised me

**The LETTER asks collapsed cleanly to postcards without inventing a recipient.** This was the worry coming in — CLAUDE.md's mini-me framing explicitly warns against ask lines that invite faux third-party recipients ("Dear Sarah…"). The LETTER askLine deliberately omitted format hints ("greeting", "sign-off"), and the model honoured that — both LETTER picks read as long postcards with no "Dear ___" opener, no closing salutation. Good for the framing; bad for the experiment, since it means LETTER produces zero novel structural data. The word "letter" alone wasn't enough leverage.

**Jerusalem j4 — NOTEBOOK that opens literally `Postcard from Jerusalem.`** Most candid demonstration in the batch of what "the model defaults to postcard mode" looks like in practice. The model treated NOTEBOOK as a styling hint (short paragraphs, short sentences) but kept the artefact's identity *as a postcard* — and then named it as such. The structural-reflex isn't subtle; the model will tell you what shape it's actually producing if you give it the chance.

**Kawaguchiko j4 — numbered LIST 1–7.** Strongest shape break in the batch. The model produced a literal numbered list with no introduction beyond "Went to Mt Fuji in Kawaguchiko today.", no conclusion. This is the cell that proves the lever can bite cleanly when the asked shape is structurally distinct enough. London j2 (also LIST) didn't get there — produced sentence-per-menu-item but in prose form, no numbering. The same shape ask landed differently in different anchors, which is itself useful data.

**Per-shape picker centres mattered.** With the picker centre staying at 225 (as in the handover-as-written), the picker would have actively preferred longer outputs in every short-shape cell — picking the 65-word LIST sample over the 28-word LIST sample as "closer to centre." With per-shape centres, the picker pulls toward each shape's own target. The London-CAPTION pick (idx 7, 30 words) is closer to CAPTION centre 45 than the rejected samples at 41 and 53 words — the picker did its job. This was the most consequential pushback fix in the session.

---

#### What the data is asking for next

Two reasonable continuations for Session 10:

1. **Stack personas-as-domains on top of message-type rotation.** Three personas defined by *what they attend to* (Watcher: people / Forager: textures and food / Walker: distance and movement) overlaid on the existing 8-shape rotation. Tests whether *who is observing* adds independent variety beyond *what kind of message*. If both levers are additive, the methodology has a real composability principle. This is the handover's recommendation if Probe 2 landed as a partial-win.

2. **Per-shape failure-mode probes.** Why does LETTER always collapse? Why did NOTEBOOK self-label "Postcard from"? These are specific, addressable questions. Tighter scope, but each shape becomes its own ~2-hr session.

Going with (1) for Session 10. The composability question is more informative for the writeup; the per-shape failures can be picked up later if (1) doesn't dissolve them.

---

#### Process nucleus updates

Two principles in the investigation's process nucleus get sharpened by this session:

- **Principle 1 (variance + selection beats prompt-fitting at small scale)** — Probe 2 demonstrates that *input variance* and *output variance* aren't the same axis. Sampler-driven variance (Pattern N) handles loops and length, but doesn't move attractors. Input-shape variance does move attractors (`air/atmosphere` 12/16 → 8/16) but doesn't dissolve them. **Stacking input-side levers is now a candidate principle in its own right.**

- **Principle 4 (persona-differentiation doesn't work at ~1B)** — Probe 1 already showed E2B has more stylistic headroom than 1B. Probe 2 confirms it: the structural shapes that bit (LIST, CAPTION, MOMENT) varied in *register* as well as *layout*. Personas-as-domains in Session 10 will test whether the 1B principle holds at E2B — `project-persona-voice-only` may be a 1B-only constraint.

---

#### Memory notes

`project-1b-reflex-pool` memory was updated post-Probe-1 to generalise from "1B" to "≤~2B" and from "lexical attractor" to "constant prompt elements crystallise." Probe 2 strengthens that — keep it. No new memory.

---

**Tests:** 89 / 8 suites green (PromptsTest 7 new, ScorerTest +2, PickerTest +2). Build clean. Probe-2 batch JSON pulled and analysed. Results doc + dev log + Session 10 handover written.
