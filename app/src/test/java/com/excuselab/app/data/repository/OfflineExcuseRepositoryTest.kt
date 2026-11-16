package com.excuselab.app.data.repository

import com.excuselab.app.domain.model.GeneratedExcuse
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.testing.FakeExcuseDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineExcuseRepositoryTest {

    private var now = 1_000L
    private val dao = FakeExcuseDao()
    private val repository = OfflineExcuseRepository(dao) { now++ }

    private fun excuse(text: String) = GeneratedExcuse(text, "late_class", Tone.DRAMATIC, 3)

    @Test
    fun savedExcuseAppearsInHistoryNewestFirst() = runTest {
        repository.saveToHistory(excuse("first"))
        repository.saveToHistory(excuse("second"))

        val history = repository.observeHistory().first()
        assertEquals(listOf("second", "first"), history.map { it.text })
        assertEquals(Tone.DRAMATIC, history.first().tone)
        assertEquals("second", repository.observeLatest().first()?.text)
    }

    @Test
    fun favoritingAddsToFavorites() = runTest {
        val id = repository.saveToHistory(excuse("keep me"))
        repository.setFavorite(id, true)

        val favorites = repository.observeFavorites().first()
        assertEquals(listOf("keep me"), favorites.map { it.text })
        assertTrue(favorites.single().isFavorite)
    }

    @Test
    fun clearingHistoryKeepsFavorites() = runTest {
        val favoriteId = repository.saveToHistory(excuse("favorite"))
        repository.saveToHistory(excuse("throwaway"))
        repository.setFavorite(favoriteId, true)

        repository.clearHistory()

        assertTrue(repository.observeHistory().first().isEmpty())
        assertEquals(listOf("favorite"), repository.observeFavorites().first().map { it.text })
        assertEquals(1, dao.all.size)
    }

    @Test
    fun removingFavoriteAfterHistoryClearDeletesRow() = runTest {
        val id = repository.saveToHistory(excuse("gone soon"))
        repository.setFavorite(id, true)
        repository.clearHistory()

        repository.setFavorite(id, false)

        assertTrue(dao.all.isEmpty())
        assertNull(repository.observeExcuse(id).first())
    }

    @Test
    fun removingFavoriteKeepsHistoryEntry() = runTest {
        val id = repository.saveToHistory(excuse("still in history"))
        repository.setFavorite(id, true)
        repository.setFavorite(id, false)

        assertTrue(repository.observeFavorites().first().isEmpty())
        assertEquals(listOf("still in history"), repository.observeHistory().first().map { it.text })
    }

    @Test
    fun clearAllRemovesEverything() = runTest {
        val id = repository.saveToHistory(excuse("a"))
        repository.setFavorite(id, true)
        repository.saveToHistory(excuse("b"))

        repository.clearAll()

        assertTrue(repository.observeHistory().first().isEmpty())
        assertTrue(repository.observeFavorites().first().isEmpty())
    }
}
