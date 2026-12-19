package com.niteshkumarjha.apps.miniai.presentation.screens.playground

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.niteshkumarjha.apps.miniai.domain.interfaces.InferenceEngine
import com.niteshkumarjha.apps.miniai.domain.models.AiModelMetadata
import com.niteshkumarjha.apps.miniai.domain.models.ExperimentRecord
import com.niteshkumarjha.apps.miniai.domain.models.InferenceResult
import com.niteshkumarjha.apps.miniai.domain.repositories.ExperimentRepository
import com.niteshkumarjha.apps.miniai.domain.repositories.ModelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class PlaygroundUiState(
    val activeModel: AiModelMetadata? = null,
    val inputValues: List<String> = listOf("23.12", "12.23"),
    val inferenceResult: InferenceResult? = null,
    val isLoadingModel: Boolean = false,
    val isRunningInference: Boolean = false,
    val errorMessage: String? = null
)

class PlaygroundViewModel(
    private val modelRepository: ModelRepository,
    private val experimentRepository: ExperimentRepository,
    private val inferenceEngine: InferenceEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaygroundUiState())
    val uiState: StateFlow<PlaygroundUiState> = _uiState.asStateFlow()

    init {
        observeActiveModel()
    }

    private fun observeActiveModel() {
        viewModelScope.launch {
            modelRepository.getActiveModel().collectLatest { model ->
                _uiState.value = _uiState.value.copy(
                    activeModel = model,
                    errorMessage = null
                )

                if (model != null) {
                    val currentInputs = _uiState.value.inputValues
                    if (currentInputs.size != model.inputCount) {
                        val newInputs = if (model.inputCount == 2) {
                            listOf("23.12", "12.23")
                        } else {
                            List(model.inputCount) { "0.0" }
                        }
                        _uiState.value = _uiState.value.copy(inputValues = newInputs)
                    }
                    loadModelIntoEngine(model)
                }
            }
        }
    }

    private fun loadModelIntoEngine(model: AiModelMetadata) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingModel = true, errorMessage = null)
            val file = modelRepository.getModelFile(model)
            if (file != null && file.exists()) {
                val result = inferenceEngine.loadModel(file)
                if (result.isSuccess) {
                    _uiState.value = _uiState.value.copy(isLoadingModel = false)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoadingModel = false,
                        errorMessage = "Failed to load model into ONNX engine: ${result.exceptionOrNull()?.message}"
                    )
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoadingModel = false,
                    errorMessage = "Model binary file not found."
                )
            }
        }
    }

    fun onInputChange(index: Int, value: String) {
        val current = _uiState.value.inputValues.toMutableList()
        if (index in current.indices) {
            current[index] = value
            _uiState.value = _uiState.value.copy(inputValues = current, errorMessage = null)
        }
    }

    fun runInference() {
        val model = _uiState.value.activeModel ?: run {
            _uiState.value = _uiState.value.copy(errorMessage = "No active model available.")
            return
        }

        val parsedInputs = FloatArray(_uiState.value.inputValues.size)
        for (i in _uiState.value.inputValues.indices) {
            val num = _uiState.value.inputValues[i].toFloatOrNull()
            if (num == null) {
                _uiState.value = _uiState.value.copy(errorMessage = "Invalid numeric input at field #${i + 1}")
                return
            }
            parsedInputs[i] = num
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRunningInference = true, errorMessage = null)

            val startTime = System.nanoTime()
            val result = inferenceEngine.runInference(parsedInputs)
            val durationMs = (System.nanoTime() - startTime) / 1_000_000.0

            if (result.isSuccess) {
                val outputs = result.getOrThrow()
                val prediction = outputs.firstOrNull() ?: 0f

                var expectedOutput: Float? = null
                var absoluteError: Float? = null

                if (parsedInputs.size == 2 && (model.operation.equals("addition", ignoreCase = true) || model.modelId.contains("addition"))) {
                    expectedOutput = parsedInputs[0] + parsedInputs[1]
                    absoluteError = kotlin.math.abs(prediction - expectedOutput)
                }

                val inferenceResult = InferenceResult(
                    prediction = prediction,
                    outputs = outputs,
                    expectedOutput = expectedOutput,
                    absoluteError = absoluteError,
                    executionDurationMs = durationMs,
                    modelId = model.modelId,
                    modelName = model.modelName,
                    modelVersion = model.version
                )

                _uiState.value = _uiState.value.copy(
                    isRunningInference = false,
                    inferenceResult = inferenceResult
                )

                // Save to Room DB history
                val record = ExperimentRecord(
                    modelId = model.modelId,
                    modelName = model.modelName,
                    modelVersion = model.version,
                    inputValues = parsedInputs.toList(),
                    prediction = prediction,
                    expectedOutput = expectedOutput,
                    absoluteError = absoluteError,
                    executionDurationMs = durationMs
                )
                experimentRepository.saveExperiment(record)
            } else {
                _uiState.value = _uiState.value.copy(
                    isRunningInference = false,
                    errorMessage = "Inference error: ${result.exceptionOrNull()?.message}"
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        inferenceEngine.close()
    }
}
