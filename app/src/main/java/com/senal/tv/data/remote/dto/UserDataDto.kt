package com.senal.tv.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class FavoriteItemDto(
    val id: String,
    val type: String,
    val title: String,
    val imageUrl: String? = null,
    val addedAt: Long = 0L,
)

@Serializable
data class AddFavoriteRequest(
    val id: String,
    val type: String,
)

@Serializable
data class HistoryItemDto(
    val id: String,
    val type: String,
    val title: String,
    val imageUrl: String? = null,
    val watchedAt: Long = 0L,
)

@Serializable
data class ContinueItemDto(
    val id: String,
    val type: String,
    val title: String,
    val imageUrl: String? = null,
    val progressSeconds: Long = 0L,
    val durationSeconds: Long = 0L,
    val updatedAt: Long = 0L,
)
