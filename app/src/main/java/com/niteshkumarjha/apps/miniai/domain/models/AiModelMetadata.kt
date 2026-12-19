package com.niteshkumarjha.apps.miniai.domain.models

data class AiModelMetadata(
    val modelId: String,
    val modelName: String,
    val version: String,
    val framework: String,
    val format: String,
    val architecture: String,
    val operation: String,
    val inputCount: Int,
    val outputCount: Int,
    val trainedEpochs: Int,
    val trainingSamples: Int,
    val testMae: Double,
    val createdAt: String,
    val modelFile: String,
    val sha256: String,
    val fileSize: Long = 0L,
    val installedAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = false
)
