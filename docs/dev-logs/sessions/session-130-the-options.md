# S130 — THE OPTIONS SESSION: THE GAME GOES UP BEFORE THE APP

> **A decisions session. No code, no batch, no measurement.** Step zero checked four external facts
> (2026-10-28); two of them had moved. The user then chose a route that is narrower than any single
> option on the kickoff's list: **test the game, not the app**, on the cheapest surface that can do it.

---

## 0 · Step zero — the four external facts (checked 2026-10-28)

| # | fact | now | what it changed |
|---|---|---|---|
| 1 | **Android built-in model** (ML Kit GenAI Prompt API) | **Beta**; the official list is broad (Pixel 9/10/11, Galaxy S26, OnePlus 13, …) across nano-v2/v3/v4. **Inference only while the app is the top FOREGROUND app** — a foreground service gets `BACKGROUND_USE_BLOCKED` — plus a per-app inference quota and a daily battery quota. | Still not our route. S109's *generated overnight* store cannot run on it at all, and our handset (a OnePlus 12) is not verified. |
| 2 | **Apple's cloud model (PCC)** | **Open to third-party apps** in iOS 27: free for Small Business Program members with <2M downloads, **plus an entitlement requested by form**. Metered per user against their own iCloud daily limit; App Store/TestFlight/ad-hoc builds only; Apple Intelligence regions/devices; *"expanded access… for a fee in the future"*. | O7 stopped being *blocked* and became *£99/yr + a form*. The toolchain (Xcode 27) was already installed at S129. **Parked anyway — see §1.** |
| 3 | **Distribution** | Apple $99/yr. Google Play **$25 once**. Google's **sideload developer verification** (ID + fee, even for an APK outside Play) is reported enforced in four countries from Sept 2026 and **globally in 2027**; a hobbyist tier covers ≤20 devices. | The *free APK from a GitHub release* route has about a year. The user already holds a Play account. |
| 4 | **CC BY-SA on generated text** | No authoritative Wikimedia ruling on model output. | Not a blocker. Attribute, and license any hosted game files CC BY-SA ourselves — costless. |

Sources: [ML Kit GenAI](https://developers.google.com/ml-kit/genai) ·
[Apple — What's New in iOS](https://developer.apple.com/ios/whats-new/) ·
[Apple — Private Cloud Compute](https://developer.apple.com/private-cloud-compute/) ·
[Keep Android Open](https://en.wikipedia.org/wiki/Keep_Android_Open) ·
[SC World](https://www.scworld.com/brief/googles-android-developer-registration-plan-faces-opposition) ·
[Wikiversity AI policy](https://en.wikiversity.org/wiki/Wikiversity:Artificial_intelligence).
The 2026-06 PCC note ([`afm-pcc-access-requirements`](../../notes/afm-pcc-access-requirements.md))
was right on every requirement; only the toolchain row has changed since.

## 1 · The decisions (user)

1. **Destination: O4 first — hosted, pre-generated games.** O7 (PCC) is the later iOS route *if
   ever*. **This reverses S109's *unique per user, device-driven* decision**, recorded here as the
   kickoff required; S109's cost (no shareable score) becomes O4's gain.
2. **The first build is a WEB PROTOTYPE, not an app: GitHub Pages, 10 "daily" games**, played by
   people who do not know the answers. It is the fun test the whole project has never run, and it
   doubles as the public demo of the game component — *"two birds, one stone"* (user).
3. **A SMALL SEPARATE PUBLIC REPO, not `Zlurgg/Wend`.** `Wend` is private and stays private: Pages on
   a private repo needs GitHub Pro, and — the user's reason — **the public repo is how the work is
   shown without giving away the method.** It is also the likely home of the blog version (O1).
4. **No spending. Apple is parked**: *"I don't think the product idea is novel / good enough that it
   warrants spending just to test it"* (user). **If an app follows the fun test, it is Android.**
5. **The bench stops.** No new instruments, rails or readers. [`carried.md`](../../notes/carried.md)
   is now a list of open questions for the write-up, not a to-do list. The one exception proposed
   (Apple timed on a real phone) fell with Apple parked — **every Apple speed figure stays labelled
   *simulator*.**

## 2 · What was proposed, and by whom

| proposal | whose | outcome |
|---|---|---|
| Hosted daily game, static JSON on a CDN, weekly PR as the human quality gate | user (O4, S129) | **adopted as the destination** |
| Bench stops except one phone run; `carried.md` frozen | mine | adopted; the phone run fell with Apple |
| Write-up (O1) runs in parallel, not last | mine | not taken up this session — **open** |
| O7 as the iOS upgrade path and a cheap "does a bigger model fix it" measurement | mine | parked (no Apple spend) |
| Test the game before the app: a throwaway web page, ~10 games, strangers play | mine | **adopted, and the user made it the whole next step** |
| Host on the Wend GitHub | user | → a separate public repo once `Wend` turned out private |
| Public repo as the shop window, method stays private | user | adopted |

## 3 · Hosting — the costs, as answered in-session

Everything the prototype needs is free at our size: one static page, ~3 KB of JSON per game, and the
map the app already uses — **OpenFreeMap** (`tiles.openfreemap.org/styles/liberty`, no key) via
MapLibre GL JS. Photos hotlink from Wikimedia Commons with attribution. GitHub Pages is £0 on a public
repo. **The real costs are not hosting:** the answers sit in the page source (accepted — Wordle made
the same trade; hiding them needs a server); the 10 games' generation (done in-session by a strong
model over the pipeline's real fetched data, so no API spend); and attribution.

## 4 · What stops

S129 named the drift: *deferring the write-up while extending instruments*. **What stops is the
bench.** **And the write-up was scheduled at the very end (user): the public site is BOTH the blog and the
demo** — games first so testers are unspoiled, then the write-up, carrying their results. That
closes the gap the last drift came through.

**Not done at S129's close:** S129 wrote no session file and no arc-map row; its kickoff for S130 is
the only record of its assessment.
