package com.senal.tv.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "continue_watching")
data class ContinueWatchingEntity(
    @PrimaryKey val key: String, // "$type:$id"
    val itemId: String,
    val type: String,
    val title: String,
    val imageUrl: String?,
    val progressSeconds: Long,
    val durationSeconds: Long,
    val updatedAt: Long,
)
