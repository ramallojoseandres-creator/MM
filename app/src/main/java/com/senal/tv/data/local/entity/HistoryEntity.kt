package com.senal.tv.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey val key: String, // "$type:$id"
    val itemId: String,
    val type: String,
    val title: String,
    val imageUrl: String?,
    val watchedAt: Long,
)
