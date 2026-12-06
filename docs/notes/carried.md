# Carried, unresolved — the backlog nothing else holds

> **⇢ S134 STATUS: PARKED.** The bench stopped at S130; every item here is a generation-tuning item
> and re-opens only if an arm is tuned again. **One live use:** when the S135 blind read flags a
> defect, check this list first — a dropped negation, a family-becomes-co-location or an invented
> quantity is already a named, carried defect, not a new finding.

**Open items only, one line each.** Split out of CLAUDE.md at the S112 close under the fourth prune
shape: *detail only needed on demand*. It is needed when someone asks *what is still outstanding*, not
in every context window — the same move that produced [`lessons.md`](lessons.md),
[`tools.md`](tools.md) and [`session-close.md`](session-close.md).

**Almost all of it is the BONSAI arm and the clue side.** The exploration branch (S110→S128) worked on
the platform-model arm and touched none of it, so this list was parked for eighteen sessions.

**⇢ IT REJOINED AT S128** (`on-device-model-test` merged into `main`, `2294cc3`), which is the moment
the line above named as the trigger: **this is the list to re-read.** Two things have moved under it
while it sat — the mask replaced the name-strip on the default arm at S125, and **both front-ends now
play the same arm** (S128), so an item written against the Bonsai arm alone may now describe both.

*The rail:*
- **`redactKnownPlace` keeps the two-rules asymmetry** the shipping rail lost at S102 — untouched at S107 because it feeds pin SELECTION too, and that path is unmeasured.
- **A NEGATION DROPPED — seven consecutive batches, no counter.** The only carried defect that INVERTS a fact rather than garbling one (S107).
- **Family-membership becomes co-location** — *"the family includes Finnish and Hungarian"* → *"spoken alongside"*; 3 sightings, no counter (S107).
- **A qualitative claim becomes a quantity** — *"nearly every country"* → *"150 restaurants"*; the gap-fill with NO GAP, 2 sightings (S107).
- **A rendered figure ALTERED** — `100 °F` → *"102 °F"*, *"above 90°F"*; 2 sightings (S107).
- **The scope clause is kept, free and UNPROVEN** — mechanism (b) still fires on the human read, and it is not a prompt problem (S107).
- **The ORPHAN POSSESSIVE is back** — Singapore/Orchard's *"one of **'s** largest malls"*; the class S103 fixed, so incomplete or a variant (S105).
- **The WELD DETECTOR has a false-positive class** — hyphenated transliterations, its two-letter rule (S105).
- **An anchor can come out `unframed`** — Iwakuni, no centre (S105).
- **Recitation is MEASURED and flat** — ~55-60% of upper-rung clues lift ≥6 words, four batches, unmoved by two feed changes; whether it MATTERS is the open half (S102/S107). `MAX_SECTION_WINDOWS` is the dial.

*The image channel (unit S108, town S109):*
- **The case-B restriction is UNREAD** — shipped S109, pre-registered at **coverage 45–55%, mismatches 0**; the corpus and the S109 batch disagree at n=3.
- **P18 itself can be a satellite image** — 1/13, and S108's *answer as a diagram* exclusion was written about the OTHER properties. Not enumerable away (S109).
- **The arrow-only rung is PROJECTED, never observed** — **53 rungs across two batches, 0 silent** (S108/S109).
- **The P94/P158 fallback is UNEXERCISED** — every unit has answered on P41 (S108/S109).
- **Does a picture resolve the town, and TOO fast** — needs a player who does not know the answer; the S109 taps were the user watching a batch, so 2/13 is not a rate.
- **Does the blurred state read as a CLUE** — it renders and the reveal works (user, on device); whether it reads as a clue is unasked.
- **P948 page banner is unbuilt** — 100% at both upper rungs, free off the same entity read (S108).

*Unplayed, unwatched:*
- **The clue NARRATES PIP** — an invented person and invented dialogue, 3/162 (S107).
- **The wrong unit noun** — *"The city has… over 340 million people"*, 5/150 COUNTRY clues (S107).
- **The upper-rung clue's DENSITY is untouched** — Iowa: three of four sentences said nothing (S106).
- **The reveal's lead-in and the clamped frame have never been WATCHED**, two games at S106 notwithstanding.
- **The opener leak gate is unproven** — one firing, no rescue (S98).
- **The scripted player oscillates at the town rung**, so `OUT_OF_GUESSES` there is partly the harness.

*Structural, each accepted for now:*
- **The Wikipedia-lead HYBRID is the one thing the source A/B endorsed and it is unbuilt** (S101).
- **The bands scale to the country, not the region** — S100 fetched the region's ARTICLE, not its area.
- **An anchor whose own name is unavoidable is structurally clueless** — D.C./National Mall, Saint-Louis; 2 in 20 games.
- **An overseas answer under a globe-spanning country is off screen** (Réunion) — inherent.
- **…and INVERTED, an enclave is unwinnable** — `Rome/Vatican`, 14 pin refusals and `GAVE_UP`: the constraint refuses every pin outside a 0.49 km² country (S109).
- **The frame is bounded, not fitted** for Norway, the Netherlands, Australia — the country is named beside it.
- **The pool reaches outside the town, and once outside the country.**
- **The COUNTRY clue repeats within a country** — all 5 S159 Hungary games used *"-20°C to 39°C … continental climate"* across five different feeds (Talk/Eat/Climate leads). The section caps total more than the 900-character budget, so every section is fed every game and rotation only reorders; a section with few windows is fed near-verbatim (Hungary's line is in **70%** of feeds, not 100% as first assumed), and the model picks the most concrete line even when it doesn't lead. Same place = same seed = identical clue (Gyenesdiás, S154 = S159). **Candidates:** feed the leader plus one other section (cost: a thinner feed; pre-register INVENTION as the row it could win on), and widen the pool to Respect/Drink/Buy/Do. A player sees it only on a repeat country; the product answer is per-player history. **Corpus check, input side, 93 countries × 200 seeds** ([`feed-probe`](../test-results/session-160/feed-probe.md)): today's median top-sentence rate is 0.60, and **18 of 93 countries are ≥90%**; leader+1 gives 0.41 and 2 such countries; a wider pool gives 0.36, 0, and doubles the distinct sentences (20 → 38) at a feed of 555 vs 736 chars. The floor of ~0.36 is Understand, which is fed unrotated every game. It says nothing about what the model PICKS (S160).
- **The opener has no ENDING when it runs to the cap** (~7% hit `OPENER_MAX_TOKENS = 400`).
- **Does naming a pin move a PLAYER** ([[feedback-guesser-eval-explicit]]) · the leak-rail vs guessability tension · **the opener's long tail** — all unreadable at n=10, numbers in [`session-92`](docs/dev-logs/sessions/session-92-the-voice-and-the-inert-ban.md).



*From the planned-day trial (S163–S173, closed S174):*
- ~~**The stock end frame — the user is owed a session on removing it, or trying to** (S175).~~ **ATTEMPTED and ACCEPTED (user, S176)**
  ([`session-176-stock-close`](../plans/session-176-stock-close.md)). `-nolast` took it 7 → 0 by thinning the opener (words ×0.64, ~9 stop-per-line
  stacks); `-placedetail` took it 15 → 7 at n=30 but traded recognisable pins (38 → 29) and relocated part of it to *"I finished there."*. Both OFF.
  Still a row on every opener arm (S173), never a target.
- **Wrong-town beats on the default have no rate** — the one distance veto; S167 (n=15) and S171 (Dehradun → the Mussoorie road) are sightings, not a count.
- **`looping` misses real loops** (S167/S171) — no counter catches a stop repeated in new words.
- **The plan arm's prerequisites, parked with it** — pin lat/lng not serialised, a fact row that measures recitation, no `AppleNarrator` schema path (S169).

## Parked, not blocking — moved out of CLAUDE.md at S120

These were carried in CLAUDE.md's *Parked, settled* section. They are **open but not blocking**, and none of them is needed at a session start — the fourth prune shape, applied to the last list in that file still holding prose.

- **Country-weighting the anchor pick** — ~30% of games land in the USA. User's design: a per-country
  play-count, soft-nudged toward lower counts. Track-B.
- **The blind hill-climber auto-player** — the second half of the S63 idea, and a triangulation-exploit
  check. The scripted/peek half was built at S94.
- **The guesser-eval** ([[project-guesser-eval-loop]]) — the real measure of *is it guessable?*, and
  **explicit-request only** ([[feedback-guesser-eval-explicit]]).
- **Commons `geosearch` as a TOWN-LEVEL image source** — 70% of the QID-less fed listings carry
  lat/lng and 65% have a photo within 250 m, but it returns *what is near the point*, not what the
  thing looks like (`KitTea Cat Lounge` → a bakery). A different channel; out of S109 (S108).
- **The Commons credit is no longer rendered during play** (user, S102) — `Artist` is free text, so no
  enumerable rail can police it. **Attribution is a CC BY-SA obligation now owed nowhere**: it belongs
  on the **reveal**, where nothing it says can leak. Track-B.
- District-slice sub-place variety · the Wikivoyage-for-production checklist (Wikimedia Enterprise +
  CC BY-SA) · live Q&A and voice/TTS.


## Parked optimisation — shared-prefix batched decode (Bonsai route)

**Moved out of CLAUDE.md at the S121 close** under the routes policy (user, S120): this is
`wend_llama.cpp` work and CLAUDE.md should carry only what is true across routes.

Prefill once, `llama_kv_cache_seq_cp` into N sequences. Worth most on the opener — **prefill is 82% of
wall clock**. Native work, ~3× KV cache, and the S89 `GGML_ABORT` landmine is adjacent.
