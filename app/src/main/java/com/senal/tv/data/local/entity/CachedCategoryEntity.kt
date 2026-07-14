package com.senal.tv.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_categories")
data class CachedCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val itemCount: Int?,
    val cachedAt: Long,
)
