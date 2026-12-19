package com.niteshkumarjha.apps.miniai.domain.repositories

import com.niteshkumarjha.apps.miniai.domain.models.AiModelMetadata
import kotlinx.coroutines.flow.Flow
import java.io.File

interface ModelRepository {
    fun getInstalledModels(): Flow<List<AiModelMetadata>>
    fun getActiveModel(): Flow<AiModelMetadata?>
    suspend fun getModelById(modelId: String): AiModelMetadata?
    suspend fun activateModel(modelId: String): Result<Unit>
    suspend fun deactivateModel(modelId: String): Result<Unit>
    suspend fun importModel(metadataJson: String, modelBytes: ByteArray): Result<AiModelMetadata>
    suspend fun deleteModel(modelId: String): Result<Unit>
    suspend fun getModelFile(metadata: AiModelMetadata): File?
    suspend fun initializeBundledModel(): Result<AiModelMetadata>
}
