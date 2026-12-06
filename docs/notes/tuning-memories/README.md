# Tuning memories (S134)

Moved **verbatim** from the live memory store at S134 (user's choice). They are still **true**; unlike
[`retired-memories/`](../retired-memories/README.md) nothing here went wrong. They only matter when a generation arm
is tuned, and the project stopped tuning at S130, so they no longer surface in every session. **Read them with
[`tuning-rules.md`](../tuning-rules.md) before tuning any arm.** The original index lines:

- [Rotate gated cells, don't constant-hint](project-rotate-gated-cells.md) — a constant directive becomes a constant tic; every cell gated on a typed channel
- [Directives do double duty](project-directives-do-double-duty.md) — before subtracting a directive, check what ELSE it was holding up
- [Bonsai tool-use capability](project-bonsai-tool-use-capability.md) — S78: Bonsai CAN drive a retrieval loop via its native tool-call format, but cannot tell a gap from a fact
- [Live-facts lever](project-live-facts-lever.md) — feed real date + live weather to displace what the model confabulates
- [1-bit vivid-detail hijack](project-1bit-vivid-detail-hijack.md) — it latches onto the most vivid fed detail → lead the feed with distinctive sections
- [Clue task framing steers confab](project-clue-task-framing-steers-confab.md) — "point at this place" invents; "write what you saw there" narrates faithfully
- [Name-stripping degrades by centrality](project-name-stripping-degrades-by-centrality.md) — town listings survive it; continent articles collapse into misdirection
- [Clue newness: dedup vs partition](project-clue-newness-locked.md) — dedup-by-OUTPUT at the opener↔clue boundary, PARTITION within a set generated together
- [Clue-gate principle](project-clue-gate-principle.md) — gate on data-in-hand or rock-solid recall, never sparse recall; narrate-from-retrieval, not judge-from-recall
- [LINGUIST signs = data not prompt](project-linguist-signs-data-not-prompt.md) — native script is a DATA problem; needs a source gated on P282=Latin (Track-B)
- [Android ICU regex strictness](project-android-icu-regex.md) — escape literal `}`/`]`; JVM tests won't catch the on-device class-init crash
