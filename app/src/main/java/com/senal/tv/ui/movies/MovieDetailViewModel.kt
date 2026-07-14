package com.senal.tv.ui.movies

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.senal.tv.data.repository.FavoritesRepository
import com.senal.tv.domain.model.MediaType
import com.senal.tv.domain.model.Movie
import com.senal.tv.domain.model.Resource
import com.senal.tv.data.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MovieDetailUiState(
    val isLoading: Boolean = true,
    val movie: Movie? = null,
    val isFavorite: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    private val movieRepository: MovieRepository,
    private val favoritesRepository: FavoritesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val movieId: String = savedStateHandle.get<String>("movieId").orEmpty()

    var uiState by mutableStateOf(MovieDetailUiState())
        private set

    init {
        viewModelScope.launch {
            when (val result = movieRepository.getMovieDetail(movieId)) {
                is Resource.Success -> {
                    val isFav = favoritesRepository.isFavorite(movieId, MediaType.MOVIE)
                    uiState = uiState.copy(isLoading = false, movie = result.data, isFavorite = isFav)
                }
                is Resource.Error -> uiState = uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    fun toggleFavorite() {
        val movie = uiState.movie ?: return
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(movie.id, MediaType.MOVIE, movie.title, movie.posterUrl)
            uiState = uiState.copy(isFavorite = !uiState.isFavorite)
        }
    }
}
