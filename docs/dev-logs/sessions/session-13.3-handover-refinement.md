### Session 13.3 — Handover refinement: live Overpass + background prefetch

**Not a measurement session.** A short pre-13a refinement that adjusted two design decisions in the 13a handover before coding starts. No code, no batch, no investigation data. The deliverable is alignment: 13a's handover now matches the actual product-spike intent, not the UI-iteration shape the handover originally assumed.

**Two decisions pivoted, one design insight from the user.**

#### Decision #4 — fixture-backed → live Overpass baseline

The original handover had the v4 fixture as the opener source for 13a, with live Overpass behind a debug toggle. The framing was "fast UI iteration loop first, prove the live path before close."

User reframed: 13a is the first end-to-end concept spike of the whole product loop, not a UI iteration session. The harness has been answering the *model* question (S2 through S13.2); 13a's job is to prove the real *product* loop works — anchor selection → jitter → Overpass → Nominatim → menu build → two-stage opener → background prefetch → game UI — for the first time outside a probe fixture. Fixture-backed openers would defer the load-bearing question (does live Overpass land playable menus consistently?) to 13b without good reason.

Decision #4 collapsed to live-only. The v4 fixture stays reachable from `HarnessActivity` for prompt-iteration work but doesn't appear in the game path. ~5–10s of network on top of opener inference, framed as part of the conceit ("Pip is getting there").

#### Decision #5 — on-demand → background prefetch (user insight)

The original Decision #5 was on-demand clue generation: each "ask Pip" tap fires `MultiCandidateClueCellRunner` cold, ~3–4 min wait per tap. Painful but framed as part of the conceit.

User saw the right answer before I did: *the model can be doing the clue creation before the user asks for them, as nothing changes.* Lens rotation is fully determined the moment the opener renders — anchor + reserve menu + `lenses.shuffled()` order all fixed. Nothing the user types between rounds changes any clue. So clue 1 generation can start the moment the opener appears; by the time the user has read 80–150 words and typed a guess (~30–60s), clue 1 is usually ready. Clue 2 follows as soon as clue 1 finishes, etc.

This inverts the failure mode: instead of "3-4 min wait per tap," the worst case becomes "user reads + asks faster than serial background generation, brief catch-up UI for clue 1 in the first round." Subsequent clues are usually instant.

The LiteRT-LM one-conversation-at-a-time constraint (S12.6 finding) forces serial generation — which is exactly the shape background prefetch wants. No conflict.

Sub-decision settled in the handover at 5a (prefetch all 6 cells, cancel on game end) — simpler state machine than at-most-1-ahead, wasted inference on early give-up is invisible CPU not user-visible cost.

#### Why the insight is general

Both pivots are the same shape: *the harness has been treating the model as if it's the only moving part; the product needs to treat the LLM as one stage in a pipeline.* Decision #4 wires the OSM stages back in. Decision #5 wires the temporal-overlap stage in — the LLM's slowness is fine as long as we hide it behind user reading time.

The lens-rotation determinism is what makes background prefetch work. If anything the user did during reading changed which lens fired next, prefetch would race the user. Because the shuffle is fixed at opener time, the LLM and the user can run on independent clocks.

#### What this changes in the 13a brief

- Read first list: added `OverpassClient.kt` + menu builder as item 6.
- Implementation order: live opener path (~1.5 hr) replaces fixture replay; background prefetch coordinator (~1 hr) replaces the on-demand handler; ask-for-clue handler simplifies (~30 min, just pops the queue).
- Failure modes: added live Overpass / Nominatim slowness, prefetch-not-ready-on-first-tap, give-up cancels prefetch cleanly. Tightened anchor-leak detection — apply at *reveal* time, not *prefetch* time, so a leaked clue the user never sees doesn't end the game.
- Success criteria: live Overpass + live inference, not fixture playtest.
- Budget: ~5.5–6 hr + 45 min playtest (was ~4.5 hr core + 1 hr stretch).
- Decisions table: #4 and #5 updated; other 7 defaults unchanged.

#### What this does NOT change

- The S13.2 framework lever (N=3 multi-candidate + 4-axis distinctiveness picker) — locked in.
- v8 prompts — unchanged.
- The S13.0 architectural cleanup (scorer measures, prompt enforces; principle #22) — unchanged.
- Anything in `commonMain` or the iOS path — still deferred per CLAUDE.md "don't generalize to `expect/actual` until both platforms have a working impl."

13a's next move is to start coding against the refined handover.
