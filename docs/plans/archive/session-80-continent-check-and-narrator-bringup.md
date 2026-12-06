# Session 80 — the continent-rung check, then narrator bring-up (Phase 0)

> Written S79-close. Two **independent** pieces, ordered cheapest-first: a host-side read that
> costs no device time and could change the ladder's shape, then the on-device wiring that unblocks
> everything else. Either can be dropped without stranding the other.
>
> Context: [`test-2-ladder-build`](../test-2-ladder-build.md) (the build order) ·
> [`e2b-vs-bonsai-workflow-map`](../e2b-vs-bonsai-workflow-map.md) (the reasoning behind it).

---

## Piece 1 — does the CONTINENT rung have real clues? (host-side, no device)

### Why it's first

S79 widened the ladder from a fixed 3 tiers to **every `IsPartOf` rung with material** — measured
20/20, mean 5.3 rungs. The new rungs at the top are the **continent** (Asia, Europe, North America,
Oceania) and the **sub-continent** (Southeast Asia 29,354 chars · East Asia 25,945 · Nordic
countries 25,453 · Mid-Atlantic · New England · Visayas · Iberia).

Those rungs are **unproven**. They sit exactly where the region tier sat before S76 — plausible,
untested. S76 proved country / region / town; nobody has read a continent clue.

It's the cheapest open item in the whole plan (one extra tier row in an existing harness) and it
can change the ladder's shape, so it should run before anything is built on the assumption.

### The specific risk to look for

**Stereotype collapse.** At continent scale "what's distinctive" may flatten into the generic —
the same failure S76 saw with thin-data USA (true-but-dry), but worse, because a continent article
is *about* generality. A continent clue that says "the food is varied and the cities are old"
narrows nothing.

Second risk: **the sub-continent may be the better rung.** "Nordic countries" or "Visayas" is a far
sharper narrowing than "Europe" or "Asia". Measure both — the answer may be *drop the continent
rung and keep the sub-continent one*.

### Method

Extend `~/StudioProjects/quant-spike/read_clues.py` with a continent tier, mirroring the proven
country/region rows:

- **Anchors:** a **fresh** draw ([[feedback-fresh-anchors-each-pass]]) via `draw_anchors.py`, then
  resolve each one's `IsPartOf` chain (the S79 scratch probe walks it) and take its continent and
  sub-continent rungs. Never hand-list the articles — that was fine as an S76 fixture but the point
  now is that the chain addresses them automatically.
- **Data:** the rung article, sections in the S76 **eat-first** order (the primacy fix), name-
  stripped for everything at-or-below the rung, capped.
- **Prompt:** the shared clue `SYSTEM` unchanged + a continent `TASK` mirroring the country one
  (`"Never write the name of the continent, the country, the region, or the town."`).
- **Sampler:** locked — temp 0.5 / top_p 0.9 / top_k 20 / min_p 0. Best-of-3.

### Pass criteria (per rung, same shape as S76)

1. **narrows at its altitude** — a reader gets meaningfully closer than "somewhere on Earth"
2. **no bare-name** ([[feedback-answer-leak-definition]])
3. **distinct** from the country / region / town clues for the same place
4. **not a stereotype** — the new one. Does it name anything real, or is it mood?

### Outcomes and what each means

| result | action |
|---|---|
| both rungs pass | ladder stands as planned; build both |
| sub-continent passes, continent doesn't | **drop the continent rung**, start the ladder one level down |
| neither passes | the ladder starts at country — back to S76's proven three, and §5's "use every rung" applies only *below* the country |

Whatever happens, record it in the map's §5 "Open" list rather than leaving the assumption standing.

---

## Piece 2 — Phase 0: the narrator seam, Bonsai in the game (on device)

Nothing else in the build can start until `GameSession` runs on Bonsai instead of `GemmaEngine`.

### What to build

- **A `PlaceNarrator`-shaped interface** — `opener` / `clue` / `verdict`. The same seam Track-B
  will use, so the shapes get exercised here first (bench engineering bar —
  [[feedback-engineering-bar]] — no product scaffolding).
- **`BonsaiNarrator`** over the existing `BonsaiLlama` JNI: GPU-first with CPU fallback (the
  `GemmaEngine` shape, proven S73/S74), the locked sampler, `SYSTEM_V9` for the opener.
- **Model staging** — reuse `BonsaiStaging`.
- **`GameSession` takes the narrator, not the engine.**

### The gotcha that will bite first

S74's `-PwendOpencl` fix excludes LiteRT's bundled 80 KB `libOpenCL.so` (a Khronos ICD loader that
enumerates via manifests the sandbox can't see) so that `libggml-opencl.so`'s `NEEDED libOpenCL.so`
resolves to the **vendor Adreno driver** instead.

That was safe because **the `:bonsai` spike runs in its own process, which never loads LiteRT.**
Phase 0 puts Bonsai in the **main** process, where LiteRT is present. The shadowing may return —
and it fails **silently**, falling back to CPU (~5 tok/s vs ~15, i.e. an opener at ~85 s instead of
~25 s) rather than erroring.

**First thing to check:** `nativeBackendInfo()` reports `Adreno`, not a CPU-only device list. If it
doesn't, the options are to keep the narrator in its own process, or to drop LiteRT from the bench
build entirely now that nothing on the game path needs it.

### Runnable when

One opener generates **on device**, from `SYSTEM_V9`, with the GPU tier confirmed in the log.

Note this is *before* the data-layer rebuild (Phase 1), so the opener will still be fed the old
E2B-shaped message. That is fine and deliberate — Phase 0 proves the **runtime path**, not the
data. Expect the output to be worse than the host-side v9 read until Phase 1 lands; don't read it
as a scaffold regression.

---

## What this session is NOT

Not Phase 1 (the data layer). Not the ladder. If both pieces land with time to spare, the next
thing is **Phase 1's town-rung half** — un-flatten `Listing`, delete the two distiller calls, drop
`engine` from the fetcher — which is self-contained and independently verifiable.
