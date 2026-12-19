package com.niteshkumarjha.apps.miniai.data.inference

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import com.niteshkumarjha.apps.miniai.domain.interfaces.InferenceEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.nio.FloatBuffer

class OnnxInferenceEngine : InferenceEngine {

    private var ortEnv: OrtEnvironment? = null
    private var ortSession: OrtSession? = null
    private var loadedModelPath: String? = null

    override suspend fun loadModel(modelFile: File): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            closeSessionOnly()
            val env = ortEnv ?: OrtEnvironment.getEnvironment().also { ortEnv = it }
            val sessionOptions = OrtSession.SessionOptions()
            val session = env.createSession(modelFile.absolutePath, sessionOptions)
            ortSession = session
            loadedModelPath = modelFile.name
            Timber.i("Successfully loaded ONNX model from file: ${modelFile.name}")
        }.onFailure { ex ->
            Timber.e(ex, "Failed to load ONNX model from file: ${modelFile.absolutePath}")
        }
    }

    override suspend fun loadModelFromBytes(modelBytes: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            closeSessionOnly()
            val env = ortEnv ?: OrtEnvironment.getEnvironment().also { ortEnv = it }
            val sessionOptions = OrtSession.SessionOptions()
            val session = env.createSession(modelBytes, sessionOptions)
            ortSession = session
            loadedModelPath = "in-memory-model.onnx"
            Timber.i("Successfully loaded ONNX model from byte array")
        }.onFailure { ex ->
            Timber.e(ex, "Failed to load ONNX model from byte array")
        }
    }

    override suspend fun runInference(inputs: FloatArray): Result<FloatArray> = withContext(Dispatchers.Default) {
        runCatching {
            val session = ortSession ?: throw IllegalStateException("No ONNX model is currently loaded")
            val env = ortEnv ?: throw IllegalStateException("OrtEnvironment is not initialized")

            val inputName = session.inputNames.firstOrNull()
                ?: throw IllegalStateException("Model has no input nodes defined")

            // Create float buffer tensor with shape [1, inputCount]
            val buffer = FloatBuffer.wrap(inputs)
            val inputShape = longArrayOf(1, inputs.size.toLong())
            val inputTensor = OnnxTensor.createTensor(env, buffer, inputShape)

            try {
                val results = session.run(mapOf(inputName to inputTensor))
                try {
                    val outputValue = results.firstOrNull()?.value
                        ?: throw IllegalStateException("Model inference produced null result")
                    extractFloatArray(outputValue)
                } finally {
                    results.close()
                }
            } finally {
                inputTensor.close()
            }
        }.onFailure { ex ->
            Timber.e(ex, "Error running ONNX model inference")
        }
    }

    private fun extractFloatArray(outputValue: Any): FloatArray {
        val raw = if (outputValue is OnnxTensor) outputValue.value else outputValue
        return when (raw) {
            is Array<*> -> {
                val first = raw.firstOrNull()
                when (first) {
                    is FloatArray -> first
                    is Array<*> -> (first.firstOrNull() as? FloatArray) ?: floatArrayOf()
                    is Number -> raw.filterIsInstance<Number>().map { it.toFloat() }.toFloatArray()
                    else -> floatArrayOf()
                }
            }
            is FloatArray -> raw
            is DoubleArray -> raw.map { it.toFloat() }.toFloatArray()
            is Float -> floatArrayOf(raw)
            is Double -> floatArrayOf(raw.toFloat())
            is Number -> floatArrayOf(raw.toFloat())
            else -> throw IllegalArgumentException("Unsupported ONNX output type: ${raw?.javaClass?.name}")
        }
    }

    override fun isLoaded(): Boolean = ortSession != null

    override fun getLoadedModelInfo(): String? = loadedModelPath

    private fun closeSessionOnly() {
        try {
            ortSession?.close()
        } catch (e: Exception) {
            Timber.w(e, "Error closing OrtSession")
        } finally {
            ortSession = null
            loadedModelPath = null
        }
    }

    override fun close() {
        closeSessionOnly()
        try {
            ortEnv?.close()
        } catch (e: Exception) {
            Timber.w(e, "Error closing OrtEnvironment")
        } finally {
            ortEnv = null
        }
    }
}
