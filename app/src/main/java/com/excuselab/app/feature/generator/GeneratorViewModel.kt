package com.excuselab.app.feature.generator

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.excuselab.app.core.navigation.Destinations
import com.excuselab.app.domain.generator.ExcuseGenerator
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.Category
import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.model.ExcuseRequest
import com.excuselab.app.domain.model.GeneratedExcuse
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.domain.repository.ExcuseRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GeneratorUiState(
    val category: Category,
    val tone: Tone,
    val absurdity: Int,
    val excuse: ExcuseRecord? = null,
    val isGenerating: Boolean = true,
    /** How many times "Make It Worse" was used past the maximum level. */
    val escalations: Int = 0,
    val errorMessage: String? = null,
) {
    val isMaxAbsurdity: Boolean get() = absurdity >= Absurdity.MAX
}

@OptIn(ExperimentalCoroutinesApi::class)
class GeneratorViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: ExcuseRepository,
    private val generator: ExcuseGenerator,
) : ViewModel() {

    private val category = Categories.byId(savedStateHandle[Destinations.ARG_CATEGORY_ID])
    private val tone = Tone.fromName(savedStateHandle[Destinations.ARG_TONE])
    private val requestedAbsurdity = Absurdity.coerce(savedStateHandle[Destinations.ARG_ABSURDITY] ?: Absurdity.DEFAULT)

    private val currentId = savedStateHandle.getStateFlow(KEY_EXCUSE_ID, NO_ID)
    private val absurdity = savedStateHandle.getStateFlow(KEY_ABSURDITY, requestedAbsurdity)
    private val escalations = savedStateHandle.getStateFlow(KEY_ESCALATIONS, 0)
    private val isGenerating = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    /** Newest excuse, shown immediately while it is still being written to the database. */
    private val pending = MutableStateFlow<GeneratedExcuse?>(null)

    /** Last excuse produced in this session, used to avoid repeats and to escalate. */
    private var lastGenerated: GeneratedExcuse? = null

    private val displayedExcuse = combine(
        currentId.flatMapLatest { id -> if (id == NO_ID) flowOf(null) else repository.observeExcuse(id) },
        pending,
    ) { stored, newest ->
        // Until the stored row catches up with the newest excuse, show the newest one directly.
        if (newest != null && stored?.text != newest.text) newest.toTransientRecord() else stored
    }

    val uiState: StateFlow<GeneratorUiState> = combine(
        displayedExcuse,
        absurdity,
        escalations,
        isGenerating,
        errorMessage,
    ) { excuse, level, escalationCount, generating, error ->
        GeneratorUiState(
            category = category,
            tone = tone,
            absurdity = level,
            excuse = excuse,
            isGenerating = generating || (excuse == null && error == null),
            errorMessage = error,
            escalations = escalationCount,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        GeneratorUiState(category, tone, requestedAbsurdity),
    )

    init {
        // A restored screen keeps its excuse; a fresh one generates immediately.
        if (currentId.value == NO_ID) generateAgain()
    }

    fun generateAgain() {
        produce { previous ->
            generator.generate(ExcuseRequest(category.id, tone, absurdity.value), previous?.text)
        }
    }

    fun retrySave() {
        val unsaved = pending.value ?: return
        produce { unsaved }
    }

    fun makeItWorse() {
        produce { previous ->
            if (previous == null) {
                generator.generate(ExcuseRequest(category.id, tone, absurdity.value + 1))
            } else {
                if (previous.absurdity >= Absurdity.MAX) savedStateHandle[KEY_ESCALATIONS] = escalations.value + 1
                generator.makeItWorse(previous)
            }
        }
    }

    fun toggleFavorite() {
        if (isGenerating.value || errorMessage.value != null) return
        viewModelScope.launch {
            val id = currentId.value.takeIf { it != NO_ID } ?: return@launch
            val record = repository.observeExcuse(id).first() ?: return@launch
            repository.setFavorite(id, !record.isFavorite)
        }
    }

    private fun produce(create: (previous: GeneratedExcuse?) -> GeneratedExcuse) {
        if (isGenerating.value) return
        isGenerating.value = true
        errorMessage.value = null
        viewModelScope.launch {
            try {
                val previous = lastGenerated ?: restoredExcuse()
                val excuse = create(previous)
                lastGenerated = excuse
                savedStateHandle[KEY_ABSURDITY] = excuse.absurdity
                pending.value = excuse
                val id = repository.saveToHistory(excuse)
                savedStateHandle[KEY_EXCUSE_ID] = id
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                errorMessage.value = "Could not save this excuse. Try again."
            } finally {
                isGenerating.value = false
            }
        }
    }

    private suspend fun restoredExcuse(): GeneratedExcuse? {
        val id = currentId.value.takeIf { it != NO_ID } ?: return null
        val record = repository.observeExcuse(id).first() ?: return null
        return GeneratedExcuse(record.text, record.categoryId, record.tone, record.absurdity)
    }

    private fun GeneratedExcuse.toTransientRecord() = ExcuseRecord(
        id = NO_ID,
        text = text,
        categoryId = categoryId,
        tone = tone,
        absurdity = absurdity,
        createdAt = System.currentTimeMillis(),
        isFavorite = false,
        inHistory = true,
    )

    private companion object {
        const val NO_ID = -1L
        const val KEY_EXCUSE_ID = "currentExcuseId"
        const val KEY_ABSURDITY = "currentAbsurdity"
        const val KEY_ESCALATIONS = "escalations"
    }
}
