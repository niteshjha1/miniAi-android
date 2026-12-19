package com.niteshkumarjha.apps.miniai.domain.models

data class InferenceResult(
    val prediction: Float,
    val outputs: FloatArray,
    val expectedOutput: Float? = null,
    val absoluteError: Float? = null,
    val executionDurationMs: Double,
    val modelId: String,
    val modelName: String,
    val modelVersion: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as InferenceResult

        if (prediction != other.prediction) return false
        if (!outputs.contentEquals(other.outputs)) return false
        if (expectedOutput != other.expectedOutput) return false
        if (absoluteError != other.absoluteError) return false
        if (executionDurationMs != other.executionDurationMs) return false
        if (modelId != other.modelId) return false
        if (modelName != other.modelName) return false
        if (modelVersion != other.modelVersion) return false

        return true
    }

    override fun hashCode(): Int {
        var result = prediction.hashCode()
        result = 31 * result + outputs.contentHashCode()
        result = 31 * result + (expectedOutput?.hashCode() ?: 0)
        result = 31 * result + (absoluteError?.hashCode() ?: 0)
        result = 31 * result + executionDurationMs.hashCode()
        result = 31 * result + modelId.hashCode()
        result = 31 * result + modelName.hashCode()
        result = 31 * result + modelVersion.hashCode()
        return result
    }
}
