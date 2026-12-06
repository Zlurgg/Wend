package uk.co.zlurgg.harness

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Shared batch-result building blocks used by the live runners (TwoStageOpenerRunner,
// GatedClueCellRunner). The historical BatchResult / BatchSample / MatrixSpec types
// belonged to the deleted BatchRunner and went with it in Session 13.0.

@Serializable
data class SamplerInfo(
    @SerialName("top_k") val topK: Int,
    @SerialName("top_p") val topP: Double,
    val temperature: Double,
    @SerialName("seed_strategy") val seedStrategy: String,
)

@Serializable
data class DeviceInfo(
    val model: String,
    val build: String,
    val abi: String,
    @SerialName("android_version") val androidVersion: String,
)

@Serializable
data class ModelInfo(
    val name: String,
    @SerialName("file_path") val filePath: String,
    val backend: String,
    /**
     * S110 — the generator's own version string, for a model we do not ship.
     *
     * Bonsai needs no such field: the GGUF is a fixed file and [filePath] identifies it. A PLATFORM
     * model has neither property — AICore keeps Gemini Nano up to date on Google's schedule, so the
     * arm can change underneath a comparison without the record showing it, and every number this
     * bench carries across sessions assumes a fixed generator (S109). Null for Bonsai, and for every
     * record written before this field existed.
     */
    @SerialName("model_version") val modelVersion: String? = null,
)

@Serializable
data class JitteredCoord(val lat: Double, val lng: Double)

@Serializable
data class SampleError(val stage: String, val message: String)

// S111 — public, unlike the other symbols S111 widened, which went back to `internal` when
// `GameSession` moved into this module. This one stays: `WendApplication` decodes a probe result
// with it and lives in `androidApp`, on the far side of the module boundary.
val BatchJson: Json = Json {
    prettyPrint = true
    encodeDefaults = true
}
