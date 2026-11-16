package com.excuselab.app.data.repository

import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.ThemeMode
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryPreferencesRepository : PreferencesRepository {

    private val theme = MutableStateFlow(ThemeMode.SYSTEM)
    private val tone = MutableStateFlow(Tone.CASUAL)
    private val absurdity = MutableStateFlow(Absurdity.DEFAULT)

    override val themeMode: Flow<ThemeMode> = theme.asStateFlow()
    override val lastTone: Flow<Tone> = tone.asStateFlow()
    override val lastAbsurdity: Flow<Int> = absurdity.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) {
        theme.value = mode
    }

    override suspend fun setLastGenerationSettings(tone: Tone, absurdity: Int) {
        this.tone.value = tone
        this.absurdity.value = Absurdity.coerce(absurdity)
    }

    override suspend fun clear() {
        theme.value = ThemeMode.SYSTEM
        tone.value = Tone.CASUAL
        absurdity.value = Absurdity.DEFAULT
    }
}
