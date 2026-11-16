package com.excuselab.app.domain.repository

import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.model.GeneratedExcuse
import kotlinx.coroutines.flow.Flow

interface ExcuseRepository {
    /** Stores a freshly generated excuse in history and returns its new id. */
    suspend fun saveToHistory(excuse: GeneratedExcuse): Long

    fun observeExcuse(id: Long): Flow<ExcuseRecord?>
    fun observeHistory(): Flow<List<ExcuseRecord>>
    fun observeFavorites(): Flow<List<ExcuseRecord>>
    fun observeLatest(): Flow<ExcuseRecord?>

    suspend fun setFavorite(id: Long, favorite: Boolean)
    suspend fun clearHistory()
    suspend fun clearAll()
}
