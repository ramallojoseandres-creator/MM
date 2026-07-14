package com.senal.tv.data.repository

import com.senal.tv.data.local.dao.HistoryDao
import com.senal.tv.data.local.entity.HistoryEntity
import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.HistoryItem
import com.senal.tv.domain.model.MediaType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepository @Inject constructor(
    private val apiService: ApiService,
    private val historyDao: HistoryDao,
) {
    fun observeRecent(limit: Int = 50): Flow<List<HistoryItem>> =
        historyDao.observeRecent(limit).map { list -> list.map { it.toDomain() } }

    suspend fun recordView(id: String, type: MediaType, title: String, imageUrl: String?) {
        historyDao.upsert(
            HistoryEntity(
                key = "${type.apiValue}:$id",
                itemId = id,
                type = type.apiValue,
                title = title,
                imageUrl = imageUrl,
                watchedAt = System.currentTimeMillis(),
            ),
        )
        historyDao.trimTo(100)
    }

    suspend fun refreshFromServer() {
        try {
            val response = apiService.getHistory()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                body.forEach { dto ->
                    historyDao.upsert(
                        HistoryEntity(
                            key = "${dto.type}:${dto.id}",
                            itemId = dto.id,
                            type = dto.type,
                            title = dto.title,
                            imageUrl = dto.imageUrl,
                            watchedAt = dto.watchedAt,
                        ),
                    )
                }
                historyDao.trimTo(100)
            }
        } catch (_: Exception) {
            // Keep local cache.
        }
    }
}
