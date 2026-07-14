package com.senal.tv.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.Resource
import com.senal.tv.domain.model.Series
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SeriesRepository @Inject constructor(
    private val apiService: ApiService,
) {
    fun getSeriesPaged(genre: String? = null): Flow<PagingData<Series>> {
        return Pager(
            config = PagingConfig(pageSize = 40, enablePlaceholders = false, prefetchDistance = 20),
            pagingSourceFactory = { SeriesPagingSource(apiService, genre) },
        ).flow
    }

    suspend fun getSeriesDetail(id: String): Resource<Series> {
        return try {
            val response = apiService.getSeriesDetail(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Resource.Success(body.toDomain())
            } else {
                Resource.Error("No se pudo cargar la serie")
            }
        } catch (e: Exception) {
            Resource.Error("Sin conexión con el servidor")
        }
    }
}
