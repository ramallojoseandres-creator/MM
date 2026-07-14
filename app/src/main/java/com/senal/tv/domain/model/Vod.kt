package com.senal.tv.domain.model

data class Movie(
    val id: String,
    val title: String,
    val posterUrl: String?,
    val year: Int?,
    val durationMinutes: Int?,
    val rating: Double?,
    val synopsis: String?,
    val genres: List<String>,
)

data class Episode(
    val id: String,
    val title: String,
    val episodeNumber: Int,
    val durationMinutes: Int?,
    val description: String?,
)

data class Season(
    val seasonNumber: Int,
    val episodes: List<Episode>,
)

data class Series(
    val id: String,
    val title: String,
    val posterUrl: String?,
    val description: String?,
    val genres: List<String>,
    val seasons: List<Season>,
)
