package com.senal.tv.domain.model

data class FavoriteItem(
    val id: String,
    val type: MediaType,
    val title: String,
    val imageUrl: String?,
    val addedAt: Long,
)

data class HistoryItem(
    val id: String,
    val type: MediaType,
    val title: String,
    val imageUrl: String?,
    val watchedAt: Long,
)

data class ContinueWatchingItem(
    val id: String,
    val type: MediaType,
    val title: String,
    val imageUrl: String?,
    val progressSeconds: Long,
    val durationSeconds: Long,
    val updatedAt: Long,
) {
    val progressFraction: Float
        get() = if (durationSeconds > 0) (progressSeconds.toFloat() / durationSeconds).coerceIn(0f, 1f) else 0f
}
