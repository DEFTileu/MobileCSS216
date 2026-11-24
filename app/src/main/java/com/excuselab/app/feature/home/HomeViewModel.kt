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
import com.excuselab.app.domain.repository.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

data class HomeUiState(
    val categories: List<Category> = Categories.all,
    val latest: ExcuseRecord? = null,
    val favoriteCount: Int = 0,
    val tone: Tone = Tone.CASUAL,
    val absurdity: Int = Absurdity.DEFAULT,
)

sealed interface WeatherState {
    data object Loading : WeatherState
    data class Ready(val celsius: Double) : WeatherState
    data object Error : WeatherState
}

class HomeViewModel(
    excuseRepository: ExcuseRepository,
    preferencesRepository: PreferencesRepository,
    private val weatherRepository: WeatherRepository,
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

    private val _weather = MutableStateFlow<WeatherState>(WeatherState.Loading)
    val weather: StateFlow<WeatherState> = _weather

    init {
        refreshWeather()
    }

    fun refreshWeather() {
        _weather.value = WeatherState.Loading
        viewModelScope.launch {
            _weather.value = try {
                WeatherState.Ready(weatherRepository.currentTemperature(LATITUDE, LONGITUDE))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                WeatherState.Error
            }
        }
    }

    /** Picks the situation for the "Surprise me" action. */
    fun surpriseCategory(): Category = Categories.all.random(random)

    private companion object {
        // Astana
        const val LATITUDE = 51.17
        const val LONGITUDE = 71.43
    }
}
