### Session 52 — clue arc: ARCHITECT grounding + LINGUIST tightens; the full-read process lesson

**On-device (Wend_E2B emulator, CPU); three ×10 random-worldwide batches + reads; 262 tests + compile
green; two-track (bench game path + clue runners; harness untouched).** Continued the bench clue-tuning
arc ([`clue-bench-tuning`](../../plans/clue-bench-tuning.md)) from the S51 baseline — the goal is to
bring the clue lenses up to standard on the finalised itinerary pipeline **by applying the opener/clue
sessions' proven mechanisms, not recreating them**. Next: [`session-53-clue-arc-remaining`](../../handovers/session-53-clue-arc-remaining.md).

#### What was built (levers, in order)

- **LINGUIST (lever 2) — SOLID.** Two prompt tightens: don't name the source language *in the gloss*
  (Brocken's "means weather in German"); don't transcribe a sign that *contains* the place name
  (Klaksvík's "Þetta er Klaksvík" — "just spells" → "contains"). Clean across Danish/Hungarian/Japanese/
  Korean over three batches — words + gloss, no language-naming, no town-name. The S46/S47 data-fired
  LINGUIST working.
- **ARCHITECT lever 1 — full menu.** `menuForLens(ARCHITECT)` no longer filters out the opener stops
  (`reserveMenu = menu − pickedItems` removed the iconic buildings, because at architecturally-rich
  places the landmark IS the opener stop — S51 read: 3/10 skipped). Reuses S46 ("don't withhold the
  locating material") + [[feedback-answer-leak-definition]] (a named landmark is a clue, not a leak).
- **ARCHITECT grounding lever — the core build.** The S51 read found every ARCHITECT clue collapsed to
  one "It has a [tall/stone/rounded] [tower/roofline]" template: ARCHITECT was the **one clue lens still
  describing-from-recall** — handed a bare name, it fell back to the S30/S31 shape-word pool. Fix
  (the LINGUIST/TRANSIT lesson, [[project-clue-gate-principle]] — narrate from retrieval): a data-fired
  **`buildings` channel** (See-type listings rendered WITH their descriptions, `name — description`)
  parallel to FORAGER's `eateries` + TRANSIT's `getAround`, so ARCHITECT narrates the *real* feature
  from the note. Dropped the "a tower, a dome, a spire…" example list (#16 — the read showed it
  crystallising). Two follow-ups: killed the "the note says" meta-echo; forced name-from-list.

Where the model uses the note, it **works**: Kobe "pipe structure… 108 m tall", Gönc "its tower is
Gothic" (from "the nave and the tower are Gothic"). The grounding direction is right.

#### The process lesson (the load-bearing takeaway)

Early reads were **scripted single-lens extracts** and **gave a false positive**: they reported Aarhus
"named a listed building (Rådhuset)" when the full cell showed **Rådhuset was NOT in its material** — it
*confabulated* it (from parametric knowledge + the opener's "clock tower") and ignored the listed
buildings (*KØN / former City Hall 1857*, *Den Gamle By*). Only reading the **whole cell against the
material it saw** caught it — and the same read surfaced that **FORAGER confabulates the same way**
(Aarhus "Europa", not listed; *missed the Buffalo wing that was in Buffalo's material*) and that
**TRANSIT failed on Sedona** (listed itinerary stops instead of transit). **Human-read the full result,
all lenses, every cell vs its material; the extractor is a navigation aid, not the verdict** (#14/#23/#24).

#### The findings, grounded against prior work (not new problems)

- **Grey-stone gesture reflex** (Aarhus "stone felt cool under my hand", Danyang "stone walls felt rough
  under my fingertips") = the **S30/S31 "[texture] under my [body-part]" armature — E2B floor** (nudge
  didn't move it, E4B didn't clear it, S33 AFM = 0 tic). Accepted; PCC clears it; don't chase on E2B.
- **Confab of an unlisted famous item** (ARCHITECT "Rådhuset", FORAGER "Europa") = the **S31
  knowledge-density bleed** ("thin knowledge → reach for the famous-but-wrong prior"), and it is
  **amplified by the S51 country/region steer** ("prefer what this place is famous for"). Cross-lens
  (ARCHITECT + FORAGER); the steer and the S37 name-first/reserve discipline pull against each other.
  My name-from-list fix cut it (3/4 named a listed building) — the same partial success S31's "stay on
  the picks" had (3→1), same residual floor.
- **ARCHITECT skips** (Rétság castle+4 churches+3 mansions; Sedona Chapel of the Holy Cross; Baltimore —
  while Gönc, same country/batch, fired) = **model-gate false-negatives**, the exact failure S37 hit
  with the TRANSIT "which iconic transit?" gate and **fixed by ungating + data-firing** (commit
  `e4f8312`). The skipped cells store no menu, so the cause (gate-says-no vs See-only channel missing
  buildings) couldn't be confirmed — making skips diagnosable is an S53 pre-req.

#### Verdict + next

The grounding lever + the note/name-from-list fixes are net-positive and committed as the S52 checkpoint
(better than the S51 baseline). But the session's real lesson is that the highest-value next move is
**not another ARCHITECT prompt tweak** — it's applying the **S37 ungate/data-fire precedent to the
ARCHITECT gate**, reconciling the **steer × name-first confab tension** (cross-lens), and bringing
**TRANSIT** back to standard — i.e. getting the *rest* of the clues up to standard using the previous
work. All handed to [`session-53-clue-arc-remaining`](../../handovers/session-53-clue-arc-remaining.md).
Data (gitignored): `docs/test-results/session-52-clue-arc/`. See [[feedback-good-clue-not-no-defects]],
[[project-clue-gate-principle]], [[feedback-answer-leak-definition]], [[feedback-ai-driven-choices]],
[[project-forms-packaging-not-mode]], #2, #16, #23.
