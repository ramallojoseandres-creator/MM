package com.senal.tv.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.Movie
import com.senal.tv.domain.model.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepository @Inject constructor(
    private val apiService: ApiService,
) {
    fun getMoviesPaged(genre: String? = null): Flow<PagingData<Movie>> {
        return Pager(
            config = PagingConfig(pageSize = 40, enablePlaceholders = false, prefetchDistance = 20),
            pagingSourceFactory = { MoviePagingSource(apiService, genre) },
        ).flow
    }

    suspend fun getMovieDetail(id: String): Resource<Movie> {
        return try {
            val response = apiService.getMovieDetail(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Resource.Success(body.toDomain())
            } else {
                Resource.Error("No se pudo cargar la película")
            }
        } catch (e: Exception) {
            Resource.Error("Sin conexión con el servidor")
        }
    }
}
