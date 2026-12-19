package com.niteshkumarjha.apps.miniai.presentation.screens.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.niteshkumarjha.apps.miniai.domain.models.AiModelMetadata
import com.niteshkumarjha.apps.miniai.domain.repositories.ModelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ModelManagerUiState(
    val models: List<AiModelMetadata> = emptyList(),
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null
)

class ModelManagerViewModel(
    private val modelRepository: ModelRepository
) : ViewModel() {

    private val _messageState = MutableStateFlow<Pair<String?, String?>>(null to null)

    val uiState: StateFlow<ModelManagerUiState> = combine(
        modelRepository.getInstalledModels(),
        _messageState
    ) { models, (userMsg, errorMsg) ->
        ModelManagerUiState(
            models = models,
            isLoading = false,
            userMessage = userMsg,
            errorMessage = errorMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ModelManagerUiState(isLoading = true)
    )

    fun activateModel(modelId: String) {
        viewModelScope.launch {
            val result = modelRepository.activateModel(modelId)
            if (result.isSuccess) {
                _messageState.value = "Model activated successfully." to null
            } else {
                _messageState.value = null to "Failed to activate model: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun deactivateModel(modelId: String) {
        viewModelScope.launch {
            val result = modelRepository.deactivateModel(modelId)
            if (result.isSuccess) {
                _messageState.value = "Model deactivated." to null
            } else {
                _messageState.value = null to "Failed to deactivate model: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun deleteModel(modelId: String) {
        viewModelScope.launch {
            val result = modelRepository.deleteModel(modelId)
            if (result.isSuccess) {
                _messageState.value = "Model deleted successfully." to null
            } else {
                _messageState.value = null to (result.exceptionOrNull()?.message ?: "Failed to delete model.")
            }
        }
    }

    fun importModel(metadataJson: String, modelBytes: ByteArray) {
        viewModelScope.launch {
            val result = modelRepository.importModel(metadataJson, modelBytes)
            if (result.isSuccess) {
                val model = result.getOrThrow()
                _messageState.value = "Successfully imported '${model.modelName}'." to null
            } else {
                _messageState.value = null to "Failed to import model: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun clearMessages() {
        _messageState.value = null to null
    }
}
