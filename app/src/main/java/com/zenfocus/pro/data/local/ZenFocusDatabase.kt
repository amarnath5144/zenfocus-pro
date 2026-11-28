package com.zenfocus.pro.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BlockedAppEntity::class, FocusSessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ZenFocusDatabase : RoomDatabase() {
    abstract fun zenFocusDao(): ZenFocusDao

    companion object {
        @Volatile
        private var INSTANCE: ZenFocusDatabase? = null

        fun getInstance(context: Context): ZenFocusDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ZenFocusDatabase::class.java,
                    "zenfocus_pro_sanctuary.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
