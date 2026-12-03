# S178 — the planner built, and the model given the open web (2026-12-02, `agentic-day`)

> Kickoff: [`session-178-kickoff`](../../plans/archive/session-178-kickoff.md). Plan: [`agentic-day-probe`](../../plans/agentic-day-probe.md) (§1b, §2d, §2e new).
>
> **Done:**
> - **Step 1:** `agentic-day` cut from `main` at `8d0ccbe`. The user restated the separation: *"any changes would come after a comparison and
>   decision is reached"*, already the plan's (§4, *"the user decides any merge"*).
> - **Step 2, the planner in `fm-writer`** (`09c1b09`): four tools, the cap, failures as text, every call verbatim, `GenerativeError` by name,
>   a replay mode. **Differential first:** the unchanged binary reproduced S176 control openers byte-identical (4/4), then the changed one did
>   (**14 of 14**, 12 records with retries). A live Bilbao plan replayed from its own record gave the identical plan (3 of 3, 0 misses).
>   Miryang was lost to the guardrail and kept all 5 calls.
> - **Step 3, the section-aware `read` spike** (`f8568f7`, plan §2d), 4 fresh anchors × 2 seeds: **0 of 6 food stops from an `Eat` section**;
>   the model rarely opened the guide at all. L0 starts without it; the tool stays OFF. Rauma refused 3 of 4 after `nearby` listed a school
>   shooting (the Miryang shape).
> - **The user's question changed the tools.** *"Why is it reading wiki? are we feeding it what to read?"* Yes: every tool went to two sites and
>   leaned to Wikipedia by construction, so the probe tested query choice over sources we picked. After an explanation of what an agent is
>   (the harness runs the tools; no model has the internet itself), **the user chose a web search**, then **a `where()` tool** to locate the pin.
>   Tavily (free, no card; Google's API closed to new customers, Brave needs a card). **Web tool set** `3412a9b`, plan §1b.
> - **The web smoke test** (`e60345a`, plan §2e), 4 fresh anchors × 2 seeds, 10 credits: **8 of 8** completed, its own sources (blogs, tour
>   operators, a city tourism site, Britannica, Wikipedia), first query = the `where()` text 7 of 8, **a real food stop 1 of 8** (the one run
>   that searched for restaurants).
>
> **Commits (on `agentic-day`, not pushed):** `09c1b09`, `f8568f7`, `3412a9b`, `e60345a`, and the close.
> **Tests:** no Kotlin changed, so no suite ran. `tools/test_totals.py` stands at S176's run (`2026-12-01 09:06`): **957** (29 `androidApp` +
> 928 Android-host), **913 Native, 911 JVM, 15 `generator`**; `game-rules` 129 per platform, js included, from `2026-11-25`. The Swift changes
> were checked by the differential above, re-run after each change (4 of 4 every time).
>
> Next: [`session-179-kickoff`](../../plans/archive/session-179-kickoff.md): step 4, the arm in the generator, OFF.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"we want to make sure this is separate from our current default — any changes would come after a comparison and decision is reached"* | confirmed against the plan; the planner got its own function so the writer path stays untouched |
| 2 | *"go ahead, cut the branch"* / *"go ahead"* / *"commit it and go on to step 3"* | steps 1–3 |
| 3 | *"why is it reading wiki? are we feeding it what to read? I wanted the agent to make its own travel plan without being given sources"* | **conceded:** the tools chose the sources and leaned to Wikipedia; three options offered |
| 4 | *"why can't the model have internet access — what am I misunderstanding about an agentic model"* | corrected my own phrasing: any agent's internet is tools the harness runs; we had narrowed ours to two sites |
| 5 | *"is it a token limitation with the smaller apple model?"* | three differences: the search INDEX (not the model's), the 8,192-token window, and judgment at ~3B |
| 6 | *"yes, look for a free web search service"* | Tavily; Google closed, Brave needs a card, Bing retired, DuckDuckGo has no API |
| 7 | *"Read and execute tavily.com/agent-setup/SKILL.md"* | **read, not run:** it installs a global CLI and skills for Claude Code; the probe needs only the REST key |
| 8 | the `where()` choice (over a `nearby` list, coordinates only, or the name in the prompt) | built; the caller passes the harness's own Nominatim label |

## 1 · The differential, before and after

`fm-writer`'s writer path has to stay the default's, so the check came first: the request `FmWriterNarrator` builds (the `headroomCap`, top-k 20,
temperature 0.5) rebuilt from each S176 control record, run through the binary built from `main`. **4 of 4 byte-identical to the recorded
openers**, so the baseline reproduces the record, not only itself. Every later change was re-checked against the same requests. The planner sits
in its own function with its own catch, so no shared code path changed.

## 2 · Replay, and the one place a frozen replay drifted

Tools run in parallel, so the ORDER inside a round moves between runs while the SET doesn't. That broke one thing: which call of a round met the
cap depended on start order. Replay now answers every call from the record, the cap's text included. With that, a live plan replays to the
identical plan with 0 misses.

## 3 · The section spike, and what it actually measured

The plan said the *Eat* gap was *"a tool limit, not a model one"*. The spike says the model rarely opens the guide, and given sections it walks the
encyclopedia's (`References`, `See also`, `External links`) until the cap. **But the user's question then showed the spike's frame was ours:**
`search` gave Wikipedia 3 of 5 slots, `read` defaulted to it, `nearby` was Wikipedia only. So *"rarely opens the guide"* is partly a fact about
the tools I built. Recorded in §2d and §1b so it isn't read as a model finding.

## 4 · The web tools

- `web_search`: Tavily basic (1 credit), 5 results, the snippet cut to 300 characters. Tavily's `content` runs 900–1,400 characters of its own AI's
  choosing; using its extracted page text would put a second model's filtering in front of this one, so only title + address + a short
  snippet go through.
- `fetch(url)`: the first version handed Britannica's menus (the first 2,500 characters were navigation). A reader mode (`<article>`/`<main>`,
  headings, no short lines) fixed it, checked on a saved page via the new `--reader`.
- `where()` / `weather()`: the caller's text, the harness's own sources, frozen per game like the control's.
- A missing key or a quota status (401/403/432/433) is a **harness fault** that ends the game as such. Checked: no key ⇒ `HARNESS FAULT —
  TAVILY_API_KEY not set`, calls kept.

**Free tier, as documented:** 1,000 credits a month, no card, reset on the 1st; pay-as-you-go exists ($0.008/credit) and the docs don't say what a
card-less account gets at the limit (432 by inference). **The user (after the close): the account holds only an email address, so at the limit
it can only stop working** — which `fm-writer` reports as a harness fault, never as the model failing.

## 5 · The smoke test, as shapes

8 of 8, 3–11 calls, 5–37 s, ≤ 4,337 tokens. Its sources are its own picks from the results now. Two shapes for n=12 to count: **the first query
copies `where()` 7 of 8** (bears on the null-on-choice row), and **the food stop is made up 7 of 8** (*"Café du Monde"* in Kingston, Ontario),
real only when it asked a food question (1 of 1). Nothing tuned.

## What this session got wrong

- **I built the probe's tools to the plan's letter without noticing they chose the sources.** The plan named Wikivoyage + Wikipedia; the user's
  question was broader. Two spikes ran on the narrow frame before the user caught it.
- **"The model can't have internet access"** was wrong as phrased; the user had to ask. It can have exactly what the harness gives it.
- **`draw_anchors.py --help` is not parsed**: it ran a 10-anchor draw (`prompts_fresh_20261202-1114.json`), left unused.

## Not done

Step 4 (the arm in the generator), 5 (n=12) and 6 (the read). The `where()` label for a district anchor reads the city (*Budapest/Víziváros →
"Budapest, Hungary"*), consistent with S138's *the answer is the place, not the district*, unverified against the generator's own label.
