package com.excuselab.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.excuselab.app.domain.model.ThemeMode
import com.excuselab.app.domain.repository.ExcuseRepository
import com.excuselab.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val excuseRepository: ExcuseRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = preferencesRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    /** Deletes every saved excuse (history and favorites) and resets preferences. */
    fun clearAllData() {
        viewModelScope.launch {
            excuseRepository.clearAll()
            preferencesRepository.clear()
        }
    }
}
