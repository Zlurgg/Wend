# Session 81 — the pipeline conversion (Phase 1 + Phase 2)

> **DONE (S81).** All eight work-list items landed, plus the `SenseLens` deletion. 197 tests green,
> `-PwendOpencl` APK clean, and a live emulator run on random anchor **Awashima** shows every item at
> once — typed fields populated, live weather with the *local* date, 12 of 12 stops fed, the new pick
> key deciding on its third term, and an opener with no Get-around drift and no leak. Outcome and the
> full log excerpt: [`session-81`](../../dev-logs/sessions/session-81-pipeline-conversion.md).
> The GPU check and the rail audit stayed out of scope, as planned below.

> Written S80-close from **watching a real game run on the emulator**; retitled after the user's
> sharpening: this session is **the structural conversion S79 specified**, not refinement of what
> S80 landed. S80 swapped the *model*; the *pipeline* is still E2B-shaped.
> Build order: [`test-2-ladder-build`](../test-2-ladder-build.md) — this is its Phases 1 and 2.
> Reasoning: [`e2b-vs-bonsai-workflow-map`](../e2b-vs-bonsai-workflow-map.md).

## Why this is a conversion and not a tuning pass

**Do not tune content on the current message shape.** It still carries `getAround` and `climate`,
has no live weather, and feeds 4 of 13 fetched stops — a shape we are about to delete. Tuning
against it would fit the scaffold to a structure that is being replaced, which is the same error
class as S77's fixed-anchor overfitting ([[feedback-fresh-anchors-each-pass]]): the fix stops
generalising the moment the thing underneath it moves.

So the order is **convert, then read, then tune** — and the read after conversion is the first
honest comparison against the host-side v9 baseline, because only then is the app feeding what the
host harness fed.

---

## First: what S79's planning actually landed, and what did NOT

The honest audit, because the swap is easy to mistake for the rebuild (user's question at S80 close).

| S79 decision | status |
|---|---|
| 1 · Narrator = Bonsai, not E2B | **DONE** (S80) |
| 3 · Delete both distiller calls | **DONE** (S80, pulled forward) |
| 11 · Sampler locked at 0.5 / 0.9 / 20 / 0 | **DONE** (S80) |
| 9 · Delete the clue lens machinery | **DONE** (S80) — clues are absent until Phase 3 |
| — · `senseLens` deleted from the opener | **DONE** (S80) |
| 2 · Data layer `get(category, anchor)` | **not started** |
| 4 · Un-flatten `Listing` (`address` 78% · `lat`/`lng` 67% · `directions` 43% · `hours` 41% · `alt` 17%) | **not started** |
| **5 · Feed the FULL balanced menu, no `ITINERARY_STOP_CAP`** | **NOT DONE — and it is a live divergence.** `ITINERARY_STOP_CAP = 4` still caps the message. The emulator run fetched **13 menu lines and fed 4.** The A/B that adopted arm B was run and won; the app never got the change. |
| — · `getAround` / `climate` deleted, live weather fed | **not started** — and it shows (below) |
| — · Port the host picker `(clean, ends_clean, named, -words)` | **not started** |
| — · Leak rail re-based (phrase-split + P1705) | **not started** |
| 6 · Ladder = every `IsPartOf` rung | **not started** (Phase 3) |
| 7 · Bands within the current rung · 8 · `GIANT_COUNTRIES` → P2046 | **not started** (Phase 3) |

**So: the runtime swap and the scaffold landed; almost none of the structural work did.** That is
what Phases 1–2 are, and it is why the opener currently reads worse than the host-side v9 read.

---

## The speed question — measured, and it is NOT a Bonsai-vs-E2B regression

From the emulator run (`WendLlama` logs every call):

```
prefill 894 tok in 80.0 s = 11.2 tok/s  |  gen 390 tok in 46.1 s = 8.5 tok/s  |  prefill = 63% of wall clock
prefill 894 tok in 84.3 s = 10.6 tok/s  |  gen 381 tok in 49.4 s = 7.7 tok/s  |  prefill = 63%
prefill 894 tok in 96.1 s =  9.3 tok/s  |  gen 296 tok in 39.0 s = 7.6 tok/s  |  prefill = 71%
```

**Prefill runs at ~10 tok/s — barely faster than generation.** On any normal quant, prefill is
10–100× faster than decode because it is one batched matmul. That it is *not* is the exact S73
signature: **Q1_0 runs llama.cpp's general un-optimized kernel** (the SD8's i8mm/`MATMUL_INT8` only
accelerates the Q4_0 family). S73 measured the same thing on real hardware — 500–650 prompt tokens in
63–86 s on CPU.

**S74 measured the fix: GPU prefill is ~18× faster** (500–650 tok in 3.5–6.5 s). At 894 tokens that
is ~5 s instead of ~90 s, so one attempt goes from ~2:15 to roughly ~30 s — which is what S74 already
recorded end to end (21–35 s per opener).

Three consequences, all actionable:

1. **The emulator is a correctness loop, not a speed loop.** No OpenCL there, so it is always the
   CPU tier. Fine for "does it run / what did it write", useless for latency.
2. **Prompt size is now a latency lever it never was on E2B.** 894 tokens is big, and Phase 1 deletes
   two of its blocks (`getAround`, `climate`). Trimming the prompt buys wall-clock at ~10 tok/s.
3. **This bites the arm-B decision.** Feeding the full menu (~16 stops with descriptions instead of
   4) *raises* prefill. Free on GPU, painful on any CPU fallback — so adopt arm B, but treat CPU
   fallback as degraded rather than merely slower, and **drop `ITINERARY_ATTEMPTS` from 3 to 1 or 2**
   (Phase 2 already flags this: host-side best-of-N was free, on device it is not).

**The GPU tier on real hardware is LATER, not now** (user). It is unverified in the main process —
`narrator ready on CPU` on the emulator says nothing about the phone — but the conversion does not
depend on it, and S74 already measured the tier working. The emulator is enough to finish this work.

---

## The conversion — the work list (Phase 1 + 2)

**None of this is tuning.** Every item is a structural change already decided and measured in S76–S79;
the job is to make the code match the decisions. Ordered by dependency and by how much of the wrong
shape each one removes. The real Madrid game is quoted only as evidence of what the *old* shape does:

> "I walked past the Teatro Monumental, its marble columns weathered by wind and sun… A woman with a
> red scarf paused, watching the clock on the wall, and said, *'El Retiro is still full of the
> music, even in the late afternoon.'*"
>
> "The metro hummed beneath my feet… I stepped into **Zone A**, and the lights flickered slightly…"

1. **Delete `getAround` and `climate` from the message.** "Zone A" is straight out of the Get-around
   block. Both were already marked for deletion (zero live consumers; live weather replaces climate).
   Removes the most wrong-shape per line changed, and cuts prefill.
2. **Feed live weather + the real date** (`fetch_live.py`'s lean block, ported). Proven S77.
3. **Adopt arm B properly** — remove `ITINERARY_STOP_CAP`, feed the balanced menu. The decision was
   made on measurement; the code never followed.
4. **Un-flatten `Listing`** and clean what a description carries. The Madrid menu fed
   *"Tickets can be purchased at the Teatro Monumental (listed above), at the tourist information
   centre…"* — cross-references and box-office admin, which is what the model then narrated. The
   typed fields exist and are being binned.
5. **Port the host picker.** The run picked a leak-free opener that named **1** stop over two leaking
   ones that named **4**. Right call on leak, but the app's tier scheme ignores termination, which is
   the axis v9's adoption actually rests on.
6. **Cut `ITINERARY_ATTEMPTS`** (see the speed section).
7. **Re-base the leak rail** — phrase-split `forbidden_terms`, plus the town's P1705.

### The rail audit is NOT this session (user)

**A key lesson to hold: the rails were built for E2B, a model that could do less than Bonsai** —
so the right move on each is to *subtract and re-measure*, not port
([[feedback-subtract-dont-port-for-new-model]]). But that is a session **after** the conversion,
because you cannot judge whether a rail is still earning its keep while the model is being fed the
wrong shape.

What is left of the S75 shed-list is essentially **multi-candidate + leak-pick**; the rest
(ROTATE-v2 sense-lens, appetite×form, two-stage gating, clue-lens gates) went with S80. Candidates
for that later audit: `ITINERARY_ATTEMPTS` best-of-N and the tier picker · the `MIN_NAMED_STOPS`
content gate · `EAT_DRINK_CAP` · the prompt rails v9 inherited from v4.

**Two conversion items incidentally subtract a rail — note it so the audit does not double-count:**
removing **`ITINERARY_STOP_CAP`** (S67 built it because *E2B* spilled into "the next day" when given
more stops; S79's A/B showed Bonsai pays nothing for the full menu) and **cutting
`ITINERARY_ATTEMPTS`** (best-of-N is itself a small-model compensation). Both are on the list for
structural and latency reasons regardless.

**What does NOT get subtracted:** the leak rail. That is the game's invariant, not a model crutch —
it belongs to the product whatever is narrating ([[feedback-answer-leak-definition]]).

**Carried as an observation, NOT work for this session:** the opener invented dialogue ("a woman…
said"). v9's SYSTEM forbids invented signs and notices but says nothing about invented *speech*. It
may be a symptom of the junk-fed description rather than a scaffold gap — which is precisely why it
is not touched until the conversion lands ([[feedback-subtract-dont-port-for-new-model]]). Re-read it
after, then decide.

---

## UI — one item, and it is conversion cleanup

**In scope:** the UI still advertises a feature the conversion removed — *"Clues unlock once you find
the country"* promises clues that do not exist until Phase 3. Say something true, or hide the
control. That is finishing the conversion, not improving the UI.

**Everything else is judged AFTER the conversion, at the Phase 4 playtest** — including the opener
running long enough to push the map off-screen, which may simply stop happening once the message
stops carrying Get-around, climate and 4-of-13 stops. Recorded here so none of it is lost:

1. **The opener dominates the thread** — you scroll past prose to reach the pin. Re-read it on the
   converted message before treating it as a layout problem.
2. **The postcard is a giveaway for famous places.** Madrid drew the Cybele Palace — unmistakable to
   anyone who knows the city, before a word is read. S68 moved it into the opener always-visible; the
   guessing consequence was never re-examined. Options: keep it (it is a real clue and clues are the
   point), blur-until-tapped as originally designed, or prefer a non-landmark Commons image.
3. **The map opens at ~5,000 km scale**, so the first tap is a coarse dart. Intended for the country
   phase — verify it still feels right now the ladder is coming.
4. **Owed S68 verifications that have still never run** (S67's playtest drew no giant and never won a
   country): the giant path (`countryReached` split from `countryWon`), no "Follow the arrow" copy,
   bullseye scaled by country size, arrow over distance, image relates to content, map zoom centres
   on pin.

---

## Runnable when

A game plays start to finish on device with **no Get-around drift, live weather in the prose, the
full menu fed, typed listing fields available, the host picker in place**, and the GPU tier confirmed
in the log. Clues still absent — that is Phase 3.

**Then, and only then, the read** — and it belongs to the NEXT session, not this one:
`replayCapturedBatch` over captured anchors, compared against the host-side v9 output. That is the
first comparison worth making, because it is the first time the app feeds what the harness fed.
Tuning, if any is needed, starts from there — on a fresh anchor draw
([[feedback-fresh-anchors-each-pass]]).
