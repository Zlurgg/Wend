### Session 28 — activity-menu rework: implemented + first-pass measured (on-device, emulator CPU)

**Implementation + measurement.** The S27 finding — the opener's real gate is the *activity menu*,
upstream of the writer — turned into code and measured. The distiller round was rebuilt inside the
locked constraints (one model; organic + uncached per play; general framework, no place one-offs),
then A/B'd over 8 UK anchors × 4. Plan: [`activity-menu-distiller-rework`](../../plans/activity-menu-distiller-rework.md);
data + openers: [`session-28-opener-menu-rework`](../../test-results/session-28-opener-menu-rework.md),
[`session-28-openers-readable`](../../test-results/session-28-openers-readable.md).

#### What was built (levers 0 / A / C / B / D / E)

`WikivoyageFetcher.kt` was largely rewritten:
- **0 — most-specific article.** `resolveArticle` walks the top search hits and reads Wikivoyage's
  own status template (`articleSpecificity`: `{{guidecity}}`/`{{outlinepark}}` → SPECIFIC;
  `{{outlineregion}}`/`{{guidecountry}}` → AGGREGATE) to down-rank region/aggregate hits. ≤4 cached
  wikitext fetches, usually 1; falls back to the top hit (the richness floor).
- **A — structured typed listings.** Switched from the prose `extracts` API to raw wikitext
  (`action=parse&prop=wikitext`) + a real `{{see}}`/`{{do}}`/`{{eat}}`/`{{listing|type=…}}` parser
  (`parseListings` + depth-matched `matchTemplateEnd` / `splitTopLevelPipe` / `cleanWikitext`). Names
  kept (the clue); refs/wikilinks/markup stripped.
- **C — type-balance + Eat/Drink cap.** `balanceListings` round-robins across kinds (the structural
  fix for the Snowdonia railway-pull) with a combined Eat+Drink count-cap and a per-play seeded
  within-kind shuffle for input variety.
- **B — distiller prompt.** Reworked `WIKI_DISTILL_SYS`: spread-across-kinds, prefer-distinctive-
  don't-over-drop, return-up-to-N, keep-names (#16 conditions).
- **D — ceiling not target.** `maxMenuLines` 8 → 13; candidate list bounded for the 4096-token cap.
- **E — flexible pick + write (`Prompts.kt`).** Planner picks "as many as make a real day out"
  (dropped the fixed 3–5); writer defaults to natural length (dropped the hard 150–280 band); an
  explicit band still works for long-form runs.

Harness trimmed to two buttons (① BASELINE / ② FORM rotation); other rigs recoverable from git.
Cache namespaced (`wikivoyage-wikitext-cache`) so old S16 prose caches aren't served to the new
parser. 188 unit tests green.

#### Toolchain finding — the first-launch crash

First device launch crashed at class-init: **Android's ICU regex rejects unescaped literal `}` / `]`
outside a quantifier/char-class** — which the host JVM accepts, so the unit tests passed and the
device crashed. Escaped them (`\}\}`, `\]\]`). A "passes host, fails device" gotcha worth
remembering — captured as [[project-android-icu-regex]].

#### Results — the menu rework lands

- **Variety:** per-anchor opener overlap **S26 baseline 0.269 → S28 baseline 0.195 (menu alone,
  −0.074) → S28 form-rotation 0.161 (stacked).** The richer menu buys variety *before* form rotation.
  St Ives collapse case **0.37 → 0.342 → 0.278** — no longer collapsing.
- **Lever A killed a junk class** — the S27 prose-mining artifacts (tourist-map listing, bus-ticket,
  leaked listing-numbers) are gone; parsing templates instead of prose removes them at source.
- **Lever 0: 7/8 specific articles** (Snowdonia = accepted national-park floor; down-rank never
  needed to fire).
- **Lever C broke the railway-pull** — Snowdonia 6/8 → 5/11 railways with castles + slate now
  present; Keswick surfaces the fells (Catbells/Skiddaw/Grisedale Pike).
- **D + E track material** — menus 7–13, openers 90–255 w; thin → short, rich → long, no padding.
- 0 errors / 64 openers; content grounded + clean (no loops/garble/banned conceits).

#### Form findings (eyeballed over 64 openers)

- **NOTEBOOK** is the one form that genuinely reads different (telegraphic, energetic) — keep.
- **REVERSE_CHRONO** *obeys* the reversal but is messy: doubles back with two "the morning started…"
  sections, pads long (332–402 w).
- **THROUGH_THREAD ≈ CHRONO** by eye and by number — drop candidate confirmed.
- **SNAPSHOTS** mildly distinct.

#### The bigger qualitative finding — tour-log, not adventure (seeds the next session)

Read in bulk, the forms vary *packaging*, not *mode*. ~80% of openers are one skeleton — *"Walked to
X, the stone was cool under my hand, then I moved to Y, … ended sitting by the water watching the
tide come in."* That's a **tour log**: passive observation verbs (looked at / watched / stood near),
a fixed sensory reflex pool, and an **inland-tide confabulation** (Cambridge, York, and the Snowdonia
*lake* all end "watching the tide come in" — a wrong-for-place closing reflex, prompt-suppressible).
Adventure-feel appears only where the *place* forces action (Snowdon scree, ramparts, boarding the
railways, oyster-shucking); museums produce the flattest prose.

So highlighting **Pip's adventures** needs **stance / experiential** forms, not more *organisational*
ones — candidate directions: **THE WAY/JOURNEY** (movement between places as the spine, replaces the
dead THROUGH_THREAD), **ONE BIG THING** (the day around a single highlight), **DOING-LED** (every
beat opens with an action verb; suppress the looked-at/watched default — [[feedback-postcard-action-first]]
+ #10), keep **NOTEBOOK**. Crucially this lever sits partly in the `GUESS_OPENER` *writer stance*
itself ("write about your day, going through these places"), above the per-form shapes — and E2B
confabulates when pushed past the material (the tides prove it), so the forms must steer by
*foregrounding the active/journey material already in the menu* + *suppressing the passive reflex*,
not by demanding invented incident.

#### Constraints honoured / next

One model throughout; organic + uncached per play (only raw article text cached); names kept; no
place one-offs. **Next:** the forms / writer-stance session (above), and — explicit-only —
the **gated guesser-eval** ([[feedback-guesser-eval-explicit]]), the proper arbiter for the
THROUGH_THREAD cut and whether the menus help the median guesser. Chain-junk residual + the
inland-tide reflex are small fixes parked for measure-first discipline (#23).
