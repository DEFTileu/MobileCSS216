package com.excuselab.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ExcuseEntity::class], version = 1, exportSchema = true)
abstract class ExcuseDatabase : RoomDatabase() {
    abstract fun excuseDao(): ExcuseDao

    companion object {
        fun build(context: Context): ExcuseDatabase =
            Room.databaseBuilder(context, ExcuseDatabase::class.java, "excuselab.db").build()
    }
}
