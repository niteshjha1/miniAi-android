package com.niteshkumarjha.apps.miniai.presentation.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.niteshkumarjha.apps.miniai.domain.models.ExperimentRecord
import com.niteshkumarjha.apps.miniai.domain.repositories.ExperimentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val experiments: List<ExperimentRecord> = emptyList(),
    val availableModelIds: List<String> = emptyList(),
    val selectedFilterModelId: String? = null,
    val exportedCsvContent: String? = null,
    val isLoading: Boolean = true
)

class HistoryViewModel(
    private val experimentRepository: ExperimentRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow<String?>(null)
    private val _exportedCsv = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(
        experimentRepository.getAllExperiments(),
        _selectedFilter,
        _exportedCsv
    ) { list, selectedModelId, csv ->
        val availableModels = list.map { it.modelId }.distinct()
        val filteredList = if (selectedModelId.isNull_or_empty()) {
            list
        } else {
            list.filter { it.modelId == selectedModelId }
        }

        HistoryUiState(
            experiments = filteredList,
            availableModelIds = availableModels,
            selectedFilterModelId = selectedModelId,
            exportedCsvContent = csv,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState()
    )

    fun selectModelFilter(modelId: String?) {
        _selectedFilter.value = if (modelId.isNull_or_empty()) null else modelId
    }

    fun deleteExperiment(id: Long) {
        viewModelScope.launch {
            experimentRepository.deleteExperiment(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            experimentRepository.clearHistory()
        }
    }

    fun exportCsv() {
        viewModelScope.launch {
            val csv = experimentRepository.exportHistoryToCsv()
            _exportedCsv.value = csv
        }
    }

    fun clearCsvExport() {
        _exportedCsv.value = null
    }

    private fun String?.isNull_or_empty(): Boolean = this == null || this.trim().isEmpty()
}
