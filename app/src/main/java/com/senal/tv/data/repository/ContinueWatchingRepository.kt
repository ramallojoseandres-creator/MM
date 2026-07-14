package com.senal.tv.data.repository

import com.senal.tv.data.local.dao.ContinueWatchingDao
import com.senal.tv.data.local.entity.ContinueWatchingEntity
import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.ContinueWatchingItem
import com.senal.tv.domain.model.MediaType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private const val COMPLETED_THRESHOLD = 0.95f

@Singleton
class ContinueWatchingRepository @Inject constructor(
    private val apiService: ApiService,
    private val continueWatchingDao: ContinueWatchingDao,
) {
    fun observeAll(): Flow<List<ContinueWatchingItem>> =
        continueWatchingDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun saveProgress(
        id: String,
        type: MediaType,
        title: String,
        imageUrl: String?,
        progressSeconds: Long,
        durationSeconds: Long,
    ) {
        val key = "${type.apiValue}:$id"
        val isFinished = durationSeconds > 0 && progressSeconds.toFloat() / durationSeconds >= COMPLETED_THRESHOLD
        if (isFinished) {
            continueWatchingDao.remove(key)
        } else {
            continueWatchingDao.upsert(
                ContinueWatchingEntity(
                    key = key,
                    itemId = id,
                    type = type.apiValue,
                    title = title,
                    imageUrl = imageUrl,
                    progressSeconds = progressSeconds,
                    durationSeconds = durationSeconds,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun refreshFromServer() {
        try {
            val response = apiService.getContinueWatching()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                body.forEach { dto ->
                    continueWatchingDao.upsert(
                        ContinueWatchingEntity(
                            key = "${dto.type}:${dto.id}",
                            itemId = dto.id,
                            type = dto.type,
                            title = dto.title,
                            imageUrl = dto.imageUrl,
                            progressSeconds = dto.progressSeconds,
                            durationSeconds = dto.durationSeconds,
                            updatedAt = dto.updatedAt,
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            // Keep local cache.
        }
    }
}
