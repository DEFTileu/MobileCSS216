package com.excuselab.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.ThemeMode
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

class DataStorePreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {

    private val prefs: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val themeMode: Flow<ThemeMode> =
        prefs.map { ThemeMode.fromName(it[THEME]) }.distinctUntilChanged()

    override val lastTone: Flow<Tone> =
        prefs.map { Tone.fromName(it[TONE]) }.distinctUntilChanged()

    override val lastAbsurdity: Flow<Int> =
        prefs.map { Absurdity.coerce(it[ABSURDITY] ?: Absurdity.DEFAULT) }.distinctUntilChanged()

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME] = mode.name }
    }

    override suspend fun setLastGenerationSettings(tone: Tone, absurdity: Int) {
        dataStore.edit {
            it[TONE] = tone.name
            it[ABSURDITY] = Absurdity.coerce(absurdity)
        }
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val THEME = stringPreferencesKey("theme_mode")
        val TONE = stringPreferencesKey("last_tone")
        val ABSURDITY = intPreferencesKey("last_absurdity")
    }
}
