package com.senal.tv.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.senal.tv.data.local.dao.CatalogCacheDao
import com.senal.tv.data.remote.ApiService
import com.senal.tv.data.toCacheEntity
import com.senal.tv.data.toDomain
import com.senal.tv.domain.model.Category
import com.senal.tv.domain.model.Channel
import com.senal.tv.domain.model.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiveRepository @Inject constructor(
    private val apiService: ApiService,
    private val cacheDao: CatalogCacheDao,
) {
    /** Categories are only fetched once the "TV EN VIVO" section is entered — never on app start. */
    fun getCategories(): Flow<Resource<List<Category>>> = flow {
        try {
            val response = apiService.getLiveCategories()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                cacheDao.insertCategories(body.map { it.toCacheEntity(System.currentTimeMillis()) })
                emit(Resource.Success(body.map { it.toDomain() }))
            } else {
                emitCachedCategories()
            }
        } catch (e: Exception) {
            emitCachedCategories()
        }
    }

    private suspend fun FlowCollector<Resource<List<Category>>>.emitCachedCategories() {
        val cached = cacheDao.getCategoriesOnce().map { it.toDomain() }
        if (cached.isNotEmpty()) {
            emit(Resource.Success(cached))
        } else {
            emit(Resource.Error("No se pudieron cargar las categorías"))
        }
    }

    fun getChannelsPaged(categoryId: String?): Flow<PagingData<Channel>> {
        return Pager(
            config = PagingConfig(pageSize = 60, enablePlaceholders = false, prefetchDistance = 30),
            pagingSourceFactory = { ChannelPagingSource(apiService, cacheDao, categoryId) },
        ).flow
    }
}
