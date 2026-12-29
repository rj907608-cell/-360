package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DirectorateEntity::class,
        StationEntity::class,
        AreaEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AlDalilDatabase : RoomDatabase() {
    abstract fun directoryDao(): DirectoryDao

    companion object {
        private const val DB_NAME = "al_dalil_directory.db"

        @Volatile
        private var instance: AlDalilDatabase? = null

        fun getInstance(context: Context): AlDalilDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AlDalilDatabase::class.java,
                    DB_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
