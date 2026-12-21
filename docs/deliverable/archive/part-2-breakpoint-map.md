# The breakpoint map — when each model tier earns its cost

> **Archived at S196, superseded.** Written S20 (judgement axis added S44) and not updated after; its tier ladder is
> built on a model removed at S80. The current answer is the verdict page, [**How far can a small on-device model carry a
> narrative game?**](../README.md), and the finish line is [`project-goals`](../../plans/project-goals.md). Two sections
> were kept and refreshed in [Part 1, *The feed and the judgement*](../part-1-methodology.md#the-feed-and-the-judgement):
> the C axis and the judgement axis. Nothing below has been updated.

> **Deliverable, Part 2 of 3.** Where a small self-bundled on-device LLM is enough,
> where it stops, and what you move to when it does. Builds on
> [Part 1 — the methodology](../part-1-methodology.md) (the framework that makes the
> bottom tier viable at all) and feeds [Part 3 — the future-product planning doc](part-3-planning.md)
> (which picks a tier and pre-registers the one open experiment).
> Source notes: [`data-enrichment-direction.md`](../../notes/data-enrichment-direction.md)
> (the tier table), [`manufacturer-hosted-tiers.md`](../../notes/manufacturer-hosted-tiers.md)
> (the verified-private-cloud landscape), [`on-device-ai-notes.md`](../../notes/on-device-ai-notes.md)
> (the latency numbers), and the Q1–Q5 status in [`investigation.md`](../../investigation.md).
>
> Voice: straight technical reference. Audience: a dev deciding *which* tier to build a
> narrative feature on, who needs the honest evidence behind each option — not a sales sheet.

## What a breakpoint map is, and why this one is honestly uneven

A breakpoint map answers one question: **at what point does the cheaper tier stop being
good enough, and what does the next tier cost you to cross that line?** It is not a
benchmark table. Its value is in *naming the tiers correctly* and *qualifying the evidence
behind each boundary* — telling you which breakpoints are measured, which are inferred, and
which are named-but-unprobed, so you can decide how much to trust each one.

This map is deliberately uneven, and saying so up front is the point. The investigation
measured the **bottom tier (A1)**, the **data-enrichment axis (C)**, and the **judgement axis**
(A1 as a referee, not just a narrator) thoroughly and on-device. The boundaries *above* A1 are
progressively less-evidenced: the A1→A2 step is
tier-class inference, the A1→B1 step is a single-anchor probe, and the B2 tier emerged
mid-investigation and was never in scope to measure. A breakpoint map that pretended
otherwise would be lying. The honest version tells you exactly how far each claim can carry
weight.

## The tiers, and the one constraint that orders them

The reflexive framing is "on-device vs hosted," a binary. That binary is wrong in two ways:
it hides a manufacturer-on-device tier between self-bundled and cloud, and — since
mid-2026 — it hides a verified-private-cloud tier between standard cloud and on-device. The
real axis has four model tiers plus one orthogonal data axis.

The **single load-bearing constraint** that orders them is **user-data-locality** — does the
*user's* data leave the device. This is the constraint that actually matters for a privacy-
or trust-positioned product. It is *not* the same as everything-locality (model weights on
device, place-data on device); those two were inherited assumptions in the original framing
and neither is load-bearing (the investigation was already making network calls for place
data the whole time — see the C axis below). Naming user-data-locality as the only
load-bearing constraint is what reveals the tier structure: **three of the four model tiers
satisfy it.**

| Tier | What it is | User data stays local? | Quality | Install friction | Device reach | Evidence in this investigation |
|---|---|---|---|---|---|---|
| **A1** | Self-bundled on-device (Gemma 4 E2B, ~2.4 GB, LiteRT-LM) | ✅ | mid | **high** (large download) | broad | **Measured** — the bench, S1–S19 |
| **A2** | Manufacturer on-device (Apple AFM 3 Core/Advanced; AICore + Gemma 4 / Gemini Nano) | ✅ | higher | low (no download) | **narrow** (A17 Pro+ / Pixel 8+) | **Inferred** — Probe 10, never run |
| **B2** | Verified-private cloud (Apple PCC, Google PAIC) | ✅ *(architecturally — sealed enclave, no retention)* | high | low | narrow (Apple) / first-party only (Google) | **Named, un-probed** — Probe 1f open |
| **B1** | Standard hosted (Claude, Gemini, GPT) | ❌ (prompt content leaves the device) | highest | low | universal | **Single-anchor** — Probe 5i, Q4 |
| **C** | **Data enrichment** — *orthogonal*: any tier + fetched public-API place data | ✅ (no user data; just `(lat,lng)` / placeName) | additive | additive | additive | **Measured** — S14a/S16 |

The privacy line falls between **B2 and B1**: A1, A2, and B2 all keep user data local; only
B1 sends prompt content to a provider under terms-of-service governance. Everything below
the B2/B1 line is on the table for a privacy-positioned product; B1 is the only tier that
forces a framing concession ("data sent to a third-party cloud").

The rest of this document walks each tier and each boundary in order, with its evidence.

---

## A1 — the self-bundled floor (measured)

**What it is.** A ~2.4 GB Gemma 4 E2B int4 model bundled in the app, run via LiteRT-LM
0.12.0. No network for inference, no per-call cost, runs offline, broad device reach. This
is the tier the whole investigation was built on, and the only one characterised in depth.

**What it reliably does** (Q1–Q3, high confidence at E2B). With the Part 1 framework wrapped
around it — constrained-RAG menu, N-candidate sampling, deterministic scoring, two-stage
opener, lens-viability gate, purpose-framed prompts — a self-bundled E2B model produces
**reliable narrative output for a downstream task**: novel, non-leaking, in-band, locale-
coherent. The cleanest snapshot (Probe 5h) was 48/48 novel, 0/48 prompt-echo/fabrication
(4a/4b), 0/48 opener-regurgitation, with verbatim non-Latin locale characters
recovered. The headline finding of
Part 1 restated as a tier claim: **at A1 the model is the least important part of the
system; the framework carries the reliability.** That is what makes A1 viable at all — and
it is also why the principles transfer upward (a more capable tier needs *fewer* of these
patches, not different ones).

**Where it stops — two distinct limits, only one of them fundamental.**

1. **Data-thinness (solved — by the C axis, not by changing tier).** The S13a playtest
   surfaced the binding limit cleanly: *"there isn't enough real detail for a user to guess
   the place accurately."* The model's parametric knowledge of specific places is shallow,
   and a thin Overpass-feature menu doesn't carry locale-distinctive signal. This is *not* an
   A1-capability limit — it is a *data* limit, and it is crossed by the orthogonal C axis
   (below), not by moving to A2/B. S16 closed it at the data layer: rich, named, guidebook-
   grade menus. **Conclusion: data-thinness is not a tier breakpoint. Do not move tiers to
   fix it; enrich the data.**

2. **The stock-beat variety floor (the one genuine A1 limit — the Path-2/3 hinge).** Once the
   data is rich, a residual limit remains that *is* model-shaped: the model has one dominant
   writing mode it collapses into and resists external steering. Day-to-day openers share an
   invariant "stock-beat armature" (a watched stranger, end-on-a-drink, object-handling, a
   "small ___" tic). S14b decomposed it: **most of the armature is prompt-prescribed**
   (object-handling 16→7 and reading-activity 10→1 under a beat-strip; #16) and therefore
   on-device-fixable — but a genuine residue survives bare prompts (the watched-stranger
   reflex appeared 15/16 *unprompted*). Asked to self-generate variety, the model recursed to
   a single moodboard angle (#1 — can't ask a small model to self-generate range); fed
   variety as an external condition, it only partly obeyed. S16 added the complementary case:
   **landmark-monodominant anchors collapse to near-identical prose across seeds** (St Ives:
   same picks + near-identical telling all three runs), because no seed can select what isn't
   in the source data.

   This residue — *day-to-day sameness the framework cannot fully dissolve* — is the binding
   A1 limit. **Whether it is a fundamental E2B capability floor or crossable by training a
   controllable specialised small model is the investigation's open Path-2/3 hinge**,
   pre-registered as the controllability pilot and weighed in Part 3. It is the one place
   where the honest answer is "we don't yet know if the floor is the model or our use of it."

**Evidence grade: measured.** Q1/Q2/Q3 are substantially answered at A1; the two limits above
are both characterised (one solved, one named-and-bounded). This is the firmest row in the
map.

---

## C — data enrichment (measured; the highest-leverage non-model lever)

**What it is.** An axis *orthogonal* to the model tier: enrich the place-data fed into
whatever model you're running, by fetching public facts about a location at game time. No
user data leaves the device — only a coordinate or place name goes out, the same trust
posture as the OSM/Overpass calls the app was already making. C composes with A1, A2, or B2.

**Why it's in the breakpoint map at all.** Because it is the single most important lever the
investigation found that *isn't* a model choice, and because it dissolves what looked like an
A1 breakpoint (data-thinness) without spending any of the cost of moving up a model tier.
The reframe that opened it: *user-data-locality ≠ everything-locality.* The "place-data lives
on device" constraint was never justified — it was inherited. Dropping it costs nothing the
product cares about and buys a large jump in clue quality.

**What was measured.** S14a tested C live as a decorator over the existing loop (Wikivoyage
articles resolved by coordinate, distilled by a model prompt round — not regex/lookup, per
the AI-driven-choices principle — and appended as described clues). S16 promoted Wikivoyage
from decorator to **primary** source: a "day" became a *place*, not a jittered coordinate;
sections weighted at the input (See/Do high, Eat/Drink capped, logistics dropped). Result
over 8 anchors × 3 (24 cells, 0 errors): **the data premise is fully validated** — rich,
named, guidebook-grade menus (Snowdon Mountain Railway, Llechwedd Slate Mines, York Minster,
the Shambles), closing the S13a detail gap at the data layer.

**What C does and doesn't buy.** It closes *clue quality* (the thing it was for). It does
**not** by itself buy *per-day variety* for single-headline places — 7/8 anchors hit
adequate divergence (~75%), but landmark-monodominant anchors collapse because no seed can
select what isn't in the article. That residual is the A1 variety floor above, not a C
failure; C is doing its job (supplying signal), and the variety question is a model/form
question downstream of it.

**The headline find.** The strongest single data source is the **Wikimedia Enterprise
Wikivoyage API** (50k req/mo free tier, CC-BY-SA, uniform worldwide coverage, purpose-built
travel-domain "Understand"/"Respect"/POI structure). It wasn't on the radar before the S13a
research and is the most directly load-bearing answer to the data-richness gap. The full
option matrix (place-feature menus, reverse-geocode, country/region structured facts,
similarity primitives) is catalogued in
[`location-data-api-options.md`](../../notes/location-data-api-options.md); the operational
takeaways are: OSM-derived APIs cover the world *unevenly* (Western-Europe bias), Wikidata +
Wikivoyage are the most *uniform* because their structure forces every country to exist, and
country-level facts should be **baked at build time** (Wikidata SPARQL is too slow at
runtime) and shipped as a ~500 KB asset.

**One operational ceiling worth carrying.** The `.litertlm` context cap at A1 is **4096
tokens, not 32k** — feed the model a ~2.5k-token *slice* of an article, never the whole
corpus (16k-char feeds threw `INVALID_ARGUMENT` and silently fell back to OSM-only). This
limit eases as you move up the model tiers (A2/B have larger windows), which is one of the
clean reasons richer data composes *better* with higher tiers — they can actually digest more
of it.

**Evidence grade: measured.** C is the second-firmest row after A1.

---

## The judgement axis — generation is not refereeing (measured at A1)

**Why this is its own axis.** Everything above characterises A1 as a *narrator*: hand it a menu, get
reliable locale-coherent prose. But a narrative *product* often also asks the model to **referee** —
judge whether a guess is right, answer a free-form yes/no about the day, decide how *close* a guess
is. That is a different operation from generating, and it has a different, sharper breakpoint. Like
the C axis it is orthogonal to the tier ladder; unlike C it is a *capability* finding, measured
directly at A1 across three on-device probes (S41–S43).

**The through-line: judgement is data; the model is the voice.** At A1 the model is a reliable *voice*
for a verdict it is handed, and an unreliable *source* of the verdict itself. This is the
constrained-RAG discipline (#2) extended from facts to verdicts — the same reason you retrieve
place-facts rather than ask the model for them is the reason you compute a verdict in code rather than
ask the model to judge. Where the judgement reduces to a computation, keep it in code and let the
model phrase the result; where it is irreducibly open-ended reasoning, you are at the A1 ceiling.

**What A1 reliably does — voice a constrained answer (S41, measured).** Free-form Q&A grounded *only*
on the day's retrieved material works on E2B, single-call and light-touch: a deterministic location
pre-filter (the one hard guard — the model has no instinct to refuse "where are you?"), one grounded
answer call, and a one-sentence persona nudge to shrug cleanly. Over a 120-cell battery (24 questions
× 5 openers): zero external confabulation (30/30 off-topic questions — maths, jokes, "write my email"
— stayed in character and never answered), leak-bait 20/20 deflected by the pre-filter, in-material
answers grounded and distinctive. The *planned* mechanism — a gate ("is the answer in this text?") —
was the wrong one: E2B is unreliable at that meta-judgment and it over-shrugged ~90% of legitimate
questions; removing it and trusting the grounded answer stage was strictly better. **The finding:**
free Q&A is honest at A1 *because* constrained-RAG + a strong persona substitute for the reasoning a
gate would need — a voice task, and A1 does voice.

**Where refereeing breaks — three located limits (S42–S43, measured).**

1. **Geography / guess-closeness: cannot judge (S42).** Handed the judgement of whether a guess
   matches the hidden place, E2B confabulates confidently and inconsistently — confirms wrong
   countries ("china?" → "you've got the country!"), asserts the wrong hemisphere, and *doubles down
   and tells the user they are mistaken* when corrected. It plays along with *any* guess because it
   can't compare the guess to the true place even with the answer ("Kyoto, Japan") in its own prompt.
   **Consequence:** the win/closeness verdict must be **deterministic code** (compare guess to anchor;
   geocode + haversine for closeness); the model only phrases the verdict the code hands it.

2. **Withholding a location in its own context: cannot (S42).** Grounded Q&A leaks the bare place name
   by *salience, not overload* — full-material Bristol answered "is this the UK?" with "Yes, I was in
   Bristol" on turn 1, and stripping the opener didn't help (2/3 runs leaked the bare town on the first
   question). You can't strip the name out because the clues themselves carry it. **Consequence:**
   anything about *where-it-is* needs a deterministic where-router that never reaches the model, plus
   honest-failure for slips — the same "verdict is code" shape.

3. **Bounded yes/no refereeing: works, with a specific break (S43).** The sharpest measurement — a 20
   Questions ground-truth battery (entities × yes/no tagged DIRECT / INFERENTIAL / COMPARATIVE /
   UNKNOWN, RAG vs bare-parametric), E2B. The break is **not uniform**:
   - **DIRECT + INFERENTIAL hold at ~95% with RAG, even on entities the model has never heard of** — it
     reads an unfamiliar article's category ("gharial → crocodilian") and reasons from it ("→ lays
     eggs"). The fetch is load-bearing here (bare-parametric drops to 85–90%). Category/property
     refereeing is a real A1 capability, and the C-axis fetch is what carries it on unfamiliar entities.
   - **COMPARATIVE collapses to coin-flip (~50–60%), and the fetch doesn't rescue it.** Size / scale /
     temporal estimation is the wall: the article rarely states size, so the model can't estimate it
     for an unfamiliar thing — it mostly hedges, sometimes confidently errs ("did Zenobia live >500
     years ago?" → no; she lived ~1,750).
   - **Honest abstention degrades, and RAG makes it *worse*.** On genuine unknowns the article's
     presence *licenses over-reading* — the model asserts on specifics the lead never states ("are
     there >1,000 of them left?" → no, because it says "endangered"). Confabulation-on-unknown was
     higher *with* the article (40%) than without (30%).
   - **Game-safety metric:** across 100 decisive (yes/no) questions on obscure entities, a **7%
     confident-wrong "lie" rate** (0% on famous entities) — disqualifying for a game where one wrong
     answer poisons the round.

**The tier implication — this is a B1/B2 breakpoint, and it is the #20 finding again.** Refereeing is
reasoning, and A1's framework substitutes *structure* for reasoning, not reasoning itself (#20). So the
judgement axis splits exactly along whether the judgement can be made deterministic:

- **Judgement that reduces to a computation** — is the guess the right token? how far is it (haversine)?
  is it in this category? — *stays in code at A1*, with the model as voice. No tier move; this is the
  cheapest and most reliable path and is what the product should do wherever possible.
- **Judgement that is irreducibly open-ended reasoning** — arbitrary yes/no comparison, honest
  abstention over unbounded claims, open guess-closeness with no distance metric — is at the **A1
  ceiling** and needs B1/B2 (or must be designed out of the product). Same boundary as the generation
  story: you move up a tier for reasoning, not for reliability — and refereeing is reasoning.

**Evidence grade: measured (three on-device E2B probes, S41–S43).** The direction is firm; the S43
comparative percentages are N=1/cell over 10 entities/battery (seed-noisy, but a 95→50 gap won't
reverse). **Untested above A1:** whether B1/B2's reasoning clears the comparative + abstention break,
and whether a bigger model can withhold a location it holds — an early signal cuts the *wrong* way
(the S33 AFM gate saw a bigger on-device model name the place *outright*, #21), so withholding may get
*harder* with fluency, not easier. That is a hypothesis for the same B2 probe (Probe 1f) Part 3
pre-registers.

---

## A1 → A2 — manufacturer on-device (inferred, not measured)

**The breakpoint.** A2 is a manufacturer-shipped on-device model — Apple AFM 3 Core (3B
dense) / Core Advanced (20B sparse, 1–4B active), or Android AICore running Gemma 4 / Gemini
Nano 4. It satisfies user-data-locality exactly as A1 does, but trades A1's two weaknesses
for one new one:

- **Gains:** no ~2.4 GB download (the model ships with the OS), and a higher quality floor
  (a 20B-sparse on-device model is substantially more capable than E2B).
- **Loses:** device reach. A2 is gated to recent flagship hardware (A17 Pro+ on iOS; Pixel
  8+ / select Samsung on Android). A1 runs broadly; A2 runs on a narrow, recent slice.

**Why you'd cross it.** The two A1 weaknesses A2 fixes are exactly the two that bite a
*product* (as opposed to the investigation): the install-size friction that tanks free-app
conversion, and the quality floor — including, plausibly, the stock-beat variety floor, since
a larger model has more range to steer. If A2's quality lifts the variety floor, the
controllability-pilot question (Part 3) becomes less urgent for the product even if it stays
scientifically interesting.

**The evidence gap — this is the load-bearing caveat for the whole upper map.** The claim "A2
likely outperforms A1" is **tier-class inference** (a bigger, better-trained model on the same
privacy posture), *not measurement*. It was never run. It is registered as **Probe 10** (run
the Part 1 fixture against AFM 3 base and AICore/Gemini Nano) and is device-gated — it needs
an A17 Pro+ device and a Pixel 8+ device the investigation didn't have. The inference is
defensible (it would be surprising if a 20B-sparse model underperformed E2B on this task) but
it is the central unmeasured step, and the planning doc's v1 recommendation (Part 3) rests on
it. **State it as inference wherever it appears; do not launder it into a measured result.**

**Evidence grade: inferred (Probe 10 open, device-gated).**

> **Refinement — 2026-06-29 (manufacturer-tier research pass).** The *access + device-coverage* half
> of this breakpoint is **no longer inferred — only quality still is** (Probe 10). Verified from
> public facts (full detail + sources in `manufacturer-hosted-tiers.md`):
> - **iOS A2** (on-device AFM 3 Core) is **free, no entitlement, and uniform across ~940M devices** —
>   the table's single "narrow" cell *understates iOS badly*. **But its on-device window is 4096
>   tokens, fixed** — the same cap as A1 — so the on-device manufacturer model does *not* buy the
>   context win; only B2/PCC's 32K does.
> - **Android A2** is the opposite: free/no-key but **flagship-only, version-non-uniform** (Nano
>   1/2/v3/4 differ per device → a tuned prompt stack doesn't transfer), and **the newest tier is
>   2026-flagship-only** (Nano v3 needs 12 GB RAM + flagship SoC; *excludes* Pixel 9 / Galaxy S25).
>   **There is no single resident model an Android app can target.** Read the table's "narrow (A17
>   Pro+ / Pixel 8+)" cell as *iOS-broad-and-uniform / Android-narrow-and-fragmented*.
> - **The A1 "make it smaller to broaden reach" intuition is measured-closed** (S23/S24): the smallest
>   *content-usable* self-bundled bundle is **Gemma 3 1B int8 = 1.2 GB** (~2× < E2B, not <300 MB); 270M
>   is content-nonsense at any precision and 1B-int4 is gibberish (the 262k-vocab embedding table is
>   the floor). FORM-control is trainable at any size; CONTENT coherence is base-capacity. **The
>   self-bundled advantage over A2 is uniformity + a floor you control, not lower-spec reach.**
>
> **Update — S36 (2026-06-29): A1-internal scaling now measured on-device, both directions — E2B holds.**
> The Android-PoC model gate ran the realistic A1 spread *on-device* (clean per-AVD): **E4B** (+41%
> size, S35) cleared the S31 landmark-bleed floor but left the gesture tic — a marginal edge, not a
> floor E2B can't reach → **out**; **Gemma 3 4B** (the same-size-more-capable candidate) is **capable
> (S22 host) but undeployable** — no functional int4 self-conversion, int8 ≈ 5 GB kills size-parity;
> the **trained Gemma 3 1B** (−54%, 1.2 GB — the skipped S25 run, finally done) showed a **base-capacity
> content floor on-device** (catastrophic decode loops, `<pad>` leakage, foreign-script garble,
> confabulated geography) → **out**. The failure is *base-capacity, not off-distribution prompting* (a
> baseline arm on a different prompt shows the identical floor; off-distribution can't cause loops/pad/
> garble) — so **retraining the small model on the product prompts doesn't rescue it** (FORM/appetite is
> trainable; CONTENT coherence is not). **Net: scaling within self-bundled A1 is a wall in both
> directions** — bigger doesn't fix the floors, smaller breaks down past the 270M↔1B cliff, same-size-
> more-capable is undeployable. The A1 floor (E2B) is the one you control, and it is the floor.

---

## A1 → B1 — standard hosted (single-anchor measurement, Q4)

**The breakpoint.** B1 is a frontier hosted model (Claude, Gemini, GPT) behind an API. It is
the only tier that **fails user-data-locality** — prompt content leaves the device under the
provider's terms of service — so for a privacy-positioned product it is the tier of last
resort, justified only when no local tier clears the bar.

**What was measured (Q4's first real answer, Probe 5i).** A single-anchor comparison (Jerusalem,
multi-turn) against the post-12.7 framework gave the first concrete hosted-vs-on-device data
point since the investigation began. The differential runs along **five mechanism axes**
(provisional principle #20):

1. **world-knowledge depth** — the hosted model knows the locale; A1 must be handed it,
2. **cross-turn constraint tracking** — holding "don't leak, stay novel" across a conversation,
3. **goal-directed candidate selection** — picking the *most* distinctive detail on purpose,
4. **content/voice separation** — holding register while varying content,
5. **cross-turn anchoring** — staying consistent about the place across turns.

The load-bearing reading: **the A1 framework's entire role is to substitute structure for
reasoning** (#20). Each Part 1 architectural patch — constrained-RAG menu, two-stage opener,
lens-viability gate, purpose-framed prompts, the CLUE_VOICE/GUESS_OPENER split — is a
*structural imitation* of something the hosted model does natively from its own reasoning. The
hosted product loop (single-stage opener + a genuine multi-turn clue conversation) is
materially better than the on-device loop along all five axes. **For any locale-rich-clue
feature, B1 earns its cost — the Q4 breakpoint is real.**

**A failure mode B1 introduces that A1 doesn't have** (provisional #21): at hosted scale,
technical vocabulary that *embeds the place name as a modifier* becomes a new leak class —
`Jerusalem limestone`, `Venetian Gothic`, `Cairene minaret`. The on-device "don't name the
city or country" directive doesn't anticipate compound forms, because A1 isn't fluent enough
to produce them in the first place. Moving up a tier doesn't only dissolve failure modes; it
can introduce ones the lower tier was too limited to reach.

**The evidence gap.** This is **one anchor**. #20 and #21 are flagged provisional pending
cross-anchor corroboration (an extended Probe 5i, currently blocked on having no billing/API
key on the working machine). The *direction* is established and unlikely to reverse — hosted
clearly clears the bar; cross-anchor work would promote provisional→confirmed and map *which*
locales most need the hosted tier, not overturn the finding.

**Evidence grade: single-anchor (Probe 5i; #20/#21 provisional).**

---

## B2 — verified-private cloud (named, un-probed)

**The breakpoint.** B2 is the tier that didn't exist in the original two-way framing and
appeared mid-investigation (Apple PCC matured through WWDC 2026; Google PAIC announced Nov
2025). It is cloud inference into a **hardware-attested enclave** — encrypted in transit,
inputs discarded immediately, not introspectable by the provider, and (for Apple)
independently verifiable via published server binaries. Architecturally it **satisfies
user-data-locality** in the sense that matters: the data goes into a sealed enclave that
can't retain or train on it. It sits *above* B1 on privacy and *near* B1 on quality —
frontier-class capability without the terms-of-service concession.

**Why it matters to the map.** It changes the deliverable's shape from "on-device + when to
fall back to hosted" to "on-device + when verified-private-cloud earns its cost + when
standard cloud is the right answer." For a product that wants frontier quality *and* a
defensible privacy story, B2 is potentially the most attractive tier — high quality, low
install friction, user-data-local (with a qualifier).

**The two real-world frictions** (the reason it's not just "B1 but private"):

- **Availability is asymmetric.** Apple PCC is open to any third-party indie dev *today*, and
  free under 2M App Store downloads (Apple eats the infrastructure bill) — genuinely viable
  for an indie product. Google PAIC is currently **first-party Pixel features only**;
  third-party developer access is not yet stated. So B2 is, in mid-2026, effectively an
  **iOS-only tier** for a third-party app.
- **Verifiability is asymmetric.** Apple publishes PCC server binaries for audit ("verify");
  Google's TIE enclave verification posture is less publicly documented ("trust"). The
  verified-private-cloud guarantee is stronger on Apple's side.

**The evidence gap — total.** B2 has **zero measurement**. It emerged after the bench was
built and was never in scope. The honest map entry is exactly: *this tier exists, here is its
privacy posture, here is why it's attractive, we did not probe it, and here is the probe that
would* (Probe 1f — AFM 3 Cloud via the Foundation Models framework on iOS, free at Wend's
scale). Building it is an iOS-platform pivot, out of scope for closing this investigation but
the most interesting single follow-on for a productisation phase. Its availability asymmetry
is also one of the inputs to the iOS-primary platform question flagged in Part 3.

**Evidence grade: named, un-probed (Probe 1f open; iOS-gated).**

---

## Q5 — the hardware floor, and the GPU latency it now carries

The hardware floor is a cross-cutting constraint, not a tier: *below which device does any of
this stop being usable?* Two findings.

**The floor (four data points).** The **2026 off-the-shelf floor is Snapdragon 8 Gen 2+**
(principle #8). SD 845 is unusable; an Apple-Silicon emulator is viable for development; SD 8
Gen 3 is comfortably snappy. The floor is a *device-class* statement, medium confidence on
four data points.

**The latency (S19, measured — the one build the gap-audit flagged).** GPU vs CPU on a
CPH2581 (SD 8 Gen 3, Adreno 750), same 24-cell two-stage-opener workload, paired runs:

| Stage | GPU median | CPU median | GPU speedup |
|---|---|---|---|
| **Planner** (prefill-heavy — long menu in, ~10 words out) | 1.27 s | 10.53 s | **8.3×** |
| **Writer** (decode-heavy — ~214-word opener out) | 12.83 s | 28.19 s | **2.2×** |
| **Per-opener** (planner + writer) | **14.3 s** | **38.0 s** | **2.66×** |

The shape is textbook on-device LLM: **the GPU win concentrates in prefill (8.3×), not decode
(2.2×)**. Prefill is a parallel matmul over the whole prompt — the GPU's parallelism dominates;
decode is sequential and memory-bandwidth-bound — the GPU helps far less. A long constrained-
RAG menu (the C axis) makes the planner stage *very* prefill-heavy, which is why it is the
single biggest GPU beneficiary — a useful interaction: the data lever and the hardware lever
reinforce each other. Writer decode ≈ 22 tok/s GPU vs ≈ 10 tok/s CPU (words/sec proxy ×1.3 —
`BenchmarkInfo.lastDecodeTokensPerSecond` returns −1 in LiteRT-LM 0.12.0, so true tokens/sec
can't be read). Warm GPU model load ≈ 3.85 s.

**What it means for the floor.** On an SD 8 Gen 3, a full opener generates in ~14 s on GPU —
inside the tolerable-latency band, and well-suited to the generate-on-open "Pip is out
exploring…" UX where the wait is framed as a feature. CPU on the same device is ~38 s, which
is at the edge of acceptable. So the practical floor is not just a chip class but a chip class
*with a working GPU backend* — and the GPU path itself took until S14b to enable (the model
had to be staged to app-owned storage with an app-writable cache dir before the Adreno backend
could load; the GPU *sampler* still falls back to CPU because `libLiteRtTopKOpenClSampler.so`
isn't bundled in the 0.12.0 AAR — negligible, and the untried lever beyond it is speculative
decoding / MTP).

**Evidence grade: floor = four data points (medium); latency = single-device, single-session
(measured, the firmest part of Q5).**

---

## The map in one read

| Boundary | Cross it when… | Cost of crossing | Evidence |
|---|---|---|---|
| **— → A1** | you want offline + free per-call + broad reach, and a framework can carry reliability | ~2.4 GB install; mid quality; you build the Part 1 framework | **measured** |
| **A1 + C** | clue/detail quality is thin (it will be) | two cheap runtime fetches; no user data leaves | **measured** |
| **A1 refereeing** | the model must *judge* (win / closeness / yes-no), not just narrate — keep it in code unless the judgement is irreducibly open-ended reasoning | model as voice only; open-ended judgement → move to B1/B2 or design it out | **measured** at A1 (S41–S43); untested above |
| **A1 → A2** | install size or quality floor (incl. variety) is the binding product limit | narrow device reach (recent flagships) | **inferred** (Probe 10) |
| **A1 → B1** | you need genuine reasoning / world-knowledge / multi-turn, and can spend the privacy concession | prompt content leaves device; per-call cost; new compound-name leak class | **single-anchor** (Q4) |
| **B1 → B2** | you want B1-class quality *without* the privacy concession | iOS-effectively-only today; per-call infra (free under 2M downloads on Apple) | **named, un-probed** (Probe 1f) |
| **Q5 floor** | — | below SD 8 Gen 2, or without a working GPU backend, latency leaves the tolerable band | **measured** (latency) / four points (floor) |

**The single most important thing this map says:** the bottom tier is more capable than the
binary framing assumes, *because of the framework and the data axis, not the model* — A1 + C
clears the bar for a reliable locale-clue narrative feature today. You move up the model tiers
for **range and reasoning** — the variety floor, genuine multi-turn, and *refereeing anything
the framework can't reduce to a computation* — not for **reliability or facts** (the framework
and the data axis already supply those). The judgement axis restates the same rule from the
other side: **judgement is data, the model is the voice** — compute the verdict, let A1 phrase
it, and only move up when the judgement itself is irreducible reasoning. Which model tier a
*product* should actually ship — and the one experiment that would change the variety-floor
story — is Part 3.
