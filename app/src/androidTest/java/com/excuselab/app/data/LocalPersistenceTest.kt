package com.excuselab.app.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.excuselab.app.data.local.ExcuseDatabase
import com.excuselab.app.data.repository.DataStorePreferencesRepository
import com.excuselab.app.data.repository.OfflineExcuseRepository
import com.excuselab.app.domain.model.GeneratedExcuse
import com.excuselab.app.domain.model.ThemeMode
import com.excuselab.app.domain.model.Tone
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalPersistenceTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun roomKeepsHistoryAndFavoriteAfterReopening() {
        runBlocking {
            val name = "persistence-test-${UUID.randomUUID()}.db"
            try {
                val favoriteId = withDatabase(name) { repository ->
                    repository.saveToHistory(GeneratedExcuse("Traffic jam", "late_work", Tone.CASUAL, 1))
                    val id = repository.saveToHistory(GeneratedExcuse("Broken alarm", "late_work", Tone.CASUAL, 1))
                    repository.setFavorite(id, true)
                    id
                }

                withDatabase(name) { repository ->
                    assertEquals(2, repository.observeHistory().first().size)
                    assertEquals("Broken alarm", repository.observeFavorites().first().single().text)

                    repository.clearHistory()
                    assertTrue(repository.observeHistory().first().isEmpty())
                    assertEquals(favoriteId, repository.observeFavorites().first().single().id)

                    repository.setFavorite(favoriteId, false)
                    assertNull(repository.observeExcuse(favoriteId).first())
                    assertTrue(repository.observeFavorites().first().isEmpty())
                }
            } finally {
                context.deleteDatabase(name)
            }
        }
    }

    @Test
    fun dataStoreKeepsPreferencesAfterReopening() {
        runBlocking {
            val file = File(context.cacheDir, "settings-test-${UUID.randomUUID()}.preferences_pb")
            try {
                withPreferences(file) { repository ->
                    repository.setThemeMode(ThemeMode.DARK)
                    repository.setLastGenerationSettings(Tone.DRAMATIC, 4)
                }

                withPreferences(file) { repository ->
                    assertEquals(ThemeMode.DARK, repository.themeMode.first())
                    assertEquals(Tone.DRAMATIC, repository.lastTone.first())
                    assertEquals(4, repository.lastAbsurdity.first())
                    repository.clear()
                    assertEquals(ThemeMode.SYSTEM, repository.themeMode.first())
                }
            } finally {
                file.delete()
            }
        }
    }

    private suspend fun <T> withDatabase(
        name: String,
        block: suspend (OfflineExcuseRepository) -> T,
    ): T {
        val database = Room.databaseBuilder(context, ExcuseDatabase::class.java, name).build()
        try {
            return block(OfflineExcuseRepository(database.excuseDao()))
        } finally {
            database.close()
        }
    }

    private suspend fun withPreferences(
        file: File,
        block: suspend (DataStorePreferencesRepository) -> Unit,
    ) {
        val job = Job()
        val scope = CoroutineScope(Dispatchers.IO + job)
        try {
            val dataStore = PreferenceDataStoreFactory.create(scope = scope) { file }
            block(DataStorePreferencesRepository(dataStore))
        } finally {
            job.cancelAndJoin()
        }
    }
}
