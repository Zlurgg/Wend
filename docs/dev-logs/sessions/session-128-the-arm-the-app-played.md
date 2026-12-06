# S128 — THE ARM THE APP PLAYED

> **Two commits, two batches, one cause behind three of the four gaps the kickoff listed.**
> **811 tests** (29 `androidApp` + 782 shared), **773 on Kotlin/Native**, 0 failures. iOS builds.
>
> The session was scoped as *bring Android level with iOS, then play both*. The porting half turned
> out to be one argument. What the porting half **uncovered** is the session.

---

## 1 · Android was playing a different arm, and had been for seven sessions

`GameSession`'s `armRails` parameter defaults to `ArmRails.BASELINE`. That default is **correct and
deliberate** — `ArmRails()` is byte-exact with what S111 ran, which is what keeps the Bonsai baseline
untouched by construction, and the class doc says so.

`WendApplication` never passed one. iOS resolves `armRailsNamed(nil)`, which **S121 pointed at
`ArmRails.DEFAULT`**. So S121 moved what an unnamed launch plays, and **only one of the two
front-ends followed** — CLAUDE.md's own *the arm you measure may not be the arm the app plays*, fired
on the platform nobody was looking at.

Five rails were dark on Android because of it:

| rail | merged | what Android had instead |
|---|---|---|
| `maskAnswerTerms` | S122 → S125 | the name-STRIP, and S125's four closed rules re-opened |
| `guessPathLine` | S124 → S125 | no great-circle line on the reveal |
| `clueOnDemand` | S124 → S125 | "Ask Pip" that can never light up |
| `anglePolicy = ROTATE` | S113 | `CALLER` — the same weather cell every game |
| `openerRail = V11_NO_SHORT_NOTE` | S121 | `V11`, with the anti-florid paragraph |

`sampled` is the sixth and is **inert here**: `BonsaiNarrator` hardcodes `TOP_P = 0.9` / `TOP_K = 20`
and never reads the rails. Naming it as a change would have been a claim about Bonsai that is false.

**Resolved through `armRailsNamed` rather than by naming `ArmRails.DEFAULT` in `WendApplication`.**
Naming the constant works today and re-creates exactly this drift the next time the default moves;
routing through the resolver leaves one place it can move from. `playedArm` is a top-level `val` so
`PlayedArmTest` can assert it — the failure was invisible from every direction available at the time
(the build passed, 799 tests passed, a symbol grep found the capabilities present in `commonMain`, and
the app had no badge naming its arm), so the check is *what value does this platform hand the engine*.

### Confirmed three independent ways, none of them the grep

1. **The badge** prints `default`.
2. **`Opener angle for Cape Town: EATEN`**, then `Dhilba Guuranda–Innes National Park: WATER` — under
   `BASELINE` that is `CALLER`, i.e. `WEATHER_V11` every game. It also happens to answer S119's worry
   that `ROTATE` resolves to `viable[0]`: it rotated.
3. **`sys 923`** in the prompt log. The nine parts of the opener rail assembled from source give
   **`V11_NO_SHORT_NOTE` = 923** and **`V11` = 1198**; the difference is `PART_SHORT_NOTE` at 275
   characters. A differential, not an argument (S111 → S119).

And in the data: **11 of 12 pulled records carry `V11_NO_SHORT_NOTE mask path askpip`**. The twelfth
has no `arm_rails` at all — a stray from an older build sitting on the emulator, which is its own
small lesson about denominators.

---

## 2 · The kickoff's table was wrong on three rows, and it warned that it might be

§1 was a symbol grep, and the kickoff said out loud that symbol greps are blind (S111). It was blind
in the direction nobody had named: **it reported capabilities MISSING that are present but switched
off**, which produces the right symptom and the wrong cause.

| kickoff | measured |
|---|---|
| "the mask does not render on Android at all — the Compose thread never asks" | `maskForbidden` is applied in `commonMain`, in `toChatItems`, which Android has called since S114. It drew nothing because the **arm** had it off. |
| "Android's reveal can frame an antimeridian pair the long way round" | It never framed a pair **at all**: `REVEAL_ZOOM = 3.0` on the answer, with an S62 comment deferring the box fit as "a playtest polish". |
| "S115's playtest four were never ported" | Two of the four were already there — the draggable split (clamped 0.30–0.80) and the map zoom buttons. |

Every row confirmed by running the app, which is what the kickoff asked for.

`revealBounds` is now called on the Android reveal. `east` is handed over unwrapped past 180 exactly
as Swift hands it to `MLNCoordinateBounds` — maplibre-compose's `toLatLngBounds` reads `east < west`
as the *other* encoding and adds 360, and both platforms reach the same `cameraForLatLngBounds` in
MapLibre Native underneath. `REVEAL_ZOOM` survives as the one-pin fallback, which is the case
`revealBounds` returns null for.

---

## 3 · Two labels that were claims, and a `false` that was a rail

**`CLUES_AVAILABLE = false` is deleted.** Its own S81 comment left the question open — *"whether the
player should be able to ask as well is a playtest question for S96"*. S124 asked it and
`clueOnDemand` is the answer that merged at S125. A compile-time `false` sitting over a merged rail is
not a switchable affordance; it is a rail that cannot fire on one platform. The gate is the state's
now, with `clueRequested` joining it to match `ChatThreadView`.

**Android had no arm badge at all** — the instrument S123 and S125 called load-bearing after it cost
two playtests. It reads `switches` off `GameSession.arm`, so it cannot disagree with the game
underneath it. Two defects while adding it, both found only by looking:

- Centred in the 56.dp hotspot it landed at y≈28dp, exactly where `PaddedScreen`'s header sits, and
  the two overprinted as `deWend`. The hotspot has always been an invisible 56.dp square over that
  header; putting something visible in it is what made the overlap show up.
- It then painted a **flat grey box** across the map's corner. This app has no `MaterialTheme`, so
  `LocalIndication` falls back to Compose's debug indication — and an affordance whose entire design
  is *not visible* must not paint.

**The batch headline said `Running baseline…`** — true until this session and false after it. It
reads the arm now.

---

## 4 · Both covered states were saying the wrong thing

### The hint did not name what it was offering (user, playtest)

Every covered bubble said *"tap to look closer"*. Right for a photograph, wrong for the unit rung's
flag. `PhotoCover` decides the noun in `commonMain` for `RungKind.huntingQuestion`'s reason (S114):
the channel degrades `P41 → P94 → P158`, and a per-platform mapping is a second chance to call a coat
of arms a flag. `PICTURE` is the fallback so an unrecognised property cannot.

### The mask drew as a hard black bar

Ported from iOS as the **meaning**, not the drawing (S114). Solid `███` reads as damage, which is the
impression the mask exists to avoid — the entire point of covering rather than excising is that the
sentence survives. iOS frosts with a `GraphicsContext` blur; Compose gets a wider low-alpha halo,
because `Modifier.blur` is API 31+ and `BlurMaskFilter` is unreliable on a hardware-accelerated
canvas. The glyphs are **never painted** — the run is transparent and the pill replaces it, since a
translucent fill over a black bar shows the bar. The block is drawn over the run's own laid-out
bounds, so it still cannot leak the length of the answer.

### And the flag was not covered at all

`MaskedBubblePreview` renders the real Commons URL at `UNIT_IMAGE_BLUR_WIDTH`, and the South African
flag came back **unmistakable** — chevron, hoist triangle, all four colours — under a caption offering
to reveal it.

S126 set the width `64 → 12` so the source would carry barely more than its colour fields, with the
front-end's blur taking the shape away: *"neither alone was enough, and the width is the half that can
be decided here."* **Android had the width and none of the blur.** Colour survives any downscale —
S126's own stated reason the raster could never be the covering mechanism — so the cover did nothing
here, and a flag resolves the country outright. This is the session's arm finding one layer down: **a
constant tuned against a render only one front-end has.**

`Modifier.blur` at **42.dp**, matching iOS, applied to the covered raster rather than the sharp image
so the sharp bytes still never reach the device until the player asks. **The pre-31 hole is filled
rather than left silent**: `minSdk` is 26, so on 26–30 blur is a documented no-op, and the scrim
branches — `0.38` where the blur runs and it is frosting, `0.88` where it does not and it is the
entire cover. The old comment's fear does not apply and the code says why: below 31 the fallback
renders the 12-px thumbnail, not the photograph, because the covered source was never the sharp image.

**Tuned by looking, twice.** At 20.dp the chevron and dark hoist triangle still read; at 42.dp the
shape is gone.

---

## 5 · Verified against fixed content, because a draw override is exactly what a green build cannot see

S126 shipped two UI changes that compiled, passed 791 tests and altered nothing on screen. A covered
term appears in **3 of 12** played games at ~7 minutes each on emulator CPU, so watching for one is a
wait with no bound rather than a check.

`MaskedBubblePreview` is fixed input at the top of dev tools — a covered bubble, an uncovered one, and
a covered flag — **built by the real `maskForbidden` rather than typed**, so it cannot keep rendering
happily after the policy stops producing a block.

**A test had to be rewritten because it asserted something false.** `ChatThreadView.swift` gives two
reasons for matching on the glyph rather than on `MASK_BLOCK`. The second holds. The first — *"an
adjacent pair of covered phrases still reads as one run"* — describes a case the policy **cannot
produce**: `leakRegex` is word-boundary anchored, so `"RomeTurin"` masked with `Rome` and `Turin`
comes back untouched, **0 blocks, not 2**. The merge branch is defensive and the test says so.

---

## 6 · The two batches

Both `ladder`, arm `default`, fresh draws. **The models differ, so nothing below is a statement about
what Pip writes** — §3 of the kickoff named that confound before either was run.

| | iOS · Apple · n=10 | Android · Bonsai · **n=9 (SHORT)** |
|---|---|---|
| pre-generated | 35/36 | 34/35 |
| named nothing (kept after retry) | 7 | 5 |
| clues dropped | 1 | 2 |
| why they dropped | **1 LEAKED→LEAKED** | **2 LEAKED→LEAKED** |
| retried and served | 17 | 6 |
| pins refused | 0 | 2 |
| wrong-country pins | 4 of 58 | 7 of 57 |
| TOWN bands | B:5 H:5 W:12 L:3 | B:5 H:6 W:9 L:2 |
| REGION rung reached | n=3 | n=8 |

The band scale spreads on both, and **every wrong-country pin on both was voiced at `COUNTRY`**, so
the S95 routing holds on Bonsai too. Android's pre-generation works: `served without a wait 19/35`,
median 0.0 s, against the S97 baseline of `0/22, median 33 s`.

### Prereg row 4 is still UNREAD, and this pair cannot read it

S127 left *Apple vs Bonsai, per outcome* as S128's first row, and the prediction was that llama.cpp
has no locale guard so Bonsai throws none of these. **Bonsai threw none — and so did Apple.** Zero
`unsupportedLanguageOrLocale`, zero guardrail violations, zero blanks, on both sides. Every drop on
both platforms was `LEAKED→LEAKED` (`Peruvian`; `Boston`, `Central`).

That is **a null on a cell nobody visited**, not an answer. S127's refusals clustered on Košice and
Tykocin, and neither draw contained a Slavic-Latin-script anchor. Kazincbarcika came closest and
played through cleanly. **The row needs a draw that contains the anchor type.**

### The Android batch is 9 of 10 and it was my monitor's fault

I keyed completion on *games started* plus a quiet record count. Mangshi was game 10: it had started,
satisfying the first half, and had not written yet, so the count sat still. The monitor fired, I
pulled and cleared, and then force-stopped it mid-game for the install.

`run_ios_arm.sh` documents this exact trap — *"this polled for 'record count held steady' and it
silently truncated an arm to 3 of 20 games… a batch is done when every anchor has produced either a
record or a failure."* **The condition must key on what is written, not what is started.**

Records in `docs/test-results/session-128/`, which is **gitignored** — so this file is the read.

---

## 7 · Housekeeping, and two doc/value disagreements found in passing

- `ChatThread.kt` said *"API 31+ against `minSdk = 24`"*. **`minSdk` is 26.**
- `UNIT_IMAGE_BLUR_WIDTH`'s KDoc argues its way to *"24 px is chosen"* and the constant is **12**.

Neither changes a result. Both are the same shape as the rule this project already has about doc
comments describing mechanisms that do not exist (S126) — here the prose and the value simply drifted
apart, and a reader trusting either would be wrong about the other.

---

## 8 · The context budget — measured, and the copy test run

S128's kickoff asked for the **number** to be re-opened rather than the prose cut, and recorded
against S127 that its own kickoff reported the size from memory and was wrong by 30%. Measured:

| | bytes |
|---|---|
| `CLAUDE.md` **as found** | 43,157 |
| the `@`-imported S128 kickoff | 6,789 |
| **controlled, as found** | **≈ 48.8 KB** against a ≈ 40 KB target |
| `CLAUDE.md` **after this close** (state swap + 6 new triggers) | 44,323 |
| the `@`-imported S129 kickoff | 6,740 |
| **controlled, after** | **≈ 49.9 KB** |
| `MEMORY.md` (watched, not capped) | 7,077 |

*(Both rows are here on purpose: the close itself adds bytes, and a budget measured only before
its own session's additions is the S127 mistake — reporting a size that was never the size.)*

**The real test — *is any section a copy?* — passes.** No section of CLAUDE.md duplicates a file that
exists; the standing rules are one line plus a citation with derivations in `lessons.md`, and the
lookup tables are unloaded. The overage is the accumulator working as designed: the target was set at
S106 with **83** rules and there are now **~155**.

**Recommendation carried to S129: raise the number to ≈ 50 KB for the controlled half rather than cut,
and keep the copy test as the gate.** Cutting rules to hit 40 KB would strip the trailing clause that
makes a trigger recognisable, which is the thing S120 explicitly declined to do.

---

## 9 · What this session is evidence for

**A default that is correct in isolation is a decision nobody made at the call site.** `ArmRails()`
being byte-exact with S111 is a real design property and the reason the parameter has a default at
all. It is also why nothing flagged Android taking it for seven sessions. The fix was not to remove
the default — that would break the stated guarantee — but to make the **call site** state its arm and
to make that assertable.

**And an audit can name a real gap with the wrong cause.** Three of the kickoff's four rows described
a genuine player-visible defect and attributed it to a missing render. The renders were all present.
Had the session started by writing them, it would have shipped duplicate code and left the arm wrong.
Running the app first is what separated the symptom from the cause — the kickoff's own step zero, and
the reason it was there.
