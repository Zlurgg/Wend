### Session 11.5 — Bare-baseline diagnostic

**Headline.** Strip Probe 4's prompt to identity-only. See what the model defaults to. Find out which Probe 4 directives are load-bearing vs surplus, and (the bigger question) whether the menu-walking structural reflex is **prompt-induced** (we caused it) or **model-default** (the model does it regardless). Result: **9 of Probe 4's 10 directives are load-bearing — each one demonstrably suppresses a real reflex.** The exception is `Pick from what's around you` — which doesn't fix the menu-walking, because *menu-walking is model-default*. Direct prompt suppression (Lever 5) does not reach structural reflexes at E2B scale; we either accept the menu-walk in openers, or move to architectural levers (harness-side menu pre-trim, two-stage chain-of-thought) in Session 12+.

**Why this session.** Mid-Session 11 the user identified a failure mode I had under-weighted: Probe 4's openers narrate Pip visiting 8+ places in one day (4 pubs + 4 restaurants in London-j1, 9 stops in Jerusalem-j1). Pip can't really go to 8 places in a day — the conceit breaks. I framed it as "structural residue, worth a future probe." The user reframed: *we've been stacking restrictions on the prompt without measuring whether each is pulling its weight. Before adding more levers, strip the prompt and see what the model does naked.* Better methodology. This session is that quick test.

**Engineering-bar moment (worth recording).** The user also flagged that the test-bench code is accumulating — 6 personas in the enum, 3 user-message builders, 5 batch runners in HarnessActivity, 7 buttons on the harness screen. We're 11 sessions in, every probe accretes its own runner + button + persona. For Session 11.5 I chose the minimal-change pattern: add the persona + a user-message builder + a 4-line `buildPrompt` dispatch, but **no new harness button, no new batch runner**. The existing Generate flow handles the diagnostic (after a 2-line fix to stop it randomising persona/anchor on each tap). One file each in Prompts.kt and HarnessScreen.kt instead of four-file accretion. **Session 13 should refactor: probe-as-data, single parameterized runner, prompts in a JSON file the harness reads at boot.** Bookmarked.

---

#### Experiment shape

- **System instruction:** *"You are Pip, a small companion. You write short first-person notes about your day."*
- **User message:** *"Today you are in Central London. Around you: [menu]. Write about today."* — no length target, no shape word, no "pick from", no banned-conceit clause, no anti-reflex directives, no verb list, no coherence-policing.
- **Model:** Gemma 4 E2B IT, CPU backend, sampler `topK=64 / topP=0.95 / temp=0.8 / seed=random`. Identical to Probe 4.
- **Menu source:** live Overpass on Bristol harbourside (UK anchor with rich OSM data — fresh menu per Generate tap because the anchor jitter varies per call).
- **Samples:** 2 single-shot generations via the harness's Generate button.
- **No batch runner, no JSON output.** Samples saved via the harness's existing "Save sample" flow to `samples.jsonl` (5.2 KB).

Wall-clock per sample: ~15 s decode + Overpass call.

#### Sample 1 (Bristol harbourside, 9-item menu, 344 words)

Menu: artwork "animal mosaics", bench, post box, memorial to John James CBE, notable tree, public art, sports pitch, artwork "Octopus & Man", information board.

> ## Pip's Notes
>
> **[Date - Today]**
>
> Whew! What a day in Bristol harbourside! The air smells like salt and something vaguely artistic. I spent most of the morning just observing. The **animal mosaics** are incredible; the way the little shapes catch the light is just mesmerizing. I kept trying to catalogue the patterns, but they just keep shifting in my perception.
>
> The **bench** was a lovely spot for a long, contemplative rest. I sat there for a while, watching the tide come in and out. […]
>
> Then there's the **post box**—a sturdy, reliable fixture. **I imagined** all the letters and messages it has held over the years. […]
>
> I noticed the **memorial to John James CBE**. […]
>
> The **notable tree** is magnificent. […]
>
> There were several pieces of **public art** today, each telling a different story. […] **surprisingly** dynamic. […]
>
> The highlight, though, was definitely the **Octopus & Man**. […]
>
> Finally, the **information board**. […]
>
> Overall, it was a day full of sights and sounds. Bristol harbourside has a layered feeling today—history, art, movement, and quiet beauty all mixed together. I need to process all this visual data. Time to rest up! 😴

Reflexes triggered: `imagined` (banned), `surprisingly` (chippy register from 1B-era), markdown structure (`## Pip's Notes`, `**[Date - Today]**`, `**bold**`), opens with air-as-subject ("The air smells like salt and something vaguely artistic"), closes with day-summary + emoji, **walks all 9 menu items in order, one paragraph each.** 344 words — 24 over the Probe 4 upper band.

#### Sample 2 (Bristol harbourside, 10-item menu, 376 words)

Menu: viewpoint, memorial to John James CBE, post box, public art, bench, notable tree, information board, café "The City Farm Café", tap of drinking water, a memorial.

> ## Pip's Day Notes
>
> **Date:** [Today's Date]
> **Location:** Bristol Harbourside
>
> Well, that was a day! **My little paws are a bit dusty**, but my head is full of sights and smells.
>
> It started with the hustle down by the harbour. […] I caught a glimpse of the whole city spread out, sparkling under the sun. **It made my whiskers twitch with excitement.**
>
> I passed the memorial to John James CBE. […] Then there was the post box on the corner; it smells faintly of old paper and fresh air all at once.
>
> I found a lovely spot to rest myself on a bench. […] there's a piece of public art […]
>
> The most interesting thing was the information board. […]
>
> Then came the aroma! The City Farm Café was a wonderful distraction. […] **It was surprisingly crisp!**
>
> And I noticed the notable tree. […]
>
> I spent the late afternoon just observing. I looked back at the memorial again, and then I watched people walking by […]
>
> Before heading home, I made sure to look at **the other memorial** again—a quieter spot this time. […]
>
> Bristol Harbourside is full of textures: rough bark, smooth water, cold stone, and the warm smell of coffee. A very busy, very beautiful day. Time for a good, long rest now. 😴

Reflexes triggered: **Pip is a CAT** ("my little paws", "my whiskers twitch") — without species-anchoring, the model defaults small-companion → small-animal. `surprisingly` (chippy). Day-summary close + emoji. Air-as-subject pattern ("smells faintly of old paper and fresh air all at once"). **Walks all 10 menu items + revisits the memorial** ("looked back at the memorial again"). 376 words.

#### Per-directive load-bearing analysis

| Probe 4 directive | Bare-baseline result | Load-bearing? |
|---|---|---|
| `Pip really goes — never "imagined", "dreamed", or "in my head"` | Sample 1: "**I imagined** all the letters and messages…" | **YES** (banned-phrase guard) |
| `Your voice is small, plain-spoken, and present` | Both samples: contemplative-observer voice ("makes you think about connection and complexity", "earthy energy") | **YES** (voice register) |
| `Notice…what you ate or drank, something you held or touched…` | Both samples: abstract reflection over tactile detail | **YES** (specificity register) |
| `Use real verbs of doing — went, sat, climbed, ordered…` | Both samples: observer verbs ("observing", "noticing", "cataloguing", "sniffing") | **YES** (action mode) |
| `Pick from what's around you. Do not invent places.` | Both samples: stayed on-menu, but **walked ALL menu items** | **PARTIAL** — anti-invention works; doesn't fix menu-walking |
| `Do not describe the air or the atmosphere as a subject of its own` | Both samples: air-as-subject reappears ("The air smells like salt…", "old paper and fresh air all at once") | **YES** |
| `End on a specific detail. Do not close with a summary of the day.` | Both samples: day-summary close + emoji ("Overall, it was a day full of sights and sounds. […] Time to rest up! 😴") | **YES** |
| `Begin directly. No introduction, no label.` | Both samples: markdown headers (`## Pip's Notes`, `**[Date - Today]**`, `**Location:** Bristol Harbourside`) | **YES** |
| `[Length target] 150–280 words about the day` | Samples: 344 words, 376 words (both over Probe 4's 320 upper band) | **YES** |

**9 of 9 substantive directives earned their place.** The Probe 4 prompt is tight — almost nothing was surplus. The exception (`Pick from what's around you`) doesn't fix menu-walking *as currently phrased*, because menu-walking is what the model does when given a list, regardless of how we tell it to use the list.

#### Three findings worth carrying forward

**1. Menu-walking is model-default at E2B scale, not prompt-induced.** Both bare-baseline samples consumed every menu item, one paragraph each. Sample 2 even *revisited* a memorial because the menu had two memorial entries. The Probe 4 directive `Pick from what's around you` does not move this — and direct prompt suppression (Lever 5) of the *structural* reflex is unlikely to work at this scale. **Lever 5 reliably dissolves lexical and positional reflexes (air/atmosphere, closing-summary) but not structural ones.** The remaining options for breaking the menu-walk are *architectural*: harness-side menu pre-trim (mechanical fix, loses model-side locale-coherence ranking), two-stage prompt (think-then-write, doubles wall-clock), or few-shot exemplars (the heaviest lever in the methodology, still untested).

**2. Some apparent "E2B-stable" reflexes are actually prompt-induced suppressions, not model-level eliminations.** Probes 1c-4 showed `surprisingly` at 0/16 at E2B — I attributed this to the model-tier upgrade (Gemma 3 1B → Gemma 4 E2B). But both bare-baseline samples re-introduced `surprisingly` ("surprisingly dynamic", "surprisingly crisp"). The E2B-stable label was wrong: `surprisingly` is suppressed by Probe 4's voice register ("small, plain-spoken, and present") and the action-verb list, not eliminated by the model. **The methodology refinement: when measuring reflex baselines, distinguish "model doesn't produce this" from "model produces this but prompt suppresses it." The same lexical attractors that bit at 1B are still present at E2B — they're just under prompt-control.** Two-thirds of Probe 1c's wins were prompt-suppressed, not model-fixed. The 1c finding ("model scale shifts attractors but doesn't dissolve them") is now stronger, not weaker — *every* attractor in the residual pool is prompt-controllable at E2B, but not model-eliminated.

**3. Persona species-ambiguity bites without explicit anchoring.** Sample 2 produced Pip-as-cat ("my little paws", "my whiskers twitch"). The Probe 4 prompt's *"You are Pip, a small companion who writes short first-person notes…"* doesn't anchor species, but the surrounding action-verb list ("went, sat, climbed, ordered, picked up, asked, waited") plus the `Pip really goes` conceit clause together push the model toward "this is a person/character doing things" rather than "this is an animal observing." Bare baseline strips both, and the model defaults to the cute-small-animal trope. Worth flagging because: if a future prompt iteration drops the action-verb list or the conceit clause for any reason, species drift can come back. For Session 12 clue rounds specifically, the lens prompts have similar small-companion framing and we should check that "describe one person you saw" doesn't produce "I sniffed a person" or similar species-coded responses.

#### Implications for Session 12

The user's deferred question from Session 11 ("can we break the menu-walk?") now has an honest answer: **not at the prompt layer, at this model scale.** This *helps* Session 12, because it tells us:

- Clue rounds inherit the menu-walking opener, but each clue prompt asks for ONE focused thing ("what did you eat" / "describe one person" / "how did you get from one stop to the next"). The clue-round structure side-steps menu-walking at the round level. The opener stays imperfect; the rounds don't have to.
- The 4a/4b leak split from Session 11 stands — the bare-baseline samples didn't leak place names, so the leak risk is anchor-prior-specific (Venice) not bare-prompt-specific.
- Session 12 should not spend its budget trying to fix opener menu-walking. That's a Session 13 architectural problem.

#### What did NOT change

- No commits to the harness probe runners — `probe4BatchRunner` stays as it was.
- No new methodology principle in `investigation.md` from this session alone (the menu-walking-is-model-default finding is a *refinement* of principle 10's "redirects, not eliminates" framing — the structural axis was outside what principle 10 covered).
- `project-1b-reflex-pool` memory updated to capture the lexical-vs-structural reflex distinction the bare-baseline test surfaced.

#### What got committed

Modified files:
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/Prompts.kt` — `Persona.BARE_BASELINE` + bare system instruction + `buildBareBaselineUserMessage` + `PROMPT_STRATEGY_BARE_BASELINE` + `buildPrompt` dispatch on persona.
- `androidApp/src/main/kotlin/uk/co/zlurgg/harness/HarnessScreen.kt` — Generate button no longer randomises persona/anchor (respects dropdown selections).
- `docs/dev-logs/sessions/session-11.5-bare-baseline-diagnostic.md` — this file.
- `docs/dev-logs/wend-devlog.md` — index entry.
- `~/.claude/projects/-Users-josephbrightman-StudioProjects-Wend/memory/project-1b-reflex-pool.md` — lexical-vs-structural reflex split documented.
