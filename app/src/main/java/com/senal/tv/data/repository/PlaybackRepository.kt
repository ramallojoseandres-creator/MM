package com.senal.tv.data.repository

import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.remote.dto.PlaybackRequest
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.MediaType
import com.senal.tv.domain.model.PlaybackInfo
import com.senal.tv.domain.model.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackRepository @Inject constructor(
    private val apiService: ApiService,
) {
    suspend fun getPlaybackInfo(
        id: String,
        type: MediaType,
        startPositionSeconds: Long? = null,
    ): Resource<PlaybackInfo> {
        return try {
            val response = apiService.getPlaybackInfo(
                id,
                PlaybackRequest(type = type.apiValue, startPositionSeconds = startPositionSeconds),
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Resource.Success(body.toDomain())
            } else {
                Resource.Error("No se pudo iniciar la reproducción")
            }
        } catch (e: Exception) {
            Resource.Error("Sin conexión con el servidor")
        }
    }
}
