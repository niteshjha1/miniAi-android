package com.niteshkumarjha.apps.miniai.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.niteshkumarjha.apps.miniai.domain.models.AiModelMetadata

@Entity(tableName = "ai_models")
data class AiModelEntity(
    @PrimaryKey val modelId: String,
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
    val fileSize: Long,
    val installedAt: Long,
    val isActive: Boolean
) {
    fun toDomain(): AiModelMetadata {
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

    companion object {
        fun fromDomain(domain: AiModelMetadata): AiModelEntity {
            return AiModelEntity(
                modelId = domain.modelId,
                modelName = domain.modelName,
                version = domain.version,
                framework = domain.framework,
                format = domain.format,
                architecture = domain.architecture,
                operation = domain.operation,
                inputCount = domain.inputCount,
                outputCount = domain.outputCount,
                trainedEpochs = domain.trainedEpochs,
                trainingSamples = domain.trainingSamples,
                testMae = domain.testMae,
                createdAt = domain.createdAt,
                modelFile = domain.modelFile,
                sha256 = domain.sha256,
                fileSize = domain.fileSize,
                installedAt = domain.installedAt,
                isActive = domain.isActive
            )
        }
    }
}
