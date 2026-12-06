# S131 — PLAN THE WEB GAME: THE DEMO, AND THE TEST THAT RIDES ALONG

> **A planning session. No code, no batch.** Output: [`web-game-and-site`](../../plans/web-game-and-site.md),
> which S132 builds from. Tests unchanged (**811**, 773 on Native).

---

## 1 · The decisions (user)

1. **The blind read is THREE-WAY**: Apple (simulator), Bonsai (the OnePlus, sized small) and a strong
   model (Claude, in-session, replaying Apple's recorded prompts verbatim). The kickoff offered one
   on-device arm; the user took both.
2. **Daily = one game unlocked per day** from a start date, past days still playable. Coming back is the
   fun signal; the cost is a 10-day test.
3. **Results are STORED, not reported** — *"can't we just store the results + a[n] anything to add box
   at the end"* — and the reframe that came with it: ***"we are focused on testers but really this is
   just a demo of the product that the blog post describes."*** The site is the demo; the fun test
   rides along with it. The stop criterion therefore decides the blog's story, never whether the site
   stays up.
4. **The blind read is published** as the same place by three writers, **only on the ≥5 drawn anchors
   that are not played games**.

## 2 · What the plan decided, and whose call each was

| item | decision | whose |
|---|---|---|
| game schema | one JSON per day, an allowlist export from the record; the never-ship list is enumerated | mine |
| anchors | **15 worldwide, used in draw order**: first 10 that pass review = days 1–10, the rest = the blog's side-by-sides | mine; the split follows the user's decision 4 |
| read | by anchor triplet; **the BROKEN count is the comparable number**; on-device ships if within 2/15 of strong; **ties go to Bonsai** (the Android route) | mine, and the user can overturn it at G2 |
| rails | mask kept **only** for an on-device winner (it is the shipping pipeline, recorded as `masked_text`); every generation rail is already applied; the reviewer **rejects, never edits, never swaps** | mine, from [[feedback-rails-must-be-earned]] |
| verdicts | plain copy, picked by geometry, from `DistanceBand` | the kickoff's axiom |
| rung check | **ship the answer's own country/region polygon** and run a point-in-polygon test, so no geocoder is needed at play time | mine |
| record | the page POSTs to a Google Form (no-cors), with an anonymous id kept in `localStorage`; S132 verifies the endpoint first | mine, implementing the user's decision 3 |
| repo | `Zlurgg/where-pip-went` recommended; plain static on Pages from the branch, no Jekyll | mine; the **user confirms at S132** |

## 3 · What the session found while planning

- **A game record is 45–58 KB now, not the 3.2 KB S109 measured**: the image and clue channels grew it.
  Almost all of it is method, which is why the export is an allowlist.
- **The `ladder` batch only records the clues its auto-player asked for.** The S128 Matsue record has
  two COUNTRY and two TOWN clues and no REGION row, but a hosted game needs every rung's full set. If the
  records cannot supply it, generation needs a *reveal-the-whole-ladder* mode: **the one bench change
  the plan allows**, and it is generation, not measurement.
- **A static page can score without a geocoder**: the question is only *is this pin inside the ANSWER's
  unit*, never *where is this pin*.
- **The strong arm is matched to Apple on the OPENER by construction**; the clue prompts must be rebuilt. Whether Bonsai is matched on the fetch depends on whether the place-matched capture works on
  Android, and S132 checks that first.

## 4 · Not done

**An adversarial review (fresh subagent) found eight; seven were confirmed in the code and folded in.**
The blog set was fixed by draw POSITION (1–5), so it can no longer end up as the rejects. The win
keeps the **landmark discs** (`scoreGuess`), shipped as coordinates only. Verdicts show km, since
**S63's *no km* went stale at S104**. Reveal-and-advance comes after `GUESSES_PER_RUNG` = 3. The
BULLSEYE copy's *"exactly where I went"* breaks S123. Consent comes before play, under PECR. OSM's
ODbL is credited. **Image filenames named the answer**, so the images are copied in under hash names.
And **clue prompts are not serialised**, so the strong arm's clue half is matched by reconstruction.
Unconfirmed: a 3-per-rung clue cap, which S132 checks. Uncommitted stray state in
`gradle/libs.versions.toml` (AGP 9.4.1 → 9.5.0) predates this session and was left alone.
