# S121 · The human read — 90 openers, 185 clue reveals, four axes

**One sitting, every item, against the material it actually saw** ([`reading-results.md`](../notes/reading-results.md)).
**BROKEN is quoted** — it is the only count stable across sittings (S118: two reads of one batch
disagree on ~2 of 12). `good`/`flawed` are reported but **not comparable across sessions**.

---

## 1 · Openers — n=30 per arm, place-matched

| | `baseline` (greedy) | `sampled` | composite |
|---|---|---|---|
| good | 1 | 8 | **10** |
| flawed | 15 | 11 | 14 |
| **BROKEN** | **14** | **11** | **6** |

### What BROKEN means on each arm — the failure modes are DIFFERENT

**`baseline` (14) — template collapse and runaways.** The dominant mode is list-with-a-slot:
- Semarang: *"I went to X, which was interesting"* **×12**.
- Visegrád: *"which was interesting / which was nice"* **×14**.
- Xi'an: *"I saw a lot of things, and I learned a lot"* **×4**.
- Chicago/Loop, Canberra: *"I saw a lot of people"* **×3–4**.
- Putnok: *"I also saw a horse riding a horse."*
- Seoul/Yongsan: 42 words, *"It was interesting."* twice — mush.
- Runaways: Tallinn **6,978 chars**, Vientiane **7,039** (reciting Wikivoyage down to *"monster of
  concrete"*), Budapest 2,020 words, Kraainem 758.

**`sampled` (11) — repetition attractors and factual breaks.** The template goes, a worse loop arrives:
- Bangkok/Ratchadaphisek: ***"I saw a stingray."* ~60 times** (the `worst repeat 202` row).
- Chicago/Loop: **4,986 chars** of *"I went to a store and bought some hats. The store was nice, and
  I liked it."* — **and not one place name in it.** A runaway that is also total mush.
- Air Itam: *"It was overcast and the sky was dark"* ×3. Bandung: *"a great place to learn about the
  history and culture of the region"* ×3. Bangkok/Siam: *"but it didn't bother me"* ×4.
- **Factual, and these are new:** Igls — *"I also saw a giant panda"* at the **Alpenzoo**, an alpine
  zoo. San Francisco — *"Today was the second Sunday of June"* against a fed date of **6 September**.
  Nairobi — *"waves crashing against the shore"* of a river ~100 km away.
- Tallinn: *"the museum … the park … lots of old things"* — no proper noun survives, so nothing to guess from.

**composite (6) — thin days, not broken prose.** The mode changes again, and it is the `EATEN`/`BOUGHT`
cells S120 already flagged:
- Igls: **18 words.** Bandung: **27 words.** Columbia (SC): **36 words** — *"it was really cool … really
  pretty … really cool."*
- Stockholm: *"I felt the 21°C high and the 11°C low"* — the weather block narrated as experience.
- Kraainem: 715-word runaway **that reproduces the fed weather block verbatim**, newlines and all
  (*"24°C now, feels like 24°C"*).
- Vientiane: 6,285 chars of *"I also visited X. I did Y, but I didn't have time to Z."*

**Stockholm is BROKEN on all three arms** — the one place no decoder rescued.

### The axes disagree, and that is the finding
`baseline` fails **well-written** almost everywhere and **guides** poorly because the template carries
no specifics. `sampled` fails **factually correct** in ways baseline never did — a panda, a wrong
month, a river with surf — because sampling invents where argmax repeated. The composite fails
**interesting** on its short cells: an 18-word errand is not broken prose, it is nothing to read.

## 2 · Clues — 185 reveals across 30 whole games

> **Arms 2 and 3 are IDENTICAL on the clue path** (both sample at 0.5 / `top: 20`, retries on;
> `ROTATE` and `NO_SHORT_NOTE` are opener-only). Any arm-2-vs-arm-3 clue difference is the opener
> moving the dedup boundary, or place variance across **three independent draws**
> ([`ladder-prereg.md`](ladder-prereg.md)). **Only baseline-vs-sampled is a readable clue comparison.**

| | `baseline` | `sampled` | composite |
|---|---|---|---|
| clue reveals | 60 | 60 | 65 |
| **EMPTY — nothing served** | **22 (37%)** | **18 (30%)** | **22 (34%)** |
| median words | 18 | 28 | 27 |

**The largest clue defect is not an arm effect at all.** Roughly a third of every arm's reveals serve
**nothing**, and Ambon (baseline) ran **7 of 8 clues empty** with fed items present each time. That is
the pin-reserve/pool supply problem, and no decoder touches it.

**baseline clues are frequently useless as clues** — *"I saw a man wearing a blue shirt and a black
cap."* · *"I saw a resort."* · *"I saw the temple. It was on a rock."* · *"The church was built in
1909."* · *"I saw the Strat Tower. It was tall."* Factual breaks: Rome's COUNTRY clue says ***"The
city … a population of around 60 million"***; Legian's says ***"The island is the largest in the
world, with over 17,000 islands"***; Oaxaca's cites an **April** forecast in a September game.

**sampled clues are richer and mostly better** — the New England boiled dinner for Massachusetts,
Toucheng's Qing-dynasty harbour relics, Suwon's banchan. New failures arrive with the richness:
Cap de Creus — *"El gat. It's a small island, only visible from the sea. It's a cat."*; Washington
D.C. repeating *"they were meeting locals"*; Mount Rainier inventing a *"No Smoking"* sign in red letters.

**One defect is worth its own line.** Halifax, `sampled`: ***"the Archdiocese of -Yarmouth"*** — the
name-strip removed `Halifax` from *Halifax-Yarmouth* and **left the hyphen on the page**. S120 found
that an excision leaves an *invitation*; this is the same excision leaving **visible damage**, in a
surface the player reads.

**composite clues are the most specific** — Melville at Arrowhead, Kazakh nomads readying eagles,
the ETA Creative Arts Foundation — but carry the most **recitation** (Yellowstone's Mud Volcano clue
is a trail description transcribed) and the most mid-sentence truncation. **Per the box above, that
comparison is not attributable to the arm.**

## 3 · What the counters could not see, and the read found

- **A wrong-place day**: Nairobi (`sampled`) spends its morning on a river ~100 km from the anchor and
  scores clean on leak and `ends_clean`.
- **Recitation**: Vientiane (`baseline`) and Yellowstone (composite) transcribe Wikivoyage and score
  well on everything. **Still blind on every instrument this harness owns.**
- **`named` runs inverse to quality, a fourth session running**: baseline's Semarang names 13 items in
  a broken list; the composite's best openers name 2–3.
- **A defect the counters read as prose**: Kraainem (composite) reproduced the **fed weather block**
  verbatim. No counter looks for the feed's own formatting in the output.
