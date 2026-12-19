package com.niteshkumarjha.apps.miniai.domain.models

data class ExperimentRecord(
    val id: Long = 0L,
    val modelId: String,
    val modelName: String,
    val modelVersion: String,
    val inputValues: List<Float>,
    val prediction: Float,
    val expectedOutput: Float? = null,
    val absoluteError: Float? = null,
    val executionDurationMs: Double,
    val timestamp: Long = System.currentTimeMillis()
)
