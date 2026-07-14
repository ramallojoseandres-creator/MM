package com.senal.tv.ui.navigation

import android.net.Uri

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val LIVE = "live"
    const val MOVIES = "movies"
    const val MOVIE_DETAIL = "movie/{movieId}"
    const val SERIES = "series"
    const val SERIES_DETAIL = "series/{seriesId}"
    const val SEARCH = "search"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val PLAYER = "player/{mediaType}/{mediaId}?title={title}"

    fun movieDetail(id: String) = "movie/$id"
    fun seriesDetail(id: String) = "series/$id"
    fun player(mediaType: String, mediaId: String, title: String) =
        "player/$mediaType/${Uri.encode(mediaId)}?title=${Uri.encode(title)}"
}
