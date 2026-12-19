package com.niteshkumarjha.apps.miniai.data.repository

import com.google.gson.Gson
import com.niteshkumarjha.apps.miniai.data.database.ExperimentDao
import com.niteshkumarjha.apps.miniai.data.database.ExperimentEntity
import com.niteshkumarjha.apps.miniai.domain.models.ExperimentRecord
import com.niteshkumarjha.apps.miniai.domain.repositories.ExperimentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExperimentRepositoryImpl(
    private val experimentDao: ExperimentDao,
    private val gson: Gson = Gson()
) : ExperimentRepository {

    override fun getAllExperiments(): Flow<List<ExperimentRecord>> {
        return experimentDao.getAllExperiments().map { list ->
            list.map { it.toDomain(gson) }
        }
    }

    override fun getExperimentsForModel(modelId: String): Flow<List<ExperimentRecord>> {
        return experimentDao.getExperimentsForModel(modelId).map { list ->
            list.map { it.toDomain(gson) }
        }
    }

    override suspend fun getExperimentById(id: Long): ExperimentRecord? = withContext(Dispatchers.IO) {
        experimentDao.getExperimentById(id)?.toDomain(gson)
    }

    override suspend fun saveExperiment(experiment: ExperimentRecord): Long = withContext(Dispatchers.IO) {
        experimentDao.insertExperiment(ExperimentEntity.fromDomain(experiment, gson))
    }

    override suspend fun deleteExperiment(id: Long) = withContext(Dispatchers.IO) {
        experimentDao.deleteExperiment(id)
    }

    override suspend fun clearHistory() = withContext(Dispatchers.IO) {
        experimentDao.clearAll()
    }

    override suspend fun getTotalExperimentCount(): Int = withContext(Dispatchers.IO) {
        experimentDao.getCount()
    }

    override suspend fun exportHistoryToCsv(): String = withContext(Dispatchers.IO) {
        val list = experimentDao.getAllExperimentsSnapshot()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        val builder = StringBuilder()
        builder.append("ID,Model ID,Model Name,Model Version,Inputs,Prediction,Expected Output,Absolute Error,Duration (ms),Timestamp\n")

        for (exp in list) {
            val record = exp.toDomain(gson)
            val formattedDate = dateFormat.format(Date(record.timestamp))
            val inputsStr = record.inputValues.joinToString(";")
            val expectedStr = record.expectedOutput?.toString() ?: ""
            val errorStr = record.absoluteError?.toString() ?: ""

            builder.append("${record.id},\"${record.modelId}\",\"${record.modelName}\",\"${record.modelVersion}\",\"$inputsStr\",${record.prediction},$expectedStr,$errorStr,${record.executionDurationMs},\"$formattedDate\"\n")
        }

        builder.toString()
    }
}
