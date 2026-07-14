package com.senal.tv.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.senal.tv.data.local.dao.CatalogCacheDao
import com.senal.tv.data.local.dao.ContinueWatchingDao
import com.senal.tv.data.local.dao.FavoriteDao
import com.senal.tv.data.local.dao.HistoryDao
import com.senal.tv.data.local.entity.CachedCategoryEntity
import com.senal.tv.data.local.entity.CachedChannelEntity
import com.senal.tv.data.local.entity.ContinueWatchingEntity
import com.senal.tv.data.local.entity.FavoriteEntity
import com.senal.tv.data.local.entity.HistoryEntity

@Database(
    entities = [
        FavoriteEntity::class,
        HistoryEntity::class,
        ContinueWatchingEntity::class,
        CachedCategoryEntity::class,
        CachedChannelEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class SenalDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun historyDao(): HistoryDao
    abstract fun continueWatchingDao(): ContinueWatchingDao
    abstract fun catalogCacheDao(): CatalogCacheDao
}
