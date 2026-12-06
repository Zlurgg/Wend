# Session 54 — clue arc: the length-tracks-material lever (+ ARCHITECT honest-out tightening)

> Continues the bench clue-tuning arc ([`clue-bench-tuning`](../../plans/clue-bench-tuning.md)). Two
> device batches, full comparative human reads ([[feedback-good-clue-not-no-defects]]). One model (E2B),
> two-track (bench game path + clue runners only; harness untouched). User drove the device
> ([[feedback-harness-driving]]); prep + read here.

## What shipped

**Lever 1 — length-tracks-material (S28 lever E, applied to clues).** Replaced the flat "keep it short"
length *target* in all four `ClueLens.promptText` clauses + the `CLUE_VOICE` system instruction with a
material-*tracking* directive ("say only as much as the listing gives you, and no more; never pad/invent
to fill it"). LINGUIST's variant: "one sign is enough" (its pad-mode was the always-a-second-sign "I also
saw Z"). Rationale (S53 read finding #6 + #1/#2): the fixed 2–3-sentence quota both made length uniform
AND *forced* the bare-name confab — a name-only listing got padded to the quota by inventing a feature
(Arusha "dark wood and painted beams"). Kept every rail (listed-only, never-invent, no-leak, grounding).

**Lever 1b — ARCHITECT honest-out tightening.** Batch-1 read caught the honest-out over-firing: it
collapsed to a bare name even when the listing DID describe a distinctive feature (`Agate House.` dropped
"rebuilt pueblo constructed out of petrified wood" — the most locating detail in the reserve). Reframed so
a described distinctive feature is MANDATORY (use it, don't drop it); the bare-name line fires ONLY when
the description genuinely offers nothing. Length-tracks-material + anti-pad rail kept intact.

Files: `harness/Prompts.kt`, `harness/PromptsTest.kt` (brevity assertions → material-tracking anchor
`and no more` + a `pad` token; kept the S53 no-fixed-count guard). `PromptsTest` green.

## The reads (2 batches × 10 random-worldwide pulls, full comparative human read)

Instrument: `docs/test-results/session-54-clue-arc/_read*.py` → `READ*.md` (gitignored/local), with a
per-clue word count + a per-lens comparative summary (length spread + opening words) added for the
monotony/length axis. **Extractor is a nav aid, not the verdict** — every non-visible pick was verified
against the FULL material (S52 lesson: the 900-char truncation made **8 grounded picks across the two
batches look like unlisted confabs; all 8 were real listings**).

**Batch 1 (raw/):** length now tracks material (ARCHITECT 2–25w driven by the listing); pad-invention
gone; **unexpected win** — the per-lens opening-template monotony (S53 #6) substantially broke: ARCHITECT
1/10 "walked past" (was 9/10), TRANSIT varied, LINGUIST single-sign (double-sign gone). The handover
predicted the skeleton was an E2B floor the length lever wouldn't move; it moved more than predicted.
FORAGER `I had…` (7/7) is the one holdout (a confirmed E2B armature floor / AFM-PCC vector). Exposed the
over-terse honest-out (Agate House) → Lever 1b.

**Batch 2 (raw2-tightened/):** the tightening surfaces the grounded feature in ~6–7/10 ARCHITECT, correct
honest-out on a genuinely name-only listing (`Wat Pho` = `- Wat Pho`), **zero confabs**. Over-terse
REDUCED not eliminated (`Eper Molen.` dropped watermill/1844, 1/10; Sillamäe used opener-sensory over the
listing feature). Length win protected. Full candidate verdicts + tally in `READ2-tightened.md`.

## Findings for the next pass (not this lever)

- **Real leaks = anchor / major-place names, not obscure features** (the user's framing,
  [[feedback-answer-leak-definition]]): `Cape Cod Rail Trail`, `Sentosa Express` name the ANSWER; the
  city/country no-leak rail doesn't catch a place embedded in a *named feature*. `Eper Molen` is NOT a
  leak (Epen is obscure). → candidate next lever: reuse the opener's deterministic `leaksLocation` as a
  **candidate penalty** in `pickBestCandidate` (compare output to the known anchor-label + country — not a
  place-name database, not a hard filter; the model still picks among candidates). **User undecided —
  design discussion open, don't build without a go** ([[feedback-ai-driven-choices]]).
- FORAGER steer misses persist (laksa, Bossche bollen; S53 #5). LINGUIST place-name-sign slip (Eper
  Molen/"Pear Mill" — leak + mistranslation, S53 #4 class). Minor garbles (truncated "buildi", "roof…roof").
- **Tooling:** harden the extractor to auto-flag any pick not found in the FULL material (the truncation
  keeps tempting a false-confab call).

## Housekeeping
- Fixed the handover §1 (marked the S53 checkpoint COMMITTED — `bd37271`/`67fde1b` — so a re-read isn't tripped).
- Strengthened memory [[feedback-good-clue-not-no-defects]]: ALWAYS a full, human, COMPARATIVE read
  (full-not-sampled; as-a-reader; across-items) — a per-item correctness scan misses monotony + length.
