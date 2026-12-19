package com.niteshkumarjha.apps.miniai.domain.repositories

import com.niteshkumarjha.apps.miniai.domain.models.ExperimentRecord
import kotlinx.coroutines.flow.Flow

interface ExperimentRepository {
    fun getAllExperiments(): Flow<List<ExperimentRecord>>
    fun getExperimentsForModel(modelId: String): Flow<List<ExperimentRecord>>
    suspend fun getExperimentById(id: Long): ExperimentRecord?
    suspend fun saveExperiment(experiment: ExperimentRecord): Long
    suspend fun deleteExperiment(id: Long)
    suspend fun clearHistory()
    suspend fun exportHistoryToCsv(): String
    suspend fun getTotalExperimentCount(): Int
}
