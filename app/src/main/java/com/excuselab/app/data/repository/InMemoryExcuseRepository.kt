package com.excuselab.app.data.repository

import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.model.GeneratedExcuse
import com.excuselab.app.domain.repository.ExcuseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class InMemoryExcuseRepository(
    private val clock: () -> Long = System::currentTimeMillis,
) : ExcuseRepository {

    private val records = MutableStateFlow<Map<Long, ExcuseRecord>>(emptyMap())
    private var nextId = 1L

    override suspend fun saveToHistory(excuse: GeneratedExcuse): Long {
        val id = nextId++
        val record = ExcuseRecord(
            id = id,
            text = excuse.text,
            categoryId = excuse.categoryId,
            tone = excuse.tone,
            absurdity = excuse.absurdity,
            createdAt = clock(),
            isFavorite = false,
            inHistory = true,
        )
        records.update { it + (id to record) }
        return id
    }

    override fun observeExcuse(id: Long): Flow<ExcuseRecord?> = records.map { it[id] }

    override fun observeHistory(): Flow<List<ExcuseRecord>> = records.map { values ->
        values.values.filter { it.inHistory }
            .sortedWith(compareByDescending<ExcuseRecord> { it.createdAt }.thenByDescending { it.id })
    }

    override fun observeFavorites(): Flow<List<ExcuseRecord>> = records.map { values ->
        values.values.filter { it.isFavorite }
            .sortedWith(compareByDescending<ExcuseRecord> { it.createdAt }.thenByDescending { it.id })
    }

    override fun observeLatest(): Flow<ExcuseRecord?> = observeHistory().map { it.firstOrNull() }

    override suspend fun setFavorite(id: Long, favorite: Boolean) {
        records.update { values ->
            val record = values[id] ?: return@update values
            val updated = record.copy(isFavorite = favorite)
            if (!updated.isFavorite && !updated.inHistory) values - id else values + (id to updated)
        }
    }

    override suspend fun restore(record: ExcuseRecord) {
        nextId = maxOf(nextId, record.id + 1)
        records.update { it + (record.id to record) }
    }

    override suspend fun clearHistory() {
        records.update { values ->
            values.mapValues { (_, record) -> record.copy(inHistory = false) }
                .filterValues { it.isFavorite }
        }
    }

    override suspend fun clearAll() {
        records.value = emptyMap()
    }
}
