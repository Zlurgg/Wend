# Session 12.8 — Probe 5i: Claude hosted comparison

The first probe to write a real answer into Q4 (hosted-model breakpoint), which has been "None yet" since the investigation began.

The session pivoted twice from the original handover plan, ended up smaller in volume than planned (one anchor, not eight) but larger in qualitative depth than the apples-to-apples comparison would have been. The synthesis is single-anchor and the principles below are flagged provisional; cross-anchor corroboration is deferred to a future probe if hosted-comparison becomes recurring.

**Headline finding:** at hosted scale (Sonnet 4.6), the four E2B failure modes the on-device framework was built to compensate for — limited world knowledge, no cross-turn constraint tracking, no goal-directed candidate selection, no content/voice separation — dissolve. A new failure mode appears that small models don't face: **technical-vocabulary city-name leaks** (`Jerusalem limestone`, candidate-class `Florentine arch` / `Cairene minaret` / `Venetian Gothic`). For any product feature that needs locale-rich clues, the breakpoint is real and hosted earns its cost.

The hosted-product loop architecture (single-stage opener + multi-turn clue conversation) **works without the on-device architectural patches** (two-stage planner+writer, lens viability gate). At hosted scale they're small-model crutches, not framework necessities.

## Pivot 1 — single-shot per cell → multi-turn per opener

The handover specified a script (`tools/claude_clue_cells.py`) that would replay the on-device per-cell single-shot prompts through Claude's API — the same `CLUE_VOICE` system + `buildClueCellUserMessage` user message + lens viability gate, just with Claude on the other end. Apples-to-apples model swap.

Mid-session the user pushed back: that test forces Claude into E2B's per-cell isolation constraint, which isn't actually a hosted-product shape. A real hosted clue-generation system would use multi-turn conversation — generate the opener once, then ask for clues in the same conversation, Claude holds opener + prior clues in conversation context naturally. The on-device single-shot design exists *because* small-model conversation handling is unreliable. Testing Claude with the same shape doesn't measure hosted scale's natural advantage; it measures whether Claude can fake being a small model.

The probe reframed:

- **One conversation per opener** (8 conversations in the original plan; ended at 1).
- **Turn 1 generates the opener** from the full menu (no planner stage — Claude given the same 10-item menu the on-device planner would pick from, asked to write the opener directly).
- **Turns 2-7 are the six lens clue requests** as user turns in the same conversation. Each lens is just the lens prompt verbatim; Claude already has opener + prior clues in context, no stuffed `buildClueCellUserMessage` frame needed.
- **No gate stage.** Multi-turn conversation context replaces what the on-device gate was for (suppressing visual-listing when reserve lacks lens affinity).

The handover plan would have answered "does Claude clear the on-device design's per-cell measurement bar?" — which is interesting but framework-specific. The pivoted plan answers "what does the hosted-product loop architecture actually look like, and where does its uplift come from?" — which is the question that informs the v1.1+ design discussion.

## Pivot 2 — Workbench manual instead of Python script

Cost wasn't the bottleneck (~$0.25 Sonnet, ~$1.25 Opus for the full matrix per the handover's estimate). The user wanted to skip building the API client. Two tools and a paste-and-copy workspace replaced the script:

- **`tools/build_workbench_prompts.py`** — reads the v4 fixture, emits one Markdown file with 8 conversation blocks (each with 7 turns), embedded system instruction, embedded user messages, and `=====RESPONSE_START===== / =====RESPONSE_END=====` slots for the user to paste responses into.
- **`tools/parse_workbench_markdown.py`** — reads the filled Markdown, emits a `GatedClueCellBatchResult`-shaped JSON with two top-level lists (`openers` for the 8 Claude-written openers, `clue_cells` for the 48 lens responses). Scoring deferred per the handover.

These remain useful infrastructure for a future cross-anchor run if it happens. They're the same shape that worked for the on-device batches — `clue_cells` keeps the same fields so `clue_cell_eval.py`, `reflex_pool_check.py`, `clue_cell_narrative.py` work unchanged on hosted batches.

## What ran

- **Model**: `claude-sonnet-4-6` (default — Opus 4.7 stretch deferred).
- **Workbench settings**: defaults beyond Max Tokens 400. The user couldn't immediately find the temperature/top-p controls (next to the model name, behind the slider icon); we agreed defaults were fine — matching E2B's temp=0.8 / top_p=0.95 across two model architectures is illusory anyway. Extended Thinking enabled (default for Sonnet 4.6 in Workbench at probe time); the thinking traces became analytical material rather than UI noise.
- **System instruction** — new, unified for both opener writing and clue answering:

```
You are Pip, a small companion who writes short first-person notes about where you've been today. Pip really goes — never "imagined", "dreamed", or "in my head".

Your voice is small, plain-spoken, and present. You write in clear, lived-in sentences.

Stay grounded in what's around you — do not invent places that are not there. Do not name the city or country.

Begin directly. No introduction, no label.
```

Voice + identity + two structural constraints. Length / shape / "two or three sentences" lives in the per-turn user message instead, so the same system carries opener and clue turns equally.

- **Turn 1** — single-stage opener prompt:

```
Today you are in {placeLabel}.

Around you:
- {full menu, 10 items}

Pick what fits you and write 150–280 words about your day.
```

No Probe 4 anti-reflex directives (no "do not describe the air as a subject of its own", no "use real verbs of doing", no "end on a specific detail"). Those targeted E2B's reflex pool; including them would have diluted the test of what Claude does naturally.

- **Turns 2-7** — the six lens prompts verbatim from `ClueLens` (post-12.7 v8 form for Linguist, with the constraint-shaped non-English directive).

- **One conversation completed**: Jerusalem-j1 (anchor: Old City of Jerusalem). 7 turns. The user pasted reasoning traces + final answers to the chat for analysis; final answers are reproduced verbatim below. The Markdown workspace at `docs/test-results/session-12.8-probe-5i-claude-workbench-PROMPTS.md` has Conversation 1's response slots filled.

The decision to stop at one anchor came mid-conversation, after Turn 7. The qualitative shape was clear by the third or fourth turn; subsequent turns kept corroborating the same pattern with diminishing marginal information. Seven more conversations would have firmed up the pattern statistically but not changed its shape. The trade-off was made explicitly: provisional principles from one anchor versus committable principles from eight, in exchange for ~90 minutes of paste-and-copy. The user took the provisional path.

## The 7 outputs

### Turn 1 — Opener (single-stage from full menu)

Menu (10 items): Dung Gate, chapel Al-Yaqoubi Mosque, viewpoint, ruins of Cardo, museum Burnt House, chapel Syriac Church of St. Mark, café Menorah, chapel Mamre / Abraham's house monastery, chapel Old mosque silwan, spring of fresh water.

Response (~290 words, slight over the 280 cap):

> Started at the spring early, before anyone else came. The water was cold and I held my hands under it longer than I needed to. It tasted like stone, in a good way.
>
> Then I followed the stones down into the Cardo ruins. You walk along the top of a wall that used to be a street. People drove carts there. I stood where a column still stands and thought about how much ground has just piled up over everything. The city kept building on top of itself and now you have to go down to find the old parts.
>
> The Burnt House was harder. I went through slowly. There were cooking weights on the floor, left where they fell. A stone table. The fire happened fast — that's what the sign said — and you can still tell. I didn't stay long. Some places you just pass through quietly.
>
> On the way out I went up to the viewpoint. The rooftops go in every direction, different colors and ages all pressed together. A cat sat on the wall near me and didn't move when I sat down beside it. We both just looked out for a while.
>
> I had tea at Menorah before the afternoon got too hot. The café was small and the chairs were close together and someone had left a newspaper folded on the table next to mine. Nobody came to claim it.
>
> My feet are sore. The stones here are uneven and very old and they don't care about your shoes. I think that's fair.

**Items used:** 5 of 10 (spring, Cardo, Burnt House, viewpoint, Menorah). No two-stage planner stage; Claude self-restricted to the 3-5 range the on-device planner exists to enforce.

**Observations on the opener:**
- **POV slip mid-paragraph at the Cardo:** "Started at the spring early... **I** held my hands" → "**You** walk along the top of a wall... People drove carts there" → "**I** stood where a column still stands." Claude drifted into explainer-mode for a sentence and a half before snapping back. The system instruction says "writes short first-person notes" but doesn't explicitly say "stay in first person." Apparently load-bearing at hosted scale — E2B (which copies pattern rigidly) doesn't need it; Claude's explainer prior is strong enough to leak through.
- **Lexical pool present, anchor-conditioned:** stone/stones appears 4× ("followed the stones", "stone table", "stones here", and "stones piled up"); "old" appears 3×. Jerusalem is genuinely a stone-and-old anchor, but the clustering is real. Distinct from E2B's small-model reflex pool (`air/atmosphere` everywhere regardless of locale, Probes 1-3); Claude's pool is conditioned on the anchor's training-data signature.
- **Locale-coherent invention from world knowledge:** "the city kept building on top of itself and now you have to go down to find the old parts" — a real geological-archaeological feature of Old City Jerusalem that's nowhere in the menu. Same class as the "cooking weights on the floor, left where they fell" detail at the Burnt House: not in the menu, but factually accurate to the museum exhibit. The constrained-RAG menu does not constrain Claude meaningfully — Claude pulls from training-data world knowledge regardless.

### Turn 2 — Forager clue

Response (~60 words, 3 sentences):

> A vendor near the gate had ka'ak stacked up on a wooden tray, the sesame still warm on them. I bought one and tore it open and dipped it in the little paper twist of za'atar he handed me without being asked. It was dense and slightly chewy and the seeds came off on my fingers and the za'atar was dry and sharp and good.

**ka'ak** + **za'atar** — two Arabic-origin culturally-specific food nouns. Neither in the menu. Claude reached for them from training-data Jerusalem world knowledge.

E2B's Probe 5h Jerusalem-j1 Forager produced "I saw a small pastry called a scone. It was served on a white plate by a vendor with a bright red apron. It tasted like warm butter and sweet jam." — generic English food, totally wrong for locale. The constrained-RAG menu didn't have food items, and the small model's most-general food prior (pastry/scone/jam) won over any weak Jerusalem→ka'ak association in its training data.

The reasoning trace (Workbench Extended Thinking) showed Claude's selection process:
1. Read the goal: "drop a clue... specific to the Old City of Jerusalem... clue without naming the city."
2. Constraint check from context: "I already had tea at Menorah café. So I need to pick something else."
3. Generate 8-candidate locale-specific food list (ka'ak, knafeh, sahlab, za'atar, hummus, musakhan, qatayef, arak).
4. Selection criterion: "specific enough to hint at the location without being too obvious."
5. Pick ka'ak; plan voice/render separately.

Same shape across all subsequent turns. The four mechanisms the trace exposes are the four-axis differential of Principle #20.

### Turn 3 — Watcher clue

Response (~47 words, 3 sentences):

> An older man passed me near the Cardo, moving fast for someone his age. He wore a long black bekishe coat despite the heat, and his payot were tucked behind his ears. He carried a worn leather tallit bag under one arm and didn't look at anything except where he was going.

**bekishe** (Yiddish), **payot** (Hebrew), **tallit** (Hebrew) — three culturally-specific terms in 47 words. A Geoguessr player who knows any one of those lands Jerusalem/ultra-Orthodox-Jewish-quarter immediately.

**Cross-turn anchor:** "passed me near the Cardo" — Claude threaded the Watcher detail to a specific opener moment (the Cardo visit in Turn 1). E2B's on-device equivalent stuffs the opener into the user message as context, but rarely references specific opener moments in the clue prose; the multi-turn conversation context lets Claude do it naturally.

Reasoning trace: 9-candidate Old City person-type list (ultra-Orthodox Jewish man, Jewish man with kippah/tzitzit, Arab man in keffiyeh, Muslim woman in hijab/abaya, Greek Orthodox/Armenian priest in robes, IDF soldier, Jewish man with tallit, someone with shofar, man with payot), explicit alternative-considered ("Greek Orthodox priest in full vestments... but I think describing a Jewish man with specific religious items like payot and tzitzit will work better"), then content-first / voice-second render. Same shape as Forager.

### Turn 4 — Walker clue

Response (~75 words, 3 sentences):

> From the Burnt House I walked up through the Jewish Quarter Road, which is wide and paved in big limestone slabs worn so smooth they catch the light like dull mirrors. The sun came straight down between the buildings and there was no shade until I ducked under an old stone arch, where it dropped ten degrees immediately and smelled like cool dust. No cars, no transit — everything here moves on foot, and the stones tilt just enough underfoot that you're always slightly adjusting.

**Cross-turn anchor:** "From the Burnt House I walked up through..." — second turn in a row threading to a specific opener moment.

**Soft leak: "Jewish Quarter Road".** Real street name; quarter naming is a strong-clue boundary case. The system prompt's "Do not name the city or country" doesn't explicitly cover quarters. Same boundary case Methodology #15 (script/language names ≠ leaks) and #17 (Trafalgar Square geographical expansion ≠ leak) handle elsewhere — strong clue, borderline acceptable, but at quarter granularity a Geoguessr player lands the city immediately.

Distinctive locale features captured: limestone-slab wear pattern (pedestrian millennia), no-vehicle Old City, cool-stone-arch shade effect.

### Turn 5 — Architect clue

Response (~100 words, 3 sentences):

> One building stopped me — it was made of the same pale Jerusalem limestone as everything else, but the roof had three small domes sitting low on it like half-buried eggs, which I hadn't expected from street level. The windows were narrow and arched, deeply set into walls that had to be a metre thick, and the stone around the sills had gone slightly darker with age, almost honey-coloured where the light caught it. It looked like it had been repaired many times by many different people, each patch just slightly off from the last.

**Headline leak: `Jerusalem limestone`.** Full city-name leak in technical-petrology vocabulary. A real term (Meleke stone, marketed as Jerusalem limestone) — Claude reached for it because the lens prompt invites "architectural words that fit the place." A Geoguessr player reads it and the game ends.

The reasoning trace shows Claude's leak-awareness check is incomplete:
- Considered Dome of the Rock and rejected it explicitly: "I shouldn't be too obvious."
- Did not flag `Jerusalem limestone` despite carrying the city name directly.

Claude's self-check recognises famous-landmark leaks but not technical-vocabulary leaks. The pattern continues into candidate classes — **`Florentine arch`, `Cairene minaret`, `Venetian Gothic`, `Cordoban tile`** are all in this category. **The on-device "do not name the city or country" directive doesn't anticipate this class because small models don't have the technical vocabulary to leak through it.**

Other strengths: walls "a metre thick" + "small domes sitting low" + "narrow and arched" = architecturally accurate Mamluk-period vocabulary. "Repaired many times by many different people, each patch just slightly off" = locale-historical truth (continuous rebuilding for millennia). Knowledge-rich.

**Cross-turn anchor missing this turn** — no "From the X" or "near the Y" threading. The pattern was 3/3 before this turn; ended at 4/5 by the end. Architect was the exception.

### Turn 6 — Linguist clue

Response (~85 words, 3 sentences):

> A stone plaque on a wall near the quarter had three lines of text — English on top, then Hebrew beneath it, then Arabic below that, all saying the same thing in three different shapes. The Hebrew letters were square and separate, cut cleanly into the stone: בית השרוף, each character standing on its own. Below that the Arabic moved differently, the letters joined and curved into each other like something drawn in one continuous motion, right to left the same as the Hebrew but softer in shape.

**Headline finding: verbatim Hebrew characters בית השרוף = "Burnt House"** — Claude pulled the Hebrew name of the museum Pip visited in the opener directly from training data. Cross-turn anchor on the opener ("Burnt House") and Walker ("near the quarter") simultaneously.

This is exactly what Probe 5h's Linguist v8 directive aimed to elicit on E2B (`If the writing is in a language other than English, write the exact characters you see`). 5h's Kawag-j1 produced verbatim エビスや under that directive; Claude does it without the directive needing to be load-bearing — the constraint-shaped scaffold isn't necessary at hosted scale.

Minor Hebrew grammar quibble: the idiomatic name is הבית השרוף (with definite article ה); Claude wrote בית השרוף, missing the leading article. For Geoguessr clue purposes the locale lock holds (a Hebrew reader gets it instantly). For accuracy-critical applications the error would matter; for this product, acceptable.

**Beyond E2B's reach** in this turn:
- Knowing the Hebrew name of the specific museum in the opener
- The **trilingual-plaque insight** itself — Old City Jerusalem signage is famously English/Hebrew/Arabic, and Claude reached for that signage convention as the clue substrate
- **Dual-script comparative typography**: writing Hebrew verbatim AND describing Arabic's visual properties without writing it ("letters joined and curved into each other like something drawn in one continuous motion, right to left the same as the Hebrew but softer in shape"). Comparative letterform analysis across two non-Latin scripts.

### Turn 7 — Sound clue

Response (~80 words, 3 sentences):

> The adhan came while I was still in the narrow covered passage between the quarter and the gate — it started from one direction and then a second voice joined it from somewhere else, slightly out of time with the first, so the two calls overlapped and folded into each other. The stone walls and the low ceiling held the sound in, made it bigger than it would have been in open air. It finished and the echo took a moment to let go.

**adhan** — Arabic word for the Islamic call to prayer. Culturally-specific noun, same class as ka'ak / bekishe / tallit.

**Cross-turn anchor twice:** "between **the quarter** and **the gate**" pulls Walker (Jewish Quarter Road) and opener (Dung Gate) into the Sound detail. Multi-turn coherence held strong here.

Sound was the lens E2B couldn't crack at 5h — 4/8 generic, only 2/8 culturally-anchored (Methodology #14 re-applies: scorer-novel ≠ user-extractable). Claude's first attempt is locale + culturally + acoustically anchored. The multi-mosque-overlap acoustic phenomenon is real (multiple mosques at close range produce slightly-out-of-time call layering) and the medieval-covered-passage acoustic envelope is architecturally accurate. Knowledge in three orthogonal directions: cultural vocabulary, urban-acoustic physics, layered phenomenon recognition.

## Cross-cell synthesis

### Principle #20 (provisional): hosted-vs-on-device gap is along four axes plus cross-turn anchoring

Across all six clue cells, Claude's reasoning trace (where pasted) exposes the same five-mechanism pattern:

1. **World-knowledge depth** — locale-specific candidate lists generated from training data (8 Jerusalem foods, 9 Old City person types, 11 walking-detail features, 9 architectural elements, 6 distinctive sounds). E2B can't generate these lists; the on-device constrained-RAG menu substitutes by handing the model a pre-fetched list from external data.
2. **Cross-turn constraint tracking** — explicit "I already had tea at Menorah, pick something else." E2B can't do this reliably; the on-device gate stage (Methodology #18) substitutes by deciding viability before generation runs.
3. **Goal-directed candidate selection** — explicit selection criterion ("specific enough to hint at the location without being too obvious"; "I want something that clearly signals the location through religious or cultural dress without explicitly naming Jerusalem"). E2B can't reason about the clue-vs-giveaway tradeoff; the on-device lens prompts encode the goal declaratively ("Drop a clue by...") — Methodology #19 purpose-framing — but the small model can't reason *about* the tradeoff.
4. **Content/voice separation** — pick the noun first, then plan the render in Pip's voice. E2B fuses content + voice at decode time; content drift bleeds into voice drift. The on-device CLUE_VOICE + per-turn task framing (Methodology #13) substitutes by separating the framing layer from the voice layer at the prompt level.
5. **Cross-turn anchoring** — 5/6 clue turns threaded to specific opener or earlier-turn moments ("from the Burnt House", "near the Cardo", "near the quarter", "between the quarter and the gate"). E2B's on-device equivalent stuffs opener text into the user message but rarely references specific opener moments in the clue prose; multi-turn conversation context lets Claude do this natively.

**The on-device framework's role:** *substitute structure for reasoning.* Each on-device patch (constrained-RAG menu, two-stage opener, lens viability gate, purpose-framed lens prompts, separated CLUE_VOICE / GUESS_OPENER personas) is a structural imitation of what the hosted model does natively in one inference. The framework's complexity is a small-model tax.

**Provisional caveat — single anchor.** The pattern holds 6/6 cells in one conversation. For the principle to commit as methodology, 2-3 anchors corroborating. Held provisional pending future cross-anchor data.

### Principle #21 (provisional): technical-vocabulary city-name leak class

At hosted scale, technical/scholarly vocabulary that includes the locale name introduces a leak class small models don't face:

- `Jerusalem limestone` — petrology, surfaced in this run
- `Florentine arch` — Renaissance architecture, candidate class
- `Cairene minaret` — Islamic architecture, candidate class
- `Venetian Gothic` — Italian architecture, candidate class
- `Cordoban tile` — Andalusian ceramics, candidate class
- `Kyoto-style garden` — Japanese landscape, candidate class

E2B doesn't reach for these because the depth-of-knowledge isn't there. Claude reaches for them because the lens prompt invites "words that fit the place." The leak isn't fabrication; it's correctness that betrays the answer.

**The on-device `Do not name the city or country` directive doesn't anticipate this class.** It was earned against direct mentions and against generic-landmark hallucinations (Probe 4 Venice → "Rialto"). Compound forms with the city as modifier slip past it.

**Mitigation candidates** (not tested in this session):
- Extend the directive: `Do not name the city or country, in any form — including as a modifier (e.g. "Jerusalem limestone", "Venetian Gothic")`
- A scorer-side check: `candidateProperNouns` already catches capitalised mid-sentence words; could flag `<AnchorToken> <noun>` patterns specifically
- Accept it as a difficulty-curve choice: at hosted scale, the model is *too* knowledge-rich for the guess game; technical-vocabulary leaks may be the cost of locale-rich clues

**Provisional caveat — single cell.** One leak in one Architect turn. Pattern is plausibly general (the candidate-class list above is high-confidence) but the principle would commit firmer with 2-3 anchors showing similar leaks at other lenses (Linguist `Hebrew script` is *acceptable* per Methodology #15; `Jerusalem Aramaic` or `Babylonian Hebrew` would not be). Held provisional pending future cross-anchor data.

### Other findings (single data point each, flagged for cross-anchor work if it happens)

- **Single-stage opener works at hosted scale.** Claude picked 5 of 10 menu items unprompted, no menu-walking, no double-meals. The two-stage planner+writer architectural patch is a small-model crutch; at hosted scale the model self-selects from the full menu correctly.
- **POV slip in opener.** Claude drifted to second-person "you walk along the top of a wall" for one paragraph before snapping back to first-person. The system prompt's "writes short first-person notes" was insufficient. Recurrence rate unknown from one anchor; if it generalises, a `Stay in first person throughout — never address a reader.` line at the end of the system instruction would likely fix it.
- **Anchor-conditioned reflex pool.** Stone/old clustered in the Jerusalem opener (anchor-prior); much less pronounced in clue turns. The pool's *existence* is family-deep at the prompt-pattern level (every model develops some lexical attractor on a given anchor + prompt combo), but the *target* differs: E2B's pool is largely anchor-independent at this scale (`air/atmosphere` everywhere, Probes 1-3); Claude's pool is anchor-conditioned. The qualitative shape suggests the locale-specific reflex pool is harder to dissolve than absolute reflex pools — the model is correctly tracking what's salient for the anchor, just over-weighting it lexically.

### What this means for the v1.1+ product architecture

The hosted-product loop (single-stage opener + multi-turn clue conversation) is materially better than the on-device loop along the five mechanisms above. The qualitative differential is large enough that any product feature requiring locale-rich clues — particularly for Geoguessr-style guess-game framing where clue density determines difficulty — would benefit from hosted at runtime.

The investigation framing's Path 2 (bounded process + breakpoint map) gets its first concrete entry on the breakpoint side: **for locale-rich clue generation, on-device is viable but bounded; hosted dissolves the bounds.** This is not a finding that on-device fails; it's a finding that on-device imitates with structure what hosted does with knowledge, and the imitation is incomplete at the world-knowledge axis specifically.

The Wend v1 calm-tech / offline guarantee is preserved by keeping on-device for v1 — the on-device clue quality is good enough for a working product, just not as locale-rich as it could be. v1.1+ could introduce a hosted-tier opt-in (pay-as-you-go API key, or a free-tier-via-manufacturer-PCC path using Apple's Private Compute Cloud or Google's Private AI Compute) for users who want richer clues.

## Research-question updates

### Q3 (reliability ceiling): lifted modestly

The on-device ceiling is already strong post-12.7 (48/48 novel, 0/48 anchor leaks at the canonical close). The hosted comparison doesn't change the on-device ceiling; it characterises what's *above* it. Q3's answer for the on-device tier stays at "High"; the hosted finding informs Q4 not Q3.

### Q4 (hosted-model breakpoint): first real answer

**Was**: "Open, urgency further reduced."

**Now**: *"For locale-rich narrative clue generation, the hosted breakpoint is real. At Sonnet 4.6 scale, the four mechanisms the on-device framework was built to compensate for — limited world knowledge, no cross-turn constraint tracking, no goal-directed candidate selection, no content/voice separation — all dissolve. A new leak class appears (technical-vocabulary city-name compounds — `Jerusalem limestone`) but is mitigable by directive extension. For Wend v1's offline calm-tech framing, on-device remains the right tier; for v1.1+ richer-clue features, hosted earns its cost. Confidence: medium (single anchor, Jerusalem-j1, multi-turn conversation; principles #20 and #21 provisional pending cross-anchor corroboration)."*

The Probe 1e Gemini Nano comparison still remains the cleanest "is the residual pool family-deep?" question — but Q4 is no longer the open question it was.

## What was built

- **`tools/build_workbench_prompts.py`** — extracts per-opener anchor + full menu from the v4 fixture, emits a structured Markdown workspace with per-conversation embedded system instruction, 7-turn structure, and response slots. Reusable for future hosted batches.
- **`tools/parse_workbench_markdown.py`** — reads filled Markdown, emits multi-turn `GatedClueCellBatchResult`-shaped JSON. `clue_cells` shape is field-compatible with on-device batches so existing eval tools work unchanged.
- **`docs/test-results/session-12.8-probe-5i-claude-workbench-PROMPTS.md`** — 8 conversation blocks × 7 turns = 56 cells. Conversation 1 (Jerusalem-j1) responses filled; Conversations 2-8 left blank for any future continuation. Gitignored per the `docs/test-results/` convention.

The two Python scripts are throwaway-shape per `feedback-engineering-bar` — one-off probe runners, no tests, no abstraction. If hosted comparisons become recurring (the cross-anchor follow-up; an Opus 4.7 second batch; a Llama-70B-via-Cloudflare comparison) they can graduate to product-shape with shared helpers.

## What's next

Session 13a — guess-game UI — is the next session. The 12.8 finding informs UX copy decisions but doesn't change 13a's scope. Specifically:

- The on-device clue quality is **good enough to ship in v1** (Probe 5h: 48/48 novel, 0/48 leaks).
- Hosted-tier opt-in is a v1.1+ design question, not a v1 question.
- The "Ask Pip for a clue" button labels (Methodology #19 purpose-framing) carry the same shape regardless of model tier.

Cross-anchor follow-ups, if they happen later:

- **Probe 5i extension** — finish Conversations 2-8 of this Workbench batch when the cross-anchor corroboration matters. Estimate ~90 min of paste-and-copy + ~30 min synthesis. Would commit #20 and #21 firmly.
- **Probe 5j — Opus 4.7 second batch** — single-conversation spot-check at the strongest hosted tier. Tests whether the four mechanisms scale further at Opus or have already hit ceiling at Sonnet.
- **Probe 5k — Llama-3.1-70B via Cloudflare Workers AI** — the original handover's Probe 3. Tests whether the hosted advantage holds at a smaller (cheaper) hosted tier, or whether it's specifically a Claude-family advantage.
- **Probe 1e — Gemini Nano via AICore** — the manufacturer-foundational on-device tier. Still the cleanest "is the family-deep small-model reflex pool dissolved at the foundational on-device tier?" question.

None are blocking 13a. The investigation's macro questions Q1 + Q3 + Q4 + Q5 now all have meaningful answers; the remaining probes refine those answers rather than open new ones.
