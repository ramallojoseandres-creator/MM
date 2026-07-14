package com.senal.tv.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PlaybackRequest(
    val type: String,
    val startPositionSeconds: Long? = null,
)

@Serializable
data class PlaybackResponse(
    val streamUrl: String,
    val drmLicenseUrl: String? = null,
    val headers: Map<String, String> = emptyMap(),
    val subtitleTracks: List<SubtitleTrackDto> = emptyList(),
)

@Serializable
data class SubtitleTrackDto(
    val language: String,
    val url: String,
    val label: String? = null,
)
