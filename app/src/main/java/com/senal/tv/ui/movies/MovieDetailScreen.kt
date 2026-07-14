package com.senal.tv.ui.movies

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
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.senal.tv.ui.components.ElegantErrorBanner
import com.senal.tv.ui.components.LoadingSpinner
import com.senal.tv.ui.theme.GraphiteBlack
import com.senal.tv.ui.theme.SenalTurquoise
import com.senal.tv.ui.theme.SurfaceElevated

@Composable
fun MovieDetailScreen(
    onBack: () -> Unit,
    onPlay: (id: String, title: String) -> Unit,
    viewModel: MovieDetailViewModel = hiltViewModel(),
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
            state.movie != null -> {
                val movie = state.movie
                Row(modifier = Modifier.fillMaxSize().padding(32.dp)) {
                    Box(
                        modifier = Modifier
                            .width(280.dp)
                            .height(400.dp)
                            .background(SurfaceElevated),
                    ) {
                        if (!movie.posterUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = movie.posterUrl,
                                contentDescription = movie.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                    Spacer(Modifier.width(32.dp))
                    Column(modifier = Modifier.widthIn(max = 640.dp)) {
                        Text(text = movie.title, style = MaterialTheme.typography.displayMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = listOfNotNull(
                                movie.year?.toString(),
                                movie.durationMinutes?.let { "${it} min" },
                                movie.rating?.let { "★ $it" },
                            ).joinToString("  ·  "),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (movie.genres.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(text = movie.genres.joinToString(" / "), style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(16.dp))
                        if (!movie.synopsis.isNullOrBlank()) {
                            Text(text = movie.synopsis, style = MaterialTheme.typography.bodyLarge)
                        }
                        Spacer(Modifier.height(24.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Button(onClick = { onPlay(movie.id, movie.title) }) {
                                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("REPRODUCIR")
                            }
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
                }
            }
        }
    }
}
