package com.sahyadrisiri.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.Room

@Database(
    entities = [ReportEntity::class, WikiArticleEntity::class],
    version = 2,
    exportSchema = false
)
abstract class SahyadriDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao
    abstract fun wikiDao(): WikiDao

    companion object {
        @Volatile private var INSTANCE: SahyadriDatabase? = null

        fun getInstance(context: Context): SahyadriDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    SahyadriDatabase::class.java,
                    "sahyadri_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}