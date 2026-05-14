package com.sahyadri.forestsentinel.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AlertEntity::class], version = 1, exportSchema = false)
abstract class AlertDatabase : RoomDatabase() {
    abstract fun dao(): AlertDao

    companion object {
        @Volatile private var INSTANCE: AlertDatabase? = null
        fun get(context: Context): AlertDatabase = INSTANCE ?: synchronized(this) {
            Room.databaseBuilder(context.applicationContext, AlertDatabase::class.java, "alerts.db")
                .fallbackToDestructiveMigration()
                .build().also { INSTANCE = it }
        }
    }
}
