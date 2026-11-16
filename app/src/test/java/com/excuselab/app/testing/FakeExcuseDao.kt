package com.excuselab.app.testing

import com.excuselab.app.data.local.ExcuseDao
import com.excuselab.app.data.local.ExcuseEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory stand-in for the Room DAO. Only the primitive queries are faked; the transactional
 * helpers (setFavorite, clearHistory) run the real default implementations from [ExcuseDao].
 */
class FakeExcuseDao : ExcuseDao {
    private val rows = MutableStateFlow<List<ExcuseEntity>>(emptyList())
    private var nextId = 1L

    val all: List<ExcuseEntity> get() = rows.value

    private fun sorted(list: List<ExcuseEntity>) = list.sortedWith(compareByDescending<ExcuseEntity> { it.createdAt }.thenByDescending { it.id })

    override suspend fun insert(entity: ExcuseEntity): Long {
        val id = nextId++
        rows.value = rows.value + entity.copy(id = id)
        return id
    }

    override suspend fun upsert(entity: ExcuseEntity) {
        rows.value = rows.value.filterNot { it.id == entity.id } + entity
        if (entity.id >= nextId) nextId = entity.id + 1
    }

    override fun observe(id: Long): Flow<ExcuseEntity?> = rows.map { list -> list.firstOrNull { it.id == id } }
    override fun observeHistory(): Flow<List<ExcuseEntity>> = rows.map { list -> sorted(list.filter { it.inHistory }) }
    override fun observeFavorites(): Flow<List<ExcuseEntity>> = rows.map { list -> sorted(list.filter { it.isFavorite }) }
    override fun observeLatest(): Flow<ExcuseEntity?> = observeHistory().map { it.firstOrNull() }

    override suspend fun updateFavorite(id: Long, favorite: Boolean) {
        rows.value = rows.value.map { if (it.id == id) it.copy(isFavorite = favorite) else it }
    }

    override suspend fun hideAllFromHistory() {
        rows.value = rows.value.map { it.copy(inHistory = false) }
    }

    override suspend fun deleteOrphans() {
        rows.value = rows.value.filter { it.inHistory || it.isFavorite }
    }

    override suspend fun deleteAll() {
        rows.value = emptyList()
    }
}
