package com.senal.tv.data.repository

import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.Resource
import com.senal.tv.domain.model.SearchResults
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository @Inject constructor(
    private val apiService: ApiService,
) {
    suspend fun search(query: String): Resource<SearchResults> {
        if (query.isBlank()) {
            return Resource.Success(SearchResults(emptyList(), emptyList(), emptyList()))
        }
        return try {
            val response = apiService.search(query)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Resource.Success(
                    SearchResults(
                        channels = body.channels.map { it.toDomain() },
                        movies = body.movies.map { it.toDomain() },
                        series = body.series.map { it.toDomain() },
                    ),
                )
            } else {
                Resource.Error("No se pudo completar la búsqueda")
            }
        } catch (e: Exception) {
            Resource.Error("Sin conexión con el servidor")
        }
    }
}
