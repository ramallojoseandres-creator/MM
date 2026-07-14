package com.senal.tv.ui.movies

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.tv.foundation.lazy.grid.TvGridCells
import androidx.tv.foundation.lazy.grid.TvLazyVerticalGrid
import androidx.tv.foundation.lazy.grid.items
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.senal.tv.ui.components.PosterCard
import com.senal.tv.ui.theme.GraphiteBlack

@Composable
fun MoviesScreen(
    onBack: () -> Unit,
    onOpenMovie: (String) -> Unit,
    viewModel: MoviesViewModel = hiltViewModel(),
) {
    val movies = viewModel.movies.collectAsLazyPagingItems()
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBlack)
            .padding(24.dp),
    ) {
        Text(text = "PELÍCULAS", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(12.dp))

        TvLazyVerticalGrid(
            columns = TvGridCells.Fixed(6),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(movies.itemCount) { index ->
                val movie = movies[index]
                if (movie != null) {
                    PosterCard(
                        title = movie.title,
                        imageUrl = movie.posterUrl,
                        subtitle = listOfNotNull(movie.year?.toString(), movie.rating?.let { "★$it" })
                            .joinToString(" · "),
                        onClick = { onOpenMovie(movie.id) },
                    )
                }
            }
        }
    }
}
