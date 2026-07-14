package com.senal.tv.domain.model

enum class MediaType(val apiValue: String) {
    LIVE("live"),
    MOVIE("movie"),
    SERIES("series"),
    EPISODE("episode");

    companion object {
        fun fromApiValue(value: String): MediaType =
            entries.firstOrNull { it.apiValue == value } ?: MOVIE
    }
}
