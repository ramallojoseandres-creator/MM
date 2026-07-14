package com.senal.tv.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cached_channels",
    indices = [Index("categoryId")],
)
data class CachedChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logoUrl: String?,
    val channelNumber: Int?,
    val categoryId: String?,
    val categoryName: String?,
    val currentProgramTitle: String?,
    val currentProgramStart: Long?,
    val currentProgramEnd: Long?,
    val nextProgramTitle: String?,
    val nextProgramStart: Long?,
    val nextProgramEnd: Long?,
    val cachedAt: Long,
)
