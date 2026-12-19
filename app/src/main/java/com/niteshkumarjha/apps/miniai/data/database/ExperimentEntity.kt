package com.niteshkumarjha.apps.miniai.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.niteshkumarjha.apps.miniai.domain.models.ExperimentRecord

@Entity(tableName = "experiments")
data class ExperimentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val modelId: String,
    val modelName: String,
    val modelVersion: String,
    val inputValuesJson: String,
    val prediction: Float,
    val expectedOutput: Float?,
    val absoluteError: Float?,
    val executionDurationMs: Double,
    val timestamp: Long
) {
    fun toDomain(gson: Gson): ExperimentRecord {
        val type = object : TypeToken<List<Float>>() {}.type
        val inputs: List<Float> = gson.fromJson(inputValuesJson, type) ?: emptyList()
        return ExperimentRecord(
            id = id,
            modelId = modelId,
            modelName = modelName,
            modelVersion = modelVersion,
            inputValues = inputs,
            prediction = prediction,
            expectedOutput = expectedOutput,
            absoluteError = absoluteError,
            executionDurationMs = executionDurationMs,
            timestamp = timestamp
        )
    }

    companion object {
        fun fromDomain(domain: ExperimentRecord, gson: Gson): ExperimentEntity {
            return ExperimentEntity(
                id = domain.id,
                modelId = domain.modelId,
                modelName = domain.modelName,
                modelVersion = domain.modelVersion,
                inputValuesJson = gson.toJson(domain.inputValues),
                prediction = domain.prediction,
                expectedOutput = domain.expectedOutput,
                absoluteError = domain.absoluteError,
                executionDurationMs = domain.executionDurationMs,
                timestamp = domain.timestamp
            )
        }
    }
}
