# S177 — the agentic day probe, planned (2026-12-01, `main`)

> Kickoff: [`session-177-kickoff`](../../plans/archive/session-177-kickoff.md). Plan: [`agentic-day-probe`](../../plans/agentic-day-probe.md).
>
> **Done:**
> - **Read first** (kickoff step 1): the verdict, `fm-writer.swift`, `tuning-rules.md` whole.
> - **The API is real on `26B131`** (step 2), checked by runtime calls against the SDK's own interface: `Tool` conformance in a host process,
>   tools + a `@Generable` result in one call, parallel calls, `toolCallingMode` new in 27. **`contextSize` reads 8,192**, against the record's
>   *4,096, fixed* (the iOS 26 asset). Failure shapes: a throwing tool fails the whole call (`ToolCallError`); overflow is a `GenerativeError`, not
>   `LanguageModelError`; the guardrail fires on a place name (Gunnedah) and on fetched content (Miryang).
> - **Spike 1, the feed through a list tool: the order chose, 16 of 16.** Feed order gave S1 + S2 + F1 on 9 of 9; reversed gave S19 + S18 + F1 on 7 of 7, across
>   6 seeds. Reads came after the choice; weather was asked for 0 of 20 times.
> - **The design moved three times with the user** (table below), to: **pass 1 = a user asking an assistant** to plan a day out at the pin's coordinates
>   for today's date, researching through `search` / `read` / `nearby` / `weather` with a cap of 8. Pass 2 is today's Pip, fed only what pass 1
>   fetched. Clues are unchanged. **Pregenerated on the host for the web demo, so the tools fetch live.**
> - **Spike 2, research from the place alone**, live, 4 anchors × 2 framings. Name-only guessed its own coordinates every time (all wrong) and once ran
>   23 calls / 7.2k tokens to a day of metro stations. **The user's framing** (coordinates + date, cap 8): 4–9 calls, 9–16 s, 1.6–2.7k tokens, real
>   days, weather asked 4/4. The weak spots: no named food stop (0/3), drift to the next town (Ravello → Minori), thin research, a probably
>   invented café, and one game lost to the guardrail on fetched content.
> - **The plan written** (step 3–5): the autonomy ladder (L0 = pin + date + tools; rungs come back only when a row names them), provenance in
>   place of item-identity wiring, the S176 veto set plus wrong-town / unprovenanced / food / fame, cost rows, a null-on-choice stop, branch
>   **`agentic-day`**. S178 kickoff written. Plan + kickoff `064f379`.
>
> **Commits:** `064f379`, and the close. **Not pushed.**
> **Tests:** no code this session, so none ran. `tools/test_totals.py` stands at S176's run (`2026-12-01 09:06`): **957** (29 `androidApp` + 928
> Android-host), **913 Native, 911 JVM, 15 `generator`**; `game-rules` 129 per platform, js included, from `2026-11-25`.
>
> Next: [`session-178-kickoff`](../../plans/archive/session-178-kickoff.md): build the probe on `agentic-day`.

## The user's words

| # | the user's words | what was done |
|---|---|---|
| 1 | *"I thinking 2 passes — 1st agent creates a day out from being given the pin, 2nd agent is current pip … then clues based on the band"* | adopted as the shape; I raised the S169 position habit, thin pass-2 input and keeping clues fixed |
| 2 | *"yes write it up and do the spike"* | spike 1 (the feed through a list tool), plan v1 |
| 3 | *"but we aren't asking it heres a list pick? we are having a model create a day out via its own research"* | **my spike had tested a weaker design** (the feed handed over through a tool); conceded, and the design moved to research tools |
| 4 | *"the pin is just the place … we let it be an agentic model and fetch its own data — is that possible"* | spike 2a, name only, live |
| 5 | *"1st pass is a user asking a model to plan them a day out in a location for the current date"* | spike 2b, the user's framing (coordinates + date) |
| 6 | *"I want to see how much we can let the model work … this would be used to power the demo on web so pregenerated games not live"* | the ladder; host-only, live fetches allowed |
| 7 | *"yes commit it — plan this session work next"* | `064f379`, the S178 kickoff |

## 1 · The API, checked rather than assumed

The FoundationModels interface in the installed SDK was the source, not memory or a web page ([[feedback-verify-current-standards]]). It shows
`Tool<Arguments, Output>`, `contextSize`, `tokenCount(for:)` over tools, schemas and transcripts, `ToolCallError`, and a 27-only
`ToolCallingMode`. Then a runtime call checked each piece (S110). **The context figure is a contradiction to carry, not a correction to make:**
the host reports 8,192 where TN3193 and the S-era failures say 4,096. The demo runs on the host, so 8,192 is the working figure there. A phone
is unverified.

## 2 · Spike 1: the agent is the list's order

The tools replayed one frozen S176 control record (Bilbao) through `listPlaces` / `readPlace` / `weather`, so the agent could only choose from what
the default was fed. Every plan was the top two sights and the first food stop, and reversing the lists flipped it to the old last two, seed after seed.
That is S169's habit (*the order plans the day*), **stronger through the tool API** (16/16 against 7/12). **The new trigger** is the tool-API instance
of S105's *do not ask the model to pick from a list*, added to `tuning-rules.md`, with its evidence in `lessons.md`. **And the session's own mistake:**
I built the list tool, then argued against "pick from a list" as though it were the user's design. It wasn't. The user's design never hands over
the feed.

## 3 · Spike 2: research from the pin

With the pin as coordinates, nothing else, and the date in the request, it searched, followed leads, asked for the weather and planned real days
in about 10–16 s. **Shapes, at n=4:** the name-only framing guessed coordinates (always wrong), and a cap was needed (23 calls without). The
weak spots, now veto rows: food, wrong town, thin research, invention. **New loss path:** research can fetch content the guardrail refuses
(*"Miryang hospital fire"*). The curated feed never had that path, and it is a cost row now. `read` cuts the page's start, so the Wikivoyage *Eat*
section is out of reach. That is a tool limit, tested first in S178.

**Tooling slip, not a finding:** the spike binary trapped (exit 133) in a zsh loop, because an unquoted `$c` is not word-split in zsh. `${=c}` fixed it.

## Carried

- **S178: build the probe** on `agentic-day` ([`session-178-kickoff`](../../plans/archive/session-178-kickoff.md)). After it, the clue pass.
- `docs/test-results/session-177/spike/` (both spikes' source, the fixture and the logs) is gitignored and local. The name-only runs are a
  transcribed note, because their script version was overwritten.
- The 4,096 → 8,192 context contradiction: the verdict carries it; a phone run would settle it.
