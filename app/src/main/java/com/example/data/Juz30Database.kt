package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MemorizationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class Juz30Database : RoomDatabase() {
    abstract fun memorizationDao(): MemorizationDao

    companion object {
        @Volatile
        private var INSTANCE: Juz30Database? = null

        fun getInstance(context: Context): Juz30Database {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    Juz30Database::class.java,
                    "hafalan_juz30.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
