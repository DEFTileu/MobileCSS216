package com.excuselab.app.testing

import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.ThemeMode
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakePreferencesRepository(
    tone: Tone = Tone.CASUAL,
    absurdity: Int = Absurdity.DEFAULT,
) : PreferencesRepository {
    override val themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    override val lastTone = MutableStateFlow(tone)
    override val lastAbsurdity = MutableStateFlow(absurdity)

    override suspend fun setThemeMode(mode: ThemeMode) {
        themeMode.value = mode
    }

    override suspend fun setLastGenerationSettings(tone: Tone, absurdity: Int) {
        lastTone.value = tone
        lastAbsurdity.value = absurdity
    }

    override suspend fun clear() {
        themeMode.value = ThemeMode.SYSTEM
        lastTone.value = Tone.CASUAL
        lastAbsurdity.value = Absurdity.DEFAULT
    }
}
