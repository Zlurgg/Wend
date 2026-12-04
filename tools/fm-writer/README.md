# `fm-writer` — Apple's writer as a host process (S137 F5)

The Apple side of the JVM generator's writer seam (`web-generator-kmp`). JSONL in, JSONL out; the
request/response shape and the exact `AppleNarrator.generate` mirroring are in the source header.

```sh
swiftc -O -parse-as-library tools/fm-writer/fm-writer.swift -o <out>/fm-writer
<out>/fm-writer --info          # AVAILABLE — macOS Version 27.2 (Build …)
<out>/fm-writer < requests.jsonl > responses.jsonl
```

The binary is not committed; build it where you run it, and hand it to `wend-gen --fm-writer` (S139).

**S169 — a plan call.** A request with `"schema": {"ids": […], "stops_guide", "turn_stop_guide", "fact_guide"}` runs
`respond(to:schema:options:)` with the same options and returns the content as **sorted-key JSON** in `text` (Apple's
`jsonString` is not byte-stable across replays; it rides beside it as `json_string`). Probe and reader: `tools/plan_probe.py`,
`tools/plan_rows.py`; the read is [`session-169-position-probe`](../../docs/plans/session-169-position-probe.md).

**S178 — a planner call** (the agentic day probe's pass 1, branch `agentic-day`, built OFF; [`agentic-day-probe`](../../docs/plans/agentic-day-probe.md)).
A request with `"planner": {"lat", "lng", "cap", "read_chars", "weather_text", "replay"}` gives the session four tools (`search`, `read`,
`nearby`, `weather`) and returns `DayOut` as sorted-key JSON in `text`, with every tool call verbatim in `planner.calls` — on a failure too.
Tools never throw; the cap, a failed fetch and a replay miss are text. `replay` (the record's calls, whole) answers each call by
(name, arguments) instead of fetching, and the recorded answer wins over the cap. `transcript_tokens` is only meaningful on a success.
**Differential (S178):** the writer path reproduced 12 S176 control records byte-identical (14 of 14 attempts); a live Bilbao plan
replayed from its own record gave the identical plan twice, 0 misses.
`"read_sections": true` swaps in the section-aware `read` (rung L1, OFF by default); the S178 spike that left it off is plan §2d.
`"tools": "web"` (S178, user; plan §1b) swaps the wiki set for `web_search` (Tavily, basic, 1 credit; needs `TAVILY_API_KEY` in the
environment, never in the repo), `fetch(url)` (any page, through a reader mode: `<article>`/`<main>`, headings, no short menu lines),
`where()` (the caller's `where_text`) and `weather()`. A missing key or a quota/auth status ends the game as `HARNESS FAULT — …`, never
as text to the model; each call's credits are recorded and summed in `planner.search_credits`. `fm-writer --reader page.html` prints what
`fetch` would hand the model.

**S182 — a research session** (`agentic-day-probe` §1d Q2). `"planner": {"task": "research", …}` gives a fresh session `web_search`
+ `fetch` only and returns `ResearchNotes { notes }` as sorted-key JSON in `text`; the caller owns both prompt lines. `planner.task`
echoes what ran (`plan` / `research`), and the generator treats a missing or different echo as a HARNESS FAULT (a pre-S182 binary
drops `task` and plans a day). **A Tavily 429 is now a HARNESS FAULT** (it was "The search failed" text to the model before S182).
**Differential (S182, 0 credits):** with `replay: []` every lookup misses offline; research ran 4 searches and returned notes, the plan
path echoed `task: plan`, an unknown task was refused.
