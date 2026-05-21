package com.sahyadrisiri.app.di

import android.content.Context
import com.sahyadrisiri.app.data.local.ReportDao
import com.sahyadrisiri.app.data.local.SahyadriDatabase
import com.sahyadrisiri.app.data.local.WikiDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SahyadriDatabase {
        return SahyadriDatabase.getInstance(context)
    }

    @Provides
    fun provideReportDao(database: SahyadriDatabase): ReportDao {
        return database.reportDao()
    }

    @Provides
    fun provideWikiDao(database: SahyadriDatabase): WikiDao {
        return database.wikiDao()
    }
}