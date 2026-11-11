package com.excuselab.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One generated excuse. A row lives as long as it is in history or marked as a favorite, so
 * clearing history never deletes favorites.
 */
@Entity(
    tableName = "excuses",
    indices = [Index("created_at"), Index("is_favorite")],
)
data class ExcuseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    @ColumnInfo(name = "category_id") val categoryId: String,
    val tone: String,
    val absurdity: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "in_history") val inHistory: Boolean = true,
)
