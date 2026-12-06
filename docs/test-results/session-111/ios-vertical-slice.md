# S111 — the iOS vertical slice: a Swift narrator inside the Kotlin seam

**One run, n=1.** Read the last section before quoting anything here.

## What was run

`OpenerSlice` (Kotlin, `commonMain`) picks a real anchor, fetches its Wikivoyage
material, builds **the shipping opener prompt** (`OPENER_SYSTEM_V11` +
`buildItineraryUserMessage`) and calls `PlaceNarrator.opener`. The narrator it was
handed is `AppleNarrator` — **a Swift class conforming to the Kotlin-exported
Objective-C protocol**, holding a `LanguageModelSession`.

Environment: iPhone 17 Pro simulator / iOS 26.5, Xcode 26.6, macOS 26.6.2 / M3.
Launched with `-autorun` so the run drives itself rather than being tapped
([[feedback-harness-driving]]).

```
xcrun simctl launch --console-pty <sim> uk.co.zlurgg.Wend -autorun
```

## The run

| | |
|---|---|
| anchor | **Sydney, Australia** |
| article | `Sydney` — 155,502 chars, **3 listings → 3 balanced candidates** |
| near-pins | 6/8 categories filled → 6 with an intro; top **Botany Bay** (landform, 44 sitelinks, 13.0 km) |
| live facts | `clear sky 17`, local date `2026-09-03T21:45` |
| prompt | system **1,198** chars + user **3,865** chars |
| generation | **227 chars in 4,332 ms** |
| backend | `Apple on-device (FoundationModels)` — the availability the runtime RETURNED |

The opener, verbatim:

> Today was a clear day with a light drizzle. I walked along the foreshore of
> Sydney Harbour, past the Manly to Spit Bridge Walk. I stopped at the Rocks
> Aroma Festival, where I bought some coffee and watched the artisans at work.

## What this ANSWERS

1. **A Swift type can implement a Kotlin `suspend` function, and Kotlin can await
   it.** This was the session's one genuinely open question. Kotlin's interop docs
   cover calling a suspend function *from* Swift and say nothing about
   implementing one; the kickoff asserted it would work. It does — Swift
   `async throws` satisfies the generated completion-handler requirement, in both
   directions, at runtime and not merely at compile time.
2. **Apple's model is available IN THE SIMULATOR.** The arm needs no iPhone. Every
   batch row the write-up wants is reachable from this Mac.
3. **The shared engine drives it.** The prompt was built by the same code the
   Android game uses, from live Wikivoyage / Wikidata / Open-Meteo fetches made by
   moved Kotlin running on Kotlin/Native.
4. **ktor's default engine resolves on Native.** Three different live APIs, no
   `expect`/`actual`, no engine argument.

## What this does NOT answer

- **4,332 ms is NOT comparable to the 120 s/run device figure** (S110). Different
  hardware, and a simulator proxying to the host. They do not belong in one table.
- **Nothing here is a measured arm.** `OpenerSlice` feeds every deduped pin
  instead of applying `GameSession`'s S98 hold-back, so its prompt is the **S89
  shape**, not today's. Refusal rate, greedy reproduction, mush and leak all want
  n≈20 over captured prompts — the §4 replay harness, not this.
- **`seed` is accepted and ignored.** `GenerationOptions` has no seed, so an Apple
  run is **not reproducible** the way a Bonsai one is. That is a real difference
  between the arms.

## Three observations from the single sample

Each is n=1. None is a finding.

- **It named the answer.** *"Sydney Harbour"* — and the phrase was **handed to it**
  inside a fed listing description (`Manly to Spit Bridge Walk — Along the
  foreshore of Sydney Harbour`). This is the S106 class exactly: a handed name
  swallows the forbidden phrase, and the fix belongs in **selection**, not in the
  ban. The new model reproduces a known carried defect; it did not invent one.
- **It contradicted a fed fact.** *"a clear day with a light drizzle"* against a
  fed `clear sky 17`. The live-facts lever exists to displace confabulated
  weather ([[project-live-facts-lever]]); here it did not.
- **It is short.** 227 chars, against Bonsai's ~400-**token** openers. The arm plan
  pre-registered the hypothesis that a stronger, safety-tuned model may be
  **worse** at this task. This neither tests nor contradicts it.

Also worth a look independently of the model: **Sydney yielded only 3 listings**
from a 155 k-char article. That is a data-layer observation, not a narrator one.
