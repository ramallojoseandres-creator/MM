package com.senal.tv.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.Series

class SeriesPagingSource(
    private val apiService: ApiService,
    private val genre: String?,
) : PagingSource<Int, Series>() {

    override fun getRefreshKey(state: PagingState<Int, Series>): Int? {
        return state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Series> {
        val page = params.key ?: 1
        return try {
            val response = apiService.getSeries(genre, page, params.loadSize)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val series = body.items.map { it.toDomain() }
                LoadResult.Page(
                    data = series,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (page >= body.totalPages || series.isEmpty()) null else page + 1,
                )
            } else {
                LoadResult.Error(Exception("Error ${response.code()} al cargar series"))
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
