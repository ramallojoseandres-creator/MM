package com.senal.tv.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.senal.tv.data.local.dao.CatalogCacheDao
import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.toCacheEntity
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.Channel

class ChannelPagingSource(
    private val apiService: ApiService,
    private val cacheDao: CatalogCacheDao,
    private val categoryId: String?,
) : PagingSource<Int, Channel>() {

    override fun getRefreshKey(state: PagingState<Int, Channel>): Int? {
        return state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Channel> {
        val page = params.key ?: 1
        return try {
            val response = apiService.getLiveChannels(categoryId, page, params.loadSize)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                if (categoryId != null) {
                    cacheDao.insertChannels(body.items.map { it.toCacheEntity(System.currentTimeMillis()) })
                }
                val channels = body.items.map { it.toDomain() }
                LoadResult.Page(
                    data = channels,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (page >= body.totalPages || channels.isEmpty()) null else page + 1,
                )
            } else {
                fallbackToCache(page)
            }
        } catch (e: Exception) {
            fallbackToCache(page)
        }
    }

    private suspend fun fallbackToCache(page: Int): LoadResult<Int, Channel> {
        if (categoryId == null || page != 1) {
            return LoadResult.Error(Exception("No se pudieron cargar los canales"))
        }
        val cached = cacheDao.getChannelsByCategoryOnce(categoryId, 200).map { it.toDomain() }
        return if (cached.isNotEmpty()) {
            LoadResult.Page(data = cached, prevKey = null, nextKey = null)
        } else {
            LoadResult.Error(Exception("No se pudieron cargar los canales"))
        }
    }
}
