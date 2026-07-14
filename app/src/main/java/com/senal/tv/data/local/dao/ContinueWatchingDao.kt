package com.senal.tv.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.senal.tv.data.local.entity.ContinueWatchingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContinueWatchingDao {

    @Query("SELECT * FROM continue_watching ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ContinueWatchingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: ContinueWatchingEntity)

    @Query("DELETE FROM continue_watching WHERE key = :key")
    suspend fun remove(key: String)

    @Query("DELETE FROM continue_watching")
    suspend fun clearAll()
}
