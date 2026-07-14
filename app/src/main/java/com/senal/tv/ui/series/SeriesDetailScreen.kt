package com.senal.tv.ui.series

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.items
import androidx.tv.material3.Button
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.senal.tv.ui.components.ElegantErrorBanner
import com.senal.tv.ui.components.LoadingSpinner
import com.senal.tv.ui.theme.GraphiteBlack
import com.senal.tv.ui.theme.SenalPurple
import com.senal.tv.ui.theme.SenalTurquoise
import com.senal.tv.ui.theme.SurfaceElevated

@Composable
fun SeriesDetailScreen(
    onBack: () -> Unit,
    onPlayEpisode: (id: String, title: String) -> Unit,
    viewModel: SeriesDetailViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState
    BackHandler(onBack = onBack)

    Box(modifier = Modifier.fillMaxSize().background(GraphiteBlack)) {
        when {
            state.isLoading -> LoadingSpinner(modifier = Modifier.fillMaxSize())
            state.errorMessage != null -> ElegantErrorBanner(
                message = state.errorMessage,
                modifier = Modifier.padding(32.dp),
            )
            state.series != null -> {
                val series = state.series
                Column(modifier = Modifier.fillMaxSize().padding(32.dp)) {
                    Row {
                        Box(
                            modifier = Modifier
                                .width(220.dp)
                                .height(310.dp)
                                .background(SurfaceElevated),
                        ) {
                            if (!series.posterUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = series.posterUrl,
                                    contentDescription = series.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                        Spacer(Modifier.width(28.dp))
                        Column(modifier = Modifier.widthIn(max = 640.dp)) {
                            Text(text = series.title, style = MaterialTheme.typography.displayMedium)
                            if (series.genres.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Text(text = series.genres.joinToString(" / "), style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(12.dp))
                            if (!series.description.isNullOrBlank()) {
                                Text(text = series.description, style = MaterialTheme.typography.bodyLarge)
                            }
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = viewModel::toggleFavorite) {
                                Icon(
                                    imageVector = if (state.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = null,
                                    tint = SenalTurquoise,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (state.isFavorite) "EN FAVORITOS" else "AGREGAR A FAVORITOS")
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        series.seasons.forEach { season ->
                            val isSelected = season.seasonNumber == state.selectedSeason
                            Surface(
                                onClick = { viewModel.selectSeason(season.seasonNumber) },
                                colors = ClickableSurfaceDefaults.colors(
                                    containerColor = if (isSelected) SenalPurple else SurfaceElevated,
                                ),
                            ) {
                                Text(
                                    text = "Temporada ${season.seasonNumber}",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    val episodes = series.seasons.firstOrNull { it.seasonNumber == state.selectedSeason }?.episodes.orEmpty()
                    TvLazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(episodes.size) { index ->
                            val episode = episodes[index]
                            Surface(
                                onClick = { onPlayEpisode(episode.id, "${series.title} · ${episode.title}") },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                ) {
                                    Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, tint = SenalTurquoise)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "${episode.episodeNumber}. ${episode.title}",
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        if (!episode.description.isNullOrBlank()) {
                                            Text(text = episode.description, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
