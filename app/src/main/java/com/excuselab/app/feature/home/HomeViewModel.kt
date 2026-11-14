package com.excuselab.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.Category
import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.domain.repository.ExcuseRepository
import com.excuselab.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.random.Random

data class HomeUiState(
    val categories: List<Category> = Categories.all,
    val latest: ExcuseRecord? = null,
    val favoriteCount: Int = 0,
    val tone: Tone = Tone.CASUAL,
    val absurdity: Int = Absurdity.DEFAULT,
)

class HomeViewModel(
    excuseRepository: ExcuseRepository,
    preferencesRepository: PreferencesRepository,
    private val random: Random = Random.Default,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        excuseRepository.observeLatest(),
        excuseRepository.observeFavorites(),
        preferencesRepository.lastTone,
        preferencesRepository.lastAbsurdity,
    ) { latest, favorites, tone, absurdity ->
        HomeUiState(latest = latest, favoriteCount = favorites.size, tone = tone, absurdity = absurdity)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** Picks the situation for the "Surprise me" action. */
    fun surpriseCategory(): Category = Categories.all.random(random)
}
