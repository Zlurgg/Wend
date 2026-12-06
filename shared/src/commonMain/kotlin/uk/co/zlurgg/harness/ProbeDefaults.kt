package uk.co.zlurgg.harness

// S80 — what survives of the harness defaults. `SamplerBase`/`DEFAULT_SAMPLER_BASE` went with
// LiteRT: they wrapped its `SamplerConfig`, and the app now has exactly one sampler, locked in
// `BonsaiNarrator` at the values every Bonsai scaffold was tuned against (temp 0.5 / top_p 0.9 /
// top_k 20 / min_p 0). The 0.8 default here was an E2B sweep result and does not transfer.

data class BatchProgress(
    val sampleIndex: Int,   // 0-based; -1 before anything starts
    val totalSamples: Int,
    val stage: String,
)
