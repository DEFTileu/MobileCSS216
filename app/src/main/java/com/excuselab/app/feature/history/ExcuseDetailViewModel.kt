package com.excuselab.app.feature.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.excuselab.app.core.navigation.Destinations
import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.repository.ExcuseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ExcuseDetailUiState {
    data object Loading : ExcuseDetailUiState
    data object NotFound : ExcuseDetailUiState
    data class Loaded(val excuse: ExcuseRecord) : ExcuseDetailUiState
}

class ExcuseDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ExcuseRepository,
) : ViewModel() {

    private val excuseId: Long = savedStateHandle[Destinations.ARG_EXCUSE_ID] ?: -1L

    val uiState: StateFlow<ExcuseDetailUiState> = repository.observeExcuse(excuseId)
        .map { if (it == null) ExcuseDetailUiState.NotFound else ExcuseDetailUiState.Loaded(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExcuseDetailUiState.Loading)

    fun toggleFavorite() {
        val loaded = uiState.value as? ExcuseDetailUiState.Loaded ?: return
        viewModelScope.launch { repository.setFavorite(loaded.excuse.id, !loaded.excuse.isFavorite) }
    }
}
