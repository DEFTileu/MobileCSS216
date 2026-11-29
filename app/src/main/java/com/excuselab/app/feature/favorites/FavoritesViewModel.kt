package com.excuselab.app.feature.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.repository.ExcuseRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream

data class FavoritesUiState(
    val isLoading: Boolean = true,
    val favorites: List<ExcuseRecord> = emptyList(),
)

class FavoritesViewModel(
    private val repository: ExcuseRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    val uiState: StateFlow<FavoritesUiState> = repository.observeFavorites()
        .map { FavoritesUiState(isLoading = false, favorites = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    private var pendingExport: String? = null

    fun remove(id: Long) {
        viewModelScope.launch { repository.setFavorite(id, false) }
    }

    fun undoRemove(record: ExcuseRecord) {
        viewModelScope.launch { repository.restore(record.copy(isFavorite = true)) }
    }

    fun startExport(): Boolean {
        val favorites = uiState.value.favorites
        if (_isExporting.value || favorites.isEmpty()) return false
        pendingExport = favoritesText(favorites)
        _isExporting.value = true
        return true
    }

    fun cancelExport() {
        pendingExport = null
        _isExporting.value = false
    }

    fun export(open: () -> OutputStream?) {
        val snapshot = pendingExport
        pendingExport = null
        _isExporting.value = true
        viewModelScope.launch {
            val exported = try {
                val text = snapshot ?: favoritesText(uiState.first { !it.isLoading }.favorites)
                withContext(ioDispatcher) {
                    (open() ?: throw IOException("No output stream")).use { it.write(text.toByteArray(Charsets.UTF_8)) }
                }
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            _isExporting.value = false
            _messages.send(if (exported) "Favorites exported" else "Couldn't export favorites")
        }
    }
}

internal fun favoritesText(favorites: List<ExcuseRecord>): String =
    favorites.withIndex().joinToString(
        separator = "\n\n",
        prefix = "ExcuseLab favorites (${favorites.size})\n\n",
        postfix = "\n",
    ) { (index, excuse) -> "${index + 1}. ${excuse.text}" }
