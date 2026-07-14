package com.senal.tv.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SearchResponse(
    val channels: List<ChannelDto> = emptyList(),
    val movies: List<MovieDto> = emptyList(),
    val series: List<SeriesDto> = emptyList(),
)
