# Wend × HybridRoutingHarness — a possible direction of travel

> **Status: exploratory.** Written 2026-08-10 to be passed to the
> [HybridRoutingHarness](https://github.com/josanadev/HybridRoutingHarness) project as a proposal for
> combining the two lines of work. Nothing here is committed on either side. It is deliberately written
> for a reader who does **not** know Wend's internal shorthand — the session-number references are
> pointers, not prerequisites.

---

## 1. The two projects, briefly

**HybridRoutingHarness (HRH)** is a production-shaped on-device-first AI summariser whose real content
is the *infrastructure*: cost-aware routing between a local model and a cloud model, a deterministic
quality gate, offline queueing with encrypted payloads, live-consent handling, and an AI-Ops
observability dashboard. `RoutePolicy` and `QualityGate` are pure — no SDK bindings — and covered by a
table-driven test suite (44 tests / 5 suites). The iOS target is implemented end to end; the Android
target is contract definitions awaiting a mirrored Kotlin implementation. A dual Go + Cloudflare Worker
privacy proxy sits behind an OpenAPI 3.1 contract with golden fixtures and fault injection.

**Wend** is an on-device AI feasibility investigation dressed as a game. Pip — the user's mini-me —
goes somewhere real each day and writes about the trip; the player reads the writeup and guesses where
Pip went, asking for clues when stuck (verbal GeoGuessr). All content is generated from live retrieved
data: Wikivoyage listings and prose, Wikidata claims, a Commons image, Open-Meteo weather. The
deliverable was never the app — it is *answers* about what small on-device models can and can't do for
a narrative product. Roughly eighty sessions of measurement sit behind it.

Wend currently ships **Bonsai-4B-Q1_0** (572 MB, 1-bit quant) via mainline llama.cpp with a hand-written
JNI wrapper, GPU-first over Adreno OpenCL with a CPU fallback. Measured on a Snapdragon 8 Gen 3: GPU
15.14 tok/s vs 5.27 same-session CPU, prefill ~18× faster on GPU. On an older SD845 device the CPU tier
came out at ~8 minutes per opener — unusable — so the device range is scoped to roughly 2022+
Snapdragon 8-series. That build complexity (OpenCL cross-compile, vendor-driver resolution, asset packs)
is real and ongoing.

---

## 2. The idea

HRH routes on **failure**: try local, run a deterministic gate, escalate to cloud if the gate fails.
That needs a gate, a fallback path, and a latency tax on every escalation.

Wend suggests a second, orthogonal axis: route on **fungibility** — is this artefact the same for every
user, or is it personal?

This turns out to be a very clean cut for Wend, and it is not specific to Wend:

- **The opener is fungible.** It is a function of (anchor, date, weather). It has *zero* user-specific
  input. Every player on a given day gets the same place and the same weather. Generating it per-device
  is N−1 wasted generations.
- **The clue rungs are mostly fungible.** Wend's clue ladder is derived from the Wikivoyage
  `IsPartOf` chain (Asia ⇒ Southeast Asia ⇒ Philippines ⇒ Visayas ⇒ Negros ⇒ Dumaguete; resolves 20/20
  on random draws, mean ~4.9 usable rungs). A clue for the rung "Uusimaa" is the same clue for everyone
  stranded at Uusimaa. What is personal is *which* rung you reach and *how many*.
- **Only the response to a specific wrong guess is genuinely personal.**

So the split is: **generate the shared material once, server-side, at whatever quality you can afford;
personalise on-device; escalate only when the device can't.**

The economics change category, not degree. Cloud cost stops being *O(users × escalation rate)* and
becomes *O(days)*.

---

## 3. Proposed architecture

```
TIER 0 — DAILY BATCH  (cron, ~1× per day, shared by the entire user base)
  pick anchor (global play-count weighting)
   → fetch Wikivoyage + Wikidata + Commons + Open-Meteo
   → build itinerary context
   → Claude Opus 5: best-of-N openers + judge pass
   → also pre-generate all ~5 rung clues
   → bundle.json  { opener, postcard, rung ladder material,
                    pre-generated rung clues, forbidden-term set,
                    coords, local date, weather }
   → object storage / CDN

APP LAUNCH
  GET /bundle/2026-08-10  → cache locally
  everything below plays offline from here

PER-USER, LIVE
  geometry: Haversine distance, warmth bands, bearing arrow
      → pure code, no model, already built, deliberately never model-refereed

  clue requested at rung N:
    TIER 1  platform on-device model over bundle.rungs[N]      free, ~1–3 s
              Apple FoundationModels (iOS) / ML Kit GenAI → Gemini Nano (Android)
              → QualityGate: no leak · terminates · names ≥1 real thing · grounded
              → pass → render

    TIER 2  device ineligible, model not ready, or gate failed
              (a) serve bundle.clues[N]  — pre-generated, $0, works offline
              (b) POST /clue → proxy → Claude, only if a genuinely
                  guess-responsive clue is wanted
```

**Note the geometry line.** Wend measured repeatedly that a small model cannot referee geography — it
confabulates, confirms any guess, and argues when corrected. Distance, bands, and the direction arrow
are deterministic code; the model only *voices* the verdict. That constraint should survive any
combination of the two projects.

---

## 4. What each project contributes

### HRH → the combination

| Piece | Fit |
|---|---|
| `RoutePolicy.decide(ctx)` | Directly reusable for the tier-1 → tier-2 decision. `modelAvailable` in particular is load-bearing: Gemini Nano downloads on demand and can be absent or mid-download, and Apple Intelligence eligibility is hardware-gated. |
| `fallbackAfterQualityFailure(ctx)` | Exactly the tier-1-failed path, including the deliberate refusal to re-consult the primary matrix (which would risk looping back to `onDevice`). |
| `QualityGate` shape | The *contract* — deterministic, inspectable, never asks the model how confident it is — transfers wholesale. The specific checks do not (see below). |
| `server/` proxy | Tier 2 is essentially built: Go + CF Worker twins, bearer auth, OpenAPI 3.1 contract, golden fixtures, keyless mock, `X-Simulate-Fault`, CORS. Reshape the contract summarize→clue. |
| Telemetry + Ops dashboard | Arguably worth more to Wend than the routing. An investigation wants exactly this: on-device rate, quality pass rate, fallback causes, p95 latencies. Wend has been hand-rolling equivalents in throwaway Python. |
| Simulation panel | Fault injection for "force offline / model downloading / device not eligible / gate failure" is precisely the matrix a game needs exercised before shipping. |

### Wend → the combination

| Piece | Fit |
|---|---|
| **A gate with teeth** | Wend's picker is already a quality gate in all but name: it scores candidates on `(clean, endsClean, named, -words)` where `clean = no leak AND ends_clean AND no next-day spill`. The leak detector is data-driven, not hardcoded — forbidden terms come from the place's own label phrases plus Wikidata P1549 demonyms and P1705 native label, so it survives a random draw. It is a materially stronger gate than keyword-overlap coverage. |
| **A measured failure taxonomy** | ~80 sessions of what small models actually get wrong on narrative generation: detail-stapling from list adjacency, name-stripping collapse proportional to how central the name is, invented signage surviving explicit rails, recall-based landmark relocation. Useful input to *what a quality gate should check for*. |
| **Eval methodology** | Fresh random anchors every tuning pass (iterating against a fixed set fits the sample); measured noise floors before tuning on a metric (naming swings ~20pp from the draw alone at n=10, vs 0–3pp between scaffolds). Both are transferable discipline for any prompt-tuned product. |
| **A non-summariser use case** | HRH's routing matrix has only ever been exercised against one surface with one shape. Wend has three surfaces with different generation *policies* (opener / clue / verdict), which is a real stress test of whether the abstraction holds. |

### What HRH would need that it doesn't have

1. **A batch tier.** Tier 0 has no analogue in HRH — it is a scheduled job plus a static artefact, not a
   request-time route. It sits *above* `RoutePolicy` rather than inside it.
2. **A different gate.** `coverageAdequate` (keyword overlap ≥ 0.35 between source and summary) and
   `actionItemsWhenExpected` are summariser-specific. A narrative gate wants: no answer-leak, terminates
   cleanly, names at least one real fetched thing, no ungrounded proper nouns or numbers. The *shape* of
   `QualityGate` is right; the checks are a different set.
3. **A Kotlin implementation.** Wend/Track-B is Android-first (KMP shared engine, native front-ends).
   HRH's Android target is currently contract definitions. This is the most concrete piece of work the
   combination would need, and it is squarely in HRH's stated plan already.
4. **Roughly 40% of HRH is dead weight here.** Privacy lock, AES-GCM payload encryption, Keychain /
   Keystore key management, cloud consent, purge-on-revoke. Wend's payload is *public data about a public
   place* — the opposite of private notes. Of HRH's eight routing inputs, Wend genuinely uses
   `modelAvailable`, `networkState`, and arguably `budgetRemainingCents`. That's fine — a harness with
   unused dimensions is not broken — but it should be said out loud rather than discovered.

---

## 5. Models and cost

Pricing per million tokens (Anthropic first-party, current as of 2026-08-10):
**Claude Opus 5** `claude-opus-5` $5 / $25 · **Claude Sonnet 5** `claude-sonnet-5` $3 / $15
($2 / $10 introductory through 2026-08-31) · **Claude Haiku 4.5** `claude-haiku-4-5` $1 / $5.

### Tier 0 — daily batch

Opus 5, no hesitation. This is one generation a day for the entire user base, so quality is effectively
free and the constraint is taste, not budget.

| Item | Estimate |
|---|---|
| Opener: ~2k in / ~400 out, best-of-8 | ~$0.16 |
| Judge pass over the 8 candidates | ~$0.02 |
| 5 rung clues, best-of-4 each | ~$0.16 |
| **Per day, whole user base** | **~$0.35 → ~$130/year** |

With adaptive thinking at high effort, call it 3–4×: **~$500/year, everything, forever.** Against that,
running twenty candidates through a critic loop is not a decision worth agonising over. This is the
single most important number in the document — it means the opener-quality problem, which has consumed
the last several months of Wend's work, becomes a budget question that is already answered.

### Tier 1 — device

$0. Free platform inference on eligible hardware.

### Tier 2 — live escalation

Two flavours:

- **(a) Static fallback** — serve the pre-generated rung clue out of the bundle. **Zero marginal cost,
  zero latency, works offline.** This should be the default.
- **(b) Live guess-responsive clue** — the daily bundle is a *perfect prompt-cache prefix*: byte-identical
  for every user all day, continuously re-warmed by traffic, so cached input reads at ~0.1×. Roughly
  **$0.004/clue at Opus 5**, **$0.0004 at Haiku 4.5**. Three clues in a game ≈ **1.2 ¢/game at Opus,
  0.1 ¢ at Haiku**.

At 10k DAU with a 50% escalation rate that's ~$60/day at Opus vs ~$5/day at Haiku. **This is the one tier
where model choice materially matters**, and it is a product decision rather than a technical one —
flagging it rather than presuming.

### Infra

- Cloudflare Workers paid plan — **$5/month**
- R2 for bundles — negligible at a few hundred KB/day, edge-cached
- Cron — Worker cron trigger, included (or a scheduled GitHub Actions workflow if the generator stays in
  Python next to the existing harness scripts)

**All-in at bench scale: ~$15/month**, before any live tier-2 traffic.

---

## 6. The tier-1 model swap: what it buys, what it costs

The proposal drops Wend's bundled Bonsai in favour of the platform's on-device model — which is
precisely what HRH already does. This is worth stating plainly on both sides.

**Buys.** The 572 MB weights, llama.cpp, the JNI wrapper, the OpenCL cross-compile script, the
vendor-driver `libOpenCL.so` exclusion, `useLegacyPackaging`, the install-time asset-pack plan, and the
CPU-fallback tier all go away. The APK returns to a normal size. Two full sessions of build work retire
as maintenance burden.

**Costs, honestly:**

1. **The tuned scaffolds do not transfer.** Apple FoundationModels and Gemini Nano are ~3B models at sane
   precision, not a 1-bit 4B. Every clue-generation finding and the whole opener lineage was tuned against
   Bonsai's specific failure modes. A scaffold tuned for one model can actively hinder another — Wend
   measured this directly when moving off its previous model. The direction is favourable (these models
   are better, so it is mostly *subtraction* of rails) but it is a re-tuning arc, not a swap.
2. **Two on-device targets instead of one.** AFM on iOS, Gemini Nano on Android — two tuning surfaces.
   This kills a real prize: one llama.cpp narrator serving both platforms was the first hard payoff of
   Wend's extreme-quant work. HRH already accepts this cost and mirrors contracts by hand; the *prompt
   scaffolds* would also need mirroring, which is an ongoing burden rather than a one-off.
3. **Eligibility moves, it does not vanish.** AFM needs Apple Intelligence hardware; Gemini Nano needs
   Pixel 8+ / Galaxy S24+ — comparable to Wend's ~2022+ SD8 gate, arguably narrower on Android. The win is
   not wider tier-1 coverage; it is that **tier 2 catches everyone else**, which today's app cannot do at
   all. That is the real structural improvement.
4. **Availability is runtime state.** Gemini Nano downloads on demand; Apple's guardrails can refuse
   outright. Both surface as clue-generation failures the gate must catch — which is exactly why HRH's
   matrix treats `modelAvailable` as an input rather than a build flag.
5. **You no longer control the model.** Pinned weights you ship become someone else's model that updates
   with the OS. A tuned scaffold can silently regress on a Tuesday.

---

## 7. Open questions and risks

**The voice seam — the sharpest one, and the only thing no existing measurement predicts.** Pip's opener
would be written by Opus 5; Pip's clue, minutes later in the same chat thread, by a ~3B on-device model.
The mechanical newness dedup (subtract what the opener actually named) survives fine — it is name
matching, not style. But *one character with two visibly different writers* is a product-quality problem
neither project currently has. This needs a read before anything else is built.

**Two enforcement points for one invariant.** The answer-leak rail would run server-side *and*
device-side. If the forbidden-term sets are derived independently they can diverge, and you get the case
where the opener carefully dodged a term and the clue hands it over. Cheap fix: **ship the forbidden set
in the bundle**, derived once, server-side. Worth designing in rather than patching later.

**A shared daily bundle changes the spoiler threat model.** The answer coordinates must be on-device for
Haversine scoring — that is already true today, since the app picks its own anchor. But a *shared* bundle
means one person dumping it spoils the day for everyone, which per-device random draws structurally
prevented. Wordle had exactly this problem and shipped anyway. Options: accept it; score server-side;
or ship a coarse hash and resolve exactly on win. Worth a decision, not a discovery.

**Replay.** One game a day is a real product constraint (and, arguably, a feature — Wordle, the NYT
crossword, GeoGuessr's daily challenge all trade replay for shareability). If on-demand replay is wanted,
it needs a pre-generated pool rather than per-user generation, or the cost model reverts.

**A deterministic gate cannot see the failure that matters most.** This is the honest limit of the whole
routing idea, and it is worth HRH hearing. A quality gate is definitionally an absence-of-defects scan.
Wend's measured experience is that *absence of defects ≠ value* — monotony and blandness only show up
comparatively, against a human read. The gate will reliably catch leaks and truncation and reliably pass
mush. Tier 0 sidesteps this by being cheap enough to afford a judge model (or a human glance) at n=1/day;
tier 1 does not, and the gate there should be understood as a floor, not a quality bar.

**What HRH's abstraction is being asked to do that it wasn't designed for.** Three surfaces with
different generation *policies* rather than one; a batch tier above the router; and a routing decision
that is partly known at build time rather than entirely at request time. If the abstraction creaks, that
is itself a useful finding for HRH.

---

## 8. Probes, in order

Each is small, each is a real answer, and each is cheap enough to abandon.

1. **The voice seam.** Generate one opener at Opus 5 quality host-side, hand it to a platform on-device
   model for the clue round, and read the resulting thread end to end *as a player*. Not a defect scan —
   a human read. This is the highest-information, lowest-cost probe and it gates everything else.
2. **Can the platform model do the clue at all?** Wend's clue-generation gate passed on *Bonsai*
   (all three ladder altitudes, zero leaks across 42 candidates). That result does not transfer. Re-run
   the same three altitudes on AFM and on Gemini Nano, on real devices, on freshly drawn anchors.
3. **One day, end to end.** A script that picks an anchor, fetches, generates best-of-N with a judge, and
   writes a real `bundle.json`. Mostly a port of two existing Python harness scripts. Turns every cost
   figure above from an estimate into a measurement.
4. **Only then**, the routing work: reshape HRH's proxy contract summarize→clue, swap the gate's checks
   for narrative ones, and mirror `RoutePolicy` into Kotlin.

---

## 9. What this would mean for each project

**For HRH.** A second, materially different consumer of the same routing core — which is the strongest
evidence any abstraction can get. A concrete driver for the Kotlin implementation. A stronger quality
gate to borrow from. And a new axis in the model — batch/fungible vs live/personal — that is genuinely
reusable beyond this pairing: any product with shared daily content and personal interaction has the
same shape.

**For Wend.** The opener-quality problem becomes a solved budget question. The 572 MB bundling burden
and the device-range scoping both retire. The investigation's question narrows from *"can we bundle a
small model for a narrative product"* to *"can the platform's free on-device model carry the responsive
half of one, with a server carrying the shared half"* — narrower, cleaner, and commercially more useful.

**The cost to Wend, stated fairly.** It concludes the extreme-quant bundling arc as a *measured
breakpoint* rather than a product path. That was a substantial line of work and it deserves to be
written up and closed deliberately, not quietly dropped. Its findings — that a 1-bit 4B model narrates
fed structured facts faithfully but cannot be a source, that it needs a modern GPU to be usable at all,
and where exactly its floor sits — remain the reason anyone would trust the tiering decision above.

---

## 10. Not decided

Everything. This is a direction of travel, written to be argued with. The three probes in §8 are the
cheapest way to find out whether it survives contact.
