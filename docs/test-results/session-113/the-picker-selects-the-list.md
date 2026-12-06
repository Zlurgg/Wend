# S113 — **the harness selects the failure it is measuring**

Four arms aimed at the model — two decoder dials, an angle rotation, a terminal event in the prompt —
and none moved the repetition rate. The fifth thing to look at was not the model.

## The pick key ranks by `named`, and `named` is maximised by the failure

`OpenerPickKey` (`GameSession.kt:3511`):

```kotlin
override fun compareTo(other: OpenerPickKey): Int = compareValuesBy(
    this, other,
    { it.clean }, { it.endsClean }, { it.named }, { -it.words },
)
```

**Repetition is not in the key.** The deciding term, once `clean` and `endsClean` tie, is `named` —
and across 68 recorded openers:

| | n | `named` median | range |
|---|---|---|---|
| **RUNAWAY openers** | 12 | **8.0** | 0–16 |
| everything else | 56 | **2.0** | 0–14 |

**A runaway names four times as many fed items as a normal opener**, because enumerating the menu is
exactly what it does. 6 of the 12 highest-`named` openers on record are runaways.

## So when the picker gets a choice, it takes the more repetitive one

43 games produced genuinely different text across attempts. Where repetition differed:

| | |
|---|---|
| picker kept the **MORE** repetitive attempt | **11** |
| picker kept the **LESS** repetitive attempt | **3** |
| tied | 29 |

Sign test **p = 0.057** — trending, not significant, and stated as such.

The individual cases are not ambiguous:

| anchor | KEPT | over |
|---|---|---|
| **Cape Town** | 426 w, n13, **rep ×12** | 144 w, n2, rep ×1 |
| **Chipping Norton** | 732 w, n14, **rep ×12** | 340 w, n9, rep ×1 |
| **Virgin Gorda** | 1,502 w, n16, **rep ×52** | 395 w, n10, rep ×3 |
| Yangon | 326 w, n14, rep ×2 | 151 w, n3, rep ×1 |
| Elsinore | 254 w, n7, rep ×2 | 77 w, n1, rep ×1 |

Cape Town is the cleanest: **a clean 144-word opener was discarded in favour of a 426-word one
repeating a line twelve times**, because the repetitive one named eleven more fed items.

This is not the picker preferring repetition — repetition is invisible to it. It is
[[feedback-list-vs-story-5050]] as a mechanism: **a rising `named` count is not just *able* to be a
loss, it is the term deciding the pick.**

## Why this could not be seen before this session

**Under greedy, every retry was byte-identical** (S111: 3 anchors, 7 attempts, 0 producing different
text). The picker was never given a choice, so it was never exercised — *check a control is
EXERCISED before reading it* (S106). S111 and S112 both recorded the retries as "inert" and moved on.

They were inert. **Turning them on is what revealed that the thing they feed is pointed the wrong
way**, and run 1's sampler is what turned them on. The two worst cases on the list — Cape Town and
Chipping Norton — are both from run 4, the last batch of the session.

There is a second-order version of the same point. `endsClean` sits *above* `named` in the key, and
under greedy a runaway always hit the cap and read `endsClean = false` — so **the key rejected
runaways for a reason that had nothing to do with repetition.** Sampling made runaways terminate
cleanly (run 1: 12/12 `ends_clean`), which removed the accidental guard and left `named` deciding.
**Fixing the truncation removed the only thing standing between the picker and the list.**

## What follows, and what does not

**This is a harness defect, not a model property**, and it belongs in the breakpoint map on the
harness side: a quality proxy built when the failure was *too little grounding* is inverted on a model
whose failure is *too much enumeration*.

It does **not** explain the whole 8% runaway rate — most runaways are single-attempt games the picker
never touched. The claim is narrower and testable: **the harness converts some good openers into bad
ones, and it is the only lever this session found that acts on the measured mechanism.**

The arm is built (`sampled-notloop`), left OFF, and pre-registered. It is not adopted here.
