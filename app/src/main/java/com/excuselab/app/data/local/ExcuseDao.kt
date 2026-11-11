package com.excuselab.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ExcuseDao {
    @Insert
    suspend fun insert(entity: ExcuseEntity): Long

    /** Writes a row back with its original id, e.g. to undo a removal. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ExcuseEntity)

    @Query("SELECT * FROM excuses WHERE id = :id")
    fun observe(id: Long): Flow<ExcuseEntity?>

    @Query("SELECT * FROM excuses WHERE in_history = 1 ORDER BY created_at DESC, id DESC")
    fun observeHistory(): Flow<List<ExcuseEntity>>

    @Query("SELECT * FROM excuses WHERE is_favorite = 1 ORDER BY created_at DESC, id DESC")
    fun observeFavorites(): Flow<List<ExcuseEntity>>

    @Query("SELECT * FROM excuses WHERE in_history = 1 ORDER BY created_at DESC, id DESC LIMIT 1")
    fun observeLatest(): Flow<ExcuseEntity?>

    @Query("UPDATE excuses SET is_favorite = :favorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE excuses SET in_history = 0")
    suspend fun hideAllFromHistory()

    @Query("DELETE FROM excuses WHERE in_history = 0 AND is_favorite = 0")
    suspend fun deleteOrphans()

    @Query("DELETE FROM excuses")
    suspend fun deleteAll()

    @Transaction
    suspend fun setFavorite(id: Long, favorite: Boolean) {
        updateFavorite(id, favorite)
        deleteOrphans()
    }

    @Transaction
    suspend fun clearHistory() {
        hideAllFromHistory()
        deleteOrphans()
    }
}
