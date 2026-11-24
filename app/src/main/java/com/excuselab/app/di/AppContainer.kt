package com.excuselab.app.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.excuselab.app.data.local.ExcuseDatabase
import com.excuselab.app.data.remote.OpenMeteoWeatherRepository
import com.excuselab.app.data.repository.DataStorePreferencesRepository
import com.excuselab.app.data.repository.OfflineExcuseRepository
import com.excuselab.app.domain.generator.ExcuseGenerator
import com.excuselab.app.domain.repository.ExcuseRepository
import com.excuselab.app.domain.repository.PreferencesRepository
import com.excuselab.app.domain.repository.WeatherRepository

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** Manual dependency container. Small enough that a DI framework would add more than it saves. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: ExcuseDatabase by lazy { ExcuseDatabase.build(appContext) }

    val excuseRepository: ExcuseRepository by lazy { OfflineExcuseRepository(database.excuseDao()) }
    val preferencesRepository: PreferencesRepository by lazy { DataStorePreferencesRepository(appContext.settingsDataStore) }
    val generator: ExcuseGenerator by lazy { ExcuseGenerator() }
    val weatherRepository: WeatherRepository by lazy { OpenMeteoWeatherRepository() }
}
