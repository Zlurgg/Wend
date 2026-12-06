# S172: generic-built days in the reach corpus (one reader, by eye, no batch)

Corpus: `session-171/confirm/control/`, the reach arm (`…-distanceplan-reach`), n=30. The served text is `loop_trimmed_opener_text` or
the picked attempt. **The question (user, S172):** is any day built out of generics, like a global chain serving global food, rather than
stops that fit the story? A named local place with a local dish is good. No list of chains: each day was judged whole.

## Result: 0 of 30 days are built from generics

| tier | n | anchors |
|---|---|---|
| **day built from generics** (the defect) | **0** | none |
| chain or generic outlet as one stop | 3 | Rétság (Coop, opens the day) · Bonn (snack bar at Basic) · Tagbilaran (Alturas Mall opens and closes the day: the worst, with 3 heritage stops in between) |
| generic product at a named local place (seasoning) | ~11 | Tenterfield, Butte, St Davids, Canberra/Acton, Minot, Baltimore (lobster roll), Gaborone (daal), Bundarra, Bendemeer, Tuggeranong, Copenhagen |
| local dish, product or craft that is itself a clue | ~10 | Harbin (coal-grilled lamb), Alcamo (salmoriglio chicken), Dehradun (weavers, Mughlai), Mexico City (market), Garrotxa (La Fageda dairy), Bagan (lacquerware), Denpasar and Bedugul (Balinese coffee), Tangier (souk scarf), Montevideo (wood-oven pizzería) |

Each of the three chain-stop days carries 3 or more place-specific stops beside the chain. **So by the S172 rule (an arm only if it's
frequent), the generic-stop item closes with no arm.**

## A by-product for the °C arm

`story_rows.TICS["°C"]` is `\d+\s?°C`, and it misses spelled-out temperatures: Rétság's *"The air was cold, one degree"*. Reach's
recited temperatures by eye are **3** (Hot Springs 9°C, Dehradun 14°C, Rétság "one degree"). The counter reads 2. Widen the instrument,
validated both ways, before the °C arm's baseline is taken.

**What this can't say:** it's one draw and one unblinded reader. It reads reach only, not `APPLE_DEFAULT`.
