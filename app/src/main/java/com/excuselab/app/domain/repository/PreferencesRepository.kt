package com.excuselab.app.domain.repository

import com.excuselab.app.domain.model.ThemeMode
import com.excuselab.app.domain.model.Tone
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val themeMode: Flow<ThemeMode>
    val lastTone: Flow<Tone>
    val lastAbsurdity: Flow<Int>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLastGenerationSettings(tone: Tone, absurdity: Int)
    suspend fun clear()
}
