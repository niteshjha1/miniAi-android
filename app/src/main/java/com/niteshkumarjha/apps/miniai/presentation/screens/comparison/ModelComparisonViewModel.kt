package com.niteshkumarjha.apps.miniai.presentation.screens.comparison

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.niteshkumarjha.apps.miniai.data.inference.OnnxInferenceEngine
import com.niteshkumarjha.apps.miniai.domain.models.AiModelMetadata
import com.niteshkumarjha.apps.miniai.domain.models.InferenceResult
import com.niteshkumarjha.apps.miniai.domain.repositories.ModelRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ModelComparisonUiState(
    val availableModels: List<AiModelMetadata> = emptyList(),
    val selectedModelIds: Set<String> = emptySet(),
    val inputValues: List<String> = listOf("23.12", "12.23"),
    val comparisonResults: List<InferenceResult> = emptyList(),
    val isRunningComparison: Boolean = false,
    val errorMessage: String? = null
)

class ModelComparisonViewModel(
    private val modelRepository: ModelRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModelComparisonUiState())
    val uiState: StateFlow<ModelComparisonUiState> = _uiState.asStateFlow()

    init {
        observeModels()
    }

    private fun observeModels() {
        viewModelScope.launch {
            modelRepository.getInstalledModels().collectLatest { list ->
                val activeIds = list.filter { it.isActive }.map { it.modelId }.toSet()
                _uiState.value = _uiState.value.copy(
                    availableModels = list,
                    selectedModelIds = if (_uiState.value.selectedModelIds.isEmpty()) activeIds else _uiState.value.selectedModelIds
                )
            }
        }
    }

    fun toggleModelSelection(modelId: String) {
        val current = _uiState.value.selectedModelIds.toMutableSet()
        if (current.contains(modelId)) {
            current.remove(modelId)
        } else {
            current.add(modelId)
        }
        _uiState.value = _uiState.value.copy(selectedModelIds = current, errorMessage = null)
    }

    fun onInputChange(index: Int, value: String) {
        val current = _uiState.value.inputValues.toMutableList()
        if (index in current.indices) {
            current[index] = value
            _uiState.value = _uiState.value.copy(inputValues = current, errorMessage = null)
        }
    }

    fun runComparison() {
        val selectedIds = _uiState.value.selectedModelIds
        if (selectedIds.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Please select at least one model to compare.")
            return
        }

        val parsedInputs = FloatArray(_uiState.value.inputValues.size)
        for (i in _uiState.value.inputValues.indices) {
            val num = _uiState.value.inputValues[i].toFloatOrNull()
            if (num == null) {
                _uiState.value = _uiState.value.copy(errorMessage = "Invalid input at field #${i + 1}")
                return
            }
            parsedInputs[i] = num
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRunningComparison = true, errorMessage = null)

            val resultsList = mutableListOf<InferenceResult>()
            val modelsToRun = _uiState.value.availableModels.filter { selectedIds.contains(it.modelId) }

            withContext(Dispatchers.IO) {
                for (model in modelsToRun) {
                    val file = modelRepository.getModelFile(model)
                    if (file == null || !file.exists()) {
                        continue
                    }

                    val engine = OnnxInferenceEngine()
                    try {
                        val loadRes = engine.loadModel(file)
                        if (loadRes.isSuccess) {
                            val startTime = System.nanoTime()
                            val inferRes = engine.runInference(parsedInputs)
                            val durationMs = (System.nanoTime() - startTime) / 1_000_000.0

                            if (inferRes.isSuccess) {
                                val outputs = inferRes.getOrThrow()
                                val pred = outputs.firstOrNull() ?: 0f

                                var expected: Float? = null
                                var error: Float? = null

                                if (parsedInputs.size == 2 && (model.operation.equals("addition", ignoreCase = true) || model.modelId.contains("addition"))) {
                                    expected = parsedInputs[0] + parsedInputs[1]
                                    error = kotlin.math.abs(pred - expected)
                                }

                                resultsList.add(
                                    InferenceResult(
                                        prediction = pred,
                                        outputs = outputs,
                                        expectedOutput = expected,
                                        absoluteError = error,
                                        executionDurationMs = durationMs,
                                        modelId = model.modelId,
                                        modelName = model.modelName,
                                        modelVersion = model.version
                                    )
                                )
                            }
                        }
                    } finally {
                        engine.close()
                    }
                }
            }

            _uiState.value = _uiState.value.copy(
                isRunningComparison = false,
                comparisonResults = resultsList
            )
        }
    }
}
