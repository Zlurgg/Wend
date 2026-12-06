# Opener run flow — quick reference

> **What this is.** A one-page reference for how we generate + measure openers, so each
> run is the same repeatable loop. Written S40 (2026-07-02) around the style-lever wiring.
> The opener is **3 model rounds on the ONE shipped E2B** — code does structure, the model
> makes every semantic call ([[feedback-ai-driven-choices]]).

## The pipeline (one E2B model, three rounds)

```
anchor label ──▶ DISTILLER ──▶ menu (distinctive, named things)   [WikivoyagePrimaryFetcher]
                              live, uncached-per-play, fresh seed
menu ──────────▶ PLANNER  ──▶ picks a day (a subset)              [TwoStageOpenerRunner]
picks ─────────▶ WRITER   ──▶ the opener prose                     [buildOpenerWriteUserMessage]
```

- **A "day" is a place** (S16 — no coordinate jitter). Same anchor → same article; per-play
  variety comes from the seed + the rotation axes below, not from landing somewhere different.
- Reserve (`menu − picks`) + a richer clue-distill + the "Get around" section feed the **clue**
  rounds (S37/S38) — separate from the opener.

## The rotation axes (all HIDDEN — user never sees a name, [[project-persona-voice-only]])

Injected in the WRITER stage, one value per game/cell:

| Axis | Values | What it does | Status |
|---|---|---|---|
| **Appetite** | Forager / Talker / Rambler / Magpie / Time-digger | WHAT Pip foregrounds (the strong content lever) | live (S29) |
| **Form** | CHRONO / NOTEBOOK / SNAPSHOTS / REVERSE_CHRONO | HOW it's structured (packaging) | live (S28/S29) |
| **Lever A** `doingLed` | on/off | opening-line disruption + doing-led (no "I walked to X"; open mid-action) | **adopting (S39)** |
| **Tense** | past / present | grammatical tense (present has the load-bearing "*climb* not *climbed*" example) | **live in game (S40)** |
| **Person** | first (game) / {first, third} (harness) | **Game pins FIRST (S40)** — third gendered Pip ("he/his") + clashed with first-person clues. Third stays a harness-only research axis (gender-neutralised). | **game: first-only (S40)** |

**Dropped, don't re-add:** `second person` (makes the READER the traveller → breaks "guess where
*Pip* went"); `long-flowing` (tone, not behaviour); tone/register directives (collapse at E2B —
[[project-persona-voice-only]]).

**Known floor (don't try to prompt away):** the stock-beat armature — "[texture] under my
[body-part]" gesture + sit/stand-and-watch(-at-water) closer — is base-model-deep (S30/S31/S35/S38/S39,
confirmed 4 ways). It's a **bigger-model (AFM/PCC) job**, not an E2B prompt fix.

## Harness ⑥ ↔ game — the wiring map

Both call the same `TwoStageOpenerRunner`. The harness proves the levers; the game ships them.

| | Harness ⑥ DOING-LED × VOICE | Game (`GameSession.generateOpener`) |
|---|---|---|
| appetite × form | `OPENER_ROTATION_*` cycled per cell | `.random()` per game ✅ |
| `doingLed` | `= true` | **to wire** |
| tense × person | `OPENER_ROTATION_TENSES` / `_PERSONS` cycled | **to wire** (`.random()` per game) |
| coverage | 8 UK anchors × 4 (32 cells) | 1 anchor, 1 cell per game (full 14-anchor corpus) |

The enums (`OpenerTense` = {past, present}; `OpenerPerson` = {first, third}) already hold ONLY the
adopted values, so `OPENER_ROTATION_*` = the kept sets. Wiring = add three args to the game's
`runner.run(...)`, mirroring the appetite/form draw already there.

## The run/pull/read loop

1. **Run** (harness — user drives, [[feedback-harness-driving]]; or in-game playtest, a few rounds).
   Harness ⑥ writes device JSON prefixed `session-31-opener-doingledvoice-*` (prefix is cosmetic/stale).
   Game writes to `game-sessions/*.json` (the recorder).
2. **Pull:** `tools/pull-results.sh` — MOVES device JSONs → `docs/test-results/` (gitignored, local-only)
   and clears the device. `--purge` to just clear.
3. **Read** ([[feedback-judge-content-not-shape]] — judge CONTENT + goal, not just shape):
   - `python tools/readable_openers.py <batch.json>` (shows form/word-count/picks; tense/person read
     alongside the raw cell).
   - Ask the read questions below.

## What to read FOR (the checklist)

**Sanity (must hold — the E2B content floor, [[feedback-judge-content-not-shape]]):**
- [ ] coherent, grounded in the picks, no decode loops / `<pad>` / foreign-script garble / confabulated geography.
- [ ] no wrong-place landmark bleed (thin-place → famous-but-wrong prior; the S31 residual).

**The style levers (is this actually better than the S38 appetite×form baseline?):**
- [ ] **present-tense recovers** — does present obey now the "climb not climbed" example is restored? (was 2/16 → target back toward 7/11+).
- [ ] **first/third both read well** — third = "Pip…" external narration, still keeps the guess mechanic.
- [ ] **Lever A helps** — more in-media-res openings, fewer "I walked to X"; is it a real read improvement or cosmetic?
- [ ] **appetite still bites** — the load-bearing content lever must NOT be diluted by the style axes.
- [ ] **beat armature** — expected to persist (known floor); note if a lever surprisingly disrupts the *mode*.

**Clue interaction (playtest only — the opener→clue coupling):** the clue path (`CLUE_VOICE` + lenses)
is untouched in code — clues stay first-person, present, always. BUT the clue prompt injects the opener
as context (`buildClueCellUserMessage` → "Earlier you wrote: {openerText}"), so a **third-person / present**
opener becomes input to the clue model. Untested until an end-to-end game runs. Read the `game-sessions/*.json` for:
- [ ] **person seam** — third-person opener ("Pip grips…") then first-person clue ("I rode…") within one game: acceptable, or jarring?
- [ ] **bleed** — does the model echo third-person/present into the clue ("Pip saw…" for a Q&A clue)?
- **Resolved S40:** the game pins the opener to **first person** (drops third), so opener and clues are both first-person — no seam, and no Pip-gender (Pip = "I"). Third stays a harness research axis only. So in-game, only the **tense** axis (past/present) needs the clue-context watch now.

**Verdict:** is the S39 lever set a genuine improvement on the previous (S38) opener? → decide whether to wire into the game.

## Decision gates (this session)

1. ⑥ re-run reads as an improvement + present recovered → **wire** Lever A + tense×person into `GameSession`.
2. Wire → **playtest a few rounds in the game** (not harness) → pull `game-sessions/*.json` → sanity/human read.
3. Green → dev-log entry + close the spike (Phase 4 polish is next).

## Read-first / touchpoints
- `androidApp/.../harness/Prompts.kt` — `buildOpenerWriteUserMessage` (doingLed/tense/person), `OpenerTense`/`OpenerPerson`, `OPENER_DOING_LED_DIRECTIVE`.
- `androidApp/.../harness/TwoStageOpenerRunner.kt` — the axes (`doingLed`, `openerTenses`, `openerPersons`).
- `androidApp/.../game/GameSession.kt` — `generateOpener` (the wiring gap, ~lines 303–321).
- `androidApp/.../harness/HarnessScreen.kt` — the ⑥ button (`:254`).
- Plan: [`opener-style-lever-spike`](../plans/opener-style-lever-spike.md); dev log: [`session-39-opener-style-lever`](../dev-logs/sessions/session-39-opener-style-lever.md).
