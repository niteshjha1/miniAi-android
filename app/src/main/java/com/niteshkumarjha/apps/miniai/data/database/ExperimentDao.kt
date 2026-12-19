package com.niteshkumarjha.apps.miniai.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExperimentDao {
    @Query("SELECT * FROM experiments ORDER BY timestamp DESC")
    fun getAllExperiments(): Flow<List<ExperimentEntity>>

    @Query("SELECT * FROM experiments WHERE modelId = :modelId ORDER BY timestamp DESC")
    fun getExperimentsForModel(modelId: String): Flow<List<ExperimentEntity>>

    @Query("SELECT * FROM experiments WHERE id = :id LIMIT 1")
    suspend fun getExperimentById(id: Long): ExperimentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperiment(experiment: ExperimentEntity): Long

    @Query("DELETE FROM experiments WHERE id = :id")
    suspend fun deleteExperiment(id: Long)

    @Query("DELETE FROM experiments")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM experiments")
    suspend fun getCount(): Int

    @Query("SELECT * FROM experiments ORDER BY timestamp DESC")
    suspend fun getAllExperimentsSnapshot(): List<ExperimentEntity>
}
