package com.niteshkumarjha.apps.miniai.domain.interfaces

import java.io.File

interface InferenceEngine : AutoCloseable {
    suspend fun loadModel(modelFile: File): Result<Unit>
    suspend fun loadModelFromBytes(modelBytes: ByteArray): Result<Unit>
    suspend fun runInference(inputs: FloatArray): Result<FloatArray>
    fun isLoaded(): Boolean
    fun getLoadedModelInfo(): String?
}
