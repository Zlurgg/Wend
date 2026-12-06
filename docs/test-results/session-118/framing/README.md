# S118 — `seeded` vs `seeded-passedpins`, n=12 paired

**The arm:** the near-pins move from *"Things you saw and did today:"* to *"Landmarks you passed
today:"* directly above it. Same pins, same order, same rendered text, same primacy slot. The
heading is the only thing that moves. Pre-registered read:
[`session-118-prereg-pinframing`](../../../plans/archive/session-118-prereg-pinframing.md).

Fresh 12-anchor draw, paired within the pass, both arms `seeded` (sampled + deterministic seed), so
the replay is seed-matched as well as place-matched (S113 run 5).

## The control rows, read first

| row | result | pre-registered |
|---|---|---|
| `feed−menu identical` | **11/11** | 11/11 — the country line, date and weather must not move ✅ |
| `menu identical` | **1/11** | ~0/11 by design; the 1 is **Emmaville, which was fed no pins** ✅ |
| `system identical` | **11/11** | 11/11, not a prompt arm ✅ |
| `task identical` | **11/11** | 11/11 ✅ |

**Emmaville is the unit test firing in the wild** — fed no pins, so the two arms produced
byte-identical text. `identical to baseline 1/11` is that game and only that game.

## The primary row

| row | `seeded` | `seeded-passedpins` |
|---|---|---|
| **named a pin >5 km** | **6/12** | **2/11** |
| frame 3x+ | 3/12 | 1/11 |
| worst frame in the batch | 8 | 5 |
| openers leaking | 5/12 | 3/11 |

**Which places flipped** (a rate and a set are different findings, S112):

| anchor | farthest pin named, `seeded` → `passedpins` |
|---|---|
| Tsuyama | **14.7 km → none.** *"Yunogō Onsen, a hot spring town in Mimasaka"* → a real Tsuyama day |
| Érd | **8.1 km → none.** Opened at Memento Park, in Budapest → the Érd museum and market |
| Copenhagen/Amager | **7.3 km → none.** Nyhavn + Kongens Nytorv → Kastrupgårdsamlingen + Field's, both Amager |
| Sallandse Heuvelrug | 6.7 km → none |
| Edinburgh/New Town | 2.4 km → none (was never wrong — the pins were 0.6–1.7 km) |
| Singapore/Balestier | 8.4 km → **8.4 km.** Bukit Timah survived; Masjid Sultan and Fountain of Wealth did not |
| Yaoundé | 3.2 km → 3.2 km. **Unchanged, and correctly so** — both pins are in Yaoundé |
| Ștefănești | 6.8 km → 6.7 km. Argeș County Museum survived |

## THE COST ROW FIRED — and it is the one pre-registered as a kill condition

| row | `seeded` | `seeded-passedpins` |
|---|---|---|
| **openers naming ANY pin** | **9/12** | **3/11** |
| **pins named, total** | **16** | **4** |
| menu items named, total | 31 | **40** |

Pin naming fell by **three quarters**. The pre-registration says a large drop here *"is a worse
outcome than the defect"*, because a channel nobody uses has not been fixed.

**The mitigation, and it is real but partial:** menu naming rose 31 → 40. The model did not write
less; it moved its attention from the near-pins to the **anchor's own venues**, which is what the day
is supposed to be about. The pins that stopped being named were disproportionately the wrong-place
ones, and the closest-pin game (Yaoundé, 0.3 and 3.2 km) kept naming both.

**What it still costs:** only 22% of fed listings resolve to a Wikidata item, so a near-pin is the
line a player has the best chance of recognising. Fewer named pins is less recognisable material in
the opener. **The clue ladder is unaffected** — it draws from `reservedPins`, a different set.

## The human read — the four axes, all 11 pairs

**`seeded`: 2 good, 4 flawed, 6 broken. `seeded-passedpins`: 2 good, 9 flawed, 0 broken.**

**The arm removes the catastrophic failures and does not create good openers.** It compresses the
distribution: no wrong-town days, and no new peaks.

**Where PASSED is clearly better (4):**

- **Tsuyama** — `seeded` spends the day at *"Yunogō Onsen, a hot spring town in Mimasaka"*, 14.7 km
  away and named as a different town: the exact Eastleigh signature. `passedpins` writes Shurakuen
  Garden, the Tsuyama Matsuri Daimyo Procession through the Tamachi District, a kimono rental.
  **Graded good.**
- **Singapore/Balestier** — `seeded` names three pins and **zero menu items**: Masjid Sultan (Kampong
  Glam), Bukit Timah, Fountain of Wealth (Suntec City). The entire day is elsewhere. `passedpins`
  finds the Sasanaramsi Burmese Buddhist Temple, which is genuinely Balestier, and *"I watched the
  toffs on the polo field. I drank a gin tonic."*
- **Sallandse Heuvelrug** — `seeded` is frame 7, five paragraphs of *"I then went to X, which was a
  great place to Y. I saw a lot of Z. I felt a lot of W"*, closing on *"respect, happiness, peace, and
  happiness"*. `passedpins` is frame 2 and readable.
- **Yaoundé** — pins unchanged (both close, both named in both arms), yet `passedpins` is better
  anyway: *"behind the Presidential Tribune on the Boulevard du 20 Mai"*, *"cool and dark, like a
  cave"*, Club Noah. `seeded` has Pip feeling *"a deep sense of pride in my heritage"* — a persona
  break; Pip is not Cameroonian.

**Where STOPS is better (2):**

- **Petra** — `seeded` is the best opener in either arm: the Treasury, the Siq, Al-Janoub Sweets, the
  Monastery, the Mountain of Aaron. `passedpins` is **46 words** and keeps only the museum, the Siq
  and a tea. **Neither arm named a pin**, so this is not the pins moving — it is the message shape
  changing, and that is the caveat below.
- **Edinburgh/New Town** — marginal. `seeded` was never wrong here because its pins were 0.6–1.7 km
  away; both arms are place-true and `seeded` reads slightly better.

**Érd is the trade in miniature.** `seeded` opens at Memento Park, in Budapest, and recites the fed
temperature as a feeling (*"I felt the 24°C"* ×2). `passedpins` is correctly in Érd and says
*"I saw a lot of cool stuff. I bought a lot of cool stuff."* Right place, empty prose.

## THE HONEST CAVEAT — the intervention is not as narrow as designed

**The arm changed the output on games where NEITHER arm named a pin.** Petra went 0 pins : 5 menu →
0 : 3 and lost half its length; La Tuque went 0:2 → 0:4 and gained. Adding a heading changes the whole
message, so the model's output shifts everywhere, not only where a pin was in play. The unit tests
prove the *message* differs by one heading; they cannot make the *model* respond only to that.
Emmaville — no pins, byte-identical message, byte-identical output — is the only game where the arm is
provably inert.

## A game was LOST

`seeded-passedpins` failed on **Gyenesdiás**, and the diagnosis is the most interesting single result
of the pass.

**It is deterministic.** The arm was replayed twice more over the same frozen anchors: **11/11 openers
byte-identical** on every run, and Gyenesdiás failed all three times. So the loss is a real property
of (this arm × this place), not a transient, and the pairing premise holds — any place that flips is
a real difference.

**The first two runs could not say WHY.** The failure line read only *"No usable itinerary"*. The gate
fires when every attempt returns null or blank, and the attempts — which carry the narrator's own
`SampleError` — were discarded at exactly the boundary where they are the only evidence left. S112 put
the prompt SIZE in the failure line for this reason; the size rules out a context-window error and
then stops. **Fixed**: the failure line now names the attempt errors.

**The cause:**

    No usable itinerary for Gyenesdiás — write: REFUSED — unsupported language or locale

Not a content guardrail, not a length failure. An Apple **locale** refusal. And the two prompts differ
by **29 characters** — 5,398 for the control against 5,427 for the arm, which is exactly
`"Landmarks you passed today:"` plus its blank line. Same pins (Lake Hévíz, Festetics Palace,
Keszthely Synagogue), same menu, same everything else.

**⇒ A 29-character heading flipped an otherwise byte-identical Hungarian-content prompt from accepted
to refused.** That is a breakpoint-map fact about the platform model, not about this arm: on a
multilingual feed the locale guardrail is sensitive to small perturbations anywhere in the prompt, it
fails CLOSED, and it costs the whole game. Any prompt arm on this model can lose a game this way, and
the loss will look like a defect in the arm.

**Denominators are 12 and 11 and are reported that way** — an arm that loses a game shows as 11/12,
never as an 11-game batch that renamed its own denominator (S98).

## Reading

**n=12 steers, n≈30 concludes** — and this is n=11 usable pairs. The direction is large and
consistent (6/12 → 2/11 on the target, 6 broken → 0), which is what a steer is for. **The arm stays
OFF.** What it has earned is a bigger pass, not adoption.

The cost row sets the next question: *can the wrong-place fix be had without losing three quarters of
pin naming?* That points at the **split** — close pins stay stops, distant ones are passed — rather
than at this all-or-nothing framing. A split needs a distance constant, and a constant needs a job
(user, S112); the job would be *"is this pin in the same settlement as the anchor"*, which is the
question S117's different-town instrument failed to answer and which nothing has answered yet.
