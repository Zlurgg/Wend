# S122 · leak-severity pass — n=30, paired, seeded

Two arms over one fresh 30-anchor draw ([`ab-anchors.json`](ab-anchors.json)), with the fetch frozen
([`itinerary-context.json`](itinerary-context.json)) so the arms differ by the gate alone.

| dir | arm | rails |
|---|---|---|
| [`arm-seeded-rotate-no-short-note`](arm-seeded-rotate-no-short-note) | control | `DEFAULT` + `deterministicSeed` |
| [`arm-seeded-rotate-leakrank`](arm-seeded-rotate-leakrank) | test | the same + `leakSeverityGate` |

**The read: [`../leak-read.md`](../leak-read.md). The rows were pre-registered in
[`../leak-prereg.md`](../leak-prereg.md) before this ran.**

Raw: [`compare_arms.txt`](compare_arms.txt) · [`leak-severity-ab.txt`](leak-severity-ab.txt) ·
[`read_quality.txt`](read_quality.txt) · [`retry_rescue.txt`](retry_rescue.txt)

**Headline:** control row PASSES (15/15 non-leaking openers byte-identical, 26/30 overall), the arm
switches **4** games, `town` leaks **5 → 5**, and the whole counter cost is one already-broken game.
