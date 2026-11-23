package com.excuselab.app.di

import android.content.Context
import com.excuselab.app.data.local.ExcuseDatabase
import com.excuselab.app.data.repository.InMemoryPreferencesRepository
import com.excuselab.app.data.repository.OfflineExcuseRepository
import com.excuselab.app.domain.generator.ExcuseGenerator
import com.excuselab.app.domain.repository.ExcuseRepository
import com.excuselab.app.domain.repository.PreferencesRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database: ExcuseDatabase by lazy { ExcuseDatabase.build(appContext) }

    val excuseRepository: ExcuseRepository by lazy { OfflineExcuseRepository(database.excuseDao()) }
    val preferencesRepository: PreferencesRepository by lazy { InMemoryPreferencesRepository() }
    val generator: ExcuseGenerator by lazy { ExcuseGenerator() }
}
