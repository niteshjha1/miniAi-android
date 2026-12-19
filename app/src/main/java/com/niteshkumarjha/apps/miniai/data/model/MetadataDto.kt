package com.niteshkumarjha.apps.miniai.data.model

import com.google.gson.annotations.SerializedName
import com.niteshkumarjha.apps.miniai.domain.models.AiModelMetadata

data class MetadataDto(
    @SerializedName("model_id") val modelId: String,
    @SerializedName("model_name") val modelName: String,
    @SerializedName("version") val version: String,
    @SerializedName("framework") val framework: String,
    @SerializedName("format") val format: String,
    @SerializedName("architecture") val architecture: String,
    @SerializedName("operation") val operation: String,
    @SerializedName("input_count") val inputCount: Int,
    @SerializedName("output_count") val outputCount: Int,
    @SerializedName("trained_epochs") val trainedEpochs: Int,
    @SerializedName("training_samples") val trainingSamples: Int,
    @SerializedName("test_mae") val testMae: Double,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("model_file") val modelFile: String,
    @SerializedName("sha256") val sha256: String
) {
    fun toDomain(fileSize: Long = 0L, installedAt: Long = System.currentTimeMillis(), isActive: Boolean = false): AiModelMetadata {
        return AiModelMetadata(
            modelId = modelId,
            modelName = modelName,
            version = version,
            framework = framework,
            format = format,
            architecture = architecture,
            operation = operation,
            inputCount = inputCount,
            outputCount = outputCount,
            trainedEpochs = trainedEpochs,
            trainingSamples = trainingSamples,
            testMae = testMae,
            createdAt = createdAt,
            modelFile = modelFile,
            sha256 = sha256,
            fileSize = fileSize,
            installedAt = installedAt,
            isActive = isActive
        )
    }
}
