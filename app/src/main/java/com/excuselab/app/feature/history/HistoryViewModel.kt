package com.excuselab.app.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.repository.ExcuseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** History entries that share a calendar day. */
data class HistoryDay(val date: LocalDate, val excuses: List<ExcuseRecord>)

data class HistoryUiState(
    val isLoading: Boolean = true,
    val days: List<HistoryDay> = emptyList(),
) {
    val isEmpty: Boolean get() = !isLoading && days.isEmpty()
}

class HistoryViewModel(
    private val repository: ExcuseRepository,
    private val zone: ZoneId = ZoneId.systemDefault(),
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = repository.observeHistory()
        .map { HistoryUiState(isLoading = false, days = groupByDay(it, zone)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun toggleFavorite(excuse: ExcuseRecord) {
        viewModelScope.launch { repository.setFavorite(excuse.id, !excuse.isFavorite) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    companion object {
        /** Groups newest-first records into days, preserving order. */
        fun groupByDay(records: List<ExcuseRecord>, zone: ZoneId): List<HistoryDay> = records
            .groupBy { Instant.ofEpochMilli(it.createdAt).atZone(zone).toLocalDate() }
            .map { (date, excuses) -> HistoryDay(date, excuses) }
    }
}
