---
name: project-linguist-signs-data-not-prompt
description: "LINGUIST foreign-script signs = a DATA problem, not a prompt one — en.wikivoyage lacks native script; needs a dedicated source gated on P282=Latin (Track-B)"
metadata: 
  node_type: memory
  type: project
  originSessionId: 17ede33f-f3e9-4597-9833-a16c5460fd59
  modified: 2026-08-05T20:34:07.179Z
---

Bench spike S57 (2026-07-14), Part B. Tried the S56-parked lever: feed LINGUIST the real fetched
listing names as candidate sign strings so it renders a *seen* sign instead of confabulating a greeting.
**Built, batched (10 places, device), read, REVERTED to the S56 baseline.**

**Finding — the wall is translation-in-data, confirmed hard:**
- The grounding mechanically worked (0/4 confabulated greetings, was 4/6) BUT the fetched en.wikivoyage
  listing names are **romanized/English for exactly the non-Latin places where script is the clue**. →
  HK "Gloucester Road meant that road", Ko Tao "Roctopus Dive" (English pun, not Thai), Trondheim leaked
  the town name. Only the Latin-script-language case worked (Valle de Guadalupe "Viñedos = vineyards" —
  because a romanized Spanish word IS the real sign).
- **Native script is absent from the fetched data entirely** — not in `name`, not in `alt`. Ko Tao: 8 Thai
  chars in 67k, all in the article's own name gloss (the *forbidden* place name). So "prefer/append `alt`"
  is dead — alt is English too. `parseOneTemplate`'s `name ?: alt` isn't dropping it; it was never there.
- **P282 "writing system" is data-reachable** (Wikidata P37 language → P282): Spanish/Norwegian→Latin,
  Thai→Thai script, Mandarin→Chinese characters. Cleanly gates Latin vs non-Latin.

**Why / How to apply (Track-B):** don't re-attempt the prompt lever on the clean build — a reliable
foreign-script LINGUIST sign is a data-acquisition item: (1) a dedicated **native-script source** (th/zh
Wikivoyage, OSM `name:th`/`name:zh`, Wikidata native labels), (2) gated on **P282 = Latin script** (fire
for Spanish/Norwegian, skip Chinese/Thai). Even Latin wins are thin (1 good, 1 leak) — weigh the effort.
Bench stays on the S56 baseline (greeting signals the language; beats a confabulated non-sign).

**S77 reframe (user) — this is now a WANT, not just a parked negative.** A fresh-anchor draw
([[feedback-fresh-anchors-each-pass]]) surfaced Bonsai naming the *language* in the opener ("all labeled
in clear English", "Traditional Hungarian bread", "a model of a Hungarian oven") — something the old fixed
anchor set never exercised. **The user's call: naming the language is NOT the defect to rail against; the
ideal is Pip writing the actual phrase in the real language and simply not naming the language.** So the
prompt rail stays as-is and the effort goes to the data route above — which is unchanged and still correct
(en.wikivoyage is romanized). The cheapest retrievable route is **Wikidata native labels**, and the
pipeline already resolves each place to its Wikidata item and reads P37 for the language, so the language
code needed to pick the right label is already in hand. Track-B data-layer item, not a prompt one.

Extends [[project-clue-gate-principle]] (narrate-from-retrieval-not-recall — here the retrieval simply
lacks the datum) and the S56 close ([[project-persona-voice-only]] clue-level). Part of the bench spike
before the Track-B build ([[project-android-poc-interim]], [[feedback-session-separation]]).

## Detail carried in the index (moved here S82)

S57 spike: feeding listing names to LINGUIST failed (en.wikivoyage names are romanized; native script absent even from `alt`); reliable foreign-script sign = a Track-B native-script data source gated on P282=Latin, not a prompt. Reverted to S56 baseline. **S77 reframe (user): Pip naming the language is NOT the defect — the ideal is a real phrase in the local language, unnamed; route = Wikidata native labels (P37 already resolved).**
