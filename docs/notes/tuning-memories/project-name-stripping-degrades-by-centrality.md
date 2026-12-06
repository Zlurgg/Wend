---
name: project-name-stripping-degrades-by-centrality
description: "Stripping the answer's name from fed prose degrades it in proportion to how central that name is to the article — town listings survive, continent articles collapse into misdirection"
metadata: 
  node_type: memory
  type: project
  originSessionId: 3f8eb247-0cbf-4bee-b875-dbefd52b3b94
  modified: 2026-08-08T15:30:39.325Z
---

Wend strips the answer's name from any article it feeds the model, so the model can't parrot it. S80
measured what that costs at each altitude of the `IsPartOf` ladder, and it is **not uniform**:

**The cost scales with how central the stripped name is to the source.** A town listing mentions the
town once or twice → it barely notices. A country article is mostly about *things in* the country →
it mostly survives. A **continent** article is *about* the name being stripped → nearly every
sentence loses its subject (*"Most of has a temperate climate"*, *"Most languages belong to the Indo-
language family"*, *"has 745 million inhabitants"*).

**And what survives stripping intact is the image captions — which at high altitude name a DIFFERENT
place from the answer.** So the model, choosing between wreckage and one concrete vivid thing, takes
the concrete wrong thing: Europe returned the same *Paphos, Cyprus* caption to 4 of 5 anchors,
including a Finnish forest at 60°N; North America gave Mexico City *permafrost*. A misleading clue is
worse than no clue. Same weld mechanism as [[project-1bit-vivid-detail-hijack]], one altitude up.

**Why:** so **caption policy is PER-ALTITUDE**, not global. S76's keep-captions rule is right at
country/region (captions carry the concrete gold — buffalo wings, Duden/Zuse) and wrong above it.
And a rung whose article is *about* the stripped name cannot be rescued by prompt: with captions it
is confidently wrong, without them it is stereotype mush. Both measured, S80.

**How to apply:** before feeding any name-stripped prose, ask how central the stripped name is to
that text. If it is the subject, don't use the source — that is why the continent rung was dropped.
Strip captions at sub-continent and above; keep them at country and below. The same reasoning is the
standing argument for typed/structured fields over prose ([[feedback-ai-driven-choices]]): a typed
field cannot lose its subject.

## Detail carried in the index (moved here S82)

stripping the answer's name costs more the more the article is ABOUT that name: town listings survive, continent articles collapse into subjectless wreckage, leaving image captions (which name a *different* place) as the only concrete material ⇒ the continent rung is dropped, and caption policy is per-altitude.
