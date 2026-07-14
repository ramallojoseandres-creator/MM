package com.senal.tv.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.Movie

class MoviePagingSource(
    private val apiService: ApiService,
    private val genre: String?,
) : PagingSource<Int, Movie>() {

    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? {
        return state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: 1
        return try {
            val response = apiService.getMovies(genre, page, params.loadSize)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val movies = body.items.map { it.toDomain() }
                LoadResult.Page(
                    data = movies,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (page >= body.totalPages || movies.isEmpty()) null else page + 1,
                )
            } else {
                LoadResult.Error(Exception("Error ${response.code()} al cargar películas"))
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
