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
