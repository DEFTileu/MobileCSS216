package com.excuselab.app.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.excuselab.app.ExcuseLabApplication
import com.excuselab.app.feature.category.CategoryViewModel
import com.excuselab.app.feature.favorites.FavoritesViewModel
import com.excuselab.app.feature.generator.GeneratorViewModel
import com.excuselab.app.feature.history.ExcuseDetailViewModel
import com.excuselab.app.feature.history.HistoryViewModel
import com.excuselab.app.feature.home.HomeViewModel
import com.excuselab.app.feature.settings.SettingsViewModel

/** Creates every ViewModel with its dependencies from [AppContainer]. */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { HomeViewModel(container().excuseRepository, container().preferencesRepository, container().weatherRepository) }
        initializer { CategoryViewModel(createSavedStateHandle(), container().preferencesRepository) }
        initializer { GeneratorViewModel(createSavedStateHandle(), container().excuseRepository, container().generator) }
        initializer { FavoritesViewModel(container().excuseRepository) }
        initializer { HistoryViewModel(container().excuseRepository) }
        initializer { ExcuseDetailViewModel(createSavedStateHandle(), container().excuseRepository) }
        initializer { SettingsViewModel(container().excuseRepository, container().preferencesRepository) }
    }

    private fun CreationExtras.container(): AppContainer =
        (this[APPLICATION_KEY] as ExcuseLabApplication).container
}
