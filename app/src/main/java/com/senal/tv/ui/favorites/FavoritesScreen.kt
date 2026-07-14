package com.senal.tv.ui.favorites

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.foundation.lazy.list.TvLazyRow
import androidx.tv.foundation.lazy.list.items
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.senal.tv.domain.model.MediaType
import com.senal.tv.ui.components.PosterCard
import com.senal.tv.ui.components.SectionTitle
import com.senal.tv.ui.theme.GraphiteBlack

@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onOpenMovie: (String) -> Unit,
    onOpenSeries: (String) -> Unit,
    onPlayChannel: (id: String, title: String) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val favorites by viewModel.favorites.collectAsState()
    BackHandler(onBack = onBack)

    val channels = favorites.filter { it.type == MediaType.LIVE }
    val movies = favorites.filter { it.type == MediaType.MOVIE }
    val series = favorites.filter { it.type == MediaType.SERIES }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBlack)
            .padding(32.dp),
    ) {
        Text(text = "FAVORITOS", style = MaterialTheme.typography.headlineLarge)

        if (favorites.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Aún no agregaste favoritos", style = MaterialTheme.typography.bodyLarge)
            }
            return@Column
        }

        if (channels.isNotEmpty()) {
            SectionTitle("CANALES")
            TvLazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(channels, key = { it.id }) { item ->
                    PosterCard(
                        title = item.title,
                        imageUrl = item.imageUrl,
                        onClick = { onPlayChannel(item.id, item.title) },
                    )
                }
            }
        }
        if (movies.isNotEmpty()) {
            SectionTitle("PELÍCULAS")
            TvLazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(movies, key = { it.id }) { item ->
                    PosterCard(
                        title = item.title,
                        imageUrl = item.imageUrl,
                        onClick = { onOpenMovie(item.id) },
                    )
                }
            }
        }
        if (series.isNotEmpty()) {
            SectionTitle("SERIES")
            TvLazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(series, key = { it.id }) { item ->
                    PosterCard(
                        title = item.title,
                        imageUrl = item.imageUrl,
                        onClick = { onOpenSeries(item.id) },
                    )
                }
            }
        }
    }
}
