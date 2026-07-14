package com.senal.tv.ui.home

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.foundation.lazy.list.TvLazyRow
import androidx.tv.foundation.lazy.list.items
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.senal.tv.domain.model.MediaType
import com.senal.tv.ui.components.FocusableCard
import com.senal.tv.ui.components.PosterCard
import com.senal.tv.ui.components.SectionTitle
import com.senal.tv.ui.theme.GraphiteBlack
import com.senal.tv.ui.theme.SenalPurple
import com.senal.tv.ui.theme.SenalTurquoise

@Composable
fun HomeScreen(
    onNavigateLive: () -> Unit,
    onNavigateMovies: () -> Unit,
    onNavigateSeries: () -> Unit,
    onNavigateFavorites: () -> Unit,
    onNavigateSearch: () -> Unit,
    onNavigateSettings: () -> Unit,
    onOpenMovie: (String) -> Unit,
    onOpenSeries: (String) -> Unit,
    onPlay: (MediaType, String, String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val firstItemFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        firstItemFocusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBlack)
            .padding(top = 32.dp, start = 40.dp, end = 40.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "SEÑAL", style = MaterialTheme.typography.displayMedium)
        }
        Spacer(Modifier.height(28.dp))

        TvLazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                NavCard(
                    label = "TV EN VIVO",
                    icon = Icons.Filled.LiveTv,
                    onClick = onNavigateLive,
                    modifier = Modifier.focusRequester(firstItemFocusRequester),
                )
            }
            item { NavCard("PELÍCULAS", Icons.Filled.Movie, onNavigateMovies) }
            item { NavCard("SERIES", Icons.Filled.Tv, onNavigateSeries) }
            item { NavCard("FAVORITOS", Icons.Filled.Favorite, onNavigateFavorites) }
            item { NavCard("BÚSQUEDA", Icons.Filled.Search, onNavigateSearch) }
            item { NavCard("AJUSTES", Icons.Filled.Settings, onNavigateSettings) }
        }

        Spacer(Modifier.height(8.dp))

        if (state.continueWatching.isNotEmpty()) {
            SectionTitle("CONTINUAR VIENDO")
            TvLazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(state.continueWatching) { item ->
                    PosterCard(
                        title = item.title,
                        imageUrl = item.imageUrl,
                        progressFraction = item.progressFraction,
                        onClick = {
                            if (item.type == MediaType.SERIES) {
                                onOpenSeries(item.id)
                            } else {
                                onPlay(item.type, item.id, item.title)
                            }
                        },
                    )
                }
            }
        }

        if (state.recent.isNotEmpty()) {
            SectionTitle("RECIENTES")
            TvLazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(state.recent) { item ->
                    PosterCard(
                        title = item.title,
                        imageUrl = item.imageUrl,
                        onClick = {
                            if (item.type == MediaType.SERIES) {
                                onOpenSeries(item.id)
                            } else if (item.type == MediaType.MOVIE) {
                                onOpenMovie(item.id)
                            } else {
                                onPlay(item.type, item.id, item.title)
                            }
                        },
                    )
                }
            }
        }

        if (state.favorites.isNotEmpty()) {
            SectionTitle("FAVORITOS")
            TvLazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(state.favorites) { item ->
                    PosterCard(
                        title = item.title,
                        imageUrl = item.imageUrl,
                        onClick = {
                            if (item.type == MediaType.SERIES) {
                                onOpenSeries(item.id)
                            } else if (item.type == MediaType.MOVIE) {
                                onOpenMovie(item.id)
                            } else {
                                onPlay(item.type, item.id, item.title)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun NavCard(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FocusableCard(
        modifier = modifier.width(180.dp).height(110.dp),
        onClick = onClick,
    ) { isFocused ->
        Box(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Column {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isFocused) SenalTurquoise else SenalPurple,
                )
                Spacer(Modifier.height(8.dp))
                Text(text = label, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
