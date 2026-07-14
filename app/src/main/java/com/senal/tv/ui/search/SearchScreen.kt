package com.senal.tv.ui.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.foundation.lazy.list.TvLazyRow
import androidx.tv.foundation.lazy.list.items
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.senal.tv.ui.components.ChannelCard
import com.senal.tv.ui.components.LoadingSpinner
import com.senal.tv.ui.components.PosterCard
import com.senal.tv.ui.components.SectionTitle
import com.senal.tv.ui.theme.GraphiteBlack
import com.senal.tv.ui.theme.SenalPurple
import com.senal.tv.ui.theme.SenalTurquoise
import com.senal.tv.ui.theme.SenalWhite

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onOpenMovie: (String) -> Unit,
    onOpenSeries: (String) -> Unit,
    onPlayChannel: (id: String, title: String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var query by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBlack)
            .padding(32.dp),
    ) {
        Text(text = "BÚSQUEDA", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                viewModel.onQueryChange(it)
            },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { androidx.compose.material3.Text("Buscar canales, películas, series...") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SenalPurple,
                unfocusedBorderColor = Color(0xFF3A3A45),
                focusedTextColor = SenalWhite,
                unfocusedTextColor = SenalWhite,
                cursorColor = SenalTurquoise,
            ),
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
        )

        Spacer(Modifier.height(20.dp))

        when {
            state.isSearching -> LoadingSpinner()
            state.errorMessage != null -> Text(state.errorMessage.orEmpty())
            state.results.isEmpty && query.isNotBlank() -> Text(
                text = "Sin resultados para \"$query\"",
                style = MaterialTheme.typography.bodyLarge,
            )
            else -> Column {
                if (state.results.channels.isNotEmpty()) {
                    SectionTitle("CANALES")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.results.channels.take(5).forEach { channel ->
                            ChannelCard(
                                name = channel.name,
                                logoUrl = channel.logoUrl,
                                channelNumber = channel.channelNumber,
                                currentProgramTitle = channel.currentProgram?.title,
                                nextProgramTitle = channel.nextProgram?.title,
                                onClick = { onPlayChannel(channel.id, channel.name) },
                            )
                        }
                    }
                }
                if (state.results.movies.isNotEmpty()) {
                    SectionTitle("PELÍCULAS")
                    TvLazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(state.results.movies) { movie ->
                            PosterCard(
                                title = movie.title,
                                imageUrl = movie.posterUrl,
                                onClick = { onOpenMovie(movie.id) },
                            )
                        }
                    }
                }
                if (state.results.series.isNotEmpty()) {
                    SectionTitle("SERIES")
                    TvLazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(state.results.series) { s ->
                            PosterCard(
                                title = s.title,
                                imageUrl = s.posterUrl,
                                onClick = { onOpenSeries(s.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}
