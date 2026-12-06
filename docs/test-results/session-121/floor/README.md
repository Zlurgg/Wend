# S121 · Pass 2 — the default validated, the thin-cell fix REJECTED

Fresh anchors, n=30, place-matched: `baseline` · `default` · `sampled-rotate-floor`.
90 openers, 0 failures. Read against [`PREREG.md`](PREREG.md), written before the pass returned.

Raw: [`compare_arms.txt`](compare_arms.txt) · [`read_quality.txt`](read_quality.txt) ·
[`retry_rescue.txt`](retry_rescue.txt)

---

## 1 · The default change STANDS — it replicated on a second independent draw

**The human read, four axes, BROKEN quoted:**

| | `baseline` | `default` |
|---|---|---|
| **pass 1** | **14/30** | **6/30** |
| **pass 2 (this draw)** | **11/30** | **5/30** |

The pre-registered revert condition was *"if `default` comes back with BROKEN at or above
`baseline`'s, pass 1 was a draw artefact"*. **5 against 11.** Not met. Two independent draws, both
roughly halving the broken rate.

| row | `baseline` | `default` |
|---|---|---|
| openers leaking | 19/30 | **7/30** |
| `ends_clean` | 25/30 | **30/30** |
| words, max | **2155** | **240** |
| RUNAWAY | 4 | **0** |
| worst sentence repeat | **76** | **2** |
| seconds, ALL attempts | 421 | **201** |

`baseline`'s 11 broken are the same failures as pass 1: five runaways (up to **12,341 chars** at San
Sebastián), template collapse (*"I went to the X, which was Y"* ×8 at Vladimir), recitation
(Yuryev-Polsky reproduces Wikivoyage's own broken grammar — *"loud and troublesome music can not be
avoid"*), a wrong-place day (Cambridge spends it in **Boston**), and **`"a public square in ,
Denmark"`** — a name-strip leaving a stranded comma on the shipping arm.

## 2 · The floor arm is REJECTED — and the pre-registered tell is why

The primary row moved the right way: **openers under 60 words 7/30 → 3/30**, median 95 → 123.

**But the second pre-registered tell fired.** PREREG said: *"if the floor arm's tail grows instead, it
has bought length at the runaway end, which is the opposite trade."*

| | `default` | `sampled-rotate-floor` |
|---|---|---|
| words, max | **240** | **1910** |
| openers over 600 words | **0** | **3** |
| RUNAWAY | **0** | **3** |

**Paired on the same anchors**, so this is the rail, not the draw:

| anchor | `default` | `floor` | verdict |
|---|---|---|---|
| Buffalo/West Side | 30w — thin | **123w — richer, three real stops** | fixed ✅ |
| Havelock Island | 46w | **120w — genuinely better** | fixed ✅ |
| Monticello (MS) | 27w | 52w | modest ✅ |
| Baku | 49w — BROKEN | 51w — **still BROKEN** | not fixed ❌ |
| **Monterrey** | **45w — GOOD** | **1910w — runaway** | **destroyed** ❌ |
| **Charleston (SC)** | **184w — GOOD** | **1522w — runaway** | **destroyed** ❌ |
| Dalton (MA) | 124w | 1466w — runaway | destroyed ❌ |

**It traded three acceptable openers for three runaways to fix three thin ones**, and two of the three
it destroyed were among the *better* openers in the default arm.

### Why — and the mechanism is the point

`"enough that someone reading it could picture where you'd been"` **does not tell the model to stop.**
The clause the fix deleted — *"Short and true, never long and embroidered"* — was the termination
bound, and restoring a sufficiency standard without it is a one-way instruction to write more.
[[project-directives-do-double-duty]] again, one level down: the paragraph's two jobs were **cap** and
**floor**, and *the cap was doing the stopping*.

⇒ **A restoration the read does not earn goes back** ([[feedback-removal-establishes-cause]]).
The rail stays registered so the result is reproducible; it is **OFF** and is not the default.

## 3 · The primary row was a BAD PROXY, and that is the methodological finding

**`openers under 60 words` counted good openers as failures.** The human read:

- **Monterrey, 45 words** — three stops, tacos al pastor, the metro to Zona Rosa, Cerro de la Silla.
  **A good opener.** It scored as a thin-cell failure.
- **Monticello, 27 words** — coherent, two real stops. Fine.
- **Buffalo, 30 words** — genuinely thin. Only this one was the defect.

The pass-1 cases that motivated the fix (Igls *"I ate at X. The food was good. I walked to Y."*;
Columbia *"really cool… really pretty… really cool"*) were broken because they were **contentless**,
not because they were **short**. Word count is not the defect, and a fix aimed at word count moved
word count.

⇒ **A LENGTH ROW CANNOT SEE A GOOD SHORT OPENER.** The counter needs to measure *content per stop*,
not words — and nothing in the harness does. Same family as S117's *a counter that measures defects
cannot see a broken game*, arriving from the other side.
