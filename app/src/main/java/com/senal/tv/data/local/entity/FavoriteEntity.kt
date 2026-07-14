package com.senal.tv.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val key: String, // "$type:$id" avoids duplicates
    val itemId: String,
    val type: String,
    val title: String,
    val imageUrl: String?,
    val addedAt: Long,
)
