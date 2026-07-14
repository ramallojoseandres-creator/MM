package com.senal.tv.di

import android.content.Context
import androidx.room.Room
import com.senal.tv.data.local.SenalDatabase
import com.senal.tv.data.local.dao.CatalogCacheDao
import com.senal.tv.data.local.dao.ContinueWatchingDao
import com.senal.tv.data.local.dao.FavoriteDao
import com.senal.tv.data.local.dao.HistoryDao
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
    fun provideDatabase(@ApplicationContext context: Context): SenalDatabase {
        return Room.databaseBuilder(context, SenalDatabase::class.java, "senal_tv.db")
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideFavoriteDao(db: SenalDatabase): FavoriteDao = db.favoriteDao()

    @Provides
    fun provideHistoryDao(db: SenalDatabase): HistoryDao = db.historyDao()

    @Provides
    fun provideContinueWatchingDao(db: SenalDatabase): ContinueWatchingDao = db.continueWatchingDao()

    @Provides
    fun provideCatalogCacheDao(db: SenalDatabase): CatalogCacheDao = db.catalogCacheDao()
}
