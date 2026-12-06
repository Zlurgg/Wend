# Session 43 handover — ship the working loop: base-game fix + Phase 4 polish

> **Set at S42 close (2026-07-03).** S42 explored live Q&A game-integration, found it needs a whole
> deterministic where-router to work on E2B (grounded Q&A leaks the location; the model can't referee),
> and **decided to DROP Q&A from the PoC** (parked for PCC / post-PoC —
> [`live-qa-game-integration`](../plans/live-qa-game-integration.md) DECISION box, [[e2b-voice-not-referee]]).
> The direction is now: **ship the working guess+clue loop**, fix the one real base-game flaw S42
> surfaced, and do Phase 4 polish.

## The reframe that sets the priority (carry this in — it's the S42 correction)

**The base game is in better shape than a mid-S42 read implied. The loop works, the clues are mostly
grounded, and the one real flaw is a reserve-filtering slip.** Two things I over-called and correct here:

- **Naming marquee landmarks/attractions is NOT debt — it's the clue mechanism.** *River Cam / King's
  College Chapel / Brunel's suspension bridge* in the opener are the clues; without them the game can't
  function, and a casual player (no perfect geographic knowledge to hand) doesn't instantly resolve them
  to the town anyway. This is [[feedback-answer-leak-definition]] working as intended, not a leak.
- **"Pies at Heffers" was not a hallucination — it's a fixable reserve-filter slip.** Heffers *was* in
  the clue reserve (grounded, real Cambridge venue). The problem: FORAGER was asked for *"one food from
  around you,"* but its reserve was mostly **non-food venues** (Heffers=bookshop, John Lewis, Grand
  Arcade…) with ~one real eatery it passed over (*Cambridge Chop House*) — so it attached an invented
  dish to a bookshop. Real venue, invented food, poor pick, **because the reserve isn't filtered to
  eateries.**

**So Q&A was never filling a hole in a broken game — it's an additive nice-to-have on a working loop.**
That's what made "is Q&A worth it for the PoC" a clean *no* for now.

## Next-session work (in priority order)

1. **Type-gate each lens's reserve to matching listing-types — FORAGER is the worst case, not the only
   one.** The one real base-game flaw: the clue reserve (built in the game's clue path — S38
   `fetchClueEnrichment` / the separate clue distill with the relaxed Eat/Drink cap, feeding
   `MultiCandidateClueCellRunner`) is handed to a lens undifferentiated, so a lens can attach its clue to
   a listing of the wrong kind. FORAGER showed it (asked for *"a food"*, given a bookshop → invented a
   pie), but the same slip risks every lens: **ARCHITECT** describing a non-building, **TRANSIT** riding
   a non-transit listing, etc. The general fix: **filter the reserve each lens sees to the listing-types
   that match that lens** (FORAGER → Eat/Drink; ARCHITECT → See/landmark; TRANSIT → Get-around/go), so
   the clue's *activity matches the location* instead of guessing a plausible detail for a mismatched
   venue. Small wiring/filter change (type-gate per lens), not a model change — the AI still makes the
   pick, code only filters by the source listing-type ([[feedback-ai-driven-choices]]); keep names
   ([[feedback-answer-leak-definition]]). Repro: Cambridge (FORAGER → Heffers); audit the other lenses on
   a few games (incl. an international, where TRANSIT/ARCHITECT fire) before/after. See
   [[project-clue-gate-principle]], [[feedback-good-clue-not-no-defects]].
2. **Phase 4 — PoC-shippable polish** (the remaining PoC work; per `wend-v1.md` production-hygiene):
   onboarding + tutorial round, model-download UX (~2.6 GB first-run, progress), crash reporting,
   privacy policy, store-listing assets. Only after the loop reads well.

## Do NOT (parked, decided)

- **Q&A** — dropped for the PoC (PCC / post-PoC). Don't build the where-router / shared box now.
- **Hot/cold closeness** ([`guess-closeness-spike`](../plans/guess-closeness-spike.md)) — still its own
  fresh spike if picked up, now decoupled from Q&A; NOT PoC-blocking (the binary guess loop works). S42
  already answered its Step-1 (E2B fails geography → architecture B / code judges) as a side effect.

## Session-42 state (uncommitted at handover — decide what to keep)

- **Keep:** `SESSION_LABEL` → `session-42-game-run` (recorder label fix); the doc/memory captures
  (FINDING boxes, this handover, [[e2b-voice-not-referee]]).
- **Keep as instrument (recommended):** the **harness ⑧ RAW CHAT** probe (persistent-conversation
  `ChatSession` on `GemmaEngine`, `RawChatScreen`, `buildQaChatSystemInstruction`) — a reusable
  "talk to the bare model" tool that produced the S42 findings; low-harm to leave in the harness.
- **Reverted already:** the Q&A game-integration wiring (submit-router, `askQuestion`, `QaExchange`,
  the shared-box UI) — never committed.

## Read-first

- [`live-qa-game-integration`](../plans/live-qa-game-integration.md) — the DECISION box + FINDING boxes
  + the where-router architecture (the pre-registered record for a PCC-era Q&A revisit).
- `androidApp/.../game/GameSession.kt` (`startPrefetch` / `fetchClueEnrichment` reserve build),
  `WikivoyagePrimaryFetcher.fetchClueEnrichment`, `MultiCandidateClueCellRunner`, the FORAGER lens in
  `Prompts.kt` — for the reserve-filter fix.
- `docs/plans/android-showcase-poc.md` Phase 4 — the polish checklist.
- [[project-android-poc-interim]], [[feedback-answer-leak-definition]], [[feedback-ai-driven-choices]],
  [[feedback-good-clue-not-no-defects]].
