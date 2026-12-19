package com.niteshkumarjha.apps.miniai.presentation.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.niteshkumarjha.apps.miniai.domain.models.AiModelMetadata
import com.niteshkumarjha.apps.miniai.domain.models.ExperimentRecord
import com.niteshkumarjha.apps.miniai.domain.repositories.ExperimentRepository
import com.niteshkumarjha.apps.miniai.domain.repositories.ModelRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val installedModelsCount: Int = 0,
    val activeModel: AiModelMetadata? = null,
    val totalExperiments: Int = 0,
    val recentPredictions: List<ExperimentRecord> = emptyList(),
    val isLoading: Boolean = true
)

class DashboardViewModel(
    private val modelRepository: ModelRepository,
    private val experimentRepository: ExperimentRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        modelRepository.getInstalledModels(),
        modelRepository.getActiveModel(),
        experimentRepository.getAllExperiments()
    ) { models, activeModel, experiments ->
        DashboardUiState(
            installedModelsCount = models.size,
            activeModel = activeModel,
            totalExperiments = experiments.size,
            recentPredictions = experiments.take(5),
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )
}
