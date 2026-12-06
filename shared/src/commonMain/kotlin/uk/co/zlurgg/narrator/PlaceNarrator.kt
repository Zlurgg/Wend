package uk.co.zlurgg.narrator

/**
 * S80 Phase 0 — the narrator seam.
 *
 * The bench game generated through [uk.co.zlurgg.harness.GemmaEngine] (LiteRT-LM / Gemma-4-E2B).
 * The model decision is Bonsai-4B-Q1_0 on mainline llama.cpp (S74 GO), and every tuned scaffold
 * from S76–S79 was tuned on Bonsai, so the game has to run on it before the ladder can be built or
 * read (docs/plans/test-2-ladder-build.md, Phase 0).
 *
 * This is the same shape Track-B will use — one interface, three generation SURFACES — so the
 * shapes get exercised on the bench first. Three methods rather than one `generate` because the
 * surfaces differ in generation *policy*, not just in prompt: an opener is ~400 tokens and worth
 * several attempts, a verdict is one line, a clue is a sentence or two. That policy is the
 * narrator's business, not the caller's.
 *
 * Bench engineering bar ([[feedback-engineering-bar]]) — no asset packs, no `expect/actual`, no
 * product scaffolding. Track-B adds the `expect/actual` load path (JNI Android / Swift iOS).
 */
/**
 * S112 — **the per-surface generation budgets, in `commonMain` because they are a property of the
 * GAME's surfaces, not of any one model.**
 *
 * They lived in `BonsaiNarrator` and were therefore invisible to the iOS arm, which set no cap at
 * all. That is not a rail difference — it is the arms being **unmatched on generation policy**, the
 * one axis the seam's own doc says is the narrator's business, and it cost S111 two of ten games:
 *
 *  - Bilbao and Washington, D.C./Shaw failed with `CONTEXT WINDOW EXCEEDED` at **4,089 and 4,090
 *    tokens against a 4,096 ceiling**, after **38 seconds** — five times a normal generation. Two
 *    independent anchors landing six tokens under the cap is not two big prompts; it is the context
 *    filling up. Their prompts were **7,150 and 6,485 chars**, both SMALLER than the 8,416-char
 *    Miryang prompt that played fine.
 *  - So the failure is a **runaway generation**, and the uncapped arm had nothing to stop it. Bonsai
 *    hit the identical wall in S89 and was given a cap; Apple was never given one.
 *
 * The kickoff read those two failures as the tuned feed overflowing at the top tail and planned to
 * cut `MAX_LISTING_CANDIDATES`. The measurement says the feed was never the cause
 * ([[feedback-no-change-on-one-finding]] cuts both ways — do not subtract on a diagnosis either).
 *
 * **Matching these is harness alignment, not rail porting.** The rails are what an arm subtracts;
 * generation policy is what both arms must share or the comparison measures the harness.
 */
object NarratorBudgets {
    /** Pip's day writeup. Matches the host harness `tune_opener_v5`. */
    const val OPENER_MAX_TOKENS = 400

    /** One warmer/colder line. */
    const val VERDICT_MAX_TOKENS = 120

    /** A sentence or two — `read_clues.py MAX_TOKENS = 200`. */
    const val CLUE_MAX_TOKENS = 200

    // ── S112 — the cap a PLATFORM model gets, which is NOT Bonsai's ───────────────────────────────
    //
    // **The correction the S112 run forced.** Matching Apple to [OPENER_MAX_TOKENS] fixed the two
    // runaway games, and then the 20-anchor baseline showed what it cost: **3 of 20 openers cut off
    // mid-sentence** at the cap (319w, 320w, 315w). 400 tokens is a BONSAI number — it comes from the
    // host harness that tuned a model whose failure mode is florid-and-won't-stop (S70) — and
    // imposing it on a model without that failure mode is the exact thing this arm exists not to do
    // ([[feedback-subtract-dont-port-for-new-model]]; user, S112: *"we don't want to limit the
    // foundational model by giving it the same rules as the bonsai that are there to help bonsai"*).
    //
    // But **a cap is still needed**, because with none at all the model does not stop: Bilbao and
    // Washington, D.C./Shaw filled the context to 4,089 and 4,090 tokens and produced no game.
    //
    // So the cap's JOB CHANGES. It is not a length instruction; it is the last thing between a
    // runaway and a lost game. That makes the right value *as much as the window can give*, not a
    // number carried from another model — and the window can give a lot: real prompts run 1,300–2,100
    // tokens against a 4,096 window, so the honest cap is 4–6× Bonsai's.
    //
    // **The tokens-per-char figure is measured, not assumed:** 7,384 chars = 1,768 tokens (S110's
    // captured prompt) and 17,334 chars ≈ 4,096 tokens (S112's window probe) — 4.18 and 4.23. The
    // divisor below is deliberately **3.0**, well under both, because the estimate must never
    // UNDER-count: an under-count sets too generous a cap and the runaway comes back. The cost of
    // erring the other way is a cap that is merely large instead of maximal.
    const val CONTEXT_WINDOW_TOKENS = 4096

    /** Conservative chars-per-token. Measured 4.18–4.23; 3.0 leaves room for a worse-tokenising feed. */
    const val CONSERVATIVE_CHARS_PER_TOKEN = 3.0

    /** Tokens held back from the estimate, for the chat template's own wrapping. */
    const val WINDOW_MARGIN_TOKENS = 128

    /**
     * The largest generation this prompt can be allowed without reaching the context wall.
     *
     * Floors at [OPENER_MAX_TOKENS] so a pathological prompt still gets a usable generation rather
     * than a one-word one — at that point the game is likely lost either way, and a floor keeps the
     * failure legible as *"the prompt was too big"* rather than as *"the model wrote nothing"*.
     */
    fun headroomCap(promptChars: Int): Int {
        val promptTokens = (promptChars / CONSERVATIVE_CHARS_PER_TOKEN).toInt()
        val room = CONTEXT_WINDOW_TOKENS - promptTokens - WINDOW_MARGIN_TOKENS
        return if (room < OPENER_MAX_TOKENS) OPENER_MAX_TOKENS else room
    }
}

interface PlaceNarrator {

    /** The compute backend actually in use, e.g. `GPU/OpenCL Adreno (TM) 750`. Goes in the record. */
    val backend: String

    /**
     * S110 — the generator's identity, for the record.
     *
     * These were a constant and a constructor parameter on [uk.co.zlurgg.game.GameSession] while
     * there was only one narrator. With a second, that arrangement writes "Bonsai 4B Q1_0" onto a
     * record a DIFFERENT model generated — the arm silently mislabelled in the one field a reader
     * would trust to tell the arms apart. The generator names itself instead.
     */
    val modelName: String

    /** The weights on disk. Empty for a PLATFORM model, which has no file we ship or can point at. */
    val modelPath: String get() = ""

    /** The generator's own version, where it has one that can move underneath us. Null for a fixed file. */
    val modelVersion: String? get() = null

    /** Pip's day writeup. [seed] makes an attempt reproducible; callers vary it across attempts. */
    suspend fun opener(system: String, user: String, seed: Int): NarratorResult

    /** Pip's warmer/colder line on a missed guess — one sentence, geometry-fed. */
    suspend fun verdict(system: String, user: String, seed: Int): NarratorResult

    /** One narrowing clue. Phase 3 calls this per ladder rung. */
    suspend fun clue(system: String, user: String, seed: Int): NarratorResult

    /**
     * Best-effort interrupt of an in-flight generation, for game-end / Play-again.
     *
     * Not every backend can honour it: the S73 llama.cpp JNI runs its decode loop to completion
     * inside one native call, so [BonsaiNarrator] can only stop the *next* call. Coroutine
     * cancellation still abandons the result; the tokens are just spent. Callers must not assume
     * the model stopped, only that nothing further will be issued.
     */
    fun cancel()
}

/**
 * What one generation produced, plus what it cost. [tokensPerSec] is decode speed, -1 if unknown.
 *
 * S83 — [promptTokens] / [promptMs] carry the PREFILL half, which the seam used to drop on the floor.
 * S82 measured prefill at ~88% of CPU wall clock on a 1,401-token Kingston prompt (123 s of 140), so
 * the cost of the tuned feed is the session's headline measurement — and until now the only place
 * those numbers existed was one native `LOGi` per generation, which means pairing 20 interleaved
 * logcat lines back to their anchors by hand. A backend that can't report them leaves them at 0.
 */
data class NarratorResult(
    val text: String,
    val durationMs: Long,
    val tokensPerSec: Double,
    val promptTokens: Int = 0,
    val promptMs: Double = 0.0,
    val genTokens: Int = 0,
)
