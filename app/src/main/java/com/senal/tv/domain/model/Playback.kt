package com.senal.tv.domain.model

data class SubtitleTrack(
    val language: String,
    val url: String,
    val label: String?,
)

data class PlaybackInfo(
    val streamUrl: String,
    val drmLicenseUrl: String?,
    val headers: Map<String, String>,
    val subtitleTracks: List<SubtitleTrack>,
)

data class SearchResults(
    val channels: List<Channel>,
    val movies: List<Movie>,
    val series: List<Series>,
) {
    val isEmpty: Boolean get() = channels.isEmpty() && movies.isEmpty() && series.isEmpty()
}
