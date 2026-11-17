package com.excuselab.app.feature

import androidx.lifecycle.SavedStateHandle
import com.excuselab.app.core.navigation.Destinations
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.feature.category.CategoryViewModel
import com.excuselab.app.testing.FakePreferencesRepository
import com.excuselab.app.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CategoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun handle(categoryId: String = "birthday") =
        SavedStateHandle(mapOf(Destinations.ARG_CATEGORY_ID to categoryId))

    @Test
    fun selectsCategoryFromNavigationArgument() {
        val viewModel = CategoryViewModel(handle("homework"), FakePreferencesRepository())
        assertEquals(Categories.byId("homework"), viewModel.uiState.value.category)
    }

    @Test
    fun unknownCategoryFallsBackToEmergency() {
        val viewModel = CategoryViewModel(handle("nope"), FakePreferencesRepository())
        assertEquals(Categories.GENERAL, viewModel.uiState.value.category.id)
    }

    @Test
    fun startsFromRememberedSettings() {
        val prefs = FakePreferencesRepository(tone = Tone.DRAMATIC, absurdity = 4)
        val viewModel = CategoryViewModel(handle(), prefs)
        assertEquals(Tone.DRAMATIC, viewModel.uiState.value.tone)
        assertEquals(4, viewModel.uiState.value.absurdity)
    }

    @Test
    fun absurdityIsClampedToValidRange() {
        val viewModel = CategoryViewModel(handle(), FakePreferencesRepository())
        viewModel.setAbsurdity(42)
        assertEquals(Absurdity.MAX, viewModel.uiState.value.absurdity)
        viewModel.setAbsurdity(0)
        assertEquals(Absurdity.MIN, viewModel.uiState.value.absurdity)
    }

    @Test
    fun generateRouteCarriesSelectionAndRemembersIt() {
        val prefs = FakePreferencesRepository()
        val viewModel = CategoryViewModel(handle("late_work"), prefs)
        viewModel.setTone(Tone.RIDICULOUS)
        viewModel.setAbsurdity(5)

        val route = viewModel.generateRoute()

        assertEquals("generator/late_work/RIDICULOUS/5", route)
        assertEquals(Tone.RIDICULOUS, prefs.lastTone.value)
        assertEquals(5, prefs.lastAbsurdity.value)
    }

    @Test
    fun restoredSelectionWinsOverRememberedSettings() {
        val prefs = FakePreferencesRepository(tone = Tone.CASUAL, absurdity = 1)
        val savedState = handle()
        CategoryViewModel(savedState, prefs).apply {
            setTone(Tone.PROFESSIONAL)
            setAbsurdity(3)
        }

        val restored = CategoryViewModel(savedState, prefs)

        assertEquals(Tone.PROFESSIONAL, restored.uiState.value.tone)
        assertEquals(3, restored.uiState.value.absurdity)
    }
}
