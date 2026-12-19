package com.niteshkumarjha.apps.miniai.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AiModelDao {
    @Query("SELECT * FROM ai_models ORDER BY installedAt DESC")
    fun getAllModels(): Flow<List<AiModelEntity>>

    @Query("SELECT * FROM ai_models WHERE isActive = 1 LIMIT 1")
    fun getActiveModel(): Flow<AiModelEntity?>

    @Query("SELECT * FROM ai_models WHERE modelId = :modelId LIMIT 1")
    suspend fun getModelById(modelId: String): AiModelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModel(model: AiModelEntity)

    @Query("UPDATE ai_models SET isActive = 0")
    suspend fun deactivateAllModels()

    @Query("UPDATE ai_models SET isActive = 1 WHERE modelId = :modelId")
    suspend fun activateModel(modelId: String)

    @Query("UPDATE ai_models SET isActive = 0 WHERE modelId = :modelId")
    suspend fun deactivateModel(modelId: String)

    @Query("DELETE FROM ai_models WHERE modelId = :modelId AND isActive = 0")
    suspend fun deleteModel(modelId: String): Int
}
