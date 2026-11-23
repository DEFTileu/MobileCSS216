package com.excuselab.app.data.repository

import com.excuselab.app.data.local.ExcuseDao
import com.excuselab.app.data.local.ExcuseEntity
import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.model.GeneratedExcuse
import com.excuselab.app.domain.model.Tone
import com.excuselab.app.domain.repository.ExcuseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineExcuseRepository(
    private val dao: ExcuseDao,
    private val clock: () -> Long = System::currentTimeMillis,
) : ExcuseRepository {

    override suspend fun saveToHistory(excuse: GeneratedExcuse): Long = dao.insert(
        ExcuseEntity(
            text = excuse.text,
            categoryId = excuse.categoryId,
            tone = excuse.tone.name,
            absurdity = excuse.absurdity,
            createdAt = clock(),
        ),
    )

    override fun observeExcuse(id: Long): Flow<ExcuseRecord?> = dao.observe(id).map { it?.toRecord() }
    override fun observeHistory(): Flow<List<ExcuseRecord>> = dao.observeHistory().map { list -> list.map { it.toRecord() } }
    override fun observeFavorites(): Flow<List<ExcuseRecord>> = dao.observeFavorites().map { list -> list.map { it.toRecord() } }
    override fun observeLatest(): Flow<ExcuseRecord?> = dao.observeLatest().map { it?.toRecord() }

    override suspend fun setFavorite(id: Long, favorite: Boolean) = dao.setFavorite(id, favorite)
    override suspend fun restore(record: ExcuseRecord) = dao.upsert(
        ExcuseEntity(
            id = record.id,
            text = record.text,
            categoryId = record.categoryId,
            tone = record.tone.name,
            absurdity = record.absurdity,
            createdAt = record.createdAt,
            isFavorite = record.isFavorite,
            inHistory = record.inHistory,
        ),
    )

    override suspend fun clearHistory() = dao.clearHistory()
    override suspend fun clearAll() = dao.deleteAll()
}

internal fun ExcuseEntity.toRecord() = ExcuseRecord(
    id = id,
    text = text,
    categoryId = categoryId,
    tone = Tone.fromName(tone),
    absurdity = absurdity,
    createdAt = createdAt,
    isFavorite = isFavorite,
    inHistory = inHistory,
)
