package com.excuselab.app.feature.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.repository.ExcuseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val isLoading: Boolean = true,
    val favorites: List<ExcuseRecord> = emptyList(),
)

class FavoritesViewModel(private val repository: ExcuseRepository) : ViewModel() {

    val uiState: StateFlow<FavoritesUiState> = repository.observeFavorites()
        .map { FavoritesUiState(isLoading = false, favorites = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    fun remove(id: Long) {
        viewModelScope.launch { repository.setFavorite(id, false) }
    }

    /** Re-adds a favorite removed a moment ago, even if its row had already been pruned. */
    fun undoRemove(record: ExcuseRecord) {
        viewModelScope.launch { repository.restore(record.copy(isFavorite = true)) }
    }
}
