package com.senal.tv.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PagedResponse<T>(
    val items: List<T> = emptyList(),
    val page: Int = 1,
    val totalPages: Int = 1,
    val total: Int = 0,
)

@Serializable
data class CategoryDto(
    val id: String,
    val name: String,
    val itemCount: Int? = null,
)

@Serializable
data class EpgProgramDto(
    val title: String,
    val startTime: Long,
    val endTime: Long,
)

@Serializable
data class ChannelDto(
    val id: String,
    val name: String,
    val logoUrl: String? = null,
    val channelNumber: Int? = null,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val currentProgram: EpgProgramDto? = null,
    val nextProgram: EpgProgramDto? = null,
)

@Serializable
data class MovieDto(
    val id: String,
    val title: String,
    val posterUrl: String? = null,
    val year: Int? = null,
    val durationMinutes: Int? = null,
    val rating: Double? = null,
    val synopsis: String? = null,
    val genres: List<String> = emptyList(),
)

@Serializable
data class EpisodeDto(
    val id: String,
    val title: String,
    val episodeNumber: Int,
    val durationMinutes: Int? = null,
    val description: String? = null,
)

@Serializable
data class SeasonDto(
    val seasonNumber: Int,
    val episodes: List<EpisodeDto> = emptyList(),
)

@Serializable
data class SeriesDto(
    val id: String,
    val title: String,
    val posterUrl: String? = null,
    val description: String? = null,
    val genres: List<String> = emptyList(),
    val seasons: List<SeasonDto> = emptyList(),
)
