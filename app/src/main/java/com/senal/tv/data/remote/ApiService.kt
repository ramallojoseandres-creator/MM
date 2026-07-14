package com.senal.tv.data.remote

import com.senal.tv.data.remote.dto.AddFavoriteRequest
import com.senal.tv.data.remote.dto.CategoryDto
import com.senal.tv.data.remote.dto.ChannelDto
import com.senal.tv.data.remote.dto.ContinueItemDto
import com.senal.tv.data.remote.dto.FavoriteItemDto
import com.senal.tv.data.remote.dto.HistoryItemDto
import com.senal.tv.data.remote.dto.LoginRequest
import com.senal.tv.data.remote.dto.LoginResponse
import com.senal.tv.data.remote.dto.MovieDto
import com.senal.tv.data.remote.dto.PagedResponse
import com.senal.tv.data.remote.dto.PlaybackRequest
import com.senal.tv.data.remote.dto.PlaybackResponse
import com.senal.tv.data.remote.dto.SearchResponse
import com.senal.tv.data.remote.dto.SeriesDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/catalog/live/categories")
    suspend fun getLiveCategories(): Response<List<CategoryDto>>

    @GET("api/catalog/live")
    suspend fun getLiveChannels(
        @Query("category") categoryId: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 60,
    ): Response<PagedResponse<ChannelDto>>

    @GET("api/catalog/movie")
    suspend fun getMovies(
        @Query("genre") genre: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 40,
    ): Response<PagedResponse<MovieDto>>

    @GET("api/catalog/movie/{id}")
    suspend fun getMovieDetail(@Path("id") id: String): Response<MovieDto>

    @GET("api/catalog/series")
    suspend fun getSeries(
        @Query("genre") genre: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 40,
    ): Response<PagedResponse<SeriesDto>>

    @GET("api/catalog/series/{id}")
    suspend fun getSeriesDetail(@Path("id") id: String): Response<SeriesDto>

    @GET("api/search")
    suspend fun search(@Query("q") query: String): Response<SearchResponse>

    @POST("api/playback/{id}")
    suspend fun getPlaybackInfo(
        @Path("id") id: String,
        @Body request: PlaybackRequest,
    ): Response<PlaybackResponse>

    @GET("api/favorites")
    suspend fun getFavorites(): Response<List<FavoriteItemDto>>

    @POST("api/favorites")
    suspend fun toggleFavorite(@Body request: AddFavoriteRequest): Response<Unit>

    @GET("api/history")
    suspend fun getHistory(): Response<List<HistoryItemDto>>

    @GET("api/continue")
    suspend fun getContinueWatching(): Response<List<ContinueItemDto>>
}
