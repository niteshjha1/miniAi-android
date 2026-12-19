package com.niteshkumarjha.apps.miniai.data.repository

import android.content.Context
import com.google.gson.Gson
import com.niteshkumarjha.apps.miniai.data.database.AiModelDao
import com.niteshkumarjha.apps.miniai.data.database.AiModelEntity
import com.niteshkumarjha.apps.miniai.data.model.MetadataDto
import com.niteshkumarjha.apps.miniai.domain.models.AiModelMetadata
import com.niteshkumarjha.apps.miniai.domain.repositories.ModelRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.security.MessageDigest

class ModelRepositoryImpl(
    private val context: Context,
    private val modelDao: AiModelDao,
    private val gson: Gson = Gson()
) : ModelRepository {

    private val modelsDir: File by lazy {
        File(context.filesDir, "models").also { if (!it.exists()) it.mkdirs() }
    }

    override fun getInstalledModels(): Flow<List<AiModelMetadata>> {
        return modelDao.getAllModels().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getActiveModel(): Flow<AiModelMetadata?> {
        return modelDao.getActiveModel().map { it?.toDomain() }
    }

    override suspend fun getModelById(modelId: String): AiModelMetadata? = withContext(Dispatchers.IO) {
        modelDao.getModelById(modelId)?.toDomain()
    }

    override suspend fun activateModel(modelId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val model = modelDao.getModelById(modelId)
                ?: throw IllegalArgumentException("Model with id '$modelId' not found.")
            val modelFile = getModelFile(model.toDomain())
            if (modelFile == null || !modelFile.exists()) {
                throw IllegalStateException("Model binary file not found at ${modelFile?.absolutePath}")
            }
            modelDao.deactivateAllModels()
            modelDao.activateModel(modelId)
            Timber.i("Activated model: ${model.modelName} (id: $modelId)")
        }
    }

    override suspend fun deactivateModel(modelId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            modelDao.deactivateModel(modelId)
            Timber.i("Deactivated model: $modelId")
        }
    }

    override suspend fun importModel(metadataJson: String, modelBytes: ByteArray): Result<AiModelMetadata> = withContext(Dispatchers.IO) {
        runCatching {
            val dto = gson.fromJson(metadataJson, MetadataDto::class.java)
                ?: throw IllegalArgumentException("Invalid metadata JSON format")

            // Verify sha256 if provided
            val computedSha256 = calculateSha256(modelBytes)
            if (dto.sha256.isNotBlank() && !dto.sha256.equals(computedSha256, ignoreCase = true)) {
                Timber.w("SHA256 mismatch! Metadata: ${dto.sha256}, Computed: $computedSha256")
            }

            // Save model file in internal storage
            val targetFileName = "${dto.modelId}_v${dto.version}.onnx"
            val targetFile = File(modelsDir, targetFileName)
            targetFile.writeBytes(modelBytes)

            val domainModel = dto.toDomain(
                fileSize = targetFile.length(),
                installedAt = System.currentTimeMillis(),
                isActive = false
            ).copy(modelFile = targetFileName, sha256 = computedSha256)

            modelDao.insertModel(AiModelEntity.fromDomain(domainModel))
            Timber.i("Imported model successfully: ${domainModel.modelName} (version: ${domainModel.version})")
            domainModel
        }
    }

    override suspend fun deleteModel(modelId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val existingModel = modelDao.getModelById(modelId)
                ?: throw IllegalArgumentException("Model not found")

            if (existingModel.isActive) {
                throw IllegalStateException("Cannot delete model '$modelId' because it is currently active.")
            }

            val deletedCount = modelDao.deleteModel(modelId)
            if (deletedCount > 0) {
                val file = File(modelsDir, existingModel.modelFile)
                if (file.exists()) {
                    file.delete()
                }
                Timber.i("Deleted model $modelId and its weight file.")
            } else {
                throw IllegalStateException("Failed to delete model from database.")
            }
        }
    }

    override suspend fun getModelFile(metadata: AiModelMetadata): File? = withContext(Dispatchers.IO) {
        val file = File(modelsDir, metadata.modelFile)
        if (file.exists()) {
            file
        } else {
            // Check if file is bundled in assets
            val assetPath = "models/${metadata.modelFile}"
            if (assetExists(assetPath)) {
                copyAssetToFile(assetPath, file)
                file
            } else {
                val altAssetPath = "model/${metadata.modelFile}"
                if (assetExists(altAssetPath)) {
                    copyAssetToFile(altAssetPath, file)
                    file
                } else null
            }
        }
    }

    override suspend fun initializeBundledModel(): Result<AiModelMetadata> = withContext(Dispatchers.IO) {
        runCatching {
            val assetPath = "models/addition_model.onnx"
            val jsonPath = "models/addition_model.json"

            val jsonContent = readAssetString(jsonPath)
                ?: readAssetString("model/addition_model.json")
                ?: throw IllegalStateException("Bundled metadata file not found in assets.")

            val dto = gson.fromJson(jsonContent, MetadataDto::class.java)

            val existing = modelDao.getModelById(dto.modelId)
            if (existing != null) {
                // Ensure model file is copied to internal storage
                val targetFile = File(modelsDir, existing.modelFile)
                if (!targetFile.exists()) {
                    copyAssetToFile(assetPath, targetFile)
                }
                return@runCatching existing.toDomain()
            }

            // Copy ONNX file to internal storage
            val targetFileName = "${dto.modelId}_v${dto.version}.onnx"
            val targetFile = File(modelsDir, targetFileName)

            val modelBytes = readAssetBytes(assetPath)
                ?: readAssetBytes("model/addition_model.onnx")
                ?: throw IllegalStateException("Bundled ONNX model file not found in assets.")

            targetFile.writeBytes(modelBytes)

            val computedSha = calculateSha256(modelBytes)
            val defaultModel = dto.toDomain(
                fileSize = targetFile.length(),
                installedAt = System.currentTimeMillis(),
                isActive = true
            ).copy(modelFile = targetFileName, sha256 = computedSha)

            modelDao.deactivateAllModels()
            modelDao.insertModel(AiModelEntity.fromDomain(defaultModel))
            Timber.i("Initialized bundled model: ${defaultModel.modelName} as active model.")
            defaultModel
        }
    }

    private fun calculateSha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(bytes)
        return hash.joinToString("") { "%02x".format(it) }
    }

    private fun assetExists(path: String): Boolean {
        return try {
            context.assets.open(path).use { true }
        } catch (e: Exception) {
            false
        }
    }

    private fun readAssetString(path: String): String? {
        return try {
            context.assets.open(path).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            null
        }
    }

    private fun readAssetBytes(path: String): ByteArray? {
        return try {
            context.assets.open(path).use { it.readBytes() }
        } catch (e: Exception) {
            null
        }
    }

    private fun copyAssetToFile(assetPath: String, targetFile: File) {
        context.assets.open(assetPath).use { input ->
            targetFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
}
