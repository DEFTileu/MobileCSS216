package com.excuselab.app.feature.category

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.excuselab.app.core.navigation.Destinations
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.Category
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryUiState(
    val category: Category,
    val tone: Tone = Tone.CASUAL,
    val absurdity: Int = Absurdity.DEFAULT,
)

class CategoryViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val preferences: PreferencesRepository,
) : ViewModel() {

    private val category = Categories.byId(savedStateHandle[Destinations.ARG_CATEGORY_ID])

    private val _uiState = MutableStateFlow(
        CategoryUiState(
            category = category,
            tone = Tone.fromName(savedStateHandle[KEY_TONE]),
            absurdity = Absurdity.coerce(savedStateHandle[KEY_ABSURDITY] ?: Absurdity.DEFAULT),
        ),
    )
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        // Start from the user's last choices unless this screen is being restored.
        if (!savedStateHandle.contains(KEY_TONE)) {
            viewModelScope.launch {
                val tone = preferences.lastTone.first()
                val absurdity = preferences.lastAbsurdity.first()
                if (!savedStateHandle.contains(KEY_TONE)) {
                    setTone(tone)
                    setAbsurdity(absurdity)
                }
            }
        }
    }

    fun setTone(tone: Tone) {
        savedStateHandle[KEY_TONE] = tone.name
        _uiState.update { it.copy(tone = tone) }
    }

    fun setAbsurdity(level: Int) {
        val coerced = Absurdity.coerce(level)
        savedStateHandle[KEY_ABSURDITY] = coerced
        if (!savedStateHandle.contains(KEY_TONE)) savedStateHandle[KEY_TONE] = _uiState.value.tone.name
        _uiState.update { it.copy(absurdity = coerced) }
    }

    /** Remembers the chosen settings and returns the route for the generator. */
    fun generateRoute(): String {
        val state = _uiState.value
        viewModelScope.launch { preferences.setLastGenerationSettings(state.tone, state.absurdity) }
        return Destinations.generator(state.category.id, state.tone, state.absurdity)
    }

    private companion object {
        const val KEY_TONE = "selectedTone"
        const val KEY_ABSURDITY = "selectedAbsurdity"
    }
}
