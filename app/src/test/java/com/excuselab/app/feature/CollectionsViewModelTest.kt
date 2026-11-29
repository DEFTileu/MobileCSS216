package com.excuselab.app.feature

import com.excuselab.app.data.repository.OfflineExcuseRepository
import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.model.GeneratedExcuse
import com.excuselab.app.domain.model.ThemeMode
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.domain.repository.WeatherRepository
import com.excuselab.app.feature.favorites.FavoritesViewModel
import com.excuselab.app.feature.history.HistoryViewModel
import com.excuselab.app.feature.home.HomeViewModel
import com.excuselab.app.feature.home.WeatherState
import com.excuselab.app.feature.settings.SettingsViewModel
import com.excuselab.app.testing.FakeExcuseDao
import com.excuselab.app.testing.FakePreferencesRepository
import com.excuselab.app.testing.FakeWeatherRepository
import com.excuselab.app.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private var clock = 0L
    private val repository = OfflineExcuseRepository(FakeExcuseDao()) { clock }
    private val preferences = FakePreferencesRepository()

    private suspend fun save(text: String, at: Long = clock): Long {
        clock = at
        return repository.saveToHistory(GeneratedExcuse(text, "task", Tone.CASUAL, 2))
    }

    @Test
    fun favoritesListsOnlyFavoritesAndRemoves() = runTest {
        val keep = save("keep")
        save("skip")
        repository.setFavorite(keep, true)
        val viewModel = FavoritesViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(listOf("keep"), viewModel.uiState.value.favorites.map { it.text })

        viewModel.remove(keep)
        assertTrue(viewModel.uiState.value.favorites.isEmpty())
    }

    @Test
    fun undoRestoresFavoriteEvenAfterRowWasPruned() = runTest {
        val id = save("only a favorite")
        repository.setFavorite(id, true)
        repository.clearHistory()
        val viewModel = FavoritesViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        val record = viewModel.uiState.value.favorites.single()

        viewModel.remove(id)
        assertTrue(viewModel.uiState.value.favorites.isEmpty())
        assertTrue(repository.observeExcuse(id).first() == null)

        viewModel.undoRemove(record)
        val restored = viewModel.uiState.value.favorites.single()
        assertEquals(id, restored.id)
        assertEquals("only a favorite", restored.text)
        assertFalse(restored.inHistory)
    }

    @Test
    fun exportWritesTheListSnapshottedOnClick() = runTest {
        repository.setFavorite(save("first"), true)
        val second = save("second", at = 1)
        repository.setFavorite(second, true)
        val viewModel = FavoritesViewModel(repository, UnconfinedTestDispatcher(testScheduler))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.messages.collect { messages += it } }

        assertTrue(viewModel.startExport())
        viewModel.remove(second)
        val file = ByteArrayOutputStream()
        viewModel.export { file }

        assertEquals("ExcuseLab favorites (2)\n\n1. second\n\n2. first\n", file.toString(Charsets.UTF_8.name()))
        assertEquals(listOf("Favorites exported"), messages)
        assertFalse(viewModel.isExporting.value)
    }

    @Test
    fun exportCannotStartTwice() = runTest {
        repository.setFavorite(save("first"), true)
        val second = save("second", at = 1)
        repository.setFavorite(second, true)
        val viewModel = FavoritesViewModel(repository, UnconfinedTestDispatcher(testScheduler))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertTrue(viewModel.startExport())
        assertFalse(viewModel.startExport())
        viewModel.cancelExport()
    }

    @Test
    fun cancelExportUnlocksIt() = runTest {
        repository.setFavorite(save("only"), true)
        val viewModel = FavoritesViewModel(repository, UnconfinedTestDispatcher(testScheduler))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.messages.collect { messages += it } }

        assertTrue(viewModel.startExport())
        viewModel.cancelExport()
        assertFalse(viewModel.isExporting.value)
        assertTrue(messages.isEmpty())
        assertTrue(viewModel.startExport())
        viewModel.cancelExport()
    }

    @Test
    fun exportReportsWriteFailure() = runTest {
        repository.setFavorite(save("only"), true)
        val viewModel = FavoritesViewModel(repository, UnconfinedTestDispatcher(testScheduler))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.messages.collect { messages += it } }

        assertTrue(viewModel.startExport())
        viewModel.export { throw IOException("disk full") }
        assertEquals(listOf("Couldn't export favorites"), messages)
        assertFalse(viewModel.isExporting.value)
    }

    @Test
    fun exportIsUnavailableWithoutFavorites() = runTest {
        val viewModel = FavoritesViewModel(repository, UnconfinedTestDispatcher(testScheduler))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertFalse(viewModel.startExport())
        assertFalse(viewModel.isExporting.value)
    }

    @Test
    fun historyGroupsByDayNewestFirst() = runTest {
        val day = 86_400_000L
        save("old", at = 0)
        save("new", at = day + 10)
        save("newer", at = day + 20)
        val viewModel = HistoryViewModel(repository, ZoneOffset.UTC)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val days = viewModel.uiState.value.days
        assertEquals(listOf(LocalDate.of(1970, 1, 2), LocalDate.of(1970, 1, 1)), days.map { it.date })
        assertEquals(listOf("newer", "new"), days.first().excuses.map { it.text })
    }

    @Test
    fun clearingHistoryEmptiesItButKeepsFavorites() = runTest {
        val favorite = save("favorite")
        save("other")
        repository.setFavorite(favorite, true)
        val viewModel = HistoryViewModel(repository, ZoneOffset.UTC)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.clearHistory()

        assertTrue(viewModel.uiState.value.isEmpty)
        assertEquals(1, repository.observeFavorites().first().size)
    }

    @Test
    fun historyCanToggleFavorite() = runTest {
        save("toggle me")
        val viewModel = HistoryViewModel(repository, ZoneOffset.UTC)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        val record: ExcuseRecord = viewModel.uiState.value.days.single().excuses.single()

        viewModel.toggleFavorite(record)

        assertTrue(viewModel.uiState.value.days.single().excuses.single().isFavorite)
    }

    @Test
    fun homeShowsLatestExcuseAndFavoriteCount() = runTest {
        save("older", at = 1)
        val latest = save("latest", at = 2)
        repository.setFavorite(latest, true)
        val viewModel = HomeViewModel(repository, preferences, FakeWeatherRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value
        assertEquals("latest", state.latest?.text)
        assertEquals(1, state.favoriteCount)
        assertEquals(8, state.categories.size)
        assertNotNull(viewModel.surpriseCategory())
    }

    @Test
    fun homeShowsTemperature() = runTest {
        val viewModel = HomeViewModel(repository, preferences, FakeWeatherRepository(celsius = -3.4))

        assertEquals(WeatherState.Ready(-3.4), viewModel.weather.value)
    }

    @Test
    fun homeShowsWeatherErrorWhenRequestFails() = runTest {
        val viewModel = HomeViewModel(repository, preferences, FakeWeatherRepository(fail = true))

        assertEquals(WeatherState.Error, viewModel.weather.value)
    }

    @Test
    fun homeShowsEmptyWhenApiHasNoTemperature() = runTest {
        val weather = object : WeatherRepository {
            override suspend fun currentTemperature(latitude: Double, longitude: Double): Double? = null
        }
        val viewModel = HomeViewModel(repository, preferences, weather)

        assertEquals(WeatherState.Empty, viewModel.weather.value)
    }

    @Test
    fun homeRetryShowsLoadingThenTemperature() = runTest {
        val result = CompletableDeferred<Double>()
        var requests = 0
        val weather = object : WeatherRepository {
            override suspend fun currentTemperature(latitude: Double, longitude: Double): Double {
                if (++requests == 1) throw IOException("offline")
                return result.await()
            }
        }
        val viewModel = HomeViewModel(repository, preferences, weather)
        assertEquals(WeatherState.Error, viewModel.weather.value)

        viewModel.refreshWeather()
        viewModel.refreshWeather()
        assertEquals(WeatherState.Loading, viewModel.weather.value)
        assertEquals(2, requests)

        result.complete(0.0)
        assertEquals(WeatherState.Ready(0.0), viewModel.weather.value)
    }

    @Test
    fun settingsChangesThemeAndClearsData() = runTest {
        val id = save("bye")
        repository.setFavorite(id, true)
        val viewModel = SettingsViewModel(repository, preferences)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.themeMode.collect {} }

        viewModel.setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, viewModel.themeMode.value)

        viewModel.clearAllData()
        assertTrue(repository.observeHistory().first().isEmpty())
        assertTrue(repository.observeFavorites().first().isEmpty())
        assertEquals(ThemeMode.SYSTEM, viewModel.themeMode.value)
    }
}
