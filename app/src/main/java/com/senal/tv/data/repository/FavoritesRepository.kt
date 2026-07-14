package com.senal.tv.data.repository

import com.senal.tv.data.local.dao.FavoriteDao
import com.senal.tv.data.local.entity.FavoriteEntity
import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.remote.dto.AddFavoriteRequest
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.FavoriteItem
import com.senal.tv.domain.model.MediaType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritesRepository @Inject constructor(
    private val apiService: ApiService,
    private val favoriteDao: FavoriteDao,
) {
    fun observeFavorites(): Flow<List<FavoriteItem>> =
        favoriteDao.observeFavorites().map { list -> list.map { it.toDomain() } }

    fun observeFavoritesByType(type: MediaType): Flow<List<FavoriteItem>> =
        favoriteDao.observeFavoritesByType(type.apiValue).map { list -> list.map { it.toDomain() } }

    suspend fun isFavorite(id: String, type: MediaType): Boolean =
        favoriteDao.isFavorite("${type.apiValue}:$id")

    /** Toggles favorite state locally (source of truth, duplicate-safe via primary key) and syncs with the server. */
    suspend fun toggleFavorite(id: String, type: MediaType, title: String, imageUrl: String?) {
        val key = "${type.apiValue}:$id"
        val alreadyFavorite = favoriteDao.isFavorite(key)
        if (alreadyFavorite) {
            favoriteDao.deleteByKey(key)
        } else {
            favoriteDao.upsert(
                FavoriteEntity(
                    key = key,
                    itemId = id,
                    type = type.apiValue,
                    title = title,
                    imageUrl = imageUrl,
                    addedAt = System.currentTimeMillis(),
                ),
            )
        }
        try {
            apiService.toggleFavorite(AddFavoriteRequest(id = id, type = type.apiValue))
        } catch (_: Exception) {
            // Local state already updated; will reconcile on next refreshFromServer().
        }
    }

    suspend fun refreshFromServer() {
        try {
            val response = apiService.getFavorites()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                body.forEach { dto ->
                    favoriteDao.upsert(
                        FavoriteEntity(
                            key = "${dto.type}:${dto.id}",
                            itemId = dto.id,
                            type = dto.type,
                            title = dto.title,
                            imageUrl = dto.imageUrl,
                            addedAt = dto.addedAt,
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            // Keep local cache; will retry on next app foreground.
        }
    }
}
