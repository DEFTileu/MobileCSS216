package com.excuselab.app.feature

import androidx.lifecycle.SavedStateHandle
import com.excuselab.app.core.navigation.Destinations
import com.excuselab.app.data.repository.OfflineExcuseRepository
import com.excuselab.app.domain.generator.ExcuseGenerator
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.feature.generator.GeneratorViewModel
import com.excuselab.app.testing.FakeExcuseDao
import com.excuselab.app.testing.MainDispatcherRule
import com.excuselab.app.domain.model.GeneratedExcuse
import com.excuselab.app.domain.repository.ExcuseRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class GeneratorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = OfflineExcuseRepository(FakeExcuseDao())

    private fun TestScope.createViewModel(
        absurdity: Int = 2,
        savedState: SavedStateHandle = SavedStateHandle(
            mapOf(
                Destinations.ARG_CATEGORY_ID to "meeting",
                Destinations.ARG_TONE to Tone.PROFESSIONAL.name,
                Destinations.ARG_ABSURDITY to absurdity,
            ),
        ),
    ): GeneratorViewModel {
        val viewModel = GeneratorViewModel(savedState, repository, ExcuseGenerator(random = Random(8)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun generatesAndStoresExcuseOnStart() = runTest {
        val viewModel = createViewModel()

        val state = viewModel.uiState.value
        assertNotNull(state.excuse)
        assertFalse(state.isGenerating)
        assertEquals("meeting", state.category.id)
        assertEquals(Tone.PROFESSIONAL, state.tone)
        assertEquals(1, repository.observeHistory().first().size)
    }

    @Test
    fun generateAgainProducesDifferentExcuse() = runTest {
        val viewModel = createViewModel()
        val first = viewModel.uiState.value.excuse!!

        viewModel.generateAgain()

        val second = viewModel.uiState.value.excuse!!
        assertNotEquals(first.id, second.id)
        assertNotEquals(first.text, second.text)
        assertEquals(2, repository.observeHistory().first().size)
    }

    @Test
    fun makeItWorseIncreasesAbsurdity() = runTest {
        val viewModel = createViewModel(absurdity = 3)

        viewModel.makeItWorse()

        val state = viewModel.uiState.value
        assertEquals(4, state.absurdity)
        assertEquals(4, state.excuse!!.absurdity)
    }

    @Test
    fun makeItWorsePastMaximumCountsEscalations() = runTest {
        val viewModel = createViewModel(absurdity = Absurdity.MAX)

        viewModel.makeItWorse()
        viewModel.makeItWorse()

        val state = viewModel.uiState.value
        assertEquals(Absurdity.MAX, state.absurdity)
        assertTrue(state.isMaxAbsurdity)
        assertEquals(2, state.escalations)
    }

    @Test
    fun toggleFavoriteUpdatesStateAndFavorites() = runTest {
        val viewModel = createViewModel()

        viewModel.toggleFavorite()
        assertTrue(viewModel.uiState.value.excuse!!.isFavorite)
        assertEquals(1, repository.observeFavorites().first().size)

        viewModel.toggleFavorite()
        assertFalse(viewModel.uiState.value.excuse!!.isFavorite)
        assertTrue(repository.observeFavorites().first().isEmpty())
    }

    @Test
    fun restoredScreenKeepsItsExcuseInsteadOfGeneratingAgain() = runTest {
        val savedState = SavedStateHandle(
            mapOf(
                Destinations.ARG_CATEGORY_ID to "meeting",
                Destinations.ARG_TONE to Tone.CASUAL.name,
                Destinations.ARG_ABSURDITY to 2,
            ),
        )
        val original = createViewModel(savedState = savedState)
        val excuseId = original.uiState.value.excuse!!.id

        // Simulates process death: a new ViewModel receives the same saved state.
        val restored = createViewModel(savedState = savedState)

        assertEquals(excuseId, restored.uiState.value.excuse!!.id)
        assertEquals(1, repository.observeHistory().first().size)
    }

    @Test
    fun excuseIsShownBeforeDatabaseSaveCompletes() = runTest {
        val gate = CompletableDeferred<Unit>()
        val slow = object : ExcuseRepository by repository {
            override suspend fun saveToHistory(excuse: GeneratedExcuse): Long {
                gate.await()
                return repository.saveToHistory(excuse)
            }
        }
        val viewModel = GeneratorViewModel(
            SavedStateHandle(
                mapOf(
                    Destinations.ARG_CATEGORY_ID to "task",
                    Destinations.ARG_TONE to Tone.CASUAL.name,
                    Destinations.ARG_ABSURDITY to 1,
                ),
            ),
            slow,
            ExcuseGenerator(random = Random(1)),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val whileSaving = viewModel.uiState.value
        assertNotNull(whileSaving.excuse)
        assertTrue(whileSaving.isGenerating)

        gate.complete(Unit)

        val saved = viewModel.uiState.value
        assertFalse(saved.isGenerating)
        assertEquals(whileSaving.excuse!!.text, saved.excuse!!.text)
        assertTrue(saved.excuse!!.id > 0)
    }
    @Test
    fun failedSaveDoesNotCrashAndCanBeRetried() = runTest {
        var failSave = true
        val unreliable = object : ExcuseRepository by repository {
            override suspend fun saveToHistory(excuse: GeneratedExcuse): Long {
                if (failSave) throw java.io.IOException("Disk unavailable")
                return repository.saveToHistory(excuse)
            }
        }
        val viewModel = GeneratorViewModel(
            SavedStateHandle(mapOf(Destinations.ARG_CATEGORY_ID to "meeting")),
            unreliable,
            ExcuseGenerator(random = Random(1)),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        assertFalse(viewModel.uiState.value.isGenerating)
        assertNotNull(viewModel.uiState.value.excuse)
        assertTrue(repository.observeHistory().first().isEmpty())
        assertNotNull(viewModel.uiState.value.errorMessage)

        val unsavedText = viewModel.uiState.value.excuse!!.text
        failSave = false
        viewModel.retrySave()
        assertEquals(unsavedText, viewModel.uiState.value.excuse!!.text)
        org.junit.Assert.assertNull(viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.excuse!!.id > 0)
        assertEquals(1, repository.observeHistory().first().size)
    }

}
