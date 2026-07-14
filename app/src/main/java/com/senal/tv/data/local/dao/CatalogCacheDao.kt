package com.senal.tv.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.senal.tv.data.local.entity.CachedCategoryEntity
import com.senal.tv.data.local.entity.CachedChannelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogCacheDao {

    @Query("SELECT * FROM cached_categories ORDER BY name ASC")
    fun observeCategories(): Flow<List<CachedCategoryEntity>>

    @Query("SELECT * FROM cached_categories ORDER BY name ASC")
    suspend fun getCategoriesOnce(): List<CachedCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CachedCategoryEntity>)

    @Query("SELECT * FROM cached_channels WHERE categoryId = :categoryId ORDER BY channelNumber ASC")
    fun observeChannelsByCategory(categoryId: String): Flow<List<CachedChannelEntity>>

    @Query("SELECT * FROM cached_channels WHERE categoryId = :categoryId ORDER BY channelNumber ASC LIMIT :limit")
    suspend fun getChannelsByCategoryOnce(categoryId: String, limit: Int): List<CachedChannelEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<CachedChannelEntity>)

    @Query("DELETE FROM cached_channels WHERE categoryId = :categoryId")
    suspend fun clearCategory(categoryId: String)
}
